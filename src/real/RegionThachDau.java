package real;

import java.util.Vector;

import data.Item;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class RegionThachDau extends Region {
	Vector<Char> playerView = new Vector<Char>();
	long timeStart = 0,timeLive = System.currentTimeMillis() + 6*60000;

	public RegionThachDau(Map m, int id) {
		super(m, id);
	}

	@Override
	public void setTimeStart(int second) {
		timeStart = System.currentTimeMillis() + second * 1000;
	}

	@Override
	public boolean isEnd() {
		if ((isFinish && timeStart > 0 && System.currentTimeMillis() - timeStart >= 0)||(timeStart > 0 && System.currentTimeMillis() - timeStart >= 0)
				|| System.currentTimeMillis() - timeLive >= 0)
			return true;
		return super.isEnd();
	}

	@Override
	public void freeAllData() {
		// System.out.println("XONG FREE DATA REGION THACH DAU");
		try {
			while (players.size() > 0) {
				Char p = players.remove(0);
				p.name_char_thach_dau = null;
				p.hp = p.getMaxHp();
				p.setMp(p.getMaxMp());
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
						"freeAllData regionthachdau",-1));
				map.move2Map(p, p.oldX, p.oldY, p.oldMapid, 0);
				p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.THACH_DAU, 0, -1, Char.ID_COUNT_DOWN_THACH_DAU,1,-1));
				p.oldMapid = -1;
			}
			while (playerView.size() > 0) {
				Char p = playerView.remove(0);
				map.move2Map(p, p.oldX, p.oldY, p.oldMapid, 0);
				p.oldMapid = -1;
			}
			
		} catch (Exception e) {
		}
		map.removeRegion(idRegion);
	}

	boolean isFinish = false;

	@Override
	public boolean isStartVanDau() {
		return canAttack();
	}
	@Override
	public void isFinish(LiveActor actordie,boolean isExit) {
		if (!isFinish) {
			Char die=(Char)actordie;
			synchronized(players){
				timeStart = System.currentTimeMillis() + 5000;
				isFinish = true;
				String info = "";
				Char pWin = null;
				int lvLose = 0;
				for (int i = 0; i < players.size(); i++) {
					players.get(i).name_char_thach_dau = null;
					Char p = players.get(i);
					if (players.get(i).id != die.id) {
						if (p.nPlayerDefeat < 11) {
							if (p.lvDetail.lv < die.lvDetail.lv) {
								boolean checkPlayer = false;
								for (int j = 0; j < p.playerDefeated.length; j++) {
									if (die.userID == p.playerDefeated[j]){
										checkPlayer = true;
										break;
									}
								}
								if (!checkPlayer) {
									p.nPlayerDefeat += 1;
									for (int j = 0; j < p.playerDefeated.length; j++) {
										if (p.playerDefeated[j] == -1) {
											p.playerDefeated[j] = die.userID;
											break;
										}
									}
									if (p.nPlayerDefeat < 10){
										p.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã đánh bại " + p.nPlayerDefeat
														+ "/10 người. Cố gắng lên để nhận phần thưởng đặc biệt!", ""));
									}else {
										p.sendMessage(MessageCreator.createServerAlertMessage(
												"Chúc mừng bạn đã hoàn thành nhiệm vụ thách đấu hàng ngày và nhận được phần thưởng xứng đáng!",
												""));
										p.nPlayerDefeat = 11;
										p.doAddHitX3(500);
										/*ItemTemplate itemTemplate = Map.All_ITEM_TEMPLATE.get(184);
										Item it = new Item(itemTemplate);
										it.allOptionItem.get(86).setValue(500);
										p.addItem(it);*/
									}
								}
							}
						}
						info += players.get(i).charname + " chiến thắng";
						pWin = players.get(i);
						p.hpItemCanUse = 0;
						// players.get(i).checkFinishQuest(0, false, 10000);
					} else {
						lvLose = players.get(i).lvDetail.lv;
					}
					// players.get(i).hp=players.get(i).maxhp;
					// players.get(i).setMp(players.get(i).getMaxMp());
					players.get(i).sendMessage(MessageCreator.createMsgUpdateMpHp(players.get(i), 0, 0,
							NameOptionItem.COLOR_ITEM_WHITE, "", "isfinishchar regionthachdau",-1));
					// kiem tra hoan thanh nv thach dau
					players.get(i).checkFinishQuest(0, false, players.get(i).getLevel(),false,false,false);
				}
				map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite(info), idRegion);
				/*if(pWin!=null)
				pWin.checkFinishQuest(0, false, lvLose,false,false,false);*/
			}
		}
	}

	@Override
	public void update() {
		int size = players.size(), k = 0;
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
					CharManager.instance.kickPlayer(p);
					continue;
				}
				// System.out.println(p.charname+" UPDATE REGION THACHDAU :
				// "+p.changeMapOk);
				 p.update();
				k++;
			} catch (Exception e) {
				break;
			}
		}
		for (int i = 0; i < playerView.size(); i++) {
			try {
				Char p = playerView.get(i);
				if ((p.map == null || p.getSession() == null) && p.isBot == -1) {
					players.remove(i);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId) && p.isBot == -1) {
					players.remove(i);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1) {
					p.exit = true;
					players.remove(i);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				 p.update();
			} catch (Exception e) {
			}
		}
		doChangeAllChar2NewMap();
	}
	
	public void start() {// goi khi region du 2 ng tham gia
		setTimeStart(5 * 60);
		for (int i = 0; i < players.size(); i++) {
			try {
				players.get(i).sendMessage(MessageCreator.createMsgTimeCountdown(Text.THACH_DAU, 5 * 60, -1,
						Char.ID_COUNT_DOWN_THACH_DAU,1,-1));
			} catch (Exception e) {
			}
		}
	}

	@Override
	public Vector<Char> getAllPlayer() {
		Vector<Char> pl = new Vector<Char>();
		for (int i = 0; i < players.size(); i++) {
			pl.add(players.get(i));
		}
		for (int i = 0; i < playerView.size(); i++) {
			pl.add(playerView.get(i));
		}
		// System.out.println("TONG SO CHAR TRONG REGIONTHACHDAU: "+pl.size());
		return pl;
	}

	@Override
	public void removePlayer(Char p) {
		if (p.name_char_thach_dau != null) {
			if (!isFinish)
				isFinish(p,true);
			players.remove(p);
		} else {
			playerView.remove(p);
		}
		p.isDead = false;
	}

	@Override
	public void playerJoin(Char p) {
		if (p.name_char_thach_dau != null) {
			players.add(p);
			if (players.size() == 2)
				start();
		} else {
			playerView.add(p);
		}
	}

	@Override
	public void addPlayerViewer(Char p) {
		super.addPlayerViewer(p);
	}

	@Override
	public boolean isFull() {
		return false;
	}

}
