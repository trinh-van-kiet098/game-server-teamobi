package real;

import io.Message;

import java.io.IOException;
import java.util.BitSet;
import java.util.Collection;
import java.util.Vector;

import real.cmd.RequestNPCInfoHandler;
import server.TeamServer;
import util.Util5L;
import data.Data_Map_Luyen_Cong;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.SpawnBoss;
import data.Text;

public class EventNoel {
	public static boolean isEventNoel() {
		// Sự kiện Noel đang diễn ra (hạn chót dời sang 2027)
		return Char.getDayTime(0).compareTo("2027-01-18 10:00:00") < 0;
	}

	public static boolean isFinishEventNoel() {
		// Chưa kết thúc sự kiện (trả về false). Nếu muốn test lúc kết thúc thì đổi 2027 thành 2025
		return Char.getDayTime(0).compareTo("2027-01-20 10:00:00") >= 0;
	}

	public static boolean isChristmasNight() {
		// Đang trong đêm Giáng Sinh (trả về true)
		return Char.getDayTime(0).compareTo("2026-12-25 23:59:00") < 0;
	}

	public static boolean isNewYearDate() {
		// Đang trong dịp Năm Mới (trả về true)
		return Char.getDayTime(0).compareTo("2027-01-03 23:59:00") <= 0;
	}


	//    static int[][] mapPosition = {/*4,6,7,13,14,15,16,17,18,19,20,21,22,23,24,25,29,30,32,33,41,45,49,66,67,68,74,75,76,77,78,79,80,81,82,83*/
//            {9, 51, 11}, {11, 42, 13}, {4, 29, 43}, {17, 52, 15}, {14, 34, 15}, {32, 31, 14}, {22, 20, 33}, {23, 16, 29}, {19, 35, 34}, {41, 23, 8}, {45, 24, 33}, {77, 34, 17}
//    };
	static int[][] mapPosition = {/*4,6,7,13,14,15,16,17,18,19,20,21,22,23,24,25,29,30,32,33,41,45,49,66,67,68,74,75,76,77,78,79,80,81,82,83*/
			{5, 29, 43}
	};
	static boolean haveAppeared = false;
	public static NpcInfo onggianoel = null;
	public static boolean thaOnggia = true;
	public static boolean xoaOnggia = false;
	int lastIndex = 0;
	public static int soquadaphat = 0;
	public static Vector<Integer> idCharGotGift = new Vector<Integer>();

	public EventNoel() {
		if (isEventNoel() || EventNoel2019.isEventNoel())
			EventNoelThread();
	}

	static long timeAppear = 0;

