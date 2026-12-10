package io;

import java.util.Vector;


public class SessionManager {
    
	public static SessionManager instance = new SessionManager();
	
    public Vector<Session> sessionList = new Vector<Session>();
//	public ArrayList<Session> sessionList = new ArrayList<Session>();
    
	private SessionManager() {

    }
	
	public int size() {
		return sessionList.size();
	}
    
    public Session get(int index) {
    	try {
    		return sessionList.get(index);
    	}
    	catch (IndexOutOfBoundsException ex) {
    		return null;
    	}
    }
    
    public void add(Session s) {
    	sessionList.add(s);
    }
    
    public void remove(Session s) {
    	if(!sessionList.remove(s)){
//    		System.out.println("KHONG REMOVE D SESSION");
    	}
//    	s=null;
    }
    public void removeSession(Session s){
//    	sessionList.remove(s);
    	int size=sessionList.size();
    	for(int i=0;i<size;i++){
    		try {
    			if(sessionList.get(i).userID==s.userID){
    				sessionList.remove(i);
    				return;
    			}
			} catch (Exception e) {
				// TODO: handle exception
			}
    		
    	}
    }
}
