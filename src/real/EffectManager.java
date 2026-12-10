package real;

import java.util.Hashtable;

public class EffectManager {
	
	public static final byte [][]frame={ new byte[]{0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2},//0
		new byte[]{0,1,2,1,2,3},//1
		new byte[]{0,1,2},//2
		new byte[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},//3
		new byte[]{0,1,2,3,4,5,3,4,5},//4
		new byte[]{2,3,4},//5
		new byte[]{0,1,2,0,1,2,0,1,2},//6
		new byte[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,2,2,2,2,2},//7
		new byte[]{0,0,0,1,1,1,2,2,2,0,1,2},//8
		new byte[]{0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2},//9
		new byte[]{0,1,2,3,0,1,2,3},//10
		new byte[]{0,1,2,3},//11
		new byte[]{0,1,2,3,4},//12
		new byte[]{0,1,2,3,4,0,1,2,3,4,0,1,2,3,4},//13
		new byte[]{2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,1,1,1,1,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},//14
		new byte[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},//15
		new byte[]{0,1,2,3,4},//16
		new byte[]{0,1,0,1,0,1,0,1,0,1,0,1,0,1,0,1},//17
		new byte[]{0,1,2,3},//18
		new byte[]{2,2,2,2,2,2,1,1,1,1,0,0,0,0,0,0},//19
		new byte[]{0},//20
		new byte[]{0,0,1,2,3,3,4,4,4,4},//21
		new byte[]{0,1,2,3,4,5},//22
		new byte[]{0,1,2,0,1,2,0,1,2},//23
		new byte[]{0,1,2,3,0,1,2,3},//24
		new byte[]{0,1,2,3,0,1,2,3,0,1,2,3},//25
		new byte[]{0,1,2,3,4,5,0,1,2,3,4,5,0,1,2,3,4,5,0,1,2,3,4,5,0,1,2,3,4,5,0,1,2,3,4,5},//26
		new byte[]{0,0,0,0,0,0,0,0,0,0,0},//27
		new byte[]{0,1,2},//28
		new byte[]{5,6,7,8,9,10,11,12,13,14,15,16,17},//29
		new byte[]{0,1,2,3,4},//30
		new byte[]{0,1,2,3,4},//31
		new byte[]{0,1,2},//32
		new byte[]{0,1,2,3},//33
		new byte[]{0},//34
		new byte[]{0},//35
		new byte[]{0,1,2,0,1,2},//36
		new byte[]{0,1,1,0,1,0,1,0,1,0,1,0,1,0,1,2},//37
		new byte[]{0,1,2,1,2,1,2,0,1,2,1,2,0,1,2,1,2},//38
		new byte[]{0,1,2,3,4},//39
		new byte[]{0,1,2,3,0,1,2,3,0,1,2,3,0,1,2,3,0,1,2,3},//40
		new byte[]{1,1,1,1,1,1},//41
		new byte[]{0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2},//42
		new byte[]{0,0,1,2,3,3,4,4,4,4},//43
		new byte[]{0},//44
		new byte[]{0,0,1,1,2,3,2,3,2,3},//45
		new byte[]{0},//46
		new byte[]{0,1},//47
		new byte[]{0,1,2},//48
		new byte[]{0,1,2,3,4,5,6,7,8,9},//49
		new byte[]{0,0,1,1,2,2,3},//50
		new byte[]{0,1,2,3,4},//51
		new byte[]{0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2},//52
		new byte[]{0,0,0,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3,3,3},//53
		new byte[]{0,1,2,0,1,2},//54
		new byte[]{2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},//55
		new byte[]{1,2,1,2,1,2,1,2,1,2,1,2,1,2,1,2,1,2},//56
		new byte[]{0,1,0,1,0,1,0,1,0,1},//57
		new byte[]{0,1,0,1,0,1,0,1,0,1},//58
		new byte[]{0,1,2,0,1,2,0,1,2,0,1,2,0,1,2},//59
		new byte[]{0,1,2,3,0,1,2,3},//60
		new byte[]{0,1,2,0,1,2},//61
		new byte[]{},//62
		new byte[]{0,1,2,3,1,2,3,4,5,6,7,8},//63
		new byte[]{0,1,2,0,1,2},//64
		new byte[]{0,1},//65
		new byte[]{0,1,2,3,0,1,2,3,0,1,2,3},//66
		new byte[]{0,1,2,3,0,1,2,3},//67
		new byte[]{0,0,1,1,2,2,3,3},//68
		new byte[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2},//69
		new byte[]{0,1,2},//70
		new byte[]{0,1,2},//71
		new byte[]{0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,3,3,3},//72
		new byte[]{0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2,0,1,2},//73
		new byte[]{0,0,1,1,2,2},//74
		new byte[]{0,1,2,0,1,2},//75
		new byte[]{0,0,0},//76
		new byte[]{0,0,0},//77
		new byte[]{0,0,0},//78
		new byte[]{0,1,2,3,4,5},//79
		new byte[]{0,1,2},//80
		new byte[]{0,1,2,3},//81
		new byte[]{0,1,2,3},//82
		new byte[]{0,1,2,3},//83
		new byte[]{0,1,2,3},//84
		new byte[]{0,1,2},//85
		new byte[]{0,1,2,3},//86
		new byte[]{0,1,2},//87
		new byte[]{0,1,2},//88
		new byte[]{0,1,2,3},//89
		new byte[]{0,1,2,3},//90
		new byte[]{0,1,2,3},//91
		new byte[]{0,1,2,3},//92
		new byte[]{0,1,2,3},//93
		new byte[]{0,1,2},//94
		new byte[]{0,1,2,3},//95
		new byte[]{0,1,2,3},//96
		new byte[]{0,1,2},//97
		new byte[]{0,1,2},//98
		new byte[]{0,1,2},//99
		new byte[]{0,1,2,3},//100
		new byte[]{0,1,2},//101
		new byte[]{0,1,2,3},//102
		new byte[]{0,1,2,3},//103
		new byte[]{0,1,2,3,4},//104
		new byte[]{0,1,2},//105
		new byte[]{0,1,2},//106
		new byte[]{0,1,2},//107
		new byte[]{0,1,2,3},//108
		new byte[]{0,1,2},//109
		new byte[]{0,1,2,3}, //110
		new byte[]{0,1,2},//111
		new byte[]{0,1,2,3},//112
		new byte[]{0,1,2,3},//113
		new byte[]{0,1,2,3},//114
		new byte[]{0,1,2,3,4},//115
		new byte[]{0,0,0,0,0,0,0,0,0,1,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4,2,3,4},//116
		new byte[]{0,1,2},//117
		new byte[]{0,1,2},//118
	};

