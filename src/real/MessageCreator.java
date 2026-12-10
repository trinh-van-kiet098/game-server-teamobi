/**
 * 
 */
package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.LoginHandler;
import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;
import util.Util5L;
import data.CharInfo;
import data.CharThiDau;
import data.ChienTruongBang;
import data.DataGame;
import data.InfoQuestTemplate;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.Location;
import data.NameOptionItem;
import data.Pet;
import data.QuestTemplate;
import data.Text;
import data.Data_Map_Luyen_Cong;
import data.TradeInfo;


public class MessageCreator {
	public static final byte NAP_TIEN = 0;
	 public static final byte TEN_CLAN = 1;
	public static final int OK_HUY_BAN_BE = 0;
	
	
	public static final int OK_CONFIRM_ACOUNT = 10;
	public static final int OK_CONFIRM_PB = 20;
	public static final int OK_CONFIRM_PB_PT = 21;
	public static final int OK_CONFIRM_MEMBER_PB = 22;
	public static final int OK_CHANGE_HAIR = 100;
	public static final int OK_CONFIRM_CREATE_CLAN = 23;
	public static final int OK_CONFIRM_DISBAND_CLAN = 24;
	
	public static final int OK_CONFIRM_CHOI_TIEP_LAT_HINH=25;
	public static final int OK_CONFIRM_JOIN_NHS=26;
	public static final int OK_CONFIRM_MO_RONG_HANH_TRANG=27;
	public static final int OK_CONFIRM_CHUYEN_HOA_ITEM = 28;
	public static final int OK_CONFIRM_COMPLETE_UPGRADE = 29;
	public static final int OK_CONFIRM_GIAM_DINH_PP = 30;
	public static final int OK_CONFIRM_CAI_TAO_PP = 31;
	public static final int OK_CONFIRM_DK_SINH_TU_BY_KIM_BAI = 32;
	public static final int OK_CONFIRM_HS_BY_LUONG = 33;
	public static final int OK_CONFIRM_MO_RUONG_NGAY = 34;
	public static final int OK_CONFIRM_UNLOCK_ITEM = 35;
	public static final int OK_CONFIRM_MO_RONG_KHO = 36;
	public static final int OK_CONFIRM_CAI_TAO_PET = 37;
	public static final int OK_CONFIRM_TRIEU_TAP_LENH = 38;
	public static final int OK_CONFIRM_CRAFT_MANH_LUC_BAO = 40;//40-49
	public static final int OK_CONFIRM_HOC_SKILL_PET = 1200;//1200-1300
	
	public static final int OK_CONFIRM_CHUYEN_MAP_NGAY = 100; //100-300;
	public static final int OK_CONFIRM_VUT_ITEM=10000;// 10000 - 11000
	
	public static final int OK_CONFIRM_USE_ITEM_WEARING=20000;//20000-21000
	
	public static final int OK_CONFIRM_BAO_THU=21001;// 21001-210051
	public static final int OK_CONFIRM_NHUONG_QUYEN=21052;// 21052-21152
	
	public static final int OK_CONFIRM_JOIN_DAU_TRUONG_TU_DO=21153;// 
	public static final int OK_CONFIRM_UP_LEVEL_CLAN=21154;//
	public static final int OK_CONFIRM_OPEN_HANG_DONG=21156;//
	public static final int OK_CONFIRM_CHUYEN_KIM_CUONG=21157;//
	public static final int OK_CONFIRM_VIEW_INFO_GAME=21158;//
	public static final int OK_BUY_ITEM_MODEL=21159;//21159-21200
	
	public static final int OK_MO_RONG_TUI1=21201;
	public static final int OK_MO_RONG_TUI2=21202;
	
	public static final int OK_MUA_LUOT_PK=21203;
	public static final int OK_JOIN_VAN_TIEU_BANG=21204;
	
	public static final int OK_CONFIRM_CREATE_MANH_LUC_BAO=21205;//21205-21405
	
	public static final int OK_USE_UY_THAC_LENH=21406;
	public static final int OK_THONG_TIN_XO_SO=21407;
	
	public static final int OK_NANG_CAP_HUYEN_TINH=21408;
	public static final int OK_NANG_CAP_HUYEN_TINH_LOCK=21409;
	public static final int OK_TINH_LUYEN_DO_LUC_BAO=21410;
	public static final int OK_TAO_THU_CUOI=21411;
	public static final int OK_CHO_THU_AN=21412;
	public static final int OK_NANG_CAP_THU=21413;
	
	
	public static final short INFO_CLAN_SKILL = 1401; // 1401 - 1410
	public static final short ID_ITEM_CHEST_PK = 1411;
	public static final short NPC_UNLOCK_ITEM = 1412; // 1412-1499
	public static final short NPC_BAN_DO_CU = 1500; // mua lai item da ban
	public static final short OPEN_MAGIC_CHEST = 1600;//1601-1699
	public static final short ID_ITEM_SET = 1700;//1700-1705
	public static final short NPC_SELECT_ITEM_LB = 1706;
	public static final short NPC_NHAN_QUA_TOP_HW = 1707;//1707 - 1717
	public static final short NPC_NHAN_QUA_TOP_HW_2 = 1718;//1718-1719
	
