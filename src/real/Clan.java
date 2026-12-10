package real;

import io.CMD_SERVER;
import io.Message;
import io.ThreadPool;

import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.Hashtable;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

import real.cmd.OptionSkill;
import real.cmd.RequestNPCInfoHandler;
import real.cmd.SkillTemplate;
import server.TeamServer;
import util.Util5L;
import data.CharInfo;
import data.Clan_Donate_Info;
import data.DataGame;
import data.Database;
import data.IconClan;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;
import data.TopInfo;

public class Clan {
	public static Hashtable<Integer, Clan>ALL_CLAN=new Hashtable<Integer, Clan>();
	public static Vector<Clan>V_ALL_CLAN=new Vector<Clan>();// dung de sort hang theo cap do
	public static Vector<Clan>V_ALL_CLAN_RICH=new Vector<Clan>();// dung de sort hang theo cap do
	public static final byte BANG_CHU = 0;
	public static final byte PHO_BANG_CHU = 1;
	public static final byte TRUONG_LAO = 2;
	public static final byte THANH_VIEN = 3;
	public Hashtable<Integer, String>ALL_CHAR_JOIN_HANG_DONG=new Hashtable<Integer, String>();
	public int clan_id,chardbIdMasTerVantieu=-1;
	public short idMonsTerVanTieu=-1;
	public String clan_name="";
	public String alias_name="";
	public long clan_xp;
	public long clan_xu;
	public int clan_luong;
	public String clan_dateCreate="";;
	public int isDeleted=0; // 0 - binh thuong , 1 - xoa
	public String clan_master="";
	public Actor[] inventory=new Actor[20];
	public Hashtable<Integer, Integer> clan_member = new Hashtable<Integer, Integer>();
	public Vector<Integer> v_clan_member = new Vector<Integer>();
//	public Hashtable<String, Integer> memberDBID = new Hashtable<String,Integer>();
	public Vector<Integer> v_map_owner = new Vector<Integer>();
	public byte TongKhuVucChiem = 0;
	public int memberNhanLuong;
	public byte Chucvu_NhanLuong,levelHangDong=-1;
	public int idIcon;
	public boolean isOpenLanhDiaBang=false;
	public ClanLevelDetail lvDetail=new ClanLevelDetail();
	// diem hoat dong chinh le exp bang
	public String slogan="",thong_bao="";
	public long timeDelClan=0,pointCongHien=0;
	public short lastLevel=1;
	public byte MOC_THIEN_DINH = 0;
	public Actor PhapBaoLuyen = null;
	public Actor PhapBaoCanGiamDinh = null;
	public boolean DaLuyenCong = false;
	boolean doTrieuHoi;
	public Vector<Integer> vCharThamChien = new Vector<Integer>();
	public Vector<Clan_Donate_Info> historyDonate = new Vector<Clan_Donate_Info>();
	public Vector<Integer> allPeopleDonate = new Vector<Integer>();
	public byte skill_bang[] = {-1,-1,-1,-1,-1,-1}; // index 0: tang suc manh - 1: tang than phap -  2: tang sinh khi - 3: tang linh khi - 4: tang % ne tranh - 5: tang % chinh xac
	public static final byte SKILL_SUC_MANH = 0;
	public static final byte SKILL_THAN_PHAP = 1;
	public static final byte SKILL_SINH_KHI = 2;
	public static final byte SKILL_LINH_KHI = 3;
	public static final byte SKILL_CHINH_XAC = 4;
	public static final byte SKILL_NE_TRANH = 5;
	public long timeChiemKhu4X = 0,timeChiemKhu5X = 0,timeChiemKhu6X = 0,timeChiemKhu7X = 0,timeChiemKhu8X = 0;
	public long timeKichHoat4X = 0,timeKichHoat5X = 0,timeKichHoat6X = 0,timeKichHoat7X = 0,timeKichHoat8X = 0;
	public static int REMAIN_LOI_ICH = 5*60*60000;//5h
	public static int DELAY_TIME_ACTIVE = 10*60*60000;//10h
	private byte solantrieutap = 0;
	public long timeDelClanAuto=0;
	public static int memberPerLevel[] = {20,25,30,35,40,45,50,55,60,65};
	public static int listIdIcon[][] = {};
	public Vector<CharVanTieu>charvantieu=new Vector<CharVanTieu>();// danh sach ng tham gia van tieu bang
	public Hashtable<Integer, String>charCuoptieu=new Hashtable<Integer, String>();// danh sach char cuop tieu
	public static String optionBangforTouchCLient[][] ={
		{Text.SLOGAN_CLAN,Text.PHAT_LUONG,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.DEL_CLAN,Text.CHAT,Text.NANG_CAP,Text.LANH_DIA_BANG,Text.HANG_DONG},// bang chu
		{Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
	};
	public static String optionBangforTouchCLient_khoiphuc[][] ={
		{Text.SLOGAN_CLAN,Text.PHAT_LUONG,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.KHOI_PHUC_CLAN,Text.CHAT,Text.NANG_CAP,Text.LANH_DIA_BANG,Text.HANG_DONG},// bang chu
		{/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.QUYEN_GOP,Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.QUYEN_GOP,Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.QUYEN_GOP,Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
	};
	public static String optionBangforJava[][] ={
		{Text.THONG_TIN,Text.THANH_VIEN,Text.SLOGAN_CLAN,Text.PHAT_LUONG,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.DEL_CLAN,Text.CHAT,Text.NANG_CAP,Text.LANH_DIA_BANG,Text.HANG_DONG},// bang chu
		{Text.THONG_TIN,Text.THANH_VIEN,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{Text.THONG_TIN,Text.THANH_VIEN,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{Text.THONG_TIN,Text.THANH_VIEN,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
	};
	public static String optionBangforJava_khoiphuc[][] ={
		{Text.THONG_TIN,Text.THANH_VIEN,Text.SLOGAN_CLAN,Text.PHAT_LUONG,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.KHOI_PHUC_CLAN,Text.CHAT,Text.NANG_CAP,Text.LANH_DIA_BANG,Text.HANG_DONG},// bang chu
		{Text.THONG_TIN,Text.THANH_VIEN,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{Text.THONG_TIN,Text.THANH_VIEN,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
		{Text.THONG_TIN,Text.THANH_VIEN,Text.QUYEN_GOP,/*Text.DONATE_LUONG,Text.DONATE_XU,*/Text.OUT_CLAN,Text.CHAT,Text.LANH_DIA_BANG/*Text.REQUEST*/,Text.HANG_DONG,Text.VAN_TIEU},
	};
	public static String optionListMember[][] ={
		{Text.CHI_TIET,Text.XEM_THONG_TIN,Text.KICK,Text.PHAT_LUONG,Text.PROMOTE_CLAN,Text.CHAT,Text.NHUONG_QUYEN_BANG_CHU/*,Text.THAM_CHIEN,Text.HUY_THAM_CHIEN*/},// bang chu
		{Text.CHI_TIET,Text.XEM_THONG_TIN,Text.KICK,Text.PROMOTE_CLAN,Text.CHAT,/*Text.REQUEST*/},
		{Text.CHI_TIET,Text.XEM_THONG_TIN,Text.CHAT,/*Text.REQUEST*/},
		{Text.CHI_TIET,Text.XEM_THONG_TIN,Text.CHAT,/*Text.REQUEST*/},
	};
	public static int LUONG_OUT_CLAN[]={0,50,25,10};
	public static int XU_OUT_CLAN[]={0,5000000,2500000,1000000};
	public static int TIME_WAIT_OUT_CLAN[]={0,3,3,3};// doi voi bang chu la thoi gian cho giai tan bang, tinh theo gio
	public static int MONEY_DUY_TRI_BANG[]={
		0,
		0,0,0,0,0,0,0,0,0,0,
		0,0,0,0,0,0,0,0,0,0,
		0,0,0,0,0,0,0,0,0,0,
		0,0,0,0,0,0,0,0,0,0,
		0,0,0,0,0,0,0,0,0,0,
		0,0,0,0,0,0,0,0,0,0,
	};
	static final int moneyUpClan[]={
		0,5000*50,9000*50,12000*50,16000*50,25000*50,//1-5
		36000*50,49000*50,64000*50,81000*50,100000*50,//6-10
		121000*50,144000*50,169000*50,196000*50,225000*50,//11-15
		256000*50,289000*50,324000*50,361000*50,400000*50,//16-20
		441000*50,484000*50,529000*50,576000*50,625000*50,//21-25
		676000*50,729000*50,784000*50,841000*50,900000*50,//26-30
		961000*50,1024000*50,1089000*50,1156000*50,1225000*50,//31-35
		1296000*50,1369000*50,1444000*50,1521000*50,1600000*50,//36-40
		1681000*50,1764000*50,1849000*50,1936000*50,2025000*50,//41-45
		2116000*50,2209000*50,2304000*50,2401000*50,2500000*50,//46-50
		2601000*50,2704000*50,2809000*50,2916000*50,3025000*50,//51-55
		3136000*50,3249000*50,3364000*50,3481000*50,3600000*50,//56-60
		
	};
	static int costClan[]={// khoang 5 cap
		5000000,10000000,15000000,20000000,25000000,30000000,35000000,40000000,45000000,50000000,55000000,60000000,65000000,70000000,
	};
	static int mn[]={// khoang 5 cap
			250000,250000,500000,750000,1000000,1250000,1500000,1750000,2000000,2250000,2500000,2750000,3000000,3250000,
	};
	static String currentDay=Char.getDayOpen(0);
	public static void initThreadUpdateClan(){
		new Thread(){
			public void run() {
				Calendar calendar = Calendar.getInstance();
				int iHour = calendar.get(Calendar.HOUR_OF_DAY);
				boolean isSpday=Char.getDayOpen(0).equals("2018-05-09");
				int count=0;
				isSpday=Char.getDayOpen(0).equals("2026-04-06");
				while(!AdminHandler.isStopServer){
					try {
						boolean isNewDay=!Char.getDayOpen(0).equals(currentDay);
						if(isNewDay){
							currentDay=Char.getDayOpen(0);
						}
						boolean isnewday=(iHour==5||isSpday);
						if(TeamServer.isServerKimLong()){
							isnewday=(iHour==3||isSpday);
						}
						Thread.sleep(10000);
						for(int i=0;i<V_ALL_CLAN.size();i++){
							Clan cl=V_ALL_CLAN.get(i);
							if(isnewday){
								cl.levelHangDong=-1;
								cl.solantrieutap = 0;
							}
							if(isNewDay){
								cl.totalVanTieu=1;
								cl.checkThemLuotVanTieuLanhTho();
							}
							cl.update_ClanInfo();
						}
						if(isnewday){
							if(TeamServer.isServerKimLong()){
								iHour=2;
								isSpday=false;
							}else{
								iHour=4;
								isSpday=false;
							}
						}
						count++;
						if(count%60==0){
							sort(V_ALL_CLAN, new sortClan(0));
							sort(V_ALL_CLAN_RICH, new sortClan(1));
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		}.start();
	}
	public Clan(String clan_name, String viet_tat, String clan_master,int icon) {
		this.clan_name = clan_name;
		alias_name = viet_tat;
		this.clan_master = clan_master;
		isDeleted = 0;
		idIcon = icon;
		clan_xu = 0;
		clan_luong =0;
		clan_xp = 0;
		lvDetail.setExp(clan_xp);
		timeDelClanAuto=System.currentTimeMillis()+7*24*60*60000;
	}
	public Clan(int clanid,String clan_name,String aliasname,String master,int icon,long clan_xp,long clan_xu,int clan_luong,String member,String inventory,String slogan,String map_owner,String historyDonate){
		clan_id=clanid;
		this.clan_name = clan_name;
		alias_name  = aliasname;
		clan_master = master;
		idIcon = icon;
		this.slogan=slogan;
		this.clan_xp = clan_xp;
		this.clan_xu = clan_xu;
		this.clan_luong = clan_luong;
		lvDetail.setExp(clan_xp);
		String[] members = member.split(",");
		for(int i = 0;i<members.length;i++){
//			Char p = new Char();
			// kiem tra xem nguoi choi co cung idbang hoi ko, neu ko thi ko add vao
			try {
				if(Database.instance.getIdClanChar(Integer.parseInt(members[i]))==clan_id){
					clan_member.put(Integer.parseInt(members[i]), Integer.parseInt(members[i]));
					v_clan_member.add(Integer.parseInt(members[i]));
				}
			} catch (Exception e) {
			}
			/*Database.instance.getCharbyID(p, Integer.parseInt(members[i]));
			if(p!= null)
				clan_member.put(Integer.parseInt(members[i]), p);
				*/
		}
		String[] idMapOwner = map_owner.split(",");
		for(int i = 0 ; i< idMapOwner.length;i++){
			int IdmapOwner = Integer.parseInt(idMapOwner[i]);
			if(IdmapOwner > -1 ){
				v_map_owner.add(IdmapOwner);
				Map m = RealController.mapList.get(IdmapOwner);
				if(m!=null){
					m.setClan_owning(clan_id);
				}
			}
		}
		setItemInventory(inventory);
		setHistoryDonate(historyDonate);
//		String[] items = inventory.split(",");
//		for(int i = 0;i<items.length;i++){
//			
//		}
	}
	public boolean checkManhBanDo(int sl){
		int count[]={0,0,0,0};
		for(int i=0;i<inventory.length;i++){
			if(inventory[i]!=null){
				if(inventory[i].isManhBanDo()){
					count[inventory[i].getIdTemplate()-ItemTemplate.MANH_BAN_DO_1]++;
				}
			}
		}
		if(count[0]>=sl&&count[1]>=sl&&count[2]>=sl&&count[3]>=sl)
			return true;
		return false;
	}
	public boolean checkHaveItemByIdTemplate(int idTemplate){
		synchronized (inventory) {
			for(int i=0;i<inventory.length;i++){
				if(inventory[i]!=null){
					if(inventory[i].getIdTemplate()==idTemplate){
						return true;
					}
				}
			}
			return false;
		}
	}
	public void delQuantityIem(int sl,int idTemplate){
		synchronized (inventory) {
			for(int i=0;i<inventory.length;i++){
				if(inventory[i]!=null){
					if(inventory[i].getIdTemplate()==idTemplate){
						inventory[i].subQuantity(sl);
						if(inventory[i].getQuantity()<=0)
							inventory[i]=null;
						Database.instance.save_Clan(this);
						break;
					}
				}
			}
		}
	}
	public void doUseItem(int id,int sl){
		synchronized (inventory) {
			Actor ac = inventory[id];
			if (ac != null) {
				ac.subQuantity(sl);
				if (ac.getQuantity() <= 0)
					inventory[id]=null;
				Database.instance.save_Clan(this);
			}
		}
	}
	public void delQuantityIem(int sl,int[] idTemplate){
		synchronized (inventory) {
			for(int j=0;j<idTemplate.length;j++){
				for(int i=0;i<inventory.length;i++){
					if(inventory[i]!=null){
						if(inventory[i].getIdTemplate()==idTemplate[j]){
							inventory[i].subQuantity(sl);
							if(inventory[i].getQuantity()<=0)
								inventory[i]=null;
							break;
						}
					}
				}
			}
			Database.instance.save_Clan(this);
		}
	}
	public boolean addItemClan(Actor item){
		int possNull=-1;
		synchronized (inventory) {
			for(int i=0;i<inventory.length;i++){
				if (inventory[i] == null && possNull == -1) {
					possNull = i;
					if(item.isItem())
						break;
				}else if(inventory[i]!=null){
					if(inventory[i].getIdTemplate()==item.getIdTemplate() && item.isItemGoup()){
						inventory[i].addQuantity(item.getQuantity());
						Database.instance.save_Clan(this);
						return true;
					}
				}
			}
		}	
		if(possNull!=-1){
			inventory[possNull]=item.clone();
			inventory[possNull].id=(short)possNull;
			Database.instance.save_Clan(this);
			return true;
		}
		return false;
	}
	public static void saveALlClan(){
		
		for(int i=0;i<V_ALL_CLAN.size();i++){
			try {
				Database.instance.save_Clan(V_ALL_CLAN.get(i)); 
			} catch (Exception e) {
			}
		}
	}
	public synchronized void addXu(long xu){
		clan_xu+=xu;
		if(clan_xu<0)
			clan_xu=0;
	}
	public synchronized void addLuong(int luong){
		clan_luong+=luong;
		if(clan_luong<0)
			clan_luong=0;
	}
	public void addMember(Char p) {
		synchronized (clan_member) {
			if (clan_member.size() < memberPerLevel[lvDetail.lv/10]) {
				p.idClan = clan_id;
				p.chucvu_clan = THANH_VIEN;
//			clan_member.put(p.charDBID, p);
				clan_member.put(p.charDBID, p.charDBID);
				v_clan_member.add(p.charDBID);
//			memberDBID.put(p.getName(), p.charDBID);
				if(v_clan_member.size()>=10){
					timeDelClanAuto=0;
				}
				p.point_cong_hien=0;
				p.xu_gop_bang=0;
				if(TopInfo.ALL_CHAR.get(p.charDBID)!=null){
					TopInfo.ALL_CHAR.get(p.charDBID).chucvu_clan=THANH_VIEN;
					TopInfo.ALL_CHAR.get(p.charDBID).updateInfo(p);
				}else{
					TopInfo.ALL_CHAR.put(p.charDBID,p.createCharInfo());
				}
				Database.instance.updateChucVuClan(p.charDBID, p.chucvu_clan);
				Database.instance.save_clanMemberInfo(this);
			}else{
				p.sendMessage(MessageCreator.createServerAlertMessage(Text.CLAN_FULL_MEMBER, ""));
			}
			
		}
	}
	public void sendInfoCapQuyenAllClan(String info){
		for(int i=0;i<v_clan_member.size();i++){
			Char p=CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
			if(p!=null){
				p.sendMessage(MessageCreator.createServerNotifyWhite(info));
			}
		}
	}
	public void kickMember(int charDBID,String nameCharKick) {
		CharInfo cinfo=TopInfo.ALL_CHAR.get(charDBID);
		if(cinfo!=null){
			cinfo.chucvu_clan=3;
			cinfo.id_clan=-1;
			cinfo.cong_hien_clan=0;
			Char c=CharManager.instance.getCharByCharDbID(charDBID);
			if(c==null){
				c=CharManager.instance.getCharByCharDbIDOut(charDBID);
			}
			if(c!=null){
				c.sendMessage(MessageCreator.createServerNotifyWhite(cinfo.name+" đã bị khai trừ khỏi bang hội."));
				c.outClan(this,true);
			}else{
				cinfo.alertLogin="Bạn đã bị "+nameCharKick.toUpperCase()+" khai trừ khỏi bang "+clan_name.toUpperCase();
			}
		}
		clan_member.remove(charDBID);
		for(int i=0;i<v_clan_member.size();i++){
			if(v_clan_member.get(i)==charDBID){
				v_clan_member.remove(i);
//				break;
			}else{
				Char p=CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
				if(p!=null){
					p.sendMessage(MessageCreator.createServerNotifyWhite(cinfo.name+" đã bị khai trừ khỏi bang hội."));
				}
			}
		}
		Database.instance.save_clanMemberInfo(this);
		Database.instance.saveOrtherLog("", cinfo.name, "bi "+nameCharKick+" duoi khoi bang", "kickclan"); 
	
	}

	public void outClan(Char c) {
		CharInfo cinfo=TopInfo.ALL_CHAR.get(c.charDBID);
		if(cinfo!=null){
			cinfo.chucvu_clan=3;
			cinfo.id_clan=-1;
			cinfo.cong_hien_clan=0;
		}
		clan_member.remove(c.charDBID);
		for(int i=0;i<v_clan_member.size();i++){
			if(v_clan_member.get(i)==c.charDBID){
				v_clan_member.remove(i);
				// thong bao cho toan bang la c da roi bang
//				break;
			}else{
				Char p=CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
				if(p==null){
					p=CharManager.instance.getCharByCharDbIDOut(v_clan_member.get(i));
				}
				if(p!=null){
					p.sendMessage(MessageCreator.createServerNotifyWhite(c.charname+" đã rời khỏi bang hội"));
				}
			}
		}
		Database.instance.save_clanMemberInfo(this);
		Database.instance.updateChucVuClan(c.charDBID, THANH_VIEN);
	}

	public void set_PhoBC(int charDBID) {

	}

	public void set_Truonglao(int charDBID) {

	}

	public void donate_Xu(Char p, long amount) {
		if (p == null)
			return;
		if (p.getxu() < amount)
			return;
		clan_xu += amount;
		p.subXu(amount);
//		p.xu -= amount;
		final Char pp=p;
//		ThreadPool.instant.workList.add(new Runnable() {
//			public void run() {
				Database.instance.save_Clan(Clan.this);
				Database.instance.saveChar(pp, false);
//			}
//		});
		sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite(p.getName()+" vừa góp "+amount+" xu vào ngân quỹ bang hội"));
		Database.instance.saveAllLog("", p.charname, "gop "+amount+" xu vao bang", "clandonatexu");
	}

	public void donate_Luong(Char p, int amount) {
		if (p == null)
			return;
		if (p.getLuong() < amount)
			return;
		clan_luong += amount;
//		p.luong -= amount;
		p.subLuong(amount);
		final Char pp=p;
//		ThreadPool.instant.workList.add(new Runnable() {
//			public void run() {
//				Database.instance.saveChar(pp, false);
				Database.instance.save_Clan(Clan.this);
				Database.instance.saveChar(pp, false);
//			}
//		});
		sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite(p.getName()+" vừa góp "+amount+" lượng vào ngân quỹ bang hội"));
		Database.instance.saveAllLog("", p.charname, "gop "+amount+" luong vao bang", "clandonateluong");
	}
	
	public String getInfoSaveMember(){
		String info ="";
		for(int i =0;i<v_clan_member.size();i++){
			info+= v_clan_member.get(i)+",";
		}
		return !info.equals("")?info.substring(0,info.length()-1):"";
	}
	
	public static void RequestCreateClan(Char p){
		if(p.idClan > -1){
			p.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.NPC_NGON_HY, 0,  new String[]{Text.CLAN_NAME,Text.INIT_CLAN_NAME}, new int[]{MessageCreator.TYPE_ANY,MessageCreator.TYPE_ANY}, Text.CREATE_CLAN, Text.CREATE_CLAN, Text.WARNING_CREATE_CLAN));
			return;
		}
		if(p.getLuong() < Map.PRICE_CREATE_CLAN){
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MONEY, ""));
			return;
		}
		try {
			Message m = new Message(CMD_SERVER.SELECT_CLAN_ICON);
			Collection<IconClan> listIcon = Map.allIconClan.values();// tam thoi
			m.dos.writeByte(listIcon.size());
			for (IconClan icon : listIcon) {	
				m.dos.writeShort(icon.idIcon);
				m.dos.writeInt(icon.price);
			}
			p.sendMessage(m);
		} catch (IOException e) {
			
		}
	}
	public boolean isCharNhuongQuyen(String name){
		return name.equals(charNhuongQuyen);
	}
	public boolean isDangNhuongQuyen(){
		return System.currentTimeMillis()-timeNhuongQuyen<0;
	}
	public static String CHUC_VU_FULL[]={"Bang chủ","Phó bang","Trưởng lão","Thành viên"};
	static String CHUC_VU[]={"[BC]","[PB]","[TL]",""};
	public void sendListMember(Char p){
		Vector<CharInfo>info=new Vector<CharInfo>();
		Vector<CharInfo>infoPB=new Vector<CharInfo>();
		Vector<CharInfo>infoTl=new Vector<CharInfo>();
		Vector<CharInfo>infoMember=new Vector<CharInfo>();
		for(int i=0;i<v_clan_member.size();i++){
			CharInfo cc=TopInfo.ALL_CHAR.get(v_clan_member.get(i));
			if(cc!=null){
				CharInfo c=cc.clone();
				if(c.chucvu_clan==BANG_CHU&&!clan_master.equals(c.name)){
					c.chucvu_clan=THANH_VIEN;
					TopInfo.ALL_CHAR.get(v_clan_member.get(i)).chucvu_clan=THANH_VIEN;
				}
				c.name+=CHUC_VU[c.chucvu_clan];
				
	//			info.add(c);
				if(c.chucvu_clan==BANG_CHU){
					info.add(c);
				}else if(c.chucvu_clan==PHO_BANG_CHU){
					infoPB.add(c);
				}else if(c.chucvu_clan==TRUONG_LAO){
					infoTl.add(c);
				}else {
					infoMember.add(c);
				}
			}
		}
		for(int i=0;i<infoPB.size();i++)
			info.add(infoPB.get(i));
		for(int i=0;i<infoTl.size();i++)
			info.add(infoTl.get(i));
		for(int i=0;i<infoMember.size();i++)
			info.add(infoMember.get(i));
		/*for(int i=0;i<v_clan_member.size();i++){
			CharInfo c=TopInfo.ALL_CHAR.get(v_clan_member.get(i)).clone();
			c.name+=CHUC_VU[c.chucvu_clan];
			info.add(c);
		}*/
		p.sendMessage(MessageCreator.createMsgListMemClan(info,Text.TITLE_LIST_MEM_CLAN,p));
	}
	public static byte MAX_PHO_BANG=2;
	public static byte MAX_TRUUONG_LAO=5;
	public boolean isFullSoLuongChucVu(int chucvu){
		if(chucvu==THANH_VIEN)
			return false;
		int count=0;
		for(int i=0;i<v_clan_member.size();i++){
			CharInfo cc=TopInfo.ALL_CHAR.get(v_clan_member.get(i));
			if(cc!=null){
				CharInfo c=TopInfo.ALL_CHAR.get(v_clan_member.get(i)).clone();
				if(c.chucvu_clan==chucvu)
					count++;
			}
		}
		if(chucvu==PHO_BANG_CHU&&count>=2)
			return true;
		if(chucvu==TRUONG_LAO&&count>=5)
			return true;
		return false;
	}
	public Vector<CharInfo> getListMember(Char p){
		Vector<CharInfo>info=new Vector<CharInfo>();
		Vector<CharInfo>infoPB=new Vector<CharInfo>();
		Vector<CharInfo>infoTl=new Vector<CharInfo>();
		Vector<CharInfo>infoMember=new Vector<CharInfo>();
		for(int i=0;i<v_clan_member.size();i++){
			CharInfo cc=TopInfo.ALL_CHAR.get(v_clan_member.get(i));
			if(cc!=null){
				CharInfo c=cc.clone();
				if(c.chucvu_clan==BANG_CHU&&!clan_master.equals(c.name)){
					c.chucvu_clan=THANH_VIEN;
					TopInfo.ALL_CHAR.get(v_clan_member.get(i)).chucvu_clan=THANH_VIEN;
				}
	//			info.add(c);
				if(c.chucvu_clan==BANG_CHU)
					info.add(c);
				else if(c.chucvu_clan==PHO_BANG_CHU)
					infoPB.add(c);
				else if(c.chucvu_clan==TRUONG_LAO)
					infoTl.add(c);
				else infoMember.add(c);
			}
		}
		for(int i=0;i<infoPB.size();i++)
			info.add(infoPB.get(i));
		for(int i=0;i<infoTl.size();i++)
			info.add(infoTl.get(i));
		for(int i=0;i<infoMember.size();i++)
			info.add(infoMember.get(i));
		return info;
//		p.sendMessage(MessageCreator.createMsgListMemClan(info,Text.TITLE_LIST_MEM_CLAN,p));
	}
	public String getPercent() {
		return (lvDetail.percent / 10) + "." + (lvDetail.percent % 10) + "%";
	}
	public long getTimeDelClan(){
		long time=0;
		if(timeDelClanAuto>0){
			time=(timeDelClanAuto-System.currentTimeMillis())/1000;
			return time>0?time:0;
		}
		if(timeDelClan>0){
			time=(timeDelClan-System.currentTimeMillis())/1000;
			return time>0?time:0;
		}
		return 0;
	}
	public boolean clanBeDel(){
		if(timeDelClan>0&&(timeDelClan-System.currentTimeMillis())>0)
			return true;
		else {
			timeDelClan=0;
		}
		return false;
	}
	public CharVanTieu checkMemVanTieu(Char p){
		for(int i=0;i<charvantieu.size();i++){
			if(charvantieu.get(i).chardbid==(p.charDBID))
				return charvantieu.get(i);
		}
		return null;
	}
	public void removeCharVanTieu(Char p){
		for(int i=0;i<charvantieu.size();i++){
			if(charvantieu.get(i).chardbid==(p.charDBID)){
				charvantieu.remove(i);
				break;
			}
		}
	}
	public int checkCanReceiveGiftBaoTieu(Char p){
		for(int i=0;i<charvantieu.size();i++){
			if(charvantieu.get(i).chardbid==(p.charDBID))
				return charvantieu.get(i).getTypeBaoTieu();
		}
		return -1;
	}
	public String getInfoNhanQuaBaoTieu(){
		String info="";
		for(int i=0;i<charvantieu.size();i++){
			try {
				CharVanTieu c=charvantieu.get(i);
				c.isFinish=true;
				info+=c.charname+" "+c.getTypeBaoTieu()+" , ";
				Char cc=CharManager.instance.getCharByCharDbID(c.chardbid);
				if(cc!=null)
				cc.sendInfoTimeCountDown(Text.BAO_TIEU+": "+(Util5L.converSecon2hours((int)c.time/1000)),Char.ID_TIME_BAO_TIEU,(int)c.time/1000, 0, -1);
			} catch (Exception e) {
			}
		}
		return info;
	}
	public Vector<InfoAlertSystem>getClanInfoSend2Client(Char p){
		Vector<InfoAlertSystem>allInfoalert=new Vector<InfoAlertSystem>();
		InfoAlertSystem info=new InfoAlertSystem();
		info.title="Bang: "+clan_name;
		info.option.add("- "+Text.VIET_TAT+": "+alias_name);
		info.option.add("- "+Text.BANG_CHU+": "+clan_master);
		info.option.add("- "+Text.NGAY_TAO+": "+Char.split(clan_dateCreate, ".")[0]);
		long timeDel=getTimeDelClan();
		if(timeDel>0){
			info.option.add("- "+Text.GIAI_TAN_BANG+": "+Util5L.converSecon2hours((int)timeDel));
		}
		allInfoalert.add(info);
		info=new InfoAlertSystem();
		info.title=Text.KHAU_HIEU;
		info.option.add("- "+(slogan.equals("")?Text.NGU_LONG_TRANH_BA:slogan));
		allInfoalert.add(info);
		
		MonsterVantieu mons=(MonsterVantieu)Char.H_MONSTER_VAN_TIEU.get(idMonsTerVanTieu);
		if(mons!=null){
			info=new InfoAlertSystem();
			info.title=Text.VAN_TIEU;		
			long time=(mons.timeVanTieu-System.currentTimeMillis())/1000;
			if(time>0)
			info.option.add("- "+Text.VAN_TIEU+" kết thúc sau: "+Util5L.converSecon2hours((int)time));
			time=(mons.timeTanTrung-System.currentTimeMillis())/1000;
			if(time>0)
			info.option.add("- Thời gian nhận exp hết sau: "+Util5L.converSecon2hours((int)time));
			CharVanTieu c=mons.checkMemVanTieu(p);
			if(c!=null){
				time=c.time/1000;
				if(time>0)
					info.option.add("- Thời gian bảo tiêu: "+Util5L.converSecon2hours((int)time));
			}
			allInfoalert.add(info);
		}else {
			CharVanTieu c=checkMemVanTieu(p);
			if(c!=null){
				info=new InfoAlertSystem();
				info.title=Text.VAN_TIEU;
				long time=c.time/1000;
				if(time>0)
					info.option.add("- Thời gian bảo tiêu: "+Util5L.converSecon2hours((int)time));
			}
			allInfoalert.add(info);
		}
		
		info=new InfoAlertSystem();
		info.title=Text.THONG_TIN_KHAC;
		info.option.add("- "+Text.LEVEL+": "+lvDetail.lv+" + "+getPercent()+"" );
		info.option.add("- "+Text.THANH_VIEN+": "+clan_member.size()+"/"+memberPerLevel[lvDetail.lv/10]);
		info.option.add("- "+Text.LUONG[TeamServer.language]+": "+Util5L.getDotNumber(clan_luong));
		info.option.add("- "+Text.XU[TeamServer.language]+": "+Util5L.getDotNumber(clan_xu));
		info.option.add("- "+Text.DIEM_CONG_HIEN+": "+Util5L.getDotNumber(pointCongHien));
		info.option.add("- "+Text.HANG_DONG+": "+((levelHangDong>-1&&levelHangDong<4)?Text.OPEN:Text.CLOSE));
		info.option.add("- "+Text.CHIEM_KHU);
		if(isChiemMap4x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat4X < DELAY_TIME_ACTIVE){
				minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat4X))/60000);
				s = "  + Kích hoạt +20% exp sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt +20% exp";
			info.option.add(s);
		}
		if(isChiemMap5x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat5X < DELAY_TIME_ACTIVE){
				minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat5X))/60000);
				s = "  + Kích hoạt đuổi ma sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt đuổi ma";
			info.option.add(s);
		}
		if(isChiemMap6x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat6X < DELAY_TIME_ACTIVE){
				minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat6X))/60000);
				s = "  + Kích hoạt +30% xu sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt +30% xu";
			info.option.add(s);
		}
		if(isChiemMap7x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat7X < DELAY_TIME_ACTIVE){
				minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat7X))/60000);
				s = "  + Kích hoạt +20% st sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt +20% st";
			info.option.add(s);
		}
		if(isChiemMap8x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat8X < DELAY_TIME_ACTIVE){
				minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat8X))/60000);
				s = "  + Kích hoạt -10% st sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt -10% st";
			info.option.add(s);
		}
