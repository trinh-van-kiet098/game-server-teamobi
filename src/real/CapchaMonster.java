package real;

import data.Capcha;
import data.ItemTemplate;
import data.NameOptionItem;

public class CapchaMonster extends Monster {
	Capcha capcha=null;
	public int charDbid=-1;
	public byte idClass=0; 
	public CapchaMonster() {
	}
	long timeWaitAttack;
	public CapchaMonster(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
	}

	public CapchaMonster(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
		timeWaitAttack=System.currentTimeMillis()+10000;
		
	}
	public void initCapcha(int zoom,String stskill){
		capcha=new Capcha(zoom,idClass,stskill);
		
	}
	public byte[] getByteImage() {
		if(capcha!=null)
			return capcha.getByteImage();
		return new byte[0];
	}
	public void reNewCapCha(int zoom,String stskill){
		capcha.reNewCapCha(zoom, idClass, stskill);
	}
	public int slCan=10,dam;
	@Override
	public void update() {
		move();
		target=CharManager.instance.getCharByCharDbID(charDbid);
		if(target==null){
			target=CharManager.instance.getCharByCharDbIDOut(charDbid);
		}
		if(target!=null)
		{
			//
				move();
				Char pp=(Char)target;
				if(System.currentTimeMillis()-timeWaitAttack>=0){
					if(pp.haveBuaDietMa()){
						pp.killGhost();
						pp.doUseItem(ItemTemplate.BUA_DIET_MA, 1,-1);
					}else
						if(pp.hp>0)
						attack(getskillActtack());
				}
			} else {
				move();
			}
			// }
//		}
	}
	@Override
	public void move() {
		long now = System.currentTimeMillis();
		moved = false;
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 24)
					if (x > target.x) {
						xx = target.x + 12;
					} else {
						xx = target.x - 12;
					}
				if (Math.abs(y - target.y) > 24)
					if (y > target.y)
						yy = target.y + 12;
					else
						yy = target.y - 12;
				x = xx;
				y = yy;
			}
			lastTimeMove = now;
			moved = true;
		}
	}
	@Override
	public void attack(byte idskill) {
		super.attack(idskill);
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		slCan++;
		if(slCan%10==0){
			slCan=10;
			dam+=(dam*3/100);// 1 lan can se tang them 3% dam
		}
		return dam;
	}
	@Override
	public boolean isMonsterCapCha() {
		return true;
	}
	public int getTimeReborn() {
		return -1;
	}
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
//		if(isDead)
//			return;
		isDead=true;
		try {
			actor.sendMessage(MessageCreator.createMsgActorDie(id, CAT_MONSTER));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
