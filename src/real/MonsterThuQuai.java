package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import util.Util5L;
import data.Database;
import data.Item;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;

public class MonsterThuQuai extends normalBoss {
	public MonsterThuQuai(Map mapLiveIn,MonsterTemplate template ,int x, int y,int level) {
		super(mapLiveIn,template,x, y,level);
		xp = 100000;
//		nNglPhiPhong = 10;
	}
	@Override
	public void update() {
		super.update();
		monster_regen();
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			lastTimeAttack = now;
			byte fsize = 0;
			int ntarget = 1;
			Vector<LiveActor> allTatget = new Vector<LiveActor>();
			Vector<Integer> allDam = new Vector<Integer>();
			try {
				allTatget.add(target);
				// Dung cho client cu
				int ahp = attackDam(target, 0, 0);
				if(ahp<=0){
					target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_NE));
				}
				if(havecrit(target)){
					int dl=target.getLevel()-level;
					if(dl<0){
						int damcrit=(ahp/3)*Map.abs(dl);
						if(ahp+damcrit<2000000000)
							ahp+=damcrit;
						else ahp=1500000000+Map.r.nextInt(10000000)+1;
						
						target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_CHIMANG));
					}
				}				
				ahp -= target.subAttacked(ahp,this); // check option item cao cap
				allDam.add(ahp);
				Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
				m.dos.writeByte(1);
				m.dos.writeShort(id); // A
				m.dos.writeInt(this.hp);
				m.dos.writeByte(target.cat);
				m.dos.writeByte(ntarget);// so luong muc tieu bi danh
				
				for (int i = 0; i < ntarget; i++) {
					m.dos.writeShort(allTatget.get(i).id); // id muc tieu bi
															// danh
					m.dos.writeInt(allDam.get(i)); // HP mat di dung cho ban moi
					allTatget.get(i).hp -= ahp;
					if (allTatget.get(i).hp < 0) {
						allTatget.get(i).hp = 0;
					}
					m.dos.writeInt(allTatget.get(i).hp); // HP con lai
//					m.dos.writeByte(0);// chua biet dung lam gi
					allTatget.get(i).setThucDay();
					try{
						allTatget.get(i).doPhanKich((Char)allTatget.get(i), this);
					}catch(Exception e){
					}
				}

				m.dos.writeByte(idskill);// hp<= thi trien skill die
				m.dos.writeByte(fsize);
				target.sendToNearPlayer(m);
				target.sendMessage(m);
				
				if (target.hp <= 0) {
					target.onDie(target, -1,this);
					target.sendMenuDie("quai giet 1");
				}
				else {
				}
				int backDam = 0;
				if (target.haveBackDam()) {
					int pc = target.getBackDam();
					backDam += ahp * pc / Char.PC_DIV;
					
				}
				if (backDam > 0&&!isMonsterCapCha()) {
					hp -= backDam;
//					System.out.println("MONSTER BI PHANDON: "+backDam);
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					if (hp <= 0)
						onDie(target, 1,this);
					// gui cap nhat mau ve cho client
//					map.sendAllPlayer(m, backDam)
				}
				if(target.isKhangDonDanh()){
					int bd = target.khang_don_danh_pp(ahp);
					if(bd>0){
						if(countMonsterMinion()<=0){
						hp-=bd;
						if(hp<=0){
							hp=0;
							onDie(target, 0,null);
						}
						subHitDie(100,"attack monsterthuquai");
						}
						ahp = 0;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					}
				}
