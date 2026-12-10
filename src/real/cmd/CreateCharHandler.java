package real.cmd;

import io.Message;
import io.Session;

import java.io.DataInputStream;
import java.io.IOException;

import real.MessageCreator;
import server.TeamServer;
import data.Database;
import data.Text;

public class CreateCharHandler implements ICommandHandler {
	// 0- kim- trúc lâm viện
	// 1- thuỷ-thuỷ liên viện
	// 2- hoả- hoả long bang
	// 3- thổ- vô cực đạo
	// 4- mộc - ma chu cốc
	public static int IDPART_BASIC[][]={
		
	// head, bodu,leg,weapon
		{33,71,73,22},// 0 kim 
		{51,267,268,58},// 1 hoa
		{34,209,210,14},//2 thuy
		{60,277,278,12},//3 tho 
		{52,229,230,68},//4 moc
	};
	public static byte GENDER[]={0,0,1,0,1};
	public static String NAME_GENDER[]={"Nam","Nữ",""};
	@Override
	public void process(Session session, Message message) throws IOException {
		DataInputStream dis = message.dis;
		int classID = dis.readByte();
		int headStyle =IDPART_BASIC[classID][0];
		int gender = GENDER[classID];
		String charName = "player"+getIDPlayer();
		try {
			gender = dis.readByte();
//			nation=dis.readByte();
		} catch (Exception e) {
		}
		if(session.userID==-1||session.username.equals("")){
			return;
		}
		if(charName.equals("diss mẹ")||charName.equals("diss me")||charName.equals("nguyenaiquoc")||charName.equals("hochiminh")){
			session.sendMessage(MessageCreator.createServerAlertMessage("Tên nhân vật không hơp lệ", ""));
			return;
		}
		int chID = Database.instance.addChar(session, charName,
				headStyle, classID, gender);
		if (chID == -1) {
			session.sendMessage(MessageCreator.createServerAlertMessage(
					Text.INCORRECT_CHAR_NAME[TeamServer.language], ""));
		} else {
//			Message m = MessageCreator.createCharListMessage(session.userID,session);
//			session.sendMessage(m);
//			m.cleanup();
		}
	}
	public static boolean checkInfo(String userName) {
		String nick = userName;
		if (nick.equals("")) {
			return false;
		} else {
			if (nick.length() < 4||nick.length()>15) {
				return false;
			} else {
				for (int i = 0; i < nick.length(); i++) {
					char ch = nick.charAt(i);
					if ((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'z')
							|| (ch >= 'A' && ch <= 'Z')) {

					} else {
						return false;
					}
				}
			}
		}
		return true;
	}
	public static boolean checkInfoLogin(String userName) {
		String nick = userName;
		if (nick.equals("")) {
			return false;
		} else {
			for (int i = 0; i < nick.length(); i++) {
				char ch = nick.charAt(i);
				if ((ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'z')
						|| (ch >= 'A' && ch <= 'Z')) {

				} else {
					return false;
				}
			}
		}
		return true;
	}
	public synchronized static int getIDPlayer(){
		return ID_PLAYER++;
	}
	public static int ID_PLAYER=0;

}
