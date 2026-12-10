package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import util.Util5L;
import data.CharCongThanh;
import data.Item;
import data.NameOptionItem;
import data.Text;

public class LongTru extends normalBoss {

	int idMonsterMinion;
	public int rebornTime = -1;
	public byte ownTeam = -1;
	byte soluongngl = 4;
//	long timeOwning = 0;
	public LongTru(Map mapLiveIn, MonsterTemplate template, int x, int y,byte he) {
		super(mapLiveIn, template, x, y,40);
		xp = 0;
		this.he = he;
		nameTemp = template.name;
	}
	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				subHp(ef.damEff);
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
		if(isDead){
			long now = System.currentTimeMillis();
			if (now > bornTime) {
				bornTime = now;
				isDead = false;
				hp = getMaxHp();
				xp = getMaxExp();
				target = null;
				x = default_x;
				y = default_y;
				canBuff = true;
				removeAllEff();
				map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
				all_char_poison.removeAllElements();
				hitDie = maxhitDie;
			}			
			return;
		}
		if (target != null) {
			if (target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
				target = null;
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 150 && Map.abs(target.y - y) <= 150) {
				if (target.hp > 0) {
						attack(getskillActtack());
				}
			} 
		}
		monster_regen();
		regenMP();
	}
	long timeRestoreHit = 0;
	@Override
	public void monster_regen() {
		long now = System.currentTimeMillis();
		if (now - lastTimeRegen > delayRegen ) {
			if (hp < maxhp) {
				long crHit =(long)hp*maxhitDie/maxhp;
				int mauChenhLech = 0;
				if(crHit < hitDie ){
					mauChenhLech =(int)((long)maxhp*(hitDie - crHit)/maxhitDie);
					hp += mauChenhLech;
				}
				for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
					Char c = map.getAllPlayerInRegion(region).get(i);
					if (c.near(this, 320))
						c.sendMessage(MessageCreator.createMsgUpdateMpHp(this, mauChenhLech, 0,
								NameOptionItem.COLOR_ITEM_WHITE, "", "monster regen", -1));
				}
			}
			lastTimeRegen = now;
		}
		if(now - timeRestoreHit > 0){
			if(hitDie < maxhitDie){
				hitDie+=100;
				if(hitDie > maxhitDie)
					hitDie = maxhitDie;
			}
			timeRestoreHit = now + 3000;
		}
	}
	@Override
	public void subHp(int hp) {
		if(hitDie > 0){
			if(hp>=this.hp)
				hp /= 5;
		}
		this.hp-=hp;
		if(this.hp<0)
			this.hp=0;
		int mh=maxhitDie;
		if(mh<1)
			mh=1;
		if(hp > maxhp/mh){
			hitDie-=1;
		}
	}
	
	@Override
	public void move() {
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay && countMonsterMinion()<=0) {
//			if (idskill == TruCongThanh.idskillByHe[he][0]) {
//				bossDoSkill(TruCongThanh.idskillByHe[he][0],(byte)50,150,(short)-1,-1);
//				lastTimeAttack = now;
//				return;
//			}
			bossDoSkill(idskill,(byte)50,150,(short)-1,-1);
			lastTimeAttack = now;
		}
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu()||actor.isBatTubyPet())
			return 0;
		if(Map.r.nextInt(100)<10)
			return 0;// miss
		if(actor.isJustReviely())
			return 1;
		int finaldam = 0;
		finaldam = actor.getMaxHp() / 20;
