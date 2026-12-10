package data;

import java.util.Vector;

import real.Actor;
import real.Char;
import real.LiveActor;
import real.Map;
import util.Util5L;

public class ItemTemplate {
	
	public static short BUA_DIET_MA=182;
	public static short BUA_VE_LANG=186;
	public static final short RUONG_VANG =190;
	public static final short RUONG_DONG = 191;
	public static final short RUONG_BAC = 189;
	public static final short RUONG_HOANG_KIM = 420;
	public static final short HOI_NGUYEN_DAN = 188;
	public static final short TAY_LUYEN_DAN = 187;
	public static final short BUAX3 = 184;
	public static final short BINH_MAU_VUA = 126;
	public static final short BINH_NANG_LUONG_VUA = 128;
	public static final short LENH_BAI_GIA_TOC = 150;
	public static final short XU = 155;
	public static final short LUONG = 156;
	public static final short BANH_BAO_NHAN_THIT = 408;
	public static final short DAO_TIEN = 409;
	public static final short BUA_BAO_HO = 410;
	public static final short BUA_MAY_MAN = 411;
	public static final short BUA_MAY_MAN_10 = 452;
	
	public static final short DA_CUONG_HOA_1 = 152;
	public static final short DA_CUONG_HOA_2 = 153;
	public static final short DA_CUONG_HOA_3 = 154;
	
	public static final short HP_NHO = 125;
	public static final short HP_VUA = 126;
	public static final short HP_TO = 418;
	public static final short MP_NHO = 127;
	public static final short MP_VUA = 128;
	public static final short MP_TO = 419;
	
	public static final short X2_BY_TIME = 183;
	public static final short X50_BY_TIME = 185;
	public static final short NOC_DOC = 417;
	public static final short VE_LAT_HINH = 421;
	public static final short EXP_ITEM = 423;
	
	public static final short VE_BAN_HANG = 424;
	
	public static final short NL_DAUXANH = 425;
	public static final short NL_BOT = 426;
	public static final short NL_TRUNG = 427;
	public static final short NL_THIT = 428;
	public static final short BANH_DEO = 429;
	public static final short BANH_NUONG = 430;
	public static final short HOPTINHTHAN = 431;
	public static final short HOPDOANVIEN = 432;
	public static final short MANHVANG = 433;
	public static final short MANHBAC = 434;
	
	public static final short KEO_HO_LO = 451;
	public static final short BANH_U = 448;
	public static final short COM_GA = 449;
	public static final short HEO_QUAY = 450;
	
	public static final short LONG_DEN_ONG_SAO = 435;
	public static final short LONG_DEN_HOA_SEN = 436;
	public static final short LONG_DEN_BI_NGO = 437;
	public static final short LONG_DEN_KEO_QUAN = 438;
	public static final short LONG_DEN_HO_THE = 439;
	public static final short LONG_DEN_SINH_MENH = 440;
	public static final short LONG_DEN_TINH_YEU = 441;
	public static final short LONG_DEN_BUOM_BUOM = 442;
	public static final short LONG_DEN_MAT_TROI = 443;
	public static final short LONG_DEN_MAT_TRANG = 444;
	public static final short LONG_DEN_XEP = 445;
	public static final short LONG_DEN_DI_THU = 446;
	public static final short LONG_DEN_CA_CHEP = 447;
	
	public static final short LONG_DEN_THA = 453;
	
	public static final short THANH_LONG_AN = 454;
	public static final short BACH_HO_AN = 455;
	public static final short CHU_TUOC_AN = 456;
	public static final short HUYEN_VU_AN = 457;
	
	public static final short HP_10  = 468;
	public static final short SINH_MENH_HOAN = 469;
	public static final short LONG_LUC_HOAN = 470;
	public static final short MINH_MAN_HOAN = 471;
	public static final short KHANG_THE_HOAN = 458;
	public static final short TRUY_ANH_HOAN = 459;
	public static final short THO_PHONG_HOAN = 460;
	public static final short BANG_PHONG_HOAN = 461;
	public static final short HOA_PHONG_HOAN = 462;
	public static final short VAT_PHONG_HOAN = 463;
	public static final short DOC_PHONG_HOAN = 464;
	public static final short CHIEN_CO = 465;
	public static final short LENH_BAI_CT = 466;
	public static final short BAY_DIA_HOA = 467;
	
	public static final short MANH_AN_HV_1_WHITE = 472;
	public static final short MANH_AN_HV_2_WHITE = 473;
	public static final short MANH_AN_HV_3_WHITE = 474;
	public static final short MANH_AN_HV_4_WHITE = 475;
	public static final short MANH_AN_HV_5_WHITE = 476;
	public static final short MANH_AN_HV_6_WHITE = 477;
	
	
	public static final short MANH_AN_HV_1_BLUE = 546;
	public static final short MANH_AN_HV_2_BLUE = 550;
	public static final short MANH_AN_HV_3_BLUE = 554;
	public static final short MANH_AN_HV_4_BLUE = 558;
	public static final short MANH_AN_HV_5_BLUE = 562;
	public static final short MANH_AN_HV_6_BLUE = 566;
	
	public static final short MANH_AN_HV_1_YELLOW = 547;
	public static final short MANH_AN_HV_2_YELLOW = 551;
	public static final short MANH_AN_HV_3_YELLOW = 555;
	public static final short MANH_AN_HV_4_YELLOW = 559;
	public static final short MANH_AN_HV_5_YELLOW = 563;
	public static final short MANH_AN_HV_6_YELLOW = 567;
	
	public static final short MANH_AN_HV_1_VIOLET = 548;
	public static final short MANH_AN_HV_2_VIOLET = 552;
	public static final short MANH_AN_HV_3_VIOLET = 556;
	public static final short MANH_AN_HV_4_VIOLET = 560;
	public static final short MANH_AN_HV_5_VIOLET = 564;
	public static final short MANH_AN_HV_6_VIOLET = 568;
	
	public static final short MANH_AN_HV_1_OGRANGE = 549;
	public static final short MANH_AN_HV_2_OGRANGE = 553;
	public static final short MANH_AN_HV_3_OGRANGE = 557;
	public static final short MANH_AN_HV_4_OGRANGE = 561;
	public static final short MANH_AN_HV_5_OGRANGE = 565;
	public static final short MANH_AN_HV_6_OGRANGE = 569;
	 
	 //////
	public static final short MANH_AN_TL_1_WHITE = 478;
	public static final short MANH_AN_TL_2_WHITE = 479;
	public static final short MANH_AN_TL_3_WHITE = 480;
	public static final short MANH_AN_TL_4_WHITE = 481;
	public static final short MANH_AN_TL_5_WHITE = 482;
	public static final short MANH_AN_TL_6_WHITE = 483;
	
	public static final short MANH_AN_TL_1_BLUE = 571;
	public static final short MANH_AN_TL_2_BLUE = 575;
	public static final short MANH_AN_TL_3_BLUE = 579;
	public static final short MANH_AN_TL_4_BLUE = 583;
	public static final short MANH_AN_TL_5_BLUE = 587;
	public static final short MANH_AN_TL_6_BLUE = 591;
	
	public static final short MANH_AN_TL_1_YELLOW = 572;
	public static final short MANH_AN_TL_2_YELLOW = 576;
	public static final short MANH_AN_TL_3_YELLOW = 580;
	public static final short MANH_AN_TL_4_YELLOW = 584;
	public static final short MANH_AN_TL_5_YELLOW = 588;
	public static final short MANH_AN_TL_6_YELLOW = 592;
	
	public static final short MANH_AN_TL_1_VIOLET = 573;
	public static final short MANH_AN_TL_2_VIOLET = 577;
	public static final short MANH_AN_TL_3_VIOLET = 581;
	public static final short MANH_AN_TL_4_VIOLET = 585;
	public static final short MANH_AN_TL_5_VIOLET = 589;
	public static final short MANH_AN_TL_6_VIOLET = 593;
	
