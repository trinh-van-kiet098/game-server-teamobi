package real;

import io.Message;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Vector;

import real.cmd.SkillTemplate;
import util.Util5L;
import data.CharChientruong;
import data.ChienTruongBang;
import data.DataGame;
import data.Database;
import data.Item;
import data.ItemTemplate;
import data.Location;
import data.Text;

public class MapMineral extends Map {
	public byte THUOC_TINH_MAP;
	public int idChienTruong;
//	public static final short ID_REGION_CHIENTRUONG = 0;
	public static final byte MAP_THUY = 0; 
	public static final byte MAP_MOC = 1; 
	public static final byte MAP_HOA = 2; 
	public static final byte MAP_THO = 3; 
	public static final byte MAP_KIM = 4; 
	public static final byte MAP_TRUNG_TAM_CT = 5;
	public static final byte Map_AN_TOAN = 6;
	public static boolean isChienTruongDienRa = false;
	public static boolean startChienTruongBang = false;
//	public static boolean isBaoDanh = false;
	private boolean isNhaChinhBiPha = false;
//	public static boolean loadedNhaTrungTam = false;
	public static int[] idMapChienTruong = {68,69,70,71,72,73};
	public static int [][][][] vitriTru	= { 	
			// vi tri monster, idtemplate minion, idtemplate monster
			{ 
				{ { 31, 12, 42, 124 }, { 24, 17, 53, 118 }, { 38, 17, 53, 118 }, { 27, 25, 53, 118 }, { 35, 25, 53, 118 } }, 	// x,y,idTemplate minion
				{ { 42, 30, 36, 127 }, { 42, 42, 26, 120 }, { 25, 42, 26, 120 }, { 15, 33, 26, 120 }, { 15, 21, 26, 120 } },
				{ { 25, 38, 54, 125 }, { 25, 33, 43, 119 }, { 25, 45, 43, 119 }, { 15, 38, 43, 119 }, { 35, 38, 43, 119 } },
				{ { 28, 12, 59, 123 }, { 20, 15, 50, 122 }, { 35, 15, 50, 122 }, { 22, 22, 50, 122 }, { 32, 22, 50, 122 } },
				{ { 18, 22, 71, 126 }, { 10, 15, 37, 121 }, { 25, 15, 37, 121 }, { 10, 30, 37, 121 }, { 25, 30, 37, 121 } },
				{ /*{ 24, 24, 98, 128 } */},
					},
	};
	public static long timeUseBiMapKim,timeUseBiMapMoc,timeUseBiMapThuy,timeUseBiMapHoa,timeUseBiMapTho,timeUseBiMapTrungTam;
	public static synchronized boolean canUseBiNgoKiBi(int idMap){
		long now = System.currentTimeMillis();
		if(idMap == 68){
			if(System.currentTimeMillis() - timeUseBiMapTrungTam > 0){
				timeUseBiMapTrungTam = now + 180000;
				return true;
			}
		}
		if(idMap == 69){
			if(System.currentTimeMillis() - timeUseBiMapTho > 0){
				timeUseBiMapTho = now + 180000;
				return true;
			}
		}
		if(idMap == 70){
			if(System.currentTimeMillis() - timeUseBiMapHoa > 0){
				timeUseBiMapHoa = now + 180000;
				return true;
			}
		}
		if(idMap == 71){
			if(System.currentTimeMillis() - timeUseBiMapThuy > 0){
				timeUseBiMapThuy = now + 180000;
				return true;
			}
		}
		if(idMap == 72){
			if(System.currentTimeMillis() - timeUseBiMapMoc > 0){
				timeUseBiMapMoc = now + 180000;
				return true;
			}
		}
		if(idMap == 73){
			if(System.currentTimeMillis() - timeUseBiMapKim > 0){
				timeUseBiMapKim = now + 180000;
				return true;
			}
		}
		return false;
	}
	public static long timeDropManhCam=0,timeDropManhTim=0,timeDropManhCamTru=0,timeDropManhTimTru=0,timeDropManhCamNha=0,timeDropManhTimNha=0,timeDropNglPP=0;
	public MapMineral(int idMap,int idMapLoad,String name,byte Thuoctinh,int idChienTruong) {
		this.nameMap=name;
		this.idChienTruong = idChienTruong;
		for(int i=0;i<25;i++){
			Region rg=new RegionMineral(this,i);
			ALL_REGION.add(rg);
		}
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		loadMap("data/mapserver/m"+idMapLoad, 0);
		loadMapClient("data/mapclient/m"+idMapLoad);
		THUOC_TINH_MAP = Thuoctinh;
//		loadClan_Owning();
		load_TransferMap();
	}