	public static final short NPC_TANG_LUONG_CHO_NGUOI_KHAC = 1800;//1718-1719
	public static final short NPC_CREATE_BAN_DO = 1801;//1718-1719
	public static final short NPC_CREATE_BAN_DO_KHOA = 1802;//1718-1719
	
	
	// 0-any, 1-number, 2- pass
	public static byte TYPE_ANY=0;
	public static byte TYPE_NUMBER=3;
	public static byte TYPE_PASS=2;
//	public static byte TYPE_NUMBER=1;
	/**
	 * 
	 * @param idEff: id hieu ung
	 * @param timeExist: thoi gian ton tai con lai: -1 la lap lai, 0 = khong lap lai, chay xong la huy, >0 la het thoi gian nay thi Huy
	 * @param type: 0- tai 1 vi tri x y, 1-tai actor
	 * @param idActor: idactor bi tac dong <>32000
	 * @param x: eff tai x
	 * @param y: eff tai y
	 * @return
	 */
	public static Message createMsgDynamicNewEffect(int idEff,long timeExist,int type,int idActor,int x,int y,int cat, int paintTop,String pos){
//		System.out.println("vi tri gui: "+pos);
		Message m = new Message(CMD_SERVER.DYNAMIC_NEW_EFFECT);
		try {
			m.dos.writeByte(type);//0-eff tai cho,1-tai actor
			m.dos.writeShort(idEff);
			m.dos.writeShort(idActor);
			m.dos.writeInt((int)timeExist);	
			m.dos.writeShort(x*Map.size);
			m.dos.writeShort(y*Map.size);
			m.dos.writeByte(cat);
			m.dos.writeByte(paintTop);
			m.dos.writeByte(EffectManager.getStuneEff(idEff));
			m.dos.writeByte(1);//0-add,1-remove dung cho nhan vat
			m.dos.writeInt(0);// dam bay len neu co
			m.dos.writeByte(EffectManager.getLoopEff(idEff));
			m.dos.writeByte(EffectManager.getPaintActor(idEff));
			m.dos.writeByte(EffectManager.getCanUseSkill(idEff));
			m.dos.writeByte(EffectManager.getTimeWaitLoopEff(idEff));
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgDynamicNewEffect(int idEff,long timeExist,int type,int idActor,int x,int y,int cat, int paintTop){
		Message m = new Message(CMD_SERVER.DYNAMIC_NEW_EFFECT);
		try {
			m.dos.writeByte(type);//0-eff tai cho,1-tai actor
			m.dos.writeShort(idEff);
			m.dos.writeShort(idActor);
			m.dos.writeInt((int)timeExist);	
			m.dos.writeShort(x*Map.size);
			m.dos.writeShort(y*Map.size);
			m.dos.writeByte(cat);
			m.dos.writeByte(paintTop);
			m.dos.writeByte(EffectManager.getStuneEff(idEff));
			m.dos.writeByte(1);//0-add,1-remove dung cho nhan vat
			m.dos.writeInt(0);// dam bay len neu co
			m.dos.writeByte(EffectManager.getLoopEff(idEff));
			m.dos.writeByte(EffectManager.getPaintActor(idEff));
			m.dos.writeByte(EffectManager.getCanUseSkill(idEff));
			m.dos.writeByte(EffectManager.getTimeWaitLoopEff(idEff));
		} catch (Exception e) {
		}
		return m;
	}
	//////////////
	
	
	public static Message createMsgDynamicNewEffect(int idEff,long timeExist,int type,int idActor,int x,int y,int cat, int paintTop,int dam){
		Message m = new Message(CMD_SERVER.DYNAMIC_NEW_EFFECT);
		try {
			m.dos.writeByte(type);//0-eff tai cho,1-tai actor
			m.dos.writeShort(idEff);
			m.dos.writeShort(idActor);
			m.dos.writeInt((int)timeExist);	
			m.dos.writeShort(x*Map.size);
			m.dos.writeShort(y*Map.size);
			m.dos.writeByte(cat);
			m.dos.writeByte(paintTop);
			m.dos.writeByte(EffectManager.getStuneEff(idEff));
			m.dos.writeByte(1);//0-add,1-remove dung cho nhan vat
			m.dos.writeInt(dam);// dam bay len neu co
			m.dos.writeByte(EffectManager.getLoopEff(idEff));
			m.dos.writeByte(EffectManager.getPaintActor(idEff));
			m.dos.writeByte(EffectManager.getCanUseSkill(idEff));
			m.dos.writeByte(EffectManager.getTimeWaitLoopEff(idEff));
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createXPMessage(Char p, long dxp,String pcExpFly) throws IOException {
		Message m = new Message(CMD_SERVER.SET_XP);
		m.dos.writeShort(p.id);
		m.dos.writeShort(p.lvDetail.percent);
		m.dos.writeInt((int)dxp);
		m.dos.writeUTF(pcExpFly);
		return m;
	}
	
	
//	public static Message createDynamicNPC(String name0, short ID0, short idImg0, short x0,
//			short y0, short wimg0, short himg0, byte nFrame0, byte typeLimit)
//	{
//		Message m = new Message(CMD.DYNAMIC_NPC);
//		try {
//			m.dos.writeUTF(name0);
//			m.dos.writeShort(ID0);
//			m.dos.writeShort(idImg0);
//			m.dos.writeShort(x0);
//			m.dos.writeShort(y0);
//			m.dos.writeShort(wimg0);
//			m.dos.writeShort(himg0);
//			m.dos.writeByte(nFrame0);
//			m.dos.writeByte(typeLimit);
//		} catch (Exception e) {
//			// TODO: handle exception
//		}
//		return m;
//	}
	
	/**
	 * 
	 * @param name0: Tên Npc
	 * @param idNpc: id Npc
	 * @param x0: Vị trí x Npc
	 * @param y0: Vị trí y Npc
	 * @param xBlock: Vị trí x bắt đầu chặn vùng đi
	 * @param yBlock: Vị trí y bắt đầu chặn vùng đi
	 * @param wBlock: Độ rộng vùng chặn
	 * @param hBlock: Độ cao vùng chặn
	 * @param idImage: Id hình của Npc trong data
	 * @param Npc_talk: Câu nói mặc định
	 * @param strNpc_type: Là thuộc loại Npc nào, ví dụ Npc giao tiếp
	 * @param typeFocus: 0 = KHONG CHO FOCUS, 1= CHO FOCUS
	 * @return
	 */
	public static Message createDynamicNPC(String name0, short idNpc, short x0,short y0,int xBlock,
			int yBlock, int wBlock, int hBlock, int idImage, String Npc_talk, String strNpc_type, int idIcon, int typeFocus)
	{
		Message m = new Message(CMD_SERVER.DYNAMIC_NPC);
		try {
			m.dos.writeByte(1);
			m.dos.writeUTF(name0);
			m.dos.writeUTF(Npc_talk);
			m.dos.writeUTF(strNpc_type);
			m.dos.writeShort(idNpc);
			m.dos.writeShort(x0);
			m.dos.writeShort(y0);
			m.dos.writeShort(xBlock);
			m.dos.writeShort(yBlock);
			m.dos.writeByte(wBlock);
			m.dos.writeByte(hBlock);
			byte [] data = DataGame.dataNpc[idImage];
			int lenght = data.length;
			m.dos.writeShort(lenght);
			for(int i=0; i< lenght; i++)
			{
				m.dos.writeByte(data[i]);
			}
			m.dos.writeShort(DataGame.ID_NPC+ idImage);
			m.dos.writeShort(DataGame.ID_ICON_NPC+ idIcon);
			m.dos.writeByte(typeFocus);
//			Cout.Debug("Npc: "+ name0+"- id: "+ idNpc+". x = "+x0+". y0 = "+ y0+". xBlock: "+ xBlock+". ybloack: "+yBlock+". Mang byte : "+ lenght);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		return m;
	}
	public static Message createDynamicNPC(NpcInfo npc/*String name0, short idNpc, short x0,short y0,int xBlock,
			int yBlock, int wBlock, int hBlock, int idImage, String Npc_talk, String strNpc_type, int idIcon, int typeFocus*/)
	{
		
		/*npc.stName[i],(short) npc.idNpc[i],
		(short)npc.x[i],(short)npc.y[i],(short)npc.xblock[i],
		(short)npc.yblock[i],(byte)npc.wblock[i],(byte)npc.hblock[i],
		(short)npc.idImage[i], npc.stTalk[i], npc.stButton[i], 
		npc.idIconImage[i],npc.typeFocus[i])*/
		Message m = new Message(CMD_SERVER.DYNAMIC_NPC);
		try {
			
			m.dos.writeByte(npc.stName.length);
			for(int i=0;i<npc.stName.length;i++){
				String name0=npc.stName[i];
				short idNpc=(short) npc.idNpc[i];
				short x0=(short)npc.x[i];
				short y0=(short)npc.y[i];
				int xBlock=(byte)npc.xblock[i];
				int yBlock=(byte)npc.yblock[i];
				int wBlock=(byte)npc.wblock[i];
				int hBlock=(byte)npc.hblock[i];
				int idImage=(short)npc.idImage[i];
				String Npc_talk=npc.stTalk[i];
				String strNpc_type=npc.stButton[i];
				int idIcon=npc.idIconImage[i];
				int typeFocus=npc.typeFocus[i];
				m.dos.writeUTF(name0);
				m.dos.writeUTF(Npc_talk);
				m.dos.writeUTF(strNpc_type);
				m.dos.writeShort(idNpc);
				m.dos.writeShort(x0);
				m.dos.writeShort(y0);
				m.dos.writeShort(xBlock);
				m.dos.writeShort(yBlock);
				m.dos.writeByte(wBlock);
				m.dos.writeByte(hBlock);
				byte [] data = DataGame.dataNpc[idImage];
				int lenght = data.length;
				m.dos.writeShort(lenght);
				for(int j=0; j< lenght; j++)
				{
					m.dos.writeByte(data[j]);
				}
				m.dos.writeShort(DataGame.ID_NPC+ idImage);
				m.dos.writeShort(DataGame.ID_ICON_NPC+ idIcon);
				m.dos.writeByte(typeFocus);
			}
//			Cout.Debug("Npc: "+ name0+"- id: "+ idNpc+". x = "+x0+". y0 = "+ y0+". xBlock: "+ xBlock+". ybloack: "+yBlock+". Mang byte : "+ lenght);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		return m;
	}
	public static Message createServerNotifyWhite(String message){
		Message m = new Message(CMD_SERVER.NOTIFY_INFO);
		try {
			m.dos.writeUTF(message);
			m.dos.writeByte(0);
			
		} catch (Exception e) {
			// TODO: handle exception
		}
		return m;
	}
	
	public static Message createServerNotifyYellow(String message){
		Message m = new Message(CMD_SERVER.NOTIFY_INFO);
		try {
			m.dos.writeUTF(message);
			m.dos.writeByte(1);
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createListAlert(String caption,Vector<String> title,Vector<Vector<String>>sub){
		Message m = new Message(CMD_SERVER.LIST_ALERT);
		try {
			m.dos.writeUTF(caption);
			m.dos.writeByte(title.size());
			for(int i=0;i<title.size();i++){
				m.dos.writeUTF(title.get(i));
				m.dos.writeByte(sub.get(i).size());
				for(int j=0;j<sub.get(i).size();j++){
					m.dos.writeUTF(sub.get(i).get(j));
				}
			}
		} catch (Exception e) {
		}
		return m;
	}
	public static void createListAlert(String caption,Vector<InfoAlertSystem>info,Char player,int idIcon){
		if(info.size()==0)
			return;
		Message m = new Message(CMD_SERVER.LIST_ALERT);
		try {
			m.dos.writeUTF(caption);
			m.dos.writeByte(info.size());
			for(int i=0;i<info.size();i++){
				m.dos.writeUTF(info.get(i).title);
				m.dos.writeByte(info.get(i).option.size());
				for(int j=0;j<info.get(i).option.size();j++){
					m.dos.writeUTF(info.get(i).option.get(j));
				}
			}
			m.dos.writeShort(idIcon);// idicon can ve
			player.sendMessage(m);
		} catch (Exception e) {
		}
	}
	public static Message CreateServerAlertBaotri(String info,int timeCount){
		Message msg=new Message(CMD_SERVER.CMD_BAO_TRI);
		try {
			msg.dos.writeUTF(info);
			msg.dos.writeByte(timeCount);
		} catch (Exception e) {
		}
		return msg;
	}
	public static Message createServerAlertMessage(String info,
			String url) {
		Message msg=new Message(CMD_SERVER.SERVER_MESSAGE);
		try {
			msg.dos.writeUTF(info);
			msg.dos.writeUTF(url);
		} catch (Exception e) {
		}
		return msg;
	}

	public static Message createServerInfoMessage() {
		return null;
	}
//	public static int indexHead=0;
	public static Message createCharWearingMessage(Char p) {
		Message m=new Message(CMD_SERVER.CHAR_WEARING);
		try {
			m.dos.writeShort(p.id);
			short[]id_part=p.getArrayPart();
			m.dos.writeByte(id_part.length);
			
			for(int i=0;i<id_part.length;i++){
				/*if(i==1)
					m.dos.writeShort(Char.testPart[p.classID][0]);
				else if(i==2)
					m.dos.writeShort(Char.testPart[p.classID][1]);
				else*/
//				if(i==0/*&&TeamServer.isServerLocal()*/){
//					m.dos.writeShort(Char.HEAD_NEW[p.classID][indexHead]);
//				}else
				m.dos.writeShort(id_part[i]);
			}
//			indexHead=(indexHead+1)%6;
			// gui danh sach item wearing ve cho client
			m.dos.writeByte(p.allItem[Char.PLACE_WEARING].length);
			for(int i=0;i<p.allItem[Char.PLACE_WEARING].length;i++){
				Actor it=p.allItem[Char.PLACE_WEARING][i];
				if(it==null){
					m.dos.writeByte(-1);// id=-1
				}else {
					m.dos.writeByte(it.id);
					m.dos.writeByte(it.getCharClass());
					m.dos.writeShort(it.getLevel());
					m.dos.writeUTF(it.getNameSend2Client());
					m.dos.writeByte(it.getPlus());
					m.dos.writeShort(it.getIDIcon());
					m.dos.writeByte(it.getColorItem());
					m.dos.writeByte(it.getItemTemplate().type);
//					System.out.println("TYPEITEM: "+it.getItemTemplate().type);
					Hashtable<Short, ItemOption>alloption=it.getAllOption();
					int size = alloption.size();
					if(it.SoLanCoTheRandom() > 0)
						size++;
					m.dos.writeByte(size);
					for (ItemOption option : alloption.values()) {
						int idname=option.getIDname();
						if(p.getSession().isVersion280()){
							if(idname==NameOptionItem.NO&&p.isKichHoatNo())
								m.dos.writeShort(NameOptionItem.NO_KICH_HOAT);
							else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
								m.dos.writeShort(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
							else
								m.dos.writeShort(option.getIDname());
						}else{
						
							if(idname==NameOptionItem.NO&&p.isKichHoatNo())
								m.dos.writeByte(NameOptionItem.NO_KICH_HOAT);
							else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
								m.dos.writeByte(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
							else
								m.dos.writeByte(option.getIDname());
						}
						
						m.dos.writeByte(option.getIdColor());
						m.dos.writeInt(option.getValue()+option.getValuePlus(p.allItem[Char.PLACE_WEARING][i].getPlus(),p.allItem[Char.PLACE_WEARING][i].isPhiPhong(),p.allItem[Char.PLACE_WEARING][i].getColorItem()
								,p.allItem[Char.PLACE_WEARING][i].getLevel(),p.allItem[Char.PLACE_WEARING][i].isPetAttack(),p.allItem[Char.PLACE_WEARING][i],option.getValue()));
						int vl2=option.getValue2();
						if(vl2>0)
							vl2+=option.getValuePlus(p.allItem[Char.PLACE_WEARING][i].getPlus(),p.allItem[Char.PLACE_WEARING][i].isPhiPhong(),p.allItem[Char.PLACE_WEARING][i].getColorItem(),
									p.allItem[Char.PLACE_WEARING][i].getLevel(),p.allItem[Char.PLACE_WEARING][i].isPetAttack(),p.allItem[Char.PLACE_WEARING][i],option.getValue2());
						m.dos.writeInt(vl2);
					}
					if(size > alloption.size()){
						if(p.getSession().isVersion280()){
							m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
						}else{
							m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
						}
						m.dos.writeByte(Item.COLOR_ITEM_RED);
						m.dos.writeInt(it.SoLanCoTheRandom());
						m.dos.writeInt(0);
					}
					m.dos.writeByte(it.getItemTemplate().type);
				}
			}
			m.dos.writeUTF(p.charname);
			m.dos.writeInt(p.getHp());
			m.dos.writeInt(p.getMaxHp());
			m.dos.writeInt(p.getMp());
			m.dos.writeInt(p.getMaxMp());
			m.dos.writeShort(p.getIdEffVuKhi());
		} catch (Exception e) {
//			e.printStackTrace();
		}
		return m;
	}
	public static Message createCharWearingMessage(Char p,Char pView) {
		Message m=new Message(CMD_SERVER.CHAR_WEARING);
		try {
			m.dos.writeShort(p.id);
			short[]id_part=p.getArrayPart();
			m.dos.writeByte(id_part.length);
			
			for(int i=0;i<id_part.length;i++){
				/*if(i==1)
					m.dos.writeShort(Char.testPart[p.classID][0]);
				else if(i==2)
					m.dos.writeShort(Char.testPart[p.classID][1]);
				else*/
//				if(i==0/*&&TeamServer.isServerLocal()*/){
//					m.dos.writeShort(Char.HEAD_NEW[p.classID][indexHead]);
//				}else
				m.dos.writeShort(id_part[i]);
			}
//			indexHead=(indexHead+1)%6;
			// gui danh sach item wearing ve cho client
			m.dos.writeByte(p.allItem[Char.PLACE_WEARING].length);
			for(int i=0;i<p.allItem[Char.PLACE_WEARING].length;i++){
				Actor it=p.allItem[Char.PLACE_WEARING][i];
				if(it==null){
					m.dos.writeByte(-1);// id=-1
				}else {
					m.dos.writeByte(it.id);
					m.dos.writeByte(it.getCharClass());
					m.dos.writeShort(it.getLevel());
					m.dos.writeUTF(it.getNameSend2Client());
					m.dos.writeByte(it.getPlus());
					m.dos.writeShort(it.getIDIcon());
					m.dos.writeByte(it.getColorItem());
					m.dos.writeByte(it.getItemTemplate().type);
//					System.out.println("TYPEITEM: "+it.getItemTemplate().type);
					Hashtable<Short, ItemOption>alloption=it.getAllOption();
					int size = alloption.size();
					if(it.SoLanCoTheRandom() > 0)
						size++;
					m.dos.writeByte(size);
					for (ItemOption option : alloption.values()) {
						int idname=option.getIDname();
						if(pView.getSession().isVersion280()){
							if(idname==NameOptionItem.NO&&p.isKichHoatNo())
								m.dos.writeShort(NameOptionItem.NO_KICH_HOAT);
							else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
								m.dos.writeShort(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
							else
								m.dos.writeShort(option.getIDname());
						}else{
						
							if(idname==NameOptionItem.NO&&p.isKichHoatNo())
								m.dos.writeByte(NameOptionItem.NO_KICH_HOAT);
							else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
								m.dos.writeByte(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
							else
								m.dos.writeByte(option.getIDname());
						}
						
						m.dos.writeByte(option.getIdColor());
						m.dos.writeInt(option.getValue()+option.getValuePlus(p.allItem[Char.PLACE_WEARING][i].getPlus(),p.allItem[Char.PLACE_WEARING][i].isPhiPhong(),p.allItem[Char.PLACE_WEARING][i].getColorItem()
								,p.allItem[Char.PLACE_WEARING][i].getLevel(),p.allItem[Char.PLACE_WEARING][i].isPetAttack(),p.allItem[Char.PLACE_WEARING][i],option.getValue()));
						int vl2=option.getValue2();
						if(vl2>0)
							vl2+=option.getValuePlus(p.allItem[Char.PLACE_WEARING][i].getPlus(),p.allItem[Char.PLACE_WEARING][i].isPhiPhong(),p.allItem[Char.PLACE_WEARING][i].getColorItem(),
									p.allItem[Char.PLACE_WEARING][i].getLevel(),p.allItem[Char.PLACE_WEARING][i].isPetAttack(),p.allItem[Char.PLACE_WEARING][i],option.getValue2());
						m.dos.writeInt(vl2);
					}
					if(size > alloption.size()){
						if(pView.getSession().isVersion280()){
							m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
						}else{
							m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
						}
						m.dos.writeByte(Item.COLOR_ITEM_RED);
						m.dos.writeInt(it.SoLanCoTheRandom());
						m.dos.writeInt(0);
					}
					m.dos.writeByte(it.getItemTemplate().type);
				}
			}
			m.dos.writeUTF(p.charname);
			m.dos.writeInt(p.getHp());
			m.dos.writeInt(p.getMaxHp());
			m.dos.writeInt(p.getMp());
			m.dos.writeInt(p.getMaxMp());
			m.dos.writeShort(p.getIdEffVuKhi());
		} catch (Exception e) {
//			e.printStackTrace();
		}
		return m;
	}
	// xoa 1 item dong thoi dung de cap nhat lai so xu so luong cua nhan vat
	public static Message DeleteItem(Actor item, Char player)
	{
		Message m = new Message(CMD_SERVER.CHAR_INVENTORY);
		try {
			m.dos.writeByte(3);
			if(item==null){
				m.dos.writeByte(-1);
				m.dos.writeByte(Actor.CAT_ITEM);
			}else{
				m.dos.writeByte(item.id);
				m.dos.writeByte(item.getCattalory());
			}
			m.dos.writeLong(player.getxu());
			m.dos.writeInt(player.getLuong());
			m.dos.writeInt(player.getHoatLuc());
		} catch (Exception e) {
		}
		return m;
	}
	public static Message updateInfoItem(Actor ac, Char player)
	{
		Message m = new Message(CMD_SERVER.CHAR_INVENTORY);
		try {
			m.dos.writeByte(2);
			m.dos.writeShort(ac.id);
			m.dos.writeByte(ac.getCattalory());
			m.dos.writeShort(ac.getLevel());
			m.dos.writeByte(ac.getCharClass());
			m.dos.writeUTF(ac.getNameSend2Client());
			m.dos.writeByte(ac.getLock());
			m.dos.writeByte(ac.getPlus());
			m.dos.writeShort(ac.getIDIcon());
			m.dos.writeByte(ac.getColorItem());
			m.dos.writeBoolean(ac.cantrade());
			m.dos.writeBoolean(ac.canSell());
			m.dos.writeInt(ac.getPriceSellstore());
			m.dos.writeInt(ac.getQuantity());
			Hashtable<Short, ItemOption> option=ac.getAllOption();
			int size = option.size();
			if(ac.SoLanCoTheRandom() > 0)
				size++;
			m.dos.writeByte(size);
			for (ItemOption itoption : option.values()) {
				if(player.getSession().isVersion280()){
					m.dos.writeShort(itoption.getIDname());
				}else {
					m.dos.writeByte(itoption.getIDname());
				}
				m.dos.writeByte(itoption.getIdColor());
				m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
				int vl2=itoption.getValue2();
				if(vl2>0)
					vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
				m.dos.writeInt(vl2);
//				m.dos.writeInt(itoption.getValue2());
			}
			if(size > option.size()){
				if(player.getSession().isVersion280()){
					m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
				}else{
					m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
				}
				m.dos.writeByte(Item.COLOR_ITEM_RED);
				m.dos.writeInt(ac.SoLanCoTheRandom());
				m.dos.writeInt(0);
			}
			m.dos.writeByte(ac.getItemTemplate().type);
		} catch (Exception e) {
			// TODO: handle exception
		}
		return m;
	}
	// add new item vao hanh trang
	public static Message addnewItem(Actor ac, Char player)
	{
		Message m = new Message(CMD_SERVER.CHAR_INVENTORY);
		try {
			m.dos.writeByte(1);
			m.dos.writeShort(ac.id);
			m.dos.writeByte(ac.getCattalory());
			m.dos.writeShort(ac.getLevel());
			m.dos.writeByte(ac.getCharClass());
			m.dos.writeUTF(ac.getNameSend2Client());
			m.dos.writeByte(ac.getLock());
			m.dos.writeByte(ac.getPlus());
			m.dos.writeShort(ac.getIDIcon());
			m.dos.writeByte(ac.getColorItem());
			m.dos.writeBoolean(ac.cantrade());
			m.dos.writeBoolean(ac.canSell());
			m.dos.writeInt(ac.getPriceSellstore());
			m.dos.writeInt(ac.getQuantity());
			Hashtable<Short, ItemOption> option=ac.getAllOption();
			int size = option.size();
			if(ac.SoLanCoTheRandom() > 0)
				size++;
			m.dos.writeByte(size);
			for (ItemOption itoption : option.values()) {
				if(player.getSession().isVersion280()){
					m.dos.writeShort(itoption.getIDname());
				}else
					m.dos.writeByte(itoption.getIDname());
				m.dos.writeByte(itoption.getIdColor());
				m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
				int vl2=itoption.getValue2();
				if(vl2>0)
					vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
				m.dos.writeInt(vl2);
//				m.dos.writeInt(itoption.getValue2()+itoption.getValuePlus(ac.getPlus()));
			}
			if(size > option.size()){
				if(player.getSession().isVersion280()){
					m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
				}else{
					m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
				}
				m.dos.writeByte(Item.COLOR_ITEM_RED);
				m.dos.writeInt(ac.SoLanCoTheRandom());
				m.dos.writeInt(0);
			}
			m.dos.writeByte(ac.getItemTemplate().type);
		} catch (Exception e) {
		}
		return m;
	}
//	public static Message createMsgShop(String nameShop,int idNpc, Char player, Vector<Item>itemSell){
//		Message m = new Message(CMD.NPC_INFO);
//		try {
//			m.dos.writeByte(0);
//			Vector<Actor>inventory=player.getAllItemInentory();
//			m.dos.writeShort(inventory.size());
//			for(int i=0;i<inventory.size();i++)
//			{
//				Actor ac= inventory.get(i);
//				m.dos.writeShort(ac.id);
//				m.dos.writeByte(ac.cat);
//				m.dos.writeUTF(ac.getName());
//				m.dos.writeByte(ac.getLock());
//				m.dos.writeByte(ac.getPlus());
//				m.dos.writeShort(ac.getIDIcon());
//				m.dos.writeByte(ac.getColorItem());
//				
//				m.dos.writeBoolean(ac.cantrade());
//				m.dos.writeBoolean(ac.canSell());
//				m.dos.writeInt(ac.getPriceSell());
//				m.dos.writeInt(ac.getQuantity());
//				Hashtable<Short, ItemOption> option=ac.getAllOption();
//				m.dos.writeByte(option.size());
//				for (ItemOption itoption : option.values()) {
//					m.dos.writeByte(itoption.getIDname());
//					m.dos.writeByte(itoption.getIdColor());
//					m.dos.writeInt(itoption.getValue());
//					m.dos.writeInt(itoption.getValue2());
//				}
//			}
//			m.dos.writeLong(player.xu);
//			m.dos.writeLong(player.luong);
//			m.dos.writeInt(player.luongkhoa);
//		} catch (Exception e) {
//			// TODO: handle exception
//		}
//		return m;
//	}
	// cap nhat toan bo hanh trang
	public static Message createCharInventoryMessage(Char player,String pos) {
//		System.out.println("createCharInventoryMessage: "+pos);
		Message m = new Message(CMD_SERVER.CHAR_INVENTORY);
		try {
			m.dos.writeByte(0);
			Vector<Actor>inventory=player.getAllItemInentory();
			m.dos.writeShort(inventory.size());
			for(int i=0;i<inventory.size();i++)
			{
				Actor ac= inventory.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option=ac.getAllOption();
				int size = option.size();
				if(ac.SoLanCoTheRandom() > 0)
					size++;
				m.dos.writeByte(size);
				for (ItemOption itoption : option.values()) {
					if(player.getSession().isVersion280()){
						m.dos.writeShort(itoption.getIDname());
					}else{
						m.dos.writeByte(itoption.getIDname());
					}
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2=itoption.getValue2();
					if(vl2>0)
						vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
//					m.dos.writeInt(itoption.getValue2()+itoption.getValuePlus(ac.getPlus()));
				}
				if(size > option.size()){
					if(player.getSession().isVersion280()){
						m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
					}else{
						m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
					}
					m.dos.writeByte(Item.COLOR_ITEM_RED);
					m.dos.writeInt(ac.SoLanCoTheRandom());
					m.dos.writeInt(0);
				}
				m.dos.writeByte(ac.getItemTemplate().type);
			}
			m.dos.writeLong(player.getxu());
			m.dos.writeInt(player.getLuong());
			m.dos.writeInt(player.getHoatLuc());
//			Cout.Debug("GUI HANH TRANG VE NE");
		} catch (Exception e) {
		}
		return m;
	}

	public static Message createMsgMonsterTemplate(Session s) {
		// gui thong tin monster template ve cho nay
		Message m=new Message(CMD_SERVER.MONSTER_TEMPLATE);
		try {
			m.dos.writeShort(Map.monsterTemplates.size());
//			System.out.println("SO LUONG MONSTER TEMPLATE GUI VE "+Map.monsterTemplates.size());
			for (MonsterTemplate mons : Map.monsterTemplates.values()) {
				m.dos.writeUTF(mons.name);
				m.dos.writeShort(mons.id);
				m.dos.writeShort(mons.idImg);
				m.dos.writeByte(mons.typeMove);
				m.dos.writeShort(mons.idEff);
				m.dos.writeByte(mons.idShadow);
				if(s.isVersion284()){
					byte[][][] fattack=mons.getFrameAttack();
					m.dos.writeByte(fattack.length);// tong so skill
					for(int i=0;i<fattack.length;i++){
						m.dos.writeByte(fattack[i].length);// tong so huong tan cong
						for(int j=0;j<fattack[i].length;j++){
							m.dos.writeByte(fattack[i][j].length);// so frame tan cong cua huong j cua skill i
							m.dos.write(fattack[i][j]);
						}
					}
				}
			}
			m.dos.writeByte(Boss.bossIDTemplate.length);
			for(int i =0;i<Boss.bossIDTemplate.length;i++){
				m.dos.writeShort(Boss.bossIDTemplate[i]);
				m.dos.writeByte(Boss.bossSkill[i].length);
				for(byte j = 0;j<Boss.bossSkill[i].length;j++){
					short idSkill = Boss.bossSkill[i][j];
					m.dos.writeShort(idSkill);
					AnimationData data = AnimationData.hAniData.get(idSkill);
					if(data != null){
						m.dos.writeByte(data.dUp.length); // so anim cua skill
						for(int k = 0; k<data.dUp.length;k++){
							m.dos.writeByte(data.dUp[k].length);
							for(int l = 0;l<data.dUp[k].length;l++){
								m.dos.writeByte(data.dUp[k][l]);
							}
							for(int l = 0;l<data.dDown[k].length;l++){
								m.dos.writeByte(data.dDown[k][l]);
							}
						}
					}
				}
			}	
			// write so luong data treeinfo
//			m.dos.writeShort(DataGame.dataItemMap.size());
//			for(int i=0;i<DataGame.dataItemMap.size();i++){
//				 m.dos.writeByte(DataGame.dataItemMap.get(i).length);
//				 m.dos.write(DataGame.dataItemMap.get(i));
//			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	}
	
	public static Message createMsgItemTemplate(Session session, int type) {
		Message m=new Message(CMD_SERVER.ITEM_TEMPLATE_TABLE);
		try {
			int size=Map.All_ITEM_TEMPLATE.size();
			size=0;
			m.dos.writeShort(size);
			if(size>0){
				for (ItemTemplate item : Map.All_ITEM_TEMPLATE.values()) {
					m.dos.writeShort(item.idTemplate);
					m.dos.writeUTF(item.name);
					m.dos.writeUTF(item.decript);
					m.dos.writeByte(item.cat);
					m.dos.writeUTF(item.moneyType==0?Text.XU[TeamServer.language]:Text.LUONG[TeamServer.language]);// 0-xu,1-luong
					m.dos.writeByte(item.gender);// 2 la dung chung cho nam va nu
					m.dos.writeByte(item.type);
				}
			}
			size=NameOptionItem.ALL_NAME_OPTION_ITEM.size();
			if(session.isVersion280())
				m.dos.writeShort(size);
			else {
				if(size>255)
					size=255;
				m.dos.writeByte(size);
			}
			for(int i=0;i<size;i++){
				NameOptionItem item = NameOptionItem.ALL_NAME_OPTION_ITEM.get(i);
				m.dos.writeUTF(item.name);
				m.dos.writeByte(item.typeOption);
				m.dos.writeByte(item.idColor);
			}
			m.dos.writeByte(LoginHandler.INFO_AUTO_GET_ITEM.length);
			for(int i=0;i<LoginHandler.INFO_AUTO_GET_ITEM.length;i++){
				m.dos.writeUTF(LoginHandler.INFO_AUTO_GET_ITEM[i]);
			}
			for(int i=0;i<5;i++){
				m.dos.writeShort(TIME_DELAY_ATTACK[i]);
			}
			m.dos.writeShort(EffectManager.ID_EFF_DUY_TRI.length);
			for(int i=0;i<EffectManager.ID_EFF_DUY_TRI.length;i++){
				m.dos.writeShort(EffectManager.ID_EFF_DUY_TRI[i]);
				m.dos.writeByte(EffectManager.POS_EFF_DUY_TRI[i]);
			}
			m.dos.writeByte(Char.POS_ITEM_IN_EQUIP.length);
			for(int i=0;i<Char.POS_ITEM_IN_EQUIP.length;i++){
				m.dos.writeByte(Char.POS_ITEM_IN_EQUIP[i]);
			}
			m.dos.writeByte(Char.onOffThamdinh);
			// danh sach id cac hinh can remove
			// set idimage huy cho nay
			int s=0;
			if(session.lastTimeLogout>0&&session.lastTimeLogout<1535020944854l){
				s=idImageRmsRemove.length;
			}
			m.dos.writeShort(s);
			for(int i=0;i<s;i++){
				m.dos.writeInt(idImageRmsRemove[i]);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	}
	public static int idImageRmsRemove[]=new int[]{DataGame.ID_NPC+77};
//	public static short []TIME_DELAY_ATTACK={2000,500,1000,1500,1000};
	public static short []TIME_DELAY_ATTACK={1000,1000,1000,1000,1000};
	public static Message createAllNameText() {
		return null;
	}
	public static Message createMsgNewAcount(String uname,String pass){
		Message m = new Message(CMD_SERVER.COME_HOME_DIE_NEW_ACOUNT);
		try {
			m.dos.writeUTF(uname);
			m.dos.writeUTF(pass);
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createCharListMessage(int userID, int classid,int idpartHead,int idpartBody,int idpartLeg,int idpartVk,int selectGender) {
		Message m=new Message(CMD_SERVER.CHARLIST_FINISH_INTRO);
		try {
			m.dos.writeByte(classid);
			m.dos.writeShort(idpartHead);
			m.dos.writeShort(idpartBody);
			m.dos.writeShort(idpartLeg);
			m.dos.writeShort(idpartVk);
			m.dos.writeByte(selectGender);// 0- binh thg, 1 vao man hinh chon gioi tinh
			/*m.dos.writeByte(list.size());// số lượng char đang có
			for(int i=0;i<list.size();i++){
				Char c=list.get(i);
				m.dos.writeInt(c.charDBID);// iddb
				m.dos.writeUTF(c.charname);// tên
				m.dos.writeByte(c.classID);// clasid
				m.dos.writeShort(0);// head
				m.dos.writeShort(0);// body
				m.dos.writeShort(0);// leg
			}*/
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMainCharInfoMessage(Char p) {
		Message m=new Message(CMD_SERVER.MAIN_CHAR_INFO);
		try {
			m.dos.writeShort(p.id);
			m.dos.writeUTF(p.getName());
			m.dos.writeInt(p.getHp());
			m.dos.writeInt(p.getMaxHp());
			m.dos.writeInt(p.getMp());
			m.dos.writeInt(p.getMaxMp());
			m.dos.writeByte(p.getCharClass());
//			m.dos.writeByte(p.options.size());
			Vector<ItemOption>op=p.getAllOptionchar();
//			m.dos.writeByte(p.hOptions.size());
			m.dos.writeByte(op.size());
//			for(int i=0;i<p.options.size();i++){
//			for (ItemOption itoption : p.hOptions.values()) {
			for(int i=0;i<op.size();i++){
				ItemOption itoption=op.get(i);
				int idname=itoption.getIDname();
				if(p.getSession().isVersion280()){
					if(idname==NameOptionItem.NO&&p.isKichHoatNo())
						m.dos.writeShort(NameOptionItem.NO_KICH_HOAT);
					else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
						m.dos.writeShort(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
					else
					m.dos.writeShort(itoption.getIDname());
				}else{
					if(idname==NameOptionItem.NO&&p.isKichHoatNo())
						m.dos.writeByte(NameOptionItem.NO_KICH_HOAT);
					else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
						m.dos.writeByte(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
					else
					m.dos.writeByte(itoption.getIDname());
				}
				m.dos.writeByte(itoption.getIdColor());
				m.dos.writeInt(itoption.getValue());
				m.dos.writeInt(itoption.getValue2());
//				System.out.println(itoption.getNameOption()+" >> "+itoption.getValue());
			}
			m.dos.writeByte(p.skill.length);
			byte skill[]=new byte[p.skill.length];
			CharThiDau c=p.getCharThiDau();
			for(int i=0;i<skill.length;i++){
				skill[i]=(byte)(p.getLevelSkill(i)/*p.skill[i]+p.skillUp[i]*/);
				if(c!=null){
					skill[i]=(byte)(p.getLevelSkillByLevel(c.level, i));
//					System.out.println("vao day nha "+c.level+" "+skill[i]);
				}
			}
			m.dos.write(skill);
			
			m.dos.writeShort(p.lvDetail.lv);
			m.dos.writeShort(p.lvDetail.percent);
			// tra ten cac loai tien trong game ve
			int size = Text.NAME_MONEY.length;
			m.dos.writeByte(size);
			for(int i=0;i< size; i++)
			{
				m.dos.writeUTF(Text.NAME_MONEY[i]);
			}
			m.dos.writeByte(p.total_invent);
			m.dos.writeShort(p.base_point);
			m.dos.writeShort(p.skillPoint);
			
			m.dos.writeShort(p.suc_manh);
			m.dos.writeShort(p.linh_khi);
			m.dos.writeShort(p.sinh_khi);
			m.dos.writeShort(p.than_phap);
			m.dos.writeShort(p.idParty);
			byte[]dataCapcha=p.getImageCapcha();
			m.dos.writeShort(dataCapcha.length);
			if(dataCapcha.length>0)
				m.dos.write(dataCapcha);
			m.dos.writeByte(p.getSpeed());
			m.dos.writeByte(p.type_item_get_auto!=null?p.type_item_get_auto.length:0);
			for(int i=0;i<(p.type_item_get_auto!=null?p.type_item_get_auto.length:0);i++){
				m.dos.writeByte(p.type_item_get_auto[i]);
			}
			m.dos.writeShort(p.idClan);
			m.dos.writeShort(p.getIconClan());
			m.dos.writeByte(p.getRankClan());
			m.dos.writeUTF(p.getAliasNameClan());
			String infoClan[]=p.getListMenuOptionClan();
			m.dos.writeByte(infoClan.length);
			for(int i=0;i<infoClan.length;i++){
				m.dos.writeUTF(infoClan[i]);
			}
			m.dos.writeByte(p.quickSlot.length);
			for(int i=0;i<p.quickSlot.length;i++){
				m.dos.writeByte(p.quickSlot[i]);
			}
			m.dos.writeShort(p.getisBot());
			m.dos.writeBoolean(p.isPhiHanh());
			m.dos.writeShort(p.getIdPetUse());
			m.dos.writeShort(p.getIdPhiPhong());
			m.dos.writeByte(104);
			m.dos.write(p.getDxyPhiPhong());
			m.dos.writeByte(p.getIsAuto());
			m.dos.writeShort(p.getIdHorse());
			byte[]dxHorse=p.getDxHorse();
			m.dos.writeByte(dxHorse.length);
			if(dxHorse.length>0)
				m.dos.write(dxHorse);
			byte[]dyHorse=p.getDyHorse();
			m.dos.writeByte(dyHorse.length);
			if(dyHorse.length>0)
				m.dos.write(dyHorse);
			m.dos.writeShort(p.getHeadDynamic());// id toc bay
		} catch (Exception e) {
//			e.printStackTrace();
		}
		return m;
	}
	public static Message createMainCharInfoMessage(Char p,int isAuto) {
		Message m=new Message(CMD_SERVER.MAIN_CHAR_INFO);
		try {
			m.dos.writeShort(p.id);
			m.dos.writeUTF(p.getName());
			m.dos.writeInt(p.getHp());
			m.dos.writeInt(p.getMaxHp());
			m.dos.writeInt(p.getMp());
			m.dos.writeInt(p.getMaxMp());
			m.dos.writeByte(p.getCharClass());
//			m.dos.writeByte(p.options.size());
			m.dos.writeByte(p.hOptions.size());
//			for(int i=0;i<p.options.size();i++){
			for (ItemOption itoption : p.hOptions.values()) {
//				ItemOption itoption=p.options.get(i);
				int idname=itoption.getIDname();
				if(p.getSession().isVersion280()){
					if(idname==NameOptionItem.NO&&p.isKichHoatNo())
						m.dos.writeShort(NameOptionItem.NO_KICH_HOAT);
					else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
						m.dos.writeShort(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
					else
						m.dos.writeShort(itoption.getIDname());
				}else{
					
					if(idname==NameOptionItem.NO&&p.isKichHoatNo())
						m.dos.writeByte(NameOptionItem.NO_KICH_HOAT);
					else if(idname==NameOptionItem.THIEN_NGOAI_LUU_TINH&&p.isKichHoatThienNgoaiLuuTinh())
						m.dos.writeByte(NameOptionItem.THIEN_NGOAI_LUU_TINH_KICH_HOAT);
					else
						m.dos.writeByte(itoption.getIDname());
				}
				m.dos.writeByte(itoption.getIdColor());
				m.dos.writeInt(itoption.getValue());
				m.dos.writeInt(itoption.getValue2());
//				System.out.println(itoption.getNameOption()+" >> "+itoption.getValue());
			}
			m.dos.writeByte(p.skill.length);
			byte skill[]=new byte[p.skill.length];
			CharThiDau c=p.getCharThiDau();
			for(int i=0;i<skill.length;i++){
				skill[i]=(byte)(p.getLevelSkill(i)/*p.skill[i]+p.skillUp[i]*/);
				if(c!=null){
					skill[i]=(byte)(p.getLevelSkillByLevel(c.level, i));
				}
			}
			m.dos.write(skill);
			
			m.dos.writeShort(p.lvDetail.lv);
			m.dos.writeShort(p.lvDetail.percent);
			// tra ten cac loai tien trong game ve
			int size = Text.NAME_MONEY.length;
			m.dos.writeByte(size);
			for(int i=0;i< size; i++)
			{
				m.dos.writeUTF(Text.NAME_MONEY[i]);
			}
			m.dos.writeByte(p.total_invent);
			m.dos.writeShort(p.base_point);
			m.dos.writeShort(p.skillPoint);
			
			m.dos.writeShort(p.suc_manh);
			m.dos.writeShort(p.linh_khi);
			m.dos.writeShort(p.sinh_khi);
			m.dos.writeShort(p.than_phap);
			m.dos.writeShort(p.idParty);
			byte[]dataCapcha=p.getImageCapcha();
			m.dos.writeShort(dataCapcha.length);
			if(dataCapcha.length>0)
				m.dos.write(dataCapcha);
			m.dos.writeByte(p.getSpeed());
			m.dos.writeByte(p.type_item_get_auto!=null?p.type_item_get_auto.length:0);
			for(int i=0;i<(p.type_item_get_auto!=null?p.type_item_get_auto.length:0);i++){
				m.dos.writeByte(p.type_item_get_auto[i]);
			}
			m.dos.writeShort(p.idClan);
			m.dos.writeShort(p.getIconClan());
			m.dos.writeByte(p.getRankClan());
			m.dos.writeUTF(p.getAliasNameClan());
			String infoClan[]=p.getListMenuOptionClan();
			m.dos.writeByte(infoClan.length);
			for(int i=0;i<infoClan.length;i++){
				m.dos.writeUTF(infoClan[i]);
			}
			m.dos.writeByte(p.quickSlot.length);
			for(int i=0;i<p.quickSlot.length;i++){
				m.dos.writeByte(p.quickSlot[i]);
			}
			m.dos.writeShort(p.getisBot());
			m.dos.writeBoolean(p.isPhiHanh());
			m.dos.writeShort(p.getIdPetUse());
			m.dos.writeShort(p.getIdPhiPhong());
			m.dos.writeByte(104);
			m.dos.write(p.getDxyPhiPhong());
			m.dos.writeByte(isAuto);
			m.dos.writeShort(p.getIdHorse());
			byte[]dxHorse=p.getDxHorse();
			m.dos.writeByte(dxHorse.length);
			if(dxHorse.length>0)
				m.dos.write(dxHorse);
			byte[]dyHorse=p.getDyHorse();
			m.dos.writeByte(dyHorse.length);
			if(dyHorse.length>0)
				m.dos.write(dyHorse);
			m.dos.writeShort(p.getHeadDynamic());// id toc bay
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	}
	public static void createMsgResetData(Char p){
		Message m = new Message(CMD_SERVER.ADMIN_COMMAND);
		try {
			short listMap[]=null;
			if(p.getSession().isJ2ME()){
				for(int i=0;i<ID_CHANGE_TREE_MAP_JAVA.length;i++){
					if(ID_CHANGE_TREE_MAP_JAVA[i][0]==p.mapID){
						listMap=ID_CHANGE_TREE_MAP_JAVA[i];
						break;
					}
				}
			}
			if(listMap!=null){
				m.dos.writeByte(listMap.length);
				for(int i=0;i<listMap.length;i++){
					m.dos.writeShort(listMap[i]);
				}
			}else m.dos.writeByte(0);
			
		} catch (Exception e) {
		}
		p.sendMessage(m);
	}
	public static short ID_CHANGE_TREE_MAP_JAVA[][]={
		{0,8,41,42,43,44,45,51},
		{1,10,41,42,43,44,45,11,16},
		{2,52,41,42,43,44,45,51},
		{3,122,41,42,43,44,45,1,2},
		{4,121,41,42,43,44,45,10,11},
		{5,287,41,42,43,44,45},
		{6,10,41,42,43,44,45},
		{7,18,41,42,43,44,45},
		{8,48,41,42,43,44,45},
		{9,0,41,42,43,44,45},
		{10,8,41,42,43,44,45},
		{11,51,41,42,43,44,45},
		{12,8,41,42,43,44,45},
		{13,121,10,11},
		{14,122,10,11},
		{15,122,121},
		{16,257,261,300,298,272},
		{17,257,261,300,298,},
		{19,413,390,124,121},
		{20,123,2,158},
		{24,125,0,1,2,158},
		{25,206,207},
		{29,18,13,41,42,43,44,45},
		{32,261,287,293,294,295,296,298,299,300},
		{33,261,287,293,294,295,296,298,299,300},
		{45,123,0,1,2,158},
		{49,123,0,1,2,158},
		{56,8,41,42,43,44,45,52},
		{34,8,41,42,43,44,45},
		{58,50,41,42,43,44,45},
		{35,50,41,42,43,44,45},
		{60,121,10,11},
		{75,261,293,294,295,296,298,299,300,257},
		{80,11,10,121},
		{81,122,121,10,11},
		{82,121,122,10}
	};
	
	public static void createMapMessage(Char p) {
		if(p.isCharBot())
			return;
		createMsgResetData(p);
//		System.out.println("GUI CHUYEN MAP: "+p.getName());
		Message m = new Message(CMD_SERVER.CHANGE_MAP);
		try {
			m.dos.writeShort(p.mapID);
			m.dos.writeByte(p.x / 16);
			m.dos.writeByte(p.y / 16);
			m.dos.writeShort(p.map.mapIDLoadMap);
			if(p.map.mapId==Map.ID_CHAN_NUI_HANG_DONG){
				m.dos.writeUTF("Chân núi");
			}else
				m.dos.writeUTF(p.map.nameMap);
			byte byteMap[]= Map.idMapSend2Client.get((short)p.map.mapIDLoadMap);
			if(byteMap!=null){
				m.dos.writeShort(byteMap.length);
				m.dos.write(byteMap);
			}else {
				m.dos.writeShort(0);
			}
			int count = 0;
			for(int i = 0;i < p.map.localtionMap.size();i++){
				Location loca=p.map.localtionMap.get(i);
				if(p.onMapTranhDoatLanhTho()){
					if(loca.isAdded)
						count++;
				}else
					if(!loca.isAdded)
						count++;
			}
			m.dos.writeByte(/*p.map.localtionMap.size()*/count);
			for(int i=0;i<p.map.localtionMap.size();i++){
				Location loca=p.map.localtionMap.get(i);
				if(p.onMapTranhDoatLanhTho()){
					if(loca.isAdded){
						int pos[]=loca.getPosWayPoint();
						m.dos.writeShort(pos[0]);
						m.dos.writeShort(pos[1]);
						m.dos.writeUTF(loca.getNameMapOut());
					}
				}else{
					if(!loca.isAdded){
						int pos[]=loca.getPosWayPoint();
						m.dos.writeShort(pos[0]);
						m.dos.writeShort(pos[1]);
						m.dos.writeUTF(loca.getNameMapOut());
					}
				}
			}
			m.dos.writeBoolean(p.map.isMapLang());
			m.dos.writeByte(p.getIdRegion()+1);
			m.dos.writeByte(p.map.allKindTreeLayer1.size());
			for (TreeInfo tree : p.map.allKindTreeLayer1.values()) {
				m.dos.writeShort(tree.type+DataGame.ID_ITEM_MAP);
				byte data[]=DataGame.getByteImgTreeMap(p.getSession(), tree.type);
				m.dos.writeShort(data.length);
				if(data.length>0){
					m.dos.write(data);
				}
			}
//			int zoom=p.getSession().zoomLevel;
//			Vector<byte[]>imgMap=DataGame.imgBigMap.get(p.mapID).get(zoom-1);
			
			// size = 0 la ve bang tile, nguoc lai la ve bang Big Image Map 
			int size=0;//imgMap.size();
//			size=0;
			if(p.getSession().isJ2ME()||p.getSession().isVersion220()||p.getSession().isIphone()||p.getSession().isPC()||((p.getSession().isAndroid()||p.getSession().isAndroidStore())&&p.getSession().zoomLevel==1)){
				size=0;
			}
			m.dos.writeByte(size);
			if(p.map.mapIDLoadMap == 44){
				m.dos.writeInt(0xff06c3f9);// color
				m.dos.writeBoolean(true); // ve may
			}
			else {
				m.dos.writeInt(-1);
				m.dos.writeBoolean(false);
			}
//			for(int i=0;i<size;i++){
//				byte[]data=imgMap.get(i);
//				m.dos.writeInt(data.length);
//				m.dos.write(data);
//			}
			
//			m.dos.writeShort(p.map.allKindTree.size());
//			for(TreeInfo t: p.map.allKindTree.values()) {
//				// write thong tin tree info ve cho client
//				byte[]data=DataGame.dataItemMap.get(t.type);
//				m.dos.writeShort(t.type);
//				m.dos.writeShort(data.length);
//				m.dos.write(data);
//			}
			// gui thong tin cay ve cho client cho nay
			p.sendMessage(m);
//			System.out.println("GUI THONG TIN CHUYEN MAP");
		}catch (Exception e) {
			e.printStackTrace();
		}
	}
	/*public static Message createCharInventoryMessage(Char p, int i) {
		return null;
	}*/
	public static Message createMsgLoginOK(Char p) {
		return null;
	}

	public static void createMsgSkillInfo(Char p) {
		// TODO Auto-generated method stub
		
	}

	public static Message createCharInfo(Char p,Char charGet) {
		Message m=new Message(CMD_SERVER.CHAR_INFO);
		try {
//			System.out.println("THONG TIN CHAR "+p.charname);
			m.dos.writeShort(p.id);
			String name=p.getName();
			if(p.map!=null&&p.map!=null&&p.map.isMapDauTruongTuDo()&&(Map.isStartDauTruongTuDo())){// trong thoi gian mo dau truong tu do thi se ko hien ten
				name = MapSinhTu.nameInMap[p.classID][Map.r.nextInt(MapSinhTu.nameInMap.length)]+Util5L.getRandomMinMax(1,100);
//				name="dai_hiep_"+p.id;
			}
			if(p.map!=null&&p.map.isMapSinhTu() || p.map.mapId == 107){
				if(MapSinhTu.playerReg.get(p.charDBID)!=null)
					name = MapSinhTu.playerReg.get(p.charDBID).getTempName()+"_"+Map.r.nextInt(100);
				else name = "dai_hiep_"+p.id;
			}
			m.dos.writeUTF(name);
			m.dos.writeInt(p.getHp());
			m.dos.writeInt(p.getMaxHp());
			m.dos.writeByte(p.classID);// clasid
			short[]id_part=p.getArrayPart();
			m.dos.writeByte(id_part.length);
			for(int i=0;i<id_part.length;i++){
				m.dos.writeShort(id_part[i]);
			}
			m.dos.writeShort(p.getisBot());
			m.dos.writeInt(p.getMp());
			m.dos.writeInt(p.getMaxMp());
			m.dos.writeBoolean(charGet.canFocus(p));
			m.dos.writeByte(p.getTypePk());
			int idparty=p.getIdPartyWithFriend(charGet);
			m.dos.writeShort(idparty);
			m.dos.writeShort(p.lvDetail.lv);
			m.dos.writeBoolean(charGet.canFight(p));
			m.dos.writeByte(p.getSpeed());
			
			m.dos.writeShort(p.idClan);
			m.dos.writeShort(p.getIconClan());
			m.dos.writeByte(p.getRankClan());
			m.dos.writeUTF(p.getAliasNameClan());
			m.dos.writeBoolean(p.isPhiHanh());
			m.dos.writeShort(p.getIdPetUse());
			m.dos.writeShort(p.getIdPhiPhong());
			m.dos.writeByte(104);
			m.dos.write(p.getDxyPhiPhong());
			
			m.dos.writeShort(p.getIdHorse());
			byte[]dxHorse=p.getDxHorse();
			m.dos.writeByte(dxHorse.length);
			if(dxHorse.length>0)
				m.dos.write(dxHorse);
			byte[]dyHorse=p.getDyHorse();
			m.dos.writeByte(dyHorse.length);
			if(dyHorse.length>0)
				m.dos.write(dyHorse);
			m.dos.writeShort(p.getHeadDynamic());// id toc bay
		} catch (Exception e) {
//			e.printStackTrace();
		}
		return m;
	}

	public static Message createMsgMonsterRemoveTarget(short id) {
		 Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
		 try {
			m.dos.writeByte(0);
			m.dos.writeShort(id);
		} catch (Exception e) {
		}
		return m;
	}

	public static Message createMsgDieActor(short id,byte cat,byte type){
		Message m = new Message(CMD_SERVER.ACTOR_DIE);
		try {
			m.dos.writeShort(id);
			m.dos.writeByte(cat);
			m.dos.writeByte(type);
		} catch (IOException e) {
		}
		
		return m;
	}
	public static Message createMsgActorDie(int id,int cat) throws IOException {
		Message m = new Message(CMD_SERVER.ACTOR_DIE);
		m.dos.writeShort(id);
		m.dos.writeByte(cat);
		return m;
	}
	public static Message createMsgDieActor(short id,byte cat){
		Message m = new Message(CMD_SERVER.ACTOR_DIE);
		try {
			m.dos.writeShort(id);
			m.dos.writeByte(cat);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return m;
	}

	public static void createMsgCharQuest(Char p,int type){
		Vector<NewCharQuest>allQuest=new Vector<NewCharQuest>();
		switch (type) {
		case 0:// gui ve danh sach
			allQuest=p.getAllQuestCanReceive();
			break;
		case 1:
			allQuest=p.getAllQuestFinish();
			break;
		case 2:
			allQuest=p.getAllQuestWorking();
			break;
		}
		Message m=new Message(CMD_SERVER.QUEST);
		try {
			m.dos.writeByte(type);//tap hop cach NV theo trang thai: 0-nhan,1-hoan thanh,2-dang lam
			m.dos.writeByte(allQuest.size());
			for(int i=0;i<allQuest.size();i++){
				NewCharQuest q=allQuest.get(i);
				InfoQuestTemplate info=q.getTemplate();
				m.dos.writeShort(q.id_quest);
				m.dos.writeByte(info.main_sub);
				m.dos.writeUTF(info.name);
//				if(type==0)
//				System.out.println(type+" NHIEM VU TRA VE: "+info.name);
				switch (type) {	
					case 0:// nv co the nhan
						// gui idNpc nhan nhiem vu
						m.dos.writeByte(info.getNpcReceive(p.classID));// id npc nhan
						m.dos.writeUTF(info.content);// noi dung nc de nhan nhiem vu
						m.dos.writeByte(info.type);// loai nhiem vu
						m.dos.writeByte(info.deltaLv);
						break;
					case 1:// nhiem vu da hoan thanh
						m.dos.writeByte(info.getNpcRespone(p.classID));// id npc tra nhiem vu
						m.dos.writeUTF(info.resContent);// noi dung nc tkhi tra nhiem vu
						m.dos.writeUTF(info.getinfoHelpFinishQuest());
						m.dos.writeUTF(info.infoGift);// noi dung nc tkhi tra nhiem vu
						break;
					case 2:// nhiem vu dang lam, danh cho nhiem vu tim kiem item or van chuyen
						m.dos.writeByte(info.type);// loai nhiem vu
						m.dos.writeUTF(info.shortContent);// mo ta nhiem vu cho nay
						m.dos.writeByte(info.getNpcRespone(p.classID));// idnpc tra nhiem vu
						m.dos.writeByte(info.deltaLv);// loai nhiem vu
						m.dos.writeUTF(info.infoGift);
//						System.out.println("NPC TRA NHIEM VU: "+info.idNpcRes);
						if(info.type==QuestTemplate.TYPE_TRANSFORM){// neu la nhiem vu van chuyen
//							// gui id Npc can chuyen den ve cho client
//							m.dos.writeByte(0);// tam thoi chua xai
//							// noi dung nc khi mang do den npc 
//							m.dos.writeUTF("");// mo ta nhiem vu cho nay, tam thoi chua xai
						}else
						if(info.type==QuestTemplate.TYPE_GET_ITEM){// nhiem vu lay item
							// tra ve so luong item da lay
							m.dos.writeByte(q.nItem.length);
							for(byte j=0;j<q.nItem.length;j++){
								//id item quest
								m.dos.writeShort(info.itemget.get(j));
								// wirte so luong da lay
								m.dos.writeShort(q.nItem[j]);
								// write so luong can lay
								m.dos.writeShort(info.totalitemget.get(j));
//								// write name item, ko can thiet
//								m.dos.writeUTF(ItemQuest.NAME_ITEM[QuestTemplate.ITEM_QUEST[q.id_quest][j]]);
							}
						}else 
						if(info.type==QuestTemplate.TYPE_KILL_MONS){// giet mons
							m.dos.writeByte(q.monsterKilled.length);
							for(byte j=0;j<q.monsterKilled.length;j++){
								m.dos.writeShort(info.monsterKill.get(j));// id quai 
								// wirte so luong da lay
								m.dos.writeShort(q.monsterKilled[j]);
								// write so luong can lay
								m.dos.writeShort(info.totalMonsKilled.get(j));
							}
						}else if(info.type==QuestTemplate.TYPE_KILL_MONSTER_LEVEL){// giet mons trong mot khoang lv
							// write ve so luong da giet va tong so phai giet
							m.dos.writeShort(q.monsterKilled[0]);// tong so quai da giet
							m.dos.writeShort(info.totalMonsKilled.get(0));// tong so can giet
						}
						
						break;
				}
			}
			if(type!=2){
				m.dos.writeByte(0);
			}else{
				
				// gui danh sach tat ca nhiem vu ve cho client tai day 
				Vector [] allQuestChar = {p.getAllMainQuest(),p.getAllAnMayQuest(), p.getAllClassQuest(), p.getAllItemQuest(),p.getAlldaiLyQuest(),p.getAllClanQuest()};
				String []Tile = {Text.NHIEM_VU_CHINH,Text.NHIEM_VU_THE_GIOI,Text.NHIEM_VU_BANG_PHAI, Text.NHIEM_VU_PHU,Text.NHIEM_VU_HANG_NGAY,Text.NHIEM_VU_BANG_HOI};
				int size = allQuestChar.length;
				m.dos.writeByte(size);
				for(int i=0;i<size;i++)
				{
					m.dos.writeUTF(Tile[i]);
					Vector<QuestTemplate> tem = allQuestChar[i];
					int sizeQ = tem.size();
					m.dos.writeByte(sizeQ);
					for(int j=0;j< sizeQ;j++)
					{
						QuestTemplate quest = tem.get(j);
						m.dos.writeUTF(quest.name);
						m.dos.writeUTF(quest.desc);
						m.dos.writeShort(quest.idMap);
						m.dos.writeByte(quest.status);
						m.dos.writeByte(quest.mainsub);
						m.dos.writeShort(quest.idQuest);
					}
				}
			}
			//---
		} catch (Exception e) {
			e.printStackTrace();
		}
			/*Message m=new Message(Client2ServerCommand.CMD_NEW_QUEST);
			try {
				m.dos.writeByte(type);//tap hop cach NV theo trang thai: 0-nhan,1-hoan thanh,2-dang lam
				m.dos.writeByte(allQuest.size());
				for(int i=0;i<allQuest.size();i++){
					NewCharQuest q=allQuest.get(i);
					InfoQuestTemplate info=q.getTemplate();
					m.dos.writeShort(q.id_quest);
					m.dos.writeByte(info.main_sub);
					m.dos.writeUTF(info.name);
					
					switch (type) {
					case 0:// nhiem vu co the nhan
						// gui idNpc nhan nhiem vu
						m.dos.writeByte(info.idNpcRcv);// id npc nhan
						m.dos.writeUTF(info.content);// noi dung nc de nhan nhiem vu
						m.dos.writeByte(info.type);// loai nhiem vu
						m.dos.writeByte(info.deltaLv);// giet quai trong pham vi lech bao nhieu lv ( danh cho nv giet quai theo lv )
						break;
					case 1:// nhiem vu da hoan thanh
						m.dos.writeByte(info.idNpcRes);// id npc tra nhiem vu
						m.dos.writeUTF(info.resContent);// noi dung nc tkhi tra nhiem vu
						m.dos.writeUTF(info.getinfoHelpFinishQuest());
						m.dos.writeUTF(info.infoGift);// noi dung nc tkhi tra nhiem vu
						
						break;
					case 2:// nhiem vu dang lam, danh cho nhiem vu tim kiem item or van chuyen
						m.dos.writeByte(info.type);// loai nhiem vu
						m.dos.writeUTF(info.shortContent);// mo ta nhiem vu cho nay
						m.dos.writeByte(info.idNpcRes);// idnpc tra nhiem vu
						m.dos.writeByte(info.deltaLv);// loai nhiem vu
						m.dos.writeUTF(info.infoGift);
						
						if(info.type==QuestTemplate.TYPE_TRANSFORM){// neu la nhiem vu van chuyen
//							// gui id Npc can chuyen den ve cho client
//							m.dos.writeByte(0);// tam thoi chua xai
//							// noi dung nc khi mang do den npc 
//							m.dos.writeUTF("");// mo ta nhiem vu cho nay, tam thoi chua xai
						}else
						if(info.type==QuestTemplate.TYPE_GET_ITEM){// nhiem vu lay item
							// tra ve so luong item da lay
							m.dos.writeByte(q.nItem.length);
							for(byte j=0;j<q.nItem.length;j++){
								//id item quest
								m.dos.writeShort(info.itemget.get(j));
								// wirte so luong da lay
								m.dos.writeShort(q.nItem[j]);
								// write so luong can lay
								m.dos.writeShort(info.totalitemget.get(j));
//								// write name item, ko can thiet
//								m.dos.writeUTF(ItemQuest.NAME_ITEM[QuestTemplate.ITEM_QUEST[q.id_quest][j]]);
							}
						}else 
						if(info.type==QuestTemplate.TYPE_KILL_MONS){// giet mons
							m.dos.writeByte(q.monsterKilled.length);
							for(byte j=0;j<q.monsterKilled.length;j++){
								m.dos.writeShort(info.monsterKill.get(j));// id quai 
								// wirte so luong da lay
								m.dos.writeShort(q.monsterKilled[j]);
								// write so luong can lay
								m.dos.writeShort(info.totalMonsKilled.get(j));
							}
						}else if(info.type==QuestTemplate.TYPE_KILL_MONSTER_LEVEL){// giet mons trong mot khoang lv
							// write ve so luong da giet va tong so phai giet
							m.dos.writeShort(q.monsterKilled[0]);// tong so quai da giet
							m.dos.writeShort(info.totalMonsKilled.get(0));// tong so can giet
						}
						break;
					}
				}
			} catch (Exception e) {
				System.out.println("send thanh cong");
				e.printStackTrace();
			}*/
			p.sendMessage(m);
			p.sendMessage(MessageCreator.createMsgListNpcSell(p.getListIdNpcSell()));
	}
	 public static Message createMsgChat(int id,String msg,int cat){
		 Message m = new Message(CMD_SERVER.CHAT);
		 try {
			 m.dos.writeShort(id);
			 m.dos.writeUTF(msg);
			 m.dos.writeByte(cat);
		} catch (Exception e) {
		}
		return m;
	 }
	 
	/**
	 * 
	 * @param name: CLAN: la chat trong clan, 1: PTY: Chat trong nhom, con lai chat voi nguoi khac
	 * @param msg
	 * @param action: 0-add vao event, 1-thuc hien ngay
	 * @return
	 */
	 public static Message createMsgChatPlayer(String name,String msg,int action,String nameGroup){
		 Message m = new Message(CMD_SERVER.CHAT_PLAYER);
		 try {
			 m.dos.writeUTF(name);
			 m.dos.writeUTF(msg);
			 m.dos.writeByte(action);
			 m.dos.writeUTF(nameGroup);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	 }
	 public static Message createMsgMenu(String menu[], int idNPC, int idmenu,String title,int idIconNpc,short second[],int type) {
//		 System.out.println("VI TRI GUI: "+vitrigui);
			Message msg = new Message(CMD_SERVER.CMD_DYNAMIC_MENU);
			try {
				msg.dos.writeByte(type);
				msg.dos.writeShort(idNPC);
				msg.dos.writeByte(idmenu);
				msg.dos.writeByte(menu.length);
				for (int i = 0; i < menu.length; i++) {
					msg.dos.writeUTF(menu[i]);
					msg.dos.writeShort(second[i]);
				}
				msg.dos.writeUTF(title);
				msg.dos.writeShort(idIconNpc+(idIconNpc>-1?25000:0));
				
			} catch (Exception e) {
			}
			return msg;
		}
	 public static Message createMsgMenu(Vector<String>menu, int idNPC, int idmenu,String title,int idIconNpc,short second[],int type) {
			Message msg = new Message(CMD_SERVER.CMD_DYNAMIC_MENU);
			try {
				msg.dos.writeByte(type);
				msg.dos.writeShort(idNPC);
				msg.dos.writeByte(idmenu);
				msg.dos.writeByte(menu.size());
				for (int i = 0; i < menu.size(); i++) {
					msg.dos.writeUTF(menu.get(i));
					msg.dos.writeShort(second[i]);
				}
				msg.dos.writeUTF(title);
				msg.dos.writeShort(idIconNpc+(idIconNpc>-1?25000:0));
			} catch (Exception e) {
			}
			return msg;
		}
	 public static Message createMsgNpcShop(int idNpc, String nameShop, Vector<Item>[] allItemSell, boolean isShowInvenChar, int cat,boolean isCharSell,boolean isVersion267) {
			Message m = new Message(CMD_SERVER.NPC_INFO);
			try {
				boolean isNpcInInvent = idNpc==RequestNPCInfoHandler.NPC_IN_INVENTORY;
				boolean isTypeMoneyXu=(idNpc==RequestNPCInfoHandler.NPC_THU_KHO||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3);
				m.dos.writeShort(idNpc);
				m.dos.writeByte(cat);
				if(!isNpcInInvent)
				{
					m.dos.writeUTF(nameShop);
					m.dos.writeByte(isShowInvenChar?1:0);
				}
				byte total = 0;
				if(allItemSell!=null)
				{
					total = (byte) allItemSell.length;
				}
				m.dos.writeByte(total);
//				Cout.Debug("Tong so tab trong shop Npc: "+ total+" Id NPC: "+idNpc);
				for(int i=0; i< total; i++)
				{
					Vector<Item> tem = allItemSell[i];
					int size = 0;
					if(tem!=null)
						size = tem.size();
					m.dos.writeShort(size);
					for(int j=0; j< size; j++)
					{
						Actor ac= tem.get(j);
						m.dos.writeShort(ac.id);
						m.dos.writeByte(ac.cat);//Cout.Debug("ID Item tra ve: "+ ac.id);
						m.dos.writeShort(ac.getLevel());
						m.dos.writeUTF(ac.getNameSend2Client());
						m.dos.writeByte(ac.getCharClass());
						m.dos.writeByte(ac.getLock());
						m.dos.writeByte(ac.getPlus());
						m.dos.writeShort(ac.getIDIcon());
						m.dos.writeByte(ac.getColorItem());
						
						m.dos.writeBoolean(ac.cantrade());
						m.dos.writeBoolean(ac.canSell());
						m.dos.writeInt(ac.getPriceSell());
						
						m.dos.writeInt(ac.getQuantity());
						if(idNpc>=2000&&idNpc<=32000||isTypeMoneyXu){
							m.dos.writeByte(0);
						}else
						m.dos.writeByte(ac.getMoneyType());
						Hashtable<Short, ItemOption> option=ac.getAllOption();
						m.dos.writeByte(option.size());
						for (ItemOption itoption : option.values()) {
							if(isVersion267)
								m.dos.writeShort(itoption.getIDname());
							else m.dos.writeByte(itoption.getIDname());
							m.dos.writeByte(itoption.getIdColor());
							m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
							int vl2=itoption.getValue2();
							if(vl2>0)
								vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
							m.dos.writeInt(vl2);
							/*m.dos.writeInt(itoption.getValue());
							m.dos.writeInt(itoption.getValue2());*/
						}
						m.dos.writeByte(ac.getTypeTemplate());
					}
				}
				if(idNpc==RequestNPCInfoHandler.NPC_TOP){
					m.dos.writeUTF(Text.OPEN);
					m.dos.writeUTF(Text.CONFIRM_OPEN_CHEST);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_HANG_NGA){
					m.dos.writeUTF(Text.NHAN);
					m.dos.writeUTF(Text.CONFIRM_NHAN);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_THU_KHO||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3){
					m.dos.writeUTF(Text.LAY_RA);
					m.dos.writeUTF(Text.CONFIRM_LAY_RA);	
				}else if(idNpc==RequestNPCInfoHandler.SELECT_ICON_CLAN){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);	
				}
				else if(idNpc==RequestNPCInfoHandler.NPC_TIEU_LIEN){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);	
				}else if(idNpc==RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG){
					m.dos.writeUTF(Text.QUYEN_GOP);
					m.dos.writeUTF(Text.CONFIRM_QUYEN_GOP);	
				}
				else if(isCharSell){
					m.dos.writeUTF(Text.LAY_RA);
					m.dos.writeUTF(Text.CONFIRM_LAY_RA);	
				}
				else if(idNpc == RequestNPCInfoHandler.NPC_THU_KHO_BANG){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);
				}
				else if(idNpc == RequestNPCInfoHandler.NPC_SELECT_ITEM_LB){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.TEXT_SELECT_ITEM_REFINE);
				}
				else{
					m.dos.writeUTF("");
					m.dos.writeUTF("");
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return m;
		}
	 public static Message createMsgNpcShopNoel(int idNpc, String nameShop, Vector<Item>[] allItemSell, boolean isShowInvenChar, int cat,boolean isCharSell,boolean isVersion267,Char p) {
			Message m = new Message(CMD_SERVER.NPC_INFO);
			try {
				boolean isNpcInInvent = idNpc==RequestNPCInfoHandler.NPC_IN_INVENTORY;
				boolean isTypeMoneyXu=(idNpc==RequestNPCInfoHandler.NPC_THU_KHO||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3);
				m.dos.writeShort(idNpc);
				m.dos.writeByte(cat);
				if(!isNpcInInvent)
				{
					m.dos.writeUTF(nameShop);
					m.dos.writeByte(isShowInvenChar?1:0);
				}
				byte total = 0;
				if(allItemSell!=null)
				{
					total = (byte) allItemSell.length;
				}
				m.dos.writeByte(total);
//				Cout.Debug("Tong so tab trong shop Npc: "+ total+" Id NPC: "+idNpc);
				for(int i=0; i< total; i++)
				{
					Vector<Item> tem = allItemSell[i];
					int size = 0;
					if(tem!=null)
						size = tem.size();
					m.dos.writeShort(size);
					for(int j=0; j< size; j++)
					{
						Actor ac= tem.get(j);
						m.dos.writeShort(ac.id);
						m.dos.writeByte(ac.cat);//Cout.Debug("ID Item tra ve: "+ ac.id);
						m.dos.writeShort(ac.getLevel());
						m.dos.writeUTF(ac.getNameSend2Client());
						m.dos.writeByte(ac.getCharClass());
						m.dos.writeByte(ac.getLock());
						m.dos.writeByte(ac.getPlus());
						m.dos.writeShort(ac.getIDIcon());
						m.dos.writeByte(ac.getColorItem());
						
						m.dos.writeBoolean(ac.cantrade());
						m.dos.writeBoolean(ac.canSell());
						m.dos.writeInt(ac.getPriceSell());
						
						m.dos.writeInt(ac.getQuantity());
						if(idNpc>=2000&&idNpc<=32000||isTypeMoneyXu){
							m.dos.writeByte(0);
						}else
						m.dos.writeByte(ac.getMoneyType());
						Hashtable<Short, ItemOption> option=ac.getAllOption();
						m.dos.writeByte(option.size());
						for (ItemOption itoption : option.values()) {
							if(isVersion267)
								m.dos.writeShort(itoption.getIDname());
							else m.dos.writeByte(itoption.getIDname());
							m.dos.writeByte(itoption.getIdColor());
							m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
							int vl2=itoption.getValue2();
							if(vl2>0)
								vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
							m.dos.writeInt(vl2);
							/*m.dos.writeInt(itoption.getValue());
							m.dos.writeInt(itoption.getValue2());*/
						}
						m.dos.writeByte(ac.getTypeTemplate());
					}
				}
				if(idNpc==RequestNPCInfoHandler.NPC_ONG_GIA_NOEL){
					if(p.nBanhDay==1){
						m.dos.writeUTF(Text.DOI);
						m.dos.writeUTF(Text.CONFIRM_DOI_QUA_NOEL);
					}else{
						m.dos.writeUTF("");
						m.dos.writeUTF("");
					}
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_TOP){
					m.dos.writeUTF(Text.OPEN);
					m.dos.writeUTF(Text.CONFIRM_OPEN_CHEST);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_HANG_NGA){
					m.dos.writeUTF(Text.NHAN);
					m.dos.writeUTF(Text.CONFIRM_NHAN);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_THU_KHO||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3){
					m.dos.writeUTF(Text.LAY_RA);
					m.dos.writeUTF(Text.CONFIRM_LAY_RA);	
				}else if(idNpc==RequestNPCInfoHandler.SELECT_ICON_CLAN){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);	
				}
				else if(idNpc==RequestNPCInfoHandler.NPC_TIEU_LIEN){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);	
				}else if(idNpc==RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG){
					m.dos.writeUTF(Text.QUYEN_GOP);
					m.dos.writeUTF(Text.CONFIRM_QUYEN_GOP);	
				}
				else if(isCharSell){
					m.dos.writeUTF(Text.LAY_RA);
					m.dos.writeUTF(Text.CONFIRM_LAY_RA);	
				}
				else if(idNpc == RequestNPCInfoHandler.NPC_THU_KHO_BANG){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);
				}
				else if(idNpc == RequestNPCInfoHandler.NPC_SELECT_ITEM_LB){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.TEXT_SELECT_ITEM_REFINE);
				}
				else{
					m.dos.writeUTF("");
					m.dos.writeUTF("");
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return m;
		}
	 public static Message createMsgNpcShopGetBack(int idNpc, String nameShop, Vector<Item>[] allItemSell, boolean isShowInvenChar, int cat,boolean isCharSell,boolean isVersion267) {
			Message m = new Message(CMD_SERVER.NPC_INFO);
			try {
				boolean isNpcInInvent = idNpc==RequestNPCInfoHandler.NPC_IN_INVENTORY;
				m.dos.writeShort(idNpc);
				m.dos.writeByte(cat);
				if(!isNpcInInvent)
				{
					m.dos.writeUTF(nameShop);
					m.dos.writeByte(isShowInvenChar?1:0);
				}
				byte total = 0;
				if(allItemSell!=null)
				{
					total = (byte) allItemSell.length;
				}
				m.dos.writeByte(total);
//				Cout.Debug("Tong so tab trong shop Npc: "+ total+" Id NPC: "+idNpc);
				for(int i=0; i< total; i++)
				{
					Vector<Item> tem = allItemSell[i];
					int size = 0;
					if(tem!=null)
						size = tem.size();
					m.dos.writeShort(size);
					for(int j=0; j< size; j++)
					{
						Actor ac= tem.get(j);
						m.dos.writeShort(ac.id);
						m.dos.writeByte(ac.cat);//Cout.Debug("ID Item tra ve: "+ ac.id);
						m.dos.writeShort(ac.getLevel());
						m.dos.writeUTF(ac.getNameSend2Client());
						m.dos.writeByte(ac.getCharClass());
						m.dos.writeByte(ac.getLock());
						m.dos.writeByte(ac.getPlus());
						m.dos.writeShort(ac.getIDIcon());
						m.dos.writeByte(ac.getColorItem());
						
						m.dos.writeBoolean(ac.cantrade());
						m.dos.writeBoolean(ac.canSell());
						m.dos.writeInt(ac.getPriceGetBack());
						m.dos.writeInt(ac.getQuantity());
						m.dos.writeByte(0);// money type
						Hashtable<Short, ItemOption> option=ac.getAllOption();
						m.dos.writeByte(option.size());
						for (ItemOption itoption : option.values()) {
							if(isVersion267)
								m.dos.writeShort(itoption.getIDname());
							else m.dos.writeByte(itoption.getIDname());
							m.dos.writeByte(itoption.getIdColor());
							m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
							int vl2=itoption.getValue2();
							if(vl2>0)
								vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
							m.dos.writeInt(vl2);
							/*m.dos.writeInt(itoption.getValue());
							m.dos.writeInt(itoption.getValue2());*/
						}
						m.dos.writeByte(ac.getTypeTemplate());
					}
				}
				if(idNpc==RequestNPCInfoHandler.NPC_DANH_HIEU){
					m.dos.writeUTF(Text.DANH_HIEU);
					m.dos.writeUTF(Text.CONFIRM_DOI_DANH_HIEU);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_TOP){
					m.dos.writeUTF(Text.OPEN);
					m.dos.writeUTF(Text.CONFIRM_OPEN_CHEST);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_HANG_NGA){
					m.dos.writeUTF(Text.NHAN);
					m.dos.writeUTF(Text.CONFIRM_NHAN);	
				}else
				if(idNpc==RequestNPCInfoHandler.NPC_THU_KHO||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG2||idNpc==RequestNPCInfoHandler.NPC_TUI_HANH_TRANG3){
					m.dos.writeUTF(Text.LAY_RA);
					m.dos.writeUTF(Text.CONFIRM_LAY_RA);	
				}else if(idNpc==RequestNPCInfoHandler.SELECT_ICON_CLAN){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);	
				}
				else if(idNpc==RequestNPCInfoHandler.NPC_TIEU_LIEN){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);	
				}else if(idNpc==RequestNPCInfoHandler.NPC_QUYEN_GOP_BANG){
					m.dos.writeUTF(Text.QUYEN_GOP);
					m.dos.writeUTF(Text.CONFIRM_QUYEN_GOP);	
				}
				else if(isCharSell){
					m.dos.writeUTF(Text.LAY_RA);
					m.dos.writeUTF(Text.CONFIRM_LAY_RA);	
				}
				else if(idNpc == RequestNPCInfoHandler.NPC_THU_KHO_BANG){
					m.dos.writeUTF(Text.CHON);
					m.dos.writeUTF(Text.CONFIRM_CHON_ICON_CLAN);
				}
				else{
					m.dos.writeUTF("");
					m.dos.writeUTF("");
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return m;
		}
	 
	 public static Message createMsgHuongDan(int idNpc, String str)
	 {
		 Message msg = new Message(CMD_SERVER.HUONG_DAN);
		 try {
			 	msg.dos.writeByte(idNpc);
				msg.dos.writeUTF(str);//
				
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		 return msg;
	 }
	 
	 public static Message createCharUpdateMoneyMessage(Char p) {
			Message m = new Message(CMD_SERVER.CHAR_INVENTORY);
			try {
				m.dos.writeByte(4);// update toan bo
				m.dos.writeLong(p.getxu());
				m.dos.writeInt(p.getLuong());
				m.dos.writeInt(p.getHoatLuc());
			} catch (Exception e) {
				e.printStackTrace();
			}
			return m;
		}
	 
	 
	 public static Message createMsgBuffEffect(int idChar, int idSKill) {
			Message m = new Message(CMD_SERVER.BUFF_EFFECT);
			try {
				m.dos.writeShort(idChar);
				m.dos.writeByte(idSKill);
			} catch (Exception e) {
				e.printStackTrace();
			}
			return m;
		}
	 public static Message createMsgUpdateMpHp(LiveActor p,int hp_change,int mp_change,int idColor,String infoShow,String pos,int idTextEffect){
//		 if(p.cat==Actor.CAT_PLAYER)
//		 System.out.println(p.getName()+" VI TRI GUI CAP NHAT MPHPcreateMsgUpdateMpHp : "+pos+" >> "+p.getMp());
		 infoShow="";
		 Message m=new Message(CMD_SERVER.UPDATE_HP_MP);
		 try {
			 m.dos.writeShort(p.id);
			 m.dos.writeInt(p.getHp());
			 m.dos.writeInt(p.getMp());
			 m.dos.writeInt(hp_change);
			 m.dos.writeInt(mp_change);
			 m.dos.writeByte(p.cat);
			 m.dos.writeByte(idColor);
			 m.dos.writeUTF(infoShow);
			 m.dos.writeByte(idTextEffect);
		} catch (Exception e) {
		}
		return m;
	 }
	 
	public static Message createMsgPopUp(int idNPC, int idPopup, String info) {
		Message msg = new Message(CMD_SERVER.CMD_POPUP);
		try {
			msg.dos.writeShort(idNPC);
			msg.dos.writeByte(idPopup);
			msg.dos.writeUTF(info);
		} catch (Exception e) {
		}
		return msg;
	}
	public static Message createMsgListNpcSell(Vector<Short>idnpc){
		Message msg = new Message(CMD_SERVER.LIST_NPC_SELL);
		try {
			msg.dos.writeByte(idnpc.size());
			for(int i=0;i<idnpc.size();i++){
				msg.dos.writeShort(idnpc.get(i));// 0-any, 1-number, 2- pass
			}
		} catch (Exception e) {
		}
		return msg;
	}
	public static Message createMsgInputText(int idNPC, int idmenu,
			String info[], int typeIput[],String caption_button,String title,String decript) {
		Message msg = new Message(CMD_SERVER.CMD_INPUT_TEXT);
		try {
			msg.dos.writeShort(idNPC);
			msg.dos.writeByte(idmenu);
			msg.dos.writeUTF(caption_button);
			msg.dos.writeByte(info.length);
			for(int i=0;i<info.length;i++){
				msg.dos.writeUTF(info[i]);
				msg.dos.writeByte(typeIput[i]);// 0-any, 1-number, 2- pass
			}
			msg.dos.writeUTF(caption_button);
			msg.dos.writeUTF(decript);
		} catch (Exception e) {
		}
		return msg;
	}

	
	public static Message createMsgRequestAddFriend(String charname,int type){
		Message m=new Message(CMD_SERVER.CMD_FRIEND_MANAGER);
		try {
			m.dos.writeByte(type);
			if(type==0||type==3){// gui yeu cầu kết bạn
				m.dos.writeUTF(charname);// charname gui yc ket ban de p
			}
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgChangeTypePk(LiveActor p){
		Message m=new Message(CMD_SERVER.CHANGE_PK);
		 try {
			 m.dos.writeShort(p.id);
			 m.dos.writeByte(p.cat);
			 m.dos.writeByte(p.getTypePk());
		} catch (Exception e) {
		}
		return m;
	}
	/**
	 * 
	 * @param info: thong tin hien dem nguoc thoi gian
	 * @param time: thoi gian ton tai
	 * @param cat: cat=-1 thi la ve tai vi tri da chon san
	 * @param id: id_cat neu cat >-1, id_loai dem nguoc
	 * @param isCountDown: 0- ko dem, 1- dem
	 * @return
	 */
	public static Message createMsgTimeCountdown(String info,int time,int cat,int id,int isCountDown,int idIcon){
		Message m=new Message(CMD_SERVER.TIME_COUNT_DOWN);
		 try {
			 m.dos.writeByte(cat);
			 m.dos.writeShort(id);
			 m.dos.writeUTF(info);
			 m.dos.writeInt(time);
			 m.dos.writeShort(idIcon);// icon
			 m.dos.writeByte(isCountDown);// client dem tu dong
		} catch (Exception e) {
		}
		return m;
	}
	
	public static final int TYPE_LIST_PLAYER = 0;// danh sach ng choi theo kieu nhan vat
	public static final int TYPE_LIST_CENTER = 1;// danh sach khu
	public static final int TYPE_LIST_TOP = 2;
	public static final int TYPE_LIST_CLAN = 3;
	public static final int TYPE_LIST_CENTER_ICON = 10;
	public static Message createMsgTopList(Vector<CharInfo>list,Session s){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);// type=0 la danh sach theo kieu char
			 m.dos.writeUTF(Text.TITLE_LIST_FRIEND_LIST);
			 m.dos.writeShort(list.size());
			 for(int i=0;i<list.size();i++){
				 CharInfo c=list.get(i);
				 if(s.isVersion201())
					 m.dos.writeShort(-1);
				 m.dos.writeUTF(c.name);
				 m.dos.writeByte(c.level);
				 m.dos.writeInt(c.luong);
				 m.dos.writeLong(c.xu);
				 m.dos.writeByte(c.isOnline());
				 m.dos.writeUTF(c.getInfo(0));
				 m.dos.writeByte(c.id_part.length);
				 for(int j=0;j<c.id_part.length;j++){
					 m.dos.writeShort(c.id_part[j]);
				 }
			 }
			 
			 String arr[] = {Text.XEM_THONG_TIN,Text.CHAT,Text.XOA_BAN};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgListArea(Map map){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_CENTER);// type=1 la danh sach theo kieu chinh giua
			 m.dos.writeUTF(Text.TITLE_LIST_KHU);
			 m.dos.writeShort(map.ALL_REGION.size());
			 for(int i=0;i<map.ALL_REGION.size();i++){
				 int lv=-1;
				 if(map.isMapMineral())
					 lv=map.getLevelMonsterRegion(i);
				 Region rg=map.ALL_REGION.get(i);
				 int nplayer=rg.players.size();
				 if(!rg.haveboss&&nplayer>map.getMaxUserRegion())
					 nplayer=map.getMaxUserRegion();
				 if(rg.haveboss)
					 m.dos.writeUTF(Text.TITLE_LIST_KHU+" "+(i+1)+" ("+nplayer+"/"+rg.getMaxCharRegion()+")");
				 else{
					 if(map.isMapHaiQua()){
						 m.dos.writeUTF(Text.TITLE_LIST_KHU+" "+(i+1)+" ("+nplayer+"/"+rg.getMaxCharRegion()/*Map.MAX_PLAYER_IN_REGION*/+")");
					 }else
					 if(MapMineral.isChienTruongDienRa&&map.isMapMineral()&&i<ChienTruongBang.getAllRegion()){
						 m.dos.writeUTF(Text.TITLE_LIST_KHU_CHIEN_TRUONG+" "+(i+1)+" ("+nplayer+"/"+rg.getMaxCharRegion()/*Map.MAX_PLAYER_IN_REGION*/+")");
					 }else if(rg.isRegionVantieu/*rg.idRegion==Region.ID_REGION_VAN_TIEU*/&&map.mapId!=44){
						 m.dos.writeUTF(Text.VAN_TIEU+" "+(i+1)+" ("+rg.players.size()+"/"+rg.getMaxCharRegion()/*Map.MAX_PLAYER_IN_REGION*/+")");
					 }else if(rg.idRegion==TranhDoatLanhTho.ID_REGION_WAR && TranhDoatLanhTho.isTimeTranhDoatLanhTho()){
						 m.dos.writeUTF(Text.TRANH_DOAT_LANH_THO+" "+(i+1)+" ("+rg.players.size()+"/"+rg.getMaxCharRegion()/*Map.MAX_PLAYER_IN_REGION*/+")");
					 }else{
						 m.dos.writeUTF(Text.TITLE_LIST_KHU+" "+(i+1)+""+(lv>-1?"(lv "+lv+")":"")+" ("+nplayer+"/"+rg.getMaxCharRegion()/*Map.MAX_PLAYER_IN_REGION*/+")");
					 }
				 }
				 m.dos.writeByte(rg.getStateRegion());
			 }
			 String arr[] = {Text.CHUYEN_KHU};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	// danh sach cac tran dau tai cac map
	public static Message createMsgListLoiDai(){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_CENTER);// type=1 la danh sach theo kieu chinh giua
			 m.dos.writeUTF(Text.TITLE_LIST_LOI_DAI);
			 m.dos.writeShort(MapLoiDai.listMatch.size());
			 for(int i=0;i<MapLoiDai.listMatch.size();i++){
				 MatchLoiDai rg=MapLoiDai.listMatch.get(i);
				 m.dos.writeUTF(rg.name1+" vs "+rg.name2);
				 m.dos.writeByte(0);
			 }
			 String arr[] = {Text.XEM};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgListTopClan(String title,Vector<Clan>clan,Clan myClan,int type){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_CENTER);// type=1 la danh sach theo kieu chinh giua
			 m.dos.writeUTF(title);
			 int size=clan.size();
			 if(size>100)
				 size=100;
			 m.dos.writeShort(size);
			 for(int i=0;i<size;i++){
				 Clan cl=clan.get(i);
				 int rank=(type==0?cl.rankLevel:cl.rankRich)+1;
				 m.dos.writeUTF(rank+". "+cl.clan_name+"-"+cl.alias_name);
				 m.dos.writeByte(0);
			 }
			 String arr[] = {Text.XEM};
			 size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	// danh sach cuu sat
	public static Message createMsgListCuuSat(Char p){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_CENTER);// type=1 la danh sach theo kieu chinh giua
			 m.dos.writeUTF(Text.LIST_CUU_SAT);
			 m.dos.writeShort(p.listCuuSat.size());
			 for(int i=0;i<p.listCuuSat.size();i++){
				 m.dos.writeUTF(p.listCuuSat.get(i));
				 Char c=CharManager.instance.getCharByCharName(p.listCuuSat.get(i));
				 if(c==null){
					 c=CharManager.instance.getCharByCharNameOut(p.listCuuSat.get(i));
				 }
				 if(c!=null)
					 m.dos.writeByte(0);
				 else m.dos.writeByte(2);
				 
			 }
			 String arr[] = {Text.BAO_THU};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgListTopPK(Vector<CharInfo>list,String title,Char p,int typePk){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);// type=0 la danh sach theo kieu char
			 m.dos.writeUTF(title);
			 int idstart=0;
			 int size=list.size();
			 m.dos.writeShort(size);
			 for(int i=idstart;i<size;i++){
				 CharInfo c=list.get(i);
				 if(p.getSession().isVersion201()){
					 m.dos.writeShort(c.getidIconClan(title));
				 }
				 String name=/*(c.getPointLeoRank(typePk)+1)*/(c.getRank(typePk)+1)+". "+c.name;
				 m.dos.writeUTF(name);
				 m.dos.writeByte(c.level);
				 m.dos.writeInt(c.luong);
				 m.dos.writeLong(c.xu);
				 m.dos.writeByte(c.isOnline());
				 m.dos.writeUTF(c.getInfo(0));
				 m.dos.writeByte(c.id_part.length);
				 for(int j=0;j<c.id_part.length;j++){
					 m.dos.writeShort(c.id_part[j]);
				 }
			 }
			 String arr[] = {Text.XEM_THONG_TIN};
			 size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgTopList(Vector<CharInfo>list,String title,Char p){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);// type=0 la danh sach theo kieu char
			 m.dos.writeUTF(title);
			 int idstart=0;
			 int size=list.size();
			 if(title.equals(Text.TOP_HOAT_DONG)){
				 idstart=p.idPageTop*15;
				 size=idstart+15;
				 if(size>list.size())
					 size=list.size();
			 }
			 m.dos.writeShort(size);
			 for(int i=idstart;i<size;i++){
				 
				 CharInfo c=list.get(i);
				 if(p.getSession().isVersion201()){
					 m.dos.writeShort(c.getidIconClan(title));
				 }
				 String name=c.rank+". "+c.name;
				 if(title.equals(Text.TOP_HOAT_DONG)){
					 name+=" - "+c.pointHoatDong;
				 }
				 m.dos.writeUTF(name);
				 m.dos.writeByte(c.level);
				 m.dos.writeInt(c.luong);
				 m.dos.writeLong(c.xu);
				 m.dos.writeByte(c.isOnline());
				 m.dos.writeUTF(c.getInfo(0));
				 m.dos.writeByte(c.id_part.length);
				 for(int j=0;j<c.id_part.length;j++){
					 m.dos.writeShort(c.id_part[j]);
				 }
			 }
			 String arr[] = {Text.CHI_TIET,Text.XEM_THONG_TIN,Text.CHAT};
			 if(title.equals(Text.TITLE_LIST_MEM_CLAN)){
				 arr=p.getListMenuMemberClan();
			 }else if(title.equals(Text.TITLE_LIST_TOP_LEVEL)){
				 arr= new String[]{Text.XEM_THONG_TIN,Text.CHAT};
			 }else if(title.equals(Text.TOP_HOAT_DONG)){
				 arr= new String[]{Text.XEM_THONG_TIN,Text.CHAT,Text.NEXT};
			 }
			 
			 size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgListMemClan(Vector<CharInfo>list,String title,Char p){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);// type=0 la danh sach theo kieu char
			 m.dos.writeUTF(title);
			 m.dos.writeShort(list.size());
			 for(int i=0;i<list.size();i++){
				 
				 CharInfo c=list.get(i);
				 if(p.getSession().isVersion201()){
					 m.dos.writeShort(c.getidIconClan(title));
				 }
				 m.dos.writeUTF(c.name);
				 m.dos.writeByte(c.level);
				 m.dos.writeInt(c.luong);
				 m.dos.writeLong(c.xu);
				 m.dos.writeByte(c.isOnline());
				 m.dos.writeUTF(c.getInfo(0));
				 m.dos.writeByte(c.id_part.length);
				 for(int j=0;j<c.id_part.length;j++){
					 m.dos.writeShort(c.id_part[j]);
				 }
			 }
			 String arr[] = {Text.CHI_TIET,Text.XEM_THONG_TIN,Text.CHAT};
			 if(title.equals(Text.TITLE_LIST_MEM_CLAN)){
				 arr=p.getListMenuMemberClan();
			 }
			 int size = arr.length;
			 
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	}
	public static Message createMsgFriendList(Vector<CharInfo>list,Session s){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);// type=0 la danh sach theo kieu char
			 m.dos.writeUTF(Text.TITLE_LIST_FRIEND_LIST);
			 m.dos.writeShort(list.size());
			 for(int i=0;i<list.size();i++){
				 CharInfo c=list.get(i);
				 if(s.isVersion201())
					 m.dos.writeShort(-1);
				 m.dos.writeUTF(c.name);
				 m.dos.writeByte(c.level);
				 m.dos.writeInt(c.luong);
				 m.dos.writeLong(c.xu);
				 m.dos.writeByte(c.isOnline());
				 m.dos.writeUTF(c.getInfo(0));
				 m.dos.writeByte(c.id_part.length);
				 for(int j=0;j<c.id_part.length;j++){
					 m.dos.writeShort(c.id_part[j]);
				 }
			 }
			 
			 String arr[] = {Text.XEM_THONG_TIN,Text.CHAT,Text.XOA_BAN};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	}
	public static Message createMsgForm(short idForm,String[] allName,String title,String buttonString){
		Message m = new Message(CMD_SERVER.REQUEST_NAP_TIEN);
		try {
			m.dos.writeShort(idForm);
			m.dos.writeByte(allName.length);// so luong textfield
			for(int i=0;i<allName.length;i++){
				m.dos.writeUTF(allName[i]);
			}
			m.dos.writeUTF(buttonString);
			m.dos.writeUTF(title);
		} catch (IOException e) {
		}// id type
		return m;
	}
	public static Message createMsgInfoGift(String title,Vector<Actor>item){
		Message m = new Message(CMD_SERVER.SEND_INFO_GIFT);
		try {
			m.dos.writeByte(item.size());
			m.dos.writeUTF(title);
			for(int i=0;i<item.size();i++){
				Actor a=item.get(i);
				m.dos.writeShort(a.getIDIcon());
				m.dos.writeByte(a.getColorItem());
				m.dos.writeInt(a.getQuantity());
			}
		} catch (IOException e) {
			
		}// id type
		return m;
	}
	public static Message createMsgGiveItem(String title,Actor ac,String infoConfirm,TradeInfo trade/*int id*/,String nameGive,boolean isVersion280){
		Message m = new Message(CMD_SERVER.TRADE);
		try {
			m.dos.writeInt(trade.idTrade/*id*/);
			m.dos.writeUTF(title);
			m.dos.writeUTF(infoConfirm);
			m.dos.writeUTF(nameGive);
			
			m.dos.writeShort(ac.id);
			m.dos.writeByte(ac.cat);
			m.dos.writeShort(ac.getLevel());
			m.dos.writeByte(ac.getCharClass());
			m.dos.writeUTF(ac.getNameSend2Client());
			m.dos.writeByte(ac.getLock());
			m.dos.writeByte(ac.getPlus());
			m.dos.writeShort(ac.getIDIcon());
			m.dos.writeByte(ac.getColorItem());
			
			m.dos.writeBoolean(ac.cantrade());
			m.dos.writeBoolean(ac.canSell());
			m.dos.writeInt(ac.getPriceSellstore());
			m.dos.writeInt(trade.soluong/*ac.getQuantity()*/);
			Hashtable<Short, ItemOption> option=ac.getAllOption();
			int size = option.size();
			if(ac.SoLanCoTheRandom() > 0)
				size++;
			m.dos.writeByte(size);
			for (ItemOption itoption : option.values()) {
				if(isVersion280)
					m.dos.writeShort(itoption.getIDname());
				else m.dos.writeByte(itoption.getIDname());
				m.dos.writeByte(itoption.getIdColor());
				m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
				int vl2=itoption.getValue2();
				if(vl2>0)
					vl2+=itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
				m.dos.writeInt(vl2);
//				m.dos.writeInt(itoption.getValue2()+itoption.getValuePlus(ac.getPlus()));
			}
			if(size > option.size()){
				if(isVersion280){
					m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
				}else{
					m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
				}
				m.dos.writeByte(Item.COLOR_ITEM_RED);
				m.dos.writeInt(ac.SoLanCoTheRandom());
				m.dos.writeInt(0);
			}
			m.dos.writeByte(ac.getItemTemplate().type);
		} catch (IOException e) {
			
		}// id type
		return m;
	}
	public static Message createMsgChunk(Char p){
		Message m=new Message(CMD_SERVER.CMD_CHUNK);
		try {
			m.dos.writeShort(DataGame.idPart.length);
			for(int i=0;i<DataGame.idPart.length;i++){
				m.dos.writeShort(DataGame.idPart[i]);
				
			}
		} catch (Exception e) {
			
		}
		return m;
	}
	
	public static Message createMsgShopHair(Char p,Vector<Item>itemModel){
		Message m=new Message(CMD_SERVER.SHOP_HAIR);
		try {
			int size=itemModel.size();
			int nCommand=0;
//			m.dos.writeUTF("Title Shop");
			m.dos.writeByte(size);// so luong hinh
			for(int i=0;i<size;i++){
				Item it=itemModel.get(i);
				m.dos.writeShort(it.id);
				m.dos.writeUTF(it.getNameSend2Client());
				m.dos.writeShort(it.getLevel());
				m.dos.writeByte(it.getCharClass());
				m.dos.writeShort(it.getIDIcon());
				m.dos.writeByte(it.getColorItem());
				int price=it.getPriceSell();
				if(p.checkHairBuy(it.getItemTemplate().idPart)){
					price=0;
				}
				m.dos.writeInt(price/*getPriceSellstore()*/);
				
				
				m.dos.writeByte(it.getMoneyType());
				Hashtable<Short, ItemOption> option=it.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(p.getSession().isVersion280())
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname()); 
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue()+itoption.getValuePlus(it.getPlus(),it.isPhiPhong(),it.getColorItem(),it.getLevel(),it.isPetAttack(),it,itoption.getValue()));
					int vl2=itoption.getValue2();
					if(vl2>0)
						vl2+=itoption.getValuePlus(it.getPlus(),it.isPhiPhong(),it.getColorItem(),it.getLevel(),it.isPetAttack(),it,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				m.dos.writeByte(it.getItemTemplate().type);
				m.dos.writeByte(it.getArrayPart().length);
				short[]arr=it.getArrayPart();
//				if(arr[3]==-1)
//					arr[3]=p.id_part[3];
							
				for(int k=0;k<arr.length;k++){
					if(arr[k]==-1){
						m.dos.writeShort(p.id_part[k]);
					}else
					m.dos.writeShort(arr[k]);
				}
//				m.dos.write(it.getArrayPart());// danh sach part tam de hien thi len char
				m.dos.writeByte(nCommand);
				for(int l=0;l<nCommand;l++){
					m.dos.writeUTF("Caption Command");
				}
			}
			
		} catch (Exception e) {
		}
		return m;
	}
	
//	public static Message createMsgClanInfo(Clan c){
//		Message m = new Message(CMD_SERVER.CLAN);
//		try {
//			m.dos.writeByte(ClanHandler.CLAN_INFO_FOR_MEMBER);
//			m.dos.writeUTF(c.clan_name); // ten bang
//			m.dos.writeUTF(c.alias_name); // ten viet tat
//			m.dos.writeByte(c.lvDetail.lv); // level bang
//			m.dos.writeByte(c.lvDetail.percent); // %level
//			m.dos.writeInt(c.clan_luong); // luong
//			m.dos.writeLong(c.clan_xu); // xu
//			m.dos.writeShort(c.clan_member.size()); // so thanh vien
//			for (int i = 0; i < c.clan_member.size(); i++) {
//				Char p = c.clan_member.get(i);
//				m.dos.writeUTF(p.charname); // ten thanh vien
//				m.dos.writeByte(p.chucvu_clan); // chuc vu trong bang
//				m.dos.writeByte(Clan.optionBangforMember[p.chucvu_clan].length);
//				for(int j = 0;j < Clan.optionBangforMember[p.chucvu_clan].length;j++){
//					m.dos.writeUTF(Clan.optionBangforMember[p.chucvu_clan][j]);
//				}
//			}
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//		return m;
//	}
	
	public static Message createMsgItemUpgrade(Short luckypoint,Vector<Actor>listItem,boolean isVersion267){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(0);
			m.dos.writeShort(luckypoint);
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.cat);
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				m.dos.writeByte(ac.getItemTemplate().type);	
				m.dos.writeByte(ac.getIdOcuonghoa());
			}
//			m.dos.writeShort(297); // idIcon mac dinh da cuong hoa
//			m.dos.writeShort(373); // idIcon mac dinh bua bao ho
//			m.dos.writeShort(374); // idIcon mac dinh bua may man
		}catch (IOException e) {
			e.printStackTrace();
		}
		return m;
	}
	
	public static Message createMsgInfoItem2Upgrade(String rate,byte typeMoney,int sotien){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try {
			m.dos.writeByte(1);
			m.dos.writeUTF(rate); // ti le thanh cong
			m.dos.writeInt(sotien); // tien de nang																// cap
			m.dos.writeByte(typeMoney);
//			m.dos.writeShort(Char.luckyPointNeed[it.getPlus()]);// diem may man	can
		} catch (IOException e) {
			e.printStackTrace();
		}
		return m ;
	}
	public static Message createMsgInfoGem2Upgrade(String rate,byte typeMoney,int sotien,short idIconResult){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try {
			m.dos.writeByte(4);
			m.dos.writeUTF(rate); // ti le thanh cong
			m.dos.writeInt(sotien); // tien de nang																// cap
			m.dos.writeByte(typeMoney);//
			m.dos.writeShort(idIconResult);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return m ;
	}
	public static Message createMsgUpgradeResult(byte result){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(2);
			m.dos.writeByte(result);
			}catch(IOException e){
				e.printStackTrace();
			}
		return m;
	}
	public static Message createMsgGemUpgrade(Vector<Actor> listItem,boolean isVersion267){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(3); 
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.cat);
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267)
						m.dos.writeShort(itoption.getIDname());
					else
						m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				m.dos.writeByte(ac.getItemTemplate().type);	
				m.dos.writeByte(ac.getIdOcuonghoa());
			}
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgAnUpgrade(Vector<Actor>listItem, byte lvAn,boolean isVersion267){
		Message m = new Message(CMD_SERVER.GHEP_AN);
		try{
			m.dos.writeByte(0); // type gui nguyen lieu
			m.dos.writeByte(Char.ngl[lvAn]); // so luong min cua manh an
//			m.dos.writeInt(Char.money2ghepAn);
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.cat);
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267){
						m.dos.writeShort(itoption.getIDname());
					}else 
						m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				if(ac.isItemAn())
					m.dos.writeByte(-1);
				else m.dos.writeByte(0);
			}
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgTaoAnStt(short idIconAn){
		Message m = new Message(CMD_SERVER.GHEP_AN);
		try{
			m.dos.writeByte(1); // type ket qua tao an
			m.dos.writeByte(0); // trang thai tao an  0 - thanh cong ; 1 - that bai
			m.dos.writeShort(idIconAn);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgClanInfo(Vector<CharInfo> list,Session s){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);
			 m.dos.writeUTF(Text.CLAN);
			 m.dos.writeShort(list.size());
			 for(int i=0;i<list.size();i++){
				 CharInfo c=list.get(i);
				 if(s.isVersion201())
					 m.dos.writeShort(-1);
				 m.dos.writeUTF(c.name);
				 m.dos.writeByte(c.level);
				 m.dos.writeInt(c.luong);
				 m.dos.writeLong(c.xu);
				 m.dos.writeByte(c.isOnline());
				 m.dos.writeUTF(c.getInfo(0));
				 m.dos.writeByte(c.id_part.length);
				 for(int j=0;j<c.id_part.length;j++){
					 m.dos.writeShort(c.id_part[j]);
				 }
			 }
			 
			 String arr[] = {Text.XEM_THONG_TIN,Text.OUT_CLAN};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
			
		} catch (Exception e) {
		}
		return m;
	
	}
	/**
	 * 
	 * @param id : 0- mưa, 1-lá, 2-tuyết, 3-hoa hong, 4- hoa đào, 5- hoa mai
	 * @param n
	 * @param time
	 * @return
	 */
	public static Message createMsgWeather(int id,int n,int time){
		Message m=new Message(CMD_SERVER.WEATHER);
		try {
			m.dos.writeByte(id);// type eff roi
			m.dos.writeShort(n);
			m.dos.writeInt(time/1000);
		} catch (Exception e) {
		}
		return m;
	}
	
	public static Message createMsgItemChuyenHoa(Vector<Actor>listItem,boolean isVersion267){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(5); // chuyen hoa
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				byte plus = ac.getPlus();
				if(ac.isBookSkillPet())
					plus = 10;
				m.dos.writeByte(/*ac.getPlus()*/plus);
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
//				m.dos.writeByte(ac.getItemTemplate().type);	
//				m.dos.writeByte(ac.getIdOcuonghoa());
			}
//			m.dos.writeShort(297); // idIcon mac dinh da cuong hoa
//			m.dos.writeShort(373); // idIcon mac dinh bua bao ho
//			m.dos.writeShort(374); // idIcon mac dinh bua may man
		}catch (IOException e) {
			e.printStackTrace();
		}
		return m;
	}
	public static Message createMsgChuyenHoaResult(){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(6);
//			m.dos.writeByte(result);
			}catch(IOException e){
				e.printStackTrace();
			}
		return m;
	}
/*	public static Message createMsgNgLieuPhiphong(Vector<Actor>listItem, short soluong,byte type,int money){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(0); // type gui nguyen lieu
			m.dos.writeByte(type); // ghep or nang cap
			m.dos.writeByte(soluong); // so luong nguyen lieu can
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				int size = option.size();
				if(ac.SoLanCoTheRandom() > 0)
					size++;
				m.dos.writeByte(size);
				for (ItemOption itoption : option.values()) {
					m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				if(size > option.size()){
					m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
					m.dos.writeByte(Item.COLOR_ITEM_RED);
					m.dos.writeInt(ac.SoLanCoTheRandom());
					m.dos.writeInt(0);
				}
				m.dos.writeByte(ac.getIdOcuonghoa());
			}
			m.dos.writeInt(money);
		}catch (IOException e) {
		}
		return m;
	}*/
	public static Message createMsgNgLieuPhiphong(Vector<Actor>listItem, short soluong,byte type,int money,boolean isVersion280){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(0); // type gui nguyen lieu
			m.dos.writeByte(type); // ghep or nang cap
			m.dos.writeByte(soluong); // so luong nguyen lieu can
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				int size = option.size();
				if(ac.SoLanCoTheRandom() > 0)
					size++;
				m.dos.writeByte(size);
				for (ItemOption itoption : option.values()) {
					if(isVersion280)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				if(size > option.size()){
					if(isVersion280){
						m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
					}else{
						m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
					}
					m.dos.writeByte(Item.COLOR_ITEM_RED);
					m.dos.writeInt(ac.SoLanCoTheRandom());
					m.dos.writeInt(0);
				}
				m.dos.writeByte(ac.getIdOcuonghoa());
			}
			m.dos.writeInt(money);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgUpdateSoLuongNguyenLieu(short soluong){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(2); // type gui nguyen lieu
			m.dos.writeShort(soluong);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgTaoPhiPhongstt(short idIconPhiPhong){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(1); // type ket qua tao phi ph
			m.dos.writeShort(idIconPhiPhong);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgCaiTaoPhiPhongstt(short idIconPhiPhong,byte type){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(type); // type ket qua tao phi ph
			m.dos.writeShort(idIconPhiPhong);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgPetAttack(Vector<LiveActor>target,Vector<Integer>dam,int idPet,int idSkill, int rangeAtk){
		Message m = new Message(CMD_SERVER.PET_ATTACK);
		try{
			m.dos.writeShort(idPet);// idpet la id chu nhan cua no
			m.dos.writeByte(idSkill);
			m.dos.writeByte(target.size());
			for(int i=0;i<target.size();i++){
				m.dos.writeShort(target.get(i).id);
				m.dos.writeByte(target.get(i).cat);
				m.dos.writeInt(dam.get(i));
				m.dos.writeInt(target.get(i).getHp());
			}
			m.dos.writeShort(rangeAtk);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgPetBuff(short charID,short idSkill,int timeLive,byte cat){
		Message m = new Message(CMD_SERVER.PET_BUFF);
		try{
			m.dos.writeByte(0);
			m.dos.writeShort(charID);
			m.dos.writeByte(idSkill);
			m.dos.writeInt(timeLive);
			m.dos.writeByte(cat);
		}catch(IOException e){
		}
		return m;
	}
	
	public static Message createMsgPetInfo(Item it,Vector<Actor> list,boolean isVersion267){
		Message m = new Message(CMD_SERVER.PET_EAT);
		try{
			m.dos.writeByte(0); // thong tin pet
			m.dos.writeByte(4);
			m.dos.writeShort(it.pet.thit*10000/Pet.uplv[it.level-1][Pet.THIT]);
			short[] listOption = {NameOptionItem.PET_STT_NO,NameOptionItem.PET_STT_BINH_THUONG,NameOptionItem.PET_STT_DOI};
			for(int i = 0;i<listOption.length;i++){
				ItemOption op = it.getOption(listOption[i]);
				if(op!=null){
					int value = op.getValue();
					if(value > 10000)
						value = 10000;
					m.dos.writeShort(value);
					break;
				}
			}
			m.dos.writeShort(it.pet.thaoduoc*10000/Pet.uplv[it.level-1][Pet.THAO_DUOC]);
			m.dos.writeShort(it.pet.contrung*10000/Pet.uplv[it.level-1][Pet.CON_TRUNG]);
			m.dos.writeByte(list.size());
			for (int i = 0; i < list.size(); i++) {
				Actor ac = list.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.cat);
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
			}
		}catch(IOException e){
		}
		return m;
	}
	public static Message createMsgListX(){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_CENTER);// type=1 la danh sach theo kieu chinh giua
			 m.dos.writeUTF(Text.LEVEL);
			 m.dos.writeShort(Data_Map_Luyen_Cong.lvx.length);
			 for(int i = 0;i<Data_Map_Luyen_Cong.lvx.length;i++){
				 m.dos.writeUTF(Data_Map_Luyen_Cong.lvx[i]);
				 m.dos.writeByte(0);
			 }
			 String arr[] = {Text.XEM_THONG_TIN,Text.DI_NGAY};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }	
		 } catch (Exception e) {
			}
			return m;
	}
	public static Message createMsgListMapInfo(int index){
		Message m=new Message(CMD_SERVER.LIST_INFO);
		 try {
			 m.dos.writeByte(TYPE_LIST_PLAYER);
			 String title = Text.TITLE_LIST_MAP +" "+(index+1)+"x";
			 m.dos.writeUTF(title);
			 m.dos.writeShort(Data_Map_Luyen_Cong.name_map[index].length);
			 for(int i=0;i<Data_Map_Luyen_Cong.name_map[index].length;i++){
				 m.dos.writeShort(-1);
				 m.dos.writeUTF(Data_Map_Luyen_Cong.name_map[index][i]);
				 m.dos.writeByte(Data_Map_Luyen_Cong.level_map[index][i]);
				 m.dos.writeInt(0);
				 m.dos.writeLong(0);
				 m.dos.writeByte(1);
				 m.dos.writeUTF("");
				 m.dos.writeByte(6);
				 for(int j=0;j<6;j++){
					 m.dos.writeShort(32);
				 }
			 }
			 String arr[] = {Text.XEM_THONG_TIN,Text.DI_NGAY};
			 int size = arr.length;
			 m.dos.writeByte(size);
			 for(int i=0; i< size;i++)
			 {
				 m.dos.writeUTF(arr[i]);
			 }
		} catch (Exception e) {
		}
		return m;
	}
	public static void createMsgLogOutAndSend(Char p){
		try {
			Message m = new Message(CMD_SERVER.LOGIN_FAIL);
			m.dos.writeBoolean(true);
			p.sendMessage(m);
		} catch (Exception e) {
		}
	}
	public static void createMsgConfig(Session s,int type){
		try {
			Message m = new Message(CMD_SERVER.CMD_CONFIG);
			m.dos.writeByte(type);
			m.dos.writeByte(type);
			s.sendMessage(m);
			m.cleanup();
		} catch (Exception e) {
		}
	}
	public static Message createMsgNgLieuManhLucBao(Vector<Actor>listItem, short soluong,byte type,int money,boolean isVersion280){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(0); // type gui nguyen lieu
			m.dos.writeByte(type); // ghep or nang cap
			m.dos.writeByte(soluong); // so luong nguyen lieu can
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				int size = option.size();
				if(ac.SoLanCoTheRandom() > 0)
					size++;
				m.dos.writeByte(size);
				for (ItemOption itoption : option.values()) {
					if(isVersion280)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				if(size > option.size()){
					if(isVersion280){
						m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
					}else{
						m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
					}
					m.dos.writeByte(Item.COLOR_ITEM_RED);
					m.dos.writeInt(ac.SoLanCoTheRandom());
					m.dos.writeInt(0);
				}
//				System.out.println("nguyen lieu : "+ac.getName()+" "+ac.getIndexGhepDo());
				m.dos.writeByte(ac.getIndexGhepDo());
			}
			m.dos.writeInt(money);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgNgLieuTrangBiLucBao(Vector<Actor>listItem, short soluong,byte type,int money,boolean isVersion280){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(0); // type gui nguyen lieu
			m.dos.writeByte(type); // ghep or nang cap
			m.dos.writeByte(soluong); // so luong nguyen lieu can
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				int size = option.size();
				if(ac.SoLanCoTheRandom() > 0)
					size++;
				m.dos.writeByte(size);
				for (ItemOption itoption : option.values()) {
					if(isVersion280)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				if(size > option.size()){
					if(isVersion280){
						m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
					}else{
						m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
					}
					m.dos.writeByte(Item.COLOR_ITEM_RED);
					m.dos.writeInt(ac.SoLanCoTheRandom());
					m.dos.writeInt(0);
				}
				m.dos.writeByte(ac.getIndexGhepTrangBiLucBao());
			}
			m.dos.writeInt(money);
		}catch (IOException e) {
		}
		return m;
	}
	public static Message createMsgItemLucBaoTinhLuyen(Actor itemTinhLuyen,Vector<Actor>listItem,boolean isVersion267){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(0);
			m.dos.writeShort(0);
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.cat);
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				m.dos.writeByte(ac.getItemTemplate().type);
				if(itemTinhLuyen!=null && itemTinhLuyen.id == ac.id)
					m.dos.writeByte(-1);
				else
					m.dos.writeByte(ac.getIndexNangCapItemLB());
			}
		}catch (IOException e) {
			e.printStackTrace();
		}
		return m;
	}
	public static Message createMsgItemTinhLuyenHuyenTinh(Vector<Actor>listItem,boolean isVersion267){
		Message m = new Message(CMD_SERVER.UPGRADE_ITEM);
		try{
			m.dos.writeByte(0);
			m.dos.writeShort(0);
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.cat);
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				m.dos.writeByte(option.size());
				for (ItemOption itoption : option.values()) {
					if(isVersion267)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				m.dos.writeByte(ac.getItemTemplate().type);
				m.dos.writeByte(ac.getIndexGhepTrangBiLucBao());
			}
		}catch (IOException e) {
			e.printStackTrace();
		}
		return m;
	}
	public static Message createMsgNgLieuCaiTaoPP(Vector<Actor>listItem, short soluong,byte type,int money,boolean isVersion280){
		Message m = new Message(CMD_SERVER.GHEP_PHI_PHONG);
		try{
			m.dos.writeByte(0); // type gui nguyen lieu
			m.dos.writeByte(type); // ghep or nang cap
			m.dos.writeByte(soluong); // so luong nguyen lieu can
			m.dos.writeByte(listItem.size());
			for (int i = 0; i < listItem.size(); i++) {
				Actor ac = listItem.get(i);
				m.dos.writeShort(ac.id);
				m.dos.writeByte(ac.getCattalory());
				m.dos.writeShort(ac.getLevel());
				m.dos.writeByte(ac.getCharClass());
				m.dos.writeUTF(ac.getNameSend2Client());
				m.dos.writeByte(ac.getLock());
				m.dos.writeByte(ac.getPlus());
				m.dos.writeShort(ac.getIDIcon());
				m.dos.writeByte(ac.getColorItem());
				m.dos.writeBoolean(ac.cantrade());
				m.dos.writeBoolean(ac.canSell());
				m.dos.writeInt(ac.getPriceSellstore());
				m.dos.writeInt(ac.getQuantity());
				Hashtable<Short, ItemOption> option = ac.getAllOption();
				int size = option.size();
				if(ac.SoLanCoTheRandom() > 0)
					size++;
				m.dos.writeByte(size);
				for (ItemOption itoption : option.values()) {
					if(isVersion280)
						m.dos.writeShort(itoption.getIDname());
					else m.dos.writeByte(itoption.getIDname());
					m.dos.writeByte(itoption.getIdColor());
					m.dos.writeInt(itoption.getValue() + itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue()));
					int vl2 = itoption.getValue2();
					if (vl2 > 0)
						vl2 += itoption.getValuePlus(ac.getPlus(),ac.isPhiPhong(),ac.getColorItem(),ac.getLevel(),ac.isPetAttack(),ac,itoption.getValue2());
					m.dos.writeInt(vl2);
				}
				if(size > option.size()){
					if(isVersion280){
						m.dos.writeShort(NameOptionItem.SO_LAN_RANDOM_PP);
					}else{
						m.dos.writeByte(NameOptionItem.SO_LAN_RANDOM_PP);
					}
					m.dos.writeByte(Item.COLOR_ITEM_RED);
					m.dos.writeInt(ac.SoLanCoTheRandom());
					m.dos.writeInt(0);
				}
				m.dos.writeByte(ac.getIndexNglCaiTao());
			}
			m.dos.writeInt(money);
		}catch (IOException e) {
		}
		return m;
	}
//	public static Message createMsgFriendList(Char p,String nameList,int type_top){
//		Message m=new Message(CMD_SERVER.CMD_FRIEND_MANAGER);
//		try {
//			m.dos.writeByte(4);
//			m.dos.writeUTF(nameList);// danh sach ban be
//			m.dos.writeByte(type_top);// 0-danh sach ban be,
//		
//			//Fix mat ban be
//			Vector<CharInfo> allFriend = new Vector<CharInfo>();
//			for (String name : p.friendList.values()) {
//				Char pf = CharManager.instance.getCharByCharName(name);
//				CharInfo charinfo=null;
//				if(pf!=null){
//					charinfo = Map.createCharInfo(pf);
//				}else {
//					charinfo =Database.instance.getInfoChar(name);
//					if(charinfo!=null)
//					charinfo.name=Char.getUnRealName(name);
//				}
//				if(charinfo==null){
//					continue;
//				}
//				allFriend.add(charinfo);
//			}
//			m.dos.writeByte(allFriend.size()>127?127:allFriend.size());
//			for(int k=0;k<allFriend.size();k++){
//				CharInfo charinfo = allFriend.get(k);
//				m.dos.writeUTF(charinfo.name);
//				m.dos.writeByte(charinfo.headStyle);
//				m.dos.writeByte(charinfo.eye);
//				m.dos.writeByte(charinfo.hair);
//				if(!p.isVersion32()){
//					m.dos.writeInt(0);
//					m.dos.writeLong(0);
//				}
//				m.dos.writeShort(charinfo.level);
//				m.dos.writeByte(charinfo.wearingItem.size());
//				for(int i=0;i<charinfo.wearingItem.size();i++){
//					ItemInfo item=charinfo.wearingItem.get(i);
//					if(!p.isVersion35() && Item.isWeapone(Map.itemTemplates.get((int)item.idTemplate).type) && Map.itemTemplates.get((int)item.idTemplate).lvItem>=80){
//						m.dos.writeByte(0);
//					}else{
//						m.dos.writeByte(Map.itemTemplates.get((int)item.idTemplate).idPart);
//					}
//					//System.out.println(Map.itemTemplates.get((int)item.idTemplate).name+"_"+Map.itemTemplates.get((int)item.idTemplate).idPart);
//					if(!p.isVersion28()){
//						m.dos.writeShort(item.level);
////						m.dos.writeByte(Map.itemTemplates.get((int)item.idTemplate).type);
//						int typeItem=Map.itemTemplates.get((int)item.idTemplate).type;
//						if(typeItem>11){
//							m.dos.writeByte(11);	
//						}else
//						m.dos.writeByte(typeItem);
//						m.dos.writeByte(item.plus);
//					}else{
////						m.dos.writeByte(Map.itemTemplates.get((int)item.idTemplate).type);
//						int typeItem=Map.itemTemplates.get((int)item.idTemplate).type;
//						if(typeItem>11){
//							m.dos.writeByte(11);	
//						}else
//						m.dos.writeByte(typeItem);
//					}
//				}
//				m.dos.writeByte(CharManager.instance.getCharByCharName(charinfo.name)==null?0:1);
////				if(p.isVersion28()){
//				Clan clan = Clan.ALL_CLAN_GAME.get(charinfo.idClan);
//				if(clan!=null){
//					 m.dos.writeShort(clan.clanIcon);
//					 m.dos.writeUTF(clan.aliasName);
//					 m.dos.writeByte(charinfo.levelInClan);					
//				}else m.dos.writeShort(-1);
////				}
//			}
//			///
//		
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return m;
//	}

}
