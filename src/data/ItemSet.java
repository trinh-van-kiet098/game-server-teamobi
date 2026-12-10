package data;

public class ItemSet {
	public static byte AO = 0;
	public static byte NON = 1,HANG_LIEN = 1,NHANTA1 = 1;
	public static byte DAI = 2,NGOC_BOI = 2,NHANTA2 = 2;
	public static byte GIAY = 3,NHAN_AB1 = 3;
	public static byte GANG = 4,NHAN_AB2 = 4;
	public static byte SET_DINH_QUOC = 0;
	public static byte SET_AN_BANG = 1;
	public static byte SET_NGUYET_ANH = 2;
	public static String NAME_ITEM_SET_BY_MENU_CRAFT[][] = {
		{"Định Quốc Thanh Sa Trường Sam","Định Quốc Thanh Sa Phát Quán","Định Quốc Ngân Tằm Yêu Đái","Định Quốc Xích Nhuyễn Ngoa","Định Quốc Tử Đằng Hộ Uyển"},
		{"An Bang Xích Yết Mật Trang","An Bang Cúc Hoa Giới Chỉ","An Bang Kê Huyết Giới Chỉ","An Bang Băng Tinh Hạng Liên","An Bang Điền Ngọc Bội"},
		{"Nguyệt Ảnh U Độc Ám Y","Nguyệt Ảnh Tuyệt Mệnh Chỉ Hoàn","Nguyệt ảnh U Ảo Chỉ Hoàn","Nguyệt Ảnh Song Hoàn Xà Hài","Nguyệt Ảnh Ngân Thềm Hộ Uyển"}
	};
	public static short ID_DO_PHO_CRAFT[][] = {
		{ItemTemplate.CT_AO_DQ,ItemTemplate.CT_NON_DQ,ItemTemplate.CT_DAI_DQ,ItemTemplate.CT_GIAY_DQ,ItemTemplate.CT_GANG_DQ},
		{ItemTemplate.CT_AO_AB,ItemTemplate.CT_NHANTRAI_AB,ItemTemplate.CT_NHANPHAI_AB,ItemTemplate.CT_DAYCHUYEN_AB,ItemTemplate.CT_NGOCBOI_AB},
		{ItemTemplate.CT_AO_TA,ItemTemplate.CT_NHANTRAI_TA,ItemTemplate.CT_NHANPHAI_TA,ItemTemplate.CT_GIAY_TA,ItemTemplate.CT_GANG_TA}
	};
	public static short ID_TEMPLATE_SET[][] = {
		{// set dinh quoc
			ItemTemplate.AO_DINH_QUOC,
			ItemTemplate.NON_DINH_QUOC,
			ItemTemplate.DAI_DINH_QUOC,
			ItemTemplate.GIAY_DINH_QUOC,
			ItemTemplate.GANG_DINH_QUOC
		}
	};
	public static short DO_SET[][][] = {
		{ // set dinh quoc
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_HOA_PC,
				NameOptionItem.KHANG_DOC_PC,
				NameOptionItem.PHAN_DON,
				NameOptionItem.THAN_PHAP,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KICH_HOAT_AO_DQ1,
				NameOptionItem.KICH_HOAT_AO_DQ2,
				NameOptionItem.KICH_HOAT_AO_DQ3,
			},// ao
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_VAT_LY_PC,
				NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.SINH_KHI,
				NameOptionItem.KICH_HOAT_NON_DQ1,
				NameOptionItem.KICH_HOAT_NON_DQ2,
				NameOptionItem.KICH_HOAT_NON_DQ3
			},//non
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_VAT_LY_PC,
				NameOptionItem.KHANG_THUY_PC,
				NameOptionItem.HOI_SINH_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.THAN_PHAP,
				NameOptionItem.KICH_HOAT_DAI_DQ1,
				NameOptionItem.KICH_HOAT_DAI_DQ2
			},//dai
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_THUY_PC,
				NameOptionItem.KHANG_HOA_PC,
				NameOptionItem.NE_TRANH,
				NameOptionItem.SINH_KHI,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KICH_HOAT_GIAY_DQ1,
				NameOptionItem.KICH_HOAT_GIAY_DQ2
			},//giay
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_DOC_PC,
				NameOptionItem.KHANG_THO_PC,
				NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.THAN_PHAP,
				NameOptionItem.KICH_HOAT_GANG_DQ1,
				NameOptionItem.KICH_HOAT_GANG_DQ2
			},//gang
		},
		{
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_THO_PC,
				NameOptionItem.PHONG_THU_CO_BAN_PC,
				NameOptionItem.PHAN_DON,
				NameOptionItem.SUC_MANH,
				NameOptionItem.THAN_PHAP,
				NameOptionItem.KICH_HOAT_AO_AB1,
				NameOptionItem.KICH_HOAT_AO_AB2,
			},//ao
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.LINH_KHI,
				-1,//st he
				NameOptionItem.KHANG_TAT_CA_PC,
				NameOptionItem.KICH_HOAT_DC_AB1,
				NameOptionItem.KICH_HOAT_DC_AB2,
				NameOptionItem.KICH_HOAT_DC_AB3
			},//dc
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.THAN_PHAP,
				-1,
				NameOptionItem.SAT_THUONG_CHI_MANG,
				NameOptionItem.KICH_HOAT_NB_AB1,
				NameOptionItem.KICH_HOAT_NB_AB2,
				NameOptionItem.KICH_HOAT_NB_AB3
			},//nb
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.SINH_KHI,
				-1,
				NameOptionItem.TY_LE_CHI_MANG,
				NameOptionItem.KICH_HOAT_NHANTRAI_AB1,
				NameOptionItem.KICH_HOAT_NHANTRAI_AB2,
			},//nhan 1
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.LINH_KHI,
				-1,
				NameOptionItem.TY_LE_CHI_MANG,
				NameOptionItem.KICH_HOAT_NHANPHAI_AB1,
				NameOptionItem.KICH_HOAT_NHANPHAI_AB2,
			}//nhan 2
		},//set an bang
		{
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.KHANG_HOA_PC,
				NameOptionItem.KHANG_DOC_PC,
				NameOptionItem.TRIET_TIEU_SAT_THUONG,
				NameOptionItem.SINH_KHI,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KICH_HOAT_AO_TA1,
				NameOptionItem.KICH_HOAT_AO_TA2,
			},
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SINH_KHI,
				NameOptionItem.THAN_PHAP,
				-1,
				NameOptionItem.TY_LE_CHI_MANG,
				NameOptionItem.KICH_HOAT_NHANTRAI_TA1,
				NameOptionItem.KICH_HOAT_NHANTRAI_TA2,
				NameOptionItem.KICH_HOAT_NHANTRAI_TA3
			},
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SINH_KHI,
				NameOptionItem.THAN_PHAP,
				-1,
				NameOptionItem.TY_LE_CHI_MANG,
				NameOptionItem.KICH_HOAT_NHANPHAI_TA1,
				NameOptionItem.KICH_HOAT_NHANPHAI_TA2,
				NameOptionItem.KICH_HOAT_NHANPHAI_TA3
			},
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KHANG_THUY_PC,
				NameOptionItem.KHANG_HOA_PC,
				NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,
				NameOptionItem.KICH_HOAT_GIAY_TA1,
				NameOptionItem.KICH_HOAT_GIAY_TA2
			},
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KHANG_THUY_PC,
				NameOptionItem.KHANG_DOC_PC,
				NameOptionItem.SAT_THUONG_CHI_MANG,
				NameOptionItem.KICH_HOAT_GANG_TA1,
				NameOptionItem.KICH_HOAT_GANG_TA2,
			},
			/*{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KHANG_THUY_PC,
				NameOptionItem.KHANG_DOC_PC,
				NameOptionItem.SAT_THUONG_CHI_MANG,
				NameOptionItem.KICH_HOAT_GANG_TA1,
				NameOptionItem.KICH_HOAT_GANG_TA2,
			},
			{
				NameOptionItem.SINH_LUC,
				NameOptionItem.NOI_LUC,
				NameOptionItem.SUC_MANH,
				NameOptionItem.LINH_KHI,
				NameOptionItem.KHANG_THUY_PC,
				NameOptionItem.KHANG_HOA_PC,
				NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,
				NameOptionItem.KICH_HOAT_GIAY_TA1,
				NameOptionItem.KICH_HOAT_GIAY_TA2
			}*/
		}
	};
	
	public static short [][][][][] OPTION_DO_SET = { // set - loai trang bi - option - cap - gia tri min/max
		{
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang hoa
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang doc
				{{530,550},{551,580},{581,630},{631,670},{671,720}},//phan don
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{1000,2000},{2100,3000},{3100,4000},{4100,5000},{5100,6500}},//giam time trung doc
				{{1000,1500},{1600,2000},{2100,2500},{2600,3000},{3100,4000}},//giam st phan don
				{{700,850},{860,1000},{1010,1200},{1210,1450},{1460,1700}},//%hp
			},//ao
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang tho
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang kim
				{{1760,1900},{1910,2050},{2060,2220},{2230,2400},{2410,2600}},//giam stcm
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//sinh khi
				{{200,1000},{1100,2000},{2100,3000},{3100,4000},{4100,5000}},//giam time trong thuong
				{{530,550},{551,580},{581,630},{631,670},{671,720}},//phan don
				{{550,600},{610,650},{660,720},{730,800},{810,900}},//hoi hp%
			},//non
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang kim
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang thuy
				{{120,150},{151,180},{181,220},{221,260},{261,330}},//hoi sinh luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{200,1000},{1100,2000},{2100,3000},{3100,4000},{4100,5000}},//giam time dong bang
				{{1760,1900},{1910,2050},{2060,2220},{2230,2400},{2410,2600}},//giam stcm
			},//dai
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang thuy
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang hoa
				{{580,610},{611,640},{641,680},{681,730},{731,800}},//ne tranh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//sinh khi
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{200,1000},{1100,2000},{2100,3000},{3100,4000},{4100,5000}},//giam time bong
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//giam stcb
			},//giay
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang moc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang tho
				{{1760,1900},{1910,2050},{2060,2220},{2230,2400},{2410,2600}},//giam stcm
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{200,1000},{1100,2000},{2100,3000},{3100,4000},{4100,5000}},//giam time choang
				{{3500,4100},{4200,4700},{4800,5400},{5500,6400},{6500,7500}},//crit dame
			}// gang tay
		},//set dinh quoc,
		{
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang tho
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//ptvl
				{{530,550},{551,580},{581,630},{631,670},{671,720}},//phan don
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{1000,1500},{1600,2000},{2100,2500},{2600,3000},{3100,4000}},//giam st phan don
				{{3500,4200},{4300,5000},{5100,5800},{5900,6800},{6900,8000}},//STCB
