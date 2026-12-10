package real;

import java.util.Collection;
import java.util.Vector;

public class RegionArena extends Region {
	public Actor[][] Item = { new Actor[10],new Actor[10]};
	public RegionArena(Map m, int id) {
		super(m, id);
	}
	@Override
	public void update() {//
		if (AdminHandler.isStopServer)
			return;
		if (players.size() > 0 || isStartChienTruong) {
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
									if (p.changeMapOk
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
		doChangeAllChar2NewMap();
	}
	@Override
	public void doChangeAllChar2NewMap() {
	}
	@Override
	public void playerUnderAttack(LiveActor tg) {
		Collection<LiveActor> listmonster = monsters.values();
		for (LiveActor mt : listmonster) {
			if(mt.getTeamCT() != tg.getTeamCT()){
				if(mt.near(tg, 80)){
					mt.setTarget(tg);
				}
			}
		}
	}
	@Override
	public boolean addItem(Actor it, byte team) {
		int possNull=-1;
		synchronized (Item[team]) {
			for(int i=0;i<Item[team].length;i++){
				if (Item[team][i] == null && possNull == -1) {
					possNull = i;
					if(it.isItem())
						break;
				}else if(Item[team][i]!=null){
					if(Item[team][i].getIdTemplate()==it.getIdTemplate() && it.isItemGoup()){
						Item[team][i].addQuantity(it.getQuantity());
						return true;
					}
				}
			}
		}	
		if(possNull!=-1){
			Item[team][possNull]=it.clone();
			Item[team][possNull].id=(short)possNull;
			return true;
		}
		return false;
	}
	@Override
	public void upgradeNha(byte team, byte typenha) {
		if(team == 0){
			if(typenha == 0){// nha linh
				
			}else{// tru bao ve
				
			}
		}else{
			if(typenha == 0){// nha linh
				
			}else{// tru bao ve
				
			}
		}
	}
}
