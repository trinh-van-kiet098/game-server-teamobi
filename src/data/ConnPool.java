package data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Vector;

public class ConnPool {
	public String url, user, password;
//	public static ConnPool conpool;
//	public int countConnection=0;

	public ConnPool(String url, String user, String password, int max) {
		this.url = url;
		this.user = user;
		this.password = password;
		this.maxConn = max;
		System.out.println("URL: "+this.url+" | USER: "+this.user+" | PASS: "+this.password);
		initPool();
	}
	public static String driver = "com.mysql.jdbc.Driver";
//	List<Connection> conns = new Vector<Connection>();
//	List<Long> getTime = new Vector<Long>();
	
	List<Connection> connsNap = new Vector<Connection>();
//	List<Long> getTimeNap = new Vector<Long>();
//	ConnPool("jdbc:mysql://" + host + "/" + dbname, user,
//			pwd, Integer.parseInt(maxCo));
	public static Connection newConnectBadwords() throws SQLException{
		try {
			Class.forName(driver);
			return DriverManager.getConnection("jdbc:mysql://localhost/webnew","root","web1!2@3#bew");
		} catch (Exception e) {
		}
		return null;
	}
	
	int timeout = 30000; // 30s;
	int maxConn=1,limit=1;
	
	public  Connection newConnection() throws SQLException {
		try {
			Class.forName(driver);
			Connection conn = DriverManager.getConnection(url, user, password);
			return conn;
		} catch (ClassNotFoundException cnfe) {
			throw new SQLException("Can't find class for driver: " + driver);
		}
	}
	public void initPool(){
		for (int i = 0; i < maxConn; i++) {
			try {
				Connection c = newConnection();
				if (c != null) {
					addConToPool(c);
				}
				
			} catch (Exception e) {
			}
		}
	}
	public volatile LinkedList<Connection> pool = new LinkedList<Connection>();
	
	public void addConToPool(Connection con){
		if (pool.size() < maxConn) {
			if (!pool.contains(con)) {
				synchronized (pool) {
					pool.addLast(con);
					pool.notifyAll();
				}
			} else {
			}
		} else {
			try {
				con.close();
			} catch (SQLException e) {
			}
			con = null;
		}
	}
//	public int moreConnect=30;
	public void closeIdleConnection() {
		int poolSize = pool.size();
		for (int i = 0; i < poolSize; i++) {
			Connection idleCon = null;
			synchronized (pool) {
				idleCon = pool.removeFirst();
				pool.notifyAll();
			}
			try {
				idleCon.close();
				idleCon = null;
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		if(poolSize>maxConn)
			poolSize=maxConn;
		for(int i=0;i<poolSize;i++){
			synchronized (pool) {
				try {
					pool.add(newConnection());
				} catch (Exception e) {
				}
			}
		}
	}
	Object lockConn=new Object();
	public Connection getConFromPool() throws SQLException {
//		while(true){
			try {
				if(pool.size()==0){
					synchronized (lockConn) {
						lockConn.wait(100);
					}
					
				}else{
					Connection con = null;
					try {
						synchronized (pool) {
							con = pool.removeFirst();
						}
						if (con != null && !con.isClosed()){
//							countConnection++;
							return con;
						}
						else{
							Thread.sleep(100);
							return getConnection();
						}
						
					} catch (Exception e) {
					} finally {

					}
				}
			} catch (Exception e) {
			}
//		}
		return newConnection();
	}
	public Connection getConnection() throws SQLException {
		return getConFromPool();
	}

	public void close(Connection conn) {
		try {
			conn.close();
		} catch (SQLException e) {
		}
	}
	public void freeAll(){
		if(true){
			pool.removeAll(pool);
			return;
		}
		for (int i = 0; i < pool.size(); i++) {
			try{
				pool.remove(i).close();
			}catch (Exception e) {
			}
		}
		try {
			pool.removeAll(pool);
//			getTime.removeAll(getTime);
		} catch (Exception e) {
		}
	}
	public void free(Connection conn) {
		if (conn != null) {
			addConToPool(conn);
		}
//		countConnection--;
//		if(countConnection<0)
//			countConnection=0;
	}
}
