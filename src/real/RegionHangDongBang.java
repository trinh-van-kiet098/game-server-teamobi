package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Collection;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;
import data.Database;
import data.Text;

public class RegionHangDongBang extends Region {

	byte wave=0;
	boolean isStart=false;
	public short rangeDestroy=5;
	public boolean isGateOpen=false;
	public boolean receiveExp=true;
	public boolean isSelectGate[]={false,false,false,false,false,false,false,false};
	public RegionHangDongBang(Map m, int id) {
		super(m, id);
	}
	long timechuyenmap=0;
	@Override
	public void update() {
		if (AdminHandler.isStopServer)
			return;
//		if (players.size() > 0 || isStartChienTruong) {
			Collection<LiveActor> listmonster = monsters.values();
			for (LiveActor mt : listmonster) {
				try {
					mt.update();
					if (players.size() > 0) {
						if (!mt.isDead || mt.isMineMonter()) {
							Vector<LiveActor> resetMove = new Vector<LiveActor>();
							Vector<LiveActor> target=new Vector<LiveActor>();
							for (int i = 0; i < players.size(); i++) {
								try {
									Char p = players.get(i);
									if(p.isBot!=-1)
										continue;
									if (p.changeMapOk  && !p.isCharBot()
											&& (!p.nearMons.contains(mt.id) && p.near(mt, (p.getSession().isPC()?800:320)) || mt.isBoss()||mt.isMinion())) {
										if (mt.isBoss()||mt.isMinion()) {
											if (mt.moved || !p.nearMons.contains(mt)||mt.isMinion()) {
												Message mm = new Message(CMD_SERVER.MOVE);
												p.sendMessage(Char.writeActorPos(p, mt));
											}
										} else {
											Message mm = new Message(CMD_SERVER.MOVE);
											p.sendMessage(Char.writeActorPos(p, mt));
										}
										if (!p.nearMons.contains(mt))
											p.nearMons.add(mt.id);

									}
									if (mt.isBoss())
										resetMove.add(mt);
									if (p.changeMapOk && (p.near(mt, mt.getRangeAttack()))) {
										if (p.hp > 0 && !p.beAttack && mt.getTarget() == null && mt.isActive()
												&& !p.isAdmin && !p.isInvisible) {
											target.add(p);
										}
									}
								} catch (Exception e) {
									e.printStackTrace();
								}
							}
							if (mt.getTarget() == null&&target.size()>0) {
								mt.setTarget(target.get(Map.r.nextInt(target.size())));
							}
							for (int i = 0; i < resetMove.size(); i++) {
								resetMove.get(i).moved = false;
							}

						}else if(mt.isDead||mt.hp<0){
							monstersTemp.add(mt.id);
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			for (int i = 0; i < monstersTemp.size(); i++) {
				try {
					short id = monstersTemp.get(i);
					monsters.remove(id);
				} catch (Exception e) {
				}
			}
			monstersTemp.removeAllElements();
			for(int i = 0;i<minions.size();i++){
				addMonster(minions.get(i).id, minions.get(i));
			}
			minions.removeAllElements();
//		}

		int size = players.size();
		for(int k=0;k<size;k++){
			try{
				Char p = players.get(k);
				if(p.isCharBot())
					continue;
				if ((p.map == null || p.getSession() == null) && p.isBot == -1) {
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if ((!p.map.equals(map) || p.mapID != map.mapId||p.exit) && p.isBot == -1) {
					players.remove(k);
					continue;
				}
				if (CharManager.instance.getCharByCharName(p.charname) == null && p.isBot == -1) {
					p.exit = true;
					players.remove(k);
					CharManager.instance.kickPlayer(p);
					continue;
				}
				if(isStart&&monsters.size()==0){
					p.nearMons.removeAllElements();
				}
				p.update();
				
			}catch (Exception e) {
			}
		}
		
		if (cloneCharsRemove != null){
			int sizeremove = cloneCharsRemove.size(), n = 0;
			while (n < sizeremove) {
				if (cloneCharsRemove.size() == 0)
					break;
				short id = cloneCharsRemove.remove(0);
				if (id < -32000) {
					this.monsters.remove(id);
				}
				n++;

			}
		}
		Clan cl=Clan.ALL_CLAN.get((int)idRegion);
		if(isStart&&cl!=null&&cl.isOverHangDong()){// het gio hang dong
			if(timechuyenmap==0){
				timechuyenmap=System.currentTimeMillis()+25000;
				map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Chuyển map sau ", 25, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
				cl.sendMessage2OnlineMember(MessageCreator.createServerAlertMessage("Hết giờ. Bang hội của bạn đã chinh phục Hang Động thất bại.", ""));
			}else if(System.currentTimeMillis()-timechuyenmap>=0){
					while(players.size()>0){
						try {
							Char p=players.remove(0);
							map.move2Map(p, p.oldX,p.oldY,p.oldMapid, -1);
							p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.HANG_DONG,0, -1, Char.ID_TIME_HANG_DONG_BANG,1,-1));
						} catch (Exception e) {
						}
					}
					resetAll();
					if(cl!=null){
						cl.levelHangDong=3;
						Database.instance.saveOrtherLog("", cl.clan_name, cl.clan_name+" di hang dong that bai "+map.mapId, "hdfail");
					}
			}
		}else{
			if(monsters.size()==0&&isStart&&wave<3&&timeSpawMonster==0){
				if(!isHangDongTang3()){
					timeSpawMonster=System.currentTimeMillis()+5000;
					map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Quái sẽ xuất hiện sau: ", 5, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
				}else{
					if(isHangDongTang3()){
						if(wave==0){
							timeSpawMonster=System.currentTimeMillis()+5000;
							map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Quái sẽ xuất hiện sau: ", 5, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
						}else if(!isGateOpen){
							sendInfoNpc();
							// cho xuat hien cac cong
							isGateOpen=true;
							isSelectGate=new boolean[]{false,false,false,false,false,false,false,false};// chua chon cong
							sendInfoNpc();
						}
					}
				}
			}else {
				if(isStart&&wave==3&&monsters.size()==0){// ket thuc hang dong
					if(isHangDongTang1()){
						if(timechuyenmap==0){
							timechuyenmap=System.currentTimeMillis()+5000;
							map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Chuyển tầng sau ", 5, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
							// cong diem exp cho nay
							for(int i=0;i<players.size();i++){
								try {
									Char p=players.get(i);
									if(p.hp>0){
										Map.addXPForCharNoItem(p, 100000, false);
										Database.instance.saveOrtherLog("", p.charname, "nhan 100.000 exp khi qua tang 1", "quaai");
									}else {
										Database.instance.saveOrtherLog("", p.charname, "không nhan 100.000 exp khi qua tang 1 do bi chet", "quaai");
									}
								} catch (Exception e) {
								}
							}
						}else if(System.currentTimeMillis()-timechuyenmap>=0){
							while(players.size()>0){
								try {
									map.move2Map(players.remove(0), MapHangDong.pos_Appear_Map[map.mapId-52][0],MapHangDong.pos_Appear_Map[map.mapId-52][0],53, idRegion);
								} catch (Exception e) {
								}
							}
							MapHangDong m=(MapHangDong)RealController.mapList.get(53);
							((RegionHangDongBang)m.getRegion(idRegion)).startHangDong();
							resetAll();
							if(cl!=null){
								cl.levelHangDong=1;
								cl.addPointCongHien(100);
								Database.instance.saveOrtherLog("", cl.clan_name, cl.clan_name+" vuot qua tang 1 va nhan 100 diem cong hien bang", "quaai");
							}
						}
					}else if(isHangDongTang2()){
						if(timechuyenmap==0){
							timechuyenmap=System.currentTimeMillis()+5000;
							map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Chuyển tầng sau ", 5, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
							for(int i=0;i<players.size();i++){
								try {
									Char p=players.get(i);
									if(p.hp>0){
										Map.addXPForCharNoItem(p, 500000, false);
										Database.instance.saveOrtherLog("", p.charname, "nhan 500.000 exp khi qua tang 2", "quaai");
									}else {
										Database.instance.saveOrtherLog("", p.charname, "không nhan 500.000 exp khi qua tang 2 do bi chet", "quaai");
									}
								} catch (Exception e) {
								}
							}
						}else if(System.currentTimeMillis()-timechuyenmap>=0){
							while(players.size()>0){
								try {
									map.move2Map(players.remove(0), MapHangDong.pos_Appear_Map[map.mapId-52][0],MapHangDong.pos_Appear_Map[map.mapId-52][0],54, idRegion);
								} catch (Exception e) {
								}
							}
							MapHangDong m=(MapHangDong)RealController.mapList.get(54);
							((RegionHangDongBang)m.getRegion(idRegion)).startHangDong();
							resetAll();
							if(cl!=null){
								cl.levelHangDong=2;
								cl.addPointCongHien(200);
								Database.instance.saveOrtherLog("", cl.clan_name, cl.clan_name+" vuot qua tang 2 va nhan 200 diem cong hien bang", "quaai");
							}
						}
					}else{// ket thuc tang 3
						if(timechuyenmap==0){
							timechuyenmap=System.currentTimeMillis()+25000;
							map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Chuyển map sau ", 25, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
							if(openGatefail<9){
								for(int i=0;i<players.size();i++){
									try {
										Char p=players.get(i);
										if(p.hp>0){
											Map.addXPForCharNoItem(p, 1000000, false);
											Database.instance.saveOrtherLog("", p.charname, "nhan 1.000.000 exp khi qua tang 3", "quaai");
										}else {
											Database.instance.saveOrtherLog("", p.charname, "không nhan 1.000.000 exp khi qua tang 3 do bi chet", "quaai");
										}
									} catch (Exception e) {
									}
								}
							}
						}else if(System.currentTimeMillis()-timechuyenmap>=0){
								while(players.size()>0){
									try {
										Char p=players.remove(0);
										map.move2Map(p, p.oldX,p.oldY,p.oldMapid, -1);
										p.sendMessage(MessageCreator.createMsgTimeCountdown(Text.HANG_DONG,0, -1, Char.ID_TIME_HANG_DONG_BANG,1,-1));
									} catch (Exception e) {
									}
								}
								resetAll();
								if(cl!=null){
									cl.levelHangDong=3;
									if(openGatefail<9){
										cl.addPointCongHien(300);
										cl.addLuong(300);
										Database.instance.saveOrtherLog("", cl.clan_name, cl.clan_name+" vuot qua tang 3 va nhan 300 diem cong hien bang, 300 luong bang", "quaai");
									}else {
										Database.instance.saveOrtherLog("", cl.clan_name, cl.clan_name+" di hang dong that bai", "hdfail");
									}
								}
						}
					}
				}
			}
		}
		doChangeAllChar2NewMap();
		spawMonster();
	}
	public short randomIdNpc[]=new short[8];
	public short randomIdNpcTemp[]=new short[8];
	public short randomPosIdNpc[]=new short[8];
	private void sendInfoNpc() {
		Vector<Short>id=new Vector<Short>();
		Vector<Short>pos=new Vector<Short>();
		
		Vector<Short>idtemp=new Vector<Short>();
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP0);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP1);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP2);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP3);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP4);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP5);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP6);
		idtemp.add(RequestNPCInfoHandler.NPC_GATE_TEMP7);
		
		for(int i=0;i<MapHangDong.POS_GATE.length;i++){
			short idnpc=MapHangDong.ID_NPC[i];
			id.add(idnpc);
			pos.add((short)i);
		}
		int j=0;
		while(id.size()>0){
			int index=Map.r.nextInt(id.size());
			short idnpc=id.remove(index);
			randomIdNpc[j]=idnpc;
			randomIdNpcTemp[j]=idtemp.remove(Map.r.nextInt(idtemp.size()));
			short vitri=pos.remove(Map.r.nextInt(pos.size()));
			randomPosIdNpc[j++]=vitri;
		}
		for(int i=0;i<randomIdNpc.length;i++){
			Message m=(MessageCreator.createDynamicNPC("",randomIdNpcTemp[i],
					(short)(MapHangDong.POS_GATE[randomPosIdNpc[i]][0]*Map.size),(short)(MapHangDong.POS_GATE[randomPosIdNpc[i]][1]*Map.size),(short)0, (short)0,(byte)0,(byte)0,65, "","",65/* (short)MapHangDong.ID_NPC[i]*/,0));	
			map.sendAllPlayerInRegion(m, idRegion);
		}
	}
	// dam la tinh theo % max hp
	public int getDamMonster(){
		if(isHangDongTang1())
			return wave*2;// 
		if(isHangDongTang2())
			return wave*2+2;
		return wave*2+3;
	}
	public boolean isHangDongTang1(){
		return map.mapId==52;
	}
	public boolean isHangDongTang2(){
		return map.mapId==53;
	}
	public boolean isHangDongTang3(){
		return map.mapId==54;
	}
	public void thaboss(){
		monsters.clear();
		monstersTemp.clear();
		minions.removeAllElements();
		Monster mons = null;
		MonsterTemplate moTemplate = Map.monsterTemplates.get(101);
		mons = new BossHangDong(map, moTemplate,26*Map.size,26*Map.size,60);
		mons.id = (short)0;
		mons.region = idRegion;
		
		mons.setMaxHp(3000000);
		doAddMonster(mons);
		byte he[]={0,1,2,3,4};
		mons.he=he[Map.r.nextInt(5)];
		mons.hitDie=mons.maxhitDie=10000;
	}
	public void spawMonster(){
		if(TeamServer.isServerLocal()){
			if(players.size()>0){
				System.out.println("");
				System.out.println("regionhangdong maphangdong "+idRegion+" > "+isStart);
			}
		}
		if(isStart){
			Clan cl=Clan.ALL_CLAN.get((int)idRegion);
			if(cl!=null){
				if(isHangDongTang1()){
					if(wave<3){
						if(timeSpawMonster>0&&System.currentTimeMillis()-timeSpawMonster>=0){
							monsters.clear();
							map.loadMonster(idRegion, 100000+wave*100000,0);
							timeSpawMonster=0;
							wave++;
						}
					}
				}else if(isHangDongTang2()){// quai chet se phat no
					if(wave<3){
						if(timeSpawMonster>0&&System.currentTimeMillis()-timeSpawMonster>=0){
							monsters.clear();
							map.loadMonster(idRegion, 500000+wave*500000,0);
							timeSpawMonster=0;
							rangeDestroy+=wave;
							wave++;
						}
					}
				}else if(isHangDongTang3()){
					if(wave<3){
						if(timeSpawMonster>0&&System.currentTimeMillis()-timeSpawMonster>=0){
							sendRemoveGate();
							monsters.clear();
							if(isSelectGate[0]){// cua sinh da dc chon nen cho xuat hien boss
								thaboss();
								timeSpawMonster=0;
								wave=3;
								isGateOpen=false;
								isSelectGate=new boolean[]{false,false,false,false,false,false,false,false};
							}else{
								map.loadMonster(idRegion, 800000+wave*800000,0/*10000+wave*10000*/);
								timeSpawMonster=0;
								wave=1;
								isGateOpen=false;
								isSelectGate=new boolean[]{false,false,false,false,false,false,false,false};
								sendRemoveGate();
							}
						}
					}
				}
			}
		}
	}
	public long timeSpawMonster=0;
	public void startHangDong(){
		if(!isStart){
			wave=0;
			isStart=true;
		}
	}
	public void resetAll(){
		rangeDestroy=5;
		timeSpawMonster=0;
		isStart=false;
		wave=0;
		if(isHangDongTang1()){
			
		}else if(isHangDongTang2()){
			
		}else if(isHangDongTang3()){
			receiveExp=true;
			isGateOpen=false;
			isSelectGate=new boolean[]{false,false,false,false,false,false,false,false};
			openGatefail=0;
			timechuyenmap=0;
		}
	}
	public void dieAll() {
		Collection<LiveActor> listmonster = monsters.values();
		for(LiveActor mt : listmonster){
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(mt.id,mt.cat), idRegion);
				mt.onDie(null, 0, null);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		monsters.clear();
		monstersTemp.clear();
	}
	
	byte openGatefail=0;
	public synchronized void doOpenGate(int idNpc){
		if(isHangDongTang3()&&monsters.size()==0&&wave>0&&wave<3&&timeSpawMonster==0){
			int index=0;
			for(int i=0;i<randomIdNpcTemp.length;i++){
				if(randomIdNpcTemp[i]==idNpc){
					index=i;
					break;
				}
			}
			int i=randomIdNpc[index]-RequestNPCInfoHandler.NPC_GATE_SINH;
			Message m=(MessageCreator.createDynamicNPC(RequestNPCInfoHandler.NAME_NPC[randomIdNpc[index]],randomIdNpcTemp[index],
					(short)(MapHangDong.POS_GATE[randomPosIdNpc[index]][0]*Map.size),(short)(MapHangDong.POS_GATE[randomPosIdNpc[index]][1]*Map.size),(short)0, (short)0,(byte)0,(byte)0,65, "","",65/* (short)MapHangDong.ID_NPC[i]*/,0));
			map.sendAllPlayerInRegion(m, idRegion);
			isSelectGate[i]=true;
			if(randomIdNpc[index]!=RequestNPCInfoHandler.NPC_GATE_SINH)
				openGatefail++;
			if(randomIdNpc[index]==RequestNPCInfoHandler.NPC_GATE_TU||openGatefail%3==0){// chọn cửa thất bại
//				sendRemoveGate();
				if(openGatefail<9){
					if(openGatefail<3)
						openGatefail=3;
					else if(openGatefail<6)
						openGatefail=6;
					else if(openGatefail<9)
						openGatefail=9;
					timeSpawMonster=System.currentTimeMillis()+5000;
					map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Quái sẽ xuất hiện sau", 5, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
				}else{// ket thuc 
					wave=3;
					monsters.clear();
					Clan cl=Clan.ALL_CLAN.get((int)idRegion);
					cl.sendMessage2OnlineMember(MessageCreator.createServerNotifyWhite("Bang hội của bạn đã thất bại trong việc chinh phục Hang Động"));
				}
				receiveExp=false;
			}else if(randomIdNpc[index]==RequestNPCInfoHandler.NPC_GATE_SINH){
//				sendRemoveGate();
				timeSpawMonster=System.currentTimeMillis()+5000;
				map.sendAllPlayerInRegion(MessageCreator.createMsgTimeCountdown("Boss sẽ xuất hiện sau", 5, -1, Char.ID_COUNT_DOWN_HANG_DONG,1,-1), idRegion);
				for(int j=0;j<players.size();j++){
					try {
						Char p=players.get(j);
						Map.addXPForCharNoItem(p, 1000000, false);
					} catch (Exception e) {
					}
				}
			}
		}
	}
	public void sendRemoveGate(){
		for(int i=0;i<MapHangDong.ID_NPC.length;i++){
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(randomIdNpcTemp[i], Actor.CAT_NPC), idRegion);
			} catch (Exception e) {
			}
		}
	}
	@Override
	public int getRangeDestroy() {
		if(isHangDongTang2())
			return rangeDestroy;
		return 0;
	}
	@Override
	public boolean canReceiveExp() {
		return receiveExp;
	}
}
