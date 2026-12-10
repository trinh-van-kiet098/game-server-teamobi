package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class MonsterVuotAiHangDong extends Monster {

	public MonsterVuotAiHangDong() {
		// TODO Auto-generated constructor stub
	}

	public MonsterVuotAiHangDong(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
		// TODO Auto-generated constructor stub
	}

	public MonsterVuotAiHangDong(Map mapLiveIn, MonsterTemplate template,
			int x, int y) {
		super(mapLiveIn, template, x, y);
		xp=MAX_EXP*2;
		attackDelay=5000;
	}
	
	@Override
	public int getTimeLive() {
		return -2;
	}
	@Override
	public int getTimeReborn() {
		return -2;
	}
	@Override
	public boolean isActive() {
		return true;
	}
	public int getXpReceive(int hpLost, int lvChar, Char p) {
		if (!canGetExp()) {
			return 0;
		}
		if(!map.getRegion(region).canReceiveExp())
			return 0;
		int xpGet = 0;
		int result = 0;
		int deltalv = 0;
		if ((hp <= 0 && xp == 0) || hpLost <= 0) {
			return 0;
		}
		if (hpLost >= maxhp && hp == maxhp || (hp <= 0 && xp > 0)) {// nhan du
																	// luong xp
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if (result < 0)
				result = 1;
			return result;// getMonsterTemplate().rcvXp;
		}
		if (hpLost >= hp && hp > 0) {
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if (result < 0)
				result = 1;
			return result;
		}
		if (hp <= 0 && xp == 0) {
			return 0;
		}
		float percentHp = 0;
		if (isBoss) {
			float hpl = hpLost;
			percentHp = (hpl * 100) / hp;// % mau monster bi mat

		} else {
			percentHp = (hpLost * 100) / hp;// % mau monster bi mat
		}
		if (hpLost > 0 && percentHp <= 0)
			percentHp = 1;

		xpGet = (int) (xp * percentHp) / 100;
		if (xp > 0 && xpGet <= 0)
			xpGet = 1;
		xp -= xpGet;
		if (xp < 0)
			xp = 1;
		result = xpGet + ((xpGet * deltalv) / 100);
		if (result < 0)
			result = 1;

		return result;
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong()) 
			return 0;// miss
		if(actor.isNeTT()){
			if(Map.r.nextInt(100) < 20)
				return 0;
		}
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		RegionVuotAiHangDong rg=(RegionVuotAiHangDong)map.getRegion(region);
		int dam[] = { 10 * actor.getLevel(), (rg.getDamMonster()*actor.getMaxHp())/100 };
		int khang[] = actor.getKhang(he);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
		int finaldam = dam[0] + damhe;
		/*if ((he + 2) % 5 == actor.he) {//
			finaldam += finaldam * 2 / 5;
		}*/
		long pcsubdam=getPcSubDam(actor);
		
//		System.out.println("DAM quai TAN CONG: "+dam[0]+" >> "+damhe+" >> "+pcsubdam);
		int pcUpdam=getPcUpDam()+getPcUpDam(actor);
		finaldam+=finaldam*pcUpdam/100;
		if(isSuyYeu())
			finaldam/=2;
		int triettieust=actor.getTrietTieuSatThuong()/3;// chi co tac dung 1/3 khi danh quai
		if(finaldam>0)
			finaldam-=triettieust;
		if(pcsubdam>=100)
			finaldam=1;
		else finaldam-=(finaldam*pcsubdam)/100;
		int pcGiamst=actor.getPcGiamSatThuong();
		int pcGiamstPet=actor.getGiamSatThuongByPet();
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		if(pcGiamstPet>0){
			finaldam-=(finaldam*pcGiamstPet/Char.PC_DIV);
		}
		int pcKhangst = actor.getPcGiamSatThuongQuai();
//		System.out.println("GIAM ST QUAI: "+pcKhangst);
		if(pcKhangst > 0){
			finaldam-=(finaldam*pcKhangst/Char.PC_DIV);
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
//		System.out.println("DAM CUOI : "+finaldam);
		return finaldam;

	}
	@Override
	public void update() {
		if (isNguoiRom() || isHuyetThao()||isRuongBau()) {
			target = null;
		}
		EffectManager ef=null;
		if(isTrungDoc()){
			ef=hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if(ef!=null&&ef.checkTimeTrungdocBySecond()){
				try {
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							long exp=getXpReceive(ef.damEff, level, p);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
							if(p.isBot==-1&&!p.isCharBot()&&p.hp>0){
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
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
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
			if(all_char_poison.size()>0)
				all_char_poison.removeAllElements();
			removeAllEff();
			long now = System.currentTimeMillis();
//			if (now > bornTime) {
//				if (getTimeReborn() > -1) {
//					bornTime = now;
//					isDead = false;
//					byte oldColor=colorName;
//					if(isTinhAnh()||isThuLinh()){
//						map.getRegion(region).addSpecialMons();
//					}
//					colorName=0;
//					if(!isBoss()&&!isNguoiRom()&&!isHuyetThao()){
//						Region rg=map.getRegion(region);
//						if(rg.canCreateSpecialMons()){
//							byte colo[]={NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_GREEN};
//							colorName=colo[Map.r.nextInt(colo.length)];
//						}
//					}
//					if(map.isMapMineral()&&MapMineral.isChienTruongDienRa){
//						colorName=0;
//					}
//					/*if(oldColor!=colorName){
//						System.err.println(map.getRegion(region).nSpecialMons+" TEN SAU KHI TAO "+ oldColor+" >> "+colorName);
//					}*/
//					// timeOutPoinson=0;
//					/*if(isTinhAnh()){
//						System.err.println("MAU TINH ANH: "+maxhp+" "+getMaxHp());
//					}
//					if(isThuLinh()){
//						System.err.println("MAU THU LINH: "+maxhp+" "+getMaxHp());
//					}*/
//						
//					hp = getMaxHp()/*maxhp*/;
//					xp = getMaxExp()/*MAX_EXP*/;// getMonsterTemplate().rcvXp;
//					// tDelay=0;
//					target = null;
//					x = default_x;
//					y = default_y;
//					canBuff = true;
//					removeAllEff();
//					if(oldColor!=colorName){
//						map.sendAllMonsterInfo2Char(this);
//					}
//					map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
//					all_char_poison.removeAllElements();
//				}
//			}
			return;
		} else {
			if (canBuff(skill[4]))
				createBuff(skill[4]);
		}
		if (target == null) {
			move();
		} else {
			//
			if(!target.isMonter()&&!target.isCharHoTong()&&!target.isHoVe()){
				if(target.getSession()!=null && target.getSession().exit){
					target=null;
					x = default_x;
					y = default_y;
					return;
				}
				if ((target.getSession() == null || (target.getSession() != null && target.getSession().exit))&&!target.isCharBot()) {
					target = null;
					return;
				}
				if (target!=null&&(target.map!=null&&target.map.mapId!= map.mapId||target.region!=region||target.hp<=0)&&!isMonsterCapCha()) {
					target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target = null;
					x = default_x;
					y = default_y;
					return;
				}
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 32 &&Map.abs(target.y - y) <= 32||isMonsterCapCha()) {
				if (target.nearMons.contains(id)||isMonsterCapCha()||target.isMonter()||target.isCharHoTong()&&target.hp>0) {
					move();
					attack(getskillActtack());
					
				}
			} else {
				move();
			}
		}
	}

	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		all_char_poison.removeAllElements();
		removeAllEff();
		if(actor==null){
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return ;
		}
		Char p = null;
		if(actor!=null)
			p=((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		isDead=true;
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
		if(isRuongBau()){
			// tinh xac xuat thung no cho nay
			if(Map.r.nextInt(100)<p.pcRuongKhoBauNo){
				EffectManager effAtTru = new EffectManager();
				effAtTru.id = EffectManager.EFF_THUNG_GO_NO;
				effAtTru.type = EffectManager.TYPE_STAND;
				effAtTru.idActor = id;
				effAtTru.timeExist=0;
				effAtTru.x = x / 16;
				effAtTru.y = y / 16;
				effAtTru.cat = cat;
				effAtTru.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
						effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
				p.sendMessage(m2);
				int hplost=p.getHp();
				p.hp=0;
				p.onDie(this, 0, this);
				return;
			}
			
			
			
			if(p.lvDetail.lv<60){
				p.doRuongBauNhom1();
			}else if(p.lvDetail.lv<80){
				p.doRuongBauNhom2();
			}else{
				p.doRuongBauNhom3();
			}
		}
	}
}