	public static final short MANH_AN_TL_1_OGRANGE = 574;
	public static final short MANH_AN_TL_2_OGRANGE = 578;
	public static final short MANH_AN_TL_3_OGRANGE = 582;
	public static final short MANH_AN_TL_4_OGRANGE = 586;
	public static final short MANH_AN_TL_5_OGRANGE = 590;
	public static final short MANH_AN_TL_6_OGRANGE = 594;
	
	/////////////
	public static final short MANH_AN_BH_1_WHITE = 484;
	public static final short MANH_AN_BH_2_WHITE = 485;
	public static final short MANH_AN_BH_3_WHITE = 486;
	public static final short MANH_AN_BH_4_WHITE = 487;
	public static final short MANH_AN_BH_5_WHITE = 488;
	public static final short MANH_AN_BH_6_WHITE= 489;
	
	public static final short MANH_AN_BH_1_BLUE = 595;
	public static final short MANH_AN_BH_2_BLUE = 599;
	public static final short MANH_AN_BH_3_BLUE = 603;
	public static final short MANH_AN_BH_4_BLUE = 607;
	public static final short MANH_AN_BH_5_BLUE = 611;
	public static final short MANH_AN_BH_6_BLUE = 615;

	public static final short MANH_AN_BH_1_YELLOW = 596;
	public static final short MANH_AN_BH_2_YELLOW = 600;
	public static final short MANH_AN_BH_3_YELLOW = 604;
	public static final short MANH_AN_BH_4_YELLOW = 608;
	public static final short MANH_AN_BH_5_YELLOW = 612;
	public static final short MANH_AN_BH_6_YELLOW = 616;
	
	public static final short MANH_AN_BH_1_VIOLET = 597;
	public static final short MANH_AN_BH_2_VIOLET = 601;
	public static final short MANH_AN_BH_3_VIOLET = 605;
	public static final short MANH_AN_BH_4_VIOLET = 609;
	public static final short MANH_AN_BH_5_VIOLET = 613;
	public static final short MANH_AN_BH_6_VIOLET = 617;
	
	public static final short MANH_AN_BH_1_OGRANGE = 598;
	public static final short MANH_AN_BH_2_OGRANGE = 602;
	public static final short MANH_AN_BH_3_OGRANGE = 606;
	public static final short MANH_AN_BH_4_OGRANGE = 610;
	public static final short MANH_AN_BH_5_OGRANGE = 614;
	public static final short MANH_AN_BH_6_OGRANGE = 618;
	/////
	public static final short MANH_AN_CT_1_WHITE = 490;
	public static final short MANH_AN_CT_2_WHITE = 491;
	public static final short MANH_AN_CT_3_WHITE = 492;
	public static final short MANH_AN_CT_4_WHITE = 493;
	public static final short MANH_AN_CT_5_WHITE = 494;
	public static final short MANH_AN_CT_6_WHITE = 495;
	
	public static final short MANH_AN_CT_1_BLUE = 619;
	public static final short MANH_AN_CT_2_BLUE = 623;
	public static final short MANH_AN_CT_3_BLUE = 627;
	public static final short MANH_AN_CT_4_BLUE = 631;
	public static final short MANH_AN_CT_5_BLUE = 635;
	public static final short MANH_AN_CT_6_BLUE = 639;
	
	public static final short MANH_AN_CT_1_YELLOW = 620;
	public static final short MANH_AN_CT_2_YELLOW = 624;
	public static final short MANH_AN_CT_3_YELLOW = 628;
	public static final short MANH_AN_CT_4_YELLOW = 632;
	public static final short MANH_AN_CT_5_YELLOW = 636;
	public static final short MANH_AN_CT_6_YELLOW = 640;
	
	public static final short MANH_AN_CT_1_VIOLET = 621;
	public static final short MANH_AN_CT_2_VIOLET = 625;
	public static final short MANH_AN_CT_3_VIOLET = 629;
	public static final short MANH_AN_CT_4_VIOLET = 633;
	public static final short MANH_AN_CT_5_VIOLET = 637;
	public static final short MANH_AN_CT_6_VIOLET = 641;
	
	public static final short MANH_AN_CT_1_OGRANGE = 622;
	public static final short MANH_AN_CT_2_OGRANGE = 626;
	public static final short MANH_AN_CT_3_OGRANGE = 630;
	public static final short MANH_AN_CT_4_OGRANGE = 634;
	public static final short MANH_AN_CT_5_OGRANGE = 638;
	public static final short MANH_AN_CT_6_OGRANGE = 642;
	
	
	public static final short RUONG_AN_UI = 512;
	public static final short RUONG_BINH_SY = 513;
	public static final short RUONG_HIEU_UY = 514;
	public static final short RUONG_THONG_LINH = 515;
	public static final short RUONG_PHO_TUONG = 516;
	public static final short RUONG_DAI_TUONG = 517;
	
	//event halloween
	public static final short KI_TU_H = 496;
	public static final short KI_TU_A = 497;
	public static final short KI_TU_L = 498;
	public static final short KI_TU_O = 499;
	public static final short KI_TU_W = 500;
	public static final short KI_TU_E = 501;
	public static final short KI_TU_N = 502;
	public static final short KEO_HALLOWEEN = 503;
	public static final short BI_MA = 504;
	
	public static final short PET_BACH_QUY = 505;
	public static final short PET_TIEU_BIEN_BUC = 506;
	public static final short PET_HUYET_MA = 507;
	public static final short PET_BAO_MA_VUONG = 508;
	
	public static final short LAM_CHIEN_GIAP = 509;
	public static final short XICH_CHIEN_GIAP = 510;
	public static final short DAU_BI_NGO = 511;
	public static final short LENH_BAI_NGU_HANH = 518;
	
	public static final short TRIEU_HON_PHU = 532;
	
	public static final short NOEL_NAM = 713;
	public static final short NOEL_NU = 714;
	public static final short KEO_GAY = 715;
	
	public static final short QUE_KEM = 706;
	public static final short HOP_QUA_GIANG_SINH = 707;
	public static final short HOA_GIANG_SINH = 708;
	public static final short KI_TU_GS_N = 709;
	public static final short KI_TU_GS_O = 710;
	public static final short KI_TU_GS_E = 711;
	public static final short KI_TU_GS_L = 712;
	public static final short BANH_GS = 716;
	public static final short CHOCOLATE_GS = 717;
	public static final short HOPQUA_HOA_GS = 718;
	
	public static final short DAY_RUY_BANG = 1161;

	public static final short TIEU_TUYET_LONG = 719;
	
	public static final short DA_CHUYEN_HOA_1 = 720;
	public static final short DA_CHUYEN_HOA_2 = 721;
	public static final short DA_CHUYEN_HOA_3 = 722;
	
	public static final short LUA_NGU_SAC = 728;
	public static final short DA_MEM_NGU_SAC = 729;
	public static final short CHI_NGU_SAC = 730;
	public static final short KIM_KHAU_NGU_SAC = 731;
	public static final short LONG_THU_NGU_SAC = 732;
	public static final short THUOC_NHUOM_TONG_HOP = 733;
	