//		System.out.println("THOI GIAN NHUONG QUYEN "+(timeNhuongQuyen)+" >> "+(timeNhuongQuyen-System.currentTimeMillis()));
		if(getInfoNhuongQuyen()!=null){
			info.option.add("- " + Text.DANG_NHUONG_QUYEN_CHO.replace("#", charNhuongQuyen));
			String t=Util5L.converSecon2hours((int)(timeNhuongQuyen-System.currentTimeMillis())/1000);
			info.option.add("- " + Text.NHUONG_QUYEN_HOAN_THANH.replace("#",t));
		}
		if(p!=null&&p.timeOutClan>0){
			long time =(p.timeOutClan-System.currentTimeMillis())/60000;
			if(time<=0)
				time=1;
			info.option.add("- "+Text.ROI_BANG_SAU.replaceFirst("#", time+""));
		}
		allInfoalert.add(info);
		return allInfoalert;
	}
	public void CLAN_INFO(Char p){
		Vector<InfoAlertSystem>allInfoalert=new Vector<InfoAlertSystem>();
		InfoAlertSystem info=new InfoAlertSystem();
		info.title="Bang: "+clan_name;
		info.option.add("- Viết tắt: "+alias_name);
		info.option.add("- Khẩu hiệu: "+slogan);
		info.option.add("- Bang chủ: "+clan_master);
		info.option.add("- Ngày tạo: "+Char.split(clan_dateCreate, ".")[0]);
		long timeDel=getTimeDelClan();
		if(timeDel>0){
			info.option.add("- "+Text.GIAI_TAN_BANG+": "+Util5L.converSecon2hours((int)timeDel));
		}
		allInfoalert.add(info);
		info=new InfoAlertSystem();
		info.title="Thông tin khác";
		info.option.add("- Cấp độ: "+lvDetail.lv);
		info.option.add("- Thành viên: "+clan_member.size()+"/"+memberPerLevel[lvDetail.lv/10]);
		info.option.add("- "+Text.LUONG[TeamServer.language]+": "+Util5L.getDotNumber(clan_luong));
		info.option.add("- "+Text.XU[TeamServer.language]+": "+Util5L.getDotNumber(clan_xu));
		info.option.add("- "+Text.DIEM_CONG_HIEN+": "+pointCongHien);
		info.option.add("- "+Text.CHIEM_KHU);
		if(isChiemMap4x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat4X < DELAY_TIME_ACTIVE){
				minute = (int) ((System.currentTimeMillis() - timeKichHoat4X)/60000);
				s = "  + Kích hoạt +20% exp sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt +20% exp";
			info.option.add(s);
		}
		if(isChiemMap5x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat5X < DELAY_TIME_ACTIVE){
				minute = (int) ((System.currentTimeMillis() - timeKichHoat5X)/60000);
				s = "  + Kích hoạt đuổi ma sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt đuổi ma";
			info.option.add(s);
		}
		if(isChiemMap6x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat6X < DELAY_TIME_ACTIVE){
				minute = (int) ((System.currentTimeMillis() - timeKichHoat6X)/60000);
				s = "  + Kích hoạt +30% xu sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt +30% xu";
			info.option.add(s);
		}
		if(isChiemMap7x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat7X < DELAY_TIME_ACTIVE){
				minute = (int) ((System.currentTimeMillis() - timeKichHoat7X)/60000);
				s = "  + Kích hoạt +20% st sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt +20% st";
			info.option.add(s);
		}
		if(isChiemMap8x()){
			String s = "";
			int minute = 0 ;
			if(System.currentTimeMillis() - timeKichHoat8X < DELAY_TIME_ACTIVE){
				minute = (int) ((System.currentTimeMillis() - timeKichHoat8X)/60000);
				s = "  + Kích hoạt -10% st sau: "+getTime(minute);
			}else
				s = "  + Có thể kích hoạt -10% st";
			info.option.add(s);
		}
		allInfoalert.add(info);
		MessageCreator.createListAlert(alias_name,allInfoalert, p,idIcon+DataGame.ID_IMG_ICON_CLAN);
	}
	public static String getTime(int minute){
		int hour = 0;
		if(minute > 60){
			hour = minute/60;
			minute = minute % 60;
		}
		if(hour > 0)
			return hour+"giờ "+minute+" phút";
		else return minute+" phút";
	}
	public void Clan_Disband(){
//		isDeleted = 1;
//		Collection<Char> listmember = clan_member.values();
//		for(Char c : listmember){
//			if(CharManager.instance.getCharByCharDbID(c.charDBID) != null){
//				c.sendMessage(MessageCreator.createServerNotifyWhite("Bang chủ vừa giải tán bang hội."));
//			}
//			c.chucvu_clan = THANH_VIEN;
//			clan_member.remove(c.charDBID).idClan = -1;
//			Database.instance.save_Clan(this);
//		}		
	}
	public void update_ClanInfo(){
		if(timeNhuongQuyen>0&&timeNhuongQuyen-System.currentTimeMillis()<=0){// hoan thanh viec nhuong quyen
			Char cmaster=CharManager.instance.getCharByCharName(clan_master);
			Char cnhuongquyen=CharManager.instance.getCharByCharName(charNhuongQuyen);
			boolean masterOn=false,nhuongquyenon=false;
			if(cmaster==null){
				cmaster=new Char();
				cmaster=Database.instance.getChar(cmaster, clan_master);
			}else masterOn=true;
			if(cnhuongquyen==null){
				cnhuongquyen=new Char();
				cnhuongquyen=Database.instance.getChar(cnhuongquyen, charNhuongQuyen);
			}else nhuongquyenon=true;
			timeNhuongQuyen=0;
			clan_master=charNhuongQuyen;
			charNhuongQuyen="";
			CharInfo cmt=TopInfo.ALL_CHAR.get(cmaster.charDBID);
			cmt.chucvu_clan=THANH_VIEN;
			cmt.timeOnlineClan=0;
			
			cmaster.chucvu_clan=THANH_VIEN;
			cmaster.timeOnlineClan=0;
			
			CharInfo cnq=TopInfo.ALL_CHAR.get(cnhuongquyen.charDBID);
			cnq.chucvu_clan=BANG_CHU;
			cnq.timeOnlineClan=0;
			
			cnhuongquyen.chucvu_clan=BANG_CHU;
			cnhuongquyen.timeOnlineClan=0;
			
			Database.instance.savePInfoChar(cmaster.charDBID, cmaster.getPinfo());
			Database.instance.savePInfoChar(cnhuongquyen.charDBID, cnhuongquyen.getPinfo());
			Database.instance.saveOrtherLog(clan_name, clan_master, cmaster.charname+" nhuong quyen xong cho "+cnhuongquyen.charname, "fnnhuongquyen"); 
			sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite(Text.FINISH_NHUONG_QUYEN_BANG_CHU.replace("#",cmaster.charname).replace("@", cnhuongquyen.charname)));
			Database.instance.save_Clan(this);
			if(masterOn){
				cmaster.sendMessage(MessageCreator.createMainCharInfoMessage(cmaster));
				cmaster.sendCharInfo2Near();
			}
			if(nhuongquyenon){
				cnhuongquyen.sendMessage(MessageCreator.createMainCharInfoMessage(cnhuongquyen));
				cnhuongquyen.sendCharInfo2Near();
			}
		}
		BangHoiDangLuyenCong();
		updateInventoryClan();
	}
	
	public void sendMessage2OnlineMember(Message m){
		for(int i=0;i<v_clan_member.size();i++){
			try {
				Char p=CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
				if(p!=null){
					p.sendMessage(m);
				}
			} catch (Exception e) {
			}
		}
	}
	public String nMemberOnline(){
		int mems = 0;
//		Collection<Char> listmember = clan_member.values();
//		for(Char c : listmember){
//			if(CharManager.instance.getCharByCharDbID(c.charDBID) != null){
//				mems++;
//			}
//		}
		return mems+"/"+memberPerLevel[lvDetail.lv/10];
	}
	public void setInfoClan(String info){
		if(info!=null&&!info.equals("")){
			String data[]=Char.split(info, ",");
			try {
				charNhuongQuyen=data[0];
				timeNhuongQuyen=Long.parseLong(data[1]);
				MOC_THIEN_DINH = Byte.parseByte(data[2]);
				isOpenLanhDiaBang=(Byte.parseByte(data[3])==1);
				pointCongHien=Long.parseLong(data[4]);
				DaLuyenCong = (Byte.parseByte(data[5])==1);
				levelHangDong=Byte.parseByte(data[6]);
				TongKhuVucChiem = Byte.parseByte(data[7]);
				setListMemberDonate(data[8]);
			} catch (Exception e) {
			}
			try{
				solantrieutap = Byte.parseByte(data[9]);
			}catch(Exception e){
			}
			try{
				setTimeActiveKhu(data[10]);
			}catch(Exception e){
			}
			try{
				setTimeChiemKhu(data[11]);
			}catch(Exception e){
			}
			try{
				totalVanTieu=Byte.parseByte(data[12]);
			}catch(Exception e){
			}
			try{
				themluotVanTieu=Byte.parseByte(data[13]);
			}catch(Exception e){
			}
		}
	}
	public void setTimeChiemKhu(String info){
		if(info!=null&&!info.equals("")){
			String data[]=Char.split(info, ":");
			try{
				timeChiemKhu4X = Long.parseLong(data[0]);
			}catch(Exception e){
			}
			try{
				timeChiemKhu5X = Long.parseLong(data[1]);
			}catch(Exception e){
			}
			try{
				timeChiemKhu6X = Long.parseLong(data[2]);
			}catch(Exception e){
			}
			try{
				timeChiemKhu7X = Long.parseLong(data[3]);
			}catch(Exception e){
			}
			try{
				timeChiemKhu8X = Long.parseLong(data[4]);
			}catch(Exception e){
			}
		}
	}
	public void setTimeActiveKhu(String info){
		if(info!=null&&!info.equals("")){
			String data[]=Char.split(info, ":");
			try{
				timeKichHoat4X = Long.parseLong(data[0]);
			}catch(Exception e){
			}
			try{
				timeKichHoat5X = Long.parseLong(data[1]);
			}catch(Exception e){
			}
			try{
				timeKichHoat6X = Long.parseLong(data[2]);
			}catch(Exception e){
			}
			try{
				timeKichHoat7X = Long.parseLong(data[3]);
			}catch(Exception e){
			}
			try{
				timeKichHoat8X = Long.parseLong(data[4]);
			}catch(Exception e){
			}
		}
	}
	public synchronized void addPointCongHien(int point){
		pointCongHien+=point;
		if(pointCongHien<0)
			pointCongHien=0;
	}
	public String getInfoNhuongQuyen(){
		if(timeNhuongQuyen>0&&(timeNhuongQuyen-System.currentTimeMillis()>0)){
//			info.option.add("- " + Text.DANG_NHUONG_QUYEN_CHO.replace("#", cl.charNhuongQuyen));
			String t=Util5L.converSecon2hours((int)(timeNhuongQuyen-System.currentTimeMillis())/1000);
//			info.option.add("- " + Text.NHUONG_QUYEN_HOAN_THANH.replace("#",t));
			return Text.INFO_NHUONG_QUYEN.replace("#", charNhuongQuyen).replace("@", t);
		}
		return null;
	}
	String charNhuongQuyen="";
	long timeNhuongQuyen=0;
	public String getInfoActiveKhuChiem(){
		String info = ""+timeKichHoat4X;
		info+=":"+timeKichHoat5X;
		info+=":"+timeKichHoat6X;
		info+=":"+timeKichHoat7X;
		info+=":"+timeKichHoat8X;
		return info;
	}
	public String getInfoTimeKhu(){
		String info =""+timeChiemKhu4X;
		info+=":"+timeChiemKhu5X;
		info+=":"+timeChiemKhu6X;
		info+=":"+timeChiemKhu7X;
		info+=":"+timeChiemKhu8X;
		return info;
	}
	public String getInfoClan(){
		String info=charNhuongQuyen;
		info+=","+timeNhuongQuyen;
		info+=","+MOC_THIEN_DINH;
		info+=","+(isOpenLanhDiaBang?1:0);
		info+=","+pointCongHien;
		info+=","+(DaLuyenCong?1:0);
		info+=","+levelHangDong;
		info+=","+TongKhuVucChiem;
		info+=","+getInfoSaveMemberDonate();
		info+=","+solantrieutap;
		info+=","+getInfoActiveKhuChiem();
		info+=","+getInfoTimeKhu();
		info+=","+totalVanTieu;
		info+=","+themluotVanTieu;
		return info;
	}
	public Vector<Item> getAllItemBag() {
		Vector<Item> v = new Vector<Item>();
		Actor ac;
		for (int i = 0; i < inventory.length; i++) {
			ac =inventory[i];
			if (ac != null) {
				v.add((Item) ac);
			}
		}
		return v;
	}
	public void setItemInventory(String data){
		try {
			if (data == null || data.equals(""))
				return;
			String info[] = Char.split(data, ">");
			int count = 0;
			String infoLog = "";
			for (int i = 0; i < info.length; i++) {
				Item it = new Item(Actor.CAT_ITEM);
				String itdata[] = Char.split(info[i], "|");
				it.initInfoBasic(itdata[0]);
				it.initOption(itdata[1]);
				if(it.isBookSkill()){
					Database.instance.saveOrtherLog("", "chienthan","tich thu sach "+it.getName(),"ttclanbook");
					continue;
				}
				try {
					if(it.getItemTemplate().type==49||it.isXu()){// item toc
						continue;
					}
				} catch (Exception e) {
				}
				for (int j = 0; j < inventory.length; j++) {
					if (inventory[j] == null) {
						it.id = (short) j;
						inventory[j] = it;
						break;
					}
				}
				infoLog += it.getName() + "_" + it.getInfoSave() + " @ ";
			}
			Database.instance.saveOrtherLog("", clan_name, infoLog,"hanhtrangclan");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public String getInfoSaveInventory(){
		String info="";
		for(int i=0;i<inventory.length;i++){
			if(inventory[i]!=null)
			info+=inventory[i].getInfoSave()+">";
		}
		return info.length()>0?info.substring(0,info.length()-1):info;
	}
	public Vector<CharInfo> listMember(){
		Vector<CharInfo> members = new Vector<CharInfo>();
		return members;
	}
	public static int limitLevel = 50;
	public synchronized  void addXPForClan(Char p,long dxp)  {
		if(lvDetail.canUplevel()){
			//co su thay doi level can den truong lng de nang cap
			return;
		}
		lvDetail.addExpUpLevel(lvDetail.getExp() +dxp);
		int newlevel = lvDetail.lv;
		if(newlevel >= limitLevel && limitLevel>-1){
			//Lon hon limit level
			long[]data = lvDetail.getArrXpFromLevel(limitLevel-1);
			lvDetail.setExp(data[0]+data[1]-1);
			newlevel = lvDetail.lv;
		}
		if(newlevel>=lastLevel+1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CLAN_BH_DA_LEN_CAP+ " "+newlevel));
//			sendInfoInboxMessage(Text.CLAN_BH_DA_LEN_CAP+ " "+newlevel);
		}
		lastLevel = (short) newlevel;
		if(lvDetail.canUplevel()){
			//co su thay doi level can den truong lng de nang cap
//			sendInfoInboxMessage(Text.CLAN_CAN_UP_LV+" "+ (lastlevel+1));
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CLAN_CAN_UP_LV+" "+ (lastLevel+1)));
			return;
		}
	}
	public void uplevel(Char p,boolean isTest){
		synchronized (lvDetail) {
			if ((lvDetail.canUplevel() && lastLevel<(limitLevel-1)) || isTest) {
				if(clan_xu < ClanLevelDetail.priceUpLevel[lastLevel][0]){
					p.sendMessage(MessageCreator.createServerAlertMessage(Text.NANG_CAP_BANG_CAN_XU.replaceAll("#", Util5L.getDotNumber(ClanLevelDetail.priceUpLevel[lastLevel][0])), ""));
					return;
				}
				if(clan_luong < ClanLevelDetail.priceUpLevel[lastLevel][2]){
					p.sendMessage(MessageCreator.createServerAlertMessage(Text.NANG_CAP_BANG_CAN_LUONG.replaceAll("#", Util5L.getDotNumber(ClanLevelDetail.priceUpLevel[lastLevel][2])), ""));
					return;
				}
				if(pointCongHien < ClanLevelDetail.priceUpLevel[lastLevel][1]){
					p.sendMessage(MessageCreator.createServerAlertMessage(Text.NANG_CAP_BANG_CAN_DIEM_CONG_HIEN.replaceAll("#", Util5L.getDotNumber(ClanLevelDetail.priceUpLevel[lastLevel][1])), ""));
					return;
				}
				clan_xu-=ClanLevelDetail.priceUpLevel[lastLevel][0];
				clan_luong-=ClanLevelDetail.priceUpLevel[lastLevel][2];
				pointCongHien-=ClanLevelDetail.priceUpLevel[lastLevel][1];
	//			sendMsgToAll(createMsgClanDetail(0,1));
	
				lvDetail.setExp(lvDetail.getExp() +1);
				lastLevel = (short)lvDetail.lv;	
				p.doSendInfoClanTouch();
				//Len cap
	//			maxMember = LevelClan.maxMember[lastlevel-1];
	//			sendInfoInboxMessage(Text.CLAN_DA_LEN_CAP + " "+lastlevel+ ", "+Text.CLAN_MEM_TANG_LEN + " "+ getMaxMember());
				p.sendMessage(MessageCreator.createServerAlertMessage("Bang hội đã được nâng cấp lên cấp " + lastLevel, ""));
				Database.instance.saveOrtherLog("", p.charname, "đã nâng cấp bang "+clan_name+" lên cấp "+lastLevel, "nangcapbang");
				
				Database.instance.save_Clan(this);
			}else{
				p.sendMessage(MessageCreator.createServerAlertMessage(Text.CLAN_CANT_UP, ""));
			}
		}
	}
	public String getInfoSaveMapOwner(){
		String info ="";
		for(int i =0;i<v_map_owner.size();i++){
			info+= v_map_owner.get(i)+",";
		}
		return !info.equals("")?info.substring(0,info.length()-1):"-1";
	}
	public void addMapOwner(int mapid) {
		boolean owned = false;
		for(int i = 0;i<v_map_owner.size();i++){
			if(v_map_owner.get(i) == mapid)
				owned = true;
		}
		if(!owned){
			v_map_owner.add(mapid);
//			Database.instance.save_clanMapOwner(this);
		}
	}
	public void removeMapOwner(int mapid){
		for(int i = 0;i<v_map_owner.size();i++){
			if(v_map_owner.get(i) == mapid ){
				v_map_owner.remove(i);
				break;
			}
		}
		Database.instance.save_clanMapOwner(this);
	}
	public boolean isBangChu(String charname){
		return clan_master.toLowerCase().equals(charname.toLowerCase());
	}
	public static short require_upgrade_MTD[][] = {
		// So luong nguyen lieu - xu nang mhd - xu nang pb
		{10,5,2}, // lv 1
		{20,10,4}, // lv 2
		{30,15,6},
		{40,20,8},
		{50,25,10},
		{60,30,12},
		{70,35,14},
		{80,40,16},
		{90,45,18},
		{100,50,20},
		{110,55,22},
		{120,60,24},
		{130,65,26},
		{140,70,28},
		{150,75,30}, // lv 16
		{160,80,32},
		{170,85,34},
		{180,90,36},
		{190,95,38},
		{200,100,40},
		{210,105,42},
		{220,110,44},
		{230,115,46},
		{240,120,48},
		{250,125,50},
		{260,130,52},
		{270,135,54},
		{280,140,56},
		{290,145,58},
		{300,150,60},
	};
	public void Upgrade_MOC_HUONG_DINH(Char p){
		if(lvDetail.lv < MOC_THIEN_DINH+1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.CLAN+" "+Text.NOT_ENOUGH_LEVEL));
			return;
		}
		if(clan_xu < require_upgrade_MTD[MOC_THIEN_DINH][1]*1000000){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
			return;
		}
		short ngl[] = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.LONG_THACH,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC};
		boolean dungl=true;		
		for(int j = 0;j<ngl.length;j++){
			boolean exist=false;
			for(int i = 0;i<inventory.length;i++){
				Actor it = inventory[i];
				if(it!=null){
					if(it.getIdTemplate()==ngl[j]){
						exist=true;
						if(it.getQuantity()<require_upgrade_MTD[MOC_THIEN_DINH][0]){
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
			String infoLog = "Xu bang trc khi nang "+clan_xu;
			clan_xu -= require_upgrade_MTD[MOC_THIEN_DINH][1]*1000000;
			infoLog+= ";xu bang sau khi nang "+clan_xu;
			synchronized (inventory) {
				for (int j = 0; j < ngl.length; j++) {
					/*for(int i = 0;i<inventory.length;i++){
						Actor it = inventory[i];
						if(it!=null){
							if(it.getIdTemplate()==ngl[j]){
								infoLog+=";"+it.getName()+":"+it.getQuantity();
								it.subQuantity(require_upgrade_MTD[MOC_THIEN_DINH][0]);
								infoLog+="/sau khi nang "+it.getQuantity();
								if (it.getQuantity() <= 0) {
									inventory[i] = null;
									it = null;
								} else {
//									sendMessage(MessageCreator.updateInfoItem(ac, this));
								}
							}
						}
					}	*/
					delQuantityIem(require_upgrade_MTD[MOC_THIEN_DINH][0], ngl[j]);
				}
				Database.instance.save_Clan(this);
			}
			MOC_THIEN_DINH++;
			Database.instance.saveOrtherLog("", p.charname, "update moc thien dinh lv "+MOC_THIEN_DINH+"|| "+infoLog, "upmtd");
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_MUNG_UPGRADE_MTD.replace("#","của bạn").replace("@",""+MOC_THIEN_DINH), ""));
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.CHUC_MUNG_UPGRADE_MTD.replace("#",clan_name).replace("@",""+MOC_THIEN_DINH)));
			if(MOC_THIEN_DINH == 15 || MOC_THIEN_DINH == 30){
				int test = 1;
				short idnpc = RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_2;
				if(MOC_THIEN_DINH == 30){
					idnpc = RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_3;
					test++;
				}
				NpcInfo npc = new NpcInfo();
				npc.stName=new String[1];
				npc.stButton=new String[1];
				npc.stTalk=new String[1];
				npc.x=new int[1];
				npc.y=new int[1];
				npc.xblock=new int[1];
				npc.yblock=new int[1];
				npc.wblock=new int[1];
				npc.hblock=new int[1];
				npc.typeFocus=new int[1];
				npc.idImage=new int[1];
				npc.idIconImage=new int[1];
				npc.idNpc=new int[1];
				for(int j=0;j<1;j++){
					npc.stName[j]= RequestNPCInfoHandler.NAME_NPC[RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_1];
					npc.stButton[j]=Text.NPC_GIAO_TIEP;
					npc.stTalk[j]= RequestNPCInfoHandler.DEFAULT_NPC_TALK[61][0];
					npc.x[j]=20*Map.size;
					npc.y[j]=(27-test)*Map.size;
					npc.xblock[j]=0;
					npc.yblock[j]=0;
					npc.typeFocus[j]=0;
					npc.idImage[j]=idnpc;
					npc.idIconImage[j]=idnpc;
					npc.wblock[j]=0;
					npc.hblock[j]=0;
					npc.idNpc[j]= idnpc;
				}
				Map m = RealController.mapList.get(Map.ID_MAP_BANG);
				for(int i = 0;i< m.ALL_REGION.size();i++){
					try {
						m.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(
								MOC_THIEN_DINH == 15?RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_1:RequestNPCInfoHandler.NPC_MOC_THIEN_DINH_2,Actor.CAT_NPC)
								,m.ALL_REGION.get(i).idRegion);
						m.sendAllPlayerInRegion(MessageCreator.createDynamicNPC(npc),m.ALL_REGION.get(i).idRegion);
					} catch (IOException e) {
					}
				}
			}
			
		}
		else{
			p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ nguyên liệu"));
			return;
		}
	}
	public void GiamDinhPhapBao(byte typePhapBao,Char p){
		if(clan_xu < require_upgrade_MTD[0][2]*1000000){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
			return;
		}
		short idPhapBao = -1;
		short idNguyenLieu = -1;
		switch(typePhapBao){
		case 0: // thanh long dao
			idNguyenLieu = ItemTemplate.PHAP_BAO_DAO_CHUA_GIAM_DINH;
			idPhapBao = ItemTemplate.PHAP_BAO_DAO;
			break;
		}
		short[] listNguyenLieu = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.LONG_THACH,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC,idNguyenLieu,ItemTemplate.NGOC_LUC_BAO};
		boolean dungl=true;		
		for(int j = 0;j<listNguyenLieu.length;j++){
			boolean exist=false;
			for(int i = 0;i<inventory.length;i++){
				Actor it = inventory[i];
				if(it!=null){
					if(it.getIdTemplate()==listNguyenLieu[j]){
						exist=true;
						if(it.isMaterialBang()){
							if(it.getQuantity()<require_upgrade_MTD[0][0]){
								dungl=false;
								break;
							}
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
			String infoLog = "Xu bang trc khi nang "+clan_xu;
			clan_xu -= require_upgrade_MTD[0][2]*1000000;
			infoLog+= ";xu bang sau khi nang "+clan_xu;
			synchronized (inventory) {
				for (int j = 0; j < listNguyenLieu.length; j++) {
					for(int i = 0;i<inventory.length;i++){
						Actor it = inventory[i];
						if(it!=null){
							if(it.getIdTemplate()==listNguyenLieu[j]){
								infoLog+=";"+it.getName()+":"+it.getQuantity();
								if(it.isMaterialBang())
									it.subQuantity(require_upgrade_MTD[0][0]);
								else
									it.subQuantity(1);
								infoLog+="/sau khi nang "+it.getQuantity();
								if (it.getQuantity() <= 0) {
									inventory[i] = null;
									it = null;
								}
								break;
							}
						}
					}			
				}
			}
			Database.instance.save_Clan(this);
			Item it = new Item(Map.All_ITEM_TEMPLATE.get(idPhapBao));
			it.createOptionPhapBao(p);
			addItemClan(it);
			PhapBaoCanGiamDinh = null;
			Database.instance.saveOrtherLog("", p.charname, "giam dinh phap bao "+it.getName()+"|"+infoLog, "giamdinhpb");
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_MUNG_THU_THAP_PB.replace("#","của bạn").replace("@",""+it.getName()), ""));
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.CHUC_MUNG_THU_THAP_PB.replace("#",clan_name).replace("@",""+it.getName())));
		}else{
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_AMOUNT));
			return;
		}
	}
	public long timeHangDong=0;
	public boolean isOverHangDong(){
		if(timeHangDong>0&&timeHangDong-System.currentTimeMillis()<=0)
			return true;
		return false;
	}
	public void openHangDong(Char p){
		if(!isOverHangDong()){
			return;
		}
		timeHangDong=System.currentTimeMillis()+60*60000;
	}
	public int getTimeHangDong(){
		int time = 0;
		time = (int) ((timeHangDong - System.currentTimeMillis()) / 1000);
		if(time > 0)
			return time;
		return 0;
	}
	public synchronized void doOpenGate(Char p,short idNpc) {
		if(!p.map.isMapHangDong())
			return;
		RegionHangDongBang rg=(RegionHangDongBang)p.map.getRegion(clan_id);
		if(rg!=null){
			rg.doOpenGate(idNpc);
			/*int i=idNpc-RequestNPCInfoHandler.NPC_GATE_SINH;
			Message m=(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[idNpc],(short)MapHangDong.ID_NPC[i],
					(short)(MapHangDong.POS_GATE[i][0]*16),(short)(MapHangDong.POS_GATE[i][1]*16),(short)0, (short)0,(byte)0,(byte)0,65, "","",65 (short)MapHangDong.ID_NPC[i],0));
			p.map.sendAllPlayerInRegion(m, clan_id);*/
			
		}
	}
	public boolean canUpgrade(){
		int priceUpClan[]=ClanLevelDetail.priceUpLevel[lvDetail.lv];
		if(clan_xu<priceUpClan[0]||pointCongHien<priceUpClan[1]||clan_luong<priceUpClan[2]){
			return false;
		}
		return true;
	}
	public int getLevelHangDong(){
		return levelHangDong;
	}
	public boolean isFull_Clan_Inventory(int id) {
		for (int i = 0; i < inventory.length; i++) {
			if (inventory[i] == null)
				return false;
			if (!inventory[i].isItem()) {
				if (inventory[i].getItemTemplate().idTemplate == id)
					return false;
			}
		}
		return true;
	}
	public Actor getPhapBapUpgrade(){
		return PhapBaoLuyen;
	}
	public void upgradePhapBao(Char p){
		if(PhapBaoLuyen.level >= MOC_THIEN_DINH){
			p.sendMessage(MessageCreator.createServerNotifyWhite("Cần cải tạo Mộc Hương Đỉnh đến cấp tiếp theo để luyện bảo vật"));
			return;
		}
		if(clan_xu < require_upgrade_MTD[PhapBaoLuyen.level][2]*1000000){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_MONEY));
			return;
		}
		short[] listNguyenLieu = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.LONG_THACH,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC,ItemTemplate.NGOC_LUC_BAO};
		boolean dungl=true;		
		for(int j = 0;j<listNguyenLieu.length;j++){
			boolean exist=false;
			for(int i = 0;i<inventory.length;i++){
				Actor it = inventory[i];
				if(it!=null){
					if(it.getIdTemplate()==listNguyenLieu[j]){
						exist=true;
						if(it.isMaterialBang()){
							if(it.getQuantity()<require_upgrade_MTD[PhapBaoLuyen.level][0]){
								dungl=false;
								break;
							}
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
			String infoLog = "Xu bang trc khi nang "+clan_xu;
			clan_xu -= require_upgrade_MTD[PhapBaoLuyen.level][2]*1000000;
			infoLog+= ";xu bang sau khi nang "+clan_xu;
			synchronized (inventory) {
				for (int j = 0; j < listNguyenLieu.length; j++) {
					for(int i = 0;i<inventory.length;i++){
						Actor it = inventory[i];
						if(it!=null){
							if(it.getIdTemplate()==listNguyenLieu[j]){
								infoLog+=";"+it.getName()+":"+it.getQuantity();
								if(it.isMaterialBang())
									it.subQuantity(require_upgrade_MTD[PhapBaoLuyen.level][0]);
								else
									it.subQuantity(1);
								infoLog+="/sau khi nang "+it.getQuantity();
								if (it.getQuantity() <= 0) {
									inventory[i] = null;
									it = null;
								}
								break;
							}
						}
					}			
				}
			}
			Database.instance.save_Clan(this);
			PhapBaoLuyen.level = (short) (PhapBaoLuyen.level+1);
			Database.instance.saveOrtherLog("", p.charname, "nang cap phap bao "+PhapBaoLuyen.getName()+"|"+infoLog, "upgradepb");
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.CHUC_MUNG_UPGRADE_PHAP_BAO.replace("#","của bạn").replace("@",""+PhapBaoLuyen.getName()), ""));
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.CHUC_MUNG_UPGRADE_PHAP_BAO.replace("#",clan_name).replace("@",""+PhapBaoLuyen.getName())));
			PhapBaoLuyen = null;
		}else{
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NOT_ENOUGH_AMOUNT));
			return;
		}
	}
	public Actor getPBCanGiamDinh(){
		return PhapBaoCanGiamDinh;
	}
	public Actor getItemBang(int id){
		return inventory[id];
	}
	public boolean isBangHoiDaLuyenCong(){
		return DaLuyenCong;
	}
	
	int expLuyenCong = 0;
	long timeLuyenCong = 0;
	long lastTimeNhanExp = 0;
	boolean doLuyenCong = false;
	public void doBangHoiLuyenCong(int exp) {
		doLuyenCong = true;
		timeLuyenCong = System.currentTimeMillis() + 30*60000;
		expLuyenCong = exp;
	}
	public void BangHoiDangLuyenCong(){
		if(doLuyenCong){
			long now = System.currentTimeMillis();
			if(now - timeLuyenCong < 0){
				if(now-lastTimeNhanExp > 60000){
					lastTimeNhanExp = now;
					for(int i = 0;i < v_clan_member.size();i++){
						Char p = CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
						if(p != null){
							if(p.map.isMapLanhDiaBang()){
								p.timeLuyenCong++;
								int bonus = 0;
								if(expLuyenCong == 500000){
									bonus = p.lvDetail.lv*500;
								}else if(expLuyenCong == 250000){
									bonus = p.lvDetail.lv*250;
								}else
									bonus = p.lvDetail.lv*100;
								int expGet = expLuyenCong + bonus;
								p.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được "+/*expLuyenCong*/expGet + " điểm kinh nghiệm"));	
								try {		
									Map.addXPForCharNoItem(p, /*expLuyenCong*/expGet, false);			
								} catch (IOException e) {					
								}
							}						
						}
					}
				}
			}else{
				doLuyenCong = false;
				for(int i = 0;i < v_clan_member.size();i++){
					Char p = CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
					if(p != null){
						if(p.map.isMapLanhDiaBang()){
							p.checkFinishQuestAnMay(QuestTemplate.TYPE_THAM_GIA_HD_BANG, 0, 0, 0);
							if(p.timeLuyenCong >= 15){
								if(p.haveX2ByTime())
									p.timeUseX2ByTime += getTimeBonusX2()*60000;
								else
									p.timeUseX2ByTime = System.currentTimeMillis()+ getTimeBonusX2()*60000;
								int time=(int)(p.timeUseX2ByTime-System.currentTimeMillis())/1000;
								p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X2,time, -1, Char.ID_TIME_X2_BY_TIME,1,-1));
							}else{
								p.sendMessage(MessageCreator.createServerNotifyWhite("Chưa luyện đủ để nhận kinh nghiệm x2"));
							}
						}						
					}
				}
			}
		}
	}
	
	private short getTimeBonusX2(){
		if(MOC_THIEN_DINH>=30)
			return 180;
		if(MOC_THIEN_DINH>=15)
			return 90;
		return 30;
	}
	
	public void doAddPlayerThamChien(Char bc,CharInfo p){
		boolean joined = false;
		for(int i = 0;i<vCharThamChien.size();i++){
			if(p.charDBid == vCharThamChien.get(i))
				joined = true;
		}
		if(joined){
			bc.sendMessage(MessageCreator.createServerNotifyWhite("Người này đã tham chiến"));
			return;
		}
		if(vCharThamChien.size() == 5){
			bc.sendMessage(MessageCreator.createServerNotifyWhite("Danh sách tham chiến đã đầy"));
			return;
		}
		vCharThamChien.add(p.charDBid);
		sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Bang chủ đã chọn "+p.name+" tham gia bang hội chiến"));
	}
	public void doRemovePlayerThamChien(Char bc,CharInfo p){
		for(int i = 0;i<vCharThamChien.size();i++){
			if(p.charDBid == vCharThamChien.get(i)){
				vCharThamChien.remove(i);
				sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Bang chủ đã loại "+p.name+" khỏi danh sách bang hội chiến"));
				break;
			}
		}
	}
	public static boolean isTimeOpenHangDong(){
		Calendar calendar = Calendar.getInstance();
		int iHour = calendar.get(Calendar.HOUR_OF_DAY);
		return iHour>5&&iHour<23;
	}
	public void updateInventoryClan(){
		for (int i = 0; i < inventory.length; i++) {
			if (inventory[i] != null) {
				ItemOption op = inventory[i].getOption(NameOptionItem.HET_HAN);
				if (op != null) {// tru di 1 phut
					// op.addValue(-1);
					inventory[i].updateTimeHetHan();
					if (op.getValue() <= 0) {
						Database.instance.saveOrtherLog("",clan_name,inventory[i].getName()+ " hết hạn trong hanh trang:  "
										+ inventory[i].getInfoSave(), "hethanclan");
						inventory[i] = null;
						Database.instance.save_Clan(this);
//						delQuantityIem(inventory[i].getQuantity(), inventory[i].getIdTemplate());
						continue;
					}
				}
				ItemOption op1 = inventory[i].getOption(NameOptionItem.TIME_VUT);
				if(op1!=null){
					inventory[i].updateTimeVut();
					if (op1.getValue() <= 0) {
						Database.instance.saveOrtherLog("",clan_name,inventory[i].getName()+ " het gio vut item:  "
										+ inventory[i].getInfoSave(), "hethanclan");
						inventory[i] = null;
					}
				}
			}
		}
	}
	public long getPoint(int type){
		if(type==0)
			return lvDetail.getExp();
		if(type==1)
			return clan_xu;
		return 0;
	}
	int rankLevel=0,rankRich=0;
	public byte totalVanTieu=1;
	public byte themluotVanTieu=0;
	public void setRank(int type,int rank){
		if(type==0)
			this.rankLevel=rank;
		else if(type==1){
			rankRich=rank;
		}
	}
	public void checkThemLuotVanTieuLanhTho(){
		if(TongKhuVucChiem>4){
			totalVanTieu+=3;
		}else if(TongKhuVucChiem>2){
			totalVanTieu+=2;
		}else if(TongKhuVucChiem>0){
			totalVanTieu+=1;
		}
	}
	public static <T> void sort(List<T> list, sortClan c) {
		   if(AdminHandler.isStopServer)
			   return;
	        Object[] a = list.toArray();
	        Arrays.sort(a, (Comparator)c);
	        ListIterator i = list.listIterator();
	        for (int j=0; j<a.length; j++) { 
	     	   if(AdminHandler.isStopServer)
	    		   return;
	         	Clan dt = (Clan)a[j];
	            i.next();
	            i.set(dt);
	            dt.setRank(c.type, j);
	        }
	    }
	static class sortClan implements Comparator<Clan>{
		public int type=0;
		public sortClan(int type) {
			this.type=type;
		}
		public int compare(Clan o1, Clan o2) {
			if(o1.getPoint(type)<= o2.getPoint(type))
		         return 1;
	        else if(o1.getPoint(type)>o2.getPoint(type))
	            return -1;
		     return 0;
		}
		
	  
	}
	public static void sortAll() {
		sort(V_ALL_CLAN, new sortClan(0));
		sort(V_ALL_CLAN_RICH, new sortClan(1));
	}
	
	public void sendAllDonate(Char p){
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		for(int i = 0;i<allPeopleDonate.size();i++){
			CharInfo c = TopInfo.ALL_CHAR.get(allPeopleDonate.get(i));
			if(c!=null){
				allAlert.add(c.getInfoDonte());
			}
		}
		MessageCreator.createListAlert("Quyên góp",allAlert,p,-1);

	}
	
	public void addDonateInfo(Clan_Donate_Info dn){
		if(historyDonate.size() < 20){
			historyDonate.add(dn);
		}else{
			historyDonate.remove(0);
			historyDonate.add(dn);
		}
		boolean inList = false;
		for(int i = 0;i<allPeopleDonate.size();i++){
			if(allPeopleDonate.get(i)==dn.getCharDbid()){
				inList = true;
				break;
			}
		}
		if(!inList){
			allPeopleDonate.add(dn.getCharDbid());
		}
	}
	public void sendInfoDonate(Char p){
		Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
		InfoAlertSystem info=new InfoAlertSystem();
		info.title=Text.QUYEN_GOP;
		for(int i = historyDonate.size()-1; i >= 0; i--){
			Clan_Donate_Info dn = historyDonate.get(i);
			if(dn!=null){
				info.option.add(dn.getInfo_Donate());
			}
		}
		allAlert.add(info);
		MessageCreator.createListAlert("Lịch sử quyên góp",allAlert,p,-1);
	}
	public String getInfoSaveDonateHistory(){
		String info ="";
		for(int i = 0;i<historyDonate.size();i++){
			Clan_Donate_Info dn = historyDonate.get(i);
			info+= dn.getCharDbid()+","+dn.getIdTemplate()+","+dn.getQuantity()+","+dn.getTimeDonate()+">";
		}
		return info.length()>0?info.substring(0,info.length()-1):info;
	}
	public void setHistoryDonate(String data){
		try {
			if (data == null || data.equals(""))
				return;
			String info[] = Char.split(data, ">");
			for (int i = 0; i < info.length; i++) {
				String itdata[] = Char.split(info[i], ",");
				Clan_Donate_Info dn = new Clan_Donate_Info(Integer.parseInt(itdata[0]),Short.parseShort(itdata[1]),Long.parseLong(itdata[2]),Long.parseLong(itdata[3]));
				historyDonate.add(dn);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public String getInfoSaveClanSkill(){
		String info = "";
		for(int i=0;i<skill_bang.length;i++){
			info+= skill_bang[i]+":";
		}
		return info.length()>0?info.substring(0,info.length()-1):info;
	}
	public void setSkillClan(String data){
		try {
			if (data == null || data.equals(""))
				return;
			String info[] = Char.split(data, ":");
			for (int i = 0; i < skill_bang.length; i++) {
				byte lvskill = Byte.parseByte(info[i]);
				skill_bang[i] = lvskill;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public String getInfoSaveMemberDonate(){
		String info = "";
		for(int i = 0;i<allPeopleDonate.size();i++){
			info+= allPeopleDonate.get(i)+":";
		}
		return info.length()>0?info.substring(0,info.length()-1):info;
	}
	public void setListMemberDonate(String data){
		try {
			if (data == null || data.equals(""))
				return;
			String info[] = Char.split(data, ":");
			for (int i = 0; i < info.length; i++) {
				int chardbid = Integer.parseInt(info[i]);
				allPeopleDonate.add(chardbid);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void removeFromListDonate(int chardbid){
		for(int i = 0;i<allPeopleDonate.size();i++){
			if(allPeopleDonate.get(i) == chardbid){
				allPeopleDonate.remove(i);
				break;
			}
		}
	}
	
	public Vector<Byte> getAvaibleSkill(){
		Vector<Byte> Skill = new Vector<Byte>();
		for(int i = 0;i<skill_bang.length;i++){
			if(skill_bang[i]>0)
				Skill.add(skill_bang[i]);
		}
		return Skill;
	}
	static int skill_upgrade_required[][] = { // 0 - diem cong hien, 1 - luong
			{1000,200},// cap 1
			{2000,400},// 2
			{3500,600},// 3
			{5000,800},// 4
			{6500,1000},// 5
			{8000,1300},// 6
			{10000,1600},// 7
			{13000,2000},// 8
			{16000,2500},// 9
			{20000,3000},// 10
	};
	static short id_bookSkill_required[] = {836,837,838,839,840,841};
	public void doLearnSkill(int idItem,Char p){
		Actor it = getItemBang(idItem);
		if(it!=null){
			if(skill_bang[it.getItemTemplate().idPart]>0){
				p.sendMessage(MessageCreator.createServerAlertMessage("Bang đã lĩnh hội kỹ năng này", ""));
				return;
			}
			skill_bang[it.getItemTemplate().idPart] = 1;
			doUseItem(idItem, 1);
			Database.instance.saveOrtherLog("", p.charname, "hoc ky nang bang "+it.getInfoSave(),"learnclanskill");
			sendMessage2OnlineMember(MessageCreator.createServerNotifyYellow("Bang hội vừa lãnh hội kỹ năng "+it.getName()+".Đến Dược Vương để nhận kỹ năng"));
			p.sendMessage(MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_THU_KHO_BANG, Text.RUONG_DO, new Vector[]{this.getAllItemBag()}, false, Actor.CAT_NPC,false,p.getSession().isVersion280()));
		}
	}
	public void doUpgradeSkill(int idSkill,Char p){
		if(!checkHaveItemByIdTemplate(id_bookSkill_required[idSkill])){
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.REQUIRED_BOOK_SKILL.replace("#",Map.All_ITEM_TEMPLATE.get(id_bookSkill_required[idSkill]).name),""));
			return;
		}
		byte lvSkill = skill_bang[idSkill];
		if(lvSkill <= 0)
			return;
		if(lvSkill > lvDetail.lv / 5){
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.LEVEL_CLAN_REQUIRED.replace("#", lvSkill*5+""), ""));
			return;
		}
		if(lvSkill >= 10){
			p.sendMessage(MessageCreator.createServerAlertMessage("Kỹ năng này đã cấp độ tối đa", ""));
			return;
		}
		if(pointCongHien < skill_upgrade_required[lvSkill][0]){
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_POINT_CH_UP_SKILL_CLAN.replace("#",""+skill_upgrade_required[lvSkill][0]), ""));
			return;
		}
		String infoLog ="";
		if(clan_luong < skill_upgrade_required[lvSkill][1]){
			p.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_XU_LUONG_SKILL_CLAN.replace("#",""+skill_upgrade_required[lvSkill][2]), ""));
			return;
		}
		infoLog = "luong bang truoc upgrade "+clan_luong;
		clan_luong -= skill_upgrade_required[lvSkill][1];
		infoLog += "> luong bang sau upgrade "+clan_luong;
		infoLog += "| diem cong hien truoc upgrade "+pointCongHien;
		pointCongHien -= skill_upgrade_required[lvSkill][0];
		infoLog += "> diem cong hien sau upgrade "+pointCongHien+" |";
		skill_bang[idSkill]++;
		infoLog+=" nang cap skill "+idSkill+"> "+skill_bang[idSkill];
		Database.instance.saveOrtherLog("", p.charname, infoLog, "upgradeclanskill");
		Database.instance.save_Clan(this);
	}
	static String[] textInfoSkill = {
			"Kỹ năng này gia tăng điểm tiềm năng sức mạnh bản thân",
			"Kỹ năng này gia tăng điểm tiềm năng thân pháp bản thân",
			"Kỹ năng này gia tăng điểm tiềm năng sinh khí bản thân",
			"Kỹ năng này gia tăng điểm tiềm năng linh khí bản thân",
			"Kỹ năng này gia tăng tỷ lệ chính xác khi ra đòn",
			"Kỹ năng này gia tăng tỷ lệ né tránh khi nhận đòn",
	};
	public void sendInfoSkill(int index,Char p){
		if(index < skill_bang.length){
			int levelSkill = skill_bang[index];
			if(levelSkill>0){
				String skillDescription = textInfoSkill[index];
				String[]menu = new String[]{"Thông tin","Nhận kỹ năng","Nâng cấp K.N"};
				Message msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.INFO_CLAN_SKILL+index,0,skillDescription,-1,new short[menu.length],0);
				p.sendMessage(msg);
			}else{
				p.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_DUOC_VUONG, "Bang hội chưa lĩnh hội kỹ năng này",Actor.CAT_NPC));
			}
		}
	}
	public void sendDetailSkill(int idskill,Char p,int type){
		int levelSkill = skill_bang[idskill];
		if(levelSkill <= 0){
			p.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_DUOC_VUONG, "Bang hội chưa lĩnh hội kỹ năng này",Actor.CAT_NPC));
			return;
		}
		if(type == 0){// send thong tin skill
			SkillTemplate skill = SkillTemplate.getSkillClan(idskill);
			if(skill!=null){
				Vector<InfoAlertSystem> allAlert = new Vector<InfoAlertSystem>();
				InfoAlertSystem info=new InfoAlertSystem();
				info.title=Text.NAME_SKILL_CLAN.replace("@",skill.name).replace("#",levelSkill+"");
				info.option.add(skill.decript);
				for(int i = 0;i<skill.option.size();i++){
					OptionSkill op=skill.option.get(i);
					int value[][]=op.getValue();
					for(int k=0;k<value.length;k++){//
						ItemOption option = new ItemOption(op.id);
						if(NameOptionItem.isPoint(option.getIDname()))
							info.option.add(option.getNameOption().replace("#", value[k][levelSkill-1]+""));
						else if(NameOptionItem.isPerCent(option.getIDname())){
							int vl = value[k][levelSkill-1];
							info.option.add(option.getNameOption().replace("#",vl/100+""));
						}
					}
				}
				allAlert.add(info);
				MessageCreator.createListAlert(Text.SKILL,allAlert,p,skill.idIcon+DataGame.ID_ITEM);	
			}	
		}else if(type == 1){// nhan skill
			if(p.point_cong_hien < 30 && !p.isAdmin){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Không đủ điểm cống hiến"));
				return;
			}
			p.getClanSkill(idskill);
		}else if(type == 2){// nang cap skill
			doUpgradeSkill(idskill, p);
		}
	}
	
	public static String[] role = {"","Phó bang chủ","Trưởng Lão","Thành Viên"};

	public void phatLuongByRole(int chucvu,long money,Char p){
		try {
			int count = 0;
			for(int i = 0;i < v_clan_member.size();i++){
				CharInfo c = TopInfo.ALL_CHAR.get(v_clan_member.get(i));
				if(c!=null && c.chucvu_clan == chucvu){
					count++;
				}
			}
			if(clan_xu < count*money){
				p.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MONEY, ""));
				return;
			}
			if(clan_xu - count*money < costClan[lvDetail.lv/5]){
				p.sendMessage(MessageCreator.createServerAlertMessage("Không đủ phí duy trì bang hội", ""));
				return;
			}
			if(count == 0){
				p.sendMessage(MessageCreator.createServerAlertMessage(Text.KHONG_THE_PHAT_LUONG.replace("#",role[chucvu]),""));
				return;
			}
			count = 0;
			for(int i = 0;i < v_clan_member.size();i++){
				Char oc = CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
				if(oc!=null){
					if(oc.chucvu_clan == chucvu && oc.point_cong_hien >= 360){
						String info = "money truoc khi NHAN LUONG "+oc.getxu();
						oc.addXu(money);
						info+= "tien sau khi NHAN LUONG "+oc.getxu();
						Database.instance.saveOrtherLog("", oc.charname, "phat luong cho "+oc.charname+" |xu: "+money+" | "+info,"phatluongchucvu");
						oc.sendMessage(MessageCreator.createServerNotifyWhite("Bang chủ phát lương cho bạn "+money+" xu"));
						oc.sendMessage(MessageCreator.DeleteItem(null, oc));
						count++;
					}
				}/*else{
					CharInfo c = Database.instance.getCharInfoCharDBID(v_clan_member.get(i));
					if(c!=null && c.chucvu_clan == chucvu && oc.point_cong_hien >= 360){
						String info = "money truoc khi phat luong "+c.xu;
						c.xu += money;
						info+= "tien sau khi phat luong "+c.xu;
						Database.instance.saveOrtherLog("", c.name, "phat luong cho "+c.name+" |xu: "+money+" | "+info,"phatluong");
						Database.instance.updateCharMoney(c);
					}				
				}*/
			}
			String infoLog = "Bang hoi phat luong theo chuc vu "+chucvu+" || So thanh vien nhan "+count+" || Tien truoc khi phat "+clan_xu;
			clan_xu -= money*count;
			Database.instance.save_Clan(this);
			infoLog += " > tien sau khi phat "+clan_xu;
			Database.instance.saveOrtherLog("", p.charname, infoLog, "phatluong");
			sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Bang chủ phát lương cho "+role[chucvu]+" mỗi người "+money));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void phatLuongCaNhan(int indexInlist,Char bangchu){
		bangchu.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.PHAT_LUONG_CA_NHAN+indexInlist,
				0, new String[]{Text.SO_LUONG}, new int[]{MessageCreator.TYPE_NUMBER},
				Text.PHAT_LUONG,Text.PHAT_LUONG, "Nhập số lượng muốn phát"));
	}
	
	public static final int ID_MAP_4X = 30;
	public static final int ID_MAP_5X = 33;
	public static final int ID_MAP_6X = 80;
	public static final int ID_MAP_7X = 99;
	public static final int ID_MAP_8X = 94;
	
	public boolean isChiemMap4x(){
		if(v_map_owner.size()>0){
			for(int i=0;i<v_map_owner.size();i++){
				if(v_map_owner.get(i)==ID_MAP_4X)
					return true;
			}
		}
		return false;
	}
	public boolean isChiemMap5x(){
		if(v_map_owner.size()>0){
			for(int i=0;i<v_map_owner.size();i++){
				if(v_map_owner.get(i)==ID_MAP_5X)
					return true;
			}
		}
		return false;
	}
	public boolean isChiemMap6x(){
		if(v_map_owner.size()>0){
			for(int i=0;i<v_map_owner.size();i++){
				if(v_map_owner.get(i)==ID_MAP_6X)
					return true;
			}
		}
		return false;
	}
	public boolean isChiemMap7x(){
		if(v_map_owner.size()>0){
			for(int i=0;i<v_map_owner.size();i++){
				if(v_map_owner.get(i)==ID_MAP_7X)
					return true;
			}
		}
		return false;
	}
	public boolean isChiemMap8x(){
		if(v_map_owner.size()>0){
			for(int i=0;i<v_map_owner.size();i++){
				if(v_map_owner.get(i)==ID_MAP_8X)
					return true;
			}
		}
		return false;
	}
	public void activeKhu4X(Char p){
		if(isChiemMap4x()){
			long now = System.currentTimeMillis();
			if(now - timeKichHoat4X < DELAY_TIME_ACTIVE){
				int minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat4X))/60000);
