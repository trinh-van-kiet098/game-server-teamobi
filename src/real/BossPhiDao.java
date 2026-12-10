package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Vector;

import real.cmd.SkillTemplate;
import util.Util5L;
import data.Item;
import data.NameOptionItem;
import data.Text;

public class BossPhiDao extends MonsterBachCotTinh {

	public static final byte NORMAL_ATTACK = 0;
	public static final byte SKILL_1 = 1;
	int SkillDelay = 15000;
	byte skillId = 1;
	public BossPhiDao(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv,byte stt) {
		super(mapLiveIn, template, x, y,lv,stt);
		rangeAtk = 16;
	}
	int pcSummonMinion = 8;
	long timeChat = 0;
	String[] spam = {"Huhu...con thật bất hiếu không bảo vệ được phụ thân,mẫu thân","Ta sẽ báo thù","Nếm thử đòn này xem","Tiểu lý phi dao","Thịt heo thái mỏng!","Triệu hồi thủ vệ"};
	private void spamChat(long now,int idskill){
		if(now - timeChat > 0){
			sendMessageToChar(MessageCreator.createMsgChat(id, spam[idskill],cat));
			timeChat = now + r.nextInt(10)*1000+ 8000;
		}
	}
	@Override
	public void doAttack() {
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
		if (target.hp > 0 && Map.abs(target.x - x) <= rangeSkill[skillId] && Map.abs(target.y - y) <= rangeSkill[skillId]) {
			if (target.hp > 0) {
				if (Map.abs(target.x - x) <= rangeSkill[skillId] && Map.abs(target.y - y) <= rangeSkill[skillId]) {
					attack(skillId);
				}else {
					move2Target(rangeSkill[skillId]);
				}
			}
		} else {
			move();
		}
	
	}
	int rangeSkill[] = {16,80,16};
	public void move2Target(int range2Target) {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > 150) {
			lastTimeMove = now;
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > range2Target){
					int distance = Math.abs(x - target.x);
					if(distance > 48)
						distance = 48;
					if (x < target.x) {
						xx = x + distance;
					} else {
						xx = x - distance;
					}
				}
				if (Math.abs(y - target.y) > range2Target){
					int distance = Math.abs(y - target.y);
					if(distance > 48)
						distance = 48;
					if (y < target.y)
						yy = y + distance;
					else
						yy = y - distance;
				}
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				} else {
					if(x < target.x)
						x = target.x + 48;
					else
						x = target.x - 48;
					if(y  < target.y)
						y = target.y + 48;
					else y = target.y - 48;
				}
			} else {
				int xx = x + r.nextInt() % dmove;
				int yy = y + r.nextInt() % dmove;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				} else {
					if (xx < x)
						xx = x + Math.abs(x - xx) + 48;
					else
						xx = x - Math.abs(x - xx) - 48;

					if (yy < y)
						yy = y + Math.abs(y - yy) + 48;
					else
						yy = y - Math.abs(y - yy) - 48;
					if (!canMove(xx, yy)) {
						x = xx;
						y = yy;
					} else {
						x = default_x;
						y = default_y;
					}
					if (Math.abs(x - default_x) > 240 || Math.abs(y - default_y) > 240) {
						x = default_x;
						y = default_y;
					}
				}
			}
			EffectManager eff = hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU);
			if (eff != null) {
				hp -= eff.damEff;
				sendMessage(MessageCreator.createMsgUpdateMpHp(this,
						-eff.damEff, 0, NameOptionItem.COLOR_ITEM_YELLOW, "","", -1));
				if (hp <= 0) {
					hp = 0;
					Char killer = CharManager.instance.getCharByCharDbID(eff.idAttacker);
					if(killer==null){
						killer=CharManager.instance.getCharByCharDbIDOut(eff.idAttacker);
					}
					onDie(killer, 0, killer);
				}
			}
		}
	}
	@Override
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > rangeAtk)
					if (x < target.x) {
						xx = x + 32;
					} else {
						xx = x - 32;
					}
				if (Math.abs(y - target.y) > rangeAtk)
					if (y < target.y)
						yy = y + 32;
					else
						yy = y - 32;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;

				} else {
					x = target.x;
					y = target.y;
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
			if (Math.abs(x - default_x) > 240 || Math.abs(y - default_y) > 240) {
				target = null;
				x = default_x;
				y = default_y;
			}
			lastTimeMove = now;
			moved = true;
		}
	
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if(getHp() < getMaxHp() * pcSummonMinion/10 && monsMinion.size() < 20) {
				pcSummonMinion-=2;
				lastTimeAttack = now;
				lastTimeDoSummon = now;
				timeWaitSumonMinion=System.currentTimeMillis()+2500;
				prepareToSummonMinions();
				sendMessageToChar(MessageCreator.createMsgChat(id, spam[5],cat));
				return;
			}
			if(idskill == SKILL_1) {
				bossDoSkill(idskill,(byte)1,96,EffectManager.EFF_SUY_YEU,5000);
				lastTimeAttack = now;
				spamChat(now,3);
			}else if(idskill == SKILL_2) {
				bossDoSkill(idskill,(byte)1,rangeAtk,EffectManager.EFF_TRONG_THUONG,5000);
				lastTimeAttack = now;
				spamChat(now,4);
			}else{
				bossDoSkill(NORMAL_ATTACK,(byte)1,(short)rangeAtk,(short)-1,0);
				lastTimeAttack = now;
				spamChat(now,(byte)r.nextInt(3));
			}
			skillId = getskillActtack();
		}
	}
	public static short idEffSkill[][] = { // 0 - effect tai cho boss, 1 eff cho muc tieu
		{-1,-1},
		{-1,383},
		{-1,59}
	};
	@Override
	public void bossDoSkill(byte idSkill, byte nTarget, int RangeAtk, short idEff, int timeEff) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int nTagert = 0;
		try {
			int ahp = 0;
			ahp = attackDam(target, idSkill, 0);
			ahp -= target.subAttacked(ahp,this);
			allTatget.add(target);
			if(target.isBatTubyPet())
				ahp = 0;
			if (ahp <= 0) {
				target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
						Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
			}
			allDam.add(ahp);
//			int ahp = 0;
//			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
//				Char c = map.getAllPlayerInRegion(region).get(i);
//				if (c.getHp() > 0 && !c.isCharBot() && c.isAvailable()){
//					if (c.near(this, RangeAtk) && nTagert < nTarget) {
//						ahp = attackDam(c, idSkill, 0);
//						ahp -= c.subAttacked(ahp,this);
//						allTatget.add(c);
//						if(c.isBatTubyPet())
//							ahp = 0;
//						if (ahp <= 0) {
//							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
//									Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
//						}
//						allDam.add(ahp);
//						nTagert++;
//					}
//				}
//			}
			if(idEffSkill[idSkill][0]>0){
				EffectManager effAtTru = new EffectManager();
				effAtTru.id = idEffSkill[idSkill][0];
				effAtTru.type = EffectManager.TYPE_AT_ACTOR;
				effAtTru.idActor = id;
				effAtTru.x = x / 16;
				effAtTru.y = y / 16;
				effAtTru.cat = cat;
				effAtTru.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id,effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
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
			efftg.type = EffectManager.TYPE_ON_MAP;
			efftg.idActor = target.id;
			efftg.x = target.x / 16;
			efftg.y = target.y / 16;
			efftg.cat = target.cat;
			efftg.paintTop = 1;
			efftg.timeExist = System.currentTimeMillis() + 1000;
//			doAddEffect(efftg, 0, 0);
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
	protected byte getskillActtack() {
		return (byte) r.nextInt(3);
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
		int khang[] = actor.getKhang(Char.HE_KIM);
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
		return finaldam*Util5L.getRandomMinMax(1000, 1500)/1000;
	}
	
	@Override
	public void doSumonCuop() {
		if(System.currentTimeMillis()-timeWaitSumonMinion>=0&&timeWaitSumonMinion>0){
			timeWaitSumonMinion=0;
			int nM = 20-monsMinion.size();// so luong minion con co the tao
			if(nM<=0)
				return;
			int nran=Util5L.getRandomMinMax(5, 10);
			if(nM>nran)
				nM=nran;
			for (int i = 0; i < nM; i++) {
				MonsterTemplate mtTemplate = Map.monsterTemplates.get(40);
				Monster mt = new MonsterMinion(map, mtTemplate, default_x+Map.r.nextInt(4)*Map.size, default_y+Map.r.nextInt(4)*Map.size);
				mt.id = (short) map.getRegion(region).genIDBoss();
				mt.region = region;
				mt.level = 80;
				setMinionInfo(mt);
				mt.setOwner(this);
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_POS_SUMMON;
				eff.timeExist = System.currentTimeMillis();
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = mt.id;
				eff.x = mt.x / 16;
				eff.y = mt.y / 16;
				eff.cat = mt.cat;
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
				spamChat(System.currentTimeMillis(),(byte)3);
			}
		}
	}
	private byte HE_SO_DAME = 20;
	private byte HE_SO_DAME_HE = 30;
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
	@Override
	public boolean canFight(Actor actor) {
		return true;
	}


}
