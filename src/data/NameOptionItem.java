package data;

import java.util.Random;
import java.util.Vector;

import real.Char;
import real.Map;
import util.Util5L;

public class NameOptionItem {
	public static final short SINH_LUC=0;
	public static final short NOI_LUC=1;
	public static final short SINH_LUC_PC=2;
	public static final short NOI_LUC_PC=3;
	public static final short CHINH_XAC=4;
	public static final short CHINH_XAC_PC=5;
	public static final short NE_TRANH=6;
	public static final short NE_TRANH_PC=7;
	public static final short HOI_SINH_LUC=8;
	public static final short HOI_NOI_LUC=9;
	public static final short PHAN_DON_CAN_CHIEN=10;
	public static final short PHAN_DON_CAN_CHIEN_PC=11;
	public static final short PHAN_DON_TAM_XA=12;
	public static final short PHAN_DON_TAM_XA_PC=13;
	public static final short DO_BEN=14;
	public static final short SAT_THUONG_CO_BAN=15;
	public static final short KHANG_TAT_CA_PC=16;
	public static final short MAY_MAN_PC=17;
	public static final short MAY_MAN=18;
	public static final short TRIET_TIEU_SAT_THUONG=19;
	public static final short TOC_DO_DI_CHUYEN_PC=20;
	public static final short SINH_KHI=21;
	public static final short THAN_PHAP=22;
	public static final short SUC_MANH=24;
	public static final short LINH_KHI=23;
	public static final short GIAM_SAT_THUONG_PC=25;
	public static final short KHANG_HOA_PC=26;
	public static final short KHANG_THUY_PC=27;
	public static final short KHANG_VAT_LY_PC=28;
	public static final short KHANG_DOC_PC=29;
	public static final short KHANG_THO_PC=30;
	public static final short HOA_SAT=31;
	public static final short HOA_SAT_PC=32;
	public static final short THUY_SAT=33;
	public static final short THUY_SAT_PC=34;
	public static final short THO_SAT=35;
	public static final short THO_SAT_PC=36;
	public static final short SAT_THUONG_VAT_LY=37;
	public static final short SAT_THUONG_VAT_LY_PC=38;
	public static final short DOC_SAT=39;
	public static final short DOC_SAT_PC=40;
	public static final short DONG_BANG_BY_TIME=41;
	public static final short TANG_DOC=42;
	public static final short CHOANG=43;
	public static final short BONG=44;
	public static final short GIAM_PHONG_THU_BY_TIME_PC=45;
	public static final short GIAM_KHANG_BY_TIME_PC=46;
	public static final short HOANG_LOAN_BY_TIME=47;
	public static final short TY_LE_GAY_DONG_BANG_PC=48;
	public static final short TY_LE_GAY_TRUNG_DOC_PC=49;
	public static final short TY_LE_GAY_BONG_PC=50;
	public static final short TY_LE_GAY_CHOANG_PC=51;
	public static final short TY_LE_GAY_TRUNG_HOANG_LOAN_PC=52;
	public static final short PHONG_THU_CO_BAN_PC=53;
	public static final short THOI_GIAN_BI_CHOANG_PC_TIME=54;
	public static final short THOI_GIAN_DONG_BANG_PC_TIME=55;
	public static final short THOI_GIAN_BONG_PC_TIME=56;
	public static final short THOI_GIAN_TRUNG_DOC_UP=57;
	public static final short THOI_GIAN_HOANG_LOAN_PC_TIME=58;
	public static final short SAT_THUONG_CHI_MANG=59;
	public static final short DANH_LAN=60;
	public static final short GIAM_SAT_THUONG_CHI_MANG_PC = 61;
	public static final short PHAN_DON = 62;
	public static final short PHAN_DON_PC = 63;
	public static final short PC_HOA_GIAI_PC_SAT_THUONG = 64;
	public static final short TY_LE_CHI_MANG = 65;
	
	public static final short ST_DANH_QUAI_THUC_VAT = 66;
	public static final short ST_DANH_QUAI_DONG_VAT = 67;
	public static final short ST_DANH_QUAI_NGUOI = 68;
	public static final short ST_DANH_QUAI_TINH_ANH = 69;
	public static final short ST_DANH_QUAI_THU_LINH = 70;
	public static final short ST_DANH_QUAI_BOSS_PC = 71;
	
