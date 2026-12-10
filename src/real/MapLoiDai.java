package real;

import io.CMD_SERVER;
import io.Message;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;
//
//import com.sun.org.apache.bcel.internal.generic.IMUL;
//import com.sun.org.apache.xalan.internal.xsltc.dom.LoadDocument;
//import com.sun.org.apache.xpath.internal.operations.Minus;

import real.cmd.RequestNPCInfoHandler;
import real.cmd.SkillTemplate;
import data.CharThiDau;
import data.Database;
import data.Location;
import data.NameOptionItem;
import data.NpcNotify;
import data.QuestTemplate;
import data.Text;

public class MapLoiDai extends Map {
	public MapLoiDai() {
	}
	public MapLoiDai(int idMap, int idMapLoad, String name) {
		this.nameMap=name;
		mapId=idMap;
		mapIDLoadMap=idMapLoad;
		if(idMap!=-1){
			loadMap("data/mapserver/m"+idMapLoad, 0);
			loadMapClient("data/mapclient/m"+idMapLoad);
		}
		new Thread(this).start();
	}
	public MapLoiDai(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	public static boolean adminStart=false;
	public static int isMinuteStart=-1;
	public boolean isStart=false;
	private static long timeNpcNotify;
	public static long timeAlert=0;
	public static Vector<Message>allMessageServer=new Vector<Message>();
	public static Vector<NpcNotify>allNotify=new Vector<NpcNotify>();
	// kiem tra thoi gian bat dau su kien va thoi gian kiem tra bat cap
	public static Vector<MatchLoiDai>listMatch=new Vector<MatchLoiDai>();
	public static int TIME_START_DAU_TRUONG_TU_DO[]={10,15,18};
	public static boolean isStartDautruong=false;
	public static boolean thaBoss=false,adminTha=false;
	public static byte hour_loi_dai1=21,hour_loi_dai_trua_1=13/*21*/,hour_loi_dai2=22,hour_loi_dai_trua_2=14/*22*/;
	@Override
	public void run() {
		int count=0;
		if(Char.getDayOpen(0).equals("2018-02-08")){
			TIME_START_DAU_TRUONG_TU_DO=new int[]{9,13,16};
		}
		while (!AdminHandler.isStopServer) {
			try {
				
				while (RealController.savingChar) {
					Thread.sleep(100);
				}
				Calendar cl = Calendar.getInstance();
				int iHour = cl.get(Calendar.HOUR_OF_DAY);
				int iMinute = cl.get(Calendar.MINUTE);
				// lay toan bo char trong region de tao danh sach random
				for(int i=0;i<TIME_START_DAU_TRUONG_TU_DO.length;i++){
					if(iHour==TIME_START_DAU_TRUONG_TU_DO[i]&&!Map.isStartDauTruongTuDo()){
						Map.timeFreeAttack=System.currentTimeMillis()+60*60000;
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite("Đấu trường tự do đã bắt đầu."));
						isStartDautruong=true;
						break;
					}
				}
				if(Map.isStartDauTruongTuDo()){
					if(!thaBoss&&(iMinute==15||iMinute==30||iMinute==45)||adminTha){
						Map map=RealController.mapList.get(Map.ID_MAP_DAU_TRUONG_TU_DO);
						for(int i=0;i<map.ALL_REGION.size();i++){
							map.ALL_REGION.get(i).isThaBoss=false;
						}
						thaBoss=true;
						adminTha=false;
					}else if(iMinute!=15&&iMinute!=30&&iMinute!=45){
						thaBoss=false;
					}
				}
				
				String nt=(new Date(System.currentTimeMillis())).toString();
				boolean isDay=(nt.startsWith("Tue")||nt.startsWith("Thu")||nt.startsWith("Sat"));
//				boolean isSpecialday=Char.getDayOpen(0).equals("2017-09-12");
//				System.out.print(" ktld "+iHour+","+iMinute+","+nt+" ");
//				if(adminStart||isDay&&(iHour==6||iHour==10||iHour==13||iHour==15||iHour==17||(isSpecialday&&(iHour==18||iHour==22)))){
				if(isDay&&!Map.isFinishLoiDai()&&(adminStart||((iHour==hour_loi_dai1||iHour==hour_loi_dai_trua_1)&&iMinute>=30)||((iHour==hour_loi_dai2||iHour==hour_loi_dai_trua_2)&&iMinute<30))){// dien ra vao moi buoi toi hang ngay
					try{
						if(((iHour==hour_loi_dai2||iHour==hour_loi_dai_trua_2)&&(iMinute>=0&&iMinute<=2||iMinute>=10&&iMinute<=12||iMinute>=20&&iMinute<=22)||(iHour==hour_loi_dai1||iHour==hour_loi_dai_trua_1)&&(iMinute>=40&&iMinute<=42||iMinute>=50&&iMinute<=52)||iMinute==isMinuteStart)){
//						isStart=true;
//							System.out.println("CHUAN BI VAO TRAN");
							if(!isStart){
//								System.out.println("BAT DAU CHIA CAP");
								isStart=true;
								adminStart=false;
								listMatch.removeAllElements();
								Map map=RealController.mapList.get(50);// map cho thi dau loi dai
								System.out.println("CHIA CAP");
								Vector<Vector<Char>>all=new Vector<Vector<Char>>();
								all.add(new Vector<Char>());//0 3x
								all.add(new Vector<Char>());//1 4x
								all.add(new Vector<Char>());//2 5x
								all.add(new Vector<Char>());//3 6x
								all.add(new Vector<Char>());//4 7x
								all.add(new Vector<Char>());//5 8x|
								all.add(new Vector<Char>());//6 9x|
								for(int i=0;i<map.ALL_REGION.size();i++){
									Region rg=map.ALL_REGION.get(i);
									Vector<Char>allchar=rg.getAllPlayer();
									if(allchar!=null&&allchar.size()>0){
										for(int j=0;j<allchar.size();j++){
											Char p=allchar.get(j);
											if(p.nhomThidau<all.size()&&p.nhomThidau>-1)
												all.get(p.nhomThidau).add(p);
//											System.out.println("ADD VAO NHOM: "+p.nhomThidau);
										}
									}
								}
								// chia cap
								for(int i=0;i<all.size();i++){
									Vector<Char>c=all.get(i);
									while(c.size()>=2){
										try {
											Char c1=c.remove(r.nextInt(c.size()));
											Char c2=c.remove(r.nextInt(c.size()));
											// tao thanh 1 cap cho nay
											int idRegion=initRegionLoiDai();
											c1.name_char_loi_dai=c2.charname;
											c2.name_char_loi_dai=c1.charname;
											InfoThachDau info=new InfoThachDau();
											info.p1=c1;
											info.p2=c2;
											info.idRegion=idRegion;
											info.isLoiDai=true;
											Region rg=map.getRegion(c1.region);
											rg.allInfoThachDau.add(info);
											Database.instance.saveLogSell(c1.charname, c2.charname, "chia cap loi dai nhom "+i, "chiacap");
											MatchLoiDai match=new MatchLoiDai();
											match.name1=c1.charname;
											match.name2=c2.charname;
											match.idRegion=(short)idRegion;
											listMatch.add(match);
											c1.checkFinishQuestAnMay(QuestTemplate.TYPE_DAU_LOI_DAI, 0, 0, 0);
											c2.checkFinishQuestAnMay(QuestTemplate.TYPE_DAU_LOI_DAI, 0, 0, 0);
										} catch (Exception e) {
											e.printStackTrace();
										}
									}
									if(c.size()>0){
										try {
											Char p=c.get(0);
											CharThiDau cthidau=Map.ALL_CHAR_LOI_DAI.get(p.nhomThidau).get(p.charDBID);
											cthidau.point+=3;
											Database.instance.doAddCharThachDau(cthidau, cthidau.nhom,true);
											p.sendMessage(MessageCreator.createServerNotifyWhite("Chiến thắng khi không tìm được đối thủ"));
											Database.instance.saveOrtherLog("", p.charname, "chien thang khi khong tim dc doi thu", "ketqualoidai");
											p.checkFinishQuestAnMay(QuestTemplate.TYPE_DAU_LOI_DAI, 0, 0, 0);
											p.doAddPointHoatDong(150);
										} catch (Exception e) {
											e.printStackTrace();
										}
									}
									// kiem tra neu con du thì cho ng du thang luon
								}
								System.out.println(" TONG CAC TRAN DAU: "+listMatch.size());
							}
						}else {
							if(iMinute<60&&(iHour==hour_loi_dai1||iHour==hour_loi_dai_trua_1)||iMinute<20&&(iHour==hour_loi_dai2||iHour==hour_loi_dai_trua_2)){
								if(System.currentTimeMillis()-timeAlert>60000){// thong bao thoi gian bat dau
									int mn=(iMinute/10)*10+10;
									int i=iHour;
									if(iMinute>50){
										mn=0;
										if(iHour>=21)
											i=hour_loi_dai2;
										else i=hour_loi_dai_trua_2;
									}
									sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Lôi đài sẽ bắt đầu vào lúc "+i+"h"+mn+"p"));
									timeAlert=System.currentTimeMillis();
		//							for(int i=0;i<ALL_REGION.size();i++)
								}
							}
							isStart=false;
						}
					}catch(Exception ex){
						ex.printStackTrace();
					}
				}
				try {
					for (Map map : RealController.mapList.values()) {
						try {
							map.deletePotionAndItemOnGround();
						} catch (Exception e) {
						}
					}
				} catch (Exception e) {
				}
				try {
					if(count%60==0){
						String info=checkTimeOpenDautruongTuDo();
						if(!info.equals("")){
							NpcNotify npc = new NpcNotify(
									RequestNPCInfoHandler.NPC_LAO_AN_MAY, info);
							allNotify.add(npc);
							npc = new NpcNotify(
									RequestNPCInfoHandler.NPC_TIEU_DOI_TRUONG_LANG, info);
							allNotify.add(npc);
							info = "Nhân sĩ hành tẩu giang hồ có thể trang bị thêm kiến thức được ghi trong mục hướng dẫn tại Bia Ghi Nhớ";
							npc = new NpcNotify(RequestNPCInfoHandler.NPC_BACH_MI, info);
							allNotify.add(npc);
							if(Char.isEventBlackFriday()){
								npc=new NpcNotify(RequestNPCInfoHandler.NPC_TAM_HAO, "Gian hàng Black friday sẽ mở bán từ 19h-20h");
								allNotify.add(npc);
							}
						}
					}
					if(count%60==0){
						if(Map.isOpenEventRuongMaQuai()){
							String info="";
							if(allMonsterNgoc.size()>0){
								info=Text.CON_LAI_SO_LUONG_NGOC.replace("#", allMonsterNgoc.size()+"")+".";
							}
							info+=mons_ruong_ma_quai.getInfoReborn();
							if(!info.equals("")){
								NpcNotify npc = new NpcNotify(
										RequestNPCInfoHandler.NPC_BACH_MI, info);
								allNotify.add(npc);
							}
						}
						if(isOpenEventDapThung()){
							String info="";
							if(allMonsterThungGo.size()>0){
								for(int i=0;i<allMonsterThungGo.size();i++){
									if(allMonsterThungGo.get(i).isDead){
										allMonsterThungGo.remove(i);
									}
								}
								if(allMonsterThungGo.size()==0){
									timeCreateThungGo=System.currentTimeMillis()+60*60000;
									info=getInfoRebornThungGo();
								}else
								info=Text.CON_LAI_SO_LUONG_THUNG_GO.replace("#", allMonsterThungGo.size()+"")+".";
							}else {
								info=getInfoRebornThungGo();
							}
							if(!info.equals("")){
								Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite(info));
								/*NpcNotify npc = new NpcNotify(
										RequestNPCInfoHandler.NPC_BACH_MI, info);
								allNotify.add(npc);*/
							}
						}
					}
					count++;
					if(System.currentTimeMillis()-timeNpcNotify>0&& allNotify.size()!=0){
						try{
							Map map=RealController.mapList.get(0);
							NpcNotify notify = allNotify.remove(0);
							if(notify!=null){
//								Message m=MessageCreator.createMsgChat(notify.idNpc,notify.content, Actor.CAT_NPC);
								for(int i=0;i<map.ALL_REGION.size();i++){
									Region rg=map.ALL_REGION.get(i);
									Vector<Char>allchar=rg.getAllPlayer();
									for(int j=0;j<allchar.size();j++){
										if(!allchar.get(j).isCharBot()){
											allchar.get(j).sendMessage(MessageCreator.createMsgChat(notify.idNpc,notify.content, Actor.CAT_NPC));
//											System.out.println("gui an may chat: "+allchar.get(j).getName());
										}
									}
//									map.sendAllPlayerInRegion(m,i);
								}
							}
							timeNpcNotify = System.currentTimeMillis() + 3000;
						}
						catch(Exception e){
							e.printStackTrace();
						}
					}
				} catch (Exception e) {
				}
				try {
					for(int j=0;j<allMessageServer.size();j++){
						try {
							Message m=allMessageServer.remove(j);
							for(int i=0;i<CharManager.instance.vChars.size();i++){
								Char p=CharManager.instance.vChars.get(i);
								if(p!=null){
									p.sendMessage(m);
								}
							}
						} catch (Exception e) {
						}
					}
				} catch (Exception e) {
				}
				Thread.sleep(1000);
			}catch(Exception e){
				
			}
		}
	}
	public String checkTimeOpenDautruongTuDo(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		String info="";
		boolean isStart=false;
		for(int i=0;i<TIME_START_DAU_TRUONG_TU_DO.length;i++){
			if(iHour==TIME_START_DAU_TRUONG_TU_DO[i]){
				isStart=true;
				break;
			}
		}
		if(isStart){
			info=Text.DAU_TRUONG_TU_DO_OPEN;
			if(iHour==TIME_START_DAU_TRUONG_TU_DO[0])
				info+=" dành cho nhân vật có cấp độ dưới 60";
			else if(iHour==TIME_START_DAU_TRUONG_TU_DO[1])
				info+=" dành cho nhân vật có cấp độ từ 60 trở lên";
			else info+=" dành cho tất cả mọi cấp độ";
		}else {
			int time=-1;
			for(int i=0;i<TIME_START_DAU_TRUONG_TU_DO.length;i++){
				if(iHour<TIME_START_DAU_TRUONG_TU_DO[i]){
					time=TIME_START_DAU_TRUONG_TU_DO[i];
					break;
				}
			}
			if(time==-1)
				time=TIME_START_DAU_TRUONG_TU_DO[0];
			info=Text.THOI_GIAN_MO_DAU_TRUONG_TU_DO.replace("#", time+"");
			if(time==TIME_START_DAU_TRUONG_TU_DO[0])
				info+=" dành cho nhân vật có cấp độ dưới 60";
			else if(time==TIME_START_DAU_TRUONG_TU_DO[1])
				info+=" dành cho nhân vật có cấp độ từ 60 trở lên";
			else if(time==TIME_START_DAU_TRUONG_TU_DO[2])
				info+=" dành cho mọi cấp độ";
			/*if(iHour>9){
				info="Đấu trường tự do sẽ mở vào lúc 21h.";
			}else  info="Đấu trường tự do sẽ mở vào lúc 9h.";*/
		}
		return info;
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
		for(int i=0;i<listMatch.size();i++){
			if(listMatch.get(i).idRegion==id){
				listMatch.remove(i);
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
	@Override
	public Region getRegion(int idRegion) {
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==idRegion)
				return ALL_REGION.get(i);
		}
		return null;
	}
	private synchronized int createNewRegion(){
		ID_REGION=(short)((ID_REGION+1)%32000);
		Region rg=new RegionLoiDai(this,ID_REGION);
		ALL_REGION.add(rg);
//		loadMonster(rg.idRegion);
		return rg.idRegion;
	}
	public int initRegionLoiDai(){
		return createNewRegion();
	}
	@Override
	public void doAttackPlayer(Char p, Message msg) {
		try {
			byte size=msg.dis.readByte();
			int skill=msg.dis.readByte();
			SkillTemplate sk=SkillTemplate.getSkill(skill, p.classID);
			if(sk==null||!sk.isSkillAttack())
				return;
			int levelSkill=p.getLevelSkill(skill);
			CharThiDau c=p.getCharThiDau();
			if(c!=null){
				levelSkill=p.getLevelSkillByLevel(c.level, skill);
			}
			if(p.getMp()<sk.getMpLost(levelSkill/*skill[skill]*/)){
				return;
			}
			if(System.currentTimeMillis()-p.lastTimeSkillPresent<0)
				return;
			if(!p.canUseSkill(skill)||levelSkill<1)
				return;
			
			if(p.name_char_loi_dai==null||p.name_char_loi_dai.equals(""))
				return;
			Region rg=getRegion(p.region);
			if(rg!=null&&!rg.canAttack())
				return;
			p.setHienHinh();
			p.lastTimeSkillPresent=System.currentTimeMillis()+Char.TIME_DELAY_PRESENT_SKILL[p.classID];
			Vector<LiveActor>alltarget=new Vector<LiveActor>();
			Vector<Integer>allDamTarget=new Vector<Integer>();
			int backDam=0;
			boolean haveSatLuc=p.checkAtkSatLuc();
			for(int i=0;i<size;i++){
				short id=msg.dis.readShort();
				Char target=getPlayerByID(id);
				if(target==null)
					continue;
//				System.out.println("TAN CONG "+id+" > "+target);
				if(!target.map.equals(p.map)||target.id==p.id||target.hp<=0)
					continue;
				if(!p.canAttackPlayer(target)){
//					System.out.println("KHONG CHO DANH ");
					continue;
				}
				if(!p.inRangeSkill(skill, target)){
//					System.out.println(abs(p.x-target.x)+" > "+abs(p.y-target.y));
//					System.out.println("NGOAI RANGE "+SkillTemplate.getSkill(skill, p.classID).range);
					continue;
				}
				byte idEff=0;
				int dam=p.attackDam(target, skill, idEff);
				int damSatLuc=0;
				if(haveSatLuc)
					damSatLuc=p.getDamSatLuc(target);
				boolean isCrit=p.havecrit(target);
				if(isCrit){
					long pcCrit=p.getCritical(target);
					dam+=dam*pcCrit/Char.PC_DIV;
					p.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.CRIT,"mapthachdau1",EffectManager.ID_TEXT_CHIMANG));
//					continue;
				}
				dam += p.BonusSpecialHit(dam, target);
				dam += p.Skill5X(dam,target);
				if(target.haveBackDam()){
					long pc=target.getBackDam();
					backDam+=(int)(dam*pc/Char.PC_DIV);
					long pcBaoHo=p.getPcBaoHo();
					if(pcBaoHo>0){
						backDam-=(backDam*pcBaoHo/Char.PC_DIV);
					}
					int mpchuyen=p.getMpChuyenHoaFromDam(backDam);
					backDam-=mpchuyen;
					p.subMp(mpchuyen);
				}
				dam -= target.subAttacked(dam,p);
				dam+=damSatLuc;
				alltarget.add(target);
				allDamTarget.add(dam);
				target.hp-=dam;
				if(target.hp<=0){
					target.onDie(target, 0,p);
					getRegion(target.region).isFinish(target,false);
				}else {
					p.checkEffectAttack(target, SkillTemplate.getSkill(skill, p.classID),dam);
				}
			}
			if(p.checkThienNgoaiLuuTinh()){
				p.doThienNgoaiLuuTinh();
			}
			p.subHit();
			p.subMp(sk.getMpLost(levelSkill/*skill[skill]*/));
			if(p.getMp()<0)
				p.setMp(0);
			p.skill5X = false;
			p.subHitSkill5X(sk);
			Message m = new Message(CMD_SERVER.PLAYER_ATTACK_PLAYER);
			m.dos.writeShort(p.id); // A
			m.dos.writeByte(skill); // skill id
			m.dos.writeByte(alltarget.size());
			for(int i=0;i<alltarget.size();i++){
				m.dos.writeShort(alltarget.get(i).id); //
				m.dos.writeInt(allDamTarget.get(i)); // HP mat di
				m.dos.writeInt(alltarget.get(i).hp); // HP con lai		
				alltarget.get(i).setThucDay();
			}
//			////hp voi mp thang danh
			m.dos.writeInt(p.hp);
			m.dos.writeInt(p.getMp());
			m.dos.writeByte(0);// mau dam bay len
			p.sendMessage(m);
			p.sendToNearPlayer(m);
			
			if(backDam>0){
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, backDam, 0,NameOptionItem.COLOR_TEXT_FLY_YELLOW,Text.PHAN_DON,"",EffectManager.ID_TEXT_PHAN_DON));
				p.hp-=backDam;
				if(p.hp<=0){
					p.hp=0;
					p.onDie(p, 0,p);
					getRegion(p.region).isFinish(p,false);
				}
			}
			