	private void EventNoelThread() {
		new Thread(new Runnable() {
			@Override
			public void run() {
				Thread.currentThread().setName("Thread Noel");
				timeAppear = System.currentTimeMillis();
				long timeDisappear = 0;
				while (TeamServer.running) {
					try {
						if ((System.currentTimeMillis() - timeAppear >= 0 && !haveAppeared) || thaOnggia) {
							int index = getIndexSantaAppear(lastIndex);
							lastIndex = index;
							Map m = RealController.mapList.get(mapPosition[index][0]);
							if (m != null) {
								onggianoel = initNPCPhatqua(index);
								onggianoel.idMap = m.mapId;
								onggianoel.idRegion = 0;/*Util5L.getRandomMinMax(0, 4);*/
								m.getRegion(0).haveboss = true;
								m.sendAllPlayerInRegion(MessageCreator.createDynamicNPC(EventNoel.onggianoel), onggianoel.idRegion);
								Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(Text.SANTA_APPEAR));
								Database.instance.saveOrtherLog("", "", "Ông già noel xuất hiện tại " + m.nameMap + " lúc " + System.currentTimeMillis(), "santaappear");
								System.out.println("Og gia noel xuat hien " + m.nameMap);
								thaOnggia = false;
								soquadaphat = 0;
								idCharGotGift.clear();
							}
							timeDisappear = System.currentTimeMillis() + 60000;
							haveAppeared = true;
						}
						if (onggianoel != null && (System.currentTimeMillis() - timeDisappear >= 0 || xoaOnggia)) { // remove ong gia noel
							Map m = RealController.mapList.get(onggianoel.idMap);
							m.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(onggianoel.idNpc[0], Actor.CAT_NPC), onggianoel.idRegion);
							onggianoel = null;
							xoaOnggia = false;
							haveAppeared = false;
							timeAppear = System.currentTimeMillis() + 60000;
							idCharGotGift.clear();
						}
						doThaQuaiEvent();// event 2018
					} catch (Exception e) {
						e.printStackTrace();
					}
					try {
						Thread.sleep(200);
					} catch (InterruptedException e) {
					}
				}

			}
		}).start();

	}

	public static Monster bossBigFoot = new BossBigFoot(RealController.mapList.get(29), Map.monsterTemplates.get(181), 24 * Map.size, 19 * Map.size, 80);
	public static boolean thaQuaiEvent = false;
	public static int totalQuaiEvent = 0;
	//    public static long timeThaQuai = System.currentTimeMillis() + Util5L.getRandomMinMax(15, 45) * 60000L;
	public static long timeThaQuai = System.currentTimeMillis();

	public static void doThaQuaiEvent() {
		if (!thaQuaiEvent) {
			if (System.currentTimeMillis() - timeThaQuai > 0) {
				thaQuaiEvent = true;
				totalQuaiEvent = Util5L.getRandomMinMax(25, 35);
				int totalMap = 0;
				if (totalQuaiEvent % 2 == 0)
					totalMap = totalQuaiEvent / 2;
				else totalMap = totalQuaiEvent / 2 + 1;
				Vector<Integer> vMapTha = new Vector<Integer>();
				for (int i = 2; i < Data_Map_Luyen_Cong.id_map.length; i++)
					for (int j = 0; j < Data_Map_Luyen_Cong.id_map[i].length; j++)
						vMapTha.add(Data_Map_Luyen_Cong.id_map[i][j][0]);
				int nQuai = totalQuaiEvent;
				int count = 0;
				for (int i = 0; i < totalMap; i++) {
//                    Map m = RealController.mapList.get(vMapTha.remove(Map.r.nextInt(vMapTha.size())));
					Map m = RealController.mapList.get(29);

					System.err.println(m.nameMap + ">" + m.mapId);
					if (m != null) {
						LiveActor mt = m.getAllMonsterInRegion(0).get((short) Map.r.nextInt(10));
						if (mt != null) {
							mt.setQuaiNoel();
							nQuai--;
							count++;
						}
						if (nQuai > 0) {
							LiveActor mt1 = m.getAllMonsterInRegion(0).get((short) (Map.r.nextInt(5) + 10));
							if (mt1 != null) {
								mt1.setQuaiNoel();
								nQuai--;
								count++;
							}
						}
					}
				}
				if (totalQuaiEvent != count)
					totalQuaiEvent = count;
				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Quái giáng sinh đã xuất hiện"));
			}
		}
	}

	public static void doThaBossNoel() {
		if (isEventNoel()) {
			Map m = RealController.mapList.get(29);
			if (m == null)
				return;
			for (int i = 0; i < m.ALL_REGION.size(); i++) {
				Region bossRegion = m.getRegion(i);
				Monster boss = new Boss74(m, Map.monsterTemplates.get(74), 24 * Map.size, 19 * Map.size, 65);
				boss.map = m;
				boss.id = bossRegion.genIDBoss();
				boss.setMaxHp(6000000);
				boss.hitDie = boss.maxhitDie = 10000 * 100;
				boss.region = bossRegion.idRegion;
				bossRegion.addMonster(boss.id, boss);
				bossRegion.haveboss = true;
				m.sendAllMonsterInfo2Char(boss);
				m.sendAllPlayerInRegion(Char.writeActorPos(null, boss), boss.region);
			}
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow("Dị thú đã xuất hiện tại " + m.nameMap));
		}
	}

	static byte soLuongKhoaVanNang = 1;

	public static synchronized void PhatQuaNoel(Char player) {
		soquadaphat += 1;
		player.receivedNoelGift = onggianoel.idMap;
		idCharGotGift.add(player.charDBID);
		if (EventNguuLangChucNu.isTimeGetKhoaVanNang()) {
			Item it = EventNguuLangChucNu.getKhoaVanNang();
			player.addItemInventory(it);
			player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Tặng ngươi " + it.getQuantity() + " " + it.getName(), Actor.CAT_NPC));
			player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận " + it.getQuantity() + " " + it.getName()));
			Database.instance.saveOrtherLog("", player.charname, player.charname + " nhận qua gs duoc " + it.getQuantity() + " " + it.getName(), "phatquags");
			Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(player.charname + " nhận được chìa khóa vạn năng từ Santa Clause"));
			if (soquadaphat >= 20 && onggianoel != null) {
				Map m = RealController.mapList.get(onggianoel.idMap);
				try {
					m.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(onggianoel.idNpc[0], Actor.CAT_NPC), onggianoel.idRegion);
				} catch (IOException e) {
				}
				onggianoel = null;
				xoaOnggia = false;
				haveAppeared = false;
				timeAppear = System.currentTimeMillis() + 30 * 60000;
			}
			return;
		}
		short[] idGift = {
				ItemTemplate.MANH_AN_BH_1_WHITE,
				ItemTemplate.HOA_GIANG_SINH,
				-1, // trang bi tim
				-2, // trang bi cam
				ItemTemplate.QUE_KEM,
				ItemTemplate.BANH_GS,
				ItemTemplate.CHOCOLATE_GS,
				ItemTemplate.XU,
				ItemTemplate.NOEL_NAM,
				ItemTemplate.NOEL_NU,
				ItemTemplate.KEO_GAY,
				ItemTemplate.DA_CUONG_HOA_1,
				-3
		};
		int[] pc = {
				100,
				30,
				800,
				100,
				1000,
				1000,
				1000,
				500,
				50,
				50,
				500,
				600,
				1000
		};
		short idTemplate = idGift[Util5L.getIndexRandom(pc)];
		Item gift = null;
		if (idTemplate < 0) {
			byte color = 0;
			if (idTemplate == -2)
				color = Item.COLOR_ORANGE;
			else if (idTemplate == -1)
				color = Item.COLOR_VIOLET;
			else color = Item.COLOR_YELLOW;
			gift = Map.dropItem(player.getLevel(), color, player.classID);
			gift.colorName = color;
			if (Map.r.nextInt(100) < 30)
				gift.level += 5;
			if (Map.r.nextInt(100) < 5)
				gift.createOptionItemMax(-1);
			else
				gift.createOptionItem();
			player.addItemInventory(gift);
		} else if (idTemplate == ItemTemplate.MANH_AN_BH_1_WHITE) {
			byte colorManhAn = Item.COLOR_YELLOW;
			int rate = Map.r.nextInt(100);
			if (rate < 8)
				colorManhAn = Item.COLOR_ORANGE;
			else if (rate < 30)
				colorManhAn = Item.COLOR_VIOLET;
			gift = Map.dropManhAnRanDom(rate < 50 ? 0 : 1, colorManhAn);
			player.addItemInventory(gift);
		} else {
			gift = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
			if (gift.isXu()) {
				gift.setQuantity((Map.r.nextInt(50) + 1) * 1000);
			} else if (gift.isItemThoiTrang()) {
				ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
				short[] time = {180, 180, 180, 180, 180, 180, 180, 180, 720, 720, 720, 1440, 4320};
				op.setValue(time[Map.r.nextInt(time.length)]);
				gift.allOptionItem.put(NameOptionItem.HET_HAN, op);
				gift.setTimeHetHan(System.currentTimeMillis() + op.getValue()
						* 60000L);
			} else if (gift.isHoaGS())
				gift.setQuantity(/*Util5L.getRandomMinMax(1, 5)*/1);
			else
				gift.setQuantity(Util5L.getRandomMinMax(1, 10));
			player.addItemInventory(gift);
		}
		player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Tặng ngươi " + gift.getQuantity() + " " + gift.getName(), Actor.CAT_NPC));
		player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận " + gift.getQuantity() + " " + gift.getName()));
		Database.instance.saveOrtherLog("", player.charname, player.charname + " nhận qua gs duoc " + gift.getQuantity() + " " + gift.getName(), "phatquags");
		if (soquadaphat >= 20 && onggianoel != null) {
			Map m = RealController.mapList.get(onggianoel.idMap);
			try {
				m.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(onggianoel.idNpc[0], Actor.CAT_NPC), onggianoel.idRegion);
			} catch (IOException e) {
			}
			onggianoel = null;
			xoaOnggia = false;
			haveAppeared = false;
			timeAppear = System.currentTimeMillis() + 30 * 60000;
		}
	}

	static int totalPhat = 100 + Map.r.nextInt(100);

	public static synchronized void PhatQuaNoel2019(Char player, boolean isCheat) {
		try {
			soquadaphat += 1;
			if (!isCheat)
				player.receivedNoelGift = onggianoel.idMap;
			idCharGotGift.add(player.charDBID);
			if (totalPhat > 0)
				totalPhat--;
			if (totalPhat <= 0 && soLuongKhoaVanNang > 0) {
				soLuongKhoaVanNang--;
				Item it = EventNguuLangChucNu.getKhoaVanNang();
				player.addItemInventory(it);
				player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Tặng ngươi " + it.getQuantity() + " " + it.getName(), Actor.CAT_NPC));
				player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận " + it.getQuantity() + " " + it.getName()));
				Database.instance.saveOrtherLog("", player.charname, player.charname + " nhận qua gs duoc " + it.getQuantity() + " " + it.getName(), "phatquags");
				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(player.charname + " nhận được chìa khóa vạn năng từ Santa Clause"));
				if (soquadaphat >= 20 && onggianoel != null) {
					Map m = RealController.mapList.get(onggianoel.idMap);
					try {
						m.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(onggianoel.idNpc[0], Actor.CAT_NPC), onggianoel.idRegion);
					} catch (IOException e) {
					}
					onggianoel = null;
					xoaOnggia = false;
					haveAppeared = false;
					timeAppear = System.currentTimeMillis() + 30 * 60000;
				}
				return;
			}
			short[] idGift = {
					ItemTemplate.MANH_BAN_DO_KHO_BAU_1,
					ItemTemplate.MANH_BAN_DO_KHO_BAU_2,
					ItemTemplate.TRUNG_SOI,
					ItemTemplate.TRUNG_HEO_RUNG,
					ItemTemplate.TRUNG_TIEN_HAC,
					ItemTemplate.BUA_VE_LANG,
					ItemTemplate.HOA_TUYET,
					ItemTemplate.XU,
					-1,// do ngoai trang co thoi han
			};
			int[] pc = {
					1000,
					1000,
					300,
					300,
					300,
					1000,
					1000,
					1000,
					300,
			};
			short idTemplate = idGift[Util5L.getIndexRandom(pc)];
			Item gift = null;
			if (idTemplate < 0) {
				gift = Map.dropItemNgoaiTrangByTime(Map.r.nextInt(3), (Map.r.nextInt(2) + 1) * 24 * 60, player, true);
				player.addItemInventory(gift);
				/*byte color = 0;
				if(idTemplate == -2)
					color = Item.COLOR_ORANGE;
				else if(idTemplate == -1)
					color = Item.COLOR_VIOLET;
				else color = Item.COLOR_YELLOW;
				gift = Map.dropItem(player.getLevel(), color, player.classID);
				gift.colorName = color;
				if (Map.r.nextInt(100) < 30)
					gift.level += 5;
				if (Map.r.nextInt(100) < 5)
					gift.createOptionItemMax(-1);
				else
					gift.createOptionItem();
				player.addItemInventory(gift);*/
			} else if (idTemplate == ItemTemplate.MANH_AN_BH_1_WHITE) {
				byte colorManhAn = Item.COLOR_YELLOW;
				int rate = Map.r.nextInt(100);
				if (rate < 8)
					colorManhAn = Item.COLOR_ORANGE;
				else if (rate < 30)
					colorManhAn = Item.COLOR_VIOLET;
				gift = Map.dropManhAnRanDom(rate < 50 ? 0 : 1, colorManhAn);
				player.addItemInventory(gift);
			} else {
				gift = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
				if (gift.isXu()) {
					gift.setQuantity((Map.r.nextInt(20) + 1) * 1000);
					player.addXu(gift.getQuantity());
				} else if (gift.isItemThoiTrang()) {
					ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
					short[] time = {180, 180, 180, 180, 180, 180, 180, 180, 720, 720, 720, 1440, 4320};
					op.setValue(time[Map.r.nextInt(time.length)]);
					gift.allOptionItem.put(NameOptionItem.HET_HAN, op);
					gift.setTimeHetHan(System.currentTimeMillis() + op.getValue()
							* 60000L);
				}
				if (gift.isBuaVeLang()) {
					gift.setQuantity(Util5L.getRandomMinMax(3, 5));
				}
				//			else if(gift.isHoaGS())
				//				gift.setQuantity(/*Util5L.getRandomMinMax(1, 5)*/1);
				//			else
				//				gift.setQuantity(Util5L.getRandomMinMax(1, 10));
				player.addItemInventory(gift);
			}
			player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH, "Tặng ngươi " + gift.getQuantity() + " " + gift.getName(), Actor.CAT_NPC));
			player.sendMessage(MessageCreator.createServerNotifyWhite("Nhận " + gift.getQuantity() + " " + gift.getName()));
			Database.instance.saveOrtherLog("", player.charname, player.charname + " nhận qua gs duoc " + gift.getQuantity() + " " + gift.getName(), "phatquags");
			if (soquadaphat >= 20 && onggianoel != null) {
				Map m = RealController.mapList.get(onggianoel.idMap);
				try {
					m.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(onggianoel.idNpc[0], Actor.CAT_NPC), onggianoel.idRegion);
				} catch (IOException e) {
				}
				onggianoel = null;
				xoaOnggia = false;
				haveAppeared = false;
				timeAppear = System.currentTimeMillis() + 30 * 60000;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void doiManhAnDacBiet(Char player, int soluongdoi) {
		byte[][] nguyenlieu = {{Item.COLOR_VIOLET, 3}, {Item.COLOR_YELLOW, 2}};
		int availableManhTim = 0, availableManhVang = 0;
		Vector<Actor> vManhAnTim = new Vector<Actor>();
		Vector<Actor> vManhAnVang = new Vector<Actor>();
		boolean isLock = false;
		for (int i = 0; i < player.allItem[Char.PLACE_INVENTORY].length; i++) {
			Actor it = player.allItem[Char.PLACE_INVENTORY][i];
			if (it != null) {
				if (it.isManhAn() && it.getColorItem() == Item.COLOR_VIOLET) {
					vManhAnTim.add(it);
					availableManhTim += it.getQuantity();
					if (it.getLock() == 1)
						isLock = true;
				}
			}
		}
		for (int i = 0; i < player.allItem[Char.PLACE_INVENTORY].length; i++) {
			Actor it = player.allItem[Char.PLACE_INVENTORY][i];
			if (it != null) {
				if (it.isManhAn() && it.getColorItem() == Item.COLOR_YELLOW) {
					availableManhVang += it.getQuantity();
					vManhAnVang.add(it);
					if (it.getLock() == 1)
						isLock = true;
				}
			}
		}
		if (availableManhTim < soluongdoi * 3 || availableManhVang < soluongdoi * 2) {
			player.sendMessage(MessageCreator.createMsgChat(RequestNPCInfoHandler.NPC_ONG_GIA_NOEL, "Không đủ nguyên liệu", Actor.CAT_NPC));
			return;
		}
		String info = "doi dc";
		for (int i = 0; i < soluongdoi; i++) {
			Item it = Map.dropManhAnRanDom(Map.r.nextInt(100) < 50 ? 1 : 0, Item.COLOR_ORANGE);
			if (isLock)
				it.lock = 1;
			player.addItemInventory(it);
			info += it.getName() + " (" + it.getColorItem() + ");";
		}
		for (int i = 0; i < soluongdoi * 3; i++) {
			Actor manhtim = vManhAnTim.get(Map.r.nextInt(vManhAnTim.size()));
			if (manhtim != null) {
				if (manhtim.getQuantity() <= 1)
					vManhAnTim.remove(manhtim);
				player.doUseItemById(manhtim.id, 1, -1);
			}
		}
		for (int i = 0; i < soluongdoi * 2; i++) {
			Actor manhvang = vManhAnVang.get(Map.r.nextInt(vManhAnVang.size()));
			if (manhvang != null) {
				if (manhvang.getQuantity() <= 1)
					vManhAnVang.remove(manhvang);
				player.doUseItemById(manhvang.id, 1, -1);
			}
		}
		info += ".luong truoc khi doi " + player.getLuong();
//		player.luong -= soluongdoi*10;
		player.subLuong(soluongdoi * 10);
		info += "luong sau khi doi " + player.getLuong();
		player.sendMessage(MessageCreator.createServerNotifyWhite("Đổi được " + soluongdoi + " mảnh ấn cam"));
		Database.instance.saveOrtherLog("", player.charname, info, "nangmangangs");
		player.deleteItem(null);
	}

	private NpcInfo initNPCPhatqua(int index) {
		NpcInfo npc = new NpcInfo();
		npc.stName = new String[1];
		npc.stButton = new String[1];
		npc.stTalk = new String[1];
		npc.x = new int[1];
		npc.y = new int[1];
		npc.xblock = new int[1];
		npc.yblock = new int[1];
		npc.wblock = new int[1];
		npc.hblock = new int[1];
		npc.typeFocus = new int[1];
		npc.idImage = new int[1];
		npc.idIconImage = new int[1];
		npc.idNpc = new int[1];
		for (int i = 0; i < 1; i++) {
			npc.stName[i] = RequestNPCInfoHandler.NAME_NPC[RequestNPCInfoHandler.NPC_ONG_GIA_NOEL];
			npc.stButton[i] = Text.NPC_GIAO_TIEP;
			npc.stTalk[i] = "Hoho...Ta có quà cho các ngươi đây";
			npc.x[i] = mapPosition[index][1] * Map.size;
			npc.y[i] = mapPosition[index][2] * Map.size;
			npc.xblock[i] = 0;
			npc.yblock[i] = 0;
			npc.typeFocus[i] = 0;
			npc.idImage[i] = RequestNPCInfoHandler.NPC_ONG_GIA_NOEL;
			npc.idIconImage[i] = RequestNPCInfoHandler.NPC_ONG_GIA_NOEL;
			npc.wblock[i] = 0;
			npc.hblock[i] = 0;
			npc.idNpc[i] = RequestNPCInfoHandler.NPC_PHAT_QUA_GIANG_SINH;
		}
		return npc;
	}

	private int getIndexSantaAppear(int lastindex) {
//        int index = Map.r.nextInt(mapPosition.length);
//        if (index == lastindex)
//            index = getIndexSantaAppear(lastindex);
//        return index;
		return 0;
	}

	public static String getLoiChuc(String nguoigui, String nguoinhan) {
		String loichuc = "";
		String[] list = {
				nguoigui + " chúc " + nguoinhan + " thật nhiều sức khỏe, gia đình luôn hạnh phúc, tiền vô như nước.",
				nguoigui + " chúc " + nguoinhan + " và anh em máy chủ luôn luôn mạnh khoẻ, công việc như ý, gia đình hạnh phúc và không quên sắp xếp thời gian hợp lý để cày game.",
				nguoigui + " chúc " + nguoinhan + "  và cho tất cả anh em trong máy chủ đập đồ không bao giờ xịt.",
				nguoigui + " chúc " + nguoinhan + " điện thoại đừng chai pin, 3G hạ giá dung lượng cao, có thể chơi game hoài hoài không bao giờ bị mất kết nối",
				nguoigui + " chúc " + nguoinhan + " có nhiều sức khỏe để gánh tạ, bớt trẩu tre trong game.",
				nguoigui + " chúc " + nguoinhan + " bớt gặp trẻ trâu với phá game , out game."
		};
		loichuc = list[Map.r.nextInt(list.length)];
		return loichuc;
	}

	public static String getLoiChuc83(String nguoigui, String nguoinhan) {
		String loichuc = "";
		String[] list = {
				nguoigui + " chúc " + nguoinhan + " ngày càng dễ thương xinh đẹp.",
				nguoigui + " chúc " + nguoinhan + " và toàn thể nữ game thủ Ngũ Long có 1 ngày 8/3 thật vui vẻ."
		};
		loichuc = list[Map.r.nextInt(list.length)];
		return loichuc;
	}

	public static int[][][] PC_GIFT = {
			{
					{
							1000,//da cuong hoa 1 2 3
							1000,//bua may man
							1500,//xu
							10, // bua mm tim
							30, // bua bao ho
							5, // bua bao ho luc bao
							800,//mphp
							50,//item set 1
					},//tui qua may man
					{
							3000,//item tim cam
							100,//pet-tt-ld
							300,//bi pho
							100,//phi phong
							3000,//mphp
							50,//item cam 1-3 sao
							50,//item set 2
							500,//thoi trang
							100,//long den
					},//tui qua hanh phuc
					{
							300,//manh an
							300,//ngl pp
							500,//ngl do set
							2000,//thuc an thu nuoi
							1500,//ve ban hang
							3000,//mphp
							50,//itet set 3
					},//tui an lanh
			},
			{
					{
							1000,//da cuong hoa 1 2 3
							1000,//bua may man
							1500,//xu
							10, // bua mm tim
							30, // bua bao ho
							5, // bua bao ho luc bao
							800,//mphp
							300,//item set 1
					},//tui qua may man
					{
							3000,//item tim cam
							100,//pet-tt-ld
							300,//bi pho
							100,//phi phong
							3000,//mphp
							50,//item cam 1-3 sao
							300,//item set 2
							500,//thoi trang
							100,//long den
					},//tui qua hanh phuc
					{
							300,//manh an
							300,//ngl pp
							500,//ngl do set
							2000,//thuc an thu nuoi
							1500,//ve ban hang
							3000,//mphp
							300,//itet set 3
					},//tui an lanh
			}
	};
	public static short[][] idItemQua = {
			{
					-1,//da cuong hoa 1 2 3
					ItemTemplate.BUA_MAY_MAN,
					ItemTemplate.XU,
					ItemTemplate.BUA_MAY_MAN_10,
					ItemTemplate.BUA_BAO_HO,
					ItemTemplate.BUA_BAO_HO_LUC_BAO,
					-3,//mphp
					-13,//item set 1
			},//tui qua may man
			{
					-4,//item tim cam
					-5,//pet
					-6,//bi pho
					-7,//phi phong
					-3,//mphp
					-8,//item cam 1-3 sao
					-14,//item set 2
					-2,//thoi trang
					-16//long den
			},//tui qua hanh phuc
			{
					-9,//manh an
					-10,//ngl pp
					-11,//ngl do set
					-12,//thuc an thu nuoi
					ItemTemplate.VE_BAN_HANG,
					-3,
					-15,//itet set 3
			},//tui an lanh
	};
	public static int[][][] QuantityTuiQua = {
			{
					{5, 10},
					{1, 3},
					{10000, 50000},
					{1, 1},
					{1, 1},
					{1, 1},
					{100, 100},
					{1, 1}
			},//tui may man
			{
					{1, 1},//item tim cam
					{1, 1},//pet-tt-ld
					{1, 1},//bi pho
					{1, 1},//phi phong
					{200, 200},//mphp
					{1, 1},//item cam 1-3 sao
					{1, 1},//item set 2
					{1, 1},//thoi trang
					{1, 1},//long den
			},//tui hanh phuc
			{
					{3, 3},//manh an
					{3, 3},//ngl pp
					{3, 3},//ngl do set
					{3, 5},//thuc an thu nuoi
					{5, 10},
					{200, 200},
					{1, 1},//itet set 3
			},//tui an lanh
	};
	public static short[] idSet1 = {
			ItemTemplate.AO_DINH_QUOC,
			ItemTemplate.NON_DINH_QUOC,
			ItemTemplate.NHANPHAI_NGUYET_ANH,
			ItemTemplate.NHANTRAI_AN_BANG,
			ItemTemplate.GIAY_NGUYET_ANH
	};
	public static short[] idSet2 = {
			ItemTemplate.AO_AN_BANG,
			ItemTemplate.GIAY_DINH_QUOC,
			ItemTemplate.NGOCBOI_AN_BANG,
			ItemTemplate.GANG_NGUYET_ANH,
			ItemTemplate.DAI_DINH_QUOC
	};
	public static short[] idSet3 = {
			ItemTemplate.GANG_DINH_QUOC,
			ItemTemplate.NHANPHAI_AN_BANG,
			ItemTemplate.DAYCHUYEN_AN_BANG,
			ItemTemplate.AO_NGUYET_ANH,
			ItemTemplate.NHANTRAI_NGUYET_ANH
	};

	public static void openTuiQuaGiangSinh(Char p, Actor tuiqua) {
		Vector<Actor> gift = new Vector<Actor>();
		int typeTuiQua = tuiqua.getItemTemplate().idPart;
		int index = Util5L.getIndexRandom(isNewYearDate() ? PC_GIFT[1][tuiqua.getItemTemplate().idPart] : PC_GIFT[0][tuiqua.getItemTemplate().idPart]);
		Vector<Item> getGift = getQua(typeTuiQua, index, p);
		String infoLog = "mo " + tuiqua.getName() + " nhan: ";
		for (int i = 0; i < getGift.size(); i++) {
			Item it = getGift.get(i);
			gift.add(it);
			if (tuiqua.getLock() == 1)
				it.lock = 1;
			p.addItemInventory(it);
			infoLog += it.getName() + " ; " + it.getInfoSave() + " > ";
		}
		getGift.clear();
		int[] pcSecondGift = new int[/*PC_GIFT[typeTuiQua].length*/PC_GIFT[1][typeTuiQua].length];
		for (int i = 0; i < idItemQua[typeTuiQua].length; i++) {
			if (i != index)
				pcSecondGift[i] = isNewYearDate() ? PC_GIFT[1][typeTuiQua][i] : PC_GIFT[0][typeTuiQua][i];
			else pcSecondGift[i] = 0;
		}
		int indexSecondGift = Util5L.getIndexRandom(pcSecondGift);
		getGift = getQua(typeTuiQua, indexSecondGift, p);
		for (int i = 0; i < getGift.size(); i++) {
			Item it = getGift.get(i);
			if (tuiqua.getLock() == 1)
				it.lock = 1;
			gift.add(it);
			p.addItemInventory(it);
			infoLog += it.getName() + " ; " + it.getInfoSave() + " > ";
		}
		Item hoa = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.HOA_GIANG_SINH));
		gift.add(hoa);
		p.addItemInventory(hoa);
		infoLog += " +1 " + hoa.getName();
		if (isNewYearDate()) {
			if (Map.r.nextInt(100) < 30) {
				short[] idVukhiThoiTrang = {ItemTemplate.DAO_THOI_TRANG_2, ItemTemplate.KIEM_NAM_THOI_TRANG_2, ItemTemplate.KIEM_NU_THOI_TRANG_2, ItemTemplate.BONG_THOI_TRANG_2, ItemTemplate.PHI_DAO_THOI_TRANG_2};
				Item it = new Item(Map.All_ITEM_TEMPLATE.get(idVukhiThoiTrang[Map.r.nextInt(idVukhiThoiTrang.length)]));
				int time = EventHalloween.TIME_GIFT[6][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
				ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
				op.setValue(time);
				it.allOptionItem.put(NameOptionItem.HET_HAN, op);
				it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000L);
				p.addItemInventory(it);
				gift.add(it);
			}
		}
		p.sendMessage(MessageCreator.createMsgInfoGift("Nhận quà", gift));
		Database.instance.saveOrtherLog("", p.charname, infoLog, "opentuigs");
	}

	public static Vector<Item> getQua(int typeTuiQua, int index, Char p) {
		Vector<Item> allGift = new Vector<Item>();
		Item it = null;
		short idTemplate = idItemQua[typeTuiQua][index];
		if (idTemplate == -1)
			it = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100) < 30 ? ItemTemplate.DA_CUONG_HOA_3 : (Map.r.nextInt(100) < 30 ? ItemTemplate.DA_CUONG_HOA_1 : ItemTemplate.DA_CUONG_HOA_2)));
		else if (idTemplate == -2) {
			it = new Item(Map.All_ITEM_TEMPLATE.get(EventNguuLangChucNu.idThoiTrang[p.gender][Map.r.nextInt(EventNguuLangChucNu.idThoiTrang.length)]));
			int time = EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(time);
			it.allOptionItem.put(NameOptionItem.HET_HAN, op);
			it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000L);
		} else if (idTemplate == -3) {
			it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.MP_TO));
			it.quantity = it.quantity = Util5L.getRandomMinMax(QuantityTuiQua[typeTuiQua][index][0], QuantityTuiQua[typeTuiQua][index][1]);
			allGift.add(it);
			it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.HP_TO));
		} else if (idTemplate == -4) {
			it = Map.dropItem(p.getLevel(), 0, p.classID);
			it.colorName = Map.r.nextInt(100) < 5 ? Item.COLOR_ORANGE : Item.COLOR_VIOLET;
			it.createOptionItem();
			if (Map.r.nextInt(100) < 20)
				it.level += 5;
//			if(Map.r.nextInt(100)<40)
//				it.lock = 1;
		} else if (idTemplate == -5) {
			int ind = Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1]);
			it = Item.CreatePetGift(EventHalloween.MAX_PLUS, EventHalloween.MAX_LV_PET, EventHalloween.TIME_GIFT[1][ind]);
		} else if (idTemplate == -6) {
			it = Map.dropBiPho();
			it.genNguyenLieuGhepManhTrangBi();
		} else if (idTemplate == -7) {
			it = new Item(Map.All_ITEM_TEMPLATE.get(ItemTemplate.PHIPHONG_WC));
			it.createOptionPhiPhongWC(Item.COLOR_ORANGE, p);
			int time = EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(time);
			it.allOptionItem.put(NameOptionItem.HET_HAN, op);
			it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000L);
		} else if (idTemplate == -8) {
			it = Map.dropItem(p.getLevel(), 0, p.classID);
			it.colorName = Item.COLOR_ORANGE;
			it.createOptionItem();
			if (Map.r.nextInt(100) < 20)
				it.level += 5;
//			if(Map.r.nextInt(100)<40)
//				it.lock = 1;
			it.plus = (byte) (Map.r.nextInt(4) + 2);
		} else if (idTemplate == -9) {
			it = Map.dropManhAnRanDom(Map.r.nextInt(100) < 50 ? 0 : 1, Map.r.nextInt(100) < 30 ? Item.COLOR_ORANGE : Item.COLOR_VIOLET);
			if (Map.r.nextInt(100) < 30)
				it.lock = 1;
		} else if (idTemplate == -10)
			it = Map.dropNglGhepPP();
		else if (idTemplate == -11)
			it = Map.dropNguyenLieuSetMonster(Map.r.nextInt(60) + 30);
		else if (idTemplate == -12) {
			it = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100) < 20 ? ItemTemplate.THUC_AN_THIT :
					(Map.r.nextInt(100) < 40 ? ItemTemplate.THUC_AN_THAO_DUOC : ItemTemplate.THUC_AN_CON_TRUNG)));
		} else if (idTemplate == -16) {
			it = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100) < 30 ? ItemTemplate.LONG_DEN_HOA_SEN :
					(Map.r.nextInt(100) < 50 ? ItemTemplate.LONG_DEN_BI_NGO : ItemTemplate.LONG_DEN_DI_THU)));
			int time = EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(time);
			it.allOptionItem.put(NameOptionItem.HET_HAN, op);
			it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000L);
		} else if (idTemplate <= -13 && idTemplate >= -15) {
			short idItem = idSet1[Map.r.nextInt(idSet1.length)];
			if (idTemplate == -14)
				idItem = idSet2[Map.r.nextInt(idSet2.length)];
			if (idTemplate == -15)
				idItem = idSet3[Map.r.nextInt(idSet3.length)];
			it = new Item(Map.All_ITEM_TEMPLATE.get(idItem));
			it.setMysteryNumber((byte) 1);
			ItemTemplate tp = it.getItemTemplate();
			it.createOptionItemSet(tp.arrayPart[0], tp.arrayPart[1], (short) 0, p);
			it.plus = (byte) (Map.r.nextInt(6) + 10);
			int time = EventHalloween.TIME_GIFT[1][Util5L.getIndexRandom(EventHalloween.PC_TIME_GIFT[1])];
			ItemOption op = new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(time);
			it.allOptionItem.put(NameOptionItem.HET_HAN, op);
			it.setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000L);
		} else it = new Item(Map.All_ITEM_TEMPLATE.get(idTemplate));
		it.quantity = Util5L.getRandomMinMax(QuantityTuiQua[typeTuiQua][index][0], QuantityTuiQua[typeTuiQua][index][1]);
		if (idTemplate == ItemTemplate.XU) {
			p.addXu(it.quantity);
			p.sendMessage(MessageCreator.DeleteItem(null, p));
		}
		allGift.add(it);
		return allGift;
	}

	public static int[][] idGift_HOPQUA_HOA = {
			{ItemTemplate.EXP_ITEM, 50000}, {ItemTemplate.HP_TO, 100}, {ItemTemplate.MP_TO, 100}, {ItemTemplate.LENH_BAI_GIA_TOC, 1}, {-1, 1},
			{ItemTemplate.XU, 1}, {ItemTemplate.KEO_GAY, 1}, {ItemTemplate.DAO_THOI_TRANG_1, 1}, {ItemTemplate.KIEM_NAM_THOI_TRANG_1, 1}, {ItemTemplate.KIEM_NU_THOI_TRANG_1, 1},
			{ItemTemplate.PHI_DAO_THOI_TRANG_1, 1}, {ItemTemplate.BONG_THOI_TRANG_1, 1}

	};
	public static int[] time_VK = {360, 360, 360, 360, 360, 720, 720, 720, 1440, 2880, 4320};
	public static int[] pc_HOPQUA_HOA = {200, 400, 400, 300, 5, 300, 200, 50, 50, 50, 50, 50};
}
