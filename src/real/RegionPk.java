package real;

import java.util.Vector;

import data.CharInfo;
import data.Database;
import data.NameOptionItem;
import data.Text;
import data.TopInfo;

public class RegionPk extends Region {
	// thach dau thang 1 tran tai rank thuong se dc 100* do lech level
	// thach dau thang 1 tran tai rank dong se dc 1.000* do lech level
	// thach dau thang 1 tran tai rank bac se dc 3.000* do lech level
	// thach dau thang 1 tran tai rank vang se dc 10.000* do lech level
	Vector<Char> playerView = new Vector<Char>();
	String name1="";
	String name2="";
	long timeStart = 0,timeLive=System.currentTimeMillis()+5*60000;
	byte countWin[]={0,0};
	public int pointLeoRank=0;// diem cua nhan ban thach dau voi minh
	public int pointLeoRankMe=0;// diem cua minh
	int idCharDbIDBot=-1;
	public RegionPk(Map m, int id) {
		super(m, id);
	
	}
	@Override
	public void setTimeStart(int second) {
		timeStart = System.currentTimeMillis() + second * 1000;
	}

	@Override
	public boolean isEnd() {
		if ((isFinish && timeStart > 0 && System.currentTimeMillis() - timeStart >= 0)||(timeStart > 0 && System.currentTimeMillis() - timeStart >= 0)||System.currentTimeMillis()-timeLive>=0){
			return true;
		}
		return super.isEnd();
	}
	@Override
	public void freeAllData() {
		// System.out.println("XONG FREE DATA REGION THACH DAU");
		boolean isDraw=false;
		String nameWin=null;
		int deltaPoint=getDeltaPointWinLose();
		int point=30+deltaPoint;
		if(pointLeoRankMe>pointLeoRank){
			point=30-deltaPoint;
		}
		if(!isFinish){
			try {
				if(countWin[0]<2&&countWin[1]<2){
					if(countWin[0]==countWin[1])
						isDraw=true;
					else{
						if(players.size()>1){
							if(countWin[0]>countWin[1])
								nameWin=players.get(0).charname;
							else if(countWin[0]<countWin[1])
								nameWin=players.get(1).charname;
						}
					}
				}
			} catch (Exception e) {
			}
		}
		try {
			String info="";
			String name="";
			String infoSend="";
			boolean savelog=true;
			while (players.size() > 0) {
				Char p = players.remove(0);
				if(p.isCharBot()){
					idCharDbIDBot=p.charDBID;
//					CharManager.instance.remove(p);
					p.putIDChar2IDGen();
					p.setCharBotDie();
					CharInfo c=TopInfo.ALL_CHAR.get(p.charDBID);
					c.isPK=false;
				}
				info+=p.charname+"_";
				name+=p.charname+"_";
				p.hp = p.getMaxHp();
				p.setMp(p.getMaxMp());
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
						"freeAllData regionpk",-1));
				if(!p.isCharBot())
					map.move2Map(p, p.oldX, p.oldY, p.oldMapid, -1);
				p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.THACH_DAU, 0, -1, Char.ID_COUNT_DOWN_THACH_DAU,1,-1));
				p.oldMapid = -1;
				try {
					if(isDraw){
						p.sendMessage(MessageCreator.createServerNotifyWhite("Trận đấu của bạn đã hoà"));
						info+="  hoà ";
						if(!p.isCharBot()){//hoa
							p.luot_pk=0;
							CharInfo cinfo=TopInfo.ALL_CHAR.get(idCharDbIDBot);
							cinfo.listPkWin.put(p.charDBID, System.currentTimeMillis()+120000);// cho 120s moi co the thach dau lai ng minh thua
						}
					}else if(nameWin!=null){
						if(p.charname.equals(nameWin)){
							p.sendMessage(MessageCreator.createServerNotifyWhite(p.charname+" chiến thắng"));
							info+=" thắng ";
							if(!p.isCharBot()){// minh thang
								CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
								cinfo.addPointRank(point);
								info+=" nhan dc "+point+" diem";
								p.setChestPk();
								infoSend="Chúc mừng bạn đã thắng và nhận được "+point+" điểm";
								p.sendMessage(MessageCreator.createServerNotifyWhite(infoSend));
//								TopInfo.switchRank(pointLeoRank, cinfo.pointLeoRank, cinfo.idRank/*type==CharInfo.TYPE_RANK_SERVER?p.classID:5*/);
							}else{// bot thang chi nhan dc 1/2 diem point
								CharInfo cinfo=TopInfo.ALL_CHAR.get(idCharDbIDBot);
								cinfo.addPointRank(point/2);
								info+=" nhan dc "+point/2+" diem";
							}
							
						}else{// minh thua
							if(!p.isCharBot()){
								p.luot_pk=0;
								CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
								cinfo.addPointRank(-point);
								info+="tru "+point+" diem";
								infoSend="Bạn đã thua và bị trừ "+point+" điểm";
								p.sendMessage(MessageCreator.createServerNotifyWhite(infoSend));
							}else{// char bot thua
								CharInfo cinfo=TopInfo.ALL_CHAR.get(idCharDbIDBot);
								cinfo.addPointRank(-point/2);
								info+="tru "+(point/2)+" diem";
							}
						}
					}
					
				} catch (Exception e) {
				}
				p.name_char_PK = null;
			}
			if(savelog){
				try {
					String data[]=Char.split(name.substring(0,name.length()-1),"_");
					if(data.length>1){
						Database.instance.saveLogSell(data[1], data[0], info+" > pointme: "+pointLeoRankMe+" > pointnhanban: "+pointLeoRank, "ketquapk");
					}
					
				} catch (Exception e) {
				}
//				Database.instance.saveOrtherLog(table, charname, info, action);
			}
			System.out.println("THONG TIN KHI FREEDATA LOIDAI: "+info);
			/*while (playerView.size() > 0) {
				Char p = playerView.remove(0);
				map.move2Map(p, p.oldX, p.oldY, p.oldMapid, -1);
				p.oldMapid = -1;
			}*/
			
		} catch (Exception e) {
		}
		map.removeRegion(idRegion);
		map.removeRegion(this);
	}
	boolean isFinish = false;
	byte van=1;
	boolean checking=false;
	@Override
	public void isFinish(LiveActor die,boolean isExit) {
		if (!isFinish&&!checking) {
			checking=true;
			if(canAttack()||isExit)
			van++;
			int deltaPoint=getDeltaPointWinLose();
			int point=30+deltaPoint;
			if(pointLeoRankMe>pointLeoRank){
				point=30-deltaPoint;
			}
			/*synchronized(players)*/{
				if(canAttack()||isExit)
				for (int i = 0; i < players.size(); i++) {
					Char p=players.get(i);
					if(p.id!=die.id){
						CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
						if(!isExit){
							countWin[i]++;
							try {
								if(cinfo.totalBattle>0)
								Map.addXPForCharNoItem(p, 10000, false);
							} catch (Exception e) {
							}
						}else {
							countWin[i]=2;
							try {
								if(cinfo.totalBattle>0)
									Map.addXPForCharNoItem(p, 10000, false);
							} catch (Exception e) {
							}
						}
						if(i==0){// ng dc tinh thang la minh
							p.setCrowChestPk(1);
						}
						break;
					}
				}
				
				if(countWin[0]<2&&countWin[1]<2){
					// gui thong tin chuan bi
					for (int i = 0; i < players.size(); i++) {
						players.get(i).sendMessage(MessageCreator.createMsgTimeCountdown("Ván "+van+" bắt đầu sau", 10, -1,
								Char.ID_TIME_COUNT_CHO_LOI_DAI,1,-1));
						
						players.get(i).sendMessage(MessageCreator.createMsgUpdateMpHp(players.get(i), 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
								"hoi sinh khi ket thuc 1 van regionpk",-1));
					}
					checking=false;
					timeWaitStart=System.currentTimeMillis()+10000;// cho 10s moi dc tiep tuc
					return;
				}
				timeStart = System.currentTimeMillis() + 15000;
				isFinish = true;
				String info = "",infoSend="";
				
				Char pWin = null;
				int lvLose = 0;
				for (int i = 0; i < players.size(); i++) {
					players.get(i).name_char_PK = null;
					Char p = players.get(i);
					if(p.isCharBot()){
						p.setCharBotDie();
					}
//					if (players.get(i).id != die.id) {
					CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(countWin[i]>=2){
						info += players.get(i).charname + " chiến thắng";
						pWin = players.get(i);
						p.hpItemCanUse = 0;
						try {
							if(cinfo.totalBattle>0)
							Map.addXPForCharNoItem(p, 20000, false);
						} catch (Exception e) {
						}
						if(!p.isCharBot()){// minh thang
							cinfo.addPointRank(point);
							info+=" nhan dc "+point+" diem";
							p.setChestPk();
							infoSend="Chúc mừng bạn đã thắng và nhận được "+point+" điểm";
//							TopInfo.switchRank(pointLeoRank, cinfo.pointLeoRank, cinfo.idRank/*type==CharInfo.TYPE_RANK_SERVER?p.classID:5*/);
						}else{// bot thang chi nhan dc 1/2 diem point
							cinfo.addPointRank(point/2);
							info+=" nhan dc "+point/2+" diem";
						}
					} else {
						if(!p.isCharBot()){// minh thua
							p.luot_pk=0;
							cinfo.addPointRank(-point);
							info+=" tru "+point+" diem";
							infoSend="Bạn đã thua và bị trừ "+point+" điểm";
//							CharInfo cinfo=TopInfo.ALL_CHAR.get(idCharDbIDBot);
//							cinfo.listPkWin.put(p.charDBID, System.currentTimeMillis()+120000);// cho 120s moi co the thach dau lai ng minh thua
						}else {// bot thua
							cinfo.addPointRank(-point/2);
							info+=" tru "+(point/2)+" diem";
						}
						lvLose = players.get(i).lvDetail.lv;
						try {
							if(!isExit&&countWin[0]!=countWin[1]&&cinfo.totalBattle>0)
								Map.addXPForCharNoItem(p, 10000, false);
						} catch (Exception e) {
						}
					}
					players.get(i).sendMessage(MessageCreator.createMsgUpdateMpHp(players.get(i), 0, 0,
							NameOptionItem.COLOR_ITEM_WHITE, "", "isfinishchar regionpk",-1));
				}
				map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite(infoSend), idRegion);
				// save log ket qua cho nay
				Database.instance.saveLogSell(name2, name1, info+" > pointme: "+pointLeoRankMe+" > pointnhanban: "+pointLeoRank, "ketquapk");
			}
		}
	}

	@Override
	public void update() {
		int size = players.size(), k = 0;
		while (k < size) {
			try {

				Char p = players.get(k);
				if(!p.isCharBot()){
					p.update();
				}
				k++;
			} catch (Exception e) {
			}
		}
		for (int i = 0; i < playerView.size(); i++) {
			try {
				Char p = playerView.get(i);
				if ((p.map == null || p.getSession() == null) && p.isBot == -1) {
					players.remove(i);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId) && p.isBot == -1) {
					players.remove(i);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1) {
					p.exit = true;
					players.remove(i);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				 p.update();
			} catch (Exception e) {
			}
		}
		doChangeAllChar2NewMap();
	}
	static short idEff_Huy[]={EffectManager.EFF_PHAN_DON,EffectManager.EFF_HOI_MP_HP,EffectManager.EFF_UP_MP_HP_PC,EffectManager.EFF_TANG_ST_HE};
