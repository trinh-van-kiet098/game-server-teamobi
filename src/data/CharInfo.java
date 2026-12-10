package data;


import java.sql.Date;
import java.util.Collection;
import java.util.Hashtable;

import real.Char;
import real.CharManager;
import real.Clan;
import real.InfoAlertSystem;
import real.Map;
import server.TeamServer;


public class CharInfo {
	public static byte TYPE_RANK_SERVER=0;
//	public static byte TYPE_RANK_LEO=0;
	
	public static byte ID_RANK_NORMAL=0;
	public static byte ID_RANK_BRONZE=1;// dong
	public static byte ID_RANK_SILVER=2;// bac
	public static byte ID_RANK_GOLD=3;// vang
	
	public String name="";
	public short id_part[]={-1,-1,-1,-1,-1,-1};// head,body, leg, wp
	public short headStyle=34,level=1;
	public long xu=0,xp,xu_gop_bang;
	public int luong=-1,charDBid=-1,rank=-1,id_clan=-1,timeOnlineClan;
	public boolean online=false,nhapmon=false,isPK=false;
	public byte chucvu_clan=3,nhomThidau,idClass=0,thoatgame=0;
	public int cong_hien_clan=0;
	public long timeOutClan;
	public String alertLogin="";
	public Hashtable<String, Byte>baothu=new Hashtable<String, Byte>();
	public Hashtable<Short, Integer>allQuyenGop=new Hashtable<Short, Integer>();
	public int xDie,yDie,idMapDie;
	public int pointHoatDong;
	public long timeBatTu = 0,timeVuotAiHangDong;
	public int pointLeoRank=-1,idRank=0,pointReceiveGiftLeoRank=0,pointLeoRankOld=0;
	public int xuThachDau=1000000;
	public byte bacRank=14;// hang dat duoc trong leo rank
	public byte totalBattle=5;// toi đa 10 tran nhan dc exp
	public Date dateRank=new Date(System.currentTimeMillis());
	public Hashtable<Integer, Long>listPkWin=new Hashtable<Integer, Long>();// danh sach ng choi pk thua bong
	public Hashtable<Short,Donate_Item_Info> allDonate = new Hashtable<Short,Donate_Item_Info>();
	public boolean isBuyThanDieu=false;// neu da mua than dieu roi thi ko dc mua them nua
	public CharInfo() {
		allQuyenGop.put(ItemTemplate.MANH_BAN_DO_1,0);
		allQuyenGop.put(ItemTemplate.MANH_BAN_DO_2,0);
		allQuyenGop.put(ItemTemplate.MANH_BAN_DO_3,0);
		allQuyenGop.put(ItemTemplate.MANH_BAN_DO_4,0);
		
		allQuyenGop.put(ItemTemplate.THIEN_TINH_KHOANG,0);
		allQuyenGop.put(ItemTemplate.VINH_CUU_THACH,0);
		allQuyenGop.put(ItemTemplate.LONG_THACH,0);
		allQuyenGop.put(ItemTemplate.HUYEN_THIEC,0);
	}
	public void setItemWearing(String data){
	}
	public int getRank(int type){
		if(type==TYPE_RANK_SERVER)
			return Database.instance.getRankThachDau(pointLeoRank);
		return -1;
	}
	public int getRankOld(int type){
		if(type==TYPE_RANK_SERVER)
			return Database.instance.getRankThachDauOld(pointLeoRankOld);
		return -1;
	}
	public int getPointLeoRank(int type){
//		if(type==TYPE_RANK_LEO)
//			return rankLeo;
		if(type==TYPE_RANK_SERVER)
			return pointLeoRank;
		return -1;
	}
	public int isOnline(){
		Char p=CharManager.instance.getCharByCharDbID(charDBid);
		if(p==null)
			p=CharManager.instance.getCharByCharDbIDOut(charDBid);
		return p!=null?1:0;
	}
	public String getInfo(int type){
		return "Test thong tin";
	}
	public CharInfo clone(){
		CharInfo c=new CharInfo();
		c.name=name;
		c.id_part=id_part;
		c.headStyle=headStyle;
		c.level=level;
		c.xu=xu;
		c.luong=luong;
		c.charDBid=charDBid;
		c.xp=xp;
		c.chucvu_clan=chucvu_clan;
		c.cong_hien_clan=cong_hien_clan;
		c.xu_gop_bang=xu_gop_bang;
		c.timeOutClan=timeOutClan;
		c.timeOnlineClan=timeOnlineClan;
		c.nhomThidau=nhomThidau;
		c.idClass=idClass;
		c.allQuyenGop=(Hashtable<Short, Integer>)allQuyenGop.clone();
		c.nhapmon=nhapmon;
		return c;
	}
	public void updateInfo(Char c){
		id_part=c.id_part;
		headStyle=c.headStyle;
		level=(short)c.lvDetail.lv;
		xu=c.getxu();
		luong=c.getLuong();
		xp=c.lvDetail.getExp();
		chucvu_clan=c.chucvu_clan;
		cong_hien_clan=c.point_cong_hien;
		xu_gop_bang=c.xu_gop_bang;
		timeOutClan=c.timeOutClan;
		timeOnlineClan=c.timeOnlineClan;
		c.nhomThidau=nhomThidau;
		idClass=c.classID;
		nhapmon=c.nhapmon;
	}
	public int getidIconClan(String title){
		if(title.equals(Text.TITLE_LIST_MEM_CLAN)){
			Clan cl=Clan.ALL_CLAN.get(id_clan);
			if(cl!=null)
				return cl.idIcon+DataGame.ID_IMG_ICON_CLAN;
		}
		return -1;
	}
	public boolean capquyenClan(int idChucVu){
		if(idChucVu==Clan.THANH_VIEN){
			return true;
		}
		if(timeOnlineClan>=120*60*60&&cong_hien_clan>=1000){// online du 120 tieng
			return true;
		}
		return false;
	}
	public boolean canNhuongQuyen(){
		if(chucvu_clan!=Clan.PHO_BANG_CHU){// chi co pho bang chu moi dc nhuong quyen lam bang chu
			return false;
		}
		if(timeOnlineClan>=120*60*60&&cong_hien_clan>=1000){// online du 120 tieng
			return true;
		}
		return false;
	}
	public void addPointRank(int point){
		boolean isDownRank=true;
		if(pointLeoRank>=2000)
			isDownRank=false;
		if(pointLeoRank<=2000&&point<0){
			point=0;
		}
		pointLeoRank+=point;
		if(!isDownRank){
			if(pointLeoRank<2000){
				pointLeoRank=2000;
			}
		}
		if(pointLeoRank<0)
			pointLeoRank=0;
//		Database.instance.addCharLeoRank(this, TYPE_RANK_SERVER);
		Database.instance.addPointCharLeoRank(this);
	}
	public void setRank(int type, int rank) {
//		if(type==TYPE_RANK_LEO)
//			rankLeo=rank;
		if(type==TYPE_RANK_SERVER)
			idRank=rank;
	}
	public String[]getInfoMuaLuot(){
		
		if(pointLeoRank<2300){// bac tro xuong
			return new String[]{" 100k ",Text.XU[TeamServer.language]+" "};
		}else if(pointLeoRank<3400){// vang
			return new String[]{" 500k ",Text.XU[TeamServer.language]+" "};
		}else if(pointLeoRank<4600){// bach kim
			return new String[]{" 1000k ",Text.XU[TeamServer.language]+" "};
		}else if(pointLeoRank<5500){// kim cuong
			return new String[]{" 1500k ",Text.XU[TeamServer.language]+" "};
		}else if(pointLeoRank>=5500){// huyen thoai
			return new String[]{" 2000k ",Text.XU[TeamServer.language]+" "};
		}
		return new String[]{" 100k ",Text.XU[TeamServer.language]+" "};
//		if(idRank==0){
//			return new String[]{" 100k ",Text.XU[TeamServer.language]+" "};
//		}else return new String[]{" "+idRank+" ",Text.LUONG[TeamServer.language]+" "};
	}
	public int[] getPriceMuaLuot(){
		if(pointLeoRank<2300){// bac tro xuong
			return new int[]{100000,0};
		}else if(pointLeoRank<3400){// vang
			return new int[]{500000,0};
		}else if(pointLeoRank<4600){// bach kim
			return new int[]{1000000,0};
		}else if(pointLeoRank<5500){// kim cuong
			return new int[]{1500000,0};
		}else if(pointLeoRank>=5500){// huyen thoai
			return new int[]{2000000,0};
		}
		return new int[]{100000,0};
//		if(idRank==0){
//			return new int[]{100000,0};
//		}else return new int[]{idRank,1};
	}
	public void addItemDonate(short idItem,long quantity){
		if(allDonate.get(idItem)==null){
			allDonate.put(idItem, new Donate_Item_Info(idItem, quantity));
		}else{
			long q = allDonate.get(idItem).getQuantity();
			allDonate.get(idItem).setQuantity(q+quantity);
		}
	}
	public InfoAlertSystem getInfoDonte(){
		InfoAlertSystem info=new InfoAlertSystem();
		info.title=name;
		Collection<Donate_Item_Info> ad = allDonate.values();
		for(Donate_Item_Info donate:ad){
			info.option.add(Text.PERSON_DONATE.replace("#",donate.getQuantity()+"").replace("$",Map.All_ITEM_TEMPLATE.get(donate.getidTemplate()).name));
		}
		return info;
	}
	public void initInfoDonate(String data){
		try {
			if (data == null || data.equals(""))
				return;
			String info[] = Char.split(data, ">");
			for (int i = 0; i < info.length; i++) {
				String itdata[] = Char.split(info[i], ",");
				Donate_Item_Info it = new Donate_Item_Info(Short.parseShort(itdata[0]),Long.parseLong(itdata[1]));
				allDonate.put(it.getidTemplate(), it);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	
	}
}
