package real;

import java.io.IOException;
import java.util.Collection;
import java.util.Vector;

import javax.swing.text.html.Option;

import real.cmd.RequestNPCInfoHandler;
import data.Database;
import data.InfoAlertAllPlayer;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.Logdata;
import data.NameOptionItem;
import data.Text;

public class RegionPhoBan extends Region {
	public long timeStart = 0,timeLive = System.currentTimeMillis() + 45 * 60000;
	// boolean prepareNextWave = false;
	// long TimerNextWave;
	// Vector<Char> playersInPhoBan = new Vector<Char>();
	// int numMonster1Wave;
	public byte typePhoBan;
	public boolean isCountDown = true;
	// int deplayTimeToSpawn = 180; // thoi gian ra luot voi ke tiep (s)
	// short wavepass = 0;
	int lvPB, damePB, nPlayer;	
	byte wavePass = 0;
	long spawnMonsterTimer;
	boolean spawnMonster;
	public String nameChar ="";
//	public int charUserId=0;
	Vector<Integer> vcharUserID = new Vector<Integer>();
	int nMonsterInThisWave = 18;
	public byte maxWave = 20;
	long logtime;
	//	long timer1Wave;
	// int deplayTimeToSpawn = 180; // thoi gian ra luot voi ke tiep (s)
	// short wavepass = 0;
	// long timerCompletePB;

	public RegionPhoBan(MapPhoBan m, int id) {
		super(m, id);
	}
	@Override
	public boolean isRegionPhoBan() {
		return true;
	}
	boolean isFinish = false;
	byte crWave = 1;
	public boolean isGroupPB;
	boolean gotGifted;
	Vector<Monster> monsterPhoBan = new Vector<Monster>();

	@Override
	public void setTimeStart(int second) {
		timeStart = System.currentTimeMillis() + second * 1000;
		logtime = System.currentTimeMillis();
		// TimerNextWave = System.currentTimeMillis();
		// prepareNextWave = true;
		// numMonster1Wave = getAllMons().size();
	}

	@Override
	public boolean isEnd() {
		if (timeStart > 0 && System.currentTimeMillis() - timeStart >= 0 || System.currentTimeMillis() - timeLive >= 0){
//			map.sendAllPlayer(MessageCreator.createMsgTimeCountdown("Thời gian thoát: ",-1, -1, Char.ID_TIME_WAIT_OUT),idRegion);			
			return true;
		}
		return super.isEnd();
	}

