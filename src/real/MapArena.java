package real;

import java.util.Calendar;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import data.NpcNotify;

public class MapArena extends Map {
	public MapArena() {
	}
	public MapArena(int idMap, int idMapLoad, String name) {
		super(idMap,idMapLoad,name);
	}
	public MapArena(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	@Override
	public boolean isMapArena() {
		return true;
	}
	
	public static Hashtable<Integer,int[]> hPlayerJoin = new Hashtable<Integer,int[]>();
	public static boolean isTimeRegDTBANG = false;
	public static long timeAlert = 0;
	public static boolean isStartClanArena = false;
	private static long timeNpcNotify;
	public static Vector<NpcNotify>allNotify=new Vector<NpcNotify>();
	public static Vector<int[]> clanReg = new Vector<int[]>();
	static boolean timeChiaCap = false;
	@Override
	public void run() {
//		Thread.currentThread().setName("Thread dau truong bang");
//		int count=0;
//		while(!AdminHandler.isStopServer){
//			try{
//				while (RealController.savingChar) {
//					Thread.sleep(100);
//				}
//				Calendar cl = Calendar.getInstance();
//				int iHour = cl.get(Calendar.HOUR_OF_DAY);
//				int iMinute = cl.get(Calendar.MINUTE);
//				if(timeRegClanArena()){
//					if(iMinute % 5 == 0 && System.currentTimeMillis() - timeAlert > 60000){
//						timeAlert = System.currentTimeMillis();
//						sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Báo danh đấu trường bang hội kết thúc trong"+(60-iMinute)+" phút nữa.Các bang hội hãy nhanh chân đăng ký và sẵn sàng tham chiến."));
//					}
//				}else if(timePrepareClanArena()){		
//					while(clanReg.size()>2){
//						int idRegion = initRegionArena();
//						int[] infoClan1 = clanReg.remove(r.nextInt(clanReg.size()));
//						int[] info = new int[2];
//						for(int i = 1;i<infoClan1.length;i++){
//							info[0] = idRegion;
//							info[1] = 0;
//							hPlayerJoin.put(infoClan1[i],info);
//						}
//						int[] infoClan2 = clanReg.remove(r.nextInt(clanReg.size()));
//						for(int i = 1;i<infoClan2.length;i++){
//							info[0] = idRegion;
//							info[1] = 1;
//							hPlayerJoin.put(infoClan2[i],info);
//						}
//					}
//					if(clanReg.size()>0){
//						try {
//							Clan c = Clan.ALL_CLAN.get(clanReg.get(0)[0]);
//							c.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Chiến thắng khi không tìm được đối thủ"));
////							Database.instance.saveOrtherLog("", p.charname, "chien thang khi khong tim dc doi thu", "ketqualoidai");
//						} catch (Exception e) {
//							e.printStackTrace();
//						}
//					}
//				}
//			}catch (Exception e) {
//			}
//			try {
//				Thread.sleep(10000);
//			} catch (InterruptedException e) {
//			}
//			try {
//				if(count%18==0){
//					String info=checkTimeOpenHaiQua();
//					if(!info.equals("")){
//						NpcNotify npc = new NpcNotify(RequestNPCInfoHandler.NPC_BACH_MI, info);
//						allNotify.add(npc);
//					}
//				}
//				count++;
//				if(System.currentTimeMillis()-timeNpcNotify>0&& allNotify.size()!=0){
//					try{
//						Map map=RealController.mapList.get(0);
//						NpcNotify notify = allNotify.remove(0);
//						if(notify!=null){
//							for(int i=0;i<map.ALL_REGION.size();i++){
//								Region rg=map.ALL_REGION.get(i);
//								Vector<Char>allchar=rg.getAllPlayer();
//								for(int j=0;j<allchar.size();j++){
//									if(!allchar.get(j).isCharBot()){
//										allchar.get(j).sendMessage(MessageCreator.createMsgChat(notify.idNpc,notify.content, Actor.CAT_PLAYER));
//									}
//								}
//							}
//						}
//						timeNpcNotify = System.currentTimeMillis() + 3000;
//					}
//					catch(Exception e){
//						e.printStackTrace();
//					}
//				}
//			} catch (Exception e) {
//			}
//		}
//	
	}
	
	private void loadNha(){
		
	}
	
	@Override
	public boolean playerJoin(Char player, int region) {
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
	@Override
	public Region getRegion(int idRegion) {
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==idRegion)
				return ALL_REGION.get(i);
		}
		return null;
	}
	public int initRegionArena(){
		return createNewRegion();
	}
	private synchronized int createNewRegion(){
		ID_REGION=(short)((ID_REGION+1)%32000);
		Region rg=new RegionArena(this,ID_REGION);
		ALL_REGION.add(rg);
		loadMonster(rg.idRegion);
		return rg.idRegion;
	}
	public static boolean timeRegClanArena(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		return iHour == 11  && iMinute > 30 || isTimeRegDTBANG;
	}
	public static boolean timePrepareClanArena(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		return iHour == 12 && iMinute < 5 || timeChiaCap;
	}
	
	public static boolean timeClanArena(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		if(iHour == 12)
			return iMinute >= 5;
		if(iHour == 13)
			return iMinute < 30;
		return isStartClanArena;
	}
	public String checkTimeOpenHaiQua(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		String info="";
		return info;
	}
}
