package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;
import java.util.Collection;
import java.util.Vector;

import real.cmd.OptionSkill;
import real.cmd.SkillTemplate;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;

public class CharHoVe extends Char {
	
	public CharHoVe(Session s) {
		super(s);
	}
	long lastTimeMove = 0;
	byte speed = 1;
	short moveDelay = 500;
	long timeExist = 0;
	LiveActor target = null;
	long timedie = 0;
	String[] spam = {"Để đệ giúp 1 tay","Chờ đệ với","Sư Phụ đâu rồi","Cần lắm vài cái màn thầu"};
	long timeChat = 0;
	@Override
	public void update() {
		if(System.currentTimeMillis() - timeExist > 0){
			bienmat(2);
			return;
		}
		setMp(getMaxMp());
		if(hp<=getMaxHp()*80/100){
			hp+=1000;
		}
		EffectManager ef=null;
		if(owner!=null&&(owner.getSession()==null||((Char)owner).exit)){
			owner=null;
		}
		if(isTrungDoc()){
			ef=hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if(ef!=null&&ef.checkTimeTrungdocBySecond()){
				subHp(ef.damEff);
				if(hp<=0){
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p!=null&&p.mapID==map.mapId&&p.region==region){
						onDie(p, 0,p);
					}else onDie(null, 0,null);
						all_char_poison.removeAllElements();
				}else{
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, "","mons 2",-1),region);
				}
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				subHp(ef.dam);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2",-1), region);
				}
			}
		}
		effectDiChuyenMatMau();
		updateEffect(this);
		effectDiChuyenMatMau();
		updateEffect(this);
		subUpdate();
		// hs sau 5s
		if(timedie>0&&System.currentTimeMillis()-timedie>=0)
			doComeHomeOrHs(false);
	}
	@Override
	public void subUpdate() {
		if(isDead)
			return;
		if(target!=null&&(target.isDead||target.hp<0)){
			target=null;
		}
		Vector<LiveActor> muctieu = new Vector<LiveActor>();
		muctieu = getTarget(200, 10);
		if (target == null) {
			move();
			if(muctieu.size()>0)
				target = muctieu.get(Map.r.nextInt(muctieu.size()));
		} else {
			if(target.isMonsterVantieu()){
				if (target.hp > 0 && Map.abs(target.x - x) < 100 && Map.abs(target.y - y) < 100) {
					if (target.hp > 0) {
						move();
						performSkill();
					}
				} else {
					move();
				}
			}else{
				if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
						|| target.hp <= 0)) {
					target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target = null;
					return;
				}
				if (target.hp > 0 && Map.abs(target.x - x) < 100 && Map.abs(target.y - y) < 100) {
					if (target.hp > 0) {
						move();
						performSkill();
					}
				} else {
					move();
				}
			}
		}
	
	}
	@Override
	public Vector<LiveActor> getTarget(int range, int maxTarget) {
		Vector<LiveActor> vtg = owner.getTargetOneType(80, 100);
		return vtg;
	}
	public void spamChat(long now,int id){
		if(now - timeChat > 0){
			sendToNearPlayer(MessageCreator.createMsgChat(id, spam[id], cat));
			timeChat = now + Util5L.getRandomMinMax(10, 20)*1000;
		}
	}
	private void performSkill(){
		long now = System.currentTimeMillis();
		if(now - lastTimeSkillPresent > 0){
			SkillTemplate sk = getSkillPerform();
			if(canUseSkill(sk.id)){
				lastTimeSkillPresent = System.currentTimeMillis() + 2500;
				if(sk.isSkillBuff()){
					doBuff(sk);
				}else if(sk.isSkillAttack()){
					Region rg=map.getRegion(region);
					if(rg!=null&&rg.canAttack()&&!rg.isEnd()){
						spamChat(now,0);
						doAttack(sk);
					}
				}				
			}
			
		}
	}
	private SkillTemplate getSkillPerform(){
		SkillTemplate sk = SkillTemplate.getSkill(0,classID);
		for(byte idskill = 7; idskill > 0;idskill--){
			if(skill[idskill]>0){		
				SkillTemplate sk1=SkillTemplate.getSkill(idskill,classID);
				if(sk1!=null){
					if(!sk1.isSkillPassive()&&!isCoolDown(sk1.id)&&canUseSkill(idskill)){
						if(getMp()>sk1.getMpLost(getLevelSkill(idskill))){
							if(sk1.isSkillAttack()){
									return sk1;
							}else if(sk1.isSkillBuff()){
								if(isUseSkillBuff(idskill)){
									if(classID == HE_THUY && idskill == 5){
										if(hp <= getMaxHp()/3)
											return sk1;
									}
									return sk1;
								}
							}
						}
					}
				}
			}
		}
		return sk;
	}
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		ItemOption atk = owner.hOptions.get(NameOptionItem.SAT_THUONG_CO_BAN);
		int value[] = new int[] { 0, 0 };
		if (atk != null) {
			int pcUp =0;
			if(owner.hOptions.get(NameOptionItem.TANG_ST_CO_BAN_PC)!=null){
				pcUp = owner.hOptions.get(NameOptionItem.TANG_ST_CO_BAN_PC).getValue();
			}
			value[0] = getValueRandomMinMax(atk.getValue()+atk.getValue()*pcUp/PC_DIV, atk.getValue2()+atk.getValue2()*pcUp/PC_DIV);
		}
		ItemOption atkup = owner.hOptions.get(NameOptionItem.SAT_THUONG_VAT_LY_PC);
		switch (owner.classID) {
		case HE_KIM:
			atk = owner.hOptions.get(NameOptionItem.SAT_THUONG_VAT_LY);
			break;
		case HE_HOA:
			atk = owner.hOptions.get(NameOptionItem.HOA_SAT);
			atkup = owner.hOptions.get(NameOptionItem.HOA_SAT_PC);
			break;
		case HE_THO:
			atk = owner.hOptions.get(NameOptionItem.THO_SAT);
			atkup = owner.hOptions.get(NameOptionItem.THO_SAT_PC);
			break;
		case HE_MOC:
			atk = owner.hOptions.get(NameOptionItem.DOC_SAT);
			atkup = owner.hOptions.get(NameOptionItem.DOC_SAT_PC);
			break;
		case HE_THUY:
			atk = owner.hOptions.get(NameOptionItem.THUY_SAT);
			atkup = owner.hOptions.get(NameOptionItem.THUY_SAT_PC);
			break;
		}
		if (atk != null) {
			value[1] = getValueRandomMinMax(atk.getValue(), atk.getValue2());
		}
		if (skill != null){
			value[1] += skill.getDame(classID, getLevelSkill(idskill));
		}
		if (idskill == 0)
			value[1] = 0;
		return value;
	
	}
	private void doAttack(SkillTemplate skill){
		try {
			isInvisible = false;
			Vector<LiveActor>alltarget=new Vector<LiveActor>();
			Vector<Integer>allDamTarget=new Vector<Integer>();
			int backDam=0;
			Vector<LiveActor>allPlayerDie=new Vector<LiveActor>();
			LiveActor charBackDame = null;
			Vector<LiveActor> vtarget = getTarget(skill.range, skill.getTotalTarget(this,getLevelSkill(skill.id)));
			if(isCuop()){
				if(target!=null&&target.isMonsterVantieu()){
					vtarget.removeAllElements();
					vtarget.add(target);
				}
			}
			int totalexp = 0;
			for(int i=0;i<vtarget.size();i++){
				LiveActor muctieu= vtarget.get(i);	
				if(!muctieu.map.equals(map)||muctieu.id==id||muctieu.hp<=0){
					continue;
				}
				if(muctieu.cat==CAT_PLAYER){
					if(!canAttackPlayer((Char)muctieu)){
						continue;
					}
				}
				if(!inRangeSkill(skill.id, muctieu)){
					continue;
				}
				byte idEff=0;
				int dam=attackDam(muctieu, skill.id, idEff);
				boolean isCrit=havecrit(muctieu);
				if(isCrit){
					long pcCrit=getCritical(muctieu);
					dam+=dam*pcCrit/Char.PC_DIV;
				}
				dam += BonusSpecialHit(dam, muctieu);
				dam += Skill5X(dam,muctieu);
				if(muctieu.haveBackDam()){
					long pc=muctieu.getBackDam();
					backDam+=(int)(dam*pc/Char.PC_DIV);
					charBackDame = muctieu;
				}
				dam -= muctieu.subAttacked(dam,this);
				alltarget.add(muctieu);
				allDamTarget.add(dam);
				muctieu.hp-=dam;
				if(muctieu.isMonter())
				totalexp+=muctieu.getXpReceive(dam, owner.lvDetail.lv, owner);
				if(muctieu.hp<=0){
					allPlayerDie.add(muctieu);
				}else
					checkEffectAttack(muctieu, SkillTemplate.getSkill(skill.id, classID),dam);
			}
			if(checkThienNgoaiLuuTinh()){
				doThienNgoaiLuuTinh();
			}
			subHit();
			subMp(skill.getMpLost(getLevelSkill(skill.id)));
			setCoolDown(skill.id);
			skill5X = false;
			subHitSkill5X(skill);
			if(getMp()<0)
				setMp(0);
			if(alltarget.size()>0){
				Message m = null;
					if(alltarget.get(0).cat == Char.CAT_PLAYER )
						m = new Message(CMD_SERVER.PLAYER_ATTACK_PLAYER);
					else m = new Message(CMD_SERVER.PLAYER_ATTACK_MONSTER);
				m.dos.writeShort(id); // A
				m.dos.writeByte(skill.id); // skill id
				m.dos.writeByte(alltarget.size());
				for(int i=0;i<alltarget.size();i++){
					m.dos.writeShort(alltarget.get(i).id); //
					m.dos.writeInt(allDamTarget.get(i)); // HP mat di
					m.dos.writeInt(alltarget.get(i).hp); // HP con lai
					alltarget.get(i).setThucDay();
				}
				m.dos.writeInt(hp);
				m.dos.writeInt(getMp());
				byte ideff=0;
				m.dos.writeByte(ideff);// ideff
				sendToNearPlayer(m);
				if(backDam>0){
					hp-=backDam;
					if(hp<=0){
						hp=0;
						onDie(this, 0,charBackDame);
						map.getRegion(region).isFinish(this,false);
					}
				}
				for(int i=0;i<allPlayerDie.size();i++){
					allPlayerDie.get(i).onDie(owner, 100,owner);
					allPlayerDie.get(i).sendMenuDie("map doattack player giet 2");
				}
				if(alltarget.get(0).isMonter()){
					Map.addXPForChar(owner, totalexp,true);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doBuff(SkillTemplate skill){
		try {
			sendToNearPlayer(MessageCreator.createMsgBuffEffect(id,skill.id));
			subMp(skill.getMpLost(getLevelSkill(skill.id)/*skill[idSkillBuff]*/));
			if(getMp()<0)
				setMp(0);
			sendMessage(MessageCreator.createMsgUpdateMpHp(this, 0, 0, 0, "","",-1));
			if(skill.idEffBuff>-1){
				EffectManager eff = new EffectManager();
				eff.id = skill.idEffBuff;
				eff.timeExist = System.currentTimeMillis()+ skill.timeLive[getLevelSkill(skill.id)-1];
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = id;
				eff.x = x;
				eff.y = y;
				eff.cat = cat;
				doAddEffect(eff,skill,0);
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"botthachdau5");
				sendToNearPlayer(m);
				if(owner!=null&&!owner.isDead){
					eff = new EffectManager();
					eff.id = skill.idEffBuff;
					eff.timeExist = System.currentTimeMillis()+ skill.timeLive[getLevelSkill(skill.id)-1];
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = owner.id;
					eff.x = owner.x;
					eff.y = owner.y;
					eff.cat = owner.cat;
					if(eff.id==EffectManager.EFF_PHAN_DON){
						 OptionSkill op=skill.hOption.get(NameOptionItem.PHAN_DON);
						 if(op!=null){
							 owner.doAddEffect(eff, op.getValue()[1][getLevelSkill(skill.id)-1],0);
						 }
					}else if(eff.id==EffectManager.EFF_HOI_MP_HP){
						 OptionSkill op=skill.hOption.get(NameOptionItem.HOI_SINH_LUC);
						 int vlhp= op.getValue()[1][getLevelSkill(skill.id)-1];
						 op=skill.hOption.get(NameOptionItem.HOI_NOI_LUC);
						 int vlmp= op.getValue()[1][getLevelSkill(skill.id)-1];
						 owner.doAddEffect(eff, vlmp,vlhp);
					}else if(eff.id==EffectManager.EFF_UP_MP_HP_PC){
						 OptionSkill op=skill.hOption.get(NameOptionItem.SINH_LUC_PC);
						 int vlhp= op.getValue()[1][getLevelSkill(skill.id)-1];
						 op=skill.hOption.get(NameOptionItem.NOI_LUC_PC);
						 int vlmp= op.getValue()[1][getLevelSkill(skill.id)-1];
						 owner.doAddEffect(eff, vlmp,vlhp);
					}
					else if(eff.id==EffectManager.EFF_TANG_ST_HE){
						OptionSkill op=skill.hOption.get(NameOptionItem.ST_HE);
						 if(op!=null){
							 owner.doAddEffect(eff, op.getValue()[1][getLevelSkill(skill.id)-1],0);
							 m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
							 owner.sendMessage(m);
							 owner.sendToNearPlayer(m);
						 }
					}
				}
			}		
		} catch (Exception e) {
			e.printStackTrace();
		}
	
	}
	@Override
	public synchronized void onDie(LiveActor actor, int reason, LiveActor killer) {
		super.onDie(actor, reason, killer);
		timedie = System.currentTimeMillis()+5000;
	}
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 32)
					if (x < target.x) {
						xx = x + 32;
					} else {
						xx = x - 32;
					}
				if (Math.abs(y - target.y) > 32)
					if (y < target.y)
						yy = y + 16;
					else
						yy = /* target.y */y - 32;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;

				} else {
					x = target.x;
					y = target.y;
				}
			} else {
				if(Math.abs(x - owner.x) > 80 || Math.abs(y - owner.y) > 80){
					int xx = x, yy = y;
					if (Math.abs(x - owner.x) > 80)
						if (x < owner.x) {
							xx = x + 32;
						} else {
							xx = x - 32;
						}
					if (Math.abs(y - owner.y) > 80)
						if (y < owner.y)
							yy = y + 16;
						else
							yy = y - 32;
					if (!canMove(xx, yy)) {
						x = xx;
						y = yy;

					}
				}else{
					int xx = x + Map.r.nextInt() % 48;
					int yy = y + Map.r.nextInt() % 48;
					if (!canMove(xx, yy)) {
						x = xx;
						y = yy;
					} else {
						if (xx < x)
							xx = x + Math.abs(x - xx) + 32;
						else
							xx = x - Math.abs(x - xx) - 32;
						
						if (yy < y)
							yy = y + Math.abs(y - yy) + 32;
						else
							yy = y - Math.abs(y - yy) - 32;
						if (!canMove(xx, yy)) {
							x = xx;
							y = yy;
						}
					}
				}
				spamChat(now,Map.r.nextInt(2)+2);
			}
			if (Math.abs(x - owner.x) > 160 || Math.abs(y - owner.y) > 160) {
				target = null;
				x = owner.x + Map.r.nextInt(20);
				y = owner.y + Map.r.nextInt(20);
				spamChat(now, 1);
			}
			lastTimeMove = now;
			sendToNearPlayer(Char.writeActorPos(null,this));
		}
	
	}
	public boolean canMove(int x, int y) {
		try {
			return (((map.type[(y >> 4) * map.w + (x >> 4)] & 2) == 2)/* && (target == null)*/);
		} catch (Exception e) {

		}
		return false;
	}
	@Override
	public int getOwnerID() {
		return owner.id;
	}
	@Override
	public void bienmat(int reason) {
		Char.H_CHAR_THU_VE.remove(id);
		Char.V_CHAR_THU_VE.remove(this);
		owner.setThuVe(null);
		String text = "ly do: ";
		if(reason == 2)
			text += " het thoi gian";
		else if(reason == 1)
			text += "thoat game";
		Database.instance.saveOrtherLog("",owner.getName(),"ho ve bien mat. "+text,"hove");
		Message m = new Message(CMD_SERVER.PLAYER_OUT);
		try {
			m.dos.writeShort(id);
		} catch (IOException e) {
		}
		try {
			map.removePLayer(this);
			sendPlayerExit(m);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void effectDiChuyenMatMau() {
		if (isDiChuyenMatMau()) {
			EffectManager ef = hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU);
			if (ef.checkTimeDiChuyenMatMauBySecond()) {
				subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.idAttacker);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0, this);
					else
						onDie(null, 0, this);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}
			}
		}
	}
	public void initInfoCharHoVe(byte gender,byte classid,int lv,short idItemThoiTrang,long time,Char master){
		master.charHoVe = this;
		owner = master;
		idClan = master.idClan;
		timeExist = time;
		userID = Map.USERID_CHARHOVE;
		Map.USERID_CHARHOVE++;
		id = (short) userID;
		if(Map.USERID_CHARHOVE>=0)
			Map.USERID_CHARHOVE=-16000;
		sinh_khi=(short)(99+level);
		linh_khi=(short)(99+level);
		suc_manh=(short)(99+level*2);
		than_phap=(short)(99+level);
		nhapmon=true;
		this.gender=gender;
		classID=classid;
		charname = "Trư Bát Giới ["+master.getName()+"]";
		byte henguhanh[]={4,2,0,3,1};
		this.he=henguhanh[classID];
		lvDetail.setExp(LevelDetail.getXpFromLevel(lv), 0);
		byte skill[] = { 1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1 };
		int maxSkill = lv / 10 + 1;
		if(maxSkill > 7)
			maxSkill = 7;
		for(int j = 1; j <= maxSkill ;j++){
			if(j == lv / 10 + 1){
				if(lv / 10 > 7)
					skill[j] = 10;
				else{
					if(j<7)
						skill[j] = (byte) (lvDetail.lv % 10 - 1 );
					else
						skill[j] = (byte) ((lv-61)/2);
				}
			}else{
				skill[j] = 10;
			}
		}
		this.skill=skill;
		setNgoaiHinh(idItemThoiTrang);
		createCharWearing(null, level, false);
		calculateAttrib(false);
		hp=getMaxHp();
		setMp(getMaxMp());
		charDBID = userID;
	}
	private void setNgoaiHinh(short idItemTT){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(idItemTT));
		if(it!=null)
			allItem[Char.PLACE_WEARING][Char.POS_THOI_TRANG] = it;
	}
	@Override
	public void sendToNearPlayer(Message m) {
		Vector<Char>c=map.getAllPlayerInRegion(region);
		for (int j = c.size() - 1; j >= 0; j--) {
			try{
				Char p =c.get(j);
				if(p.id!=id){
					Session s = p.session;
					if (s != null){
						s.sendMessage(m);
					}
				}
			}catch (Exception e) {
			}
		}
	}
	public void findTarget(){
		Vector<LiveActor> vtg = owner.getTarget(80, 100);
		if(vtg.size() > 0)
			target = vtg.get(Map.r.nextInt(vtg.size()));
	}
	public void removeThuVe(){
		for(int i = 0;i < Char.V_CHAR_THU_VE.size();i++){
			if(Char.V_CHAR_THU_VE.get(i).id == id){
				Char.V_CHAR_THU_VE.remove(i);
				Char.H_CHAR_THU_VE.remove(id);
			}
		}
		owner.setThuVe(null);
	}
	public void createCharWearing(Char p,int level,boolean isSpecial){
		try {
			if(p==null){
				if(level >= 30){
					for(int i=0;i<BotThachDau.template_TRANG_SUC_by_LEVEL[level/10].length;i++){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(BotThachDau.template_TRANG_SUC_by_LEVEL[level/10][i]));
						it.colorName = Item.COLOR_ORANGE;
						it.plus = (byte) Map.r.nextInt(17);
						int index = 0;
						if(Map.r.nextInt(100)<50)
							it.level+=5;
						if(it.plus>=10)
							index = Map.r.nextInt(5);
						if(Map.r.nextInt(100)<60)
							it.createOptionItem();
						else
							it.createOptionItemMax(index);
						int pos = POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(BotThachDau.template_TRANG_SUC_by_LEVEL[level/10][i]).type];
						if(i == BotThachDau.template_TRANG_SUC_by_LEVEL[level/10].length-1)
							pos = Char.POS_RING_RIGHT;
						allItem[PLACE_WEARING][pos]=it;
						it.id=POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(BotThachDau.template_TRANG_SUC_by_LEVEL[level/10][i]).type];
					}
					short typeAn[] = {ItemTemplate.BACH_HO_AN,ItemTemplate.CHU_TUOC_AN,ItemTemplate.HUYEN_VU_AN,ItemTemplate.THANH_LONG_AN};
					Item an = new Item(Map.All_ITEM_TEMPLATE.get(typeAn[Map.r.nextInt(typeAn.length)]));
					an.colorName = (byte) Map.r.nextInt(5);
					an.createOptionAnCreate(an.getColorItem(),this);
					an.plus = (byte) Map.r.nextInt(10);
					allItem[PLACE_WEARING][Char.POS_AN]=an;
					an.id=Char.POS_AN;
				}
				if(level > 40){
					short typePP[] = {766,769,772,775,778};
					Item pp = new Item(Map.All_ITEM_TEMPLATE.get(typePP[Map.r.nextInt(typePP.length)]));
					pp.colorName = (byte) Map.r.nextInt(5);
					pp.createOptionPhiPhongBot(pp.getColorItem(),this);
					pp.level = 40;
					pp.plus = (byte) Map.r.nextInt(25);		
					allItem[PLACE_WEARING][Char.POS_PHI_PHONG]=pp;
					pp.id=Char.POS_PHI_PHONG;
				}
