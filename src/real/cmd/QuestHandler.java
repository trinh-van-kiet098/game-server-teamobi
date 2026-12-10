package real.cmd;

import io.Message;
import io.Session;

import java.io.IOException;

import real.Char;
import real.CharManager;

public class QuestHandler implements ICommandHandler {

	public QuestHandler() {
	}
	@Override
	public void process(Session session, Message message) throws IOException {
		byte rcv_finish=message.dis.readByte();
		short idQuest=message.dis.readShort();
		Char p=CharManager.instance.getByUserID(session.userID);
		if(p!=null){
			p.OnQuest(rcv_finish, idQuest,message.dis.readByte());// truoc mat la main_quest
		}
	}

}
