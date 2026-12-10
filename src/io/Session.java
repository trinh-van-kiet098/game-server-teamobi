package io;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.Vector;

import real.Char;

public class Session extends Thread {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private volatile boolean connected = false;

	protected Socket socket;
	public int userID = -1;

	public int serviceID = -1;

//	public byte bigProvider=0,privateProvider=0;// 0: TEAM; 1: VTC
//	public short clientProvider = 0;
//	public byte agentProvider = 0;
	
	public static final byte JAVA = 0;
	public static final byte ANDROID = 1;
	public static final byte IPHONE_JB = 2 ;
	public static final byte IPHONE_STOTE = 3 ;
	public static final byte PC = 4 ;
	public static final byte WINDOW_PHONE = 5;
	public static final byte NOKIA_OVI = 6;
	public static final byte NOKIA_ANDROID = 7;
	public static final byte ANDROID_STORE = 8;
	public static final byte WINDOW_PHONE_STORE = 9;
	
	public String bigProvider="0";
	public String privateProvider="0";// 0: TEAM; 1: VTC
	public String clientProvider ="0";
	public String agentProvider = "0";
	public String username = "";
	public String charname = "";
	public int versionCode=0;
	public byte firmWare=0,vsTile=0;// 0-java,1 android,2 iphone,3 3d,4-pc
	public boolean isLogin=false,available=false;
	public short w=320,h=320;
	public String IMEI=""; 
	public short timeThamdinh=0;
	public String syntax="",centerReg="",unameReg="";
	
//	protected DataInputStream dis;
//
//	private OutputStream os;

	ISessionHandler messageHandler;

	private Sender sender;

	public Object LOCK = new Object();
	public long connectTime;
	private byte key[];
	public long lastActiveTime;
	public long lastTimeSendData;

//	public long byteSent, byteReceived;
	public int idPrivateParty = -1;
	// public int tempIDActor;
	public byte isOldVersion = 0;
	public boolean exit = false;

	public LogInData lgData;

	private int curR;

	private int curW;

	// public Session instance;
	public Session(Socket socket, ISessionHandler handler) {
		connectTime = System.currentTimeMillis();
		try {
			// logger.debug("Session", "Creating new in/out streams.");
			setSocket(socket);
			messageHandler = handler;
			connected = true;
			// instance=this;
			SessionManager.instance.add(this);

		} catch (IOException ioEx) {
			// logger.error("Session", "IO Exception.");
			ioEx.printStackTrace();
		}
	}
	int loginday=0;
	public Session(Socket s, LogInController instance, boolean b) {
		connectTime = System.currentTimeMillis();
		try {
			// logger.debug("Session", "Creating new in/out streams.");
			setSocket(s);
			messageHandler = instance;
			connected = true;
			// instance=this;
//			SessionManager.instance.add(this);
			loginday=1;
		} catch (IOException ioEx) {
			// logger.error("Session", "IO Exception.");
			ioEx.printStackTrace();
		}
	}
//	public Object synUpdate=new Object();
	public void initTheadUpdateChar(){
		/*new Thread(){
			@Override
			public void run() {
				while(connected){
					try {
						Char p=CharManager.instance.getByUserID(userID);
						if(p!=null){
							p.update();
						}
						synchronized (synUpdate) {
							synUpdate.wait();
						}
					} catch (Exception e) {
					}
					
				}
			}
		}.start();*/
	}
	private byte readKey(byte b) {
		byte i = (byte) ((key[curR] & 0xff) ^ (b & 0xff));
		// if (curR >= key.length)
		// curR %= key.length;
		curR = (curR + 1) % key.length;
		return i;
	}

	private byte writeKey(byte b) {
		byte i = (byte) ((key[curW] & 0xff) ^ (b & 0xff));
		curW = (curW + 1) % key.length;
		// if (curW >= key.length)
		// curW %= key.length;
		return i;
	}

	public void setKey(byte key[]) {
		this.key = key;
	}

	public String getIP() {
		return socket.getRemoteSocketAddress().toString();
	}

	public void setMessageHandler(ISessionHandler handler) {
		messageHandler = handler;
	}

	public Sender getSender() {
		return sender;
	}

	protected void setSocket(Socket socket) throws IOException {
		this.socket = socket;
//		if (socket != null) {
//			dis = new DataInputStream(socket.getInputStream());
//			os = socket.getOutputStream();
//		}
	}

