package real;

import io.Message;
import data.NameOptionItem;

public class MonsterNhaLinh extends TruCongThanh {
	public MonsterNhaLinh(Map mapLiveIn, MonsterTemplate template, int x, int y,short idTemplateMinion,byte team){
		super(mapLiveIn, template, x, y,true,idTemplateMinion,(byte)0);
		ownTeam = team;
	}
	public static int[][][] positionMonsterSummmon = {
		{{9,19},{9,26}},
		{{60,19},{60,26}}
	};
	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				subHp(ef.damEff);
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
		if(isDead)
			return;
		doSumonCuop();
		attack(getskillActtack());
		monster_regen();
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeDoSummon > delaySummonSkill) {
			lastTimeDoSummon = now;
			timeWaitSumonMinion=System.currentTimeMillis()+2500;
			prepareToSummonMinions();
			return;
		}
	}
	long timeSpawn = 0;
	int nM = 1;
	@Override
	public void doSumonCuop() {
		long now = System.currentTimeMillis();
		if(now-timeWaitSumonMinion>=0&&timeWaitSumonMinion>0){
			if(now - timeSpawn > 1000 && nM > 0){
				timeSpawn = now;
				for(int i = 0; i <positionMonsterSummmon[0].length;i++){
					MonsterTemplate mtTemplate = Map.monsterTemplates.get(idMonsterMinion);
					Monster mt = new MonsterArena(map,mtTemplate,positionMonsterSummmon[ownTeam][i][0]*Map.size
							,positionMonsterSummmon[ownTeam][i][1]*Map.size,(short)idMonsterMinion,ownTeam,(byte)i);
					mt.id = (short) map.getRegion(region).genIDBoss();
					mt.region = region;
					mt.hitDie = mt.maxhitDie = 10*100;
					setMinionInfo(mt);
					if(level == 1)
						mt.level = 1;
					else if(level == 2)
						mt.level = 2;
					else mt.level = 3;
//					mt.setOwner(this);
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
				}
				nM--;
			}
			if(nM == 0){
				timeWaitSumonMinion=0;
				nM = 5;
			}
		}
		
	}
	@Override
	public void bossDropItem(Char p) {
	}
	@Override
	public void BossDropItemPerHPlost(Char p) {
	}
}