	public static int []frame2={
		3,4,3,1,6,5,3,3,3,3,4,//10
		4,5,5,3,1,5,2,4,3,1,5,//21
		6,4,4,4,6,1,3,18,5,5,3,//32
		4,1,1,3,3,4,4,4,1,3,5,//43
		1,4,1,2,3,10,4,5,3,4,3,//54
		3,3,2,2,3,4,3,4,9,3,2,4,//66
		4,4,3,3,3,4,3,3,3,1,1,1,//78
		6,3,4,4,4,4,3,4,3,3,4,4,4,//91
		4,4,3,4,4,3,3,3,4,3,4,4,5,3,//105
		3,3,4,3,4,3,4,4,4,5,5,3,3
	};
	public static final short EFF_STARSKILL_5X_HLB = 10;
	public static final short EFF_END_HO_THE_THUY_LIEN = 243;
	public static final short EFF_STARTSKILL_5X_VCD = 65;
	public static final short EFF_STARSKILL_5X_MCC = 244;
	public static final short EFF_DONG_BANG=95;
	public static final short EFF_CHOANG=94;
	public static final short EFF_BONG=98;
	public static final short EFF_BONG_QUAI=39;
	public static final short EFF_HOANG_LOAN=93;
	public static final short EFF_TRUNG_DOC=97;
	public static final short EFF_PHAN_DON=153;
	public static final short EFF_HOI_MP_HP=149;
	public static final short EFF_TANG_ST_HE=150;
	public static final short EFF_UP_MP_HP_PC=151;// hoi ngay lap tuc a% mp hp tinh theo maxmp, maxhp
	public static final short EFF_GIAM_SAT_THUONG=152;
	public static final short EFF_SKILL_HANH_VAN = 154;
	public static final short EFF_SUY_YEU=211;
	public static final short EFF_TRONG_THUONG=212;
	public static final short EFF_TANG_TOC=154;
	public static final short EFF_SKILLBOSS1 = 221;
	public static final short EFF_SKILLBOSS2 = 222; 
	public static final short EFF_SKILLSUMMON = 228;
	public static final short EFF_POS_SUMMON = 227;
	public static final short EFF_TINH_ANH = 224;
	public static final short EFF_THU_LINH = 223;
	public static final short EFF_NHOM = 225;
	public static final short EFF_SKILLBOSSHUTMAU = 231;
	public static final short EFF_SKILLBOSSLOCXOAY = 229;
	public static final short EFF_TROI = 214;
	public static final short EFF_HUTMAU = 230;
	public static final short EFF_LOCXOAY = 52;
	public static final short EFF_TONARDO = 234;
	public static final short EFF_KHANG_HIEU_UNG = 239;
	public static final short EFF_DI_CHUYEN_MAT_MAU = 241;
	public static final short EFF_HO_THE_THUY_LIEN = 240;
	public static final short EFF_BANG_ROI = 242;
	public static final short ID_TEXT_CHIMANG=0;
	public static final short ID_TEXT_NE=1;
	public static final short ID_TEXT_PHAN_DON=2;
	public static final short ID_TEXT_XUYEN_GIAP=3;
	
