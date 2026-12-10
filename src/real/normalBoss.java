package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.PartyHandler;
import util.Util5L;
import data.CharChientruong;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.SpawnBoss;
import data.Text;

public class normalBoss extends Boss {

	public normalBoss() {
	}
	public normalBoss(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
		moveDelay = 250;
	}
	public Vector<LiveActor>monsMinion=new Vector<LiveActor>();
	public static final short[] dameLV = { 300, 700, 1500, 2000, 3500, 5000, 7000, 10000,15000 };
	public static final byte[] numberItem = { 7, 10, 12, 15, 17, 20, 25, 30 };
//	long timeSummon;
//	int timeExist = 60; // phut
	public byte nNglPhiPhong = 20;
	public normalBoss(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y);
		hp = maxhp = (50 * 20 * dameLV[lv / 10 - 2]);
//		maxxp = 200000 * lv / 10;
		xp = 33300 * lv / 10;
		level = (short) lv;
		reghp = 2;
		lastTimeRegen = System.currentTimeMillis();
//		timeSummon = System.currentTimeMillis() + (timeExist * 300 * 1000);
	}
	long lastTimeDoSkill;
	public byte skill[] = { 0, 0, 0, 7, 0, 0 };
	static long delaySummonSkill = 45000;
	int SkillDelay = 7000;
	long lastTimeDoSummon;
	long timeSkillHalloween = System.currentTimeMillis()+30000; 
	short idAttacker = -1;
	public static final byte[] colorNglPP = {0,2,3,1,4,1,3,2,4,0,2,3,4,0,1,1,0,4,2,3,2,4,0,1,3,0,4,1,3,2,3,2,4,1,0}; // 30
	@Override
	public void update() {
		/*if (DeadorAlive()){
			bienmat();
			return;
		}*/
		EffectManager ef = null;
//		System.out.println(region+" >> "+ getMonsterTemplate().id+" UPDATE NE: "+isDead+" "+x/16+" > "+y/16+" >> "+id);
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				// System.err.println("DAM DOC: "+ef.poisonDam);
				try {
					long exp=getXpReceive(ef.damEff, level, null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p.isBot==-1&&!p.isCharBot()){
								int pc=pp.dam*100/ef.damEff;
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
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(/*ef.id_cPoison*/idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(idAttacker);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
					all_char_poison.removeAllElements();
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
					// sendMessage(MessageCreator.createMsgUpdateMpHp(this,
					// -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, ""));
					// sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(this,
					// -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, ""));
				}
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
		doSumonCuop();
		/*if (doSummon) {
			summonMinions(43);
		}*/
		if (target == null) {
			move();
		} else {
			doAttack();
		}
		monster_regen();
		doSummon = false;
	}
	public void doAttack(){
		if (target!=null&&(target.getSession() == null || (/*target.getSession() != null && */target.getSession().exit))) {
			target = null;
			x = default_x;
			y = default_y;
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
			if (target.hp > 0) {
				move();
				attack(getskillActtack());
			}
		} else {
			move();
		}
	}
	public long timeWaitSumonMinion=0;
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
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
			if (now - lastTimeDoSummon > delaySummonSkill && /*map.getRegion(region).nMinions*/monsMinion.size() < 20) {
				lastTimeAttack = now;
				lastTimeDoSummon = now;
				lastTimeDoSkill = now;
				timeWaitSumonMinion=System.currentTimeMillis()+2500;
				prepareToSummonMinions();
				return;
			}
			if (idskill == 7) {
//				SkillDelay = Util5L.getRandomMinMax(8000, 12000);
				if (now - lastTimeDoSkill > SkillDelay) {
					bossDoSkill((byte)7,(byte)10,120,EffectManager.EFF_BONG,10000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;
				}
			}
			doNormalAttack(now, (byte)0);
		}
	}

	public void bossDoSkill(byte idSkill) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		try {
			int ahp = 0;
			int nTagert = 0;
			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
				LiveActor c = map.getAllPlayerInRegion(region).get(i);
				if (c.getHp() > 0)
					if (c.near(this, 120) && nTagert < 11) {
						ahp = attackDam(c, 6, 0);
						allTatget.add(c);
						if (ahp <= 0) {
							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
									Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
						}
						allDam.add(ahp);
						nTagert++;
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
					int timeBong = 10000;
					if (tg.getHp() > 0) {
						if (tg.hEffectServer.get(EffectManager.EFF_BONG) == null) {
							EffectManager eff = new EffectManager();
							eff.id = EffectManager.EFF_BONG;
							eff.timeExist = System.currentTimeMillis() + timeBong;
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = tg.id;
							eff.x = tg.x;
							eff.y = tg.y;
							eff.cat = tg.cat;
							tg.doAddEffect(eff, null,timeBong);
							eff.paintTop = 1;
							Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type,
									eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
							tg.sendMessage(m1);
							tg.sendToNearPlayer(m1);
						}
					}
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("normal boss giet 1");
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
	
	public void bossDoSkill(byte idSkill,byte nTarget,int RangeAtk,short idEff, int timeEff){
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int nTagert = 0;
		try {
			int ahp = 0;
			Vector<Char>allplayer=map.getAllPlayerInRegion(region);
			for (int i = 0; i < allplayer.size(); i++) {
				LiveActor c = allplayer.get(i);
				if (c.getHp() > 0 && !c.isCharBot())
					if (c.near(this, RangeAtk) && nTagert < nTarget) {
						ahp = attackDam(c, idSkill, 0);
						ahp -= c.subAttacked(ahp,this);/*target.subAttacked(ahp,target);*/
						allTatget.add(c);
						if (ahp <= 0) {
							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
									Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
						}
						if(c.isKhangDonDanh()){
							int bd = c.khang_don_danh_pp(ahp);
							if(bd>0){
								if(countMonsterMinion()<=0){
								if(bd >= hp && getHitDie() > 0){
									bd = hp/5;
								}
								int nhit=(int)(bd*(long)getMaxHitDie()/getMaxHp());
								if(nhit>100)
									nhit=100;
								hp-=bd;
								if(hp<=0){
									hp=0;
									onDie(c, 0,null);
								}
								subHitDie(nhit,"bossdoskill normal boss");
								}
								ahp = 0;
								map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
							}
						}
						allDam.add(ahp);
						nTagert++;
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
					if(idEff>0){
						if (!tg.isKimChungTrao() && !tg.isKhangHieuUngTT()) {
							int timeEffect = timeEff;
							if (tg.getHp() > 0) {
								if (tg.hEffectServer.get(idEff) == null) {
									EffectManager eff = new EffectManager();
									eff.id = idEff;
									eff.timeExist = System.currentTimeMillis() + timeEffect;
									eff.type = EffectManager.TYPE_AT_ACTOR;
									eff.idActor = tg.id;
									eff.x = tg.x;
									eff.y = tg.y;
									eff.cat = tg.cat;
									if(idEff == EffectManager.EFF_BONG || idEff == EffectManager.EFF_BONG_QUAI){
										eff.dam = eff.damEff = allDam.get(0)/10;
										eff.id_cPoison = id;
										eff.timeStart = System.currentTimeMillis();
									}
									tg.doAddEffect(eff, null,timeEffect);
									eff.paintTop = 1;
									Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
											eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
									tg.sendMessage(m1);
									tg.sendToNearPlayer(m1);
								}
							}
						}
					}
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("normal boss giet 2");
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
	
	public void doNormalAttack(long now,byte idskill){
		int ntarget = 1;
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		try {
			allTatget.add(target);
			// Dung cho client cu
			int ahp = attackDam(target, idskill, 0);
			ahp -= target.subAttacked(ahp,this); // check option item cao cap
			if (ahp <= 0) {
				target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,
						NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
			}
			if(target.isKhangDonDanh()){
				int bd = target.khang_don_danh_pp(ahp);
				if(bd>0){
					if(countMonsterMinion()<=0){
					if(bd >= hp && getHitDie() > 0){
						bd = hp/5;
					}
					int nhit=(int)(bd*(long)getMaxHitDie()/getMaxHp());
					if(nhit>100)
						nhit=100;
					hp-=bd;
					if(hp<=0){
						hp=0;
						onDie(target, 0,null);
					}
					subHitDie(nhit,"doNormalAttack normalboss");
					}
					ahp = 0;
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
				}
			}
			allDam.add(ahp);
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
				allTatget.get(i).setThucDay();
				try{
					allTatget.get(i).doPhanKich((Char)allTatget.get(i), this);
				}catch(Exception e){
				}
			}
			m.dos.writeByte(idskill);
			target.sendToNearPlayer(m);
			target.sendMessage(m);
			lastTimeAttack = now;
			if (target.hp <= 0) {
				target.onDie(target, -1,this);
				target.sendMenuDie("normal boss giet 3");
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
	
	protected byte getskillActtack() {
		return skill[3];
	}
	public void bienmat(){
		if(!isDead){
			isDead=true;
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			removeAllEff();
//			SpawnBoss.TimerBossDie = System.currentTimeMillis();
			map.getRegion(region).monstersTemp.add(id);
			Database.instance.saveOrtherLog("", "boss", "bien mat "+getName(), "bossdie");
		}
		try {
			for(int i=0;i<monsMinion.size();i++){
				try {
					monsMinion.get(i).onDie(null, 10000, null);
				} catch (Exception e) {
				}
			}
				monsMinion.removeAllElements();
		} catch (Exception e) {
		}
		map.getRegion(region).removeMonster(this);
		map.getRegion(region).resetIdgen();
	}
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		if(getHitDie()>0){
			hp=(int)(getHitDie()*(long)getMaxHp()/getMaxHitDie());
			isDead=false;
			return;
		}
		synchronized (this) {
			// huy het toan bo quai
			removeAllEff();
			
			Char p = null;
			if (actor != null)
				p = ((Char) actor);
			if (isDead) {
				if (p != null) {
					p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
				}
				return;
			}
			for(int i=0;i<monsMinion.size();i++){
				try {
					monsMinion.get(i).onDie(actor, 10000, actor);
					
				} catch (Exception e) {
				}
			}
			monsMinion.removeAllElements();
			
			if (actor == null) {
				try {
					map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
				} catch (IOException e) {
				}
				return;
			}
			p.checkfinishQuestKillBoss();
			Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
			if(pt!=null){
				p.checkFinishQuestKillBossParty(pt);
			}
			hp=0;
			Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss "+getName()+" luc "+System.currentTimeMillis()+" reason "+reason, "bossdie");
//		SpawnBoss.TimerBossDie = System.currentTimeMillis()+480*60000;
			bornTime=System.currentTimeMillis()+480*60000;
			map.getRegion(region).monstersTemp.add(id);
			map.getRegion(region).resetIdgen();
			map.getRegion(region).haveboss=false;
			nNglPhiPhong = 20;
			String info = p.getName()+" thành công tiêu diệt "+ getName();
			Map.sendMsgAllCharServer(
					MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
			Message m = null;
			try {
				m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				if (reason != 5) {
					int rd = Map.r.nextInt(100);
					if (rd > 40) {
						short typeRuong;
						if (rd < 70)
							typeRuong = ItemTemplate.RUONG_VANG;
						else
							typeRuong = ItemTemplate.RUONG_BAC;
						
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(typeRuong);
						Item it = new Item(itemtemplate);
						if (it != null) {
							if(p.map.isMapPhoBan())
								Database.instance.saveOrtherLog("", p.charname, "nhan ruong "+it.getName()+" > co phi hay ko: "+p.isPhoBanMatPhi(), "nhanruong");
							if(p.isPhoBanMatPhi()){
								ItemOption op=new ItemOption(NameOptionItem.XU_NHAN_X, 2, 0);
								it.allOptionItem.put(NameOptionItem.XU_NHAN_X, op);
							}
							it.x = x;
							it.y = y;
							it.belong = p.userID;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					// rot da cuong hoa cap 1
					if(level>11){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_1);
						Item it = new Item(itemtemplate);
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.belong = p.userID;
						it.quantity=1;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					// rot bua bao ho
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:100)&&level>11){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO);
						Item it = new Item(itemtemplate);
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.belong = p.userID;
//					it.lock=1;
						it.quantity=1;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
						Database.instance.saveOrtherLog("",actor.getName(), "nhan duoc bua bao ho tu boss.SL:"+it.quantity,"dropbuabh");
					}
					short idBookSkill[]={159,164,171,176,181};
					short idBookSkill5x[]={412,413,414,415,416};
					if(Map.r.nextInt(100)<70){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill[Map.r.nextInt(idBookSkill.length)]);
						if(level>=50){
							itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill5x[Map.r.nextInt(idBookSkill5x.length)]);
						}
						Item it = new Item(itemtemplate);
						it.x = x;
						it.y = y;
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					short idBookSkill6x[] = {723,724,725,726,727};
					if(Map.r.nextInt(100) < 1){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill6x[Map.r.nextInt(idBookSkill6x.length)]);
						Item it = new Item(itemtemplate);
						it.x = x;
						it.y = y;
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					for (int i = 1; i < numberItem[level / 10 - 2] - 7; i++) {
						short typeItem = -1;
						byte color = -1;
						int rate = Map.r.nextInt(100);
						if(rate < 5)
							typeItem = ItemTemplate.BUA_DIET_MA;
						else if(rate < 10)
							typeItem = ItemTemplate.LENH_BAI_GIA_TOC;
						else{
							typeItem = 0;
							int rd1 = r.nextInt(100);
							if (rd1 < 10){
								color = ItemOption.COLOR_ORANGE; // do cam
							}else if (rd1 < 25){
								color = ItemOption.COLOR_VIOLET; // do tim
							}else 
								color = ItemOption.COLOR_YELLOW;
						}
						if(typeItem > 0){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(typeItem);
							Item it = new Item(itemtemplate);
							it.x = x;
							it.y = y;
							it.colorName = 0;
							it.belong = p.userID;
							if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}else if(typeItem > -1){
							Item it = Map.dropItem(level,color, p.classID);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = (byte)color;
								it.belong = p.userID;
								if(r.nextInt(100)<50){
									it.level+=5;
								}
								int plusRate = Map.r.nextInt(100);
								if(plusRate < 5)
									it.plus = 3;
								else if(plusRate < 20)
									it.plus = 2;
								else if(plusRate < 50)
									it.plus = 1;
								else 
									it.plus = 0;
								it.createOptionItem();
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
					}
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:700)&&level>11/*&&Map.abs(p.lvDetail.lv-level)<=3*/){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
						Item it = new Item(itemtemplate);
						it.x = x;
						it.y = y;
						it.quantity=r.nextInt(5)+1;
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:100)&&level>11/*&&Map.abs(p.lvDetail.lv-level)<=3*/){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10);
						Item it = new Item(itemtemplate);
						it.x = x;
						it.y = y;
						it.quantity=1;
//					it.lock=1;
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					int[][] vitriRoiTien = {{x,y},{x-32,y-16},{x+32,y-16},{x-32,y+16},{x+32,y+16}};
					for(int i = 0; i < 5;i++){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)155);
						Item it = new Item(itemtemplate);
						it.x = vitriRoiTien[i][0];
						it.y = vitriRoiTien[i][1];
						it.colorName = 0;
						it.belong = p.userID;
						it.isItemBoss=true;
						it.quantity= (Map.r.nextInt(2)+1) * 20000;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(EventTrungThu.isEventTrungThu()){
						short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
						Item it = new Item(itemtemplate);
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.belong = p.userID;
						it.quantity=10 *(level / 10 - 2);
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}	
					}
					if(Map.r.nextInt(100)<10){
						int pc=r.nextInt(100);
						int idtem=ItemTemplate.TRUNG_TIEN_HAC;
						if(pc<3){
							idtem=ItemTemplate.TRUNG_HEO_RUNG;
						}else if(pc<23)
							idtem=ItemTemplate.TRUNG_SOI;
						Item it = Map.dropTrungThuCuoi(idtem);
						it.x = x;
						it.y = y;
						it.setQuantity(1);
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(Map.r.nextInt(100) < 20)
						ItemTemplate.RoiManhAn(actor,ItemTemplate.MANH_AN_HV_2_WHITE);
					if(EventHalloween.isEventHalloween()){
						for(int i=0;i<10;i++){
							Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BI_MA)); 
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.isItemBoss=true;
							it.belong = p.userID;
							it.quantity=1;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}	
						}
					}
					if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){
						short idNguyenLieu[] = { ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS, ItemTemplate.BANH_GS };
						Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
						itemnoel.x = x + Map.r.nextInt(10);
						itemnoel.y = y + Map.r.nextInt(10);
						itemnoel.colorName = 0;
						itemnoel.belong = p.userID;
						itemnoel.quantity = 10*(level / 10 - 2);
						if (map.addItemDrop(itemnoel, actor))
						{actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
						actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
						actor.addItemAutoGet(itemnoel);
						}
					}
					if(Map.r.nextInt(100)<80){
						short iditem[]={ItemTemplate.MANH_BI_KIP_8X_2};
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
						khoa.x = x + Map.r.nextInt(10);
						khoa.y = y + Map.r.nextInt(10);
						khoa.belong = p.userID;
						if (map.addItemDrop(khoa,actor)) {
							actor.addItemAutoGet(khoa);
						}
					}
					dropNguyenLieuPhiPhong(p);
					for(int i = 0; i < (level/10-2) * 5; i++){
						EventWorldCup.dropToken(p, EventWorldCup.BOSS);
					}
					if(EventNguuLangChucNu.isEventNguuLangChucNu()){
						if(EventNguuLangChucNu.isTimeBoss()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
								actor.addItemAutoGet(khoa);
							}
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$",this.getName())));
							Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu boss","getkhoavn");
						}
					}
					if(EventNguuLangChucNu.isEventGioTo()){
						if(EventNguuLangChucNu.isTimeBoss()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
								actor.addItemAutoGet(khoa);
							}
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$",this.getName())));
							Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu boss","getkhoavn");
						}
					}
					Item petSkill = Map.dropPetBookSkill(level);
					if(petSkill!=null){
						petSkill.x = x + Map.r.nextInt(10);
						petSkill.y = y + Map.r.nextInt(10);
						petSkill.belong = p.userID;
						if (map.addItemDrop(petSkill,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, petSkill));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, petSkill));
							actor.addItemAutoGet(petSkill);
						}
						Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+petSkill.getName(),"droppetbk");
					}
					if(Map.r.nextInt(100)<100){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.THEP_TINH_LUYEN));
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.isItemBoss=true;
						it.belong = p.userID;
						it.quantity=1;
						if (map.addItemDrop(it,actor)) {
							actor.sendMessage(Char.writeActorPos((Char) actor, it));
							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						}	
					}
					if(Map.r.nextInt(100)<5){
						Item it = Map.dropBiPho();
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.isItemBoss=true;
						it.belong = p.userID;
						it.quantity=1;
						if (map.addItemDrop(it,actor)) {
							actor.sendMessage(Char.writeActorPos((Char) actor, it));
							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						}	
					}
					if(EventTet.isEventTet()){
						Item vongkimco = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.VONG_KIM_CO));
						vongkimco.x = x+Map.r.nextInt(20);
						vongkimco.y = y+Map.r.nextInt(20);
						vongkimco.belong = p.userID;
						vongkimco.lock = 1;
						if (map.addItemDrop(vongkimco,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, vongkimco));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, vongkimco));
							actor.addItemAutoGet(vongkimco);
						}
						if(Map.r.nextInt(100)<10){
							Item cd = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIEU_CONG_DUC));
							cd.x = x + Map.r.nextInt(10);
							cd.y = y + Map.r.nextInt(10);
							cd.isItemBoss=true;
							cd.belong = p.userID;
							cd.quantity=1;
