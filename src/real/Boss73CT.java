package real;

import java.io.IOException;
import java.util.Vector;

import data.CharChientruong;
import data.ChienTruongBang;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;
import io.CMD_SERVER;
import io.Message;
import util.Util5L;

public class Boss73CT extends Boss73 {
	public Boss73CT(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y, lv);
		xp=40000* lv/10;
		nNglPhiPhong = 20;
	}
	
	@Override
	public void update() {
		super.update();
		if(!MapMineral.isChienTruongDienRa&&!map.isMapDauTruongTuDo())
			bienmat();
	}
	byte nMoneyDrop = 40;
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
		if(p == null)
			return;
		if(isDead)
			return;
		if(idAttacker != p.id)
			idAttacker = p.id;
		if(hitDie <= maxhitDie/40 * (nMoneyDrop - 1) && hitDie > 0){
			int[][] vitriRoiTien = {{x,y},{x-32,y-16},{x+32,y-16},{x-32,y+16},{x+32,y+16}};
			for(int i = 0; i < 3;i++){
				ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.XU);
				Item it = new Item(itemtemplate);
				it.x = vitriRoiTien[i][0];
				it.y = vitriRoiTien[i][1];
				it.colorName = 0;
				it.belong = p.userID;
				it.isItemBoss=true;
				it.setQuantity((Map.r.nextInt(2)+1) * 5000);
				if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//					p.sendMessage(Char.writeActorPos((Char) p, it));
//					p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
					p.addItemAutoGet(it);
				}
			}	
			nMoneyDrop--;	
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
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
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
			hp=0;
			map.getRegion(region).monstersTemp.add(id);
			map.getRegion(region).resetIdgen();
			map.getRegion(region).haveboss=false;
			if(!map.isMapDauTruongTuDo()){
				String team = "Chính phái]";
				if(p.getTeamCT()==1)
					team = "Tà phái]";
				String info = p.getName()+"["+team + " giết "+getName()+" ở "+p.map.nameMap;
				Map.sendMsgAllCharServer(
						MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
				int point=getpointByDanhHieu(p);
				p.doAddClanWarPoint(point,true);
				addPointForTeam(p.teamCT==0?ChienTruongBang.Team1:ChienTruongBang.Team2, point, p,-1,map.mapId);
			}
			Message m = null;
			try {
				m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				if (reason != 5) {
					int rd = Map.r.nextInt(100);
					if(!map.isMapDauTruongTuDo()){
						ItemTemplate tp = Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_HOANG_KIM);
						Item it1 = new Item(tp);
						p.addItemInventory(it1);
						if(rd > 50){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
								it.setQuantity(Util5L.getRandomMinMax(1, 4));
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					short idBookSkill6x[] = {723,724,725,726,727};
					if(Map.r.nextInt(1000) < (map.isMapDauTruongTuDo()?5:10)){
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
					if(!map.isMapDauTruongTuDo()){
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
								if (rd1 < 15){
									color = ItemOption.COLOR_ORANGE; // do cam
								}else if (rd1 < 40){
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
								if (map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//										actor.sendMessage(Char.writeActorPos((Char) actor, it));
//										actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
										actor.addItemAutoGet(it);
									}
								}
							}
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
						it.quantity = (Map.r.nextInt(2)+1) * 20000;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(Map.r.nextInt(100) < 40)
						ItemTemplate.RoiManhAn(actor,ItemTemplate.MANH_AN_HV_3_WHITE);
					dropNguyenLieuPhiPhong(p);
					if(Map.onpp){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.LONG_THU_NGU_SAC));
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(Map.r.nextInt(100)<50){
						Item bk = Map.dropPetBookSkill(level);
						if(bk!=null){
							bk.x = x + Map.r.nextInt(10);
							bk.y = y + Map.r.nextInt(10);
							if (map.addItemDrop(bk,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, bk));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, bk));
								actor.addItemAutoGet(bk);
							}
							Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+bk.getName(),"droppetbk");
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
				}
				if (map != null)
					map.sendAllPlayerInRegion(m, p.region);
				p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
			} catch (Exception e) {
				e.printStackTrace();
			}
			isDead = true;	
		}
	}

}
