package real;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Hashtable;
import java.util.Vector;

import data.Database;
import data.Location;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;
import io.Message;
import real.cmd.PartyHandler;
import real.cmd.RequestNPCInfoHandler;
import util.Util5L;

public class MapPhoBan extends Map {
	public static long countThreadPhoBan=0;
	static short ID_REGION = 0;
	static int TimePHOBAN_CANHAN = 30;
	static int TimePHOBAN_Nhom = 40;
	public static byte PHOBAN_CANHAN = 0;
	public static byte PHOBAN_NHOM = 1;
	public static Hashtable<Integer, Short> playerInPhoBan = new Hashtable<Integer, Short>();
	int maxMonster = 36;
//	public int[][] monsterPosition = new int[36][2];
	public static Vector<Position>allPosMonster=new Vector<Position>();
	public static int idMonsterTemplate[] = {5,29,33,51,54,17,10,11,4,66,0,16,2,57,47,6,21,27,31,71,15,32,30,34};
	public static int idMonsterTemplateParty[] = {30,9,21,39,34,17,4,36,35,66,3,25,24,23,22,49,56,54,43,65,15,31,81,59,94};
	public static byte[]hequai = {4,4,4,4,4,1,1,1,1,1,0,0,0,0,0,2,2,2,2,2,3,3,3,3,3};

	public static long timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(30*60000, 90*60000);
	public static boolean isThaPet = false;
	public static synchronized boolean isPetAppear(){
		if(System.currentTimeMillis() - timePetAppear >= 0 || isThaPet){
			timePetAppear = System.currentTimeMillis() +  + Util5L.getRandomMinMax(5*60000, 15*60000);
			isThaPet = false;
			return true;
		}
		return false;
	}
	public static byte soluongPet = 15;
	
	public MapPhoBan() {
	}

	public MapPhoBan(int idMap, int idMapLoad, String name) {
		this.nameMap = name;
		mapId = idMap;
		mapIDLoadMap = idMapLoad;
		if (idMap != -1) {
			loadMap("data/mapserver/m" + idMapLoad, 0);
			loadMapClient("data/mapclient/m" + idMapLoad);
		}
	}

	public void addPlayerMessage(Char p, Message message) {
		Region rg = getRegion(p.region);
		if (rg != null)
			rg.addPlayerMessage(p, message);
		// if(p.region<ALL_REGION.size())
		// ALL_REGION.get(p.region).addPlayerMessage(p, message);
	}

	// public Hashtable<Short, RegionPhoBan> hPhoBan = new Hashtable<Short,
	// RegionPhoBan>();

	public void loadMap(String filename, int magic_physic) {
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream dis = new DataInputStream(fis);
			// short nMonster = dis.readShort();
			w = dis.readUnsignedByte();
			h = dis.readUnsignedByte();
			int idTile = dis.readUnsignedByte();
			int levelMonter = 0;
			int idmons = 0;
			boolean stop = false;
			for (int i = 0; i < h; i++) {
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if (idtemplateMons != 255) {
						// tao monster tai vi tri xj yi
						idtemplateMons--;
						allPosMonster.add(new Position(j, i));
						idmons++;
					}
				}
			}
			int nlocaltion = dis.readByte();
			for (int i = 0; i < nlocaltion; i++) {
				int mapout = dis.readUnsignedByte();
				int x = dis.readUnsignedByte();
				int y = dis.readUnsignedByte();
				int ntilex = dis.readUnsignedByte();
				int ntiley = dis.readUnsignedByte();
				int tox = dis.readUnsignedByte();
				int toy = dis.readUnsignedByte();
				if (y < 2)
					y = 2;
				Location loca = new Location(mapout, tox, toy, x, y, ntilex, ntiley);
				localtionMap.add(loca);
			}
			try {
				int neff = dis.readByte();
				for (int i = 0; i < neff; i++) {
					DynamicEffMap eff = new DynamicEffMap();
					eff.x = dis.readByte();
					eff.y = dis.readByte();
					eff.id = (short) (dis.readByte() + 158);
					eff.top_bottom = dis.readByte();
					allDynamicEff.add(eff);
				}
			} catch (Exception e) {
			}

