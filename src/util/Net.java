package util;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class Net {
	public static String getHttp(String urlstr) {
		String text = null;
		try {
			URL url = new URL(urlstr);
			// Get an input stream for reading
//			InputStream inputstream = url.openStream();
			HttpURLConnection urlConnection = (HttpURLConnection) url
					.openConnection();
			if (urlConnection.getResponseCode() != HttpURLConnection.HTTP_OK) {
				System.out.println(urlConnection.getResponseCode()+" >>>>>>>");
				return "";
			}else {
				System.out.println("OK");
			}
//			if (urlConnection.getResponseCode() == HttpURLConnection.HTTP_OK) {
				ByteArrayOutputStream ba = new ByteArrayOutputStream();
				InputStream inputstream=urlConnection.getInputStream();
				while (true) {
					byte[] b = new byte[1];
					int x = inputstream.read(b);
					if (x == -1)
						break;
					ba.write(b);
				}
				text = new String(ba.toByteArray(), "UTF-8");
				inputstream.close();
				urlConnection.disconnect();
//			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return text;
	}

	public static String getHttpLogin(String urlstr) {
		String text = null;
		try {
			URL url = new URL(urlstr);
			InputStream inputstream = url.openStream();
			// Get an input stream for reading
			HttpURLConnection urlConnection = (HttpURLConnection) url
					.openConnection();
			if(urlConnection.getResponseCode()==HttpURLConnection.HTTP_OK){
				System.out.println("NHAN DC ROI");
			}
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				ba.write(b);
			}
			text = new String(ba.toByteArray(), "UTF-8");
			text=text.substring(0, text.indexOf("HTTP/1.1"));
			System.out.println(text+" >>NOI DUNG DOC DC");
			inputstream.close();
			ba.close();
			urlConnection.disconnect();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			
		}
		return text;
	}
}
