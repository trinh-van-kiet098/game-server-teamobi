package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import data.Database;
import data.Item;
import data.NameOptionItem;
import data.Text;

public class MonsterThuVe extends normalBoss{

	public MonsterThuVe(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y, lv);
	}
	long timeExist = 0;
	LiveActor owner = null;
	public byte ownTeam = -1;
	@Override
	public void update() {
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
			if (target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
				target = null;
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
	}
	
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			if (idskill == 7) {
				if (now - lastTimeDoSkill > SkillDelay) {
					bossDoSkill((byte)7,(byte)10,120,EffectManager.EFF_BONG,10000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;
				}
			}
			doNormalAttack(now, (byte)0);
		}
	}
	
	@Override
	public void bossDoSkill(byte idSkill, byte nTarget, int RangeAtk, short idEff, int timeEff) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int nTagert = 0;
		try {
			int ahp = 0;
			Vector<Char>allplayer=map.getAllPlayerInRegion(region);
			for (int i = 0; i < allplayer.size(); i++) {
				LiveActor c = allplayer.get(i);
				if (c.getHp() > 0 && !c.isCharBot() && c.getIdClan() != ownTeam)
					if (c.near(this, RangeAtk) && nTagert < nTarget) {
						ahp = attackDam(c, idSkill, 0);
						ahp -= c.subAttacked(ahp,this);/*target.subAttacked(ahp,target);*/
						allTatget.add(c);
						if (ahp <= 0) {
							c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0, NameOptionItem.COLOR_ITEM_YELLOW,
									Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
						}
						if(c.isKhangDonDanh()){
							int bd = c.khang_don_danh_pp(ahp);
							if(bd>0){
								if(countMonsterMinion()<=0){
								hp-=bd;
								if(hp<=0){
									hp=0;
									onDie(c, 0,null);
								}
								subHitDie(100,"bossdoskill monsterthuve");
								}
								ahp = 0;
								map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
							}
						}
						allDam.add(ahp);
						nTagert++;
					}
			}
			if (allTatget.size() > 0) {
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
					if(idEff>0){
						if (!tg.isKimChungTrao() && !tg.isKhangHieuUngTT()) {
							int timeEffect = timeEff;
							if (tg.getHp() > 0) {
								if (tg.hEffectServer.get(idEff) == null) {
									EffectManager eff = new EffectManager();
									eff.id = idEff;
									eff.timeExist = System.currentTimeMillis() + timeEffect;
									eff.type = EffectManager.TYPE_AT_ACTOR;
									eff.idActor = tg.id;
									eff.x = tg.x;
									eff.y = tg.y;
									eff.cat = tg.cat;
									tg.doAddEffect(eff, null,timeEffect);
									eff.paintTop = 1;
									Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
											eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
									tg.sendMessage(m1);
									tg.sendToNearPlayer(m1);
								}
							}
						}
					}
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("normal boss giet 2");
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
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		synchronized (this) {
			
		removeAllEff();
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
			isDead = true;
			hp = 0;
			map.getRegion(region).removeMonster(this);
			owner.removeMonsterMinion(this);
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
		map.getRegion(region).monstersTemp.add(id);
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
	
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		map.getRegion(region).removeMonster(this);
		owner.removeMonsterMinion(this);
		}
	}
	@Override
	public void BossDropItemPerHPlost(Char p) {
	}
	@Override
	public void bossDropItem(Char p) {
	}
	@Override
	public void setOwner(Monster mons) {
		owner=mons;
	}
	@Override
	public boolean isGlobalBoss() {
		return true;
	}
	@Override
	public boolean canFocus(LiveActor p) {
		if(ownTeam==-1)
			return true;
		return p.getIdClan()!=ownTeam;
	}
	@Override
	public byte getTeamCT() {
		return ownTeam;
	}
	@Override
	public void actorDie() {
		map.getRegion(region).monstersTemp.add(id);
		isDead = true;
		hp = 0;
		try {
			map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
		} catch (IOException e) {
		}
	}
	@Override
	public boolean DeadorAlive() {
		if (System.currentTimeMillis() - timeExist >= 0){
			return true;
		}
		return false;
	}
	@Override
	public void bienmat() {
		if(!isDead){
			isDead=true;
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			removeAllEff();
			Database.instance.saveOrtherLog("", "boss", "thu ve het gio "+getName(), "tvtimeout");
		}
		try {
			for(int i=0;i<monsMinion.size();i++){
				try {
					monsMinion.get(i).onDie(null, 10000, null);
				} catch (Exception e) {
				}
			}
				monsMinion.removeAllElements();
		} catch (Exception e) {
		}
		removeThuVe();
	}
	public void findTarget(){
		Vector<LiveActor> vtg = owner.getTarget(80, 100);
		if(vtg.size() > 0)
			target = vtg.get(r.nextInt(vtg.size()));
	}
	public void removeThuVe(){
		for(int i = 0;i < Char.V_CHAR_THU_VE.size();i++){
			if(Char.V_CHAR_THU_VE.get(i).id == id){
				Char.V_CHAR_THU_VE.remove(i);
				Char.H_CHAR_THU_VE.remove(id);
			}
		}
		owner.setThuVe(null);
	}
}
