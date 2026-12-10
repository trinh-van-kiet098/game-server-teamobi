package real;

import java.io.IOException;

import data.Database;
import data.NameOptionItem;

public class TieuXa extends normalBoss {
	public TieuXa(){
		super();
	}
	public TieuXa(Map mapLiveIn, MonsterTemplate template, int x, int y,int level,Char target){
		super(mapLiveIn,template, x, y,level);
		this.target = target;
		moveDelay = 100;
		this.level = (short) level;
		timeGet = System.currentTimeMillis() + 30*60000;
		owner = target.charname;
	}
	String owner = "";
	long timeGet = 0;
	@Override
	public void update() {
		if(System.currentTimeMillis() - timeGet > 0){
			bienmat();
		}
		EffectManager ef=null;
		if(isTrungDoc()){
			ef=hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if(ef!=null&&ef.checkTimeTrungdocBySecond()){
				try {
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p.isBot==-1&&!p.isCharBot()&&p.hp>0){
								xp = 1;
								Map.addXPForChar(p, xp, true);
							}
						} catch (Exception e) {
						}
					}
					
				} catch (Exception e) {
				}
				subHp(ef.damEff);
				if(hp<=0){
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p!=null&&p.mapID==map.mapId&&p.region==region)
						onDie(p, 0,this);
					else onDie(null, 0,this);
					all_char_poison.removeAllElements();
				}else{
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, "","mons 2",-1),region);
				}
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				subHp(ef.dam);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2",-1), region);
				}
			}
		}
		effectDiChuyenMatMau();
		updateEffect(this);
		if (isDead)
			return;
		if (target == null) {
			return;
		} else {
			if ((target.getSession() == null || (target.getSession() != null && target.getSession().exit))&&!target.isCharBot()) {
				target = null;
				return;
			}
			if (target!=null&&(target.map!=null&&target.map.mapId!= map.mapId||target.region!=region||target.hp<=0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));
				target = null;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 128 &&Map.abs(target.y - y) <= 128) {
				if (target.nearMons.contains(id)||isMonsterCapCha()&&target.hp>0) {
					move();
				}
			}
		}
	}
	public static final int MoveDistance = 16;
	@Override
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > MoveDistance){
					if (x < target.x) {
						xx = x + MoveDistance;
					} else {
						xx = x - MoveDistance;
					}
				}
				if (Math.abs(y - target.y) > MoveDistance){
					if (y < target.y)
						yy = y + MoveDistance;
					else
						yy = y - MoveDistance;
				}
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				}else{
					boolean mx0 = true, my0 = true;
					for (int i = 0; i < Map.abs(x - xx); i++) {
						if (!map.canMove(x > xx ? (x - i) : (this.x + i),y)) {
							mx0 = false;
							break;
						}
					}
					for (int i = 0; i < Map.abs(y - yy); i++) {
						if (!map.canMove(x, y > yy ? (this.y - i)
								: (this.y + i))) {
							my0 = false;
							break;
						}
					}
					if (!mx0 || !my0) {
						if (!my0 && mx0) {// x di dc, y ko
							for (int i = 0; i < Map.abs(this.y - yy); i++) {
								if (!map.canMove(xx, this.y > yy ? (this.y - i)
										: (this.y + i))) {
									x = xx;
									y += i;
									lastTimeMove = now;
									moved = true;
									return;
								}
							}
							
						} else if (!mx0 && my0) {
							for (int i = 0; i < Map.abs(this.x - xx); i++) {
								if (!map.canMove(this.x > xx ? (this.x - i)
										: (this.x + i), y)) {
									y = yy;
									x +=i;
									lastTimeMove = now;
									moved = true;
									return;
								}
							}
							for(int i=0;i<Map.abs(this.y - target.y);i++){
								for(int j=0;j<Map.abs(this.x-target.x);j++){
									int newx = target.x > x ? x + j : x - j;
									int newy = target.y > y ? y + i : y - i;
									if(!map.canMove(newx, newy)){
										x = newx;
										y = newy;
										lastTimeMove = now;
										moved = true;
										return;
									}else{
										x = newx;
										lastTimeMove = now;
										moved = true;
										return;
									}
								}
							}
							return;
						}
					}
				}
				lastTimeMove = now;
				moved = true;
			}
		}
	}
	@Override
	public void actorDie() {
		try {
			isDead = true;
			if (map != null)
				map.sendAllPlayerInRegion(MessageCreator.createMsgDieActor(this.id, cat), region);
			VanTieuThread.all_Tieuxa.remove(id);
		} catch (Exception e) {
		}
	
	}
	@Override
	public void bienmat() {
		if(!isDead){
			isDead=true;
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			removeAllEff();
			Database.instance.saveOrtherLog("", "tieu xa cua "+owner, "het thoi gian bien mat", "tieuxadie");
		}
		VanTieuThread.all_Tieuxa.remove(id);
		map.getRegion(region).resetIdgen();
	}
	@Override
	public boolean isTieuXa() {
		return true;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		super.onDie(actor, reason, killer);
		VanTieuThread.all_Tieuxa.remove(id);
	}
}