	public static int MapTransfer[][][][] = {
			{	
				{{276,68,6,37,4,41,6,2}},
				{{273,68,27,11,22,5,6,2}},
				{{272,68,12,22,11,5,6,2}},
				{{274,68,43,38,49,25,3,6}},
				{{275,68,37,22,42,9,3,6}},
				{{276,71,7,38,6,40,6,2},{272,70,14,11,5,18,2,6},{273,72,25,10,25,5,6,2},{275,73,40,15,43,17,2,6},{274,69,47,29,40,40,6,2},{-1,86,15,29,23,45,2,6}},
				{{-1,68,23,37,7,48,6,2},{-1,68,24,14,48,28,2,6}}
			}
	};
	public static int MapTransfer1[][][][] = {
		{	
			{{276,68,6,37,7,44,6,2}},
			{{273,68,27,11,25,4,6,3}},
			{{272,68,12,22,13,4,6,2}},
			{{274,68,43,38,52,28,5,2}},
			{{275,68,40,22,45,12,6,2}},
			{{276,71,8,41,5,41,6,2},{272,70,12,8,3,21,6,2},{273,72,26,10,27,6,6,2},{275,73,40,15,45,20,6,2},{274,69,47,29,45,41,6,2},{-1,86,15,29,23,45,2,6}},
			{{-1,68,23,37,7,48,6,2},{-1,68,24,14,48,28,2,6}}
		}
};
	private void load_TransferMap(){
		for(int i = 0; i < MapTransfer[getIdChientruong()][getThuocTinhMap()].length;i++){
				Location loca=new Location(MapTransfer[getIdChientruong()][getThuocTinhMap()][i][1],MapTransfer[getIdChientruong()][getThuocTinhMap()][i][2],
						MapTransfer[getIdChientruong()][getThuocTinhMap()][i][3],MapTransfer[getIdChientruong()][getThuocTinhMap()][i][4],
						MapTransfer[getIdChientruong()][getThuocTinhMap()][i][5],MapTransfer[getIdChientruong()][getThuocTinhMap()][i][6],MapTransfer[getIdChientruong()][getThuocTinhMap()][i][7]);
				localtionMap.add(loca);
				loca.w=w;
				loca.h=h;
				if(MapTransfer1[getIdChientruong()][getThuocTinhMap()][i][0]!=-1 ){
					DynamicEffMap eff=new DynamicEffMap();
					eff.x=(byte)MapTransfer1[getIdChientruong()][getThuocTinhMap()][i][4];
					eff.y=(byte)MapTransfer1[getIdChientruong()][getThuocTinhMap()][i][5];
					eff.id=(short)MapTransfer1[getIdChientruong()][getThuocTinhMap()][i][0];// eff dong bat dau tu 158
					eff.top_bottom= 0;
					allDynamicEff.add(eff);
				}
		}
	}
	