//				System.out.println("CON MA DANH NGUOI "+ahp);
				if(isMonsterCapCha()){
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(target, 0, 0, Item.COLOR_YELLOW, "","mons 1",-1), region);
				}
				m.cleanup();
			} catch (Exception e1) {
				// e1.printStackTrace();
			}
		}
	}
	@Override
	protected byte getskillActtack() {
		return skill[0];
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			
		removeAllEff();
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return;
		}
		Char p = null;
		if (actor != null)
			p = ((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		Message m = null;
		try {
			map.getRegion(region).monstersTemp.add(id);
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if(EventTrungThu.isEventTrungThu()){
				short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
				ItemTemplate itemtemplate1 = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
				Item it1 = new Item(itemtemplate1);
				it1.x = x + Map.r.nextInt(10);
				it1.y = y + Map.r.nextInt(10);
				it1.colorName = 0;
				it1.belong = p.userID;
				it1.quantity= 10 *(level / 10 - 2);
				if (map.addItemDrop(it1,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it1));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it1));
					actor.addItemAutoGet(it1);
				}	
			}
			int bonusPC = 0;
			if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
				bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();	
			byte colorNguyenlieu = Item.COLOR_WHITE;
			int rate = r.nextInt(10000);
			if(rate < 500+bonusPC)
				colorNguyenlieu = Item.COLOR_ORANGE;
			else if(rate < 500 + 1000+bonusPC)
				colorNguyenlieu = Item.COLOR_VIOLET;
			else if(rate < 500 + 1000 + 2000+bonusPC)
				colorNguyenlieu = Item.COLOR_YELLOW;
			else if(rate < 500 + 1000 + 2000 + 3000+bonusPC)
				colorNguyenlieu = Item.COLOR_BLUE;
			Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
			if(it!=null){
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.belong = p.userID;
				it.quantity = Util5L.random(1, 3);
				if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
				}
			}
			if(Map.onoffbanghoi){
				if(r.nextInt(100) < 5){
					if(p.getClan()!=null){
						Short[] manhbanhdo = {ItemTemplate.MANH_BAN_DO_1,ItemTemplate.MANH_BAN_DO_2,ItemTemplate.MANH_BAN_DO_3,ItemTemplate.MANH_BAN_DO_4};
						Item it1 = new Item(Map.All_ITEM_TEMPLATE.get(manhbanhdo[r.nextInt(manhbanhdo.length)]));
						it1.x = x + Map.r.nextInt(10);
						it1.y = y + Map.r.nextInt(10);
						if (map.addItemDrop(it1,actor)) {
//							actor.sendMessage(Char.writeActorPos(p, it1));
//							actor.sendToNearPlayer(Char.writeActorPos(p, it1));
							actor.addItemAutoGet(it1);
						}
					}
				}
				if(r.nextInt(100) < 10){
					if(p.getClan() != null){
						Short[] nglBang = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC,ItemTemplate.LONG_THACH};
						Item it1 = new Item(Map.All_ITEM_TEMPLATE.get(nglBang[r.nextInt(nglBang.length)]));
						it1.x = x + Map.r.nextInt(10);
						it1.y = y + Map.r.nextInt(10);
						if (map.addItemDrop(it1,actor)) {
//							actor.sendMessage(Char.writeActorPos(p, it1));
//							actor.sendToNearPlayer(Char.writeActorPos(p, it1));
							actor.addItemAutoGet(it1);
						}
					}
				}
			}
			if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){
				
				short idNguyenLieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
				ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
				Item qua = new Item(itemtemplate);
				qua.x = x + Map.r.nextInt(10);
				qua.y = y + Map.r.nextInt(10);
				qua.belong = p.userID;
				qua.quantity= r.nextInt(10)+1;
				if (map.addItemDrop(qua,actor)) {
					actor.sendMessage(Char.writeActorPos((Char) actor, qua));
					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, qua));
					actor.addItemAutoGet(qua);
				}
			}
			if(EventNguuLangChucNu.isEventNguuLangChucNu()){
				if(EventNguuLangChucNu.isTimeThuThan()){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","Thụ Thần")));
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu thu than","getkhoavn");
				}
			}
			if(EventNguuLangChucNu.isEventGioTo()){
				if(EventNguuLangChucNu.isTimeThuThan()){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, khoa));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, khoa));
						actor.addItemAutoGet(khoa);
					}
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","Thụ Thần")));
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu thu than","getkhoavn");
				}
			}
			if(EventNoel2019.isEventNoel()){
				if(Map.r.nextInt(100)<10){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.HOA_TUYET));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
				}
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			p.checkFinishQuestAnMay(QuestTemplate.TYPE_THAM_GIA_HAI_QUA, 0, 0, 0);
			p.checkFinishQuestForOtherClanMember(QuestTemplate.TYPE_THAM_GIA_HAI_QUA, 0, 0, 0);
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		boolean haveQuaVang = false, haveQuaTim = false, haveQuaCam = false;
		if(map.getRegion(region).get_qua_hoang_kim(RegionHaiQua.QUA_VANG)>0)
			haveQuaVang = true;
		if(map.getRegion(region).get_qua_hoang_kim(RegionHaiQua.QUA_TIM)>0)
			haveQuaTim = true;
		if(map.getRegion(region).get_qua_hoang_kim(RegionHaiQua.QUA_CAM)>0)
			haveQuaCam = true;
		int idMonsterTemplate = RegionHaiQua.ID_CAY_VANG;
		if(haveQuaVang&&haveQuaTim&&haveQuaCam){
			if(r.nextInt(3000)<1000)
				idMonsterTemplate = RegionHaiQua.ID_CAY_TIM;
			else if(r.nextInt(3000)<2000)
				idMonsterTemplate = RegionHaiQua.ID_CAY_CAM;
		}else if(haveQuaVang&&haveQuaTim&&!haveQuaCam){
			if(r.nextInt(100)<50)
				idMonsterTemplate = RegionHaiQua.ID_CAY_TIM;
		}else if(haveQuaVang&&haveQuaCam&&!haveQuaTim){
			if(r.nextInt(100)<50)
				idMonsterTemplate = RegionHaiQua.ID_CAY_CAM;
		}else if(haveQuaCam&&haveQuaTim&&!haveQuaVang){
			if(r.nextInt(100)<50)
				idMonsterTemplate = RegionHaiQua.ID_CAY_CAM;
			else idMonsterTemplate = RegionHaiQua.ID_CAY_TIM;
		}
		byte typeQua = 0;
		if(idMonsterTemplate == RegionHaiQua.ID_CAY_VANG)
			typeQua = RegionHaiQua.QUA_VANG;
		else if(idMonsterTemplate == RegionHaiQua.ID_CAY_CAM)
			typeQua = RegionHaiQua.QUA_CAM;
		else typeQua = RegionHaiQua.QUA_TIM;
		DaoTien mt = new DaoTien(map,Map.monsterTemplates.get(idMonsterTemplate),x,y);
		mt.region = region;
		mt.id = map.getRegion(region).inIdMonster();
		map.getRegion(region).minions.add(mt);
		map.getRegion(region).set_qua_hoang_kim(typeQua,(byte)(map.getRegion(region).get_qua_hoang_kim(typeQua)-1));
		if(p.getClan()!=null)
			p.getClan().addPointCongHien(1);
		try {
			Map.addXPForCharNoItem(p,EventWorldCup.isEventWorldCup()?100000:50000, true);
		} catch (IOException e) {
		}
		EventWorldCup.dropToken(p, EventWorldCup.THU_YEU);
		}
