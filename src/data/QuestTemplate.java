package data;

public class QuestTemplate {
	public static final byte TYPE_KILL_MONS=0;
	public static final byte TYPE_TRANSFORM=1;
	public static final byte TYPE_GET_ITEM=2;
	public static final byte TYPE_TALK=3;
	public static final byte TYPE_KILL_MONSTER_LEVEL=4;// giet quai theo level
	public static final byte TYPE_RICH_LEVEL=5;// luyen den level yeu cau
	public static final byte TYPE_FIND_OTHER=6;// dan doi tuong ve
	public static final byte TYPE_THACH_DAU=7;// luyen den level yeu cau
	
	public static final byte TYPE_TANG_XU=8;// tang xu
	public static final byte TYPE_KILL_MONSTER_LOW_LEVEL=9;// giet quai thap hon n level
	public static final byte TYPE_KILL_MONSTER_TINH_ANH=10;// giet quai tinh anh
	public static final byte TYPE_KILL_MONSTER_THU_LINH=11;// giet quai thu linh
	public static final byte TYPE_KILL_MONSTER_UP_LEVEL=12;// giet quai honlevel
	
	public static final byte TYPE_KILL_PLAYER=13;// giet nguoi
	public static final byte TYPE_THACH_DAU_TREN_LEVEL_KHAC_PHAI=14;// thach dau voi 4 ng cao level hon cua cac mon phai khac
	public static final byte TYPE_DI_BO=15;// 
	public static final byte TYPE_GIET_N_QUAI_KHAC_NHAU=16;// giet n loai quai khac nhau
	public static final byte TYPE_TANG_QUA=17;// tang item cho ng khac
	public static final byte TYPE_KILL_BOSS=18;// giet boss
	public static final byte TYPE_QUYEN_GOP_XU=19;// quyen gop
	public static final byte TYPE_QUYEN_GOP_LUONG=20;// quyen gop 
	public static final byte TYPE_GIET_QUAI_CUNG_LEVEL_LAY_ITEM=21;//  
	
	public static final byte TYPE_THAM_GIA_VUOT_AI = 22;
	public static final byte TYPE_DUNG_XU = 23;	
	public static final byte TYPE_TRAIN_NHS = 24;
	public static final byte TYPE_THAM_GIA_HAI_QUA = 25;
	public static final byte TYPE_DAU_LOI_DAI = 26;
	public static final byte TYPE_DANH_CT = 27;
	public static final byte TYPE_HOAN_THANH_NV_LIEN_TUC = 28;
	public static final byte TYPE_THAM_GIA_HD_BANG = 29;
	public static final byte TYPE_GIET_NGUOI_STC = 30;
	public static final byte TYPE_CUONG_HOA_5_SAO = 31;
	public static final byte TYPE_CUONG_HOA_BY_LUONG = 32;
	public static final byte TYPE_MO_RUONG = 33;
	public static final byte TYPE_BAN_HANG = 34;
	public static final byte TYPE_DIEM_HOAT_DONG = 35;
	public static final byte TYPE_THU_VAN_MAY = 36;
	public static final byte TYPE_KILL_DAU_TRUONG_TD = 37;
	
	public static final byte MAIN_QUEST=0;
	public static final byte SUB_QUEST=1;
	public static final byte CLAN_QUEST=2;
	public static final byte CLASS_QUEST=3;
	public static final byte DAILY_QUEST=4;
	public static final byte ITEM_QUEST=10;
	public static final byte AN_MAY_QUEST=5;
	
	public static final short NHIEM_VU_GIOI_THIEU = 18;
	
	//--dung cho phần trả danh sách các nhiệm vụ về cho client
	public int idMap=0;
	public String name, desc;
	
	/**
	 * 0: đã làm rồi, 1: có thể nhận, 2 là đã nhận, 3 chưa thể nhận
	 */
	public byte status;
	//--dung cho phần trả danh sách các nhiệm vụ về cho client
	public int mainsub;
	public short idQuest;
}
