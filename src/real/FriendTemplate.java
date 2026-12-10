package real;

import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

import data.CharInfo;
import data.Database;

public class FriendTemplate {

	public int charDBID;
	public String nameFriend=null;
	public Vector<CharInfo> vallCharInfo =new Vector<CharInfo>();
	public Hashtable<Integer, CharInfo>allCharInfo=new Hashtable<Integer, CharInfo>();
	
//	public Vector<String> allNameCharFriends =new Vector<String>();
//	public Vector<Integer>allCharDBIDFriends = new Vector<Integer>();
	
	public void setInfoFriend(String name, String _charID)
	{
		if(name==null|| _charID==null)
			return;
		if(name.equals("")|| _charID.equals(""))
			return;
		String temName[] = name.split(",");
		String temID[] = _charID.split(",");
		for(int i=0;i< temID.length;i++)
		{
			CharInfo cinfo=Database.instance.getCharInfoCharDBID(Integer.parseInt(temID[i]));
			if(cinfo!=null){
				vallCharInfo.add(cinfo);
				allCharInfo.put(Integer.parseInt(temID[i]),cinfo);
//				allCharDBIDFriends.add(Integer.parseInt(temID[i]));
//				allNameCharFriends.add(temName[i]);
			}
			
		}
	}
	
	public boolean isHaveFriend(int charDBIDFr)
	{
		return allCharInfo.get(charDBIDFr)!=null;//allCharDBIDFriends.contains(charDBIDFr);
	}
	
	public void doAddFriend(int id, String name)
	{
		if(isHaveFriend(id))
		{
			return;
		}
		CharInfo cinfo=Database.instance.getCharInfoCharDBID(id);
		if(cinfo!=null){
			vallCharInfo.add(cinfo);
			allCharInfo.put(id,cinfo);
//			allCharDBIDFriends.add(Integer.parseInt(temID[i]));
//			allNameCharFriends.add(temName[i]);
		}
//		allCharDBIDFriends.add(id);
//		allNameCharFriends.add(name);
	}
	
	public String getListIDFriend()
	{
		String info = "";
		
		for(int i=0;i< vallCharInfo.size();i++){
			info += vallCharInfo.get(i).charDBid+",";
		}
		return (info.length()>0?(info.substring(0, info.length()-1)):info);
	}
	
	public String getListNameFriend()
	{
		String info = "";
		for(int i=0;i< vallCharInfo.size();i++){
			info += vallCharInfo.get(i).name+",";
		}
		/*for(int i=0;i< allNameCharFriends.size();i++){
			info += allNameCharFriends.get(i)+",";
		}*/
		return (info.length()>0?(info.substring(0, info.length()-1)):info);
	}
	
	public boolean isDelFriend(int id, String name)
	{
		/*if(allNameCharFriends.contains(name)&& allCharDBIDFriends.contains(id))
		{
			allNameCharFriends.remove(name);
			allCharDBIDFriends.remove(id);
			return true;
		}*/
		CharInfo c=allCharInfo.remove(id);
		vallCharInfo.remove(c);
		return c!=null;
	}
	/*public int [] getCharDBID()
	{
		if(allCharDBIDFriends.size()<=0)
			return null;
		int tem[] = new int[allCharDBIDFriends.size()];
		for(int i=0; i< tem.length;i++)
		{
			tem[i] = (allCharDBIDFriends.get(i));
		}
		return tem;
	}*/
}
