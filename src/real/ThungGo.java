package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Random;
import java.util.Vector;

import data.Database;
import data.Item;
import data.ItemTemplate;
import data.Text;

public class ThungGo extends Monster {

	public ThungGo() {
		// TODO Auto-generated constructor stub
	}

	public ThungGo(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
		// TODO Auto-generated constructor stub
	}

	public ThungGo(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
		// TODO Auto-generated constructor stub
	}
	@Override
	public int getXpReceive(int hpLost, int lvChar, Char p) {
		return 1;
	}
	@Override
	public void update() {
		if(isDead){
			/*if(System.currentTimeMillis()-bornTime>=0){
				isDead=false;
				setHp(maxhp);
				map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
				map.getRegion(region).speciaRegion=true;
				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite("Rương ma quái đã xuất hiện tại Trúc Lâm Tự"));
			}*/
		}
	}
	@Override
	public boolean isNguoiRom() {
		return true;
	}
	@Override
	public int getTimeReborn() {
		return -1;
	}
	@Override
	public boolean isThungGo() {
		return true;
	}
	public static Random r=null;
	static{
		if(r==null){
			r=new Random();
		}
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			
			Vector<Actor>gift = new Vector<Actor>();
//			allAlert.add(infoAlert);
			try {
				Char p = null;
				if (actor != null)
					p = ((Char) actor);
				if(isDead){
					if (p != null) {
						p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
					}
					return;
				}
				isDead=true;
//				p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
				int pc=r.nextInt(100);
				String info="dap thung: ";
				System.out.println("ty le dap thung: "+pc);
				if(pc<30){// chết
					int hplost=p.getHp();
					p.hp=0;
					p.onDie(this, 0, this);
					info+=" bi chet";
					EffectManager effAtTru = new EffectManager();
					effAtTru.id = EffectManager.EFF_THUNG_GO_NO;
					effAtTru.type = EffectManager.TYPE_STAND;
					effAtTru.idActor = id;
					effAtTru.timeExist=0;
					effAtTru.x = x / 16;
					effAtTru.y = y / 16;
					effAtTru.cat = cat;
					effAtTru.paintTop = 1;
					Message m2 = MessageCreator.createMsgDynamicNewEffect(effAtTru.id, effAtTru.getTimeExist(), effAtTru.type, effAtTru.idActor,
							effAtTru.x, effAtTru.y, effAtTru.cat, effAtTru.paintTop);
					p.sendMessage(m2);
				}else{// nhan dc qua
					
					int index=r.nextInt(3);
					if(index==0){// roi nguyen lieu ngoai trang
						Item it=Map.dropNguyenLieuSetRandom();
						it.quantity=1;
						gift.add(it);
						p.addItemInventory(it);
						info+="nhan dc: "+it.getName()+"_"+it.getInfoSave();
					}else if(index==1){
						Item it=Map.dropNglPPLatHinh(Map.r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
						it.quantity=1;
						it.lock=0;
						gift.add(it);
						p.addItemInventory(it);
						info+="nhan dc: "+it.getName()+"_"+it.getInfoSave();
					}else if(index==2){
						Item it=Map.dropManhAnLatHinh((byte)Map.r.nextInt(5));
						it.quantity=1;
						it.lock=0;
						gift.add(it);
						p.addItemInventory(it);
						info+="nhan dc: "+it.getName()+"_"+it.getInfoSave();
					}
					int random=r.nextInt(100);
					System.out.println("ty le trung trung: "+random);
					if(random<3){// trung heo
						Item it= new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRUNG_HEO_RUNG));
						it.quantity=1;
						it.lock=0;
						gift.add(it);
						p.addItemInventory(it);
						info+="nhan dc: "+it.getName()+"_"+it.getInfoSave();
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" đập thùng gỗ nhận được "+it.getName()));
					}else if(random<13){// trung soi
						Item it= new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRUNG_SOI));
						it.quantity=1;
						it.lock=0;
						gift.add(it);
						p.addItemInventory(it);
						info+="nhan dc: "+it.getName()+"_"+it.getInfoSave();
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" đập thùng gỗ nhận được "+it.getName()));
					}else if(random<28){// trung trung hac
						Item it= new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.TRUNG_TIEN_HAC));
						it.quantity=1;
						it.lock=0;
						gift.add(it);
						p.addItemInventory(it);
						info+="nhan dc: "+it.getName()+"_"+it.getInfoSave();
						Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Chúc mừng "+p.charname+" đập thùng gỗ nhận được "+it.getName()));
					}
					p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà",gift));
					
				}
				Database.instance.saveOrtherLog("", p.charname, info, "dapthung");
				Message m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				map.sendAllPlayerInRegion(m, region);
				String a=Text.CON_LAI_SO_LUONG_THUNG_GO.replace("#", Map.allMonsterThungGo.size()+"")+".";
				if(Map.allMonsterThungGo.size()>0)
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite(a));
				else
					Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite("Thùng gỗ sẽ xuất hiện lại sau 60 phút nữa."));
			} catch (Exception e) {
				e.printStackTrace();
			}
			isDead=true;
			bornTime=System.currentTimeMillis()+60*60000;
			map.getRegion(region).removeMonster(this);
			map.getRegion(region).isthunggo=false;
			Map.removeMonsterThungGo(this);
		}
	}
	public String getInfoReborn(){
		return "";
	}
}