	// public static long nThead = 0;
	public short messCount=0;
	public long lastCheck=System.currentTimeMillis();
	@Override
	public void run() {
		sender = new Sender();
		Message message;
		// nThead++;
		try {
			DataInputStream dis=null;
			try {
				if(socket!=null)
					dis=new DataInputStream(socket.getInputStream());
				Thread.currentThread().setName("READ ");
			} catch (Exception e) {
//				e.printStackTrace();
//				System.out.println("SC CLOSE");
			}
//			sendMessage(MessageCreator.createMsgMonsterTemplate());
			boolean setname=false;
			while (connected) {
				if(username!=null&&!username.equals("")&&!setname){
					Thread.currentThread().setName("read "+username);
					setname=true;
				}
				message = readMessage(dis);
				lastActiveTime = System.currentTimeMillis();
				try {
					messageHandler.processMessage(this, message);
					if(!messageHandler.isHandlerLogin()){
						if(message.command!=CMD_SERVER.LOGIN&&message.command!=CMD_SERVER.GET_ANY_BYTE_DATA&&message.command!=CMD_SERVER.CMD_GET_CHUNK_DATA
								&&message.command!=CMD_SERVER.GET_ANY_IMAGE&&message.command!=CMD_SERVER.GET_ANY_IMAGE_MAP&&message.command!=CMD_SERVER.CHAR_INFO&&message.command!=CMD_SERVER.MONSTER_INFO)
						{
							  messCount++;
							  if (messCount > 200) {
								  if (System.currentTimeMillis() - lastCheck < 5000) {
									  
									  System.out.println(username+"_"+clientProvider+"_"+agentProvider+" ======================>SEND TOO MUCH "
											  + messCount
											  + "===========================LAST CMD=" + message.command);
									  break;
								  } else {
									  lastCheck = System.currentTimeMillis();
									  messCount = 0;
								  }
							  }
						}else {
							/*if(Map.checkSendmsg){
								countGetdata++;
								if (countGetdata > 200) {
									  if (System.currentTimeMillis() - tcheck < 5000) {
										  System.out.println(username+"_"+clientProvider+"_"+agentProvider+" ======================>SEND TOO MUCH GETDATA "
												  + countGetdata
												  + "===========================LAST CMD=" + message.command);
									  }
									  countGetdata=0;
									  tcheck=System.currentTimeMillis();
								}	  
							}*/
						}
					}
				} catch (Exception e) {
				}
			}
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			disconnect(7);
		}
//		disconnect(7);
	}

//	int rmsg = 0;

	private Message readMessage(DataInputStream dis) throws Exception {
		Message msg = null;
//		try {
			int cmd = dis.readByte();
			if (key != null) {
				cmd = readKey((byte) cmd);
			}
			short size = 0;
			if (key != null) {
				byte a1 = dis.readByte();
				a1 = readKey(a1);
				byte a2 = dis.readByte();
				a2 = readKey(a2);
				size = (short) (((a1 & 0xff) << 8) | (a2 & 0xff));
				if (size > 10000) {
					throw new IOException("Data too big");
				}
				
			} else {
				size = (short) dis.readUnsignedShort();
				
				if (size > 10000) {
					throw new IOException("Data too big");
				}
			}
			byte data[] = new byte[size];

			int byteRead = 0;
			while (byteRead != -1 && byteRead < size) {
				int len = dis.read(data, byteRead, size - byteRead);
				if (len > 0) {
					byteRead += len;
				}
				if (len == -1) {
					return null;
				}
			}
			if (key != null) {
				for (int i = 0; i < data.length; i++) {
					data[i] = readKey(data[i]);
				}
			}
			msg = new Message(cmd, data);
//			rmsg++;
//			 System.out.println("key cua msgREAD thu "+cmd+" la : "+(new String(data)));
//			byteReceived += size + 1;
//		} catch (Exception e) {
////			 System.err.print("  CD  "+e.toString()+"   ");
//			return null;
//		}
		// read type of message
		// int type = dis.readUnsignedByte();
		// read message command
		return msg;
	}

	int llll = 0;

	public byte zoomLevel=1;

	public byte keybord;

	public String version="0.1";

