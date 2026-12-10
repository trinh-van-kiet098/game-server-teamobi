package real;

import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class EventHalloween {
	public EventHalloween(){
		if(isEventHalloween())
			EventHalloweenThread();
	}
	public static boolean isEventHalloween(){
		return Char.getDayTime(0).compareTo("2025-11-25 23:59:59")<0;
	}
	public static boolean isFinishEventHalloween(){
		return Char.getDayTime(0).compareTo("2025-11-28 23:59:59")>=0;
	}
	public static boolean isHalloweenDay(){
		return Char.getDayOpen(0).equals("2019-11-30")||Char.getDayOpen(0).equals("2025-10-31");
	}
	public static boolean isItemResetEventHalloween(int idtemplate){
		int id[]={ItemTemplate.KI_TU_H,ItemTemplate.KI_TU_A,ItemTemplate.KI_TU_E,ItemTemplate.KI_TU_L,
				ItemTemplate.KI_TU_N,ItemTemplate.KI_TU_O,ItemTemplate.KI_TU_W,
				ItemTemplate.RUONG_MA_QUAI,ItemTemplate.BI_MA,ItemTemplate.CHIA_MA_QUAI
				,ItemTemplate.DAU_BI_NGO
		};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	public static boolean isBienHinh=false;
	public static boolean checkBienHinh=false;
	
	public static int TongRuongMo = 0;
	public static long timeXuatHienNhan = 0;
	public static int SO_LUONG_RUONG_YEU_CAU;
	public static byte SO_NHAN_CON_LAI;
	public static int timeBienHinh=1/*30*/;
	private void EventHalloweenThread() {
		new Thread(new Runnable() {
			@Override
			public void run() {
				Thread.currentThread().setName("Thread Halloween");
				long time=System.currentTimeMillis()+30*60000;
				while (TeamServer.running) {
					try {
						if(System.currentTimeMillis()-time>=0/*30*60000*/||isBienHinh){
							checkBienHinh=true;
							/*int id[]={4,6,7,13,14,15,16,17,18,19,20,21,22,23,24,25,29,30,32,33,41,45,49,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83};
							for(int i = 0;i < id.length; i++){
								Map m = RealController.intance.mapList.get(id[i]);
								if(m != null){
									if(m.ismapThachDau()||m.isMapLang()||m.isMapPhoBan()||m.isMapTu()||m.isMapBanhang()||
											m.isMapChoLoiDai()||m.isMapLoiDai()||(m.isMapMineral() && m.ChienTruongDangDienRa()))
										continue;
									BIEN_THANH_BI(m);
								}
							}*/
							isBienHinh=false;
							time=System.currentTimeMillis()+30*60000;
						}else{
							if(checkBienHinh&&time-System.currentTimeMillis()<=30*60000-30000){
								checkBienHinh=false;
							}
						}
					} catch (Exception e) {
					}
					try {
						Thread.sleep(200);
					} catch (InterruptedException e) {
					}
				}

			}
		}).start();
	}
	
	public static void BIEN_THANH_BI(Map m){
//		if(m.ismapThachDau()||m.isMapLang()||m.isMapPhoBan()||m.isMapTu()||m.isMapBanhang()||
//				m.isMapChoLoiDai()||m.isMapLoiDai()||(m.isMapMineral() && m.ChienTruongDangDienRa()))
//			return;
		if(System.currentTimeMillis() - m.lastTimeChonBiMa > m.delayTimeChonBiMa /*&& !m.haveBiMa*/){
			Vector<Short> listRegionChosen = new Vector<Short>();
			for(int i = 0; i < m.ALL_REGION.size();i++)
				if(m.getAllPlayerInRegion(m.ALL_REGION.get(i).idRegion).size() >0)
					listRegionChosen.add(m.ALL_REGION.get(i).idRegion);
			if(listRegionChosen.size() == 0)
				return;
			Region rg = m.getRegion(listRegionChosen.get(Map.r.nextInt(listRegionChosen.size())));
			int nBi = rg.players.size() / 2;
			if(nBi == 0)
				nBi = 1;
//			System.err.println("BIEN NG THANH BI MA: "+listRegionChosen.size());
			for(int i = 0;i < rg.players.size();i++){
				if(i==nBi)
					return;
				Char p = rg.players.get(Map.r.nextInt(rg.players.size()));
				if(p.lvDetail.lv >= 20){
					// effect xuat hien bi ma
					EffectManager eff1 = new EffectManager(); 
					eff1.id = EffectManager.EFF_START_SKILL_BI;
					eff1.timeExist = System.currentTimeMillis();
					eff1.type = EffectManager.TYPE_STAND;
					eff1.idActor = p.id;
					eff1.x = p.x / 16;
					eff1.y = p.y / 16;
					eff1.cat = p.cat;
					Message m1 = MessageCreator.createMsgDynamicNewEffect(eff1.id, eff1.getTimeExist(), eff1.type, eff1.idActor,
							eff1.x, eff1.y, eff1.cat, eff1.paintTop);
					p.sendMessage(m1);
					p.sendToNearPlayer(m1);
					/// effect player bien thanh bi ma
//					p.isBiMa = true;
					EffectManager eff = new EffectManager(); 
					eff.id = EffectManager.EFF_BI_MA;
					eff.timeExist = System.currentTimeMillis() + 10*60000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = p.id;
					eff.x = p.x;
					eff.y = p.y;
					eff.cat = p.cat;
					p.doAddEffect(eff, null,0);
					Message msg = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
							eff.x, eff.y, eff.cat, eff.paintTop);
					p.sendMessage(msg);
					p.sendCharInfo2Near();
					p.sendToNearPlayer(msg);
					for(int j = 0; j < m.ALL_REGION.size();j++){
						m.sendAllPlayerInRegion(MessageCreator.createServerNotifyYellow("Bí ma xuất hiện tại khu "+rg.idRegion), j);
					}
					m.lastTimeChonBiMa = System.currentTimeMillis();
					nBi++;	
				}		
			}
//			m.haveBiMa = true;
		}
	}
	public static short qua_bi_ngo[] = {
		ItemTemplate.CHIA_MA_QUAI,
		ItemTemplate.DA_CUONG_HOA_2,
		ItemTemplate.HP_TO,
		ItemTemplate.MP_TO,
		ItemTemplate.KEO_HO_LO,
		ItemTemplate.BANH_U,
		ItemTemplate.COM_GA,
		ItemTemplate.HEO_QUAY,
		-1,//trang bi
		-2,//manh an
		-3,//ngl tao pp
		ItemTemplate.TRUNG_TIEN_HAC,//trung hac
	};
	public static int pc_qua_bi_ngo[] = {
		150,
		150,
		200,
		200,
		200,
		300,
		50,
		20,
		75,//trang bi
		100,//manh an
		100,//ngl tao pp
		50
	};
	public static void doMoTuiQua(Char p, Actor it){
		Vector<Actor> gift = new Vector<Actor>();
		Item kituhalloween = new Item(Map.All_ITEM_TEMPLATE.get((short)Util5L.getRandomMinMax(496, 502))); 
		kituhalloween.setQuantity(Util5L.getRandomMinMax(1, 3));
		p.addItemInventory(kituhalloween);
		gift.add(kituhalloween);
		Item keoHalloween = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KEO_HALLOWEEN)); 
		p.addItemInventory(keoHalloween);
		gift.add(keoHalloween);
		/*Item xu = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.XU)); 
		int nx[]={1000,2000,3000,4000,5000,6000,7000,8000,9000,10000,11000,12000,13000,14000,15000,16000,17000,18000,19000,20000};
		int pc[] ={ 10,  20,  70,  70, 100, 100, 100, 60,   60,   30,    20,  20,   20,   10,   10,    8,    7,    6,    5,    3};
		xu.setQuantity(nx[Util5L.getIndexRandom(pc)]);
		p.addXu(xu.getQuantity());
		gift.add(xu);*/
		///////////////////////
		int index = Util5L.getIndexRandom(pc_qua_bi_ngo);
		short idQua = qua_bi_ngo[index];
		Item qua = null;
		if(idQua == -1){
			qua = Map.dropItemByClass(p.getLevel(),Item.COLOR_BLUE,p.classID,-1);
			if(qua!=null){
				qua.colorName = Map.r.nextInt(100)<20?Item.COLOR_ORANGE:(Map.r.nextInt(100)<30?Item.COLOR_VIOLET:Item.COLOR_YELLOW);
				qua.createOptionItem();
			}
		}else if(idQua == -2){
			qua = Map.dropManhAnRanDom(Map.r.nextInt(100)<50?0:1,Map.r.nextInt(100)<10?Item.COLOR_ORANGE:(Map.r.nextInt(100)<30?Item.COLOR_VIOLET:Item.COLOR_YELLOW));
		}else if(idQua == -3){
			qua = Map.dropNglGhepPP();
		}else 
			qua = new Item(Map.All_ITEM_TEMPLATE.get(idQua));
		if(qua.isMp() || qua.isHp())
			qua.quantity = 50;
		if(qua.isMaterial())
			if(Map.r.nextInt(100)<30)
				qua.lock = 1;
		p.addItemInventory(qua);
		gift.add(qua);
		if(qua.isMagicKey()||qua.isTrungThuCuoi()){
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở Bí ngô nhận được "+qua.getName()));
		}
		/*if(canGetMagicKey()){
			qua = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.CHIA_MA_QUAI));
			p.addItemInventory(qua);
			gift.add(qua);
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở túi quà nhận được Chìa Khóa Ma Quái"));
		}*/
