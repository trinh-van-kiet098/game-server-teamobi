package data;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import real.AdminHandler;
import real.Char;
import real.CharManager;
import real.MessageCreator;
import real.RealController;
import server.TeamServer;

public class NapTien {
	// public static NapTien instance;
	public NapTien() {
		// instance=this;
		runNapTienThread();
	}

	private void runNapTienThread() {
		new Thread(new Runnable() {
			public void run() {
				System.out.println("Naptien Thread run on port "
						+ TeamServer.portNapTien);
				Thread.currentThread().setName("Naptien");
				ServerSocket sock = null;
				try {
					// sock = new ServerSocket(19153);// tien la
					sock = new ServerSocket(TeamServer.portNapTien);// trang an
				} catch (IOException e1) {
					System.out.println("ERROR BIND naptienThread");
					e1.printStackTrace();
				}
				while (TeamServer.running) {
					Socket clientSocket = null;
					DataInputStream dis = null;
					try {
						clientSocket = sock.accept();
						String ip = clientSocket.getRemoteSocketAddress()
								.toString();
						if (true) {
							dis = new DataInputStream(clientSocket
									.getInputStream());
							byte data[] = new byte[1024];
							int i;
							for (i = 0; i < 1024; i++) {
								data[i] = dis.readByte();
								if (data[i] == 13)
									break;
							}
							String s = new String(data, 0, i);
//							System.out.println("NOI DUNG NAPTIEN|"+s+"|"+s.length());
							if (s.startsWith("!")) // means wanna kick this
							// player
							{
								s = s.substring(1);
								// BoardPlayer p =
								// messageHandler.playerManager.getByUserName
								// (s);
								Char p = CharManager.instance.getCharByCharName(s);
								if(p==null){
									p = CharManager.instance.getCharByCharNameOut(s);
								}
								if (p != null) {
									// messageHandler.sendErrorMessage(
									// "Tài khoản của bạn tạm bị khóa trong giây lát để admin giải quyết. Xin đăng nhập sau ít phút nữa"
									// , p.connection);
									p.sendMessage(MessageCreator
													.createServerAlertMessage(
															"Tài khoản của bạn tạm bị khóa trong giây lát để admin giải quyết. Xin đăng nhập sau ít phút nữa",
															""));
									if(p.getSession()!=null){
										p.isAdminLogin=true;
										p.getSession().disconnect(8);
									}
									if(p.isUyThac){
										CharManager.instance.kickPlayerUyThac(p);
									}
								}
							}else if(s.startsWith("*")){
								Database.instance.loadBadWords();
							}else if(s.startsWith("@setinfo")){// gui thong tin 
								Database.instance.getInfoAdmin();
//								((AdminHandler)RealController.getHandler()).adminRequest(s.substring(1,s.length()), false);
							}else if(s.startsWith("@shutdown")){
								// tat server
								((AdminHandler)RealController.getHandler()).adminRequest(s, true);
							}else {
								Char p = CharManager.instance
										.getCharByCharName(s);
								if (p != null) {
									MoneyInfo dMoney = checkNapTien(p.charname);
									String xu = "xu";
									if (dMoney.xu > 0) {
										p.addXu(dMoney.xu);
										String text = "Bạn vừa nạp "
												+ dMoney.xu + " " + xu
												+ " cho nhân vật " + s;
										
//										Message m = new Message(
//												Client2ServerCommand.CHAT);
//										m.dos.writeShort(p.id);
//										m.dos.writeUTF(text);
//										p.sendMessage(m);
									}
									if(dMoney.vetangluong>0){
										p.vetangluong+=dMoney.vetangluong;
									}
									if (dMoney.luong > 0) {
//										p.luong += dMoney.luong;
//										p.luongNap+=dMoney.luong;
										p.addLuong(dMoney.luong);
										p.addLuongNap(dMoney.luong);
										try {
											if(Char.isKhuyenMaiLuongKhoa()){
												p.addLuongLock(dMoney.luong/2);
												Database.instance.saveOrtherLog("", p.charname, "nhan lk khi nap "+dMoney.luong+" la "+(dMoney.luong/2), "kmluongkhoa");
											}
										} catch (Exception e) {
										}
										String text = "Bạn vừa nạp "
												+ dMoney.luong
												+ " lượng cho nhân vật " + s;
//										Message m = new Message(
//												Client2ServerCommand.CHAT);
//										m.dos.writeShort(p.id);
//										m.dos.writeUTF(text);
//										p.sendMessage(m);
									}
									if(p.firstNapMoney==0){
										String kq=Database.instance.getFirstNap(p);
										if(!kq.equals("")){
											p.sendMessage(MessageCreator.createServerNotifyWhite(kq));
											p.firstNapMoney=1;
											Database.instance.saveAllLog("", p.getName(), kq, "firstx2");
										}
									}
									Database.instance.saveChar(p, false);
//									Database.instance.updateCharPotion(p);
									p.sendMessage(MessageCreator.createCharInventoryMessage(p,"NAPTIEN"));
								}
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					} finally {
						try {
							clientSocket.close();
						} catch (IOException e) {
						}
						try {
							dis.close();
						} catch (Exception e2) {
							// TODO: handle exception
						}
					}
				}
			}
		}).start();
	}
	
	public synchronized MoneyInfo checkNapTien(String userName) {
		Connection conn = null;
		Statement stmt = null;
		MoneyInfo money = new MoneyInfo();
		String info = "";
		try {
			// conn = Database.connPoolNap.getConnectionNap();
			conn = Database.connPoolNap.getConnection();
			stmt = conn.createStatement();
			String sql = "SELECT * FROM board_naptien WHERE username='"
					+ userName + "'";
			ResultSet rs = stmt.executeQuery(sql);
			if (rs.next()) {
				money.xu = rs.getInt("xu");
				money.luong = rs.getInt("luong");
				money.vetangluong=rs.getInt("ve");
				info = "Get xu: " + money.xu + " | Get luong: " + money.luong+" | get ve: "+money.vetangluong;

				if (money.xu > 0) {// xu
					try {
						//
						sql = "UPDATE board_naptien SET xu=0  WHERE username='"
								+ userName + "'";
						stmt.execute(sql);
					} finally {
						try {
							// stmt2.close();
						} catch (Exception e) {
						}
						try {
							// conn2.close();

						} catch (Exception e) {
							// TODO: handle exception
						}
						// ConnPool.conpool.free(conn2);
					}
				}
				if (money.luong > 0) {// luong
					try {
						sql = "UPDATE board_naptien SET luong=0  WHERE username='"
								+ userName + "'";
						stmt.execute(sql);
					} finally {
						try {
							// stmt2.close();
						} catch (Exception e) {
						}
						try {
							// conn2.close();
						} catch (Exception e) {
							// TODO: handle exception
						}
						// ConnPool.conpool.free(conn2);
					}
				}
				if (money.vetangluong > 0) {// xu
					try {
						//
						sql = "UPDATE board_naptien SET ve=0  WHERE username='"
								+ userName + "'";
						stmt.execute(sql);
					} finally {
						try {
							// stmt2.close();
						} catch (Exception e) {
						}
						try {
							// conn2.close();

						} catch (Exception e) {
							// TODO: handle exception
						}
						// ConnPool.conpool.free(conn2);
					}
				}
				try {
					sql = "insert tob_get_board_nap set charname='" + userName
							+ "',info='" + info + "',dateGet=now()";
					stmt.execute(sql);
				} catch (Exception e) {
					// TODO: handle exception
				} finally {

				}
			}
		} catch (SQLException ex) {
			System.out.println("DBErr: checkNapTien()");
			ex.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e) {
			}
			try {
				// Database.connPoolNap.freeNap(conn);
				Database.connPoolNap.free(conn);
				// conn.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		return money;
		/*Connection conn = null;
		Statement stmt = null;
		MoneyInfo money = new MoneyInfo();
		String info = "";
		try {
			// conn = Database.connPoolNap.getConnectionNap();
			conn = Database.connPoolNap.getConnection();
			stmt = conn.createStatement();
			String sql = "SELECT * FROM board_naptien WHERE username='"
					+ userName + "'";
			ResultSet rs = stmt.executeQuery(sql);
			if (rs.next()) {
				money.xu = rs.getInt("xu");
				money.luong = rs.getInt("luong");
				info = "Get xu: " + money.xu + " | Get luong: " + money.luong;

				if (money.xu > 0) {// xu
					try {
						//
						sql = "UPDATE board_naptien SET xu=0  WHERE username='"
								+ userName + "'";
						stmt.execute(sql);
					} finally {
						try {
							// stmt2.close();
						} catch (Exception e) {
						}
						try {
							// conn2.close();

						} catch (Exception e) {
							// TODO: handle exception
						}
						// ConnPool.conpool.free(conn2);
					}
				}
				if (money.luong > 0) {// luong
					try {
						sql = "UPDATE board_naptien SET luong=0  WHERE username='"
								+ userName + "'";
						stmt.execute(sql);
					} finally {
						try {
							// stmt2.close();
						} catch (Exception e) {
						}
						try {
							// conn2.close();
						} catch (Exception e) {
							// TODO: handle exception
						}
						// ConnPool.conpool.free(conn2);
					}
				}
				try{
//					if(money.xu>0||money.luong>0){
//						Char p = CharManager.instance.getCharByCharName(userName);
//						if(p!=null)
//							Database.checkFirstNap(p, conn,true);
//					}
				}catch (Exception e) {
				}
				try {
					sql = "insert tob_get_board_nap set charname='" + userName
							+ "',info='" + info + "',dateGet=now()";
					stmt.execute(sql);
				} catch (Exception e) {
				} finally {

				}
			}
		} catch (SQLException ex) {
			System.out.println("DBErr: checkNapTien()");
			ex.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e) {
			}
			try {
				// Database.connPoolNap.freeNap(conn);
				Database.connPoolNap.free(conn);
				// conn.close();
			} catch (Exception e) {
			}
		}
		return money;*/
	}
}
