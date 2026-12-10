package data;

public class ItemGhepDo {
	public short idTemplate;
	public int quantity;
	public ItemGhepDo(short iditem,int sl){
		idTemplate = iditem;
		quantity  = sl;
	}
	public boolean isHuyenTinh(){
		return idTemplate==ItemTemplate.HUYEN_TINH_CAP1;
	}
}