//							short[] pointcd = {-1,-2,20,50};
							short[] pointcd = {1,10,20,50};
							int[] pc = {80,10,8,2};
							if(p.diemCongDuc>=700){
								pc = new int[]{800,100,2,1};
							}
//							int[] pc = {10,1,2000,100};
//							if(p.diemCongDuc>150)
//								pc = new int[]{0,0,2000,100};
							int index = Util5L.getIndexRandom(pc);
							int diem = pointcd[index];
							if(diem > 0){
								ItemOption op = new ItemOption(NameOptionItem.DIEM_CONG_DUC);
								op.setValue(diem);
								cd.allOptionItem.put(op.getIDname(), op);
							}else{
								ItemOption op = new ItemOption(NameOptionItem.DIEM_CONG_DUC_X);
								op.setValue(diem==-1?2:3);
								cd.allOptionItem.put(op.getIDname(), op);
							}
							if (map.addItemDrop(cd,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, cd));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, cd));
								actor.addItemAutoGet(cd);
							}
						}
					}
				}
				if (map != null)
					map.sendAllPlayerInRegion(m, p.region);
				p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
				Map.addXPForCharNoItem(p, 500000 *( level / 10 - 2), true);
			} catch (Exception e) {
				e.printStackTrace();
			}
			isDead = true;
			hp = 0;
			SpawnBoss.setTimeLiveBoss(idTemplate, System.currentTimeMillis()+480*60000, region);
		}
	}

	@Override
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 32)
					if (x < target.x) {
						xx = /* target.x */x + 32;
					} else {
						xx = /* target.x */x - 32;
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
					// target=null;
					// x=default_x;
					// y=default_y;
				}
			} else {
				int xx = x + r.nextInt() % dmove;
				int yy = y + r.nextInt() % dmove;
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
						// moveTo(xx,yy);
					} else {
						target = null;
						x = default_x;
						y = default_y;
					}
				}
			}

			if (Math.abs(x - default_x) > 150 || Math.abs(y - default_y) > 150) {
				target = null;
				x = default_x;
				y = default_y;
			}
			lastTimeMove = now;
			moved = true;
		}
	}