//				{{700,850},{860,1000},{1010,1200},{1210,1450},{1460,1700}},//%hp
			},//ao
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{15000,16000},{16100,17000},{17100,18000},{18100,19000},{19100,20000}},//ST he
				{{2500,2700},{2710,2850},{2860,3000},{3010,3150},{3160,3300}},//ktc
				{{3500,4200},{4300,5000},{5100,5800},{5900,6800},{6900,8000}},//STCB
				{{350,400},{410,450},{460,500},{510,550},{560,600}},//khang thuy
				{{700,750},{760,800},{810,850},{860,900},{910,1000}},//bo qua ne tranh
			},//day chuyen
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{15000,16000},{16100,17000},{17100,18000},{18100,19000},{19100,20000}},//ST he
				{{3000,3500},{3600,4000},{4100,4500},{4600,5000},{5100,6000}},//crit dame
				{{3500,4200},{4300,5000},{5100,5800},{5900,6800},{6900,8000}},//STCB
				{{350,400},{410,450},{460,500},{510,550},{560,600}},//khang doc
				{{700,750},{760,800},{810,850},{860,900},{910,1000}},//xuyen giap
			},//ngoc boi
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//sinh khi
				{{15000,16000},{16100,17000},{17100,18000},{18100,19000},{19100,20000}},//ST he
				{{700,800},{700,800},{700,800},{700,800},{700,800}},//ty le chi mang
				{{3000,3500},{3600,4000},{4100,4500},{4600,5000},{5100,6000}},//crit dame
				{{350,400},{410,450},{460,500},{510,550},{560,600}},//khang doc
			},//nhan 1
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{15000,16000},{16100,17000},{17100,18000},{18100,19000},{19100,20000}},//ST he
				{{700,800},{700,800},{700,800},{700,800},{700,800}},//ty le chi mang
				{{3000,3500},{3600,4000},{4100,4500},{4600,5000},{5100,6000}},//crit dame
				{{350,400},{410,450},{460,500},{510,550},{560,600}},//khang hoa
			}//nhan 2
		},//set an bang,
		{
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang hoa
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang doc
				{{250,300},{301-350},{351,400},{401,450},{451,500}},//triet tieu st
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//sinh khi
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{500,550},{560,600},{610,650},{660,700},{710,750}},//giam st
				{{3500,4100},{4200,4700},{4800,5400},{5500,6400},{6500,7500}},//crit dame
			},//ao
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//sinh khi
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{15000,16000},{16100,17000},{17100,18000},{18100,19000},{19100,20000}},//ST he
				{{700,800},{700,800},{700,800},{700,800},{700,800}},//ty le chi mang
				{{3500,4200},{4300,5000},{5100,5800},{5900,6800},{6900,8000}},//STCB
				{{350,400},{410,450},{460,500},{510,550},{560,600}},//ST
				{{1,1},{1,1},{1,1},{1,1},{2,2}},//kntc
			},//nhan 1
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//sinh khi
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//than phap
				{{15000,16000},{16100,17000},{17100,18000},{18100,19000},{19100,20000}},//ST he
				{{700,800},{700,800},{700,800},{700,800},{700,800}},//ty le chi mang
				{{3000,3500},{3600,4000},{4100,4500},{4600,5000},{5100,6000}},//crit dame
				{{350,400},{410,450},{460,500},{510,550},{560,600}},//ST
				{{1,1},{1,1},{1,1},{1,1},{2,2}},//kntc
			},//nhan 2
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang thuy
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang hoa
				{{1760,1900},{1910,2050},{2060,2220},{2230,2400},{2410,2600}},//giam stcm
				{{800,1000},{1010,1200},{1210,1400},{1410,1600},{1610,1800}},//ne tranh %
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//ptvl
			},//giay
			{
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang thuy
				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang doc
				{{3000,3500},{3600,4000},{4100,4500},{4600,5000},{5100,6000}},//crit dame
				{{800,1000},{1010,1200},{1210,1400},{1410,1600},{1610,1800}},//chinh xac %
				{{500,600},{610,700},{710,800},{810,900},{910,1000}},//hp %
			},//gang
			
//			{
//				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
//				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
//				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
//				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
//				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang thuy
//				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang doc
//				{{3000,3500},{3600,4000},{4100,4500},{4600,5000},{5100,6000}},//crit dame
//				{{800,1000},{1010,1200},{1210,1400},{1410,1600},{1610,1800}},//chinh xac %
//				{{500,600},{610,700},{710,800},{810,900},{910,1000}},//hp %
//			},//gang
//			{
//				{{535,560},{561,610},{611,660},{661-730},{731,800}},//sinh luc,
//				{{535,560},{561,610},{611,660},{661-730},{731,800}},//noi luc
//				{{140,150},{151,160},{161,170},{171,184},{185,200}},//suc manh
//				{{140,150},{151,160},{161,170},{171,184},{185,200}},//linh khi
//				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang thuy
//				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//khang hoa
//				{{1760,1900},{1910,2050},{2060,2220},{2230,2400},{2410,2600}},//giam stcm
//				{{800,1000},{1010,1200},{1210,1400},{1410,1600},{1610,1800}},//ne tranh %
//				{{780,820},{821,850},{851,890},{891,940},{941,1000}},//ptvl
//			}//giay
		},//set nguyet anh
	};
}
