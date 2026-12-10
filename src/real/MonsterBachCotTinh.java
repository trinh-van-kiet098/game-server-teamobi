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
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.SpawnBoss;
import data.Text;

public class MonsterBachCotTinh extends normalBoss{


	public static final byte NORMAL_ATTACK = 0;
	public static final byte SKILL_1 = 1;
	public static final byte SKILL_2 = 2;
	public static final byte SKILL_TRANSFORM = 3;
	byte sobaodanh = 0;
	public MonsterBachCotTinh(Map mapLiveIn, MonsterTemplate template, int x, int y, int lv,byte stt) {
		super(mapLiveIn, template, x, y,lv);
		sobaodanh = stt;
	}
	@Override
	public void update() {
		if (isDead) {
			if(all_char_poison.size()>0)
				all_char_poison.removeAllElements();
			removeAllEff();
			long now = System.currentTimeMillis();
			if (now > bornTime) {
				bornTime = now;
				isDead = false;
				hp = getMaxHp();
				xp = getMaxExp();
				target = null;
				x = default_x;
				y = default_y;
				hitDie = maxhitDie;
				canBuff = true;
				map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
			}
			return;
		}else
			super.update();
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
	private byte HE_SO_DAME = 5;
	private byte HE_SO_DAME_HE = 10;
	@Override
	public int[] getDame(int idskill, SkillTemplate skill) {
		int HE_SO_SKILL;
		switch (idskill) {
		case 17:
			HE_SO_SKILL = 6;
			break;
		case 18:
			HE_SO_SKILL = 4;
			break;
		default:
			HE_SO_SKILL = 1;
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
		nTrashItemDrop = 20;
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
			for (int i = 0; i < pt.member.size(); i++) {
				Char pp = (pt.member.get(i));
				if (pp != null && pp.id != p.id && pp.mapID == p.mapID
						&& pp.region == p.region) {
					pp.processQuestDuongTang(sobaodanh);
				}
			}
		}
		p.processQuestDuongTang(sobaodanh);
		hp=0;
		Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss bct ", "bossbct");
//		String info = p.getName()+" thành công tiêu diệt Bạch Cốt Tinh";
//		Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
		bornTime = System.currentTimeMillis()+ 2*60000;
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (sobaodanh-p.typeGiaiCuuDT==1) {
				// rot bua bao ho
				if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:10)){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO);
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
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc bua bao ho tu boss.SL:1","dropbuabh");
				}
				if(Map.r.nextInt(1000)<1){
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
				if(Map.r.nextInt(100)<30){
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
				for(int i = 0;i < 5;i++){
					Item it = Map.dropNguyenLieuSetMonster(Map.r.nextInt(60)+30);
					it.x = x + Map.r.nextInt(32);
					it.y = y + Map.r.nextInt(32);
					it.colorName = 0;
					it.isItemBoss=true;
					it.belong = p.userID;
					it.quantity=1;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}	
				}
				if(r.nextInt(100)<20){
					Item bualb = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.VONG_KIM_CO));
					bualb.x = x+Map.r.nextInt(20);
					bualb.y = y+Map.r.nextInt(20);
					bualb.belong = p.userID;
					if (map.addItemDrop(bualb,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, bualb));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, bualb));
						actor.addItemAutoGet(bualb);
					}
				}
			}
			for(int i = 0;i < 10;i++){
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.XU));
				it.x = x + Map.r.nextInt(32);
				it.y = y + Map.r.nextInt(32);
				it.colorName = 0;
				it.isItemBoss=true;
				it.belong = p.userID;
				it.quantity=(r.nextInt(2)+1)*5000;
				if (map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
				}	
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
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
			return (r.nextInt(50)+50)*100;
		return 0;
	}
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
	}
	@Override
	public boolean isBachCotTinh() {
		return true;
	}
	@Override
	public byte getTypeBachCotTinh() {
		return sobaodanh;
	}
}
