package real;

import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import data.Database;
import data.Item;
import data.ItemTemplate;
import data.Text;

public class EventManager {

	public EventManager() {
	}
	/*{
	 	tao trang bi set
		short idItem = idSet1[Map.r.nextInt(idSet1.length)];
		if(idTemplate == -14)
			idItem = idSet2[Map.r.nextInt(idSet2.length)];
		if(idTemplate == -15)
			idItem = idSet3[Map.r.nextInt(idSet3.length)];
		it = new Item(Map.All_ITEM_TEMPLATE.get(idItem));
		it.setMysteryNumber((byte)1);
		ItemTemplate tp = it.getItemTemplate();
		it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
		it.plus = (byte) (Map.r.nextInt(6)+10);
		int time = EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
		ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
		op.setValue(time);
		it.allOptionItem.put(NameOptionItem.HET_HAN, op);
		it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
	}*/
	static short[]idtemplate_set={
		ItemTemplate.AO_DINH_QUOC,
		ItemTemplate.NON_DINH_QUOC,
		ItemTemplate.GIAY_DINH_QUOC,
		ItemTemplate.DAI_DINH_QUOC,
		ItemTemplate.GANG_DINH_QUOC,
		
		ItemTemplate.NHANTRAI_NGUYET_ANH,
		ItemTemplate.NHANPHAI_NGUYET_ANH,
		ItemTemplate.AO_NGUYET_ANH,
		ItemTemplate.GIAY_NGUYET_ANH,
		ItemTemplate.GANG_NGUYET_ANH,
		
		ItemTemplate.NHANTRAI_AN_BANG,
		ItemTemplate.NHANPHAI_AN_BANG,
		ItemTemplate.AO_AN_BANG,
		ItemTemplate.NGOCBOI_AN_BANG,
		ItemTemplate.DAYCHUYEN_AN_BANG,
	};
	public static String name_menu_item_set[]={
		"Áo Định Quốc",
		"Nón Định Quốc",
		"Giày Định Quốc",
		"Đai Định Quốc",
		"Găng Định Quốc",
		
		"Nhẫn Tuyệt Mệnh",
		"Nhẫn U Ảo",
		"Áo Nguyệt Ảnh",
		"Giày Nguyệt Ảnh",
		"Găng Nguyệt Ảnh",
		
		"Nhẫn Cúc Hoa",
		"Nhẫn Kê Huyết",
		"Áo An Bang",
		"Ngọc Bội An Bang",
		"Dây Chuyền An Bang"
		
	};
	public static void sendMenuQuaTopNoel2019(byte hang,Char p){
		if(hang < 0){
			p.sendMessage(MessageCreator.createServerAlertMessage("Bạn không đạt được top trong kỳ này, không thể nhận quà",""));
			return;
		}
		
		String[] menu = null;
		if(hang==2){// hang 3
			menu=new String[]{
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.NHAN_HOA_HALLOWEEN).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.NHAN_MOC_HALLOWEEN).name,
			};
		}else {// top 4-10
			// cho nhan qua cho nay luon
		}
//		p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,1,"Hạy chọn trang phục mà ngươi muốn có.",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
		if(hang==0/* >= 0 && hang <= 1*/){
			menu = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
			p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW+hang,0,"Hạy chọn hệ cho nhẫn 1",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
		}else if(hang==1){// hang 2
			menu = new String[]{"U Minh Hỏa Quỷ","U Minh Lục Quỷ"};
			p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW, 1,"Ngươi muốn nhận loại nhẫn nào?",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
		}else{
			p.doReceiveGiftTopNewServer(3, 0, 0, 0);
		}
	}
	public static void doReceiveGiftTopNoel2019(Char p,int hang,int loainhan,int henhan,int henhan2,int indexLB){
		String infoLog ="Nhan qua top halloween: ";
		try {
			if(p.hangHalloween < 0)
				return;
			if(p.getSlotInventory()<3){
				p.sendMessage(MessageCreator
						.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "3")));
				return;
			}
			short[] idItem = {ItemTemplate.NHAN_HOA_HALLOWEEN,ItemTemplate.NHAN_MOC_HALLOWEEN};
		
			Vector<Actor>gift = new Vector<Actor>();
			Item it = null;
			if(hang == 0){// top 1
				int he[]={henhan,henhan2};
				for(int i = 0;i<idItem.length;i++){
					it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[i]));
					Item.createOptionRingHalloween(it,p,0,false,he[i]);
//					it.plus = 10;
//					it.addOption5sao();
					p.addItemInventory(it);
					gift.add(it);
					infoLog+= it.getInfoSave()+" > ";
				}
				short idItemlb = idtemplate_set[indexLB];
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItemlb));
				it.setMysteryNumber((byte)1);
				ItemTemplate tp = it.getItemTemplate();
				it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
				
			}else if(hang == 1){// top 2
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[loainhan]));
				Item.createOptionRingHalloween(it,p,0,false,henhan);
				it.lock=0;
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
				
				short idItemlb = idtemplate_set[indexLB];
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItemlb));
				it.setMysteryNumber((byte)1);
				ItemTemplate tp = it.getItemTemplate();
				it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}else if(hang == 2){// top 3
				short idItemlb = idtemplate_set[indexLB];
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItemlb));
				it.setMysteryNumber((byte)1);
				ItemTemplate tp = it.getItemTemplate();
				it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}else if(hang==3){// top 4-10
				it = Map.dropItem(p.lvDetail.lv, 0, p.classID);
				it.colorName = Item.COLOR_ORANGE;
				if (p.lvDetail.lv>=85) {
					it.level += 5;
				}
				it.createOptionItemMax(-1);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		} catch (Exception e) {
			e.printStackTrace();
		}
		p.hangHalloween = -1;// tam thoi dong de test cho de
		Database.instance.saveOrtherLog("", p.charname, infoLog, "topnoel");
		Database.instance.updateStateReceiveGiftDuaTop(p.charname);
	}
}
