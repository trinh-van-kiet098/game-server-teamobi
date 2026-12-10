package data;

import java.util.Hashtable;
import java.util.Vector;

import real.AdminHandler;
import real.Char;
import real.MessageCreator;
import server.TeamServer;

public class Logdata {
	public static Vector<String>query=new Vector<String>();
	public static Vector<Char>allCharsave=new Vector<Char>();
	//static long timeLog=System.currentTimeMillis();
	public static Hashtable<String, Integer>topRich=new Hashtable<String, Integer>();
	public static Hashtable<String, Integer>topLv=new Hashtable<String, Integer>();
	public Logdata() {
		new Thread(){
			@Override
			public void run() {
				Thread.currentThread().setName("LOG DATA");
				while(TeamServer.running&&!AdminHandler.isStopServer){
//					int tongsolog=query.size();
					while(query.size()>0){
						try {
							Vector<String>data=new Vector<String>();
							data.add(query.remove(0));
							Database.instance.saveAllLog(data);
							Thread.sleep(1);
						} catch (Exception e) {
							// TODO: handle exception
						}
					}
					try {// 3 phut save 1 lần
						Thread.sleep(500);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		}.start();
		new Thread(){
			public void run() {
				while(TeamServer.running&&!AdminHandler.isStopServer){
					if(allAlert.size()>0){
						InfoAlertAllPlayer info=allAlert.remove(0);
						if(info.map!=null){
							for(int i=0;i<info.map.ALL_REGION.size();i++){
								info.map.sendAllPlayerInRegion(MessageCreator.createMsgChat(info.id, info.info, info.cat), i);
							}
						}
					}
					try {
						Thread.sleep(1000);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			};
		}.start();
		
		new Thread(){
			@Override
			public void run() {
				Thread.currentThread().setName("save auto char");
				while(TeamServer.running&&!AdminHandler.isStopServer){
					try {
						while(allCharsave.size()>0){
							Database.instance.saveChar(allCharsave.remove(0), false);
							if(AdminHandler.isStopServer)
								break;
						}
					} catch (Exception e) {
					}
					try {
						Thread.sleep(500);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				
			} 
			
		}.start();
	}
	public static Vector<InfoAlertAllPlayer>allAlert=new Vector<InfoAlertAllPlayer>();
	public static byte idAdv=0,idAdv2=0;
}