//				int hour = 0;
//				if(minute > 60){
//					hour = minute/60;
//					minute = minute % 60;
//				}
//				String info = "Nhận hỗ trợ sau # phút";
//				if(hour > 0)
//					info.replace("#",hour+" giờ "+minute);
//				else info.replace("#",""+minute);
				if(p!=null)
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_HO_TRO_KHU_SAU+getTime(minute)));
				return;
			}
			timeKichHoat4X = now;
			timeChiemKhu4X = now + REMAIN_LOI_ICH;
			if(p!=null)
				p.sendMessage(MessageCreator.createServerNotifyWhite("Chúc mừng bang hội nhận được lợi ích từ khu chiếm giữ"));
			Message m = MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_4X,getTimeChiemKhu4X(), -1, Char.ID_ACTIVE_KHU_4X,1,-1);
			sendMessage2OnlineMember(m);
		}
	}
	public boolean isTimeChiemKhu4X(){
		return timeChiemKhu4X - System.currentTimeMillis() > 0;
	}
	public int getTimeChiemKhu4X(){
		if(timeChiemKhu4X <= 0 || timeChiemKhu4X - System.currentTimeMillis() <= 0)
			return -1;
		return (int) (timeChiemKhu4X - System.currentTimeMillis()) / 1000;
	}
	public void activeKhu5X(Char p){
		if(isChiemMap5x()){
			long now = System.currentTimeMillis();
			if(now - timeKichHoat5X < DELAY_TIME_ACTIVE){
				int minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat5X))/60000);
