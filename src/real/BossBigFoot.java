package real;

import java.io.IOException;
import java.util.Vector;

import real.cmd.PartyHandler;
import real.cmd.SkillTemplate;
import util.Util5L;
import io.CMD_SERVER;
import io.Message;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.SpawnBoss;
import data.Text;

public class BossBigFoot extends BossNguoiTuyet {
	private static final byte NORMAL_ATTACK = 0;
	private static final byte SKILL_1 = 1;
	private static final byte SKILL_2 = 2;
	private static final byte SKILL_TRANSFORM = 3;
	int SkillDelay = 10000;
	boolean justHitSkill1 = true,justHitSkill2;
	long timeCrit = 0;
	public BossBigFoot(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		nTrashItemDrop = 100;
	}
	@Override
	public void update() {
		doDamChan();
		super.update();
	}
	private void doDamChan(){
		long now = System.currentTimeMillis();
		if(now - timeCrit > 0 && timeCrit > 0){
			timeCrit = 0;
			bossDoSkill(SKILL_1, (byte) 50, (short) 150, EffectManager.EFF_CHOANG, 3000);
			lastTimeDoSkill = now;
			lastTimeAttack = now;
		}
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if(now - timeSkillHalloween > 25000){
				if(target != null){
					for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
						Char c = map.getAllPlayerInRegion(region).get(i);
						if (c.near(this, 320)) {
							bien_nguoi_thanh_bi(c);	
						}
					}
					target = null;
					timeSkillHalloween = now;
					lastTimeAttack = now;
					lastTimeDoSkill = now;
					return;				
				}
			}
			if (now - lastTimeDoSkill > SkillDelay) {
				if(idskill == SKILL_1){
					timeCrit = System.currentTimeMillis() + 3000;
					EffectManager effAtTru = new EffectManager();
					effAtTru.id = EffectManager.EFF_BOSS_GONG;
					effAtTru.type = EffectManager.TYPE_AT_ACTOR;
					effAtTru.timeExist = System.currentTimeMillis()+3000;
					effAtTru.idActor = id;
					effAtTru.x = x;
					effAtTru.y = y;
					effAtTru.cat = cat;
					effAtTru.paintTop = 1;
					doAddEffect(effAtTru, 0, 0);
					Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
							effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
					sendMessageToChar(m2);
//					bossDoSkill(idskill, (byte) 50, (short) 120, EffectManager.EFF_DONG_BANG, 3000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					justHitSkill1 = true;
					justHitSkill2 = false;
					return;	
				}else if(idskill == SKILL_2){
					bossDoSkill(idskill, (byte) 50, (short) 160, EffectManager.EFF_DONG_BANG, 5000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					justHitSkill2 = true;
					justHitSkill1 = false;
					return;
				}
			}
//			doNormalAttack(now, NORMAL_ATTACK);
			bossDoSkill(NORMAL_ATTACK, (byte) 50, (short) 64, EffectManager.EFF_SUY_YEU, 5000);
			lastTimeAttack = now;
		}
	}
	private static short idEffSkill[][] = { // 0 - effect tai cho boss, 1 eff cho muc tieu
		{EffectManager.EFF_BOSS_DAM_CHAN,-1},
		{EffectManager.EFF_VONG_BANG_BOSS,-1},
		{-1,EffectManager.EFF_MUA_BANG_ROI},
	};
	@Override
	public void bossDoSkill(byte idSkill, byte nTarget, int RangeAtk, short idEff, int timeEff) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int nTagert = 0;
		try {
			int ahp = 0;
			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
				Char c = map.getAllPlayerInRegion(region).get(i);
				if (c.getHp() > 0 && !c.isCharBot() && c.isAvailable()){
					if (c.near(this, RangeAtk) && nTagert < nTarget) {
						ahp = attackDam(c, idSkill, 0);
						ahp -= c.subAttacked(ahp,this);
						allTatget.add(c);
						if(c.isBatTubyPet())
							ahp = 0;
						if (ahp <= 0) {
							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
									Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
						}
						allDam.add(ahp);
						nTagert++;
					}
				}
			}
			if(idEffSkill[idSkill][0]>0){
				EffectManager effAtTru = new EffectManager();
				effAtTru.id = idEffSkill[idSkill][0];
				effAtTru.type = EffectManager.TYPE_AT_ACTOR;
				effAtTru.idActor = id;
				effAtTru.x = x / 16;
				effAtTru.y = y / 16;
				effAtTru.cat = cat;
				effAtTru.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id,0, effAtTru.type, effAtTru.idActor,
						effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
				sendMessageToChar(m2);
			}
			if(allTatget.size()>0){
				Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
				m.dos.writeByte(1);
				m.dos.writeShort(id); // A
				m.dos.writeInt(this.hp);
				m.dos.writeByte(allTatget.get(0).cat);
				m.dos.writeByte(allTatget.size());// so luong muc tieu bi danh
				for (int i = 0; i < allTatget.size(); i++) {
					m.dos.writeShort(allTatget.get(i).id); // id muc tieu bi
					// danh
					m.dos.writeInt(allDam.get(i)); // HP mat di dung cho ban moi
					allTatget.get(i).hp -= allDam.get(i);
					if (allTatget.get(i).hp < 0) {
						allTatget.get(i).hp = 0;
					}
					m.dos.writeInt(allTatget.get(i).hp);
					allTatget.get(i).setThucDay();
					try{
						allTatget.get(i).doPhanKich((Char)allTatget.get(i), this);
					}catch(Exception e){
					}
				}
				m.dos.writeByte(idSkill);// hp<= thi trien skill die
				for (int i = 0; i < allTatget.size(); i++) {
					LiveActor tg = allTatget.get(i);
					tg.sendMessage(m);
					tg.sendToNearPlayer(m);
					addEffectAttack(idEff, tg,allDam.get(i),idEffSkill[idSkill][1],timeEff);
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("trucong thanh giet 1");
					} else {
					}
					int backDam = 0;
					if (tg.haveBackDam()) {
						int pc = tg.getBackDam();
						backDam += ahp * pc / Char.PC_DIV;
					}
					if (backDam > 0) {
						hp -= backDam;
						hitDie--;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW,
								Text.PHAN_DON, "mons 1", EffectManager.ID_TEXT_PHAN_DON), region);
						if (hp <= 0)
							onDie(target, 1,target);
					}
				}
				m.cleanup();
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	
	}
	private void addEffectAttack(short idEffectTg,LiveActor target,int dam,short skill,int timeEff){
		if(skill > 0 ){
			EffectManager efftg = new EffectManager();
			efftg.id = skill;
			efftg.type = EffectManager.TYPE_STAND;
			efftg.idActor = target.id;
			efftg.x = target.x / 16;
			efftg.y = target.y / 16;
			efftg.cat = target.cat;
			efftg.paintTop = 1;
			target.doAddEffect(efftg, 0, 0);
			Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
					efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
			sendMessageToChar(m);
			for(int i = 0;i < r.nextInt(10)+5;i++){
				int tempX = r.nextInt(160);
				int tempY = -r.nextInt(160);
				efftg.x = (x + (r.nextInt(100)<50?tempX:tempY))/16;
				efftg.y = (y + (r.nextInt(100)<50?tempX:tempY))/16;
				Message mes = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
						efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
				sendMessageToChar(mes);
			}
		}
		if(idEffectTg>0){
			EffectManager efftg = new EffectManager();
			efftg.id = idEffectTg;
			efftg.type = EffectManager.TYPE_AT_ACTOR;
			efftg.timeExist = System.currentTimeMillis() + timeEff;
			efftg.idActor = target.id;
			efftg.x = target.x;
			efftg.y = target.y;
			efftg.cat = target.cat;
			efftg.paintTop = 1;
			target.doAddEffect(efftg, 0, 0);
			Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
					efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
			sendMessageToChar(m);
		}
	}
	@Override
	public void bien_nguoi_thanh_bi(Char target) {
		target.doBienNguoiTuyet(5000);	
		try{
			Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
			m.dos.writeByte(1);
			m.dos.writeShort(id); // A
			m.dos.writeInt(this.hp);
			m.dos.writeByte(target.cat);
			m.dos.writeByte(1);// so luong muc tieu bi danh
			m.dos.writeShort(target.id); // id muc tieu bi
			// danh
			m.dos.writeInt(1); // HP mat di dung cho ban moi
			target.hp -= 1;
			if (target.hp < 0) {
				target.hp = 0;
			}
			m.dos.writeInt(target.hp);
			m.dos.writeByte(SKILL_TRANSFORM);// hp<= thi trien skill die
			target.sendMessage(m);
			target.sendToNearPlayer(m);
			m.cleanup();
		}catch(Exception e){	
		}
	}
	@Override
	protected byte getskillActtack() {
		if(justHitSkill1){
//			justHitSkill2 = true;
//			justHitSkill1 = false;
			return SKILL_2;
		}else if(justHitSkill2){
//			justHitSkill1 = true;
//			justHitSkill2 = false;
			return SKILL_1;
		}
		return Map.r.nextInt(100) < 50 ? SKILL_1 : SKILL_2;
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong())
			return 0;// miss
		int finaldam = 0;
		switch(idSkill){
		case NORMAL_ATTACK:
			finaldam = actor.getMaxHp()*30/100;
			break;
		case SKILL_1:
			finaldam = actor.getMaxHp()*95/100;
			break;
		case SKILL_2:
			finaldam = actor.getMaxHp()*40/100;
			break;
		}
		if(finaldam < actor.getLevel()*10 )
			finaldam =  actor.getLevel()*10 * Util5L.getRandomMinMax(1000, 1500)/1000;
		int pcGiamst= actor.getPcGiamSatThuongBoss(); ;
		if(pcGiamst > 7000)
			pcGiamst = 7000;
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		long pcBaoHo=actor.getPcBaoHo();
		if(pcBaoHo>0){
			finaldam-=(finaldam*pcBaoHo/Char.PC_DIV);
		}
		int mpchuyen=actor.getMpChuyenHoaFromDam(finaldam);
		finaldam-=mpchuyen;
		actor.subMp(mpchuyen);
		if(actor.isHoThe5X()){
			EffectManager eff  = actor.hEffectServer.get(EffectManager.EFF_HO_THE_THUY_LIEN);
			int pcHapThu = eff.dam / 100;
			int newDame = finaldam*pcHapThu / 100;
			finaldam -= newDame;
			eff.damEff = newDame;
			actor.addDameHapThu(newDame);
		}
