package real;

import data.Database;

public class TimeCountDown {
	public static short TIME_x2=0;
	public byte cat=-1,color=0,lock=0;
	public short id=0,idItemTemplate=-1;
	public String info="";
	public long time=0;
	public LiveActor actor=null;
	public TimeCountDown(String info,int cat,int id,long time) {
		this.info=info;
		this.cat=(byte)cat;
		this.time=time;
		this.id=(short)id;
	}
	public boolean isTimeOver(LiveActor p){
		if(time>0&&System.currentTimeMillis()-time>=0){
			if(actor!=null && actor.isMonsterCatcher()){
				if(actor.isRuongVanTieu()){
					if(!actor.isDead)
						Database.instance.saveOrtherLog("", p.getName(), "nhan dc ruong van tieu", "ruongvantieu");
					else return false;
				}else
					Database.instance.saveOrtherLog("", p.getName(), "thu phuc xong pet", "batpet");
			}
			if(actor!=null){
				if(!actor.isRuongVanTieu())
					actor.onDie(p, 10,null);
				else {
					synchronized (actor) {
						MonsterCatcher a=(MonsterCatcher)actor;
						if(a.totalruong>0){
							a.totalruong--;
							if(a.totalruong<=0){
								actor.onDie(p, 10,null);
							}
						}else{
							return false;
						}
						
					}
				}
			}
			return true;
		}else if(actor!=null&&actor.isDead){
			return false;
		}
		return false;
	}
	public boolean isTimeOut(){
		return (time>0&&System.currentTimeMillis()-time>=0);
	}
	public boolean isCatchingPet(){
		if(actor!=null && actor.isMonsterCatcher()){
			return true;
		}
		return false;
	}
}
