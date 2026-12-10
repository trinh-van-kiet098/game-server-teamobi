package data;

import io.Session;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import jxl.Sheet;
import jxl.Workbook;
import real.AdminHandler;
import real.Char;
import real.CharDauTruongTuDo;
import real.CharManager;
import real.CharTop;
import real.Clan;
import real.EffectManager;
import real.EventHalloween;
import real.EventTrungThu;
import real.EventWorldCup;
import real.FriendTemplate;
import real.HairTemplate;
import real.Map;
import real.MonsterTemplate;
import real.MonsterVantieu;
import real.PlayerXoso;
import real.RealController;
import real.Region;
import real.cmd.LoginHandler;
import real.cmd.RequestNPCInfoHandler;
import real.cmd.SkillTemplate;
import server.TeamServer;
import util.Cout;
import util.Util5L;

public class Database {
	// private static final String LINK =
	// "jdbc:mysql://localhost:3306/gameteam?user=root&password=myteam";
	private static String LINK;
	public static Database instance = new Database();
	List<Connection> connections = new Vector<Connection>();
	public static ConnPool connPool;
	public static ConnPool connPoolNap;
	List<Boolean> busy = new Vector<Boolean>();
	public static String dayCreateRace="2013-07-04";
	public static byte basicPoint[][] = {
			//str,dex,mp, hp, lucky
			{ 25, 20, 10, 25, 10 },// kiem
			{ 30, 20, 10, 20, 10 },// dao
			{ 10, 25, 35, 10, 10 },// ps
			{ 20, 30, 10, 20, 10 },// ds
			{ 20, 30, 15, 15, 10 },// cung
	};
	public static Vector<String> agent = null;
	public static Hashtable<String, CCUProvider> allProvider = new Hashtable<String, CCUProvider>();

