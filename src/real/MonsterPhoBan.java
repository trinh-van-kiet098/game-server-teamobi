package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import real.cmd.SkillTemplate;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class MonsterPhoBan extends Monster {
	private int HE_SO_DAME = 3;
	private int HE_SO_DAME_HE = 0;
	public MonsterPhoBan(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		idTemplate = template.id;
		map = mapLiveIn;
		type = template.id;// template id chinh la hinh quai template.idimg;
		he = -1;
		hp = maxhp = template.maxhp;
//		maxxp = MAX_EXP*2;
		xp = MAX_EXP*2;
		attack = template.atk;
		defend_physic = template.def;
		this.rangeAtk = 90;// template.rangeAtk;
		toX = this.x = default_x = x;
		toY = this.y = default_y = y;
		moveDelay = Util5L.getRandomMinMax(3000, 4000);
		attackDelay = Util5L.getRandomMinMax(1000, 3000);
		dmove = 48;// template.dmove;
		level = template.lv;
		if(typeAttack == 0 || typeAttack == 3){
			rangeAtk = 32;
		}else if(typeAttack == 1){
			rangeAtk = 64;
		}else if(typeAttack == 2){
			rangeAtk = 80;
		}
	}

	@Override
	public boolean isActive() {
		return true;
	}
	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				// System.err.println("DAM DOC: "+ef.poisonDam);
				subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,this);
					else
						onDie(null, 0,this);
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
		if (target == null) {
			move();
		} else {
			//
			if (target.getSession() == null || (/*target.getSession() != null && */target.getSession().exit)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				x = default_x;
				y = default_y;
				moved=true;
//				System.out.println("bug 1");
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				x = default_x;
				y = default_y;
//				System.out.println("bug 2");
				moved=true;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= rangeAtk && Map.abs(target.y - y) <= rangeAtk) {
				if (target.hp > 0) {
					move();
					attack(getskillActtack());
				}
			} else {
				move();
			}
		}
	}

//	@Override
//	public int getXpReceive(int hpLost, int lvChar) {
//		if (!canGetExp()) {
//			return 0;
//		}
//		if (lvChar >= 10 && level < 10)
//			return 1;
//		if (isNguoiRom())
//			return 1;
//
//		int xpGet = 0;
//		int result = 0;
//		int deltalv = (level - lvChar) * 15;
//		if (deltalv > 150)
//			deltalv = 150;
//		if ((hp <= 0 && xp == 0) || hpLost <= 0) {
//			return 0;
//		}
//		if (hpLost >= maxhp && hp == maxhp || (hp <= 0 && xp > 0)) {// nhan du
//																	// luong xp
//			xpGet = xp;
//			xp = 0;
//			result = xpGet + ((xpGet * deltalv) / 100);
//			if (result < 0)
//				result = 1;
//			return result;// getMonsterTemplate().rcvXp;
//		}
//		if (hpLost >= hp && hp > 0) {
//			xpGet = xp;
//			xp = 0;
//			result = xpGet + ((xpGet * deltalv) / 100);
//			if (result < 0)
//				result = 1;
//			return result;
//		}
//		if (hp <= 0 && xp == 0) {
//			return 0;
//		}
//		float percentHp = 0;
//		if (isBoss) {
//			float hpl = hpLost;
//			percentHp = (hpl * 100) / hp;// % mau monster bi mat
//
//		} else {
//			percentHp = (hpLost * 100) / hp;// % mau monster bi mat
//		}
//		if (hpLost > 0 && percentHp <= 0)
//			percentHp = 1;
//
//		xpGet = (int) (xp * percentHp) / 100;
//		if (xp > 0 && xpGet <= 0)
//			xpGet = 1;
//		xp -= xpGet;
//		if (xp < 0)
//			xp = 1;
//		result = xpGet + ((xpGet * deltalv) / 100);
//		if (result < 0)
//			result = 1;
//		return result;
//	}