	public static final short ID_EFF_BAN_HANG=271;
	
	// effect trung thu
	public static final short EFF_ONGSAO = 257;
	public static final short EFF_HOASEN = 258;
	public static final short EFF_BI = 259;
	public static final short EFF_DENKEOQUAN = 260;
	public static final short EFF_TRAITIM = 261;
	public static final short EFF_LUAXANH = 262;
	public static final short EFF_BANHTT = 263;
	public static final short EFF_CONDOI = 264;
	public static final short EFF_CONCA = 265;
	public static final short EFF_2TRAITIM = 266;
	public static final short EFF_CONBUOM = 267;
	public static final short EFF_MATTRANG = 268;
	public static final short EFF_CAUVONG = 269;

	public static final short EFF_CAY_LONG_DEN = 281;
	public static final short EFF_THA_LONG_DEN = 270;
	public static final short EFF_THA_LONG_DEN_2 = 271;
	
	public static final short EFF_DANH_HIEU_HUYEN_THOAI = 277;
	
	public static final short EFF_CUONG_HOA_1 = 283;
	public static final short EFF_CUONG_HOA_2 = 278;
	public static final short EFF_CUONG_HOA_3 = 279;
	public static final short EFF_CUONG_HOA_4 = 280;
	
	public static final short EFF_BOSS_TROI = 284;
	
	public static final short EFF_BI_MA = 285;
	public static final short EFF_BOSS6X = 286;
	public static final short EFF_START_SKILL_BI = 287;
	public static final short EFF_PET_MA = 288;
	public static final short EFF_PET_DOI = 289;
	public static final short EFF_PET_QUY = 290;
	public static final short EFF_RED_DEVIL = 291;
	
	public static final short EFF_BINHSI = 292;
	public static final short EFF_DAITUONG = 293;
	public static final short EFF_HIEUUY = 294;
	public static final short EFF_PHOTUONG = 295;
	public static final short EFF_THONGLINH = 296;
	public static final short EFF_NGUYEN_SOAI = 304;
	
	public static final short EFF_BINHSI_2 = 297;
	public static final short EFF_DAITUONG_2 = 298;
	public static final short EFF_HIEUUY_2 = 299;
	public static final short EFF_PHOTUONG_2 = 300;
	public static final short EFF_THONGLINH_2 = 301;
	public static final short EFF_NGUYEN_SOAI_2 = 316;
	public static final short EFF_BUFFBYNHACHINH = 121;
	
	public static final short EFF_GIAMDAMENHA = 99;
	public static final short EFF_BUFFDAMENHA = 64;
	
	public static final short EFF_BOM = 256;
	public static final short EFF_THIEN_NGOAI_LUU_TINH=250;
	public static final short EFF_BOC_PHA = 233;
	
	public static final short EFF__PHI_HANH_1 = 332;
	// eff an 
	public static final short EFF_THANH_LONG_1 =317;
	public static final short EFF_CHU_TUOC_1 = 318;
	public static final short EFF_BACH_HO_1 = 319;
	public static final short EFF_HUYEN_VU_1 = 320;
	
