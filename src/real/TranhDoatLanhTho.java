package real;

import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

import real.Clan.sortClan;
import real.cmd.RequestNPCInfoHandler;
import data.CharCongThanh;
import data.Data_Map_Luyen_Cong;
import data.Database;
import data.Location;
import data.NpcNotify;
import data.Text;

public class TranhDoatLanhTho{
	
	public TranhDoatLanhTho() {
		initThreadTranhDoatLanhTho();
	}
	static boolean startTranhDoat;
	static boolean isFinishTranhDoat;
	public static final byte TIME_NOTIFY = 19;
	public static final byte TIME_START = 20;
	public static final byte TIME_FINISH = 21;
	public static long tNotify = 0;
	public static void initThreadTranhDoatLanhTho(){
		new Thread(){		
			public void run() {
				Thread.currentThread().setName("Thread tranh doat lanh tho");
				while(!AdminHandler.isStopServer){
					try{
						while (RealController.savingChar) {
							Thread.sleep(100);
						}
						Calendar cl = Calendar.getInstance();
						int iHour = cl.get(Calendar.HOUR_OF_DAY);
						int iMinute = cl.get(Calendar.MINUTE);
						String nt=(new Date(System.currentTimeMillis())).toString();
						boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri")/*nt.startsWith("Sun")*/);
						if(isDay || isCongThanh){
							if(iHour == TIME_NOTIFY && iMinute >= 30 && iMinute%10==0){
								int minute2Start = 60 - iMinute;
								isFinishTranhDoat = false;
								startTranhDoat = false;
								if(System.currentTimeMillis() - tNotify > 0){
									Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.TRANH_DOAT_LANH_THO_NOTIFY.replace("#",""+minute2Start)));
									tNotify = System.currentTimeMillis()+30000;
								}
							}
							if(iHour == TIME_START && !startTranhDoat){
								startTranhDoatLanhTho();
							}
							if(iHour == TIME_FINISH && !isFinishTranhDoat){
								finishTranhDoatLanhTho();
							}
							
						}
					}catch (Exception e) {
					}
					try {
						Thread.sleep(10000);
					} catch (InterruptedException e) {
					}
				}
			}
		}.start();
	}
	
