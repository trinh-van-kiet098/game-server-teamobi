package real;

import io.Message;

public class PlayerMessage {
	/**
	 * 
	 */
	public PlayerMessage(Char player, Message message) {
		this.player = player;
		this.message = message;
	}
	public Char player;
	public Message message;
}