//		Item dacuonghoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_1));
//		dacuonghoa.setQuantity(Util5L.getRandomMinMax(1, 3));
//		p.addItemInventory(dacuonghoa);
//		gift.add(dacuonghoa);
//		short idItem;
//		if(Map.r.nextInt(100)<40)
//			idItem = ItemTemplate.HP_TO;
//		else idItem = ItemTemplate.MP_TO;
//		Item mphp = new Item(Map.All_ITEM_TEMPLATE.get(idItem));
//		
//		int[] soluongbinh = {5,10,20,30,40,50};
//		int[] pc2         = {5,50,20,10, 5, 5};
//		mphp.setQuantity(soluongbinh[Util5L.getIndexRandom(pc2)]);
//		p.addItemInventory(mphp);
//		gift.add(mphp);
		p.doUseItem((short)it.getIdTemplate(), 1,it.getLock());
		
		
//		if(Map.r.nextInt(100)<10){
//			if(p.getSlotInventory()<1){
//				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
//				return;
//			}
//			short idTemplateitem[]={
//					ItemTemplate.MANH_AN_HV_1_WHITE,ItemTemplate.MANH_AN_HV_2_WHITE,ItemTemplate.MANH_AN_HV_3_WHITE,ItemTemplate.MANH_AN_HV_4_WHITE,ItemTemplate.MANH_AN_HV_5_WHITE,ItemTemplate.MANH_AN_HV_6_WHITE,
//					ItemTemplate.MANH_AN_TL_1_WHITE,ItemTemplate.MANH_AN_TL_2_WHITE,ItemTemplate.MANH_AN_TL_3_WHITE,ItemTemplate.MANH_AN_TL_4_WHITE,ItemTemplate.MANH_AN_TL_5_WHITE,ItemTemplate.MANH_AN_TL_6_WHITE,
//					ItemTemplate.MANH_AN_BH_1_WHITE,ItemTemplate.MANH_AN_BH_2_WHITE,ItemTemplate.MANH_AN_BH_3_WHITE,ItemTemplate.MANH_AN_BH_4_WHITE,ItemTemplate.MANH_AN_BH_5_WHITE,ItemTemplate.MANH_AN_BH_6_WHITE,
//					ItemTemplate.MANH_AN_CT_1_WHITE,ItemTemplate.MANH_AN_CT_2_WHITE,ItemTemplate.MANH_AN_CT_3_WHITE,ItemTemplate.MANH_AN_CT_4_WHITE,ItemTemplate.MANH_AN_CT_5_WHITE,ItemTemplate.MANH_AN_CT_6_WHITE,
//				};
//			pc=new int[]{
//				5000,5000,5000,50,100,300,
//				1000,1000,1000,10,30,100,
//				5000,5000,5000,50,100,300,
//				5000,5000,5000,50,100,300,
//			};
//			int index=Util5L.getIndexRandom(pc);
//			Item item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
//			p.addItemInventory(item);
//			gift.add(item);
//		}
//		if(Map.r.nextInt(100)<5){
//			int colorItem=0;
//			if(Map.r.nextInt(100) < 30)
//				colorItem = Item.COLOR_ORANGE;
//			else colorItem = Item.COLOR_VIOLET;
//			Item item = Map.dropItem(p.lvDetail.lv, colorItem, p.classID);
//			if (item != null) {
//				item.colorName = (byte) colorItem;
//				if (Map.r.nextInt(100) < 10) {
//					item.level += 5;
//				}
//				/*if(Map.r.nextInt(100) < 1)
//					item.createOptionItemMax(-1);
//				else*/ 
//					item.createOptionItem();
//				gift.add(item);
//				p.addItemInventory(item);
//			}
//			
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
			Char.updateInventory(p);
