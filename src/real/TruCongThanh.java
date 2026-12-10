package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Vector;

import util.Util5L;
import data.CharChientruong;
import data.ChienTruongBang;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;

public class TruCongThanh extends normalBoss {
	private static final byte skillAoE = 7;
	int idMonsterMinion;
	public static final byte idskillByHe[][] = {{11,17},{12,18},{13,19},{14,20},{15,21},{16,22}};
	public static final short EFF_ATTACK[][]= {{247,248},{253,254},{249,250},{245,246},{251,252},{255,256}};
	public static final short EFF_NHA_DIE[][] = {{305,312},{307,315},{306,313},{309,311},{308,314},{310,310}};
	public int rebornTime = -1;
	public byte ownTeam = -1;
	byte soluongngl = 4;
	public TruCongThanh(Map mapLiveIn, MonsterTemplate template, int x, int y,boolean isTruChinh,short idTemplateMinion,byte he) {
		super(mapLiveIn, template, x, y,40);
		lastTimeDoSkill = System.currentTimeMillis();
		TruChinh = isTruChinh;
		idMonsterMinion = idTemplateMinion;
		if(!isTruChinh)
			hitDie = maxhitDie = 100*100;
		else hitDie = maxhitDie = 200*100;
//		maxxp = 0;
		xp = 0;
//		mp = maxmp = 100;
		lastTimeRegen = System.currentTimeMillis();
		this.he = he;
	}
	boolean TruChinh;
	long lastTimeRegenMP = 0;
	int mp,maxmp;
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
		if(isDead){
			if(isTruTrungTam()){
				long now = System.currentTimeMillis();
				if (now > bornTime) {
					bornTime = now;
					isDead = false;
					hp = getMaxHp();
					xp = getMaxExp();
					target = null;
					x = default_x;
					y = default_y;
					canBuff = true;
					removeAllEff();
					map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
					all_char_poison.removeAllElements();
					hitDie = maxhitDie;
				}			
			}
			return;
		}
//		if (beStune) {
//			if (System.currentTimeMillis() > timeBeStune)
//				beStune = false;
//			return;
//		}
//		doBossSumon();
		if (target != null) {
			if (target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
				target = null;
				return;
			}
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));
				target = null;
				x = default_x;
				y = default_y;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 150 && Map.abs(target.y - y) <= 150) {
				if (target.hp > 0) {
//					if(map.getThuocTinhMap() == MapMineral.MAP_TRUNG_TAM_CT || !isTruTrungTam())
						attack(getskillActtack());
				}
			} 
		}
		monster_regen();
		regenMP();
	}
	@Override
	public void move() {
	}
	
	@Override
	public void regenMP(){
		long now = System.currentTimeMillis();
		if(now - lastTimeRegenMP > 5000){
			if(mp < maxmp){
				MapMineral myMap = (MapMineral)map;
				setMp(getMp()+(5-myMap.getCurrentTruPhu(region))*getMaxMp()*5/100); // cang it tru cang hoi nhanh
				lastTimeRegenMP = now;
			}
		}
	}
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
//			if (now - lastTimeDoSummon > delaySummonSkill && monsMinion.size()/*map.getRegion(region).nMinions*/ < 40) {
//				lastTimeAttack = now;
//				lastTimeDoSummon = now;
//				lastTimeDoSkill = now;
//				prepareToSummonMinions();
//				return;
//			}
			if (idskill == idskillByHe[he][0]) {
				bossDoSkill(idskillByHe[he][0],(byte)50,150,(short)-1,-1);
				mp = 0;
				lastTimeAttack = now;
				return;
			}
			bossDoSkill(idskillByHe[he][1],(byte)50,150,(short)-1,-1);
			lastTimeAttack = now;
		}
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable()|| actor.isThanHuu()||actor.isBatTubyPet())
			return 0;
		if(Map.r.nextInt(100)<10)
			return 0;// miss
		if(actor.isJustReviely())
			return 1;
		int finaldam = 0;
		switch(idSkill){
		case 0: // dung tam
			finaldam = /*actor.getMaxHp()*25/100*/1;
			break;
		case 7:// dung tam
			finaldam = 1 ;
			break;
		case 11:
		case 12:
		case 13:
		case 14:
		case 15:
		case 16:
			finaldam = actor.getHp()-1;
			break;
		case 17:
		case 18:
		case 19:
		case 20:
		case 21:
		case 22:
			finaldam = actor.getMaxHp()*20/100;
			finaldam+= finaldam*getPcUpDam()/Char.PC_DIV;
			if(finaldam < 5000)
				finaldam = 5000 * Util5L.getRandomMinMax(1000, 1500) / 1000;
			break;
		}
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
		return finaldam*Util5L.getRandomMinMax(1000, 1200)/1000;
	}
	
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		if(getHitDie()>0){
			hp=(int)(getHitDie()*(long)getMaxHp()/getMaxHitDie());
			isDead=false;
			return;
		}
		synchronized (this) {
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
			
			if (isDead) {
				if (p != null) {
					p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
				}
				return;
			}
			soluongngl = 4;
			short idEffNhaDie = -1;
			if(isTruTrungTam())
				idEffNhaDie = EFF_NHA_DIE[map.getThuocTinhMap()][1];
			else idEffNhaDie = EFF_NHA_DIE[map.getThuocTinhMap()][0];
			EffectManager efftg = new EffectManager();
			efftg.id = idEffNhaDie;
			efftg.type = EffectManager.TYPE_STAND;
			efftg.idActor = id;
			efftg.x = x / 16;
			efftg.y = y / 16;
			efftg.cat = cat;
			efftg.paintTop = 1;
			Message msg = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
					efftg.x, efftg.y, efftg.cat, efftg.paintTop);
			sendMessageToChar(msg);
			isDead=true;
			if(p!=null&& map.ChienTruongDangDienRa(region)){
				int point=getpointByDanhHieu(p);
				p.doAddClanWarPoint(point,true);
				point=0;
				if(map.getThuocTinhMap()==MapMineral.MAP_TRUNG_TAM_CT){
					point=200;
				}else {
					if(isTruTrungTam()){
						if(ownTeam==-1){
							point=100;
						}else if(p.teamCT!=ownTeam)
							point=200;
					}
				}
				
				if(point>0)
					addPointForTeam(p.teamCT==0?ChienTruongBang.Team1:ChienTruongBang.Team2, point, p,(isNguHanhDan()?region:-1),map.mapId);
			}
			if(Map.r.nextInt(100)<5){
				int pc=r.nextInt(100);
				int idtem=ItemTemplate.TRUNG_HEO_RUNG;
				Item it = Map.dropTrungThuCuoi(idtem);
				it.x = x;
				it.y = y;
				it.setQuantity(1);
				it.colorName = 0;
				it.belong = p.userID;
				if (map.addItemDrop(it,actor)) {
					actor.sendMessage(Char.writeActorPos((Char) actor, it));
					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
				}
				try {
					Database.instance.saveOrtherLog("", p.charname, "danh roi trung "+it.getName()+" khi danh "+getName(), "trungDrop");
				} catch (Exception e) {
				}
			}
			if(isTruTrungTam()){
				if(!isNguHanhDan())
					ownTeam=p.teamCT;
//				Clan clan = Clan.ALL_CLAN.get(p.idClan);
//				if (clan != null) {
//					Database.instance.saveOrtherLog("", p.charname,
//							p.charname + " phá trụ. Bang " + clan.clan_name + " chiếm " + map.nameMap, "chiembang");
//					String info = p.getName() + " phá được trụ chính. Bang  " + clan.clan_name + " chiếm " + map.nameMap;
					String team = "Chính phái]";
					if(p.getTeamCT()==1)
						team = "Tà phái]";
					String info = p.getName()+"["+team + " phá "+getName()+" ở "+p.map.nameMap;
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.NOTIFY + ":  " + info.trim()));
//					map.setClan_owning(clan.clan_id);
//					clan.addMapOwner(map.mapId);
					doChangeTemplate();
					if(map.getThuocTinhMap() != MapMineral.MAP_TRUNG_TAM_CT){
						/*if(!map.isNhaChinhBiPha()){
							int soTruConLai = ChienTruongBang.soTruChinh.get(map.getIdChientruong()) - 1;
							if(soTruConLai < 0)
								soTruConLai = 0;
							ChienTruongBang.soTruChinh.put(map.getIdChientruong(),soTruConLai);						
						}*/
					}else{ 
						if (reason != 5) {
							Item bk = Map.dropPetBookSkill(level);
							if(bk!=null){
								bk.x = x + Map.r.nextInt(10);
								bk.y = y + Map.r.nextInt(10);
								if (map.addItemDrop(bk,actor)) {
									actor.sendMessage(Char.writeActorPos((Char) actor, bk));
									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, bk));
									actor.addItemAutoGet(bk);
								}
								Database.instance.saveOrtherLog("", actor.getName(),"nhat dc skill "+bk.getName(),"droppetbk");
							}
							int rd = Map.r.nextInt(100);
							if (rd > 40) {
								short typeRuong = ItemTemplate.RUONG_VANG;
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
							if(Map.r.nextInt(1000)<(p.lvDetail.lv<11?0:500)&&level>11){
								ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.DA_CUONG_HOA_3);
								Item it = new Item(itemtemplate);
								it.x = x + Map.r.nextInt(10);
								it.y = y + Map.r.nextInt(10);
								it.colorName = 0;
								it.belong = p.userID;
									it.quantity=1;
								if (map.addItemDrop(it,actor)) {
									actor.sendMessage(Char.writeActorPos((Char) actor, it));
									actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
									actor.addItemAutoGet(it);
								}
							}
						}
						ItemTemplate itemtemplate = Map.All_ITEM_TEMPLATE.get(ItemTemplate.RUONG_HOANG_KIM);
						Item it = new Item(itemtemplate);
						p.addItemInventory(it);
						short idBookSkill6x[] = {723,724,725,726,727};
						if(Map.r.nextInt(100) < 1){
							ItemTemplate itemtemplate1 = Map.All_ITEM_TEMPLATE.get(idBookSkill6x[Map.r.nextInt(idBookSkill6x.length)]);
							Item it1 = new Item(itemtemplate1);
							it1.x = x;
							it1.y = y;
							it1.colorName = 0;
							it1.belong = p.userID;
							if (map.addItemDrop(it1,actor)) {
								actor.sendMessage(Char.writeActorPos((Char) actor, it1));
								actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it1));
								actor.addItemAutoGet(it1);
							}
						}
						Vector<CharChientruong> myteam = null;
						if(p.getTeamCT() == Char.T1)
							myteam = ChienTruongBang.Team1;
						else myteam = ChienTruongBang.Team2;
						if(myteam != null && myteam.size() > 0){
							long timeBuffBaron=System.currentTimeMillis()+ 3*60000;
							for(int i =0;i<myteam.size();i++){
								CharChientruong cct=myteam.get(i);
								Char c = CharManager.instance.getByUserID(cct.userId);
								/*if(c==null){
									c = CharManager.instance.getByUserIDOut(cct.userId);
								}*/
								if(c!=null&&c.region==region&&c.mapID==map.mapId){
									cct.timeBuffBaron=timeBuffBaron;
									EffectManager eff = new EffectManager();
									eff.id = EffectManager.EFF_BUFFBYNHACHINH;
									eff.timeExist = timeBuffBaron;
									eff.type = EffectManager.TYPE_AT_ACTOR;
									eff.idActor = c.id;
									eff.x = c.x;
									eff.y = c.y;
									eff.cat = c.cat;
									c.doAddEffect(eff,null,0);
									Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
									c.sendMessage(m);
									c.sendToNearPlayer(m);
								}
							}
						}
					}
					map.getRegion(region).setTeamChientruong(p.teamCT);
