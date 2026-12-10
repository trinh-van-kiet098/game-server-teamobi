package io;

import java.io.IOException;


public interface ISessionHandler {

    public abstract void processMessage(Session conn, Message message) throws IOException;

    public abstract void onDisconnected(Session conn);

	void onDisconnectedFromLocalPlace(Session conn);
	public abstract boolean isHandlerLogin();
	

}
