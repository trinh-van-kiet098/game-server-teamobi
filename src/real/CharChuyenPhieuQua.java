package real;

public class CharChuyenPhieuQua {
	public String nameChuyen="";
	public int soluong=0;
	public long time=System.currentTimeMillis();
	public CharChuyenPhieuQua() {
		time=System.currentTimeMillis()+90000;// trong 90s neu ko confirm sẽ bị huỷ phien giao dich
	}
	public boolean isTimeOver(){
		return System.currentTimeMillis()-time>=0;
	}
}