//	public static Hashtable<Integer, Clan> ClanReg = new Hashtable<Integer,Clan>();
	public static Hashtable<Integer, CharCongThanh> hCongThanh = new Hashtable<Integer,CharCongThanh>();
	
	public static int idMapLoad[] = {30,33,80,99,94/*,96*/};
	public static int mapOut[][] = {
		{40,5},
		{6,14},
		{45,9},
		{6,41},
		{44,23}
	};
	public static int MapTransfer[][][] = {
		{{99,44,46,38,2,6,2},{94,44,23,2,13,2,6}}, // map 30
		{{99,6,41,58,13,2,6},{80,45,9,0,13,3,6}}, // map 33
		{{33,6,14,46,6,6,6},{94,17,6,3,43,6,2}},  // map 80
		{{33,53,16,0,39,2,6},{30,40,5,43,48,6,2}}, // map 99
		{{80,5,39,15,0,6,2},{30,5,14,47,20,3,6}}, // map 94 
		{{94,44,23,0,16,3,6},{99,44,46,36,0,6,2}},	// map 96
	};
	public static void load_Maptransfer(){
		for(int j = 0;j<idMapLoad.length;j++){
			Map m = RealController.mapList.get(idMapLoad[j]);
			for(int i = 0; i < MapTransfer[j].length;i++){
				Location loca=new Location(MapTransfer[j][i][0],MapTransfer[j][i][1],MapTransfer[j][i][2],MapTransfer[j][i][3],
						MapTransfer[j][i][4],MapTransfer[j][i][5],MapTransfer[j][i][6]);
				loca.w=m.w;
				loca.h=m.h;
				loca.isAdded = true;
				m.localtionMap.add(loca);
			}						
		}
	}
	public static void loadLongTru(){
		for(int j = 0;j<idMapLoad.length;j++){
			Map m = RealController.mapList.get(idMapLoad[j]);
			for(int i = 0;i < monsterInfo[j].length; i++){
				if(i == 0){
					Monster mons = new LongTru(m, Map.monsterTemplates.get(monsterInfo[j][i][0]), monsterInfo[j][i][1]*Map.size, monsterInfo[j][i][2]*Map.size, (byte) monsterInfo[j][i][3]);
					mons.hitDie = mons.maxhitDie = 1000*100/*10*/;
					mons.maxhp = mons.hp = 5000000;
					mons.setRebornTime(10000);
					m.LongTru = (LongTru) mons;
					mons.id = m.getRegion(ID_REGION_WAR).genIDBoss();
					mons.region=ID_REGION_WAR;
					m.getRegion(ID_REGION_WAR).doAddMonster(mons);
				}else{
					MonsterTemplate moTemplate =  Map.monsterTemplates.get(monsterInfo[j][i][0]);
					Monster mons = new MonsterMinion(m,moTemplate,monsterInfo[j][i][1]*Map.size,monsterInfo[j][i][2]*Map.size);
					mons.level = 70;
					mons.hp = mons.maxhp = 6000000;
					mons.setOwner(m.LongTru);
					m.LongTru.addMonsterMinion(mons);
					mons.id = m.getRegion(ID_REGION_WAR).genIDBoss();
					mons.region=ID_REGION_WAR;
					mons.he = -1;
					mons.setPointDame((byte)50);
					m.getRegion(ID_REGION_WAR).doAddMonster(mons);
				}
			}
			for(int i = 0;i<m.getAllPlayerInRegion(ID_REGION_WAR).size();i++){
				Char p = m.getAllPlayerInRegion(ID_REGION_WAR).get(i);
				if(p!=null){
					CharChangeMap c = new CharChangeMap();
					c.player = p;
					c.x  = p.x/16;
					c.y =  p.y/16;
					c.mapID = p.mapID;
					c.idRegion = -1;
					m.getRegion(ID_REGION_WAR).allCharChange.add(c);
				}
			}
			Collection<LiveActor> listmonster = m.getAllMonsterInRegion(ID_REGION_WAR).values();// tam thoi
			for (LiveActor mt : listmonster) {
				mt.setPointDame(pointByLv[j]);
			}
		}
	}
	public static byte[] pointByLv = {8,8,8,6,6};
	public static int monsterInfo [][][] = { // idtemplate, x,y
		{{119,42,30,MapMineral.MAP_HOA},{114,39,26},{114,33,29},{114,30,38},{114,23,26},{114,15,21},{114,11,29},{114,12,42},{114,25,15},{114,35,11},{114,10,11}},
		{{118,34,29,MapMineral.MAP_THUY},{114,35,26},{114,40,23},{114,40,27},{114,36,33},{114,30,35},{114,23,36},{114,28,23},{114,29,15},{114,28,41},{114,49,36}},
		{{120,28,22,MapMineral.MAP_MOC},{114,34,22},{114,34,17},{114,25,17},{114,38,31},{114,17,20},{114,33,30},{114,41,32},{114,12,15},{114,11,24},{114,18,6}},
		{{121,15,7,MapMineral.MAP_KIM},{115,22,10},{115,23,3},{115,8,7},{115,15,23},{115,4,20},{115,35,26},{115,23,26},{115,30,19},{115,38,13},{115,31,12}},
		{{122,32,11,MapMineral.MAP_THO},{115,41,13},{115,31,6},{115,25,17},{115,19,26},{115,7,34},{115,6,23},{115,13,43},{115,33,27},{115,38,43},{115,20,32}},
	};
	public static void startTranhDoatLanhTho(){
		try{
		for(int i = 0;i<idMapLoad.length;i++){
			Map m = RealController.mapList.get(idMapLoad[i]);
			m.getRegion(ID_REGION_WAR).StartTranhDoatLanhTho();
		}
		load_Maptransfer();
		loadLongTru();
		startTranhDoat = true;
		TranhDoatLanhTho.isCongThanh = true;
		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Hoạt động tranh đoạt lãnh thổ đã bắt đầu"));
//		System.err.println("DA LOAD XONG");
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public static final short ID_REGION_WAR = 4; 
	public static boolean isCongThanh = false;
	public static boolean isTimeTranhDoatLanhTho(){
//		return isCongThanh;
		Calendar calendar = Calendar.getInstance();
		int iHour = calendar.get(Calendar.HOUR_OF_DAY);
		String nt=(new Date(System.currentTimeMillis())).toString();
		boolean isDay=(nt.startsWith("Mon")||nt.startsWith("Wed")||nt.startsWith("Fri")/*nt.startsWith("Sun")*/);
		return (isDay && iHour == TIME_START) || isCongThanh;
	}
	public static void finishTranhDoatLanhTho(){
		isCongThanh = false;
		Hashtable<Integer, Clan>clanwin=new Hashtable<Integer, Clan>();
		for(int i = 0;i<idMapLoad.length;i++){
			Map m = RealController.mapList.get(idMapLoad[i]);
			if(m.LongTru.ownTeam!=-1){
				if(m.getClan_owning()!=m.LongTru.ownTeam){
					Clan oldClan = Clan.ALL_CLAN.get(m.getClan_owning());
					if(oldClan!=null){
						oldClan.TongKhuVucChiem--;
						Database.instance.save_Clan(oldClan);
					}
					Clan cl = Clan.ALL_CLAN.get((int)m.LongTru.ownTeam);
					if(cl!=null){
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow((Text.CHIEM_LANH_THO_NOTIFY.replace("#",cl.clan_name)).replace("@",""+(i+4))));
//						int idMapChiem = m.LongTru.map.mapId;
//						cl.addMapOwner(idMapChiem);
//						Map map = RealController.mapList.get(idMapChiem);
//						map.setClan_owning(cl.clan_id);
						for(int j = 0;j<Data_Map_Luyen_Cong.id_map[i+3].length;j++){
							int idMap = Data_Map_Luyen_Cong.id_map[i+3][j][0];
							cl.addMapOwner(idMap);
							Map map = RealController.mapList.get(idMap);
							map.setClan_owning(cl.clan_id);
						}
						if(isTestTranhDoatLanhTho()){
							if(cl.isChiemMap4x())
								cl.activeKhu4X(null);
							if(cl.isChiemMap5x())
								cl.activeKhu5X(null);
							if(cl.isChiemMap6x())
								cl.activeKhu6X(null);
							if(cl.isChiemMap7x())
								cl.activeKhu7X(null);
							if(cl.isChiemMap8x())
								cl.activeKhu8X(null);
						}
						cl.TongKhuVucChiem++;
						clanwin.put(cl.clan_id,cl);
						Database.instance.save_Clan(cl);
						Database.instance.save_clanMapOwner(cl);
						if(oldClan!=null)
							Database.instance.save_clanMapOwner(oldClan);
					}	
				}else{
					Clan cl = Clan.ALL_CLAN.get(m.getClan_owning());
					if(isTestTranhDoatLanhTho()){
						if(cl.isChiemMap4x())
							cl.activeKhu4X(null);
						if(cl.isChiemMap5x())
							cl.activeKhu5X(null);
						if(cl.isChiemMap6x())
							cl.activeKhu6X(null);
						if(cl.isChiemMap7x())
							cl.activeKhu7X(null);
						if(cl.isChiemMap8x())
							cl.activeKhu8X(null);
					}
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow((Text.CHIEM_LANH_THO_NOTIFY.replace("#",cl.clan_name)).replace("@",""+(i+4))));
				}
				Database.instance.saveOrtherLog("", "chienthan", "Bang id"+m.LongTru.ownTeam+">> chiem "+m.mapId,"chiemlanhtho");
			}else{
				if(m.getClan_owning()!=-1){
					Clan cl = Clan.ALL_CLAN.get(m.getClan_owning());
					if(cl!=null){
						cl.TongKhuVucChiem--;
						Database.instance.save_Clan(cl);
					}
					for(int j = 0;j<Data_Map_Luyen_Cong.id_map[i+3].length;j++){
						int idMap = Data_Map_Luyen_Cong.id_map[i+3][j][0];
						Map map = RealController.mapList.get(idMap);
						if(map.getClan_owning()!=-1)
							map.setClan_owning(-1);
					}
					if(cl!=null)
						Database.instance.save_clanMapOwner(cl);
				}
			}
			m.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("",0, -1,Char.ID_CHIEM_KHU_4X,-2,-1), ID_REGION_WAR);
			m.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("",0, -1,Char.ID_CHIEM_KHU_5X,-2,-1), ID_REGION_WAR);
			m.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("",0, -1,Char.ID_CHIEM_KHU_6X,-2,-1), ID_REGION_WAR);
			m.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("",0, -1,Char.ID_CHIEM_KHU_7X,-2,-1), ID_REGION_WAR);
			m.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("",0, -1,Char.ID_CHIEM_KHU_8X,-2,-1), ID_REGION_WAR);
			for(int j = 0;j < m.getAllPlayerInRegion(ID_REGION_WAR).size();j++){
				Char p = m.getAllPlayerInRegion(ID_REGION_WAR).get(j);
				if(p!=null){;
					CharChangeMap c = new CharChangeMap();
					c.player = p;
					c.x  = 37 + Map.r.nextInt(2);
					c.y =  30 + Map.r.nextInt(2);
					c.mapID = 5;
					m.getRegion(ID_REGION_WAR).allCharChange.add(c);
				}
			}
			Collection<LiveActor> listmonster = m.getAllMonsterInRegion(ID_REGION_WAR).values();
			for(LiveActor mt : listmonster){
				mt.actorDie();
			}
		}
		isFinishTranhDoat = true;
		try {
			for (Clan cl : clanwin.values()) {
				cl.checkThemLuotVanTieuLanhTho();
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		System.err.println("KET THUC TRANH DOAT LANH THO");
	}
	public static boolean isTestTranhDoatLanhTho(){
//		return Char.getDayOpen(0).compareTo("2018-10-21")<0;
		return false;
	}
	public static String[] stateKhu ={
		"Vực Song Hỏa Thụ: #",
		"Hắc Vực: #",
		"Đầm Tử Vong: #",
		"Điểm Thương Động: #",
		"Mạc Cát Lâm: #"
	};
}
