package real;

public class ClanLevelDetail {
	/**
	 * 
	 */
	private long exp;
	public int lv;
	public long expRemain;
	public long expRequireUplv;
	public int percent;
	static int subexp = 30000000;
	/*
	 * static{ long a=106660000; long x[]={7564000, 7812000, 8064000, 8320000,
	 * 8580000, 8844000, 9112000, 9384000, 9660000}; for(int
	 * i=0;i<x.length;i++){ a=a+x[i]; System.out.println(a); } }
	 */
	public static long expMain[] = { 0, 80000, 320000, 800000, 1600000,
		2800000, 4480000, 6720000, 9600000, 13200000, 17600000, 22880000,
		29120000, 36400000, 44800000, 54400000, 65280000, 77520000,
		91200000, 106400000, 123200000, 141680000, 161920000, 184000000,
		208000000, 234000000, 262080000, 292320000, 324800000, 359600000,
		396800000, 436480000, 478720000, 523600000, 571200000, 621600000,
		674880000, 731120000, 790400000, 852800000, 918400000, 987280000,
		1059520000, 1135200000, 1214400000, 1297200000, 1383680000,
		1473920000, 1568000000, 1666000000, 1768000000, 1874080000,
		1984320000, 2098800000, 2217600000l, 2340800000l, 2468480000l,
		2600720000l, 2737600000l, 2879200000l, 3025600000l, 3176880000l,
		3333120000l, 3494400000l, 3660800000l, 3832400000l, 4009280000l,
		4191520000l, 4379200000l, 4572400000l, 4771200000l, 4975680000l,
		5185920000l, 5402000000l, 5624000000l, 5852000000l, 6086080000l,
		6326320000l, 6572800000l, 6825600000l, 7084800000l, 7350480000l,
		7622720000l, 7901600000l, 8187200000l, 8479600000l, 8778880000l,
		9085120000l, 9398400000l, 9718800000l, 10046400000l, 10381280000l,
		10723520000l, 11073200000l, 11430400000l, 11795200000l,
		12167680000l, 12547920000l, 12936000000l, 13332000000l, };

	public static long expRequire[] = { 0, 80000, 240000, 480000, 800000,
		1200000, 1680000, 2240000, 2880000, 3600000, 4400000, 5280000,
		6240000, 7280000, 8400000, 9600000, 10880000, 12240000, 13680000,
		15200000, 16800000, 18480000, 20240000, 22080000, 24000000,
		26000000, 28080000, 30240000, 32480000, 34800000, 37200000,
		39680000, 42240000, 44880000, 47600000, 50400000, 53280000,
		56240000, 59280000, 62400000, 65600000, 68880000, 72240000,
		75680000, 79200000, 82800000, 86480000, 90240000, 94080000,
		98000000, 102000000, 106080000, 110240000, 114480000, 118800000,
		123200000, 127680000, 132240000, 136880000, 141600000, 146400000,
		151280000, 156240000, 161280000, 166400000, 171600000, 176880000,
		182240000, 187680000, 193200000, 198800000, 204480000, 210240000,
		216080000, 222000000, 228000000, 234080000, 240240000, 246480000,
		252800000, 259200000, 265680000, 272240000, 278880000, 285600000,
		292400000, 299280000, 306240000, 313280000, 320400000, 327600000,
		334880000, 342240000, 349680000, 357200000, 364800000, 372480000,
		380240000, 388080000, 396000000 };
	public static int memberPerLevel[] = {20,25,30,35,40,45,50,55,60,65};
	public static int maxMember[] = { 20, 20, 20, 20, 20, 20, 20, 20, 20, 25,
		25, 25, 25, 25, 25, 25, 25, 25, 25, 30, 30, 30, 30, 30, 30, 30, 30,
		30, 30, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 40, 40, 40, 40, 40,
		40, 40, 40, 40, 40, 45, 45, 45, 45, 45, 45, 45, 45, 45, 45, 50, 50,
		50, 50, 50, 50, 50, 50, 50, 50, 55, 55, 55, 55, 55, 55, 55, 55, 55,
		55, 60, 60, 60, 60, 60, 60, 60, 60, 60, 60, 65, 65, 65, 65, 65, 65,
		65, 65, 65, 65, 65, };
	