//				int hour = 0;
//				if(minute > 60){
//					hour = minute/60;
//					minute = minute % 60;
//				}
//				String info = "Nhận hỗ trợ sau # phút";
//				if(hour > 0)
//					info.replace("#",hour+" giờ "+minute);
//				else info.replace("#",""+minute);
				if(p!=null)
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_HO_TRO_KHU_SAU+getTime(minute)));
				return;
			}
			timeKichHoat5X = now;
			timeChiemKhu5X = now + REMAIN_LOI_ICH;
			if(p!=null)
				p.sendMessage(MessageCreator.createServerNotifyWhite("Chúc mừng bang hội nhận được lợi ích từ khu chiếm giữ"));
			Message m = MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_5X,getTimeChiemKhu5X(), -1, Char.ID_ACTIVE_KHU_5X,1,-1);
			sendMessage2OnlineMember(m);
		}
	}
	public boolean isTimeChiemKhu5X(){
		return timeChiemKhu5X - System.currentTimeMillis() > 0;
	}
	public int getTimeChiemKhu5X(){
		if(timeChiemKhu5X <= 0 || timeChiemKhu5X - System.currentTimeMillis() <= 0)
			return -1;
		return (int) (timeChiemKhu5X - System.currentTimeMillis()) / 1000;
	}
	public void activeKhu6X(Char p){
		if(isChiemMap6x()){
			long now = System.currentTimeMillis();
			if(now - timeKichHoat6X < DELAY_TIME_ACTIVE){
				int minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat6X))/60000);
