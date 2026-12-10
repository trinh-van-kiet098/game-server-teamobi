package data;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;

import real.Char;
import real.TreeInfo;
import server.TeamServer;
import util.Cout;

public class DataGame {
	public static byte[][]dataMonster;
	public static byte[][][]imgMonster;
//	public static byte[][]imgMonster2;
//	public static byte[][]imgMonster3;
//	public static byte[][]imgMonster4;
	
	public static byte[][][]imgIconItem;
	public static byte[][][]imgIconSkill;
	public static byte[][][]imgIconSkillMo;
	public static byte[][][]imgIconClan;
	
	public static byte[][][]imgEffSkillCode;
//	public static byte[][]imgIconItem2;
//	public static byte[][]imgIconItem3;
//	public static byte[][]imgIconItem4;
	
	public static byte[][][]imgNpc, imgIconNpc;
	public static byte[][]dataNpc;
//	public static byte[][]imgNpc2;
//	public static byte[][]imgNpc3;
//	public static byte[][]imgNpc4;
	public static byte[]dataChunk;
	public static byte[]dataBitmap;
	public static byte[][]dataChunkPrivate;
	public static Message[] msgDataChunkPrivate;
	
	
	public static Vector<byte[]>imgChar=new Vector<byte[]>();
	public static Vector<byte[]>imgChar2=new Vector<byte[]>();
	public static Vector<byte[]>imgChar3=new Vector<byte[]>();
	public static Vector<byte[]>imgChar4=new Vector<byte[]>();
	
	public static Vector<byte[]>dataItemMap=new Vector<byte[]>();
	public static Vector<byte[]>dataDynamicEff=new Vector<byte[]>();
	public static byte[][][]imgDynamicEff;
	
	public static Vector<byte[]>imgItemMap=new Vector<byte[]>();
	public static Vector<byte[]>imgItemMap2=new Vector<byte[]>();
	public static Vector<byte[]>imgItemMap3=new Vector<byte[]>();
	public static Vector<byte[]>imgItemMap4=new Vector<byte[]>();
	
	public static Vector<Vector<Vector<byte[]>>>imgBigMap=new Vector<Vector<Vector<byte[]>>>();
	public static byte changeRotate(byte rotate) {
		switch (rotate) {
		case 0:
			return 0;//Sprite.TRANS_NONE;
		case 1:
			return 1;//Sprite.TRANS_MIRROR_ROT180;
		case 2:
			return 4;//Sprite.TRANS_MIRROR_ROT270;
		case 3:
			return 7;//Sprite.TRANS_MIRROR_ROT90;
		case 4:
			return 3;//Sprite.TRANS_ROT180;
		case 5:
			return 5;//Sprite.TRANS_ROT90;
		case 6:
			return 6;//Sprite.TRANS_ROT270;
		case 7:
			return 2;//Sprite.TRANS_MIRROR;
		}
		return 0;//Sprite.TRANS_NONE;
	}
	
