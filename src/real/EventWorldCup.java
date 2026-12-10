package real;

import java.util.Random;
import java.util.Vector;

import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;

public class EventWorldCup {
	public static Random r = new Random(System.currentTimeMillis());
	public static boolean isEventWorldCup(){
		return Char.getDayTime(0).compareTo("2022-05-31 23:59:59")<0;
	}
//	public static short totalGoldBall = 50;
	public static short totalShilverBall = 400;
	public static final byte TRAIN_QUAI = 0;
	public static final byte THU_YEU = 1;
	public static final byte NGU_HANH_SON = 2;
	public static final byte SINH_TU_COC = 3;
	public static final byte CUONG_HOA = 4;
	public static final byte NANG_CAP_DA = 5;
	public static final byte DO_SAT = 6;
	public static final byte HAI_QUA = 7;
	public static final byte VUOT_AI = 8;
	public static final byte BOSS = 9;
	
	public static boolean isItemResetEventBongDa(int idtemplate){
		int id[]={ItemTemplate.BONG_BAC,ItemTemplate.BONG_DONG,ItemTemplate.BONG_VANG,ItemTemplate.TUI_QUA_WC};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	public static short[]TuiQuaWC = {
		ItemTemplate.X2_BY_TIME,
		ItemTemplate.PHIPHONG_WC,
		0, // manh an
		1, // trang bi 
		2, // thuc an pet
		3, // xu
		ItemTemplate.DA_CUONG_HOA_3
	};
	public static int[] pcTuiQua ={
		100,
		5,
		200,
		100,
		200,
		100,
		100
	};
	public static void OpenTuiQuaWC(Char p){
//		Random r = new Random(System.currentTimeMillis());
		Vector<Actor> gift = new Vector<Actor>();
		int index = Util5L.getIndexRandom(pcTuiQua);
		short idTemplate = TuiQuaWC[index];
		Item item = null;
		if(idTemplate > 3){
			item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
			if(idTemplate == ItemTemplate.X2_BY_TIME){
				short time[] = {300,420,720};
				ItemOption op = item.getOption(NameOptionItem.X2_BY_TIME);
				op.setValue(time[r.nextInt(time.length)]);
				item.allOptionItem.put(op.getIDname(), op);
			}else if(idTemplate == ItemTemplate.DA_CUONG_HOA_3){
				item.setQuantity(r.nextInt(5)+1);
			}else{
				byte color = Item.COLOR_WHITE;
				int rate = r.nextInt(100);
				if(rate < 10)
					color = Item.COLOR_ORANGE;
				else if(rate < 30)
					color = Item.COLOR_VIOLET;
				else if(rate < 60)
					color = Item.COLOR_YELLOW;
				else color = Item.COLOR_BLUE;
				item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIPHONG_WC));
				item.createOptionPhiPhongWC(color,p);
				int timePhiPhong[] = {1440,4320,7200};
//				int pc[] = {150,500,600,100,50,20};
				ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
				op.setValue(timePhiPhong[Map.r.nextInt(timePhiPhong.length)]);
				item.allOptionItem.put(NameOptionItem.HET_HAN, op);
				item.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở túi quà nhận được "+item.getName()));
			}
		}else{
			if(idTemplate == 0){
				item = Map.dropManhAnRanDom(r.nextInt(6), r.nextInt(100)<70?Item.COLOR_YELLOW:(r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET));
				item.setQuantity(r.nextInt(5)+1);
				item.lock = 1;
			}else if(idTemplate == 1){
				int lv = Map.getLevelItem(p.lvDetail.lv);
				if (lv > 80)
					lv = 80;
				Vector<ItemTemplate> a = new Vector<ItemTemplate>();
				for (ItemTemplate e : Map.All_ITEM_TEMPLATE.values()) {
					if (e.isItem() && !e.isItemQuest() && !e.isBookSkill()
							&& !e.isBuaVeLang() && !e.isLenhBaiGiaTocCapDo()&& e.canDrop()) {
						if (e.level == lv)
							a.add(e);
					}
				}
				ItemTemplate itemTemplate = a.get(r.nextInt(a.size()));
				item = new Item(itemTemplate);
				item.colorName = r.nextInt(100)<90?Item.COLOR_VIOLET:Item.COLOR_ORANGE;
				if (r.nextInt(100) < 20) {
					item.level += 5;
				}	
				item.getOption();
			}else if(idTemplate == 2){
				 ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(r.nextInt(100)<70?ItemTemplate.THUC_AN_THIT:
					 (r.nextInt(100)<20?ItemTemplate.THUC_AN_THAO_DUOC:ItemTemplate.THUC_AN_CON_TRUNG));			
				 item = new Item(itemtemplate);	
				 item.lock = 1;
				 item.setQuantity(r.nextInt(5)+1);
			}else{
				item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.XU));
				item.setQuantity((r.nextInt(10)+1)*10000);
				p.addXu(item.getQuantity());
				p.sendMessage(MessageCreator.DeleteItem(null, p));
			}
		}
		gift.add(item);
		p.addItemInventory(item);
		p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		Database.instance.saveOrtherLog("", p.charname, "mo tui qua wc nhan dc "+item.getName() + " "+(item.isItem()?item.getInfoSave():item.getQuantity()), "opentuiquawc");
	}
	public static int[]pcDropBong={700,2000,900,6000,4000,1000,3000,80,1200};
	public static void dropToken(Char p,byte place){
		if(!isEventWorldCup())
			return;
		if(p==null)
			return;
		Item it = null;
		switch(place){
		case TRAIN_QUAI: // danh quai roi ra
			if(r.nextInt(10000) < pcDropBong[0]){
				short idTemplate = dropRareBall(p,false);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				it.x = p.x + Map.r.nextInt(10);
				it.y = p.y + Map.r.nextInt(10);
				it.belong = p.userID;
				if (p.map.addItemDrop(it,p)) {
					p.sendMessage(Char.writeActorPos(p, it));
					p.sendToNearPlayer(Char.writeActorPos(p, it));
					p.addItemAutoGet(it);		
				}
			}
			break;
		case THU_YEU: // giet thu yeu
			if(r.nextInt(10000) < pcDropBong[1]){
				short idTemplate = dropRareBall(p,false);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				it.x = p.x + Map.r.nextInt(10);
				it.y = p.y + Map.r.nextInt(10);
				it.belong = p.userID;
				if (p.map.addItemDrop(it,p)) {
					p.sendMessage(Char.writeActorPos(p, it));
					p.sendToNearPlayer(Char.writeActorPos(p, it));
					p.addItemAutoGet(it);		
				}
			}
			break;
		case NGU_HANH_SON: //ngu hanh son
			if(r.nextInt(10000) < pcDropBong[2]){
				short idTemplate = dropRareBall(p,false);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				it.x = p.x + Map.r.nextInt(20);
				it.y = p.y + Map.r.nextInt(20);
				it.belong = p.userID;
				if (p.map.addItemDrop(it,p)) {
					p.sendMessage(Char.writeActorPos(p, it));
					p.sendToNearPlayer(Char.writeActorPos(p, it));
					p.addItemAutoGet(it);		
				}
			}
			break;
		case SINH_TU_COC:// sinh tu coc
			if(r.nextInt(10000) < pcDropBong[3]){
				short idTemplate = dropRareBall(p,false);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				p.addItemInventory(it);
			}
			break;
		case CUONG_HOA: // cuong hoa
			if(r.nextInt(10000) < pcDropBong[4]){
				short idTemplate = dropRareBall(p,true);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				p.addItemInventory(it);
			}
			break;
		case NANG_CAP_DA: // nang cap da
			if(r.nextInt(10000) < pcDropBong[5]){
				short idTemplate = dropRareBall(p,true);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				p.addItemInventory(it);
			}
			break;
		case DO_SAT: // do sat
			if(r.nextInt(10000) < pcDropBong[6]){
				short idTemplate = dropRareBall(p,true);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				it.x = p.x + Map.r.nextInt(20);
				it.y = p.y + Map.r.nextInt(20);
				it.belong = p.userID;
				if (p.map.addItemDrop(it,p)) {
					p.sendMessage(Char.writeActorPos(p, it));
					p.sendToNearPlayer(Char.writeActorPos(p, it));
					p.addItemAutoGet(it);		
				}
			}
		case HAI_QUA: 
			if(r.nextInt(100) < pcDropBong[7]){
				short idTemplate = dropRareBall(p,false);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				it.x = p.x + Map.r.nextInt(20);
				it.y = p.y + Map.r.nextInt(20);
				it.belong = p.userID;
				if (p.map.addItemDrop(it,p)) {
					p.sendMessage(Char.writeActorPos(p, it));
					p.sendToNearPlayer(Char.writeActorPos(p, it));
					p.addItemAutoGet(it);		
				}
			}
			break;
		case VUOT_AI:
			if(r.nextInt(10000) < pcDropBong[8]){
				short idTemplate = dropRareBall(p,false);
				if(idTemplate > -1)
					it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
				else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
				it.x = p.x + Map.r.nextInt(20);
				it.y = p.y + Map.r.nextInt(20);
				it.belong = p.userID;
				if (p.map.addItemDrop(it,p)) {
					p.sendMessage(Char.writeActorPos(p, it));
					p.sendToNearPlayer(Char.writeActorPos(p, it));
					p.addItemAutoGet(it);		
				}
			}
			break;
		case BOSS:
			short idTemplate = dropRareBall(p,false);
			if(idTemplate > -1)
				it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));	
			else it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BONG_DONG));
			it.x = p.x + Map.r.nextInt(20);
			it.y = p.y + Map.r.nextInt(20);
			it.belong = p.userID;
			if (p.map.addItemDrop(it,p)) {
				p.sendMessage(Char.writeActorPos(p, it));
				p.sendToNearPlayer(Char.writeActorPos(p, it));
				p.addItemAutoGet(it);		
			}
			break;
		}
	}
	private static short dropRareBall(Char p,boolean nodrop){
		if(nodrop)
			return -1;
		if(System.currentTimeMillis()-p.timeDropCake>=0){
			p.setTimeCake();
			return ItemTemplate.BONG_BAC;
		}
		
		return -1;
	}
}
