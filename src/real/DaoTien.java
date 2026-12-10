package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import data.Database;
import data.Item;
import data.ItemTemplate;
import data.QuestTemplate;
import data.Text;

public class DaoTien extends Monster {
	public DaoTien(Map mapLiveIn, MonsterTemplate template, int x, int y){
		super(mapLiveIn, template, x, y);
	}
	@Override
	public void update() {
		super.update();
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		all_char_poison.removeAllElements();
		removeAllEff();
		if(actor==null){
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return ;
		}
		Char p = null;
		if(actor!=null)
			p=((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		map.getRegion(region).monstersTemp.add(id);
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
			short idTemplate = -1;
			if(getMonsterTemplate().id == RegionHaiQua.ID_CAY_VANG)
				idTemplate = 781;
			else if(getMonsterTemplate().id == RegionHaiQua.ID_CAY_CAM)
				idTemplate = 779;
			else if(getMonsterTemplate().id == RegionHaiQua.ID_CAY_TIM)
				idTemplate = 780;
			if(idTemplate!=-1){
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
				it.x = x;
				it.y = y;
				it.belong = p.userID;
				it.setQuantity(1);
				if (map.addItemDrop(it,actor)) {
//					actor.sendMessage(Char.writeActorPos((Char) actor, it));
//					actor.sendToNearPlayer(Char.writeActorPos((Char) actor, it));
					actor.addItemAutoGet(it);
					actor.sendMessage(MessageCreator.createServerNotifyWhite("Nhận được 1 "+it.getName()));
				}
				Database.instance.saveOrtherLog("", p.charname, "hai duoc "+it.getName(), "haiqua");
			}
			if(EventNoel2019.isEventNoel()){
				int pc=10;
				if(Map.r.nextInt(100)<pc&& !map.isMapTu()){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.HOA_TUYET));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
				}
			}
			if(Map.onoffbanghoi){
				if(r.nextInt(100) < 5){
					if(p.getClan()!=null){
						Short[] manhbanhdo = {ItemTemplate.MANH_BAN_DO_1,ItemTemplate.MANH_BAN_DO_2,ItemTemplate.MANH_BAN_DO_3,ItemTemplate.MANH_BAN_DO_4};
						Item it1 = new Item(Map.All_ITEM_TEMPLATE.get(manhbanhdo[r.nextInt(manhbanhdo.length)]));
						it1.x = x + Map.r.nextInt(10);
						it1.y = y + Map.r.nextInt(10);
						if (map.addItemDrop(it1,actor)) {
//							actor.sendMessage(Char.writeActorPos(p, it1));
//							actor.sendToNearPlayer(Char.writeActorPos(p, it1));
							actor.addItemAutoGet(it1);
						}
					}
				}
				if(r.nextInt(100) < 10){
					if(p.getClan() != null){
						Short[] nglBang = {ItemTemplate.THIEN_TINH_KHOANG,ItemTemplate.VINH_CUU_THACH,ItemTemplate.HUYEN_THIEC,ItemTemplate.LONG_THACH};
						Item it1 = new Item(Map.All_ITEM_TEMPLATE.get(nglBang[r.nextInt(nglBang.length)]));
						it1.x = x + Map.r.nextInt(10);
						it1.y = y + Map.r.nextInt(10);
						if (map.addItemDrop(it1,actor)) {
//							actor.sendMessage(Char.writeActorPos(p, it1));
//							actor.sendToNearPlayer(Char.writeActorPos(p, it1));
							actor.addItemAutoGet(it1);
						}
					}
				}				
			}
			if(EventNguuLangChucNu.isEventNguuLangChucNu()){
				/*if(Map.r.nextInt(100)<1){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MANH_BI_KIP_8X_2));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#",khoa.getName()).replace("$","hoạt động hái quả")));
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc "+khoa.getName()+" tu hai qua","getmanh2");
				}*/
				if(EventNguuLangChucNu.isTimeHaiQua()){
					Item khoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.KHOA_VAN_NANG));
					khoa.x = x + Map.r.nextInt(10);
					khoa.y = y + Map.r.nextInt(10);
					khoa.belong = p.userID;
					if (map.addItemDrop(khoa,actor)) {
						actor.addItemAutoGet(khoa);
					}
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.RECIEVE_GIFT_FROM.replace("@",actor.getName()).replace("#","Khóa Vạn Năng").replace("$","hoạt động hái quả")));
					Database.instance.saveOrtherLog("", actor.getName(), "nhan duoc chia khoa van nang tu hai qua","getkhoavn");
				}
			}
			EventWorldCup.dropToken(p, EventWorldCup.HAI_QUA);
			if(p.getClan()!=null)
				p.getClan().addPointCongHien(5);
			p.doAddPointHoatDong(getPointHoatDong(p));
			Database.instance.updatePointChar(p.charDBID, "pointhoatdong",p.point_hoat_dong);
			p.checkFinishQuestAnMay(QuestTemplate.TYPE_THAM_GIA_HAI_QUA, 0, 0, 1);
			p.checkFinishQuestForOtherClanMember(QuestTemplate.TYPE_THAM_GIA_HAI_QUA, 0, 0, 1);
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
	public int getPointHoatDong(Char p) {
		return 150;
	}
}
