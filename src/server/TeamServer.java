package server;

import io.CMD_SERVER;
import io.LogInController;
import io.Session;
import io.SessionManager;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.BindException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.Random;
import java.util.Vector;
import java.util.concurrent.LinkedBlockingQueue;

import logNQSH.DBUserLogger;
import real.Actor;
import real.AdminHandler;
import real.BotThachDau;
import real.Char;
import real.CharManager;
import real.Clan;
import real.EventHalloween;
import real.EventNoel;
import real.EventTet;
import real.EventTrungThu;
import real.ItemIconClan;
import real.LevelDetail;
import real.Map;
import real.MapBangHoi;
import real.MapHangDong;
import real.MapPhoBan;
import real.RealController;
import real.TranhDoatLanhTho;
import real.cmd.PartyHandler;
import data.BadWord;
import data.CCUProvider;
import data.ChienTruongBang;
import data.DataGame;
import data.Database;
import data.Logdata;
import data.NapTien;
import data.SpawnBoss;
import data.Text;
import data.TextVN;
import data.ThuCuoi;

public class TeamServer {
	public static boolean running = true;
	public static int PORT;

	private static ServerControllerManager controllerManager;

	private static ServerSocket listenSocket = null;


//	public static TeamServer instance;// = new TeamServer();
	public static long timeStartServer,timeRemoveSecssion;
	public static int maxCCU=0,minCCU=0,maxUser=0,minCCUAD=0,maxCCUAD;
	public static short LIMIT_CCU=1000;
	static RealController realController;
	public static long timUpBoard,timeOutBoard,timeRemoveChar,timeRemovePool;
//	public static long timeBoardRun=900000,timeDownBoard=300000;
	public static long timeBoardRun=3000,timeDownBoard=1500;
//	public static long timeBoardRun=300000,timeDownBoard=180000;
//	public static long timeBoardRun=30000,timeDownBoard=10000;
	public static long timeDouble=System.currentTimeMillis();
	public static boolean isDouble=false;
	public static int update=0,maxBackup=0;
	public static String lastDay="";
	public static byte timeSubPointHoatDong=5;
	public static LinkedBlockingQueue<String> userLogQueue = new LinkedBlockingQueue<String>();
	static{
		System.out.println("MAX LONG "+Long.MAX_VALUE);
		String pw="316,1,0,80,40,1,617290,93885,75,0:1:6:12:16:17,0,0,0,2019-03-27,79,0,0,312,336,0,15608,0,2,0,0,0,0,0,0,20900,0,1505857892619,1544522866988,5,310822,11279985000,16563,390524,0,1537090325265,1,6,1,2,6,7,5,451,1552695041589,7,0,0,0,-1,10,0,-1,0,1,1553674182706,955,0,0,0,1,0,0,1,0,550,0,65,50,1553643369538,112212,281191,0,4,1553624367451,4,0,0,0,0,3,2,0,1553693978752,0,0,0,0,0,1,0,0,0,3,2,0,0,0,0,0,1,429,0,0,-1,0,0,0,83,1,1";
		System.out.println("mat khau ruong: "+Char.split(pw, ",")[74]);
		System.err.println("CHECK BADWORD: "+BadWord.replaceSpaceString("chao ban ngay mai"));
		System.out.println("THOI GINA HIEN TAI: "+(System.currentTimeMillis()/*-9*60*60000+2*600000*/)+" >>> "+(new Date(1395813284329l)).toString());
		System.out.println("THOI GINA HIEN TAI sang 5h: "+(System.currentTimeMillis()-3*60*60000-25*60000));
//		System.out.println("XOA KT co dau: "+BadWord.removeAccent("Huỳnh vũ vương khôi"));
		long exp=LevelDetail.getXpFromLevel(60);
		System.err.println("XEP LEVEL 60: "+exp+" >>> "+(1111111111111111111f*10)+" >> "+Short.MAX_VALUE);
		LevelDetail lv=new LevelDetail();
		lv.getXpFromLevel(21);
		short testbyte=128;
//		LevelDetail.getLevelFromExp(114644880010l);
		String name="chienthan@";
		System.err.println("TEST "+(331650870*10/100));
		System.out.println(System.currentTimeMillis()+" THOI GIAN HIEN TAI "+name.substring(0,name.length()-1));
//		lv.setExp(22187191);
		System.err.println((new Date(1579325727638l-24*60*60000)).toString()+" NGAY CHON GIAI TAN "+(1579325727638l-24*60*60000));
		System.out.println(new Date(System.currentTimeMillis()).toString());
		System.out.println(LevelDetail.expMain.length+"  >>> "+System.currentTimeMillis());
		System.err.println((System.currentTimeMillis()+8*60*60000)+" THOI GIAN BAT 150 "+Char.getDayOpen(0));
		String kakaka="chienthan,kaka,a,";
		System.out.println(kakaka.length()+" TONG CHIEU DAI");
		System.out.println((System.currentTimeMillis()+6*60*60*1000)+" thoi gian x3");
		System.out.println(System.currentTimeMillis()-1404838800000l+" THOI GIAN LOGIN"+" >> "+System.currentTimeMillis());
		long a=9999999999l;
		byte b[]=new byte[8];
		System.out.println("LAY RA GIA TRI BYTE "+(byte)a);
		for(int i=0;i<8;i++){
			b[i]=(byte)((a>>(i*8))&0xff);
			System.out.println(b[i]+",");
		}
		int aa=2;
		int bb=1410065407;
		System.out.println("");
		System.out.println("XONG" +(aa<<16|bb));
		System.out.println("TONG SO PART DUNG: "+DataGame.idPart.length);
		for(int i=0;i<50;i++){
			Map.r.nextInt(50);
		}
		System.out.println();
		String name1[]={"vũ ca",/*"khôi",*/"Nam","hải","Đào"/*,"Thơ",*/,"Hùng"/*"trí"*//*,"Rên"*/,"quân","phi"};
//		String name1[]={"vũ đệ","vũ ca","khôi","giang","hải","thắng","lâm nhỏ","thái"};
		Vector<String>vnametop4random=new Vector<String>();
//		vnametop4random.add("trung");
//		vnametop4random.add("hành");
		vnametop4random.add("vũ đệ");
		vnametop4random.add("lâm nhỏ");
		vnametop4random.add("Hiếu");
		vnametop4random.add("Khôi");
		
		
//		vnametop4random.add("Khôi");
		Vector<String>vnametopnurandom=new Vector<String>();
		vnametopnurandom.add("Rên");
//		vnametopnurandom.add("Thơ");
//		vnametopnurandom.add("Nam");
//		vnametopnurandom.add("Tỉnh");
//		vnametopnurandom.add("Hùng");
		System.out.println("");
		System.out.println("");
		for(int k=0;k<1;k++){
			System.out.println("random đợt: "+k);
			Vector<String>vnametop4=new Vector<String>();
			while(vnametop4random.size()>0){
				vnametop4.add(vnametop4random.remove(Map.r.nextInt(vnametop4random.size())));
			}
			Vector<String>vname=new Vector<String>();
			Vector<String>vnameCap=new Vector<String>();
			for(int i=0;i<name1.length;i++){
				vname.add(name1[i]);
			}
			Vector<String>vnamerandom=new Vector<String>();
			while(vname.size()>0){
				vnamerandom.add(vname.remove(Map.r.nextInt(vname.size())));
			}
			if((name1.length+vnametop4.size()+vnametopnurandom.size())%2!=0){
				if(Map.r.nextInt(100)<50){
					System.out.println("Khán giả: "+vnametop4.remove(Map.r.nextInt(vnametop4.size())));
				}else 
					System.out.println("Khán giả: "+vnamerandom.remove(Map.r.nextInt(vnamerandom.size())));
			}
			vname=vnamerandom;
//			vnameCap.add("Lâm nhỏ-Thơ");
//			vnameCap.add("Vũ đệ-Đào");
//			System.out.println("Lâm nhỏ-Thơ");
//			System.out.println("Vũ đệ-Đào");
			while(vnametop4.size()>0){
				String n1="";
				if(vnametopnurandom.size()>0){
					n1=vnametopnurandom.remove(Map.r.nextInt(vnametopnurandom.size()));
				}else
					n1=vname.remove(Map.r.nextInt(vname.size()));
				String n=vnametop4.remove(Map.r.nextInt(vnametop4.size()));
				int rdh=Map.r.nextInt(2);
				if(rdh<1){
					System.out.println(n+"-"+n1);
					vnameCap.add(n+"-"+n1);
				}else{ 
					System.out.println(n1+"-"+n);
					vnameCap.add(n1+"-"+n);
				}
			}
			while(vname.size()>0){
				String n=vname.remove(Map.r.nextInt(vname.size()));
				String n1=vname.remove(Map.r.nextInt(vname.size()));
				if(Map.r.nextInt(2)<1){
					System.out.println(n+"-"+n1);
					vnameCap.add(n+"-"+n1);
				}else{ 
					System.out.println(n1+"-"+n);
					vnameCap.add(n1+"-"+n);
				}
			}
			
			
			System.out.println("////////////Chia cặp//////////////");
			while(vnameCap.size()>1){
				String n=vnameCap.remove(Map.r.nextInt(vnameCap.size()));
				String n1=vnameCap.remove(Map.r.nextInt(vnameCap.size()));
				System.out.println(n+" vs "+n1);
			}
			if(vnameCap.size()>0)
			System.out.println("đội lẻ: "+vnameCap.remove(0));
			System.out.println("////////");
//			vnametop4random.add("trung");
			vnametop4random.add("vũ đệ");
			vnametop4random.add("lâm nhỏ");
			vnametop4random.add("hiếu");
			vnametop4random.add("hành");
			vnametop4random.add("phong");
		}
		
	}
	public static boolean isServerKimLong(){
		return server==1;
	}
	public static boolean isServerHoaLong(){
		return server==2;
	}
	public static String getCurrentDayTime(){
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		String lastDay=dateFormat.format(new Date(System.currentTimeMillis()));
		return lastDay;
	}
	private TeamServer() {
	}
	