	public static final short THUOC_NHUOM_WHITE = 734;
	public static final short THUOC_NHUOM_BLUE = 735;
	public static final short THUOC_NHUOM_YELLOW = 736;
	public static final short THUOC_NHUOM_VIOLET = 737;
	public static final short THUOC_NHUOM_ORANGE = 738;	
	public static final short TO_LUA_WHITE = 739;
	public static final short TO_LUA_BLUE = 740;
	public static final short TO_LUA_YELLOW = 741;
	public static final short TO_LUA_VIOLET = 742;
	public static final short TO_LUA_ORANGE = 743;
	public static final short CHI_WHITE = 744;
	public static final short CHI_BLUE = 745;
	public static final short CHI_YELLOW = 746;
	public static final short CHI_VIOLET = 747;
	public static final short CHI_ORANGE = 748;
	public static final short DA_MEM_WHITE = 749;
	public static final short DA_MEM_BLUE = 750;
	public static final short DA_MEM_YELLOW = 751;
	public static final short DA_MEM_VIOLET = 752;
	public static final short DA_MEM_ORANGE = 753;
	public static final short KIM_KHAU_WHITE = 754;
	public static final short KIM_KHAU_BLUE = 755;
	public static final short KIM_KHAU_YELLOW = 756;
	public static final short KIM_KHAU_VIOLET = 757;
	public static final short KIM_KHAU_ORANGE = 758;
	public static final short LONG_THU_WHITE = 759;
	public static final short LONG_THU_BLUE = 760;
	public static final short LONG_THU_YELLOW = 761;
	public static final short LONG_THU_VIOLET = 762;
	public static final short LONG_THU_ORANGE = 763;

	public static final short PHI_PHONG = 764;
	public static final short PHI_PHONG_DEN_1 = 764;
	public static final short PHI_PHONG_LAM_1 = 767;
	public static final short PHI_PHONG_VANG_1 = 770;
	public static final short PHI_PHONG_DO_1 = 773;
	public static final short PHI_PHONG_LUC_1 = 776;
	
	public static final short QUA_VANG = 779;
	public static final short QUA_TIM = 780;
	public static final short QUA_CAM = 781;
	
	public static final short PET_CUU_VI_HO = 782;
	public static final short PET_HOA_TUOC = 783;
	
	public static final short BAO_LI_XI = 784;
	public static final short THOI_TRANG_SOI = 785;
	
	public static final short PET_MOI = 786;
	
	public static final short RUONG_LUC_BAO = 787;
	
	public static final short HOA_HONG=788;
	
	public static final short THUC_AN_CAO_CAP = 789;
	public static final short DAY_THUNG = 790;
	public static final short PET_DOI_1 = 791;
	public static final short PET_DOI_2 = 792;
	public static final short PET_DOI_3 = 793;
	public static final short PET_HO_1 = 794;
	public static final short PET_HO_2 = 795;
	public static final short PET_HO_3 = 796;
	public static final short THUC_AN_TRUNG_CAP = 797;
	public static final short THUC_AN_SO_CAP = 798;
	public static final short THUC_AN_THAO_DUOC = 799;
	public static final short THUC_AN_CON_TRUNG = 800;
	public static final short THUC_AN_THIT = 801;
	
	public static final short THIEN_TINH_KHOANG = 802;
	public static final short VINH_CUU_THACH = 803;
	public static final short LONG_THACH = 804;
	public static final short HUYEN_THIEC = 805;
	public static final short MANH_BAN_DO_1 = 806;
	public static final short MANH_BAN_DO_2 = 807;
	public static final short MANH_BAN_DO_3 = 808;
	public static final short MANH_BAN_DO_4 = 809;
	public static final short PHAP_BAO_DAO = 810;
	public static final short PHAP_BAO_DAO_CHUA_GIAM_DINH = 811;
	public static final short NGOC_LUC_BAO = 812;
	public static final short TIEN_DUOC_LOAI_1 = 813;
	public static final short TIEN_DUOC_LOAI_2 = 814;
	public static final short TIEN_DUOC_LOAI_3 = 815;
	
	public static final short NGAN_BAI_STLD = 816;
	public static final short KIM_BAI_STLD = 817;
	public static final short RUONG_TRANG_BI = 818;
	public static final short CHIA_KHOA_BAC = 819;
	public static final short CHIA_KHOA_VANG = 820;
	
	public static final short BONG_BAC = 821;
	public static final short BONG_VANG = 822;
	public static final short BONG_DONG = 823;
	public static final short TUI_QUA_WC = 824;
	public static final short PHIPHONG_WC = 825;
	public static final short BUA_QUAY_LAI = 826;
	public static final short TUI_HANH_TRANG = 827;
	
	public static final short DAO_THOI_TRANG_1 = 828;
	public static final short KIEM_NU_THOI_TRANG_1 = 829;
	public static final short BONG_THOI_TRANG_1 = 830;
	public static final short KIEM_NAM_THOI_TRANG_1 = 831;
	public static final short PHI_DAO_THOI_TRANG_1 = 832;
	
	public static final short TRIEU_HOI_LENH = 833;
	public static final short RUONG_AN_MAY = 834;
	public static final short THIEN_LY_MA = 835;
	
	public static final short CLAN_BOOK_SKILL_SM = 836;
	public static final short CLAN_BOOK_SKILL_TP = 837;
	public static final short CLAN_BOOK_SKILL_SK = 838;
	public static final short CLAN_BOOK_SKILL_CX = 839;
	public static final short CLAN_BOOK_SKILL_LK = 840;
	public static final short CLAN_BOOK_SKILL_NT = 841;
	
	public static final short RUONG_THACH_DAU = 842;
	public static final short THU_CHUC_NU = 843;
	public static final short KHOA_VAN_NANG = 844;
	public static final short BUA_BAO_HO_PET = 845;// tran thu huyen hoa dan
	public static final short LENH_BAI_DOI_TIEU = 882;
	public static final short LENH_BAI_DOI_TIEU_CAO_CAP = 883;
	public static final short LENH_BAI_VAN_TIEU = 884;// them luot van tieu
	
	//book skill pet 
	public static final short HUYET_THUY_CHU = 846;
	public static final short XUYEN_Y_CHU = 847;
	public static final short MINH_HOA_CHU = 848;
	public static final short DOC_THICH_CHU = 849;
	public static final short CUONG_PHONG_CHU = 850;
	public static final short SO_CAP_LINH_DONG = 851;
	public static final short TRUNG_CAP_LINH_DONG = 852;
	public static final short CAO_CAP_LINH_DONG = 853;
	public static final short SO_CAP_HOANG_MANG = 854;
	public static final short TRUNG_CAP_HOANG_MANG = 855;
	public static final short CAO_CAP_HOANG_MANG = 856;
	public static final short THUAN_ANH = 857;
	public static final short THAN_HUU = 858;
	public static final short PHU_THAN = 859;
	public static final short TIEN_KHI = 860;
	public static final short DAI_TRI_NHUOC_NHU = 861;
	public static final short SO_CAP_PHAN_KICK = 862;
	public static final short TRUNG_CAP_PHAN_KICK = 863;
	public static final short CAO_CAP_PHAN_KICK = 864;
	public static final short SO_CAP_PHAN_CHAN = 865;
	public static final short TRUNG_CAP_PHAN_CHAN = 866;
	public static final short CAO_CAP_PHAN_CHAN = 867;
	public static final short LIEN_KICH = 868;
	public static final short CUONG_TRANG = 869;
	public static final short CUONG_THAN = 870;
	public static final short SO_CAP_HU_NHUOC = 871;
	public static final short TRUNG_CAP_HU_NHUOC = 872;
	public static final short CAO_CAP_HU_NHUOC = 873;
	public static final short NGUNG_THAN = 874;
	public static final short VAT_NGA = 875;
	public static final short NGUNG_BANG = 876;
	public static final short PHAN_DIEM = 877;
	public static final short TU_DOC = 878;
	public static final short KIM_CANG = 879;
	public static final short PHONG_LOI = 880;
	public static final short PHI_HUYET = 881;
	
	public static final short LINH_THU_DAN_KIM = 885;
	public static final short LINH_THU_DAN_HOA = 886;
	public static final short LINH_THU_DAN_THUY = 887;
	public static final short LINH_THU_DAN_THO = 888;
	public static final short LINH_THU_DAN_MOC = 889;

	public static final short TIEU_XA_LENH_X2 = 890;
	public static final short TIEU_XA_LENH_X3 = 891;
	public static final short HP_NGUA_VAN_TIEU = 892;
	public static final short RUONG_VAN_TIEU = 899;
	
