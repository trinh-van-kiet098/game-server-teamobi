package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Collection;
import java.util.Hashtable;
import java.util.Vector;

import util.Util5L;
import data.Item;
import data.ItemTemplate;

public class Region {
	Hashtable<Short, LiveActor> monsters = new Hashtable<Short, LiveActor>();
	/**
	 * Add nhưng đối tượng vào khi nó bị chết, sau đó duyệt qua 1 lần nữa để
	 * remove
	 */
	Vector<Short> monstersTemp = new Vector<Short>();
	Vector<LiveActor> minions  = new Vector<LiveActor>();

	Vector<PlayerMessage> playerMessages = new Vector<PlayerMessage>();

	Vector<Char> players = new Vector<Char>();
	public Vector<CharChangeMap>allCharChange=new Vector<CharChangeMap>();
	// Vector<Npc> npcs = new Vector<Npc>();
	Object LOCK = new Object();
	// Object LOCK2 = new Object();
	public short idRegion = 0;
	boolean running = true;
	long timeSendEmoji = 0;
	long timeSendEmojiDie = 0;
	Map map;
	public long timeExist,timeRun=System.currentTimeMillis();
	public Vector<Byte> flagused;// tat ca cac flag da cap phat
	public boolean isStartChienTruong = false, haveboss = false, speciaRegion = false,isRegionVantieu=false;
	public short idmine = -1;
	public boolean isStart;
	public byte nSpecialMons=2;// toi da co 2 con tinh anh, thu linh ( tinh tong ca 2 )
	byte timeBienHinh=0;
	public static long timeUseBiKhu4x,timeUseBiKhu5x,timeUseBiKhu6x,timeUseBiKhu7x,timeUseBiKhu8x;
//	byte nMinions = 0;
	/**
	 * Tạo id cho Boss MAp
	 */
	public short idGen = (short) getAllMons().size();
	public Vector<Short> cloneCharsRemove;
	// public Vector<CharMonter> cloneCharsAdd;
	public void start(){
		
	}
	public boolean isRegionVuotAi(){
		return false;
	}
	public Region(Map m, int id) {
		map = m;
		timeExist = System.currentTimeMillis();
		this.idRegion = (short) id;
		/*
		 * new Thread(){// xu ly message
		 * 
		 * @Override public void run() {
		 * while(running&&!AdminHandler.isStopServer){ try{ int count =0; while
		 * (playerMessages.size()>0) { PlayerMessage pm =
		 * playerMessages.remove(0); map.processMessage(pm.player, pm.message);
		 * count++; if(count==500){ count=0; Thread.sleep(5);// vtc 20 me 5 } }
		 * synchronized (LOCK) { LOCK.wait(Map.timeDelay); } }catch (Exception
		 * e) { e.printStackTrace(); } } } }.start();
		 */

		new Thread() {// xu ly update
			private long lastTimeUpdateMap;

			@Override
			public void run() {
//				if(isRegionVuotAi())
//					System.out.println("reigon : "+idRegion+" > "+map.nameMap);
				Thread.currentThread().setName("Region "+idRegion+" map: "+map.mapId);
				while (running && !AdminHandler.isWaitStopServer && !isEnd()) {
					try {
						while (RealController.savingChar) {
							Thread.sleep(100);
						}
						long l1 = System.currentTimeMillis();
						int count = 0;
						while (playerMessages.size() > 0) {
							if (AdminHandler.isStopServer)
								break;
							PlayerMessage pm = playerMessages.remove(0);
							map.processMessage(pm.player, pm.message);
							count++;
//							if (count == 500)
//								break;
						}
						if (l1 - lastTimeUpdateMap >= Map.DELAY_UPDATE_MAP) {
							update(); // For map
							lastTimeUpdateMap = System.currentTimeMillis();
						}
//						if(System.currentTimeMillis()-l1>=1000){
//							System.out.println("THOI GIAN XU LY "+("Region "+idRegion+" map: "+map.mapId));
//						}
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println("LOI TRONG HAM RUN MAP " + e.toString());
					}
					try {
						synchronized (LOCK) {
							LOCK.wait(100);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				freeAllData();
			}
		}.start();
	}

	public boolean canReceiveExp(){
		return true;
	}
	public boolean canCreateSpecialMons(){
		if(nSpecialMons<=0){
			timeRun=System.currentTimeMillis();
			return false;
		}
		if(System.currentTimeMillis()-timeRun>=60000/*60*60000*/){
			nSpecialMons--;
		}else {
			return false;
		}
		if(nSpecialMons<0){
			nSpecialMons=0;
			timeRun=System.currentTimeMillis();
		}
		return true;
	}
	public void addSpecialMons(){
		nSpecialMons++;
		if(nSpecialMons>2){
			nSpecialMons=2;
		}
	}
	public void update() {//
		if (AdminHandler.isStopServer)
			return;
		if (players.size() > 0 || isStartChienTruong) {
			Collection<LiveActor> listmonster = monsters.values();// tam thoi
																	// tinh
						
//			if(map.mapId==6){
//				System.out.println("SO LUONG QUAI: "+monsters.size());
//			}
			// region 0
			// int ok=0;
			for (LiveActor mt : listmonster) {
				try {
//					if (players.size() > 0)
						mt.update();
						/*if(mt.isBoss()){
							System.out.println("SO LUONG MINION: "+((normalBoss)mt).monsMinion.size());
							for(int i=0;i<((normalBoss)mt).monsMinion.size();i++){
								System.out.println(((normalBoss)mt).monsMinion.get(i).hp+" , "+((normalBoss)mt).monsMinion.get(i).x/16+" "+((normalBoss)mt).monsMinion.get(i).y/16);
							}
							System.out.println("");
						}*/
					if (players.size() > 0) {
						if (!mt.isDead || mt.isMineMonter()) {
							Vector<LiveActor> resetMove = new Vector<LiveActor>();
							Vector<LiveActor> target=new Vector<LiveActor>();
							for (int i = 0; i < players.size(); i++) {
								try {
									Char p = players.get(i);
									if(p.isBot!=-1)
										continue;
									int range=320;
									if(p.getSession()!=null){
										if(p.getSession().isPC())
											range=800;
									}else if(p.isUyThac){
										range=800;
									}
									if (p.changeMapOk && !p.isCharBot()
											&& (!p.nearMons.contains(mt.id) && p.near(mt, range) || mt.isBoss()||mt.isMinion())) {
										if (mt.isBoss()||mt.isMinion()) {
											if (mt.moved || !p.nearMons.contains(mt)||mt.isMinion()) {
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
												&& !p.isAdmin && !p.isInvisible && p.idClan != mt.getTeamCT()) {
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

						}else if(mt.isDead&&mt.isNgocRuongMaQuai()){
							monstersTemp.add(mt.id);
							Map.allMonsterNgoc.remove(mt);
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			// ---trung mới thêm để Remove con bossMap

			for (int i = 0; i < monstersTemp.size(); i++) {
				try {
					short id = monstersTemp.get(i);
					if(monsters.get(id)!=null&&monsters.get(id).isBossCallByItem()){
						max_boss_call++;
					}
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
				if ((p.map == null || p.getSession() == null) && p.isBot == -1&&!p.isUyThac) {
//					System.out.println("huy char khoi region 1 "+p.map+" > "+p.getSession()+" "+p.isUyThac+" >> "+p.timeuy);
//					if(p.charname.equals("emily")&&Map.isAdminTest);
//					System.out.println("huy char khoi region 1 "+p.charname+" "+p.isUyThac);
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId||p.exit&&!p.isUyThac) && p.isBot == -1) {
					players.remove(k);
//					if(p.charname.equals("emily")&&map.isAdminTest);
//					System.out.println("huy char khoi region 2 "+p.charname+" "+p.isUyThac);
					continue;
				}
				if(p.isUyThac&&(CharManager.instance.getByUserIDOut(p.userID)==null)){
					players.remove(k);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1&&!p.isUyThac) {
					p.exit = true;
					players.remove(k);
					CharManager.instance.kickPlayer(p);
//					if(p.charname.equals("emily")&&Map.isAdminTest);
//					System.out.println("huy char khoi region 3 "+p.charname+" "+p.isUyThac);
//					System.out.println("huy char khoi region 3");
					continue;
				}
//				if(p.isUyThac)
//				System.out.println("goi update char "+p.charname);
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
	
		if(EventHalloween.checkBienHinh&&!haveboss){
			if(idRegion!=ID_REGION_VAN_TIEU && !(TranhDoatLanhTho.isTimeTranhDoatLanhTho() && idRegion == TranhDoatLanhTho.ID_REGION_WAR)){
				if(timeBienHinh==0){
					EventHalloween.timeGetMagicKey = System.currentTimeMillis() + Util5L.getRandomMinMax(1,5)*60000;
					timeBienHinh=1;
//					if(players.size()>0)
//					System.out.println("kiem tra bien hinh");
					if(Map.r.nextInt(100)<50){
//						if(players.size()>0)
//						System.out.println("cho bien hinh");
						Vector<Char>p=new Vector<Char>();
						for(int i=0;i<players.size();i++){
							if(!players.get(i).isBiMa()){
								p.add(players.get(i));
							}
						}
						if(p.size()>0){
							p.get(Map.r.nextInt(p.size())).doBienHinh(10*60000);
						}
					}
				}
			}
		}else
			timeBienHinh=0;
		doChangeAllChar2NewMap();
		if(!isThaBoss&&map.isMapDauTruongTuDo()&&Map.isStartDauTruongTuDo()){
			thaboss(Map.r.nextInt(3));
			isThaBoss=true;
		}
	}
	byte max_boss_call=10;
	public boolean isCanCallBoss(){
		return map.isMapTrain&&max_boss_call>0;
	}
	boolean isThaBoss=true,isthunggo=false;
	public Vector<InfoThachDau>allInfoThachDau=new Vector<InfoThachDau>();
	public void doChangeAllChar2NewMap(){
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
		
		try {
			for(int i=0;i<allInfoThachDau.size();i++){
				try {
					InfoThachDau info=allInfoThachDau.get(i);
					if(info.isLoiDai){
//						System.out.println("CHUYEN VAO MAP THI DAU "+info.p1.charname+" > "+info.p2.charname);
						if(info.p1.hp<=0){
							info.p1.hp=info.p1.getMaxHp();
							info.p1.sendMessage(MessageCreator.createMsgUpdateMpHp(info.p1, 0, 0, 0, "", "", -1));
						}
						if(info.p2.hp<=0){
							info.p2.hp=info.p2.getMaxHp();
							info.p2.sendMessage(MessageCreator.createMsgUpdateMpHp(info.p2, 0, 0, 0, "", "", -1));
						}
						info.p1.map.move2Map(info.p1, 32, 12, Map.ID_MAP_LOI_DAI, info.idRegion);
						info.p2.map.move2Map(info.p2, 18, 12, Map.ID_MAP_LOI_DAI, info.idRegion);
						// set lai mp hp cho nay
					}else if(info.isPk){
//						System.out.println("CHUYEN VAO MAP THI DAU "+info.p1.charname+" > "+info.p2.charname);
						if(info.p1.hp<=0){
							info.p1.hp=info.p1.getMaxHp();
							info.p1.sendMessage(MessageCreator.createMsgUpdateMpHp(info.p1, 0, 0, 0, "", "", -1));
						}
						info.p1.map.move2Map(info.p1, 32, 12, Map.ID_MAP_PK, info.idRegion);
						// set lai mp hp cho nay
					}
					else{
						info.p1.map.move2Map(info.p1, 32, 12, Map.ID_MAP_THACH_DAU, info.idRegion);
						info.p2.map.move2Map(info.p2, 18, 12, Map.ID_MAP_THACH_DAU, info.idRegion);
					}
				} catch (Exception e) {
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}
		try {
			allInfoThachDau.removeAllElements();
		} catch (Exception e) {
		}
	}
	public void addMonster(short id, LiveActor mons) {
		monsters.put(id, mons);
	}

	public void playerJoin(Char p) {
		players.add(p);
	}

	public void playerExit(Char p) {

	}

	public void removePlayer(Char p) {
		players.remove(p);
	}

	public void doAddMonster(LiveActor mons){
		minions.add(mons);
	}
	public void removeMonster(LiveActor boss) {
		monstersTemp.add(boss.id);
	}

	public void addPlayerViewer(Char p) {

	}

	public void isFinish(LiveActor cDie,boolean isOut) {// ket thuc tran dau

	}
	public boolean isStartVanDau(){
		return true;
	}
	public void checkDieByPosionLoidai(LiveActor cDie){
		
	}
	
	public void isFinishPB(){
		
	}
	
	public void isFinishChienTruong(){
		
	}

	public void addPlayerMessage(Char p, Message message) {
		timeExist = System.currentTimeMillis();
		playerMessages.add(new PlayerMessage(p, message));
		notifyMap();
	}

	public Vector<Char> getAllPlayer() {
		return players;
	}

	public Hashtable<Short, LiveActor> getAllMons() {
		return monsters;
	}

	public boolean haveObj(LiveActor ac) {
		return monsters.contains(ac);
	}

	/**
	 * Áp dụng cho BossMap để tạo ra ID mới cho Boss Khi app vào Region
	 * 
	 * @return
	 */
	public short genIDBoss() {
		if (idGen <= getAllMons().size())
			idGen = (short) getAllMons().size();
//		idGen++;
		return idGen++;
	}
	public void resetIdgen(){
		idGen=(short)monsters.size();
	}
	public LiveActor getMonster(short id) {
		return monsters.get(id);
	}
	public boolean isFull() {
		if (speciaRegion)
			return true;
		if (/*isStartChienTruong ||*/ haveboss||isthunggo) {
			return players.size() < 200;
		}
		if(isRegionVantieu/*idRegion==ID_REGION_VAN_TIEU*/)
			return true;
		if(map.isMapDauTruongTuDo())
			return players.size()<10;
		if(map.isMapHaiQua())
			return players.size()<40;
		if(map.isMapTranhDoatLanhTho() && TranhDoatLanhTho.isTimeTranhDoatLanhTho())
			return players.size() < 200;
		return players.size() < Map.MAX_PLAYER_IN_REGION;
	}

	public boolean isNotFull() {
		if (/*isStartChienTruong ||*/ haveboss||isthunggo) {
			return players.size() < 200;
		}
		if(speciaRegion)
			return true;
		if(isRegionVantieu/*idRegion==ID_REGION_VAN_TIEU*/)
			return true;
		if(map.isMapDauTruongTuDo())
			return players.size()<10;
		if(map.isMapHaiQua())
			return players.size()<40;
		return players.size() < Map.MAX_PLAYER_IN_REGION;
	}

	/**
	 * Dung trong dau truong, neu co nguoi la locked khong dc vao
	 * 
	 * @return
	 */
	public boolean isLocked() {
		return players.size() > 0;
	}

	public void freeAllData() {
		playerMessages.removeAllElements();
		players.removeAllElements();
		monsters.clear();
	}

	public boolean isEnd() {
		return false;
	}

	public void stop() {// huy toan bo char cho nay
		running = false;
		notifyMap();
	}

	public void notifyMap() {
		try {
			synchronized (LOCK) {
				LOCK.notify();
			}
		} catch (Exception e) {
		}
	}

	public void setTimeStart(int second) {

	}

	public boolean timeOutArena() {
		if (players.size() == 0) {
			stop();
			return true;
		}
		return false;
	}

	public boolean timeOut() {
		if (idRegion > Map.MIN_REGION && players.size() == 0) {
			/*
			 * if(System.currentTimeMillis()-timeExist>=15*60*60000){ stop();
			 * return true; }
			 */
			stop();
			return true;
		}
		return false;
	}
	public static byte ID_REGION_VAN_TIEU=5;
	public byte getStateRegion() {
		int plays = players.size();
		if(map.isMapTranhDoatLanhTho() && idRegion == TranhDoatLanhTho.ID_REGION_WAR||isRegionVantieu/*idRegion==ID_REGION_VAN_TIEU*/)
			return 3;
		if(speciaRegion){
			return Map.LOW_LAYER_REGION;
		}
		return plays < (map.getMaxUserRegion() >> 1) ? Map.LOW_LAYER_REGION
				: plays < (map.getMaxUserRegion() * 80 / 100) ? Map.MED_PLAYER_REGION : Map.HIGH_PLAYER_REGION;
	}

	public byte getFlag() {
		// Chua nhung flag chua cap phat
		Vector<Byte> by = new Vector<Byte>();
		for (int i = 2; i < 9; i++) {
			byte j = 0;
			for (; j < flagused.size(); j++) {
				if (i == flagused.get(j)) {
					break;
				}
			}
			if (j == flagused.size())
				by.add((byte) i);
		}
		if (by.size() != 0) {
			return by.get(Map.r.nextInt(by.size()));
		} else {
			// cap phat ngau nhien
			return (byte) (Map.r.nextInt(7) + 2);
		}

	}
	public void countdown(Char p) {
		return;
	}
	public int getRemainTime(){
		return 0;
	}
	public boolean canAttack(){
		return true;
	}
	public static int POS_BAN_HANG[]={
		8,11,
		24,9,
		40,8,
		43,16,
		26,41,
		43,34,
		42,43,
		7,25,
		6,36,
		7,47
	};
	public int canOpenGianHang(Char p){
		int count=0;
		Vector<Char>charsell=new Vector<Char>();
		for(int i=0;i<players.size();i++){
			if(players.get(i).tempIsBot>0){
				charsell.add(players.get(i));
			}
		}
		if(charsell.size()>=10){
			return 0;// het chỗ
		}
		int x=p.x/16;
		int y=p.y/16;
		for(int i=0;i<POS_BAN_HANG.length;i+=2){
			if(x>=POS_BAN_HANG[i]-4&&x<=POS_BAN_HANG[i]+4&&y>=POS_BAN_HANG[i+1]-4&&y<=POS_BAN_HANG[i+1]+4){
				for(int j=0;j<charsell.size();j++){
					Char pp=charsell.get(j);
					int xx=pp.x/16;
					int yy=pp.y/16;
					if(xx>=POS_BAN_HANG[i]-4&&xx<=POS_BAN_HANG[i]+4&&yy>=POS_BAN_HANG[i+1]-4&&yy<=POS_BAN_HANG[i+1]+4){
						return 2;// vi tri nay da co ng dang dung ban rois 
					}
				}
				return 1;
			}
		}
		return 2;// cho phep mo gian hang
	}
	public boolean isFullNguoiBan(){
		int count=0;
		for(int i=0;i<players.size();i++){
			if(players.get(i).tempIsBot>0){
				count++;
			}
		}
		return count>=10;
	}
	public boolean isRegionPk(){
		return false;
	}
	public boolean isRegionPhoBan(){
		return false;
	}
	public boolean isPbCaNhan(){
		return false;
	}
	public boolean isPbNhom(){
		return false;
	}
	public int getTeamChienTruong(){
		return -1;
	}
	public void setTeamChientruong(int team){
		
	}
	public int getMaxCharRegion(){
		if(haveboss)
			return 200;
		if(map.isMapDauTruongTuDo()){
			if(MapLoiDai.isStartDautruong)
				return 10;
			return 200;
		}
		if(map.isMapHaiQua())
			return 40;
		if(map.isMapTranhDoatLanhTho()&&TranhDoatLanhTho.isTimeTranhDoatLanhTho()&&idRegion==TranhDoatLanhTho.ID_REGION_WAR)
			return 200;
		if(isRegionVantieu/*idRegion==ID_REGION_VAN_TIEU*/)
			return 2000;
		if(speciaRegion)
			return 1000;
		return Map.MAX_PLAYER_IN_REGION;
	}
	public short getIdNhaChinh(){
		return -1;
	}
	public void setIdNhaChinh(short id){
		
	}
	public boolean removeOutRegionChienTruong(){
		return false;
	}
	public int getToTalManhCam(int typeMons){
		return 0;
	}
	public int getToTalManhTim(int typeMons){
		return 0;
	}
	public void subManhCam(int typeMons,int sl){
	}
	public void subManhTim(int typeMons,int sl){
	}
	private void thaboss(int index) {
		int x = 24*Map.size;
		int y = 23*Map.size;
		Monster boss = null;
		if (index == 1) {
			boss = new Boss91CT(map, Map.monsterTemplates.get(91), x, y, 55);
		} else if (index == 2)
			boss = new Boss73CT(map, Map.monsterTemplates.get(101), x, y, 55);
		else
			boss = new Boss74CT(map, Map.monsterTemplates.get(74), x, y, 55);
		
		boss.hitDie = boss.maxhitDie = 1000*100;
		boss.region = idRegion;
		boss.id = genIDBoss();
		addMonster(boss.id, boss);
	}
	public int getTONG_NGL_PP(){
		return 0;
	}
	public void subNgl(int sl){
	}
	public void loadThuYeu(){
	}
	public boolean isRegionHaiQua(){
		return false;
	}
	public short inIdMonster(){
		return -1;
	}
	public byte get_qua_hoang_kim(byte type){
		return -1;
	}
	public void set_qua_hoang_kim(byte type,byte sl){
	}
	public long getTime2VeLang(){
		return 0;
	}
	public void setTime2VeLang(long time){
		
	}
	public int getRangeDestroy(){
		return 0;
	}
	public void playerUnderAttack(LiveActor playerAttack){
	}
	public boolean addItem(Actor it,byte team){
		return false;
	}
	public void upgradeNha(byte team,byte typenha){
	}
	public boolean isPrepare(){
		return false;
	}
	public void setLock(boolean status){
	}
	public boolean canSendEmoji(){
		if(System.currentTimeMillis() - timeSendEmoji >= 0){
			timeSendEmoji = System.currentTimeMillis() + 10000;
			return true;
		}
		return false;
	}
	public boolean sendEmojiDie(){
		if(System.currentTimeMillis() - timeSendEmojiDie >= 0){
			timeSendEmoji = System.currentTimeMillis() + 10000;
			return true;
		}
		return false;
	}
	public void StartTranhDoatLanhTho(){
		for(int i = 0;i<players.size();i++){
			Char p = players.get(i);
			CharChangeMap c = new CharChangeMap();
			c.player = p;
			c.x  = p.x/16;
			c.y =  p.y/16;
			c.mapID = p.mapID;
			c.idRegion = -1;
			allCharChange.add(c);
		}
	}
	public int[] getXYMonster(LiveActor p){
		LiveActor mon = null;
		for(LiveActor m : monsters.values()){
			if(!m.isDead){
				if(mon==null){
					mon = m;
				}else{
					if(Map.getDistanceActor(p.x,p.y,m.getDefaultX(),m.getdefaultY())<Map.getDistanceActor(p.x,p.y,mon.getDefaultX(),mon.getdefaultY()))
						mon = m;
				}
			}
		}
		if(mon!=null)
			return new int[]{mon.x,mon.y};
		return null;
	}
	public short ID_RUONG_VAN_TIEU=900;// 900-1900 id ruong van tieu trong 1 khu
	public synchronized short getIDRuongVanTieu(){
		ID_RUONG_VAN_TIEU++;
		if(ID_RUONG_VAN_TIEU>1900){
			ID_RUONG_VAN_TIEU=900;
		}
		return ID_RUONG_VAN_TIEU;
	}
	public static synchronized boolean canUseBiLanhTho4X(){
		long now = System.currentTimeMillis();
		if(now - timeUseBiKhu4x > 0){
			timeUseBiKhu4x = now + 3*60000;
			return true;
		}
		return false;
	}
	public static synchronized boolean canUseBiLanhTho5X(){
		long now = System.currentTimeMillis();
		if(now - timeUseBiKhu5x > 0){
			timeUseBiKhu5x = now + 3*60000;
			return true;
		}
		return false;
	}
	public static synchronized boolean canUseBiLanhTho6X(){
		long now = System.currentTimeMillis();
		if(now - timeUseBiKhu6x > 0){
			timeUseBiKhu6x = now + 3*60000;
			return true;
		}
		return false;
	}
	public static synchronized boolean canUseBiLanhTho7X(){
		long now = System.currentTimeMillis();
		if(now - timeUseBiKhu7x > 0){
			timeUseBiKhu7x = now + 3*60000;
			return true;
		}
		return false;
	}
	public static synchronized boolean canUseBiLanhTho8X(){
		long now = System.currentTimeMillis();
		if(now - timeUseBiKhu8x > 0){
			timeUseBiKhu8x = now + 3*60000;
			return true;
		}
		return false;
	}
	public boolean isAllMonsterDie(){
		return false;
	}
}
