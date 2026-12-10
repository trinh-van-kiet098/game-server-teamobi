package data;

public class CongThucGhepDo {
//	public static final byte CONG_THUC_AO = 0;
//	public static final byte CONG_THUC_NON = 1;
//	public static final byte CONG_THUC_THAT_LUNG = 2;
//	public static final byte CONG_THUC_GIAY = 3;
//	public static final byte CONG_THUC_GANG = 4;
//	public static final byte CONG_THUC_NHAN1 = 5;
//	public static final byte CONG_THUC_NHAN2 = 6;
//	public static final byte CONG_THUC_DAY_CHUYEN = 7;
//	public static final byte CONG_THUC_NGOC_BOI = 8;
	public static short listNguyenLieuGhep [][][][] = {// - nguyen lieu - so luong
		{	{{962,963,964,969,970},{300,500}},
			{{973,974,975,976,977,979,984,986},{300,500}},
			{{987,989,990,992,993,994},{300,500}},
			{{ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,ItemTemplate.AM_THACH,ItemTemplate.DUONG_THACH},{5,10}},
			{{ItemTemplate.DONG_TINH_LUYEN,ItemTemplate.THEP_TINH_LUYEN,ItemTemplate.TO_LUA_ORANGE,ItemTemplate.DA_MEM_ORANGE,ItemTemplate.LONG_THU_ORANGE,ItemTemplate.KIM_KHAU_ORANGE,ItemTemplate.CHI_ORANGE},{10}},
			{{ItemTemplate.HUYEN_TINH_CAP1},{1}}
		},//trang phuc ao-non-that lung-giay-gang
		{
			{{965,966,967,968,971},{300,500}},
			{{972,978,980,981,982,983,985},{300,500}},
			{{988,991,996,995},{300,500}},
			{{ItemTemplate.AM_THACH,ItemTemplate.DUONG_THACH,ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,ItemTemplate.NGU_HANH_KHOANG},{10,20}},
			{{ItemTemplate.DONG_TINH_LUYEN,ItemTemplate.THEP_TINH_LUYEN,ItemTemplate.MANH_AN_BH_5_OGRANGE,ItemTemplate.MANH_AN_BH_6_OGRANGE,ItemTemplate.MANH_AN_TL_5_OGRANGE,ItemTemplate.MANH_AN_TL_6_OGRANGE,ItemTemplate.MANH_AN_CT_5_OGRANGE,
				ItemTemplate.MANH_AN_CT_6_OGRANGE,ItemTemplate.MANH_AN_HV_5_OGRANGE,ItemTemplate.MANH_AN_HV_6_OGRANGE},{10}},
			{{ItemTemplate.HUYEN_TINH_CAP1},{1}}
		},
	};
}
