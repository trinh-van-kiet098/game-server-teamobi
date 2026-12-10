package real.cmd;

import io.Message;
import io.Session;

import java.io.IOException;

public class RequestTemplateInfo implements ICommandHandler {

	public RequestTemplateInfo() {
	}

	@Override
	public void process(Session session, Message message) throws IOException {
		byte type=message.dis.readByte();// 0-monster, 1-item
		int idTemplate=message.dis.readShort();
		/*if(type==0){
			Message msg=new Message(Client2ServerCommand.REQUEST_TEMPLATE);
			msg.dos.writeByte(type);
			msg.dos.writeShort(idTemplate);
			
			msg.dos.writeByte(MonsterTemplate.info[idTemplate].length);
			msg.dos.write(MonsterTemplate.info[idTemplate]);
			
			MonsterTemplate mt=Map.monsterTemplates.get(idTemplate);
			msg.dos.writeUTF(mt.name);
			msg.dos.writeByte(mt.he);
			msg.dos.writeInt(mt.maxhp);
			msg.dos.writeByte(mt.palate);
			msg.dos.writeByte(mt.spalate);
			
			session.sendMessage(msg);
		}*/
	}

}
