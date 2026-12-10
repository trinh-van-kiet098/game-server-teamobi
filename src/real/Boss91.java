package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Vector;

import data.Item;
import data.NameOptionItem;
import data.Text;

public class Boss91 extends normalBoss{
	public byte skill[] = {11,12,13};
	int SkillDelay = 12000;
	int delaySkilLSummon = 25000;
	private static final byte NORMAL_ATTACK = 11;
	private static final byte SKILL_TONARDO = 12;
	private static final byte SKILL_ULTIMATE = 13;
	public Boss91(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		lastTimeDoSummon = System.currentTimeMillis();
		moveDelay = 100;
	}
	@Override
	public void update() {
		/*if (DeadorAlive()){
			bienmat();
			return;
		}*/
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				try {
					long exp=getXpReceive(ef.damEff, level, null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p!=null&&p.isBot==-1&&!p.isCharBot()&&p.hp>0){
								int pc=pp.dam*100/ef.damEff;
//								System.out.println("XP NHAN DC: "+exp+" >> pc: "+pc+" > "+pp.dam+" >> "+ef.damEff);
								long xp=pc*exp/100;
								int deltalv = (level - p.lvDetail.lv) * 15;
								if (deltalv > 150)
									deltalv = 150;
								xp=xp+xp*deltalv/100;
								if(xp<0)
									xp=1;
								Map.addXPForChar(p, xp, true);
							}
						} catch (Exception e) {
						}
						
					}
					
				} catch (Exception e) {
				}
				subHp(ef.damEff);
				if(hp<=0){
					Char p=CharManager.instance.getByCharID(/*ef.id_cPoison*/idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(idAttacker);
					}
					if(p!=null&&p.mapID==map.mapId&&p.region==region)
						onDie(p, 0,this);
					else onDie(null, 0,this);
					all_char_poison.removeAllElements();
				}else{
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, "","mons 2",-1),region);
				}
				/*subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
				} else {
					map.sendAllPlayer(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}*/
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				try {
					long exp=getXpReceive(ef.dam,level,null);
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p.isBot==-1&&!p.isCharBot()){
						int deltalv = (level - p.lvDetail.lv) * 15;
						if (deltalv > 150)
							deltalv = 150;
						exp=exp+exp*deltalv/100;
						if(exp<0)
							exp=1;
						Map.addXPForChar(p, exp, true);
					}
					
				} catch (Exception e) {
				}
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
		if (isDead) {
			return;
		}
