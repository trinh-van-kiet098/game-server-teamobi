package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Collection;
import java.util.Vector;

public class RegionHaiQua extends Region {
	public RegionHaiQua(Map m,int id){
		super(m,id);
		start(90);
	}
//	Vector<LiveActor> extra_monster = new Vector<LiveActor>();
	short idThuYeu = 0;
	byte total_qua_vang = 0;
	byte total_qua_tim = 0;
	byte total_qua_cam = 0;
	public static final byte QUA_VANG = 0;
	public static final byte QUA_TIM = 1;
	public static final byte QUA_CAM = 2;
	public static final int ID_THU_YEU = 162;
	public static final int ID_CAY_VANG = 164;
	public static final int ID_CAY_TIM = 165;
	public static final int ID_CAY_CAM = 163;
	
	public long reverseTime2ChangeToLang = 0;
	
	@Override
	public boolean isFull() {
		return players.size() < MapHaiQua.MAX_PLAYER;
	}
	@Override
	public void update() {
		if (AdminHandler.isStopServer)
			return;
		if (players.size() > 0) {
			Collection<LiveActor> listmonster = monsters.values();
			for (LiveActor mt : listmonster) {
				try {
						mt.update();
					if (players.size() > 0) {
						if (!mt.isDead || mt.isMineMonter()) {
							Vector<LiveActor> resetMove = new Vector<LiveActor>();
							Vector<LiveActor> target=new Vector<LiveActor>();
							for (int i = 0; i < players.size(); i++) {
								try {
									Char p = players.get(i);
									if(p.isBot!=-1)
										continue;
									if (p.changeMapOk && !p.isCharBot()
											&& (!p.nearMons.contains(mt.id) && p.near(mt, (p.getSession().isPC()?800:320)) || mt.isBoss()||mt.isMinion())) {
										if (mt.isBoss()||mt.isMinion()) {
											if (mt.moved || !p.nearMons.contains(mt)||mt.isMinion()) {
												p.sendMessage(Char.writeActorPos(p, mt));
											}
										} else {
											p.sendMessage(Char.writeActorPos(p, mt));
										}
										if (!p.nearMons.contains(mt))
											p.nearMons.add(mt.id);

									}
									if (mt.isBoss())
										resetMove.add(mt);
									if (p.changeMapOk && (p.near(mt, mt.getRangeAttack()))) {
										if (p.hp > 0 && !p.beAttack && mt.getTarget() == null && mt.isActive()
												&& !p.isAdmin && !p.isInvisible) {
											target.add(p);
										}
									}
								} catch (Exception e) {
									e.printStackTrace();
								}
							}
							if (mt.getTarget() == null&&target.size()>0) {
								mt.setTarget(target.get(Map.r.nextInt(target.size())));
							}
							for (int i = 0; i < resetMove.size(); i++) {
								resetMove.get(i).moved = false;
							}

						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			for (int i = 0; i < monstersTemp.size(); i++) {
				try {
					short id = monstersTemp.get(i);
					monsters.remove(id);
				} catch (Exception e) {
				}
			}
			monstersTemp.removeAllElements();
			for(int i = 0;i<minions.size();i++){
				addMonster(minions.get(i).id, minions.get(i));
			}
			minions.removeAllElements();
		}

		int size = players.size();
		for(int k=0;k<size;k++){
			try{
				Char p = players.get(k);
				if(p.isCharBot())
					continue;
				if ((p.map == null || p.getSession() == null) && p.isBot == -1) {
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId||p.exit) && p.isBot == -1) {
					players.remove(k);
					System.out.println("HUY");
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1) {
					p.exit = true;
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				p.update();
			}catch (Exception e) {
			}
		}
		if (cloneCharsRemove != null) {
			int sizeremove = cloneCharsRemove.size(), n = 0;
			while (n < sizeremove) {
				if (cloneCharsRemove.size() == 0)
					break;
				short id = cloneCharsRemove.remove(0);
				if (id < -32000) {
					this.monsters.remove(id);
				}
				n++;

			}
		}
		if (reverseTime2ChangeToLang>0&&System.currentTimeMillis() - reverseTime2ChangeToLang >=0) {
			reverseTime2ChangeToLang=0;
			doChangeAllChar2NewMap();
		}
	}
	@Override 
	public void doChangeAllChar2NewMap() {
		if (System.currentTimeMillis() - reverseTime2ChangeToLang > -1) {
			for (int i = 0; i < allCharChange.size(); i++) {
				try {
					CharChangeMap player = allCharChange.get(i);
					player.player.sendMessage(MessageCreator.createMsgTimeCountdown("",-1, -1, Char.ID_TIME_COUNT_DOWN_VE_LANG,1,-1));
					map.change2Map(player.player, player.x, player.y, player.mapID, player.idRegion);
					player.player.calculateAttrib(false);
				} catch (Exception e) {

				}
			}
			try {
				allCharChange.removeAllElements();
			} catch (Exception e) {
			}
		}
//		map.ALL_REGION.remove(idRegion);
//		super.freeAllData();
	}

	@Override
	public void loadThuYeu() {
		try{
			Vector<Position> a =  (Vector<Position>) MapHaiQua.allPosMonster.clone();
			for(int i = 0;i < 12;i++){
				Position pos = a.remove(Map.r.nextInt(a.size()));
				MonsterThuQuai mt = new MonsterThuQuai(map,Map.monsterTemplates.get(ID_THU_YEU),pos.x*Map.size,pos.y*Map.size,70);
				mt.region = idRegion;
				mt.id = inIdMonster();
				mt.hitDie = mt.maxhitDie = 10000;
				mt.maxhp = mt.hp = 1000000;
				minions.add(mt);
			}
			for(byte i =0;i<3;i++){
				set_qua_hoang_kim(i,(byte)(get_qua_hoang_kim(i)+4));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite("Thụ yêu đã xuất hiện"), idRegion);
	}
	@Override
	public boolean isRegionHaiQua() {
		return true;
	}
	@Override
	public short inIdMonster(){
		idThuYeu++;
		if(idThuYeu % 100 == 0)
			idThuYeu = 0;
		return idThuYeu;
	}
	@Override
	public byte get_qua_hoang_kim(byte type) {
		if(type == 0)
			return total_qua_vang;
		if(type == 1)
			return total_qua_tim;
		if(type == 2)
			return total_qua_cam;
		return 0;
	}
	@Override
	public void set_qua_hoang_kim(byte type, byte sl) {
		if(type == 0)
			total_qua_vang = sl;
		if(type == 1)
			total_qua_tim = sl;
		if(type == 2)
			total_qua_cam = sl;
	}
	@Override
	public long getTime2VeLang() {
		return reverseTime2ChangeToLang;
	}
	@Override
	public void setTime2VeLang(long time) {
		// TODO Auto-generated method stub
		reverseTime2ChangeToLang = time;
	}
	@Override
	public void isFinishChienTruong() {
		for (int i = 0; i < players.size(); i++) {
			Char p = players.get(i);
			CharChangeMap c = new CharChangeMap();
			c.player = p;
			c.x  = 15 + Map.r.nextInt(2);
			c.y =  29 + Map.r.nextInt(2);
			c.mapID = 0;
			allCharChange.add(c);
			p.sendMessage(MessageCreator.createMsgTimeCountdown("Về làng sau",30, -1, Char.ID_TIME_COUNT_DOWN_VE_LANG,1,-1));
			p.sendMessage(MessageCreator.createServerNotifyWhite("Hoạt động giải cứu thụ thần đã kết thúc. Bạn sẽ được chuyển về làng"));
		}
	}
	
	public void start(int time) {
		setTimeStart(time * 60);
	}
	
	public long timeStart = 0,timeLive = System.currentTimeMillis()+ 100 * 60000;

	@Override
	public void setTimeStart(int second) {
		timeStart = System.currentTimeMillis() + second * 1000;
	}
	@Override
	public boolean isEnd() {
		if (timeStart > 0 && System.currentTimeMillis() - timeStart >= 0 || System.currentTimeMillis() - timeLive >= 0){
			return true;
		}
		return super.isEnd();
	}
	@Override
	public void freeAllData() {
		map.removeRegion(idRegion);
		super.freeAllData();
	}
}