//		}
		String infoLog = "";
		for(int i = 0 ;i<gift.size();i++){
			infoLog += gift.get(i).getInfoSave()+" |";
		}
		Database.instance.saveOrtherLog("", p.charname, "mở túi quà halloween nhận đc  "+infoLog , "quahalloween");
	}
	
	public static void doUseKeoHalloween(Char p, Actor it){
//		Vector<Actor> gift = new Vector<Actor>();
		Item xp = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		int exp[]={50000,55000,60000,65000,70000};
		int pc[] ={1000,750,500,300,100};
		int index=Util5L.getIndexRandom(pc);
		xp.setQuantity(exp[index]);
		try {
			Map.addXPForCharNoItem(p, xp.getQuantity(), false);
		} catch (IOException e) {
		}
		p.doUseItem((short)it.getIdTemplate(), 1,it.getLock());
//		gift.add(xp);
	}
	
	public static short BO_CHU[][] = {
			{ItemTemplate.KI_TU_H,1},{ItemTemplate.KI_TU_A,1},{ItemTemplate.KI_TU_L,2},{ItemTemplate.KI_TU_O,1},
			{ItemTemplate.KI_TU_W,1},{ItemTemplate.KI_TU_E,2},{ItemTemplate.KI_TU_N,1}
			};
	
	public static void doTradeEventHalloween(Char p,short idTemplate){
		byte nRequest = 10;
		if(idTemplate == ItemTemplate.LENH_BAI_GIA_TOC)
			nRequest = 1;
		else if(idTemplate == ItemTemplate.RUONG_DONG)
			nRequest = 3;
		else if(idTemplate == ItemTemplate.RUONG_BAC)
			nRequest = 5;
		else if(idTemplate == ItemTemplate.RUONG_VANG)
			nRequest = 7;
		else if(idTemplate == ItemTemplate.BUA_MAY_MAN)
			nRequest = 3;
		else if(idTemplate == ItemTemplate.BUA_BAO_HO)
			nRequest = 10;
		else if(idTemplate == ItemTemplate.DA_CUONG_HOA_3)
			nRequest = 5;
		else if(idTemplate == ItemTemplate.MANH_AN_HV_1_WHITE)
			nRequest = 10;
		boolean dungl=true;		
		for(int j = 0;j<BO_CHU.length;j++){
			boolean exist=false;
			for(int i = 0;i<p.allItem[Char.PLACE_INVENTORY].length;i++){
				Actor it = p.allItem[Char.PLACE_INVENTORY][i];
				if(it!=null){
					if(it.getIdTemplate()==BO_CHU[j][0]){
						exist=true;
						if(it.getQuantity()<BO_CHU[j][1]*nRequest){
							dungl=false;
							break;
						}
					}
				}
			}			
			if(!exist){
				dungl=false;
			}
			if(!dungl)
				break;
		}
		if(dungl){
			if(idTemplate == ItemTemplate.MANH_AN_HV_1_WHITE){
//				int type[]={0,1,2,3};
//				int pc[] ={100,40,250,250};
//				int index=Util5L.getIndexRandom(pc);
//				if(Map.r.nextInt(100) < 5 )
//					idTemplate = (short) ((Map.r.nextInt(100) < 50 ? ItemTemplate.MANH_AN_5 : ItemTemplate.MANH_AN_6) +(type[index]*6));
//				else
//					idTemplate = (short) (ItemTemplate.MANH_AN_1+(type[index]*6));
				idTemplate = (short)Util5L.getRandomMinMax(472, 475);
			}
			Item it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
			p.addItemInventory(it);
			for(int i = 0;i<BO_CHU.length;i++){
				p.doUseItem(BO_CHU[i][0], BO_CHU[i][1]*nRequest,-1);
			}
			p.sendMessage(MessageCreator.createServerNotifyWhite("Nhận 1 "+it.getName()));
			Char.updateInventory(p);
			Database.instance.saveOrtherLog("", p.charname,"nhan 1 "+it.getName(), "doiquahalloween");
		}else{
			p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ nguyên liệu"));
			return;
		}
	}
	public static short GIFT_MAGIC_CHEST[] = {
		-1,//trang bi vang/tim/cam
		ItemTemplate.DAO_THOI_TRANG_1,
		ItemTemplate.KIEM_NU_THOI_TRANG_1,
		ItemTemplate.KIEM_NAM_THOI_TRANG_1,
		ItemTemplate.BONG_THOI_TRANG_1,
		ItemTemplate.PHI_DAO_THOI_TRANG_1,
		-2,//pet
		-3,//nhan halloween
		ItemTemplate.HP_TO,
		ItemTemplate.MP_TO,
		ItemTemplate.BACH_MA,
		-4,// bi pho
		-5,//ngl ngoai trang
		ItemTemplate.BUA_BAO_HO_LUC_BAO
	};
	public static int PC_GIFT_MAGIC_CHEST[] = {
		1500,
		500,
		500,
		500,
		500,
		500,
		50,//pet
		50,//nhan
		1000,
		1000,
		300,
		500,
		400,
		20
	};
	public static int TIME_GIFT[][] = {
		{},
		{4320,7200,10080,21600,28800,43200},
		{4320,7200,10080,21600,28800,43200},
		{4320,7200,10080,21600,28800,43200},
		{4320,7200,10080,21600,28800,43200},
		{4320,7200,10080,21600,28800,43200},
		{1440,4320,7200,10080,21600},
		{1440,4320,7200,10080,21600,43200},
		{},
		{},
		{},
		{},
		{},
		{}
	};
	public static int PC_TIME_GIFT[][] = {
		{},
		{20000,10000,250,150,75,25},
		{1000,500,250,150,75,25},
		{1000,500,250,150,75,25},
		{1000,500,250,150,75,25},
		{1000,500,250,150,75,25},
		{1000,500,250,50,25},
		{1000,500,250,50,25,10},
		{},
		{},
		{},
		{},
		{},
		{}
	};
	public static byte MAX_PLUS = 15;
	public static byte MAX_LV_PET = 30;
	public static byte Plus_ITEM[] = {0,0,1,1,1,1,2,2,2,2,3,3,3,3,4,4,4,4,4,4,4,4,5,5,5,5,5,5,5,6,6,6,6,6,7,7,8,9,10};
	public static void doOpenMagicChest(Char p,Actor it,boolean isLock){
		Vector<Actor> gift = new Vector<Actor>();
		Item qua = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		qua.quantity = 100000;
		gift.add(qua);
		try {
			Map.addXPForChar(p, 100000, false);
		} catch (IOException e) {
		}
		String info="";
		if(canGetNhanVinhVien()){
			qua = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100)<30?ItemTemplate.NHAN_MOC_HALLOWEEN:ItemTemplate.NHAN_HOA_HALLOWEEN));
			Item.createOptionRingHalloween(qua,p,0,false,-1);
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Tin chấn động..."+p.charname+" mở rương ma quái nhận được "+qua.getName()+" vĩnh viễn.May mắn trời ban.Xin chúc mừng"));
			Database.instance.saveOrtherLog("", p.charname,"nhan duoc nhan halloween vinh vien.info: "+qua.getInfoSave(), "openmagicchest");
		}else{
			int index = Util5L.getIndexRandom(PC_GIFT_MAGIC_CHEST);
			short idQua = GIFT_MAGIC_CHEST[index];
			if(idQua > 0){
				qua = new Item(Map.All_ITEM_TEMPLATE.get(idQua));
				if(qua.isHp()||qua.isMp())
					qua.quantity = 100;
				if(qua.isItemThoiTrangVuKhi()){
					int ind = Util5L.getIndexRandom(PC_TIME_GIFT[index]);
					ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
					try {
						op.setValue(TIME_GIFT[index][ind]);
						qua.allOptionItem.put(op.getIDname(), op);
						qua.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue()) * 60000);
//						if(op.getValue() >= 43200)
//							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở Rương Ma Quái nhận được vũ khí thời trang 30 ngày"));
					} catch (Exception e) {
						op.setValue(4320);
						qua.allOptionItem.put(op.getIDname(), op);
						qua.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue())  * 60000);
					}
					try {
						op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
						qua.allOptionItem.put(op.getIDname(), op);
					} catch (Exception e) {
					}
				}
				if(idQua==ItemTemplate.BACH_MA){
					try {
						ItemOption op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
						qua.allOptionItem.put(op.getIDname(), op);
					} catch (Exception e) {
					}
				}
				if(idQua==ItemTemplate.BUA_BAO_HO_LUC_BAO){
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở "+it.getName()+" nhận được "+qua.getName()));
				}
			}else{
				if(idQua == -1){
					qua = Map.dropItemGiftByClassAndLevel(p.lvDetail.lv, Item.COLOR_BLUE, p.classID);
					qua.colorName = Map.r.nextInt(100)<50?Item.COLOR_YELLOW:(Map.r.nextInt(100)<35?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
					qua.plus = Plus_ITEM[Map.r.nextInt(Plus_ITEM.length)];
					if(Map.r.nextInt(100)<30)
						qua.level+=5;
					if(Map.r.nextInt(100)<3)
						qua.createOptionItemMax(-1);
					else qua.createOptionItem();
				}else if(idQua==-2){
					int ind = Util5L.getIndexRandom(PC_TIME_GIFT[index]);
					qua = Item.CreatePetGift(MAX_PLUS, MAX_LV_PET, TIME_GIFT[index][ind]);
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở Rương Ma Quái nhận được thú nuôi hoàn hảo"));
				}else if(idQua==-3){
					qua = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100)<30?ItemTemplate.NHAN_MOC_HALLOWEEN:ItemTemplate.NHAN_HOA_HALLOWEEN));
					int ind = Util5L.getIndexRandom(PC_TIME_GIFT[index]);
					Item.createOptionRingHalloween(qua,p,TIME_GIFT[index][ind],false,-1);
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở Rương Ma Quái nhận được Trang bị Lục Bảo.Thật là may mắn"));
				}else if(idQua==-4){// bi pho
					qua=Map.dropBiPhoRandom();
				}else if(idQua==-5){// ngl ngoai trang
					qua=Map.dropNguyenLieuSetRandom();
					qua.quantity=Map.r.nextInt(2)+1;
				}
			}
		}
		if(isLock)
			qua.lock = 1;
		p.addItemInventory(qua);
		gift.add(qua);
		info=qua.getName()+"_"+qua.getInfoSave();
		int random=Map.r.nextInt(100);
		 if(random<5){// trung soi
			qua= new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRUNG_SOI));
			if(isLock)
				qua.lock=1;
			gift.add(qua);
			p.addItemInventory(qua);
			info+="nhan dc: "+qua.getName()+"_"+qua.getInfoSave();
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở "+it.getName()+" nhận được "+qua.getName()));
		}else if(random<10){// trung trung hac
			qua= new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRUNG_TIEN_HAC));
			if(isLock)
				qua.lock=1;
			gift.add(qua);
			p.addItemInventory(qua);
			info+="nhan dc: "+qua.getName()+"_"+qua.getInfoSave();
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" mở "+it.getName()+" nhận được "+qua.getName()));
		}
		p.doUseItemById(it.id, 1);
		p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		Database.instance.saveOrtherLog("",p.charname,"mo ruong ma thuat nhan duoc "+info,"openmagicchest");
		if(isEventHalloween())
			Database.instance.addCharEvent(p);
		setTimeXuatHienNhanVinhVien();
	}
	public static long timeGetMagicKey = System.currentTimeMillis() + Map.r.nextInt(15)*60000;
	public static synchronized boolean canGetMagicKey(){
		if(System.currentTimeMillis() - timeGetMagicKey > 0){
			timeGetMagicKey = System.currentTimeMillis() + Util5L.getRandomMinMax(25,30)*60000;
			return true;
		}
		return false;
	}
	public static void setTimeXuatHienNhanVinhVien(){
		TongRuongMo++;
		if(SO_LUONG_RUONG_YEU_CAU > 0 && TongRuongMo == SO_LUONG_RUONG_YEU_CAU && SO_NHAN_CON_LAI > 0){
			if(timeXuatHienNhan == 0){
				timeXuatHienNhan = System.currentTimeMillis() + Map.r.nextInt(100)*60000;
				SO_NHAN_CON_LAI--;
			}
		}
		Database.instance.updateEventHalloween(getInfoSaveRuongMaQuai());
	}
	public static /*synchronized*/ boolean canGetNhanVinhVien(){
		/*if(timeXuatHienNhan > 0){
			if(System.currentTimeMillis() - timeXuatHienNhan > 0){
				timeXuatHienNhan = 0;
				return true;
			}
		}*/
		return false;
	}
	public static String getInfoSaveRuongMaQuai(){
		String info = "";
		info+= SO_LUONG_RUONG_YEU_CAU+":";
		info+= SO_NHAN_CON_LAI+":";
		info+= TongRuongMo;
		return info;
	}
	public static void setInfoRuongMaQuai(String info){
		if(info!=null&&!info.equals("")){
			String data[]=Char.split(info, ":");
			try {
				SO_LUONG_RUONG_YEU_CAU = Integer.parseInt(data[0]);
				SO_NHAN_CON_LAI = Byte.parseByte(data[1]);
				TongRuongMo = Integer.parseInt(data[2]);
			} catch (Exception e) {
			}
		}
	}
	
	
	public static void sendMenuQuaTop(byte hang,Char p){
		if(hang < 0){
			p.sendMessage(MessageCreator.createServerAlertMessage("Bạn không đạt được top trong kỳ này, không thể nhận quà",""));
			return;
		}
		String[] menu = null;
		if(p.isCharNam()){
			
			menu=new String[]{
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.DUONG_TANG).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRU_BAT_GIOI).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.NGO_KHONG_NAM).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.THOI_TRANG_SOI).name,
			};
		}else {
			menu=new String[]{
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.DUONG_TANG).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRU_BAT_GIOI).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.NGO_KHONG_NU).name,
				Map.All_ITEM_TEMPLATE.get(ItemTemplate.THOI_TRANG_SOI).name,
			};
		}
		p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,1,"Hạy chọn trang phục mà ngươi muốn có.",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//		if(hang==0/* >= 0 && hang <= 1*/){
