package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import real.cmd.PartyHandler;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.SpawnBoss;
import data.Text;
import util.Util5L;

public class BossHangDong extends Boss73 {

	public BossHangDong() {
	}

	public BossHangDong(Map mapLiveIn, MonsterTemplate template, int x, int y,
			int lv) {
		super(mapLiveIn, template, x, y, lv);
	}
	@Override
	public boolean isGlobalBoss() {
		return true;
	}
	@Override
	public boolean isBossHangDong() {
		return true;
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu()||actor.isBatTubyPet())
			return 0;
		if(actor.isJustReviely())
			return 1;
		int HE_SO_SKILL = 1;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong())
			return 0;// miss
		int finaldam = 0;
		switch(idSkill){
		case 0:
		case NORMAL_ATTACK:
			finaldam = actor.getMaxHp()*25/100;
			HE_SO_SKILL = 4;
			break;
		case SKILL_ATTACK:
			finaldam = actor.getMaxHp()*2/5;
			HE_SO_SKILL = 6;
			break;
		case SKILL_HUTMAU:
			finaldam = actor.getMaxHp()*10/100;
			HE_SO_SKILL = 3;
			break;
		}
		if(finaldam < HE_SO_SKILL * HE_SO_DAM_QUAI * level )
			finaldam = (HE_SO_SKILL * HE_SO_DAM_QUAI * level * Util5L.getRandomMinMax(1000, 1500)/1000);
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
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			
		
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
		hp=0;
		Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss hang dong", "bosshangdong");
		map.getRegion(region).monstersTemp.add(id);
		map.getRegion(region).resetIdgen();
		map.getRegion(region).haveboss=false;
		map.sendAllPlayerInRegion(MessageCreator.createServerNotifyYellow(p.charname+" giết chết thống lĩnh hang động. Thưởng 1 triệu kinh nghiệm"), region);
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (reason != 5 && Map.onoffbanghoi) {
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
						for(int j = 0;j<map.getAllPlayerInRegion(region).size();j++){
							LiveActor a = map.getAllPlayerInRegion(region).get(j);
							if (map.addItemDrop(it,a)) {
								a.sendMessage(Char.writeActorPos((Char) a, it));
								a.sendToNearPlayer(Char.writeActorPos((Char) a, it));
								a.addItemAutoGet(it);
							}
						}
					}
				}
				if(r.nextInt(100) < 20){
					Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHAP_BAO_DAO_CHUA_GIAM_DINH));
					if (map.addItemDrop(it,actor)) {
						actor.sendMessage(Char.writeActorPos((Char) actor, it));
						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}	
				}
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.NGOC_LUC_BAO));
				if (map.addItemDrop(it,actor)) {
					actor.sendMessage(Char.writeActorPos((Char) actor, it));
					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
				}
				int soluongda = Util5L.getRandomMinMax(5,10);
				Short[] nglBang = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC,ItemTemplate.LONG_THACH};
				for(int i = 0;i<soluongda;i++){
					Item it1 = new Item(Map.All_ITEM_TEMPLATE.get(nglBang[r.nextInt(nglBang.length)]));
					it1.x = x + Map.r.nextInt(10);
					it1.y = y + Map.r.nextInt(10);
					if (map.addItemDrop(it1,actor)) {
						actor.sendMessage(Char.writeActorPos(p, it1));
						actor.sendToNearPlayer(Char.writeActorPos(p, it1));
						actor.addItemAutoGet(it1);
					}
				}
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			Map.addXPForCharNoItem(p, 1000000, true);
			p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		}
	}
	@Override
	public void bossDropItem(Char p) {
	}
	@Override
	public void BossDropItemPerHPlost(Char p) {
	}
}