//	private void prepareToSummonMinions() {
//		EffectManager eff1 = new EffectManager();
//		eff1.id = EffectManager.EFF_SKILLSUMMON;
//		eff1.timeExist = System.currentTimeMillis() + 2500;
//		eff1.type = EffectManager.TYPE_AT_ACTOR;
//		eff1.idActor = id;
//		eff1.x = x;
//		eff1.y = y;
//		eff1.cat = cat;
//		doAddEffect(eff1, null);
//		Message m1 = MessageCreator.createMsgDynamicNewEffect(eff1.id, eff1.getTimeExist(), eff1.type, eff1.idActor,
//				eff1.x, eff1.y, eff1.cat, eff1.paintTop);
////		tg.sendMessage(m1);
////		tg.sendToNearPlayer(m1);
//		sendMessageToChar(m1);
//	}

	@Override
	public void removeMonsterMinion(LiveActor mons) {
		monsMinion.remove(mons);
		if(monsMinion.size()<=0){
			map.getRegion(region).resetIdgen();
		}
	}
	@Override
	public void doSumonCuop() {// tao ra monster con cho nay
		if(System.currentTimeMillis()-timeWaitSumonMinion>=0&&timeWaitSumonMinion>0){
			timeWaitSumonMinion=0;
			int nM = 20-monsMinion.size();// so luong minion con co the tao
			if(nM<=0)
				return;
			int nran=Util5L.getRandomMinMax(5, 10);
			if(nM>nran)
				nM=nran;
			for (int i = 0; i < nM; i++) {
				MonsterTemplate mtTemplate = Map.monsterTemplates.get(43);
				Monster mt = new MonsterMinion(map, mtTemplate, default_x+Map.r.nextInt(4)*Map.size, default_y+Map.r.nextInt(4)*Map.size);
				mt.id = (short) map.getRegion(region).genIDBoss();
				mt.region = region;
				setMinionInfo(mt);
				mt.setOwner(this);
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_POS_SUMMON;
				eff.timeExist = System.currentTimeMillis();
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = mt.id;
				eff.x = mt.x / 16;
				eff.y = mt.y / 16;
				eff.cat = mt.cat;
			//	mt.doAddEffect(eff, null);
				eff.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop);
				for (int j = 0; j < map.getAllPlayerInRegion(region).size(); j++) {
					Char c = map.getAllPlayerInRegion(region).get(j);
					if (c.near(this, 320)) {
						c.sendMessage(m2);
					}
				}
				map.getRegion(region).doAddMonster(mt);
				monsMinion.add(mt);
			}
		}
		
	}
	public void summonMinions(int idMonsterTemplate) {
		/*byte nRandom = (byte) Util5L.getRandomMinMax(5, 10);
		byte nM = 0;
		if(map.getRegion(region).nMinions<0)
			map.getRegion(region).nMinions=0;
		
		if (map.getRegion(region).nMinions + nRandom <= 20) {
			map.getRegion(region).nMinions += nRandom;
			nM = nRandom;
		} else {
			nM = (byte) (20 - map.getRegion(region).nMinions);
			map.getRegion(region).nMinions = 20;
		}
		Vector<Position> vMTPosition = new Vector<Position>();
		for (int posx = x - 80; posx < x + 80; posx += 32) {
			for (int posy = y - 80; posy < y + 80; posy += 32) {
				if (RightPosition(posx, posy)) {
					if(posx/16  > 0 && posx/16 < map.w && posy/16 > 0 && posy/16 < map.h ){
						Position pos = new Position(posx / 16, posy / 16);
						vMTPosition.add(pos);
					}
				}
			}
		}
		Vector<Position> vPos = (Vector<Position>) vMTPosition.clone();
		if (vPos.size() < nM) {
			byte nPosThieu = (byte) (nM - vPos.size());
			for (byte l = 0; l < nPosThieu; l++) {
				Position ps = new Position(x + Map.r.nextInt(20), y + Map.r.nextInt(20));
				vPos.add(ps);
//				System.err.println("bo sung vi tri vao!!!");
			}
		}
		for (int i = 0; i < nM; i++) {
			MonsterTemplate mtTemplate = Map.monsterTemplates.get(idMonsterTemplate);
			Position ps = vPos.remove(Map.r.nextInt(vPos.size()));
			Monster mt = new MonsterMinion(map, mtTemplate, ps.x * 16, ps.y * 16);
			mt.id = (short) map.getRegion(region).genIDBoss();
			mt.region = region;
			setMinionInfo(mt);
			EffectManager eff = new EffectManager();
			eff.id = EffectManager.EFF_POS_SUMMON;
			eff.timeExist = System.currentTimeMillis();
			eff.type = EffectManager.TYPE_STAND;
			eff.idActor = mt.id;
			eff.x = mt.x / 16;
			eff.y = mt.y / 16;
			eff.cat = mt.cat;
		//	mt.doAddEffect(eff, null);
			eff.paintTop = 1;
			Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
					eff.x, eff.y, eff.cat, eff.paintTop);
			for (int j = 0; j < map.getAllPlayerInRegion(region).size(); j++) {
				Char c = map.getAllPlayerInRegion(region).get(j);
				if (c.near(this, 320)) {
					c.sendMessage(m2);
				}
			}
			map.getRegion(region).minions.add(mt);
//			id++;
		}*/
	}

	@Override
	public boolean isBoss() {
		return true;
	}

	@Override
	public int getTimeReborn() {
		return -1;
	}

	public boolean RightPosition(int x, int y) {
		try {
			return (((map.type[(y >> 4) * map.w + (x >> 4)] & 2) != 2));
		} catch (Exception e) {

		}
		return false;
	}

	
	public boolean DeadorAlive() {
		/*if (System.currentTimeMillis() - timeSummon >= 0){
			return true;
		}*/
		return false;
	}

	@Override
	public boolean isBoss76() {
		return true;
	}
	
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong())
			return 0;// miss
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		int dam[] = getDame(idSkill, null);
		int khang[] = actor.getKhang(he);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
