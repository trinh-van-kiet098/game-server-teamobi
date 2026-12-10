package real;

import io.CMD_SERVER;
import io.Message;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;
import data.Location;
import data.Text;

public class MapHangDong extends Map {

	public static byte POS_GATE[][]={
		{9,14},
		{41,14},
		{26,6},
		{26,45},
		{6,26},
		{44,26},
		{9,39},
		{43,39}
	};
	public static byte ID_NPC[]={
		RequestNPCInfoHandler.NPC_GATE_SINH,RequestNPCInfoHandler.NPC_GATE_THUONG,
		RequestNPCInfoHandler.NPC_GATE_DO,RequestNPCInfoHandler.NPC_GATE_CANH,
		RequestNPCInfoHandler.NPC_GATE_TU,RequestNPCInfoHandler.NPC_GATE_KINH,
		RequestNPCInfoHandler.NPC_GATE_KHAI,RequestNPCInfoHandler.NPC_GATE_HUU,
		};
	public static short pos_Appear_Map[][]={
		{39,7},
		{39,39},
		{26,25}
	};
	public static int ID_MAP_HANG_DONG[]={ID_MAP_HANG_DONG_TANG_1,ID_MAP_HANG_DONG_TANG_2,ID_MAP_HANG_DONG_TANG_3};
	public MapHangDong() {
	}
	public MapHangDong(int idMap, int idMapLoad, String name) {
		this.nameMap=name;
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
	}
	public MapHangDong(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	public Vector<Position>allPos=new Vector<Position>();
	public void loadMonster(int idRegion, int maxHp,int nHit) {
		try {
			int idmons = 0;
			Vector<Position>a=allPos;
			RegionHangDongBang rg=(RegionHangDongBang)getRegion(idRegion);
			rg.monsters.clear();
			rg.monstersTemp.clear();
			for(int i = 0 ;i<a.size();i++){
				Position pos=a.get(i);
				Monster mons = null;
				MonsterTemplate moTemplate = monsterTemplates.get(0);
				mons = new MonsterHangDong(this, moTemplate,pos.x*Map.size,pos.y*Map.size);
				mons.id = (short) idmons;
				mons.region = idRegion;
				
				mons.setMaxHp(maxHp);
				if (rg != null)
					rg.doAddMonster(mons);
				byte he[]={0,1,2,3,4};
				mons.he=he[r.nextInt(5)];
				mons.hitDie=nHit;
				mons.maxhitDie=nHit;
//				System.out.println("VI TRI: "+mons.x+" "+mons.y+" "+mons.default_x+" "+mons.default_y);
				idmons++;
			}
			System.err.println("TONG SO QUAI map hang dong bang: "+allPos.size()+" "+idmons);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void loadMap(String filename,int magic_physic) {
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream dis = new DataInputStream(fis);
			//short nMonster = dis.readShort();
			w=dis.readUnsignedByte();
			h=dis.readUnsignedByte();
			int idTile=dis.readUnsignedByte();
			int levelMonter = 0;
			int idmons=0;
			boolean stop=false;
			for (int i = 0; i < h; i++){
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if (idtemplateMons != 255) {
						// tao monster tai vi tri xj yi
						allPos.add(new Position(j, i));
					}
				}
			}
			int nlocaltion=dis.readByte();
			for(int i=0;i<nlocaltion;i++){
				int mapout=dis.readUnsignedByte();
				int x=dis.readUnsignedByte();
				int y=dis.readUnsignedByte();
				int ntilex=dis.readUnsignedByte();
				int ntiley=dis.readUnsignedByte();
				int tox=dis.readUnsignedByte();
				int toy=dis.readUnsignedByte();
				if(y<2)
					y=2;
				Location loca=new Location(mapout,tox,toy,x,y,ntilex,ntiley);
//				localtionMap.add(loca);
			}
			try {
				int neff=dis.readByte();
//				System.out.println("TONG SO EFF CO TRONG MAP: "+neff);
				for(int i=0;i<neff;i++){
					DynamicEffMap eff=new DynamicEffMap();
					eff.x=dis.readByte();
					eff.y=dis.readByte();
					eff.id=(short)(dis.readByte()+158);
					eff.top_bottom=dis.readByte();
					allDynamicEff.add(eff);
				}
			} catch (Exception e) {
			}
			
			dis.close();
			fis.close();
			dis=null;
			fis=null;
		} catch (Exception e) {
			e.printStackTrace();
		} 
		loadMessageDynamicEff();
	}
	@Override
	public boolean playerJoin(Char player, int region) {
		region=player.idClan;
		if(!isMapHangDong(player.map.mapId)){
			player.oldMapid=(short)player.map.mapId;
			player.oldX=(short)(player.x/16);
			player.oldY=(short)(player.y/16);
		}
		if(player.map!=null){				
			player.map.playerExit(player);
		}
		if(TeamServer.isServerLocal()){
			System.out.println("");
			System.out.println("playerJoin maphangdong "+region);
		}
		Region toregion = getRegion(region);
		player.region = region;
		player.map = this;
		player.mapID=this.mapId;
		toregion.playerJoin(player);	
		return true;
	}
	@Override
	public void removeRegion(int id) {
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==id){
				ALL_REGION.remove(i);
				break;
			}
		}
	}
	public void addPlayerMessage(Char p, Message message) {
		Region rg=getRegion(p.region);
		if(rg!=null)
			rg.addPlayerMessage(p, message);
//		if(p.region<ALL_REGION.size())
//			ALL_REGION.get(p.region).addPlayerMessage(p, message);
	}
	@Override
	public void removePLayer(Char player) {
		Region rg=getRegion(player.region);
		if(rg!=null)
			rg.removePlayer(player);
	}
	@Override
	public void playerExit(Char p) {
		Message m = new Message(CMD_SERVER.PLAYER_OUT);
		try {
			m.dos.writeShort(p.id);
		} catch (IOException e) {
		}
		// thong bao cho party la user out
		int kk=1;
		if(kk!=-1){
			try {
				removePLayer(p);
				p.sendPlayerExit(m);
			} catch (Exception e) {
				e.printStackTrace();
				System.out.println("LOI REMOVE PLAYER KHOI MAP : "+p.region+ " map "+ p.map.mapId);
			}
		}
	}
	public Vector<Char> getAllPlayerInRegion(int region) {
		Region rg=getRegion(region);
		if(rg!=null)
			return rg.getAllPlayer();
		return new Vector<Char>();
	}
	public LiveActor getMonster(short id, int region) {
		if (region > -1) {
			Region rg=getRegion(region);
			if(rg!=null)
			return rg.getMonster(id);
		}
		return null;
	}
	public void onDieAll(Char player) {
		RegionHangDongBang rg = (RegionHangDongBang) getRegion(player.region);
		if (rg != null){
			rg.dieAll();
		}
	}
	@Override
	public Region getRegion(int idRegion) {
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==idRegion)
				return ALL_REGION.get(i);
		}
		return null;
	}
	public void createNewRegion(int idRegion){
		Region rg=new RegionHangDongBang(this,idRegion);
		ALL_REGION.add(rg);
	}
	public void initHangDongBang(){
		for(int i=0;i<Clan.V_ALL_CLAN.size();i++){
			createNewRegion(Clan.V_ALL_CLAN.get(i).clan_id);
		}
	}
	@Override
	public boolean isMapHangDong() {
		return true;
	}
	@Override
	public void doChangeMapOK(Char player, Message message) {
		super.doChangeMapOK(player, message);
		Clan cl=player.getClan();
		int time=cl.getTimeHangDong();
		if(time>0)
			player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.HANG_DONG,cl.getTimeHangDong(), -1, Char.ID_TIME_HANG_DONG_BANG,1,-1));
	}
}
