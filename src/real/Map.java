package real;

import io.CMD_SERVER;
import io.LogInController;
import io.Message;
import io.Session;
import io.SessionManager;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;

import javax.imageio.ImageIO;

import org.json.JSONArray;
import org.json.JSONObject;

import real.cmd.ClanHandler;
import real.cmd.CreateCharHandler;
import real.cmd.LoginHandler;
import real.cmd.OptionSkill;
import real.cmd.PartyHandler;
import real.cmd.RequestNPCInfoHandler;
import real.cmd.SkillTemplate;
import server.TeamServer;
import util.Cout;
import util.Util5L;
import data.ActionTemplate;
import data.BadWord;
import data.CharChientruong;
import data.CharCongThanh;
import data.CharInfo;
import data.CharSell;
import data.CharSinhTu;
import data.CharThiDau;
import data.ChienTruongBang;
import data.Clan_Donate_Info;
import data.DataGame;
import data.Data_Map_Luyen_Cong;
import data.Database;
import data.GoogleAPIAccess;
import data.IconClan;
import data.InfoQuestTemplate;
import data.Item;
import data.ItemOption;
import data.ItemSet;
import data.ItemShop;
import data.ItemTemplate;
import data.Location;
import data.NameOptionItem;
import data.Net;
import data.Pet;
import data.QuestTemplate;
import data.Text;
import data.TextVN;
import data.ThuCuoi;
import data.TopInfo;
import data.TradeInfo;


public class Map implements Runnable{
	public static byte size=16;
	public static Vector<Item> allItemNpcShopDefault = new Vector<Item>();
	public static Vector<Item> allItemNpcTruongLang = new Vector<Item>();
	public static Vector<Item> allItemNpcTienNu = new Vector<Item>();
	public static Hashtable<Short, InfoQuestTemplate> allMainQuest=new Hashtable<Short, InfoQuestTemplate>();
	public static Hashtable<Short, InfoQuestTemplate> allSubQuest=new Hashtable<Short, InfoQuestTemplate>();
	public static Hashtable<Short, InfoQuestTemplate> allClanQuest=new Hashtable<Short, InfoQuestTemplate>();
	public static Hashtable<Short, InfoQuestTemplate> allClassQuest=new Hashtable<Short, InfoQuestTemplate>();
	public static Hashtable<Short, InfoQuestTemplate> allItemQuest=new Hashtable<Short, InfoQuestTemplate>();
	
	public static Hashtable<Short, InfoQuestTemplate> allDailyQuest=new Hashtable<Short, InfoQuestTemplate>();
	
	public static Hashtable<Short, InfoQuestTemplate> allAnMayQuest=new Hashtable<Short, InfoQuestTemplate>();
	
	public static Hashtable<Short,IconClan> allIconClan = new Hashtable<Short,IconClan>();
	public static final Hashtable<Short, ItemTemplate>All_ITEM_TEMPLATE=new Hashtable<Short, ItemTemplate>();
	public static final Hashtable<Short, ItemTemplate>All_ITEM_ARMOR_SELL=new Hashtable<Short, ItemTemplate>();
	public static final Hashtable<Short, ItemTemplate>All_ITEM_WEAPON_SELL=new Hashtable<Short, ItemTemplate>();
	public static final Hashtable<Short, ItemTemplate>All_ITEM_Orther_SELL=new Hashtable<Short, ItemTemplate>();
	public static final Hashtable<Short, ItemTemplate>All_ITEM_QUEST=new Hashtable<Short, ItemTemplate>();
	public static Hashtable<Integer,MonsterTemplate> monsterTemplates = new Hashtable<Integer,MonsterTemplate>();
	public static Random r=new Random(System.currentTimeMillis());	
	public boolean isMapOffline=false;
	public static Hashtable<Integer, Integer> ID_MAP_NO_HAVE_SPECIAL_REGION;
	public static Hashtable<String, CharChuyenPhieuQua>ALL_CHAR_RECEIVE_KIM_CUONG=new Hashtable<String, CharChuyenPhieuQua>();
	public static Hashtable<String, CharChuyenPhieuQua>ALL_CHAR_CHUYEN_KIM_CUONG=new Hashtable<String, CharChuyenPhieuQua>();
	public Vector<Location>localtionMap=new Vector<Location>();
	public String nameMap="";
	public int typeOfTile[],type[],w,h;
	public Item[]allItemDrop=new Item[500];
	public static final byte MONEY_XU = 0;
	public static final byte MONEY_LUONG = 1;
	public static final byte MONEY_DIEM_HD = 2;
	public static final byte MONEY_LUONG_LOCK = 3;
	public static final byte MONEY_DIEM_GIANG_SINH = 4;
	public static byte CHAT_WORLD_PRICE = 5;
	public static byte CHAT_WORLD_LEVEL = 0;
	public static boolean onSMS=true;
	public boolean isMapTrain=false;
	public Vector<DynamicEffMap>allDynamicEff=new Vector<DynamicEffMap>();
	public int maxMonster;
	
	public static Vector<CharInfo>TOP_XU=new Vector<CharInfo>();
	public static Vector<CharInfo>TOP_LUONG=new Vector<CharInfo>();
	public static Vector<CharInfo>TOP_LEVEL=new Vector<CharInfo>();
	public static Vector<CharInfo>TOP_DANH_VONG=new Vector<CharInfo>();
	public static Vector<CharInfo>TOP_HOAT_DONG=new Vector<CharInfo>();
	
	
	public int Clan_Owner = -1;
	public byte thuesuat = 0;
	public static boolean onpp = true;
	public static long timeDropNglPhiPhong = 0;
	public static boolean onoffbanghoi = true;
	public LongTru LongTru = null;
//	public static int [] ID_ITEM_NPC_TRUONG_LANG = {0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20};
	static {
		ID_MAP_NO_HAVE_SPECIAL_REGION=new Hashtable<Integer, Integer>();
		int id[]={0,1,2,3,4,5,6};
		for(int i=0;i<id.length;i++){
			ID_MAP_NO_HAVE_SPECIAL_REGION.put(id[i], id[i]);
		}

	}
	public static Position[][]ALL_POS={
		{new Position(0, 0)},//0
		{},//1
		{},//2
		{},//3
		{},//4
		{},//5
		{},//6
		{},//7
		{},//8
		{},//9
		{},//10
		{},//11
	};
	public static Vector<Item> allItemShopPet = new Vector<Item>();
	public static void initShopPet(){
		allItemShopPet.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.SO_CAP_HOANG_MANG,
				ItemTemplate.TRUNG_CAP_HOANG_MANG,
				ItemTemplate.CAO_CAP_HOANG_MANG,
				ItemTemplate.THAN_HUU,
				ItemTemplate.PHU_THAN,//5
				ItemTemplate.TIEN_KHI,
				ItemTemplate.DAI_TRI_NHUOC_NHU,
				ItemTemplate.SO_CAP_PHAN_KICK,
				ItemTemplate.TRUNG_CAP_PHAN_KICK,
				ItemTemplate.CAO_CAP_PHAN_KICK,//10
				ItemTemplate.LIEN_KICH,
				ItemTemplate.CUONG_TRANG,
				ItemTemplate.SO_CAP_HU_NHUOC,
				ItemTemplate.TRUNG_CAP_HU_NHUOC,
				ItemTemplate.CAO_CAP_HU_NHUOC,
				ItemTemplate.NGUNG_THAN,
				ItemTemplate.VAT_NGA,//17
				ItemTemplate.NGUNG_BANG,
				ItemTemplate.PHAN_DIEM,
				ItemTemplate.TU_DOC,
				ItemTemplate.KIM_CANG,
				ItemTemplate.PHONG_LOI,
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				1,
				1,//5
				1,
				1,
				1,
				1,
				1,//10
				1,
				1,
				1,
				1,
				1,
				1,
				1,//17
				1,
				1,
				1,
				1,
				1,
		};
		int price[] = new int[]{
				0,
				0,
				0,
				0,
				0,//5
				0,
				0,
				0,
				0,
				0,//10
				0,
				0,
				0,
				0,
				0,
				0,
				0,//17
				0,
				0,
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1,
				-1,//5
				-1,
				-1,
				-1,
				-1,
				-1,//10
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,//17
				-1,
				-1,
				-1,
				-1,
				-1
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemShopPet.add(item);
		}
	}
	public static Vector<Item> allItemMocHuongDinh1 = new Vector<Item>();
	public static void initMocHuongDinh1(){
		allItemMocHuongDinh1.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.TIEN_DUOC_LOAI_1,
				ItemTemplate.TRIEU_TAP_LENH,
		};
		int soluong[] = new int[]{
				1,
				1,
		};
		int price[] = new int[]{
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{	
				item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemMocHuongDinh1.add(item);
			
		}
	}
	public static Vector<Item> allItemMocHuongDinh2 = new Vector<Item>();
	public static void initMocHuongDinh2(){
		allItemMocHuongDinh2.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.TIEN_DUOC_LOAI_1,
				ItemTemplate.TIEN_DUOC_LOAI_2,
				ItemTemplate.TRIEU_TAP_LENH,
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
		};
		int price[] = new int[]{
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{	
				item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemMocHuongDinh2.add(item);
		}
	}
	public static Vector<Item> allItemMocHuongDinh3 = new Vector<Item>();
	public static void initMocHuongDinh3(){
		allItemMocHuongDinh3.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.TIEN_DUOC_LOAI_1,
				ItemTemplate.TIEN_DUOC_LOAI_2,
				ItemTemplate.TIEN_DUOC_LOAI_3,
				ItemTemplate.TRIEU_TAP_LENH,
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				1,
		};
		int price[] = new int[]{
				0,
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{	
				item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemMocHuongDinh3.add(item);
			
		}
	}
	public static Vector<Item> allItemNpcShopTamHao = new Vector<Item>();
	public static void initShopNpcTamHao(){
	}
	public static void initShopPetBlackFriday(){
		allItemNpcShopTamHao.removeAllElements();
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int day=cl.get(Calendar.DAY_OF_MONTH);
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.TRUNG_CAP_HOANG_MANG,
				ItemTemplate.CAO_CAP_HOANG_MANG,
				ItemTemplate.THAN_HUU,
				ItemTemplate.PHU_THAN,//5
				ItemTemplate.TIEN_KHI,
				ItemTemplate.DAI_TRI_NHUOC_NHU,
				ItemTemplate.TRUNG_CAP_PHAN_KICK,
				ItemTemplate.CAO_CAP_PHAN_KICK,//10
				ItemTemplate.LIEN_KICH,
				ItemTemplate.CUONG_TRANG,
				ItemTemplate.TRUNG_CAP_HU_NHUOC,
				ItemTemplate.CAO_CAP_HU_NHUOC,
				ItemTemplate.NGUNG_THAN,
				ItemTemplate.VAT_NGA,//17
				ItemTemplate.NGUNG_BANG,
				ItemTemplate.PHAN_DIEM,
				ItemTemplate.TU_DOC,
				ItemTemplate.KIM_CANG,
				ItemTemplate.PHONG_LOI,
				
				ItemTemplate.RUONG_DAI_TUONG,
				ItemTemplate.RUONG_LUC_BAO,
				
				ItemTemplate.AO_DUONG_QUA,
				ItemTemplate.AO_TIEU_LONG_NU
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				
				1,
				1,
				
				1,
				1
		};
		byte moneyType[] = new byte[]{
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				0,
				
				1,
				1,
				
				1,
				1,
		};
		int price[] = new int[]{
				5000000,
				15000000,
				10000000,
				10000000,
				10000000,
				10000000,
				5000000,
				15000000,
				10000000,
				15000000,
				5000000,
				15000000,
				10000000,
				10000000,
				15000000,
				15000000,
				15000000,
				15000000,
				15000000,
				
				20,
				3,
				
				1000,
				1000,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				
				-1,
				-1,
				
				-1,
				-1
				
		};
		boolean isSell[]={
			false,false,false,false,false,false,false,
			false,false,false,false,false,false,false,
			false,false,false,false,false,
			
			false,false,
			
			false,false
		};
		if(day==26){
			for(int i=0;i<19;i++){
				isSell[i]=true;
			}
		}else if(day==27){
			isSell[19]=true;
		}else if(day==28){
			isSell[20]=true;
			for(int i=0;i<19;i++){
				isSell[i]=true;
				price[i]/=3;
			}
		}else if(day==29){
			isSell[21]=true;
			isSell[22]=true;
		}
		
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			if(isSell[i]){
				ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
				ItemShop item = new ItemShop(itemtemplate);
				item.id = (short) (allItemNpcShopTamHao.size());
				item.quantity=soluong[i];
				item.moneyType=moneyType[i];
				if(price[i]>0){
	//				item.isItemShopSellByLuong=true;
					item.priceShop=price[i];
					item.idIconShop=idIconShopGoi[i];
				}else{
					item.priceShop=item.priceShop*soluong[i];
				}
				item.createOptionItem();
				if(item.getOption(NameOptionItem.HET_HAN)!=null){
					item.allOptionItem.remove(NameOptionItem.HET_HAN);
				}
				if(item.isRuongDaiTuong()){
					ItemOption op=new ItemOption(NameOptionItem.GIA_XU_BAN);
					op.setValue(30000000);
					item.allOptionItem.put(NameOptionItem.GIA_XU_BAN, op);
				}
				allItemNpcShopTamHao.add(item);
			}
		}
	}
	public static Vector<Item> allItemNpcShopHangNga = new Vector<Item>();
	public static void initShopNpcHangNga(){
		allItemNpcShopHangNga.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.LONG_DEN_ONG_SAO,
				ItemTemplate.LONG_DEN_HOA_SEN,
				ItemTemplate.LONG_DEN_TINH_YEU,
				ItemTemplate.LONG_DEN_HO_THE,
				ItemTemplate.LONG_DEN_SINH_MENH,
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				1,
				1,
		};
		int price[] = new int[]{
				0,
				0,
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcShopHangNga.add(item);
			
		}
	}
	public static Vector<Item> allItemNpcShopNoel = new Vector<Item>();
	public static void initShopNpcNoel(){
		allItemNpcShopNoel.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.HOA_GIANG_SINH,
				ItemTemplate.DAY_RUY_BANG,
		};
		int soluong[] = new int[]{
				1,
				10,
				1,
		};
		int price[] = new int[]{
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcShopNoel.add(item);
			
		}
	}
	public static Vector<Item> allItemNpcDoiQuaNoel = new Vector<Item>();
	public static void initShopNpcDoiQuaNoel(){
		allItemNpcDoiQuaNoel.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.HOP_QUA_GIANG_SINH_VUI_VE,
				ItemTemplate.TUI_QUA_GIANG_SINH_AM_AP,
//				ItemTemplate.VE_LAT_HINH,
				ItemTemplate.RUONG_DAI_TUONG,
				ItemTemplate.THE_MO_RONG_RUONG_DO,
				ItemTemplate.AO_DUONG_QUA,
				ItemTemplate.AO_TIEU_LONG_NU,
				ItemTemplate.TRUNG_GIANG_SINH_CAM,
				ItemTemplate.TRUNG_GIANG_SINH_XANH,
				
				ItemTemplate.PET_CHUOT_TUYET,
				ItemTemplate.KHOA_VAN_NANG,
				
		};
		int soluong[] = new int[]{
				1,
				1,
				// doi bang diem giang sinh
				1,
				1,
				1,
				1,
				1,
				1,
				1,
				
				1,
				1
		};
		int price[] = new int[]{
				0,
				0,
				//
//				30,
				50,
				30,
				5000,
				5000,
				3000,
				3000,
				
				30,
				300,
				
		};
		int money_type[] = new int[]{
				-1,// -1 la lay theo thong tin trong db
				-1,
				//
//				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				
				Char.DIEM_GIANG_SINH,
				Char.DIEM_GIANG_SINH,
				
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				//
//				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.priceShop=price[i];
			}else{
				item.priceShop=item.priceShop;
			}
			if(money_type[i]>-1)
				item.moneyType=(byte)money_type[i];
			item.createOptionItem();
			if(item.isRuongDaiTuong()){
				item.allOptionItem.remove(NameOptionItem.GIA_XU_BAN);
			}
			if(item.isAoDuongQua()||item.isAoTieuLongNu()){
				item.allOptionItem.remove(NameOptionItem.HET_HAN);
			}
			if(item.isTrungThuCuoi()){
			}
			allItemNpcDoiQuaNoel.add(item);
			
		}
	}
	public static Vector<Vector<Item>>ALL_ITEM_HAIR=new Vector<Vector<Item>>();
//	public static Vector<Item>ALL_HAIR_THIEU_LAM=new Vector<Item>()
//	public static Vector<Item>ALL_HAIR_HOA_LONG=new Vector<Item>();
//	public static Vector<Item>ALL_HAIR_THUY_LIEN=new Vector<Item>();
//	public static Vector<Item>ALL_HAIR_VO_CUC_DAO=new Vector<Item>();
//	public static Vector<Item>ALL_HAIR_MC_CHU_COC=new Vector<Item>();
	
	public static short ID_ITEM_HAIR[][]={
		{650,651,652,653,654,655,656,657,658,659,660/*, 1101,1102,1103 */},
		{661,662,663,664,665,666,667,668,669,670,671,705/*, 1089,1090,1091*/},
		{672,673,674,675,676,677,678,679,680,681,682/*, 1092,1093,1094*/},
		{683,684,685,686,687,688,689,690,691,692,693/*, 1098,1099,1100*/},
		{694,695,696,697,698,699,700,701,702,703,704/*, 1095,1096,1097*/},
	};
	public static short ID_ITEM_HAIR_NEW[][]={
		{1090,1091,1098,1099,1100,1101,1102,1103,1104,1106,1108,1110},
		{1090,1091,1098,1099,1100,1101,1102,1103,1104,1106,1108,1110},
		{1092,1093,1094,1095,1096,1097,1105,1107,1109,1111},
		{1090,1091,1098,1099,1100,1101,1102,1103,1104,1106,1108,1110},
		{1092,1093,1094,1095,1096,1097,1105,1107,1109,1111}
		/*{1101,1102,1103},
		{1089,1090,1091},
		{1092,1093,1094},
		{1098,1099,1100},
		{1095,1096,1097},*/
	};
	public static Vector<Item> allItemNpcShopThoiTrang = new Vector<Item>();
	public static void initShopNpcThoiTrang(){
		ALL_ITEM_HAIR.removeAllElements();
		allItemNpcShopThoiTrang.removeAllElements();
		ALL_ITEM_HAIR.add(new Vector<Item>());
		ALL_ITEM_HAIR.add(new Vector<Item>());
		ALL_ITEM_HAIR.add(new Vector<Item>());
		ALL_ITEM_HAIR.add(new Vector<Item>());
		ALL_ITEM_HAIR.add(new Vector<Item>());
		int[] ID_ITEM_ =new int[]{
//				ItemTemplate.PET_BACH_QUY,
//				ItemTemplate.PET_BAO_MA_VUONG,
//				ItemTemplate.PET_HUYET_MA,
//				ItemTemplate.PET_TIEU_BIEN_BUC,
//				ItemTemplate.DAU_BI_NGO,
				ItemTemplate.LAM_CHIEN_GIAP,
				ItemTemplate.XICH_CHIEN_GIAP,
//				ItemTemplate.NOEL_NAM,
//				ItemTemplate.NOEL_NU,
//				ItemTemplate.KEO_GAY,
//				ItemTemplate.NOEL_NAM,
//				ItemTemplate.NOEL_NU,
//				ItemTemplate.TIEU_TUYET_LONG,
				ItemTemplate.THOI_TRANG_SOI,
//				ItemTemplate.TRU_BAT_GIOI,
//				ItemTemplate.DUONG_TANG,
				
		};
		int soluong[] = new int[]{
				1,
				1,
//				1,
//				1,
//				1
//				1,
//				1,
//				1,
				1,
//				1,
//				1,
		};
		int price[] = new int[]{
				0,
				0,
//				0,
//				0,
//				0,
//				0,
//				0,
//				0,
//				0,
				0,
//				0,
//				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
				-1,
//				-1,
//				-1,
		};
		int size = ID_ITEM_.length;//
		if(EventNoel2019.isEventNoel()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+2];
			int soluong_temp[] = new int[ID_ITEM_.length+2];
			int price_temp[] = new int[ID_ITEM_.length+2];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+2];
			ID_ITEM_temp[0]=ItemTemplate.NOEL_NAM;
			ID_ITEM_temp[1]=ItemTemplate.NOEL_NU;
			soluong_temp[0]=1;
			soluong_temp[1]=1;
			price_temp[0]=0;
			price_temp[1]=0;
			idIconShopGoi_temp[0]=-1;
			idIconShopGoi_temp[1]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+2]=ID_ITEM_[i];
				soluong_temp[i+2]=soluong[i];
				price_temp[i+2]=price[i];
				idIconShopGoi_temp[i+2]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventTet.isEventTet()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+2];
			int soluong_temp[] = new int[ID_ITEM_.length+2];
			int price_temp[] = new int[ID_ITEM_.length+2];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+2];
			ID_ITEM_temp[0]=ItemTemplate.AO_DAI_NAM;
			ID_ITEM_temp[1]=ItemTemplate.AO_DAI_NU;
			soluong_temp[0]=1;
			soluong_temp[1]=1;
			price_temp[0]=50;
			price_temp[1]=50;
			idIconShopGoi_temp[0]=-1;
			idIconShopGoi_temp[1]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+2]=ID_ITEM_[i];
				soluong_temp[i+2]=soluong[i];
				price_temp[i+2]=price[i];
				idIconShopGoi_temp[i+2]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		for(int i=0; i< ID_ITEM_.length; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcShopThoiTrang.add(item);
			
		}
		System.out.println("tong so do thoi trang ban la :"+allItemNpcShopThoiTrang.size());
		
		
		
		for(int i=0;i<ID_ITEM_HAIR.length;i++){
			for(int j=0;j<ID_ITEM_HAIR[i].length;j++){
				ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get(ID_ITEM_HAIR[i][j]);
				ItemShop item = new ItemShop(itemtemplate);
				item.id = (short) (j);
				item.createOptionItem();
				ALL_ITEM_HAIR.get(i).add(item);
			}
//			if(isDayUseFreeHair()){
				for(int j=0;j<ID_ITEM_HAIR_NEW[i].length;j++){
					ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get(ID_ITEM_HAIR_NEW[i][j]);
					ItemShop item = new ItemShop(itemtemplate);
					item.id = (short) (j+ID_ITEM_HAIR[i].length);
					item.priceShop = 100;
					item.isItemShopSellByLuong=true;
					item.createOptionItem();
					createOpionHair(item);
					ALL_ITEM_HAIR.get(i).add(item);
				}
//			}
		}
	}
	public static short idOptionNewHair[]={NameOptionItem.SINH_LUC,NameOptionItem.NOI_LUC,NameOptionItem.HUT_SL_QUAI,NameOptionItem.TANG_ST_QUAI_PC};
	public static int valueOptionNewhair[]={3000,3000,500,1000};
	public static void createOpionHair(Item it){
		for(int i = 0; i < idOptionNewHair.length;i++){
			ItemOption op = new ItemOption(idOptionNewHair[i],valueOptionNewhair[i],0);
			it.allOptionItem.put(op.getIDname(), op);
		}
	}
	public static boolean isDayUseFreeHair(){
		return Char.getDayTime(0).compareTo("2019-01-25 23:59:00")<=0;
	}
	public static Vector<Item> allItemNpcShopPhuThuy = new Vector<Item>();
	public static void initShopNpcPhuThuy(){
		allItemNpcShopPhuThuy.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.PET_BACH_QUY,
				ItemTemplate.PET_BAO_MA_VUONG,
				ItemTemplate.PET_HUYET_MA,
				ItemTemplate.PET_TIEU_BIEN_BUC,
//				ItemTemplate.LAM_CHIEN_GIAP,
//				ItemTemplate.XICH_CHIEN_GIAP,
				ItemTemplate.DAU_BI_NGO,
				ItemTemplate.BI_NGO_CHIEN_TRUONG,
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				1,
//				1,
//				1,
				1,
				1,
		};
		int price[] = new int[]{
				0,
				0,
				0,
				0,
//				0,
//				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1,
//				-1,
//				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.DAU_BI_NGO){
					item.priceShop=item.priceShop*soluong[i]*2;
				}else
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcShopPhuThuy.add(item);
			
		}
	}
	public static Vector<Item> allItemNpcNgonHy = new Vector<Item>();
	public static void initShopNpcNgonHy(){
		allItemNpcChienTruong.removeAllElements();
		int[] ID_ITEM_ =new int[]{
//				ItemTemplate.LONG_LUC_HOAN,
//				ItemTemplate.KHANG_THE_HOAN,
//				ItemTemplate.LENH_BAI_CT,
//				ItemTemplate.BAY_DIA_HOA,
				
				ItemTemplate.RUONG_AN_UI,
				ItemTemplate.RUONG_BINH_SY,
				ItemTemplate.RUONG_HIEU_UY,
				ItemTemplate.RUONG_THONG_LINH,
				ItemTemplate.RUONG_PHO_TUONG,
				ItemTemplate.RUONG_DAI_TUONG,
				ItemTemplate.RUONG_LUC_BAO,
				
//				517,516,515,514,513,512
		};
		int soluong[] = new int[]{
//				1,
//				1,
//				1,
//				1,
				
				1,
				1,
				1,
				1,
				1,
				1,
				1,
		};
		int price[] = new int[]{
//				0,
//				0,
//				0,
//				0,
				
				0,
				0,
				0,
				0,
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
//				-1,
//				-1,
//				-1,
//				-1,
				
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcNgonHy.add(item);
		}
	}
	
	public static Vector<Item> allItemNpcChienTruong = new Vector<Item>();
	public static void initShopNpcChienTruong(){
		allItemNpcChienTruong.removeAllElements();
		int[] ID_ITEM_ =new int[]{
//				ItemTemplate.MAU_CT,ItemTemplate.MAU_CT,
				
//				ItemTemplate.SINH_MENH_HOAN,
				ItemTemplate.LONG_LUC_HOAN,
//				ItemTemplate.MINH_MAN_HOAN,
				
				ItemTemplate.KHANG_THE_HOAN,
//				ItemTemplate.TRUY_ANH_HOAN,
				
//				ItemTemplate.THO_PHONG_HOAN,
//				ItemTemplate.BANG_PHONG_HOAN,
//				ItemTemplate.HOA_PHONG_HOAN,
//				ItemTemplate.VAT_PHONG_HOAN,
//				ItemTemplate.DOC_PHONG_HOAN,
				
//				ItemTemplate.CHIEN_CO,
				ItemTemplate.LENH_BAI_CT,
				ItemTemplate.BAY_DIA_HOA
		};
		int soluong[] = new int[]{
//				10,200,
//				1,
				1,
//				1,
				1,
//				1,
				
//				1,
//				1,
//				1,
//				1,
//				1,
				
//				1,
				1,
				1
		};
		int price[] = new int[]{
//				0,0,
//				0,
				0,
//				0,
				0,
//				0,
//				0,
//				0,
//				0,
//				0,
//				0,
//				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
//				-1,-1,
//				-1,
				-1,
//				-1,
				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
				-1,
				-1
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcChienTruong.add(item);
		}
	}
	public static Vector<Item> allItemShopPhiPhong = new Vector<Item>();
	public static void initShopNpcPhiPhong(){
		allItemShopPhiPhong.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.THUOC_NHUOM_TONG_HOP,
				
//				ItemTemplate.KIM_KHAU_WHITE,ItemTemplate.KIM_KHAU_WHITE,
//				ItemTemplate.KIM_KHAU_BLUE,ItemTemplate.KIM_KHAU_BLUE,
//				ItemTemplate.KIM_KHAU_YELLOW,ItemTemplate.KIM_KHAU_YELLOW,
//				ItemTemplate.KIM_KHAU_VIOLET,ItemTemplate.KIM_KHAU_VIOLET,
//				ItemTemplate.KIM_KHAU_ORANGE,ItemTemplate.KIM_KHAU_ORANGE,
//				
//				ItemTemplate.CHI_WHITE,ItemTemplate.CHI_WHITE,
//				ItemTemplate.CHI_BLUE,ItemTemplate.CHI_BLUE,
//				ItemTemplate.CHI_YELLOW,ItemTemplate.CHI_YELLOW,
//				ItemTemplate.CHI_VIOLET,ItemTemplate.CHI_VIOLET,
//				ItemTemplate.CHI_ORANGE,ItemTemplate.CHI_ORANGE,
		};
		int soluong[] = new int[]{
				5,
				
//				1,5,
//				1,5,
//				1,5,
//				1,5,
//				1,5,
//				
//				1,5,
//				1,5,
//				1,5,
//				1,5,
//				1,5,
		};
		int price[] = new int[]{
				0,
				
//				0,0,
//				0,0,
//				0,0,
//				0,0,
//				0,0,
//				
//				0,0,
//				0,0,
//				0,0,
//				0,0,
//				0,0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				
//				-1,-1,
//				-1,-1,
//				-1,-1,
//				-1,-1,
//				-1,-1,
//				
//				-1,-1,
//				-1,-1,
//				-1,-1,
//				-1,-1,
//				-1,-1,
				
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else
				item.priceShop=item.priceShop*soluong[i];
			item.createOptionItem();
			allItemShopPhiPhong.add(item);
		}
	}
	public static Vector<Item> allItemNpcLucUy = new Vector<Item>();
	public static void initShopNpcLucUy(){
		allItemNpcLucUy.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.DA_CHUYEN_HOA_1,
				ItemTemplate.DA_CHUYEN_HOA_2,
				ItemTemplate.DA_CHUYEN_HOA_3,
				//item binh thuong
				0,1,2,
				12,3,8,18,63,61,//tlt
				11,4,16,19,62,57, //hlb
				10,5,14,20,66,58, // vcd
				9,6,15,21,55,59, // tlv
				7,13,17,22,56,60,// mcc
				87,88,84,85
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				//
				1,1,1,
				1,1,1,1,1,1,//tlt
				1,1,1,1,1,1, //hlb
				1,1,1,1,1,1, // vcd
				1,1,1,1,1,1, // tlv
				1,1,1,1,1,1,// mcc
				1,1,1,1
		};
		int price[] = new int[]{
				0,
				0,
				0,
				0,0,0,
				0,0,0,0,0,0,//tlt
				0,0,0,0,0,0, //hlb
				0,0,0,0,0,0, // vcd
				0,0,0,0,0,0, // tlv
				0,0,0,0,0,0,// mcc
				0,0,0,0
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1,-1,-1,
				-1,-1,-1,-1,-1,-1,//tlt
				-1,-1,-1,-1,-1,-1, //hlb
				-1,-1,-1,-1,-1,-1, // vcd
				-1,-1,-1,-1,-1,-1, // tlv
				-1,-1,-1,-1,-1,-1,// mcc
				-1,-1,-1,-1
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else
				item.priceShop=item.priceShop*soluong[i];
			item.createOptionItem();
			allItemNpcLucUy.add(item);
		}
	}
	public static Vector<Item> allItemNpcTieuDoiTruong = new Vector<Item>();
	public static void initShopNpcTieuDoiTruong(){
		allItemNpcTieuDoiTruong.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.NGAN_BAI_STLD,
				ItemTemplate.KIM_BAI_STLD,
				ItemTemplate.CHIA_KHOA_BAC,
				ItemTemplate.CHIA_KHOA_VANG
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				1
		};
		int price[] = new int[]{
				0,
				0,
				0,
				0
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				-1
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else
				item.priceShop=item.priceShop*soluong[i];
			item.createOptionItem();
			allItemNpcTieuDoiTruong.add(item);
		}
	}
	public static Vector<Item> allItemShopAn = new Vector<Item>();
	public static void initShopNpcThuThanh(){
		allItemShopAn.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				
				ItemTemplate.MANH_AN_HV_5_YELLOW,ItemTemplate.MANH_AN_HV_5_YELLOW,
				ItemTemplate.MANH_AN_TL_5_YELLOW,ItemTemplate.MANH_AN_TL_5_YELLOW,
				ItemTemplate.MANH_AN_BH_5_YELLOW,ItemTemplate.MANH_AN_BH_5_YELLOW,
				ItemTemplate.MANH_AN_CT_5_YELLOW,ItemTemplate.MANH_AN_CT_5_YELLOW,
				
				ItemTemplate.MANH_AN_HV_5_VIOLET,ItemTemplate.MANH_AN_HV_5_VIOLET,
				ItemTemplate.MANH_AN_TL_5_VIOLET,ItemTemplate.MANH_AN_TL_5_VIOLET,
				ItemTemplate.MANH_AN_BH_5_VIOLET,ItemTemplate.MANH_AN_BH_5_VIOLET,
				ItemTemplate.MANH_AN_CT_5_VIOLET,ItemTemplate.MANH_AN_CT_5_VIOLET,
				
				ItemTemplate.MANH_AN_HV_5_WHITE,
				ItemTemplate.MANH_AN_TL_5_WHITE,
				ItemTemplate.MANH_AN_BH_5_WHITE,
				ItemTemplate.MANH_AN_CT_5_WHITE,

				
				ItemTemplate.MANH_AN_HV_6_YELLOW,ItemTemplate.MANH_AN_HV_6_YELLOW,
				ItemTemplate.MANH_AN_TL_6_YELLOW,ItemTemplate.MANH_AN_TL_6_YELLOW,
				ItemTemplate.MANH_AN_BH_6_YELLOW,ItemTemplate.MANH_AN_BH_6_YELLOW,
				ItemTemplate.MANH_AN_CT_6_YELLOW,ItemTemplate.MANH_AN_CT_6_YELLOW,
				
				ItemTemplate.MANH_AN_HV_6_VIOLET,ItemTemplate.MANH_AN_HV_6_VIOLET,
				ItemTemplate.MANH_AN_TL_6_VIOLET,ItemTemplate.MANH_AN_TL_6_VIOLET,
				ItemTemplate.MANH_AN_BH_6_VIOLET,ItemTemplate.MANH_AN_BH_6_VIOLET,
				ItemTemplate.MANH_AN_CT_6_VIOLET,ItemTemplate.MANH_AN_CT_6_VIOLET,
				
				ItemTemplate.MANH_AN_HV_6_WHITE,
				ItemTemplate.MANH_AN_TL_6_WHITE,
				ItemTemplate.MANH_AN_BH_6_WHITE,
				ItemTemplate.MANH_AN_CT_6_WHITE,
		};
		int soluong[] = new int[]{
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,
				1,
				1,
				1,
				
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,
				1,
				1,
				1,
		};
		int price[] = new int[]{
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,
				0,
				0,
				0,
				
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,
				-1,
				-1,
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else
				item.priceShop=item.priceShop*soluong[i];
			item.createOptionItem();
			allItemShopAn.add(item);
		}
	}
	public static void initShopNpc()
	{
		MINUTE_STOP_PK=(byte)(r.nextInt(10)+40);
		allItemNpcShopDefault.removeAllElements();
		if(EventTrungThu.isEventTrungThu()){
			initShopNpcHangNga();
		}
		if(EventNoel2019.isEventNoel()){
			initShopNpcNoel();
			initShopNpcDoiQuaNoel();
		}
		if(Char.isEventBlackFriday()){
			initShopPetBlackFriday();
		}
		if(!EventTrungThu.isFinishEventTrungThu()){
			RequestNPCInfoHandler.POS_NPC_IN_MAP[RequestNPCInfoHandler.NPC_HANG_NGA]=new short[]{0,16,28}; 
		}
		if(EventHalloween.isEventHalloween()){
			initShopNpcPhuThuy();
		}
		initShopNpcNgonHy();
		initMocHuongDinh1();
		initMocHuongDinh2();
		initMocHuongDinh3();
		initShopNpcThoiTrang();
		initShopNpcChienTruong();
		initShopNpcThuThanh();
		initShopNpcLucUy();
		initShopNpcPhiPhong();
		initShopNpcTieuDoiTruong();
		initShopLuongLock();
		initShopPet();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.NGU_TINH_BUA,
				ItemTemplate.TUI_NHAT_NGOC,
				ItemTemplate.BAN_CO_PHU,
				ItemTemplate.BUA_VE_LANG,
//				ItemTemplate.UY_THAC_LENH,
//				ItemTemplate.UY_THAC_LENH_CAO_CAP,
//				ItemTemplate.TIEU_TUYET_LONG,
//				ItemTemplate.PET_CUU_VI_HO,
				ItemTemplate.BINH_HO_LO,
//				ItemTemplate.TIEN_DAN_TET,
				//event giang sinh
//				ItemTemplate.TIEU_TUYET_LONG,
//				ItemTemplate.LONG_DEN_MAT_TROI,
//				ItemTemplate.LONG_DEN_SINH_MENH,
//				ItemTemplate.LONG_DEN_HO_THE,
//				ItemTemplate.TUAN_LOC,
//				ItemTemplate.KEO_GAY,
				//item 20-11
//				ItemTemplate.LONG_DEN_HOA_SEN,
//				ItemTemplate.LONG_DEN_BI_NGO,
//				ItemTemplate.LONG_DEN_DI_THU,
				//
//				ItemTemplate.CHIA_MA_QUAI,
				ItemTemplate.TIEU_XA_LENH_X2,
				ItemTemplate.TIEU_XA_LENH_X3,
				ItemTemplate.HP_NGUA_VAN_TIEU,
				
				ItemTemplate.LENH_BAI_DOI_TIEU,
				ItemTemplate.LENH_BAI_DOI_TIEU_CAO_CAP,
				ItemTemplate.LENH_BAI_VAN_TIEU,
//				ItemTemplate.THU_CHUC_NU,
//				ItemTemplate.THU_CHUC_NU,
				ItemTemplate.THIEN_LY_MA,
				//hp moi
//				ItemTemplate.HP_10,
				//THuc an pet
//				ItemTemplate.PHIPHONG_WC,//15 ngay
//				ItemTemplate.PHIPHONG_WC,//30 ngay
				ItemTemplate.THUC_AN_SO_CAP,
				ItemTemplate.THUC_AN_TRUNG_CAP,
				ItemTemplate.THUC_AN_CAO_CAP,
				//day thung
				ItemTemplate.DAY_THUNG,
				//
//				ItemTemplate.HOA_HONG,
				//ruong nguyen lieu pp
				ItemTemplate.RUONG_LUC_BAO,
				ItemTemplate.TUI_HANH_TRANG,
				
				// pet
//				ItemTemplate.TIEU_TUYET_LONG,
//				ItemTemplate.KEO_GAY,
//				ItemTemplate.KEO_GAY,
//				ItemTemplate.PET_CUU_VI_HO,
//				ItemTemplate.PET_HOA_TUOC,
				
				///
				125,125,126,126,127,127,128,128,
				187,188,ItemTemplate.BUA_DIET_MA,ItemTemplate.DAO_TIEN,
				125,126,127,128,
				ItemTemplate.HP_TO,ItemTemplate.MP_TO,// ban bang xu
				ItemTemplate.HP_TO,ItemTemplate.MP_TO,// bang bang luong
				// thuc an
				ItemTemplate.KEO_HO_LO,
				ItemTemplate.BANH_U,
//				ItemTemplate.COM_GA,
				ItemTemplate.COM_GA,
//				ItemTemplate.HEO_QUAY,
				ItemTemplate.HEO_QUAY,
				// ve lat hinh
//				ItemTemplate.VE_LAT_HINH,// xu
				ItemTemplate.VE_LAT_HINH,// luong
				ItemTemplate.VE_LAT_HINH,// gói
				ItemTemplate.X50_BY_TIME,
				// long den tha
//				ItemTemplate.LONG_DEN_THA,// ban bang xu binh thuong
//				ItemTemplate.LONG_DEN_THA,// ban bang luong
				ItemTemplate.VE_BAN_HANG,
				// item bang hoi
				ItemTemplate.X2_BY_TIME,
				// ky uc lenh
				ItemTemplate.BUA_QUAY_LAI,
		};
		int soluong[] = new int[]{
				1,
				1,
				1,
				10,
//				1,
//				1,
//				1,
//				1,
				1,
//				1,
				//event giang sinh
//				1,
//				1,
//				1,
//				1,
//				1,
//				10,
				//item 20-11
//				1,
//				1,
//				1,
				//
//				1,
				1,
				1,
				1,
				1,
				1,
				1,
//				10,
//				10,
				1,
//				1,
//				1,
//				100,
				//thuc an pet
				1,
				1,
				1,
				1,
				//
//				1,
				//ruong pp
				1,
				1,
				// pet
//				1,
//				1,
//				10,
//				1,
//				1,
				////
				1  ,200,1  ,200,1  ,200,1  ,200,
				1  ,1  ,10,1,
				300,300,300,300,
				200,200,
				300,300,
				// thuc an
				1,
				1,
//				3,
				1,
//				3,
				1,
				// ve lat hinh
//				1,
				1,
				5,
				1,
				// long den tha
//				1,
//				5,
				10,
				// item bang hoi
				1,
				//
				1,
				
		};
		int price[] = new int[]{
				0,
				0,
				0,
				2,
//				0,
//				0,
//				0,
//				0,
				0,
//				0,
				//event giang sinh
//				50,
//				50,
//				50,
//				50,
//				50,
//				0,
				//item 20-11
//				1000,
//				1000,
//				1000,
				//
//				0,
				0,
				0,
				0,
				0,
				0,
				0,
//				0,
//				4,
				0,
//				0,
//				50,
//				10,
				0,
				0,
				0,
				0,
				//
//				0,
//				 ruong pp
				0,
				0,
				// pet
//				0,
//				0,
//				2,
//				0,
//				0,
				///
				0,0,0,0,0,0,0,0,
				0,0,0,0,
				4,6,4,6,
				0,0,
				8,8,
				// thuc an
				0,
				0,
//				12,
				0,
//				25,
				0,
				// ve lat hinh
//				0,
				2,
				8,
				0,
				// long den tha
//				0,
//				10,
				5,
				// item bang hoi
				0,
				//
				0,
				
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
				-1,
				321,
//				-1,
//				-1,
//				-1,
//				-1,
				-1,
//				-1,
				//event giang sinh
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
				//item 20-11
//				-1,
//				-1,
//				-1,
				//
//				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
				-1,
//				-1,
//				741,
				-1,
//				-1,
//				-1,
				//thuc an pet
				-1,
				-1,
				-1,
				-1,
				//
//				-1,
				//ruong pp
				-1,
				-1,
				// pet
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
				//
				-1,-1,-1,-1,-1,-1,-1,-1,
				-1,-1,-1,-1,
				380,381,376,377,
				-1,-1,
				382,378,
				// thuc an
				-1,
				-1,
//				414,
				-1,
//				413,
				-1,
				// ve lat hinh
//				-1,
				386,
				387,
				-1,
				// long den tha
//				-1,
//				419,
				388,
				// item bang hoi
				-1,
				//
				-1,
		};
		if(EventHalloween.isEventHalloween()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.CHIA_MA_QUAI;
			soluong_temp[0]=1;
			price_temp[0]=0;
			idIconShopGoi_temp[0]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventTrungThu.isEventTrungThu()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.LONG_DEN_THA;
			soluong_temp[0]=5;
			price_temp[0]=10;
			idIconShopGoi_temp[0]=419;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventTet.isEventTet()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.TIEN_DAN_TET;
			soluong_temp[0]=1;
			price_temp[0]=0;
			idIconShopGoi_temp[0]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(true/*isOpenEventVuotaiHangDong()*/){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+3];
			int soluong_temp[] = new int[ID_ITEM_.length+3];
			int price_temp[] = new int[ID_ITEM_.length+3];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+3];
			ID_ITEM_temp[0]=ItemTemplate.MANH_BAN_DO_KHO_BAU_2;
			ID_ITEM_temp[1]=ItemTemplate.MANH_BAN_DO_KHO_BAU_3;
			ID_ITEM_temp[2]=ItemTemplate.BAN_DO_KHO_BAU;
			soluong_temp[0]=1;
			soluong_temp[1]=5;
			soluong_temp[2]=1;
			price_temp[0]=0;
			price_temp[1]=10;
			price_temp[2]=0;
			idIconShopGoi_temp[0]=-1;
			idIconShopGoi_temp[1]=852;
			idIconShopGoi_temp[2]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+3]=ID_ITEM_[i];
				soluong_temp[i+3]=soluong[i];
				price_temp[i+3]=price[i];
				idIconShopGoi_temp[i+3]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(TeamServer.isServerKimLong()||TeamServer.isServerLocal()||TeamServer.isServerHoaLong()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+2];
			int soluong_temp[] = new int[ID_ITEM_.length+2];
			int price_temp[] = new int[ID_ITEM_.length+2];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+2];
			ID_ITEM_temp[0]=ItemTemplate.UY_THAC_LENH;
			ID_ITEM_temp[1]=ItemTemplate.UY_THAC_LENH_CAO_CAP;
			soluong_temp[0]=1;
			soluong_temp[1]=1;
			price_temp[0]=0;
			price_temp[1]=0;
			idIconShopGoi_temp[0]=-1;
			idIconShopGoi_temp[1]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+2]=ID_ITEM_[i];
				soluong_temp[i+2]=soluong[i];
				price_temp[i+2]=price[i];
				idIconShopGoi_temp[i+2]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventNguuLangChucNu.isEventGioTo()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+2];
			int soluong_temp[] = new int[ID_ITEM_.length+2];
			int price_temp[] = new int[ID_ITEM_.length+2];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+2];
			ID_ITEM_temp[0]=ItemTemplate.COM_NEP;
			ID_ITEM_temp[1]=ItemTemplate.BANH_CHUNG;
			soluong_temp[0]=10;
			soluong_temp[1]=10;
			price_temp[0]=30;
			price_temp[1]=0;
			idIconShopGoi_temp[0]=-1;
			idIconShopGoi_temp[1]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+2]=ID_ITEM_[i];
				soluong_temp[i+2]=soluong[i];
				price_temp[i+2]=price[i];
				idIconShopGoi_temp[i+2]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventNguuLangChucNu.isEventNguuLangChucNu()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+2];
			int soluong_temp[] = new int[ID_ITEM_.length+2];
			int price_temp[] = new int[ID_ITEM_.length+2];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+2];
			ID_ITEM_temp[0]=ItemTemplate.THU_CHUC_NU;
			ID_ITEM_temp[1]=ItemTemplate.THU_CHUC_NU;
			soluong_temp[0]=10;
			soluong_temp[1]=10;
			price_temp[0]=0;
			price_temp[1]=4;
			idIconShopGoi_temp[0]=-1;
			idIconShopGoi_temp[1]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+2]=ID_ITEM_[i];
				soluong_temp[i+2]=soluong[i];
				price_temp[i+2]=price[i];
				idIconShopGoi_temp[i+2]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=5;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			if(item.isTieuTuyetLong()||item.isCuuViHo())
				item.createOptionPet();
			else
			item.createOptionItem();
			
			allItemNpcShopDefault.add(item);
		}
		debugLogItem825AfterShopInit();
	}

	/** Temporary diagnostics for tracing the World Cup Phi Phong shop preview. */
	private static void debugLogItem825AfterShopInit() {
		ItemTemplate template = All_ITEM_TEMPLATE.get((short) 825);
		System.out.println("[ITEM825][TEMPLATE] " + (template == null ? "NOT FOUND" :
				"id=" + template.idTemplate + ", name=" + template.name + ", type=" + template.type
				+ ", idPart=" + template.idPart + ", level=" + template.level + ", color=" + template.color
				+ ", gender=" + template.gender + ", clazz=" + template.charClass + ", idIcon=" + template.idIcon
				+ ", price=" + template.priceShop + ", tExpire=" + template.tExpire + ", cat=" + template.cat
				+ ", moneyType=" + template.moneyType + ", idEff=" + template.idEff + ", iditemUp=" + template.iditemUp
				+ ", idpartLeg=" + template.idpartLeg + ", arrayPart=" + java.util.Arrays.toString(template.arrayPart)
				+ ", templateOptions=" + template.options.size()));
		if (template != null) {
			for (ItemOption option : template.options) {
				System.out.println("[ITEM825][TEMPLATE_OPTION] id=" + option.getIDname() + ", value=" + option.getValue()
						+ ", value2=" + option.getValue2() + ", value3=" + option.getValue3());
			}
			for (int i = 0; i < template.dXYPhiPhong.length; i++) {
				System.out.println("[ITEM825][DXY] class=" + i + ", values=" + java.util.Arrays.toString(template.dXYPhiPhong[i]));
			}
		}

		Vector<Item>[] shopLists = new Vector[] {
				allItemNpcShopDefault, allItemNpcTruongLang, allItemNpcTienNu, allItemShopPet,
				allItemMocHuongDinh1, allItemMocHuongDinh2, allItemMocHuongDinh3,
				allItemNpcShopTamHao, allItemNpcShopHangNga, allItemNpcShopNoel,
				allItemNpcDoiQuaNoel, allItemNpcShopThoiTrang, allItemNpcShopPhuThuy,
				allItemNpcNgonHy, allItemNpcChienTruong, allItemShopPhiPhong,
				allItemNpcLucUy, allItemNpcTieuDoiTruong, allItemShopAn, allItemShopLuongLock
		};
		String[] shopNames = {
				"default", "truongLang", "tienNu", "pet", "mocHuong1", "mocHuong2", "mocHuong3",
				"tamHao", "hangNga", "noel", "doiQuaNoel", "thoiTrang", "phuThuy", "ngonHy",
				"chienTruong", "phiPhong", "lucUy", "tieuDoiTruong", "an", "luongLock"
		};
		int found = 0;
		for (int listIndex = 0; listIndex < shopLists.length; listIndex++) {
			Vector<Item> list = shopLists[listIndex];
			if (list == null) continue;
			for (Item item : list) {
				if (item == null || item.getIdTemplate() != 825) continue;
				found++;
				System.out.println("[ITEM825][SHOP_ITEM] list=" + shopNames[listIndex] + ", shopId=" + item.id
						+ ", templateId=" + item.getIdTemplate() + ", name=" + item.getName()
						+ ", type=" + item.getTypeTemplate() + ", level=" + item.getLevel()
						+ ", plus=" + item.getPlus() + ", color=" + item.getColorItem()
						+ ", quantity=" + item.getQuantity() + ", price=" + item.priceShop
						+ ", moneyType=" + item.getMoneyType() + ", isPhiPhongWC=" + item.isPhiPhongWC()
						+ ", optionCount=" + item.getAllOption().size());
				for (ItemOption option : item.getAllOption().values()) {
					System.out.println("[ITEM825][SHOP_OPTION] list=" + shopNames[listIndex]
							+ ", id=" + option.getNameOption() + ", value=" + option.getValue()
							+ ", value2=" + option.getValue2() + ", value3=" + option.getValue3());
				}
			}
		}
		System.out.println("[ITEM825][SHOP_SCAN] matchingShopItems=" + found);
	}

	public static void initShopHairNpc()
	{
		int[] ID_ITEM_ =new int[]{
				125,125,126,126,127,127,128,128,
				187,188,ItemTemplate.BUA_DIET_MA,ItemTemplate.DAO_TIEN,
				125,126,127,128,
				ItemTemplate.HP_TO,ItemTemplate.MP_TO,// ban bang xu
				ItemTemplate.HP_TO,ItemTemplate.MP_TO,// bang bang luong
				ItemTemplate.VE_LAT_HINH,// xu
				ItemTemplate.VE_LAT_HINH,// luong
				ItemTemplate.VE_LAT_HINH,// gói
				ItemTemplate.X50_BY_TIME,
//				ItemTemplate.VE_BAN_HANG,
				// item bang hoi
				ItemTemplate.X2_BY_TIME,
		};
		int soluong[] = new int[]{
				1  ,200,1  ,200,1  ,200,1  ,200,
				1  ,1  ,10,10,
				300,300,300,300,
				200,200,
				300,300,
				1,
				1,
				5,
				1,
//				10,
				// item bang hoi
				1,
		};
		int price[] = new int[]{
				0,0,0,0,0,0,0,0,
				0,0,0,0,
				4,6,4,6,
				0,0,
				8,8,
				0,
				5,
				20,
				0,
//				2,
				// item bang hoi
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,-1,-1,-1,-1,-1,-1,-1,
				-1,-1,-1,-1,
				380,381,376,377,
				-1,-1,
				382,378,
				-1,
				386,
				387,
				-1,
//				388,
				// item bang hoi
				-1,
		};
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			if(price[i]>0){
				item.isItemShopSellByLuong=true;
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=2;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			item.createOptionItem();
			allItemNpcShopDefault.add(item);
			
		}

	}
	
	public static Vector<Item> allItemShopLuongLock = new Vector<Item>();
	public static void initShopLuongLock()
	{
		allItemShopLuongLock.removeAllElements();
		int[] ID_ITEM_ =new int[]{
				ItemTemplate.BAN_DO_KHO_BAU,
				ItemTemplate.TUI_NHAT_NGOC,
//				ItemTemplate.TIEU_TUYET_LONG,
//				ItemTemplate.PET_CUU_VI_HO,
				ItemTemplate.BINH_HO_LO,
//				ItemTemplate.TIEN_DAN_TET,
//				ItemTemplate.CHIA_MA_QUAI,
//				ItemTemplate.PET_BACH_QUY,
//				ItemTemplate.PET_BAO_MA_VUONG,
//				ItemTemplate.PET_HUYET_MA,
//				ItemTemplate.PET_TIEU_BIEN_BUC,
//				ItemTemplate.BI_NGO_CHIEN_TRUONG,
				ItemTemplate.DA_CHUYEN_HOA_1,
				ItemTemplate.DA_CHUYEN_HOA_2,
				ItemTemplate.DA_CHUYEN_HOA_3,
				ItemTemplate.THUC_AN_SO_CAP,			
				ItemTemplate.BUA_DIET_MA,ItemTemplate.DAO_TIEN,
				ItemTemplate.HP_TO,ItemTemplate.MP_TO,
//				ItemTemplate.COM_GA,
				ItemTemplate.HEO_QUAY,
				ItemTemplate.VE_BAN_HANG,
				ItemTemplate.BUA_QUAY_LAI,
				ItemTemplate.DAY_THUNG,
				// Manh an
				ItemTemplate.MANH_AN_HV_5_YELLOW,ItemTemplate.MANH_AN_HV_5_YELLOW,
				ItemTemplate.MANH_AN_TL_5_YELLOW,ItemTemplate.MANH_AN_TL_5_YELLOW,
				ItemTemplate.MANH_AN_BH_5_YELLOW,ItemTemplate.MANH_AN_BH_5_YELLOW,
				ItemTemplate.MANH_AN_CT_5_YELLOW,ItemTemplate.MANH_AN_CT_5_YELLOW,
				
				ItemTemplate.MANH_AN_HV_5_VIOLET,ItemTemplate.MANH_AN_HV_5_VIOLET,
				ItemTemplate.MANH_AN_TL_5_VIOLET,ItemTemplate.MANH_AN_TL_5_VIOLET,
				ItemTemplate.MANH_AN_BH_5_VIOLET,ItemTemplate.MANH_AN_BH_5_VIOLET,
				ItemTemplate.MANH_AN_CT_5_VIOLET,ItemTemplate.MANH_AN_CT_5_VIOLET,
				
				ItemTemplate.MANH_AN_HV_5_WHITE,
				ItemTemplate.MANH_AN_TL_5_WHITE,
				ItemTemplate.MANH_AN_BH_5_WHITE,
				ItemTemplate.MANH_AN_CT_5_WHITE,

				
				ItemTemplate.MANH_AN_HV_6_YELLOW,ItemTemplate.MANH_AN_HV_6_YELLOW,
				ItemTemplate.MANH_AN_TL_6_YELLOW,ItemTemplate.MANH_AN_TL_6_YELLOW,
				ItemTemplate.MANH_AN_BH_6_YELLOW,ItemTemplate.MANH_AN_BH_6_YELLOW,
				ItemTemplate.MANH_AN_CT_6_YELLOW,ItemTemplate.MANH_AN_CT_6_YELLOW,
				
				ItemTemplate.MANH_AN_HV_6_VIOLET,ItemTemplate.MANH_AN_HV_6_VIOLET,
				ItemTemplate.MANH_AN_TL_6_VIOLET,ItemTemplate.MANH_AN_TL_6_VIOLET,
				ItemTemplate.MANH_AN_BH_6_VIOLET,ItemTemplate.MANH_AN_BH_6_VIOLET,
				ItemTemplate.MANH_AN_CT_6_VIOLET,ItemTemplate.MANH_AN_CT_6_VIOLET,
				
				ItemTemplate.MANH_AN_HV_6_WHITE,
				ItemTemplate.MANH_AN_TL_6_WHITE,
				ItemTemplate.MANH_AN_BH_6_WHITE,
				ItemTemplate.MANH_AN_CT_6_WHITE,
		};
		int soluong[] = new int[]{
				1,
				10,
//				1,
//				1,
				1,
//				1,
				//event halloween
//				1,
//				1,
//				1,
//				1,
//				1,
//				1,
				//
				1,
				1,
				1,
				1,
				10,1,
				300,300,
//				1,
				1,
				10,
				1,
				1,
				// Manh an
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,
				1,
				1,
				1,
				
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,5,
				1,5,
				1,5,
				1,5,
				
				1,
				1,
				1,
				1,
		};
		int price[] = new int[]{
				15,
				20,
//				100,
//				100,
				100,
//				20,
				//event halloween
//				4,
//				30,
//				30,
//				30,
//				30,
//				10,
				///
				50,
				100,
				500,
				3,
				5,2,
				8,8,
//				10,
				5,
				5,
				2,
				70,
				// manh an
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,
				0,
				0,
				0,
				
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,0,
				0,0,
				0,0,
				0,0,
				
				0,
				0,
				0,
				0,
		};
		short idIconShopGoi[] = new short[]{
				-1,
				-1,
//				-1,
//				-1,
				-1,
//				-1,
				//event halloween
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
//				-1,
				////
				-1,
				-1,
				-1,
				-1,
				-1,-1,
				382,378,
//				-1,
				-1,
				-1,
				-1,
				-1,
				// manh an
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
				-1,-1,
		};
		
		if(EventHalloween.isEventHalloween()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.CHIA_MA_QUAI;
			soluong_temp[0]=1;
			price_temp[0]=30;
			idIconShopGoi_temp[0]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventTet.isEventTet()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.TIEN_DAN_TET;
			soluong_temp[0]=1;
			price_temp[0]=50;
			idIconShopGoi_temp[0]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventTrungThu.isEventTrungThu()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.LONG_DEN_THA;
			soluong_temp[0]=5;
			price_temp[0]=25;
			idIconShopGoi_temp[0]=419;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		if(EventNguuLangChucNu.isEventGioTo()){
			int[] ID_ITEM_temp=new int[ID_ITEM_.length+1];
			int soluong_temp[] = new int[ID_ITEM_.length+1];
			int price_temp[] = new int[ID_ITEM_.length+1];
			short idIconShopGoi_temp[] = new short[ID_ITEM_.length+1];
			ID_ITEM_temp[0]=ItemTemplate.COM_NEP;
			soluong_temp[0]=10;
			price_temp[0]=50;
			idIconShopGoi_temp[0]=-1;
			for(int i=0;i<ID_ITEM_.length;i++){
				ID_ITEM_temp[i+1]=ID_ITEM_[i];
				soluong_temp[i+1]=soluong[i];
				price_temp[i+1]=price[i];
				idIconShopGoi_temp[i+1]=idIconShopGoi[i];
			}
			ID_ITEM_=ID_ITEM_temp;
			soluong=soluong_temp;
			price=price_temp;
			idIconShopGoi=idIconShopGoi_temp;
		}
		int size = ID_ITEM_.length;// 
		for(int i=0; i< size; i++)
		{
			ItemTemplate itemtemplate=Map.All_ITEM_TEMPLATE.get((short)ID_ITEM_[i]);
			ItemShop item = new ItemShop(itemtemplate);
			item.id = (short) (i);
			item.quantity=soluong[i];
			item.lock = 1;
			item.isItemLuongLock=true;
			if(price[i]>0){
				item.priceShop=price[i];
				item.idIconShop=idIconShopGoi[i];
			}else{
				if(ID_ITEM_[i]==ItemTemplate.BUA_DIET_MA)
					item.priceShop=10;
				else
					item.priceShop=item.priceShop*soluong[i];
			}
			if(item.isCuuViHo()||item.isTieuTuyetLong())
				item.createOptionPet();
			else
				item.createOptionItem();
			allItemShopLuongLock.add(item);
		}
	}
	
	public Map() {
	}
//	static Calendar eventRuongMaQuai=null;
	public static String eventRuongMaQuai="";
	public static boolean isOpenEventRuongMaQuai(){
		/*if(eventRuongMaQuai==null){
			eventRuongMaQuai = Calendar.getInstance();
			eventRuongMaQuai.set(Calendar.YEAR, 2019);
			eventRuongMaQuai.set(Calendar.MONTH, Calendar.OCTOBER);
			eventRuongMaQuai.set(Calendar.DAY_OF_MONTH, 8);
			eventRuongMaQuai.set(Calendar.HOUR_OF_DAY, 23);
			eventRuongMaQuai.set(Calendar.MINUTE, 59);
			eventRuongMaQuai.set(Calendar.SECOND, 59);
		}
		return Calendar.getInstance().before(eventRuongMaQuai);*/
		return Char.getDayOpen(0).compareTo(eventRuongMaQuai)<=0;
	}
	public static String eventVuotAiHangDong="";
	public static boolean isOpenEventVuotaiHangDong(){
		return Char.getDayOpen(0).compareTo(eventVuotAiHangDong)<=0;
	}
	public static String eventDapThung="";
	public static boolean isOpenEventDapThung(){
		return Char.getDayOpen(0).compareTo(eventDapThung)<=0;
		/*if(eventDapThung==null){
			eventDapThung = Calendar.getInstance();
			eventDapThung.set(Calendar.YEAR, 2019);
			eventDapThung.set(Calendar.MONTH, Calendar.OCTOBER);
			eventDapThung.set(Calendar.DAY_OF_MONTH, 8);
			eventDapThung.set(Calendar.HOUR_OF_DAY, 23);
			eventDapThung.set(Calendar.MINUTE, 59);
			eventDapThung.set(Calendar.SECOND, 59);
		}
		return Calendar.getInstance().before(eventRuongMaQuai);*/
	}
	public static Monster mons_ruong_ma_quai=null;
	public Map(int idMap,int idMapLoad,String name) {
		this.nameMap=name;
		for(int i=0;i<MIN_REGION;i++){
			Region rg=new Region(this,i);
			/*if(ID_MAP_NO_HAVE_SPECIAL_REGION.get(idMap)==null){
				if(i==1||i==2){
					rg.speciaRegion=true;
				}
			}*/
			if(i==Region.ID_REGION_VAN_TIEU){
				rg.isRegionVantieu=true;
			}
			ALL_REGION.add(rg);
		}
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		
		if(idMap==34&&isOpenEventRuongMaQuai()&&mons_ruong_ma_quai==null){// truc lam tu thi tha ruuong ma quai vao
			MonsterTemplate moTemplate =  monsterTemplates.get(MonsterTemplate.ID_RUONG_MA_QUAI);
			Monster mons = new RuongMaQuai(this,moTemplate,39*size,18*size);
			mons.level = moTemplate.lv;
			mons.setMaxHp(moTemplate.maxhp/*MonsterTemplate.HP_TEMP[mons.level]*/);
			mons.setMaxHp(4000);
			mons.id = 0;
			mons.region=0;
			ALL_REGION.get(0).speciaRegion=true;
			ALL_REGION.get(0).addMonster(mons.id, mons);
			mons_ruong_ma_quai=mons;
			System.out.println("tao ruong ma quai khi init map");
		}
		
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
		if(idMap==0)
		{
			short idpart[][]={
					/*{33,255,256,375},// dau, than, chan, vk, phi phong
					{308,275,276,383},
					{362,217,218,385},
					{351,285,286,393},
					{366,237,238,373},*/
					{428,422,423,375},// dau, than, chan, vk, phi phong
					{429,424,425,383},
					{431,432,433,385},
					{430,426,427,393},
					{437,438,439,373},
			};
			short pos[][]={
					{26,18},
					{11,32/*14,30*/},
					{32,37},
					{11,43},
					{18,38}
			};
			/*idpart=new short[][]{
					{33,405,406,49},
					{51,405,406,67},
					{34,402,403,50},
					{60,405,406,39},
					{52,402,403,298},
			};*/
			try {
				for(int i=0;i<idpart.length;i++){
					Char bot=new Char(null);
					bot.map=new Map();
					bot.charname=RequestNPCInfoHandler.NAME_NPC_CHAR[i];
					bot.x=pos[i][0]*size;
					bot.y=pos[i][1]*size;
					bot.hp=bot.maxhp=100;
//					bot.isBot=100+i;
					bot.setIsBot(100+i);
					bot.classID=(byte)i;
					short idthucuoi[]={1145,1146,1147,1143,1149};
					short idkl=idthucuoi[r.nextInt(idthucuoi.length)];
					bot.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI]=new Item(All_ITEM_TEMPLATE.get(idkl));
					
					bot.id_part[Char.BODY]=idpart[i][1];
					bot.id_part[Char.LEG]=idpart[i][2];
					bot.id_part[Char.HEAD]=idpart[i][0];
					
					bot.id_part[Char.WP]=idpart[i][3];
					bot.id=RealController.intance.idGen.getID(Actor.CAT_PLAYER, "");
					bot.userID=-32001-i;
					bot.charDBID=bot.userID;
					CharManager.instance.put(bot);
					NPC_SERVER.add(bot);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	public Vector<Char>NPC_SERVER=new Vector<Char>();
	
	public static short changeGoiShop(int id){
		return (short)id;
	}
	public Map(int id,int magic_physic,int mapload,int nregion) {
		/*for(int i=0;i<MIN_REGION;i++){
			Region rg=new Region(this,i);
			if(ID_MAP_NO_HAVE_SPECIAL_REGION.get(id)==null){
				if(i==1||i==2){
					rg.speciaRegion=true;
				}
			}
			ALL_REGION.add(rg);
		}
		mapId = id;
		mapIDLoadMap=mapload;
		short loadmap=(short)mapload;//getMapLoad(id);
		if(loadmap==-1)
			loadmap=(short)mapId;
//		if (mapId != -1)
//			loadMap("map/map" + loadmap,magic_physic);
		FileInputStream fis=null;
		DataInputStream dis=null;
		FileInputStream fisMap=null;
		DataInputStream disMap=null;
		try {
			fis=new FileInputStream((loadmap<110)?"cMap/t.type":(loadmap>200?"cMap/t_thanh.type":"cMap/t_hang.type"));
			dis=new DataInputStream(fis);
			typeOfTile=new int[dis.available()];
			for(int i=0;i<typeOfTile.length;i++){
				typeOfTile[i]=dis.read();
			}
			fisMap=new FileInputStream("cMap/"+loadmap);
			disMap=new DataInputStream(fisMap);
			w = disMap.read();
			h = disMap.read();
			map=new short[w*h];
			type=new int[w*h];
			for(int i=0;i<w*h;i++){
				try {
					map[i]=(short)disMap.read();
//				System.out.print(map[i]+" | ");
					if(map[i]!=-1&&map[i]!=255&&map[i]!=254){
						type[i]=typeOfTile[map[i]];
					}
					
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			if (mapId != -1 && mapId!=1)
				loadMap("map/ms" + loadmap,magic_physic);
		} catch (Exception e) {
			System.out.println("LOI KHOI TAO MAP");
			e.printStackTrace();
		}finally{
			try {
				fis.close();
				dis.close();
				fisMap.close();
				disMap.close();
			} catch (Exception e2) {
			}
		}*/
		new Thread(this).start();
	}
	static BufferedImage imgTile[]={null,null,null,null,null,null,null,null,null};
	public void loadTileImage(int idTile) {
		try {
			FileInputStream fis = new FileInputStream("data/tile"+idTile+".type");
			DataInputStream is = new DataInputStream(fis);
			typeOfTile = new int[is.available()];
			for (int i = 0; i < typeOfTile.length; i++) {
				typeOfTile[i] = is.read();
			}
			fis.close();
			is.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
			
	}
	Vector<Tree>tree2=new Vector<Tree>();
	Vector<Tree>tree3=new Vector<Tree>();
	short map[]=null;
	public Hashtable<Integer, TreeInfo>allKindTree=new Hashtable<Integer, TreeInfo>();
	public Hashtable<Integer, TreeInfo>allKindTreeLayer1=new Hashtable<Integer, TreeInfo>();
	int idtile=0;
	public void loadMapClient(String filename){
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream is = new DataInputStream(fis);
			///
			w = is.read();
			h = is.read();
			int idTilenew=is.read();
			idtile=idTilenew;
			loadTileImage(idTilenew);
			/*if(imgTile[idtile]==null){
				FileInputStream file1=new FileInputStream("data/tile/x4/tile"+idTilenew+".png");
				imgTile[idtile]=ImageIO.read(file1);
				file1.close();
				System.out.println("kich thuoc tile: "+imgTile[idtile].getWidth());
			}*/
//			idTile=is.read();
			
//			pxw = w << 4;
//			pxh = h << 4;
			map = new short[w * h];
			// mapTop = new short[w * h];
//			tileTop.clear();
			type = new int[w * h];
//			typeOfTile = new int[w * h];
			for (int i = 0; i < w * h; i++) {
				map[i] = (short) is.read();
				
				if (map[i] == 254)
					map[i] = 255;
				
				if (map[i] != 255 && map[i] != -1) {
					type[i] = typeOfTile[map[i]];
				}
			}
			while (true) {// doc tile top
				int x = is.read();
				if (x == 255)
					break;
				int y = is.read();
				int ww = is.read();
				int hh = is.read();
				for (int yy = y; yy < y + hh; yy++)
					for (int xx = x; xx < x + ww; xx++) {
						short value = (short) is.read();
					}
			}
//			mSystem.println("DOC TREE ");
			while (true) {
				int x = is.read();
				if (x == 255)
					break;
				int y = is.read();
				short value = (short) is.read();
			}
			int ntree=is.readShort();
			for(int i=0;i<ntree;i++){
				int x = is.read();
				int y = is.read();
				int type = is.readShort();
				if(type>-1){
					if(allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
					if(allKindTreeLayer1.get(type)==null){
//						allKindTreeLayer1.put(type,new TreeInfo(type));
//						if(mapId==38)
//							System.err.println(ntree+" MAPID: "+type+" >> "+DataGame.imgItemMap.get(type).length);
					}
				}
			}
//			System.out.println(mapId+" > "+ntree+ " TONG CAC LOAI CAY: "+allKindTreeLayer1.size());
			// tree 2
			ntree=is.readShort();
			for(int i=0;i<ntree;i++){
				int x = is.read();
				int y = is.read();
				int type = is.readShort();
				
				if(type>-1){
					if(allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
					tree2.addElement(new Tree(x, y, type,false));
				}
			}
//			tree 3
			ntree=is.readShort();
			for(int i=0;i<ntree;i++){
				int x = is.read();
				int y = is.read();
				int type = is.readShort();
				if(type>-1){
					if(allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
					tree3.addElement(new Tree(x, y, type,false));
				}
			}
			ntree=is.readShort();
			for(int i=0;i<ntree;i++){
				int x = is.read();
				int y = is.read();
				int type = is.readShort();
				if(type>-1){
					if(allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
				}
			}
			ntree=is.readShort();
			for(int i=0;i<ntree;i++){
				int x = is.read();
				int y = is.read();
				int type = is.readShort();
				if(type>-1){
					if(allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
				}
			}
			// doc danh sach cac item tren map
			
			int totalTreeTopBottom=is.readUnsignedByte();
			for(int i=0;i<totalTreeTopBottom;i++){
				int xGrid=(short)is.readUnsignedByte();
				int yGrid=(short)is.readUnsignedByte();
				int toptree=is.readUnsignedByte();
//				System.out.println("SO LUONG TREE TOP BOTTOM CHUAN BI DOC "+totalTreeTopBottom+" >> "+toptree);
				for(int j=0;j<toptree;j++){
					int xx=(short)is.read();
					int yy=(short)is.read();
					int type=is.readShort();
					if(type>-1&&allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
				}
				toptree=is.readUnsignedByte();
				for(int j=0;j<toptree;j++){
					int xx=(short)is.read();
					int yy=(short)is.read();
					int type=is.readShort();
					if(type>-1&&allKindTree.get(type)==null){
						allKindTree.put(type,new TreeInfo(type));
					}
				}
			}
//			System.out.println("SO LUONG TREETOP_BOTTOM "+treeTop_bottom.size());
			try {
				int totalTile3=is.readUnsignedByte();
				for(int i=0;i<totalTile3;i++){
					int x=is.readUnsignedByte();
					int y=is.readUnsignedByte();
					int value=is.readUnsignedByte();
					int xx=(short)x;
					int yy=(short)y;
					int index=(short)value;
					if(value>-1&&allKindTree.get(value)==null){
						allKindTree.put(value,new TreeInfo(value));
					}
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		
//			System.out.println("TONG SO LOAI CAY "+alltree.size());
			// load thong tin cau hinh thap
			int size=is.readShort();
//			System.out.println("TREE KO VE 1: "+size);
			for(int i=0;i<size;i++){
				int value=is.readShort();
//				treeLow1.put(value+"", "");
			}
			size=is.readShort();
//			System.out.println("TREE KO VE 2: "+size);
			for(int i=0;i<size;i++){
				int value=is.readShort();
//				treeLow2.put(is.readShort()+"", "");
			}
			size=is.readShort();
//			System.out.println("TREE KO VE 3: "+size);
			for(int i=0;i<size;i++){
				int value=is.readShort();
//				treeLow3.put(is.readShort()+"", "");
			}
			is.readByte();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void createBigImageX4(){
		if(true)
			return;
		int idMap[]={8,14,16};
		for(int j=0;j<110;j++){
			try {
				Map m=RealController.mapList.get(j);
				if(m!=null){
					BufferedImage img=new BufferedImage(m.w*64, m.h*64, BufferedImage.TYPE_INT_ARGB);
					Graphics2D g=img.createGraphics();
					for (int a = 0; a <m.w; a++) {
						for (int b = 0; b <m.h; b++) {
							int t =m.map[b*m.w+a];
							if (t != 255){
								int x0=t%16,y0=t/16;
								int dx=(x0<<4)*4;
								int dy=(y0<<4)*4;
//								Bitmap image = Bitmap.createBitmap(Res.imgTile.image, dx*mGraphics.zoomLevel,dy*mGraphics.zoomLevel, wTile, wTile);	
								int xx= (a<<4) * 4;
								int yy= (b<<4 )* 4;
								if(xx<=0)
									xx=0;
								if(yy<=0)
									yy=0;
								if(yy>img.getHeight()-64)
									yy=img.getHeight()-64;
								if(xx>img.getWidth()-64)
									xx= img.getWidth()-64;
								
								g.drawImage(imgTile[m.idtile], xx, yy, xx+64, yy+64, dx, dy, dx+64, dy+64,null);
							}
						}
					}
					int i=0;
					while(i<m.tree2.size()){
						Tree t=(Tree)m.tree2.elementAt(i);
						FileInputStream file1=new FileInputStream("data/itemmap/x4/tob_tree_"+t.type+".png");
						BufferedImage im=ImageIO.read(file1);
						file1.close();
						short type=t.type;
						if(type==348||type==349||type==400||type==402||type==403||type==486){
							i++;
							continue;
						}
						TreeInfo tree=TreeInfo.ALL_TREE_INFO.get(type);
						int xx = (t.x << 4);
						int yy = (t.y << 4);
						if(tree!=null){
							xx += tree.dx;
							yy +=  tree.dy;
						}
						g.drawImage(im, xx*4, yy*4, null);
						i++;
					}
					System.out.println("ve xong cay 2: "+m.tree3.size());
					i=0;
					while(i<m.tree3.size()){
						Tree t=(Tree)m.tree3.elementAt(i);
						try {
							FileInputStream file1=new FileInputStream("data/itemmap/x4/tob_tree_"+t.type+".png");
							BufferedImage im=ImageIO.read(file1);
//							System.out.println("ve cay 3: "+i+" "+t.type);
							file1.close();
							short type=t.type;
							if(type==348||type==349||type==400||type==402||type==403||type==486){
								i++;
								continue;
							}
							TreeInfo tree=TreeInfo.ALL_TREE_INFO.get(type);
							int xx = (t.x << 4);
							int yy = (t.y << 4);
							if(tree!=null){
								xx += tree.dx;
								yy +=  tree.dy;
							}
							g.drawImage(im, xx*4, yy*4, null);
							
						} catch (Exception e) {
							// TODO: handle exception
						}
						i++;
						
					}
					System.out.println("ve xong cay 3: "+m.tree2.size());
//					mVector trees3=(mVector)trees3_tam.elementAt(0);
//					i=0;
//					while(i<trees3.size()){
//						Tree t=(Tree)trees3.elementAt(i);
//						ImageIcon imgT=GameData.getImgIcon((short)(t.type+Res.ID_ITEM_MAP));
//						if(imgT!=null&&imgT.img!=null){
//							paintTreeInBigMap(g, t);
//							i++;
//						}
//					}
//					System.out.println("save image");
					File outputfile = new File("imgmapx4/image"+j+".png");
					ImageIO.write(img, "png", outputfile);
					img=null;
					Thread.sleep(10);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	public void doAddCharBot(){

		try {
			// tam thoi ko add charbot vao map
//			if(true)
//				return;
//			for(int i=0;i<MIN_REGION;i++){
//				MonsterTempInfo ms=vAllMonsMap.get(r.nextInt(vAllMonsMap.size()));
//				Monster mons=ms.allmons.get(r.nextInt(ms.allmons.size()));
//				
//				CharBot c=new CharBot(null);
//				CharInfo cinfo=TopInfo.V_ALL_CHAR.get(r.nextInt(TopInfo.V_ALL_CHAR.size()));
//				int rd=r.nextInt(4)+1;
//				for(int j=0;j<rd;j++){
//					String a="abcdefghijklmnopqrst1234567890";
//					c.charname="emlabotnha_"+a.charAt(r.nextInt(a.length()));
//				}
//				c.userID=USERID_BOT;
//				
//				byte gender[]={0,0,1,0,1};
//				int classid=r.nextInt(5);
//				c.sinh_khi=(short)(10+mons.level-1+mons.level);
//				c.linh_khi=(short)(10+mons.level-1+mons.level);
//				c.suc_manh=(short)(10+mons.level-1+mons.level);
//				c.than_phap=(short)(10+mons.level-1+mons.level);
//				c.nhapmon=true;
//				c.gender=gender[classid];
//				c.classID=(byte)classid;
//				byte henguhanh[]={4,2,0,3,1};
//				c.he=henguhanh[c.classID];
//				c.lvDetail.setExp(LevelDetail.getXpFromLevel(mons.level), 0);
//				c.x=mons.x;
//				c.y=mons.y;
//				c.xfirst=mons.x;
//				c.yfirst=mons.y;
//				byte skill[][]={
//						{1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
//						{1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
//						{1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
//						{1,1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
//						{1,1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
//						{1,1,1,1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
//				};
//				c.skill=skill[mons.level/10];
//				c.createCharWearing(mons.level);
//				c.calculateAttrib(false);
//				c.doSetInfoIdPart();
//				c.hp=c.getMaxHp();
//				c.setMp(c.getMaxMp());
//				c.id = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
//				ALL_CHAR_BOT.put(c.id, c);
//				move2Map(c, mons.x/16, mons.y/16, mapId, i);
//				USERID_BOT--;
//			}
//			
		} catch (Exception e) {
		}
	}
//	public boolean haveBiMa = false;
	public long lastTimeChonBiMa;
	public static int delayTimeChonBiMa = 10*60000; // 10p
	public static Hashtable<Short, Char>ALL_CHAR_BOT=new Hashtable<Short, Char>();
	public static Hashtable<Short, Char>ALL_CHAR_UY_THAC=new Hashtable<Short, Char>();
	public static int USERID_BOT=-32100;
	public static int USERID_CHARHOTONG = -16000;
	public static int USERID_CHARHOVE = -8000;
	public Hashtable<Integer, MonsterTempInfo> allMonMap= new Hashtable<Integer, MonsterTempInfo>();
//	public Vector<MonsterTempInfo>vAllMonsMap=new Vector<MonsterTempInfo>();
	public void loadMap(String filename,int magic_physic) {
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream dis = new DataInputStream(fis);
			//short nMonster = dis.readShort();
			w=dis.readUnsignedByte();
			h=dis.readUnsignedByte();
			int idTile=dis.readUnsignedByte();
			int levelMonter = 0;
			int idmons=0;
			boolean stop=false;
			Hashtable<Short, Monster>allmap=new Hashtable<Short, Monster>();
			for (int i = 0; i < h; i++){
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if(idtemplateMons!=255){
						// tao monster tai vi tri xj yi
						idtemplateMons--;
						for(int k=0;k<MIN_REGION-1;k++){// khu 6 la khu van tieu
							Monster mons = null;
							MonsterTemplate moTemplate =  monsterTemplates.get(idtemplateMons);
							mons = new Monster(this,moTemplate,j*Map.size,i*Map.size);
							mons.level = moTemplate.lv;
							mons.setMaxHp(moTemplate.maxhp/*MonsterTemplate.HP_TEMP[mons.level]*/);
							if(isMapTu()){
								mons.setMaxHp(1000);
							}
							mons.id = (short)idmons;
							mons.region=k;
							ALL_REGION.get(k).addMonster(mons.id, mons);
							if(mons.level>=30&&mons.level<40){
								allmap.put(mons.level,mons);
							}
//							if(k==0){
//								if(!mons.isHuyetThao()){
//									MonsterTempInfo ms=allMonMap.get(idtemplateMons);
//									if(ms==null){
//										ms=new MonsterTempInfo();
//										allMonMap.put(idtemplateMons, ms);
//										vAllMonsMap.add(ms);
//									}
//									ms.allmons.add(mons);
//								}
//							}
						}
						idmons++;
					}
				}
			}
			for (Monster mons : allmap.values()) {
				System.out.println("Map: "+mons.map.mapId+", level: "+mons.level);
			}
			
			int nlocaltion=dis.readByte();
			for(int i=0;i<nlocaltion;i++){
				int mapout=dis.readUnsignedByte();
				int x=dis.readUnsignedByte();
				int y=dis.readUnsignedByte();
				int ntilex=dis.readUnsignedByte();
				int ntiley=dis.readUnsignedByte();
				int tox=dis.readUnsignedByte();
				int toy=dis.readUnsignedByte();
				/*if(y<2)
					y=2;
				if(y<10){
					ntiley+=y;
					y=0;
				}else if(x<10){
					ntilex+=x;
					x=0;
				}else if(y<h-10){
					ntiley+=h-y;
				}else if(x<w-10){
					x-=(w-x);
					ntilex+=(w-x);
				}*/
				if(ntilex>0&&ntiley>0){
					Location loca=new Location(mapout,tox,toy,x,y,ntilex,ntiley);
					localtionMap.add(loca);
					loca.w=w;
					loca.h=h;
				}
			}
			try {
				int neff=dis.readByte();
//				System.out.println(mapId+" TONG SO EFF CO TRONG MAP: "+neff);
				for(int i=0;i<neff;i++){
					DynamicEffMap eff=new DynamicEffMap();
					eff.x=dis.readByte();
					eff.y=dis.readByte();
					eff.id=(short)(dis.readByte()+158);// eff dong bat dau tu 158
					eff.top_bottom=dis.readByte();
					allDynamicEff.add(eff);
				}
			} catch (Exception e) {
			}
			
			dis.close();
			fis.close();
			dis=null;
			fis=null;
			/*if(mapId==6){
				for(int k=0;k<MIN_REGION;k++){
					Monster mons = null;
					MonsterTemplate moTemplate =  monsterTemplates.get(77);
					mons = new Boss(this,moTemplate,36*16,23*16);
					mons.level = moTemplate.lv;
					mons.setMaxHp(moTemplate.maxhpMonsterTemplate.HP_TEMP[mons.level]);
					mons.id = (short)idmons;
					mons.region=k;
					ALL_REGION.get(k).addMonster(mons.id, mons);
				}
			}*/
		} catch (Exception e) {
//			System.out.println("eeee:"+e.toString());
//			System.out.println(w+ " File not found: " + filename);
			e.printStackTrace();
		} 
		loadMessageDynamicEff();
	}
	public Vector<Message>msgDynamicEff=new Vector<Message>();
	public void loadMessageDynamicEff(){
		for(int i=0;i<allDynamicEff.size();i++){
			DynamicEffMap ef=allDynamicEff.get(i);
			EffectManager eff = new EffectManager();
			eff.id = ef.id;
			eff.timeExist = System.currentTimeMillis()+ Char.timeExistEffLongDen;
			eff.type = EffectManager.TYPE_STAND;
			eff.idActor = 0;
			eff.x = ef.x;
			eff.y = ef.y;
			eff.paintTop=ef.top_bottom;
			eff.cat = Actor.CAT_PLAYER;
			Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
			m.toByteArray();
			msgDynamicEff.add(m);
//			player.sendMessage(m);
		}
		allDynamicEff.removeAllElements();
	}
	@Override
	public void run() {
	}
	
	
	
	public void processMessage(Char player, Message message) throws IOException {
		// nhung thu nay xu ly trong map--
//		Cout.println("Cmd Sv nhan trong class Map : "+ message.command);
		switch (message.command) {
		case CMD_SERVER.GET_NAP_STORE_GOOGLE:
			doNapGoogle(player,message);
			break;
		case CMD_SERVER.MAIN_CHAR_INFO:
			byte size=message.dis.readByte();
			for(int i=0;i<size;i++){
				player.quickSlot[i]=message.dis.readByte();
			}
			break;
		case CMD_SERVER.SHOP_HAIR:
			doBuyItemModel(player, message);
			break;
		case CMD_SERVER.NAP_STORE_APPLE:
			doNapApple(player, message);
			break;
		case CMD_SERVER.TRADE:
			doTrade(player,message);
			break;
		case CMD_SERVER.SET_AUTO:
			doSetAuto(player,message);
			break;
		case CMD_SERVER.THACH_DAU:
			doThachDau(player,message);
			break;
		case CMD_SERVER.TIME_COUNT_DOWN:
			doTimeCountDown(player,message);
			break;
		case CMD_SERVER.CMD_INPUT_TEXT:
			doProcessInputText(player, message);
			break;
		case CMD_SERVER.CHANGE_PK:
			doChangeTypePk(player, message);
			break;
		case CMD_SERVER.ADD_SKILL_BASIC_POINT:
			doAddSkillBasicPoint(player,message);
			break;
		case CMD_SERVER.CMD_VIEW_WEARING_CHAR:
			short idchar=message.dis.readShort();
			Char p=CharManager.instance.getByCharID(idchar);
			if(p==null)
				p=CharManager.instance.getByCharIDOut(idchar);
			if(p!=null){
				player.sendMessage(MessageCreator.createCharWearingMessage(p,player));
			}else {
				p = ALL_CHAR_BOT.get(idchar);
				if(p!=null)
					player.sendMessage(MessageCreator.createCharWearingMessage(p,player));
				else
				 player.sendMessage(MessageCreator.createServerNotifyWhite("Không tìm thấy thông tin người chơi"));
			}
			break;
		case CMD_SERVER.SELL_ITEM:
			doSellItem(player, message);
			break;
		case CMD_SERVER.MONSTER_INFO:
			doRequestMonterInfo(player, message);
			break;
		case CMD_SERVER.PLAYER_ATTACK_PLAYER:
			doAttackPlayer(player,message);
			break;
		case CMD_SERVER.PLAYER_ATTACK_MONSTER:
			doAttackMonster(player, message);
			break;
		case CMD_SERVER.CHANGE_MAP:
			doChangeMapOK(player,message);
			break;
		case CMD_SERVER.GET_ITEM:
			doGetItem(player, message);
			break;
		case CMD_SERVER.MONSTER_ATTACK_PLAYER:
			doMonsterAttackplayer(player, message);
			break;
		case CMD_SERVER.COME_HOME_WHEN_DIE:
			doComeHomeWhenDie(player, message);
//			onNewHP_MP(player,message);
			break;
		case CMD_SERVER.CHAT:
			doChat(player,message);
			break;
		case CMD_SERVER.USE_ITEM:
			doUseItem(player,message);
			break;
		case CMD_SERVER.CMD_DYNAMIC_MENU:
			doMenu(player, message);
			break;
		case CMD_SERVER.BUY_ITEM_FROM_NPC:
			doBuyItem(player, message);
			break;
		case CMD_SERVER.QUEST:
			doQuest(player,message);
			break;
		case CMD_SERVER.CHAT_WORLD:
			doChatWolrd(player, message);
			break;
		case CMD_SERVER.BUFF_EFFECT:
			doBuff(player, message);
			break;
		case CMD_SERVER.CHAT_PLAYER:
			doChatPlayer(player, message);
			break;
		case CMD_SERVER.CMD_FRIEND_MANAGER:
			doManagerFriend(player, message);
			break;
		case CMD_SERVER.CMD_POPUP:
			doPopup(player,  message);
			break;
		case CMD_SERVER.REQUEST_NAP_TIEN:
			doFromNap(player, message);
			break;
		case CMD_SERVER.GET_INFO_NAP:
			doGetInfoNap(player, message);
			break;
		case CMD_SERVER.LIST_INFO:
			doListInfo(player, message);
			break;
		case CMD_SERVER.GET_ANY_IMAGE_MAP:
			doGetImageMap(player, message);
			break;
		case CMD_SERVER.SELECT_CLAN_ICON:
			doSelect_ClanIcon(player, message);
			break;
		case CMD_SERVER.UPGRADE_ITEM:
			doUpgradeItem(player, message);
			break;
		case CMD_SERVER.GHEP_AN:	
			doGhepAn(player, message);
			break;
		case CMD_SERVER.GHEP_PHI_PHONG:
			if(player.mapID!=35&&player.mapID!=56&&player.mapID!=60&&player.mapID!=57&&player.mapID!=59&&player.mapID!=0)
				return;
			byte type = message.dis.readByte();
			if(type == 0)
				player.ghepPhiPhong(message);
			else if(type == 1){
				if(player.TYPE_CRAFT == Char.UP_PP)
					player.choose_PhiPhong_Upgrade(message);
				else if(player.TYPE_CRAFT == Char.CRAFT_MANHLB)
					player.doSelectBiPho(message);
				else if(player.TYPE_CRAFT == Char.CRAFT_ITEMLB)
					player.doSelectHuyenTinh(message);
				else if(player.TYPE_CRAFT == Char.CAI_TAO_PP_DAC_BIET || player.TYPE_CRAFT == Char.CAI_TAO_PP_THUONG || player.TYPE_CRAFT == Char.SUA_PP)
					player.choose_PhiPhong_Cai_Tao(message);
			}
			else if(type == 2){
				if(player.TYPE_CRAFT == Char.UP_PP)
					player.Upgrade_PhiPhong(message);
				else if(player.TYPE_CRAFT == Char.CRAFT_MANHLB)
					player.doCraft_ManhLB(message);
				else if(player.TYPE_CRAFT == Char.CRAFT_ITEMLB)
					player.doGhepTrangBiLucBao(message);
				else if(player.TYPE_CRAFT == Char.CAI_TAO_PP_DAC_BIET || player.TYPE_CRAFT == Char.CAI_TAO_PP_THUONG )
					player.doCaiTaoOptionPPThuong(message,player.TYPE_CRAFT);
				else if(player.TYPE_CRAFT == Char.SUA_PP)
					player.doSuaPP(message);
			}
			break;
		case CMD_SERVER.PET_EAT:
			type = message.dis.readByte();
			if(type == 1){
				short idItem = message.dis.readShort();
				player.doPet_Eat(idItem);
			}
			break;
		}
		try {
			message.cleanALlData();
		} catch (Exception e) {
		}
	}
	private void doTrade(Char player, Message message) {
		try {
			/*if(true){
				player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang bảo trì.",""));
				return;
			}*/
			if(true/*!Char.isCharNgoaiLe(player.charname)*/){
				player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang bảo trì", ""));
				return ;
			}
			if(player.isUyThac)
				return;
			int id=message.dis.readInt();
			TradeInfo trade=null;
			Vector<TradeInfo>rm=new Vector<TradeInfo>();
			for(int i=0;i<player.allTradeInfo.size();i++){
				if(player.allTradeInfo.get(i).isTimeOut()){
					rm.add(player.allTradeInfo.get(i));
					try {
						Char p=CharManager.instance.getCharByCharName(player.allTradeInfo.get(i).nameGive);
						if(p!=null){
							p.allItem[Char.PLACE_INVENTORY][player.allTradeInfo.get(i).itemTrade.id].setIdTrade(-1);
						}
					} catch (Exception e) {
					}
				}else
					if(player.allTradeInfo.get(i).idTrade==id){
						trade=player.allTradeInfo.get(i);
						break;
					}
			}
			for(int i=0;i<rm.size();i++){
				player.allTradeInfo.remove(rm.get(i));
			}
			if(trade!=null){
				Char p=CharManager.instance.getCharByCharName(trade.nameGive);
				if(p!=null){
					if(player.getxu()<trade.money){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
						return;
					}
					 id=trade.itemTrade.id;
					 if(p.allItem[Char.PLACE_INVENTORY][id]==null||!p.allItem[Char.PLACE_INVENTORY][id].cantrade()||p.allItem[Char.PLACE_INVENTORY][id].getIdTrade()==-1){
						 player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HUY_GIAO_DICH));
						 return;
					 }
					 if(p.allItem[Char.PLACE_INVENTORY][id].getIdTrade()==-1)
						 return;
					 Actor item=p.allItem[Char.PLACE_INVENTORY][id].clone();
					 item.setQuantity(trade.soluong);
					if(item!=null&&player.doAddItemTrade(item/*p.allItem[Char.PLACE_INVENTORY][id].clone()*/)!=null){
						player.subXu(trade.money);
						p.addXu((trade.money-trade.money/10));
						player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
						Database.instance.saveLogSell(player.charname, p.charname, "gia: "+trade.money+" "+p.charname+ " giao dich voi "+player.charname+" "+trade.soluong+" "+p.allItem[Char.PLACE_INVENTORY][id].getName()+" > "+p.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "tangitem");
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_DUOC+" "+trade.soluong+" "+p.allItem[Char.PLACE_INVENTORY][id].getName()+" từ "+p.charname));
						if(p.allItem[Char.PLACE_INVENTORY][id].isBanhBaoNhanThit()){
							p.checkfinishQuestTangItem();
						}
						if(p.allItem[Char.PLACE_INVENTORY][id].isItemGoup()){
							p.doUseItemById(id, trade.soluong, p.allItem[Char.PLACE_INVENTORY][id].getLock());
							p.sendMessage(MessageCreator.DeleteItem(null, p));
							if(p.allItem[Char.PLACE_INVENTORY][id]!=null){
								p.allItem[Char.PLACE_INVENTORY][id].setIdTrade(-1);
							}
						}else{
							p.sendMessage(MessageCreator.DeleteItem(p.allItem[Char.PLACE_INVENTORY][id], p));
							p.allItem[Char.PLACE_INVENTORY][id]=null;
						}
						player.allTradeInfo.remove(trade);
						Database.instance.saveChar(p, false);
						Database.instance.saveChar(player, false);
					}else{
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CO_LOI_GIAO_DICH));
					}
				}
			}else {
				player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HUY_GIAO_DICH));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doGetImageMap(Char player, Message message) {
		// TODO Auto-generated method stub
		try {
			byte idImage = message.dis.readByte();
			int zoom=player.getSession().zoomLevel;
			Vector<byte[]>imgMap=DataGame.imgBigMap.get(player.mapID).get(zoom-1);
			Message m = new Message(CMD_SERVER.GET_ANY_IMAGE_MAP);
			if(idImage<0|| idImage>imgMap.size()-1)
				return;
			m.dos.writeByte(idImage);
			byte[]data=imgMap.get(idImage);
			m.dos.writeInt(data.length);
			m.dos.write(data);
			player.sendMessage(m);
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			Cout.Debug("LOI doGetImageMap "+e.toString());
		}
	}
	public static final byte COLOR_WHITE = 0;
	public static final byte COLOR_BLUE = 1;
	public static final byte COLOR_YELLOW = 2;
	public static final byte COLOR_VIOLET = 3;
	public static final byte COLOR_ORANGE = 4;
	public static final byte COLOR_GREEN = 5;
	public static final int ID_MAP_LANH_DIA_BANG = 27;
	public static final int ID_MAP_THUONG_HOI = 110;
	public static final int ID_MAP_DOI_TIEU_CA_NHAN = 7;
	public static final int ID_MAP_DOI_TIEU_BANG_HOI = 17;
	/*public static String INFO_AUTO_GET_ITEM[]={
		"Nhặt hp",
		"Nhặt mp",
		"Nhặt đồ trắng",
		"Nhặt đồ xanh",
		"Nhặt đồ vàng",
		"Nhặt đồ tím",
		"Nhặt đồ cam"
	};*/
	public static boolean checkItemGetAuto(Char p,Item item){
		if(item.isXu()||item.isLuong()||item.isMagicChest()||item.isItemQuest())
			return true;
		/*if(item.isManhAn()){
			return true;
		}*/
		if(p.type_item_get_auto!=null){
			for(int i=0;i<p.type_item_get_auto.length;i++){
				/*if(item.isNguyenLieuLucBao()&&p.type_item_get_auto[i]==19){
					return true;
				}else*/
				if(item.isLenhBaiGiaToc()&&p.type_item_get_auto[i]==18){
					return true;
				}else
				if(item.isNglNangCapPhiPhong()){
					if(item.getColorItem()+13==p.type_item_get_auto[i])
						return true;
				}else
				if(item.isNglGhepPhiPhong()){
					if(p.type_item_get_auto[i]==12)
						return true;
				}else
				if(item.isManhAn()){
					if(item.getColorItem()+7==p.type_item_get_auto[i])
						return true;
				}else
				if(item.isItem()){
					if(item.getColorItem()+2==p.type_item_get_auto[i])
						return true;
				}else if(item.isItemQuest()){
					return true;
					/*if(p.type_item_get_auto[i]==2){
						return true;
					}*/
				}else if(item.isHp()){
					if(p.type_item_get_auto[i]==0){
						return true;
					}
				}else if(item.isMp()){
					if(p.type_item_get_auto[i]==1){
						return true;
					}
				}
			}
		}
		return false;
	}
	private void doSetAuto(Char player, Message message) {
		try {
			player.list_item_get_auto="";
			byte type=message.dis.readByte();
			byte size=message.dis.readByte();
			byte typeitem[]=new byte[size];
			for(int i=0;i<size;i++){
				typeitem[i]=message.dis.readByte();
				if(typeitem[i]<LoginHandler.INFO_AUTO_GET_ITEM.length)
					player.list_item_get_auto+=typeitem[i]+":";
			}
			player.type_item_get_auto=typeitem;
			if(!player.list_item_get_auto.equals("")){
				player.list_item_get_auto=player.list_item_get_auto.substring(0,player.list_item_get_auto.length()-1);
			}
		} catch (Exception e) {
		}
	}	
	public int initRegionThachDau(){
		return 0;
	}
	public int initRegionThachDau(int indexList,int type){
		return 0;
	}
	public static int ID_MAP_TRUNG_TAM=68;
	public static int ID_MAP_THACH_DAU=51;
	public static int ID_MAP_LOI_DAI=85;
	public static int PRICE_THACH_DAU=0;
	public static int ID_MAP_CHO_CT = 86;
	public static int ID_MAP_CHO_CT2 = 87;
	
	public static int ID_MAP_DAU_TRUONG_TU_DO = 91;
	public static int ID_MAP_HAI_QUA = 104;
	public static int ID_MAP_CHO_HAI_QUA = 105;
	public static int ID_MAP_BANG = 27;
	public static int ID_MAP_HANG_DONG_TANG_1 = 52;
	public static int ID_MAP_HANG_DONG_TANG_2 = 53;
	public static int ID_MAP_HANG_DONG_TANG_3 = 54;
	private synchronized void doThachDau(Char player, Message message) {
		try {
			byte type=message.dis.readByte();
			short charid=message.dis.readShort();
			Char p=CharManager.instance.getByCharID(charid);
			if(p==null)
				return;
			if(player.name_char_thach_dau!=null||p.name_char_thach_dau!=null){// ko the gui loi moi thach dau cho nay
				return;
			}
			if(player.monsterVanTieu!=null||p.monsterVanTieu!=null){
				return;
			}
			if(player.monsterHoTong!=null||p.monsterHoTong!=null){
				return;
			}
			if(player.lvDetail.lv<20){
				player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 20 trở lên mới có thể sử dụng chức năng này", ""));
				return;
			}
			if(p.lvDetail.lv<20){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu với người có cấp độ dưới 20", ""));
				return;
			}
			if(p.map.isMapTu()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu khi người chơi đang ở Ốc Đảo", ""));
				return;
			}
			if(player.map.isMapBanhang()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu khi đang ở Khu mua bán", ""));
				return;
			}
			if(p.map.isMapBanhang()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu khi người chơi đang ở Khu mua bán", ""));
				return;
			}
			if(player.map.isMapTu()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu khi đang ở Ốc Đảo", ""));
				return;
			}
			if(player.map.isMapChoLoiDai()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu khi đang ở Khu vực chờ Lôi đài", ""));
				return;
			}
			if(player.map.isMapLoiDai()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thách đấu khi đang ở Lôi đài", ""));
				return;
			}
			
//			System.out.println("GUI TAHC DAU: "+charid+" >> "+p.getName());
			if(type==0){// gui yc thach dau
				// tra ve : short<charid_gui_yc> utf<"thong tin thong bao">
				if(p.map.isMapLoiDai()){// ko gui loi thach dau cho ng co trong map loi dai dc
					return;
				}
				Message m=new Message(CMD_SERVER.THACH_DAU);
				m.dos.writeShort(player.id);
				m.dos.writeUTF(player.charname/*+" "+Text.THACH_DAU_BAN*/);
				m.dos.writeInt(PRICE_THACH_DAU);
				p.sendMessage(m);
			}else if(type==1){// chap nhan loi thach dau
//				System.out.println("GUI CHAP NHAN THACH DAU");
				if(p.map.isMapLoiDai()||player.map.isMapLoiDai()){// ko gui loi thach dau cho ng co trong map loi dai dc
					return;
				}
				Map m=RealController.mapList.get(ID_MAP_THACH_DAU);
				int idRegion=m.initRegionThachDau();
				player.name_char_thach_dau=p.charname;
				p.name_char_thach_dau=player.charname;
				InfoThachDau info=new InfoThachDau();
				info.p1=player;
				info.p2=p;
				info.idRegion=idRegion;
				Region rg=player.map.getRegion(player.region);
				rg.allInfoThachDau.add(info);
				
//				player.map.move2Map(player, 10, 10, ID_MAP_THACH_DAU, idRegion);
//				p.map.move2Map(p, 10, 10, ID_MAP_THACH_DAU, idRegion);
			}else if(type==2){// ko chap nhan loi thach dau
				p.sendMessage(MessageCreator.createMsgChat(p.id,player.charname+" không đồng ý thách đấu", Actor.CAT_PLAYER));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void doSendEffHaiQua(Char p,int time){
		short idEff = EffectManager.EFF_HAI_QUA;
		if(idEff>-1){
			EffectManager eff = new EffectManager();
			eff.id = idEff;
			eff.timeExist = System.currentTimeMillis()+ time;
			eff.type = EffectManager.TYPE_AT_ACTOR;
			eff.idActor = p.id;
			eff.x = p.x;
			eff.y = p.y;
			eff.cat = p.cat;
			eff.paintTop=1;
			Message mm = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
			p.sendMessage(mm);
		}
	}
	private void doTimeCountDown(Char player, Message message) {
		try {
			byte cat=message.dis.readByte();
			short id=message.dis.readShort();
			if(id == ID_REAL_PET && player.pet2catch!=null){
				MonsterCatcher ms = player.pet2catch;
				synchronized (ms) {
					if(ms.isCatching)
						return;
					if(player.getSlotInventory() < 1){
						player.sendMessage(MessageCreator.createMsgChat(ms.id,Text.FULL_INVEN+" không thể thu phục", ms.cat));
						return;
					}
					if(ms!=null&& !ms.isDead && ms.isMonsterCatcher()){
						if(player.getItemInInventoryByIDTemplate(ItemTemplate.DAY_THUNG, -1) == null){
							player.sendMessage(MessageCreator.createMsgChat(ms.id, "Không có dụng cụ đừng mong bắt ta!", ms.cat));
							return;
						}
						if(!inRangeActor(player,ms,64)){
							player.sendMessage(MessageCreator.createMsgChat(ms.id, "Đứng xa quá...không bắt được đâu!", ms.cat));
							return;
						}
						ms.isCatching = true;
						Database.instance.saveOrtherLog("", player.charname, "bat dau bat pet;time: "+ms.getRemainTime(), "batpet");
						player.timeGetItem=new TimeCountDown(Text.THU_THAP,ms.cat,ms.id,System.currentTimeMillis()+10000);
						player.timeGetItem.actor=ms;
						player.timeGetItem.idItemTemplate=-1;
						player.timeGetItem.info = "Thu phục";
						player.doUseItem(ItemTemplate.DAY_THUNG, 1,-1);
						Char.updateInventory(player);
						player.sendMessage(MessageCreator.createMsgTimeCountdown(player.timeGetItem.info,10, ms.cat, ms.id,1,-1));
					}
				}
				return;
			}
			if(cat==Actor.CAT_MONSTER){
				if(player.timeGetItem!=null){
					return;
				}
				LiveActor ms=getMonster(id, player.region);
				if(ms==null||ms.isDead){
					
				}else{
					if(ms.isRuongBau()){
						if(!inRangeActor(player,ms,90)){
							player.sendMessage(MessageCreator.createMsgChat(ms.id, "Đứng xa quá...không mở được đâu!", ms.cat));
							return;
						}
						player.timeGetItem=new TimeCountDown(Text.MO_RUONG,ms.cat,ms.id,System.currentTimeMillis()+3000);
						player.timeGetItem.actor=ms;
						player.timeGetItem.idItemTemplate=-1;
//						if(player.getSession().isVersion227())
						player.sendMessage(MessageCreator.createMsgTimeCountdown(player.timeGetItem.info,5, ms.cat, ms.id,1,-1));
//						else{
//							doSendEffHaiQua(player, 5000);
//						}
					}else
					if(ms.isRuongVanTieu()){
						if(!inRangeActor(player,ms,48)){
							player.sendMessage(MessageCreator.createMsgChat(ms.id, "Đứng xa quá...không nhặt được đâu!", ms.cat));
							return;
						}
						Clan cl=ms.getClan();
						if(cl!=null){
							if(player.isCuop()&&cl.charCuoptieu.get(player.charDBID)==null){
								player.sendMessage(MessageCreator.createMsgChat(ms.id, "Phải tham gia cướp tiêu của bang "+cl.alias_name+" mới có thể nhặt rương.", ms.cat));
								return;
							}
							CharVanTieu c=cl.checkMemVanTieu(player);
							if(c==null&&!player.isCuop()){
								player.sendMessage(MessageCreator.createMsgChat(ms.id, "Phải tham gia bảo tiêu của bang "+cl.alias_name+" mới có thể nhặt rương.", ms.cat));
								return;
							}
							player.timeGetItem=new TimeCountDown(Text.THU_THAP,ms.cat,ms.id,System.currentTimeMillis()+5000);
							player.timeGetItem.actor=ms;
							player.timeGetItem.lock=1;
							player.timeGetItem.color=ms.getColorItem();
							player.timeGetItem.idItemTemplate=ItemTemplate.RUONG_CUOP_TIEU;
							player.sendMessage(MessageCreator.createMsgTimeCountdown(player.timeGetItem.info, 5, ms.cat, ms.id,1,-1));
							doSendEffHaiQua(player, 5000);
						}
						return;
					}else if(ms.isNgocRuongMaQuai()){
						synchronized (ms) {
							if(ms.isDead||ms.hp<=0)
								return;
							if(ms.map.mapId!=player.map.mapId||ms.region!=player.region){
								return;
							}
							if(!((Math.abs(player.x-((Monster)ms).default_x)<=90&&Math.abs(player.y-((Monster)ms).default_y)<=90))){
	//							System.out.println("vao day ne "+player.x+" > "+((Monster)ms).default_x+" "+(player.x-((Monster)ms).default_x)+" @ "+player.y+" > "+((Monster)ms).default_y+" "+(player.y-((Monster)ms).default_y));
								player.sendMessage(MessageCreator.createMsgChat(ms.id, "Đứng xa quá...không nhặt được đâu!", ms.cat));
								return;
							}
							if(player.getSlotInventory()<1){
								player.sendMessage(MessageCreator
										.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "1")));
								return;
							}
							Actor tuinhatngoc=player.getItemInInventoryByIDTemplate(ItemTemplate.TUI_NHAT_NGOC, -1);
							if(tuinhatngoc==null){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_CO_TUI_NHAT_NGOC));
								return;
							}
							try {
								ms.map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(ms.id, Actor.CAT_MONSTER), ms.region);
							} catch (IOException e) {
							}
							player.doUseItem((short)tuinhatngoc.getIdTemplate(), 1, -1);
							ms.isDead = true;
							ms.hp = 0;
							ms.map.getRegion(ms.region).removeMonster(ms);
							allMonsterNgoc.remove(ms);
							removeMonsterNgoc(ms);
							ms.onDie(player, 0, player);
							Item item=new Item(All_ITEM_TEMPLATE.get(ms.getMonsterTemplate().idItemGet));
							player.addItemInventory(item);
							player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được 1 "+item.getName()));
							Database.instance.saveOrtherLog("", player.charname, "nhat duoc "+item.getName()+":"+item.getInfoSave(), "nhatngoc");
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+player.charname+" vừa nhặt được "+item.getName()));
							// nhặt dc ngọc chỗ này
							
							
							/*player.timeGetItem=new TimeCountDown(Text.THU_THAP,ms.cat,ms.id,System.currentTimeMillis()+5000);
							player.timeGetItem.actor=ms;
							player.timeGetItem.lock=1;
							player.timeGetItem.color=ms.getColorItem();
							player.timeGetItem.idItemTemplate=ms.getMonsterTemplate().idItemGet;
							player.sendMessage(MessageCreator.createMsgTimeCountdown(player.timeGetItem.info, 5, ms.cat, ms.id,1,-1));*/
	//						doSendEffHaiQua(player, 5000);
						}
					}
					Vector<NewCharQuest>allquestrv=player.getAllQuestWorking();
					short idItemGet = 131;
					for(int i=0;i<allquestrv.size();i++){
						NewCharQuest q=allquestrv.get(i);
						InfoQuestTemplate info=q.getTemplate();
						if(info.type==QuestTemplate.TYPE_GET_ITEM){
							for(int j=0;j<info.monsterKill.size();j++){
								if(ms.getMonsterTemplate().id==info.monsterKill.get(j)){
									if(info.monsterKill.get(j)==89 || info.monsterKill.get(j)== 95 || info.monsterKill.get(j)== 93){
										if(ms.getMonsterTemplate().id == 93)
											idItemGet = 643;
										else if(ms.getMonsterTemplate().id == 95)
											idItemGet = 644;
										player.timeGetItem=new TimeCountDown(Text.THU_THAP,ms.cat,ms.id,System.currentTimeMillis()+5000);
										player.timeGetItem.actor=ms;
										player.timeGetItem.idItemTemplate=idItemGet;
										player.sendMessage(MessageCreator.createMsgTimeCountdown(player.timeGetItem.info, 5, ms.cat, ms.id,1,-1));
										return;
									}
								}
							}
						}
					}
					if(ms.isQuaThuHoach()){// hai trai trong map hai qua
						if(!inRangeActor(player,ms,48)){
							player.sendMessage(MessageCreator.createMsgChat(ms.id, "Đứng xa quá...không hái được đâu!", ms.cat));
							return;
						}
//						if(ms.getMonsterTemplate().id == RegionHaiQua.ID_CAY_VANG)
//							idItemGet = 781;
//						else if(ms.getMonsterTemplate().id == RegionHaiQua.ID_CAY_CAM)
//							idItemGet = 779;
//						else if(ms.getMonsterTemplate().id == RegionHaiQua.ID_CAY_TIM)
//							idItemGet = 780;
						player.timeGetItem=new TimeCountDown(Text.THU_THAP,ms.cat,ms.id,System.currentTimeMillis()+7000);
						player.timeGetItem.actor=ms;
						player.timeGetItem.idItemTemplate=-1;
						if(player.getSession().isVersion227())
							player.sendMessage(MessageCreator.createMsgTimeCountdown(player.timeGetItem.info,7, ms.cat, ms.id,1,-1));
						else{
							System.out.println("GUI EFF HAI QUA");
							doSendEffHaiQua(player, 7000);
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	static int getPromotionTopup(){
		for(int i=0;i<Char.dayTopUp.size();i++){
			if(Char.getDayOpen(0).equals(Char.dayTopUp.get(i))){
				return 100;
			}
		}
		if(Char.getDayOpen(0).equals("2017-06-26")||Char.getDayOpen(0).equals("2017-06-27")||Char.getDayOpen(0).equals("2017-06-28")||Char.getDayOpen(0).equals("2017-06-29")||Char.getDayOpen(0).equals("2016-12-25")||Char.getDayOpen(0).equals("2016-12-26")){
			return 200;
		}
		return 0;
	}
	private void doFromNap(Char player, Message message){
		if(player==null)
			return;
		String menu[]=new String[]{Text.NAP_TIEN,Text.NHAN_QUA,Text.NHAN_QUA+"(7n)",Text.NHAN_QUA+"(BC)",Text.NHAN_QUA+"(PB)",Text.NHAN_QUA+"(TL)",Text.MA_QUA_TANG,Text.KIM_CUONG,Text.NAP_SMS};
		if(player.getSession()!=null&&player.getSession().isIphoneStore()){
			menu=new String[]{Text.FORUM,Text.NHAN_QUA,Text.NHAN_QUA+"(7n)",Text.NHAN_QUA+"(BC)",Text.NHAN_QUA+"(PB)",Text.NHAN_QUA+"(TL)"};
		}
		
		player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU, 4,"",RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU,new short[menu.length],0));
//		player.sendMessage(MessageCreator.createMsgInputText(-32002, 0, RequestNPCInfoHandler.naptext, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, Text.NAP_TIEN,Text.NAP_TIEN,""));
		/*if(Text.LANGUAGE==Text.INDO){
			player.sendMessage(MessageCreator.createServerAlertMessage("Apakah Anda ingin memasukkan koin?", "http://ksatriaonline.indonaga.com/coda/"));
			return;
		}
		if(player.getSession().isAndroidStore()||player.getSession().isWP()||player.getSession().isIPStore()){
//			player.sendMessage(MessageCreator.createServerAlertMessage("Để nạp tiền, vui lòng đăng nhập vào diễn đàn trò chơi.", ""));
			return;
		}
		if(Text.LANGUAGE ==Text.ENGLISH||Text.LANGUAGE ==Text.INDO)
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.WELLCOME, ""));
		else
			player.sendMessage(MessageCreator.createMsgForm(MessageCreator.NAP_TIEN, RequestNPCInfoHandler.naptext, "Nạp tiền", "Nạp"));*/
	}
	private synchronized void doNapGoogle(Char player, Message message) {
		try {
			/*if(player.nNapgoogle<=0&&TeamServer.isServerUSA()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Players can only top up once per day.  Please try again tomorrow.", ""));
				return;
			}*/
			String productId=message.dis.readUTF();
			String token=message.dis.readUTF();
			String gpaid="";
			try {
				gpaid=message.dis.readUTF();
			} catch (Exception e) {
			}
			System.out.println("PRODUCTID: "+productId);
			System.out.println("TOKEN: "+token);
			System.out.println("GPAID: "+gpaid);
			Database.instance.saveAllLog("", player.getName(), "gui yc nap "+productId+" GPA "+gpaid, "guinapgoogle");
			int money = 0;
			int moneyKM=0;
			if(productId.equals("nlgem10"))
				money = 24;
			else if(productId.equals("nlgem30"))
				money = 84;
			else if(productId.equals("nlgem70"))
				money = 150;
			else if(productId.equals("nlgem180"))
				money = 350;
			else if(productId.equals("nlgem380"))
				money = 1000;
			else if(productId.equals("nlgem800"))
				money = 2500;
			int pc=getPromotionTopup();
			moneyKM=(money*pc/100);
			money+=moneyKM;
			/*if(!TeamServer.isServerUSA()){
				if(productId.equals("5l_gold_10"))
					money = 24;
				else if(productId.equals("5l_gold_30"))
					money = 84;
				else if(productId.equals("5l_gold_70"))
					money = 150;
				else if(productId.equals("5l_gold_180"))
					money = 350;
				else if(productId.equals("5l_gold_380"))
					money = 1000;
				else if(productId.equals("5l_gold_800"))
					money = 2500;
			}
			else{
				if(productId.equals("hs_gold_10"))
					money = 40;
				else if(productId.equals("hs_gold_30"))
					money = 100;
				else if(productId.equals("hs_gold_70"))
					money = 300;
				else if(productId.equals("hs_gold_180"))
					money = 650;
				else if(productId.equals("hs_gold_380"))
					money = 1400;
				else if(productId.equals("hs_gold_800"))
					money = 3750;
				else if(productId.equals("hs_gold_1000"))
					money = 8000;
				int pc=getPromotionTopupUsa();
				moneyKM=(money*pc/100);
				money+=moneyKM;
			}*/
			boolean isNapok=false;
			if(GoogleAPIAccess.instance().validatePurchase(productId, token)){
				if(Database.instance.checkKey(token, money, player.getName(),gpaid)){
//					int luong = money;
//					player.luong+=money;
					player.addLuong(money);
//					player.diemNaptien+=money;
					player.sendMessage(MessageCreator.DeleteItem(null, player));
					Database.instance.saveAllLog("", player.getName(), "Nap "+money+" luong google, km="+moneyKM+" gpaid= "+gpaid, "napgoogle");
					player.timeCamMuaBanGiaoDich=System.currentTimeMillis()+50*60*60000;
					Message msg=new Message(CMD_SERVER.GET_NAP_STORE_GOOGLE);
					msg.dos.writeUTF(productId);
					player.sendMessage(msg);
					if(money>0){
						player.sendMessage(MessageCreator.createMsgChat(player.id, Text.NHAN_DUOC_LUONG_NAP_GOOGLE.replace("@", money+""),Actor.CAT_PLAYER));
					}
					/*if(TeamServer.isServerUSA()){
						player.nNapgoogle--;
						if(player.nNapgoogle<=0)
							player.nNapgoogle=0;
					}*/
					isNapok=true;
				}
				else{
					Message msg=new Message(CMD_SERVER.GET_NAP_STORE_GOOGLE);
					msg.dos.writeUTF(productId);
					player.sendMessage(msg);
				}
			}
			/*if(!isNapok&&TeamServer.isServerUSA()){
				player.countTopupFail++;
				if(player.countTopupFail>3){
					listAcountLock.put(player.getSession().username.toLowerCase(), player.getSession().username.toLowerCase());
					Database.instance.saveAllLog("", player.charname, player.charname+" bi khoa acount "+player.getSession().username+" >> "+player.countTopupFail, "hacknapgoogle");
					CharManager.instance.kickPlayer(player);
				}
			}*/
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doNapApple(Char player, Message message) {
		try {
			
			if(!player.session.isIphoneStore())
				return;
			
			byte idSandbox = message.dis.readByte();// 1 = sandbox - 0 = real
			boolean isSandbox = idSandbox==1;
			String receipt = message.dis.readUTF();
			String productId = message.dis.readUTF();
			String username = player.getName();
			int gameid = TeamServer.getGameIDNapTien();
			int server = TeamServer.server;
			
			String strUrl = "http://123.30.174.212/sms/inapp.php";
			String param = "receipt="+receipt+"&sandbox="+isSandbox+"&user="+username+"&gameid="+gameid+"&server="+server;
			String rqPost = Net.getHttpPost(strUrl, param).trim();// tra ve bang 1 la fail
			String log = "Mua goi: "+ productId+".. Sandbox: "+idSandbox+". Luong truoc: "+ player.getLuong()+"... RS: "+ rqPost;
			
			if(rqPost.equals("1"))
			{
				//that bai
				player.sendMessage(MessageCreator.createServerAlertMessage("Có lỗi xảy ra, Vui lòng thử lại sau", ""));
				
			}else
			{
				player.sendMessage(MessageCreator.createServerAlertMessage("Nạp tiền thành công", ""));
			}
			
			Database.instance.saveAllLog("",player.getName(), log , "IN_APP_IOS");
		    
		    
		} catch (Exception e) {
		}
	}
	public static Hashtable<String, String> listAcountLock=new Hashtable<String, String>();
	public void doNapSMS(Char player,int type,String cardID,String cardCode){
		try {
			if(!onSMS){
				player.sendMessage(MessageCreator.createServerAlertMessage(Text.LOCK_FUNCTION, ""));
				return;
			}
			String url="";
			String info="Nạp ";
			if(type==0){// luong
				url=Net.url[4][0];
				info+="Luong ALL ";
			}else if(type==1){
				url=Net.url[4][1];
				info+="Xu ALL ";
			}
			url+=player.getName()+"&cardid="+cardID+"&cardcode="+cardCode+"&acount="+player.getSession().username+"&provider="+0/*player.getSession().clientProvider*/+"&game="+TeamServer.getGameIDNapTien()+"&moneytype="+(type==0?"luong":"xu")+"&server="+TeamServer.server+"&agent="+0/*player.getSession().agentProvider*/;
			System.out.println(url);
			String noidug=Net.getHttp(url);
			player.sendMessage(MessageCreator.createServerAlertMessage(noidug,""));
			Database.instance.saveLogNapMoney(player.getName(),cardID+"|"+cardCode+"|"+noidug);
		} catch (Exception e) {
			System.out.println("LOI NAP TIEN "+e.toString());
		}
	}
	
	private void doGetInfoNap(Char player, Message message) {
		try {
			short type = message.dis.readShort();// hanh dong tuong ung cho
			byte size = message.dis.readByte();
			String data[]=new String[size];
			for(int i=0;i<data.length;i++){
				data[i] =message.dis.readUTF();
			}
			if(type==MessageCreator.NAP_TIEN){// nap tien
				doNapSMS(player, 0, data[0], data[1]);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	private void doListInfo(Char player, Message message) {
		// TODO Auto-generated method stub
		try {
			byte type = message.dis.readByte();
			String title=message.dis.readUTF();
			byte indexAction = message.dis.readByte();
			short indexInList = message.dis.readShort();
//			System.out.println("TYPE NHAN DC: "+type+" >> "+indexAction+" >> "+indexInList+" >> "+title);
			if(type==MessageCreator.TYPE_LIST_PLAYER){
				if(title.equals(Text.THACH_DAU_MON_PHAI)){
					doListPkMonPhai(player, indexAction, indexInList,-1);
				}else if(title.equals(Text.THACH_DAU_TOP_300)){
					doListPkMonPhai(player, indexAction, indexInList,300);
				}else if(title.equals(Text.THACH_DAU_VUOT_100)){
					doListPkMonPhai(player, indexAction, indexInList,100);
				}else
				if(title.equals(Text.TITLE_LIST_FRIEND_LIST)){
					doListFriend(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_TOP_DANH_VONG)){
					doListDanhVong(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_TOP_LEVEL)){
					doListLevel(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_TOP_LUONG)){
					doListLuong(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_TOP_XU)){
					doListXu(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_MEM_CLAN)){
					player.doListMemberClan(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_LOI_DAI)){
					doListLoiDai(player, indexAction, indexInList);
				}else
				if(title.contains(Text.TITLE_LIST_MAP)){
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không thể sử dụng chức năng này khi đang vận tiêu", ""));
						return;
					}
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không thể sử dụng chức năng này khi đang hộ tống", ""));
						return;
					}
					if(player.isCuop || player.isCuop()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không thể sử dụng chức năng này khi đang cướp", ""));
						return;
					}
					doListMap(player, indexAction, indexInList,title);
				}if(title.equals(Text.TOP_HOAT_DONG)){
					doListHoatDong(player, indexAction, indexInList);
				}
			}else if(type==MessageCreator.TYPE_LIST_CENTER){
				if(title.equals(Text.LEVEL)){
					if(player.allItem[Char.PLACE_WEARING][Char.POS_WEAPON]==null&&!player.nhapmon){
						player.sendMessage(MessageCreator.createMsgChat(player.id, Text.KO_DUOC_RA_KHOI_LANG,Actor.CAT_PLAYER));
						return;
					}
					if(!player.nhapmon){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể dịch chuyển khi chưa nhập môn."));
						return;
					}
					if(player.monsterQuest!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển map khi dẫn người yêu theo"));
						return;
					}
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_DICH_CHUYEN_KHI_DANG_VAN_TIEU));
						return;
					}
					if(!player.canTeleport()){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_DICH_CHUYEN));
						return;
					}
					if(player.isBiMa()){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển map khi đang bị biến thành bí ma"));
						return;
					}
					player.sendMessage(MessageCreator.createMsgListMapInfo(indexInList));
				}else
				if(title.equals(Text.TITLE_LIST_KHU)){
					if(player.monsterQuest!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể sử dụng khi đang dắt Tiểu Hổ về nhà."));
						return;
					}
					if(!player.canTeleport()){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển khu khi đang hộ tống"));
						return;
					}
					doChangeRegion(player, indexAction, indexInList);
				}else
				if(title.equals(Text.TITLE_LIST_LOI_DAI)){
//					doChangeRegion(player, indexAction, indexInList);
					Map m=RealController.mapList.get(ID_MAP_LOI_DAI);
					MatchLoiDai match=MapLoiDai.listMatch.get(indexInList);// vi tri trong danh sach
					RegionLoiDai rg=(RegionLoiDai)m.getRegion(match.idRegion);
					if(rg!=null&&!rg.isFinish){
						player.map.move2Map(player, 22,29, ID_MAP_LOI_DAI, match.idRegion);
					}
				}else if(title.equals(Text.LIST_CUU_SAT)){
					if(!player.map.isMapLang()){// ko cho phep bao thu neu ko dang o lang
						return;
					}
					if(player.monsterQuest!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể báo thù khi dẫn người yêu theo"));
						return;
					}
					Char p=CharManager.instance.getCharByCharName(player.listCuuSat.get(indexInList));
					if(p==null){
						p = CharManager.instance
								.getCharByCharNameOut(player.listCuuSat.get(indexInList));
					}
					if(p!=null){
						if(p.onMapTranhDoatLanhTho()||p.map.isMapChoSinhTu()||p.map.isMapSinhTu()||p.map.isMapHangDong()||p.map.isMapHaiQua()||p.map.ismapThachDau()||p.map.ismapPk()||p.map.isMapLoiDai()||p.map.isMapMineral()||p.map.isMapPhoBan()
								||p.map.isMapChoLoiDai()||p.map.isMapTu()||p.map.mapId == 44||p.map.isMapDauTruongTuDo()||p.map.isMapBanhang()||isMapVuotAiHangDong(p.map.mapId)){
							player.sendMessage(MessageCreator.createMsgChat(player.id, "Không thể báo thù khi người chơi đang ở trong các khu vực đặc biệt", Actor.CAT_PLAYER));
						}else{
							CharInfo c=TopInfo.ALL_CHAR.get(p.charDBID);
							if(c!=null&&c.baothu.get(player.charname)!=null){
								// hien thong bao bao thu ton luong cho nay;
								player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_BAO_THU+indexInList, MessageCreator.OK_CONFIRM_BAO_THU, "Bạn muốn báo thù "+p.charname+" với chi phí 2 lượng không ?"));
								
							}else{
								Region rg=p.map.getRegion(p.region);
								if(rg!=null&&!rg.isNotFull()){
									player.sendMessage(MessageCreator.createMsgChat(player.id, "Khu "+p.charname+"  đang đứng đã đầy.", Actor.CAT_PLAYER));
									return;
								}
								player.map.move2Map(player, p.x/Map.size, p.y/Map.size, p.mapID, p.region);
								if(c!=null){
									c.baothu.put(player.charname, new Byte((byte)1));
								}
								
							}
						}
					}else {
						player.sendMessage(MessageCreator.createServerNotifyWhite(player.listCuuSat.get(indexInList)+" hiện tại không có trong game"));
					}
				}else if(title.equals(Text.TITLE_LIST_TOP_CLAN_LEVEL)){
					Clan clan=Clan.V_ALL_CLAN.get(indexInList);
					Vector<InfoAlertSystem> info = clan.getClanInfoSend2Client(null);
					MessageCreator.createListAlert(clan.clan_name,info, player,-1);
				}else if(title.equals(Text.TITLE_LIST_TOP_CLAN_RICH)){
					Clan clan=Clan.V_ALL_CLAN_RICH.get(indexInList);
					Vector<InfoAlertSystem> info = clan.getClanInfoSend2Client(null);
					MessageCreator.createListAlert(clan.clan_name,info, player,-1);
				}
			}
			/*switch (type) {
			case MessageCreator.TYPE_LIST_FRIEND:
				doListFriend(player, indexAction, indexInList);
				break;

			default:
				break;
			}*/
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doListPkMonPhai(Char player, byte indexAction,short indexInList,int type) {
		try {
			if(indexAction==0){// xem thong tin
				
			}else if(indexAction==1){// thach dau
				if(player.luot_pk<=0)
					return;
				CharInfo cinfo=TopInfo.ALL_CHAR.get(player.charDBID);
				if((type==-1||type==300)&&cinfo.idRank!=CharInfo.ID_RANK_NORMAL||type==100&&cinfo.idRank!=CharInfo.ID_RANK_BRONZE){
					return;
				}
				if(type==300&&cinfo.idRank==CharInfo.ID_RANK_NORMAL&&cinfo.pointLeoRank<=300)
					return;
				if(type==100&&cinfo.idRank==CharInfo.ID_RANK_BRONZE&&cinfo.pointLeoRank<=100)
					return;
				int rankleo=type;
				if(type==100)
					rankleo=cinfo.pointLeoRank-100;
				Vector<CharInfo>list=TopInfo.getListTop(-1,cinfo.idRank,player,rankleo);
				CharInfo cinfo1=list.get(indexInList);
				if(cinfo1.listPkWin.get(player.charDBID)!=null){
					long time=cinfo1.listPkWin.get(player.charDBID);
					if(System.currentTimeMillis()-time<0){
						long t=(time-System.currentTimeMillis())/000;
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.THACH_DAU_SAU.replace("@", cinfo1.name).replace("#", t+""), ""));
						return;
					}
				}
				cinfo1.listPkWin.remove(player.charDBID);
				Map m=RealController.mapList.get(ID_MAP_PK);
				int idRegion=m.initRegionThachDau(list.get(indexInList).pointLeoRank,CharInfo.TYPE_RANK_SERVER);
				player.name_char_PK=list.get(indexInList).name;
				InfoThachDau info=new InfoThachDau();
				info.p1=player;
				info.idRegion=idRegion;
				info.isPk=true;
				Region rg=player.map.getRegion(player.region);
				rg.allInfoThachDau.add(info);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doListXu(Char player, byte indexAction, short indexInList) {
		CharInfo charInfo = null;
		Message msg = null;
		charInfo=TOP_XU.get(indexInList);
		player.allInfoalert.removeAllElements();
		switch (indexAction) {
		case 0:// xem chi tiet 
			InfoAlertSystem info=new InfoAlertSystem();
			info.title="Thông tin.";
			info.option.add("- Tổng xu: "+charInfo.xu);
			player.allInfoalert.add(info);
			MessageCreator.createListAlert(charInfo.name.toUpperCase(),player.allInfoalert, player,-1);
			break;
		case 1:// Xem thong 
			if(charInfo!=null){
				Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
				if(pchat==null){
					pchat = CharManager.instance
							.getCharByCharNameOut(charInfo.name);
				}
				if(pchat!=null){
					player.sendMessage(MessageCreator.createCharWearingMessage(pchat));
				}else player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
			}
			break;
		}
	}
	private void doListLuong(Char player, byte indexAction, short indexInList) {
		CharInfo charInfo = null;
		Message msg = null;
		charInfo=TOP_LUONG.get(indexInList);
		player.allInfoalert.removeAllElements();
		switch (indexAction) {
		case 0:// xem chi tiet 
			InfoAlertSystem info=new InfoAlertSystem();
			info.title="Thông tin.";
			info.option.add("- Tổng lượng: "+charInfo.luong);
			player.allInfoalert.add(info);
			MessageCreator.createListAlert(charInfo.name.toUpperCase(),player.allInfoalert, player,-1);
			break;
		case 1:// Xem thong 
//			System.out.println("XEM THONG TIN");
			if(charInfo!=null){
				Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
				if(pchat==null){
					pchat = CharManager.instance
							.getCharByCharNameOut(charInfo.name);
				}
				if(pchat!=null){
					player.sendMessage(MessageCreator.createCharWearingMessage(pchat));
				}else player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
			}
			break;
		}
	}
	private void doListLoiDai(Char player, byte indexAction, short indexInList) {
//		System.out.println("XEM TOP :" +indexInList+" >> "+player.topTemp.size());
		CharInfo charInfo = null;
		Message msg = null;
		switch (indexAction) {
		case 0:
			charInfo=player.topTemp.get(indexInList);
			if(charInfo!=null){
				try {
					Vector<InfoAlertSystem> allInfoalert = new Vector<InfoAlertSystem>();
					InfoAlertSystem info = new InfoAlertSystem();
					info.title = "Tên: " + charInfo.name;
					info.option.add("- " + Text.DIEM_LOI_DAI + ": "
							+ ALL_CHAR_LOI_DAI.get(charInfo.nhomThidau).get(charInfo.charDBid).point);
					allInfoalert.add(info);
					MessageCreator.createListAlert(charInfo.name.toUpperCase(),allInfoalert, player, -1);
					
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			break;
		case 1:// Xem thong 
//			System.out.println("XEM THONG TIN");
			charInfo=player.topTemp.get(indexInList);
			if(charInfo!=null){
				Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
				if(pchat==null){
					pchat = CharManager.instance
							.getCharByCharNameOut(charInfo.name);
				}
				if(pchat!=null){
					player.sendMessage(MessageCreator.createCharWearingMessage(pchat));
				}else player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
			}
			break;
		case 3:
			charInfo=player.topTemp.get(indexInList);
			if (charInfo != null) {
				if (charInfo.charDBid == player.charDBID) {
					// sendMessage(MessageCreator.createServerNotifyWhite("Không thể chat với chính mình"));
					return;
				}
				Char pchat = CharManager.instance.getCharByCharName(charInfo.name);
				if(pchat==null){
					pchat = CharManager.instance
							.getCharByCharNameOut(charInfo.name);
				}
				if (pchat != null) {
					player.sendMessage(MessageCreator
							.createCharWearingMessage(pchat));
				} else
					player.sendMessage(MessageCreator
							.createServerAlertMessage(Text.NO_ONLINE,
									""));
			}
			break;
		}
		player.topTemp.removeAllElements();
	}
	private void doListLevel(Char player, byte indexAction, short indexInList) {
		CharInfo charInfo = null;
		Message msg = null;
		charInfo=TOP_LEVEL.get(indexInList);
		if(charInfo==null){
			return;
		}
		Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
		if(pchat==null){
			pchat = CharManager.instance
					.getCharByCharNameOut(charInfo.name);
		}
		if(pchat==null){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
			return;
		}
		switch (indexAction) {
		case 0:// Xem chi tiet item 
				player.sendMessage(MessageCreator.createCharWearingMessage(pchat,player));
			break;
		case 1:// chat 
			if(charInfo!=null){
				if(pchat!=null){
					pchat.sendMessage(MessageCreator.createMsgChatPlayer(player.getName(),Text.HELLO, 0,""));
					player.sendMessage(MessageCreator.createMsgChatPlayer(pchat.getName(),Text.HELLO, 1,""));
				}
			}
		break;
		}
	}
	private void doListHoatDong(Char player, byte indexAction, short indexInList) {
		CharInfo charInfo = null;
		Message msg = null;
		charInfo=TOP_HOAT_DONG.get(indexInList);
		if(charInfo==null&&indexAction!=1){
			return;
		}
		Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
		if(pchat==null){
			pchat = CharManager.instance
					.getCharByCharNameOut(charInfo.name);
		}
		if(pchat==null&&indexAction!=2){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
			return;
		}
		switch (indexAction) {
		case 0:// Xem chi tiet item 
				player.sendMessage(MessageCreator.createCharWearingMessage(pchat,player));
			break;
		case 2:// xem them
			if(player.idPageTop*15<TOP_HOAT_DONG.size()){
				player.idPageTop++;
			}else {
				player.idPageTop=0;
			}
			doSendTopHoatDong(player,player.idPageTop);
			break;
		case 1:// char 
			if(charInfo!=null){
				if(pchat!=null){
					pchat.sendMessage(MessageCreator.createMsgChatPlayer(player.getName(),Text.HELLO, 0,""));
					player.sendMessage(MessageCreator.createMsgChatPlayer(pchat.getName(),Text.HELLO, 1,""));
				}
			}
		break;
		}
	}
	private void doListDanhVong(Char player, byte indexAction, short indexInList) {
		CharInfo charInfo = null;
		Message msg = null;
		switch (indexAction) {
		case 1:// Xem thong 
//			System.out.println("XEM THONG TIN");
			charInfo=TOP_DANH_VONG.get(indexInList);
			if(charInfo!=null){
				Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
				if(pchat==null){
					pchat = CharManager.instance
							.getCharByCharNameOut(charInfo.name);
				}
				if(pchat!=null){
					player.sendMessage(MessageCreator.createCharWearingMessage(pchat));
				}else player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
			}
			break;
		}
	}
	private void doChangeRegion(Char player, byte indexAction, short indexInList) {
		try {
			if(player==null)
				return;
			if(!player.changeMapOk&&!player.isAdmin)
				return;
			if(player.hp<=0)
				return;
			if(player.region==indexInList)
				return;
			if(indexInList>=ALL_REGION.size()){
				return;
			}
			if(ALL_REGION.get(indexInList).isRegionVantieu&&player.isKiller()){
				player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ có thương nhân và cướp mới được phép vào khu này"));
				return;
			}
			if(player.tempIsBot>0){
				player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển khu khi đang mở gian hàng."));
				return;
			}
			if(player.monsterVanTieu!=null&&player.monsterVanTieu.map.mapId==player.mapID&&player.region==player.monsterVanTieu.region){
				player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_CHUYEN_KHU_KHI_DANG_VAN_TIEU));
				return;
			}
			if(player.map.isMapDauTruongTuDo()&&isStartDauTruongTuDo()){
				CharDauTruongTuDo c=CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.get(player.charDBID);
				if(c!=null&&c.timeChuyenMap-System.currentTimeMillis()>0){
					return;
				}
			}
			if(isMapTranhDoatLanhTho()&&indexInList == TranhDoatLanhTho.ID_REGION_WAR && TranhDoatLanhTho.isTimeTranhDoatLanhTho()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Không thể vào khu vực này khi đang diễn ra tranh đoạt lãnh thổ", ""));
				return;
			}
			if(player.map.isMapMineral()&&MapMineral.isChienTruongDienRa){
				if(indexInList>=ChienTruongBang.getAllRegion()){
					player.sendMessage(MessageCreator.createServerAlertMessage("Không thể vào khu vực này khi chiến trường đang diễn ra", ""));
					return;
				}
			}
			if(player.map.isMapSinhTu() || player.map.mapId == 107)
				return;
			Region rg=ALL_REGION.get(indexInList);
			if((rg==null||!rg.isNotFull())&&!player.isAdmin){
				player.sendMessage(MessageCreator.createServerAlertMessage("Khu đầy. Xin chọn khu khác", ""));
				return;
			}
			move2Map(player, player.x/Map.size, player.y/Map.size, player.mapID, indexInList);
		} catch (Exception e) {
		}
	}
	private void doListFriend(Char player, int indexAction, short indexInlist)
	{
		try {
			if(player==null)
				return;
			player.actionTem = null;
			CharInfo charInfo = null;
			Message msg = null;
			switch (indexAction) {
			case 0:// Xem thong 
//				System.out.println("XEM THONG TIN");
				charInfo=player.listFriend.vallCharInfo.get(indexInlist);
				if(charInfo!=null){
					Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
					if(pchat==null){
						pchat = CharManager.instance
								.getCharByCharNameOut(charInfo.name);
					}
					if(pchat!=null){
						player.sendMessage(MessageCreator.createCharWearingMessage(pchat));
					}else player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
				}
				break;
			case 1:// chat
				// neu la msg chat thi gui msg thong bao co ng chat ve cho ca 2
				charInfo=player.listFriend.vallCharInfo.get(indexInlist);
				if(charInfo!=null){
					Char pchat=CharManager.instance.getCharByCharName(charInfo.name);
					/*if(pchat==null){
						pchat = CharManager.instance
								.getCharByCharNameOut(charInfo.name);
					}*/
					if(pchat!=null){
						pchat.sendMessage(MessageCreator.createMsgChatPlayer(player.getName(),Text.HELLO, 0,""));
						player.sendMessage(MessageCreator.createMsgChatPlayer(pchat.getName(),Text.HELLO, 1,""));
					}else player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_ONLINE, ""));
				}
				break;
			case 2:// xoa 
				FriendTemplate frt = player.listFriend;//Database.instance.getFriend(player.charDBID);
				if(frt==null||frt.allCharInfo.size()==0)
				{
					// chua co ai trong danh sach ban be
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				if(frt.allCharInfo.size()<=0|| frt.allCharInfo.size()<=0)
				{
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				if(indexInlist<0|| indexInlist> frt.vallCharInfo.size()-1)
					return;
				charInfo = frt.vallCharInfo.get(indexInlist);
				if(charInfo==null)
				{
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_CO_TRONG_DANH_SACH_BAN));
					return;
				}
				player.actionTem = new ActionTemplate();
				player.actionTem.short_value = indexInlist;// dung luu tam index ban muon xoa
				msg = MessageCreator.createMsgPopUp(player.id, MessageCreator.OK_HUY_BAN_BE, TextVN.getHuyKetBan(charInfo.name));
				player.sendMessage(msg);
				break;
			}
			
		} catch (Exception e) {

		}
	}
	private void doListMap(Char player, byte indexAction, short indexInList,String title) {
		int indexlv = Integer.parseInt(title.replace(Text.TITLE_LIST_MAP+" ", "").replace("x",""))-1;
		if(indexlv >= 0){
			if(indexAction == 0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title= Data_Map_Luyen_Cong.name_map[indexlv][indexInList];
				info.option.add(Data_Map_Luyen_Cong.getContentHuongDan(indexlv, indexInList)); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.TITLE_LIST_MAP,player.allInfoalert, player,-1);
			}else if(indexAction == 1){
				if(player.getxu() < 100000){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
					return;
				}
				if(player.monsterQuest!=null){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển map khi dẫn người yêu theo"));
					return;
				}
				if(!player.canTeleport()){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển khu khi đang hộ tống"));
					return;
				}
				String info = "Chuyển ngay đến "+Data_Map_Luyen_Cong.name_map[indexlv][indexInList]+" mất 200k xu. Ngươi có đồng ý không?";
				player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_CHUYEN_MAP_NGAY+indexlv, MessageCreator.OK_CONFIRM_CHUYEN_MAP_NGAY+indexInList,info));
			}			
		}
	}
	public static int ID_WEATHER_MUA=0;
	public static int ID_WEATHER_LA=1;
	public static int ID_WEATHER_TUYET=2;
	public static int ID_WEATHER_HOA_HONG=3;
	public static int ID_WEATHER_HOA_DAO=4;
	public static int ID_WEATHER_HOA_MAI=5;
	public static int PRICE_CREATE_CLAN=500;
	private void doProcessInputText(Char player, Message message) {
		try {
			int idActor=message.dis.readShort();
			int idMenu=message.dis.readShort();//message.dis.readByte();
//			System.out.println("IDMENU: "+idMenu+" >> "+idActor);
			int ninfo=message.dis.readByte();
			if(idActor==RequestNPCInfoHandler.NPC_CREATE_BAN_DO){
				Actor manh1=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BAN_DO_KHO_BAU_1, 0);
				Actor manh2=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BAN_DO_KHO_BAU_2, 0);
				Actor manh3=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BAN_DO_KHO_BAU_3, idMenu);
				long soluong=Long.parseLong(message.dis.readUTF().trim());
				if(soluong>2000000000)
					return;
				if(manh1==null||manh1.getQuantity()<soluong||manh2==null||manh2.getQuantity()<soluong||manh3==null||manh3.getQuantity()<soluong){
					player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh bản đồ", ""));
					return;
				}
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BAN_DO_KHO_BAU));
				it.quantity=(int)soluong;
				it.lock=(byte)idMenu;
				player.addItemInventory(it);
				player.doUseItem(ItemTemplate.MANH_BAN_DO_KHO_BAU_1, (int)soluong,0);
				player.doUseItem(ItemTemplate.MANH_BAN_DO_KHO_BAU_2, (int)soluong,0);
				player.doUseItem(ItemTemplate.MANH_BAN_DO_KHO_BAU_3, (int)soluong,idMenu);
				Database.instance.saveAllLog("", player.charname, "ghep "+soluong+" ban do", "ghepbando");
				player.sendMessage(MessageCreator.createMsgChat(player.id, "Đã tạo được "+soluong+" "+it.getName(), Actor.CAT_PLAYER));
				return;
			}
			
			if(idActor == RequestNPCInfoHandler.NPC_TANG_LUONG_CHO_NGUOI_KHAC){
				if(player.vetangluong<=0){
					player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ vé", ""));
					return;
				}
				String cname=message.dis.readUTF().trim();
				if(cname.toLowerCase().equals(player.charname)){
					player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể tặng lượng cho người khác.", ""));
					return;
				}
				Char p=CharManager.instance.getCharByCharName(cname.toLowerCase());
				if(p==null){
					player.sendMessage(MessageCreator.createServerAlertMessage("Người chơi không online.", ""));
					return;
				}
				long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
				if(soluongdoi<=0||soluongdoi>=2000000000||player.vetangluong<soluongdoi){
					player.sendMessage(MessageCreator.createMsgChat(idActor, "Số lượng không hợp lệ", Actor.CAT_NPC));
					return;
				}
				if(player.getLuong()<soluongdoi*10){
					player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ lượng", ""));
					return;
				}
				player.vetangluong-=soluongdoi;
				player.subLuong((int)(soluongdoi*10));
				p.addLuong((int)(soluongdoi*10));
				p.sendMessage(MessageCreator.DeleteItem(null, p));
				player.sendMessage(MessageCreator.DeleteItem(null, player));
				Database.instance.saveAllLog("", player.charname, player.charname+" tặng "+(soluongdoi*10)+" lượng cho "+p.charname, "tangluong");
				Database.instance.saveAllLog("", p.charname, p.charname+" nhận "+(soluongdoi*10)+" lượng từ "+player.charname, "nhanluong");
				player.sendMessage(MessageCreator.createMsgChat(player.id, "Đã tặng cho "+p.charname+" "+(soluongdoi*10)+" lượng", Actor.CAT_PLAYER));
				p.sendMessage(MessageCreator.createMsgChat(p.id, player.charname+" đã tặng cho bạn "+(soluongdoi*10)+" lượng", Actor.CAT_PLAYER));
				Database.instance.saveChar(p, false);
				Database.instance.saveChar(player, false);
				return;
			}
			if(idActor == RequestNPCInfoHandler.PHAT_LUONG_CHUC_VU){
//				player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang phát triển",""));
//				return;
				Clan cl = player.getClan();
				if(cl==null || !cl.isBangChu(player.charname)){
					player.sendMessage(MessageCreator.createServerAlertMessage("Có lỗi khi phát lương", ""));
					return;
				}
				long money=Long.parseLong(message.dis.readUTF().trim());
				if(money <= 0 || money >= 2000000000){
					player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
					return;
				}
				int chucvu = idMenu+1;
				cl.phatLuongByRole(chucvu,money,player);
			}
			if(idActor == RequestNPCInfoHandler.NPC_HANG_NGA){
				if(EventTrungThu.isFinishEventTrungThu()){
					return;
				}
				long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
				if(soluongdoi<=0||soluongdoi>=2000000000){
					player.sendMessage(MessageCreator.createMsgChat(idActor, "Số lượng không hợp lệ", Actor.CAT_NPC));
					return;
				}
				if(idMenu == 0 || idMenu == 1){// doi banh nuong
					EventTrungThu.doiBanh(player,(byte)idMenu,soluongdoi);
					return;
				}
				if(idMenu == 2 || idMenu == 3){
					EventTrungThu.DoiHopBanh(player,(byte)idMenu,soluongdoi);
					return;
				}
			}else
			if(idActor == RequestNPCInfoHandler.NPC_NGUU_LANG){
				if(!EventNguuLangChucNu.isEventNguuLangChucNu())
					return;
//				if(true)
//					return;
				long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
				if(soluongdoi<=0||soluongdoi>=2000000000||soluongdoi*25000<=0){
					player.sendMessage(MessageCreator.createMsgChat(idActor, "Số lượng không hợp lệ", Actor.CAT_NPC));
					return;
				}
				if(player.getxu() < soluongdoi*25000){
					player.sendMessage(MessageCreator.createMsgChat(idActor, Text.NOT_ENOUGH_MONEY, Actor.CAT_NPC));
					return;
				}
				if(player.getSlotInventory() < soluongdoi){
					player.sendMessage(MessageCreator.createMsgChat(idActor, Text.FULL_INVEN, Actor.CAT_NPC));
					return;
				}
				short idNguyenlieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
				int count = 0;
				for (int j = 0; j < idNguyenlieu.length; j++)
					for (int i = 0; i < player.allItem[Char.PLACE_INVENTORY].length; i++) {
						Actor it = player.allItem[Char.PLACE_INVENTORY][i];
						if (it != null)
							if (it.getIdTemplate() == idNguyenlieu[j]) {
								if (it.getQuantity() < soluongdoi * 100) {
									player.sendMessage(MessageCreator.createMsgChat(player.id,"Không đủ nguyên liệu",Actor.CAT_PLAYER));
									return;
								} else count++;
							}
					}
				if(count<3){
					player.sendMessage(MessageCreator.createMsgChat(idActor, "Không đủ nguyên liệu", Actor.CAT_NPC));
					return;
				}
				Vector<Actor> gift = new Vector<Actor>();
				String info = "Doi"+ soluongdoi+" qua NGUU LANG >";
				for(int i = 0;i<soluongdoi;i++){
					Item it = EventNguuLangChucNu.getItemDoiQua(player);
					player.addItemInventory(it);
					info+= it.getInfoSave()+" | ";
					gift.add(it);
				}
				for(int i = 0;i<idNguyenlieu.length;i++){
					player.doUseItem(idNguyenlieu[i],(int) (100*soluongdoi),-1);
				}
				info+="> tien truoc khi doi "+player.getxu();
				player.subXu(soluongdoi*25000);
				info+=" > tien sau khi doi "+player.getxu();
				player.sendMessage(MessageCreator.DeleteItem(null, player));
				player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", gift));
				Database.instance.saveOrtherLog("", player.charname, info, "doiquaNL");
			}else
			if(idActor== RequestNPCInfoHandler.NPC_THU_KHO){
				if(idMenu==0){// dat mkr
					if(!player.matkhauruong.equals("")&&!player.isDatLaiMkr)
						return;
					player.isDatLaiMkr=false;
					String mkr=message.dis.readUTF().trim();
					String mkr_lai=message.dis.readUTF().trim();
					String mkr2=message.dis.readUTF().trim();
					String mkr2_lai=message.dis.readUTF().trim();
					if(BadWord.checkBadWord(mkr)||!CreateCharHandler.checkInfo(mkr)||mkr.length()<4||mkr.length()>12){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MKR_KHONG_HOP_LE, ""));
						return;
					}
					if(!mkr.equals(mkr_lai)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MKR_KHONG_TRUNG, ""));
						return;
					}
					if(BadWord.checkBadWord(mkr2)||!CreateCharHandler.checkInfo(mkr2)||mkr2.length()<4||mkr2.length()>12){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MKR2_KHONG_HOP_LE, ""));
						return;
					}
					if(!mkr2.equals(mkr2_lai)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MKR2_KHONG_TRUNG, ""));
						return;
					}
					player.isOpenMkr=true;
					player.matkhauruong=mkr;
					player.matkhauruong2=mkr2;
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.DAT_MKR_OK.replace("#", mkr),""));
				}else if(idMenu==1){// đặt lại mkr
					String mkr2=message.dis.readUTF().trim();
					if(player.matkhauruong.equals(""))
						return;
					if(!mkr2.equals(player.matkhauruong2)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MKR2_KHONG_TRUNG, ""));
						return;
					}
					player.isDatLaiMkr=true;
					player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_THU_KHO, 0, new String[]{Text.MKR,Text.NHAP_LAI+" "+Text.MKR,Text.MKR2,Text.NHAP_LAI+" "+Text.MKR2}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY},Text.MKR, Text.MKR, ""));
					
				}else if(idMenu==2){// nhap mkr
					String mkr=message.dis.readUTF().trim();
					if(player.matkhauruong.equals(""))
						return;
					if(!mkr.equals(player.matkhauruong)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MKR_KHONG_TRUNG, ""));
						return;
					}
					player.isOpenMkr=true;
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.RUONG_DO_DA_MO));
				}
			}else
			if(idActor == RequestNPCInfoHandler.NPC_LAO_AN_MAY){
				long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
				if(player.getSlotInventory() < 1){
					player.sendMessage(MessageCreator.createMsgChat(idActor, Text.FULL_INVEN, Actor.CAT_NPC));
					return;
				}
				if(soluongdoi<=0||soluongdoi>=2000000000){
					player.sendMessage(MessageCreator.createMsgChat(idActor, "Số lượng không hợp lệ", Actor.CAT_NPC));
					return;
				}
				if(player.getxu() < soluongdoi*50000){
					player.sendMessage(MessageCreator.createMsgChat(idActor, Text.NOT_ENOUGH_MONEY, Actor.CAT_NPC));
					return;
				}
				if(player.pointcuongnhiet < soluongdoi*100){
					player.sendMessage(MessageCreator.createMsgChat(idActor, "Không đủ điểm cuồng nhiệt", Actor.CAT_NPC));
					return;
				}
				String infoLog = "Diem cuong nhiet trc khi doi "+player.pointcuongnhiet;
				player.pointcuongnhiet -= soluongdoi*100;
				player.subXu(soluongdoi*50000);
				infoLog +="| diem sau khi doi "+player.pointcuongnhiet;
				Item tuiqua = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.TUI_QUA_WC));
				tuiqua.quantity = (int)soluongdoi;
				player.addItemInventory(tuiqua);
				Vector<Actor> gift = new Vector<Actor>();
				gift.add(tuiqua);
				player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
				player.sendMessage(MessageCreator.DeleteItem(null, player));
				Database.instance.saveOrtherLog("", player.charname, "Doi "+soluongdoi+" tui qua; "+infoLog, "doiquawc");
			}else
			if(idActor==RequestNPCInfoHandler.NPC_TANG_HOA){
				String charname = message.dis.readUTF().trim();
				for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
					Actor it = player.allItem[Char.PLACE_INVENTORY][i];
					if(it!=null){
						if(it.getIdTemplate()== ItemTemplate.HOA_HONG){
							if(it.getQuantity() < 1){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_AMOUNT));
								return;
							}
							if(charname.equals(player.charname)){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể tặng bản thân"));
								return;
							}
							Char charReceive = CharManager.instance.getCharByCharName(charname);
							if(charReceive == null){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Người chơi không có trên mạng"));
								return;
							}
							if(charReceive.isCharNam()){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ có thể tặng hoa cho nhân vật nữ."));
								return;
							}
							if(player.getSlotInventory() < 1){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
								return;
							}
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(EventNoel.getLoiChuc83(player.charname,charname)));
							player.doTangHoaHong(charname);
							player.doUseItem((short)it.getIdTemplate(),(int)1, it.getLock());
							if(!player.getSession().isJ2ME())
							player.sendMessage(MessageCreator.createMsgWeather(ID_WEATHER_HOA_HONG, 20,5000));
							if(!charReceive.getSession().isJ2ME())
								charReceive.sendMessage(MessageCreator.createMsgWeather(ID_WEATHER_HOA_HONG, 20,5000));
							break;
						}
					}
				}		
			}else 
			if(idActor == RequestNPCInfoHandler.NPC_ONG_GIA_NOEL){
				
				if(idMenu == 0){ // doi hop qua giang sinh
					return;
//					long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
//					if(soluongdoi<=0||soluongdoi>=2000000000)
//						return;
//					short idNguyenlieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
//					int count = 0;
//					for (int j = 0; j < idNguyenlieu.length; j++)
//						for (int i = 0; i < player.allItem[Char.PLACE_INVENTORY].length; i++) {
//							Actor it = player.allItem[Char.PLACE_INVENTORY][i];
//							if (it != null)
//								if (it.getIdTemplate() == idNguyenlieu[j]) {
//									if (it.getQuantity() < soluongdoi * 10) {
//										player.sendMessage(MessageCreator.createMsgChat(player.id,
//														"Không đủ nguyên liệu",Actor.CAT_PLAYER));
//										return;
//									} else count++;
//								}
//						}
//					if(count<3){
//						player.sendMessage(MessageCreator.createMsgChat(idActor, "Không đủ nguyên liệu", Actor.CAT_NPC));
//						return;
//					}
//					if(player.getSlotInventory()<1){
//						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
//						return;
//					}
//					Item hopqua = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HOP_QUA_GIANG_SINH));
//					hopqua.quantity = (int) soluongdoi;
//					player.addItemInventory(hopqua);
//					player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+soluongdoi+" "+hopqua.getName()));
//					for(int i = 0;i<idNguyenlieu.length;i++){
//						player.doUseItem(idNguyenlieu[i],(int) (10*soluongdoi),-1);
//					}		
//					Database.instance.saveOrtherLog("", player.charname,"doi "+soluongdoi+" "+hopqua.getName(), "doiquags");
				}else if(idMenu == 1){ // doi bo chu lay manh an
					if(EventNoel.isFinishEventNoel()){
						return;
					}
					long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
					if(soluongdoi<=0||soluongdoi>=2000000000)
						return;
					short BO_CHU[] = {ItemTemplate.KI_TU_GS_N,ItemTemplate.KI_TU_GS_O,ItemTemplate.KI_TU_GS_E,ItemTemplate.KI_TU_GS_L};
					byte count=0;
					for(int j = 0;j<BO_CHU.length;j++){
						for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
							Actor it = player.allItem[Char.PLACE_INVENTORY][i];
							if(it!=null){
								if(it.getIdTemplate()==BO_CHU[j]){
									if(it.getQuantity()<soluongdoi){
										player.sendMessage(MessageCreator.createMsgChat(idActor, "Không đủ nguyên liệu", Actor.CAT_NPC));
										return;
									}else count++;
								}
							}
						}			
					}	
					if(count<4){
						player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
						return;
					}
					if(player.getSlotInventory()<soluongdoi){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					String info = player.charname+" đổi "+soluongdoi+" bộ chữ nhận được: ";
					for(int i=0;i<soluongdoi;i++){
						Item it = dropManhAnRanDom(Map.r.nextInt(100)<50?1:0, Map.r.nextInt(100)<10?Item.COLOR_ORANGE:(Map.r.nextInt(100)<30?Item.COLOR_VIOLET:Item.COLOR_YELLOW));
						player.addItemInventory(it);
						info+= it.getName()+" ("+it.getColorItem()+"); ";
					}
					for(int i = 0;i<BO_CHU.length;i++){
						player.doUseItem(BO_CHU[i],(int) soluongdoi,-1);
					}
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+soluongdoi+" Mảnh ấn"));
					Database.instance.saveOrtherLog("", player.charname,info, "doimanhangs");	
				}else if(idMenu == 2){ // thang cap manh an dac biet
					if(EventNoel.isFinishEventNoel()){
						return;
					}
					long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
					if(soluongdoi<=0||soluongdoi>=2000000000)
						return;
					if(player.getLuong() < soluongdoi * 10 ){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
						return;
					}
					if(player.getSlotInventory() < soluongdoi){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					EventNoel.doiManhAnDacBiet(player,(int)soluongdoi);
				}
				else if(idMenu == 10||idMenu==11||idMenu==12){ // tang hoa, tui qua giang sinh, hop qua giang sinh
					/*if(EventNoel2019.isFinishEventNoel())
						return;*/
					String charname = message.dis.readUTF().trim();
					long soluongtang = Long.parseLong(message.dis.readUTF().trim());
					if(soluongtang<=0 || soluongtang>=2000000000)
						return;
					short idtemplate=ItemTemplate.HOA_GIANG_SINH;
					int pNoel=3;
					if(idMenu==11){
						idtemplate=ItemTemplate.HOP_QUA_GIANG_SINH_VUI_VE;
						pNoel=1;
					}else if(idMenu==12){
						idtemplate=ItemTemplate.TUI_QUA_GIANG_SINH_AM_AP;
						pNoel=2;
					}
//					for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
						Actor it = player.getItemInInventoryByIDTemplate(idtemplate, 0);
						if(it!=null){
							if(it.getIdTemplate()== idtemplate){
								if(it.getQuantity() < soluongtang){
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_AMOUNT));
									return;
								}
								if(charname.equals(player.charname)){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể tặng bản thân"));
									return;
								}
								Char charReceive = CharManager.instance.getCharByCharName(charname);
								if(charReceive == null){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Người chơi không có trên mạng"));
									return;
								}
								if(player.getSlotInventory() < 1){
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
									return;
								}
//								charReceive.soHoaNhan += soluongtang;
								/*charReceive.sendMessage(MessageCreator.createServerNotifyWhite(EventNoel.getLoiChuc(player.charname,charname)));
								if(soluongtang > 10){
									Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(player.charname + " vừa tặng "+ charReceive.charname+" "+soluongtang+" "+it.getName()+".Thật là tuyệt vời"));
								}*/
//								Item hopqua = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HOPQUA_HOA_GS));
								Item hopqua = new Item(All_ITEM_TEMPLATE.get(idtemplate));
								hopqua.quantity = (int) soluongtang;
								hopqua.lock=1;
								charReceive.addItemInventory(hopqua);
								charReceive.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+hopqua.quantity+" "+hopqua.getName()));
								player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+(pNoel*soluongtang)+" điểm giáng sinh."));
								Database.instance.saveOrtherLog("", player.charname,"tang "+it.getName()+" "+soluongtang+" cho "+charReceive.getName()+
										".So luong con lai "+(it.getQuantity()-soluongtang), "tanghoags");
								player.doUseItem((short)it.getIdTemplate(),(int)soluongtang, it.getLock());
								player.pointNoel+=pNoel*soluongtang;
								player.calculateAttrib(false);
								player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
								//// tang hoa
								if(!player.getSession().isJ2ME())
									player.sendMessage(MessageCreator.createMsgWeather(2, soluongtang>20?20:10,5000));
								if(!charReceive.getSession().isJ2ME())
									charReceive.sendMessage(MessageCreator.createMsgWeather(2, soluongtang>20?20:10,5000));
								if(EventNoel2019.isEventNoel())
									Database.instance.addCharTopEventNoel2019(player,(int)soluongtang);
							}
						}
//					}		
				}
				else{
					if(EventNoel.isFinishEventNoel()){
						return;
					}
					long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
					if(soluongdoi<=0||soluongdoi>=2000000){
						player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
						return;
					}
					int index = idMenu - 3;
					int slotNeed = (int) (index > 1 ? 1 : soluongdoi);
					if(player.getSlotInventory() < slotNeed){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					int sl[] = {300,50,50,50};
					int money[] = {1,10,10,10};
					short idTemplate[] = {-1,ItemTemplate.TUI_QUA_MAY_MAN,ItemTemplate.TUI_QUA_HANH_PHUC,ItemTemplate.TUI_QUA_AN_LANH};
					short idNguyenLieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.BANH_GS,ItemTemplate.CHOCOLATE_GS};
					if(index == 0)
						idNguyenLieu = new short[]{ItemTemplate.QUE_KEM};
					boolean duNguyenLieu = true;
					Vector<Actor>gift = new Vector<Actor>();
					for(int i = 0;i < idNguyenLieu.length;i++){
						Actor it = player.getItemInInventoryByIDTemplate(idNguyenLieu[i], -1);
						if(it==null || it.getQuantity() < sl[index]*soluongdoi){
							duNguyenLieu = false;
							break;
						}
					}
					if(!duNguyenLieu){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ nguyên liệu", ""));
						return;
					}
					if(player.moneyUpgrade == Char.LUONG){
						if(player.getLuong() < money[index]*soluongdoi){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MONEY, ""));
							return;
						}
					}
					if(player.moneyUpgrade == Char.XU){
						if(player.getLuongLock() < money[index]*soluongdoi){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ lượng khóa", ""));
							return;
						}
					}
					String infoLog = "luong truoc doi "+player.getLuong();
					if(player.moneyUpgrade == Char.LUONG){
						player.subLuong((int)soluongdoi*money[index]);
						infoLog+= " > Luong sau doi "+player.getLuong();
					}else{
						infoLog = "Luong khoa truoc doi "+player.getLuongLock();
						player.subLuongLock((int)soluongdoi*money[index]);
						infoLog += " > Luong khoa sau doi "+player.getLuongLock();
					}
					for(int i = 0;i < idNguyenLieu.length;i++){
						player.doUseItem(idNguyenLieu[i],(int)soluongdoi*sl[index], -1);
					}
					short idTem = idTemplate[index];
					if(idTem > -1){
						Item hopqua = new Item(All_ITEM_TEMPLATE.get(idTem));
						hopqua.quantity =(int)soluongdoi;
						if(player.moneyUpgrade == Char.XU)
							hopqua.lock = 1;
						player.addItemInventory(hopqua);
						infoLog+= " > "+(Text.NHAN+" "+soluongdoi+" "+hopqua.getName());
						gift.add(hopqua);
//						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+soluongdoi+" "+hopqua.getName()));
					}else{
						for(int i = 0;i < soluongdoi;i++){
							Item ruong = new Item(All_ITEM_TEMPLATE.get(r.nextInt(100)<40?ItemTemplate.RUONG_VANG:(r.nextInt(100)<60?ItemTemplate.RUONG_BAC:ItemTemplate.RUONG_DONG)));
							if(player.moneyUpgrade == Char.XU)
								ruong.lock = 1;
							player.addItemInventory(ruong);
							infoLog+= " | nhan "+ruong.getName();
							gift.add(ruong);
						}
					}
//					player.deleteItem(null);
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doihopquags");
					player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", gift));
					Char.updateInventory(player);
				}
//				else{
//					long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
//					if(soluongdoi<=0||soluongdoi>=2000000000)
//						return;
//					int sl[] = {20,30,40,50,50};
//					int money[][] = {{0,50000},{1,1},{1,5},{1,5},{1,10}};
//					int typeMoney = money[idMenu-4][0];
//					short idTemplate[][] = {{ItemTemplate.RUONG_VANG,1},{ItemTemplate.DA_CUONG_HOA_2,10},
//							{ItemTemplate.DA_CUONG_HOA_3,5},{ItemTemplate.BUA_BAO_HO,1},{ItemTemplate.BUA_MAY_MAN_10,1}};
//					for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
//						Actor it = player.allItem[Char.PLACE_INVENTORY][i];
//						if(it!=null){
//							if(it.getIdTemplate()== ItemTemplate.HOP_QUA_GIANG_SINH){
//								if(it.getQuantity() < sl[idMenu-4] * soluongdoi){
//									player.sendMessage(MessageCreator.createMsgChat(idActor, "Không đủ hộp quà giáng sinh", Actor.CAT_NPC));
//									return;
//								}
//								if(idMenu == 4){
//									if(player.getSlotInventory()<soluongdoi){
//										player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
//										return;
//									}
//								}else{
//									if(player.getSlotInventory()<1){
//										player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
//										return;
//									}
//								}
//								String infoMoney = "";
//								if(typeMoney == 0){
//									if(player.getxu() < money[idMenu-4][1] * soluongdoi){
//										player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
//										return;		
//									}
//									infoMoney += ".Xu truoc khi doi "+player.getxu();
////									player.xu -= money[idMenu-4][1] * soluongdoi;
//									player.subXu(money[idMenu-4][1] * soluongdoi);
//									infoMoney += ";Xu sau khi doi "+player.getxu();
//								}else{
//									if(player.luong < money[idMenu-4][1] * soluongdoi){
//										player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
//										return;
//									}
//									infoMoney += ".Luong truoc khi doi "+player.luong;
//									player.luong -= money[idMenu-4][1] * soluongdoi;
//									infoMoney += ".Luong sau khi doi "+player.luong;
//								}
//								Item hopqua = null;
//								if(idMenu == 4){
//									for(int j = 0;j<soluongdoi;j++){
//										hopqua = new Item(All_ITEM_TEMPLATE.get(idTemplate[idMenu-4][0]));
//										hopqua.quantity = 1;
//										player.addItemInventory(hopqua);
//									}
//								}else{
//									hopqua = new Item(All_ITEM_TEMPLATE.get(idTemplate[idMenu-4][0]));
//									hopqua.quantity = (int) soluongdoi*idTemplate[idMenu-4][1];
//									if(hopqua.isBuaMayMan() || hopqua.isBuaBaoHo())
//										hopqua.lock = 1;
//									player.addItemInventory(hopqua);
//								}
//								Database.instance.saveOrtherLog("", player.charname,"doi "+soluongdoi+" "+hopqua.getName()+
//										".So hop qua con lai "+(hopqua.getQuantity()-soluongdoi)+infoMoney, "doiquags");
//								player.doUseItem((short)it.getIdTemplate(), (int)soluongdoi*sl[idMenu-4], it.getLock());
//								player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+soluongdoi+" "+hopqua.getName()));
//								player.deleteItem(null);
//								return;
//							}
//						}
//					}
//				}
			}else
			if(idActor == RequestNPCInfoHandler.NPC_CHIEN_TRUONG){
				/*if(player.isDaiTuong()){
					if(idMenu !=0){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ đổi rương cùng cấp"));
						return;
					}
				}else if(player.isPhoTuong()){
					if(idMenu !=1){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ đổi rương cùng cấp"));
						return;
					}
				}else if(player.isThongLinh()){
					if(idMenu !=2){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ đổi rương cùng cấp"));
						return;
					}
				}else if(player.isHieuUy()){
					if(idMenu !=3){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ đổi rương cùng cấp"));
						return;
					}
				}else{
					if(idMenu<3){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ đổi rương cùng cấp"));
						return;
					}
				}*/
				long soluong = Long.parseLong(message.dis.readUTF().trim());
				int[] diemyeucau = {10000,6000,3000,1500,500,300};
				short[] idTemplate = {517,516,515,514,513,512};
				if(soluong<=0)
					return;
//				if(player.danhhieuCT==-1){// thua cuoc nen ko dc doi ruong
//					player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ phe thắng mới được đổi quà chiến trường", ""));
//					return;
//				}
				if(player.point_tichluy_ct < soluong*diemyeucau[idMenu]){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ điểm"));
					return;
				}
				
				if(player.getSlotInventory() < soluong){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Hành trang không đủ chổ trống"));
					return;
				}
				String name="";
				for(int i = 0;i < soluong;i++){
					Item it = new Item(All_ITEM_TEMPLATE.get(idTemplate[idMenu]));
					player.addItemInventory(it);
					name = it.getName();
				}
				player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+soluong+" "+name));
				player.point_tichluy_ct -= soluong*diemyeucau[idMenu];	
				ItemOption option = player.getOption(NameOptionItem.DIEM_CHIEN_TRUONG);//new ItemOption(NameOptionItem.DIEM_CHIEN_TRUONG, 0, 0);
				if(option==null){
					option=new ItemOption(NameOptionItem.DIEM_CHIEN_TRUONG, 0, 0);
					player.hOptions.put(NameOptionItem.DIEM_CHIEN_TRUONG, option);
				}
				option.setValue(player.point_tichluy_ct);
				player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
				Database.instance.saveOrtherLog("", player.charname,"doi "+soluong+" "+name+". Diem con lai "+player.clanWar_point, "doiruongct");
//				Database.instance.updateDiemChienTruong(player.charname, player.clanWar_point);

			}else
			if(idActor==RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN){
				if(EventHalloween.isFinishEventHalloween()){
					return;
				}
				short BO_CHU[][] = {
					{ItemTemplate.KI_TU_H,1},{ItemTemplate.KI_TU_A,1},{ItemTemplate.KI_TU_L,2},{ItemTemplate.KI_TU_O,1},
					{ItemTemplate.KI_TU_W,1},{ItemTemplate.KI_TU_E,2},{ItemTemplate.KI_TU_N,1}
					};
				long soluongdoi=Long.parseLong(message.dis.readUTF().trim());
				if(soluongdoi<=0||soluongdoi>=2000000000)
					return;
//				int sl[]={3,5,10,15,10,20,1,5};
				int sl[]={6,10,20,30,20,40,2,10};
				byte count=0;
				for(int j = 0;j<BO_CHU.length;j++){
					for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
						Actor it = player.allItem[Char.PLACE_INVENTORY][i];
						if(it!=null){
							if(it.getIdTemplate()==BO_CHU[j][0]){
								if(it.getQuantity()<BO_CHU[j][1]*sl[idMenu]*soluongdoi){
									player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
									return;
								}else count++;
							}
						}
					}			
				}	
				if(count<7){
					player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
					return;
				}
				String info="doi duoc: ";
				if(idMenu==0){// doi lenh bai 3
					if(player.getSlotInventory()<soluongdoi*2){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					for(int i=0;i<soluongdoi;i++){
						Item it = dropNglPhiPhongRanDom(Map.r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET);/*new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.LENH_BAI_GIA_TOC));*/
						player.addItemInventory(it);
						info += it.getInfoSave()+" > ";
						Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
						player.addItemInventory(ruong);
					}
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+soluongdoi+" nguyên liệu phi phong"));
//					info="doi "+soluongdoi+" lenh bai gia toc";
				}else if(idMenu==1||idMenu==2||idMenu==3){// ruong dong 5
//					menu = new String[]{"Rương đồng","Rương bạc","Rương vàng"};
//					int sl[]={5,7,10};
					if(player.getSlotInventory()<soluongdoi*2){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					short idruong[]={ItemTemplate.RUONG_DONG,ItemTemplate.RUONG_BAC,ItemTemplate.RUONG_VANG};
					for(int i=0;i<soluongdoi;i++){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(idruong[idMenu-1]));
						player.addItemInventory(it);
						Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
						player.addItemInventory(ruong);
					}
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(idruong[idMenu-1]).name));
					info="doi "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(idruong[idMenu-1]).name;
				}else if(idMenu==4){// bua may man 15
					if(player.getSlotInventory()<1+soluongdoi){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN));
					it.setQuantity((int)soluongdoi);
					/*it.lock = 1;*/
					it.lock=(byte)r.nextInt(2);
					player.addItemInventory(it);
					for(int i = 0;i<soluongdoi;i++){
						Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
						player.addItemInventory(ruong);
					}
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN).name));
					info="doi "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN).name;
				}else if(idMenu==5){// bua bao ho
					if(player.getSlotInventory()<1+soluongdoi){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO));
					it.setQuantity((int)soluongdoi);
					/*it.lock=1;*/
					it.lock=(byte)r.nextInt(2);
					player.addItemInventory(it);
					for(int i = 0;i<soluongdoi;i++){
						Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
						player.addItemInventory(ruong);
					}
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO).name));
					info="doi "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO).name;
				}else if(idMenu==6){// da 3
					if(player.getSlotInventory()<1+soluongdoi){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3));
					it.setQuantity((int)soluongdoi);
					it.lock=(byte)r.nextInt(2);
					player.addItemInventory(it);
					for(int i = 0;i<soluongdoi;i++){
						Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
						player.addItemInventory(ruong);
					}
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3).name));
					info="doi "+soluongdoi+" "+Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3).name;
				}else if(idMenu==7){// manh an
				}
				for(int i = 0;i<BO_CHU.length;i++){
					player.doUseItem(BO_CHU[i][0], (int)(BO_CHU[i][1]*sl[idMenu]*soluongdoi),-1);
				}
				Database.instance.saveOrtherLog("", player.charname, info, "doiqua");
			}else
			if(idActor==RequestNPCInfoHandler.DONATE_CLAN_XU){
				Clan cl=Clan.ALL_CLAN.get(player.idClan);
				if(cl!=null){
					long xu=Long.parseLong(message.dis.readUTF().trim());
					if(xu<0||xu>=2000000000){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Xu quyên góp không hợp lệ"));
						return;
					}
					if(player.getxu()<xu){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
						return;
					}
					Clan_Donate_Info dn = new Clan_Donate_Info(player.charDBID, ItemTemplate.XU,xu,System.currentTimeMillis());
					cl.addDonateInfo(dn);
					cl.addXu(xu);
					CharInfo ci = TopInfo.ALL_CHAR.get(player.charDBID);
					if(ci!=null){
						ci.addItemDonate(dn.getIdTemplate(),dn.getQuantity());
					}
					player.addXu(-xu);
					player.xu_gop_bang+=xu;
					player.checkfinishQuestGopXuBang(xu);
					Database.instance.save_Clan(cl);
					player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã quyên góp "+xu+" xu cho bang."));
					Database.instance.saveOrtherLog("", player.charname, "quyen gop "+xu+" xu cho bang", "gopxu");
					CharInfo c=TopInfo.ALL_CHAR.get(player.charDBID);
					c.xu_gop_bang+=xu;
					player.doSendInfoClanTouch();
				}
			}else
			if(idActor==RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU){// nap tien
				/*if(true){
					player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang bảo trì", ""));
					return;
				}*/
				if(player.isCharAo()){
					player.sendMessage(MessageCreator.createServerAlertMessage("Vui lòng xác thực nhân vật để có thể sử dụng chức năng này", ""));
					return;
				}
				if(idMenu==0){
					String seri=message.dis.readUTF();
					String mathe=message.dis.readUTF();
					doNapSMS(player, 0, seri, mathe);
				}else if(idMenu==1){// nhap ma qua tang
					String mathe=message.dis.readUTF();
					doNapSMS(player, 0, "GIFTCODE", mathe);
				}else if(idMenu==2){// chuyen phieu qua tang
					String name = message.dis.readUTF().toLowerCase();
					int soluong = Integer.parseInt(message.dis.readUTF());
					Char p = CharManager.instance.getCharByCharName(name);
					if(p == null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Người chơi không có trên mạng. Không thể nhận kim cương"));
						return;
					}
					if(p.isCharAo()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không thể tặng kim cương cho người chơi chưa xác thực tài khoản.", ""));
						return;
					}
					if(ALL_CHAR_CHUYEN_KIM_CUONG.get(player.charname)!=null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn đang chờ hoàn thành tặng Kim cương. Xin thử lại sau", ""));
						return;
					}
					if(soluong <= 0)
						return;
					CharChuyenPhieuQua c=ALL_CHAR_RECEIVE_KIM_CUONG.get(name);
					if(c!=null){
						if(c.isTimeOver()){
							ALL_CHAR_RECEIVE_KIM_CUONG.remove(name);
							c=null;
						}else{
							player.sendMessage(MessageCreator.createServerAlertMessage("Người chơi đang chờ giao dịch kim cương. Xin thử lại sau", ""));
							return;
						}
					}
					c=new CharChuyenPhieuQua();
					c.nameChuyen=player.charname;
					c.soluong=soluong;
					ALL_CHAR_RECEIVE_KIM_CUONG.put(name, c);
					ALL_CHAR_CHUYEN_KIM_CUONG.put(player.charname,new CharChuyenPhieuQua());
					
					p.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_CHUYEN_KIM_CUONG, 0,"Bạn có muốn nhận "+soluong+" kim cương từ "+player.charname+" không?"));
					
				}else if(idMenu==3){
					String hoten=BadWord.removeAccent(message.dis.readUTF());
					String diachi=message.dis.readUTF();
					String cmnd=message.dis.readUTF();
					if(hoten.length()>45){
						player.sendMessage(MessageCreator.createServerAlertMessage("Họ tên phải ngắn hơn 45 ký tự", ""));
						return;
					}
					if(hoten.equals("")){
						player.sendMessage(MessageCreator.createServerAlertMessage("Họ tên không hợp lệ.", ""));
						return;
					}
					if(diachi.equals("")){
						player.sendMessage(MessageCreator.createServerAlertMessage("Địa chỉ không hợp lệ.", ""));
						return;
					}
					if(diachi.length()>100){
						player.sendMessage(MessageCreator.createServerAlertMessage("Địa chỉ phải ngắn hơn 100 ký tự", ""));
						return;
					}
					if(cmnd.equals("")||cmnd.length()<9||cmnd.length()>12){
						player.sendMessage(MessageCreator.createServerAlertMessage("Cmnd phải có từ 9-12 ký tự", ""));
						return;
					}
					hoten=URLEncoder.encode(hoten,"UTF-8");
					String url="http://27.0.14.41/PQ/laymaPQ.php?gameid="+TeamServer.getGameIDNapTien()+"&accountname="+player.getSession().username+"&userid="+player.userID+"&hoten="+hoten+"&diachi="+diachi+"&cmnd="+cmnd;
					String info=Net.getHttpKimCuong(url);
					player.sendMessage(MessageCreator.createServerAlertMessage(info, ""));
					Database.instance.saveOrtherLog("", player.charname, "tao don hang nap km voi ten "+hoten+", dia chi: "+diachi+", cmnd: "+cmnd, "taodonhang");
				}else if(idMenu == 4){// tang ngan phieu
					if(player.getItemInInventoryByIDTemplate(ItemTemplate.NGAN_PHIEU, -1)==null){
						return;
					}
//					if(player.getLuong() < 10){
//						player.sendMessage(MessageCreator.createMsgChat(idActor, "Không có lượng thì đòi tặng ai? Đi đi, đừng làm phiền ta", Char.CAT_NPC));
//						return;
//					}
					String name = message.dis.readUTF().toLowerCase();
					Char char_nhan = CharManager.instance.getCharByCharName(name);
					if(char_nhan == null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Người chơi không có trên mạng. Không thể nhận ngân phiếu"));
						return;
					}
					if(char_nhan.isCharAo()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không thể chuyển ngân phiếu cho người chơi chưa xác thực tài khoản.", ""));
						return;
					}
					String info = "Nguoi nhan "+char_nhan.getName()+" > luong truoc khi nhan "+char_nhan.getLuong();
					char_nhan.addLuong(10);
					info+=" > luong sau khi nhan "+char_nhan.getLuong();
					char_nhan.sendMessage(MessageCreator.DeleteItem(null, char_nhan));
					Database.instance.saveChar(char_nhan, false);
					info += " || nguoi chuyen "+player.getName()+" > luong truoc khi chuyen "+player.getLuong();
					player.subLuong(10);
					info += " > luong sau khi chuyen "+player.getLuong();
					player.sendMessage(MessageCreator.DeleteItem(null, player));
					player.doUseItem(ItemTemplate.NGAN_PHIEU, 1, -1);
					Database.instance.saveChar(player, false);
					Database.instance.saveOrtherLog("", player.charname, info, "chuyennganphieu");
				}else if(idMenu==5){
					doVongQuayMayMan(player, message.dis.readUTF().trim(), 1);
				}else if(idMenu==6){
					doVongQuayMayMan(player, message.dis.readUTF().trim(), 0);
				}else if(idMenu==7){// nhap giftcode
					String code=message.dis.readUTF().trim();
//					System.out.println("code ne: "+code);
					doSetGiftCode(player, code);
				}
				/*else if(idMenu == 3){// doi phieu qua tang qua luong
					int soluong = Integer.parseInt(message.dis.readUTF());
					if(soluong <= 0){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Số lượng không hợp lệ"));
						return;
					}
					if(soluong > player.getPhieuQuaTang()){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ phiếu quà tặng để đổi"));
						return;
					}
					player.addLuong(soluong);
					player.subPhieuQuaTang(soluong);
					player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+soluong+" lượng"));
					player.sendMessage(MessageCreator.DeleteItem(null, player));
					Database.instance.saveOrtherLog("", player.charname,player.charname+" đổi "+soluong+" phiếu quà tặng sang lượng", "exchangepqt");		
				}*/
			}else if(idActor==RequestNPCInfoHandler.NPC_BACH_MI){
				if(player.userID>1000000000){// la char auto thi moi cho xac nhan
					String uname=message.dis.readUTF().trim().toLowerCase();
					String uPass=message.dis.readUTF().trim();
					String error="";
					if(Text.LANGUAGE==Text.VNI){
						try {
							long check = Long.parseLong(uname);
							if (uname.length() < 8 || uname.length() > 12||!RequestRegisterHandler.checkInfoLogin(uname)||uname.startsWith("84")||uname.startsWith("+84")) {
								error = Text.REGIST_ERR_PHONE;
								player.sendMessage(MessageCreator.createServerAlertMessage(error, ""));
								return;
							}
						} catch (Exception e) {
							if (uname.indexOf("@") == -1
									|| uname.indexOf(".") == -1||!RequestRegisterHandler.checkInfoLogin(uname)) {
								error = /*Text.REGIST_ERR_ACOUNT;*/Text.REGIST_ERR_EMAIL;
								player.sendMessage(MessageCreator.createServerAlertMessage(error, ""));
								return;
							}
						}
					}else{// ban indo or global
						if (uname.indexOf("@") == -1
								|| uname.indexOf(".") == -1||!RequestRegisterHandler.checkInfoLogin(uname)) {
							error = /*Text.REGIST_ERR_ACOUNT;*/Text.REGIST_ERR_EMAIL;
							player.sendMessage(MessageCreator.createServerAlertMessage(error, ""));
							return;
						}
					}
					if (uPass.length() < 4||!RequestRegisterHandler.checkInfoLogin(uPass)) {
						error = Text.REGIST_ERR_PASS;
						player.sendMessage(MessageCreator.createServerAlertMessage(error, ""));
						return;
					}
					player.nameCountConfirm=uname;
					player.passConfirm=uPass;
					player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_ACOUNT,MessageCreator.OK_CONFIRM_ACOUNT,Text.INFO_CONFIRM_ACOUNT+" "+uname+" "+Text.INFO_CONFIRM_PASS+uPass+" ?"));
				}else
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.IS_CONFIRM_ACOUNT, ""));
			}else if(idActor==RequestNPCInfoHandler.SET_SLOGAN){
				if(player.idClan==-1||player.chucvu_clan!=Clan.BANG_CHU){
					return;
				}
				Clan cl=Clan.ALL_CLAN.get(player.idClan);
				if(cl==null){
					return;
				}
				cl.slogan=message.dis.readUTF().trim();
				player.doSendInfoClanTouch();
				player.sendMessage(MessageCreator.createServerNotifyWhite("Khẩu hiệu Bang của bạn là: "+cl.slogan));
				Database.instance.save_Clan(cl);
			}
			else if(idActor>=RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2&&idActor<RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2+500){
				int id=idActor+abs(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2);
				if(id<0||id>player.allItem[Char.PLACE_INVENTORY2].length-1||player.allItem[Char.PLACE_INVENTORY2][id]==null){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
					return;
				}
				int soluong=0;
				try {
					soluong=Integer.parseInt(message.dis.readUTF());
				} catch (Exception e) {
				}
				if(soluong<1||soluong>player.allItem[Char.PLACE_INVENTORY2][id].getQuantity()||soluong>32000){
					player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
					return;
				}
				if(!player.allItem[Char.PLACE_INVENTORY2][id].isItemGoup()){
					return;
				}else{
					Actor it=player.allItem[Char.PLACE_INVENTORY2][id].clone();
					it.setQuantity(soluong);
					Actor itt=player.getItemInInventoryByIDTemplate(player.allItem[Char.PLACE_INVENTORY2][id].getItemTemplate().idTemplate,player.allItem[Char.PLACE_INVENTORY2][id].getLock());
					if(itt!=null&&(itt.getQuantity()+soluong>itt.getMaxQuantity())){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_DA_CO_QUA_NHIEU));
						return;
					}
					// kiem tra xem co the add them duoc nua hay khong
					if(!player.addPotionMaterialFromTuido((Item)it/*player.allItem[Char.PLACE_BAG][id]*/)){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					}else{
						Database.instance.saveOrtherLog("", player.charname, "lay "+soluong+" item tui do 1: "+player.allItem[Char.PLACE_INVENTORY2][id].getName()+" > "+player.allItem[Char.PLACE_INVENTORY2][id].getInfoSave(), "outtuido");
						if(soluong==player.allItem[Char.PLACE_INVENTORY2][id].getQuantity())
							player.deleteItemTuido1(id);
						else 
							player.allItem[Char.PLACE_INVENTORY2][id].subQuantity(soluong);
						
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2,Text.TUI_DO+" 1", new Vector[]{player.getAllItemTuiDo(0)}, true, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}
				}
			}else if(idActor>=RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3&&idActor<RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3+500){
				int id=idActor+abs(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3);
				if(id<0||id>player.allItem[Char.PLACE_INVENTORY3].length-1||player.allItem[Char.PLACE_INVENTORY3][id]==null){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
					return;
				}
				int soluong=0;
				try {
					soluong=Integer.parseInt(message.dis.readUTF());
				} catch (Exception e) {
				}
				if(soluong<1||soluong>player.allItem[Char.PLACE_INVENTORY3][id].getQuantity()||soluong>32000){
					player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
					return;
				}
				if(!player.allItem[Char.PLACE_INVENTORY3][id].isItemGoup()){
					return;
				}else{
					Actor it=player.allItem[Char.PLACE_INVENTORY3][id].clone();
					it.setQuantity(soluong);
					Actor itt=player.getItemInInventoryByIDTemplate(player.allItem[Char.PLACE_INVENTORY3][id].getItemTemplate().idTemplate,player.allItem[Char.PLACE_INVENTORY3][id].getLock());
					if(itt!=null&&(itt.getQuantity()+soluong>32000)){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_DA_CO_QUA_NHIEU));
						return;
					}
					// kiem tra xem co the add them duoc nua hay khong
					if(!player.addPotionMaterialFromTuido((Item)it/*player.allItem[Char.PLACE_BAG][id]*/)){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					}else{
						Database.instance.saveOrtherLog("", player.charname, "lay "+soluong+" item tui do 2: "+player.allItem[Char.PLACE_INVENTORY3][id].getName()+" > "+player.allItem[Char.PLACE_INVENTORY3][id].getInfoSave(), "outtuido");
						if(soluong==player.allItem[Char.PLACE_INVENTORY3][id].getQuantity())
							player.deleteItemTuido2(id);
						else 
							player.allItem[Char.PLACE_INVENTORY3][id].subQuantity(soluong);
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3,Text.TUI_DO+" 2", new Vector[]{player.getAllItemTuiDo(1)}, true, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}
				}
			}
			else if(idActor>=RequestNPCInfoHandler.TRADE&&idActor<-500){// tu -1000 den -500, tang item cho ban trong party, neu ko co thi ko tang dc
				int id=idActor+abs(RequestNPCInfoHandler.TRADE);
				if(idMenu==0){
					Party pty=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
					if(pty==null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa có nhóm"));
						return;
					}
					if(player.tempTrade!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Thời gian chờ giao dịch "+abs((int)((System.currentTimeMillis()-player.tempTrade.timeConfirm)/1000))+"s"));
						return;
					}
					
					if(player.allItem[Char.PLACE_INVENTORY][id]==null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy vật phẩm", ""));
						return;
					}
					if(!player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
						return;
					}
					if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
						player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm đang chờ tặng giao dịch.", ""));
						return;
					}
					if(player.isSellingItem()){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_THUC_HIEN_KHI_DANG_MO_GIAN_HANG, ""));
						return;
					}
					String timegiaodich=player.checkTimeMuaBanGiaoDich();
					if(timegiaodich!=null){
						player.sendMessage(MessageCreator
								.createServerNotifyWhite(Text.CHI_THUC_HIEN_SAU_THOI_GIAN.replace("@", timegiaodich)));
						return;
					}
					int money=Integer.parseInt(message.dis.readUTF());
					int soluong=1;
					try {
						soluong=Integer.parseInt(message.dis.readUTF());
					} catch (Exception e) {
					}
					if(soluong<1||soluong>player.allItem[Char.PLACE_INVENTORY][id].getQuantity()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
						return;
					}
					if(money<0||money>10000000){
						player.sendMessage(MessageCreator.createServerAlertMessage("Số tiền không hợp lệ", ""));
						return;
					}
					if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()==-1){
						Vector<String>name=new Vector<String>();
						for(int i=0;i<pty.member.size();i++){
							Char pp=(pty.member.get(i));
	//						if(!pty.member.get(i).charname.equals(player.charname)&&pty.member.get(i).lvDetail.lv>=20)
							if(pp!=null&&!pp.charname.equals(player.charname)&&pp.lvDetail.lv>=20)
								name.add(pp.charname);
	//							name.add(pty.member.get(i).charname);
						}
						if(name.size()>0){
							player.tempTrade=new TradeInfo(null);
							player.tempTrade.tempName=name;
							player.tempTrade.money=money;
							player.tempTrade.soluong=soluong;
							player.tempTrade.itemTrade=player.allItem[Char.PLACE_INVENTORY][id];
							player.tempTrade.timeConfirm = System.currentTimeMillis()+60000;
							player.sendMessage(MessageCreator.createMsgMenu(name , idActor, 1, "Xin chọn người nhận", -1, new short[name.size()], 0));
						}else{// party chua co thanh vien nao
						}
					}
				}else if(idMenu==1){// tach vat pham
					if(player.allItem[Char.PLACE_INVENTORY][id]==null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy vật phẩm", ""));
						return;
					}
					if(!player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()){
						return;
					}
					int soluong=0;
					try {
						soluong=Integer.parseInt(message.dis.readUTF());
					} catch (Exception e) {
					}
					if(soluong<1||soluong>=player.allItem[Char.PLACE_INVENTORY][id].getQuantity()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
						return;
					}
					if (player.isFullInventory(-1) || player.getSlotInventory() < 1) {
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					Actor item=player.allItem[Char.PLACE_INVENTORY][id].clone();
					item.setQuantity(soluong);
//					player.allItem[Char.PLACE_INVENTORY][id].setQuantity(player.allItem[Char.PLACE_INVENTORY][id].getQuantity()-soluong);
					player.allItem[Char.PLACE_INVENTORY][id].subQuantity(soluong);
					player.doAddItemToInvenory(item);
					player.sendMessage(MessageCreator.updateInfoItem(player.allItem[Char.PLACE_INVENTORY][id], player));
				}else if(idMenu==2){// lay so luong tu ruong ra
					if(id<0||id>player.allItem[Char.PLACE_BAG].length-1||player.allItem[Char.PLACE_BAG][id]==null){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
						return;
					}
					int soluong=0;
					try {
						soluong=Integer.parseInt(message.dis.readUTF());
					} catch (Exception e) {
					}
					if(soluong<1||soluong>player.allItem[Char.PLACE_BAG][id].getQuantity()||soluong>32000){
						player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
						return;
					}
					if(!player.allItem[Char.PLACE_BAG][id].isItemGoup()){
						return;
					}else{
						Actor it=player.allItem[Char.PLACE_BAG][id].clone();
						it.setQuantity(soluong);
						Actor itt=player.getItemInInventoryByIDTemplate(player.allItem[Char.PLACE_BAG][id].getItemTemplate().idTemplate,player.allItem[Char.PLACE_BAG][id].getLock());
						if(itt!=null&&(itt.getQuantity()+soluong>32000)){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_DA_CO_QUA_NHIEU));
							return;
						}
						// kiem tra xem co the add them duoc nua hay khong
						if(!player.addPotionMaterial((Item)it/*player.allItem[Char.PLACE_BAG][id]*/)){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						}else{
							Database.instance.saveOrtherLog("", player.charname, "lay "+soluong+" item ruong: "+player.allItem[Char.PLACE_BAG][id].getName()+" > "+player.allItem[Char.PLACE_BAG][id].getInfoSave(), "outbag");
							if(soluong==player.allItem[Char.PLACE_BAG][id].getQuantity())
								player.deleteItemBag(id);
							else 
								player.allItem[Char.PLACE_BAG][id].subQuantity(soluong);
							
							player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_THU_KHO,Text.RUONG_DO, new Vector[]{player.getAllItemBag()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
						}
					}
				}

			}else if(idActor>=RequestNPCInfoHandler.NPC_SELL_ITEM&&idActor<=RequestNPCInfoHandler.NPC_SELL_ITEM+100){// dang ban
				if(idMenu==0){
					int id=idActor-RequestNPCInfoHandler.NPC_SELL_ITEM;
					if(player.allItem[Char.PLACE_INVENTORY][id]==null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy vật phẩm", ""));
						return;
					}
					
					if(!player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm không thể đăng bán.", ""));
						return;
					}
					if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
						player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm đang chờ tặng giao dịch.", ""));
						return;
					}
					
					int money=Integer.parseInt(message.dis.readUTF());
					String nameChar=message.dis.readUTF().trim();
					// gia ban min=10 lan gia ban shop, gia ban max =100 giá bán shop va ko dc qua 2ty
					int maxprice=player.allItem[Char.PLACE_INVENTORY][id].getMaxPriceCharSell();//Item.MAX_PRICE_CHAR_SELL[player.allItem[Char.PLACE_INVENTORY][id].getColorItem()];
					if(player.allItem[Char.PLACE_INVENTORY][id].isNglGhepPhiPhong()||player.allItem[Char.PLACE_INVENTORY][id].isNglNangCapPhiPhong()){
						if(money<500000||money>maxprice){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Giá bán phải từ 500.000 xu đến "+Util5L.getDotNumber(maxprice)+"."));
							return;
						}	
					}
					if(money<10000||money>maxprice){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Giá bán phải từ 10.000 xu đến "+Util5L.getDotNumber(maxprice)+"."));
						return;
					}
					
					Actor item=player.allItem[Char.PLACE_INVENTORY][id].clone();
					
					if(player.addItemsell(item)){
						item.setPriceSellChar(money);
						item.setNameChar(nameChar);
						player.deleteItem(player.allItem[Char.PLACE_INVENTORY][id]);
						player.sendAllItemSell2Me();
						Database.instance.saveOrtherLog("", player.charname, "bán "+item.getName()+" > "+item.getInfoSave()+" cho "+nameChar, "dangban");
					}else{
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể bán thêm."));
					}
				}else if(idMenu==1){
					player.noi_dung_ban_hang=message.dis.readUTF();
					
					if(BadWord.checkBadWord(player.noi_dung_ban_hang)){
						player.noi_dung_ban_hang="";
						player.sendMessage(MessageCreator.createMsgChat(player.id,alertBadword1[Text.LANGUAGE], Actor.CAT_PLAYER));
						return;
					}
					if(player.noi_dung_ban_hang.length()>50){
						player.noi_dung_ban_hang="";
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOI_DUNG_QUA_DAI.replace("#", "50"), ""));
					}else{
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						player.sendCharInfo2AllMap();
					}
				}
				
			}
			else if(idActor == RequestNPCInfoHandler.NPC_NGON_HY){
				if(idMenu==0){
					if(player.idClan>-1||player.getLuong()<PRICE_CREATE_CLAN){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ALLOW_CREATE_CLAN, ""));
						return;
					}
					String clan_name=message.dis.readUTF().trim().toLowerCase();
					String init_clan_name =message.dis.readUTF().trim().toUpperCase();
					String error="";
					try {
						if (clan_name.length() < 3 || clan_name.length() > 25 || BadWord.checkBadWord(clan_name)) {
							error = Text.CLAN_NAME_ERROR;
							player.sendMessage(MessageCreator.createServerAlertMessage(error, ""));
							return;
						}
						if (init_clan_name.length() != 3 || !RequestRegisterHandler.checkInfoLogin(init_clan_name)) {
							error = Text.INIT_CLAN_NAME_ERROR;
							player.sendMessage(MessageCreator.createServerAlertMessage(error, ""));
							return;
						}
						player.tempClanname = clan_name;
						player.tempInitClanname = init_clan_name;
						
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.SELECT_ICON_CLAN, Text.NAME_SHOP_NPC, new Vector[]{ItemIconClan.ALL_ITEM_ICON}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					} catch (Exception e) {
					}
				}else if(idMenu==1){// tao manh bi kip 4
					long soluong=Long.parseLong(message.dis.readUTF().trim());
					if(soluong<=0||soluong>=2000000000)
						return;
					if(player.getLuong()<1*soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" lượng", ""));
						return;
					}
					Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_1, 0);
					if(it==null||it.getQuantity()<soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" mảnh 1", ""));
						return;
					}
					it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_2, 0);
					if(it==null||it.getQuantity()<2*soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+2*soluong+" mảnh 2", ""));
						return;
					}
//					player.sendMessage(MessageCreator.createMsgInputText(-32002, 0, RequestNPCInfoHandler.naptext, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, Text.NAP_TIEN,Text.NAP_TIEN,""));
					Vector<Actor>listGift=new Vector<Actor>();
					player.subLuong((int)soluong);
					player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_1, (int)soluong, 0);
					player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_2, (int)(soluong*2), 0);
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_4));
					khoa.quantity=(int)soluong;
					listGift.add(khoa);
					player.addItemInventory(khoa);
					player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
					Database.instance.saveOrtherLog("", player.charname, "nhan "+soluong+" "+khoa.getName(), "taomanh");
				}else if(idMenu==2){// tao manh 5
					long soluong=Long.parseLong(message.dis.readUTF().trim());
					if(soluong<=0||soluong>=2000000000)
						return;
					if(player.getLuong()<soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" lượng", ""));
						return;
					}
					Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_4, 0);
					if(it==null||it.getQuantity()<soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" mảnh 4", ""));
						return;
					}
					
					player.subLuong((int)soluong);
					player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_4, (int)soluong, 0);
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_5));
					khoa.quantity=(int)soluong;
					Vector<Actor>listGift=new Vector<Actor>();
					listGift.add(khoa);
					player.addItemInventory(khoa);
					player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
					Database.instance.saveOrtherLog("", player.charname, "nhan "+soluong+" "+khoa.getName(), "taomanh");
				}else if(idMenu==3){// tao manh 6 4
					long soluong=Long.parseLong(message.dis.readUTF().trim());
					if(soluong<=0||soluong>=2000000000)
						return;
					if(player.getLuong()<soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" lượng", ""));
						return;
					}
					Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_4, 0);
					if(it==null||it.getQuantity()<3*soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+(soluong*3)+" mảnh 4", ""));
						return;
					}
					
					player.subLuong((int)soluong);
					player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_4, (int)(3*soluong), 0);
					Vector<Actor>listGift=new Vector<Actor>();
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_6));
					khoa.quantity=(int)soluong;;
					listGift.add(khoa);
					player.addItemInventory(khoa);
					player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
					Database.instance.saveOrtherLog("", player.charname, "nhan "+soluong+" "+khoa.getName(), "taomanh");
				}else if(idMenu==4){// tao manh 6 34
					long soluong=Long.parseLong(message.dis.readUTF().trim());
					if(soluong<=0||soluong>=2000000000)
						return;
					if(player.getLuong()<soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" lượng", ""));
						return;
					}
					Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_4, 0);
					if(it==null||it.getQuantity()<soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+soluong+" mảnh 4", ""));
						return;
					}
					it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_3, 0);
					if(it==null||it.getQuantity()<2*soluong){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ "+(soluong*2)+" mảnh 3", ""));
						return;
					}
					player.subLuong((int)soluong);
					player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_4, (int)soluong, 0);
					player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_3, (int)soluong*2, 0);
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_6));
					Vector<Actor>listGift=new Vector<Actor>();
					khoa.quantity=(int)soluong;
					listGift.add(khoa);
					player.addItemInventory(khoa);
					player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
					Database.instance.saveOrtherLog("", player.charname, "nhan "+soluong+" "+khoa.getName(), "taomanh");
				}
			}else if(idActor == RequestNPCInfoHandler.DONATE_CLAN_XU){
				String clanxu = message.dis.readUTF();
				long xu = Long.parseLong(clanxu);
				if(player.idClan == -1)
					return;
				if(xu <= 0)
					return;
				Clan myclan = Clan.ALL_CLAN.get(player.idClan);
				myclan.donate_Xu(player,xu);
			}else if(idActor == RequestNPCInfoHandler.DONATE_CLAN_LUONG){
				String clanluong = message.dis.readUTF();
				int luong = Integer.parseInt(clanluong);
				if(player.idClan == -1)
					return;
				if(luong <= 0)
					return;
				Clan myclan = Clan.ALL_CLAN.get(player.idClan);
				myclan.donate_Luong(player,luong);
			}else if(idActor >= RequestNPCInfoHandler.PHAT_LUONG_CA_NHAN && idActor <= RequestNPCInfoHandler.PHAT_LUONG_CA_NHAN+70){
//				return;
				Clan cl = player.getClan();
				if(cl==null || !cl.isBangChu(player.charname)){
					player.sendMessage(MessageCreator.createServerAlertMessage("Lỗi bang hội", ""));
					return;
				}
				long money=Long.parseLong(message.dis.readUTF().trim());
				if(money <= 0 || money >= 2000000000){
					player.sendMessage(MessageCreator.createServerAlertMessage("Số lượng không hợp lệ", ""));
					return;
				}
				if(cl.clan_xu < money){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bang hội không đủ tiền", ""));
					return;
				}
				if(cl.clan_xu - money < Clan.costClan[cl.lvDetail.lv/5]){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bang hội không đủ tiền duy trì bang hội", ""));
					return;
				}
				int indexInlist = idActor - RequestNPCInfoHandler.PHAT_LUONG_CA_NHAN;
				Vector<CharInfo> allmem = cl.getListMember(player);
				CharInfo c = TopInfo.ALL_CHAR.get(allmem.get(indexInlist).charDBid);
				if(c!=null){
					Char pChar = CharManager.instance.getCharByCharDbID(c.charDBid);
					if(pChar!=null && pChar.point_cong_hien >= 360){// player dang online
						String infoLog = "BANG CHU PHAT LUONG CHO "+pChar.getName()+">So tien "+money+". Tien truoc khi phat "+pChar.getxu();
						pChar.addXu(money);
						infoLog += " | tien sau khi phat "+pChar.getxu();
						Database.instance.saveOrtherLog("", player.charname, infoLog, "phatluongcanhan");
						infoLog += " > xu bang: "+cl.clan_xu;
						cl.clan_xu-=money;
						infoLog += " > xu bang sau: "+cl.clan_xu;
						Database.instance.save_Clan(cl);
						pChar.sendMessage(MessageCreator.DeleteItem(null, pChar));
						cl.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Bang chủ phát lương cho "+c.name+" "+money+" xu"));
					}else{
						player.sendMessage(MessageCreator.createServerAlertMessage("Thành viên không online hoặc không đủ điểm cống hiến", ""));
						return;
					}
					/*else{// dang offline
						String infoLog = "BANG CHU PHAT LUONG CHO "+c.name+">So tien "+money+". Tien truoc khi phat "+c.xu;
						c.xu += money;
						infoLog = " | tien sau khi phat "+c.xu;
						Database.instance.saveOrtherLog("", player.charname, infoLog, "phatluong");
						cl.clan_xu-=money;
						Database.instance.updateCharMoney(c);
					}*/
				}
			}
		}catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public static int TOTAL_LAT_HINH=0;
	private void doPopup(Char player, Message message) {
		// TODO Auto-generated method stub
		try {
			//1: dong y,0 : khong dong y
			int idActor = message.dis.readShort();
			int idpopup = message.dis.readByte();
			byte yesno = message.dis.readByte();
			Char ch = null;
			String info = "";
//			System.out.println("NHAN DC IDPOPUP: "+idActor+" >> "+idpopup);
			if(idActor==MessageCreator.OK_THONG_TIN_XO_SO){
				if(yesno==1){
					player.infoXoso(idpopup);
				}
				return;
			}
			if(idActor==MessageCreator.OK_TINH_LUYEN_DO_LUC_BAO){
				if(yesno==1){
					player.doTinhLuyenItemLucBao(player.msgTinhLuyenItemLucBao);
					player.msgTinhLuyenItemLucBao.cleanALlData();
					player.msgTinhLuyenItemLucBao=null;
				}else{
					player.msgTinhLuyenItemLucBao.cleanALlData();
					player.msgTinhLuyenItemLucBao=null;
				}
				return;
			}
			if(idActor==MessageCreator.OK_NANG_CAP_THU){
				if(yesno==1){
					Actor a=player.allItem[Char.PLACE_INVENTORY][idpopup];
					if(a==null){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
						return;
					}
					if(a!=null&&a.getIdTrade()>-1){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
						return;
					}
					if(!a.isItemThuCuoi()){
						return;
					}
					int levelthu=a.getMysteryNumber();
//					info="nangcap "+a.getNameSend2Client()+" "+a.getInfoSave();
					info=a.doUpgradeThu(player, false, levelthu+1);
					if(info!=null){
						player.sendMessage(MessageCreator.createServerAlertMessage(info, ""));
					}
					
				}
				return;
			}
			if(idActor==MessageCreator.OK_CHO_THU_AN){
				if(yesno==1){
//					System.out.println("vao day ne+ "+idpopup);
					Actor a=player.allItem[Char.PLACE_INVENTORY][idpopup];
					if(a==null){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
						return;
					}
					if(a!=null&&a.getIdTrade()>-1){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
						return;
					}
					if(player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI]!=null&&player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].isItemThuCuoi()&&a.isItemFeedAnimal((Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])){
						if(!player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].doAnimalEat(a)){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_CHO_AN_VAT_PHAM_NAY, ""));
							return;
						}else{
							Database.instance.saveOrtherLog("", player.charname, "cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" an "+a.getName()+"_"+a.getInfoSave(), "choan");
							player.allItem[Char.PLACE_INVENTORY][idpopup] = null;
							Char.updateInventory(player);
							player.sendMessage(MessageCreator.createCharWearingMessage(player));
						}
					}
				}
				return;
			}
			if(idActor==MessageCreator.OK_TAO_THU_CUOI){
				if(yesno==1){
					Actor a=player.allItem[Char.PLACE_INVENTORY][idpopup];
					if(a.isTrungThuCuoi()){
						player.doCreateThuCuoi(a);
					}
				}
				return;
			}
			if(idActor==MessageCreator.OK_NANG_CAP_HUYEN_TINH){
				if(yesno==1)
					player.doTinhLuyenHuyenTinh(idpopup,0);
				return;
			}
			if(idActor==MessageCreator.OK_NANG_CAP_HUYEN_TINH_LOCK){
				if(yesno==1)
				player.doTinhLuyenHuyenTinh(idpopup,1);
				return;
			}
			if(idActor==MessageCreator.OK_USE_UY_THAC_LENH){
				if(yesno==1){
					Actor a=player.allItem[Char.PLACE_INVENTORY][idpopup];
					if(a.isUyThacLenh()){
						player.timeUyThac=60;
						player.typeUyThac=0;
						Database.instance.saveOrtherLog("", player.charname, "su dung "+a.getName(), "useutl");
						player.deleteItem(a);
						player.sendInfoUyThac();
					}else
					if(a.isUyThacLenhCaocap()){
						player.timeUyThac=60;
						player.typeUyThac=1;
						Database.instance.saveOrtherLog("", player.charname, "su dung "+a.getName(), "useutl");
						player.deleteItem(a);
						player.sendInfoUyThac();
						return;
					}
				}
				return;
			}
			if(idActor>=MessageCreator.OK_CONFIRM_CREATE_MANH_LUC_BAO&&idActor<=MessageCreator.OK_CONFIRM_CREATE_MANH_LUC_BAO+200){
				if(yesno==1){
					player.doCraft_ManhLB(idActor-MessageCreator.OK_CONFIRM_CREATE_MANH_LUC_BAO);
				}
				return;
			}
			if(idActor==MessageCreator.OK_JOIN_VAN_TIEU_BANG){
				Clan cl=player.getClan();
				if(cl!=null){
					if(player.isCuop()||player.monsterVanTieu!=null||player.hEffectServer.get(EffectManager.EFF_CO_VAN_TIEU_CA_NHAN)!=null){
						return;
					}
					MonsterVantieu mons=(MonsterVantieu)Char.H_MONSTER_VAN_TIEU.get(cl.idMonsTerVanTieu);
					if(mons!=null&&!mons.isFinish()){
						if(!mons.canJoinVanTieuClan(player)){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_THAM_GIA_VAN_TIEU, ""));
							return;
						}
						/*player.point_cong_hien-=120;
						CharInfo cc=TopInfo.ALL_CHAR.get(player.charDBID);
						cc.cong_hien_clan-=120;
						*/
						CharVanTieu c=new CharVanTieu();
						c.chardbid=player.charDBID;
						c.charname=player.charname;
						mons.charvantieu.add(c);
						c.loaitieu=(byte)mons.getLoaiTieu();
						mons.listvanTieu+=","+player.charDBID;
						long time=(mons.timeVanTieu-System.currentTimeMillis())/1000;
						player.sendInfoTimeCountDown(Text.VAN_TIEU,Char.ID_TIME_VAN_TIEU,(int)time, 1, -1);
						player.doSetCoVanTieu(EffectManager.EFF_CO_VAN_TIEU_BANG_HOI);
						player.sendMessage(MessageCreator.createServerNotifyWhite("Ngựa vận tiêu đang ở tại "+mons.map.nameMap+" vị trí "+mons.x/Map.size+" , "+mons.y/Map.size));
						Database.instance.saveOrtherLog("", player.charname, "bang "+cl.clan_name+" tham gia van tieu "+player.point_cong_hien, "joinVTB");
					}
				}
				return;
			}
			if(idActor == MessageCreator.OK_CONFIRM_TRIEU_TAP_LENH){
				if(yesno==1){
					Clan cl = player.getClan();
					if(cl==null){
						return;
					}
					Char bangchu = CharManager.instance.getCharByCharName(cl.clan_master);
					if(bangchu == null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Bang chủ đã offline"));
						return;
					}
					player.map.move2Map(player, bangchu.x/Map.size, bangchu.y/Map.size, bangchu.mapID, bangchu.region);
					return;
				}
				return;
			}
			if(idActor==MessageCreator.OK_MUA_LUOT_PK){
				if(yesno==1){
					CharInfo cinfo=TopInfo.ALL_CHAR.get(player.charDBID);
					int price[]=cinfo.getPriceMuaLuot();
					String infolog=player.charname+" mua them luot pk voi gia ";
					if(price[1]==0&&player.getxu()<price[0]||price[1]==1&&player.getLuong()<price[0]&&player.getLuongLock()<price[0]){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
					}else{
						if(price[1]==0){
							player.subXu(price[0]);
							infolog+=price[0]+" xu";
						}else if(price[1]==1){
							if(player.getLuongLock()>=price[0]){
								player.subLuongLock(price[0]);
								infolog+=price[0]+" luong khoa";
							}else{
								player.subLuong(price[0]);
								infolog+=price[0]+" luong";
							}
						}
						player.luot_pk=1;
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						Database.instance.saveOrtherLog("", player.charname, infolog, "mualuotpk");
					}
				}
				return;
			}
			if(idActor==MessageCreator.OK_MO_RONG_TUI1){
				if(yesno==1){
					Item ac=(Item)player.getItemInInventoryByIDTemplate(ItemTemplate.TUI_HANH_TRANG, 0);
					if(ac!=null){
						if(player.total_invent2==0||player.total_invent2==80){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_OPEN_MORE_SLOT, ""));
							return;
						}
						if(player.getxu()<XU_OPEN_TUI[player.total_invent2/5]){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
							return;
						}
						player.subXu(XU_OPEN_TUI[player.total_invent2/5]);
						String infolog="mo rong tui tu "+player.total_invent2+" len "+(player.total_invent2+5)+" voi gia "+(XU_OPEN_TUI[player.total_invent2/5])+" xu";
						player.total_invent2+=5;
						if(player.total_invent2>80)
							player.total_invent2=80;
						player.doUpgradeTuiDo(Char.PLACE_INVENTORY2);
						
						ItemOption op=ac.getOption(NameOptionItem.O_HANH_TRANG);
						if(op==null){
							op=new ItemOption(NameOptionItem.O_HANH_TRANG, player.total_invent2, 0);
							ac.allOptionItem.put(NameOptionItem.O_HANH_TRANG, op);
						}
						op.setValue(player.total_invent2);
						op=ac.getOption(NameOptionItem.GIA_MO_5_O);
						if(op==null){
							op=new ItemOption(NameOptionItem.GIA_MO_5_O, XU_OPEN_TUI[player.total_invent2/5], 0);
							ac.allOptionItem.put(NameOptionItem.GIA_MO_5_O, op);
						}
						op.setValue(XU_OPEN_TUI[player.total_invent2/5]);
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MO_RONG_TUI_OK, ""));
						player.sendMessage(MessageCreator.updateInfoItem(ac, player));
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						Database.instance.saveOrtherLog("", player.charname, infolog, "morongtui");
					}
				}
				return;
			}else
			if(idActor >= MessageCreator.OK_BUY_ITEM_MODEL && idActor <= MessageCreator.OK_BUY_ITEM_MODEL+41){
				if(yesno==1)
					doBuyItemModel(player, idActor-MessageCreator.OK_BUY_ITEM_MODEL);
				return;
			}
			if(idActor >= MessageCreator.OK_CONFIRM_CHUYEN_MAP_NGAY && idActor <= MessageCreator.OK_CONFIRM_CHUYEN_MAP_NGAY+200){
				if(player.monsterQuest!=null)
					return;
				if(player.monsterVanTieu!=null){
					return;
				}
				if(!player.canTeleport()){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển khu khi đang hộ tống"));
					return;
				}
				if(player.getxu() < 200000){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
					return;
				}
				if(player.monsterQuest!=null){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển map khi dẫn người yêu theo"));
					return;
				}
				if(yesno == 1){
					int indexLv = idActor-MessageCreator.OK_CONFIRM_CHUYEN_MAP_NGAY;
					int indexInList = idpopup - MessageCreator.OK_CONFIRM_CHUYEN_MAP_NGAY;
					int idMap = Data_Map_Luyen_Cong.id_map[indexLv][indexInList][0];
					int x = Data_Map_Luyen_Cong.id_map[indexLv][indexInList][1];
					int y =  Data_Map_Luyen_Cong.id_map[indexLv][indexInList][2];
					move2Map(player, x,y, idMap, -1);
					String logInfo = "tien truoc khi chuyen map "+player.getxu();
					player.subXu(200000);
					logInfo += "; tien sau khi chuyen map "+player.getxu()+" den map "+idMap;
					player.sendMessage(MessageCreator.DeleteItem(null, player));
					Database.instance.saveOrtherLog("", player.charname, "Chuyen map tuc thoi "+logInfo, "chuyenmapngay");
				}
				return;
			}else if(idActor >= RequestNPCInfoHandler.ID_ITEM_SET && idActor <= RequestNPCInfoHandler.ID_ITEM_SET + 5){
				if(yesno==1){
					int idSet = idActor - RequestNPCInfoHandler.ID_ITEM_SET;
					int idItem = idpopup - MessageCreator.OK_CONFIRM_CRAFT_MANH_LUC_BAO;
					Actor dopho = player.getItemInInventoryByIDTemplate(ItemSet.ID_DO_PHO_CRAFT[idSet][idItem],-1);
					if(dopho==null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không có đồ phổ "+ItemSet.NAME_ITEM_SET_BY_MENU_CRAFT[idSet][idItem], ""));
						return;
					}
					if(player.getSlotInventory()<1){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					if(player.getxu()<Char.MONEY_GHEP_MANH_LUC_BAO){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
						return;
					}
					if(player.getItemInInventoryByIDTemplate(ItemTemplate.HUYEN_TINH_CAP1,-1)==null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không có đá huyền tinh"));
						return;
					}
					player.doGhepManhLucBao(dopho);
				}
				return;
			}
			if(idActor==MessageCreator.OK_CONFIRM_VIEW_INFO_GAME){
				if(yesno==1){
					String menu[]={Text.HD_TAN_THU,Text.TRANG_BI,Text.HD_BANG_HOI,Text.HD_LOI_DAI,Text.HD_KHU_MUA_BAN,Text.HOAT_DONG,Text.HD_MAP};
					player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_TOP, 2, "Bia đá ghi nhớ. Ghi lại công trạng của chư vị anh hùng trong thiên hạ. Các hướng dẫn cần biết khi hành tẩu giang hồ.", -1, new short[menu.length], 0));
				}
				return;
			}
			if(idActor==MessageCreator.OK_CONFIRM_CHUYEN_KIM_CUONG){
				CharChuyenPhieuQua cReceive=ALL_CHAR_RECEIVE_KIM_CUONG.remove(player.charname);
				if(cReceive!=null)
					ALL_CHAR_CHUYEN_KIM_CUONG.remove(cReceive.nameChuyen);
				if(cReceive!=null&&cReceive.isTimeOver()||cReceive==null){
					player.sendMessage(MessageCreator.createServerAlertMessage("Hết thời gian giao dịch.", ""));
					return;
				}
				ch=CharManager.instance.getCharByCharName(cReceive.nameChuyen);
				if(ch==null){
					player.sendMessage(MessageCreator.createServerAlertMessage(cReceive.nameChuyen+" chưa đăng nhập vào trò chơi.", ""));
					return;
				}
				if(yesno==1){
					String url="http://27.0.14.41/PQ/transferPQ.php?gameid="+TeamServer.getGameIDNapTien()+"&fromuserid="+ch.getSession().userID+"&touserid="+player.getSession().userID+"&amount="+cReceive.soluong+"&fromaccountname="+ch.getSession().username+"&toaccountname="+player.getSession().username;
					info=Net.getHttp(url);
					info=info.substring(info.indexOf(">")+1, info.length());
					String info1[]=Char.split(info,"|");
					player.sendMessage(MessageCreator.createServerAlertMessage(info1[1],""));
					ch.sendMessage(MessageCreator.createServerAlertMessage(info1[0], ""));
					Database.instance.saveOrtherLog("", player.charname, "nhan "+info1[1]+" từ "+ch.charname, "nhankc");
					Database.instance.saveOrtherLog("", ch.charname, "tang "+info1[0]+" cho "+player.charname, "tangkc");
				}else{
					ch.sendMessage(MessageCreator.createServerAlertMessage(player.charname+" không đồng ý nhận "+cReceive.soluong+" kim cương của bạn.", ""));
				}
				return;
			}
			if(idActor==MessageCreator.OK_CONFIRM_OPEN_HANG_DONG){
				if(!onoffbanghoi){
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.BAO_TRI,""));
					return;
				}
				/*if(!player.map.isMapLanhDiaBang()){
					player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể thực hiện tại lãnh địa bang",""));
					return;
				}*/
				if(yesno==1){
					
					Clan cl=player.getClan();
					if(!cl.isBangChu(player.charname))
						return;
					if(!cl.isOpenLanhDiaBang){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_OPEN_LANH_DIA_BANG, ""));
						return;
					}
					if(!Clan.isTimeOpenHangDong()){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_OPEN_HANG_DONG_AT_TIME, ""));
						return;
					}
					if(!cl.checkManhBanDo(1)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_PIECE_MAP, ""));
					}else{
						if(cl.levelHangDong>-1){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_OPEN_HANG_DONG, ""));
							return;
						}
					}
					
					cl.delQuantityIem(1, new int[]{ItemTemplate.MANH_BAN_DO_1,ItemTemplate.MANH_BAN_DO_2,ItemTemplate.MANH_BAN_DO_3,ItemTemplate.MANH_BAN_DO_4});
					Database.instance.saveOrtherLog("", player.charname, "Mo hang dong", "mohangdong");
					cl.levelHangDong=0;// hang dong da mo
					cl.openHangDong(player);
					MapHangDong m=(MapHangDong)RealController.mapList.get(ID_MAP_HANG_DONG_TANG_1);
					((RegionHangDongBang)m.getRegion(cl.clan_id)).startHangDong();
//					cl.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Hang động Bang hội đã được mở."));
					sendMsgAllCharServer(MessageCreator.createServerNotifyWhite(Text.ALERT_OPEN_HANG_DONG_BANG.replace("#", player.charname).replace("@", cl.clan_name)));
				}
				return;
			}
			if(idActor==MessageCreator.OK_CONFIRM_UP_LEVEL_CLAN){
				if(!onoffbanghoi){
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.BAO_TRI,""));
					return;
				}
				if(yesno==1){
					Clan cl=player.getClan();
					if(!cl.isBangChu(player.charname))
						return;
					if(cl!=null&&cl.lvDetail.canUplevel()&&cl.canUpgrade()){
						cl.uplevel(player, false);
					}
				}
				return;
			}
			if(idActor==MessageCreator.OK_CONFIRM_JOIN_DAU_TRUONG_TU_DO){
				if(yesno==1){
					CharDauTruongTuDo c=CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.get(player.charDBID);
					if(player.map.isMapLang()){
						int moneyReg = 100000;
						if(Char.getDayOpen(0).compareTo("2018-07-01")<0)
							moneyReg = 0;
						if(player.getxu()<moneyReg){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
						}
						if(c==null){
							c=new CharDauTruongTuDo();
							c.charDbid=player.charDBID;
							CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.put(player.charDBID, c);
							Database.instance.saveOrtherLog("", player.charname, "tham gia dau truong tu do oi phi 100k", "thamgiadt");
							player.subXu(100000);
							player.sendMessage(MessageCreator.DeleteItem(null, player));
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.REG_JOIN_DAU_TRUONG_TU_DO_OK, ""));
						}
					}
				}
				return;
			}
			if(idActor>=MessageCreator.OK_CONFIRM_NHUONG_QUYEN&&idActor<=MessageCreator.OK_CONFIRM_NHUONG_QUYEN+100){
				if(yesno==1){
					Clan cl=player.getClan();
					if(cl==null)
						return;
					if(cl.timeNhuongQuyen>0){
						player.sendMessage(MessageCreator.createServerAlertMessage(cl.getInfoNhuongQuyen(), ""));
					}else{
						int indexInList=idActor-MessageCreator.OK_CONFIRM_NHUONG_QUYEN;
						if(!cl.isBangChu(player.charname)){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.KO_THE_NHUONG_QUYEN, ""));
							return;
						}
						Vector<CharInfo> allmem = cl.getListMember(player);
						CharInfo c = TopInfo.ALL_CHAR.get(allmem.get(indexInList).charDBid);
						if(c.chucvu_clan!=Clan.PHO_BANG_CHU){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NHUONG_QUYEN_PHO_BANG_CHU, ""));
							return;
						}
						if(!c.canNhuongQuyen()){
							player.sendMessage(MessageCreator.createServerAlertMessage(c.name+Text.CHUA_DU_DIEU_KIEN_NHUONG_QUYEN, ""));
							return;
						}
						Char pchat = CharManager.instance
								.getCharByCharName(c.name);
						if(pchat==null){
							player.sendMessage(MessageCreator.createServerAlertMessage(c.name+" chưa đăng nhập vào game.", ""));
							return;
						}
						cl.charNhuongQuyen=c.name;
						cl.timeNhuongQuyen=System.currentTimeMillis()+3*24*60*60*1000;
						Database.instance.save_Clan(cl);
						cl.sendInfoCapQuyenAllClan(player.charname+" đã tiến hành nhường quyền Bang chủ cho "+c.name);
						Database.instance.saveOrtherLog("", player.charname, "nhuong quyen bang chu cho "+c.name, "nhuongquyen");
					}
				}
				return;
			}
			if(idActor>=MessageCreator.OK_CONFIRM_BAO_THU&&idActor<=MessageCreator.OK_CONFIRM_BAO_THU+50){
				if(yesno==1){
					int indexInList=idActor-MessageCreator.OK_CONFIRM_BAO_THU;
					Char p=CharManager.instance.getCharByCharName(player.listCuuSat.get(indexInList));
					if(p==null){
						p=CharManager.instance.getCharByCharNameOut(player.listCuuSat.get(indexInList));
					}
					if(p!=null){
						if(p.map.isMapHangDong()||p.map.isMapHaiQua()||p.map.ismapThachDau()||p.map.ismapPk()||p.map.isMapLoiDai()||p.map.isMapMineral()||p.map.isMapPhoBan()||p.map.isMapChoLoiDai()||p.map.isMapTu()||p.map.mapId == 44||p.map.isMapDauTruongTuDo()){
							player.sendMessage(MessageCreator.createMsgChat(player.id, "Không thể báo thù khi người chơi đang ở trong các khu vực đặc biệt", Actor.CAT_PLAYER));
						}else{
							Region rg=p.map.getRegion(p.region);
							if(rg!=null&&!rg.isNotFull()){
								player.sendMessage(MessageCreator.createMsgChat(player.id, "Khu "+p.charname+"  đang đứng đã đầy.", Actor.CAT_PLAYER));
								return;
							}
							if(player.getLuong()<2){
								player.sendMessage(MessageCreator.createMsgChat(player.id, Text.NO_MONEY, Actor.CAT_PLAYER));
								return;
							}
							player.subLuong(2);
							player.map.move2Map(player, p.x/Map.size, p.y/Map.size, p.mapID, p.region);
							Database.instance.saveOrtherLog("", player.charname, "bao thu "+p.charname+" voi fi 2 luong", "baothu");
							player.sendMessage(MessageCreator.DeleteItem(null, player));
						}
					}else {
						player.sendMessage(MessageCreator.createServerNotifyWhite(player.listCuuSat.get(indexInList)+" hiện tại không có trong game"));
					}
				}
				return;
			}
			if(idActor>=MessageCreator.OK_CONFIRM_VUT_ITEM&&idActor<MessageCreator.OK_CONFIRM_VUT_ITEM+1000&&idpopup==-1){
				if(yesno==1){
					int id=idActor-MessageCreator.OK_CONFIRM_VUT_ITEM;
					if((player.allItem[Char.PLACE_INVENTORY][id]!=null&&!player.allItem[Char.PLACE_INVENTORY][id].canSellShop())&&!player.allItem[Char.PLACE_INVENTORY][id].isItemQuest()){
						if(!player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()||player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()&&player.skill[player.allItem[Char.PLACE_INVENTORY][id].getItemTemplate().idPart]<0||player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
							if(player.itemDell==null||player.itemDell!=null&&player.itemDell.id!=player.allItem[Char.PLACE_INVENTORY][id].id){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT));
								player.itemDell=player.allItem[Char.PLACE_INVENTORY][id];
								
							}
							return;
						}
					}
					player.sendMessage(MessageCreator.DeleteItem(player.allItem[Char.PLACE_INVENTORY][id], player));
					Database.instance.saveAllLog("", player.getName(), " Đã vut ra dat "+ player.allItem[Char.PLACE_INVENTORY][id].getName()+"_"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave() + " so luong "+  player.allItem[Char.PLACE_INVENTORY][id].getQuantity(), "vutitemradat");
					player.doAddItemGetBack(player.allItem[Char.PLACE_INVENTORY][id].clone());
					player.allItem[Char.PLACE_INVENTORY][id]=null;
				}
				return;
			}
			if(idActor>=MessageCreator.OK_CONFIRM_USE_ITEM_WEARING&&idActor<MessageCreator.OK_CONFIRM_USE_ITEM_WEARING+1000){
				if(yesno==1){
					int id=idActor-MessageCreator.OK_CONFIRM_USE_ITEM_WEARING;
					player.doUseItemFromClient((short)id, false);
					/*if((player.allItem[Char.PLACE_INVENTORY][id]!=null&&!player.allItem[Char.PLACE_INVENTORY][id].canSellShop())&&!player.allItem[Char.PLACE_INVENTORY][id].isItemQuest()){
						if(!player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()||player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()&&player.skill[player.allItem[Char.PLACE_INVENTORY][id].getItemTemplate().idPart]<0||player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
							if(player.itemDell==null||player.itemDell!=null&&player.itemDell.id!=player.allItem[Char.PLACE_INVENTORY][id].id){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT));
								player.itemDell=player.allItem[Char.PLACE_INVENTORY][id];
								
							}
							return;
						}
					}
					player.sendMessage(MessageCreator.DeleteItem(player.allItem[Char.PLACE_INVENTORY][id], player));
					Database.instance.saveAllLog("", player.getName(), " Đã vut ra dat "+ player.allItem[Char.PLACE_INVENTORY][id].getName()+"_"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave() + " so luong "+  player.allItem[Char.PLACE_INVENTORY][id].getQuantity(), "vutitemradat");
					player.allItem[Char.PLACE_INVENTORY][id]=null;*/
				}
				return;
			}
			if(idActor >= MessageCreator.OK_CONFIRM_HOC_SKILL_PET && idActor < MessageCreator.OK_CONFIRM_HOC_SKILL_PET+100){
				if(yesno==1){
					int idItem = idActor - MessageCreator.OK_CONFIRM_HOC_SKILL_PET;
					Actor bk = player.allItem[Char.PLACE_INVENTORY][idItem];
					if(player.AddSkillPet(bk)){
						player.doUseItemById(bk.id, 1);
						Char.updateInventory(player);
					}
				}
			}
			switch (idpopup) {
			case MessageCreator.OK_CONFIRM_CAI_TAO_PET:
				if(yesno==1){
					player.doCaiTaoPet();
				}
				break;
			case MessageCreator.OK_CONFIRM_MO_RONG_KHO:
				if(yesno==1)
					player.doMoRongRuong();
				break;
			case MessageCreator.OK_CONFIRM_UNLOCK_ITEM:
				if(yesno==1){
					int idItem = idActor - RequestNPCInfoHandler.NPC_UNLOCK_ITEM;
					if(idItem > player.allItem[Char.PLACE_INVENTORY].length-1){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
						return;
					}
					Actor it = player.allItem[Char.PLACE_INVENTORY][idItem];
					if(it==null){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
						return;
					}
					if(!it.isItemTrangBi())
						return;
					ItemOption op = it.getOption(NameOptionItem.SO_LAN_MO_KHOA);
					if(it.getLock()!=1 || op==null)
						return;
					if(player.getItemInInventoryByIDTemplate(ItemTemplate.KHOA_VAN_NANG,-1)==null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Cần chìa khóa vạn năng để mở khóa"));
						return;
					}
					it.unlockItem();
					player.doUseItem(ItemTemplate.KHOA_VAN_NANG, 1, -1);
					Char.updateInventory(player);
					Database.instance.saveOrtherLog("", player.charname, "mo khoa trang bi "+ it.getInfoSave(),"unlockitem");
				}
				break;
			case MessageCreator.OK_CONFIRM_MO_RUONG_NGAY:
				if(yesno == 1){
					Actor it = player.allItem[Char.PLACE_CHEST_PK][idActor - RequestNPCInfoHandler.ID_ITEM_CHEST_PK];
					if(it!=null){
						int money = 0;
						ItemOption op = it.getOption(NameOptionItem.TIME_MO_RUONG);
						if(op!=null)
							money = op.getValue() / 60;
						else money = Item.timeChestPK[it.getColorItem()]/60;
						if(money == 0)
							money = 1;
						money*=2;
						if(player.getLuong() < money){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						if(player.openRuongThachDau(it)){
							String infoLog = "Luong trc khi mo "+player.getLuong();
							player.subLuong(money);
							infoLog +=">Luong sau khi mo "+player.getLuong();
							player.allItem[Char.PLACE_CHEST_PK][idActor - RequestNPCInfoHandler.ID_ITEM_CHEST_PK]=null;
							player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TOP, Text.CHEST, new Vector[]{player.getAllChestPk()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
							Database.instance.saveOrtherLog("", player.charname, infoLog,"mongayruongpks");
						}
					}
				}
				break;
			case MessageCreator.OK_CONFIRM_HS_BY_LUONG:
				if(yesno == 1){
					if(isMapDauTruongTuDo()&&isStartDauTruongTuDo()){
						
					}else{
						if(player.getLuong()<2){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
//						player.luong-=2;
						player.subLuong(2);
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						Database.instance.saveOrtherLog("", player.charname, "hoi sinh bang 2 luong: "+player.getLuong(), "hoisinh");
						player.doComeHomeOrHs(false);
						player.setTimeHs();
					}
				}
				break;
			case MessageCreator.OK_CONFIRM_DK_SINH_TU_BY_KIM_BAI:
				if(yesno==1){
					Calendar cl = Calendar.getInstance();
					int iHour = cl.get(Calendar.HOUR_OF_DAY);
					if(/*iHour == 11 ||*/ iHour == 19 /*|| iHour == 16*/){
						if(MapSinhTu.dangdienra){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đã bắt đầu hãy tham gia lần sau"));
							return;
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đã kết thúc hãy tham gia lần sau"));
							return;
						}
					}
					if(!MapSinhTu.timeReg()){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đài chưa diễn ra.Chưa thể đăng ký"));
						return;
					}
//					if(iHour == 11)
//						if(player.lvDetail.lv < 50 || player.lvDetail.lv > 69){
//							player.sendMessage(MessageCreator.createServerAlertMessage("Sinh tử cốc hiện tại dành cho cấp độ 50 - 69", ""));
//							return;
//						}
//					if(iHour al== 16)
//						if(player.lvDetail.lv < 70){
//							player.sendMessage(MessageCreator.createServerAlertMessage("Sinh tử cốc hiện tại dành cho cấp độ trên 70", ""));
//							return;
//						}
					if(iHour == 20)
						if(player.lvDetail.lv < 50){
							player.sendMessage(MessageCreator.createServerAlertMessage("Đạt cấp độ 50 mới có thể tham gia", ""));
							return;
						}
					if(MapSinhTu.playerReg.get(player.charDBID) != null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã đăng ký. Hãy nhanh chóng vào đấu trường", ""));
						return;
					}
					if(MapSinhTu.playerReg.size() >= 100){
						player.sendMessage(MessageCreator.createServerAlertMessage("Đấu trường đã đầy. Hãy tham gia lần tới", ""));
						return;
					}
					player.doUseItem(ItemTemplate.KIM_BAI_STLD, 1, -1);
					CharSinhTu cst = ALL_CHAR_SINH_TU.get(player.charDBID);
					if(cst == null){
						cst = new CharSinhTu(player.charDBID,player.charname,MapSinhTu.nameInMap[player.classID][r.nextInt(MapSinhTu.nameInMap.length)],player.lvDetail.lv);
						ALL_CHAR_SINH_TU.put(cst.charDbid,cst);
						Database.instance.doAddCharSinhTu(cst);
					}else{
						cst.setTempName(MapSinhTu.nameInMap[player.classID][r.nextInt(MapSinhTu.nameInMap.length)]);
						cst.setLienTram(0);
						cst.setPoint(0);
						Database.instance.updateCharSinhTu(cst);
					}
					MapSinhTu.playerReg.put(player.charDBID,cst);
					player.sendMessage(MessageCreator.createServerAlertMessage("Đăng ký thành công.Nhanh chóng vào khu vực chờ", ""));
					Database.instance.saveOrtherLog("", player.charname, "Dang ky sinh tu loi dai bang kim bai sinh tu","regsinhtu");
					player.joinedLD = true;
				}
				break;
			case MessageCreator.OK_CONFIRM_CAI_TAO_PP:
				if(yesno == 1){
					if(player.getLuong() < Item.MONEY_ROLLING_OPTION_PP){
						player.sendMessage(MessageCreator.createMsgChat(idActor,Text.NOT_ENOUGH_MONEY+".Chi phí là 100 lượng", Char.CAT_NPC));
						return;
					}
					Actor pp = player.allItem[Char.PLACE_WEARING][Char.POS_PHI_PHONG];
					if(pp == null){
						player.sendMessage(MessageCreator.createMsgChat(idActor,Text.WEAR_ON_PP, Char.CAT_NPC));
						return;
					}
					if(pp.isPhiPhongWC())
						return;
					if(pp.SoLanCoTheRandom() <= 0){
						player.sendMessage(MessageCreator.createMsgChat(idActor, Text.PP_CANT_CAI_TAO, Char.CAT_NPC));
						return;
					}
					
					if(pp.Rolling_PhiPhong_Option(player,(byte)-1)){
						player.sendMessage(MessageCreator.createCharWearingMessage(player));
						player.sendMessage(MessageCreator.createMsgChat(idActor, Text.PP_CAI_TAO_THANH_CONG, Char.CAT_NPC));
					}else{
						player.sendMessage(MessageCreator.createMsgChat(idActor, Text.PP_CANT_CAI_TAO, Char.CAT_NPC));
						return;
					}
				}
				break;
			case MessageCreator.OK_CONFIRM_GIAM_DINH_PP:
				if(yesno == 0)
					player.phiphong = null;
				else
					player.doGiamDinhPhiPhong();
				break;
			case MessageCreator.OK_CONFIRM_MO_RONG_HANH_TRANG:
				if(yesno==0)
					return;
				player.doMoRongHanhTrang();
				break;
			case MessageCreator.OK_CONFIRM_COMPLETE_UPGRADE:
				if(yesno == 0){
					player.phiphong = null;
				}else{
					if(player.phiphong == null)
						return;
					int money = Char.MONEY_UPGRADE_NOW[player.phiphong.getPlus()];
					int needTime = Char.TIME_UPGRADE_PP[player.phiphong.getPlus()]*60;
					int timeNow = player.phiphong.getOption(NameOptionItem.TIME_TO_UPGRADE).getValue();
					int moneyNeed = timeNow*money/needTime;
					if(player.getLuong() < /*Char.MONEY_UPGRADE_NOW[player.phiphong.getPlus()]*/moneyNeed){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
						return;
					}
					String infoLog = "luong truoc nang cap "+player.getLuong();
//					player.luong -= /*Char.MONEY_UPGRADE_NOW[player.phiphong.getPlus()]*/moneyNeed;
					player.subLuong(moneyNeed);
					infoLog += ";luong sau nang cap "+player.getLuong();
					player.phiphong.upgradePhiPhong(player);
					Char.updateInventory(player);
					Database.instance.saveOrtherLog("", player.charname, infoLog+";info PP "+player.getInfoSave(), "ncpplaptuc");
					player.phiphong = null;
				}
				break;
			case MessageCreator.OK_CONFIRM_CHUYEN_HOA_ITEM:
				if(yesno == 1){
					if(player.itemChuyenHoa == null || player.itemNguyenLieu == null)
						return;
					if(player.getLuong() < player.itemNguyenLieu.getPlus()){
						player.sendMessage(MessageCreator
								.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
						return;
					}
					String infoLog = "luong truoc chuyen hoa "+player.getLuong();
//					player.luong-= player.itemNguyenLieu.getPlus();
					player.subLuong(player.itemNguyenLieu.getPlus());
					infoLog+=";luong sau chuyen hoa "+player.getLuong();
					byte tutcap = 0;
					if(player.ItemDaChuyenHoa != null){
						int gioihan = player.ItemDaChuyenHoa.getLevelDaChuyenHoa();
						int isTut = Map.r.nextInt(100);
						if(gioihan == 2){
							if(isTut < 70){
								if(Map.r.nextInt(100) < 80)
									tutcap = 2;
								else tutcap = 1;
							}
						}else if(gioihan == 1){
							if(isTut < 60)
								tutcap = 1;
							else tutcap = 0;
						}else tutcap = 0;
					}else{
						if(Map.r.nextInt(10000)< 8500){
							if(Map.r.nextInt(100) < 80)
								tutcap = 2;
							else tutcap = 1;
						}
					}
					infoLog+=";"+player.itemNguyenLieu.getName()+"_"+player.itemNguyenLieu.getInfoSave()+" chuyen hoa sang "+player.itemChuyenHoa.getName()+"_"+player.itemChuyenHoa.getInfoSave();
					int capchuyenhoa = player.itemNguyenLieu.getPlus()-tutcap;
					if(capchuyenhoa < player.itemChuyenHoa.getPlus())
						capchuyenhoa = player.itemChuyenHoa.getPlus();
					player.itemChuyenHoa.setPlus(capchuyenhoa);
					player.itemNguyenLieu.setPlus(0);
					String infoDa ="";
					if(player.ItemDaChuyenHoa == null)
						infoDa ="Khong dung da chuyen hoa";
					else{
						player.doUseItem((short)player.ItemDaChuyenHoa.getIdTemplate(), 1,-1);
						infoDa =player.ItemDaChuyenHoa.getName()+" so luong con lai "+player.itemChuyenHoa.getQuantity();
					}
					infoLog+="chuyen "+capchuyenhoa+" sao tu "+player.itemNguyenLieu.getName()+"_"+player.itemNguyenLieu.getInfoSave()+" sang "+player.itemChuyenHoa.getName()+"_"+player.itemChuyenHoa.getInfoSave()+";"+infoDa;
					ItemOption io = null;
					short idOp[] = { NameOptionItem.TANG_CRIT_5H,
							NameOptionItem.TANG_SAT_THUONG_5HIT,
							NameOptionItem.XUYEN_GIAP_5H,
							NameOptionItem.NE_5H,
							NameOptionItem.PHAN_DAME_5H  };
					for (int i = 0; i < idOp.length; i++) {
						ItemOption op = player.itemNguyenLieu.allOptionItem.get(idOp[i]);
						if (op != null) {
							io = op;
							break;
						}
					}
					if(io!=null){
						if(capchuyenhoa>=10)
							player.itemChuyenHoa.allOptionItem.put(io.getIDname(), io);
						player.itemNguyenLieu.allOptionItem.remove(io.getIDname());
						info+=";option 10* "+io.getNameOption();
					}
//					ItemOption op = new ItemOption(NameOptionItem.LOCK_CHUYEN_HOA);
//					player.itemChuyenHoa.allOptionItem.put(op.getIDname(),op);
					Database.instance.saveOrtherLog("", player.charname, infoLog, "chuyenhoa");
					player.itemChuyenHoa = null;
					player.itemNguyenLieu = null;
					player.ItemDaChuyenHoa = null;
					Char.updateInventory(player);
					player.sendItem2ChuyenHoa();
					player.sendMessage(MessageCreator.createMsgChuyenHoaResult());
				}else{
					player.itemChuyenHoa = null;
					player.itemNguyenLieu = null;
					player.ItemDaChuyenHoa = null;
				}
				break;
			case MessageCreator.OK_CONFIRM_JOIN_NHS:
				if(yesno==0)
					return;
				if(player.getLuong()<Char.getPriceRegNguHanhSon() && player.getLuongLock() < Char.getPriceRegNguHanhSon()){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
					return;
				}
				String infoLog = "";
				if(player.getLuongLock() >= Char.getPriceRegNguHanhSon()){
					infoLog = "Luong khoa trc khi vao "+player.getLuongLock();
					player.subLuongLock(Char.getPriceRegNguHanhSon());
					infoLog +="Luong khoa sau khi vao "+player.getLuongLock();
				}else{
					infoLog = "Luong trc khi vao "+player.getLuong();
//					player.luong-=Char.getPriceRegNguHanhSon();
					player.subLuong(Char.getPriceRegNguHanhSon());
					infoLog +="Luong sau khi vao "+player.getLuong();
				}
				player.sendMessage(MessageCreator.createCharUpdateMoneyMessage(player));
				player.nJoinNguHanhSon--;
				player.timeNguHanhSon=System.currentTimeMillis()+120*60000;
				player.oldMapid=(short)player.map.mapId;
				player.oldX=(short)(player.x/Map.size);
				player.oldY=(short)(player.y/Map.size);
				player.map.move2Map(player, 26, 27, 68, -1);
				player.sendInfoTimeCountDown("NHS",Char.ID_TIME_NGU_HANH_SON, player.getTimeInNguHanhSon()/1000,1,-1);
				Database.instance.saveOrtherLog("", player.charname, "vao ngu hanh son voi gia 5l >> "+infoLog, "joinnguhanhson");
				break;
			case MessageCreator.OK_CONFIRM_CHOI_TIEP_LAT_HINH:
				if(yesno==1){
					if (player.getSlotInventory() < 3) {
						player.sendMessage(MessageCreator.createServerNotifyWhite("Hành trang phải có tối thiểu 3 ô trống."));
						return;
					}
					if(player.getItemInInventoryByIDTemplate(ItemTemplate.VE_LAT_HINH,-1)==null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn chưa có Vé thử vận may."));
						return;
					}
					TOTAL_LAT_HINH++;
					if(TOTAL_LAT_HINH>=10000){
						Char.timeX2ExpServer=System.currentTimeMillis()+24*60*60000;
						TOTAL_LAT_HINH=0;
						Database.instance.updateTimeX2ExpLatHinh();
					}
					player.doUseItem(ItemTemplate.VE_LAT_HINH, 1,-1);
					player.checkFinishQuestAnMay(QuestTemplate.TYPE_THU_VAN_MAY, 0, 0, 0);
					player.countLatHinh=0;
					player.initItemLatHinh();
					player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TIEU_LIEN, "Thử vận may", new Vector[]{player.getItemLatHinh()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
				}
				break;
			case MessageCreator.OK_CHANGE_HAIR:
				if(player.headStyleSub==idActor){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi đang sở hữu loại tóc này"));
					return;
				}
				if(yesno==0)
					return;
				
				if(player.getLuong()>=price_hair[idActor]){
					
					player.subLuong(price_hair[idActor]);
					player.headStyle=Char.HEAD_BUY[player.classID][0];
					player.headStyleSub=(short)idActor;
					player.calculateAttrib(false);
					player.doSetInfoIdPart();
					player.sendMessage(MessageCreator.DeleteItem(null, player));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					player.sendMessage(MessageCreator.createCharWearingMessage(player));
					player.sendCharInfo2AllMap();
					player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi tóc thành công."));
					Database.instance.saveAllLog("", player.charname, "Doi toc "+price_hair[idActor]+"_"+player.getLuong(), "doitocluong");
				}
				break;
			case MessageCreator.OK_HUY_BAN_BE:
				if(yesno==0)
					return;
				if(player.actionTem==null)
					return;
				if(player.actionTem==null)
					return;
				short indexInlist = player.actionTem.short_value;
				FriendTemplate frt = player.listFriend;//Database.instance.getFriend(player.charDBID);
				if(frt==null||frt.allCharInfo.size()==0)
				{
					// chua co ai trong danh sach ban be
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				if(frt.allCharInfo.size()<=0)
				{
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				if(indexInlist<0|| indexInlist> frt.vallCharInfo.size()-1)
					return;
				CharInfo charInfo = frt.vallCharInfo.get(indexInlist);
				boolean isDelOK = player.doDelFriend(charInfo.charDBid, charInfo.name);
				if(isDelOK)
				{
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HUY_KET_BAN_OK));
				}else
				{
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_THUC_HIEN));
				}
				break;
			case MessageCreator.OK_CONFIRM_ACOUNT:
				if(yesno==0)
					return;
				if(player.nameCountConfirm.equals("")||player.passConfirm.equals("")){
					return;
				}
				// tiến hành đăng ký tài khoản chỗ này
				String result=Net.regNewAccountNewServer(player.nameCountConfirm, player.passConfirm).trim();
				try {
					if(Integer.parseInt(getNumberFromString(result))==1){
						// đăng ký ok
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.REGIST_CHUC_MUNG + " "+player.nameCountConfirm+" "+ Text.REGIST_VOIMATKHAU +" "+player.passConfirm+". " + Text.REGIST_BAO_MAT, ""));
						LogInController.Instance.OnMessageLogInComming(player.getSession(), player.nameCountConfirm, player.passConfirm,0,0,0,0,player.nameCountConfirm,TeamServer.getGameID());
						player.sendMessage(MessageCreator.createMsgNewAcount(player.nameCountConfirm, player.passConfirm));
//						player.getSession().userID=
						Database.instance.saveAllLog("", player.getName(), player.nameCountConfirm+", pass "+player.passConfirm, "cfaccount");
					}else {
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.REGIST_ERR_PHONE_NUMBER, ""));
					}
					player.nameCountConfirm="";
					player.passConfirm="";	
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case MessageCreator.OK_CONFIRM_PB:
					if(yesno == 1){
						if(player.monsterVanTieu!=null){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vượt ải khi đang vận tiêu"));
							return;
						}
						if(player.nTimePrivatePB>4){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay."));
							return;
						}
						if(Char.getDayOpen(0).compareTo("2018-07-01")<0){
							Database.instance.saveOrtherLog("", player.charname, "vao pho ban free lan: " + player.nTimePrivatePB,
									"vaophoban");
							doJoinPhoBan(player, 0,true);
							return;
						}
						if(player.getLuong() < MapPhoBan.getMoneyVuotAi() && player.getLuongLock() < MapPhoBan.getMoneyVuotAi()){
							Message msg = MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MONEY,"");
							player.sendMessage(msg);
						}else{
							String textLog= "";
							if(player.getLuongLock() >= MapPhoBan.getMoneyVuotAi()){
								textLog ="luong khoa trc khi vao pb "+player.getLuongLock();
								player.subLuongLock(MapPhoBan.getMoneyVuotAi());
								textLog +="luong khoa sau khi vao pb "+player.getLuongLock();
							}else{
								textLog ="luong trc khi vao pb "+player.getLuong();
//								player.luong -= 5;
								player.subLuong(5);
								textLog +="luong sau khi vao pb "+player.getLuong();
								player.sendMessage(MessageCreator.DeleteItem(null, player));
							}
							Database.instance.saveOrtherLog("", player.charname, "vao pho ban 5 luong >>> "+textLog, "vaophoban");
							doJoinPhoBan(player, 0,true);
						}
					}else{
						String[] menu = new String[]{"Cá nhân","Nhóm"};
						Message msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_NGON_HY, 0,"Ngươi đến đây để tham gia vượt ải?",RequestNPCInfoHandler.NPC_NGON_HY,new short[menu.length],0);
						player.sendMessage(msg);
					}

				break;
			case MessageCreator.OK_CONFIRM_PB_PT:
				if(yesno == 1){
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vượt ải khi đang vận tiêu"));
						return;
					}
					if(player.nTimePartyPB>4){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay."));
						return;
					}
					if(Char.getDayOpen(0).compareTo("2018-07-01")<0){
						Database.instance.saveOrtherLog("", player.charname, "vao pho ban free lan: " + player.nTimePartyPB,
								"vaophoban");
						int mapphobanid = 65;
						Map toMap = RealController.mapList.get(mapphobanid);
//						MapPhoBan.playerInPhoBan.put(player.userID, player.idPhobanPT);
						toMap.playerJoin(player, MapPhoBan.PHOBAN_NHOM);
						player.mapID = mapphobanid;
						int[][] mapout = {{4,9},{8,3}};
						int p = r.nextInt(mapout.length);
						player.x = mapout[p][0]*Map.size;
						player.y = mapout[p][1]*Map.size;
						player.moved = false;
//						player.nTimePartyPB +=1;
						MessageCreator.createMapMessage(player);
						return;
					}
					if(player.getLuong() < MapPhoBan.getMoneyVuotAi() && player.getLuongLock() < MapPhoBan.getMoneyVuotAi()){
						Message msg = MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MONEY,"");
						player.sendMessage(msg);
					}else{
						String textLog= "";
						if(player.getLuongLock() >= MapPhoBan.getMoneyVuotAi()){
							textLog ="luong khoa trc khi vao pb "+player.getLuongLock();
							player.subLuongLock(MapPhoBan.getMoneyVuotAi());
							textLog +="luong khoa sau khi vao pb "+player.getLuongLock();
							player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						}else{
							textLog ="luong trc khi vao pb "+player.getLuong();
//							player.luong -= 5;
							player.subLuong(5);
							textLog +="luong sau khi vao pb "+player.getLuong();
							player.sendMessage(MessageCreator.DeleteItem(null, player));
						}
						Database.instance.saveOrtherLog("", player.charname, "vao pho ban 5 luong >>"+textLog, "vaophoban");
						int mapphobanid = 65;
						Map toMap = RealController.mapList.get(mapphobanid);
//						MapPhoBan.playerInPhoBan.put(player.userID, player.idPhobanPT);
						toMap.playerJoin(player, MapPhoBan.PHOBAN_NHOM);
						player.mapID = mapphobanid;
						int[][] mapout = {{4,9},{8,3}};
						int p = r.nextInt(mapout.length);
						player.x = mapout[p][0]*Map.size;
						player.y = mapout[p][1]*Map.size;
						player.moved = false;
//						player.nTimePartyPB +=1;
						MessageCreator.createMapMessage(player);
					}
				}
				break;
			case MessageCreator.OK_CONFIRM_MEMBER_PB:
				if(yesno == 1){
					if(player.nTimePartyPB>4){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay."));
						return;
					}
					if(Char.getDayOpen(0).compareTo("2018-07-01")<0){
						Database.instance.saveOrtherLog("", player.charname, "vao pho ban free lan: " + player.nTimePartyPB,
								"vaophoban");
						int mapphobanid = 65;
						Map toMap = RealController.mapList.get(mapphobanid);
						MapPhoBan.playerInPhoBan.put(player.userID, player.idPhobanPT);
						RegionPhoBan rg = (RegionPhoBan) toMap.getRegion(player.idPhobanPT);
						rg.vcharUserID.add(player.userID);
						toMap.playerJoin(player, MapPhoBan.PHOBAN_CANHAN);
						player.mapID = mapphobanid;
						int[][] mapout = { { 4, 9 }, { 8, 3 } };
						int p = r.nextInt(mapout.length);
						player.x = mapout[p][0] * Map.size;
						player.y = mapout[p][1] * Map.size;
						player.moved = false;
						player.nTimePartyPB += 1;
						MessageCreator.createMapMessage(player);
						return;
					}
					if (player.getLuong() < MapPhoBan.getMoneyVuotAi() && player.getLuongLock() < MapPhoBan.getMoneyVuotAi()) {
						Message msg = MessageCreator.createServerAlertMessage("Bạn không đủ lượng trên người", "");
						player.sendMessage(msg);
					} else {
						String textLog= "";
						if(player.getLuongLock() >= MapPhoBan.getMoneyVuotAi()){
							textLog ="luong khoa trc khi vao pb "+player.getLuongLock();
							player.subLuongLock(MapPhoBan.getMoneyVuotAi());
							textLog +="luong khoa sau khi vao pb "+player.getLuongLock();
							player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						}else{
							textLog ="luong trc khi vao pb "+player.getLuong();
//							player.luong -= 5;
							player.subLuong(5);
							textLog +="luong sau khi vao pb "+player.getLuong();
							player.sendMessage(MessageCreator.DeleteItem(null, player));
						}
						Database.instance.saveOrtherLog("", player.charname, "vao pho ban 5 luong >>" +textLog,
								"vaophoban");
						int mapphobanid = 65;
						Map toMap = RealController.mapList.get(mapphobanid);
						MapPhoBan.playerInPhoBan.put(player.userID, player.idPhobanPT);
						RegionPhoBan rg = (RegionPhoBan) toMap.getRegion(player.idPhobanPT);
						rg.vcharUserID.add(player.userID);
						toMap.playerJoin(player, MapPhoBan.PHOBAN_CANHAN);
						player.mapID = mapphobanid;
						int[][] mapout = { { 4, 9 }, { 8, 3 } };
						int p = r.nextInt(mapout.length);
						player.x = mapout[p][0] * Map.size;
						player.y = mapout[p][1] * Map.size;
						player.moved = false;
						player.nTimePartyPB += 1;
						MessageCreator.createMapMessage(player);
					}
			}				
				break;
			case MessageCreator.OK_CONFIRM_CREATE_CLAN:
				if(yesno == 1){
					/*if(!player.isAdmin){
						player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang phát triển", ""));
						return;
					}*/
					if(player.tempClanname==null||player.tempInitClanname==null||player.tempClanname.equals("")||player.tempInitClanname.equals("")){
						return;
					}
					if(DoCreateClan(player, player.tempClanname, player.tempInitClanname,player.tempIdIconClan)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUCMUNG_CREATE_CLAN, ""));
						String chucmung = player.getName()+" vừa tiến hành lập bang hội "+ player.tempClanname ;
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + chucmung.trim()));
						player.tempClanname="";
						player.tempIdIconClan=-1;
						player.tempInitClanname="";
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						player.sendCharInfo2AllMap();
					}
				}
				break;
			case MessageCreator.OK_CONFIRM_DISBAND_CLAN:
				if(yesno == 1){
					Clan myclan = Clan.ALL_CLAN.get(player.idClan);
					if(myclan != null){
						myclan.Clan_Disband();
					}
				}
			default:
				break;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doManagerFriend(Char player, Message message) {
		// TODO Auto-generated method stub
		try {
			byte type = message.dis.readByte();
			String nameFr = message.dis.readUTF();
			Char fr = null;
			String info = "";
			Message m = null;
			switch (type) {
			case 0:// gui rq ket ban
				if(player.listFriend.allCharInfo.size()>=50){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CO_QUA_NHIEU_BAN));
					return;
				}
				fr = CharManager.instance.getCharByCharName(nameFr);
				if(fr==null)
				{
					Cout.Debug("KHONG TIM DUOC THANG BAN NAO HET");
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_BAN));
					return;
				}
				
				boolean isInlist = player.isInListFriend(fr.charDBID);
				boolean isInlist1 = fr.isInListFriend(player.charDBID);
				if(isInlist&& isInlist1)
				{
					info = TextVN.getDalaBan(TextVN.BAN, fr.getName());
					player.sendMessage(MessageCreator.createServerNotifyWhite(info));
					return;
				}
				m = MessageCreator.createMsgRequestAddFriend(player.getName(), 0);
				fr.sendMessage(m);
				break;
			case 1:// dong y ket ban
				if(player.listFriend.allCharInfo.size()>=50){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CO_QUA_NHIEU_BAN));
					return;
				}
				fr = CharManager.instance.getCharByCharName(nameFr);
				if(fr==null)
				{
					info = TextVN.KHONG_TIM_THAY_BAN;
					player.sendMessage(MessageCreator.createServerNotifyWhite(info));
					return;
				}
				boolean isInlist10 = fr.isInListFriend(player.charDBID);
				boolean isInlist11 = player.isInListFriend(fr.charDBID);
				if(isInlist10&&isInlist11)
				{
					info = TextVN.getDalaBan(TextVN.BAN, player.getName());
					fr.sendMessage(MessageCreator.createServerNotifyWhite(info));
					
					info = TextVN.getDalaBan(TextVN.BAN, fr.getName());
					player.sendMessage(MessageCreator.createServerNotifyWhite(info));
					
					return;
				}
				fr.doAddFriend(player.charDBID, player.getName());
				player.doAddFriend(fr.charDBID, fr.getName());
				info = TextVN.getKetBanOK(fr.getName());
				player.sendMessage(MessageCreator.createServerNotifyWhite(info));
				info = TextVN.getKetBanOK(player.getName());
				fr.sendMessage(MessageCreator.createServerNotifyWhite(info));
				break;
			case 2:
				// khong dong y
				fr = CharManager.instance.getCharByCharName(nameFr);
				if(fr==null){
					return;
				}
				fr.sendMessage(MessageCreator.createServerAlertMessage(player.getName()+ Text.NO_OK_ADD_FRIEND, ""));
				break;
			case 3:// xoa ban
				
				break;
			case 4://xem danh sach ban be
				FriendTemplate frt = player.listFriend;//Database.instance.getFriend(player.charDBID);
				if(frt==null||frt.allCharInfo.size()==0)
				{
					// chua co ai trong danh sach ban be
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				if(frt.allCharInfo.size()<=0|| frt.allCharInfo.size()<=0)
				{
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				player.sendMessage(MessageCreator.createMsgFriendList(player.listFriend.vallCharInfo,player.getSession()));
				/*int []allCharDBID = frt.getCharDBID();
				if(allCharDBID==null){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				if(allCharDBID.length<=0){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHUA_CO_BAN));
					return;
				}
				Vector<Char>allFriend = new Vector<Char>();*/
//				for(int i=0;i< allCharDBID.length;i++)
//				{
//					Char charFr = Database.instance.getCharByCharDBID(allCharDBID[i]);
//					if(charFr==null)
//						continue;
//					allFriend.add(charFr);
//				}
				
				break;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doChatPlayer(Char player, Message message) {
		// TODO Auto-generated method stub
		try {
			DataInputStream _dis = message.dis;
			String nameFreind = _dis.readUTF();
			String info = _dis.readUTF();
			Char charFriend = null;
			Message msg= null;
			if(info.toLowerCase().equals("diss mẹ")||info.toLowerCase().equals("diss me")||info.toLowerCase().equals("nguyenaiquoc")||info.toLowerCase().equals("hochiminh")){
				player.sendMessage(MessageCreator.createServerAlertMessage("Nội dung chat không hơp lệ", ""));
				return;
			}
			String msgChat=info;
			if(msgChat.toLowerCase().equals("diss mẹ")
					||msgChat.toLowerCase().equals("diss me")
					||msgChat.toLowerCase().equals("nguyenaiquoc")
					||msgChat.toLowerCase().equals("hochiminh")
					||msgChat.toLowerCase().equals("nguyen ai quoc")
					||msgChat.toLowerCase().equals("dit me")
					||msgChat.toLowerCase().equals("hồ chí minh")
					||msgChat.toLowerCase().equals("nguyễn ái quốc")
					||msgChat.toLowerCase().equals("địt mẹ")
					
			){
				player.sendMessage(MessageCreator.createServerAlertMessage("Nội dung chat không hơp lệ. Người chơi khác sẽ không thấy câu nói của bạn", ""));
				player.sendMessage(MessageCreator.createMsgChat(player.id, "Nội dung chat không hơp lệ. Người chơi khác sẽ không thấy câu nói của bạn", Actor.CAT_PLAYER));
				return;
			}
//			System.out.println("TEN NG CHAT: "+nameFreind);
			if(player.map.isChatBad(info, player, 50, false))
			{
				Cout.Debug("doChatPlayer: Chat tu XAU");
				return;
			}
			if(BadWord.checkBadWord(info)){
				player.sendMessage(MessageCreator.createServerAlertMessage(alertBadword[Text.LANGUAGE], ""));
				return;
			}
			if(nameFreind==null)
				return;
			if(nameFreind.equals(""))
				return;
			if(nameFreind.equals(Text.CLAN))
			{
				if(player.idClan==-1)
					return;
				//chat bang
				Clan cl=Clan.ALL_CLAN.get(player.idClan);
//				System.out.println("TIM NG TRONG BANG DE CHAT: "+cl.v_clan_member.size());
				if(cl!=null){
					for(int i=0;i<cl.v_clan_member.size();i++){
						Char c=CharManager.instance.getCharByCharDbID(cl.v_clan_member.get(i));
//						System.out.println("TIM NG CHOI: "+cl.v_clan_member.get(i)+" >> "+c);
						if(c!=null&&c.id!=player.id){
							c.sendMessage(MessageCreator.createMsgChatPlayer(player.getName(), info,0,Text.CLAN));
						}
					}
				}
				
			}else if(nameFreind.toLowerCase().equals(Text.PARTY.toLowerCase()))
			{
				if(player.idParty==-1)
					return;
				Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
				if(pt!=null){
					for(int i=0;i<pt.member.size();i++){
						Char p=(pt.member.get(i));
						if(p!=null&&p.id!=player.id){
							p.sendMessage(MessageCreator.createMsgChatPlayer(player.getName(), info,0,Text.PARTY));
						}
					}
				}
				//chat nhom 
			}else
			{
				//chat voi nguoi choi khac
				charFriend = CharManager.instance.getCharByCharName(nameFreind);
				/*if(charFriend==null){
					charFriend = CharManager.instance
							.getCharByCharNameOut(nameFreind);
				}*/
				if(charFriend==null)
				{
					Cout.Debug("doChatPlayer: Khong tim ra thang: "+ nameFreind);
					return;
				}
				msg = MessageCreator.createMsgChatPlayer(player.getName(), info,0,"");
				charFriend.sendMessage(msg);
			}
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	private void doAddSkillBasicPoint(Char player, Message message) {
		try {
			byte type=message.dis.readByte();
			byte id=message.dis.readByte();
			short point=message.dis.readShort();
//			System.out.println("cong diem tiem nang or ky nang: "+type+point);
//			System.out.println("doAddSkillBasicPoint TYpe+ "+type+" >> "+id+" >> "+point+" >> "+player.skillPoint+" >> "+player.base_point);
			if(type==0){// add diem skill
				if(point>player.skillPoint){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ điểm"));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(player.skill[id]<0){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa học kỹ năng này"));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(id==0){
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				SkillTemplate skill=SkillTemplate.getSkill(id, player.classID);
				if(skill==null){
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(player.skill[id]>=10){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cộng thêm"));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				int leveRequire=skill.getLevelRequire(player.skill[id]);
				if(player.lvDetail.lv<leveRequire){
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_LEVEL));
					return;
				}
				int pointUp =1;
				if(id == 8){
					if(player.skill[id] != 0){
						pointUp = 3;
						short idBookSkill[] = {ItemTemplate.BI_KIP_THIEU_LAM_8X,ItemTemplate.BI_KIP_HLB_8X,ItemTemplate.BI_KIP_TLV_8X,ItemTemplate.BI_KIP_VCD_8X,ItemTemplate.BI_KIP_MCC_8X};
						short idBookSkillNeed = idBookSkill[player.classID];
						boolean haveBookSkill = false;
						for (int i = 0; i < player.allItem[Char.PLACE_INVENTORY].length; i++) {
							Actor ac = player.allItem[Char.PLACE_INVENTORY][i];
							if (ac != null) {
								if(ac.getIdTemplate() == idBookSkillNeed){
									haveBookSkill = true;
									break;
								}
							}
						}
						if(player.skillPoint < pointUp){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ điểm"));
							player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
							return;
						}
						if(!haveBookSkill){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không có sách kỹ năng"));
							return;
						}
						player.doUseItem(idBookSkillNeed, 1, -1);
						Char.updateInventory(player);
						Database.instance.saveOrtherLog("", player.charname, "hoc skill 8x", "skill8x");
						SkillTemplate.sendSkillTemplate(player);
					}
				}
				if(id == 7){
					if(player.skill[id] != 0){
						pointUp = 2;
						short idBookSkill[] = {723,724,725,726,727};
						short idBookSkillNeed = idBookSkill[player.classID];
						boolean haveBookSkill = false;
						for (int i = 0; i < player.allItem[Char.PLACE_INVENTORY].length; i++) {
							Actor ac = player.allItem[Char.PLACE_INVENTORY][i];
							if (ac != null) {
								if(ac.getIdTemplate() == idBookSkillNeed){
									haveBookSkill = true;
									break;
								}
							}
						}
						if(player.skillPoint < pointUp){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ điểm"));
							player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
							return;
						}
						if(!haveBookSkill){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không có sách kỹ năng"));
							return;
						}
						player.doUseItem(idBookSkillNeed, 1, -1);
						Char.updateInventory(player);
						Database.instance.saveOrtherLog("", player.charname, "hoc skill 6x", "skill6x");
					}
				}
				player.skill[id]++;
				player.skillPoint-=pointUp;
				player.calculateAttrib(false);
				player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
			}else if(type==1){// add diem tiem nang
				if(point>player.base_point){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ điểm"));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(id>3){
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(id==0)
					player.suc_manh+=point;
				else if(id==1)
					player.than_phap+=point;
				else if(id==2)
					player.linh_khi+=point;
				else if(id==3)
					player.sinh_khi+=point;
				
				player.base_point-=point;
				player.calculateAttrib(false);
//				System.out.println("GUI CAP NHAT THONG TIN MAICHAR");
				player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
				player.sendCharInfo2Near();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	protected void doComeHomeWhenDie(Char player,Message msg){
		try {
			long time=Util5L.getSecondByMili(player.timeAutoHs);
//			System.out.println("CLIENT GUI YEU CAU HOI SINH NE");
			if(player.map.isMapTu()){
				if(time<0){
					String menu[] = new String[]{Text.HS_TAI_CHO_BY_SECOND};
					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(Map.abs((int)Util5L.getSecondByMili(player.timeAutoHs)))},1);
				}else {
					String menu[] = new String[]{Text.HS_TAI_CHO};
					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(0)},1);
				}
			}else if(player.map.isMapDauTruongTuDo()&&isStartDauTruongTuDo()){
				String menu[] = new String[]{Text.HS_TAI_CHO_BY_SECOND,Text.VE_LANG};
				msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(Map.abs((int)Util5L.getSecondByMili(player.timeAutoHs))),0},1);
			}
			else{
				if(time<0){
					String hsByLuong = Text.HS_TAI_CHO + " (2 "+ Text.LUONG[TeamServer.language] + ")";
					if(mapId == 108)
						hsByLuong = Text.HS_TAI_CHO + " (" + Char.getMoneyHs(player) + " "+ Text.XU[TeamServer.language] + ")";
					String menu[] = new String[]{Text.HS_TAI_CHO_BY_SECOND,Text.VE_LANG,hsByLuong/*Text.HS_TAI_CHO+" (2 "+Text.LUONG[TeamServer.language]+")"*/};
					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(abs((int)Util5L.getSecondByMili(player.timeAutoHs))),0,0},1);
				}else{
					player.sendMenuDie("docomhomewhendie");
					/*if(!isMapMineral() && !ChienTruongDangDienRa(player.region)){
						String menu[] = new String[]{Text.HS_TAI_CHO,Text.VE_LANG};
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(Util5L.getSecondByMili(player.timeAutoHs)0),0},1);
					}else{
					int tienHs = Char.getMoneyHs(player.lvDetail.lv);
					String menu[] = new String[]{Text.HS_TAI_CHO + " ("+tienHs+"k "
							+ Text.XU[TeamServer.language] + ")",Text.VE_LANG+" sau ",Text.HS_TAI_CHO+" (2 "+Text.LUONG[TeamServer.language]+")"};
					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{0,(short)(abs((int)Util5L.getSecondByMili(player.timeVelang)))0,0},1);
					}	*/
				}
			}
			player.sendMessage(msg);
			/*short idmap=0;
			player.hp=player.maxhp;
			player.mp=player.maxmp;
			move2Map(player, 15, 10, idmap, -1);
			player.sendMessage(MessageCreator.createMsgUpdateMpHp(player, 0, 0,NameOptionItem.COLOR_ITEM_WHITE,""));*/
//			player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doBuff(Char player, Message message) {
		try {
			if(player==null)
				return;
			if(player.hp<=0)
				return;
			
			byte idSkillBuff = message.dis.readByte();
			if(!player.canUseSkill(idSkillBuff)){
				return;
			}
			boolean isCanbuff = player.isUseSkillBuff(idSkillBuff);
			if(!isCanbuff){
				return;
			}
			player.sendToNearPlayer(MessageCreator.createMsgBuffEffect(player.id, idSkillBuff));
			SkillTemplate skill = SkillTemplate.getSkill(idSkillBuff,player.classID);
			if(player.getMp()<skill.getMpLost(player.getLevelSkill(idSkillBuff)/*skill[idSkillBuff]*/)){
				return;
			}
			player.subMp(skill.getMpLost(player.getLevelSkill(idSkillBuff)/*skill[idSkillBuff]*/));
			if(player.getMp()<0)
				player.setMp(0);
			player.sendMessage(MessageCreator.createMsgUpdateMpHp(player, 0, 0, 0, "","",-1));
			if(skill.idEffBuff>-1){
				EffectManager eff = new EffectManager();
				eff.id = skill.idEffBuff;
				eff.timeExist = System.currentTimeMillis()+ skill.timeLive[player.getLevelSkill(idSkillBuff)/*skill[idSkillBuff]*/-1];
//				System.out.println("TAR EFF BUFF dobuff: "+skill.idEffBuff+" >> "+skill.timeLive[player.skill[idSkillBuff]]);
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = player.id;
				eff.x = player.x;
				eff.y = player.y;
				eff.cat = player.cat;
				player.doAddEffect(eff,skill,0);
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
				player.sendToNearPlayer(m);
				Vector<Integer> vPlayer = new Vector<Integer>();
				if(player.idClan > -1&&!isMapLoiDai()&&!ismapThachDau()){
					Clan cl = player.getClan();
					if(cl!=null){
						if(eff.id==EffectManager.EFF_PHAN_DON||eff.id==EffectManager.EFF_HOI_MP_HP||eff.id==EffectManager.EFF_UP_MP_HP_PC||eff.id==EffectManager.EFF_TANG_ST_HE){
							for(int i=0;i<cl.v_clan_member.size();i++){
								Char p=CharManager.instance.getCharByCharDbID(cl.v_clan_member.get(i));
								if(p==null){
									p=CharManager.instance.getCharByCharDbIDOut(cl.v_clan_member.get(i));
								}
								if(p!=null && player.id != p.id){
									if(player.mapID == p.mapID && player.region == p.region && inRangeActor(player,p,80)&&!p.isDead&&p.hp>0)
										if(!player.canFight(p) && p.pk != 0 && !p.isDoTe()){
											eff = new EffectManager();
											eff.id = skill.idEffBuff;
											eff.timeExist = System.currentTimeMillis()+ skill.timeLive[player.getLevelSkill(idSkillBuff)/*skill[idSkillBuff]*/-1];
					//						System.out.println("TAR EFF BUFF dobuff: "+skill.idEffBuff+" >> "+skill.timeLive[player.skill[idSkillBuff]]);
											eff.type = EffectManager.TYPE_AT_ACTOR;
											eff.idActor = p.id;
											eff.x = p.x;
											eff.y = p.y;
											eff.cat = p.cat;
											if(eff.id==EffectManager.EFF_PHAN_DON){
												 OptionSkill op=skill.hOption.get(NameOptionItem.PHAN_DON);
												 if(op!=null){
													 p.doAddEffect(eff, op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1],0);
												 }
											}else if(eff.id==EffectManager.EFF_HOI_MP_HP){
												 OptionSkill op=skill.hOption.get(NameOptionItem.HOI_SINH_LUC);
												 int vlhp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
												 op=skill.hOption.get(NameOptionItem.HOI_NOI_LUC);
												 int vlmp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
												 p.doAddEffect(eff, vlmp,vlhp);
											}else if(eff.id==EffectManager.EFF_UP_MP_HP_PC){
												 OptionSkill op=skill.hOption.get(NameOptionItem.SINH_LUC_PC);
												 int vlhp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
												 op=skill.hOption.get(NameOptionItem.NOI_LUC_PC);
												 int vlmp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
												 p.doAddEffect(eff, vlmp,vlhp);
											}
											else if(eff.id==EffectManager.EFF_TANG_ST_HE){
												OptionSkill op=skill.hOption.get(NameOptionItem.ST_HE);
												 if(op!=null){
													 p.doAddEffect(eff, op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1],0);
												 }
											}
											m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
											p.sendMessage(m);
											p.sendToNearPlayer(m);
											vPlayer.add(p.charDBID);	
										}
								}
							}
						}
					}
				}
				if(player.idParty>-1){
					Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
//					System.out.println("LAY PARTY: "+player.idParty+" >> "+pt);
					if(pt==null){
						player.idParty=-1;
						return;
					}
//					System.out.println("CO PARTY, chuan bi set buff cho party:"+pt.member.size());
					Vector<Char>cremove=new Vector<Char>();
					for(int i=0;i<pt.member.size();i++){
						Char p=(pt.member.get(i));
						if(p!=null&&p.getSession()!=null&&p.id!=player.id&&p.map.equals(player.map)&&p.region==player.region&&!p.map.ismapThachDau()&&p.hp>0&&!player.map.isMapLoiDai()){
							if(eff.id==EffectManager.EFF_PHAN_DON||eff.id==EffectManager.EFF_HOI_MP_HP||eff.id==EffectManager.EFF_UP_MP_HP_PC||eff.id==EffectManager.EFF_TANG_ST_HE){
								eff = new EffectManager();
								eff.id = skill.idEffBuff;
								eff.timeExist = System.currentTimeMillis()+ skill.timeLive[player.getLevelSkill(idSkillBuff)/*skill[idSkillBuff]*/-1];
		//						System.out.println("TAR EFF BUFF dobuff: "+skill.idEffBuff+" >> "+skill.timeLive[player.skill[idSkillBuff]]);
								eff.type = EffectManager.TYPE_AT_ACTOR;
								eff.idActor = p.id;
								eff.x = p.x;
								eff.y = p.y;
								eff.cat = p.cat;
								if(eff.id==EffectManager.EFF_PHAN_DON){
									 OptionSkill op=skill.hOption.get(NameOptionItem.PHAN_DON);
									 if(op!=null){
										 p.doAddEffect(eff, op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1],0);
									 }
								}else if(eff.id==EffectManager.EFF_HOI_MP_HP){
									 OptionSkill op=skill.hOption.get(NameOptionItem.HOI_SINH_LUC);
									 int vlhp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
									 op=skill.hOption.get(NameOptionItem.HOI_NOI_LUC);
									 int vlmp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
									 p.doAddEffect(eff, vlmp,vlhp);
								}else if(eff.id==EffectManager.EFF_UP_MP_HP_PC){
									 OptionSkill op=skill.hOption.get(NameOptionItem.SINH_LUC_PC);
									 int vlhp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
									 op=skill.hOption.get(NameOptionItem.NOI_LUC_PC);
									 int vlmp= op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1];
									 p.doAddEffect(eff, vlmp,vlhp);
								}
								else if(eff.id==EffectManager.EFF_TANG_ST_HE){
									OptionSkill op=skill.hOption.get(NameOptionItem.ST_HE);
									 if(op!=null){
										 p.doAddEffect(eff, op.getValue()[1][player.getLevelSkill(skill.id)/*skill[skill.id]*/-1],0);
									 }
								}
								m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
								p.sendMessage(m);
								p.sendToNearPlayer(m);
								vPlayer.add(p.charDBID);
							}
						}else cremove.add(p);
					}
				}
				// add emotion
				if(vPlayer.size() > 0){
					Char cGetEmoji = CharManager.instance.getCharByCharDbID(vPlayer.get(r.nextInt(vPlayer.size())));
					if(cGetEmoji != null){
						Short idEmoji[] = {109,110};
						EffectManager emoji = new EffectManager();
						emoji.id = idEmoji[r.nextInt(idEmoji.length)];
						emoji.timeExist = System.currentTimeMillis()+ 3000;
						emoji.type = EffectManager.TYPE_AT_ACTOR;
						emoji.idActor = cGetEmoji.id;
						emoji.x = cGetEmoji.x;
						emoji.y = cGetEmoji.y;
						emoji.cat = cGetEmoji.cat;
						emoji.paintTop=1;
						Message mm = MessageCreator.createMsgDynamicNewEffect(emoji.id, emoji.getTimeExist(), emoji.type, emoji.idActor, emoji.x, emoji.y, emoji.cat, emoji.paintTop);
						cGetEmoji.sendMessage(mm);
						cGetEmoji.sendToNearPlayer(mm);							
					}
				}
			}
//			player.checkEffectAttack(player, null);
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	private void doQuest(Char player, Message message) {
		try {
			byte rcv_finish=message.dis.readByte();
			short idQuest=message.dis.readShort();
			player.OnQuest(rcv_finish, idQuest,message.dis.readShort());// truoc mat la main_quest
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public boolean isMapThuongHoi(){
		return mapId==ID_MAP_THUONG_HOI;
	}
	public boolean isMapPhoBan(){
		return false;
	}
	public boolean isMapVuotAiHangDong(){
		return false;
	}
	public boolean isMapMineral(){
		return false;
	}
	public boolean isMapLang()
	{
		return mapId==0||mapId==5||mapId==34||mapId==35||mapId==36||mapId==37||mapId==38||mapId==56||mapId==57||mapId==58||mapId==59||mapId==60||mapId==84||mapId==86||mapId==87||mapId==110;
	}
	public boolean isMapLanhDiaBang(){
		return mapId==ID_MAP_LANH_DIA_BANG;
	}
	public boolean isMapDauTruongTuDo(){
		return mapId==ID_MAP_DAU_TRUONG_TU_DO;
	}
	public static boolean isMapDauTruongTuDo(int mapId){
		return mapId==ID_MAP_DAU_TRUONG_TU_DO;
	}
	public static boolean isMapLang(int mapId){
		return mapId==0||mapId==34||mapId==35||mapId==36||mapId==37||mapId==38||mapId==56||mapId==57||mapId==58||mapId==59||mapId==60||mapId==84;
	}
	public static boolean isMapHangDong(int mapId){
		return mapId==ID_MAP_HANG_DONG_TANG_1||mapId==ID_MAP_HANG_DONG_TANG_2||mapId==ID_MAP_HANG_DONG_TANG_3;
	}
	public static boolean isMapVuotAiHangDong(int mapId){
		return mapId>=111&&mapId<=121;
	}
	public boolean isMapHaiQua(){
		return mapId == ID_MAP_CHO_HAI_QUA || mapId == ID_MAP_HAI_QUA;
	}
	public boolean isMapArena(){
		return false;
	}
	
	public boolean isMapSinhTu(){
		return false;
	}
	public boolean isMapChoSinhTu(){
		return mapId==107;
	}
	
	public static Vector<Item> getAllItemNpcByID(Char p,int id)
	{
//		System.out.println("LAY THONG TIN SHOP NPC: "+id);
		if(id==RequestNPCInfoHandler.NPC_BAN_DO_CU){
			return p.getAllItemGetBack();
		}
		if(id==RequestNPCInfoHandler.NPC_DANH_HIEU){
			return p.getAllItemDanhHieu();
		}
		if(id==RequestNPCInfoHandler.NPC_ONG_GIA_NOEL){
			if(p.nBanhDay==0)
				return allItemNpcShopNoel;
			return allItemNpcDoiQuaNoel;
		}
		if(id==RequestNPCInfoHandler.NPC_NGON_HY){
			return allItemNpcNgonHy;
		}
		if(id==RequestNPCInfoHandler.NPC_TAM_HAO){
			return allItemNpcShopTamHao;
		}
		if(p.getisBot()>-1){// danh sach item dang dang ban cua chinh minh
			return p.getAllItemCharSell();//
		}
		if(id==RequestNPCInfoHandler.NPC_SELECT_ITEM_LB){
			return p.getAllItemLB();
		}else
		if(id==RequestNPCInfoHandler.NPC_THU_THANH){
			return allItemShopPet;
		}else
		if(id==RequestNPCInfoHandler.NPC_DIEU_NGAN){
			return allItemShopLuongLock;
		}else
		if(id==RequestNPCInfoHandler.NPC_TIEU_DOI_TRUONG_LANG){
			return allItemNpcTieuDoiTruong;
		}else
		if(id == RequestNPCInfoHandler.NPC_DUOC_VUONG){
			if(p.getClan().MOC_THIEN_DINH >= 30)
				return allItemMocHuongDinh3;
			else if(p.getClan().MOC_THIEN_DINH >= 15)
				return allItemMocHuongDinh2;
			return allItemMocHuongDinh1;
		}else
		if(id==RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG){
			return p.getAllItemQuyenGopBang();
		}else
		if(id==RequestNPCInfoHandler.NPC_THU_KHO){
			return p.getAllItemBag();
		}else if(id==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2){
			return p.getAllItemTuiDo(0);
		}
		else
		if(id==RequestNPCInfoHandler.NPC_NGOC_NGU){
			Vector<Short>list=p.getListIdItemQuest(id);
			Vector<Item>it=new Vector<Item>();
			if(list.size()>0){
				for(int i=0;i<list.size();i++){
					ItemTemplate ittemp=All_ITEM_TEMPLATE.get(list.get(i));
					Item ite = new Item(ittemp);
					ite.id = (short) it.size();
					ite.createOptionItem();
					it.add(ite);
				}
				/*ItemTemplate ittemp=All_ITEM_TEMPLATE.get(list.get(0));
				Item ite = new Item(ittemp);
				ite.id = (short) it.size();
				ite.createOptionItem();
				it.add(ite);
				for(int i=1;i<list.size();i++){
					for (ItemTemplate  item : All_ITEM_QUEST.values()) {
						if(item.idTemplate==list.get(i)){
							ite = new Item(item);
							ite.id = (short) it.size();
							ite.createOptionItem();
							it.add(ite);
						}
					}
				}*/
				return it;
			}
		}else if(id==RequestNPCInfoHandler.NPC_MINH_NGUYET){
//			p.sendMessage(MessageCreator.createMsgShopHair(p, Map.allItemNpcShopThoiTrang));			
			
			Vector<Short>list=p.getListIdItemQuest(id);
			Vector<Item>it=new Vector<Item>();
			/*for(int i=0;i<allItemNpcShopThoiTrang.size();i++){
				it.add(allItemNpcShopThoiTrang.get(i));
			}*/
			if(list.size()>0){
				/*for(int i=0;i<list.size();i++){
					for (ItemTemplate  item : All_ITEM_QUEST.values()) {
						if(item.idTemplate==list.get(i)){
							Item ite = new Item(item);
							ite.id = (short) it.size();
							ite.createOptionItem();
							it.add(ite);
						}
					}
				}*/
				for(int i=0;i<list.size();i++){
					ItemTemplate ittemp=All_ITEM_TEMPLATE.get(list.get(i));
					Item ite = new Item(ittemp);
					ite.id = (short) it.size();
					ite.createOptionItem();
					it.add(ite);
				}
				return it;
			}
		}else
		if(id == RequestNPCInfoHandler.NPC_LUC_UY){
			return allItemNpcLucUy;
		}else	
		if(id==RequestNPCInfoHandler.NPC_GIAC_VIEN
			||id==RequestNPCInfoHandler.NPC_THAC_DUNG_CHI
				||id==RequestNPCInfoHandler.NPC_TO_MIEN
				||id==RequestNPCInfoHandler.NPC_HONG_TO_TO
				||id==RequestNPCInfoHandler.NPC_MA_CHU_NGOC){
			return allItemShopPhiPhong;
		}
		else
		if(id== RequestNPCInfoHandler.NPC_VO_THUONG_TU)
		{
			return allItemNpcTruongLang;
		}else if(id== RequestNPCInfoHandler.NPC_DAT_NGO_DAI_SU)
		{
			return allItemNpcTienNu;
		}else if(id==RequestNPCInfoHandler.NPC_IN_INVENTORY)
		{
			return allItemNpcShopDefault;
		}else if(id==RequestNPCInfoHandler.NPC_HANG_NGA)
		{
			return allItemNpcShopHangNga;
		}else if(id==RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN)
		{
			return allItemNpcShopPhuThuy;
		}
		else if(id == RequestNPCInfoHandler.NPC_CHIEN_TRUONG){
			return allItemNpcChienTruong;
		}else if(id == RequestNPCInfoHandler.NPC_MA_CHU_LAO_LAO||
				id == RequestNPCInfoHandler.NPC_PHUONG_TANG_DU||
				id == RequestNPCInfoHandler.NPC_HOI_MINH||
				id == RequestNPCInfoHandler.NPC_NHAN_PHA_NGUYET||
				id == RequestNPCInfoHandler.NPC_TRAN_TU_GIA
		){
			return allItemShopAn;
			
		}else if(id>=2000&&id<=32000){
			CharSell c=ALL_CHAR_BAN_HANG.get((short)id);
			if(c!=null){
				Char pp=CharManager.instance.getCharByCharDbID(c.charDbid);
				if(pp!=null){
					return pp.getAllItemCharSell();
				}
			}
		}
		
		return new Vector<Item>();
	}
	public static boolean isNpcCharSell(int id){
		return id>=2000&&id<=32000;
	}
	public void doBuyItemModel(Char p,int id){
		try {
			if(!p.isOpenRuong()){
				return;
			}
//			int id=msg.dis.readShort();
			if(p.getSlotInventory()<1){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
				return;
			}
			Item itTem = null;
			if(p.map.mapId==0)
				itTem= allItemNpcShopThoiTrang.get(id);
			else {
				itTem= ALL_ITEM_HAIR.get(p.classID).get(id);
				int sumPrice = itTem.getPriceSell();
				boolean isBoughHair=false;
				if(isBoughHair=p.checkHairBuy(itTem.getItemTemplate().idPart)){
//					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_SO_HUU_TOC));
					sumPrice=0;
//					return;
				}
				if(itTem.getMoneyType()== MONEY_LUONG &&p.getLuong()<sumPrice){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
					return;
				}
				ItemOption op=itTem.getOption(NameOptionItem.TANG_ST_QUAI_PC);
				byte headStyleSub=-1;
				if(op!=null){
					headStyleSub=1;
				}else {
					op=itTem.getOption(NameOptionItem.TANG_SAT_THUONG_PC);
					if(op!=null){
						headStyleSub=2;
					}
				}
				if(p.headStyle==itTem.getItemTemplate().idPart&&p.headStyleSub==headStyleSub){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_SO_HUU_TOC));
					return;
				}
				if(itTem.getItemTemplate().isTocMoi()){
					p.headStyle=itTem.getItemTemplate().idPart;
					if(!isBoughHair){
						p.list_hair_buy+=p.headStyle+",";
						p.h_hair_buy.put(itTem.getItemTemplate().idPart, itTem.getItemTemplate().idPart+"");
					}
				}else{
					p.headStyleSub=headStyleSub;
					p.headStyle=itTem.getItemTemplate().idPart;
					if(!isBoughHair){
						p.list_hair_buy+=p.headStyle+",";
						p.h_hair_buy.put(itTem.getItemTemplate().idPart, itTem.getItemTemplate().idPart+"");
					}
				}
				/*p.headStyleSub=headStyleSub;
				p.headStyle=itTem.getItemTemplate().idPart;*/
				p.subLuong(sumPrice);
				p.calculateAttrib(false);
				p.doSetInfoIdPart();
				p.sendMessage(MessageCreator.DeleteItem(null, p));
				p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
				p.sendMessage(MessageCreator.createCharWearingMessage(p));
				p.sendCharInfo2AllMap();
				p.sendMessage(MessageCreator.createServerNotifyWhite("Đổi tóc thành công."));
				return;
			}
			if(itTem==null){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC model 22333444 ");
				return;
			}
			if(itTem.isItemClan()){
//				if(p.idClan==-1){
//					p.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm chỉ dành cho người chơi có tham gia bang hội."));
//					return;
//				}
			}
			if (itTem.getItemTemplate().gender != 2
					&& itTem.getItemTemplate().gender != p.gender) {
				p.sendMessage(MessageCreator
						.createServerNotifyWhite("Vật phẩm chỉ dùng cho nhân vật "
								+ Char.NAME_GENDER[itTem.getItemTemplate().gender]));
				return;
			}
			Item it = new Item(itTem.getItemTemplate());
			int quan=itTem.quantity;
			it.lock=itTem.lock;
			if(!itTem.canSell())
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC model 44 ");
				return;
			}
			long sumPrice = itTem.getPriceSell();
			if(itTem.getMoneyType()==MONEY_XU &&p.getxu()<sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC model 66  TONG XU: "+p.getxu()+".. TONG ITEM MUA "+sumPrice);
				return;
			}
			
			if(itTem.getMoneyType()== MONEY_LUONG &&p.getLuong()<sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC model 77 ");
				return;
			}
			
			boolean isFullInven = p.isFullInventory(it.getIdTemplate());
			
			if(isFullInven)
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
				Cout.Debug("KHONG MUA DUOC model 88 ");
				return;
			}
			boolean isItem = it.isItem();
			boolean isPotion = it.isPotion();
			boolean isMaterial = it.isMaterial();
			Item itPotionMa = null;
			if(isPotion||it.isItemGoup())
			{
				long slconlai = p.cantByPoition((short)it.getIdTemplate(), quan,itTem.isItemShopGoi(),it.getLock());
				if(slconlai!=0){
					if(slconlai==-1){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY));
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY, ""));
						return;
					}
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name , ""));
					return;
				}
				
				itPotionMa = (Item)(p.doBuyPotionMaterial((short)it.getIdTemplate(), quan,it.lock));
				if(it.isItemQuest()){
					if(!p.checkFinishQuest(itTem.getIdTemplate(),false,0,false,false,false)){
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_BUY_MORE, ""));
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANT_BUY_MORE));
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_BUY_MORE, ""));
						return;
					}
				}
			}else if(isMaterial)
			{
				long slconlai = p.cantByMaterial(it.getIdTemplate(), quan,it.getLock());
				if(slconlai!=0){
					if(slconlai==-1){
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY, ""));
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY));
						return;
					}
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name , ""));
					return;
				}
				itPotionMa = (Item)(p.doBuyPotionMaterial((short)it.getIdTemplate(), quan,it.getLock()));
			}
			String Log = "";
			if(itPotionMa==null)
			{
				short indexItem = p.getIndexInInventory();
				if(indexItem==-1)
				{
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					return;
				}
				it.id = (short) indexItem;
				it.quantity=itTem.quantity;
				it.doCreateDateItem();
//				p.allItem[Char.PLACE_INVENTORY][indexItem] = it;
				p.doAddItemToInvenory(it);
//				Actor.addInventory(p, it);
				Cout.Debug("Mua thanh cong item "+ it.getName()+".. "+indexItem);
			}
			
			if(itTem.getMoneyType()== MONEY_XU)
			{
				Log+="Tien xu truoc khi mua "+ p.getxu();
//				p.xu-= sumPrice;
				p.subXu(sumPrice);
			}else{
				Log+="Tien Luong truoc khi mua "+ p.getLuong();
//				p.luong-= sumPrice;
				p.subLuong((int)sumPrice);
			}
			Log+=" Tien sau khi mua "+(itTem.getMoneyType()== MONEY_XU?p.getxu():p.getLuong());
			Actor.updateInventory(p);
			Cout.Debug("Da mua thanh cong "+quan+" "+ it.getName()+". Voi gia: "+ itTem.getPriceSell()+" "+(itTem.getMoneyType()==MONEY_XU?"Xu":"Luong"));
//			p.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MUA+" "+it.getName(), ""));
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_MUA+" "+it.getName()));
			Database.instance.saveAllLog("", p.getName(), "Đã mua "+ it.getName()+"_"+it.getInfoSave() + " giá "+  itTem.getPriceSell()+". "+(itTem.getMoneyType()==0?" Xu ":"Luong")+". "+Log , "buyItemshopModel");
			
		} catch (Exception e) {
		}
	}
	public void doBuyItemModel(Char p,Message msg){
		try {
			if(!p.isOpenRuong()){
				return;
			}
			int id=msg.dis.readShort();
			if(p.getSlotInventory()<1){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
				return;
			}
			Item itTem = null;
			if(p.map.mapId==0)
				itTem= allItemNpcShopThoiTrang.get(id);
			else {
				itTem= ALL_ITEM_HAIR.get(p.classID).get(id);
				int sumPrice = itTem.getPriceSell();
				boolean isBoughHair=false;
				if(isBoughHair=p.checkHairBuy(itTem.getItemTemplate().idPart)){
//					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_SO_HUU_TOC));
					sumPrice=0;
//					return;
				}
				if(itTem.getMoneyType()== MONEY_LUONG &&p.getLuong()<sumPrice){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
					return;
				}
				ItemOption op=itTem.getOption(NameOptionItem.TANG_ST_QUAI_PC);
				byte headStyleSub=-1;
				if(op!=null){
					headStyleSub=1;
				}else {
					op=itTem.getOption(NameOptionItem.TANG_SAT_THUONG_PC);
					if(op!=null){
						headStyleSub=2;
					}
				}
				if(p.headStyle==itTem.getItemTemplate().idPart&&p.headStyleSub==headStyleSub){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_SO_HUU_TOC));
					return;
				}
				if(itTem.getItemTemplate().isTocMoi()){
					p.headStyleEvent=itTem.getItemTemplate().idPart;
					if(!isBoughHair){
						p.list_hair_buy+=p.headStyle+",";
						p.h_hair_buy.put(itTem.getItemTemplate().idPart, itTem.getItemTemplate().idPart+"");
					}
				}else{
					p.headStyleSub=headStyleSub;
					p.headStyle=itTem.getItemTemplate().idPart;
					if(!isBoughHair){
						p.list_hair_buy+=p.headStyle+",";
						p.h_hair_buy.put(itTem.getItemTemplate().idPart, itTem.getItemTemplate().idPart+"");
					}
				}
				
				p.subLuong(sumPrice);
				p.calculateAttrib(false);
				p.doSetInfoIdPart();
				p.sendMessage(MessageCreator.DeleteItem(null, p));
				p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
				p.sendMessage(MessageCreator.createCharWearingMessage(p));
				p.sendCharInfo2AllMap();
				p.sendMessage(MessageCreator.createServerNotifyWhite("Đổi tóc thành công."));
				return;
			}
			
			if(itTem==null){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC model 22333444 ");
				return;
			}
			if(itTem.isItemClan()){
//				if(p.idClan==-1){
//					p.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm chỉ dành cho người chơi có tham gia bang hội."));
//					return;
//				}
			}
			if (itTem.getItemTemplate().gender != 2
					&& itTem.getItemTemplate().gender != p.gender) {
				p.sendMessage(MessageCreator
						.createServerNotifyWhite("Vật phẩm chỉ dùng cho nhân vật "
								+ Char.NAME_GENDER[itTem.getItemTemplate().gender]));
				return;
			}
			
			
			
			
			Item it = new Item(itTem.getItemTemplate());
			int quan=itTem.quantity;
			it.lock=itTem.lock;
			if(!itTem.canSell())
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC model 44 ");
				return;
			}
			long sumPrice = itTem.getPriceSell();
			if(itTem.getMoneyType()==MONEY_XU &&p.getxu()<sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC model 66  TONG XU: "+p.getxu()+".. TONG ITEM MUA "+sumPrice);
				return;
			}
			
			if(itTem.getMoneyType()== MONEY_LUONG &&p.getLuong()<sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC model 77 ");
				return;
			}
			
			boolean isFullInven = p.isFullInventory(it.getIdTemplate());
			
			if(isFullInven)
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
				Cout.Debug("KHONG MUA DUOC model 88 ");
				return;
			}
			if(true){
				p.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_BUY_ITEM_MODEL+id, MessageCreator.OK_BUY_ITEM_MODEL+id, "Bạn có muốn mua "+it.getName()+" không?"));
				return;
			}
			
			boolean isItem = it.isItem();
			boolean isPotion = it.isPotion();
			boolean isMaterial = it.isMaterial();
			Item itPotionMa = null;
			if(isPotion||it.isItemGoup())
			{
				long slconlai = p.cantByPoition((short)it.getIdTemplate(), quan,itTem.isItemShopGoi(),it.getLock());
				if(slconlai!=0){
					if(slconlai==-1){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY));
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY, ""));
						return;
					}
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name , ""));
					return;
				}
				
				itPotionMa = (Item)(p.doBuyPotionMaterial((short)it.getIdTemplate(), quan,it.lock));
				if(it.isItemQuest()){
					if(!p.checkFinishQuest(itTem.getIdTemplate(),false,0,false,false,false)){
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_BUY_MORE, ""));
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANT_BUY_MORE));
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_BUY_MORE, ""));
						return;
					}
				}
			}else if(isMaterial)
			{
				long slconlai = p.cantByMaterial(it.getIdTemplate(), quan,it.getLock());
				if(slconlai!=0){
					if(slconlai==-1){
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY, ""));
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY));
						return;
					}
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name , ""));
					return;
				}
				itPotionMa = (Item)(p.doBuyPotionMaterial((short)it.getIdTemplate(), quan,it.getLock()));
			}
			String Log = "";
			if(itPotionMa==null)
			{
				short indexItem = p.getIndexInInventory();
				if(indexItem==-1)
				{
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					return;
				}
				it.id = (short) indexItem;
				it.quantity=itTem.quantity;
				it.doCreateDateItem();
				p.doAddItemToInvenory(it);
//				p.allItem[Char.PLACE_INVENTORY][indexItem] = it;
//				Actor.addInventory(p, it);
				Cout.Debug("Mua thanh cong item "+ it.getName()+".. "+indexItem);
			}
			
			if(itTem.getMoneyType()== MONEY_XU)
			{
				Log+="Tien xu truoc khi mua "+ p.getxu();
//				p.xu-= sumPrice;
				p.subXu(sumPrice);
			}else{
				Log+="Tien Luong truoc khi mua "+ p.getLuong();
//				p.luong-= sumPrice;
				p.subLuong((int)sumPrice);
			}
			Log+=" Tien sau khi mua "+(itTem.getMoneyType()== MONEY_XU?p.getxu():p.getLuong());
			Actor.updateInventory(p);
			Cout.Debug("Da mua thanh cong "+quan+" "+ it.getName()+". Voi gia: "+ itTem.getPriceSell()+" "+(itTem.getMoneyType()==MONEY_XU?"Xu":"Luong"));
//			p.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MUA+" "+it.getName(), ""));
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_MUA+" "+it.getName()));
			Database.instance.saveAllLog("", p.getName(), "Đã mua "+ it.getName()+"_"+it.getInfoSave() + " giá "+  itTem.getPriceSell()+". "+(itTem.getMoneyType()==0?" Xu ":"Luong")+". "+Log , "buyItemshopModel");
			
		} catch (Exception e) {
		}
	}
	public static boolean isOpenSellBlackFriday(){
		if(Char.isEventBlackFriday()){
			Calendar cl = Calendar.getInstance();
			int iHour = cl.get(Calendar.HOUR_OF_DAY);
			if(iHour>=19&&iHour<20){
				return true;
			}
		}
		return false;
	}
	public void doBuyItemNpc(Char p, int idNpc, int idItem, int catItem, int quan )
	{
		try {
			if(!p.isOpenRuong()){
				return;
			}
			Item it = null;
			Message msg = null;
			String Log = "";
			Vector<Item> allItem = getAllItemNpcByID(p,idNpc);
//			System.out.println("MUA ITEM "+idItem+" >> NPC "+idNpc);
			if(allItem==null||allItem.size()==0&&idNpc!=RequestNPCInfoHandler.NPC_TIEU_LIEN&&idNpc!=RequestNPCInfoHandler.NPC_THU_KHO&&idNpc!=RequestNPCInfoHandler.SELECT_ICON_CLAN
					&&idNpc!=RequestNPCInfoHandler.NPC_THU_KHO_BANG&&idNpc!=RequestNPCInfoHandler.NPC_DUOC_VUONG&&idNpc!=RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2&&idNpc!=RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3
					&&idNpc!=RequestNPCInfoHandler.NPC_TOP&&idNpc!=RequestNPCInfoHandler.NPC_DANH_HIEU)
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC 11 ");
				return;
			}
			if(idNpc == RequestNPCInfoHandler.NPC_TAM_HAO){
				if(!isOpenSellBlackFriday()){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Gian hàng chỉ mở bán từ 19h-20h."));
					return;
				}
			}
			if(idNpc == RequestNPCInfoHandler.NPC_DUOC_VUONG){
				Clan cl = p.getClan();
				if(cl== null)
					return;
			}
			if(idNpc == RequestNPCInfoHandler.NPC_TOP){
				if(idItem<0||idItem>p.allItem[Char.PLACE_CHEST_PK].length-1||p.allItem[Char.PLACE_CHEST_PK][idItem]==null){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
					return;
				}
				it = (Item) p.allItem[Char.PLACE_CHEST_PK][idItem];
				if(it == null)
					return;
				if(it.lock == 1){
					String menu[] = {"Mở rương","Mở ngay"};
					p.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_ITEM_CHEST_PK+idItem, 0,"",-1,new short[menu.length],0));
				}else{
					if(it.getOption(NameOptionItem.TIME_MO_RUONG)!=null && it.getColorItem() != Item.COLOR_GREEN){
						p.sendMessage(MessageCreator.createServerNotifyWhite("Đang trong thời gian mở rương"));
						int moneyMo = 0;
						ItemOption op = it.getOption(NameOptionItem.TIME_MO_RUONG);
						if(op!=null){
							moneyMo = op.getValue()/60;
						}else{
							moneyMo = Item.timeChestPK[it.getColorItem()]/60;
						}
						if(moneyMo == 0)
							moneyMo = 1;
						moneyMo*=2;
						p.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.ID_ITEM_CHEST_PK+idItem, MessageCreator.OK_CONFIRM_MO_RUONG_NGAY,Text.MO_RUONG_NGAY.replace("#",""+ moneyMo)));
						return;
					}
					ItemOption op = it.getOption(NameOptionItem.SO_VAN_THANG);
					if(op!=null){
						if(op.getValue()<100){
							p.sendMessage(MessageCreator.createServerNotifyWhite("Chưa đủ số trận thắng"));
							return;
						}
					}
					if(p.openRuongThachDau(it)){
						p.allItem[Char.PLACE_CHEST_PK][idItem] = null;
						if(idItem==4)
							p.setCrowChestPk(0);
						p.sendMessage(MessageCreator.createMsgNpcShop(idNpc, Text.CHEST, new Vector[]{p.getAllChestPk()}, false, Actor.CAT_NPC,false,p.getSession().isVersion280()));
					}
				}
				return;
			}
			if(idNpc == RequestNPCInfoHandler.NPC_THU_KHO_BANG){
				Clan cl = p.getClan();
				if(cl != null){	
					it = (Item) p.getClan().inventory[idItem];
					if(it == null)
						return;
					String menu[] = null;
					if(p.chucvu_clan == Clan.BANG_CHU){
						if(it.isNguyenLieuBang() || it.isManhBanDo())
							menu = new String[]{Text.VUT};
						else if(it.isPBChuaGiamDinh())
							menu = new String[]{Text.VUT,Text.GIAM_DINH};
						else if(it.isTienDan()||it.isClanBookSkill())
							menu = new String[]{Text.VUT,Text.SU_DUNG};
						else{
							if(it.getOption(NameOptionItem.TIME_VUT)==null)
								menu = new String[]{Text.VUT,Text.LUYEN_HOA,Text.TAKE_PB};
							else menu = new String[]{"Hủy vứt",Text.LUYEN_HOA,Text.TAKE_PB};
						}
					}else{
						if(it.isTienDan()){
							if(p.chucvu_clan == Clan.PHO_BANG_CHU){
								menu = new String[]{Text.SU_DUNG};
							}
						}else
						if(it.isPhapBao())
							menu = new String[]{Text.TAKE_PB};
					}
					if(menu!=null)
						p.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.KHO_BANG+idItem, 1,"",idNpc,new short[menu.length],0));
				}
				return;
			}
			if(idNpc==RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG){
				Clan cl=p.getClan();
				if(cl!=null){
					if(p.allItem[Char.PLACE_INVENTORY][idItem]!=null&&p.allItem[Char.PLACE_INVENTORY][idItem].isItemGopBang()){
						if(cl.addItemClan(p.allItem[Char.PLACE_INVENTORY][idItem])){
							Clan_Donate_Info dn = new Clan_Donate_Info(p.charDBID,(short) p.allItem[Char.PLACE_INVENTORY][idItem].getIdTemplate(), 
									(short)p.allItem[Char.PLACE_INVENTORY][idItem].getQuantity(),System.currentTimeMillis());
							cl.addDonateInfo(dn);
							CharInfo ci = TopInfo.ALL_CHAR.get(p.charDBID);
							if(ci!=null){
								ci.addItemDonate(dn.getIdTemplate(),dn.getQuantity());
							}
							p.sendMessage(MessageCreator.DeleteItem(p.allItem[Char.PLACE_INVENTORY][idItem], p));
							Database.instance.saveAllLog("", p.getName(), " quyen gop "+ p.allItem[Char.PLACE_INVENTORY][idItem].getName()+"_"+p.allItem[Char.PLACE_INVENTORY][idItem].getInfoSave() + " so luong "+  p.allItem[Char.PLACE_INVENTORY][idItem].getQuantity() , "quyengop");
							p.deleteItem(p.allItem[Char.PLACE_INVENTORY][idItem]);
							p.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG,Text.RUONG_DO, new Vector[]{p.getAllItemQuyenGopBang()}, false, Actor.CAT_NPC,false,p.getSession().isVersion280()));
							Database.instance.save_Clan(cl);
						}
					}
				}
//				p.sendMessage(MessageCreator.createServerAlertMessage("quyen gop bang", ""));
				return;
			}
			
//			System.out.println("MUA ITEM CUA NPC: "+idNpc);
//			System.out.println("ID NPC MUA: "+idNpc);
			if(!p.map.isMapLang()&&idNpc!=-126&&idNpc!=RequestNPCInfoHandler.SELECT_ICON_CLAN&&idNpc!=RequestNPCInfoHandler.NPC_DUOC_VUONG&&
					idNpc!=RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2&&idNpc!=RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3&&
					idNpc!=RequestNPCInfoHandler.NPC_TIEU_LIEN)
				return;
			if(idNpc==RequestNPCInfoHandler.NPC_TIEU_LIEN){
				if(p.countLatHinh>=3){
					p.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_CHOI_TIEP_LAT_HINH, MessageCreator.OK_CONFIRM_CHOI_TIEP_LAT_HINH, "Hết lượt. Bạn có muốn tiếp tục không?"));
					return;
				}
				if(p.itemLatHinh[idItem].isOpen()){
					return;
				}else {
					p.doLatHinh(idItem);
					p.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TIEU_LIEN, "Thử vận may", new Vector[]{p.getItemLatHinh()}, false, Actor.CAT_NPC,false,p.getSession().isVersion280()));
				}
				return;
			}
			if(idNpc==RequestNPCInfoHandler.NPC_THU_KHO){
				if(p.isSellingItem()){
					p.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_THUC_HIEN_KHI_DANG_MO_GIAN_HANG, ""));
					return;
				}
				if(idItem<0||idItem>p.allItem[Char.PLACE_BAG].length-1||p.allItem[Char.PLACE_BAG][idItem]==null){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
					return;
				}
				if(p.allItem[Char.PLACE_BAG][idItem].isItemGoup()){
					p.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.TRADE+idItem, 2, new String[]{Text.SO_LUONG}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, "Lấy ra", "Lấy ra", "Nhập số lượng muốn lấy."));
				}else{
					if(p.allItem[Char.PLACE_BAG][idItem].isPotion()||p.allItem[Char.PLACE_BAG][idItem].isItemGoup()){
						Actor itt=p.getItemInInventoryByIDTemplate(p.allItem[Char.PLACE_BAG][idItem].getItemTemplate().idTemplate,p.allItem[Char.PLACE_BAG][idItem].getLock());
						if(itt!=null&&(itt.getQuantity()+p.allItem[Char.PLACE_BAG][idItem].getQuantity()>p.allItem[Char.PLACE_BAG][idItem].getMaxQuantity())){
							p.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_DA_CO_QUA_NHIEU));
							return;
						}
					}
					// kiem tra xem co the add them duoc nua hay khong
					if(!p.addPotionMaterial((Item)p.allItem[Char.PLACE_BAG][idItem])){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					}else{
						Database.instance.saveOrtherLog("", p.charname, "lay item ruong: "+p.allItem[Char.PLACE_BAG][idItem].getName()+" > "+p.allItem[Char.PLACE_BAG][idItem].getInfoSave(), "outbag");
						p.deleteItemBag(idItem);
						p.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_THU_KHO,Text.RUONG_DO, new Vector[]{p.getAllItemBag()}, false, Actor.CAT_NPC,false,p.getSession().isVersion280()));
					}
				}
				return;
			}
			if(idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2){
				if(p.isSellingItem()){
					p.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_THUC_HIEN_KHI_DANG_MO_GIAN_HANG, ""));
					return;
				}
				if(idItem<0||idItem>p.allItem[Char.PLACE_INVENTORY2].length-1||p.allItem[Char.PLACE_INVENTORY2][idItem]==null){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
					return;
				}
				if(p.allItem[Char.PLACE_INVENTORY2][idItem].isItemGoup()){
					p.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2+idItem, 0, new String[]{Text.SO_LUONG}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, "Lấy ra", "Lấy ra", "Nhập số lượng muốn lấy."));
				}else{
					if(p.allItem[Char.PLACE_INVENTORY2][idItem].isPotion()||p.allItem[Char.PLACE_INVENTORY2][idItem].isItemGoup()){
						Actor itt=p.getItemInInventoryByIDTemplate(p.allItem[Char.PLACE_INVENTORY2][idItem].getItemTemplate().idTemplate,p.allItem[Char.PLACE_INVENTORY2][idItem].getLock());
						if(itt!=null&&(itt.getQuantity()+p.allItem[Char.PLACE_INVENTORY2][idItem].getQuantity()>32000)){
							p.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_DA_CO_QUA_NHIEU));
							return;
						}
					}
					// kiem tra xem co the add them duoc nua hay khong
					if(!p.addPotionMaterialFromTuido((Item)p.allItem[Char.PLACE_INVENTORY2][idItem])){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					}else{
						Database.instance.saveOrtherLog("", p.charname, " lay item tu tui do: "+p.allItem[Char.PLACE_INVENTORY2][idItem].getPosInvent()+"_"+p.allItem[Char.PLACE_INVENTORY2][idItem].getName()+" > "+p.allItem[Char.PLACE_INVENTORY2][idItem].getInfoSave(), "outtuido");
						p.deleteItemTuido1(idItem);
						p.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2,Text.TUI_DO+" 1", new Vector[]{p.getAllItemTuiDo(0)}, true, Actor.CAT_NPC,false,p.getSession().isVersion280()));
					}
				}
				return;
			}
			if(idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3){
				if(p.isSellingItem()){
					p.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_THUC_HIEN_KHI_DANG_MO_GIAN_HANG, ""));
					return;
				}
				if(idItem<0||idItem>p.allItem[Char.PLACE_INVENTORY3].length-1||p.allItem[Char.PLACE_INVENTORY3][idItem]==null){
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
					return;
				}
				if(p.allItem[Char.PLACE_INVENTORY3][idItem].isItemGoup()){
					p.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3+idItem, 0, new String[]{Text.SO_LUONG}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, "Lấy ra", "Lấy ra", "Nhập số lượng muốn lấy."));
				}else{
					if(p.allItem[Char.PLACE_INVENTORY3][idItem].isPotion()||p.allItem[Char.PLACE_INVENTORY3][idItem].isItemGoup()){
						Actor itt=p.getItemInInventoryByIDTemplate(p.allItem[Char.PLACE_INVENTORY3][idItem].getItemTemplate().idTemplate,p.allItem[Char.PLACE_INVENTORY3][idItem].getLock());
						if(itt!=null&&(itt.getQuantity()+p.allItem[Char.PLACE_INVENTORY3][idItem].getQuantity()>32000)){
							p.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_DA_CO_QUA_NHIEU));
							return;
						}
					}
					// kiem tra xem co the add them duoc nua hay khong
					if(!p.addPotionMaterialFromTuido((Item)p.allItem[Char.PLACE_INVENTORY3][idItem])){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					}else{
						Database.instance.saveOrtherLog("", p.charname, " lay item tu tui do: "+p.allItem[Char.PLACE_INVENTORY3][idItem].getPosInvent()+"_"+p.allItem[Char.PLACE_INVENTORY3][idItem].getName()+" > "+p.allItem[Char.PLACE_INVENTORY3][idItem].getInfoSave(), "outtuido");
						p.deleteItemTuido2(idItem);
						p.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3,Text.TUI_DO+" 2", new Vector[]{p.getAllItemTuiDo(1)}, true, Actor.CAT_NPC,false,p.getSession().isVersion280()));
					}
				}
				return;
			}
			
			if(idNpc==RequestNPCInfoHandler.NPC_IN_INVENTORY||isNpcCharSell(idNpc)){// minh lay item xuong ko ban nua
//				System.out.println("VAO DAY "+isNpcCharSell(idNpc));
				if(p.getisBot()>-1){
					if(idItem<0||idItem>p.allItem[Char.PLACE_SELL].length-1||p.allItem[Char.PLACE_SELL][idItem]==null){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_TIM_THAY_VAT_PHAM));
						return;
					}
					if(!p.addPotionMaterial((Item)p.allItem[Char.PLACE_SELL][idItem])){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					}else{
						p.allItem[Char.PLACE_SELL][idItem].setNameChar("");
						p.allItem[Char.PLACE_SELL][idItem].setPriceSellChar(-1);
						Database.instance.saveOrtherLog("", p.charname, "lay item tu shop xuong: "+p.allItem[Char.PLACE_SELL][idItem].getName()+" > "+p.allItem[Char.PLACE_SELL][idItem].getInfoSave(), "dropsell");
						p.deleteItemSell(idItem);
						p.sendAllItemSell2Me();
					}
					return;
				}else if(isNpcCharSell(idNpc)){// nguoi khac mua
//					System.out.println("MUA ITEM : "+idItem);
					CharSell c=ALL_CHAR_BAN_HANG.get((short)idNpc);
					Char pp=null;
					if(c!=null){
						pp=CharManager.instance.getCharByCharDbID(c.charDbid);
					}
					if(pp==null){
						p.sendMessage(MessageCreator.createServerNotifyWhite("Không tìm thấy người bán."));
						if(c!=null){
							ALL_CHAR_BAN_HANG.remove((short)idNpc);
							RequestNPCInfoHandler.putIdPlayerBanHang((short)idNpc);
						}
						// huy luon char ban hang
						return;
					}
					if(!p.map.equals(pp.map)||p.region!=pp.region){// ko cho mua khac map va khac khu
						p.sendMessage(MessageCreator.createServerNotifyWhite("Không the mua khi ko cung khu."));
						return;
					}
					Item itTem =(Item)pp.allItem[Char.PLACE_SELL][idItem];
					
					if(itTem==null){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
						p.sendMessage(MessageCreator.createMsgNpcShop(idNpc, pp.getName(), new Vector[]{pp.getAllItemCharSell()}, false, Actor.CAT_NPC, false,p.getSession().isVersion280()));
						Cout.Debug("KHONG MUA DUOC 22333444 ");
						return;
					}
					if(p.getxu()<itTem.getPriceSell()){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
						return;
					}
					
					boolean isFullInven = p.isFullInventory(itTem.getIdTemplate());
					if(isFullInven)
					{
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					
					if(!itTem.password.equals("")&&!itTem.password.equals(p.charname)){
						p.sendMessage(MessageCreator.createServerNotifyWhite("Không thể mua vật phẩm được bán riêng cho người khác"));
						return;
					}
					
					long price=itTem.getPriceSell();
					Log+="Tien xu truoc khi mua "+ p.getxu();
//					p.xu-= price;
					p.subXu(price);
					p.checkFinishQuestAnMay(QuestTemplate.TYPE_BAN_HANG, 0, 0, 0);
					// 
					pp.addXu(price-price/10);
					pp.deleteItemSell(idItem);
					pp.sendAllItemSell2Me();
					pp.sendMessage(MessageCreator.DeleteItem(null, pp));
					
					p.addItemInventory(itTem);
					p.sendMessage(MessageCreator.DeleteItem(null, p));
					
					p.sendMessage(MessageCreator.createMsgNpcShop(idNpc, pp.getName(), new Vector[]{pp.getAllItemCharSell()}, false, Actor.CAT_NPC, false,p.getSession().isVersion280()));
					Database.instance.saveChar(pp, false);
					Log+=" Tien sau khi mua "+p.getxu();
					Actor.updateInventory(p);
					Cout.Debug("Da mua thanh cong "+quan+" "+ itTem.getName()+". Voi gia: "+ itTem.getPriceSell()+" "+("Xu"));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MUA+" "+it.getName(), ""));
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_MUA+" "+itTem.getName()));
//					Database.instance.saveAllLog("", p.getName(), "Đã mua "+ itTem.getName()+"_"+itTem.getInfoSave() + " giá "+  price+". "+" Xu "+". "+Log+" từ "+pp.charname , "buyItemchar");
					Database.instance.saveLogSell(pp.charname, p.getName(),  "Đã mua "+ itTem.getName()+"_"+itTem.getInfoSave() + " giá "+  price+". "+" Xu "+". "+Log+" từ "+pp.charname, "buyItemchar");
					
					pp.sendMessage(MessageCreator.createServerNotifyWhite(p.charname+" đã mua "+itTem.getName()));
					return;
				}
			}
			if(idNpc==RequestNPCInfoHandler.NPC_DANH_HIEU){
				if(idItem<allItem.size()){
					Item itTem=allItem.get(idItem);
					if(itTem==null){
//						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
//						p.sendMessage(MessageCreator.createMsgNpcShopGetBack(RequestNPCInfoHandler.NPC_BAN_DO_CU, Text.DO_DA_BAN, new Vector[]{p.getAllItemGetBack()}, false, Actor.CAT_NPC, false,p.getSession().isVersion280()));
						return;
					}
//					
					p.doDelDanhHieu();
					p.idDanhHieu=itTem.idDanhHieu;
					p.doSetDanhHieu2Client(false);
					p.sendMessage(MessageCreator.createServerNotifyWhite("Đã chuyển qua danh hiệu "+itTem.getNameDanhHieu()));
					
				}
				return;
			}
			if(idNpc==RequestNPCInfoHandler.NPC_BAN_DO_CU){
//				if(true)
//					return;
				if(idItem<allItem.size()){
					Item itTem=allItem.get(idItem);
					if(itTem==null){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
						p.sendMessage(MessageCreator.createMsgNpcShopGetBack(RequestNPCInfoHandler.NPC_BAN_DO_CU, Text.DO_DA_BAN, new Vector[]{p.getAllItemGetBack()}, false, Actor.CAT_NPC, false,p.getSession().isVersion280()));
						return;
					}
					if(p.getxu()<itTem.getPriceGetBack()){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
						return;
					}
					
					boolean isFullInven = (p.getSlotInventory()==0);
					if(isFullInven)
					{
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					long price=itTem.getPriceGetBack();
					Log+="Tien xu truoc khi mua "+ p.getxu();
					p.allItemGetBack.remove(idItem);
					p.subXu(price);
					p.addItemInventory(itTem);
					p.sendMessage(MessageCreator.createMsgNpcShopGetBack(RequestNPCInfoHandler.NPC_BAN_DO_CU, Text.DO_DA_BAN, new Vector[]{p.getAllItemGetBack()}, false, Actor.CAT_NPC, false,p.getSession().isVersion280()));
					Database.instance.saveChar(p, false);
					Log+=" Tien sau khi mua "+p.getxu();
					Actor.updateInventory(p);
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_MUA+" "+itTem.getName()));
					Database.instance.saveAllLog("", p.charname, "mua lai "+itTem.getName()+" > "+itTem.getInfoSave()+" voi gia "+itTem.getPriceGetBack(), "mualai");
					
				}
				return;
			}
			if(idNpc==RequestNPCInfoHandler.SELECT_ICON_CLAN){
//				player.tempClanname = clan_name;
//				player.tempInitClanname = init_clan_name;
				if(p.tempClanname==null||p.tempInitClanname==null||p.tempClanname.equals("")||p.tempInitClanname.equals("")||p.idClan>-1){
					
					return;
				}
				ItemIconClan iticon=(ItemIconClan)ItemIconClan.ALL_ITEM_ICON.get(idItem);
				p.tempIdIconClan=(short)(iticon.idicon-2000);
				p.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_CREATE_CLAN,MessageCreator.OK_CONFIRM_CREATE_CLAN,Text.INFO_CONFIRM_CLAN+" "+p.tempClanname+" "+Text.INIT_CLAN_NAME+" "+p.tempInitClanname+" ?"));
				
				return;
			}
			if(idNpc == RequestNPCInfoHandler.NPC_SELECT_ITEM_LB){
				p.ItemRefine = (Item) p.allItem[Char.PLACE_INVENTORY][idItem];
				p.sendMessage(MessageCreator.createServerNotifyWhite("Đã chọn t.bị tinh luyện"));
//				p.sendItemLucBaoUpgrade(p.ItemRefine);
				return;
			}
			if(idItem<0||idItem>allItem.size()-1){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC 22 ");
				return;
			}
			
			Item itTem = allItem.get(idItem);
			if(itTem==null){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC 22333444 ");
				return;
			}
			if(idNpc == RequestNPCInfoHandler.NPC_TAM_HAO){
				if(isOpenSellBlackFriday()){
					if(itTem.isAoDuongQua()||itTem.isAoTieuLongNu()){
						CharInfo c=p.getCharInfo();
						if(c==null||c.isBuyThanDieu){
							p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
							return;
						}
					}
				}
			}
			if(itTem.isItemClan()){
//				if(p.idClan==-1){
//					p.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm chỉ dành cho người chơi có tham gia bang hội."));
//					return;
//				}
			}
			if(itTem.isTuiHanhTrang()){
				if(p.total_invent2>0/*&&p.total_invent2<80*/){
//					p.sendMessage(MessageCreator.createServerNotifyWhite("Không thể mua thêm khi túi hành trang đã mua chưa mở hết các ô trống."));
					p.sendMessage(MessageCreator.createServerNotifyWhite("Hiện tại bạ chỉ có thể sở hữu 1 túi hành trang."));
					return;
				}
				/*if(p.total_invent2>0&&p.total_invent3>0){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ có thể mua tối đa 2 túi hành trang."));
					return;
				}*/
			}
			if(itTem.isHoLo()){
				if(p.total_invent3>0/*&&p.total_invent2<80*/){
//					p.sendMessage(MessageCreator.createServerNotifyWhite("Không thể mua thêm khi túi hành trang đã mua chưa mở hết các ô trống."));
					p.sendMessage(MessageCreator.createServerNotifyWhite("Hiện tại bạn chỉ có thể sở hữu 1 bình hồ lô."));
					return;
				}
				/*if(p.total_invent2>0&&p.total_invent3>0){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ có thể mua tối đa 2 túi hành trang."));
					return;
				}*/
			}
			if(itTem.isBanDoKhoBau()||itTem.isManhBanDoKhoBau()){
				if(!isOpenEventVuotaiHangDong()){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm chỉ bán khi hoạt động Truy tìm kho báu được mở."));
					return;
				}
			}
			if(itTem.isTheThemLuotVanTieu()&&p.buyTheVantieu>=3){
				p.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_MUA_THEM, ""));
				return;
			}
			it = new Item(itTem.getItemTemplate());
			quan=itTem.quantity;
			if(it.isManhBanDoKhoBau3()||it.isBanDoKhoBau()/*||it.isMagicKey()*/){
				it.lock=1;
			}else
				it.lock=itTem.lock;
			if(idNpc == RequestNPCInfoHandler.NPC_ONG_GIA_NOEL){
				if(EventNoel2019.isEventNoel()){
					if(it.isAoDuongQua()||it.isAoTieuLongNu()){
						CharInfo c=p.getCharInfo();
						if(c!=null){
							c.isBuyThanDieu=true;
						}
//						it.setSoLanMoKhoaItem();
						it.allOptionItem.remove(NameOptionItem.HET_HAN);
					}
//					System.out.println("vao day ne "+it.isTuiQuaGiangSinhAmAp()+" >> "+it.isHopQuaGiangSinhVuiVe()+" "+p.nBanhDay);
					if(	p.nBanhDay==1&&!it.isHopQuaGiangSinhVuiVe()&&!it.isTuiQuaGiangSinhAmAp()){// doi qua
//						System.out.println("set khoa cho nay");
						it.lock=1;
					}
				}
			}
			if((it.isTieuTuyetLong()||it.isCuuViHo())&&!Char.isEvent83()){
				p.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm chỉ bán trong 3 ngày 8,9,10 tháng 3", ""));
				return;
			}
//			if(it.isNglGhepPhiPhong() || it.isNglNangCapPhiPhong())
//				it.lock = 1;
			if(!itTem.canSell())
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC 44 ");
				return;
			}
			if(itTem.isItem2011() && !isDate2011()){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC 44 ");
				return;
			}
			long sumPrice = itTem.getPriceSell();
			ItemOption opGiaxu=itTem.getOption(NameOptionItem.GIA_XU_BAN);
			if((itTem.getMoneyType()==MONEY_XU) &&p.getxu()<sumPrice||(opGiaxu!=null&&p.getxu()<opGiaxu.getValue())){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC 66  TONG XU: "+p.getxu()+".. TONG ITEM MUA "+sumPrice);
				return;
			}
			
			if(itTem.getMoneyType()== MONEY_LUONG &&p.getLuong()<sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC 77 ");
				return;
			}
			
			if(itTem.getMoneyType() == MONEY_DIEM_HD && p.hoatluc<sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC 99 ");
				return;
			}
			
			if(itTem.getMoneyType() == MONEY_DIEM_GIANG_SINH && p.pointNoel < sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC 01 ");
				return;
			}
			if(!itTem.isCheckEnoughMaterialBuy(p)){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_ENOUGHT_MATERIAL));
				return;
			}
			if(itTem.getMoneyType() == MONEY_LUONG_LOCK && p.getLuongLock() < sumPrice){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
				Cout.Debug("KHONG MUA DUOC 01 ");
				return;
			}
			boolean isFullInven = p.isFullInventory(it.getIdTemplate());
			
			if(isFullInven)
			{
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
				Cout.Debug("KHONG MUA DUOC 88 ");
				return;
			}
			boolean isItem = it.isItem();
			boolean isPotion = it.isPotion();
			boolean isMaterial = it.isMaterial();
			Item itPotionMa = null;
			if(isPotion||it.isItemGoup())
			{
				long slconlai = p.cantByPoition((short)it.getIdTemplate(), quan,itTem.isItemShopGoi(),it.getLock());
				if(slconlai!=0){
					if(slconlai==-1){
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY));
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY, ""));
						return;
					}
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name , ""));
					return;
				}
				
				itPotionMa = (Item)(p.doBuyPotionMaterial((short)it.getIdTemplate(), quan,it.getLock()));
				if(it.isItemQuest()){
					if(!p.checkFinishQuest(itTem.getIdTemplate(),false,0,false,false,false)){
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_BUY_MORE, ""));
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANT_BUY_MORE));
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_BUY_MORE, ""));
						return;
					}
				}
			}else if(isMaterial)
			{
				long slconlai = p.cantByMaterial(it.getIdTemplate(), quan,it.getLock());
				if(slconlai!=0){
					if(slconlai==-1){
//						p.sendMessage(MessageCreator.createServerAlertMessage(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY, ""));
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.SO_LUONG+" " + it.getName()+" "+Text.DA_DAY));
						return;
					}
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name));
//					p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHI_CO_THE_MUA_THEM + " "+ slconlai+ " "+it.name , ""));
					return;
				}
				itPotionMa = (Item)(p.doBuyPotionMaterial((short)it.getIdTemplate(), quan,it.getLock()));
			}
			
			if(itPotionMa==null)
			{
				short indexItem = p.getIndexInInventory();
				if(indexItem==-1) 
				{
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					return;
				}
				it.id = (short) indexItem;
				it.quantity=itTem.quantity;
				it.doCreateDateItem();
				if(it.getItemTemplate().type == Item.TYPE_THU_CUOI){
					it.createOptionAtackBasic();
				}
				if((it.isCuuViHo()||it.isTieuTuyetLong())&&Char.isEvent83()){
					it.createOptionPet();
				}
				if(it.isItemThoiTrang())
					it.lock = 1;
				p.doAddItemToInvenory(it);	
				if(itTem.isTuiHanhTrang()){
					if(p.total_invent2==0){
						it.setPosInvent(0);
						p.total_invent2=10;
						p.initTuiDo(Char.PLACE_INVENTORY2);
					}
				}
				if(itTem.isHoLo()){
					if(p.total_invent3==0){
						it.setPosInvent(1);
						p.total_invent3=50;
						p.initTuiDo(Char.PLACE_INVENTORY3);
					}
				}
//				p.allItem[Char.PLACE_INVENTORY][indexItem] = it;
//				Actor.addInventory(p, it);
				Cout.Debug("Mua thanh cong item "+ it.getName()+".. "+indexItem);
			}
			String nameItem=itTem.getItemTemplate().name;
			String moneyType="xu";
			if(opGiaxu!=null){
				Log+="Tien xu truoc khi mua "+ p.getxu();
				p.subXu(opGiaxu.getValue());
				nameItem+="_xu";
			}
			if(itTem.getMoneyType()== MONEY_DIEM_GIANG_SINH){
				Log+="diem giang sinh truoc khi mua "+ p.pointNoel;
				p.pointNoel-=sumPrice;
				nameItem+="_diemgiangsinh";
				moneyType="diemgiangsinh";
			}else
			if(itTem.getMoneyType()== MONEY_XU)
			{
				Log+="Tien xu truoc khi mua "+ p.getxu();
//				p.xu-= sumPrice;
				p.subXu(sumPrice);
				nameItem+="_xu";
			}else if(itTem.getMoneyType()== MONEY_LUONG){
				Log+="Tien Luong truoc khi mua "+ p.getLuong();
//				p.luong-= sumPrice;
				p.subLuong((int)sumPrice);
				nameItem+="_luong";
				moneyType="luong";
			}else if(itTem.getMoneyType() == MONEY_DIEM_HD){
				Log+="Diem hoat luc truoc khi mua "+ p.hoatluc;
				p.subHoatLuc((int)sumPrice);
				nameItem+="_hoatluc";
				moneyType="hoatluc";
			}else if(itTem.getMoneyType() == MONEY_LUONG_LOCK){
				Log+="Luong log truoc khi mua "+p.getLuongLock();
				p.subLuongLock((int)sumPrice);
				nameItem+="_luongkhoa";
				moneyType="luongkhoa";
			}
			Log+=" Tien sau khi mua "+(itTem.getMoneyType()== MONEY_XU?p.getxu():(itTem.getMoneyType()== 
					MONEY_LUONG?p.getLuong():(itTem.getMoneyType() == MONEY_DIEM_HD ?p.hoatluc:(itTem.getMoneyType()==MONEY_DIEM_GIANG_SINH?p.pointNoel:p.getLuongLock()))));
			if(opGiaxu!=null){
				Log+=" xu "+p.getxu();
			}
			itTem.doSubMaterialBuy(p);
			/*if(it.idTemplate == ItemTemplate.TIEU_TUYET_LONG){
				it.createPetOption((byte)15,(byte) 30, 21600);
			}*/
			if(idNpc == RequestNPCInfoHandler.NPC_TAM_HAO){
				if(isOpenSellBlackFriday()){
					if(it.isAoDuongQua()||it.isAoTieuLongNu()){
						CharInfo c=p.getCharInfo();
						if(c!=null){
							c.isBuyThanDieu=true;
						}
						it.allOptionItem.remove(NameOptionItem.HET_HAN);
						it.lock=1;
					}
					if(it.isBookSkillPet()){
						it.lock=1;
					}
				}
			}
			if(it.isPhiPhongWC()){
				it.createOptionPhiPhongWC(Item.COLOR_ORANGE, p);
				ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
				int value =  0;
				if(idItem == 4)
					value = 21600;
				else value = 43200;
				op.setValue(value);
				it.allOptionItem.put(NameOptionItem.HET_HAN, op);
				long sum = System.currentTimeMillis() + (long)op.getValue() * 60000;
				it.setTimeHetHan(sum);
			}
			if(it.isNguTinhBua()){
				ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
				int hour=24-Util5L.getHour();
				int minute=Util5L.getMinute();
				int value =hour*60-minute;
//				System.out.println("thoi gian con lai cua ngutinh bua la: "+value+" phut");
				op.setValue(value);
				it.allOptionItem.put(NameOptionItem.HET_HAN, op);
				long sum = System.currentTimeMillis() + (long)op.getValue() * 60000;
				it.setTimeHetHan(sum);
			}
			if(it.isCongThucGhepDo())
				it.genNguyenLieuGhepManhTrangBi();
			if(it.isItemSet()){
				it.setMysteryNumber((byte)1);
				ItemTemplate tp = it.getItemTemplate();
				it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
			}
			if(it.getOption(NameOptionItem.GIA_XU_BAN)!=null){
				it.allOptionItem.remove(NameOptionItem.GIA_XU_BAN);
			}
			Actor.updateInventory(p);
			Cout.Debug("Da mua thanh cong "+quan+" "+ it.getName()+". Voi gia: "+ itTem.getPriceSell()+" "+(itTem.getMoneyType()==MONEY_XU?"Xu":"Luong"));
//			p.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MUA+" "+it.getName(), ""));
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_MUA+" "+it.getName()));
			Database.instance.saveAllLog("", p.getName(), "Đã mua "+ it.getName()+"_"+it.getInfoSave() + " giá "+  itTem.getPriceSell()+". "+(itTem.getMoneyType()==0?" Xu ":(itTem.getMoneyType()==MONEY_DIEM_GIANG_SINH?"diemgs":"luong"))+". "+Log , "buyItemshopXu");
			if(idNpc==RequestNPCInfoHandler.NPC_HANG_NGA){
				p.nhanlongden=1;
			}
			if(it.isThucAnPet() || it.isThucAnSucKhoePet())
				Char.doSendInfoPet(p);
			if(it.isTheThemLuotVanTieu()){
				p.buyTheVantieu++;
			}
			Database.instance.saveLogItemBuyShop(nameItem, itTem.getItemTemplate().idTemplate, itTem.quantity, sumPrice,moneyType);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doBuyItem(Char player, Message message) {
		// TODO Auto-generated method stub
		try {
			if(!player.isOpenRuong()){
				return;
			}
			if(player==null){
				Cout.Debug("KHONG MUA DUOC 999 ");
				return;
			}
			if(player.hp<=0){
				Cout.Debug("KHONG MUA DUOC aaa ");
				return;
			}
			if(player.map==null){
				Cout.Debug("KHONG MUA DUOC bbb ");
				return;
			}
//			if(!player.map.isMapLang())
//				return;
			int idSeller = message.dis.readShort();
			int cat = message.dis.readByte();
			int idItem = message.dis.readShort();
			int item_cat = message.dis.readByte();
			int soluong = message.dis.readShort();
			Item item = null;
			if(soluong<=0)
			{
//				System.out.println("SO LUONG MUA: "+soluong);
				player.sendMessage(MessageCreator.createServerNotifyWhite(Text.UNABLE_TO_BUY));
				Cout.Debug("KHONG MUA DUOC ccc ");
				return;
			}
			switch (cat) {
			case Actor.CAT_NPC:
				if(idSeller==RequestNPCInfoHandler.NPC_HANG_NGA){
					if(player.nhanlongden==1){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_HANG_NGA, "1 ngày chỉ có thể nhận được 1 lồng đèn", Actor.CAT_NPC));
						return;
					}
				}
				doBuyItemNpc(player, idSeller, idItem, item_cat, soluong);
				break;
			case Actor.CAT_HUY_GIAN_HANG:
				ALL_CHAR_BAN_HANG.remove(player.tempIsBot);
				player.changeToNpc(0);
				player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
				player.sendCharInfo2AllMap();
				break;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doUpgradeItem(Char player,Message m){
		player.upgradeItem(m);
	}
	private void doGhepAn(Char player,Message m){
		player.ghepAn(m);
	}
	public static String infoToc[]={
		"Ngươi có đồng ý cắt tóc với giá 1 lượng ko?",
		"Với giá 10 lượng, ngươi sẽ có kiểu tóc tăng thêm 5% sát thương khi đánh quái. Ngươi có đồng ý không?",
		"Với giá 20 lượng, ngươi sẽ có kiểu tóc tăng thêm 5% sát thương. Ngươi có đồng ý không?",
	};
	public static Vector<Hashtable<Integer, CharThiDau>>ALL_CHAR_LOI_DAI=new Vector<Hashtable<Integer,CharThiDau>>();
	public static Hashtable<Integer, CharThiDau>ALL_CHAR_DAI_HOI_VO_LAM=new Hashtable<Integer, CharThiDau>();
	public static Hashtable<Integer,CharSinhTu> ALL_CHAR_SINH_TU = new Hashtable<Integer,CharSinhTu>();
	public static void initLoiDai(){
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//3x
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//4x
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//5x
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//6x
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//7x
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//8x
		ALL_CHAR_LOI_DAI.add(new Hashtable<Integer, CharThiDau>());//9x
	}
	public static short price_hair[]={1,10,20};
	public static boolean isFinishLoiDai(){
		String time=Char.getDayTime(0);
		/*if(TeamServer.isServerKimLong()){
			return time.compareTo("2019-09-20 23:59:59")>=0;
		}*/
		return time.compareTo("2025-04-30 23:59:59")>=0;
	}
	public static boolean isFinishThackDauLeoRank(){
		String time=Char.getDayTime(0);
		return time.compareTo("2020-06-30 10:00:00")>=0;
	}
	public static int XU_OPEN_TUI[]={0,0,100000,150000,225000,337000,510000,760000,1140000,1710000,2560000,3840000,5770000,8650000,13000000,19000000};
	
	private void doMenu(Char player, Message message) {
		try {
			if(player==null)
				return;
			int diemhoatdong[]={500,600,700};
			short idNpc = message.dis.readShort();
			byte idMenu = message.dis.readByte();
			byte idOptionMenu = message.dis.readByte();
			Message m = null;
			Clan clan=null;
			switch (idNpc) {
			case RequestNPCInfoHandler.NPC_TAM_NGUYEN_THUONG_NHAN:
				if(EventTet.isEventTet()){
					if(idOptionMenu==0){
						if(player.monsterHoTong == null /*|| player.monsterHoTong!=null&&player.monsterHoTong.getMonsterTemplate().id!=Char.ID_MONSTER_DUONGTANG*/){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc][Map.r.nextInt(RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc].length)], Actor.CAT_NPC));
							return;
						}
						if(player.monsterHoTong.map.mapId == 56 && getDistanceActor(player.x,player.y, 17*Map.size, 20*Map.size)<80 && player.typeGiaiCuuDT == 3){
							player.completeHoTongDuongTang();
						}else{
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đường tăng đang gặp nguy hiểm.Hãy nhanh chóng đến giúp thánh tăng",Actor.CAT_NPC));
						}
					}
				}else{
					player.sendMessage(MessageCreator.createMsgChat(idNpc,RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc][Map.r.nextInt(RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc].length)], Actor.CAT_NPC));
				}
				break;
			case RequestNPCInfoHandler.NPC_SA_NGO_TINH:
				if(idOptionMenu == 0){
					if(player.map.mapId!=60)
						return;
					if(player.typeGiaiCuuDT > -1){
						String mapName = "Rừng Hà Bá";
						if(player.typeGiaiCuuDT == 1)
							mapName = "Rừng Vũ Nữ";
						if(player.typeGiaiCuuDT == 2)
							mapName = "Thác Băng";
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Sư huynh nhanh chóng giải cứu sư phụ ở "+mapName, Actor.CAT_NPC));
						return;
					}
					if(player.isThuongNhan()||player.isCuop()){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Không thể nhận n.v khi vận tiêu", Actor.CAT_NPC));
						return;
					}
					if(!player.isWearingThoiTrangNgoKhong()){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc][Map.r.nextInt(RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc].length)], Actor.CAT_NPC));
						return;
					}
					if(player.getItemInInventoryByIDTemplate(ItemTemplate.VONG_KIM_CO, -1)==null){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Ngươi không có vòng Kim Cô Quan Âm Đại Sỷ tặng,chắc chắn là yêu quái biến hình",Actor.CAT_NPC));
						return;
					}
					/*if(player.typeGiaiCuuDT > -1){
						String mapName = "Rừng Hà Bá";
						if(player.typeGiaiCuuDT == 1)
							mapName = "Rừng Vũ Nữ";
						if(player.typeGiaiCuuDT == 2)
							mapName = "Thác Băng";
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Sư huynh nhanh chóng giải cứu sư phụ ở "+mapName, Actor.CAT_NPC));
						return;
					}*/
					if(player.monsterHoTong!=null){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Sư huynh hãy tiếp tục hộ tống sư phụ",Actor.CAT_NPC));
						return;
					}
//					if(!isAdminTest)
						player.doUseItem(ItemTemplate.VONG_KIM_CO,1,-1);
					player.typeGiaiCuuDT = 0;
					player.sendMessage(MessageCreator.createMsgChat(idNpc,"Sư phụ bị bắt đến Rừng Hà Bá.Sư huynh nhanh chóng giải cứu sư phụ đi", Actor.CAT_NPC));
					Database.instance.saveOrtherLog("", player.charname, "ho tong duong tang", "duongtang");
//					player.initMonsterDuongTang();
				}
				break;
			case RequestNPCInfoHandler.NPC_HA_TIEN_CO:
//				doMenuTet2019(player,idNpc,idMenu,idOptionMenu);
				doMenuTet2020(player,idNpc,idMenu,idOptionMenu);
				break;
			case RequestNPCInfoHandler.NPC_TAM_HAO:
				if(idMenu==0){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TAM_HAO, "Cửa hàng blackFriday", new Vector[]{Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_TAM_HAO)}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}else
					if(idOptionMenu == 1){
						/*if(player.hangHalloween==0){// top 1 2
							String menu[] = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
							player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW,0,"Chọn hệ cho nhẫn 1",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
						}else if(player.hangHalloween==1){// hang 2
							String menu[] = new String[]{"U Minh Hỏa Quỷ","U Minh Lục Quỷ"};
							player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW,1,"Chọn loại nhẫn",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
						}else if(player.hangHalloween==2) {// hang 3
							
							String menu[] = new String[]{"U Minh Hỏa Quỷ","U Minh Lục Quỷ"};
							player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW,1,"Chọn loại nhẫn",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
							
						}*/
						
//						if(player.hangHalloween==0){// top 1 2
//							String menu[] = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
//							player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,1,"Chọn hệ cho nhẫn 1",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//						}else if(player.hangHalloween==1){// hang 2
//							String menu[] = new String[]{"U Minh Hỏa Quỷ","U Minh Lục Quỷ"};
//							player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,50,"Chọn loại nhẫn",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//						}
//						else if(player.hangHalloween==2) {// hang 3
//							
////							menu = new String[]{"U Minh Hỏa Quỷ","U Minh Lục Quỷ"};
////							p.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW, 1,"Ngươi muốn nhận loại nhẫn nào?",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//							
//							String menu[] = EventManager.name_menu_item_set;
//							player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,120,"Chọn vật phẩm ngoại trang.",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//						}else if(player.hangHalloween==3){// 
//							EventManager.doReceiveGiftTopNoel2019(player, player.hangHalloween,-1, 0, 0, idOptionMenu);
//						}
						EventHalloween.sendMenuQuaTop(player.hangHalloween, player);
					}
				}else if(idMenu==1){// nhận quà top event halloween 2019
//					if(true)
//						return;
					EventHalloween.nhanQuaTopHlw2019(player, idOptionMenu);
//					if(player.hangHalloween!=0)
//						return;
//					String menu[] = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
//					player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,2+idOptionMenu,"Chọn hệ cho nhẫn 2",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
				}else if(idMenu>=2){// ko cho nhận 
					return;
				}else if(idMenu>=2&&idMenu<=6){// chon he cho nhan 2
					if(true)
						return;
					if(player.hangHalloween!=0)
						return;
					int he1=idMenu-2;
					String menu[] = EventManager.name_menu_item_set;
					player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,he1+(idOptionMenu+1)*7,"Chọn vật phẩm ngoại trang.",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
				}else if(idMenu>=7&&idMenu<=39){// top 1
					if(true)
						return;
					int henhan1=idMenu%7;
					int henhan2=(idMenu/7-1);
					if(henhan1>4||henhan2>4||player.hangHalloween!=0)
						return;
					EventManager.doReceiveGiftTopNoel2019(player, player.hangHalloween, -1, henhan1, henhan2, idOptionMenu);
				}else if(idMenu==50){// hang 2 chon loai nhan va bat dau chon he cho nhan
					if(true)
						return;
					if(player.hangHalloween!=1)
						return;
					String menu[] = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
					player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,51+idOptionMenu,"Chọn hệ cho nhẫn",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
				}else if(idMenu>=51&&idMenu<=55){// hang 2 chon he cho nhan da chon
					if(true)
						return;
					if(player.hangHalloween!=1)
						return;
					int loainhan=idMenu-51;
//					System.out.println("chon item ngoai trang "+loainhan);
					String menu[] = EventManager.name_menu_item_set;
					player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_TAM_HAO,(loainhan+1)*56+(idOptionMenu),"Chọn vật phẩm ngoại trang.",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
				}else if(idMenu>=56&&idMenu<=116){// danh cho top2
					if(true)
						return;
					int loainhan=idMenu/56-1;
					int henhan=(idMenu%56);
					if(player.hangHalloween!=1||loainhan>1||henhan>4)
						return;
					EventManager.doReceiveGiftTopNoel2019(player, player.hangHalloween,loainhan, henhan, henhan, idOptionMenu);
				}else if(idMenu==120){// top 3 nhan qua
					if(true)
						return;
					if(player.hangHalloween!=2)
						return;
					EventManager.doReceiveGiftTopNoel2019(player, player.hangHalloween,-1, 0, 0, idOptionMenu);
				}
				break;
			case RequestNPCInfoHandler.NPC_HOA_SA_THACH:
				if(idOptionMenu == 0){
					clan = player.getClan();
					if(clan != null){
						if(player.chucvu_clan == Clan.BANG_CHU && clan.isChiemMap4x()){
							clan.activeKhu4X(player);
						}
					}					
				}
				break;
			case RequestNPCInfoHandler.NPC_THUY_SA_THACH:
				if(idOptionMenu == 0){
					clan = player.getClan();
					if(clan != null){
						if(player.chucvu_clan == Clan.BANG_CHU && clan.isChiemMap5x()){
							clan.activeKhu5X(player);
						}
					}					
				}
				break;
			case RequestNPCInfoHandler.NPC_MOC_SA_THACH:
				if(idOptionMenu == 0){
					clan = player.getClan();
					if(clan != null){
						if(player.chucvu_clan == Clan.BANG_CHU && clan.isChiemMap6x()){
							clan.activeKhu6X(player);
						}
					}					
				}
				break;
			case RequestNPCInfoHandler.NPC_KIM_SA_THACH:
				if(idOptionMenu == 0){
					clan = player.getClan();
					if(clan != null){
						if(player.chucvu_clan == Clan.BANG_CHU && clan.isChiemMap7x()){
							clan.activeKhu7X(player);
						}
					}					
				}
				break;
			case RequestNPCInfoHandler.NPC_THO_SA_THACH:
				if(idOptionMenu == 0){
					clan = player.getClan();
					if(clan != null){
						if(player.chucvu_clan == Clan.BANG_CHU && clan.isChiemMap8x()){
							clan.activeKhu8X(player);
						}
					}					
				}
				break;
			case RequestNPCInfoHandler.NPC_AN_TROM:
				if(idOptionMenu==0){
					if(Util5L.getHour()<9||Util5L.getHour()>=23){
						player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể cướp tiêu từ 9h - 23h mỗi ngày.", ""));
						return;
					}
					if(player.lvDetail.lv<30){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 30 trở lên mới có thể tham gia cướp tiêu", ""));
						return;
					}
					if(player.isKiller()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Không thể làm cướp trong trạng thái đồ sát.", ""));
						return;
					}
					if(player.totalCuopTieu<=0){
						player.sendMessage(MessageCreator.createServerAlertMessage("Ngươi đã hết lượt cướp tiêu trong ngày hôm nay.", ""));
						return;
					}
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_HOAN_THANH_CHUYEN_TIEU, ""));
						return;
					}
					if(player.isCuop()||player.isThuongNhan())
						return;
					if(player.map.mapId==11){
						if(player.point_hoat_dong<500){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_DU_DIEM_HOAT_DONG.replace("#", "500"), ""));
							return;
						}
						player.totalCuopTieu--;
						player.doAddPointHoatDong(-500);
						player.calculateAttrib(false);
						player.doSetCoVanTieu(EffectManager.EFF_CO_CUOP_TIEU);
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					}
				}else if(idOptionMenu==1){// mua luot cuop tieu
					if(player.buyLuotCuop>=3){
						player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể mua thêm 3 lượt trong 1 ngày", ""));
						return;
					}
					if(player.getLuong()<2&&player.getLuongLock()<2){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
						return;
					}
					String info="mua luot cuop bang ";
					if(player.getLuongLock()>2){
						player.subLuongLock(2);
						info+=" 2 luong khoa";
						player.calculateAttrib(false);
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					}else{
						player.subLuong(2);
						info+=" 2 luong";
						player.sendMessage(MessageCreator.DeleteItem(null, player));
					}
					player.buyLuotCuop++;
					player.totalCuopTieu++;
					player.sendMessage(MessageCreator.createServerAlertMessage("Ngươi có thêm 1 lượt cướp tiêu trong ngày hôm nay", ""));
					Database.instance.saveOrtherLog("", player.charname, info, "mualuotcuop");
				}else if(idOptionMenu==2){// huy cuop tieu
					player.doSendHuyEffCoCuopTieu();
				}
				break;
			case RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN:
			case RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA:
				if(player.isKiller()){
					player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thực hiện khi trong trạng thái đồ sát.", ""));
					return;
				}
				int idmapnhan=57;
				if(idNpc==RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN)
					idmapnhan=56;
				if(player.mapID==ID_MAP_THUONG_HOI){// tra tieu
					if(player.monsterVanTieu==null){
						return;
					}
					if(idNpc!=player.monsterVanTieu.idNpc){
						player.sendMessage(MessageCreator.createServerAlertMessage("Hãy đến gặp "+RequestNPCInfoHandler.NAME_NPC[player.monsterVanTieu.idNpc]+" để trả tiêu", ""));
						return;
					}
					if(player.monsterVanTieu.map.mapId!=ID_MAP_THUONG_HOI)
						return;
					if(player.monsterVanTieu.region!=player.region)
						return;
					player.doResponeVanTieuCaNhan(false);
				}else{// nhan tieu
					if(player.mapID!=idmapnhan){// khong the nhan tieu tai map khac
						return;
					}
					if(idMenu==0){
						if(idOptionMenu==0){
							String[] menu = new String[]{Text.TIEU_THUONG,Text.TIEU_TRUNG_CAP,Text.TIEU_CAO_CAP};
							player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,"Ngươi muốn nhận loại tiêu nào?",idNpc,new short[menu.length],0));
						}else if(idOptionMenu==1){
							String[] menu = new String[]{Text.BAO_HIEM,Text.BAO_HIEM+"(5l)",Text.BAO_HIEM+"(5lk)"};
							player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 2,"Chọn gói bảo hiểm muốn mua nào ?\n1k điểm tích luỹ.\n5 lượng.\n5 lượng khoá",idNpc,new short[menu.length],0));
						}
					}else if(idMenu==1){// nhan tieu
						if(player.monsterVanTieu!=null){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_HOAN_THANH_CHUYEN_TIEU, ""));
							return;
						}
						if(player.isCuop()||player.isThuongNhan())
							return;
						// neu dang tham gia van tieu bang thi khong the van tieu ca nhan
						if(player.map.mapId!=ID_MAP_THUONG_HOI){
							if(Util5L.getHour()<9||Util5L.getHour()>=21){
								player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể vận tiêu từ 9h - 21h mỗi ngày.", ""));
								return;
							}
							if(player.lvDetail.lv<30){
								player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 30 trở lên mới có thể tham gia vận tiêu", ""));
								return;
							}
							if(player.point_hoat_dong<diemhoatdong[idOptionMenu]){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_DU_DIEM_HOAT_DONG.replace("#", ""+diemhoatdong[idOptionMenu]), ""));
								return;
							}
							player.initMonsterVantieu(idOptionMenu,idNpc);
						}else{// trong map thuong hoi
							
						}
					}else if(idMenu==2){// mua bao hiem
						if(player.monsterVanTieu==null){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_NHAN_TIEU, ""));
							return;
						}
						if(player.monsterVanTieu!=null&&player.monsterVanTieu.isBaoHiem){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MUA_BAO_HIEM, ""));
							return;
						}
						if(idOptionMenu==0){
							if(player.point_tichluy_ct<1000){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_DU_DIEM_TICH_LUY.replace("#", 1000+""), ""));
								return;
							}
							player.point_tichluy_ct-=1000;
							player.calculateAttrib(false);
							player.monsterVanTieu.isBaoHiem=true;
						}else if(idOptionMenu==1){
							if(player.getLuong()<5){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
								return;
							}
							player.subLuong(5);
							player.monsterVanTieu.isBaoHiem=true;
						}else if(idOptionMenu==2){
							if(player.getLuongLock()<5){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
								return;
							}
							player.subLuongLock(5);
							player.monsterVanTieu.isBaoHiem=true;
						}
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						Database.instance.saveOrtherLog("", player.charname, "mua bao hiem van tieu "+idOptionMenu, "muabaohiem");
					}
				}
				
				break;
			case RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_GAN:
			case RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_XA:
				/*if(!TeamServer.isServerLocal()){
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_NANG_DANG_PHAT_TRIEN, ""));
					return;
				}*/
				int idnhan=60;
				if(idNpc==RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_XA)
					idnhan=59;
				if(player.mapID==ID_MAP_THUONG_HOI){// tra tieu
					clan=player.getClan();
					if(clan==null)
						return;
					if(idOptionMenu==0){
						if(player.monsterVanTieu==null){
							return;
						}
						if(idNpc!=player.monsterVanTieu.idNpc){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hãy đến gặp "+RequestNPCInfoHandler.NAME_NPC[player.monsterVanTieu.idNpc]+" để trả tiêu", ""));
							return;
						}
						if(player.monsterVanTieu.map.mapId!=ID_MAP_THUONG_HOI)
							return;
						if(player.monsterVanTieu.region!=player.region)
							return;
						player.doResponeVanTieuBang(false);
					}else if(idOptionMenu==1){
						if(clan.isBangChu(player.charname)){// bang chu khong the nhan them qua tan trung
							return;
						}
						CharVanTieu c=clan.checkMemVanTieu(player);
						if(player.monsterVanTieu!=null&&idNpc!=player.monsterVanTieu.idNpc){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hãy đến gặp "+RequestNPCInfoHandler.NAME_NPC[player.monsterVanTieu.idNpc]+" để nhận thưởng", ""));
							return;
						}
						int typebaotieu=clan.checkCanReceiveGiftBaoTieu(player);
						if(typebaotieu==-1||c==null||c!=null&&!c.isFinish){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_NHAN_QUA_BAO_TIEU,""));
							return;
						}
						player.redeemTanTrung((byte)typebaotieu, (byte)c.loaitieu);
					}
				}else{// nhan tieu
					
					if(player.mapID!=idnhan){// khong the nhan tieu tai map khac
						return;
					}
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_HOAN_THANH_CHUYEN_TIEU, ""));
						return;
					}
					if(player.isCuop()/*||player.isThuongNhan()*/)
						return;
					clan=Clan.ALL_CLAN.get(player.idClan);
					if(clan==null||clan!=null&&!clan.isBangChu(player.charname)){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.TIEU_DANH_CHO_BANG_HOI, ""));
						return;
					}
					if(!player.charname.equals("chienthan")&&(Util5L.getHour()<21||Util5L.getHour()>=23)){
						player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể vận tiêu từ 21h - 23h mỗi ngày.", ""));
						return;
					}
					if(player.lvDetail.lv<30){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 30 trở lên mới có thể tham gia vận tiêu", ""));
						return;
					}
					int[] infocheck=clan.checkCanVanTieu(idOptionMenu);
					if(clan.clan_xu<infocheck[0]){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bang phải có "+infocheck[0]+" xu mới có thể vận tiêu.", ""));
						return;
					}
					if(clan.pointCongHien<infocheck[1]){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bang phải có "+infocheck[1]+" điểm cống hiến mới có thể vận tiêu.", ""));
						return;
					}
					clan.addXu(-infocheck[0]);
					clan.addPointCongHien(-infocheck[1]);
					player.initMonsterVantieuClan(idOptionMenu,idNpc);
				}
				
				break;
			case RequestNPCInfoHandler.NPC_CHUC_NU:
				if(idOptionMenu == 0 && player.timChucNu && player.monsterQuest == null){
					player.initMonsterChucNu();
				}
				break;
			case RequestNPCInfoHandler.NPC_NGUU_LANG:
				if(!EventNguuLangChucNu.isEventNguuLangChucNu())
					return;
				if(idMenu == 0){
					if(idOptionMenu == 0){
						if(player.lvDetail.lv < 20){
							player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể nhận khi đạt cấp độ 20",""));
							return;
						}
						if(!player.timChucNu){
							if(player.mainQuest.id_quest == 6){
								player.sendMessage(MessageCreator.createServerAlertMessage("Hoàn thành nhiệm vụ Tìm Tiểu Hổ trước đã",""));
								return;
							}
							if(player.getItemInInventoryByIDTemplate(ItemTemplate.THU_CHUC_NU, -1)==null){
								player.sendMessage(MessageCreator.createMsgChat(idNpc, "Ngươi là ai? Ta không biết ngươi...Ngươi đi ra đi!",Actor.CAT_NPC));
								return;
							}
							player.timChucNu();
							player.doUseItem(ItemTemplate.THU_CHUC_NU,1,-1);
							player.timChucNu = true;
							Map mp = RealController.mapList.get(player.chucnu.idMap);
							String info = "";
							if(mp!=null){
								info = Text.NGUU_LANG_TALK_RECIEVE_QUEST.replace("#",mp.nameMap);
							}else info = Text.NGUU_LANG_TALK_RECIEVE_QUEST.replace("#","đâu đó...");
							player.sendMessage(MessageCreator.createMsgChat(idNpc,info,Actor.CAT_NPC));
						}else{
							if(player.monsterQuest!=null){
								if(player.monsterQuest.map.mapId == 0 && getDistanceActor(player.x,player.y, 17*Map.size, 29*Map.size)<80){
									if(player.getSlotInventory() < 2){
										player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.FULL_INVEN,Actor.CAT_NPC));
										return;
									}
									player.completeFindChucNu();
								}else{
									player.sendMessage(MessageCreator.createMsgChat(idNpc, "Nhanh chóng dẫn nàng về giúp ta",Actor.CAT_NPC));
								}
							}else{
								String info = "";
								if(player.chucnu!=null){
									if(RealController.mapList.get(player.chucnu.idMap)!=null){
										info = "Đến "+RealController.mapList.get(player.chucnu.idMap).nameMap+" dẫn Chức Nữ về giúp ta";
										player.sendMessage(MessageCreator.createMsgChat(idNpc, info,Actor.CAT_NPC));
									}
								}else 
									player.sendMessage(MessageCreator.createMsgChat(idNpc, "Nhanh chóng dẫn nàng về giúp ta",Actor.CAT_NPC));
							}
						}
					}else if(idOptionMenu == 1){
						if(!EventNguuLangChucNu.isEventNguuLangChucNu())
							return;
//						if(true)
//							return;
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGUU_LANG,0,
								new String[] {Text.SO_LUONG},new int[] { MessageCreator.TYPE_NUMBER },"Đổi quà", "Đổi quà", ""));
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_VUA_HUNG:
				if(!EventNguuLangChucNu.isEventGioTo())
					return;
				if(idMenu == 0){
					if(idOptionMenu == 0){
						if(player.lvDetail.lv < 20){
							player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể nhận khi đạt cấp độ 20",""));
							return;
						}
						if(!player.timChucNu){
							if(player.mainQuest.id_quest == 6){
								player.sendMessage(MessageCreator.createServerAlertMessage("Hoàn thành nhiệm vụ Tìm Tiểu Hổ trước đã",""));
								return;
							}
							int countComnep=player.getQuanLityItemByIdTemplate(ItemTemplate.COM_NEP);
							int countBanhChung=player.getQuanLityItemByIdTemplate(ItemTemplate.BANH_CHUNG);
							int countNgaVoi=player.getQuanLityItemByIdTemplate(ItemTemplate.NGA_VOI);
							int countCuaGa=player.getQuanLityItemByIdTemplate(ItemTemplate.CUA_GA);
							int countMaoNgua=player.getQuanLityItemByIdTemplate(ItemTemplate.MAO_NGUA);
							if(countComnep<1||countBanhChung<1||countNgaVoi<100||countCuaGa<100||countMaoNgua<100){
								player.sendMessage(MessageCreator.createMsgChat(idNpc, "Ngươi hãy kiếm đủ 1 Cơm Nếp, 1 Bánh Chưng, 100 Ngà voi, 100 Cựa Gà và 100 Mao ngựa rồi quay lại gặp ta.",Actor.CAT_NPC));
								return;
							}
							player.timChucNu();
							short idtemplate[]={ItemTemplate.COM_NEP,ItemTemplate.BANH_CHUNG,ItemTemplate.NGA_VOI,ItemTemplate.CUA_GA,ItemTemplate.MAO_NGUA};
							byte soluong[]={1,1,100,100,100};
							String infoLog="";
							for(int i=0;i<idtemplate.length;i++){
								Actor itremovelock=player.getItemInInventoryByIDTemplate(idtemplate[i], 1);
								Actor itremove=player.getItemInInventoryByIDTemplate(idtemplate[i], 0);
								if(itremovelock!=null){
//									lockItem = true;
									if(itremovelock.getQuantity()>=soluong[i]){
										player.doUseItemById(itremovelock.id, soluong[i]/*soluong_upgrade_pp[phiphong.getPlus()]*/);
										infoLog+=":"+itremovelock.getName()+" ngl "+soluong[i]+" khoa";
									}else {
										int sl=soluong[i]-itremovelock.getQuantity();
										infoLog+=":"+itremovelock.getName()+" ngl tong hop "+itremovelock.getQuantity()+" khoa va "+sl+" ko khoa";
										player.doUseItemById(itremovelock.id, itremovelock.getQuantity()/*soluong_upgrade_pp[phiphong.getPlus()]*/);
										player.doUseItemById(itremove.id, sl/*soluong_upgrade_pp[phiphong.getPlus()]*/);
									}
								}else {
									infoLog+=":"+itremove.getName()+" ngl "+soluong[i]+" ko khoa";
									player.doUseItemById(itremove.id, soluong[i]/*soluong_upgrade_pp[phiphong.getPlus()]*/);
								}
							}
//							player.doUseItem(ItemTemplate.THU_CHUC_NU,1,-1);
							
							player.timChucNu = true;
							Map mp = RealController.mapList.get(player.chucnu.idMap);
							String info = "";
							if(mp!=null){
								info = Text.NGUU_LANG_TALK_RECIEVE_QUEST.replace("#",mp.nameMap);
							}else info = Text.NGUU_LANG_TALK_RECIEVE_QUEST.replace("#","đâu đó...");
							player.sendMessage(MessageCreator.createMsgChat(idNpc,info,Actor.CAT_NPC));
							Database.instance.saveOrtherLog("", player.charname, infoLog, "nhannvmn");
						}else{
							if(player.monsterQuest!=null){
								if(player.monsterQuest.map.mapId == 0 && getDistanceActor(player.x,player.y, 17*Map.size, 29*Map.size)<80){
									if(player.getSlotInventory() < 5){
										player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.FULL_INVEN,Actor.CAT_NPC));
										return;
									}
									player.completeFindMyNuong();
								}else{
									player.sendMessage(MessageCreator.createMsgChat(idNpc, "Nhanh chóng dẫn Mỵ Nương về giúp ta",Actor.CAT_NPC));
								}
							}else{
								String info = "";
								if(player.chucnu!=null){
									if(RealController.mapList.get(player.chucnu.idMap)!=null){
										info = "Đến "+RealController.mapList.get(player.chucnu.idMap).nameMap+" dẫn Mỵ Nương về giúp ta";
										player.sendMessage(MessageCreator.createMsgChat(idNpc, info,Actor.CAT_NPC));
									}
								}else 
									player.sendMessage(MessageCreator.createMsgChat(idNpc, "Nhanh chóng dẫn Mỵ Nương về giúp ta",Actor.CAT_NPC));
							}
						}
					}
//					else if(idOptionMenu == 1){
//						if(!EventNguuLangChucNu.isEventNguuLangChucNu())
//							return;
//						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGUU_LANG,0,
//								new String[] {Text.SO_LUONG},new int[] { MessageCreator.TYPE_NUMBER },"Đổi quà", "Đổi quà", ""));
//					}
				}
				break;
			case RequestNPCInfoHandler.NPC_DUOC_VUONG:
				if(idMenu == 0){
					if(idOptionMenu == 0){
						if(!Map.onoffbanghoi){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc][Map.r.nextInt(RequestNPCInfoHandler.DEFAULT_NPC_TALK[idNpc].length)], Actor.CAT_NPC));
							return;
						}
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_DUOC_VUONG, "Cửa hàng đan dược", new Vector[]{Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_DUOC_VUONG)}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}else if(idOptionMenu == 1){
						Vector<SkillTemplate> allskill = SkillTemplate.getSkillClan();
						String[]menu = new String[allskill.size()];
						for(int i = 0;i < allskill.size();i++)
							menu[i] = allskill.get(i).name;
						Message msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_DUOC_VUONG, 1,"Đây là những kỹ năng bang hội có thể luyện",RequestNPCInfoHandler.NPC_DUOC_VUONG,new short[menu.length],0);
						player.sendMessage(msg);	
					}
				}else if(idMenu == 1){
					clan = player.getClan();
					if(clan!=null){
						clan.sendInfoSkill(idOptionMenu,player);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_DAI_HUNG:
				Clan cla = player.getClan();
				if(idMenu == 0){
					if(idOptionMenu == 0){
						if(cla == null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hoạt động giành cho bang hội", ""));
							return;
						}
						if(!TranhDoatLanhTho.isTimeTranhDoatLanhTho()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hoạt động diễn ra từ 20h-21h thứ 2,4,6", ""));
							return;
						}
						String[] menu = new String[TranhDoatLanhTho.idMapLoad.length];
						for(int i = 0;i<menu.length;i++){
							menu[i] = RealController.mapList.get(TranhDoatLanhTho.idMapLoad[i]).nameMap;
						}
						String info ="";
						for(int i = 0;i<TranhDoatLanhTho.stateKhu.length;i++){
							String text = TranhDoatLanhTho.stateKhu[i];
							if(RealController.mapList.get(TranhDoatLanhTho.idMapLoad[i]).LongTru!=null){
								if(RealController.mapList.get(TranhDoatLanhTho.idMapLoad[i]).LongTru.getTeamCT()>-1){
									Clan c = Clan.ALL_CLAN.get((int)RealController.mapList.get(TranhDoatLanhTho.idMapLoad[i]).LongTru.getTeamCT());
									if(c!=null){
										text = text.replace("#",c.clan_name+" chiếm; ");
									}
								}else{
									text = text.replace("#","trống | ");
								}
							}
							info+=text;
						}
						Message msg = MessageCreator.createMsgMenu(menu, idNpc, 1,info/*"Những lãnh thổ đang xảy ra tranh chấp. Ngươi muốn đến đâu?"*/,idNpc,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 1){
						if(cla == null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hoạt động giành cho bang hội", ""));
							return;
						}
						if(!TranhDoatLanhTho.isFinishTranhDoat){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không thể nhận thưởng lúc này", ""));
							return;
						}
						CharCongThanh ch = TranhDoatLanhTho.hCongThanh.get(player.charDBID);
						if(ch!=null){
							if(ch.point < 30){
								player.sendMessage(MessageCreator.createServerAlertMessage("Tối thiểu 30 điểm tích lũy mới có thể nhận thưởng", ""));
								return;
							}
							if(player.chucvu_clan == Clan.BANG_CHU && cla.TongKhuVucChiem > 0){
								if(player.getSlotInventory() < cla.TongKhuVucChiem){
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
									return;
								}
							}
							long expGet = (player.lvDetail.getExpWithPercent(1)/1000)*ch.point;//1 diem = 0,001%
							player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+expGet+" xp"));
							addXPForCharNoItem(player, expGet, false);
							Database.instance.saveOrtherLog("", player.charname, "nhan dc "+expGet,"exptranhdoat");
							ch.point = 0;
							if(!TranhDoatLanhTho.isTestTranhDoatLanhTho())
								if(player.chucvu_clan == Clan.BANG_CHU && cla.TongKhuVucChiem > 0){ // phan thuong cho bang hoi chiem duoc lanh tho
									Vector<Actor> gift = new Vector<Actor>();
									for(int i = 0;i<cla.TongKhuVucChiem;i++){
										Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.LE_BAO_LANH_THO));
										player.addItemInventory(it);
										gift.add(it);
									}
									// 10 da cuong hoa
	//								Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3));
	//								it.quantity = 20;
	//								player.addItemInventory(it);
	//								gift.add(it);
	//								// 1000 hp to
	//								it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
	//								it.quantity = 1000;
	//								player.addItemInventory(it);
	//								gift.add(it);
	//								// 1000 mp to
	//								it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
	//								it.quantity = 1000;
	//								player.addItemInventory(it);
	//								gift.add(it);
	//								// ruong luc bao
	//								it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_PP));
	//								player.addItemInventory(it);
	//								gift.add(it);
	//								player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
	//								Char.updateInventory(player);
									Database.instance.saveOrtherLog("", player.charname, "Nhan qua chiem lanh tho || so le bao:"+gift.size(), "quatranhdoat");
								}
						}
					}else if(idOptionMenu==2){
						String menu[]=new String[]{Text.BAN_DO,Text.BAN_DO_KHOA};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 2,Text.TAO_BAN_DO,idNpc,new short[menu.length],0));
					}else if(idOptionMenu==3){
						if(player.getTimeVuotAiHangDong()>10){
							player.map.move2Map(player, 24 + Map.r.nextInt(4),24 + Map.r.nextInt(4), ID_CHAN_NUI_HANG_DONG, -1);	
						}else{
							player.sendMessage(MessageCreator.createServerAlertMessage("Thời gian truy tìm kho báu của bạn đã hết. Dùng Bản đồ kho báu để tiếp tục truy tìm kho báu", ""));
						}
					}else if(idOptionMenu==4){// tao option may man ky lan
						for(int i=0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
							if(player.allItem[Char.PLACE_INVENTORY][i]!=null){
								player.allItem[Char.PLACE_INVENTORY][i].fixDongMayManKyLan();
							}
						}
						if(player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI]!=null){
							player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].fixDongMayManKyLan();
							player.sendMessage(MessageCreator.createCharWearingMessage(player));
						}
						Actor.updateInventory(player);
					}
				}else if(idMenu == 1){
					if(cla == null){
						player.sendMessage(MessageCreator.createServerAlertMessage("Hoạt động giành cho bang hội", ""));
						return;
					}
					if(!TranhDoatLanhTho.isTimeTranhDoatLanhTho()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Hoạt động diễn ra từ 18-19h thứ 2,4,6", ""));
						return;
					}
					int idMap =  TranhDoatLanhTho.idMapLoad[idOptionMenu];
					if(TranhDoatLanhTho.hCongThanh.get(player.charDBID)==null){
						CharCongThanh ch = new CharCongThanh(player.charDBID);
						TranhDoatLanhTho.hCongThanh.put(player.charDBID, ch);
					}
					move2Map(player, TranhDoatLanhTho.mapOut[idOptionMenu][0], TranhDoatLanhTho.mapOut[idOptionMenu][1], idMap, TranhDoatLanhTho.ID_REGION_WAR);
				}else if(idMenu==2){
					player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_CREATE_BAN_DO, idOptionMenu, new String[]{"Số bản đồ ghép"}, new int[]{MessageCreator.TYPE_NUMBER}, "Ghép bản đồ", "Ghép bản đồ", ""));
					/*if(idOptionMenu==0){
						Actor manh1=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BAN_DO1, 0);
						Actor manh2=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BAN_DO1, 0);
						Actor manh3=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BAN_DO1, 0);
						if(manh1.getQuantity()<1||manh2.getQuantity()<1||manh3.getQuantity()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh bản đồ", ""));
							return;
						}
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BAN_DO_KHO_BAU));
						it.quantity=1;
					}else {
						
					}*/
				}
				break;
			case RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2:
				if(idMenu==0){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2, Text.TUI_DO+" 1", new Vector[]{player.getAllItemTuiDo(0)}, true, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}else if(idOptionMenu==1){// mo rong tui do them 5 o
						if(player.total_invent2==0||player.total_invent2==80){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_OPEN_MORE_SLOT, ""));
							return;
						}
						String info=Text.CONIRM_MO_RONG_TUI_DO.replace("*", "5").replace("#", XU_OPEN_TUI[player.total_invent2/5]+"").replace("@", Text.XU[TeamServer.language]);
						player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_MO_RONG_TUI1, 0, info));
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3:
				/*if(idMenu==0){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3, Text.TUI_DO+" 2", new Vector[]{player.getAllItemTuiDo(1)}, true, Actor.CAT_NPC,false));
					}else if(idOptionMenu==1){// mo rong tui do them 5 o
						if(player.total_invent3==0||player.total_invent3==80){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CANT_OPEN_MORE_SLOT, ""));
							return;
						}
						String info=Text.CONIRM_MO_RONG_TUI_DO.replace("*", "5").replace("#", XU_OPEN_TUI[player.total_invent2/10]+"").replace("@", Text.XU[TeamServer.language]);
						player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3, 0, info));
					}
				}*/
				break;	
			case RequestNPCInfoHandler.NPC_ARENA_1:
			case RequestNPCInfoHandler.NPC_ARENA_2:
				if(idMenu == 0){
					if(idOptionMenu == 0){
						for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
							Actor it = player.allItem[Char.PLACE_INVENTORY][i];
							if(it!=null&&it.isNguyenlieuArena());
							player.map.getRegion(player.region).addItem(it, player.teamCT);
							player.doUseItem(it.id,it.getQuantity(),it.getLock());
						}
					}else if(idOptionMenu == 1){
						String menu[] = {"Nhà chính","Trụ bảo vệ"};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,"Ta có thể giúp người làm gì",idNpc,new short[menu.length],0));
					}
				}else if(idMenu == 1){
					player.map.getRegion(player.region).upgradeNha(player.teamCT, idOptionMenu);
				}
				break;
			case RequestNPCInfoHandler.NPC_DAU_TRUONG_BANG:
				player.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng đang phát triển"));
				/*if(idOptionMenu == 0){// dang ky danh dau truong bang
					if(player.chucvu_clan != Clan.BANG_CHU){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chỉ Bang chủ có thể đăng ký"));
						return;
					}
					if(MapArena.timeRegClanArena()){
						clan = player.getClan();
						if(clan.vCharThamChien.size() < 5){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_DAU_TRUONG_BANG, "Chưa đủ thành viên tham chiến",Char.CAT_NPC));
							return;
						}
						int[] clReg = new int[6]; // 0 - id clan - 1-6 chardbid clan tham gia
						clReg[0] = clan.clan_id;
						for(int i = 1;i< clReg.length;i++)
							clReg[i] = clan.vCharThamChien.get(i-1);
						MapArena.clanReg.add(clReg);
					}else{
						player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa đến giờ đăng ký"));
						return;						
					}
				}else if(idOptionMenu == 1){// vao dau truong bang
					if(MapArena.timeClanArena()){
						int[] info = null;
						info = MapArena.hPlayerJoin.get(player.charDBID);
						if(info==null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Ngươi không có trong danh sách đăng ký", Char.CAT_NPC));	
							return;
						}
						int idRegion = info[0];
						player.teamCT = (byte) info[1];
						int xP = 7, yP = 27;
						if(player.teamCT == 1){
							xP = 63;
							yP = 27;
						}
						player.map.move2Map(player, xP, yP, 106, idRegion);
					}else{
						player.sendMessage(MessageCreator.createServerNotifyWhite("Đấu trường bang chưa bắt đầu"));
					}
				}*/
				break;
			/*case RequestNPCInfoHandler.NPC_GATE_CANH:
			case RequestNPCInfoHandler.NPC_GATE_DO:
			case RequestNPCInfoHandler.NPC_GATE_HUU:
			case RequestNPCInfoHandler.NPC_GATE_KHAI:
			case RequestNPCInfoHandler.NPC_GATE_KINH:
			case RequestNPCInfoHandler.NPC_GATE_SINH:
			case RequestNPCInfoHandler.NPC_GATE_THUONG:
			case RequestNPCInfoHandler.NPC_GATE_TU:*/
			case RequestNPCInfoHandler.NPC_GATE_TEMP0:
			case RequestNPCInfoHandler.NPC_GATE_TEMP1:
			case RequestNPCInfoHandler.NPC_GATE_TEMP2:
			case RequestNPCInfoHandler.NPC_GATE_TEMP3:
			case RequestNPCInfoHandler.NPC_GATE_TEMP4:
			case RequestNPCInfoHandler.NPC_GATE_TEMP5:
			case RequestNPCInfoHandler.NPC_GATE_TEMP6:
			case RequestNPCInfoHandler.NPC_GATE_TEMP7:
				clan  = player.getClan();
				if(clan!=null){
					synchronized (clan) {
						clan.doOpenGate(player,idNpc);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_1:
			case RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_2:
			case RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_3:
				if(!player.map.isMapLanhDiaBang())
					return;
				if(!Map.onoffbanghoi){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.BAO_TRI));
					return;
				}
				clan  = player.getClan();
				if(clan == null)
					return;
				if(idMenu == 0){
//					if(idOptionMenu == 0){ // chon loai phap bao dung
//						Vector<Actor> listPB = new Vector<Actor>(); 
//						for(int i = 0;i<clan.inventory.length;i++){
//							Actor it = clan.inventory[i];
//							if(it != null && it.isPhapBao())
//								listPB.add(it);
//						}
//						if(listPB.size() == 0){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Bang chưa có Bảo Vật", Char.CAT_NPC));
//						}else{
//							if(player.nhanPhapBao){
//								player.sendMessage(MessageCreator.createServerNotifyWhite("Mỗi ngày chỉ nhận Bảo vật 1 lần"));
//								return;
//							}
//							player.sendMessage(MessageCreator.createMsgNpcShop(idNpc, data.Text.SHOP, new Vector[]{listPB}, false, Actor.CAT_NPC,false));
//						}
//					}else
					if(idOptionMenu == 0){ // nang cap moc huong dinh
						if(player.chucvu_clan != Clan.BANG_CHU)
							return;
						clan.Upgrade_MOC_HUONG_DINH(player);
					}else if(idOptionMenu == 1){ // nang cap phap bao
						if(player.chucvu_clan != Clan.BANG_CHU)
							return;
						if(clan.getPhapBapUpgrade() == null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Chọn bảo vật cần luyện hóa trong kho bang", Char.CAT_NPC));
							return;
						}
						if(clan.getPhapBapUpgrade().level >= Clan.require_upgrade_MTD.length){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Bảo vật đạt cấp độ tối đa", Char.CAT_NPC));
							return;
						}
						clan.upgradePhapBao(player);
					}else{
						if(clan.getPBCanGiamDinh() == null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Chọn bảo vật cần giám định trong kho bang", Char.CAT_NPC));
							return;
						}
						String menu[] = {clan.getPBCanGiamDinh().getName()};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,
								Text.TEXT_GIAM_DINH_PB.replace("#",""+Clan.require_upgrade_MTD[0][0]).replace("@",""+Clan.require_upgrade_MTD[0][2]),
								idNpc,new short[menu.length],0));
//						Vector<String> listPBchuagiamdinh = new Vector<String>(); 
//						for(int i = 0;i<clan.inventory.length;i++){
//							Actor it = clan.inventory[i];
//							if(it != null && it.isPBChuaGiamDinh())
//								listPBchuagiamdinh.add(it.getName());
//						}
//						if(listPBchuagiamdinh.size() == 0){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hiện không có cổ vật cần giám định", Char.CAT_NPC));
//						}else{
//							String menu[] = new String[listPBchuagiamdinh.size()];
//							for(int i = 0;i<menu.length;i++)
//								menu[i] = listPBchuagiamdinh.get(i);
//							player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,
//									Text.TEXT_GIAM_DINH_PB.replace("#",""+Clan.require_upgrade_MTD[0][0]).replace("@",""+Clan.require_upgrade_MTD[0][2]),
//									idNpc,new short[menu.length],0));
//						}
					}
				}else if(idMenu == 1){
					clan.GiamDinhPhapBao(idOptionMenu, player);
				}
				break;
			case RequestNPCInfoHandler.NPC_TINH_HAI:
			case RequestNPCInfoHandler.NPC_TO_LAP:
			case RequestNPCInfoHandler.NPC_PHI_NHI:
			case RequestNPCInfoHandler.NPC_DAO_PHAP:
			case RequestNPCInfoHandler.NPC_DA_HOA:
				if(player.classID==0&&idNpc!=RequestNPCInfoHandler.NPC_TINH_HAI
				||player.classID==1&&idNpc!=RequestNPCInfoHandler.NPC_TO_LAP
				||player.classID==2&&idNpc!=RequestNPCInfoHandler.NPC_PHI_NHI
				||player.classID==3&&idNpc!=RequestNPCInfoHandler.NPC_DAO_PHAP
				||player.classID==4&&idNpc!=RequestNPCInfoHandler.NPC_DA_HOA){
					player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.getIdCharNpc(idNpc), 
							"Hãy về gặp "+RequestNPCInfoHandler.getNameNpc(RequestNPCInfoHandler.getRealIdNpcMonPhai(player))+" để biết thêm thông tin nhé.", Actor.CAT_PLAYER));
					return;
				}
				if(idMenu == 0){
					if(MapHaiQua.timeRegHaiQua()){
						String[] menu = new String[]{"Đăng ký lượng","Đăng ký xu"};
						Message msg = MessageCreator.createMsgMenu(menu, idNpc, 1, Text.PHI_HAI_QUA.replace("#", MapHaiQua.getMoneyHaiQua(true)+"").replace("@", MapHaiQua.getMoneyHaiQua(false)+""), idNpc, new short[menu.length], 0);
						player.sendMessage(msg); 
					}else{
						if(MapHaiQua.isStartHaiQua){
							if(player.pk > -1){
								player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.getIdCharNpc(idNpc), 
										"Không thể vào Tiên Lâm khi đang ở trạng thái chiến đấu", Actor.CAT_PLAYER));
								return;
							}
							if(MapHaiQua.hMemberReg.get(player.userID)!=null){
								Map map_cho = RealController.mapList.get(ID_MAP_CHO_HAI_QUA);
								int pos[] = Char.POS_MAP_CHO_HAI_QUA[Map.r.nextInt(Char.POS_MAP_CHO_HAI_QUA.length)];
								map_cho.move2Map(player, pos[0]+ Map.r.nextInt(2), pos[1]+ Map.r.nextInt(2), map_cho.mapId, -1);
								player.calculateAttrib(false);
							}else{
								player.sendMessage(MessageCreator.createServerNotifyWhite("Báo danh đã kết thúc. Hãy tham gia vào lúc khác"));
							}	
						}else{
							if(MapHaiQua.hMemberReg.get(player.userID)==null){// chua dang ky
								player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể đăng ký từ 9h-9h30", ""));
							}else
								player.sendMessage(MessageCreator.createServerAlertMessage("Hoạt động chưa diễn ra. Hãy quay lại sau", ""));
						}
					}
				}else{
					if(player.getClan() == null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Người chơi không có bang hội không thể tham gia giải cứu thụ thần"));
						return;
					}
					if(idOptionMenu == 0){
						if(player.getLuong() < MapHaiQua.getMoneyHaiQua(true) && player.getLuongLock() < MapHaiQua.getMoneyHaiQua(true)){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
						MapHaiQua.playerRegHaiQua(player,true);

					}else{
						if(player.getxu() < MapHaiQua.getMoneyHaiQua(false)){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
						MapHaiQua.playerRegHaiQua(player,false);
					}
				}
				
				break;
			case RequestNPCInfoHandler.NPC_TIEU_DOI_TRUONG_LANG:
				if(idMenu == 0){
					if(idOptionMenu == 0){
						if(isStartDauTruongTuDo()){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_TIEU_DOI_TRUONG_LANG, "Chỉ có thể đổi điểm khi đấu trường kết thúc.", Actor.CAT_NPC));
							return;
						}
						CharDauTruongTuDo cdt=CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.get(player.charDBID);
						if(cdt==null){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_TIEU_DOI_TRUONG_LANG, "Hãy tham gia Đấu trường tự do và đạt được điểm số để đổi quà nhé.", Actor.CAT_NPC));
							return;
						}
						player.doReceiveGiftDauTruongTuDo();
					}else if(idOptionMenu == 1){
						String menu[] = {"Truyền tống đấu trường","Nhận quà","Đăng ký"};						
						Message msg = MessageCreator.createMsgMenu(menu, idNpc, 1,"Sinh Tử Cốc là nơi anh hùng hào kiệt thể hiện bản thân",idNpc,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 2){
						if(Map.getAllItemNpcByID(player, idNpc).size()>0){
							Vector all[] = {getAllItemNpcByID(player, idNpc)};
							player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hết hàng"));
						}
					}
				}else if(idMenu == 1){
					if(idOptionMenu == 0){
						if(MapSinhTu.timeReg()){
							if(MapSinhTu.playerReg.get(player.charDBID) != null){
								int[][] pos = {{38,11},{38,19},{25,12},{25,18},{11,18},{11,11},{16,15},{32,15},{25,15}};
								int index = r.nextInt(pos.length);
								move2Map(player, pos[index][0]+Util5L.getRandomMinMax(-3, 3), pos[index][1]+Util5L.getRandomMinMax(-3, 3), 107,-1);
								if(player.idParty > -1){
									Party party=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
									party.removeMember(player);
								}
								player.calculateAttrib(false);
								return;
							}
							player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa đăng ký"));
						}else if(MapSinhTu.dangdienra)
							player.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đài đang diễn ra, không thể vào đấu trường"));
						else
							player.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đài chưa diễn ra, không thể vào đấu trường"));
					}else if(idOptionMenu == 1){
						String rank ="";
						CharSinhTu c = ALL_CHAR_SINH_TU.get(player.charDBID);
						if(c == null){
							rank = "Ngươi chưa tham gia. sao lại đòi nhận thưởng?";
						}else{
							if(c.getRank() == -1){
								rank = "Ngươi chưa tham gia. sao lại đòi nhận thưởng?";
							}else{
								rank = "Bằng hữu đạt danh hiệu";
								if(c.getRank() == MapSinhTu.TOP11)
									rank += " hảo thủ";
								else if(c.getRank() == MapSinhTu.TOP10)
									rank += " thập đại cao thủ";
								else if(c.getRank() == MapSinhTu.TOP5)
									rank += " ngũ đại cao thủ";
								else if(c.getRank() == MapSinhTu.TOP3)
									rank += " tam tuyệt nhân";
								else if(c.getRank() == MapSinhTu.AQUAN)
									rank += " Nhị lang quân";
								else rank += " Thiên hạ đệ nhất";
								rank +=" trong lần thi đấu trước. Giết hạ "+c.getLienTram();
								if(MapSinhTu.isTimeTest()){
									rank += ". Điểm tích lũy test "+c.getPointTest();
								}
							}
						}
						String menu[] = {"Quà chung cuộc","Quà cao thủ"};
						Message msg = MessageCreator.createMsgMenu(menu, idNpc, 2,rank,idNpc,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 2){
						MapSinhTu.RegSinhTuLd(player);
					}
				}else if(idMenu == 2){
					if(MapSinhTu.isTimeTest()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Đang trong thời gian test. Hãy nhận thưởng sau", ""));
						return;
					}
					if(idOptionMenu == 0){
						CharSinhTu c = ALL_CHAR_SINH_TU.get(player.charDBID);
						if(c!=null){
							if(c.getRank() == MapSinhTu.REDEEDED){
								player.sendMessage(MessageCreator.createServerAlertMessage("Ngươi đã nhận thưởng. Đừng quá tham lam", ""));
								return;
							}
						}else{
							player.sendMessage(MessageCreator.createServerAlertMessage("Ngươi chưa tham gia sinh tử lôi đài. Không có phần thưởng cho ngươi", ""));
							return;
						}
						player.RedeemSinhTuCoc();
					}else if(idOptionMenu ==1){
						CharSinhTu c = ALL_CHAR_SINH_TU.get(player.charDBID);
						if(c!=null && c.getRank() != -1){
							if(c.getLienTram() == 0){
								player.sendMessage(MessageCreator.createServerAlertMessage("Đã nhận thưởng. Hãy tham gia lần tiếp theo để nhận thưởng nhiều hơn", ""));
								return;
							}
							player.nhanqualientramLD();
						}else{
							player.sendMessage(MessageCreator.createServerAlertMessage("Hãy tham gia sinh tử lôi đài để nhận phần thưởng giá trị", ""));
						}
					}
				}
				
				break;
			case RequestNPCInfoHandler.NPC_THU_KHO:
				if(idMenu==0){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgNpcShop(idNpc, Text.RUONG_DO, new Vector[]{player.getAllItemBag()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}else if(idOptionMenu==1){// mo rong ruong 200l 20 o
						if(player.total_bag>20){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MAX_O_RUONG, ""));
							return;// da mo rong roi
						}
						player.sendMessage(MessageCreator.createMsgPopUp(idNpc, MessageCreator.OK_CONFIRM_MO_RONG_KHO,Text.TEXT_CONFIRM_MO_RONG_KHO));
//						player.doMoRongRuong();
					}else if(idOptionMenu==2){// dat mkr
						if(!player.matkhauruong.equals("")){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_DAT_MKR, ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{Text.MKR,Text.NHAP_LAI+" "+Text.MKR,Text.MKR2,Text.NHAP_LAI+" "+Text.MKR2}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY},Text.MKR, Text.MKR, ""));
					}else if(idOptionMenu==3){// doi mkr
						if(player.matkhauruong.equals("")){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_DAT_MKR, ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 1, new String[]{Text.MKR2}, new int[]{MessageCreator.TYPE_ANY},Text.MKR2, Text.MKR2, ""));
					}else if(idOptionMenu==4){// xoa mkr
						if(player.matkhauruong.equals("")){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_DAT_MKR, ""));
							return;
						}
						if(player.resetMkr>0){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.RESET_MKR_SAU.replace("#", player.resetMkr+""), ""));
							return;
						}
						if(player.getLuong()<2){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
							return;
						}
						player.subLuong(2);
						player.matkhauruong="";
						player.resetMkr=7;
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_XOA_MKR, ""));
					}
				}
				break;
			/*case RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG:
				if(!isMapLanhDiaBang())
					return;
				Clan cl=player.getClan();
				if(cl!=null){
					if(idMenu==0){
						if(idOptionMenu==0)
							player.sendMessage(MessageCreator.createMsgNpcShop(NPC_THU_KHO_BANG, Text.RUONG_DO, new Vector[]{cl.getAllItemBag()}, false, Actor.CAT_NPC,false));
					}
					
				}
				break;*/
			case RequestNPCInfoHandler.NPC_MA_CHU_NGOC:
			case RequestNPCInfoHandler.NPC_THAC_DUNG_CHI:
			case RequestNPCInfoHandler.NPC_GIAC_VIEN:
			case RequestNPCInfoHandler.NPC_HONG_TO_TO:
			case RequestNPCInfoHandler.NPC_TO_MIEN:
				if(!Map.onpp){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng đang phát triển"));
					return;
				}
//				if(player.classID==0&&idNpc!=RequestNPCInfoHandler.NPC_GIAC_VIEN
//				||player.classID==1&&idNpc!=RequestNPCInfoHandler.NPC_THAC_DUNG_CHI
//				||player.classID==2&&idNpc!=RequestNPCInfoHandler.NPC_TO_MIEN
//				||player.classID==3&&idNpc!=RequestNPCInfoHandler.NPC_HONG_TO_TO
//				||player.classID==4&&idNpc!=RequestNPCInfoHandler.NPC_MA_CHU_NGOC){
//					player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hãy về gặp "+RequestNPCInfoHandler.getNameNpc(idNpc)+" để biết thêm thông tin nhé.", Actor.CAT_NPC));
//					return;
//				}
				if(idMenu == 0){
					if(idOptionMenu == 0){
						player.sendNguyenLieuGhepPhiPhong();
						if(idNpc == RequestNPCInfoHandler.NPC_MA_CHU_NGOC)
							player.typepp = 4;
						else if(idNpc == RequestNPCInfoHandler.NPC_THAC_DUNG_CHI)
							player.typepp = 3;
						else if(idNpc == RequestNPCInfoHandler.NPC_GIAC_VIEN)
							player.typepp = 2;
						else if(idNpc == RequestNPCInfoHandler.NPC_HONG_TO_TO)
							player.typepp = 0;
						else if(idNpc == RequestNPCInfoHandler.NPC_TO_MIEN)
							player.typepp = 1;
					}
					else if(idOptionMenu == 1){
						player.sendNguyeLieuNangCapPP((short)0,(byte)0,0);
					}
					else if(idOptionMenu  == 2)
						player.doThaoPP();
					else if(idOptionMenu == 3){
						if(Map.getAllItemNpcByID(player, idNpc).size()>0){
							Vector all[] = {getAllItemNpcByID(player, idNpc)};
							player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hết hàng"));
						}
					}else if(idOptionMenu == 4){
//						if(Map.isAdminTest){
							String menu[] = {"Cải tạo cơ bản","Cải tạo dòng đặc biệt","Cải tạo dòng thường","Sửa phi phong"};
							Message msg = MessageCreator.createMsgMenu(menu, idNpc, 1,"Cải tạo đặc biệt cần vật phẩm theo yêu cầu và 100 lượng",idNpc,new short[menu.length],0);
							player.sendMessage(msg);
							return;
//						}
//						if(player.getLuong() < Item.MONEY_ROLLING_OPTION_PP){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.NOT_ENOUGH_MONEY+".Chi phí là 100 lượng", Char.CAT_NPC));
//							return;
//						}
//						Actor pp = player.allItem[Char.PLACE_WEARING][Char.POS_PHI_PHONG];
//						if(pp == null){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.WEAR_ON_PP, Char.CAT_NPC));
//							return;
//						}
//						if(pp.SoLanCoTheRandom() <= 0){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc, Text.PP_CANT_CAI_TAO, Char.CAT_NPC));
//							return;
//						}
//						if(pp.isPhiPhongWC())
//							return;
//						if(pp.getOption(NameOptionItem.TIME_TO_UPGRADE)!=null){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.PP_IN_TIME_UPGRADE_CANT_USE, Char.CAT_NPC));
//							return;
//						}
//						String info = "Cải tạo phi phong thay đổi ngẫu nhiên toàn bộ thuộc tính phi phong. Chi phí "+ Item.MONEY_ROLLING_OPTION_PP +"lượng. Ngươi có đồng ý?";
//						player.sendMessage(MessageCreator.createMsgPopUp(idNpc, MessageCreator.OK_CONFIRM_CAI_TAO_PP, info));
					}
				}else if(idMenu == 1){
					if(idOptionMenu == 0){
						if(player.getLuong() < Item.MONEY_ROLLING_OPTION_PP){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.NOT_ENOUGH_MONEY+".Chi phí là 100 lượng", Char.CAT_NPC));
							return;
						}
						Actor pp = player.allItem[Char.PLACE_WEARING][Char.POS_PHI_PHONG];
						if(pp == null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.WEAR_ON_PP, Char.CAT_NPC));
							return;
						}
						if(pp.SoLanCoTheRandom() <= 0){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, Text.PP_CANT_CAI_TAO, Char.CAT_NPC));
							return;
						}
						if(pp.isPhiPhongWC())
							return;
						if(pp.getOption(NameOptionItem.TIME_TO_UPGRADE)!=null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.PP_IN_TIME_UPGRADE_CANT_USE, Char.CAT_NPC));
							return;
						}
						String info = "Cải tạo phi phong thay đổi ngẫu nhiên toàn bộ thuộc tính phi phong. Chi phí "+ Item.MONEY_ROLLING_OPTION_PP +"lượng. Ngươi có đồng ý?";
						player.sendMessage(MessageCreator.createMsgPopUp(idNpc, MessageCreator.OK_CONFIRM_CAI_TAO_PP, info));
					}else if(idOptionMenu == 1){
						player.sendNguyeLieuCaiTaoPPDacBiet(null,Char.CAI_TAO_PP_DAC_BIET);
						return;
					}else if(idOptionMenu == 2){
						player.sendNguyeLieuCaiTaoPPDacBiet(null,Char.CAI_TAO_PP_THUONG);
						return;
					}else if(idOptionMenu == 3){
						player.sendNguyeLieuCaiTaoPPDacBiet(null,Char.SUA_PP);
						return;
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_MA_CHU_LAO_LAO:
			case RequestNPCInfoHandler.NPC_PHUONG_TANG_DU:
			case RequestNPCInfoHandler.NPC_HOI_MINH:
			case RequestNPCInfoHandler.NPC_NHAN_PHA_NGUYET:
			case RequestNPCInfoHandler.NPC_TRAN_TU_GIA:
				if(player.classID==0&&idNpc!=RequestNPCInfoHandler.NPC_HOI_MINH
				||player.classID==1&&idNpc!=RequestNPCInfoHandler.NPC_PHUONG_TANG_DU
				||player.classID==2&&idNpc!=RequestNPCInfoHandler.NPC_NHAN_PHA_NGUYET
				||player.classID==3&&idNpc!=RequestNPCInfoHandler.NPC_TRAN_TU_GIA
				||player.classID==4&&idNpc!=RequestNPCInfoHandler.NPC_MA_CHU_LAO_LAO){
					player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hãy về gặp "+RequestNPCInfoHandler.getNameNpc(RequestNPCInfoHandler.getIdNpc_CreateAn(player))+" để biết thêm thông tin nhé.", Actor.CAT_NPC));
					return;
				}
				if(idMenu == 0){
					if(idOptionMenu == 0){
						String[]menu = new String[]{Text.createAN_HV,Text.createAN_TL,Text.createAN_BH,Text.createAN_CT};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,Text.INFO_NPC_AN,idNpc,new short[menu.length],0));	
					}else if(idOptionMenu == 1){
//						if(true){
//							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_NANG_DANG_PHAT_TRIEN, ""));
//							return;
//						}
						player.UPGRADE_TYPE = 2;
						player.sendGem2Upgrade(player.UPGRADE_TYPE);
					}else if(idOptionMenu == 2){
						/*if(true){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_NANG_DANG_PHAT_TRIEN, ""));
							return;
						}*/
						player.doThaoAn();
					}else if(idOptionMenu == 3){
						player.sendMessage(MessageCreator.createMsgNpcShop(idNpc, data.Text.SHOP, new Vector[]{allItemShopAn}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}
				}else if(idMenu == 1){
					String[]menu = new String[]{Text.AN_TRANG,Text.AN_XANH,Text.AN_VANG,Text.AN_TIM,Text.AN_CAM};
					player.loaiGhepAn = idOptionMenu;// loai an muon ghep
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 2,Text.INFO_NPC_AN,idNpc,new short[menu.length],0));	
				}else if(idMenu == 2){
//					if(true){
//						player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_NANG_DANG_PHAT_TRIEN, ""));
//						return;
//					}
					player.colorAnTao = idOptionMenu;
					player.sendManhAn(player.loaiGhepAn,idOptionMenu);
				}
				break;
				
			case RequestNPCInfoHandler.NPC_DAT_NGO_DAI_SU:
			case RequestNPCInfoHandler.NPC_VO_THUONG_TU:
			case RequestNPCInfoHandler.NPC_TUYET_TRAN_SU_THAI:
			case RequestNPCInfoHandler.NPC_MA_THIEN_LANH:
			case RequestNPCInfoHandler.NPC_LONG_TIEU_PHONG:
				if(player.classID==0&&idNpc!=RequestNPCInfoHandler.NPC_DAT_NGO_DAI_SU
				||player.classID==1&&idNpc!=RequestNPCInfoHandler.NPC_LONG_TIEU_PHONG
				||player.classID==2&&idNpc!=RequestNPCInfoHandler.NPC_TUYET_TRAN_SU_THAI
				||player.classID==3&&idNpc!=RequestNPCInfoHandler.NPC_VO_THUONG_TU
				||player.classID==4&&idNpc!=RequestNPCInfoHandler.NPC_MA_THIEN_LANH
						){
					player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hãy về gặp Chưởng môn của ngươi để biết thêm thông tin nhé.", Actor.CAT_NPC));
					return;
				}
				if(idMenu==0){
					if(idOptionMenu==0){// đăng ký lôi đài
						if(isFinishLoiDai()){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Giải đấu đã kết thúc. Hãy chăm chỉ tập luyện chờ đến giải đấu tiếp theo nhé.", Actor.CAT_NPC));
							return;
						}
						if(player.lvDetail.lv<30){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hãy chăm chỉ tập luyện đạt đến cấp độ 30 rồi đến gặp ta nhé.", Actor.CAT_NPC));
							return;
						}
						int level=player.lvDetail.lv;
//						if(level>=80)
//							level=70;
						int index=level/10-3;
						if(player.nhomThidau>-1)
							index=player.nhomThidau;
						if(ALL_CHAR_LOI_DAI.get(index).get(player.charDBID)!=null){
							if(player.nhomThidau==-1)
								player.nhomThidau=(byte)index;
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đã đăng ký tham gia rồi thì hãy chăm chỉ tập luyện để có thể giành được chức vô địch làm rạng danh cho môn phái của mình nhé", Actor.CAT_NPC));
							return;
						}
						player.nhomThidau=(byte)index;
						CharThiDau c=new CharThiDau(player.charname,player.lvDetail.lv,player.charDBID);
						c.nhom=index;
						ALL_CHAR_LOI_DAI.get(index).put(player.charDBID, c);
						player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đăng ký thành công.Hãy chăm chỉ tập luyện để có thể giành được chức vô địch làm rạng danh cho môn phái của mình nhé.", Actor.CAT_NPC));
						Database.instance.doAddCharThachDau(c,index,true);
						Database.instance.saveOrtherLog("", player.charname, "dang ky loi dai", "regloidai");
					}else if(idOptionMenu==1){// vao khu vuc cho
						if(isFinishLoiDai()){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Giải đấu đã kết thúc. Hãy chăm chỉ tập luyện chờ đến giải đấu tiếp theo nhé.", Actor.CAT_NPC));
							return;
						}
						//
						if(player.nhomThidau==-1){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Khu vực chỉ dành cho người đã đăng ký lôi đài.", Actor.CAT_NPC));	
							return;
						}
						int pos[][]={
								{21,44},
								{28,44},
								{24,46},
								{13,40},
								{8,29},
								{12,23},
								{27,20},
								{35,16},
								{36,20}
						};
						int index=r.nextInt(pos.length);
						player.map.move2Map(player, pos[index][0], pos[index][1], 50, -1);
					}else if(idOptionMenu==2){
						if(ChienTruongBang.checkTimeBaoDanh()||MapMineral.isChienTruongDienRa){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể đi Ngũ Hành Sơn vào thời gian này"));
							return;
						}
						if(player.lvDetail.lv<30){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hãy chăm chỉ tập luyện đạt đến cấp độ 30 rồi đến gặp ta nhé.", Actor.CAT_NPC));
							return;
						}
						int time=player.getTimeInNguHanhSon();
						if(time==-1){// ko cho phep vao
							player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã hết lượt vào ngũ hành sơn"));
							return;
						}else if(time>0){
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Thời gian còn lại trong Ngũ Hành Sơn là "+Util5L.converSecon2hours(time)));
							player.oldMapid=(short)player.map.mapId;
							player.oldX=(short)(player.x/Map.size);
							player.oldY=(short)(player.y/Map.size);
							player.map.move2Map(player, 26, 27, 68, -1);
							return;
						}else{
							if(player.getLuong()<Char.getPriceRegNguHanhSon() && player.getLuongLock() < Char.getPriceRegNguHanhSon()){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn phải có "+Char.getPriceRegNguHanhSon()+" lượng mới có thể vào Ngũ Hành Sơn"));
								return;
							}
							// gui thong bao muon vao hay khong
							player.sendMessage(MessageCreator.createMsgPopUp(idNpc, MessageCreator.OK_CONFIRM_JOIN_NHS, Text.JOIN_NHS.replaceAll("#", Char.getPriceRegNguHanhSon()+"")));
						}
					}else if(idOptionMenu==3){
						if(player.nhomThidau==-1||!isFinishLoiDai()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hãy cố gắng tập luyện, tham gia Lôi Đài và giành được điểm thật cao để đổi những món quà có giá trị.", ""));
							return;
						}
						
						CharThiDau c=ALL_CHAR_LOI_DAI.get(player.nhomThidau).get(player.charDBID);
						if(c!=null){
							if(c.point<15){
								player.sendMessage(MessageCreator.createServerAlertMessage("Ngươi phải đạt được ít nhất 15 điểm Lôi Đài mới có thể đổi quà.", ""));
								return;
							}
							if(c.point>=400){
								doRedeemGiftLoiDai(player,3);
							}else if(c.point>=250){
								doRedeemGiftLoiDai(player,2);
							}else if(c.point>=90){
								doRedeemGiftLoiDai(player,1);
							}else if(c.point>=15){
								doRedeemGiftLoiDai(player,0);
							}
						}else {
							player.sendMessage(MessageCreator.createServerAlertMessage("Hãy cố gắng tập luyện, tham gia Lôi Đài và giành được điểm thật cao để đổi những món quà có giá trị.", ""));
						}
//						String menu[]=new String[]{"15 Điểm","90 Điểm","250 Điểm","400 Điểm"};
//						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,"Chọn mốc điểm muốn đổi.",idNpc,new short[menu.length],0));
					}else if(idOptionMenu==4){// nhan qua loi dai
						if(player.receiveGiftLoiDai==-1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không đạt top. Hãy cố gắng tập luyện để đạt được top Lôi Đài và dành những phần quà hấp dẫn.", ""));
							return;
						}
						/*if(player.nhomThidau==-1||!isFinishLoiDai()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Hãy cố gắng tập luyện, tham gia Lôi Đài và giành được điểm thật cao để có thể vào đạt top nhé.", ""));
							return;
						}*/
						player.doReceiveGiftLoiDai(player.receiveGiftLoiDai);
					}
					else{
						// đăng ký đại hội võ lâm
//						if(player.lvDetail.lv<40){
//							return;
//						}
//						if(ALL_CHAR_DAI_HOI_VO_LAM.get(player.charDBID)!=null){
//							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Hãy chăm chỉ tập luyện để có thể giành được chức vô địch làm rạng danh cho môn phái của mình nhé", Actor.CAT_NPC));
//							return;
//						}
//						CharThiDau c=new CharThiDau(player.charname,player.lvDetail.lv,player.charDBID);
//						ALL_CHAR_DAI_HOI_VO_LAM.put(player.charDBID,c);
//						player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đăng ký thành công.Hãy chăm chỉ tập luyện để có thể giành được chức vô địch làm rạng danh cho môn phái của mình nhé.", Actor.CAT_NPC));
//						Database.instance.doAddCharThachDauFree(c);
//						Database.instance.saveOrtherLog("", player.charname, "dang ky dai hoi vo lam", "regdaihoi");
					}
				}/*else if(idMenu==1){
					doRedeemGiftLoiDai(player,idOptionMenu);
				}*/
				break;
			case RequestNPCInfoHandler.NPC_CLAN_J2ME:
				clan = Clan.ALL_CLAN.get(player.idClan);
				if(clan!=null){
					player.doSelectOptionClan(idOptionMenu,0,idMenu);
				}
				break;
			case RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU:
				/*if(true){
					player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang bảo trì", ""));
					return;
				}*/
				if(idMenu==0){
					if(idOptionMenu==0){
						if(/*player.getSession().isAndroidStore()||*/player.getSession().isIphoneStore()||player.getSession().isIphone()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không thể sử dụng chức năng này. Xin truy cập diễn đàn trò chơi để biết thêm chi tiết", ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{Text.MENU_SOSERI,Text.MENU_MATHE}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, Text.NAP_TIEN, Text.NAP_TIEN, ""));
					}else if(idOptionMenu==1){// nhan qua hang ngay
						String[]menu=new String[]{Text.QUA_HANG_NGAY,Text.NHAN_QUA+"(7n)",Text.QUA_BANG_HOI,Text.QUA_LEVEL};
						player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU, 4,"Chọn quà muốn nhận nào ?",RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU,new short[menu.length],0));
						
						/*if(player.canReceiveDailyGift()>-1){
							player.doReceiveGiftDaily();
						}else {
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}*/
					}
					/*else if(idOptionMenu==2){// qua 7 ngay
						if(player.canReceiveGift7Day()){
							player.doReceiveGift7Day();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}
					else if(idOptionMenu==3){// qua bc
						if(player.canReceiveGiftClan()&&player.chucvu_clan==Clan.BANG_CHU){
							player.doReceiveGiftBC();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}else if(idOptionMenu==4){// qua pb
						if(player.canReceiveGiftClan()&&player.chucvu_clan==Clan.PHO_BANG_CHU){
							player.doReceiveGiftPB();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}else if(idOptionMenu==5){// qua tl
						if(player.canReceiveGiftClan()&&player.chucvu_clan==Clan.TRUONG_LAO){
							player.doReceiveGiftTL();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}else if(idOptionMenu==6){// qua 35
						if(player.lvDetail.lv>=55||player.rcvGift35!=0||player.lvDetail.lv<35){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANOT_NHAN_QUA_LEVEL.replace("#", "35")));
							return;
						}
						player.addGiftLevel(35);
					}else if(idOptionMenu==7){// qua 55
						if(player.lvDetail.lv>=75||player.rcvGift55>=2||player.lvDetail.lv<55){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANOT_NHAN_QUA_LEVEL.replace("#", "55")));
							return;
						}
						player.addGiftLevel(55);
					}else if(idOptionMenu==8){// qua 75
						if(player.rcvGift75!=0||player.lvDetail.lv<75){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANOT_NHAN_QUA_LEVEL.replace("#", "75")));
							return;
						}
						player.addGiftLevel(75);
					}*/
					else if(idOptionMenu==2){// ma qua tang
						/*if(player.getSession().isAndroidStore()||player.getSession().isIphoneStore()){// tang luong cho nguoi khac ban ios, androi store
							player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_TANG_LUONG_CHO_NGUOI_KHAC, 0, new String[]{"Tên người nhận","Số vé tặng"}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_NUMBER}, "Tặng lượng", "Tặng lượng", ""));
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng"));
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Để nạp tiền, vui lòng đăng nhập vào diễn đàn trò chơi."));
							return;
						}*/
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 1, new String[]{Text.MA_QUA_TANG}, new int[]{MessageCreator.TYPE_ANY}, "Ok", Text.MA_QUA_TANG, ""));
					}else if(idOptionMenu==3){// kim cuong
						if(player.isCharAo()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vui lòng xác thực nhân vật để có thể sử dụng chức năng này", ""));
							return;
						}
						if(player.getSession().isIphoneStore()){
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng"));
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Để nạp tiền, vui lòng đăng nhập vào diễn đàn trò chơi."));
							// vong xoay may man thuong
							String menuINfo[]={Text.INFO,Text.JOIN,Text.HELP};
							player.sendMessage(MessageCreator.createMsgMenu(menuINfo,idNpc, 7,"Tham gia vòng xoay may mắn để thử vận may nhé.",idNpc,new short[menuINfo.length],0));
							return;
						}
						String []menu=new String[]{Text.CHANGE_KIM_CUONG,Text.TANG_KIM_CUONG,Text.XEM_KIM_CUONG,Text.NAP_KIM_CUONG,Text.HUONG_DAN};	
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,"Kim cương có thể dùng đổi sang lượng hoặc gửi tặng",idNpc,new short[menu.length],0));
					}else if(idOptionMenu==4){
						if(player.isCharAo()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vui lòng xác thực nhân vật để có thể sử dụng chức năng này", ""));
							return;
						}
						if(player.getSession().isIphoneStore()){
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng"));
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Để nạp tiền, vui lòng đăng nhập vào diễn đàn trò chơi."));
							// vong xoay man man vip
							String menuINfo[]={Text.INFO,Text.JOIN,Text.HELP};
							player.sendMessage(MessageCreator.createMsgMenu(menuINfo,idNpc, 8,"Tham gia vòng xoay may mắn để thử vận may nhé.",idNpc,new short[menuINfo.length],0));
							return;
						}
						String menusms[]={"Nạp 20k","Nạp 50k","Nạp 100k"};
						player.sendMessage(MessageCreator.createMsgMenu(menusms,idNpc, 3,"Nạp 20k được 22 lượng: VNN G2 NAP20 KL-tennhanvat\nNạp 50k được 60 lượng: VNN G2 NAP50 KL-tennhanvat\nNạp 100k được 130 lượng: VNN G2 NAP100 KL-tennhanvat",idNpc,new short[menusms.length],0));
					}else if(idOptionMenu==5){
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_TANG_LUONG_CHO_NGUOI_KHAC, 0, new String[]{"Tên người nhận","Số vé tặng"}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_NUMBER}, "Tặng lượng", "Tặng lượng", ""));
					}else if(idOptionMenu==6){// vong xoay may man thuong
						String menuINfo[]={Text.INFO,Text.JOIN,Text.HELP};
						player.sendMessage(MessageCreator.createMsgMenu(menuINfo,idNpc, 7,"Tham gia vòng xoay may mắn để thử vận may nhé.",idNpc,new short[menuINfo.length],0));
						return;
					}else if(idOptionMenu==7){// vong xoay may man vip
						String menuINfo[]={Text.INFO,Text.JOIN,Text.HELP};
						player.sendMessage(MessageCreator.createMsgMenu(menuINfo,idNpc, 8,"Tham gia vòng xoay may mắn để thử vận may nhé.",idNpc,new short[menuINfo.length],0));
						return;
					}else if(idOptionMenu==8){
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 7, new String[]{"Giftcode"}, new int[]{MessageCreator.TYPE_ANY}, "Nhập code", "Nhập code", ""));
					}
				}else if(idMenu == 1){
					if(player.isCharAo()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Vui lòng xác thực nhân vật để có thể sử dụng chức năng này", ""));
						return;
					}
					
					if(idOptionMenu == 0){ // doi phieu qua tang
						String menu[]={
								"10 kc -> 13 Lượng",
								"20 kc -> 32 Lượng",
								"50 kc -> 91 Lượng",
								"100 kc -> 195 Lượng",
								"500 kc -> 1430 Lượng",
								"1000 kc -> 3250 Lượng"
								};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 2,"Kim cương có thể dùng đổi sang lượng hoặc gửi tặng",idNpc,new short[menu.length],0));
					}else if(idOptionMenu == 1){ // gui phieu qua tang
						// kiem tra xem co dang trong trang thai giao dich ko, co thi stop
						CharChuyenPhieuQua c=ALL_CHAR_CHUYEN_KIM_CUONG.get(player.charname);
						if(c!=null){
							if(!c.isTimeOver()){
								player.sendMessage(MessageCreator.createServerAlertMessage("Bạn đang chờ hoàn thành tặng Kim cương. Xin thử lại sau", ""));
								return;
							}else{
								ALL_CHAR_CHUYEN_KIM_CUONG.remove(player.charname);
							}
						}
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 2, new String[]{Text.NGUOI_NHAN,Text.SO_LUONG_KIM_CUONG}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_NUMBER}, Text.TANG_KIM_CUONG, Text.TANG_KIM_CUONG, ""));
					}else if(idOptionMenu==2){// xem phieu qua tang
						String url="http://27.0.14.41/PQ/xemPQ.php?gameid="+TeamServer.getGameIDNapTien()+"&accountname="+player.getSession().username+"&userid="+player.userID;
						String info=Net.getHttp(url);
						player.sendMessage(MessageCreator.createServerAlertMessage(info,""));
					}else if(idOptionMenu==3){// nap phieu qua tang
						if(/*player.getSession().isAndroidStore()||*/player.getSession().isIphoneStore()||player.getSession().isIphone()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không thể sử dụng chức năng này. Xin truy cập diễn đàn trò chơi để biết thêm chi tiết", ""));
							return;
						}
						String hoten=URLEncoder.encode(player.getSession().username,"UTF-8");
						String url="http://27.0.14.41/PQ/laymaPQ.php?gameid="+TeamServer.getGameIDNapTien()+"&accountname="+player.getSession().username+"&userid="+player.userID+"&hoten="+hoten+"&diachi="+player.charname+"&cmnd="+player.classID;
						String info=Net.getHttpKimCuong(url);
						player.sendMessage(MessageCreator.createServerAlertMessage(info, ""));
						Database.instance.saveOrtherLog("", player.charname, "tao don hang nap km voi ten "+hoten+", dia chi: "+player.charname+", cmnd: "+player.classID, "taodonhang");
//						player.sendMessage(MessageCreator.createMsgInputText(idNpc,3, new String[]{Text.TEN_TK_NGUOI_GUI,Text.DIA_CHI,Text.CMND}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, "Nạp Kim Cương", Text.NAP_KIM_CUONG, ""));
					}else if(idOptionMenu==4){// huong dan
						Vector<InfoAlertSystem>allInfoalert=new Vector<InfoAlertSystem>();
						InfoAlertSystem info=new InfoAlertSystem();
						info.title="Kim Cương của Ngũ long tranh bá!";
						info.option.add("1. KIM CƯƠNG dùng để làm gì?");
						info.option.add("- Kim Cương dùng để chuyển sang Lượng"); 
						info.option.add("2. Dùng Kim Cương có lợi gì hơn so với nạp thẻ Mobi Vina Viettel?");
						info.option.add("- Được nhiều Lượng hơn.");
						info.option.add("- Thẻ cào 100k được 150 lượng, nhưng 100 Kim Cương được 195 lượng.");
						info.option.add("3. Làm sao để có Kim Cương");
						info.option.add("- Vào mục Tạo Đơn Hàng, tạo 1 cái, có được 1 cái mã số đơn hàng.");
						info.option.add("- Chuyển tiền qua đường ngân hàng cho TeaMobi kèm theo mã đơn hàng.");
						info.option.add("- Chờ từ 1 đến 2 ngày làm việc sẽ nhận được Kim Cương.");
						info.option.add("4. Bao nhiêu tiền VND để mua 1 Kim Cương?");
						info.option.add("- Cứ 1k VND bạn sẽ có 1 Kim Cương.");
						info.option.add("- Cứ 1tr VND bạn sẽ có 1000 Kim Cương.");
						info.option.add("- TeaMobi chỉ nhận bán 1 lần 500k VND trở lên.");
						info.option.add("5. Chuyển kim cương cho người khác được không?");
						info.option.add("- Các nhân vật cùng 1 tài khoản đăng nhập của Ngũ long sẽ có thể dùng chung Kim Cương.");
						info.option.add("- Có thể chuyển Kim Cương cho Nhận Vật của tài khoản khác ở cùng Máy Chủ.");
						info.option.add("6. Chỉ có thể mua Kim Cương bằng đường ngân hàng thôi sao?");
						info.option.add("- Đúng, bạn có thể ra ngân hàng để chuyển khoản, hoặc dùng Online Banking nếu có.");
						info.option.add("- Tuy nhiên, lưu ý những điều sau: RẤT QUAN TRỌNG:");
						info.option.add("a. Mỗi lần mua phải trên 500k VND thì TeaMobi mới bán Kim Cương cho bạn (nếu bạn mua nhiều hơn thì càng tốt).");
						info.option.add("b. Nếu bạn không sử dụng hết Kim Cương của mình, bạn có thể tặng cho người khác.");
						info.option.add("c. Khi chuyển tiền. Bạn lưu ý trong nội dung chuyển phải GHI ĐÚNG MÃ ĐƠN HÀNG. Nếu ghi sai, hoặc không ghi thì tiền của bạn sẽ bị mất.");
						info.option.add("d. Khi đăng ký đơn hàng, phần Họ Tên, phải ghi đúng TÊN CHỦ TÀI KHOẢN NGÂN HÀNG.");
						info.option.add("e. Với 1 mã đơn hàng, bạn chỉ dùng để chuyển khoản 1 lần. Nếu muốn chuyển thêm, hãy tạo một đơn hàng khác cách nhau 1 giờ.");
						info.option.add("7. Tôi đã đăng ký đơn hàng rồi, chuyển khoản rồi, phải làm gì đây?");
						info.option.add("- Bạn vui lòng chờ 1-2 ngày làm việc. Ngay khi TeaMobi nhận được tiền qua Ngân Hàng, bạn sẽ nhận được Kim Cương.");
						info.option.add("- Nếu sau 5 ngày, mà bạn vẫn chưa nhận được. Hãy ra ngân hàng để đảm bảo là họ đã chuyển tiền cho bạn.");
						info.option.add("- Nếu sau 1 tuần, bạn vẫn chưa nhận được. Hãy báo vào box báo lỗi trên Forum Ngũ long.");
						info.option.add("8. Bảng giá đổi từ Kim Cương sang Lượng?");
						info.option.add("- 10 Kim Cương --> 13 Lượng");
						info.option.add("- 20 Kim Cương --> 32 Lượng");
						info.option.add("- 50 Kim Cương --> 91 Lượng");
						info.option.add("- 100 Kim Cương --> 195 Lượng");
						info.option.add("- 500 Kim Cương --> 1430 Lượng");
						info.option.add("- 1000 Kim Cương --> 3250 Lượng");
						info.option.add("Có lợi hơn nạp thẻ cào rất nhiều phải không?");
						info.option.add("9. Tôi tạo đơn hàng rồi, nhưng tôi quên mất không ghi lại mã số đơnhàng, phải làm sao đây?");
						info.option.add("- Đáp: Bạn cứ vào mục Tạo Đơn Hàng mới, trong một giờ đầu tiên, trò chơi sẽ thông báo lại Mã Đơn Hàng cho bạn.");
						info.option.add("10. Hỏi: Tôi nhập sai Họ Tên / Địa Chỉ / CMND, có sao không?");
						info.option.add("- Không sao cả, nếu khi đi chuyển khoản bạn nhập nội dung chuyển khoản đúng Mã Đơn Hàng của bạn.");
						info.option.add("- Nhưng nếu bạn  nhập sai hoặc không nhập mã đơn hàng, và bạn lại nhập sai Họ Tên, Địa Chỉ, CMND -> Bạn sẽ mất tiền.");
						allInfoalert.add(info);
						MessageCreator.createListAlert(Text.SYSTEM,allInfoalert, player,-1);
					}
				}else if(idMenu==2){
					if(player.getSession().isIphoneStore()||player.getSession().isIphone()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không thể sử dụng chức năng này. Xin truy cập diễn đàn trò chơi để biết thêm chi tiết", ""));
						return;
					}
					if(player.isCharAo()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Vui lòng xác thực nhân vật để có thể sử dụng chức năng này", ""));
						return;
					}
					int sl[]={10,20,50,100,500,1000};
					doNapSMS(player, 0, "phieuqua", player.userID+"_"+sl[idOptionMenu]);
					Database.instance.saveOrtherLog("", player.charname, "gui doi kc qua luong: "+sl[idOptionMenu], "guidoikc");
					/*String url="http://27.0.14.41/PQ/napPQ.php?gameid="+TeamServer.getGameID()+"&server="+TeamServer.server+"&PQ="+sl[idOptionMenu]+"&charname="+player.charname+"&moneytype=luong";
					String info=Net.getHttp(url);
					player.sendMessage(MessageCreator.createServerAlertMessage(info,""));*/
				}else if(idMenu==3){
					if(player.getSession().isIphoneStore()||player.getSession().isIphone()){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không thể sử dụng chức năng này. Xin truy cập diễn đàn trò chơi để biết thêm chi tiết", ""));
						return;
					}
					String mn[]={"20k","50k","100k"};
					int luong[]={22,60,130};
					int s[]={20,50,100};
					String sms="VNN G13 NAP"+s[idOptionMenu]+" "+TeamServer.getNameServer()+"-"+player.charname;
					String infp="Bạn có muốn nạp "+mn[idOptionMenu]+" được "+luong[idOptionMenu]+" lượng không? Bấm Ok để gửi. Bạn cũng có thể soạn tay với nội dung "+sms+" gửi đến 9029";
					int tien[]={20000,50000,100000};
					String url="http://5ltb.com/forum/?sms=="+player.charname;
					/*if(player.getSession().isIPStoreJB()){
						url="sms:9029&body="+sms;
					}else if(player.getSession().isAndroid()){
						url="sms:9029?body="+sms;
					}*/
					player.sendMessage(MessageCreator.createServerAlertMessage(infp, url));
					Database.instance.saveOrtherLog( "", player.charname, "chon nap sms "+sms, "chonsms");
				}else if(idMenu==4){// nhận quà
					if(idOptionMenu==0){
						if(player.canReceiveDailyGift()>-1){
							player.doReceiveGiftDaily();
						}else {
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}
					else if(idOptionMenu==1){// qua 7 ngay
						if(player.canReceiveGift7Day()){
							player.doReceiveGift7Day();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}else if(idOptionMenu==2){// qua bang hoi
						String[]menu=new String[]{Text.NHAN_QUA+"(BC)",Text.NHAN_QUA+"(PB)",Text.NHAN_QUA+"(TL)"};
						player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU, 5,"Chọn quà muốn nhận nào ?",RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU,new short[menu.length],0));
					}else if(idOptionMenu==3){// qua level
						String[]menu=new String[]{Text.NHAN_QUA+"(35)",Text.NHAN_QUA+"(55)",Text.NHAN_QUA+"(75)"};
						player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU, 6,"Chọn quà muốn nhận nào ?",RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU,new short[menu.length],0));
					}
				}else if(idMenu==5){// qua bang hoi
					if(idOptionMenu==0){// qua bc
						if(player.canReceiveGiftClan()&&player.chucvu_clan==Clan.BANG_CHU){
							player.doReceiveGiftBC();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}else if(idOptionMenu==1){// qua pb
						if(player.canReceiveGiftClan()&&player.chucvu_clan==Clan.PHO_BANG_CHU){
							player.doReceiveGiftPB();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}else if(idOptionMenu==2){// qua tl
						if(player.canReceiveGiftClan()&&player.chucvu_clan==Clan.TRUONG_LAO){
							player.doReceiveGiftTL();
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Ngươi chưa đủ điều kiện để nhận quà."));
						}
					}
				}else if(idMenu==6){// qua cap do
					if(idOptionMenu==0){// qua 35
						if(player.lvDetail.lv>=55||player.rcvGift35!=0||player.lvDetail.lv<35){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANOT_NHAN_QUA_LEVEL.replace("#", "35")));
							return;
						}
						player.addGiftLevel(35);
					}else if(idOptionMenu==1){// qua 55
						if(player.lvDetail.lv>=75||player.rcvGift55>=2||player.lvDetail.lv<55){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANOT_NHAN_QUA_LEVEL.replace("#", "55")));
							return;
						}
						player.addGiftLevel(55);
					}else if(idOptionMenu==2){// qua 75
						if(player.rcvGift75!=0||player.lvDetail.lv<75){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CANOT_NHAN_QUA_LEVEL.replace("#", "75")));
							return;
						}
						player.addGiftLevel(75);
					}
				}else if(idMenu==7){// vong xoay may man
					if(idOptionMenu==0){// thong tin
						player.infoXoso(1);
					}else if(idOptionMenu==1){// tham gia
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 5, new String[]{Text.JOIN}, new int[]{MessageCreator.TYPE_NUMBER}, Text.JOIN, Text.JOIN, ""));
					}else if(idOptionMenu==2){// huong dan
						Vector<InfoAlertSystem>alert=new Vector<InfoAlertSystem>();
						alert.add(Text.HD_VONG_XOAY_MAY_MAN_LOW());
						MessageCreator.createListAlert(Text.SYSTEM, alert, player, -1);
					}
				}else if(idMenu==8){// vong xoay may man vip
					if(idOptionMenu==0){// thong tin
						player.infoXoso(0);
					}else if(idOptionMenu==1){// tham gia
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 6, new String[]{Text.JOIN}, new int[]{MessageCreator.TYPE_NUMBER}, Text.JOIN, Text.JOIN, ""));
					}else if(idOptionMenu==2){// huong dan
						Vector<InfoAlertSystem>alert=new Vector<InfoAlertSystem>();
						alert.add(Text.HD_VONG_XOAY_MAY_MAN());
						MessageCreator.createListAlert(Text.SYSTEM, alert, player, -1);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_TOP:
				doNpcTop(player,idNpc,idMenu,idOptionMenu);
				break;
			case RequestNPCInfoHandler.NPC_TIEU_LIEN:
				if(idMenu==0){
					if(idOptionMenu==0){
						if(player.getItemInInventoryByIDTemplate(ItemTemplate.VE_LAT_HINH,-1)==null){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn chưa có Vé thử vận may."));
							return;
						}
						if (player.getSlotInventory() < 3) {
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hành trang phải có tối thiểu 3 ô trống."));
							return;
						}
						if(!player.getSession().isVersion260()){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Vui lòng tải bản 260 trở lên để có thể sử dụng chức năng này"));
							return;
						}
						TOTAL_LAT_HINH++;
						if(TOTAL_LAT_HINH>=10000){
							Char.timeX2ExpServer=System.currentTimeMillis()+24*60*60000;
							TOTAL_LAT_HINH=0;
							Database.instance.updateTimeX2ExpLatHinh();
						}
						player.checkFinishQuestAnMay(QuestTemplate.TYPE_THU_VAN_MAY, 0, 0, 0);
						player.doUseItem(ItemTemplate.VE_LAT_HINH, 1,-1);
						player.countLatHinh=0;
						player.initItemLatHinh();
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TIEU_LIEN, "Thử vận may", new Vector[]{player.getItemLatHinh()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}else if(idOptionMenu==1){// đổi ngọc
						String menu[]=new String[]{Text.HOANG_NGOC,Text.HONG_NGOC,Text.LAM_NGOC,Text.LUC_BAO_NGOC,Text.KIM_CUONG_NGOC};
						player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_TIEU_LIEN, 1,Text.TIEU_LIEN_TALK,RequestNPCInfoHandler.NPC_TIEU_LIEN,new short[menu.length],0));
					}
				}else if(idMenu==1){
					if(idOptionMenu==0){
						doHoangNgoc(player);
					}else if(idOptionMenu==1){
						doHongNgoc(player);
					}else if(idOptionMenu==2){
						doLamNgoc(player);
					}else if(idOptionMenu==3){
						doLucBaoNgoc(player);
					}else if(idOptionMenu==4){
						doKimCuongNgoc(player);
					}
				}

				break;
			case RequestNPCInfoHandler.NPC_LAO_AN_MAY:
				if(idMenu==0){
					if(idOptionMenu==0)
						doLaoAnMay(player,idNpc,idMenu,idOptionMenu);
					else if(idOptionMenu == 1){
						player.redeemQuestChest();
//						String []menu=new String[]{"Nộp bóng","Đổi túi quà"};	
//						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,"Hiện tại ngươi có "+player.pointcuongnhiet+"điểm cuồng nhiệt.Tích lũy thật nhiều để đổi túi quà nhé",idNpc,new short[menu.length],0));
					}else if(idOptionMenu == 2){
						if(player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI]!=null){
							if(player.getSlotInventory()<=0){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
								return;
							}
							Item it = (Item) player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].clone();
							player.addItemInventory(it);
							player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI] = null;
							player.calculateAttrib(false);
							player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
							player.sendMessage(MessageCreator.createCharWearingMessage(player));
							player.sendCharInfo2Near();
							Database.instance.saveOrtherLog("", player.charname, "thao ngua "+it.getInfoSave(), "thaongua");
						}
					}else if(idOptionMenu==3){// cuong nhiet bong da
						String uname=player.getSession().username;
						try {
							if(Long.parseLong(uname)>0){
								StringBuilder urlstr=new StringBuilder("http://27.0.14.75/usersv/checkRegVT.php?game=28&uname=");
								urlstr.append(uname);
								String data[]=Char.split(Net.getHttp(urlstr.toString()), "|");
								int result=Integer.parseInt(getNumberFromString(data[0]));
								if(result==0){
									player.sendMessage(MessageCreator.createServerAlertMessage( "Tài khoản không đủ điều kiện nhận quà", ""));
								}else if(result==1){
									if(data[1].toLowerCase().equals("gtp8")){
										player.addXu(200000);
										StringBuilder stlog=new StringBuilder("Nhận được 200.000 xu");
										Database.instance.saveOrtherLog("", player.charname, stlog.toString()+" tu nhan qua data "+data[1], "quadata");
										Net.getHttp("http://27.0.14.75/usersv/confirmReceiveGifVT.php?uname="+uname+"&game=28");
										player.sendMessage(MessageCreator.createServerAlertMessage("Nhận được 200.000 xu", ""));
										player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
									}else if(data[1].toLowerCase().equals("gtm8")){
										player.addXu(200000);
										StringBuilder stlog=new StringBuilder("Nhận được 200.000 xu");
										Database.instance.saveOrtherLog("", player.charname, stlog.toString()+" tu nhan qua data "+data[1], "quadata");
										Net.getHttp("http://27.0.14.75/usersv/confirmReceiveGifVT.php?uname="+uname+"&game=28");
										player.sendMessage(MessageCreator.createServerAlertMessage("Nhận được 200.000 xu", ""));
										player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
									}
								}else{
									player.sendMessage(MessageCreator.createServerAlertMessage( "Tài khoản không đủ điều kiện nhận quà", ""));
								}
							}
							
						} catch (Exception e) {
							player.sendMessage(MessageCreator.createServerAlertMessage( "Tài khoản không đủ điều kiện nhận quà", ""));
						}
					}
					else if(idOptionMenu==4){// cuong nhiet bong da
						String []menu=new String[]{"Nộp bóng","Đổi túi quà"};	
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1,"Hiện tại ngươi có "+player.pointcuongnhiet+"điểm cuồng nhiệt.Tích lũy thật nhiều để đổi túi quà nhé",idNpc,new short[menu.length],0));
					}
				}else if(idMenu == 1){
					if(!EventWorldCup.isEventWorldCup())
						return;
					if(idOptionMenu == 0){
						int sobongnop = 0;
						for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
							Actor it = player.allItem[Char.PLACE_INVENTORY][i];
							if(it!=null)
								if(it.getIdTemplate() == ItemTemplate.BONG_DONG){
									sobongnop += it.getQuantity();
									player.doUseItem((short)it.getIdTemplate(), it.getQuantity(), -1);
									Database.instance.saveOrtherLog("", player.charname, "nop "+it.getQuantity()+" "+it.getName(), "nopbongwc");
								}
						}
						if(sobongnop>0){
							player.pointcuongnhiet += sobongnop*2;
							player.sendMessage(MessageCreator.createMsgChat(idNpc,"Ngươi đã nộp "+sobongnop+" nhận được "+sobongnop*2+" điểm cuồng nhiệt", Actor.CAT_NPC));
						}
					}else if(idOptionMenu == 1){
						player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Số túi quà"}, new int[]{MessageCreator.TYPE_NUMBER},"Đổi túi quà WC", "Đổi túi quà WC", ""));
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_DU_Y:// vo cuc
				if(player.isVoCucDao()){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgShopHair(player, ALL_ITEM_HAIR.get(player.classID)));
					}else if(idOptionMenu==1||idOptionMenu==2||idOptionMenu==3){// top pk mon phai
						doMenuThachDauPk(player,idOptionMenu);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_MA_LAC_TUYET:// ma chu
				if(player.isMachu()){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgShopHair(player, ALL_ITEM_HAIR.get(player.classID)));
					}else if(idOptionMenu==1||idOptionMenu==2||idOptionMenu==3){// top pk mon phai
						doMenuThachDauPk(player,idOptionMenu);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_TRAM_NHUOC_BANG:// thuy lien
				if(player.isThuyLien()){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgShopHair(player, ALL_ITEM_HAIR.get(player.classID)));
					}else if(idOptionMenu==1||idOptionMenu==2||idOptionMenu==3){// top pk mon phai
						doMenuThachDauPk(player,idOptionMenu);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_GIOI_TINH_THUONG_NHAN:// thieu lam
				if(player.isThieuLam()){
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgShopHair(player, ALL_ITEM_HAIR.get(player.classID)));
					}else if(idOptionMenu==1||idOptionMenu==2||idOptionMenu==3){// top pk mon phai
						doMenuThachDauPk(player,idOptionMenu);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_THACH_HONG:// hoa long
				if(player.isHoaLongBang()){
					CharInfo cinfo=TopInfo.ALL_CHAR.get(player.charDBID);
					if(idOptionMenu==0){
						player.sendMessage(MessageCreator.createMsgShopHair(player, ALL_ITEM_HAIR.get(player.classID)));
					}else if(idOptionMenu==1||idOptionMenu==2||idOptionMenu==3){// top pk mon phai
						doMenuThachDauPk(player,idOptionMenu);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_BACH_MI:
				doNpcBachMi(player,idMenu,idOptionMenu);
				break;
			case RequestNPCInfoHandler.ID_VE_LANG:
				if(idOptionMenu != 2){			
					if(idOptionMenu==0&&player.getxu() < Char.getMoneyHs(player)/*Char.moneyDie && isMapMineral() && ChienTruongDangDienRa(player.region) */){// hs tai cho bang xu
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
						return;
					}
					if(idOptionMenu==0&&Util5L.getSecondByMili(player.timeAutoHs)<-1){// du di hs free
						return;
					}
					if(idOptionMenu == 0&&player.timeAutoHs==0/* && isMapMineral()&& ChienTruongDangDienRa(player.region)*/){
//					player.xu -= Char.getMoneyHs(player);//player.moneyDie*(player.lvDetail.lv/10);
						player.subXu( Char.getMoneyHs(player));
//					player.moneyDie*=2;
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						Database.instance.saveOrtherLog("", player.charname, "hoi sinh bang xu: "+player.getxu(), "hoisinh");
						if(isMapHaiQua())
							player.money_hs_haiqua*=2;
						if(player.isCuop()||player.isCuop)
							player.money_hs_cuop*=2;
					}
//					else {// ko co trong danh sach option thi mac dinh la hs bang luong
//						if(idOptionMenu>1){
//							if(isMapDauTruongTuDo()&&isStartDauTruongTuDo()){
//								
//							}else{
//								if(player.getLuong()<2){
//									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
//									return;
//								}
//								player.luong-=2;
//								player.sendMessage(MessageCreator.DeleteItem(null, player));
//								Database.instance.saveOrtherLog("", player.charname, "hoi sinh bang 2 luong: "+player.luong, "hoisinh");
//							}
//						}
//					}
					player.setTimeHs();
					player.doComeHomeOrHs(idOptionMenu==1);
				}else{
					if(mapId != 108){
						if(player.getLuong()<2){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}					
						player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.ID_VE_LANG, MessageCreator.OK_CONFIRM_HS_BY_LUONG, "Hồi sinh tại chỗ mất 2 lượng.Bạn có đồng ý?"));
					}else{
						if(player.getxu()<Char.getMoneyHs(player)){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
						player.subXu(Char.getMoneyHs(player));
						player.sendMessage(MessageCreator.DeleteItem(null, player));
						Database.instance.saveOrtherLog("", player.charname, "hoi sinh bang xu: "+player.getxu(), "hoisinh");
						player.setTimeHs();
						player.doComeHomeOrHs(false);
					}
					return;
				}
				break;
			case RequestNPCInfoHandler.NPC_TRU_BIEN:
				if(player.monsterQuest!=null){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển map khi dẫn người yêu theo"));
					return;
				}
				if(player.monsterVanTieu!=null){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_DICH_CHUYEN_KHI_DANG_VAN_TIEU));
					return;
				}
				if(!player.canTeleport()){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_DICH_CHUYEN));
					return;
				}
				if(player.isBiMa()){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể chuyển map khi đang bị biến thành bí ma"));
					return;
				}
				if(posTruBien[player.mapID]!=null&&posTruBien[player.mapID].length>0){
					if(player.hp<=0){
						return;
					}
					if(player.allItem[Char.PLACE_WEARING][Char.POS_WEAPON]==null&&!player.nhapmon){
						player.sendMessage(MessageCreator.createMsgChat(player.id, Text.KO_DUOC_RA_KHOI_LANG,Actor.CAT_PLAYER));
						return;
					}
					if(idOptionMenu+4<posTruBien[player.mapID].length){
						int mapout= posTruBien[player.mapID][idOptionMenu+4];
						if(player.tempIsBot>0){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể dịch chuyển khi đang mở gian hàng."));
							return;
						}
						if(mapout==ID_MAP_BAN_HANG&&(player.lvDetail.lv<20||player.isCharAo())){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Khu vực chỉ dành cho người đã xác thực và có cấp độ 20 trở lên."));
							return;
						}
						if(player.monsterVanTieu!=null&&player.monsterVanTieu.map.mapId==player.mapID&&player.region==player.monsterVanTieu.region){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_DICH_CHUYEN_KHI_DANG_VAN_TIEU));
							return;
						}
						player.map.move2Map(player, posTruBien[mapout][2], posTruBien[mapout][3],mapout, -1);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_NGOC_NGU:
				if(idMenu==0)
				{
					if(idOptionMenu==0)
					{
						Vector all[] = {getAllItemNpcByID(player, idNpc)};
						player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
					}else if(idOptionMenu==1)
					{
						m = MessageCreator.createMsgHuongDan(idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc));
						player.sendMessage(m);
					}else {
						player.sendMessage(MessageCreator.createMsgListArea(player.map));
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_MINH_NGUYET:
//				if(Map.getAllItemNpcByID(p, NPC_MINH_NGUYET).size()>0){
//					p.sendMessage(MessageCreator.createMsgShopHair(p, Map.allItemNpcShopThoiTrang));
				if(idMenu==0)
				{
					if(idOptionMenu==0)
					{
						if(Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_MINH_NGUYET).size()>0){
							Vector all[] = {getAllItemNpcByID(player, idNpc)};
							player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hết hàng"));
						}
					}else if(idOptionMenu==1){
						player.sendMessage(MessageCreator.createMsgShopHair(player, Map.allItemNpcShopThoiTrang));
					}else if(idOptionMenu==2){
						if(player.allItem[Char.PLACE_WEARING][Char.POS_THOI_TRANG] == null){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_MINH_NGUYET,"Ngươi chưa trang bị đồ thời trang.Đừng làm phiền ta",Char.CAT_NPC));
							return;
						}
						player.isAnThoiTrang = !player.isAnThoiTrang;
						player.sendMessage(MessageCreator.createCharWearingMessage(player));
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						player.sendCharInfo2Near();
					}else if(idOptionMenu==3){
						/*if(true){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.BAO_TRI, ""));
							return;
						}*/
						player.sendMessage(MessageCreator.createMsgNpcShopGetBack(RequestNPCInfoHandler.NPC_BAN_DO_CU,Text.DO_DA_BAN, new Vector[]{player.getAllItemGetBack()}, false, Actor.CAT_NPC, false,player.getSession().isVersion280()));
					}
					/*else if(idOptionMenu==1)
					{
						m = MessageCreator.createMsgHuongDan(idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc));
						player.sendMessage(m);
					}else {
						player.sendMessage(MessageCreator.createMsgListArea(player.map));
					}*/
				}
				break;
			case RequestNPCInfoHandler.SELL_ITEM:
				doSellMultiItem(player,idOptionMenu);
				break;
			case RequestNPCInfoHandler.NPC_NGON_HY:
				if(mapId!=5)// hack vao pb ngoai map 5
					return;
				if(idMenu == 0){
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vượt ải khi đang vận tiêu"));
						return;
					}
					doJoinPhoBan(player,idOptionMenu,false);
				}else if(idMenu == 1){
					String[] menu = new String[]{"Cá nhân","Nhóm"};
					Message msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_NGON_HY, 0,"Ngươi đến đây để tham gia vượt ải?",RequestNPCInfoHandler.NPC_NGON_HY,new short[menu.length],0);
					player.sendMessage(msg);
				}
				else if(idMenu == 2){
					if(player.monsterVanTieu!=null){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vượt ải khi đang vận tiêu"));
						return;
					}
					doJoinPhoBan(player,idOptionMenu,false);
				}else if(idMenu==10){
					if(idOptionMenu==0){
						if(player.lvDetail.lv < 30){
							player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đạt cấp độ 30 hãy nghĩ đến chuyện vượt ải", Actor.CAT_NPC));
						}else{
							if(MapPhoBan.playerInPhoBan.get(player.userID) != null){
								String menu[] = new String[] { "Vào lại phó bản" };
								Message msg = MessageCreator.createMsgMenu(menu, idNpc, 2, "Ngươi đến đây để tham gia vượt ải?",
										idNpc, new short[menu.length], 0);
								player.sendMessage(msg);
							}else{
								String[]menu = new String[] { "Cá nhân", "Nhóm" };
								Message msg = MessageCreator.createMsgMenu(menu, idNpc, 0, "Ngươi đến đây để tham gia vượt ải?",
										idNpc, new short[menu.length], 0);
								player.sendMessage(msg);
							}
						}
					}else if(idOptionMenu == 2){
						if(ChienTruongBang.checkTimeBaoDanh()/*MapMineral.isBaoDanh*/){
							if(player.checkRegCT())
								ChienTruongBang.playerRegCT(player);
						}else{
							if(MapMineral.isChienTruongDienRa){
								if(player.pk>-1){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vào chiến trường khi đang đeo cờ hoặc đồ sát."));
									return;
								}
								if(ChienTruongBang.hMemberCT.get(player.userID) != null){
									player.teamCT = ChienTruongBang.hMemberCT.get(player.userID).team;
									int idMap = 86;
									if(player.teamCT == Char.T2)
										idMap = 87;
									Map map_cho = RealController.mapList.get(/*86*/idMap);
									map_cho.move2Map(player, 15, 29, map_cho.mapId, -1);
									player.calculateAttrib(false);
								}else{
									player.sendMessage(MessageCreator.createServerNotifyWhite("Báo danh đã kết thúc. Hãy tham gia vào lúc khác"));
								}
							}else{
								if(ChienTruongBang.hMemberCT.get(player.userID)==null){// chua dang ky
									player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ có thể đăng ký từ 19h-20h các ngày 3,5,7 trong tuần", ""));
								}else
								player.sendMessage(MessageCreator.createServerAlertMessage("Chiến trường chưa diễn ra. Hãy quay lại sau", ""));
							}
						}
//						if (player.xu < /*Char.getPriceRegChienTruong()*/Char.PriceToMap5N) {
//							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
//							return;
//						}
//						Map map5h = RealController.mapList.get(68);
//						if (map5h != null) {
//							if (map5h.ChienTruongDangDienRa(player.region)) {
//								player.sendMessage(MessageCreator.createMsgChat(player.id,
//										"Chiến trường đang diễn ra. Bạn không thể vào khu vực này",
//										Char.CAT_PLAYER));
//								return;
//							}
//							player.xu -= /*Char.getPriceRegChienTruong()*/Char.PriceToMap5N;
//							player.sendMessage(MessageCreator.createCharUpdateMoneyMessage(player));
//							map5h.move2Map(player, 26, 27, map5h.mapId, -1);
//						}
					}else if(idOptionMenu == 3){
						if(!MapMineral.isChienTruongDienRa){
//							if(player.danhhieuCT==-1){// thua cuoc nen ko dc doi ruong
//								player.sendMessage(MessageCreator.createServerAlertMessage("Chỉ phe thắng mới được đổi quà chiến trường", ""));
//								return;
//							}
							String mn[] = {"Rương đại tướng","Rương phó tướng", "Rương thống lĩnh","Rương hiệu úy", "Rương binh sĩ"," Rương an ủi"};
							player.sendMessage(MessageCreator.createMsgMenu(mn, RequestNPCInfoHandler.NPC_CHIEN_TRUONG, 1,"Hiên tại ngươi có "+player.point_tichluy_ct+" điểm",-1, new short[mn.length], 0));
						}else {
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể đổi quà khi chiến trường đang diễn ra."));
						}
//						if(ChienTruongBang.checkTimeBaoDanh()/*MapMineral.isBaoDanh*/){
//							if(player.checkRegCT())
//								ChienTruongBang.playerRegCT(player);
//						}else{
//							if(MapMineral.isChienTruongDienRa){
//								if(ChienTruongBang.hMemberCT.get(player.userID) != null){
//									player.teamCT = ChienTruongBang.hMemberCT.get(player.userID).team;
//									int idMap = 86;
//									if(player.teamCT == Char.T2)
//										idMap = 87;
//									Map map_cho = RealController.mapList.get(/*86*/idMap);
//									map_cho.move2Map(player, 15, 29, map_cho.mapId, -1);
//								}else{
//									player.sendMessage(MessageCreator.createServerNotifyWhite("Báo danh đã kết thúc. Hãy tham gia vào lúc khác"));
//								}
//							}else{
//								player.sendMessage(MessageCreator.createServerAlertMessage("Chiến trường chưa diễn ra. Hãy quay lại sau", ""));
//							}
//						}
					}else if(idOptionMenu==4){// gian hang
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_NGON_HY, "Cửa hàng vật phẩm chiến trường", new Vector[]{Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_NGON_HY)}, false, Actor.CAT_NPC,false,player.session.isVersion280()));
					}else if(idOptionMenu==5){// bi kip 8x
						String[]menu = new String[]{"Tạo bí kíp(50k xu)","Tạo bí kíp(2L)","Ghép mảnh 4","Ghép mảnh 5","Ghép mảnh 6(M4)","Ghép mảnh 6(M3,M4)"};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 12,"Ngươi muốn tạo Bí Kíp hay ghép mảnh nào ?",idNpc,new short[menu.length],0));
					}
					else if(idOptionMenu==1) {// bang hoi
						/*if(!player.isAdmin){
							player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang phát triển", ""));
							return;
						}*/
						String[]menu = new String[]{Text.CREATE_CLAN,Text.TAO_LANH_DIA_BANG};
						player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 11,Text.WARNING_CREATE_CLAN,idNpc,new short[menu.length],0));
					}
				}else if(idMenu==11){
					/*if(!player.isAdmin){
						player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang phát triển", ""));
						return;
					}*/
//					Clan.RequestCreateClan(player);
					if(idOptionMenu==0){
						if(player.lvDetail.lv < ClanHandler.LEVEL_JOIN_CLAN||player.idClan>-1||player.getLuong()<PRICE_CREATE_CLAN){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ALLOW_CREATE_CLAN, ""));
							return;
						}
						if(player.idClan == -1)
							player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGON_HY, 0,  new String[]{Text.CLAN_NAME,Text.INIT_CLAN_NAME}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, Text.CREATE_CLAN, Text.CREATE_CLAN, Text.WARNING_CREATE_CLAN));
						else{
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ALLOW_CREATE_CLAN, ""));
						}
					}else if(idOptionMenu==1){// tao lanh dia bang
						Clan cl=player.getClan();
						if(cl!=null&&cl.isBangChu(player.charname)){
							if(cl.isOpenLanhDiaBang){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.DA_MO_LANH_DIA_BANG, ""));
								return;
							}
							if(!cl.checkManhBanDo(1)){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_PIECE_MAP, ""));
							}else{// du manh ban do
								cl.isOpenLanhDiaBang=true;
								cl.delQuantityIem(1, new int[]{ItemTemplate.MANH_BAN_DO_1,ItemTemplate.MANH_BAN_DO_2,ItemTemplate.MANH_BAN_DO_3,ItemTemplate.MANH_BAN_DO_4});
								Database.instance.saveOrtherLog("", player.charname, "Mo lanh dia bang hoi", "molanhdia");
								sendMsgAllCharServer(MessageCreator.createServerNotifyWhite(Text.CONFIRM_OPEN_LANH_DIA_BANG_OK.replace("#", cl.clan_name)));
							}
						}else{
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ALLOW_CREATE_LANH_DIA, ""));
						}
					}
				}else if(idMenu==12){
					short idmanh[]={ItemTemplate.MANH_BI_KIP_8X_1,ItemTemplate.MANH_BI_KIP_8X_2,ItemTemplate.MANH_BI_KIP_8X_3,
							ItemTemplate.MANH_BI_KIP_8X_4,ItemTemplate.MANH_BI_KIP_8X_5,
							ItemTemplate.MANH_BI_KIP_8X_6
					};
					Vector<Actor> listGift = new Vector<Actor>();
					if(idOptionMenu==0){
						for(int i=0;i<idmanh.length;i++){
							if(player.getItemInInventoryByIDTemplate(idmanh[i], 0)==null){
								player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh "+(i+1), ""));
								return;
							}
						}
						if(player.getSlotInventory()>=1){
							if(player.getxu()<50000){
								player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 50k xu", ""));
								return;
							}
							player.subXu(50000);
							if(Map.r.nextInt(1000)<1){
								short iditem[]={ItemTemplate.BI_KIP_HLB_8X,ItemTemplate.BI_KIP_MCC_8X,ItemTemplate.BI_KIP_THIEU_LAM_8X,ItemTemplate.BI_KIP_TLV_8X,ItemTemplate.BI_KIP_VCD_8X};
								Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
								listGift.add(khoa);
								player.addItemInventory(khoa);
								
								for(int i=0;i<idmanh.length;i++){
									player.doUseItem(idmanh[i], 1, 0);
								}
								player.sendMessage(MessageCreator.createMsgInfoGift("Nhận bí kíp",listGift));
								Database.instance.saveOrtherLog("", player.charname, "nhan bi kip xu "+khoa.getName(), "taobkx");
								
							}else{
								Database.instance.saveOrtherLog("", player.charname, "tao bi kip xu that bai", "taobkx"); 
								player.sendMessage(MessageCreator.createServerAlertMessage("Tạo bí kíp thất bại và bị mất mảnh", ""));
								Vector<Short>manh=new Vector<Short>();
								for(int i=0;i<idmanh.length;i++){
									manh.add(idmanh[i]);
								}
								String info="Xoa manh ";
								int sl=r.nextInt(2)+1;
								for(int i=0;i<sl;i++){
									short id=manh.remove(r.nextInt(manh.size()));
									player.doUseItem(id, 1, 0);
									info+=id+" , ";
								}
								Database.instance.saveOrtherLog("", player.charname, info, "xoamanh");
							}
						}
						
					}else if(idOptionMenu==1){// tao bi kip luong
						for(int i=0;i<idmanh.length;i++){
							if(player.getItemInInventoryByIDTemplate(idmanh[i], 0)==null){
								player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh "+(i+1), ""));
								return;
							}
						}
						if(player.getSlotInventory()>=1){
							if(player.getLuong()<2){
								player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 2 lượng", ""));
								return;
							}
							player.subLuong(2);
							if(Map.r.nextInt(1000)<1){
								for(int i=0;i<idmanh.length;i++){
									player.doUseItem(idmanh[i], 1, 0);
								}
								short iditem[]={ItemTemplate.BI_KIP_HLB_8X,ItemTemplate.BI_KIP_MCC_8X,ItemTemplate.BI_KIP_THIEU_LAM_8X,ItemTemplate.BI_KIP_TLV_8X,ItemTemplate.BI_KIP_VCD_8X};
								Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
								listGift.add(khoa);
								player.addItemInventory(khoa);
								player.sendMessage(MessageCreator.createMsgInfoGift("Nhận bí kíp",listGift));
								Database.instance.saveOrtherLog("", player.charname, "nhan bi kip luong "+khoa.getName(), "taobkl");
							}else{
								Database.instance.saveOrtherLog("", player.charname, "tao bi kip luong that bai", "taobkl");
								player.sendMessage(MessageCreator.createServerAlertMessage("Tạo bí kíp thất bại", ""));
							}
						}
					}else if(idOptionMenu==2){// tao manh 4
						
						if(player.getLuong()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 1 lượng", ""));
							return;
						}
						Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_1, 0);
						if(it==null||it.getQuantity()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh 1", ""));
							return;
						}
						it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_2, 0);
						if(it==null||it.getQuantity()<2){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 2 mảnh 2", ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGON_HY, 1,  new String[]{"Số Mảnh"}, new int[]{MessageCreator.TYPE_ANY}, "Tạo Mảnh 4", "Tạo Mảnh 4", ""));
						if(true)
							return;
//						player.sendMessage(MessageCreator.createMsgInputText(-32002, 0, RequestNPCInfoHandler.naptext, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, Text.NAP_TIEN,Text.NAP_TIEN,""));
						
						player.subLuong(1);
						player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_1, 1, 0);
						player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_2, 2, 0);
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_4));
						listGift.add(khoa);
						player.addItemInventory(khoa);
						player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
						Database.instance.saveOrtherLog("", player.charname, "nhan manh "+khoa.getName(), "taomanh");
					}else if(idOptionMenu==3){// tao manh 5
						if(player.getLuong()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 1 lượng", ""));
							return;
						}
						Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_4, 0);
						if(it==null||it.getQuantity()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh 4", ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGON_HY, 2,  new String[]{"Số Mảnh"}, new int[]{MessageCreator.TYPE_ANY}, "Tạo Mảnh 5", "Tạo Mảnh 5", ""));
						if(true)
							return;
						player.subLuong(1);
						player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_4, 1, 0);
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_5));
						listGift.add(khoa);
						player.addItemInventory(khoa);
						player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
						Database.instance.saveOrtherLog("", player.charname, "nhan manh "+khoa.getName(), "taomanh");
					}else if(idOptionMenu==4){
						if(player.getLuong()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 1 lượng", ""));
							return;
						}
						Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_4, 0);
						if(it==null||it.getQuantity()<3){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 3 mảnh 4", ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGON_HY, 3,  new String[]{"Số Mảnh"}, new int[]{MessageCreator.TYPE_ANY}, "Tạo Mảnh 6", "Tạo Mảnh 6", ""));
						if(true)
							return;
						player.subLuong(1);
						player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_4, 3, 0);
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_6));
						listGift.add(khoa);
						player.addItemInventory(khoa);
						player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
						Database.instance.saveOrtherLog("", player.charname, "nhan manh "+khoa.getName(), "taomanh");
					}else if(idOptionMenu==5){
						if(player.getLuong()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 1 lượng", ""));
							return;
						}
						Actor it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_4, 0);
						if(it==null||it.getQuantity()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ mảnh 4", ""));
							return;
						}
						it=player.getItemInInventoryByIDTemplate(ItemTemplate.MANH_BI_KIP_8X_3, 0);
						if(it==null||it.getQuantity()<2){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không đủ 2 mảnh 3", ""));
							return;
						}
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGON_HY, 4,  new String[]{"Số Mảnh"}, new int[]{MessageCreator.TYPE_ANY}, "Tạo Mảnh 6", "Tạo Mảnh 6", ""));
						if(true)
							return;
						player.subLuong(1);
						player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_4, 1, 0);
						player.doUseItem(ItemTemplate.MANH_BI_KIP_8X_3, 2, 0);
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_6));
						listGift.add(khoa);
						player.addItemInventory(khoa);
						player.sendMessage(MessageCreator.createMsgInfoGift("Nhận mảnh",listGift));
						Database.instance.saveOrtherLog("", player.charname, "nhan manh "+khoa.getName(), "taomanh");
					}
				}
//				else if(idMenu == 2){
//					if(idOptionMenu == 0){
//						if(player.luong >= 5){
//							player.luong -= 5;
//							player.sendMessage(MessageCreator.DeleteItem(null, player));
//							Database.instance.saveOrtherLog("", player.charname, "vao pho ban 5 luong: "+player.luong, "vaophoban");
//							doJoinPhoBan(player, 0,true);
//							System.err.println("tham gia pho ban tinh phi "+player.luong);
//						}else{
//							Message msg = MessageCreator.createServerAlertMessage("Bạn không đủ lượng trên người","");
//							player.sendMessage(msg);
//						}
//					}else{
//						String[] menu = new String[]{"Cá nhân","Nhóm"};
//						Message msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_NGON_HY, 0,"Ngươi đến đây để tham gia vượt ải?",RequestNPCInfoHandler.NPC_NGON_HY,new short[menu.length],0);
//						player.sendMessage(msg);
//					}
//
//				}
				break;
			case RequestNPCInfoHandler.NPC_THU_THANH:
				if(idOptionMenu == 0){
					if(player.lvDetail.lv < 40){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_THU_THANH, "Ngươi còn quá yếu. Đạt cấp độ 40 hẳn quay lại", Actor.CAT_NPC));
						return;
					}
					player.map.move2Map(player, 52, 47, 108, 0);
				}else { 
//					if(!TeamServer.isServerLocal()){
//						player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_NANG_DANG_PHAT_TRIEN,""));
//						return;
//					}
					if(idOptionMenu == 1){// shop
						if(Map.getAllItemNpcByID(player, idNpc).size()>0){
							Vector all[] = {getAllItemNpcByID(player, idNpc)};
							player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hết hàng"));
						}
	//					if(!player.havePetAttack()){
	//						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_THU_THANH, "NgÆ°Æ¡i khÃ´ng cÃ³ thÃº nuÃ´i", Actor.CAT_NPC));
	//						return;
	//					}
	//					Actor it = player.allItem[Char.PLACE_WEARING][Char.POS_PET];
	//					if(it.getOption(NameOptionItem.CAI_TAO_SKILL_PET)==null){
	//						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_THU_THANH, "ThÃº nuÃ´i cá»§a ngÆ°Æ¡i khÃ´ng thá»ƒ cáº£i táº¡o", Actor.CAT_NPC));
	//						return;
	//					}
	//					player.sendMessage(MessageCreator.createMsgPopUp(idNpc, MessageCreator.OK_CONFIRM_CAI_TAO_PET, "Cáº£i táº¡o láº¡i ká»¹ nÄƒng táº¥n cÃ´ng thÃº nuÃ´i lÃ m thay Ä‘á»•i chá»‰ sá»‘ cá»§a ká»¹ nÄƒng táº¥n cÃ´ng.NgÆ°Æ¡i cÃ³ cháº¯c?"));	
					}else if(idOptionMenu == 2){
						player.UPGRADE_TYPE = 5;
						player.sendItemCuongHoaPet();
					}/*else if(idOptionMenu == 3){
						player.UPGRADE_TYPE = 4;
						player.sendPetLuyenKyNang();
					}*/
					else if(idOptionMenu == 3){
						player.doThaoPet();
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_OUT_CLAN:
				Clan cl=Clan.ALL_CLAN.get(player.idClan);
				if(cl!=null){
					if(idMenu==0){// 
						/*if(player.chucvu_clan==Clan.BANG_CHU){
							return;
						}*/
						if(player.map.isMapHaiQua() || MapHaiQua.isStartHaiQua){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Đang hái quả không thể rời bang"));
							return;
						}
						if(idOptionMenu==0){// roi bang sau 3h
							if(player.timeOutClan>0){// dang trong thoi gian cho roi bang
								long timewait=(player.timeOutClan-System.currentTimeMillis())/60000;
								if(timewait<1)
									timewait=1;
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.DANG_CHO_ROI_BANG.replaceAll("#", timewait+""), ""));
								return;
							}
							player.timeOutClan=System.currentTimeMillis()+180*60000;// cho 3 tieng
							long timewait=(player.timeOutClan-System.currentTimeMillis())/60000;
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.DANG_CHO_ROI_BANG.replaceAll("#", timewait+""), ""));
							Database.instance.saveOrtherLog("", player.charname, "chọn rời bang sau 3h", "roibang3h");
							player.doSendInfoClanTouch();
						}else if(idOptionMenu==1){// roi bang bang luong
							int luong=Clan.LUONG_OUT_CLAN[player.chucvu_clan];
							if(player.getLuong()<Clan.LUONG_OUT_CLAN[player.chucvu_clan]){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
								return;
							}
							player.subLuong(luong);
							player.outClan(cl,false);
							player.doSendMsgUpdateMoney();
							player.doSendInfoClanTouch();
							Database.instance.saveOrtherLog("", player.charname, "out clan "+cl.clan_name+" voi "+luong+" luong > mem: "+cl.v_clan_member.size(), "outclan");
							
						}else if(idOptionMenu==2){// roi bang bang xu
							int luong=Clan.XU_OUT_CLAN[player.chucvu_clan];
							if(player.getxu()<Clan.XU_OUT_CLAN[player.chucvu_clan]){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.NO_MONEY, ""));
								return;
							}
							player.subXu(luong);
							player.outClan(cl,false);
							player.doSendMsgUpdateMoney();
 							player.doSendInfoClanTouch();
							Database.instance.saveOrtherLog("", player.charname, "out clan "+cl.clan_name+" voi "+luong+" xu > mem: "+cl.v_clan_member.size(), "outclan");
						}
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_LUC_UY:
				if(idMenu == 0){
					if(idOptionMenu == 0){
						player.UPGRADE_TYPE = 0;
						String[] menu = new String[]{Text.XU[0],Text.LUONG[0]};
						Message msg = null;
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_LUC_UY, 1, Text.THO_REN_TALK, RequestNPCInfoHandler.NPC_LUC_UY, new short[menu.length], 0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 1){
						player.UPGRADE_TYPE = 1;
						player.sendGem2Upgrade(player.UPGRADE_TYPE);
					}else if(idOptionMenu==2){
//						if(player.canChangeValueOptionItem()){
//							for(int i=0;i<player.allItem.length;i++){
//								for(int j=0;j<player.allItem[i].length;j++){
//									if(player.allItem[i][j]!=null){
//										player.allItem[i][j].setRandomOptionItem(player);
//									}
//								}
//							}
//							player.calculateAttrib(false);
//							player.sendMessage(MessageCreator.createCharInventoryMessage(player, "domenu ngonhy"));
//							player.sendMessage(MessageCreator.createCharWearingMessage(player));
//							player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
//							player.sendCharInfo2AllMap();
//							Database.instance.saveOrtherLog("", player.charname, "chon doi gia tri tiem nang", "doitiemnang");
//							player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi thành công."));
//						}
//						player.randomOptionItem=1;
						player.UPGRADE_TYPE = 3;
						player.sendItem2ChuyenHoa();
					}
//					player.sendItem2Upgrade();
					else if(idOptionMenu == 3){
						if(Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_LUC_UY).size()>0){
							Vector all[] = {getAllItemNpcByID(player, idNpc)};
							player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
						}else{
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hết hàng"));
						}
					
					}
					else if(idOptionMenu == 4){// che tao do set
						String[] menu = new String[]{/*Text.CRAFT_MANH_LB,*/Text.CRAFT_ITEM_LB,Text.UPGRADE_ITEM_LB/*,Text.REFINE_HUYEN_TINH*/};
						Message msg = null;
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_LUC_UY, 2, Text.THO_REN_TALK, RequestNPCInfoHandler.NPC_LUC_UY, new short[menu.length], 0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 5){
//						Vector all[] = {getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_CRAFT_ITEM)};
//						player.doSendNpcShop(all, RequestNPCInfoHandler.NPC_CRAFT_ITEM, Text.NAME_SHOP_NPC, true);
//						return;	
					}
				}else if(idMenu == 1){
					if(idOptionMenu == 0)
						player.moneyUpgrade = Char.XU;
					else if(idOptionMenu == 1)
						player.moneyUpgrade = Char.LUONG;
					player.sendItem2Upgrade();
				}else if(idMenu == 2){
					/*if(idOptionMenu == 0){
						player.sendNguyenLieuGhepManhLucBao(null);
					}else*/ 
					if(idOptionMenu == 0){
						player.sendNguyenLieuGhepTrangBiLucBao();
					}else if(idOptionMenu == 1){
						String[] menu = new String[]{Text.SELECT_ITEM_LB,Text.REFINE};
						Message msg = null;
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_LUC_UY, 3, Text.THO_REN_TALK, RequestNPCInfoHandler.NPC_LUC_UY, new short[menu.length], 0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 2){
						player.sendItemTinhLuyenHuyenTinh();
					}
				}else if (idMenu == 3) {
					if(idOptionMenu == 0){//chon trang bi tinh luyen
						Vector all[] = {getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_SELECT_ITEM_LB)};
						player.doSendNpcShop(all, RequestNPCInfoHandler.NPC_SELECT_ITEM_LB,Text.SELECT_ITEM_LB, true);
						return;	
					}else if(idOptionMenu == 1){
						player.sendItemLucBaoUpgrade(player.ItemRefine);
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_HANG_NGA:
				if(EventTrungThu.isFinishEventTrungThu()){
					return;
				}
//				System.out.println("klajsldjkl "+idMenu+"_"+idOptionMenu);
				Message msg=null;
				String menu[]={""};
				switch(idMenu){
				case 0: 
					switch(idOptionMenu){
					case 0: // nau banh
						menu = new String[]{"Bánh nướng","Bánh dẻo"};
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_HANG_NGA, 1, Text.EVENT_TRUNGTHU_DOIBANH, /*RequestNPCInfoHandler.NPC_HANG_NGA*/-1, new short[menu.length], 0);
						player.sendMessage(msg); 
						break;
					case 1: // doi hop banh
						menu = new String[]{"Hộp tình thân","Hộp đoàn viên"};
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_HANG_NGA, 2, Text.EVENT_TRUNGTHU_DOIHOPBANH,/* RequestNPCInfoHandler.NPC_HANG_NGA*/-1, new short[menu.length], 0);
						player.sendMessage(msg); 
						break;
					case 2: //doi manh ghep
						menu = new String[]{"Mảnh bạc","Mảnh vàng"};
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_HANG_NGA, 3, Text.EVENT_TRUNGTHU_DOIMANHGHEP, /*RequestNPCInfoHandler.NPC_HANG_NGA*/-1, new short[menu.length], 0);
						player.sendMessage(msg);
						break;
					case 3: // nhan qua moc lv
						menu = new String[]{"Nhất phẩm","Nhị phẩm"};
						msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_HANG_NGA, 4, Text.EVENT_TRUNGTHU_DOILONGDEN, /*RequestNPCInfoHandler.NPC_HANG_NGA*/-1, new short[menu.length], 0);
						player.sendMessage(msg);
						break;
					case 4:
						if(!player.nhapmon){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_HANG_NGA, "Hãy đi rèn luyện và gia nhập môn phái rồi đến nhận lồng đèn nha.", Actor.CAT_NPC));
							return;
						}
						if(player.nhanlongden==1){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_HANG_NGA, "1 ngày chỉ có thể nhận được 1 lồng đèn", Actor.CAT_NPC));
							return;
						}
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_HANG_NGA, data.Text.SHOP, new Vector[]{allItemNpcShopHangNga}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
						break;
					case 5:// xem danh sach top
						Vector<String>top=Database.instance.getTopThaDenTrungThu();
						Vector<InfoAlertSystem> allInfoalert = new Vector<InfoAlertSystem>();
						InfoAlertSystem info=new InfoAlertSystem();
						info.title="Hạng";
						for(int i=0;i<top.size();i++){
							info.option.add((i+1)+". "+top.get(i));
						}
						allInfoalert.add(info);
						MessageCreator.createListAlert("Top Thả Đèn",allInfoalert, player,-1);
						break;
					}
					break;
				
				case 1:
					player.sendMessage(MessageCreator.createMsgInputText(idNpc,idOptionMenu,new String[] {Text.SO_LUONG},new int[] { MessageCreator.TYPE_NUMBER },
							idOptionMenu==0?"Bánh nướng":"Bánh dẻo","", ""));
//					EventTrungThu.doiBanh(player, idOptionMenu);
					break;
				case 2:
//					EventTrungThu.DoiHopBanh(player, idOptionMenu);
					player.sendMessage(MessageCreator.createMsgInputText(idNpc,idOptionMenu+2,new String[] {Text.SO_LUONG},new int[] { MessageCreator.TYPE_NUMBER },
							idOptionMenu==0?"Hộp Tình Thân":"Hộp Đoàn Viên","", ""));
					break;
				case 3:
					EventTrungThu.DoiManhGhep(player, idOptionMenu);
					break;
				case 4:
					EventTrungThu.DoiLongDen(player, idOptionMenu);
					break;
				
				}
				break;
				case RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN:
					if(EventHalloween.isFinishEventHalloween()){
						return;
					}
//					Message ms=null;
//					String lmenu[]={""};
					switch(idMenu){
					case 0: 
						switch(idOptionMenu){
						case 0: // doi lbgt
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.LENH_BAI_GIA_TOC);
							player.sendMessage(MessageCreator.createMsgInputText(
									RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 0,
									new String[] {"Số lượng(6 bộ chữ)"},
									new int[] { MessageCreator.TYPE_ANY }, "Đổi NL phi phong",
									"", ""));
//							player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 0, info, typeIput, caption_button, title, decript));
							break;
						case 1: // doi ruong
							menu = new String[]{"Rương đồng","Rương bạc","Rương vàng"};
							msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 1, Text.EVENT_HALLOWEEN,-1, new short[menu.length], 0);
							player.sendMessage(msg); 
							break;
						case 2: // doi bua
							menu = new String[]{"Bùa may mắn","Bùa bảo hộ"};
							msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 2, Text.EVENT_HALLOWEEN,-1, new short[menu.length], 0);
							player.sendMessage(msg); 
							break;
						case 3: //doi da cuong hoa
							player.sendMessage(MessageCreator.createMsgInputText(
							RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 6,
							new String[] {"Số lượng(2 bộ chữ)"},
							new int[] { MessageCreator.TYPE_ANY },  "Đổi đá 3",
							 "", ""));
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.DA_CUONG_HOA_3);
							break;
						case 4: // doi manh an
							menu = new String[]{"Mảnh Huyền Vũ","Mảnh Thanh Long","Mảnh Bạch Hổ","Mảnh Chu Tước"};
							msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 3, Text.EVENT_HALLOWEEN,-1, new short[menu.length], 0);
							player.sendMessage(msg); 
							
							/*
							
							byte count=0;
							for(int j = 0;j<EventHalloween.BO_CHU.length;j++){
								for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
									Actor it = player.allItem[Char.PLACE_INVENTORY][i];
									if(it!=null){
										if(it.getIdTemplate()==EventHalloween.BO_CHU[j][0]){
											if(it.getQuantity()<EventHalloween.BO_CHU[j][1]*5){
												player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
												return;
											}else{
												count++;
											}
										}
									}
								}			
							}	
							if(count<7){
								player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
								return;
							}
							if(player.getSlotInventory()<2){
								player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
								return;
							}
							Item it = dropManhAnRanDom(Map.r.nextInt(100)<50?0:1,Map.r.nextInt(100)<20?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
							player.addItemInventory(it);
							player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+it.getName()));
							String info="doi 1 "+it.getInfoSave();
							Database.instance.saveOrtherLog("", player.charname, info, "doiqua");
							for(int i = 0;i<EventHalloween.BO_CHU.length;i++){
								player.doUseItem(EventHalloween.BO_CHU[i][0], (int)(EventHalloween.BO_CHU[i][1]*10),-1);
							}
							Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
							player.addItemInventory(ruong);*/
							break;
						case 5:// gian hang
							player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, data.Text.SHOP, new Vector[]{allItemNpcShopPhuThuy}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
							break;
						case 6:// danh sach top san bi
							Vector<String>top=Database.instance.getTopThaDenTrungThu();
							Vector<InfoAlertSystem> allInfoalert = new Vector<InfoAlertSystem>();
							InfoAlertSystem info=new InfoAlertSystem();
							info.title="Hạng";
							for(int i=0;i<top.size();i++){
								info.option.add((i+1)+". "+top.get(i));
							}
							allInfoalert.add(info);
							MessageCreator.createListAlert("Top Săn Bí",allInfoalert, player,-1);
							break;
							
						}
						break;
					case 1:
							menu = new String[]{"Rương đồng","Rương bạc","Rương vàng"};
//							int sl[]={5,10,15};
							int sl[]={10,20,30};
							player.sendMessage(MessageCreator.createMsgInputText(
							RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 1+idOptionMenu,
							new String[] {"Số lượng("+sl[idOptionMenu]+" bộ chữ)"},
							new int[] { MessageCreator.TYPE_ANY },  "Đổi "+menu[idOptionMenu],
							 "Đổi "+menu[idOptionMenu], ""));
						
//						if(idOptionMenu == 0)
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.RUONG_DONG);
//						else if(idOptionMenu == 1)
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.RUONG_BAC);
//						else if(idOptionMenu == 2)
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.RUONG_VANG);
						break;
					case 2:
						menu = new String[]{"Bùa may mắn","Bùa bảo hộ"};
//						int slb[]={10,20};
						int slb[]={20,40};
						player.sendMessage(MessageCreator.createMsgInputText(
						RequestNPCInfoHandler.NPC_PHU_THUY_HALLOWEEN, 4+idOptionMenu,
						new String[] {"Số lượng("+slb[idOptionMenu]+" bộ chữ)"},
						new int[] { MessageCreator.TYPE_ANY },  "Đổi bùa",
						 "Đổi bùa", ""));
//						if(idOptionMenu == 0)
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.BUA_MAY_MAN);
//						else if(idOptionMenu == 1)
//							EventHalloween.doTradeEventHalloween(player,ItemTemplate.BUA_BAO_HO);
						break;					
					case 3:// doi manh
						
						byte count=0;
						for(int j = 0;j<EventHalloween.BO_CHU.length;j++){
							for(int i = 0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
								Actor it = player.allItem[Char.PLACE_INVENTORY][i];
								if(it!=null){
									if(it.getIdTemplate()==EventHalloween.BO_CHU[j][0]){
										if(it.getQuantity()<EventHalloween.BO_CHU[j][1]*10){
											player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
											return;
										}else{
											count++;
										}
									}
								}
							}			
						}	
						if(count<7){
							player.sendMessage(MessageCreator.createMsgChat(player.id, "Không đủ nguyên liệu", Actor.CAT_PLAYER));
							return;
						}
						if(player.getSlotInventory()<2){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
							return;
						}
						Item it = dropManhAnRanDom(Map.r.nextInt(100)<50?0:1,Map.r.nextInt(100)<20?Item.COLOR_ORANGE:Item.COLOR_VIOLET,idOptionMenu);
						player.addItemInventory(it);
						player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được "+it.getName()));
						String info="doi 1 "+it.getInfoSave();
						Database.instance.saveOrtherLog("", player.charname, info, "doiqua");
						for(int i = 0;i<EventHalloween.BO_CHU.length;i++){
							player.doUseItem(EventHalloween.BO_CHU[i][0], (int)(EventHalloween.BO_CHU[i][1]*10),-1);
						}
						Item ruong = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
						player.addItemInventory(ruong);
						break;
					}
					
					break;
			case RequestNPCInfoHandler.NPC_ONG_GIA_NOEL:
				if(!EventNoel2019.isFinishEventNoel()){
					doMenuNoel2019(player, idMenu, idOptionMenu);
				}
//				doMenuNoel2018(player,idMenu,idOptionMenu);
				break;
			case RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH:
				if(!EventNoel2019.isEventNoel())
					return;
				if(EventNoel.onggianoel == null)
					return;
				if(player.region != EventNoel.onggianoel.idRegion || player.mapID != EventNoel.onggianoel.idMap)
					return;
				if(player.receivedNoelGift == EventNoel.onggianoel.idMap){
					player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Ngươi tham lam quá.Phạt ngươi thành người tuyết", Actor.CAT_NPC));
					if(!player.isNguoiTuyet())
						player.doBienNguoiTuyet(30000);
				}else{
					if(player.lvDetail.lv < 30){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, Text.NOT_ENOUGH_LEVEL+30+".Luyện thêm đi rồi ta phát quà", Actor.CAT_NPC));
						return;
					}
					if(player.getSlotInventory() < 1){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, Text.FULL_INVEN, Actor.CAT_NPC));
						return;
					}
					if(EventNoel.soquadaphat > 20){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Hoho...Ta đã phát hết quà rồi.Lần sau đến sớm nhé.", Actor.CAT_NPC));
						return;
					}
					for(int i = 0;i < EventNoel.idCharGotGift.size();i++){
						if(player.charDBID == EventNoel.idCharGotGift.get(i)){
							player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Ngươi tham lam quá.Phạt ngươi thành người tuyết", Actor.CAT_NPC));
							if(!player.isNguoiTuyet())
								player.doBienNguoiTuyet(30000);
							return;
						}
					}
					if(Map.r.nextInt(100) < 20)
						EventNoel.PhatQuaNoel2019(player,false);
					else{
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Ta không có gì tặng ngươi cả.", Actor.CAT_NPC));
						return;
					}
				}
				break;
			case RequestNPCInfoHandler.NPC_CAYTHONG_NOEL:
				if(idMenu == 0){
					if(player.getLuong() < 2){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));	
						return;
					}
					if(player.isDuoiMa){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã trang trí cây thông hôm nay. Đừng phí tiền nhé"));	
						return;
					}
					player.isDuoiMa = true;
					player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã trang trí cây thông.Bạn sẽ không gặp ma trong hôm nay"));
					String info = "Luong truoc khi trang tri "+player.getLuong();
//					player.luong -= 2;
					player.subLuong(2);
					info+=";luong sau khi trang tri "+player.getLuong();
					Database.instance.saveOrtherLog("", player.charname, "trang tri cay thong."+info, "trangtricaythong");
				}
				break;
			case RequestNPCInfoHandler.NPC_CHIEN_TRUONG:
				if(idMenu==0)
				{
					if(idOptionMenu==0)
					{
						Vector all[] = {getAllItemNpcByID(player, idNpc)};
						player.doSendNpcShop(all, idNpc, Text.NAME_SHOP_NPC, true);
					}
//					else if(idOptionMenu == 1 && !MapMineral.isChienTruongDienRa){
//						String mn[] = {"Rương đại tướng","Rương phó tướng", "Rương thống lĩnh","Rương hiệu úy", "Rương binh sĩ"," Rương an ủi"};
//						player.sendMessage(MessageCreator.createMsgMenu(mn, RequestNPCInfoHandler.NPC_CHIEN_TRUONG, 1,"Hiên tại ngươi có "+player.clanWar_point+" điểm",-1, new short[mn.length], 0));
//					}
				}else if(idMenu == 1){
					menu = new String[]{"Rương đại tướng","Rương phó tướng", "Rương thống lĩnh","Rương hiệu úy", "Rương binh sĩ"," Rương an ủi"};
					int slb[]={10000,6000,3000,1500,500,300};
					player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_CHIEN_TRUONG, 0+idOptionMenu,
					new String[] {"cần "+slb[idOptionMenu]+ " điểm"},
					new int[] { MessageCreator.TYPE_ANY },"Đổi",
					 "Đổi rương", ""));
				}
				break;
			default:
				if(idNpc>= RequestNPCInfoHandler.OPEN_MAGIC_CHEST && idNpc < RequestNPCInfoHandler.OPEN_MAGIC_CHEST+99){
					Actor it = player.allItem[Char.PLACE_INVENTORY][idNpc - RequestNPCInfoHandler.OPEN_MAGIC_CHEST];
					if(it==null)
						return;
					boolean isLock = false;;
					if(idOptionMenu == 0){
						if(player.getItemInInventoryByIDTemplate(ItemTemplate.CHIA_MA_QUAI,0)==null){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MAGIC_KEY));
							return;
						}
						player.doUseItem(ItemTemplate.CHIA_MA_QUAI, 1, 0);
					}else if(idOptionMenu == 1){
						if(player.getItemInInventoryByIDTemplate(ItemTemplate.CHIA_MA_QUAI,1)==null){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MAGIC_KEY));
							return;
						}
						isLock = true;
						player.doUseItem(ItemTemplate.CHIA_MA_QUAI, 1, 1);
					}
					EventHalloween.doOpenMagicChest(player, it, isLock);
					Char.updateInventory(player);
				}else
				if(idNpc >= RequestNPCInfoHandler.ID_ITEM_CHEST_PK && idNpc < RequestNPCInfoHandler.ID_ITEM_CHEST_PK+5){
					Item it = (Item) player.allItem[Char.PLACE_CHEST_PK][idNpc -RequestNPCInfoHandler.ID_ITEM_CHEST_PK];
					if(it==null)
						return;
					if(idOptionMenu == 0){
						if(!player.canMoRuong()){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn hiện đang mở một rương"));
							return;
						}
						it.doMoRuong();
						player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_TOP, Text.CHEST, new Vector[]{player.getAllChestPk()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					}else if(idOptionMenu == 1){
						int moneyMo = 0;
						ItemOption op = it.getOption(NameOptionItem.TIME_MO_RUONG);
						if(op!=null){
							moneyMo = op.getValue()/60;
						}else{
							moneyMo = Item.timeChestPK[it.getColorItem()]/60;
						}
						if(moneyMo == 0)
							moneyMo = 1;
						moneyMo*=2;
						player.sendMessage(MessageCreator.createMsgPopUp(idNpc, MessageCreator.OK_CONFIRM_MO_RUONG_NGAY,Text.MO_RUONG_NGAY.replace("#",""+ moneyMo)));
					}
				}else
				if(idNpc >= RequestNPCInfoHandler.INFO_CLAN_SKILL && idNpc < RequestNPCInfoHandler.INFO_CLAN_SKILL+10){
					clan = player.getClan();
					if(clan!=null){
						int idSkill = idNpc - RequestNPCInfoHandler.INFO_CLAN_SKILL;
						clan.sendDetailSkill(idSkill,player,idOptionMenu);
					}
				}else
				if(idNpc>=RequestNPCInfoHandler.KHO_BANG&&idNpc<=-2000){
					cl = player.getClan();
					if(cl == null)
						return;
					int id=idNpc+abs(RequestNPCInfoHandler.KHO_BANG);
					if(player.chucvu_clan != Clan.BANG_CHU){
						if(idOptionMenu == 0){
							if(player.getClan().getItemBang(id)==null){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm hiện không tồn tại"));
								return;
							}
							if(player.getClan().getItemBang(id).isPhapBao()){
								if(player.nhanPhapBao){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Mỗi ngày chỉ nhận bảo vật được một lần"));
									return;
								}
								if(player.getSlotInventory() < 1){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.FULL_INVEN, ""));
									return;
								}
								if(player.point_cong_hien < 500){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Cần tối thiểu 500 điểm cống hiến"));
									return;
								}
								player.nhanPhapBao = true;
								Item it = (Item) player.getClan().getItemBang(id).clone();
								player.addItemInventory(it);
								Char.updateInventory(player);
								player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+it.getName()));
								Database.instance.saveOrtherLog("", player.charname, "Nhan phap bao bang "+it.getInfoSave(), "nhanpb");
							}else if(player.getClan().getItemBang(id).isTienDan()){
								if(player.chucvu_clan == Clan.PHO_BANG_CHU){
									Char bc = CharManager.instance.getCharByCharName(player.getClan().clan_master);
									if(bc!=null){
										player.sendMessage(MessageCreator.createServerNotifyWhite("Bang chủ đang online bang không được sử dụng vật phẩm này"));
										return;
									}
									if(player.doUseTienDan(player.getClan().getItemBang(id))){
										player.getClan().doUseItem(id, 1);
										player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_THU_KHO_BANG, Text.RUONG_DO, new Vector[]{cl.getAllItemBag()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
									}
								}
							}
						}
					}else{
						if(idOptionMenu == 0){
							Actor it = player.getClan().getItemBang(id);
							if(it==null){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không còn tồn tại"));
								return;
							}
							if(!it.isPhapBao()){
								Database.instance.saveOrtherLog("", player.charname, "vut vat pham bang "+player.getClan().inventory[id].getInfoSave(), "vutitembang");
								synchronized (cl.inventory) {
									cl.inventory[id] = null;								
								}
//								player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_THU_KHO_BANG, Text.RUONG_DO, new Vector[]{cl.getAllItemBag()}, false, Actor.CAT_NPC,false));
								Database.instance.save_Clan(cl);
							}else{
								if(it.getOption(NameOptionItem.TIME_VUT)==null)
									it.vutPhapBao();
								else 
									it.huyVutPB();
							}
							player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_THU_KHO_BANG, Text.RUONG_DO, new Vector[]{cl.getAllItemBag()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
						}else if(idOptionMenu == 1){
								if(cl.inventory[id].isPBChuaGiamDinh()){
									cl.PhapBaoCanGiamDinh = cl.inventory[id];
									player.sendMessage(MessageCreator.createServerNotifyWhite("Đã chọn vật phẩm giám định"));
								}else if(cl.inventory[id].isTienDan()){
									if(player.doUseTienDan(cl.inventory[id])){
										cl.doUseItem(id, 1);
									}
								}else if(cl.inventory[id].isClanBookSkill()){
									cl.doLearnSkill(id, player);
								}else{
									cl.PhapBaoLuyen = cl.inventory[id];
									player.sendMessage(MessageCreator.createServerNotifyWhite("Đã chọn vật phẩm cần luyện hóa"));
								}
							}
						else if(idOptionMenu == 2){
							if(player.getClan().getItemBang(id)==null){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Bảo vật hiện không tồn tại"));
								return;
							}
							if(!player.getClan().getItemBang(id).isPhapBao()){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể lấy vật phẩm này"));
								return;
							}
							if(player.nhanPhapBao){
								player.sendMessage(MessageCreator.createServerNotifyWhite("Mỗi ngày chỉ nhận bảo vật được một lần"));
								return;
							}
							if(player.getSlotInventory() < 1){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.FULL_INVEN, ""));
								return;
							}
//							if(player.point_cong_hien < 500){
//								player.sendMessage(MessageCreator.createServerNotifyWhite("Cần tối thiểu 500 điểm cống hiến"));
//								return;
//							}
							player.nhanPhapBao = true;
							Item it = (Item) player.getClan().getItemBang(id).clone();
							player.addItemInventory(it);
							Char.updateInventory(player);
							player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+it.getName()));
							Database.instance.saveOrtherLog("", player.charname, "Nhan phap bao bang "+it.getName(), "nhanpb");
						}
					}
					
				}else
				if(player.getisBot()!=-1){
					if(idNpc>=RequestNPCInfoHandler.NPC_SELL_ITEM&&idNpc<=RequestNPCInfoHandler.NPC_SELL_ITEM+100){
						if(idMenu==0){
							if(idOptionMenu==0){
								int id=idNpc-RequestNPCInfoHandler.NPC_SELL_ITEM;
								if(player.allItem[Char.PLACE_INVENTORY][id]==null){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
									return;
								}
								player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0,new String[]{"Nhập giá bán","Bán riêng cho"},new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_ANY},Text.DANG_BAN, "Đăng bán", "Nhập thông tin bán hàng"));
							}else{// nhap cau rao ban cho nay
								player.sendMessage(MessageCreator.createMsgInputText(idNpc, 1,new String[]{"Nội dung rao bán"},new int[]{MessageCreator.TYPE_ANY},"Nội dung", "Nội dung", "Nội dung"));
							}
						}
					}
				}else
				if(idNpc>=RequestNPCInfoHandler.TRADE&&idNpc<=-500){
					
					if(idMenu==0){
						int id=idNpc+abs(RequestNPCInfoHandler.TRADE);
						try {
							
							if(player.allItem[Char.PLACE_INVENTORY][id]==null){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
								return;
							}
							if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
								return;
							}
							if(idOptionMenu==0){
								// vut item
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								if(player.allItem[Char.PLACE_INVENTORY][id].isItem2011()){
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT));
									return;
								}
								player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_VUT_ITEM+id,-1, "Bạn muốn vứt "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" ?"));
								/*if(player.allItem[Char.PLACE_INVENTORY][id]!=null&&!player.allItem[Char.PLACE_INVENTORY][id].canSellShop()){
									if(!player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()||player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()&&player.skill[player.allItem[Char.PLACE_INVENTORY][id].getItemTemplate().idPart]<0||player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
										if(player.itemDell==null||player.itemDell!=null&&player.itemDell.id!=player.allItem[Char.PLACE_INVENTORY][id].id){
											player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT));
											player.itemDell=player.allItem[Char.PLACE_INVENTORY][id];
										}
										return;
									}
								}
								player.sendMessage(MessageCreator.DeleteItem(player.allItem[Char.PLACE_INVENTORY][id], player));
								Database.instance.saveAllLog("", player.getName(), " Đã vut ra dat "+ player.allItem[Char.PLACE_INVENTORY][id].getName()+"_"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave() + " so luong "+  player.allItem[Char.PLACE_INVENTORY][id].getQuantity(), "vutitemradat");
								player.allItem[Char.PLACE_INVENTORY][id]=null;*/
							}else if(idOptionMenu==1){// tang ban
								String timegiaodich=player.checkTimeMuaBanGiaoDich();
								if(timegiaodich!=null){
									player.sendMessage(MessageCreator
											.createServerNotifyWhite(Text.CHI_THUC_HIEN_SAU_THOI_GIAN.replace("@", timegiaodich)));
									return;
								}
								if(player.lvDetail.lv<20){
									player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 20 mới có thể sử dụng chức năng này",""));
									return;
								}
								if(player.map.isMapBanhang()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thực hiện giao dịch trong Khu mua bán", ""));
									return;
								}
								/*if(true){
									player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang bảo trì.",""));
									return;
								}*/
								if(player.allItem[Char.PLACE_INVENTORY][id].isManhAn()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm không thể giao dịch", ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isQuaHoangKim()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}
								if(!player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}
								/*if(player.allItem[Char.PLACE_INVENTORY][id].isNguyenlieuGS()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}*/
								Party pty=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
								if(pty==null){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa có nhóm"));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()==-1&&player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
									if(!player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()/*getQuantity()<2*/)
										player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Nhập số xu"}, new int[]{MessageCreator.TYPE_NUMBER}, "Ok", "Giao dịch", "Nhập số xu bạn muốn giao dịch."));
									else {
										player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Nhập số xu","Số lượng"}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, "Ok", "Giao dịch", "Nhập số xu và số lượng bạn muốn giao dịch."));
									}
								}else {
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm khổng thể giao dịch hoặc đang chờ giao dịch với người khác."));
									return;
								}
							}else if(idOptionMenu==2){// cat vao kho
								if(player.allItem[Char.PLACE_INVENTORY][id]==null){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemQuest()||player.allItem[Char.PLACE_INVENTORY][id].isBuaVeLang()||player.allItem[Char.PLACE_INVENTORY][id].isTuiHanhTrang()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Không thể cất vật phẩm này vào rương.", ""));
									return;
								}
								Actor itemclone=player.allItem[Char.PLACE_INVENTORY][id].clone();
								if(itemclone.isNguyenLieuLucBao()&&!itemclone.isHuyenTinh()&&player.total_invent3>0&&player.addNguyenLieuNgoaiTrang((Item)itemclone)){// add nguyen lieu ngoai trang vao trong ho lo
									Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inholo");
									player.deleteItem(player.allItem[Char.PLACE_INVENTORY][id]);
									player.allItem[Char.PLACE_INVENTORY][id]=null;
								}else
								if(player.addItemBag(player.allItem[Char.PLACE_INVENTORY][id])){
									Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inbag");
									player.deleteItem(itemclone);
									player.allItem[Char.PLACE_INVENTORY][id]=null;
								}else 
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
							}else if(idOptionMenu==3){// tach vat pham
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()){
									player.sendMessage(MessageCreator.createMsgInputText(idNpc, 1, new String[]{Text.SO_LUONG}, new int[]{MessageCreator.TYPE_NUMBER}, "Ok", Text.TACH_VAT_PHAM, Text.SO_LUONG_TACH));
								}else{
									if(player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.TIME_TO_UPGRADE)!= null){
										player.doCompleteUpgrade(id);
										break;
									}
									else if(player.allItem[Char.PLACE_INVENTORY][id].isPhiPhongChuaGiamDinh()){
										if(!player.allItem[Char.PLACE_INVENTORY][id].isPhiPhong())
											return;
										if(player.getLuong() < 10){
											player.sendMessage(MessageCreator
													.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
											return;
										}
										String info = "Giám định sẽ kích hoạt tính năng đặc biệt của phi phong.Chi phí 10 lượng bạn có chắc?";
										player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_LUC_UY, MessageCreator.OK_CONFIRM_GIAM_DINH_PP,info));
										player.phiphong = player.allItem[Char.PLACE_INVENTORY][id];
									
									}else{
										if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
											return;
										String info = "Mở khóa trang bị cần chìa khóa vạn năng";
										player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
									}
								}		
							}else if(idOptionMenu == 4){
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()&&player.allItem[Char.PLACE_INVENTORY][id].isHuyenTinh()&&player.allItem[Char.PLACE_INVENTORY][id].getLevelDaHuyenTinh()<5){
									// nang cap huyen tinh
									menu=new String[]{"Đá tinh luyện","Đá tinh luyện khoá"};
									player.sendMessage(MessageCreator.createMsgMenu(menu,idNpc, 3, "Chọn loại đá dùng nâng cấp",-1, new short[menu.length], 0));
//									Actor it=player.allItem[Char.PLACE_INVENTORY][id];
//									if(player.allItem[Char.PLACE_INVENTORY][id].getLevelDaHuyenTinh()>=5){
//										player.sendMessage(MessageCreator.createServerNotifyWhite("Huyền tinh đạt cấp độ tối đa"));
//										return;
//									}
//									long moneynangcap=2000000*it.getLevelDaHuyenTinh();
//									if(it.getQuantity()<1000*it.getLevelDaHuyenTinh()){
//										player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU_NANG_CAP.replace("#", ""+(1000*it.getLevelDaHuyenTinh())).replace("@", it.getName())));
//										return;
//									}
//									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_NANG_CAP_HUYEN_TINH, id, "Bạn có muốn nâng cấp huyền tinh với giá "+moneynangcap+" xu không?"));
								}else
								if(player.allItem[Char.PLACE_INVENTORY][id].isPhiPhong() && player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.TIME_TO_UPGRADE)!=null){
									if(player.allItem[Char.PLACE_INVENTORY][id].isPhiPhongChuaGiamDinh()){
										if(player.getLuong() < 10){
											player.sendMessage(MessageCreator
													.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
											return;
										}
										String info = "Giám định sẽ kích hoạt tính năng đặc biệt của phi phong.Chi phí 10 lượng bạn có chắc?";
										player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_LUC_UY, MessageCreator.OK_CONFIRM_GIAM_DINH_PP,info));
										player.phiphong = player.allItem[Char.PLACE_INVENTORY][id];
									}
								}else{
									if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
										return;
									String info = "Mở khóa trang bị cần chìa khóa vạn năng";
									player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
								}
							}else if(idOptionMenu == 5){
								if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
									return;
								String info = "Mở khóa trang bị cần chìa khóa vạn năng";
								player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
							}
						} catch (Exception e) {
//							e.printStackTrace();
							System.out.println("HACk "+idNpc);
						}
						
					}
					else if(idMenu==1){
						if(player.tempTrade==null)
							return;
						String timegiaodich=player.checkTimeMuaBanGiaoDich();
						if(timegiaodich!=null){
							player.sendMessage(MessageCreator
									.createServerNotifyWhite(Text.CHI_THUC_HIEN_SAU_THOI_GIAN.replace("@", timegiaodich)));
							return;
						}
						int id=idNpc+abs(RequestNPCInfoHandler.TRADE);
						if(player.allItem[Char.PLACE_INVENTORY][id]==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy vật phẩm", ""));
							return;
						}
						if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm đang chờ giao dịch.", ""));
							return;
						}
						if(!player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm không thể giao dịch.", ""));
							return;
						}
						Party pty=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
						if(pty==null){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa có nhóm"));
							return;
						}
						Char p=CharManager.instance.getCharByCharName(player.tempTrade.tempName.get(idOptionMenu));
						if(p==null){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không tìm thấy bạn."));
							return;
						}
						if(p.isFullInventory(player.tempTrade.itemTrade.getItemTemplate().idTemplate)){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Hành trang người nhận đã đầy"));
							return;
						}
						if(p.getxu()<player.tempTrade.money){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Người chơi không đủ xu"));
							return;
						}
						if(p.map.isMapBanhang()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thực hiện giao dịch khi người chơi đang trong Khu mua bán", ""));
							return;
						}
						
						TradeInfo trade=new TradeInfo();
						trade.nameGive=player.getName();// nguoi cho item
						trade.itemTrade=player.allItem[Char.PLACE_INVENTORY][id];
						trade.money=player.tempTrade.money;
						trade.soluong=player.tempTrade.soluong;
						player.allItem[Char.PLACE_INVENTORY][id].setIdTrade(1);
						
						p.allTradeInfo.add(trade);
						int soluong=trade.soluong;
						p.sendMessage(MessageCreator.createMsgGiveItem("Giao dịch", player.allItem[Char.PLACE_INVENTORY][id], player.getName()+" muốn giao dịch "+soluong+" "+player.allItem[Char.PLACE_INVENTORY][id].getName()+(player.tempTrade.money>0?" với giá "+player.tempTrade.money+" xu":"")+". Bạn có đồng ý không?", trade,player.getName(),p.getSession().isVersion280()));
						player.tempTrade=null;
//						System.out.println("GUI THONG BAO TANG QUA cho "+p.charname +" "+trade.idTrade);
						/*if(p.doAddItem(player.allItem[Char.PLACE_INVENTORY][id].clone())!=null){
							
							player.sendMessage(MessageCreator.DeleteItem(player.allItem[Char.PLACE_INVENTORY][id], player));
							
							Database.instance.saveOrtherLog("", player.charname, "tang item cho "+p.charname+" "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" > "+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "tangitem");
							p.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+player.allItem[Char.PLACE_INVENTORY][id].getName()));
							player.allItem[Char.PLACE_INVENTORY][id]=null;
						}*/
						
					}else if(idMenu==2){// đăng bán
						String timegiaodich=player.checkTimeMuaBanGiaoDich();
						if(timegiaodich!=null){
							player.sendMessage(MessageCreator
									.createServerNotifyWhite(Text.CHI_THUC_HIEN_SAU_THOI_GIAN.replace("@", timegiaodich)));
							return;
						}
						int id=idNpc+abs(RequestNPCInfoHandler.TRADE);
						if(player.allItem[Char.PLACE_INVENTORY][id]==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy vật phẩm", ""));
							return;
						}
						if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm đang chờ giao dịch.", ""));
							return;
						}
						if(!player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm không thể giao dịch.", ""));
							return;
						}
						
//						Actor itemclone=player.allItem[Char.PLACE_INVENTORY][id].clone();
//						if(player.addItemsell(player.allItem[Char.PLACE_INVENTORY][id])){
//							Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inbag");
//							player.deleteItem(itemclone);
//							player.allItem[Char.PLACE_INVENTORY][id]=null;
//						}else player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						
					}else if(idMenu==3){// chọn nâng cấp huyền tinh từ đá tinh luyện khoá hay không khoá
						int id=idNpc+abs(RequestNPCInfoHandler.TRADE);
						if(player.allItem[Char.PLACE_INVENTORY][id]==null||player.allItem[Char.PLACE_INVENTORY][id]!=null&&!player.allItem[Char.PLACE_INVENTORY][id].isHuyenTinh()){
							player.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy vật phẩm", ""));
							return;
						}
						if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
							player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm đang chờ giao dịch.", ""));
							return;
						}
						int sl=Char.SO_LUONG_DA_TINH_LUYEN[player.allItem[Char.PLACE_INVENTORY][id].getLevelDaHuyenTinh()];
						if(player.countDaTinhLuyen(idOptionMenu)<sl){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU_NANG_CAP.replace("#", ""+sl).replace("@", "Đá tinh luyện")));
							return;
						}
						
//						System.out.println("vao day ne "+id);
//						long moneynangcap=2000000*it.getLevelDaHuyenTinh();
//						if(it.getQuantity()<1000*it.getLevelDaHuyenTinh()){
//							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU_NANG_CAP.replace("#", ""+(1000*it.getLevelDaHuyenTinh())).replace("@", it.getName())));
//							return;
//						}
						if(idOptionMenu==0)
							player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_NANG_CAP_HUYEN_TINH, id, "Bạn có muốn nâng cấp huyền tinh với giá "+(sl*5000)+" xu không?"));
						else
							player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_NANG_CAP_HUYEN_TINH_LOCK, id, "Bạn có muốn nâng cấp huyền tinh với giá "+(sl*5000)+" xu không?"));
					}else if(idMenu==4){// menu cho thu cuoi an 

						int id=idNpc+abs(RequestNPCInfoHandler.TRADE);
						try {
							
							if(player.allItem[Char.PLACE_INVENTORY][id]==null){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
								return;
							}
							if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
								return;
							}
							if(idOptionMenu==0){
								// vut item
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								if(player.allItem[Char.PLACE_INVENTORY][id].isItem2011()){
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT));
									return;
								}
								player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_VUT_ITEM+id,-1, "Bạn muốn vứt "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" ?"));
							}else if(idOptionMenu==1){// tang ban
								String timegiaodich=player.checkTimeMuaBanGiaoDich();
								if(timegiaodich!=null){
									player.sendMessage(MessageCreator
											.createServerNotifyWhite(Text.CHI_THUC_HIEN_SAU_THOI_GIAN.replace("@", timegiaodich)));
									return;
								}
								if(player.lvDetail.lv<20){
									player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 20 mới có thể sử dụng chức năng này",""));
									return;
								}
								if(player.map.isMapBanhang()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thực hiện giao dịch trong Khu mua bán", ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isManhAn()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm không thể giao dịch", ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isQuaHoangKim()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isNguyenlieuGS()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}
								Party pty=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
								if(pty==null){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa có nhóm"));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()==-1&&player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
									if(!player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()/*getQuantity()<2*/)
										player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Nhập số xu"}, new int[]{MessageCreator.TYPE_NUMBER}, "Ok", "Giao dịch", "Nhập số xu bạn muốn giao dịch."));
									else {
										player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Nhập số xu","Số lượng"}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, "Ok", "Giao dịch", "Nhập số xu và số lượng bạn muốn giao dịch."));
									}
								}else {
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm khổng thể giao dịch hoặc đang chờ giao dịch với người khác."));
									return;
								}
							}else if(idOptionMenu==2){// cat vao kho
								if(player.allItem[Char.PLACE_INVENTORY][id]==null){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemQuest()||player.allItem[Char.PLACE_INVENTORY][id].isBuaVeLang()||player.allItem[Char.PLACE_INVENTORY][id].isTuiHanhTrang()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Không thể cất vật phẩm này vào rương.", ""));
									return;
								}
								Actor itemclone=player.allItem[Char.PLACE_INVENTORY][id].clone();
								if(itemclone.isNguyenLieuLucBao()&&!itemclone.isHuyenTinh()&&player.total_invent3>0&&player.addNguyenLieuNgoaiTrang((Item)itemclone)){// add nguyen lieu ngoai trang vao trong ho lo
									Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inholo");
									player.deleteItem(player.allItem[Char.PLACE_INVENTORY][id]);
									player.allItem[Char.PLACE_INVENTORY][id]=null;
								}else
								if(player.addItemBag(player.allItem[Char.PLACE_INVENTORY][id])){
									Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inbag");
									player.deleteItem(itemclone);
									player.allItem[Char.PLACE_INVENTORY][id]=null;
								}else 
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
							}else if(idOptionMenu==3){// cho an or nang cap thu
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()){// chọn nâng cấp
									String info = "Bạn có muốn nâng cấp "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_NANG_CAP_THU,id,info));
								}else{
									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
								}
							}
							else if(idOptionMenu==4){// unlock item
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()&&player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal((Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])){
									// cho an thu
									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal((Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])){
									// cho an thu
									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
									return;
								}
//								if(isCanUnlock){
//									String info = "Mở khóa trang bị cần chìa khóa vạn năng";
//									player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
//									return;
//								}
//								if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
//									return;
//								String info = "Mở khóa trang bị cần chìa khóa vạn năng";
//								player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
							}else if(idOptionMenu==5){
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()&&player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal((Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])){
									// cho an thu
									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
									return;
								}
//								if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
//									return;
//								String info = "Mở khóa trang bị cần chìa khóa vạn năng";
//								player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
							}
						} catch (Exception e) {
//							e.printStackTrace();
							System.out.println("HACk "+idNpc);
						}
					}else if(idMenu==5){// menu cho thu cuoi an 

						int id=idNpc+abs(RequestNPCInfoHandler.TRADE);
						try {
							
							if(player.allItem[Char.PLACE_INVENTORY][id]==null){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
								return;
							}
							if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
								player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
								return;
							}
							if(idOptionMenu==0){
								// vut item
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								if(player.allItem[Char.PLACE_INVENTORY][id].isItem2011()){
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT));
									return;
								}
								player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_VUT_ITEM+id,-1, "Bạn muốn vứt "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" ?"));
							}else if(idOptionMenu==1){// tang ban
								String timegiaodich=player.checkTimeMuaBanGiaoDich();
								if(timegiaodich!=null){
									player.sendMessage(MessageCreator
											.createServerNotifyWhite(Text.CHI_THUC_HIEN_SAU_THOI_GIAN.replace("@", timegiaodich)));
									return;
								}
								if(player.lvDetail.lv<20){
									player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 20 mới có thể sử dụng chức năng này",""));
									return;
								}
								if(player.map.isMapBanhang()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Không thể thực hiện giao dịch trong Khu mua bán", ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isManhAn()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Vật phẩm không thể giao dịch", ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isQuaHoangKim()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isNguyenlieuGS()){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm không thể giao dịch"));
									return;
								}
								Party pty=PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
								if(pty==null){
									player.sendMessage(MessageCreator.createServerNotifyWhite("Chưa có nhóm"));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()==-1&&player.allItem[Char.PLACE_INVENTORY][id].cantrade()){
									if(!player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()/*getQuantity()<2*/)
										player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Nhập số xu"}, new int[]{MessageCreator.TYPE_NUMBER}, "Ok", "Giao dịch", "Nhập số xu bạn muốn giao dịch."));
									else {
										player.sendMessage(MessageCreator.createMsgInputText(idNpc, 0, new String[]{"Nhập số xu","Số lượng"}, new int[]{MessageCreator.TYPE_NUMBER,MessageCreator.TYPE_NUMBER}, "Ok", "Giao dịch", "Nhập số xu và số lượng bạn muốn giao dịch."));
									}
								}else {
									player.sendMessage(MessageCreator.createServerNotifyWhite("Vật phẩm khổng thể giao dịch hoặc đang chờ giao dịch với người khác."));
									return;
								}
							}else if(idOptionMenu==2){// cat vao kho
								if(player.allItem[Char.PLACE_INVENTORY][id]==null){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_TIM_THAY_VAT_PHAM, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].getIdTrade()>-1){
									player.sendMessage(MessageCreator.createServerAlertMessage(Text.VAT_PHAM_DANG_CHO_GIAO_DICH, ""));
									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemQuest()||player.allItem[Char.PLACE_INVENTORY][id].isBuaVeLang()||player.allItem[Char.PLACE_INVENTORY][id].isTuiHanhTrang()){
									player.sendMessage(MessageCreator.createServerAlertMessage("Không thể cất vật phẩm này vào rương.", ""));
									return;
								}
								Actor itemclone=player.allItem[Char.PLACE_INVENTORY][id].clone();
								if(itemclone.isNguyenLieuLucBao()&&!itemclone.isHuyenTinh()&&player.total_invent3>0&&player.addNguyenLieuNgoaiTrang((Item)itemclone)){// add nguyen lieu ngoai trang vao trong ho lo
									Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inholo");
									player.deleteItem(player.allItem[Char.PLACE_INVENTORY][id]);
									player.allItem[Char.PLACE_INVENTORY][id]=null;
								}else
								if(player.addItemBag(player.allItem[Char.PLACE_INVENTORY][id])){
									Database.instance.saveOrtherLog("", player.charname, "cat item "+player.allItem[Char.PLACE_INVENTORY][id].getName()+"|"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave(), "inbag");
									player.deleteItem(itemclone);
									player.allItem[Char.PLACE_INVENTORY][id]=null;
								}else 
									player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
							}else if(idOptionMenu==3){// cho an or nang cap thu
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()){// chọn nâng cấp
									String info = "Bạn có muốn nâng cấp "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_NANG_CAP_THU,id,info));
									return;
								}
									boolean isCanUnlock=player.allItem[Char.PLACE_INVENTORY][id].isItemCanUnlock();
									if(!isCanUnlock)
										return;
									String info = "Mở khóa trang bị cần chìa khóa vạn năng";
									player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
							}
							else if(idOptionMenu==4){// unlock item
								if(player.allItem[Char.PLACE_INVENTORY][id]==null)
									return;
								boolean isCanUnlock=player.allItem[Char.PLACE_INVENTORY][id].isItemCanUnlock();
								
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()&&isCanUnlock){
									String info = "Mở khóa trang bị cần chìa khóa vạn năng";
									player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
									return;
//									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
//									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
//									return;
								}
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal((Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])){
									// cho an thu
									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
									return;
								}
								if(isCanUnlock){
									String info = "Mở khóa trang bị cần chìa khóa vạn năng";
									player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
									return;
								}
//								if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
//									return;
//								String info = "Mở khóa trang bị cần chìa khóa vạn năng";
//								player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
							}else if(idOptionMenu==5){
								if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()&&player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal((Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])){
									// cho an thu
									String info = "Bạn có muốn cho "+player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getName()+" ăn "+player.allItem[Char.PLACE_INVENTORY][id].getName()+" không?";
									player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CHO_THU_AN,id,info));
									return;
								}
//								if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null)
//									return;
//								String info = "Mở khóa trang bị cần chìa khóa vạn năng";
//								player.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_UNLOCK_ITEM+id, MessageCreator.OK_CONFIRM_UNLOCK_ITEM,info));
							}
						} catch (Exception e) {
//							e.printStackTrace();
							System.out.println("HACk "+idNpc);
						}
					}
				}else if(idNpc>=RequestNPCInfoHandler.NPC_SELECT_MEMBER_CLAN&&idNpc<=RequestNPCInfoHandler.NPC_END_SELECT_MEMBER_CLAN){
					
					int indexInlist=idNpc-RequestNPCInfoHandler.NPC_SELECT_MEMBER_CLAN;// vi tri cua thanh vien trong danh sach 
					if(indexInlist<MIN_SELECT_MEM_CLAN){// vi tri thanh vien trong bang hoi
						player.doListMemberClan(player, idOptionMenu, indexInlist);
					}else if(idNpc>=RequestNPCInfoHandler.NPC_SELECT_MEMBER_CLAN+70&&idNpc<=RequestNPCInfoHandler.NPC_SELECT_MEMBER_CLAN+170){// chon phong chuc
						if(player.chucvu_clan==Clan.THANH_VIEN){
							return;
						}
						clan=Clan.ALL_CLAN.get(player.idClan);
						synchronized (clan) {
							
							if(clan!=null){
								Vector<CharInfo>allmem=clan.getListMember(player);
								indexInlist=indexInlist-MIN_SELECT_MEM_CLAN;
								CharInfo c=allmem.get(indexInlist);
								CharInfo cinfo=TopInfo.ALL_CHAR.get(c.charDBid);
								byte oldChucvu=cinfo.chucvu_clan;
								
								if(player.chucvu_clan==Clan.BANG_CHU){// ng phong chuc la bang chu
									if(player.chucvu_clan>=c.chucvu_clan)// ko the set quyen cho ng cao hon or bang minh
										return;
									if(c.chucvu_clan==Clan.THANH_VIEN){
										if(clan.isFullSoLuongChucVu(idOptionMenu==0?Clan.PHO_BANG_CHU:Clan.TRUONG_LAO)){
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền"));
											return;
										}
										if(c.capquyenClan(idOptionMenu==0?Clan.PHO_BANG_CHU:Clan.TRUONG_LAO)){
											c.chucvu_clan=idOptionMenu==0?Clan.PHO_BANG_CHU:Clan.TRUONG_LAO;
										}else{
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền cho "+c.name));
											return;
										}
									}else if(c.chucvu_clan==Clan.PHO_BANG_CHU){
										if(clan.isFullSoLuongChucVu(idOptionMenu==0?Clan.TRUONG_LAO:Clan.THANH_VIEN)){
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền"));
											return;
										}
										if(c.capquyenClan(idOptionMenu==0?Clan.TRUONG_LAO:Clan.THANH_VIEN)){
											c.chucvu_clan=idOptionMenu==0?Clan.TRUONG_LAO:Clan.THANH_VIEN;
										}else{
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền cho "+c.name));
											return;
										}
										
									}else if(c.chucvu_clan==Clan.TRUONG_LAO){
										if(clan.isFullSoLuongChucVu(idOptionMenu==0?Clan.PHO_BANG_CHU:Clan.THANH_VIEN)){
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền"));
											return;
										}
										if(c.capquyenClan(idOptionMenu==0?Clan.PHO_BANG_CHU:Clan.THANH_VIEN)){
											c.chucvu_clan=idOptionMenu==0?Clan.PHO_BANG_CHU:Clan.THANH_VIEN;
										}else{
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền cho "+c.name));
											return;
										}
									}
								}else if(player.chucvu_clan==Clan.PHO_BANG_CHU){// ng phong chuc la pho bang
									if(player.chucvu_clan>=c.chucvu_clan)// ko the set quyen cho ng cao hon or bang minh
										return;
									if(c.chucvu_clan==Clan.THANH_VIEN){
										if(clan.isFullSoLuongChucVu(Clan.TRUONG_LAO)){
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền"));
											return;
										}
										if(c.capquyenClan(Clan.TRUONG_LAO)){
											c.chucvu_clan=Clan.TRUONG_LAO;
										}else{
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền cho "+c.name));
											return;
										}
									}else if(c.chucvu_clan==Clan.TRUONG_LAO){
										if(player.chucvu_clan>=c.chucvu_clan)// ko the set quyen cho ng cao hon or bang minh
											return;
										if(c.capquyenClan(Clan.THANH_VIEN)){
											c.chucvu_clan=Clan.THANH_VIEN;
										}else{
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền cho "+c.name));
											return;
										}
									}
								}else if(player.chucvu_clan==Clan.TRUONG_LAO){
									return;
									/*if(player.chucvu_clan<=c.chucvu_clan)// ko the set quyen cho ng cao hon or bang minh
										return;
									if(c.chucvu_clan==Clan.THANH_VIEN){
										if(c.capquyenClan(Clan.TRUONG_LAO)){
											c.chucvu_clan=Clan.TRUONG_LAO;
										}else{
											player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể cấp quyền cho "+c.name));
											return;
										}
									}*/
								}
								cinfo.chucvu_clan=c.chucvu_clan;
								cinfo.timeOnlineClan=0;
								player.doSendInfoClanTouch();
								Char pc=CharManager.instance.getCharByCharDbID(cinfo.charDBid);
								if(pc!=null){
									pc.chucvu_clan=c.chucvu_clan;
									if(c.chucvu_clan<oldChucvu){// duoc phong chuc
										pc.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã được "+player.charname+" phong lên làm "+Clan.CHUC_VU_FULL[c.chucvu_clan]+"."));
									}else{// bi giang chuc
										pc.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã bị "+player.charname+" giáng chức xuống làm "+Clan.CHUC_VU_FULL[c.chucvu_clan]+"."));
									}
									pc.timeOnlineClan=0;
								}
								Database.instance.saveOrtherLog("", player.charname, (c.chucvu_clan<oldChucvu?"phong chuc ":"giang chuc")+" > "+cinfo.name+" thanh "+Clan.CHUC_VU_FULL[c.chucvu_clan], "capquyen");
								String info=player.charname+" đã "+(c.chucvu_clan<oldChucvu?"phong chức ":"giáng chức")+" "+cinfo.name+" thành "+Clan.CHUC_VU_FULL[c.chucvu_clan];
								clan.sendInfoCapQuyenAllClan(info);
								Database.instance.save_Clan(clan);
								Database.instance.updateChucVuClan(cinfo.charDBid, c.chucvu_clan);
							}
						}
					}
				}else if(idNpc>=RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW && idNpc <= RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW+10){
//					if(true)
//						return;
					if(player.hangHalloween<0)
						return;
					if(idMenu == 0){
						menu = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
						player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW,4+idOptionMenu,"Hạy chọn hệ cho nhẫn 2",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
//						player.doReceiveGiftTopNewServer(player.hangHalloween, -1, idOptionMenu);
//						EventHalloween.nhanQuaTopHW(player.hangHalloween,(byte)-1,(byte)idOptionMenu, player);
					}else if(idMenu==1){// dung cho hang 2,3
						menu = new String[]{"Kim Sát","Mộc Sát","Thủy Sát","Hỏa Sát","Thổ Sát"};
						player.sendMessage(MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW_2+idOptionMenu,0,"Ngươi muốn nhận loại nhẫn nào?",RequestNPCInfoHandler.NPC_TAM_HAO,new short[menu.length],0));
					}else if(idMenu>=4 && idMenu<=8){// chọn he cho nhan 2
						player.doReceiveGiftTopTrungThu(player.hangHalloween, -1, idMenu-4,idOptionMenu);
						
//						player.doReceiveGiftTopNewServer(player.hangHalloween, -1, idMenu-4,idOptionMenu);
					}
				}else if(idNpc>=RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW_2 && idNpc < RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW_2+2){
//					if(true)
//						return;
					byte loainhan = (byte) (idNpc - RequestNPCInfoHandler.NPC_NHAN_QUA_TOP_HW_2);
					player.doReceiveGiftTopTrungThu(player.hangHalloween, loainhan, idOptionMenu,-1);
//						player.doReceiveGiftTopNewServer(player.hangHalloween, loainhan, idOptionMenu,-1);
					//EventHalloween.nhanQuaTopHW(player.hangHalloween,loainhan,(byte)idOptionMenu, player);
				}
				else if(idNpc>=RequestNPCInfoHandler.USE_RING){
					player.doUseItemRing((short)(idNpc-RequestNPCInfoHandler.USE_RING), (short)idOptionMenu);
				}
				break;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doMenuTet2019(Char player, int idNpc,int idMenu, int idOptionMenu) {
		try {
			if(EventTet.isEventTet()){
				if(player.getSlotInventory()<1){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					return;
				}
				if(idMenu == 0){
					if(idOptionMenu == 0){//doi do thoi trang ngo khong
						String[]menu = new String[]{"2h (500k xu)","2h (2 lượng)","1 ngày (20 lượng)"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 1,
								"Đổi Kim Cang Chiến Y cần 5 mảnh Kim Cang, ngươi đã chuẩn bị đủ chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu==1){
						String[]menu = new String[]{"TT Bát Giới","TT Đường Tăng","Tuần Lộc","Ngộ Không Nam","Ngộ Không Nữ"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 2,
								"Thời trang vĩnh viễn/tuần lộc cần 500 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 2){
						String[]menu = new String[]{"10 đá CH3","1 bùa BH","Trang bị ngẫu nhiên","Mảnh ấn","Bí phổ"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 3,
								"Vật phẩm cần 50 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 3){
						String[]menu = new String[]{"Bùa lục bảo","Chìa khóa vạn năng"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 4,
								"Báu vật cần 300 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 4){
						String[]menu = new String[]{"Cây nêu","Nguyên liệu"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 5,
								"Nguyên liệu cần 10 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 5){
						Actor banhChung = player.getItemInInventoryByIDTemplate(ItemTemplate.BANH_CHUNG,-1);
						if(banhChung ==null || (banhChung!=null&&banhChung.getQuantity() < 10)){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ bánh chưng"));
							return;
						}
						Actor banhDay = player.getItemInInventoryByIDTemplate(ItemTemplate.BANH_DAY,-1);
						if(banhDay==null||(banhDay!=null&&banhDay.getQuantity()<10)){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ bánh dày"));
							return;
						}
						if(player.getxu() < 10000){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
						String infoLog = " xu "+player.getxu();
						player.subXu(10000);
						infoLog+= " > af xu "+player.getxu();
						Item xp = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
						xp.setQuantity(300000);
						try {
							Map.addXPForCharNoItem(player, 300000, false);
						} catch (IOException e) {
							e.printStackTrace();
						}
						player.doUseItem(ItemTemplate.BANH_CHUNG,10,-1);
						player.doUseItem(ItemTemplate.BANH_DAY,10,-1);
						infoLog += " > Doi banh chung nhan "+300000 +" exp";
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_DUOC+" 300k exp"));
						Database.instance.saveOrtherLog("", player.charname, infoLog, "doibanhchung");
					}
				}else if(idMenu == 1){
					short[] nguyenlieu = {ItemTemplate.GANG_TRAI_EVT,ItemTemplate.GANG_PHAI_EVT,ItemTemplate.GIAY_TRAI_EVT,ItemTemplate.GIAY_PHAI_EVT,ItemTemplate.GIAP_EVT};
					for(int i = 0;i<nguyenlieu.length;i++){
						if(player.getItemInInventoryByIDTemplate(nguyenlieu[i], -1)==null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,"Không đủ mảnh Kim Cang Y",Actor.CAT_NPC));
							return;
						}
					}
					if(player.getSlotInventory()<1){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.FULL_INVEN,Actor.CAT_NPC));
						return;
					}
					int[] money = {500000,2,20};
					int[] time = {120,120,1440};
					String infoLog ="";
					if(idOptionMenu < 1){
						if(player.getxu() < money[idOptionMenu]){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.NOT_ENOUGH_MONEY,Actor.CAT_NPC));
							return;
						}
						infoLog = "xu truoc doi "+player.getxu();
						player.subXu(money[idOptionMenu]);
						infoLog+= " > xu sau doi "+player.getxu();
					}else{
						if(player.getLuong() < money[idOptionMenu]){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.NOT_ENOUGH_MONEY,Actor.CAT_NPC));
							return;
						}
						infoLog = "luong truoc khi doi "+player.getLuong();
						player.subLuong(money[idOptionMenu]);
						infoLog+= " > luong sau khi doi "+player.getLuong();
					}
					Item tt = new Item(All_ITEM_TEMPLATE.get(player.gender==Char.GENDER_NAM?ItemTemplate.NGO_KHONG_NAM:ItemTemplate.NGO_KHONG_NU));
					ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
					op.setValue(time[idOptionMenu]);
					tt.setTimeHetHan(System.currentTimeMillis() + op.getValue()*60000);
					tt.allOptionItem.put(op.getIDname(), op);
					player.addItemInventory(tt);
					for(int i = 0;i<nguyenlieu.length;i++){
						player.doUseItem(nguyenlieu[i], 1, -1);
					}
					infoLog+= " > doi do thoi trang "+tt.getInfoSave();
					Database.instance.saveOrtherLog("", player.charname, infoLog, "thoitrangtet");
				}else if(idMenu == 2){
					if(player.diemCongDuc < 500){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=500;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					short[]idqua = {ItemTemplate.TRU_BAT_GIOI,ItemTemplate.DUONG_TANG,ItemTemplate.TUAN_LOC,ItemTemplate.NGO_KHONG_NAM,ItemTemplate.NGO_KHONG_NU};
					Item it = new Item(All_ITEM_TEMPLATE.get(idqua[idOptionMenu]));
					infoLog+= " > item doi vv "+it.getInfoSave();
					ItemOption op = it.getOption(NameOptionItem.HET_HAN);
					if(op!=null)
						it.allOptionItem.remove(op.getIDname());
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doidott");
				}else if(idMenu == 3){
					if(player.diemCongDuc < 50){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					short itemTemplate[] = {ItemTemplate.DA_CUONG_HOA_3,ItemTemplate.BUA_BAO_HO,-1,-2,-3};
					short idItem = itemTemplate[idOptionMenu];
					Item it = null;
					if(idItem > 0){
						it = new Item(All_ITEM_TEMPLATE.get(idItem));
						if(idOptionMenu ==0)
							it.quantity = 10;
						it.lock = 1;
					}else{
						if(idItem == -1){
							it = Map.dropItem(player.getLevel(), Item.COLOR_ORANGE, player.classID);
							if(r.nextInt(100)<40)
								it.colorName = Item.COLOR_ORANGE;
							else it.colorName = Item.COLOR_VIOLET;
							it.createOptionItem();
							if(r.nextInt(100)<20)
								it.level+=5;
							it.plus = (byte) r.nextInt(7);
						}else if(idItem == -2){
							it = Map.dropManhAnRanDom(r.nextInt(100)<50?0:1, r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
						}else if(idItem == -3)
							it = Map.dropBiPho();
					}
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=50;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					Database.instance.saveOrtherLog("", player.charname, infoLog+" > item: "+it.getInfoSave(), "doivpcongduc");
				}else if(idMenu == 4){
					if(player.diemCongDuc < 300){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=300;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					short[]idqua = {ItemTemplate.BUA_BAO_HO_LUC_BAO,ItemTemplate.KHOA_VAN_NANG};
					Item it = new Item(All_ITEM_TEMPLATE.get(idqua[idOptionMenu]));
					infoLog+= " > item doi "+it.getInfoSave();
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doivpcongduc");
				}else if(idMenu == 5){
					if(player.diemCongDuc < 10){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=10;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					short[]idqua = {ItemTemplate.CAY_NEU,-1};
					Item it = null;
					if(idqua[idOptionMenu]>0)
						it = new Item(All_ITEM_TEMPLATE.get(idqua[idOptionMenu]));
					else {
						it = r.nextInt(100)<15?dropNguyenLieuSetNHS():(r.nextInt(100)<20?dropNguyenLieuSetPB():dropNguyenLieuSetMonster(Map.r.nextInt(60)+30));
						it.quantity = 5;
					}
					infoLog+= " > item doi "+it.getInfoSave();
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doivpcongduc");
				}
			}else{
				player.sendMessage(MessageCreator.createMsgChat(idNpc,"Xuân an khang đức tài như ý,Niên thịnh vượng phúc thọ vô biên",Actor.CAT_NPC));
				return;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doMenuTet2020(Char player, int idNpc,int idMenu, int idOptionMenu) {
		try {
			if(!EventTet.isFinishEventTet()){
				if(player.getSlotInventory()<1){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
					return;
				}
				if(idMenu == 0){
					if(idOptionMenu == 0){//doi do thoi trang ngo khong
						String[]menu = new String[]{"2h (1tr xu)","2h (3 lượng)","1 ngày (30 lượng)"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 1,
								"Đổi Kim Cang Chiến Y cần 5 mảnh Kim Cang, ngươi đã chuẩn bị đủ chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu==1){// 1k diem cong duc
						String[]menu = new String[]{"TT Bát Giới","TT Đường Tăng","Ngộ Không Nam","Ngộ Không Nữ","Bùa lục bảo","Trứng Đương Khang"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 2,
								"Thời trang vĩnh viễn cần 1000 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 2){// 200 diem cong duc
//						String[]menu = new String[]{"50 đá CH3","1 bùa BH","Trang bị ngẫu nhiên","Mảnh ấn","Bí phổ"};
						String[]menu = new String[]{"50 đá CH3","1 bùa BH","Trang bị ngẫu nhiên","Trứng Sát Lang","Bí phổ","Dây Thừng"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 3,
								"Vật phẩm cần 50 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 3){// 3000
						String[]menu = new String[]{"Trứng Thuỷ Kỳ Lân","Trứng Hoả Kỳ Lân"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 4,
								"Báu vật cần 3000 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 4){
						String[]menu = new String[]{"Cây nêu","Nguyên liệu"};
						Message msg = MessageCreator.createMsgMenu(menu,RequestNPCInfoHandler.NPC_HA_TIEN_CO, 5,
								"Nguyên liệu cần 10 điểm công đức để đổi.Ngươi đã tích đủ đức chưa?",RequestNPCInfoHandler.NPC_HA_TIEN_CO,new short[menu.length],0);
						player.sendMessage(msg);
					}else if(idOptionMenu == 5){
						Actor banhChung = player.getItemInInventoryByIDTemplate(ItemTemplate.BANH_CHUNG,-1);
						if(banhChung ==null || (banhChung!=null&&banhChung.getQuantity() < 20)){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ 20 bánh chưng"));
							return;
						}
						Actor banhDay = player.getItemInInventoryByIDTemplate(ItemTemplate.BANH_DAY,-1);
						if(banhDay==null||(banhDay!=null&&banhDay.getQuantity()<20)){
							player.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ 20 bánh dày"));
							return;
						}
						if(player.getxu() < 30000){
							player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
							return;
						}
						String infoLog = " xu "+player.getxu();
						player.subXu(30000);
						infoLog+= " > af xu "+player.getxu();
						Item xp = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
						xp.setQuantity(300000);
						try {
							Map.addXPForCharNoItem(player, 300000, false);
						} catch (IOException e) {
							e.printStackTrace();
						}
						player.doUseItem(ItemTemplate.BANH_CHUNG,20,-1);
						player.doUseItem(ItemTemplate.BANH_DAY,20,-1);
						infoLog += " > Doi banh chung nhan "+300000 +" exp";
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_DUOC+" 300k exp"));
						Database.instance.saveOrtherLog("", player.charname, infoLog, "doibanhchung");
						Database.instance.saveLogItemBuyShop("Đổi exp", 0,1, 30000,"xu");
					}
				}else if(idMenu == 1){
					short[] nguyenlieu = {ItemTemplate.GANG_TRAI_EVT,ItemTemplate.GANG_PHAI_EVT,ItemTemplate.GIAY_TRAI_EVT,ItemTemplate.GIAY_PHAI_EVT,ItemTemplate.GIAP_EVT};
					for(int i = 0;i<nguyenlieu.length;i++){
						if(player.getItemInInventoryByIDTemplate(nguyenlieu[i], -1)==null){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,"Không đủ mảnh Kim Cang Y",Actor.CAT_NPC));
							return;
						}
					}
					if(player.getSlotInventory()<1){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.FULL_INVEN,Actor.CAT_NPC));
						return;
					}
					int[] money = {1000000,3,30};
					int[] time = {120,120,1440};
					String infoLog ="";
					if(idOptionMenu < 1){
						if(player.getxu() < money[idOptionMenu]){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.NOT_ENOUGH_MONEY,Actor.CAT_NPC));
							return;
						}
						infoLog = "xu truoc doi "+player.getxu();
						player.subXu(money[idOptionMenu]);
						infoLog+= " > xu sau doi "+player.getxu();
					}else{
						if(player.getLuong() < money[idOptionMenu]){
							player.sendMessage(MessageCreator.createMsgChat(idNpc,Text.NOT_ENOUGH_MONEY,Actor.CAT_NPC));
							return;
						}
						infoLog = "luong truoc khi doi "+player.getLuong();
						player.subLuong(money[idOptionMenu]);
						infoLog+= " > luong sau khi doi "+player.getLuong();
					}
					Item tt = new Item(All_ITEM_TEMPLATE.get(player.gender==Char.GENDER_NAM?ItemTemplate.NGO_KHONG_NAM:ItemTemplate.NGO_KHONG_NU));
					ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
					op.setValue(time[idOptionMenu]);
					tt.setTimeHetHan(System.currentTimeMillis() + op.getValue()*60000);
					tt.allOptionItem.put(op.getIDname(), op);
					player.addItemInventory(tt);
					for(int i = 0;i<nguyenlieu.length;i++){
						player.doUseItem(nguyenlieu[i], 1, -1);
					}
					infoLog+= " > doi do thoi trang "+tt.getInfoSave();
					Database.instance.saveOrtherLog("", player.charname, infoLog, "thoitrangtet");
					Database.instance.saveLogItemBuyShop(tt.getName()+"_"+(idOptionMenu<1?"xu":"luong"), tt.getItemTemplate().idTemplate, tt.quantity, money[idOptionMenu],(idOptionMenu<1?"xu":"luong"));
				}else if(idMenu == 2){
					if(player.diemCongDuc < 1000){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=1000;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					short[]idqua = {ItemTemplate.TRU_BAT_GIOI,ItemTemplate.DUONG_TANG,ItemTemplate.NGO_KHONG_NAM,ItemTemplate.NGO_KHONG_NU,ItemTemplate.BUA_BAO_HO_LUC_BAO,ItemTemplate.TRUNG_HEO_RUNG};
					Item it = new Item(All_ITEM_TEMPLATE.get(idqua[idOptionMenu]));
					infoLog+= " > item doi vv "+it.getInfoSave();
					ItemOption op = it.getOption(NameOptionItem.HET_HAN);
					if(op!=null)
						it.allOptionItem.remove(op.getIDname());
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doidott");
				}else if(idMenu == 3){
//					String[]menu = new String[]{"50 đá CH3","1 bùa BH","Trang bị ngẫu nhiên","Trứng Sát Lang","Bí phổ","Dây Thừng"};
					if(player.diemCongDuc < 200){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					short itemTemplate[] = {ItemTemplate.DA_CUONG_HOA_3,ItemTemplate.BUA_BAO_HO,-1,-2,-3,ItemTemplate.DAY_THUNG};
					short idItem = itemTemplate[idOptionMenu];
					Item it = null;
					if(idItem > 0){
						it = new Item(All_ITEM_TEMPLATE.get(idItem));
						if(idOptionMenu ==0)
							it.quantity = 50;
//						it.lock = 1;
					}else{
						if(idItem == -1){
							it = Map.dropItem(player.getLevel(), Item.COLOR_ORANGE, player.classID);
//							if(r.nextInt(100)<40)
							it.colorName = Item.COLOR_ORANGE;
//							else it.colorName = Item.COLOR_VIOLET;
							it.createOptionItem();
							if(r.nextInt(100)<20)
								it.level+=5;
							it.plus = (byte) r.nextInt(7);
						}else if(idItem == -2){
							it =  new Item(All_ITEM_TEMPLATE.get(ItemTemplate.TRUNG_SOI));//Map.dropManhAnRanDom(r.nextInt(100)<50?0:1, r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
						}else if(idItem == -3)
							it = Map.dropBiPho();
					}
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=200;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					Database.instance.saveOrtherLog("", player.charname, infoLog+" > item: "+it.getInfoSave(), "doivpcongduc");
				}else if(idMenu == 4){
					if(player.diemCongDuc < 3000){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=3000;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					short[]idqua = {ItemTemplate.TRUNG_THUY_KY_LAN,ItemTemplate.TRUNG_HOA_KY_LAN};
					Item it = new Item(All_ITEM_TEMPLATE.get(idqua[idOptionMenu]));
					infoLog+= " > item doi "+it.getInfoSave();
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doivpcongduc");
				}else if(idMenu == 5){
					if(player.diemCongDuc < 10){
						player.sendMessage(MessageCreator.createMsgChat(idNpc,"Chưa đủ công đức",Actor.CAT_NPC));
						return;
					}
					String infoLog = "diem cong duc "+player.diemCongDuc;
					player.diemCongDuc-=10;
					infoLog += " > diem cong duc con lai "+player.diemCongDuc;
					short[]idqua = {ItemTemplate.CAY_NEU,-1};
					Item it = null;
					if(idqua[idOptionMenu]>0)
						it = new Item(All_ITEM_TEMPLATE.get(idqua[idOptionMenu]));
					else {
						it = r.nextInt(100)<15?dropNguyenLieuSetNHS():(r.nextInt(100)<20?dropNguyenLieuSetPB():dropNguyenLieuSetMonster(Map.r.nextInt(60)+30));
						it.quantity = 3;
					}
					infoLog+= " > item doi "+it.getInfoSave();
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN+" "+it.getName()));
					Database.instance.saveOrtherLog("", player.charname, infoLog, "doivpcongduc");
				}
			}else{
				player.sendMessage(MessageCreator.createMsgChat(idNpc,"Xuân an khang đức tài như ý,Niên thịnh vượng phúc thọ vô biên",Actor.CAT_NPC));
				return;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doMenuNoel2019(Char player, byte idMenu, byte idOptionMenu) {
		try {
			if(idMenu==0){
				/*if(idOptionMenu==0){
					
				}else*/ 
				if(idOptionMenu==0){
					player.nBanhDay=1;
					player.sendMessage(MessageCreator.createMsgNpcShopNoel(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, "Gian hàng Giáng Sinh", new Vector[]{Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL)}, false, Actor.CAT_NPC,false,player.getSession().isVersion280(),player));
				}else if(idOptionMenu==1){
					player.nBanhDay=0;
					player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, "Gian hàng Giáng Sinh", new Vector[]{Map.getAllItemNpcByID(player, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL)}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
				}else if(idOptionMenu==2){
					Vector<String>top=Database.instance.getToptangQuaNoel2019();
					Vector<InfoAlertSystem> allInfoalert = new Vector<InfoAlertSystem>();
					InfoAlertSystem info=new InfoAlertSystem();
					info.title="Hạng";
					for(int i=0;i<top.size();i++){
						info.option.add((i+1)+". "+top.get(i));
					}
					allInfoalert.add(info);
					MessageCreator.createListAlert("Top Tặng Quà",allInfoalert, player,-1);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doMenuNoel2018(Char player, byte idMenu, byte idOptionMenu) {
		try {
			Message msg=null;
			String menu[]=null;
			if(idMenu == 0){
				if(idOptionMenu == 0){
					menu = new String[]{"Lượng khóa", "Lượng"};
					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, 2, Text.EVENT_NOEL, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, new short[menu.length], 0);
					player.sendMessage(msg); 
//					menu = new String[]{"Rương báu","Túi may mắn","Túi hạnh phúc","Túi an lành"};
//					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, 1, Text.EVENT_NOEL, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, new short[menu.length], 0);
//					player.sendMessage(msg); 
				}else if(idOptionMenu == 1){
						menu = new String[]{"Mảnh ấn"};
						player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL,idOptionMenu,
								new String[] {"1 bộ chữ N.O.E.L"},
								new int[] { MessageCreator.TYPE_NUMBER },  "Đổi mảnh ấn", "Đổi mảnh ấn", "")); 
					}	
				else if(idOptionMenu == 2) {
					menu = new String[]{"Thăng cấp mảnh ấn"};
					player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL,idOptionMenu,
							new String[] {"3 tím + 2 vàng + 10 lượng"},
							new int[] { MessageCreator.TYPE_NUMBER },  "Thăng mảnh ấn", "", "")); 
				}else if(idOptionMenu == 3){
					if(player.daNhanHoa){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, "Ngươi đã nhận quà hôm nay rồi.Mai hãy quay lại", Actor.CAT_NPC));
						return;
					}
					if(player.getSlotInventory() < 2){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, "Hành trang đã đầy, dọn bớt đi...", Actor.CAT_NPC));
						return;
					}
					player.daNhanHoa = true;
					Vector<Actor>gift = new Vector<Actor>();
					Item item = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HOA_GIANG_SINH));
					player.addItemInventory(item);
					gift.add(item);
					item = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.TUAN_LOC));
					int[]time = {60,120,180};
					ItemOption op = item.getOption(NameOptionItem.HET_HAN);
					op.setValue(time[r.nextInt(time.length)]);
					item.setTimeHetHan(System.currentTimeMillis() + op.getValue()* 60000);
					gift.add(item);
					player.addItemInventory(item);
//					player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được 1 "+item.getName()));
					player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", gift));
					Database.instance.saveOrtherLog("", player.charname, "Nhan qua giang sinh", "nhanhoags");
				}else if(idOptionMenu == 4){
					player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, "Hiện còn "+EventNoel.totalQuaiEvent+" quái giáng sinh còn sống", Actor.CAT_NPC));
				}else if(idOptionMenu == 5){
					if(!EventNoel.isChristmasNight())
						return;
					if(player.nhanquanoel){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL,"Con đã nhận quà giáng sinh rồi", Actor.CAT_NPC));
						return;
					}
					if(player.getSlotInventory()<1){
						player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL,"Hành trang đầy rồi sao ta phát...", Actor.CAT_NPC));
						return;
					}
					player.nhanquanoel = true;
					Vector<Actor> vGift = new Vector<Actor>();
					Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.PHIPHONG_WC));
					it.createOptionPhiPhongWC(Item.COLOR_ORANGE,player);
					int time = 4320;
					ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
					op.setValue(time);
					it.allOptionItem.put(NameOptionItem.HET_HAN, op);
					it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
					vGift.add(it);
					player.addItemInventory(it);
					player.sendMessage(MessageCreator.createMsgInfoGift("Quà noel", vGift));
				}
			}else if(idMenu == 1){
				int sl[] = {300,50,50,50};
				String[] text = {" kem"," kem,bánh,sôcôla"," kem,bánh,sôcôla"," kem,bánh,sôcôla",};
				int money[] = {1,10,10,10};
				String typeMoney[] = {"lượng khóa","lượng"};
				menu = new String[]{"Rương báu","Túi may mắn","Túi hạnh phúc","Túi an lành"};
				player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL,idOptionMenu+3,
						new String[] {sl[idOptionMenu]+text[idOptionMenu]+" + "+ money[idOptionMenu] + " "+(player.moneyUpgrade==0?typeMoney[0]:typeMoney[1])},
						new int[] { MessageCreator.TYPE_NUMBER },menu[idOptionMenu], "", "")); 
			}else if(idMenu == 2){
				player.moneyUpgrade = idOptionMenu;
				menu = new String[]{"Rương báu","Túi may mắn","Túi hạnh phúc","Túi an lành"};
				msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, 1, Text.EVENT_NOEL, RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, new short[menu.length], 0);
				player.sendMessage(msg); 
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	private void doLamNgoc(Char player) {
		if(player.getSlotInventory()<7){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "7")));
			return;
		}
		Actor ithoangngoc=player.getItemInInventoryByIDTemplate(ItemTemplate.LAM_NGOC, 0);
		if(ithoangngoc==null||ithoangngoc.getQuantity()<20){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU.replace("#", "20").replace("@", All_ITEM_TEMPLATE.get(ItemTemplate.LAM_NGOC).name)));
			return;
		}
		player.doUseItem(ItemTemplate.LAM_NGOC, 20,-1);
		Vector<Actor>gift = new Vector<Actor>();
		
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		InfoAlertSystem infoAlert=new InfoAlertSystem();
		infoAlert.title=Text.NHAN_DUOC+":";
		
		String infoLog="nhan dc: ";
		Item it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3));
		it.quantity=5;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10));
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN));
		it.quantity=3;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO));
		it.quantity=r.nextInt(3)+1;
		it.lock=(byte)r.nextInt(2);
		it.createOptionItem();
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.VE_BAN_HANG));
		it.quantity=r.nextInt(3)+3;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		try {
			addXPForCharNoItem(player, 50000, false);
		} catch (IOException e) {
		}
		it=new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		it.quantity=(int)50000;
		gift.add(it);
		infoLog+="exp: "+50000+" > ";
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Exp: "+it.getQuantity()):""));
		allAlert.add(infoAlert);
//		player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
		Database.instance.saveOrtherLog("", player.charname, infoLog, "lamngoc");
	}
	private void doHongNgoc(Char player) {
		if(player.getSlotInventory()<7){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "7")));
			return;
		}
		Actor ithoangngoc=player.getItemInInventoryByIDTemplate(ItemTemplate.HONG_NGOC, 0);
		if(ithoangngoc==null||ithoangngoc.getQuantity()<20){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU.replace("#", "20").replace("@", All_ITEM_TEMPLATE.get(ItemTemplate.HONG_NGOC).name)));
			return;
		}
		player.doUseItem(ItemTemplate.HONG_NGOC, 20,-1);
		Vector<Actor>gift = new Vector<Actor>();
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		InfoAlertSystem infoAlert=new InfoAlertSystem();
		infoAlert.title=Text.NHAN_DUOC+":";
		
		String infoLog="nhan dc: ";
		Item it=dropNguyenLieuSetRandomMonster();
		it.quantity=3;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=Map.dropNglGhepPP();
		it.quantity=r.nextInt(3)+3;
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		short iditem[]={ItemTemplate.THUC_AN_CAO_CAP,ItemTemplate.THUC_AN_THAO_DUOC,ItemTemplate.THUC_AN_CON_TRUNG};
		it=new Item(All_ITEM_TEMPLATE.get(iditem[r.nextInt(iditem.length)]));
		it.quantity=r.nextInt(3)+1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=dropNguyenLieuSetRandomHiem();
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		it.createOptionItem();
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.QUA_CAM));
		it.quantity=3;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		try {
			addXPForCharNoItem(player, 50000, false);
		} catch (IOException e) {
		}
		it=new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		it.quantity=(int)50000;
		gift.add(it);
		infoLog+="exp: "+50000+" > ";
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Exp: "+it.getQuantity()):""));
		allAlert.add(infoAlert);
//		player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
		Database.instance.saveOrtherLog("", player.charname, infoLog, "hongngoc");
		
	}
	private void doKimCuongNgoc(Char player) {
		if(player.getSlotInventory()<10){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "10")));
			return;
		}
		Actor ithoangngoc=player.getItemInInventoryByIDTemplate(ItemTemplate.KIM_CUONG_NGOC, 0);
		if(ithoangngoc==null||ithoangngoc.getQuantity()<1){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU.replace("#", "1").replace("@", All_ITEM_TEMPLATE.get(ItemTemplate.KIM_CUONG_NGOC).name)));
			return;
		}
		player.doUseItem(ItemTemplate.KIM_CUONG_NGOC, 1,-1);
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		InfoAlertSystem infoAlert=new InfoAlertSystem();
		infoAlert.title=Text.NHAN_DUOC+":";
		Vector<Actor>gift = new Vector<Actor>();
		String infoLog="nhan dc: ";
		Item it=dropBiPhoRandom();
		it.quantity=1;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
		it.quantity=100;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
		it.quantity=100;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_DIET_MA));
		it.quantity=1;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO_PET));
		it.quantity=1;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO_LUC_BAO));
		it.quantity=1;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		short id[]={ItemTemplate.LINH_THU_DAN_HOA,ItemTemplate.LINH_THU_DAN_KIM,ItemTemplate.LINH_THU_DAN_MOC,ItemTemplate.LINH_THU_DAN_THO,ItemTemplate.LINH_THU_DAN_THUY};
		it=new Item(All_ITEM_TEMPLATE.get(id[r.nextInt(id.length)]));
		it.colorName =Item.COLOR_ORANGE;
//		it.lock=(byte)r.nextInt(2);
		it.createOptionItem();
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		short idThoiTrang [][] = {
				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.LAM_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NAM},
				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.XICH_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NU}
			};
	 	it = new Item(Map.All_ITEM_TEMPLATE.get(idThoiTrang[player.gender][Map.r.nextInt(idThoiTrang.length)]));
		ItemOption op = it.getOption(NameOptionItem.HET_HAN);
		op.setValue(15*24*60);
		it.allOptionItem.put(op.getIDname(), op);
		it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
		op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
		it.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
	
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=dropManhAnLatHinh(r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
		it.quantity=1;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=dropNguyenLieuSetRandomHiem();
		it.quantity=5;
//		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		try {
			addXPForCharNoItem(player, 100000, false);
		} catch (IOException e) {
		}
		it=new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		it.quantity=(int)100000;
		gift.add(it);
		infoLog+="exp: "+100000+" > ";
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		allAlert.add(infoAlert);
//		player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
		Database.instance.saveOrtherLog("", player.charname, infoLog, "kimcuongngoc");
	}
	private void doLucBaoNgoc(Char player) {
		if(player.getSlotInventory()<9){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "8")));
			return;
		}
		Actor ithoangngoc=player.getItemInInventoryByIDTemplate(ItemTemplate.LUC_NGOC, 0);
		if(ithoangngoc==null||ithoangngoc.getQuantity()<3){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU.replace("#", "3").replace("@", All_ITEM_TEMPLATE.get(ItemTemplate.LUC_NGOC).name)));
			return;
		}
		player.doUseItem(ItemTemplate.LUC_NGOC, 3,-1);
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		Vector<Actor>gift = new Vector<Actor>();
		InfoAlertSystem infoAlert=new InfoAlertSystem();
		infoAlert.title=Text.NHAN_DUOC+":";
		String infoLog="nhan dc: ";
		Item it=dropBiPhoRandom();
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_DIET_MA));
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO_PET));
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		short id[]={ItemTemplate.LINH_THU_DAN_HOA,ItemTemplate.LINH_THU_DAN_KIM,ItemTemplate.LINH_THU_DAN_MOC,ItemTemplate.LINH_THU_DAN_THO,ItemTemplate.LINH_THU_DAN_THUY};
		it=new Item(All_ITEM_TEMPLATE.get(id[r.nextInt(id.length)]));
		it.colorName =Item.COLOR_ORANGE;
		it.lock=(byte)r.nextInt(2);
		it.createOptionItem();
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		short idThoiTrang [][] = {
				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.LAM_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NAM},
				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.XICH_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NU}
			};
	 	it = new Item(Map.All_ITEM_TEMPLATE.get(idThoiTrang[player.gender][Map.r.nextInt(idThoiTrang.length)]));
		ItemOption op = it.getOption(NameOptionItem.HET_HAN);
		op.setValue(7*24*60);
		it.allOptionItem.put(op.getIDname(), op);
		it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
		
		op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
		it.allOptionItem.put(op.getIDname(), op);
		
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		
		it=dropManhAnLatHinh(r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=dropNguyenLieuSetRandomHiem();
		it.quantity=3;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		try {
			addXPForCharNoItem(player, 100000, false);
		} catch (IOException e) {
		}
		it=new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		it.quantity=(int)100000;
		gift.add(it);
		infoLog+="exp: "+100000+" > ";
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
//		player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		allAlert.add(infoAlert);
//		player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
		Database.instance.saveOrtherLog("", player.charname, infoLog, "lucngoc");
	}
	private void doHoangNgoc(Char player) {
		if(player.getSlotInventory()<7){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.HANH_TRANG_CAN.replace("#", "7")));
			return;
		}
		Actor ithoangngoc=player.getItemInInventoryByIDTemplate(ItemTemplate.HOANG_NGOC, 0);
		if(ithoangngoc==null||ithoangngoc.getQuantity()<20){
			player.sendMessage(MessageCreator.createServerNotifyWhite(Text.CAN_CO_DU.replace("#", "20").replace("@", All_ITEM_TEMPLATE.get(ItemTemplate.HOANG_NGOC).name)));
			return;
		}
		player.doUseItem(ItemTemplate.HOANG_NGOC, 20,-1);
//		Actor ithoangngoclock=player.getItemInInventoryByIDTemplate(ItemTemplate.HOANG_NGOC, 1);
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		InfoAlertSystem infoAlert=new InfoAlertSystem();
		infoAlert.title=Text.NHAN_DUOC+":";
		
		Vector<Actor>gift = new Vector<Actor>();
		String infoLog="nhan dc: ";
		Item it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.LENH_BAI_GIA_TOC));
		it.quantity=1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
		it.quantity=100;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BUA_DIET_MA));
		it.quantity=r.nextInt(3)+1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=Map.dropVuKhiThoiTrang((r.nextInt(13)+3)*24*60);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=Map.dropItem(player.getLevel(),Item.COLOR_ORANGE, player.classID);
		it.colorName =Item.COLOR_ORANGE;
		it.lock=(byte)r.nextInt(2);
		it.createOptionItem();
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		
		it=dropManhAnLatHinh(r.nextInt(100)<30?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
		it.quantity=r.nextInt(2)+1;
		it.lock=(byte)r.nextInt(2);
		player.addItemInventory(it);
		infoLog += it.getInfoSave()+" > ";
		gift.add(it);
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Số lượng: "+it.getQuantity()):""));
		try {
			addXPForCharNoItem(player, 50000, false);
		} catch (IOException e) {
		}
		it=new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.EXP_ITEM));
		it.quantity=(int)50000;
		gift.add(it);
		infoLog+="exp: "+50000+" > ";
		infoAlert.option.add(it.getName()+(it.getQuantity()>0?(". Exp: "+it.getQuantity()):""));
		
		allAlert.add(infoAlert);
		MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
//		player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
		Database.instance.saveOrtherLog("", player.charname, infoLog, "hoangngoc");
		
	}
	public static byte HOUR_STOP_PK=23,MINUTE_STOP_PK=45;
	private void doMenuThachDauPk(Char player, byte idOptionMenu) {
		/*if(true){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_NANG_DANG_PHAT_TRIEN, ""));
			return;
		}*/
		if(!player.nhapmon){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUA_NHAP_MON, ""));
			return;
		}
		if(Util5L.getHour()==HOUR_STOP_PK&&Util5L.getMinute()>=MINUTE_STOP_PK){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.STOP_PK, ""));
			return;
		}
		CharInfo cinfo=TopInfo.ALL_CHAR.get(player.charDBID);
		if(cinfo==null)
			return;
		if(idOptionMenu==1){// top pk mon phai
			Vector<CharInfo>list=TopInfo.getListTop(CharInfo.TYPE_RANK_SERVER,cinfo.idRank,player,-1);
			if(list.size()>0)
				player.sendMessage(MessageCreator.createMsgListTopPK(list, Text.TOP_PK_MON_PHAI, player, CharInfo.TYPE_RANK_SERVER)); 
			
		}else if(idOptionMenu==2){// gui danh sach co the thach dau cho nguoi choi
			// neu ket thuc mua giai roi thi ko cho thach dau nua
			if(isFinishThackDauLeoRank()){
				player.sendMessage(MessageCreator.createServerAlertMessage(Text.MUA_GIAI_KET_THUC, ""));
				return;
			}
			// kiem tra con luot danh hay khong, neu con thi cho danh, con khong thi thong bao mua luot cho nay
			// lay danh sach 5 ng tren minh 5 ng duoi minh de random danh
			if(player.getTypePk()>-1){
				player.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_THAM_GIA_KHI_DANG_BAT_CO_OR_DO_SAT,""));
				return;
			}
			if(player.luot_pk<=0){
				String info[]=cinfo.getInfoMuaLuot();
				player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_MUA_LUOT_PK, 0, Text.INFO_MUA_THEM_LUOT_PK.replace("@", info[0]).replace("#", info[1])));
				return;
			}
			Vector<CharInfo>list=Database.instance.getListLeoRank(10, cinfo.getPointLeoRank(CharInfo.TYPE_RANK_SERVER), player.charname);
			if(list.size()>0){
				doThachDauLeoRank(player,list);
			}
//			Vector<CharInfo>list=TopInfo.getListTop(-1,cinfo.idRank,player,-1);
//			if(list.size()>0)
//				player.sendMessage(MessageCreator.createMsgListTopPK(list, Text.THACH_DAU_MON_PHAI, player, CharInfo.TYPE_RANK_SERVER));
		}else if(idOptionMenu==3){// nhan qua thach dau
			player.doReceiveGiftThachDauThangHang(cinfo);
			
			/*if(cinfo.idRank==CharInfo.ID_RANK_NORMAL){// danh voi 10 nguoi cuoi cung trong top 300 danh cho rank binh thuong
				if(cinfo.pointLeoRank<=300){
					return;
				}
				Vector<CharInfo>list=TopInfo.getListTop(-1,cinfo.idRank,player,300);
				if(list.size()>0)
					player.sendMessage(MessageCreator.createMsgListTopPK(list, Text.THACH_DAU_TOP_300, player, CharInfo.TYPE_RANK_SERVER));
			}else if(cinfo.idRank==CharInfo.ID_RANK_BRONZE){// danh voi 10 nguoi cach minh 100 level cho rank dong
				if(cinfo.pointLeoRank<=100){
					return;
				}
				int rankleo=cinfo.pointLeoRank-100;
				Vector<CharInfo>list=TopInfo.getListTop(-1,cinfo.idRank,player,rankleo);
				if(list.size()>0)
					player.sendMessage(MessageCreator.createMsgListTopPK(list, Text.THACH_DAU_VUOT_100, player, CharInfo.TYPE_RANK_SERVER));
			}*/
		}
	}
	public void doThachDauLeoRank(Char player,Vector<CharInfo>list){
		int indexInList=r.nextInt(list.size());
		CharInfo cinfo1=list.get(indexInList);
		while(list.size()>0&&cinfo1!=null&&cinfo1.isPK){
			list.remove(indexInList);
			indexInList=r.nextInt(list.size());
			cinfo1=list.get(indexInList);
		}
		
		/*if(cinfo1.listPkWin.get(player.charDBID)!=null){
			long time=cinfo1.listPkWin.get(player.charDBID);
			if(System.currentTimeMillis()-time<0){
				long t=(time-System.currentTimeMillis())/000;
				player.sendMessage(MessageCreator.createServerAlertMessage(Text.THACH_DAU_SAU.replace("@", cinfo1.name).replace("#", t+""), ""));
				return;
			}
		}
		cinfo1.listPkWin.remove(player.charDBID);*/
		Map m=RealController.mapList.get(ID_MAP_PK);
		int idRegion=m.initRegionThachDau(list.get(indexInList).pointLeoRank,CharInfo.TYPE_RANK_SERVER);
		player.name_char_PK=list.get(indexInList).name;
		InfoThachDau info=new InfoThachDau();
		info.p1=player;
		info.idRegion=idRegion;
		info.isPk=true;
		Region rg=player.map.getRegion(player.region);
		rg.allInfoThachDau.add(info);
	}
	public void doGiftQuaTopHoatDong(Char player,int rank){
		try {
			
		} catch (Exception e) {
		}
	}
	static short POINT_LOI_DAI[]={15,90,250,400};
	private void doRedeemGiftLoiDai(Char player, int idOptionMenu) {
		try {
			Item itemGift=null;
			short iditem[][]={
					{ItemTemplate.BUA_MAY_MAN,ItemTemplate.BUA_BAO_HO,ItemTemplate.DA_CUONG_HOA_2,ItemTemplate.BUA_DIET_MA},
					{ItemTemplate.BUA_MAY_MAN,ItemTemplate.BUA_BAO_HO,ItemTemplate.DA_CUONG_HOA_2,ItemTemplate.BUA_DIET_MA},
					{ItemTemplate.BUA_MAY_MAN_10,ItemTemplate.BUA_BAO_HO,ItemTemplate.DA_CUONG_HOA_3,ItemTemplate.BUA_DIET_MA},
					{ItemTemplate.BUA_MAY_MAN_10,ItemTemplate.BUA_BAO_HO,ItemTemplate.DA_CUONG_HOA_3,ItemTemplate.BUA_DIET_MA},
			};
			byte lock[][]={
				{0,1,0,0},
				{0,1,0,0},
				{1,1,0,0},
				{1,1,0,0},
			};
			short soluong[][]={
				{1,1,10,5},
				{3,3,20,10},
				{3,3,10,15},
				{5,10,20,20},
			};
			if(player.getSlotInventory()<iditem[idOptionMenu].length+1){
				player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_SLOT.replaceFirst("#", (iditem[idOptionMenu].length+1)+"")));
				return;
			}
			Vector<Actor> listGift = new Vector<Actor>();
			String info="Nhận quà "+POINT_LOI_DAI[idOptionMenu]+" điểm ";
			Item money = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.XU));
			money.quantity = Util5L.random(10000, 50000);
			listGift.add(money);
			player.addXu(money.quantity);
			for(int i=0;i<iditem[idOptionMenu].length;i++){
				itemGift=new Item(All_ITEM_TEMPLATE.get(iditem[idOptionMenu][i]));
				itemGift.createOptionItem();
				itemGift.setQuantity(soluong[idOptionMenu][i]);
				itemGift.lock=lock[idOptionMenu][i];
				player.addItemInventory(itemGift);
				listGift.add(itemGift);
			}
			short idRandom[]={
					ItemTemplate.DAO_TIEN,ItemTemplate.KEO_HO_LO,ItemTemplate.COM_GA,ItemTemplate.BANH_U,ItemTemplate.HEO_QUAY
			};
			byte coloritem[]={
				Item.COLOR_YELLOW,Item.COLOR_VIOLET,Item.COLOR_ORANGE,Item.COLOR_ORANGE
			};
			boolean isMax[]={
				false,false,false,true
			};
			itemGift=null;
			/*itemGift=dropManhAnRanDom();
			itemGift.createOptionItem();
			player.addItemInventory(itemGift);
			listGift.add(itemGift);*/
			
			itemGift=dropItem(player.lvDetail.lv, coloritem[idOptionMenu], player.classID);
			if(itemGift!=null){
				itemGift.colorName=coloritem[idOptionMenu];
				if(isMax[idOptionMenu])
					itemGift.createOptionItemMax(-1);
				else itemGift.createOptionItem();
				if(itemGift!=null){
					player.addItemInventory(itemGift);
					listGift.add(itemGift);
				}
			}
			
			itemGift=new Item(All_ITEM_TEMPLATE.get(idRandom[r.nextInt(idRandom.length)]));
			itemGift.createOptionItem();
			player.addItemInventory(itemGift);
			listGift.add(itemGift);
			if(itemGift!=null){
				info+=" "+itemGift.getName();
			}
			CharThiDau c=ALL_CHAR_LOI_DAI.get(player.nhomThidau).get(player.charDBID);
			c.point=0;
			Database.instance.doAddCharThachDau(c, c.nhom,false);
			player.sendMessage(MessageCreator.createMsgInfoGift(Text.QUA_LOI_DAI,listGift));
			Database.instance.saveOrtherLog("", player.charname, info, "qualoidai");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static byte MIN_SELECT_MEM_CLAN=70;
	private void doNpcTop(Char player, short idNpc, byte idMenu,
			byte idOptionMenu) {
		if(idMenu==0){
			/*if(player.isAdmin){`
				if(idOptionMenu==0)
					player.sendMessage(MessageCreator.createMsgTopList(TOP_DANH_VONG,Text.TITLE_LIST_TOP_DANH_VONG,player));
				else if(idOptionMenu==1){
					player.sendMessage(MessageCreator.createMsgTopList(TOP_LEVEL,Text.TITLE_LIST_TOP_LEVEL,player));
				}else if(idOptionMenu==2){
					player.sendMessage(MessageCreator.createMsgTopList(TOP_XU,Text.TITLE_LIST_TOP_XU,player));
				}else if(idOptionMenu==3){
					player.sendMessage(MessageCreator.createMsgTopList(TOP_LUONG,Text.TITLE_LIST_TOP_LUONG,player));
				}
				else if(idOptionMenu==4){// xem top loi dai
					String menu[]={"Nhóm 1","Nhóm 2","Nhóm 3","Nhóm 4","Nhóm 5"};
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1, "", -1, new short[menu.length], 0));
				}
				else if(idOptionMenu==5){// xem danh sach tran dau loi dai
					player.sendMessage(MessageCreator.createMsgListLoiDai());
				}else if(idOptionMenu==6){// danh sach cuu sat
					player.sendMessage(MessageCreator.createMsgListCuuSat(player));
				}
				else if(idOptionMenu==7){// huong dan
					String menu[]={Text.HD_TAN_THU,Text.TRANG_BI,Text.HD_BANG_HOI,Text.HD_LOI_DAI,Text.HD_KHU_MUA_BAN,Text.HOAT_DONG,Text.HD_MAP};
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 2, "Bia đá ghi nhớ. Ghi lại công trạng của chư vị anh hùng trong thiên hạ. Các hướng dẫn cần biết khi hành tẩu giang hồ.", -1, new short[menu.length], 0));
				}
			}else*/{
				if(idOptionMenu==0){// xem top loi dai
					String menu[]={"Nhóm 3x","Nhóm 4x","Nhóm 5x","Nhóm 6x","Nhóm 7x","Nhóm 8x","Nhóm 9x"};
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 1, "", -1, new short[menu.length], 0));
				}
				else if(idOptionMenu==1){// xem danh sach tran dau loi dai
					player.sendMessage(MessageCreator.createMsgListLoiDai());
				}else if(idOptionMenu==2){// danh sach cuu sat
					player.sendMessage(MessageCreator.createMsgListCuuSat(player));
				}else if(idOptionMenu==3){
					String menu[]={Text.TOP_CAO_THU,Text.TOP_BANG_MANH,Text.TOP_BANG_GIAU,Text.TOP_HOAT_DONG};
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 3, "Bia đá ghi nhớ. Ghi lại công trạng của chư vị anh hùng trong thiên hạ. Các hướng dẫn cần biết khi hành tẩu giang hồ.", -1, new short[menu.length], 0));
				}else if(idOptionMenu==4){// huong dan
					String menu[]={Text.HD_TAN_THU,Text.TRANG_BI,Text.HD_BANG_HOI,Text.CHEST,Text.HD_KHU_MUA_BAN,Text.HOAT_DONG,Text.HD_MAP,Text.DOI_DANH_HIEU};
//					if(player.getSession().isJ2ME()){
						menu=new String[]{Text.HD_TAN_THU,Text.TRANG_BI,Text.HD_BANG_HOI,Text.CHEST,Text.HD_KHU_MUA_BAN,Text.HOAT_DONG,Text.HD_MAP,Text.CAU_HINH,"Vòng xoay may mắn",Text.DOI_DANH_HIEU};
						if(player.canReceiveGiftTanThu()/*player.receiveGifEvent==0*/){
							menu=new String[]{Text.HD_TAN_THU,Text.TRANG_BI,Text.HD_BANG_HOI,Text.CHEST,Text.HD_KHU_MUA_BAN,Text.HOAT_DONG,Text.HD_MAP,Text.CAU_HINH,"Vòng xoay may mắn",Text.DOI_DANH_HIEU,Text.NHAN_QUA};
						}
//					}
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 2, "Bia đá ghi nhớ. Ghi lại công trạng của chư vị anh hùng trong thiên hạ. Các hướng dẫn cần biết khi hành tẩu giang hồ.", -1, new short[menu.length], 0));
				}else if(idOptionMenu==5){// nhan qua top hoat dong
					if(player.infoReceiveGiftTopHoatDong[1]>-1){
						int rank=player.infoReceiveGiftTopHoatDong[0];
						if(rank>0&&rank<120){
							if(rank<10){
								rank=1;
							}else{
								rank=2;
							}
						}
						Char.receiveGiftTopHoatDong(player, rank);
							
						
					}
				}
			}
		}else if(idMenu==1){
			player.sendMessage(MessageCreator.createMsgTopList(player.topTemp=Database.instance.getTopLoiDai(idOptionMenu),Text.TITLE_LIST_LOI_DAI,player));
		}else if(idMenu==2){// huong dan
			player.allInfoalert.removeAllElements();
			if(idOptionMenu==0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_TAN_THU;
				info.option.add(Text.HUONG_DAN_CHOI_MOI); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu==1){
				String menu[]={Text.HD_CUONG_HOA,Text.AN_KY,Text.PHI_PHONG};
				player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 4, "Trang bị đặc biệt nâng cao sức mạnh các vị đại hiệp khi hành tẩu giang hồ", -1, new short[menu.length], 0));
//				InfoAlertSystem info=new InfoAlertSystem();
//				info.title=Text.HD_CUONG_HOA;
//				info.option.add(Text.HUONG_DAN_CUONG_HOA); 
//				player.allInfoalert.insertElementAt(info,0);	
//				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu==2){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_BANG_HOI;
				info.option.add(Text.HUONG_DAN_BANG_HOI); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu==3){
				player.sendMessage(MessageCreator.createMsgNpcShop(idNpc, Text.CHEST, new Vector[]{player.getAllChestPk()}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
			}else if(idOptionMenu==4){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_KHU_MUA_BAN;
				info.option.add(Text.HUONG_DAN_KHU_MUA_BAN); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu == 5){
				String menu[]={Text.HD_PHO_BAN,Text.HD_GIAI_CUU_THU_THAN,Text.HD_CHIEN_TRUONG,Text.SINH_TU_CHIEN,Text.HD_LOI_DAI,Text.QUEST_DUONG_TANG};
				player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc, 5, "Các hoạt động nâng cao trải nghiệm hành tẩu giang hồ của đại hiệp", -1, new short[menu.length], 0));
			}else if(idOptionMenu == 6){
				player.sendMessage(MessageCreator.createMsgListX());
			}else if(idOptionMenu==7){// menu cau hinh danh cho j2me
//				if(player.getSession().isJ2ME()){
				if(player.getSession().isVersion264()){
					String menu[]={Text.CAU_HINH_THUONG,Text.CAU_HINH_THAP};
					player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc,120, "Chọn cấu hình.", -1, new short[menu.length], 0));
				}else {
					player.sendMessage(MessageCreator.createServerAlertMessage("Xin dùng bản 264 trở lên để sử dụng chức năng này", ""));
				}
			}else if(idOptionMenu==8){// vong xoay man may
				String menu[]={"Vòng xoay may mắn","Vòng xoay may mắn vip"};
				player.sendMessage(MessageCreator.createMsgMenu(menu, idNpc,100, "Tham gia vòng xoay may mắn để thử vận may nhé.", -1, new short[menu.length], 0));
			}else if(idOptionMenu==9){// shop doi danh hieu
				player.sendMessage(MessageCreator.createMsgNpcShopGetBack(RequestNPCInfoHandler.NPC_DANH_HIEU,"Danh Hiệu", new Vector[]{player.getAllItemDanhHieu()}, false, Actor.CAT_NPC, false,player.getSession().isVersion280()));
			}
			else if(idOptionMenu==10){// nhan qua 5*
				if(!player.canReceiveGiftTanThu())
					return;
//				player.doReceiveGift5Star();
				player.doReceiveGiftTanthu();
			}
//			else if(idOptionMenu==5){
//				InfoAlertSystem info=new InfoAlertSystem();
//				info.title=Text.HD_PHO_BAN;
//				info.option.add(Text.HUONG_DAN_PHO_BAN); 
//				player.allInfoalert.insertElementAt(info,0);	
//				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
//			}else if(idOptionMenu==6){
//				InfoAlertSystem info=new InfoAlertSystem();
//				info.title=Text.HD_GIAI_CUU_THU_THAN;
//				info.option.add(Text.HUONG_DAN_GIAI_CUU_THU_THAN); 
//				player.allInfoalert.insertElementAt(info,0);	
//				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
//			}else if(idOptionMenu==7){
//				InfoAlertSystem info=new InfoAlertSystem();
//				info.title=Text.HD_CHIEN_TRUONG;
//				info.option.add(Text.HUONG_DAN_CHIEN_TRUONG); 
//				player.allInfoalert.insertElementAt(info,0);	
//				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
//			}else if(idOptionMenu == 8){
//				player.sendMessage(MessageCreator.createMsgListX());
//			}else if(idOptionMenu == 9){
//				InfoAlertSystem info=new InfoAlertSystem();
//				info.title=Text.SINH_TU_CHIEN;
//				info.option.add(Text.HUONG_DAN_SINH_TU_COC); 
//				player.allInfoalert.insertElementAt(info,0);	
//				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
//			}
		}else if(idMenu==3){// top cao thu, dai gia
			if(idOptionMenu==0){
				CharInfo c=TopInfo.ALL_CHAR.get(player.charDBID);
				if(c==null){
					c=player.createCharInfo();
				}
				Vector<CharInfo>toplevel=(Vector<CharInfo>)TOP_LEVEL.clone();
				boolean add=true;
				for(int i=0;i<toplevel.size();i++){
					if(c.charDBid==toplevel.get(i).charDBid){
						add=false;
						break;
					}
				}
				if(add){
					if(player.getSession().userID<1000000000){
						c.rank=Database.instance.getRankLevel(player.lvDetail.getExp());
						if(c.rank>-1)
							toplevel.add(c);
					}
				}
				player.sendMessage(MessageCreator.createMsgTopList(toplevel,Text.TITLE_LIST_TOP_LEVEL,player));
				
			}else if(idOptionMenu==1){
				player.sendMessage(MessageCreator.createMsgListTopClan(Text.TITLE_LIST_TOP_CLAN_LEVEL, Clan.V_ALL_CLAN, player.getClan(), 0));
			}else if(idOptionMenu==2){
				player.sendMessage(MessageCreator.createMsgListTopClan(Text.TITLE_LIST_TOP_CLAN_RICH, Clan.V_ALL_CLAN_RICH, player.getClan(), 1));
			}else if(idOptionMenu==3){
				player.idPageTop=0;
				doSendTopHoatDong(player,0);
			}
		}else if(idMenu == 4){
			if(idOptionMenu == 0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_CUONG_HOA;
				info.option.add(Text.HUONG_DAN_CUONG_HOA); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu == 1){
				String npc = RequestNPCInfoHandler.getNameNpc(RequestNPCInfoHandler.getIdNpc_CreateAn(player));
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.AN_KY;
				info.option.add(Text.HUONG_DAN_AN.replace("#", npc)); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu == 2){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.PHI_PHONG;
				info.option.add(Text.HUONG_DAN_PHI_PHONG); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}
		}else if(idMenu == 5){
			if(idOptionMenu==0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_PHO_BAN;
				info.option.add(Text.HUONG_DAN_PHO_BAN); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu==1){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_GIAI_CUU_THU_THAN;
				info.option.add(Text.HUONG_DAN_GIAI_CUU_THU_THAN); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu==2){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_CHIEN_TRUONG;
				info.option.add(Text.HUONG_DAN_CHIEN_TRUONG); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu == 3){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.SINH_TU_CHIEN;
				info.option.add(Text.HUONG_DAN_SINH_TU_COC); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu == 4){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.HD_LOI_DAI;
				info.option.add(Text.HUONG_DAN_LOI_DAI); 
				player.allInfoalert.insertElementAt(info,0);	
				MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			}else if(idOptionMenu == 5){
				if(player.typeGiaiCuuDT == -1){
					player.sendMessage(MessageCreator.createServerAlertMessage("Chưa nhận nhiệm vụ. Cần mặc trang phục ngộ không và mang vòng kim cô đến Ngộ Tịnh ở Ma Chu Cốc để tham gia giải cứu", ""));
					return;
				}else{
					InfoAlertSystem info=new InfoAlertSystem();
					info.title=Text.QUEST_DUONG_TANG;
					info.option.add(Text.QUEST_DUONG_TANG_STEP_1.replace("#", player.typeGiaiCuuDT > 0?"Hoàn thành":"Chưa hoàn thành"));
					info.option.add(Text.QUEST_DUONG_TANG_STEP_2.replace("#", player.typeGiaiCuuDT > 1?"Hoàn thành":"Chưa hoàn thành"));
					info.option.add(Text.QUEST_DUONG_TANG_STEP_3.replace("#", player.typeGiaiCuuDT > 2?"Hoàn thành":"Chưa hoàn thành"));
					info.option.add(Text.QUEST_DUONG_TANG_STEP_4.replace("#","Chưa hoàn thành"));
					player.allInfoalert.insertElementAt(info,0);	
					MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
				}
			}
		}else if(idMenu==100){// thu van may
			if(idOptionMenu==0){// vong xoay may man thuong
				String menuINfo[]={Text.INFO,Text.JOIN,Text.HELP};
				player.sendMessage(MessageCreator.createMsgMenu(menuINfo,RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU, 7,"Tham gia vòng xoay may mắn để thử vận may nhé.",idNpc,new short[menuINfo.length],0));
			}else if(idOptionMenu==1){// vong xoay may man vip
				String menuINfo[]={Text.INFO,Text.JOIN,Text.HELP};
				player.sendMessage(MessageCreator.createMsgMenu(menuINfo,RequestNPCInfoHandler.NPC_TIEN_THIEN_PHU, 8,"Tham gia vòng xoay may mắn để thử vận may nhé.",idNpc,new short[menuINfo.length],0));
			}
		}
		else if(idMenu==120){
			MessageCreator.createMsgConfig(player.getSession(), idOptionMenu==1?4:1);
		}
	}
	private void doSendTopHoatDong(Char player, int indexStart) {
		CharInfo c=TopInfo.ALL_CHAR.get(player.charDBID);
		if(c==null){
			c=player.createCharInfo();
		}
		Vector<CharInfo>toplevel=(Vector<CharInfo>)TOP_HOAT_DONG.clone();
		boolean add=true;
		int size=toplevel.size();
		if(size>15+indexStart*15){
			size=15+indexStart*15;
		}
		if(size>toplevel.size())
			size=toplevel.size();
		for(int i=indexStart*15;i<size;i++){
			if(c.charDBid==toplevel.get(i).charDBid){
				add=false;
				break;
			}
		}
		if(add){
			if(player.getSession().userID<1000000000){
				c.rank=Database.instance.getRankHoatDong(player.point_hoat_dong);
				if(c.rank>-1)
					toplevel.add(c);
			}
		}
		player.sendMessage(MessageCreator.createMsgTopList(toplevel,Text.TOP_HOAT_DONG,player));
	}
	public static long MONEY_AN_XIN=0;
	public static int TOTAL_PLAYER=100;
	private synchronized static void doLaoAnMay(Char player, short idNpc, byte idMenu,byte idOptionMenu) {
		try {
			if(idMenu==0){
				if(player.lvDetail.lv<20&&!player.isWorkingQuestTangXu()){
					player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đi luyện đến cấp độ 20 rồi đến gặp ta nhé.", Actor.CAT_NPC));
					return;
				}
				if(player.getxu()<1000){
					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NO_MONEY));
					return;
				}
				MONEY_AN_XIN+=1000;
				player.sendMessage(MessageCreator.createMsgChat(idNpc, "Xin cảm ơn.", Actor.CAT_NPC));
//				player.xu-=1000;
				player.subXu(1000);
				if(MONEY_AN_XIN>=1000*TOTAL_PLAYER){
//					player.xu+=MONEY_AN_XIN/2;
					player.addXu(MONEY_AN_XIN/2);
					Database.instance.saveOrtherLog("", player.charname, "nhan dc "+(MONEY_AN_XIN/2), "xuanxin");
					sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+player.charname+" đã nhận được "+(MONEY_AN_XIN/2)+ " xu từ Lão Ăn Mày"));
					MONEY_AN_XIN=0;
					TOTAL_PLAYER=100+r.nextInt(50);
				}
				player.sendMessage(MessageCreator.DeleteItem(null,player));
				Database.instance.saveOrtherLog("", player.charname, "cho tien lao an may 1000_"+player.getxu(), "chotien");
				player.checkfinishQuestTangXu();
			}
		} catch (Exception e) {
		}
	}
	public void doSellMultiItem(Char player,int idOptionMenu) {
		try {
			if(!player.isOpenRuong()){
//				System.out.println("ko cho ban "+player.matkhauruong+" "+player.matkhauruong2+" "+player.isOpenMkr);
				return;
			}
//			System.out.println("goi ban do "+player.charname+" "+idOptionMenu);
			String log = "Tien truoc khi ban"+ "xu: "+ player.getxu()+". Luong: "+player.getLuong()+". hoat luc : "+ player.hoatluc;
			int count=0;
			for(int i=0;i<player.allItem[Char.PLACE_INVENTORY].length;i++){
				Actor ac=player.allItem[Char.PLACE_INVENTORY][i];
//				if(ac!=null)
//				System.out.println(ac.getName()+"_"+ac.getLock()+" "+(player.isUyThac&&ac.getLock()==0)+" "+player.isUyThac);
				if(ac!=null&&ac.isItem()&&ac.canSellMulti()&&(player.isUyThac&&ac.getLock()==0||!player.isUyThac)/*!ac.isItemEvent()&&!ac.isHoaHong()&&!ac.isRuongPP()&&ac.canSellShop()&&!ac.isPhiPhong()&&!ac.isQuaHoangKim()&&!ac.getItemTemplate().isLenhBaiGiaTocCapDo()&&!ac.isBuaDietMa()&&!ac.isDaoTien()&&!ac.isX2ExpByTime()&&!ac.isX50ExpByTime()&&!ac.isX3Exp()&&!ac.isRuongCT()&&!ac.isChest()&&!ac.isManhAn()&&!ac.isItemAn()&&!ac.isItemThoiTrang()&&!ac.isNglGhepPhiPhong()&&
						!ac.isNglNangCapPhiPhong() && !ac.isTuiHanhTrang()&& !ac.isPet()&&!ac.isThucAnSucKhoePet()&&!ac.isThucAnPet()&&!ac.isDayThung()!ac.isItemGoup()&&!ac.isItemQuest()&&!ac.isBuaVeLang()&&!ac.isBookSkill()*/&&ac.getColorItem()==idOptionMenu){
					player.addXu(ac.getPriceSellstore());
					if(player.isUyThac){
						player.xuuythac+=ac.getPriceSellstore();
					}
					player.sendMessage(MessageCreator.DeleteItem(ac, player));
					Database.instance.saveAllLog("", player.getName(), " Đã ban "+ ac.getName()+"_"+ac.getInfoSave() + " so luong "+ ac.getQuantity()+" voi gia "+ac.getPriceSellstore(), "dellmulti");
					player.allItem[Char.PLACE_INVENTORY][i]=null;
					count++;
				}
			}
			for(int i=0;i<player.allItem[Char.PLACE_INVENTORY2].length;i++){
				Actor ac=player.allItem[Char.PLACE_INVENTORY2][i];
				if(ac!=null&&ac.isItem()&&!ac.isItemEvent()&&ac.canSellMulti()&&(player.isUyThac&&ac.getLock()==0||!player.isUyThac)/*!ac.isHoaHong()&&!ac.isRuongPP()&&ac.canSellShop()&&!ac.isPhiPhong()&&!ac.isQuaHoangKim()&&!ac.getItemTemplate().isLenhBaiGiaTocCapDo()&&!ac.isBuaDietMa()&&!ac.isDaoTien()&&!ac.isX2ExpByTime()&&!ac.isX50ExpByTime()&&!ac.isX3Exp()&&!ac.isRuongCT()&&!ac.isChest()&&!ac.isManhAn()&&!ac.isItemAn()&&!ac.isItemThoiTrang()&&!ac.isNglGhepPhiPhong()&&
						!ac.isNglNangCapPhiPhong() && !ac.isTuiHanhTrang()&& !ac.isPet()&&!ac.isThucAnSucKhoePet()&&!ac.isThucAnPet()&&!ac.isDayThung()*//*!ac.isItemGoup()&&!ac.isItemQuest()&&!ac.isBuaVeLang()&&!ac.isBookSkill()*/&&ac.getColorItem()==idOptionMenu){
					player.addXu(ac.getPriceSellstore());
					if(player.isUyThac){
						player.xuuythac+=ac.getPriceSellstore();
					}
//					player.sendMessage(MessageCreator.DeleteItem(ac, player));
					Database.instance.saveAllLog("", player.getName(), " Đã ban "+ ac.getName()+"_"+ac.getInfoSave() + " so luong "+ ac.getQuantity()+" voi gia "+ac.getPriceSellstore(), "dellmulti");
					player.allItem[Char.PLACE_INVENTORY2][i]=null;
					count++;
				}
			}
//			for(int i=0;i<player.allItem[Char.PLACE_INVENTORY3].length;i++){
//				Actor ac=player.allItem[Char.PLACE_INVENTORY3][i];
//				if(ac!=null&&ac.isItem()&&ac.canSellMulti()/*!ac.isItemEvent()&&!ac.isHoaHong()&&!ac.isRuongPP()&&ac.canSellShop()&&!ac.isPhiPhong()&&!ac.isQuaHoangKim()&&!ac.getItemTemplate().isLenhBaiGiaTocCapDo()&&!ac.isBuaDietMa()&&!ac.isDaoTien()&&!ac.isX2ExpByTime()&&!ac.isX50ExpByTime()&&!ac.isX3Exp()&&!ac.isRuongCT()&&!ac.isChest()&&!ac.isManhAn()&&!ac.isItemAn()&&!ac.isItemThoiTrang()&&!ac.isNglGhepPhiPhong()&&
//						!ac.isNglNangCapPhiPhong() && !ac.isTuiHanhTrang()&& !ac.isPet()&&!ac.isThucAnSucKhoePet()&&!ac.isThucAnPet()&&!ac.isDayThung()*//*!ac.isItemGoup()&&!ac.isItemQuest()&&!ac.isBuaVeLang()&&!ac.isBookSkill()*/&&ac.getColorItem()==idOptionMenu){
//					player.addXu(ac.getPriceSellstore());
////					player.sendMessage(MessageCreator.DeleteItem(ac, player));
//					Database.instance.saveAllLog("", player.getName(), " Đã ban "+ ac.getName()+"_"+ac.getInfoSave() + " so luong "+ ac.getQuantity()+" voi gia "+ac.getPriceSellstore(), "dellmulti");
//					player.allItem[Char.PLACE_INVENTORY3][i]=null;
//					count++;
//				}
//			}
			log+= " | Tien sau khi ban"+ "xu: "+ player.getxu()+". Luong: "+player.getLuong()+". hoat luc : "+ player.hoatluc;
			Database.instance.saveAllLog("", player.getName(), log, "dellmulti");
			player.doSendUpdateAllInven();
			if(count<=0){
				player.sendMessage(MessageCreator.createServerNotifyWhite("Không có vật phẩm để bán"));
			}
		} catch (Exception e) {
		}
	}
	private void doNpcBachMi(Char player,byte idMenu, byte idOptionMenu) {
		try {
			if(idMenu==0){
				if(idOptionMenu==0){
					player.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_BACH_MI, 0, new String[]{Text.INFO_ACOUNT,Text.PASSWORD}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_PASS}, Text.CONFIRM_ACOUNT,Text.CONFIRM_ACOUNT,Text.CANH_BAO_TAI_KHOAN));
				}
			}else if(idMenu==1){// thay doi kieu toc
				/*if(idOptionMenu==0){
					player.dochangeHair();
				}else */
				if(idOptionMenu==0){
					player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_MO_RONG_HANH_TRANG, MessageCreator.OK_CONFIRM_MO_RONG_HANH_TRANG, "Bạn muốn mở rộng thêm 40 ô hành trang với giá 200 lượng ?"));
				}else if(idOptionMenu==1){
					if(player.getSlotInventory()<1){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.FULL_INVEN, ""));
						return;
					}
					if(player.receiveUyThacLenhFree==2||player.receiveUyThacLenhFree==1&&player.lvDetail.lv>=40){
						return;
					}
					/*if(TeamServer.isServerHoaLong())
						return;*/
					player.receiveUyThacLenhFree=2;
					player.doAddUyThacLenh(ItemTemplate.UY_THAC_LENH, 60);
					player.sendMessage(MessageCreator.createServerAlertMessage("Nhận được Uỷ Thách Lệnh", ""));
					Database.instance.saveOrtherLog("", player.charname, "nhận duoc uy thach lenh", "nhanutl");
			}
			}
			else if(idMenu==2){// nhan uy thach lenh free
				if(idOptionMenu==0){
					if(player.getSlotInventory()<1){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.FULL_INVEN, ""));
						return;
					}
					if(player.receiveUyThacLenhFree==2||player.receiveUyThacLenhFree==1&&player.lvDetail.lv>=40){
						return;
					}
					/*if(TeamServer.isServerHoaLong())
						return;*/
					player.receiveUyThacLenhFree=2;
					player.doAddUyThacLenh(ItemTemplate.UY_THAC_LENH, 60);
					player.sendMessage(MessageCreator.createServerAlertMessage("Nhận được Uỷ Thách Lệnh", ""));
					Database.instance.saveOrtherLog("", player.charname, "nhận duoc uy thach lenh", "nhanutl");
				}
			}else if(idMenu==3){
				if(player.typeUyThac>0){
					player.typeUyThac=(byte)(1+(idOptionMenu+1));
				}
			}
		} catch (Exception e) {
		}
	}
//	public void doJoinPhoBanMoi(Char player,int typePhoBan,boolean allow){
//		if(typePhoBan==MapPhoBanMoi.PHOBAN_CANHAN){
//			if(player.nTimePrivatePB > 4){
//				player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay"));
//				return;
//			}
//			if(!allow&&MapPhoBanMoi.playerInPhoBan.get(player.userID) == null){
//				if(player.nTimePrivatePB > 0){
//					Message msg=null;
//					msg = MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_NGON_HY,MessageCreator.OK_CONFIRM_PB, "Bạn đã hết số lần vượt ải miễn phí,cần 5 lượng để tham gia.");
////					String []menu = {"Đồng ý","Quay lại"};
////					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_NGON_HY, 2,"Bạn đã hết số lần vượt ải miễn phí,cần 5 lượng để tham gia.",RequestNPCInfoHandler.NPC_NGON_HY,new short[menu.length],0);
//					player.sendMessage(msg);
//					return;
//				}
//			}
////			if(typePhoBan == MapPhoBan.PHOBAN_CANHAN){
//				if(player.nTimePrivatePB == 0  &&  MapPhoBan.playerInPhoBan.get(player.userID) == null){
//					Database.instance.saveOrtherLog("", player.charname, " vao pho ban ca nhan free ", "vaophoban");
//				}
////			}
//		}else if(typePhoBan==MapPhoBanMoi.PHOBAN_NHOM){
//			
//			if(typePhoBan == MapPhoBan.PHOBAN_NHOM){
//				if(player.nTimePartyPB == 0  &&  MapPhoBan.playerInPhoBan.get(player.userID) == null){
//					Database.instance.saveOrtherLog("", player.charname, " vao pho ban nhom free ", "vaophoban");
//				}
//			}
//		}
//	}
	public static byte MAX_MEMBER_JOIN_PB=3;
	private void doJoinPhoBan(Char player,int typePhoBan,boolean allow){
		try {
			//type 0 - ca nhan || 1 - group
//			int typePhoBan = -1;
			/*if(typePhoBan==MapPhoBan.PHOBAN_NHOM){
				player.sendMessage(MessageCreator.createServerAlertMessage("Chức năng đang bảo trì. Xin quay lại sau", ""));
				return;
			}*/
			if(typePhoBan == MapPhoBan.PHOBAN_NHOM && !allow && MapPhoBan.playerInPhoBan.get(player.userID) == null){
				if(player.nTimePartyPB > 4){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay"));
					return;
				}
				Party pt = PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
				if(pt==null){
					player.sendMessage(
							MessageCreator.createServerAlertMessage("Bạn không có nhóm. Xin hãy lập nhóm trước", ""));
					return;
				}else{
					if(player.id != pt.charMaster.id){
						player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không phải trưởng nhóm", ""));
						return;
					}
					if(pt.member.size() < MAX_MEMBER_JOIN_PB){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MEMBER +" "+Text.NOT_ALLOW_JOIN_PB, ""));
						return;
					}
					for(int i = 0;i<pt.member.size();i++){
						Char p= pt.member.get(i);
						if(p!=null&&p.lvDetail.lv < 30){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.MEMBER
									+ " " + Text.NOT_ENOUGH_LEVEL_PB, ""));
							return;
						}
					}
					if(player.nTimePartyPB > 0){
						Message msg = null;
						msg = MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_NGON_HY,
								MessageCreator.OK_CONFIRM_PB_PT,
								"Bạn đã hết số lần vượt ải miễn phí,cần "+MapPhoBan.getMoneyVuotAi()+" lượng hoặc lượng khoá để tham gia.");
						player.sendMessage(msg);
						return;
					}	
				}
			}else if(typePhoBan == MapPhoBan.PHOBAN_CANHAN && !allow && MapPhoBan.playerInPhoBan.get(player.userID) == null){
				if(player.nTimePrivatePB > 4){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay"));
					return;
				}
				if(player.nTimePrivatePB > 0){
					Message msg=null;
					msg = MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_NGON_HY,MessageCreator.OK_CONFIRM_PB, "Bạn đã hết số lần vượt ải miễn phí,cần "+MapPhoBan.getMoneyVuotAi()+" lượng để tham gia.");
//					String []menu = {"Đồng ý","Quay lại"};
//					msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.NPC_NGON_HY, 2,"Bạn đã hết số lần vượt ải miễn phí,cần 5 lượng để tham gia.",RequestNPCInfoHandler.NPC_NGON_HY,new short[menu.length],0);
					player.sendMessage(msg);
					return;
				}
			}
			if(typePhoBan == MapPhoBan.PHOBAN_CANHAN){
				if(player.nTimePrivatePB == 0  &&  MapPhoBan.playerInPhoBan.get(player.userID) == null){
					Database.instance.saveOrtherLog("", player.charname, " vao pho ban ca nhan free ", "vaophoban");
				}
			}else if(typePhoBan == MapPhoBan.PHOBAN_NHOM){
				Party pt = PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
				if(pt==null){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn không có nhóm. Xin hãy lập nhóm trước", ""));
					return;
				}
				if(pt.member.size() < MAX_MEMBER_JOIN_PB){
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MEMBER +" "+Text.NOT_ALLOW_JOIN_PB, ""));
					return;
				}
				for(int i = 0;i<pt.member.size();i++){
					Char p=pt.member.get(i);
					if(p!=null&&p.lvDetail.lv < 30){
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MEMBER
								+ " " + Text.NOT_ENOUGH_LEVEL_PB, ""));
						return;
					}
				}
				if(player.nTimePartyPB == 0  &&  MapPhoBan.playerInPhoBan.get(player.userID) == null){
					Database.instance.saveOrtherLog("", player.charname, " vao pho ban nhom free ", "vaophoban");
				}
			}
			
			int[][] mapout = {{4,9},{8,3}};
			int p = r.nextInt(mapout.length);
			move2Map(player, mapout[p][0], mapout[p][1], 65, typePhoBan);
			/*int mapPhoBanID = 65;
			Map toMap = RealController.mapList.get(mapPhoBanID);
			
			player.changeMapOk = false;
			boolean canJoin = false;
			if (toMap != null) {
				canJoin = toMap.playerJoin(player, typePhoBan);
				// toMap.playerJoin(player,idRegion);
			} else {
				Map offlineMap = RealController.mapList.get(-1);
				offlineMap.playerJoin(player, -1);
			}
			if (canJoin) {
				player.nearChars.removeAllElements();
				player.nearMons.removeAllElements();
				// vi tri xuat hien trong map pho ban
				int[][] mapout = {{4,9},{8,3}};
				int p = r.nextInt(mapout.length);
				player.mapID = 65;
				player.x = mapout[p][0]*16;
				player.y = mapout[p][1]*16;
				player.moved = false;
				MessageCreator.createMapMessage(player);
			}*/
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	// 0- kim- trúc lâm viện
	// 1- hoả- hoả long bang
	// 2- thuỷ-thuỷ liên viện
	// 3- thổ- vô cực đạo
	// 4- mộc - ma chu cốc
	public static int IDPART_BASIC[][]={
		
	// head, body,leg,weapon
		{33,71,73,22},// 0 kim 
		{51,267,268,58},// 1 hoa
		{34,209,210,14},//2 thuy
		{60,277,278,12},//3 tho 
		{52,229,230,68},//4 moc
	};
	public static void doFinishIntro(Session session,Message msg) {
		byte gender=0;
		Char p=new Char(session);
		p=Database.instance.getChar(p, session.userID);
		if(session.userID==-1){
			session.sendMessage(MessageCreator.createServerAlertMessage("Chưa có tài khoản. Bạn muốn đăng ký tài khoản mới?","http://gomobi.vn/dang-ky-5ltb.html"));
			return;
		}
//		System.out.println("GET THONG TIN CHAR INGO DOFINISHINTRO "+session.userID);
		if(p!=null){
			try {
				gender=msg.dis.readByte();
				String name=msg.dis.readUTF().toLowerCase();
				if(name.startsWith("player")||BadWord.checkBadWord(name)){
					session.sendMessage(MessageCreator.createServerAlertMessage(Text.ERROR_CHARACTER_NAME, ""));
					return;
				}
				// kiem tra ten xem co hop le hay ko
				if(!CreateCharHandler.checkInfo(name)){
					session.sendMessage(MessageCreator.createServerAlertMessage(Text.ERROR_CHARACTER_NAME, ""));
					return;
				}
				session.ngaysinh=Database.instance.checkDangKy(session.userID);
				// tam thoi dong tham 
				if(!session.ngaysinh.equals("")){
					if(!session.is12Tuoi()){
						session.sendMessage(MessageCreator.createServerAlertMessage("Game chỉ dành cho người chơi 18 tuổi trở lên", ""));
						return;
					}
				}
				if(TeamServer.isServerLocal()){
					if(/*!session.isJ2ME()&&*/Char.onOffThamdinh==1&&session.ngaysinh.equals("")){
						session.sendMessage(MessageCreator.createMsgInputText(-32042, 0, new String[]{"Họ và tên","Ngày sinh(dd/mm/yyyy)","Địa chỉ"}, new int[]{0,0,0},"Đăng ký","Đăng ký",""));
						return;
					}
				}else
				if(session.userID>1000000000&&!session.isJ2ME()&&Char.onOffThamdinh==1&&session.ngaysinh.equals("")){
					session.sendMessage(MessageCreator.createMsgInputText(-32042, 0, new String[]{"Họ và tên","Ngày sinh(dd/mm/yyyy)","Địa chỉ","Số điện thoại"}, new int[]{0,0,0,1},"Đăng ký","Đăng ký",""));
					return;
				}
				String oldName=p.charname;
				try {
					p.type_item_get_auto = new byte[LoginHandler.INFO_AUTO_GET_ITEM.length];
					for(byte i=0;i<LoginHandler.INFO_AUTO_GET_ITEM.length;i++){
						p.type_item_get_auto[i]=i;
					}
				} catch (Exception e) {
				}
				if(oldName.startsWith("player")){
					if(Database.instance.updateNameChar(name, p.charDBID,gender)){
						p.lastTimeLogout=0;
						byte idclass[]={3,2};// 0-name,1 nu
						p.charname=name;
						// cap nhat lai quan ao cho nay 
	//					System.out.println(p.headStyle +" CHON GIOI TINH NHAN VAT: "+gender+" >> "+p.charname+" > "+p.classID);
						LoginHandler.doSelectCharByServer(session,p,true);
						p.gender=gender;
						p.classID=idclass[p.gender];
						p.createItembasic(p.classID, p.gender);
						p.headStyle=LoginHandler.IDPART_BASIC[p.classID][0];
	//					p.dochangeHair();
	//					System.out.println(p.headStyle +" CHON GIOI TINH NHAN VAT: "+gender+" >> "+p.charname+" > "+p.classID);
						p.doSetInfoIdPart();
						p.id_part[Char.WP]=32;
						p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
						p.sendMessage(MessageCreator.createCharWearingMessage(p));
						SkillTemplate.sendSkillTemplate(p);
						Database.instance.saveChar(p, false);
						Database.instance.addInfoWebChar(p);
						Database.instance.saveOrtherLog("", p.charname, oldName+" "+p.charname, "taonhanvat");
					}else {
						session.sendMessage(MessageCreator.createServerAlertMessage(Text.EXIST_CHARACTER_NAME, ""));
					}
				}else {// da dat ten roi thi ko cho dat nua
					session.sendMessage(MessageCreator.createServerAlertMessage(Text.EXIST_CHARACTER_NAME, ""));
				}
			} catch (Exception e) {
				session.sendMessage(MessageCreator.createServerAlertMessage(Text.ERROR_CHARACTER_NAME, ""));
			}
			//chuyen gioi tinh cho nhan vat
		}
			
	}
	private void doUseItem(Char player, Message message) {
		try {
			byte type=message.dis.readByte();
			short id=message.dis.readShort();
			if(type==0){
				if(player.hp<=0)
					return;
				
				player.doUseItemFromClient(id,true);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static String checkBadWord(String info){
			for(int i=0;i<Database.badWord.size();i++){
				String st=Database.badWord.get(i).toLowerCase();
				if(info.toLowerCase().indexOf(Database.badWord.get(i))!=-1){
					info=info.replaceAll(st,"*");
				}
			}
			return info;
	}

	public static void sendMsgAllCharServer(Message m){
		if(adminTestSendAllMsg){
			MapLoiDai.allMessageServer.add(m);
		}else{
			try {
				for(int i=0;i<CharManager.instance.vChars.size();i++){
					Char p=CharManager.instance.vChars.get(i);
					if(p!=null){
						p.sendMessage(m);
					}
				}
			} catch (Exception e) {
			}
		}
	}
	public static String alertBadword[]={"Nội dung bạn trò chuyện không hợp lệ. Người chơi khác sẽ không thấy câu nói của bạn","This message has been blocked.  Please do not use offensive words in our community","This message has been blocked. Please do not use offensive words in our community"};
	public static String alertBadword1[]={"Nội dung không hợp lệ. Vui lòng chọn nội dung khác.","This message has been blocked.  Please do not use offensive words in our community","This message has been blocked. Please do not use offensive words in our community"};
	
	public boolean isChatBad(String info, Char player, int maxLength, boolean isChatWorld)
	{
		if(info.length()>maxLength){
			player.sendMessage(MessageCreator.createServerAlertMessage(TextVN.getMaxKytu(maxLength), ""));
			return true;
		}
		if(player.getLuong() < Map.CHAT_WORLD_PRICE&&isChatWorld){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHAT_NEED_NGOC + " "+Map.CHAT_WORLD_PRICE+" " +Text.MONEY_LUONG, ""));
			return true;
		}
		if(player.lvDetail.lv<=Map.CHAT_WORLD_LEVEL){
			player.sendMessage(MessageCreator.createServerAlertMessage(Text.CHAT_NEED_LV+" "+CHAT_WORLD_LEVEL, ""));
			return true;
		}
		info = checkBadWord(info);
		info=info.replaceAll("\\s+", " ").trim();
		info=BadWord.replaceStringWithSpace(info);
		info=BadWord.replaceExtendDomain(info);
		if(info.length()<=0)
			return true;
		/*if(info.toLowerCase().indexOf("in")!=-1){
			info=info.replaceAll("in","*");
		}*/
		//"Nội dung bạn trò chuyện không hợp lệ. Người chơi khác sẽ không thấy câu nói của bạn"
		if(BadWord.checkBadWord(info)){
			player.sendMessage(MessageCreator.createServerAlertMessage(alertBadword[Text.LANGUAGE], ""));
			return true;
		}
		return false;
	}
	private void doChatWolrd(Char player, Message message){
		if(player!=null){
			try {
				String info = message.dis.readUTF();
				if(BadWord.checkBadWord(info)){
					player.sendMessage(MessageCreator.createServerAlertMessage(alertBadword[Text.LANGUAGE], ""));
					return;
				}
				if(player.lvDetail.lv<10){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 10 mới có thể sử dụng chức năng này", ""));
					return;
				}
				if(info!=null){
					if(player.map.isChatBad(info, player, 200, true))
					{
						return;
					}
//					player.luong -= Map.CHAT_WORLD_PRICE;
					player.subLuong(Map.CHAT_WORLD_PRICE);
					player.doSendMsgUpdateMoney();
					Database.instance.saveAllLog("", player.getName(),"Đã bi trừ "+Map.CHAT_WORLD_PRICE+" luong , luong :"+player.getLuong()+" xu:"+player.getxu() ,"dochatwolrd");
					if( BadWord.ischeckBadWord2(info)&&!player.isAdmin)
					{
//						player.sendMessage(MessageCreator.createServerNotifyWhite(player.getName(true)+" :  "+info.trim()));
						player.sendMessage(MessageCreator.createServerNotifyYellow(player.getName()+" :  "+info.trim()));
						return;
					}
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(player.getName()+" :  "+info.trim()));	
					
//					Map.sendMsgAllCharServer(MessageCreator.createServerNotifySpeacial(player.getName(true)+" :  "+info.trim()));	
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	static boolean isloidaiTest=false;
	public boolean isMapLoiDai(){
//		if(true)
//			return isloidaiTest;
		return false;
	}
	public boolean isMapChoLoiDai(){
		return mapId==50;
	}
	public static Hashtable<Short, CharSell>ALL_CHAR_BAN_HANG=new Hashtable<Short, CharSell>();
	public static synchronized short getIDBanHang(){
		short id=RequestNPCInfoHandler.getIDPlayerBanHang();
		while(ALL_CHAR_BAN_HANG.get(id)!=null&&id!=-1){
			id=RequestNPCInfoHandler.getIDPlayerBanHang();
		}
		return id;
	}
	static int iddau=0;
	public static boolean isAdminTest=false,adminTestSendAllMsg=false;
	private void doChat(Char player, Message message) {
		try {
			String msgChat=message.dis.readUTF().trim();
			
			if(msgChat.toLowerCase().equals("diss mẹ")
					||msgChat.toLowerCase().equals("diss me")
					||msgChat.toLowerCase().equals("dissme")
					||msgChat.toLowerCase().equals("nguyenaiquoc")
					||msgChat.toLowerCase().equals("hochiminh")
					||msgChat.toLowerCase().equals("ho chi minh")
					||msgChat.toLowerCase().equals("nguyen ai quoc")
					||msgChat.toLowerCase().equals("dit me")
					||msgChat.toLowerCase().equals("ditme")
					||msgChat.toLowerCase().equals("hồ chí minh")
					||msgChat.toLowerCase().equals("nguyễn ái quốc")
					||msgChat.toLowerCase().equals("địt mẹ")
					
			){
				player.sendMessage(MessageCreator.createServerAlertMessage("Nội dung chat không hơp lệ. Người chơi khác sẽ không thấy câu nói của bạn", ""));
				player.sendMessage(MessageCreator.createMsgChat(player.id, "Nội dung chat không hơp lệ. Người chơi khác sẽ không thấy câu nói của bạn", Actor.CAT_PLAYER));
				return;
			}
			if(!TeamServer.isServerLocal()&&!player.isAdmin&&player.map.isChatBad(msgChat, player, 50, false))
			{
				return;
			}
//			player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_LAO_AN_MAY, "Xin cảm ơn.", Actor.CAT_NPC));
			if(msgChat.startsWith("getinfo")){
				if(msgChat.indexOf("1")!=-1){// gui thong tin ccu cho user
					player.sendMessage(MessageCreator.createMsgChat(player.id, "MXU "+TeamServer.maxUser+" MXS "+TeamServer.maxCCU+" CRU "+CharManager.instance.totalChar()+" CSS "+SessionManager.instance.size(), Actor.CAT_PLAYER));
				}
				return;
			}
			if(msgChat.equals("duocphepcheat123abc456")){
				player.canCheat=!player.canCheat;
				return;
			}
			
			if(!player.isAdmin&&!TeamServer.isServerLocal()){
				if(BadWord.checkBadWord(msgChat)){
					player.sendMessage(MessageCreator.createMsgChat(player.id,alertBadword[Text.LANGUAGE], Actor.CAT_PLAYER));
					return;
				}
			}
			if(player.isAdmin||player.charname.equals("chienthan")||player.canCheat()||TeamServer.isServerLocal()){
				Database.instance.saveAllLog("", player.charname, "admin cheat: "+msgChat, "adchat");
				if(msgChat.startsWith("phatqua")){
					EventNoel.PhatQuaNoel2019(player,true);
					return;
				}
				if(msgChat.startsWith("npb")){
					String info[] = Char.split(msgChat, " ");
					Char p=CharManager.instance.getCharByCharName(info[1]);
					if(p!=null){
						if(info[2].equals("0"))
							p.nTimePrivatePB=Byte.parseByte(info[3]);
						else 
							p.nTimePartyPB=Byte.parseByte(info[3]);
					}
					return;
				}
				if(msgChat.startsWith("fixmm")){
					if(player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI]!=null){
						player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].fixDongMayManKyLan();
						player.calculateAttrib(false);
						player.sendMessage(MessageCreator.createCharWearingMessage(player));
					}
					return;
				}
				if(msgChat.startsWith("pnoel")){
					String info[] = Char.split(msgChat, " ");
					Char p=CharManager.instance.getCharByCharName(info[1]);
					if(p!=null){
						p.pointNoel+=Integer.parseInt(info[2]);
						p.calculateAttrib(false);
						p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					}
					return;
				}
				if(msgChat.startsWith("aslct")){
					String info[] = Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						Actor pp = p.allItem[Char.PLACE_WEARING][Char.POS_PHI_PHONG];
						if(p!=null){
							String infoLog = "info PP: "+pp.getInfoSave();
							byte solan = Byte.parseByte(info[1]);
							pp.setSoLanCaiTaoPP(solan);
							infoLog+=" > "+infoLog;
							Database.instance.saveOrtherLog("", p.charname, infoLog, "setncaitaopp");
						}
					}
				}
				if(msgChat.startsWith("giftcode")){
					doSetGiftCode(player, "abc");
					return;
				}
				if(msgChat.startsWith("mkb")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.isKhobau=!p.isKhobau;
				}
				if(msgChat.startsWith("chb")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						Clan c = Clan.ALL_CLAN.get(p.idClan);
						if(c!=null){
							c.addPointCongHien(Integer.parseInt(info[1]));
						}
					}
				}
				if(msgChat.startsWith("axp")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					addXPForChar(p, Integer.parseInt(info[1]), false);
					return;
				}
				if(msgChat.startsWith("ngocruong")){// loi dai test
					Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
					InfoAlertSystem infoAlert=new InfoAlertSystem();
					infoAlert.title="Vị Trí Ngọc";
					for(int i=0;i<allMonsterNgoc.size();i++){
						if(!allMonsterNgoc.get(i).isDead)
						infoAlert.option.add("MAP: "+allMonsterNgoc.get(i).map.mapId+" vi tri: "+(allMonsterNgoc.get(i).default_x/size)+" , "+(allMonsterNgoc.get(i).default_y/size));
					}
					allAlert.add(infoAlert);
					MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
				}
				if(msgChat.startsWith("thunggo")){// loi dai test
					Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
					InfoAlertSystem infoAlert=new InfoAlertSystem();
					infoAlert.title="Vị Trí thung";
					for(int i=0;i<allMonsterThungGo.size();i++){
						if(!allMonsterThungGo.get(i).isDead)
						infoAlert.option.add("MAP: "+allMonsterThungGo.get(i).map.mapId+" vi tri: "+(allMonsterThungGo.get(i).default_x/size)+" , "+(allMonsterThungGo.get(i).default_y/size));
					}
					allAlert.add(infoAlert);
					MessageCreator.createListAlert("Nhận quà",allAlert,player,-1);
				}
				if(msgChat.startsWith("ldt")){// loi dai test
					isloidaiTest=!isloidaiTest;
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player) );
				}
				if(msgChat.startsWith("uyt")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.timeUyThac=Integer.parseInt(info[1]);
					p.sendInfoUyThac();
					return;
				}
				if(msgChat.startsWith("skp")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.pointPk=Short.parseShort(info[1]);
					return;
				}
				if(msgChat.startsWith("anglcaitao")){
					Actor pp = player.allItem[Char.PLACE_WEARING][Char.POS_PHI_PHONG];
					if(pp!=null){
						for(int i = 0;i<pp.getAllNguyenLieuCaiTaoPP().size();i++){
							Item it = new Item(All_ITEM_TEMPLATE.get(pp.getAllNguyenLieuCaiTaoPP().get(i)));
							it.quantity = 1000;
							player.addItem(it);
						}
					}
				}
				if(msgChat.startsWith("anglnt")){// add toan bo ngl ngoai trang vao day
					short a[] = {
							ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
							ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
							ItemTemplate.NGU_HANH_KHOANG,ItemTemplate.AM_THACH,
							ItemTemplate.DUONG_THACH,ItemTemplate.HUYEN_TINH_CAP1,
							962,963,964,965,966
							,967,968,969,970,971
							,972,973,974,975,976
							,977,978,979,980,981
							,982,983,984,985,986
							,987,988,989,990,991
							,992,993,994,995,996
					};
					for(int i = 0;i<a.length;i++){
						Item it = new Item(All_ITEM_TEMPLATE.get(a[i]));
						it.quantity = 1000;
						if(!player.addNguyenLieuNgoaiTrang(it))
							player.addItem(it);
					}
				}
				if(msgChat.startsWith("ctpp")){
					String info[] = Char.split(msgChat.substring(5), " ");
					byte type = Byte.parseByte(info[0]);
					player.sendNguyeLieuCaiTaoPPDacBiet(null,type);
					return;
				}
				if(msgChat.startsWith("cmdt")){
					player.createMocDiepTu();
					return;
				}
				if(msgChat.startsWith("acd")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int point = Integer.parseInt(info[1]);
						p.diemCongDuc += point;
						p.sendMessage(MessageCreator.createServerAlertMessage("Nhận "+point+" công đức", ""));
					}
				}
				if(msgChat.startsWith("addht")){
					try{
						String info[] = Char.split(msgChat.substring(6), " ");
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Nhân vật không online", ""));
							return;
						}
						int soluong = Integer.parseInt(info[1]);
						if(p.getSlotInventory()<soluong){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.HANH_TRANG_CAN.replace("#","soluong"), ""));
							return;
						}
						Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HUYEN_TINH_CAP1));
						for(int i = 0;i<soluong;i++)
							p.addItemInventory(it);
						Database.instance.saveOrtherLog("", player.charname, "add "+soluong+" da huyen tinh 1 cho "+p.getName(),"addhuyentinh");
					}catch(Exception e){
						player.sendMessage(MessageCreator.createServerAlertMessage("Nhập sai", ""));
					}
				}
				if(msgChat.startsWith("tsi")){
					String info[] = Char.split(msgChat.substring(4), " ");
					BossOngGia.idSkillTest = Byte.parseByte(info[0]);
					System.out.println("idskill "+BossOngGia.idSkillTest);
				}
				if(msgChat.startsWith("fnduongtang")){
					if(player.monsterHoTong!=null){
						player.completeHoTongDuongTang();
					}
					return;
				}
				if(msgChat.startsWith("tduongtang")){
					player.initMonsterDuongTang();
					return;
				}
				if(msgChat.startsWith("thatbg")){
					EventTet.doSummonTruBatGioi();
					return;
				}
				if(msgChat.startsWith("ntv")){
					try{
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					int time = Integer.parseInt(info[1]);
					if(p!=null){
						CharHoVe ch = new CharHoVe(null);
						ch.initInfoCharHoVe(Char.GENDER_NAM,(byte)r.nextInt(5),90,ItemTemplate.TRU_BAT_GIOI,System.currentTimeMillis() + 60000*time,p);
						ch.region = player.region;
						ch.x = player.x + Map.r.nextInt(16);
						ch.y = player.y + Map.r.nextInt(16);
						player.map.playerJoin(ch,player.region);
//						p.sendMessage(Char.writeActorPos(p,ch));
//						p.sendToNearPlayer(Char.writeActorPos(p,ch));
						Char.V_CHAR_THU_VE.add(ch);
						Char.H_CHAR_THU_VE.put(ch.id, ch);
					}
					}catch(Exception e){
						e.printStackTrace();
					}
					return;
				}
				if(msgChat.startsWith("tuhonkhi")){
					String info[] = Char.split(msgChat.substring(9), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						EffectManager eff1 = new EffectManager();
						eff1.id = EffectManager.EFF_TU_HON_KHI;
						eff1.paintTop = 1;
						eff1.timeExist = System.currentTimeMillis() + 15000;
						eff1.type = EffectManager.TYPE_AT_ACTOR;
						eff1.idActor = p.id;
						eff1.x = p.x/Map.size;
						eff1.y = p.y/Map.size;
						eff1.cat = p.cat;
						p.doAddEffect(eff1, null,15000);
						Message m = MessageCreator.createMsgDynamicNewEffect(eff1.id,
								eff1.getTimeExist(), eff1.type, eff1.idActor, eff1.x,
								eff1.y, eff1.cat, eff1.paintTop,"char checkEffectAttack1");
						p.sendMessage(m);
						p.sendToNearPlayer(m);
						for(int i = 0;i < p.map.getAllPlayerInRegion(p.region).size();i++){
							Char pl = p.map.getAllPlayerInRegion(p.region).get(i);
							if(pl!=null&&pl.charDBID!=p.charDBID&&pl.near(p, 100)&&p.canFight(pl));
								pl.checkAffectByTuHonKhi();
						}
					}
					return;
				}
				if(msgChat.startsWith("fzshield")){
					player.createFrozenShield();
					return;
				}
				if(msgChat.startsWith("alv")){
					EffectManager eff = new Eff_Lava();
					eff.id = EffectManager.EFF_LAVA;
					eff.timeExist = System.currentTimeMillis()+ 100000;
					eff.type = EffectManager.TYPE_ON_MAP;
					eff.idActor = player.id;
					eff.x = player.x/Map.size;
					eff.y = player.y/Map.size;
					eff.cat = player.cat;
					eff.paintTop=0;
					player.doAddEffect(eff, 0,0);
					Message mm = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
					player.sendMessage(mm);
					player.sendToNearPlayer(mm);
				}
				if(msgChat.startsWith("nquainoel")){
					player.sendMessage(MessageCreator.createServerNotifyWhite("Quái noel: "+EventNoel.totalQuaiEvent));
				}
				if(msgChat.startsWith("thaquainoel")){
					EventNoel.timeThaQuai = System.currentTimeMillis();
					return;
				}
				if(msgChat.startsWith("dieallgs")){
					try{
						for(int i = 2;i<Data_Map_Luyen_Cong.id_map.length;i++)
							for(int j = 0;j<Data_Map_Luyen_Cong.id_map[i].length;j++){
								Map m = RealController.mapList.get(Data_Map_Luyen_Cong.id_map[i][j][0]);
								if(m!=null){
									Region rg = m.getRegion(0);
									if(rg!=null){
										for(LiveActor mt : rg.getAllMons().values()){
											if(mt.isQuaiNoel())
												mt.onDie(player, -1, player);
										}
									}
								}
							}
					}catch(Exception e){
						e.printStackTrace();
					}
					return;
				}
				if(msgChat.startsWith("gic")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						String text = "idclan: ";
						text+=p.idClan+"> null: "+ p.getClan() == null;
						player.sendMessage(MessageCreator.createServerAlertMessage(text, ""));
					}
					return;
				}
				if(msgChat.startsWith("lvtb")){
					String info[] = Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						Clan cl=p.getClan();
						cl.totalVanTieu+=Byte.parseByte(info[1]);
					}
					return;
				}
				if(msgChat.startsWith("addms")){
					Monster mt = new Monster(player.map,Map.monsterTemplates.get(Integer.parseInt(msgChat.substring(6))),player.x,player.y);
					mt.region = player.region;
					mt.id = player.map.getRegion(player.region).inIdMonster();
					player.map.getRegion(player.region).minions.add(mt);
				}
				if(msgChat.startsWith("adddt")){
					DaoTien mt = new DaoTien(player.map,Map.monsterTemplates.get(163),player.x,player.y);
					mt.region = player.region;
					mt.id = player.map.getRegion(player.region).inIdMonster();
					player.map.getRegion(player.region).minions.add(mt);
				}
				if(msgChat.startsWith("tophw")){
					String info[] = Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						p.hangHalloween = Byte.parseByte(info[1]);
						if(p.hangHalloween > 9)
							p.hangHalloween = -1;
					}
				}
				if(msgChat.startsWith("pch")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.point_cong_hien+=Integer.parseInt(info[1]);
					CharInfo c=TopInfo.ALL_CHAR.get(p.charDBID);
					c.cong_hien_clan+=p.point_cong_hien;
				}
				if(msgChat.startsWith("getnhan")){
					EventHalloween.timeXuatHienNhan = System.currentTimeMillis()+r.nextInt(10)*60000;
					return;
				}
				if(msgChat.startsWith("nmc")){
					player.sendMessage(MessageCreator.createMsgChat(player.id,EventHalloween.SO_LUONG_RUONG_YEU_CAU+" > "+EventHalloween.SO_NHAN_CON_LAI+" > "+EventHalloween.TongRuongMo + " > " +
						(System.currentTimeMillis() - EventHalloween.timeXuatHienNhan)	, Actor.CAT_PLAYER));
					return;
				}
				if(msgChat.startsWith("qbt")){// test nhan qua bao tieu
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.redeemTanTrung(Byte.parseByte(info[1]), Byte.parseByte(info[2]));
				}
				if(msgChat.startsWith("atkmon")){
					adminCheckDanhQuai=!adminCheckDanhQuai;
					System.out.println("kiem tra tan cong quai: "+adminCheckDanhQuai);
					return;
				}
				if(msgChat.startsWith("testsendmsg")){
					adminTestSendAllMsg=!adminTestSendAllMsg;
					System.out.println("kiem tra sendmsgall: "+adminTestSendAllMsg);
					return;
				}
				if(msgChat.startsWith("ahr")){
					try{
						String info[] = Char.split(msgChat.substring(4), " ");
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Nhân vật không online", ""));
							return;
						}
						if(p.getSlotInventory()<2){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.HANH_TRANG_CAN.replace("#","2"), ""));
							return;
						}
						int he = -1;
						he = Integer.parseInt(info[1]);
						if(he > 4){
							player.sendMessage(MessageCreator.createServerAlertMessage("Nhập sai hệ", ""));
							return;
						}
						String infoItem ="";
						short[] idItem = {ItemTemplate.NHAN_HOA_HALLOWEEN,ItemTemplate.NHAN_MOC_HALLOWEEN};
						for(int i = 0;i<idItem.length;i++){
							Item it = new Item(All_ITEM_TEMPLATE.get(idItem[i]));
							Item.createOptionRingHalloween(it,p,Integer.parseInt(info[2]),Integer.parseInt(info[3])==1,he);
							p.addItemInventory(it);
							infoItem+= it.getInfoSave()+" > ";
						}
						Database.instance.saveOrtherLog("", player.charname, "add cap nhan u minh cho "+p.charname +" > "+infoItem, "addhwring");
					}catch(Exception e){
						player.sendMessage(MessageCreator.createServerAlertMessage("Nhập sai", ""));
					}
				}
				if(msgChat.startsWith("apg")){
					try{
					String info[] = Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					Item pet = Item.CreatePetGift(Byte.parseByte(info[1]),Byte.parseByte(info[2]),Integer.parseInt(info[3]));
					p.addItemInventory(pet);
					}catch(Exception e){
						e.printStackTrace();
					}
				}
				if(msgChat.startsWith("dthoitrang")){
					if(player.allItem[Char.PLACE_WEARING][Char.POS_THOI_TRANG] != null){
						player.allItem[Char.PLACE_WEARING][Char.POS_THOI_TRANG] = null;
						player.sendMessage(MessageCreator.createCharWearingMessage(player));
						player.sendCharInfo2Near();
					}
				}
				if(msgChat.startsWith("addht")){
					try{
						String info[] = Char.split(msgChat.substring(6), " ");
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Nhân vật không online", ""));
							return;
						}
						int soluong = Integer.parseInt(info[1]);
						if(p.getSlotInventory()<soluong){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.HANH_TRANG_CAN.replace("#","soluong"), ""));
							return;
						}
						Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.HUYEN_TINH_CAP1));
						for(int i = 0;i<soluong;i++)
							p.addItemInventory(it);
						Database.instance.saveOrtherLog("", player.charname, "add "+soluong+" da huyen tinh 1 cho "+p.getName(),"addhuyentinh");
					}catch(Exception e){
						player.sendMessage(MessageCreator.createServerAlertMessage("Nhập sai", ""));
					}
				}
				if(msgChat.startsWith("addset")){
					try{
						String info[] = Char.split(msgChat.substring(7), " ");
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Nhân vật không online", ""));
							return;
						}
						if(p.getSlotInventory()<1){
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.HANH_TRANG_CAN.replace("#","1"), ""));
							return;
						}
						short idItem = Short.parseShort(info[1]);
						Item it = new Item(All_ITEM_TEMPLATE.get(idItem));
						if(it==null){
							player.sendMessage(MessageCreator.createServerAlertMessage("Nhập sai", ""));
							return;
						}
						it.setMysteryNumber((byte)1);
						ItemTemplate tp = it.getItemTemplate();
						it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
						player.addItemInventory(it);
						Vector<Actor>gift = new Vector<Actor>();
						gift.add(it);
						p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", gift));
						Database.instance.saveOrtherLog("", player.charname, "add item set cho "+p.getName()+" > info item "+it.getInfoSave(), "additemset");
					}catch(Exception e){
						e.printStackTrace();
					}
					return;
				
				}
				if(msgChat.startsWith("cppfull")){
					Item it = new Item(All_ITEM_TEMPLATE.get((short)774));
					it.colorName = Item.COLOR_ORANGE;
					it.createOptionPhiPhong(Item.COLOR_ORANGE, player);
					it.plus = 32;
					for(int i = 0;i<Item.OPTION_PP_BY_COLOR[it.colorName].length;i++){
						for(int j = 0; j < Item.OPTION_PP_BY_COLOR[it.colorName][i].length;j++){
							ItemOption op = new ItemOption(Item.OPTION_PP_BY_COLOR[it.colorName][i][j]);
							it.setItemOptionforPhiPhong(op);
						}
					}
					for(int i = 0;i<Item.OPTION_SPECIAL_PP.length;i++){
						ItemOption op = new ItemOption(Item.OPTION_SPECIAL_PP[i]);
						it.setItemOptionforPhiPhong(op);
					}
					player.addItemInventory(it);
				}
				if(msgChat.startsWith("cafull")){
					Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.BACH_HO_AN));
					it.colorName = Item.COLOR_ORANGE;
					it.plus = 16;
					it.createOptionAnFull();
					player.addItemInventory(it);
				}
				if(msgChat.startsWith("orb")){
					String info[] = Char.split(msgChat.substring(4), " ");
					player.openRuongTieuBang(Byte.parseByte(info[0]),-1);
				}
				if(msgChat.startsWith("testtd")){
					TranhDoatLanhTho.isCongThanh = true;
					return;
				}
				if(msgChat.startsWith("aptd")){
					try{
						String info[] = Char.split(msgChat.substring(5), " ");
						Char p=CharManager.instance.getCharByCharName(info[0]);
						CharCongThanh cct = TranhDoatLanhTho.hCongThanh.get(p.charDBID);
						if(cct==null){
							CharCongThanh ch = new CharCongThanh(player.charDBID);
							TranhDoatLanhTho.hCongThanh.put(player.charDBID, ch);
							ch.addPoint(Integer.parseInt(info[1]));
						}else
							cct.addPoint(Integer.parseInt(info[1]));
					}catch(Exception e){
					}
					return;
				}
				if(msgChat.startsWith("fixkhuchiem")){
					try{
						String info[] = Char.split(msgChat.substring(12), " ");
						int idClan = Integer.parseInt(info[0]);
						Clan cl = Clan.ALL_CLAN.get(idClan);
						if(cl!=null){
							cl.TongKhuVucChiem = Byte.parseByte(info[1]);
							Database.instance.save_Clan(cl);
							Database.instance.saveOrtherLog("", player.charname, "fix so khu chiem "+cl.TongKhuVucChiem,"fixkhuchiem");
						}
					}catch(Exception e){
					}
					return;
				}
				if(msgChat.startsWith("asp")){
					Char.testAddSkillPet = true;
					return;
				}
				if(msgChat.startsWith("dhd")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.doAddPointHoatDong(Integer.parseInt(info[1]));
					return;
				}
				if(msgChat.startsWith("psk")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Pet.idTestAttack = Integer.parseInt(info[0]);
					return;
				}
				if(msgChat.startsWith("ruongpk")){
					String info[]=Char.split(msgChat.substring(8), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					int sl=Integer.parseInt(info[1]);
					for(int i=0;i<sl;i++){
						p.setChestPk();
					}
					return;
				} 
				if(msgChat.startsWith("petbuff")){
					if(player.havePetAttack()){
						String info[]=Char.split(msgChat.substring(8), " ");
						Item it = (Item) player.allItem[Char.PLACE_WEARING][Char.POS_PET];
						short idSkill = /*it.pet.getSkillBuff();*/Short.parseShort(info[0]);
						it.pet.doPetBuff(idSkill,player,it);
					}
					return;
				}
				if(msgChat.startsWith("dtd")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
						cinfo.pointReceiveGiftLeoRank=Integer.parseInt(info[1]);
					}
					return;
				}
				if(msgChat.startsWith("reb")){
					if(player.isAdmin){
						Database.instance.banChar(msgChat.substring(4), 0);
					}
					return;
				}
				if(msgChat.startsWith("ban")){
					if(player.isAdmin){
						String charname=msgChat.substring(4);
						try {
							Char p=CharManager.instance.getCharByCharName(charname.trim().toLowerCase());
							CharManager.instance.kickPlayer(p);
							if(p==null){
								p=CharManager.instance.getCharByCharNameOut(charname.trim().toLowerCase());
								CharManager.instance.kickPlayerUyThac(p);
							}
						} catch (Exception e) {
						}
						Database.instance.banChar(msgChat.substring(4), 1);
					}
					return;
				}
				if(msgChat.startsWith("qualv")){
					String info[]=Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						p.addGiftLevel(Integer.parseInt(info[1]));
					}
					return ;
				}
				if(msgChat.startsWith("petan")){
					String info[]=Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						if(p.allItem[Char.PLACE_WEARING][Char.POS_PET]!=null){
							((Item)p.allItem[Char.PLACE_WEARING][Char.POS_PET]).doEatItem(Integer.parseInt(info[1]));
							p.calculateAttrib(false);
							p.sendMessage(MessageCreator.createCharWearingMessage(p));
						}
					}
					return;
				}
				if(msgChat.startsWith("sets")){
					String info[]=Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int idskill=Integer.parseInt(info[1]);
						p.skill[idskill]= Byte.parseByte(info[2]);
						p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					}
					return;
				}
				if(msgChat.startsWith("nlcn")){
					String info[] = Char.split(msgChat.substring(5)," ");
					for(int i = 0;i<Integer.parseInt(info[0]);i++)
						player.addGiftEventNL_CN();
				}
				if(msgChat.startsWith("nlmn")){
//					player.isnglMN=!player.isnglMN;
//					String info[] = Char.split(msgChat.substring(5)," ");
//					for(int i = 0;i<Integer.parseInt(info[0]);i++)
						player.addGiftEventNL_MyNuong();
				}
				if(msgChat.startsWith("vantieu")){
					int idNpc[]={RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN,RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA,RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_GAN,RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_XA};
					String info[] = Char.split(msgChat.substring(8)," ");
					player.initMonsterVantieu(Integer.parseInt(info[0]),idNpc[Integer.parseInt(info[1])]);
					return;
				}
				if(msgChat.startsWith("cuoptieu")){
					String info[] = Char.split(msgChat.substring(9)," ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.monsterVanTieu.onDie(p, 0, player);
					return;
				}
				if(msgChat.startsWith("hetgio")){
					String info[] = Char.split(msgChat.substring(7)," ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					int type=Integer.parseInt(info[1]);
					p.monsterVanTieu.timeVanTieu=3000;
					return;
				}
				if(msgChat.startsWith("tratieu")){
					String info[] = Char.split(msgChat.substring(8)," ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.doResponeVanTieuCaNhan(false/*Integer.parseInt(info[1])==1*/);
					return;
				}
				if(msgChat.startsWith("rpk")){
					String info[] = Char.split(msgChat.substring(4)," ");
					Item it = (Item) player.allItem[Char.PLACE_CHEST_PK][Integer.parseInt(info[0])];
					if(it!=null){
						if(it.getOption(NameOptionItem.TIME_MO_RUONG)!=null){
							it.setTimeMoRuong(System.currentTimeMillis());
						}
					}
					return;
				}
				if(msgChat.startsWith("huyq")){
					player.isHuyNhiemVu = false;
				}
				if(msgChat.startsWith("qam")){
					player.timeGetNewQuest = System.currentTimeMillis();
					player.createAnMayQuest();
				}
				if(msgChat.startsWith("stct")){
					TranhDoatLanhTho.startTranhDoatLanhTho();
				}
				if(msgChat.startsWith("fnct")){
					TranhDoatLanhTho.finishTranhDoatLanhTho();
				}
				
				if(msgChat.startsWith("ranktest")){
					for (CharInfo cinfo : TopInfo.ALL_CHAR.values()) {
						if(cinfo.nhapmon&&cinfo.pointLeoRank==-1){
							cinfo.pointLeoRank=TopInfo.V_CHAR_RANK_SERVER.size();
							Database.instance.addCharLeoRank(cinfo, CharInfo.TYPE_RANK_SERVER);
							TopInfo.V_CHAR_RANK_SERVER.add(cinfo);
						}
					}
					return;
				}
				if(msgChat.startsWith("sll")){
					String info[] = Char.split(msgChat.substring(4)," ");
					Char p = CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int luonglock = 0;
						try{
							luonglock = Integer.parseInt(info[1]);
							p.addLuongLock(luonglock);
						}catch(Exception e){
							e.printStackTrace();
						}
					}
				}
				if(msgChat.startsWith("thabosshc")){
					MapSinhTu.adminThaBoss = true;
				}
				if(msgChat.startsWith("auto")){
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player, 1));
				}
				if(msgChat.startsWith("skt")){
					String info[] = Char.split(msgChat.substring(4)," ");
					BossHungCanh.idSkillTest = Byte.parseByte(info[0]);
				}
				if(msgChat.startsWith("addthienngoai")){
					if(player.allItem[Char.PLACE_WEARING][Char.POS_AN]!=null){
						ItemOption op = new ItemOption(NameOptionItem.THIEN_NGOAI_LUU_TINH,2600,0);
						player.allItem[Char.PLACE_WEARING][Char.POS_AN].getAllOption().put(op.getIDname(), op);
						player.calculateAttrib(false);
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						System.out.println(player.allItem[Char.PLACE_WEARING][Char.POS_AN].getOption(NameOptionItem.THIEN_NGOAI_LUU_TINH).getNameOption()+" "+
								player.allItem[Char.PLACE_WEARING][Char.POS_AN].getOption(NameOptionItem.THIEN_NGOAI_LUU_TINH).getValue());
						
					}
				}
				if(msgChat.startsWith("abot")){
					Char p = null;
					try{
						String info[]=Char.split(msgChat.substring(5), " ");
						p=CharManager.instance.getCharByCharName(info[0]);
					}catch(Exception e){
					}
					if(p==null)
						p=player;
					BotThachDau c=new BotThachDau(null);
					c.initInfoBotFromChar(player);
					c.region = p.region;
					c.map = p.map;
					c.x = c.xfirst = p.x + Map.r.nextInt(32);
					c.y = c.yfirst = p.y + Map.r.nextInt(32);
					p.map.playerJoin(c, c.region);
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_POS_SUMMON;
					eff.timeExist = System.currentTimeMillis();
					eff.type = EffectManager.TYPE_STAND;
					eff.idActor = c.id;
					eff.x = c.x / Map.size;
					eff.y = c.y / Map.size;
					eff.cat = c.cat;
					eff.paintTop = 1;
					Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
							eff.x, eff.y, eff.cat, eff.paintTop);
					c.sendToNearPlayer(m2);
				}
				if(msgChat.startsWith("loadtop")){
					Database.instance.getTopLevel();
					Database.instance.getTopHoatDong();
					return;
				}
				if(msgChat.startsWith("tlc")){
					String info[] = Char.split(msgChat.substring(4), " ");
					Clan cl = player.getClan();
					if(cl!=null){
						cl.timeLuyenCong = System.currentTimeMillis();
						player.timeLuyenCong = Byte.parseByte(info[0]);
						cl.DaLuyenCong = false;
						Database.instance.save_Clan(cl);						
					}
				}
				if(msgChat.startsWith("addma")){
					String info[] = Char.split(msgChat.substring(6), " ");
					short idNgl[] = {ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,
							ItemTemplate.MANH_AN_BH_5_OGRANGE,ItemTemplate.MANH_AN_BH_6_OGRANGE};
					for(int i = 0;i < idNgl.length;i++){
						Item it = new Item(All_ITEM_TEMPLATE.get(idNgl[i]));
						it.quantity = Integer.parseInt(info[0]);
						it.lock = Byte.parseByte(info[1]);
						player.addItem(it);
					}
				}
				if(msgChat.startsWith("pbt")){
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_PET_BAT_TU ;
					eff.timeExist = System.currentTimeMillis()+ 20000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = player.id;
					eff.x = player.x;
					eff.y = player.y;
					eff.cat = player.cat;
					player.doAddEffect(eff,0,0);
					player.sendMessage(MessageCreator.createMsgPetBuff(player.id,(short) 5, 20000,player.cat));
					player.sendToNearPlayer(MessageCreator.createMsgPetBuff(player.id, (short)5, 20000,player.cat));
					System.out.println(player.isBatTubyPet());
				}
				if(msgChat.startsWith("killld")){
					byte sokill = 0;
					try{
						sokill = Byte.parseByte(Char.split(msgChat.substring(7), " ")[0]);
					}catch(Exception e){
					}
					if(ALL_CHAR_SINH_TU.get(player.charDBID)!=null){
						ALL_CHAR_SINH_TU.get(player.charDBID).setLienTram(sokill);
					}
				}
				if(msgChat.startsWith("hangld")){
					byte rank = 0;
					try{
						rank = Byte.parseByte(Char.split(msgChat.substring(7), " ")[0]);
					}catch(Exception e){
					}
					if(ALL_CHAR_SINH_TU.get(player.charDBID)!=null)
						ALL_CHAR_SINH_TU.get(player.charDBID).setRank(rank);
				}
				if(msgChat.startsWith("regsinhtu")){
					MapSinhTu.isRegisting = !MapSinhTu.isRegisting;
				}
				if(msgChat.startsWith("startsinhtu")){
					MapSinhTu.forcecStart = true;
				}
				if(msgChat.startsWith("diesinhtu")){
					MapSinhTu.time2Dominate = System.currentTimeMillis();
					return;
				}
				if(msgChat.startsWith("dropsinhtu")){
					MapSinhTu.time2DropItem = System.currentTimeMillis();
					return;
				}
				if(msgChat.startsWith("testpb")){
					player.removePhapbao(false);
				}
				if(msgChat.startsWith("ifsinhtu")){
					Map m = RealController.mapList.get(55);
					for(int i = 0;i<m.ALL_REGION.size();i++){
						System.err.println("REGION "+m.ALL_REGION.get(i).idRegion+"| SO NGUOI CHOI CON LAI "+m.ALL_REGION.get(i).players.size());
					}
				}
				if(msgChat.startsWith("sinhtu")){
					MapSinhTu.isStartSinhTuLoiDai = true;
				}
				if(msgChat.startsWith("fnsinhtu")){
					MapSinhTu.isFinish = true;
				}
				if(msgChat.startsWith("addnhalinh")){
					Monster mt = new MonsterNhaLinh(this,monsterTemplates.get(128),5*Map.size, 23*Map.size,(short)96,(byte)0);
					mt.id = getRegion(player.region).genIDBoss();
					mt.hitDie = mt.maxhitDie = 1000;
					getRegion(player.region).addMonster(mt.id, mt);
					Monster mt1 = new MonsterNhaLinh(this,monsterTemplates.get(128),65*Map.size, 23*Map.size,(short)36,(byte)1);
					mt1.id = getRegion(player.region).genIDBoss();
					mt1.hitDie = mt1.maxhitDie = 1000;
					getRegion(player.region).addMonster(mt1.id, mt1);
				}
				if(msgChat.startsWith("uplevelclan")){
					if(player.getClan()!=null){
						player.getClan().uplevel(player,true);
					}
				}
				if(msgChat.startsWith("loadtemplate")){
					Database.instance.loadAllItemTemplate();
					initShopNpc();
					return;
				}
				if(msgChat.startsWith("xpclan")){
					if(player.getClan()!=null){
						String info[]=Char.split(msgChat.substring(7), " ");
						player.getClan().addXPForClan(player,Long.parseLong(info[0]));
					}
				}
				if(msgChat.startsWith("mnclan")){
					if(player.getClan()!=null){
						String info[]=Char.split(msgChat.substring(7), " ");
						player.getClan().addLuong(Integer.parseInt(info[0]));
						player.getClan().addXu(Integer.parseInt(info[1]));
						player.getClan().addPointCongHien(Integer.parseInt(info[2]));
						player.doSendInfoClanTouch();
					}
				}
				if(msgChat.startsWith("aic")){
					String info[] = Char.split(msgChat.substring(4), " ");
					if(player.getClan() != null){
						Item it = new Item(All_ITEM_TEMPLATE.get(Short.parseShort(info[0])));
						it.quantity = Integer.parseInt(info[1]);
						player.getClan().addItemClan(it);
					}
				}
				if(msgChat.startsWith("shd")){
					if(player.getClan() != null){
						RegionHangDongBang rg=(RegionHangDongBang)player.map.getRegion(player.idClan);
						rg.startHangDong();
					}
				}
				if(msgChat.startsWith("typelock")){
					String info[]=Char.split(msgChat.substring(9), " ");
					Char.lockItem = Byte.parseByte(info[0]);
				}
				if(msgChat.startsWith("anlpp")){
					String info[] = Char.split(msgChat.substring(6), " ");
					short idNgl[] = {738,743,748,753,758,763};
					for(int i = 0;i < idNgl.length;i++){
						Item it = new Item(All_ITEM_TEMPLATE.get(idNgl[i]));
						it.quantity = Integer.parseInt(info[0]);
						it.lock = Byte.parseByte(info[1]);
						player.addItem(it);
					}
				}
				if(msgChat.startsWith("anpc")){
					String info[] = Char.split(msgChat.substring(5), " ");
					short id=Short.parseShort(info[0]);
					player.sendMessage(MessageCreator.createDynamicNPC("",(short)id,
							(short)(player.x),(short)(player.y),(short)0, (short)0,(byte)0,(byte)0,(short)id, "","", id,0));
				}
				if(msgChat.startsWith("petdoi")){
					Item it = (Item) player.allItem[Char.PLACE_WEARING][Char.POS_PET];
					if(it!=null && it.pet!=null){
						String info[] = Char.split(msgChat.substring(7), " ");
						int pc = Integer.parseInt(info[0]);
						Short idOptionNew = NameOptionItem.PET_STT_DOI;
						if(pc >= 7500)
							idOptionNew = NameOptionItem.PET_STT_NO;
						else if(pc >= 3000)
							idOptionNew = NameOptionItem.PET_STT_BINH_THUONG;
						short[] listOption = {NameOptionItem.PET_STT_NO,NameOptionItem.PET_STT_BINH_THUONG,};
						for(int i = 0;i<listOption.length;i++){
							ItemOption op = it.getOption(listOption[i]);
							it.getAllOption().remove(listOption[i]);
						}
						ItemOption op = new ItemOption(idOptionNew);
						op.setValue(pc);
						it.getAllOption().put(op.getIDname(),op);
						player.calculateAttrib(false);
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
						player.sendMessage(MessageCreator.createCharWearingMessage(player));
					}
				}
				if(msgChat.startsWith("petbuff"))
					Pet.testpetbuff = true;
				if(msgChat.startsWith("skpet")){
					String info[]=Char.split(msgChat.substring(6), " ");
					Pet.idTestSkill = Byte.parseByte(info[0]);
				}
				if(msgChat.startsWith("effpet"))
					Pet.testPetEffectAttack = true;
				if(msgChat.startsWith("lvpet")){
					Pet.cheatlvPet = true;
				}
				if(msgChat.startsWith("adhd")){ 
					String info[]=Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.hoatluc += Integer.parseInt(info[1]);
					p.calculateAttrib(false);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
				}
				if(msgChat.startsWith("dti")){
					String info[]=Char.split(msgChat.substring(4), " ");// 0 id nl,1 sl
					String nameChar = info[0];
					Char p = CharManager.instance.getCharByCharName(nameChar);
					if(p!=null){
						player.timeThamdinh=Short.parseShort(info[1]);
					}
					return;
				}
				if(msgChat.startsWith("thapet")){
					isThaPet = true;
				}
				if(msgChat.startsWith("batpet")){
					MonsterCatcher mt = new MonsterCatcher(player.map, monsterTemplates.get(180), player.x, player.y);
					mt.region = player.region;
					mt.id = getRegion(player.region).genIDBoss();
					mt.hitDie = mt.maxhitDie = 100;
					getRegion(player.region).addMonster(mt.id, mt);
					mt.timeExist=System.currentTimeMillis()+60000;
				}
				if(msgChat.startsWith("crep")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Item it = new Item(All_ITEM_TEMPLATE.get(r.nextInt(100)<50?(short)795:(short)796));
					it.colorName = Byte.parseByte(info[1]);
					it.pet = new Pet();
					it.pet.getOptionPet(it);
					player.addItemInventory(it);
				}
				if(msgChat.startsWith("cret")){
					try {
						String info[]=Char.split(msgChat.substring(5), " ");
						Item it = new Item(All_ITEM_TEMPLATE.get(Short.parseShort(info[0])));
						it.colorName = Byte.parseByte(info[1]);
						boolean isMax=false;
						try {
							isMax=Byte.parseByte(info[2])==1;
						} catch (Exception e) {
						}
						if(Byte.parseByte(info[3])==1)
							it.fixDongMoKhoa();
						it.thucuoi = new ThuCuoi();
						it.thucuoi.createOptionThu(it,true);
						player.addItemInventory(it);
					} catch (Exception e) {
						e.printStackTrace();
					}
					
				}
				if(msgChat.startsWith("eatthu")){
					String info[]=Char.split(msgChat, " ");
					Char p = CharManager.instance.getCharByCharName(info[1]);
					if(p!=null){
						p.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].doAnimalEat(Integer.parseInt(info[2]));
						p.sendMessage(MessageCreator.createCharWearingMessage(p));
					}
				}
				if(msgChat.startsWith("upt")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p = CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int lv=p.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].getMysteryNumber();
						if(Integer.parseInt(info[1])>0)
							lv=Integer.parseInt(info[1]);
						else lv++;
							((Item)(p.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI])).doUpgradeThuCheat(p,false, lv);
							p.sendMessage(MessageCreator.createCharWearingMessage(p));
					}
				}

				if(msgChat.startsWith("vpp")){
					String info[]=Char.split(msgChat.substring(3), " ");
					Item.getValuePhiPhong(Integer.parseInt(info[1]), Integer.parseInt(info[1])==1?true:false);
				}
				if(msgChat.startsWith("stpp")){
					String info[]=Char.split(msgChat.substring(5), " ");
					short idPhiPhong = Short.parseShort(info[0]);
					Item phiphong =(Item) player.allItem[Char.PLACE_INVENTORY][idPhiPhong];
					if(phiphong!=null){
						ItemOption op = phiphong.getOption(NameOptionItem.TIME_TO_UPGRADE);
						if(op!=null){
							op.setValue(Integer.parseInt(info[1]));
							phiphong.setTime2Upgrade(System.currentTimeMillis() + op.getValue() * 60000);
							Char.updateInventory(player);
						}
					}
					return;
				}
				if(msgChat.startsWith("uppp")){
					String info[]=Char.split(msgChat.substring(4), " ");
					short idPhiPhong = Short.parseShort(info[1]);
					Item phiphong =(Item) player.allItem[Char.PLACE_INVENTORY][idPhiPhong];
					if(phiphong!=null){
//						for(int i = 0;i<32;i++)
//							phiphong.upgradePhiPhong(player);
						ItemOption op = new ItemOption(NameOptionItem.TIME_TO_UPGRADE,Char.TIME_UPGRADE_PP[phiphong.getPlus()]*60-1, 0);
						phiphong.allOptionItem.put(NameOptionItem.TIME_TO_UPGRADE, op);
						phiphong.setTime2Upgrade(System.currentTimeMillis() + op.getValue() * 60000);
//						phiphong.upgradePhiPhong(this);
						Char.updateInventory(player);
					}
				}
				if(msgChat.startsWith("cpp")){
					String info[]=Char.split(msgChat.substring(3), " ");
					Char.colorPP = Byte.parseByte(info[1]);
				}
				if(msgChat.startsWith("rstime")){
					player.timeOnlinePerDay = 0;
				}
				if(msgChat.startsWith("nhanlx")){
					player.nhanLiXi = true;
				}
				if(msgChat.startsWith("testquai")){
					MonsterThuQuai mt = new MonsterThuQuai(this,Map.monsterTemplates.get(146),player.x,player.y,player.lvDetail.lv);
					mt.region = player.region;
					mt.id = getRegion(player.region).genIDBoss();
					mt.hitDie = mt.maxhitDie = 100;
					getRegion(player.region).addMonster(mt.id, mt);
				}
				if(msgChat.startsWith("fhq")){
					MapHaiQua.isFinishHaiQua = true;
				}
				if(msgChat.startsWith("qhq")){
					MapHaiQua.thaquaihaiqua = true;
				}
				if(msgChat.startsWith("rhq")){
					MapHaiQua.isTimeRegHaiQua = !MapHaiQua.isTimeRegHaiQua;
				}
				if(msgChat.startsWith("shq")){
					MapHaiQua.isStartHaiQua = !MapHaiQua.isStartHaiQua;
				}
				if(msgChat.startsWith("atx")){
					TieuXa tx = new TieuXa(player.map,Map.monsterTemplates.get(90) ,player.x, player.y,player.lvDetail.lv, player);
					tx.region = player.region;
					tx.id = getRegion(player.region).genIDBoss();
//					VanTieuThread.all_Tieuxa.add(tx);
				}
				if(msgChat.startsWith("onpp")){
					onpp = true;
					Database.instance.updateSttPhiPhong();
					return;
				}
				if(msgChat.startsWith("offpp")){
					onpp = false;
					Database.instance.updateSttPhiPhong();
					return;
				}
				if(msgChat.startsWith("onbanghoi")){
					onoffbanghoi = true;
					Database.instance.updateSttBangHoi();
					return;
				}
				if(msgChat.startsWith("offbanghoi")){
					onoffbanghoi = false;
					Database.instance.updateSttBangHoi();
					return;
				}
				if(msgChat.startsWith("vitrionggia")){
					if(EventNoel.onggianoel != null){
						player.sendMessage(MessageCreator.createMsgChat(player.id, "ông già noel đang ở map "+EventNoel.onggianoel.idMap+" khu "+(EventNoel.onggianoel.idRegion+1), Actor.CAT_PLAYER));
						return;
					}else{
						player.sendMessage(MessageCreator.createMsgChat(player.id, "ông già noel chưa xuất hiện", Actor.CAT_PLAYER));
						return;
					}
				}
				if(msgChat.startsWith("pdt")){// bat dau truong tu do len
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					CharDauTruongTuDo c=CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.get(p.charDBID);
					if(c==null){
						c=new CharDauTruongTuDo();
						c.charDbid=p.charDBID;
						CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.put(p.charDBID, c);
					}
					c.point=Integer.parseInt(info[1]);
					return;
				}
				if(msgChat.startsWith("thabossdt")){// bat dau truong tu do len
					MapLoiDai.adminTha=true;
					return;
				}
				if(msgChat.startsWith("spp")){// bat dau truong tu do len
					String info[]=Char.split(msgChat.substring(4), " ");
					player.idPP=Integer.parseInt(info[0]);
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(msgChat.startsWith("fat")){// bat dau truong tu do len
					timeFreeAttack=System.currentTimeMillis()+60*60000;
					return;
				}
				if(msgChat.startsWith("ofat")){// bat dau truong tu do len
					timeFreeAttack=System.currentTimeMillis()+15000;// ket thuc sau 15s 
					return;
				}
				if(msgChat.startsWith("thaonggia")){
					EventNoel.thaOnggia = true;
					return;
				}
				if(msgChat.startsWith("xoaonggia")){
					EventNoel.xoaOnggia = true;
					return;
				}
				if(msgChat.startsWith("rsbanh")){
					player.soBanhDeo = 0;
					player.soBanhNuong = 0;
					return;
				}
				if(msgChat.startsWith("swt")){
					String info[]=Char.split(msgChat.substring(4), " ");
					player.sendMessage(MessageCreator.createMsgWeather(Integer.parseInt(info[0]), Integer.parseInt(info[1]),Integer.parseInt(info[2])));
					return;
				}
				if(msgChat.startsWith("ama")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.doAddManhAn(Integer.parseInt(info[1]),Integer.parseInt(info[2]));
					return;
				}
				if(msgChat.equals("amtest")){
					isAdminTest=!isAdminTest;
					return;
				}
				if(msgChat.startsWith("shp")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.maxhp = p.hp = Integer.parseInt(info[1]);
//					p.setHp(Integer.parseInt(info[1]));
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
				}
				if(msgChat.startsWith("tnhs")){
					String info[]=Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.timeNguHanhSon=System.currentTimeMillis()+Integer.parseInt(info[1])*1000;// nhap vao so giay
					player.sendInfoTimeCountDown("NHS",Char.ID_TIME_NGU_HANH_SON, player.getTimeInNguHanhSon()/1000,1,-1);
					return;
				}
				if(msgChat.startsWith("spld")){
					String info[]=Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					CharThiDau c=ALL_CHAR_LOI_DAI.get(p.nhomThidau).get(p.charDBID);
					c.point=Integer.parseInt(info[1]);
					return;
				}
				if(msgChat.startsWith("thabossct")){
					String info[]=Char.split(msgChat.substring(10), " ");
					ChienTruongBang.timeThaBoss = Byte.parseByte(info[0]);
				}
				if(msgChat.startsWith("regct")){
					String info[]=Char.split(msgChat.substring(6), " ");
					ChienTruongBang.timeReg = Byte.parseByte(info[0]);
				}
				if(msgChat.startsWith("apoint")){
					String info[]=Char.split(msgChat.substring(7), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.point_tichluy_ct = Integer.parseInt(info[1]);
				}
				if(msgChat.startsWith("dwr")){// huy item dang mac tren ng
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.allItem[Char.PLACE_WEARING][Integer.parseInt(info[1])]=null;
					p.calculateAttrib(false);
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
					return;
				}
				if(msgChat.startsWith("din")){// huy item dang mac tren ng
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(!p.allItem[Char.PLACE_INVENTORY][Integer.parseInt(info[1])].isTuiHanhTrang()){
						Database.instance.saveOrtherLog("", p.charname, p.allItem[Char.PLACE_INVENTORY][Integer.parseInt(info[1])].getInfoSave(), "admin_xoa");
						p.allItem[Char.PLACE_INVENTORY][Integer.parseInt(info[1])]=null;
					}
					p.sendMessage(MessageCreator.createCharInventoryMessage(p, "dochat din"));
					return;
				}
				if(msgChat.startsWith("bienhinh")){
					EventHalloween.isBienHinh=true;
				}
				if(msgChat.startsWith("sct")){
					ChienTruongBang.isStartChienTruong=true;
					return;
				}
				if(msgChat.startsWith("ect")){
					ChienTruongBang.isStartChienTruong=false;
					ChienTruongBang.isFinishChienTruong=true;
					return;
				}
				if(msgChat.startsWith("sao")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					short idTemplate = Short.parseShort(info[1]);
					p.createItembasicChangeClass(idTemplate);
					p.calculateAttrib(false);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
					p.sendCharInfo2Near();
					SkillTemplate.sendSkillTemplate(p);
					return;
				}
				if(msgChat.startsWith("shair")){
					String info[]=Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					short idEff = Short.parseShort(info[1]);
					player.headStyle=idEff;
					player.doSetInfoIdPart();
					player.sendMessage(MessageCreator.createCharWearingMessage(player));
					player.sendCharInfo2Near();
					return;
				}
				if(msgChat.startsWith("aeff")){
					String info[]=Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					short idEff = Short.parseShort(info[1]);
					int timelive = 5000;
					try{
						timelive = Integer.parseInt(info[2]);
					}catch(Exception e){
					}
					if(idEff>-1){
						EffectManager eff = new EffectManager();
						eff.id = idEff;
						eff.timeExist = System.currentTimeMillis()+ timelive;
						eff.type = EffectManager.TYPE_AT_ACTOR;
						eff.idActor = p.id;
						eff.x = p.x;
						eff.y = p.y;
						eff.cat = p.cat;
						eff.paintTop=1;
						player.doAddEffect(eff, 0,0);
						Message mm = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
						p.sendMessage(mm);
						p.sendToNearPlayer(mm);
					}
					return;
				}
				if(msgChat.startsWith("addan")){
					String info[]=Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					short soluongghep = Short.parseShort(info[1]);
					p.testTaoAn(soluongghep);
//					short typeAn = (short) Util5L.getRandomMinMax(454, 457);
//					byte color = (byte)Util5L.getRandomMinMax(Item.COLOR_BLUE,Item.COLOR_ORANGE);
//					Item an = new Item(Map.All_ITEM_TEMPLATE.get(typeAn));
//					an.colorName = color;
//					an.level = 30;
//					if(Map.r.nextInt(100)<40)
//						an.level += 5;
//					an.getOption();
//					an.createOptionAn();
//					player.addItem(an);
//					player.sendMessage(MessageCreator.createCharInventoryMessage(player,"dochat map 1"));
				}
				if(msgChat.startsWith("daochich")){
					Monster mons=new Monster(this, monsterTemplates.get(117), player.x, player.y);
					mons.id=5001;
					ALL_REGION.get(player.region).addMonster(mons.id, mons);
					return;
				}
				if(msgChat.startsWith("sitdh")){
					String info[]=Char.split(msgChat, " ");
					Char p=CharManager.instance.getCharByCharName(info[1]);
					p.idDanhHieuTop=Short.parseShort(info[2]);
					/*Item it=new Item(All_ITEM_TEMPLATE.get(ItemTemplate.DANH_HIEU));
					it.idDanhHieu=Short.parseShort(info[2]);
					long time=Short.parseShort(info[3]); // so phut
					if(time>0){
						ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
						op.setValue((int)time);
						it.setTimeHetHan(System.currentTimeMillis()+time*60000);
						it.allOptionItem.put(op.getIDname(), op);
					}
					p.addItemInventory(it);*/
					return;
				}
				if(msgChat.startsWith("sdh")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.idDanhHieuLoiDai=Short.parseShort(info[1]);
					if(p.idDanhHieu==-1){
						p.idDanhHieu=Short.parseShort(info[1]);// tinh theo so s
						p.doDelDanhHieu();
						EffectManager eff = new EffectManager();
						eff.id = player.idDanhHieuLoiDai;
						eff.timeExist = System.currentTimeMillis()+Char.timeExistEffLongDen;//timeExistEffectLongDen.get((short)it.getIdTemplate());
						eff.type = EffectManager.TYPE_AT_ACTOR;
						eff.idActor = p.id;
						eff.x = p.x;
						eff.y = p.y;
						eff.cat = p.cat;
						eff.idEff = -1;
						p.doAddEffect(eff, 0, 0);
			//			p.doAddEffectLongDen(eff,(short)it.getIdTemplate());
						Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
						p.sendMessage(m);
						p.sendToNearPlayer(m);
					}
					return;
				}
				if(msgChat.startsWith("huylongden")){
//					player.itemPetUsing=null;
					player.allItem[Char.PLACE_WEARING][Char.POS_PET]=null;
					player.doAddEffectLongDen(null, 0);
					player.calculateAttrib(false);
					player.sendMessage(MessageCreator.createCharWearingMessage(player));
					return;
				}
				if(msgChat.startsWith("ra")){
					if(player.allItem[Char.PLACE_WEARING][Char.POS_PET]!=null){
						Char.doUseLongDen(player, player.allItem[Char.PLACE_WEARING][Char.POS_PET]);
					}
					/*if(player.itemPetUsing!=null){
						Char.doUseLongDen(player, player.itemPetUsing);
					}*/
					player.calculateAttrib(false);
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
				}
				if(msgChat.startsWith("thaboss")){
					adminThaBoss=true;
					return;
				}
				if(msgChat.startsWith("uskill")){
					for(int i=0;i<player.skillUp.length;i++){
						player.skillUp[i]++;
						if(player.skillUp[i]>5)
							player.skillUp[i]=0;
					}
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(msgChat.startsWith("loidai")){
					MapLoiDai.adminStart=true;
					MapLoiDai.isMinuteStart=Integer.parseInt(Char.split(msgChat, " ")[1]);
					return;
					/*Map map=RealController.mapList.get(50);// map cho thi dau loi dai
					Vector<Char>v=map.getAllPlayerInRegion(player.region);
					Char p=null;
					for(int i=0;i<v.size();i++){
						if(v.get(i).id!=player.id){
							p=v.get(i);
							break;
						}
					}
					MapLoiDai mld=(MapLoiDai)RealController.mapList.get(85);
					int idRegion=mld.initRegionLoiDai();
					player.name_char_thach_dau=p.charname;
					p.name_char_thach_dau=player.charname;
					InfoThachDau info=new InfoThachDau();
					info.p1=player;
					info.p2=p;
					info.idRegion=idRegion;
					info.isLoiDai=true;
					Region rg=player.map.getRegion(player.region);
					rg.allInfoThachDau.add(info);*/
				}
				if(msgChat.startsWith("banhang")){
					short idBanhang=getIDBanHang();
					player.changeToNpc(idBanhang);
					CharSell selChar =new CharSell();
					selChar.charDbid=player.charDBID;
					ALL_CHAR_BAN_HANG.put(idBanhang, selChar);
					Vector<Item>item=new Vector<Item>();
					for(int i=0;i<player.allItem[Char.PLACE_SELL].length;i++){
						if(player.allItem[Char.PLACE_SELL][i]!=null)
						item.add((Item)player.allItem[Char.PLACE_SELL][i]);
					}
					player.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_IN_INVENTORY, data.Text.SHOP, new Vector[]{item}, false, Actor.CAT_NPC,false,player.getSession().isVersion280()));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					return;
				}
				if(msgChat.startsWith("offbanhang")){
					ALL_CHAR_BAN_HANG.remove(player.tempIsBot);
					player.changeToNpc(0);
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					player.sendCharInfo2AllMap();
					return;
				}
				if(msgChat.startsWith("start")){
					ChienTruongBang.startChienTruong();
					return;
				}
				if(msgChat.startsWith("tgqua")){
					String info[]=Char.split(msgChat.substring(6), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.timeOnlinePerDay=Integer.parseInt(info[1]);// tinh theo so s
					p.receiveDailyGift=Byte.parseByte(info[2]);
					return;
				}
				if(msgChat.startsWith("tgclan")){
					String info[]=Char.split(msgChat.substring(7), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.timeOnlineClan=Integer.parseInt(info[1]);// tinh theo so s
					return;
				}
				if(msgChat.startsWith("tg7")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					p.timeOnline7Day=Integer.parseInt(info[1]);// tinh theo so s
					p.dailyLogin=Byte.parseByte(info[2]);
					return;
				}
				if(msgChat.startsWith("recall ")){
					String info[] = Char.split(msgChat.substring(6)," ");
					Clan clan = Clan.ALL_CLAN.get(Integer.parseInt(info[1]));
					if(clan != null){
						for(int i = 0;i < clan.v_clan_member.size();i++){
							int idChar = clan.v_clan_member.get(i);
							System.out.println("idchar "+idChar);
							if(idChar < 0){
								Char c = ALL_CHAR_BOT.get((short)idChar);
								if(c!=null)
									move2Map(c, player.x/Map.size, player.y/Map.size, mapId, player.region);
								else
									System.out.println("khong tim thay char "+idChar);
							}
						}
					}
					return;
				}
				if(msgChat.startsWith("addbot")){
					String info[] = Char.split(msgChat.substring(7)," ");
//					Clan clan = Clan.ALL_CLAN.get(Integer.parseInt(info[1]));
//					if(clan != null){
						for(int k = 0;k<Integer.parseInt(info[0]);k++){
//							MonsterTempInfo ms=vAllMonsMap.get(r.nextInt(vAllMonsMap.size()));
//							Monster mons=ms.allmons.get(r.nextInt(ms.allmons.size()));
							CharBot c=new CharBot(null);
							int rd=r.nextInt(4)+1;
							String a="abcdefghijklmnopqrst1234567890";
							String name ="";
							for(int j=0;j<rd;j++){
								name +=a.charAt(r.nextInt(a.length()));
							}
							c.charname=/*clan.clan_name+*/"bot"+k;
							c.userID=USERID_BOT;
							byte gender[]={0,0,1,0,1};
							int classid=r.nextInt(5);
							c.sinh_khi=(short)(10+player.lvDetail.lv-1+player.lvDetail.lv);
							c.linh_khi=(short)(10+player.lvDetail.lv-1+player.lvDetail.lv);
							c.suc_manh=(short)(10+player.lvDetail.lv-1+player.lvDetail.lv);
							c.than_phap=(short)(10+player.lvDetail.lv-1+player.lvDetail.lv);
							c.nhapmon=true;
							c.gender=gender[classid];	
							c.classID=(byte)classid;
							byte henguhanh[]={4,2,0,3,1};
							c.he=henguhanh[c.classID];
							c.lvDetail.setExp(LevelDetail.getXpFromLevel(/*player.lvDetail.lv*/Util5L.getRandomMinMax(30, 60)), 0);
							c.x= c.xfirst=/*mons.x*/20+r.nextInt(5);
							c.y=c.yfirst =/*mons.y*/20 + r.nextInt(5);
//							c.xfirst=player.x;
//							c.yfirst=player.y;
							byte skill[][]={
									{1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
									{1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
									{1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
									{1,1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
									{1,1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
									{1,1,1,1,1,1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},
							};
							c.skill=skill[4];
							c.createCharWearing(55,null);
							c.calculateAttrib(false);
							c.doSetInfoIdPart();
							c.hp=c.getMaxHp();
							c.setMp(c.getMaxMp());
							c.id = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
							c.charDBID = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
							c.lvDetail.lv = Util5L.random(50, 89);
							c.region = 0;
							ALL_CHAR_BOT.put(c.id, c);
							CharSinhTu ch = new CharSinhTu(c.charDBID,c.charname,MapSinhTu.nameInMap[c.classID][r.nextInt(MapSinhTu.nameInMap.length)],c.lvDetail.lv);
							MapSinhTu.playerReg.put(c.charDBID, ch);
							ALL_CHAR_SINH_TU.put(c.charDBID,ch);
							Database.instance.doAddCharSinhTu(ch);
							int pos[][]={{38,11},{38,19},{25,12},{25,18},{11,18},{11,11},{16,15},{32,15},{25,15}};
							int index = r.nextInt(pos.length);
							move2Map(c, pos[index][0], pos[index][1], 107,-1);
							c.sendToNearPlayer(Char.writeActorPos(c, c));
					}
					return;
				}
				if(msgChat.startsWith("hskill")){
					String info[]=Char.split(msgChat.substring(7), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int idskill=Integer.parseInt(info[1]);
						if(p.skill[idskill]==-1){
							p.skill[idskill]=0;
							p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
						}
					}
					return;
				}
				if(msgChat.startsWith("onsms")){
					onSMS=true;
					return;
				}
				if(msgChat.startsWith("ofsms")){
					onSMS=false;
					return;
				}	
				if(msgChat.startsWith("rstjoin")){
					String info[]=Char.split(msgChat.substring(8), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						p.timeJoinClan=0;
					}
					return;
				}
				if(msgChat.startsWith("rstout")){
					String info[]=Char.split(msgChat.substring(7), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						p.timeOutClan=1;
					}
					return;
				}
				if(msgChat.startsWith("bskill")){
					String info[]=Char.split(msgChat.substring(7), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int idskill=Integer.parseInt(info[1]);
						p.skill[idskill]=-1;
						p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					}
					return;
				}
				if(msgChat.startsWith("dquest")){
					player.dailyQuest.reset();
					player.dailyQuest.id_quest=-1;
					player.createDaiLyQuest();
					player.sendInfoQuest();
					return;
				}
				if(msgChat.startsWith("getrank")){
					player.sendMessage(MessageCreator.createServerAlertMessage("Hạng cua bạn trong game là: "+Database.instance.getRankLevel(player.lvDetail.getExp()), ""));
				}
				if(msgChat.startsWith("smboss")){
					String info[]=Char.split(msgChat.substring(7), " ");
					Monster boss = new BossPhiDao(player.map,Map.monsterTemplates.get(Integer.parseInt(info[0])), player.x,player.y,75,(byte)1);
					boss.id = (short) getAllMonsterInRegion(player.region).size();
					boss.setMaxHp(3000000);
					boss.hitDie = boss.maxhitDie = 1000*100;
					boss.level = (short)player.lvDetail.lv;
					boss.region = player.region;
					player.map.getRegion(player.region).addMonster(boss.id, boss);
					return;
				}
				if(msgChat.startsWith("summon2 ")){
					String info[]=Char.split(msgChat.substring(8), " ");
					int lv = Integer.parseInt(info[0]);
					Monster boss = new normalBoss(this,monsterTemplates.get(76), player.x, player.y,lv);
					boss.id = (short) getAllMonsterInRegion(player.region).size();
					boss.setMaxHp(100000);
					boss.hitDie = boss.maxhitDie = 200;
//					boss.level = (short)player.lvDetail.lv;
					boss.region = player.region;
					getRegion(player.region).addMonster(boss.id, boss);
					return;
				}
				if(msgChat.startsWith("smb2")){
//					Monster boss = new normalBoss(this,monsterTemplates.get(76), player.x, player.y,45);
//					boss.id = (short) getAllMonsterInRegion(player.region).size();
//					boss.region = player.region;
//					getRegion(player.region).addMonster(boss.id, boss);
//					SpawnBoss.TimerBossDie=System.currentTimeMillis();
					return; 
				}
//				if(msgChat.startsWith("idskill")){
//					String info[]=Char.split(msgChat.substring(7), " ");
//					Boss73.idSkillTest = Short.parseShort(info[1]);
//					System.err.println("idskill: "+Boss73.idSkillTest );
//				}
				if(msgChat.startsWith("kick")){
					String info[]=Char.split(msgChat.substring(5), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						MessageCreator.createMsgLogOutAndSend(player);
						CharManager.instance.kickPlayer(p);
					}
					return;
				}
				if(msgChat.startsWith("dieall")){
					player.map.onDieAll(player);
					return;
				}
				if(msgChat.startsWith("fnpb")){
					getRegion(player.region).isFinishPB();
					return;
				}
				if(msgChat.startsWith("fn1")){
					getRegion(player.region).freeAllData();
					return;
				}
				/*if(msgChat.startsWith("head")){
					int id[]={299,300,301,304,305,306,307,308,309,310,311,312,313};
					player.headStyle=(short)id[iddau];
					iddau=(iddau+1)%id.length;
					player.doSetInfoIdPart();
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					player.sendMessage(MessageCreator.createCharWearingMessage(player));
					return;
				}*/
				if(msgChat.startsWith("smn")){
					String info[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
//						p.luong+=Integer.parseInt(info[1]);
						p.addLuong(Integer.parseInt(info[1]));
//						p.xu+=Integer.parseInt(info[2]);
						p.addXu(Integer.parseInt(info[2]));
						p.sendMessage(MessageCreator.createCharInventoryMessage(p, "0"));
					}
					return;
				}
				if(msgChat.startsWith("oad")){
					String charname=msgChat.substring(4);
					Char p=CharManager.instance.getCharByCharName(charname);
					if(p!=null){
						p.isAdmin=false;
					}
					return;
				}
				if(msgChat.startsWith("sad")){
					String charname=msgChat.substring(4);
					Char p=CharManager.instance.getCharByCharName(charname);
					if(p!=null){
						p.isAdmin=true;
					}
					return;
				}
					
				if(msgChat.startsWith("spl")){
					String info[]=Char.split(msgChat.substring(4), " ");// 0 mapid, 1 x, 2 y
					Char p=CharManager.instance.getCharByCharName(info[0]);
					if(p!=null){
						int pos=Integer.parseInt(info[1]);
						if(p.allItem[Char.PLACE_WEARING][pos]!=null){
							p.allItem[Char.PLACE_WEARING][pos].setPlus(Integer.parseInt(info[2]));
							((Item)p.allItem[Char.PLACE_WEARING][pos]).resetPointEatItem();
							p.calculateAttrib(false);
							p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
							p.sendMessage(MessageCreator.createCharWearingMessage(p));
						}
					}
					return;
				}
				if(msgChat.startsWith("scapcha")){
					player.nMonsterKill=10000;
					/*player.isCapcha=true;
					player.initCapcha();
					player.sendMessage(Char.writeActorPos(player,player.capcha));
					player.capcha.attack((byte)0);*/
				}
				if(msgChat.startsWith("slv")){
	//				if(player.isAdmin){
						String info[]=Char.split(msgChat.substring(4), " ");// 0 mapid, 1 x, 2 y
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p!=null){
							long exp=LevelDetail.getXpFromLevel(Integer.parseInt(info[1]));
							long xeppc=LevelDetail.getAPhanTramTaiLevel(Integer.parseInt(info[1]),Integer.parseInt(info[2]));
							p.lvDetail.setExp(exp+xeppc,0);
							p.lastLV=(short)p.lvDetail.lv;
							p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
							p.sendCharInfo2Near();
							p.checkFinishQuest(0, false, 0,false,false,false);
							Char.levelUpNotify(p);
						}
						
	//				}
					return;
				}
				if(msgChat.startsWith("sxp")){
		//				if(player.isAdmin){
						String info[]=Char.split(msgChat.substring(4), " ");// 0 mapid, 1 x, 2 y
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p!=null){
							long exp=Long.parseLong(info[1]);
							p.lvDetail.setExp(p.lvDetail.getExp()+exp, exp);
							p.lastLV=(short)p.lvDetail.lv;
							p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
							p.sendCharInfo2Near();
							p.checkFinishQuest(0, false, 0,false,false,false);
						}
							
		//				}
						return;
					}
				if(msgChat.startsWith("rst")){
					player.resetTiemNang();
					player.calculateAttrib(false);
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
				}
				if(msgChat.startsWith("rsk")){
					player.resetKyNang();
					player.calculateAttrib(false);
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
				}
				if(msgChat.startsWith("ssk")){
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					int idskill=Integer.parseInt(data[1]);
					if(p.skill[idskill]<10){
						p.skill[idskill]++;
					}
					p.calculateAttrib(false);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
				}
				if(msgChat.startsWith("mdm")){
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					p.maxdam=!p.maxdam;
				}
				if(msgChat.startsWith("rotitem")){
					String data[]=Char.split(msgChat.substring(8), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					p.rotitem=!p.rotitem;
				}
				if(msgChat.startsWith("xit")){
					System.out.println("xoa item");
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					p.allItem[Char.PLACE_INVENTORY]=new Actor[p.total_invent];
					p.sendMessage(MessageCreator.createCharInventoryMessage(p,"dochat map 0"));
				}
				if(msgChat.startsWith("amn")){
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
//					p.luong+=Integer.parseInt(data[1]);
					p.addLuong(Integer.parseInt(data[1]));
//					p.xu+=Long.parseLong(data[2]);
					p.addXu(Long.parseLong(data[2]));
					p.sendMessage(MessageCreator.createCharUpdateMoneyMessage(p));
				}
				
				if(msgChat.startsWith("ait")){
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
	//				System.out.println("ADD item cho:  "+p.getName());
					int color=0;
					try {
						color=Integer.parseInt(data[3]);
					} catch (Exception e) {
					}
					byte plus=0;
					try {
						plus=Byte.parseByte(data[4]);
					} catch (Exception e) {
					}
					boolean isMax= false;
					try {
						byte heso=Byte.parseByte(data[5]);
						if(heso == 1)
							isMax = true;
					} catch (Exception e) {
					}
					int ix = 0;
					try {
						ix=Byte.parseByte(data[6]);
						if(ix==100){
							ix=r.nextInt(5);
						}
					} catch (Exception e) {
					}
					int x5=0;
					try {
						x5=Byte.parseByte(data[7]);
						
					} catch (Exception e) {
					}
					short idTemplate=Short.parseShort(data[1]);
//					if(idTemplate==1000){// random ngau nhien item
//						Item it=dropItemGiftByClassAndLevel(p.lvDetail.lv, 0, p.classID);
//						idTemplate=(short)it.getIdTemplate();
//					}
					int minute=0;
					try {
						minute=Integer.parseInt(data[8]);
					} catch (Exception e) {
					}
					int lock=0;
					try {
						lock=Integer.parseInt(data[9]);
					} catch (Exception e) {
						// TODO: handle exception
					}
					ItemTemplate itemp=All_ITEM_TEMPLATE.get(idTemplate);
					if(color<itemp.color)
						color=itemp.color;
					p.doBuyPotionMaterial(idTemplate, Integer.parseInt(data[2]),lock,color,plus,isMax,ix,x5,minute);
					p.checkFinishQuestGetItemAnMay();
					p.sendMessage(MessageCreator.createCharInventoryMessage(p,"dochat map 1"));
				}else
				if(msgChat.startsWith("mto")){
	//				if(player.isAdmin) 
	//				{
						String info[]=Char.split(msgChat.substring(4), " ");// 0 mapid, 1 x, 2 y
						move2Map(player, Integer.parseInt(info[1]), Integer.parseInt(info[2]),Integer.parseInt(info[0]),-1);
	//				}
					return;
				}else if(msgChat.startsWith("sef")){
					player.testEffectAttack(player, Integer.parseInt(msgChat.substring(3)));
				}else if(msgChat.startsWith("input")){
					player.sendMessage(MessageCreator.createMsgInputText(-32001, 0, new String[]{"Noi dung 1","Noi dung 2"},new int[]{0,0}, "Chao ban","kkk","kakaka"));
				}
				else if(msgChat.startsWith("skill")){
					player.classID=(byte)((player.classID+1)%5);
					if(player.classID>0&&player.classID%2==0)
						player.gender=1;
					else player.gender=0;
					player.createItembasicChangeClass(player.classID,player.gender);
					player.calculateAttrib(false);
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					player.sendMessage(MessageCreator.createCharWearingMessage(player));
					player.sendCharInfo2Near();
					SkillTemplate.sendSkillTemplate(player);
					System.out.println("DOI CLASS NE");
	//				player.sendMessage(MessageCreator.createMsgInputText(-32001, 0, new String[]{"Noi dung 1","Noi dung 2"},new int[]{0,0}, "Chao ban"));
				}else if(msgChat.startsWith("capcha")){
	//				player.classID=(byte)((player.classID+1)%5);
					System.out.println("CHUOI XAC NHAN MAP: "+player.capcha.capcha.stConfirm+" truoc "+" > "+player.capcha.capcha.text);
					player.capcha.capcha.stConfirm+=player.capcha.capcha.text.charAt(c);
	//				player.capcha.capcha.stConfirm=player.capcha.capcha.stConfirm.substring(beginIndex);
					
	//				player.capcha.capcha.stConfirm.replace(player.capcha.capcha.stConfirm.charAt(c), player.capcha.capcha.text.charAt(c));
					player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
					System.out.println("CHUOI XAC NHAN MAp: "+player.capcha.capcha.stConfirm+" SAU "+" > "+player.capcha.capcha.text);
					if(c<4)
						c++;
	//				player.sendMessage(MessageCreator.createMsgInputText(-32001, 0, new String[]{"Noi dung 1","Noi dung 2"},new int[]{0,0}, "Chao ban"));
				}else if(msgChat.startsWith("die")){// test npc die
					String data[]=Char.split(msgChat.substring(4), " ");
					int cat=Integer.parseInt(data[0]);
					int id=Integer.parseInt(data[1]);
					player.sendMessage(MessageCreator.createMsgActorDie(id, cat));
	//				player.sendMessage(MessageCreator.createMsgInputText(-32001, 0, new String[]{"Noi dung 1","Noi dung 2"},new int[]{0,0}, "Chao ban"));
				}else if(msgChat.startsWith("nhapmon")){
					Char p=CharManager.instance.getCharByCharName(msgChat.substring(8));
					if(p!=null){
						p.nhapmon=true;
					}
				}
				else if(msgChat.startsWith("rsq")){// test npc die
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					if(p!=null){
						int type=Integer.parseInt(data[1]);
						if(type==0){
							p.nhapmon=false;
							p.idClassQuest=0;
							p.classQuestNew.reset();
							p.classQuestNew.id_quest=-1;
							p.idMainQuest=0;
							p.mainQuest=new NewCharQuest((short)0,(byte)0);
							p.createMainQuest();
							p.sendInfoQuest();
						}else {
							p.ndailyQuest=(byte)0;
							p.createDaiLyQuest();
							p.sendInfoQuest();
						}
					}
				}else if(msgChat.startsWith("pqe")){// test npc die
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					if(p!=null){
						int type=Integer.parseInt(data[1]);
						if(type==0){// main
//							p.mainQuest.state_quest=NewCharQuest.FINISH;
							p.adminCheatFinishQuest(0);
						}else if(type==1){
//							p.classQuestNew.state_quest=NewCharQuest.FINISH;
							p.adminCheatFinishQuest(3);
						}else if(type==2){
//							p.dailyQuest.state_quest=NewCharQuest.FINISH;
							p.adminCheatFinishQuest(4);
						}else if(type==3){
//							p.clanQuestNew.state_quest=NewCharQuest.FINISH;
							p.adminCheatFinishQuest(2);
						}
//						p.sendInfoQuest();
					}
				}
				else if(msgChat.startsWith("fnq")){// test npc die
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					if(p!=null){
						int type=Integer.parseInt(data[1]);
						if(type==0){// main
							p.mainQuest.state_quest=NewCharQuest.FINISH;
						}else if(type==1){
							p.classQuestNew.state_quest=NewCharQuest.FINISH;
						}else if(type==2){
							p.dailyQuest.state_quest=NewCharQuest.FINISH;
						}else if(type==3){
							p.clanQuestNew.state_quest=NewCharQuest.FINISH;
						}else if(type==5){
							for(int i = 0;i<player.allQuestAnMay.size();i++){
								player.allQuestAnMay.get(i).state_quest=NewCharQuest.FINISH;
							}
						}
						p.sendInfoQuest();
					}
				}else if(msgChat.startsWith("smq")){// set nhiem vu
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					if(p!=null){
						p.idMainQuest=Short.parseShort(data[1]);
						p.mainQuest=new NewCharQuest(p.idMainQuest,(byte)0);
						p.sendInfoQuest();
					}
				}
				else if(msgChat.startsWith("qfn")){// test npc die
					String data[]=Char.split(msgChat.substring(4), " ");
					Char p=CharManager.instance.getCharByCharName(data[0]);
					if(p!=null){
						p.idMainQuest=Short.parseShort(data[1]);
						p.mainQuest=new NewCharQuest((short)p.idMainQuest,(byte)0);
						p.sendInfoQuest();
					}
				}
				else if(msgChat.startsWith("sx2")){// test npc die
					Char p=CharManager.instance.getCharByCharName(msgChat.substring(4));
					if(p!=null){
						p.x2exp=Integer.parseInt(msgChat.substring(4));
						if(p.x2exp<=0)
							p.x2exp=1;
					}
				}
				if(msgChat.startsWith("mc")){
					if(player.isAdmin){
						String info[]=Char.split(msgChat.substring(3), " ");// 0 mapid, 1 x, 2 y
						Char p=CharManager.instance.getCharByCharName(info[0]);
						if(p!=null){
							player.map.move2Map(player, p.x/Map.size, p.y/Map.size, p.mapID, p.region);
						}else  {
							p=CharManager.instance.getCharByCharNameOut(info[0]);
							if(p!=null){
								player.map.move2Map(player, p.x/Map.size, p.y/Map.size, p.mapID, p.region);
							}
						}
					}
					return;
				}
				if(msgChat.startsWith("changerg")){
					if(player.isAdmin){
						String info[]=Char.split(msgChat.substring(9), " ");// 0 mapid, 1 x, 2 y
						Char p=CharManager.instance.getCharByCharName(info[0]);
						int idregion = Integer.parseInt(info[1]);
						if(p!=null){
							move2Map(player, p.x/Map.size, p.y/Map.size,p.mapID,idregion);
//							player.map.doChangeRegion(player, (byte)0, (short)p.region);
						}
					}
					return;
				}
			}
			player.sendToNearPlayer(MessageCreator.createMsgChat(player.id, msgChat,Actor.CAT_PLAYER));
			if(EventTet.isEventTet()&&EventTet.TruBatGioi!=null){
				EventTet.TruBatGioi.trolling(player);
			}
		} catch (Exception e) {
			if(player.isAdmin)
			e.printStackTrace();
		}
	}
	public void onDieAll(Char player) {
		
	}
	int c=0;
	public void doDellItem(Char player, Message message)
	{
		try {
		} catch (Exception e) {
		}
	}
	public void onNewHP_MP(Char player, Message message)
	{
	}
	public void doSellItem(Char player, Message message)
	{
		try {
			if(!player.isOpenRuong()){
				return;
			}
			byte type=message.dis.readByte();//0-ban item, 1-vut item
			short id=message.dis.readShort();
			
			if(type==1){// thu hien hanh dong khac
				if(player.allItem[Char.PLACE_INVENTORY][id]!=null){// idmenu chinh la index cua items
					/*if(player.itemChuyenHoa!=null&&player.allItem[Char.PLACE_INVENTORY][id].id==player.itemChuyenHoa.id)
						return;
					if(player.itemNguyenLieu!=null&&player.allItem[Char.PLACE_INVENTORY][id].id==player.itemNguyenLieu.id)
						return;*/
					// kiem tra neu dang dang ban item thi hien ve nut đăng bán.
					if(player.getisBot()==-1){
						if(player.allItem[Char.PLACE_INVENTORY][id].isTuiHanhTrang())
							return;
						if(player.allItem[Char.PLACE_INVENTORY][id].isHoLo())
							return;
						if(player.map.isMapLanhDiaBang()&&player.allItem[Char.PLACE_INVENTORY][id].isItemGopBang()){
							
						}else{
							if(player.allItem[Char.PLACE_INVENTORY][id].isItemGoup()){
								if(player.allItem[Char.PLACE_INVENTORY][id].isHuyenTinh()&&player.allItem[Char.PLACE_INVENTORY][id].getLevelDaHuyenTinh()<5){
									player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.TACH_VAT_PHAM,Text.NANG_CAP}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0,0},0));
								}else{
									player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.TACH_VAT_PHAM}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0},0));
								}
							}else{
								if(player.allItem[Char.PLACE_INVENTORY][id].getLock()!=1 || player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.SO_LAN_MO_KHOA)==null){
									if(player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.TIME_TO_UPGRADE)!= null){
										if(!player.allItem[Char.PLACE_INVENTORY][id].isPhiPhongChuaGiamDinh())
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.COMPLETE_UPGRADE}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0},0));
										else
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.COMPLETE_UPGRADE,Text.GIAM_DINH}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0,0},0));
									}else if(player.allItem[Char.PLACE_INVENTORY][id].isPhiPhongChuaGiamDinh()){
										player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.GIAM_DINH}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0},0));
									}
									else{
										Item itw=(Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI];
										Item itInven=(Item)player.allItem[Char.PLACE_INVENTORY][id];
										if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()){
											if(itw!=null&&itw.isItemThuCuoi()&&itInven.isItemFeedAnimal(itw)){
//												System.out.println(" vao day ne");
												player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.NANG_CAP,Text.CHO_AN}, RequestNPCInfoHandler.TRADE+id, 4, "", -1, new short[]{0,0,0,0,0},0));
											}else
												player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.NANG_CAP}, RequestNPCInfoHandler.TRADE+id, 4, "", -1, new short[]{0,0,0,0},0));
										}else if(itw!=null&&player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal(itw)&&player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].isItemThuCuoi()){
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.CHO_AN}, RequestNPCInfoHandler.TRADE+id, 4, "", -1, new short[]{0,0,0,0},0));	
										}else
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0},0));
									}
								}else{// them chuc nang mo khoa trang bi
									if(player.allItem[Char.PLACE_INVENTORY][id].getOption(NameOptionItem.TIME_TO_UPGRADE)!= null){
										if(!player.allItem[Char.PLACE_INVENTORY][id].isPhiPhongChuaGiamDinh())
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,
													Text.COMPLETE_UPGRADE,Text.UNLOCK}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0,0},0));
										else{
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,
													Text.COMPLETE_UPGRADE,Text.GIAM_DINH,Text.UNLOCK}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0,0,0,0},0));
										}
									}else if(player.allItem[Char.PLACE_INVENTORY][id].isPhiPhongChuaGiamDinh()){
										player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,
												Text.GIAM_DINH,Text.UNLOCK}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0,0},0));
									}
									else{
										Item itw=(Item)player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI];
										Item itInven=(Item)player.allItem[Char.PLACE_INVENTORY][id];
										if(player.allItem[Char.PLACE_INVENTORY][id].isItemThuCuoi()){
											if(itw!=null&&itw.isItemThuCuoi()&&itInven.isItemFeedAnimal(itw)){
												player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.NANG_CAP,Text.UNLOCK,Text.CHO_AN}, RequestNPCInfoHandler.TRADE+id, 5, "", -1, new short[]{0,0,0,0,0,0},0));
											}else
												player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.NANG_CAP,Text.UNLOCK}, RequestNPCInfoHandler.TRADE+id, 5, "", -1, new short[]{0,0,0,0,0},0));
										}else 
										if(itw!=null&&player.allItem[Char.PLACE_INVENTORY][id].isItemFeedAnimal(itw)&&player.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI].isItemThuCuoi()){
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.UNLOCK,Text.CHO_AN}, RequestNPCInfoHandler.TRADE+id, 5, "", -1, new short[]{0,0,0,0,0},0));
										}else
											player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.VUT,Text.GIAO_DICH,Text.CAT_VAO_RUONG,Text.UNLOCK}, RequestNPCInfoHandler.TRADE+id, 0, "", -1, new short[]{0,0,0,0},0));
									}
								}
							}
						}
					}else{
						player.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.DANG_BAN,Text.NOI_DUNG}, RequestNPCInfoHandler.NPC_SELL_ITEM+id, 0, "", -1, new short[]{0,0,0},0));
					}
				}
				return;
			}
			if(id>-1&&player.allItem[Char.PLACE_INVENTORY][id]!=null&&!player.allItem[Char.PLACE_INVENTORY][id].canSellShop()/*isItemQuest()*/)
			{
				if(!player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()||player.allItem[Char.PLACE_INVENTORY][id].isBookSkill()&&player.skill[player.allItem[Char.PLACE_INVENTORY][id].getItemTemplate().idPart]<0){
					if(player.itemDell==null||player.itemDell!=null&&player.itemDell.id!=player.allItem[Char.PLACE_INVENTORY][id].id){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vứt hoặc bán vật phẩm này"));
						player.itemDell=player.allItem[Char.PLACE_INVENTORY][id];
					}
					return;
				}
			}
			if(type==0){
				if(id==-1){
//					System.out.println("GUI BAN NHIEU");
//					player.sendMessage(MessageCreator.createServerAlertMessage(Text.NHAN_THONG_TIN_BAN_NHIEU, ""));
					String menu[]=new String[]{Text.ITEM_WHITE,Text.ITEM_BLUE,Text.ITEM_YELLOW,Text.ITEM_MAGENTA,Text.ITEM_ORANGE};
					player.sendMessage(MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.SELL_ITEM, 0,"Chọn loại vật phẩm muốn bán", -1,new short[menu.length],0));
					// hien menu ve cho client
				}else {// kt ban item
//					System.out.println("BAN ITEM: "+id);
					if(player.allItem[Char.PLACE_INVENTORY][id].isItem2011()){
						player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể bán vật phẩm này"));
						return;
					}
					if(player.allItem[Char.PLACE_INVENTORY][id]!=null){
						// cong tien ban item cho nay
						String log = "Tien truoc khi ban"+player.allItem[Char.PLACE_INVENTORY][id].getName()+ "xu: "+ player.getxu()+". Luong: "+player.getLuong()+". hoat luc : "+ player.hoatluc;
						int moneySell = player.allItem[Char.PLACE_INVENTORY][id].getPriceSellstore()/**player.allItem[Char.PLACE_INVENTORY][id].getQuantity()*/;
//						player.xu+= moneySell;
						player.addXu(moneySell);
						log+= "Tien sau khi ban xu: "+ player.getxu()+". Luong: "+player.getLuong()+". Hoat luc : "+ player.hoatluc;
						player.sendMessage(MessageCreator.DeleteItem(player.allItem[Char.PLACE_INVENTORY][id], player));
						Database.instance.saveAllLog("", player.getName(), log+" Đã ban "+ player.allItem[Char.PLACE_INVENTORY][id].getName()+"_"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave() + " so luong "+  player.allItem[Char.PLACE_INVENTORY][id].getQuantity()+". gia "+player.allItem[Char.PLACE_INVENTORY][id].getPriceSellstore() , "sellItemshopXu");
						player.doAddItemGetBack(player.allItem[Char.PLACE_INVENTORY][id].clone());
						player.allItem[Char.PLACE_INVENTORY][id]=null;
//						player.doSendUpdateAllInven();
					}
				}
			}else if(type==1){// vut item ra dat
				if(player.allItem[Char.PLACE_INVENTORY][id]!=null){
					if(player.allItem[Char.PLACE_INVENTORY][id].getLock()==1){
						player.sendMessage(MessageCreator.createServerNotifyWhite(Text.KHONG_THE_VUT_VAT_PHAM_KHOA));
					}else{
						player.sendMessage(MessageCreator.DeleteItem(player.allItem[Char.PLACE_INVENTORY][id], player));
						Database.instance.saveAllLog("", player.getName(), " Đã vut ra dat "+ player.allItem[Char.PLACE_INVENTORY][id].getName()+"_"+player.allItem[Char.PLACE_INVENTORY][id].getInfoSave() + " so luong "+  player.allItem[Char.PLACE_INVENTORY][id].getQuantity(), "vutitemradat");
						player.doAddItemGetBack(player.allItem[Char.PLACE_INVENTORY][id].clone());
						player.allItem[Char.PLACE_INVENTORY][id]=null;
					}
//					player.doSendUpdateAllInven();
				}
			}
		} catch (Exception e) {
		}
	}
	public void doMonsterAttackplayer(Char player,Message message)
	{
		Vector<Char>vTarget = new Vector<Char>();
		vTarget= getAllPlayerInRegion(1);
	}
	public void doGetItem(Char player,int iditemget){
		try {
			Item it =getItemDrop(iditemget);
			if(it==null)
			{
				return;
			}
			if(it!=null){
				boolean sendGet=false;
				if(it.isNguyenLieuLucBao()&&!it.isHuyenTinh()){
					if(player.addNguyenLieuNgoaiTrang(it)){
						sendGet = true;
					}else if(it.isNguyenLieuHiem()&&player.addItemInventory(it)){
						sendGet=true;
					}
				}else
				if(it.isXu()){
					player.addXu(it.quantity);
					sendGet=true;
					player.sendMessage(MessageCreator.createCharUpdateMoneyMessage(player));
				}else if(it.isLuong()){
					player.addLuong(it.quantity);
					sendGet=true;
					player.sendMessage(MessageCreator.createCharUpdateMoneyMessage(player));
				}else
					if(player.addItemInventory(it)){
						sendGet=true;
					}
				if(sendGet){
					Message m = new Message(CMD_SERVER.GET_ITEM);
					m.dos.writeShort(player.id);
					m.dos.writeShort(it.cat);
					m.dos.writeShort(iditemget);
					player.sendMessage(m);
					player.sendToNearPlayer(m);
					player.checkFinishQuest(it.getItemTemplate().idTemplate, false, 0,false,false,false);
					allItemDrop[iditemget]= null;
				}
			}
		} catch (Exception e) {
		}
		
	}
	public void doGetItem(Char player, Message message)
	{
		try {
			DataInputStream dis= message.dis;
			int iditemget=dis.readShort();
			Item it =player.map.getItemDrop(iditemget);
			if(it==null)
			{
				return;
			}
			if (it != null) {
				int idPt = -2;
				if(player.idParty > -1){
					try{
						idPt =  CharManager.instance.getByUserID(it.belong).idParty;
					}catch(Exception e){
					}
				}
				if (it.belong == player.userID || System.currentTimeMillis() - it.time_drop > 15000 || player.idParty == idPt) { // item thuoc ve nguoi choi...
						/*else
							it.createOptionItem();*/
				//			boolean canAdd = player.addItemInventory(it);
				//			Cout.Debug("Nhat item duoc hay ko: "+ canAdd+"...Item: "+it.isItem()+"... Potion: "+it.isPotion()+". Material: "+ it.isMaterial());
					boolean sendGet = false;
					if(it.isNguyenLieuLucBao()&&!it.isHuyenTinh()){
						if(player.addNguyenLieuNgoaiTrang(it)){
							sendGet = true;
						}else if(it.isNguyenLieuHiem()&&player.addItemInventory(it)){
							sendGet=true;
						}
					}else
					if (it.isXu()) {
						player.addXu(it.quantity);
						sendGet = true;
						player.sendMessage(MessageCreator.createCharUpdateMoneyMessage(player));

					} else if (it.isLuong()) {
						player.addLuong(it.quantity);
						sendGet = true;
						player.sendMessage(MessageCreator.createCharUpdateMoneyMessage(player));
					} else if (player.addItemInventory(it)) {
						sendGet = true;
//						if(it.isThucAnPet()){
//							Char.doSendInfoPet(player);
//						}
					}
					if (sendGet) {
						Message m = new Message(CMD_SERVER.GET_ITEM);
						m.dos.writeShort(player.id);
						m.dos.writeShort(it.cat);
						m.dos.writeShort(iditemget);
						player.sendMessage(m);
						player.sendToNearPlayer(m);
						player.map.allItemDrop[iditemget] = null;
						player.checkFinishQuest(it.getItemTemplate().idTemplate, false, 0, false,false,false);
					}	
				}else{
//					player.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ALLOW_GET_ITEM));
				}
			} /*else {
				player.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
			} */
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void doChangeTypePk(Char player,Message msg){
		try {
			if(player.map.isMapLoiDai()||player.map.isMapDauTruongTuDo()&&isStartDauTruongTuDo()||player.map.ismapPk()){
				return;
			}
			if(player.map.getRegion(player.region).isRegionVantieu/*player.region==Region.ID_REGION_VAN_TIEU*/){// khong cho bat ds
				return;
			}
			byte pk=msg.dis.readByte();
//			System.out.println("GUI BAT PK "+pk);
			if((pk==0||pk==6)){
				if(player.lvDetail.lv<40){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 40 mới có thể sử dụng chức năng này", ""));
					return;
				}
				if(player.pointPk>0){
//					System.out.println("KO DOI TYPEPK DC");
//					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn phải đạt cấp độ 40 mới có thể sử dụng chức năng này", ""));
					return;
				}
				
			}
			if(pk>-1&&player.pk>-1){
//				System.out.println("ko dc doi pk");
				return;
			}
			if(/*player.pk==0||*/player.pk==6||player.pointPk>0){
//				System.out.println("ko cho doi co pk");
				return;
			}
			player.pk=pk;
			player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
			player.sendToNearPlayer(MessageCreator.createMsgChangeTypePk(player));
		} catch (Exception e) {
		}
	}
	public void doSendAllChar2NewChar(Char p){
		Vector<Char>allplayer=getAllPlayerInRegion(p.region);
		if(allplayer!=null){
			for(int i=0;i<allplayer.size();i++){
				if(allplayer.get(i).id!=p.id&&!allplayer.get(i).isAdmin&&!allplayer.get(i).isInvisible){
					p.sendMessage(Char.writeActorPos(p,allplayer.get(i)));
				}
			}
		}
	}
	public void checkFinishAllQuest(){
		
	}
	public void doChangeMapOK(Char player, Message message) {
		if(player.changeMapOk)
			return;
		player.checkFInishAllQuest();
		if(player.map.isMapMineral() && MapMineral.isChienTruongDienRa)
			return;
		try {
			if((Map.checkRcvXP||(Char.isAcountTest(player)&&Char.onOffTime180==1))&&player.isAlert){
				player.isAlert=false;
				if(player.timeThamdinh>=180){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã chơi được "+player.timeThamdinh+" phút. Bạn không thể chơi tiếp trong ngày hôm nay.", ""));
					try {
						Thread.sleep(5000);
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					if(player.getSession()!=null)
					player.getSession().disconnect(1001);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		try{
		player.setTimeAvailable();
		player.changeMapOk=true;
		player.map.senddynamic_NPC(player);
//		if(player.monsterQuest!=null){
//			player.monsterQuest.map=player.map;
//			player.monsterQuest.x=player.x;
//			player.monsterQuest.y=player.y;
//			player.sendMessage(Char.writeActorPos(player,player.monsterQuest));
//		}
		if(player.map.mapId==0){
			for(int i=0;i<NPC_SERVER.size();i++){
				player.sendMessage(Char.writeActorPos(player,NPC_SERVER.get(i)));
			}
			for(int i=0;i<NPC_SERVER.size();i++){
				player.sendMessage(MessageCreator.createCharInfo(NPC_SERVER.get(i), player));
				EffectManager eff =null;
				short idEffAn[]={EffectManager.EFF_HUYEN_VU_3,EffectManager.EFF_THANH_LONG_3,EffectManager.EFF_BACH_HO_3,EffectManager.EFF_CHU_TUOC_3};
				short idEff=idEffAn[r.nextInt(idEffAn.length)];
				Char bot=NPC_SERVER.get(i);
				if(idEff>-1){
					eff=new EffectManager();
					eff.id = idEff;
					eff.timeExist = System.currentTimeMillis() + Char.timeExistEffLongDen;// timeExistEffectLongDen.get((short)it.getIdTemplate());
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = bot.id;
					eff.x = bot.x;
					eff.y = bot.y;
					eff.cat = bot.cat;
					eff.idEff = -1;
				}
				short idthucuoi[]={1145,1146,1147,1143,1149};
				short idkl=idthucuoi[r.nextInt(idthucuoi.length)];
				bot.allItem[Char.PLACE_WEARING][Char.POS_THU_CUOI]=new Item(All_ITEM_TEMPLATE.get(idkl));
//				bot.doAddEffAn(eff);
//				bot.sendCharEff2Char(player);
			}
		}
		if(player.getSession()!=null&&!player.getSession().isJ2ME()){
			for(int i=0;i<allDynamicEff.size();i++){
				DynamicEffMap ef=allDynamicEff.get(i);
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				eff.timeExist = System.currentTimeMillis()+ Char.timeExistEffLongDen;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop=ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
			player.sendMessage(MessageCreator.createMsgListNpcSell(player.getListIdNpcSell()));
			
			if(player.map.mapId==108){// van kiem son trang
				try {
					player.sendMessage(DataGame.msgMons.get(player.getSession().zoomLevel-1).get(72));
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
		}
		if(mapId==0||mapId==5){// lang an binh or tuyet son tran
			if(EventTrungThu.isEventTrungThu()){
				DynamicEffMap ef=new DynamicEffMap();
				ef.x=(byte)(mapId==0?19:37);
				ef.y=(byte)(mapId==0?26:33);
				ef.id=EffectManager.EFF_CAY_LONG_DEN;// eff dong bat dau tu 158
				ef.top_bottom=0;
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				eff.timeExist = System.currentTimeMillis()+ Char.timeExistEffLongDen;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop=ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}
		}
		if(player.isLogin||player.expReceiveUyThac>0&&!player.isUyThac){
			player.nearMons.removeAllElements();
			player.nearChars.removeAllElements();
			if(player.typeGiaiCuuDT == 3)
				player.typeGiaiCuuDT = -1;
			/*if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Con ma.";
				info.option.add("- Con ma sẽ biến mất đến hết 31/10/2018."); 
				player.allInfoalert.insertElementAt(info,0);	
			}*/
			
			if(player.canReceiveGiftLevel()){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Quà Cấp Độ.";
				info.option.add("- Nhanh chân đến Tiền Thiên Phú để nhận quà nhé."); 
				player.allInfoalert.insertElementAt(info,0);	
			}
			if(player.canReceiveDailyGift()>-1){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Quà Hàng Ngày.";
				info.option.add("- Nhanh chân đến Tiền Thiên Phú để nhận quà nhé."); 
				player.allInfoalert.insertElementAt(info,0);	
			}
			if(player.lvDetail.lv>=20&&player.nPlayerDefeat<10){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thách Đấu Hàng Ngày.";
				info.option.add("- Thách đấu thắng: "+player.nPlayerDefeat+"/10"); 
				player.allInfoalert.insertElementAt(info,0);
			}
			if(!isFinishLoiDai()){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Lôi Đài.";
				info.option.add("- Nhanh chân đến Trưởng môn để tham gia Lôi đài và giành lấy những phần quà giá trị cho mình."); 
				player.allInfoalert.insertElementAt(info,0);	
			}
			/*if(player.lvDetail.lv>=0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Đổi Tóc.";
				info.option.add("- Nhanh chân đến Bạch Mi để đổi cho mình kiểu tóc ưng ý nhất nhé."); 
				player.allInfoalert.insertElementAt(info,0);
			}*/
			if(Char.getTimeX2Server()>0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="X2 exp.";
				info.option.add("- Thời gian x2 exp còn lại là: "+Util5L.converSecon2hours(Char.getTimeX2Server())); 
				player.allInfoalert.insertElementAt(info,0);
			}
			if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Lật Hình.";
				info.option.add("- Tổng số lật hình: "+(TOTAL_LAT_HINH+"/10.000")); 
				player.allInfoalert.insertElementAt(info,0);
			}
			/*if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thông Báo.";
				info.option.add("- Để hiểu về các chức năng game, hãy đến Bia Ghi Nhớ và chọn mục Hướng Dẫn nhé."); 
				player.allInfoalert.insertElementAt(info,0);	
			}*/
			if(player.firstNapMoney==0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Khuyến mãi.";
				info.option.add("- X2 thẻ nạp cho lần nạp đầu tiên. Nhanh chân đến Tiền Thiên Phú hoặc vào Menu nhanh để nạp nhé."); 
				player.allInfoalert.insertElementAt(info,0);
			}
			/*if(player.lvDetail.lv<=5){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thông báo";
				info.option.add("- Chào mừng các bạn đến với Ngũ Long Tranh Bá."); 
				info.option.add("- Phiên bản chính thức ra mắt ngày 26/5/2017, game dễ chơi, đề cao tính cộng đồng, PK đỉnh. Hãy mời bạn bè cùng chơi để tăng thêm nhiều lợi ích trong game và cùng trải nghiệm sự thú vị nhé.");
				player.allInfoalert.insertElementAt(info,0);
			}*/
			if(player.isCharAo()&&player.lvDetail.lv>=5){
				InfoAlertSystem info1=new InfoAlertSystem();
				info1.title="Xác thực tài khoản.";
				info1.option.add("- Nhân vật của bạn chưa Xác Thực tài khoản. Hãy đến gặp Bạch Mi để thực hiện điều này. Xác Thực giúp bảo vệ tài khoản và không bị mất nhân vật.");
				player.allInfoalert.insertElementAt(info1,0);
			}
			if(player.lvDetail.lv>=40/*&&player.nPlayerDefeat<10*/){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Truy sát Hùng Cảnh.";
				info.option.add("- Hùng Cảnh sẽ xuất hiện tại Vạn Kiếm Sơn Trang vào lúc 19h mỗi ngày");
				info.option.add("- Hãy đến Tuyết Sơn Trấn gặp Thu Thanh để tham gia Truy sát Hùng Cảnh.");
				player.allInfoalert.insertElementAt(info,0);
			}
			if(player.expReceiveUyThac>0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thông tin uỷ thác.";
				info.option.add("- Nhận được "+player.expReceiveUyThac+" exp khi uỷ thác"); 
				info.option.add("- Nhận được "+player.xuuythac+" xu khi uỷ thác");
				player.allInfoalert.insertElementAt(info,0);	
				if(player.xuuythac>0){
					Database.instance.saveOrtherLog("", player.charname, "xu nhan dc khi uy thac "+player.xuuythac+" >> exp "+player.expReceiveUyThac, "xuuythac");
				}
			}
			if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Vòng xoay may mắn.";
				info.option.add("- Nhanh chân đến Tiền Thiên Phú tại Tuyết Sơn Trấn để thử vận may nhé."); 
				player.allInfoalert.insertElementAt(info,0);
			}
			if(isOpenEventVuotaiHangDong()){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Núi kho báu.";
				info.option.add("- Núi kho báu đã mở. Nhanh chân tìm kiếm bản đồ để vào Núi Kho Báu thu thập những vật phẩm quý giá nhé."); 
				player.allInfoalert.insertElementAt(info,0);
			}
			player.expReceiveUyThac=0;
			player.xuuythac=0;
			MapPhoBan map=(MapPhoBan)RealController.mapList.get(65);
			if(MapPhoBan.playerInPhoBan.get(player.userID)!=null){
				short id=MapPhoBan.playerInPhoBan.get(player.userID);
				RegionPhoBan rg=(RegionPhoBan)map.getRegion(id);
				if(rg!=null){
					int time=rg.getRemainTime();
					if(time>5)
						player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.VUOT_AI,time, -1, Char.ID_TIME_PB,1,-1));
					
				}
			}
			CharInfo cinfo = TopInfo.ALL_CHAR.get(player.charDBID);
			if(cinfo!=null){
				cinfo.thoatgame++;
				if(cinfo.thoatgame>3)
					cinfo.timeVuotAiHangDong=0;
				player.timeVuotAiHangDong=cinfo.timeVuotAiHangDong;
			}
			if(player.getTimeVuotAiHangDong()>10)
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.TRUY_TIM_KHO_BAU,player.getTimeVuotAiHangDong(), -1, Char.TRUY_TIM_KHO_BAU,1,-1));
			/*if(player.titleAlert.size()>0){
				player.titleAlert.insertElementAt("Thông báo", 0);
				Vector<String>noidung=new Vector<String>();
				noidung.add("- Chào mừng bạn đến với Ngũ Long Tranh Bá.");
				noidung.add("- Close Beta Test sẽ bắt đầu từ 15h00 sáng 18/5/2017 đến 10h ngày 25/5/2017. Sau đó sẽ reset tất cả nhân vật và chuẩn bị ra bản chính thức.");
				noidung.add("- Top 10 nhân vật Lv cao nhất trong game khi ra mắt bản chính thức sẽ được gói quà tặng Close Beta Test.");
				player.subOption.insertElementAt(noidung, 0);
				if(player.isCharAo()&&player.lvDetail.lv>=5){
					player.titleAlert.insertElementAt("Xác thực tài khoản", 0);
					Vector<String>noidung1=new Vector<String>();
					noidung1.add("- Nhân vật của bạn chưa Xác Thực tài khoản. Hãy đến gặp Bạch Mi để thực hiện điều này. Xác Thực giúp bảo vệ tài khoản và không bị mất nhân vật.");
					player.subOption.insertElementAt(noidung1, 0);
				}
			}*/
//			player.sendMessage(MessageCreator.createListAlert("Hệ thống",player.titleAlert, player.subOption));
			MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			if(player.lvDetail.lv<20)
				player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_VIEW_INFO_GAME, 0, "Bạn có muốn tìm hiểu thông tin về các hoạt động đang có trong game không ?"));
//			if(player.item_gift_login.size()>0){
//				player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", player.item_gift_login));
//				player.item_gift_login.removeAllElements();
//			}
			if(player.isHoTroTanThu){
				player.sendMessage(MessageCreator.createMsgTimeCountdown("",0,-1, Char.ID_HO_TRO_TAN_THU,0,405));
			}
			if(player.haveX3ByTime()){
				int time=(int)(player.timeUseX3ByTime-System.currentTimeMillis())/1000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X3,time, -1, Char.ID_TIME_X3_BY_TIME,1,319));
			}
			if(player.haveX2ByTime()){
				int time=(int)(player.timeUseX2ByTime-System.currentTimeMillis())/1000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X2,time, -1, Char.ID_TIME_X2_BY_TIME,1,-1));
			}
			if(player.haveX50ByTime()){
				int time=(int)(player.timeUseX50ByTime-System.currentTimeMillis())/1000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X50,time, -1, Char.ID_TIME_X50_BY_TIME,1,-1));
			}
			if(player.haveKyUcLenh()){
				int time=(int)(player.TimeUseItemReturn2Map-System.currentTimeMillis())/1000;
				if(time>1)
					player.sendMessage(MessageCreator.createMsgTimeCountdown("Kí ức lệnh",time, -1, Char.ID_TIME_KY_UC_LENH,1,672));
			}
			if(player.idThucAn>0&&System.currentTimeMillis()-player.timeUseThucAn<0){
				int time=(int)(player.timeUseThucAn-System.currentTimeMillis())/1000;
				ItemTemplate it=All_ITEM_TEMPLATE.get(player.idThucAn);
				player.sendMessage(MessageCreator.createMsgTimeCountdown(it.name,time, -1, Char.ID_TIME_THUC_AN,1,-1));
			}
			if(player.getTimeInNguHanhSon()>0){
				player.sendInfoTimeCountDown("NHS", Char.ID_TIME_NGU_HANH_SON, player.getTimeInNguHanhSon()/1000, 1, -1);
			}
			if(player.haveClanSkill()){
				player.sendTimeClanSkill();
			}
			player.isLogin=false;
//			player.doSendHuyEff(EffectManager.ID_EFF_BAN_HANG);
			/*if(player.allItem[Char.PLACE_WEARING][Char.POS_PET]!=null){
				Char.doUseLongDen(player, player.allItem[Char.PLACE_WEARING][Char.POS_PET]);
			}
			if(player.allItem[Char.PLACE_WEARING][Char.POS_PET]!=null){
				Char.doUsePet(player, player.allItem[Char.PLACE_WEARING][Char.POS_PET]);
			}*/
			if(player.idDanhHieu>-1||player.danhhieuCT>-1){
				/*EffectManager eff = new EffectManager();
				eff.id = player.idDanhHieu;
				eff.timeExist = System.currentTimeMillis()+Char.timeExistEffLongDen;//timeExistEffectLongDen.get((short)it.getIdTemplate());
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = player.id;
				eff.x = player.x;
				eff.y = player.y;
				eff.cat = player.cat;
				eff.idEff = -1;
				player.doAddEffect(eff, 0, 0);
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
				player.sendToNearPlayer(m);*/
				player.doSetDanhHieu2Client(true);
//				if(!player.isAdmin&&player.idDanhHieu>-1)
//				sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(player.charname+" [Huyền thoại] vừa đăng nhập vào game"));
			}
			player.doSendEffPetItem();
			if(player.pointPk>0){
				player.pk=6;
				player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
				player.sendToNearPlayer(MessageCreator.createMsgChangeTypePk(player));
			}
			// add qua 20/10 cho char nu
			if(player.gender==Char.GENDER_NU&&player.receiveGift2010==0&&Char.getDayOpen(0).equals("2017-10-20")){
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_VANG));
				if(player.addItem(it)){
					player.receiveGift2010=1;
					Database.instance.saveOrtherLog("", player.charname, "nhan qua 20/10", "qua2010");
					player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn nhận được quà 20/10 là 1 Rương Vàng. Chúc bạn ngày 20/10 luôn vui vẻ, mạnh khoẻ và hạnh phúc."));
					player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
				}
			}
			if(player.firstNapMoney==0){
				String kq=Database.instance.getFirstNap(player);
				if(!kq.equals("")){
					player.sendMessage(MessageCreator.createServerNotifyWhite(kq));
					player.firstNapMoney=1;
					Database.instance.saveAllLog("", player.getName(), kq, "firstx2");
					player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
					Database.instance.saveChar(player, false);
//					Logdata.allCharsave.add(player);
				}
			}
			player.doReceiveGiftLogin();
			player.doAddEffectPhapBao();
			player.checkMonsterVantieuLogin();
			if(player.timeDuoiMa > 0){
				player.sendInfoTimeCountDown("Đuổi ma", Char.ID_CD_DUOI_MA,player.timeDuoiMa*60, 1, -1);
			}
			if(player.allItem[Char.PLACE_WEARING][Char.POS_LB_HO_VE]!=null){
				player.doUseLbHoVe(player.allItem[Char.PLACE_WEARING][Char.POS_LB_HO_VE]);
			}
		}
		if(player.lvDetail.lv < 20){
			player.sendInfoTimeCountDown("Trang bị thêm kiến thức hành tẩu giang hồ ở mục hướng dẫn tại Bia Ghi Nhớ", Char.ID_TIME_NOTIFY_HD,1, 1, -1);
		}
		player.sendMessage(Char.writeActorPos(player, player));
		player.sendToNearPlayer(Char.writeActorPos(player, player));// gui thong bao
//		player.sendCharEff2AllMap();
		player.checkInitCapCha();
		if(player.getSession()!=null&&!player.getSession().isIphone()&&!player.getSession().isVersion291()){
			player.sendMessage(MessageCreator.createServerAlertMessage("Đã có bản 2.9.1. Sửa lỗi văng ứng dụng. Bạn có muốn cập nhật không?", "http://5ltb.com/"));
			player.getSession().version="2.9.1";
		}
		if(player.getSession()!=null&&(player.getSession().isAndroid()||player.getSession().isAndroidStore())&&!player.getSession().isVersion292()){
			player.sendMessage(MessageCreator.createServerAlertMessage("Đã có bản 2.9.2. Sửa lỗi văng ứng dụng và lỗi loạn map. Bạn có muốn cập nhật không?", "http://5ltb.com/"));
			player.getSession().version="2.9.2";
		}
		/*else{
			if(!player.getSession().isVersion255()&&!player.getSession().isIphone()){
				player.sendMessage(MessageCreator.createServerAlertMessage("Đã có bản 2.5.5. Sữa lỗi. Ra mắt thú cưỡi. Bạn có muốn cập nhật không?", "http://5ltb.com/"));
				player.getSession().version="2.5.5";
			}
		}*/
		/*if(!player.getSession().isVersion241()&&(player.getSession().isAndroid()||player.getSession().isAndroidStore())){
			player.sendMessage(MessageCreator.createServerAlertMessage("Đã có bản 2.4.1. Ra mắt bản HD. Chức năng Sinh tử cốc. Bản sửa lỗi. Bạn có muốn cập nhật không?", "http://5ltb.com/"));
			player.getSession().version="2.4.1";
		}*/
		player.doChangeMapOk(false);
		player.map.doSendAllChar2NewChar(player);

		
		if(player.map!=null){// dang dien ra dau truong
			try {
				CharDauTruongTuDo c=CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.get(player.charDBID);
				if(c!=null&&player.map.isMapDauTruongTuDo()&&isStartDauTruongTuDo()){
					/*if(c==null){
						c=new CharDauTruongTuDo();
						c.charDbid=player.charDBID;
						CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.put(player.charDBID, c);
						Database.instance.saveOrtherLog("", player.charname, "tham gia dau truong tu do", "thamgiadt");
					}*/
					if(!c.isIndautruong){
						c.isIndautruong=true;
						SkillTemplate.sendSkillTemplate(player);// gui cap nhat skill ve
					}
					c.timeChuyenMap=System.currentTimeMillis()+15000;// 15s moi duoc chuyen map
					player.sendInfoTimeCountDown("DTF", Char.ID_TIME_DAU_TRUONG_TU_DO, getTimeDauTruongTuDo()/1000, 1, 672);
					player.sendInfoTimeCountDown("Chuyển map sau:", Char.ID_TIME_CHUYEN_MAP,15, 1, -1);
					player.sendInfoDauTruongTuDo();
				}else if(c!=null){
					if(c.isIndautruong){
						c.isIndautruong=false;	
						SkillTemplate.sendSkillTemplate(player);// gui cap nhat skill ve
					}
				}
			} catch (Exception e) {
			}
		}
		
		player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
		player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		if(MapMineral.startChienTruongBang&&player.teamCT>-1){
			player.sendInfoChienTruong(-1);
		}
		if (player.map.isMapMineral() && MapMineral.isChienTruongDienRa) {
			// checkDanhHieuClan();
			CharChientruong cct = ChienTruongBang.hMemberCT.get(player.userID);
			if(cct!=null){
				cct.timeBattu=System.currentTimeMillis()+5000;
			}
		}
		if(player.getClan()!=null)
			player.getClan().sendTimeChiemKhu(player);
		}catch(Exception e){
			e.printStackTrace();
		}
		if(player.getSession()!=null&&EventNoel.isEventNoel()&&!player.getSession().isJ2ME()){
			player.sendMessage(MessageCreator.createMsgWeather(2, 99,20000));
		}
		player.sendTimeTienDanTet();
		player.sendTimeCayNeu();
		player.sendInfoUyThac();
		if(isMapTranhDoatLanhTho()&&TranhDoatLanhTho.isTimeTranhDoatLanhTho()&&LongTru!=null){
			if(LongTru.getTeamCT()>-1){
				Clan c = Clan.ALL_CLAN.get((int)LongTru.getTeamCT());
				if(c!=null){
					int idcd = Char.ID_CHIEM_KHU_4X;
					String text = "Bang chiếm khu 4x:";
					if(isMap5x()){
						idcd = Char.ID_CHIEM_KHU_5X;
						text = "Bang chiếm khu 5x:";
					}
					if(isMap6x()){
						idcd = Char.ID_CHIEM_KHU_6X;
						text = "Bang chiếm khu 6x:";
					}
					if(isMap7x()){
						idcd = Char.ID_CHIEM_KHU_7X;
						text = "Bang chiếm khu 7x:";
					}
					if(isMap8x()){
						idcd = Char.ID_CHIEM_KHU_8X;
						text = "Bang chiếm khu 8x:";
					}
					player.sendMessage(MessageCreator.createMsgTimeCountdown(text+c.alias_name,0, -1,idcd,0,-1));
				}
				MonsterTemplate tp = LongTru.getMonsterTemplate();
				Message m=new Message(CMD_SERVER.MONSTER_TEMPLATE);
				try {
					m.dos.writeShort(1);
					m.dos.writeUTF(tp.name);
					m.dos.writeShort(tp.id);
					m.dos.writeShort(tp.idImg);
					m.dos.writeByte(tp.typeMove);
					m.dos.writeShort(tp.idEff);
					m.dos.writeByte(tp.idShadow);
					m.dos.writeByte(Boss.bossIDTemplate.length);
				} catch (Exception e) {
				}
				player.sendMessage(m);
			}
		}
	}
	public void doSelect_ClanIcon(Char p, Message m){
		short idIcon = -1;
		try {
			idIcon = m.dis.readShort();
		} catch (IOException e) {
		}
		if(idIcon > -1){
			IconClan icon = allIconClan.get(idIcon);
			if(p.getLuong() < icon.price){
				p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY+" Để sử dụng biểu tượng này"));
				return;
			}
			p.idIconClan = idIcon;
			p.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_THU_THANH, 0,  new String[]{Text.CLAN_NAME,Text.INIT_CLAN_NAME}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, Text.CREATE_CLAN, Text.CREATE_CLAN, Text.WARNING_CREATE_CLAN));
		}
	}		
	public boolean DoCreateClan(Char p, String clanname,String initClanname,int idIcon) {
			Clan newClan = new Clan(clanname, initClanname, p.charname,idIcon);
			int clanid = Database.instance.AddNew_Clan(newClan, p);
			if (clanid > 0) {
//				p.luong -= PRICE_CREATE_CLAN;
				p.subLuong(PRICE_CREATE_CLAN);
				p.idClan = newClan.clan_id = clanid;
				p.chucvu_clan = Clan.BANG_CHU;
				newClan.clan_member.put(p.charDBID, p.charDBID);
				newClan.v_clan_member.add(p.charDBID);
				newClan.clan_dateCreate=Char.getDayTime(0);
						
				Clan.ALL_CLAN.put(newClan.clan_id, newClan);
				Clan.V_ALL_CLAN.add(newClan);
				Clan.V_ALL_CLAN_RICH.add(newClan);
				MapBangHoi m=(MapBangHoi)RealController.mapList.get(ID_MAP_LANH_DIA_BANG);
				m.createNewRegion(newClan.clan_id);
				p.sendMessage(MessageCreator.DeleteItem(null, p));
				Database.instance.saveAllLog("", p.getName(), p.getName()+"lap bang hoi "+p.tempClanname+" - "+p.tempInitClanname, "createClan");
				return true;
			}else {
				p.sendMessage(MessageCreator.createServerAlertMessage("Tên bang hoặc tên viết tắt đã tồn tại", ""));
			}
			return false;
	}
	public void deletePotionAndItemOnGround() {
		long now = System.currentTimeMillis();
		for (int i = 0; i < allItemDrop.length; i++) {
			try{
				if(allItemDrop[i]!=null){
					if(allItemDrop[i].isBoss()){
						if((now-allItemDrop[i].time_drop)>15000){
							allItemDrop[i].belong=-1;
						}else if(now-allItemDrop[i].time_drop>60000){
							allItemDrop[i]=null;
						}
					}else{
						if((now-allItemDrop[i].time_drop)>60000)
							allItemDrop[i]=null;
					}
				}
			}catch (Exception e) {
			}
		}
	}
	public boolean addItemDrop(Item item, Actor charkill){
		/*if(charkill!=null&&charkill.isCharBot())
			return false;*/
		long now = System.currentTimeMillis();
		for(int i=0;i<allItemDrop.length;i++){
			if(allItemDrop[i]==null){
				item.id=(short)i;
				allItemDrop[i]=item;
				allItemDrop[i].time_drop=System.currentTimeMillis();
				return true;
			}else {// kiem tra neu la item da het han thi huy
				if((now-allItemDrop[i].time_drop)>60000){
					allItemDrop[i]=null;
					item.id=(short)i;
					allItemDrop[i]=item;
					allItemDrop[i].time_drop=System.currentTimeMillis();
					return true;
				}
				
			}
		}
		return false;
	}
	public Item getItemDrop(int id){
		long now = System.currentTimeMillis();
		if((now-allItemDrop[id].time_drop)>60000){
			allItemDrop[id]=null;
		}
		return allItemDrop[id];
	}
	public void addPlayerMessage(Char p, Message message) {
		if(p.region<ALL_REGION.size())
			ALL_REGION.get(p.region).addPlayerMessage(p, message);
	}
	public int getMaxUserRegion(){
		if(isMapDauTruongTuDo())
			return 10;
		if(isMapHaiQua())
			return 40;
		return MAX_PLAYER_IN_REGION;//20
	}
	public static Vector<String> getMapTruRong(int idMap){
		Vector<String>mapname=new Vector<String>();
		try {
			if(posTruBien[idMap]!=null&&posTruBien[idMap].length>0){
				for(int i=4;i<posTruBien[idMap].length;i++){
					mapname.add(RealController.NAME_MAP[posTruBien[idMap][i]]);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mapname;
	}
	public static int hSize=8;// 1/2 kich thuoc tile 16 cu
	static int[][]pos_area={
		{12,11},//0
		{5,42,6,5},//1
		{7,42,35,8},//2
		{18,38,29,10},//3
		{14,7},//4
		{5,7,27,44,43,18},//5
		{43,16},//6
		{40,48,23,7},//7
		{13,8,9,40},//8
		{60,8,6,37,55,29},// 9
		
		{42,36,15,4},//10
		{9,43,17,8},//11
		{4,7,31,16,38,56},//12
		{39,10,47,42},//13
		{8,29,18,5},//14
		{17,7,45,43},//15
		{38,11,8,6,17,38},//16
		{9,21,70,6},//17
		{25,5,15,41},//18
		{21,7,9,38},//19
		{18,41,14,4},//20
		{35,10},//21
		{8,11,40,35},//22
		{10,12,30,43},//23
		{13,4,60,12},//24
		{18,8,32,57},//25
		{},//26
		{},//27
		{},//28
		{5,5,14,40},//29
		{44,36,42,6},//30
		{},//31
		{53,28,14,5},//32
		{26,9,3,44},//33
		{57,22 , 28,6},//34
		{12,32 , 32,16 , 79,11},//35
		{6,37 , 25,10 , 71,6},//36
		{61,25 , 18,9},//37
		{7,6 , 63,19},//38
		{},//39
		{},//40
		{8,59},//41
		{},//42
		{},//43
		{17,15},//44
		{12,18},//45
		{},//46
		{},//47
		{},//48
		{45,25 , 12,39},//49
		{14,13},//50
		{},//51
		{},//52
		{},//53
		{},//54
		{},//55
		{14,30},//56
		{27,34 , 63,24},//57
		{17,31 , 77,38},//58
		{17,38 , 48,41},//59
		{14,37 , 76,36 , 68,10},//60
		{},//61
		{},//62
		{},//63
		{},//64
		{},//65
		{},//66
		{8,11},//67
		{16,45, 20,10},//68
		{42,26},//69
		{4,14},//70
		{6,34},//71
		{14,5},//72
		{42,8},//73
		{34,40 , 53,6},//74
		{23,45 , 36,5},//75
		{17,32 , 14,4},//76
		{8,29},//77
		{26,35 , 43,15},//78
		{10,8 , 35,8},//79
		{12,36 , 43,4},//80
		{3,43 , 35,5},//81
		{10,31 , 42,10},//82
		{45,11 , 14,6},//83
		{12,20},// 84
		{},// 85
		{11,28},// 86
		{11,28},// 87
		
		{29,7,9,47},//88
		{11,41,34,33},//89
		{6,34},//90
		{18,8},//91
		{42,8},//92
		{},//93
		{6,43,24,8},//94
		{21,13,19,39},//95
		{6,6,15,42},//96
		{13,26,46,45},//97
		{38,41},//98
		{11,33},//99
		{20,5,19,40},//100
		{32,6,28,53},//101
		{13,5,5,43},//102
		{31,4},//103
		{27,7},//104
		{21,12,23,32},//105	
		{},//106
		{},//107
		{40,49},//108
		{},//109
		{4,13},//110 thuong hoi
		{},
		{},
		{},
		{},
		{},
		{},
		{},
		{},
		{},
		{},
		{}// 121
	};
	static int[][]posTruBien={// 0-1 vi tri dat, 2-3 vi tri xuat hien, danh sach cac map co the den
			{17*Map.size+18,16*Map.size+21 ,19,21 ,9,37,38,56,57,58,84},//0
			{},//1
			{},//2
			{},//3
			{},//4
			{36*Map.size+3,22*Map.size+21 ,37,29 ,9,25,56,57,58,110},//5
			{},//6
			{},//7
			{},//8
			{20*Map.size+19,46*Map.size+21 ,17,43 ,0,5},// 9
			
			{},//10
			{},//11
			{},//12
			{},//13
			{},//14
			{},//15
			{},//16
			{},//17
			{},//18
			{},//19
			{},//20
			{},//21
			{},//22
			{},//23
			{10*Map.size+19,21+40*Map.size ,15,36 ,37,38},//24
			{41*Map.size+3,32*Map.size+36 ,37,35 ,5,57,37,49},//25
			{},//26
			{41*Map.size,22*Map.size,46,21,0},//27
			{},//28
			{},//29
			{},//30
			{},//31
			{},//32
			{},//33
			{/*13*16,37*16+8 ,16,35 ,5,9*/},//34
			{/*52*16,31*16+8 ,59,33 ,5,9*/},//35
			{/*10*16,32*16+8 ,18,30 ,5,25*/},//36
			{73*Map.size+2,29*Map.size+21 ,72,24 ,0,24,25,38,56,57,58},//37
			{17*Map.size+3,35*Map.size+20 , 23,32 ,0,24,37,56,57,58},//38
			{},//39
			{},//40
			{},//41
			{},//42
			{},//43
			{},//44
			{},//45
			{},//46
			{},//47
			{},//48
			{28*Map.size+3,42*Map.size+4, 30,37, 25,81},//49
			{46*Map.size+3,28*Map.size+4, 21,33, 0},//50
			{},//51
			{},//52
			{},//53
			{},//54
			{},//55
			{13*Map.size+3,37*Map.size+20 ,16,35 ,0,5,9,37,38,57,58},//56
			{10*Map.size+3,32*Map.size+20, 15,30, 0,5,9,37,38,56,58},//57
			{52*Map.size-13,31*Map.size+20, 58,32, 0,5,25,37,38,56,57},//58
			{},//59
			{},//60
			{},//61
			{},//62
			{},//63
			{},//64
			{5*Map.size+2,6*Map.size+4,46,21,0},//65
			{},//66
			{},//67
			{/*24*16,46*16,24,42,0*/},//68
			{},//69
			{},//70
			{},//71
			{},//72
			{},//73
//			{24*16,46*16,24,42,0,69,70,71,72,73},//68
//			{51*16,29*16,54,29,68},//69
//			{11*16,5*16,11,7,68},//70
//			{4*16,26*16,3,28,68},//71
//			{43*16,8*16,43,8,68},//72
//			{37*16,7*16,37,9,68},//73
			{},//74
			{},//75
			{15*Map.size+2,23*Map.size+4,19,20,81},//76
			{},//77
			{},//78
			{},//79
			{},//80
			{6*Map.size+2,41*Map.size+5,11,38,49,76},//81
			{},//82
			{},//83
			{25*Map.size+2,25*Map.size+4, 22,33, 0},//84
			{},// 85
			{19*Map.size,21*Map.size,10,40,5},//86
			{19*Map.size,21*Map.size,10,40,5},//87
			{},//88
			{5*Map.size+2,39*Map.size+5, 2,38 ,100,102},//89
			{},//90
			{},//91
			{},//92
			{},//93
			{},//94
			{},//95
			{},//96
			{},//97
			{11*Map.size+2,42*Map.size+4, 16,42, 100},//98
			{},//99
			{26*Map.size+2,44*Map.size+4, 21,44, 98,89},//100
			{},//101
			{36*Map.size+2,16*Map.size+4,39,20, 89},//102
			{},//103
			{},//104
			{},//105
			{},//106
			{},//107
			{41*Map.size,22*Map.size,46,21,0},//108 tang kiem son trang, danh boss
			{},//109
			{-100,-100, 60,21},//110
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{}// 121
	};
	public static int[]getIdNpcQuest(Char player,int idNpc){
		NpcInfo npc=RequestNPCInfoHandler.getNpcInMap(player.map.mapId,player.idMainQuest);
		if(npc!=null){
			for(int i=0;i<npc.stName.length;i++){
				if(idNpc==npc.idNpc[i]){
					return new int[]{npc.x[i],npc.y[i]};
				}
			}
		}
		return new int[]{0,0};
	}
//	nội dung của nó tạm thời sẽ là : tên, idNpc, x,y, id_hinh_ve,so_luong_frame
	public void senddynamic_NPC(Char player)
	{
		if(player.haveChucNu() && player.mapID == player.chucnu.idMap && player.region == player.chucnu.idRegion){
			player.sendMessage(MessageCreator.createDynamicNPC(player.chucnu));
		}
		if(EventNoel.onggianoel!=null && player.mapID == EventNoel.onggianoel.idMap && player.region == EventNoel.onggianoel.idRegion){
			player.sendMessage(MessageCreator.createDynamicNPC(EventNoel.onggianoel));
		}
		NpcInfo npc=RequestNPCInfoHandler.getNpcInMap(player.map.mapId,player.idMainQuest);
	
		if(npc!=null){
			player.sendMessage(MessageCreator.createDynamicNPC(npc));
			
			/*for(int i=0;i<npc.stName.length;i++){
				if(npc.idNpc[i]==37&&player.idMainQuest<7){
					
				}else{
					player.sendMessage(MessageCreator.createDynamicNPC(npc.stName[i],(short) npc.idNpc[i],
							(short)npc.x[i],(short)npc.y[i],(short)npc.xblock[i], (short)npc.yblock[i],(byte)npc.wblock[i],(byte)npc.hblock[i],(short)npc.idImage[i], npc.stTalk[i], npc.stButton[i], npc.idIconImage[i],npc.typeFocus[i]));
				}
			}*/
		}
		if(mapId==1&&player.idMainQuest==6&&player.mainQuest.state_quest==NewCharQuest.UN_RECEIVE){
//			System.out.println("senddynamic_NPC: gui npc ve client");
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[37],(short)37,
					(short)(42*size),(short)(32*size),(short)0, (short)0,(byte)0,(byte)0,(short)37, RequestNPCInfoHandler.getNpcTalk(37)/*Text.NPC_TRUONG_LANG_TALK*/,Text.NPC_GIAO_TIEP, 37,0));
		}
		if(posTruBien[player.mapID].length>0){
//			System.out.println("gui add npc: "+RequestNPCInfoHandler.NAME_NPC[53]);
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[53],(short)53,
					(short)(posTruBien[player.mapID][0]),(short)(posTruBien[player.mapID][1]),(short)0, (short)0,(byte)0,(byte)0,(short)53, "","", 53,0));
		}
		if(pos_area[mapIDLoadMap].length>0){
			short idnpckhu[]={RequestNPCInfoHandler.NPC_KHU0,RequestNPCInfoHandler.NPC_KHU1,RequestNPCInfoHandler.NPC_KHU2,RequestNPCInfoHandler.NPC_KHU3,RequestNPCInfoHandler.NPC_KHU4,RequestNPCInfoHandler.NPC_KHU4,RequestNPCInfoHandler.NPC_KHU4};
			for(int i=0;i<pos_area[mapIDLoadMap].length;i+=2){
				player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[54],idnpckhu[i],
						(short)(pos_area[mapIDLoadMap][i]*size),(short)(pos_area[mapIDLoadMap][i+1]*size),(short)0, (short)0,(byte)0,(byte)0,(short)54, "","", 0,0));
			}
		}
		if(mapId == ID_MAP_BANG){
			if(player.getClan()!=null){
				short idNpc = RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_1;
				if(player.getClan().MOC_THIEN_DINH >= 30)
					idNpc = RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_3;
				else if(player.getClan().MOC_THIEN_DINH >= 15)
					idNpc = RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_2;
				player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
						(short)(20*size),(short)(24*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
			}
		}
		if(mapId==11){
			short idNpc = RequestNPCInfoHandler.NPC_AN_TROM;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(38*size),(short)(12*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		if(mapId==ID_MAP_THUONG_HOI){
			short idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(7*size),(short)(41*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
			
			idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(22*size),(short)(44*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
			
			idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_XA;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(37*size),(short)(43*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
			
			idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_GAN;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(54*size),(short)(44*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		if(mapId==7){// doi tieu ca nhan
			short idNpc = RequestNPCInfoHandler.NPC_LONG_MON_DICH_TRAM;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(13*size),(short)(40*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		if(mapId==17){// 17 , doi tieu bang hoi
			short idNpc = RequestNPCInfoHandler.NPC_LONG_MON_DICH_TRAM;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(50*size),(short)(14*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		// npc van tieu tai cac map mon phai
		if(mapId==57){// 57, hau son tlv, thuong nhan phuong bac
			short idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(62*size),(short)(16*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		if(mapId==56){// 56, hau son tlt, thuong nhan nam duong
			short idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(46*size),(short)(13*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		if(mapId==59){// 59 hoa long bang, thuong nhan dong doanh
			short idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_XA;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(45*size),(short)(19*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		if(mapId==60){// 60, ma chu coc, thuong nhan tay vuc
			short idNpc = RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_GAN;
			player.sendMessage(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],idNpc,
					(short)(7*size),(short)(39*size),(short)0, (short)0,(byte)0,(byte)0,idNpc, RequestNPCInfoHandler.getNpcTalk(idNpc),"", idNpc,0));
		}
		
	}
	public static int[]getXyNpcMapThuongHoi(int idNpc){
		if(idNpc==RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN){
			return new int[]{46*Map.size,13*Map.size};
		}else if(idNpc==RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA){
			return new int[]{62*Map.size,16*Map.size};
		}else if(idNpc==RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_GAN){
			return new int[]{7*Map.size,39*Map.size};
		}else if(idNpc==RequestNPCInfoHandler.NPC_THUONG_NHAN_THAN_BI_BANG_XA){
			return new int[]{45*Map.size,19*Map.size};
		}
		return new int[]{0,0};
	}
	public void loadMonster(int idRegion, int maxHp, int nhit) {
		
	}
	public void removeMonsterNgoc(LiveActor ms){
		try {
			for(int i=0;i<allMonsterNgoc.size();i++){
				Monster m=allMonsterNgoc.get(i);
				if(m!=null&&m.id==ms.id&&m.map.equals(ms.map)){
					allMonsterNgoc.remove(i);
					return;
				}
			}
			
		} catch (Exception e) {
		}
	}
	public static void removeMonsterThungGo(LiveActor ms){
		try {
			for(int i=0;i<allMonsterThungGo.size();i++){
				Monster m=allMonsterThungGo.get(i);
				if(m!=null&&m.id==ms.id&&m.map.equals(ms.map)){
					allMonsterThungGo.remove(i);
					if(allMonsterThungGo.size()==0){
						timeCreateThungGo=System.currentTimeMillis()+60*60000;
//						System.out.println("set lai tiem xuat hient thung go");
					}
					return;
				}
			}
			
		} catch (Exception e) {
		}
	}
	public static Vector<Monster>allMonsterNgoc=new Vector<Monster>();
	public static Vector<Monster>allMonsterThungGo=new Vector<Monster>();
//	public static Hashtable<Short, Monster>allMonsterNgoc=new Hashtable<Short, Monster>();
	// tao ra vien kim cuong tai region cua map
	public void dropNgocRuongMaQuai(int idtemplateMons){
		if(ALL_REGION.size()>0){
			try {
				Region rg=ALL_REGION.get(0);
				Monster ms=(Monster)rg.getMonster((short)(Map.r.nextInt(rg.monsters.size()-10)));
				MonsterTemplate moTemplate =  monsterTemplates.get(idtemplateMons);
				Monster msNgoc=new MonsterNgocRuongMaQuai(this,moTemplate, ms.default_x, ms.default_y);
				System.out.println("");
				System.out.println(mapId+" vi tri tao ngoc: "+(ms.default_x/size)+" , "+(ms.default_y/size));
				msNgoc.setMaxHp(100);
				msNgoc.x=ms.default_x;
				msNgoc.y=ms.default_y;
				msNgoc.region=rg.idRegion;
				msNgoc.id=(short)rg.monsters.size();
				rg.addMonster(msNgoc.id, msNgoc);
				allMonsterNgoc.add(msNgoc);
			} catch (Exception e) {
				e.printStackTrace();
				System.out.println("MAP ID LOI: "+mapId+" "+nameMap);
			}
		}
	}
	public static long timeCreateThungGo=0;
	public static void initThungGo(){
		if(isOpenEventDapThung()&&RealController.mapList.size()>0){
			Vector<Map>allmap=(Vector<Map>)RealController.all_map_train.clone();
			int size=allmap.size();
			for(int i=0;i<size;i++){
				Map map=allmap.remove(Map.r.nextInt(allmap.size()));
				int id[]={MonsterTemplate.ID_THUNG_GO};
				int idNgoc=id[Map.r.nextInt(id.length)];
				map.doCreateThungGo(idNgoc);
			}
			System.out.println("tong so thung go dc tao la: "+size);
			timeCreateThungGo=0;
		}
	}
	public String getInfoRebornThungGo(){
		if(isOpenEventDapThung()){
			if(allMonsterThungGo.size()==0){
				if(timeCreateThungGo>0){
					long time =(timeCreateThungGo-System.currentTimeMillis())/1000;
					if(time>0)
						return "Thùng gỗ sẽ xuất hiện sau "+time+"s";
					else {
//						System.out.println("tao thung go cho nay ne");
						initThungGo();
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite("Thùng gỗ đã xuất hiện."));
					}
				}
			}else
				return "Hãy nhanh chân tìm và đập hết các thùng gỗ đang nằm rải rác trên các khu vực";
		}
		return "";
	}
	public void doCreateThungGo(int idtemplateMons){
		if(ALL_REGION.size()>0){
			try {
				Region rg=ALL_REGION.get(0);
				Monster ms=(Monster)rg.getMonster((short)(Map.r.nextInt(rg.monsters.size()-10)));
				if(ms.level<80){
					MonsterTemplate moTemplate =  monsterTemplates.get(idtemplateMons);
					Monster msNgoc=new ThungGo(this,moTemplate, ms.default_x, ms.default_y);
					System.out.println("");
					System.out.println(mapId+" vi tri tao thung: "+(ms.default_x/size)+" , "+(ms.default_y/size)+" >> level: "+ms.level);
					if(TeamServer.isServerLocal())
						msNgoc.setMaxHp(10);
					else
						msNgoc.setMaxHp(100);
					msNgoc.x=ms.default_x;
					msNgoc.y=ms.default_y;
					msNgoc.region=rg.idRegion;
					msNgoc.id=(short)rg.monsters.size();
					rg.addMonster(msNgoc.id, msNgoc);
					allMonsterThungGo.add(msNgoc);
				}
			} catch (Exception e) {
				e.printStackTrace();
				System.out.println("MAP ID LOI: "+mapId+" "+nameMap);
			}
		}
	}
	public void doInitMonsterRuongMaQuai(){
		if(/*idMap==34&&*/isOpenEventRuongMaQuai()&&mons_ruong_ma_quai==null){// truc lam tu thi tha ruuong ma quai vao
//			System.out.println("du dieu kien tao ruong ma quai");
			MonsterTemplate moTemplate =  monsterTemplates.get(MonsterTemplate.ID_RUONG_MA_QUAI);
			Monster mons = new RuongMaQuai(this,moTemplate,39*size,18*size);
			mons.level = moTemplate.lv;
			mons.setMaxHp(moTemplate.maxhp/*MonsterTemplate.HP_TEMP[mons.level]*/);
			mons.setMaxHp(4000);
			mons.id = 0;
			mons.region=0;
			ALL_REGION.get(0).speciaRegion=true;
			ALL_REGION.get(0).addMonster(mons.id, mons);
			mons_ruong_ma_quai=mons;
		}
	}
	public void loadMonster(int idRegion){
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream("data/mapserver/m"+mapIDLoadMap);
			DataInputStream dis = new DataInputStream(fis);
			//short nMonster = dis.readShort();
			dis.readUnsignedByte();
			dis.readUnsignedByte();
			int idTile=dis.readUnsignedByte();
			int levelMonter = 0;
			int idmons=0;
			boolean stop=false;
			for (int i = 0; i < h; i++){
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if(idtemplateMons!=255){
						// tao monster tai vi tri xj yi
						idtemplateMons--;
						Monster mons = null;
						MonsterTemplate moTemplate =  monsterTemplates.get(idtemplateMons);
						mons = new Monster(this,moTemplate,j*size,i*size);
						mons.level = moTemplate.lv;
						mons.setMaxHp(moTemplate.maxhp/*MonsterTemplate.HP_TEMP[mons.level]*/);
						if(isMapTu()){
							mons.setMaxHp(1000);
						}
						mons.id = (short)idmons;
						mons.region=idRegion;
						ALL_REGION.get(idRegion).addMonster(mons.id, mons);
						idmons++;
					}
				}
			}
			try {
				fis.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
			try {
				dis.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
		}catch (Exception e) {
		}finally{
			
		}
		
		try {// do du lieu danh sach quai vat cho nay
			/*FileInputStream fis = new FileInputStream("map/ms"+mapIDLoadMap);
			DataInputStream dis = new DataInputStream(fis);
			short nMonster = dis.readShort();
			for(int i=0;i<nMonster;i++){
				int idTemplate = dis.readShort();
				//int index=dis.readShort();
				short x = dis.readShort();
				short y = dis.readShort();
				
				Monster mons = null;
				MonsterTemplate moTemplate =  monsterTemplates.get(idTemplate);
				switch (moTemplate.typeMons) {
				case MonsterTemplate.NORMAL:
					mons = new Monster(this,moTemplate,x*24,y*24);
					break;
				case MonsterTemplate.BOSS:
					mons = new Boss(this, moTemplate,x*24,y*24);
					break;
				default:
					break;
				}
				mons.level = moTemplate.level;
				mons.id=(short)i;
				mons.region=idRegion;
				ALL_REGION.get(idRegion).addMonster(mons.id, mons);
				mons.loadsubBoss();
			}
			dis.close();
			fis.close();
			dis=null;
			fis=null;*/
		} catch (Exception e) {
		} 
	}
	public static int ID_MAP_TU=66;
	public static int ID_MAP_PK=109;
	public static Hashtable<Short,byte[]>idMapSend2Client=new Hashtable<Short,  byte[]>();
	static{
		try {
			short id[]={0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38/*,39,40*/,41,42,43,44,45,46,47,48,49,50,51,52,53,54,55,56,57,58,59,60,61,65,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114,115,116,117,118,119,120,121};
			for(short i=0;i<id.length;i++){
				try{
					FileInputStream fis = null;
					DataInputStream dis=null;
					fis=new FileInputStream("data/mapclient/m"+id[i]);
					dis=new DataInputStream(fis);
					byte[] byteMap=new byte[dis.available()];
					dis.read(byteMap, 0, byteMap.length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					idMapSend2Client.put(id[i],byteMap);
				}catch (Exception e) {
					e.printStackTrace();
					System.err.println(e.toString()+" LOAI EXPTION MESSAGE");
				}
				
			}
		} catch (Exception e) {
		}
	}
	public int mapIDLoadMap=0;
	public static final byte LOW_LAYER_REGION = 0;
	public static final byte MED_PLAYER_REGION = 1;
	public static final byte HIGH_PLAYER_REGION = 2;
	static long DELAY_UPDATE_MAP = 500;
	public static int MAX_PLAYER_IN_REGION = 20;
	public static int MIN_REGION = 6;
	public Vector<Region>ALL_REGION = new Vector<Region>();
	short ID_REGION=10;
	private int createNewRegion(){
		ID_REGION=(short)ALL_REGION.size();
		Region rg=new Region(this,ID_REGION);
		ALL_REGION.add(rg);
		loadMonster(rg.idRegion);
		return rg.idRegion;
	}
	public boolean fullRegion(){
//		for (Region region : ALL_REGION) {
		for(int i=0;i<ALL_REGION.size();i++){
			Region region=ALL_REGION.get(i);
			if(region.getStateRegion()==LOW_LAYER_REGION||region.speciaRegion)
				return false;
		}
		return true;
	}
	public void removeRegion(Region rg){
		
	}
	public void removeRegion(int id){
		
	}
	public boolean CanJoinRegion(int region,Char p){
		/*if(p.idParty!=-1){
			Party pt= PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
			if(pt!=null){
				for(int i=0;i<pt.member.size();i++)
					if(pt.member.get(i).region==region)
						return true;
			}else{
				p.idParty=-1;
				Message m = new Message(CMD_SERVER.PARTY_INFO);
				try
				{
					m.dos.writeByte(PartyHandler.DEL_PARTY);//type
					p.sendMessage(m);
				}
				catch (Exception e) {
					e.printStackTrace();
				}
			}
		}*/
//		Vector<Char> ch = players.get(region);
		Region rg = ALL_REGION.get(region);
		if(rg==null){
			return false;
		}
//		return (ch!=null && ch.size()<MAX_PLAYER_IN_REGION);
		if(p.isCharHoTong()||p.isHoVe())
			return true;
		if(p.isAdmin)
			return true;
		return rg.isFull();

	}
	public Region getRegion(int idRegion){
		if(idRegion<ALL_REGION.size())
		 return ALL_REGION.get(idRegion);
		return null;
	}
	public int getRegion(Char p,int tomapid){
		/*Party pt = PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
		if(pt!=null&&!p.checkTimeInSpecialRegion()){
			Vector<Char>  memInMap = new Vector<Char>();
			for(int i=0;i<pt.member.size();i++){
				Char pi = pt.member.get(i);
				if(pi.mapID == tomapid&&pi.region!=1)
					memInMap.add(pi);
			}
			if(memInMap.size()!=0){
				int[] max = new int[memInMap.size()]; 
				int size = memInMap.size();
				for(int i=0;i<size-1;i++){
					Char pi = memInMap.get(i);
					max[i]=1;
					for(int j=i+1;j<size;j++){
						Char pj = memInMap.get(j);
						if(pj.region == pi.region)
							max[i]++;
					}
				}
				int maxregion = max[0];
				int vitri =0;
				for(int i=1;i<max.length;i++)
					if(max[i]>maxregion)
						vitri=i;
				if(ALL_REGION.get(memInMap.get(vitri).region) != null)
					return memInMap.get(vitri).region;
				return -1;
			}
		}*/
		synchronized (ALL_REGION) {
			if(p.monsterVanTieu!=null||p.isCuop()||p.isThuongNhan()){
				if(ALL_REGION.size()>=6){
					Region region=ALL_REGION.get(Region.ID_REGION_VAN_TIEU);
					if(region.isRegionVantieu)
						return region.idRegion;
				}
			}
			for (Region region : ALL_REGION) {
				//Khi dang chien thi ko dua vao khu dang co mo
				if(CanJoinRegion(region.idRegion,p)){
					if(p.monsterVanTieu!=null&&region.isRegionVantieu/*region.idRegion==Region.ID_REGION_VAN_TIEU*/){
						return region.idRegion;
					}else
					if(region.getStateRegion()<Map.HIGH_PLAYER_REGION){
						if(ALL_REGION.size()>MIN_REGION && region.idRegion<ALL_REGION.size()-1){// regeion cuoi cung
							Region rg = ALL_REGION.get(ALL_REGION.size()-1);
							if(rg.timeOut()){// huy region
								ALL_REGION.remove(ALL_REGION.size()-1);//
								ID_REGION--;
							}
						}
						return region.idRegion;
					}
				}
			}
			// tao ra region moi cho na
			return createNewRegion();
		}
	/*	for (Region region : ALL_REGION) {
			//Khi dang chien thi ko dua vao khu dang co mo
			if(!Mine.isShield()&&region.haveMine)
				continue;
			if(CanJoinRegion(region.idRegion,p)){
				if(p.idParty!=-1||region.getStateRegion()<Map.HIGH_PLAYER_REGION){
					return region.idRegion;
				}
			}
		}
		// tao ra region moi cho na
		return createNewRegion();*/
	}
	public boolean playerJoin(Char player,int region) {

		if(fullRegion()){
			createNewRegion();
		}
		if(region>=ALL_REGION.size())
			region=-1;
		
		if(region==-1){	
			region = getRegion(player,mapId);
		}
		else if(!CanJoinRegion(region,player)){
			return false;
		}
		Region toregion = ALL_REGION.get(region);
		if(player.map!=null){				
			player.map.playerExit(player);
		}
		player.region = region;
		player.map = this;
		player.mapID=this.mapId;
		toregion.playerJoin(player);
		return true;
	
	}
	public void move2Map(Char player, int x,int y, int mapID,int idRegion){
		try {
			/*Region rg=player.map.getRegion(player.region);
			if(rg==null)
				return;
			CharChangeMap c=new CharChangeMap();
			c.player=player;
			c.x=x;
			c.y=y;
			c.mapID=mapID;
			c.idRegion=idRegion;
			player.changeMapOk=false;
			player.nearChars.removeAllElements();
			player.nearMons.removeAllElements();
			rg.allCharChange.add(c);*/
			if(getRegion(player.region).getTime2VeLang() > 0){
				return;
			}
			player.checkChangeMapMonsterQuest();
			Map toMap = RealController.mapList.get(mapID);
//			System.out.println(player.charname+ " VAO MAP "+mapID+" >> "+toMap);
			player.changeMapOk=false;
			if(toMap!=null){
				toMap.playerJoin(player,idRegion);
			}else{
				Map offlineMap = RealController.mapList.get(-1);
				offlineMap.playerJoin(player,-1);
			}
			
			player.nearChars.removeAllElements();
			player.nearMons.removeAllElements();
			player.mapID = mapID;
			player.x = x * Map.size;
			player.y = y * Map.size;
			player.moved = false;
			MessageCreator.createMapMessage(player);
			player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
			player.map.senddynamic_NPC(player);
			player.sendMessage(Char.writeActorPos(player, player));
			player.doHuyBanHang();
			if(player.isUyThac){
				player.map.doChangeMapOK(player, null);
				//player.changeMapOk=true;
			}
//			if(player.tx != null){
//				sendAllPlayerInRegion(MessageCreator.createMsgActorDie(player.tx.id, Actor.CAT_MONSTER), player.region);
//				player.tx.map = toMap;
//				player.tx.region = player.region;
//				player.tx.x = player.x;
//				player.tx.y = player.y;
//			}
			/*if(!isMapMineral()){
				if(player.map.isMapMineral()){
					ChienTruongBang.addPlayerInWar(player.teamCT, 1);
				}
			}*/
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void change2Map(Char player, int x,int y, int mapID,int idRegion){
		try {
			Map toMap = RealController.mapList.get(mapID);
			player.changeMapOk=false;
			if(toMap!=null){
				toMap.playerJoin(player,idRegion);
			}else{
				Map offlineMap = RealController.mapList.get(-1);
				offlineMap.playerJoin(player,-1);
			}
			player.nearChars.removeAllElements();
			player.nearMons.removeAllElements();
			player.mapID = mapID;
			player.x = x * Map.size;
			player.y = y * Map.size;
			player.moved = false;
			MessageCreator.createMapMessage(player);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static short ID_BEGIN_NPC=10000;
	public static short ID_BEGIN_MONS=0;
	public static short ID_BEGIN_ITEM=1000;
	public static boolean checkRcvXP;
	public boolean isSpecialRegion(int id){
		Region reg=null;
		try{
			reg=ALL_REGION.get(id);
			if(reg!=null)
				return reg.speciaRegion;
		}catch (Exception e) {
		}
		return false;
	}
	public void sendAllPlayerInRegion(Message m,int region){
		try {
			Vector<Char>players=getAllPlayerInRegion(region);
			for(int i=0;i<players.size();i++){
				players.get(i).sendMessage(m);
			}
			m.cleanup();
		} catch (Exception e) {
		}
	}
	public Char getPlayerByID(short id){
		Char p=CharManager.instance.getByCharID(id);
		if(p==null)
			p=CharManager.instance.getByCharIDOut(id);
		return p;
	}
	public ItemTemplate getItemById(short id)
	{
		return All_ITEM_TEMPLATE.get(id);
	}
	public ItemTemplate getAmorShell(short id)
	{
		return All_ITEM_ARMOR_SELL.get(id);
	}
	public Vector<Char>getAllPlayerInRegion(int region){
		return ALL_REGION.get((short)region).getAllPlayer();
	}
	public Hashtable<Short,LiveActor>getAllMonsterInRegion(int region){
		return ALL_REGION.get((short)region).getAllMons();
	}
	public void removePLayer(Char player){
		if(player.region<ALL_REGION.size())
			ALL_REGION.get((short)player.region).removePlayer(player);
	}
	public void playerExit(Char p) {
		// alert to near players
		Message m = new Message(CMD_SERVER.PLAYER_OUT);
		try {
			m.dos.writeShort(p.id);
		} catch (IOException e) {
		}
		// thong bao cho party la user out
		int kk=1;
		if(kk!=-1){
		try {
			removePLayer(p);
			p.sendPlayerExit(m);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("LOI REMOVE PLAYER KHOI MAP : "+p.region+ " map "+ p.map.mapId);
		}
		}
	}
	public static String getNumberFromString(String info){
		String result="";
		for(int i=0;i<info.length();i++){
			if(info.charAt(i)>='0'&&info.charAt(i)<='9'||info.charAt(i)=='-')
				result+=info.charAt(i);
		}
		return result;
	}
	public LiveActor getMonster(short id,int region) {
		if(region<ALL_REGION.size()&&region>-1){
			return ALL_REGION.get((short)region).getMonster(id);
		}
		return null;
	}
	public static boolean inRangeActor(LiveActor p1,LiveActor p2){
		return (Math.abs(p1.x-p2.x)<240&&Math.abs(p1.y-p2.y)<240);
	}
	public static boolean inRangeActor(LiveActor p1,LiveActor p2,int distance){
		return (Math.abs(p1.x-p2.x)<=distance&&Math.abs(p1.y-p2.y)<=distance);
	}
	public static boolean inRangeActor(LiveActor p1,int x,int y,int distance){
		return (Math.abs(p1.x-x)<=distance&&Math.abs(p1.y-y)<=distance);
	}
	public static boolean inRangeActor(Actor p1,Actor p2,int distance){
		return (Math.abs(p1.x-p2.x)<=distance&&Math.abs(p1.y-p2.y)<=distance);
	}
	public static int getDistanceActor(int x1,int y1,int x2,int y2){
		return Math.abs(x1-x2)+Math.abs(y1-y2);
	}
	public static int limitLv=95,limitLvItem=80;
	
	public static void addXPForChar(Char pin, long dxp,boolean isKillMons) throws IOException {
		try {
			synchronized (pin.lvDetail) {
				if(pin.cat != Actor.CAT_PLAYER)
					return;
				if(pin.hp<=0)
					return;
				Char p = ((Char)pin);
				if(p.hOptions.get(NameOptionItem.KHONG_NHAN_EXP)!=null){
//					System.out.println("khong cho nhan exp cho nay");
					return;
				}
				dxp = p.expReceive(dxp,isKillMons);
				/*if(p.hOptions.get(NameOptionItem.ADD_EXP) != null){
					dxp += dxp*p.hOptions.get(NameOptionItem.ADD_EXP).getValue()/Char.PC_DIV;
				}*/
				if(p.isUyThac)
					p.expReceiveUyThac+=dxp;
				int currentLevel = p.lvDetail.lv;
				long currentXP = p.lvDetail.getExp();
				
				if(dxp==0)
					dxp=1;
				long moreXP=0;
				
//				add exp bonus for char under 60
				String pcExpFly=p.lvDetail.getPcByHit(dxp,p);
				currentXP += dxp+moreXP;
				p.lvDetail.setExp(currentXP,dxp);
				int newlevel = p.lvDetail.lv;
				
				if(newlevel>=limitLv&&!p.isAdmin&&limitLv>-1){
					long[]data=LevelDetail.getArrXpFromLevel(limitLv-1);
					currentXP=data[0]+data[1]-1;
					p.lvDetail.setExp(currentXP,dxp);
					newlevel = p.lvDetail.lv;
				}
				if (newlevel>= currentLevel + 1) {
					/*if(newlevel>39){
						TopInfo.AddCharHash(p.getName().toLowerCase(),p.charDBID ,p.charClass,(byte)p.headStyle,(byte)p.headStyle,(byte)p.eye);
					}*/
					Char.levelUpNotify(p);
					p.lastLV=(short)p.lvDetail.lv;
					/*p.addSubQuest();
					p.setMonterClanQuestNewLevel();
					p.genMonterDailyQuest(true);
					p.sendInfoQuest();*/
					Message m = new Message(CMD_SERVER.LEVEL_UP);
					m.dos.writeShort(p.id);
					m.dos.writeByte(p.lvDetail.lv);
					p.hp=p.maxhp;
					p.setMp(p.getMaxMp());
					//
					p.sendMessage(m);
					p.sendToNearPlayer(m);
					m.cleanup();
					p.suc_manh+=(1*(newlevel-currentLevel));
					p.linh_khi+=(1*(newlevel-currentLevel));
					p.sinh_khi+=(1*(newlevel-currentLevel));
					p.than_phap+=(1*(newlevel-currentLevel));
					
					p.base_point+=(5*(newlevel-currentLevel));
					p.skillPoint+=(1*(newlevel-currentLevel));
					
					p.calculateAttrib(false);
					p.hp=p.maxhp;
					p.setMp(p.getMaxMp());
					p.checkFinishQuest(0, false, 0,false,false,false);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendInfoQuest();
					p.doAddCharThachDauThangHang();
					if(p.lvDetail.lv==35||p.lvDetail.lv==55||p.lvDetail.lv==75){
						p.sendMessage(MessageCreator
								.createServerNotifyWhite("Hãy nhanh chân đến Tiền Thiên Phú để nhận quà."));
					}
					/*if(newlevel>=10&&(p.userID>=1000000000)){
						p.sendMessage(MessageCreator.createServerAlertMessage(Text.PROMT_CONFIRM_ACOUNT, ""));
					}*/
				}
//				p.dataRam.mainxp = p.lvDetail.getExp();
//				p.dataRam.lastlevel = (short) p.lvDetail.lv;
				
				
				Message m = MessageCreator.createXPMessage(p, dxp,pcExpFly);
				p.sendMessage(m);
//				p.sendMessageAllParty(m);
				m.cleanup();
			}
		} catch (Exception e) {
		}
	}
	
	public static void addXPForCharNoItem(Char pin, long dxp,boolean isKillMons) throws IOException {
		try {
			synchronized (pin.lvDetail) {
				if(pin.cat != Actor.CAT_PLAYER)
					return;
				if(pin.hp<=0)
					return;
				
				Char p = ((Char)pin);
				int currentLevel = p.lvDetail.lv;
				long currentXP = p.lvDetail.getExp();
				if(dxp==0)
					dxp=1;
				if(p.hOptions.get(NameOptionItem.KHONG_NHAN_EXP)!=null){
					return;
				}
				String pcExpFly=p.lvDetail.getPcByHit(dxp,p);
				currentXP += dxp;
				p.lvDetail.setExp(currentXP,dxp);
				int newlevel = p.lvDetail.lv;
				
				if(newlevel>=limitLv&&!p.isAdmin&&limitLv>-1){
					long[]data=LevelDetail.getArrXpFromLevel(limitLv-1);
					currentXP=data[0]+data[1]-1;
					p.lvDetail.setExp(currentXP,dxp);
					newlevel = p.lvDetail.lv;
				}
				if (newlevel>= currentLevel + 1) {
					Char.levelUpNotify(p);
					p.lastLV=(short)p.lvDetail.lv;
					Message m = new Message(CMD_SERVER.LEVEL_UP);
					m.dos.writeShort(p.id);
					m.dos.writeByte(p.lvDetail.lv);
					p.hp=p.maxhp;
					p.setMp(p.getMaxMp());
					p.sendMessage(m);
					p.sendToNearPlayer(m);
					m.cleanup();
					p.suc_manh+=(1*(newlevel-currentLevel));
					p.linh_khi+=(1*(newlevel-currentLevel));
					p.sinh_khi+=(1*(newlevel-currentLevel));
					p.than_phap+=(1*(newlevel-currentLevel));
					p.base_point+=(5*(newlevel-currentLevel));
					p.skillPoint+=(1*(newlevel-currentLevel));
					p.calculateAttrib(false);
					p.hp=p.maxhp;
					p.setMp(p.getMaxMp());
					p.checkFinishQuest(0, false, 0,false,false,false);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendInfoQuest();
					p.doAddCharThachDauThangHang();
					if(p.lvDetail.lv==35||p.lvDetail.lv==55||p.lvDetail.lv==75){
						p.sendMessage(MessageCreator
								.createServerNotifyWhite("Hãy nhanh chân đến Tiền Thiên Phú để nhận quà."));
					}
				}
				Message m = MessageCreator.createXPMessage(p, dxp,pcExpFly);
				p.sendMessage(m);
				m.cleanup();
			}
		} catch (Exception e) {
		}
	}

	public void doAttackPlayer(Char p,Message msg){
		try {
			byte size=msg.dis.readByte();
			int skill=msg.dis.readByte();
			SkillTemplate sk=SkillTemplate.getSkill(skill, p.classID);
			if(sk==null||!sk.isSkillAttack())
				return;
			if(p.getMp()<sk.getMpLost(p.getLevelSkill(skill)/*skill[skill]*/)){
				return;
			}
			if(System.currentTimeMillis()-p.lastTimeSkillPresent<0){
//				System.out.println("khong cho danh 1");
				return;
			}
			if(!p.canUseSkill(skill)){
//				System.out.println("khong cho danh 2");
				return;
			}
			if(p.map.isMapHaiQua())
				if(p.getClan() == null)
					return;
			
//			if(skill>0)
			p.setHienHinh();
			p.lastTimeSkillPresent=System.currentTimeMillis()+Char.TIME_DELAY_PRESENT_SKILL[p.classID];
			p.lastTimeAtack=System.currentTimeMillis();
			Vector<LiveActor>alltarget=new Vector<LiveActor>();
			Vector<Integer>allDamTarget=new Vector<Integer>();
//			Vector<LiveActor> petTarget = new Vector<LiveActor>();
//			Vector<Integer> petDam = new Vector<Integer>();
			int backDam=0;
			Vector<Char>allPlayerDie=new Vector<Char>();
			Char charBackDame = null;
			boolean haveSatLuc=p.checkAtkSatLuc();
			for(int i=0;i<size;i++){
				short id=msg.dis.readShort();
				Char target=getPlayerByID(id);
				
				if(target==null){
					if(id<USERID_CHARHOTONG)
						target=ALL_CHAR_BOT.get(id);
					else target=Char.H_MONSTER_HO_TONG.get(id);
					if(target==null){
//						System.out.println("khong cho danh 3");
						continue;
					}
					
				}
				if(!target.map.equals(p.map)||target.id==p.id||target.hp<=0){
//					System.out.println("khong cho danh 4");
					continue;
				}
				if(!p.canAttackPlayer(target)){
//					System.out.println("map khong cho danh 5");
					continue;
				}
				if(p.isTimeBaoHo(target)){
//					System.out.println("khong cho danh 6");
					continue;
				}
				if(!p.inRangeSkill(skill, target)){
//					System.out.println("khong cho danh 7");
					continue;
				}
				if(p.map.isMapMineral()&&!MapMineral.isChienTruongDienRa){// ko cho phep danh nhau khi dang trong ngu hanh son
					if(p.isKiller()){
						if(!target.isKiller()){
//							System.out.println("khong cho danh 8");
							continue;
						}
					}
				}
				byte idEff=0;
				int dam=p.attackDam(target, skill, idEff);
				int damSatLuc=0;
				if(haveSatLuc)	
					damSatLuc=p.getDamSatLuc(target);
				boolean isCrit=p.havecrit(target);
				if(isCrit){
					long pcCrit=p.getCritical(target);
					dam+=dam*pcCrit/Char.PC_DIV;
					p.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.CRIT,"",EffectManager.ID_TEXT_CHIMANG));
				}
				dam += p.BonusSpecialHit(dam, target);
				dam += p.Skill5X(dam,target);
				if(target.haveBackDam()){
					long pc=target.getBackDam();
					backDam+=(int)(dam*pc/Char.PC_DIV);
					if(p.getPcGiamStPhanDon()>0){
						backDam -= backDam*p.getPcGiamStPhanDon()/Char.PC_DIV;
					}
					long pcBaoHo=p.getPcBaoHo();
					if(pcBaoHo>0){
						backDam-=(backDam*pcBaoHo/Char.PC_DIV);
					}
					int mpchuyen=p.getMpChuyenHoaFromDam(backDam);
					backDam-=mpchuyen;
					p.subMp(mpchuyen);
					
					charBackDame = target;
				}
				dam -= target.subAttacked(dam,p);
				dam+=damSatLuc;
				if(dam > target.getHp())
					if(p.isKiller()&&!isMapCantReturn()&&target.affectByCayNeu()&&!target.isKiller())
						dam = target.getHp()-1;
				alltarget.add(target);
				allDamTarget.add(dam);
				target.hp-=dam;
				if(dam>0&&target.isBaoTieuBang()&&p.isCuop()){// la cuop va muc tieu danh dang tham gia bao tieu bang
					Clan cl=target.getClan();
					if(cl!=null){
						MonsterVantieu mons=(MonsterVantieu)Char.H_MONSTER_VAN_TIEU.get(cl.idMonsTerVanTieu);
						if(mons!=null)
						cl.charCuoptieu.put(p.charDBID, p.charname);
					}
				}
//				System.out.println("DAM CUOI DANH NE: "+dam);
//				System.out.println("MAU CON LAI: "+target.hp+" >> "+target.getMaxHp()+" >> "+dam);
				if(target.hp<=0){
//					target.onDie(target, 0);
					allPlayerDie.add(target);
					if(p.isKiller()){
						p.checkfinishQuestKillPlayer(target);
					}
					//add emoji
					if(getRegion(p.region).sendEmojiDie()){
						short idEmoji[] = {103,106};
						EffectManager emoji = new EffectManager();
						emoji.id = idEmoji[r.nextInt(idEmoji.length)];
						emoji.timeExist = System.currentTimeMillis()+ 3000;
						emoji.type = EffectManager.TYPE_AT_ACTOR;
						emoji.idActor = p.id;
						emoji.x = p.x;
						emoji.y = p.y;
						emoji.cat = p.cat;
						emoji.paintTop=1;
						Message mm = MessageCreator.createMsgDynamicNewEffect(emoji.id, emoji.getTimeExist(), emoji.type, emoji.idActor, emoji.x, emoji.y, emoji.cat, emoji.paintTop);
						p.sendMessage(mm);
						p.sendToNearPlayer(mm);
					}
				}else {
					p.checkEffectAttack(target, SkillTemplate.getSkill(skill, p.classID),dam);
					if(p.isKiller()&&!target.isKiller()&&p.pointPk==0&&!p.map.isMapDauTruongTuDo()){
						p.pointPk+=50;
						ItemOption option=p.hOptions.get(NameOptionItem.POINT_PK);
						option.setValue(p.pointPk);
						p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					}
				}
			}
			if(p.checkThienNgoaiLuuTinh()){
				p.doThienNgoaiLuuTinh();
			}
			p.subHit();
			p.subMp(sk.getMpLost(p.getLevelSkill(skill)/*skill[skill]*/));
			p.setCoolDown(skill);
			p.skill5X = false;
			p.subHitSkill5X(sk);
			if(p.getMp()<0)
				p.setMp(0);
			Message m = new Message(CMD_SERVER.PLAYER_ATTACK_PLAYER);
			m.dos.writeShort(p.id); // A
			m.dos.writeByte(skill); // skill id
			m.dos.writeByte(alltarget.size());
			for(int i=0;i<alltarget.size();i++){
				m.dos.writeShort(alltarget.get(i).id); //
				m.dos.writeInt(allDamTarget.get(i)); // HP mat di
				m.dos.writeInt(alltarget.get(i).hp); // HP con lai	
				alltarget.get(i).setThucDay();
				try{
					alltarget.get(i).doPhanKich((Char)alltarget.get(i), p);
				}catch(Exception e){
				}
			}
//			////hp voi mp thang danh
			m.dos.writeInt(p.hp);
			m.dos.writeInt(p.getMp());
			byte ideff=0;
			try {
				ideff=msg.dis.readByte();
			} catch (Exception e) {
			}
			m.dos.writeByte(ideff);// ideff
			p.sendMessage(m);
			p.sendToNearPlayer(m);
			if(backDam>0){
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, backDam, 0,NameOptionItem.COLOR_TEXT_FLY_YELLOW,Text.PHAN_DON,"",EffectManager.ID_TEXT_PHAN_DON));
				p.hp-=backDam;
				if(p.hp<=0){
					p.hp=0;
					p.onDie(p, 0,charBackDame);
					p.sendMenuDie("map doattack player giet");
				}
			}
			for(int i=0;i<allPlayerDie.size();i++){
				allPlayerDie.get(i).onDie(allPlayerDie.get(i), 100,p);
				allPlayerDie.get(i).sendMenuDie("map doattack player giet 2");
			}
			if(p.havePetAttack()){
				Item it = (Item) p.allItem[Char.PLACE_WEARING][Char.POS_PET];
				it.pet.petAttack(alltarget, p, it);
			}
//			if(petTarget.size() > 0){
//				p.sendMessage(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, 0, 200));
//				p.sendToNearPlayer(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, 0, 200));
//			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			p.lastTimeSkillPresent=System.currentTimeMillis()+Char.TIME_DELAY_PRESENT_SKILL[p.classID];
		}
	}
	public static int CalCulatorExpParty(Char p,int exp){
		Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
		int expparty=exp;
		if(pt!=null)
		{
			expparty+=expparty*pt.getPcUpExp()/100;
		}
		return expparty;
	}
	public static boolean adminCheckDanhQuai=false;
	public void doAttackMonster(Char p,Message msg){
		try {
//			System.out.println(p.charname+ "chaun bi danh quai");
			if(p.hp<=0){
//				System.out.println("ko cho danh dau ham 1");
				return;
			}
			if(p.map.isMapHaiQua())
				if(p.getClan() == null)
					return;
			DataInputStream dis = msg.dis;
			byte size=dis.readByte();// so luong doi tuong bi danh
			byte idskill=dis.readByte();
			if(p.hp<=0){
				System.out.println("ko cho danh dau ham");
				return;
			}
			if(p.capcha!=null){
				String pos=idskill+"";
				String c=p.capcha.capcha.text.charAt(p.capcha.capcha.stConfirm.length())+"";
				if(pos.equals(c)){
					p.capcha.capcha.stConfirm+=idskill;
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					if(p.capcha.capcha.stConfirm.equals(p.capcha.capcha.text)){
						// quai capcha chet
						p.killGhost();
//						p.capcha.onDie(p, 1000);
					}
				}else{
					p.countconfirmCapcha++;
					if(p.countconfirmCapcha>=3){
						p.reNewCapCha();
						p.countconfirmCapcha=0;
						p.hp=0;
						p.actorDie();
					}
				}
//				System.out.println("ko dc danh vi co capcha trong doattackmonster ");
				return;
			}
			SkillTemplate sk=SkillTemplate.getSkill(idskill, p.classID);
			if(sk==null||!sk.isSkillAttack()){
//				System.out.println("khong phai skill attack");
				return;
			}
			if(!p.canUseSkill(idskill)){
//				System.out.println("KO THE DUNG SKILL");
				return;
			}
			if(p.getMp()<sk.getMpLost(p.getLevelSkill(idskill)/*skill[idskill]*/)){
//				System.out.println("KHONG DU MANA");
				return;
			}
			if(System.currentTimeMillis()-p.lastTimeSkillPresent<-100&&!p.isCharBot()/*&&idskill>0*/){
				if(adminCheckDanhQuai){
					System.out.println(p.getName()+"_"+p.classID+" : chua du thoi gian cho trinh dien skill"+(System.currentTimeMillis()-p.lastTimeSkillPresent));
				}
//				System.out.println(" ko danh dc ne");
				return;
			}
//			if(idskill>0)
			p.setHienHinh();
			p.lastTimeSkillPresent=System.currentTimeMillis()+Char.TIME_DELAY_PRESENT_SKILL_MONSTER[p.classID];
			p.lastTimeAtack=System.currentTimeMillis();
			Vector<LiveActor>alltarget=new Vector<LiveActor>();
			Vector<Integer>allDam=new Vector<Integer>();
			LiveActor fmonster=null;
			int totalexp=0;
			int backdam=0;
//			Vector<LiveActor>PetTarget = new Vector<LiveActor>();
//			Vector<Integer>PetDam = new Vector<Integer>();
			Vector<LiveActor>monsdie=new Vector<LiveActor>();
//			System.out.println("SO MUC TIEU BI DANH: "+size);
			int nTarget=sk.getTotalTarget(p, p.getLevelSkill(idskill)/*skill[idskill]*/);
			if(nTarget<size)
				size=(byte)nTarget;
			LiveActor actorBackDam = null;
			boolean haveSatLuc=p.checkAtkSatLuc();
			Hashtable<Short, Short>allidMonster=new Hashtable<Short, Short>();
			for(int i=0;i<size;i++){
				short id=dis.readShort();
				if(allidMonster.get(id)!=null){
					continue;
				}
				LiveActor mt=getMonster(id, p.region);
				if(id>=1100&&id<=20000){// id ngua van tieu
					if(p.region==Region.ID_REGION_VAN_TIEU){
						mt=Char.H_MONSTER_VAN_TIEU.get(id);
					}
				}
				if(id>=500&&id<1100){
					mt = Char.H_CHAR_THU_VE.get(id);
				}
				if (mt == null || mt.isDead||mt.hp<=0){
//					size--;
					if(mt!=null)
						mt.onDie(p,-1,p);
					else{// gui msg huy doi tuong
						if(id!=ID_REAL_PET){
							sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id,Actor.CAT_MONSTER), p.region);
						}
					}
//					System.out.println("KO CHO DNAH");
					continue;
				}
				if(mt.isRuongMaQuai()&&(p.getWeaponThoiTrang()==null||p.getWeaponThoiTrang()!=null&&!p.getWeaponThoiTrang().isBanCoPhu())){
					continue;
				}
				if(mt.isThungGo()&&(p.getWeaponThoiTrang()==null||p.getWeaponThoiTrang()!=null&&!p.getWeaponThoiTrang().isNguTinhBua())){
					continue;
				}
				if(mt.isBatTu()){
					continue;
				}
				if(mt.isMonsterVantieu()&&isMapLang()){
					continue;	
				}
				if(!p.canFight(mt)){
//					System.out.println("khong the tan cong ngua van tieu");
					continue;
				}
				//else System.out.println("cho phep danh "+mt.getName());
					
				if(mt.doSkillBoss1()|| mt.doSkillBoss2())
					return;
				if(!p.inRangeSkill(idskill, mt)){
//					System.out.println("NGOAI RANKGE");
					if(mt.getTarget()==null)
						mt.setTarget(p);
					continue;
				}
				if(mt.isNgocRuongMaQuai()){
					continue;
				}
//				if(!p.inRangeSkill(idskill, mt)){
//					continue;
//				}
				allidMonster.put(id, id);
				int idEffect=0;
				int damage = p.attackDam(mt,idskill,idEffect);
				if(mt.countMonsterMinion()>0){
					damage=0;
				}
				int damSatLuc=0;
				if(haveSatLuc)
					damSatLuc=p.getDamSatLuc(mt);
				if(mt.isRuongMaQuai()){
					damage=1;
				}
				if(damage<=0){// danh ko vao or doi tuong ne dc
					p.sendMessage(MessageCreator.createMsgUpdateMpHp(mt, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackmonster1",EffectManager.ID_TEXT_NE));
//					p.sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(mt, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS);
//					System.out.println("KO CHO DANH "+p.charname);
					continue;
				}
				boolean isCrit=p.havecrit(mt);
				if(isCrit){
					long pcCrit=p.getCritical(mt);
					long dameCrit = damage*pcCrit/Char.PC_DIV;
					if(dameCrit<=0)dameCrit=1;
					if(mt.isRuongMaQuai()&&dameCrit>1){
						dameCrit=1;
					}
					if(mt.isBoss()&& mt.getHitDie() > 0){
						if(mt.countMonsterMinion()<=0){
							int nhit=(int)(dameCrit*(long)mt.getMaxHitDie()/mt.getMaxHp());
							if(nhit>100)
								nhit=100;
							int hit = nhit;//(int) (100*pcCrit/Char.PC_DIV);
							mt.subHitDie(hit,"iscrit doattackmonster map");
						}else{
							dameCrit=0;
						}
					}
					damage+=dameCrit;
					p.sendMessage(MessageCreator.createMsgUpdateMpHp(mt, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.CRIT,"map doattackmonster2",EffectManager.ID_TEXT_CHIMANG));
				}
				int dambonus=p.BonusSpecialHit(damage,mt);
				if(mt.isRuongMaQuai()&&dambonus>1){
					dambonus=1;	
				}
				damage += dambonus;
				
//				int dm=damage;
				int dam5x=p.Skill5X(damage,mt);
				if(mt.isRuongMaQuai()&&dam5x>1){
					dam5x=1;	
				}
				damage += dam5x;
//				if(p.isAdmin)
//				System.out.println("DAM "+dm+" >> "+damage);
				if(mt.haveBackDam()){
					long pc=mt.getBackDam();
					int pchange=mt.getChangeStPhanDon(p);
					pc+=pchange;
					backdam+=(int)(damage*pc/Char.PC_DIV);
					long pcBaoHo=p.getPcBaoHo();
					if(pcBaoHo>0){
						backdam-=(backdam*pcBaoHo/Char.PC_DIV);
					}
					actorBackDam = mt;
				}
//				Cout.println("doAttackMonster map: "+damage);
				/*if(fmonster!=null&&inran){
					
				}*/
				if(p.maxdam){
					damage=100000000;
				}
				if(damage>0&&mt.isMonsterVantieu()&&p.isCuop()){// la cuop va muc tieu danh dang tham gia bao tieu bang
					Clan cl=mt.getClan();
					if(cl!=null){
						cl.charCuoptieu.put(p.charDBID, p.charname);
					}
				}
				mt.bossDropItem(p);
				mt.BossDropItemPerHPlost(p);
				mt.BossTeleport();
				totalexp+=mt.getXpReceive(damage, p.lvDetail.lv, p);
//				System.out.println("EXP NHAN DC: "+totalexp);
				damage+=damSatLuc;
				if(mt.isBoss()){
					synchronized (mt) {
						if(mt.getHitDie() > 0){
							if(damage >= mt.hp){
								int delta = (((damage / mt.hp)*100)/10)*1000;
								long p2=0;
								if(p.map.isMapMineral()
										&& p.map.ChienTruongDangDienRa(p.region)){
									p2=p.dameChienTruong;
								}
								if(delta+p2>100000){
									delta=Util5L.getRandomMinMax(70, 90)*1000;
									int b=(int)(p2*(100-delta)/100);
									delta=delta+b;
								}
								
								long rateMax = Util5L.getRandomMinMax(50, 55);
								/*if(delta > 500)
									rateMax = Util5L.getRandomMinMax(80, 85);
								else if(delta > 350)
									rateMax = Util5L.getRandomMinMax(70, 80);
								else if(delta > 200)
									rateMax = Util5L.getRandomMinMax(60, 65);
								else if(delta > 150)
									rateMax = Util5L.getRandomMinMax(50, 60);*/
								rateMax=delta;
								damage = (int)(mt.hp*rateMax/100000);
							}
						}else{
							/*if(damage>mt.hp){
								long delta = ((damage / mt.hp)*100)/10;
								damage = (int)(mt.hp*delta/100);
							}	*/					
							/*if(damage < mt.hp && mt.getMaxHitDie() > 100){
								if(damage < (mt.getMaxHp()*100/mt.getMaxHitDie()))
									damage = (mt.getMaxHp()*100/mt.getMaxHitDie())*(Util5L.getRandomMinMax(100, 150)/100);
							}*/
						}
					}
				}
				mt.hp -=damage;
				if(mt.isBoss()){
					synchronized (mt) {
						if(mt.hp<=0&&mt.getHitDie() > 0){
							long hp=mt.getMaxHp();
							mt.hp=(int)(mt.getHitDie()*hp/mt.getMaxHitDie());
						}
					}
				}
				if(fmonster==null){
					fmonster=mt;
					alltarget.add(mt);
					allDam.add(damage);
					if(p.checkThienNgoaiLuuTinh()){
						p.doThienNgoaiLuuTinh();
					}
					
				}else {
					alltarget.add(mt);
					allDam.add(damage);
				}
//				System.out.println("DAM TAN CONG: "+damage);
//				size--;
				if(mt.hp<=0){
//					if(mt.isBossPhoBan()){
//						Database.instance.saveOrtherLog("", p.charname, "hp boss trước khi chết "+(mt.hp+damage)+" dame"+damage, "infobossphoban");
//					}
					monsdie.add(mt);
//					mt.onDie(p, 0);
//					System.out.println("EXP HIEN TAI:"+p.lvDetail.getExp());
					/*if(mt.isBoss()&&mt.isBossHangNgay()){
						p.checkfinishQuestKillBoss();
						Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
						if(pt!=null){
							p.checkFinishQuestKillBossParty(pt);
						}
					}*/
				}else{
					p.checkEffectAttack(mt, SkillTemplate.getSkill(idskill, p.classID),damage);
					// goi pet tan cong cho nay
				}
				//if(!mt.isActive())
				if(mt.getTarget()==null)
					mt.setTarget(p);
			}
			if(p.havePetAttack()){
				Item it = (Item) p.allItem[Char.PLACE_WEARING][Char.POS_PET];
				it.pet.petAttack(alltarget, p, it);
			}
			p.subX3exp();
			p.subHit();
			p.setCoolDown(idskill);
			p.subMp(sk.getMpLost(p.getLevelSkill(idskill)/*skill[idskill]*/));
			p.skill5X = false;
			p.subHitSkill5X(sk);	
			if(p.getMp()<0)
				p.setMp(0);
			Message m = new Message(CMD_SERVER.PLAYER_ATTACK_MONSTER);
			m.dos.writeShort(p.id); // A
			m.dos.writeByte(idskill); // skill id
			m.dos.writeByte(alltarget.size());
			for(int i=0;i<alltarget.size();i++){
				m.dos.writeShort(alltarget.get(i).id); //
				m.dos.writeInt(allDam.get(i)); // HP mat di
				m.dos.writeInt(alltarget.get(i).hp); // HP con lai
			}
			m.dos.writeInt(p.getMp());
			byte ideff=0;
			try {
				ideff=msg.dis.readByte();
			} catch (Exception e) {
			}
			m.dos.writeByte(ideff);// ideff
			p.sendMessage(m);
			p.sendToNearPlayer(m);
			
			p.doAddExp2CharNear(totalexp);
			
			totalexp=CalCulatorExpParty(p, totalexp);
			addXPForChar(p, totalexp,true);
			p.doAddExpParty(totalexp);
			if(backdam>0){
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, backdam, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.PHAN_DON,"",EffectManager.ID_TEXT_PHAN_DON));
				p.hp-=backdam;
				if(p.hp<=0){
					p.hp=0;
					p.onDie(p, 0,actorBackDam);
				}
//				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, backdam, 0,NameOptionItem.COLOR_ITEM_YELLOW,""));
			}
			for(int i=0;i<monsdie.size();i++){
				monsdie.get(i).onDie(p, 1,p);
				p.doAddPointHoatDong(monsdie.get(i).getPointHoatDong(p));
			}
			if(monsdie.size()>0)
				Database.instance.updatePointChar(p.charDBID, "pointhoatdong",p.point_hoat_dong);
//			if(PetTarget.size() > 0){
//				p.sendMessage(MessageCreator.createMsgPetAttack(PetTarget, PetDam, p.id, 0, 200));
//				p.sendToNearPlayer(MessageCreator.createMsgPetAttack(PetTarget, PetDam, p.id, 0,200));
//			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			p.lastTimeSkillPresent=System.currentTimeMillis()+Char.TIME_DELAY_PRESENT_SKILL_MONSTER[p.classID];
		}
	}
	public static int abs(int x) {
		return x > 0 ? x : -x;
	}
	public static short ID_REAL_CON_MA=1500;
	public static short ID_REAL_THANG_BE=501;
	public static short ID_REAL_PET = 502;
	public static boolean adminThaBoss=false;
	public void doRequestMonterInfo(Char p, Message message)
	throws IOException {
		DataInputStream dis = message.dis;
		short id =dis.readShort();
		Monster monster = (Monster)getMonster(id,p.region);
		/*if (monster == null){
			boolean die=true;
			try{
				Monster mons=MonsterVantieu.HAS_ALL_MONSTER_VANTIEU.get(id);
				if(mons!=null&&mons.id==id&&!mons.isFinish()){
					if(p.map.equals(mons.map)){
//						p.map.addMonsterDynamic(mons, p.myCountry, p.region);
						monster=mons;
						die=false;
					}
				}
				if(die){
					Message m=new Message(Client2ServerCommand.ACTOR_DIE);
					m.dos.writeShort(id);
					m.dos.writeByte(Actor.CAT_MONSTER);
					p.sendMessage(m);
				}
			}catch (Exception e) {
				e.printStackTrace();
			}
			if(die)
			return;
		}*/
		// neu khoang cach qua xa khong tra ve
//		if(!p.near(monster, 200)){
//			return;
//		}
//		System.out.println("LAY THONG TIN QUAI MAP: "+id);
		if(id==ID_REAL_CON_MA)
			monster=p.capcha;
		else
		if(id==ID_REAL_THANG_BE)
			monster=p.monsterQuest;
		if(EventNguuLangChucNu.ALL_CHUC_NU.get(id)!=null){
			monster = EventNguuLangChucNu.ALL_CHUC_NU.get(id);
		}
		if(Char.H_MONSTER_VAN_TIEU.get(id)!=null){
			monster=Char.H_MONSTER_VAN_TIEU.get(id);
		}
		if(monster!=null&&/*p.near(monster, p.rangeAddMonster[0])&&*/p.map.equals(monster.map)&&p.region==monster.region){
			Message m = new Message(CMD_SERVER.MONSTER_INFO);
			m.dos.writeShort(monster.id);
			m.dos.writeShort(monster.x);
			m.dos.writeShort(monster.y);
			m.dos.writeShort(monster.default_x);
			m.dos.writeShort(monster.default_y);
			m.dos.writeInt(monster.getHp());// sua lai client khi nhan
			m.dos.writeByte(monster.level);
			m.dos.writeByte(monster.he);
			m.dos.writeInt(monster.getMaxHp());
			m.dos.writeInt(monster.getTimeReborn());
			m.dos.writeBoolean(monster.canFocus(p));
			m.dos.writeByte(monster.getColorNameMonster());
//			if(monster.isMonsterVantieu())
//			System.out.println("co the danh hay ko: "+p.canFight(monster));
			m.dos.writeBoolean(p.canFight(monster));
			m.dos.writeByte(monster.getTypeHuong());
			m.dos.writeShort(monster.getDyPaintPk());
			m.dos.writeUTF(monster.getNameTieu());
//			m.dos.writeByte(monster.getType());
			p.sendMessage(m);
			int ideff=monster.getIDEffTinhAnh_ThuLINH_Nhom();
			if(ideff>-1){
				EffectManager eff = new EffectManager();
				eff.id = (short)ideff;
				eff.timeExist = System.currentTimeMillis()+ 32000000;
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = monster.id;
				eff.x = monster.x;
				eff.y = monster.y;
				eff.cat = monster.cat;
				eff.paintTop=1;
				
				Message mm = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				p.sendMessage(mm);
			}
//			p.sendMessage(Char.writeActorPos(p, monster));
		}
	}
	public void sendAllMonsterInfo2Char(Monster monster){
		Vector<Char>allp=monster.map.getAllPlayerInRegion(monster.region);
		for(int i=0;i<allp.size();i++){
			try {
				createMsgMonsterInfo(monster, allp.get(i));
			} catch (Exception e) {
			}
		}
	}
	public void createMsgMonsterInfo(Monster monster,Char p){
		Message m = new Message(CMD_SERVER.MONSTER_INFO);
		try {
			m.dos.writeShort(monster.id);
			m.dos.writeShort(monster.x);
			m.dos.writeShort(monster.y);
			m.dos.writeShort(monster.default_x);
			m.dos.writeShort(monster.default_y);
			m.dos.writeInt(monster.hp);// sua lai client khi nhan
			m.dos.writeByte(monster.level);
			m.dos.writeByte(monster.he);
			m.dos.writeInt(monster.getMaxHp());
			m.dos.writeInt(monster.getTimeReborn());
			m.dos.writeBoolean(monster.canFocus(p));
			m.dos.writeByte(monster.getColorNameMonster());
			m.dos.writeBoolean(p.canFight(monster));
			m.dos.writeByte(monster.getTypeHuong());
			m.dos.writeShort(monster.getDyPaintPk());
			m.dos.writeUTF(monster.getNameTieu());
			p.sendMessage(m);
			int ideff=monster.getIDEffTinhAnh_ThuLINH_Nhom();
			if(ideff>-1){
				EffectManager eff = new EffectManager();
				eff.id = (short)ideff;
				eff.timeExist = System.currentTimeMillis()+ 32000;
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = monster.id;
				eff.x = monster.x;
				eff.y = monster.y;
				eff.cat = monster.cat;
				eff.paintTop=1;
				
				Message mm = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				p.sendMessage(mm);
			}
		} catch (Exception e) {
		}
	}
	public static int getLevelItem(int levelMonster){
		  if(levelMonster<10) return 1;
		  if(levelMonster<20) return 10;
		  if(levelMonster <30) return 20;
		  if(levelMonster <40) return 30;
		  if(levelMonster <50) return 40;
		  if(levelMonster <60) return 50;
		  if(levelMonster <70) return 60;
		  if(levelMonster <80) return 70;
		  if(levelMonster <90) return 80;
		  if(levelMonster <100) return 90;
		  if(levelMonster <110) return 100;
		  if(levelMonster <120) return 110;
		  if(levelMonster <130) return 120;
		  return 120;
	}
	public static Item dropItemByColor(int lv,int classid,int cl){
		byte color = (byte)cl;
		Item gift = Map.dropItem(lv, color, classid);
		gift.colorName = color;
		if (Map.r.nextInt(100) < 30)
			gift.level += 5;
		if (Map.r.nextInt(100) < 5)
			gift.createOptionItemMax(-1);
		else
			gift.createOptionItem();
		return gift;
	}
	public static Item dropItemByClass(int levelMonster,int color,int clazz,int typeItem) {
		int lv = getLevelItem(levelMonster);
		if(lv>limitLvItem)
			lv=limitLvItem;
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		for (ItemTemplate e :All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&e.canDrop()&&!e.isItemLucBao()&&(e.charClass==clazz||e.charClass==5)&&e.type<13){
				if (e.level==lv){
					a.add(e);
				}
			}
		}
		Vector<ItemTemplate> aa = a;
		if (aa.size() == 0)
			return null;
		ItemTemplate itemTemplate = aa.get(r.nextInt(aa.size()));
		Item it = new Item(itemTemplate);
		return it;//new Item(itemTemplate, true);
	}
	public static Item dropManhAnRanDom(int type,int color,int typeAn){
		short idTemplateitem[][]={
				{ItemTemplate.MANH_AN_HV_1_WHITE,ItemTemplate.MANH_AN_HV_2_WHITE},
				{ItemTemplate.MANH_AN_TL_1_WHITE,ItemTemplate.MANH_AN_TL_2_WHITE},
				{ItemTemplate.MANH_AN_BH_1_WHITE,ItemTemplate.MANH_AN_BH_2_WHITE},
				{ItemTemplate.MANH_AN_CT_1_WHITE,ItemTemplate.MANH_AN_CT_2_WHITE}
		};
		if(type==0||type==2||type==5){// rot manh 1-2
			if(color==Item.COLOR_BLUE){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE},
						{ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE},
						{ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE},
						{ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE}
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,ItemTemplate.MANH_AN_HV_5_BLUE,ItemTemplate.MANH_AN_HV_6_BLUE},
							{ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE,ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE,ItemTemplate.MANH_AN_TL_5_BLUE,ItemTemplate.MANH_AN_TL_6_BLUE},
							{ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE,ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE,ItemTemplate.MANH_AN_BH_5_BLUE,ItemTemplate.MANH_AN_BH_6_BLUE},
							{ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE,ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE,ItemTemplate.MANH_AN_CT_5_BLUE,ItemTemplate.MANH_AN_CT_6_BLUE}
					};	
				}
			}
			if(color==Item.COLOR_YELLOW){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW},
						{ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW},
						{ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW},
						{ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW}
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW,ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW,ItemTemplate.MANH_AN_HV_5_YELLOW,ItemTemplate.MANH_AN_HV_6_YELLOW},
							{ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW,ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW,ItemTemplate.MANH_AN_TL_5_YELLOW,ItemTemplate.MANH_AN_TL_6_YELLOW},
							{ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW,ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW,ItemTemplate.MANH_AN_BH_5_YELLOW,ItemTemplate.MANH_AN_BH_6_YELLOW},
							{ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW,ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW,ItemTemplate.MANH_AN_CT_5_YELLOW,ItemTemplate.MANH_AN_CT_6_YELLOW}
					};	
				}
			}
			if(color==Item.COLOR_VIOLET){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET},
						{ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET},
						{ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET},
						{ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET}
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET,ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET,ItemTemplate.MANH_AN_HV_5_VIOLET,ItemTemplate.MANH_AN_HV_6_VIOLET},
							{ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET,ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET,ItemTemplate.MANH_AN_TL_5_VIOLET,ItemTemplate.MANH_AN_TL_6_VIOLET},
							{ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET,ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET,ItemTemplate.MANH_AN_BH_5_VIOLET,ItemTemplate.MANH_AN_BH_6_VIOLET},
							{ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET,ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET,ItemTemplate.MANH_AN_CT_5_VIOLET,ItemTemplate.MANH_AN_CT_6_VIOLET}
					};	
				}
			}
			if(color==Item.COLOR_ORANGE){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE},
						{ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE},
						{ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE},
						{ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE}
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE,ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE,ItemTemplate.MANH_AN_HV_5_OGRANGE,ItemTemplate.MANH_AN_HV_6_OGRANGE},
							{ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE,ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE,ItemTemplate.MANH_AN_TL_5_OGRANGE,ItemTemplate.MANH_AN_TL_6_OGRANGE},
							{ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,ItemTemplate.MANH_AN_BH_5_OGRANGE,ItemTemplate.MANH_AN_BH_6_OGRANGE},
							{ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE,ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE,ItemTemplate.MANH_AN_CT_5_OGRANGE,ItemTemplate.MANH_AN_CT_6_OGRANGE}
					};	
				}
			}
			
		}else if(type==1||type==3||type==4){// rot manh 3-4
			
			idTemplateitem=new short[][]{
					{ItemTemplate.MANH_AN_HV_3_WHITE,ItemTemplate.MANH_AN_HV_4_WHITE},
					{ItemTemplate.MANH_AN_TL_3_WHITE,ItemTemplate.MANH_AN_TL_4_WHITE},
					{ItemTemplate.MANH_AN_BH_3_WHITE,ItemTemplate.MANH_AN_BH_4_WHITE},
					{ItemTemplate.MANH_AN_CT_3_WHITE,ItemTemplate.MANH_AN_CT_4_WHITE},
			};
			if(color==Item.COLOR_BLUE){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE},
						{ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE},
						{ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE},
						{ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE},
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 ngu hanh son
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE,ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE,ItemTemplate.MANH_AN_HV_5_BLUE,ItemTemplate.MANH_AN_HV_6_BLUE},
							{ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE,ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE,ItemTemplate.MANH_AN_TL_5_BLUE,ItemTemplate.MANH_AN_TL_6_BLUE},
							{ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE,ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE,ItemTemplate.MANH_AN_BH_5_BLUE,ItemTemplate.MANH_AN_BH_6_BLUE},
							{ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE,ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE,ItemTemplate.MANH_AN_CT_5_BLUE,ItemTemplate.MANH_AN_CT_6_BLUE},
					};	
				}
			}
			if(color==Item.COLOR_YELLOW){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW},
						{ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW},
						{ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW},
						{ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW},
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW,ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW,ItemTemplate.MANH_AN_HV_5_YELLOW,ItemTemplate.MANH_AN_HV_6_YELLOW},
							{ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW,ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW,ItemTemplate.MANH_AN_TL_5_YELLOW,ItemTemplate.MANH_AN_TL_6_YELLOW},
							{ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW,ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW,ItemTemplate.MANH_AN_BH_5_YELLOW,ItemTemplate.MANH_AN_BH_6_YELLOW},
							{ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW,ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW,ItemTemplate.MANH_AN_CT_5_YELLOW,ItemTemplate.MANH_AN_CT_6_YELLOW},
					};	
				}
			}
			if(color==Item.COLOR_VIOLET){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET},
						{ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET},
						{ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET},
						{ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET},
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
							{ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET,ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET,ItemTemplate.MANH_AN_HV_5_VIOLET,ItemTemplate.MANH_AN_HV_6_VIOLET},
							{ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET,ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET,ItemTemplate.MANH_AN_TL_5_VIOLET,ItemTemplate.MANH_AN_TL_6_VIOLET},
							{ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET,ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET,ItemTemplate.MANH_AN_BH_5_VIOLET,ItemTemplate.MANH_AN_BH_6_VIOLET},
							{ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET,ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET,ItemTemplate.MANH_AN_CT_5_VIOLET,ItemTemplate.MANH_AN_CT_6_VIOLET},
					};	
				}
			}
			if(color==Item.COLOR_ORANGE){
				idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE},
						{ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE},
						{ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE},
						{ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE},
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[][]{
						{ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE,ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE,ItemTemplate.MANH_AN_HV_5_OGRANGE,ItemTemplate.MANH_AN_HV_6_OGRANGE},
						{ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE,ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE,ItemTemplate.MANH_AN_TL_5_OGRANGE,ItemTemplate.MANH_AN_TL_6_OGRANGE},
						{ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,ItemTemplate.MANH_AN_BH_5_OGRANGE,ItemTemplate.MANH_AN_BH_6_OGRANGE},
						{ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE,ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE,ItemTemplate.MANH_AN_CT_5_OGRANGE,ItemTemplate.MANH_AN_CT_6_OGRANGE},
					};	
				}
			}
		}
		int index=typeAn;
		Item item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index][r.nextInt(idTemplateitem[index].length)]));
		return item;
	}
	public static Item dropManhAnRanDom(int type,int color){
		
		/*short idTemplateitem[]={
				ItemTemplate.MANH_AN_HV_1_WHITE,ItemTemplate.MANH_AN_HV_2_WHITE,ItemTemplate.MANH_AN_HV_3_WHITE,ItemTemplate.MANH_AN_HV_4_WHITE,ItemTemplate.MANH_AN_HV_5_WHITE,ItemTemplate.MANH_AN_HV_6_WHITE,
				ItemTemplate.MANH_AN_TL_1_WHITE,ItemTemplate.MANH_AN_TL_2_WHITE,ItemTemplate.MANH_AN_TL_3_WHITE,ItemTemplate.MANH_AN_TL_4_WHITE,ItemTemplate.MANH_AN_TL_5_WHITE,ItemTemplate.MANH_AN_TL_6_WHITE,
				ItemTemplate.MANH_AN_BH_1_WHITE,ItemTemplate.MANH_AN_BH_2_WHITE,ItemTemplate.MANH_AN_BH_3_WHITE,ItemTemplate.MANH_AN_BH_4_WHITE,ItemTemplate.MANH_AN_BH_5_WHITE,ItemTemplate.MANH_AN_BH_6_WHITE,
				ItemTemplate.MANH_AN_CT_1_WHITE,ItemTemplate.MANH_AN_CT_2_WHITE,ItemTemplate.MANH_AN_CT_3_WHITE,ItemTemplate.MANH_AN_CT_4_WHITE,ItemTemplate.MANH_AN_CT_5_WHITE,ItemTemplate.MANH_AN_CT_6_WHITE,
			};
		
		int pc[]=new int[]{
			5000,5000,5000,50,100,300,
			1000,1000,1000,10,30,100,
			5000,5000,5000,50,100,300,
			5000,5000,5000,50,100,300,
		};*/
		short idTemplateitem[]={
				ItemTemplate.MANH_AN_HV_1_WHITE,ItemTemplate.MANH_AN_HV_2_WHITE,
				ItemTemplate.MANH_AN_TL_1_WHITE,ItemTemplate.MANH_AN_TL_2_WHITE,
				ItemTemplate.MANH_AN_BH_1_WHITE,ItemTemplate.MANH_AN_BH_2_WHITE,
				ItemTemplate.MANH_AN_CT_1_WHITE,ItemTemplate.MANH_AN_CT_2_WHITE,
		};
		if(type==0||type==2||type==5){// rot manh 1-2
			if(color==Item.COLOR_BLUE){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,
						ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE,
						ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE,
						ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,ItemTemplate.MANH_AN_HV_5_BLUE,ItemTemplate.MANH_AN_HV_6_BLUE,
							ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE,ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE,ItemTemplate.MANH_AN_TL_5_BLUE,ItemTemplate.MANH_AN_TL_6_BLUE,
							ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE,ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE,ItemTemplate.MANH_AN_BH_5_BLUE,ItemTemplate.MANH_AN_BH_6_BLUE,
							ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE,ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE,ItemTemplate.MANH_AN_CT_5_BLUE,ItemTemplate.MANH_AN_CT_6_BLUE,
					};	
				}
			}
			if(color==Item.COLOR_YELLOW){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW,
						ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW,
						ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW,
						ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW,ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW,ItemTemplate.MANH_AN_HV_5_YELLOW,ItemTemplate.MANH_AN_HV_6_YELLOW,
							ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW,ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW,ItemTemplate.MANH_AN_TL_5_YELLOW,ItemTemplate.MANH_AN_TL_6_YELLOW,
							ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW,ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW,ItemTemplate.MANH_AN_BH_5_YELLOW,ItemTemplate.MANH_AN_BH_6_YELLOW,
							ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW,ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW,ItemTemplate.MANH_AN_CT_5_YELLOW,ItemTemplate.MANH_AN_CT_6_YELLOW,
					};	
				}
			}
			if(color==Item.COLOR_VIOLET){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET,
						ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET,
						ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET,
						ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET,ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET,ItemTemplate.MANH_AN_HV_5_VIOLET,ItemTemplate.MANH_AN_HV_6_VIOLET,
							ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET,ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET,ItemTemplate.MANH_AN_TL_5_VIOLET,ItemTemplate.MANH_AN_TL_6_VIOLET,
							ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET,ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET,ItemTemplate.MANH_AN_BH_5_VIOLET,ItemTemplate.MANH_AN_BH_6_VIOLET,
							ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET,ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET,ItemTemplate.MANH_AN_CT_5_VIOLET,ItemTemplate.MANH_AN_CT_6_VIOLET,
					};	
				}
			}
			if(color==Item.COLOR_ORANGE){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE,
						ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE,
						ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,
						ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE,ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE,ItemTemplate.MANH_AN_HV_5_OGRANGE,ItemTemplate.MANH_AN_HV_6_OGRANGE,
							ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE,ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE,ItemTemplate.MANH_AN_TL_5_OGRANGE,ItemTemplate.MANH_AN_TL_6_OGRANGE,
							ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,ItemTemplate.MANH_AN_BH_5_OGRANGE,ItemTemplate.MANH_AN_BH_6_OGRANGE,
							ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE,ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE,ItemTemplate.MANH_AN_CT_5_OGRANGE,ItemTemplate.MANH_AN_CT_6_OGRANGE,
					};	
				}
			}
			
		}else if(type==1||type==3||type==4){// rot manh 3-4
			
			idTemplateitem=new short[]{
					ItemTemplate.MANH_AN_HV_3_WHITE,ItemTemplate.MANH_AN_HV_4_WHITE,
					ItemTemplate.MANH_AN_TL_3_WHITE,ItemTemplate.MANH_AN_TL_4_WHITE,
					ItemTemplate.MANH_AN_BH_3_WHITE,ItemTemplate.MANH_AN_BH_4_WHITE,
					ItemTemplate.MANH_AN_CT_3_WHITE,ItemTemplate.MANH_AN_CT_4_WHITE,
			};
			if(color==Item.COLOR_BLUE){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE,
						ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE,
						ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE,
						ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 ngu hanh son
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE,ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE,ItemTemplate.MANH_AN_HV_5_BLUE,ItemTemplate.MANH_AN_HV_6_BLUE,
							ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE,ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE,ItemTemplate.MANH_AN_TL_5_BLUE,ItemTemplate.MANH_AN_TL_6_BLUE,
							ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE,ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE,ItemTemplate.MANH_AN_BH_5_BLUE,ItemTemplate.MANH_AN_BH_6_BLUE,
							ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE,ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE,ItemTemplate.MANH_AN_CT_5_BLUE,ItemTemplate.MANH_AN_CT_6_BLUE,
					};	
				}
			}
			if(color==Item.COLOR_YELLOW){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW,
						ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW,
						ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW,
						ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW,ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW,ItemTemplate.MANH_AN_HV_5_YELLOW,ItemTemplate.MANH_AN_HV_6_YELLOW,
							ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW,ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW,ItemTemplate.MANH_AN_TL_5_YELLOW,ItemTemplate.MANH_AN_TL_6_YELLOW,
							ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW,ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW,ItemTemplate.MANH_AN_BH_5_YELLOW,ItemTemplate.MANH_AN_BH_6_YELLOW,
							ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW,ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW,ItemTemplate.MANH_AN_CT_5_YELLOW,ItemTemplate.MANH_AN_CT_6_YELLOW,
					};	
				}
			}
			if(color==Item.COLOR_VIOLET){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET,
						ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET,
						ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET,
						ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET,ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET,ItemTemplate.MANH_AN_HV_5_VIOLET,ItemTemplate.MANH_AN_HV_6_VIOLET,
							ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET,ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET,ItemTemplate.MANH_AN_TL_5_VIOLET,ItemTemplate.MANH_AN_TL_6_VIOLET,
							ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET,ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET,ItemTemplate.MANH_AN_BH_5_VIOLET,ItemTemplate.MANH_AN_BH_6_VIOLET,
							ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET,ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET,ItemTemplate.MANH_AN_CT_5_VIOLET,ItemTemplate.MANH_AN_CT_6_VIOLET,
					};	
				}
			}
			if(color==Item.COLOR_ORANGE){
				idTemplateitem=new short[]{
						ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE,
						ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE,
						ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,
						ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE,
				};
				if(type==2&&r.nextInt(100)<2){// rot manh 5-6 pho ban
					idTemplateitem=new short[]{
							ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE,ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE,ItemTemplate.MANH_AN_HV_5_OGRANGE,ItemTemplate.MANH_AN_HV_6_OGRANGE,
							ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE,ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE,ItemTemplate.MANH_AN_TL_5_OGRANGE,ItemTemplate.MANH_AN_TL_6_OGRANGE,
							ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,ItemTemplate.MANH_AN_BH_5_OGRANGE,ItemTemplate.MANH_AN_BH_6_OGRANGE,
							ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE,ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE,ItemTemplate.MANH_AN_CT_5_OGRANGE,ItemTemplate.MANH_AN_CT_6_OGRANGE,
					};	
				}
			}
		}
		int index=r.nextInt(idTemplateitem.length);
		Item item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
		return item;
		/*p.addItemInventory(item);
		gift.add(item);*/
	}
	public static ItemShop dropManhAnLatHinh(byte color){
		short idTemplateitem[]={
				ItemTemplate.MANH_AN_HV_1_WHITE,ItemTemplate.MANH_AN_HV_2_WHITE,
				ItemTemplate.MANH_AN_TL_1_WHITE,ItemTemplate.MANH_AN_TL_2_WHITE,
				ItemTemplate.MANH_AN_BH_1_WHITE,ItemTemplate.MANH_AN_BH_2_WHITE,
				ItemTemplate.MANH_AN_CT_1_WHITE,ItemTemplate.MANH_AN_CT_2_WHITE,
				ItemTemplate.MANH_AN_HV_3_WHITE,ItemTemplate.MANH_AN_HV_4_WHITE,
				ItemTemplate.MANH_AN_TL_3_WHITE,ItemTemplate.MANH_AN_TL_4_WHITE,
				ItemTemplate.MANH_AN_BH_3_WHITE,ItemTemplate.MANH_AN_BH_4_WHITE,
				ItemTemplate.MANH_AN_CT_3_WHITE,ItemTemplate.MANH_AN_CT_4_WHITE,
		};
		if(color==Item.COLOR_BLUE){
			idTemplateitem=new short[]{
					ItemTemplate.MANH_AN_HV_1_BLUE,ItemTemplate.MANH_AN_HV_2_BLUE,
					ItemTemplate.MANH_AN_TL_1_BLUE,ItemTemplate.MANH_AN_TL_2_BLUE,
					ItemTemplate.MANH_AN_BH_1_BLUE,ItemTemplate.MANH_AN_BH_2_BLUE,
					ItemTemplate.MANH_AN_CT_1_BLUE,ItemTemplate.MANH_AN_CT_2_BLUE,
					ItemTemplate.MANH_AN_HV_3_BLUE,ItemTemplate.MANH_AN_HV_4_BLUE,
					ItemTemplate.MANH_AN_TL_3_BLUE,ItemTemplate.MANH_AN_TL_4_BLUE,
					ItemTemplate.MANH_AN_BH_3_BLUE,ItemTemplate.MANH_AN_BH_4_BLUE,
					ItemTemplate.MANH_AN_CT_3_BLUE,ItemTemplate.MANH_AN_CT_4_BLUE,
			};
			
		}else if(color==Item.COLOR_YELLOW){
			idTemplateitem=new short[]{
					ItemTemplate.MANH_AN_HV_1_YELLOW,ItemTemplate.MANH_AN_HV_2_YELLOW,
					ItemTemplate.MANH_AN_TL_1_YELLOW,ItemTemplate.MANH_AN_TL_2_YELLOW,
					ItemTemplate.MANH_AN_BH_1_YELLOW,ItemTemplate.MANH_AN_BH_2_YELLOW,
					ItemTemplate.MANH_AN_CT_1_YELLOW,ItemTemplate.MANH_AN_CT_2_YELLOW,
					ItemTemplate.MANH_AN_HV_3_YELLOW,ItemTemplate.MANH_AN_HV_4_YELLOW,
					ItemTemplate.MANH_AN_TL_3_YELLOW,ItemTemplate.MANH_AN_TL_4_YELLOW,
					ItemTemplate.MANH_AN_BH_3_YELLOW,ItemTemplate.MANH_AN_BH_4_YELLOW,
					ItemTemplate.MANH_AN_CT_3_YELLOW,ItemTemplate.MANH_AN_CT_4_YELLOW,
			};
		}else if(color==Item.COLOR_VIOLET){
			idTemplateitem=new short[]{
					ItemTemplate.MANH_AN_HV_1_VIOLET,ItemTemplate.MANH_AN_HV_2_VIOLET,
					ItemTemplate.MANH_AN_TL_1_VIOLET,ItemTemplate.MANH_AN_TL_2_VIOLET,
					ItemTemplate.MANH_AN_BH_1_VIOLET,ItemTemplate.MANH_AN_BH_2_VIOLET,
					ItemTemplate.MANH_AN_CT_1_VIOLET,ItemTemplate.MANH_AN_CT_2_VIOLET,
					ItemTemplate.MANH_AN_HV_3_VIOLET,ItemTemplate.MANH_AN_HV_4_VIOLET,
					ItemTemplate.MANH_AN_TL_3_VIOLET,ItemTemplate.MANH_AN_TL_4_VIOLET,
					ItemTemplate.MANH_AN_BH_3_VIOLET,ItemTemplate.MANH_AN_BH_4_VIOLET,
					ItemTemplate.MANH_AN_CT_3_VIOLET,ItemTemplate.MANH_AN_CT_4_VIOLET,
			};
			
		}else if(color==Item.COLOR_ORANGE){
			idTemplateitem=new short[]{
					ItemTemplate.MANH_AN_HV_1_OGRANGE,ItemTemplate.MANH_AN_HV_2_OGRANGE,
					ItemTemplate.MANH_AN_TL_1_OGRANGE,ItemTemplate.MANH_AN_TL_2_OGRANGE,
					ItemTemplate.MANH_AN_BH_1_OGRANGE,ItemTemplate.MANH_AN_BH_2_OGRANGE,
					ItemTemplate.MANH_AN_CT_1_OGRANGE,ItemTemplate.MANH_AN_CT_2_OGRANGE,
					ItemTemplate.MANH_AN_HV_3_OGRANGE,ItemTemplate.MANH_AN_HV_4_OGRANGE,
					ItemTemplate.MANH_AN_TL_3_OGRANGE,ItemTemplate.MANH_AN_TL_4_OGRANGE,
					ItemTemplate.MANH_AN_BH_3_OGRANGE,ItemTemplate.MANH_AN_BH_4_OGRANGE,
					ItemTemplate.MANH_AN_CT_3_OGRANGE,ItemTemplate.MANH_AN_CT_4_OGRANGE,
			};
		}
		int index=r.nextInt(idTemplateitem.length);
		ItemShop item = new ItemShop(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
		return item;
	}
	public static long timeDropBookSkillPet=0;
	public static synchronized boolean isDropBookSkillPet(){
		if(System.currentTimeMillis() - timeDropBookSkillPet >= 0){
			setTimeDropBookSkillPet();
			return true;
		}
		return false;
	}
	public static void setTimeDropBookSkillPet(){
		int tick[]={9,7,8,7,7,8,8,8,8,9,9,7,7};
		int time=tick[Map.r.nextInt(tick.length)];
		timeDropBookSkillPet=System.currentTimeMillis()+time*60000;
	}
	public static long timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(30*60000, 90*60000);
	public static boolean isThaPet = false;
	public static synchronized boolean isPetAppear(){
		if(System.currentTimeMillis() - timePetAppear >= 0 || isThaPet){
			timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(5*60000, 15*60000);
			isThaPet = false;
			return true;
		}
		return false;
	}
	public static byte soluongPet = 15;
	public static long timeDropNglPP=0;
	public static synchronized boolean isDropNglPPNotLock(){
		if(System.currentTimeMillis() - timeDropNglPhiPhong >= 0){
			setTimeNglPP();
			return true;
		}
		return false;
	}
	public static void setTimeNglPP(){
		int tick[]={6,6,6,7,7,6,6,8,8,7,6,6,7};
		int time=tick[Map.r.nextInt(tick.length)];
		timeDropNglPP=System.currentTimeMillis()+time*60000;
	}
	public static synchronized boolean isDropThaoDuocNotLock(){
		if(System.currentTimeMillis() - Map.timeDropThaoDuoc >=0){
			setTimeThaoDuoc();
			return true;
		}
		return false;
	}
	public static long timeDropThaoDuoc=0;
	public static void setTimeThaoDuoc(){//rot thit, tinh theo 24 tieng
		int tick[]={6,6,6,7,7,6,6,7,7,7,6,6,7};
		int time=tick[Map.r.nextInt(tick.length)];
		timeDropThaoDuoc=System.currentTimeMillis()+time*60000;
	}
	public static final int timeDropNgl = 216000; // drop 400 ngl moi ngya
	public static boolean isDropNglPP(){
		if(System.currentTimeMillis() - timeDropNglPhiPhong >= 0){
			timeDropNglPhiPhong = System.currentTimeMillis() + timeDropNgl + (r.nextInt(100) < 50 ? + Util5L.getRandomMinMax(1000, 50000) : - Util5L.getRandomMinMax(1000, 50000));
			return true;
		}
		return false;
	}
	public static Item dropItemNgoaiTrangByTime(int indexset,int minute,Char p,boolean isTrade){
		short idItem = EventNoel.idSet1[Map.r.nextInt(EventNoel.idSet1.length)];
		if(indexset == 1)
			idItem = EventNoel.idSet2[Map.r.nextInt(EventNoel.idSet2.length)];
		if(indexset == 2)
			idItem = EventNoel.idSet3[Map.r.nextInt(EventNoel.idSet3.length)];
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(idItem));
		it.setMysteryNumber((byte)1);
		ItemTemplate tp = it.getItemTemplate();
		it.createOptionItemSet(tp.arrayPart[0],tp.arrayPart[1],(short)0,p);
		it.plus = (byte) (Map.r.nextInt(6)+10);
		int time = minute;//EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
		ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
		op.setValue(time);
		it.allOptionItem.put(NameOptionItem.HET_HAN, op);
		it.setTimeHetHan(System.currentTimeMillis() + ((long)op.getValue()) * 60000);
		if(isTrade){
			op = new ItemOption(NameOptionItem.CO_THE_GIAO_DICH);
			it.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
		}
		return it;
	}
	public static Item dropItemThoiTrang(Char player,boolean isTrade,long minute){
		short idThoiTrang [][] = {
				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.LAM_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NAM},
				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.XICH_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NU}
			};
	 	Item it = new Item(Map.All_ITEM_TEMPLATE.get(idThoiTrang[player.gender][Map.r.nextInt(idThoiTrang.length)]));
		ItemOption op = it.getOption(NameOptionItem.HET_HAN);
		op.setValue((int)minute/*15*24*60*/);
		it.allOptionItem.put(op.getIDname(), op);
		it.setTimeHetHan(System.currentTimeMillis() + minute * 60000);
		if(isTrade){
			op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
			it.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
		}
		return it;
	}
	public static Item dropItemThoiTrang(Char player,boolean isTrade,long minute,short idThoiTrang [][]){
//		short idThoiTrang [][] = {
//				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.LAM_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NAM},
//				{ItemTemplate.THOI_TRANG_SOI,ItemTemplate.XICH_CHIEN_GIAP,ItemTemplate.DUONG_TANG,ItemTemplate.TRU_BAT_GIOI,ItemTemplate.NGO_KHONG_NU}
//			};
	 	Item it = new Item(Map.All_ITEM_TEMPLATE.get(idThoiTrang[player.gender][Map.r.nextInt(idThoiTrang.length)]));
		ItemOption op = it.getOption(NameOptionItem.HET_HAN);
		op.setValue((int)minute/*15*24*60*/);
		it.allOptionItem.put(op.getIDname(), op);
		it.setTimeHetHan(System.currentTimeMillis() + minute * 60000);
		if(isTrade){
			op=new ItemOption(NameOptionItem.CO_THE_GIAO_DICH, 0, 0);
			it.allOptionItem.put(NameOptionItem.CO_THE_GIAO_DICH, op);
		}
		return it;
	}
	public static Item dropTrungThuCuoi(int idTemplate){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get((short)idTemplate));
		return it;
	}
	public static Item dropLongDen(int idtemplate,int timeExpire){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get((short)idtemplate));
		int time = timeExpire;//EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
		if(time>0){
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(time);
			it.allOptionItem.put(NameOptionItem.HET_HAN, op);
			long t=((long)op.getValue()) * 60000;
			it.setTimeHetHan(System.currentTimeMillis() + t);
		}
		return it;
	}
	public static Item dropNglGhepPP(){
		short idTemplateitem[]={ItemTemplate.LONG_THU_NGU_SAC,ItemTemplate.KIM_KHAU_NGU_SAC,ItemTemplate.DA_MEM_NGU_SAC,ItemTemplate.CHI_NGU_SAC,ItemTemplate.LUA_NGU_SAC};
		int index=r.nextInt(idTemplateitem.length);
		Item item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
		return item;
	}
	
	public static Item dropNglPhiPhongRanDom(int color){
		if(!onpp)
			return null;
		short idTemplateitem[]={};
		if(color == Item.COLOR_WHITE){
			idTemplateitem= new short[]{
					ItemTemplate.THUOC_NHUOM_WHITE,
					ItemTemplate.TO_LUA_WHITE,
					ItemTemplate.CHI_WHITE,
					ItemTemplate.KIM_KHAU_WHITE,
					ItemTemplate.DA_MEM_WHITE,
					ItemTemplate.LONG_THU_WHITE
			};
		}else
		if(color==Item.COLOR_BLUE){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_BLUE,
					ItemTemplate.TO_LUA_BLUE,
					ItemTemplate.CHI_BLUE,
					ItemTemplate.KIM_KHAU_BLUE,
					ItemTemplate.DA_MEM_BLUE,
					ItemTemplate.LONG_THU_BLUE
				};
			if(r.nextInt(100)<1){
				idTemplateitem=new short[]{
						ItemTemplate.THUOC_NHUOM_BLUE,
						ItemTemplate.TO_LUA_BLUE,
						ItemTemplate.CHI_BLUE,
						ItemTemplate.KIM_KHAU_BLUE,
						ItemTemplate.DA_MEM_BLUE,
						ItemTemplate.LONG_THU_BLUE,
						ItemTemplate.LONG_THU_NGU_SAC
					};
			}
		}else
		if(color==Item.COLOR_YELLOW){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_YELLOW,
					ItemTemplate.TO_LUA_YELLOW,
					ItemTemplate.CHI_YELLOW,
					ItemTemplate.KIM_KHAU_YELLOW,
					ItemTemplate.DA_MEM_YELLOW,
					ItemTemplate.LONG_THU_YELLOW	
				};	
			if(r.nextInt(100)<2){
				idTemplateitem=new short[]{
						ItemTemplate.THUOC_NHUOM_YELLOW,
						ItemTemplate.TO_LUA_YELLOW,
						ItemTemplate.CHI_YELLOW,
						ItemTemplate.KIM_KHAU_YELLOW,
						ItemTemplate.DA_MEM_YELLOW,
						ItemTemplate.LONG_THU_YELLOW,
						ItemTemplate.LONG_THU_NGU_SAC
					};	
			}
		}else
		if(color==Item.COLOR_VIOLET){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_VIOLET,
					ItemTemplate.TO_LUA_VIOLET,
					ItemTemplate.CHI_VIOLET,
					ItemTemplate.KIM_KHAU_VIOLET,
					ItemTemplate.DA_MEM_VIOLET,
					ItemTemplate.LONG_THU_VIOLET	
				};	
			if(r.nextInt(100)<3){
				idTemplateitem=new short[]{
						ItemTemplate.THUOC_NHUOM_VIOLET,
						ItemTemplate.TO_LUA_VIOLET,
						ItemTemplate.CHI_VIOLET,
						ItemTemplate.KIM_KHAU_VIOLET,
						ItemTemplate.DA_MEM_VIOLET,
						ItemTemplate.LONG_THU_VIOLET,
						ItemTemplate.LONG_THU_NGU_SAC
					};	
			}
		}else
		if(color==Item.COLOR_ORANGE){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_ORANGE,
					ItemTemplate.TO_LUA_ORANGE,
					ItemTemplate.CHI_ORANGE,
					ItemTemplate.KIM_KHAU_ORANGE,
					ItemTemplate.DA_MEM_ORANGE,
					ItemTemplate.LONG_THU_ORANGE	
				};
			if(r.nextInt(100)<4){
				idTemplateitem=new short[]{
						ItemTemplate.THUOC_NHUOM_ORANGE,
						ItemTemplate.TO_LUA_ORANGE,
						ItemTemplate.CHI_ORANGE,
						ItemTemplate.KIM_KHAU_ORANGE,
						ItemTemplate.DA_MEM_ORANGE,
						ItemTemplate.LONG_THU_ORANGE,
						ItemTemplate.LONG_THU_NGU_SAC
					};
			}
		}
		int index=r.nextInt(idTemplateitem.length);
		Item item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
		item.lock = 1;
		if(item.getIdTemplate() == ItemTemplate.LONG_THU_NGU_SAC)
			item.lock = 0;
		return item;
	}
	public static ItemShop dropNglPPLatHinh(byte color){
		short idTemplateitem[]={};
		if(color == Item.COLOR_WHITE){
			idTemplateitem= new short[]{
					ItemTemplate.THUOC_NHUOM_WHITE,
					ItemTemplate.TO_LUA_WHITE,
					ItemTemplate.CHI_WHITE,
					ItemTemplate.KIM_KHAU_WHITE,
					ItemTemplate.DA_MEM_WHITE,
					ItemTemplate.LONG_THU_WHITE
			};
		}else
		if(color==Item.COLOR_BLUE){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_BLUE,
					ItemTemplate.TO_LUA_BLUE,
					ItemTemplate.CHI_BLUE,
					ItemTemplate.KIM_KHAU_BLUE,
					ItemTemplate.DA_MEM_BLUE,
					ItemTemplate.LONG_THU_BLUE
				};
		}else
		if(color==Item.COLOR_YELLOW){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_YELLOW,
					ItemTemplate.TO_LUA_YELLOW,
					ItemTemplate.CHI_YELLOW,
					ItemTemplate.KIM_KHAU_YELLOW,
					ItemTemplate.DA_MEM_YELLOW,
					ItemTemplate.LONG_THU_YELLOW	
				};	
		}else
		if(color==Item.COLOR_VIOLET){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_VIOLET,
					ItemTemplate.TO_LUA_VIOLET,
					ItemTemplate.CHI_VIOLET,
					ItemTemplate.KIM_KHAU_VIOLET,
					ItemTemplate.DA_MEM_VIOLET,
					ItemTemplate.LONG_THU_VIOLET	
				};	
		}else
		if(color==Item.COLOR_ORANGE){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_ORANGE,
					ItemTemplate.TO_LUA_ORANGE,
					ItemTemplate.CHI_ORANGE,
					ItemTemplate.KIM_KHAU_ORANGE,
					ItemTemplate.DA_MEM_ORANGE,
					ItemTemplate.LONG_THU_ORANGE	
				};
		}
		int index=r.nextInt(idTemplateitem.length);
		ItemShop item = new ItemShop(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
		return item;
	
	}
	public static Item getNglPPinChestCT(byte color){
		short idTemplateitem[]={};
		if(color == Item.COLOR_WHITE){
			idTemplateitem= new short[]{
					ItemTemplate.THUOC_NHUOM_WHITE,
					ItemTemplate.TO_LUA_WHITE,
					ItemTemplate.CHI_WHITE,
					ItemTemplate.KIM_KHAU_WHITE,
					ItemTemplate.DA_MEM_WHITE,
					ItemTemplate.LONG_THU_WHITE
			};
		}else
		if(color==Item.COLOR_BLUE){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_BLUE,
					ItemTemplate.TO_LUA_BLUE,
					ItemTemplate.CHI_BLUE,
					ItemTemplate.KIM_KHAU_BLUE,
					ItemTemplate.DA_MEM_BLUE,
					ItemTemplate.LONG_THU_BLUE
				};
//			if(r.nextInt(100)<5){
//				idTemplateitem=new short[]{
//						ItemTemplate.THUOC_NHUOM_BLUE,
//						ItemTemplate.TO_LUA_BLUE,
//						ItemTemplate.CHI_BLUE,
//						ItemTemplate.KIM_KHAU_BLUE,
//						ItemTemplate.DA_MEM_BLUE,
//						ItemTemplate.LONG_THU_BLUE
//					};
//			}
		}else
		if(color==Item.COLOR_YELLOW){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_YELLOW,
					ItemTemplate.TO_LUA_YELLOW,
					ItemTemplate.CHI_YELLOW,
					ItemTemplate.KIM_KHAU_YELLOW,
					ItemTemplate.DA_MEM_YELLOW,
					ItemTemplate.LONG_THU_YELLOW	
				};	
//			if(r.nextInt(100)<5){
//				idTemplateitem=new short[]{
//						ItemTemplate.THUOC_NHUOM_YELLOW,
//						ItemTemplate.TO_LUA_YELLOW,
//						ItemTemplate.CHI_YELLOW,
//						ItemTemplate.KIM_KHAU_YELLOW,
//						ItemTemplate.DA_MEM_YELLOW,
//						ItemTemplate.LONG_THU_YELLOW	
//					};	
//			}
		}else
		if(color==Item.COLOR_VIOLET){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_VIOLET,
					ItemTemplate.TO_LUA_VIOLET,
					ItemTemplate.CHI_VIOLET,
					ItemTemplate.KIM_KHAU_VIOLET,
					ItemTemplate.DA_MEM_VIOLET,
					ItemTemplate.LONG_THU_VIOLET	
				};	
//			if(r.nextInt(100)<5){
//				idTemplateitem=new short[]{
//						ItemTemplate.THUOC_NHUOM_VIOLET,
//						ItemTemplate.TO_LUA_VIOLET,
//						ItemTemplate.CHI_VIOLET,
//						ItemTemplate.KIM_KHAU_VIOLET,
//						ItemTemplate.DA_MEM_VIOLET,
//						ItemTemplate.LONG_THU_VIOLET	
//					};	
//			}
		}else
		if(color==Item.COLOR_ORANGE){
			idTemplateitem=new short[]{
					ItemTemplate.THUOC_NHUOM_ORANGE,
					ItemTemplate.TO_LUA_ORANGE,
					ItemTemplate.CHI_ORANGE,
					ItemTemplate.KIM_KHAU_ORANGE,
					ItemTemplate.DA_MEM_ORANGE,
					ItemTemplate.LONG_THU_ORANGE	
				};
//			if(r.nextInt(100)<5){
//				idTemplateitem=new short[]{
//						ItemTemplate.THUOC_NHUOM_ORANGE,
//						ItemTemplate.TO_LUA_ORANGE,
//						ItemTemplate.CHI_ORANGE,
//						ItemTemplate.KIM_KHAU_ORANGE,
//						ItemTemplate.DA_MEM_ORANGE,
//						ItemTemplate.LONG_THU_ORANGE	
//					};
//			}
		}
		int index=r.nextInt(idTemplateitem.length);
		Item item = new Item(Map.All_ITEM_TEMPLATE.get(idTemplateitem[index]));
		item.lock = 1;
		return item;
	
	}
	
	/*public static Item dropItemByType(int level,byte color,boolean typeItem){
		int lv = Map.getLevelItem(level);
		if(lv > 70)
			lv = 70;
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		for (ItemTemplate e : Map.All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&!e.isItemQuest()){
				if(typeItem){ // trang bi thu 
					if(e.isItemNhomTrangBi()){
						if (e.level==lv)
							a.add(e);
					}
				}else // trang bi cong
					if(e.isItemNhomDame()){
						if (e.level==lv){											
							a.add(e);			
						}
					}
			}
		}
		if (a.size() == 0){
			return null;
		}
		ItemTemplate itemTemplate = a.get(Map.r.nextInt(a.size()));
		Item it = new Item(itemTemplate);
		it.colorName = color;
		it.level = (short) lv;
		if(Map.r.nextInt(100)<30){
			it.level+=5;
		}
		if(Map.r.nextInt(100) < 5)
			it.getOptionMax(-1);
		else
			it.getOption();
		return it;
	}*/
	public static Item getItemByType(int level,byte color,boolean typeItem){
		int lv = Map.getLevelItem(level);
		if(lv > limitLvItem)
			lv = limitLvItem;
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		for (ItemTemplate e : Map.All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&!e.isItemQuest()&&e.canDrop()&&!e.isItemLucBao()){
				if(typeItem){ // trang bi thu 
					if(e.isItemNhomTrangBi()){
						if (e.level==lv)
							a.add(e);
					}
				}else // trang bi cong
					if(e.isItemNhomDame()){
						if (e.level==lv){											
							a.add(e);			
						}
					}
			}
		}
		if (a.size() == 0){
			return null;
		}
		ItemTemplate itemTemplate = a.get(Map.r.nextInt(a.size()));
		Item it = new Item(itemTemplate);
		it.colorName = color;
		it.level = (short) lv;
		if(Map.r.nextInt(100)<30){
			it.level+=5;
		}
		return it;
	
	}
	public static Item dropItemByType(int level,byte color,boolean typeItem){
		int lv = Map.getLevelItem(level);
		if(lv > limitLvItem)
			lv = limitLvItem;
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		for (ItemTemplate e : Map.All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&!e.isItemQuest()&&e.canDrop()&&!e.isItemLucBao()){
				if(typeItem){ // trang bi thu 
					if(e.isItemNhomTrangBi()){
						if (e.level==lv)
							a.add(e);
					}
				}else // trang bi cong
					if(e.isItemNhomDame()){
						if (e.level==lv){											
							a.add(e);			
						}
					}
			}
		}
		if (a.size() == 0){
			return null;
		}
		ItemTemplate itemTemplate = a.get(Map.r.nextInt(a.size()));
		Item it = new Item(itemTemplate);
		it.colorName = color;
		it.level = (short) lv;
		if(Map.r.nextInt(100)<30){
			it.level+=5;
		}
		if(Map.r.nextInt(100) < 5)
			it.getOptionMax(-1);
		else
			it.getOption();
		return it;
	}
	public static Item dropItem(int levelMonster,int color,int clazz,int typeItem) {
		
		// tao ra loai vu khi cua 1 clazz nao do
		int lv = Map.getLevelItem(levelMonster);
		//lv = 41;
		if(lv>1){
			int rnd = ((levelMonster-lv)-5);
			if(rnd >0){
				if(Map.r.nextInt(100)< rnd*2){
					lv+=10;				
				}		
			}
			else if(rnd <0){
				if(Map.r.nextInt(100)< (rnd*-1)*4){
					lv-=10;				
				}
			}
		}
		//Max level cho phep cua item
		if(lv>limitLvItem)
			lv=limitLvItem;
//		//nho dong
//			lv = 110;
//		//---------
		
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		Vector<ItemTemplate> b = new Vector<ItemTemplate>();//
		Vector<ItemTemplate> c = new Vector<ItemTemplate>();
		for (ItemTemplate e :All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&(e.type==typeItem&&!e.isItemLucBao()||(typeItem==-2&&e.type>3&&e.type<9)&&e.canDrop())){
				if (e.level==lv){
					if(e.charClass == clazz)
						a.add(e);
					else if(e.charClass ==5){
						c.add(e);
					}			
					else b.add(e);
				}
			}
		}
		Vector<ItemTemplate> aa = b;
		
		if(r.nextInt(100)<60&&a.size()>0){
			int rand = 55;			
			if(r.nextInt(100) <= rand){
				aa = a;
			}
		}else if(c.size()>0){
			aa = c;
		}
//		System.out.println(lv+ " SO LUONG ITEM ROT: "+aa.size()+" > "+a.size()+" > "+b.size());
		if (aa.size() == 0)
			return null;
		ItemTemplate itemTemplate = aa.get(r.nextInt(aa.size()));
		Item it = new Item(itemTemplate);
		return it;//new Item(itemTemplate, true);
	}
	public static Item dropItemGiftByClassAndLevel(int levelMonster,int color,int clazz) {
		
		// tao ra loai vu khi cua 1 clazz nao do
		int lv = Map.getLevelItem(levelMonster);
		//Max level cho phep cua item
		if(lv>limitLvItem)
			lv=limitLvItem;
//		//nho dong
//			lv = 110;
//		//---------
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		Vector<ItemTemplate> b = new Vector<ItemTemplate>();//
		Vector<ItemTemplate> c = new Vector<ItemTemplate>();
		for (ItemTemplate e :All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&!e.isItemQuest()&&!e.isBookSkill()&&!e.isBuaVeLang()&&!e.isLenhBaiGiaTocCapDo()&&!e.isItemLucBao() && e.canDrop()){
				if (e.level==lv){
					if(e.charClass == clazz)
						a.add(e);
					else if(e.charClass ==5){
						c.add(e);
					}			
					else 
						b.add(e);
				}
			}
		}
		Vector<ItemTemplate> aa = b;
		
		if(r.nextInt(100)<60){
			int rand = 55;			
			if(r.nextInt(100) <= rand){
				aa = a;
			}
		}else{
			aa = c;
		}
		if (aa.size() == 0)
			return null;
		ItemTemplate itemTemplate = aa.get(r.nextInt(aa.size()));
		Item it = new Item(itemTemplate);
		return it;//new Item(itemTemplate, true);
	}
	public static Item dropItem(int levelMonster,int color,int clazz) {
		
		if(levelMonster>=90)
			levelMonster=89;
		// tao ra loai vu khi cua 1 clazz nao do
		int lv = Map.getLevelItem(levelMonster);
		//lv = 41;
		if(lv>1){
			int rnd = ((levelMonster-lv)-5);
			if(rnd >0){
				if(Map.r.nextInt(100)< rnd*2){
					lv+=10;				
				}		
			}
			else if(rnd <0){
				if(Map.r.nextInt(100)< (rnd*-1)*4){
					lv-=10;				
				}
			}
		}
		//Max level cho phep cua item
		if(lv>limitLvItem)
			lv=limitLvItem;
//		//nho dong
//			lv = 110;
//		//---------
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		Vector<ItemTemplate> b = new Vector<ItemTemplate>();//
		Vector<ItemTemplate> c = new Vector<ItemTemplate>();
		for (ItemTemplate e :All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&!e.isItemQuest()&&!e.isBookSkill()&&!e.isBuaVeLang()&&!e.isLenhBaiGiaTocCapDo() && e.canDrop()){
				if (e.level==lv){
					if(e.charClass == clazz)
						a.add(e);
					else if(e.charClass ==5){
						c.add(e);
					}			
					else 
						b.add(e);
				}
			}
		}
		Vector<ItemTemplate> aa = b;
		if(r.nextInt(100)<60){
			if(a.size()>0){
				int rand = 55;			
				if(r.nextInt(100) <= rand){
					aa = a;
				}
			}
		}else{
			aa = c;
		}
		if (aa.size() == 0)
			return null;
		ItemTemplate itemTemplate = aa.get(r.nextInt(aa.size()));
		Item it = new Item(itemTemplate);
		return it;//new Item(itemTemplate, true);
	}
	public static ItemShop dropItemShop(int levelMonster,int color,int clazz) {
		
		// tao ra loai vu khi cua 1 clazz nao do
		int lv = Map.getLevelItem(levelMonster);
		//lv = 41;
		if(lv>1){
			int rnd = ((levelMonster-lv)-5);
			if(rnd >0){
				if(Map.r.nextInt(100)< rnd*2){
					lv+=10;				
				}		
			}
			else if(rnd <0){
				if(Map.r.nextInt(100)< (rnd*-1)*4){
					lv-=10;				
				}
			}
		}
		//Max level cho phep cua item
		if(lv>limitLvItem)
			lv=limitLvItem;
//		//nho dong
//			lv = 110;
//		//---------
		Vector<ItemTemplate> a = new Vector<ItemTemplate>();
		Vector<ItemTemplate> b = new Vector<ItemTemplate>();//
		Vector<ItemTemplate> c = new Vector<ItemTemplate>();
		for (ItemTemplate e :All_ITEM_TEMPLATE.values()) {
			if(e.isItem()&&!e.isItemQuest()&&!e.isBookSkill()&&!e.isBuaVeLang()&&!e.isLenhBaiGiaTocCapDo() && e.canDrop()){
				if (e.level==lv){
					if(e.charClass == clazz)
						a.add(e);
					else if(e.charClass ==5){
						c.add(e);
					}			
					else 
						b.add(e);
				}
			}
		}
		Vector<ItemTemplate> aa = b;
		
		if(r.nextInt(100)<60){
			int rand = 55;			
			if(r.nextInt(100) <= rand){
				aa = a;
			}
		}else{
			aa = c;
		}
		if (aa.size() == 0)
			return null;
		ItemTemplate itemTemplate = aa.get(r.nextInt(aa.size()));
		ItemShop it = new ItemShop(itemTemplate);
		return it;//new Item(itemTemplate, true);
	}
	Object LOCK = new Object();
	Object LOCK2 = new Object();
	public int mapId;
	public void notifyMap(){
		try {
			synchronized (LOCK) {
				LOCK.notify();
			}
		} catch (Exception e) {
		}
		try {
			synchronized (LOCK2) {
				LOCK.notify();
			}
		} catch (Exception e) {
		}
	}
	public boolean ismapThachDau() {
		return false;
	}
	public boolean canMove(int x,int y){
		try {
			if(x<0||x>w*size||y<0||y>h*size)
				return false;
			return (type[(y/size) * w + (x/size)] & 2) != 2;
		} catch (Exception e) {

		}
		return true;
	}
	public int getMaxMonsterinMap(){
		return 0;
	}
	public void setMonsterInfo(Monster mt, int lv, int avgDame, int nMember,int crWave, int nMonster) {
	
	}
	public boolean isMapTu(){
		return mapId==ID_MAP_TU;
	}
	protected byte getCurrentTruPhu(int id){
		return (byte)0;
	}
	public void setCurrentTruPhu(RegionMineral rg,byte soluong){
		rg.numberTruPhu = soluong;
	}
	public int getClan_owning(){
		return Clan_Owner;
	}
	public void setClan_owning(int idClan){
		if(Clan_Owner != idClan){
			Clan oldClan = Clan.ALL_CLAN.get(Clan_Owner);
			if(oldClan != null)
				oldClan.removeMapOwner(mapId);
			Clan_Owner = idClan;
		}
	}
	public byte getThuocTinhMap(){
		return -1;
	}
	public byte getThueSuat(){
		return thuesuat;
	}
	public void setThueSuat(byte percent){
		thuesuat = percent;
	}
	public int getIdChientruong(){
		return -1;
	}
	public boolean ChienTruongDangDienRa(int region){
		return false;
	}
	public boolean isNhaChinhBiPha(){
		return false;
	}
	public void setTrangThaiNhaChinh(boolean status){
		
	}
	public boolean isMapBanhang(){
		return mapId==ID_MAP_BAN_HANG;
	}
	public boolean isMapHangDong(){
		return false;
	}
	public boolean isMapPbBang(){
		return false;
	}
	public static boolean prepareStartDautruongTuDo(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		for(int i=0;i<MapLoiDai.TIME_START_DAU_TRUONG_TU_DO.length;i++){
			if(iHour==MapLoiDai.TIME_START_DAU_TRUONG_TU_DO[i]-1&&iMinute>=45){// con 15p chuan bi se ko cho vao dau truong
				CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.clear();
				MapLoiDai.isStartDautruong=false;
				return true;
			}
		}
		return false;
	}
	public static int getTimeDauTruongTuDo(){
		long time = (timeFreeAttack - System.currentTimeMillis());
		if (time > 0) {
			return (int) time;/* Util5L.converSecon2hours((int)time); */
		}
		return 0;
	}
	public static boolean isStartDauTruongTuDo(){
		return System.currentTimeMillis()-timeFreeAttack<0;
	}
	public static int ID_MAP_BAN_HANG=84;
	public static long timeFreeAttack=0;
	public boolean isMapPhoBanBang(){
		return false;
	}
	public static boolean is_Event_Tet(){
		return Char.getDayTime(0).compareTo("2018-02-28 10:00:00")<0;
	}
	public boolean isHoatDongChienDau(){
		return isMapLoiDai();/*ismapPk();*//*isMapSinhTu() || isMapMineral() && MapMineral.isChienTruongDienRa || mapId == 107 || mapId == ID_MAP_CHO_HAI_QUA || isMapHaiQua();*/
	}
	public boolean isMapCantReturn(){
		return isMapSinhTu() || (isMapMineral()&&MapMineral.isChienTruongDienRa) || mapId == 107 || mapId == 108 ||
				isMapHaiQua() || isMapHangDong() || mapId == ID_MAP_LOI_DAI || mapId == ID_MAP_TU || mapId == ID_MAP_DAU_TRUONG_TU_DO ||
				mapId == 44 || isMapPhoBan() || ismapThachDau() || isMapThuongHoi()/*||ismapPk()*/;
	}
	public boolean isMapTranhDoatLanhTho(){
		return mapId == 33 || mapId == 80 || mapId == 99 || mapId == 94 || mapId == 96 || mapId == 30;
	}
	public boolean ismapPk() {
		return false;
	}
	public static boolean isMapTranhDoatLanhTho(int id){
		return id == 33 || id == 80 || id == 99 || id == 94 || id == 96 || id == 30;
	}
	public boolean isMap4x(){
		return mapId == 22 || mapId == 30 || mapId == 23 || mapId == 24 || mapId == 20;
	}
	public boolean isMap5x(){
		return mapId == 19 || mapId == 21 || mapId == 33 || mapId == 41 || mapId == 67;
	}
	public boolean isMap6x(){
		return mapId == 49 || mapId == 45 || mapId == 80 || mapId == 81 || mapId == 82 || mapId == 83 || mapId == 76 || mapId == 75 || mapId == 79 || mapId == 74;
	}
	public boolean isMap7x(){
		return mapId == 78 || mapId == 77 || mapId == 98 || mapId == 99 || mapId == 100 || mapId == 101;
	}
	public boolean isMap8x(){
		return mapId == 88 || mapId == 89 || mapId == 97 || mapId == 94 || mapId == 102 || mapId == 103;
	}
	
	public static final byte CHIEM_MAP_4X = 0;
	public static final byte CHIEM_MAP_5X = 1;
	public static final byte CHIEM_MAP_6X = 2;
	public static final byte CHIEM_MAP_7X = 3;
	public static final byte CHIEM_MAP_8X = 4;
	public static final int ID_CHAN_NUI_HANG_DONG = 120;
	public static final int ID_MAP_KHO_BAU = 121;
	
	public int isPlayer_Chiem_Lanh_Tho(Char p){
		if(Clan_Owner > -1){
//			return getClan_owning() ==  p.idClan/*p.getClan().TongKhuVucChiem > 0*/;
			if(getClan_owning()==p.idClan){
				if(isMap4x())return CHIEM_MAP_4X;
				if(isMap5x())return CHIEM_MAP_5X;
				if(isMap6x())return CHIEM_MAP_6X;
				if(isMap7x())return CHIEM_MAP_7X;
				if(isMap8x())return CHIEM_MAP_8X;
			}
		}
		return -1;
	}
	public static void doParseJson(String json,Char p){
		try {
            String info1="";// chuoi vi du de hien thong bao
            JSONArray jsonarray=new JSONArray(json);
            for(int i=0;i<jsonarray.length();i++){
            	JSONObject obj=jsonarray.getJSONObject(i);
				System.out.println(obj.get("matp"));
				System.out.println(obj.get("name"));
				info1+="matp: "+obj.get("matp")+" , name: "+obj.get("name")+"\n";
            }
			p.sendMessage(MessageCreator.createServerAlertMessage(info1, ""));			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private static short[][] idTemplateSkillPet = { // idtemplate book skill pet by level Monster
		{},//
		{},// 1x
		{},// 2x
		{	ItemTemplate.HUYET_THUY_CHU,ItemTemplate.XUYEN_Y_CHU,ItemTemplate.MINH_HOA_CHU,ItemTemplate.DOC_THICH_CHU,ItemTemplate.CUONG_PHONG_CHU,
			ItemTemplate.CAO_CAP_HOANG_MANG,ItemTemplate.PHU_THAN,ItemTemplate.TRUNG_CAP_PHAN_KICK,ItemTemplate.CUONG_TRANG,ItemTemplate.VAT_NGA,
		}, // 3x
		{
			ItemTemplate.SO_CAP_HOANG_MANG,ItemTemplate.CAO_CAP_HOANG_MANG,ItemTemplate.TRUNG_CAP_HOANG_MANG,ItemTemplate.DAI_TRI_NHUOC_NHU,ItemTemplate.SO_CAP_LINH_DONG,
			ItemTemplate.TIEN_KHI,ItemTemplate.DOC_THICH_CHU,ItemTemplate.CUONG_PHONG_CHU,ItemTemplate.NGUNG_BANG,ItemTemplate.PHAN_DIEM,ItemTemplate.TU_DOC
		},//4x
		{	ItemTemplate.HUYET_THUY_CHU,ItemTemplate.XUYEN_Y_CHU,ItemTemplate.MINH_HOA_CHU,ItemTemplate.DOC_THICH_CHU,ItemTemplate.CUONG_PHONG_CHU,
			ItemTemplate.SO_CAP_LINH_DONG,ItemTemplate.CAO_CAP_LINH_DONG,ItemTemplate.TRUNG_CAP_LINH_DONG,ItemTemplate.DAI_TRI_NHUOC_NHU,
			ItemTemplate.SO_CAP_PHAN_CHAN,ItemTemplate.TRUNG_CAP_PHAN_CHAN,ItemTemplate.CAO_CAP_PHAN_CHAN,ItemTemplate.THUAN_ANH,ItemTemplate.CUONG_THAN,
		},//5x
		{
			ItemTemplate.HUYET_THUY_CHU,ItemTemplate.XUYEN_Y_CHU,ItemTemplate.MINH_HOA_CHU,ItemTemplate.DOC_THICH_CHU,ItemTemplate.CUONG_PHONG_CHU,
			ItemTemplate.SO_CAP_LINH_DONG,ItemTemplate.CAO_CAP_LINH_DONG,ItemTemplate.TRUNG_CAP_LINH_DONG,ItemTemplate.DAI_TRI_NHUOC_NHU,
			ItemTemplate.SO_CAP_PHAN_CHAN,ItemTemplate.TRUNG_CAP_PHAN_CHAN,ItemTemplate.CAO_CAP_PHAN_CHAN,ItemTemplate.THUAN_ANH,ItemTemplate.CUONG_THAN,
			ItemTemplate.PHI_HUYET,
		},//6x
		{
			ItemTemplate.HUYET_THUY_CHU,ItemTemplate.XUYEN_Y_CHU,ItemTemplate.MINH_HOA_CHU,ItemTemplate.DOC_THICH_CHU,ItemTemplate.CUONG_PHONG_CHU,
			ItemTemplate.SO_CAP_LINH_DONG,ItemTemplate.CAO_CAP_LINH_DONG,ItemTemplate.TRUNG_CAP_LINH_DONG,ItemTemplate.DAI_TRI_NHUOC_NHU,
			ItemTemplate.SO_CAP_PHAN_CHAN,ItemTemplate.TRUNG_CAP_PHAN_CHAN,ItemTemplate.CAO_CAP_PHAN_CHAN,ItemTemplate.THUAN_ANH,ItemTemplate.CUONG_THAN,
			ItemTemplate.PHI_HUYET,ItemTemplate.KIM_CANG,ItemTemplate.PHONG_LOI,
		},//7x
		{
			ItemTemplate.HUYET_THUY_CHU,ItemTemplate.XUYEN_Y_CHU,ItemTemplate.MINH_HOA_CHU,ItemTemplate.DOC_THICH_CHU,ItemTemplate.CUONG_PHONG_CHU,
			ItemTemplate.SO_CAP_LINH_DONG,ItemTemplate.CAO_CAP_LINH_DONG,ItemTemplate.TRUNG_CAP_LINH_DONG,ItemTemplate.DAI_TRI_NHUOC_NHU,
			ItemTemplate.SO_CAP_PHAN_CHAN,ItemTemplate.TRUNG_CAP_PHAN_CHAN,ItemTemplate.CAO_CAP_PHAN_CHAN,ItemTemplate.THUAN_ANH,ItemTemplate.CUONG_THAN,
			ItemTemplate.PHI_HUYET,ItemTemplate.KIM_CANG,ItemTemplate.PHONG_LOI,ItemTemplate.TIEN_KHI
		},//8x
		
	};
	public static Item dropPetBookSkill(int level){
		Item it = null;
//		if(TeamServer.isServerLocal()){
			short idTemplate = idTemplateSkillPet[level/10][r.nextInt(idTemplateSkillPet[level/10].length)];
			it = new Item(All_ITEM_TEMPLATE.get(idTemplate));
			it.setMysteryNumber((byte) r.nextInt(10));
//		}
		return it;
	}
	public static short idNguyenLieuItemSet[][] = {
		{-1},
		{-1},
		{-1},
		{962,963,964,965,966},//3x
		{967,968,969,970,971},//4x
		{972,973,974,975,976},//5x
		{977,978,979,980,981},//6x
		{982,983,984,985,986},//7x
		{987,988,989,990,991},//8x
		{992,993,994,995,996},//9x
	};
	public static Item dropNguyenLieuSetMonster(int levelMonster){
		Item it = null;
//		if(levelMonster > 90)
//			levelMonster = 90;
//		int index = levelMonster/10;
//		int[] pc = new int[idNguyenLieuItemSet.length];
//		pc[index] = 100;
//		for(int i = index-1;i>0;i--){
//			pc[i] = pc[i+1]/2;
//			if(i<3)
//				pc[i] = 0;
//		}
//		for(int i = index+1;i<idNguyenLieuItemSet.length;i++){
//			pc[i]=/*pc[i-1]/2*/0;
//		}
//		int nhom = Util5L.getIndexRandom(pc);
//		short idItemplate = idNguyenLieuItemSet[/*levelMonster/10*/nhom][r.nextInt(idNguyenLieuItemSet[/*levelMonster/10*/nhom].length)];
		int nhom = Util5L.getRandomMinMax(3,9);
		short idItemplate = idNguyenLieuItemSet[nhom][r.nextInt(idNguyenLieuItemSet[nhom].length)];
		if(idItemplate>-1)
			it = new Item(All_ITEM_TEMPLATE.get(idItemplate));
		return it;
	}
	public static Item dropNguyenLieuSetMonster(int mingroup,int maxGroup){
		Item it = null;
//		if(levelMonster > 90)
//			levelMonster = 90;
//		int index = levelMonster/10;
//		int[] pc = new int[idNguyenLieuItemSet.length];
//		pc[index] = 100;
//		for(int i = index-1;i>0;i--){
//			pc[i] = pc[i+1]/2;
//			if(i<3)
//				pc[i] = 0;
//		}
//		for(int i = index+1;i<idNguyenLieuItemSet.length;i++){
//			pc[i]=/*pc[i-1]/2*/0;
//		}
//		int nhom = Util5L.getIndexRandom(pc);
//		short idItemplate = idNguyenLieuItemSet[/*levelMonster/10*/nhom][r.nextInt(idNguyenLieuItemSet[/*levelMonster/10*/nhom].length)];
		int nhom = Util5L.getRandomMinMax(mingroup,maxGroup);
		short idItemplate = idNguyenLieuItemSet[nhom][r.nextInt(idNguyenLieuItemSet[nhom].length)];
		if(idItemplate>-1)
			it = new Item(All_ITEM_TEMPLATE.get(idItemplate));
		return it;
	}
	public static Item dropNguyenLieuSetRandomMonster(){
		short b[]={962,963,964,965,966
				,967,968,969,970,971
				,972,973,974,975,976
				,977,978,979,980,981
				,982,983,984,985,986
				,987,988,989,990,991
				,992,993,994,995,996,
		};
		short id=b[r.nextInt(b.length)];
		Item it = new Item(All_ITEM_TEMPLATE.get(id));
		return it;
	}
	public static Item dropNguyenLieuSetRandomWhiteBlue(){
		short a[] = {
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,ItemTemplate.AM_THACH,
				ItemTemplate.DUONG_THACH,ItemTemplate.HUYEN_TINH_CAP1,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN
		};
		short b[]={962,963,964,965,966
				,967,968,969,970,971
				,972,973,974,975,976
				,977,978,979,980,981
				,982,983,984,985,986
				,987,988,989,990,991
				,992,993,994,995,996,
		};
		short id=b[r.nextInt(b.length)];
		if(r.nextInt(1000)<5){
			id=a[r.nextInt(a.length)];
		}
		Item it = new Item(All_ITEM_TEMPLATE.get(id));
		return it;
	}
	public static Item dropNguyenLieuSetRandomHiemRuongBau(){
		short a[] = {
				ItemTemplate.HUYEN_TINH_CAP1,ItemTemplate.AM_THACH,ItemTemplate.DUONG_THACH,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN,
				
		};
		short id=a[r.nextInt(a.length)];
		Item it = new Item(All_ITEM_TEMPLATE.get(id));
		return it;
	}
	public static Item dropNguyenLieuSetRandomHiem(){
		short a[] = {
				ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI,
				ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,
				ItemTemplate.NGU_HANH_KHOANG,ItemTemplate.AM_THACH,
				ItemTemplate.DUONG_THACH,ItemTemplate.HUYEN_TINH_CAP1,
				ItemTemplate.THEP_TINH_LUYEN ,
				ItemTemplate.DONG_TINH_LUYEN
		};
		short id=a[r.nextInt(a.length)];
		Item it = new Item(All_ITEM_TEMPLATE.get(id));
		return it;
	}
	/**
	 * roi nguyen lieu ngoai trang
	 * @return
	 */
	public static Item dropNguyenLieuSetRandom(){
		short a[]={912,916,962,1001};
		int index=r.nextInt(2);
		short id=(short)Util5L.random(a[index*2], a[index*2+1]);
		Item it = new Item(All_ITEM_TEMPLATE.get(id));
		return it;
	}
	public static Item dropManhSetRandom(){
		short a[]={932,961,1011,1040,1046,1075};
		int index=r.nextInt(3);
		short id=(short)Util5L.random(a[index*2], a[index*2+1]);
		Item it = new Item(All_ITEM_TEMPLATE.get(id));
		return it;
	}
	public static Item dropNguyenLieuSetPB(){
		short idtemplate[] = {ItemTemplate.THIEN_LONG_BI,ItemTemplate.DIA_LONG_BI};
		Item it = new Item(All_ITEM_TEMPLATE.get(idtemplate[r.nextInt(idtemplate.length)]));
		return it;
	}
	public static short idNguyenLieuItemSetNHS[] = {ItemTemplate.HUYEN_VIEM_THIET,ItemTemplate.LINH_THACH,ItemTemplate.NGU_HANH_KHOANG};
	public static Item dropNguyenLieuSetNHS(){
		Item it = new Item(All_ITEM_TEMPLATE.get(idNguyenLieuItemSetNHS[r.nextInt(idNguyenLieuItemSetNHS.length)]));
		return it;
	}
	public static short idNguyenLieuTruCT[] = {ItemTemplate.AM_THACH,ItemTemplate.DUONG_THACH};
	public static Item dropNguyenLieuSetTruCT(){
		Item it = new Item(All_ITEM_TEMPLATE.get(idNguyenLieuTruCT[r.nextInt(idNguyenLieuTruCT.length)]));
		return it;
	}
	public static short idBiPho[] = {
		ItemTemplate.CT_DAI_DQ,ItemTemplate.CT_GIAY_DQ,ItemTemplate.CT_GANG_DQ,
		ItemTemplate.CT_DAYCHUYEN_AB,ItemTemplate.CT_NGOCBOI_AB,ItemTemplate.CT_NHANTRAI_AB,
		ItemTemplate.CT_NHANPHAI_TA,ItemTemplate.CT_GANG_TA,ItemTemplate.CT_GIAY_TA
		};
	public static Item dropBiPho(){
		Item it = new Item(All_ITEM_TEMPLATE.get(idBiPho[r.nextInt(idBiPho.length)]));
		it.genNguyenLieuGhepManhTrangBi();
		return it;
	}
	public static Item dropBiPhoRandom(){
		short idBiPho[]={ItemTemplate.CT_AO_DQ,ItemTemplate.CT_NON_DQ,ItemTemplate.CT_DAI_DQ,ItemTemplate.CT_GIAY_DQ,ItemTemplate.CT_GANG_DQ
						,ItemTemplate.CT_AO_AB,ItemTemplate.CT_NHANTRAI_AB,ItemTemplate.CT_NHANPHAI_AB,ItemTemplate.CT_DAYCHUYEN_AB,ItemTemplate.CT_NGOCBOI_AB
						,ItemTemplate.CT_AO_TA,ItemTemplate.CT_NHANTRAI_TA,ItemTemplate.CT_NHANPHAI_TA,ItemTemplate.CT_GIAY_TA,ItemTemplate.CT_GANG_TA
				};
		Item it = new Item(All_ITEM_TEMPLATE.get(idBiPho[r.nextInt(idBiPho.length)]));
		it.genNguyenLieuGhepManhTrangBi();
		return it;
	}
	public static Item dropBookSkill(int index_lv,int lock){
		short idBookSkill6x[] =ItemTemplate.ID_BOOK_SKILL[index_lv];
		Item bskill = new Item(Map.All_ITEM_TEMPLATE.get(idBookSkill6x[Map.r.nextInt(idBookSkill6x.length)]));
		bskill.lock = (byte)lock;
		return bskill;
	}
	public static boolean isDate2011(){
		return Char.getDayTime(0).compareTo("2018-11-20 10:00:00")>=0 && Char.getDayTime(0).compareTo("2018-11-21 23:59:00")<=0;
	}
	public static short idItemEventTet [] = {ItemTemplate.GANG_TRAI_EVT,ItemTemplate.GANG_PHAI_EVT,ItemTemplate.GIAY_TRAI_EVT,ItemTemplate.GIAY_PHAI_EVT,ItemTemplate.GIAP_EVT};
	public static Item dropItemEventTet(){
		Item it = new Item(All_ITEM_TEMPLATE.get(idItemEventTet[r.nextInt(idItemEventTet.length)]));
		return it;
	}
	public static Item dropVuKhiThoiTrang(int time){
		Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.ID_VU_KHI_THOI_TRANG[r.nextInt(ItemTemplate.ID_VU_KHI_THOI_TRANG.length)]));
		if(time>0){
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			try {
				op.setValue(time);
				it.allOptionItem.put(op.getIDname(), op);
				it.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue()) * 60000);
			} catch (Exception e) {
			}
		}
		return it;
	}
	public static Item dropVuKhiThoiTrangByClass(int time,int classID,int type_weapon){
		Item it = new Item(All_ITEM_TEMPLATE.get(ItemTemplate.ID_VU_KHI_THOI_TRANG_BY_TYPE[type_weapon][classID]));
		if(time>0){
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			try {
				op.setValue(time);
				it.allOptionItem.put(op.getIDname(), op);
				it.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue()) * 60000);
			} catch (Exception e) {
			}
		}
		return it;
	}
	public int getLevelMonsterRegion(int rg){
		return -1;
	}
	private void doVongQuayMayMan(Char player, String money,int hight_low) {
		player.doXoso(Integer.parseInt(money.trim()), 0,hight_low);
	}
	private void doSetGiftCode(Char player,String code){
		String url="http://my.teamobi.com/app/?for=event&do=offline&g=5l&s="+TeamServer.server+"&c="+player.charname+"&code="+code;
		if(player.getSlotInventory()<4/*isFullInventory(Actor.CAT_POTION, 10)*/){
			player.sendMessage(MessageCreator.createServerAlertMessage("Hành trang của bạn cần có tối thiểu 3 ô trống", ""));
			return;
		}
		String result=getNumberFromString(Net.getHttp(url));
		int id=Integer.parseInt(result.trim());
//		if(player.isAdmin||TeamServer.isServerLocal())
//			id=1;
		if(id==0){
			player.sendMessage(MessageCreator.createServerAlertMessage("Có lỗi xảy ra.", ""));
		}else if(id==1||id==4){// cong ng lieu
			// cong qua offline cho nay
			// do thoi trang 30 ngay
			Item qua = new Item(Map.All_ITEM_TEMPLATE.get(player.isCharNam()?ItemTemplate.AO_DUONG_QUA:ItemTemplate.AO_TIEU_LONG_NU));
			ItemOption op = qua.getOption(NameOptionItem.HET_HAN);
			if(op==null){
				op = new ItemOption(NameOptionItem.HET_HAN);
			}
			try {
				op.setValue(30*24*60);
				qua.allOptionItem.put(op.getIDname(), op);
				qua.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue()) * 60000);
			} catch (Exception e) {
			}
			player.addItemInventory(qua);
			
			qua=dropNguyenLieuSetRandom();
			qua.quantity=20;
			qua.lock=1;
			player.addItemInventory(qua);
			
			qua=dropNglPhiPhongRanDom(Item.COLOR_ORANGE);
			qua.quantity=20;
			qua.lock=1;
			player.addItemInventory(qua);
			
		 qua = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10));
		 qua.quantity=10;
		 qua.lock=1;
		 player.addItemInventory(qua);
		 Char.updateInventory(player);
//		 player.sendMessage(MessageCreator.createServerAlertMessage("da nhan giftcode", ""));
		Database.instance.saveAllLog("", player.getName(), "gif offline", "codeoffline");
		}else if(id==2){// 100 l
			player.sendMessage(MessageCreator.createServerAlertMessage("Mã code không hợp lệ", ""));
		}else if(id==3){// 50 l
		}
		else if(id==-1){// da nhan qua offline
			player.sendMessage(MessageCreator.createServerAlertMessage("Một nhân vật chỉ có thể nhận được 1 phần quà.", ""));
		}
	}
	/*URL url = new URL("http://banxuluong.com/api.php?p=city");
	URLConnection connection = url.openConnection();
    BufferedReader in = new BufferedReader( new InputStreamReader(connection.getInputStream(),"UTF8"));
    StringBuilder response = new StringBuilder();
    String inputLine;

    while ((inputLine = in.readLine()) != null) 
        response.append(inputLine);
    in.close();*/
}
