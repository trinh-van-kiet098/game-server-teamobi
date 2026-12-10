package real.cmd;

import io.Message;
import io.Session;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.Vector;

import real.Actor;
import real.AdminHandler;
import real.Char;
import real.CharManager;
import real.Map;
import real.MessageCreator;
import real.RealController;
import server.TeamServer;
import data.Database;
import data.Item;
import data.Text;

public class SelectCharHandler implements ICommandHandler {
	static byte imgSkill[][];
	public static void loadImgSkill(){
//	static{
		if(imgSkill==null){
			imgSkill=new byte[5][];
			for(int i=0;i<5;i++){
				try {
					FileInputStream fis = new FileInputStream("map/sk"+i+".png");
					DataInputStream dis = new DataInputStream(fis);
					imgSkill[i]=new byte[dis.available()];
					int byteRead=0;
					while(byteRead!=-1&&byteRead<imgSkill[i].length){
						int len= dis.read(imgSkill[i], byteRead, imgSkill[i].length - byteRead);
						if(len>0)
							byteRead+=len;
						if(len==-1)
							break;
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					try {
						dis.close();
					} catch (Exception e) {
					}
//					System.out.println(imgSkill[i].length+" CHIEU DAI "+i);
				} catch (Exception e) {
				}
				
			}
//			for(int i=0;i<117;i++){
//				idIconClan.add(new Integer(i));
//			}
//			Vector<Integer>idCLan=Database.instance.getIDClanUsed();
//			for(int i=0;i<idCLan.size();i++){
//				idIconClan.remove(new Integer(idCLan.get(i)));
//			}
		}
	}
	@Override
	public void process(Session session, Message message) throws IOException {
		/*if(AdminHandler.isStopServer){
			return;
		}
		Char p = null;
		DataInputStream dis = message.dis;
		int type =0;// dis.readByte();
		int charDBID = dis.readInt();
		if(session.userID==-1){
			session.disconnect(20);
			return;
		}

		// List<Item> items = Database.instance.getItemList(charDBID);
		Char p1 = CharManager.instance.getByUserID(session.userID);
		if (p1 != null) {
			if(p1.getSession()!=null){
				p1.getSession().disconnect(10);
			}
			else{
				CharManager.instance.kickPlayer(p1);
			}
			session.disconnect(11);
			return;
			
		}

		p = new Char(session);
		Vector<Item>charItem=null;
		Vector<Date> lastLog=new Vector<Date>();
		charItem=Database.instance.getChar(p, charDBID,lastLog);
		if(type==1&&p.using==0){// khong the chon char dang trong tinh trang bi xoa
			session.sendMessage(MessageCreator.createServerAlertMessage(Text.SELCHAR_DEL_WAIT[TeamServer.language], ""));
			return;
		}
		if(type==2){// del nhan vat
			if(p.using==1){
				session.sendMessage(MessageCreator.createServerAlertMessage(Text.SELCHAR_DEL_WAR, ""));
				Database.instance.updateDelChar(charDBID, 0);
				session.sendMessage(MessageCreator.createCharListMessage(session.userID,p.getSession(),false));
			}
			return;
		}
		if(type==3){// khoi phuc
			if(p.using==0){// dang trong tinh trang xoa
				session.sendMessage(MessageCreator.createServerAlertMessage(Text.SELCHAR_CHAR_RES, ""));
				Database.instance.updateDelChar(charDBID, 1);
				session.sendMessage(MessageCreator.createCharListMessage(session.userID,p.getSession(),false));
			}
			return;
		}
		p.userID = session.userID;
		
		if(session.userID==2){
			try {
				p.initInfoFromDB(lastLog,false);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}else p.initInfoFromDB(lastLog,false);
		session.charname=p.charname;
		p.version=session.version;
		p1= CharManager.instance.getCharByCharName(p.charname);
		if (p1 != null) {
			if(p1.getSession()!=null){
				p1.getSession().disconnect(9);
			}
			else{
				CharManager.instance.kickPlayer(p1);
			}
			session.disconnect(12);
			return;
		}
	
//		if(p.getSession().bigProvider.equals("1")&&p.getSession().privateProvider.equals("1"))// vtc thi lam
//			TeamServer.addQueue(p.getSession().username+"/login/login/"+p.charname);
//		
//		try {
//			Database.instance.saveLoginLogOut(p.charname, "login_"+p.lastLV+"_"+p.lvDetail.getExp()+"_"+p.xu+"_"+p.luong);
//			Database.instance.saveLogActiveUser(p.charname+"_login",p.lvDetail.lv+" "+"_"+p.xu+"_"+p.luong);
//		} catch (Exception e) {
//		}
		/////
//		p.setTimeOutBuff();
		p.id = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
		try {
			p.calculateAttrib();
		} catch (Exception e) {
		}
			
		if(!CharManager.instance.put(p)){
			Char pp=CharManager.instance.getByUserID(p.charDBID);
			if(pp!=null){
				if(pp.getSession()!=null){
					pp.getSession().disconnect(13);
				}
				else {
					CharManager.instance.kickPlayer(pp);
				}
			}
			CharManager.instance.remove(p);
			session.disconnect(14);
			return;
		}
		
		Message m = MessageCreator.createMainCharInfoMessage(p);
		try {
			session.sendMessage(m);
			m.cleanup();
		} catch (Exception e) {
		}
		session.sendMessage(MessageCreator.createCharWearingMessage(p));
		try {
			m = MessageCreator.createCharInventoryMessage(p);
			session.sendMessage(m);
			m.cleanup();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		Map toMap = RealController.mapList.get(p.mapID);

		//////
		if (toMap != null) {
			toMap.playerJoin(p,-1);
		} else // Offline map
		{
			Map offlineMap = RealController.mapList.get(-1);
			offlineMap.playerJoin(p,-1);
		}

		p.sendInfoQuest();
		MessageCreator.createMapMessage(p,-1);

		//
		try {
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_POTION));
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_MATERIAL));
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_ITEM_QUEST));
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_ITEM));
//			session.sendMessage(MessageCreator.createMsgUpdateSizeBagMessage(p,3));
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			if (RealController.maquee.length() > 0) {
				m = MessageCreator.createServerInfoMessage();
				session.sendMessage(m);
			}
			p.sendMessage(MessageCreator.createMsgLoginOK(p));
			MessageCreator.createMsgSkillInfo(p);
			
			p.sendMessage(SkillTemplate.createMSgSkillMonsterInfo());
		} catch (Exception e) {
			// TODO: handle exception
		}*/
		
	/*	p.sendMessage(MessageCreator.createMsgUpdateXPX2((p.X2Xp>0?(byte)1:(byte)0),p.X2Xp));
		
		Clan clan = Clan.ALL_CLAN_GAME.get(p.idClan);
		if(clan==null){
			p.idClan=-1;
			p.levelInCLan =-1;
			p.removeClanQuest();
		}else if(clan!=null){		
			clan.sendAllNotifyForChar(p);
		}
		if(p.logOff!=null&&!p.logOff.equals("")){
			p.sendMessage(MessageCreator.doServerChatClient(" "+p.logOff,Text.TIN_DEN));
			p.logOff = "";
		}
		if(p.lvDetail.lv<=2)
			p.hp=p.maxhp;
		p.initCapcharBoss();*/
		/*try {
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_POTION));
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_MATERIAL));
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_ITEM_QUEST));
			session.sendMessage(MessageCreator.createCharInventoryMessage(p,Item.CAT_ITEM));

		} catch (Exception e) {
			//e.printStackTrace();
		}*/

		//p.sendMessage(MessageCreator.createServerNotify("Thông báo mặc địnhThông báo mặc định Thông báo mặc định Thông báo mặc định Thông báo mặc định Thông báo mặc định Thông báo mặc định"));
	/*	try {
			Database.instance.saveLoginLogOut(p.charname, "login_"+p.lastLV+"_"+p.lvDetail.getExp()+"_"+p.xu+"_"+p.luong);
			Database.instance.saveLogActiveUser(p.charname+"_login",p.lvDetail.lv+" "+"_"+p.xu+"_"+p.luong);
			
			
			p.saveLogItem();
			p.saveLogPoiTionEvent();
			p.savePotion();
			p.saveMaterial();
		} catch (Exception e) {
			e.printStackTrace();
		}
		doNotifications(p);*/
		//p.sendMessage(MessageCreator.createServerNotify("Thời gian chiếm Mỏ tài nguyên sẽ bắt đầu vào 20h và 8h, kết thúc sau một giờ, mọi chi tiết vui lòng vào forum http://hiepsionline.com"));
	//	message.cleanup();
	}
}
