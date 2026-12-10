package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.PartyHandler;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class BossHungCanh extends Boss73 {

	
	int SkillDelay = 10000;
	private static final short ID_SKILL = 0;
	private static final short RANGE_SKILL = 1;
	private static final short NTARGET = 2;
	private static final short ID_EFFECT = 3;
	private static final short HE = 4;
	private short indexSkill2Cast = 0;
	private short skillInfo[][] = { // skill id, range,ntarget, ideff, dame he
			{11,32,1,-1,-1},
			{5,120,20,EffectManager.EFF_CHOANG,Char.HE_THO},
			{6,80,20,EffectManager.EFF_SUY_YEU,Char.HE_KIM},
			{7,120,20,EffectManager.EFF_BONG,Char.HE_HOA},
			{8,16,1,EffectManager.EFF_CHOANG,-1},
			{10,80,10,EffectManager.EFF_SUY_YEU,Char.HE_KIM},
			{13,64,10,EffectManager.EFF_BONG,Char.HE_HOA},
			{14,80,20,EffectManager.EFF_TRUNG_DOC,Char.HE_MOC}
	};
	long timeXuatHien = 0;
	public BossHungCanh(){	
	}
	public BossHungCanh(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		nNglPhiPhong = 30;
		nItemDrop = 8;
		timeXuatHien = System.currentTimeMillis() + 120 * 60000;
		xp = 1000000;
	}
	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				try {
					long exp=getXpReceive(ef.damEff, level, null);
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p!=null&&p.isBot==-1&&!p.isCharBot()&&p.hp>0){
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
				if(hp<=0){
					Char p=CharManager.instance.getByCharID(idAttacker);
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
		doSumonCuop();
		if(target!=null&&(target.isDead||target.hp<0)){
			target=null;
		}
		Vector<LiveActor> muctieu = new Vector<LiveActor>();
		muctieu = getTarget(200, 10);
		if (target == null) {
			move2Target(0);
			if(muctieu.size()>0)
				target = muctieu.get(Map.r.nextInt(muctieu.size()));
		} else {
			if (target.getSession() == null || (target.getSession().exit)) {
				target = null;
				x = default_x;
				y = default_y;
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
			if(Map.abs(target.x - x) > 160 && Map.abs(target.y - y) > 160){
				target = null;
				return;
			}
			if(!target.isDead){
				if (target.hp > 0) {
					if (Map.abs(target.x - x) <= skillInfo[indexSkill2Cast][RANGE_SKILL] && Map.abs(target.y - y) <= skillInfo[indexSkill2Cast][RANGE_SKILL]) {
						attack((byte) skillInfo[indexSkill2Cast][ID_SKILL]);
					}else {
						move2Target(skillInfo[indexSkill2Cast][RANGE_SKILL]);
					}
				} 
			}
		}
		monster_regen();
		if(!isDead)
			if(System.currentTimeMillis() - timeXuatHien > 0){
				bienmat();
			}
	}
	
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		if(getHitDie()>0){
			hp=(int)(getHitDie()*(long)getMaxHp()/getMaxHitDie());
			isDead=false;
			return;
		}
		synchronized (this) {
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
			if (actor == null) {
				try {
					map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
				} catch (IOException e) {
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
			p.checkfinishQuestKillBoss();
			Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
			if(pt!=null){
				p.checkFinishQuestKillBossParty(pt);
			}
			hp=0;
			Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss "+getName(), "bossdie");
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
					short idBookSkill6x[] = {723,724,725,726,727};
					Item bookskill = new Item(Map.All_ITEM_TEMPLATE.get(idBookSkill6x[Map.r.nextInt(idBookSkill6x.length)]));
					bookskill.x = x + r.nextInt(20);
					bookskill.y = y + r.nextInt(20);
					bookskill.colorName = 0;
					bookskill.belong = p.userID;
					if (map.addItemDrop(bookskill,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, bookskill));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, bookskill));
						actor.addItemAutoGet(bookskill);
					}
					if(pt!=null){
						for(int i = 0;i<5;i++){
							for (int j = 0; j < pt.member.size(); j++) {
								Char pp =(pt.member.get(r.nextInt(pt.member.size())));
								if (pp != null && pp.mapID == map.mapId && pp.region == region) {
									ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
									Item it = new Item(itemtemplate);
									it.x = x + r.nextInt(20);
									it.y = y + r.nextInt(20);
									it.setQuantity(1);
									it.belong = p.userID;
									it.isItemBoss = true;
									if (map.addItemDrop(it,pp)) {
//										pp.sendMessage(Char.writeActorPos(pp, it));
//										pp.sendToNearPlayer(Char.writeActorPos(pp, it));
										pp.addItemAutoGet(it);
									}
									break;
								}
							}
						}
					}else{
						for(int i = 0;i<5;i++){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
							Item it = new Item(itemtemplate);
							it.x = x + r.nextInt(20);
							it.y = y + r.nextInt(20);
							it.setQuantity(1);
							it.belong = p.userID;
							it.isItemBoss = true;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}							
						}
					}
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10);
					Item buamayman = new Item(itemtemplate);
					buamayman.x = x;
					buamayman.y = y;
					buamayman.setQuantity(1);
					buamayman.colorName = 0;
					buamayman.belong = p.userID;
					if (map.addItemDrop(buamayman,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, buamayman));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, buamayman));
						actor.addItemAutoGet(buamayman);
					}
					int[][] vitriRoiTien = {{x,y},{x-32,y-16},{x+32,y-16},{x-32,y+16},{x+32,y+16}};
					for(int i = 0; i < 5;i++){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get((short)155));
						it.x = vitriRoiTien[i][0];
						it.y = vitriRoiTien[i][1];
						it.colorName = 0;
						it.belong = p.userID;
						it.isItemBoss=true;
						it.quantity = (Map.r.nextInt(2)+1) * 30000;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(EventTrungThu.isEventTrungThu()){
						short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.belong = p.userID;
						it.setQuantity(10 *(level / 10 - 2));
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
					if(EventHalloween.isEventHalloween()){
						for(int i=0;i<20;i++){
							Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BI_MA)); 
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.isItemBoss=true;
							it.belong = p.userID;
							it.setQuantity(1);
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}	
						}
					}
					if(EventNoel2019.isEventNoel()){
						
						short idNguyenLieu[] = { ItemTemplate.HOA_TUYET};
						Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
						itemnoel.x = x + Map.r.nextInt(10);
						itemnoel.y = y + Map.r.nextInt(10);
						itemnoel.colorName = 0;
						itemnoel.belong = p.userID;
//						itemnoel.setQuantity(5 * (level / 10 - 2));
						if (map.addItemDrop(itemnoel, actor))
						{
//							actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
							actor.addItemAutoGet(itemnoel);
						}
					}
					if(Map.r.nextInt(100)<50){
						short iditem[]={ItemTemplate.MANH_BI_KIP_8X_2};
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
						khoa.x = x + Map.r.nextInt(10);
						khoa.y = y + Map.r.nextInt(10);
						khoa.belong = p.userID;
						if (map.addItemDrop(khoa,actor)) {
							actor.addItemAutoGet(khoa);
						}
					}
					if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){
						short idNguyenLieu[] = { ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS, ItemTemplate.BANH_GS };
						Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
						itemnoel.x = x + Map.r.nextInt(10);
						itemnoel.y = y + Map.r.nextInt(10);
						itemnoel.colorName = 0;
						itemnoel.belong = p.userID;
						itemnoel.setQuantity(10*(level / 10 - 2));
						itemnoel.isItemBoss = true;
						if (map.addItemDrop(itemnoel, actor)){
							actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
							actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
//							actor.addItemAutoGet(itemnoel);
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
					for(int i = 0; i < (level/10-2) * 5; i++){
						EventWorldCup.dropToken(p, EventWorldCup.BOSS);
					}
					if(r.nextInt(100)<30){
						byte color = Item.COLOR_ORANGE;
						Item it = Map.dropItem(level,color, p.classID);
						if(it!=null){
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = (byte)color;
							it.belong = p.userID;
							it.isItemBoss = true;
							if(r.nextInt(100)<50){
								it.level+=5;
							}
							int plusRate = r.nextInt(100);
							if(plusRate < 5)
								it.plus = 10;
							else if(plusRate < 20)
								it.plus = 7;
							else if(plusRate < 50)
								it.plus = 3;
							else 
								it.plus = 0;
							if(r.nextInt(100)<30)
								it.createOptionItemMax(-1);
							else it.createOptionItem();
							if (map.addItemDrop(it,p)) {
								if(Map.checkItemGetAuto(p, it))
									p.addItemAutoGet(it);
								else{
									p.sendMessage(Char.writeActorPos(p, it));
									p.sendToNearPlayer(Char.writeActorPos(p, it));
								}
							}
						}	
					}
					if (map != null)
						map.sendAllPlayerInRegion(m, p.region);
					p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
					Map.addXPForCharNoItem(p, 5000000, true);
					for(int i = 0;i<map.getAllPlayerInRegion(region).size();i++){
						Char ch = map.getAllPlayerInRegion(region).get(i);
						if(ch!=null&&near(ch,150)){
							Map.addXPForCharNoItem(p, 1000000, true);
						}
					}
					///// qua ngau nhien cho pt va nguoi xung quanh
					short listgift[] =  {-1,ItemTemplate.BUA_DIET_MA,ItemTemplate.LENH_BAI_GIA_TOC,ItemTemplate.DA_CUONG_HOA_1,ItemTemplate.BUA_MAY_MAN,ItemTemplate.DA_CUONG_HOA_2};
					for (int i = 1; i < numberItem[level / 10 - 2]; i++) {
						if(pt!=null){
							for (int j = 0; j < pt.member.size(); j++) {
								Char pp =(pt.member.get(r.nextInt(pt.member.size())));
								if (pp != null && pp.id != id && pp.mapID == map.mapId && pp.region == region) {
									p = pp;
									break;
								}
							}
						}
						short typeItem = listgift[r.nextInt(listgift.length)];
						if(typeItem > -1){
							Item it = new Item(Map.All_ITEM_TEMPLATE.get(typeItem));
							it.x = x + r.nextInt(48);
							it.y = y + r.nextInt(48);
							it.colorName = 0;
							it.belong = p.userID;
							it.isItemBoss = true;
							if (map.addItemDrop(it,p)) {
								if(Map.checkItemGetAuto(p, it))
									p.addItemAutoGet(it);
								else{
								p.sendMessage(Char.writeActorPos(p, it));
								p.sendToNearPlayer(Char.writeActorPos(p, it));
								}
							}
						}else{
							byte color = r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET;
							Item it = Map.dropItem(level,color, p.classID);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = (byte)color;
								it.belong = p.userID;
								it.isItemBoss = true;
								if(r.nextInt(100)<50){
									it.level+=5;
								}
								int plusRate = r.nextInt(100);
								if(plusRate < 5)
									it.plus = 5;
								else if(plusRate < 20)
									it.plus = 3;
								else if(plusRate < 50)
									it.plus = 1;
								else 
									it.plus = 0;
								it.createOptionItem();
								if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
									if(Map.checkItemGetAuto(p, it))
										p.addItemAutoGet(it);
									else{
									p.sendMessage(Char.writeActorPos(p, it));
									p.sendToNearPlayer(Char.writeActorPos(p, it));
									}
								}
							}
						}
					}
