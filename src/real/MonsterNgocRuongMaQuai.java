package real;

import io.CMD_SERVER;
import io.Message;

public class MonsterNgocRuongMaQuai extends Monster {

	public MonsterNgocRuongMaQuai() {
		// TODO Auto-generated constructor stub
	}

	public MonsterNgocRuongMaQuai(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
		// TODO Auto-generated constructor stub
	}

	public MonsterNgocRuongMaQuai(Map mapLiveIn, MonsterTemplate template,
			int x, int y) {
		super(mapLiveIn, template, x, y);
	}
	@Override
	public void update() {
	}
	@Override
	public void move() {
	}
	@Override
	public int getTimeReborn() {
		return -1;
	}
	@Override
	public int getTimeLive() {
		return -1;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		try {
			Char p = null;
			if (actor != null)
				p = ((Char) actor);
			Message m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			map.sendAllPlayerInRegion(m, region);
		} catch (Exception e) {
		}
	}
}
