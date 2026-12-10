package real;

public class MonsterTemplate {
	public String name="";
	public byte typeMove=0;// 0-di bo,1 bay,3-dung yen
	public short id=0,idskill=0;
	public byte active=0,lv,idShadow=0,typeMons=0/*loai quai la gi*/;
	public int atk=1,def=1,maxhp=1;
	public short idImg=0,idEff=-1;
	public int xp=0;
	public int idTemplateChange[]={0};
	public short idItemGet = -1;
	public static int ID_RUONG_VAN_TIEU=180;
	public static int ID_RUONG_MA_QUAI=184;
	
	public static int ID_HOANG_NGOC=185;
	public static int ID_HONG_NGOC=186;
	public static int ID_LUC_BAO=187;
	public static int ID_LAM_NGOC=188;
	public static int ID_KIM_CUONG=189;
	public static int ID_THUNG_GO=190;
	public static int ID_RUONG_BAU=191;
	public byte[][][]fattack=null;
	public MonsterTemplate(int id,String name,int typeMove,int atk,int def,int maxhp,int idskill,int active,int xp,int lv,int idImg,short idItemGet) {
		this.id=(short)id;
		this.name=name;
		this.typeMove=(byte)typeMove;
		this.atk=atk;
		this.def=def;
		this.maxhp=maxhp;
		this.idskill=(byte)idskill;
		this.active=(byte)active;
		this.xp=xp;
		this.lv=(byte)lv;
		this.idImg=(short)idImg;
		this.idItemGet = idItemGet;
	}
	public static int HP_TEMP[]={// tinh theo level
		1,1840,2620,2960,3300,3760,4100,4440,4780,5120,14180,14560,14960,15340,15720,16860,17240,17640,18020,18400,36560,38520,40520,42600,44740,48560,50840,53180,55600,58160,107340,108500,109620,110800,111920,116320,117460,118620,119760,120920,152960
	};
	
	public void setidTemplateChange(String info){
		if(!info.equals("0")){
			String data[]=Char.split(info, ",");
			idTemplateChange=new int[data.length];
			for(int i=0;i<data.length;i++){
				idTemplateChange[i]=Integer.parseInt(data[i]);
			}
		}
	}
	public void setFrameAttack(String info){
		if(info==null||info.equals(""))
			return;
		String data[]=Char.split(info, "@");
		fattack=new byte[data.length][][];
		for(int i=0;i<data.length;i++){
			String d[]=Char.split(data[i], "|");
			fattack[i]=new byte[d.length][];
			for(int j=0;j<d.length;j++){
				String b[]=Char.split(d[j], ",");
				fattack[i][j]=new byte[b.length];
				for(int k=0;k<b.length;k++){
					fattack[i][j][k]=Byte.parseByte(b[k]);
				}
			}
		}
	}
	public byte[][][] getFrameAttack(){
		if(fattack==null)
			return new byte[0][][];
		return fattack;
	}
}
