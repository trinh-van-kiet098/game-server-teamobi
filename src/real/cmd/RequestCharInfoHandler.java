package real.cmd;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.DataInputStream;
import java.io.IOException;

import real.Actor;
import real.Char;
import real.CharManager;
import real.Map;
import real.MessageCreator;

public class RequestCharInfoHandler implements ICommandHandler {

	@Override
	public void process(Session session, Message message) throws IOException {
		short id = 0;
		Char ch = null;
		DataInputStream dis = message.dis;
		id = (short) dis.readUnsignedShort();
		ch = CharManager.instance.getByCharID(id);
		if(ch==null){
			ch = CharManager.instance.getByCharIDOut(id);
		}
		if (ch == null) {
			ch=CharManager.instance.getByCharIDOut(id);
			if(ch==null){
				if(id<-16000){
					ch=Map.ALL_CHAR_BOT.get(id);
				}else if(id < -8000)
					ch=Char.H_MONSTER_HO_TONG.get(id);
				else {
					ch = Char.H_CHAR_THU_VE.get(id);
				}
			}
			if(ch==null){
				
				return;
			}
		}
		if(session.userID==ch.id){// lay thong tin cua chinh minh
			return;
		}
		Message m = new Message(CMD_SERVER.CHAR_INFO);
		Char charGet=CharManager.instance.getByUserID(session.userID);
		if(charGet!=null){
			try {
				if(ch.id==charGet.id){// mainchar
					charGet.sendMessage(MessageCreator.createMainCharInfoMessage(charGet));
				}else
				if(charGet.map.equals(ch.map)&&charGet.region==ch.region){
					session.sendMessage(MessageCreator.createCharInfo(ch,charGet));
					if(ch.hp<=0&&ch.isBot==-1){
						session.sendMessage(MessageCreator.createMsgActorDie(ch.id, Actor.CAT_PLAYER));
					}
					ch.sendCharEff2Char(charGet);
					
				}else if(ch.isBot==-1){
					Message me = new Message(CMD_SERVER.PLAYER_OUT);
					try {
						me.dos.writeShort(ch.id);
					} catch (IOException e) {
					}
					session.sendMessage(me);
				}
				/*if(ch.posNPCInVilage!=null){
					Char p=CharManager.instance.getCharByCharName(session.charname);
					if(p!=null)
						session.sendMessage(MessageCreator.createCharInfoNpc(ch,p.inCountry,p.mapID));
					else {
						if(charGet.near(ch, charGet.rangeRemoveMonster[0])&&(charGet.map==ch.map||ch.isBot!=-1)){// cung map
						session.sendMessage(MessageCreator.createCharInfo(ch));
							MessageCreator.createMsgCharMonster(ch, charGet);
						}
					}
				}else{
					if(charGet.near(ch, charGet.rangeRemoveMonster[0])&&charGet.map==ch.map||ch.isBot!=-1){// cung map
						session.sendMessage(MessageCreator.createCharInfo(ch));
						MessageCreator.createMsgCharMonster(charGet, ch);
						ch.sendEffToChar(charGet);
					}
				}
				
				if(charGet.typeConfig<3&&charGet.near(ch, charGet.rangeRemoveMonster[0])&&charGet.map==ch.map||ch.isBot!=-1){// cung map
//					session.sendMessage(MessageCreator.createCharWearingMessage(ch,charGet));
					session.sendMessage(MessageCreator.createCharWearingCharInfo(ch,charGet));
				}*/
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		// session.sendMessage(ch.sendBuffToUser(ch));
	}

}