	public static final short HOI_SINH_LUC_THEO_S = 72;
	public static final short HOI_SINH_LUC_BAN_THEO_S = 73;
	public static final short HOI_NOI_LUC_THEO_S = 74;
	public static final short HOI_NOI_LUC_BAN_THEO_S = 75;
	public static final short ST_HE = 76;
	public static final short GIAM_TIME_CHOANG = 77;
	public static final short TIME_TRUNG_DOC_PC = 78;
	public static final short TOC_DO_DANH_PC = 79;
	public static final short DOC_RUT = 80;
	public static final short TY_LE_TRONG_THUONG = 81;
	public static final short TRONG_THUONG = 82;
	
	public static final short HOA_SAT_BONG_PC = 83;
	public static final short SUY_YEU = 84;
	public static final short MOC_SAT_BI_TRUNG_DOC = 85;
	public static final short X2_EXP = 86;
	public static final short X3_EXP = 87;
	public static final short X4_EXP = 88;
	public static final short CLASS_NAM = 89;
	public static final short CLASS_NU = 90;
	
	public static final short TANG_ST_QUAI_PC = 91;
	public static final short TANG_SAT_THUONG_PC = 92;
	public static final short TY_LE_TRUNG_DOC = 93;
	public static final short POINT_PK = 94;
	
	public static final short TANG_SAT_THUONG_5HIT = 96;
	public static final short TANG_CRIT_5H = 97;
	public static final short PHAN_DAME_5H = 98;
	public static final short XUYEN_GIAP_5H = 99;
	public static final short NE_5H = 100;
	public static final short Danh_5X = 101;
	public static final short Bi_danh_5X = 102;
	public static final short VALUE_SKILL_5X = 103;
	public static final short DI_CHUYEN_MAT_MAU = 104;
	public static final short VALUE_HO_THE_TL = 105;
	
	public static final short X2_BY_TIME = 106;
	public static final short VAT_PHAM_CLAN = 107;
	public static final short EXP_50 = 108;
	public static final short DIEM_LOI_DAI = 109;
	public static final short HP_THUC_AN = 110;
	public static final short THOI_GIAN_DUY_TRI = 111;
	
	public static final short HET_HAN = 112;
	public static final short ADD_KY_NANG_TAN_CONG = 113;
	public static final short ADD_KY_NANG_HO_TRO = 114;
	public static final short ADD_KY_NANG_BI_DONG = 115;
	public static final short ADD_KY_NANG_ALL = 116;
	public static final short KHANG_ST_QUAI_PC = 117;
	public static final short ADD_TY_LE_CUONG_HOA = 118;
	public static final short ADD_EXP = 119;
	public static final short DOC_SAT_QUAI = 120;
	public static final short HUT_SL_QUAI = 121;
	public static final short TANG_SAT_THUONG_PHE = 122;
	public static final short GIAM_SAT_THUONG_PHE = 123;
	
	public static final short GIAM_REGEN_BOSS = 124;
	public static final short CAM_DS = 125;
	public static final short DUOI_MA = 126;
	public static final short GIET_HOI_MAU = 127;
	public static final short TANG_ROI_DO_HIEM_PC = 128;
	public static final short DIEM_CHIEN_TRUONG = 129;
	public static final short BAY_CT = 130;
	public static final short THEM_LUOT_CHIEN_TRUONG = 131;
	public static final short NO = 132;
	public static final short HOI_HP_PC = 133;
	public static final short HOI_MP_PC = 134;
	public static final short KHANG_ST_BOSS_PC = 135;
	public static final short THIEN_NGOAI_LUU_TINH = 136;
	public static final short XUYEN_GIAP = 137;
	
	public static final short NO_KICH_HOAT = 138;
	public static final short THIEN_NGOAI_LUU_TINH_KICH_HOAT = 139;
	public static final short PC_XU_ROI = 140;
	public static final short TRANSFORM_NGUOI_TUYET = 141;
	public static final short MP_BONUS_DAME = 142;
	public static final short TAUNT = 143;
	public static final short LV_DROP_CHUYEN_HOA = 144;
	public static final short BONUS_DAME_ST_HE_SKILL = 145;
	
	public static final short TIME_TO_UPGRADE = 147;
	
	public static final short GIAM_ST_BY_HP_LOST = 148;
	public static final short HOANG_LOAN = 149;
	public static final short BOC_PHA = 150;
	public static final short TROI = 151;
	public static final short BO_QUA_NE_TRANH = 152;
	public static final short KHANG_1_DON_DANH = 153;
	public static final short TANG_DI_CHUYEN_KHI_ATTACK = 154;
	public static final short TANG_HINH_MAU_UNDER_50 = 155;	
	public static final short BAO_KICH = 156;
	public static final short TANG_ST_CO_BAN_PC = 157;
	