//			menu = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
//			p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW+hang,0,"Hạy chọn hệ cho nhẫn 1",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//		}else if(hang<3){
//			menu = new String[]{"U Minh Hỏa Quỷ","U Minh Lục Quỷ"};
//			p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW, 1,"Ngươi muốn nhận loại nhẫn nào?",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//		}else{
//			p.doReceiveGiftTopNewServer(3, 0, 0, 0);
//		}
	}
	public static void nhanQuaTopHlw2019(Char player, int index){
		try {
			if(player.hangHalloween < 0){
				player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không đạt được top trong kỳ này, không thể nhận quà",""));
				return;
			}
			String infoLog ="Nhan qua top halloween: ";
			Vector<Actor>gift = new Vector<Actor>();
			short idThoiTrang [][] = {
					{ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NAM,ItemTemplate.THOI_TRANG_SOI},
					{ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NU,ItemTemplate.THOI_TRANG_SOI}
				};
		 	Item it = new Item(Map.All_ITEM_TEMPLATE.get(idThoiTrang[player.gender][index]));
		 	int time=90;
		 	if(player.hangHalloween>2)
		 		time=30;
			ItemOption op = it.getOption(NameOptionItem.HET_HAN);
			op.setValue(time*24*60);
			it.allOptionItem.put(op.getIDname(), op);
			it.setTimeHetHan(System.currentTimeMillis() + ((long)op.getValue()) * 60000);
			if(player.hangHalloween<2){
				it.allOptionItem.remove(NameOptionItem.HET_HAN);
			}
			player.addItemInventory(it);
			infoLog +=""+it.getName()+"_"+ it.getInfoSave();
			gift.add(it);
			if(player.hangHalloween==0){
				it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO_LUC_BAO));
				it.quantity=5;
				player.addItemInventory(it);
				infoLog +="_"+it.getName()+"_"+it.getInfoSave();
				gift.add(it);
			}
			player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
			player.hangHalloween = -1;
			Database.instance.saveOrtherLog("", player.charname, infoLog, "tophw");
			Database.instance.updateStateReceiveGiftDuaTop(player.charname);
			/*op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
			it.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);*/
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public static void nhanQuaTopHW(byte hang,byte loainhan,byte henhan,Char p){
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
				for(int i = 0;i<idItem.length;i++){
					it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[i]));
					Item.createOptionRingHalloween(it,p,0,true,henhan);
					it.plus = 10;
					it.addOption5sao();
					p.addItemInventory(it);
					gift.add(it);
					infoLog+= it.getInfoSave()+" > ";
				}
				it = new Item(Map.All_ITEM_TEMPLATE.get((short)727));
				p.addItemInventory(it);
				infoLog += it.getInfoSave();
				gift.add(it);
			}else if(hang == 1){// top 2
				for(int i = 0;i<idItem.length;i++){
					it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[i]));
					Item.createOptionRingHalloween(it,p,0,false,henhan);
					p.addItemInventory(it);
					gift.add(it);
					infoLog+= it.getInfoSave()+" > ";
				}
				it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3));
				it.quantity = 20;
				p.addItemInventory(it);
				infoLog += it.getInfoSave();
				gift.add(it);
			}else if(hang == 2){// top 3
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[loainhan]));
				Item.createOptionRingHalloween(it,p,0,false,henhan);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}else if(hang >= 3 && hang < 10){// top 4-10
				it = new Item(Map.All_ITEM_TEMPLATE.get(idItem[loainhan]));
				Item.createOptionRingHalloween(it,p,43200,false,henhan);
				p.addItemInventory(it);
				gift.add(it);
				infoLog+= it.getInfoSave()+" > ";
			}
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		} catch (Exception e) {
			// TODO: handle exception
		}
		p.hangHalloween = -1;
		Database.instance.saveOrtherLog("", p.charname, infoLog, "tophw");
		Database.instance.updateStateReceiveGiftDuaTop(p.charname);
	}
}
