package real;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import util.Util5L;
import data.CharInfo;
import data.Database;
import data.Location;
import data.NpcNotify;
import data.Text;

public class MapHaiQua extends Map {
	public MapHaiQua() {
	}
	public MapHaiQua(int idMap, int idMapLoad, String name){
		this.nameMap=name;
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
//		int nRegion = vCharRegister.size()/40 + 1 ;
//		for(int i=0;i<nRegion;i++){
//			Region rg=new RegionHaiQua(this, i);
//			ALL_REGION.add(rg);
//		}
		new Thread(this).start();
	}
	public static Vector<Position>allPosMonster=new Vector<Position>();
	public static Vector<CharInfo> vCharRegister = new Vector<CharInfo>();
	public static Hashtable<Integer,CharInfo> hMemberReg = new Hashtable<Integer,CharInfo>();
	public static boolean isTimeRegHaiQua = false;
	public static boolean isStartHaiQua = false;
	public static boolean hoatdonghaiqua = false;
	public static boolean thaquaihaiqua = false;
	
	public static short totalNglGhepPhiPhong = 60;
	public static short totalNglNCPhiPhong = 300;
	public static final int TIME_DROP_NL_GHEP_PP = 60000;
	public static final int TIME_DROP_NL_NC_PP = 12000;
	public static long lastTimeDropNglGhepPP = 0;
	public static long lastTimeDropNglNCPP = 0;
	public static Vector<NpcNotify>allNotify=new Vector<NpcNotify>();
	private static long timeNpcNotify;
	public static int TIME_START_DAU_TRUONG_TU_DO[]={9,21};


//	public static byte hourReg = 9;

