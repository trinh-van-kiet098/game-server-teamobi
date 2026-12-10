package io;

import java.io.IOException;
import java.net.Socket;
import java.util.Hashtable;
import java.util.concurrent.LinkedBlockingQueue;

import real.cmd.LoginHandler;


public class LogInController implements ISessionHandler{
	
	private static final byte CHECK_LOGIN = 1;
	private Hashtable<Long, Session> htLoginSessionList = new Hashtable<Long, Session>();
	protected LinkedBlockingQueue<Message> m_msgSendQueue = new LinkedBlockingQueue<Message>();
	protected LinkedBlockingQueue<Message> m_msgReceiveQueue = new LinkedBlockingQueue<Message>();
	private static long SESSION_ID = 1;
	private Session m_sLogInSession = null;
	
	
	public static LogInController Instance = new LogInController();

	private synchronized long GetSessionID()
	{
		return SESSION_ID++;
	}
	public boolean OnMessageLogInComming(Session s, String uname,
			String pwd, int idchar, byte region, short vsImageClient,
			byte imgVersion, Object object) {
		Message m = new Message(CHECK_LOGIN);
		long sSessionID = GetSessionID();
		s.lgData = new io.LogInData();
		s.lgData.username = uname;
		s.lgData.UserID = -19;
		try{
			m.dos.writeLong(sSessionID);
			m.dos.writeUTF(uname);
			m.dos.writeUTF(pwd);
			m.dos.writeByte(19);
			if(m_msgSendQueue.size() > 50)
			{
				System.out.println("LOG IN QUEUE FULLLLLLLLLLLLL !!!!!!!!!!!!!");
//				AvatarController.hnd.OnLoginFailCuzServerBusy(s);
				LoginHandler.onLoginFail(s);
				return false;
			}
			m_msgSendQueue.add(m);
			htLoginSessionList.put(sSessionID, s);
			return true;
		}
		catch (Exception e) {
			e.printStackTrace();
			return false;
		}		
	}
	public boolean OnMessageLogInComming(Session s , String sUserName, String sPassword,int chardbid,int region,int vsImg/*DataInputStream dis*/,int imageversion,String acountauto,int gameID)
	{
		Message m = new Message(CHECK_LOGIN);
		long sSessionID = GetSessionID();
		s.lgData = new io.LogInData();
		s.lgData.username = sUserName;
		s.lgData.UserID = -19;
		s.lgData.charDbid=chardbid;
		s.lgData.region=region;
//		s.lgData.dis=dis;
		s.lgData.vsImageClient=(short)vsImg;
		s.lgData.imageversion=imageversion;
		s.lgData.usernameAuto=acountauto;
		try{
			m.dos.writeLong(sSessionID);
			m.dos.writeUTF(sUserName);
			m.dos.writeUTF(sPassword);
			m.dos.writeByte(gameID);
			if(m_msgSendQueue.size() > 50)
			{
				System.out.println("LOG IN QUEUE FULLLLLLLLLLLLL !!!!!!!!!!!!!");
//				AvatarController.hnd.OnLoginFailCuzServerBusy(s);
				return false;
			}
			m_msgSendQueue.add(m);
			htLoginSessionList.put(sSessionID, s);
			return true;
		}
		catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public boolean OnMessageLogInComming(Session s , String sUserName, String sPassword)
	{
		Message m = new Message(CHECK_LOGIN);
		long sSessionID = GetSessionID();
		s.lgData = new io.LogInData();
		s.lgData.username = sUserName;
		s.lgData.UserID = -19;
		try{
			m.dos.writeLong(sSessionID);
			m.dos.writeUTF(sUserName);
			m.dos.writeUTF(sPassword);
			m.dos.writeByte(19);
			if(m_msgSendQueue.size() > 50)
			{
				System.out.println("LOG IN QUEUE FULLLLLLLLLLLLL !!!!!!!!!!!!!");
//				AvatarController.hnd.OnLoginFailCuzServerBusy(s);
				LoginHandler.onLoginFail(s);
				return false;
			}
			m_msgSendQueue.add(m);
			htLoginSessionList.put(sSessionID, s);
			return true;
		}
		catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public void OnMessageLogInResponse(long sSessionID , int iUserID , boolean bIsVinaphone,byte bRegion)
	{
		Session s = htLoginSessionList.get(sSessionID);
		htLoginSessionList.remove(sSessionID);
		if(s!= null)
		{
			s.lgData.UserID = iUserID;
			s.lgData.bVinaFone = bIsVinaphone;
			s.lgData.bRegion = bRegion;
			LoginHandler.onLoginOK(s);
			synchronized (s.LOCK) {
				try{
					s.LOCK.notify();
					}
					catch (Exception e) {
						e.printStackTrace();
					}
			}
		}
	}
	public void run()
	{
		SendMessage();
		ReceiveMessage();
	}
	
	private void ReceiveMessage()
	{
		new Thread(new Runnable() {
			
			@Override
			public void run() {
				while(true)
				{
					try{					
						Message m = m_msgReceiveQueue.take();
						long sessionId = m.dis.readLong();
						int iUID = m.dis.readInt();
						boolean bIsVinaPhone = m.dis.readBoolean();
						byte bRegion = m.dis.readByte();// game id, neu ko dung game id thi ko dc choi
						
						OnMessageLogInResponse(sessionId, iUID, bIsVinaPhone,bRegion);
					}
					catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		}).start();
	}
	private void SendMessage()
	{
		System.out.println("RUN LOG IN SEND MESSAGE .....");
		new Thread(new Runnable() {
			
			@Override
			public void run() {
				// TODO Auto-generated method stub
				
				while(true)
				{
					try{
						if(m_sLogInSession == null || !m_sLogInSession.isConnected())
						{
							try{
								Socket s = new Socket("27.0.14.75",8022);
								//Socket s = new Socket("27.0.14.75",8055);
								System.out.println("CONNECTED TO SERVER LOGIN");
								m_sLogInSession = new Session(s,LogInController.Instance,true);
								m_sLogInSession.start();
							}
							catch (Exception e) {
								System.err.println("CONNECT TO SERVER LOG IN FAIL !!!!!!!!");
//								Util.delay(1000);
								Thread.sleep(1000);
								continue;
							}
						}
						Message m = m_msgSendQueue.take();
						m_sLogInSession.sendMessageLogin(m);
					}
					catch (Exception e) {
						e.printStackTrace();
					}
				}
				
			}
		}).start();
	}
	@Override
	public void onDisconnected(Session conn) {
		System.out.println(" LOG IN SERVER DISCONNECTED !!!!!!!!! ALARM ALARM ALARM ALARM ALARM !!!!!!!!!!!!!!!");
	}
	@Override
	public void processMessage(Session conn, Message message)
			throws IOException {
		m_msgReceiveQueue.add(message);
	}

	@Override
	public void onDisconnectedFromLocalPlace(Session conn) {
	}
	@Override
	public boolean isHandlerLogin() {
		return true;
	}
	
}
