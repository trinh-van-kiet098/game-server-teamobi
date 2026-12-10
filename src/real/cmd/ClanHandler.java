package real.cmd;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;
import java.util.Collection;
import java.util.Hashtable;

import data.Database;
import data.Text;
import real.Actor;
import real.Char;
import real.CharManager;
import real.Clan;
import real.ClanLevelDetail;
import real.LevelDetail;
import real.LiveActor;
import real.MessageCreator;

public class ClanHandler implements ICommandHandler {

//	public static Hashtable<Integer, Clan> ALL_CLAN_IN_GAME = new Hashtable<Integer, Clan>();
	public static int ALL_ID_PARTY=0;
	public static final byte INFO_CLAN = 0;
	public static final byte INVITE_MEMBER = 1;
	public static final byte ACCEPT_MEMBER = 2;
	public static final byte KICK_MEMBER = 3;
	public static final byte DEL_CLAN = 4;
	public static final byte OUT_CLAN = 5;
	public static final byte PROMOTE_MEMBER = 6;
	public static final byte DONATE_XU = 7;
	public static final byte DONATE_LUONG = 8;
	public static final byte PHAT_LUONG_CA_NHAN = 9;
	public static final byte PHAT_LUONG_CHUC_VU = 10;
	public static final byte CLAN_INFO_FOR_MEMBER = 11;
	public static final byte CLAN_INVENTORY = 12;
	public static final byte CLAN_SELECT_OPTION = 13;// chon chuc nang cho ban ban phim
	public static final byte CLAN_DONATE_ITEM = 14;
	
	public static final byte CLAN_SELECT_OPTION_CAM_UNG = 14;// chon chuc nang cho ban cam ung
	public static final byte CLAN_SELECT_OPTION_MEMBER = 15;// chon option khi click vao 1 thanh vien trong bang hoi
	public static final byte CLAN_REQUEST = -1;
	public static byte LEVEL_JOIN_CLAN=40;
	
	public ClanHandler() {
	}

