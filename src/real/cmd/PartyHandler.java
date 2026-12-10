package real.cmd;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;
import java.util.Hashtable;

import real.Actor;
import real.Char;
import real.CharManager;
import real.CharParty;
import real.MessageCreator;
import real.Party;

public class PartyHandler implements ICommandHandler {

	public static Hashtable<Integer, Party> ALL_PARTY_IN_GAME = new Hashtable<Integer, Party>();
	public static int ALL_ID_PARTY=0;
	public static final byte LIST_PARTY = 0;
	public static final byte INVITE_MEMBER = 1;
	public static final byte ACCEPT_MEMBER = 2;
	public static final byte KICK_MEMBER = 3;
	public static final byte DEL_PARTY = 4;
	public static final byte OUT_PARTY = 5;
	public PartyHandler() {
	}

	@Override
	public synchronized void process(Session session, Message message) throws IOException {
		byte type=message.dis.readByte();
		short idChar=-32001;
		try {
			idChar=message.dis.readShort();
		} catch (Exception e) {
		}
//		System.out.println(type+" >>> "+idChar+" THONG TIN PARTY");
		Party party=null;
		Char p=null;
		Char pMaster=CharManager.instance.getByUserID(session.userID);
		String name="";
		switch (type) {
		case LIST_PARTY:
			party=ALL_PARTY_IN_GAME.get(pMaster.idParty);
			if(party!=null){
				party.UpdateListParty(pMaster);
			}
			break;
		case INVITE_MEMBER:
			p=CharManager.instance.getByCharID(idChar);
			if(p==null){
				p = CharManager.instance.getByCharIDOut(idChar);
			}
			if(p==null){
				session.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy nhân vật bạn mời", ""));
				return;
			}
			if(p.map.isMapBanhang()||pMaster.map.isMapBanhang()){
				session.sendMessage(MessageCreator.createServerAlertMessage("Không thể mời ngươi chơi khi đang trong Khu mua bán", ""));
				return;
			}
			if(p.idParty>-1){// kiem tra xem co trong thanh vien hay chua
				Party pt=ALL_PARTY_IN_GAME.get(p.idParty);
				if(pt!=null&&pt.h_member.get(p.charDBID)!=null){		
					session.sendMessage(MessageCreator.createServerAlertMessage("Người chơi đã có nhóm", ""));
					return;
				}else{// 
					p.idParty=-1;
				}
			}
			if(p.map.isMapSinhTu() || p.map.mapId == 107){
				session.sendMessage(MessageCreator.createServerAlertMessage("Không thể mời người chơi trong Sinh tử lôi đài", ""));
				return;
			}
//			System.out.println("PARTY CUA NG MOI truoc: "+pMaster.idParty);
			if(pMaster.idParty==-1){
				party=incParty(pMaster);
				if(party!=null){
					pMaster.sendMessage(MessageCreator.createMainCharInfoMessage(pMaster));
					Message m=new Message(CMD_SERVER.PARTY);
					m.dos.writeByte(INVITE_MEMBER);
					m.dos.writeUTF(pMaster.getName());
					p.sendMessage(m);
//					System.out.println("PARTY CUA NG MOI: "+pMaster.idParty);
//					party.UpdateListParty();
				}else{
					session.sendMessage(MessageCreator.createServerAlertMessage("TAO PARTY THAT BAI", ""));
				}
			}else {
				party=ALL_PARTY_IN_GAME.get(pMaster.idParty);
				if(party!=null){
					Message m=new Message(CMD_SERVER.PARTY);
					m.dos.writeByte(INVITE_MEMBER);
					m.dos.writeUTF(pMaster.getName());
					p.sendMessage(m);
				}
//				else 
//					System.out.println(pMaster.charname+" khong moi dc vi chua co nhom "+p.charname);
			}
//			System.out.println(pMaster.charname+ " MOI PARTY: "+p.charname);
			break;
		case ACCEPT_MEMBER:
			name=message.dis.readUTF();
			p=CharManager.instance.getCharByCharName(name.toLowerCase());
			party=ALL_PARTY_IN_GAME.get(p.idParty);
			if(pMaster.idParty>-1)
				return;
			if(idChar==0){// ko dong y
				if(p!=null){
//					p.sendMessage(MessageCreator.createServerAlertMessage(pMaster.getName()+" không đồng ý tham gia nhóm", ""));
					p.sendMessage(MessageCreator.createMsgChat(p.id, pMaster.getName()+" không đồng ý tham gia nhóm", p.cat));
				}
				if(party!=null&&party.member.size()<=1){
					party.removeAllMember(0);
				}
			}else {
				if(party!=null){
					if(party.addMember(pMaster)){
						pMaster.idParty=p.idParty;
						pMaster.calculateAttrib(false);
						pMaster.sendMessage(MessageCreator.createMainCharInfoMessage(pMaster));
	//					party.UpdateListParty();
					//	Message m=MessageCreator.createCharInfo(pMaster, p);
						for(int i=0;i<party.member.size();i++){
							Char pp=(party.member.get(i));
							if(pp!=null&&pp.id!=pMaster.id){
								pp.calculateAttrib(false);
								pp.sendMessage(MessageCreator.createCharInfo(pMaster, pp));
							}
						}
						// gui cap nhat trang thai cua cac thanh vien khac cho pmaster
						for(int i=0;i<party.member.size();i++){
							Char pp=(party.member.get(i));
							if(pp!=null&&pp.id!=pMaster.id){
								pMaster.sendMessage(MessageCreator.createCharInfo(pp, pMaster));
							}
						}
	//					p.sendMessage(MessageCreator.createServerAlertMessage(pMaster.getName()+" đã tham gia nhóm", ""));
						p.sendMessage(MessageCreator.createMsgChat(p.id, pMaster.getName()+" đã tham gia nhóm", p.cat));
					}else {
						session.sendMessage(MessageCreator.createServerAlertMessage("Nhóm đã đủ thành viên", ""));
					}
				}else {
					session.sendMessage(MessageCreator.createMsgChat(pMaster.id,"Nhóm không tồn tại",Actor.CAT_PLAYER));
				}
			}
//			System.out.println("accept: "+pMaster.charname);
			break;
		case DEL_PARTY:
//			System.out.println("GIAI TAN NHOM ROI NE");
			party=ALL_PARTY_IN_GAME.get(pMaster.idParty);
			
			if(party!=null&&party.isKey(pMaster)){
				party.removeAllMember(1);
				
			}
			break;
		case OUT_PARTY:
//			System.out.println("GUI THONG BAO THOAT PARTY");
			party=ALL_PARTY_IN_GAME.get(pMaster.idParty);
			if(party!=null){
				if(party.isKey(pMaster)){
					party.removeAllMember(2);
				}else{
					party.removeMember(pMaster);
				}
				if(party.member.size()<=1){
					party.removeAllMember(3);
				}
			}
			break;
		case KICK_MEMBER:
			party=ALL_PARTY_IN_GAME.get(pMaster.idParty);
//			System.out.println("CHUAN BI XOA PARTY: "+party+" >> "+pMaster.idParty);
			if(party!=null){
//				if(party.isKey(pMaster)){
//					return;
//				}else{
//					System.out.println("XOA MEM PARTY tai vi tri "+idChar);
				party.removeMember(idChar);
//				}
				if(party.member.size()<=1){
					party.removeAllMember(4);
				}
			}
			break;
		default:
			break;
		}
		/*int size=RealController.intance.idGen.getSize(Actor.CAT_PARTY);
		Message m;
		if(session.idPrivateParty!=-1||size<=0){
			m=MessageCreator.createServerAlertMessage("Không thể tạo thêm party", "");
			session.sendMessage(m);
			m.cleanup();
			return;
		}
		int idP=RealController.intance.idGen.getID(Actor.CAT_PARTY, "tao party");
		session.idPrivateParty=idP;
		m=new Message(CMD_SERVER.PARTY);
		m.dos.writeShort(idP);
		session.sendMessage(m);
		m.cleanup();*/
	}
	public synchronized Party incParty(Char keyUser)
	{

		if(keyUser.idParty!=-1)
			return null;
		/*while(ALL_PARTY_IN_GAME.get(ALL_ID_PARTY)!=null){
			ALL_ID_PARTY++;
		}*/
		Party p = new Party(ALL_ID_PARTY,keyUser);
		keyUser.idParty = ALL_ID_PARTY;//key party cung co idparty la ALL_ID_PARTY;
		if(p.h_member.get(keyUser.charDBID)==null){
			CharParty c=new CharParty(keyUser);
			p.h_member.put(keyUser.charDBID, keyUser);
			p.member.add(keyUser);	
		}
//		p.addMember(keyUser);
//		p.member.add(0, keyUser.charDBID);//nguoi dau tien la key
		ALL_PARTY_IN_GAME.put(p.id, p);
		ALL_ID_PARTY=(ALL_ID_PARTY+1)%2000000000;
		return p;
	}
}
