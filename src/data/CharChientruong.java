package data;

import io.Message;

import java.util.Hashtable;
import java.util.Vector;

import real.Actor;
import real.Char;
import real.CharManager;
import real.EffectManager;
import real.ItemUsing;
import real.Map;
import real.MessageCreator;

public class CharChientruong {
	public String name="";
	public int userId=0;
	public short level=1,danhhieuCT=-1;
	long exp=0;
	public long luchien=0;
	public byte team=-1;
	public int clanWar_point=0;
	public long timeBuffBaron=0,timeBattu=0;
	public long timeChangeMap=0;// thoi gian chuyen map sau khi chet
	public Vector<Integer>CharKill=new Vector<Integer>();
	public Hashtable<Integer, Integer>h_charKill=new Hashtable<Integer, Integer>(); 
	
	public int dam_tru=1, dam_quai=1,giap_tru=0, giap_quai=0;
	
//	public Vector<ItemUsing> vItemUsing = new Vector<ItemUsing>();
//	public Hashtable<Short, ItemOption> hOptionsItem= new Hashtable<Short, ItemOption>();// option for item using
//	long lastTimeUseItemTeam = 0;
	public Hashtable<Short, ItemUsing> hItemUse= new Hashtable<Short, ItemUsing>();// option for item using
	