	public static final short GIAM_ST_BY_HP_LOST_UNAVAILABLE = 158;
	public static final short HOANG_LOAN_UNAVAILABLE = 159;
	public static final short BOC_PHA_UNAVAILABLE = 160;
	public static final short TROI_UNAVAILABLE = 161;
	public static final short BO_QUA_NE_TRANH_UNAVAILABLE = 162;
	public static final short KHANG_1_DON_DANH_UNAVAILABLE = 163;
	public static final short TANG_DI_CHUYEN_KHI_ATTACK_UNAVAILABLE = 164;
	public static final short TANG_HINH_MAU_UNDER_50_UNAVAILABLE = 165;	
	public static final short PET_HOI_MAU = 166;
	public static final short PET_GIAM_ST = 167;
	public static final short PET_TANG_ST = 168;
	public static final short PET_BO_QUA_NE_TRANH = 169;
	public static final short PET_TANG_NE_TRANH = 170;
	public static final short PET_BAT_TU = 171;
	public static final short PET_DANH_THUONG = 172;
	public static final short PET_KIM_SAT = 173;
	public static final short PET_THUY_SAT = 175;
	public static final short PET_MOC_SAT = 174;
	public static final short PET_HOA_SAT = 176;
	public static final short PET_THO_SAT = 177;
	public static final short PET_STT_NO = 178;
	public static final short PET_STT_BINH_THUONG = 179;
	public static final short PET_STT_DOI = 180;
	public static final short DIEM_HOAT_LUC = 181;
	public static final short KINH_NGHIEM = 182;
	public static final short PET_PC_SUCKHOE = 183;
	public static final short TI_LE_PET_BUFF = 184;
	public static final short PET_PHA_GIAP = 185;
	public static final short PET_SUY_NHUOC = 186;
	public static final short PET_PHA_GIAP_Unavailable = 187;
	public static final short PET_SUY_NHUOC_Unavailable = 188;
	public static final short AURA_BANG = 189;
	public static final short SKILL_PB_DAO = 190;
	public static final short SO_LAN_RANDOM_PP = 191;
	public static final short LUYEN_CONG_BANG = 192;
	public static final short PHIEU_QUA_TANG = 193;
	public static final short POINT_HOAT_DONG = 194;
	public static final short GIA_MO_5_O = 195;
	public static final short O_HANH_TRANG = 196;
	public static final short LUONG_KHOA = 197;
	public static final short TIME_VUT = 198;
	public static final short LOCK_CHUYEN_HOA = 199;
	public static final short TIME_MO_RUONG = 200;
	public static final short SO_VAN_THANG = 201;
	public static final short SO_LAN_MO_KHOA = 202;
	public static final short SAT_THUONG_BONG_PC = 203;
	public static final short CAI_TAO_SKILL_PET = 204;
	public static final short DIEM_CUONG_HOA_PET = 205;
	
	// skill pet
	public static final short CUC_BANG_CHU = 206;
	public static final short XUYEN_Y_CHU = 207;
	public static final short MINH_HOA_CHU = 208;
	public static final short DOC_THICH_CHU = 209;
	public static final short CUONG_PHONG_CHU = 210;
	public static final short LINH_DONG = 211;
	public static final short HOANG_MANG = 212;
	public static final short THUAN_ANH = 213;
	public static final short THAN_HUU = 214;
	public static final short PHU_THAN = 215;
	public static final short TIEN_KHI = 216;
	public static final short DAI_TRI_NHUOC_NHU = 217;
	public static final short PHAN_KICH = 218;
	public static final short PHAN_CHAN = 219;
	public static final short LIEN_KICH = 220;
	public static final short CUONG_TRANG = 221;
	public static final short CUONG_THAN = 222;
	public static final short HU_NHUOC = 223;
	public static final short NGUNG_THAN = 224;
	public static final short VAT_NGA = 225;
	public static final short NGUNG_BANG = 226;
	public static final short PHAN_DIEM = 227;
	public static final short TU_DOC = 228;
	public static final short KIM_CANG = 229;
	public static final short PHONG_LOI = 230;
	public static final short PHI_HUYET = 231;
	
	public static final short GIAM_TIME_TRUNG_DOC = 232;
	public static final short GIAM_TIME_DONG_BANG = 233;
	public static final short GIAM_TIME_TRONG_THUONG = 234;
	public static final short GIAM_TIME_BONG = 235;
	public static final short GIAM_ST_PHAN_DON = 236;
	public static final short KICH_HOAT_NON_DQ1 = 237;
	public static final short KICH_HOAT_NON_DQ2 = 238;
	public static final short KICH_HOAT_AO_DQ1 = 239;
	public static final short KICH_HOAT_AO_DQ2 = 240;
	public static final short KICH_HOAT_DAI_DQ1 = 241;
	public static final short KICH_HOAT_DAI_DQ2 = 242;
	public static final short KICH_HOAT_GIAY_DQ1 = 243;
	public static final short KICH_HOAT_GIAY_DQ2 = 244;
	public static final short KICH_HOAT_GANG_DQ1 = 245;
	public static final short KICH_HOAT_GANG_DQ2 = 246;
	
