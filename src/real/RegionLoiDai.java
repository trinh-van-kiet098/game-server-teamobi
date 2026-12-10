package real;

import java.util.Vector;

import data.CharThiDau;
import data.Database;
import data.NameOptionItem;
import data.Text;

public class RegionLoiDai extends Region{
	Vector<Char> playerView = new Vector<Char>();
	String name1="";
	String name2="";
	long timeStart = 0,timeLive = System.currentTimeMillis() + 6 * 60000;
	byte countWin[]={0,0};
	public byte idNhom=0;
	public RegionLoiDai(Map m, int id) {
		super(m, id);
	
	}
	@Override
	public void setTimeStart(int second) {
		timeStart = System.currentTimeMillis() + second * 1000;
	}

	@Override
	public boolean isEnd() {
		if ((isFinish && timeStart > 0 && System.currentTimeMillis() - timeStart >= 0)||
				(timeStart > 0 && System.currentTimeMillis() - timeStart >= 0)||
				(System.currentTimeMillis() - timeLive >= 0))
			return true;
		return super.isEnd();
	}
	@Override
	public void freeAllData() {
		// System.out.println("XONG FREE DATA REGION THACH DAU");
		boolean isDraw=false;
		String nameWin=null; 
		if(!isFinish){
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
		}
		
		try {
			String info="";
			String name="";
			boolean savelog=false;
			while (players.size() > 0) {
				Char p = players.remove(0);
				info+=p.charname;
				name+=p.charname+"_";
				p.name_char_loi_dai = null;
				p.hp = p.getMaxHp();
				p.setMp(p.getMaxMp());
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
						"freeAllData regionloidai",-1));
				int pos[][]={
						{21,44},
						{28,44},
						{24,46},
						{13,40},
						{8,29},
						{12,23},
						{27,20},
						{35,16},
						{36,20}
				};
				int index=Map.r.nextInt(pos.length);
				map.move2Map(p, pos[index][0], pos[index][1], 50, -1);
//				map.move2Map(p, p.oldX, p.oldY, p.oldMapid, 0);
				p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.THACH_DAU, 0, -1, Char.ID_COUNT_DOWN_THACH_DAU,1,-1));
				p.oldMapid = -1;
				try {
					CharThiDau cthidau=Map.ALL_CHAR_LOI_DAI.get(p.nhomThidau).get(p.charDBID);
					if(isDraw){
						cthidau.point++;
						Database.instance.doAddCharThachDau(cthidau, cthidau.nhom,true);
						p.sendMessage(MessageCreator.createServerNotifyWhite("Trận đấu của bạn đã hoà"));
						info+=" "+cthidau.point+" hoà ";
						savelog=true;
					}else if(nameWin!=null){
						if(p.charname.equals(nameWin)){
//							CharThiDau cthidau=Map.ALL_CHAR_LOI_DAI.get(p.nhomThidau).get(p.charDBID);
							cthidau.point+=3;
							Database.instance.doAddCharThachDau(cthidau, cthidau.nhom,true);
							p.sendMessage(MessageCreator.createServerNotifyWhite(p.charname+" chiến thắng"));
							info+=" "+cthidau.point+" thắng ";
							savelog=true;
							p.doAddPointHoatDong(150);
						} 
					}
					
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			if(savelog){
				try {
					String data[]=Char.split(name.substring(0,name.length()-1),"_");
					if(data.length>1){
						Database.instance.saveLogSell(data[0], data[1], info, "ketqualoidai");
					}
					
				} catch (Exception e) {
				}
//				Database.instance.saveOrtherLog(table, charname, info, action);
			}
			System.out.println("THONG TIN KHI FREEDATA LOIDAI: "+info);
			while (playerView.size() > 0) {
				Char p = playerView.remove(0);
				map.move2Map(p, p.oldX, p.oldY, p.oldMapid, -1);
				p.oldMapid = -1;
			}
			
		} catch (Exception e) {
		}
		map.removeRegion(idRegion);
	}

	boolean isFinish = false;

	@Override
	public void checkDieByPosionLoidai(LiveActor cDie) {
		
	}
	@Override
	public boolean isStartVanDau() {
		return canAttack();
	}
	byte van=1;
	boolean checking=false;
	@Override
	public void isFinish(LiveActor die,boolean isExit) {
		if (!isFinish&&!checking) {
			// System.out.println("KET THUC CHO 5s");
			checking=true;
			van++;
			synchronized(players){
				for (int i = 0; i < players.size(); i++) {
					Char p=players.get(i);
					if(p.id!=die.id){
						if(!isExit){
							countWin[i]++;
							try {
								Map.addXPForCharNoItem(p, 10000, false);
							} catch (Exception e) {
							}
						}else {
							countWin[i]=2;
							try {
								Map.addXPForCharNoItem(p, 10000, false);
							} catch (Exception e) {
							}
						}
						break;
					}
				}
				if(countWin[0]<2&&countWin[1]<2){
					// gui thong tin chuan bi
					for (int i = 0; i < players.size(); i++) {
						players.get(i).sendMessage(MessageCreator.createMsgTimeCountdown("Ván "+van+" bắt đầu sau", 10, -1,
								Char.ID_TIME_COUNT_CHO_LOI_DAI,1,-1));
						if(players.get(i).id==die.id){// hoi lai mau cho nguoi da chet
							players.get(i).hp=players.get(i).maxhp;
						}
						players.get(i).sendMessage(MessageCreator.createMsgUpdateMpHp(players.get(i), 0, 0, NameOptionItem.COLOR_ITEM_WHITE, "",
								"hoi sinh khi ket thuc 1 van regionloidai",-1));
					}
					checking=false;
					timeWaitStart=System.currentTimeMillis()+10000;// cho 10s moi dc tiep tuc
					return;
				}
				timeStart = System.currentTimeMillis() + 15000;
				isFinish = true;
				String info = "";
				Char pWin = null;
				int lvLose = 0;
				String point[]={"",""};
				for (int i = 0; i < players.size(); i++) {
					players.get(i).name_char_loi_dai = null;
					Char p = players.get(i);
//					if (players.get(i).id != die.id) {
					CharThiDau cthidau=Map.ALL_CHAR_LOI_DAI.get(p.nhomThidau).get(p.charDBID);
					if(countWin[i]>=2){
						info += players.get(i).charname + " chiến thắng";
						pWin = players.get(i);
						p.hpItemCanUse = 0;
						try {
							cthidau.point+=3;
							Database.instance.doAddCharThachDau(cthidau, cthidau.nhom,true);
							p.doAddPointHoatDong(150);
						} catch (Exception e) {
						}
						try {
							Map.addXPForCharNoItem(p, 20000, false);
						} catch (Exception e) {
						}
					} else {
						lvLose = players.get(i).lvDetail.lv;
						try {
							if(!isExit&&countWin[0]!=countWin[1])
								Map.addXPForCharNoItem(p, 10000, false);
						} catch (Exception e) {
						}
					}
					if(p!=null&&cthidau!=null){
						try {
							System.out.println("KET THUC : "+p+" >>> "+cthidau);
							point[i]=p.charname+" "+cthidau.point;
						} catch (Exception e) {
						}
					}else{
						System.out.println("ISHNIHS CO CAI NULL "+p+" > "+cthidau);
					}
					players.get(i).sendMessage(MessageCreator.createMsgUpdateMpHp(players.get(i), 0, 0,
							NameOptionItem.COLOR_ITEM_WHITE, "", "isfinishchar regionloidai",-1));
				}
				map.sendAllPlayerInRegion(MessageCreator.createServerNotifyWhite(info), idRegion);
				// save log ket qua cho nay
				Database.instance.saveLogSell(name1, name2, info+" _ "+point[0]+" "+point[1], "ketqualoidai");
			}
		}
	}

	@Override
	public void update() {
		int size = players.size(), k = 0;
		while (k < size) {
			try {

				Char p = players.get(k);
				if ((p.map == null || p.getSession() == null) && p.isBot == -1) {
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId) && p.isBot == -1) {
					players.remove(k);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1) {
					p.exit = true;
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				// System.out.println(p.charname+" UPDATE REGION THACHDAU :
				// "+p.changeMapOk);
				 p.update();
				k++;
			} catch (Exception e) {
				break;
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
			// TODO: handle exception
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
		if (p.name_char_loi_dai != null) {
			if (!isFinish){
				isFinish(p,true);
			}
			p.name_char_loi_dai=null;
			players.remove(p);
			
		} else {
			playerView.remove(p);
		}
	}

	@Override
	public void playerJoin(Char p) {
		if (p.name_char_loi_dai != null) {
			players.add(p);
			if (players.size() == 2){
				start();
			}
			idNhom=p.nhomThidau;
			p.doAddPointHoatDong(50);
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
		/*for(int i=0;i<allCharChange.size();i++){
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
					info.p1.map.move2Map(info.p1, 32, 12, Map.ID_MAP_LOI_DAI, info.idRegion);
					info.p2.map.move2Map(info.p2, 18, 12, Map.ID_MAP_LOI_DAI, info.idRegion);
				} catch (Exception e) {
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			allInfoThachDau.removeAllElements();
		} catch (Exception e) {
		}*/
	}
	@Override
	public boolean canAttack() {
		return System.currentTimeMillis()-timeWaitStart>=0&&!isFinish;
	}
}
