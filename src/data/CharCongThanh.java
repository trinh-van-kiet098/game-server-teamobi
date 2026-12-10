package data;

import java.util.Hashtable;
import java.util.Vector;

import real.Char;

public class CharCongThanh {
	public int charDbId=0;
	public int point=0;
	int dameKim,dameMoc,dameThuy,dameHoa,dameTho;
	public Vector<Integer>CharKill=new Vector<Integer>();
	public Hashtable<Integer, Integer>h_charKill=new Hashtable<Integer, Integer>();
	public long timeGetPoint = 0;
	
	public CharCongThanh() {
	}
	public CharCongThanh(int chardbid) {
		this.charDbId=chardbid;
	}
	public void addPoint(int point){
		this.point+=point;
		if(this.point<0)
			this.point=0;
	}
	public boolean addCharKill(int charDbiD){
		if(h_charKill.get(charDbiD)!=null)
			return false;
		if(CharKill.size()>=5){// test de 1
			int id=CharKill.remove(CharKill.size()-1);
			h_charKill.remove(id);
		}
		CharKill.add(charDbiD);
		h_charKill.put(charDbiD,charDbiD);
		return true;
		
	}
	public void addDameCongThanh(byte typeHe,int sum){
		if(typeHe == Char.HE_KIM)
			dameKim += sum;
		else if(typeHe == Char.HE_MOC)
			dameMoc += sum;
		else if(typeHe == Char.HE_THUY)
			dameThuy += sum;
		else if(typeHe == Char.HE_HOA)
			dameHoa += sum;
		else dameTho += sum;
	}
	public int getDameCongThanh(byte typeHe){
		if(typeHe == Char.HE_KIM)
			return dameKim;
		else if(typeHe == Char.HE_MOC)
			return dameMoc;
		else if(typeHe == Char.HE_THUY)
			return dameThuy;
		else if(typeHe == Char.HE_HOA)
			return dameHoa;
		else return dameTho;
	}
}
