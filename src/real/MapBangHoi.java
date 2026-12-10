package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

public class MapBangHoi extends Map {

	public MapBangHoi() {
		// TODO Auto-generated constructor stub
	}

	public MapBangHoi(int idMap, int idMapLoad, String name) {
//		super(idMap, idMapLoad, name);
		this.nameMap=name;
		/*for(int i=0;i<MIN_REGION;i++){
			Region rg=new Region(this,i);
			ALL_REGION.add(rg);
		}*/
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
	}

	public MapBangHoi(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	@Override
	public boolean playerJoin(Char player, int region) {
		if(region!=player.idClan)
		region=player.idClan;
		player.oldMapid=(short)player.map.mapId;
		player.oldX=(short)(player.x/16);
		player.oldY=(short)(player.y/16);
		if(player.map!=null){				
			player.map.playerExit(player);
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
	@Override
	public Vector<Char> getAllPlayerInRegion(int region) {
//		ALL_REGION.get((short)region).getAllPlayer();
		return getRegion(region).getAllPlayer();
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
		Region rg=new Region(this,idRegion);
		ALL_REGION.add(rg);
	}
	public void initLanhDiaBang(){
		for(int i=0;i<Clan.V_ALL_CLAN.size();i++){
			createNewRegion(Clan.V_ALL_CLAN.get(i).clan_id);
		}
	}

}
