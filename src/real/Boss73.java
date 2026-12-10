package real;

import java.util.Vector;

import data.Item;
import data.NameOptionItem;
import data.Text;
import io.CMD_SERVER;
import io.Message;
import util.Util5L;

public class Boss73 extends normalBoss {
	
	public byte skill[] = { 8, 9 ,10};
	boolean castSkill8,castSkill9/*,castSkill10*/;
	int SkillDelay = 10000;
	public static final byte NORMAL_ATTACK = 10;
	public static final byte SKILL_HUTMAU = 9;
	public static final byte SKILL_ATTACK = 8;
	public Boss73(){	
	}
	public Boss73(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		lastTimeDoSkill = System.currentTimeMillis();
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
//								System.out.println("XP NHAN DC: "+exp+" >> pc: "+pc+" > "+pp.dam+" >> "+ef.damEff);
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
				/*subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
				} else {
					map.sendAllPlayer(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}*/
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
//		if (beStune) {
//			if (System.currentTimeMillis() > timeBeStune)
//				beStune = false;
//			return;
//		}
		if (target == null) {
			move();
		} else {
			//
			if (target.getSession() == null || (/*target.getSession() != null && */target.getSession().exit)) {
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
			if (target.hp > 0 && Map.abs(target.x - x) <= getRangeAttack() && Map.abs(target.y - y) <= getRangeAttack()) {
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
//		idskill = (byte) idSkillTest;
		if (now - lastTimeAttack > attackDelay) {
			if(now - lastTimeDoSkill > SkillDelay){
				if(EventHalloween.isEventHalloween()){
					if(now - timeSkillHalloween > 20000){
						if(target != null){
							bien_nguoi_thanh_bi((Char)target);
							target = null;
							timeSkillHalloween = now;
							lastTimeAttack = now;
							return;						
						}
					}
				}
//				System.err.println("boss danh skill "+idskill);
				if(idskill == SKILL_ATTACK){
					castSkill8 = true;
					bossDoSkill(SKILL_ATTACK, (byte)5, 150, EffectManager.EFF_SUY_YEU, 5000);
				}
				else if(idskill == SKILL_HUTMAU){
					bossDoSkill(SKILL_HUTMAU);
					castSkill9 = true;
				}
				if(castSkill8 && castSkill9)
					castSkill8 = castSkill9 = false;
				lastTimeDoSkill = now;
				lastTimeAttack = now;
				return;
			}
			doNormalAttack(now, NORMAL_ATTACK);
		}
	}
	
	@Override
	public void bossDoSkill(byte idSkill) {
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		int hpDrain = 0;
		int nTagert = 0;
		try {
			int ahp = 0;
			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
				LiveActor c = map.getAllPlayerInRegion(region).get(i);
				if (c.getHp() > 0 && !c.isCharBot()){
					if(idSkill == SKILL_HUTMAU){
							if (c.near(this, 100) && nTagert < 5) {
								ahp = attackDam(c,SKILL_HUTMAU,0);
								ahp -= c.subAttacked(ahp,this); // check option item cao cap
								allTatget.add(c);
								if (ahp <= 0) {
									c.sendMessage(MessageCreator.createMsgUpdateMpHp(c, 0, 0,
											NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack",EffectManager.ID_TEXT_NE));
								}
								if(c.isKhangDonDanh()){
									int bd = c.khang_don_danh_pp(ahp);
									if(bd>0){
										if(countMonsterMinion()<=0){
											if(bd >= hp && getHitDie() > 0){
												bd = hp/5;
											}
											int nhit=(int)(bd*(long)getMaxHitDie()/getMaxHp());
											if(nhit>100)
												nhit=100;
											hp-=bd;
											if(hp<=0){
												hp=0;
												onDie(c, 0,null);
											}
											subHitDie(nhit,"bossdoskill boss73");
										}
										ahp = 0;
										map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
									}
								}
								allDam.add(ahp);
								hpDrain += ahp;
								nTagert++;
							}
						}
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
					if (idSkill == SKILL_ATTACK) {
						int timeSuyYeu = 5000;
						if (tg.getHp() > 0) {
							if (tg.hEffectServer.get(EffectManager.EFF_SUY_YEU) == null) {
								EffectManager eff = new EffectManager();
								eff.id = EffectManager.EFF_SUY_YEU;
								eff.timeExist = System.currentTimeMillis() + timeSuyYeu;
								eff.type = EffectManager.TYPE_AT_ACTOR;
								eff.idActor = tg.id;
								eff.x = tg.x;
								eff.y = tg.y;
								eff.cat = tg.cat;
								tg.doAddEffect(eff, null,timeSuyYeu);
								eff.paintTop = 1;
								Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
										eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"boss73");
								tg.sendMessage(m1);
								tg.sendToNearPlayer(m1);
							}
						}
					}
					if (tg.hp <= 0) {
						tg.onDie(tg, -1,this);
						tg.sendMenuDie("boss "+getName()+" giet1");
					} else {
					}
					int backDam = 0;
					if (tg.haveBackDam()) {
						int pc = tg.getBackDam();
						backDam += ahp * pc / Char.PC_DIV;
					}
					if (backDam > 0) {
						hp -= backDam;
						hitDie-=100;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW,
								Text.PHAN_DON, "mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
						if (hp <= 0)
							onDie(target, 1,target);
					}
					if(hpDrain > 0 ){
						hp += hpDrain;
						if(hp > maxhp)
							hp = maxhp;
						tg.sendMessage(MessageCreator.createMsgUpdateMpHp(this, hpDrain, 0,
								NameOptionItem.COLOR_ITEM_WHITE, "", "monster drain hp", -1));
					}
				}
				lastTimeAttack = System.currentTimeMillis();
				m.cleanup();
			}
		} catch (Exception e1) {
		}
	}
	
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable() || actor.isThanHuu())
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
		case 0:
		case NORMAL_ATTACK:
			finaldam = actor.getMaxHp()*25/100;
			HE_SO_SKILL = 4;
//			if(finaldam < 10000)
//				finaldam = 10000 + Util5L.getRandomMinMax(500,2000);
			break;
		case SKILL_ATTACK:
			finaldam = actor.getMaxHp()*2/5;
			HE_SO_SKILL = 6;
//			if(finaldam < 13000)
//				finaldam = 13000 + Util5L.getRandomMinMax(500,2000);
			break;
		case SKILL_HUTMAU:
			finaldam = actor.getMaxHp()*10/100;
			HE_SO_SKILL = 3;
//			if(finaldam < 8000)
//				finaldam = 7000 + Util5L.getRandomMinMax(500,2000);
			break;
		}
		if(finaldam < HE_SO_SKILL * HE_SO_DAM_QUAI * level )
			finaldam = (HE_SO_SKILL * HE_SO_DAM_QUAI * level * Util5L.getRandomMinMax(1000, 1500)/1000);
		int pcGiamst= actor.getPcGiamSatThuongBoss(); ;
		if(pcGiamst > 7000)
			pcGiamst = 7000;
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		long pcBaoHo=actor.getPcBaoHo();
		if(pcBaoHo>0){
			finaldam-=(int)(finaldam*pcBaoHo/Char.PC_DIV);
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
		return finaldam*Util5L.getRandomMinMax(1000, 1200)/1000;
	}
	
	@Override
	protected byte getskillActtack() {
		if(!castSkill8  && !castSkill9)
			return (Map.r.nextInt(100) < 50 ? skill[0]:skill[1]);
		if(castSkill8)
			return skill[1];
		else 
			return skill[0];
	}
	@Override
	public int getRangeAttack() {
		return 120;
	}
}
