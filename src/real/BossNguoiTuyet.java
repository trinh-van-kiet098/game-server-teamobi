package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import real.cmd.PartyHandler;
import real.cmd.SkillTemplate;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.SpawnBoss;
import data.Text;

public class BossNguoiTuyet extends normalBoss {
	private static final byte NORMAL_ATTACK = 17;
	private static final byte SKILL_1 = 18;
	private static final byte SKILL_2 = 19;
	private static final byte SKILL_TRANSFORM = 20;
	int SkillDelay = 10000;
	boolean justHitSkill1 = true,justHitSkill2;
	long timeCrit = 0;
	public BossNguoiTuyet(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		nTrashItemDrop = 100;
		moveDelay = 500;
	}
	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				try {
					long exp=getXpReceive(ef.damEff, level, null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p!=null&&p.isBot==-1&&!p.isCharBot()&&p.hp>0){
								int pc=pp.dam*100/ef.damEff;
								long xp=pc*exp/100;
								int deltalv = (level - p.lvDetail.lv) * 15;
								if (deltalv > 150)
									deltalv = 150;
								xp=xp+xp*deltalv/100;
								if(xp<0)
									xp=1;
								Map.addXPForChar(p, xp, true);
							}
						} catch (Exception e) {
						}
						
					}
					
				} catch (Exception e) {
				}
				subHp(ef.damEff);
				if(hp<=0){
					Char p=CharManager.instance.getByCharID(/*ef.id_cPoison*/idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(idAttacker);
					}
					if(p!=null&&p.mapID==map.mapId&&p.region==region)
						onDie(p, 0,this);
					else onDie(null, 0,this);
					all_char_poison.removeAllElements();
				}else{
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, "","mons 2",-1),region);
				}
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				try {
					long exp=getXpReceive(ef.dam,level,null);
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p.isBot==-1&&!p.isCharBot()){
						int deltalv = (level - p.lvDetail.lv) * 15;
						if (deltalv > 150)
							deltalv = 150;
						exp=exp+exp*deltalv/100;
						if(exp<0)
							exp=1;
						Map.addXPForChar(p, exp, true);
					}
					
				} catch (Exception e) {
				}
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
		if (target == null ) {
			move();
		} else {
			if (target!=null&&target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
				target = null;
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));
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
		teleport();
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if(now - timeSkillHalloween > 60000){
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
					bossDoSkill(idskill, (byte) 20, (short) 120, EffectManager.EFF_DONG_BANG, 3000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;
				}else if(idskill == SKILL_2){
					bossDoSkill(idskill, (byte) 10, (short) 120, EffectManager.EFF_SUY_YEU, 5000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;
				}
			}
			doNormalAttack(now, NORMAL_ATTACK);
		}
	}
	
	@Override
	public void bien_nguoi_thanh_bi(Char target) {
		target.doBienNguoiTuyet(5000);	
		try{
			Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
			m.dos.writeByte(100);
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
		int HE_SO_SKILL = 1;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong())
			return 0;// miss
		int finaldam = 0;
		switch(idSkill){
		case NORMAL_ATTACK:
			if(isBossNguoiTuyetXanh())
				finaldam = actor.getMaxHp()*1/100;
			else
			finaldam = actor.getMaxHp()*10/100;
			break;
		case SKILL_1:
			if(isBossNguoiTuyetXanh())
				finaldam = actor.getMaxHp()*2/100;
			else
				finaldam = actor.getMaxHp()*30/100;
			HE_SO_SKILL = 3;
			break;
		case SKILL_2:
			if(isBossNguoiTuyetXanh())
				finaldam = actor.getMaxHp()*3/100;
			else
				finaldam = actor.getMaxHp()*50/100;
			HE_SO_SKILL = 5;
			if(!isBossNguoiTuyetXanh()){
				if(System.currentTimeMillis() - timeCrit > 60000){
					finaldam = actor.getHp()* Util5L.getRandomMinMax(70, 99)/100;
					timeCrit = System.currentTimeMillis();
				}
			}
			break;
		}
		if(!isBossNguoiTuyetXanh()){
			if(finaldam < actor.getLevel()*10 )
				finaldam =  actor.getLevel()*10 * Util5L.getRandomMinMax(1000, 1500)/1000;
		}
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
		if(isBossNguoiTuyetXanh()){
//			System.out.println("nguoi tuey xanh danh ne: "+actor.getMaxHp()+" >> "+finaldam);
			return finaldam;
		}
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
	public boolean isGlobalBoss() {
		return true;
	} 
	
	@Override
	public synchronized void bossDropItem(Char p) {
		if (p == null)
			return;
		if (isDead)
			return;
		if (idAttacker != p.id)
			idAttacker = p.id;
		if (hitDie <= maxhitDie/100 * (nTrashItemDrop - 1) && hitDie > 0) {
			nTrashItemDrop--;
			if(EventNoel.isEventNoel()){
				short idKiTu[] = { ItemTemplate.KI_TU_GS_N, ItemTemplate.KI_TU_GS_O,
						ItemTemplate.KI_TU_GS_E, ItemTemplate.KI_TU_GS_L };
				int[][] vitriRoiTien = { { x, y }, { x - 32, y - 16 },
						{ x + 32, y - 16 }, { x - 32, y + 16 }, { x + 32, y + 16 } };
				for (int i = 0; i < 5; i++) {
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE
							.get(ItemTemplate.XU);
					Item it = new Item(itemtemplate);
					it.x = vitriRoiTien[i][0];
					it.y = vitriRoiTien[i][1];
					it.colorName = 0;
					it.isItemBoss = true;
					it.setQuantity((Map.r.nextInt(2) + 1) * 5000);
					if (map.addItemDrop(it, p)) {
						p.sendMessage(Char.writeActorPos((Char) p, it));
						p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
						p.addItemAutoGet(it);
					}
				}
				Item kitu = new Item(Map.All_ITEM_TEMPLATE.get(idKiTu[Map.r
						.nextInt(idKiTu.length)]));
				kitu.x = x + Map.r.nextInt(10);
				kitu.y = y + Map.r.nextInt(10);
				kitu.isItemBoss = true;
				if (map.addItemDrop(kitu, p)) {
					p.sendMessage(Char.writeActorPos((Char) p, kitu));
					p.sendToNearPlayer(Char.writeActorPos((Char) p, kitu));
					p.addItemAutoGet(kitu);
				}
			}else{
				byte color = -1;
				if (getHp() < getMaxHp() * 20 / 100) {
					int rd = r.nextInt(100);
					if (rd < 1)
						color = Item.COLOR_ORANGE;
					else if (rd < 5)
						color = Item.COLOR_VIOLET;
					else if (rd < 20)
						color = Item.COLOR_YELLOW;
					if (rd < 40)
						color = Item.COLOR_BLUE;
					else
						color = Item.COLOR_WHITE;
				} else if (getHp() < getMaxHp() * 50 / 100) {
					int rd = r.nextInt(100);
					if (rd < 5)
						color = Item.COLOR_YELLOW;
					else if (rd < 20)
						color = Item.COLOR_BLUE;
					else
						color = Item.COLOR_WHITE;
				} else if (getHp() < getMaxHp() * 70 / 100) {
					int rd = r.nextInt(100);
					if (rd < 20)
						color = Item.COLOR_BLUE;
					else
						color = Item.COLOR_WHITE;
				}
				if (color > -1) {
					int rate = r.nextInt(100);
					if (rate < 30) {
						Item it = Map.dropItem(level, color, p.classID);
						it.x = x+Map.r.nextInt(32);
						it.y = y+Map.r.nextInt(32);
						it.colorName = color;
						it.createOptionItem();
						it.belong = p.userID;
						if (map.addItemDrop(it, p)) {
							p.sendMessage(Char.writeActorPos(p, it));
							p.sendToNearPlayer(Char.writeActorPos(p, it));
							p.addItemAutoGet(it);
						}
					}
				}	
			}
		}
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
			isDead=true;
			hp=0;
			Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss sau ", "bossdie");
			nTrashItemDrop=100;
			bornTime=System.currentTimeMillis()+480*60000;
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
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
					if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:100)&&level>11/*&&Map.abs(p.lvDetail.lv-level)<=3*/){
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_MAY_MAN_10);
						Item it = new Item(itemtemplate);
						it.x = x;
						it.y = y;
						it.setQuantity(1);
	//					it.lock=1;
						it.colorName = 0;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, it));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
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
//						itemnoel.setQuantity(5 * (level / 10 - 2));
						if (map.addItemDrop(itemnoel, actor))
						{
//							actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
							actor.addItemAutoGet(itemnoel);
						}
					}
					if(EventTet.isEventTet()){
						Item vongkimco = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.VONG_KIM_CO));
						vongkimco.x = x+Map.r.nextInt(20);
						vongkimco.y = y+Map.r.nextInt(20);
						vongkimco.belong = p.userID;
						vongkimco.lock = 1;
						if (map.addItemDrop(vongkimco,actor)) {
//							actor.sendMessage(Char.writeActorPos((Char) actor, vongkimco));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, vongkimco));
							actor.addItemAutoGet(vongkimco);
						}
						if(Map.r.nextInt(100)<10){
							Item cd = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIEU_CONG_DUC));
							cd.x = x + Map.r.nextInt(10);
							cd.y = y + Map.r.nextInt(10);
							cd.isItemBoss=true;
							cd.belong = p.userID;
							cd.quantity=1;