	// 0 vang, diem cong hien bang
	public static int priceUpLevel[][] = { { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 2000000, 2000,200 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 4000000, 3000,350 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 6000000, 4000,500 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 8000000, 5000,750 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 10000000, 6000,1000},
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 12000000, 7000,1300 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 15000000, 8000,1600 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 18000000, 9000,1900 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 21000000, 10000,2200 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
		{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, };
	static {
		long expMain[] = LevelDetail.expMain;
System.out.println(expRequire[54]+" xp can len level 55");
		long expRequire[] = LevelDetail.expRequire;
		long exp = 1197900+429000;// 3280000;
		System.err.println("EXP TINH LV " + exp);
		int lv = 0;
		int percent = 0;
		for (short i = 0; i < expMain.length; i++) {
			if (exp >= expMain[i]) {
				lv++;
			} else
				break;
		}
		if (lv >= expMain.length) {
			lv = expMain.length;
			exp = expMain[expMain.length - 1];
			percent = 0;
		} else
			percent = (int) (((exp - expMain[lv - 1]) * 1000) / expRequire[lv]);//
		System.err.println(lv + " PHAN TRAM " + percent);
	}
	public static void initExpTemplate(){
//		long value=0;;
//		for(int i=0;i<expRequire.length;i++){
//			System.out.print(((expRequire[i]*(100+i*3))/100)+",");
//			value+=expRequire[i];
//			System.out.print(value+"L,");
//			System.out.print((expRequire[i]+expRequire[i]*20/100)+"l,");
//			if(i%10==0)
//				System.out.println("//"+(i+1));
//		}
	}
	public static long getAPhanTramTaiLevel(int a){
//		return a*expRequire[lv]/100;
		return 0;
	}
	public static long getAPhanTramTaiLevel(int lv,int pc){
		return pc*expRequire[lv]/100;
	}
	public static long getXpFromLevel(int level) {
		// System.out.println("TONG LEVEL "+expMain.length);
		if (level <= expMain.length) {
//			System.out.println("CAP DO " + level + " >> " + expMain[level - 1]
//					+ " >>> " + expRequire[level]);
			return expMain[level - 1];
		}
		return 0;
	}
	/**
	 * >>>> Hàm này dùng để lấy ra Exp tương ứng với % truyền vào, Ví dụ: ăn 1 item tăng 1% exp : long exp = getExpWithpercent(1); sau đó lấy số này truyền vào hàm addXpCharQuestEvent bên Map
	 * ---- HÀM NÀY CHỈ DÙNG CHO SỰ KIỆN
	 * @param percent
	 * @return
	 */
	public long getExpWithPercent(int percent){
		  return percent*expRequire[lv]/100;
	}
	public static long[] getArrXpFromLevel(int level) {
		// System.out.println("TONG LEVEL "+expMain.length);
		if (level <= expMain.length) {
			// System.out.println("CAP DO " + level + " >> " + expMain[level -
			// 1]
			// + " >>> " + expRequire[level]);
			return new long[] { expMain[level - 1], expRequire[level] };
		}
		return new long[] { 0, 0 };
	}

	public int getBasicPoint(int lv) {
		return (lv-1)*5/*+(lv-1)*9*/;//allSkillPointLV[lv - 1] / 2;
	}

	public boolean setExp(long exp) {
		lv = 0;
		this.exp = exp;
		for (short i = 0; i < expMain.length; i++) {
			if (exp >= expMain[i]) {
				lv++;
			} else
				break;
		}
		if (lv >= expMain.length) {
			lv = expMain.length;
			this.exp = expMain[expMain.length - 1];
			exp = this.exp;
			percent = 0;
		} else
			percent = (int) (((exp - expMain[lv - 1]) * 1000) / expRequire[lv]);//
		
		return true;
	}
	public void setMaxXP(long xp) {
		exp = xp;
	}

	public long getExp() {
		return exp;
	}

	public void resetExp2Lv(int lv) {
		exp = expMain[lv - 1];
		setExp(exp);
	}
	public long getXPLost() {
		try {
			long exp = lv * 1000;
			if (exp > 30000)
				return 30000;
			return exp;
		} catch (Exception e) {
		}
		return 0;
	}
	public String getPcByHit(long expHit,Char p){
		return expHit+"";
	}
	///////////////
	public boolean canUplevel() {
		if(lv>maxMember.length-1)
			return false;
		if (maxMember[lv] != maxMember[lv - 1]) {
			// Dat vi tri moc thi phai den truong lang de nang cap
			//Da la 99,9 %
			if(this.exp == expMain[lv] - 1){
				return true;
			}	
		}
		return false;
	}
	public boolean addExpUpLevel(long exp) {

		this.exp = exp;
		for (int i = lv; i < expMain.length; i++) {
			if (exp >= expMain[i]) {
				lv++;
				if (lv != 1)
					if (maxMember[lv - 1] != maxMember[lv - 2]) {
						// Dat vi tri moc thi phai den truong lang de nang cap
						lv--;
						this.exp = expMain[lv] - 1;// 99%//exp tai vi tri lv co
													// the nang
													// cap(10,20,30....)sssss
						percent = (int) (((this.exp - expMain[lv - 1]) * 1000) / expRequire[lv]);//
						return true;
					}
			} else
				break;
		}
		if (lv >= expMain.length) {
			lv = expMain.length;
			this.exp = expMain[expMain.length - 1];
			exp = this.exp;
			percent = 0;
		} else {
			percent = (int) (((exp - expMain[lv - 1]) * 1000) / expRequire[lv]);//
		}
		return true;
	}
}
