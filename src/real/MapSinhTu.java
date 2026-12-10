package real;

import io.Message;

import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import util.Util5L;
import data.CharSinhTu;
import data.Database;
import data.ItemTemplate;
import data.Text;

public class MapSinhTu extends Map {
	public MapSinhTu() {
	}
	public MapSinhTu(int idMap, int idMapLoad, String name) {
		this.nameMap=name;
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
		new Thread(this).start();
	}
	public MapSinhTu(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	@Override
	public boolean isMapSinhTu() {
		return true;
	}
	private synchronized int createNewRegion(){
		ID_REGION=(short)((ID_REGION+1)%32000);
		Region rg=new RegionSinhTu(this,ID_REGION);
		ALL_REGION.add(rg);
		return rg.idRegion;
	}
	public static final int ID_MAP_SINH_TU_LOI_DAI = 55;
	public static String[][] nameInMap = {
		{"Dương Thiết Tâm","Khúc Linh Phong","Lục Thừa Phong","Phùng Mạc Phong","Trần Huyền Phong","Võ Thiên Phong","Đoàn Trí Hưng","Trác Biệt","Đoàn Thiên Đức","Đính Thiên","Dương Tiêu","Ân Thiên Chính","Vi Nhất Tiếu",
			"Lý Thiên Viên","Dương Bất Hối","Huyền Minh","Huyền Không","Phong Thanh Dương","Tả Lãnh Thiền","Hướng Vấn Thiên","Bất giới","Phương Chấn","Phương Sinh","Đoàn Dự","Hư Trúc","Trần Gia Lạc","Vô Trần"
			},//truc lam tu
		{"Hồng Thất Công", "Lỗ Hữu Cước", "Giản trưởng lão", "Lương trưởng lão", "Bành trưởng lão", "Lê Sinh", "Dư Triệu Hưng","Lý Bình", "Quách Khiếu Thiên", "Quách Tĩnh","Dương Khang","Hoàng Nhan Hồng Liệt",
			"Ngũ Hành Kỳ","Lệnh Hồ Xung","Lưu Chính Phong","Điền Bá Quang","Mộc Cao Phong","Tiêu Phong","Mộ Dung Phục","Mộ Dung Bác","Hoắc Thanh Đồng","Văn Thái Lai"
			},//hoa long bang
		{"Chu Chỉ Nhược", "Diệt Tuyệt Sư Thái", "Kỷ Hiểu Phù", "Đinh Mẫn Quân","Lâm Tuyết Nhạn","Lâm Tuyết","Như Ý","Quách Tương","Bao Tích Nhược","Phùng Hằng","Hoa Tranh","A Chu","A Tử","Kha Tư Lệ",
				"Tiểu Chiêu","Triệu Mẫn","Định Nhàn","Định Dật","Định Tĩnh","Vương Ngữ Yên",
				},//thuy lien vien
		{"Trương Tam Phong", "Tống Viễn Kiều", "Du Đại Nham", "Trương Tùng Khê","Trương Thúy Sơn", "Ân Lê Đình", "Mạc Thanh Cốc", "Tống Thanh Thư","Vương Trùng Dương", "Chu Bá Thông", "Toàn Chân thất tử",
			"Doãn Chí Bình","Âu Dương Phong","Âu Dương Khắc","Trương Vô Kỵ","Nhạc Bất Quần","Nhậm Ngã Hành","Lâm Chấn Nam","Thiên Môn Đạo Nhân","Xung Hư","Trường Thanh Tử","Mã Chân"
			},//vo cuc dao
			
		{"Mục niệm từ","Hoàng Dung","Mai Siêu Phong","Hoàng Dung","Tử Anh Cô","Liệu Độc Thánh Thủ","Phạm Dao","Kim Hoa","Ân Tố Tố","Ân Ly","Nhậm Doanh Doanh","Nhạc Linh San","Lâm Bình Chi",
				"Nghi Lâm","Lam Phụng","Khúc Phi Yến","Mộc Uyển Thanh","Chung Linh","Thạch Song Anh"
				}//ma chu coc
	};
	
	public static boolean isStartSinhTuLoiDai = false;
	public boolean isStart=false;
	public static boolean isFinish = false;
	public static long timeAlert=0;
	
	public static long timeDominate = 0;
	public static byte maxPlayer[] = {15,12,9,5};
	byte temp = 0;
	public static long time2Dominate = 0;
	private static int delayTimeDominate = 180000; 
	public static boolean dangdienra = false;
	public static byte nAlivePlayer = 0;
	public static Hashtable<Integer,CharSinhTu> playerReg = new Hashtable<Integer,CharSinhTu>();
	public static boolean isRegisting = false;
	public static boolean forcecStart = false;
	public static boolean finishDautruong = false;
	public static long time2DropItem = 0;
	private static int delayTimeDropItem = 35000;
	public static long timeFinish = 0;
	
	public static boolean timeReg(){
//		if(isRegisting)
//			return true;
//		String nt=(new Date(System.currentTimeMillis())).toString();
//		boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri"));
//		if(!isDay)
//			return false;
//		Calendar cl = Calendar.getInstance();
//		int iHour = cl.get(Calendar.HOUR_OF_DAY);
//		int iMinute = cl.get(Calendar.MINUTE);
//		if(iHour == 20)
//			if(iMinute < 15)
//				return true;
		return false;
	}
	
	@Override
	public void run() {
		while (!AdminHandler.isStopServer) {
			try {
				while (RealController.savingChar) {
					Thread.sleep(100);
				}
				Calendar cl = Calendar.getInstance();
				int iHour = cl.get(Calendar.HOUR_OF_DAY);
//				int iMinute = cl.get(Calendar.MINUTE);
//					try{
//						String nt=(new Date(System.currentTimeMillis())).toString();
//						boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri"));
//						if((isDay && iHour == 20) || isStartSinhTuLoiDai){
//							if(iMinute < 15 || isRegisting){
//								if(System.currentTimeMillis()-timeAlert>180000){// thong bao thoi gian bat dau
//									int mn=15-iMinute;
//									String notify = "Sinh tử cốc sẽ bắt đầu sau "+mn+" phút nữa.Nhân sĩ cấp độ trên 50 có thể đến Tiểu đội trưởng báo danh tham gia";
//									sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(notify));
//									timeAlert=System.currentTimeMillis();
//									isFinish = false;
//								}
//								isStart = false;
//							}else if((iMinute < 45 ||forcecStart) && !isFinish){
//								if(!isStart){
//									isStart=true;
//									DivideRegion();
//									dangdienra = true;
//									isRegisting = false;
//									finishDautruong = false;
//									EventNguuLangChucNu.timeSTC = System.currentTimeMillis()+r.nextInt(10)*60000;
//								}else if(/*iMinute < 45*/dangdienra){
//									processMapSinhTu();
//								}
//							}
//							else if(iMinute >= 45 || isFinish){ //ket thuc
//								if(!finishDautruong && System.currentTimeMillis()-timeFinish >= 0){
//									finishDautruong = true;
//									isStartSinhTuLoiDai = false;
//									isStart = false;
//									dangdienra = false;
////									isFinish = false;
//									Vector<Char> AlivePlayers = new Vector<Char>();
//									for(int i = 0;i < ALL_REGION.size();i++){
//										Region rg = ALL_REGION.get(i);
//										for(int j = 0;j < rg.players.size();j++){
//											rg.players.get(j).setTimeAvailable();
//											AlivePlayers.add(rg.players.get(j));
//										}
//									}
//									if(AlivePlayers.size() == 1){
//										Char p = AlivePlayers.get(0);
//										CharSinhTu cst = ALL_CHAR_SINH_TU.get(p.charDBID);
//										cst.setRank(QUANQUAN);
//										Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.CHUC_MUNG_SINH_TU_LD.replace("#", p.charname)));
//										String infoLog = "Hang sinh tu loi dai "+cst.getRank()+"|";
//										infoLog+=" ket thuc";
//										Database.instance.saveOrtherLog("", p.charname, infoLog, "sinhtuld");
//										Database.instance.updateCharSinhTu(cst);
//										p.doComeHomeOrHs(true);
//										p.doAddPointHoatDong(500);
//										Database.instance.updatePointChar(p.charDBID, "pointhoatdong",p.point_hoat_dong);
//									}else{
//										sort(AlivePlayers);
//										while(AlivePlayers.size()>0){
//											Char p = AlivePlayers.remove(0);
//											CharSinhTu cst = ALL_CHAR_SINH_TU.get(p.charDBID);
//											if(AlivePlayers.size() >= 10)// hang 11 - 100
//												cst.setRank(TOP11);
//											else if(AlivePlayers.size() >= 5) //hang 6 - 10
//												cst.setRank(TOP10);
//											else if(AlivePlayers.size() >= 3) // hang 4-5 
//												cst.setRank(TOP5);
//											else if(AlivePlayers.size() >= 2) // hang 3
//												cst.setRank(TOP3);
//											else if(AlivePlayers.size() >= 1)  // hang 2
//												cst.setRank(AQUAN);
//											else {
//												cst.setRank(QUANQUAN);
//												p.doAddPointHoatDong(500);
//												Database.instance.updatePointChar(p.charDBID, "pointhoatdong",p.point_hoat_dong);
//											}
//											if(cst.getRank() > 0){
//												p.sendMessage(MessageCreator.createServerNotifyWhite(Text.XEP_HANG_SINH_TU_LD.replace("#", ""+(nAlivePlayer+1))));
//											}else{
//												Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.CHUC_MUNG_SINH_TU_LD.replace("#", p.charname)));
//											}
//											String infoLog = "Hang sinh tu loi dai "+cst.getRank()+"| ket thuc";
//											Database.instance.saveOrtherLog("", p.charname, infoLog, "sinhtuld");
//											Database.instance.updateCharSinhTu(cst);
//											p.doComeHomeOrHs(true);
//
//										}
//									}
//									AlivePlayers.clear();
//									playerReg.clear();
//								}
//							}
//						}
//						try {
//							Thread.sleep(5000);
//							if(!isFinish){
//								int n  = 0;
//								for(int i = 0;i<ALL_REGION.size();i++){
//									Vector<Char> players = ALL_REGION.get(i).getAllPlayer();
//									if(players!=null&&players.size()>0)
//										n+=players.size();
//								}
//								if(n == 1)
//									isFinish = true;
//							}
//						} catch (InterruptedException e) {
//						}
//					}catch(Exception ex){
//						ex.printStackTrace();
//					}
					if(iHour == 19 && !isThaBoss || adminThaBoss){
						isThaBoss = true;
						adminThaBoss = false;
						Map m = RealController.mapList.get(108);
						Monster boss = new BossHungCanh(m,monsterTemplates.get(72),20*Map.size, 24*Map.size,85);
						boss.id = (short) m.getAllMonsterInRegion(0).size();
						boss.hitDie = boss.maxhitDie = 6000*100;
						boss.region = 0;
						m.getRegion(0).addMonster(boss.id, boss);
						m.getRegion(0).haveboss = true;
						sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Hùng Cảnh đã xuất hiện tại Vạn Kiếm Sơn Trang. Nhân sĩ hãy cùng nhau đến đó tiêu diệt phản đồ"));
					}
					try {
						Thread.sleep(5000);
					} catch (InterruptedException e) {
					}
				}catch(Exception ex){
					ex.printStackTrace();
				}
		}
	}
	boolean isThaBoss = false;
	public static boolean adminThaBoss = false;
	public static void RegSinhTuLd(Char p){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		if(iHour == 20){
			if(dangdienra){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đã bắt đầu hãy tham gia lần sau"));
				return;
			}
			if(isFinish){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đã kết thúc hãy tham gia lần sau"));
				return;
			}
		}
		if(!timeReg()){
			p.sendMessage(MessageCreator.createServerNotifyWhite("Sinh tử lôi đài chưa diễn ra. Chưa thể đăng ký"));
			return;
		}
		if(p.pk > -1){
			p.sendMessage(MessageCreator.createServerAlertMessage("Không thể đăng ký sinh tử lôi đài khi đang ở trạng thái chiến đấu", ""));
			return;
		}
//		if(iHour == 11)
//			if(p.lvDetail.lv < 50 || p.lvDetail.lv > 69){
//				p.sendMessage(MessageCreator.createServerAlertMessage("Sinh tử cốc hiện tại dành cho cấp độ 50 - 69", ""));
//				return;
//			}
//		if(iHour == 16)
//			if(p.lvDetail.lv < 70){
//				p.sendMessage(MessageCreator.createServerAlertMessage("Sinh tử cốc hiện tại dành cho cấp độ trên 70", ""));
//				return;
//			}
		if(iHour == 20)
			if(p.lvDetail.lv < 50){
				p.sendMessage(MessageCreator.createServerAlertMessage("Đạt cấp độ 50 mới có thể tham gia", ""));
				return;
			}
		if(playerReg.get(p.charDBID) != null){
			p.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã đăng ký. Hãy nhanh chóng vào đấu trường", ""));
			return;
		}
		if(playerReg.size() >= 100){
			p.sendMessage(MessageCreator.createServerAlertMessage("Đấu trường đã đầy. Hãy tham gia lần tới", ""));
			return;
		}
		if(p.idParty > -1){
			p.sendMessage(MessageCreator.createServerAlertMessage("Không thể tổ đội vào Sinh Tử Cốc", ""));
			return;
		}
		CharSinhTu cst = ALL_CHAR_SINH_TU.get(p.charDBID);
		if(!isTimeTest()){
			if(cst!=null && cst.getRank() > -1){
				p.sendMessage(MessageCreator.createServerAlertMessage("Xin hãy nhận phần thưởng lần trước", ""));
				return;
			}
			boolean freeDay = false;
			if(Char.getDayOpen(0).compareTo("2018-07-01")<0)
				freeDay = true;
			if(!freeDay && !p.joinedLD && p.getItemInInventoryByIDTemplate(ItemTemplate.NGAN_BAI_STLD,-1)==null){
				if(p.getItemInInventoryByIDTemplate(ItemTemplate.KIM_BAI_STLD,-1)!=null){
					p.sendMessage(MessageCreator.createMsgPopUp(RequestNPCInfoHandler.NPC_TIEU_DOI_TRUONG_LANG, MessageCreator.OK_CONFIRM_DK_SINH_TU_BY_KIM_BAI, "Bạn có muốn dùng Kim bài sinh tử để đăng ký?"));
					return;
				}
				p.sendMessage(MessageCreator.createServerAlertMessage("Không có lệnh bài không thể đăng ký", ""));
				return;
			}
			if(p.joinedLD && p.getItemInInventoryByIDTemplate(ItemTemplate.KIM_BAI_STLD,-1)==null){
				p.sendMessage(MessageCreator.createServerAlertMessage("Đã tham gia sinh tử lôi đài hôm nay. Hãy dùng kim bài sinh tử để đăng ký", ""));
				return;
			}			
		}
		String info = "";
		if(!p.joinedLD){
			if(!isTimeTest())
				p.doUseItem(ItemTemplate.NGAN_BAI_STLD, 1, -1);
			info = "ngan bai sinh tu";
		}else {
			if(!isTimeTest())
				p.doUseItem(ItemTemplate.KIM_BAI_STLD, 1, -1);
			info = "kim bai sinh tu";
		}
		
		if(cst == null){
			cst = new CharSinhTu(p.charDBID,p.charname,nameInMap[p.classID][r.nextInt(nameInMap.length)],p.lvDetail.lv);
			ALL_CHAR_SINH_TU.put(cst.charDbid,cst);
			Database.instance.doAddCharSinhTu(cst);
		}else{
			cst.setTempName(nameInMap[p.classID][r.nextInt(nameInMap.length)]);
			cst.setLienTram(0);
			cst.setPoint(0);
			Database.instance.updateCharSinhTu(cst);
		}
		playerReg.put(p.charDBID,cst);
		p.sendMessage(MessageCreator.createServerAlertMessage("Đăng ký thành công.Nhanh chóng vào khu vực chờ", ""));
		Database.instance.saveOrtherLog("", p.charname, "Dang ky sinh tu loi dai bang "+info,"regsinhtu");
		if(!isTimeTest())
			p.joinedLD = true;
//		p.nPlayerKillLD = 0;
	}
	
	@Override
	public void doChangeMapOK(Char player, Message message) {
		if(player.changeMapOk)
			return;
		try {
			if((Map.checkRcvXP||(Char.isAcountTest(player)&&Char.onOffTime180==1))&&player.isAlert){
				player.isAlert=false;
				if(player.timeThamdinh>=180){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã chơi được "+player.timeThamdinh+" phút. Bạn không thể chơi tiếp trong ngày hôm nay.", ""));
					try {
						Thread.sleep(5000);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					player.getSession().disconnect(1001);
				}
			}
		} catch (Exception e) {
		}
		try{
			if(getRegion(player.region).isPrepare()){
				player.timeAvailable = System.currentTimeMillis()+30000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown("Sinh tử lôi đài bắt đầu sau",30, -1,Char.ID_TIME_CHO_SINH_TU_LD,1,-1));
			}else{
				player.setTimeAvailable();
				player.sendMessage(MessageCreator.createMsgTimeCountdown("Số người tối đa còn lại trên sàn "+maxPlayer[temp],getTime2Dominate(), -1, Char.iD_TIME_SINH_TU_LD,1,-1));
			}
			player.changeMapOk=true;
			player.map.senddynamic_NPC(player);
			if(!player.getSession().isJ2ME()){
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
			}
			player.sendMessage(Char.writeActorPos(player, player));
			player.sendToNearPlayer(Char.writeActorPos(player, player));// gui thong bao
			player.checkInitCapCha();
			player.doChangeMapOk(false);
			player.map.doSendAllChar2NewChar(player);
			player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
			player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		}catch(Exception e){
			e.printStackTrace();
		}
		if(EventNoel.isEventNoel()&&!player.getSession().isJ2ME()){
			player.sendMessage(MessageCreator.createMsgWeather(2, 99,20000));
		}
		if(player.getClan()!=null)
			player.getClan().sendTimeChiemKhu(player);
	}
	@Override
	public void doChangeTypePk(Char player, Message msg) {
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
	private void DivideRegion(){
		Map map=RealController.mapList.get(107);// map cho thi dau loi dai
		Vector<Vector<Char>>all=new Vector<Vector<Char>>();
		all.add(new Vector<Char>());//0
		all.add(new Vector<Char>());//1
		all.add(new Vector<Char>());//2
		all.add(new Vector<Char>());//3
		byte songuoithamgia = 0;
		for(int i=0;i<map.ALL_REGION.size();i++){
			Region rg=map.ALL_REGION.get(i);
			Vector<Char>allchar=rg.getAllPlayer();
			if(allchar!=null&&allchar.size()>0){
				for(int j=0;j<allchar.size();j++){
					Char p=allchar.get(j);
					
					if(p.lvDetail.lv < 60)
						all.get(3).add(p);
					else if(p.lvDetail.lv < 70)
						all.get(2).add(p);
					else if(p.lvDetail.lv < 80)
						all.get(1).add(p);
					else all.get(0).add(p);
					songuoithamgia++;
				}
			}
		}
//		for(int i=0;i<all.size();i++){
//			Vector<Char>c=all.get(i);
//			songuoithamgia+=c.size();
//		}
		clearAll_Region();
		int soRegion = songuoithamgia/RegionSinhTu.MAX_PLAYER_IN_RG + 1 ;
		for(int i=0;i<soRegion;i++){
			Region rg=new RegionSinhTu(this, i);
			rg.setTimeStart(30);
			ALL_REGION.add(rg);
		}
		System.err.println("TONG NGUOI THAM GIA: "+songuoithamgia +"|| SO REGION: "+ALL_REGION.size());
		int[][] position = {
				{32,18},
				{44,29},
				{28,43},
				{8,40},		
		};
		for(int i = 0;i<ALL_REGION.size();i++){
			Region rg = ALL_REGION.get(i);
			int count = 0;
			for(int j=0;j<all.size();j++){
				Vector<Char>c=all.get(j);
				boolean isFull = false;
				while(c.size() > 0 && !isFull){
					Char p = c.remove(0);
					int indexP = r.nextInt(position.length);
					map.move2Map(p, position[indexP][0]+Util5L.getRandomMinMax(-3, 3), position[indexP][1]+Util5L.getRandomMinMax(-3, 3), ID_MAP_SINH_TU_LOI_DAI, rg.idRegion);
					count++;
					if(count == RegionSinhTu.MAX_PLAYER_IN_RG)
						isFull = true;
				}
				if(count == RegionSinhTu.MAX_PLAYER_IN_RG)
					break;
			}			
		}
		nAlivePlayer = songuoithamgia;
		Database.instance.saveOrtherLog("", "chienthan", "SO NGUOI THAM GIA "+songuoithamgia+"| TAO "+ALL_REGION.size()+" KHU SINH TU", "dividerg");
		time2Dominate = System.currentTimeMillis()+210000;
		time2DropItem = System.currentTimeMillis()+40000;
	}
	private void processMapSinhTu(){
		long now = System.currentTimeMillis();
		if(now - time2Dominate > 0){
			time2Dominate = now + delayTimeDominate;
			for(int i = 0;i<ALL_REGION.size();i++){
				Region rg = ALL_REGION.get(i);
				if(rg.players.size() > maxPlayer[temp] || (temp == maxPlayer.length - 1 && rg.players.size() > maxPlayer[temp] - 1 )){
					int t = maxPlayer[temp];
					if(temp == maxPlayer.length - 1)
						t = maxPlayer[temp]-1;
					int n = rg.players.size() - t;
					for(int j = 0;j < n	;j++){
						Char p = rg.players.get(Map.r.nextInt(rg.players.size()));
						p.sendMessage(MessageCreator.createServerNotifyWhite("Bạn được chọn ngẫu nhiên bị loại khỏi đấu trường"));
						MapSinhTu.subSoNguoiChoiConLai(p,1);
						p.doComeHomeOrHs(true);
					}
				}
				if(rg.players.size() < maxPlayer[temp] && !rg.isLocked()){
					int soPlayerConThieu = maxPlayer[temp] - rg.players.size();
					boolean isFull = false;
					for(int j = rg.idRegion;j<ALL_REGION.size()-1;j++){
						Region region = ALL_REGION.get(j+1);
						if(region!=null){
							if(region.players.size()>0){
								int[][] position = {
										{32,18},
										{44,29},
										{28,43},
										{8,40},		
								};
								if(soPlayerConThieu < region.players.size()){
									Vector<Char> allChar = region.players;
									for(int k = 0;k<soPlayerConThieu;k++){
										Char p = allChar.remove(Map.r.nextInt(allChar.size()));
										CharChangeMap c = new CharChangeMap();
										c.player = p;
										int index = Map.r.nextInt(position.length);
										c.x  = position[index][0] + Map.r.nextInt(2);
										c.y =  position[index][1] + Map.r.nextInt(2);
										c.mapID = ID_MAP_SINH_TU_LOI_DAI;
										c.idRegion = rg.idRegion;
										region.allCharChange.add(c);
										p.sendMessage(MessageCreator.createServerNotifyWhite("Bạn sẽ được chuyển đến khu "+(rg.idRegion)));
									}
									isFull = true;
									break;
								}else{
									int size = region.players.size();
									Vector<Char> allChar = region.players;
									for(int k = 0;k<size;k++){
										Char p = allChar.remove(0);									
										CharChangeMap c = new CharChangeMap();
										c.player = p;
										int index = Map.r.nextInt(position.length);
										c.x  = position[index][0] + Map.r.nextInt(2);
										c.y =  position[index][1] + Map.r.nextInt(2);
										c.mapID = ID_MAP_SINH_TU_LOI_DAI;
										c.idRegion = rg.idRegion;
										region.allCharChange.add(c);
										p.sendMessage(MessageCreator.createServerNotifyWhite("Bạn sẽ được chuyển đến khu "+(rg.idRegion)));
										soPlayerConThieu--;
									}
									region.setLock(true);
								}
							}
						}
						if(isFull)
							break;
					}
				}
			}
			String info = "";
			if(temp == maxPlayer.length-1)
				info = "Số người tối đa còn lại trên sàn "+(maxPlayer[temp]-1);
			if(temp < maxPlayer.length-1)
				temp++;
			if(info.equals(""))
				info = "Số người tối đa còn lại trên sàn "+maxPlayer[temp];
			for(int i = 0;i<ALL_REGION.size();i++){
				sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(info,180, -1, Char.iD_TIME_SINH_TU_LD,1,-1),ALL_REGION.get(i).idRegion);
			}
		}
		dropItemLoiDai(now);
	}
	private void dropItemLoiDai(long now){
		if(now - time2DropItem > 0){
			time2DropItem = now + delayTimeDropItem;
			short[][] idEff = {{EffectManager.EFF_PET_BO_QUA_NE_TRANH,30,50,1},{EffectManager.EFF_PET_BAT_TU,10,0,0},
					{EffectManager.EFF_PET_TANG_NE_TRANH,30,50,3},{EffectManager.EFF_PHAN_DON,15,100,4}}; // id efect - timeLive - value - id
			String[] infoEff = {"Thanh Phong tăng 50% né tránh trong 30s","Kim Thân La Hán không nhận sát thương trong 10s",
					"Ưng nhãn bỏ qua né tránh đối phương trong 30s","Hóa hiểm vi di tăng phản đòn 100% trong 10s"};
			for(int i = 0;i<ALL_REGION.size();i++){
				Region rg = ALL_REGION.get(i);
				for(int j = 0;j < rg.players.size();j++){
					Char p = rg.players.get(r.nextInt(rg.players.size()));
					if(!p.isDead && p.map.isMapSinhTu()){
						boolean changeMap = false;
						for(int k = 0;k<rg.allCharChange.size();k++){
							if(rg.allCharChange.get(k).player == p){
								changeMap = true;
								break;
							}
						}
						if(!changeMap){
							// add hieu ung
							int index = r.nextInt(idEff.length);
							EffectManager eff = new EffectManager();
							eff.id = idEff[index][0];
							eff.timeExist = System.currentTimeMillis()+ (idEff[index][1]*1000);
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = p.id;
							eff.x = p.x;
							eff.y = p.y;
							eff.cat = p.cat;
							p.doAddEffect(eff,idEff[index][2]*100,0);
							p.sendMessage(MessageCreator.createMsgPetBuff(p.id, idEff[index][3], idEff[index][1]*1000,p.cat));
							p.sendToNearPlayer(MessageCreator.createMsgPetBuff(p.id, idEff[index][3], idEff[index][1]*1000,p.cat));
							CharSinhTu ch = playerReg.get(p.charDBID);
							String name = p.charname;
							if(ch!=null)
								name = ch.getTempName();
							String notify = "Người chơi "+name+" nhận được hiệu ứng "+infoEff[index];
							sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite(notify), rg.idRegion);
							break;
						}
					}
				}
			}
		}
	}
	
