package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.util.Collection;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.ClanHandler;
import real.cmd.ICommandHandler;
import real.cmd.LoginHandler;
import real.cmd.PartyHandler;
import real.cmd.RequestCharInfoHandler;
import real.cmd.RequestNPCInfoHandler;
import server.ServerController;
import util.Cout;
import data.DataGame;
import data.Database;
import data.Logger;
import data.MarKetMap;
import data.OtherHandle;

public class RealController extends ServerController {

    public IDGen idGen;
    public static Hashtable<Integer, Map> mapList = new Hashtable<Integer, Map>();
    private static final Hashtable<Integer, ICommandHandler> commandHandler = new Hashtable<Integer, ICommandHandler>();

    public boolean running = true;
    public static boolean savingChar;

    public static RealController intance;
    public static String maquee = "";//"Thân chào các bạn. Hiện đã có bản sửa lỗi cho phiên bản 1.1.0. Các bạn vui lòng truy cập vào trochoididong.net hoặc link cập nhật để cập nhật lại. Chúc các bạn chơi game vui vẻ.";
    public static OtherHandle otherHandle = new OtherHandle();

    public void initMapKPAH() {
        Map m = null;
    }

    public static Vector<Map> all_map_train = new Vector<Map>();

    public void initData() {
        initMapKPAH();
        AnimationData.loadAnimationData();
        // nhung thu nay k xu ly trong map
        commandHandler.put(CMD_SERVER.LOGIN, new LoginHandler());
        commandHandler.put(CMD_SERVER.ADMIN_COMMAND, new AdminHandler());
        commandHandler.put(CMD_SERVER.CHAR_INFO, new RequestCharInfoHandler());
        commandHandler.put(CMD_SERVER.NPC_INFO, new RequestNPCInfoHandler());
        commandHandler.put(CMD_SERVER.PARTY, new PartyHandler());
        commandHandler.put(CMD_SERVER.CLAN, new ClanHandler());

        Cout.Debug("Da add xong CMD");
		/*commandHandler.put(CMD.REQUEST_REGISTER, new RequestRegisterHandler());
		commandHandler.put(CMD.REQUEST_NPC_INFO, new RequestNPCInfoHandler());
		
		commandHandler.put(CMD.CREATE_CHAR, new CreateCharHandler());
		commandHandler.put(CMD.SELECT_CHAR, new SelectCharHandler());
		commandHandler.put(CMD.CMD_NEW_QUEST, new QuestHandler());
		commandHandler.put((int)CMD.REQUEST_TEMPLATE, new RequestTemplateInfo());*/
        Map m = null;
        mapList.put(0, m = new Map(0, 0, "An Bình Trấn"));
        mapList.put(1, m = new Map(1, 1, "Trung Vạn Sơn"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(2, m = new Map(2, 2, "Thượng Vạn Sơn"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(3, m = new Map(3, 3, "Bến tàu An Bình"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(4, m = new Map(4, 4, "Vũng Cầu"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(5, m = new Map(5, 5, "Tuyết Sơn Trấn"));
        m.doAddCharBot();
        mapList.put(6, m = new Map(6, 6, "Hạ Vạn Sơn"));
//		m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(7, m = new Map(7, 7, "Hạ Bách Tùng"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(8, m = new Map(8, 8, "Thác Cây Cô Đơn"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(9, m = new Map(9, 9, "Bến tàu Cát Lở"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(10, m = new Map(10, 10, "Bãi Nhộng"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(11, m = new Map(11, 11, "Lại Sơn"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(12, m = new Map(12, 12, "Hồ Vực"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(13, m = new Map(13, 13, "Rừng Hà Bá"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(14, m = new Map(14, 14, "Rừng Vũ Nữ"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(15, m = new Map(15, 15, "Tĩnh Khâu"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(16, m = new Map(16, 16, "Đông Mỹ"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(17, m = new Map(17, 17, "Thác Băng"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(18, m = new Map(18, 18, "Thạch Hàn"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(19, m = new Map(19, 19, "Sa Kim"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(20, m = new Map(20, 20, "Sa Thổ")); // map test
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(21, m = new Map(21, 21, "Hang Ma Trơi"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(22, m = new Map(22, 22, "Vực Ngoằn Ngoèo"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(23, m = new Map(23, 23, "Vực Biên Bức"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(24, m = new Map(24, 24, "Ốc đảo Thanh Diệp"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(25, m = new Map(25, 25, "Đầm Gai"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(26, m = new Map(26, 26, ""));
        m.doAddCharBot();
        mapList.put(27, m = new MapBangHoi(27, 27, "Lãnh Địa Bang"));
        m.doAddCharBot();
        mapList.put(28, m = new Map(28, 28, ""));
        m.doAddCharBot();
        mapList.put(29, m = new Map(29, 29, "Thượng Bách Tùng"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(30, m = new Map(30, 30, "Vực Song Hỏa Thụ"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(31, m = new Map(31, 31, "Hang Động 1"));
        m.doAddCharBot();
        mapList.put(32, m = new Map(32, 32, "Song Cầu"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(33, m = new Map(33, 33, "Hắc Vực"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(34, m = new Map(34, 34, "Trúc Lâm Tự"));
        m.doAddCharBot();
        mapList.put(35, m = new Map(35, 35, "Vô Cực Đạo"));
        m.doAddCharBot();
        mapList.put(36, m = new Map(36, 36, "Thủy Liên Viện"));
        m.doAddCharBot();
        mapList.put(37, m = new Map(37, 37, "Ma Chu Cốc"));
        m.doAddCharBot();
        mapList.put(38, m = new Map(38, 38, "Hỏa Long Bang"));
        m.doAddCharBot();
        mapList.put(39, m = new Map(39, 39, ""));
        m.doAddCharBot();
        mapList.put(40, m = new Map(40, 40, ""));
        m.doAddCharBot();
        mapList.put(41, m = new Map(41, 41, "Trường Dã"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(42, m = new Map(42, 42, ""));
        m.doAddCharBot();
        mapList.put(43, m = new Map(43, 43, ""));
        m.doAddCharBot();
        mapList.put(44, m = new Map(44, 44, "Hoa Sơn Đỉnh"));
        m.doAddCharBot();
//		all_map_train.add(m);
        mapList.put(45, m = new Map(45, 45, "Cồn Khất Lang"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(46, m = new Map(46, 46, "Hang Động 2"));
        m.doAddCharBot();
        mapList.put(48, m = new Map(48, 48, "Hang Động 3"));
        m.doAddCharBot();

        mapList.put(49, m = new Map(49, 49, "Cồn Khương Lang"));
        m.doAddCharBot();
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(50, new Map(50, 50, "Khu vực chờ"));

        mapList.put(52, new MapHangDong(52, 52, "Hang Động 1"));
        mapList.put(53, new MapHangDong(53, 53, "Hang Động 2"));
        mapList.put(54, new MapHangDong(54, 54, "Hang Động 3"));

        mapList.put(55, new MapSinhTu(55, 55, "Sinh tử cốc"));


        mapList.put(51, new MapThachDau(51, 51, "Đấu trường"));
        mapList.put(67, m = new Map(67, 67, "Hắc Tuyền Lâm"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(56, m = new Map(56, 56, "Hậu sơn Trúc Lâm Tự"));
        mapList.put(57, m = new Map(57, 57, "Hậu sơn Thủy Liên Viện"));
        mapList.put(58, m = new Map(58, 58, "Hậu sơn Vô Cực Đạo"));
        mapList.put(59, m = new Map(59, 59, "Hậu sơn Hỏa Long Bang"));
        mapList.put(60, m = new Map(60, 60, "Hậu sơn Ma Chu Cốc"));

        mapList.put(65, new MapPhoBan(65, 65, "Vượt ải"));
//		mapList.put(65, new MapPhoBanMoi(65,65,"Vượt ải"));


        mapList.put(61, m = new MarKetMap(61, 61, "Chợ"));

        // khu vuc tu
        mapList.put(66, m = new Map(66, 66, "Ốc Đảo"));
        mapList.put(50, m = new Map(50, 50, "Ốc Đảo 1"));

        // map moi
        mapList.put(74, m = new Map(74, 74, "Chân núi Trường Bạch"));
        all_map_train.add(m);
        mapList.put(75, m = new Map(75, 75, "Đông Trường Bạch Sơn"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(76, m = new Map(76, 76, "Tây Trường Bạch Sơn"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(77, m = new Map(77, 77, "U Viễn Cốc"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(78, m = new Map(78, 78, "U Minh Sơn"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(79, m = new Map(79, 79, "Hỏa Hầu Giới"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(80, m = new Map(80, 80, "Đầm tử vong"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(81, m = new Map(81, 81, "Nữ tặc lâm"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(82, m = new Map(82, 82, "Phù du lâm"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(83, m = new Map(83, 83, "Đầm Độc Oa"));
        m.isMapTrain = true;
        all_map_train.add(m);

        mapList.put(84, m = new MapCho(84, 84, "Khu mua bán"));

        mapList.put(85, new MapLoiDai(85, 85, "Lôi đài"));

        // map ngu hanh
        mapList.put(68, m = new MapMineral(68, 68, "Chân núi Ngũ hành", MapMineral.MAP_TRUNG_TAM_CT, 0));
        mapList.put(69, m = new MapMineral(69, 69, "Thổ Sơn", MapMineral.MAP_THO, 0));
        mapList.put(70, m = new MapMineral(70, 70, "Hỏa Sơn", MapMineral.MAP_HOA, 0));
        mapList.put(71, m = new MapMineral(71, 71, "Thủy Sơn", MapMineral.MAP_THUY, 0));
        mapList.put(72, m = new MapMineral(72, 72, "Mộc Sơn", MapMineral.MAP_MOC, 0));
        mapList.put(73, m = new MapMineral(73, 73, "Kim Sơn", MapMineral.MAP_KIM, 0));

        mapList.put(86, m = new MapMineral(86, 86, "Khu an toàn", MapMineral.Map_AN_TOAN, 0));
        mapList.put(87, m = new MapMineral(87, 87, "Khu an toàn", MapMineral.Map_AN_TOAN, 0));
        mapList.put(91, m = new Map(91, 91, "Đấu trường"));

        mapList.put(88, m = new Map(88, 88, "Đầm Hắc Thuỷ"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(89, m = new Map(89, 89, "Lưu Sa Hà"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(90, m = new Map(90, 90, "Chân Núi Côn Lôn"));
//		all_map_train.add(m);
        mapList.put(92, m = new Map(92, 92, "Nam Môn"));
//		all_map_train.add(m);
        mapList.put(93, m = new Map(93, 93, "Thiên Sơn"));
//		all_map_train.add(m);
        mapList.put(94, m = new Map(94, 94, "Mạc Cát Lâm"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(95, m = new Map(95, 95, "Thanh Thành Sơn"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(96, m = new Map(96, 96, "Mai Lý Sơn"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(97, m = new Map(97, 97, "Mạc Cao Quật"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(98, m = new Map(98, 98, "Tường Vân Động"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(99, m = new Map(99, 99, "Điểm Thương Động"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(100, m = new Map(100, 100, "Dược Vương Cốc"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(101, m = new Map(101, 101, "Kỳ Linh Cốc"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(102, m = new Map(102, 102, "Tần Lăng"));
        m.isMapTrain = true;
        all_map_train.add(m);
        mapList.put(103, m = new Map(103, 103, "Vạn Lý Sơn"));
        m.isMapTrain = true;
        all_map_train.add(m);

        mapList.put(104, m = new MapHaiQua(104, 104, "Tiên Lâm"));
        mapList.put(105, m = new Map(105, 105, "Map chờ Tiên Lâm"));
        mapList.put(106, m = new Map(106, 106, "Map đấu trường bang"));
        mapList.put(107, m = new Map(107, 107, "khu chờ Sinh tử Lôi đài"));
        mapList.put(108, m = new Map(108, 108, "Tàng Kiếm Sơn Trang"));

        mapList.put(109, new MapPk(109, 109, "Lôi đài môn phái"));
        mapList.put(110, m = new Map(110, 110, "Thương Hội Long Môn"));

        // hang dong 3x 4x 5x
        mapList.put(111, m = new MapVuotAiHangDong(111, 111, "Đầm lầy 1"));
        mapList.put(112, m = new MapVuotAiHangDong(112, 112, "Đầm lầy 2"));
        mapList.put(113, m = new MapVuotAiHangDong(113, 113, "Đầm lầy 3"));
        // hang dong 6x 7x
        mapList.put(114, m = new MapVuotAiHangDong(114, 114, "Núi tuyết 3"));
        mapList.put(115, m = new MapVuotAiHangDong(115, 115, "Núi tuyết 2"));
        mapList.put(116, m = new MapVuotAiHangDong(116, 116, "Núi tuyết 1"));

        // hang dong 8x 9x
        mapList.put(117, m = new MapVuotAiHangDong(117, 117, "Sa mạc 2"));
        mapList.put(118, m = new MapVuotAiHangDong(118, 118, "Sa mạc 3"));
        mapList.put(119, m = new MapVuotAiHangDong(119, 119, "Sa mạc 1"));

        mapList.put(120, m = new Map(120, 120, "Lối vào"));
        mapList.put(121, m = new MapVuotAiHangDong(121, 121, "Núi châu báu"));

        System.out.println("tong so map train: " + all_map_train.size());
    }

    public static String[] NAME_MAP = {
            "An Bình Trấn", "Trung Vạn Sơn", "Thượng Vạn Sơn", "Bến tàu An Bình", "Vũng Cầu"
            , "Tuyết Sơn Trấn", "Hạ Vạn Sơn", "Hạ Bách Tùng", "Thác Cây Cô Đơn", "Bến tàu Cát Lở", "Bãi Nhộng"
            , "Lại Sơn", "Hồ Vực", "Rừng Hà Bá", "Rừng Vũ Nữ", "Tĩnh Khâu", "Đông Mỹ", "Thác Băng", "Thạch Hàn"
            , "Sa Kim", "Sa Thổ", "Hang Ma Trơi", "Vực Ngoằn Ngoèo", "Vực Biên Bức", "Ốc đảo Thanh Diệp"
            , "Đầm Gai", "", "", "", "Thượng Bách Tùng", "Vực Song Hỏa Thụ", "", "Song Cầu", "Hắc vực"
            , "Trúc Lâm Tự", "Vô Cực Đạo", "Thủy Liên Viện", "Ma Chu Cốc", "Hỏa Long Bang",
            "", "", "Trường Dã", "", "", "", "Cồn Khất Lang", "", "", "", "Cồn Khương Lang", "Khu vực chờ", "Ốc Đảo 1", "Đấu Trường", "", "", "",/*55*/
            "Hậu sơn Trúc Lâm Tự", "Hậu sơn Thủy Liên Viện", "Hậu sơn Vô Cực Đạo", "Hậu sơn Hỏa Long Bang", "Hậu sơn Ma Chu Cốc", "Chợ", "", "", "", "Vượt ải", "Ốc Đảo", "Hắc Tuyền Lâm",/*67*/
            "Chân núi Ngũ hành", "Thổ Sơn", "Hỏa Sơn", "Thủy Sơn", "Mộc Sơn", "Kim Sơn",
            "", "", "Tây Trường Bạch Sơn", "", "", "", "", "Nữ tặc lâm", "", "", "Khu mua bán", "Lôi Đài", "Khu Chờ Chính Đạo", "Khu Chờ Tà Đạo",
            //88
            "Đầm Hắc Thuỷ", "Lưu Sa Hà", "Chân Núi Côn Lôn", "Đấu trường", "Nam Môn", "Thiên Sơn", "Mạc Cát Lâm", "Thanh Thành Sơn",
            "Mai Lý Sơn", "Mạc Cao Quật", "Tường Vân Động", "Điểm Thương Động", "Dược Vương Cốc", "Kỳ Linh Cốc", "Tần Lăng", "Vạn Lý Sơn"
            , "Tiên Lâm", "Map chờ Tiên Lâm"/*105*/, "", "", "", "", "Thương Hội Long Môn"/*110*/, "Đầm lầy 1", "Đầm lầy 2", "Đầm lầy 3", "Núi tuyết 3", "Núi tuyết 2", "Núi tuyết 1", "Sa mạc 2", "Sa mạc 3", "Sa mạc 1", "Chân núi", "Núi châu báu"/*121*/
    };

    public RealController() {
        super(2);
        intance = this;
        idGen = new IDGen(32000);
        idGen.setMaxCatalory(7,
                new int[]{Actor.CAT_PLAYER, Actor.CAT_MONSTER, Actor.CAT_ITEM, Actor.CAT_POTION, Actor.CAT_PARTY, Actor.CAT_MATERIAL, Actor.CAT_SPECIAL_ITEM},
                new int[]{32000, 32000, 32000, 32000, 32000, 32000, 32000}
        );
    }

    public static ICommandHandler getHandler(int cmd) {
        return commandHandler.get(cmd);
    }

    public static ICommandHandler getHandler() {
        return commandHandler.get(47);
    }

    @Override
    public void processMessage(Session session, Message message) {
        try {
            while (savingChar) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
            }
            ICommandHandler handler = commandHandler.get(message.command);
            //if(message.command== CMD_SERVER.GET_ANY_IMAGE_MAP)
//				Cout.println(message.command+" TRONG XU LY MSG CUA REAL "+session.userID);
//			System.out.println("CMD NHAN DC "+message.command);
            if (handler != null) {
//				Cout.println("XU LY DATA "+handler);
                handler.process(session, message);
            } else {
                ///nhung thu nay cu gui len la xai
                Char p = CharManager.instance.getByUserID(session.userID);
				/*if(message.command==Client2ServerCommand.IMG_MONSTER){
					DataGame.processMessage(p, message,session);
				}else if(message.command==Client2ServerCommand.IMG_TREE){
					DataGame.sendMsgCloth2Player(session,message);
				}else if(message.command==Client2ServerCommand.DYNAMIC_EFF){
					DataGame.sendMsgGetDataEff(session, message);
				}else if(message.command==Client2ServerCommand.GET_ANY_IMAGE){
					DataGame.sendByteImg(session, message);
				}else if(message.command==Client2ServerCommand.ADMIN_GET_INFO_CCU){
					DataGame.sendInfoCCU(session);
				}else*/

                if (message.command == CMD_SERVER.MOVE) {
                    p.doPlayerMove(message);
                } else if (message.command == CMD_SERVER.ITEM_INFO) {

                } else if (message.command == CMD_SERVER.CMD_SET_ZOOM_LEVEL) {
                    try {
                        session.zoomLevel = message.dis.readByte();
                    } catch (Exception e) {
                    }
                } else if (message.command == CMD_SERVER.GET_ANY_IMAGE) {
                    DataGame.sendByteImg(session, message);
                } else if (message.command == CMD_SERVER.GET_ANY_BYTE_DATA) {
                    DataGame.sendByteData(session, message);
                } else if (message.command == CMD_SERVER.CHARLIST_FINISH_INTRO) {
                    Map.doFinishIntro(session, message);
                } else if (message.command == CMD_SERVER.CMD_GET_CHUNK_DATA) {
                    DataGame.sendByteDataChunk(session, message);
                } else if (p != null && p.userID > 0 && p.isBot == -1 && p.map != null) {
                    p.map.notifyMap();
                    if (message.command == CMD_SERVER.MOVE) {
                        p.doPlayerMove(message);
                    } else if (privateMessage((byte) message.command)) {
                        if (message.command == CMD_SERVER.BUY_ITEM_FROM_NPC) {
                            if (!p.map.isMapBanhang())
                                p.map.processMessage(p, message);
                            else
                                p.map.addPlayerMessage(p, message);
                        } else
                            p.map.processMessage(p, message);
                    } else {
                        p.map.addPlayerMessage(p, message);
                    }
                } else {
                    try {
                        otherHandle.process(session, message);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            }
        } catch (Exception e) {
            Logger.logError(e);
//			e.printStackTrace();
        }
    }

    public static Hashtable<Byte, Byte> privateCmd = new Hashtable<Byte, Byte>();

    static {
        try {
            byte[] pCmd = {
                    CMD_SERVER.BUY_ITEM_FROM_NPC, CMD_SERVER.CHAT_WORLD, CMD_SERVER.CMD_FRIEND_MANAGER, CMD_SERVER.CHAT_PLAYER,
                    CMD_SERVER.CMD_POPUP, CMD_SERVER.LIST_INFO, CMD_SERVER.GET_ANY_IMAGE_MAP,
                    CMD_SERVER.USE_ITEM, CMD_SERVER.CHAT, CMD_SERVER.PLAYER_ATTACK_MONSTER, CMD_SERVER.CMD_VIEW_WEARING_CHAR, CMD_SERVER.MONSTER_INFO,
                    CMD_SERVER.GET_ITEM, CMD_SERVER.CHANGE_MAP, CMD_SERVER.SELL_ITEM, CMD_SERVER.CHANGE_PK,
            };
            for (int i = 0; i < pCmd.length; i++) {
                privateCmd.put(pCmd[i], pCmd[i]);
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public boolean privateMessage(byte cmd) {
        return (privateCmd.get(cmd) != null);
    }

    public static boolean resetTime = false;

    public static String maquee2 = "";
    public static String[] dayAlertMarquest2 = {""};

    public static void checkResetTimeXP() {
		/*if(Map.checkRcvXP){// neu co bat chuc nang tinh thoi gan choi thi xet
			Calendar cl = Calendar.getInstance();
			int iHour = cl.get(Calendar.HOUR_OF_DAY);
			if (iHour == 0&&!resetTime) {
				resetTime=true;
				// update lai so thoi gian cho nay
				Database.instance.updateAllTimeXP();
				for(int i=0;i<CharManager.instance.vChars.size();i++){
					Char p=CharManager.instance.vChars.get(i);
					p.timeXP=0;
				}
			}else if(iHour!=0&&resetTime){
				resetTime=false;
			}
		}*/
    }

    @Override
    public void onDisconnected(Session conn) {
//		System.out.print(" N "+conn.userID);
        try {
            if (conn.userID != -1) // Already Login
            {
                Char p = CharManager.instance.getByUserID(conn.userID);
                if (p != null) // Already select char and play
                {
                    CharManager.instance.kickPlayer(p);
                    p.exit = true;
//				}
                }
            }

        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public void saveAllChar(boolean shutdownServer) {
        savingChar = true; // Map Thread when see this flag = true will pause
        // running

        Collection<Map> maps = mapList.values();
        boolean ready = false;
//		while (!ready) {
//			System.out.println("RUN HOAN");
//			ready = true;
//			for (Map map : maps) {
//				if (map.map_run_state == Map.STATE_PROCESS)
//					ready = false;
//			}
//			try {
//				Thread.sleep(100);
//			} catch (InterruptedException e) {
//			}
//		}
        // All map thread has pause, now save char
        System.out.println("savechar ");
        for (int i = 0; i < CharManager.instance.vChars.size(); i++) {
            try {
                Char c = CharManager.instance.vChars.elementAt(i);
                if (c.isBot != -1)
                    continue;
//				System.out.println("SAVE CHAR "+c.charname+" >> "+c.nTimePrivatePB);
                try {
                    short id = MapPhoBan.playerInPhoBan.get(c.userID);
                    RegionPhoBan rg = (RegionPhoBan) c.map.getRegion(id);
                    if (rg != null) {
                        int time = rg.getRemainTime();
//						System.out.println("KIEM TRA "+c.charname+" >> "+c.nTimePrivatePB);
                        if (time > 0) {// con thoi gian pho ban va la lan di ton tien
//							System.out.println("TRA LAI TIEN DI PHO BAn");
                            if (c.nTimePrivatePB > 1) {
                                Database.instance.addMoneyPhoban(c.charname, 0, 5);
                                Database.instance.saveOrtherLog("", c.charname, "tra lai tien di pho ban 5 luong", "tratienpb");
                            } else {// tra lai luot pho ban free khi bao tri
                                c.nTimePrivatePB = 0;
                            }
                        }
                    }

                } catch (Exception e) {
                }
                Database.instance.saveChar(c, true);
                //			Database.instance.saveItem(c);
//				Database.instance.saveCharQuest(c.charDBID, c.char_quest);
                Database.instance.saveLoginLogOut(c.charname, "logout_" + c.lvDetail.lv + "_" + c.lvDetail.getExp());
                Database.instance.saveLoginLogOut(c.charname, "xplost_" + c.lvDetail.lv + "_" + c.xpLost + "_" + c.getxu() + "_" + c.getLuong());

//				Database.instance.saveLogActiveUser(c.charname+"_logout",c.lvDetail.lv+"");

//				String info[]= c.getListGem();
//				Database.instance.logGemItem("tob_log_other_gem", c.charname,info[0], "ag");
//				Database.instance.logGemItem("tob_log_other_gem", c.charname,info[0], "agl");
//				UserLogger.flushToFile(c.charname);
            } catch (Exception e) {
                // TODO: handle exception
            }
//			Database.instance.saveAllSaveChar();
        }
        try {// save thong tin cac char uy thac
//			for (Char c : CharManager.instance.charID_out.values()) {
            for (int i = 0; i < CharManager.instance.vChars_OUT.size(); i++) {
                Char c = CharManager.instance.vChars_OUT.get(i);
                if (c.isBot != -1)
                    continue;
                Database.instance.saveChar(c, true);
                Database.instance.saveLoginLogOut(c.charname, "logout_" + c.lvDetail.lv + "_" + c.lvDetail.getExp() + " uy thac");
                Database.instance.saveLoginLogOut(c.charname, "xplost_" + c.lvDetail.lv + "_" + c.xpLost + "_" + c.getxu() + "_" + c.getLuong() + " uy thac");
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
        for (CharTop c : Char.ALL_CHAR_TOP_DANH_VONG.values()) {
            try {
                Database.instance.updatePointChar(c.charDbID, "point1", c.point1_danhvong);
            } catch (Exception e) {

            }
        }

        System.out.println("SAVE XONG");
//		System.out.println("done");
//		savingChar = false;
//		if (shutdownServer) {
//			System.out.println("Exit server");
//			Database.connPool.freeAll();
//			try {
//				Thread.sleep(10000);
//			} catch (Exception e) {
//				// TODO: handle exception
//			}
//		}
    }

    @Override
    public void onDisconnectedFromLocalPlace(Session conn) {
        // TODO Auto-generated method stub

    }

    @Override
    public boolean isHandlerLogin() {
        // TODO Auto-generated method stub
        return false;
    }

}