			dis.close();
			fis.close();
			dis = null;
			fis = null;
		} catch (Exception e) {
			e.printStackTrace();
		}
		loadMessageDynamicEff();
	}

	public void loadMonster(int idRegion, int level, int avgDame, int nMember) {
		try {
			int idmons = 0;
			boolean stop = false;
			int nMonster = 20;
			Vector<Position>a=(Vector<Position>)allPosMonster.clone();
			for(int i = 0 ;i<nMonster;i++){
				Position pos=a.remove(r.nextInt(a.size()));
				Monster mons = null;
				MonsterTemplate moTemplate = monsterTemplates.get(idMonsterTemplate[0]);
				mons = new MonsterPhoBan(this, moTemplate,pos.x*Map.size,pos.y*Map.size);
				mons.id = (short) idmons;
				mons.region = idRegion;
				setMonsterInfo(mons, level, avgDame, nMember,0,nMonster);
				if (getRegion(idRegion) != null)
					getRegion(idRegion).doAddMonster(mons);
				idmons++;
			}
		} catch (Exception e) {
		}
	}
	
	public void loadMonster_NHOM(int idRegion, int level, int avgDame, int nMember) {
		try {
			int idmons = 0;
			boolean stop = false;
			int nMonster = 20;
			Vector<Position>a=(Vector<Position>)allPosMonster.clone();
			for(int i = 0 ;i<nMonster;i++){
				Position pos=a.remove(r.nextInt(a.size()));
				Monster mons = null;
				MonsterTemplate moTemplate = monsterTemplates.get(idMonsterTemplateParty[0]);
				mons = new MonsterPhoBan(this, moTemplate,pos.x*Map.size,pos.y*Map.size);
				mons.id = (short) idmons;
				mons.region = idRegion;
				mons.he = MapPhoBan.hequai[0];
				mons.xp+= mons.xp/4;
				setMonsterNhomInfo(mons, level, avgDame, nMember,0,nMonster);
				mons.maxhp=mons.maxhp-mons.maxhp/4;// giam bot 1/4
				if (getRegion(idRegion) != null){
					getRegion(idRegion).doAddMonster(mons);
				}
				idmons++;
			}
		} catch (Exception e) {
		}
	}

	@Override
	public boolean isMapPhoBan() {
		return true;
	}

	@Override
	public boolean playerJoin(Char player, int typePhoBan) {
		// Pho ban ca nhan
		if(player.monsterVanTieu!=null){
			player.sendMessage(MessageCreator.createServerNotifyWhite("Không thể vượt ải khi đang vận tiêu"));
			return false;
		}
		if (typePhoBan == PHOBAN_CANHAN) {
			player.oldMapid = (short) player.map.mapId;
			player.oldX = (short) (player.x / 16);
			player.oldY = (short) (player.y / 16);
			if (player.map != null) {
				player.map.playerExit(player);
			}
			Region toregion = getRegion(JoinRegion(player, (byte) typePhoBan, player.lvDetail.lv, player.getMaxDame(), 1,player.getName(),MapPhoBan.TimePHOBAN_CANHAN));
			if (toregion != null) {
				player.region = toregion.idRegion;
				player.map = this;
				player.mapID=this.mapId;
				toregion.playerJoin(player);
				playerInPhoBan.put(player.userID, toregion.idRegion);
				player.checkFinishQuestAnMay(QuestTemplate.TYPE_THAM_GIA_VUOT_AI,0, 0, 0);
				return true;
			}
		}
		// Pho ban pt
		else if (typePhoBan == PHOBAN_NHOM) {
			Party pt = PartyHandler.ALL_PARTY_IN_GAME.get(player.idParty);
			if (pt != null) {
				if(pt.member.size()>=Map.MAX_MEMBER_JOIN_PB){
					boolean isQualify = true;
					String namePlayerNotQualify = "";
					for(int i = 0;i<pt.member.size();i++){
						Char pp=(pt.member.get(i));
//						if(pt.member.get(i).lvDetail.lv < 30){
						if(pp!=null&&pp.lvDetail.lv < 30){
							isQualify = false;
							namePlayerNotQualify =pp.getName();
							break;
						}
					}
					if(isQualify){
						if (player.id == pt.charMaster.id) {
							player.oldMapid = (short) player.map.mapId;
							player.oldX = (short) (player.x / 16);
							player.oldY = (short) (player.y / 16);
							if (player.map != null) {
								player.map.playerExit(player);
							}
							int damePT = 0;
							for (int i = 0; i < pt.member.size(); i++) {
								Char p =(pt.member.get(i));
								if (p!=null&&p.getMaxDame() > damePT)
									damePT = p.getMaxDame();
							}
							Region toregion = getRegion(JoinRegion(player, (byte) typePhoBan, getPartyLevel(pt,player), damePT,
									pt.member.size(), player.getName(), TimePHOBAN_Nhom));
							
							int[][] mapout = { { 4, 9 }, { 8, 3 } };
							if (toregion != null) {
								player.region = toregion.idRegion;
								player.map = this;
								player.mapID = mapId;
								toregion.playerJoin(player);
								playerInPhoBan.put(player.userID, toregion.idRegion);
								player.checkFinishQuestAnMay(QuestTemplate.TYPE_THAM_GIA_VUOT_AI,0, 0, 0);
								for (int i = 0; i < pt.member.size(); i++) {
									Char p=(pt.member.get(i));
									if(p!=null)
										p.idPhobanPT=toregion.idRegion;
								}
//								MessageCreator.createMapMessage(player);
							}
							for (int i = 0; i < pt.member.size(); i++) {
								Char c =pt.member.get(i);
								if (c!=null&&c.id != player.id) {
//									if (c.lvDetail.lv >= 30) {
									if(c.nTimePartyPB>4){
										c.sendMessage(MessageCreator.createServerNotifyWhite("Bạn đã tối đa số lần vượt ải hôm nay."));
										continue;
									}
									if (c.nTimePartyPB == 0 && playerInPhoBan.get(c.userID) == null) {
										playerInPhoBan.put(c.userID, toregion.idRegion);
										RegionPhoBan rg = (RegionPhoBan) toregion;
										rg.vcharUserID.add(c.userID);
										
//										playerJoin(c, PHOBAN_CANHAN);
										
										c.oldMapid = (short) c.map.mapId;
										c.oldX = (short) (c.x / 16);
										c.oldY = (short) (c.y / 16);
										if (c.map != null) {
											c.map.playerExit(c);
										}
										if (toregion != null) {
											c.region = toregion.idRegion;
											c.map = this;
											c.mapID = mapId;
											toregion.playerJoin(c);
											playerInPhoBan.put(c.userID, toregion.idRegion);
											c.checkFinishQuestAnMay(QuestTemplate.TYPE_THAM_GIA_VUOT_AI,0, 0, 0);
										}
										int p = r.nextInt(mapout.length);
										c.x = mapout[p][0] * Map.size;
										c.y = mapout[p][1] * Map.size;
										c.moved = false;
										c.nTimePartyPB += 1;
										MessageCreator.createMapMessage(c);
										Database.instance.saveOrtherLog("",c.charname, " vao pho ban nhom free ", "vaophoban");
									} else if (c.nTimePartyPB > 0 && playerInPhoBan.get(c.userID) == null) {
										Message msg = null;
										msg = MessageCreator.createMsgPopUp(c.id, MessageCreator.OK_CONFIRM_MEMBER_PB,
												"Bạn đã hết số lần vượt ải miễn phí,cần "+MapPhoBan.getMoneyVuotAi()+" lượng để tham gia.");
										c.sendMessage(msg);
									}
								}
							}
							return true;
						} else {
							player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_TEAM_LEADER, ""));
						}
					}else{
						player.sendMessage(MessageCreator.createServerAlertMessage(Text.MEMBER
								+ " " + namePlayerNotQualify + " " + Text.NOT_ENOUGH_LEVEL_PB, ""));
					}
				}
				else{
					player.sendMessage(MessageCreator.createServerAlertMessage(Text.NOT_ENOUGH_MEMBER +" "+Text.NOT_ALLOW_JOIN_PB, ""));
				}
			} else {
				int isreconnect = playerReconnect(player);
				if (isreconnect == -1) {
					player.sendMessage(
							MessageCreator.createServerAlertMessage(Text.NOT_HAVE_PARTY, ""));
				} else {
					if (isreconnect != -2) {
						int[][] mapout = {{4,9},{8,3}};				
						playerJoin(player, PHOBAN_CANHAN);
						player.mapID = mapId;
						int p = r.nextInt(mapout.length);
						player.x = mapout[p][0]*Map.size;
						player.y = mapout[p][1]*Map.size;
						player.moved = false;
						MessageCreator.createMapMessage(player);
					}
				}
			}
		}
		return false;
	}

	private synchronized int createNewRegion(byte typePhoban, int level, int damePT, int nMember,String name,int Time,Char p) {
		ID_REGION = getID_REGION();
		RegionPhoBan rg;
		if(typePhoban == PHOBAN_NHOM){
			rg = new RegionPhoBanNhom(this, ID_REGION);
			ALL_REGION.add(rg);
			loadMonster_NHOM(ID_REGION, level, damePT, nMember);
			p.nTimePartyPB++;
		}
		else{
			rg = new RegionPhoBan(this, ID_REGION);
			ALL_REGION.add(rg);
			loadMonster(ID_REGION, level, damePT, nMember);
			p.nTimePrivatePB++;
		}
		countThreadPhoBan++;
		rg.typePhoBan = typePhoban;
		// hPhoBan.put(ID_REGION, rg);
		rg.lvPB = level;
		rg.damePB = damePT;
		rg.nPlayer = nMember;
		rg.nameChar = name;
//		rg.charUserId=p.userID;
		rg.vcharUserID.add(p.userID);
//		System.err.print("id region: " + rg.idRegion +">>> Type Phoban: "+typePhoban +" >>>>Time PB: "+Time);
		rg.start(Time);
		rg.isStart = false;
		return rg.idRegion;
	}

	public Region getRegion(int idRegion) {
		for (int i = 0; i < ALL_REGION.size(); i++) {
			if (ALL_REGION.get(i).idRegion == idRegion)
				return ALL_REGION.get(i);
		}
		return null;
	}

	public int JoinRegion(Char p, byte typePhoBan, int lv, int damePT, int nMember,String name,int Time) {
		// type Pho Ban: ca nhan, party, clan
//		synchronized (ALL_REGION) {
			// for (Region rg : ALL_REGION) {
			// if (rg.isEnd()) {
			// ALL_REGION.remove(rg);
			// System.out.println("remove region " + (rg.idRegion - 1) +
			// ALL_REGION.remove(rg.idRegion - 1));
			// }
			// }
			int state = playerReconnect(p);
			if (state != -1) {
				return state;
			}
//		}
		return createNewRegion(typePhoBan, lv, damePT, nMember,name,Time,p);
	}

	@Override
	public void removeRegion(int id) {
		for (int i = 0; i < ALL_REGION.size(); i++) {
			if (ALL_REGION.get(i).idRegion == id) {
				RegionPhoBan rg=(RegionPhoBan)ALL_REGION.get(i);
				for(int j = 0;j<rg.vcharUserID.size();j++){
					playerInPhoBan.remove(rg.vcharUserID.get(j));	
				}
				rg.vcharUserID.clear();
//				playerInPhoBan.remove(rg.charUserId);
				ALL_REGION.remove(i);
				break;
			}
		}
	}

	@Override
	public boolean CanJoinRegion(int region, Char p) {
		Region rg = getRegion(region);
		if (rg == null) {
			return false;
		}
		// if(p.isAdmin)
		// return true;
		return true;
	}

	@Override
	public Vector<Char> getAllPlayerInRegion(int region) {
		Region rg=getRegion(region);
		if(rg!=null)
			return rg.getAllPlayer();
		return new Vector<Char>();
	}

	@Override
	public void playerExit(Char p) {
		super.playerExit(p);
	}

	@Override
	public void removePLayer(Char player) {
		Region rg = getRegion(player.region);
		if (rg != null)
			rg.removePlayer(player);
	}

	public synchronized short getID_REGION() {
		return (short) ((ID_REGION + 1) % 32000);
	}

	@Override
	public void onDieAll(Char player) {
		RegionPhoBan rg = (RegionPhoBan) getRegion(player.region);
		if (rg != null){
			rg.dieAll();
		}
	}
	
	@Override
	public void doChangeMapOK(Char player, Message message) {
		player.changeMapOk = true;
		if (!player.getSession().isJ2ME()) {
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
		}
		player.setTimeAvailable();
		Region rg =  getRegion(player.region);
		if (rg != null){
			int time  = rg.getRemainTime();
			if (time > 0)
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.VUOT_AI,time, -1, Char.ID_TIME_PB,1,-1));
			rg.countdown(player);
		}
		player.map.doSendAllChar2NewChar(player);
		player.doSendEffPetItem();
		if(player.getClan()!=null)
			player.getClan().sendTimeChiemKhu(player);
	}

