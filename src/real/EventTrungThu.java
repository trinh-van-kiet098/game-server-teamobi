package real;

import java.io.IOException;
import java.util.Calendar;
import java.util.Vector;

import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class EventTrungThu {
//	static boolean isEventTrungThu = true;
	static final byte DOIBANH = 0, DOIHOPBANH = 1,DOIMANHGHEP = 2, DOILONGDEN = 3;
	static final byte BANH_NUONG = 0,BANH_DEO = 1;
	static final byte HOP_TINH_THAN = 2, HOP_DOAN_VIEN = 3;
	static final byte LD_loai1 = 0, LD_loai2 = 1;
	static final byte MANH_BAC = 0;
	static final byte MANH_VANG = 1;
//	public static Hashtable<Short,Integer> timeExistEffectLongDen = new Hashtable<Short,Integer>();
//	public static Hashtable<Short,Short> idEffectItem = new Hashtable<Short,Short>();
	
	public EventTrungThu(){
		EventTrungThuThread();
	}
	private void EventTrungThuThread() {
//		if(!isEventTrungThu){
//			EventTrungThu.initEventTrungThu();
//		}
	}
	public static void initEventTrungThu(){
		// iditem & thoi gian hieu luc
		/*timeExistEffectLongDen.put((short)435, 10*60*1000); 
		timeExistEffectLongDen.put((short)436, 5*60*1000);
		timeExistEffectLongDen.put((short)437, 5*60*1000);
		timeExistEffectLongDen.put((short)438, 3*60*1000);
		timeExistEffectLongDen.put((short)439, 3*60*1000);
		timeExistEffectLongDen.put((short)440, 3*60*1000);
		timeExistEffectLongDen.put((short)441, 10*1000);
		timeExistEffectLongDen.put((short)442, 60*1000);
		timeExistEffectLongDen.put((short)443, 3*60*1000);
		timeExistEffectLongDen.put((short)444, 3*60*1000);
		timeExistEffectLongDen.put((short)445, 3*60*1000);
		timeExistEffectLongDen.put((short)446, 3*60*1000);
		timeExistEffectLongDen.put((short)447, 3*60*1000);*/
		
		// iditem & ideffect
		/*idEffectItem.put((short)435, EffectManager.EFF_ONGSAO); 
		idEffectItem.put((short)436, EffectManager.EFF_HOASEN);
		idEffectItem.put((short)437, EffectManager.EFF_BI);
		idEffectItem.put((short)438, EffectManager.EFF_DENKEOQUAN);
		idEffectItem.put((short)439, EffectManager.EFF_TRAITIM);
		idEffectItem.put((short)440, EffectManager.EFF_LUAXANH);
		idEffectItem.put((short)441, EffectManager.EFF_2TRAITIM);
		idEffectItem.put((short)442, EffectManager.EFF_CONBUOM);
		idEffectItem.put((short)443, EffectManager.EFF_CAUVONG);
		idEffectItem.put((short)444, EffectManager.EFF_MATTRANG);
		idEffectItem.put((short)445, EffectManager.EFF_BANHTT);
		idEffectItem.put((short)446, EffectManager.EFF_CONDOI);
		idEffectItem.put((short)447, EffectManager.EFF_CONCA);*/
		eventTrungThu = Calendar.getInstance();
		eventTrungThu.set(Calendar.YEAR, 2024);
		eventTrungThu.set(Calendar.MONTH, Calendar.OCTOBER);
		eventTrungThu.set(Calendar.DAY_OF_MONTH, 10);
		eventTrungThu.set(Calendar.HOUR_OF_DAY, 23);
		eventTrungThu.set(Calendar.MINUTE, 59);
		eventTrungThu.set(Calendar.SECOND, 59);
		
		eventTrungThuFinish = Calendar.getInstance();
		eventTrungThuFinish.set(Calendar.YEAR, 2024);
		eventTrungThuFinish.set(Calendar.MONTH, Calendar.OCTOBER);
		eventTrungThuFinish.set(Calendar.DAY_OF_MONTH, 13);
		eventTrungThuFinish.set(Calendar.HOUR_OF_DAY, 23);
		eventTrungThuFinish.set(Calendar.MINUTE, 59);
		eventTrungThuFinish.set(Calendar.SECOND, 59);
		setTimeBuaLucBao();
		setTimeManhLucBao();
		resetManhLucBao();
	}
	public static boolean isItemResetEventTrungThu(int idtemplate){
		int id[]={ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,
				ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG,ItemTemplate.BANH_DEO,ItemTemplate.BANH_NUONG,
				ItemTemplate.MANHBAC,ItemTemplate.MANHVANG,
				ItemTemplate.HOPDOANVIEN,ItemTemplate.HOPTINHTHAN
		};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	static Calendar eventTrungThu;
	static Calendar eventTrungThuFinish;
	public static boolean isEventTrungThu(){
		/*if(!TeamServer.isServerLocal()){
			if(true)
				return false;
		}*/
		return Calendar.getInstance().before(eventTrungThu);
	}
	public static boolean isFinishEventTrungThu(){
		/*if(!TeamServer.isServerLocal()){
			if(true)
				return true;
		}*/
		return  Calendar.getInstance().after(eventTrungThuFinish);
	}
	
	public static void doiBanh(Char p,byte loaibanh,long sl){
		if(p.getSlotInventory() < 1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
			return;
		}
		long NLcan = 0;
		if(loaibanh == BANH_NUONG){
			if(p.getxu() < 10000*sl){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
				return;
			}
			NLcan = 10 * sl;
		}
		else if(loaibanh == BANH_DEO){
			if(p.getxu() < 30000*sl){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
				return;
			}
			NLcan = 50 * sl;
		}
		int NLyeucau[]= getIdNguyenLieu(DOIBANH,loaibanh);
		boolean dungl=true;
		for(int j = 0;j<NLyeucau.length;j++){
			boolean exist=false;
			for(int i = 0;i<p.allItem[Char.PLACE_INVENTORY].length;i++){
				Actor it = p.allItem[Char.PLACE_INVENTORY][i];
				if(it!=null){
					if(it.getIdTemplate()==NLyeucau[j]){
						exist=true;
						if(it.getQuantity()<NLcan){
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
		if(dungl){ // du nguyen lieu ghep banh
			short idBanh = 0;
			String info="";
			if(loaibanh == 0){
				idBanh = ItemTemplate.BANH_NUONG;
				info="xu khi đổi bánh truoc: "+p.getxu();
				p.subXu(10000*sl);
				info+=" sau: "+p.getxu();
			}
			else if(loaibanh == 1){
				idBanh = ItemTemplate.BANH_DEO;
				info="xu khi đổi bánh truoc: "+p.getxu();
				p.subXu(30000*sl);
				info+=" sau: "+p.getxu();
			}
			ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idBanh);
			Item it = new Item(itemtemplate);
			it.quantity = (int) sl;
			p.addItemInventory(it);
			for(int i = 0;i<NLyeucau.length;i++){
				p.doUseItem((short)NLyeucau[i],(int)NLcan,-1);
			}
			p.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+sl+" "+it.getName()));
			Char.updateInventory(p);
			Database.instance.saveOrtherLog("", p.charname,"Nhận được "+sl+" "+it.getName()+"_"+ info, "doibanh");
		}else{
			p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ nguyên liệu"));
			return;
		}
	}
	
	public static void DoiManhGhep(Char p,byte loaimanhghep){
		if(p.getSlotInventory() < 1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
			return;
		}
		short idNLcan = -1;
		if(loaimanhghep == MANH_BAC){
			idNLcan = ItemTemplate.MANHBAC;
		}
		else if(loaimanhghep == MANH_VANG){
			idNLcan = ItemTemplate.MANHVANG; 
		}
		if(idNLcan > -1){		
			boolean doiThanhCong = false;
			for (int i = 0; i < p.allItem[Char.PLACE_INVENTORY].length; i++) {
				Actor it = p.allItem[Char.PLACE_INVENTORY][i];
				if (it != null) {
					if (it.getIdTemplate() == idNLcan && it.getQuantity() >= 10) {
						int lv = Map.getLevelItem(p.lvDetail.lv);
						Vector<ItemTemplate> a = new Vector<ItemTemplate>();
						for (ItemTemplate e : Map.All_ITEM_TEMPLATE.values()) {
							if(e.isItem()&&!e.isItemQuest()&&e.canDrop()){
								if(loaimanhghep == MANH_BAC){
									if(e.isItemNhomTrangBi()){
										if (e.level==lv)
											a.add(e);
									}
								}else{
									if(e.isItemNhomDame()){
										if (e.level==lv){											
											a.add(e);			
										}
									}
								}
							}
						}
						if (a.size() == 0){
							p.sendMessage(MessageCreator.createServerNotifyWhite("Đổi mảnh ghép thất bại"));
							return;
						}
						byte color = 0;
						int rd = Map.r.nextInt(100);
						/*if (rd < 50){
							color = ItemOption.COLOR_ORANGE;
						}else
							color = ItemOption.COLOR_VIOLET;*/
						color = ItemOption.COLOR_ORANGE;
						ItemTemplate itemTemplate = a.get(Map.r.nextInt(a.size()));
						Item it1 = new Item(itemTemplate);
						it1.colorName = color;
//						if(Map.r.nextInt(100)<40){
							it1.level+=5;
//						}
						if(Map.r.nextInt(100) < 30)
							it1.createOptionItemMax(-1);
						else
							it1.createOptionItem();
						p.addItemInventory(it1);
						p.doUseItem(idNLcan,10,-1);
						Char.updateInventory(p);
						p.sendMessage(MessageCreator.createServerNotifyWhite("Nhận "+it1.getName()));
						Database.instance.saveOrtherLog("", p.charname, "Đổi mảnh ghép thành công.Nhận đc item: "+it1.getInfoSave() , "doimanhghep");
						doiThanhCong = true;
						return;
					}
				}
			}
			if(!doiThanhCong){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ nguyên liệu"));
				return;
			}
		}
	}
	
	public static void DoiHopBanh(Char p,byte loaihopbanh,long sl){
		if(p.getSlotInventory() < 1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
			return;
		}
		int NLcan = 4;
		short idNLcan = -1;
		short idHopbanh = -1;
		boolean luongthuong = false;
		if(loaihopbanh == HOP_TINH_THAN){
//			if(p.getLuongLock()<4*sl){
				if(p.getLuong() < 3*sl){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
					return;
				}
				luongthuong = true;
//			}
			idNLcan = ItemTemplate.BANH_NUONG;
			idHopbanh = ItemTemplate.HOPTINHTHAN;
		}
		else if(loaihopbanh == HOP_DOAN_VIEN){
//			if(p.getLuongLock()<10*sl){
				if(p.getLuong() < 8*sl){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
					return;
				}
				luongthuong = true;
//			}
			idNLcan = ItemTemplate.BANH_DEO;
			idHopbanh = ItemTemplate.HOPDOANVIEN;
		}
		if(idNLcan > -1 && idHopbanh > -1){		
			String info="";
			boolean doidcbanh = false;
			for (int i = 0; i < p.allItem[Char.PLACE_INVENTORY].length; i++) {
				Actor it = p.allItem[Char.PLACE_INVENTORY][i];
				if (it != null) {
					if (it.getIdTemplate() == idNLcan && it.getQuantity() >= NLcan*sl) {
						if (loaihopbanh == HOP_TINH_THAN) {
							if(!luongthuong){
								info="luong khoa truoc doi hop banh: "+p.getLuongLock();
								p.subLuongLock((int)(3*sl));
								info+=">luong khoa sau khi doi:	"+p.getLuongLock();
							}else{
								info="luong doi hop banh truoc: "+p.getLuong();
//								p.luong -= 4*sl;
								p.subLuong((int)(3*sl));
								info+=" sau: "+p.getLuong();
							}
						} else if (loaihopbanh == HOP_DOAN_VIEN) {
							if(!luongthuong){
								info="luong khoa truoc khi doi "+p.getLuongLock();
								p.subLuongLock((int)(8*sl));
								info+=">luong khoa sau khi doi: "+p.getLuongLock();
							}else{
								info="luong doi hop banh truoc: "+p.getLuong();
//								p.luong -= 10*sl;
								p.subLuong((int)(8*sl));
								info+=" sau: "+p.getLuong();
							}
						}
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idHopbanh);
						Item it1 = new Item(itemtemplate);
						it1.quantity = (int) sl;
						p.addItemInventory(it1);
						p.doUseItem(idNLcan,(int)(NLcan*sl),-1);
						Char.updateInventory(p);
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_DUOC+" "+sl+" "+it1.getName()));
						Database.instance.saveOrtherLog("", p.charname, info+ "Đổi "+sl+" "+ it1.getName(), "doihopbanh");
						doidcbanh = true;
						return;
					}
				}
			}
			if(!doidcbanh){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ nguyên liệu"));
				return;
			}
		}
	}
	
	public static void DoiLongDen(Char p,byte loaiLongDen){
		if(p.getSlotInventory() < 1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
			return;
		}
		int nBanhNuong =40;
		int nBanhDeo = 40;
		int luongcan = 0;
		if(loaiLongDen == LD_loai1){
			if(p.getLuong() < 40){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
				return;
			}
			luongcan = 40;
			nBanhNuong = 30;
			nBanhDeo = 30;
		}
		else if(loaiLongDen == LD_loai2){
			if(p.getLuong() < 10){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
				return;
			}
			nBanhNuong = 20;
			nBanhDeo = 20;
			luongcan = 10;
		}
		int[] NLyeucau = getIdNguyenLieu(DOILONGDEN,loaiLongDen);
		boolean dungl=true;
		for(int j = 0;j<NLyeucau.length;j++){
			boolean exist=false;
			for(int i = 0;i<p.allItem[Char.PLACE_INVENTORY].length;i++){
				Actor it = p.allItem[Char.PLACE_INVENTORY][i];
				if(it!=null){
					if(it.getIdTemplate()==NLyeucau[j]){
						exist=true;
						if(it.getIdTemplate() == ItemTemplate.BANH_NUONG){
							if(it.getQuantity()< nBanhNuong){
								dungl=false;
								break;
							}
						}else if(it.getIdTemplate() == ItemTemplate.BANH_DEO)
							if(it.getQuantity() < nBanhDeo){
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
		if(dungl){ // du nguyen lieu doilongden
			String info="";
			short idLongDen[] = null;
			long timeday=7*24*60;
			if(loaiLongDen == LD_loai1){
				idLongDen = new short[]{ItemTemplate.LONG_DEN_KEO_QUAN,ItemTemplate.LONG_DEN_MAT_TROI,ItemTemplate.LONG_DEN_MAT_TRANG,ItemTemplate.LONG_DEN_DI_THU};
				timeday=30*24*60;
			}
			else if(loaiLongDen == LD_loai2){
				idLongDen = new short[]{ItemTemplate.LONG_DEN_BI_NGO,ItemTemplate.LONG_DEN_BUOM_BUOM,ItemTemplate.LONG_DEN_XEP,ItemTemplate.LONG_DEN_CA_CHEP};
			}
			ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idLongDen[Map.r.nextInt(idLongDen.length)]);
			Item it = new Item(itemtemplate);
			ItemOption op = it.getOption(NameOptionItem.HET_HAN);//new ItemOption(NameOptionItem.HET_HAN);
			if(op==null){
				op=new ItemOption(NameOptionItem.HET_HAN);
			}
			try {
//				int time=(Map.r.nextInt(5)+3)*24*60;
				op.setValue((int)timeday);
				it.allOptionItem.put(op.getIDname(), op);
				it.setTimeHetHan(System.currentTimeMillis() + timeday * 60000);
			} catch (Exception e) {
			}
			p.addItemInventory(it);
			info="luong doi den truoc: "+p.getLuong();
//			Database.instance.saveOrtherLog("", p.charname, "lượng trước khi đổi lồng đèn " + p.luong, "doilongden");
//			p.luong -= luongcan;
			p.subLuong(luongcan);
//			Database.instance.saveOrtherLog("", p.charname, "lượng sau khi đổi lồng đèn " + p.luong, "doilongden");
			info+=" sau: "+p.getLuong();
			NLyeucau = getIdNguyenLieu(DOILONGDEN,loaiLongDen);
			for(int i = 0;i<NLyeucau.length;i++){
//				if(NLyeucau[i] == ItemTemplate.BANH_NUONG)
				p.doUseItem((short)NLyeucau[i], (NLyeucau[i] == ItemTemplate.BANH_NUONG)?nBanhNuong:nBanhDeo,-1);
//					p.doUseItem((short)NLyeucau[i] , nBanhDeo);
			}
//			NLyeucau.removeAllElements();
			p.sendMessage(MessageCreator.createServerNotifyWhite("Nhận 1 "+it.getName()));
			Database.instance.saveOrtherLog("", p.charname, info+" Đổi lòng đèn thành công. Nhận "+it.getName() , "doilongden");
			Char.updateInventory(p);
		}else{
			p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ nguyên liệu"));
			return;
		}
	}
	
	
	private static int[] getIdNguyenLieu(byte type,byte loai){
		int idngl[]=null;
//		Vector<Short> vID = new Vector<Short>();
		if(type == DOIBANH){
			if(loai == BANH_NUONG){
//				vID.add(ItemTemplate.NL_BOT);
//				vID.add(ItemTemplate.NL_TRUNG);
//				vID.add(ItemTemplate.NL_THIT);
//				vID.add(ItemTemplate.NL_DAUXANH);
				idngl=new int[]{ItemTemplate.NL_BOT,ItemTemplate.NL_TRUNG,ItemTemplate.NL_THIT,ItemTemplate.NL_DAUXANH};
			}else if(loai == BANH_DEO){
//				vID.add(ItemTemplate.NL_BOT);
//				vID.add(ItemTemplate.NL_TRUNG);
//				vID.add(ItemTemplate.NL_DAUXANH);
				idngl=new int[]{ItemTemplate.NL_BOT,ItemTemplate.NL_TRUNG,ItemTemplate.NL_DAUXANH};
			}
		}else if(type == DOILONGDEN ){
			idngl=new int[]{ItemTemplate.BANH_NUONG,ItemTemplate.BANH_DEO};
//			vID.add(ItemTemplate.BANH_NUONG);
//			vID.add(ItemTemplate.BANH_DEO);
//			return vID;
		}
		/*else if(type == DOIHOPBANH){
			if(loai == HOP_TINH_THAN)
				vID.add(ItemTemplate.BANH_NUONG);
			else if(loai == HOP_DOAN_VIEN)
				vID.add(ItemTemplate.BANH_DEO);
		}*/
		return idngl;
	}
	
	public static void doUseBanhTrungThu(Char p, Actor it){
		int totalExp = 0;
//		Vector<Actor> gift = new Vector<Actor>();
		String infoLog="";
		if(it.getIdTemplate() == ItemTemplate.BANH_NUONG){
			infoLog="dung banh nuong "+p.soBanhNuong;
			p.soBanhNuong += 1;
			totalExp = 100000;
//			if(Map.r.nextInt(100)< 5 ){
//				Item manhghep = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANHBAC));
//				gift.add(manhghep);
//				p.addItemInventory(manhghep);
//				infoLog+=" và nhan duoc manh bac";
//			}
		}
		else if(it.getIdTemplate() == ItemTemplate.BANH_DEO){
			infoLog="dung banh deo "+p.soBanhDeo;
			totalExp = 400000;
			p.soBanhDeo += 1;
//			if(Map.r.nextInt(100)< 5 ){
//				Item manhghep = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANHVANG));
//				gift.add(manhghep);
//				p.addItemInventory(manhghep);
//				infoLog+=" và nhan duoc manh vang";
//			}
		}
		Item xp = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		xp.setQuantity(totalExp);
//		gift.add(xp);
		try {
			Map.addXPForCharNoItem(p, totalExp, false);
			p.doUseItem((short)it.getIdTemplate(),1,it.getLock());
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_DUOC+" "+totalExp+" exp"));
//			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
			Char.updateInventory(p);
		} catch (IOException e) {
			e.printStackTrace();
		}
		Database.instance.saveOrtherLog("", p.charname, infoLog, "anbanh"); 
		
	}
	
	
	
	
	/*public static int PC_RANDOM_GIFT[]={
		6000,
		5,3,
		5,
		6000,6000,
		6000,6000,
		4500,// item vang, 
		2000,// item tim
		10,// item cam
		4500,2500,50,// da ch 1,2,3
		20,500,10,// bua bh,mm,diet ma
		6000,6000,6000,6000,5000,100// xu 1k,5k,10k,15k,30k,100k
	};
	public static short ID_GIFT_LAT_HINH[]={
		ItemTemplate.EXP_ITEM,
		ItemTemplate.X50_BY_TIME,ItemTemplate.X2_BY_TIME,
		ItemTemplate.LENH_BAI_GIA_TOC,
		ItemTemplate.HP_VUA,ItemTemplate.HP_TO,
		ItemTemplate.MP_VUA,ItemTemplate.MP_TO,
		-1,// item vang, 
		-2,// item tim
		-3,// item cam
		ItemTemplate.DA_CUONG_HOA_1,ItemTemplate.DA_CUONG_HOA_2,ItemTemplate.DA_CUONG_HOA_3,
		ItemTemplate.BUA_BAO_HO,ItemTemplate.BUA_MAY_MAN,ItemTemplate.BUA_DIET_MA,
		-5,-5,-5,-5,-5,-5// xu
	};
	public static int SO_LUONG_MIN[]={
		10000,
		1,1,
		1,
		20,10,
		20,10,
		1,// item vang, 
		1,// item tim
		1,// item cam
		1,1,1,
		1,1,1,
		1000,5000,10000,15000,30000,100000// xu
	};
	public static int SO_LUONG_MAX[]={
		50000,
		1,1,
		1,
		100,50,
		100,50,
		1,// item vang, 
		1,// item tim
		1,// item cam
		5,5,5,
		5,5,5,
		1000,5000,10000,15000,30000,100000// xu
	};*/
	/*public byte countLatHinh=0;
	public void doLatHinh(int id){
		countLatHinh++;
		int index=Util5L.getIndexRandom(PC_RANDOM_GIFT);
		short idgift=ID_GIFT_LAT_HINH[index];
		int quantity=SO_LUONG_MAX[index];
		if(SO_LUONG_MIN[index]!=SO_LUONG_MAX[index]){
			quantity=Util5L.getRandomMinMax(SO_LUONG_MIN[index], SO_LUONG_MAX[index]);
		}
		ItemTemplate itemtemplate =null; 
		if(idgift==-5){// xu
			itemtemplate=Map.All_ITEM_TEMPLATE.get((short)155);// rot vang
			itemLatHinh[id] = new ItemShop(itemtemplate);
			addXu(quantity);
			sendMessage(MessageCreator.createCharUpdateMoneyMessage(this));
		}else if(idgift==-1){
			itemLatHinh[id]=Map.dropItemShop(lvDetail.lv, Item.COLOR_YELLOW, classID);
			if(itemLatHinh[id]==null){
				itemtemplate=Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM);// rot vang
				itemLatHinh[id] = new ItemShop(itemtemplate);
				index=0;
				idgift=ItemTemplate.EXP_ITEM;
				quantity=Util5L.getRandomMinMax(SO_LUONG_MIN[index], SO_LUONG_MAX[index]);
			}else{
				if(Map.r.nextInt(100)<10){
					itemLatHinh[id].level+=5;
				}
				itemLatHinh[id].colorName=Item.COLOR_YELLOW;
				itemLatHinh[id].plus=(byte)Map.r.nextInt(3);
			}
		}else if(idgift==-2){
			itemLatHinh[id]=Map.dropItemShop(lvDetail.lv, Item.COLOR_VIOLET, classID);
			if(itemLatHinh[id]==null){
				itemtemplate=Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM);// rot vang
				itemLatHinh[id] = new ItemShop(itemtemplate);
				index=0;
				idgift=ItemTemplate.EXP_ITEM;
				quantity=Util5L.getRandomMinMax(SO_LUONG_MIN[index], SO_LUONG_MAX[index]);
			}else{
				if(Map.r.nextInt(100)<10){
					itemLatHinh[id].level+=5;
				}
				itemLatHinh[id].colorName=Item.COLOR_VIOLET;
				itemLatHinh[id].plus=(byte)Map.r.nextInt(3);
			}
		}else if(idgift==-3){
			itemLatHinh[id]=Map.dropItemShop(lvDetail.lv, Item.COLOR_ORANGE, classID);
			if(itemLatHinh[id]==null){
				itemtemplate=Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM);// rot vang
				itemLatHinh[id] = new ItemShop(itemtemplate);
				index=0;
				idgift=ItemTemplate.EXP_ITEM;
				quantity=Util5L.getRandomMinMax(SO_LUONG_MIN[index], SO_LUONG_MAX[index]);
			}else{
				if(Map.r.nextInt(100)<10){
					itemLatHinh[id].level+=5;
				}
				itemLatHinh[id].colorName=Item.COLOR_ORANGE;
				itemLatHinh[id].plus=(byte)Map.r.nextInt(3);
			}
			
		}else {
			itemtemplate=Map.All_ITEM_TEMPLATE.get(idgift);// rot vang
			itemLatHinh[id] = new ItemShop(itemtemplate);
		}
		itemLatHinh[id].id = (short)id;
		((ItemShop)itemLatHinh[id]).isItemLatHinh = true;
		itemLatHinh[id].quantity=quantity;
		itemLatHinh[id].createOptionItem();
		((ItemShop)itemLatHinh[id]).isOpen=true;
		if(idgift==ItemTemplate.EXP_ITEM){
			try {
				Map.addXPForChar(this, quantity, false);
			} catch (IOException e) {
			}
		}
		if(idgift!=-5&&idgift!=ItemTemplate.EXP_ITEM)
			addItemInventory(itemLatHinh[id].clone());
		Database.instance.saveOrtherLog("", charname, "nhan dc "+quantity+" "+itemLatHinh[id].getName()+" + "+itemLatHinh[id].plus+" >> "+itemLatHinh[id].getInfoSave(), "lathinh");
	}*/
	
	
	
	public static void doUseHopBanhTinhThan(Char p,Actor it){
		int PC_RANDOM_GIFT[]={
			6000,
			5,3,
			5,
			6000,6000,
			6000,6000,
			4500,// item vang, 
			2000,// item tim
			10,// item cam
			4500,2500,50,// da ch 1,2,3
			20,500,10,// bua bh,mm,diet ma
			6000,6000,6000,6000,5000,100// xu 1k,5k,10k,15k,30k,100k
		};
		short ID_GIFT_LAT_HINH[]={
			ItemTemplate.EXP_ITEM,
			ItemTemplate.X50_BY_TIME,ItemTemplate.X2_BY_TIME,
			ItemTemplate.LENH_BAI_GIA_TOC,
			ItemTemplate.HP_VUA,ItemTemplate.HP_TO,
			ItemTemplate.MP_VUA,ItemTemplate.MP_TO,
			-1,// item vang, 
			-2,// item tim
			-3,// item cam
			ItemTemplate.DA_CUONG_HOA_1,ItemTemplate.DA_CUONG_HOA_2,ItemTemplate.DA_CUONG_HOA_3,
			ItemTemplate.BUA_BAO_HO,ItemTemplate.BUA_MAY_MAN,ItemTemplate.BUA_DIET_MA,
			-5,-5,-5,-5,-5,-5// xu
		};
		int SO_LUONG_MIN[]={
			10000,
			1,1,
			1,
			20,10,
			20,10,
			1,// item vang, 
			1,// item tim
			1,// item cam
			1,1,1,
			1,1,1,
			1000,5000,10000,15000,30000,100000// xu
		};
		int SO_LUONG_MAX[]={
			50000,
			1,1,
			1,
			100,50,
			100,50,
			1,// item vang, 
			1,// item tim
			1,// item cam
			5,5,5,
			5,5,5,
			1000,5000,10000,15000,30000,100000// xu
		};
		
	}
	public static void doUsetHopBanhDoanVien(Char p,Actor it){
		int PC_RANDOM_GIFT[]={
				6000,
				5,3,
				5,
				6000,6000,
				6000,6000,
				4500,// item vang, 
				2000,// item tim
				10,// item cam
				4500,2500,50,// da ch 1,2,3
				20,500,10,// bua bh,mm,diet ma
				6000,6000,6000,6000,5000,100// xu 1k,5k,10k,15k,30k,100k
			};
			short ID_GIFT_LAT_HINH[]={
				ItemTemplate.EXP_ITEM,
				ItemTemplate.X50_BY_TIME,ItemTemplate.X2_BY_TIME,
				ItemTemplate.LENH_BAI_GIA_TOC,
				ItemTemplate.HP_VUA,ItemTemplate.HP_TO,
				ItemTemplate.MP_VUA,ItemTemplate.MP_TO,
				-1,// item vang, 
				-2,// item tim
				-3,// item cam
				ItemTemplate.DA_CUONG_HOA_1,ItemTemplate.DA_CUONG_HOA_2,ItemTemplate.DA_CUONG_HOA_3,
				ItemTemplate.BUA_BAO_HO,ItemTemplate.BUA_MAY_MAN,ItemTemplate.BUA_DIET_MA,
				-5,-5,-5,-5,-5,-5// xu
			};
			int SO_LUONG_MIN[]={
				10000,
				1,1,
				1,
				20,10,
				20,10,
				1,// item vang, 
				1,// item tim
				1,// item cam
				1,1,1,
				1,1,1,
				1000,5000,10000,15000,30000,100000// xu
			};
			int SO_LUONG_MAX[]={
				50000,
				1,1,
				1,
				100,50,
				100,50,
				1,// item vang, 
				1,// item tim
				1,// item cam
				5,5,5,
				5,5,5,
				1000,5000,10000,15000,30000,100000// xu
			};
			
	}
	
	static short quaHopBanhTinhThan[] = {
		ItemTemplate.DA_CUONG_HOA_1,
		ItemTemplate.DA_CUONG_HOA_2,
		ItemTemplate.MANHBAC,
		ItemTemplate.BUA_MAY_MAN,
		ItemTemplate.DAO_TIEN,
		ItemTemplate.X50_BY_TIME,
//		ItemTemplate.LENH_BAI_GIA_TOC,
		-1,//nl pp vang
		-2,// nl pp tim
		-3,// nl pp cam
		// moi
//		ItemTemplate.BUA_MAY_MAN_10,
		ItemTemplate.LINH_THU_DAN_HOA,
		ItemTemplate.LINH_THU_DAN_KIM,
		ItemTemplate.LINH_THU_DAN_MOC,
		ItemTemplate.LINH_THU_DAN_THO,
		ItemTemplate.LINH_THU_DAN_THUY,
		-4,// manh an
		-5,// nguyen lieu ngoai trang thuong
		-6,// bí phổ
	};
	static int pcHopTinhThan[] = {
		200,
		350,
		300,
		300,
		400,
		150,
//		250,
		400,
		100,
		50,
		// moi
//		50,
		200,
		200,
		200,
		200,
		200,
		100,
		150,
		200,
	};
	static byte SL_MIN_HopTinhThan[] = {
		1,
		1,
		1,
		1,
		3,
		1,
		1,
//		1,
		1,
		1,
		// moi
//		1,
		1,
		1,
		1,
		1,
		1,
		1,
		3,
		1,
	};
	static byte SL_MAX_HopTinhThan[] = {
		5,
		3,
		1,
		1,
		3,
		1,
//		1,
		1,
		1,
		1,
		// moi
//		1,
		1,
		1,
		1,
		1,
		1,
		1,
		5,
		1,
	};
	public static void doUseHopTinhThan(Char p){
		int totalExp = 300000;
		Vector<Actor> gift = new Vector<Actor>();
		try{
//			System.out.println("");
//			System.out.println(">>>>>>>>>>");
			String info = "Mo hop tinh than nhan "+totalExp+"exp.>Qua:";
			Map.addXPForCharNoItem(p, totalExp, false);
			Item item = null;
			item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
			item.quantity = totalExp;
			gift.add(item);
			int[] slQua = {2,2,2,2,2,2,3,2,2,3,2,2,2,2,3}; 
			int soluong=slQua[Map.r.nextInt(slQua.length)];
//			System.out.println("mo hop tinh than so luong qua: "+soluong);
			for(int i = 0;i < soluong;i++){
				int index = Util5L.getIndexRandom(pcHopTinhThan);
				short idQua = quaHopBanhTinhThan[index];
//				idQua=ItemTemplate.LINH_THU_DAN_HOA;
//				System.out.println("------------");
				if(idQua > 0){
					item = new Item(Map.All_ITEM_TEMPLATE.get(idQua));
					item.quantity = Util5L.getRandomMinMax(SL_MIN_HopTinhThan[index], SL_MAX_HopTinhThan[index]);
//					System.out.println("trung1  "+item.getName()+" sl "+item.getQuantity() );
					p.addItemInventory(item);
					gift.add(item);
					info+= " "+item.getInfoSave()+";";
				}else if(idQua==-1||idQua==-2||idQua==-3){
					item = Map.dropNglPhiPhongRanDom(idQua == -1?Item.COLOR_YELLOW:(idQua == -2?Item.COLOR_VIOLET:Item.COLOR_ORANGE));
					item.lock = 1;
					p.addItemInventory(item);
					gift.add(item);
					info += " "+item.getInfoSave()+";";
//					System.out.println("trung2  "+item.getName());
				}else if(idQua==-4){// manh an tim/cam
					item = Map.dropManhAnRanDom(Map.r.nextInt(100)<50?0:1, Map.r.nextInt(100)<25?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
					p.addItemInventory(item);
					gift.add(item);
					info += " "+item.getInfoSave()+";";
//					System.out.println("trung3 "+item.getName());
				}else if(idQua==-5){// nguyen lieu ngoai trang
					item=Map.dropNguyenLieuSetRandomMonster();
					item.quantity = Util5L.getRandomMinMax(SL_MIN_HopTinhThan[index], SL_MAX_HopTinhThan[index]);
					p.addItemInventory(item);
					gift.add(item);
//					System.out.println("trung4  "+item.getName());
					info+= " "+item.getInfoSave()+";";
				}else if(idQua==-6){// bi pho
					item=Map.dropBiPhoRandom();
					p.addItemInventory(item);
					gift.add(item);
//					System.out.println("trung5  "+item.getName());
					info += " "+item.getInfoSave()+";";
				}
				
			}
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
			Char.updateInventory(p);
			Database.instance.saveOrtherLog("", p.charname, info, "mohopbanh");
		}catch(Exception e){
			e.printStackTrace();
		}	
	}
	static short quaHopBanhDoanVien[] = {
		ItemTemplate.DA_CUONG_HOA_2,
		ItemTemplate.DA_CUONG_HOA_3,
		ItemTemplate.MANHVANG,
		ItemTemplate.MANHBAC,
		ItemTemplate.BUA_BAO_HO,
		ItemTemplate.BUA_DIET_MA,
		ItemTemplate.X2_BY_TIME,
		ItemTemplate.LENH_BAI_GIA_TOC,
//		ItemTemplate.BUA_MAY_MAN_10,
		-1,//nl pp tim
		-2,// nl pp cam
		// moi
//		ItemTemplate.BUA_BAO_HO_LUC_BAO,
		-3,// nguyen lieu ngoai trang hiem
		-4,// skill5x
		-5,// skill 6x
		ItemTemplate.BUA_BAO_HO_LUC_BAO
	};
	static int pcHopDoanVien[] = {
		400,
		200,
		300,
		300,
		50,
		350,
		150,
		300,
//		50,
		200,
		100,
		// moi
//		50,
		100,
		200,
		100,
		1
	};
	static byte SL_MIN_HopDoanVien[] = {
		3,
		3,
		1,
		1,
		1,
		5,
		1,
		1,
//		1,
		1,
		1,
		// moi
//		1,
		3,
		1,
		1,
		1
	};
	static byte SL_MAX_HopDoanVien[] = {
		5,
		5,
		1,
		1,
		2,
		5,
		1,
		1,
//		1,
		1,
		1,
		// moi
//		1,
		5,
		1,
		1,
		1
	};
	public static long timeGetBua10 = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeBua10(){
		return Map.r.nextInt(100)<1;
		/*if(System.currentTimeMillis() - timeGetBua10 >= 0){
			setTimeBua10();
			return true;
		}
		return false;*/
	}
	public static void setTimeBua10(){
		int tick[]={65,70,70,75,70,68,72,71,67,65,71,72,69};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetBua10=System.currentTimeMillis()+time*60000;
	}
	public static long timeGetBuaLucBao = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static int totalHopbanh=Map.r.nextInt(301)+200;
	public static int totalhopdoanvienMo=0;
	public static synchronized boolean isTimeBuaLucBao(){
		return Map.r.nextInt(1000)<1;
		/*if(totalhopdoanvienMo<totalHopbanh)
			return false;
		if(System.currentTimeMillis() - timeGetBuaLucBao >= 0){
			setTimeBuaLucBao();
			totalHopbanh=Map.r.nextInt(301)+200;
			totalhopdoanvienMo=0;
			return true;
		}
		return false;*/
	}
	public static void setTimeBuaLucBao(){
		int tick[]={7,8,5,6};// tinh theo giờ
		long time=tick[Map.r.nextInt(tick.length)];
		timeGetBuaLucBao=System.currentTimeMillis()+time*24*60*60000;
	}
	public static long timeGetManhLucBao = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeManhLucBao(){
		if(SO_NHAN_CON_LAI>0){
			if(SO_LUONG_THA_DEN_YEU_CAU>0&&totalThaDen>=SO_LUONG_THA_DEN_YEU_CAU+Map.r.nextInt(100)){
				SO_LUONG_THA_DEN_YEU_CAU*=5;
				SO_NHAN_CON_LAI--;
				TONG_MANH_LUC_BAO_NHAN++;
				Database.instance.updateManhLucBaoThaDenEventTrungThu(SO_LUONG_THA_DEN_YEU_CAU+":"+SO_NHAN_CON_LAI+":"+TONG_MANH_LUC_BAO_NHAN+":"+totalThaDen);
				return true;
			}
		}
		if(System.currentTimeMillis() - timeGetManhLucBao >= 0){
			setTimeBuaLucBao();
			return true;
		}
		return false;
	}
	public static void setTimeManhLucBao(){
		int tick[]={7,8,5,6};// tinh theo giờ
		long time=tick[Map.r.nextInt(tick.length)];
		timeGetManhLucBao=System.currentTimeMillis()+time*24*60*60000;
	}
	static int totalBuaLucBao=Util5L.getRandomMinMax(2, 5);
	static synchronized boolean checkTotalBuaLucBao(){
		return totalBuaLucBao>0;
	}
	public static void doUseHopDoanVien(Char p){
		int totalExp = 500000;
		Vector<Actor> gift = new Vector<Actor>();
		try{
			String info = "Mo hop doan vien "+totalExp+"exp. Qua:";
			Map.addXPForCharNoItem(p, totalExp, false);
			Item item = null;
			item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
			item.quantity = totalExp;
			gift.add(item);
			int[] slQua = {2,2,3,2,2,2,3,2,2,3,2,3,2,2,3};
			int soluong=slQua[Map.r.nextInt(slQua.length)];
			totalhopdoanvienMo++;
			for(int i = 0;i < soluong;i++){
				if(isTimeBua10()){
					item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10));
					p.addItemInventory(item);
					gift.add(item);
					info += " "+item.getInfoSave();
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" mở hộp bánh trung thu nhận được bùa may mắn siêu cấp.Thật là may mắn"));
				}
				/*else if(isTimeBuaLucBao()){
					item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO_LUC_BAO));
					p.addItemInventory(item);
					gift.add(item);
					info += " "+item.getInfoSave();
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" mở hộp bánh trung thu nhận được "+item.getName()+".Thật là may mắn"));
					Database.instance.saveOrtherLog("", p.charname, "nhan dc bua bao ho luc bao", "nhanbualb");
				}*/
				else{
					if(!checkTotalBuaLucBao())
						pcHopDoanVien[pcHopDoanVien.length-1]=0;
					int index = Util5L.getIndexRandom(pcHopDoanVien);
					short idQua = quaHopBanhDoanVien[index];
					if(idQua > 0){
						item = new Item(Map.All_ITEM_TEMPLATE.get(idQua));
						item.quantity = Util5L.getRandomMinMax(SL_MIN_HopDoanVien[index], SL_MAX_HopDoanVien[index]);
						p.addItemInventory(item);
						gift.add(item);
						info+= " "+item.getInfoSave()+";";
						if(idQua==ItemTemplate.BUA_BAO_HO_LUC_BAO){
							totalBuaLucBao--;
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" mở hộp bánh trung thu nhận được "+item.getName()+".Thật là may mắn"));
							Database.instance.saveOrtherLog("", p.charname, "nhan dc bua bao ho luc bao", "nhanbualb");
						}
					}else if(idQua==-1||idQua==-2){
						item = Map.dropNglPhiPhongRanDom(idQua == -1?Item.COLOR_VIOLET:Item.COLOR_ORANGE);
//						item.lock = 1;
						p.addItemInventory(item);
						gift.add(item);
						info += " "+item.getInfoSave()+";";
					}else if(idQua==-3){//ngl ngoai trang hiem
						item=Map.dropNguyenLieuSetRandomHiem();
						item.quantity=Util5L.getRandomMinMax(SL_MIN_HopDoanVien[index], SL_MAX_HopDoanVien[index]);
						p.addItemInventory(item);
						gift.add(item);
						info += " "+item.getInfoSave()+";";
					}else if(idQua==-4){// skill5x
						item=Map.dropBookSkill(4, 0);
						p.addItemInventory(item);
						gift.add(item);
						info += " "+item.getInfoSave()+";";
					}else if(idQua==-5){// skill6x
						item=Map.dropBookSkill(5, 0);
						p.addItemInventory(item);
						gift.add(item);
						info += " "+item.getInfoSave()+";";
					}
					
				}
			}
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
			Char.updateInventory(p);
			Database.instance.saveOrtherLog("", p.charname, info, "mohopbanh");
		}catch(Exception e){
			e.printStackTrace();
		}	
	}
	
	public static void doUseHopbanh(Char p, Actor it){
		int totalExp = 0;
		Vector<Actor> gift = new Vector<Actor>();
		if(it.getIdTemplate() == ItemTemplate.HOPTINHTHAN)
			totalExp=200000;
		else if(it.getIdTemplate() == ItemTemplate.HOPDOANVIEN)
			totalExp = 500000; 
		try{
			Map.addXPForCharNoItem(p, totalExp, false);
			Item item = null;
			item = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
			item.quantity = totalExp;
			gift.add(item);
			int[] slQua = {2,2,2,2,2,2,3,2,2,3,2,2,2,2,3}; 
			for(int i = 0;i < slQua[Map.r.nextInt(slQua.length)];i++){
			
			}
			p.doUseItem((short)it.getIdTemplate(),1,it.getLock());
			p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
			Char.updateInventory(p);
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	static short ID_GIFT_THA_LONG_DEN[] = {	
//		ItemTemplate.BUA_MAY_MAN_10,
		ItemTemplate.DA_CUONG_HOA_3,
		ItemTemplate.THUC_AN_SO_CAP,
		ItemTemplate.THUC_AN_THAO_DUOC,
		ItemTemplate.THUC_AN_CON_TRUNG,
		ItemTemplate.DAO_TIEN,
		ItemTemplate.HP_TO,
		ItemTemplate.MP_TO,
		-1,//item
		-2,//manh an
		-3,// ngl ngoai trang
		-4,// do thoi trang
		ItemTemplate.BACH_MA,
		-5,// ngl nang cap phi phong tim or cam
		ItemTemplate.TIEU_XA_LENH_X2,
		ItemTemplate.TIEU_XA_LENH_X3,
		ItemTemplate.LENH_BAI_NGU_HANH,
		ItemTemplate.BUA_BAO_HO
	};
	
	static int PC_GIFT_THA_DEN[] = {
//		25,
		150,
		200,
		350,
		400,
		400,
		500,
		500,
		200,
		300,
		400,
		300,
		300,
		300,
		300,
		300,
		300,
		150
	};
	public static long timeGetKhoaVangNang = System.currentTimeMillis()+Map.r.nextInt(20)*60000;
	public static synchronized boolean isTimeGetKhoaVanNang(){
		/*if(System.currentTimeMillis() - timeGetKhoaVangNang >= 0){
			setTimeKHOAVANNANG();
			return true;
		}*/
		return false;
	}
	public static void setTimeKHOAVANNANG(){
		int tick[]={115,120,125,120,120,115,110,118,120,122,121,119,117};
		int time=tick[Map.r.nextInt(tick.length)];
		timeGetKhoaVangNang=System.currentTimeMillis()+time*60000;
	}
	public static int TONG_MANH_LUC_BAO_NHAN = 0;
	public static int SO_LUONG_THA_DEN_YEU_CAU=100;
	public static byte SO_NHAN_CON_LAI=5;
	public static void setInfoManhLucBaoThaDen(String info){
		String data[]=Char.split(info, ":");
		SO_LUONG_THA_DEN_YEU_CAU=Integer.parseInt(data[0]);
		SO_NHAN_CON_LAI=Byte.parseByte(data[1]);
		TONG_MANH_LUC_BAO_NHAN=Integer.parseInt(data[2]);
		totalThaDen=Integer.parseInt(data[3]);
	}
	public static void resetManhLucBao(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		if(iHour==5){
			SO_LUONG_THA_DEN_YEU_CAU=500;
			SO_NHAN_CON_LAI=6;
			totalThaDen=0;
			Database.instance.updateManhLucBaoThaDenEventTrungThu(SO_LUONG_THA_DEN_YEU_CAU+":"+SO_NHAN_CON_LAI+":"+TONG_MANH_LUC_BAO_NHAN+":"+totalThaDen);
		}
	}
	public synchronized static void countThaDen(){
		totalThaDen++;
	}
	static int totalThaDen=0;
	public static void doThaLongDen(Char p, Actor it){
		Vector<Actor> gift = new Vector<Actor>();
		Item xp = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		xp.quantity = 100000;
		gift.add(xp);
		try {
			Map.addXPForCharNoItem(p, xp.getQuantity(), false);
		} catch (IOException e) {
			e.printStackTrace();
		}
		countThaDen();
		Item qua = null;
		if(isTimeManhLucBao()){
			qua = Map.dropManhSetRandom();
			qua.quantity=1;
			qua.lock=(byte)it.getLock();
//			p.addItemInventory(it);
//			gift.add(it);
//			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" thả Phi Thiên Đăng nhận được "+qua.getName()));
		}else
		if(isTimeGetKhoaVanNang()&&p.soChiaKhoa < 3){
			p.soChiaKhoa++;
			qua = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" thả Phi Thiên Đăng nhận được chìa khóa vạn năng"));
			Database.instance.saveOrtherLog("", p.charname,"tha phi thien thang nhan duoc chia khoa van nang","dropkey");
		}else{
			int index=Util5L.getIndexRandom(PC_GIFT_THA_DEN);
			short idGift = ID_GIFT_THA_LONG_DEN[index];
			if(idGift > 0)
				qua = new Item(Map.All_ITEM_TEMPLATE.get(idGift));	
			else{
				if(idGift == -1){
					byte colorItem = Map.r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET;
					qua = Map.dropItem(p.lvDetail.lv, colorItem, p.classID);
					if (qua != null) {
						qua.colorName = colorItem;
						if (Map.r.nextInt(100) < 40) {
							qua.level += 5;
						}
						if(Map.r.nextInt(100) < 10)
							qua.createOptionItemMax(-1);
						else 
							qua.createOptionItem();
					}
				}else if(idGift == -2){
					qua = Map.dropManhAnRanDom(Map.r.nextInt(100)<50?0:1, Map.r.nextInt(100)<25?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
				}else if(idGift==-3){// ngl ngoai trang
					qua=Map.dropNguyenLieuSetRandom();
				}else if(idGift==-4){// do thoi trang
					qua=Map.dropItemThoiTrang(p, true, 15*24*60);
				}else if(idGift==-5){// ngl nang cap phi phong
					qua=Map.dropNglPhiPhongRanDom(Map.r.nextInt(100)<50?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
					qua.quantity=Util5L.random(5, 11);
				}
			}
			
			if(idGift == ItemTemplate.HP_TO || idGift == ItemTemplate.MP_TO)
				qua.quantity = 200;
			else if(idGift == ItemTemplate.DAO_TIEN)
				qua.quantity = 3;
			else if(idGift == ItemTemplate.DA_CUONG_HOA_3)
				qua.quantity = Map.r.nextInt(3)+1;
			else if(idGift == ItemTemplate.BACH_MA){
				ItemOption op = qua.getOption(NameOptionItem.HET_HAN);//new ItemOption(NameOptionItem.HET_HAN);
				if(op==null){
					op=new ItemOption(NameOptionItem.HET_HAN);
				}
				try {
					int time=(Map.r.nextInt(5)+3)*24*60;
					op.setValue(time);
					qua.allOptionItem.put(op.getIDname(), op);
					qua.setTimeHetHan(System.currentTimeMillis() + ((long)(op.getValue())) * 60000);
				} catch (Exception e) {
				}
				try {
					op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
					qua.allOptionItem.put(op.getIDname(), op);
				} catch (Exception e) {
				}
			}
			qua.lock=(byte)it.getLock();
		}
		if(qua.isManhLucBao()){
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" thả lồng đèn nhận được "+qua.getName()+".Thật là may mắn"));
			Database.instance.saveOrtherLog("", p.charname, "nhan dc manh luc bao khi tha den", "nhanmanhlb");
		}
		p.addItemInventory(qua);
		gift.add(qua);
		p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		Char.updateInventory(p);
		String infoLog = "";
		for(int i = 0 ;i<gift.size();i++){
			infoLog += gift.get(i).getName() +": "+gift.get(i).getQuantity()+" ,";
		}
		Database.instance.saveOrtherLog("", p.charname, "thả lòng đèn nhận đc  "+infoLog , "thalongden");
		if(isEventTrungThu())
			Database.instance.addCharTopThaden(p.charname, 1);
	}

	/*public static void doUseLongDen(Char p,Actor it){
		if(idEffectItem.size()==0)
			initEventTrungThu();
		EffectManager eff = new EffectManager();
		eff.id = idEffectItem.get((short)it.getIdTemplate());
		eff.timeExist = System.currentTimeMillis()+3200000;//timeExistEffectLongDen.get((short)it.getIdTemplate());
		eff.type = EffectManager.TYPE_AT_ACTOR;
		eff.idActor = p.id;
		eff.x = p.x;
		eff.y = p.y;
		eff.cat = p.cat;
		eff.idEff = -1;
		p.doAddEffectLongDen(eff,(short)it.getIdTemplate());
		p.doUseItem((short)it.getIdTemplate(), 1);
		Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
		p.sendMessage(m);
		p.sendToNearPlayer(m);
	}*/
		
}