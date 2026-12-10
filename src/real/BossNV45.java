package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import data.Item;
import data.ItemTemplate;
import util.Util5L;

public class BossNV45 extends Boss {
	public BossNV45(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
		isBoss = true;
		attackDelay = Util5L.getRandomMinMax(2000, 4000);
		moveDelay = 1000;
		isJustSummon = true;
	}
	@Override
	public void update() {
		super.update();
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		removeAllEff();
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			map.getRegion(region).monstersTemp.add(id);
			Char.ALL_BOSS_QUEST_45.remove(idicon);
			return;
		}
		
		Char p = null;
		if (actor != null)
			p = ((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		try {
			Char.ALL_BOSS_QUEST_45.remove(idicon);
		} catch (Exception e) {
		}
		map.getRegion(region).monstersTemp.add(id);
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();
		}
		((Char) actor).checkFinishQuest(idTemplate, true, level,isNguoiRom(),isTinhAnh(),isThuLinh());
		isDead = true;
		hp = 0;
	}
	@Override
	public boolean isMonsterNV() {
		return true;
	}
}
