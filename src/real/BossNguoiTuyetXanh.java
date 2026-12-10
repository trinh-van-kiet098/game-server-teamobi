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

public class BossNguoiTuyetXanh extends BossNguoiTuyet {

	public BossNguoiTuyetXanh(Map mapLiveIn, MonsterTemplate template, int x,
			int y, int lv) {
		super(mapLiveIn, template, x, y, lv);
	}
	@Override
	public boolean isBossNguoiTuyetXanh() {
		return true;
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
			}
			isDead=true;
			hp=0;
			Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss sau ", "bossdie");
			nTrashItemDrop=100;
			bornTime=System.currentTimeMillis()+480*60000;
			map.getRegion(region).monstersTemp.add(id);
			map.getRegion(region).resetIdgen();
			map.getRegion(region).haveboss=false;
			String info = p.getName()+" thành công tiêu diệt "+ getName();
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
			Message m = null;
			try {
				m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				if (reason != 5) {
					int rd = Map.r.nextInt(100);
					if(EventNoel2019.isEventNoel()){
						Item it=Map.dropNguyenLieuSetRandom();
						if(it!=null){
							 it.x = x + Map.r.nextInt(10);
							 it.y = y + Map.r.nextInt(10);
							 it.colorName = 0;
							 it.belong = p.userID;
							 it.quantity=Map.r.nextInt(3)+3;
							 it.lock=1;
							 if (/*p.total_invent3>=0&&*/map.addItemDrop(it,actor)) {				
								 actor.sendMessage(Char.writeActorPos((Char) actor, it));					
								 actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
//								 actor.addItemAutoGet(it);
							 }
						 }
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
	
}