//		if (beStune) {
//			if (System.currentTimeMillis() > timeBeStune)
//				beStune = false;
//			return;
//		}
//		if (doSkillTonardo)
			SummonTonardo();
		if(effTonado!=null){
			effTonado.update(this);
			if(effTonado.isTimeOut()){
				effTonado=null;
			}
		}
		if (target == null ) {
			if(!doskillTonardo())
			move();
		} else {
			//
			if (target!=null&&target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
				target = null;
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 32 && Map.abs(target.y - y) <= 32) {
				if (target.hp > 0 && !doskillTonardo()) {
					move();
					attack(getskillActtack());
				}
			} else {
				if(!doskillTonardo())
					move();
			}
		}
		monster_regen();
		doSkillTonardo = false;
	}
	@Override
	public boolean doskillTonardo() {
		return timeWaitSumonMinion>0&&System.currentTimeMillis()-timeWaitSumonMinion<0;
	}
	@Override
	public void attack(byte idskill) {
		if(doskillTonardo())
			return;
		long now = System.currentTimeMillis();
		if(now - lastTimeAttack > attackDelay){
			if(EventHalloween.isEventHalloween()){
				if(now - timeSkillHalloween > 20000){
					if(target != null){
						bien_nguoi_thanh_bi((Char)target);
						target = null;
						timeSkillHalloween = now;
						lastTimeAttack = now;
						return;						
					}
				}
			}
			if (now - lastTimeDoSkill > SkillDelay) {
			if(now - lastTimeDoSummon >= delaySkilLSummon){
				timeWaitSumonMinion=System.currentTimeMillis()+4000;
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_SKILLBOSSLOCXOAY;
				eff.timeExist = System.currentTimeMillis() + 4000;
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = id;
				eff.x = x;
				eff.y = y;
				eff.cat = cat;
//				doAddEffect(eff, null);
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type,
						eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"boss911");
				sendMessageToChar(m);
				lastTimeDoSkill = now;
				lastTimeDoSummon = now;
				lastTimeAttack = now;
				return;
			}
				bossDoSkill(idskill, (byte) 7, (short) 100, (short) -1, -1);
				lastTimeDoSkill = now;
				lastTimeAttack = now;
				return;
			}
			doNormalAttack(now, NORMAL_ATTACK);
		}
	}
	EffectManager effTonado=null;
	public void SummonTonardo(){
		if(timeWaitSumonMinion>0&&System.currentTimeMillis()-timeWaitSumonMinion>=0){
			timeWaitSumonMinion=0;
			bossDoSkill(SKILL_TONARDO);
			/*Vector<Position> vMTPosition = new Vector<Position>();
			int originX = x + Map.r.nextInt(20), originY = y + Map.r.nextInt(20);
			for(int i = 0; i < 6;i++){
				   int xT = (int)(96 * Math.cos(60*i * Math.PI / 180F)) + originX;
			       int yT = (int)(96 * Math.sin(60*i * Math.PI / 180F)) + originY;
			       Position pos = new Position(xT / 16, yT / 16);
			       vMTPosition.add(pos);
			}*/
			int xs[]={x+96,x-96,x+48,x+48,x-48,x-48};
			int ys[]={   y,   y,y-76,y+76,y-76,y+76};
			for (int i = 0; i < 6; i++) {
//				Position ps = vMTPosition.remove(0);
				EffectManager eff = new Tonardo();
				eff.id = EffectManager.EFF_TONARDO;
				eff.timeExist = System.currentTimeMillis() + 10000;
				eff.type = 2;
				eff.idActor = (short)id;
				eff.x = xs[i]/16;
				eff.y = ys[i]/16;
				eff.cat = cat;
//				doAddEffect(eff, null);
				eff.paintTop = 1;
				Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
						eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"boss912");
				map.sendAllPlayerInRegion(m1, region);
				eff.x = x/*originX*/;
				eff.y = y/*originY*/;
				effTonado=eff;
			}
		}
	}
	
	@Override
	protected byte getskillActtack() {
		return skill[2];
	}
	@Override
	public void bossDoSkill(byte idSkill) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		try {
			int ahp = 0;
			if(target!=null){
				allTatget.add(target);
				allDam.add(0);
			}else{
				Vector<Char>allPlayer=map.getAllPlayerInRegion(region);
				for (int i = 0; i < allPlayer.size(); i++) {
					LiveActor c = allPlayer.get(i);
					if (c.getHp() > 0 && !c.isCharBot()){
						if (c.near(this, 320)) {
							ahp = 0;
							allTatget.add(c);
							allDam.add(ahp);
							break;
						}
		
					}
				}
			}
			if (allTatget.size() > 0) {
				Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
				m.dos.writeByte(1);
				m.dos.writeShort(id); // A
				m.dos.writeInt(this.hp);
				m.dos.writeByte(allTatget.get(0).cat);
				m.dos.writeByte(allTatget.size());// so luong muc tieu bi danh
				for (int i = 0; i < allTatget.size(); i++) {
					m.dos.writeShort(allTatget.get(i).id); // id muc tieu bi
					// danh
					m.dos.writeInt(allDam.get(i)); // HP mat di dung cho ban moi
					allTatget.get(i).hp -= allDam.get(i);
					if (allTatget.get(i).hp < 0) {
						allTatget.get(i).hp = 0;
					}
					m.dos.writeInt(allTatget.get(i).hp);
					allTatget.get(i).setThucDay();
					try{
						allTatget.get(i).doPhanKich((Char)allTatget.get(i), this);
					}catch(Exception e){
					}
				}
				m.dos.writeByte(idSkill);// hp<= thi trien skill die
				for (int i = 0; i < allTatget.size(); i++) {
					LiveActor tg = allTatget.get(i);
					tg.sendMessage(m);
					tg.sendToNearPlayer(m);
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("boss "+getName()+" giet1");
					} else {
					}
					int backDam = 0;
					if (tg.haveBackDam()) {
						int pc = tg.getBackDam();
						backDam += ahp * pc / Char.PC_DIV;
					}
					if (backDam > 0) {
						hp -= backDam;
						hitDie-=100;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW,
								Text.PHAN_DON, "mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
						if (hp <= 0)
							onDie(target, 1,target);
					}
				}
				lastTimeAttack = System.currentTimeMillis();
				m.cleanup();
			}
		} catch (Exception e1) {
		}
	}
	@Override
	public int getRangeAttack() {
		return 48;
	}
}