	public CharChientruong() {
	}
	public long getLevel(int type){
		return exp;
	}
	public long getLucChien(int type){
		return luchien;
	}
	public long getTimeChuyenMap(){
		long time=(timeChangeMap-System.currentTimeMillis())/1000;
		if(time>0)
			return time;
		return 0;
	}
	public int getKhangTatCa(){
		ItemUsing item=hItemUse.get(ItemTemplate.KHANG_THE_HOAN);
		if(item!=null&&item.getTimeExist()>0){
			return 1500;
		}
		return 0;
	}
	public int getTangSatThuong(){
		ItemUsing item=hItemUse.get(ItemTemplate.LONG_LUC_HOAN);
		if(item!=null&&item.getTimeExist()>0){
			return 5000;
		}
		return 0;
	}
	public int getGiamSatThuong(){
		ItemUsing item=hItemUse.get(ItemTemplate.LENH_BAI_CT);
		if(item!=null&&item.getTimeExist()>0){
			return 3000;
		}
		return 0;
	}
	public boolean addCharKill(int charDbiD){
		if(h_charKill.get(charDbiD)!=null)
			return false;
		if(CharKill.size()>=5){// test de 1
			int id=CharKill.remove(CharKill.size()-1);
			h_charKill.remove(id);
		}
		CharKill.add(charDbiD);
		h_charKill.put(charDbiD,charDbiD);
		return true;
		
	}
	public void doUseItemCT(Item it){
		Char p = CharManager.instance.getByUserID(userId);
		ItemUsing ituse=hItemUse.get((short)it.getIdTemplate());
		int diem=0;
		if(ituse==null||ituse.canUse()<=0){// cho phép dùng
			if(it.isBayDiaHoa()){// huy diet ng choi trong pham vi nhat dinh tinh tu vi tri cua minh
				p.addHoatLuc(20);
				ItemOption range=it.getOption(NameOptionItem.BAY_CT);
				Vector<Char>allchar=p.map.getAllPlayerInRegion(p.region);
				for(int i=0;i<allchar.size();i++){
					Char c=allchar.get(i);
					if(c.id!=p.id&&p.near(c, range.getValue()*Map.size)){
						EffectManager eff = new EffectManager();
						eff.id = EffectManager.EFF_BOM;
						eff.timeExist = System.currentTimeMillis();
						eff.type = EffectManager.TYPE_STAND;
						eff.idActor = c.id;
						eff.x = c.x / 16;
						eff.y = c.y / 16;
						eff.cat = c.cat;
						eff.paintTop = 1;
						Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
								eff.x, eff.y, eff.cat, eff.paintTop,c.hp);
						c.sendMessage(m2);
						c.sendToNearPlayer(m2);
//						c.onDie(c, 0,null);
						c.onDie(null, -1000, null);
						c.sendMenuDie("map doattack player giet 2");
						diem+=3;
					}
				}
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_BOM;
				eff.timeExist = System.currentTimeMillis();
				eff.type = EffectManager.TYPE_STAND;
				eff.idActor = p.id;
				eff.x = p.x / 16;
				eff.y = p.y / 16;
				eff.cat = p.cat;
			//	mt.doAddEffect(eff, null);
				eff.paintTop = 1;
				Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
						eff.x, eff.y, eff.cat, eff.paintTop);
				p.sendMessage(m2);
				p.sendToNearPlayer(m2);
			}else
				p.addHoatLuc(5);
			ItemOption opTime = it.getOption(NameOptionItem.THOI_GIAN_DUY_TRI);
			if(ituse==null){
				ituse = new ItemUsing();
				ituse.id = (short)it.getIdTemplate();
				if(opTime!=null){
					ituse.timeExist = System.currentTimeMillis() +  opTime.getValue()*60000;
					p.sendMessage(MessageCreator.createMsgTimeCountdown(it.getName() +" "+Text.REMAIN,ituse.getTimeExist()/1000, -1, it.idTemplate,1,it.getItemTemplate().idIcon));
				}
				ituse.timeUse=System.currentTimeMillis()+3*60000;// cho 3 phut
				ituse.name = it.getName();
				hItemUse.put((short)it.getIdTemplate(), ituse);
			}else{// update lai thoi gian su dung
				ituse.timeUse=System.currentTimeMillis()+3*60000;// cho 3 phut
				if(opTime!=null){
					ituse.timeExist = System.currentTimeMillis() +  opTime.getValue()*60000;
					p.sendMessage(MessageCreator.createMsgTimeCountdown(it.getName() +" "+Text.REMAIN,ituse.getTimeExist()/1000, -1, it.idTemplate,1,it.getItemTemplate().idIcon));
				}
			}
			ChienTruongBang.addItemUse(it.getIdTemplate());
			p.doAddClanWarPoint(it.getOption(NameOptionItem.DIEM_CHIEN_TRUONG).getValue()+diem, true);
//			p.doAddPointHoatDong(50);
//			Database.instance.updatePointChar(p.charDBID, "pointhoatdong",p.point_hoat_dong);
			
		}else {
			p.sendMessage(MessageCreator.createServerNotifyWhite("Dùng lại sau "+ituse.canUse()+"s"));
			return;
		}
		/*if(it.isItemTeam()){
		int pointForItem = 3;
		if(it.isItemTeam()){
			if(ChienTruongBang.getTimeChienTruong()<= 15){
				p.sendMessage(MessageCreator.createServerNotifyWhite("không thể dùng lúc này"));
				return;
			}
			if(System.currentTimeMillis() - lastTimeUseItemTeam < 5*60000){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Giãn cách 5 phút"));
				return;
			}else
				lastTimeUseItemTeam = System.currentTimeMillis();
			pointForItem = 5;
		}
		int timeduytri = 0;
		ItemOption op = null;
		switch(it.getIdTemplate()){
		case ItemTemplate.SINH_MENH_HOAN:
			op=it.getAllOption().get(NameOptionItem.SINH_LUC_PC);
			break;
		case ItemTemplate.LONG_LUC_HOAN:
			op=it.getAllOption().get(NameOptionItem.TANG_SAT_THUONG);
			break;
		case ItemTemplate.MINH_MAN_HOAN:
			op=it.getAllOption().get(NameOptionItem.CHINH_XAC);
			break;
		case ItemTemplate.KHANG_THE_HOAN:
			op=it.getAllOption().get(NameOptionItem.KHANG_TAT_CA_PC);
			break;
		case ItemTemplate.TRUY_ANH_HOAN:
			op=it.getAllOption().get(NameOptionItem.NE_TRANH_PC);
			break;
		case ItemTemplate.THO_PHONG_HOAN:
			op=it.getAllOption().get(NameOptionItem.KHANG_THO_PC);
			break;
		case ItemTemplate.BANG_PHONG_HOAN:
			op=it.getAllOption().get(NameOptionItem.KHANG_THUY_PC);
			break;
		case ItemTemplate.HOA_PHONG_HOAN:
			op=it.getAllOption().get(NameOptionItem.KHANG_HOA_PC);
			break;
		case ItemTemplate.VAT_PHONG_HOAN:
			op=it.getAllOption().get(NameOptionItem.KHANG_VAT_LY_PC);
			break;
		case ItemTemplate.DOC_PHONG_HOAN:
			op=it.getAllOption().get(NameOptionItem.KHANG_DOC_PC);
			break;
		case ItemTemplate.CHIEN_CO:
			op=it.getAllOption().get(NameOptionItem.TANG_SAT_THUONG_PHE);
			break;
		case ItemTemplate.LENH_BAI_CT:
			op=it.getAllOption().get(NameOptionItem.GIAM_SAT_THUONG_PHE);
			break;
		case ItemTemplate.BAY_DIA_HOA:
			op=it.getAllOption().get(NameOptionItem.BAY_CT);
			break;
		}
		ItemOption opTime = it.getOption(NameOptionItem.THOI_GIAN_DUY_TRI);
		if(opTime != null)
			timeduytri = opTime.getValue();
		ItemUsing iu = new ItemUsing();
		iu.id = op.getIDname();
		iu.timeExist = System.currentTimeMillis() + timeduytri*60000;
		iu.name = it.getName();
		doAddItemUsing(iu,it,this);
		if(it.getIdTemplate() == ItemTemplate.CHIEN_CO || it.getIdTemplate()==ItemTemplate.LENH_BAI_CT){
			Vector<CharChientruong> myteam = null;
			if(p.getTeamCT() == Char.T1)
				myteam = ChienTruongBang.Team1;
			else myteam = ChienTruongBang.Team2;
			if(myteam != null && myteam.size() > 0){
				for(int i =0;i<myteam.size();i++){
					Char c = CharManager.instance.getByUserID(myteam.get(i).userId);
					if(c != null && c.mapID == p.mapID && c!=p){
						ItemUsing item = iu.clone();
						CharChientruong.doAddItemUsing(item,it,ChienTruongBang.hMemberCT.get(c.userID));
					}
				}
			}
			TruCongThanh mt = (TruCongThanh) p.map.getMonster(p.map.getRegion(p.region).getIdNhaChinh(), p.region);
			if(mt != null){
				if(mt.ownTeam == p.getTeamCT()){
					EffectManager eff = new EffectManager();
					eff.id = it.getItemTemplate().idEff;
					eff.timeExist = System.currentTimeMillis()+timeduytri*60000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = mt.id;
					eff.x = mt.x;
					eff.y = mt.y;
					eff.cat = mt.cat;
					eff.idEff = -1; 
					eff.dam = op.getValue();
					mt.doAddEffect(eff, 0, 0);
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
					p.sendMessage(m);
					p.sendToNearPlayer(m);
				}
			}
			p.doAddClanWarPoint(pointForItem);
			Database.instance.saveOrtherLog("", p.charname,"su dung item "+it.getName(), "itemuse");
		}
		if(it.getIdTemplate() == ItemTemplate.BAY_DIA_HOA){
			Vector<CharChientruong> enemyTeam = null;
			if(p.getTeamCT() == Char.T1)
				enemyTeam = ChienTruongBang.Team2;
			else enemyTeam = ChienTruongBang.Team1;
			for(int i =0;i<enemyTeam.size();i++){
				Char c = CharManager.instance.getByUserID(enemyTeam.get(i).userId);
				if(c!=null&&p.mapID==c.mapID&&c.region==p.region&&!c.isDead)
					if(p.near(c, op.value*16)){
						EffectManager eff = new EffectManager();
						eff.id = EffectManager.EFF_BOM;
						eff.timeExist = System.currentTimeMillis();
						eff.type = EffectManager.TYPE_STAND;
						eff.idActor = c.id;
						eff.x = c.x / 16;
						eff.y = c.y / 16;
						eff.cat = c.cat;
					//	mt.doAddEffect(eff, null);
						eff.paintTop = 1;
						Message m2 = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor,
								eff.x, eff.y, eff.cat, eff.paintTop);
						p.sendMessage(m2);
						p.sendToNearPlayer(m2);
						c.onDie(c, 0,null);
						c.sendMenuDie("map doattack player giet 2");
					}
			}
		}*/
		p.doUseItem((short)it.getIdTemplate(), 1,it.getLock());
	}
	public static void doAddItemUsing(ItemUsing iu,Actor it,CharChientruong p) {
//		boolean haveItem = false;
//		Char realChar = CharManager.instance.getByUserID(p.userId);
//		for(int i = 0;i<p.vItemUsing.size();i++){
//			ItemUsing itUsing = p.vItemUsing.get(i);
//			if(itUsing.id == iu.id){	
//				itUsing.timeExist = iu.timeExist;
//				haveItem = true;
//				realChar.sendMessage(MessageCreator.createMsgTimeCountdown(it.getName() +" "+Text.REMAIN,itUsing.getTimeExist()/1000, -1, itUsing.id_countdown,1,-1));
//				return;
//			}
//		}
//		if (iu == null)
//			return;
//		if(!haveItem)
//			iu.id_countdown = it.getItemTemplate().idTemplate;
//		p.vItemUsing.add(iu);
//		ItemOption op = it.getAllOption().get(iu.id);
//		p.hOptionsItem.put(op.getIDname(), op);
//		realChar.calculateAttrib(false);
//		realChar.sendMessage(MessageCreator.createMainCharInfoMessage(realChar));
//		if(iu.getTimeExist()/1000>0)
//			realChar.sendMessage(MessageCreator.createMsgTimeCountdown(it.getName() +" "+Text.REMAIN,iu.getTimeExist()/1000, -1, iu.id_countdown,1,it.getItemTemplate().idIcon));
//		realChar.sendCharInfo2Near();
	}
	public static void removeAllItemCT(CharChientruong c){
//		Char p = CharManager.instance.getByUserID(c.userId);
//		while(c.vItemUsing.size() > 0){
//			ItemUsing iu = c.vItemUsing.remove(0);
//			p.sendMessage(MessageCreator.createMsgTimeCountdown(iu.name + " " + Text.REMAIN, -1, -1, iu.id_countdown,1,-1));
//		}
//		c.vItemUsing.removeAllElements();
//		c.hOptionsItem.clear();
//		p.calculateAttrib(false);
//		p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
//		p.sendCharInfo2Near();
	}
	public void removeOptionItemOnChar(int idOption) {
//		hOptionsItem.remove((short) idOption);
	}
	
	
}