	public static final short EFF_THANH_LONG_2 =321;
	public static final short EFF_CHU_TUOC_2 = 322;
	public static final short EFF_BACH_HO_2 = 323;
	public static final short EFF_HUYEN_VU_2 = 324;
	
	public static final short EFF_THANH_LONG_3 =325;
	public static final short EFF_CHU_TUOC_3 = 326;
	public static final short EFF_BACH_HO_3 = 327;
	public static final short EFF_HUYEN_VU_3 = 328;
	
	public static final short EFF_NGUOI_TUYET = 333;
	public static final short EFF_TRANSFORM_NGUOITUYET = 334;	
	
	/////////// eff phi phong
	public static final short EFF_PHI_PHONG_1 = 335;
	
	public static final short EFF_KHANG_DON_DANH = 345;
	public static final short EFF_TANG_HINH = 346;

	public static final short EFF_TOC_DO_DI_CHUYEN = 49;
	
	public static final short EFF_HAI_QUA = 352;
	public static final short EFF_PET_GIAM_ST = 353;
	public static final short EFF_PET_TANG_ST = 354;
	public static final short EFF_PET_BO_QUA_NE_TRANH = 355;
	public static final short EFF_PET_TANG_NE_TRANH = 356;
	public static final short EFF_PET_BAT_TU = 357;
	public static final short EFF_THANH_LONG_DAO1 = 359;
	public static final short EFF_THANH_LONG_DAO2 = 360;
	public static final short EFF_THANH_LONG_DAO3 = 361;
	
	public static final short EFF_CO_VAN_TIEU_BANG_HOI = 364;
	public static final short EFF_CO_VAN_TIEU_CA_NHAN = 365;
	public static final short EFF_CO_CUOP_TIEU = 366;
	
	
	public static final short EFF_PET_PHA_GIAP = 107;
	public static final short EFF_PET_SUY_NHUOC = 68;
	
	public static final short EFF_MONSTER_DESTROY = 41;
	
	public static final short EFF_PB_DAO = 358;
	
	//effect skill pet
	public static final short EFF_CUC_BANG_CHU = 21;
	public static final short EFF_MINH_HOA_CHU = 25;
	public static final short EFF_DOC_THICH_CHU = 33;
	public static final short EFF_XUYEN_Y_CHU = 72;
	public static final short EFF_CUONG_PHONG_CHU = 119;
	
	// effect buff pet
	public static final short EFF_TU_DOC = 24;
	public static final short EFF_NGUNG_BANG = 34;
	public static final short EFF_KIM_CANG = 38;
	public static final short EFF_PHAN_DIEM = 113;
	public static final short EFF_PHONG_LOI = 115;
	public static final short EFF_PHI_HUYET = 80;
	
	//effect passive pet
	public static final short EFF_THAN_HUU = 40;
	public static final short EFF_HOANG_MANG = 92;
	public static final short EFF_NGU = 385/*100*/;
	public static final short EFF_VAT_NGA = 102;
	public static final short EFF_TIEN_KHI = 155;
	
	public static final short EFF_VONG_BANG_BOSS = 369;
	public static final short EFF_MUA_BANG_ROI = 370;
	public static final short EFF_BOSS_DAM_CHAN = 371;
	public static final short EFF_BOSS_GONG = 372;
	public static final short EFF_QUAI_NOEL = 43;
	public static final short EFF_LAVA = 373;
	public static final short EFF_FROZENSHIELD = 374;
	public static final short EFF_EXPLOSIVE_FROZENSHIELD = 375;
	public static final short EFF_TU_HON_KHI = 376;
	public static final short EFF_BOSS_HEO_DAM_MANH = 377;
	public static final short EFF_BOSS_HEO_DAM = 378;
	public static final short EFF_PLANT_GROW_UP = 379;
	public static final short EFF_PLANT_NO_HOA = 380;
	
	public static final short EFF_FLYING_MUSIC = 381;
	public static final short EFF_SKILL_BOSS_BA_GIA = 382;
	public static final short EFF_TRANSFORM_CHICKEN = 69;
	public static final short EFF_CHICKEN = 162;
	public static final short EFF_PHI_DAO = 383;
	
