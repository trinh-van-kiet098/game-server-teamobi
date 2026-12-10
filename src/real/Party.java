package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.PartyHandler;

public class Party {
	public int id,idCharMaster=-1;
//	public Vector<Char> member = new Vector<Char>();// max 5 ng
//	public Vector<Integer>member=new Vector<Integer>();
	public Hashtable<Integer, Char>h_member=new Hashtable<Integer, Char>();
	public Vector<Char>member=new Vector<Char>();
	public Char charMaster;// chủ party
	
	short[][] checkngatu;//Nhung char tham gia map nga tu id-okorno
	public long startdknt;
	public boolean isDelDkNt;
	public Party(int idParty, Char cMaster) {
		this.id = idParty;
		idCharMaster=cMaster.charDBID;
		charMaster = cMaster;
	}
	/**
	 * thêm thành viên vào party
	 * @param p
	 * @return
	 */
	public synchronized boolean addMember(Char p){

		if(p.idParty!=-1)
			return false;
		if(member.size()<5){
			if(h_member.get(p.charDBID)==null){
				CharParty c=new CharParty(p);
				h_member.put(p.charDBID, p);
				member.add(p);	
				return true;
			}
		}
		return false;
	}
	/**
	 * xóa thành viên
	 * @param p
	 * @return
	 * nếu ko còn thành viên nào thì xóa party khỏi game 
	 */
	public synchronized void removeMember(Char p)
	{
		h_member.remove(p.charDBID);
		member.remove(p);
		p.idParty=-1;
		p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
		if(member.size()==1){
			removeAllMember(10);
		}
		p.sendCharInfo2Near();
		for(int i=0;i<member.size();i++){
			Char pp=member.get(i);
			if(pp!=null&&pp.id!=p.id){
				pp.sendMessage(MessageCreator.createCharInfo(p, pp));
				UpdateListParty(pp);
			}
		}
//		UpdateListParty(p);
		/*p.idParty=-1;	
		for(int i=0;i<member.size();i++)
		{
			Char pm = member.get(i);
			if(pm.charname.toLowerCase().equals(p.charname.toLowerCase()))
			{
				member.remove(i);
			}
		}*/

	}
	public synchronized void removeMember(int index)
	{
		try {
			if(isKey(member.get(index)))
				return;
			Char p=member.get(index);
			if(p!=null){
				p.idParty=-1;
//				Char p=member.remove(index);
				p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
				p.sendCharInfo2Near();
			}
			h_member.remove(member.get(index));
			member.remove(p);
			for(int i=0;i<member.size();i++){
				Char pp=(member.get(i));
				if(pp!=null&&pp.id!=p.id){
					pp.sendMessage(MessageCreator.createCharInfo(p, pp));
					UpdateListParty(pp);
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
//		p.idParty=-1;
//		UpdateListParty();
		
		/*p.idParty=-1;	
		for(int i=0;i<member.size();i++)
		{
			Char pm = member.get(i);
			if(pm.charname.toLowerCase().equals(p.charname.toLowerCase()))
			{
				member.remove(i);
			}
		}*/

	}
	public void removeAllMember(int pos){
		try
		{
			Message m = new Message(CMD_SERVER.PARTY);
			try
			{
				m.dos.writeByte(PartyHandler.LIST_PARTY);//type
				m.dos.writeUTF("");
				m.dos.writeByte(0);
			}
			catch (Exception e) {
			}
			
			//session.sendMessage(m);
			for(int i=0;i<member.size();i++)
			{
				try {
					Char pm = (member.get(i));
					if(pm!=null){
						pm.calculateAttrib(false);
						pm.idParty = -1;
						if(pos!=0)
							pm.sendMessage(MessageCreator.createMsgChat(pm.id,"Nhóm đã bị giải tán",Actor.CAT_PLAYER));
						pm.sendMessage(MessageCreator.createMainCharInfoMessage(pm));
						pm.sendCharInfo2Near();
					}
					
				} catch (Exception e) {
				}
			}
			charMaster.idParty=-1;
			charMaster = null;
			h_member.clear();
			member.removeAllElements();
		}
		catch (Exception e) {
		}
		PartyHandler.ALL_PARTY_IN_GAME.remove(id);// huy party cho nay
		
	}
	public boolean isKey(int id){
		
		/*if(p.getName().equals(member.get(0).getName()))
			return true;*/
		if(id==idCharMaster)
			return true;
		return false;
	}
	public boolean isKey(Char p){
		
		/*if(p.getName().equals(member.get(0).getName()))
			return true;*/
		/*if(p.charDBID==idCharMaster)
			return true;
		return false;*/
		return isKey(p.charDBID);
	}
	public void UpdateListParty(Char p) 
	{
	
		Message m = new Message(CMD_SERVER.PARTY);
		try 
		{		
//			synchronized (member) {
				m.dos.writeByte(PartyHandler.LIST_PARTY);//update cho toan party
				Vector<Char>v=new Vector<Char>();
				Vector<Char>vremove=new Vector<Char>();
				for(int i=0;i<member.size();i++)
				{
					Char pp=(member.get(i));
					if(pp!=null){
						v.add(pp);
					}else
						vremove.add(pp);
				}
				for(int i=0;i<vremove.size();i++){
					member.remove(vremove.get(i));
					h_member.remove(vremove.get(i).charDBID);
				}
				
				int size = member.size();
				m.dos.writeUTF(charMaster.getName());
				m.dos.writeByte(size);
				for(int i=0;i<size;i++)
				{
					Char pp=(member.get(i));
					if(pp!=null){
						m.dos.writeUTF(pp.getName());
						m.dos.writeShort(pp.getLevel());
						m.dos.writeUTF(pp.map.nameMap);
						m.dos.writeByte(pp.region);
					}else{
						m.dos.writeUTF(member.get(i).charname);
						m.dos.writeShort(0);
						m.dos.writeUTF("");
						m.dos.writeByte(0);
					}
				}
		
				p.sendMessage(m);
//			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//m.cleanALlData();
		
	}
	public int getPcUpExp(){
		if(member.size()<2)
			return 0;
		if(member.size()<5)
			return member.size()*10;
		int clazz[]={0,0,0,0,0};
		for(int i=0;i<member.size();i++){
			Char p=member.get(i);
			if(p!=null){
				clazz[p.classID]++;
				if(clazz[p.classID]>1){
					return member.size()*10;
				}
			}
		}
		return 80;
	}
	public Vector<Char> getMemArea(Char p){
		Vector<Char> mem = new Vector<Char>();
		for(int i=0;i<this.member.size();i++){
				Char pp =(member.get(i));
				if(pp!=null&&pp.map.mapId == p.map.mapId && pp.region== p.region)
					mem.add(pp);
		}
		return mem;
	}
	
	
	/*public static Message doChatFriend(String name,String info){
		Message msg=new Message(CMD_SERVER.CHAT_FRIEND);
		try {
			msg.dos.writeUTF(Text.PARTY);//
			msg.dos.writeUTF(name + ": "+ info);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return msg;
	}*/

}
