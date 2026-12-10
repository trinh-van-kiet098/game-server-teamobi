package real;

import real.cmd.SkillTemplate;
import data.NameOptionItem;

public class Boss74 extends normalBoss {
	int SkillDelay = 10000;
	private static final byte NORMAL_ATTACK = 14;
	private static final byte SKILL_1 = 15;
	private static final byte SKILL_2 = 16;
	long lastTimeRegenMP = 0;
	int mp,maxmp=100;
	boolean letTeleport = false;
	private byte HE_SO_DAME = 20;
	private byte HE_SO_DAME_HE = 10;
	short[][][] teleportPosition = { 
			{{15,6},{36,7},{11,20},{27,23},{41,31},{6,33} },
			{{52,10},{13,7},{19,19},{20,36},{43,22}},
			{{37,12},{14,6},{9,21},{30,27}},
			{{37,9},{36,23},{41,36},{30,40}}
			
	};
	public Boss74(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv) {
		super(mapLiveIn, template, x, y,lv);
		moveDelay = 100;
	}
	@Override
	public void update() {
		/*if (DeadorAlive()){
			bienmat();
			return;
		}*/
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				try {
					long exp=getXpReceive(ef.damEff, level,null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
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
		regenMP();
		teleport();
	}
	
	private void teleport(){
		if(letTeleport && map.mapId >= 80 && map.mapId <= 83){
			target = null;
			removeAllEff();
//			EffectManager eff = new EffectManager();
			int index = Map.r.nextInt(teleportPosition[map.mapId - 80].length);
			int xT = teleportPosition[map.mapId - 80][index][0] * Map.size;
			int yT = teleportPosition[map.mapId - 80][index][1] * Map.size;
			toX = this.x = default_x = xT;
			toY = this.y = default_y = yT;
			letTeleport = false;
			lastTimeMove = System.currentTimeMillis();
			moved = true;
		}
	}
	
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if(now - lastTimeAttack > attackDelay){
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
			if (now - lastTimeDoSkill > SkillDelay) {
				if(idskill == SKILL_1){
					bossDoSkill(idskill, (byte) 20, (short) 120, EffectManager.EFF_TRONG_THUONG, 5000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					mp = 0;			
					return;
				}else if(idskill == SKILL_2){
					bossDoSkill(idskill, (byte) 10, (short) 120, EffectManager.EFF_BOSS_TROI, 3000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					return;
				}
			}
			doNormalAttack(now, NORMAL_ATTACK);
		}
	}
	
	@Override
	protected byte getskillActtack() {
		if(getMp() == maxmp)
			return SKILL_1;
		else return SKILL_2;
	}
	@Override
	public void regenMP(){
		long now = System.currentTimeMillis();
		if(now - lastTimeRegenMP > 3000){
			if(mp < maxmp){
				setMp(getMp()+20);
				lastTimeRegenMP = now;
			}
		}
	}
	byte pcHpTeleport = 7;
	@Override
	public void BossTeleport() {
		if(!letTeleport)
			if(getHp() <= getMaxHp()*pcHpTeleport/10){
				pcHpTeleport -= 2;
				letTeleport = true;
			}
	}
	
	@Override
	public int getRangeAttack() {
		return 64;
	}
	@Override
	public int getMp() {
		return mp;
	}
	@Override
	public void setMp(int mp) {
		this.mp = mp;
		if(mp > maxmp)
			mp = maxmp;
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable() || actor.isThanHuu())
			return 0;
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		if(Map.r.nextInt(100)<10)
			return 0;// miss
		int dam[] = getDame(idSkill, null);
		int khang[] = actor.getKhang(Char.HE_MOC);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
		int finaldam = dam[0] + damhe;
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
		return finaldam;
	}
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		int HE_SO_SKILL;
		switch (idskill) {
		case 15:
			HE_SO_SKILL = 7;
			break;
		case 16:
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
	public int getIdEffectBoss() {
		return EffectManager.EFF_BOSS6X;
	}
}