	public static final short KICH_HOAT_NHAN_HALLOWEEN1 = 247;
	public static final short KICH_HOAT_NHAN_HALLOWEEN2 = 248;
	
	public static final short PC_TINH_LUYEN_HT = 249;
	
	public static final short KICH_HOAT_AO_AB1 = 250;
	public static final short KICH_HOAT_AO_AB2 = 251;
	public static final short KICH_HOAT_DC_AB1 = 252;
	public static final short KICH_HOAT_DC_AB2 = 253;
	public static final short KICH_HOAT_NB_AB1 = 254;
	public static final short KICH_HOAT_NB_AB2 = 255;
	public static final short KICH_HOAT_NHANTRAI_AB1 = 256;
	public static final short KICH_HOAT_NHANTRAI_AB2 = 257;
	public static final short KICH_HOAT_NHANPHAI_AB1 = 258;
	public static final short KICH_HOAT_NHANPHAI_AB2 = 259;
	
	public static final short KICH_HOAT_AO_TA1 = 260;
	public static final short KICH_HOAT_AO_TA2 = 261;
	public static final short KICH_HOAT_NHANTRAI_TA1 = 262;
	public static final short KICH_HOAT_NHANTRAI_TA2 = 263;
	public static final short KICH_HOAT_NHANPHAI_TA1 = 264;
	public static final short KICH_HOAT_NHANPHAI_TA2 = 265;
	public static final short KICH_HOAT_GANG_TA1 = 266;
	public static final short KICH_HOAT_GANG_TA2 = 267;
	public static final short KICH_HOAT_GIAY_TA1 = 268;
	public static final short KICH_HOAT_GIAY_TA2 = 269;
	
	public static final short KICH_HOAT_NON_DQ3 = 270;
	public static final short KICH_HOAT_AO_DQ3 = 271;
	public static final short KICH_HOAT_DC_AB3 = 272;
	public static final short KICH_HOAT_NB_AB3 = 273;
	public static final short KICH_HOAT_NHANTRAI_TA3 = 274;
	public static final short KICH_HOAT_NHANPHAI_TA3 = 275;
	
	public static final short KHONG_NHAN_EXP = 276;
	public static final short CUONG_HOA_HOAN = 277;
	public static final short TU_HON_KHI = 278;
	
	public static final short DIEM_CONG_DUC = 279;
	public static final short DIEM_CONG_DUC_X = 280;
	public static final short ROI_NGUYEN_LIEU_NGOAI_TRANG = 281;
	public static final short TIME_UY_THAC = 282;
	public static final short MOC_DIEP_TU = 281;	
	public static final short CO_THE_GIAO_DICH = 283;
	public static final short HAN_BANG = 284;
	public static final short HAN_BANG_ACTIVE = 285;
	public static final short HOA_NGUYEN = 286;
	public static final short HOA_NGUYEN_ACTIVE = 287;
	public static final short KHIEN_NANG_LUONG = 288;
	public static final short BO_QUA_SAT_THUONG = 289;
	
	
	public static final short SUC_MANH_DEACTIVE=298;
	public static final short SINH_KHI_DEACTIVE=295;
	public static final short LINH_KHI_DEACTIVE=297;
	public static final short THAN_PHAP_DEACTIVE=296;
	public static final short SINH_LUC_DEACTIVE=290;
	public static final short NOI_LUC_DEACTIVE=291;
	public static final short TOC_DO_DI_CHUYEN_PC_DEACTIVE=294;
	public static final short SAT_THUONG_CO_BAN_DEACTIVE=292;
	public static final short KHANG_THUY_PC_DEACTIVE=301;
	public static final short KHANG_DOC_PC_DEACTIVE=303;
	public static final short KHANG_HOA_PC_DEACTIVE=300;
	public static final short KHANG_THO_PC_DEACTIVE=304;
	public static final short KHANG_VAT_LY_PC_DEACTIVE=302;
	public static final short KHANG_TAT_CA_PC_DEACTIVE=293;
	public static final short THUY_SAT_PC_DEACTIVE=308;
	public static final short DOC_SAT_PC_DEACTIVE=314;
	public static final short HOA_SAT_PC_DEACTIVE=306;
	public static final short THO_SAT_PC_DEACTIVE=310;
	public static final short SAT_THUONG_VAT_LY_PC_DEACTIVE=312;
	public static final short SAT_LUC_HE_THUY_DEACTIVE=307;
	public static final short SAT_LUC_HE_MOC_DEACTIVE=313;
	public static final short SAT_LUC_HE_HOA_DEACTIVE=305;
	public static final short SAT_LUC_HE_THO_DEACTIVE=309;
	public static final short SAT_LUC_HE_KIM_DEACTIVE=311;
	public static final short TY_LE_GAY_CHOANG_PC_DEACTIVE=315;
	public static final short HOANG_LOAN_DEACTIVE=322;
	public static final short TRONG_THUONG_DEACTIVE=317;
	public static final short HAN_BANG_DEACTIVE=323;
	public static final short HOA_NGUYEN_DEACTIVE=324;
	public static final short DUOI_MA_DEACTIVE=320;
	public static final short PC_XU_ROI_DEACTIVE=321;
	public static final short KHIEN_NANG_LUONG_DEACTIVE=325;
	public static final short SAT_THUONG_CHI_MANG_DEACTIVE=316;
	public static final short BO_QUA_SAT_THUONG_DEACTIVE=326;
	public static final short GIAM_SAT_THUONG_PC_DEACTIVE=299;
	public static final short ADD_EXP_DEACTIVE=319;
	public static final short TANG_SAT_THUONG_PC_DEACTIVE=318;
	
