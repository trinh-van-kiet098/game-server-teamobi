package real;


import server.TeamServer;
import util.Util5L;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;

public class EventTet {
	public static boolean isEventTet(){
		return Char.getDayTime(0).compareTo("2026-03-10 23:59:59")<0;
	}
	public static boolean isFinishEventTet(){
		return Char.getDayTime(0).compareTo("2026-03-13 23:59:59")>=0;
	}
	public static boolean is3NgayTet(){
		return Char.getDayTime(0).compareTo("2026-02-17 00:00:00")>=0 && Char.getDayTime(0).compareTo("2026-02-19 23:59:59")<=0;
	}
	public EventTet(){
		if(isEventTet())
			EventTetThread();
	}
	static long timeAppearTruBatGioi=0;
	static boolean thaTruBatGioi = false;
	public static BossTruBatGioi TruBatGioi = null;
	public static Monster BachCotTinh8xa = null;
	public static Monster BachCotTinh8xb = null;
	public static Monster BachCotTinh8xc = null;
	public static Monster BachCotTinh6xa = null;
	public static Monster BachCotTinh6xb = null;
	public static Monster BachCotTinh6xc = null;
	public static Monster BachCotTinh4xa = null;
	public static Monster BachCotTinh4xb = null;
	public static Monster BachCotTinh4xc = null;
	private void EventTetThread(){
		new Thread(new Runnable() {
			@Override
			public void run() {
				Thread.currentThread().setName("Thread Tet");
				timeAppearTruBatGioi=System.currentTimeMillis()+Util5L.getRandomMinMax(10, 30)*60000;
				if(TeamServer.isServerLocal())
					timeAppearTruBatGioi=System.currentTimeMillis()+60000;
				initBachCotTinh1();
				initBachCotTinh2();
				initBachCotTinh3();
				while (TeamServer.running) {
					try {
						if(System.currentTimeMillis()-timeAppearTruBatGioi>=0 || thaTruBatGioi){
							doSummonTruBatGioi();
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
					try {
						Thread.sleep(200);
					} catch (InterruptedException e) {
					}
				}

			}
		}).start();
	}
	public static boolean isItemResetEventTet(int idtemplate){
		int id[]={ItemTemplate.GANG_TRAI_EVT,ItemTemplate.GANG_PHAI_EVT,ItemTemplate.GIAY_TRAI_EVT,ItemTemplate.GIAY_PHAI_EVT,ItemTemplate.GIAP_EVT,
				ItemTemplate.BANH_CHUNG,ItemTemplate.BANH_DAY,ItemTemplate.CAY_NEU,ItemTemplate.VONG_KIM_CO
				,ItemTemplate.PHIEU_CONG_DUC
		};
		for(int i=0;i<id.length;i++){
			if(id[i]==idtemplate)
				return true;
		}
		return false;
	}
	public static short idItemIT[] = {
		ItemTemplate.GANG_TRAI_EVT,ItemTemplate.GANG_PHAI_EVT,ItemTemplate.GIAY_TRAI_EVT,ItemTemplate.GIAY_PHAI_EVT,ItemTemplate.GIAP_EVT,
		ItemTemplate.BANH_CHUNG,ItemTemplate.BANH_DAY,ItemTemplate.CAY_NEU,ItemTemplate.VONG_KIM_CO
	};
	public static int PC_DROP[] = {
		30,50,50,50,30,
		750,750,350,350
	};
	public static Item dropItemET(){
		Item it = null;
		short idItem = idItemIT[Util5L.getIndexRandom(PC_DROP)];
		it = new Item(Map.All_ITEM_TEMPLATE.get(idItem));
		return it;
	}
	public static void doSummonTruBatGioi(){
		Map m = RealController.mapList.get(7);
		TruBatGioi = new BossTruBatGioi(RealController.mapList.get(7),Map.monsterTemplates.get(182), 33*Map.size, 38*Map.size, 80);
		TruBatGioi.map = m;
		TruBatGioi.id = m.getRegion(0).genIDBoss();;
		TruBatGioi.setMaxHp(3000000);
		TruBatGioi.hitDie = TruBatGioi.maxhitDie = 750*100;
		TruBatGioi.region = 0;
		TruBatGioi.timeExist = System.currentTimeMillis() + 15*60000;
		m.getRegion(0).addMonster(TruBatGioi.id, TruBatGioi);
		m.getRegion(0).haveboss = true;
		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Trư Bát Giới đã xuất hiện tại "+m.nameMap));
		timeAppearTruBatGioi = System.currentTimeMillis() + 60*60000;
		System.out.println("");
		System.out.println("TRU BAT GIOI DA XUAT HIEN");
	}
	public static void initBachCotTinh1(){
		Map m = RealController.mapList.get(13);
		BachCotTinh8xa = new BossOngGia(m,Map.monsterTemplates.get(75), 27*Map.size, 25*Map.size, 80,(byte)1);
		BachCotTinh8xa.map = m;
		BachCotTinh8xa.id = m.getRegion(2).genIDBoss();;
		BachCotTinh8xa.setMaxHp(2000000);
		BachCotTinh8xa.hitDie = BachCotTinh8xa.maxhitDie = 500*100;
		BachCotTinh8xa.region = 2;
		if(TeamServer.isServerLocal()){
			BachCotTinh8xa.hitDie = BachCotTinh8xa.maxhitDie = 10;
			BachCotTinh8xa.setMaxHp(1000);
		}
		m.getRegion(2).addMonster(BachCotTinh8xa.id, BachCotTinh8xa);
		m.getRegion(2).haveboss = true;
		m = RealController.mapList.get(14);
		BachCotTinh8xb = new BossBaGia(m,Map.monsterTemplates.get(115), 30*Map.size, 16*Map.size, 80,(byte)2);
		BachCotTinh8xb.map = m;
		BachCotTinh8xb.id = m.getRegion(2).genIDBoss();;
		BachCotTinh8xb.setMaxHp(2000000);
		BachCotTinh8xb.hitDie = BachCotTinh8xb.maxhitDie = 500*100;
		BachCotTinh8xb.region = 2;
		if(TeamServer.isServerLocal()){
			BachCotTinh8xb.hitDie = BachCotTinh8xb.maxhitDie = 10;
			BachCotTinh8xb.setMaxHp(1000);
		}
		m.getRegion(2).addMonster(BachCotTinh8xb.id, BachCotTinh8xb);
		m.getRegion(2).haveboss = true;
		m = RealController.mapList.get(17);
		BachCotTinh8xc = new BossPhiDao(m,Map.monsterTemplates.get(73), 23*Map.size, 20*Map.size, 80,(byte)3);
		BachCotTinh8xc.map = m;
		BachCotTinh8xc.id = m.getRegion(2).genIDBoss();;
		BachCotTinh8xc.setMaxHp(2000000);
		BachCotTinh8xc.hitDie = BachCotTinh8xc.maxhitDie = 500*100;
		BachCotTinh8xc.region = 2;
		if(TeamServer.isServerLocal()){
			BachCotTinh8xc.hitDie = BachCotTinh8xc.maxhitDie = 10;
			BachCotTinh8xc.setMaxHp(1000);
		}
		m.getRegion(2).addMonster(BachCotTinh8xc.id, BachCotTinh8xc);
		m.getRegion(2).haveboss = true;
	}
	public static void initBachCotTinh2(){
		Map m = RealController.mapList.get(13);
		BachCotTinh6xa = new BossOngGia(m,Map.monsterTemplates.get(75), 27*Map.size, 25*Map.size, 60,(byte)1);
		BachCotTinh6xa.map = m;
		BachCotTinh6xa.id = m.getRegion(1).genIDBoss();;
		BachCotTinh6xa.setMaxHp(1200000);
		BachCotTinh6xa.hitDie = BachCotTinh6xa.maxhitDie = 300*100;
		BachCotTinh6xa.region = 1;
		if(TeamServer.isServerLocal()){
			BachCotTinh6xa.hitDie = BachCotTinh6xa.maxhitDie= 10;
			BachCotTinh6xa.setMaxHp(1000);
		}
		m.getRegion(1).addMonster(BachCotTinh6xa.id, BachCotTinh6xa);
		m.getRegion(1).haveboss = true;
		//
		m = RealController.mapList.get(14);
		BachCotTinh6xb = new BossBaGia(m,Map.monsterTemplates.get(115), 30*Map.size, 16*Map.size, 60,(byte)2);
		BachCotTinh6xb.map = m;
		BachCotTinh6xb.id = m.getRegion(1).genIDBoss();
		BachCotTinh6xb.setMaxHp(1200000);
		BachCotTinh6xb.hitDie = BachCotTinh6xb.maxhitDie = 300*100;
		BachCotTinh6xb.region = 1;
		if(TeamServer.isServerLocal()){
			BachCotTinh6xb.hitDie = BachCotTinh6xb.maxhitDie = 10;
			BachCotTinh6xb.setMaxHp(1000);
		}
		m.getRegion(1).addMonster(BachCotTinh6xb.id, BachCotTinh6xb);
		m.getRegion(1).haveboss = true;
		//
		m = RealController.mapList.get(17);
		BachCotTinh6xc = new BossPhiDao(m,Map.monsterTemplates.get(73), 23*Map.size, 20*Map.size, 60,(byte)3);
		BachCotTinh6xc.map = m;
		BachCotTinh6xc.id = m.getRegion(1).genIDBoss();;
		BachCotTinh6xc.setMaxHp(1200000);
		BachCotTinh6xc.hitDie = BachCotTinh6xc.maxhitDie = 300*100;
		BachCotTinh6xc.region = 1;
		if(TeamServer.isServerLocal()){
			BachCotTinh6xc.hitDie = BachCotTinh6xc.maxhitDie = 10;
			BachCotTinh6xc.setMaxHp(1000);
		}
		m.getRegion(1).addMonster(BachCotTinh6xc.id, BachCotTinh6xc);
		m.getRegion(1).haveboss = true;
	}
	public static void initBachCotTinh3(){
		Map m = RealController.mapList.get(13);
		BachCotTinh4xa = new BossOngGia(m,Map.monsterTemplates.get(75), 27*Map.size, 25*Map.size, 40,(byte)1);
		BachCotTinh4xa.map = m;
		BachCotTinh4xa.id = m.getRegion(0).genIDBoss();;
		BachCotTinh4xa.setMaxHp(500000);
		BachCotTinh4xa.hitDie = BachCotTinh4xa.maxhitDie = 150*100;
		BachCotTinh4xa.region = 0;
		if(TeamServer.isServerLocal()){
			BachCotTinh4xa.hitDie = BachCotTinh4xa.maxhitDie = 10;
			BachCotTinh4xa.setMaxHp(1000);
		}
		m.getRegion(0).addMonster(BachCotTinh4xa.id, BachCotTinh4xa);
		m.getRegion(0).haveboss = true;
		//
		m = RealController.mapList.get(14);
		BachCotTinh4xb = new BossBaGia(m,Map.monsterTemplates.get(115), 30*Map.size, 16*Map.size, 40,(byte)2);
		BachCotTinh4xb.map = m;
		BachCotTinh4xb.id = m.getRegion(0).genIDBoss();;
		BachCotTinh4xb.setMaxHp(500000);
		BachCotTinh4xb.hitDie = BachCotTinh4xb.maxhitDie = 150*100;
		BachCotTinh4xb.region = 0;
		if(TeamServer.isServerLocal()){
			BachCotTinh4xb.hitDie = BachCotTinh4xb.maxhitDie = 10;
			BachCotTinh4xb.setMaxHp(1000);
		}
		m.getRegion(0).addMonster(BachCotTinh4xb.id, BachCotTinh4xb);
		m.getRegion(0).haveboss = true;
		//
		m = RealController.mapList.get(17);
		BachCotTinh4xc = new BossPhiDao(m,Map.monsterTemplates.get(73), 23*Map.size, 20*Map.size, 40,(byte)3);
		BachCotTinh4xc.map = m;
		BachCotTinh4xc.id = m.getRegion(0).genIDBoss();;
		BachCotTinh4xc.setMaxHp(500000);
		BachCotTinh4xc.hitDie = BachCotTinh4xc.maxhitDie = 150*100;
		BachCotTinh4xc.region = 0;
		if(TeamServer.isServerLocal()){
			BachCotTinh4xc.hitDie = BachCotTinh4xc.maxhitDie = 10;
			BachCotTinh4xc.setMaxHp(1000);
		}
		m.getRegion(0).addMonster(BachCotTinh4xc.id, BachCotTinh4xc);
		m.getRegion(0).haveboss = true;
	}
	static short[] pointCongDuc = {-1,-2,1,2,3,4,5,6,7,8,9,10,20,30,40,50};

	public static Item addPhieuCongDuc(Char p,int type){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIEU_CONG_DUC));
		int[] pcGet = {10,2,200,500,500,1000,1000,700,700,600,400,300,200,100,50,25};
		if(type == 1)
			pcGet = new int[]{50,15,0,0,0,0,0,0,0,0,0,10000,2000,800,300,150};
		if(p.diemCongDuc > 100){
			pcGet[0] = 0;
			pcGet[1] = 0;
		}
		int index = Util5L.getIndexRandom(pcGet);
		int point = pointCongDuc[index];
		ItemOption op = null;
		if(point>0){
			op = new ItemOption(NameOptionItem.DIEM_CONG_DUC);
			op.setValue(point);
			it.allOptionItem.put(op.getIDname(), op);
		}else{
			op = new ItemOption(NameOptionItem.DIEM_CONG_DUC_X);
			op.setValue(point == -1?2:3);
			it.allOptionItem.put(op.getIDname(), op);
		}
		return it;
	}
}