	public static final short TRIEU_TAP_LENH = 900;
	public static final short LE_BAO_LANH_THO = 901;
	
	//item set dinh quoc
	public static final short AO_DINH_QUOC = 902;
	public static final short NON_DINH_QUOC = 903;
	public static final short DAI_DINH_QUOC = 904;
	public static final short GIAY_DINH_QUOC = 905;
	public static final short GANG_DINH_QUOC = 906;
	
	public static final short BI_NGO_CHIEN_TRUONG = 907;
	
	public static final short NHAN_HOA_HALLOWEEN = 908;
	public static final short NHAN_MOC_HALLOWEEN = 909;
	public static final short RUONG_MA_QUAI = 910;
	public static final short CHIA_MA_QUAI = 911;
	
	// nguyen lieu ghep do set
	public static final short HUYEN_VIEM_THIET = 912;
	public static final short LINH_THACH = 913;
	public static final short DIA_LONG_BI = 914;
	public static final short THIEN_LONG_BI = 915;
	public static final short HUYEN_TINH_CAP1 = 916;
	public static final short CT_AO_DQ = 917;
	public static final short CT_NON_DQ = 918;
	public static final short CT_DAI_DQ = 919;
	public static final short CT_GIAY_DQ = 920;
	public static final short CT_GANG_DQ = 921;
	public static final short CT_AO_AB = 922;
	public static final short CT_DAYCHUYEN_AB = 923;
	public static final short CT_NGOCBOI_AB = 924;
	public static final short CT_NHANTRAI_AB = 925;
	public static final short CT_NHANPHAI_AB = 926;
	public static final short CT_AO_TA = 927;
	public static final short CT_NHANTRAI_TA = 928;
	public static final short CT_NHANPHAI_TA = 929;
	public static final short CT_GANG_TA = 930;
	public static final short CT_GIAY_TA = 931;
	public static final short NGU_HANH_KHOANG = 997;
	public static final short THEP_TINH_LUYEN = 998;
	public static final short DONG_TINH_LUYEN = 999;
	public static final short AM_THACH = 1000;
	public static final short DUONG_THACH = 1001;
	public static final short HUYEN_TINH_CAP2 = 1002;
	public static final short HUYEN_TINH_CAP3 = 1003;
	public static final short HUYEN_TINH_CAP4 = 1004;
	public static final short HUYEN_TINH_CAP5 = 1005;
	public static final short RUONG_CUOP_TIEU = 1076;
	public static final short BUA_BAO_HO_LUC_BAO = 1077;
	public static final short ITEM_CHAM_HOI = 1078;
	public static final short DA_TINH_LUYEN = 1079;
	
	public static final short AO_AN_BANG = 1006;
	public static final short DAYCHUYEN_AN_BANG = 1007;
	public static final short NGOCBOI_AN_BANG = 1008;
	public static final short NHANTRAI_AN_BANG = 1009;
	public static final short NHANPHAI_AN_BANG = 1010;
	
	public static final short AO_NGUYET_ANH = 1041;
	public static final short NHANTRAI_NGUYET_ANH = 1042;
	public static final short NHANPHAI_NGUYET_ANH = 1043;
	public static final short GIAY_NGUYET_ANH = 1044;
	public static final short GANG_NGUYET_ANH = 1045;
	
	public static final short TUI_QUA_MAY_MAN = 1080;
	public static final short TUI_QUA_HANH_PHUC = 1081;
	public static final short TUI_QUA_AN_LANH = 1082;
	public static final short TUAN_LOC = 1083;
	
	public static final short DAO_THOI_TRANG_2 = 1084;
	public static final short KIEM_NU_THOI_TRANG_2 = 1085;
	public static final short BONG_THOI_TRANG_2 = 1086;
	public static final short KIEM_NAM_THOI_TRANG_2 = 1087;
	public static final short PHI_DAO_THOI_TRANG_2 = 1088;
	
	public static final short NGO_KHONG_NAM = 1112;
	public static final short NGO_KHONG_NU = 1113;
	public static final short TRU_BAT_GIOI = 1114;
	public static final short DUONG_TANG = 1115;
	
	
	public static final short CAY_NEU = 1116;
	public static final short GANG_TRAI_EVT = 1117;
	public static final short GANG_PHAI_EVT = 1118;
	public static final short GIAY_TRAI_EVT = 1119;
	public static final short GIAY_PHAI_EVT = 1120;
	public static final short GIAP_EVT = 1121;
	public static final short VONG_KIM_CO = 1122;
	public static final short TIEN_DAN_TET = 1123;
	public static final short BANH_CHUNG = 1124;
	public static final short BANH_DAY = 1125;
	public static final short LB_TRU_BAT_GIOI = 1126;
	public static final short PHIEU_CONG_DUC = 1127;
	public static final short NGAN_PHIEU = 1128;
	public static final short BINH_HO_LO = 1129;
	
	public static final short COM_NEP = 1130;
	public static final short NGA_VOI = 1131;
	public static final short CUA_GA = 1132;
	public static final short MAO_NGUA = 1133;
	
	public static final short UY_THAC_LENH = 1134;
	public static final short UY_THAC_LENH_CAO_CAP = 1135;
	
	public static final short TUI_NHAT_NGOC = 1136;
	public static final short HOANG_NGOC = 1137;
	public static final short HONG_NGOC = 1138;
	public static final short LAM_NGOC = 1139;
	public static final short LUC_NGOC = 1140;
	public static final short KIM_CUONG_NGOC = 1141;
	public static final short BAN_CO_PHU = 1142;
	public static final short BACH_MA = 1144;
	public static final short TIEN_HAC = 1143;
	public static final short HOA_KY_LAN = 1145;
	public static final short THUY_KY_LAN = 1146;
	public static final short SOI_XAM = 1147;
	public static final short HEO_RUNG = 1149;
	public static final short NGU_TINH_BUA = 1148;
	
	public static final short MANH_BAN_DO_KHO_BAU_1 = 1150;
	public static final short MANH_BAN_DO_KHO_BAU_2 = 1151;
	public static final short MANH_BAN_DO_KHO_BAU_3 = 1152;
	public static final short BAN_DO_KHO_BAU = 1153;
	
	public static final short TRUNG_TIEN_HAC = 1154;
	public static final short TRUNG_THUY_KY_LAN = 1155;
	public static final short TRUNG_HOA_KY_LAN = 1156;
	public static final short TRUNG_HEO_RUNG = 1157;
	public static final short TRUNG_SOI = 1158;
	
	public static final short AO_TIEU_LONG_NU = 1159;
	public static final short AO_DUONG_QUA = 1160;
	
	public static final short AO_DAI_NU = 1168;
	public static final short AO_DAI_NAM = 1169;
	public static final short DANH_HIEU = 1170;
	
	public static final short HOP_QUA_GIANG_SINH_VUI_VE = 1162;
	public static final short TUI_QUA_GIANG_SINH_AM_AP = 1163;
	
	public static final short THE_MO_RONG_RUONG_DO = 1164;
	public static final short PET_CHUOT_TUYET = 1165;
	public static final short TRUNG_GIANG_SINH_CAM = 1166;
	public static final short TRUNG_GIANG_SINH_XANH = 1167;
	
	public static final short BI_KIP_THIEU_LAM_8X = 1171;
	public static final short BI_KIP_HLB_8X = 1173;
	public static final short BI_KIP_TLV_8X = 1174;
	public static final short BI_KIP_VCD_8X = 1175;
	public static final short BI_KIP_MCC_8X = 1176;
	
