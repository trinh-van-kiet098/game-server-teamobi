package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;

import real.cmd.ICommandHandler;
import real.cmd.LoginHandler;
import server.TeamServer;
import data.Database;
import data.Logdata;

public class AdminHandler implements ICommandHandler {

	public static boolean isStopServer=false;
	public static boolean isWaitStopServer=false;
	@Override
	public void process(Session session, Message message) throws IOException {
		try{
		String st = processAdminCommand(message.dis.readUTF());
		Message m = new Message(CMD_SERVER.ADMIN_COMMAND);
		m.dos.writeUTF(st);
		session.sendMessage(m);
		m.cleanup();
		}catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void adminRequest(String info,boolean shutdown){
		if(shutdown){
			try {
				notifyAll();
			} catch (Exception e) {
			}
			System.out.println("CHUAN BI THOAT");
			isStopServer=true;
			System.out.println("update clandata");
			RealController.intance.saveAllChar(true);
			Database.instance.updateTimeX2ExpLatHinh();
			isWaitStopServer=true;
			Clan.saveALlClan();
			System.out.println("save vantieu");
			Char.saveAllMonsterVanTieu();
			System.out.println("SAVE CHARSELL");
			Database.instance.saveAllLog(Logdata.query);
//			UserLogger.flushAllToFile();
			try {
				Database.instance.updateManhLucBaoThaDenEventTrungThu(EventTrungThu.SO_LUONG_THA_DEN_YEU_CAU+":"+EventTrungThu.SO_NHAN_CON_LAI+":"+EventTrungThu.TONG_MANH_LUC_BAO_NHAN+":"+EventTrungThu.totalThaDen);
				
			} catch (Exception e) {
				// TODO: handle exception
			}
			System.out.println("save topLienTram");
			TeamServer.running=false;
			System.out.println("CHUAN BI THOAT4");
			System.out.println("THOAT");
			try {
				Database.connPool.freeAll();
			} catch (Exception e) {
			}
			TeamServer.closeSocketListen();
			System.exit(0);
		}else if(info.startsWith("setinfo")){
			try {
				RealController.maquee = info.substring(8);
				if (RealController.maquee.length() > 0) {
					Message m = MessageCreator.createServerNotifyYellow(RealController.maquee);
					for (int i = 0; i < CharManager.instance.vChars.size(); i++)
						CharManager.instance.vChars.elementAt(i).sendMessage(m);
					m.cleanup();
				}
			} catch (Exception e) {
			}
		}
	}
	public void stopServer(){
		try {
			notifyAll();
		} catch (Exception e) {
		}
		System.out.println("CHUAN BI THOAT");
		isStopServer=true;
		System.out.println("CHUAN BI THOAT1");
		System.out.println("CHUAN BI THOAT2");
		RealController.intance.saveAllChar(true);
		Database.instance.updateTimeX2ExpLatHinh();
		isWaitStopServer=true;
		System.out.println("SAVE CHARSELL");
		Clan.saveALlClan();
		System.out.println("save vantieu");
		Char.saveAllMonsterVanTieu();
		Database.instance.saveAllLog(Logdata.query);
		RealController.savingChar=false;
		System.out.println("CHUAN BI THOAT3");
//		Database.instance.saveAllLogActive(TeamServer.lastDay, nuser);
		try {
			Database.instance.updateManhLucBaoThaDenEventTrungThu(EventTrungThu.SO_LUONG_THA_DEN_YEU_CAU+":"+EventTrungThu.SO_NHAN_CON_LAI+":"+EventTrungThu.TONG_MANH_LUC_BAO_NHAN+":"+EventTrungThu.totalThaDen);
			
		} catch (Exception e) {
			// TODO: handle exception
		}
		System.out.println("CHUAN BI THOAT4");
		System.out.println("THOAT");
		TeamServer.running=false;
//		Database.connPool.freeAll();
		try {
			Database.connPool.freeAll();
		} catch (Exception e) {
		}
		try {
			notifyAll();
		} catch (Exception e) {
		}
//		System.exit(0);
	}
	private String processAdminCommand(String st) throws IOException {
		System.out.println("NOI DUNG adminhandler nhan dc : >>"+st);
		if (st.startsWith("sdownsv")) {
			try {
				notifyAll();
			} catch (Exception e) {
			}
			System.out.println("CHUAN BI THOAT");
			isStopServer=true;
			System.out.println("CHUAN BI THOAT1");
			RealController.intance.saveAllChar(true);
			Database.instance.updateTimeX2ExpLatHinh();
			Clan.saveALlClan();
			System.out.println("save vantieu");
			Char.saveAllMonsterVanTieu();
			// save danh sach cac char dang di pho ban de tra lai tien
			Database.instance.saveAllLog(Logdata.query);
			
			try {
				Database.instance.updateManhLucBaoThaDenEventTrungThu(EventTrungThu.SO_LUONG_THA_DEN_YEU_CAU+":"+EventTrungThu.SO_NHAN_CON_LAI+":"+EventTrungThu.TONG_MANH_LUC_BAO_NHAN+":"+EventTrungThu.totalThaDen);
				
			} catch (Exception e) {
				// TODO: handle exception
			}
			RealController.savingChar=false;
			System.out.println("CHUAN BI THOAT3");
			System.out.println("save topLienTram");
			TeamServer.running=false;
			System.out.println("CHUAN BI THOAT4");
			System.out.println("THOAT");
			
//			Database.connPool.freeAll();
			isStopServer=false;
			try {
				Database.connPool.freeAll();
			} catch (Exception e) {
			}
			TeamServer.closeSocketListen();
			System.exit(0);
			notifyAll();
			return "done.";
		}
		else if (st.startsWith("setinfo")) {
			RealController.maquee = st.substring(8);
			if (RealController.maquee.length() > 0) {
				Message m = MessageCreator.createServerNotifyYellow(RealController.maquee);
				for (int i = 0; i < CharManager.instance.vChars.size(); i++)
					CharManager.instance.vChars.elementAt(i).sendMessage(m);
//					CharManager.instance.vChars.elementAt(i).session.sendMessage(m);
				m.cleanup();
			}
			return "done.";
		}else if(st.startsWith("stoplogin")){
			LoginHandler.stopLogin=true;
			return "done2";
		}
		else if(st.startsWith("onlogin")){
			LoginHandler.stopLogin=false;
			return "done2";
		}
		return "unknown command.";
	}

}
