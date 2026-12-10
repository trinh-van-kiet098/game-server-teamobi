package data;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Random;

import real.Char;
import real.MessageCreator;
import real.cmd.ICommandHandler;

public class OtherHandle implements ICommandHandler {

	public static Calendar cl=Calendar.getInstance();
	public static int year=cl.get(Calendar.YEAR);
	public void process(Session session, Message message) throws IOException {
		switch (message.command) {
		/*case Client2ServerCommand.CMD_GET_WEAPONE_INFO:
			doSendWeaponeData(session, message);
			break;
		case Client2ServerCommand.CMD_GET_ICON_CLAN:
			doSendIconPotion(session, message);
			break;*/
		case CMD_SERVER.GET_KEY:
			sendKey(session);
			break;
		case CMD_SERVER.CMD_INPUT_TEXT:
			int idActor=message.dis.readShort();
			int idMenu=message.dis.readShort();//message.dis.readByte();
			int ninfo=message.dis.readByte();
			if(idActor==-32042){
//				new String[]{"Họ và tên","Ngày sinh","Địa chỉ","Cmnd","Ngày cấp","Nơi cấp"}
//				String infoalert="Đăng ký thành công. Dưới 18 tuổi chỉ được chơi 3h mỗi ngày";
				String infoalert="Đăng ký thành công";
				String uname=message.dis.readUTF().toLowerCase().trim();
				if(uname.equals("")){
					infoalert="Họ và tên không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				boolean isDuoi12=false;
				String ngaysinh=message.dis.readUTF().trim();
				if(ngaysinh.equals("")||Char.split(ngaysinh, "/").length<3){
					
					infoalert="Ngày sinh không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				try {
					String data[]=Char.split(ngaysinh, "/");
					Integer.parseInt(data[0]);
					Integer.parseInt(data[1]);
					if(Integer.parseInt(data[2].trim())>(year-18/*12*/)/*1998*/){
						isDuoi12=true;
					}
//				dưới 18 tuổi bạn chỉ được chơi 3h mỗi ngày
				} catch (Exception e) {
					infoalert="Ngày sinh không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				if(isDuoi12){
					infoalert="Game chỉ dành cho người từ 18 tuổi trở lên.";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
//					Thread.sleep(5000);
//					CharManager.instance.kickPlayer(player);
					return;
				}
				String diachi=message.dis.readUTF().trim();
				if(diachi.equals("")){
					infoalert="Địa chỉ không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				session.diachi=diachi;
				session.hoten=uname;
				session.ngaysinh=ngaysinh;
//				session.sendMessage(MessageCreator.createMsgInputText(-32043, 0, new String[]{"Cmnd","Ngày cấp","Nơi cấp"}, new int[]{1,0,0},"Đăng ký","Đăng ký",""));
				session.sendMessage(MessageCreator.createMsgInputText(-32043, 0, new String[]{"Số điện thoại"}, new int[]{1},"Đăng ký","Đăng ký",""));
				/*String cmnd=message.dis.readUTF().trim();
				if(cmnd.equals("")){
					infoalert="Cmnd không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				String ngaycap=message.dis.readUTF().trim();
				if(ngaycap.equals("")){
					infoalert="Ngày cấp không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				String noicap=message.dis.readUTF();
				if(noicap.equals("")){
					infoalert="Nơi cấp không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				Database.instance.addInfoAcountDangKy(session.username,"",ngaysinh, session.userID);
				session.alertReg=false;
				session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));*/
			}else if(idActor==-32043){
//				String infoalert="Đăng ký thành công. Dưới 18 tuổi chỉ được chơi 3h mỗi ngày";
				String infoalert="Đăng ký thành công";
				String cmnd=message.dis.readUTF().trim();
//				if(cmnd.equals("")){
//					infoalert="Cmnd không hợp lệ";
//					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
//					return;
//				}
				if(cmnd.equals("")){
					infoalert="Số điện thoại không hợp lệ";
					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
					return;
				}
				String ngaycap="";//message.dis.readUTF().trim();
//				if(ngaycap.equals("")){
//					infoalert="Ngày cấp không hợp lệ";
//					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
//					return;
//				}
				String noicap="";//message.dis.readUTF();
//				if(noicap.equals("")){
//					infoalert="Nơi cấp không hợp lệ";
//					session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
//					return;
//				}
				session.cmnd=cmnd;
				session.ngaycap=ngaycap;
				session.noicap=ngaycap;
				String info=session.hoten+":"+session.diachi+":"+session.cmnd+":"+session.ngaycap+":"+session.noicap;
				Database.instance.addInfoAcountDangKy(session.username,info,session.ngaysinh, session.userID);
				session.sendMessage(MessageCreator.createServerAlertMessage(infoalert, ""));
			}
			break;
		/*case Client2ServerCommand.CMD_POPUP:
			int idActor=message.dis.readShort();
			int idpopup=message.dis.readByte();
			String text="";
			byte ok=0;// mac dinh la ok cho cac ban client cu
			text=message.dis.readUTF();
			ok=message.dis.readByte();
			if(ok==1){
				Message m = new Message(Client2ServerCommand.REQUEST_REGISTER);
				m.dos.writeUTF(session.unameReg);// ban moi
				m.dos.writeBoolean(session.available);
				m.dos.writeUTF(session.syntax);
				m.dos.writeUTF(session.centerReg);
				session.sendMessage(m);
			}
			break;*/
		}
	}
	public void doRegister(){
		
	}
	private void sendKey(Session s){
		try {
			byte[] key = new byte[1];
			Random rnd = new Random();
			rnd.nextBytes(key);
			Message m = new Message(CMD_SERVER.GET_KEY);
			m.dos.writeByte(key.length);
			m.dos.write(key);
			s.sendMessage(m);
//			System.out.println("GUI THONG TIN KEY");
//			s.doSendMsg(m);
			for (int i = 0; i < key.length-1; i++){
				key[i + 1] ^= key[i];
			}
			s.setKey(key);
		} catch (Exception e) {
		}
	}
	static byte MAX_ANIMAL=9;
	public static byte headerHorse[][][];// 0-ngua, 1 trau,2 cop,3 soi, 4 hac,5 phuong hoang
	public static byte dataHorse[][];// 0-ngua, 1 trau,2 cop,3 soi, 4 hac, 5 phuong hoang,6- tuan loc
	public static void loadImgHorse(){
		FileInputStream fis=null;
		DataInputStream dis=null;
		try {
			// doc data truoc
			String urlHeader[]={
					"map/horse/ngua_data","map/trau/ngua_data"
					,"map/cop/ngua_data","map/soi/ngua_data"
					,"map/hac/ngua_data","map/ph/phlua/phuonghoang_data","map/hactho/ngua_data"
					,"map/tuanloc/tuanloc_data","map/ph/phbang/phuonghoang_data"
			};
			dataHorse=new byte[MAX_ANIMAL][];
			headerHorse=new byte[MAX_ANIMAL][][];
			for(int i=0;i<MAX_ANIMAL;i++){
				fis=new FileInputStream(urlHeader[i]);
				dis=new DataInputStream(fis);
				dataHorse[i]=new byte[dis.available()];
				dis.read(dataHorse[i], 0,dataHorse[i].length);
				int nPalate[]={4,1,1,1,1,1,1,1,1,1};
//				int nPalate[]={1,1,1,1,1,2,1};
				headerHorse[i]=new byte[nPalate[i]][];
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				String urlData[]={
						"map/horse/ngua","map/trau/ngua"
						,"map/cop/ngua","map/soi/ngua"
						,"map/hac/ngua","map/ph/phlua/phuonghoang","map/hactho/ngua"
						,"map/tuanloc/tuanloc","map/ph/phbang/phuonghoang"
				};
				for(int j=0;j<headerHorse[i].length;j++){
					fis=new FileInputStream(urlData[i]+j+"_header");
					dis=new DataInputStream(fis);
					headerHorse[i][j]=new byte[dis.available()];
					dis.read(headerHorse[i][j], 0, headerHorse[i][j].length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("LOI LOAD HINH HORSE");
		}finally{
			try {
				dis.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
			try {
				fis.close();
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
	}
	private void doSendIconPotion(Session s,Message message){
	}
	private void doSendWeaponeData(Session session, Message message) {
		try {
			int type=message.dis.readByte();
			int typeItem=message.dis.readByte();
			int style=message.dis.readByte();
			int color=message.dis.readByte();
//			session.sendMessage(MessageCreator.createCharWeaponeData(type, typeItem, style, color));
		} catch (Exception e) {
		}		
	}

}
