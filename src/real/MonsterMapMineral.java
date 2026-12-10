package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import util.Util5L;
import data.ChienTruongBang;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;

public class MonsterMapMineral extends Monster{
//	byte ownTeam = -1;
	public MonsterMapMineral(Map mapLiveIn, MonsterTemplate template, int x, int y){
		super(mapLiveIn, template, x, y);
		xp = MAX_EXP*2;
	}
	@Override
	public int getPointHoatDong(Char p) {
		int point=0;
		if(MapMineral.isChienTruongDienRa){
			point=1;
			if(point<0)
				point=0;
		}
		return point;
	}
	@Override
	public int getpointByDanhHieu(Char p) {
		int team=map.getRegion(region).getTeamChienTruong();
		if(team!=p.teamCT&&team>-1)
			return 5;
		return 1;
	}
	@Override
	int getMaxExp() {
		if(EventWorldCup.isEventWorldCup())
			return super.getMaxExp()*4;
		return super.getMaxExp()*2;
	}
	boolean isSetMaxhp=false;
	@Override
	public void update() {
		if(region<5&&map.mapId!=68){
			if(ChienTruongBang.checkTimeBaoDanh()||MapMineral.isChienTruongDienRa){
//				maxhp=1000000;
				if(!isSetMaxhp){
					setMaxHp(1000000);
					isSetMaxhp=true;
				}
			}else{
				if(isSetMaxhp){
					isSetMaxhp=false;
					setMaxHp(MapMineral.MAX_HP_MONSTER[MapMineral.getIndexMap(map.mapId)][region]);
				}
//				maxhp=MapMineral.MAX_HP_MONSTER[0];
			}
		}
		super.update();
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(actor.isMienSatThuong()) 
			return 0;// miss
		if(actor.isNeTT()){
			if(Map.r.nextInt(100) < 20)
				return 0;
		}
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		int dam[] =new int[] { 6 * actor.getLevel(), 0 };
		int khang[] = actor.getKhang(he);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
//		 System.out.println("DAM quai TAN CONG: "+dam[0]+" >> "+damhe);
		int finaldam = dam[0] + damhe;
		long pcsubdam=getPcSubDam(actor);
		
		int pcUpdam=getPcUpDam()+getPcUpDam(actor);
		finaldam+=finaldam*pcUpdam/100;
		if(isSuyYeu())
			finaldam/=2;
		int triettieust=actor.getTrietTieuSatThuong()/3;// chi co tac dung 1/3 khi danh quai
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
//		System.out.println("DAM SAT THUONG: "+finaldam);
		return finaldam;

		// return super.attackDam(actor, idSkill, idEff);
	}
	@Override
	public int getXpReceive(int hpLost, int lvChar, Char p) {
		if (!canGetExp()) {
			return 0;
		}
		if(lvChar>=10&&level<10)
			return 1;
		if(isNguoiRom())
			return 1;

		int xpGet = 0;
		int result = 0;
		int deltalv = (level - lvChar) * 15;
		if (deltalv > 150)
			deltalv = 150;
		if(MapMineral.isChienTruongDienRa)
			deltalv=0;
		if ((hp <= 0 && xp == 0) || hpLost <= 0) {
			return 0;
		}
		if (hpLost >= maxhp && hp == maxhp || (hp <= 0 && xp > 0)) {// nhan du
																	// luong xp
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if(p.lvDetail.lv<60){
				result/=3;
			}
			if (result < 0)
				result = 1;
			if(p!=null){
				p.checkFinishQuestAnMay(QuestTemplate.TYPE_TRAIN_NHS, 0, result, 0);
			}
			return result;// getMonsterTemplate().rcvXp;
		}
		if (hpLost >= hp && hp >0) {
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if(p.lvDetail.lv<60){
				result/=3;
			}
			if (result < 0)
				result = 1;
			if(p!=null){
				p.checkFinishQuestAnMay(QuestTemplate.TYPE_TRAIN_NHS, 0, result, 0);
			}
			return result;
		}
		if (hp <= 0 && xp == 0) {
			return 0;
		}
		long percentHp = 0;
		if (isBoss) {
			long hpl = hpLost;
			percentHp = (hpl * 100) / hp;// % mau monster bi mat

		} else {
			long hpl = hpLost;
			percentHp = (hpl * 100) / hp;// % mau monster bi mat
		}
		if (hpLost > 0 && percentHp <= 0)
			percentHp = 1;
		if(percentHp>100)
			percentHp=100;
		xpGet = (int) (xp * percentHp) / 100;
		if (xp > 0 && xpGet <= 0)
			xpGet = 1;
		xp -= xpGet;
		if (xp < 0)
			xp = 1;
		result = xpGet + ((xpGet * deltalv) / 100);
		if(p.lvDetail.lv<60){
			result/=3;
		}
		if (result < 0)
			result = 1;
		if(p!=null){
			p.checkFinishQuestAnMay(QuestTemplate.TYPE_TRAIN_NHS, 0, result, 0);
		}
		return result;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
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
		if(p!=null && map.ChienTruongDangDienRa(region)&&MapMineral.isChienTruongDienRa){
			p.doAddClanWarPoint(getpointByDanhHieu(p),true);
			p.dameChienTruong++;
		}
		if(isTinhAnh()||isThuLinh()){
			byte oldColor=colorName;
			colorName=0;
			map.sendAllMonsterInfo2Char(this);
			colorName=oldColor;
		}
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			 int dropit=80-((p.lvDetail.lv-this.level)*10);
			 if(dropit<5)
			 dropit=5;
			 if(dropit>80)
			 dropit=80;
			 if(isCapcha()){
				 dropit=-1;
			 }
			 if(p.lvDetail.lv<30)
				 dropit=80;
			 if(!canDropItem())
				 dropit=0;
			 if(p.rotitem)
				 dropit=100;
			 if(Map.isOpenEventVuotaiHangDong()&&!map.isMapTu()&&!MapMineral.isChienTruongDienRa){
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
			 
			if(Map.r.nextInt(1000)<1&&!MapMineral.isChienTruongDienRa){
				short iditem[]={ItemTemplate.MANH_BI_KIP_8X_3,ItemTemplate.MANH_BI_KIP_8X_4};
				Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
				khoa.x = x + Map.r.nextInt(10);
				khoa.y = y + Map.r.nextInt(10);
				khoa.belong = p.userID;
				if (map.addItemDrop(khoa,actor)) {
					actor.addItemAutoGet(khoa);
				}
//				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#",khoa.getName()).replace("$"," Ngũ hành sơn")));
//				Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc "+khoa.getName()+" tu ngu hanh son","getmanh");
			}
			 if(Map.r.nextInt(1000)<1&&!MapMineral.isChienTruongDienRa){
					int pc=r.nextInt(100);
					int idtem=ItemTemplate.TRUNG_TIEN_HAC;
					if(pc<3){
						idtem=ItemTemplate.TRUNG_SOI;
					}
					Item it = Map.dropTrungThuCuoi(idtem);
					it.x = x;
					it.y = y;
					it.setQuantity(1);
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
			/* if(MapMineral.isChienTruongDienRa)
				 dropit=0;// ko cho rot item khi dang dien ra chien truong
				 
				 
*/			
			 if(EventNoel2019.isEventNoel()&&!MapMineral.isChienTruongDienRa){
					int pc=1;
					if(Map.r.nextInt(100)<pc&& !map.isMapTu()&&Map.abs(p.lvDetail.lv-level)<=5){
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.HOA_TUYET));
						khoa.x = x + Map.r.nextInt(10);
						khoa.y = y + Map.r.nextInt(10);
						khoa.belong = p.userID;
						if (map.addItemDrop(khoa,actor)) {
							actor.addItemAutoGet(khoa);
						}
					}
					if(p.nhapmon){
						int dlv=Map.abs(p.lvDetail.lv-level);
						 pc=1;
						if (r.nextInt(100) < (p.rotitem?100:pc) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							if(r.nextInt(10000)<1){
								// roi day ruybang
								short idNguyenLieu[] = {ItemTemplate.DAY_RUY_BANG};
								ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = 0;
								it.belong = p.userID;
								it.quantity=1;
								if (map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
	//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}else{
								short idNguyenLieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
								ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = 0;
								it.belong = p.userID;
								it.quantity=1;
								if (map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
	//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
					}
					
				}
			 if(Map.r.nextInt(100)<dropit&&!isNguoiRom()&&!MapMineral.isChienTruongDienRa){
				int nItemDrop = 1;
				if (idTemplate == 90 || idTemplate == 89)
					nItemDrop = 0;
				if (!isNguoiRom()){
					// rot vang
					if(Map.r.nextInt(1000)<20){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)155);
						Item it = new Item(itemtemplate);
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.belong = p.userID;
						int pc=(p.lvDetail.lv-this.level)*10;
						if(pc<0)
							pc=0;
							
						if(it.isXu()){
							int lv=p.lvDetail.lv>level?p.lvDetail.lv:level;
							it.quantity=lv*50;
							/*if(p.lvDetail.lv<40)
								it.quantity=r.nextInt(level*5)+level*5+500;
							else 
								it.quantity=r.nextInt(level*3)+level*5+500;*/
							it.quantity-=(pc*it.quantity)/100;
							if(it.quantity<0)
								it.quantity=1;
						}
						int pcXuRoi = actor.getPcXuRoi();
						if(pcXuRoi > 0)
							it.quantity+= it.quantity*pcXuRoi/Char.PC_DIV;
//						if(it.isXu()){
//							it.quantity=r.nextInt(level*10)+level*10+2000;
//							int pcXuRoi = actor.getPcXuRoi();
////							System.out.println("SO XU ROI: "+pcXuRoi+" >> "+it.quantity+" >> "+(it.quantity*pcXuRoi/Char.PC_DIV));
//							if(pcXuRoi > 0)
//								it.quantity+= it.quantity*pcXuRoi/Char.PC_DIV;
//						}
//						it.createOptionItem();
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					// rot da cuong hoa cap 1
					// map thuoc tinh 1 tang ti le roi da cuong hoa
					short tyleRoiDa = 14;
//					if(map.getThuocTinhMap() == 1 && p.isWinCT)
//						tyleRoiDa = 100;
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:tyleRoiDa)&&level>11&&Map.abs(p.lvDetail.lv-level)<=3){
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
					int pcdropitem=30;
					int bonusPC = 0;
					if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
						bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();
					if (r.nextInt(100) < (p.rotitem?100:pcdropitem) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())) {
						if(p.nhapmon){
							int color=0;
							int rd = r.nextInt(10000);
							int bonusLevel = (60-p.getLevel())*10;
							if(bonusLevel < 0)
								bonusLevel = 0;
							if (rd <= 50 + bonusPC/10 + bonusLevel){
								color = ItemOption.COLOR_ORANGE; // do cam
							}else if (rd <= 300 + 50 + bonusPC/10 + bonusLevel){
								color = ItemOption.COLOR_VIOLET; // do tim
							}else if (rd <= 1200 + 350 + bonusPC/10 + bonusLevel)
								color = ItemOption.COLOR_YELLOW; // do trang - troll
							else if (rd <= 2000 + 1550 + bonusPC/10 + + bonusLevel)
								color = ItemOption.COLOR_BLUE; // do xanh
							else
								color = ItemOption.COLOR_WHITE; // do trang
							for (short i = 0; i < nItemDrop; i++) {
								Item it = Map.dropItem(level,color, p.classID);
								if(it!=null){
									it.x = x + Map.r.nextInt(10);
									it.y = y + Map.r.nextInt(10);
									it.belong = p.userID;
									it.colorName = (byte)color;
									if(r.nextInt(100)</*5+bonusPC*/1){
										it.level+=5;
									}
									if(bonusPC > 0){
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
							Item it = Map.dropManhAnRanDom(3, colormanh);// pho ban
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
					if (r.nextInt(1000) < (p.rotitem?100:PC_DROP_MANH_AN+5) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
						if(Map.abs(p.lvDetail.lv-level)<=5||p.isAdmin){
							byte colorNguyenlieu = Item.COLOR_BLUE;
							int rate = r.nextInt(10000);
							if(rate < 700+bonusPC)
								colorNguyenlieu = Item.COLOR_ORANGE;
							else if(rate < 700 + 500+bonusPC)
								colorNguyenlieu = Item.COLOR_VIOLET;
							else if(rate < 700 + 500 + 1200+bonusPC)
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
					if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){
						int dlv=Map.abs(p.lvDetail.lv-level);
//						if(p.lvDetail.lv>72&&level>=68){// cho phep char 7x train roi item event
//							dlv=1;
//						}
						if (r.nextInt(100) < (p.rotitem?100:30) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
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
								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(Map.r.nextInt(1000)<15&&level>20&& Map.abs(p.lvDetail.lv-level)<=5){				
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
					 int pcUpnglngoaitrang=p.getPcUPNguyenLieuNgoaiTrang();
					 if(Map.r.nextInt(10000)<100+pcUpnglngoaitrang/10+bonusPC*10/Char.PC_DIV&&Map.abs(p.lvDetail.lv-level)<=1){
							Item it = Map.dropNguyenLieuSetNHS();
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.belong = p.userID;
							if (map.addItemDrop(it,actor)) {				
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
					 }
					 if(r.nextInt(10000)<1500+bonusPC/10+pcUpnglngoaitrang&&level>=30&&Map.abs(p.lvDetail.lv-level)<=5){
						 Item it = Map.dropNguyenLieuSetMonster(level);
						 it.x = x + Map.r.nextInt(10);
						 it.y = y + Map.r.nextInt(10);
						 it.colorName = 0;
						 it.belong = p.userID;
						 if (p.total_invent3>=0&&map.addItemDrop(it,actor)) {				
//							 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//							 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							 actor.addItemAutoGet(it);
						 }
					 }
				}
			}else{// chien truong dang dien ra
				if(MapMineral.isChienTruongDienRa){
					Region rg=map.getRegion(region);
					if(Map.r.nextInt(100)<dropit){
						if (r.nextInt(100) < (p.rotitem?100:PC_DROP_MANH_AN+10) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
	//						int team=map.getRegion(region).getTeamChienTruong();
							int colormanh=Item.COLOR_BLUE;
							if(r.nextInt(1000)<10){
								colormanh=Item.COLOR_YELLOW;
							}
							Item it = Map.dropManhAnRanDom(4, colormanh);// chien truong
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
					if (r.nextInt(100) < (p.rotitem?100:PC_DROP_MANH_AN+10) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
						if(Map.abs(p.lvDetail.lv-level)<=5||p.isAdmin){
							byte colorNguyenlieu = Item.COLOR_BLUE;
							int rate = r.nextInt(10000);
							if(rate <  25)
								colorNguyenlieu = Item.COLOR_ORANGE;
							else if(rate < 25 + 500)
								colorNguyenlieu = Item.COLOR_VIOLET;
							else if(rate < 25 + 500 + 1500)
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
					if(rg.getTONG_NGL_PP() > 0){
						rg.subNgl(1);
						Item it = null;
						if(r.nextInt(100) < 70)
							it = Map.dropNglGhepPP();
						else 
							it = Map.dropNglPhiPhongRanDom(Util5L.getRandomMinMax(0, 4));
						if(it!=null){
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.belong = p.userID;
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					int totalcam=rg.getToTalManhCam(0);
					int totaltim=rg.getToTalManhTim(0);
					if(totalcam>0){
						rg.subManhCam(0,1);
						Item it = Map.dropManhAnRanDom(4, Item.COLOR_ORANGE);// chien truong
						if(it!=null){
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.belong = p.userID;
							it.createOptionItem();
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
							}
						}
					}
					if(totaltim>0){
						rg.subManhTim(0,1);
						Item it = Map.dropManhAnRanDom(4, Item.COLOR_VIOLET);// chien truong
						if(it!=null){
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.belong = p.userID;
							it.createOptionItem();
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
							}
						}
					}
					p.checkFinishQuestAnMay(QuestTemplate.TYPE_DANH_CT, 0, 0, 0);
					p.checkFinishQuestForOtherClanMember(QuestTemplate.TYPE_DANH_CT, 0, 0, 0);
					if(EventNguuLangChucNu.isEventNguuLangChucNu()){
						if(EventNguuLangChucNu.isTimeNHS()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
								actor.addItemAutoGet(khoa);
							}
							Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu nhs","getkhoavn");
						}
					}
					
					if(EventNguuLangChucNu.isEventGioTo()){
						if(EventNguuLangChucNu.isTimeNHS()){
							Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
							khoa.x = x + Map.r.nextInt(10);
							khoa.y = y + Map.r.nextInt(10);
							khoa.belong = p.userID;
							if (map.addItemDrop(khoa,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
								actor.addItemAutoGet(khoa);
							}
							Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu nhs","getkhoavn");
						}
						int dlv=Map.abs(p.lvDetail.lv-level);
						/*if (r.nextInt(100) < (p.rotitem?100:30) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							short idNguyenLieu[] = {ItemTemplate.NGA_VOI,ItemTemplate.CUA_GA,ItemTemplate.MAO_NGUA};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (map.addItemDrop(it,actor)) {
								actor.sendMessage(Char.writeActorPos((Char) actor, it));
								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}*/
					}
					
					if(Map.isDropBookSkillPet()){
						Item bk = Map.dropPetBookSkill(level);
						if(bk!=null){
							bk.x = x + Map.r.nextInt(10);
							bk.y = y + Map.r.nextInt(10);
							if (map.addItemDrop(bk,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, bk));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, bk));
								actor.addItemAutoGet(bk);
								Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+bk.getName(),"droppetbk");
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
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
			}
			if(EventTet.isEventTet()&&p.haveTienDanTet()){
				 if(r.nextInt(100)<20&&level>30&& Map.abs(p.lvDetail.lv-level)<=5 && !map.isMapTu()){
					 Item it =  EventTet.dropItemET();
					 if(it!=null){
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
				 }
			 }
			/*if(EventTet.isEventTet()){
				if(Map.abs(p.lvDetail.lv-level)<=5||p.isAdmin){
					if(r.nextInt(1000) < (p.rotitem?1000:5)){
						Item it = Map.dropItemEventTet();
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
			}*/
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();

		}
		((Char) actor).checkFinishQuest(idTemplate, true, level,isNguoiRom(),isTinhAnh(),isThuLinh());
		isDead = true;
		hp = 0;
		if (reason == -2) {
			timeReBorn = -1;
		}
		bornTime = System.currentTimeMillis() + getTimeReborn();
		p.countKillMonster(canDropItem()&&Map.abs(p.lvDetail.lv-level)<=1);
		if(p.pointPk>0&&Map.abs(level-p.lvDetail.lv)<=1){// tru bot 1 
			p.pointPk--;
			if(p.pointPk<=0){
				p.isKiller=0;
				p.pointPk=0;
				p.pk=-1;
				p.sendMessage(MessageCreator.createMsgChangeTypePk(p));
				p.sendToNearPlayer(MessageCreator.createMsgChangeTypePk(p));
			}
			ItemOption option=p.hOptions.get(NameOptionItem.POINT_PK);
			option.setValue(p.pointPk);
			p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
		}
		p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
		if(map.getThuocTinhMap() == 3)
			try {
				map.addXPForChar(p, 200, false);
			} catch (IOException e) {
				e.printStackTrace();
			}
		if(MapMineral.isPetAppear()&&MapMineral.soluongPet>0&&level > 20 && Map.abs(level-p.lvDetail.lv)<=5){
			MonsterCatcher mt = new MonsterCatcher(map, Map.monsterTemplates.get(175), x, y);
			mt.region = region;
			mt.id = Map.ID_REAL_PET;
			mt.hp = 1;
			p.pet2catch = mt;
			p.sendMessage(Char.writeActorPos(p, mt));
			map.createMsgMonsterInfo(mt, p);
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" vừa phát hiện ra "+mt.getName()));
		}
		EventWorldCup.dropToken(p, EventWorldCup.NGU_HANH_SON);
	}
	@Override
	public int getTimeReborn() {
		if(MapMineral.isChienTruongDienRa)
			return 120000;
		return super.getTimeReborn();
	}

	public int getTimeLive() {
		if(MapMineral.isChienTruongDienRa)
			return 120;
		return super.getTimeLive();
	}
	@Override
	public void actorDie() {
		
	}
	@Override
	public int getPcSubDam(LiveActor ac) {
		if(!MapMineral.isChienTruongDienRa){
			int dellv=level-ac.getLevel();
			if(dellv<0&&Map.abs(dellv)>=3){
				return (Map.abs(dellv)-3)*5+5;
			}
		}
		return 0;
	}
	@Override
	public int getPcUpDam(LiveActor ac) {
		if(!MapMineral.isChienTruongDienRa){
			int dellv=level-ac.getLevel();
			if(dellv>0){
				return dellv*25;
			}
		}
		return 0;
	}
	/*@Override
	public int getPcUpDam(LiveActor ac) {
		if(!MapMineral.isChienTruongDienRa){
			int dellv=level-ac.getLevel();
			if(dellv>0){
				return dellv*25;
			}
		}
		return 0;
	}
	@Override
	public int getPcSubDam(LiveActor ac) {
		if(!MapMineral.isChienTruongDienRa){
			int dellv=level-ac.getLevel();
			if(dellv<0&&Map.abs(dellv)>=3){
				return (Map.abs(dellv)-3)*5+5;
			}
		}
		return 0;
	}*/
	/*@Override
	public boolean canFocus(LiveActor p) {
		int owner=map.getRegion(region).getTeamChienTruong();
		if(owner==-1)
			return true;
		return p.getTeamCT()!=owner;
	}*/
	@Override
	public byte getTeamCT() {
		return -1;//(byte)map.getRegion(region).getTeamChienTruong();
	}
	@Override
	public int getDeltaDam(LiveActor p) {
		return 0;
	}

	@Override
	public int getDeltaDefend(LiveActor p) {
		return 0;
	}
	@Override
	public boolean isMonsterCT() {
		return true;
	}
}