//							short[] pointcd = {-1,-2,20,50};
							short[] pointcd = {1,10,20,50};
							int[] pc = {80,10,8,2};
							if(p.diemCongDuc>=700){
								pc = new int[]{800,100,2,1};
							}
//							int[] pc = {10,1,2000,100};
//							if(p.diemCongDuc>150)
//								pc = new int[]{0,0,2000,100};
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
//								actor.sendMessage(Char.writeActorPos((Char) actor, cd));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, cd));
								actor.addItemAutoGet(cd);
							}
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
//							actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
//							actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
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
				if(Map.r.nextInt(100)<50){
					short iditem[]={ItemTemplate.MANH_BI_KIP_8X_2};
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
				}
				if(EventNguuLangChucNu.isEventNguuLangChucNu()){
					short idNguyenLieu[] = { ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS, ItemTemplate.BANH_GS };
					Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
					itemnoel.x = x + Map.r.nextInt(10);
					itemnoel.y = y + Map.r.nextInt(10);
					itemnoel.colorName = 0;
					itemnoel.belong = p.userID;
					itemnoel.setQuantity(5 * (level / 10 - 2));
					if (map.addItemDrop(itemnoel, actor))
					{actor.sendMessage(Char.writeActorPos((Char) actor, itemnoel));
					actor.sendToNearPlayer(Char.writeActorPos((Char) actor,itemnoel));
					actor.addItemAutoGet(itemnoel);
					}
				}
				Item petSkill = Map.dropPetBookSkill(level);
				if(petSkill!=null){
					petSkill.x = x + Map.r.nextInt(10);
					petSkill.y = y + Map.r.nextInt(10);
					petSkill.belong = p.userID;
					if (map.addItemDrop(petSkill,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, petSkill));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, petSkill));
						actor.addItemAutoGet(petSkill);
					}
					Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+petSkill.getName(),"droppetbk");				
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
	boolean letTeleport = false;
	int vitriboss = 0;
	short[][] teleportPosition = { 
			 { 25, 19 }, { 10, 35 },{ 33, 51 } 
	};
	public void teleport(){
		if(letTeleport){
			target = null;
			removeAllEff();
//			EffectManager eff = new EffectManager();
			int index = getIndex(vitriboss);
			int xT = teleportPosition[index][0] * Map.size;
			int yT = teleportPosition[index][1] * Map.size;
			toX = this.x = default_x = xT;
			toY = this.y = default_y = yT;
			letTeleport = false;
			lastTimeMove = System.currentTimeMillis();
			moved = true;
		}
	}
	private int getIndex(int vitri){
		int index = Map.r.nextInt(teleportPosition.length);
		if(index != vitri){
			return index;
		}else{
			getIndex(vitri);
		}
		return index;
	}
	byte pcHpTeleport = 8;
	@Override
	public void BossTeleport() {
		if(!letTeleport)
			if(getHp() <= getMaxHp()*pcHpTeleport/10){
				pcHpTeleport -= 1;
				letTeleport = true;
			}
	}
}
