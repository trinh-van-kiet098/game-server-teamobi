package real;


public class MapCho extends Map {

	public MapCho() {
		// TODO Auto-generated constructor stub
	}

	public MapCho(int idMap, int idMapLoad, String name) {
		this.nameMap=name;
		for(int i=0;i<5;i++){
			Region rg=new Region(this,i);
			ALL_REGION.add(rg);
		}
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
	}

	public MapCho(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	public boolean fullRegion(){
		synchronized (ALL_REGION) {
			for (Region region : ALL_REGION) {
				if((region.getStateRegion()==LOW_LAYER_REGION)&&!region.isFullNguoiBan());
					return false;
			}
		}
		return true;
	}

}
