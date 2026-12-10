package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;

import real.cmd.ICommandHandler;

public class RequestGetanyImage implements ICommandHandler{

	@Override
	public void process(Session session, Message message) throws IOException {
		Message m= new Message(CMD_SERVER.GET_ANY_IMAGE);
		short idimg= message.dis.readShort();
		// TODO Auto-generated method stub
		
	}

}