//	@Override
//	protected void doComeHomeWhenDie(Char player, Message msg) {
//		try {
//			player.hp = player.maxhp;
//			player.setMp(player.getMaxMp());
//			player.sendMessage(
//					MessageCreator.createMsgUpdateMpHp(player, 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "", "",-1));
//			move2Map(player, player.oldX, player.oldY, player.oldMapid, 0);
//			System.err.println("VE LANG");
//			// ket thuc tran dau cho nay
//		} catch (Exception e) {
//		}
//	}

	public int playerReconnect(Char player) {
		if (playerInPhoBan.get(player.userID) != null) {
			RegionPhoBan r = (RegionPhoBan) getRegion(playerInPhoBan.get(player.userID));
			if(r!=null){
				if (r.isTimeOut()) {
					String info = "Không thể vượt ải vào lúc này!";
					System.err.println(player.charname + " " + info + " region " + r.idRegion);
					player.sendMessage(MessageCreator.createServerAlertMessage(info, ""));
					return -2;
				}
	//			System.err.println(player.charname + " reconnect pb " + r.idRegion);
				if(player.getMaxDame() > r.damePB)
					r.damePB = player.getMaxDame();
				return r.idRegion;
			}
		}
		return -1;
	}

	@Override
	public Hashtable<Short, LiveActor> getAllMonsterInRegion(int region) {
		Region rg=getRegion(region);
		if(rg!=null)
			return getRegion(region).getAllMons();
		return new Hashtable<Short, LiveActor>();
	}
	
	@Override
	public void setMonsterInfo(Monster mt, int lv, int avgDame, int nMember,int crWave,int nMonster) {
		// mt.hp = mt.maxhp = (Char.getValueRandomMinMax(20, 40)) * lv * 5 *
		// (Char.getValueRandomMinMax(1, 3) * amount);
		int mHP = (avgDame * nMember * 2 /** 15 / nMonster*/) /** Char.getValueRandomMinMax(1000, 1200) / 1000*/;
		mt.hp = mt.maxhp = mHP+ mHP*crWave/10;
		mt.level =(short) lv;
		mt.crWave = crWave;
//		System.out.println(avgDame + " " + mt.maxhp + " " + mt.level);
	}
	
	public static void setMonsterNhomInfo(Monster mt, int lv, int avgDame, int nMember,int crWave,int nMonster){
		int mHP = (avgDame * nMember * 2) / 2;
		mt.hp = mt.maxhp = mHP+ mHP*crWave/10;
		mt.level =(short) lv;
		mt.crWave = crWave;
	}

	private int[] getRandomTemplate() {
		int[] templateid = new int[4];
		for (int i = 0; i < templateid.length; i++) {
			templateid[i] = r.nextInt(idMonsterTemplate.length);
		}
		return templateid;
	}

	public LiveActor getMonster(short id, int region) {
		if (region > -1) {
			Region rg=getRegion(region);
			if(rg!=null)
			return rg.getMonster(id);
		}
		return null;
	}

	private int getPartyLevel(Party p,Char c) {
		if(p!=null){
			if (p.member.size() <= 1)
				return p.charMaster.lvDetail.lv;
			int maxLevelParty = /*(short)CharManager.instance.getCharByCharDbID(p.member.get(0).charDbID).lvDetail.lv*/30;
			for (int i = 0; i < p.member.size(); i++) {
				Char pp=(p.member.get(i));
				if(pp!=null)
					if(pp.lvDetail.lv>maxLevelParty){
						maxLevelParty = pp.lvDetail.lv;
					}
			}
			return maxLevelParty;
		}
		return c.lvDetail.lv;
	}
	
	@Override
	public int getMaxMonsterinMap(){
		return maxMonster;
	}
	public static int getMoneyVuotAi(){
		if(Char.getDayOpen(0).compareTo("2018-07-01")<0){
			return 0;
		}
		return 5;
	}
}
