package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Collection;
import java.util.Vector;

import data.ChienTruongBang;

public class RegionMineral extends Region {
	public byte ownTeam = -1;
	Vector<LiveActor> vTru = new Vector<LiveActor>();
	short idNhachinh = -1;
	public RegionMineral(Map m, int id) {
		super(m, id);
	}
	byte TONG_MANH_CAM=5;
	byte TONG_MANH_TIM=5;
	
	byte TONG_MANH_CAM_TRU=5;
	byte TONG_MANH_TIM_TRU=5;
	
	byte TONG_MANH_CAM_NHA=5;
	byte TONG_MANH_TIM_NHA=5;
	
	byte TONG_NGL_PP = 20;
	
	public long reverseTime2ChangeToLang = 0;
//	byte sendUpdateMonsInfo2Player=2;
	@Override
	public void update() {
		if (AdminHandler.isStopServer)
			return;
		if(idRegion==0&&MapMineral.isChienTruongDienRa){
			isStartChienTruong=true;
		}else isStartChienTruong=false;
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
									/*if(sendUpdateMonsInfo2Player<2&&isStartChienTruong){
										map.createMsgMonsterInfo((Monster)mt, p);
									}*/
									int range=320;
									if(p.getSession()!=null){
										if(p.getSession().isPC())
											range=800;
									}else if(p.isUyThac){
										range=800;
									}
									if (p.changeMapOk && !p.isCharBot()
											&& (!p.nearMons.contains(mt.id) && p.near(mt,range) || mt.isBoss())) {
										if (mt.isBoss()) {
											if (mt.moved || !p.nearMons.contains(mt)) {
//												Message mm = new Message(CMD_SERVER.MOVE);
												p.sendMessage(Char.writeActorPos(p, mt));
											}
										} else {
//											Message mm = new Message(CMD_SERVER.MOVE);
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
											/*mt.target = p;
											p.beAttack = true;*/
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
			for(int i = 0;i<vTru.size();i++){
				addMonster(vTru.get(i).id, vTru.get(i));
			}
			vTru.removeAllElements();
		}
//		if(isStartChienTruong&&sendUpdateMonsInfo2Player<2)
//			sendUpdateMonsInfo2Player++;
		int size = players.size();
		for(int k=0;k<size;k++){
			try{
				Char p = players.get(k);
				if(p.isCharBot())
					continue;
				if ((p.map == null || p.getSession() == null) && p.isBot == -1&&!p.isUyThac) {
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if(p.isUyThac&&CharManager.instance.getByUserIDOut(p.userID)==null){
					players.remove(k);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId||p.exit&&!p.isUyThac) && p.isBot == -1) {
					players.remove(k);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1&&!p.isUyThac) {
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
			/*while(players.size()>0){
				try {
					Char player=players.remove(0);
					if(!player.isCharBot()){
						player.sendMessage(MessageCreator.createMsgTimeCountdown("",-1, -1, Char.ID_TIME_COUNT_DOWN_VE_LANG,1,-1));
						player.doMove2Home();
						player.sendDelInfoChienTruong(0);
						player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
//						map.change2Map(player, player.x, player.y, player.mapID, player.idRegion);
					}
				} catch (Exception e) {

				}
			}*/
			reverseTime2ChangeToLang=0;
		}
		doChangeAllChar2NewMap();
	}
	@Override
	public boolean removeOutRegionChienTruong() {
		if(!MapMineral.isChienTruongDienRa){
			if(ChienTruongBang.checkTimeBaoDanh())
				return true;
		}
		return false;
	}
	public void isFinishChienTruong() {
		for (int i = 0; i < players.size(); i++) {
			Char p = players.get(i);
			CharChangeMap c = new CharChangeMap();
			c.player = p;
			c.x  = 15 + Map.r.nextInt(2);
			c.y =  29 + Map.r.nextInt(2);
			c.mapID = 86;
			if(p.teamCT == 2)
				c.mapID = 87;
//			allCharChange.add(c);
			p.sendMessage(MessageCreator.createMsgTimeCountdown("Về làng sau",30, -1, Char.ID_TIME_COUNT_DOWN_VE_LANG,1,-1));
		}
		dieAllMonster();
	}
	private void dieAllMonster() {
		Collection<LiveActor> listmonster = monsters.values();
		for(LiveActor mt : listmonster){
			mt.actorDie();
		}
	}
	@Override 
	public void doChangeAllChar2NewMap() {
		/*if (System.currentTimeMillis() - reverseTime2ChangeToLang > -1) {
			for (int i = 0; i < allCharChange.size(); i++) {
				try {
					CharChangeMap player = allCharChange.get(i);
					player.player.sendMessage(MessageCreator.createMsgTimeCountdown("",-1, -1, Char.ID_TIME_COUNT_DOWN_VE_LANG,1,-1));
					map.change2Map(player.player, player.x, player.y, player.mapID, player.idRegion);
				} catch (Exception e) {

				}
			}
			try {
				allCharChange.removeAllElements();
			} catch (Exception e) {
			}
		}*/
	}
	static short MAX_PLAYER=100;
	@Override
	public byte getStateRegion() {
		int plays = players.size();
		return plays < (MAX_PLAYER >> 1) ? Map.LOW_LAYER_REGION
				: plays < (MAX_PLAYER * 80 / 100) ? Map.MED_PLAYER_REGION : Map.HIGH_PLAYER_REGION;
	}
	/*@Override
	public int getMaxCharRegion() {
		return 100;
	}
	public boolean isFull() {
		return players.size() < 100;
	}

	public boolean isNotFull() {
		return players.size() < 100;
	}*/
	@Override
	public void playerJoin(Char p) {
		super.playerJoin(p);
		ChienTruongBang.addPlayerInWar(p.teamCT, 1);
	}
	@Override
	public void removePlayer(Char p) {
		super.removePlayer(p);
		ChienTruongBang.addPlayerInWar(p.teamCT, -1);
	}
	@Override
	public int getTeamChienTruong() {
		return ownTeam;
	}
	@Override
	public void setTeamChientruong(int team) {
		ownTeam=(byte)team;
	}
	@Override
	public short getIdNhaChinh() {
		return idNhachinh;
	}
	@Override
	public void setIdNhaChinh(short id) {
		// TODO Auto-generated method stub
		idNhachinh = id;
	}
	public int getToTalManhCam(int typeMons){
		if(typeMons==0){
			if(MapMineral.timeDropManhCam-System.currentTimeMillis()<=0){
				MapMineral.timeDropManhCam=System.currentTimeMillis()+11*60000;
				return TONG_MANH_CAM;
			}
			return 0;
			
		}
		if(typeMons==1){
			if(MapMineral.timeDropManhCamTru-System.currentTimeMillis()<=0){
				MapMineral.timeDropManhCamTru=System.currentTimeMillis()+2*60000;
				return TONG_MANH_CAM_TRU;
			}
			return 0;
		}
		if(typeMons==2){
			if(MapMineral.timeDropManhCamNha-System.currentTimeMillis()<=0){
				MapMineral.timeDropManhCamNha=System.currentTimeMillis()+3*60000;
				return TONG_MANH_CAM_NHA;
			}
		}
		return 0;
	}
	public int getToTalManhTim(int typeMons){
		if(typeMons==0){
			if(MapMineral.timeDropManhTim-System.currentTimeMillis()<=0){
				MapMineral.timeDropManhTim=System.currentTimeMillis()+11*60000;
				return TONG_MANH_TIM;
			}
			return 0;
			
		}
		if(typeMons==1){
			if(MapMineral.timeDropManhTimTru-System.currentTimeMillis()<=0){
				MapMineral.timeDropManhTimTru=System.currentTimeMillis()+3*60000;
				return TONG_MANH_TIM_TRU;
			}
			return 0;
		}
		if(typeMons==2){
			if(MapMineral.timeDropManhTimNha-System.currentTimeMillis()<=0){
				MapMineral.timeDropManhTimNha=System.currentTimeMillis()+3*60000;
				return TONG_MANH_TIM_NHA;
			}
		}
		return 0;
	}
	public void subManhCam(int typeMons,int sl){
		if(typeMons==0)
			TONG_MANH_CAM-=sl;
		if(typeMons==1)
			TONG_MANH_CAM_TRU-=sl;
		if(typeMons==2)
			TONG_MANH_CAM_NHA-=sl;
	}
	public void subManhTim(int typeMons,int sl){
		if(typeMons==0)
			TONG_MANH_TIM-=sl;
		if(typeMons==1)
			TONG_MANH_TIM_TRU-=sl;
		if(typeMons==2)
			TONG_MANH_TIM_NHA-=sl;
	}
	public int getTONG_NGL_PP() {
		if(MapMineral.timeDropNglPP - System.currentTimeMillis() <= 0){
			MapMineral.timeDropNglPhiPhong = System.currentTimeMillis() + 3*60000;
			return TONG_NGL_PP;
		}
		return 0;
	}
	@Override
	public void subNgl(int sl) {
		TONG_NGL_PP -= sl;
	}
	
	public byte numberTruPhu = 0;
}