//					for (int j = 0; j < pt.member.size(); j++) {
//						Char pp = CharManager.instance.getCharByCharDbID(pt.member.get(j).charDbID);
//						if (pp != null && pp.id != id && pp.mapID == map.mapId && pp.region == region) {
//							p = pp;
//							break;
//						}
//					}
					for(int i = 0;i < 10;i++){
						Item it = null;
						it = Map.dropManhAnRanDom(r.nextInt(6), r.nextInt(100)<70?Item.COLOR_YELLOW:(r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET));
						it.x = x + r.nextInt(48);
						it.y = y + r.nextInt(48);
						it.setQuantity(1);
						it.lock = 0;
						it.belong = p.userID;
						it.isItemBoss = true;
						if (map.addItemDrop(it,p)) {
							p.sendMessage(Char.writeActorPos(p, it));
							p.sendToNearPlayer(Char.writeActorPos(p, it));
						}
					}
					for(int i = 0;i<10;i++){
						Item it = Map.dropNglGhepPP();
						it.x = x + r.nextInt(20);
						it.y = y + r.nextInt(20);
						it.setQuantity(1);
						it.isItemBoss = true;
						if (map.addItemDrop(it,p)) {
							p.sendMessage(Char.writeActorPos(p, it));
							p.sendToNearPlayer(Char.writeActorPos(p, it));
						}
					}
					for(int i = 0; i < r.nextInt(5) + 5;i++){
						Item it = Map.dropNglPhiPhongRanDom(r.nextInt(100)<70?Item.COLOR_VIOLET:Item.COLOR_ORANGE);
						it.x = x + r.nextInt(48);
						it.y = y + r.nextInt(48);
						it.setQuantity(1);
						it.lock = 0;
						it.isItemBoss = true;
						if (map.addItemDrop(it,p)) {
							p.sendMessage(Char.writeActorPos(p, it));
							p.sendToNearPlayer(Char.writeActorPos(p, it));
						}
					}
					for(int i = 0; i < 5;i++){
						 ItemTemplate ittemplate = Map.All_ITEM_TEMPLATE.get(r.nextInt(100)<50?ItemTemplate.THUC_AN_THAO_DUOC:ItemTemplate.THUC_AN_CON_TRUNG);			
						 Item it = new Item(ittemplate);	
						 it.x = x + Map.r.nextInt(48);
						 it.y = y + Map.r.nextInt(48);
						 it.isItemBoss = true;
						 it.setQuantity(1);
						 if (map.addItemDrop(it,p)) {				
							 p.sendMessage(Char.writeActorPos(p, it));					
							 p.sendToNearPlayer(Char.writeActorPos(p, it));
						 }	
					}
					int nPetBookSkill = r.nextInt(3)+1;
					for(int i = 0;i<nPetBookSkill;i++){
						Item petSkill = Map.dropPetBookSkill(level);
						if(petSkill!=null){
							petSkill.x = x + Map.r.nextInt(10);
							petSkill.y = y + Map.r.nextInt(10);
							if (map.addItemDrop(petSkill,actor)) {
								actor.sendMessage(Char.writeActorPos((Char) actor, petSkill));
								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, petSkill));
								Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+petSkill.getName(),"droppetbk");
							}
						}
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			isDead = true;
			hp = 0;	
		}
	}
	
	public static byte idSkillTest = 0;
	
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if (now - lastTimeDoSummon > 300000 && monsMinion.size() <= 0) {
				lastTimeAttack = now;
				lastTimeDoSummon = now;
				lastTimeDoSkill = now;
				timeWaitSumonMinion=System.currentTimeMillis()+2000;
				prepareToSummonMinions();
				return;
			}
			bossDoSkill(indexSkill2Cast/*idskill, (byte) skillInfo[indexSkill2Cast][NTARGET], skillInfo[indexSkill2Cast][RANGE_SKILL],skillInfo[indexSkill2Cast][ID_EFFECT], 5000*/);
			lastTimeAttack = now;
			indexSkill2Cast = (short) r.nextInt(skillInfo.length);
			attackDelay = Util5L.getRandomMinMax(2000,5000);
		}
	}
	
	@Override
	public void doSumonCuop() {
		if(System.currentTimeMillis()-timeWaitSumonMinion>=0&&timeWaitSumonMinion>0){
			timeWaitSumonMinion=0;
			sendToNearPlayer(MessageCreator.createMsgChat(id, "Thử sức với đồ đệ của ta trước", Actor.CAT_MONSTER));
			for (int i = 0; i < 5 ; i++) {
				BotThachDau c=new BotThachDau(null);
				c.initInfoBot(i, 85, true);
				c.region = region;
				c.map = map;
				c.x = c.xfirst = x + Map.r.nextInt(32);
				c.y = c.yfirst = y + Map.r.nextInt(32);
				map.playerJoin(c, c.region);
//						if(target!=null)
//							c.target = target;
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_POS_SUMMON;
				eff.timeExist = System.currentTimeMillis();
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = c.id;
				eff.x = c.x / 16;
				eff.y = c.y / 16;
				eff.cat = c.cat;
				eff.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop,"bosshungcanh1");
				sendToNearPlayer(m2);
				c.setOwner(this);
				monsMinion.add(c);
			}
		}	
	}
	
	public void bossDoSkill(short index/*byte idSkill, byte nTarget, int RangeAtk,
			short idEff, int timeEff*/) {

		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int ncurrentTarget = 0;
		try {
			int ahp = 0;
			if(skillInfo[index][NTARGET] > 1){
				Vector<Char>allplayer=map.getAllPlayerInRegion(region);
				for (int i = 0; i < allplayer.size(); i++) {
					LiveActor c = allplayer.get(i);
					if (!c.isDead && c.getHp() > 0 && c.isAvailable() && !c.isCharBot())
						if (c.near(this, skillInfo[index][RANGE_SKILL])) {
							ahp = attackDam(c, skillInfo[index][ID_SKILL],skillInfo[index][HE]);
							ahp -= c.subAttacked(ahp,this);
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
										subHitDie(nhit,"bossdoskill bosshunhcanh");
									}
									ahp = 0;
									map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
								}
							}
							allDam.add(ahp);
							ncurrentTarget++;
							if(ncurrentTarget == skillInfo[index][NTARGET])
								break;
						}
				}
			}else{
				ahp = attackDam(target, skillInfo[index][ID_SKILL],skillInfo[index][HE]);
				ahp -= target.subAttacked(ahp,this);
				allTatget.add(target);
				if (ahp <= 0) {
					target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
							Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
				}
				if(target.isKhangDonDanh()){
					int bd = target.khang_don_danh_pp(ahp);
					if(bd>0){
						if(countMonsterMinion()<=0){
							hp-=bd;
							if(hp<=0){
								hp=0;
								onDie(target, 0,target);
							}
							subHitDie(100,"bossdoskill bosshunhcanh 2");
						}
						ahp = 0;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					}
				}
				allDam.add(ahp);
			}
			if (allTatget.size() > 0) {
				Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
				m.dos.writeByte(1);
				m.dos.writeShort(id);
				m.dos.writeInt(this.hp);
				m.dos.writeByte(allTatget.get(0).cat);
				m.dos.writeByte(allTatget.size());
				for (int i = 0; i < allTatget.size(); i++) {
					m.dos.writeShort(allTatget.get(i).id);
					m.dos.writeInt(allDam.get(i)); 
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
				m.dos.writeByte(skillInfo[index][ID_SKILL]);
				for (int i = 0; i < allTatget.size(); i++) {
					LiveActor tg = allTatget.get(i);
					tg.sendMessage(m);
					tg.sendToNearPlayer(m);
					if(skillInfo[index][ID_EFFECT]>0){
						if (!tg.isKimChungTrao() && !tg.isKhangHieuUngTT()) {
							int timeEffect = 5000;
							if (tg.getHp() > 0) {
								if (tg.hEffectServer.get(skillInfo[index][ID_EFFECT]) == null) {
									EffectManager eff = new EffectManager();
									eff.id = skillInfo[index][ID_EFFECT];
									eff.timeExist = System.currentTimeMillis() + timeEffect;
									eff.type = EffectManager.TYPE_AT_ACTOR;
									eff.idActor = tg.id;
									eff.x = tg.x;
									eff.y = tg.y;
									eff.cat = tg.cat;
									if(eff.id == EffectManager.EFF_TRUNG_DOC){
										eff.id_cPoison = id;
										eff.listCharAttack.put(id, id);
										eff.damEff = 1500 * allDam.get(i)/ Char.PC_DIV;
									}
									tg.doAddEffect(eff, null,timeEffect);
									eff.paintTop = 1;
									Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
											eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"bosshungcanh2");
									tg.sendMessage(m1);
									tg.sendToNearPlayer(m1);
								}
							}
						}
					}
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("boss giet 2");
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
	public int attackDam(LiveActor actor, int idSkill, int HE_DAME) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		if(Map.r.nextInt(100)<10)
			return 0;// miss
		int dam[] = new int[2];
		int totalPlayerAttack = getTarget(100,200).size();
		if(totalPlayerAttack <= 0)
			totalPlayerAttack = 1;
		int hesoDame = 350 / totalPlayerAttack;
		if(hesoDame < 20)
			hesoDame = 20;
		if(HE_DAME==-1){
			dam[0] = (target.getMaxHp() * hesoDame / 100) * Util5L.getRandomMinMax(1000, 1500) / 1000;
		}else{
			dam[0] = target.getMaxHp() / 20;
			dam[1] = (target.getMaxHp() * hesoDame / 100) * Util5L.getRandomMinMax(1000, 1500) / 1000;
		}
		int khang[] = actor.getKhang(HE_DAME);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
		int finaldam = dam[0] + damhe;
		int triettieust=actor.getTrietTieuSatThuong();
		if(finaldam>0)
			finaldam-=triettieust;
		int pcGiamst= actor.getPcGiamSatThuongBoss(); ;
		if(pcGiamst > 7000)
			pcGiamst = 7000;
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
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
//		finaldam = 1;
		return finaldam;
	}
	
	@Override
	public int[] getKhang(int classid) {
		int khang[] = new int[2];
		int totalPlayerAttack = getTarget(100,200).size();
		if(totalPlayerAttack <= 0)
			totalPlayerAttack = 1;
		khang[0] = 200/totalPlayerAttack + r.nextInt(1000);
		khang[1] = 200/totalPlayerAttack + r.nextInt(1000);
		return khang;
	}
	
	public Vector<LiveActor> getTarget(int range, int maxTarget) {
		Vector<LiveActor> targets = new Vector<LiveActor>();
		for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
			if (targets.size() < maxTarget) {
				Char c = map.getAllPlayerInRegion(region).get(i);
				if(c.isAvailable()&&!c.isDead&&c.hp>0&&!c.isCharBot())
					if (near(c, range)) {
						targets.add(c);
					}
			}
		}	
		return targets;
	}
	
	public void move2Target(int range2Target) {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > 400) {
			lastTimeMove = now;
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > range2Target){
					int distance = Math.abs(x - target.x);
					if(distance > 48)
						distance = 48;
					if (x < target.x) {
						xx = x + distance;
					} else {
						xx = x - distance;
					}
				}
				if (Math.abs(y - target.y) > range2Target){
					int distance = Math.abs(y - target.y);
					if(distance > 48)
						distance = 48;
					if (y < target.y)
						yy = y + distance;
					else
						yy = y - distance;
				}
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				} else {
					if(x < target.x)
						x = target.x + 48;
					else
						x = target.x - 48;
					if(y  < target.y)
						y = target.y + 48;
					else y = target.y - 48;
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
					} else {
						x = default_x;
						y = default_y;
					}
					if (Math.abs(x - default_x) > 160 || Math.abs(y - default_y) > 160) {
						x = default_x;
						y = default_y;
					}
				}
			}
