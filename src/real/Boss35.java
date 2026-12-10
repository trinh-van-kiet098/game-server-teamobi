package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import data.Database;
import data.Item;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

/**
 * boss son tac dau linh
 * @author Minh Tri
 *
 */
public class Boss35 extends Boss {

	public Boss35() {
	}

	public Boss35(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
	}

	public Boss35(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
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
				// System.err.println("DAM DOC: "+ef.poisonDam);
				try {
					long exp=getXpReceive(ef.damEff, level, null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p!=null&&p.isBot==-1&&!p.isCharBot()){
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
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
					all_char_poison.removeAllElements();
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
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
//		if (beStune) {
//			if (System.currentTimeMillis() > timeBeStune)
//				beStune = false;
//			return;
//		}
		if (doSummon) {
//			summonMinions(43);// tao ra quai con cho nao
		}
		if (target == null) {
			move();
		} else {
			//
			if (target!=null&&(target.getSession() == null || (/*target.getSession() != null && */target.getSession().exit))) {
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 32 && Map.abs(target.y - y) <= 32) {
				if (target.hp > 0 ) {
					move();
					attack(getskillActtack());
				}
			} else {
				move();
			}
		}
		monster_regen();
		doSummon = false;
	}
//	long timeSumm
	public Vector<Monster>subMons=new Vector<Monster>();// danh sach quai sinh ra
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		removeAllEff();
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return;
		}
		Char p = null;
		if (actor != null)
			p = ((Char) actor);
		if (isDead||hp<=0) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
//		Database.instance.saveOrtherLog("", "boss", p.charname+ " giet boss sau "+(3600-(timeSummon-System.currentTimeMillis())/1000)+" s", "bossdie");
//		SpawnBoss.TimerBossDie = System.currentTimeMillis();
		map.getRegion(region).monstersTemp.add(id);
		String info = p.getName()+" thành công tiêu diệt "+ getName();
		Map.sendMsgAllCharServer(
				MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (reason != 5) {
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
						it.x = x;
						it.y = y;
						it.belong = p.userID;
						if (map.addItemDrop(it,actor)) {
							actor.sendMessage(Char.writeActorPos((Char) actor, it));
							actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
						}
					}
				}
				// rot da cuong hoa cap 1
				if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:500)&&level>11&&Map.abs(p.lvDetail.lv-level)<=3){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_1);
					Item it = new Item(itemtemplate);
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.colorName = 0;
					it.belong = p.userID;
						it.setQuantity(1);
					if (map.addItemDrop(it,actor)) {
						actor.sendMessage(Char.writeActorPos((Char) actor, it));
						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
				if(Map.r.nextInt(100)<50){
					short iditem[]={ItemTemplate.MANH_BI_KIP_8X_2};
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
				}
				// rot bua bao ho
				if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:100)&&level>11&&Map.abs(p.lvDetail.lv-level)<=3){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.BUA_BAO_HO);
					Item it = new Item(itemtemplate);
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.colorName = 0;
//					it.lock=1;
					it.belong = p.userID;
						it.setQuantity(1);
					if (map.addItemDrop(it,actor)) {
						actor.sendMessage(Char.writeActorPos((Char) actor, it));
						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc bua bao ho tu boss.SL:1","dropbuabh");
				}
				short idBookSkill[]={159,164,171,176,181};
				short idBookSkill5x[]={412,413,414,415,416};
				if(Map.r.nextInt(100)<70){
					ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill[Map.r.nextInt(idBookSkill.length)]);
					if(level>=50){
						itemtemplate = Map.All_ITEM_TEMPLATE.get(idBookSkill5x[Map.r.nextInt(idBookSkill5x.length)]);
					}
					Item it = new Item(itemtemplate);
					it.x = x;
					it.y = y;
					it.colorName = 0;
					it.belong = p.userID;
					if (map.addItemDrop(it,actor)) {
						actor.sendMessage(Char.writeActorPos((Char) actor, it));
						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
			}
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			p.addXpForClan(getXpClanReceive(p.lvDetail.lv));
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
	}

}
