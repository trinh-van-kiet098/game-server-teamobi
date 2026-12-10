package real;

import java.util.Hashtable;

import server.TeamServer;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class EventNguuLangChucNu {
	public static String NAME_CHUC_NU="Chức Nữ";
//	public static String NAME_CHUC_NU="Mỵ Nương";
	public static boolean isEventNguuLangChucNu(){
		return Char.getDayTime(0).compareTo("2025-09-20 23:59:59")<0;
	}
	public static boolean isEventGioTo(){
//		if(TeamServer.isServerLocal())
//			return true;
		return Char.getDayTime(0).compareTo("2026-05-15 23:59:59")<0;
	}
	public static short ID_CHUC_NU = 500;
	public static synchronized short genID_CHUC_NU(){
		if(ID_CHUC_NU>1100)
			ID_CHUC_NU = 500;
		return ID_CHUC_NU++;
	}
	public static boolean isItemResetEventNguuLang(int idtemplate){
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
				ItemTemplate.HOA_TUYET,ItemTemplate.THU_CHUC_NU
				
		};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	public static boolean isItemResetEventGioto(int idtemplate){
		EventTrungThu.isItemResetEventTrungThu(idtemplate);
		EventTet.isItemResetEventTet(idtemplate);
		EventHalloween.isItemResetEventHalloween(idtemplate);
		int id[]={
				ItemTemplate.NGA_VOI,ItemTemplate.CUA_GA,
				ItemTemplate.MAO_NGUA,ItemTemplate.BANH_CHUNG
		};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	public static Hashtable<Short,Monster> ALL_CHUC_NU = new Hashtable<Short,Monster>();
	// get chia khoa van nang event dat chuc nu
	public static long timeGetKhoaVangNang =0;// System.currentTimeMillis()+Map.r.nextInt(2000)*60000;
	public static synchronized boolean isTimeGetKhoaVanNang(){
		/*if(timeGetKhoaVangNang==0)
			setTimeKHOAVANNANG();
		if(System.currentTimeMillis() - timeGetKhoaVangNang >= 0){
			setTimeKHOAVANNANG();
			return true;
		}*/
		if(Map.r.nextInt(1000)<1)
			return true;
		return false;
	}
	public static void setTimeKHOAVANNANG(){
		int tick[]={8*60,9*60,10*60,12*60};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetKhoaVangNang=System.currentTimeMillis()+time*60000;
	}
	static int luotKVN=0,luotKVNMAX=50;
	
	public static synchronized boolean isLuotGetKhoaVanNang(){
		/*luotKVN++;
		if(luotKVN==luotKVNMAX){
			luotKVNMAX*=2;
			luotKVN=0;
			return true;
		}*/
		if(Map.r.nextInt(1000)<1)
			return true;
		return false;
	}
	public static Item getKhoaVanNang(){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
		return it;
	}
	// lenh bai them luot ngu hanh
	public static long timeGetLBNH = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeGetLBNH(){
		/*if(System.currentTimeMillis() - timeGetLBNH >= 0){
			setTimeLBNH();
			return true;
		}*/
		if(Map.r.nextInt(1000)<3)
			return true;
		return false;
	}
	public static void setTimeLBNH(){
		int tick[]={24,25,23,23,25,26,24,24,26,27,22,28,25};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetLBNH=System.currentTimeMillis()+time*60000;
	}
	public static Item getLBNH(){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.LENH_BAI_NGU_HANH));
		return it;
	}
	// ve x2
	public static long timeGetX2 = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeGetX2(){
		/*if(System.currentTimeMillis() - timeGetX2 >= 0){
			setTimeX2();
			return true;
		}*/
		if(Map.r.nextInt(1000)<5)
			return true;
		return false;
	}
	public static void setTimeX2(){
		int tick[]={40,45,50,55,60,70,80,90,100};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetX2=System.currentTimeMillis()+time*60000;
	}
	static short time[] = {60,30,60,30,120,180,240,300};
	public static Item getX2Item(){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.X2_BY_TIME));
		ItemOption op = it.getOption(NameOptionItem.X2_BY_TIME);
		op.setValue(time[Map.r.nextInt(time.length)]);
		it.allOptionItem.put(op.getIDname(), op);
		return it;
	}
	
	//day thung
	public static long timeGetDayThung = System.currentTimeMillis()+Map.r.nextInt(60)*60000;
	public static synchronized boolean isTimeGetDayThung(){
		if(System.currentTimeMillis() - timeGetDayThung >= 0){
			setTimeGetDayThung();
			return true;
		}
		return false;
	}
	public static void setTimeGetDayThung(){
		int tick[]={230,240,240,235,250,220,240,230};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetDayThung=System.currentTimeMillis()+time*60000;
	}
	static short listQua[] = {
		-1,//manh an
		ItemTemplate.HP_TO,
		ItemTemplate.MP_TO,
		-2,
		ItemTemplate.VE_BAN_HANG,
		ItemTemplate.BUA_DIET_MA
	};
	public static short idThoiTrang [][] = {
		{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.LAM_CHIEN_GIAP,ItemTemplate.NOEL_NAM},
		{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.XICH_CHIEN_GIAP,ItemTemplate.NOEL_NU}
	};
	static short timeThoiTrang[] = {1440,4320,10080};
	public static Item getItemDoiQua(Char p){
		Item it = null;
		if(isTimeGetDayThung()){
			it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.DAY_THUNG));
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",p.charname).replace("#","Dây thừng").replace("$","hoạt động đổi quà")));
		}else{
			short idTemplate = listQua[Map.r.nextInt(listQua.length)];
			if(idTemplate == -1){
				it = Map.dropManhAnRanDom(Map.r.nextInt(100)<50?0:3,Map.r.nextInt(100)<30?Item.COLOR_ORANGE:(Map.r.nextInt(100)<40)?Item.COLOR_VIOLET:Item.COLOR_YELLOW);
			}else if(idTemplate == -2){
				it = new Item(Map.All_ITEM_TEMPLATE.get(idThoiTrang[p.gender][Map.r.nextInt(idThoiTrang.length)]));
				ItemOption op = it.getOption(NameOptionItem.HET_HAN);
				op.setValue(timeThoiTrang[Map.r.nextInt(timeThoiTrang.length)]);
				it.allOptionItem.put(op.getIDname(), op);
				it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
			}else{
				it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
				if(idTemplate == ItemTemplate.HP_TO || idTemplate == ItemTemplate.MP_TO)
					it.quantity = 100;
			}
		}
		return it;
	}
	// get khoa van nang tu thu than
	public static long timeThuThan = 0;
	public static synchronized boolean isTimeThuThan(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeThuThan >= 0){
			setTimeThuThan();
			return true;
		}
		return false;
	}
	public static void setTimeThuThan(){
		int tick[]={17,18,17,14,15,18,19,16,15};
		int time=tick[Map.r.nextInt(tick.length)];
		timeThuThan=System.currentTimeMillis()+time*60000;
	}
	// get khoa van nang vuot ai
	public static long timeVuotAi = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeVuotAi(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeVuotAi >= 0){
			setTimeVuotAi();
			return true;
		}
		return false;
	}
	public static void setTimeVuotAi(){
		int tick[]={240,235,250,240,245,245,230,235,250};
		int time=tick[Map.r.nextInt(tick.length)];
		timeVuotAi=System.currentTimeMillis()+time*60000;
	}
	// get khoa van nang NHS
	public static long timeNHS = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeNHS(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeNHS >= 0){
			setTimeNHS();
			return true;
		}
		return false;
	}
	public static void setTimeNHS(){
		int tick[]={240,235,250,240,245,245,230,235,250};
		int time=tick[Map.r.nextInt(tick.length)];
		timeNHS=System.currentTimeMillis()+time*60000;
	}
	// get khoa van nang STC
	public static long timeSTC = 0;
	public static synchronized boolean isTimeSTC(){
		if(System.currentTimeMillis() - timeSTC >= 0){
			setTimeSTC();
			return true;
		}
		return false;
	}
	public static void setTimeSTC(){
		int tick[]={3,4,3,5,3,2,3,5,4};
		int time=tick[Map.r.nextInt(tick.length)];
		timeSTC=System.currentTimeMillis()+time*60000;
	}
	// get khoa van nang hai qua
	public static long timeHaiQua = 0;
	public static synchronized boolean isTimeHaiQua(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeHaiQua >= 0){
			setTimeHaiQua();
			return true;
		}
		return false;
	}
	public static void setTimeHaiQua(){
		int tick[]={17,18,17,15,15,18,19,21,15};
		int time=tick[Map.r.nextInt(tick.length)];
		timeHaiQua=System.currentTimeMillis()+time*60000;
	}
	// get khoa van nang hai qua
	public static long timeBoss = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeBoss(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeBoss >= 0){
			setTimeBoss();
			return true;
		}
		return false;
	}
	public static void setTimeBoss(){
		int tick[]={240,235,250,240,245,245,230,235,250};
		int time=tick[Map.r.nextInt(tick.length)];
		timeBoss=System.currentTimeMillis()+time*60000;
	}
	// get khoa van cuong hoa
	public static long timeCuongHoa = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeCuongHoa(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeCuongHoa >= 0){
			setTimeCuongHoa();
			return true;
		}
		return false;
	}
	public static void setTimeCuongHoa(){
		int tick[]={240,235,250,240,245,245,230,235,250};
		int time=tick[Map.r.nextInt(tick.length)];
		timeCuongHoa=System.currentTimeMillis()+time*60000;
	}
	// get khoa van danh qua
	public static long timeDanhQuai = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeDanhQuai(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeDanhQuai >= 0){
			setTimeDanhQuai();
			return true;
		}
		return false;
	}
	public static void setTimeDanhQuai(){
		int tick[]={240,235,250,240,245,245,230,235,250};
		int time=tick[Map.r.nextInt(tick.length)];
		timeDanhQuai=System.currentTimeMillis()+time*60000;
	}
	// get khoa van nang mo ruong
	public static long timeruongthachdau = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeRuongthachdau(){
		if(getTotalChiaKhoa()<=0)
			return false;
		if(System.currentTimeMillis() - timeruongthachdau >= 0){
			setTimeRuongthachdau();
			return true;
		}
		return false;
	}
	public static void setTimeRuongthachdau(){
		int tick[]={240,235,250,240,245,245,230,235,250};
		int time=tick[Map.r.nextInt(tick.length)];
		timeruongthachdau=System.currentTimeMillis()+time*60000;
	}
	public static int TOTAL_CHIA_KHOA_VAN_NANG=6;
	public static synchronized int getTotalChiaKhoa(){
		if(TOTAL_CHIA_KHOA_VAN_NANG>0)
			TOTAL_CHIA_KHOA_VAN_NANG--;
		return TOTAL_CHIA_KHOA_VAN_NANG;
	}
}