//		return 5000;
		return finaldam*Util5L.getRandomMinMax(1000, 1200)/1000;
	
	}
	private byte HE_SO_DAME = 20;
	private byte HE_SO_DAME_HE = 15;
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		int HE_SO_SKILL;
		switch (idskill) {
		case 17:
			HE_SO_SKILL = 8;
			break;
		case 18:
			HE_SO_SKILL = 6;
			break;
		default:
			HE_SO_SKILL = 3;
			break;
		}
		int value[] = new int[] { HE_SO_DAME * level * HE_SO_SKILL, HE_SO_DAME_HE * level * HE_SO_SKILL };
		return value;
	}
	
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			
		
		// huy het toan bo quai
		removeAllEff();
		
		Char p = null;
		if (actor != null)
			p = ((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		for(int i=0;i<monsMinion.size();i++){
			try {
				monsMinion.get(i).onDie(actor, 10000, actor);
				
			} catch (Exception e) {
			}
		}
		monsMinion.removeAllElements();
		
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return;
		}
		p.checkfinishQuestKillBoss();
		Party pt=PartyHandler.ALL_PARTY_IN_GAME.get(p.idParty);
		if(pt!=null){
			p.checkFinishQuestKillBossParty(pt);
		}
		hp=0;
		isDead=true;
		Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss gs ", "bossgs");
		nTrashItemDrop=100;
		EventNoel.timeThaQuai = System.currentTimeMillis() + Util5L.getRandomMinMax(120,180)*60000;
		EventNoel.thaQuaiEvent = false;
		map.getRegion(region).monstersTemp.add(id);
		map.getRegion(region).resetIdgen();
		map.getRegion(region).haveboss=false;
		String info = p.getName()+" thành công tiêu diệt "+ getName();
		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (reason != 5) {
				int rd = Map.r.nextInt(100);
				if (rd > 40) {
					short typeRuong;
					if (rd < 70)
						typeRuong = ItemTemplate.RUONG_VANG;
					else
						typeRuong = ItemTemplate.RUONG_BAC;

					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(typeRuong);
					Item it = new Item(itemtemplate);
					if (it != null) {
						it.x = x;
						it.y = y;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
				}
				// rot da cuong hoa cap 1
				if(level>11&&Map.abs(p.lvDetail.lv-level)<=3){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
					Item it = new Item(itemtemplate);
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.colorName = 0;
					it.belong = p.userID;
						it.setQuantity(1);
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				// rot bua bao ho
				if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:100)/*&&level>11&&Map.abs(p.lvDetail.lv-level)<=3*/){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO);
					Item it = new Item(itemtemplate);
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.colorName = 0;
					it.belong = p.userID;
//					it.lock=1;
					it.setQuantity(1);
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc bua bao ho tu boss.SL:1","dropbuabh");
				}
				short idBookSkill[]={159,164,171,176,181};
				short idBookSkill5x[]={412,413,414,415,416};
				if(Map.r.nextInt(100)<70){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill[Map.r.nextInt(idBookSkill.length)]);
					if(level>=50){
						itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill5x[Map.r.nextInt(idBookSkill5x.length)]);
					}
					Item it = new Item(itemtemplate);
					it.x = x;
					it.y = y;
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				if(Map.r.nextInt(100)<50){
					Item bualb = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO_LUC_BAO));
					bualb.x = x+Map.r.nextInt(20);
					bualb.y = y+Map.r.nextInt(20);
					bualb.belong = p.userID;
					if (map.addItemDrop(bualb,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, bualb));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, bualb));
						actor.addItemAutoGet(bualb);
					}
				}
				short idBookSkill6x[] = {723,724,725,726,727};
				if(Map.r.nextInt(100) < 1){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill6x[Map.r.nextInt(idBookSkill6x.length)]);
					Item it = new Item(itemtemplate);
					it.x = x;
					it.y = y;
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				for (int i = 1; i < numberItem[level / 10 - 2] - 7; i++) {
					short typeItem = -1;
					byte color = -1;
					int rate = Map.r.nextInt(100);
					if(rate < 5)
						typeItem = ItemTemplate.BUA_DIET_MA;
					else if(rate < 10)
						typeItem = ItemTemplate.LENH_BAI_GIA_TOC;
					else{
						typeItem = 0;
						int rd1 = r.nextInt(100);
						if (rd1 < 10){
							color = ItemOption.COLOR_ORANGE; // do cam
						}else if (rd1 < 25){
							color = ItemOption.COLOR_VIOLET; // do tim
						}else 
							color = ItemOption.COLOR_YELLOW;
					}
					if(typeItem > 0){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(typeItem);
						Item it = new Item(itemtemplate);
						it.x = x;
						it.y = y;
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}else if(typeItem > -1){
						Item it = Map.dropItem(level,color, p.classID);
						if(it!=null){
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = (byte)color;
							it.belong = p.userID;
							if(r.nextInt(100)<50){
								it.level+=5;
							}
							int plusRate = Map.r.nextInt(100);
							if(plusRate < 5)
								it.plus = 3;
							else if(plusRate < 20)
								it.plus = 2;
							else if(plusRate < 50)
								it.plus = 1;
							else 
								it.plus = 0;
							it.createOptionItem();
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
				}
				if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:700)&&level>11/*&&Map.abs(p.lvDetail.lv-level)<=3*/){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
					Item it = new Item(itemtemplate);
					it.x = x;
					it.y = y;
					it.setQuantity(1);
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				if(Map.r.nextInt(100)<(p.lvDetail.lv<11?0:40)&&level>11/*&&Map.abs(p.lvDetail.lv-level)<=3*/){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10);
					Item it = new Item(itemtemplate);
					it.x = x;
					it.y = y;
					it.setQuantity(1);
//					it.lock=1;
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				if(Map.r.nextInt(100)<10){
					int pc=r.nextInt(100);
					int idtem=ItemTemplate.TRUNG_TIEN_HAC;
					if(pc<3){
						idtem=ItemTemplate.TRUNG_HEO_RUNG;
					}else if(pc<23)
						idtem=ItemTemplate.TRUNG_SOI;
					Item it = Map.dropTrungThuCuoi(idtem);
					it.x = x;
					it.y = y;
					it.setQuantity(1);
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				int[][] vitriRoiTien = {{x,y},{x-32,y-16},{x+32,y-16},{x-32,y+16},{x+32,y+16}};
				for(int i = 0; i < 5;i++){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)155);
					Item it = new Item(itemtemplate);
					it.x = vitriRoiTien[i][0];
					it.y = vitriRoiTien[i][1];
					it.colorName = 0;
					it.belong = p.userID;
					it.isItemBoss=true;
					it.quantity = (Map.r.nextInt(2)+1) * 20000;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				if(EventTrungThu.isEventTrungThu()){
					short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
					Item it = new Item(itemtemplate);
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.colorName = 0;
					it.belong = p.userID;
					it.setQuantity(9 *(level / 10 - 2));
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}	
				}
				if(Map.r.nextInt(100) < 20)
					ItemTemplate.RoiManhAn(actor,ItemTemplate.MANH_AN_HV_2_WHITE);
				if(EventHalloween.isEventHalloween()){
					for(int i=0;i<20;i++){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.BI_MA)); 
						it.x = x + Map.r.nextInt(10);
						it.y = y + Map.r.nextInt(10);
						it.colorName = 0;
						it.isItemBoss=true;
						it.belong = p.userID;
						it.setQuantity(1);
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}	
					}
				}
				if(EventNoel2019.isEventNoel()){
					
					short idNguyenLieu[] = { ItemTemplate.HOA_TUYET};
					Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
					itemnoel.x = x + Map.r.nextInt(10);
					itemnoel.y = y + Map.r.nextInt(10);
					itemnoel.colorName = 0;
					itemnoel.belong = p.userID;
//					itemnoel.setQuantity(5 * (level / 10 - 2));
					if (map.addItemDrop(itemnoel, actor))
					{
//						actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
						actor.addItemAutoGet(itemnoel);
					}
				}
			if(EventNoel.isEventNoel()){
					short idNguyenLieu[] = { ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS, ItemTemplate.BANH_GS };
					Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
					itemnoel.x = x + Map.r.nextInt(10);
					itemnoel.y = y + Map.r.nextInt(10);
					itemnoel.colorName = 0;
					itemnoel.belong = p.userID;
					itemnoel.setQuantity(10*(level / 10 - 2));
					if (map.addItemDrop(itemnoel, actor))
					{
//						actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
						actor.addItemAutoGet(itemnoel);
					}
					short idqua[] = {ItemTemplate.HOA_GIANG_SINH,ItemTemplate.BUA_DIET_MA,ItemTemplate.KI_TU_GS_E,ItemTemplate.DAO_TIEN,ItemTemplate.MP_TO,ItemTemplate.HP_TO,
							ItemTemplate.KI_TU_GS_L,ItemTemplate.KI_TU_GS_N,ItemTemplate.KI_TU_GS_O,/*ItemTemplate.HOP_QUA_GIANG_SINH,ItemTemplate.HOPQUA_HOA_GS,*/ItemTemplate.DA_CUONG_HOA_1};
					int[][] vitriroi={
							{x-32,y-32},{x-16,y-32},{x,y-32},{x+16,y-32},{x+32,y-32},
							{x-32,y},{x-16,y},{x,y},{x+16,y},{x+32,y},
							{x-32,y+32},{x-16,y+32},{x,y},{x+16,y+32},{x+32,y+32},
							
							{x-32,y+48},{x-16,y+48},{x,y+48},{x+16,y+48},{x+32,y+48}
							
					};
					for(int i = 0;i<20;i++){
						Item bonus = new Item(Map.All_ITEM_TEMPLATE.get(idqua[r.nextInt(idqua.length)]));
						bonus.x = vitriroi[i][0];
						bonus.y = vitriroi[i][1];
						bonus.setQuantity(1);
						if(bonus.isMp() || bonus.isHp())
							bonus.setQuantity(50);
						if (map.addItemDrop(bonus, actor)){
							actor.sendMessage(Char.writeActorPos((Char) actor, bonus));
							actor.sendToNearPlayer(Char.writeActorPos((Char) actor,bonus));
						}
					}	
			}
			if(EventTet.isEventTet()){
				Item vongkimco = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.VONG_KIM_CO));
				vongkimco.x = x+Map.r.nextInt(20);
				vongkimco.y = y+Map.r.nextInt(20);
				vongkimco.belong = p.userID;
				vongkimco.lock = 1;
				if (map.addItemDrop(vongkimco,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, vongkimco));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, vongkimco));
					actor.addItemAutoGet(vongkimco);
				}
				if(Map.r.nextInt(100)<10){
					Item cd = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIEU_CONG_DUC));
					cd.x = x + Map.r.nextInt(10);
					cd.y = y + Map.r.nextInt(10);
					cd.isItemBoss=true;
					cd.belong = p.userID;
					cd.quantity=1;
