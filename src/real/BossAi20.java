package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;

public class BossAi20 extends Boss73 {
	public BossAi20(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y, lv);
//		timeSummon = System.currentTimeMillis();
		xp=15000* lv/10;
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
					Database.instance.saveOrtherLog("", "", "Boss ải 20 trúng độc chết. dame độc:"+ef.damEff, "infobossphoban");
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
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
		if (isDead) {
			return;
		}
//		if (beStune) {
//			if (System.currentTimeMillis() > timeBeStune)
//				beStune = false;
//			return;
//		}
		if (target == null) {
			move();
		} else {
			//
			if (target.getSession() == null || (/*target.getSession() != null && */target.getSession().exit)) {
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
			if (target.hp > 0 && Map.abs(target.x - x) <= getRangeAttack()
					&& Map.abs(target.y - y) <= getRangeAttack()) {
				if (target.hp > 0) {
					move();
					attack(getskillActtack());
				}
			} else {
				move();
			}
		}
		monster_regen();
	}
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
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
//			Database.instance.saveOrtherLog("", p.charname, p.charname + " giet boss ải 20 trong "+(System.currentTimeMillis()-timeSummon)/1000+"s. hp boss "+hp , "bossvuotaidie");
			map.getRegion(region).monstersTemp.add(id);
			Message m = null;
			try {
				m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				int rd = Map.r.nextInt(100);
				short typeRuong;
				if (rd < 40)
					typeRuong = ItemTemplate.RUONG_VANG;
				else
					typeRuong = ItemTemplate.RUONG_BAC;

				ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(typeRuong);
				Item it = new Item(itemtemplate);
				if (it != null) {
					it.x = x;
					it.y = y;
					it.belong = p.userID;
					if(p.map.isMapPhoBan())
					Database.instance.saveOrtherLog("", p.charname, "nhan ruong "+it.getName()+" > co phi hay ko: "+p.isPhoBanMatPhi(), "nhanruong");
					if(p.isPhoBanMatPhi()){
						ItemOption op=new ItemOption(NameOptionItem.XU_NHAN_X, 2, 0);
						it.allOptionItem.put(NameOptionItem.XU_NHAN_X, op);
					}
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				short idBookSkill[] = { 159, 164, 171, 176, 181 };
				short idBookSkill5x[]={412,413,414,415,416};
				if (Map.r.nextInt(100) < 40) {
					ItemTemplate itemtemplate1 = Map.All_ITEM_TEMPLATE.get(idBookSkill[Map.r.nextInt(idBookSkill.length)]);
					if(level>=50){
						itemtemplate1 = Map.All_ITEM_TEMPLATE.get(idBookSkill5x[Map.r.nextInt(idBookSkill5x.length)]);
					}
					Item it1 = new Item(itemtemplate1);
					it1.x = x;
					it1.y = y;
					it1.colorName = 0;
					it1.belong = p.userID;
					if (map.addItemDrop(it1,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it1));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it1));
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
					it1.setQuantity(8 *(level / 10 - 2));
					if (map.addItemDrop(it1,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it1));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it1));
						actor.addItemAutoGet(it1);
					}	
				}
				if(Map.r.nextInt(100)<10){
					short iditem[]={ItemTemplate.MANH_BI_KIP_8X_3};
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
					itemnoel.setQuantity(5 * (level / 10 - 2));
					if (map.addItemDrop(itemnoel, actor))
					{actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
					actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
					actor.addItemAutoGet(itemnoel);
					}
				}
				if(EventNoel2019.isEventNoel()){
					
					short idNguyenLieu[] = { ItemTemplate.HOA_TUYET};
					Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
					itemnoel.x = x + Map.r.nextInt(10);
					itemnoel.y = y + Map.r.nextInt(10);
					itemnoel.colorName = 0;
					itemnoel.belong = p.userID;
//					itemnoel.setQuantity(5 * (level / 10 - 2));
					if (map.addItemDrop(itemnoel, actor))
					{
//						actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
						actor.addItemAutoGet(itemnoel);
					}
				}
				if(EventTet.isEventTet()){
					Item vongkimco = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.VONG_KIM_CO));
					vongkimco.x = x+Map.r.nextInt(20);
					vongkimco.y = y+Map.r.nextInt(20);
					vongkimco.belong = p.userID;
					vongkimco.lock = 1;
					if (map.addItemDrop(vongkimco,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, vongkimco));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, vongkimco));
						actor.addItemAutoGet(vongkimco);
					}
					if(Map.r.nextInt(100)<10){
						Item cd = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIEU_CONG_DUC));
						cd.x = x + Map.r.nextInt(10);
						cd.y = y + Map.r.nextInt(10);
						cd.isItemBoss=true;
						cd.belong = p.userID;
						cd.quantity=1;
//						short[] pointcd = {-1,-2,20,50};
						short[] pointcd = {1,10,20,50};
						int[] pc = {80,10,8,2};
						if(p.diemCongDuc>=700){
							pc = new int[]{800,100,2,1};
						}
//						int[] pc = {10,1,2000,100};
//						if(p.diemCongDuc>150)
//							pc = new int[]{0,0,2000,100};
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, cd));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, cd));
							actor.addItemAutoGet(cd);
						}
					}
				}
				byte colorNguyenlieu = Item.COLOR_BLUE;
				int rate = r.nextInt(10000);
				if(rate < 100)
					colorNguyenlieu = Item.COLOR_ORANGE;
				else if(rate < 100 + 500)
					colorNguyenlieu = Item.COLOR_VIOLET;
				else if(rate < 100 + 500 + 1500)
					colorNguyenlieu = Item.COLOR_YELLOW;
				it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
				if(it!=null){
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.belong = p.userID;
					it.setQuantity( Util5L.random(1, 3));
					if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
						actor.sendMessage(Char.writeActorPos((Char) actor, it));
						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					}
				}
				ItemTemplate.RoiManhAn(actor,ItemTemplate.MANH_AN_HV_1_WHITE);
				if (map != null)
					map.sendAllPlayerInRegion(m, p.region);
				p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
			} catch (Exception e) {
				e.printStackTrace();
			}
			isDead = true;
			hp = 0;
		}
	}
	@Override
	public void BossDropItemPerHPlost(Char p) {
	}
//	@Override
//	public boolean isBossPhoBan() {
//		return true;
//	}
}
