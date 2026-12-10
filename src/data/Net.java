package data;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;

public class Net {
	// TeaKey
//	String linkLuong="http://27.0.14.41/account/teakey/napluongteakeyservice.php?username=lamkxkx&cardid=123456789&cardcode=1234123412341234&game=9&userprovider=0";
//	String linkXu="http://27.0.14.41/account/teakey/napluongteakeyservice.php?username=lamkxk&cardid=123456789&cardcode=1234123412341234&game=9&userprovider=0&s=1";
//	http://27.0.14.41/account/vtcmobile/napthevmsservice2.php?cardid=004321000004081&cardcode=763129940207&username=lamtiger&provider=3&moneytype=xu&server=1&agent=3
	public static String url[][]={
		{	
			"http://27.0.14.41/account/teakey/napluongteakeyservice.php?username=",
			"http://27.0.14.41/account/teakey/napxuteakeyservice.php?username=",
			
		},// TeaKey
		{
//			"http://27.0.14.41/account/vtcmobile/napthenqshvtcservice.php?username=",
//			"http://27.0.14.41/account/vtcmobile/napthenqshvtcservice.php?username=",
			"http://27.0.14.41/account/vtcmobile/napthevtcservice2.php?username=",
			"http://27.0.14.41/account/vtcmobile/napthevtcservice2.php?username=",
			
			"http://27.0.14.41/account/vtcmobile/napthevmsservice2.php?username=",
			"http://27.0.14.41/account/vtcmobile/napthevnpservice2.php?username=",
			"http://27.0.14.41/account/vtcmobile/naptheviettelservice2.php?username=",
			
		},// VTC
		{
			"http://27.0.14.41/account/all/napthe.php?username=",
			"http://27.0.14.41/account/all/napthe.php?username=",
//			"http://27.0.14.41/account/naptheservice.php?username=",
//			"http://27.0.14.41/account/naptheservice.php?username=",
		},// VTC ME		
		{
			"http://27.0.14.41/account/vnptepay/napthevinaservice.php?username=",
			"http://27.0.14.41/account/vnptepay/napthevinaservice.php?username=",
		},// VINA
		{
			"http://27.0.14.41/account/all/napthe.php?username=",
			"http://27.0.14.41/account/all/napthe.php?username=",
		},// nap tat ca cac loai the me
	};
	public static String regNewAccountNewServer(String uname,String pass){
		String text = null;
//		System.out.println(urlstr+" LINK NAP MONEY");
		InputStream inputstream=null;
		ByteArrayOutputStream ba=null;
		try {			
//			String urlstr="http://112.213.85.108/knight/regacc.php?uname="+uname+"&pass="+pass+"&username=teamobi&password=28032010";
			String urlstr="http://27.0.14.75/ngulong/regacc.php?uname="+uname+"&pass="+pass+"&username=teamobi&password=28032010";
//			System.out.println("DANG KY TAI KHOAN NET: "+urlstr);
			URL url = new URL(urlstr);			
			inputstream = url.openStream();
			ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				if(b[0]==13)
					break;
				ba.write(b);
				if(ba.toByteArray().length>1024)
					break;
//				System.out.println(b[0]);
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				inputstream.close();
			} catch (Exception e2) {
			}
			try {
				ba.close();
			} catch (Exception e2) {
			}
		}
//		System.out.println("NOI DUNG NHAN DC KHI DANG KY regNewAccountNewServer net: "+text);
		return text;
	}
	public static String getHttpADV(String urlstr) {
		String text = null;
//		System.out.println(urlstr+" LINK NAP MONEY");
		try {			
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			int len=inputstream.available();
			int i=0;
			while (i<len) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
//				if (x == -1)
//					break;
//				if(b[0]==13)
//					break;
				ba.write(b);
//				if(ba.toByteArray().length>1024*10)// hon 10kb
//					break;
				i++;
//				System.out.println(b[0]);
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
		return text;
	}
//	http://27.0.14.41/account/vtcmobile/napthenqshvtcservice.php?cardid=PM0000025043&cardcode=453057435341&username=teamobi&provider=3&moneytype=xu&server=1
	public static String getHttp(String urlstr) {
		String text = null;
//		System.out.println(urlstr+" LINK NAP MONEY");
		try {			
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				if(b[0]==13)
					break;
				ba.write(b);
				if(ba.toByteArray().length>1024)
					break;
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
		}
		return text;
	}
	public static String getHttpKimCuong(String urlstr) {
		String text = null;
//		System.out.println(urlstr+" LINK NAP MONEY");
		try {			
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				if(b[0]==13)
					break;
				ba.write(b);
				if(ba.toByteArray().length>1024)
					break;
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
		}
		return text;
	}
	public static String getHttpPost(String address, String param){
		String text = "";
		try {
//			address="http://123.30.174.212/sms/inappkn/ms/index.php";
//			param="username=lamkxkx&receipt=lklkl&game=6&server=1";
			URL url = new URL(address);
			URLConnection conn = url.openConnection();
		    conn.setDoOutput(true);
		    OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
		    writer.write(param);
		    writer.flush();
		    String line;
		    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
		    while ((line = reader.readLine()) != null) {
		      text+=line;//System.out.println(line);
		    }
		    writer.close();
		    reader.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return text;
	}
	public static void requestLink(String info){
		String link="http://account.vtcmobile.com.vn/UserActivityService/"+info;
		try {
//			System.out.println(link+" >>> lien ket ");
			URL url=new URL(link);
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			inputstream.close();
			ba.close();
		} catch (Exception e) {
		}
	}

//		<<< http://account.vtcmobile.com.vn/UserActivityService/{USERNAME}/{ACTIVITYTYPE}/{MESSAGE}/{CHARACTERNAME}

	public static int getHttpAsync(String urlstr) {
		try {
			HttpURLConnection urlConnection = (HttpURLConnection) new URL(urlstr).openConnection();
			urlConnection.getResponseCode();
			Thread.sleep(100);
			urlConnection.disconnect();
		} catch (Exception e) {
			return -1;
		}
		return 0;
	}


//	public static void main(String[] args) {
//		String data = getHttp("http://127.0.0.1/nap.php");
//		Vector<String> urls = new Vector<String>();
//		String temp = "";
//		for (int i = 0; i < data.length(); i++) {
//			char c = data.charAt(i);
//			if (c == '\n') {
//				temp=temp.substring(0, temp.length()-1);
//				temp=temp.replaceAll(" ", "%20");
//				urls.add(temp);
//				temp = "";
//			} else
//				temp += c;
//		}
//		System.out.println(urls.size());
//		for (int i = 1401; i < urls.size(); i++) {
//			System.out.println(i + " >" + urls.elementAt(i) + "<");
//			System.out.println(getHttp(urls.elementAt(i)));
//		}
//	}
	public static String getUserName(String urlstr) {
		String text = null;
		try {		
			urlstr="http://27.0.14.75/usersv/getusername.php?username=teamobi&password=qwertyasdf&u="+urlstr;
//			System.out.println(urlstr+" >> ");
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				ba.write(b);
				if(ba.toByteArray().length>1024)
					break;
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
		}
		return text;
	}
	/**
	 * lay userid tu username
	 */
	public static String getUserID(String urlstr) {
		String text = null;
		try {		
			urlstr="http://27.0.14.75/usersv/getuserid2.php?username=teamobi&password=qwertyasdf&u="+urlstr;
//			System.out.println(urlstr+" >> ");
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				ba.write(b);
				if(ba.toByteArray().length>1024)
					break;
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
		}
		return text;
	}
	public static String getAgenID(String urlstr) {
		String text = null;
		try {		
			urlstr="http://api.mobiplay.vn/agency/getbyusername/?username="+urlstr;
//			System.out.println(urlstr+" >> ");
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				ba.write(b);
				if(ba.toByteArray().length>1024)
					break;
			}
			text = new String(ba.toByteArray(), "UTF-8");
			inputstream.close();
			ba.close();
		} catch (Exception e) {
			//e.printStackTrace();
		}
//		System.out.println("NOI DUNG TRA VE "+text);
		return text;
	}
}
