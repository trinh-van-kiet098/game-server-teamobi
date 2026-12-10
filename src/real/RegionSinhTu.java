package real;

import java.util.Vector;

import data.Database;


public class RegionSinhTu extends Region {
	long time2Die = 0;
	private int delayTime = 180000; 
	long timePrepare = 0;
	private boolean isPrepare = true;
	public static byte maxPlayer[] = {15,12,9,5,3,2,1};
	byte count = 0;
	public static final byte MAX_PLAYER_IN_RG = 20;
	long timeStart = 0,timeLive = System.currentTimeMillis() + 35*60000;
	boolean gonnaDestroy = false;
	public RegionSinhTu(Map m, int id) {
		super(m, id);
	}
	@Override
	public void update() {
		if (AdminHandler.isStopServer)
			return;
		int size = players.size();
		if(isPrepare){
			if(System.currentTimeMillis()-timePrepare >= 0){
				isPrepare = false;
				for(int i = 0;i<size;i++){
					Char player = players.get(i);
					player.sendMessage(MessageCreator.createMsgTimeCountdown("Số người tối đa còn lại trên sàn "+maxPlayer[count],180, -1, Char.iD_TIME_SINH_TU_LD,1,-1));
				}
			}
		}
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
//		if(isTimeDominating())
//			dominatePlayer();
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
		if(isLocked() && timeStart == 0){
			timeStart = System.currentTimeMillis() + 5000;
		}
	}
	private void dominatePlayer(){
		if(players.size() > maxPlayer[count]){
			int n = players.size() - maxPlayer[count];
			for(int i = 0;i < n	;i++){
				Char p = players.get(Map.r.nextInt(players.size()));
				p.sendMessage(MessageCreator.createServerNotifyWhite("Bạn được chọn ngẫu nhiên bị loại khỏi đấu trường"));
				p.doComeHomeOrHs(true);
			}
		}
		if(players.size()<maxPlayer[count]){
			for(int i = idRegion;i<map.ALL_REGION.size();i++){
				if(i<map.ALL_REGION.size()-1){
					Region rg = map.ALL_REGION.get(i+1);
					if(rg!=null){
						if(rg.players.size()>0 && !rg.isLocked()){
							int soPlayerConThieu = maxPlayer[count] - players.size();
							int[][] position = {{38,10},{38,20},{25,10},{25,20},{11,20},{11,10}};
							if(soPlayerConThieu < rg.players.size()){
								Vector<Char> allChar = rg.players;
								for(int k = 0;k<soPlayerConThieu;k++){
									Char p = allChar.remove(Map.r.nextInt(allChar.size()));
									CharChangeMap c = new CharChangeMap();
									c.player = p;
									int index = Map.r.nextInt(position.length);
									c.x  = position[index][0] + Map.r.nextInt(2);
									c.y =  position[index][1] + Map.r.nextInt(2);
									c.mapID = 107;
									c.idRegion = idRegion;
									allCharChange.add(c);
									p.sendMessage(MessageCreator.createServerNotifyWhite("Bạn sẽ được chuyển đến khu "+(idRegion)));
								}
							}else{
								int size = rg.players.size();
								Vector<Char> allChar = rg.players;
								for(int k = 0;k<size;k++){
									Char p = allChar.remove(0);									
									CharChangeMap c = new CharChangeMap();
									c.player = p;
									int index = Map.r.nextInt(position.length);
									c.x  = position[index][0] + Map.r.nextInt(2);
									c.y =  position[index][1] + Map.r.nextInt(2);
									c.mapID = 107;
									c.idRegion = idRegion;
									allCharChange.add(c);
									p.sendMessage(MessageCreator.createServerNotifyWhite("Bạn sẽ được chuyển đến khu "+(idRegion)));
								}
							}
							if(rg.players.size() <= 0){
								rg.setTimeStart(0);
							}
							break;
						}
					}
				}
			}
		}
		if(count < 6)
			if(map.ALL_REGION.size()>1){
				if(idRegion!=0)
				count++;
			}else
				count++;
		for(int i = 0;i<players.size();i++){
			Char player = players.get(i);
			player.sendMessage(MessageCreator.createMsgTimeCountdown("Số người tối đa còn lại trên sàn "+maxPlayer[count],180, -1, Char.iD_TIME_SINH_TU_LD,1,-1));
		}

	}
	@Override
	public void doChangeAllChar2NewMap() {
		for(int i=0;i<allCharChange.size();i++){
			try {
				CharChangeMap player=allCharChange.get(i);
				map.change2Map(player.player, player.x, player.y, player.mapID, player.idRegion);
			} catch (Exception e) {
				
			}
		}
		try {
			allCharChange.removeAllElements();
		} catch (Exception e) {
		}
	}
	
	public boolean isTimeDominating(){
		if(isPrepare)
			return false;
		long now = System.currentTimeMillis();
		if(now - time2Die >= 0){
			time2Die = now + delayTime;
			return true;
		}
		return false;
	}
	@Override
	public boolean isFull() {
		return players.size() < MAX_PLAYER_IN_RG;
	}
	@Override
	public void setTimeStart(int second) {
		if(second != 0){
			timePrepare = System.currentTimeMillis() + second * 1000;
			time2Die = System.currentTimeMillis() + 210000;
		}else{
			timeStart = System.currentTimeMillis()+5000;
			gonnaDestroy = true;
		}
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
	@Override
	public boolean isLocked() {
		return gonnaDestroy;
	}
	@Override
	public boolean isPrepare() {
		return isPrepare;
	}
	@Override
	public void setLock(boolean status) {
		gonnaDestroy = status;
	}
	@Override
	public byte getStateRegion() {
		return 0;
	}
}