	public boolean lowConfig;
	public void sendMessageLogin(Message m){
		sender.sendMessage(m, 8);
//		sender.sendMessageLogin(m);
	}
	public void sendMessage(Message m) {
		try {
			if (m != null) {
				/*for (int i = 0; i < hasGroup.size(); i++) {
					if (hasGroup.get(i).get(m.command) != null) {
						sender.sendMessage(m, i);
						return;
					}
				}*/
				sender.sendMessage(m, 8);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

//	public void doSendMsg(Message m) {
//		try {
//			if (connected) {
//				byte data[] = m.toByteArray();
//				synchronized (os) {
//					if (key != null && data[0] != -40) {
//						byte sdata[] = new byte[data.length];
//						for (int i = 0; i < data.length; i++) {
//							sdata[i] = writeKey(data[i]);
//						}
//						os.write(sdata);
//					} else
//						os.write(data);
//				}
//			}
//		} catch (Exception e) {
//			// e.printStackTrace();
//
//		}
//	}
	public boolean isVersion02(){
		return version.compareTo("0.2")>-1;
	}
	public boolean isVersion18(){
		return version.compareTo("1.8")>-1;
	}
	public boolean isVersion206(){
		return version.compareTo("2.0.6")>-1;
	}
	public boolean isVersion15(){
		return version.compareTo("1.5")>-1;
	}
	public boolean isVersion08(){
		return version.compareTo("0.8")>-1;
	}
	public boolean isConnected() {
		return connected;
	}

	public void notifySender() {
		try {
			synchronized (LOCK) {
				LOCK.notify();
			}
		} catch (Exception e) {
		}
	}
//	public void disconnect(){
//		if(connected){
//			connected=false;
//		}
//	}
	public void disconnect(int cause) {
		exit = true;
		notifySender();
		if (connected) {
			try {
				socket.close();
			} catch (Exception e) {
			}
			connected = false;
			try {
				SessionManager.instance.remove(this);
			} catch (Exception e) {
			}
			try {
//				if (userID != -1) {
					messageHandler.onDisconnected(this);
					userID = -1;
//				}
			} catch (Exception e) {
			}
		}
		connected = false;
		userID = -1;
		try {
			synchronized (LOCK) {
				LOCK.notify();
			}
		} catch (Exception e) {
		}
	}

	public static byte groupCmd[][] = {
			/*{ CMD.ACTORS_POS,CMD.CHARLIST, CMD.REQUEST_CHAR_INFO,
				CMD.REQUEST_MONSTER_INFO,CMD.CHAR_INFO,
				CMD.MONSTER_INFO,},// actorpos
			
			{ CMD.REQUEST_ITEM_INFO, CMD.REQUEST_MAIN_INFO,
					CMD.REQUEST_WEARING_INFO, CMD.RQ_MAINCHAR_INFO,
					CMD.GET_MONSTER_TEMPLATE, CMD.GET_MAINCHAR_INFO,
					CMD.CMD_DETAIL_CHAR, CMD.MAIN_CHAR_INFO
			},// info actor
			{ CMD.ATTACK_PLAYER, CMD.ATTACK_MONSTER, CMD.PLAYER_ATTACK_PLAYER,
					CMD.ATTACK_MONSTER_RESULT, CMD.MONSTER_ATTACK_PLAYER,
					CMD.LEVEL_UP, CMD.SET_XP, CMD.BOSS_ATTACK, CMD.ACTOR_DIE,
					CMD.MONSTER_DIE, CMD.CMD_ATTACK_MULTI_TARGET,
					CMD.BUFF_ATTACK, CMD.AEO_ATTACK, CMD.PLAYER_OUT, CMD.REMOVE_ACTOR,CMD.MOVE },// attack
					
			{ CMD.SET_CHAR_PROPERTIES, CMD.CHAR_INVENTORY,
					CMD.CHAR_WEARING,
					CMD.INFO_ANIMAL_CHAR, CMD.CMD_GET_WEAPONE_INFO,
					CMD.NEW_H_MP, CMD.USE_BUFF, CMD.KICK_PARTY,
					CMD.ADD_TO_PARTY, CMD.CREATE_PARTY, },// char

			{ CMD.KHAM_ITEM_OK, CMD.EFF_KHAM, CMD.GET_GEM, CMD.EP_NGOC,
					CMD.KHAM_ITEM, CMD.DO_IMBUE_ITEM, CMD.ADD_GEM_ITEM_IMBUE,
					CMD.ADD_ITEM_IMBUE, CMD.IMBUE_ITEM, },// kham , imbue
			{ CMD.BUY_DEPOSITE_ITEM, CMD.GET_DEPOSITE_ITEM,
					CMD.DEPOSITE_SELL_ITEM, CMD.REQUEST_SELL_ITEM,
					CMD.BUY_ITEM_SPECIAL, CMD.SELL_GEM_ITEM, },// sell
			{ CMD.START_GET_TOWN, CMD.QUEST_CLAN, CMD.CMD_CARD_TOWN,
					CMD.CMD_SET_TAX, CMD.INFO_CLAN_QUEST,
					CMD.CMD_GIVE_MONEY_CLAN, CMD.CMD_CHAT_CLAN,
					CMD.CMD_MSG_CLAN, CMD.CMD_SLOGAN_CLAN,
					CMD.CMD_MEMBER_OUT_CLAN, CMD.CMD_DEL_CLAN,
					CMD.CMD_KICK_MEMBER_CLAN, CMD.CMD_INVITE_CLAN,
					CMD.CMD_MEMBER_CLAN, },// clan

			{ CMD.CMD_WARP_GATE, CMD.CMD_INPUT_TEXT, CMD.CMD_MENU, CMD.CMD_TOP,
					CMD.CMD_GETINFO_CLAN, CMD.CMD_LOCATION, CMD.CMD_CONFIG,
					CMD.CMD_GET_FRIENDLIST, CMD.MOVE_TO_MAP, CMD.TRADE,
					CMD.COME_HOME_WHEN_DIE, CMD.CHANGE_MAP,Client2ServerCommand.DYNAMIC_NPC, CMD.DROP_LIST, },*/// chang
																				// map
	};
	public static Vector<Hashtable<Byte, Byte>> hasGroup = new Vector<Hashtable<Byte, Byte>>();
	static {
		for (int i = 0; i < groupCmd.length; i++) {
			Hashtable<Byte, Byte> has = new Hashtable<Byte, Byte>();
			for (int j = 0; j < groupCmd[i].length; j++) {
				try {
					has.put(groupCmd[i][j], groupCmd[i][j]);
				} catch (Exception e) {
				}
			}
			hasGroup.add(has);
		}
		System.out.println("SO LUONG NHOM "+hasGroup.size());
	}

	// int add=0;
	private class Sender implements Runnable {
		private Vector<ArrayList<byte[]>> sendDatas = new Vector<ArrayList<byte[]>>();

		// private ArrayList<byte[]> sendDatas = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDatasActorPos = new
		// ArrayList<byte[]>();// vector msg dc gui
		// private ArrayList<byte[]> sendDatasInfo = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDataAttack = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDataChar = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDataKham = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDataSell = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDataClan = new ArrayList<byte[]>();//
		// vector msg dc gui
		// private ArrayList<byte[]> sendDataMap = new ArrayList<byte[]>();//
		// vector msg dc gui

		public Sender() {
			lastTimeSendData = System.currentTimeMillis();

			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			sendDatas.add(new ArrayList<byte[]>());
			new Thread(this).start();
		}
		public void destroyAll(){
			for(int i=0;i<sendDatas.size();i++){
				sendDatas.get(i).removeAll(sendDatas.get(i));
			}
		}
//		 if(Map.getTown||type==1&&(uname.toLowerCase().equals("hoamoclan")||uname.toLowerCase().equals("strawberry")||uname.toLowerCase().equals("biandaonam")
//					||uname.toLowerCase().equals("duclack")||uname.toLowerCase().equals("watchfilm")||uname.toLowerCase().equals("phuonghoa")||uname.toLowerCase().equals("marukof")||uname.toLowerCase().equals("duyhung")
//					||uname.toLowerCase().equals("minhpavel")
//					||uname.toLowerCase().equals("quocchinh")
//					||uname.toLowerCase().equals("thuyan")
//					||uname.toLowerCase().equals("vtv91")
//					||uname.toLowerCase().equals("emyeuanh")
//					||uname.toLowerCase().equals("anhyeuem")
//					||uname.toLowerCase().equals("hoahong")
//					||uname.toLowerCase().equals("hoamai")
//					||uname.toLowerCase().equals("hoacai")
//					||uname.toLowerCase().equals("computer")
//					||uname.toLowerCase().equals("cogiaothao")
//					||uname.toLowerCase().equals("jupiter")
//					||uname.toLowerCase().equals("quoctandhpt5")
//					||uname.toLowerCase().equals(nickTest))
//					||uname.toLowerCase().equals("teamobi1")
//					||uname.toLowerCase().equals("zimzimvn")
//					||uname.toLowerCase().equals("tieulong82")
//					||uname.toLowerCase().equals("beenpro")
//					||uname.toLowerCase().equals("giangvnpro")
//					||uname.toLowerCase().equals("adminxinhdep")
//					||uname.toLowerCase().equals("chibimoon")
//					||uname.toLowerCase().equals("lamkckc")
//					)
		public void sendMessageLogin(Message m){
			try {
				byte data[]=m.toByteArray();
				if(socket!=null){
					OutputStream os=socket.getOutputStream();
					os.write(data);
					os.flush();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		public void sendMessage(Message m, int index) {
			if (connected) {
				try {
					byte data[] = m.toByteArray();

					if (data != null) {
						// System.err.println("KAKAK "+(++llll));
						// sendDatas.add(data);
						sendDatas.get(index).add(data);
					}
				} catch (Exception e) {
					System.out.println("LOI KHI GUI DATA");
				}
				lastTimeSendData = System.currentTimeMillis();
				try {
					synchronized (LOCK) {
						LOCK.notify();
					}
				} catch (Exception e) {
				}
			}
		}

		public byte[] int2Bytes(int number) {
			byte[] res = new byte[4];
			for (int i = 3; i >= 0; i--) {
				res[i] = (byte) number;
				number >>= 8;
			}
			return res;
		}
		private boolean emtyMsg(){
			for(int i=0;i<sendDatas.size();i++){
				if(sendDatas.get(i).size()>0)
					return false;
			}
			return true;
		}
		// int realSend=0;
		public void run() {
			try {
				OutputStream os=null;
				try {
					if(socket!=null)
						os=socket.getOutputStream();
					
					Thread.currentThread().setName("SEND ");
				} catch (Exception e) {
//					e.printStackTrace();
				}
				boolean setname=false;
				while (connected) {
					int i=8;
//					while(i<9){
						if(username!=null&&!username.equals("")&&!setname){
							Thread.currentThread().setName("SEND "+username);
							setname=true;
							
						}
						int count = 0;
						ArrayList<byte[]> senddata = sendDatas.get(i);
						try {
							while (senddata.size() > 0) {
								try {
									byte bytes[] = senddata.remove(0);
									if (key != null && bytes[0] != -40) {
										byte sdata[] = new byte[bytes.length];
										for (int j = 0; j < bytes.length; j++) {
											sdata[j] = writeKey(bytes[j]);
										}
										os.write(sdata);
									} else{
										os.write(bytes);
									}
								} catch (Exception e) {
								}
								count++;
								os.flush();
//								if(count>10)
//									break;
								/*if(count%5==0||senddata.size()==0){
									os.flush();
								}
								if (senddata.size() == 0) {
									count = 0;
									break;
								}*/
							}
						} catch (Exception e) {
							e.printStackTrace();
							if(os==null){
								break;
							}
						}
						/*i++;
						if(i>=9){
							if(!emtyMsg()){
								Thread.sleep(2);
								i=0;
							}
						}*/
//					}
					if (exit) {
						try {
							synchronized (LOCK) {
								LOCK.notify();
							}
						} catch (Exception ee) {
						}
						break;
					}
					if(os==null){
						break;
					}
					/*try {
						if(userID>-1){
							Char p=CharManager.instance.getByUserID(userID);
							if(p!=null){
								p.update();
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}*/
					try {
						synchronized (LOCK) {
							LOCK.wait(100);
						}
					} catch (InterruptedException e) {
					}
//					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					LOCK.notify();
				} catch (Exception ex) {
				}
			}
			exit = true;
			try {
				sendDatas.removeAll(sendDatas);
			} catch (Exception e) {
			}
		}
	}

	public void destroyAllMessage() {
		sender.destroyAll();
	}
	public boolean isPC(){
		return firmWare==PC;
	}
	public boolean isJ2ME(){
		return firmWare == JAVA;
	}
	
	public boolean isAndroid(){
		return firmWare==ANDROID;
	}
	public boolean isAndroidStore(){
		return firmWare==ANDROID_STORE;
	}
	public boolean isIPStore(){
		return firmWare==IPHONE_STOTE;
	}
	
	public boolean isWindowsPhoneStore(){
		return firmWare==WINDOW_PHONE_STORE;
	}
	public boolean isIPStoreJB(){
		return firmWare==IPHONE_JB;
	}
	public boolean isIphone(){
		return firmWare==IPHONE_JB||firmWare==IPHONE_STOTE;
	}
	public boolean isIphoneStore(){
		
		return firmWare==IPHONE_STOTE;
	}
	public boolean isWP(){
		return firmWare==WINDOW_PHONE;
	}

	public boolean isVersion19() {
		return version.compareTo("1.9")>-1;
	}

	public boolean isVersion201() {
		return version.compareTo("2.0.1")>-1;
	}
	public boolean isVersion204() {
		return version.compareTo("2.0.4")>-1;
	}
	public boolean isVersion208() {
		return version.compareTo("2.0.8")>-1;
	}
	public boolean isVersion212() {
		return version.compareTo("2.1.2")>-1;
	}
	public boolean isVersion214() {
		return version.compareTo("2.1.4")>-1;
	}
	public boolean isVersion218() {
		return version.compareTo("2.1.8")>-1;
	}
	public boolean isVersion219() {
		return version.compareTo("2.1.9")>-1;
	}
	public boolean isVersion220() {
		return version.compareTo("2.2.0")>-1;
	}
	public boolean isVersion223() {
		return version.compareTo("2.2.3")>-1;
	}

	public boolean isVersion227() {
		return version.compareTo("2.2.7")>-1;
	}
	public boolean isVersion238() {
		return version.compareTo("2.3.8")>-1;
	}
	public boolean isVersion239() {
		return version.compareTo("2.3.9")>-1;
	}
	public boolean isVersion241() {
		return version.compareTo("2.4.1")>-1;
	}
	public boolean isVersion255() {
		return version.compareTo("2.5.5")>-1;
	}
	public boolean isVersion258() {
		return version.compareTo("2.5.8")>-1;
	}
	public boolean isVersion262() {
		return version.compareTo("2.6.2")>-1;
	}
	public boolean isVersion264() {
		return version.compareTo("2.6.4")>-1;
	}
	public boolean isVersion265() {
		return version.compareTo("2.6.5")>-1;
	}
	public boolean isVersion280() {
		return version.compareTo("2.8.0")>-1;
	}
	public boolean isVersion261() {
		return version.compareTo("2.6.1")>-1;
	}
	public boolean is12Tuoi(){
		try {
			Calendar cl=Calendar.getInstance();
			int year=cl.get(Calendar.YEAR);
			String data[]=Char.split(ngaysinh, "/");
			Integer.parseInt(data[0]);
			Integer.parseInt(data[1]);
			if(Integer.parseInt(data[2].trim())>(year-18/*12*/)){
				return false;
			}
//		dưới 18 tuổi bạn chỉ được chơi 3h mỗi ngày
		} catch (Exception e) {
		}
		return true;
	}
	public String ngaysinh = "18/11/1984";
	public String noicap,ngaycap,hoten,diachi,cmnd;

	public long lastTimeLogout=0;

	public String ip="";

	public byte versionImage=-1;
	public boolean is18Tuoi(){
		try {
			Calendar cl=Calendar.getInstance();
			int year=cl.get(Calendar.YEAR);
			String data[]=Char.split(ngaysinh, "/");
			Integer.parseInt(data[0]);
			Integer.parseInt(data[1]);
			if(Integer.parseInt(data[2].trim())>(year-18)){
				return false;
			}
//			dưới 18 tuổi bạn chỉ được chơi 3h mỗi ngày
		} catch (Exception e) {
		}
		return true;
	}

	public boolean isVersion231() {
		return version.compareTo("2.3.1")>-1;
	}

	public boolean isVersion232() {
		return version.compareTo("2.3.2")>-1;
	}
	public boolean isVersion247(){
		return version.compareTo("2.4.7")>-1;
	}
	public boolean isVersion248(){
		return version.compareTo("2.4.8")>-1;
	}

	public boolean isVersion250() {
		return version.compareTo("2.5.0")>-1;
	}
	public boolean isVersion256(){
		return version.compareTo("2.5.6")>-1;
	}
	public boolean isVersion260() {
		return version.compareTo("2.6.0")>-1;
	}
	public boolean isVersion263() {
		return version.compareTo("2.6.3")>-1;
	}
	public boolean isVersion284() {
		return version.compareTo("2.8.4")>-1;
	}
	public boolean isVersion291() {
		return version.compareTo("2.9.1")>-1;
	}
	public boolean isVersion292() {
		return version.compareTo("2.9.2")>-1;
	}
	
}
