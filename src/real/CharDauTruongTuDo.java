package real;

import java.util.Hashtable;
import java.util.Vector;



public class CharDauTruongTuDo {
	public static Hashtable<Integer, CharDauTruongTuDo>ALL_CHAR_DAU_TRUONG=new Hashtable<Integer, CharDauTruongTuDo>();
	public long timeBattu=0,timeChuyenMap=0;
	public int point=0,pointDam=0;
	public String name="";
	public int charDbid=0;
	public boolean isIndautruong=false,isStopChienTruong=false;
	public Vector<CharDauTruongTuDo>mekill=new Vector<CharDauTruongTuDo>();
	public CharDauTruongTuDo() {
	}
	public boolean checkInListKill(CharDauTruongTuDo c){
		for(int i=0;i<mekill.size();i++){
			if(c.charDbid==mekill.get(i).charDbid)
				return true;
		}
		if(mekill.size()<3)
			mekill.add(c);
		else{
			mekill.add(c);
			mekill.remove(0);
		}
		return false;
	}
}
