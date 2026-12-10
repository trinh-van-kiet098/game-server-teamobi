package data;

import io.Message;
import real.Char;
import real.DynamicEffMap;
import real.EffectManager;
import real.Map;
import real.MessageCreator;

public class MarKetMap extends Map {

	public MarKetMap() {
		// TODO Auto-generated constructor stub
	}

	public MarKetMap(int idMap, int idMapLoad, String name) {
		super(idMap, idMapLoad, name);
		// TODO Auto-generated constructor stub
	}

	public MarKetMap(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	@Override
	public void doChangeMapOK(Char player, Message message) {
		player.changeMapOk = true;
		if (player.getSession()!=null&&!player.getSession().isJ2ME()) {
			for (int i = 0; i < allDynamicEff.size(); i++) {
				DynamicEffMap ef = allDynamicEff.get(i);
				EffectManager eff = new EffectManager();
				eff.id = ef.id;
				// System.out.println("TAR EFF BUFF dobuff: "+skill.idEffBuff);
				eff.timeExist = System.currentTimeMillis() + 320000000;
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = player.id;
				eff.x = ef.x;
				eff.y = ef.y;
				eff.paintTop = ef.top_bottom;
				eff.cat = player.cat;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop);
				player.sendMessage(m);
			}
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
		}
		player.map.doSendAllChar2NewChar(player);
	}
}