//			sendToNearPlayer(Char.writeActorPos((Char)target, this));
			EffectManager eff = hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU);
			if (eff != null) {
				hp -= eff.damEff;
				sendMessage(MessageCreator.createMsgUpdateMpHp(this,
						-eff.damEff, 0, NameOptionItem.COLOR_ITEM_YELLOW, "","", -1));
				if (hp <= 0) {
					hp = 0;
					Char killer = CharManager.instance.getCharByCharDbID(eff.idAttacker);
					if(killer==null){
						killer=CharManager.instance.getCharByCharDbIDOut(eff.idAttacker);
					}
					onDie(killer, 0, killer);
				}
			}
		}
	}
	@Override
	public boolean isGlobalBoss() {
		return true;
	}
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
		if(p == null)
			return;
		if(isDead)
			return;
		if(idAttacker != p.id)
			idAttacker = p.id;
		if(getHp() <= getMaxHp()*nItemDrop/10){
			byte color = -1;
			int rd1 = r.nextInt(100);
			if (rd1 < nItemDrop*10) {
				color = ItemOption.COLOR_YELLOW; // do cam
			} else if (rd1 < 100 - (nItemDrop*10 + 15) ) {
				color = ItemOption.COLOR_VIOLET; // do tim
			} else
				color = ItemOption.COLOR_ORANGE;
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
					it.plus = 5;
				else if (plusRate < 20)
					it.plus = 3;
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
			nItemDrop--;
		}
		if(hitDie <= maxhitDie/30 * (nNglPhiPhong - 1) && hitDie > 0){
			nNglPhiPhong--;
			Item it = Map.dropNglPhiPhongRanDom(normalBoss.colorNglPP[nNglPhiPhong]);// chien truong
			it.x = x + Map.r.nextInt(32);
			it.y = y + Map.r.nextInt(32);
			it.belong = p.userID;
			it.isItemBoss = true;
			it.lock = 0;
			if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
				p.sendMessage(Char.writeActorPos((Char) p, it));
				p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
				p.addItemAutoGet(it);
			}
		}
	}
	@Override
	public void removeMonsterMinion(LiveActor mons) {
		monsMinion.remove(mons);
	}
	@Override
	public void subHp(int hp) {
		if(hp > 400000){
			removeAllEff();
			EffectManager eff = new EffectManager();
			eff.id = EffectManager.EFF_TIEN_KHI;
			eff.timeExist = System.currentTimeMillis() + 1000;
			eff.type = EffectManager.TYPE_AT_ACTOR;
			eff.idActor = id;
			eff.x = x;
			eff.y = y;
			eff.cat = cat;
			eff.paintTop = 1;
			Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,
					eff.getTimeExist(), eff.type, eff.idActor, eff.x,
					eff.y, eff.cat, eff.paintTop,"bosshungcanh3");
			map.sendAllPlayerInRegion(m, region);
		}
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
			hitDie-=50;
		}
	}
}
