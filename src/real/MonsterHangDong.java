package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.SkillTemplate;
import util.Util5L;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;

public class MonsterHangDong extends Monster {

	public MonsterHangDong() {
	}

	public MonsterHangDong(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
	}

	public MonsterHangDong(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
		xp=MAX_EXP*3;
	}
	public int[] getDame(int idskill, SkillTemplate skill) {
		int value[] = new int[] { HE_SO_DAM_QUAI * level, 0 };
		return value;
	}
	@Override
	public int getXpReceive(int hpLost, int lvChar, Char p) {
		if (!canGetExp()) {
			return 0;
		}
		if(!map.getRegion(region).canReceiveExp())
			return 0;
		int xpGet = 0;
		int result = 0;
		int deltalv = 0;
		if ((hp <= 0 && xp == 0) || hpLost <= 0) {
			return 0;
		}
		if (hpLost >= maxhp && hp == maxhp || (hp <= 0 && xp > 0)) {// nhan du
																	// luong xp
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if (result < 0)
				result = 1;
			return result;// getMonsterTemplate().rcvXp;
		}
		if (hpLost >= hp && hp > 0) {
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if (result < 0)
				result = 1;
			return result;
		}
		if (hp <= 0 && xp == 0) {
			return 0;
		}
		float percentHp = 0;
		if (isBoss) {
			float hpl = hpLost;
			percentHp = (hpl * 100) / hp;// % mau monster bi mat

		} else {
			percentHp = (hpLost * 100) / hp;// % mau monster bi mat
		}
		if (hpLost > 0 && percentHp <= 0)
			percentHp = 1;

		xpGet = (int) (xp * percentHp) / 100;
		if (xp > 0 && xpGet <= 0)
			xpGet = 1;
		xp -= xpGet;
		if (xp < 0)
			xp = 1;
		result = xpGet + ((xpGet * deltalv) / 100);
		if (result < 0)
			result = 1;

		return result;
	}
	@Override
	public int[] getKhang(int classid) {
		RegionHangDongBang rg=(RegionHangDongBang)map.getRegion(region);
		if(rg!=null&&rg.isHangDongTang3()){
			return new int[]{0,70};
		}
		return super.getKhang(classid);
	}
	@Override
	public int getPcSubDam(LiveActor ac) {
		return 0;
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong()) 
			return 0;// miss
		if(actor.isNeTT()){
			if(Map.r.nextInt(100) < 20)
				return 0;
		}
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		RegionHangDongBang rg=(RegionHangDongBang)map.getRegion(region);
		int dam[] = { 10 * actor.getLevel(), (rg.getDamMonster()*actor.getMaxHp())/100 };
		int khang[] = actor.getKhang(he);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
		int finaldam = dam[0] + damhe;
		if ((he + 2) % 5 == actor.he) {//
			finaldam += finaldam * 2 / 5;
		}
		long pcsubdam=getPcSubDam(actor);
		
//		System.out.println("DAM quai TAN CONG: "+dam[0]+" >> "+damhe+" >> "+pcsubdam);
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
//		System.out.println("GIAM ST QUAI: "+pcKhangst);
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
//		System.out.println("DAM CUOI : "+finaldam);
		return finaldam;

	}
	public void monster_regen() {
		/*if(maxhitDie>0){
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
		}*/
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
			if (target.getSession() == null || (/*target.getSession() != null &&*/ target.getSession().exit)) {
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
	@Override
	int getMaxExp() {
		return super.getMaxExp()*3;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		all_char_poison.removeAllElements();
		removeAllEff();
		if(actor==null){
			try {
				Message m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(0); // A
				m.dos.writeShort(this.id); // B
				map.sendAllPlayerInRegion(m,region);
//				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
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
		if(isTinhAnh()||isThuLinh()){
			byte oldColor=colorName;
			colorName=0;
			map.sendAllMonsterInfo2Char(this);
			colorName=oldColor;
		}
		Message m = null;
		try {
			map.getRegion(region).monstersTemp.add(id);
			if(map.getRegion(region).getRangeDestroy()>0){
				Vector<Char>allPlayer=map.getRegion(region).getAllPlayer();
				doDestroy(allPlayer, map.getRegion(region).getRangeDestroy());
			}
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if(!p.isCharBot()&&Map.onoffbanghoi){
				int nItemDrop = 1;				
				int bonusPC = 0;							
				if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
					bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();				
				// rot vang				
				if(Map.r.nextInt(1000)<10||p.isAdmin&&Map.isAdminTest){	
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)155);
					Item it = new Item(itemtemplate);
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.colorName = 0;
					it.belong = p.userID;
					if(it.isXu()){
						it.quantity = Util5L.getRandomMinMax(5000,10000);
					}
					int pcXuRoi = actor.getPcXuRoi();							
					if(pcXuRoi > 0)					
						it.quantity+= it.quantity*pcXuRoi/Char.PC_DIV;						
					if(p.isTangXuRot()){							
						it.quantity += it.quantity/2;			
					}
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}				
				int pcdropitem=20;					
				if (r.nextInt(100) < (p.rotitem?100:pcdropitem)) {				
					if(p.nhapmon){
						int color=0;
						int rd = r.nextInt(10000);
						if (rd <= 50/*+bonusPC*/){
							color = ItemOption.COLOR_ORANGE; // do cam
						}else if (rd <= 150 + 50/* + bonusPC*/){
							color = ItemOption.COLOR_VIOLET; // do tim
						}else if (rd <= 900 + 200 /*+ bonusPC*/)
							color = ItemOption.COLOR_YELLOW; // do trang - troll
						else if (rd <= 1000 + 1100 /*+ bonusPC*/)
							color = ItemOption.COLOR_BLUE; // do xanh
						else
							color = ItemOption.COLOR_WHITE; // do trang
						for (short i = 0; i < nItemDrop; i++) {
							Item it = Map.dropItem(p.lvDetail.lv,color, p.classID);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								it.colorName = (byte)color;
								if(r.nextInt(100)<1+(bonusPC/100)){
									it.level+=5;
								}
								if(bonusPC > 0){
									if(r.nextInt(10000)<bonusPC)
										it.createOptionItemMax(-1);
									else it.createOptionItem();
								}else
									it.createOptionItem();
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
//									if(Map.checkItemGetAuto(p, it))
										actor.addItemAutoGet(it);
								}
							}
						}				
					}	
				}
				if (r.nextInt(1000) < (p.rotitem?100:PC_DROP_MANH_AN)) {
					if(p.isAdmin){
						Item it = Map.dropManhAnRanDom(level>=50?1:0, 0);
						if(it!=null){
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.belong = p.userID;
							it.createOptionItem();
//								System.out.println("CHECK ROT MANH AN "+Map.checkItemGetAuto((Char)actor,it));
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
				}
				if (r.nextInt(100) < (p.rotitem?100:PC_DROP_MANH_AN)) {
					if(p.isAdmin){
						byte colorNguyenlieu = Item.COLOR_WHITE;
						int rate = r.nextInt(10000);
						if(rate < 20+bonusPC)
							colorNguyenlieu = Item.COLOR_ORANGE;
						else if(rate < 20 + 300+bonusPC)
							colorNguyenlieu = Item.COLOR_VIOLET;
						else if(rate < 20 + 300 + 1200+bonusPC/3)
							colorNguyenlieu = Item.COLOR_YELLOW;
						else if(rate < 20 + 300 + 1200 + 3500+bonusPC)
							colorNguyenlieu = Item.COLOR_BLUE;
						Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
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
				}	
			 }
			 
			if(r.nextInt(100) < 5){
				if(p.getClan() != null){
					Short[] nglBang = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC,ItemTemplate.LONG_THACH};
					Item it1 = new Item(Map.All_ITEM_TEMPLATE.get(nglBang[r.nextInt(nglBang.length)]));
					it1.x = x + Map.r.nextInt(10);
					it1.y = y + Map.r.nextInt(10);
					if (map.addItemDrop(it1,actor)) {
//						actor.sendMessage(Char.writeActorPos(p, it1));
//						actor.sendToNearPlayer(Char.writeActorPos(p, it1));
						actor.addItemAutoGet(it1);
					}
				}	
			}
			
			if(r.nextInt(1000)<50){				
				 ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(r.nextInt(100)<70?ItemTemplate.THUC_AN_THIT:
					 (r.nextInt(100)<20?ItemTemplate.THUC_AN_THAO_DUOC:ItemTemplate.THUC_AN_CON_TRUNG));				
				 Item it = new Item(itemtemplate);	
				 it.x = x + Map.r.nextInt(10);
				 it.y = y + Map.r.nextInt(10);
				 it.colorName = 0;
				 it.belong = p.userID;		 
				 if(it.getIdTemplate()==ItemTemplate.THUC_AN_THAO_DUOC)
					 it.lock = 1;
				 if (map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);	
				 }
			}
			 if(Map.isDropNglPPNotLock()){
				 byte colorNguyenlieu = Item.COLOR_WHITE;
					int rate = r.nextInt(10000);
					if(rate < 500)
						colorNguyenlieu = Item.COLOR_ORANGE;
					else if(rate < 500 + 1000)
						colorNguyenlieu = Item.COLOR_VIOLET;
					else if(rate < 500 + 1000 + 2000)
						colorNguyenlieu = Item.COLOR_YELLOW;
					else if(rate < 500 + 1000 + 2000 + 3500)
						colorNguyenlieu = Item.COLOR_BLUE;
					Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
					if(it!=null){
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.belong = p.userID;
						it.lock = 0;
						if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//					 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//					 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					 actor.addItemAutoGet(it);
				 }
			 }
			 if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){				
				 if (r.nextInt(100) < (p.rotitem?100:30)) {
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
			 }
			 if(EventHalloween.isEventHalloween()){
				 if(p.canDropRuongMaQuai()&&Map.abs(p.lvDetail.lv-level)<=5&& !map.isMapTu()){
					 Item ruong = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
					 ruong.x = x + Map.r.nextInt(10);
					 ruong.y = y + Map.r.nextInt(10);
					 ruong.belong = p.userID;
					if (map.addItemDrop(ruong,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, ruong));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, ruong));
						actor.addItemAutoGet(ruong);
					}
				 }
			 }
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();

		}
		isDead = true;
		hp = 0;
		if (reason == -2) {
			timeReBorn = -1;
		}
		bornTime = System.currentTimeMillis() + timeReBorn;
		p.countKillMonster(canDropItem()&&Map.abs(p.lvDetail.lv-level)<=1);
		if(p.haveGiet_HoiHP()){
			p.hp += getMaxHp()/100;
			p.sendMessage(MessageCreator.createMsgUpdateMpHp(this, getMaxHp()/100,0,
					NameOptionItem.COLOR_ITEM_WHITE, "", "update char 4",
					-1));
		}
		/*if(p.pointPk>0&&Map.abs(level-p.lvDetail.lv)<=1||map.isMapTu()){// tru bot 1
			p.subPointPk(1);
		}
		p.addXpForClan(getXpClanReceive(p.lvDetail.lv));*/
	}
	
	@Override
	public int getTimeLive() {
		return -2;
	}
	@Override
	public int getTimeReborn() {
		// TODO Auto-generated method stub
		return -2;
	}
	@Override
	public boolean isMonsterHangDong() {
		return true;
	}
	@Override
	public boolean isMonsterHangDongTang1() {
		RegionHangDongBang rg=(RegionHangDongBang)map.getRegion(region);
		return rg.isHangDongTang1();
	}
	public void doDestroy(Vector<Char>allchar,int range){
		try {
			long pc=(range%5*10)+30;
			for(int i=0;i<allchar.size();i++){
				Char c=allchar.get(i);
				if(c!=null&&c.hp>0&&c.mapID==map.mapId&&Map.inRangeActor(this, c,range*Map.size)){
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_MONSTER_DESTROY;
					eff.timeExist = System.currentTimeMillis()+1000;
					eff.type = EffectManager.TYPE_STAND;
					eff.idActor = c.id;
					eff.x = c.x / 16;
					eff.y = c.y / 16;
					eff.cat = c.cat;
					eff.paintTop = 1;
					
					int dam=(int)(pc*c.getMaxHp()/100);
					Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
							eff.x, eff.y, eff.cat, eff.paintTop,dam);
					c.sendMessage(m2);
					c.sendToNearPlayer(m2);
					c.hp-=dam;
					if(c.hp<=0){
						c.onDie(null, -1001, null);
						c.sendMenuDie("monsterhangdong");
					}
				}
			}
		} catch (Exception e) {
		}
		
	}
	@Override
	public int getChangeStPhanDon(LiveActor actor) {
		RegionHangDongBang rg=(RegionHangDongBang)map.getRegion(region);
		if(rg!=null&&rg.isHangDongTang3()){
			if ((he + 2) % 5 == actor.he) {//
				return 2000;
			}else if ((he + 3) % 5 == actor.he) {//
				return -1500;
			}
		}
		return super.getChangeStPhanDon(actor);
	}
	@Override
	public boolean haveBackDam() {
		RegionHangDongBang rg=(RegionHangDongBang)map.getRegion(region);
		if(rg!=null&&rg.isHangDongTang3()){
			return Map.r.nextInt(100)<50;
		}
		return false;
	}
	@Override
	public int getBackDam() {
		RegionHangDongBang rg=(RegionHangDongBang)map.getRegion(region);
		if(rg!=null&&rg.isHangDongTang3()){
			return 3000;
		}
		return 0;
	}
	@Override
	public int getPcUpDam() {
		return 0;
	}
	@Override
	public int getPcUpDam(LiveActor ac) {
		return 0;
	}	
}