	public static final short TRUNG_CAN_NANG_CAP=327;
	public static final short HUYEN_TINH_CAN_NANG_CAP=328;
	
	public static final short SAT_LUC_HE_HOA=329;
	public static final short SAT_LUC_HE_THUY=330;
	public static final short SAT_LUC_HE_THO=331;
	public static final short SAT_LUC_HE_KIM=332;
	public static final short SAT_LUC_HE_MOC=333;
	public static final short TY_LE_TRONG_THUONG_DEACTIVE=334;
	public static final short XU_CAN_NANG_CAP=335;
	public static final short TY_LE_NANG_CAP_THANH_CONG=336;
	
	public static final short GIA_XU_BAN=337;
	public static final short TY_LE_AP_TRUNG_THANH_CONG=338;
	
	public static final short ST_DANH_QUAI_THUC_VAT_DEACTIVE = 339;
	public static final short ST_DANH_QUAI_DONG_VAT_DEACTIVE = 340;
	public static final short ST_DANH_QUAI_TINH_ANH_DEACTIVE = 341;
	public static final short ST_DANH_QUAI_THU_LINH_DEACTIVE = 342;
	public static final short ST_DANH_QUAI_BOSS_PC_DEACTIVE = 343;
	
	public static final short CHO_HAN_BANG = 345;
	public static final short CHO_HOA_NGUYEN = 346;
	public static final short CHO_KHIEN_NANG_LUONG = 347;
	
	public static final short DIEM_GIANG_SINH = 348;
	
	public static final short KHIEN_BANG = 349;
	public static final short BAO_HO = 350;
	public static final short CHO_BAO_HO = 351;
	
	public static final short XU_NHAN_X = 352;
	
	public static final short LUONG_XAI = 353;
	public static final short LUONG_KHOA_XAI = 354;
	public static final short LUONG_NAP = 355;
	
	// color content tahoma small
	public static final byte COLOR_MONSTER_WHITE=0;
	public static final byte COLOR_MONSTER_GREEN=1;
	public static final byte COLOR_MONSTER_OGRANGE=2;
	public static final byte COLOR_MONSTER_YELLOW=3;
	public static final byte COLOR_MONSTER_BLUE=4;// nhom
	// color content tahoma small
	public static final byte COLOR_WHITE=0;
	public static final byte COLOR_BLUE=1;
	public static final byte COLOR_YELLOW=2;
	public static final byte COLOR_VIOLET=3;
	public static final byte COLOR_OGRANGE=4;
	public static final byte COLOR_GREEN=5;
	public static final byte COLOR_RED=6;
	public static final byte COLOR_GRAY=7;
	//-----item color
	public static final byte COLOR_ITEM_WHITE=0;
	public static final byte COLOR_ITEM_BLUE=1;
	public static final byte COLOR_ITEM_YELLOW=2;
	public static final byte COLOR_ITEM_VIOLET=3;
	public static final byte COLOR_ITEM_OGRANGE=4;
	public static final byte COLOR_ITEM_GREEN=5;
	
