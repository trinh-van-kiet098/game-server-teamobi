package real;

import java.util.Vector;

public class CharTop {
	public Vector<Integer>allCharKill=new Vector<Integer>();
	public int point1_danhvong=0;
	public int charDbID=0;
	public CharTop() {
	}
	public boolean checkExist(int idDb){
		for(int i=0;i<allCharKill.size();i++)
			if(allCharKill.get(i)==idDb)return true;
		return false;
	}
	/**
	 * 
	 * @param iddb
	 * @param type: 0: giet ng pk, 1 ng pk giet ng bt khac
	 */
	public void add(int iddb, int type){
		allCharKill.add(iddb);
		if(type==0){
			if(allCharKill.size()>20)
				allCharKill.remove(0);
		}else {
			if(allCharKill.size()>10)
				allCharKill.remove(0);
		}
	}
}