	private void clearAll_Region(){
		for(int i = 0;i<ALL_REGION.size();i++){
			for(int j = 0;j < ALL_REGION.get(i).players.size();j++){
				Char p = ALL_REGION.get(i).players.get(j);
				p.doComeHomeOrHs(true);
			}
		}
		ALL_REGION.clear();
	}
	private int getTime2Dominate(){
		int time = 0;
		time = (int) ((time2Dominate - System.currentTimeMillis()) / 1000);
		if(time > 0)
			return time;
		return 0;
	}
	public static final byte TOP11 = 5;
	public static final byte TOP10 = 4;
	public static final byte TOP5 = 3;
	public static final byte TOP3 = 2;
	public static final byte AQUAN = 1;
	public static final byte QUANQUAN = 0;
	public static final byte NOT_REGISTER = -1;
	public static final byte REDEEDED = -2;
	
	public static synchronized void subSoNguoiChoiConLai(Char p,int Type){ // type 0 - bi giet | 1 - chon ngau nhien | 2 - thoat | 3 - ket thuc
		if(playerReg.get(p.charDBID) == null)
			return;
		playerReg.remove(p.charDBID);
		nAlivePlayer--;
		CharSinhTu cst = ALL_CHAR_SINH_TU.get(p.charDBID);
		if(nAlivePlayer >= 10){ // hang 11 - 100
			cst.setRank(TOP11);
			if(MapSinhTu.isTimeTest())
				cst.addPointTest(10);
		}
		else if(nAlivePlayer >= 5){ //hang 6 - 10
			cst.setRank(TOP10);
			if(MapSinhTu.isTimeTest())
				cst.addPointTest(20);
		}
		else if(nAlivePlayer > 2){
			cst.setRank(TOP5);
			if(MapSinhTu.isTimeTest())
				cst.addPointTest(30);
		}
		else if(nAlivePlayer == 2){ // hang 3-5
			cst.setRank(TOP3);
			if(MapSinhTu.isTimeTest())
				cst.addPointTest(50);
		}
		else if(nAlivePlayer == 1){  // hang 2
			cst.setRank(AQUAN);
			if(MapSinhTu.isTimeTest())
				cst.addPointTest(70);
		}
		else{
			cst.setRank(QUANQUAN);
			if(MapSinhTu.isTimeTest())
				cst.addPointTest(100);
		}
		if(nAlivePlayer > 0)
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.XEP_HANG_SINH_TU_LD.replace("#", ""+(nAlivePlayer+1))));
		else
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.CHUC_MUNG_SINH_TU_LD.replace("#", p.charname)));
//		System.out.println(p.charname+" bi loai. nguyen nhan "+Type+" | XEP HANG "+p.hangSinhTuLD+" | SO NGUOI CHOI CON LAI "+nAlivePlayer +" point "+playerReg.get(p.charDBID).getPoint());
//		if(playerReg.get(p.charDBID)!=null)
//			playerReg.get(p.charDBID).setPoint(0);
		String infoLog = "Hang sinh tu loi dai "+cst.getRank()+"|";
		if(Type == 0){
			infoLog+=" Bi giet";
		}else if(Type ==1)
			infoLog+=" loai ngau nhien ";
		else if(Type == 2)
			infoLog+=" mat ket noi";
		else infoLog+=" ket thuc";
		Database.instance.saveOrtherLog("", p.charname, infoLog, "sinhtuld");
		Database.instance.updateCharSinhTu(cst);
	}
