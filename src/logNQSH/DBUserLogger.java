package logNQSH;

import java.util.concurrent.LinkedBlockingQueue;

public class DBUserLogger implements Runnable {
	public static DBUserLogger instance = new DBUserLogger();
	public LinkedBlockingQueue<String> userLogQueue = new LinkedBlockingQueue<String>();
	public void run() {
		Thread.currentThread().setName("DBUserLogger");
		while (true) {
			try {
				if (userLogQueue.size() > 100) {
					// System.out.println("Out of size user log queue");
					userLogQueue.clear();
				}
				String url = userLogQueue.take();
				if (Net.getHttpAsync(url) == -1) {
					// System.out.println("Log user login fail");
				}
			} catch (Exception e) {
//				Logger.logError(e);
				userLogQueue = new LinkedBlockingQueue<String>();
			}
		}
	}

}
