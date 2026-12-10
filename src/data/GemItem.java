package data;

import real.Map;

public class GemItem extends Item {

	public GemItem() {
	}
	public GemItem(byte catagory) {
		super(catagory);
	}
	@Override
	public String getInfoSave() {
		return idTemplate+","+getQuantity()+","+lock;
	}
	@Override
	public byte CapDaCuongHoa() {
		if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == 153)
			return 2;
		else if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == 152)
			return 1;
		return 0;
	}
}