	@Override
	public synchronized void process(Session session, Message message) throws IOException {
		byte type=message.dis.readByte();
		short idChar=-32001;
//		try {
//			idChar=message.dis.readShort();
//		} catch (Exception e) {
//		}
//		System.out.println("HANH DONG: "+type +" > "+session.isJ2ME());
		Clan clan=null;
		Char p=null;
		String name="";
		Char me=CharManager.instance.getByUserID(session.userID);
		switch (type) {
		case CLAN_REQUEST:
			if(!session.isJ2ME())
				me.doSendInfoClanTouch();
			else {
				String ar[]=me.getListMenuOptionClan();
				session.sendMessage(MessageCreator.createMsgMenu(ar, RequestNPCInfoHandler.NPC_CLAN_J2ME, 0, "", -1, new short[ar.length], 0));
			}
			break;
		case CLAN_SELECT_OPTION:// chon chuc nang cho ban java, hien tai la iphone ( chua sua )
			clan = Clan.ALL_CLAN.get(me.idClan);
			if(clan!=null){
				me.doSelectOptionClan(message.dis.readByte(),0,0);
			}
			break;
		case CLAN_SELECT_OPTION_CAM_UNG:// chon chuc nang cua may cam ung 
			clan = Clan.ALL_CLAN.get(me.idClan);
			if(clan!=null){
 				me.doSelectOptionClan(message.dis.readByte(),1,0);
//				me.doSelectOptionClan(message.dis.readByte());
			}
			break;
		case CLAN_SELECT_OPTION_MEMBER:// chon chuc nang trong list member
			clan = Clan.ALL_CLAN.get(me.idClan);
			if(clan!=null){
				try {
					String array[]=me.getListMenuMemberClan();
					try {
						me.sendMessage(MessageCreator.createMsgMenu(array, RequestNPCInfoHandler.NPC_SELECT_MEMBER_CLAN+message.dis.readByte(), 0, "", -1, new short[array.length],0));
						
					} catch (Exception e) {
						e.printStackTrace();
					}
//					me.doListMemberClan(me, message.dis.readByte(), message.dis.readByte());
					
				} catch (Exception e) {
					e.printStackTrace();
				}
				
			}
			break;
		case CLAN_INFO_FOR_MEMBER:
			clan = Clan.ALL_CLAN.get(me.idClan);
			if(clan == null){
				me.sendMessage(MessageCreator.createServerNotifyWhite("Bạn chưa có bang hội."));
				return;
			}
			me.sendMessage(MessageCreator.createMsgClanInfo(clan.listMember(),session));
			break;
		case INFO_CLAN: // xem thong tin clan
			idChar=message.dis.readShort();
			p=CharManager.instance.getByCharID(idChar);
			if(p==null){
				p = CharManager.instance.getByCharIDOut(idChar);
			}
			clan= Clan.ALL_CLAN.get(p.idClan);
			if(clan!=null){
				clan.CLAN_INFO(me);
			}else{
				session.sendMessage(MessageCreator.createServerAlertMessage("Người chơi không có bang.", ""));
			}
			break;
		case INVITE_MEMBER:
			idChar=message.dis.readShort();
			p=CharManager.instance.getByCharID(idChar);
			if(p==null){
				p = CharManager.instance.getByCharIDOut(idChar);
			}
			if(p==null){
				session.sendMessage(MessageCreator.createServerAlertMessage("Không tìm thấy nhân vật bạn mời", ""));
				return;
			}
			if(p.idClan>-1){
				session.sendMessage(MessageCreator.createServerAlertMessage("Người chơi đã có bang", ""));
				return;
			}
			if(p.isCharAo()){
				session.sendMessage(MessageCreator.createServerAlertMessage("Người chơi chưa xác thực tài khoản", ""));
				return;
			}
			if(p.lvDetail.lv<LEVEL_JOIN_CLAN){
				session.sendMessage(MessageCreator.createServerAlertMessage("Người chơi phải đạt cấp "+LEVEL_JOIN_CLAN+" mới có thể tham gia bang hội", ""));
				return;
			}
			if(p.timeJoinClan>0){
				long time=(p.timeJoinClan-System.currentTimeMillis())/60000;
				if(time>0){
					session.sendMessage(MessageCreator.createServerAlertMessage("Người chơi chỉ có thể tham gia bang hội khác sau "+time+" phút", ""));
					return;
				}
			}
			clan = Clan.ALL_CLAN.get(me.idClan);
			if (clan != null) {
				if (me.chucvu_clan < Clan.THANH_VIEN) {
//					System.out.println(Clan.memberPerLevel[clan.lvDetail.lv - 1]);
					if (clan.clan_member.size() >= Clan.memberPerLevel[clan.lvDetail.lv/10]) {
						me.sendMessage(MessageCreator.createServerAlertMessage(Text.CLAN_FULL_MEMBER, ""));
						return;
					}
					me.sendMessage(MessageCreator.createMainCharInfoMessage(me));
					Message m = new Message(CMD_SERVER.CLAN);
					m.dos.writeByte(INVITE_MEMBER);
					m.dos.writeUTF(me.getName());
					p.sendMessage(m);
//					System.err.println(me.getName() +" mời "+p.getName()+" vào bang");
				} else {
					session.sendMessage(
							MessageCreator.createServerAlertMessage("Bang chúng không thể mời người khác.", ""));
				}

			} else {
				session.sendMessage(
						MessageCreator.createServerAlertMessage("Bạn không có bang, không thể mời người khác.", ""));
			}
			break;
		case ACCEPT_MEMBER:
			idChar=message.dis.readShort();
			name=message.dis.readUTF();
			p=CharManager.instance.getCharByCharName(name.toLowerCase());
			if(p == null){
				me.sendMessage(MessageCreator.createServerNotifyWhite("Không tìm thấy người yêu cầu"));
				return;
			}
			clan = Clan.ALL_CLAN.get(p.idClan);
			if(clan == null){
				me.sendMessage(MessageCreator.createServerNotifyWhite("Không tìm thấy bang"));
				return;
			}
			if(me.idClan > -1){
				return;
			}
			if (clan.clan_member.size() >= Clan.memberPerLevel[clan.lvDetail.lv/10]) {
				me.sendMessage(MessageCreator.createServerAlertMessage(Text.CLAN_FULL_MEMBER, ""));
				return;
			}
			if(idChar == 0){// ko dong y
				p.sendMessage(MessageCreator.createMsgChat(p.id, me.getName()+" không đồng ý vào bang", p.cat));
//				System.out.println(me.getName()+" ko vào bang");
			}else if(idChar == 1) { // dong y
				clan.addMember(me);
				clan.sendMessage2OnlineMember(MessageCreator.createServerNotifyYellow(me.getName()+" vừa gia nhập bang."));
				me.sendMessage(MessageCreator.createMainCharInfoMessage(me));
				me.sendCharInfo2Near();
				me.sendMessage(MessageCreator.createServerAlertMessage("Chúc mừng bạn đã gia nhập bang "+clan.clan_name, ""));
				me.createClanQuest();
				me.sendInfoQuest();
//				System.out.println("vào bang thành công");
			}
			break;
		case KICK_MEMBER:
//			idChar=message.dis.readShort();
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan==null){
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			p = clan.clan_member.get(/*clan.memberDBID.get(name)*/idChar);
//			if(p == null){
//				// nguoi choi khong con trong bang 
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			if(me.chucvu_clan ==Clan.BANG_CHU/* && me.chucvu_clan >p.chucvu_clan*/){
//				clan.kickMember(p);
//				clan.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite(me.getName()+" vừa đuổi "+name +" ra khỏi bang."));
//				//cap nhat lai thong tin bang 
//			}else {
//				session.sendMessage(MessageCreator.createServerAlertMessage("Bang chúng không thể đuổi người khác.", ""));
//			}
			break;
		case OUT_CLAN:
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan==null){
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			if(me.chucvu_clan != Clan.BANG_CHU){
//				clan.kickMember(me);
//				clan.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite(me.getName()+" vừa khỏi bang."));
//			}else{
//				session.sendMessage(MessageCreator.createMsgPopUp(session.userID, MessageCreator.OK_CONFIRM_DISBAND_CLAN, "Bạn có chắc muốn giải tán bang?"));
//			}
			break;
		case DEL_CLAN:
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan==null){
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			if(me.chucvu_clan == Clan.BANG_CHU)
//				session.sendMessage(MessageCreator.createMsgPopUp(session.userID, MessageCreator.OK_CONFIRM_DISBAND_CLAN, "Bạn có chắc muốn giải tán bang?"));
			break;
	
//		case PROMOTE_MEMBER:
//			idChar=message.dis.readShort();
//			name=message.dis.readUTF(); 	
//			if(idChar > Clan.BANG_CHU)
//				return;
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan == null)
//				return;
//			short temp = 0;
//			p = clan.clan_member.get(/*clan.memberDBID.get(name)*/idChar);
//			if(p == null){
//				// nguoi choi khong con trong bang 
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			if(idChar >= me.chucvu_clan){
//				me.sendMessage(MessageCreator.createServerNotifyYellow("Bạn không đủ quyền hạn để bổ nhiệm."));
//				return;
//			}
//			Collection<Char> members = clan.clan_member.values();
//			    for(Char c : members)
//			    	// kiem tra co bang chu chua
//			    	if(c.chucvu_clan == Clan.PHO_BANG_CHU){
//			    		temp++;
//			    	}
//		    if(temp > 2){
//		    	me.sendMessage(MessageCreator.createServerAlertMessage("Tối đa số phó bang chủ", ""));
//		    	return;
//		    }
//			p.chucvu_clan = (byte)idChar;
//			Database.instance.save_Clan(clan);
//			Database.instance.saveChar(p, false);
//			String chucvu = "";
//			if(idChar == Clan.PHO_BANG_CHU)
//				chucvu = "phó bang chủ";
//			else if(idChar == Clan.TRUONG_LAO)
//				chucvu = "trưởng lão";
//			clan.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite(p.getName()+" vừa được bổ nhiệm làm "+chucvu));
//			break;
//		case DONATE_XU:
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan==null){
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			me.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.DONATE_CLAN_XU, 0,  new String[]{Text.DONATE_XU}, new int[]{MessageCreator.TYPE_NUMBER}, Text.DONATE_XU, Text.DONATE_XU, Text.DEC_DONATE));
//			break;
//		case DONATE_LUONG:
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan==null){
//				// cap nhat lai thong tin bang....
//				return;
//			}
//			me.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.DONATE_CLAN_LUONG, 0,  new String[]{Text.DONATE_LUONG}, new int[]{MessageCreator.TYPE_NUMBER}, Text.DONATE_LUONG, Text.DONATE_LUONG, Text.DEC_DONATE));
//			break;
//		case PHAT_LUONG_CA_NHAN:
//			idChar=message.dis.readShort();
//			name=message.dis.readUTF(); 
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan == null)
//				return;
//			if(clan.clan_xu <= 0){
//				me.sendMessage(MessageCreator.createServerNotifyWhite("Ngân quỹ bang trống."));
//				return;
//			}
//			if(me.chucvu_clan < Clan.PHO_BANG_CHU)
//				return;
//			p = CharManager.instance.getCharByCharDbID(/*clan.memberDBID.get(name)*/idChar);
//			if(p == null){
//				return;
//			}
//			if(p.chucvu_clan == Clan.BANG_CHU)
//				return;
//			clan.memberNhanLuong = /*clan.memberDBID.get(name)*/idChar;
//			me.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.PHAT_LUONG_CA_NHAN, 0,  new String[]{Text.PHAT_LUONG}, new int[]{MessageCreator.TYPE_NUMBER}, Text.PHAT_LUONG, Text.PHAT_LUONG, Text.DEC_PHAT_LUONG+" "+name));
//			break;
//		case PHAT_LUONG_CHUC_VU:
//			idChar=message.dis.readShort();
//			clan = Clan.ALL_CLAN.get(me.idClan);
//			if(clan == null)
//				return;
//			if(idChar >Clan.PHO_BANG_CHU || idChar < Clan.THANH_VIEN) // phat luong theo chuc vu
//				return;
//			if(clan.clan_xu  <= 0){
//				me.sendMessage(MessageCreator.createServerNotifyWhite("Ngân quỹ bang trống."));
//				return;
//			}
//			if(me.chucvu_clan < Clan.PHO_BANG_CHU)
//				return;
//			clan.Chucvu_NhanLuong = (byte)idChar;
//			String chucvu1 ="";
//			if(idChar == Clan.PHO_BANG_CHU)
//				chucvu1 = "phó bang chủ";
//			else if(idChar == Clan.TRUONG_LAO)
//				chucvu1 = "trưởng lão";
//			else if(idChar == Clan.THANH_VIEN)
//				chucvu1 = "thành viên";
//			me.sendMessage(MessageCreator.createMsgInputText(RequestNPCInfoHandler.PHAT_LUONG_CHUC_VU, 0,  new String[]{Text.PHAT_LUONG}, new int[]{MessageCreator.TYPE_NUMBER}, Text.PHAT_LUONG, Text.PHAT_LUONG, Text.DEC_PHAT_LUONG+" "+chucvu1));
//			break;
//		case CLAN_INVENTORY:
//			break;
		default:
			break;
		}

	}
	
}
