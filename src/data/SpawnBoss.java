
package data;

import java.util.Vector;

import real.Actor;
import real.Boss;
import real.Boss73;
import real.Boss74;
import real.Boss91;
import real.BossNguoiTuyet;
import real.EventHalloween;
import real.Map;
import real.MessageCreator;
import real.Monster;
import real.RealController;
import real.normalBoss;
import server.TeamServer;

public class SpawnBoss {
	public SpawnBoss() {
		// instance=this;
		Database.instance.loadTimeBoss();
		loadBoss();
		runSpawnBossThread();
	}
	public static short BossPosition[][][] = {
			{ { 13, 30, 15 }, { 13, 20, 42 }, { 15, 17, 43 }, { 15, 32, 37 },
					{ 14, 28, 31 }, { 14, 14, 16 }, { 25, 25, 17 }, { 25, 24, 45 } },
					
			{ { 22, 10, 38 }, { 22, 45, 6 }, { 30, 12, 42 }, { 30, 23, 17 }, { 24, 66, 41 }, { 24, 37, 8 },
					{ 20, 22, 14 }, { 20, 38, 37 } },
					
			{ { 19, 18, 23 }, { 19, 40, 42 }, { 21, 13, 28 }, { 21, 41, 40 }, /*{ 33, 37, 30 }, { 33, 5, 12 },*/
					{ 41, 35, 59 }, { 41, 4, 13 } } ,
					
			{ { 80, 29, 23 }, { 81, 24, 33 }, { 82, 23, 17 }, { 83, 25, 29 }},// 6x
			
			{ { 44, 24, 19 }, { 44, 10, 37 }, { 44, 32, 51 } } // boss nguoi tuyet
					
	};
	public static long timeLiveBoss[]=new long[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
	public static int ID_TEMPLATE_BOSS[][]={
		{76,76,76,76,76},
		{91,91,91,91,91},
		{101,101,101,101,101},
		{74,74,74,74,74},
		{139,139,139,139,139}
	};
	public static int region3x=0,region4x=0,region5x=0,region6x=0,region7x=0;
//	public static boolean is_tha_boss[]={false,false,false};
	public static void setTimeLiveBoss(int idTemplate,long time,int idRegion){
		if(idTemplate==76){
			timeLiveBoss[idRegion]=time;
			Database.instance.updateTimeLiveBoss(idRegion+1, time);
			allBoss.get(idRegion).bornTime=time;
			int count=0;
			for(int i=0;i<5;i++){
				allBoss.get(i).bornTime=time;
				if(allBoss.get(i).isDead)
					count++;
			}
			if(count>=5){
				int position = Map.r.nextInt(BossPosition[0].length);
				int mapID = BossPosition[0][position][0];
				m35 = RealController.mapList.get(mapID);
				x35=BossPosition[0][position][1] * Map.size;
				y35=BossPosition[0][position][2] * Map.size;
				region3x=Map.r.nextInt(5);
			}
		}else if(idTemplate==91){
			timeLiveBoss[idRegion+5]=time;
			Database.instance.updateTimeLiveBoss(idRegion+1+5, time);
			allBoss.get(idRegion+5).bornTime=time;
			int count=0;
			for(int i=5;i<10;i++){
				allBoss.get(i).bornTime=time;
				if(allBoss.get(i).isDead)
					count++;
			}
			if(count>=5){
				int position = Map.r.nextInt(BossPosition[1].length);
				int mapID = BossPosition[1][position][0];
				m45 = RealController.mapList.get(mapID);
				x45=BossPosition[1][position][1] * Map.size;
				y45=BossPosition[1][position][2] * Map.size;
				region4x=Map.r.nextInt(5);
			}
		}else if(idTemplate==101){
			timeLiveBoss[idRegion+10]=time;
			Database.instance.updateTimeLiveBoss(idRegion+1+10, time);
			allBoss.get(idRegion+10).bornTime=time;
			int count=0;
			for(int i=10;i<15;i++){
				allBoss.get(i).bornTime=time;
				if(allBoss.get(i).isDead)
					count++;
			}
			if(count>=5){
				int position = Map.r.nextInt(BossPosition[2].length);
				int mapID = BossPosition[2][position][0];
				m55 = RealController.mapList.get(mapID);
				x55=BossPosition[2][position][1] * Map.size;
				y55=BossPosition[2][position][2] * Map.size;
				region5x=Map.r.nextInt(5);
			}
		}else if(idTemplate == 74){
			timeLiveBoss[idRegion+15]=time;
			Database.instance.updateTimeLiveBoss(idRegion+1+15, time);
			allBoss.get(idRegion+15).bornTime=time;
			int count=0;
			for(int i=15;i<20;i++){
				allBoss.get(i).bornTime=time;
				if(allBoss.get(i).isDead)
					count++;
			}
			if(count>=5){
				int position = Map.r.nextInt(BossPosition[3].length);
				int mapID = BossPosition[3][position][0];
				m65 = RealController.mapList.get(mapID);
				x65=BossPosition[3][position][1] * Map.size;
				y65=BossPosition[3][position][2] * Map.size;
				region6x=Map.r.nextInt(5);
			}
		}else if(idTemplate == 139){
			timeLiveBoss[idRegion+20]=time;
			Database.instance.updateTimeLiveBoss(idRegion+1+20, time);
			allBoss.get(idRegion+20).bornTime=time;
			int count=0;
			for(int i=20;i<25;i++){
				allBoss.get(i).bornTime=time;
				if(allBoss.get(i).isDead)
					count++;
			}
			if(count>=5){
				int position = Map.r.nextInt(BossPosition[4].length);
				int mapID = BossPosition[4][position][0];
				m75 = RealController.mapList.get(mapID);
				x75=BossPosition[4][position][1] * Map.size;
				y75=BossPosition[4][position][2] * Map.size;
				region7x=Map.r.nextInt(5);
			}
		}
	}
	public static void loadBoss(){
		for(int i=0;i<ID_TEMPLATE_BOSS[0].length;i++){
			Monster boss = new normalBoss(null,Map.monsterTemplates.get(ID_TEMPLATE_BOSS[0][i]), 0, 0,35);
			allBoss.add(boss);
			boss.region=i;
			boss.isDead=true;
			boss.bornTime=timeLiveBoss[i];
			/*boss.id = (short) m.getRegion(region).genIDBoss();
			boss.region = region;
			boss.hitDie = boss.maxhitDie = 800;
			m.getRegion(region).addMonster(boss.id, boss);*/
		}
		for(int i=0;i<ID_TEMPLATE_BOSS[1].length;i++){
			Monster boss = new Boss91(null,Map.monsterTemplates.get(ID_TEMPLATE_BOSS[1][i]), 0, 0,45);
			boss.region=i;
			boss.isDead=true;
			boss.bornTime=timeLiveBoss[i+5];
			allBoss.add(boss);
			/*boss.id = (short) m.getRegion(region).genIDBoss();
			boss.region = region;
			boss.hitDie = boss.maxhitDie = 1300;
			m.getRegion(region).addMonster(boss.id, boss);*/
		}
		for(int i=0;i<ID_TEMPLATE_BOSS[2].length;i++){
			Monster boss = new Boss73(null,Map.monsterTemplates.get(ID_TEMPLATE_BOSS[2][i]),0, 0,55);
			boss.region=i;
			boss.isDead=true;
			boss.bornTime=timeLiveBoss[i+10];
			allBoss.add(boss);
			/*boss.id = m.getRegion(region).genIDBoss();
			boss.region = region;
			boss.hitDie = boss.maxhitDie = 2000;
			m.getRegion(region).addMonster(boss.id, boss);*/
		}
		for(int i=0;i<ID_TEMPLATE_BOSS[3].length;i++){
			Monster boss = new Boss74(null,Map.monsterTemplates.get(ID_TEMPLATE_BOSS[3][i]), 0, 0,65);
			boss.region=i;
			boss.isDead=true;
			boss.bornTime=timeLiveBoss[i+15];
			allBoss.add(boss);
			/*boss.id = m.getRegion(region).genIDBoss();
			boss.region = region;
			boss.hitDie = boss.maxhitDie = 4000;
			m.getRegion(region).addMonster(boss.id, boss);*/
		}
		for(int i=0;i<ID_TEMPLATE_BOSS[4].length;i++){
			Monster boss = new BossNguoiTuyet(null,Map.monsterTemplates.get(ID_TEMPLATE_BOSS[4][i]), 0, 0,75);
			boss.region=i;
			boss.isDead=true;
			boss.bornTime=timeLiveBoss[i+20];
			allBoss.add(boss);
			/*boss.id = m.getRegion(region).genIDBoss();
			boss.region = region;
			boss.hitDie = boss.maxhitDie = 4000;
			m.getRegion(region).addMonster(boss.id, boss);*/
		}
		int position = Map.r.nextInt(BossPosition[0].length);
		int mapID = BossPosition[0][position][0];
		m35 = RealController.mapList.get(mapID);
		x35=BossPosition[0][position][1] * Map.size;
		y35=BossPosition[0][position][2] * Map.size;

		position = Map.r.nextInt(BossPosition[1].length);
		mapID = BossPosition[1][position][0];
		m45 = RealController.mapList.get(mapID);
		x45=BossPosition[1][position][1] * Map.size;
		y45=BossPosition[1][position][2] * Map.size;
		
		position = Map.r.nextInt(BossPosition[2].length);
		mapID = BossPosition[2][position][0];
		m55 = RealController.mapList.get(mapID);
		x55=BossPosition[2][position][1] * Map.size;
		y55=BossPosition[2][position][2] * Map.size;
		
		position = Map.r.nextInt(BossPosition[3].length);
		mapID = BossPosition[3][position][0];
		m65 = RealController.mapList.get(mapID);
		x65=BossPosition[3][position][1] * Map.size;
		y65=BossPosition[3][position][2] * Map.size;
		
		position = Map.r.nextInt(BossPosition[4].length);
		mapID = BossPosition[4][position][0];
		m75 = RealController.mapList.get(mapID);
		x75=BossPosition[4][position][1] * Map.size;
		y75=BossPosition[4][position][2] * Map.size;
		
		region3x=Map.r.nextInt(5);
		region4x=Map.r.nextInt(5);
		region5x=Map.r.nextInt(5);
		region6x=Map.r.nextInt(5);
		region7x=Map.r.nextInt(5);
	}
	static Map m35,m45,m55,m65,m75;
	static int x35,x45,x55,x65,x75;
	static int y35,y45,y55,y65,y75;
	private byte delayTimeBoss = 120; //phut
//	public static byte numberBossDie = 5;
	public static Vector<Monster>allBoss=new Vector<Monster>();
//	public static long TimerBossDie=System.currentTimeMillis()+120*60000;
	private void runSpawnBossThread() {
		new Thread(new Runnable() {
			public void run() {
				Thread.currentThread().setName("Thread thả boss");
				System.err.println("THREAD ID: " + Thread.currentThread().getId());
				while (TeamServer.running) {
					try {
						String info35="",info45="",info55="",info65="",info75="";
						for(int i=0;i<allBoss.size();i++){
							Monster mons=allBoss.get(i);
//							System.out.println(mons.idTemplate+" KIEM TRA BOSS SONG LAI: "+(System.currentTimeMillis()-mons.bornTime)+" "+mons.isDead);
							if(mons.isDead&&(System.currentTimeMillis()-mons.bornTime>=0||Map.adminThaBoss)){
								mons.removeAllEff();
								if(mons.idTemplate==76){
									if(mons.region==region3x){
										mons.isDead=false;
										mons.hp=mons.maxhp;
										mons.map=m35;
										
										mons.id = m35.getRegion(mons.region).genIDBoss();
										mons.x=x35;
										mons.y=y35;
										mons.toX =mons.default_x = x35;
										mons.toY =mons.default_y = y35;
										mons.hitDie = mons.maxhitDie = 2500*100;
										if(EventHalloween.isEventHalloween())
											mons.hitDie = mons.maxhitDie = 4500*100;
										m35.getRegion(mons.region).addMonster(mons.id, mons);
										if(info35.equals("")){
											info35=mons.getName()+Text.NOTIFY_BOSS_POSITION + " tại "+ m35.nameMap;;
											Map.sendMsgAllCharServer(
													MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info35.trim()));
										}
										m35.getRegion(mons.region).haveboss=true;
									}
								}else if(mons.idTemplate==91){
									if(mons.region==region4x){
										mons.isDead=false;
										mons.map=m45;
										mons.hp=mons.maxhp;
										mons.id = m45.getRegion(mons.region).genIDBoss();
										mons.hitDie = mons.maxhitDie = 3000*100;
										if(EventHalloween.isEventHalloween())
											mons.hitDie = mons.maxhitDie = 6000*100;
										mons.x=x45;
										mons.y=y45;
										mons.toX =mons.default_x = x45;
										mons.toY =mons.default_y = y45;
										m45.getRegion(mons.region).addMonster(mons.id, mons);
										if(info45.equals("")){
											info45=mons.getName()+Text.NOTIFY_BOSS_POSITION + " tại "+ m45.nameMap;;
											Map.sendMsgAllCharServer(
													MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info45.trim()));
										}
										m45.getRegion(mons.region).haveboss=true;
									}
								}else if(mons.idTemplate==101){
									if(mons.region==region5x){
										mons.isDead=false;
										mons.map=m55;
										mons.hp=mons.maxhp;
										mons.x=x55;
										mons.y=y55;
										mons.toX =mons.default_x = x55;
										mons.toY =mons.default_y = y55;
										mons.id = m55.getRegion(mons.region).genIDBoss();
										mons.hitDie = mons.maxhitDie = 3500*100;
										if(EventHalloween.isEventHalloween())
											mons.hitDie = mons.maxhitDie = 4500*100;
										m55.getRegion(mons.region).addMonster(mons.id, mons);
										if(info55.equals("")){
											info55=mons.getName()+Text.NOTIFY_BOSS_POSITION + " tại "+ m55.nameMap;;
											Map.sendMsgAllCharServer(
													MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info55.trim()));
										}
										m55.getRegion(mons.region).haveboss=true;
									}
								}else if(mons.idTemplate==74){
									if(mons.region==region6x){
										mons.isDead=false;
										mons.map=m65;
										mons.hp=mons.maxhp;
										mons.x=x65;
										mons.y=y65;
										mons.toX =mons.default_x = x65;
										mons.toY =mons.default_y = y65;
										mons.id = m65.getRegion(mons.region).genIDBoss();
										mons.hitDie = mons.maxhitDie = 4000*100;
										if(EventHalloween.isEventHalloween())
											mons.hitDie = mons.maxhitDie = 7000*100;
										m65.getRegion(mons.region).addMonster(mons.id, mons);
										if(info65.equals("")){
											info65=mons.getName()+Text.NOTIFY_BOSS_POSITION + " tại "+ m65.nameMap;;
											Map.sendMsgAllCharServer(
													MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info65.trim()));
										}
										m65.getRegion(mons.region).haveboss=true;
									}
								}else if(mons.idTemplate == 139){
									if(mons.region==region7x){
										mons.isDead=false;
										mons.map=m75;
										mons.hp=mons.maxhp;
										mons.x=x75;
										mons.y=y75;
										mons.toX =mons.default_x = x75;
										mons.toY =mons.default_y = y75;
										mons.id = m75.getRegion(mons.region).genIDBoss();
										mons.hitDie = mons.maxhitDie = 5000*100;
										if(EventHalloween.isEventHalloween())
											mons.hitDie = mons.maxhitDie = 6000*100;
										m75.getRegion(mons.region).addMonster(mons.id, mons);
										if(info75.equals("")){
											info75=mons.getName()+Text.NOTIFY_BOSS_POSITION + " tại "+ m75.nameMap;;
											Map.sendMsgAllCharServer(
													MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info75.trim()));
										}
										m75.getRegion(mons.region).haveboss=true;
									}
								
								}
							}
						}
						Map.adminThaBoss=false;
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
	private Actor ThaBoss35(Map m,int region,int x,int y){
		Monster boss = new normalBoss(m,Map.monsterTemplates.get(76), x, y,35);
		boss.id = (short) m.getRegion(region).genIDBoss();
		boss.region = region;
		boss.hitDie = boss.maxhitDie = 800*100;
		m.getRegion(region).addMonster(boss.id, boss);
		return boss;
	}
	private Actor ThaBoss45(Map m,int region,int x,int y){
		Monster boss = new Boss91(m,Map.monsterTemplates.get(91), x, y,45);
		boss.id = (short) m.getRegion(region).genIDBoss();
		boss.region = region;
		boss.hitDie = boss.maxhitDie = 1300*100;
		m.getRegion(region).addMonster(boss.id, boss);
		return boss;
	}
	private Actor ThaBoss55(Map m,int region,int x,int y){
		Monster boss = new Boss73(m,Map.monsterTemplates.get(101), x, y,55);
		boss.id = m.getRegion(region).genIDBoss();
		boss.region = region;
		boss.hitDie = boss.maxhitDie = 2000*100;
		m.getRegion(region).addMonster(boss.id, boss);
		return boss;
	}
	private Actor ThaBoss65(Map m,int region,int x,int y){
		Monster boss = new Boss74(m,Map.monsterTemplates.get(74), x, y,65);
		boss.id = m.getRegion(region).genIDBoss();
		boss.region = region;
		boss.hitDie = boss.maxhitDie = 4000*100;
		m.getRegion(region).addMonster(boss.id, boss);
		return boss;
	}
}