//		 System.out.println("DAM quai TAN CONG: "+dam[0]+" >> "+damhe);
		int finaldam = dam[0] + damhe;
		long pcsubdam=getPcSubDam(actor);
		
		int pcUpdam=getPcUpDam()+getPcUpDam(actor);
		if(actor.isBong()){
			finaldam*=2;
		}
		finaldam+=finaldam*pcUpdam/100;
		if(isSuyYeu())
			finaldam/=2;
		int triettieust=actor.getTrietTieuSatThuong();
		if(finaldam>0)
			finaldam-=triettieust;
		if(pcsubdam>=100)
			finaldam=1;
		else finaldam-=(finaldam*pcsubdam)/100;
		int pcGiamst=actor.getPcGiamSatThuong();
		pcGiamst += actor.getPcGiamSatThuongBoss();
		if(pcGiamst > 7000)
			pcGiamst = 7000;
		int pcGiamstPet=actor.getGiamSatThuongByPet();
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		if(pcGiamstPet>0){
			finaldam-=(finaldam*pcGiamstPet/Char.PC_DIV);
		}
		long pcBaoHo=actor.getPcBaoHo();
		if(pcBaoHo>0){
			finaldam-=(finaldam*pcBaoHo/Char.PC_DIV);
		}
		int mpchuyen=actor.getMpChuyenHoaFromDam(finaldam);
		finaldam-=mpchuyen;
		actor.subMp(mpchuyen);
		/*int pcKhangst = actor.getPcGiamSatThuongQuai();
		if(pcKhangst > 0){
			finaldam-=(finaldam*pcKhangst/Char.PC);
		}*/
		if(actor.isHoThe5X()){
			EffectManager eff  = actor.hEffectServer.get(EffectManager.EFF_HO_THE_THUY_LIEN);
			int pcHapThu = eff.dam / 100;
			int newDame = finaldam*pcHapThu / 100;
			finaldam -= newDame;
			eff.damEff = newDame;
			actor.addDameHapThu(newDame);
		}
		return finaldam;

		// return super.attackDam(actor, idSkill, idEff);
	}
	
	byte nItemDrop = 7;
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
		if(p == null)
			return;
		if(isDead)
			return;
		if(idAttacker != p.id)
			idAttacker = p.id;
		if(getHp() <= getMaxHp()*nItemDrop/10){
			nItemDrop--;
			byte color = -1;
			int rd1 = r.nextInt(100);
			if (rd1 < 5) {
				color = ItemOption.COLOR_ORANGE; // do cam
			} else if (rd1 < 15) {
				color = ItemOption.COLOR_VIOLET; // do tim
			} else
				color = ItemOption.COLOR_YELLOW;

			Item it = Map.dropItem(p.lvDetail.lv, color, p.classID);
			if (it != null) {
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.colorName = (byte) color;
				it.belong = p.userID;
				if (r.nextInt(100) < 50) {
					it.level += 5;
				}
				int plusRate = Map.r.nextInt(100);
				if (plusRate < 5)
					it.plus = 3;
				else if (plusRate < 20)
					it.plus = 2;
				else if (plusRate < 50)
					it.plus = 1;
				else
					it.plus = 0;
				it.createOptionItem();
				if (Map.checkItemGetAuto((Char) p, it) && map.addItemDrop(it,p)) {
//					p.sendMessage(Char.writeActorPos((Char) p, it));
//					p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
					p.addItemAutoGet(it);
				}
			}			
		}
		if(hitDie <= maxhitDie/20 * (nNglPhiPhong - 1) && hitDie > 0){
			Item it = Map.dropNglPhiPhongRanDom(normalBoss.colorNglPP[nNglPhiPhong]);// chien truong
			it.x = x + Map.r.nextInt(32);
			it.y = y + Map.r.nextInt(32);
			it.belong = p.userID;
			it.isItemBoss = true;
			if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//				p.sendMessage(Char.writeActorPos((Char) p, it));
//				p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
				p.addItemAutoGet(it);
			}
			nNglPhiPhong--;
		}
	}
	@Override
	public int countMonsterMinion() {
		return monsMinion.size();
	}
	public void regenMP(){
	}
	public void bien_nguoi_thanh_bi(Char target){
		
		/*EffectManager eff1 = new EffectManager(); 
		eff1.id = EffectManager.EFF_START_SKILL_BI;
		eff1.timeExist = System.currentTimeMillis();
		eff1.type = EffectManager.TYPE_STAND;
		eff1.idActor = target.id;
		eff1.x = target.x / 16;
		eff1.y = target.y / 16;
		eff1.cat = target.cat;
		Message m1 = MessageCreator.createMsgDynamicNewEffect(eff1.id, eff1.getTimeExist(), eff1.type, eff1.idActor,
				eff1.x, eff1.y, eff1.cat, eff1.paintTop);
		sendMessageToChar(m1);
		EffectManager eff = new EffectManager(); // effect tai target
		eff.id = EffectManager.EFF_BI_MA;
		eff.timeExist = System.currentTimeMillis() + 30000;
		eff.type = EffectManager.TYPE_AT_ACTOR;
		eff.idActor = target.id;
		eff.x = target.x;
		eff.y = target.y;
		eff.cat = target.cat;
		target.doAddEffect(eff, null);
		Message msg = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
				eff.x, eff.y, eff.cat, eff.paintTop);
		target.sendMessage(msg);
		target.sendCharInfo2Near();
		target.sendToNearPlayer(msg);*/
		try {
			target.doBienHinh(3000);
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
		try{
			m.dos.writeByte(1);
			m.dos.writeShort(id); // A
			m.dos.writeInt(this.hp);
			m.dos.writeByte(target.cat);
			m.dos.writeByte(1);
			for (int i = 0; i < 1; i++) {
				m.dos.writeShort(target.id);
				m.dos.writeInt(0);
				m.dos.writeInt(0);
			}
			m.dos.writeByte(0);
			target.sendToNearPlayer(m);
			target.sendMessage(m);
			m.cleanup();
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public void addPointForTeam(Vector<CharChientruong> team, int point,Char p,int idRegion,int mapid){
		if(team != null && team.size() > 0){
			for(int i =0;i<team.size();i++){
				if(team.get(i).userId!=p.userID){
					Char c=CharManager.instance.getByUserID(team.get(i).userId);
					/*if(c==null){
						c=CharManager.instance.getByUserIDOut(team.get(i).userId);
					}*/
					if(c!=null&&c.map.isMapMineral()&&c.map.mapId!=Map.ID_MAP_CHO_CT&&c.map.mapId!=Map.ID_MAP_CHO_CT2){
						if (System.currentTimeMillis() - c.lastTimeAtack <= 30000) {
							if(c.region==idRegion&&c.mapID==mapid||idRegion==-1){// neu la ngu hanh dan thi fai cung map va cung khu moi dc them diem
								team.get(i).clanWar_point += point;
								c.clanWar_point += point;
							}
						}
					}
				}
			}
		}
	}
	@Override
	public int getpointByDanhHieu(Char p) {
		return 300;
	}
	public void dropNguyenLieuPhiPhong(Char p){
		if(!Map.onpp){
			p.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng đang phát triển"));
			return;
		}
		for(byte i = 4;i>=0;i--){
			Item it = Map.dropNglPhiPhongRanDom(i);// chien truong
			it.x = x + Map.r.nextInt(10);
			it.y = y + Map.r.nextInt(10);
			it.belong = p.userID;
			if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//				p.sendMessage(Char.writeActorPos((Char) p, it));
//				p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
				p.addItemAutoGet(it);
			}
		}
	}
	@Override
	public void addMonsterMinion(LiveActor mt) {
		monsMinion.add(mt);
	}
}
