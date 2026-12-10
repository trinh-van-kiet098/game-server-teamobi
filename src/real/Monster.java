/**
 * 
 */
package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Random;
import java.util.Vector;

import real.cmd.SkillTemplate;
import server.TeamServer;
import util.Util5L;
import data.CharCongThanh;
import data.Database;
import data.GemItem;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Potion;
import data.QuestTemplate;
import data.Text;

/**
 * @author 
 * 
 */
public class Monster extends LiveActor {
	public static short MAX_LV_GHOST=1;// level xuat hien ma
	
	public static final int DIR_DOWN = 0;
	public static final int DIR_UP = 1;
	public static final int DIR_LEFT = 2;
	public static final int DIR_RIGHT = 3;

	public static byte TYPE_AUTO = 0;
	public static byte TYPE_SERVER_CONTROL = 1;

	public static byte MAX_FAME = 25;
	public static final byte WHITE = 0;
	public static final byte GREEN = 1;
	public static final byte ORANGE = 2;
	public static final byte YELLOW = 3;
	
	public static int 	THUCVAT=0,
						DONGVAT=1,
						HUMAN=2;
	/**
	 * tỷ lệ xảy ra phản dam của quái luôn là 30%
	 */

	public Random r = new Random(System.currentTimeMillis());
	public LiveActor target;
	public byte typecontrol = TYPE_AUTO;
	public byte speed = 2;// Moi frame di 2 pixel

	public int default_x, default_y, toX, toY;
	public short targetMove_x = 0, targetMove_y = 0;// Muc tieu la Npc

	public long lastTimeMove, moveDelay;
	public long lastTimeAttack, attackDelay;
	public int dmove;
	public boolean isBoss = false;
	public long bornTime = -1;
//	public int level;
//	Vector<Monster> submon = null;
	public int idTempletSubmon = 0;

	public byte appeareffect = -1;// hieu ung khi xuat hien

	public int maxrange = 0;
	public byte skill[] = { 0, 0, 0, 0, 0, 0 };

	// Chỉ số có thể tác động bởi đồ

	public int defend_physic, defend_magic;
	public byte resistMagic, resistPhysic, defaultskill;
	public short accurate; // %s
	public short dodge; // %
	public short critical; // %
	public short knockBack; // %
	public short througharmor;// %
	public short reghp; // %
	public short stealhp; // %

	public int rangeAtk;

	public short resist[] = { 0, 0, 0, 0, 0, 0, 0 };
	long waitTime;

	public static int MAX_EXP = 1000;

	public static int MAX_CLAN_EXP = 20;

	public int dameRock = 0;
	public int levelWaveMon = 0;
	public short idTemplate;
	public int attack;
	public int crWave;
	public int hitDie;
	public int maxhitDie;
	private byte pointDame = 0;

	public float sizeTile(int xtarget, int ytarget) {
		return 0;
	}

	public Monster() {
		super(CAT_MONSTER);
	}

	public Monster(Map mapLiveIn, int x, int y) {
		super(CAT_MONSTER);
	}

	public Monster(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(CAT_MONSTER);
		this.idTemplate = template.id;
		map = mapLiveIn;
		type = template.id;// template id chinh la hinh quai template.idimg;
		// he = template.he;
		hp = maxhp = template.maxhp;
//		maxxp = MAX_EXP;
		xp = MAX_EXP;
		attack = template.atk;
		defend_physic = template.def;
		this.rangeAtk = 90;// template.rangeAtk;
		toX = this.x = default_x = x;
		toY = this.y = default_y = y;
		moveDelay = 5000;
		
		attackDelay=Util5L.getRandomMinMax(3000, 6000);
//		attackDelay = 3000/*Map.r.nextInt(6) * 1000 + 5000*/;// template.attackDelay;
		dmove = 48;// template.dmove;
//		hp = maxhp = 10;
		attack = 100;
		level = template.lv;
		he=-1;
	}
	
	public void setMaxHp(int maxhp) {
		this.maxhp = maxhp;
		hp = maxhp;
	}