//				}
			}else{
				byte sotruconlai = (byte) (map.getCurrentTruPhu(region) -1);
				if(sotruconlai < 0)
					sotruconlai = 0;
				RegionMineral rg=(RegionMineral)map.getRegion(region);
				map.setCurrentTruPhu(rg,sotruconlai);
			}
			dropManhAnChienTruong(p);
			if(map.getRegion(region).getTONG_NGL_PP()>0){
				map.getRegion(region).subNgl(1);
				Item it = null;
				if(r.nextInt(100) < 70)
					it = Map.dropNglGhepPP();
				else 
					it = Map.dropNglPhiPhongRanDom(Util5L.getRandomMinMax(0, 4));
				if(it!=null){
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.belong = p.userID;
					it.createOptionItem();
					if (Map.checkItemGetAuto((Char)actor,it)&&map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
							actor.addItemAutoGet(it);
					}
				}
			}
			int pcUpnglngoaitrang=p.getPcUPNguyenLieuNgoaiTrang();
			if(Map.r.nextInt(100)<80/*5*/+pcUpnglngoaitrang/100 && MAX_NGUYEN_LIEU_ROI > 0){
				Item it = Map.dropNguyenLieuSetTruCT();
				if(it!=null){
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.belong = p.userID;
					it.createOptionItem();
					MAX_NGUYEN_LIEU_ROI--;
					if (map.addItemDrop(it,actor)) {
//						actor.sendMessage(Char.writeActorPos((Char) actor, it));
//						actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
						actor.addItemAutoGet(it);
					}
				}
			}
			
			if(Map.r.nextInt(100)<50){
				if(isNguHanhDan()){
					if(p.getSlotInventory()>=1){
						short iditem[]={ItemTemplate.MANH_BI_KIP_8X_4,ItemTemplate.MANH_BI_KIP_8X_5,ItemTemplate.MANH_BI_KIP_8X_6};
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
						p.addItemInventory(khoa);
						Database.instance.saveOrtherLog("", p.charname, "nhan "+khoa.getName(), "manhbkct");
					}
				}else{
					if(p.getSlotInventory()>=1){
						short iditem[]={ItemTemplate.MANH_BI_KIP_8X_1,ItemTemplate.MANH_BI_KIP_8X_3,ItemTemplate.MANH_BI_KIP_8X_2};
						Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(iditem[Map.r.nextInt(iditem.length)]));
						p.addItemInventory(khoa);
						Database.instance.saveOrtherLog("", p.charname, "nhan "+khoa.getName(), "manhbkct");
					}
				}
			}
			
			if(!isTruTrungTam())
				map.getRegion(region).monstersTemp.add(id);
			Message m = null;
			try {
				m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				
				if (map != null)
					map.sendAllPlayerInRegion(m, p.region);
				p.addXpForClan(10000);
			} catch (Exception e) {
				e.printStackTrace();
			}
			bornTime = System.currentTimeMillis() + rebornTime;
			isDead = true;
			hp = 0;
			p.checkFinishQuestAnMay(QuestTemplate.TYPE_DANH_CT, 0, 0, 1);
			p.checkFinishQuestForOtherClanMember(QuestTemplate.TYPE_DANH_CT, 0, 0, 1);
		}
		
	}
	public static short MAX_NGUYEN_LIEU_ROI = 150;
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
					if(isTruTrungTam()&&ownTeam==c.teamCT)
						continue;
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
			if (allTatget.size() > 0) {
				EffectManager effAtTru = new EffectManager();
				effAtTru.id = EFF_ATTACK[map.getThuocTinhMap()][0];
				effAtTru.type = EffectManager.TYPE_STAND;
				effAtTru.idActor = id;
				effAtTru.x = x / 16;
				effAtTru.y = y / 16;
				effAtTru.cat = cat;
				effAtTru.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
						effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
				sendMessageToChar(m2);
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
					addEffectAttack(EFF_ATTACK[map.getThuocTinhMap()][1], tg,allDam.get(i));
//					if(idEff>0){
//						if (!tg.isKimChungTrao() && !tg.isKhangHieuUngTT()) {
//							int timeEffect = timeEff;
//							if (tg.getHp() > 0) {
//								if (tg.hEffectServer.get(idEff) == null) {
//									EffectManager eff = new EffectManager();
//									eff.id = idEff;
//									eff.timeExist = System.currentTimeMillis() + timeEffect;
//									eff.type = EffectManager.TYPE_AT_ACTOR;
//									eff.idActor = tg.id;
//									eff.x = tg.x;
//									eff.y = tg.y;
//									eff.cat = tg.cat;
////									tg.doAddEffect(eff, null);
//									eff.paintTop = 1;
//									Message m1 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(),
//											eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
//									tg.sendMessage(m1);
//									tg.sendToNearPlayer(m1);
//								}
//							}
//						}
//					}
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
	
	@Override
	public void doNormalAttack(long now, byte idskill) {
		int ntarget = 1;
		Vector<LiveActor> allTatget = new Vector<LiveActor>();
		Vector<Integer> allDam = new Vector<Integer>();
		try {
			allTatget.add(target);
			EffectManager effAtTru = new EffectManager();
			effAtTru.id = EFF_ATTACK[map.getThuocTinhMap()][0];
			effAtTru.type = EffectManager.TYPE_STAND;
			effAtTru.idActor = id;
			effAtTru.x = x / 16;
			effAtTru.y = y / 16;
			effAtTru.cat = cat;
			effAtTru.paintTop = 1;
			Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
					effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
			sendMessageToChar(m2);
			int ahp = attackDam(target, idskill, 0);
			ahp -= target.subAttacked(ahp,this); // check option item cao cap
			if(target.isBatTubyPet()){
				ahp = 0;
			}
			if (ahp <= 0) {
				target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,
						NameOptionItem.COLOR_ITEM_YELLOW, Text.MISS, "monster attack", EffectManager.ID_TEXT_NE));
			}
			if(target.isKhangDonDanh()){
				int bd = target.khang_don_danh_pp(ahp);
				if(bd>0){
					if(countMonsterMinion()<=0){
					if(bd >= hp && getHitDie() > 0){
						bd = hp/5;
					}
					int nhit=(int)(bd*(long)getMaxHitDie()/getMaxHp());
					if(nhit>100)
						nhit=100;
					hp-=bd;
					if(hp<=0){
						hp=0;
						onDie(target, 0,null);
					}
					subHitDie(nhit,"doNormalAttack trucongthanh");
					}
					ahp = 0;
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
				}
			}
			allDam.add(ahp);
			addEffectAttack(EFF_ATTACK[map.getThuocTinhMap()][1], target,ahp);
			Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
			m.dos.writeByte(1);
			m.dos.writeShort(id); // A
			m.dos.writeInt(this.hp);
			m.dos.writeByte(target.cat);
			m.dos.writeByte(ntarget);
			for (int i = 0; i < ntarget; i++) {
				m.dos.writeShort(allTatget.get(i).id);
				m.dos.writeInt(allDam.get(i));
				allTatget.get(i).hp -= ahp;
				if (allTatget.get(i).hp < 0) {
					allTatget.get(i).hp = 0;
				}
				m.dos.writeInt(allTatget.get(i).hp);
			}
			m.dos.writeByte(idskill);
			target.sendToNearPlayer(m);
			target.sendMessage(m);
			lastTimeAttack = now;
			if (target.hp <= 0) {
				target.onDie(target, -1,this);
				target.sendMenuDie("trucong thanh giet2");
			} else {
			}
			int backDam = 0;
			if (target.haveBackDam()) {
				int pc = target.getBackDam();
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
			m.cleanup();
		} catch (Exception e1) {
		}
	
	}
	
	private void addEffectAttack(short idEffectTg,LiveActor target,int dam){
		EffectManager efftg = new EffectManager();
		efftg.id = idEffectTg;
		efftg.type = EffectManager.TYPE_STAND;
		efftg.idActor = target.id;
		efftg.x = target.x / 16;
		efftg.y = target.y / 16;
		efftg.cat = target.cat;
		efftg.paintTop = 1;
		Message m = MessageCreator.createMsgDynamicNewEffect(efftg.id, efftg.getTimeExist(), efftg.type, efftg.idActor,
				efftg.x, efftg.y, efftg.cat, efftg.paintTop,dam);
		sendMessageToChar(m);
	}
	@Override
	protected byte getskillActtack() {
		if(getMp() == getMaxMp())
			return skillAoE;
//			return idskillByHe[he][0];
		else return idskillByHe[he][1];
	}
	@Override
	public void setMp(int mp) {
		this.mp = mp;
		if(mp > maxmp)
			mp = maxmp;
	}
	@Override
	public int getMp() {
		return mp;
	}
	@Override
	public int getMaxMp() {
		return maxmp;
	}
	@Override
	public boolean isTruCongThanh() {
		return true;
	}
	@Override
	public boolean isTruTrungTam() {
		return TruChinh;
	}
	@Override
	public void actorDie() {
		map.getRegion(region).monstersTemp.add(id);
		isDead = true;
		hp = 0;
		try {
			map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
		} catch (IOException e) {
		}
	}
	
	@Override
	public void doSumonCuop() {// tao ra monster con cho nay
		if(System.currentTimeMillis()-timeWaitSumonMinion>=0&&timeWaitSumonMinion>0){
			timeWaitSumonMinion=0;
			int nM = 20-monsMinion.size();// so luong minion con co the tao
			if(nM<=0)
				return;
			int nran=Util5L.getRandomMinMax(5, 10);
			if(nM>nran)
				nM=nran;
			for (int i = 0; i < nM; i++) {
				MonsterTemplate mtTemplate = Map.monsterTemplates.get(idMonsterMinion);
				Monster mt = new MonsterMinion(map, mtTemplate, default_x+Map.r.nextInt(4)*Map.size, default_y+Map.r.nextInt(4)*Map.size);
				mt.id = (short) map.getRegion(region).genIDBoss();
				mt.region = region;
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
			//	mt.doAddEffect(eff, null);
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
			}
		}
		
	}
	@Override
	public int getpointByDanhHieu(Char p) {
		if(map.getThuocTinhMap()==MapMineral.MAP_TRUNG_TAM_CT){
			return 1000;
		}else {
			if(isTruTrungTam()){
				return 200/*500*/;
			}
		}
		return 100/*200*/;
	}
