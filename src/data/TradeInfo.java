package data;

import java.util.Vector;

import real.Actor;
import real.Char;


public class TradeInfo {
	public Actor itemTrade=null;
	public int money=0,soluong=1;
	public int idTrade;
	public static int ID_TRADE;
	public long timeTrade;// sau 2p ko confirm sẽ huỷ, item dang giao dich se ko dc vut or tang cho bat ky ai
	public String nameGive="";
	public Vector<String>tempName=new Vector<String>();
	public long timeConfirm;
	public TradeInfo(Char p){
		
	}
	public TradeInfo() {
		idTrade=getIDTrade();
		timeTrade=System.currentTimeMillis()+60000;
	}
	public synchronized static int getIDTrade(){
		return (ID_TRADE++)%2000000000;
	}
	public boolean isTimeOut(){
		return System.currentTimeMillis()-timeTrade>=0;
	}
	public boolean isExpired(){
		return System.currentTimeMillis() - timeConfirm >= 0;
	}

}
