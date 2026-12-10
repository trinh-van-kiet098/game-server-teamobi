package real;

import java.util.Collection;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import data.InfoAlertAllPlayer;
import data.Logdata;
import data.NameOptionItem;

public class RegionPhoBanNhom extends RegionPhoBan {

	public RegionPhoBanNhom(MapPhoBan m, int id) {
		super(m, id);
	}

	byte maxWave = 25;
	boolean isBoss10Die = false,isBoss15Die = false,isBoss20Die = false;
	@Override
	public void update() {
		int size = players.size(), k = 0, count = 0;
		if (!isStart) {
			if (!isCountDown)
				isCountDown = true;
			if (timeStart - System.currentTimeMillis() <= MapPhoBan.TimePHOBAN_Nhom * 60 * 1000 - 10000) {
				isStart = true;
				isCountDown = false;
			}
		}
		Collection<LiveActor> listmonster = monsters.values();
		int a = 0;
		if (isStart) {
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
									if (p.changeMapOk  && !p.isCharBot() && (p.near(mt, 220))) {
										if (p.hp > 0 && !p.beAttack && mt.getTarget() == null && mt.isActive()
												&& !p.isAdmin && !p.isInvisible) {
											vTarget.add(p);
											/*
											 * mt.target = p; p.beAttack = true;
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
					System.out.println("LOI REGION PHOBAN " + e.toString());
				}
			}
		}
		PhoBanProcessing(count);
		for (int i = 0; i < monstersTemp.size(); i++) {
			try {
				short id = monstersTemp.get(i);
				monsters.remove(id);
			} catch (Exception e) {
			}
		}
		monstersTemp.removeAllElements();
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

	@Override
	public void PhoBanProcessing(int numberMonsterDie) {
		if (!spawnMonster) {
			if (numberMonsterDie == monsters.size() && numberMonsterDie > 0 && crWave < maxWave + 1) {
				if (crWave == 10 && !isBoss10Die) {
					ThaBossAi10();
					isBoss10Die = true;
				} else if (crWave == 15 && !isBoss15Die) {
					ThaBossAi15();
					isBoss15Die = true;
				} else if (crWave == 20 && !isBoss20Die) {
					ThaBossAi20();
					isBoss20Die = true;
				} else {
					String info1 = "Bạn đã hoàn thành ải " + crWave;
					map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite(info1), idRegion);
					spawnMonster = true;
					String info = "";
					if (crWave < maxWave)
						info = "Ải " + (crWave + 1) + " bắt đầu sau: ";
					else
						info = "Ải đặc biệt đã được khởi động";
					map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown(info, 5, -1, Char.ID_COUNT_DOWN_PB,1,-1),
							idRegion);
					spawnMonsterTimer = System.currentTimeMillis();
					resetAllData();
					if (wavePass < maxWave+1)
						wavePass += 1;
					if (crWave == 10 || crWave >= 15) {
						InfoAlertAllPlayer info2 = new InfoAlertAllPlayer();
						info2.map = RealController.mapList.get(0);
						info2.info = "Chúc mừng " + nameChar + " đã vượt qua ải " + crWave;
						info2.id = RequestNPCInfoHandler.NPC_LAO_AN_MAY;
						info2.cat = Actor.CAT_NPC;
						Logdata.allAlert.add(info2);
					}
				}
			}
		} else {
			if (System.currentTimeMillis() - spawnMonsterTimer > 5000) {
				if (crWave <= maxWave) {
					spawnNextWave();
				} else if (numberMonsterDie == monsters.size() && numberMonsterDie > 0) {
					isFinishPB();
				}
			}
		}
	}

	@Override
	public void spawnNextWave() {
		int newID = monsters.size();
		crWave++;
		if (crWave <= maxWave) {
			if (crWave >= 5 &&crWave < 23)
				nMonsterInThisWave += 1;
			int templateid = MapPhoBan.idMonsterTemplateParty[crWave-1];
			Vector<Position> a = (Vector<Position>) MapPhoBan.allPosMonster.clone();
			for (int i = 0; i < nMonsterInThisWave; i++) {
				Position pos = a.remove(Map.r.nextInt(a.size()));
				Monster mt = new MonsterPhoBan(map, Map.monsterTemplates.get(templateid), pos.x * Map.size, pos.y * Map.size);
				mt.he = MapPhoBan.hequai[crWave-1];
				MapPhoBan.setMonsterNhomInfo(mt, lvPB, damePB, nPlayer, crWave, nMonsterInThisWave);
				if (crWave % 5 == 0) {
					byte colo[] = { NameOptionItem.COLOR_MONSTER_YELLOW, NameOptionItem.COLOR_MONSTER_GREEN };
					mt.colorName = colo[Map.r.nextInt(colo.length)];
					mt.hp = mt.maxhp = mt.getMaxHp();
				}
				mt.id = (short) newID;
				mt.region = idRegion;
				newID++;
//				addMonster(mt.id, mt);
				monsterPhoBan.add(mt);
			}
		} else {
			Boss boss = new Boss(map, Map.monsterTemplates.get(77), 25 * Map.size, 23 * Map.size);
			boss.isBossPhoBan=true;
			boss.id = (short) monsters.size();
			boss.hitDie = boss.maxhitDie = (short) (30 * nPlayer);
			long maxdam=damePB ;
			boss.setMaxHp((int)((maxdam * nPlayer * boss.maxhitDie * Char.getValueRandomMinMax(1000, 1300)) / 1000));	
			boss.level = (short) lvPB;
			boss.region = idRegion;
			boss.hitDie*=100;
			boss.maxhitDie*=100;
//			addMonster(boss.id, boss);
			monsterPhoBan.add(boss);
		}
		if (crWave < maxWave + 1)
			spawnMonster = false;
	}

	private void ThaBossAi10() {
		Boss boss = new BossAi10(map, Map.monsterTemplates.get(76), 25 * Map.size, 23 * Map.size, lvPB);
		boss.isBossPhoBan=true;
		boss.id = (short) monsters.size();
		if(nPlayer < 3)
			nPlayer = 5;
		boss.hitDie = boss.maxhitDie = (short) (15 * nPlayer);
		long maxdam=damePB ;
		boss.setMaxHp((int)((maxdam * nPlayer * boss.maxhitDie * Char.getValueRandomMinMax(1000, 1300)) / 1000));
		boss.level = (short) lvPB;
		boss.region = idRegion;
		boss.hitDie*=100;
		boss.maxhitDie*=100;
//		Database.instance.saveOrtherLog("", "","pb nhóm: "+nameChar+ ". boss ải 10 khởi tạo. máu: "+boss.maxhp+" level "+boss.level, "infobossphoban");
//		addMonster(boss.id, boss);
		monsterPhoBan.add(boss);
	}

	private void ThaBossAi15() {
		Boss boss = new BossAi15(map, Map.monsterTemplates.get(91), 25 * Map.size, 23 * Map.size, lvPB);
		boss.isBossPhoBan=true;
		boss.id = (short) monsters.size();
		if(nPlayer < 3)
			nPlayer = 5;	
		boss.hitDie = boss.maxhitDie = (short) (20 * nPlayer);
		long maxdam=damePB ;
		boss.setMaxHp((int)((maxdam * nPlayer * boss.maxhitDie * Char.getValueRandomMinMax(1000, 1300)) / 1000));
		boss.level = (short) lvPB;
		boss.region = idRegion;
		boss.hitDie*=100;
		boss.maxhitDie*=100;
//		Database.instance.saveOrtherLog("", "","pb nhóm: "+nameChar+". boss ải 15 khởi tạo. máu: "+boss.maxhp+" level "+boss.level, "infobossphoban");
		monsterPhoBan.add(boss);
	}

	private void ThaBossAi20() {
		Boss boss = new BossAi20(map, Map.monsterTemplates.get(101), 25 * Map.size, 23 * Map.size, lvPB);
		boss.isBossPhoBan=true;
		boss.id = (short) monsters.size();
		if(nPlayer < 3)
			nPlayer = 5;		
		boss.hitDie = boss.maxhitDie = (short) (25 * nPlayer);
		long maxdame = damePB;
		boss.setMaxHp((int)(maxdame * nPlayer * boss.maxhitDie * Char.getValueRandomMinMax(1000, 1300) / 1000));
		boss.level = (short) lvPB;
		boss.region = idRegion;
		boss.hitDie*=100;
		boss.maxhitDie*=100;
//		Database.instance.saveOrtherLog("", "","pb nhóm: "+nameChar+ ". boss ải 20 khởi tạo. máu: "+boss.maxhp+" level "+boss.level, "infobossphoban");
//		addMonster(boss.id, boss);
		monsterPhoBan.add(boss);
	}
	@Override
	public void countdown(Char p) {
		if (isCountDown) {
			int time = (int) ((timeStart - System.currentTimeMillis()) / 1000);
			if (time > 2390 && p != null)
				p.sendMessage(MessageCreator.createMsgTimeCountdown("Ải 1 bắt đầu sau: ", 10 - (2400 - time), -1,
						Char.ID_COUNT_DOWN_PB,1,-1));
		}
		return;
	}
	@Override
	public boolean isRegionPhoBan() {
		return true;
	}
	@Override
	public boolean isPbNhom() {
		return true;
	}
	@Override
	public boolean isPbCaNhan() {
		return false;
	}
}
