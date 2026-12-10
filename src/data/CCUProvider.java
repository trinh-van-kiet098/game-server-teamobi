package data;

public class CCUProvider {
	public int ccu=0,max=0,min=100000;
	public String provider="0";
	public int tempCCU;
	public int ccuFirmWare[]={0,0,0,0,0,0,0,0,0},ccuFirmWareTemp[]={0,0,0,0,0,0,0,0,0};// 0 java, 1 android,2 ip jaibreak,3 ip appstore,4 pc,5_wp, 6-nokia ovi, 7-nokia x, 8 android store
//	public int[] ccuCountry=new int[CheckRegionLogin.nameCountry.length];// tong so quoc gia hien co
//	public int[] ccuCountryTemp=new int[CheckRegionLogin.nameCountry.length];
//	public int[] ccuFirmWareTemp={0,0,0,0,0,0};
//	public int[] ccuFirmWare={0,0,0,0,0,0};
	public CCUProvider(String pro) {
		provider=pro;
		ccu=0;
	}
	public void upCCU(){
		if(ccu>max)
			max=ccu;
		
	}
	public int getMinCCU(){
		return 0;
	}
	public String getInfoLog(){
		String firm[]={"Java: ","Andr: ","IpJai: ","IpStore: ","PC: ","WP: ","AndrStore: "};
		String info=firm[0]+""+ccuFirmWare[0];
		for(int i=1;i<firm.length-1;i++){
			info+="_"+firm[i]+""+ccuFirmWare[i];
		}
		info+="_"+firm[6]+""+ccuFirmWare[8];
		return info;
		
	}
}