//	private void addPointForTeam(Vector<CharChientruong> team, int point,Char p){
//		if(team != null && team.size() > 0){
//			for(int i =0;i<team.size();i++){
//				if(team.get(i).userId!=p.userID){
//					Char c=CharManager.instance.getByUserID(team.get(i).userId);
//					if(c!=null&&c.map.isMapMineral()){
//						team.get(i).clanWar_point += point;
//						c.clanWar_point += point;
//					}
//				}
//			}
//		}
//	}
	@Override
	public boolean canFocus(LiveActor p) {
		if(ownTeam==-1)
			return true;
		return p.getTeamCT()!=ownTeam;
	}
	@Override
	public byte getTeamCT() {
		return ownTeam;//(byte)map.getRegion(region).getTeamChienTruong();
	}
	public boolean isNguHanhDan(){
		return map.mapId==Map.ID_MAP_TRUNG_TAM;
	}
	public void doChangeTemplate(){
		if(ownTeam>-1){
//		 chuyen doi template khi bi giet chet
			MonsterTemplate mons=Map.monsterTemplates.get(getMonsterTemplate().idTemplateChange[ownTeam]);
			type=mons.id;
			this.idTemplate = mons.id;
		}
	}
	@Override
	public int getPcUpDam() {
		if(hEffectServer.get(EffectManager.EFF_BUFFDAMENHA)!=null){
			return hEffectServer.get(EffectManager.EFF_BUFFDAMENHA).dam;
		}
		return 0;
	}
	public void dropManhAnChienTruong(Char p){
		try {
			Region rg=map.getRegion(region);
			int colormanh=Item.COLOR_YELLOW;
			Item it = Map.dropManhAnRanDom(5, colormanh);// chien truong
			if(it!=null){
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.belong = p.userID;
				it.createOptionItem();
				if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//					p.sendMessage(Char.writeActorPos((Char) p, it));
//					p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
					p.addItemAutoGet(it);
				}
			}
			int totalcam=rg.getToTalManhCam((isTruTrungTam()?2:1));
			int totaltim=rg.getToTalManhTim(isTruTrungTam()?2:1);
			if(totalcam>0){
				rg.subManhCam(0,1);
				it = Map.dropManhAnRanDom(5, Item.COLOR_ORANGE);// chien truong
				if(it!=null){
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.belong = p.userID;
					it.createOptionItem();
					if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//						p.sendMessage(Char.writeActorPos((Char) p, it));
//						p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
							p.addItemAutoGet(it);
					}
				}
			}
			if(totaltim>0){
				rg.subManhTim(0,1);
				it = Map.dropManhAnRanDom(5, Item.COLOR_VIOLET);// chien truong
				if(it!=null){
					it.x = x + Map.r.nextInt(10);
					it.y = y + Map.r.nextInt(10);
					it.belong = p.userID;
					it.createOptionItem();
					if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {// kiem tra neu loai item do co auto nhat thi tra ve ko thi thoi
//						p.sendMessage(Char.writeActorPos((Char) p, it));
//						p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
						p.addItemAutoGet(it);
					}
				}
			}
		} catch (Exception e) {
		}
	}
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
		if(p == null)
			return;
		if(isDead)
			return;
		if(idAttacker != p.id)
			idAttacker = p.id;
		if(getHp() <= getMaxHp()*nItemDrop/10){
			nItemDrop--;
			byte color = -1;
			int rd1 = r.nextInt(100);
			if (rd1 < 5) {
				color = ItemOption.COLOR_ORANGE; // do cam
			} else if (rd1 < 15) {
				color = ItemOption.COLOR_VIOLET; // do tim
			} else
				color = ItemOption.COLOR_YELLOW;

			Item it = Map.dropItem(p.lvDetail.lv, color, p.classID);
			if (it != null) {
				it.x = x + Map.r.nextInt(10);
				it.y = y + Map.r.nextInt(10);
				it.colorName = (byte) color;
				it.belong = p.userID;
				if (r.nextInt(100) < 50) {
					it.level += 5;
				}
				int plusRate = Map.r.nextInt(100);
				if (plusRate < 5)
					it.plus = 3;
				else if (plusRate < 20)
					it.plus = 2;
				else if (plusRate < 50)
					it.plus = 1;
				else
					it.plus = 0;
				it.createOptionItem();
				if (Map.checkItemGetAuto((Char) p, it) && map.addItemDrop(it,p)) {
//					p.sendMessage(Char.writeActorPos((Char) p, it));
//					p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
					p.addItemAutoGet(it);
				}
			}
		}
		if(isTruTrungTam()){
			if(hitDie <= maxhitDie/4 * (soluongngl - 1) && hitDie > 0){
				Item it = Map.dropNglPhiPhongRanDom(normalBoss.colorNglPP[r.nextInt(normalBoss.colorNglPP.length)]);
				if(it!=null){
					it.x = x + Map.r.nextInt(32);
					it.y = y + Map.r.nextInt(32);
					it.belong = p.userID;
					it.isItemBoss = true;
					if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//						p.sendMessage(Char.writeActorPos((Char) p, it));
//						p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
						p.addItemAutoGet(it);
					}
					soluongngl--;
				}
			}
		}else{
			if(hitDie <= maxhitDie/20 * (nNglPhiPhong - 1) && hitDie > 0){
				Item it = Map.dropNglPhiPhongRanDom(normalBoss.colorNglPP[nNglPhiPhong]);// chien truong
				it.x = x + Map.r.nextInt(32);
				it.y = y + Map.r.nextInt(32);
				it.belong = p.userID;
				it.isItemBoss = true;
				if (Map.checkItemGetAuto(p,it)&&map.addItemDrop(it,p)) {
//					p.sendMessage(Char.writeActorPos((Char) p, it));
//					p.sendToNearPlayer(Char.writeActorPos((Char) p, it));
					p.addItemAutoGet(it);
				}
				nNglPhiPhong--;
			}
		}
	}
	@Override
	public int getPointHoatDong(Char p) {
		if(isTruCongThanh())
			return 200;
		if(isTruTrungTam())
			return 500;
		if(isNguHanhDan())
			return 500;
		return super.getPointHoatDong(p);
	}
}
