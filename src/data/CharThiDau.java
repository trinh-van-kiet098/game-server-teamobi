package data;

public class CharThiDau {
	public String name="";
	public int charDbId=0;
	public int point=0;
	public int level=1;
	public int nhom=0;
	public CharThiDau() {
	}
	public CharThiDau(String charname, int lv,int chardbid) {
		this.charDbId=chardbid;
		name=charname;
		level=lv;
	}
	public void changePoint(int point){
		this.point+=point;
		if(this.point<0)
			this.point=0;
		
	}

}
