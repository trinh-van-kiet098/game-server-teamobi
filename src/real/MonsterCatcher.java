package real;

import io.CMD_SERVER;
import io.Message;
import util.Util5L;
import data.Database;
import data.Item;
import data.ItemTemplate;
import data.Pet;

public class MonsterCatcher extends Monster {

	public MonsterCatcher(Map mapLiveIn, MonsterTemplate template, int x, int y){
		super(mapLiveIn, template, x, y);
		timeExist = System.currentTimeMillis() + 180000;
	}
	byte colorRuong=0;
	long timeExist = 0;
	byte totalruong=15;// tong so ruong van tieu nhan duoc
	boolean isCatching = false;
	public int idClan=-1;
	@Override
	public void update() {
		super.update();
		try {
			if(System.currentTimeMillis() - timeExist >= 0&&isRuongVanTieu()){
				onDie(null, -1, null);
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public boolean isTimeOver(){
		if(timeExist>0&&(System.currentTimeMillis()-timeExist>=0)||totalruong<=0)
			return true;
		return false;
	}
	@Override
	public byte getColorItem() {
		return colorRuong;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		all_char_poison.removeAllElements();
		removeAllEff();
		if(actor == null){
			return;
		}
		Char p = null;
		if(actor!=null)
			p=((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			Database.instance.saveOrtherLog("", p.charname, "loi bat pet", "batpet");
			return;
		}
//		map.getRegion(region).monstersTemp.add(id);
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			short[] idPet ={ItemTemplate.PET_DOI_1,ItemTemplate.PET_HO_1};
			short idTemplate = /*getMonsterTemplate().idItemGet;*/idPet[r.nextInt(idPet.length)];
			if(isRuongVanTieu()){
				map.getRegion(region).removeMonster(this);
				map.getRegion(region).resetIdgen();
			}else
			if(idTemplate!=-1){
				byte color = Item.COLOR_VIOLET;
				int rate = r.nextInt(100);
				if(rate < 3)
					color = Item.COLOR_WHITE;
				else if(rate < 8)
					color = Item.COLOR_BLUE;
				else if(rate < 23)
					color = Item.COLOR_YELLOW;
				else if(rate < 73)
					color = Item.COLOR_ORANGE;
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
				it.x = x;
				it.y = y;
				it.belong = p.userID;
				it.colorName = color;
				it.pet = new Pet();
				it.pet.getOptionPet(it);
				it.lock = 1;
//				if (map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
//					actor.addItemAutoGet(it);
//				}
				it.fixDongMoKhoa();
				p.addItemInventory(it);
				actor.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được 1 "+it.getName()));
				Database.instance.saveOrtherLog("", p.charname, "bat duoc "+it.getName()+":"+it.getInfoSave(), "batpet");
				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" vừa bắt được "+it.getName()));
				if(map.isMapPhoBan()){
					MapPhoBan.soluongPet--;
					MapPhoBan.timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(30*60000, 90*60000);
				}
				else if(map.isMapMineral()){
					MapMineral.soluongPet--;
					MapMineral.timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(30*60000, 90*60000);
				}
				else {
					Map.soluongPet--;
					Map.timePetAppear = System.currentTimeMillis() + Util5L.getRandomMinMax(30*60000, 90*60000);
				}
				p.pet2catch = null;
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_POS_SUMMON;
				eff.timeExist = System.currentTimeMillis();
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = id;
				eff.x = x / 16;
				eff.y = y / 16;
				eff.cat = cat;
				eff.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop);
				p.sendMessage(m2);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
//		timeReBorn = -1;
	}
	@Override
	public int getTimeReborn() {
		return -1;
	} 
	@Override
	public boolean isMonsterCatcher() {
		return true;
	}
	public long getRemainTime(){
		return (timeExist - System.currentTimeMillis())/1000;
	}
	public Clan getClan() {
		return Clan.ALL_CLAN.get(idClan);
	}
}