	public static final short EFF_HOA_NGUYEN=416;
	public static final short EFF_HAN_BANG=393;
	public static final short EFF_KHIEN_NANG_LUONG_BANG=43;
	public static final short EFF_KHIEN_NANG_LUONG_HOA=5;
	
	public static final short EFF_THUNG_GO_NO=402;
	public static final short EFF_BAO_HO_PET_CHUOT_TUYET=26;

	public static final short EFF_DUY_NGA_DOC_TON_DO=403;
	public static final short EFF_DUY_NGA_DOC_TON_XANH=404;
	public static final short EFF_FAN_CUNG=405;
	public static final short EFF_MA_VUONG=406;
	public static final short EFF_QUY_GIOI_VUONG=407;
	public static final short EFF_SAT_THAN=408;
	public static final short EFF_THAN_CHUYEN_SINH=409;
	public static final short EFF_HOA_THAN_VO_SONG=410;
	public static final short EFF_HUYEN_THOAI=277;
	
	public static final short EFF_SKILL8x_MACHU=411;
	public static final short EFF_SKILL8x_TLV=412;
	public static final short EFF_SKILL8x_TLT=413;
	public static final short EFF_SKILL8x_HLB=414;
	public static final short EFF_SKILL8x_VCD=415;
	
	
	
	
	
	public Hashtable<Short,Short>listCharAttack=new Hashtable<Short,Short>();
	public short idAttacker;
	public EffectManager() {
//		for(int i=0;i<stune.length;i++){
//			stune[i]=0;
//		}
	}
	public static int getStuneEff(int id){
		if(id==EFF_DONG_BANG||/*id==EFF_SUY_YEU||*/id==EFF_CHOANG || id == EFF_TROI || id == EFF_LOCXOAY || /*id == EFF_HO_THE_THUY_LIEN ||*/ id == EFF_BOSS_TROI 
			|| id == EFF_HOANG_LOAN||id==EFF_HAI_QUA||id==EFF_THAN_HUU||id==EFF_NGU
			||id==EFF_BOSS_GONG||id==EFF_FLYING_MUSIC||id==EFF_SKILL8x_TLT
		)
			return 1;
		return 0;
	}
	/**
	 * 
	 * @param id
	 * @return: -1 lap cho den khi het thoi gian, 0 la ko lap lai
	 */
	public static int getLoopEff(int id){
		if(id==EFF_THA_LONG_DEN||id==EFF_THUNG_GO_NO)
			return 0;
		if(id==EFF_DONG_BANG)
			return 0;
		if(id == EFF_POS_SUMMON)
			return 0;
		if(id == EFF_BANG_ROI) // hieu ung skill thuy lien
			return 0;
		if(id == EFF_END_HO_THE_THUY_LIEN)
			return 0;
		if(id == EFF_START_SKILL_BI)
			return 0;
		if(id == EFF_TRANSFORM_NGUOITUYET)
			return 0;
		if(id >= 245 && id <= 256) // skill danh tru he tho
			return 0;
		if(id >= 305 && id <= 315) // eff nha die
			return 0;
		if(id == EFF_BOC_PHA)
			return 0;
		if(id==EFF_MONSTER_DESTROY)
			return 0;
		if(id==EFF_MUA_BANG_ROI)
			return 0;
		if(id==EFF_VONG_BANG_BOSS)
			return 0;
		if(id==EFF_BOSS_DAM_CHAN)
			return 0;
		if(id==EFF_EXPLOSIVE_FROZENSHIELD)
			return 0;
		if(id==331)
			return 0;
		if(id==EFF_TRANSFORM_NGUOITUYET)
			return 0;
		if(id == EFF_PLANT_NO_HOA)
			return 0;
		return -1;
	}
	public static int getPaintActor(int id){
		if(id==ID_EFF_BAN_HANG||id==EFF_BI_MA||id==EFF_NGUOI_TUYET || id == EFF_TANG_HINH || id == 162)
			return 0;
		/*if(id==EFF_BONG)
			return -1;*/
//		if(id==EFF_DONG_BANG)
//			return 0;
		return 1;
	}
	// 1 la dc dung, 0 la ko dc dung
	public static int getCanUseSkill(int id){
		/*if(id==EFF_BONG)
			return -1;*/
		if(id==EFF_DONG_BANG||id==EFF_TRONG_THUONG||id==EFF_HOANG_LOAN || /*id == EFF_HO_THE_THUY_LIEN ||*/ id == EFF_BOSS_TROI || id == EFF_CHOANG || id == EFF_NGUOI_TUYET
				||id==EFF_HAI_QUA || id==EFF_THAN_HUU || id==EFF_NGU)
			return 0;
		return 1;
	}
	public static Hashtable<Short, EffectManager>ALL_EFFECT_TEMPLATE=new Hashtable<Short, EffectManager>();
	public static final int TYPE_STAND = 0;
	public static final int TYPE_AT_ACTOR = 1;
	public static final int TYPE_ON_MAP = 2;
	