//		map.getRegion(region).addExtraMonster(mt);
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		return actor.getMaxHp()/20;
	}
	long lastTimeRegen;
	short delayRegen = 1500;
	public void monster_regen() {
		long now = System.currentTimeMillis();
		if (now - lastTimeRegen > delayRegen ) {
			if (hp < maxhp) {
				long crHit =(long)hp*maxhitDie/maxhp;
				int mauChenhLech = 0;
				if(crHit < hitDie ){
					mauChenhLech =(int)((long)maxhp*(hitDie - crHit)/maxhitDie);
					hp += mauChenhLech;
				}
				for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
					Char c = map.getAllPlayerInRegion(region).get(i);
					if (c.near(this, 320))
						c.sendMessage(MessageCreator.createMsgUpdateMpHp(this, mauChenhLech, 0,
								NameOptionItem.COLOR_ITEM_WHITE, "", "monster regen", -1));
				}
			}
			lastTimeRegen = now;
		}
	}
	@Override
	public int getTimeReborn() {
		return -1;
	}
	@Override
	public synchronized void bossDropItem(Char p) {	
	}
//	int nNglPhiPhong = 10;
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {

		if(p == null)
			return;
		if(isDead)
			return;
		Item it = null;
		if(MapHaiQua.canDropNglGhepPP()){
			it = Map.dropNglGhepPP();
			it.x = x + Map.r.nextInt(20);
			it.y = y + Map.r.nextInt(20);
			it.belong = p.userID;
			if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//				p.sendMessage(Char.writeActorPos(p, it));
//				p.sendToNearPlayer(Char.writeActorPos(p, it));
				p.addItemAutoGet(it);
			}
		}
		if(MapHaiQua.canDropNglNCPP()){
			byte colorNguyenlieu = Item.COLOR_BLUE;
			int rate = r.nextInt(10000);
			if(rate < 500)
				colorNguyenlieu = Item.COLOR_ORANGE;
			else if(rate < 500 + 1000)
				colorNguyenlieu = Item.COLOR_VIOLET;
			else if(rate < 500 + 1000 + 3000)
				colorNguyenlieu = Item.COLOR_YELLOW;
			it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
			it.x = x + Map.r.nextInt(20);
			it.y = y + Map.r.nextInt(20);
			it.belong = p.userID;
			if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//				p.sendMessage(Char.writeActorPos(p, it));
//				p.sendToNearPlayer(Char.writeActorPos(p, it));
				p.addItemAutoGet(it);
			}
		}
	}
	@Override
	public boolean isThuYeu() {
		return true;
	}
	@Override
	public int getPointHoatDong(Char p) {
		return 50;
	}
}
