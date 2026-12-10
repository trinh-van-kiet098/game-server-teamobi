package data;

import java.util.Vector;

import real.Actor;
import real.Char;
import real.EventTet;
import real.LevelDetail;
import real.Map;
import real.MessageCreator;
import real.NpcInfo;
import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;

public class InfoQuestTemplate {
	
	public short id=0,lv=1,deltaLv=0;
	public byte type=0;// 0 -  giet quai, 1 giao do, 2 lay item,3 nói chuyen voi npc
	public byte main_sub=0,monphai=5;// 0-main 1-sub 2-clan
	public short[] idNpcRcv={0},idNpcRes={0};
	public String name="";
	public String content="";
	public String resContent="";
	public String shortContent="";
	public String infofinish="";
	public String infoGift="";
	public String nameQuestBatBuoc="";
	public short pAvtive=0,skillUnlock=-1;
	public int exp=0;
	public int gold=0;
	public short idNvChinhXong=0/*dung cho kt dc nhan nv phu hay ko*/,idNvMonPhaixong=0/*danh cho kt dc nhan nv chinh hay ko*/;
	public short typeItemRanDom[];
	public short colorItemRanDom[];
//	public Hashtable<Short,Short>monsterKill=new Hashtable<Short, Short>();
	public Vector<Integer>monsterKill=new Vector<Integer>();
//	public Hashtable<Short,Short>totalMonsKilled=new Hashtable<Short, Short>();
	public Vector<Integer>totalMonsKilled=new Vector<Integer>();
//	public Hashtable<Short,Short>itemget=new Hashtable<Short, Short>();
	public Vector<Short>itemget=new Vector<Short>();
	public Vector<Short>totalitemget=new Vector<Short>();
//	public Hashtable<Short,Short>totalitemget=new Hashtable<Short,Short>();
	public short/* potiongift[],*/idItemgift[],slItemgift[]/*,npotiongift[]*/;// qua tang
	public short mapNhan=0,mapLam=0,mapTra=0;
	public short diem_cong_hien=0;
	public InfoQuestTemplate() {
	}
	public String getinfoHelpFinishQuest(){
		if(type==QuestTemplate.TYPE_TRANSFORM)
			return shortContent;
		return infofinish;
	}
	public static int percentExp[]={0,25,25,20,20,15,15,10,10,10,10,5,5,5,5,5};// nhan cho he so 100
	public static long getExpByLevel(int level){
		return (LevelDetail.expRequire[level]*percentExp[level/10])/10000;
	}
	public String getInfoGiftToList(int level,int charclass){
//		System.out.println(name+" > "+infoGift);
		String data[]=Char.split(infoGift, "|");
		String info=NameOptionItem.COLOR_YELLOW+""+data[0]+"\n - "+data[1];
		for(int i=2;i<data.length;i+=2){
			try {
				info+="\n"+NameOptionItem.COLOR_YELLOW+""+data[i]+"\n - "+data[i+1];
			} catch (Exception e) {
				System.out.println(infoGift+" ID NHIEM VU: "+name+" >> "+id);
				e.printStackTrace();
			}
		}
		if(info.indexOf("#exp")>-1&&(main_sub==4||main_sub==5)){// nhiem vu hang ngay - nv the gioi
			info=info.replace("#", getExpByLevel(level)+"");
		}
		if(info.indexOf("^")>-1&&main_sub==2){// nhiem vu bang
			info=info.replace("^", RequestNPCInfoHandler.getNameNpc(idNpcRcv[charclass])+"");
		}
		if(info.indexOf("@")>-1&&main_sub==2){// nhiem vu bang
			info=info.replace("@", RequestNPCInfoHandler.getNameNpc(idNpcRes[charclass])+"");
		}
		return info;
	}
	public String getNameQuestBatBuoc(){
		if(nameQuestBatBuoc!=null&&!nameQuestBatBuoc.equals(""))
			return "(ht nv môn phái: "+nameQuestBatBuoc+")";
		return "";
	}
	public int getNpcReceive(int charclass){
		if(idNpcRcv.length>1)
		return idNpcRcv[charclass];
		return idNpcRcv[0];
				
	}
	public int getNpcRespone(int charclass){
		if(idNpcRes.length>1)
		return idNpcRes[charclass];
		return idNpcRes[0];
	}
	public void setNpcReceive(String info){
		String data[]=Char.split(info, ",");
		idNpcRcv=new short[data.length];
		for(int i=0;i<data.length;i++){
			idNpcRcv[i]=Short.parseShort(data[i]);
		}
	}
	public void setNpcRespone(String info){
		String data[]=Char.split(info, ",");
		idNpcRes=new short[data.length];
		for(int i=0;i<data.length;i++){
			idNpcRes[i]=Short.parseShort(data[i]);
		}
	}
	public void addGift(Char p){
		try {
			long exp=this.exp;
			if(main_sub==4 || main_sub==5){
				exp=getExpByLevel(p.lvDetail.lv);
				p.doAddPointHoatDong(100);
			}
			if(main_sub == 0)
				exp*=5;
			if(id==QuestTemplate.NHIEM_VU_GIOI_THIEU)
				exp = 0;
			if(exp>0)
				Map.addXPForCharNoItem(p, exp,false);
			if(main_sub == 5){
				if(id!=QuestTemplate.NHIEM_VU_GIOI_THIEU)
					p.addPointQuest();
			}
			if(EventTet.isEventTet()&& main_sub != QuestTemplate.ITEM_QUEST){
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.VONG_KIM_CO));
				it.lock = 1;
				p.addItemInventory(it);
				Database.instance.saveOrtherLog("", p.charname, "hoan nhanh nv "+id+" nhan vong kim co", "addvongkc");
			}
			String info=Text.NHAN_DUOC;
			if(gold>0){
				info+=" "+gold+" "+Text.XU[TeamServer.language]+",";
				p.addXu(gold);
				p.sendMessage(MessageCreator.createCharUpdateMoneyMessage(p));
			}
			if(p.idClan>-1&&diem_cong_hien>0){	
				p.point_cong_hien+=diem_cong_hien;
				info+=" "+diem_cong_hien+" "+Text.DIEM_CONG_HIEN+",";
				CharInfo c=TopInfo.ALL_CHAR.get(p.charDBID);
				c.cong_hien_clan+=diem_cong_hien;
			}
//			String dataLog="";
			if(idItemgift[0]<32000){
				for(int i=0;i<idItemgift.length;i++){
					Item it=null;
					short idGift = idItemgift[i];
					if(idItemgift[i]==-5){//8h x3 exp
						p.addX3ExpByTime(12*60);
						idGift = 184;
						p.isHoTroTanThu = true;
//						p.sendMessage(MessageCreator.createServerAlertMessage("Bạn đã nhận hỗ trợ tân thủ.Kinh nghiệm nhận được khi đánh quái sẽ tăng thêm", ""));
						p.sendMessage(MessageCreator.createMsgTimeCountdown("",0,-1, Char.ID_HO_TRO_TAN_THU,0,405));
					}else
					if(idItemgift[i]==-4){
						it = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100)<50?ItemTemplate.RUONG_DONG:(Map.r.nextInt(100)<40?ItemTemplate.RUONG_VANG:ItemTemplate.RUONG_BAC)));
						idGift = it.idTemplate;
					}else
					if(idItemgift[i]==-3){
						it = Map.dropManhAnRanDom(0, Map.r.nextInt(100)<40?Item.COLOR_ORANGE:Item.COLOR_VIOLET);
						it.setQuantity(2);
						idGift = it.idTemplate;
					}
					else
						it=new Item(Map.All_ITEM_TEMPLATE.get(idItemgift[i]));
					if(it!=null){
						if(it.isBuaBaoHo()||it.isBuaMayMan()&&it.getIdTemplate()==ItemTemplate.BUA_MAY_MAN_10)
							it.lock=1;
						if(it.isLuong()){
//						info+=" "+slItemgift[i]+" "+Text.LUONG[TeamServer.language]+",";
							String infoLog ="Luong khoa truoc khi nhan "+p.getLuongLock();
							p.addLuongLock(slItemgift[i]);
							infoLog+="Luong khoa sau khi nhan "+p.getLuongLock();
							Database.instance.saveOrtherLog("", p.charname, infoLog, "quanv");
						}else
							if(!it.isItemGoup()){
								short indexItem = p.getIndexInInventory();
								if(indexItem==-1)
								{
									p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
									return;
								}
								it.id = indexItem;
								it.doCreateDateItem();
								it.createOptionItem();
								if(id==2&&main_sub==0){
									// nhiem vu dc tang cay kiem
									it.id = (short) Char.POS_WEAPON;
									p.allItem[Char.PLACE_WEARING][Char.POS_WEAPON] = it;
									p.doSetInfoIdPart();
									p.sendMessage(MessageCreator.createCharWearingMessage(p));
									p.sendCharInfo2Near();
								}else{
//							p.allItem[Char.PLACE_INVENTORY][indexItem] = it;
									p.doAddItemToInvenory(it);
								}
								
							}else {
								p.doBuyPotionMaterial(idGift, slItemgift[i],it.lock);
							}		
					}
					if(idGift != 184)
						info+=" "+slItemgift[i]+" "+Map.All_ITEM_TEMPLATE.get(idGift).name+",";
					else info+=" hỗ trợ tân thủ và 12h x3 exp";
				}
			}
			
			if(typeItemRanDom[0]<32000){// tao item random theo mau 
				for(int i=0;i<typeItemRanDom.length;i++){
					short indexItem = p.getIndexInInventory();
					if(indexItem==-1)
					{
						p.sendMessage(MessageCreator.createServerNotifyWhite(Text.FULL_INVEN));
						return;
					}
					Item it=Map.dropItem(p.lvDetail.lv, colorItemRanDom[i], p.classID,typeItemRanDom[i]);
					if(it!=null){
						it.colorName=(byte)colorItemRanDom[i];
						it.id = indexItem;
						if(Map.r.nextInt(100)<1)
							it.level+=5;
						it.doCreateDateItem();
						it.createOptionItem();
//						p.allItem[Char.PLACE_INVENTORY][indexItem] = it;
						p.doAddItemToInvenory(it);
//						System.out.println("ADD ITEM VAO HANH TRANG");
						info+=" "+it.getName()+",";
						Database.instance.saveOrtherLog("", p.charname, it.getName()+" > "+it.getInfoSave(), "quanv");
					}
				}
			}
			if(!info.equals(Text.NHAN_DUOC)){
				p.sendMessage(MessageCreator.createServerNotifyWhite(info.substring(0,info.length()-1)));
				p.sendMessage(MessageCreator.createCharInventoryMessage(p,"addGift infoquesttemplate"));
			}
			if(id!=QuestTemplate.NHIEM_VU_GIOI_THIEU){
				p.nQuest++;
				p.checkFinishQuestAnMay(QuestTemplate.TYPE_HOAN_THANH_NV_LIEN_TUC, 0, 0, 0);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public int []getMonsterKill(){
		int mons[]=new int[monsterKill.size()];
		for(int i=0;i<mons.length;i++){
			mons[i]=monsterKill.get(i);
		}
		return mons;
	}
	public int []getTotalMonsterKill(){
		int mons[]=new int[totalMonsKilled.size()];
		for(int i=0;i<mons.length;i++){
			mons[i]=totalMonsKilled.get(i);
		}
		return mons;
	}
	public short []getItemGet(){
		short mons[]=new short[itemget.size()];
		for(int i=0;i<mons.length;i++){
			mons[i]=itemget.get(i);
		}
		return mons;
	}
	public short []getTotalItemGet(){
		short mons[]=new short[totalitemget.size()];
		for(int i=0;i<mons.length;i++){
			mons[i]=totalitemget.get(i);
		}
		return mons;
	}
}