	public MonsterTemplate getMonsterTemplate() {
		return Map.monsterTemplates.get((int) idTemplate);
	}
	public void move() {
		if (isNguoiRom() || isHuyetThao())
			return;
		long now = System.currentTimeMillis();
		moved = false;
		if (now - lastTimeMove > moveDelay) {
			if (target != null/* &&getMonsterTemplate().typemove!=7 */) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 24)
					if (x > target.x) {
						xx = target.x + 12;
					} else {
						xx = target.x - 12;
					}
				if (Math.abs(y - target.y) > 24)
					if (y > target.y)
						yy = target.y + 12;
					else
						yy = target.y - 12;
				x = xx;
				y = yy;
				// if(!inRange(target, getRangeAttack()*2)){
				int range = 160;
				if (isEliteBoss() || idTemplate == 90) {
					range = 1000;
				}
				if (!inRange(target, range)) {
					target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target = null;
					x = default_x;
					y = default_y;
				}
			}
			lastTimeMove = now;
			moved = true;
		}
	}

	public boolean isMonsterCapCha() {
		return false;
	}

	public boolean inRange(LiveActor p1, int distance) {
		return (Math.abs(default_x - p1.x) < distance && Math.abs(default_y - p1.y) < distance);
	}

	public boolean canMove(int x, int y) {
//		if(isTieuHo())
//			return true;
		try {
			return (((map.type[(y >> 4) * map.w + (x >> 4)] & 2) == 2)/* && (target == null)*/);
		} catch (Exception e) {

		}
		return false;
	}

	public static int HE_SO_DAM_QUAI =5 /*40*/;
	public static int HE_SO_DAM_QUAI_30 =2 /*40*/;

	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		int value[] = new int[] { HE_SO_DAM_QUAI * level, 0 };
		return value;
	}

	@Override
	public int[] getKhang(int classid) {
		return super.getKhang(classid);
	}
	@Override
	public int getPcSubDam(LiveActor ac) {
		if(onMapTranhDoatLanhTho())
			return 0;
		int dellv=level-ac.getLevel();
		if(dellv<0&&Map.abs(dellv)>=3){
			return (Map.abs(dellv)-3)*5+5;
		}
		return 0;
	}
	@Override
	public int getPcUpDam(LiveActor ac) {
		if(onMapTranhDoatLanhTho())
			return 0;
		int dellv=level-ac.getLevel();
		if(dellv>0){
			if(dellv<3)
				return ac.getLevel()<50?dellv*25:dellv*100;
			else 
				return dellv*dellv*25;
		}
		return 0;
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
		int dam[] = getDame(idSkill, null);
		if(actor.getLevel()<30&&actor.cat==Actor.CAT_PLAYER&&!isMonsterPhoBan()&&!isMonsterCapCha()&&!isBoss()){// he so dam quai duoi level 30 se dieu chinh giam
			dam[0]=HE_SO_DAM_QUAI_30*level;
		}
		if(onMapTranhDoatLanhTho()){
			dam[0]=/*20*actor.getLevel()*/(actor.getMaxHp()/Util5L.getRandomMinMax(20,30))*Util5L.getRandomMinMax(1000,1500)/1000;
		}
		int khang[] = actor.getKhang(he);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
//		 System.out.println("DAM quai TAN CONG: "+dam[0]+" >> "+damhe);
		int finaldam = dam[0] + damhe;
		long pcsubdam=getPcSubDam(actor);
		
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
//		System.out.println("GIAM SAT THONG : "+pcGiamst);
		if(pcGiamst>0){
//			System.out.println("GIAM SAT THUONG ATTACKDAM MONSTER: "+pcGiamst);
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		if(pcGiamstPet>0){
//			System.out.println("GIAM SAT THUONG ATTACKDAM MONSTER: "+pcGiamst);
			finaldam-=(finaldam*pcGiamstPet/Char.PC_DIV);
		}
		int pcKhangst = actor.getPcGiamSatThuongQuai();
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
		if(target!=null&&target.isCharHoTong())
			finaldam = target.getMaxHp()/500;
	
		return finaldam;

		// return super.attackDam(actor, idSkill, idEff);
	}

	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			lastTimeAttack = now;
			byte[] plusEffect = new byte[6];
			int[] plusHpMp = new int[6];
			byte fsize = 0;
			int ntarget = 1;
			Vector<LiveActor> allTatget = new Vector<LiveActor>();
			Vector<Integer> allDam = new Vector<Integer>();
			try {
				allTatget.add(target);
				// Dung cho client cu
				int ahp = attackDam(target, 0, 0);
				if(ahp<=0){
					if(!target.isMonter()&&!target.isCharBot())
						target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_NE));
					else sendMessageToChar(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_NE));
				}
				if(havecrit(target)){
					int dl=target.getLevel()-level;
					if(dl<0){
						int damcrit=(ahp/3)*Map.abs(dl);
						if(ahp+damcrit<2000000000)
							ahp+=damcrit;
						else ahp=1500000000+Map.r.nextInt(10000000)+1;
						if(!target.isMonter()&&!target.isCharBot())
							target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_CHIMANG));
						else sendMessageToChar(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_CHIMANG));
					}
				}				
				ahp -= target.subAttacked(ahp,this); // check option item cao cap
				if(target.isKhangDonDanh()&&!isMonsterCapCha()){
					int bd = target.khang_don_danh_pp(ahp);
					if(bd>0){
						hp-=bd;
						if(hp<=0){
							hp=0;
							onDie(target, 0,null);
						}
						ahp = 0;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					}
				}
				if(ahp > target.getHp() && target.affectByCayNeu())
					ahp = target.getHp() - 1;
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
				if(!target.isMonter()&&!target.isCharBot()){
					target.sendToNearPlayer(m);
					target.sendMessage(m);
				}else sendMessageToChar(m);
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
	 public int getXpClanReceive(int lvChar){
    	//Toi da la 20xp moi last hit
    	int deltalv = (level-lvChar)*15;
    	if(deltalv>150)
    		deltalv = 150;
    	int result = MAX_CLAN_EXP+((MAX_CLAN_EXP*deltalv)/100);
    	if(result<0)
    		result=1;
    	return result;
	 }

	@Override
	public int getXpPetRecive(int lvChar) {
		/*
		 * if(map.mapId == Map.getNgoiLangNho()) return 0; int deltalv =
		 * (level-lvChar)*15;
		 * 
		 * if(deltalv>150) deltalv = 150; int result = 500 +
		 * ((500*deltalv)/100); if(result<0) result=1; return result;
		 */
		return 1;
	}

	@Override
	public int getXpReceive(int hpLost, int lvChar, Char p) {
		if (!canGetExp()) {
			return 0;
		}
		if(!map.getRegion(region).canReceiveExp())
			return 0;
		if(map.isMapTu())
			return 1;
		if(lvChar>=10&&level<10)
			return 1;
		if(isNguoiRom())
			return 1;

		int xpGet = 0;
		int result = 0;
		int deltalv = (level - lvChar) * 15;
		if (deltalv > 150)
			deltalv = 150;
		if(isThuYeu()){
			deltalv = 0;
		}
		if ((hp <= 0 && xp == 0) || hpLost <= 0) {
			return 0;
		}
		if (hpLost >= maxhp && hp == maxhp || (hp <= 0 && xp > 0)) {// nhan du
																	// luong xp
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if(p.lvDetail.lv<60){
				result/=3;
			}
			if (result < 0)
				result = 1;
			return result;// getMonsterTemplate().rcvXp;
		}
		if (hpLost >= hp && hp > 0) {
			xpGet = xp;
			xp = 0;
			result = xpGet + ((xpGet * deltalv) / 100);
			if(p.lvDetail.lv<60){
				result/=3;
			}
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
		
		if(p.lvDetail.lv<60){
			result/=3;
		}
		if (result < 0)
			result = 1;
		
		if(p!=null && /*map.isPlayer_Chiem_Lanh_Tho(p)==Map.CHIEM_MAP_4X*/p.getClan()!=null&&p.getClan().isTimeChiemKhu4X()){
//			if(map.isMap4x())
				result += result * 20 / 100;
			if(p.getClan() != null && p.getClan().TongKhuVucChiem >= 3)
				result += result * 15 / 100;
		}
		return result;
	}
	// public void addCharAttack(Char player){
	// actorAttack.remove(player);
	// actorAttack.add(player);
	// }
	// add xp cho player đã đánh quái
	public void addXp2Char() {
	}
	public void addCharPoison(Char p,int dam){
		if(!isCharBot()){
			 for(int i=0;i<all_char_poison.size();i++){
				 CharPoison pp=all_char_poison.get(i);
				 if(pp!=null&&pp.charDbID==p.charDBID){
					 pp.dam+=dam;
					 return;
				 }
			 }
			 CharPoison pp=new CharPoison(p,dam);
			 all_char_poison.add(pp);
		}
	 }
	public void initInfo() {
		bornTime = System.currentTimeMillis();
		isDead = false;
		// timeOutPoinson=0;
		// poison=0;
		hp = maxhp;
		try {
			xp = MAX_EXP;// getMonsterTemplate().rcvXp;

		} catch (Exception e) {
			e.printStackTrace();
			// System.out.println(idTemplate+" >>> TEMPLATE GATE");
		}
		// tDelay=0;
		target = null;
	}

	long timeRegenHPMP = System.currentTimeMillis() + 2000;
	boolean canBuff = true;

	public boolean born;

	public byte direct;

	public boolean reBorn;
	int getMaxExp(){
		if(isNhom())
			return MAX_EXP+MAX_EXP*30/100;
		if(isTinhAnh())
			return MAX_EXP*5;
		if(isThuLinh())
			return MAX_EXP*10;
		return MAX_EXP;
	}
	public int getPcUpDam(){
		if(isNhom())
			return 30;
		if(isTinhAnh())
			return 50;
		if(isThuLinh())
			return 100;
		return 0;
	}
	@Override
	public int getMaxHp() {
		if(isNhom())
			return maxhp+maxhp*20/100;
		if(isTinhAnh()){
//			System.out.println("MAU TINH ANH: "+maxhp+" >>> "+( maxhp+maxhp*50/100));
			return maxhp+maxhp*50/100;
		}
		if(isThuLinh()){
//			System.out.println("MAU THU LINH: "+maxhp+" >>> "+(maxhp*2));
			return maxhp*2;
		}
		if(isQuaiNoel()){
			return maxhp*5;
		}
		return maxhp;
	}
	@Override
	public int getMaxMp() {
		return super.getMaxMp();
	};
	byte colorName=0;
	public void subHp(int hp) {
		if(isBoss()){
			if(hitDie > 0){
				if(hp>=this.hp)
					hp /= 5;
			}
		}
		this.hp-=hp;
		if(this.hp<0)
			this.hp=0;
		if(isBoss){
			int mh=maxhitDie;
			if(mh<1)
				mh=1;
			if(hp > maxhp/mh){
				/*if(!isGlobalBoss())
					hitDie--;
				else */
					hitDie-=50;
			}
		}
	}
	public void monster_regen() {
	}
	public boolean changeMapOk;
	@Override
	public void update() {
		if (isNguoiRom() || isHuyetThao()) {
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
		// updateDamEffect(this);
		// updateBuff(this);
		if (isDead) {
			if(all_char_poison.size()>0)
				all_char_poison.removeAllElements();
			removeAllEff();
			long now = System.currentTimeMillis();
			// if (now > bornTime&&template.id!=83) {
			if (now > bornTime) {
				if (getTimeReborn() > -1) {
					bornTime = now;
					isDead = false;
					byte oldColor=colorName;
					if(isTinhAnh()||isThuLinh()){
						map.getRegion(region).addSpecialMons();
					}
					colorName=0;
					if(!isBoss()&&!isNguoiRom()&&!isHuyetThao()){
						Region rg=map.getRegion(region);
						if(rg.canCreateSpecialMons()){
							byte colo[]={NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_YELLOW,NameOptionItem.COLOR_MONSTER_GREEN};
							colorName=colo[Map.r.nextInt(colo.length)];
						}
					}
					if(map.isMapMineral()&&MapMineral.isChienTruongDienRa){
						colorName=0;
					}
					/*if(oldColor!=colorName){
						System.err.println(map.getRegion(region).nSpecialMons+" TEN SAU KHI TAO "+ oldColor+" >> "+colorName);
					}*/
					// timeOutPoinson=0;
					/*if(isTinhAnh()){
						System.err.println("MAU TINH ANH: "+maxhp+" "+getMaxHp());
					}
					if(isThuLinh()){
						System.err.println("MAU THU LINH: "+maxhp+" "+getMaxHp());
					}*/
						
					hp = getMaxHp()/*maxhp*/;
					xp = getMaxExp()/*MAX_EXP*/;// getMonsterTemplate().rcvXp;
					// tDelay=0;
					target = null;
					x = default_x;
					y = default_y;
					canBuff = true;
					removeAllEff();
					if(oldColor!=colorName){
						map.sendAllMonsterInfo2Char(this);
					}
					map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
					all_char_poison.removeAllElements();
				}
			}
			return;
		} else {
			if (canBuff(skill[4]))
				createBuff(skill[4]);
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
			// target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));//
			// gui thong bao huy
			// target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));
			// target = null;
			// x=default_x;
			// y=default_y;
			// return;
			// }
			// if(target.hp<=0){
			// target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));//
			// gui thong bao huy
			// target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));
			// target=null;
			// x=default_x;
			// y=default_y;
			// return;
			// }

			// if(target.exit){
			// target=null;
			// return;
			// }
			// if (waitTime < System.currentTimeMillis()) {
			if (target.hp > 0 && Map.abs(target.x - x) <= 32 &&Map.abs(target.y - y) <= 32||isMonsterCapCha()) {
				if (target.nearMons.contains(id)||isMonsterCapCha()||target.isMonter()||target.isCharHoTong()&&target.hp>0) {
					move();
					// tru buff
					attack(getskillActtack());
					
				}
			} else {
				move();
			}
			// }
		}
		// updateEffKham();

	}

	public boolean isMaterialMons() {// mo tai nguyen
		return false;
	}

	public static int timeReBorn = 3000;

	@Override
	public void actorDie() {
		try {
			isDead = true;
			bornTime = System.currentTimeMillis() + timeReBorn;
			if(isHuyetThao())
				bornTime=System.currentTimeMillis()+6000;
			// timeOutPoinson=0;
			// poison=0;
			if (map != null)
				map.sendAllPlayerInRegion(MessageCreator.createMsgDieActor(this.id, cat), region);

		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	@Override
	public int getDefend() {
		return defend_physic;
	}

	@Override
	public short getLevel() {
		return (short) level;
	}

	@Override
	public int getLevelSkill(int idskill) {
		return 0;
	}

	public String getName() {
		return getMonsterTemplate().name;
	}

	public Vector<Item> dropItem() {
		return null;
	}

	public Vector<GemItem> dropAllGemItem() {
		return null;
	}

	public Vector<Potion> dropPotion(Char p) {
		return null;
	}

	public GemItem dropGemItem() {
		return null;
	}

	public void setTimeReBornInEvent(long time) {

	}

	@Override
	public int getRangeAttack() {
		return rangeAtk;
	}

	public int getResistPhysicDam() {
		return resist[0];
	}

	public int getResistIceDam() {
		return resist[1];
	}

	public int getResistFireDam() {
		return resist[2];
	}

	public int getResistElectricDam() {
		return resist[3];
	}

	public int getResistPoisonDam() {
		return resist[4];
	}

	/**
	 * *10
	 */
	public int getResistMagicDam() {
		return resist[5];
	}

	public int getResistLightDam() {
		return resist[6];
	}

	public boolean checkDropItem() {

		return true;
		// return
		// (getMonsterTemplate().id!=24&&getMonsterTemplate().id!=25)?true:false;
	}

	public boolean isItemEvent() {
		return false;
	}

	@Override
	public int getThroughArmor(int idskill) {
		return througharmor;
	}

	@Override
	public boolean haveThroughArmor(int idskill) {

		return Map.r.nextInt(100) <= getThroughArmor(idskill);// 5 xay ra xuyen
																// giap
	}

	@Override
	public int getStealHpMp(byte type, int idskill) {
		// quái chỉ hút máu
		return stealhp;
	}

	@Override
	public boolean haveStealHpMp(byte type, int idskill) {

		/*
		 * if(type == InfoAttributeItem.ATB_STEAL_HP&&
		 * effectDame[DamEffect.TYPE_HOLY]!=null) return false;
		 */
		return Map.r.nextInt(100) <= 100 && getStealHpMp(type, 0) != 0;
	}

	@Override
	public int StealHp(int damage, LiveActor actor, int idskill) {

		/*
		 * if(damage==0||actor.hp<=0 || !actor.checkDropItem()) return 0;
		 * if(!haveStealHpMp(InfoAttributeItem.ATB_STEAL_HP,idskill)) return 0;
		 * int hphut =
		 * (this.getStealHpMp(InfoAttributeItem.ATB_STEAL_HP,idskill)*damage/100
		 * ); hp+=hphut; if(hp>maxhp) hp=maxhp; return hphut;
		 */
		return 0;
	}

	@Override
	public boolean ThroughArmor(LiveActor actor, int idskill) {
		// TODO Auto-generated method stub
		return actor.checkDropItem() && this.haveThroughArmor(idskill);
	}

	@Override
	public int StealMp(int damage, LiveActor actor, int idskill) {

		return super.StealMp(damage, actor, idskill);
	}

	@Override
	public int getBackDam() {
		return knockBack;
	}

	@Override
	public boolean haveBackDam() {

		// Mac dinh xay ra la 30% phan lai
		// chua co con quai nao phan dame
		return Map.r.nextInt(100) <= getBackDam();
	}

	@Override
	public int BackDam(int damage, LiveActor actor) {
		if (damage == 0)
			return 0;
		if (!this.haveBackDam()) {
			return 0;
		}
		// xet rieng quai la 30% phan dam (Phuong chinh)
		actor.hp -= ((damage * 30) / 100);
		if (actor.hp <= 0) {
			actor.hp = 0;
			actor.onDie(this, Char.BACK_DAM_DIE,this);
			actor.sendMenuDie("quai giet 2 backdam");
		}
		return ((damage * 30) / 100);
	}
	public short[] getIdMpHpDrop(){
		if(level<15){
			return new short[]{125,127};
		}else if(level>15){
			return new short[]{126,128/*,125,127*/};
		}
		return null;
	}
	public boolean canDropItem(){
		return !isNguoiRom()&&idTemplate!=89&&idTemplate!=90&&idTemplate!=93&&idTemplate!=95;
	}
	public static int PC_DROP_MANH_AN=5;
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		// gui thong bao huy toan bo eff tinh anh thu linh cho nay
//		sendMessage(MessageCreator.createMsgDynamicNewEffect(idEff, 0,
//				1, id, x, y, cat, 1));
		try {
			map.sendAllPlayerInRegion(MessageCreator.createMsgDynamicNewEffect(EffectManager.EFF_THU_LINH, 0,
					1, id, x, y, cat, 1), region);
			map.sendAllPlayerInRegion(MessageCreator.createMsgDynamicNewEffect(EffectManager.EFF_TINH_ANH, 0,
					1, id, x, y, cat, 1), region);
			map.sendAllPlayerInRegion(MessageCreator.createMsgDynamicNewEffect(EffectManager.EFF_NHOM, 0,
					1, id, x, y, cat, 1), region);
		} catch (Exception e) {
		}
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
		if(isTinhAnh()||isThuLinh()){
//			map.getRegion(region).addSpecialMons();
			byte oldColor=colorName;
			colorName=0;
//			hp=getMaxHp();
			map.sendAllMonsterInfo2Char(this);
			colorName=oldColor;
		}
		if(isQuaiNoel()){
			colorName = 0;
			map.sendAllMonsterInfo2Char(this);
			EventNoel.totalQuaiEvent--;
			if(EventNoel.totalQuaiEvent <= 0){
				EventNoel.doThaBossNoel();
			}
			short idNguyenLieu[] = { ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS, ItemTemplate.BANH_GS };
			Item itemnoel = new Item(Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]));
			itemnoel.x = x + Map.r.nextInt(10);
			itemnoel.y = y + Map.r.nextInt(10);
			itemnoel.colorName = 0;
			itemnoel.belong = p.userID;
			itemnoel.setQuantity(Map.r.nextInt(3)+1);
			if (map.addItemDrop(itemnoel, actor)){
//				actor.sendMessage(Char.writeActorPos(p, itemnoel));
//				actor.sendToNearPlayer(Char.writeActorPos(p,itemnoel));
				actor.addItemAutoGet(itemnoel);
			}
		}
		Message m = null;
		try {
			// p.incPkPoin(-2);
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			int pcgiam=((p.lvDetail.lv-this.level)*10);
			 int dropit=70-pcgiam;
			 if(dropit<5)
				 dropit=5;
			// boolean isspecialregion=map.isSpecialRegion(region);
			// if(isspecialregion)
			// dropit+=dropit*30/100;
			//
			 if(dropit>70)
			 dropit=70;
//			 dropit=100;
			 if(isCapcha()){
				 dropit=-1;
			 }
			 if(p.lvDetail.lv<30&&(Map.abs(p.lvDetail.lv-level)<=1))
				 dropit=80;
			 if(!canDropItem())
				 dropit=0;
			 if(p.rotitem)
				 dropit=100;
			 if(map.isMapTu())
				 dropit=-1;
//			 if(p.charname.equals("chienthan"))
//				 dropit=10000;
//			 System.out.println("");
//			 System.out.println("ty le roi item khi train quai "+dropit+" >> "+(p.lvDetail.lv-this.level));
			 
			 
			 if(!p.isCharBot()){
				 if(EventNoel2019.isEventNoel()&&p.nhapmon){
						int dlv=Map.abs(p.lvDetail.lv-level);
						int pc=5;
						if(TeamServer.isServerLocal())
							pc=10;
						if (r.nextInt(100) < (p.rotitem?100:pc) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							if(r.nextInt(10000)<1){
								// roi day ruybang
								short idNguyenLieu[] = {ItemTemplate.DAY_RUY_BANG};
								ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = 0;
								it.belong = p.userID;
								it.quantity=1;
								if (map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
	//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}else{
								short idNguyenLieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
								ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = 0;
								it.belong = p.userID;
								it.quantity=1;
								if (map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
	//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
					}
				 
				 
				 
				if(Map.r.nextInt(100)<dropit&&!isNguoiRom()){
					int nItemDrop = 1;
					if (idTemplate == 90 || isHuyetThao())
						nItemDrop = 0;
					int bonusPC = 0;
					if(p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC) != null)
						bonusPC = p.hOptions.get(NameOptionItem.TANG_ROI_DO_HIEM_PC).getValue();	
					if (!map.isMapPhoBan()&&!isNguoiRom()){
							short idItemDrop[]=getIdMpHpDrop();
							int tl=(p.lvDetail.lv<30?80:50);
							if(p.classID==Char.HE_THUY&&p.lvDetail.lv>=20){
								tl=30;
							}
						if(idItemDrop!=null&&Map.r.nextInt(100)<tl){// rot mp hp
							for (short i = 0; i < nItemDrop; i++) {
								int id = Map.r.nextInt(idItemDrop.length);
								ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idItemDrop[id]);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = 0;
								it.belong = p.userID;
								if(it.isXu()){
									it.quantity=r.nextInt(1000);
								}else it.quantity=r.nextInt(6)+5;
		//						it.createOptionItem();
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
						// rot vang
						if(Map.r.nextInt(1000)<(p.lvDetail.lv<20?10:1)||p.isAdmin&&Map.isAdminTest){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)155);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							int pc=(p.lvDetail.lv-this.level)*10;
							if(pc<0)
								pc=0;
								
							if(it.isXu()){
								int lv=p.lvDetail.lv>level?p.lvDetail.lv:level;
								it.quantity=lv*50;
								/*if(p.lvDetail.lv<40)
									it.quantity=r.nextInt(level*5)+level*5+500;
								else 
									it.quantity=r.nextInt(level*3)+level*5+500;*/
								it.quantity-=(pc*it.quantity)/100;
								if(it.quantity<0)
									it.quantity=1;
								/*if(p.lvDetail.lv<40)
									it.quantity=r.nextInt(level*5)+level*5+500;
								else 
									it.quantity=r.nextInt(level*3)+level*5+500;
								it.quantity-=(pc*it.quantity)/100;*/
							}
							int pcXuRoi = actor.getPcXuRoi();
							if(pcXuRoi > 0)
								it.quantity+= it.quantity*pcXuRoi/Char.PC_DIV;
							if(map.Clan_Owner > -1 ){
//								if(map.isMap4x()){
									if(/*!map.isPlayer_Chiem_Lanh_Tho(p)*/map.Clan_Owner!=p.idClan){
										Clan cl  = Clan.ALL_CLAN.get(map.Clan_Owner);
										if(cl!=null && (cl.isTimeChiemKhu4X() || cl.isTimeChiemKhu5X() || cl.isTimeChiemKhu6X() || cl.isTimeChiemKhu7X() || cl.isTimeChiemKhu8X())){
											int thuesuat = it.quantity * 5 / 100; // thue suat 5%
											cl.addXu(thuesuat);
											it.quantity -= thuesuat;
										}
									}
//								}
								if(/*map.isPlayer_Chiem_Lanh_Tho(p)==Map.CHIEM_MAP_6X*/p.getClan()!=null&&p.getClan().isTimeChiemKhu6X()){
									it.quantity += it.quantity*10/100;
//									if(map.isMap6x()){
//										it.quantity += it.quantity*10/100;
//									}
									if(p.getClan().TongKhuVucChiem >= 3)
										it.quantity += it.quantity*20/100;
								}
							}
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
						// rot lenh bai gia toc
						if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:5)&&level>11&&p.lvDetail.lv-level>=0){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get((short)150);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							if(it.isXu()){
								it.quantity=r.nextInt(level*10)+level*5;
							}
	//						it.createOptionItem();
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
						// rot da cuong hoa cap 1
						if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:5)&&level>11&&Map.abs(p.lvDetail.lv-level)<=3){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_1);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
								it.quantity=1;
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
						int pcdropitem=20-this.level/12;
						if(pcdropitem<10)
							pcdropitem=10;
						/*-p.level/2;
						if(pcdropitem<15)
							pcdropitem=15;*/
						if (r.nextInt(100) < (p.rotitem?100:pcdropitem) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())) {
							if(p.nhapmon){
								int color=0;
								int bonusLevel = (60-p.getLevel())*10;
								if(bonusLevel<0)
									bonusLevel = 0;
								int rd = r.nextInt(10000);
								if (rd < 10+bonusPC/10+bonusLevel){
									color = ItemOption.COLOR_ORANGE; // do cam
								}else if (rd <= 300 + 10 + bonusPC/10 + bonusLevel){
									color = ItemOption.COLOR_VIOLET; // do tim
								}else if (rd <= 1500 + 310 +bonusPC/10 + bonusLevel)
									color = ItemOption.COLOR_YELLOW; // do trang - troll
								else if (rd <= 1810 + 2500 + bonusPC/10 + bonusLevel)
									color = ItemOption.COLOR_BLUE; // do xanh
								else
									color = ItemOption.COLOR_WHITE; // do trang
									
								for (short i = 0; i < nItemDrop; i++) {
									Item it = Map.dropItem(level,color, p.classID);
									if(it!=null){
										it.x = x + Map.r.nextInt(10);
										it.y = y + Map.r.nextInt(10);
										it.belong = p.userID;
										it.colorName = (byte)color;
										if(r.nextInt(100)<1+(bonusPC/1000)){
											it.level+=5;
										}
										it.createOptionItem();
										if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
											actor.addItemAutoGet(it);
										}
									}
								}
							}
						}
					}
					if (r.nextInt(1000) < (p.rotitem?100:1) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
						if(Map.abs(p.lvDetail.lv-level)<=5||p.isAdmin){
							Item it = Map.dropManhAnRanDom(level>=50?1:0, 0);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								it.createOptionItem();
//								System.out.println("CHECK ROT MANH AN "+Map.checkItemGetAuto((Char)actor,it));
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
					}
					if (r.nextInt(1000) < (p.rotitem?100:1) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&level>=20) {
						if(Map.abs(p.lvDetail.lv-level)<=5||p.isAdmin){
							byte colorNguyenlieu = Item.COLOR_WHITE;
							int rate = r.nextInt(10000);
							if(rate < 20+bonusPC)
								colorNguyenlieu = Item.COLOR_ORANGE;
							else if(rate < 20 + 300+bonusPC)
								colorNguyenlieu = Item.COLOR_VIOLET;
							else if(rate < 20 + 300 + 1200+bonusPC/3)
								colorNguyenlieu = Item.COLOR_YELLOW;
							else if(rate < 20 + 300 + 1200 + 3500+bonusPC)
								colorNguyenlieu = Item.COLOR_BLUE;
							Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
					}
					/*if(isTinhAnh() || isThuLinh()){
						if(Map.r.nextInt(100) < 10)
							ItemTemplate.RoiManhAn(actor,ItemTemplate.MANH_AN_HV_4_WHITE);
					}*/
					/*
					 * int pc=Map.r.nextInt(1000); if(pc<1){// dc rot item int
					 * pcloaiitem=Map.r.nextInt(100); if(pcloaiitem<10){ // rot item xin
					 * }else if(pcloaiitem>=10&&pcloaiitem<25){ // rot item dom hon ty }
					 * }else { // rot mau
					 * 
					 * }
					 */
					if(Map.isOpenEventVuotaiHangDong()&&!map.isMapTu()){
						if(Map.r.nextInt(100)<30&&Map.abs(p.lvDetail.lv-level)<=5){
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BAN_DO_KHO_BAU_1);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
	//						it.createOptionItem();
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(EventTrungThu.isEventTrungThu() && !map.isMapTu()){
						int dlv=Map.abs(p.lvDetail.lv-level);
						int pcdr=r.nextInt(100);
//						System.out.println("kiem tra roi ngl trung thu khi danh quai "+dlv+" >> "+pcdr);
						if (pcdr < (p.rotitem?100:20) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							short idNguyenLieu[] = {ItemTemplate.NL_THIT,ItemTemplate.NL_BOT,ItemTemplate.NL_DAUXANH,ItemTemplate.NL_TRUNG};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (/*Map.checkItemGetAuto((Char)actor,it)&&*/map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(EventNoel.isEventNoel() || EventNguuLangChucNu.isEventNguuLangChucNu()){
						int dlv=Map.abs(p.lvDetail.lv-level);
//						if(p.lvDetail.lv>72&&level>=68){// cho phep char 7x train roi item event
//							dlv=1;
//						}
						if (r.nextInt(100) < (p.rotitem?100:20/*5*/) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							short idNguyenLieu[] = {ItemTemplate.QUE_KEM,ItemTemplate.CHOCOLATE_GS,ItemTemplate.BANH_GS};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					if(EventNguuLangChucNu.isEventGioTo()){
						int dlv=Map.abs(p.lvDetail.lv-level);
						if (r.nextInt(100) < (p.rotitem?100:30) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())&&dlv<=5) {
							short idNguyenLieu[] = {ItemTemplate.NGA_VOI,ItemTemplate.CUA_GA,ItemTemplate.MAO_NGUA};
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idNguyenLieu[r.nextInt(idNguyenLieu.length)]);
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.colorName = 0;
							it.belong = p.userID;
							it.quantity=1;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
					 if(r.nextInt(1000)<3&&level>20&& Map.abs(p.lvDetail.lv-level)<=5&& !map.isMapTu()){				
						 ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(r.nextInt(100)<70?ItemTemplate.THUC_AN_THIT:
							 (r.nextInt(100)<20?ItemTemplate.THUC_AN_THAO_DUOC:ItemTemplate.THUC_AN_CON_TRUNG));			
						 Item it = new Item(itemtemplate);	
						 it.x = x + Map.r.nextInt(10);
						 it.y = y + Map.r.nextInt(10);
						 it.colorName = 0;
						 it.belong = p.userID;
						 if(it.getIdTemplate()==ItemTemplate.THUC_AN_THAO_DUOC) 
							 it.lock = 1;
						 if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {				
//							 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//							 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							 actor.addItemAutoGet(it);
						 }			
					 }
					 if(Map.isDropNglPPNotLock()&& !map.isMapTu()){
						 byte colorNguyenlieu = Item.COLOR_WHITE;
							int rate = r.nextInt(10000);
							if(rate < 500+bonusPC)
								colorNguyenlieu = Item.COLOR_ORANGE;
							else if(rate < 500 + 1000+bonusPC)
								colorNguyenlieu = Item.COLOR_VIOLET;
							else if(rate < 500 + 1000 + 2000+bonusPC)
								colorNguyenlieu = Item.COLOR_YELLOW;
							else if(rate < 500 + 1000 + 2000 + 3500 + bonusPC)
								colorNguyenlieu = Item.COLOR_BLUE;
							Item it = Map.dropNglPhiPhongRanDom(colorNguyenlieu);
							if(it!=null){
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.belong = p.userID;
								it.lock = 0;
								if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//									actor.sendMessage(Char.writeActorPos((Char) actor, it));
//									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
					 }
					 if(Map.isDropThaoDuocNotLock()&& !map.isMapTu()){
						 ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.THUC_AN_THAO_DUOC);			
						 Item it = new Item(itemtemplate);	
						 it.x = x + Map.r.nextInt(10);
						 it.y = y + Map.r.nextInt(10);
						 it.colorName = 0;
						 it.belong = p.userID;
						 if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {				
//							 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//							 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							 actor.addItemAutoGet(it);
						 }
					 }
					 int pcUpnglngoaitrang=p.getPcUPNguyenLieuNgoaiTrang();
					 if(r.nextInt(10000)<1000+bonusPC/10+pcUpnglngoaitrang&&level>=30&& Map.abs(p.lvDetail.lv-level)<=3 && !map.isMapTu()/*||p.charname.equals("chienthan")*/){
						 Item it = Map.dropNguyenLieuSetMonster(level);
						 if(it!=null){
							 it.x = x + Map.r.nextInt(10);
							 it.y = y + Map.r.nextInt(10);
							 it.colorName = 0;
							 it.belong = p.userID;
							 if (p.total_invent3>=0&&map.addItemDrop(it,actor)) {				
//								 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//								 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								 actor.addItemAutoGet(it);
							 }
						 }
					 }
					 if(r.nextInt(1000)<5+5*bonusPC/Char.PC_DIV&&level>30&& Map.abs(p.lvDetail.lv-level)<=1&& !map.isMapTu()){
						 Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_TINH_LUYEN));
						 it.x = x + Map.r.nextInt(10);
						 it.y = y + Map.r.nextInt(10);
						 it.colorName = 0;
						 it.belong = p.userID;
						 if (map.addItemDrop(it,actor)) {				
//							 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//							 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							 actor.addItemAutoGet(it);
						 }
					 }
//					 System.out.println("monster roi item tet "+level+" >> "+Map.abs(p.lvDetail.lv-level)+" >> "+EventTet.isEventTet()+" "+p.haveTienDanTet());
					 if(EventTet.isEventTet()&&p.haveTienDanTet()){
						 int ran=r.nextInt(100);
//						 System.out.println("vao day ne "+ran+" "+(Map.abs(p.lvDetail.lv-level)<=5)+" "+map.isMapTu());
						 if(ran<10&&level>30&& Map.abs(p.lvDetail.lv-level)<=5 && !map.isMapTu()){
							 Item it =  EventTet.dropItemET();
							 if(it!=null){
								 it.x = x + Map.r.nextInt(10);
								 it.y = y + Map.r.nextInt(10);
								 it.colorName = 0;
								 it.belong = p.userID;
								 if (map.addItemDrop(it,actor)) {				
//									 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
//									 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									 actor.addItemAutoGet(it);
								 }
							 }
						 }
					 }
				}
			 }
			 if (r.nextInt(100) < (p.rotitem?100:40) && (idTemplate != 90 && idTemplate != 89&&!isNguoiRom())) {
					Vector<Short> idItemQuest = p.checkDropItemQuest(this.idTemplate,level);
					if (idItemQuest.size() > 0) {
						for (int i = 0; i < idItemQuest.size(); i++) {
							ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idItemQuest.get(i));
							Item it = new Item(itemtemplate);
							it.x = x + Map.r.nextInt(10);
							it.y = y + Map.r.nextInt(10);
							it.quantity = 1;
							it.belong = p.userID;
							it.colorName = 0;
							if (map.addItemDrop(it,actor)) {
//								actor.sendMessage(Char.writeActorPos((Char) actor, it));
//								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
								actor.addItemAutoGet(it);
							}
						}
					}
			 }	 
			 if(EventNguuLangChucNu.isEventNguuLangChucNu()){			
				 if(EventNguuLangChucNu.isTimeDanhQuai()||TeamServer.isServerHoaLong()&&p.charname.equals("tieu")){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
					khoa.quantity=1;
					if(p.addItemInventory(khoa)){
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","quái")));
						Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu quai","getkhoavn");
					}else{
//						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","quái")));
						Database.instance.saveOrtherLog("", actor.getName(), "ko nhan dc chia khoa do full ht","getkhoavnl");
					}
					/*khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (Map.checkItemGetAuto((Char)actor,khoa)&&map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}*/
				 }	
			 }
			 if(EventHalloween.isEventHalloween()){
				 if(p.canDropRuongMaQuai()&&Map.abs(p.lvDetail.lv-level)<=5&& !map.isMapTu()){
					 Item ruong = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_MA_QUAI));
					 ruong.x = x + Map.r.nextInt(10);
					 ruong.y = y + Map.r.nextInt(10);
					 ruong.belong = p.userID;
					if (Map.checkItemGetAuto((Char)actor,ruong)&&map.addItemDrop(ruong,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, ruong));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, ruong));
						actor.addItemAutoGet(ruong);
					}
				 }
			 }
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();

		}
		if(Map.isPetAppear()&&Map.soluongPet>0&&level > 20 && Map.abs(level-p.lvDetail.lv)<=5 && !map.isMapTu()){
			MonsterCatcher mt = new MonsterCatcher(map, Map.monsterTemplates.get(175), x, y);
			mt.region = region;
			mt.id = Map.ID_REAL_PET;
			mt.hp = 1;
			p.pet2catch = mt;
			p.sendMessage(Char.writeActorPos(p, mt));
			map.createMsgMonsterInfo(mt, p);
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" vừa phát hiện ra "+mt.getName()));
		}
		if(level > 20 && Map.abs(level-p.lvDetail.lv)<=5&&!map.isMapTu()){
			EventWorldCup.dropToken(p,EventWorldCup.TRAIN_QUAI);
		}
		((Char) actor).checkFinishQuest(idTemplate, true, level,isNguoiRom(),isTinhAnh(),isThuLinh());
		((Char) actor).checkFinishQuestAnMay(QuestTemplate.TYPE_KILL_MONS, 0, idTemplate, 0);
		isDead = true;
		hp = 0;
		if (reason == -2) {
			timeReBorn = -1;
		}
		bornTime = System.currentTimeMillis() + timeReBorn;
		p.countKillMonster(canDropItem()&&Map.abs(p.lvDetail.lv-level)<=10);
		if(p.haveGiet_HoiHP()){
			p.hp += getMaxHp()/100;
			p.sendMessage(MessageCreator.createMsgUpdateMpHp(this, getMaxHp()/100,0,
					NameOptionItem.COLOR_ITEM_WHITE, "", "update char 4",
					-1));
		}
		if(p.pointPk>0&&Map.abs(level-p.lvDetail.lv)<=1||map.isMapTu()){// tru bot 1
			p.subPointPk(1);
		}
		p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
		if(onMapTranhDoatLanhTho()){
			if(map.LongTru!=null){
				CharCongThanh ch = TranhDoatLanhTho.hCongThanh.get(p.charDBID);
				if(ch==null){
					ch = new CharCongThanh(p.charDBID);
					TranhDoatLanhTho.hCongThanh.put(p.charDBID,ch);
				}
				ch.addDameCongThanh(map.LongTru.he, getPointDame());
				byte dameMap = (byte) (getPointDame()/2);
				if(dameMap < 1)
					dameMap = 1;
				setPointDame(dameMap);
			}
		}
	}
	@Override
	public int getPointHoatDong(Char p) {
		int point=0;
//		if(!map.isMapTu()&&Map.abs(level-p.lvDetail.lv)<=2){
		if(map.isMapPhoBan()||map.isMapPhoBanBang()){
			point=1;
			if(point<0)
				point=0;
		}
		return point;
	}
	@Override
	public int getXuReceive(Char p) {
		int maxxu = 20 + (r.nextInt(2) + 1) * (this.level / 2);
		int quantity = maxxu - 4 * (p.lvDetail.lv - this.level);
		if (quantity < 5)
			quantity = 5;
		if (quantity > 40)
			quantity = maxxu;
		return quantity;
	}

	public boolean canGetExp() {
		return true;// (getMonsterTemplate().id==13||getMonsterTemplate().id==16)?false:true;
	}

	@Override
	public int getHp() {
		if(hp<0)
			hp=0;
		if(hp>getMaxHp())
			hp=getMaxHp();
		return hp;
	}

	@Override
	public void setHp(int hp) {
		// TODO Auto-generated method stub
		this.hp = hp;
	}

	@Override
	public void setMp(int mp) {
		// TODO Auto-generated method stub
		super.setMp(mp);
	}

	@Override
	public int CritDame(int damage, LiveActor actor, int idskill) {

		if (damage == 0 || !actor.checkDropItem())
			return 0;
		if (!havecrit(actor))
			return 0;
		return (damage + damage / 2);
	}

	@Override
	public int getCritical(LiveActor target) {

		return 5;
	}

	@Override
	public boolean havecrit(LiveActor target) {
		int dl=target.getLevel()-level;
		int crit=getCritical(target);
		if(dl<0){// dnah qua hon cap;
			crit=crit*(Map.abs(dl)*5);
			/*if(crit>75)
				crit=75;*/
		}
		return Map.r.nextInt(100) <= crit;
	}

	@Override
	public boolean canDodge() {
		return Map.r.nextInt(100) <= getDodge();
	}

	@Override
	public int getDodge() {
		return dodge;
	}

	@Override
	public boolean havePcEffDamPhysic(int maxPC, LiveActor actor, int damage) {
		/*
		 * if(!actor.checkDropItem()||damage>actor.getHp())//da chet return
		 * false; return (Map.r.nextInt(InfoAttributeItem.CAL_PC)< maxPC -
		 * actor.getResistPhysicDam()*maxPC/InfoAttributeItem.CAL_PC);
		 */
		return false;
	}

	@Override
	public boolean havePcEffDamIce(int maxPC, LiveActor actor, int damage) {
		return false;
	}

	@Override
	public boolean havePcEffDamFire(int maxPC, LiveActor actor, int damage) {

		return false;
	}

	@Override
	public boolean havePcEffDamElectric(int maxPC, LiveActor actor, int damage) {

		return false;
	}

	@Override
	public boolean havePcEffDamPoison(int maxPC, LiveActor actor, int damage) {

		return false;
	}

	@Override
	public boolean havePcEffDamMagic(int maxPC, LiveActor actor, int damage) {
		return false;
	}

	@Override
	public boolean havePcEffDamHoly(int maxPC, LiveActor actor, int damage) {
		return false;
	}

	protected short getDropHpLevel() {
		if (level <= 10)
			return 0;// binh nho
		else if (level <= 20)
			return 1;// binh vưa
		else
			return 2;
	}

	protected short getDropMpLevel() {

		if (level <= 10)
			return 3;// binh nho
		else if (level <= 20)
			return 4;// binh nho
		else
			return 5;
	}

	protected byte[] reSetArray(byte[] array) {
		int j = 0;
		for (int i = 0; i < array.length; i++)
			if (array[i] != -1)
				j++;

		byte temp[] = new byte[j];
		j = 0;
		for (byte i = 0; i < array.length; i++)
			if (array[i] != -1) {
				temp[j] = array[i];
				j++;
			}
		return temp;
	}

	protected byte getskillActtack() {
		if (isBoss) {
			int rand = Map.r.nextInt(100);
			if (rand < 50)
				return skill[0];
			return skill[1] != -1 ? skill[1] : skill[0];
		} else {
			int curenthp = maxhp * 30 / 100;
			int rand = Map.r.nextInt(100);
			byte kqskill = -1;
			if (hp <= 0)
				if (skill[5] != -1)
					kqskill = skill[5];
				else
					return skill[0];
			else if (hp >= curenthp) {
				if (rand <= 15)
					kqskill = skill[2];
				if (rand <= 35)
					kqskill = skill[1];
				if (rand <= 50)
					kqskill = skill[0];
			} else {
				if (rand <= 10)
					kqskill = skill[3];
				if (rand <= 25)
					kqskill = skill[2];
				if (rand <= 30)
					kqskill = skill[1];
				if (rand <= 35)
					kqskill = skill[0];

			}
			if (kqskill != -1)
				return kqskill;
			return skill[0];
		}
	}

	/**
	 * Kiem tra quai co the ra chieu buff
	 * 
	 * @param idskill
	 * @return
	 */
	protected boolean canBuff(byte idskill) {
		/*
		 * if(idskill==-1) return false;
		 * if(!canBuff||hp>(maxhp*30/100)||effectDame[DamEffect.TYPE_HOLY]!=
		 * null) return false; return !existBuffSkill(idskill);
		 */
		return false;

	}

	/**
	 * >>> Kiểm tra có phải skill Trói chân hay không
	 * 
	 * @param idSkill
	 *            hiện tại bao gồm :
	 * @return
	 */
	public boolean isSkillTroi(byte idSkill) {
		return idSkill == 45;
	}

	/**
	 * Kiểm tra xem con quái đã có buff này chưa
	 * 
	 * @param idSkill
	 *            id skill buff(skill thứ 5);
	 * @return
	 */
	public boolean existBuffSkill(byte idskill) {
		/*
		 * int size = effectBuff.size(); for(int i=0;i<size;i++){ BuffUtil buff
		 * = effectBuff.get(i); if(buff.indexskill == idskill&& buff.charclass
		 * == Char.MONSTER) return true; }
		 */
		return false;
	}

	protected void createBuff(byte idskill) {

		/*
		 * canBuff = false; SkillTemplate skill =
		 * SkillTemplate.getSkill(idskill, Char.MONSTER);
		 * if(!skill.isBuffSkill()) return; switch (skill.typebuffSkill) { case
		 * BuffHandler.BUFF_DONGDOI: BuffUtil buff = new
		 * BuffUtil(Char.MONSTER,idskill,skill.typebuffSkill,skill.timebuffSkill
		 * [getLevelSkill(idskill)],getLevelSkill(idskill));
		 * map.sendAllPlayer(buff.CreateBuffMessage(this.id,this.cat,this.id),
		 * region); effectBuff.add(buff); buff.type=1; /// Region rg =
		 * map.ALL_REGION.get(region); int target=0; for(LiveActor mt :
		 * rg.monsters.values()){
		 * 
		 * if(mt.id!=id && mt.region==region && !mt.isDead &&
		 * !mt.existBuffSkill(idskill)) if(mt!=null&&
		 * mt.effectDame[DamEffect.TYPE_HOLY]==null&& map.inRangeSkill(this, mt,
		 * skill.range) ){ BuffUtil dongdoibuff = new
		 * BuffUtil(Char.MONSTER,idskill,skill.typebuffSkill,skill.timebuffSkill
		 * [getLevelSkill(idskill)],getLevelSkill(idskill)); dongdoibuff.type=1;
		 * map.sendAllPlayer(dongdoibuff.CreateBuffMessage(this.id,mt.cat,mt.id)
		 * ,region); mt.effectBuff.add(dongdoibuff); target++;
		 * if(target==skill.ntarget) break; } } break; case BuffHandler.TU_BUFF:
		 * BuffUtil tubuff = new
		 * BuffUtil(Char.MONSTER,idskill,skill.typebuffSkill,skill.timebuffSkill
		 * [getLevelSkill(idskill)],getLevelSkill(idskill));
		 * map.sendAllPlayer(tubuff.CreateBuffMessage(this.id,this.cat,this.id),
		 * region); effectBuff.add(tubuff); tubuff.type=1;
		 * 
		 * break; case BuffHandler.BUFF_DOITHU:// hien tai dang su dung lam
		 * skill Trói Chân Char
		 * 
		 * break;
		 * 
		 * default: break; }
		 */
		// thi trien skill buff

	}

	@Override
	public int[] getPcUpDamBuff() {
		int pc[] = new int[7];
		return pc;
	}

	@Override
	public int[] getPcSubDamBuff() {
		int pc[] = new int[7];
		return pc;
	}

	@Override
	public int getPcSubDefBuff() {
		int def = 0;
		return def;
	}

	@Override
	public int getPcUpDefBuff() {
		int def = 0;
		return def;
	}

	@Override
	public int[] getPcSubResistBuff() {
		int pc[] = new int[7];
		return pc;
	}

	@Override
	public int[] getPcUpResistBuff() {
		int pc[] = new int[7];
		return pc;
	}

	/**
	 * Tra ve la quai chi dong hay bi dong
	 * 
	 * @return
	 */
	@Override
	public boolean isActive() {
		return getMonsterTemplate().active == 1;
	}

	@Override
	public boolean isMonsterVantieu() {
		return idTemplate == Char.ID_MONSTER_VAN_TIEU;
	}
	@Override
	public int getTimeReborn() {
		if (idTemplate == 90 || idTemplate == Char.ID_MONSTER_CHUCNU || isMonsterVantieu())
			return -1;
		else if (map.isMapPhoBan())
			return -2;
		if(isHuyetThao()){
			return 6000;
		}
		return timeReBorn;
	}

	public int getTimeLive() {
		if (idTemplate == 90/* ||idTemplate==89 */)
			return -1;
		return Monster.timeReBorn / 1000;
	}

	public void loadsubBoss() {
	}

	@Override
	public boolean isCapcha() {
		return false;
	}

	@Override
	public boolean isEliteBoss() {
		return false;
	}

	@Override
	public boolean isBoss() {
		return false;
	}

	@Override
	public boolean isNtMonter() {
		return false;
	}

	@Override
	public boolean isMine() {
		return false;
	}

	@Override
	public boolean isMineMonter() {
		return false;
	}

	public void genLuong(Char p) {
		/*
		 * Potion ps = new Potion((short)-2,ShopTemplate.TYPE_LUONG,1);
		 * if(map.addItemDropInMap(ps)){ ps.x=this.x; ps.y=this.y;
		 * ps.belongUser= p.charDBID;
		 * p.sendMessage(map.writeActorDrop(ps,this.id,1+" ngọc",p.id)); }
		 */
	}

	@Override
	public String getNameClan() {
		return "";
	}

	public String getAliasNameClan() {

		return "";
	}

	public int getIdClan() {
		return -1;
	}

	public short getIconClan() {
		return -1;
	}

	public boolean isMonterNGaTu() {
		return false;
	}

	public boolean isMonsterMove() {
		return getMonsterTemplate().typeMove != 4;
	}

	@Override
	public boolean isTieuHo() {
		return idTemplate == 90 || idTemplate == Char.ID_MONSTER_CHUCNU;
	}
	@Override
	public boolean isNguoiRom() {
		return idTemplate == 87;
	}

	public boolean isHuyetThao() {
		return idTemplate == 89||idTemplate == 93||idTemplate == 95||idTemplate == RegionHaiQua.ID_CAY_CAM||idTemplate == RegionHaiQua.ID_CAY_TIM||idTemplate == RegionHaiQua.ID_CAY_VANG||idTemplate == MonsterTemplate.ID_RUONG_VAN_TIEU;
	}
	public boolean isRuongVanTieu() {
		return idTemplate == MonsterTemplate.ID_RUONG_VAN_TIEU;
	}
	public boolean isNgocRuongMaQuai() {
		return idTemplate >= MonsterTemplate.ID_HOANG_NGOC&&idTemplate <= MonsterTemplate.ID_KIM_CUONG;
	}
	@Override
	public boolean isThungGo() {
		return idTemplate==MonsterTemplate.ID_THUNG_GO;
	}
	public boolean isRuongBau(){
		return idTemplate==MonsterTemplate.ID_RUONG_BAU;
	}
	@Override
	public boolean isQuaThuHoach() {
		return idTemplate == RegionHaiQua.ID_CAY_CAM || idTemplate == RegionHaiQua.ID_CAY_TIM || idTemplate == RegionHaiQua.ID_CAY_VANG;
	}

	@Override
	public boolean isMonter() {
		return true;
	}

	@Override
	public int getDeltaDam(LiveActor p) {
		int delLv = getLevel() - p.getLevel();
		if (delLv <= 0)
			return 0;
		if (delLv > 20)
			delLv = 20;
		return (int) Math.pow(2, delLv - 1) * 30;
	}

	@Override
	public int getDeltaDefend(LiveActor p) {
		int delLv = getLevel() - p.getLevel();
		if (delLv <= 0)
			return 0;
		if (delLv > 20)
			delLv = 20;
		return (int) Math.pow(2, delLv - 1) * 20;
	}

	public Message writeActorPos() {
		return null;
	}

	public boolean isServerControl() {
		return typecontrol == TYPE_SERVER_CONTROL;
	}

	public void setSpee(byte speed) {
		this.speed = speed;
	}

	public boolean isBoomMonster() {
		return false;
	}

	public Message createMsgActorDie() {
		return null;
	}

	public void autoDie(LiveActor actor) {
	}

	@Override
	public int getColorNameMonster() {
		return colorName;//Map.r.nextInt(4);//WHITE;
	}

	@Override
	public boolean canFocus(LiveActor p) {
		if (idTemplate == 90)
			return false;
		return super.canFocus(p);
	}
	
	@Override
	public boolean isHuman() {
		
		return getMonsterTemplate().typeMons==HUMAN;
	}
	@Override
	public boolean isThucVat() {
		return getMonsterTemplate().typeMons==THUCVAT;
	}
	@Override
	public boolean isDongVat() {
		return getMonsterTemplate().typeMons==DONGVAT;
	}
	public int getIDEffTinhAnh_ThuLINH_Nhom(){
		if(isTinhAnh())
			return EffectManager.EFF_TINH_ANH;
		if(isThuLinh())
			return EffectManager.EFF_THU_LINH;
		if(isNhom())
			return EffectManager.EFF_NHOM;
		if(isQuaiNoel()){
			return EffectManager.EFF_QUAI_NOEL;
		}
		if(isBoss())
			return getIdEffectBoss();
		return -1;
	}
	@Override
	public boolean isTinhAnh() {
		return getColorNameMonster()==NameOptionItem.COLOR_MONSTER_YELLOW;
	}
	@Override
	public boolean isThuLinh() {
		// TODO Auto-generated method stub
		return getColorNameMonster()==NameOptionItem.COLOR_MONSTER_GREEN;
	}
	@Override
	public boolean isNhom() {
		return getColorNameMonster()==NameOptionItem.COLOR_MONSTER_BLUE;
	}
	@Override
	public boolean isQuaiNoel() {
		return getColorNameMonster()==NameOptionItem.COLOR_MONSTER_OGRANGE;
	}
	@Override
	public boolean isDie() {
		return isDead||hp<=0;
	}

	public void effectDiChuyenMatMau() {
		if (isDiChuyenMatMau()) {
			EffectManager ef = hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU);
			if (ef.checkTimeDiChuyenMatMauBySecond()) {
				try {
					Char p = CharManager.instance.getByCharID(ef.idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.idAttacker);
					}
					if(p == null)
						return;
					if (p.isBot == -1 && !p.isCharBot() && p.hp > 0) {
						long xp = getXpReceive(ef.damEff, level, p);
//						System.out.println("XP NHAN DC: "+xp+" >>dame eff: "+ef.damEff);
						int deltalv = (level - p.lvDetail.lv) * 15;
						if (deltalv > 150)
							deltalv = 150;
						xp = xp + xp * deltalv / 100;
						if (xp < 0)
							xp = 1;
						Map.addXPForChar(p, xp, true);
					}
				} catch (Exception e) {
				}
				subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.idAttacker);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0, this);
					else
						onDie(null, 0, this);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}
			}
		}
	}

	public void setOwner(Monster normalBoss) {
		
	}
	@Override
	public int getMaxHitDie() {
		if(maxhitDie > 0)
			return maxhitDie;
		else return 100;
	}
	@Override
	public void subHitDie(int hit,String pos) {
//		System.out.println("");
//		System.out.println("monster tru hit die tai : "+pos+"  hit= "+hit);
		hitDie-=hit;
		if(hitDie<0)
			hitDie=0;
	}
	@Override
	public int getHitDie() {
		return hitDie;
	}