	public static final short MANH_BI_KIP_8X_1 = 1177;
	public static final short MANH_BI_KIP_8X_2 = 1178;
	public static final short MANH_BI_KIP_8X_3 = 1179;
	public static final short MANH_BI_KIP_8X_4 = 1180;
	public static final short MANH_BI_KIP_8X_5 = 1181;
	public static final short MANH_BI_KIP_8X_6 = 1182;
	
	
	public static final short HOA_TUYET = 644;
	
//	public static final short LONG_XANH = 962;
//	public static final short VO_TRAI_DO = 963;
//	public static final short DINH_SAT = 964;
//	public static final short HUYET_NHAN = 965;
//	public static final short NANH_SOI = 966;
//	public static final short NGA_VOI = 967;
//	public static final short SUNG_TE = 968;
//	public static final short GO_MUC = 969;
//	public static final short NAM_RUNG = 970;
//	public static final short VUOT_THU = 971;
//	public static final short SAN_HO_DO = 972;
//	public static final short DINH_DONG = 973;
//	public static final short GO_LIM = 974;
//	public static final short VO_SO = 975;
//	public static final short MAT_THU = 976;
//	public static final short LONG_DO = 977;
//	public static final short NANH_HO = 978;
//	public static final short SO_NGUOI = 979;
//	public static final short MAT_ONG = 980;
//	public static final short VONG_MA_NAO = 981;
//	public static final short MAT_QUY = 982;
//	public static final short MAI_RUA = 983;
//	public static final short TAI_GAU = 984;
//	public static final short SO_THU = 985;
//	public static final short DA_TE_TE = 986;
//	public static final short LONG_VANG = 987;
//	public static final short DINH_LUC_BAO = 988;

	public String name="",decript="";
	public short idTemplate=0,iditemUp=-1;
	public byte type=0,color;// 0-áo, 1-quần,....
	public short idPart=-1,idpartLeg=-1,level=1,idIcon,idEff=-1,arrayPart[]={-1,-1,-1,-1};
	public byte gender=0,charClass,cat/*loai item template la loai gi*/;
	public int priceShop=0,durable;
	public int tExpire=0;// thoi gian cho thue
	public boolean cansell,cantrade,canuse,canDrop=false;
	public byte moneyType=0;//0-xu 1-luong
	public static byte SELL_BY_XU=0;
	public static byte SELL_BY_LUONG=1;
	public short[] idManhLucBao = {-1,-1,-1,-1,-1,-1};
	public byte dXYPhiPhong[][]={
		{0},
		{0},
		{0},
		{0},
		{0},
	};
	public byte dxHorse[][]={
			{},
			{},
			{},
			{},
			{},
	};
	public byte dyHorse[][]={
			{},
			{},
			{},
			{},
			{},
	};
	public static short ID_VU_KHI_THOI_TRANG[]={
		DAO_THOI_TRANG_1,BONG_THOI_TRANG_1,KIEM_NU_THOI_TRANG_1 ,KIEM_NAM_THOI_TRANG_1,PHI_DAO_THOI_TRANG_1,
		DAO_THOI_TRANG_2,BONG_THOI_TRANG_2,KIEM_NU_THOI_TRANG_2 ,KIEM_NAM_THOI_TRANG_2,PHI_DAO_THOI_TRANG_2
	};
	public static short ID_VU_KHI_THOI_TRANG_BY_TYPE[][]={
		{DAO_THOI_TRANG_1,BONG_THOI_TRANG_1,KIEM_NU_THOI_TRANG_1 ,KIEM_NAM_THOI_TRANG_1,PHI_DAO_THOI_TRANG_1},
		{DAO_THOI_TRANG_2,BONG_THOI_TRANG_2,KIEM_NU_THOI_TRANG_2 ,KIEM_NAM_THOI_TRANG_2,PHI_DAO_THOI_TRANG_2}
	};
	public Vector<ItemOption>options=new Vector<ItemOption>();
	
