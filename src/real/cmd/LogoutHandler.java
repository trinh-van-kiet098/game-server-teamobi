package real.cmd;

import io.Message;
import io.Session;

import java.io.IOException;

import real.Char;
import real.CharManager;

public class LogoutHandler implements ICommandHandler {

	@Override
	public void process(Session session, Message message) throws IOException {
		Char p = CharManager.instance.getByUserID(session.userID);
	}

}