	public ServerController getController(int serviceID) {
		return controllerManager.getController(serviceID);
	}

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		run();
	}

	public void shutdown() {
		running = false;
		try {
			if (listenSocket != null)
				listenSocket.close();
		} catch (IOException ioEx) {
		}
	}
	public static int nConnect=0;
	public static String myTake() throws InterruptedException {
		return userLogQueue.take();
	}
	public static void addQueue(String info){
		try {
			if(userLogQueue.size()<10000){
				userLogQueue.add(info);
			}else{
			}
			
		} catch (Exception e) {
		}
	}
	public static int server=1;
	public static int portNapTien=19153;
	public static boolean haveMsgAdmin=false,changRange=false;
	public static byte MAX_SNAKE=2, language=0;
	private static String url_run;
	private static int timeStart;
	public static boolean isStart=false;
	private static int minute;
	public static void reloadMaxLG(){
		try {
			Properties p = new Properties();
			p.load(new FileInputStream("server.ini"));
			MAX_SNAKE=Byte.parseByte(p.getProperty("sv.LG"));
			System.out.println(MAX_SNAKE+" SO LUONG MAY LG");
		} catch (Exception e) {
			System.out.println("Load configuration file error!");
			e.printStackTrace();
			return;
		}
	}
	public static void run() {
		System.out.println("Load configuration...");
		LevelDetail.initExpTemplate();
		LogInController.Instance.run();
		try {
			Properties p = new Properties();
			p.load(new FileInputStream("server.ini"));
			PORT = Integer.parseInt(p.getProperty("sv.port"));
			LIMIT_CCU=Short.parseShort(p.getProperty("limit.ccu"));
			server=Integer.parseInt(p.getProperty("sv.server"));
			portNapTien=Integer.parseInt(p.getProperty("sv.portnap"));
			MAX_SNAKE=Byte.parseByte(p.getProperty("sv.LG"));
			changRange=(Byte.parseByte(p.getProperty("sv.range"))==1);
			System.out.println(server+" <><><> "+portNapTien);
			System.out.println(LIMIT_CCU+" SO LUONG USER CO THE CHO PHEP");
			Database.setLink(p.getProperty("db.host"), p.getProperty("db.name"), p.getProperty("db.user"), p.getProperty("db.password"), p.getProperty("db.maxco"));
			Database.setLinkBoardNap(p.getProperty("db.host"), p.getProperty("db.nameNap"), p.getProperty("db.userNap"), p.getProperty("db.pass"), p.getProperty("db.maxNap"));
			
			Database.tableRace=p.getProperty("sv.tablerace");
			Database.createRace=Byte.parseByte(p.getProperty("sv.createRace"));
			Database.dayCreateRace=p.getProperty("sv.dayrace");
			timeSubPointHoatDong=Byte.parseByte(p.getProperty("db.hourHoatdong"));
			if(Text.LANGUAGE== Text.VIETNAM)
			{
				TextVN.load();
			}
			Map.initLoiDai();
			Database.startLoadData();
			url_run=p.getProperty("db.run");
			timeStart=Integer.parseInt(p.getProperty("db.hour"));
			minute=Integer.parseInt(p.getProperty("db.minute"));
			new Logdata();
			ItemIconClan.initItem();
			// p.list(System.out);
			// p.put("db.password","foo");
		} catch (Exception e) {
			System.out.println("Load configuration file error!");
			e.printStackTrace();
			return;
		}
		
//		System.out.println(Net.getUserID(""));
		timeRemovePool=System.currentTimeMillis();
//		loadCharData();
//		Database.instance.getHoser();
//		Database.instance.updateUserID2Tob_char();
//		Database.instance.getBackUserID();
//		Database.instance.updateLevelCharFromLoginOut();
//		Database.instance.updateCharIDDBFromFriendlist();
//		Database.instance.getUserIDFromTobChar();
//		Database.instance.addChar2DBFomLoginout();
//		Database.instance.updateCharInfo2DB();
//		Database.instance.updateLevelCharInfo2DB();
//		readLineText("map/bk/Errorlogin.txt");
		System.out.println("Starting server...");
		
		controllerManager = new ServerControllerManager();

		controllerManager.addServerController(ServiceID.REAL, realController = new RealController());
		DataGame.load();
		RealController.intance.initData();
		Database.instance.loadAllClan();
		MapBangHoi map=(MapBangHoi)RealController.mapList.get(27);
		map.initLanhDiaBang();
		
		MapHangDong maphd=(MapHangDong)RealController.mapList.get(52);
		maphd.initHangDongBang();
		
		maphd=(MapHangDong)RealController.mapList.get(53);
		maphd.initHangDongBang();
		
		maphd=(MapHangDong)RealController.mapList.get(54);
		maphd.initHangDongBang();
		
		Clan.initThreadUpdateClan();
		EventTrungThu.initEventTrungThu();
		System.err.println("SO LUONG MONSTER CON LAI CO THE TAO "+RealController.intance.idGen.getSize(Actor.CAT_MONSTER));
		System.out.println("done.");
		new Thread(DBUserLogger.instance).start();
		BotThachDau.createThreadBot();
		Char.startThreadMonsterVanTieu();
		Char.startThreadCharHoVe();
		Char.startThreadMonsterHoTong();
		Database.instance.loadAllMonsterVantieu();
		Map.initShopNpc();
		Char.startThreadXoso();
		Char.startThreadXosoLow();
//		Map.initThungGo();
//		short id=RealController.intance.idGen.getID(0, "");
//		System.err.println("CHUAN BI PUT NGOC LAI: "+id);
//		RealController.intance.idGen.putID(id, 0, "");
//		RealController.intance.idGen.putID(id, 0, "");
//		RealController.intance.idGen.putID(id, 0, "");
//		RealController.intance.idGen.putID(id, 0, "");
		
		String nt=(new Date(System.currentTimeMillis())).toString();
		new Thread(){
			@Override
			public void run() {
				Thread.currentThread().setName("Thread teamserver 1");
				System.err.println("THREAD ID: "+Thread.currentThread().getId());
				while(true){
					Calendar cl = Calendar.getInstance();
					int iHour = cl.get(Calendar.HOUR_OF_DAY);
					int iMinute = cl.get(Calendar.MINUTE);
					if(iHour==timeStart&&iMinute>=minute&&iMinute<=minute+1&&!isStart){
						isStart=true;
//						Database.instance.backupTobCharData();
						try {
							Thread.sleep(30000);
							System.out.println("CHUAN BI TAT SV");
							((AdminHandler)RealController.getHandler(CMD_SERVER.ADMIN_COMMAND)).stopServer();
							
							closeSocketListen();
							Thread.sleep(30000);
							System.exit(0);
						} catch (Exception e) {
							e.printStackTrace();
						}
					}else if(iHour!=timeStart){
						isStart=false;
					}
					Map m=RealController.mapList.get(65);
					try {
						System.out.print(" "+timeStart+" CT "+iHour+" pb="+m.ALL_REGION.size()+" > "+MapPhoBan.playerInPhoBan.size()+" > pt: "+PartyHandler.ALL_PARTY_IN_GAME.size()+" > td: "+RealController.mapList.get(109).ALL_REGION.size()+" vt: "+(Char.V_MONSTER_VAN_TIEU.size()+"_"+Char.H_MONSTER_VAN_TIEU.size())+" charbot: "+Map.ALL_CHAR_BOT.size()+" _ "+BotThachDau.V_BOT_THACH_DAU.size()+" allchar: "+CharManager.instance.vChars.size()+" "+CharManager.instance.charID.size()+" UT: "+CharManager.instance.userID_OUT.size());
						Thread.sleep(30000);
					} catch (InterruptedException e) {
					}
				}
			}
		}.start();
		
		new NapTien();
		readText("map/help.txt");
		new SpawnBoss();
		new ChienTruongBang();
		new TranhDoatLanhTho();
		new EventHalloween();
		new EventNoel();
		new EventTet();
		Map.createBigImageX4();
//		Item.loadTest();
//		NapTien.instance.checkNapTien("chienthan");
		new Thread(){
			@Override
			public void run() {
				Thread.currentThread().setName("LOG CCU");
				while(running){
//					System.out.println(Runtime.getRuntime().totalMemory()+" TONG HEAPSIZE "+SessionManager.instance.size()+" | "+CharManager.instance.size());
					TeamServer.maxCCU=TeamServer.maxCCU>SessionManager.instance.size()?TeamServer.maxCCU:SessionManager.instance.size();
					TeamServer.minCCU=TeamServer.minCCU<SessionManager.instance.size()?TeamServer.minCCU:SessionManager.instance.size();
					TeamServer.maxUser=TeamServer.maxUser>CharManager.instance.totalChar()?TeamServer.maxUser:CharManager.instance.totalChar();
					long t=System.currentTimeMillis();
					if(t-timeRemovePool>300000){
						try {
							Database.connPool.closeIdleConnection();
							Database.connPoolNap.closeIdleConnection();
//							Database.connPoolbackup.closeIdleConnection();
						} catch (Exception e) {
						}
						timeRemovePool=System.currentTimeMillis();
						
					}
//						System.out.println("UPDATE: "+update);
					if(t-TeamServer.timeStartServer>3600000){// 1h
						TeamServer.timeStartServer=System.currentTimeMillis();
						// save ccu vao db
						Database.instance.logCCU();
						TeamServer.maxCCU=SessionManager.instance.size();// save lai max ccu moi
						TeamServer.minCCU=SessionManager.instance.size();
						
						try {
							Clan.saveALlClan();
						} catch (Exception e) {
						}
					}
					try {
						Thread.sleep(500);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}
		}.start();
		timeStartServer=System.currentTimeMillis();
		timeRemoveSecssion=System.currentTimeMillis();
		maxCCU=0;
		minCCU=0;
//		Hashtable<String, String> ipClient=new Hashtable<String, String>();
		new Thread(new Runnable() {
			public void run() {
				Thread.currentThread().setName("HUY SESSION WA LAU");
				timeRemoveChar=System.currentTimeMillis();
				int countLoadTop=0;
				while (running) {
					long t = System.currentTimeMillis();
//					if(t-timeRemoveChar>15*60*1000){
//						CharManager.instance.removeChar();
//						timeRemoveChar=t;
////						Logger.logString("Xoa CHAR", "dellChar.txt");
//					}
					if(countLoadTop>=30){
						Database.instance.getTopLevel();
						Database.instance.getTopXu();
						Database.instance.getTopHoatDong();
					}
//					if(t-timeRemoveSecssion>15*60000){
						timeRemoveSecssion=t;
						Vector<Session> sessionList =SessionManager.instance.sessionList;
						int size=sessionList.size();
						int firmwareAnd=0;
						for (int i = size - 1; i >= 0; i--) {
							try {
								Session s = sessionList.get(i);
								if (s != null) {
//									CCUProvider ccu=Database.allProvider.get(s.clientProvider);
									CCUProvider ccu=Database.allProvider.get("0");
									if(ccu!=null){
										ccu.tempCCU++;
										ccu.ccuFirmWareTemp[s.firmWare]++;
									}
									if(s.firmWare==1){
										firmwareAnd++;
									}
									if (s.userID == -1 && t - s.connectTime > 600000){
										s.disconnect(5);
									}
									else if (t - s.lastActiveTime > 3600000){
//									else if (t - s.lastTimeSendData > 60000){
//										System.out.println("NGAT KET NOI ");
										if(s.userID>-1){
											Char p=CharManager.instance.getByUserID(s.userID);
											if(p!=null&&p.map.isMapBanhang()&&!p.exit){
												continue;
											}
										}
										s.disconnect(6);
									}
								}
							} catch (Exception e) {
							}
						}
						maxCCUAD=firmwareAnd;
						try{
//						Set<String>set=Database.allProvider.keySet();
//						Iterator<String> all=set.iterator();
//							while(all.hasNext()){
								CCUProvider ccu=Database.allProvider.get("0");
								if(ccu!=null){
									ccu.ccu=ccu.tempCCU;
									ccu.tempCCU=0;
									//ccu.ccuFirmWare=ccu.ccuFirmWareTemp;
									for(int k=0;k<ccu.ccuFirmWareTemp.length;k++){
										ccu.ccuFirmWare[k]=ccu.ccuFirmWareTemp[k];
										ccu.ccuFirmWareTemp[k]=0;
									}
								}
//							}
							Database.instance.saveLogFirmWare(ccu.getInfoLog());
						}catch (Exception e) {
							e.printStackTrace();
						}
						Database.instance.updateTimeX2ExpLatHinh();
						Database.instance.loadTimeX2Server();
//					}
					try {
						Thread.sleep(30000);
					} catch (InterruptedException e) {
					}
					countLoadTop++;
				}
			}
		}).start();
		try {
			// Set up the server first of all
			listenSocket = new ServerSocket(PORT);
			System.out.println("Listen on port " + PORT);
			// long curTime;
//			Thread.currentThread().setName("MAIN THREAD");
			while (running) {
				// listen for and accept the connection
					
				try {
					Socket clientSocket = listenSocket.accept();
					String ip="";
					try{
						/*InetAddress inet=clientSocket.getInetAddress();
						System.out.println(inet.getCanonicalHostName()+" DIA CHI REMOTE");
						NetworkInterface ni=NetworkInterface.getByInetAddress(inet);
						byte []mac=ni.getHardwareAddress();
						for(int i=0;i<mac.length;i++){
							
						}
						System.out.println("CHAP NHAN KET NOI "+mac.length);
						for (int i = 0; i < mac.length; i++) {
		                    System.out.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : "");
		                }*/
						InetAddress inet=clientSocket.getInetAddress();
						ip=inet.getHostAddress();
					}catch (Exception e) {
						e.printStackTrace();
					}
					if(AdminHandler.isStopServer){
						clientSocket.close();
					}else{
						Session conn = new Session(clientSocket, realController);
						conn.start();
						conn.ip=ip;
//						System.out.println(clientSocket.getInetAddress()+" >>>>");
					}
					
				} catch (Exception e) {
					e.printStackTrace();
				}
//				String ip = clientSocket.getRemoteSocketAddress().toString().substring(1);
			}
		} catch (BindException bindEx) {
			RealController.intance.saveAllChar(false);
			try{
				Thread.sleep(30000);
			}catch(Exception ex){
				
			}
			System.exit(0);
			System.out.println("SERVER EXIT");
		} catch (Exception genEx) {
			genEx.printStackTrace();
		}finally{
		}
//		Logger.writeToDB();
		System.out.println("Server shuting down");
		// wait 10s for other thread close
//		try {
//			Thread.sleep(10000);
//		} catch (InterruptedException e) {
//		}
		System.out.println("Server stop");
//		System.exit(0);
	}
	/*static Hashtable<String, CharInfo> charinfo=new Hashtable<String, CharInfo>();
	public static void loadCharData(){
		Vector<String>charnap=new Vector<String>();
		charnap=readData("map/bk/charnap.txt","charnap.txt");
		
		Vector<String>infonap=new Vector<String>();
		infonap=readData("map/bk/infonap.txt","infonap.txt");
		
//		Vector<String>getnap=new Vector<String>();
//		infonap=readData("map/bk/getMoney.txt","getnap.txt");
		for(int i=0;i<charnap.size();i++){
//			CharInfo cInfo=charinfo.get(charnap.elementAt(i));
//			if(cInfo==null){
//				cInfo=new CharInfo();
//				cInfo.name=charnap.get(i);
//			}
			CharInfo cInfo=new CharInfo();
			cInfo.name=charnap.get(i);
			for(int j=0;j<infonap.size();j++){
				String st[]=Char.split(infonap.get(j), " ");
				if(st[0].toLowerCase().startsWith(cInfo.name.toLowerCase())){
					if(st[2].equals("xu")){
						try {
							cInfo.money+=Integer.parseInt(st[1]);
							
						} catch (Exception e) {
							// TODO: handle exception
						}
					}else{
						try {
							cInfo.luong+=Integer.parseInt(st[1]);
							
						} catch (Exception e) {
							// TODO: handle exception
						}
					}
				}
			}// tong so tien nap cua 1 char
			// save vao db
			System.out.println(i+" >>>>>>");
			Database.instance.saveCharInfo2DB(cInfo);
		}
	}*/
	private static void readLineText(String st){
		try{
//			InputStream is = "".getClass().getResourceAsStream(st);
			FileInputStream fis = new FileInputStream(st);
			DataInputStream is=new DataInputStream(fis);
//			Vector listWord=new Vector();
//			InputStreamReader isr = null;
			BufferedReader isr=null;
			try {
//				isr = new InputStreamReader(is,"UTF-8");
				isr=new BufferedReader(new InputStreamReader(is,"UTF-8"));
			} catch (Exception e) {
				e.printStackTrace();
			}
//			test = new String();
			stHelp="";
			int ch=0;
			String strLine="";
			try {
				while ((strLine=isr.readLine())!=null) {
					ch++;
//					String t=((char)ch)+"";
					if(ch%2==0){
						try{
						String info[]=Char.split(strLine, " ");
//						Database.instance.updateIDCharDB(info[0], Integer.parseInt(info[1]));
						System.out.println(strLine);
						}catch (Exception e) {
						}
						// 
					}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
//			stHelp=test;
			try {
				isr.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
			try {
				is.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
			try {
				fis.close();
				
			} catch (Exception e) {
			}
		}catch (Exception e) {
		}
	}
	public static Vector<String> readData(String st,String filename) {
		Vector<String> test=new Vector<String>();
		try{
//		InputStream is = "".getClass().getResourceAsStream(st);
		FileInputStream fis = new FileInputStream(st);
		DataInputStream is=new DataInputStream(fis);
//		Vector listWord=new Vector();
		InputStreamReader isr = null;
		try {
			isr = new InputStreamReader(is,"UTF-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
//		test = new String();
		stHelp="";
		int ch;
		int count=0;
		try {
			while ((ch = isr.read()) > -1) {
				String t=((char)ch)+"";
//				if(!t.equals("/n")){
				char c=(char)ch;
				if((c>='a'&&c<='z')||(c>='A'&&c<='Z')||(c>='0'&&c<='9')){
					stHelp = stHelp + (char) ch;
				}else{
					if(stHelp.trim().length()>0){
					test.add(stHelp);
//					System.out.println(stHelp);
//					util.Logger.logString(stHelp,filename);
					stHelp="";
					count++;
					}
				}
			}
			System.out.println("SO LUONG CHAR "+filename+" la >> "+count);
		} catch (IOException e) {
			e.printStackTrace();
		}
//		stHelp=test;
		try {
			isr.close();
		} catch (Exception e) {
			// TODO: handle exception
		}
		try {
			is.close();
		} catch (Exception e) {
			// TODO: handle exception
		}
		try {
			fis.close();
			
		} catch (Exception e) {
		}
	}catch (Exception e) {
	}
		return test;
	}
	private static String readText(String st) {
		String test = "";
		try{
//		InputStream is = "".getClass().getResourceAsStream(st);
		FileInputStream fis = new FileInputStream(st);
		DataInputStream is=new DataInputStream(fis);
//		Vector listWord=new Vector();
		InputStreamReader isr = null;
		try {
			isr = new InputStreamReader(is,"UTF-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
//		test = new String();
		stHelp="";
		int ch;
		try {
			while ((ch = isr.read()) > -1) {
				stHelp = stHelp + (char) ch;
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
//		stHelp=test;
		try {
			isr.close();
		} catch (Exception e) {
			// TODO: handle exception
		}
		try {
			is.close();
		} catch (Exception e) {
			// TODO: handle exception
		}
		try {
			fis.close();
			
		} catch (Exception e) {
		}
	}catch (Exception e) {
	}
		return test;
	}
	public void GetMACAddress(InetAddress ip){
		
	}
	public static String stHelp="";
	public static int getGameID() {
		return 19;
	}
	public static int getGameIDNapTien() {
		return 28;
	}
	public static boolean isServerLocal(){
		return server==0;
	}
	public static String getNameServer() {
		if(server==1)
			return "KL";
		return "KL";
	}
	public static void closeSocketListen(){
		running=false;
		try {
			listenSocket.close();
			
		} catch (Exception e) {
		}
		try {
			listenSocket=null;
		} catch (Exception e) {
		}
	}
}
