package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.OptionSkill;
import real.cmd.PartyHandler;
import real.cmd.RequestNPCInfoHandler;
import real.cmd.SkillTemplate;
import util.Util5L;
import data.CharChientruong;
import data.ChienTruongBang;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.SpawnBoss;
import data.Text;

public class BossTruBatGioi extends normalBoss {

	public static byte NORMAL_ATTACK = 0;
	public static byte SKILL_1 = 1;
	public static byte SKILL_2 = 2;
	public static byte SKILL_TRANSFORM = 3;
	int SkillDelay = 10000;
	long cdPhanDon = 0;
	long timeCrit = 0;
	boolean justHitSkill1 = true,justHitSkill2;
	long timeExist;
	private String[] spam = {"Haha ta thích độc","Thật là sảng khoái","Ta thích các cô nương xinh đẹp","Độc của các ngươi càng làm ta khỏe hơn"};
	public BossTruBatGioi(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		nTrashItemDrop = 100;
	}
	long timeChat = 0;
	@Override
	public void update() {
		if(System.currentTimeMillis() - timeExist >= 0 && timeExist > 0){
			bienmat();
			return;
		}
		long now = System.currentTimeMillis();
		if(now - timeCrit > 0 && timeCrit > 0){
			timeCrit = 0;
			bossDoSkill(SKILL_1, (byte) 50, (short) 150, EffectManager.EFF_CHOANG, 3000);
			lastTimeDoSkill = now;
			lastTimeAttack = now;
		}
		if(now - timeChat > 0){
			sendMessageToChar(MessageCreator.createMsgChat(id,spam[r.nextInt(spam.length)] ,cat));
			timeChat = now+15000;
		}
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				hp+=ef.damEff/2;
				if(hp>maxhp)
					hp=maxhp;
				hitDie+=50;
				sendMessageToChar(MessageCreator.createMsgUpdateMpHp(this, ef.damEff, 0,
						NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2",-1));
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				subHp(ef.dam);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2",-1), region);
				}
			}
		}
		effectDiChuyenMatMau();
		updateEffect(this);
		if (isDead) {
			return;
		}
		doSumonCuop();
		if (target == null) {
			move();
		} else {
			//
			if (target!=null&&(target.getSession() == null || (/*target.getSession() != null && */target.getSession().exit))) {
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 32 && Map.abs(target.y - y) <= 32) {
				if (target.hp > 0) {
					move();
					attack(getskillActtack());
				}
			} else {
				move();
			}
		}
		monster_regen();
		doSummon = false;
	}
	int pcSummonMinion = 8;
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if (now - lastTimeDoSkill > SkillDelay) {
				if (getHp() < getMaxHp() * pcSummonMinion/10 && monsMinion.size() < 20) {
					pcSummonMinion-=2;
					lastTimeAttack = now;
					lastTimeDoSummon = now;
					lastTimeDoSkill = now;
					timeWaitSumonMinion=System.currentTimeMillis()+2500;
					prepareToSummonMinions();
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					bossDoSkill(NORMAL_ATTACK, (byte) 1, (short) 64, (short)-1,0);
					return;
				}
				if(now - cdPhanDon > 0 ){
					cdPhanDon = now + 40000;
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_PHAN_DON;
					eff.timeExist = System.currentTimeMillis() + 20000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = id;
					eff.x = x;
					eff.y = y;
					eff.cat = cat;
					ItemOption op = new ItemOption(NameOptionItem.PHAN_DON,10000,0);
					doAddEffect(eff,op.getValue(),0);
					sendMessageToChar(MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop));
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					bossDoSkill(NORMAL_ATTACK, (byte) 1, (short) 64, (short)-1,0);
					sendMessageToChar(MessageCreator.createMsgChat(id,"Xem phép phản đòn của ta thế nào.Lợi hại lắm phải không...Haha",cat));
					return;
				}
				if(idskill == SKILL_1){
					timeCrit = System.currentTimeMillis() + 3000;
					EffectManager effAtTru = new EffectManager();
					effAtTru.id = EffectManager.EFF_SKILLSUMMON;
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
					bossDoSkill(idskill, (byte) 50, (short) 160, EffectManager.EFF_BONG, 5000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					justHitSkill2 = true;
					justHitSkill1 = false;
					return;
				}
			}
			bossDoSkill(NORMAL_ATTACK, (byte) 50, (short) 64, EffectManager.EFF_SUY_YEU, 5000);
			lastTimeAttack = now;
		}
	}
	public static short idEffSkill[][] = { // 0 - effect tai cho boss, 1 eff cho muc tieu
		{EffectManager.EFF_BOSS_HEO_DAM,-1},
		{EffectManager.EFF_BOSS_HEO_DAM_MANH,-1},
		{-1,331},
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
				if (c.getHp() > 0 && c.isAvailable()){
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
//			target.doAddEffect(efftg, 0, 0);
			Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
					efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
			sendMessageToChar(m);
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
			justHitSkill2 = true;
			justHitSkill1 = false;
			return SKILL_2;
		}else if(justHitSkill2){
			justHitSkill1 = true;
			justHitSkill2 = false;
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
		int dam[] = getDame(idSkill, null);
		int khang[] = actor.getKhang(Char.HE_HOA);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
		finaldam = dam[0]-dam[0]*actor.getPcPTVL()/Char.PC_DIV + damhe;
		int triettieust=actor.getTrietTieuSatThuong();
		if(finaldam>0)
			finaldam-=triettieust;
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
//		return 1;
		return finaldam*Util5L.getRandomMinMax(1000, 1500)/1000;
	}
	private byte HE_SO_DAME = 15;
	private byte HE_SO_DAME_HE = 25;
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		int HE_SO_SKILL = 4;
		switch (idskill) {
		case 1:
			HE_SO_SKILL = 10;
			break;
		case 2:
			HE_SO_SKILL = 5;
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
				if(Map.r.nextInt(100)<20){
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
			Item lb = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.LB_TRU_BAT_GIOI));
			lb.x = x + Map.r.nextInt(10);
			lb.y = y + Map.r.nextInt(10);
			lb.colorName = 0;
			lb.isItemBoss=true;
			lb.belong = p.userID;
			lb.quantity=1;
			lb.level = p.getLevel();
			lb.he = (byte)r.nextInt(5);
			ItemOption time = new ItemOption(NameOptionItem.HET_HAN);
			time.setValue(6*60);
			lb.setTimeHetHan(System.currentTimeMillis()+time.getValue()*60000);
			lb.allOptionItem.put(time.getIDname(),time);
			if (map.addItemDrop(lb,actor)) {
				actor.sendMessage(Char.writeActorPos((Char) actor, lb));
				actor.sendToNearPlayer(Char.writeActorPos((Char) actor, lb));
			}	
			if(EventTet.isEventTet()/*&&EventTet.is3NgayTet()&&Map.r.nextInt(100)<5*/ || p.isAdmin){
				Item cd = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIEU_CONG_DUC));
				cd.x = x + Map.r.nextInt(10);
				cd.y = y + Map.r.nextInt(10);
				cd.isItemBoss=true;
				cd.belong = p.userID;
				cd.quantity=1;
