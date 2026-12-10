package data;

import java.util.Hashtable;
import java.util.Vector;

import real.Char;
import util.Util5L;


public class TopInfo {
	public static Hashtable<Integer, CharInfo>ALL_CHAR=new Hashtable<Integer, CharInfo>();
	public static Vector<CharInfo>V_ALL_CHAR=new Vector<CharInfo>();
	public static Vector<CharInfo>V_CHAR_RANK_SERVER=new Vector<CharInfo>();
	public static Hashtable<String,CharInfo>H_CHAR_RANK_SERVER=new Hashtable<String, CharInfo>();
//	public static Vector<CharInfo>V_CHAR_RANK_SERVER=new Vector<CharInfo>();
//	public static Vector<CharInfo>V_CHAR_RANK_SERVER_BRONZE=new Vector<CharInfo>();
//	public static Vector<CharInfo>V_CHAR_RANK_SERVER_SILVER=new Vector<CharInfo>();
//	public static Vector<CharInfo>V_CHAR_RANK_SERVER_GOLD=new Vector<CharInfo>();
	public TopInfo() {
	}
	/*public static void putChar(CharInfo p){
		ALL_CHAR.put(p.charDBid,p);
	}*/
	
	public static void putChar(Char p){
		if(ALL_CHAR.get(p.charDBID)!=null){
			ALL_CHAR.get(p.charDBID).updateInfo(p);
		}else{
			ALL_CHAR.put(p.charDBID,p.createCharInfo());
		}
	}
	public static void switchRank(int rank1,int rank2,int idRank){
		V_CHAR_RANK_SERVER.get(rank1).setRank(CharInfo.TYPE_RANK_SERVER, rank2);
		V_CHAR_RANK_SERVER.get(rank2).setRank(CharInfo.TYPE_RANK_SERVER, rank1);
		Util5L.swapAll(V_CHAR_RANK_SERVER, rank1, rank2, CharInfo.TYPE_RANK_SERVER);
		Database.instance.addCharLeoRank(V_CHAR_RANK_SERVER.get(rank1), CharInfo.TYPE_RANK_SERVER);
		Database.instance.addCharLeoRank(V_CHAR_RANK_SERVER.get(rank2), CharInfo.TYPE_RANK_SERVER);
	}
	public static Vector<CharInfo>getListTop(int type,int idRank,Char p, int start_pos){
		Vector<CharInfo>list=new Vector<CharInfo>();
		boolean meInTop=false;
//			
		if(type==CharInfo.TYPE_RANK_SERVER){
			list=Database.instance.getTopLeoRank();
			CharInfo c=ALL_CHAR.get(p.charDBID);
			for(int i=0;i<list.size();i++){
				if(list.get(i).name.equals(p.charname))
					meInTop=true;
			}
			if(list.size()>0&&!meInTop&&c!=null){
				list.add(c);
			}
			
		}else if(type==-1){
				CharInfo c=ALL_CHAR.get(p.charDBID);
				if(c!=null){
					int pos=c.pointLeoRank;
					if(start_pos>-1)
						pos=start_pos;
					if(pos==-1){// chua dc xep hang
						pos=V_CHAR_RANK_SERVER.size();
					}else if(pos<10){
						pos=0;
					}else {
						pos=pos-10;
					}
//					System.out.println(c.rankLeo+" "+pos+" LAY THONG TIN DANH SACH THI DAU: "+p.charname+" > "+c);
					for(int i=pos;i<pos+10;i++){
						try {
							list.add(V_CHAR_RANK_SERVER.get(i));
							if(V_CHAR_RANK_SERVER.get(i).name.equals(p.charname))
								meInTop=true;
							if(list.size()==10)
								break;
						} catch (Exception e) {
							e.printStackTrace();
						}
					}	
					if(list.size()>0&&!meInTop){
						list.add(c);
					}
				}
			}
		/*else if(type==-1){// danh sach thi dau tai mon phai
			CharInfo c=ALL_CHAR.get(p.charDBID);
			if(c!=null){
				int pos=c.rankLeo;
//				System.out.println("VI TRI THI DAU: "+p.charname+" >> "+c.rankMonPhai);
				if(pos==-1){// chua dc xep hang
					pos=V_CHAR_RANK_MON_PHAI.get(idClass).size();
				}else if(pos<10){
					pos=0;
				}else {
					pos=pos-10;
				}
				for(int i=pos;i<pos+10;i++){
					try {
						list.add(V_CHAR_RANK_MON_PHAI.get(idClass).get(i));
						if(V_CHAR_RANK_MON_PHAI.get(idClass).get(i).name.equals(p.charname))
							meInTop=true;
						if(list.size()==10)
							break;
					} catch (Exception e) {
					}
				}	
				if(list.size()>0&&!meInTop){
					list.add(c);
				}
			}
		}*/
		return list;
	}

}