	public MapHaiQua(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	public void loadMap(String filename, int magic_physic) {
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream dis = new DataInputStream(fis);
			// short nMonster = dis.readShort();
			w = dis.readUnsignedByte();
			h = dis.readUnsignedByte();
			int idTile = dis.readUnsignedByte();
			for (int i = 0; i < h; i++) {
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if (idtemplateMons != 255) {
						idtemplateMons--;
						allPosMonster.add(new Position(j, i));
					}
				}
			}
			int nlocaltion = dis.readByte();
			for (int i = 0; i < nlocaltion; i++) {
				int mapout = dis.readUnsignedByte();
				int x = dis.readUnsignedByte();
				int y = dis.readUnsignedByte();
				int ntilex = dis.readUnsignedByte();
				int ntiley = dis.readUnsignedByte();
				int tox = dis.readUnsignedByte();
				int toy = dis.readUnsignedByte();
				if (y < 2)
					y = 2;
				Location loca = new Location(mapout, tox, toy, x, y, ntilex, ntiley);
				localtionMap.add(loca);
			}
			try {
				int neff = dis.readByte();
				for (int i = 0; i < neff; i++) {
					DynamicEffMap eff = new DynamicEffMap();
					eff.x = dis.readByte();
					eff.y = dis.readByte();
					eff.id = (short) (dis.readByte() + 158);
					eff.top_bottom = dis.readByte();
					allDynamicEff.add(eff);
				}
			} catch (Exception e) {
			}

			dis.close();
			fis.close();
			dis = null;
			fis = null;
		} catch (Exception e) {
			e.printStackTrace();
		}
		loadMessageDynamicEff();
	}
	
	public static final short MAX_PLAYER =  40;
	public static final int XU_BAO_DANH_HAI_QUA = 150000;
	public static final byte LUONG_BAO_DANH_HAI_QUA = 3;

	public static void playerRegHaiQua(Char p, boolean byLuong){
		if(!timeRegHaiQua())
			return;
		if(hMemberReg.get(p.userID) != null){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_BAO_DANH));
			return;
		}
		if(hMemberReg.size()>=1000){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.HET_CHO));
			return;
		}
		CharInfo ct=new CharInfo();
		ct = p.createCharInfo();
		hMemberReg.put(p.userID, ct);
		vCharRegister.add(ct);
		String infoLog = "";
		if(byLuong){
			if(p.getLuongLock() > getMoneyHaiQua(true)){
				infoLog = "luong khoa truoc dk "+p.getLuongLock();
				p.subLuongLock(getMoneyHaiQua(true));
				infoLog = "luong khoa sau dk "+p.getLuongLock();
			}else{
				infoLog="luong truoc dang ky "+p.getLuong();
//				p.luong -= getMoneyHaiQua(true);
				p.subLuong( getMoneyHaiQua(true));
				infoLog+=";luong sau khi dang ky "+p.getLuong()+";dang ky hai qua thanh cong.";
			}
		}else{
			infoLog = "xu truoc khi dang ky "+p.getxu();
			p.subXu(getMoneyHaiQua(false));
			infoLog += ". Xu sau khi dang ky: "+p.getxu()+";dang ky hai qua thanh cong";
		}
		p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DANG_KY_THANH_CONG));
		Database.instance.saveOrtherLog("", p.charname,"dang ky hai qua. "+infoLog, "reghaiqua");
		p.sendMessage(MessageCreator.createCharUpdateMoneyMessage(p));	
	}
	
	boolean isThaQuai = false;
	public static long timeAlert = 0;
	@Override
	public void run() {
		Thread.currentThread().setName("Thread hai qua");
		int count=0;
		while(!AdminHandler.isStopServer){
			try{
				while (RealController.savingChar) {
					Thread.sleep(100);
				}
				Calendar cl = Calendar.getInstance();
				int iHour = cl.get(Calendar.HOUR_OF_DAY);
				int iMinute = cl.get(Calendar.MINUTE);
				String nt=(new Date(System.currentTimeMillis())).toString();
				boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri"));
				if(isDay){	
					if((iHour == 9 || iHour == 21) && iMinute < 30 || isTimeRegHaiQua){
						if(iMinute % 5 == 0 && System.currentTimeMillis() - timeAlert > 60000){
							timeAlert = System.currentTimeMillis();
							sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Giải cứu thụ thần sẽ bắt đầu sau "+(30-iMinute)+" phút nữa.Các bang hội hãy nhanh chân đăng ký để sẵn sàng tham chiến."));
						}
					}else if(timeHaiQua()){		
						isStartHaiQua = true;
						if(!hoatdonghaiqua){
							if(EventNguuLangChucNu.isEventNguuLangChucNu()){
								EventNguuLangChucNu.timeThuThan = System.currentTimeMillis()+r.nextInt(15)*60000;
								EventNguuLangChucNu.timeHaiQua = System.currentTimeMillis()+r.nextInt(15)*60000;
							}
							ALL_REGION.clear();
							hoatdonghaiqua = true;
							int nRegion = vCharRegister.size()/40 + 1 ;
							int a=ALL_REGION.size();
							for(int i=0+a;i<nRegion+a;i++){
								Region rg=new RegionHaiQua(this, i);
								ALL_REGION.add(rg);
							}
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Hoạt động giải cứu Thụ Thần đã bắt đầu."));
						}
						if(!isThaQuai && iMinute % 10 == 0 || thaquaihaiqua ){
							thaquaihaiqua = false;
							isThaQuai = true;
							for(int i = 0;i<ALL_REGION.size();i++){
								ALL_REGION.get(i).loadThuYeu();
							}
						}else if(iMinute % 10 != 0){
							isThaQuai = false;
						}
//					System.err.println("thoi gian con lai "+getTimeHaiQua());
						if(getTimeHaiQua()==0){
							isStartHaiQua = false;
							isFinishHaiQua = false;
							hoatdonghaiqua = false;
							finishHaiQua();
							hMemberReg.clear();
						}
					}else{
						if(isStartHaiQua){
							if(getTimeHaiQua()==0){
								isStartHaiQua = false;
								isFinishHaiQua = false;
								hoatdonghaiqua = false;
								finishHaiQua();
								hMemberReg.clear();
							}
						}
					}
				}
			}catch (Exception e) {
			}
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e) {
			}
			try {
				String nt=(new Date(System.currentTimeMillis())).toString();
				boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri"));
				if(isDay&&count%18==0){
					String info=checkTimeOpenHaiQua();
					if(!info.equals("")){
						int id[]={-32000,-31999,-31998,-31997,-31996};
						NpcNotify npc = new NpcNotify(id[Map.r.nextInt(id.length)], info);
						allNotify.add(npc);
					}
				}
				count++;
				if(System.currentTimeMillis()-timeNpcNotify>0&& allNotify.size()!=0){
					try{
						Map map=RealController.mapList.get(0);
						NpcNotify notify = allNotify.remove(0);
						if(notify!=null){
//							Message m=MessageCreator.createMsgChat(notify.idNpc,notify.content, Actor.CAT_NPC);
							for(int i=0;i<map.ALL_REGION.size();i++){
								Region rg=map.ALL_REGION.get(i);
								Vector<Char>allchar=rg.getAllPlayer();
								for(int j=0;j<allchar.size();j++){
									if(!allchar.get(j).isCharBot()){
										allchar.get(j).sendMessage(MessageCreator.createMsgChat(notify.idNpc,notify.content, Actor.CAT_PLAYER));
										allchar.get(j).sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_TOP,
												"Mọi sự kiện trong thiên hạ điều ghi lại tại đây", Actor.CAT_NPC));

									}
								}
//								map.sendAllPlayerInRegion(m,i);
							}
						}
						timeNpcNotify = System.currentTimeMillis() + 3000;
						Map tlt=RealController.mapList.get(56);
						NpcNotify tltNotify = new NpcNotify(RequestNPCInfoHandler.NPC_DAT_NGO_DAI_SU, "May phi phong tại Giác Viên, tạo ấn tại Hối Minh");
						for(int i=0;i<tlt.ALL_REGION.size();i++){
							tlt.sendAllPlayerInRegion(MessageCreator.createMsgChat(tltNotify.idNpc,tltNotify.content,Actor.CAT_NPC), tlt.ALL_REGION.get(i).idRegion);
						}
						Map mcc=RealController.mapList.get(37);
						NpcNotify mccNotify = new NpcNotify(RequestNPCInfoHandler.NPC_MA_TIEU_NAI, "May phi phong tại Ma Chu Ngọc, tạo ấn tại Ma Chu Lão Lão");
						for(int i=0;i<mcc.ALL_REGION.size();i++){
							mcc.sendAllPlayerInRegion(MessageCreator.createMsgChat(mccNotify.idNpc,mccNotify.content,Actor.CAT_NPC), mcc.ALL_REGION.get(i).idRegion);
						}
						Map hlb = RealController.mapList.get(38);
						NpcNotify hlbNotify = new NpcNotify(RequestNPCInfoHandler.NPC_HOA_LONG, "May phi phong tại Thạch Dung Chỉ, tạo ấn tại Phương Tàng Dư");
						for(int i=0;i<hlb.ALL_REGION.size();i++){
							hlb.sendAllPlayerInRegion(MessageCreator.createMsgChat(hlbNotify.idNpc,hlbNotify.content,Actor.CAT_NPC), hlb.ALL_REGION.get(i).idRegion);
						}
						Map tlv = RealController.mapList.get(57);
						NpcNotify tlvNotify = new NpcNotify(RequestNPCInfoHandler.NPC_TRINH_CA, "May phi phong tại Tô Miên, tạo ấn tại Nhan Phá Nguyệt");
						for(int i=0;i<tlv.ALL_REGION.size();i++){
							tlv.sendAllPlayerInRegion(MessageCreator.createMsgChat(tlvNotify.idNpc,tlvNotify.content,Actor.CAT_NPC), tlv.ALL_REGION.get(i).idRegion);
						}
						Map vcd = RealController.mapList.get(58);
						NpcNotify vcdNotify = new NpcNotify(RequestNPCInfoHandler.NPC_VO_TOAN_TU, "May phi phong tại Hồng Tố Tố, tạo ấn tại Trần Tử Gia");
						for(int i=0;i<vcd.ALL_REGION.size();i++){
							vcd.sendAllPlayerInRegion(MessageCreator.createMsgChat(vcdNotify.idNpc,vcdNotify.content,Actor.CAT_NPC), vcd.ALL_REGION.get(i).idRegion);
						}
					}
					catch(Exception e){
						e.printStackTrace();
					}
				}
			} catch (Exception e) {
			}
		}
	}
	@Override
	public boolean playerJoin(Char player, int region) {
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
	
	private int createNewRegion(){
		ID_REGION=(short)ALL_REGION.size();
		RegionHaiQua rg=new RegionHaiQua(this,ID_REGION);
		ALL_REGION.add(rg);
//		rg.loadThuYeu();
//		loadMonster(rg.idRegion);
		return rg.idRegion;
	}
	public static boolean timeRegHaiQua(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		String nt=(new Date(System.currentTimeMillis())).toString();
		boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri"));
		if(!isDay)
			return false;
		return (iHour == 9 || iHour == 21) && iMinute < 30 || isTimeRegHaiQua;
	}
	public static boolean timeHaiQua(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		if(iHour == 9||iHour==21)
			return iMinute >= 30;
		if(iHour == 10||iHour==22)
			return iMinute < 30;
		return isStartHaiQua;
	}
	public static boolean isFinishHaiQua=false;
	public static int getTimeHaiQua(){// tinh theo phut
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		if(isFinishHaiQua)
			return 0;
		if(!timeHaiQua())
			return 0;
		if(iHour == 9 || iHour == 21)
			return 30+60-iMinute;
		if(iHour == 10 || iHour == 22)
			return 60 - 30 - iMinute;
		return 60;
	}
	public static int getMoneyHaiQua(boolean byLuong){
		if(Char.getDayOpen(0).equals("2018-02-10")){
			return 0;
		}
		if(Char.getDayOpen(0).compareTo("2018-07-01")<0)
			return 0;
		if(byLuong)
			return LUONG_BAO_DANH_HAI_QUA;
		return XU_BAO_DANH_HAI_QUA;
	}
	public static boolean canDropNglGhepPP(){
		if(System.currentTimeMillis() - lastTimeDropNglGhepPP >= 0){
			lastTimeDropNglGhepPP = System.currentTimeMillis() + TIME_DROP_NL_GHEP_PP + (r.nextInt(100) < 50 ? + Util5L.getRandomMinMax(1000, 5000) : - Util5L.getRandomMinMax(1000, 5000));
			return true;
		}
		return false;
	}
	public static boolean canDropNglNCPP(){
		if(System.currentTimeMillis() - lastTimeDropNglNCPP >= 0){
			lastTimeDropNglNCPP = System.currentTimeMillis() + TIME_DROP_NL_NC_PP + (r.nextInt(100) < 50 ? + Util5L.getRandomMinMax(1000, 5000) : - Util5L.getRandomMinMax(1000, 5000));
			return true;
		}
		return false;
	}
	public static void finishHaiQua(){
		int mapid[]={Map.ID_MAP_HAI_QUA,Map.ID_MAP_CHO_CT};
		for (int i = 0; i < mapid.length; i++) {
			Map m = RealController.mapList.get(mapid[i]);
			if(m != null){
				for(int j=0;j<m.ALL_REGION.size();j++){
					Region rg =  m.getRegion(j);
					if(rg!=null){
						rg.setTime2VeLang(System.currentTimeMillis() + 30000); 
						rg.isFinishChienTruong();
					}
				}
			}
		}
	}
	@Override
	public void removeRegion(int id) {
		for (int i = 0; i < ALL_REGION.size(); i++) {
			if (ALL_REGION.get(i).idRegion == id) {
				ALL_REGION.remove(i);
				break;
			}
		}
	}
	
	public String checkTimeOpenHaiQua(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		String info="";
		boolean isStart=false;
		for(int i=0;i<TIME_START_DAU_TRUONG_TU_DO.length;i++){
			if(iHour==TIME_START_DAU_TRUONG_TU_DO[i]){
				isStart=true;
				break;
			}
		}
		if(isStart){
			if(iMinute < 30)
				info=Text.TIME_DANG_KY_HAI_QUA.replace("#", iMinute+"");;
		}else{
			info = Text.HAI_QUA_INFO;
		}
		return info;
	}

}
