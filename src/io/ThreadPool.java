package io;

import java.util.Vector;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPool {
	public static ThreadPool instant = new ThreadPool();
	public ExecutorService executor = Executors.newFixedThreadPool(150);
	public Vector<Runnable> workList = new Vector<Runnable>();
	public long time = System.currentTimeMillis();

	public ThreadPool() {
		// TODO Auto-generated constructor stub
		new Thread(new Runnable() {
			@Override
			public void run() {
				int count = 0;
				while (true) {
					try {
						while (workList.size() > 0) {
							count++;
							if (count % 200 == 0) {
								System.out
										.println("===>Thread Snap===Works Remain="
												+ workList.size()
												+ "===200 works in "
												+ (System.currentTimeMillis() - time)
												+ " ms");
								time = System.currentTimeMillis();
								if (count > 1000) {
									count = 0;
								}
								Thread.sleep(100);
							}
							try {
								executor.execute(workList.remove(0));
								// System.out.println("===>Thead pool run work="
								// + workList.size());
							} catch (Exception e) {
								// TODO: handle exception
							}
						}
						try {
							Thread.sleep(100);
						} catch (Exception e) {
							// TODO: handle exception
						}
					} catch (Exception e) {
						// TODO: handle exception
					}
				}
			}
		}).start();
	}
}
