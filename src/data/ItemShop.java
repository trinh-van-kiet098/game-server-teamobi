package data;

import real.Char;
import real.Map;


public class ItemShop extends Item {

	public boolean isItemShopSellByLuong=false;
	public short idIconShop=-1,idHead=-1;
	public boolean isOpen=false,isItemLatHinh=false;
	public boolean isItemHair=false,isGifTop=false;
	public String name="";
	public boolean isItemLuongLock = false;
	public byte moneyType=-1;
	public ItemShop() {
	}

	public ItemShop(ItemTemplate itemtemplate) {
		super(itemtemplate);
	}
	public ItemShop(byte catagory) {
		super(catagory);
	}
	@Override
	public boolean isItemShopGoi() {
		return isItemShopSellByLuong;
	}
	@Override
	public int getMoneyType() {
		if(isItemShopSellByLuong)
			return Map.MONEY_LUONG;
		if(isItemLuongLock)
			return Map.MONEY_LUONG_LOCK;
		if(moneyType>-1)
			return moneyType;
//		if(moneyType>-1)
//			return moneyType;
		return super.getMoneyType();
	}
	@Override
	public String getNameSend2Client() {
		if(isItemHair)
			return name;
		String name=Map.All_ITEM_TEMPLATE.get(idTemplate).name;
		if(isItemSet())
			name += " [Cấp "+getMysteryNumber()+"]";
		if(isItemShopSellByLuong)
			return (getQuantity()>1?(Text.GOI+" x"+getQuantity()+" "):"")+name;
		
		String decript=Map.All_ITEM_TEMPLATE.get(idTemplate).decript;
		return name+(!decript.equals("")?("\n"+decript):"");
	}
	@Override
	public String getName() {
		if(isItemHair)
			return name;
		String name=Map.All_ITEM_TEMPLATE.get(idTemplate).name;
		if(isItemShopSellByLuong)
			return (getQuantity()>1?(Text.GOI+" x"+getQuantity()+" "):"")+name;
		
//		String decript=Map.All_ITEM_TEMPLATE.get(idTemplate).decript;
		return name/*+(!decript.equals("")?("\n"+decript):"")*/;
//		return name;
	}
	@Override
	public short getIDIcon() {
		if(isItemLatHinh){
			if(!isOpen)
				return 385;
		}
		if(idIconShop>-1)
			return idIconShop;
		return super.getIDIcon();
	}
	@Override
	public boolean isOpen() {
		return isOpen;
	}
	@Override
	public Item clone() {
		Item it=new Item(getItemTemplate());
		it.id=id;
		it.level=level;
		it.cat=cat;
		it.colorName=colorName;
		it.plus=plus;
		it.lock=lock;
		it.setQuantity(getQuantity());
		it.posRing=posRing;
		it.doCreateDateItem();
		it.idTemplate=idTemplate;
		it.allOptionItem=allOptionItem;
		it.doiop=doiop;
		it.timeHetHan=timeHetHan;
		it.time2Upgrade = time2Upgrade;
		it.sloption = sloption;
		return it;
	}
	@Override
	public int getPriceSell() {
		return super.getPriceSell();
	}
	public void initInfoOption(String info){
		String data[]=Char.split(info, ":");
		for(int i=0;i<data.length;i+=2){
			ItemOption op=new ItemOption(Short.parseShort(data[i]), Integer.parseInt(data[i+1]),0);
			allOptionItem.put(op.idNameOption, op);
		}
	}
}
