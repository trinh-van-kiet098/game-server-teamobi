package real;

import java.io.IOException;
import java.util.Vector;

import io.CMD_SERVER;
import io.Message;
import data.Item;
import data.ItemOption;
import data.NameOptionItem;
import data.Text;

public class ThuVeTruBatGioi extends MonsterThuVe {
	public ThuVeTruBatGioi(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y, lv);
		moved = false;
	}
	@Override
	public void update() {
		long now = System.currentTimeMillis();
		if(now - timeCrit > 0 && timeCrit > 0){
			timeCrit = 0;
			bossDoSkill(BossTruBatGioi.SKILL_1, (byte) 50, (short) 150, EffectManager.EFF_CHOANG, 3000);
			lastTimeDoSkill = now;
			lastTimeAttack = now;
		}
		if(timeExist > 0){
			if(DeadorAlive()){
				bienmat();
			}
		}
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				subHp(ef.damEff);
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
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}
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
		if (target == null) {
			move();
			findTarget();
		} else {
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				x = owner.x + r.nextInt(20);
				y = owner.y + r.nextInt(20);
				default_x = x;
				default_y = y;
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
	}
	@Override
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 32)
					if (x < target.x) {
						xx = x + 32;
					} else {
						xx = x - 32;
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
				}
			} else {
				if(Math.abs(x - owner.x) > 80 || Math.abs(y - owner.y) > 80){
					int xx = x, yy = y;
					if (Math.abs(x - owner.x) > 80)
						if (x < owner.x) {
							xx = x + 32;
						} else {
							xx = x - 32;
						}
					if (Math.abs(y - owner.y) > 80)
						if (y < owner.y)
							yy = y + 16;
						else
							yy = y - 32;
					if (!canMove(xx, yy)) {
						x = xx;
						y = yy;

					}
				}else{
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
						} /*else {
							target = null;
							x = owner.x + r.nextInt(20);
							y = owner.y + r.nextInt(20);
						}*/
					}
				}
			}
			if (Math.abs(x - owner.x) > 160 || Math.abs(y - owner.y) > 160) {
				target = null;
				x = owner.x + r.nextInt(20);
				y = owner.y + r.nextInt(20);
				default_x = x;
				default_y = y;
			}
			lastTimeMove = now;
			sendMessageToChar(Char.writeActorPos(null,this));
		}
	}
	long cdPhanDon;
	long timeCrit;
	int SkillDelay = 15000;
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if (now - lastTimeDoSkill > SkillDelay) {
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
				}
				if(idskill == BossTruBatGioi.SKILL_1){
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
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;	
				}else if(idskill == BossTruBatGioi.SKILL_2){
					bossDoSkill(idskill, (byte) 50, (short) 160, EffectManager.EFF_BONG, 5000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;
				}
			}
			bossDoSkill(BossTruBatGioi.NORMAL_ATTACK, (byte) 50, (short) 64, EffectManager.EFF_SUY_YEU, 5000);
			lastTimeAttack = now;
		}
	}
	@Override
	protected byte getskillActtack() {
		return Map.r.nextInt(100) < 50 ? BossTruBatGioi.SKILL_1 : BossTruBatGioi.SKILL_2;
	}
	@Override
	public void bossDoSkill(byte idSkill, byte nTarget, int RangeAtk,short idEff, int timeEff) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int nTagert = 0;
		try {
			int ahp = 0;
			Vector<LiveActor> vtg = owner.getTarget(100,100);
			for (int i = 0; i < vtg.size(); i++) {
				LiveActor c = vtg.get(i);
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
			if(BossTruBatGioi.idEffSkill[idSkill][0]>0){
				EffectManager effAtTru = new EffectManager();
				effAtTru.id = BossTruBatGioi.idEffSkill[idSkill][0];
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
					m.dos.writeShort(allTatget.get(i).id); // id muc tieu bi danh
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
				m.dos.writeByte(/*idSkill*/0);// hp<= thi trien skill die
				for (int i = 0; i < allTatget.size(); i++) {
					LiveActor tg = allTatget.get(i);
					owner.sendMessage(m);
					owner.sendToNearPlayer(m);
					addEffectAttack(idEff, tg,allDam.get(i),BossTruBatGioi.idEffSkill[idSkill][1],timeEff);
					if (tg.hp <= 0) {
						tg.onDie(owner, -1,owner);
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
	public String getName() {
		return getMonsterTemplate().name + "["+owner.getName()+"]";
	}
}