	public static int MAX_HP_MONSTER[][]={
		{
			37000,37000,
			38000,38000,
			39000,39000,
			40000,40000,
			41000,41000,
			42000,42000,42000,
			43500,43500,43500,
			45000,45000,45000,
			46500,46500,/*46500,
			48000,48000,48000*/
			665500,
			665500,680500,680500
		},// 69 3x
		
		{	
			50000,50000,
			55000,55000,
			60000,60000,
			65000,65000,
			70000,70000,
			75000,75000,75000,
			83000,83000,83000,
			88000,88000,88000,
			93000,93000,/*93000,
			98000,98000,98000,*/
			695500,
			695500,710500,725500,
		},// 70 4x
		{	
			71500,71500,
			75000,75000,
			78500,78500,
			82000,82000,
			85500,85500,
			89000,89000,89000,
			92500,92500,92500,
			96000,96000,96000,
			99500,99500,99500,
			103000,103000,
			650500,// 89
		},// 71 5x
		{	
			213000,213000,
			220000,220000,
			227000,227000,
			234000,234000,
			241000,241000,
			248000,248000,
			
			255000,255000,
			262000,262000,
			269000,269000,
			276000,276000,
			
			590500,600500,
			615500,630500,
			645500,// 88
		},// 72 6x
		{	
			300000,300000,//70
			445500,445500,//71
			455500,455500,//72
			480500,480500,//73
			490500,490500,//74
			500500,500500,//75
			510500,510500,//76
			520500,520500,//77
			530500,530500,//78
			540500,540500,//79
			550500,550500,//80
			560500,//81
			570500,//82
			580500,//83
		},// 73 7x
		
	};
	public static int LEVEL_MONSTER[][]={
		{
			30,30,
			31,31,
			32,32,
			33,33,
			34,34,
			35,35,35,
			36,36,36,
			37,37,37,
			38,38,/*38,
			39,39,39,*/
			90,
			90,91,91,
		},//3x
		{
			40,40,
			41,41,
			42,42,
			43,43,
			44,44,
			45,45,45,
			46,46,46,
			47,47,47,
			48,48,/*48,
			49,49,49*/
			92,
			92,93,94
		},//4x
		{
			50,50,
			51,51,
			52,52,
			53,53,
			54,54,
			55,55,55,
			56,56,56,
			57,57,57,
			58,58,58,
			59,59,
			89
		},//5x
		{
			60,60,
			61,61,
			62,62,
			63,63,
			64,64,
			65,65,
			66,66,
			67,67,
			68,68,
			69,69,
			
			84,85,
			86,87,
			88
		},//6x
		{
			70,70,
			71,71,
			72,72,
			73,73,
			74,74,
			75,75,
			76,76,
			77,77,
			78,78,
			79,79,
			80,80,
			81,82,83,
			
			
		},// 7x
		
		/*30,//3x
		40,//4x
		50,//5x
		60,//6x
		70//7x
*/	};
	public static int getIndexMap(int mapid){
		return mapid-69;
	}
	public int getLevelMonsterRegion(int rg){
		return LEVEL_MONSTER[getIndexMap(mapId)][rg];
	}
	@Override
	public void loadMap(String filename, int magic_physic) {
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream dis = new DataInputStream(fis);
			//short nMonster = dis.readShort();
			w=dis.readUnsignedByte();
			h=dis.readUnsignedByte();
			int idTile=dis.readUnsignedByte();
			int levelMonter = 0;
			int idmons=0;
			int index=getIndexMap(mapId);
			boolean stop=false;
			for (int i = 0; i < h; i++){
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if(idtemplateMons!=255){
						// tao monster tai vi tri xj yi
						idtemplateMons--;
						for(int k=0;k<25;k++){
							Monster mons = null;
							MonsterTemplate moTemplate =  monsterTemplates.get(idtemplateMons);
							mons = new MonsterMapMineral(this,moTemplate,j*Map.size,i*Map.size);
							mons.level = moTemplate.lv;
							if(index>-1){
								mons.setMaxHp(MAX_HP_MONSTER[index][k]);
								mons.level=(short)LEVEL_MONSTER[index][k];
							}
							mons.id = (short)idmons;
							mons.region=k;
							ALL_REGION.get(k).addMonster(mons.id, mons);
							if(k==0){
								if(!mons.isHuyetThao()){
									MonsterTempInfo ms=allMonMap.get(idtemplateMons);
									if(ms==null){
										ms=new MonsterTempInfo();
										allMonMap.put(idtemplateMons, ms);
//										vAllMonsMap.add(ms);
									}
									ms.allmons.add(mons);
								}
							}
						}
						idmons++;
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
				if(ntilex>0&&ntiley>0){
					Location loca=new Location(mapout,tox,toy,x,y,ntilex,ntiley);
					localtionMap.add(loca);
					loca.w=w;
					loca.h=h;
//					if(mapId==32){
//						System.out.println("WWW= "+w+" >>> HHH= "+h);
//						System.err.println(mapout+">>"+x+" > "+y+"_"+ntilex+"_"+ntiley+" VI TRI LOCATION "+(x*16+ntilex*8)+" >> "+(ntiley*8+y*16)+" >> "+tox+" > "+toy);
//					}
				}
			}
			try {
				int neff=dis.readByte();
				for(int i=0;i<neff;i++){
					DynamicEffMap eff=new DynamicEffMap();
					eff.x=dis.readByte();
					eff.y=dis.readByte();	
					eff.id=(short)(dis.readByte()+158);// eff dong bat dau tu 158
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
	private synchronized int createNewRegion(){
		ID_REGION=(short)ALL_REGION.size();
		Region rg=new RegionMineral(this,ID_REGION);
		ALL_REGION.add(rg);
//		loadMonster(rg.idRegion);
		return rg.idRegion;
	}
	@Override
	public boolean playerJoin(Char player,int region) {
		/*if(ChienTruongDangDienRa()){
			if(Clan.ALL_CLAN.get(player.idClan)== null){
				player.sendMessage(MessageCreator.createMsgChat(player.id,
						"Chiến trường bang đang diễn ra. Bạn không thể vào khu vực này nếu không có bang",
						Char.CAT_PLAYER));
				return false;
			}
			region = ID_REGION_CHIENTRUONG;
		}*/
		if(fullRegion()){
			if(!ChienTruongDangDienRa(region))
				createNewRegion();
			else{
				player.sendMessage(MessageCreator.createMsgChat(player.id,
						"Chiến trường hiện tại đã đầy. Bạn hãy tham gia lúc khác",
						Char.CAT_PLAYER));
				return false;
			}
		}
		if(region>=ALL_REGION.size())
			region=-1;
		if(region==-1){	
			region = getRegion(player,mapId);
		}
		else if(!CanJoinRegion(region,player)){
			return false;
		}
		Region toregion = ALL_REGION.get(region);	
		if(player.map!=null){				
			player.map.playerExit(player);
		}
		player.region = region;
		player.map = this;
		player.mapID=this.mapId;
		toregion.playerJoin(player);	
//		player.danhhieuCT = Char.BINHSI;
		return true;
	
	}

	public boolean CanJoinRegion(int region,Char p){
		Region rg = ALL_REGION.get(region);
		if(rg==null){
			return false;
		}
//		if(ChienTruongDangDienRa(region))
//			return true;
		if(p.isAdmin)
			return true;
		return rg.isFull();

	}
	@Override
	public void move2Map(Char player, int x, int y, int mapID, int idRegion) {
		Map toMap = RealController.mapList.get(mapID);
		/*if(ChienTruongDangDienRa()){
			idRegion = ID_REGION_CHIENTRUONG;
		}*/
		player.changeMapOk=false;
		if(toMap!=null){
			toMap.playerJoin(player,idRegion);
		}else{
			Map offlineMap = RealController.mapList.get(-1);
			offlineMap.playerJoin(player,-1);
		} 
		player.nearChars.removeAllElements();
		player.nearMons.removeAllElements();
		player.mapID = mapID;
		player.x = x * Map.size;
		player.y = y * Map.size;
		player.moved = false;
		MessageCreator.createMapMessage(player);
		if(!toMap.isMapMineral()){
			player.deleteDanhHieuCt();
			player.doSetDanhHieu2Client(false);
			player.sendDelInfoChienTruong(0);
			player.doHuyEff(EffectManager.EFF_BUFFBYNHACHINH);
		}
		/*if(!player.map.isMapMineral()){
			ChienTruongBang.addPlayerInWar(player.teamCT, -1);
		}*/
	}
	@Override
	public int getRegion(Char p,int tomapid){
		synchronized (ALL_REGION) {
			for (Region region : ALL_REGION) {
				//Khi dang chien thi ko dua vao khu dang co mo
				if(CanJoinRegion(region.idRegion,p)){
					if(/*p.idParty!=-1||*/region.getStateRegion()<Map.HIGH_PLAYER_REGION){
						if(ALL_REGION.size()>25 && region.idRegion<ALL_REGION.size()-1){// regeion cuoi cung
							Region rg = ALL_REGION.get(ALL_REGION.size()-1);
							if(rg.timeOut()){// huy region
								ALL_REGION.remove(ALL_REGION.size()-1);//
								ID_REGION--;
							}
						}
						return region.idRegion;
					}
				}
			}
			// tao ra region moi cho na
			return createNewRegion();
		}
	}
	@Override
	public Region getRegion(int idRegion){
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==idRegion)
				return ALL_REGION.get(i);
		}
		return null;
	}
	@Override
	public boolean fullRegion() {
		/*if(ChienTruongDangDienRa()){
			if(getRegion(ID_REGION_CHIENTRUONG).getAllPlayer().size() < 1000)
				return false;			
			else
				return true;
		}*/
//		synchronized (ALL_REGION) {
			for (Region region : ALL_REGION) {
				if(region.getStateRegion()==LOW_LAYER_REGION||region.speciaRegion)
					return false;
			}
//		}
		return true;
	}
	@Override
	public boolean isMapMineral() {
		return true;
	}
	@Override
	public boolean ChienTruongDangDienRa(int region){
//		Region rg=getRegion(region);
//		if(rg!=null)
//			return rg.isStartChienTruong; 
		return isChienTruongDienRa;
//		return false;
	}
//	@Override
//	protected void doComeHomeWhenDie(Char player, Message msg) {
//		if(!ChienTruongDangDienRa()){
//			long time=Util5L.getSecondByMili(player.timeAutoHs);
//			if(time<0){
//				String menu[] = new String[]{Text.HS_TAI_CHO_BY_SECOND,Text.VE_LANG,Text.HS_TAI_CHO+" (2 "+Text.LUONG[TeamServer.language]+")"};
//				msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(abs((int)Util5L.getSecondByMili(player.timeAutoHs))),0,0},1);
//			}else{
//				String menu[] = new String[]{Text.HS_TAI_CHO,Text.VE_LANG};
//				msg = MessageCreator.createMsgMenu(menu, RequestNPCInfoHandler.ID_VE_LANG, 0,Text.DIE,-1,new short[]{(short)(/*Util5L.getSecondByMili(player.timeAutoHs)*/0),0},1);
//			}
//			player.sendMessage(msg);
//		}else{
//			player.setHp(player.getMaxHp());
//			player.setMp(player.getMaxMp()); 
//			player.sendMessage(MessageCreator.createMsgUpdateMpHp(player, 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
//					"domenu client gui ve lang char", -1));
//			player.sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(player, 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
//					"domenu client gui ve lang char", -1));
//
//			move2Map(player,posHS[idChienTruong][1] + Map.r.nextInt(2), posHS[idChienTruong][2] + Map.r.nextInt(2), posHS[idChienTruong][0], ID_REGION_CHIENTRUONG);
//		}
//	}
	public void startChienTruongBang(){
		/*int pos[] = Char.POS_LANG[Map.r.nextInt(Char.POS_LANG.length)];
		for(int j = 0;j<ALL_REGION.size();j++){
			Vector<Char> players = getAllPlayerInRegion(ALL_REGION.get(j).idRegion);
			for (int i = 0; i < players.size(); i++) {
				Char p = players.get(i);
				CharChangeMap c = new CharChangeMap();
				c.player = p;
				c.x  = pos[0] + Map.r.nextInt(2);
				c.y =  pos[1] + Map.r.nextInt(2);
				c.mapID = 0;
				if(!p.isCharBot())
					p.sendMessage(MessageCreator.createServerNotifyWhite("Chiến trường đã diễn ra. bạn sẽ được chuyển về làng"));
			}			
		}*/
		loadTruChienTruong();
	}

	public static int getNhaChinh(int idTeam){
		int count =0;
		for(int i=0;i<all_nha_chinh.size();i++){
			try {
				if(all_nha_chinh.get(i).ownTeam==idTeam){
					count++;
				}
			} catch (Exception e) {
			}
		}
		return count;
	}
	public static Vector<TruCongThanh>all_nha_chinh=new Vector<TruCongThanh>();
	public void loadTruChienTruong() {
		
		for(int j=0;j<ChienTruongBang.getAllRegion();j++){
			RegionMineral rg = (RegionMineral) ALL_REGION.get(j);
			if (rg != null) {
				for (int i = 0; i < vitriTru[idChienTruong][getThuocTinhMap()].length; i++) {
					boolean truTrungTam = true;
					if (i != 0) {
						truTrungTam = false;
						rg.numberTruPhu++;
					}
					TruCongThanh mt = new TruCongThanh(this, Map.monsterTemplates.get(vitriTru[idChienTruong][getThuocTinhMap()][i][3]),
							vitriTru[idChienTruong][getThuocTinhMap()][i][0] * Map.size,
							vitriTru[idChienTruong][getThuocTinhMap()][i][1] * Map.size, truTrungTam,(short) vitriTru[idChienTruong][getThuocTinhMap()][i][2],getThuocTinhMap());
					mt.id = (short) rg.genIDBoss();
					mt.region = j;
					mt.hp = mt.maxhp = 2000000;
					mt.hitDie = mt.maxhitDie = 100*100;
					mt.rebornTime = 3*60000;
					rg.vTru.add(mt);
					if(truTrungTam){
						mt.hitDie = mt.maxhitDie = 200*100;
						all_nha_chinh.add(mt);
					}
				}
			}
		}
	}
	public static void loadNhaTrungTam(){
		for(int j=0;j<ChienTruongBang.getAllRegion();j++){
			MapMineral maptrungtam = (MapMineral) RealController.intance.mapList.get(68);
			RegionMineral rg = (RegionMineral) maptrungtam.ALL_REGION.get(j);
			int x = 25*Map.size;
			int y = 28*Map.size;
			TruCongThanh mt = new TruCongThanh(maptrungtam, Map.monsterTemplates.get(128), x, y, true,
					(short) 98, maptrungtam.getThuocTinhMap());
			mt.id = (short) rg.genIDBoss();
			mt.region = j;
			mt.rebornTime = 10 * 60000;
			mt.isDead = true;
			mt.bornTime = System.currentTimeMillis() + mt.rebornTime;
			mt.hitDie = mt.maxhitDie = 500*100;
			mt.hp = mt.maxhp = 2000000;
			rg.vTru.add(mt);
		}
	}
	
	@Override
	public byte getThuocTinhMap() {
		return THUOC_TINH_MAP;
	}
	@Override
	public int getIdChientruong() {
		return idChienTruong;
	}
	public static void setChienTruongStatus() {
		isChienTruongDienRa = false;
		startChienTruongBang = false;
	}
	@Override
	public boolean isNhaChinhBiPha() {
		return isNhaChinhBiPha;
	}
	@Override
	public void setTrangThaiNhaChinh(boolean status) {
		isNhaChinhBiPha = status;
	}
	private void loadClan_Owning(){
		for(int i = 0;i <Clan.V_ALL_CLAN.size();i++){
			Clan c = Clan.V_ALL_CLAN.get(i);
			if(c != null)
				if(c.v_map_owner.size()>0)
					for(int j = 0;j<c.v_map_owner.size();j++)
						if(mapId == c.v_map_owner.get(j))
							setClan_owning(c.clan_id);
		}
	}
	@Override
	public void doChangeMapOK(Char player, Message message) {
		if(player.changeMapOk)
			return;
		try{
		player.setTimeAvailable();
		player.changeMapOk=true;
		player.map.senddynamic_NPC(player);
		if(player.monsterQuest!=null){
			player.monsterQuest.map=player.map;
			player.monsterQuest.x=player.x;
			player.monsterQuest.y=player.y;
			player.sendMessage(Char.writeActorPos(player,player.monsterQuest));
		}
		if(player.map.mapId==0){
			for(int i=0;i<NPC_SERVER.size();i++){
				player.sendMessage(Char.writeActorPos(player,NPC_SERVER.get(i)));
			}
			for(int i=0;i<NPC_SERVER.size();i++){
				player.sendMessage(MessageCreator.createCharInfo(NPC_SERVER.get(i), player));
			}
		}
		if(player.getSession()!=null&&!player.getSession().isJ2ME()){
			for(int i=0;i<allDynamicEff.size();i++){
				DynamicEffMap ef=allDynamicEff.get(i);
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				eff.timeExist = System.currentTimeMillis()+ Char.timeExistEffLongDen;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop=ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
			player.sendMessage(MessageCreator.createMsgListNpcSell(player.getListIdNpcSell()));
		}
		if(isChienTruongDienRa){
			player.checkDanhHieuClan();
		}else{
			if(player.getTimeInNguHanhSon()>0){
				player.sendInfoTimeCountDown("NHS", Char.ID_TIME_NGU_HANH_SON, player.getTimeInNguHanhSon()/1000, 1, -1);
			}
		}
		if(player.getClan()!=null)
			player.getClan().sendTimeChiemKhu(player);
		player.sendMessage(Char.writeActorPos(player, player));
		player.sendToNearPlayer(Char.writeActorPos(player, player));// gui thong bao
		player.doChangeMapOk(true);
		player.map.doSendAllChar2NewChar(player);
		player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
		player.sendInfoChienTruong(-1);
		}catch(Exception e){
			e.printStackTrace();
		}
		
		player.checkFInishAllQuest();
		if(player.map.isMapMineral() && MapMineral.isChienTruongDienRa)
			return;
		try {
			if((Map.checkRcvXP||(Char.isAcountTest(player)&&Char.onOffTime180==1))&&player.isAlert){
				player.isAlert=false;
				if(player.timeThamdinh>=180){
					player.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã chơi được "+player.timeThamdinh+" phút. Bạn không thể chơi tiếp trong ngày hôm nay.", ""));
					try {
						Thread.sleep(5000);
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					player.getSession().disconnect(1001);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		try{
		player.setTimeAvailable();
		player.changeMapOk=true;
		if(player.getSession()!=null&&!player.getSession().isJ2ME()){
			for(int i=0;i<allDynamicEff.size();i++){
				DynamicEffMap ef=allDynamicEff.get(i);
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				eff.timeExist = System.currentTimeMillis()+ Char.timeExistEffLongDen;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop=ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
			player.sendMessage(MessageCreator.createMsgListNpcSell(player.getListIdNpcSell()));
		}
		player.nearMons.removeAllElements();
		player.nearChars.removeAllElements();
//		System.out.println("chuyen map ok: "+player.charname);
		if(player.isLogin||player.expReceiveUyThac>0&&!player.isUyThac){
			if(player.typeGiaiCuuDT == 3)
				player.typeGiaiCuuDT = -1;
			/*if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Con ma.";
				info.option.add("- Con ma sẽ biến mất đến hết 31/10/2018."); 
				player.allInfoalert.insertElementAt(info,0);	
			}*/
			
			if(player.canReceiveGiftLevel()){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Quà Cấp Độ.";
				info.option.add("- Nhanh chân đến Tiền Thiên Phú để nhận quà nhé."); 
				player.allInfoalert.insertElementAt(info,0);	
			}
			if(player.canReceiveDailyGift()>-1){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Quà Hàng Ngày.";
				info.option.add("- Nhanh chân đến Tiền Thiên Phú để nhận quà nhé."); 
				player.allInfoalert.insertElementAt(info,0);	
			}
			if(player.lvDetail.lv>=20&&player.nPlayerDefeat<10){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thách Đấu Hàng Ngày.";
				info.option.add("- Thách đấu thắng: "+player.nPlayerDefeat+"/10"); 
				player.allInfoalert.insertElementAt(info,0);
			}
			if(!isFinishLoiDai()){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Lôi Đài.";
				info.option.add("- Nhanh chân đến Trưởng môn để tham gia Lôi đài và giành lấy những phần quà giá trị cho mình."); 
				player.allInfoalert.insertElementAt(info,0);	
			}
			/*if(player.lvDetail.lv>=0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Đổi Tóc.";
				info.option.add("- Nhanh chân đến Bạch Mi để đổi cho mình kiểu tóc ưng ý nhất nhé."); 
				player.allInfoalert.insertElementAt(info,0);
			}*/
			if(Char.getTimeX2Server()>0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="X2 exp.";
				info.option.add("- Thời gian x2 exp còn lại là: "+Util5L.converSecon2hours(Char.getTimeX2Server())); 
				player.allInfoalert.insertElementAt(info,0);
			}
			if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Lật Hình.";
				info.option.add("- Tổng số lật hình: "+(TOTAL_LAT_HINH+"/10.000")); 
				player.allInfoalert.insertElementAt(info,0);
			}
			/*if(true){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thông Báo.";
				info.option.add("- Để hiểu về các chức năng game, hãy đến Bia Ghi Nhớ và chọn mục Hướng Dẫn nhé."); 
				player.allInfoalert.insertElementAt(info,0);	
			}*/
			if(player.firstNapMoney==0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Khuyến mãi.";
				info.option.add("- X2 thẻ nạp cho lần nạp đầu tiên. Nhanh chân đến Tiền Thiên Phú hoặc vào Menu nhanh để nạp nhé."); 
				player.allInfoalert.insertElementAt(info,0);
			}
			/*if(player.lvDetail.lv<=5){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thông báo";
				info.option.add("- Chào mừng các bạn đến với Ngũ Long Tranh Bá."); 
				info.option.add("- Phiên bản chính thức ra mắt ngày 26/5/2017, game dễ chơi, đề cao tính cộng đồng, PK đỉnh. Hãy mời bạn bè cùng chơi để tăng thêm nhiều lợi ích trong game và cùng trải nghiệm sự thú vị nhé.");
				player.allInfoalert.insertElementAt(info,0);
			}*/
			if(player.isCharAo()&&player.lvDetail.lv>=5){
				InfoAlertSystem info1=new InfoAlertSystem();
				info1.title="Xác thực tài khoản.";
				info1.option.add("- Nhân vật của bạn chưa Xác Thực tài khoản. Hãy đến gặp Bạch Mi để thực hiện điều này. Xác Thực giúp bảo vệ tài khoản và không bị mất nhân vật.");
				player.allInfoalert.insertElementAt(info1,0);
			}
			if(player.lvDetail.lv>=40/*&&player.nPlayerDefeat<10*/){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Truy sát Hùng Cảnh.";
				info.option.add("- Hùng Cảnh sẽ xuất hiện tại Vạn Kiếm Sơn Trang vào lúc 19h mỗi ngày");
				info.option.add("- Hãy đến Tuyết Sơn Trấn gặp Thu Thanh để tham gia Truy sát Hùng Cảnh.");
				player.allInfoalert.insertElementAt(info,0);
			}
			if(player.expReceiveUyThac>0){
				InfoAlertSystem info=new InfoAlertSystem();
				info.title="Thông tin uỷ thác.";
				info.option.add("- Nhận được "+player.expReceiveUyThac+" exp khi uỷ thác"); 
				info.option.add("- Nhận được "+player.xuuythac+" xu khi uỷ thác");
				player.allInfoalert.insertElementAt(info,0);	
				if(player.xuuythac>0){
					Database.instance.saveOrtherLog("", player.charname, "xu nhan dc khi uy thac "+player.xuuythac+" >> exp "+player.expReceiveUyThac, "xuuythac");
				}
			}
			player.expReceiveUyThac=0;
			player.xuuythac=0;
			MapPhoBan map=(MapPhoBan)RealController.mapList.get(65);
			if(MapPhoBan.playerInPhoBan.get(player.userID)!=null){
				short id=MapPhoBan.playerInPhoBan.get(player.userID);
				RegionPhoBan rg=(RegionPhoBan)map.getRegion(id);
				if(rg!=null){
					int time=rg.getRemainTime();
					if(time>5)
						player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.VUOT_AI,time, -1, Char.ID_TIME_PB,1,-1));
					
				}
			}
					
			/*if(player.titleAlert.size()>0){
				player.titleAlert.insertElementAt("Thông báo", 0);
				Vector<String>noidung=new Vector<String>();
				noidung.add("- Chào mừng bạn đến với Ngũ Long Tranh Bá.");
				noidung.add("- Close Beta Test sẽ bắt đầu từ 15h00 sáng 18/5/2017 đến 10h ngày 25/5/2017. Sau đó sẽ reset tất cả nhân vật và chuẩn bị ra bản chính thức.");
				noidung.add("- Top 10 nhân vật Lv cao nhất trong game khi ra mắt bản chính thức sẽ được gói quà tặng Close Beta Test.");
				player.subOption.insertElementAt(noidung, 0);
				if(player.isCharAo()&&player.lvDetail.lv>=5){
					player.titleAlert.insertElementAt("Xác thực tài khoản", 0);
					Vector<String>noidung1=new Vector<String>();
					noidung1.add("- Nhân vật của bạn chưa Xác Thực tài khoản. Hãy đến gặp Bạch Mi để thực hiện điều này. Xác Thực giúp bảo vệ tài khoản và không bị mất nhân vật.");
					player.subOption.insertElementAt(noidung1, 0);
				}
			}*/
//			player.sendMessage(MessageCreator.createListAlert("Hệ thống",player.titleAlert, player.subOption));
			MessageCreator.createListAlert(Text.SYSTEM,player.allInfoalert, player,-1);
			if(player.lvDetail.lv<20)
				player.sendMessage(MessageCreator.createMsgPopUp(MessageCreator.OK_CONFIRM_VIEW_INFO_GAME, 0, "Bạn có muốn tìm hiểu thông tin về các hoạt động đang có trong game không ?"));
//			if(player.item_gift_login.size()>0){
//				player.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", player.item_gift_login));
//				player.item_gift_login.removeAllElements();
//			}
			if(player.isHoTroTanThu){
				player.sendMessage(MessageCreator.createMsgTimeCountdown("",0,-1, Char.ID_HO_TRO_TAN_THU,0,405));
			}
			if(player.haveX3ByTime()){
				int time=(int)(player.timeUseX3ByTime-System.currentTimeMillis())/1000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X3,time, -1, Char.ID_TIME_X3_BY_TIME,1,319));
			}
			if(player.haveX2ByTime()){
				int time=(int)(player.timeUseX2ByTime-System.currentTimeMillis())/1000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X2,time, -1, Char.ID_TIME_X2_BY_TIME,1,-1));
			}
			if(player.haveX50ByTime()){
				int time=(int)(player.timeUseX50ByTime-System.currentTimeMillis())/1000;
				player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.X50,time, -1, Char.ID_TIME_X50_BY_TIME,1,-1));
			}
			if(player.haveKyUcLenh()){
				int time=(int)(player.TimeUseItemReturn2Map-System.currentTimeMillis())/1000;
				if(time>1)
				player.sendMessage(MessageCreator.createMsgTimeCountdown("Kí ức lệnh",time, -1, Char.ID_TIME_KY_UC_LENH,1,672));
			}
			if(player.idThucAn>0&&System.currentTimeMillis()-player.timeUseThucAn<0){
				int time=(int)(player.timeUseThucAn-System.currentTimeMillis())/1000;
				ItemTemplate it=All_ITEM_TEMPLATE.get(player.idThucAn);
				player.sendMessage(MessageCreator.createMsgTimeCountdown(it.name,time, -1, Char.ID_TIME_THUC_AN,1,-1));
			}
			if(player.getTimeInNguHanhSon()>0){
				player.sendInfoTimeCountDown("NHS", Char.ID_TIME_NGU_HANH_SON, player.getTimeInNguHanhSon()/1000, 1, -1);
			}
			if(player.haveClanSkill()){
				player.sendTimeClanSkill();
			}
			player.isLogin=false;
			if(player.idDanhHieu>-1||player.danhhieuCT>-1){
				player.doSetDanhHieu2Client(true);
			}
			player.doSendEffPetItem();
			if(player.pointPk>0){
				player.pk=6;
				player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
				player.sendToNearPlayer(MessageCreator.createMsgChangeTypePk(player));
			}
			// add qua 20/10 cho char nu
			if(player.gender==Char.GENDER_NU&&player.receiveGift2010==0&&Char.getDayOpen(0).equals("2017-10-20")){
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_VANG));
				if(player.addItem(it)){
					player.receiveGift2010=1;
					Database.instance.saveOrtherLog("", player.charname, "nhan qua 20/10", "qua2010");
					player.sendMessage(MessageCreator.createServerNotifyWhite("Bạn nhận được quà 20/10 là 1 Rương Vàng. Chúc bạn ngày 20/10 luôn vui vẻ, mạnh khoẻ và hạnh phúc."));
					player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
				}
			}
			if(player.firstNapMoney==0){
				String kq=Database.instance.getFirstNap(player);
				if(!kq.equals("")){
					player.sendMessage(MessageCreator.createServerNotifyWhite(kq));
					player.firstNapMoney=1;
					Database.instance.saveAllLog("", player.getName(), kq, "firstx2");
					player.sendMessage(MessageCreator.createCharInventoryMessage(player, ""));
					Database.instance.saveChar(player, false);
//					Logdata.allCharsave.add(player);
				}
			}
			player.doReceiveGiftLogin();
			player.doAddEffectPhapBao();
			player.checkMonsterVantieuLogin();
			if(player.timeDuoiMa > 0){
				player.sendInfoTimeCountDown("Đuổi ma", Char.ID_CD_DUOI_MA,player.timeDuoiMa*60, 1, -1);
			}
			if(player.allItem[Char.PLACE_WEARING][Char.POS_LB_HO_VE]!=null){
				player.doUseLbHoVe(player.allItem[Char.PLACE_WEARING][Char.POS_LB_HO_VE]);
			}
		}
		player.sendMessage(Char.writeActorPos(player, player));
		player.sendToNearPlayer(Char.writeActorPos(player, player));// gui thong bao
		player.checkInitCapCha();
		player.map.doSendAllChar2NewChar(player);
		player.sendMessage(MessageCreator.createMsgChangeTypePk(player));
		player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		if(MapMineral.startChienTruongBang&&player.teamCT>-1){
			player.sendInfoChienTruong(-1);
		}
		if (player.map.isMapMineral() && MapMineral.isChienTruongDienRa) {
			// checkDanhHieuClan();
			CharChientruong cct = ChienTruongBang.hMemberCT.get(player.userID);
			if(cct!=null){
				cct.timeBattu=System.currentTimeMillis()+5000;
			}
		}
		if(player.getClan()!=null)
			player.getClan().sendTimeChiemKhu(player);
		}catch(Exception e){
			e.printStackTrace();
		}
		if(EventNoel.isEventNoel()&&player.getSession()!=null&&!player.getSession().isJ2ME()){
			player.sendMessage(MessageCreator.createMsgWeather(2, 99,20000));
		}
		player.sendTimeTienDanTet();
		player.sendTimeCayNeu();
		player.sendInfoUyThac();
		
	}
	@Override
	public void doChangeTypePk(Char player, Message msg) {
	}
	@Override
	protected byte getCurrentTruPhu(int id) {
		return ((RegionMineral)ALL_REGION.get(id)).numberTruPhu;
	}
	public static long timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(30*60000,90*60000);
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
}
