package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import real.cmd.PartyHandler;
import real.cmd.SkillTemplate;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class BossOngGia extends MonsterBachCotTinh{
	public static final byte NORMAL_ATTACK = 0;//phun lua
	public static final byte SKILL_1 = 1;//thoi sao
	public static final byte SKILL_2 = 2;// phun lua aoe
	int SkillDelay = 20000;
	boolean justHitSkill1 = true,justHitSkill2;
	public BossOngGia(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv,byte stt) {
		super(mapLiveIn, template, x, y,lv,stt);
	}
	public static byte idSkillTest = 2;
	int pcSummonMinion = 8;
	long timeChat = 0;
	String[] spam = {"Thịt nướng...món yêu thích của ta","Nghe tí nhạc nào","Thử Tam muội chân quả này","Đàn em lên hạ chúng cho ta"};
	private void spamChat(long now,byte idskill){
		if(now - timeChat > 0){
			sendMessageToChar(MessageCreator.createMsgChat(id, spam[idskill],cat));
			timeChat = now + r.nextInt(20)*1000+ 8000;
		}
	}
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
					return;
				}
				if (idskill == SKILL_1) {
					bossDoSkill(idskill,(byte)20,120,EffectManager.EFF_HOANG_LOAN,5000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					spamChat(now,idskill);
					return;
				}
				if(idskill == SKILL_2){
					bossDoSkill(idskill,(byte)1,120,EffectManager.EFF_BONG,15000);
					lastTimeDoSkill = now;
					lastTimeAttack = now;
					spamChat(now,idskill);
					return;
				}
			}
			bossDoSkill(NORMAL_ATTACK, (byte) 50, (short) 64,EffectManager.EFF_BONG,4000);
			lastTimeAttack = now;
		}
	}
	public static short idEffSkill[][] = { // 0 - effect tai cho boss, 1 eff cho muc tieu
		{-1,-1},
		{EffectManager.EFF_FLYING_MUSIC,-1},
		{249,EffectManager.EFF_LAVA},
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
			if(skill == EffectManager.EFF_LAVA)
				efftg = new Eff_Lava();
			efftg.id = skill;
			efftg.type = EffectManager.TYPE_STAND;
			
			efftg.idActor = target.id;
			efftg.x = target.x / 16;
			efftg.y = target.y / 16;
			efftg.cat = target.cat;
			efftg.paintTop = 1;
			if(skill == EffectManager.EFF_LAVA){
				efftg.type = EffectManager.TYPE_ON_MAP;
				efftg.paintTop = 0;
			}
			efftg.timeExist = System.currentTimeMillis() + timeEff;
			doAddEffect(efftg, 0, 0);
			Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
					efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
			sendMessageToChar(m);
		}
		if(idEffectTg>0){
			EffectManager efftg = new EffectManager();
			if(idEffectTg == EffectManager.EFF_HOANG_LOAN)
				efftg = new Eff_Hoang_Loan();
			
			efftg.id = idEffectTg;
			efftg.type = EffectManager.TYPE_AT_ACTOR;
			efftg.timeExist = System.currentTimeMillis() + timeEff;
			efftg.idActor = target.id;
			efftg.x = target.x;
			efftg.y = target.y;
			efftg.cat = target.cat;
			efftg.paintTop = 1;
			if(idEffectTg == EffectManager.EFF_BONG || idEffectTg == EffectManager.EFF_BONG_QUAI){
				efftg.dam = efftg.damEff = dam/10;
				efftg.id_cPoison = id;
				efftg.timeStart = System.currentTimeMillis();
			}
			target.doAddEffect(efftg, 0, 0);
			Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
					efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
			sendMessageToChar(m);
		}
	}
	
	@Override
	protected byte getskillActtack() {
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
//	private byte HE_SO_DAME = 20;
//	private byte HE_SO_DAME_HE = 15;
//	@Override
//	public int[] getDame(int idskill, SkillTemplate skill) {
//		int HE_SO_SKILL;
//		switch (idskill) {
//		case 17:
//			HE_SO_SKILL = 8;
//			break;
//		case 18:
//			HE_SO_SKILL = 6;
//			break;
//		default:
//			HE_SO_SKILL = 3;
//			break;
//		}
//		int value[] = new int[] { HE_SO_DAME * level * HE_SO_SKILL, HE_SO_DAME_HE * level * HE_SO_SKILL };
//		return value;
//	}
	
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
				MonsterTemplate mtTemplate = Map.monsterTemplates.get(56);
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
