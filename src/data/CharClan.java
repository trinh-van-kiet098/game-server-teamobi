package data;

/**
 * 
 * @author Minhtri
 *	thong tin 1 char trong danh sach dieu hanh bang
 */
public class CharClan {
	public String charname="";
	public byte rankClan=3,lv=1;// chuc dang trong bang
	
	public CharClan(String name,int lv) {
		charname=name;
		this.lv=(byte)lv;
	}
	public CharClan() {
	}
}
