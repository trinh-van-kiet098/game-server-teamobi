package real;

public class BossNew extends Monster {

	public BossNew() {
		// TODO Auto-generated constructor stub
	}

	public BossNew(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
	}

	public BossNew(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
	}
	@Override
	public boolean isBoss() {
		return true;
	}
}