//				short[] pointcd = {-1,-2,20,50};
				short[] pointcd = {-1,-2,1,10};
				int[] pc = {-1,-1,95,5};
//				int[] pc = {10,1,2000,100};
//				if(p.diemCongDuc>150)
//					pc = new int[]{0,0,2000,100};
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
//					actor.sendMessage(Char.writeActorPos((Char) actor, cd));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, cd));
					actor.addItemAutoGet(cd);
				}
			}
			
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
//			doSetOwner(p);
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		}
//		SpawnBoss.setTimeLiveBoss(idTemplate, System.currentTimeMillis()+60000, region);
	}
	@Override
	public void doSumonCuop() {// tao ra monster con cho nay
		if(System.currentTimeMillis()-timeWaitSumonMinion>=0&&timeWaitSumonMinion>0){
			timeWaitSumonMinion=0;
			int nM = 20-monsMinion.size();// so luong minion con co the tao
			if(nM<=0)
				return;
			int nran=Util5L.getRandomMinMax(5, 10);
			if(nM>nran)
				nM=nran;
			for (int i = 0; i < nM; i++) {
				MonsterTemplate mtTemplate = Map.monsterTemplates.get(30);
				Monster mt = new MonsterMinion(map, mtTemplate, default_x+Map.r.nextInt(4)*Map.size, default_y+Map.r.nextInt(4)*Map.size);
				mt.id = (short) map.getRegion(region).genIDBoss();
				mt.region = region;
				setMinionInfo(mt);
				mt.setOwner(this);
				mt.level = 70;
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_POS_SUMMON;
				eff.timeExist = System.currentTimeMillis();
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = mt.id;
				eff.x = mt.x / 16;
				eff.y = mt.y / 16;
				eff.cat = mt.cat;
			//	mt.doAddEffect(eff, null);
				eff.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop);
				for (int j = 0; j < map.getAllPlayerInRegion(region).size(); j++) {
					Char c = map.getAllPlayerInRegion(region).get(j);
					if (c.near(this, 320)) {
						c.sendMessage(m2);
					}
				}
				map.getRegion(region).doAddMonster(mt);
				monsMinion.add(mt);
			}
		}
	}
	@Override
	public boolean isGlobalBoss() {
		return true;
	}
	@Override
	public boolean haveBackDam() {
		if(hEffectServer.get(EffectManager.EFF_PHAN_DON)!=null)
			return true;
		return false;
	}
	@Override
	public int getBackDam() {
		if(hEffectServer.get(EffectManager.EFF_PHAN_DON)!=null)
			return 10000;
		return 0;
	}
	public void doSetOwner(Char p){
//		MonsterThuVe mons = new ThuVeTruBatGioi(p.map,Map.monsterTemplates.get(182),p.x+Map.r.nextInt(20),p.y+Map.r.nextInt(20),80);
//		mons.hp = mons.maxhp = 5000000;
//		mons.hitDie = mons.maxhitDie = 500*100;
//		mons.id =  EventNguuLangChucNu.genID_CHUC_NU();
//		mons.region = p.region;
//		mons.map = p.map;
//		mons.timeExist = System.currentTimeMillis() + 60000*5;
//		mons.owner = p;
		CharHoVe ch = new CharHoVe(null);
		ch.initInfoCharHoVe(Char.GENDER_NAM,(byte)r.nextInt(5),90,ItemTemplate.TRU_BAT_GIOI,System.currentTimeMillis() + 60000*5,p);
		ch.region = region;
		ch.x = x + Map.r.nextInt(16);
		ch.y = y + Map.r.nextInt(16);
		map.playerJoin(ch,region);
//		p.sendMessage(Char.writeActorPos(p,ch));
//		p.sendToNearPlayer(Char.writeActorPos(p,ch));
		Char.V_CHAR_THU_VE.add(ch);
		Char.H_CHAR_THU_VE.put(ch.id, ch);
	}
	@Override
	public boolean isBossBatGioi() {
		return true;
	}
	long timeTroll = 0;
	String[] trollmsg = {"Nhiều lời...xử ngươi trước ","Nhìn đáng ghét đập ngươi trước ","Bổn đại gia đang không vui, đập ngươi 1 trận "};
	public void trolling(Char p){
		if(r.nextInt(100)<40 && inRange(p, 100) || Map.isAdminTest)
		if(System.currentTimeMillis() - timeTroll > 0 || Map.isAdminTest){
			timeTroll = System.currentTimeMillis() + Util5L.getRandomMinMax(30,60)*60000;
			sendMessageToChar(MessageCreator.createMsgChat(id,trollmsg[r.nextInt(trollmsg.length)]+p.getName(), cat));
			target = p;
		}
	}
	@Override
	public int[] getKhang(int classid) {
		int value[] = new int[] { 5000, 0 };
		switch (classid) {
		case Char.HE_KIM:
			value[1] = 3500;
			break;
		case Char.HE_HOA:
			value[1] = 3500;
			break;
		case Char.HE_THO:
			value[1] = 3500;
			break;
		case Char.HE_MOC:
			value[1] = 6000;
			break;
		case Char.HE_THUY:
			value[1] = 3500;
			break;
		}
		return value;
	}
}
