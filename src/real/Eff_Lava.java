package real;

import io.Message;
import data.NameOptionItem;
import data.Text;

public class Eff_Lava extends EffectManager{
	public Eff_Lava(){
	}
	@Override
	public void update(LiveActor ac) {
		for(int i = 0 ; i < ac.map.getAllPlayerInRegion(ac.region).size();i++){
			Char c = ac.map.getAllPlayerInRegion(ac.region).get(i);
			if(c.id!=ac.id){
				if(ac.canFight(c)&&near(c, 60)){
					if(c.canTakeDameLava()){
						int hplost = c.getMaxHp()/20;
						c.hp -= hplost;
						if(c.hp <= 0)
							c.onDie(ac, 0, ac);
						else{
							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, -hplost, 0,NameOptionItem.COLOR_ITEM_OGRANGE,"", "lava eff",-1));
							c.sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(c, -hplost, 0,NameOptionItem.COLOR_ITEM_OGRANGE,"", "lava",-1));
						}
					
					}
				}
			}
		}
	}
	public boolean near(Actor p2,int distance) {
		if(p2==null)
			return false;
		return (Math.abs(x*Map.size - p2.x) <= distance && Math.abs(y*Map.size - p2.y) <= distance);
	}
}
