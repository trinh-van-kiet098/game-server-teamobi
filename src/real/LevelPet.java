package real;

public class LevelPet {
	private long exp;
	public int lv;
	public long expRemain;
	public long expRequireUplv;
	public int percent;
	static int subexp = 30000000;
	public static long expMain[] = { 
		
		0L,//1
		6180L,25260L,64500L,131700L,235200L,383880L,587160L,855000L,1197900L,1626900L,//11
		2153580L,2790060L,3549000L,4443600L,5487600L,6695280L,8081460L,9661500L,11451300L,13467300L,//21
		15726480L,18246360L,21045000L,24141000L,27553500L,31302180L,35407260L,39889500L,44770200L,50071200L,//31
		55814880L,62024160L,68722500L,75933900L,83682900L,91994580L,100894560L,110409000L,120564600L,131388600L,//41
		142908780L,155153460L,168151500L,181932300L,196525800L,211962480L,228273360L,245490000L,263644500L,285957000L,//51
		309440460L,334134220L,360078250L,392760130L,427040530L,462969682L,500598574L,539978950L,581163310L,664786990L,//61
		752123959L,843280624L,938364860L,1037486012L,1140754892L,1248283781L,1360186430L,1476578058L,1597575354L,// 70
		
		1880447874L,//71
		2206859298L,2579564360L,3001413022L,3475351942L,4004425942L,4591779478L,5240658108L,5954409962L,6736487210L,//80
		
		8893860650L,//81
		11682384794L,15141226662L,19310806162L,24232813714L,29950227874L,36507332962L,43949736686L,52324387770L,61679593578L,71323220298L,//91
		81261078990L,91499038002L,102043022962L,112899016786L,124073059666L,135571249078L,147399739786L,159564743834L,172072530554L,184929426554L,//101
		198141815726L,211716139250L,225658895586L,239976640482L,254675986962L,269763605334L,285246223194L,301130625418L,317423654170L,336274331290L,//111
		357797942398L,382112528098L,409338913346L,439600736834L,473024480354L,509739498182L,549878046458L,593575312554L,640969444458L,692746602858L,//121
		749076339986L,810131840418L,876089956326L,947131242726L,1023439992726L,1105204272782L,1192615957950L,1285870767138L,1385168298354L,1491392991474L,//131
		
		
			};

	public static long expRequire[] = { 
			0,//1
			6180,19080,39240,67200,103500,148680,203280,267840,342900,429000,//11
			526680,636480,758940,894600,1044000,1207680,1386180,1580040,1789800,2016000,//21
			2259180,2519880,2798640,3096000,3412500,3748680,4105080,4482240,4880700,5301000,//31
			5743680,6209280,6698340,7211400,7749000,8311680,8899980,9514440,10155600,10824000,//41
			11520180,12244680,12998040,13780800,14593500,15436680,16310880,17216640,18154500,22312500,//51
			
			23483460,24693760,25944030,//54

		
			32681880l,34280400l,35929152l,37628892l,39380376l,41184360l,83623680l,//61
			87336969l,91156665l,95084236l,99121152l,103268880l,107528889l,111902649l,116391628l,120997296l,// 70
			
			282872520l,//71
			326411424l,372705062l,421848662l,473938920l,529074000l,587353536l,648878630l,713751854l,782077248l,
			
			2157373440l,//81
			2788524144l,3458841868l,4169579500l,4922007552l,5717414160l,6557105088l,7442403724l,8374651084l,9355205808l,9643626720l,//91
			9937858692l,10237959012l,10543984960l,10855993824l,11174042880l,11498189412l,11828490708l,12165004048l,12507786720l,12856896000l,//101
			13212389172l,13574323524l,13942756336l,14317744896l,14699346480l,15087618372l,15482617860l,15884402224l,16293028752l,18850677120l,//111
			21523611108l,24314585700l,27226385248l,30261823488l,33423743520l,36715017828l,40138548276l,43697266096l,47394131904l,51777158400l,//121
			56329737128l,61055500432l,65958115908l,71041286400l,76308750000l,81764280056l,87411685168l,93254809188l,99297531216l,106224693120l,//131
			
			};
	public static void initExpTemplate(){
		System.out.println("exp len 81: "+expRequire[80]+" > "+expMain[80]);
		long value=expMain[79];
		for(int i=80;i<expRequire.length;i++){
//			System.out.print(((expRequire[i]*(100+i*3))/100)+",");
			value+=expRequire[i];
			System.out.print(value+"L,");
//			System.out.print((expRequire[i]+expRequire[i]*100/100)+"l,");
			if(i%10==0)
				System.out.println("//"+(i+1));
		}
	}
	public static int allSkillPointLV[] = {0, 10, 20, 30, 40, 50, 60, 70, 80,
		90, 100, 110, 120, 130, 140, 150, 160, 170, 180, 190, 200, 210,
		220, 230, 240, 250, 260, 270, 280, 290, 300, 310, 320, 330, 340,
		350, 360, 370, 380, 390, 400, 410, 420, 430, 440, 450, 460, 470,
		480, 490, 500, 510, 520, 530, 540, 550, 560, 570, 580, 590, 600,
		610, 620, 630, 640, 650, 660, 670, 680, 690, 700, 710, 720, 730,
		740, 750, 760, 770, 780, 790, 800, 810, 820, 830, 840, 850, 860,
		870, 880, 890, };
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

	public boolean setExp(long exp,long expAdd) {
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
		setExp(exp,0);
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
		/*long pchit=(expHit*100/expRequire[lv]);
		long pchit1=((expHit*100)%expRequire[lv])*10;
		if(pchit1==0)
			return pchit+"%";
		String result=""+pchit+".";
		String sub="";
		 for(int i=0;i<3;i++){
			 long c=pchit1/expRequire[lv];
			 sub+=c;
			 pchit1=(pchit1%expRequire[lv])*10;
			 if(pchit1==0){
				 break;
			 }
		 }
		 if(sub.equals("000"))
			 sub="001";
		return result+sub+"%";
		*/
	}

}
