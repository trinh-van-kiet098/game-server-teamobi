package real;

import util.Util5L;
import data.InfoQuestTemplate;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;

public class NewCharQuest {
	public byte main_sub=0;//0-main 1-sub 2 clan 
	public static byte FINISH=1;
	public static byte WORKING=2;
	public static byte UN_RECEIVE=0;
	public static byte DONE=3;
	public short id_quest=0;// -2 hoan thanh, -1 chua nhan,>-1 nhận
	public short nItem[]=null;// so luong item lay dc
	public int idMonsKill[]=null;// danh sach monster can giet
	public int monsterKilled[]=null;// so luong item lay dc
	public short state_quest=0;// 0 chua lam, 1 hoan thanh, 2 dang lam, 3 da tra nhiem vu
	
	public NewCharQuest(boolean isSub){
		if(isSub)
			id_quest=-1;
	}
	public NewCharQuest(short id,byte main_sub){
		this.main_sub=main_sub;
		id_quest=id;
		InfoQuestTemplate info=getTemplate();
		nItem=new short[info.totalitemget.size()];
		monsterKilled=new int[info.totalMonsKilled.size()];
		idMonsKill=new int[info.monsterKill.size()];
		for(int i=0;i<info.monsterKill.size();i++){
			idMonsKill[i]=info.monsterKill.get(i);
		}
	}
	public String getInfoToList(int level,int charclass){
		String result="";
		InfoQuestTemplate info=getTemplate();
//		System.out.println(main_sub+ " lay thong tin nc: "+info.name);
		if(state_quest==UN_RECEIVE){
			// tra noi dung chua nhan cho nay
			result="Trả nội dung chưa nhận";
		}else if(state_quest==WORKING||state_quest==FINISH){
			if(info.type==QuestTemplate.TYPE_TANG_QUA||info.type==QuestTemplate.TYPE_DI_BO||info.type==QuestTemplate.TYPE_THACH_DAU_TREN_LEVEL_KHAC_PHAI
					||info.type==QuestTemplate.TYPE_KILL_PLAYER||info.type==QuestTemplate.TYPE_GIET_N_QUAI_KHAC_NHAU||
					info.type==QuestTemplate.TYPE_KILL_BOSS){
				String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				for(int i=0;i<monsterKilled.length;i++){
					slquaigiet+=""+monsterKilled[i]+"/"+info.totalMonsKilled.get(i)+",";
				}
				
				if(!slquaigiet.equals("")){
					result+=slquaigiet.substring(0,slquaigiet.length()-1);
				}
			}else
			if(info.type==QuestTemplate.TYPE_TANG_XU){
				String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				for(int i=0;i<monsterKilled.length;i++){
					slquaigiet+=""+monsterKilled[i]+"/"+info.totalMonsKilled.get(i)+",";
				}
				
				if(!slquaigiet.equals("")){
					result+=slquaigiet.substring(0,slquaigiet.length()-1);
				}
			}else
				if(info.type==QuestTemplate.TYPE_QUYEN_GOP_XU){
					String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
					for(int i=0;i<monsterKilled.length;i++){
						slquaigiet+=""+Util5L.getDotNumber(monsterKilled[i])+"/"+Util5L.getDotNumber(info.totalMonsKilled.get(i))+",";
					}
					
					if(!slquaigiet.equals("")){
						result+=slquaigiet.substring(0,slquaigiet.length()-1);
					}
				}else
			if(info.type==QuestTemplate.TYPE_KILL_MONS||info.type==QuestTemplate.TYPE_KILL_MONSTER_LEVEL||info.type==QuestTemplate.TYPE_KILL_MONSTER_UP_LEVEL||info.type==QuestTemplate.TYPE_KILL_MONSTER_LOW_LEVEL||info.type==QuestTemplate.TYPE_KILL_MONSTER_TINH_ANH||info.type==QuestTemplate.TYPE_KILL_MONSTER_THU_LINH){
				String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
//				if(main_sub==10)
//					System.out.println(info.getInfoGiftToList(level));
				for(int i=0;i<monsterKilled.length;i++){
					if(info.type==QuestTemplate.TYPE_KILL_MONS){
						MonsterTemplate mon = Map.monsterTemplates.get((int)info.monsterKill.get(i));
						if(mon!=null)
						{
							String namemons=mon.name;
							namemons+=": "+monsterKilled[i]+"/"+info.totalMonsKilled.get(i);
							slquaigiet+=namemons+",";
						}
					}else{
						slquaigiet+=""+monsterKilled[i]+"/"+info.totalMonsKilled.get(i)+",";
					}
				}
				
				if(!slquaigiet.equals("")){
					result+=slquaigiet.substring(0,slquaigiet.length()-1);
				}
			}else if(info.type==QuestTemplate.TYPE_GET_ITEM||info.type==QuestTemplate.TYPE_GIET_QUAI_CUNG_LEVEL_LAY_ITEM){
				String slitemget=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				for(int i=0;i<nItem.length;i++){
					short idGift=info.itemget.get(i);
//					System.out.println("IDIEM GET: "+idGift);
					ItemTemplate tem =Map.All_ITEM_TEMPLATE.get(idGift);
					if(tem!=null)
					{
						String nameitem=tem.name;
						nameitem+=": "+nItem[i]+"/"+info.totalitemget.get(i);
						slitemget+=nameitem+",";
					}
				}
				if(!slitemget.equals("")){
					result+=slitemget.substring(0,slitemget.length()-1);
				}
			}else if(info.type==QuestTemplate.TYPE_FIND_OTHER){
				String slitemget=info.getInfoGiftToList(level,charclass);
				result=slitemget;
			}
			else if(info.type==QuestTemplate.TYPE_RICH_LEVEL){
				String slquaigiet=info.getInfoGiftToList(level,charclass);
				result=slquaigiet;//"Hãy đi luyện tập đến cấp độ "+info.deltaLv;
			}else if(info.type==QuestTemplate.TYPE_TRANSFORM){
				String slquaigiet=info.getInfoGiftToList(level,charclass);
				result=slquaigiet;//"Hãy đi giao đồ cho ai";// nội dung phần này sẽ nói thọ già nhập trong cái shortcontend để sử dụng, tạm thời để vầy
			}else if(info.type==QuestTemplate.TYPE_TALK){
				String slquaigiet=info.getInfoGiftToList(level,charclass);
				result=slquaigiet;//"Hãy đi nói chuyện với ai đó ";// nội dung phần này sẽ nói thọ già nhập trong cái shortcontend để sử dụng, tạm thời để vầy
			}
			if(info.type==QuestTemplate.TYPE_THACH_DAU){
				String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				slquaigiet+=nItem[0]+"/"+info.totalitemget.get(0);
				result=slquaigiet;//"Hãy đi nói chuyện với ai đó ";// nội dung phần này sẽ nói thọ già nhập trong cái shortcontend để sử dụng, tạm thời để vầy
			}
		}else if(state_quest==DONE){
			String slquaigiet=info.getInfoGiftToList(level,charclass);
			result=NameOptionItem.COLOR_GREEN+Text.NHIEM_VU_DA_HOAN_THANH+"\n"+slquaigiet;
		}
		return result;
	}
	public InfoQuestTemplate getTemplate(){
		if(main_sub==Char.MAIN_QUEST)
			return Map.allMainQuest.get(id_quest);
		if(main_sub==Char.CLAN_QUEST)
			return Map.allClanQuest.get(id_quest);
		if(main_sub==Char.CLASS_QUEST)
			return Map.allClassQuest.get(id_quest);
		if(main_sub==Char.ITEM_QUEST)
			return Map.allItemQuest.get(id_quest);
		if(main_sub==Char.DAILY_QUEST)
			return Map.allDailyQuest.get(id_quest);
		return Map.allSubQuest.get(id_quest);
	}
	public void initQuest(short idQuest,String nITemGet[],String[] nMonsKilled,String finish,String idMonsKill[]){
		id_quest=idQuest;
		nItem=new short[nITemGet.length];
		for(int i=0;i<nITemGet.length;i++){
			try{
				nItem[i]=Short.parseShort(nITemGet[i]);
			}catch (Exception e) {
			}
		}
		monsterKilled=new int[nMonsKilled.length];
		for(int i=0;i<nMonsKilled.length;i++){
			try{
				monsterKilled[i]=Integer.parseInt(nMonsKilled[i]);
			}catch (Exception e) {
			}
		}
		this.idMonsKill=new int[idMonsKill.length];
		for(int i=0;i<idMonsKill.length;i++){
			try{
				this.idMonsKill[i]=Integer.parseInt(idMonsKill[i]);
			}catch (Exception e) {
			}
		}
		try {
			this.state_quest=Byte.parseByte(finish);	
		} catch (Exception e) {
		}
		
	}
	public String getInfoItemGet(){
		String info="";
		if(nItem!=null&&nItem.length>0){
			info=nItem[0]+"";
			for(int i=1;i<nItem.length;i++){
				info+=","+nItem[i];
			}
		}
		return info;
	}
	public String getInfoIdMonsterKill(){
		String info="";
		if(idMonsKill!=null&&idMonsKill.length>0){
			info=idMonsKill[0]+"";
			for(int i=1;i<idMonsKill.length;i++){
				info+=","+idMonsKill[i];
			}
		}
		return info;
	}
	public String getInfoMonsKilled(){
		String info="";
		if(monsterKilled!=null&&monsterKilled.length>0){
			info=monsterKilled[0]+"";
			for(int i=1;i<monsterKilled.length;i++){
				info+=","+monsterKilled[i];
			}
		}
		return info;
	}
	public void desTroy(){
		state_quest=-1;
	}
	public void reset(){
		state_quest=0;
		if(nItem!=null){
			for(int i=0;i<nItem.length;i++){
				nItem[i]=0;
			}
		}
		if(monsterKilled!=null){
			for(int i=0;i<monsterKilled.length;i++){
				monsterKilled[i]=0;
			}
		}
	}
	public void addGift(Char p){
		try {
			getTemplate().addGift(p);
//			if(main_sub==0&&id_quest==7){
//				p.skill[0]=1;
//				p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
//			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public boolean isquesttalk(){
		if(getTemplate()!=null&&getTemplate().type==3)
			return true;
		return false;
	}
	public void addGiftClan(Char p){
//		try {
//			if(p.idClan==-1)// ko co bang thi huy
//				return;
//			InfoQuestTemplate info=getTemplate();
//			NewClan clan=NewClan.getClan(p.idClan);
//			NewClan.addXpClan(clan,info.exp);
//			int pdevote=40+Map.r.nextInt(11);
//			clan.pDevote+=pdevote;
//			p.pointDevoteClan+=pdevote;
//			p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
//			Database.instance.saveOrtherLog("", p.charname, info.name+"_"+info.exp, "qclan");
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
	}
	
	/*public String getInfoToList(){
		  String result="";
		  InfoQuestTemplate info=getTemplate();
		  if(state_quest==UN_RECEIVE){
		   // tra noi dung chua nhan cho nay
		   result="Trả nội dung chưa nhận";
		  }else if(state_quest==WORKING||state_quest==FINISH){
		   if(info.type==QuestTemplate.TYPE_KILL_MONS||info.type==QuestTemplate.TYPE_KILL_MONSTER_LEVEL){
		    String slquaigiet="";
		    for(int i=0;i<monsterKilled.length;i++){
		     String namemons=Map.monsterTemplates.get((int)info.monsterKill.get(i)).name;
		     namemons+=": "+monsterKilled[i]+"/"+info.totalMonsKilled.get(i);
		     slquaigiet+=namemons+",";
		    }
		    result+=slquaigiet.substring(0,slquaigiet.length()-1);
		   }else if(info.type==QuestTemplate.TYPE_GET_ITEM){
		    String slitemget="";
		    for(int i=0;i<nItem.length;i++){
		     String nameitem=Map.All_ITEM_TEMPLATE.get((int)info.idItemgift[i]).name;
		     nameitem+=": "+nItem[i]+"/"+info.totalitemget.get(i);
		     slitemget+=nameitem+",";
		    }
		    result+=slitemget.substring(0,slitemget.length()-1);
		   }else if(info.type==QuestTemplate.TYPE_RICH_LEVEL){
		    result="Hãy đi luyện tập đến cấp độ "+info.deltaLv;
		   }else if(info.type==QuestTemplate.TYPE_TRANSFORM){
		    result="Hãy đi giao đồ cho ai";// nội dung phần này sẽ nói thọ già nhập trong cái shortcontend để sử dụng, tạm thời để vầy
		   }else if(info.type==QuestTemplate.TYPE_TALK){
		    result="Hãy đi nói chuyện với ai đó ";// nội dung phần này sẽ nói thọ già nhập trong cái shortcontend để sử dụng, tạm thời để vầy
		   }
		  }else if(state_quest==DONE){
		   result="Nhiệm vụ đã hoàn thành";
		  }
		  return result;
		 }*/

	public short[] getItemQuest(){
		return null;
	}
	public String getIdItemQuest(){
		return "";
	}
	public void initQuest(short idQuest,String nITemGet[],String[] nMonsKilled,String finish,String idMonsKill[],String idItemQuest[]){
	}
}