//	@Override
//	public void move() {
//		long now = System.currentTimeMillis();
//		if (now - lastTimeMove > moveDelay ) {
//			if (target != null) {
//				int xx = x, yy = y;
//				if (Math.abs(x - target.x) > 32)
//					if (x < target.x) {
//						xx = /* target.x */x + 32;
//					} else {
//						xx = /* target.x */x - 32;
//					}
//				if (Math.abs(y - target.y) > 32)
//					if (y < target.y)
//						yy = y + 32;
//					else
//						yy = /* target.y */y - 32;
//				if (!canMove(xx, yy)) {
//					if(x!=xx||y!=yy)
//						moved=true;
//					x = xx;
//					y = yy;
//				} else {
//					x = target.x;
//					y = target.y;
//					moved=true;
//				}
//			} else {
//				int xx = x + r.nextInt() % dmove;
//				int yy = y + r.nextInt() % dmove;
////				System.out.println(id+" >> "+x+" >> "+xx+" >> "+y+" >> "+yy);
//				if (!canMove(xx, yy)) {
//					if(x!=xx||y!=yy)
//						moved=true;
//					x = xx;
//					y = yy;
//				} else {
//					if (xx < x)
//						xx = x + Math.abs(x - xx) + 32;
//					else
//						xx = x - Math.abs(x - xx) - 32;
//
//					if (yy < y)
//						yy = y + Math.abs(y - yy) + 32;
//					else
//						yy = y - Math.abs(y - yy) - 32;
//					if (!canMove(xx, yy)) {
//						if(x!=xx||y!=yy)
//							moved=true;
//						x = xx;
//						y = yy;
//						// moveTo(xx,yy);
//					} else {
//						target = null;
//						x = default_x;
//						y = default_y;
//						moved=true;
//					}
//
//				}
//			}
//			int range = 150;
//			if (Math.abs(x - default_x) >= range || Math.abs(y - default_y) >= range) {
//				target = null;
//				x = default_x;
//				y = default_y;
//				moved=true;
//			}
////			System.out.println("idmonster "+id +" x: "+x/16+" y: "+y/16);
//			lastTimeMove = now;
////			moved = true;
//		}
//	}
	
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		all_char_poison.removeAllElements();
		removeAllEff();
		if(actor==null){
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return ;
		}
		Char p = null;
		if(actor!=null)
			p=((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		isDead=true;
//		if(actor==null){
//			try {
//				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
//			} catch (IOException e) {
//			}
//			return ;
//		}
		Message m = null;
		try {
			map.getRegion(region).monstersTemp.add(id);
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			int dropit=80;
			 if(p.rotitem)
				 dropit=100;
			 if(Map.isOpenEventVuotaiHangDong()&&!map.isMapTu()){
					if(Map.r.nextInt(100)<30&&Map.abs(p.lvDetail.lv-level)<=5){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BAN_DO_KHO_BAU_1);
						Item it = new Item(itemtemplate);
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.belong = p.userID;
						it.quantity=1;
//						it.createOptionItem();
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
				}
			if(Map.r.nextInt(100)<dropit){
				int nItemDrop = 1;
				short idItemDrop[]=getIdMpHpDrop();
					int tl=(p.lvDetail.lv<10?80:50);
					if(p.classID==Char.HE_THUY&&p.lvDetail.lv>=20){
						tl=30;
					}
					if(idItemDrop!=null&&Map.r.nextInt(100)<tl){// rot mp hp	
						for (short i = 0; i < nItemDrop; i++) {
							int id = Map.r.nextInt(idItemDrop.length);
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idItemDrop[id]);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								it.colorName = 0;
								if(it.isXu()){
									it.quantity=r.nextInt(1000);
									it.quantity *= 3/2;
								}else it.quantity=r.nextInt(6)+7;
		//						it.createOptionItem();
								if (map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
						}
					}
					if(Map.r.nextInt(1000)<(p.isPhoBanMatPhi()?20:10)){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)155);
						Item it = new Item(itemtemplate);
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.belong = p.userID;
						it.colorName = 0;
						int pc=(p.lvDetail.lv-this.level)*10;
						if(pc<0)
							pc=0;
							
						if(it.isXu()){
							int lv=p.lvDetail.lv>level?p.lvDetail.lv:level;
							it.quantity=lv;
							it.quantity-=(pc*it.quantity)/100;
							if(it.quantity<0)
								it.quantity=1;
						}
/*						if(it.isXu()){
							it.quantity=r.nextInt(level*10)+level*5+500;
//							it.quantity *= 3/2;
						}
						if(p.isTangXuRot()){
							it.quantity += it.quantity/2;
						}*/
						int pcXuRoi = actor.getPcXuRoi();
						if(pcXuRoi > 0)
							it.quantity+= it.quantity*pcXuRoi/Char.PC_DIV;
//						it.createOptionItem();
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					// rot da cuong hoa cap 1
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:20)&&level>11&&Map.abs(p.lvDetail.lv-level)<=3){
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
					// rot bua may man
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:14)&&level>11&&Map.abs(p.lvDetail.lv-level)<=3){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN);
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
					int pcdropitem=40;
					int bonusPC = 0;
					if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
						bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();
					if (r.nextInt(100) < (p.rotitem?100:pcdropitem)) {
						if(p.nhapmon){
							int color=0;
							int bonusLevel = (60 - p.getLevel())*10;
							if(bonusLevel < 0)
								bonusLevel = 0;
							int rd = r.nextInt(10000);
							if (rd <= 50 + bonusPC/10 + bonusLevel){
								color = ItemOption.COLOR_ORANGE; // do cam
							}else if (rd <= 300 + 50 + bonusPC/10 + bonusLevel){
								color = ItemOption.COLOR_VIOLET; // do tim
							}else if (rd <= 1200 + 350 + bonusPC/10 + bonusLevel)
								color = ItemOption.COLOR_YELLOW; // do trang
							else if (rd <= 2000 + 1550 + bonusPC/10 + bonusLevel)
								color = ItemOption.COLOR_BLUE; // do xanh
							else
								color = ItemOption.COLOR_WHITE; // do trang
								
	//						int testidcolor[]={ItemOption.COLOR_WHITE,ItemOption.COLOR_BLUE,ItemOption.COLOR_YELLOW,ItemOption.COLOR_VIOLET,ItemOption.COLOR_ORANGE};
	//						color=testidcolor[Map.r.nextInt(testidcolor.length)];
								
							for (short i = 0; i < nItemDrop; i++) {
								Item it = Map.dropItem(level,color, p.classID);
								if(it!=null){
									it.x = x + Map.r.nextInt(10);
									it.y = y + Map.r.nextInt(10);
									it.colorName = (byte)color;
									if(r.nextInt(100)< 3 + (bonusPC/1000)){
										it.level+=5;
									}
									if(bonusPC>0){
										if(r.nextInt(10000)<bonusPC/1000)
											it.createOptionItemMax(-1);
										else it.createOptionItem();
									}else
										it.createOptionItem();
									if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//										actor.sendMessage(Char.writeActorPos((Char) actor, it));
//										actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
//										if(Map.checkItemGetAuto(p, it))
											actor.addItemAutoGet(it);
									}
								}
							}
						}
					}
					if(EventTrungThu.isEventTrungThu()){
						if (r.nextInt(100) < (p.rotitem?100:30)) {
							short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
//						if (r.nextInt(100) < 5 && (idTemplate != 90 && idTemplate != 89 && !isNguoiRom())) {
//							short idNguyenLieu[] = {435,436,437}; 
//							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
//							Item it = new Item(itemtemplate);
//							it.x = x + Map.r.nextInt(10);
//							it.y = y + Map.r.nextInt(10);
//							it.colorName = 0;
//							it.belong = p.userID;
//							it.quantity=1;
//							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
//								actor.addItemAutoGet(it);
//							}
//						}
					}
					if (r.nextInt(1000) < (p.rotitem?100:PC_DROP_MANH_AN+5) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
						if(Map.abs(p.lvDetail.lv-level)<=5){
							int colormanh=Item.COLOR_BLUE;
							if(r.nextInt(1000)<2){
								colormanh=Item.COLOR_ORANGE;
							}else if(r.nextInt(1000)<50){
								colormanh=Item.COLOR_VIOLET;
							}else if(r.nextInt(1000)<100){
								colormanh=Item.COLOR_YELLOW;
							}
							Item it = Map.dropManhAnRanDom(2, colormanh);// pho ban
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								it.createOptionItem();
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
										actor.addItemAutoGet(it);
								}
							}
						}
					}
