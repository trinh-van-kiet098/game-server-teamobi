package data;

public class Potion extends Item {

	public Potion() {
	}
	public Potion(byte catagory) {
		super(catagory);
	}
	@Override
	public String getInfoSave() {
		return idTemplate+","+getQuantity()+","+lock;
	}
}