//	public static Vector<Char> sort(Vector<Char> sort) {
//        Vector<Char> v = new Vector<Char>();
//        for(int count = 0; count < sort.size(); count++) {
//            Char c = sort.elementAt(count);
//            int i = 0;
//            for (i = 0; i < v.size(); i++) {
//                Char cp = v.elementAt(i);
//                if (cp.getPointSinhTu() > c.getPointSinhTu()) {
//                    v.insertElementAt(c, i);
//                    break;
//                }
//            }
//            if (i >= v.size()) {
//                v.addElement(c);
//            }
//        }
//        return v;
//    }
	public static void sort(Vector<Char> sort){
		Char swap = null;
		 for (int c = 0; c < (sort.size() - 1); c++) {
			 for (int d = 0; d < sort.size() - c - 1; d++) {
				 CharSinhTu a = MapSinhTu.playerReg.get(sort.get(d).charDBID);
				 CharSinhTu b = MapSinhTu.playerReg.get(sort.get(d+1).charDBID);
				 if(a!=null&&b!=null)
		            if (a.getPoint() > b.getPoint()) {
		                swap = sort.get(d);
		                sort.set(d, sort.get(d + 1));
		                sort.set(d + 1, swap);
		            } 
			 } 
		 }
	}
	public static boolean isTimeTest(){
		return Char.getDayTime(0).compareTo("2018-06-10 23:00:00")<0;
	}
}
