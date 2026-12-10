package data;

public class CharSinhTu {
	public CharSinhTu(int dbid,String name,String tempName,int lv){
		charDbid = dbid;
		this.name = name;
		this.tempName = tempName;
		this.lv = lv;
	}
	public CharSinhTu(int chardbid,String name,int point,int lv,int rank,int lientram,int pointtest){
		this.charDbid = chardbid;
		this.name = name;
		this.point = point;
		this.lv = lv;
		this.rank = (byte) rank;
		this.nPlayerKill = (byte) lientram;
		this.pointTest = pointtest;
	}
	public int charDbid = 0;
	public String name = "";
	int point = 0;
	byte nPlayerKill = 0;
	int pointTest = 0;
	int lv = 1;
	byte rank = -1;
	String tempName = "";
	
	public void addPointLD(int n){
		this.point += n;
	}
	public void setPoint(int point){
		this.point = point;
	}
	public int getPoint(){
		return point;
	}
	public void addLienTram(int n){
		nPlayerKill+=n;
	}
	public void setLienTram(int n){
		nPlayerKill = (byte)n;
	}
	public void addPointTest(int n){
		pointTest += n;
	}
	public void setPointTest(int n){
		pointTest =  n;
	}
	public int getPointTest(){
		return pointTest;
	}
	public short getRank(){
		return rank;
	}
	public void setRank(byte Rank){
		this.rank = (byte) Rank;
	}
	public void setTempName(String name){
		tempName = name;
	}
	public String getTempName(){
		return tempName;
	}
	public byte getLienTram(){
		return nPlayerKill;
	}
}
