package real;

public class ItemUsing {
	public short id; 
	public long timeExist=0,timeUse=0;
	public int id_countdown = 0,quanlity=0;
	public String name = "";
	
	public int getTimeExist(){
		if(timeExist-System.currentTimeMillis()>0)
			return (int)((timeExist-System.currentTimeMillis()));
		else return 0;
	}
	public boolean isTimeOut(){
		return System.currentTimeMillis()-timeExist>=0;
	}
	public void update(LiveActor ac){
	}
	public ItemUsing clone(){
		ItemUsing iu = new ItemUsing();
		iu.id = id;
		iu.timeExist = timeExist;
		iu.id_countdown = id_countdown;
		iu.name = name;
		return iu;
	}
	public long canUse(){
		return (timeUse-System.currentTimeMillis())/1000;// so s con lai fai cho
	}
}
