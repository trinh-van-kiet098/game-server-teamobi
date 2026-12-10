package real;

public class Position {
	public byte x,y;
	public short idMapOut;
	public int idMonsTemplate;
	public Position(int x,int y) {
		this.x=(byte)x;
		this.y=(byte)y;
	}
	public Position(int x,int y,int mapIDOut) {
		this.x=(byte)x;
		this.y=(byte)y;
		this.idMapOut=(short)mapIDOut;
	}

}