//	EffectManager.EFF_PHAN_DON||eff.id==EffectManager.EFF_HOI_MP_HP||eff.id==EffectManager.EFF_UP_MP_HP_PC||eff.id==EffectManager.EFF_TANG_ST_HE
	public long timeWaitStart=0;
	public int type;
	public void start() {// goi khi region du 2 ng tham gia
		setTimeStart(5 * 60);
		timeWaitStart=System.currentTimeMillis()+10000;
		for (int i = 0; i < players.size(); i++) {
			try {
				if(players.get(i).hp<=0){
					players.get(i).hp=players.get(i).getMaxHp();
					players.get(i).sendMessage(MessageCreator.createMsgUpdateMpHp(players.get(i), 0, 0, 0, "", "", -1));
				}
				for(int j=0;j<idEff_Huy.length;j++){
					players.get(i).doHuyEff(idEff_Huy[j]);
				}
				// huy toan bo eff buff truoc do
				
				players.get(i).sendMessage(MessageCreator.createMsgTimeCountdown(Text.THACH_DAU, 5 * 60, -1,
						Char.ID_COUNT_DOWN_THACH_DAU,1,-1));
				players.get(i).sendMessage(MessageCreator.createMsgTimeCountdown("Ván "+van+" bắt đầu sau", 10, -1,
						Char.ID_TIME_COUNT_CHO_LOI_DAI,1,-1));
			} catch (Exception e) {
			}
		}
		try {
			name1=players.get(0).charname;
			name2=players.get(1).charname;
		} catch (Exception e) {
		}
	}

	@Override
	public Vector<Char> getAllPlayer() {
		Vector<Char> pl = new Vector<Char>();
		for (int i = 0; i < players.size(); i++) {
			pl.add(players.get(i));
		}
		for (int i = 0; i < playerView.size(); i++) {
			pl.add(playerView.get(i));
		}
		// System.out.println("TONG SO CHAR TRONG REGIONTHACHDAU: "+pl.size());
		return pl;
	}

	@Override
	public void removePlayer(Char p) {
		if (p.name_char_PK != null) {
			if (!isFinish){
				isFinish(p,true);
			}
			p.name_char_PK=null;
			players.remove(p);
			try {
				if(p.isCharBot()){
					p.putIDChar2IDGen();
					CharInfo c=TopInfo.ALL_CHAR.get(p.charDBID);
					c.isPK=false;
				}else{
					p.sendMessage(MessageCreator.createMsgTimeCountdown(pointLeoRankMe+" - "+pointLeoRank,1, -1, Char.ID_DIEM_THACH_DAU_PK,0, -1));
					CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(cinfo.totalBattle>0)
						cinfo.totalBattle--;
				}
			} catch (Exception e) {
			}
		} else {
			playerView.remove(p);
		}
	}
	public int getDeltaPointWinLose(){
		int vl=Map.abs(pointLeoRank-pointLeoRankMe)/10;
		if(Map.abs(pointLeoRank-pointLeoRankMe)%10>5){
			vl++;
		}
		if(vl>15)
			vl=15;
		return vl;
	}
	@Override
	public void playerJoin(Char p) {
		if (p.name_char_PK != null) {
			players.add(p);
			if(p.isCharBot()){
				idCharDbIDBot=p.charDBID;
			}else{// me
				CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
				pointLeoRankMe=cinfo.pointLeoRank;
			}
			if (players.size() == 2){
				start();
			}
		} else {
			playerView.add(p);
		}
	}

	@Override
	public void addPlayerViewer(Char p) {
		super.addPlayerViewer(p);
	}

	@Override
	public boolean isFull() {
		return false;
	}
	public void doChangeAllChar2NewMap(){
	}
	@Override
	public boolean isStartVanDau() {
		return canAttack();
	}
	@Override
	public boolean canAttack() {
		return System.currentTimeMillis()-timeWaitStart>=0&&!isFinish;
	}
	@Override
	public boolean isRegionPk() {
		return true;
	}
}