	public static int idPart[]={
		/*12,13,21,22,23,27,30,36,
		39,40,41,45,49,50,54,57,
		58,63,66,67,68,71,72,76,
		77,201,203,205,207,209,211,
		213,215,217,229,231,233,235,
		237,249,251,253,255,257,259,
		261,263,265,267,269,271,273,
		275,277,279,281,283,285,287,
		289,291,293,295,297,319,321,
		323,325,327,29,38,47,56,65,
		73,74,202,204,206,208,210,212,
		214,216,218,230,232,234,236,238
		,250,252,254,256,258,260,262,264,
		266,268,270,272,274,276,278,280,
		282,284,286,288,290,292,294,296,
		320,322,324,326,328,14,61,8,10,
		33,51,34,60,52,
		4,9,11*/
		0,4,8,9,10,11,12,13,14,21,22,23,27,29,
		30,31,32,33,34,36,38,39,40,41,45,47,49,50,51,52,54,56,
		57,58,60,61,63,65,66,67,68,71,72,73,83,74,75,76,77,201,202,203,
		204,205,206,207,208,209,210,211,212,213,214,215,216,217,218,229,230,231,232,233,234,
		235,236,237,238,249,250,251,252,253,254,255,256,257,
		258,259,260,261,262,263,264,265,266,267,268,269,270,271,272,273,274,275,276,277,278,279,280,281,
		282,283,284,285,286,287,288,289,290,291,292,293,294,295,296,297,298,299,300,301,302,303,304,305,306,307,308,
		309,310,311,312,313,314,315,316,317,318,319,320,321,322,323,324,325,326,327,328,329,330,331,332,333,334,335,336,337,338,
		
		339,340,341,342,343,344,345,346,347,348,349,350,351,352,353,354,355,356,357,358,359,360,361,362,363,364,365,366,367,368,
		369,370,371,372,373,374,375,376,377,378,379,380,381,382,383,384,385,386,387,388,389,390,391,392,393,394,395,396,397,398,399,400,
		401,402,403,404,405,406,407,417,418,419,422,423,424,425,426,427,428,429,430,431,432,433,434,435,436,437,438,439,
		440,441,442,443,444,445,446,447,448,449,450,451,452,453,454,
		455,456,457,458,459,460,461,462,463,464,465,466,467,468,469,470,471,472,473,474,475,476,477,478,479,480
	};
	public static int idBigImgPart[]={
		0,4,8,9,10,11,12,13,14,21,22,23,27,29,
		30,31,32,33,34,36,38,39,40,41,45,47,49,50,51,52,54,56,
		57,58,60,61,63,65,66,67,68,71,72,73,83,74,75,76,77,201,202,203,
		204,205,206,207,208,209,210,211,212,213,214,215,216,217,218,229,230,231,232,233,234,
		235,236,237,238,249,250,251,252,253,254,255,256,257,
		258,259,260,261,262,263,264,265,266,267,268,269,270,271,272,273,274,275,276,277,278,279,280,281,
		282,283,284,285,286,287,288,289,290,291,292,293,294,295,296,297,298,299,300,301,302,303,304,305,306,307,308,
		309,310,311,312,313,314,315,316,317,318,319,320,321,322,323,324,325,326,327,328,329,330,331,332,333,334,335,336,337,338,
		
		339,340,341,342,343,344,345,346,347,348,349,350,351,352,353,354,355,356,357,358,359,360,361,362,363,364,365,366,367,368,
		369,370,371,372,373,374,375,376,377,378,379,380,381,382,383,384,385,386,387,388,389,390,391,392,393,394,395,396,397,398,399,400,
		401,402,403,404,405,406,407,417,418,419,422,423,424,425,426,427,428,429,430,431,432,433,434,435,436,437,438,439,
		440,441,442,443,444,445,446,447,448,449,450,451,452,453,454,
		455,456,457,458,459,460,461,462,463,464,465,466,467,468,469,470,471,472,473,474,475,476,477,478,479,480
	};
	public static Hashtable<Integer, Integer>h_id_big=new Hashtable<Integer, Integer>();
	public static void loadChunkPrivate(int chunkID){
		if(chunkID==-1)
			return;
		DataInputStream dis = null;
		FileInputStream fis=null;
		try {
//				dis=new DataInputStream(mSystem.getResourceAsStream("/datahd/chunkdata/chunk"+chunkID));
				fis=new FileInputStream("data/datachar/chunkdata/chunk"+chunkID);
				dis=new DataInputStream(fis);
				if(dis!=null){
					Chunk chunk=new Chunk();
//					Chunk.arr[i] = new Chunk();
					chunk.type = dis.readByte();
					chunk.idBig = dis.readShort();
					for(int k=0;k<52;k++){
						chunk.listIDChunkPaint[k]=dis.readShort();
					}
					chunk.chunkData = new ChunkData[dis.readByte()];
//					System.out.println("tong frame: "+chunk.chunkData.length);
					for (int j = 0; j < chunk.chunkData.length; j++) {
						chunk.chunkData[j] = new ChunkData();
						chunk.chunkData[j].index = dis.readByte();
						chunk.chunkData[j].dx = dis.readByte();
						chunk.chunkData[j].dy = dis.readByte();
					}
					int allsmallimg=dis.readByte();
					chunk.allSmallImg=new SmallImage[allsmallimg];
					for(int j=0;j<allsmallimg;j++){
						int id=dis.readUnsignedByte();
						chunk.allSmallImg[id]=new SmallImage(id,dis.readUnsignedByte(),dis.readUnsignedByte(),dis.readUnsignedByte(),dis.readUnsignedByte());
					}
					Chunk.arr[chunkID]=chunk;
//					Chunk.arr.put(chunkID+"", chunk);
				}
				try {
					dis.close();
				} catch (Exception e) {
				}
		} catch (Exception e) {
//			e.printStackTrace();
			System.out.println("KO TIM THAY CHUNK: "+chunkID);
		}
	}
	public static int MAX_CHUNK=481/*339*//*369*/;
	public static void loadChunk(){
		int i = 0;
		DataInputStream dis = null;
		FileInputStream fis=null;
//		System.out.println("TONG SO CHUNK DANG DUNG: "+idPart.length);
		try {
//			dis = new DataInputStream(new ByteArrayInputStream(data));
			fis=new FileInputStream("data/datachar/chunk");
			dis=new DataInputStream(fis);
			Chunk.demo = new ChunkDemo[5]; // hard code 48 * 4
			for (i = 0; i < Chunk.demo.length; i++) {
				Chunk.demo[i] = new ChunkDemo();
				Chunk.demo[i].iconBegin = dis.readShort();
				Chunk.demo[i].templates = new ChunkTemplate[52];
				for (int j = 0; j < Chunk.demo[i].templates.length; j++) {
					Chunk.demo[i].templates[j] = new ChunkTemplate();
					Chunk.demo[i].templates[j].id = dis.readShort();
					if(Chunk.demo[i].templates[j].id != 0){
						Chunk.demo[i].templates[j].rotate = changeRotate(dis.readByte());
						Chunk.demo[i].templates[j].paintId = dis.readByte();
						Chunk.demo[i].templates[j].dx = dis.readByte();
						Chunk.demo[i].templates[j].dy = dis.readByte();
					}
				}
			}
			int size=dis.readShort();
//			System.err.println("TONG SO CHUNK: "+size);
			size=MAX_CHUNK;
			Chunk.arr = new Chunk[size];
			for(int j=0;j<size;j++){
				loadChunkPrivate(j);
			}
//			for (i = 0; i < Chunk.arr.length; i++) {
//				Chunk.arr[i] = new Chunk();
//				Chunk.arr[i].type = dis.readByte();
//				Chunk.arr[i].idBig = dis.readShort();
//				//System.out.println("CHUNK "+i);
//				for(int k=0;k<52;k++){
//					Chunk.arr[i].listIDChunkPaint[k]=dis.readShort();
////					Chunk.arr[i].listIDChunkPaint[k]=dis.readByte();
////					System.out.print(Chunk.arr[i].listIDChunkPaint[k]+",");
//				}
//				//System.out.println("");
//				Chunk.arr[i].chunkData = new ChunkData[dis.readByte()];
//				for (int j = 0; j < Chunk.arr[i].chunkData.length; j++) {
//					Chunk.arr[i].chunkData[j] = new ChunkData();
//					Chunk.arr[i].chunkData[j].index = dis.readByte();
//					Chunk.arr[i].chunkData[j].dx = dis.readByte();
//					Chunk.arr[i].chunkData[j].dy = dis.readByte();
//				}
//				int allsmallimg=dis.readByte();
////				System.out.println(Chunk.arr[i].chunkData.length+" ALL SMALL: "+allsmallimg);
//				Chunk.arr[i].allSmallImg=new SmallImage[allsmallimg];
//				for(int j=0;j<allsmallimg;j++){
//					int id=dis.readUnsignedByte();
//					Chunk.arr[i].allSmallImg[id]=new SmallImage(id,dis.readUnsignedByte(),dis.readUnsignedByte(),dis.readUnsignedByte(),dis.readUnsignedByte());
//				}
//			}
			Cout.println("Chunk.arr.length: " + Chunk.arr.length);
		} catch (Exception ex) {
			System.out.println("KHONG LOAD DC DATA");
			ex.printStackTrace();
		} finally {
			try {
				dis.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		readBitmap();
		readSkill();
	}
	public static int[][] arr;
	public static void readBitmap() {
		DataInputStream dis = null;
		FileInputStream fis=null;
		try {
			fis=new FileInputStream("imgchar/bitmap");
			dis=new DataInputStream(fis);
			int size = dis.readByte();
			arr = new int[dis.readShort()][size];
			for (int i = 0; i < arr.length; i++) {
				arr[i][0] = dis.readByte();
				if(arr[i][0] < 0){
					arr[i][0] = 0;
					arr[i][1] = 256;
					arr[i][2] = 256;
					arr[i][3] = 1;
					arr[i][4] = 1;
				}
				else{
					arr[i][1] = dis.readShort();
					arr[i][2] = dis.readShort();
					arr[i][3] = dis.readShort();
					arr[i][4] = dis.readShort();
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				dis.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	public static void readSkill() {
		if(true)
			return;
	}
	static byte VERSION_CHUNK=0;
	public static Message msgDataChunk=new Message(CMD_SERVER.CMD_GET_CHUNK_DATA);
	public static void sendByteDataChunk(Session s,Message msg){
		try {
			byte vs=msg.dis.readByte();
			int idChunk=-1;// cai nay danh cho ban j2me
			try {
				idChunk=msg.dis.readShort();
			} catch (Exception e) {
			}
			int zoomlevel=0;
			try {
				zoomlevel=msg.dis.readByte();
			} catch (Exception e) {
				
			}
			int firmWare=-1;
			try {
				firmWare=msg.dis.readByte();
			} catch (Exception e) {
			}
				if(s.isJ2ME()){
					if(idChunk>-1){
						/*
//						System.out.println("CLIENKT REQUEST LAY chunk "+idChunk);
						Message m=new Message(CMD_SERVER.CMD_GET_CHUNK_DATA);
						m.dos.writeByte(VERSION_CHUNK);
						m.dos.writeInt(1);
						for(int i=0;i<idPart.length;i++){
							if(idPart[i]==idChunk){
//								System.out.println("DATA id: "+idPart[i]);
								m.dos.writeShort(idPart[i]);
//								System.out.println("DATA LEN: "+dataChunkPrivate[idPart[i]].length);
								m.dos.writeShort(dataChunkPrivate[idPart[i]].length);
								m.dos.write(dataChunkPrivate[idPart[i]]);
								break;
							}
						}
						s.sendMessage(m);
						*/
//						System.out.println("gui thong tin chunkdata");
						s.sendMessage(msgDataChunkPrivate[idChunk]);
					}
				}else{
//					System.out.println("gui chunkdata all");
					s.sendMessage(msgDataChunk);
					/*if(VERSION_CHUNK!=vs){// gui toan bo cap nhat hinh anh ve cho client
						boolean isSendData=(firmWare==Session.ANDROID||firmWare==Session.ANDROID_STORE);
						if(zoomlevel>0&&isSendData){
							for(int i=0;i<msgItemMap.get(zoomlevel-1).size();i++){
								Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
								m.dos.writeShort(i+20000);
								m=msgItemMap.get(zoomlevel-1).get(i);
								s.sendMessage(m);
							}
							for(int i=0;i<msgMons.get(zoomlevel-1).size();i++){
								Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
								m.dos.writeShort(i);
								m=msgMons.get(zoomlevel-1).get(i);
								s.sendMessage(m);
							}
							for(int i=0;i<msgItemEffSkill.get(zoomlevel-1).size();i++){
								Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
								m.dos.writeShort(i+ID_EFFECT_SKILL);
								m=msgItemEffSkill.get(zoomlevel-1).get(i);
								s.sendMessage(m);
							}
							for(int i=0;i<msgChar.get(zoomlevel-1).size();i++){
								Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
								m.dos.writeShort(i+10100);
								m=msgChar.get(zoomlevel-1).get(i);
								s.sendMessage(m);
							}
							
						}
					}*/
				}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void sendInfoDataImage2Client(Session s,int firmWare,int zoomlevel){
		try {
			boolean isSendData=(firmWare==Session.ANDROID||firmWare==Session.ANDROID_STORE);
			if(zoomlevel>0&&isSendData){
				for(int i=0;i<msgItemMap.get(zoomlevel-1).size();i++){
					Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
					m.dos.writeShort(i+20000);
					m=msgItemMap.get(zoomlevel-1).get(i);
					s.sendMessage(m);
				}
				for(int i=0;i<msgMons.get(zoomlevel-1).size();i++){
					Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
					m.dos.writeShort(i);
					m=msgMons.get(zoomlevel-1).get(i);
					s.sendMessage(m);
				}
				for(int i=0;i<msgItemEffSkillTool.get(zoomlevel-1).size();i++){
					Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
					m.dos.writeShort(i+ID_EFFECT_SKILL_TOOL);
					m=msgItemEffSkillTool.get(zoomlevel-1).get(i);
					s.sendMessage(m);
				}
				for(int i=0;i<msgChar.get(zoomlevel-1).size();i++){
					Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
					m.dos.writeShort(i+10100);
					m=msgChar.get(zoomlevel-1).get(i);
					s.sendMessage(m);
				}
			}
		} catch (Exception e) {
		}
		
	}
	public static void loadMsgDataChunk(){
		try {
			msgDataChunk=new Message(CMD_SERVER.CMD_GET_CHUNK_DATA);
			msgDataChunk.dos.writeByte(VERSION_CHUNK);
			msgDataChunk.dos.writeInt(idPart.length);// so luong part su dung
			for(int i=0;i<idPart.length;i++){
				msgDataChunk.dos.writeShort(idPart[i]);
				msgDataChunk.dos.writeShort(dataChunkPrivate[idPart[i]].length);
				msgDataChunk.dos.write(dataChunkPrivate[idPart[i]]);
			}
			for(int i=0;i<idPart.length;i++){
				msgDataChunk.dos.writeShort(idPart[i]);
				msgDataChunk.dos.writeShort(idBigImgPart[i]);
			}
			msgDataChunk.toByteArray();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void load(){
		try {
			for(int i=0;i<idBigImgPart.length;i++){
				h_id_big.put(idPart[i], idBigImgPart[i]);
			}
			loadChunk();
			FileInputStream fis=null;
			DataInputStream dis=null;
			
			try {
				fis=new FileInputStream("data/datachar/chunk");
				dis=new DataInputStream(fis);
				dataChunk=new byte[dis.available()];
				dis.read(dataChunk,0,dataChunk.length);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				fis=new FileInputStream("data/datachar/bitmap");
				dis=new DataInputStream(fis);
				dataBitmap=new byte[dis.available()];
				dis.read(dataBitmap,0,dataBitmap.length);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			try {
				dataChunkPrivate=new byte[MAX_CHUNK][];
				msgDataChunkPrivate=new Message[MAX_CHUNK];
				for(int i=0;i<dataChunkPrivate.length;i++){
					try {
						fis=new FileInputStream("data/datachar/chunkdata/chunk"+i);
						dis=new DataInputStream(fis);
						dataChunkPrivate[i]=new byte[dis.available()];
						dis.read(dataChunkPrivate[i],0,dataChunkPrivate[i].length);
						try {
							dis.close();
						} catch (Exception e) {
						}
						try {
							fis.close();
						} catch (Exception e) {
						}
						msgDataChunkPrivate[i]=new Message(CMD_SERVER.CMD_GET_CHUNK_DATA);
						msgDataChunkPrivate[i].dos.writeByte(VERSION_CHUNK);
						msgDataChunkPrivate[i].dos.writeInt(1);
						msgDataChunkPrivate[i].dos.writeShort(i);
						msgDataChunkPrivate[i].dos.writeShort(dataChunkPrivate[i].length);
						msgDataChunkPrivate[i].dos.write(dataChunkPrivate[i]);
						// write idbigimage cua chunk hien tai de tai su dung hinh
						msgDataChunkPrivate[i].dos.writeShort(i);
						if(h_id_big.get(i)!=null){
							msgDataChunkPrivate[i].dos.writeShort(h_id_big.get(i));
						}else {
							msgDataChunkPrivate[i].dos.writeShort(-1);
						}
						
						msgDataChunkPrivate[i].toByteArray();
					} catch (Exception e) {
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			
			int total=194;
			dataMonster=new byte[total][];
			imgMonster=new byte[4][total][];
			for(int i=0;i<total;i++){
				try {
					fis=new FileInputStream("data/datamons/"+i+"");
					dis=new DataInputStream(fis);
					dataMonster[i]=new byte[dis.available()];
					dis.read(dataMonster[i], 0, dataMonster[i].length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/imgmons/x1/"+i+".png");
					dis=new DataInputStream(fis);
					imgMonster[0][i]=new byte[dis.available()];
					dis.read(imgMonster[0][i], 0, imgMonster[0][i].length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/imgmons/x2/"+i+".png");
					dis=new DataInputStream(fis);
					imgMonster[1][i]=new byte[dis.available()];
					dis.read(imgMonster[1][i], 0, imgMonster[1][i].length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/imgmons/x3/"+i+".png");
					dis=new DataInputStream(fis);
					imgMonster[2][i]=new byte[dis.available()];
					dis.read(imgMonster[2][i], 0, imgMonster[2][i].length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/imgmons/x4/"+i+".png");
					dis=new DataInputStream(fis);
					imgMonster[3][i]=new byte[dis.available()];
					dis.read(imgMonster[3][i], 0, imgMonster[3][i].length);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			total=46;
			imgIconSkill=new byte[4][total][];
			imgIconSkillMo=new byte[4][total][];
			for(int i=0;i<total;i++){
				try {
					fis=new FileInputStream("data/iconskill/x1/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkill[0][i]=new byte[dis.available()];
					dis.read(imgIconSkill[0][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconskill/x1/iconmo/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkillMo[0][i]=new byte[dis.available()];
					dis.read(imgIconSkillMo[0][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					///////////////
					fis=new FileInputStream("data/iconskill/x2/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkill[1][i]=new byte[dis.available()];
					dis.read(imgIconSkill[1][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconskill/x2/iconmo/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkillMo[1][i]=new byte[dis.available()];
					dis.read(imgIconSkillMo[1][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					//////////////////
					fis=new FileInputStream("data/iconskill/x3/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkill[2][i]=new byte[dis.available()];
					dis.read(imgIconSkill[2][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconskill/x3/iconmo/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkillMo[2][i]=new byte[dis.available()];
					dis.read(imgIconSkillMo[2][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					//////////
					fis=new FileInputStream("data/iconskill/x4/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkill[3][i]=new byte[dis.available()];
					dis.read(imgIconSkill[3][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconskill/x4/iconmo/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconSkillMo[3][i]=new byte[dis.available()];
					dis.read(imgIconSkillMo[3][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				
			}
			total=133;
			imgEffSkillCode=new byte[4][total][];
			for(int i=0;i<total;i++){
				try {
					fis=new FileInputStream("data/effskill/x1/hu"+i+".png");
					dis=new DataInputStream(fis);
					imgEffSkillCode[0][i]=new byte[dis.available()];
					dis.read(imgEffSkillCode[0][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/effskill/x2/hu"+i+".png");
					dis=new DataInputStream(fis);
					imgEffSkillCode[1][i]=new byte[dis.available()];
					dis.read(imgEffSkillCode[1][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/effskill/x3/hu"+i+".png");
					dis=new DataInputStream(fis);
					imgEffSkillCode[2][i]=new byte[dis.available()];
					dis.read(imgEffSkillCode[2][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/effskill/x4/hu"+i+".png");
					dis=new DataInputStream(fis);
					imgEffSkillCode[3][i]=new byte[dis.available()];
					dis.read(imgEffSkillCode[3][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				
			}
			total=880;
			imgIconItem=new byte[4][total][];
			for(int i=0;i<total;i++){
				try {
					fis=new FileInputStream("data/icon/x1/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconItem[0][i]=new byte[dis.available()];
					dis.read(imgIconItem[0][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/icon/x2/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconItem[1][i]=new byte[dis.available()];
					dis.read(imgIconItem[1][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/icon/x3/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconItem[2][i]=new byte[dis.available()];
					dis.read(imgIconItem[2][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/icon/x4/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconItem[3][i]=new byte[dis.available()];
					dis.read(imgIconItem[3][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				} catch (Exception e) {
					// TODO: handle exception
				}
				
			}
			total=50;
			imgIconClan=new byte[4][total][];
			for(int i=0;i<total;i++){
				try{
					fis=new FileInputStream("data/iconclan/x1/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconClan[0][i]=new byte[dis.available()];
					dis.read(imgIconClan[0][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconclan/x2/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconClan[1][i]=new byte[dis.available()];
					dis.read(imgIconClan[1][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconclan/x3/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconClan[2][i]=new byte[dis.available()];
					dis.read(imgIconClan[2][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/iconclan/x4/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconClan[3][i]=new byte[dis.available()];
					dis.read(imgIconClan[3][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				}catch(Exception ee){
					
				}
			}
			total=418;
			imgDynamicEff=new byte[4][total][];
			for(int i=0;i<total;i++){
				try {
					fis=new FileInputStream("data/skill/"+i);
					dis=new DataInputStream(fis);
					byte data[]=new byte[dis.available()];
					dis.read(data);
					dataDynamicEff.add(data);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				} catch (Exception e) {
					dataDynamicEff.add(new byte[0]);
				}
				try {
					fis=new FileInputStream("data/skill/x1/"+i+".png");
					dis=new DataInputStream(fis);
					imgDynamicEff[0][i]=new byte[dis.available()];
					dis.read(imgDynamicEff[0][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				} catch (Exception e) {
				}
				
				try{
					fis=new FileInputStream("data/skill/x2/"+i+".png");
					dis=new DataInputStream(fis);
					imgDynamicEff[1][i]=new byte[dis.available()];
					dis.read(imgDynamicEff[1][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/skill/x3/"+i+".png");
					dis=new DataInputStream(fis);
					imgDynamicEff[2][i]=new byte[dis.available()];
					dis.read(imgDynamicEff[2][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/skill/x4/"+i+".png");
					dis=new DataInputStream(fis);
					imgDynamicEff[3][i]=new byte[dis.available()];
					dis.read(imgDynamicEff[3][i]);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
				}catch (Exception e) {
				}
			}
			// load hinh npc
			total=91;
			imgNpc=new byte[4][total][];
		
			dataNpc = new byte[total][];
//			imgNpc2=new byte[total][];
//			imgNpc3=new byte[total][];
//			imgNpc4=new byte[total][];
			for(int i=0;i<total;i++){
				//data
				fis=new FileInputStream("data/npc/data/"+i);
				dis=new DataInputStream(fis);
				dataNpc[i]=new byte[dis.available()];
				dis.read(dataNpc[i], 0, dataNpc[i].length);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				//--data
				
				fis=new FileInputStream("data/npc/x1/"+i+".png");
				dis=new DataInputStream(fis);
				imgNpc[0][i]=new byte[dis.available()];
				dis.read(imgNpc[0][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				
				fis=new FileInputStream("data/npc/x2/"+i+".png");
				dis=new DataInputStream(fis);
				imgNpc[1][i]=new byte[dis.available()];
				dis.read(imgNpc[1][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				fis=new FileInputStream("data/npc/x3/"+i+".png");
				dis=new DataInputStream(fis);
				imgNpc[2][i]=new byte[dis.available()];
				dis.read(imgNpc[2][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				fis=new FileInputStream("data/npc/x4/"+i+".png");
				dis=new DataInputStream(fis);
				imgNpc[3][i]=new byte[dis.available()];
				dis.read(imgNpc[3][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
			}
			total=105;
			imgIconNpc=new byte[4][total][];
			for(int i=0;i<total;i++){
				//icon
				try {
				
					fis=new FileInputStream("data/npc/x1/icon/"+i+".png");
					dis=new DataInputStream(fis);
					imgIconNpc[0][i]=new byte[dis.available()];
					dis.read(imgIconNpc[0][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				} catch (Exception e) {
					// TODO: handle exception
				}
				// icon
				//
				
				//icon
				try{
				fis=new FileInputStream("data/npc/x2/icon/"+i+".png");
				dis=new DataInputStream(fis);
				imgIconNpc[1][i]=new byte[dis.available()];
				dis.read(imgIconNpc[1][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				} catch (Exception e) {
					// TODO: handle exception
				}
				//icon
				try{
				fis=new FileInputStream("data/npc/x3/icon/"+i+".png");
				dis=new DataInputStream(fis);
				imgIconNpc[2][i]=new byte[dis.available()];
				dis.read(imgIconNpc[2][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				} catch (Exception e) {
					// TODO: handle exception
				}
				// icon
				
				//icon
				try{
				fis=new FileInputStream("data/npc/x4/icon/"+i+".png");
				dis=new DataInputStream(fis);
				imgIconNpc[3][i]=new byte[dis.available()];
				dis.read(imgIconNpc[3][i]);
				try {
					dis.close();
				} catch (Exception e) {
				}
				try {
					fis.close();
				} catch (Exception e) {
				}
				} catch (Exception e) {
				}
				// icon
			}
			int i=0;
			while(true){
				try {
					fis=new FileInputStream("imgchar/x1/big"+i+".png");
					dis=new DataInputStream(fis);
					byte[] dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgChar.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					
					fis=new FileInputStream("imgchar/x2/big"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgChar2.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("imgchar/x3/big"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgChar3.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("imgchar/x4/big"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgChar4.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					i++;
					
				} catch (Exception e) {
					if(i>=MAX_CHUNK){
						System.out.println("TONG SO HINH CHAR: "+i);
						break;
					}else {
						imgChar.add(new byte[0]);
						imgChar2.add(new byte[0]);
						imgChar3.add(new byte[0]);
						imgChar4.add(new byte[0]);
					}
					i++;
				}
			}
			i=0;
			while(true){
				try {
					fis=new FileInputStream("data/itemmap/t_treedata_"+i);
					dis=new DataInputStream(fis);
					byte[] dtimg=new byte[dis.available()];
					dis.read(dtimg);
					dataItemMap.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/itemmap/x1/tob_tree_"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgItemMap.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/itemmap/x2/tob_tree_"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgItemMap2.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/itemmap/x3/tob_tree_"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgItemMap3.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					fis=new FileInputStream("data/itemmap/x4/tob_tree_"+i+".png");
					dis=new DataInputStream(fis);
					dtimg=new byte[dis.available()];
					dis.read(dtimg);
					imgItemMap4.add(dtimg);
					try {
						dis.close();
					} catch (Exception e) {
					}
					try {
						fis.close();
					} catch (Exception e) {
					}
					
					i++;
				} catch (Exception e) {
					e.printStackTrace();
					break;
				}
			}
			TreeInfo.load();
			total=110;// tong so map hien tai
			for(i=0;i<total;i++){
				int j=0;
				Vector<Vector<byte[]>>data=new Vector<Vector<byte[]>>();
				data.add(new Vector<byte[]>());
				data.add(new Vector<byte[]>());
				data.add(new Vector<byte[]>());
				data.add(new Vector<byte[]>());
				imgBigMap.add(data);
				while(true){
					try {
						fis=new FileInputStream("data/imgmap/x1/m"+i+"/"+j+".png");
						dis=new DataInputStream(fis);
						byte[] dtimg=new byte[dis.available()];
						dis.read(dtimg);
						data.get(0).add(dtimg);
						try {
							dis.close();
						} catch (Exception e) {
						}
						try {
							fis.close();
						} catch (Exception e) {
						}
					} catch (Exception e) {
//						e.printStackTrace();
						break;					
					}
					try {
						fis=new FileInputStream("data/imgmap/x2/m"+i+"/"+j+".png");
						dis=new DataInputStream(fis);
						byte[] dtimg=new byte[dis.available()];
						dis.read(dtimg);
						data.get(1).add(dtimg);
						try {
							dis.close();
						} catch (Exception e) {
						}
						try {
							fis.close();
						} catch (Exception e) {
						}
					} catch (Exception e) {
//						e.printStackTrace();
						break;					
					}
					try {
						fis=new FileInputStream("data/imgmap/x3/m"+i+"/"+j+".png");
						dis=new DataInputStream(fis);
						byte[] dtimg=new byte[dis.available()];
						dis.read(dtimg);
						data.get(2).add(dtimg);
						try {
							dis.close();
						} catch (Exception e) {
						}
						try {
							fis.close();
						} catch (Exception e) {
						}
					} catch (Exception e) {
//						e.printStackTrace();
						break;					
					}
					try {
						fis=new FileInputStream("data/imgmap/x4/m"+i+"/"+j+".png");
						dis=new DataInputStream(fis);
						byte[] dtimg=new byte[dis.available()];
						dis.read(dtimg);
						data.get(3).add(dtimg);
						try {
							dis.close();
						} catch (Exception e) {
						}
						try {
							fis.close();
						} catch (Exception e) {
						}
					} catch (Exception e) {
//						e.printStackTrace();
						break;					
					}
					j++;
				}
//				System.out.println("LOAD MAP: "+i+" "+data.get(0).size());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		loadAllMsgImage();
		loadMsgDataGame();
		loadMsgDataChunk();
	}
	/*public static int ID_QUAI=0;
	public static int ID_ITEM=1000;
	public static int ID_NPC=10000;
	public static int ID_CHAR=10100;
	public static int ID_ITEM_MAP=20000;
	public static int ID_OTHER=23000;
	public static int ID_ICON_NPC=25000;*/
	public static void loadAllMsgImage(){
		createMsgGetAnyImageChar();
		createMsgGetAnyImageEffSkill();
		createMsgGetAnyImageIconNPC();
		createMsgGetAnyImageIconSkill();
		createMsgGetAnyImageItem();
		createMsgGetAnyImageItemClan();
		createMsgGetAnyImageItemMap();
		createMsgGetAnyImageMonster();
		createMsgGetAnyImageNPC();
	}
	
	static short versionImg = 40;
	static short versionImgx2 =1;
	static short versionImgx3 =1;
	static short versionImgx4 =1;
	static short nimg = 0;
	static short nimgx2 = 0;
	static short nimgx3 = 0;
	static short nimgx4 = 0;
	public static boolean isUpIos=false;
	public static void sendAllCharImg(Session s, short clientversionAll){
		try {
//			System.out.println("version : "+clientversionAll+" >> "+versionImg+" >> "+s.isIphone());
			short serverversionAll = -1;	
			short SumImage =0;	
			Vector<byte[]>imgCharSend=new Vector<byte[]>();
//			byte[][]imgDynamicEffSend=null;
			byte[][]imgEffSkillCodeSend=null;
//			byte[][]imgIconItemSend=null;
			byte[][]imgIconClanSend=null;
			byte[][]imgIconNpcSend=null;
			Vector<byte[]>imgItemMapSend=new Vector<byte[]>();
//			byte[][]imgMonsterSend=null;
			byte[][]imgNpcSend=null;
			serverversionAll = versionImg;
			SumImage = (short) (idPart.length/*+imgDynamicEff[0].length*/+imgIconNpc[0].length+imgEffSkillCode[0].length
					/*+imgIconItem[0].length*/+imgIconClan[0].length+imgItemMap.size()/*+imgMonster[0].length*/+imgNpc[0].length
					);
			if(s.zoomLevel<=1){
				imgCharSend=imgChar;
//				imgDynamicEffSend=imgDynamicEff[0];
				imgIconNpcSend=imgIconNpc[0];
				imgEffSkillCodeSend=imgEffSkillCode[0];
//				imgIconItemSend=imgIconItem[0];
				imgIconClanSend=imgIconClan[0];
				imgItemMapSend=imgItemMap;
//				imgMonsterSend=imgMonster[0];
				imgNpcSend=imgNpc[0];
			}
			else if(s.zoomLevel==2) {
//				serverversionAll =  versionImgx2;
//				SumImage = (short) (/*imgChar2.size()*/idPart.length+imgDynamicEff[0].length+imgIconNpc[0].length+imgEffSkillCode[0].length
//						+imgIconItem[0].length+imgIconClan[0].length+imgItemMap.size()+imgMonster[0].length+imgNpc[0].length
//					);
				imgCharSend=imgChar2;
//				imgDynamicEffSend=imgDynamicEff[1];
				imgIconNpcSend=imgIconNpc[1];
				imgEffSkillCodeSend=imgEffSkillCode[1];
//				imgIconItemSend=imgIconItem[1];
				imgIconClanSend=imgIconClan[1];
				imgItemMapSend=imgItemMap2;
//				imgMonsterSend=imgMonster[1];
				imgNpcSend=imgNpc[1];
			}
			else if(s.zoomLevel==3){
//				serverversionAll =  versionImgx3;
//				SumImage = (short) (idPart.length/*imgChar3.size()*/+imgDynamicEff[0].length+imgIconNpc[0].length+imgEffSkillCode[0].length
//						+imgIconItem[0].length+imgIconClan[0].length+imgItemMap.size()+imgMonster[0].length+imgNpc[0].length
//					);
				imgCharSend=imgChar3;
//				imgDynamicEffSend=imgDynamicEff[2];
				imgIconNpcSend=imgIconNpc[2];
				imgEffSkillCodeSend=imgEffSkillCode[2];
//				imgIconItemSend=imgIconItem[2];
				imgIconClanSend=imgIconClan[2];
				imgItemMapSend=imgItemMap3;
//				imgMonsterSend=imgMonster[2];
				imgNpcSend=imgNpc[2];
			}
			else if(s.zoomLevel==4){
//				serverversionAll =  versionImgx4;
//				SumImage = (short) (idPart.length/*imgChar4.size()*/+imgDynamicEff[0].length+imgIconNpc[0].length+imgEffSkillCode[0].length
//						+imgIconItem[0].length+imgIconClan[0].length+imgItemMap.size()+imgNpc[0].length
//					);
				imgCharSend=imgChar4;
//				imgDynamicEffSend=imgDynamicEff[3];
				imgIconNpcSend=imgIconNpc[3];
				imgEffSkillCodeSend=imgEffSkillCode[3];
//				imgIconItemSend=imgIconItem[3];
				imgIconClanSend=imgIconClan[3];
				imgItemMapSend=imgItemMap4;
//				imgMonsterSend=imgMonster[3];
				imgNpcSend=imgNpc[3];
			}
//			System.out.println(s.isPC()+" version : "+clientversionAll+" all img: "+SumImage);
//			if(clientversionAll!=serverversionAll){
			if((clientversionAll==-1||clientversionAll<40/*10*/)&&(!s.isIphone()||s.isIphone()&&!isUpIos)){
				if(s.isIphone()&&s.isVersion284()&&isUpIos){// ko cho iphone cap nhat all hinh
					SumImage=0;
					return;
				}
				Message m = new Message(CMD_SERVER.GET_ALL_DATA);		
				m.dos.writeByte(serverversionAll);
				m.dos.writeShort(SumImage);
				s.sendMessage(m);
				if(s.isIphone()&&s.isVersion284()){// ko cho iphone cap nhat all hinh
					return;
				}
				for(int i=0;i<idPart.length;i++){
					sendByteImg(s, idPart[i]+10100);
				}
				/*for(int i=0;i<imgCharSend.size();i++){
					sendByteImg(s, i+10100);
				}*/
//				for(int i=0;i<imgDynamicEffSend.length;i++){
//					sendByteImg(s, i+23000);
//				}
				for(int i=0;i<imgIconNpcSend.length;i++){
					sendByteImg(s, i+25000);
				}
				for(int i=0;i<imgEffSkillCodeSend.length;i++){
					sendByteImg(s, i+27500);
				}
//				for(int i=0;i<imgIconItemSend.length;i++){
//					sendByteImg(s, i+1000);
//				}
				for(int i=0;i<imgIconClanSend.length;i++){
					sendByteImg(s, i+28500);
				}
				for(int i=0;i<imgItemMapSend.size();i++){
					sendByteImg(s, i+20000);
				}
//				for(int i=0;i<imgMonsterSend.length;i++){
//					sendByteImg(s, i);
//				}
				for(int i=0;i<imgNpcSend.length;i++){
					sendByteImg(s, i+10000);
				}
				
			} else if(serverversionAll!=clientversionAll){
				int idEffSkillUpdate[]={
						428+ID_CHAR,429+ID_CHAR,430+ID_CHAR,431+ID_CHAR,434+ID_CHAR,437+ID_CHAR,
						440+ID_CHAR,441+ID_CHAR,442+ID_CHAR,443+ID_CHAR,444+ID_CHAR,
						445+ID_CHAR,446+ID_CHAR,447+ID_CHAR,448+ID_CHAR,449+ID_CHAR,
						450+ID_CHAR,451+ID_CHAR,452+ID_CHAR,453+ID_CHAR,454+ID_CHAR,
						432+ID_CHAR,455+ID_CHAR,456+ID_CHAR,457+ID_CHAR,458+ID_CHAR,
						459+ID_CHAR,460+ID_CHAR,461+ID_CHAR,462+ID_CHAR,
						463+ID_CHAR,464+ID_CHAR,465+ID_CHAR,466+ID_CHAR,
						359+ID_EFFECT_SKILL_TOOL,360+ID_EFFECT_SKILL_TOOL,361+ID_EFFECT_SKILL_TOOL,
						56+ID_NPC,78+ID_NPC,88+ID_NPC,
						115,// monster
						502+ID_ITEM,504+ID_ITEM,
						691+ID_ITEM,696+ID_ITEM,
						698+ID_ITEM,646+ID_ITEM,
						699+ID_ITEM,700+ID_ITEM,
						697+ID_ITEM,705+ID_ITEM
						,317+ID_EFFECT_SKILL_TOOL,318+ID_EFFECT_SKILL_TOOL
						,319+ID_EFFECT_SKILL_TOOL,320+ID_EFFECT_SKILL_TOOL
						,321+ID_EFFECT_SKILL_TOOL,322+ID_EFFECT_SKILL_TOOL
						,323+ID_EFFECT_SKILL_TOOL,324+ID_EFFECT_SKILL_TOOL
						,325+ID_EFFECT_SKILL_TOOL,326+ID_EFFECT_SKILL_TOOL
						,327+ID_EFFECT_SKILL_TOOL,328+ID_EFFECT_SKILL_TOOL
						,277+ID_EFFECT_SKILL_TOOL,293+ID_EFFECT_SKILL_TOOL
						,298+ID_EFFECT_SKILL_TOOL,303+ID_EFFECT_SKILL_TOOL
						,304+ID_EFFECT_SKILL_TOOL,316+ID_EFFECT_SKILL_TOOL
						,259+ID_EFFECT_SKILL_TOOL
						,140,142,169,170,171,172,173,174
				};
				if(s.isIphone()&&s.isVersion284()){// ko cho iphone cap nhat all hinh
					/*idEffSkillUpdate=new int[]{
							319+ID_EFFECT_SKILL_TOOL,320+ID_EFFECT_SKILL_TOOL
							,323+ID_EFFECT_SKILL_TOOL,324+ID_EFFECT_SKILL_TOOL
							,327+ID_EFFECT_SKILL_TOOL,328+ID_EFFECT_SKILL_TOOL
					};*/
					// dang duyet iphone nen se return
					if(isUpIos)
						return;
				}
//				System.out.println("cap nhat lai data moi "+clientversionAll);
				Message m = new Message(CMD_SERVER.GET_ALL_DATA);		
				m.dos.writeByte(serverversionAll);
				m.dos.writeShort(idEffSkillUpdate.length);
				s.sendMessage(m);
				for(int i=0;i<idEffSkillUpdate.length;i++){
					sendByteImg(s, idEffSkillUpdate[i]);
				}
				
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	public static Vector<Vector<Message>>msgMons=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageMonster(){
		msgMons.add(new Vector<Message>());
		msgMons.add(new Vector<Message>());
		msgMons.add(new Vector<Message>());
		msgMons.add(new Vector<Message>());
		
		for(int i=0;i<imgMonster[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i);
				m.dos.write(imgMonster[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgMons.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i);
				m.dos.write(imgMonster[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgMons.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i);
				m.dos.write(imgMonster[2][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgMons.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i);
				m.dos.write(imgMonster[3][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgMons.get(3).add(m);
		}
//		imgMonster=null;
	}
	public static Vector<Vector<Message>>msgItem=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageItem(){
		msgItem.add(new Vector<Message>());
		msgItem.add(new Vector<Message>());
		msgItem.add(new Vector<Message>());
		msgItem.add(new Vector<Message>());
		
		for(int i=0;i<imgIconItem[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+1000);
				m.dos.write(imgIconItem[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItem.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+1000);
				m.dos.write(imgIconItem[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItem.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+1000);
				m.dos.write(imgIconItem[2][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItem.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+1000);
				m.dos.write(imgIconItem[3][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItem.get(3).add(m);
		}
//		imgIconItem=null;
	}
	public static Vector<Vector<Message>>msgItemIconClan=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageItemClan(){
		msgItemIconClan.add(new Vector<Message>());
		msgItemIconClan.add(new Vector<Message>());
		msgItemIconClan.add(new Vector<Message>());
		msgItemIconClan.add(new Vector<Message>());
		
		for(int i=0;i<imgIconClan[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+28500);
				m.dos.write(imgIconClan[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemIconClan.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+28500);
				m.dos.write(imgIconClan[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemIconClan.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+28500);
				m.dos.write(imgIconClan[2][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemIconClan.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+28500);
				m.dos.write(imgIconClan[3][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemIconClan.get(3).add(m);
		}
		createMsgGetAnyImageItemClanShop();
//		imgIconItem=null;
	}
	public static Vector<Vector<Message>>msgIconClanShop=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageItemClanShop(){
		msgIconClanShop.add(new Vector<Message>());
		msgIconClanShop.add(new Vector<Message>());
		msgIconClanShop.add(new Vector<Message>());
		msgIconClanShop.add(new Vector<Message>());
		
		for(int i=0;i<imgIconClan[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+3000);
				m.dos.write(imgIconClan[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconClanShop.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+3000);
				m.dos.write(imgIconClan[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconClanShop.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+3000);
				m.dos.write(imgIconClan[2][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconClanShop.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+3000);
				m.dos.write(imgIconClan[3][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconClanShop.get(3).add(m);
		}
//		imgIconItem=null;
	}
	public static Vector<Vector<Message>>msgItemEffSkillTool=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageEffSkill(){
		msgItemEffSkillTool.add(new Vector<Message>());
		msgItemEffSkillTool.add(new Vector<Message>());
		msgItemEffSkillTool.add(new Vector<Message>());
		msgItemEffSkillTool.add(new Vector<Message>());
		
		for(int i=0;i<imgDynamicEff[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+23000);
				m.dos.write(imgDynamicEff[0][i]);
				m.toByteArray();
			} catch (Exception e) {
//				e.printStackTrace();
			}
			msgItemEffSkillTool.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+23000);
				m.dos.write(imgDynamicEff[1][i]);
				m.toByteArray();
			} catch (Exception e) {
//				e.printStackTrace();
			}
			msgItemEffSkillTool.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+23000);
				m.dos.write(imgDynamicEff[2][i]);
				m.toByteArray();
			} catch (Exception e) {
//				e.printStackTrace();
			}
			msgItemEffSkillTool.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+23000);
				m.dos.write(imgDynamicEff[3][i]);
				m.toByteArray();
			} catch (Exception e) {
//				e.printStackTrace();
			}
			msgItemEffSkillTool.get(3).add(m);
		}
//		imgDynamicEff=null;
	}
	public static Vector<Vector<Message>>msgNPC=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageNPC(){
		msgNPC.add(new Vector<Message>());
		msgNPC.add(new Vector<Message>());
		msgNPC.add(new Vector<Message>());
		msgNPC.add(new Vector<Message>());
		
		for(int i=0;i<imgNpc[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+10000);
				m.dos.write(imgNpc[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgNPC.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+10000);
				m.dos.write(imgNpc[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
//			if(!TeamServer.isServerLocal()){
				msgNPC.get(1).add(m);
				m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				try {
					m.dos.writeShort(i+10000);
					m.dos.write(imgNpc[2][i]);
					m.toByteArray();
				} catch (Exception e) {
				}
				msgNPC.get(2).add(m);
				m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				try {
					m.dos.writeShort(i+10000);
					m.dos.write(imgNpc[3][i]);
					m.toByteArray();
				} catch (Exception e) {
				}
				msgNPC.get(3).add(m);
//			}
		}
//		imgNpc=null;
	}
	public static Vector<Vector<Message>>msgChar=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageChar(){
		msgChar.add(new Vector<Message>());
		msgChar.add(new Vector<Message>());
		msgChar.add(new Vector<Message>());
		msgChar.add(new Vector<Message>());
		
		for(int i=0;i<imgChar.size();i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+10100);
				m.dos.write(imgChar.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgChar.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+10100);
				m.dos.write(imgChar2.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgChar.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+10100);
				m.dos.write(imgChar3.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgChar.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+10100);
				m.dos.write(imgChar4.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgChar.get(3).add(m);
		}
//		imgChar.removeAllElements();
//		imgChar2.removeAllElements();
//		imgChar3.removeAllElements();
//		imgChar4.removeAllElements();
	}
	public static Vector<Vector<Message>>msgItemMap=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageItemMap(){
		msgItemMap.add(new Vector<Message>());
		msgItemMap.add(new Vector<Message>());
		msgItemMap.add(new Vector<Message>());
		msgItemMap.add(new Vector<Message>());
		
		for(int i=0;i<imgItemMap.size();i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+20000);
				m.dos.write(imgItemMap.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemMap.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+20000);
				m.dos.write(imgItemMap2.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemMap.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+20000);
				m.dos.write(imgItemMap3.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemMap.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+20000);
				m.dos.write(imgItemMap4.get(i));
				m.toByteArray();
			} catch (Exception e) {
			}
			msgItemMap.get(3).add(m);
		}
//		imgItemMap.removeAllElements();
//		imgItemMap2.removeAllElements();
//		imgItemMap3.removeAllElements();
//		imgItemMap4.removeAllElements();
	}
	public static Vector<Vector<Message>>msgIconNPC=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageIconNPC(){
		msgIconNPC.add(new Vector<Message>());
		msgIconNPC.add(new Vector<Message>());
		msgIconNPC.add(new Vector<Message>());
		msgIconNPC.add(new Vector<Message>());
		
		for(int i=0;i<imgIconNpc[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+25000);
				m.dos.write(imgIconNpc[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconNPC.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+25000);
				m.dos.write(imgIconNpc[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconNPC.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+25000);
				m.dos.write(imgIconNpc[2][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconNPC.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+25000);
				m.dos.write(imgIconNpc[3][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgIconNPC.get(3).add(m);
		}
//		imgIconNpc=null;
	}
	public static Vector<Vector<Message>>msgEffSkillCode=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageIconSkill(){
		msgEffSkillCode.add(new Vector<Message>());
		msgEffSkillCode.add(new Vector<Message>());
		msgEffSkillCode.add(new Vector<Message>());
		msgEffSkillCode.add(new Vector<Message>());
		
		for(int i=0;i<imgEffSkillCode[0].length;i++){
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[0][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgEffSkillCode.get(0).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[1][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgEffSkillCode.get(1).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[2][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgEffSkillCode.get(2).add(m);
			m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			try {
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[3][i]);
				m.toByteArray();
			} catch (Exception e) {
			}
			msgEffSkillCode.get(3).add(m);
		}
//		imgEffSkillCode=null;
	}
	/*public static Vector<Vector<Message>>msgIconEffSkillCode=new Vector<Vector<Message>>();
	public static void createMsgGetAnyImageIconSkill(){
		msgIconEffSkillCode.add(new Vector<Message>());
		msgIconEffSkillCode.add(new Vector<Message>());
		msgIconEffSkillCode.add(new Vector<Message>());
		msgIconEffSkillCode.add(new Vector<Message>());
		
		for(int i=0;i<imgEffSkillCode[0].length;i++){
			try {
				Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[0][i]);
				m.toByteArray();
				msgIconEffSkillCode.get(0).add(m);
			} catch (Exception e) {
			}
			try {
				Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[1][i]);
				m.toByteArray();
				msgIconEffSkillCode.get(1).add(m);
			} catch (Exception e) {
			}
			try {
				Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[2][i]);
				m.toByteArray();
				msgIconEffSkillCode.get(2).add(m);
			} catch (Exception e) {
			}
			try {
				Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				m.dos.writeShort(i+27500);
				m.dos.write(imgEffSkillCode[3][i]);
				m.toByteArray();
				msgIconEffSkillCode.get(3).add(m);
			} catch (Exception e) {
			}
		}
	}*/
	 public static int ID_QUAI=0;
	 public static int ID_ITEM=1000;
	 public static int ID_NPC=10000;
	 public static int ID_CHAR=10100;
	 public static int ID_ITEM_MAP=20000;
	 public static int ID_EFFECT_SKILL_TOOL=23000;
	 public static int ID_ICON_NPC=25000;
	 public static int ID_ICON_SKILL=27000;
	 public static int ID_IMG_SKILL_CODE=27500;
	 public static int ID_IMG_ICON_CLAN=28500;
	 
	 
	 
	 public static void sendByteImg(Session s,int idImg){
			try {
				Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
				m.dos.writeShort(idImg);
				if(idImg>=0&&idImg<1000){// 1000 con quai
					m=msgMons.get(s.zoomLevel-1).get(idImg);
				}else if(idImg>=1000&&idImg<10000){//item
					int indeximg=idImg-1000;
					if(indeximg>=2000){
						m=msgIconClanShop.get(s.zoomLevel-1).get(indeximg-2000);
					}else{
						m=msgItem.get(s.zoomLevel-1).get(indeximg);
					}
				}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<25000){
					// imgeff
					m=msgItemEffSkillTool.get(s.zoomLevel-1).get(idImg-ID_EFFECT_SKILL_TOOL);
				}
				else if(idImg>=ID_NPC&&idImg<10100){// gui hinh npc ve
					m=msgNPC.get(s.zoomLevel-1).get(idImg-ID_NPC);
				}else if(idImg>=10100&&idImg<20000){// img char
					m=msgChar.get(s.zoomLevel-1).get(idImg-10100);
				}else if(idImg>=20000&&idImg<23000){
					m=msgItemMap.get(s.zoomLevel-1).get(idImg-20000);
				}else if(idImg>=ID_ICON_NPC&&idImg<(ID_ICON_NPC+200)){
					// icon npc
					m=msgIconNPC.get(s.zoomLevel-1).get(idImg-ID_ICON_NPC);
				}else if(idImg>=ID_ICON_SKILL&&idImg<(ID_ICON_SKILL+500)){
					// icon npc
					if(idImg<ID_ICON_SKILL+200)
						m.dos.write(imgIconSkill[s.zoomLevel-1][idImg-ID_ICON_SKILL]);
					else 
						m.dos.write(imgIconSkillMo[s.zoomLevel-1][idImg-ID_ICON_SKILL-200]);
				}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<(ID_EFFECT_SKILL_TOOL+500)){
					// img effect skill
					m=msgItemEffSkillTool.get(s.zoomLevel-1).get(idImg-ID_EFFECT_SKILL_TOOL);
				}else if(idImg>=ID_IMG_SKILL_CODE&&idImg<ID_IMG_ICON_CLAN){
					// img effect skill
					m=msgEffSkillCode.get(s.zoomLevel-1).get(idImg-ID_IMG_SKILL_CODE);
				}else if(idImg>=ID_IMG_ICON_CLAN){
					m=msgItemIconClan.get(s.zoomLevel-1).get(idImg-ID_IMG_ICON_CLAN);
				}
				
				s.sendMessage(m);
			} catch (Exception e) {
			}
		}
	public static void sendByteImg(Session s, Message msg){
		try {
			int idImg=msg.dis.readUnsignedShort();
			Message m=new Message(CMD_SERVER.GET_ANY_IMAGE);
			m.dos.writeShort(idImg);
			if(idImg>=0&&idImg<1000){// 1000 con quai
				m=msgMons.get(s.zoomLevel-1).get(idImg);
			}else if(idImg>=1000&&idImg<10000){//item
				int indeximg=idImg-1000;
				if(indeximg>=2000){
					m=msgIconClanShop.get(s.zoomLevel-1).get(indeximg-2000);
				}else{
					m=msgItem.get(s.zoomLevel-1).get(indeximg);
				}
			}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<25000){
				// imgeff
				m=msgItemEffSkillTool.get(s.zoomLevel-1).get(idImg-ID_EFFECT_SKILL_TOOL);
			}
			else if(idImg>=ID_NPC&&idImg<10100){// gui hinh npc ve
				m=msgNPC.get(s.zoomLevel-1).get(idImg-ID_NPC);
			}else if(idImg>=10100&&idImg<20000){// img char
				m=msgChar.get(s.zoomLevel-1).get(idImg-10100);
			}else if(idImg>=20000&&idImg<23000){
				m=msgItemMap.get(s.zoomLevel-1).get(idImg-20000);
			}else if(idImg>=ID_ICON_NPC&&idImg<(ID_ICON_NPC+200)){
				// icon npc
				m=msgIconNPC.get(s.zoomLevel-1).get(idImg-ID_ICON_NPC);
			}else if(idImg>=ID_ICON_SKILL&&idImg<(ID_ICON_SKILL+500)){
				// icon npc
				if(idImg<ID_ICON_SKILL+200)
					m.dos.write(imgIconSkill[s.zoomLevel-1][idImg-ID_ICON_SKILL]);
				else 
					m.dos.write(imgIconSkillMo[s.zoomLevel-1][idImg-ID_ICON_SKILL-200]);
			}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<(ID_EFFECT_SKILL_TOOL+500)){
				// img effect skill
				m=msgItemEffSkillTool.get(s.zoomLevel-1).get(idImg-ID_EFFECT_SKILL_TOOL);
			}else if(idImg>=ID_IMG_SKILL_CODE&&idImg<ID_IMG_ICON_CLAN){
				// img effect skill
				m=msgEffSkillCode.get(s.zoomLevel-1).get(idImg-ID_IMG_SKILL_CODE);
			}else if(idImg>=ID_IMG_ICON_CLAN){
				m=msgItemIconClan.get(s.zoomLevel-1).get(idImg-ID_IMG_ICON_CLAN);
			}
			
			s.sendMessage(m);
		} catch (Exception e) {
		}
	}
	public static byte[]getByteImgTreeMap(Session s, int idImg){
		if(s.zoomLevel==1)
			return (imgItemMap.get(idImg));
		else if(s.zoomLevel==2){
			return (imgItemMap2.get(idImg));
		}
		else if(s.zoomLevel==3){
			return (imgItemMap3.get(idImg));
		}
		else if(s.zoomLevel==4){
			return (imgItemMap4.get(idImg));
		}
		return new byte[0];
	}
	public static Vector<Message>msgDataMonster=new Vector<Message>();
	public static Vector<Message>msgDataDynamicEffTool=new Vector<Message>();
	public static void loadMsgDataGame(){
		try {
			for(int i=0;i<dataMonster.length;i++){
				Message m=new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
				try {
					m.dos.writeShort(i);
					m.dos.write(dataMonster[i]);
					m.toByteArray();
				} catch (Exception e) {
				}
				msgDataMonster.add(m);
			}
			for(int i=0;i<dataDynamicEff.size();i++){
				Message m=new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
				try {
					m.dos.writeShort(i+23000);
					m.dos.write(dataDynamicEff.get(i));
					m.toByteArray();
				} catch (Exception e) {
				}
				msgDataDynamicEffTool.add(m);
			}
//			dataMonster=null;
//			dataDynamicEff.removeAllElements();
		} catch (Exception e) {
		}
	}
	public static void sendByteData(Session s,int idImg){
		try {
			Message m=null;/*new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
			m.dos.writeShort(idImg);*/
			/*if(idData<1000){
				m.dos.write(dataDynamicEff.get(idData));
			}else if(idData>=ID_ITEM_MAP&&idData<ID_EFFECT_SKILL){// data cay trong map
				m.dos.write(dataItemMap.get(idData-20000));
			}*/
			if(idImg>=0&&idImg<1000){// 1000 con quai
//				m.dos.write(dataMonster[idImg]);
				m=msgDataMonster.get(idImg);
			}else if(idImg>=1000&&idImg<10000){//item
			}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<25000){
				/*if(s.zoomLevel==4){
					m=new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
					m.dos.writeShort(idImg);
					m.dos.write(dataDynamicEff.get(idImg-ID_EFFECT_SKILL));
				}else*/
					m=msgDataDynamicEffTool.get(idImg-ID_EFFECT_SKILL_TOOL);
//				m.dos.write(dataDynamicEff.get(idImg-ID_EFFECT_SKILL));
			}else if(idImg>=ID_NPC&&idImg<10100){// gui hinh npc ve
			}else if(idImg>=10100&&idImg<20000){// img char
			}else if(idImg>=ID_ITEM_MAP&&idImg<ID_EFFECT_SKILL_TOOL){
				m=new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
				m.dos.writeShort(idImg);
				m.dos.write(dataItemMap.get(idImg-ID_ITEM_MAP));
			}else if(idImg>=ID_ICON_NPC&&idImg<(ID_ICON_NPC+100)){
			}else if(idImg>=ID_ICON_NPC&&idImg<(ID_ICON_NPC+100)){
			}else if(idImg>=ID_ICON_SKILL&&idImg<(ID_ICON_SKILL+500)){
			}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<(ID_EFFECT_SKILL_TOOL+500)){
			}
			s.sendMessage(m);
		} catch (Exception e) {
		}
	}
	public static void sendByteData(Session s,Message msg){
		try {
			int idImg=msg.dis.readUnsignedShort();
			Message m=null;/*new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
			m.dos.writeShort(idImg);*/
			/*if(idData<1000){
				m.dos.write(dataDynamicEff.get(idData));
			}else if(idData>=ID_ITEM_MAP&&idData<ID_EFFECT_SKILL){// data cay trong map
				m.dos.write(dataItemMap.get(idData-20000));
			}*/
			if(idImg>=0&&idImg<1000){// 1000 con quai
//				m.dos.write(dataMonster[idImg]);
				m=msgDataMonster.get(idImg);
//				System.out.println("gui data quai thu: "+idImg);
			}else if(idImg>=1000&&idImg<10000){//item
			}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<25000){
				/*if(s.zoomLevel==4){
					m=new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
					m.dos.writeShort(idImg);
					m.dos.write(dataDynamicEff.get(idImg-ID_EFFECT_SKILL));
				}else*/
					m=msgDataDynamicEffTool.get(idImg-ID_EFFECT_SKILL_TOOL);
//				m.dos.write(dataDynamicEff.get(idImg-ID_EFFECT_SKILL));
			}else if(idImg>=ID_NPC&&idImg<10100){// gui hinh npc ve
			}else if(idImg>=10100&&idImg<20000){// img char
			}else if(idImg>=ID_ITEM_MAP&&idImg<ID_EFFECT_SKILL_TOOL){
				m=new Message(CMD_SERVER.GET_ANY_BYTE_DATA);
				m.dos.writeShort(idImg);
				m.dos.write(dataItemMap.get(idImg-ID_ITEM_MAP));
			}else if(idImg>=ID_ICON_NPC&&idImg<(ID_ICON_NPC+100)){
			}else if(idImg>=ID_ICON_NPC&&idImg<(ID_ICON_NPC+100)){
			}else if(idImg>=ID_ICON_SKILL&&idImg<(ID_ICON_SKILL+500)){
			}else if(idImg>=ID_EFFECT_SKILL_TOOL&&idImg<(ID_EFFECT_SKILL_TOOL+500)){
			}
			s.sendMessage(m);
		} catch (Exception e) {
		}
	}
	public static void sendMsgGetDataEff(Session s,Message msg){
		try {
			int ideff=msg.dis.readByte();
			/*Message m=new Message(Client2ServerCommand.DYNAMIC_EFF);
			
			m.dos.writeByte(1);
			m.dos.writeByte(ideff);
			m.dos.writeShort(imgEff[ideff].length);
			m.dos.write(imgEff[ideff]);
			m.dos.write(effData[ideff]);
			s.sendMessage(m);*/
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static byte version=1;
	public static void sendMsgCloth2Player(Session s,Message msg){
		try {
			int type=msg.dis.readByte();
			/*Message m=new Message(Client2ServerCommand.IMG_TREE);
			m.dos.writeByte(type);
			if(type>-1){// gui cay ve cho client
				m.dos.writeShort(trees[type].length);
				m.dos.write(trees[type]);
			}else if(type==-1){// lay quan ao tu server
				byte typeCloth=msg.dis.readByte();
				byte id=msg.dis.readByte();
				m.dos.writeByte(typeCloth);
				m.dos.writeByte(id);
				m.dos.write(cloth[typeCloth][id]);
			}
			s.sendMessage(m);*/
		} catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public static void processMessage(Char player,Message msg,Session s){
		try {
			/*if(msg.command==Client2ServerCommand.IMG_MONSTER){
				byte palate=msg.dis.readByte();
				byte spalate=msg.dis.readByte();
				short idTemplate=msg.dis.readShort();
				Message m=new Message(Client2ServerCommand.IMG_MONSTER);
				m.dos.writeShort(idTemplate);
//				m.dos.writeByte(palate);
//				m.dos.writeByte(spalate);
				m.dos.writeBoolean(true);
				m.dos.writeShort(imageMonster[palate].length);
				m.dos.write(imageMonster[palate]);
				player.sendMessage(m);
//				System.out.println("GUI IMAGE MONSTER VE");
			}*/
		} catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public static void sendInfoCCU(Session s){
		try {
			Message msg=new Message(CMD_SERVER.ADMIN_GET_INFO_CCU);
			String info=-1+","+(TeamServer.maxCCU-TeamServer.maxCCUAD)+","+TeamServer.maxCCUAD+",0";
			Set<String>set=Database.allProvider.keySet();
			Iterator<String> all=set.iterator();
			while(all.hasNext()){
				CCUProvider ccu=Database.allProvider.get(all.next());
//				System.out.println(ccu.provider+" >> "+ccu.ccu);
//				info+=","+ccu.provider+","+ccu.ccu+","+ccu.ccuFirmWare[0]+","+ccu.ccuFirmWare[1];
				info+=","+ccu.provider+","+ccu.ccuFirmWare[0]+","+ccu.ccuFirmWare[1]+",0";
			}
			msg.dos.writeByte(0);
			msg.dos.writeShort(TeamServer.maxCCU);
			msg.dos.writeShort(0);
			msg.dos.writeShort(0);
			msg.dos.writeUTF(info);
			s.sendMessage(msg);
		} catch (Exception e) {
		}
	}
}