	public boolean isTimeOut() {
		if (timeStart - System.currentTimeMillis() <= 5000)
			return true;
		return false;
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
			gotGifted = true;
			timeStart = System.currentTimeMillis() + 5000;
			map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite("Chúc mừng bạn nhận được rương vàng"), idRegion);
			String info = "Cảm ơn bạn đã tham gia phó bản! Phó bản sẽ đóng trong 5s nữa.";
			map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(info, 5, -1, Char.ID_COUNT_DOWN_PB,1,-1), idRegion);
			map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(Text.VUOT_AI,-1, -1, Char.ID_TIME_PB,1,-1),idRegion);
		}
	}

	public void freeAllData() {
		String info="";
		if (!gotGifted) {
			if(wavePass >= 10)
				info = "Chúc mừng bạn nhận được ";
			if (wavePass >=20){
				addGiftPhoBan((short) ItemTemplate.RUONG_VANG);
				info+= "rương vàng";
			}
			else if (wavePass >=15){
				addGiftPhoBan((short) ItemTemplate.RUONG_BAC);
				info+="rương bạc";
			}
			else if (wavePass >=10){
				info+="rương đồng";
				addGiftPhoBan((short) ItemTemplate.RUONG_DONG);
			}
		}
		logtime =  (System.currentTimeMillis() - logtime)/1000;
//		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(nameChar+" đội ngũ đã xuất sắc vượt qua "+wavePass+" ải. Xin chúc mừng!"));	
		while (players.size() > 0) {
			Char p = players.remove(0);
			/*if(typePhoBan == 0)
				p.nTimePrivatePB +=1;						
			else if(typePhoBan == 1)	
				p.nTimePartyPB+=1;	*/
			if(!info.equals(""))
				p.sendMessage(MessageCreator.createServerNotifyWhite(info));
			map.move2Map(p, p.oldX, p.oldY, p.oldMapid, 0);
			p.oldMapid = -1;
		}
		Database.instance.saveOrtherLog("", nameChar, "vuot "+wavePass+" ai trong "+logtime +"s", "hoanthanhphoban");
		map.removeRegion(idRegion);
		monsterPhoBan.removeAllElements();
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
	
	@Override
	public void update() {
		int size = players.size(), k = 0, count = 0;
		// int time = (int) (timeStart - System.currentTimeMillis()) / 1000;
//		System.out.println("THOI GIAN CON: "+converSecon2hours((int)((timeStart-System.currentTimeMillis())/1000)));
//		if (players.size() > 0) {
			if (!isStart) {
				if (!isCountDown)
					isCountDown = true;
				if (timeStart - System.currentTimeMillis() <= MapPhoBan.TimePHOBAN_CANHAN * 60 * 1000 - 10000) {
					isStart = true;
					isCountDown = false;
//					timer1Wave = System.currentTimeMillis();
				}
			}
			Collection<LiveActor> listmonster = monsters.values();
			int a = 0;
			if (isStart){
				for (LiveActor mt : listmonster) {
					try {
						if (players.size() > 0)
							if (!mt.isDead)
								mt.update();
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
			}
			PhoBanProcessing(count);
			for(int i = 0;i<monsterPhoBan.size();i++){
				addMonster(monsterPhoBan.get(i).id, monsterPhoBan.get(i));
			}
			monsterPhoBan.removeAllElements();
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
		// System.out.println(numberMonsterDie +" "+ monsters.size() +"
		// "+crWave);
		if (!spawnMonster) {
			if (numberMonsterDie == monsters.size() && numberMonsterDie > 0 && crWave < maxWave+1) {
				String info1= "Bạn đã hoàn thành ải "+crWave; 
				map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite(info1), idRegion);
//				System.err.println("time to pass 1 wave " +(System.currentTimeMillis() - timer1Wave));
				spawnMonster = true;
				String info ="";
				if(crWave< maxWave)	 
					info = "Ải "+(crWave+1)+" bắt đầu sau: ";
				else 
					info = "Ải đặc biệt đã được khởi động";
				map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(info, 5, -1, Char.ID_COUNT_DOWN_PB,1,-1), idRegion);
				spawnMonsterTimer = System.currentTimeMillis();
				resetAllData();
				if(wavePass<21)
					wavePass += 1;
				if(crWave==10||crWave>=15){
					InfoAlertAllPlayer info2=new InfoAlertAllPlayer();
					info2.map=RealController.mapList.get(0);
					info2.info="Chúc mừng "+nameChar+" đã vượt qua ải "+crWave;
					info2.id=RequestNPCInfoHandler.NPC_LAO_AN_MAY;
					info2.cat=Actor.CAT_NPC;
					Logdata.allAlert.add(info2);
				}
			}
		} else {
			if (System.currentTimeMillis() - spawnMonsterTimer > 5000) {
				if (crWave <= maxWave) {
//					wavePass += 1;
					spawnNextWave();
				} else if(numberMonsterDie == monsters.size() && numberMonsterDie >0) {
					isFinishPB();
				}
			}
		}
	}

	public void addGiftPhoBan(short typeRuong) {
		for (int i = 0; i < players.size(); i++) {
			Char p = players.get(i);
			Item it = new Item(Map.All_ITEM_TEMPLATE.get(typeRuong));
			Database.instance.saveOrtherLog("", p.charname, "nhan ruong "+it.getName()+" > co phi hay ko: "+p.isPhoBanMatPhi(), "nhanruong");
			if(p.isPhoBanMatPhi()){
				ItemOption op=new ItemOption(NameOptionItem.XU_NHAN_X, 2, 0);
				it.allOptionItem.put(NameOptionItem.XU_NHAN_X, op);
			}
			p.addItem(it);
		}
	}

	/*
	 * private short getWavePassed() { short c = 0; short passW = 0; for (int i
	 * = 0; i < monsters.size(); i++) { Monster monster = (Monster)
	 * getMonster((short) i); if (i < numMonster1Wave) { if (!monster.isDead)
	 * return 0; } else passW = 1; if (i >= numMonster1Wave && i <
	 * numMonster1Wave * 2) { if (!monster.isDead) return 1;
	 * 
	 * } else passW = 2; if (i >= numMonster1Wave * 2 && i < numMonster1Wave *
	 * 3) { if (!monster.isDead) return 2;
	 * 
	 * } else passW = 3; if (i >= numMonster1Wave * 3 && i < numMonster1Wave *
	 * 4) { if (!monster.isDead) return 3;
	 * 
	 * } else passW = 4; if (i >= numMonster1Wave * 4 && i < numMonster1Wave *
	 * 5) { if (!monster.isDead) return 4;
	 * 
	 * } else passW = 5; } return passW; }
	 */
	private void setBossInfo(Monster b, int wave) {
	}

	public void spawnNextWave() {
		int newID = monsters.size();
		crWave++;
		if (crWave <= maxWave) {
			if(crWave>=5)
			nMonsterInThisWave +=1;
			int templateid = MapPhoBan.idMonsterTemplate[crWave];
			Vector<Position> a = (Vector<Position>) MapPhoBan.allPosMonster.clone();
			for (int i = 0; i < nMonsterInThisWave&&a.size()>0; i++) {
				Position pos = a.remove(Map.r.nextInt(a.size()));
				Monster mt = new MonsterPhoBan(map,
						Map.monsterTemplates.get(templateid), pos.x * Map.size, pos.y * Map.size);
				map.setMonsterInfo(mt, lvPB, damePB, nPlayer, crWave, nMonsterInThisWave);
				if (crWave % 5 == 0) {
					byte colo[] = { NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_GREEN };
					mt.colorName = colo[Map.r.nextInt(colo.length)];
					mt.hp = mt.maxhp = mt.getMaxHp();
				}
				mt.id = (short) newID;
				mt.region = idRegion;
				newID++;
//				addMonster(mt.id, mt);
				monsterPhoBan.add(mt);
			}
		}
		else {
			Boss boss = new Boss(map, map.monsterTemplates.get(77), 25 * Map.size, 23 * Map.size);
			boss.isBossPhoBan=true;
			boss.id = (short) monsters.size();
			long maxdam=damePB ;
			boss.setMaxHp((int)((maxdam * nPlayer * 30 * Char.getValueRandomMinMax(1000, 1300)) / 1000));
			boss.level = (short) lvPB;
			boss.region = idRegion;
			boss.hitDie = boss.maxhitDie = (short) (50*nPlayer)*100;
//			addMonster(boss.id, boss);
			monsterPhoBan.add(boss);
		}
		if(crWave < maxWave+1)
			spawnMonster = false;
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