	// font so bay len
	public static final byte COLOR_TEXT_FLY_WHITE= 0;
	public static final byte COLOR_TEXT_FLY_RED = 1;
	public static final byte COLOR_TEXT_FLY_YELLOW = 2;
	public static final byte COLOR_TEXT_FLY_GREEN= 3;
	public static final byte COLOR_TEXT_FLY_ORANGE = 4;
	public byte add2Char=1;
	public short valueMin[]={1,1,1,1,1,1,1,1,1,1};
	public short valueMax[]={1,1,1,1,1,1,1,1,1,1};
	public int valuePlus[]={0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};// 0- tham so la diem, 1 tham so la %
	public int valuePlusPP[]={0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};// 0- tham so la diem, 1 tham so la %
	public int valuePlusPPPC[]={0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};// 0- tham so la diem, 1 tham so la %
	public int valuePlusPB[]={0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
	public byte heSoMauPlus=0;// neu >1 thì tinh them he so mau cua item do
	public short valueCuongHoaPet[] = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
	public int valuePlusItemPc[]={0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
	public boolean isOptionPlusPet = false;
	public short idActive=-1;
	public void setValueCuongHoaPet(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valueCuongHoaPet=new short[data.length];
		for(int i=0;i<data.length;i++){
			valueCuongHoaPet[i]=Short.parseShort(data[i].trim());
		}
	}
	public void setValuePlus(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valuePlus=new int[data.length];
		for(int i=0;i<data.length;i++){
			valuePlus[i]=Short.parseShort(data[i].trim());
		}
	}
	public int[] getValuePlus(){
		if(valuePlusItemPc.length>1)
			return valuePlusItemPc;
		return valuePlus;
	}
	public int[] getValuePlusPP(){
		if(valuePlusPPPC.length>1)
			return valuePlusPPPC;
		return valuePlusPP;
	}
	public void setValuePlusPP(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valuePlusPP=new int[data.length];
		for(int i=0;i<data.length;i++){
			valuePlusPP[i]=Integer.parseInt(data[i].trim());
		}
	}
	public void setValuePlusPPPC(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valuePlusPPPC=new int[data.length];
		for(int i=0;i<data.length;i++){
			valuePlusPPPC[i]=Integer.parseInt(data[i].trim());
		}
	}
	public void setValuePlusItemPc(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valuePlusItemPc=new int[data.length];
		for(int i=0;i<data.length;i++){
			valuePlusItemPc[i]=Integer.parseInt(data[i].trim())/*+Integer.parseInt(data[i].trim())*170/100*/;
		}
	}
	public void setValuePlusPet(int info){
		isOptionPlusPet = info==1?true:false;
	}
	public void setValuePlusPB(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valuePlusPB=new int[data.length];
		for(int i=0;i<data.length;i++){
			valuePlusPB[i]=Integer.parseInt(data[i].trim());
		}
	}
	public void setValueMin(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valueMin=new short[data.length];
		for(int i=0;i<data.length;i++){
			valueMin[i]=Short.parseShort(data[i].trim());
		}
	}
	public void setValueMax(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info.trim(), ",");
		valueMax=new short[data.length];
		for(int i=0;i<data.length;i++){
			valueMax[i]=Short.parseShort(data[i].trim());
		}
	}
	
	public static Vector<NameOptionItem>ALL_NAME_OPTION_ITEM=new Vector<NameOptionItem>();
	public String name="",sname;
	short id=0;
	public byte typeOption=0;// 0-binh thg, 1 %, 2+ thêm
	public byte idColor=0;
	public byte idGroup=0;
	public NameOptionItem() {
	}
	public NameOptionItem(int id,String name,int typeOption,int idColor,String sname) {
		this.id=(short)id;
		this.name=name;
		this.sname=sname;
		this.typeOption=(byte)typeOption;
	}
	public int genValueTest(boolean isRandom,boolean isMax,int level,int color){
		int indevalue=level/10-1;
		if(indevalue<0)
			return 0;
		
		if(isOptionSameType(id)){
			return valueMin[indevalue];
		}
		int vlmin=valueMin[indevalue];
		int vlmax=valueMax[indevalue];
//		System.out.println("genValue nameoption: "+ vlmin+" >>> "+vlmax);
		/*if(isMax){
			return vlmax+=vlmax*Item.HE_SO_MAU[color]/100 - Util5L.round((vlmax-vlmin),Util5L.getRandomMinMax(5, 10));
		}*/
		int oldMin=0;
		int oldMax=0;
		level=35;
		if(level%10<5){
			vlmax=vlmin+Util5L.round((vlmax-vlmin),2);
		}else{
			vlmin=vlmin+Util5L.round((vlmax-vlmin),2);
		}
//		System.out.println(""+ vlmin+" >>> "+vlmax+"  "+(vlmax-vlmin)+" color "+color);
		oldMin=vlmin;
		oldMax=vlmax;
		if(vlmin!=vlmax){
			int delta=vlmax-vlmin;
			vlmin+=delta*Item.HE_SO_MAU[color]/100;
			if(color!=Item.COLOR_ORANGE){
				vlmax=oldMin+delta*Item.HE_SO_MAU[color+1]/100;
				if(vlmax==vlmin){
					int dl=vlmin/10;
					if(dl<0)
						dl=1;
					vlmax=vlmin+vlmin/10;
				}
			}
		}
//		System.out.println(name+": "+vlmin+" >>> "+vlmax+" >>> "+valueMin[indevalue]+" >>> "+valueMax[indevalue]);
		
		int value=Util5L.getRandomMinMax(vlmin, vlmax);//Map.r.nextInt(vn)+valueMin[level/10];
		if(isMax){
			value=vlmax;
		}
		return value;
	}
	public int genValue(boolean isRandom,boolean isMax,int level,int color){
		int indevalue=level/10-1;
		if(indevalue<0)
			return 0;
		
		if(isOptionSameType(id)){
			return valueMin[indevalue];
		}
		int vlmin=valueMin[indevalue];
		int vlmax=valueMax[indevalue];
//		System.out.println("genValue nameoption: "+ vlmin+" >>> "+vlmax);
		/*if(isMax){
			return vlmax+=vlmax*Item.HE_SO_MAU[color]/100 - Util5L.round((vlmax-vlmin),Util5L.getRandomMinMax(5, 10));
		}*/
		int oldMin=0;
		int oldMax=0;
		if(level%10<5){
			vlmax=vlmin+Util5L.round((vlmax-vlmin),2);
		}else{
			vlmin=vlmin+Util5L.round((vlmax-vlmin),2);
		}
//		System.out.println("genValue1 nameoption: "+ vlmin+" >>> "+vlmax);
		oldMin=vlmin;
		oldMax=vlmax;
		if(vlmin!=vlmax){
			int delta=vlmax-vlmin;
			vlmin+=delta*Item.HE_SO_MAU[color]/100;
			if(color!=Item.COLOR_ORANGE){
				vlmax=oldMin+delta*Item.HE_SO_MAU[color+1]/100;
				if(vlmax==vlmin){
					int dl=vlmin/10;
					if(dl<0)
						dl=1;
					vlmax=vlmin+vlmin/10;
				}
			}
		}
//		System.out.println(vlmin+" >>> "+vlmax+" >>> "+valueMin[indevalue]+" >>> "+valueMax[indevalue]);
		
		int value=Util5L.getRandomMinMax(vlmin, vlmax);//Map.r.nextInt(vn)+valueMin[level/10];
		if(isMax){
			value=vlmax;
		}
//		System.out.println("genValue3 nameoption: "+ vlmin+" >>> "+vlmax+" >> vl= "+value);
		return value;
	}
	public static boolean isOptionKhang(int id){
		return id==KHANG_DOC_PC||id==KHANG_HOA_PC||id==KHANG_THO_PC||id==KHANG_THUY_PC||id==KHANG_VAT_LY_PC;
	}
	public static boolean isTiemNang(int id){
		return id==SINH_KHI||id==SUC_MANH||id==THAN_PHAP||id==MAY_MAN||id==LINH_KHI;
	}
	public static boolean isTrietTieuSt(int id){
		return id==TRIET_TIEU_SAT_THUONG;
	}
	public static boolean isCritPer(int id){
		return id==TY_LE_CHI_MANG;
	}
	public static boolean isStCrit(int id){
		return id==SAT_THUONG_CHI_MANG;
	}
	public static boolean isGiamStCrit(int id){
		return id==GIAM_SAT_THUONG_CHI_MANG_PC;
	}
	public static boolean isPhanDon(int id){
		return id==PHAN_DON; 
	}
	public static boolean isKhangAll(int id){
		return id==KHANG_TAT_CA_PC;
	}
	public static boolean isPhucHoiNoiLuc(int id){
		return id==HOI_NOI_LUC;
	}
	public static boolean isPhucHoiSinhLuc(int id){
		return id==HOI_SINH_LUC;
	}
	public static boolean isThoSat(int id){
		return id==THO_SAT;
	}
	public static boolean isThoSatPC(int id){
		return id==THO_SAT_PC;
	}
	public static boolean isDocSat(int id){
		return id==DOC_SAT;
	}
	public static boolean isDocSatPC(int id){
		return id==DOC_SAT_PC;
	}
	public static boolean isHoaSat(int id){
		return id==HOA_SAT;
	}
	public static boolean isHoaSatPC(int id){
		return id==HOA_SAT_PC;
	}
	public static boolean isThuySat(int id){
		return id==THUY_SAT;
	}
	public static boolean isThuySatPC(int id){
		return id==THUY_SAT_PC;
	}
	public static boolean isSatthuongVL(int id){
		return id==SAT_THUONG_VAT_LY;
	}
	public static boolean isSatthuongVLPC(int id){
		return id==SAT_THUONG_VAT_LY_PC;
	}
	public static boolean isSinhLuc(int id){
		return id==SINH_LUC;
	}
	public static boolean isNoiLuc(int id){
		return id==NOI_LUC;
	}
	public static boolean isChinhXac(int id){
		return id==CHINH_XAC;
	}
	public static boolean isNeTranh(int id){
		return id==NE_TRANH;
	}
	public static boolean isPoint(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==0;
	}
	public static boolean isPerCent(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==1;
	}
	public static boolean isTime(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==2;
	}
	public static boolean isPerCentAndSecond(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==3;
	}
	public static boolean isPointAndSecond(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==4;
	}
	public static boolean isOptionMinMax(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==5;
	}
	public static boolean isOptionSameType(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.typeOption==6;
	}
	public static boolean isUpStHe(int id){
		return id==THUY_SAT_PC||id==HOA_SAT_PC||id==THO_SAT_PC||id==SAT_THUONG_VAT_LY_PC||id==DOC_SAT_PC;
	}
	public static boolean canAdd2Char(int id){
		NameOptionItem name=ALL_NAME_OPTION_ITEM.get(id);
		return name.add2Char==1;
	}
	public int genValuePP(boolean isRandom,boolean isMax,int level,int color){
		int indevalue=level/10-1;
		if(indevalue<0)
			return 0;
		
		if(isOptionSameType(id)){
			return valueMin[indevalue];
		}
		int vlmin=valueMin[indevalue];
		int vlmax=valueMax[indevalue];
		int oldMin=0;
		int oldMax=0;
//		Random r = new Random();
		if(Map.r.nextInt(100)>5){
			vlmax=vlmin+Util5L.round((vlmax-vlmin),2);
		}else{
			vlmin=vlmin+Util5L.round((vlmax-vlmin),2);
		}
		oldMin=vlmin;
		oldMax=vlmax;
		if(vlmin!=vlmax){
			int delta=vlmax-vlmin;
			vlmin+=delta*Item.HE_SO_MAU_PP[color]/100;
			if(color!=Item.COLOR_ORANGE){
				vlmax=oldMin+delta*Item.HE_SO_MAU_PP[color+1]/100;
				if(vlmax==vlmin){
					int dl=vlmin/10;
					if(dl<0)
						dl=1;
					vlmax=vlmin+vlmin/10;
				}
			}
		}
		int value=Util5L.getRandomMinMax(vlmin, vlmax);
		if(isMax){
			value=vlmax;
		}
		return value;
	}
	public static short getIdOptionHePCByClass(Char p){
		if(p.classID == Char.HE_KIM)
			return SAT_THUONG_VAT_LY_PC;
		if(p.classID == Char.HE_HOA)
			return HOA_SAT_PC;
		if(p.classID == Char.HE_THUY)
			return THUY_SAT_PC;
		if(p.classID == Char.HE_MOC)
			return DOC_SAT_PC;
		if(p.classID == Char.HE_THO)
			return THO_SAT_PC;
		return SAT_THUONG_VAT_LY_PC;
	}
	public static boolean isOptionDoNotCalLucChien(int idption){
		return idption==DANH_LAN||idption==POINT_PK||idption==DIEM_LOI_DAI||idption==DIEM_CHIEN_TRUONG||idption==LUONG_KHOA||idption==DIEM_HOAT_LUC;
	}
	public static int getTypeSkillPet(int id){
		if(id == CUC_BANG_CHU || id == XUYEN_Y_CHU || id == MINH_HOA_CHU || id == DOC_THICH_CHU || id == CUONG_PHONG_CHU)
			return 0;
		if(id == THUAN_ANH || id == CUONG_TRANG || id == CUONG_THAN || id == NGUNG_THAN )
			return 1;
		if(id == NGUNG_BANG || id == PHAN_DIEM || id == TU_DOC || id == KIM_CANG || id == PHONG_LOI)
			return 2;
		if(id == PHI_HUYET)
			return 3;
		return -1;
	}
}
