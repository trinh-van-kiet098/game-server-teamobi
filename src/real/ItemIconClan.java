package real;

import java.util.Hashtable;
import java.util.Vector;

import data.Item;
import data.ItemOption;

public class ItemIconClan extends Item {

	public static Vector<Item>ALL_ITEM_ICON=new Vector<Item>();
	
	public static void initItem(){
		for(int i=0;i<50;i++){
			ItemIconClan it=new ItemIconClan(i,i+2000,0,0);
			ALL_ITEM_ICON.add(it);
		}
	}
	private int price=0,moneyType=0;
	public ItemIconClan() {
	}


	public ItemIconClan(int id,int idIcon,int price,int moneyType) {
		cat=CAT_ITEM;
		this.id=(short)id;
		this.idicon=(short)idIcon;
		this.moneyType=moneyType;
		this.price=price;
	}
	@Override
	public short getIconClan() {
		return idicon;
	}
	@Override
	public short getIDIcon() {
		return idicon;
	}
	@Override
	public String getName() {
		return "Huy hiệu bang";
	}
	@Override
	public byte getCharClass() {
		return 5;
	}
	@Override
	public boolean cantrade() {
		return false;
	}
	@Override
	public boolean canSell() {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public int getQuantity() {
		return 1;
	}
	@Override
	public Hashtable<Short, ItemOption> getAllOption() {
		return new Hashtable<Short, ItemOption>();
	}
	@Override
	public int getTypeTemplate() {
		return 0;
	}
	@Override
	public int getPriceSell() {
		return price;
	}
	@Override
	public int getMoneyType() {
		return moneyType;
	}
}
