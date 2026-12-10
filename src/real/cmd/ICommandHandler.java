package real.cmd;

import java.io.IOException;

import io.Message;
import io.Session;

public interface ICommandHandler {
	public void process(Session session, Message message) throws IOException;
}
