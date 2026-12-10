package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.DataInputStream;
import java.io.IOException;

import real.cmd.ICommandHandler;
import real.cmd.LoginHandler;
import data.BadWord;
import data.Net;
import data.Text;

public class RequestRegisterHandler implements ICommandHandler {

	
	public void process(Session session, Message message) throws IOException {
		
		if(AdminHandler.isStopServer){
			session.sendMessage(MessageCreator.createServerAlertMessage(Text.SERVER_RENEW, ""));
			return;
		}   
		/*if(AdminHandler.isBaoTri){
			Message m = new Message(CMD_SERVER.REQUEST_REGISTER);
			m.dos.writeBoolean(false);
			m.dos.writeUTF(Text.SERVER_RENEW);
			session.sendMessage(m);
			m.cleanup();
			return;
		}*/
		Message m;
		String uname;
		String uPass;
		String error="";
		boolean ok = true;
		DataInputStream dis = message.dis;
		uname = dis.readUTF().toLowerCase().trim();// phone_email
		uPass = dis.readUTF();// upass
		int isPhone=0;//0-email, 1 phone
		try {
			long check = Long.parseLong(uname);
			isPhone = 1;
			if (uname.length() < 8 || uname.length() > 12||!checkInfoLogin(uname)) {
				error = Text.REGIST_ERR_PHONE;
				ok=false;
			}
		} catch (Exception e) {
			// là email
			if (uname.indexOf("@") == -1
					|| uname.indexOf(".") == -1||!checkInfoLogin(uname)) {
				error = Text.REGIST_ERR_EMAIL;
				ok = false;
			}
		}
		if (uPass.length() < 4) {
			error = Text.REGIST_ERR_PASS;
			ok = false;
		}
		if(uname.startsWith("knightautochoingay")||uname.startsWith(LoginHandler.userAuto)){
			error = Text.REGIST_ERR_EMAIL;
			ok = false;
		}
		m = new Message(CMD_SERVER.REQUEST_REGISTER);
		if (!ok) {
			m.dos.writeBoolean(false);
			m.dos.writeUTF(error);
			session.sendMessage(m);
			m.cleanup();
			return;
		}
		boolean canReg=false;
		/*if(TeamServer.server==1){
			canReg=Database.instance.addNewAcount(uname, uPass, isPhone);
		}else {*/
		String result="0";
		try {
			result = Net.regNewAccountNewServer(uname, uPass);
			canReg = Integer.parseInt(Map.getNumberFromString(result))==1;
			
		} catch (Exception e) {
//			e.printStackTrace();
			System.out.print("er:"+result);
		}
//		}
		if (canReg) {
			m.dos.writeBoolean(true);
			m.dos.writeUTF(Text.REGIST_CHUC_MUNG + " "+uname+" "+ Text.REGIST_VOIMATKHAU +" "+uPass+". " + Text.REGIST_BAO_MAT);
			session.sendMessage(m);
//			m.cleanup();
		} else {
			m.dos.writeBoolean(false);
			m.dos.writeUTF(Text.REGIST_ERR_PHONE_NUMBER);
			session.sendMessage(m);
			m.cleanup();
		}
	}
	public static boolean checkInfoLogin(String userName) {
		String nick = userName.trim().toLowerCase();
		if(nick.startsWith("ngulongautochoingay")||nick.startsWith(LoginHandler.userAuto)||nick.equals("")){
			return false;
		} else {
			for (int i = 0; i < nick.length(); i++) {
				char ch = nick.charAt(i);
				if ((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'z'||ch =='@'||ch =='_'||ch =='.')
						|| (ch >= 'A' && ch <= 'Z')) {
				} else {
					return false;
				}
			}
		}
		
		return true;
	}
	public static boolean checkInfoAcount(String username){
		String nick = username.trim().toLowerCase();
//		String nick = userName.trim().toLowerCase();
		if(nick.startsWith("ngulongautochoingay")||nick.startsWith(LoginHandler.userAuto)||nick.equals("")){
			return false;
		} else {
			for (int i = 0; i < nick.length(); i++) {
				char ch = nick.charAt(i);
				if ((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'z')) {
				} else {
					return false;
				}
			}
		}
		return true;
	}
}
