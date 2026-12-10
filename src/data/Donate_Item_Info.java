package data;

public class Donate_Item_Info {
	short idTemplate;
	long quantity;
	public Donate_Item_Info(short id,long q){
		idTemplate = id;
		quantity = q;
	}
	public short getidTemplate(){
		return idTemplate;
	}
	public long getQuantity(){
		return quantity;
	}
	public void setQuantity(long q){
		quantity = q;
	}
}