//	@Override
//	public boolean onMapTranhDoatLanhTho() {
//		return map.isMapTranhDoatLanhTho()&&TranhDoatLanhTho.isTimeTranhDoatLanhTho()&&region == TranhDoatLanhTho.ID_REGION_WAR;
//	}
	@Override
	public int getDefaultX() {
		return default_x;
	}
	@Override
	public int getdefaultY() {
		return default_y;
	}
	public int getTypeHuong() {
		if(isMonsterVantieu()){
			return 3;// quai 3 huong
		}
		return 2;
	}
	public void doChangeMapOk(){
		
	}
	public long getTimeVanTieu(){
		return 0;
	}
	public boolean isFinish(){
		return false;
	}
	public void setPointDame(byte point){
		pointDame = point;
	}
	public byte getPointDame(){
		return pointDame;
	}
	@Override
	public LiveActor getTarget() {
		return target;
	}
	@Override
	public void setTarget(LiveActor tar) {
		this.target=tar;
	}
	@Override
	public void setQuaiNoel() {
		colorName=NameOptionItem.COLOR_MONSTER_OGRANGE;
		hp = getMaxHp();
		map.sendAllMonsterInfo2Char(this);
	}
	public void bienmat(){
	}
	public void sendMessageToChar(Message m){
		for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
			Char c = map.getAllPlayerInRegion(region).get(i);
			if (c.near(this, 320)) {
				c.sendMessage(m);
			}
		}
	}
	public String getInfoReborn(){
		return "";
	}
}
