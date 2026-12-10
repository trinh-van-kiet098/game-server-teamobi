package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.SkillTemplate;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class Boss extends Monster {

	public Boss() {
	}

	public Boss(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
		// TODO Auto-generated constructor stub
	}
	public boolean isBossPhoBan=false;
	public static short bossIDTemplate[] = {101,91,74,139/*,181*/};
	public static short bossSkill[][]= {
			{10,8,9},
			{11,12,13},
			{14,15,16},
			{17,18,19,20},
			{21,22,23,24}
		};
	public static byte numberTrashItem[] = {20,30,40,50,70};
	boolean isJustSummon;
	public byte nTrashItemDrop = 0;
	public Boss(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
		isBoss = true;
		attackDelay = Util5L.getRandomMinMax(2000, 3000);
		moveDelay = 1000;
		isJustSummon = true;
	}
	public void setInfo(){
		
	}
	long lastTimeRegen;
	short delayRegen = 1000;
	long SkillDelay, lastTimeDoSkill;
	public static int HE_SO_DAM_QUAI = 20;
	public byte skill[] = { 0, 5, 6, 0, 0, 0 };
	@Override
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay && !doSkillBoss1() && !doSkillBoss2()) {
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
						xx = x + Math.abs(x - xx) + 48;
					else
						xx = x - Math.abs(x - xx) - 48;

					if (yy < y)
						yy = y + Math.abs(y - yy) + 48;
					else
						yy = y - Math.abs(y - yy) - 48;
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
			if (isBoss) {
				if (Math.abs(x - default_x) > 160 || Math.abs(y - default_y) > 160) {
					target = null;
					x = default_x;
					y = default_y;
					// }
				}
			} else {
				int range = 120;
				if (getMonsterTemplate().id == 46) {
					if (Math.abs(x - default_x) >= 96 || Math.abs(y - default_y) >= 96) {
						x = default_x;
						y = default_y;
						target = null;
					}
				}
				if (Math.abs(x - default_x) >= range || Math.abs(y - default_y) >= range) {
					target = null;
					x = default_x;
					y = default_y;
				}
			}
			lastTimeMove = now;
			moved = true;
		}
	}

	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				// System.err.println("DAM DOC: "+ef.poisonDam);
				try {
					long exp=getXpReceive(ef.damEff, level,null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p!=null&&p.isBot==-1&&!p.isCharBot()){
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
		if(isDead)
			return;
//		if (beStune) {
//			if (System.currentTimeMillis() > timeBeStune)
//				beStune = false;
//			return;
//		}
		if (doSkill1)
			bossAttack((byte) 6);
		if (doSkill2) {
			bossAttack((byte) 5);
		}
		if (target == null) {
			move();
			if(!isJustSummon)
				attack((byte) 6);
		} else {
			//
			if (target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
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
				if (target.hp > 0) {
					move();
					attack(getskillActtack());
				}
			} else {
				move();
			}
		}
		monster_regen();
		doSkill1 = doSkill2 = false;
		isJustSummon = false;

	}

	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay && !doSkillBoss1() && !doSkillBoss2()) {
			int ntarget = 1;
			Vector<LiveActor> allTatget = new Vector<LiveActor>();
			Vector<Integer> allDam = new Vector<Integer>();
			try {
				allTatget.add(target);
				// Dung cho client cu
				int ahp = attackDam(target, 0, 0);
				ahp -= target.subAttacked(ahp,this);
				if(target.isBatTubyPet())
					ahp = 0;
				if (ahp <= 0) {
					target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,
							NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack",EffectManager.ID_TEXT_NE));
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
							subHitDie(nhit,"attack boss");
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
				m.dos.writeByte(ntarget);// so luong muc tieu bi danh
				for (int i = 0; i < ntarget; i++) {
					m.dos.writeShort(allTatget.get(i).id); // id muc tieu bi
					// danh
					m.dos.writeInt(allDam.get(i)); // HP mat di dung cho ban
					// moi
					allTatget.get(i).hp -= ahp;
					if (allTatget.get(i).hp < 0) {
						allTatget.get(i).hp = 0;
					}
					m.dos.writeInt(allTatget.get(i).hp); // HP con lai
					allTatget.get(i).setThucDay();
					try{
						allTatget.get(i).doPhanKich((Char)allTatget.get(i), this);
					}catch(Exception e){
					}
					// m.dos.writeByte(0);// chua biet dung lam gi
				}
				m.dos.writeByte(0);// hp<= thi trien skill die
				// m.dos.writeByte(fsize);
				target.sendToNearPlayer(m);
				target.sendMessage(m);
				lastTimeAttack = now;
				if (target.hp <= 0) {
					target.onDie(target, -1,this);
					target.sendMenuDie("boss "+getName()+" giet1");
				} else {
				}
				int backDam = 0;
				if (target.haveBackDam()) {
					int pc = target.getBackDam();
					backDam += ahp * pc / Char.PC_DIV;
				}
				if (backDam > 0 && !isMonsterCapCha()) {
					hp -= backDam;
					hitDie-=100;
					// System.out.println("MONSTER BI PHANDON: "+backDam);
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW,
							Text.PHAN_DON, "mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					if (hp <= 0)
						onDie(target, 1,target);
					// gui cap nhat mau ve cho client
					// map.sendAllPlayer(m, backDam)
				}
				// System.out.println("CON MA DANH NGUOI "+ahp);
				if (isMonsterCapCha()) {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(target, 0, 0, Item.COLOR_YELLOW, "", "mons 1",-1),
							region);
				}
				m.cleanup();
			} catch (Exception e1) {
				// e1.printStackTrace();
			}
			SkillDelay = Util5L.getRandomMinMax(15000, 20000);
			if (now - lastTimeDoSkill > SkillDelay) {
				lastTimeDoSkill = now;
				switch (idskill) {
				case 5:
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_SKILLBOSS1;
					eff.timeExist = System.currentTimeMillis() + 4000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = id;
					eff.x = x;
					eff.y = y;
					eff.cat = cat;
					doAddEffect(eff, null,4000);
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type,
							eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"boss1");
//					for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
//						Char c = map.getAllPlayerInRegion(region).get(i);
//						if (c.near(this, 320)) {
//							c.sendMessage(m);
//						}
//					}
					sendMessageToChar(m);
					break;
				case 6:
					EffectManager eff2 = new EffectManager();
					eff2.id = EffectManager.EFF_SKILLBOSS2;
					eff2.timeExist = System.currentTimeMillis() + 6000;
					eff2.type = EffectManager.TYPE_AT_ACTOR;
					eff2.idActor = id;
					eff2.x = x;
					eff2.y = y;
					eff2.cat = cat;
					doAddEffect(eff2, null,6000);
					Message m1 = MessageCreator.createMsgDynamicNewEffect(eff2.id, eff2.getTimeExist(), eff2.type,
							eff2.idActor, eff2.x, eff2.y, eff2.cat, eff2.paintTop,"boss2");
//					for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
//						Char c = map.getAllPlayerInRegion(region).get(i);
//						if (c.near(this, 320)) {
//							c.sendMessage(m1);
//						}
//					}
					sendMessageToChar(m1);
					break;

				}
			}
		}
	}

	private void bossAttack(byte idSkill) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		try {
			// if(idSkill == 5)
			// target =
			// map.getAllPlayerInRegion(region).get(Map.r.nextInt(map.getAllPlayerInRegion(region).size()));
			// int ahp = attackDam(target, 0, 0);
			int ahp = 0;
			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
				LiveActor c = map.getAllPlayerInRegion(region).get(i);
				if (idSkill == 6)
					if (c.getHp() > 0)
						if (c.near(this, 120)) {
							ahp = attackDam(c,6, 0);
							ahp -= c.subAttacked(ahp,this);
							allTatget.add(c);
							if(c.isBatTubyPet())
								ahp = 0;
							if (ahp <= 0) {
								c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0,
										NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack",EffectManager.ID_TEXT_NE));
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
										subHitDie(nhit,"bossattack boss");
									}
									ahp = 0;
									map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
								}
							}
							allDam.add(ahp);
						}
				if (idSkill == 5)
					if (c.getHp() > 0)
						if (!c.near(this, 120) && Math.abs(x - c.x) < 320 && Math.abs(y - c.y) < 320) {
							ahp = attackDam(c, 5, 0);
							ahp -= c.subAttacked(ahp,this);
							if(c.isBatTubyPet())
								ahp = 0;
							allTatget.add(c);
							if (ahp <= 0) {
								c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0,
										NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack",EffectManager.ID_TEXT_NE));
							}
							if(c.isKhangDonDanh()){
								int bd = c.khang_don_danh_pp(ahp);
								if(bd>0){
									if(countMonsterMinion()<=0){
										hp-=bd;
										if(hp<=0){
											hp=0;
											onDie(c, 0,null);
										}
										subHitDie(100,"bossattack boss 2");
									}
									ahp = 0;
									map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
								}
							}
							allDam.add(ahp);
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
					if (idSkill == 5 && !tg.isKimChungTrao() && !tg.isKhangHieuUngTT()) {
						int timeChoang = 2000;
						// if(step==2)
						// timeChoang=10000;
						if (tg.getHp() > 0 && timeChoang > 0) {
							if (tg.hEffectServer.get(EffectManager.EFF_CHOANG) == null) {
								EffectManager eff = new EffectManager();
								eff.id = EffectManager.EFF_CHOANG;
								eff.timeExist = System.currentTimeMillis() + timeChoang
										- timeChoang * tg.getPcGiamTimeChoang() / Char.PC_DIV;
								eff.type = EffectManager.TYPE_AT_ACTOR;
								eff.idActor = tg.id;
								eff.x = tg.x;
								eff.y = tg.y;
								eff.cat = tg.cat;
								tg.doAddEffect(eff, null,timeChoang);
								eff.paintTop = 1;
								Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
										eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"boss3");
								tg.sendMessage(m1);
								tg.sendToNearPlayer(m1);
							}
						}
					}
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie(" boss "+getName()+" giet2 ");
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
			e1.printStackTrace();
		}
	}
	protected byte getskillActtack() {
		byte nTargetS1 = 0;
		byte nTargetS2 = 0;
		for(int i =0;i<map.getAllPlayerInRegion(region).size();i++){
			LiveActor  c = map.getAllPlayerInRegion(region).get(i);
			if(c.near(this, 120)){
				nTargetS1 +=1;
			}else 
				nTargetS2+=1;
		}
		if(nTargetS1 >= nTargetS2)
			return skill[2];
			else return skill[1];
//		int rand = Map.r.nextInt(100);
//		if(rand < 65)
//			return skill[1];
//		else return skill[2];
	}

	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		if(getHitDie()>0){
			hp=(int)(getHitDie()*(long)getMaxHp()/getMaxHitDie());
			isDead=false;
			return;
		}
		synchronized (this) {
			
		removeAllEff();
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
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			short typeRuong;
			int rd = map.r.nextInt(100);
			if (rd < 40)
				typeRuong = ItemTemplate.RUONG_VANG;
			else
				typeRuong = ItemTemplate.RUONG_BAC;
			ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(typeRuong);
			Item it = new Item(itemtemplate);
			if (it != null) {
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.belong = p.userID;
				if(p.map.isMapPhoBan())
					Database.instance.saveOrtherLog("", p.charname, "nhan ruong "+it.getName()+" > co phi hay ko: "+p.isPhoBanMatPhi(), "nhanruong");
				if(p.isPhoBanMatPhi()){
					ItemOption op=new ItemOption(NameOptionItem.XU_NHAN_X, 2, 0);
					it.allOptionItem.put(NameOptionItem.XU_NHAN_X, op);
				}
				
				if (map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
				}
			}
			short idBookSkill6x[] = {723,724,725,726,727};
			if(Map.r.nextInt(100) < 3){
				ItemTemplate itemtemplate1 = Map.All_ITEM_TEMPLATE.get(idBookSkill6x[Map.r.nextInt(idBookSkill6x.length)]);
				Item it1 = new Item(itemtemplate1);
				it1.x = x;
				it1.y = y;
				it1.colorName = 0;
				it1.belong = p.userID;
				if (map.addItemDrop(it1,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it1));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it1));
					actor.addItemAutoGet(it1);
				}
			}
			if(EventTrungThu.isEventTrungThu()){
				short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
				ItemTemplate itemtemplate1 = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
				Item it1 = new Item(itemtemplate1);
				it1.x = x + Map.r.nextInt(10);
				it1.y = y + Map.r.nextInt(10);
				it1.colorName = 0;
				it1.belong = p.userID;
				it1.setQuantity(10 *(level / 10 - 2));
				if (map.addItemDrop(it1,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it1));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it1));
					actor.addItemAutoGet(it1);
				}	
			}
			int bonusPC = 0;
			if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
				bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();	
			ItemTemplate.RoiManhAn(actor,ItemTemplate.MANH_AN_HV_1_WHITE);
			byte colorNguyenlieu = Item.COLOR_BLUE;
			int rate = r.nextInt(10000);
			if(rate < 500+bonusPC)
				colorNguyenlieu = Item.COLOR_ORANGE;
			else if(rate < 500 + 1000+bonusPC)
				colorNguyenlieu = Item.COLOR_VIOLET;
			else if(rate < 500 + 1000 + 3000+bonusPC)
				colorNguyenlieu = Item.COLOR_YELLOW;
			it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
			if(it!=null){
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.belong = p.userID;
				it.setQuantity(Util5L.random(1, 3));
				if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
				}
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		}
	}
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		int HE_SO_SKILL;
		switch (idskill) {
		case 5:
			HE_SO_SKILL = 6;
			break;
		case 6:
		case 13:
			HE_SO_SKILL = 4;
			break;
		case 7:
			HE_SO_SKILL = 3;
			break;
		case 11:
			HE_SO_SKILL = 2;
			break;
		default:
			HE_SO_SKILL = 1;
			break;
		}
		int value[] = new int[] { HE_SO_DAM_QUAI * HE_SO_SKILL * level * Util5L.getRandomMinMax(1000, 1500) / 1000, 0 };
		return value;
	}

	@Override
	public boolean isBoss() {
		return true;
	}

	@Override
	public int getTimeReborn() {
		return -1;
	} 
	
	public void sendMessageToChar(Message m){
		for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
			Char c = map.getAllPlayerInRegion(region).get(i);
			if (c.near(this, 320)) {
				c.sendMessage(m);
			}
		}
	}
	
	@Override
	public synchronized void bossDropItem(Char p) {
		int lv= p.lvDetail.lv / 10 - 3;
		if(lv<0){
			lv=0;
		}else if(lv>numberTrashItem.length-1){
			lv=numberTrashItem.length-1;
		}
		if (nTrashItemDrop < numberTrashItem[lv]) {
			byte color = -1;
			if (getHp() < getMaxHp() * 20 / 100) {
				int rd = r.nextInt(100);
				if (rd < 1)
					color = Item.COLOR_ORANGE;
				else if (rd < 5)
					color = Item.COLOR_VIOLET;
				else if (rd < 20)
					color = Item.COLOR_YELLOW;
				if (rd < 40)
					color = Item.COLOR_BLUE;
				else
					color = Item.COLOR_WHITE;
			} else if (getHp() < getMaxHp() * 50 / 100) {
				int rd = r.nextInt(100);
				if (rd < 5)
					color = Item.COLOR_YELLOW;
				else if (rd < 20)
					color = Item.COLOR_BLUE;
				else
					color = Item.COLOR_WHITE;
			} else if (getHp() < getMaxHp() * 70 / 100) {
				int rd = r.nextInt(100);
				if (rd < 20)
					color = Item.COLOR_BLUE;
				else
					color = Item.COLOR_WHITE;
			}
			if (color > -1) {
				int rate = r.nextInt(100);
				if (rate < 30) {
					Item it = Map.dropItem(level, color, p.classID);
					it.x = x + Map.r.nextInt(32);
					it.y = y + Map.r.nextInt(32);
					it.colorName = color;
					it.createOptionItem();
					it.belong = p.userID;
					if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//						p.sendMessage(Char.writeActorPos(p, it));
//						p.sendToNearPlayer(Char.writeActorPos(p, it));
						p.addItemAutoGet(it);
					}
				}
				nTrashItemDrop++;
			}
		}
	}
	@Override
	public int getPcUpDam() {
		return 0;
	}

	@Override
	public int getPcUpDam(LiveActor ac) {
		return 0;
	}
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
	}
	public void prepareToSummonMinions() {
		EffectManager eff1 = new EffectManager();
		eff1.id = EffectManager.EFF_SKILLSUMMON;
		eff1.timeExist = System.currentTimeMillis() + 2000;
		eff1.type = EffectManager.TYPE_AT_ACTOR;
		eff1.idActor = id;
		eff1.x = x;
		eff1.y = y;
		eff1.cat = cat;
//		doAddEffect(eff1, null);
		Message m1 = MessageCreator.createMsgDynamicNewEffect(eff1.id, eff1.getTimeExist(), eff1.type, eff1.idActor,
				eff1.x, eff1.y, eff1.cat, eff1.paintTop,"boss4");
		sendMessageToChar(m1);
	}
	public void setMinionInfo(Monster mt) {
		mt.level = (short)(level - 5);
		mt.maxhp = mt.hp = mt.level * 1200;
	}
	@Override
	public boolean isBossHangNgay() {
		return !isBossPhoBan;
	}
	public int getPointHoatDong(Char p) {
		return 300;
	}
}