//				if(isSpecial)
//					level = 0;
				for(int i=0;i<BotThachDau.template_TRANG_BI_by_LEVEL[level/10][classID].length;i++){
					Item it=new Item(Map.All_ITEM_TEMPLATE.get(BotThachDau.template_TRANG_BI_by_LEVEL[level/10][classID][i]));
					it.colorName = Item.COLOR_ORANGE;
					it.plus = (byte) Map.r.nextInt(17);
					if(isSpecial)
						it.plus = 15;
					int index = 0;
					if(Map.r.nextInt(100)<50)
						it.level+=5;
					if(it.plus>=10)
						index = Map.r.nextInt(5);
					if(Map.r.nextInt(100)<60)
						it.createOptionItem();
					else
						it.createOptionItemMax(index);;
					allItem[PLACE_WEARING][POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(BotThachDau.template_TRANG_BI_by_LEVEL[level/10][classID][i]).type]]=it;
					it.id=POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(BotThachDau.template_TRANG_BI_by_LEVEL[level/10][classID][i]).type];
				}
			}else{
				for(int i = 0;i<p.allItem[Char.PLACE_WEARING].length;i++){
					Actor it = p.allItem[Char.PLACE_WEARING][i];
					if(it!=null){
						Actor item = it.clone();
						item.id = (short) i;
						allItem[PLACE_WEARING][i]=item;
						if(item.isItemAn()){
							doUseAn(it);
						}
					}
				}
			}
			doSetInfoIdPart();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Override
	public boolean isCharBot() {
		return true;
	}
	@Override
	public boolean isHoVe() {
		return true;
	}
}
