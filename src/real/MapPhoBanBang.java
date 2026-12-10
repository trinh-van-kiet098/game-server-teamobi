package real;

import io.Message;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;
import data.CharChientruong;
import data.CharThiDau;
import data.Database;
import data.Location;
import data.NpcNotify;
import data.Text;

public class MapPhoBanBang extends Map {

	public boolean isStart=false;
	static int TimePHOBAN = 30;
	int maxMonster = 36;
//	public int[][] monsterPosition = new int[36][2];
	public static Vector<Position>allPosMonster=new Vector<Position>();
	public static int idMonsterTemplate[] = {5,29,33,51,54,17,10,11,4,66,0,16,2,57,47,6,21,27,31,71,15,32,30,34};
	public static int idMonsterTemplateParty[] = {30,9,21,39,34,17,4,36,35,66,3,25,24,23,22,49,56,54,43,65,15,31,81,59,94};
	public static byte[]hequai = {4,4,4,4,4,1,1,1,1,1,0,0,0,0,0,2,2,2,2,2,3,3,3,3,3};
	public MapPhoBanBang() {
		// TODO Auto-generated constructor stub
	}
	public static Vector<CharChientruong> vCharRegister = new Vector<CharChientruong>();
	public boolean isStartBachHoDuong = false;
	@Override
	public void run() {
		Thread.currentThread().setName("Thread pho ban bang");
		while(TeamServer.running){
			try{
				while (RealController.savingChar) {
					Thread.sleep(100);
				}
				Calendar cl = Calendar.getInstance();
				int iHour = cl.get(Calendar.HOUR_OF_DAY);
				int iMinute = cl.get(Calendar.MINUTE);
				if(iHour == 10 || iHour == 18 ){
					if(iMinute >= 30 && iMinute % 5 == 0){
						sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Bạch Hổ Đường sẽ bắt đầu sau "+(60-iMinute)+" phút nữa.Nhanh chóng đến chưởng môn báo danh"));
						try {
							Thread.sleep(60000);
						} catch (InterruptedException e) {
						}
					}
				}else if(iHour == 11 || iHour == 19 ){
					
				}
			}catch (Exception e) {
			}
			try {
				Thread.sleep(60000);
			} catch (InterruptedException e) {
			}
		}
	}

	public MapPhoBanBang(int idMap, int idMapLoad, String name) {
		this.nameMap = name;
		mapId = idMap;
		mapIDLoadMap = idMapLoad;
		if (idMap != -1) {
			loadMap("data/mapserver/m" + idMapLoad, 0);
			loadMapClient("data/mapclient/m" + idMapLoad);
		}
	}

	public MapPhoBanBang(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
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
				// System.out.println("TONG SO EFF CO TRONG MAP: "+neff);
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

	}
	public void loadMonster(int idRegion, int level, int avgDame, int nMember) {
		try {
			int idmons = 0;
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
					getRegion(idRegion).addMonster(mons.id, mons);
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
					getRegion(idRegion).addMonster(mons.id, mons);
				}
				idmons++;
			}
		} catch (Exception e) {
		}
	}
	public static void setMonsterNhomInfo(Monster mt, int lv, int avgDame, int nMember,int crWave,int nMonster){
		int mHP = (avgDame * nMember * 2) / 2;
		mt.hp = mt.maxhp = mHP+ mHP*crWave/10;
		mt.level =(short) lv;
		mt.crWave = crWave;
	}
	@Override
	public void doChangeMapOK(Char player, Message message) {
		player.changeMapOk = true;
		if (!player.getSession().isJ2ME()) {
			for (int i = 0; i < allDynamicEff.size(); i++) {
				DynamicEffMap ef = allDynamicEff.get(i);
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				// System.out.println("TAR EFF BUFF dobuff: "+skill.idEffBuff);
				eff.timeExist = System.currentTimeMillis() + 320000000;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop = ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}
		}
		Region rg =  getRegion(player.region);
		if (rg != null){
			int time  = rg.getRemainTime();
			if (time > 0)
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.VUOT_AI,time, -1, Char.ID_TIME_PB,1,-1));
			rg.countdown(player);
		}
		player.map.doSendAllChar2NewChar(player);
	}
	@Override
	public boolean isMapPhoBanBang() {
		return true;
	}
}
