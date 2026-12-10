package logNQSH;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class Net {
	public static String getHttp(String urlstr) {
		String text = null;
		try {			
			URL url = new URL(urlstr);			
			InputStream inputstream = url.openStream();
			ByteArrayOutputStream ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = inputstream.read(b);
				if (x == -1)
					break;
				ba.write(b);
			}
			text = new String(ba.toByteArray(), "UTF-8");
		} catch (Exception e) {
		}
		return text;
	}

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
}