	// public static Hashtable<Integer, Char>saveChar=new Hashtable<Integer,
	// Char>();
	// public static Vector<Char>sChar=new Vector<Char>();
	public static boolean haveBadWord(String infoCheck) {
		infoCheck = infoCheck.toLowerCase();
		// System.out.println("KIEM TRA "+infoCheck);
		for (int i = 0; i < badWord.size(); i++) {
			String st = badWord.get(i);
			if (infoCheck.indexOf(st) != -1)
				return true;
		}
		return false;
	}
	public boolean isFullConnection(){
		return false;// connPool.countConnection>=connPool.maxConn;
	}
	public static Vector<String> badWord = new Vector<String>();
	public static String tableRace;
	public static byte createRace=0;// cho phep update, 1 tao,2 ko update cung ko tao
	public void updateTimeX2ExpLatHinh(){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="update tob_x2exp set x2explathinh='"+Map.TOTAL_LAT_HINH+","+Char.timeX2ExpServer+"'";
			stmt = conn.createStatement();
			stmt.execute(sql);
		} catch (Exception e) {
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int getBackDiemNoelFromLogin(String charname){
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs=null;
		try {
			try {
					conn=getConnection();
					String sql="SELECT * FROM tob_log_in_out_4_12_2023 where timelog>='2023-12-18 16:35:00' and timelog<='2023-12-18 17:45:41' and charname='"+charname+"' order by timelog";
					stmt = conn.createStatement();
					rs=stmt.executeQuery(sql);
					if(rs.next()){
//						String nc=rs.getString("charname");
						String data=rs.getString("loginout");
//						System.out.println("DATA LOGINOUT "+data);
						String diem="0";
						if(data.indexOf("diemnnoel=")>0){
							String inf[]=Char.split(data, "diemnnoel=");
							diem=Char.split(inf[1], ">")[0].trim();
//							System.out.println("DIEM NOEL NGAY KHI CHAY GAME LA: <<<<"+diem+">>>>");
						}else {
							String inf[]=Char.split(data, "diemnoel=");
							diem=Char.split(inf[1], ">")[0].trim();
//							System.out.println("DIEM NOEL NGAY KHI CHAY GAME LA AAA: <<<<"+diem+">>>>");
						}
						return Integer.parseInt(diem);
					}
			} catch (Exception e) {
				e.printStackTrace();
			}finally{
				try {
					stmt.close();
				} catch (Exception e2) {
				}
				try {
					rs.close();
				} catch (Exception e2) {
				}
				try {
					connPool.free(conn);
				} catch (Exception e2) {
				}
			}
		} catch (Exception e) {
		}
		return 0;
	}
//	public void getbackCharRegLoiDai(){
//		String name[]={"tob_log_all_item_2_8_2019","tob_log_all_item_3_8_2019","tob_log_all_item_4_8_2019"};
//		String name1[]={"tob_log_in_out_2_8_2019","tob_log_in_out_3_8_2019","tob_log_in_out_4_8_2019"};
//		Connection conn = null;
//		 Statement stmt = null;
//		 ResultSet rs=null;
//		try {
//			for(int i=0;i<name.length;i++){
//				conn=getConnection();
//				String sql="SELECT * FROM "+name[i]+" where aclog='regloidai'";
//				stmt = conn.createStatement();
//				rs=stmt.executeQuery(sql);
//				while(rs.next()){
//					String nc=rs.getString("charname");
//					CharInfo c=getChar(p, name)
//					/*int level=player.lvDetail.lv;
//					int index=level/10-3;
//					if(player.nhomThidau>-1)
//						index=player.nhomThidau;
//					if(ALL_CHAR_LOI_DAI.get(index).get(player.charDBID)!=null){
//						if(player.nhomThidau==-1)
//							player.nhomThidau=(byte)index;
//						player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đã đăng ký tham gia rồi thì hãy chăm chỉ tập luyện để có thể giành được chức vô địch làm rạng danh cho môn phái của mình nhé", Actor.CAT_NPC));
//						return;
//					}
//					player.nhomThidau=(byte)index;
//					CharThiDau c=new CharThiDau(player.charname,player.lvDetail.lv,player.charDBID);
//					c.nhom=index;
//					ALL_CHAR_LOI_DAI.get(index).put(player.charDBID, c);
//					player.sendMessage(MessageCreator.createMsgChat(idNpc, "Đăng ký thành công.Hãy chăm chỉ tập luyện để có thể giành được chức vô địch làm rạng danh cho môn phái của mình nhé.", Actor.CAT_NPC));
//					Database.instance.doAddCharThachDau(c,index,true);*/
//				}
//			}
//		} catch (Exception e) {
//		}finally{
//			try {
//				stmt.close();
//			} catch (Exception e2) {
//			}
//			try {
//				rs.close();
//			} catch (Exception e2) {
//			}
//			try {
//				connPool.free(conn);
//			} catch (Exception e2) {
//			}
//		}
//	}
	public void updateTeamWinChienTruong(int team){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="update tob_x2exp set teamwinct="+team;
			stmt = conn.createStatement();
			stmt.execute(sql);
		} catch (Exception e) {
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadTimeX2Server(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		if(agent==null)
		agent=new Vector<String>();
		else agent.removeAll(agent);
		try {
			String sql = "select * from tob_x2exp";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			Char.timex2.removeAllElements();
			Char.timex3.removeAllElements();
			Char.timex50.removeAllElements();
			while (rs.next()) {
				String d=rs.getString("dayopenx2");
				if(d!=null&&!d.equals("")){
					String a[]=Char.split(d, "|");
					for(int i=0;i<a.length;i++){
						Char.timex2.add(a[i]);
//						System.out.println("x2 "+a[i]);
					}
				}
				d=rs.getString("dayopenx3");
				if(d!=null&&!d.equals("")){
					String b[]=Char.split(d, ">");
					String a[]=Char.split(b[0], "|");
					for(int i=0;i<a.length;i++){
						Char.timex3.add(a[i]);
//						System.out.println("x3 "+a[i]);
					}
					Char.Lvx3Exp=Integer.parseInt(b[1]);
				}
				d=rs.getString("dayopenx50");
				if(d!=null&&!d.equals("")){
					String a[]=Char.split(d, "|");
					for(int i=0;i<a.length;i++){
						Char.timex50.add(a[i]);
//						System.out.println("x50 "+a[i]);
					}
				}
				try {
					d=rs.getString("daytopup");
					if(d!=null&&!d.equals("")){
						String a[]=Char.split(d, "|");
						for(int i=0;i<a.length;i++){
							Char.dayTopUp.add(a[i]);
//						System.out.println("x50 "+a[i]);
						}
					}
					
				} catch (Exception e) {
					// TODO: handle exception
				}
				try {
					Map.eventVuotAiHangDong=rs.getString("eventHangDong");
				} catch (Exception e) {
					// TODO: handle exception
				}
				try {
					if(RealController.mapList.size()>0){
						String old=Map.eventDapThung;
						Map.eventDapThung=rs.getString("eventthunggo");
						if(!old.equals(Map.eventDapThung)){
							if(Map.isOpenEventDapThung()){
								System.out.println("");
//								System.out.println("set thoi gian tao thung go");
								Map.timeCreateThungGo=System.currentTimeMillis()+30000;//15*60000;
							}else{
								Map.timeCreateThungGo=0;
							}
						}
					}
				} catch (Exception e) {
				}
				try {
					if(RealController.mapList.size()>0){
						String old=Map.eventRuongMaQuai;
						Map.eventRuongMaQuai=rs.getString("eventRuong");
						if(!old.equals(Map.eventRuongMaQuai)&&!Map.eventRuongMaQuai.equals("")){
							Map m=RealController.mapList.get(34);
							m.doInitMonsterRuongMaQuai();
//							System.out.println("khoi tao ruong ma quai");
						}
					}
				} catch (Exception e) {
//					e.printStackTrace();
					Map.eventRuongMaQuai="";
				}
				try {
					Char.isBaoTriBanHang=(rs.getInt("kmb")==1);
					
				} catch (Exception e) {
					// TODO: handle exception
				}
				RealController.maquee2=rs.getString("infoalert");
				if(RealController.maquee2==null){
					RealController.maquee2="";
					RealController.dayAlertMarquest2=new String[]{""};
				}else{
					String info[]=Char.split(RealController.maquee2, "|");
					RealController.dayAlertMarquest2=new String[info.length-1];
					RealController.maquee2=info[info.length-1];
					for(int i=0;i<info.length-1;i++){
						RealController.dayAlertMarquest2[i]=info[i];
					}
					
				}
				String badword[]=Char.split(rs.getString("badword"), ",");
				if(badword.length>0){
					BadWord.list=badword;
//					System.out.println("TONG SO BADWORD: "+BadWord.list.length);
				}
				Char.onOffThamdinh=rs.getByte("thamdinh");
				if(TeamServer.isServerLocal())
					Char.onOffThamdinh=1;
				try {
					Map.onSMS=(rs.getByte("onoffsms")==1);
				} catch (Exception e) {
				}
				try {
					String info[]=Char.split(rs.getString("infochientruong"), ",");
					String day[]=Char.split(info[0], "|");
					for(int i=0;i<day.length;i++){
						Char.dayFreeChientruong.add(day[i]);
					}
					Char.PRICE_CHIEN_TRUONG_SALE=Integer.parseInt(info[1]);
					Char.PRICE_CHIEN_TRUONG=Integer.parseInt(info[2]);
					
					day=Char.split(info[3], "|");
					for(int i=0;i<day.length;i++){
						Char.dayFreeNguHanhSon.add(day[i]);
					}
					Char.PRICE_NGU_HANH_SON_SALE=Integer.parseInt(info[4]);
					Char.PRICE_NGU_HANH_SON=Integer.parseInt(info[5]);
					
				} catch (Exception e) {
				}
				try {
					if(Map.TOTAL_LAT_HINH==0){
						String info[]=Char.split(rs.getString("x2explathinh"),",");
						Map.TOTAL_LAT_HINH=Integer.parseInt(info[0]);
						Char.timeX2ExpServer=Long.parseLong(info[1]);
					}
				} catch (Exception e) {
				}
				try {
					if(ChienTruongBang.teamWin==-1){
						ChienTruongBang.teamWin=rs.getByte("teamwinct");
					}
				} catch (Exception e) {
				}
				try{
					Map.onpp = rs.getInt("tatphiphong") == 1;
				}catch(Exception e){
				}
				try{
					Char.onOffTime180 = rs.getByte("time180");
				}catch(Exception e){
				}
				try{
					Map.onoffbanghoi = rs.getInt("tatbanghoi") == 1;
				}catch(Exception e){
				}
				try {
					String info[]=Char.split(rs.getString("pcdropitemevent"),",");
					for(int i=0;i<EventWorldCup.pcDropBong.length;i++){
						EventWorldCup.pcDropBong[i]=Integer.parseInt(info[i]);
					}
				} catch (Exception e) {
					// TODO: handle exception
				}
				try {
					Char.isTestTyleRuong=rs.getInt("testtlruong")==1;
				} catch (Exception e) {
				}
				try {
					ItemOption.plusold=rs.getByte("plusold");
				} catch (Exception e) {
				}
				try{
					EventHalloween.setInfoRuongMaQuai(rs.getString("ruonghalloween"));
				}catch(Exception e){
				}
				try {
					DataGame.isUpIos=(rs.getByte("upIos")==1);
				} catch (Exception e) {
				}
			}
		} catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				pre.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	public void updateSttPhiPhong(){

		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="update tob_x2exp set tatphiphong = "+(Map.onpp?1:0);
			stmt = conn.createStatement();
			rs=stmt.executeQuery(sql);
		} catch (Exception e) {
			// TODO: handle exception
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	
	}
	public void updateSttBangHoi(){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="update tob_x2exp set tatbanghoi='"+(Map.onoffbanghoi?1:0)+"'";
			stmt = conn.createStatement();
			stmt.execute(sql);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	
	}
	public void getInfoAdmin(){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="select * from admin_msg";
			stmt = conn.createStatement();
			rs=stmt.executeQuery(sql);
			if(rs.next()){
				((AdminHandler)RealController.getHandler()).adminRequest(rs.getString("msg").toLowerCase(), false);
			}
		} catch (Exception e) {
			// TODO: handle exception
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	public void updateTimeLiveBoss(int id,long time){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "update tob_boss set timelive="+time+", timeUpdate=now() where id="+id;
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				pre.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadTimeBoss() {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_boss";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			while (rs.next()) {
				SpawnBoss.timeLiveBoss[rs.getInt("id")-1]=rs.getLong("timelive");
				if(SpawnBoss.timeLiveBoss[rs.getInt("id")-1]==0){
//					SpawnBoss.timeLiveBoss[rs.getInt("id")-1]=System.currentTimeMillis()+120*60000;
				}
			}
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				pre.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadBadWords() {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		badWord.removeAllElements();
		try {
			String sql = "select * from bad_word";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			while (rs.next()) {
				badWord.add(rs.getString("word").toLowerCase());
			}
		} catch (Exception e) {
			System.out.println("KHONG TIM THAY DATABASE");
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				pre.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
		System.out.println(badWord.size() + " TONG SO LUONG BADWORD");
	}
	public String getFirstNap(Char player){
		String kq="";
		Connection conn = null;
		Statement stm = null;
		ResultSet rs = null;
		try {
//			conn = connPoolNap.newConnectionNap();
			conn = getConnection();
			stm = conn.createStatement();
			String sql = "select * from tob_first_nap where charname='"
					+ player.getName() + "'";
			rs = stm.executeQuery(sql);
			long oldPotion = 0;
			int oldluong = 0;
			try {
//				oldPotion = player.potions[0];
				oldPotion = player.getxu();
				oldluong = player.getLuong();
			} catch (Exception e) {
				// TODO: handle exception
			}
			if (rs.next()) {
				int xu = rs.getInt("xu");
				int luong = rs.getInt("luong");
//				player.potions[0] += xu;
//				player.xu += xu;
				player.addXu(xu);
//				player.luong += luong;
				player.addLuong(luong);
				if(player.firstNapMoney==0){
					player.firstNapMoney=1;
				}
				String info[]={"Chúc mừng bạn nhận được ","You receive more ","Kamu Akan Mendapatkan 2X Top Up ","You receive more "};
				String info1[]={" cho lần nạp đầu tiên"," for the first insert coins"," Di Saat Top Up Pertama Kali"," for the first insert coins"};
				if(xu>0&&luong>0){
					kq=info[Text.LANGUAGE]+xu+" "+Text.XU[Text.LANGUAGE]+" và "+luong+" "+Text.LUONG[Text.LANGUAGE]+info1[Text.LANGUAGE];
				}else if(xu>0){
					kq=info[Text.LANGUAGE]+xu+" "+Text.XU[Text.LANGUAGE]+info1[Text.LANGUAGE];
				}else if(luong>0){
					kq=info[Text.LANGUAGE]+luong+" "+Text.LUONG[Text.LANGUAGE]+info1[Text.LANGUAGE];
				}
				String sqlUpdate = "update tob_first_nap set xu=0,luong=0 where charname='"
					+ player.getName() + "'";
				stm.executeUpdate(sqlUpdate);
				return kq;
			}
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				stm.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return kq;
	}
	public void getBoardNapTien(Char player) {
		Connection conn = null;
		Statement stm = null;
		ResultSet rs = null;
		try {
			// conn = connPoolNap.newConnectionNap();
			conn = connPoolNap.getConnection();
			stm = conn.createStatement();
			String sql = "select * from board_naptien where username='"
					+ player.charname + "'";
			rs = stm.executeQuery(sql);
			String info = "";
			long oldPotion = 0;
			int oldluong = 0;
			try {
				// oldPotion = player.potions[0];
				oldPotion = player.getxu();
				oldluong = player.getLuong();
			} catch (Exception e) {
				// TODO: handle exception
			}
			int vetangluong=0;
			if (rs.next()) {
				int xu = rs.getInt("xu");
				// player.potions[0] += xu;
				player.addXu(xu);
				vetangluong=rs.getInt("ve");
				if (xu > 0)
					info = "SV Get xu: " + xu + " | ";
				int luong = rs.getInt("luong");
//				player.luong += luong;
				player.addLuong(luong);
				player.addLuongNap(luong);
				try {
					if(Char.isKhuyenMaiLuongKhoa()){
						player.addLuongLock(luong/2);
						Database.instance.saveOrtherLog("", player.charname, "sv get nhan lk khi nap "+luong+" la "+(luong/2), "kmluongkhoa");
					}
				} catch (Exception e) {
				}
				if (luong > 0){
					info += "SV Get luong: " + luong;
//					player.luongNap+=luong;
//					player.luongNapVTC+=luong;
				}
				if (vetangluong > 0){
					info += " SV Get ve: " + vetangluong;
//					player.luongNap+=luong;
//					player.luongNapVTC+=luong;
				}
				player.vetangluong+=vetangluong;
				String sqlUpdate = "update board_naptien set xu=0,luong=0,phieuquatang=0,ve=0 where username='"
						+ player.charname + "'";
				stm.executeUpdate(sqlUpdate);
			}
			try {
				
				if (!info.equals("")) {
					// kiem tra xem la lan nap tien dau tien hay ko
//					checkFirstNap(player, conn,false);
					
					sql = "insert tob_get_board_nap set charname='"
							+ player.charname + "',info='"
							+ (info + " X>" + oldPotion + " L>" + oldluong)
							+ "',dateGet=now()";
					stm.execute(sql);
				}

			} catch (Exception e) {
			}
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				stm.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				// conn.close();
				// connPoolNap.freeNap(conn);
				connPoolNap.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}

	public void saveAllChar(Char p) {
		// Char sp=new Char(null);
		// p.coppydate(sp);
		// sp.receiveQuest=p.receiveQuest;
		// if(!saveChar.containsKey(p.charDBID)){
		// p.coppydate(sp);
		// System.out.println(p.charDBID);
		// saveChar.put(p.charDBID, sp);
		// sChar.add(sp);
		// }
	}

	public Char clone(Char copythis) {
		Char retval = new Char(null);
		// try {
		// ByteArrayOutputStream baos = new ByteArrayOutputStream();
		// ObjectOutputStream oos = new ObjectOutputStream(baos);
		// oos.writeObject(copythis);
		// ObjectInputStream ois = new ObjectInputStream(new
		// ByteArrayInputStream(baos.toByteArray()));
		// retval = (Char) ois.readObject();
		// baos.close();
		// oos.close();
		// ois.close();
		// } catch (Exception e) {
		// e.printStackTrace();
		// return null;
		// }
		return retval;
	}

public void doAddNewColumInfoPart(){
		
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			if(Char.getDayTime(0).compareTo("2021-02-04 23:59:59")<=0){
				try {
					String sql = "update tob_x2exp set eventHangDong='2021-03-01'";
					conn = getConnection();
					pre = conn.prepareStatement(sql);
					pre.execute();
							
				} catch (Exception e) {
				}finally{
					try {
						pre.close();
					} catch (Exception e2) {
					}
					try {
						connPool.free(conn);
					} catch (Exception e2) {
					}
				}
			}
			
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	public static void startLoadData() {
//		instance.addMoreMonster();
		instance.doAddNewColumInfoPart();
		
//		instance.getTopHoaDang();
		/*if(instance.checkTableTobQuaHoatDong()){
			instance.getTopQuaHoatDong();
			instance.resetPointHoatDong();
		}
		System.exit(0);*/
		instance.loadAllQuestTemplate(0);
		instance.loadAllQuestTemplate(1);
		instance.loadAllQuestTemplate(2);
		instance.loadAllQuestTemplate(3);

		instance.loadAllQuestTemplate(4);// nhiem vu hang ngay
		
		instance.loadAllQuestTemplate(10);
		
		instance.loadAllQuestTemplate(5);// nhiem vu lao an may
		
		instance.loadAllItemTemplate();
		instance.loadMonsterTemplate(null);
		instance.loadNameAttributeItem();
		instance.getIDAcountAuto();
		instance.getIDNameCharAuto();
		instance.loadSkillTemplate(0);
		instance.loadSkillTemplate(1);
		instance.loadSkillTemplate(2);
		instance.loadSkillTemplate(3);
		instance.loadSkillTemplate(4);
		instance.loadSkillTemplate(5);
		instance.getManhLucBaoThaDenTrungThu();
		instance.loadAllXoso();
		instance.loadAllXosoLow();
//		instance.getListCharBugCuongHoaAn();
//		instance.tichthunglBug2506();
		if(Char.getDayTime(0).compareTo("2026-02-11 17:00:00")<=0){
//			instance.getBi();
			instance.resetTopThaDen();
			instance.resetTopEvent();
		}
		/*instance.getBi();
		try {
			Thread.sleep(10000);
			System.exit(0);
			
		} catch (Exception e) {
		}*/
		
//		instance.getAllKhoaVanNang();
//		System.exit(0);

		instance.loadAllEffectManager();
		
		
		
		
		instance.loadFriendList();
		instance.check();
		
		
		if(!Char.getDayOpen(0).equals("2020-06-01")&&instance.checkTableTobQuaHoatDong()){
			instance.getTopQuaHoatDong();
			instance.resetPointHoatDong();
		}
		if(!Char.getDayOpen(0).equals("2020-06-01")&&instance.checkTableTobQuaLoiDai()){
			for(int i=0;i<7;i++){
				instance.getTopQuaLoiDai(i);
			}
		}
		instance.getAllCharServer();
		// update lai diem hoat dong khi qua ngay moi cho nay

		instance.loadTimeX2Server();
//		instance.getInfoFromExcelFile("");
		allProvider.put("0", new CCUProvider("0"));
//		instance.loadHairTemplate(0);
//		instance.loadHairTemplate(1);
//		instance.loadHairTemplate(2);
//		instance.loadHairTemplate(3);
//		instance.loadHairTemplate(4);
//		instance.loadAllClan();
		RequestNPCInfoHandler.init();
		for(int i=0;i<Map.ALL_CHAR_LOI_DAI.size();i++){
			instance.loadAllCharThiDau(i);
		}
//		instance.loadAllCharThiDau(0);
//		instance.loadAllCharThiDau(1);
//		instance.loadAllCharThiDau(2);
//		instance.loadAllCharThiDau(3);
//		instance.loadAllCharThiDau(4);
//		instance.loadAllCharThiDau(5);
		instance.getTopLevel();
		instance.getTopHoatDong();
		instance.getTopXu();
		instance.loadAllCharSinhTu();
		Clan.sortAll();
		/*Util5L.quickSortAll(TopInfo.V_CHAR_RANK_MON_PHAI.get(0),CharInfo.TYPE_RANK_LEO,0);
		Util5L.quickSortAll(TopInfo.V_CHAR_RANK_MON_PHAI.get(1),CharInfo.TYPE_RANK_LEO,0);
		Util5L.quickSortAll(TopInfo.V_CHAR_RANK_MON_PHAI.get(2),CharInfo.TYPE_RANK_LEO,0);
		Util5L.quickSortAll(TopInfo.V_CHAR_RANK_MON_PHAI.get(3),CharInfo.TYPE_RANK_LEO,0);
		Util5L.quickSortAll(TopInfo.V_CHAR_RANK_MON_PHAI.get(4),CharInfo.TYPE_RANK_LEO,0);*/
//		for(int i=0;i<TopInfo.V_CHAR_RANK_SERVER.size();i++){
		Util5L.quickSortAll(TopInfo.V_CHAR_RANK_SERVER,CharInfo.TYPE_RANK_SERVER,1);
//		}
//		instance.getTopLuong();
//		instance.getTopDanhVong();
	}
	public void resetTopThaDen(){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "delete from tob_tha_den";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void resetTopEvent(){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "delete from tob_top_event";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	private Database() {
	}
	public static void setLink(String host, String dbname, String user,
			String pwd, String maxCo) {
		LINK = "jdbc:mysql://" + host + "/" + dbname + "?user=" + user
				+ "&password=" + pwd;
		connPool = new ConnPool(/*"pool main",*/"jdbc:mysql://" + host + "/" + dbname, user,
				pwd, Integer.parseInt(maxCo)/*, Integer.parseInt(maxCo)+20*/);
	}

	public static void setLinkBoardNap(String host, String dbname, String user,
			String pwd, String maxCo) {
		connPoolNap = new ConnPool(/*"pool nap",*/"jdbc:mysql://" + host + "/" + dbname, user,
				pwd, Integer.parseInt(maxCo)/*, Integer.parseInt(maxCo)+20*/);

		// connPoolNap = new ConnPool("jdbc:mysql://" + host + "/" + dbname,
		// Integer.parseInt(maxCo), user, pwd);

	}

	public Connection getConnection() throws SQLException {
		return connPool.getConnection();
	}

	private static SimpleDateFormat dateFormat = new SimpleDateFormat(
			"yyyy/MM/dd hh:mm:ss");

	public void logCCU() {
		Connection conn = null;
		Statement stmt = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			String sql = "INSERT INTO team_cculog(service,logtime,maxccu,minccu,uythac)values(0,NOW(),"
					+ TeamServer.maxCCU + "," + TeamServer.minCCU+","+CharManager.instance.charDbId_OUT.size() + ")";
			stmt.execute(sql);

		} catch (Exception e) {
			System.out.println("LOI UPATE LOG CCU");
			e.printStackTrace();
		} finally {
			try {
				// closeConnection(conn);
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// closeConnection(conn);
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addCharBugDa(String charname,int da[]) {
		Connection conn = null;
		Statement stmt = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			String sql = "INSERT INTO tob_bug_da(charname,da1,da2,da3,dal1,dal2,dal3)values('"+charname+"',"+da[0]+","+da[1]+","+ da[2]+ "," + da[3]+","+da[4]+","+da[5]+ ")";
			stmt.execute(sql);

		} catch (Exception e) {
			System.out.println("LOI UPATE LOG CCU");
			e.printStackTrace();
		} finally {
			try {
				// closeConnection(conn);
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// closeConnection(conn);
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateStateReceiveGiftEventOutGame(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "update tob_qua_loi_dai set qua=1 WHERE charname = ?";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			pre.execute();
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public byte checkAddGiftDuaTopEventGame(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM tob_qua_dua_top WHERE charname = ? and nhan=0";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			rs = pre.executeQuery();
			if (rs.next()) {
//				updateStateReceiveGiftEventOutGame(charname);
				return rs.getByte("hang"); 
			}
		} catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public void updateStateReceiveGiftDuaTop(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "update tob_qua_dua_top set nhan=1,timenhan=now() WHERE charname = ?";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			pre.execute();
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public byte checkAddGiftEventGame(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM tob_qua_loi_dai WHERE charname = ? and qua=0";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			rs = pre.executeQuery();
			if (rs.next()) {
//				updateStateReceiveGiftEventOutGame(charname);
				return rs.getByte("typeQua"); 
			}
		} catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public short getDanhHieuLoiDai(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM tob_qua_loi_dai WHERE charname = ? and typeQua=1";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			rs = pre.executeQuery();
			if (rs.next()) {
				return 277; 
			}
		} catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public void updateStateReceiveGiftTopHoatDong(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "update tob_qua_hoat_dong set qua=1 WHERE charname = ?";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			pre.execute();
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public short[] checkAddGiftTopHoatDong(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM tob_qua_hoat_dong WHERE charname = ? and qua=0";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, charname);
			rs = pre.executeQuery();
			if (rs.next()) {
				return new short[]{rs.getByte("typeQua"),rs.getShort("lv")}; 
			}
		} catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return new short[]{-1,-1}; 
	}
	public String addSlashes(String st) {
		StringBuffer sbuff = new StringBuffer();
		for (int i = 0; i < st.length(); i++) {
			if (st.charAt(i) == '\'')
				sbuff.append("\'");
			else if (st.charAt(i) == '\\')
				sbuff.append("\\\\");
			else
				sbuff.append(st.charAt(i));
		}
		return sbuff.toString();
	}

	/**
	 * dang ky
	 * 
	 * @param uname
	 * @return
	 */
	public synchronized boolean checkUsername(String uname) {
		String text = "-1";
		Socket sc = null;
		InputStream in = null;
		DataOutputStream dos = null;
		ByteArrayOutputStream ba = null;
		try {
			// sc = new Socket("27.0.14.41", 8008);
			sc = new Socket("27.0.14.75", 8008);
			// sc = new Socket("localhost", 8008);
			dos = new DataOutputStream(sc.getOutputStream());
			dos.writeBytes("?u=" + uname + "&p=0" + "&t=1" + "&g=21\r\n");
			dos.flush();
			in = sc.getInputStream();
			ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = in.read(b);
				if (x == -1)
					return true;
				if (b[0] == 13) {
					break;
				}
				ba.write(b);
			}
			text = new String(ba.toByteArray(), "UTF-8");
			try {
				text = text.substring(0, text.indexOf("HTTP/1.1"));
			} catch (Exception e) {
				// TODO: handle exception
			}

		} catch (Exception e) {
		} finally {
			try {
				sc.close();
			} catch (Exception e2) {
			}
			try {
				ba.close();
			} catch (Exception e2) {
			}
			try {
				in.close();
			} catch (Exception e2) {
			}
			try {
				dos.close();
			} catch (Exception e2) {
			}
		}
		sc = null;
		ba = null;
		in = null;
		dos = null;
		return (Integer.parseInt(text) == -1);
	}

	public String getDateReg(int userid) {
		String acount = Net
				.getHttp("http://27.0.14.75/usersv/getusername.php?username=teamobi&password=qwertyasdf&u="
						+ userid);
		return acount;
	}
	public synchronized boolean checkUsernameVTC(String uname) {
		String st = Net
				.getHttp("http://27.0.14.75/vtc/checkuser_vtc.php?uname="
						+ uname);
		try {
			return (Integer.parseInt(st) == 3);
		} catch (Exception e) {
		}
		return false;
	}

	public int[] getUserID(String provider, String uname, String pwd) {
		int userid[] = { -1, 0 };
		String url = "http://27.0.14.75/vtc/login_vtc.php?uname=" + uname
				+ "&pass=" + pwd + "&provider=" + provider;
		String st = Net.getHttp(url);
		String info[] = Char.split(st.trim(), "|");
		userid[0] = Integer.parseInt(info[0]);
		userid[1] = Integer.parseInt(info[1]);
		return userid;
	}

	public int getUserIDTest(String uname, String pass) {
		String text = "-3";
		String url = "http://game.teamobi.com/app/?for=user&do=login&user="
				+ uname + "&password=" + pass + "&code=ueh63jn";
		text = Net.getHttp(url);
		return Integer.parseInt(text);
	}
	public void getIDAcountAuto(){
		Connection conn = null;
		Statement pre = null;;
		ResultSet rs = null;
		try {
			conn=getConnection();
			String sql="select id from tob_user_auto order by id desc limit 1";
			pre=conn.createStatement();
			rs=pre.executeQuery(sql);
			if(rs.next()){
				LoginHandler.NEXT_ID=rs.getInt("id");
				LoginHandler.ID_PLAYER=rs.getInt("id");
			}
		}catch (Exception e) {
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getIDNameCharAuto(){
		Connection conn = null;
		Statement pre = null;;
		ResultSet rs = null;
		try {
			conn=getConnection();
			String sql="select id from tob_char order by id desc limit 1";
			pre=conn.createStatement();
			rs=pre.executeQuery(sql);
			if(rs.next()){
				LoginHandler.ID_PLAYER=rs.getInt("id");
			}
		}catch (Exception e) {
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	/**
	 * login
	 * 
	 * @param uname
	 * @param pwd
	 * @param t
	 * @return
	 */
	public int getUserID(String uname, String pwd, int t) {
		String text = "-3";
		Socket sc = null;
		InputStream in = null;
		DataOutputStream dos = null;
		ByteArrayOutputStream ba = null;
		try {
			sc = new Socket("27.0.14.75", 8008);
			// sc = new Socket("27.0.14.75", 8020);
			// sc = new Socket("localhost", 8008);
			dos = new DataOutputStream(sc.getOutputStream());
			in = sc.getInputStream();
			dos.writeBytes("?u=" + uname + "&p=" + pwd + "&t=" + t
					+ "&g=21\r\n");
			dos.flush();
			ba = new ByteArrayOutputStream();
			while (true) {
				byte[] b = new byte[1];
				int x = in.read(b);
				if (x == -1) {
					return -3;
				}
				if (b[0] == 13) {
					break;
				}
				ba.write(b);

				if (b.length > 1024)
					break;
			}
			text = new String(ba.toByteArray(), "UTF-8");

		} catch (Exception e) {
			// e.printStackTrace();
			System.out.print(" f ");
			// System.out.print("FAIL >> "+uname.toUpperCase());
		} finally {
			try {
				ba.close();
			} catch (Exception e2) {
			}
			try {
				in.close();
			} catch (Exception e2) {
			}
			try {
				dos.close();
			} catch (Exception e2) {
			}
			try {
				sc.close();
			} catch (Exception e2) {
			}
		}
		return Integer.parseInt(text);
	}
	public void addMoreMonster(){
		Connection conn = null;
		Statement stmt = null;
		try {
			conn = getConnection();
			for(int i=0;i<123;i++){
				stmt = conn.createStatement();
				String name="Quái "+i;
				String sql = "insert into tob_monster_template set name='"+name+"',nameE='"+name+"',id="+i;
				stmt.execute(sql);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// try {
			// stmt.close();
			// closeConnection(conn);
			// } catch (SQLException e) {
			// e.printStackTrace();
			// }
			try {
				// closeConnection(conn);
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// closeConnection(conn);
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadMonsterTemplate(Hashtable<Integer,MonsterTemplate> list) {
		MonsterTemplate item;
//		list.removeAll(list);
		Connection conn = null;
		Statement stmt = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			String sql = "SELECT * FROM tob_monster_template order by id;";
			ResultSet rs = stmt.executeQuery(sql);
			while (rs.next()) {
				String name=rs.getString(TeamServer.language==Text.VIETNAM?"name":"nameE");
				byte typemove=rs.getByte("typeMove");
				byte active=rs.getByte("active");
				int atk=rs.getInt("atk");
				int def=rs.getInt("def");
				int maxhp=rs.getInt("maxhp");
				int idskill=rs.getInt("idskill");
				int id=rs.getInt("id");
				int xp=rs.getInt("xp");
				int lv=rs.getInt("lv");
				int idImg=rs.getInt("idImg");
				short idItem = rs.getShort("idItemGet");
				if(lv<30){
					maxhp-=maxhp/3;
				}else {
					maxhp-=maxhp/6;
				}
				
				MonsterTemplate mons=new MonsterTemplate(id,name,typemove,atk,def,maxhp,idskill,active,xp,lv,idImg,idItem);
				mons.typeMons=rs.getByte("typemons");
				mons.idEff=rs.getShort("ideff");
				mons.idShadow=rs.getByte("idshadow");
				mons.setidTemplateChange(rs.getString("idTempChange"));
				mons.setFrameAttack(rs.getString("fattack"));
				Map.monsterTemplates.put(id, mons);
			}
			try {
				rs.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// try {
			// stmt.close();
			// closeConnection(conn);
			// } catch (SQLException e) {
			// e.printStackTrace();
			// }
			try {
				// closeConnection(conn);
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// closeConnection(conn);
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadSkillTemplate(int idclass){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		byte i=0;
		try {
			String sql = "select * from tob_skill_template where typeclass="+idclass+" order by id";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			while (rs.next()) {
				SkillTemplate skill=new SkillTemplate();
				skill.id=i;
				skill.idclass=(byte)idclass;
						
				skill.name=rs.getString("name");
				skill.type=rs.getByte("type");
				skill.idLastEff=rs.getShort("idLastEff");
				skill.range=rs.getShort("range");
				skill.idArrow=rs.getShort("idArrow");
				skill.nloop=rs.getByte("nloop");
				skill.setLevel(rs.getString("lv"));
				skill.setCooldown(rs.getString("cooldown"));
//				skill.coolDown=rs.getShort("tdelay");chanh 
				skill.setMP(rs.getString("mp"));
				skill.setTarget(rs.getString("ntarget"));
				skill.idIcon=rs.getShort("idIcon");
				skill.idHeadMagic=rs.getShort("idHeadMagic");
				skill.idTailMagic=rs.getShort("idTailMagic");
				skill.idSkillCode=rs.getShort("idSkill");
				skill.setIdArrowTool(rs.getString("idArrowTool"));
				skill.idSkillCode=rs.getShort("idSkill");
				skill.setTimeLive(rs.getString("timelive"));
				skill.idEffStartSkill=rs.getShort("idEFfStartSkill");
				skill.idEffBuff=rs.getShort("idBuffEff");
				skill.decript=rs.getString("mota");
				skill.lvskill=rs.getByte("lvskill");
				for(int j=0;j<205;j++){
					try {
						String value=rs.getString("atb"+j);
						if(value!=null&&!value.equals("")&&!value.equals("0")){
							skill.addOption(j, value);
						}
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println(skill.name+" >> "+j);
					}
				}
				skill.setUpTo15SkillAtk();
				SkillTemplate.addSkillTemplate(skill, idclass);
				i++;
			}
			System.err.println("database SO LUONG SKILL: "+idclass+" >> "+i);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(idclass+"_"+i+" LOADNAMEOPTION");
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadNameAttributeItem() {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		
		short i=0;
		try {
			String sql = "select * from tob_name_attribute order by id";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			while (rs.next()) {
				NameOptionItem name=new NameOptionItem(i,rs.getString("name"),rs.getByte("typeOption"),rs.getByte("idcolor"),rs.getString("sname"));
				name.setValueMax(rs.getString("vlmax"));
				name.setValueMin(rs.getString("vlmin"));
				name.setValuePlus(rs.getString("vlPlus"));
				name.setValuePlusPP(rs.getString("vlPlusPP"));
				name.setValuePlusPPPC(rs.getString("vlPluspppc"));
				name.setValuePlusItemPc(rs.getString("vlpluspc"));
				name.heSoMauPlus=rs.getByte("hsPlusMau");
				name.add2Char=rs.getByte("add2char");
				NameOptionItem.ALL_NAME_OPTION_ITEM.add(name);
				name.setValuePlusPet(rs.getInt("vlPlusPet"));
				name.idColor=rs.getByte("idcolor");
				name.idGroup=rs.getByte("idnhom");
				name.setValuePlusPB(rs.getString("vlPlusPB"));
				name.setValueCuongHoaPet(rs.getString("vlPetCuongHoa"));
				name.idActive=rs.getShort("idactive");
				i++;
			}
			System.out.println("SO LUONG OPTION: "+NameOptionItem.ALL_NAME_OPTION_ITEM.size());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(i+" LOADNAMEOPTION");
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadHairTemplate(int idClass) {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs = null;
		
		byte i=0;
		try {
			String sql = "select * from tob_hair_template where idClass="+idClass+" order by id";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			while (rs.next()) {
				/*HairTemplate hair=new HairTemplate();
				if(free!=null&&!free.equals("")){
					hair.setInfoFree(free);
				}
				if(xu!=null&&!xu.equals("")){
					hair.setInfoXu(xu);
				}
				if(luong!=null&&!luong.equals("")){
					hair.setInfoLuong(luong);
				}
				hair.idNpc=rs.getShort("idNpc");*/
				ItemShop hair=new ItemShop();
				hair.priceShop=rs.getInt("luong");
				hair.isItemHair=true;
				hair.initInfoOption(rs.getString("infovalue"));
				if(idClass==0){
					HairTemplate.ALL_HAIR_THIEU_LAM.add(hair);
				}else if(idClass==1){
					HairTemplate.ALL_HAIR_HOA_LONG.add(hair);
				}else if(idClass==2){
					HairTemplate.ALL_HAIR_THUY_LIEN.add(hair);
				}else if(idClass==3){
					HairTemplate.ALL_HAIR_VO_CUC_DAO.add(hair);
				}else if(idClass==4){
					HairTemplate.ALL_HAIR_MC_CHU_COC.add(hair);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(i+" LOADNAMEOPTION");
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
//				conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllEffectManager(){
		Connection conn = null;
		Statement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_effect order by id";
			conn = getConnection();
			pre = conn.createStatement();
			rs = pre.executeQuery(sql);
			while(rs.next()){
				EffectManager ef=new EffectManager();
				ef.id=rs.getShort("id");
				ef.idIcon=rs.getShort("idicon");
				ef.idEff=rs.getShort("ideff");
				EffectManager.ALL_EFFECT_TEMPLATE.put(ef.id, ef);
			}
			Cout.Debug("TỔNG ITEM TEMPLATE LOAD LÊN:  "+ Map.All_ITEM_TEMPLATE.size());
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllItemTemplate(){
		Connection conn = null;
		Statement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_item_template";
			conn = getConnection();
			pre = conn.createStatement();
			rs = pre.executeQuery(sql);
			while(rs.next()){
				ItemTemplate item=new ItemTemplate();
				item.setInfo(rs.getString(TeamServer.language==0?"name":"nameE"), rs.getInt("id"),  rs.getInt("type"),
						 rs.getInt("idpart"),  rs.getInt("level"),  rs.getInt("idicon"),
						 rs.getInt("gender"),  rs.getInt("clazz"),  rs.getInt("price"),  rs.getInt("texpire"),rs.getInt("durable"),
						 rs.getInt("cat"),rs.getString(TeamServer.language==0?"decript":"decriptE"),rs.getInt("canuse")==1,rs.getInt("cantrade")==1
						 ,rs.getInt("cansell")==1,rs.getInt("moneytype"),
						 rs.getInt("idpart_leg"),rs.getString("valueDefault")
				);
				item.setArrayPart(rs.getString("arrayPart"));
				item.idEff=rs.getShort("idEff");
				item.canDrop=rs.getInt("isdrop")==1;
				item.iditemUp=rs.getShort("iditemup");
				item.color=rs.getByte("color");
				item.setDXYPhiPhong(0, rs.getString("dxyppTL"));
				item.setDXYPhiPhong(1, rs.getString("dxyppCB"));
				item.setDXYPhiPhong(2, rs.getString("dxyppTLV"));
				item.setDXYPhiPhong(3, rs.getString("dxyppVCD"));
				item.setDXYPhiPhong(4, rs.getString("dxyppMCC"));
				item.setIdManhLucBao(rs.getString("idManhLucBao"));
				Map.All_ITEM_TEMPLATE.put(item.idTemplate, item);
				if(item.priceShop>0){
					if(item.type==Item.TYPE_AO){
						Map.All_ITEM_ARMOR_SELL.put(item.idTemplate, item);
					}else if(item.isWeapone()&&item.priceShop>0){
						Map.All_ITEM_WEAPON_SELL.put(item.idTemplate,item);
					}else if(item.isItemQuest()){
						Map.All_ITEM_QUEST.put(item.idTemplate,item);
					}
					else 
					{
						Map.All_ITEM_Orther_SELL.put(item.idTemplate,item);
					}
				}
			}
			System.err.println("TONG ITEM TEMPALTE LOAD LEN LA: "+Map.All_ITEM_TEMPLATE.size());
			Cout.Debug("TỔNG ITEM TEMPLATE LOAD LÊN:  "+ Map.All_ITEM_TEMPLATE.size());
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllQuestTemplate(int type){
		Connection conn = null;
		Statement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_quest_template where mainsub="+type+" order by id";
			conn = getConnection();
			pre = conn.createStatement();
			rs = pre.executeQuery(sql);
			short id=0;
			while(rs.next()){
				InfoQuestTemplate info=new InfoQuestTemplate();
				info.id=id;
				info.lv=rs.getShort("lv");
				info.name=rs.getString("name");
				info.nameQuestBatBuoc=rs.getString("nvbatbuoc");
				info.setNpcReceive(rs.getString("npcrcv"));
				info.setNpcRespone(rs.getString("npcres"));
//				info.idNpcRcv=rs.getShort("npcrcv");
//				info.idNpcRes=rs.getShort("npcres");
				if(info.idNpcRcv[0]==32000)
					info.idNpcRcv[0]=-1;
				if(info.idNpcRes[0]==32000)
					info.idNpcRes[0]=-1;
				info.type=rs.getByte("type");
				info.deltaLv=rs.getShort("deltaLv");
				info.content=rs.getString("content");
				
				info.content=info.content.substring(1);
				info.content=info.content.replace(">0", ">");
				info.content=info.content.replace(">1", ">");
				info.content=info.content.replace("<0", ">");
				info.content=info.content.replace("<1", ">");
				info.shortContent=rs.getString("scontent");
				if(!info.shortContent.equals("32000"))
					info.shortContent=info.shortContent.substring(1);
				info.shortContent=info.shortContent.replace(">0", ">");
				info.shortContent=info.shortContent.replace(">1", ">");
				info.shortContent=info.shortContent.replace("<0", ">");
				info.shortContent=info.shortContent.replace("<1", ">");
				
				info.resContent=rs.getString("rescontent");
				if(!info.resContent.equals("32000"))
					info.resContent=info.resContent.substring(1);
				info.resContent=info.resContent.replace(">0", ">");
				info.resContent=info.resContent.replace(">1", ">");
				info.resContent=info.resContent.replace("<0", ">");
				info.resContent=info.resContent.replace("<1", ">");
				
				info.pAvtive=rs.getShort("pactive");
				info.main_sub=rs.getByte("mainsub");
				info.mapNhan=rs.getShort("idmapnhan");
				info.mapLam=rs.getShort("idmaplam");
				info.mapTra=rs.getShort("idmaptra");
				info.monphai=rs.getByte("monphai");
				info.diem_cong_hien=rs.getShort("diemconghien");
				info.idNvChinhXong=rs.getShort("idnvchinhxong");
				info.idNvMonPhaixong=rs.getShort("idnvmonphaixong");
				info.skillUnlock=rs.getShort("skillunlock");
				String content[]=Char.split(rs.getString("idItemget"), ",");
				for(int i=0;i<content.length;i++){
					info.itemget.add(Short.parseShort(content[i]));
				}
				content=Char.split(rs.getString("idMonskill"), ",");
				for(int i=0;i<content.length;i++){
					info.monsterKill.add(Integer.parseInt(content[i]));
				}
				content=Char.split(rs.getString("nitemget"), ",");
				for(int i=0;i<content.length;i++){
					info.totalitemget.add(Short.parseShort(content[i]));
				}
				content=Char.split(rs.getString("nmonskill"), ",");
				for(int i=0;i<content.length;i++){
					info.totalMonsKilled.add(Integer.parseInt(content[i]));
				}
				/*content=Char.split(rs.getString("potiongift"), ",");
				info.potiongift=new short[content.length];
				for(int i=0;i<content.length;i++){
					info.potiongift[i]=Short.parseShort(content[i]);
				}
				content=Char.split(rs.getString("npotion"), ",");
				info.npotiongift=new short[content.length];
				for(int i=0;i<content.length;i++){
					info.npotiongift[i]=Short.parseShort(content[i]);
				}*/
				String infogift=rs.getString("itemgift");
				if(infogift.equals("32000")){
					info.idItemgift=new short[]{32000};
					info.slItemgift=new short[]{0};
				}else{
					content=Char.split(infogift, ",");
					info.idItemgift=new short[content.length];
					info.slItemgift=new short[content.length];
					for(int i=0;i<content.length;i++){
						String sl[]=Char.split(content[i], ":");
						info.idItemgift[i]=Short.parseShort(sl[0]);
						info.slItemgift[i]=Short.parseShort(sl[1]);
					}
				}
				info.gold=rs.getInt("gold");
				info.exp=rs.getInt("exp");
				info.infoGift=rs.getString("infogift")/*.replace("|", "\n")*/;
				info.infofinish=rs.getString("infofinish").replace("|", "\n");
				String giftRandom=rs.getString("giftRandom");
				if(giftRandom.equals("32000")){
					info.typeItemRanDom=new short[]{32000};
					info.colorItemRanDom=new short[]{0};
				}else{
					content=Char.split(giftRandom, ",");
					info.typeItemRanDom=new short[content.length];
					info.colorItemRanDom=new short[content.length];
					for(int i=0;i<content.length;i++){
						String sl[]=Char.split(content[i], ":");
						info.typeItemRanDom[i]=Short.parseShort(sl[0]);
						info.colorItemRanDom[i]=Short.parseShort(sl[1]);
					}
				}
				
				if(type==Char.MAIN_QUEST)
					Map.allMainQuest.put(id, info);
				else if(type==Char.SUB_QUEST)
					Map.allSubQuest.put(id, info);
				else if(type==Char.CLAN_QUEST){
					Map.allClanQuest.put(id, info);
				}
				else if(type==Char.CLASS_QUEST){
					Map.allClassQuest.put(id, info);
				}else if(type==Char.ITEM_QUEST){
					Map.allItemQuest.put(id, info);
				}else if(type==Char.DAILY_QUEST){
					Map.allDailyQuest.put(id, info);
				}else if(type==Char.AN_MAY_QUEST){
					Map.allAnMayQuest.put(id, info);
				}
				id++;
			}
			System.out.println("TONG QUEST: "+type+" >> "+id);
		}catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public static DateFormat timeFormat = new SimpleDateFormat(
			"yyyy-MM-dd HH:mm:ss");
	public String curMonthYear = "";

	public void createTableRace(String tableName){
		String sql=
		"CREATE TABLE  "+tableName+"(charid int(10) unsigned NOT NULL," +
		"charname varchar(45) NOT NULL," +
		"exp bigint(20) unsigned NOT NULL DEFAULT 0," +
		"lastlv int(10) unsigned NOT NULL DEFAULT 1," +
		"idgroup int(10) NOT NULL DEFAULT -1," +
		"lvchar int(10) unsigned NOT NULL,"+
		"infotop varchar(500) NOT NULL DEFAULT '',"+
		"headStyle tinyint(3) unsigned NOT NULL DEFAULT 0,"+
		"rcvGift tinyint(3) unsigned NOT NULL DEFAULT 0,"+
		"PRIMARY KEY (charid)," +
		"KEY Index_2 (idgroup)," +
		"KEY Index_3 (exp)) ENGINE=MyISAM DEFAULT CHARSET=utf8";
		Statement stmt = null;
		Connection conn = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			stmt.executeUpdate(sql);
		} catch (Exception ex) {
			System.out.println("SQL ERROR=" + sql);
			// ex.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e3) {
			}
			connPool.free(conn);
		}
	}
	public void addData2Race(Connection conn,String tableName,String charname,int charid,int groupID,int lvchar,String infotop,byte headStyle){
		Statement stmt = null;
		try {
			String sql="insert into "+tableName+"(charid,charname,idgroup,lvchar,infotop,headStyle) values("+charid+",'"+charname+"',"+groupID+","+lvchar+",'"+infotop+"',"+headStyle+")";
			stmt=conn.createStatement();
			stmt.execute(sql);
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
			}
		}
	}
	public void initDataRace(String tableName,String dayBegin){
		Statement stmt = null;
		Connection conn = null;
		ResultSet rs=null;
		try {
			conn = getConnection();
			String sql="select * from tob_char where lastLog>='"+dayBegin+"' and lastLv>=40 order by lastLv desc";
			stmt = conn.createStatement();
//			System.out.println(sql);
			rs=stmt.executeQuery(sql);
			int count =0;
			int id=0;
			while(rs.next()){
				addData2Race(conn, tableName, rs.getString("charname"), rs.getInt("id"),id,rs.getInt("lastlv"),rs.getString("infotop"),rs.getByte("headStyle"));
				System.out.println(rs.getString("charname")+"_"+rs.getInt("lastlv"));
				
				count++;
				if(count%50==0)
					id++;
			}
			System.out.println("TONG CHAR THAM GIA "+count);
		} catch (Exception ex) {
			 ex.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e3) {
			}
			try {
				rs.close();
			} catch (Exception e3) {
			}
			connPool.free(conn);
		}
	}
	public boolean createTable(String newTable, String oldTable) {
		String sql = "CREATE TABLE " + newTable + " LIKE " + oldTable;
		Statement stmt = null;
		Connection conn = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			stmt.executeUpdate(sql);
			return true;
		} catch (Exception ex) {
			System.out.println("SQL ERROR=" + sql);
			// ex.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e3) {
			}
			connPool.free(conn);
		}
		return false;// ko tao dc
	}

	String tableName[] = {"tob_log_all_item","tob_log_in_out","tob_log_buy_shop"};

	public void check() {
		String now = getWeekMonthYear();
		if (!now.equals(curMonthYear)) {
			curMonthYear = now;
			for (byte i = 0; i < tableName.length; i++) {
				createTable(tableName[i] + curMonthYear, tableName[i]);
			}
		}
	}
	static int DayGetTopLoiDai=1;// tam thoi de vay, qua ngay 16 thi chinh lai ngay 16
	static int DayGetTopThachdau=1;
	static int DayGetTopHoatDong=4;// 4, sau ngay 4/3 la set ngay 18
	static String nameTableTopHoatDong="tob_qua_hoat_dong";
	static String nameTableTopLoiDai="tob_qua_loi_dai";
	public boolean checkTableTobQuaHoatDong(){
		Calendar cl = Calendar.getInstance();
		int w = cl.get(Calendar.DAY_OF_MONTH);
		int m = cl.get(Calendar.MONTH) + 1;
		int year = cl.get(Calendar.YEAR);
		String rs = "_" + w + "" + m + "" + year;
		if(w==15||w==1/*DayGetTopHoatDong*/){
			nameTableTopHoatDong+=rs;
			return createTable("tob_qua_hoat_dong" + rs, "tob_qua_hoat_dong");
		}
		return false;
	}
	public boolean checkTableTobQuaLoiDai(){
		Calendar cl = Calendar.getInstance();
		int w = cl.get(Calendar.DAY_OF_MONTH);
		int m = cl.get(Calendar.MONTH) + 1;
		int year = cl.get(Calendar.YEAR);
		String rs = "_" + w + "" + m + "" + year;
		if(w==DayGetTopLoiDai){
			nameTableTopLoiDai+=rs;
			return createTable("tob_qua_loi_dai" + rs, "tob_qua_loi_dai");
		}
		return false;
	}
	public static String getWeekMonthYear() {
		Calendar cl = Calendar.getInstance();
		int w = cl.get(Calendar.WEEK_OF_MONTH);
		int m = cl.get(Calendar.MONTH) + 1;
		int year = cl.get(Calendar.YEAR);
		String rs = "_" + w + "_" + m + "_" + year;
		return rs;
	}

	public static String getMonthYear() {
		Calendar cl = Calendar.getInstance();
		int m = cl.get(Calendar.MONTH) + 1;
		int year = cl.get(Calendar.YEAR);
		String rs = "" + m + year;
		return rs;
	}
	public void saveAllLog(Vector<String> data) {
		check();
		Connection conn = null;
		Statement stmt = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			while (data.size() > 0) {
				String st = data.remove(0);
				try {
					stmt.execute(st);
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println("LOI SAVE LOG " + st);
					// System.out.print("'");
				}
				// Thread.sleep(100);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	
	public void saveOrtherLog(String table, String charname, String info,
			String action) {
		try {
			String sql = "insert into tob_log_all_item" + curMonthYear
					+ " (charname,info,timelog,aclog) values ('" + charname
					+ "','" + info + "',now(),'" + action + "')";
			Logdata.query.add(sql);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
		}
	}
	public void saveLogSell(String charsell, String charname, String info,
			String action) {
		try {
			String sql = "insert into tob_log_all_item" + curMonthYear
					+ " (charname,charname2,info,timelog,aclog) values ('" + charname
					+ "','"+charsell+"','" + info + "',now(),'" + action + "')";
			Logdata.query.add(sql);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
		}
	}
	
	public void getCharQuest(Char p){
		Connection conn = null;
		Statement stmt = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			String sql = "SELECT * FROM tob_char_quest WHERE id_char=" + p.charDBID;
			ResultSet rs = stmt.executeQuery(sql);
			if (rs.next()) {
				String itemget=rs.getString("itemget");
				String monskilled=rs.getString("monskilled");
				String finish=rs.getString("isfinish");
				String itquest=rs.getString("itemquest");
//				p.initQuest(itemget, monskilled, finish,(byte)0);
				p.itemget=itemget;
				p.monskilled=monskilled;
				p.finish=finish;
				p.itquest=itquest;
			}
			try {
				rs.close();
			} catch (Exception e) {
				// TODO: handle exception
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("KHONG TON TAI CHAR QUEST");
		} finally {
			try {
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// conn.close();
				connPool.free(conn);
			} catch (Exception e) {
			}
		}
	}
	public void updateInfoAcountDangKy(String uname,int userid,int olduserid){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update reg_acount set username='"+uname+"',userid="+userid+" where userid="+olduserid;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateRegisterAcountAuto(int userid,String uname){
		Connection conn = null;
		Statement pre = null;;
		try {
			conn=getConnection();
			String sql="update tob_user_auto set reg=1,unamereg='"+uname+"', tconfirm=now() where id="+(userid-1000000000);
			pre=conn.createStatement();
			pre.execute(sql);
		}catch (Exception e) {
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateNewUserIdForCharAuto(int useridold,int useridnew){
		
		Connection conn = null;
		Statement pre = null;
		try {
			conn=getConnection();
			String sql="update tob_char set userid="+useridnew+" where userid="+useridold;
			pre=conn.createStatement();
			pre.execute(sql);
		}catch (Exception e) {
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	/*public Vector<Item> getChar(Char p, int charId,Vector<Date>lastlog) {
		Vector<Item> pItem = new Vector<Item>();
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		System.out.println("LAY THONG TIN NHAN VAT co ID= "+charId);
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char WHERE id=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, charId);
			rs = pre.executeQuery();//
			if (rs.next()) {
				p.charDBID = charId;
				p.luong = rs.getInt("luong");
				p.charname = rs.getString("charname").toLowerCase();
				p.xu = rs.getLong("gold");
				p.mainxp = rs.getLong("xp");
//				p.dbInfo = rs.getString("pInfo");
				p.charname=rs.getString("charname").toLowerCase();
				p.dbInfo = rs.getString("pInfo");
				//
				p.mapID = rs.getInt("map");
				p.x  =  rs.getInt("x");
				p.y  =  rs.getInt("y");
				p.lastTimeLogout = rs.getLong("lastlog");
				getCharQuest(p);
			} else {
				System.out.println("FAIL"); 
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return pItem;
	}*/
	public boolean updateNameChar(String newName,int charDbid,int gender){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set charname=?,gender=? where id=?";
			pre=conn.prepareStatement(sql);
			pre.setString(1, newName);
			pre.setByte(2, (byte)gender);
			pre.setInt(3, charDbid);
			pre.execute();
			return true;
		} catch (Exception e) {
//			e.printStackTrace();
			return false;
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public void saveCharQuest(int idDBChar,String info) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn=getConnection();
			String sql="update tob_char set quest=? where id=?";
			stmt=conn.prepareStatement(sql);
			stmt.setString(1, info);
			stmt.setInt(2,idDBChar);
			stmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("LOI SAVE QUEST ROI");
		} finally {
			try {
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}

	}
	public void deleteMoneyPhoBan(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
//			String sql ="delete from tob_tra_item where charname='"+p.charname+"'";
			String sql ="update tob_tra_item set luong=0, xu=0 where charname='"+p.charname+"'";
			pre=conn.prepareStatement(sql);
			pre.execute();
		}catch(Exception e){
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}	
	}
	public void deleteItemPhoBan(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
//			String sql ="delete from tob_tra_item where charname='"+p.charname+"'";
			String sql ="update tob_tra_item set allitem='"+""+"' where charname='"+p.charname+"'";
			pre=conn.prepareStatement(sql);
			pre.execute();
		}catch(Exception e){
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}	
	}
	public void getMoneyPhoBan(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs=null;
		try {
			conn = getConnection();
			String sql ="select * from tob_tra_item where charname='"+p.charname+"'";
			pre=conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()){
//				p.luong+=rs.getInt("luong");
				p.addLuong(rs.getInt("luong"));
//				p.xu+=rs.getInt("xu");
				p.addXu(rs.getInt("xu"));
				deleteMoneyPhoBan(p);
				saveOrtherLog("", p.charname, "tra lai tien pb: L="+rs.getInt("luong")+", xu="+rs.getInt("xu")+" , "+p.getxu()+"_"+p.getLuong(), "tienphoban");
			}
		}catch(Exception e){
			
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				rs.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}		
	}
	public String getItemPhoBan(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs=null;
		String st="";
		try {
			conn = getConnection();
			String sql ="select * from tob_tra_item where charname='"+p.charname+"'";
			pre=conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()){
				st=rs.getString("allitem");
//				saveOrtherLog("", p.charname, "tra lai tien pb: L="+rs.getInt("luong")+", xu="+rs.getInt("xu")+" , "+p.xu+"_"+p.luong, "tienphoban");
			}
		}catch(Exception e){
			
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				rs.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}	
		return st;
	}
	public void addInfoTop(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql ="insert into tob_top_game(charname,xu,luong,pKillMonster) values('"+p.charname+"',"+p.getxu()+","+p.getLuong()+","+p.getPointHoatDong(null)+") ON DUPLICATE KEY UPDATE xu="+p.getxu()+" ,luong="+p.getLuong()+" ,pKillMonster="+p.getPointHoatDong(null)+",lv="+p.lvDetail.lv;
			pre=conn.prepareStatement(sql);
			pre.execute();
		}catch(Exception e){
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addMoneyPhoban(String charname,int xu,int luong){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql ="insert into tob_tra_item(charname,xu,luong,allitem) values('"+charname+"',"+xu+","+luong+",'"+""+"' ) ON DUPLICATE KEY UPDATE xu="+xu+" , luong="+luong;
			pre=conn.prepareStatement(sql);
			pre.execute();
		}catch(Exception e){
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updatePointChar(int charDbid,String colum,int point){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set "+colum+"="+point+" where id="+charDbid;
			pre=conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateChucVuClan(int charDbId,int chucvu){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set point2=? where id=?";
			pre=conn.prepareStatement(sql);
			pre.setInt(1,chucvu);
			pre.setInt(2, charDbId);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int doGetNhomLoiDai(int charDBID){
		Connection conn = null;
		Statement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_char_thach_dau where id="+charDBID;
			conn = getConnection();
			pre = conn.createStatement();
			rs = pre.executeQuery(sql);
			if(rs.next()){
				return rs.getByte("nhom");
			}
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public int getRankLoiDai(int point,String timeUpdate,int idNhom){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select count(id) as a from tob_char_thach_dau where nhom="+idNhom+" and point>"+point/*+" and timeupdate>'"+timeUpdate+"'"*/;
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()) {
				return rs.getInt("a")+1;
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public Vector<CharInfo> getTopLoiDai(int idNhom){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		Vector<CharInfo>top=new Vector<CharInfo>();
		try{
//			Map.TOP_LEVEL.removeAllElements();
			conn = getConnection();
			String sql = "SELECT * FROM tob_char_thach_dau where nhom="+idNhom+" order by point desc limit 10";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while (rs.next()) {
				CharInfo p=TopInfo.ALL_CHAR.get(rs.getInt("id"));
				if(p!=null){
					CharInfo c=p.clone();
					top.add(c);
					c.nhomThidau=(byte)idNhom;
					String tupdate = Char.split(rs.getString("timeupdate"), ".")[0].trim();
					c.rank=getRankLoiDai(rs.getInt("point"), tupdate,idNhom);
				}
//				c.rank=top.size();
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return top;
	}
	public void loadAllCharThiDau(int index){
		Connection conn = null;
		Statement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_char_thach_dau where nhom="+index;
			conn = getConnection();
			pre = conn.createStatement();
			rs = pre.executeQuery(sql);
			while(rs.next()){
				CharThiDau c=new CharThiDau(rs.getString("charname"), rs.getInt("lv"),rs.getInt("id"));
				c.nhom=index;
				c.point=rs.getInt("point");
				Map.ALL_CHAR_LOI_DAI.get(index).put(c.charDbId, c);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveInfoChienTruong(String charTop, String itemUse,int teamWin,String infoFinish){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_log_chien_truong set itemuse=?,teamwin=?,chartop=?,infoFinish=?,datelog=now()";
			pre = conn.prepareStatement(sql);
			pre.setString(1, itemUse);
			pre.setInt(2, teamWin);
			pre.setString(3, charTop);
			pre.setString(4, infoFinish);
			pre.execute();
		} catch (Exception e) {
			
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void doAddCharThachDau(CharThiDau player,int nhom,boolean updatePointRank){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_char_thach_dau set id=?,charname=?,point=?,lv=?,timeupdate=now(),timeReg=now(),nhom=?,pointrank=? ON DUPLICATE KEY UPDATE point=?,timeupdate=now()";
			if(updatePointRank){
				sql="INSERT INTO tob_char_thach_dau set id=?,charname=?,point=?,lv=?,timeupdate=now(),timeReg=now(),nhom=?,pointrank=? ON DUPLICATE KEY UPDATE point=?,timeupdate=now(),pointrank=?";
			}
			pre = conn.prepareStatement(sql);
			pre.setInt(1, player.charDbId);
			pre.setString(2, player.name);
			pre.setInt(3, player.point);
			pre.setInt(4, player.level);
			pre.setInt(5, player.nhom);
			pre.setInt(6, player.point);
			pre.setInt(7, player.point);
			if(updatePointRank){
				pre.setInt(8, player.point);
			}
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void doAddCharThachDauFree(CharThiDau player){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_char_thach_dau_free set id=?, charname=?,point=?,lv=?,timeupdate=now(),timeReg=now() ON DUPLICATE KEY UPDATE point=?,timeupdate=now()";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, player.charDbId);
			pre.setString(2, player.name);
			pre.setInt(3, player.point);
			pre.setInt(4, player.level);
			pre.setInt(5, player.point);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addCharTopEvent(String charname,int soluong){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into top_tang_hoa(charname,soluong,dateupdate) values ('"+charname+"',"+soluong+",now()) ON DUPLICATE KEY UPDATE soluong=soluong+"+soluong+",dateupdate=now()";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addCharTopThaden(String charname,int soluong){
		if(!EventHalloween.isEventHalloween()&&!EventTrungThu.isEventTrungThu())
			return;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into tob_tha_den(charname,soluong,tlog) values ('"+charname+"',"+soluong+",now()) ON DUPLICATE KEY UPDATE soluong=soluong+"+soluong+",tlog=now()";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addCharTopEventHoaGSBug(String charname,int soluong){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into top_tang_hoa(charname,soluongbug,dateupdate) values ('"+charname+"',"+soluong+",now()) ON DUPLICATE KEY UPDATE soluongbug=soluongbug+"+soluong;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addCharEvent(Char p){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into tob_top_event(charname,soluong,dateupdate) values ('"+p.charname+"',1,now()) ON DUPLICATE KEY UPDATE soluong=soluong+1,dateupdate=now()";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public Vector<String>getToptangQuaNoel2019(){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Vector<String>result=new Vector<String>();
		try {
			String sql = "select * from tob_top_event order by soluong desc limit 10";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			rs=pstmt.executeQuery();
			while(rs.next()){
				result.add(rs.getString("charname"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return result;
	}
	public void addCharTopEventNoel2019(Char p,int sl){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into tob_top_event(charname,soluong,dateupdate,crtime) values ('"+p.charname+"',"+sl+",now(),"+System.currentTimeMillis()+") ON DUPLICATE KEY UPDATE soluong=soluong+"+sl+",dateupdate=now(),crtime="+System.currentTimeMillis();
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveCharItem(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set inven=?,bag=? where id=?";
			pre=conn.prepareStatement(sql);
			pre.setString(1, p.getInfoSaveAllItem(Char.PLACE_INVENTORY));
			pre.setString(2, p.getInfoSaveAllItem(Char.PLACE_BAG));
			pre.setInt(3, p.charDBID);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveChar(Char p, boolean b) {
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set luong=?,gold=?,xp=?,pInfo=?,timeLogout="+System.currentTimeMillis()+",lastLv=?" +
					",skill=?,basic=?,idClan=?,lastLog=now(),equip=?,inven=?,bag=?,luongLock=?,quest=?,cuusat=?,pointhoatdong=?,inven2=?,inven3=?,realluonglock=?,donate=?,invenchest=?,list_hair=? where id=?";
			pre=conn.prepareStatement(sql);
			pre.setInt(1, p.getLuong());
			pre.setLong(2, p.getxu());
			pre.setLong(3, p.lvDetail.getExp());
			pre.setString(4, p.getPinfo());
			pre.setInt(5, p.lvDetail.lv);
			pre.setString(6, p.getInfoSkill());
//			pre.setString(8, c.getInfoSaveAllItem(Char.PLACE_WEARING));
			pre.setString(7, p.getBasic());
			pre.setInt(8, p.idClan);
			pre.setString(9, p.getInfoSaveAllItem(Char.PLACE_WEARING));
			pre.setString(10, p.getInfoSaveAllItem(Char.PLACE_INVENTORY));
			pre.setString(11, p.getInfoSaveAllItem(Char.PLACE_BAG));
			
			pre.setInt(12, p.hoatluc);
			pre.setString(13,p.getQuestSave());
			pre.setString(14, p.getListCuuSatSave());
			pre.setInt(15, p.point_hoat_dong);
			
			pre.setString(16, p.getInfoSaveAllItem(Char.PLACE_INVENTORY2));
			pre.setString(17, p.getInfoSaveAllItem(Char.PLACE_INVENTORY3));
			
			pre.setInt(18,p.getLuongLock());
			pre.setString(19,p.getInfoDonateSave());
			pre.setString(20,p.getInfoSaveAllItem(Char.PLACE_CHEST_PK));
			pre.setString(21,p.list_hair_buy);
			pre.setInt(22, p.charDBID);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addCharLeoRank(CharInfo p,int type){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_leo_rank set charname=?,rank=?,lvReg=?,dateRank=now(),idRank=? ON DUPLICATE KEY UPDATE rank=?,dateRank=now(),lvReg=?,idRank=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, p.name);
			pre.setInt(2, p.pointLeoRank);
			pre.setInt(3, p.level);
			pre.setInt(4, p.idRank);
			
			pre.setInt(5, p.pointLeoRank);
			pre.setInt(6, p.level);
			pre.setInt(7, p.idRank);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addPointCharLeoRank(CharInfo p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_leo_rank set rank=?,dateRank=now(),lvReg=?,idRank=? where charname='"+p.name+"'";
			pre = conn.prepareStatement(sql);
			pre.setInt(1,p.pointLeoRank);
			pre.setInt(2, p.level);
			pre.setInt(3, p.idRank);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public Vector<CharInfo>getListLeoRank(int limit,int pointRank,String charname){
		Vector<CharInfo>result=new Vector<CharInfo>();
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select * from tob_leo_rank where rank>"+pointRank+" and charname!='"+charname+"' order by rank limit "+limit;// lay ra danh sach limit nhung ng tren minh
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while(rs.next()) {
				result.add(TopInfo.H_CHAR_RANK_SERVER.get(rs.getString("charname")));
				if(result.size()>=limit)
					break;
			}
			pre.close();
			rs.close();
			limit+=10-result.size();
			sql = "select * from tob_leo_rank where rank<="+pointRank+" and charname!='"+charname+"' order by rank desc limit "+limit;// lay ra danh sach limit nhung ng tren minh
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while(rs.next()) {
				result.add(TopInfo.H_CHAR_RANK_SERVER.get(rs.getString("charname")));
				if(result.size()>=limit*2)
					break;
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return result;
	}
	/**
	 * lay vi tri rank hien tai cua minh trong top
	 * @param pointRank
	 * @return
	 */
	public int getRankThachDau(long pointRank){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select count(id) as a from tob_leo_rank where rank>"+pointRank;
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()) {
				return rs.getInt("a");
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public int getRankThachDauOld(long pointRank){
		if(pointRank<=0)
			return -1;
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select count(id) as a from tob_leo_rank where rankold>"+pointRank;
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()) {
				return rs.getInt("a");
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public Vector<CharInfo> getTopLeoRank(){
		Vector<CharInfo>result=new Vector<CharInfo>();
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql="select * from tob_leo_rank order by rank desc limit 10";
			pre=conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while(rs.next()){
				result.add(TopInfo.H_CHAR_RANK_SERVER.get(rs.getString("charname")));
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return result;
	}
	public void resetPointReceiveGiftLeoRank(String charname){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql="update tob_leo_rank set rankgift=0 where charname='"+charname+"'";
			pre=conn.prepareStatement(sql);
			pre.execute();
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getInfoLeoRank(CharInfo p){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql="select * from tob_leo_rank where charname='"+p.name+"'";
			pre=conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()){
				p.pointLeoRank=rs.getInt("rank");
				p.dateRank=rs.getDate("dateRank");
				p.idRank=rs.getInt("idRank");// 0- rank dong, 1 - rank bac, 2- rank vàng
				p.pointReceiveGiftLeoRank=rs.getInt("rankgift");
				p.bacRank=rs.getByte("bacrank");
				p.pointLeoRankOld=rs.getInt("rankold");
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addTopQuaHoatDong(String name,int level,int typeQua,long diem){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "insert into "+nameTableTopHoatDong+" (charname,lv,typeQua,diem) values('"+name+"',"+level+","+typeQua+","+diem+")";
			pre = conn.prepareStatement(sql);
			pre.execute();
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void addTopQuaLoiDai(String name,int nhom,int typeQua,long diem){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "insert into "+nameTableTopLoiDai+" (charname,nhom,typeQua,diem) values('"+name+"',"+nhom+","+typeQua+","+diem+")";
			pre = conn.prepareStatement(sql);
			pre.execute();
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void resetPointHoatDong(){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set pointhoatdong=0";
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public void delAndSetNewTopQuaHoatDong(){// danh sach nhan dc qua hoat dong
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "delete from tob_qua_hoat_dong";
			pre = conn.prepareStatement(sql);
			pre.execute();
			try {
				pre.close();
			} catch (Exception e) {
			}
			sql = "insert into tob_qua_hoat_dong select * from "+nameTableTopHoatDong;
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getTopQuaHoatDong(){// danh sach nhan dc qua hoat dong
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "SELECT id,charname,lastLv,pointhoatdong FROM tob_char where userid<1000000000 and charname<>'chienthan' and ban=0 order by pointhoatdong desc limit 100";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			int count=0;
			while (rs.next()) {
				addTopQuaHoatDong(rs.getString("charname"), rs.getInt("lastLv"), count++,rs.getLong("pointhoatdong"));
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getTopQuaLoiDai(int idNhom){// danh sach nhan dc qua hoat dong
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "SELECT * FROM tob_char_thach_dau where nhom="+idNhom+" and pointrank>=100 order by pointrank desc";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			int count=0;
			while (rs.next()) {
				addTopQuaLoiDai(rs.getString("charname"), idNhom, count==0?1:2, rs.getInt("pointrank"));
				count++;
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getAllCharServer(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			long day=60;
			long timeGetChar=System.currentTimeMillis()-day*24*60*60*1000;
			String sql="select id from tob_char where timeLogout>"+timeGetChar+" and ban=0 and userid<1000000000";
			pre=conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while(rs.next()){
				CharInfo p=getCharInfoCharDBID(rs.getInt("id"));
				p.nhomThidau=(byte)doGetNhomLoiDai(p.charDBid);
//				System.out.println("getallcharserver: "+p.name);
				TopInfo.ALL_CHAR.put(p.charDBid, p);
				try {
					Calendar cl = Calendar.getInstance();
					int iHour = cl.get(Calendar.HOUR_OF_DAY);
					int iMinute = cl.get(Calendar.MINUTE);
					if(iHour==TeamServer.timeSubPointHoatDong){
						p.pointHoatDong=p.pointHoatDong-p.level*50;
						if(p.pointHoatDong<0)
							p.pointHoatDong=0;
						updatePointChar(p.charDBid, "pointhoatdong", p.pointHoatDong);
					}
					if(p.nhapmon){
						getInfoLeoRank(p);
						if(p.pointLeoRank==-1&&p.nhapmon&&p.level>=40){
							p.pointLeoRank= 0;//TopInfo.V_CHAR_RANK_SERVER.size();
							addCharLeoRank(p, CharInfo.TYPE_RANK_SERVER);
						}
						
						// chay chinh thuc
						if(p.pointLeoRank>-1){// ng choi phai dang ky moi add vao day
						//	System.out.println("add vao vector: "+p.idRank+" >> "+p.rankLeo);
							TopInfo.V_CHAR_RANK_SERVER.add(p);// danh cho cac char chua dc add vao rank thi dau
							TopInfo.H_CHAR_RANK_SERVER.put(p.name, p);
						}
					}
				} catch (Exception e) {
				}
				
			}
			System.out.println("TONG NG THAM GIA THACH DAU: "+TopInfo.V_CHAR_RANK_SERVER.size());
			
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int getRankHoatDong(long xp){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select count(id) as a from tob_char where userid<1000000000 and charname<>'chienthan' and ban=0 and pointhoatdong>"+xp;
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()) {
				return rs.getInt("a")+1;
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public int getRankLevel(long xp){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select count(id) as a from tob_char where userid<1000000000 and charname<>'chienthan' and ban=0 and xp>"+xp;
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()) {
				return rs.getInt("a")+1;
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public int getRankPoint(String colum,long point){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			conn = getConnection();
			String sql = "select count(id) as a from tob_char where userid<1000000000 and charname<>'chienthan' and ban=0"+colum+">"+point;
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			if(rs.next()) {
				return rs.getInt("a")+1;
			}
		}catch (Exception e) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return -1;
	}
	public void getTopHoatDong(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			Map.TOP_HOAT_DONG.removeAllElements();
			conn = getConnection();
			String sql = "SELECT id,charname,xp,pointhoatdong FROM tob_char where userid<1000000000 and charname<>'chienthan' and ban=0 order by pointhoatdong desc limit 300";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while (rs.next()) {
				CharInfo p=TopInfo.ALL_CHAR.get(rs.getInt("id"));
				if(p!=null){
					CharInfo c=p.clone();
					c.rank=getRankHoatDong(rs.getLong("pointhoatdong"));
					c.pointHoatDong=rs.getInt("pointhoatdong");
					Map.TOP_HOAT_DONG.add(c);
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getTopLevel(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			Map.TOP_LEVEL.removeAllElements();
			conn = getConnection();
			String sql = "SELECT id,charname,xp FROM tob_char where userid<1000000000 and charname<>'chienthan' and ban=0 order by xp desc limit 15";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while (rs.next()) {
				CharInfo p=TopInfo.ALL_CHAR.get(rs.getInt("id"));
				if(p!=null){
					CharInfo c=p.clone();
					c.rank=getRankLevel(rs.getLong("xp"));
					Map.TOP_LEVEL.add(c);
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		
	}
	public void getTopXu(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			Map.TOP_XU.removeAllElements();
			conn = getConnection();
			String sql = "SELECT id,charname,gold FROM tob_char where userid<1000000000 and charname<>'chienthan' and ban=0 order by gold desc limit 100";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while (rs.next()) {
				CharInfo p=TopInfo.ALL_CHAR.get(rs.getInt("id"));
				if(p!=null){
					CharInfo c=p.clone();
					c.rank=getRankPoint("gold", rs.getLong("gold"));
					Map.TOP_XU.add(c);
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		
	}
	public void getTopLuong(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			Map.TOP_LUONG.removeAllElements();
			conn = getConnection();
			String sql = "SELECT id,charname FROM tob_char where userid<1000000000 order by luong desc limit 100";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while (rs.next()) {
				CharInfo p=TopInfo.ALL_CHAR.get(rs.getInt("id"));
				if(p!=null){
					CharInfo c=p.clone();
					c.rank=getRankPoint("gold", c.luong);
					Map.TOP_LUONG.add(c);
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		
	}
	public void getTopDanhVong(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			Map.TOP_DANH_VONG.removeAllElements();
			conn = getConnection();
			String sql = "SELECT id,charname,point1 FROM tob_char where point1>0 order by point1 desc";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			int rank=0;
			while (rs.next()) {
				CharInfo c=TopInfo.ALL_CHAR.get(rs.getInt("id"));
				c.rank=getRankPoint("point1",rs.getInt("point1"));
				rank=c.rank;
				if(rank<100/*11*/)
					Map.TOP_DANH_VONG.add(c);
				CharTop ct=new CharTop();
				ct.charDbID=rs.getInt("id");
				ct.point1_danhvong=rs.getInt("point1");
			}
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public int getPointBackPointCongHien(int charDBID){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		CharInfo p = null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char_3009 WHERE id=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, charDBID);
			rs = pre.executeQuery();//
			if (rs.next()) {
				Char c=new Char(null);
				c.mainxp=rs.getLong("xp");
//				c.setItemWearing(rs.getString("equip"));
				c.initPinfo(rs.getString("pInfo"));
				return c.point_cong_hien;
			} 
		} catch (Exception ex) {
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return 0;
	}
	/**
	 * Chi dung de lat 
	 * @param charDBID
	 * @return
	 */
	public CharInfo getCharInfoCharDBID(int charDBID)
	{
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		CharInfo p = null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char WHERE id=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, charDBID);
			rs = pre.executeQuery();//
			if (rs.next()) {
				Char c=new Char(null);
				c.mainxp=rs.getLong("xp");
				c.setItemWearing(rs.getString("equip"));
				c.initPinfo(rs.getString("pInfo"));
				
//				c.setItemInventory(rs.getString("inven"));
				
				/*if(c.countbuabaoho>0||c.countbuamayman>0){
					Logger.logString(rs.getString("charname")+" bbh: "+c.countbuabaoho+" >> bmm: "+c.countbuamayman+" > ban: "+rs.getInt("ban"), "logbua.txt");
				}*/
				c.doSetInfoIdPart();
				p=new CharInfo();
				p.name=rs.getString("charname");
				p.id_part=c.id_part;
				p.headStyle=c.headStyle;
				p.xu=rs.getLong("gold");
				p.luong=rs.getInt("luong");
				p.charDBid=rs.getInt("id");
				p.level=(short)c.lvDetail.lv;
				p.xp=c.mainxp;
				p.pointHoatDong=rs.getInt("pointhoatdong");
				p.chucvu_clan=c.chucvu_clan;
				p.id_clan=rs.getInt("idClan");
				byte chucvu=rs.getByte("point2");// chuc vu bang hoi
				if(chucvu>-1){
					p.chucvu_clan=chucvu;
				}
				p.cong_hien_clan=c.point_cong_hien;
				if(p.id_clan==-1){
					chucvu=-1;
					p.chucvu_clan=Clan.THANH_VIEN;
					p.cong_hien_clan=0;
				}
				p.timeOutClan=c.timeOutClan;
				p.nhapmon=c.nhapmon;
				p.idClass=c.classID;
				p.initInfoDonate(rs.getString("donate"));
			} else {
//				System.out.println("FAIL"); 
				return null;
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return p;
	}
	public void savePInfoChar(int chardbid,String pinfo){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "update tob_char set pInfo='"+pinfo+"' WHERE id=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, chardbid);
			pre.execute();
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public Char getCharPK(Char p, String name) {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char WHERE charname=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, name);
			rs = pre.executeQuery();//
			if (rs.next()) {
				p.userID=rs.getInt("userid");
				p.charDBID = rs.getInt("id");
				p.setLuong(rs.getInt("luong"));// = rs.getInt("luong");
				p.charname = rs.getString("charname").toLowerCase();
//				p.xu = rs.getLong("gold");
				p.setXu(rs.getLong("gold"));
				p.mainxp = rs.getLong("xp");
//				p.dbInfo = rs.getString("pInfo");
				p.charname=rs.getString("charname").toLowerCase();
//				p.dbInfo = rs.getString("pInfo");
				p.classID=rs.getByte("class");
				p.gender=rs.getByte("gender");
				p.setInfoskill(rs.getString("skill"));
				p.idClan = rs.getInt("idClan");
				//
				p.mapID = rs.getInt("map");
				p.lastTimeLogout = rs.getLong("timeLogout");
				p.initPinfo(rs.getString("pInfo"));
				p.setItemWearing(rs.getString("equip"));
//				p.setItemInventory(rs.getString("inven"));
//				p.setItemTuiDo(rs.getString("inven2"), 0);
//				p.setItemTuiDo(rs.getString("inven3"), 1);
//				p.setItemBag(rs.getString("bag"));
				p.initBasic(rs.getString("basic"));
				p.infoQuest=rs.getString("quest");
				p.idClan=rs.getInt("idClan");
				getCharQuest(p);
				getFriendList(p);
				p.point1_danh_vong=rs.getInt("point1");
				p.point_hoat_dong=rs.getInt("pointhoatdong");
				p.hoatluc = rs.getInt("luonglock");
//				p.luongLock = rs.getInt("realluonglock");
				p.setLuongLock(rs.getInt("realluonglock"));
			} else {
//				System.out.println("FAIL"); 
				return null;
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return p;
	}
	public Char getChar(Char p, String name) {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char WHERE charname=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, name);
			rs = pre.executeQuery();//
			if (rs.next()) {
				p.userID=rs.getInt("userid");
				p.charDBID = rs.getInt("id");
				p.setLuong(rs.getInt("luong"));// = rs.getInt("luong");
				p.charname = rs.getString("charname").toLowerCase();
//				p.xu = rs.getLong("gold");
				p.setXu(rs.getLong("gold"));
				p.mainxp = rs.getLong("xp");
//				p.dbInfo = rs.getString("pInfo");
				p.charname=rs.getString("charname").toLowerCase();
//				p.dbInfo = rs.getString("pInfo");
				p.classID=rs.getByte("class");
				p.gender=rs.getByte("gender");
				p.setInfoskill(rs.getString("skill"));
				p.idClan = rs.getInt("idClan");
				//
				p.mapID = rs.getInt("map");
				p.lastTimeLogout = rs.getLong("timeLogout");
				p.initPinfo(rs.getString("pInfo"));
				p.setItemWearing(rs.getString("equip"));
				p.setItemInventory(rs.getString("inven"));
				p.setItemTuiDo(rs.getString("inven2"), 0);
				p.setItemTuiDo(rs.getString("inven3"), 1);
				p.setItemBag(rs.getString("bag"));
				p.setItemDenBu(getItemPhoBan(p));
				p.initBasic(rs.getString("basic"));
				p.infoQuest=rs.getString("quest");
				p.idClan=rs.getInt("idClan");
				getCharQuest(p);
				getFriendList(p);
				p.point1_danh_vong=rs.getInt("point1");
				p.point_hoat_dong=rs.getInt("pointhoatdong");
				p.hoatluc = rs.getInt("luonglock");
//				p.luongLock = rs.getInt("realluonglock");
				p.setLuongLock(rs.getInt("realluonglock"));
				p.setItemChest(rs.getString("invenchest"));
			} else {
//				System.out.println("FAIL"); 
				return null;
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return p;
	}
	public void getAllKhoaVanNang(){
		/*for(int i=0;i<537103;i++){
			try {
			Char p=new Char();
			getChar(p, i);
			if(p.countChiaKhoaVanNang>0){
				Logger.logString(p.charname, "khoavannang.txt");
				Logger.logString(p.countChiaKhoaVanNang+"", "khoavannangsl.txt");
				Logger.logString(p.lastlog, "khoavannangday.txt");
				Logger.logString(p.daycerateKey, "khoavannangdayc.txt");
				System.out.println(i+": "+p.charname+"_"+p.countChiaKhoaVanNang+" "+p.lastlog);
			}
			Thread.sleep(1);
			} catch (Exception e) {
			}
		}*/
	}
	public void tichthunglBug2506(){
		String name[]={"1chemmatdau","365ngaypkkkk","abc4s113","abc4s114","alloooallo","anhiuem113","anmaycodon","assai","bleack","blue3","boylcvip01","buihien","caykemktk","chhem1st","clmm10","conloc17","copgia","cskh19001080","dajacma","dandy","dinhvn","emngok","giaank","goldendarkness","hazaki","hieu21001","hieule99","hoalongsoaica","iilvenrf","imsontungmtp","kalems","kimuravk","koaibang","konkeect","lantrinh1s","laoakkaa","mackieutrang","minbaby2k5","mongthom","musayya","nauldcs1","nhocvuong","nhokthanh","o05o10o","o0othuykieuo0o","phongthj","pkbaothu20","qbdbdp","quacaukk","ready","ronbadao","s3maika3s","sam2003","setboy","shopbancarot","sktfakerss","sv12vip","tamkarot15","tanvip12","teem","thanlong","thuytrang","ttdduueezz","ukanhngeo","vaiadmin","violet1st","vocucsuhuynh","zannic","zerodears","zxcvip1981"};
		for(int i=0;i<name.length;i++){
			Char p=new Char(null);
			getChar(p, name[i]);
			System.out.println("LAY DUONG CHAR "+p.charname);
			saveCharItem(p);
		}
		try {
			Thread.sleep(30000);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public int getIdClanChar(int charDbid){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT idClan FROM tob_char WHERE id=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, charDbid);
			rs = pre.executeQuery();//
			if (rs.next()) {
//				System.out.println("THONG TIN IDBANG: "+rs.getInt("idClan"));
				return rs.getInt("idClan");
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
//		System.out.println("THONG TIN IDBANG: "+-1);
		return -1;
	}
	public void doAddCharDauTruongTudo(CharDauTruongTuDo p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_char_dau_truong_tu_do set charname=?,diem=?,lv=?,dateReg=now() ON DUPLICATE KEY UPDATE diem=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, p.name);
			pre.setInt(4, p.point);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateDiemDauTruongTuDo(String name,int diem){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_dau_truong_tu_do set diem="+diem+" where charname='"+name+"'";
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void resetDauTruongTuDo(){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_dau_truong_tu_do set diem=0";
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	//////////////
	public void resetChienTruong(){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_chien_truong set danhhieu=-1,diem=10";
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public void doAddCharChienTruong(CharChientruong player){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_char_chien_truong set charname=?,danhhieu=?,lv=?,diem=?,timeupdate=now() ON DUPLICATE KEY UPDATE danhhieu=?,diem=?,timeupdate=now()";
			pre = conn.prepareStatement(sql);
			pre.setString(1, player.name);
			pre.setInt(2, player.danhhieuCT);
			pre.setInt(3, player.level);
			pre.setInt(4, player.clanWar_point);
			pre.setInt(5, player.danhhieuCT);
			pre.setInt(6, player.clanWar_point);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateDiemChienTruong(String name,int diem){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_chien_truong set diem="+diem+" where charname='"+name+"'";
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updatePointTichLuy(String charname,int value){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_chien_truong set diemtichluy=diemtichluy+"+value+" where charname='"+charname+"'";
//			System.out.println(sql);
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void resetPointTichLuy(String charname,int value){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_chien_truong set diemtichluy=0 where charname='"+charname+"'";
			pre = conn.prepareStatement(sql);
			pre.execute();
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int getPointTichLuyChienTruong(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char_chien_truong WHERE charname='"+p.charname+"'";
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();//
			if(rs.next()){
				return rs.getInt("diemtichluy");
			}
		}catch(Exception e){
			
		}finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return 0;
	}
	public void getDanhHieuChienTruong(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char_chien_truong WHERE charname='"+p.charname+"'";
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();//
			if(rs.next()){
				p.danhhieuCT=rs.getShort("danhhieu");
				int diem=rs.getInt("diem");
				if(p.clanWar_point<diem){
					updateDiemChienTruong(p.charname, p.clanWar_point);
				}else
					p.clanWar_point=diem;
			}
		}catch(Exception e){
			
		}finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		
	}
	public void banChar(String charName,int ban){
		Connection conn = null;
		Statement pre = null;
		Connection conn1 = null;
		Statement pre1 = null;
		try {
			String sql = "UPDATE tob_char SET ban="+ban+" where charname='"+charName+"'";
			conn=getConnection();
			pre=conn.createStatement();
			pre.execute(sql);
			if(ban==1){
				Char pp=CharManager.instance.getCharByCharName(charName);
				if(pp!=null)
					CharManager.instance.kickPlayer(pp);
				else {
					pp=CharManager.instance.getCharByCharNameOut(charName);
					if(pp!=null){
						CharManager.instance.kickPlayerUyThac(pp);
					}
				}
			}
		} catch (Exception e) {
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				pre1.close();
			} catch (Exception e2) {
			}
		}
	}
	public Char getChar(Char p, int userid) {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char WHERE userid=? and ban=0";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, userid);
			rs = pre.executeQuery();
			if (rs.next()) {
				p.userID=userid;
				p.charDBID = rs.getInt("id");
				p.setLuong(rs.getInt("luong"));
				p.charname = rs.getString("charname").toLowerCase();
				p.setXu(rs.getLong("gold"));
				p.mainxp = rs.getLong("xp");
//				p.dbInfo = rs.getString("pInfo");
				p.charname=rs.getString("charname").toLowerCase();
//				p.dbInfo = rs.getString("pInfo");
				p.classID=rs.getByte("class");
				p.gender=rs.getByte("gender");
				p.setInfoskill(rs.getString("skill"));
				p.idClan = rs.getInt("idClan");
				//
				p.mapID = rs.getInt("map");
				p.lastTimeLogout = rs.getLong("timeLogout");
//				p.lastlog=rs.getString("lastlog");
				p.initPinfo(rs.getString("pInfo"));
				p.initListHair(rs.getString("list_hair"));
				p.setItemWearing(rs.getString("equip"));
				p.setItemInventory(rs.getString("inven"));
				p.setItemTuiDo(rs.getString("inven2"), 0);
				p.setItemTuiDo(rs.getString("inven3"), 1);
				p.setItemBag(rs.getString("bag"));
				p.setItemDenBu(getItemPhoBan(p));
				p.setItemChest(rs.getString("invenchest"));
				p.initBasic(rs.getString("basic"));
				p.infoQuest=rs.getString("quest");
				p.idClan=rs.getInt("idClan");
				getCharQuest(p);
				getFriendList(p);
				p.point1_danh_vong=rs.getInt("point1");
				p.point_hoat_dong=rs.getInt("pointhoatdong");
				getDanhHieuChienTruong(p);
				p.initListCuuSat(rs.getString("cuusat"));
				p.hoatluc = rs.getInt("luonglock");
//				p.luongLock = rs.getInt("realluonglock");
				p.setLuongLock(rs.getInt("realluonglock"));
			} else {
//				System.out.println("FAIL"); 
				return null;
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return p;
	}
	public Char getCharbyID(Char p, int userid) {
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "SELECT * FROM tob_char WHERE id=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, userid);
			rs = pre.executeQuery();//
			if (rs.next()) {
				p.charDBID = userid;
				p.userID=rs.getInt("userId");
//				p.luong = rs.getInt("luong");
//				p.xu = rs.getLong("gold");
				p.mainxp = rs.getLong("xp");
//				p.dbInfo = rs.getString("pInfo");
				p.charname=rs.getString("charname").toLowerCase();
//				p.dbInfo = rs.getString("pInfo");
				p.classID=rs.getByte("class");
				p.gender=rs.getByte("gender");
//				p.setInfoskill(rs.getString("skill"));
				p.idClan = rs.getInt("idClan");
				//
				p.mapID = rs.getInt("map");
				p.lastTimeLogout = rs.getLong("timeLogout");
//				p.initPinfo(p.dbInfo);
//				p.setItemWearing(rs.getString("equip"));
//				p.setItemInventory(rs.getString("inven"));
//				p.setItemBag(rs.getString("bag"));
				p.initBasic(rs.getString("basic"));
//				p.infoQuest=rs.getString("quest");
				p.idClan=rs.getInt("idClan");
//				getCharQuest(p);
//				getFriendList(p);
				p.point1_danh_vong=rs.getInt("point1");
				p.point_hoat_dong=rs.getInt("pointhoatdong");
			} else {
//				System.out.println("FAIL"); 
				return null;
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return p;
	}
	public Vector<Char> getCharList(int userID,Session s) {
		Vector<Char> list = new Vector<Char>();
		Connection conn = null;
		Statement stmt = null;
		PreparedStatement pre = null;
		ResultSet rs=null;
		String listChar = "";
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			// String sql = "SELECT * FROM tob_char WHERE userId=" + userID;
			String sql = "SELECT * FROM tob_char WHERE userId=? and ban=0";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, userID);
			rs=pre.executeQuery();
			while(rs.next()){
				Char c=new Char(null);
				c.charDBID=rs.getInt("id");
				c.charname=rs.getString("charname");
				c.initPinfo(rs.getString("pInfo"));
				c.initItem(rs.getString("equip"), Char.PLACE_WEARING);
				list.add(c);
				if(list.size()>=3)
					break;
			}
			try {
				rs.close();
			} catch (Exception e) {
			}
		} catch (Exception e) {
			System.out.print("LOI KHI LOAD CHARLIST");
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				stmt.close();
				// closeConnection(conn);
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				// closeConnection(conn);
				// stmt.close();
				pre.close();
			} catch (Exception e2) {
			}
			try {
				// closeConnection(conn);
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return list;
	}
	
	public void addInfoWebChar(Char player){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_web_info set charname=?,info=?,userid=?,acountname=? ON DUPLICATE KEY UPDATE info=?,charname=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, player.getNameSaveWeb());
			pre.setString(2, player.getInfoWebWearing());
			pre.setInt(3, player.userID);
			pre.setString(4, player.session.username);
			pre.setString(5, player.getInfoWebWearing());
			pre.setString(6, player.getName());
			pre.execute();
		} catch (Exception e) {
//			System.out.println("userid: "+player.userID);
//			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveLogFirmWare(String info){
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn=getConnection();
			String sql="insert into tob_log_firmware (info,tlog) values('"+info+"',NOW())";
			stmt=conn.prepareStatement(sql);
			stmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				stmt.close();
			} catch (Exception e2) {
			}
			try {
				// conn.close();
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveLoginLogOut(String charname, String inout) {
		try {
			String sql = "insert into tob_log_in_out" + curMonthYear
			+ " (charname,loginout,timelog) values ('" + charname
			+ "','" + inout + "',Now())";
			Logdata.query.add(sql);
		} catch (Exception e) {
		}
	}
	public void saveLogCreateChar(int userID,String charname){
		Connection conn = null;
		Statement pre = null;
		try {
			String sql = "insert into tob_log_create_char (charname,datecreate) values ('"
					+ (charname+"_"+userID)+"',Now())";
			conn = getConnection();
			pre = conn.createStatement();
			pre.execute(sql);
		} catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int addChar(Session session, String charName, int headStyle,
			int classID, int gender) {
		Connection conn = null;
		PreparedStatement pre=null;
		try {
			// tao ra item wearing cho nay
			Char c=new Char(null);
			c.charname=charName;
			c.headStyle=(byte)headStyle;
//			System.out.println("ADDCHAR DATABASE kieutoc: "+headStyle);
			c.classID=(byte)classID;
			c.gender=(byte)gender;
			c.userID=session.userID;
			c.createItembasic(classID, gender);
			String sql="insert into tob_char set charname=?,userid=?,headStyle=?,class=?," +
					"gender=?,basic=?,pInfo=?,equip=?,timeAdd=now(),luong=?,gold=?";
			conn=getConnection();
			pre=conn.prepareStatement(sql);
			pre.setString(1, c.charname);
			pre.setInt(2, c.userID);
			pre.setByte(3,(byte)headStyle);
			pre.setByte(4, (byte)classID);
			pre.setByte(5, (byte)gender);
			pre.setString(6, c.getBasic());
			pre.setString(7, c.getPinfo());
			pre.setString(8, c.getInfoSaveAllItem(Char.PLACE_WEARING));
			pre.setInt(9, 0);
			pre.setInt(10, 5000);
			pre.execute();
			return 1;
		} catch (Exception e) {
//			System.out.println("CHARNAME "+LoginHandler.ID_PLAYER);
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		
		return -1;
	}
	public static Vector<String> cloneVectorString(Vector<String> v) {
		int size=v.size();
		Vector<String> data = new Vector<String>();
		int i=0;
		while(i<size){
			try {
				data.add(v.remove(0));
			} catch (Exception e) {
			}
			i++;
		}
//		for (int i = 0; i < v.size(); i++) {
//			data.add(v.get(i));
//		}
		return data;
	}
	public void saveLogItemBuyShop(String nameItem,int idtemplate,int soluong,long money,String moneytype){
		
		String sql="INSERT INTO tob_log_buy_shop"+curMonthYear+" set name ='"+nameItem+"', idtemplate="+idtemplate
				+",soluong="+soluong+",totalmoney="+money+",moneytype='"+moneytype
				+ "' ON DUPLICATE KEY UPDATE soluong=soluong+"+soluong+",totalmoney=totalmoney+"+money+",solanmua=solanmua+1";
		Logdata.query.add(sql);
	}
	public void saveAllLog(String table,String charname, String info, String action) {
		try {
			String sql = "insert into tob_log_all_item" + curMonthYear
			+ " (charname,info,timelog,aclog) values ('" + charname
			+ "','" + info + "',now(),'" + action + "')";
			Logdata.query.add(sql);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
		}
	}
	public int[] adminGetUser(String uname) {
		// TODO Auto-generated method stub
		return new int[]{0,0};
	}
	public int addNewAcountAuto(String uname, String pass) {
		Connection conn = null;
		PreparedStatement pre=null;

		try {
			conn=getConnection();
			String sql="insert into tob_user_auto (username,pass,timereg,unamereg) values('"+uname+"','"+pass+"',now(),'0')";
			pre=conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
			pre.execute();
			
			ResultSet rss=pre.getGeneratedKeys();
			rss.next();
			int charId=rss.getInt(1)+1000000000;
			try {
				rss.close();
			} catch (Exception e) { 
			}
			return charId;
		}catch (Exception e) {
			e.printStackTrace();
			return -1;
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int checkLoginAcountAuto(String uname, String pass) {
		int userid=-1;
		Connection conn = null;
		Statement pre = null;;
		ResultSet rs = null;
		try {
			conn=getConnection();
			String sql="select * from tob_user_auto where username='"+uname+"' and pass='"+pass+"' and reg=0";
			pre=conn.createStatement();
			rs=pre.executeQuery(sql);
			if(rs.next()){
				userid=rs.getInt("id")+1000000000;
			}
		}catch (Exception e) {
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return userid;
	}
	
	public void getFriendList(Char p){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "select * from tob_friendlist where charId="+p.charDBID;
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			if (rs.next()) {
				int charDBID = rs.getInt("charId");
				String listChaDBIDFriends = rs.getString("friendId"); 
				String listNameFriends = rs.getString("name"); 
				
				FriendTemplate fr = new FriendTemplate();
				fr.charDBID = charDBID;
				fr.setInfoFriend(listNameFriends, listChaDBIDFriends);
				p.listFriend=fr;
//				allFriendList.put(charDBID, fr);
			}
//			Cout.Debug("TONG SO NGUOI CO BAN BE "+ allFriendList.size());
		} catch (Exception e) {
			// TODO: handle exception
			Cout.println("LOI TAI HAM loadFriendList TAI CLASS DATA BASE"+e.toString());
		}finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}	
	}
//	public Hashtable<Integer, FriendTemplate> allFriendList = new Hashtable<Integer, FriendTemplate>();
	public void loadFriendList(){
		/*Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try {
			conn = getConnection();
			String sql = "select * from tob_friendlist ";
			pre = conn.prepareStatement(sql);
			rs = pre.executeQuery();
			while (rs.next()) {
				int charDBID = rs.getInt("charId");
				String listChaDBIDFriends = rs.getString("friendId"); 
				String listNameFriends = rs.getString("name"); 
				FriendTemplate fr = new FriendTemplate();
				fr.charDBID = charDBID;
				fr.setInfoFriend(listNameFriends, listChaDBIDFriends);
				allFriendList.put(charDBID, fr);
			}
			Cout.Debug("TONG SO NGUOI CO BAN BE "+ allFriendList.size());
		} catch (Exception e) {
			Cout.println("LOI TAI HAM loadFriendList TAI CLASS DATA BASE"+e.toString());
		}finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}	*/
	}
	
	public boolean addNewFriend(int charDBID, String friendDBID, String name){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			String sql="insert tob_friendlist set charId=?,friendId=?,name=?";			
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setInt(1, charDBID);
			pre.setString(2, friendDBID);
			pre.setString(3, name);
			pre.execute();
			return true;
		}catch (Exception e) {
//			e.printStackTrace();
			return false;
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public boolean updateFriend(int charDBID, String friendDBID, String name){
		
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			String sql="update tob_friendlist set friendId=?,name=? where charId=?";			
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, friendDBID);
			pre.setString(2, name);
			pre.setInt(3, charDBID);
			pre.execute();
			return true;
		}catch (Exception e) {
			e.printStackTrace();
			return false;
		}finally{
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getInfoFromExcelFile(String url) {
		try {
			File file = new File("data/quest1.xls");
			Workbook wb = Workbook.getWorkbook(file);
			Sheet sheet = wb.getSheet(0);
			int rows = sheet.getRows();
			int cols = sheet.getColumns();
			 System.out.println(rows+" >> "+cols +" SO DONG VA COT");
			int count = 0, count2 = 0;
			for (int row = 1; row < rows; row++) {
				String info="";
				String sql="insert into tob_quest_template set " +
						"name=?," +//1
						"npcrcv=?," +//2
						"npcres=?," +//3
						"lv=?," +//4
						"monphai=?," +//5
						"mainsub=?," +//6
						"content=?," +//7
						"scontent=?" +//8
						",rescontent=?," +//9
						"idItemget=?," +//10
						"idMonskill=?," +//11
						"`type`=?," +//12
						"nitemget=?," +//13
						"nmonskill=?," +//14
						"gold=?," +//15
						"exp=?," +//16
						"itemgift=?," +//17
						"deltaLv=?," +//18
						"infogift=?," +//19
						"infofinish=?,"+//20
						"pactive=?," +//21
						"idnpcnhac=?";//22
				Connection conn=getConnection();
				 PreparedStatement pre=conn.prepareStatement(sql);
				 for(int col = 1; col < cols; col++) {
					 String value=sheet.getCell(col, row).getContents().trim();
					 if(value.equals("")){
						 if(col==16||col==15||col==12)
							 value="0";
						 else
							 value="32000";
					 }
						 
					 if(col==2||col==3||col==4||col==5||col==6||col==12||col==15||col==16||col==18||col==21||col==22){
						 try {
							 pre.setInt(col, Integer.parseInt(value));
						} catch (Exception e) {
							System.out.println(col+" >> "+value);
						}
					 }else pre.setString(col, value);
					 System.out.print(value+" ");
					 info+=value+" ";
				 }
				 pre.execute();
				 System.out.println(info);
				 connPool.free(conn);
				 pre.close();
			}
			System.exit(0);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void save_clanDisband(Clan c){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql = "update tob_clan set isDel =? where idclan=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, c.getInfoSaveMember());
			pre.setInt(2,c.isDeleted);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public void save_Clan(Clan c){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			String sql = "update tob_clan set level=?,clan_xp=?,clan_xu=?,clan_luong=?,clan_member=?,isDel=?,clan_inventory=?,idIcon=?,slogan=?,timeDel=?,timeDelAuto=?,infoclan=?,clan_master=?,donate_info=? where id=?";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setInt(1, c.lvDetail.lv);
			pre.setLong(2, c.lvDetail.getExp());
			pre.setLong(3, c.clan_xu);
			pre.setInt(4,c.clan_luong);
			pre.setString(5, c.getInfoSaveMember());
			pre.setInt(6,c.isDeleted);
			pre.setString(7,c.getInfoSaveInventory());
			pre.setInt(8, c.idIcon);
			pre.setString(9, c.slogan);
			pre.setLong(10, c.timeDelClan);
			pre.setLong(11, c.timeDelClanAuto);
			pre.setString(12, c.getInfoClan());
			pre.setString(13, c.clan_master);
			pre.setString(14, c.getInfoSaveDonateHistory());
			pre.setInt(15, c.clan_id);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateTimeDelClan(Clan c){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			String sql = "update tob_clan set timeDel=?,timeDelAuto=? where id=? ";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setLong(1, c.timeDelClan);
			pre.setLong(2, c.timeDelClanAuto);
			pre.setInt(3, c.clan_id);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public int AddNew_Clan(Clan c, Char p) {
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			String sql = "insert tob_clan set clan_name=?,clan_init_name=?,clan_member=?,date_create=now(),clan_master=?,idIcon=?,timeDelAuto=?";
			conn = getConnection();
			pre = conn.prepareStatement(sql);
			pre.setString(1, c.clan_name);
			pre.setString(2, c.alias_name);
			pre.setString(3, p.charDBID+"");
			pre.setString(4, c.clan_master);
			pre.setInt(5,c.idIcon);
			pre.setLong(6,c.timeDelClanAuto);
			pre.execute();
			ResultSet rss = pre.getGeneratedKeys();
			rss.next();
			int clanID = rss.getInt(1);
			try {
				rss.close();
			} catch (Exception e) {
			}
			return clanID;
		} catch (Exception e) {
			e.printStackTrace();
			return -1;
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllClan(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs=null;
		try {
			conn = getConnection();
			String sql = "select * from tob_clan where isDel=0";
			pre = conn.prepareStatement(sql);
			rs=pre.executeQuery();
			while(rs.next()){
				Clan c=new Clan(rs.getInt("id"),rs.getString("clan_name"), rs.getString("clan_init_name"), rs.getString("clan_master"), rs.getInt("idIcon"),rs.getLong("clan_xp"),rs.getLong("clan_xu")
						,rs.getInt("clan_luong"),rs.getString("clan_member"),rs.getString("clan_inventory"),rs.getString("slogan"),rs.getString("map_owner"),rs.getString("donate_info"));
//				c.clan_id=rs.getInt("id");
				c.clan_dateCreate=rs.getString("date_create");
				c.lastLevel=rs.getShort("level");
				c.timeDelClan=rs.getLong("timeDel");
				c.timeDelClanAuto=rs.getLong("timeDelAuto");
				c.setInfoClan(rs.getString("infoclan"));
				Clan.ALL_CLAN.put(c.clan_id, c);
				Clan.V_ALL_CLAN.add(c);
				Clan.V_ALL_CLAN_RICH.add(c);
			}
//			System.err.println("TONG SO CLAN: "+Clan.ALL_CLAN.size());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void save_clanMemberInfo(Clan c) {
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql = "update tob_clan set clan_member =? where id=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, c.getInfoSaveMember());
			pre.setInt(2,c.clan_id);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveLogNapMoney(String charname, String info) {
		try {
			String sql = "insert into tob_log_napmoney (charname,info,timeNap) values ('"
					+ charname + "','" + info + "',Now())";
			Logdata.query.add(sql);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
		}
	}
	public void save_clanMapOwner(Clan c){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql = "update tob_clan set map_owner =? where id=?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, c.getInfoSaveMapOwner());
			pre.setInt(2,c.clan_id);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getListCharBugCuongHoaAn(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			String table[]={"tob_log_all_item_4_8_2018"};
			for(int i=0;i<table.length;i++){
				conn = getConnection();
				String sql = "SELECT * FROM "+table[i]+" where aclog='cuonghoa' and (info like('%Huyền Vũ Ấn%') or info like('%Bạch Hổ Ấn%') or info like('%Thanh Long Ấn%') or info like('%Chu Tước Ấn%')) and timelog>='2018-08-19 00:00:00' and timelog<='2018-08-20 00:20:00' order by charname ";
				
				pre = conn.prepareStatement(sql);
				rs=pre.executeQuery();
				int count=0;
				while (rs.next()) {
					String charname=rs.getString("charname").toLowerCase();
					
					String info=rs.getString("info");
					int xu=0;
					int luong=0;
					if(info.startsWith("Xu trước khi cường hóa")){
						String data[]=Char.split(info, ".");
						int a1=Integer.parseInt(data[0].substring(data[0].lastIndexOf(" ")+1,data[0].length()));
						int a2= Integer.parseInt(data[1].substring(data[1].lastIndexOf(" ")+1,data[1].length()));
						xu=a1-a2;
					}else if(info.startsWith("lượng trước khi cường hóa")){
						String data[]=Char.split(info, ".");
						int a1=Integer.parseInt(data[0].substring(data[0].lastIndexOf(" ")+1,data[0].length()));
						int a2= Integer.parseInt(data[1].substring(data[1].lastIndexOf(" ")+1,data[1].length()));
						luong=a1-a2;
//						System.out.println(charname+ " luong "+a1+">"+a2+">"+luong);
					}
					int da1=0,da2=0,da3=0,buabh=0,buamm=0;
					if(info.indexOf("bùa may mắn: true")>-1){
						buamm++;
					}
					if(info.indexOf("bùa bảo hộ:true")>-1){
						buabh++;
					}
					if(info.indexOf("Đá cường hoá cấp 3 số lượng: ")>-1){
//						Đá cường hoá cấp 3 số lượng: 3
						String a=Char.split(info, "Đá cường hoá cấp 3 số lượng: ")[1];
						da3+=Integer.parseInt(a.substring(0,a.indexOf(".")));
//						System.out.println(charname+" "+da3);
					}
					if(info.indexOf("Đá cường hoá cấp 2 số lượng: ")>-1){
//						Đá cường hoá cấp 3 số lượng: 3
						String a=Char.split(info, "Đá cường hoá cấp 2 số lượng: ")[1];
						da2+=Integer.parseInt(a.substring(0,a.indexOf(".")));
//						System.out.println(charname+" "+da3);
					}
					if(info.indexOf("Đá cường hoá cấp 1 số lượng: ")>-1){
//						Đá cường hoá cấp 3 số lượng: 3
						String a=Char.split(info, "Đá cường hoá cấp 1 số lượng: ")[1];
						da1+=Integer.parseInt(a.substring(0,a.indexOf(".")));
//						System.out.println(charname+" "+da3);
					}
					if(xu>0||luong>0||da1>0||da2>0||da3>0||buabh>0||buamm>0){
						CharData cdt=h_all_char_top.get(charname);
						if(cdt==null){
							cdt=new CharData();
							cdt.charname=charname;
							h_all_char_top.put(charname, cdt);
						}
						cdt.gold+=xu;
						cdt.luong+=luong;
						cdt.dac1+=da1;
						cdt.dac2+=da2;
						cdt.dac3+=da3;
						cdt.buamayman+=buamm;
						cdt.buabaoho+=buabh;
						count++;
					}
				}
				System.out.println(i+" TONG THA: "+count);
				try {
					rs.close();
				} catch (Exception e2) {
				}
				try {
					pre.close();
				} catch (Exception e) {
				}
				try {
					connPool.free(conn);
				} catch (Exception e2) {
				}
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		System.out.println("SO LUONG CHAR THA HOA DANG: "+h_all_char_top.size());
		for (CharData cdt : h_all_char_top.values()) {
			Logger.logString(cdt.charname+": xu= "+cdt.gold+", luong= "+cdt.luong+", da1= "+cdt.dac1+", da2= "+cdt.dac2+", da3= "+cdt.dac3+", buabh= "+cdt.buabaoho+", buamm= "+cdt.buamayman, "buganchar.txt");
//			Logger.logString(cdt.gold+"", "hoadangtha.txt");
		}
		try {
			Thread.sleep(10000);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
//	static Vector<CharData>all_char_top=new Vector<CharData>();
	static Hashtable<String, CharData>h_all_char_top=new Hashtable<String, CharData>();
	public void getTopHoaDang(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			String table[]={"tob_log_all_item_4_12_2018","tob_log_all_item_5_12_2018","tob_log_all_item_6_12_2018","tob_log_all_item_1_1_2019","tob_log_all_item_2_1_2019","tob_log_all_item_3_1_2019"};
			for(int i=0;i<table.length;i++){
				conn = getConnection();
				String sql = "SELECT * FROM "+table[i]+" where aclog='tanghoags'";
				System.out.println(sql);
				pre = conn.prepareStatement(sql);
				rs=pre.executeQuery();
				int count=0;
				while (rs.next()) {
					String charname=rs.getString("charname").toLowerCase();
					String data[]=Char.split(rs.getString("info"), " ");
					/*CharData cdt=h_all_char_top.get(charname);
					if(cdt==null){
						cdt=new CharData();
						cdt.charname=charname;
						h_all_char_top.put(charname, cdt);
					}
					cdt.gold++;*/
					count+=Integer.parseInt(data[2]);
					addCharTopEvent(charname, Integer.parseInt(data[2]));
				}
				System.out.println(i+" TONG THA: "+count);
				try {
					rs.close();
				} catch (Exception e2) {
				}
				try {
					pre.close();
				} catch (Exception e) {
				}
				try {
					connPool.free(conn);
				} catch (Exception e2) {
				}
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		getHoaGiangSinhBug();
		try {
			Thread.sleep(10000);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public void getHoaGiangSinhBug(){
		Connection conn = null;
		PreparedStatement pre = null;
		ResultSet rs =null;
		try{
			String table[]={"tob_log_all_item_4_12_2018","tob_log_all_item_5_12_2018","tob_log_all_item_6_12_2018"};
			for(int i=0;i<table.length;i++){
				conn = getConnection();
				String sql = "SELECT * FROM "+table[i]+" where aclog='phatquags' and info like('%Hoa giáng sinh%') and timelog<='2018-12-31 15:30:47'";
				System.out.println(sql);
				pre = conn.prepareStatement(sql);
				rs=pre.executeQuery();
				int count=0;
				while (rs.next()) {
					String charname=rs.getString("charname").toLowerCase();
					String data[]=Char.split(rs.getString("info"), " ");
					/*CharData cdt=h_all_char_top.get(charname);
					if(cdt==null){
						cdt=new CharData();
						cdt.charname=charname;
						h_all_char_top.put(charname, cdt);
					}
					cdt.gold++;*/
					count+=Integer.parseInt(data[5]);
					addCharTopEventHoaGSBug(charname, Integer.parseInt(data[5]));
				}
				System.out.println(i+" TONG bug: "+count);
				try {
					rs.close();
				} catch (Exception e2) {
				}
				try {
					pre.close();
				} catch (Exception e) {
				}
				try {
					connPool.free(conn);
				} catch (Exception e2) {
				}
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		try {
			Thread.sleep(10000);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public boolean checkKey(String transId, int money, String username,String gpaid) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			String sql = "INSERT INTO tob_log_nap_google(transId, date_nap, money, username,gpaid) VALUES(?, NOW(), ?, ?,?)";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, transId);
			pstmt.setInt(2, money);
			pstmt.setString(3, username);
			pstmt.setString(4, gpaid);
			if(pstmt.executeUpdate() != 0)
				return true;
		} catch (Exception e) {
			//Logger.logError(e, "");
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return false;
	}
	public boolean checkListRefund(String charname){
		Connection conn = null;
		PreparedStatement pstmt=null,pstmt1 = null;
		ResultSet rs=null,rs1 = null;
		try {
			String sql = "select * from tob_log_nap_google where username='"+charname+"'";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			rs=pstmt.executeQuery();
			boolean isExist=false;
			while(rs.next()){
				String token=rs.getString("transId");
				sql = "select * from refund_list where token='"+token+"' and done=0";
				pstmt1 = conn.prepareStatement(sql);
				rs1 = pstmt1.executeQuery();
				if(rs1.next()){
					isExist=true;
					break;
				}
			}
			return isExist;
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				pstmt1.close();
			} catch (Exception e2) {
			}
			try {
				rs1.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return false;
	}
	public String checkDangKy(int userid){
//		if(true)
//			return "18-11-1984";
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "select * from reg_acount where userid="+userid;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			rs=pstmt.executeQuery();
			if(rs.next())
				return rs.getString("ngaysinh");
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		if(userid>1000000000)
			return "";
		return "18/11/1984";
	}
	public void addInfoAcountDangKy(String uname,String info,String born,int userid){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "INSERT INTO reg_acount(username,info,ngaysinh,dateReg,userid) values(?,?,?,now(),?)";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, uname);
			pstmt.setString(2, info);
			pstmt.setString(3, born);
			pstmt.setInt(4, userid);
			pstmt.execute();
		} catch (Exception e) {
//			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllCharSinhTu(){
		Connection conn = null;
		Statement pre = null;
		ResultSet rs = null;
		try {
			String sql = "select * from tob_char_sinh_tu";
			conn = getConnection();
			pre = conn.createStatement();
			rs = pre.executeQuery(sql);
			while(rs.next()){
				CharSinhTu c=new CharSinhTu(rs.getInt("id"),rs.getString("charname"), rs.getInt("point"),rs.getInt("lv"),rs.getInt("rank"),rs.getInt("lientram"),rs.getInt("testpoint"));
				Map.ALL_CHAR_SINH_TU.put(c.charDbid,c);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void doAddCharSinhTu(CharSinhTu player){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="INSERT INTO tob_char_sinh_tu set id = ?, charname=?,point=?,lv=?,timeupdate=now(),timereg=now(),rank=?,testpoint=?,lientram=?"
					+ " ON DUPLICATE KEY UPDATE point=?,rank=?,testpoint=?,lientram=?,timeupdate=now()";
			pre = conn.prepareStatement(sql);
			pre.setInt(1, player.charDbid);
			pre.setString(2, player.name);
			pre.setInt(3, player.point);
			pre.setInt(4, player.lv);
			pre.setInt(5, player.rank);
			pre.setInt(6, player.pointTest);
			pre.setInt(7, player.nPlayerKill);
			pre.setInt(8, player.point);
			pre.setInt(9, player.rank);
			pre.setInt(10, player.pointTest);
			pre.setInt(11,player.nPlayerKill);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateCharSinhTu(CharSinhTu p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char_sinh_tu set point=?,rank=?,lientram=?,timeupdate=now(),testpoint=? where id=?";			
			pre = conn.prepareStatement(sql);
			pre.setInt(1, p.point);
			pre.setInt(2, p.rank);
			pre.setInt(3, p.nPlayerKill);
			pre.setInt(4, p.pointTest);
			pre.setInt(5, p.charDbid);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateCharMoney(CharInfo p){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql="update tob_char set gold=? where id=?";			
			pre = conn.prepareStatement(sql);
			pre.setLong(1, p.xu);
			pre.setInt(2, p.charDBid);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void saveMonsterVantieu(MonsterVantieu mons){
		/*if(mons!=null&&mons.idClan!=-1){
			saveMonsterVantieuBang(mons);
			return;
		}*/
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql = "INSERT INTO tob_vantieu set idchar=?,namechar=?,typetieu=?,tReceive=?,flagColor=?,mapid=?,x=?,y=?,hp=?,maxhp=?,idNpc=?,lv=?,idclan=?,listVanTieu=? ON DUPLICATE KEY UPDATE flagColor=?,mapid=?,x=?,y=?,hp=?,maxhp=?,typetieu=?,idNpc=?,lv=?,tReceive=?,idclan=?,listVanTieu=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1,mons.charDbid);
			pre.setString(2,mons.namemaster);
			pre.setByte(3, mons.typeTieu);
			pre.setLong(4, mons.timeVanTieu);
			pre.setShort(5, (short)mons.color_flag);
			pre.setShort(6, (short)mons.map.mapId);
			pre.setShort(7, (short)mons.x);
			pre.setShort(8, (short)mons.y);
			pre.setLong(9, mons.hp);
			pre.setLong(10, mons.maxhp);
			pre.setLong(11, mons.idNpc);
			pre.setInt(12, mons.level);
			pre.setInt(13, mons.idClan);
			pre.setString(14, mons.listvanTieu);
			
			pre.setShort(15, (short)mons.color_flag);
			pre.setShort(16, (short)mons.map.mapId);
			pre.setShort(17, (short)mons.x);
			pre.setShort(18, (short)mons.y);
			pre.setLong(19, mons.hp);
			pre.setLong(20, mons.maxhp);
			pre.setByte(21, mons.typeTieu);
			pre.setLong(22, mons.idNpc);
			pre.setInt(23, mons.level);
			pre.setLong(24, mons.timeVanTieu);
			pre.setInt(25, mons.idClan);
			pre.setString(26, mons.listvanTieu);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllMonsterVantieu(){
		Connection conn = null;
		Statement st=null;
		ResultSet rs=null;
		try {
			conn = getConnection();
			String sql="select * from tob_vantieu";
			st=conn.createStatement();
			rs=st.executeQuery(sql);
			while(rs.next()){
				int idchar=rs.getInt("idchar");
				String namemaster=rs.getString("namechar");
				int typetieu=rs.getInt("typetieu");
				long timefinish=rs.getLong("tReceive");
				int flag=rs.getInt("flagColor");
				int level=rs.getInt("lv");
				int mapid=rs.getInt("mapid");
				int x=rs.getInt("x");
				int y=rs.getInt("y");
				int hp=rs.getInt("hp");
				int maxhp=rs.getInt("maxhp");
				int idNpc=rs.getInt("idNpc");
				Map map=RealController.mapList.get(mapid);
				if(System.currentTimeMillis()-timefinish<-10000)
					Char.initMonsterVantieu(namemaster, typetieu, idNpc, mapid, x, y, Region.ID_REGION_VAN_TIEU, flag, hp, idchar, map,timefinish,level,rs.getInt("idclan"),rs.getString("listVanTieu"));
			}
			System.out.println("TONG SO MONSTERVANTIEU: "+Char.H_CHAR_MONSTER_VAN_TIEU.size());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				st.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	// bang hoi
	public void saveMonsterVantieuBang(MonsterVantieu mons){
		Connection conn = null;
		PreparedStatement pre = null;
		try {
			conn = getConnection();
			String sql = "INSERT INTO tob_vantieu_bang set idchar=?,namechar=?,typetieu=?,tReceive=?,flagColor=?,mapid=?,x=?,y=?,hp=?,maxhp=?,idNpc=?,lv=?,idclan=?,listVanTieu=? ON DUPLICATE KEY UPDATE flagColor=?,mapid=?,x=?,y=?,hp=?,maxhp=?,typetieu=?,idNpc=?,lv=?,tReceive=?,idclan=?,listVanTieu=?";
			pre = conn.prepareStatement(sql);
			pre.setInt(1,mons.charDbid);
			pre.setString(2,mons.namemaster);
			pre.setByte(3, mons.typeTieu);
			pre.setLong(4, mons.timeVanTieu);
			pre.setShort(5, (short)mons.color_flag);
			pre.setShort(6, (short)mons.map.mapId);
			pre.setShort(7, (short)mons.x);
			pre.setShort(8, (short)mons.y);
			pre.setLong(9, mons.hp);
			pre.setLong(10, mons.maxhp);
			pre.setLong(11, mons.idNpc);
			pre.setInt(12, mons.level);
			pre.setInt(13, mons.idClan);
			pre.setString(14, mons.listvanTieu);
			
			pre.setShort(15, (short)mons.color_flag);
			pre.setShort(16, (short)mons.map.mapId);
			pre.setShort(17, (short)mons.x);
			pre.setShort(18, (short)mons.y);
			pre.setLong(19, mons.hp);
			pre.setLong(20, mons.maxhp);
			pre.setByte(21, mons.typeTieu);
			pre.setLong(22, mons.idNpc);
			pre.setInt(23, mons.level);
			pre.setLong(24, mons.timeVanTieu);
			pre.setInt(25, mons.idClan);
			pre.setString(26, mons.listvanTieu);
			pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pre.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void loadAllMonsterVantieuBang(){
		Connection conn = null;
		Statement st=null;
		ResultSet rs=null;
		try {
			conn = getConnection();
			String sql="select * from tob_vantieu_bang";
			st=conn.createStatement();
			rs=st.executeQuery(sql);
			while(rs.next()){
				int idchar=rs.getInt("idchar");
				String namemaster=rs.getString("namechar");
				int typetieu=rs.getInt("typetieu");
				long timefinish=rs.getLong("tReceive");
				int flag=rs.getInt("flagColor");
				int level=rs.getInt("lv");
				int mapid=rs.getInt("mapid");
				int x=rs.getInt("x");
				int y=rs.getInt("y");
				int hp=rs.getInt("hp");
				int maxhp=rs.getInt("maxhp");
				int idNpc=rs.getInt("idNpc");
				Map map=RealController.mapList.get(mapid);
				Clan cl=Clan.ALL_CLAN.get(rs.getInt("idclan"));
				if(cl!=null){
					if(System.currentTimeMillis()-timefinish<-10000){
						MonsterVantieu mons=Char.initMonsterVantieu(namemaster, typetieu, idNpc, mapid, x, y, Region.ID_REGION_VAN_TIEU, flag, hp, idchar, map,timefinish,level,rs.getInt("idclan"),rs.getString("listVanTieu"));
						if(mons!=null){
							mons.idClan=rs.getInt("idclan");
							mons.namemaster=cl.clan_master;
							cl.chardbIdMasTerVantieu=idchar;
						}
					}
				}
			}
			System.out.println("TONG SO MONSTERVANTIEU: "+Char.H_CHAR_MONSTER_VAN_TIEU.size());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				st.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void updateEventHalloween(String info){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="update tob_x2exp set ruonghalloween='"+info+"'";
			stmt = conn.createStatement();
			stmt.execute(sql);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	public void updateManhLucBaoThaDenEventTrungThu(String info){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="update tob_x2exp set manhLBthaden='"+info+"'";
			stmt = conn.createStatement();
			stmt.execute(sql);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	public void getManhLucBaoThaDenTrungThu(){
		Connection conn = null;
		 Statement stmt = null;
		 ResultSet rs=null;
		try {
			conn=getConnection();
			String sql="select * from tob_x2exp";
			stmt = conn.createStatement();
			rs=stmt.executeQuery(sql);
			if(rs.next()){
				EventTrungThu.setInfoManhLucBaoThaDen(rs.getString("manhLBthaden"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				stmt.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				rs.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	
	public Vector<String>getTopThaDenTrungThu(){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Vector<String>result=new Vector<String>();
		try {
			String sql = "select * from tob_tha_den order by soluong desc limit 10";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			rs=pstmt.executeQuery();
			while(rs.next()){
				result.add(rs.getString("charname"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		return result;
	}
	public void loadAllXoso(){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "select * from nin_xoso";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			rs=pstmt.executeQuery();
			while(rs.next()){
				String name=rs.getString("charname");
				int money=rs.getInt("money");
				int win=rs.getInt("win");
				int moneyWin=rs.getInt("moneywin");
				int moneyBid=rs.getInt("moneyBid");
				if(money>0){
					PlayerXoso pxs=new PlayerXoso();
					pxs.name=name;
					pxs.money=money;
					Char.ALL_PLAYER_XOSO.put(name, pxs);
					Char.MONEY_XOSO+=money;
				}
				if(win==1){
					Char.moneyCharXosoBid=moneyBid;
					Char.moneyCharXosowin=moneyWin;
					Char.charNameXosoWin=name;
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void resetXoso(String charnameWin,int moneyBid,int moneyWin,int moneyTaxWin){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update nin_xoso set money=0,win=0";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		updateWinXoso(charnameWin,moneyBid,moneyWin,moneyTaxWin);
	}
	public void updateWinXoso(String charnameWin,int moneyBid,int moneyWin,int moneyTaxWin){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update nin_xoso set win=1,moneyBid="+moneyBid+",moneywin="+moneyWin+" where charname='"+charnameWin+"'";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		saveAllLog("",charnameWin, "thang "+moneyWin+" xu, dat cuoc "+moneyBid, "xoso");
		updateTaxWinXoso(moneyTaxWin);
	}
	public  void updateTaxWinXoso(int moneyTaxWin){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update nin_xoso set moneyTax=moneyTax+"+moneyTaxWin;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public  void doAddUpdatePlayerXoso(String charname,int money){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into nin_xoso(charname,money) values ('"+charname+"',"+money+") ON DUPLICATE KEY UPDATE money="+money;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	
	public void insertMoneyTopThiDau(String name,int luong,int xu) {
		Connection conn = null;
		PreparedStatement pre = null;
		try {
//			conn = getConnection();
			conn = connPoolNap.getConnection();
			String sql="insert into board_naptien(username,luong,xu) values(?,?,?) ON DUPLICATE KEY UPDATE luong=luong+?,xu=xu+?";
			pre = conn.prepareStatement(sql);
			pre.setString(1, name);
			pre.setInt(2, luong);
			pre.setInt(3, xu);
			pre.setInt(4, luong);
			pre.setInt(5, xu);
			pre.execute();
		}catch (Exception e) {
		} finally {
			try {
				pre.close();
			} catch (Exception e) {
			}
			try {
				connPoolNap.free(conn);
			} catch (Exception e2) {
			}
		}
		
	}
	public void loadAllXosoLow(){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "select * from nin_xoso_low";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			rs=pstmt.executeQuery();
			while(rs.next()){
				String name=rs.getString("charname");
				int money=rs.getInt("money");
				int win=rs.getInt("win");
				int moneyWin=rs.getInt("moneywin");
				int moneyBid=rs.getInt("moneyBid");
				if(money>0){
					PlayerXoso pxs=new PlayerXoso();
					pxs.name=name;
					pxs.money=money;
					Char.ALL_PLAYER_XOSO_low.put(name, pxs);
					Char.MONEY_XOSO_low+=money;
				}
				if(win==1){
					Char.moneyCharXosoBid_low=moneyBid;
					Char.moneyCharXosowin_low=moneyWin;
					Char.charNameXosoWin_low=name;
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void resetXosoLow(String charnameWin,int moneyBid,int moneyWin,int moneyTaxWin){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update nin_xoso_low set money=0,win=0";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		updateWinXosoLow(charnameWin,moneyBid,moneyWin,moneyTaxWin);
	}
	public void updateWinXosoLow(String charnameWin,int moneyBid,int moneyWin,int moneyTaxWin){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update nin_xoso_low set win=1,moneyBid="+moneyBid+",moneywin="+moneyWin+" where charname='"+charnameWin+"'";
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
		saveAllLog("",charnameWin, "thang "+moneyWin+" xu, dat cuoc "+moneyBid, "xoso");
		updateTaxWinXosoLow(moneyTaxWin);
	}
	public  void updateTaxWinXosoLow(int moneyTaxWin){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "update nin_xoso_low set moneyTax=moneyTax+"+moneyTaxWin;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public  void doAddUpdatePlayerXosoLow(String charname,int money){
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String sql = "insert into nin_xoso_low(charname,money) values ('"+charname+"',"+money+") ON DUPLICATE KEY UPDATE money="+money;
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.execute();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				pstmt.close();
			} catch (Exception e2) {
			}
			try {
				rs.close();
			} catch (Exception e2) {
			}
			try {
				connPool.free(conn);
			} catch (Exception e2) {
			}
		}
	}
	public void getBi() {
		Connection conn = null;
		Statement stmt = null;
		Statement stmt1 = null;
		ResultSet rs = null;
		try {
			conn = getConnection();
			stmt = conn.createStatement();
			stmt1 = conn.createStatement();
			int next = 100000;
			int start = 0;
			int count = -1;
			int stop=0;
			while (true) {
				if (count == 0) {
					if(stop==20)
					break;
					else stop++;
				}
				if (count > 0)
					count = 0;
				String sql = "select * from tob_char where id>=" + start
						+ " and id<" + next+" and ban=0 and lastlog>='2015-07-02 15:00:33'";
				// String sql = "select * from tob_char ";
				System.out.println(start + " >> " + next);
				start = next;
				next += 100000;
				
				rs = stmt.executeQuery(sql);
				// Char p = null;
				while (rs.next()) {
					count++;
					// int charId = rs.getInt("id");
					//and lastlog>='2014-06-19 00:00:00'
						String lastlog=rs.getString("lastlog");
//					if (rs.getInt("ban") == 0) {
					try {
						Char p=new Char(null);
						
						p.charname = rs.getString("charname").toLowerCase();
						p.setXu(rs.getLong("gold"));
						p.mainxp = rs.getLong("xp");
//						p.dbInfo = rs.getString("pInfo");
						p.charname=rs.getString("charname").toLowerCase();
//						p.dbInfo = rs.getString("pInfo");
						p.classID=rs.getByte("class");
						p.gender=rs.getByte("gender");
						p.setInfoskill(rs.getString("skill"));
						p.idClan = rs.getInt("idClan");
						//
						p.mapID = rs.getInt("map");
						p.lastTimeLogout = rs.getLong("timeLogout");
//						p.lastlog=rs.getString("lastlog");
						p.initPinfo(rs.getString("pInfo"));
						p.setItemInventory(rs.getString("inven"));
						p.setItemTuiDo(rs.getString("inven2"), 0);
						p.setItemTuiDo(rs.getString("inven3"), 1);
						p.setItemBag(rs.getString("bag"));
						int bi=1;
//						if (!p.buaLucBaoInven.equals("")||!p.buaLucBaoBag.equals("")||!p.buaLucBaoTuido0.equals("")||!p.buaLucBaoTuido1.equals("")) {
						if(p.allBuaLucbao>0||p.allkimcuong>0){
							System.out.println(rs.getString("charname")+" "+bi);
							Logger.logString(rs.getString("charname"),"bualucbaochar.txt");
							Logger.logString(p.allBuaLucbao+"","bualucbaocharSL.txt");
							Logger.logString(p.allkimcuong+"","kimcuongcharSL.txt");
							Logger.logString(rs.getInt("lastlv")+"","bualucbaocharlv.txt");
//							Logger.logString(p.buaLucBaoInven + " : inven", "vephchar.txt");
//							Logger.logString(p.buaLucBaoBag + " : bag", "vephchar.txt");
//							Logger.logString(p.buaLucBaoTuido0 + " : tuido0", "vephchar.txt");
//							Logger.logString(p.buaLucBaoTuido1 + " : tuido1", "vephchar.txt");
							Logger.logString(lastlog, "bualucbaocharlog.txt");
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
			Thread.sleep(10000);
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		try {
			Thread.sleep(30000);
//			System.exit(0);
		} catch (Exception e2) {
			// TODO: handle exception
		}
	}

}