//		switch(idSkill){
//		case 0: // dung tam
//			finaldam = /*actor.getMaxHp()*25/100*/1;
//			break;
//		case 7:// dung tam
//			finaldam = 1 ;
//			break;
//		case 11:
//		case 12:
//		case 13:
//		case 14:
//		case 15:
//		case 16:
//			finaldam = actor.getHp()-1;
//			break;
//		case 17:
//		case 18:
//		case 19:
//		case 20:
//		case 21:
//		case 22:
//			finaldam = actor.getMaxHp()*20/100;
//			finaldam+= finaldam*getPcUpDam()/Char.PC_DIV;
//			if(finaldam < 5000)
//				finaldam = 5000 * Util5L.getRandomMinMax(1000, 1500) / 1000;
//			break;
//		}
//		int pcGiamst= actor.getPcGiamSatThuongBoss(); ;
//		if(pcGiamst > 7000)
//			pcGiamst = 7000;
//		if(pcGiamst>0){
//			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
//		}
		if(actor.isHoThe5X()){
			EffectManager eff  = actor.hEffectServer.get(EffectManager.EFF_HO_THE_THUY_LIEN);
			int pcHapThu = eff.dam / 100;
			int newDame = finaldam*pcHapThu / 100;
			finaldam -= newDame;
			eff.damEff = newDame;
			actor.addDameHapThu(newDame);
		}
		return finaldam*Util5L.getRandomMinMax(1000, 1200)/1000;
	}
	
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return;
		}
		Char p = null;
		if (actor != null)
			p = ((Char) actor);
		
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		short idEffNhaDie = TruCongThanh.EFF_NHA_DIE[he][0];
		EffectManager efftg = new EffectManager();
		efftg.id = idEffNhaDie;
		efftg.type = EffectManager.TYPE_STAND;
		efftg.idActor = id;
		efftg.x = x / 16;
		efftg.y = y / 16;
		efftg.cat = cat;
		efftg.paintTop = 1;
		Message msg = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
				efftg.x, efftg.y, efftg.cat, efftg.paintTop);
		sendMessageToChar(msg);
		isDead=true;
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			p.addXpForClan(10000);
		} catch (Exception e) {
			e.printStackTrace();
		}
		bornTime = System.currentTimeMillis() + rebornTime;
		isDead = true;
		hp = 0;
		if(TranhDoatLanhTho.isTimeTranhDoatLanhTho()){
			ownTeam = (byte) p.getIdClan();
			Clan c = Clan.ALL_CLAN.get(p.getIdClan());
			if(c!=null){
				int idcd = Char.ID_CHIEM_KHU_4X;
				String text = "Bang chiếm khu 4x:";
				if(map.isMap5x()){
					idcd = Char.ID_CHIEM_KHU_5X;
					text = "Bang chiếm khu 5x:";
				}
				if(map.isMap6x()){
					idcd = Char.ID_CHIEM_KHU_6X;
					text = "Bang chiếm khu 6x:";
				}
				if(map.isMap7x()){
					idcd = Char.ID_CHIEM_KHU_7X;
					text = "Bang chiếm khu 7x:";
				}
				if(map.isMap8x()){
					idcd = Char.ID_CHIEM_KHU_8X;
					text = "Bang chiếm khu 8x:";
				}
				for(int i = 0;i<TranhDoatLanhTho.idMapLoad.length;i++){
					Map maptd = RealController.mapList.get(TranhDoatLanhTho.idMapLoad[i]);
					if(maptd!=null){
						maptd.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(text+c.alias_name,0, -1,idcd,0,-1),TranhDoatLanhTho.ID_REGION_WAR);
					}
				}
//				map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(text+c.alias_name,0, -1,idcd,0,-1),TranhDoatLanhTho.ID_REGION_WAR);
			}
			doChangeTemplate();