//					short[] pointcd = {-1,-2,20,50};
					short[] pointcd = {1,10,20,50};
					int[] pc = {80,10,8,2};
					if(p.diemCongDuc>=700){
						pc = new int[]{800,100,2,1};
					}
//					int[] pc = {10,1,2000,100};
//					if(p.diemCongDuc>150)
//						pc = new int[]{0,0,2000,100};
					int index = Util5L.getIndexRandom(pc);
					int diem = pointcd[index];
					if(diem > 0){
						ItemOption op = new ItemOption(NameOptionItem.DIEM_CONG_DUC);
						op.setValue(diem);
						cd.allOptionItem.put(op.getIDname(), op);
					}else{
						ItemOption op = new ItemOption(NameOptionItem.DIEM_CONG_DUC_X);
						op.setValue(diem==-1?2:3);
						cd.allOptionItem.put(op.getIDname(), op);
					}
					if (map.addItemDrop(cd,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, cd));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, cd));
						actor.addItemAutoGet(cd);
					}
				}
			}
			Item petSkill = Map.dropPetBookSkill(level);
			if(petSkill!=null){
				petSkill.x = x + Map.r.nextInt(10);
				petSkill.y = y + Map.r.nextInt(10);
				petSkill.belong = p.userID;
				if (map.addItemDrop(petSkill,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, petSkill));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, petSkill));
					actor.addItemAutoGet(petSkill);
				}
				Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+petSkill.getName(),"droppetbk");				
			}
			if(Map.r.nextInt(100)<50){
				Item it = Map.dropBiPho();
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.colorName = 0;
				it.isItemBoss=true;
				it.belong = p.userID;
				it.quantity=1;
				if (map.addItemDrop(it,actor)) {
					actor.sendMessage(Char.writeActorPos((Char) actor, it));
					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
				}	
			}
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		SpawnBoss.setTimeLiveBoss(idTemplate, System.currentTimeMillis()+480*60000, region);
		}
	}
	@Override
	public void move() {
		if(timeCrit > 0)
			return;
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 32)
					if (x < target.x) {
						xx = /* target.x */x + 32;
					} else {
						xx = /* target.x */x - 32;
					}
				if (Math.abs(y - target.y) > 32)
					if (y < target.y)
						yy = y + 16;
					else
						yy = /* target.y */y - 32;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;

				} else {
					x = target.x;
					y = target.y;
					// target=null;
					// x=default_x;
					// y=default_y;
				}
			} else {
				int xx = x + r.nextInt() % dmove;
				int yy = y + r.nextInt() % dmove;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				} else {
					if (xx < x)
						xx = x + Math.abs(x - xx) + 32;
					else
						xx = x - Math.abs(x - xx) - 32;

					if (yy < y)
						yy = y + Math.abs(y - yy) + 32;
					else
						yy = y - Math.abs(y - yy) - 32;
					if (!canMove(xx, yy)) {
						x = xx;
						y = yy;
						// moveTo(xx,yy);
					} else {
						target = null;
						x = default_x;
						y = default_y;
					}
				}
			}

			if (Math.abs(x - default_x) > 150 || Math.abs(y - default_y) > 150) {
				target = null;
				x = default_x;
				y = default_y;
			}
			lastTimeMove = now;
			moved = true;
		}
	}
}
