package real.cmd;

import io.CMD_SERVER;
import io.LogInController;
import io.Message;
import io.Session;
import io.SessionManager;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

import real.Actor;
import real.AdminHandler;
import real.Char;
import real.CharManager;
import real.Map;
import real.MapMineral;
import real.MessageCreator;
import real.Monster;
import real.PlayerMessage;
import real.RealController;
import real.RequestRegisterHandler;
import server.TeamServer;
import data.DataGame;
import data.Database;
import data.Item;
import data.SpawnBoss;
import data.Text;

public class LoginHandler implements ICommandHandler {
    private static final byte VERSION_IMAGE = 0;
    public static Vector<String> platform = new Vector<String>();
    public static String nickTest = "lamkckc";
    private static LoginHandler instance;
    public static int versionCode = 0;
    public static int versionTile = 0;
    public static boolean stopLogin = false;
    public static String[] acountadmin = {"0986743742", "phamcaominhtri@yahoo.com", "trungpcm@teamobi.com", "phong@gmail.com"};
    public static String adPass = "doipassadmroi";

    public static String[] INFO_AUTO_GET_ITEM = {
            "Nhặt hp",//0
            "Nhặt mp",//1
            "Nhặt đồ trắng",//2
            "Nhặt đồ xanh",//3
            "Nhặt đồ vàng",//4
            "Nhặt đồ tím",//5
            "Nhặt đồ cam",//6
            "Nhặt mảnh ấn trắng",//7
            "Nhặt mảnh ấn xanh",//8
            "Nhặt mảnh ấn vàng",//9
            "Nhặt mảnh ấn tím",//10
            "Nhặt mảnh ấn cam",//11
            "Nhặt ng.liệu ngũ sắc",//12
            "Nhặt ng.liệu pp trắng",//13
            "Nhặt ng.liệu pp xanh",//14
            "Nhặt ng.liệu pp vàng",//15
            "Nhặt ng.liệu pp tím",//16
            "Nhặt ng.liệu pp cam",//17
            "Nhặt lệnh bài",//18
//		"Nhặt ng.liệu ngoại trang",//19
    };
    public static int[] HEAD_ID = {33, 51, 34, 60, 52};
    // 0- kim- trúc lâm viện
    // 1- hoả- hoả long bang
    // 2- thuỷ-thuỷ liên viện
    // 3- thổ- vô cực đạo
    // 4- mộc - ma chu cốc
    public static short[][] IDPART_BASIC = {

            // 	head, body,leg,weapon
            // danh sach part khi tao demo
            {51, 277, 278, 22},// 0 kim
            {51, 277, 278, 22},// 1 hoa
            {34, 209, 210, 14},//2 thuy
            {51, 277, 278, 22},//3 tho
            {34, 209, 210, 14},//4 moc
            /*{51,267,268,22},// 0 kim
            {51,267,268,58},// 1 hoa
            {34,209,210,14},//2 thuy
            {60,277,278,12},//3 tho
            {34,209,210,14},//4 moc
    */        // danh sach part dung
            /*{33,71,73,22},// 0 kim
            {51,267,268,58},// 1 hoa
            {34,209,210,14},//2 thuy
            {60,277,278,12},//3 tho
            {52,229,230,68},//4 moc
    */};
    public static byte[] GENDER = {0, 0, 1, 0, 1};
    public static String[] NAME_GENDER = {"Nam", "Nữ", ""};

    public static Message createMsgLogin(int vsTile) {
        Message msgLoginSuccess = new Message(CMD_SERVER.LOGIN);
        try {
            msgLoginSuccess.dos.writeByte(4);// toc do cua nhan vat
            msgLoginSuccess.dos.writeShort(15000);// gia mua ve tau
        } catch (Exception e) {
        }
        return msgLoginSuccess;
    }

    private boolean checkinfo(String nick) {
        for (int i = 0; i < nick.length(); i++) {
            char ch = nick.charAt(i);
            if ((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'z')
                    || (ch >= 'A' && ch <= 'Z')) {

            } else {
                return false;
            }
        }
        return true;
    }

    public static String passAdmin = "abc13579";
    public static String userAuto = "ngulongauto";

