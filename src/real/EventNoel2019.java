package real;

import java.io.IOException;
import java.util.Calendar;
import java.util.Vector;

import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class EventNoel2019 {
	static Calendar eventNoel;
	static {
		
		eventNoel = Calendar.getInstance();
		eventNoel.set(Calendar.YEAR, 2026);
		eventNoel.set(Calendar.MONTH, Calendar.JANUARY);
		eventNoel.set(Calendar.DAY_OF_MONTH, 18);
		eventNoel.set(Calendar.HOUR_OF_DAY,23);
		eventNoel.set(Calendar.MINUTE, 59);
		eventNoel.set(Calendar.SECOND, 59);
	}
	public static boolean isItemResetEventNoel(int idtemplate){
		int id[]={
				ItemTemplate.HOA_GIANG_SINH,ItemTemplate.KI_TU_GS_E,ItemTemplate.KI_TU_GS_L,
				ItemTemplate.KI_TU_GS_N,ItemTemplate.KI_TU_GS_O,ItemTemplate.HOP_QUA_GIANG_SINH,
				ItemTemplate.HOPQUA_HOA_GS,ItemTemplate.QUE_KEM,
				ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS,
				ItemTemplate.DAY_RUY_BANG,
				
				ItemTemplate.TUI_QUA_MAY_MAN,
				ItemTemplate.TUI_QUA_HANH_PHUC,
				ItemTemplate.TUI_QUA_AN_LANH,
				
				ItemTemplate.HOP_QUA_GIANG_SINH_VUI_VE,
				ItemTemplate.TUI_QUA_GIANG_SINH_AM_AP,
				ItemTemplate.HOA_TUYET,
				ItemTemplate.TRUNG_GIANG_SINH_CAM,
				ItemTemplate.TRUNG_GIANG_SINH_XANH,
				
		};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	public static boolean isEventNoel(){
		return Calendar.getInstance().before(eventNoel);
	}
	public static boolean isFinishEventNoel(){
		return Char.getDayTime(0).compareTo("2026-01-21 23:59:59")>=0;
	} 
	public static boolean isChristmasNight(){
		return Char.getDayTime(0).compareTo("2022-12-24 23:59:59")<0;
	}
	public static boolean isNewYearDate(){
		return Char.getDayTime(0).compareTo("2023-01-01 23:59:59")<=0;
	}
	public EventNoel2019() {
		
	}
	public static short idThoiTrang [][] = {
		{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.LAM_CHIEN_GIAP,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.DUONG_TANG},
		{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.XICH_CHIEN_GIAP,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.DUONG_TANG}
	};
	public static long timeGetKhoaVangNang = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeGetKhoaVanNang(){
		/*if(System.currentTimeMillis() - timeGetKhoaVangNang >= 0){
			setTimeKHOAVANNANG();
			return true;
		}*/
		return false;
	}
	public static void setTimeKHOAVANNANG(){
		int tick[]={115,120,125,120,120,115,110,118,120,122,121,119,117};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetKhoaVangNang=System.currentTimeMillis()+time*60000;
	}
	public static void doUseItemGiangSinh(Actor item,Char p){
		int lock=0;
		if(item.isHoaGS()){
			lock=Map.r.nextInt(100)<15?1:0;
		}else if(item.isTuiQuaGiangSinhAmAp()){
			lock=Map.r.nextInt(100)<25?1:0;
		}else {
			lock=Map.r.nextInt(100)<70?1:0;
		}
		Vector<Actor> allGift = new Vector<Actor>();
		try {
			short idGift[] = {
//				ItemTemplate.XU,
				ItemTemplate.TUAN_LOC,
				ItemTemplate.DA_CUONG_HOA_1,
				ItemTemplate.DA_CUONG_HOA_2,
				ItemTemplate.DA_CUONG_HOA_3,
				ItemTemplate.BUA_MAY_MAN,
//				ItemTemplate.BUA_MAY_MAN_10,// tinh theo thoi gian
				ItemTemplate.BUA_BAO_HO,
				ItemTemplate.HP_TO,
				ItemTemplate.MP_TO,
				ItemTemplate.HOA_TUYET,
				ItemTemplate.THUC_AN_CAO_CAP,
				ItemTemplate.THUC_AN_CON_TRUNG,
				ItemTemplate.THUC_AN_SO_CAP,
				ItemTemplate.THUC_AN_THAO_DUOC,
				ItemTemplate.THUC_AN_THIT,
				ItemTemplate.THUC_AN_TRUNG_CAP,
//				ItemTemplate.KHOA_VAN_NANG,// tinh theo thoi gian 
				ItemTemplate.TIEU_TUYET_LONG,
				ItemTemplate.PHIPHONG_WC,
				-1,// bi pho
				-2,// manh an tim or cam
				-3,// ngl che tao phi phong
				-4,// ngl che tao ngoai trang
				-5,// trang bi tim cam
				-6,// do thoi trang
				-7,// long den
				-8,// sach skill
				
			};
			int pc[]= {
//					1000,//ItemTemplate.XU,
					500,//ItemTemplate.TUAN_LOC,
					1000,//ItemTemplate.DA_CUONG_HOA_1,
					800,//ItemTemplate.DA_CUONG_HOA_2,
					500,//ItemTemplate.DA_CUONG_HOA_3,
					1000,//ItemTemplate.BUA_MAY_MAN,
//						ItemTemplate.BUA_MAY_MAN_10,// tinh theo thoi gian
					500,//ItemTemplate.BUA_BAO_HO,
					1000,//ItemTemplate.HP_TO,
					1000,//ItemTemplate.MP_TO,
					1000,//ItemTemplate.HOA_TUYET,
					800,//ItemTemplate.THUC_AN_CAO_CAP,
					800,//ItemTemplate.THUC_AN_CON_TRUNG,
					1000,//ItemTemplate.THUC_AN_SO_CAP,
					800,//ItemTemplate.THUC_AN_THAO_DUOC,
					800,//ItemTemplate.THUC_AN_THIT,
					800,//ItemTemplate.THUC_AN_TRUNG_CAP,
//						ItemTemplate.KHOA_VAN_NANG,// tinh theo thoi gian 
					1000,//ItemTemplate.TIEU_TUYET_LONG,
					500,//ItemTemplate.PHIPHONG_WC,
					1000,//-1,// bi pho
					1000,//-2,// manh an tim or cam
					1000,//-3,// ngl che tao phi phong
					1000,//-4,// ngl che tao ngoai trang
					1000,//-5,// trang bi tim cam
					1000,//-6,// do thoi trang
					1000,//-7,// long den
					1000,//-8,// sach skill
				};
			int sl[]={
//					10000,50000,
					1,1,
					5,10,
					5,10,
					5,10,
					1,3,
					1,1,
					100,100,
					100,100,
					1,3,
					3,5,
					3,5,
					3,5,
					3,5,
					3,5,
					3,5,
					1,1,
					1,1,
					
					1,1,
					3,3,
					3,3,
					3,3,
					1,1,
					1,1,
					1,1,
					1,1,
					
				};
			
			int slqua=Map.r.nextInt(2)+1;
			Item it=new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
			it.quantity = 50000;
			allGift.add(it);
			try {
				Map.addXPForCharNoItem(p, 50000, false);
			} catch (IOException e) {
			}
			
			for(int i=0;i<slqua;i++){
				int index=Util5L.getIndexRandom(pc);
				short idTemplate = idGift[index];
				int soluong=sl[index*2];
				if(soluong<sl[index*2+1]){
					soluong=Util5L.random(sl[index*2], sl[index*2+1]);
				}
				Item gift = null;
				
				if(idTemplate==-1){
					gift=Map.dropBiPhoRandom();
					gift.quantity=soluong;
				}else if(idTemplate==-2){
					gift=Map.dropManhAnRanDom(0, Map.r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
					gift.quantity=soluong;
				}else if(idTemplate==-3){
					gift=Map.dropNglGhepPP();
					gift.quantity=soluong;
				}else if(idTemplate==-4){
					gift=Map.dropNguyenLieuSetRandom();
					gift.quantity=soluong;
				}else if(idTemplate==-5){
					gift = Map.dropItem(p.lvDetail.lv, 0, p.classID);
					if(gift!=null){
						gift.colorName = Map.r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET;
						gift.createOptionItem();
					}
//					gift=Map.dropItemByColor(p.getLevel(), -1, Map.r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
				}else if(idTemplate==-6){
					int time=(Map.r.nextInt(4)+2)*24*60;
					gift=Map.dropItemThoiTrang(p, true, time, idThoiTrang);
				}else if(idTemplate==-7){
					int time=(Map.r.nextInt(4)+2)*24*60;
					short idLongden[]={ItemTemplate.LONG_DEN_DI_THU,ItemTemplate.LONG_DEN_HO_THE,ItemTemplate.LONG_DEN_SINH_MENH,ItemTemplate.LONG_DEN_TINH_YEU,ItemTemplate.LONG_DEN_ONG_SAO};
					gift=Map.dropLongDen(idLongden[Map.r.nextInt(idLongden.length)], time);
					ItemOption op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
					gift.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
				}else if(idTemplate==-8){
					gift=Map.dropBookSkill(Map.r.nextInt(3)+3, lock);
				}else {
					int time=(Map.r.nextInt(4)+2)*24*60;
					gift = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
					gift.quantity=soluong;
					if(gift.isPhiPhongWC()){
						gift.createOptionPhiPhongWC(Item.COLOR_ORANGE,p);
						ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
						op.setValue(time);
						gift.allOptionItem.put(op.getIDname(), op);
						gift.setTimeHetHan(System.currentTimeMillis() + ((long)op.getValue()) * 60000);
						op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
						gift.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
					}else if(gift.isTieuTuyetLong()){
						gift.createOptionPet();
						ItemOption op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
						gift.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
					}else if(idTemplate==ItemTemplate.TUAN_LOC){
						ItemOption op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
						gift.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
					}
				}
				if(gift!=null){
					if(gift.isXu()){
						p.addXu(soluong);
					}else{
						gift.lock=(byte)lock;
						p.addItemInventory(gift);
					}
					allGift.add(gift);
					Char.updateInventory(p);
					Database.instance.saveOrtherLog("", p.charname, "mo "+item.getName()+" nhan dc: "+gift.getName()+"_"+gift.getInfoSave(), "moquags");
				}
			}
			if(allGift.size()>0)
				p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",allGift));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void nhanQuaTopHW(byte hang,byte loainhan,byte henhan,Char p){
		String infoLog ="Nhan qua top halloween: ";
		try {
			if(p.hangHalloween < 0)
				return;
			if(p.getSlotInventory()<3){
				p.sendMessage(MessageCreator
						.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "3")));
				return;
			}
			short[] idItem = {ItemTemplate.NHAN_HOA_HALLOWEEN,ItemTemplate.NHAN_MOC_HALLOWEEN};
		
			Vector<Actor>gift = new Vector<Actor>();
			Item it = null;
			if(hang == 0){// top 1
				for(int i = 0;i<idItem.length;i++){
					it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[i]));
					Item.createOptionRingHalloween(it,p,0,true,henhan);
					it.plus = 10;
					it.addOption5sao();
					p.addItemInventory(it);
					gift.add(it);
					infoLog+= it.getInfoSave()+" > ";
				}
				it = new Item(Map.All_ITEM_TEMPLATE.get((short)727));
				p.addItemInventory(it);
				infoLog += it.getInfoSave();
				gift.add(it);
			}else if(hang == 1){// top 2
				for(int i = 0;i<idItem.length;i++){
					it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[i]));
					Item.createOptionRingHalloween(it,p,0,false,henhan);
					p.addItemInventory(it);
					gift.add(it);
					infoLog+= it.getInfoSave()+" > ";
				}
				it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3));
				it.quantity = 20;
				p.addItemInventory(it);
				infoLog += it.getInfoSave();
				gift.add(it);
			}else if(hang == 2){// top 3
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[loainhan]));
				Item.createOptionRingHalloween(it,p,0,false,henhan);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}else if(hang >= 3 && hang < 10){// top 4-10
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[loainhan]));
				Item.createOptionRingHalloween(it,p,43200,false,henhan);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		} catch (Exception e) {
			// TODO: handle exception
		}
		p.hangHalloween = -1;
		Database.instance.saveOrtherLog("", p.charname, infoLog, "tophw");
		Database.instance.updateStateReceiveGiftDuaTop(p.charname);
	}

}