//			System.out.println("GUI MSG TAN CON NG KHAC VE");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Override
	protected void doComeHomeWhenDie(Char player, Message msg) {
		try {
//			player.hp=player.maxhp;
//			player.setMp(player.getMaxMp());
//			player.sendMessage(MessageCreator.createMsgUpdateMpHp(player, 0, 0,NameOptionItem.COLOR_ITEM_WHITE,"",""));
			// ket thuc tran dau cho nay
		} catch (Exception e) {
		}
	}
	@Override
	public void doChangeMapOK(Char player, Message message) {
		player.setTimeAvailable();
		player.changeMapOk=true;
		senddynamic_NPC(player);
//		System.out.println(player.charname+" CHUYEN MAP THANH CONG");
		if(!player.getSession().isJ2ME()){
			/*for(int i=0;i<allDynamicEff.size();i++){
				DynamicEffMap ef=allDynamicEff.get(i);
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				eff.timeExist = System.currentTimeMillis()+ 320000000;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop=ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}*/
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
		}
		player.calculateAttrib(false);
		player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		player.sendCharInfo2Near();
		player.map.doSendAllChar2NewChar(player);
		if(player.getClan()!=null)
			player.getClan().sendTimeChiemKhu(player);
	}
	public Hashtable<Short,LiveActor>getAllMonsterInRegion(int region){
		return new Hashtable<Short, LiveActor>();
	}
	public Vector<Char>getAllPlayerInRegion(int region){
		Region rg=getRegion(region);
		if(rg!=null)
		return rg.getAllPlayer();
		return new Vector<Char>();
	}
	@Override
	public boolean isMapLoiDai() {
		return true;
	}
	@Override
	public void move2Map(Char player, int x, int y, int mapID, int idRegion) {
		super.move2Map(player, x, y, mapID, idRegion);
		player.calculateAttrib(false);
		player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		player.sendCharInfo2Near();
	}
}