//					int bonusPC = 0;
//					if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
//						bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();	
					if (r.nextInt(1000) < (p.rotitem?100:PC_DROP_MANH_AN+5) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
						if(Map.abs(p.lvDetail.lv-level)<=5||p.isAdmin){
							byte colorNguyenlieu = Item.COLOR_BLUE;
							int rate = r.nextInt(10000);
							if(rate < 10/*+bonusPC*/)
								colorNguyenlieu = Item.COLOR_ORANGE;
							else if(rate < 700 + 400+bonusPC)
								colorNguyenlieu = Item.COLOR_VIOLET;
							else if(rate < 700 + 400 + 1000+bonusPC)
								colorNguyenlieu = Item.COLOR_YELLOW;
							Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
					}
					if(r.nextInt(100)<20&&Map.abs(p.lvDetail.lv-level)<=5){
						if(Map.isDropNglPP()){
							Item it = Map.dropNglGhepPP();
							it.x = x + Map.r.nextInt(20);
							it.y = y + Map.r.nextInt(20);
							it.belong = p.userID;
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){
//						int dlv=Map.abs(p.lvDetail.lv-level);
//						if(p.lvDetail.lv>72&&level>=68){// cho phep char 7x train roi item event
//							dlv=1;
//						}
						if (r.nextInt(100) < (p.rotitem?100:30)/*&&dlv<=5*/) {
							short idNguyenLieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (map.addItemDrop(it,actor)) {
								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(EventNguuLangChucNu.isEventGioTo()){
						int dlv=Map.abs(p.lvDetail.lv-level);
						if (r.nextInt(100) < (p.rotitem?100:30) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							short idNguyenLieu[] = {ItemTemplate.NGA_VOI,ItemTemplate.CUA_GA,ItemTemplate.MAO_NGUA};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(Map.r.nextInt(1000)<40&&level>20&& Map.abs(p.lvDetail.lv-level)<=5){				
						 ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(r.nextInt(100)<60?ItemTemplate.THUC_AN_THIT:
							 (r.nextInt(100)<20?ItemTemplate.THUC_AN_THAO_DUOC:ItemTemplate.THUC_AN_CON_TRUNG));			
						 Item it = new Item(itemtemplate);	
						 it.x = x + Map.r.nextInt(10);
						 it.y = y + Map.r.nextInt(10);
						 it.colorName = 0;
						 it.belong = p.userID;
						 if(it.getIdTemplate()==ItemTemplate.THUC_AN_THAO_DUOC)
							 it.lock = 1;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
							}
						}
					 if(Map.isDropNglPPNotLock()){
						 byte colorNguyenlieu = Item.COLOR_WHITE;
							int rate = r.nextInt(10000);
							if(rate < 500+bonusPC)
								colorNguyenlieu = Item.COLOR_ORANGE;
							else if(rate < 500 + 1000+bonusPC)
								colorNguyenlieu = Item.COLOR_VIOLET;
							else if(rate < 500 + 1000 + 2000+bonusPC)
								colorNguyenlieu = Item.COLOR_YELLOW;
							else if(rate < 500 + 1000 + 2000 + 3500 + bonusPC)
								colorNguyenlieu = Item.COLOR_BLUE;
							Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								it.lock = 0;
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
					 }
					 if(Map.isDropThaoDuocNotLock()){
						 ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.THUC_AN_THAO_DUOC);			
						 Item it = new Item(itemtemplate);	
						 it.x = x + Map.r.nextInt(10);
						 it.y = y + Map.r.nextInt(10);
						 it.colorName = 0;
						 it.belong = p.userID;
						 if (map.addItemDrop(it,actor)) {				
//							 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//							 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							 actor.addItemAutoGet(it);
						 }
					 }
					 if(Map.r.nextInt(100)<1){
						 Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_3));
						 khoa.x = x + Map.r.nextInt(10);
						 khoa.y = y + Map.r.nextInt(10);
						 khoa.belong = p.userID;
						 if (map.addItemDrop(khoa,actor)) {
							 actor.addItemAutoGet(khoa);
						 }
					 }
					if(EventNguuLangChucNu.isEventNguuLangChucNu()){
						if(EventNguuLangChucNu.isTimeVuotAi()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
								actor.addItemAutoGet(khoa);
							}
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","hoạt động vượt ải")));
							Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu pho ban","getkhoavn");
						}
					}
					if(EventNguuLangChucNu.isEventGioTo()){
						if(EventNguuLangChucNu.isTimeVuotAi()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
								actor.addItemAutoGet(khoa);
							}
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","hoạt động vượt ải")));
							Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu pho ban","getkhoavn");
						}
					}
					if(EventHalloween.isEventHalloween()){
						 if(p.canDropRuongMaQuai()&&Map.abs(p.lvDetail.lv-level)<=5&& !map.isMapTu()){
							 Item ruong = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
							 ruong.x = x + Map.r.nextInt(10);
							 ruong.y = y + Map.r.nextInt(10);
							 ruong.belong = p.userID;
							if (map.addItemDrop(ruong,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, ruong));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, ruong));
								actor.addItemAutoGet(ruong);
							}
						 }
					 }
					if(EventNoel2019.isEventNoel()){
						int pc=1;
						if(p.nTimePartyPB > 1)
							pc = 20;
						if(Map.r.nextInt(1000)<pc&& !map.isMapTu()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.HOA_TUYET));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
								actor.addItemAutoGet(khoa);
							}
						}
					}
					int pcDropNLSet = 5;
					if(p.isPhoBanMatPhi()){
						pcDropNLSet = 10;
					}
					/*if(map.getRegion(region).isPbCaNhan()){
						if(p.nTimePrivatePB > 1)
							pcDropNLSet = 10;
					}
					if(map.getRegion(region).isPbNhom())
						if(p.nTimePartyPB > 1)
							pcDropNLSet = 10;*/
					int pcUpnglngoaitrang=p.getPcUPNguyenLieuNgoaiTrang();
					if(Map.r.nextInt(1000)<pcDropNLSet+pcUpnglngoaitrang/10){
						Item it = Map.dropNguyenLieuSetPB();
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {				
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
				}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
		} catch (Exception e) {
			e.printStackTrace();

		}
		isDead = true;
		hp = 0;
		if(MapPhoBan.isPetAppear()&&MapPhoBan.soluongPet>0&&level > 20 && Map.abs(level-p.lvDetail.lv)<=5){
			MonsterCatcher mt = new MonsterCatcher(map, Map.monsterTemplates.get(175), x, y);
			mt.region = region;
			mt.id = Map.ID_REAL_PET;
			mt.hp = 1;
			p.pet2catch = mt;
			p.sendMessage(Char.writeActorPos(p, mt));
			map.createMsgMonsterInfo(mt, p);
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" vừa phát hiện ra "+mt.getName()));
		}
		EventWorldCup.dropToken(p,EventWorldCup.VUOT_AI);
	}
	@Override
	public int getTimeLive() {
		return -2;
	}
	@Override
	public int getTimeReborn() {
		return -2;
	}
	@Override
	public int getPcUpDam() {
		return 0;
	}
	@Override
	public int getPcUpDam(LiveActor ac) {
		return 0;
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(Map.r.nextInt(100)<10)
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
		int finaldam = dam[0] + damhe;
		int basedame = finaldam;
		long pcsubdam=getPcSubDam(actor);
		if(actor.cat==CAT_PLAYER){
			if ((he + 2) % 5 == actor.he){// tuong khac, ng danh khang ng bi danh
				finaldam+=finaldam*45/100;
			}else if((he+3)%5==actor.he){// ng bi danh khac ng danh
				finaldam-=finaldam*25/100;
			}else if(he==actor.he){
				finaldam/=5;
//				System.out.println(he+"_"+actor.he+" GIAM DAM 1/2: "+finaldam);
			}
		}
		int pcUpdam=getPcUpDam()+getPcUpDam(actor);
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
		int pcGiamstPet=actor.getGiamSatThuongByPet();
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		if(pcGiamstPet>0){
			finaldam-=(finaldam*pcGiamstPet/Char.PC_DIV);
		}
		int pcKhangst = actor.getPcGiamSatThuongQuai();
		if(pcKhangst > 0){
			finaldam-=(finaldam*pcKhangst/Char.PC_DIV);
		}
		long pcBaoHo=actor.getPcBaoHo();
		if(pcBaoHo>0){
			finaldam-=(finaldam*pcBaoHo/Char.PC_DIV);
		}
		int mpchuyen=actor.getMpChuyenHoaFromDam(finaldam);
		finaldam-=mpchuyen;
		actor.subMp(mpchuyen);
		if(actor.isHoThe5X()){
			EffectManager eff  = actor.hEffectServer.get(EffectManager.EFF_HO_THE_THUY_LIEN);
			int pcHapThu = eff.dam / 100;
			int newDame = finaldam*pcHapThu / 100;
			finaldam -= newDame;
			eff.damEff = newDame;
			actor.addDameHapThu(newDame);
		}
//		if(finaldam > actor.getHp() && target.affectByCayNeu())
//			finaldam = (actor.getHp() - 1)-(crWave*basedame / 20);
		return finaldam  + (crWave*basedame / 20);
	}
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		if(he > -1){
			 HE_SO_DAME_HE = 5;
		}else{
			HE_SO_DAME = 7;
		}
		int value[] = new int[] { HE_SO_DAME * level, HE_SO_DAME_HE * level };
		return value;
	}
	@Override
	public boolean isMonsterPhoBan() {
		return true;
	}
}