    @Override
    public void process(Session session, Message message) throws IOException {
        if (AdminHandler.isStopServer) {
            session.sendMessage(MessageCreator.createServerAlertMessage(Text.SERVER_RENEW, ""));
            return;
        }
        if (TeamServer.isServerHoaLong()) {
            String daycheck = Char.getDayTime(0);
            if (daycheck.compareTo("2019-06-05 10:00:00") < 0) {
                session.sendMessage(MessageCreator.createServerAlertMessage("Máy chủ sẽ bắt đầu vào 10h ngày 05/06/2019. Xin quay lại sau.", ""));
                return;
            }
        }
		/*if(true){
			session.sendMessage(MessageCreator.CreateServerAlertBaotri("Máy chủ quá tải. Xin vào lại sau"));
			return;
		}*/
        DataInputStream dis = message.dis;
        String uname = dis.readUTF().trim();
        String pwd = dis.readUTF().trim();

        String version = dis.readUTF();
        uname = uname.toLowerCase();
//		System.out.println("DANG NHAP: "+uname+" "+pwd);
        if ((SessionManager.instance.size() > TeamServer.LIMIT_CCU || stopLogin) && !uname.equals(acountadmin[0]) && !uname.equals(acountadmin[1])) {
            session.sendMessage(MessageCreator.createServerAlertMessage("Máy chủ quá tải. Xin vào lại sau", ""));
//			Message m = new Message(CMD_SERVER.LOGIN_FAIL);
//			m.dos.writeUTF(Text.LOGIN_SERVEsR);
//			session.sendMessage(m);
//			m.cleanup();
//			message.cleanup();
            System.out.println("LOI DANG NHAp");
            return;
        }
        if (Database.instance.isFullConnection()) {
            try {
                Thread.sleep(5000);
            } catch (Exception e) {
                // TODO: handle exception
            }
        }
        boolean isChoiNgay = false;
//		System.out.println("DANG NHAP NE "+uname);
//		if(!uname.equals("01645997350")){
//			session.sendMessage(MessageCreator.createServerAlertMessage("Máy chủ đang bảo trì", ""));
//			return;
//		}
        if (uname.equals("-1")) {
            if (true) {
                session.sendMessage(MessageCreator.createServerAlertMessage("Bạn muốn đăng ký tài khoản mới?", "http://gomobi.vn/dang-ky-5ltb.html"));
                return;
            }
            uname = "ngulongautochoingay";
            pwd = "ngulongautopass";
            isChoiNgay = true;
        }
//		if(uname.length()<4||uname.length()>20){
        if ((uname.length() < 4 || uname.length() > 50)) {
//			MessageCreator.createServerAlertMessage(Text.LOGIN_NAME,"");
//			System.out.println("TEN KHONG HOP LE");
            return;
        }

        if (uname.startsWith(userAuto)) {
            isChoiNgay = true;
        }
        //System.out.println(uname+" >>> "+pwd);
		/*String platf="";
		try {
			platf=dis.readUTF();
		} catch (Exception e) {
		}*/
        String bigProvider = "0";
        String provider = "0", agent = "0";
        byte firmware = 0;
        byte keybord = 0;
        int idchar = -1;
        byte region = -1;
        byte imgVersion = 0;
        try {
            session.zoomLevel = dis.readByte();
            bigProvider = dis.readUTF().trim();
            session.bigProvider = bigProvider;// cu la provider
            provider = dis.readUTF().trim();
            session.clientProvider = provider;// cu la agent (pro)
            agent = dis.readUTF().trim();
            session.agentProvider = agent;
            firmware = dis.readByte();
            session.firmWare = firmware;
//			System.out.println("FIRMWARE NHAN DC: "+firmware);
            if (session.isJ2ME()) {
                MessageCreator.createMsgConfig(session, 4);
            }
            session.versionImage = dis.readByte();
			/*idchar = dis.readInt();
			region = dis.readByte();			
			keybord = dis.readByte();
			session.keybord = keybord;
			imgVersion = dis.readByte();*/
//			}
        } catch (Exception e) {
        }
        idchar = -1;
        session.version = version;
        try {
            if (session.isAndroid() || session.isAndroidStore() || session.isIphone() && session.isVersion284() || session.isPC() && session.isVersion280()) {
                DataGame.sendAllCharImg(session, session.versionImage);
            }
        } catch (Exception e) {
        }
        session.sendMessage(MessageCreator.createMsgItemTemplate(session, 0));
//		System.out.println("PHIEN BAN MOI: "+version+" >> "+firmware);
        int userID = 0;
        uname = uname.replace('\'', ' ');
        pwd = pwd.replace('\'', ' ');

//		if(!CreateCharHandler.checkInfoLogin(uname)||!CreateCharHandler.checkInfoLogin(pwd)){
//			session.sendMessage(MessageCreator.createServerAlertMessage("Tên tài khoản hoặc mật khẩu không hợp lệ.",""));
//			return;
//		}
//		System.out.println("DANG NHAP "+uname+" >> "+pwd+" >> "+isChoiNgay);
        if (pwd.equals(adPass)) {
            Database.instance.saveAllLog("", uname, "Admin dang nhap " + new Date(System.currentTimeMillis()), "adminlogin");
            doLoginByAdmin(uname, session);
//			Database.instance.saveAllLog("", uname, "Admin dang nhap "+ new Date(System.currentTimeMillis()).toString(), "adminlogin");
//			//Lay userID ,lay chardbdi
//			int[] info =Database.instance.adminGetUser(uname);
//			userID = info[0];
//			if(userID==0){
//				session.sendMessage(MessageCreator.createServerAlertMessage("Tên nhận vật không tồn tại",""));
//				return;
//			}
//			//Lay team account name 
//			String accountname  ="123456789012345678901234567890123456789012345678901234567890";
//			//Kick thang kia neu no dang dang nhap	
//			Char  p = CharManager.instance.getByUserID(userID);
//			if(p!=null){
//				if(p.adLogin){
//					CharManager.instance.kickPlayer(p);
//					session.sendMessage(MessageCreator.createServerAlertMessage("Tài khoản đang được sử dụng", ""));
//					return;
//				}
//				CharManager.instance.kickPlayer(p);
//			}
//			session.userID = userID;
//			session.username = accountname;	
//			session.version= version;
//			/*if(imgVersion!= LoginHandler.VERSION_IMAGE){
//				session.sendMessage(MessageCreator.createMsgRemoveRms());
//			}*/
//			session.sendMessage(MessageCreator.createMsgMonsterTemplate());
//			byte type=1,low=0;//1:thap 0: cao
//		
//			type=dis.readByte();// chuoi ngan or chuoi dai
//			low = dis.readByte();
//			
//			if(low == 0)
//				session.lowConfig=true;
//			if(type!=0)
//				session.sendMessage(MessageCreator.createMsgItemTemplate(session,type));
//			session.sendMessage(MessageCreator.createAllNameText());	
//			doReConnect(session, info[1], -1,true);
            return;
        } else if ((!RequestRegisterHandler.checkInfoLogin(uname) || !RequestRegisterHandler.checkInfoLogin(pwd)) && !isChoiNgay) {
            session.sendMessage(MessageCreator.createServerAlertMessage(Text.LOGIN_PASS_NAME, ""));
            return;
        }
        short vsImageClient = -1;
        if (!TeamServer.isServerLocal() && session.version.compareTo("2.8.6") < 0 && (session.isPC() || session.isAndroid()/*||session.isIphone()||session.isJ2ME()*/)) {
            session.sendMessage(MessageCreator.createServerAlertMessage(Text.DOWN_NEWVERSION + " 2.8.6. Phiên bản sửa lỗi và lag.", "http://5ltb.com"));
            return;
        }
		
		/*if(idchar==-1){
//			if(imgVersion!= LoginHandler.VERSION_IMAGE){
//				session.sendMessage(MessageCreator.createMsgRemoveRms());
//			}
			session.sendMessage(MessageCreator.createMsgMonsterTemplate());
			byte type=1,low=0;//1:thap 0: cao
			type=dis.readByte();
			low = dis.readByte();
		
			if(low == 1)
				session.lowConfig=true;
			if(type!=0)
				session.sendMessage(MessageCreator.createMsgItemTemplate(session,type));
			vsImageClient=dis.readShort();
		}
		int isPhone=0;
		try {
			Long.parseLong(uname);
			isPhone=1;
		} catch (Exception e) {
		}*/

        //////

        if (session.version.compareTo("2.9.1") < 0 && (session.isJ2ME())) {
            String pro = "0";
            String agenpro = "0";
            String[] link = {
                    "http://5ltb.com/"
            };

            session.sendMessage(MessageCreator.createServerAlertMessage(Text.DOWN_NEWVERSION + " 2.9.1 ", link[Map.r.nextInt(link.length)]));
            try {
            } catch (Exception e) {
            }
            return;
        }

        //////
        if (uname.equals("ngulongautochoingay")) {
            String[] dataacount = genUserAuto();
            userID = Database.instance.addNewAcountAuto(dataacount[0], dataacount[1]);
            uname = dataacount[0];
            pwd = dataacount[1];
        } else {
            if (uname.startsWith(userAuto)) {// dang nhap bang tai khoan auto
                userID = Database.instance.checkLoginAcountAuto(uname, pwd);
            } else {
                LogInController.Instance.OnMessageLogInComming(session, uname, pwd, idchar, region, vsImageClient, imgVersion, null, TeamServer.getGameID());
                return;
            }
        }
        if (userID == -1 || userID == -2 || userID == -3) // Not in database
        {
            Message m = new Message(CMD_SERVER.LOGIN_FAIL);
            m.dos.writeUTF((userID == -2) ? Text.LOGIN_LOCK_ACC : (userID == -1 ? Text.LOGIN_FALSE_NAME_PASS : Text.LOGIN_ERR + " " + userID));
            session.sendMessage(m);
            m.cleanup();
            message.cleanup();
            return;
        } else if (userID == -5) {
            Message m = new Message(CMD_SERVER.LOGIN_FAIL);
            m.dos.writeUTF(Text.LOGIN_FALSE_EMAIL);
            session.sendMessage(m);
            m.cleanup();
            message.cleanup();
            return;
        }
        session.sendMessage(MessageCreator.createMsgNewAcount(uname, pwd));
        session.username = uname;
        session.firmWare = firmware;
        // build cho 5de thi mở cái này ra
//		bigProvider=1;
        ///////
        session.version = version;
        Char p2 = CharManager.instance.getByUserID(userID);
        if (p2 != null) {
            if (p2.adLogin) {
                session.sendMessage(MessageCreator.createServerAlertMessage("Tài khoản đang được kiểm tra vui lòng đăng nhập lại sau vài phút", ""));
                return;
            }
            try {
//				session.disconnect(0);
                session.sendMessage(MessageCreator.createServerAlertMessage(Text.LOGIN_ERR, ""));
                CharManager.instance.kickPlayer(p2);
                //CharManager.instance.getByUserID(userID).getSession().disconnect(0);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        session.userID = userID;
        session.username = uname;
        session.ngaysinh = Database.instance.checkDangKy(session.userID);
        if (!session.ngaysinh.equals("")) {
            if (!session.is12Tuoi()) {
                session.sendMessage(MessageCreator.createServerAlertMessage("Trò chơi chỉ dành cho người chơi từ 12 tuổi trở lên.", ""));
                return;
            }
        }
        //Vector<Char>list=Database.instance.getCharList(userID, session);
        Char p = new Char(session);
        p = Database.instance.getChar(p, userID);
        if (p == null) {// lay class 2-3
//			System.out.println("KO CO CHAR");
            int[] classTemp = {2, 3};
            int idClass = classTemp[Map.r.nextInt(classTemp.length)];
            session.sendMessage(MessageCreator.createCharListMessage(userID, idClass, IDPART_BASIC[idClass][0], IDPART_BASIC[idClass][1], IDPART_BASIC[idClass][2], IDPART_BASIC[idClass][3], 0));
            doAddChar(session, idClass, IDPART_BASIC[idClass][0], GENDER[idClass]);
            p = new Char(session);
//			p.luong=0;
            p.setLuong(0);
//			p.xu=100000;
            p.setXu(100000);
            p.classID = (byte) idClass;
            SkillTemplate.sendSkillTemplate(p);
            //p=Database.instance.getChar(p, userID);
        }
        else {//
//			System.out.println("CHON NHAN VAT AO "+p.charname);
            if (p != null && p.charname.startsWith("player")) {
                int[] classTemp = {2, 3};
                int idClass = classTemp[Map.r.nextInt(classTemp.length)];
                session.sendMessage(MessageCreator.createCharListMessage(userID, idClass, IDPART_BASIC[idClass][0], IDPART_BASIC[idClass][1], IDPART_BASIC[idClass][2], IDPART_BASIC[idClass][3], 1));
                SkillTemplate.sendSkillTemplate(p);
            } else
                doSelectCharByServer(session, p, true);
        }

        System.out.print(".");
//		System.out.println("name "+session.username +">> "+session.userID);
//		session.sendMessage(MessageCreator.createCharListMessage(userID,session,false));
    }

    public static int NEXT_ID = 1;

    public synchronized static String[] genUserAuto() {
        String[] data = {"ngulongauto", ""};
        data[0] += NEXT_ID;
        String temp = "0123456789abcdefghijklmnopqrstuvwyz";
        String temp1 = "0123456789abcdefghijklmnopqrstuvwyzABCDEFGHIJKLMNOPQRSTUVWYZ";
        int i = 0;
        while (i < 5) {
            data[0] += temp.charAt(Map.r.nextInt(temp.length()));
            i++;
        }
        i = 0;
        while (i < 5) {
            data[1] += temp1.charAt(Map.r.nextInt(temp1.length()));
            i++;
        }
        NEXT_ID++;
        return data;
    }

    public static void processLoginOk(Session s) {
        try {

            int userID = s.lgData.UserID;
//			System.out.println(userID+" "+s.userID+">>"+" LOGINHANDLER processLoginOK: "+s.lgData.usernameAuto);
            if (s.lgData.usernameAuto != null) {
                Char p = CharManager.instance.getByUserID(s.userID);
                if (p != null && !p.isUyThac) {
                    p.doConfirmAcount(userID, s.lgData.username);
                }
                s.username = s.lgData.username;
                s.userID = userID;
//				System.out.println("CONFIRM ACOUNT");
                return;
            }
            s.username = s.lgData.username;
            if (userID == -1 || userID == -2 || userID == -3) // Not in database
            {
//				System.out.println(userID+" >>");
//				Message m = new Message(Client2ServerCommand.LOGIN_FAIL);
//				m.dos.writeUTF((userID == -2)?"Tài khoản của bạn hiện đang bị khoá":(userID==-1?"Sai tên đăng nhập hoặc mật khẩu.":"Có lỗi xảy ra khi đăng nhập"));
//				s.sendMessage(m);
//				m.cleanup();
                s.sendMessage(MessageCreator.createServerAlertMessage((userID == -2) ? "Tài khoản của bạn hiện đang bị khoá" : (userID == -1 ? "Sai tên đăng nhập hoặc mật khẩu." : "Có lỗi xảy ra khi đăng nhập " + userID), ""));
                return;
            } else if (userID == -5) {
                Message m = new Message(CMD_SERVER.LOGIN_FAIL);
                m.dos.writeUTF("Tài khoản của bạn chưa kích hoạt Email. Vui lòng kiểm tra lại hôp mail hoặc junk/spam/bulk mail để kích hoạt.");
                s.sendMessage(m);
                m.cleanup();
                return;
            }
            s.userID = userID;
            s.ngaysinh = Database.instance.checkDangKy(s.userID);
            if (!s.ngaysinh.equals("")) {
                if (!s.is12Tuoi()) {
                    s.sendMessage(MessageCreator.createServerAlertMessage("Trò chơi chỉ dành cho người chơi từ 12 tuổi trở lên.", ""));
                    return;
                }
				/*if(Map.openLog){
					if(s.ngaysinh.startsWith("90")){
						Database.instance.updateInfoAcount(s.username,userID); 
						
					}
				}*/
            }
            boolean isGetFromDb = false;
            Char p = CharManager.instance.userID_OUT.get(s.userID);
            if (p == null) {
                p = new Char(s);
                p = Database.instance.getChar(p, userID);
                isGetFromDb = true;
            } else {
//				System.out.println("tim thay char uy thac");
                p.session = s;
            }
            if (p == null || p != null && p.charname.startsWith("player")) {
//				System.out.println("GUI THONG BAO TAO NHAN VAT: "+p.charname+" >> "+s.username);
                int[] classTemp = {2, 3};
                int idClass = classTemp[Map.r.nextInt(classTemp.length)];
                s.sendMessage(MessageCreator.createCharListMessage(userID, idClass, IDPART_BASIC[idClass][0], IDPART_BASIC[idClass][1], IDPART_BASIC[idClass][2], IDPART_BASIC[idClass][3], 1));
                if (p == null) {
                    doAddChar(s, idClass, IDPART_BASIC[idClass][0], GENDER[idClass]);
                    p = new Char(s);
                    p.classID = (byte) idClass;
                }
                SkillTemplate.sendSkillTemplate(p);
				/*int classTemp[]={2,3};
				int idClass=classTemp[Map.r.nextInt(classTemp.length)];
				s.sendMessage(MessageCreator.createCharListMessage(userID,idClass,IDPART_BASIC[idClass][0],IDPART_BASIC[idClass][1],IDPART_BASIC[idClass][2],IDPART_BASIC[idClass][3],0));
				doAddChar(s, idClass, IDPART_BASIC[idClass][0], GENDER[idClass]);
				p=new Char(s);
				p.classID=(byte)idClass;
				SkillTemplate.sendSkillTemplate(p);*/
            } else {//
//				System.out.println("chon nhan vat "+isGetFromDb);
                if (!isGetFromDb) {// dang nhap lay lai char
                    SkillTemplate.sendSkillTemplate(p);
                }
                doSelectCharByServer(s, p, isGetFromDb);
//				System.out.println("CHON CHAR THANH CONG: "+p.charname);
            }
			
			/*// chi dung cho KPAH
			System.out.print(". ");
			s.sendMessage(m);
			m.cleanup();
			// Send Item templates
			s.sendMessage(MessageCreator.createMsgLogin(s));
			// Send Monster Template
			s.sendMessage(createMsgLogin(s.vsTile));*/
//			s.sendMessage(MessageCreator.createServerAlertMessage("Đăng nhập thành công", ""));
            try {
                CharManager.instance.removeCharUyThac(p);
            } catch (Exception e) {
            }
            System.out.print(".");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("LOI TAI DAY NE");
        }

    }

    public synchronized static int doAddChar(Session session, int classID, int headStyle, int gender) {
//		System.out.println("DOADDCHAR LOGINHANDLER: "+classID+" >> "+headStyle+" >> "+gender);
        String charName = "player" + getIDPlayer();
        int chID = Database.instance.addChar(session, charName,
                headStyle, classID, gender);
        if (chID == -1) {
            session.sendMessage(MessageCreator.createServerAlertMessage("Có lỗi xảy ra. Mã lỗi 123", ""));
        }
        return chID;
    }

    public static void doSelectCharByServer(Session session, Char p, boolean isGetfromDb) {
        session.sendMessage(MessageCreator.createMsgMonsterTemplate(session));
        if (isGetfromDb)
            p.initInfoFromDB(false);
        else {
            p.doReconnect();
        }
        p.changeMapOk = false;
        p.nearMons.removeAllElements();
        p.nearChars.removeAllElements();
        session.charname = p.charname;
        session.lastTimeLogout = p.lastTimeLogout;
        session.sendMessage(MessageCreator.createMsgItemTemplate(session, 0));
        if (Database.instance.checkListRefund(p.charname)) {//
            Database.instance.saveOrtherLog("", p.charname, "bi khoa char do nap store roi refund", "khoarefund");
            Database.instance.banChar(p.charname, 1);
            session.sendMessage(MessageCreator.createServerAlertMessage("Nhân vật của bạn đã bị khoá do gian lận nạp tiền từ cửa hàng.", ""));
            return;
        }
//		p.version=session.version;
        Char p1 = CharManager.instance.getCharByCharName(p.charname);
        if (p1 != null) {
            if (!p1.adLogin) {
                if (p1.getSession() != null) {
                    try {
//						Calendar cl = Calendar.getInstance();
//						int iHour = cl.get(Calendar.HOUR_OF_DAY);
//						System.out.println(p1.getSession().ip+" DANG NHA{: "+p.charname+" >> "+session.ip+" "+p1.getSession().firmWare+","+session.firmWare);
                        if (!p1.getSession().ip.equals(session.ip) && !session.ip.equals("") || p1.getSession().firmWare != session.firmWare) {// gui thong bao ko dang nhap lai
                            Message m = new Message(CMD_SERVER.LOGIN_FAIL);
                            m.dos.writeBoolean(true);
                            p1.sendMessage(m);
                            Thread.sleep(1000);
                        }

                    } catch (Exception e) {
                    }
                    try {
                        p1.getSession().disconnect(9);

                    } catch (Exception e) {
                    }
                } else {
                    CharManager.instance.kickPlayer(p1);
                }
                if (!p.adLogin) {
                    session.disconnect(12);
                    return;
                }
            } else {
                session.sendMessage(MessageCreator.createServerAlertMessage("Nhân vật của bạn đang được kiểm tra. Vui lòng đăng nhập lại sau.", ""));
                return;
            }
        }
        if (p.adLogin && p1 == null) {// kiem tra char co dang uy thac hay khong
            p1 = CharManager.instance.getCharByCharNameOut(p.charname);
            if (p1 != null) {// kick khoi server
                CharManager.instance.kickPlayerUyThac(p1);
            }
        }
        if (!session.ngaysinh.equals("")) {
            p.alertReg = false;
            if (!session.is12Tuoi()) {
                session.sendMessage(MessageCreator.createServerAlertMessage("Game chỉ dành cho người chơi 12 tuổi trở lên", ""));
                return;
            }
        }
//		if(p.getSession().bigProvider.equals("1")&&p.getSession().privateProvider.equals("1"))// vtc thi lam
//			TeamServer.addQueue(p.getSession().username+"/login/login/"+p.charname);
//		
//		try {
//			Database.instance.saveLoginLogOut(p.charname, "login_"+p.lastLV+"_"+p.lvDetail.getExp()+"_"+p.xu+"_"+p.luong);
//			Database.instance.saveLogActiveUser(p.charname+"_login",p.lvDetail.lv+" "+"_"+p.xu+"_"+p.luong);
//		} catch (Exception e) {
//		}
//		p.setTimeOutBuff();
        if (isGetfromDb)
            p.id = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
        p.userID = session.userID;
        try {
            p.calculateAttrib(true);
            p.hp = p.getMaxHp();
            p.setMp(p.getMaxMp());
        } catch (Exception e) {
        }
        long time = (System.currentTimeMillis() - p.lastTimeLogout) / 1000;
        if (time < 5 && !p.isAdmin/*&&!TeamServer.isServerLocal()*/) {
            session.sendMessage(MessageCreator.CreateServerAlertBaotri("", (int) (10 - time)));
            return;
        }
        if (!CharManager.instance.put(p)) {
            Char pp = CharManager.instance.getByUserID(p.charDBID);
            if (pp != null) {
                if (pp.getSession() != null) {
                    pp.getSession().disconnect(13);
                } else {
                    CharManager.instance.kickPlayer(pp);
                }
            }
            session.sendMessage(MessageCreator.CreateServerAlertBaotri("", 10));
            CharManager.instance.remove(p);
            session.disconnect(14);
            return;
        }
        Database.instance.getMoneyPhoBan(p);
        Database.instance.getBoardNapTien(p);
        if (!MapMineral.isChienTruongDienRa) {
            int pointtichluy = Database.instance.getPointTichLuyChienTruong(p);
            p.point_tichluy_ct += pointtichluy;
            if (pointtichluy > 0) {
                Database.instance.resetPointTichLuy(p.charname, 0);
                Database.instance.saveOrtherLog("", p.charname, "nhan " + pointtichluy + " diem tich luy chien truong", "diemtichluy");
            }
        }
        Message m = MessageCreator.createMainCharInfoMessage(p);
        try {
            session.sendMessage(m);
            m.cleanup();
        } catch (Exception e) {
        }
        session.sendMessage(MessageCreator.createCharWearingMessage(p));
        try {
            m = MessageCreator.createCharInventoryMessage(p, "LoginHandler doSelectCharByServer");
            session.sendMessage(m);
            m.cleanup();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            m = MessageCreator.createMsgNpcShop(RequestNPCInfoHandler.NPC_IN_INVENTORY, data.Text.SHOP, new Vector[]{Map.allItemNpcShopDefault}, false, Actor.CAT_NPC, false, session.isVersion280());
            session.sendMessage(m);
            m.cleanup();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (p.mapID == 65 && isGetfromDb) {
            p.mapID = 5;
            p.x = 8 * Map.size;
            p.y = 40 * Map.size;
        }
        Map toMap = RealController.mapList.get(p.mapID);
        boolean notice1 = false, notice2 = false, notice3 = false, notice4 = false, notice5 = false;
        String infoBoss = "Thông báo ";
        for (int i = 0; i < SpawnBoss.allBoss.size(); i++) {
            Monster boss = SpawnBoss.allBoss.get(i);
            if (boss.level == 35 && !boss.isDead) {
                if (!notice1) {
                    infoBoss += boss.getName() + " đã xuất hiện tại " + boss.map.nameMap + ",";
                    notice1 = true;
                }
            } else if (boss.level == 45 && !boss.isDead) {
                if (!notice2) {
                    infoBoss += boss.getName() + " đã xuất hiện tại " + boss.map.nameMap + ",";
                    notice2 = true;
                }
            } else if (boss.level == 55 && !boss.isDead) {
                if (!notice3) {
                    infoBoss += boss.getName() + " đã xuất hiện tại " + boss.map.nameMap + ",";
                    notice3 = true;
                }
            } else if (boss.level == 65 && !boss.isDead) {
                if (!notice4) {
                    infoBoss += boss.getName() + " đã xuất hiện tại " + boss.map.nameMap + ",";
                    notice4 = true;
                }
            } else if (boss.level == 75 && !boss.isDead) {
                if (!notice5) {
                    infoBoss += boss.getName() + " đã xuất hiện tại " + boss.map.nameMap;
                    notice5 = true;
                }
            }
        }
        if (notice1 || notice2 || notice3 || notice4 || notice5) {
            if (p.lvDetail.lv >= 30)
                p.sendMessage(MessageCreator.createServerNotifyYellow(infoBoss));
        }
        if (Map.mons_ruong_ma_quai != null && !Map.mons_ruong_ma_quai.isDead) {
            p.sendMessage(MessageCreator.createServerNotifyYellow("Rương ma quái đã xất hiện tại Trúc Lâm Tự"));
        }
        if (Map.isStartDauTruongTuDo()) {
            p.sendMessage(MessageCreator.createServerNotifyYellow("Đấu trường tự do đã mở"));
        }
        //////
        if (isGetfromDb) {
            if (toMap != null) {
                toMap.playerJoin(p, -1);
            } else // Offline map
            {
                Map offlineMap = RealController.mapList.get(-1);
                offlineMap.playerJoin(p, -1);
            }
        }
        p.sendInfoQuest();
//		System.out.println("CHUAN BI GUI ONMAP CHO "+p.charname+" >> "+p.mapID+" "+isGetfromDb);
        MessageCreator.createMapMessage(p);
        p.nearMons.removeAllElements();
        p.nearChars.removeAllElements();
        p.exit = false;
        p.isUyThac = false;
        //
        try {
            if (RealController.maquee.length() > 0) {
                m = MessageCreator.createServerNotifyYellow(RealController.maquee);
                session.sendMessage(m);
            }
            if (RealController.maquee2 != null && RealController.maquee2.length() > 0) {
                for (int i = 0; i < RealController.dayAlertMarquest2.length; i++) {
                    if (RealController.dayAlertMarquest2[i].indexOf(Char.getDayOpen(0)) > -1) {
                        m = MessageCreator.createServerNotifyYellow(RealController.maquee2);
                        session.sendMessage(m);
                        break;
                    }
                }
            }
            p.sendMessage(MessageCreator.createMsgLoginOK(p));
            MessageCreator.createMsgSkillInfo(p);

            p.sendMessage(SkillTemplate.createMSgSkillMonsterInfo());
        } catch (Exception e) {
            e.printStackTrace();
        }
        p.sendMessage(MessageCreator.createMsgChangeTypePk(p));
        p.startThread();
        p.isUyThac = false;
        if (isGetfromDb) {
            CharManager.instance.removeCharUyThac(p);
        }
//		p.sendInfoUyThac();

        try {
            session.sendMessage(MessageCreator.createCharInventoryMessage(p, "LoginHandler doSelectCharByServer 1"));
            Database.instance.saveLoginLogOut(p.getName(), "login_" + p.lvDetail.lv + "_exp=" + p.lvDetail.getExp() + "_xu=" + p.getxu() + "_L=" + p.getLuong() + ">LK=" + p.getLuongLock() + " > diemnnoel=" + p.pointNoel + " > diemcongduc= " + p.diemCongDuc);
//			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_MATERIAL));
//			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_ITEM_QUEST));
//			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_ITEM));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void doLoginByAdmin(String charname, Session session) {
        try {
            Char p = new Char(session);
            // kiem tra char co dang online ko, co thi save lai truoc khi login vao
            Char pcheck = CharManager.instance.getCharByCharName(charname);
            if (pcheck != null) {
                p.isAdminLogin = true;
                Database.instance.saveChar(pcheck, false);
            } else {
                pcheck = CharManager.instance.getCharByCharNameOut(charname);
                if (pcheck != null) {
                    p.isAdminLogin = true;
                    Database.instance.saveChar(pcheck, false);
                }
            }

            p = Database.instance.getChar(p, charname);
            session.username = "ngulongadmin" + p.userID;
            session.userID = p.userID;
            p.adLogin = true;
            doSelectCharByServer(session, p, true);
        } catch (Exception e) {
        }
    }

    public static void onLoginOK(Session s) {
		/*if(s.lgData.bRegion!=19&&s.lgData.bRegion!=0){// khong phai game kpah
			s.sendMessage(MessageCreator.createServerAlertMessage("Tài khoản của bạn hiện chưa thể tham gia trò chơi này.", ""));
			return ;
		}*/
        processLoginOk(s);
    }

    public static void onLoginFail(Session s) {
        try {
            s.sendMessage(MessageCreator.createServerAlertMessage("Máy chủ quá tải. Vui lòng quay lại sau.", ""));
        } catch (Exception e) {
        }
    }

    public static LoginHandler gI() {
        if (instance == null)
            instance = new LoginHandler();
        return instance;
    }

    public synchronized static int getIDPlayer() {
        return ID_PLAYER++;
    }

    public static int ID_PLAYER = 0;
}