//		timeOwning = System.currentTimeMillis();
			CharCongThanh ch = TranhDoatLanhTho.hCongThanh.get(p.charDBID);
			if(ch!=null){
//				ch.addDameCongThanh(he, 50);
				ch.addPoint(100);
				sendMessage(MessageCreator.createServerNotifyWhite(Text.GET_DIEM_TICH_LUY_WAR.replace("#", "100")));
			}
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(
					(Text.PLAYER_CHIEM_TRU.replace("@",p.charname)
							.replace("$", map.nameMap)).replace("#",p.getClan().clan_name)));
		}
		}
	}
	
	@Override
	public void bossDoSkill(byte idSkill, byte nTarget, int RangeAtk, short idEff, int timeEff) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int nTagert = 0;
		try {
			int ahp = 0;
			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
				Char c = map.getAllPlayerInRegion(region).get(i);
				if (c.getHp() > 0 && !c.isCharBot() && c.isAvailable()){
					if(ownTeam==c.getIdClan())
						continue;
					if (c.near(this, RangeAtk) && nTagert < nTarget) {
						ahp = attackDam(c, idSkill, 0);
						ahp -= c.subAttacked(ahp,this);
						allTatget.add(c);
						if (ahp <= 0) {
							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
									Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
						}
						allDam.add(ahp);
						nTagert++;
					}
				}
			}
			if (allTatget.size() > 0) {
				EffectManager effAtTru = new EffectManager();
				effAtTru.id = TruCongThanh.EFF_ATTACK[he][0];
				effAtTru.type = EffectManager.TYPE_STAND;
				effAtTru.idActor = id;
				effAtTru.x = x / 16;
				effAtTru.y = y / 16;
				effAtTru.cat = cat;
				effAtTru.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
						effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
				sendMessageToChar(m2);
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
					addEffectAttack(TruCongThanh.EFF_ATTACK[he][1], tg,allDam.get(i));
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("trucong thanh giet 1");
					} else {
					}
					int backDam = 0;
					if (tg.haveBackDam()) {
						int pc = tg.getBackDam();
						backDam += ahp * pc / Char.PC_DIV;
					}
					if (backDam > 0) {
						hp -= backDam;
						hitDie--;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW,
								Text.PHAN_DON, "mons 1", EffectManager.ID_TEXT_PHAN_DON), region);
						if (hp <= 0)
							onDie(target, 1,target);
					}
				}
				m.cleanup();
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	
	}
	
	@Override
	public void doNormalAttack(long now, byte idskill) {
		int ntarget = 1;
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		try {
			allTatget.add(target);
			EffectManager effAtTru = new EffectManager();
			effAtTru.id = TruCongThanh.EFF_ATTACK[he][0];
			effAtTru.type = EffectManager.TYPE_STAND;
			effAtTru.idActor = id;
			effAtTru.x = x / 16;
			effAtTru.y = y / 16;
			effAtTru.cat = cat;
			effAtTru.paintTop = 1;
			Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
					effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
			sendMessageToChar(m2);
			int ahp = attackDam(target, idskill, 0);
			ahp -= target.subAttacked(ahp,this); // check option item cao cap
			if (ahp <= 0) {
				target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,
						NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
			}
			if(target.isKhangDonDanh()){
				int bd = target.khang_don_danh_pp(ahp);
				if(bd >= hp && getHitDie() > 0){
					bd = hp/5;
				}
				if(bd>0){
					if(countMonsterMinion()<=0){
						int nhit=(int)(bd*(long)getMaxHitDie()/getMaxHp());
						if(nhit>100)
							nhit=100;
						hp-=bd;
						if(hp<=0){
							hp=0;
							onDie(target, 0,null);
						}
						subHitDie(nhit,"longtru");
					}
					ahp = 0;
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
				}
			}
			allDam.add(ahp);
			addEffectAttack(TruCongThanh.EFF_ATTACK[he][1], target,ahp);
			Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
			m.dos.writeByte(1);
			m.dos.writeShort(id); // A
			m.dos.writeInt(this.hp);
			m.dos.writeByte(target.cat);
			m.dos.writeByte(ntarget);
			for (int i = 0; i < ntarget; i++) {
				m.dos.writeShort(allTatget.get(i).id);
				m.dos.writeInt(allDam.get(i));
				allTatget.get(i).hp -= ahp;
				if (allTatget.get(i).hp < 0) {
					allTatget.get(i).hp = 0;
				}
				m.dos.writeInt(allTatget.get(i).hp);
			}
			m.dos.writeByte(idskill);
			target.sendToNearPlayer(m);
			target.sendMessage(m);
			lastTimeAttack = now;
			if (target.hp <= 0) {
				target.onDie(target, -1,this);
				target.sendMenuDie("trucong thanh giet2");
			} else {
			}
			int backDam = 0;
			if (target.haveBackDam()) {
				int pc = target.getBackDam();
				backDam += ahp * pc / Char.PC_DIV;
			}
			if (backDam > 0) {
				hp -= backDam;
				hitDie--;
				map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW,
						Text.PHAN_DON, "mons 1", EffectManager.ID_TEXT_PHAN_DON), region);
				if (hp <= 0)
					onDie(target, 1,target);
			}
			m.cleanup();
		} catch (Exception e1) {
		}
	
	}
	
	private void addEffectAttack(short idEffectTg,LiveActor target,int dam){
		EffectManager efftg = new EffectManager();
		efftg.id = idEffectTg;
		efftg.type = EffectManager.TYPE_STAND;
		efftg.idActor = target.id;
		efftg.x = target.x / 16;
		efftg.y = target.y / 16;
		efftg.cat = target.cat;
		efftg.paintTop = 1;
		Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
				efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
		sendMessageToChar(m);
	}
	@Override
	protected byte getskillActtack() {
		int index = r.nextInt(TruCongThanh.idskillByHe.length);
		return TruCongThanh.idskillByHe[index][r.nextInt(TruCongThanh.idskillByHe[index].length)]/*r.nextInt(100)<50?TruCongThanh.idskillByHe[he][0]:TruCongThanh.idskillByHe[he][1]*/;
	}
	@Override
	public boolean isTruCongThanh() {
		return true;
	}
	@Override
	public void actorDie() {
		map.getRegion(region).monstersTemp.add(id);
		isDead = true;
		hp = 0;
		try {
			map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
		} catch (IOException e) {
		}
	}

	@Override
	public boolean canFocus(LiveActor p) {
//		if(ownTeam==-1)
//			return true;
//		return p.getIdClan()!=ownTeam;
		return true;
	}
	@Override
	public byte getTeamCT() {
		return ownTeam;
	}
	String nameTemp;
	public void doChangeTemplate(){
		if(ownTeam>-1){
//			MonsterTemplate mons=Map.monsterTemplates.get(getMonsterTemplate().idTemplateChange[ownTeam]);
//			type=mons.id;
//			this.idTemplate = mons.id;
			MonsterTemplate tp = getMonsterTemplate();
			Clan cl = Clan.ALL_CLAN.get((int)ownTeam);
			if(cl!=null){
				tp.name = nameTemp +" "+cl.clan_name;
				cl.doTrieuHoi = false;
			}
			Message m=new Message(CMD_SERVER.MONSTER_TEMPLATE);
			try {
				m.dos.writeShort(1);
				m.dos.writeUTF(tp.name);
				m.dos.writeShort(tp.id);
				m.dos.writeShort(tp.idImg);
				m.dos.writeByte(tp.typeMove);
				m.dos.writeShort(tp.idEff);
				m.dos.writeByte(tp.idShadow);
				m.dos.writeByte(Boss.bossIDTemplate.length);
			} catch (Exception e) {
			}
			for(int i = 0;i<map.getAllPlayerInRegion(region).size();i++){
				Char p = map.getAllPlayerInRegion(region).get(i);
				if(p!=null)
					p.sendMessage(m);
			}
		}
	}
	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return super.getName();
	}
	@Override
	public int getPcUpDam() {
		return 0;
	}
	@Override
	public boolean isTruTrungTam() {
		return true;
	}
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
	}
	@Override
	public int getPointHoatDong(Char p) {
		return 0;
	}
	@Override
	public boolean isGlobalBoss() {
		return true;
	}
	@Override
	public void setRebornTime(int time) {
		rebornTime = time;
	}
	@Override
	public boolean isLongTru() {
		return true;
	}
}
