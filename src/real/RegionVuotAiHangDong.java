package real;

import java.io.IOException;
import java.util.Collection;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import data.Database;
import data.InfoAlertAllPlayer;
import data.Item;
import data.ItemTemplate;
import data.Logdata;
import data.NameOptionItem;
import data.Text;

public class RegionVuotAiHangDong extends Region {

	public boolean isCountDown = true;
	long timeStart=0,logtime=0,timeLive;
	boolean isFinish;
	public RegionVuotAiHangDong(Map m, int id) {
		super(m, id);
	}
	@Override
	public void setTimeStart(int second) {
		timeStart = System.currentTimeMillis() + second * 1000;
		logtime = System.currentTimeMillis();
		// TimerNextWave = System.currentTimeMillis();
		// prepareNextWave = true;
		// numMonster1Wave = getAllMons().size();
	}
	public boolean isRegionVuotAi(){
		return true;
	}
	@Override
	public boolean isEnd() {
		if (timeStart > 0 && System.currentTimeMillis() - timeStart >= 0){
//			map.sendAllPlayer(MessageCreator.createMsgTimeCountdown("Thời gian thoát: ",-1, -1, Char.ID_TIME_WAIT_OUT),idRegion);			
			return true;
		}
		return isFinish;
//		return super.isEnd();
	}

	public boolean isTimeOut() {
		if (timeStart - System.currentTimeMillis() <= 5000)
			return true;
		return false;
	}
	int pcDam=1;
	public int getDamMonster(){
		return pcDam;
	}
//	boolean gonnaFinish;

//	public boolean gonnaTimeOut() {
//		if (timeStart - System.currentTimeMillis() <= 15000)
//			return true;
//		return false;
//	}