	public short id,idActor,idEff,idIcon;
	public long timeExist=0,timeStart=0;
	public int dam=0,damEff=0, type;
	public int x,y, cat, paintTop;
	public byte pcDamPhandon=0;
	public short id_cPoison=0;
	public void update(LiveActor ac){
	}
	public boolean isTimeOut(){
		return System.currentTimeMillis()-timeExist>=0;
	}
	public boolean checkTimeBySecond(){
		if(System.currentTimeMillis()-timeStart>=1000){
			timeStart=System.currentTimeMillis();
			return true;
		}
		return false;
	}
	public boolean checkTimeRegenHpMpBySecond(){
		if(System.currentTimeMillis()-timeStart>=1000){
			timeStart=System.currentTimeMillis();
			return true;
		}
		return false;
	}
	public boolean checkTimeBongBySecond(){
		long time = System.currentTimeMillis()-timeStart;
		if(time>=1000){
			timeStart=System.currentTimeMillis()+(time-1000);// tinh them thoi gian du ra
			return true;
		}
		return false;
	}
	public boolean checkTimeTrungdocBySecond(){
		long time =System.currentTimeMillis()-timeStart;
		if(time>=1000){
			timeStart=System.currentTimeMillis()+(time-1000);// tinh them thoi gian du ra
			return true;
		}
		return false;
	}
	public boolean checkTimeDiChuyenMatMauBySecond(){
		long time =System.currentTimeMillis()-timeStart;
		if(time>=1000){
			timeStart=System.currentTimeMillis()+(time-1000);// tinh them thoi gian du ra
			return true;
		}
		return false;
	}
	public int getTimeExist(){
		if(timeExist-System.currentTimeMillis()>0)
			return (int)((timeExist-System.currentTimeMillis()));
		else return 0;
	}
	public static short ID_EFF_DUY_TRI[]= {58,71,93,94,95,97,98,100,101,102,103,104,105,106,107,108,109,110,149,150,151,152,153,154,211,212,221,222,223,224,225,226,227,228,229,232,233};
	public static short POS_EFF_DUY_TRI[]={1 ,1 ,1 ,1 ,0 ,0 ,1 ,1 ,1 ,1	,1 ,1  ,1  ,1  ,1  ,1  ,1  ,1  ,2  ,0  ,2  ,0  ,0  ,0  ,2  ,12 ,2  ,2  ,0  ,0  ,0  ,2  ,0  ,2  ,2  ,1  ,0	};// 0 chan, 1 top, 2 giua,khác-o giua nhung tru them mot doan bang dung doan pos_deff_duy_tri
	public boolean isHieuUngBatLoi(){
		return id == EFF_DONG_BANG || id == EFF_CHOANG || id == EFF_BONG || id == EFF_DI_CHUYEN_MAT_MAU || id == EFF_HOANG_LOAN 
				|| id == EFF_SUY_YEU || id == EFF_TROI || id == EFF_TRONG_THUONG || id == EFF_TRUNG_DOC || id == EFF_BOSS_TROI;
	}
	public boolean isEffCuongHoa(){
		return id == EFF_CUONG_HOA_1||id == EFF_CUONG_HOA_2||id == EFF_CUONG_HOA_3||id == EFF_CUONG_HOA_4;
	}
	public boolean isEffPhapBao(){
		return id == EFF_THANH_LONG_DAO1||id == EFF_THANH_LONG_DAO2||id == EFF_THANH_LONG_DAO3;
	}
	public boolean isHieuUngLongDen(){
		return id == EFF_ONGSAO || id == EFF_HOASEN || id == EFF_BI || id == EFF_DENKEOQUAN || id == EFF_TRAITIM
				|| id == EFF_LUAXANH || id == EFF_BANHTT || id == EFF_CONDOI || id == EFF_CONCA || id == EFF_2TRAITIM
				|| id == EFF_CONBUOM || id == EFF_MATTRANG || id == EFF_CAUVONG;
	}
	public boolean isEffPet(){
		return id == EFF_PET_DOI || id == EFF_PET_MA || id == EFF_PET_QUY || id == EFF_RED_DEVIL ;
	}
	public boolean isDanhHieuCT(){
		return id == EFF_BINHSI || id == EFF_HIEUUY || id == EFF_THONGLINH || id == EFF_PHOTUONG || id == EFF_DAITUONG
				|| id == EFF_BINHSI_2 || id == EFF_HIEUUY_2 || id == EFF_THONGLINH_2 || id == EFF_PHOTUONG_2 || id == EFF_DAITUONG_2|| id == EFF_NGUYEN_SOAI|| id == EFF_NGUYEN_SOAI_2;
	}
	public boolean isHuyenThoai(){
		return id == EFF_DANH_HIEU_HUYEN_THOAI;
	}
	public static boolean isDaiTuong(int id){
		return id == EFF_DAITUONG||id == EFF_DAITUONG_2;
	}
	public static boolean isPhoTuong(int id){
		return id == EFF_PHOTUONG||id == EFF_PHOTUONG_2;
	}
	public static boolean isThongLinh(int id){
		return id == EFF_THONGLINH||id == EFF_THONGLINH_2;
	}
	public static boolean isNguyenSoai(int id){
		return id == EFF_NGUYEN_SOAI||id==EFF_NGUYEN_SOAI_2;
	}
	public static boolean isCoCuop(int id){
		return id==EFF_CO_CUOP_TIEU;
	}
	public static boolean isCoTieuCaNhan(int id){
		return id==EFF_CO_VAN_TIEU_CA_NHAN;
	}
	public static boolean isCoTieuBang(int id){
		return id==EFF_CO_VAN_TIEU_BANG_HOI;
	}
	public boolean isCoVanTieu(){
		return isCoCuop(id)||isCoTieuBang(id)||isCoTieuCaNhan(id);
	}
	public static int getTimeWaitLoopEff(int id){
		if(id==EFF_THANH_LONG_1||id==EFF_BACH_HO_1||id==EFF_HUYEN_VU_1||id==EFF_CHU_TUOC_1
			||id==EFF_THANH_LONG_2||id==EFF_BACH_HO_2||id==EFF_HUYEN_VU_2||id==EFF_CHU_TUOC_2
			||id==EFF_THANH_LONG_3||id==EFF_BACH_HO_3||id==EFF_HUYEN_VU_3||id==EFF_CHU_TUOC_3
			|| id == EFF_KHANG_DON_DANH
			/*||id==EFF_THANH_LONG_1||id==EFF_THANH_LONG_2||id==EFF_THANH_LONG_3*/
		)
		return 4;
		return 0;
	}
	public boolean isEffAn(){
		return id==EFF_THANH_LONG_1||id==EFF_BACH_HO_1||id==EFF_HUYEN_VU_1||id==EFF_CHU_TUOC_1
				||id==EFF_THANH_LONG_2||id==EFF_BACH_HO_2||id==EFF_HUYEN_VU_2||id==EFF_CHU_TUOC_2
				||id==EFF_THANH_LONG_3||id==EFF_BACH_HO_3||id==EFF_HUYEN_VU_3||id==EFF_CHU_TUOC_3;
		
	}
	public boolean isEffectHaiQua(){
		return id==EFF_HAI_QUA;
	}
	public static boolean isDanhHieuTop(int id){
		return id==EFF_DUY_NGA_DOC_TON_DO||id==EFF_DUY_NGA_DOC_TON_XANH||id==EFF_FAN_CUNG||
		id==EFF_MA_VUONG||
		id==EFF_QUY_GIOI_VUONG||
		id==EFF_SAT_THAN||
		id==EFF_THAN_CHUYEN_SINH||
		id==EFF_HOA_THAN_VO_SONG||
		id==EFF_HUYEN_THOAI;
		
	}
}