	public ItemTemplate() {
	}
	public void setInfo(String name,int id,int type, int idPart
			,int level,int idicon,int gender,int charclass
			,int priceShop,int tExpire,int durable
			,int cat,String decript,
			boolean canUse,boolean cantrade,boolean cansell,
			int moneyType,
			int idPartLeg,String vaLueDefault
	){
		this.name=name;
		this.durable=durable;
		this.idTemplate=(short)id;
		this.type=(byte)type;
		this.idPart=(short)idPart;
		this.idpartLeg=(short)idPartLeg;
		this.level=(short)level;
		this.idIcon=(short)idicon;
		this.charClass=(byte)charclass;
		this.gender=(byte)gender;
		this.priceShop=priceShop;
		this.tExpire=tExpire;
		this.cansell=cansell;
		this.canuse=canUse;
		this.cantrade=cantrade;
		this.decript=decript;
		if(this.decript==null)
			this.decript="";
		this.moneyType=(byte)moneyType;
		this.cat=(byte)cat;
		if(vaLueDefault!=null&&!vaLueDefault.equals("")){
			String data[]=Char.split(vaLueDefault, ",");
			for(int i=0;i<data.length;i++){
				String data1[]=Char.split(data[i], ":");
				ItemOption it=new ItemOption(Integer.parseInt(data1[0]),Integer.parseInt(data1[1]),0);
				if(data1.length > 2){
					it.setValue2(Integer.parseInt(data1[2]));
				}
				if(data1.length>3){
					it.setValue3(Integer.parseInt(data1[3]));
				}
				options.add(it);
			}
		}
	}
	public byte[] getDxHorse(int classId,int idItemThoiTrang){
		if(idItemThoiTrang==509){
			return dxHorse[0];
		}else if(idItemThoiTrang==510){
			return dxHorse[4];
		}else if(idItemThoiTrang==785){
			return dxHorse[0];
		}else if(idItemThoiTrang==893||idItemThoiTrang==894||idItemThoiTrang==895){
			return dxHorse[3];
		}
		return dxHorse[classId];
	}
	public byte[] getDyHorse(int classId,int idItemThoiTrang){
		if(idItemThoiTrang==509){
			return dyHorse[0];
		}else if(idItemThoiTrang==510){
			return dyHorse[4];
		}else if(idItemThoiTrang==785){
			return dyHorse[0];
		}else if(idItemThoiTrang==893||idItemThoiTrang==894||idItemThoiTrang==895){
			return dyHorse[3];
		}
		return dyHorse[classId];
	}
	public byte[] getDxyPhiPhong(int classId,int idItemThoiTrang){
		if(idItemThoiTrang==509){
			return dXYPhiPhong[0];
		}else if(idItemThoiTrang==510){
			return dXYPhiPhong[4];
		}else if(idItemThoiTrang==785){
			return dXYPhiPhong[0];
		}else if(idItemThoiTrang==893||idItemThoiTrang==894||idItemThoiTrang==895){
			return dXYPhiPhong[3];
		}
		return dXYPhiPhong[classId];
	}
	public void setDxyHorse(int classID,String info){
		if(info!=null&&!info.equals("")){
			String data[]=Char.split(info, ":");
			String datax[]=Char.split(data[0], ",");
			String datay[]=Char.split(data[1], ",");
			dxHorse[classID]=new byte[datax.length];
			for(int i=0;i<datax.length;i++){
				dxHorse[classID][i]=Byte.parseByte(datax[i]);
				if(idTemplate==TIEN_HAC){
					if(i%2!=0)
					dxHorse[classID][i]-=2;
				}
			}
			dyHorse[classID]=new byte[datay.length];
			int f=0;
			for(int i=0;i<datay.length;i++){
				dyHorse[classID][i]=Byte.parseByte(datay[i]);
				if(i%2==0)
					f=dyHorse[classID][i];
				if(idTemplate==TIEN_HAC){
					if((i%2!=0&&f<2))
						dyHorse[classID][i]++;
					
				}
			}
		}
	}
	public void setDXYPhiPhong(int classID,String info){
		try {
			if(info.indexOf(":")>0){
				setDxyHorse(classID, info);
			}else{
				String data[]=Char.split(info, ",");
				int size=data.length;
				if(size>104)
					size=104;
				if(size==104){
					dXYPhiPhong[classID]=new byte[size];
					for(int i=0;i<size;i++){
						dXYPhiPhong[classID][i]=Byte.parseByte(data[i]);
						if(classID==2&&i%2!=0)
							dXYPhiPhong[classID][i]++;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void setIdManhLucBao(String info){
		if(info!=null&&!info.equals("")){
			String data[]=Char.split(info, ",");
			idManhLucBao=new short[data.length];
			for(int i=0;i<data.length;i++){
				idManhLucBao[i]=Short.parseShort(data[i]);
			}
		}
	}
	public boolean isItem(){
		return cat==Actor.CAT_ITEM;
	}
	public boolean isBanhBaoNhanThit(){
		return idTemplate==408;
	}
	public boolean isLenhBaiGiaTocCapDo(){
		return idTemplate==150;
	}
	public boolean isWeapone(){
		return type>3&&type<=8;
	}
	public boolean isPotion(){
		return cat==Actor.CAT_POTION;
	}
	public boolean isMaterial(){
		return cat==Actor.CAT_MATERIAL;
	}
	public boolean canSell(){
		return cansell;
	}
	public boolean canTrade(){
		return cantrade;
	}
	public boolean canUse(){
		return canuse;
	}
	public boolean isSellLuong(){
		return moneyType==1;
	}
	public int getMoneyBuy(){
		return priceShop;
	}
	public boolean isItemQuest(){
		return type==16||cat==Actor.CAT_ITEM_QUEST;
	}
	public boolean isBookSkill(){
		return type==19;
	}
	public boolean isBuaVeLang(){
		return type == 22;
	}
	public boolean canDrop(){
		return canDrop;
	}
	public boolean isItemNhomDame() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 4 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 11 ;
	}
	public boolean isItemThoiTrangVuKhi(){
		return type==Item.TYPE_THOI_TRANG_VU_KHI;
	}
	public boolean isItemNhomTrangBi() {
		return (Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type < 4) || Map.All_ITEM_TEMPLATE.get(idTemplate).type == 12 ;
	}
	public boolean isItemDoPho(){
		return type == Item.TYPE_CT_GHEP_DO;
	}
	public boolean isManhLucBao(){
		return type == Item.TYPE_MANH_LUC_BAO;
	}
	public boolean isTocMoi(){
		return false;//idTemplate>=1089&&idTemplate<=1111;
	}
	public static boolean isTocMoi(int idPartHead){
		return idPartHead>=395&&idPartHead<=454;
	}
//	public static short idManhAn(short loaiManhAn){
//		if(Map.r.nextInt(100) < 5 )
//			return (short)(Util5L.getRandomMinMax(476, 477)+(Map.r.nextInt(4)*6));
//		return (short) (loaiManhAn+(Map.r.nextInt(4)*6));
//	}
	public static short ID_MANH_AN_TRANG_ROT[][]={
		{MANH_AN_HV_1_WHITE,MANH_AN_HV_2_WHITE,MANH_AN_HV_3_WHITE,MANH_AN_HV_6_WHITE},
		{MANH_AN_TL_1_WHITE,MANH_AN_TL_2_WHITE,MANH_AN_TL_3_WHITE,MANH_AN_TL_6_WHITE},
		{MANH_AN_BH_1_WHITE,MANH_AN_BH_2_WHITE,MANH_AN_BH_3_WHITE,MANH_AN_BH_6_WHITE},
		{MANH_AN_CT_1_WHITE,MANH_AN_CT_2_WHITE,MANH_AN_CT_3_WHITE,MANH_AN_CT_6_WHITE},
	};
	/*public static boolean isManh_HV_White(int id){
		return id>=MANH_AN_HV_1_WHITE&&id<MANH_AN_HV_6_WHITE;
	}
	public static boolean isManh_HV_Blue(int id){
		return id>=MANH_AN_HV_1_BLUE&&id<MANH_AN_HV_6_BLUE;
	}
	public static boolean isManh_HV_Yellow(int id){
		return id>=MANH_AN_HV_1_YELLOW&&id<MANH_AN_HV_6_YELLOW;
	}
	public static boolean isManh_HV_Violet(int id){
		return id>=MANH_AN_HV_1_VIOLET&&id<MANH_AN_HV_6_VIOLET;
	}
	public static boolean isManh_HV_Ogrange(int id){
		return id>=MANH_AN_HV_1_OGRANGE&&id<MANH_AN_HV_6_OGRANGE;
	}
	
	public static boolean isManh_TL_White(int id){
		return id>=MANH_AN_TL_1_WHITE&&id<MANH_AN_TL_6_WHITE;
	}
	public static boolean isManh_TL_Blue(int id){
		return id>=MANH_AN_TL_1_BLUE&&id<MANH_AN_TL_6_BLUE;
	}
	public static boolean isManh_TL_Yellow(int id){
		return id>=MANH_AN_TL_1_YELLOW&&id<MANH_AN_TL_6_YELLOW;
	}
	public static boolean isManh_TL_Violet(int id){
		return id>=MANH_AN_TL_1_VIOLET&&id<MANH_AN_TL_6_VIOLET;
	}
	public static boolean isManh_TL_Ogrange(int id){
		return id>=MANH_AN_TL_1_OGRANGE&&id<MANH_AN_TL_6_OGRANGE;
	}
	
	public static boolean isManh_CT_White(int id){
		return id>=MANH_AN_CT_1_WHITE&&id<MANH_AN_CT_6_WHITE;
	}
	public static boolean isManh_CT_Blue(int id){
		return id>=MANH_AN_CT_1_BLUE&&id<MANH_AN_CT_6_BLUE;
	}
	public static boolean isManh_CT_Yellow(int id){
		return id>=MANH_AN_CT_1_YELLOW&&id<MANH_AN_CT_6_YELLOW;
	}
	public static boolean isManh_CT_Violet(int id){
		return id>=MANH_AN_CT_1_VIOLET&&id<MANH_AN_CT_6_VIOLET;
	}
	public static boolean isManh_CT_Ogrange(int id){
		return id>=MANH_AN_CT_1_OGRANGE&&id<MANH_AN_CT_6_OGRANGE;
	}
	
	public static boolean isManh_BH_White(int id){
		return id>=MANH_AN_BH_1_WHITE&&id<MANH_AN_BH_6_WHITE;
	}
	public static boolean isManh_BH_Blue(int id){
		return id>=MANH_AN_BH_1_BLUE&&id<MANH_AN_BH_6_BLUE;
	}
	public static boolean isManh_BH_Yellow(int id){
		return id>=MANH_AN_BH_1_YELLOW&&id<MANH_AN_BH_6_YELLOW;
	}
	public static boolean isManh_BH_Violet(int id){
		return id>=MANH_AN_BH_1_VIOLET&&id<MANH_AN_BH_6_VIOLET;
	}
	public static boolean isManh_BH_Ogrange(int id){
		return id>=MANH_AN_BH_1_OGRANGE&&id<MANH_AN_BH_6_OGRANGE;
	}*/
	
	
	public static void RoiManhAn(LiveActor actor,short loaiManhAn) {
		if(true)
			return;
		int type[]={0,1,2,3};
		int pc[] ={100,40,250,250};
		int index=Util5L.getIndexRandom(pc);
		int idManhAn = -1;
		if(Map.r.nextInt(100) < 5 )
			idManhAn = /*Util5L.getRandomMinMax(476, 477)*/(Map.r.nextInt(100) < 50 ? MANH_AN_HV_5_WHITE : MANH_AN_HV_6_WHITE) +(type[index]*6);
		else
			idManhAn = loaiManhAn+(type[index]*6);
		ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(/*idManhAn(loaiManhAn)*/(short)idManhAn);
		Item it = new Item(itemtemplate);
		if (it != null) {
			it.x = actor.x + Map.r.nextInt(10);
			it.y = actor.y + Map.r.nextInt(10);	
			if (actor.map.addItemDrop(it,actor)) {
//				actor.sendMessage(Char.writeActorPos((Char) actor, it));
//				actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
				actor.addItemAutoGet(it);
			}
		}
	}
	public void setArrayPart(String info) {
		String data[]=Char.split(info, ",");
		arrayPart=new short[data.length];
		for(int i=0;i<data.length;i++){
			arrayPart[i]=Short.parseShort(data[i]);
		}
	}
	public static short ID_MANH_AN[][][]={
		{
			{MANH_AN_HV_1_WHITE,MANH_AN_HV_2_WHITE,MANH_AN_HV_3_WHITE,MANH_AN_HV_4_WHITE,MANH_AN_HV_5_WHITE,MANH_AN_HV_6_WHITE},
			{MANH_AN_HV_1_BLUE,MANH_AN_HV_2_BLUE,MANH_AN_HV_3_BLUE,MANH_AN_HV_4_BLUE,MANH_AN_HV_5_BLUE,MANH_AN_HV_6_BLUE},
			{MANH_AN_HV_1_YELLOW,MANH_AN_HV_2_YELLOW,MANH_AN_HV_3_YELLOW,MANH_AN_HV_4_YELLOW,MANH_AN_HV_5_YELLOW,MANH_AN_HV_6_YELLOW},
			{MANH_AN_HV_1_VIOLET,MANH_AN_HV_2_VIOLET,MANH_AN_HV_3_VIOLET,MANH_AN_HV_4_VIOLET,MANH_AN_HV_5_VIOLET,MANH_AN_HV_6_VIOLET},
			{MANH_AN_HV_1_OGRANGE,MANH_AN_HV_2_OGRANGE,MANH_AN_HV_3_OGRANGE,MANH_AN_HV_4_OGRANGE,MANH_AN_HV_5_OGRANGE,MANH_AN_HV_6_OGRANGE},
		},
		{
			{MANH_AN_TL_1_WHITE,MANH_AN_TL_2_WHITE,MANH_AN_TL_3_WHITE,MANH_AN_TL_4_WHITE,MANH_AN_TL_5_WHITE,MANH_AN_TL_6_WHITE},
			{MANH_AN_TL_1_BLUE,MANH_AN_TL_2_BLUE,MANH_AN_TL_3_BLUE,MANH_AN_TL_4_BLUE,MANH_AN_TL_5_BLUE,MANH_AN_TL_6_BLUE},
			{MANH_AN_TL_1_YELLOW,MANH_AN_TL_2_YELLOW,MANH_AN_TL_3_YELLOW,MANH_AN_TL_4_YELLOW,MANH_AN_TL_5_YELLOW,MANH_AN_TL_6_YELLOW},
			{MANH_AN_TL_1_VIOLET,MANH_AN_TL_2_VIOLET,MANH_AN_TL_3_VIOLET,MANH_AN_TL_4_VIOLET,MANH_AN_TL_5_VIOLET,MANH_AN_TL_6_VIOLET},
			{MANH_AN_TL_1_OGRANGE,MANH_AN_TL_2_OGRANGE,MANH_AN_TL_3_OGRANGE,MANH_AN_TL_4_OGRANGE,MANH_AN_TL_5_OGRANGE,MANH_AN_TL_6_OGRANGE},
			
		},
		{
			{MANH_AN_BH_1_WHITE,MANH_AN_BH_2_WHITE,MANH_AN_BH_3_WHITE,MANH_AN_BH_4_WHITE,MANH_AN_BH_5_WHITE,MANH_AN_BH_6_WHITE},
			{MANH_AN_BH_1_BLUE,MANH_AN_BH_2_BLUE,MANH_AN_BH_3_BLUE,MANH_AN_BH_4_BLUE,MANH_AN_BH_5_BLUE,MANH_AN_BH_6_BLUE},
			{MANH_AN_BH_1_YELLOW,MANH_AN_BH_2_YELLOW,MANH_AN_BH_3_YELLOW,MANH_AN_BH_4_YELLOW,MANH_AN_BH_5_YELLOW,MANH_AN_BH_6_YELLOW},
			{MANH_AN_BH_1_VIOLET,MANH_AN_BH_2_VIOLET,MANH_AN_BH_3_VIOLET,MANH_AN_BH_4_VIOLET,MANH_AN_BH_5_VIOLET,MANH_AN_BH_6_VIOLET},
			{MANH_AN_BH_1_OGRANGE,MANH_AN_BH_2_OGRANGE,MANH_AN_BH_3_OGRANGE,MANH_AN_BH_4_OGRANGE,MANH_AN_BH_5_OGRANGE,MANH_AN_BH_6_OGRANGE},
			
		},
		{
			{MANH_AN_CT_1_WHITE,MANH_AN_CT_2_WHITE,MANH_AN_CT_3_WHITE,MANH_AN_CT_4_WHITE,MANH_AN_CT_5_WHITE,MANH_AN_CT_6_WHITE},
			{MANH_AN_CT_1_BLUE,MANH_AN_CT_2_BLUE,MANH_AN_CT_3_BLUE,MANH_AN_CT_4_BLUE,MANH_AN_CT_5_BLUE,MANH_AN_CT_6_BLUE},
			{MANH_AN_CT_1_YELLOW,MANH_AN_CT_2_YELLOW,MANH_AN_CT_3_YELLOW,MANH_AN_CT_4_YELLOW,MANH_AN_CT_5_YELLOW,MANH_AN_CT_6_YELLOW},
			{MANH_AN_CT_1_VIOLET,MANH_AN_CT_2_VIOLET,MANH_AN_CT_3_VIOLET,MANH_AN_CT_4_VIOLET,MANH_AN_CT_5_VIOLET,MANH_AN_CT_6_VIOLET},
			{MANH_AN_CT_1_OGRANGE,MANH_AN_CT_2_OGRANGE,MANH_AN_CT_3_OGRANGE,MANH_AN_CT_4_OGRANGE,MANH_AN_CT_5_OGRANGE,MANH_AN_CT_6_OGRANGE},
			
		},
		
	};
	public static short[] getIdManhAn(byte typeAn,int color){
		/*short[] listManhAn = null;
		if(typeAn == 0){ // hv
			if(color==0)
				listManhAn = new short[]{MANH_AN_HV_1_WHITE,MANH_AN_HV_2_WHITE,MANH_AN_HV_3_WHITE,MANH_AN_HV_4_WHITE,MANH_AN_HV_5_WHITE,MANH_AN_HV_6_WHITE};
			else if(color==1){
				listManhAn = new short[]{MANH_AN_HV_1_BLUE,MANH_AN_HV_2_BLUE,MANH_AN_HV_3_BLUE,MANH_AN_HV_4_BLUE,MANH_AN_HV_5_BLUE,MANH_AN_HV_6_BLUE};
			}else if(color==2){
				listManhAn = new short[]{MANH_AN_HV_1_YELLOW,MANH_AN_HV_2_YELLOW,MANH_AN_HV_3_YELLOW,MANH_AN_HV_4_YELLOW,MANH_AN_HV_5_YELLOW,MANH_AN_HV_6_YELLOW};
			}else if(color==3){
				listManhAn = new short[]{MANH_AN_HV_1_VIOLET,MANH_AN_HV_2_VIOLET,MANH_AN_HV_3_VIOLET,MANH_AN_HV_4_VIOLET,MANH_AN_HV_5_VIOLET,MANH_AN_HV_6_VIOLET};
			}else if(color==4){
				listManhAn = new short[]{MANH_AN_HV_1_OGRANGE,MANH_AN_HV_2_OGRANGE,MANH_AN_HV_3_OGRANGE,MANH_AN_HV_4_OGRANGE,MANH_AN_HV_5_OGRANGE,MANH_AN_HV_6_OGRANGE};
			}
		}else if(typeAn == 1){ // tl
			if(color==0)
				listManhAn = new short[]{MANH_AN_TL_1_WHITE,MANH_AN_TL_2_WHITE,MANH_AN_TL_3_WHITE,MANH_AN_TL_4_WHITE,MANH_AN_TL_5_WHITE,MANH_AN_TL_6_WHITE};
			else if(color==1){
				listManhAn = new short[]{MANH_AN_TL_1_BLUE,MANH_AN_TL_2_BLUE,MANH_AN_TL_3_BLUE,MANH_AN_TL_4_BLUE,MANH_AN_TL_5_BLUE,MANH_AN_TL_6_BLUE};
			}else if(color==2){
				listManhAn = new short[]{MANH_AN_TL_1_YELLOW,MANH_AN_TL_2_YELLOW,MANH_AN_TL_3_YELLOW,MANH_AN_TL_4_YELLOW,MANH_AN_TL_5_YELLOW,MANH_AN_TL_6_YELLOW};
			}else if(color==3){
				listManhAn = new short[]{MANH_AN_TL_1_VIOLET,MANH_AN_TL_2_VIOLET,MANH_AN_TL_3_VIOLET,MANH_AN_TL_4_VIOLET,MANH_AN_TL_5_VIOLET,MANH_AN_TL_6_VIOLET};
			}else if(color==4){
				listManhAn = new short[]{MANH_AN_TL_1_OGRANGE,MANH_AN_TL_2_OGRANGE,MANH_AN_TL_3_OGRANGE,MANH_AN_TL_4_OGRANGE,MANH_AN_TL_5_OGRANGE,MANH_AN_TL_6_OGRANGE};
			}
		}else if(typeAn == 2){ // bh
			if(color==0)
				listManhAn = new short[]{MANH_AN_BH_1_WHITE,MANH_AN_BH_2_WHITE,MANH_AN_BH_3_WHITE,MANH_AN_BH_4_WHITE,MANH_AN_BH_5_WHITE,MANH_AN_BH_6_WHITE};
			else if(color==1){
				listManhAn = new short[]{MANH_AN_BH_1_BLUE,MANH_AN_BH_2_BLUE,MANH_AN_BH_3_BLUE,MANH_AN_BH_4_BLUE,MANH_AN_BH_5_BLUE,MANH_AN_BH_6_BLUE};
			}else if(color==2){
				listManhAn = new short[]{MANH_AN_BH_1_YELLOW,MANH_AN_BH_2_YELLOW,MANH_AN_BH_3_YELLOW,MANH_AN_BH_4_YELLOW,MANH_AN_BH_5_YELLOW,MANH_AN_BH_6_YELLOW};
			}else if(color==3){
				listManhAn = new short[]{MANH_AN_BH_1_VIOLET,MANH_AN_BH_2_VIOLET,MANH_AN_BH_3_VIOLET,MANH_AN_BH_4_VIOLET,MANH_AN_BH_5_VIOLET,MANH_AN_BH_6_VIOLET};
			}else if(color==4){
				listManhAn = new short[]{MANH_AN_BH_1_OGRANGE,MANH_AN_BH_2_OGRANGE,MANH_AN_BH_3_OGRANGE,MANH_AN_BH_4_OGRANGE,MANH_AN_BH_5_OGRANGE,MANH_AN_BH_6_OGRANGE};
			}
		}else if(typeAn == 3){ // ct
			if(color==0)
				listManhAn = new short[]{MANH_AN_CT_1_WHITE,MANH_AN_CT_2_WHITE,MANH_AN_CT_3_WHITE,MANH_AN_CT_4_WHITE,MANH_AN_CT_5_WHITE,MANH_AN_CT_6_WHITE};
			else if(color==1){
				listManhAn = new short[]{MANH_AN_CT_1_BLUE,MANH_AN_CT_2_BLUE,MANH_AN_CT_3_BLUE,MANH_AN_CT_4_BLUE,MANH_AN_CT_5_BLUE,MANH_AN_CT_6_BLUE};
			}else if(color==2){
				listManhAn = new short[]{MANH_AN_CT_1_YELLOW,MANH_AN_CT_2_YELLOW,MANH_AN_CT_3_YELLOW,MANH_AN_CT_4_YELLOW,MANH_AN_CT_5_YELLOW,MANH_AN_CT_6_YELLOW};
			}else if(color==3){
				listManhAn = new short[]{MANH_AN_CT_1_VIOLET,MANH_AN_CT_2_VIOLET,MANH_AN_CT_3_VIOLET,MANH_AN_CT_4_VIOLET,MANH_AN_CT_5_VIOLET,MANH_AN_CT_6_VIOLET};
			}else if(color==4){
				listManhAn = new short[]{MANH_AN_CT_1_OGRANGE,MANH_AN_CT_2_OGRANGE,MANH_AN_CT_3_OGRANGE,MANH_AN_CT_4_OGRANGE,MANH_AN_CT_5_OGRANGE,MANH_AN_CT_6_OGRANGE};
			}
		}*/
		return ID_MANH_AN[typeAn][color];
	}
	public boolean isItemLucBao(){
		return idTemplate == AO_DINH_QUOC || idTemplate == NON_DINH_QUOC || idTemplate == DAI_DINH_QUOC || idTemplate == GIAY_DINH_QUOC || idTemplate == GANG_DINH_QUOC
				|| idTemplate == AO_AN_BANG || idTemplate == NHANTRAI_AN_BANG || idTemplate == NHANPHAI_AN_BANG || idTemplate == NGOCBOI_AN_BANG || idTemplate == DAYCHUYEN_AN_BANG
				|| idTemplate == AO_NGUYET_ANH || idTemplate == GIAY_NGUYET_ANH || idTemplate == GANG_NGUYET_ANH || idTemplate == NHANTRAI_NGUYET_ANH || idTemplate == NHANPHAI_NGUYET_ANH;
	}
//	public static short[] nglCaiTaoPP_Luc = {991,988,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,THEP_TINH_LUYEN};
//	public static short[] nglCaiTaoPP_Do = {THIEN_LONG_BI,991,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,THEP_TINH_LUYEN};
//	public static short[] nglCaiTaoPP_Vang = {AM_THACH,873,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,THEP_TINH_LUYEN};
//	public static short[] nglCaiTaoPP_Lam = {DUONG_THACH,972,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,DONG_TINH_LUYEN};
//	public static short[] nglCaiTaoPP_Den = {LINH_THACH,979,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,DONG_TINH_LUYEN};
//	public static short[][] nglCaiTaoPP = {
//		{LINH_THACH,979,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,DONG_TINH_LUYEN},
//		{DUONG_THACH,972,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,DONG_TINH_LUYEN},
//		{AM_THACH,873,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,THEP_TINH_LUYEN},
//		{THIEN_LONG_BI,991,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,THEP_TINH_LUYEN},
//		{991,988,HUYEN_VIEM_THIET,KIM_KHAU_NGU_SAC,997,THEP_TINH_LUYEN}
//	};
	public static short[][] nglCTPP = {
		{THIEN_LONG_BI,DIA_LONG_BI},
		{HUYEN_VIEM_THIET,LINH_THACH,NGU_HANH_KHOANG},
		{AM_THACH,DUONG_THACH},
		{KIM_KHAU_NGU_SAC,CHI_NGU_SAC,LONG_THU_NGU_SAC,LUA_NGU_SAC,DA_MEM_NGU_SAC,THUOC_NHUOM_TONG_HOP},
		{962,963,964,965,966,967,968,969,970,971,972,973,974,975,976,977,978,979},
		{980,981,982,983,984,985,986,987,988,989,990,991,992,993,994,995,996}
	};
	public static short ID_BOOK_SKILL[][]={
		{157,162,167,172,177},//10
		{158,160,163,165,168,169,173,175,178,179},//20
		{161,166,170,174,180},//30
		{159,164,171,176,181},//40
		{412,413,414,415,416},//50
		{723,724,725,726,727},//60
	};
}