	@Override
	public void isFinishPB() {
		if (!isFinish) {
//			System.out.println("vuot ai timer " + (System.currentTimeMillis() - timeStart) / 1000 / 60);
			// try{
			// System.out.println(timeStart-timerCompletePB);
			// if (timeStart - timerCompletePB > 300000)
			// addGiftPhoBan((short) ItemTemplate.RUONG_VANG);
			// else if (timeStart - timerCompletePB > 180000)
			// addGiftPhoBan((short) ItemTemplate.RUONG_BAC);
			// else
			// addGiftPhoBan((short) ItemTemplate.RUONG_DONG);
			// }catch(Exception e){
			// System.err.println("khong add dc item");
			// }
//			for(int i = 0;i<players.size();i++){
//					if(typePhoBan == 0)
//						players.get(i).nTimePrivatePB +=1;						
//					else if(typePhoBan == 1)	
//						players.get(i).nTimePartyPB+=1;	
//			}		
			addGiftPhoBan((short) ItemTemplate.RUONG_VANG);
			isFinish = true;
			timeStart = System.currentTimeMillis() + 5000;
			map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite("Chúc mừng bạn nhận được rương vàng"), idRegion);
			String info = "Cảm ơn bạn đã tham gia phó bản! Phó bản sẽ đóng trong 5s nữa.";
			map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(info, 5, -1, Char.ID_COUNT_DOWN_PB,1,-1), idRegion);
			map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(Text.VUOT_AI,-1, -1, Char.ID_TIME_PB,1,-1),idRegion);
		}
	}

	public void freeAllData() {
		String info="";
		logtime =  (System.currentTimeMillis() - logtime)/1000;
//		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(nameChar+" đội ngũ đã xuất sắc vượt qua "+wavePass+" ải. Xin chúc mừng!"));	
		while (players.size() > 0) {
			Char p = players.remove(0);
			if(!info.equals(""))
				p.sendMessage(MessageCreator.createServerNotifyWhite(info));
//			map.move2Map(p, p.oldX, p.oldY, p.oldMapid, 0);
			p.doComeHomeOrHs(true);
			p.oldMapid = -1;
		}
//		Database.instance.saveOrtherLog("", nameChar, "vuot "+wavePass+" ai trong "+logtime +"s", "hoanthanhphoban");
//		map.removeRegion(idRegion);
//		monsterPhoBan.removeAllElements();
		super.freeAllData();
	}
	public void start(int time) {
		setTimeStart(time * 60); // 15 phut
	}

	
	public static String converSecon2hours(int totalSeconds) {
        int seconds = totalSeconds % 60;
        int totalMinutes = totalSeconds / 60;
        int minutes = totalMinutes % 60;
        int hours = totalMinutes / 60;
        if(hours>0)
        	return hours + ":" + minutes;
        if(minutes>0)
        	return minutes + ":" + seconds;
        if(seconds<10)
        	return "0:"+seconds;
        return seconds+"";//hours + ":" + minutes;
    }
	
	public boolean isAllMonsterDie=false;
	@Override
	public void update() {
		int size = players.size(), k = 0, count = 0;
			/*if (!isStart) {
				if (!isCountDown)
					isCountDown = true;
				if (timeStart - System.currentTimeMillis() <= MapPhoBan.TimePHOBAN_CANHAN * 60 * 1000 - 10000) {
					isStart = true;
					isCountDown = false;
				}
			}*/
			Collection<LiveActor> listmonster = monsters.values();
			int a = 0;
			if (isStart){
				boolean isDieAll=true;
				for (LiveActor mt : listmonster) {
					try {
						if (players.size() > 0)
							if (!mt.isDead){
								mt.update();
								isDieAll=false;
							}
						if (players.size() > 0) {
							if (!mt.isDead && !isFinish) {
								Vector<LiveActor> resetMove = new Vector<LiveActor>();
								if (mt.moved) {
									resetMove.add(mt);
								}
								Vector<LiveActor> vTarget = new Vector<LiveActor>();
								for (int i = 0; i < players.size(); i++) {
									try {
										Char p = players.get(i);
										if (p.isBot != -1)
											continue;
										if (p.changeMapOk && mt.moved) {
											p.sendMessage(Char.writeActorPos(p, mt));
											if (!p.nearMons.contains(mt))
												p.nearMons.add(mt.id);
										}
										if (p.changeMapOk && !p.isCharBot() && (p.near(mt, 220))) {
											if (p.hp > 0 && !p.beAttack && mt.getTarget() == null && mt.isActive()
													&& !p.isAdmin && !p.isInvisible) {
												vTarget.add(p);
												/*
												 * mt.target = p; p.beAttack =
												 * true;
												 */
											}
										}
									} catch (Exception e) {
									}
								}
								if (mt.getTarget() == null && vTarget.size() > 0) {
									mt.setTarget(vTarget.get(Map.r.nextInt(vTarget.size())));
								}
								for (int i = 0; i < resetMove.size(); i++) {
									resetMove.get(i).moved = false;
								}

							} else {
								count += 1;
							}
						}
					} catch (Exception e) {
//						e.printStackTrace();
						System.out.println("LOI REGION PHOBAN "+e.toString());
					}
				}
				isAllMonsterDie=isDieAll;
			}
			PhoBanProcessing(count);
//			for(int i = 0;i<monsterPhoBan.size();i++){
//				addMonster(monsterPhoBan.get(i).id, monsterPhoBan.get(i));
//			}
//			monsterPhoBan.removeAllElements();
			for(int i = 0;i<minions.size();i++){
				addMonster(minions.get(i).id, minions.get(i));
			}
			minions.removeAllElements();
		while (k < size) {
			try {
				Char p = players.get(k);
				if ((p.map == null || p.getSession() == null) && p.isBot == -1) {
					players.remove(k);
					// CharManager.instance.remove(p);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId) && p.isBot == -1) {
					players.remove(k);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1) {
					p.exit = true;
					players.remove(k);
					// CharManager.instance.remove(p);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				 p.update();
				k++;
			} catch (Exception e) {
				// e.printStackTrace();
				break;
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
	}
	public boolean isAllMonsterDie(){
		return isAllMonsterDie;
	}
	public void resetAllData() {
		dieAll();
		monsters.clear();
		for (int i = 0; i < players.size(); i++) {
			try {
				players.get(i).nearMons.removeAllElements();
			} catch (Exception e) {
			}
		}
	}

	public void PhoBanProcessing(int numberMonsterDie) {
	}

	public void addGiftPhoBan(short typeRuong) {
		for (int i = 0; i < players.size(); i++) {
			Char p = players.get(i);
			Item it = new Item(Map.All_ITEM_TEMPLATE.get(typeRuong));
			p.addItem(it);
		}
	}
	private void setBossInfo(Monster b, int wave) {
	}
	@Override
	public void removePlayer(Char p) {
		players.remove(p);
		isFinish=true;
	}
	@Override
	public void playerJoin(Char p) {
		if (p != null) {
			players.add(p);
			// playersInPhoBan.add(p);
			// countdown(p);
			// start();
		}
	}
	@Override
	public void countdown(Char p) {
		if (isCountDown) {
			int time = (int)((timeStart - System.currentTimeMillis())/1000);
				if (time >1790 && p != null)
					p.sendMessage(MessageCreator.createMsgTimeCountdown("Ải 1 bắt đầu sau: ",10-(1800-time), -1, Char.ID_COUNT_DOWN_PB,1,-1));
		}
		return;
	}
	@Override
	public int getRemainTime(){
		int time = 0;
		time = (int) ((timeStart - System.currentTimeMillis()) / 1000);
		if(time > 0)
			return time;
		return 0;
	}

	public void dieAll() {
		Collection<LiveActor> listmonster = monsters.values();
		for(LiveActor mt : listmonster){
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(mt.id,mt.cat), idRegion);
				mt.onDie(null, 0, null);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	@Override
	public boolean isPbCaNhan() {
		return true;
	}

}
