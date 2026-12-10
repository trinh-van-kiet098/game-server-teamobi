package real;

import util.Util5L;
import data.Data_Map_Luyen_Cong;
import data.InfoQuestTemplate;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;

public class QuestAnMay extends NewCharQuest {

	public short[] idItemQuest;
	
	public QuestAnMay(boolean isSub){
		super(isSub);
	}
	public QuestAnMay(short id,byte mainsub,int level,short[] idItem){
		super(id, mainsub);
		InfoQuestTemplate info=getTemplate();
		if(info.type == QuestTemplate.TYPE_KILL_MONS)
			for(int i=0;i<info.monsterKill.size();i++){
				idMonsKill[i]=Data_Map_Luyen_Cong.MonsterId[level/10][level%10];
			}
		idItemQuest = idItem;
	}
	@Override
	public String getInfoToList(int level,int charclass){
		String result="";
		InfoQuestTemplate info=getTemplate();
//		System.out.println(main_sub+ " lay thong tin nc: "+info.name);
		if(state_quest==UN_RECEIVE){
			// tra noi dung chua nhan cho nay
			result="Trả nội dung chưa nhận";
		}else if(state_quest==WORKING||state_quest==FINISH){
			if(info.type==QuestTemplate.TYPE_THAM_GIA_VUOT_AI||info.type==QuestTemplate.TYPE_TRAIN_NHS||info.type==QuestTemplate.TYPE_THAM_GIA_HAI_QUA
					||info.type==QuestTemplate.TYPE_DAU_LOI_DAI||info.type==QuestTemplate.TYPE_DANH_CT|| info.type==QuestTemplate.TYPE_HOAN_THANH_NV_LIEN_TUC ||
					info.type==QuestTemplate.TYPE_THAM_GIA_HD_BANG||info.type==QuestTemplate.TYPE_GIET_NGUOI_STC||info.type==QuestTemplate.TYPE_CUONG_HOA_5_SAO||
					info.type==QuestTemplate.TYPE_CUONG_HOA_BY_LUONG||info.type==QuestTemplate.TYPE_MO_RUONG||info.type==QuestTemplate.TYPE_KILL_DAU_TRUONG_TD||
					info.type==QuestTemplate.TYPE_BAN_HANG||info.type==QuestTemplate.TYPE_THU_VAN_MAY){
				String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				for(int i=0;i<monsterKilled.length;i++){
					slquaigiet+=""+monsterKilled[i]+"/"+info.totalMonsKilled.get(i)+",";
				}
				
				if(!slquaigiet.equals("")){
					result+=slquaigiet.substring(0,slquaigiet.length()-1);
				}
			}else
				if(info.type==QuestTemplate.TYPE_DIEM_HOAT_DONG  || info.type==QuestTemplate.TYPE_DUNG_XU){
					String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
					for(int i=0;i<monsterKilled.length;i++){
						slquaigiet+=""+Util5L.getDotNumber(monsterKilled[i])+"/"+Util5L.getDotNumber(info.totalMonsKilled.get(i))+",";
					}
					
					if(!slquaigiet.equals("")){
						result+=slquaigiet.substring(0,slquaigiet.length()-1);
					}
			}else
			if(info.type==QuestTemplate.TYPE_KILL_MONS){
				String slquaigiet=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				for(int i=0;i<monsterKilled.length;i++){
					if(info.type==QuestTemplate.TYPE_KILL_MONS){
						MonsterTemplate mon = Map.monsterTemplates.get((int)idMonsKill[i]);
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
			}else if(info.type==QuestTemplate.TYPE_GET_ITEM){
				String slitemget=info.getInfoGiftToList(level,charclass)+"\n5Thực hiện:\n - ";
				for(int i=0;i<nItem.length;i++){
					ItemTemplate tem =Map.All_ITEM_TEMPLATE.get(idItemQuest[i]);
					if(tem!=null)
					{
						String nameitem=tem.name;
						nameitem+=": "+nItem[i]+"/"+info.totalMonsKilled.get(i);
						slitemget+=nameitem+",";
					}
				}
				if(!slitemget.equals("")){
					result+=slitemget.substring(0,slitemget.length()-1);
				}
			}else if(info.type==QuestTemplate.TYPE_TRANSFORM){
				String slquaigiet=info.getInfoGiftToList(level,charclass);
				result=slquaigiet;
			}
		}else if(state_quest==DONE){
			String slquaigiet=info.getInfoGiftToList(level,charclass);
			result=NameOptionItem.COLOR_GREEN+Text.NHIEM_VU_DA_HOAN_THANH+"\n"+slquaigiet;
		}
		return result;
	}
	@Override
	public InfoQuestTemplate getTemplate(){
		return Map.allAnMayQuest.get(id_quest);
	}
	@Override
	public void initQuest(short idQuest, String[] nITemGet,
			String[] nMonsKilled, String finish, String[] idMonsKill, String[] idQuestItem) {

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
		this.idItemQuest = new short[idQuestItem.length];
		for(int i=0;i<idQuestItem.length;i++){
			try{
				this.idItemQuest[i]=Short.parseShort(idQuestItem[i]);
			}catch (Exception e) {
			}
		}
	}
	@Override
	public short[] getItemQuest() {
		return idItemQuest;
	}
	@Override
		public String getIdItemQuest() {
			String info="";
			if(idItemQuest!=null&&idItemQuest.length>0){
				info=idItemQuest[0]+"";
				for(int i=1;i<idItemQuest.length;i++){
					info+=","+idItemQuest[i];
				}
			}
			return info;
		}
}
