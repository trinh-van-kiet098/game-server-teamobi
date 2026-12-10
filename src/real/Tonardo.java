package real;

import io.Message;
import data.NameOptionItem;
import data.Text;


public class Tonardo extends EffectManager{
	public Tonardo() {
		this.x = x;
		this.y = y;
	}
	int radian = 110;
	@Override
	public void update(LiveActor ac) {
		for(int i = 0 ; i < ac.map.getAllPlayerInRegion(ac.region).size();i++){
			Char c = ac.map.getAllPlayerInRegion(ac.region).get(i);
			if(!c.isHut() && !c.isCharBot())
				if(near(c, radian)){
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_LOCXOAY;
					eff.timeExist = timeExist;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = c.id;
					eff.x = c.x;
					eff.y = c.y;
					eff.cat = c.cat;
					eff.paintTop = 1;
					if(c.hEffectServer.get(EffectManager.EFF_LOCXOAY) == null){
						c.doAddEffect(eff, null,0);
						Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
								eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
						c.sendMessage(m1);
						c.sendToNearPlayer(m1);
					}
//					int newX = eff.x + Util5L.getRandomMinMax(-48, 48), newY = eff.y + Util5L.getRandomMinMax(-48, 48);
//					if(c.map.canMove(newX, newY)){
//						c.x  = newX;
//						c.y = newY;
//						c.sendMessage(c.writeActorPos(c, c));
//						c.sendToNearPlayer(c.writeActorPos(c, c));
//					}
					int hplost = c.hp/2;
					c.hp -= hplost;
					c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, -hplost, 0,NameOptionItem.COLOR_ITEM_YELLOW, Text.AMOR_PENETRATION, "monster attack",EffectManager.ID_TEXT_XUYEN_GIAP));
				}
		}
	}
	public boolean near(Actor p2,int distance) {
		if(p2==null)
			return false;
		return (Math.abs(x - p2.x) <= distance && Math.abs(y - p2.y) <= distance);
	}
}
