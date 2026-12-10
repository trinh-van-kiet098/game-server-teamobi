package data;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

import real.AdminHandler;
import real.Boss73CT;
import real.Boss74CT;
import real.Boss91CT;
import real.Char;
import real.CharManager;
import real.Clan;
import real.EffectManager;
import real.ItemUsing;
import real.Map;
import real.MapMineral;
import real.MessageCreator;
import real.Monster;
import real.RealController;
import real.Region;
import real.RegionMineral;
import server.TeamServer;
import util.Util5L;

public class ChienTruongBang {
	public ChienTruongBang() {
		ChienTruongBangThread();
	}
	public static Hashtable<Integer, ItemUsing>all_item_use=new Hashtable<Integer, ItemUsing>();
//	public static Vector<TruCongThanh> truChienTruong1 = new Vector<TruCongThanh>();
//	public static Hashtable<Integer, Integer> soTruChinh = new Hashtable<Integer,Integer>(); // so luong tru chinh con lai de ban
	public static Vector<CharChientruong> vCharRegister = new Vector<CharChientruong>();
	public static Hashtable<Integer,CharChientruong> hMemberCT = new Hashtable<Integer,CharChientruong>();
	public static Vector<CharChientruong> Team1 = new Vector<CharChientruong>();
	public static Vector<CharChientruong> Team2 = new Vector<CharChientruong>();
	public static byte noneTeam = -1;
//	public static int point_team1=0,point_team2=0;
	public static byte timeThaBoss = 0;
	public static byte teamWin=-1;
	boolean isThaBoss = false;
	public synchronized static void doAddPoint(int idteam,int point){
		/*if(idteam==0){
			point_team1+=point;
			if(point_team1<0)
				point_team1=0;
		}
		else {
			point_team2+=point;
			if(point_team2<0)
				point_team2=0;
		}*/
	}
	public static int getPointTeam(int team){
		int count =0;
		if(team==0){
			for(int i=0;i<Team1.size();i++){
				count+=Team1.get(i).clanWar_point;
			}
			count+=MapMineral.getNhaChinh(0)*5000;
		}else if(team==1){
			for(int i=0;i<Team2.size();i++){
				count+=Team2.get(i).clanWar_point;
			}
			count+=MapMineral.getNhaChinh(1)*5000;
		}
		return count;
	}
	public static synchronized void addItemUse(int idtemp){
		ItemUsing item=all_item_use.get(idtemp);
		if(item==null){
			item=new ItemUsing();
			item.id=(short)idtemp;
			all_item_use.put(idtemp, item);
		}
		item.quanlity++;
	}
	public static boolean isStartChienTruong=false;
	public static byte timeStartCt=20;
	private void ChienTruongBangThread() {
		new Thread(new Runnable() {
			public void run() {
				Thread.currentThread().setName("Thread start chien truong bang");
				while (TeamServer.running) {
					try {
						while (RealController.savingChar) {
							Thread.sleep(100);
						}
						Calendar cl = Calendar.getInstance();
						int iHour = cl.get(Calendar.HOUR_OF_DAY);
						int iMinute = cl.get(Calendar.MINUTE);
						String nt=(new Date(System.currentTimeMillis())).toString();
						boolean isDay=(nt.startsWith("Tue")||nt.startsWith("Thu")||nt.startsWith("Sat")||Char.getDayOpen(0).equals("2017-12-22")||Char.getDayOpen(0).equals("2017-11-24"));
						if(isDay||isStartChienTruong){
							if (iHour == 19) {
								if (iMinute >= 0 && iMinute % 10 == 0)
									Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("chiến trường Chính - Tà sẽ diễn ra trong "
													+ (60 - iMinute) + " phút nữa. Nhanh chân đến Ngôn Hy để báo danh."));
								MapMineral.startChienTruongBang = false;
								MapMineral.isChienTruongDienRa = false;
	//							MapMineral.isBaoDanh = true;
							} else if ((iHour >= timeStartCt && iHour < timeStartCt+1)||isStartChienTruong) {
	//							if(iMinute < 55){
									if(!MapMineral.startChienTruongBang){
										if(iMinute < 55){
											timeStartCt=(byte)iHour;
											try {
												Database.instance.resetChienTruong();
												try {
													for(int i=0;i<CharManager.instance.vChars.size();i++){
														Char p=CharManager.instance.vChars.get(i);
														if(p!=null){
															p.clanWar_point=10;
															p.danhhieuCT=-1;
															p.deleteDanhHieuCt();// huy toan bo dnah hieu chien truong khi chien truong bat dau
														}
													}
												} catch (Exception e) {
												}
												
												startChienTruong();
												Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chiến trường Chính - Tà bắt đầu."));
												MapMineral.startChienTruongBang = true;
												MapMineral.isChienTruongDienRa = true;
												
											} catch (Exception e) {
											}
										}
	//									isStartChienTruong=false;
									}else {
										if(getTimeChienTruong()==0){// kiem tra ket thuc chien truong
											if(MapMineral.startChienTruongBang){
												System.out.println("ket thuc chien truong 1");
												timeStartCt=20;
												finishChienTruong();
												isThaBoss=false;
											}
										}else{
											if(iMinute % 15 == 0 && iMinute < 50|| iMinute == timeThaBoss){
												if(!isThaBoss){
//													thaboss(iMinute/15);
													isThaBoss = true;
												}
											}else{
												isThaBoss=false;
											}
										}
									}
								
								/*}else{
									isStartChienTruong=false;
									finishChienTruong();
								}*/
							}else{
								if(MapMineral.startChienTruongBang){
									if(getTimeChienTruong()==0){// kiem tra ket thuc chien truong
		//								isStartChienTruong=false;
										System.out.println("ket thuc chien truong");
										timeStartCt=20;
										finishChienTruong();
									}
								}
							}
						}
					} catch (Exception e) {
					}
					try {
						Thread.sleep(60000);
					} catch (InterruptedException e) {
					}
				}

			}
		}).start();
	}
	private void thaboss(int index) {
		Map maptrungtam = RealController.intance.mapList.get(68);
		int x = 25*Map.size;
		int y = 28*Map.size;
		String info = "";
		for(int i = 1;i<5;i++){
			Region rg = maptrungtam.getRegion(i);
			if (!rg.haveboss) {
				Monster boss = null;
				if (index == 1) {
					boss = new Boss91CT(maptrungtam, Map.monsterTemplates.get(91), x, y, 65);
				} else if (index == 2)
					boss = new Boss73CT(maptrungtam, Map.monsterTemplates.get(101), x, y, 65);
				else
					boss = new Boss74CT(maptrungtam, Map.monsterTemplates.get(74), x, y, 65);
				boss.hitDie = boss.maxhitDie = 1000*100;
				boss.region = i;
				boss.id = maptrungtam.getRegion(i).genIDBoss();
				maptrungtam.getRegion(i).addMonster(boss.id, boss);
				rg.haveboss = true;
				if(info.equals("")){
					info+=boss.getName()+Text.NOTIFY_BOSS_POSITION + " tại "+ maptrungtam.nameMap;
				}
			}
		}
		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
	}
	public static boolean isFinishChienTruong=false;
	public static int getTimeChienTruong(){// tinh theo phut
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		int iMinute = cl.get(Calendar.MINUTE);
		int second=cl.get(Calendar.SECOND);
		if(isFinishChienTruong)
			return 0;
		if(iHour>timeStartCt)
			return 0;
		return (59-iMinute)*60;
	}
	public static byte timeReg=19;
	public static boolean checkTimeBaoDanh(){
		Calendar cl = Calendar.getInstance();
		int iHour = cl.get(Calendar.HOUR_OF_DAY);
		String nt=(new Date(System.currentTimeMillis())).toString();
		boolean isDay=(nt.startsWith("Tue")||nt.startsWith("Thu")||nt.startsWith("Sat")||Char.getDayOpen(0).equals("2017-11-22")||Char.getDayOpen(0).equals("2017-11-01"));
//		if(TeamServer.isServerLocal()&&!isStartChienTruong)
//			return true;
		if(!isDay)
			return false;
		return iHour==19||iHour==timeReg;
	}
	public static void startChienTruong(){
		if(!MapMineral.startChienTruongBang){
			isFinishChienTruong=false;
			for (int i = 0; i < MapMineral.idMapChienTruong.length; i++) {
				MapMineral m = (MapMineral) RealController.mapList.get(MapMineral.idMapChienTruong[i]);
				if(m != null)
					m.startChienTruongBang();
			}
			MapMineral.loadNhaTrungTam();
			try {
				sortAll();
			} catch (Exception e) {
				// TODO: handle exception
			}
			Vector<CharChientruong>x8on=new Vector<CharChientruong>();
			Vector<CharChientruong>x7on=new Vector<CharChientruong>();
			Vector<CharChientruong>x6on=new Vector<CharChientruong>();
			Vector<CharChientruong>x5on=new Vector<CharChientruong>();
			Vector<CharChientruong>x4on=new Vector<CharChientruong>();
			Vector<CharChientruong>x3on=new Vector<CharChientruong>();
			Vector<CharChientruong>charOn=new Vector<CharChientruong>();
			
			Vector<CharChientruong>x8of=new Vector<CharChientruong>();
			Vector<CharChientruong>x7of=new Vector<CharChientruong>();
			Vector<CharChientruong>x6of=new Vector<CharChientruong>();
			Vector<CharChientruong>x5of=new Vector<CharChientruong>();
			Vector<CharChientruong>x4of=new Vector<CharChientruong>();
			Vector<CharChientruong>x3of=new Vector<CharChientruong>();
			
			Vector<CharChientruong>charOff=new Vector<CharChientruong>();
			
			
			
			for(int i = 0;i<vCharRegister.size();i++){
				CharChientruong cct=vCharRegister.get(i);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(c!=null){
					charOn.add(cct);
					/*if(cct.level>=80){
						x8on.add(cct);
					}else
					if(cct.level>=70){
						x7on.add(cct);
					}else if(cct.level>=60){
						x6on.add(cct);
					}else if(cct.level>=50){
						x5on.add(cct);
					}else if(cct.level>=40){
						x4on.add(cct);
					}else{
						x3on.add(cct);
					}*/
				}else {
					/*if(cct.level>=80){
						x8of.add(cct);
					}else
					if(cct.level>=70){
						x7of.add(cct);
					}else if(cct.level>=60){
						x6of.add(cct);
					}else if(cct.level>=50){
						x5of.add(cct);
					}else if(cct.level>=40){
						x4of.add(cct);
					}else{
						x3of.add(cct);
					}*/
					charOff.add(cct);
				}
			}
			int team=Map.r.nextInt(2);
			
			while(charOn.size()>0){
				CharChientruong cct=charOn.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			
			while(x8on.size()>0){
				CharChientruong cct=x8on.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			while(x7on.size()>0){
				CharChientruong cct=x7on.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			while(x6on.size()>0){
				CharChientruong cct=x6on.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x5on.size();i++){
			while(x5on.size()>0){
				CharChientruong cct=x5on.remove(Map.r.nextInt(x5on.size()));
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x4on.size();i++){
			while(x4on.size()>0){
				CharChientruong cct=x4on.remove(Map.r.nextInt(x4on.size()));
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x3on.size();i++){
			while(x3on.size()>0){
				CharChientruong cct=x3on.remove(Map.r.nextInt(x3on.size()));
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			////////
			
			while(charOff.size()>0){
				CharChientruong cct=charOff.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			
			while(x8of.size()>0){
				CharChientruong cct=x8of.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			while(x7of.size()>0){
				CharChientruong cct=x7of.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x6of.size();i++){
			while(x6of.size()>0){
				CharChientruong cct=x6of.remove(0);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x5of.size();i++){
			while(x5of.size()>0){
				CharChientruong cct=x5of.remove(Map.r.nextInt(x5of.size()));
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x4of.size();i++){
			while(x4of.size()>0){
				CharChientruong cct=x4of.remove(Map.r.nextInt(x4of.size()));
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
//			for(int i=0;i<x3of.size();i++){
			while(x3of.size()>0){
				CharChientruong cct=x3of.remove(Map.r.nextInt(x3of.size()));
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					cct.team = 0;
					hMemberCT.put(cct.userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					cct.team =1;
					hMemberCT.put(cct.userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			/*for(int i=0;i<conline.size();i++){
				CharChientruong cct=conline.get(i);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					conline.get(i).team = 0;
					hMemberCT.put(conline.get(i).userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					conline.get(i).team =1;
					hMemberCT.put(conline.get(i).userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}
			for(int i=0;i<coffline.size();i++){
				CharChientruong cct=coffline.get(i);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(team == 0){
					if(c!=null)
						c.teamCT=0;
					Team1.add(cct);
					cct.team=0;
					coffline.get(i).team = 0;
					hMemberCT.put(coffline.get(i).userId, cct);
				}
				else{ 
					if(c!=null)
						c.teamCT=1;
					cct.team=1;
					Team2.add(cct);
					coffline.get(i).team =1;
					hMemberCT.put(coffline.get(i).userId, cct);
				}
				team++;
				if(team>1)
					team=0;
			}*/
			
			vCharRegister.clear();
			MapMineral.startChienTruongBang = true;
			MapMineral.isChienTruongDienRa = true;
//			point_team1=Team1.size()*10;
//			point_team2=Team2.size()*10;
		}
	}
	public static void finishChienTruong(){
		try {
		teamWin=2;
		int mapid[]={68,69,70,71,72,73,86,87};
		for (int i = 0; i < mapid.length; i++) {
			Map m = RealController.mapList.get(mapid[i]);
			if(m != null){
				for(int j=0;j<getAllRegion();j++){
					RegionMineral rg = (RegionMineral) m.getRegion(j/*MapMineral.ID_REGION_CHIENTRUONG*/);
					if(rg!=null){
						rg.reverseTime2ChangeToLang = System.currentTimeMillis() + 30000;
						rg.isFinishChienTruong();
					}
				}
			} 
		}
		isStartChienTruong=false;
		Vector<Char>charonline=new Vector<Char>();
		MapMineral.setChienTruongStatus();
		int point_team1=getPointTeam(0),point_team2=getPointTeam(1);
		int pointT1 = point_team1, pointT2 = point_team2;
		/*for(int i = 0; i < Team1.size();i++){
			pointT1 += Team1.get(i).clanWar_point;
		}
		for(int i = 0; i < Team2.size();i++){
			pointT2 += Team2.get(i).clanWar_point;
		}*/
		// thang dc bonus 500, thua bonus 200
		String notify =Text.CHIEN_TRUONG_KET_THUC;
		Char chartop=null;
		CharChientruong ccTop=null;
		if(pointT1 > pointT2){ 
			notify += " "+Text.CHINH_PHAI_WIN;
			Util5L.quickSort(Team1, 1);
			int j=0;
			while(j<Team1.size()){
				CharChientruong cct=Team1.get(j);
				Char c=CharManager.instance.getByUserID(cct.userId);
				if(c!=null&&c.map.isMapMineral()&&c.isDaiTuong()){
//					chartop.danhhieuCT=
					chartop=c;
					ccTop=Team1.get(j);
					break;
				}
				j++;
			}
			for(int i = 0; i < Team1.size();i++){
				try {
					CharChientruong cct=Team1.get(i);
					Char c=CharManager.instance.getByUserID(cct.userId);
					if(c!=null&&c.map.isMapMineral()){
						charonline.add(c);
						String personalInfoLog ="CT ket thuc."+c.charname+" team "+c.getTeamCT()+" thang :"+c.clanWar_point+"/";
//						c.isWinCT=true;
//					c.clanWar_point+=500;
						c.doAddClanWarPoint(500,false);
						personalInfoLog +=c.clanWar_point;
						int exp=c.getExpChienTruong();
						if(chartop!=null&&c.id==chartop.id){
							exp=300000;
						}
						if(exp>0){
							try {
								Map.addXPForCharNoItem(c, exp,false);
							} catch (Exception e) {
							}
						}
						c.updateDiemTichLuy(cct.clanWar_point, true);
						c.point_tichluy_ct+=cct.clanWar_point;
//					c.teamCT = -1;
						c.sendMessage(MessageCreator.createMsgTimeCountdown(c.clanWar_point+"", 10, -1,Char.ID_POINT_CT,0,508));
						ItemTemplate tp = Map.All_ITEM_TEMPLATE.get(ItemTemplate.LENH_BAI_NGU_HANH);
						Item it1 = new Item(tp);
						c.addItemInventory(it1);
						
						Database.instance.saveOrtherLog("", c.charname,personalInfoLog, "fnct");
					}else {
						if(c!=null){
							c.updateDiemTichLuy(cct.clanWar_point, true);
							c.point_tichluy_ct+=cct.clanWar_point;
						}else Database.instance.updatePointTichLuy(cct.name,cct.clanWar_point);
						
						Database.instance.saveOrtherLog("", cct.name,"khong online or ko co mat trong chien truong khi ket thuc", "fnct");
					}
					Database.instance.doAddCharChienTruong(cct);
					
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			for(int i = 0; i < Team2.size();i++){
				CharChientruong cct=Team2.get(i);
				try {
					Char c=CharManager.instance.getByUserID(Team2.get(i).userId);
					if(c!=null){
//						c.danhhieuCT=-1;
						c.updateDiemTichLuy(cct.clanWar_point, true);
						c.point_tichluy_ct+=Team2.get(i).clanWar_point;
					}else {
						Database.instance.updatePointTichLuy(cct.name,cct.clanWar_point);
					}
					Database.instance.saveOrtherLog("", cct.name,"reset danh hieu khi thua va nhan dc "+Team2.get(i).clanWar_point+" diem tich luy", "fnct");
					cct.danhhieuCT=-1;
					Database.instance.doAddCharChienTruong(cct); 					
				} catch (Exception e) {
				}
			}
		}else if(pointT1 == pointT2){
			notify += " "+Text.LUONG_BAI_CAU_THUONG;
			for(int i = 0; i < Team1.size();i++){
				try {
					CharChientruong cct=Team1.get(i);
					Char c=CharManager.instance.getByUserID(cct.userId);
					if(c!=null&&c.map.isMapMineral()){
						charonline.add(c);
						c.doAddClanWarPoint(300,false);
						String personalInfoLog ="CT ket thuc."+c.charname+" team "+c.getTeamCT()+" hoa :"+c.clanWar_point+"/";
						personalInfoLog +=c.clanWar_point;
						int exp=c.getExpChienTruong();
						if(exp>0){
							try {
								Map.addXPForCharNoItem(c, exp,false);
							} catch (Exception e) {
							}
						}
						c.point_tichluy_ct+=cct.clanWar_point;
						c.sendMessage(MessageCreator.createMsgTimeCountdown(c.clanWar_point+"", 10, -1,Char.ID_POINT_CT,0,508));
						Database.instance.saveOrtherLog("", c.charname,personalInfoLog, "fnct");
					}else {
						if(c!=null){
							c.updateDiemTichLuy(cct.clanWar_point, true);
							c.point_tichluy_ct+=cct.clanWar_point;
						}else Database.instance.updatePointTichLuy(cct.name,cct.clanWar_point);
						
						Database.instance.saveOrtherLog("", cct.name,"khong online or ko co mat trong chien truong khi ket thuc", "fnct");
					}
					Database.instance.doAddCharChienTruong(cct);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			for(int i = 0; i < Team2.size();i++){
				try {
					CharChientruong cct=Team2.get(i);
					Char c=CharManager.instance.getByUserID(cct.userId);
					if(c!=null&&c.map.isMapMineral()){
//					c.clanWar_point+=300;
						charonline.add(c);
						c.doAddClanWarPoint(300,false);
						String personalInfoLog ="CT ket thuc."+c.charname+" team "+c.getTeamCT()+" hoa :"+c.clanWar_point+"/";
						personalInfoLog +=c.clanWar_point;
						int exp=c.getExpChienTruong();
						if(exp>0){
							try {
								Map.addXPForCharNoItem(c, exp,false);
							} catch (Exception e) {
								// TODO: handle exception
							}
						}
						c.point_tichluy_ct+=cct.clanWar_point;
//					c.teamCT = -1;
						c.sendMessage(MessageCreator.createMsgTimeCountdown(c.clanWar_point+"", 10, -1,Char.ID_POINT_CT,0,508));
						Database.instance.saveOrtherLog("", c.charname,personalInfoLog, "fnct");
					}else {
						if(c!=null){
							c.updateDiemTichLuy(cct.clanWar_point, true);
							c.point_tichluy_ct+=cct.clanWar_point;
						}else Database.instance.updatePointTichLuy(cct.name,cct.clanWar_point);
						
						Database.instance.saveOrtherLog("", cct.name,"khong online or ko co mat trong chien truong khi ket thuc", "fnct");
					}
					Database.instance.doAddCharChienTruong(cct);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}else{
			Util5L.quickSort(Team2, 1);
			int j=0;
			while(j<Team2.size()){
				try {
					Char c=CharManager.instance.getByUserID(Team2.get(j).userId);
					if(c!=null&&c.map.isMapMineral()&&c.isDaiTuong()){
//					chartop.danhhieuCT=
						chartop=c;
						ccTop=Team2.get(j);
						break;
					}
					
				} catch (Exception e) {
					e.printStackTrace();
				}
				j++;
			}
			notify += " "+Text.TA_PHAI_WIN;
			for(int i = 0; i < Team1.size();i++){
				try {
					CharChientruong cct=Team1.get(i);
					Char c=CharManager.instance.getByUserID(Team1.get(i).userId);
					if(c!=null){
						c.danhhieuCT=-1;
						c.updateDiemTichLuy(cct.clanWar_point, true);
						c.point_tichluy_ct+=cct.clanWar_point;
					}else Database.instance.updatePointTichLuy(cct.name,cct.clanWar_point);
					Database.instance.saveOrtherLog("", cct.name,"reset danh hieu khi thua va nhan dc "+cct.clanWar_point+" diem tich luy", "fnct");
					cct.danhhieuCT=-1;
					Database.instance.doAddCharChienTruong(cct);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			for(int i = 0; i < Team2.size();i++){
				try {
					CharChientruong cct=Team2.get(i);
					Char c=CharManager.instance.getByUserID(cct.userId);
					if(c!=null&&c.map.isMapMineral()){
						charonline.add(c);
						c.doAddClanWarPoint(500,false);
						String personalInfoLog ="CT ket thuc."+c.charname+" team "+c.getTeamCT()+" thang :"+c.clanWar_point+"/";
//						c.isWinCT=true;
						personalInfoLog +=c.clanWar_point;
						int exp=c.getExpChienTruong();
						if(chartop!=null&&c.id==chartop.id){
							exp=300000;
						}
						if(exp>0){
							try {
								Map.addXPForCharNoItem(c, exp,false);
							} catch (Exception e) {
							}
						}
						c.updateDiemTichLuy(cct.clanWar_point, true);
						c.point_tichluy_ct+=cct.clanWar_point;
//					c.teamCT = -1;
						c.sendMessage(MessageCreator.createMsgTimeCountdown(c.clanWar_point+"", 10, -1,Char.ID_POINT_CT,0,508));
						
						ItemTemplate tp = Map.All_ITEM_TEMPLATE.get(ItemTemplate.LENH_BAI_NGU_HANH);
						Item it1 = new Item(tp);
						c.addItemInventory(it1);
						
						Database.instance.saveOrtherLog("", c.charname,personalInfoLog, "fnct");
					}else{
						if(c!=null){
//							c.danhhieuCT=-1;
							c.updateDiemTichLuy(cct.clanWar_point, true);
							c.point_tichluy_ct+=cct.clanWar_point;
						}else Database.instance.updatePointTichLuy(cct.name,cct.clanWar_point);
						Database.instance.saveOrtherLog("", cct.name,"khong online or ko co mat trong chien truong khi ket thuc", "fnct");
					}
					Database.instance.doAddCharChienTruong(cct);
				} catch (Exception e) {
					e.printStackTrace();
				}
//				Team2.get(i).isWinCT = true;
			}
		}
		while(Team1.size()>0){
			Database.instance.doAddCharChienTruong(Team1.remove(0));
		}
		while(Team2.size()>0){
			Database.instance.doAddCharChienTruong(Team2.remove(0));
		}
		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(notify));
		String infoitemuse="";
		int luonguse=0;
		// save thong tin finish chien truong lai cho nay
		for (ItemUsing item: all_item_use.values()) {
			ItemTemplate ittemp=Map.All_ITEM_TEMPLATE.get(item.id);
			infoitemuse+=ittemp.name+"_"+item.quanlity;
			luonguse+=ittemp.priceShop;
		}
		teamWin=chartop!=null?chartop.teamCT:2;
		Database.instance.saveInfoChienTruong(chartop!=null?(chartop.getName()+"_"+chartop.clanWar_point):"", infoitemuse, chartop!=null?chartop.teamCT:2,"team1: "+point_team1+" > team2: "+point_team2+" totalluong: "+hMemberCT.size()*2+" luong su dung: "+luonguse+" sonha team1: "+MapMineral.getNhaChinh(0)+","+" sonha team2: "+MapMineral.getNhaChinh(1));
		// cong luong online cho nay
		int totalluong=hMemberCT.size()*2;
		int sizechar=charonline.size();
		if(sizechar<1)
			sizechar=1;
			
		int luong=totalluong/sizechar;
		if(totalluong%sizechar>=5)
			luong++;
		if(luong<2)
			luong=2;
				
		for(int i=0;i<charonline.size();i++){
			try {
//				String info ="Luong khoa truoc khi nhan "+charonline.get(i).getLuongLock();
				charonline.get(i).addLuong(luong);
//				info+="Luong khoa sau khi nhan "+charonline.get(i).getLuongLock();
				Database.instance.saveOrtherLog("", charonline.get(i).charname, "nhan "+luong+" chien truong."/*+info*/, "luongct");
			} catch (Exception e) {
			}
		}
		charonline.removeAllElements();
		hMemberCT.clear();
		if(chartop!=null){
			if(chartop.teamCT==0){
				chartop.danhhieuCT=EffectManager.EFF_NGUYEN_SOAI;
			}else if(chartop.teamCT==1){
				chartop.danhhieuCT=EffectManager.EFF_NGUYEN_SOAI_2;
			}
			ccTop.danhhieuCT=chartop.danhhieuCT;
			Database.instance.doAddCharChienTruong(ccTop);
		}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public synchronized static void playerRegCT(Char p){ 
		if(hMemberCT.get(p.userID) != null){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DA_BAO_DANH));
			return;
		}
		if(hMemberCT.size()>=500){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.HET_CHO));
			return;
		}
		CharChientruong ct=new CharChientruong();
		ct.userId=p.userID;
		ct.luchien=p.calLucChien();
		hMemberCT.put(p.userID, ct);
		vCharRegister.add(ct);
		ct.level=(short)p.lvDetail.lv;
		ct.exp=p.lvDetail.getExp();
		String infoLog = "";
		if(p.getLuongLock() >= Char.getPriceRegChienTruong()){
			infoLog = "Luong khoa truoc khi dang ky "+p.getLuongLock();
			p.subLuongLock(Char.getPriceRegChienTruong());
			infoLog += ">> Luong khoa sau khi dang ky "+p.getLuongLock();
		}else{
			infoLog = "Luong khi dang ky: "+p.getLuong();
			p.subLuong(Char.getPriceRegChienTruong());
			infoLog += " > luong sau khi dk "+p.getLuong();
		}
		p.clanWar_point = 10;
		ct.clanWar_point=10;
		p.calculateAttrib(false);
//		p.isWinCT = false;
		p.danhhieuCT=-1;
		p.deleteDanhHieuCt();
		ct.name=p.charname;
		p.sendMessage(MessageCreator.createServerNotifyWhite(Text.DANG_KY_THANH_CONG));
		Database.instance.saveOrtherLog("", p.charname,"dang ky ct. "+infoLog, "regct");
		Database.instance.doAddCharChienTruong(ct);
		p.sendMessage(MessageCreator.createCharUpdateMoneyMessage(p));
		p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
	}
	public static Vector<CharChientruong> sort(Vector<CharChientruong> sort) {
        Vector<CharChientruong> v = new Vector<CharChientruong>();
        for(int count = 0; count < sort.size(); count++) {
        	CharChientruong c = sort.elementAt(count);
            int i = 0;
            for (i = 0; i < v.size(); i++) {
            	CharChientruong cp = v.elementAt(i);
                if (cp.level < c.level) {
                    v.insertElementAt(c, i);
                    break;
                }
            }
            if (i >= v.size()) {
                v.addElement(c);
            }
        }
        return v;
    }
	
	public static <T> void sort(List<T> list, sortCharChienTruong c) {
		   if(AdminHandler.isStopServer)
			   return;
	        Object[] a = list.toArray();
	        Arrays.sort(a, (Comparator)c);
	        ListIterator i = list.listIterator();
	        for (int j=0; j<a.length; j++) { 
	     	   if(AdminHandler.isStopServer)
	    		   return;
	         	Clan dt = (Clan)a[j];
	            i.next();
	            i.set(dt);
	            //dt.setRank(c.type, j);
	        }
	    }
	static class sortCharChienTruong implements Comparator<CharChientruong>{
		public int type=0;
		public sortCharChienTruong(int type) {
			this.type=type;
		}
		public int compare(CharChientruong o1, CharChientruong o2) {
			if(o1.getLucChien(type)<= o2.getLucChien(type))
		         return 1;
	        else if(o1.getLucChien(type)>o2.getLucChien(type))
	            return -1;
		     return 0;
		}
		
	  
	}
	public static void sortAll() {
		sort(vCharRegister, new sortCharChienTruong(0));
	}
	
	public static int countTeam1=0;
	public static int countTeam2=0;
	public synchronized static void addPlayerInWar(int team,int value){
		if(team==0){
			countTeam1+=value;
			if(countTeam1>Team1.size())
				countTeam1=Team1.size();
			if(countTeam1<0)
				countTeam1=0;
		}else {
			countTeam2+=value;
			if(countTeam2>Team2.size())
				countTeam2=Team2.size();
			if(countTeam2<0)
				countTeam2=0;
		}
	}
	public static int getAllRegion(){
		int rg=hMemberCT.size()/40;
		if(hMemberCT.size()%40!=0)
			rg++;
		if(rg<3){
			rg=3;
		}else
		if(rg>25)
			rg=25;
		return rg;
	}
}