//				int hour = 0;
//				if(minute > 60){
//					hour = minute/60;
//					minute = minute % 60;
//				}
//				String info = "Nhận hỗ trợ sau # phút";
//				if(hour > 0)
//					info.replace("#",hour+" giờ "+minute);
//				else info.replace("#",""+minute);
				if(p!=null)
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_HO_TRO_KHU_SAU+getTime(minute)));
				return;
			}
			timeKichHoat6X = now;
			timeChiemKhu6X = now + REMAIN_LOI_ICH;
			if(p!=null)
				p.sendMessage(MessageCreator.createServerNotifyWhite("Chúc mừng bang hội nhận được lợi ích từ khu chiếm giữ"));
			Message m = MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_6X,getTimeChiemKhu6X(), -1, Char.ID_ACTIVE_KHU_6X,1,-1);
			sendMessage2OnlineMember(m);
		}
	}
	public boolean isTimeChiemKhu6X(){
		return timeChiemKhu6X - System.currentTimeMillis() > 0;
	}
	public int getTimeChiemKhu6X(){
		if(timeChiemKhu6X <= 0 || timeChiemKhu6X - System.currentTimeMillis() <= 0 )
			return -1;
		return (int) (timeChiemKhu6X - System.currentTimeMillis()) / 1000;
	}
	public void activeKhu7X(Char p){
		if(isChiemMap7x()){
			long now = System.currentTimeMillis();
			if(now - timeKichHoat7X < DELAY_TIME_ACTIVE){
				int minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat7X))/60000);
