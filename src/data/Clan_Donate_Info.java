package data;

import real.Char;
import real.Map;

public class Clan_Donate_Info {
	public Clan_Donate_Info(int charDbid,short idItem,long q,long t){
		this.charDbid = charDbid;
		idItemTemplate = idItem;
		this.quantity = q;
		this.time = t;
	}
	int charDbid;
	short idItemTemplate;
	long time;
	long quantity;
	public int getCharDbid(){
		return charDbid;
	}
	public short getIdTemplate(){
		return idItemTemplate;
	}
	public long getQuantity(){
		return quantity;
	}
	public long getTimeDonate(){
		return time;
	}
	public String getNameChar(){
		String name ="";
		CharInfo ch = TopInfo.ALL_CHAR.get(charDbid);
		if(ch!=null)
			name = ch.name;
		return name;
	}
	public String getInfo_Donate(){
		return Text.INFO_DONATE.replace("@", getNameChar()).replace("#", quantity+"")
				.replace("$",Map.All_ITEM_TEMPLATE.get(idItemTemplate).name).replace("%",Char.getDayTime(time-System.currentTimeMillis()));
	}
	
}