//				int hour = 0;
//				if(minute > 60){
//					hour = minute/60;
//					minute = minute % 60;
//				}
//				String info = "Nhận hỗ trợ sau # phút";
//				if(hour > 0)
//					info.replace("#",hour+" giờ "+minute);
//				else info.replace("#",""+minute);
				if(p!=null)
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_HO_TRO_KHU_SAU+getTime(minute)));
				return;
			}
			timeKichHoat7X = now;
			timeChiemKhu7X = now + REMAIN_LOI_ICH;
			if(p!=null)
				p.sendMessage(MessageCreator.createServerNotifyWhite("Chúc mừng bang hội nhận được lợi ích từ khu chiếm giữ"));
			Message m = MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_7X,getTimeChiemKhu7X(), -1, Char.ID_ACTIVE_KHU_7X,1,-1);
			sendMessage2OnlineMember(m);
		}
	}
	public boolean isTimeChiemKhu7X(){
		return timeChiemKhu7X - System.currentTimeMillis() > 0;
	}
	public int getTimeChiemKhu7X(){
		if(timeChiemKhu7X <= 0 || timeChiemKhu7X - System.currentTimeMillis() <= 0)
			return -1;
		return (int) (timeChiemKhu7X - System.currentTimeMillis()) / 1000;
	}
	public void activeKhu8X(Char p){
		if(isChiemMap8x()){
			long now = System.currentTimeMillis();
			if(now - timeKichHoat8X < DELAY_TIME_ACTIVE){
				int minute = (int) ((DELAY_TIME_ACTIVE-(System.currentTimeMillis() - timeKichHoat8X))/60000);
//				int hour = 0;
//				if(minute > 60){
//					hour = minute/60;
//					minute = minute % 60;
//				}
//				String info = "Nhận hỗ trợ sau # phút";
//				if(hour > 0)
//					info.replace("#",hour+" giờ "+minute);
//				else info.replace("#",""+minute);
				if(p!=null)
					p.sendMessage(MessageCreator.createServerNotifyWhite(Text.NHAN_HO_TRO_KHU_SAU+getTime(minute)));
				return;
			}
			timeKichHoat8X = now;
			timeChiemKhu8X = now + REMAIN_LOI_ICH;
			if(p!=null)
				p.sendMessage(MessageCreator.createServerNotifyWhite("Chúc mừng bang hội nhận được lợi ích từ khu chiếm giữ"));
			Message m = MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_8X,getTimeChiemKhu8X(), -1, Char.ID_ACTIVE_KHU_8X,1,-1);
			sendMessage2OnlineMember(m);
		}
	}
	public boolean isTimeChiemKhu8X(){
		return timeChiemKhu8X - System.currentTimeMillis() > 0;
	}
	public int getTimeChiemKhu8X(){
		if(timeChiemKhu8X <= 0 || timeChiemKhu8X - System.currentTimeMillis() <= 0)
			return -1;
		return (int) (timeChiemKhu8X - System.currentTimeMillis()) / 1000;
	}
	public byte getSoLanTrieuTap(){
		return solantrieutap;
	}
	public void TrieuTapThanhVien(Char p){
		solantrieutap++;
		Message m = MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_TRIEU_TAP_LENH,-1,"Bang chủ khẩn cấp triệu tập thành viên đến giúp đỡ.Đến ngay?");
		for(int i=0;i<v_clan_member.size();i++){
			Char c=CharManager.instance.getCharByCharDbID(v_clan_member.get(i));
			if(c!=null && c.id != p.id){
				c.sendMessage(m);
			}
		}
		Database.instance.saveOrtherLog("", p.charname,clan_name+"> su dung trieu tap lenh.so lan"+solantrieutap,"trieutaplenh");
	}
	public void sendTimeChiemKhu(Char p){
		if(getTimeChiemKhu4X()>0)
			p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_4X,getTimeChiemKhu4X(), -1, Char.ID_ACTIVE_KHU_4X,1,-1));
		if(getTimeChiemKhu5X()>0)
			p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_5X,getTimeChiemKhu5X(), -1, Char.ID_ACTIVE_KHU_5X,1,-1));
		if(getTimeChiemKhu6X()>0)
			p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_6X,getTimeChiemKhu6X(), -1, Char.ID_ACTIVE_KHU_6X,1,-1));
		if(getTimeChiemKhu7X()>0)
			p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_7X,getTimeChiemKhu7X(), -1, Char.ID_ACTIVE_KHU_7X,1,-1));
		if(getTimeChiemKhu8X()>0)
			p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.CHIEM_KHU_8X,getTimeChiemKhu8X(), -1, Char.ID_ACTIVE_KHU_8X,1,-1));
	}
	public int[] checkCanVanTieu(int type){
		if(type==0)
			return new int[]{1000000,0};
		if(type==1)
			return new int[]{2000000,200};
		if(type==1)
			return new int[]{3000000,500};
		return new int[]{-1,-1};// xu, diem cong hien
	}
}
