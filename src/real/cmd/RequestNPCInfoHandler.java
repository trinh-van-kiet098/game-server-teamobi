package real.cmd;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.util.Vector;

import real.Actor;
import real.Char;
import real.CharDauTruongTuDo;
import real.CharManager;
import real.Clan;
import real.EventHalloween;
import real.EventNguuLangChucNu;
import real.EventNoel;
import real.EventNoel2019;
import real.EventTet;
import real.EventTrungThu;
import real.EventWorldCup;
import real.Map;
import real.MapHaiQua;
import real.MapMineral;
import real.MessageCreator;
import real.NpcInfo;
import real.RegionHangDongBang;
import real.TranhDoatLanhTho;
import server.TeamServer;
import data.CharCongThanh;
import data.CharInfo;
import data.CharSell;
import data.CharThiDau;
import data.Item;
import data.ItemTemplate;
import data.Text;
import data.TopInfo;

public class RequestNPCInfoHandler implements ICommandHandler {
	/**
	 * Dung cho vua bán ngay trong hành trang của nhân vật
	 */
	public static final byte NPC_IN_INVENTORY = -126;
	
	public static final short NPC_VO_THUONG_TU=0;
	public static final short NPC_DAT_NGO_DAI_SU=1;
	public static final short NPC_TAM_HAO=2;
	public static final short NPC_LUC_UY=3;
	public static final short NPC_TRINH_CA=4;
	public static final short NPC_NGON_HY=5;
	public static final short NPC_GIANG_LAM=6;
	public static final short NPC_MA_LAC_TUYET=7;
	public static final short NPC_PHUONG_TANG_DU=8;
	public static final short NPC_TO_MIEN=9;
	public static final short NPC_OTHER=10;
	public static final short NPC_VO_THIEN_TU=11;
	public static final short NPC_VO_TOAN_TU=12;
	public static final short NPC_KHONG_TANH=13;
	public static final short NPC_DU_Y=14;
	public static final short NPC_HONG_TO_TO=15;
	public static final short NPC_PHUONG_LAN_DA=16;
	public static final short NPC_NHAN_PHA_NGUYET=17;
	public static final short NPC_BACH_MI=18;
	public static final short NPC_TUYET_TRAN_SU_THAI=19;
	public static final short NPC_THAC_DUNG_CHI=20;
	public static final short NPC_TRAM_NHUOC_BANG=21;
	public static final short NPC_TRAN_TU_GIA=22;
	public static final short NPC_LONG_TIEU_PHONG=23;
	public static final short NPC_HOA_LONG=24;
	public static final short NPC_GIAC_VIEN=25;
	public static final short NPC_GIOI_TINH_THUONG_NHAN=26;
	public static final short NPC_HOI_MINH=27;
	public static final short NPC_MA_THIEN_LANH=28;
	public static final short NPC_MA_TIEU_NAI=29;
	public static final short NPC_MA_CHU_NGOC=30;
	public static final short NPC_MA_DICH=31;
	public static final short NPC_MA_CHU_LAO_LAO=32;
	public static final short NPC_TAM_NGUYEN_THUONG_NHAN=33;
	public static final short NPC_THACH_HONG=34;
	public static final short NPC_PHONG_TUC=35;
	public static final short NPC_TIEU_LIEN=36;
	public static final short NPC_TIEU_HO=37;
	public static final short NPC_DIEU_NGAN=38;
	public static final short NPC_TIEN_THIEN_PHU=39;
	public static final short NPC_THU_KHO=40;
	public static final short NPC_MINH_NGUYET=41;
	public static final short NPC_THU_THANH=42;
	public static final short NPC_NGOC_NGU=43;
	public static final short NPC_OTHER2=44;
	public static final short NPC_DAI_HUNG=45;
	public static final short NPC_LAO_AN_MAY=46;
	public static final short NPC_TIEU_DOI_TRUONG=47;
	public static final short NPC_GIANG_LAM2=48;
	public static final short NPC_CHIEN_TRUONG=49;
	public static final short NPC_AN_TROM=50;
	
	public static final short NPC_LAM_TUNG=52;
	public static final short NPC_TRU_BIEN=53;
	public static final short NPC_KHU0=54;
	public static final short NPC_TOP=55;
	public static final short NPC_HANG_NGA=56;
	public static final short NPC_PHU_THUY_HALLOWEEN = 57;
	public static final short NPC_ONG_GIA_NOEL = 58;
	public static final short NPC_CAYTHONG_NOEL = 59;
	public static final short NPC_TIEU_DOI_TRUONG_LANG=60;
	public static final short NPC_MOC_THIEN_DINH_1=61;
	public static final short NPC_MOC_THIEN_DINH_2=62;
	public static final short NPC_MOC_THIEN_DINH_3=63;
	public static final short NPC_THU_KHO_BANG=64;
	
	public static final short NPC_GATE_SINH=65;
	public static final short NPC_GATE_THUONG=66;
	public static final short NPC_GATE_DO=67;
	public static final short NPC_GATE_CANH=68;
	public static final short NPC_GATE_TU=69;
	public static final short NPC_GATE_KINH=70;
	public static final short NPC_GATE_KHAI=71;
	public static final short NPC_GATE_HUU=72;
	
	public static final short NPC_DUOC_VUONG = 73;
	public static final short NPC_DAU_TRUONG_BANG = 74;
	public static final short NPC_ARENA_1 = 75;
	public static final short NPC_ARENA_2 = 76;
	
	public static final short NPC_NGUU_LANG = 77;
	public static final short NPC_CHUC_NU = 78;
	
	public static final short NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN=51;
	public static final short NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA=79;
	public static final short NPC_THUONG_NHAN_THAN_BI_BANG_GAN=80;
	public static final short NPC_THUONG_NHAN_THAN_BI_BANG_XA=81;
	public static final short NPC_LONG_MON_DICH_TRAM=82;
	
	public static final short NPC_HOA_SA_THACH = 83;
	public static final short NPC_THUY_SA_THACH = 84;
	public static final short NPC_MOC_SA_THACH = 85;
	public static final short NPC_KIM_SA_THACH = 86;
	public static final short NPC_THO_SA_THACH = 87;

	public static final short NPC_HA_TIEN_CO = 88;
	public static final short NPC_SA_NGO_TINH = 89;
	
	public static final short NPC_VUA_HUNG = 90;
	
	public static final short NPC_GATE_TEMP0 = -10;
	public static final short NPC_GATE_TEMP1 = -20;
	public static final short NPC_GATE_TEMP2 = -30;
	public static final short NPC_GATE_TEMP3 = -40;
	public static final short NPC_GATE_TEMP4 = -50;
	public static final short NPC_GATE_TEMP5 = -60;
	public static final short NPC_GATE_TEMP6 = -70;
	public static final short NPC_GATE_TEMP7 = -80;
	
	public static final short NPC_KHU1=-81;
	public static final short NPC_KHU2=-82;
	public static final short NPC_KHU3=-83;
	public static final short NPC_KHU4=-84;
	
	/// npc char
	public static final short NPC_TINH_HAI=100;
	public static final short NPC_TO_LAP=101;
	public static final short NPC_PHI_NHI=102;
	public static final short NPC_DAO_PHAP=103;
	public static final short NPC_DA_HOA=104;
	public static final short NPC_PHAT_QUA_GIANG_SINH = 105;
	
	
	public static final short USE_RING=1000;
	public static final short SELL_ITEM=-500;
	public static final short TRADE=-1000;// trao doi item
	public static final short SET_SLOGAN=-2000;// trao doi item
	public static final short KHO_BANG = -3000;
	
	public static final short NPC_TUI_HANH_TRANG2=-4500;
	public static final short NPC_TUI_HANH_TRANG3=-5500;
	
	public static final short ID_VE_LANG=-1;

	public static final short DONATE_CLAN_XU = 1100;
	public static final short DONATE_CLAN_LUONG = 1101;
//	public static final short PHAT_LUONG_CA_NHAN = 1102;
	public static final short PHAT_LUONG_CHUC_VU = 1103;
	public static final short SELECT_ICON_CLAN = 1104;
	public static final short NPC_OUT_CLAN = 1105;
	public static final short NPC_SELECT_MEMBER_CLAN = 1106;// 10 opdau danh cho viec chon chuc nang trong list member, 190 id sau se dung cho viec khac
	public static final short PHAT_LUONG_CA_NHAN = 1110; // 1110 - 1180

	public static final short NPC_END_SELECT_MEMBER_CLAN = 1306;//
	public static final short NPC_CLAN_J2ME = 1307;//7

	
	public static final short NPC_SELL_ITEM = 1308;//1308 ->1408
		
	public static final short NPC_TANG_HOA = 1400;//7
	
	public static final short NPC_QUYEN_GOP_BANG=32001;
	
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
	
	public static final short NPC_DANH_HIEU = 1803;
	
//	public static Vector<Short>ID_PLAYER_BAN_HANG=new Vector<Short>();
	public static short ID_PLAYER_BAN_HANG=2000;
	/**
	 * idnpc 2000-32000 la danh cho nguoi choi dang ban item
	 */
	public static void init(){
		if(EventNguuLangChucNu.isEventNguuLangChucNu()){
			POS_NPC_IN_MAP[NPC_NGUU_LANG]=new short[]{0,16,28};
			NAME_NPC[NPC_CHUC_NU]="Chức nữ";
			DEFAULT_NPC_TALK[NPC_CHUC_NU]=new String[]{"Cuối cùng cũng có thể gặp lại Ngưu Lang. Trời không phụ lòng người <3"};
			Map.monsterTemplates.get(Char.ID_MONSTER_CHUCNU).name="Chức nữ";
		}
		if(!EventHalloween.isFinishEventHalloween()){
			POS_NPC_IN_MAP[NPC_PHU_THUY_HALLOWEEN]=new short[]{0,16,28};
		}
		if(!EventNoel2019.isFinishEventNoel()){
			POS_NPC_IN_MAP[NPC_ONG_GIA_NOEL]=new short[]{0,19,26};
		}
		if(!EventTet.isFinishEventTet()){
			POS_NPC_IN_MAP[NPC_HA_TIEN_CO]=new short[]{0,16,28};
			POS_NPC_IN_MAP[NPC_SA_NGO_TINH]=new short[]{60,25,28};
		}
		if(EventNguuLangChucNu.isEventGioTo()){
			POS_NPC_IN_MAP[NPC_VUA_HUNG]=new short[]{0,16,28};
		}
		/*for(short i=2000;i<32000;i++){
			ID_PLAYER_BAN_HANG.add(i);
		}*/
	}
	public static synchronized short getIDPlayerBanHang(){
		ID_PLAYER_BAN_HANG=ID_PLAYER_BAN_HANG++;
		if(ID_PLAYER_BAN_HANG>32000){
			ID_PLAYER_BAN_HANG=2000;
		}
		int count=0;
		while(Map.ALL_CHAR_BAN_HANG.get(ID_PLAYER_BAN_HANG)!=null&&count<1000){
			ID_PLAYER_BAN_HANG++;
			if(ID_PLAYER_BAN_HANG>32000){
				ID_PLAYER_BAN_HANG=2000;
			}
			count++;
		}
		if(Map.ALL_CHAR_BAN_HANG.get(ID_PLAYER_BAN_HANG)!=null)
			return -1;
		
		return ID_PLAYER_BAN_HANG;
		/*if(ID_PLAYER_BAN_HANG.size()>0){
			return ID_PLAYER_BAN_HANG.remove(0);//
		}
		return -1;*/
	}
	public static synchronized void putIdPlayerBanHang(short id){
//		ID_PLAYER_BAN_HANG.add(id);
	}
	
	
	public static String NAME_NPC[]={"Vô Thường Tử","Đạt Ngộ Đại sư","Tâm Hảo","Lực Uy","Trình Ca","Ngôn Hy","Giang Lâm","Ma Lạc Tuyết","Phương Tang Du","Tô Miên","other","Vô Thiên Tử","Vô Toàn Tử","Không Tánh","Dư Y","Hồng Tố Tố","Phượng Lan Dạ","Nhan Phá Nguyệt","Bạch Mi","Tuyệt Trần Sư thái","Thạch Dung Chỉ","Trầm Nhược Băng","Trần Tử Gia","Long Tiêu Phong","Hóa Long","Giác Viễn","Giới Định Thượng nhân","Hối Minh","Ma Thiên Lãnh","Ma Tiêu Nại","Ma Chu Ngọc","Ma Dịch","Ma Chu Lão lão","Tâm Nguyên Thượng nhân","Thạch Hồng","Phong Tức","Tiểu Liên","Tiểu Hổ","Diêu Ngạn","Tiền Thiên Phú","Thủ Kho","Minh Nguyệt","Thu Thanh","Ngọc Ngự","other2","Đại Hùng","Lão ăn mày","Tiểu đội trưởng","Giang Mộc","Mật thám sứ giả","Thổ phỉ",
		"Thương Nhân Phương Bắc",//51 map tlv
		"Lâm Tùng","Trụ rồng","Khu","Bia ghi nhớ"
		,"Hằng Nga"// 56
		,"Phù Thủy"// 57
		,"Ông già noel" //58
		,"Cây Thông" // 59
		,"Tiểu Đội Trưởng"// 60
		,"Mộc Thiên Đỉnh"// 61
		,"Mộc Thiên Đỉnh"// 62
		,"Mộc Thiên Đỉnh"// 63
		,"Thủ kho"// 64
		,"Sinh"
		,"Thương"
		,"Đỗ"
		,"Cảnh"
		,"Tử"
		,"Kinh"
		,"Khai"
		,"Hữu"
		,"Dược Vương"
		,"Sứ giả đấu trường"
		,"Thủ khố"
		,"Thủ khố"
		,"Ngưu Lang"
		,"Mỵ Nương"// chuc nu or my nuong
		,"Thương Nhân Nam Dương"// map tlt
		,"Thương Nhân Tây Vực"// map mcc
		,"Thương Nhân Đông Doanh"// map hlb
		,"Long Môn Tiêu Sư"// map ha bach tung 7 ca nhan, 14 bang hoi
		,"Hỏa Sa Thạch"
		,"Thủy Sa Thạch"
		,"Mộc Sa Thạch"
		,"Kim Sa Thạch"
		,"Thổ Sa Thạch"
		,"Hà Tiên Cô"
		,"Ngộ Tịnh"
		,"Vua Hùng"
		};
	public static String DEFAULT_NPC_TALK[][]={
		{"Vô cực sinh thái cực...thái cực sinh lưỡng nghi.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//0
		{"Thiện tai...thiện tai...tội lỗi...tội lỗi.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//1
		{"Phòng bệnh hơn chữa bệnh, phải nhớ như thế.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//2
		{"Ở chỗ ta chỉ có trang bị tốt.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//3
		{"Đời là dòng sông...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//4
		{"Thanh niên phải rèn luyện thân thể, kiến thiết quốc gia.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//5
		{"Ai đi đò thì nhanh chân lên nha.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//6
		{"Người của Ma Chu Cốc thân pháp phải linh hoạt, phản ứng phải nhanh nhẹn.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//7
		{"Giang hồ dạo gót cùng tứ hải, thơ rượu tung hoành bước vãng lai...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//8
		{"Chân tình có thể cảm hóa lòng người.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//9
		{""},//10
		{"Cảnh giới cao nhất của người luyện kiếm là nhân kiếm hợp nhất.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//11
		{"Lấy tĩnh chế động, lấy nhu chế cương...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//12
		{"Tu tập cho đời bớt khổ đau.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//13
		{"Đời ta lấy kiếm làm chủ, phụng dưỡng trọn kiếp này.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//14
		{"Tâm bình thường là Đạo.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//15
		{"Ngộ tính võ học tốt là một lẽ, siêng năng luyện tập cũng quan trọng không kém.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//16
		{"Hỏi thế gian tình là gì ... ?","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//17
		{"Là thanh niên phải có chí khí, gặp chuyện bất bình phải biết ra tay tương trợ.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//18
		{"Thần sinh ý, ý sinh khí, khí sinh hình...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//19
		{"Xuân-Mai, Thu-Cúc vui huynh đệ, Lan-Hạ, Trúc-Đông thoả kiếp dài...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//20
		{"Hãy chăm chỉ luyện tập, sẽ được như ta hôm nay.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//21
		{"Kiếm pháp vô cực cần nội công làm gốc.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//22
		{"Hỏa Long đại phái tỏ hùng anh, trọng tình quý nghĩa kiếp tẩu hành.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//23
		{"Ai cũng nói ta bự con hết ...haha.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//24
		{"Trí tuệ bát nhã, giải thoát chúng sinh.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//25
		{"Con đường giải thoát - Thanh, Tĩnh, Tịch, Không.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//26
		{"Cửa Phật từ bi hóa nhiệm màu.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//27
		{"Đạo cao một thước, ma cao một trượng.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//28
		{"Mắt mù nhưng tâm không mù.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//29
		{"Nếu am hiểu có thể dụng độc cứu người.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//30
		{"Dĩ độc trị độc...ha ha ha...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//31
		{"Cũng đã đến lúc ta ẩn cư.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//32
		{"Người xuất gia phải lương thiện, khoan dung...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//33
		{"Đời này ta nguyện cống hiến hết mình cho Hỏa Long Bang.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//34
		{"Định mệnh đã cho ta gặp Thạch Hồng, thật cảm ơn ông trời.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//35
		{"Là lá la...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//36
		{"Có kẹo thì cho đệ một cục.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//37
		{"Bách hóa Diêu Ngạn cái gì cũng có.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//38
		{"Bôn tẩu giang hồ nếu gặp khó khăn về ngân lượng thì hãy đến tìm ta.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//39
		{"Bôn tẩu giang hồ có vật gì quý giá cần cất giữ thì gặp ta nhé.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//40
		{"Ta nhớ Thu Thanh huynh quá...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//41
		{"Chí làm trai dọc ngang ngang dọc.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//42
		{"Thức ăn quán ta là số dách.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//43
		{""},//44
		{"Thôi, lên rừng săn bắn kiếm cơm.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//45
		{"Ông đi qua...bà đi lại...","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//46
		{"Tuyết tan ta lại lên đường.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//47
		{"Cá nhiều quá...kì này trúng đậm.","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//48
		{"..."},//49
		{"Ngươi muốn làm thổ phỉ hay sao mà lại đến đây?."},//50
		{"Ngươi muốn mua gì nào"},//51
		{""},//52
		{"Trụ Rồng có thể dịch chuyển ngươi đến nơi khác. Ngươi muốn đi đâu?"},//53 tru rong
		{""},//54 bang khu
		{""},//55 bang xep hang
		{"Trung thu là tết Thiếu nhi. Chúng ta- game thủ, cũng đi rước đèn"},//56 hang nga
		{"Tối nay tớ sẽ làm con ma, khiến cho tất cả mọi người phải khiếp sợ, kể cả cậu"}, // halloween
		{"Hoho...Ta có quà cho các ngươi đây"}, // giang sinh
		{""},
		{"Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//60
		{"Hương tỏa nghi ngút...Chứng tỏ bang hội hưng thịnh.Lấn át quần hùng"},//61
		{"Hương tỏa nghi ngút...Chứng tỏ bang hội hưng thịnh.Lấn át quần hùng"},//62
		{"Hương tỏa nghi ngút...Chứng tỏ bang hội hưng thịnh.Lấn át quần hùng"},//63
		{"Bôn tẩu giang hồ có vật gì quý giá cần cất giữ thì gặp ta nhé.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},//64
		{""},
		{""},
		{""},
		{""},
		{""},
		{""},
		{""},
		{""},
		{"Luyện đan dược phải nói đến nguyện liệu và lò luyện phải đủ tốt."}, // tien dan bang hoi
		{"Đấu trường bang hội là nơi bang hội thử luyện khả năng với bang hội khác"},
		{""},
		{""},
		{"Cả năm trời bọn ta mới có hy vọng gặp được nhau.Không biết nàng còn nhớ điểm hẹn không..."},
		{"Cảm ơn ngươi đã dẫn ta về với cha ta."/*"Cuối cùng cũng có thể gặp lại Ngưu Lang. Trời không phụ lòng người <3"*/},
		{"Ngươi muốn mua gì nào"},//79
		{"Ngươi muốn mua gì nào"},//80
		{"Ngươi muốn mua gì nào"},//81
		{"Ngươi muốn mua gì nào"},//82
		{"Lưu thủy hành vân đàm bối diệp - Thanh phong minh nguyệt ức đàm hoa"},
		{"Nguyệt chiếu bích động song phượng thái - Phong lưu dương liễu ngẫu oanh minh"},
		{"Lục liễu di âm xuân trướng noãn-Yêu đào thổ diễm cẩn bôi hồng"},
		{"Tử đạo vô thành không độc lễ - Thân ân võng cực vọng hồi vân"},
		{"Nguyên thổ xuân thâm, tích linh âm đoạn vân thiên lý - Lâm sảo dạ tịch, hồng nhạn thanh ai nguyệt nhất luân"},
		{"Xuân an khang đức tài như ý,Niên thịnh vượng phúc thọ vô biên"},
		{"A di đà phật"},
		{"Con muốn gì ở ta nào?"},
	};
	public static String getNameNpc(int id){
		if(id<100)
			return NAME_NPC[id];
		return NAME_NPC_CHAR[id-100];
	}
	public static String getNpcTalk(int id){
		return DEFAULT_NPC_TALK[id][Map.r.nextInt(DEFAULT_NPC_TALK[id].length)];
	}
	public static String NAME_NPC_CHAR[]={"Tịnh Hải","Tô Lập","Phỉ Nhi","Đạo Pháp","Dạ Hoa"};
	public static String DEFAULT_NPC_CHAR_TALK[][]={
			{"Ta có thể làm gì cho ngươi","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},
			{"Ta có thể làm gì cho ngươi","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},
			{"Ta có thể làm gì cho ngươi","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},
			{"Ta có thể làm gì cho ngươi","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},
			{"Ta có thể làm gì cho ngươi","Hiện tại ta không có nhiệm vụ gì cho ngươi.","Nếu chăm chỉ luyện tập ngươi sẽ có thành quả tốt.","Luyện tập theo nhóm sẽ được điểm kinh nghiệm nhiều hơn."},
		};
	public static String DEFAULT_NPC_CHAR_TALK_LV_10[]={
			"Trúc Lâm Tự chỉ nhận môn sinh là nam giới.",
			"Hỏa Long Bang chỉ toàn môn sinh nam giới, e rằng không thích hợp cho nữ giới gia nhập.",
			"Thủy Liên Viện nà nơi tu hành dành riêng cho nữ giới, không thể nhận nam giới.",
			"Vô Cực Đạo từ xa xưa đã không nhận môn sinh nữ.",
			"Ma Chu Cốc không nhận nam giới làm môn sinh."
		};
	public static short POS_NPC_IN_MAP[][]={// id_map, x,y 
		{58,73,12},//0
		{56,41,38},//1
		{0,40,17},//2
		{0,26,10},//3
		{57,34,20},//4
		{5,6,37},//5
		{3,22,15},//6
		{37,55,9},//7
		{59,9,18},//8
		{57,58,29},//9
		{},//10
		{58,16,10},//11
		{58,71,36},//12
		{34,50,7},//13
		{35,39,33},//14
		{35,23,24},//15
		{36,36,14},//16
		{57,9,16},//17
		{0,27,31},//18
		{36,60,22},//19
		{59,69,14},//20
		{57,59,7},//21
		{58,5,19},//22
		{59,50,7},//23
		{38,43,30},//24
		{56,36,11},//25
		{34,7,15},//26
		{56,71,26},//27
		{60,40,40},//28
		{37,75,13},//29
		{60,10,7},//30
		{60,52,13},//31
		{37,10,24},//32
		{56,17,20},//33
		{38,37,7},//34
		{38,67,13},//35
		{5,34,34},//36
		{0,27,44},//37
		{5,43,44},//38
		{5,36,8},//39
		{0,33,17},//40
		{0,4,12},//41
		{5,20,18},//42
		{0,39,48},//43
		{},//44
		{5,29,26},//45
		{0,19,10},//46
		{32,17,16},//47
		{18,44,35},//48
		{86,36,29},//49
		{},//50
		{},//51
		{},//52
		{},//53
		{},//54
		{0,27,36},//55
		{/*0,16,28*/},//56
		{/*0,16,28*/},// 57
		{/*0,19,26*/},//58
		{/*0,18,23*/},//59
		{0,4,46},// tieu doi truong tai lang
		{/*27,20,24*/},//61 moc thien dinh
		{/*27,20,24*/},//62 moc thien dinh
		{/*27,20,24*/},//63 moc thien dinh
		{27,34,13},// thu kho bang 64
		{},
		{},
		{},
		{},
		{},
		{},
		{},
		{},
		{27,6,13},//ban vat pham bang
		{},
		{},
		{},
		{/*0,16,28*/},//77
		{},
		{},
		{},//80
		{},
		{},
		{30,47,11},//83
		{33,19,15},
		{80,35,18},
		{99,26,10},
		{94,41,13},//87
		{/*0,16,28*/},//88
		{/*60,25,28*/},//89
		{/*0,16,28*/}//90
	};
	public static void setPOS_NPC_IN_MAP_Event(){
		
	}
	public static String[] naptext ={Text.MENU_SOSERI,Text.MENU_MATHE};
	public static NpcInfo getNpcInMap(int mapID,int idMainquest){
		if(mapID==Map.ID_MAP_TU){
			NpcInfo npc=new NpcInfo();
			npc.stName=new String[1];
			npc.stButton=new String[1];
			npc.stTalk=new String[1];
			npc.x=new int[1];
			npc.y=new int[1];
			npc.xblock=new int[1];
			npc.yblock=new int[1];
			npc.wblock=new int[1];
			npc.hblock=new int[1];
			npc.typeFocus=new int[1];
			npc.idImage=new int[1];
			npc.idIconImage=new int[1];
			npc.idNpc=new int[1];
			for(int i=0;i<1;i++){
				npc.stName[i]=NAME_NPC[NPC_TIEN_THIEN_PHU];
				npc.stButton[i]=Text.NPC_GIAO_TIEP;
				npc.stTalk[i]=DEFAULT_NPC_TALK[NPC_TIEN_THIEN_PHU][Map.r.nextInt(DEFAULT_NPC_TALK[NPC_TIEN_THIEN_PHU].length)]/*Text.NPC_TRUONG_LANG_TALK*/;
				npc.x[i]=27*Map.size;
				npc.y[i]=21*Map.size;
				npc.xblock[i]=0;
				npc.yblock[i]=0;
				
				npc.typeFocus[i]=0;
				npc.idImage[i]=NPC_TIEN_THIEN_PHU;
				npc.idIconImage[i]=NPC_TIEN_THIEN_PHU;
				npc.wblock[i]=0;
				npc.hblock[i]=0;
				npc.idNpc[i]=NPC_TIEN_THIEN_PHU;
			}
			return npc;
		} else if(mapID==MapMineral.ID_MAP_CHO_CT2){
			NpcInfo npc=new NpcInfo();
			npc.stName=new String[1];
			npc.stButton=new String[1];
			npc.stTalk=new String[1];
			npc.x=new int[1];
			npc.y=new int[1];
			npc.xblock=new int[1];
			npc.yblock=new int[1];
			npc.wblock=new int[1];
			npc.hblock=new int[1];
			npc.typeFocus=new int[1];
			npc.idImage=new int[1];
			npc.idIconImage=new int[1];
			npc.idNpc=new int[1];
			for(int i=0;i<1;i++){
				npc.stName[i]=NAME_NPC[NPC_CHIEN_TRUONG];
				npc.stButton[i]=Text.SELL;
				npc.stTalk[i]=DEFAULT_NPC_TALK[NPC_CHIEN_TRUONG][Map.r.nextInt(DEFAULT_NPC_TALK[NPC_CHIEN_TRUONG].length)]/*Text.NPC_TRUONG_LANG_TALK*/;
				npc.x[i]=36*Map.size;
				npc.y[i]=29*Map.size;
				npc.xblock[i]=0;
				npc.yblock[i]=0;
				npc.typeFocus[i]=0;
				npc.idImage[i]=NPC_CHIEN_TRUONG;
				npc.idIconImage[i]=NPC_CHIEN_TRUONG;
				npc.wblock[i]=0;
				npc.hblock[i]=0;
				npc.idNpc[i]=NPC_CHIEN_TRUONG;
			}
			return npc;
		}
		Vector<Integer>index=new Vector<Integer>();
		for(int i=0;i<POS_NPC_IN_MAP.length;i++){
			if(POS_NPC_IN_MAP[i].length>0){
				if(POS_NPC_IN_MAP[i][0]==mapID){
					if(i==37&&idMainquest<7){
					}else{
						index.add(i);
					}
				}
			}
		}
		if(index.size()>0){
			NpcInfo npc=new NpcInfo();
			npc.stName=new String[index.size()];
			npc.stButton=new String[index.size()];
			npc.stTalk=new String[index.size()];
			npc.x=new int[index.size()];
			npc.y=new int[index.size()];
			npc.xblock=new int[index.size()];
			npc.yblock=new int[index.size()];
			npc.wblock=new int[index.size()];
			npc.hblock=new int[index.size()];
			npc.typeFocus=new int[index.size()];
			npc.idImage=new int[index.size()];
			npc.idIconImage=new int[index.size()];
			npc.idNpc=new int[index.size()];
			for(int i=0;i<index.size();i++){
				npc.stName[i]=NAME_NPC[index.get(i)];
				npc.stButton[i]=Text.NPC_GIAO_TIEP;
				npc.stTalk[i]=DEFAULT_NPC_TALK[index.get(i)][Map.r.nextInt(DEFAULT_NPC_TALK[index.get(i)].length)]/*Text.NPC_TRUONG_LANG_TALK*/;
				npc.x[i]=POS_NPC_IN_MAP[index.get(i)][1]*Map.size;
				npc.y[i]=POS_NPC_IN_MAP[index.get(i)][2]*Map.size;
				npc.xblock[i]=0;
				npc.yblock[i]=0;
				
				npc.typeFocus[i]=0;
				npc.idImage[i]=index.get(i);
				npc.idIconImage[i]=index.get(i);
				npc.wblock[i]=0;
				npc.hblock[i]=0;
				npc.idNpc[i]=index.get(i);
			}
			return npc;
		}
		return null;
	}


	public void Sell_giap(short typeNPC, Session s)
	{
		Message m = new Message(CMD_SERVER.NPC_INFO);
		try {
//			m.dos.writeShort(typeNPC);
			m.dos.writeUTF("Ban Giap");
			m.dos.writeUTF("Hành Trang");
			m.dos.writeShort(Map.All_ITEM_ARMOR_SELL.size());
			for (ItemTemplate item: Map.All_ITEM_ARMOR_SELL.values()) {
				m.dos.writeShort(item.idTemplate);
				m.dos.writeShort(item.idIcon);
				m.dos.writeUTF(item.name);
				m.dos.writeByte(0);
				m.dos.writeInt(item.priceShop);// gia ban
				m.dos.writeByte(item.options.size());
				for(int i=0;i<item.options.size();i++)
				{
					m.dos.writeByte(item.options.get(i).getIDname());
					m.dos.writeByte(item.options.get(i).getIdColor());
					m.dos.writeInt(item.options.get(i).getValue());
					m.dos.writeInt(item.options.get(i).getValue2());
				}
			}
			s.sendMessage(m);
			m.cleanup();
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public static String sell_default="Ngươi muốn mua gì?";
	public static String INFO_XAC_THUC="Để bảo vệ tài khoản chơi game ngươi cần Xác Thực. Khi quên mật khẩu hoặc xảy ra tranh chấp tài khoản, có thể dùng Email hoặc Số Điện Thoại để lấy lại. Ngươi có muốn tiếp tục Xác Thực tài khoản ?";
	public static String cat_toc="Ngươi muốn cắt loại tóc nào?";
	@Override
	public void process(Session session, Message message) {
		try {
			Message m = new Message(CMD_SERVER.NPC_INFO);
			short npcType = message.dis.readShort();//message.dis.readByte();
			Char p = CharManager.instance.getByUserID(session.userID);
			Message msg=null;
			Clan cl=null;
			String menu[]={""};
			if(p!=null)
				p.sendInfoQuest();
			/*if(p.isAdmin){
				System.out.println("request npc: "+npcType);
			}*/
//			System.out.println("REQUEST NPC: "+npcType);
			if(npcType>=2000&&npcType<=32000){
				CharSell c=Map.ALL_CHAR_BAN_HANG.get(npcType);
				if(c!=null){
					Char pSell=CharManager.instance.getCharByCharDbID(c.charDbid);
					if(pSell!=null){
						Vector<Item>it=pSell.getAllItemCharSell(); 
						p.sendMessage(MessageCreator.createMsgNpcShop(npcType, pSell.getName(), new Vector[]{it}, false, Actor.CAT_NPC, false,p.getSession().isVersion280()));
					}else{// ko con ban 
						
					}
				}else {// huy char ban hang cho nay
				}
				return;
			}
			switch (npcType) {
			case NPC_TAM_NGUYEN_THUONG_NHAN:
				if(EventTet.isEventTet()){
					menu = new String[]{"Thỉnh kinh"};
					msg = MessageCreator.createMsgMenu(menu,NPC_TAM_NGUYEN_THUONG_NHAN, 0,"Các con trên đường vất vả rồi ! Hãy mau nghĩ ngơi tại đây thôi nào",NPC_TAM_NGUYEN_THUONG_NHAN,new short[menu.length],0);
					p.sendMessage(msg);
				}else{
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_SA_NGO_TINH:
				if(EventTet.isEventTet()&&p.mapID == 60 && Map.getDistanceActor(p.x,p.y, 25*Map.size, 28*Map.size)<80){
					if(!p.isWearingThoiTrangNgoKhong()){
						p.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
						return;
					}
					menu = new String[]{"Giải cứu sư phụ"};
					msg = MessageCreator.createMsgMenu(menu,NPC_SA_NGO_TINH, 0,"Trong lúc sư huynh đi xin cơm chay, sư phụ đã bị bắt mất. Sư huynh mau chóng giải cứu sư phụ",NPC_SA_NGO_TINH,new short[menu.length],0);
					p.sendMessage(msg);
				}else{
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_HA_TIEN_CO:
				if(!EventTet.isFinishEventTet()){
//					menu = new String[]{"Đổi Kim Cang Y","Thời trang","Vật phẩm","Báu vật","Nguyên liệu","Điểm kinh nghiệm"};
					menu = new String[]{"Đổi Kim Cang Y","1000 Điểm Công Đức","200 Điểm Công Đức","3000 Điểm Công Đức","10 Điểm Công Đức","Điểm kinh nghiệm"};
					msg = MessageCreator.createMsgMenu(menu,NPC_HA_TIEN_CO, 0,"Xuân an khang đức tài như ý,Niên thịnh vượng phúc thọ vô biên. Hiện người có "+p.diemCongDuc+" điểm công đức",NPC_HA_TIEN_CO,new short[menu.length],0);
					p.sendMessage(msg);
				}else{
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_TAM_HAO:
				menu = new String[]{Text.GIAN_HANG};
				if(p.hangHalloween>-1){
					menu = new String[]{Text.GIAN_HANG,"Nhận quà top"};
//					menu = new String[]{"Nhận quà top"};
				}
//				msg = MessageCreator.createMsgMenu(menu,NPC_TAM_HAO, 0,"Gian hàng Black friday sẽ mở bán từ 19h-20h các ngày 26/11, 27/11, 28/11, 29/11",NPC_TAM_HAO,new short[menu.length],0);
				msg = MessageCreator.createMsgMenu(menu,NPC_TAM_HAO, 0,"Hãy chọn cho mình vật phẩm ưng ý nhất nhé.",NPC_TAM_HAO,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_HOA_SA_THACH:
				if(!TranhDoatLanhTho.isTestTranhDoatLanhTho())
					if(p.getClan()!=null)
						if(p.chucvu_clan == Clan.BANG_CHU && p.getClan().isChiemMap4x()){
							menu = new String[]{"Hấp thụ tinh hoa"};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Trên bia khắc Lãnh địa thuộc về bang "+p.getClan().clan_name,npcType,new short[menu.length],0);
							p.sendMessage(msg);
							return;
						}
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_THUY_SA_THACH:
				if(!TranhDoatLanhTho.isTestTranhDoatLanhTho())
					if(p.getClan()!=null)
						if(p.chucvu_clan == Clan.BANG_CHU && p.getClan().isChiemMap5x()){
							menu = new String[]{"Hấp thụ tinh hoa"};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Trên bia khắc Lãnh địa thuộc về bang "+p.getClan().clan_name,npcType,new short[menu.length],0);
							p.sendMessage(msg);
							return;
						}
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_MOC_SA_THACH:
				if(!TranhDoatLanhTho.isTestTranhDoatLanhTho())
					if(p.getClan()!=null)
						if(p.chucvu_clan == Clan.BANG_CHU && p.getClan().isChiemMap6x()){
							menu = new String[]{"Hấp thụ tinh hoa"};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Trên bia khắc Lãnh địa thuộc về bang "+p.getClan().clan_name,npcType,new short[menu.length],0);
							p.sendMessage(msg);
							return;
						}
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_KIM_SA_THACH:
				if(!TranhDoatLanhTho.isTestTranhDoatLanhTho())
					if(p.getClan()!=null)
						if(p.chucvu_clan == Clan.BANG_CHU && p.getClan().isChiemMap7x()){
							menu = new String[]{"Hấp thụ tinh hoa"};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Trên bia khắc Lãnh địa thuộc về bang "+p.getClan().clan_name,npcType,new short[menu.length],0);
							p.sendMessage(msg);
							return;
						}
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_THO_SA_THACH:
				if(!TranhDoatLanhTho.isTestTranhDoatLanhTho())
					if(p.getClan()!=null)
						if(p.chucvu_clan == Clan.BANG_CHU && p.getClan().isChiemMap8x()){
							menu = new String[]{"Hấp thụ tinh hoa"};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Trên bia khắc Lãnh địa thuộc về bang "+p.getClan().clan_name,npcType,new short[menu.length],0);
							p.sendMessage(msg);
							return;
						}
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_DAI_HUNG:
				int diemtichluy = 0;
				CharCongThanh ch = TranhDoatLanhTho.hCongThanh.get(p.charDBID);
				if(ch!=null)
					diemtichluy = ch.point;
				menu = new String[]{"Truyền tống lãnh thổ","Nhận thưởng","Ghép bản đồ","Vào Chân Núi"};
				if(Char.getDayOpen(0).compareTo("2019-12-30") < 0){
					menu = new String[]{"Truyền tống lãnh thổ","Nhận thưởng","Ghép bản đồ","Vào Chân Núi","May Mắn Kỳ Lân"};
				}
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.DAI_HUNG_TEXT.replace("#", ""+diemtichluy),npcType,new short[menu.length],0);
				p.sendMessage(msg);
//				if(TranhDoatLanhTho.isTimeTranhDoatLanhTho()){
//					int diemtichluy = 0;
//					CharCongThanh ch = TranhDoatLanhTho.hCongThanh.get(p.charDBID);
//					if(ch!=null)
//						diemtichluy = ch.point;
//					menu = new String[]{"Truyền tống lãnh thổ","Nhận thưởng"};
//					msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.DAI_HUNG_TEXT.replace("#", ""+diemtichluy),npcType,new short[menu.length],0);
//					p.sendMessage(msg);
//				}else{
//					p.sendMessage(MessageCreator.createMsgChat(npcType,"Hoạt động diễn ra từ 18-19h thứ 2,4,6",Actor.CAT_NPC));
//				}
				break;
			case NPC_AN_TROM:
				menu = new String[]{Text.CUOP_TIEU,Text.MUA_LUOT_CUOP+"(2l)",Text.HUY_CUOP_TIEU};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Để cướp tiêu ngươi phải tốn 500 điểm hoạt động và phải có võ nghệ cao cường. Số lượt cướp tiêu còn trong ngày : "+p.totalCuopTieu,npcType,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_THUONG_NHAN_THAN_BI_CA_NHAN_GAN:
			case NPC_THUONG_NHAN_THAN_BI_CA_NHAN_XA:
				if(p.map.mapId==Map.ID_MAP_THUONG_HOI){
					menu = new String[]{Text.TRA_TIEU};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi đã mang hàng của ta đến chưa?.",npcType,new short[menu.length],0);
				}else{
					menu = new String[]{Text.NHAN_TIEU,Text.BAO_HIEM};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi muốn làm gì nào?. Số lần vận tiêu còn lại trong ngày là: "+p.totalVanTieu,npcType,new short[menu.length],0);
				}
				p.sendMessage(msg);
				break;
			case NPC_THUONG_NHAN_THAN_BI_BANG_GAN:
			case NPC_THUONG_NHAN_THAN_BI_BANG_XA:
				cl=p.getClan();
				if(cl!=null){
					if(p.map.mapId==Map.ID_MAP_THUONG_HOI){
						menu = new String[]{Text.TRA_TIEU,Text.NHAN_THUONG_TAN_TRUNG};
						msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi đã mang hàng của ta đến chưa?.",npcType,new short[menu.length],0);
					}else{
						menu = new String[]{Text.TIEU_THUONG,Text.TIEU_TRUNG_CAP,Text.TIEU_CAO_CAP};
						msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi muốn nhận loại tiêu nào. Bang hội của ngươi còn "+cl.totalVanTieu+" lượt vận tiêu trong ngày.",npcType,new short[menu.length],0);
					}
					p.sendMessage(msg);
				}
				break;
			case NPC_LONG_MON_DICH_TRAM:// 
				break;
			case NPC_CHUC_NU:
				if(p.timChucNu){
					menu = new String[]{"Đưa về làng"};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Trên đường đi chẳng may gặp bão ta rơi xuống đây.Ngươi có thể đưa giúp ta về làng",npcType,new short[menu.length],0);
					p.sendMessage(msg);
				}else{
					p.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(RequestNPCInfoHandler.DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_NGUU_LANG:
				menu = new String[]{"Tìm Chức Nữ","Đổi quà"};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Cả năm trời mới có cơ hội gặp nhau, vậy mà đến giờ vẫn không thấy nàng đâu :'(",npcType,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_VUA_HUNG:
				menu = new String[]{"Tìm Mỵ Nương"/*,"Đổi quà"*/};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi có thể đi tìm con gái về cho ta không ?",npcType,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_DIEU_NGAN:
				p.sendMessage(MessageCreator.createMsgNpcShop(NPC_DIEU_NGAN, "Cửa hàng lượng khóa", new Vector[]{Map.getAllItemNpcByID(p, NPC_DIEU_NGAN)}, false, Actor.CAT_NPC,false,session.isVersion280()));
				break;
			case NPC_ARENA_1:
			case NPC_ARENA_2:
				menu = new String[]{"Nộp nguyên liệu","Nâng cấp nhà"};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ta có thể giúp người làm gì",npcType,new short[menu.length],0);
				p.sendMessage(msg);		
				break;
			case NPC_DAU_TRUONG_BANG:
				menu = new String[]{"Đăng ký bang hội chiến","Truyền tống đấu trường"};
				Clan cl1 = p.getClan();
				String info ="";
				if(cl1.vCharThamChien.size() > 0){
					info = "Thành viên tham chiến: ";
					for(int i =0;i<cl1.vCharThamChien.size();i++){
						CharInfo c = TopInfo.ALL_CHAR.get(cl1.vCharThamChien.get(i));
						info+= c.name+"-";
					}
				}else info = "Bang hội vẫn chưa chọn thành viên tham chiến";
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,info,npcType,new short[menu.length],0);
				p.sendMessage(msg);				
				break;
			case NPC_DUOC_VUONG:
				menu = new String[]{Text.BUY_SELL,"Kỹ năng"};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ta có thể giúp người làm gì",npcType,new short[menu.length],0);
				p.sendMessage(msg);	
//				if(!Map.onoffbanghoi){
//					p.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
//					return;
//				}
//				p.sendMessage(MessageCreator.createMsgNpcShop(NPC_DUOC_VUONG, "Cửa hàng đan dược", new Vector[]{Map.getAllItemNpcByID(p, NPC_DUOC_VUONG)}, false, Actor.CAT_NPC,false));
				break;
			/*case RequestNPCInfoHandler.NPC_GATE_CANH:
			case RequestNPCInfoHandler.NPC_GATE_DO:
			case RequestNPCInfoHandler.NPC_GATE_HUU:
			case RequestNPCInfoHandler.NPC_GATE_KHAI:
			case RequestNPCInfoHandler.NPC_GATE_KINH:
			case RequestNPCInfoHandler.NPC_GATE_SINH:
			case RequestNPCInfoHandler.NPC_GATE_THUONG:
			case RequestNPCInfoHandler.NPC_GATE_TU:*/
			case RequestNPCInfoHandler.NPC_GATE_TEMP0:
			case RequestNPCInfoHandler.NPC_GATE_TEMP1:
			case RequestNPCInfoHandler.NPC_GATE_TEMP2:
			case RequestNPCInfoHandler.NPC_GATE_TEMP3:
			case RequestNPCInfoHandler.NPC_GATE_TEMP4:
			case RequestNPCInfoHandler.NPC_GATE_TEMP5:
			case RequestNPCInfoHandler.NPC_GATE_TEMP6:
			case RequestNPCInfoHandler.NPC_GATE_TEMP7:
				if(p.getClan()!=null){
					RegionHangDongBang rg=(RegionHangDongBang)p.map.getRegion(p.idClan);
					if(rg.isHangDongTang3()){
						int index=0;
						for(int i=0;i<rg.randomIdNpcTemp.length;i++){
							if(rg.randomIdNpcTemp[i]==npcType){
								index=i;
								break;
							}
						}
						if(rg.isGateOpen&&!rg.isSelectGate[rg.randomIdNpc[index]-65]){
							menu = new String[]{Text.OPEN};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0,"",npcType,new short[menu.length],0);
							p.sendMessage(msg);
						}else if(!rg.isGateOpen){
							p.sendMessage(MessageCreator.createMsgActorDie(npcType, Actor.CAT_NPC));
						}
					}
				}
				return;
			case NPC_MOC_THIEN_DINH_1:
			case NPC_MOC_THIEN_DINH_2:
			case NPC_MOC_THIEN_DINH_3:
				if(!Map.onoffbanghoi){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng đang bảo trì"));
					return;
				}
				if(p.getClan() == null){
					p.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
					return;
				}
				if(p.chucvu_clan == Clan.BANG_CHU){
					menu = new String[]{Text.UPGRADE_MOC_THIEN_DINH,Text.UPGRADE_PHAP_BAO,Text.TITLE_GIAM_DINH_PB};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.MOC_THIEN_DINH_TEXT,npcType,new short[menu.length],0);
					p.sendMessage(msg);
				}
				else{
					p.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_TIEU_DOI_TRUONG_LANG:
				menu = new String[]{/*Text.DANG_KY,*/Text.DOI_QUA,Text.SINH_TU_CHIEN,Text.BUY_SELL};
				CharDauTruongTuDo c=CharDauTruongTuDo.ALL_CHAR_DAU_TRUONG.get(p.charDBID);
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.INFO_NPC_TIEU_DOI_TRUONG_LANG+" "+(c!=null?Text.INFO_NPC_TIEU_DOI_TRUONG_LANG_DIEM+""+c.point:""),npcType,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_MA_CHU_NGOC:
			case NPC_THAC_DUNG_CHI:
			case NPC_GIAC_VIEN:
			case NPC_HONG_TO_TO:
			case NPC_TO_MIEN:
				if(!Map.onpp){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng đang phát triển"));
					return;
				}
				menu = new String[]{Text.CREATE_PHI_PHONG,Text.UPGRADE_PHI_PHONG,"Tháo phi phong",Text.BUY_SELL,Text.CAI_TAO};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.INFO_NPC_PHI_PHONG,npcType,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_MA_CHU_LAO_LAO:
			case NPC_PHUONG_TANG_DU:
			case NPC_HOI_MINH:
			case NPC_NHAN_PHA_NGUYET:
			case NPC_TRAN_TU_GIA:
				menu = new String[]{Text.createAN,Text.upgradeManhAn,Text.takeoff_AN,Text.BUY_SELL};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.INFO_NPC_AN,npcType,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			
			case NPC_DAT_NGO_DAI_SU:
			case NPC_VO_THUONG_TU:
			case NPC_TUYET_TRAN_SU_THAI:
			case NPC_MA_THIEN_LANH:
			case NPC_LONG_TIEU_PHONG:
				int pointloidai=0;
				if(p.nhomThidau>-1){
					CharThiDau charthidau=Map.ALL_CHAR_LOI_DAI.get(p.nhomThidau).get(p.charDBID);
					pointloidai=charthidau.point;
				}
				menu=new String[]{Text.LOI_DAI,Text.KHU_VUC_CHO,Text.NGU_HANH_SON,Text.DOI_QUA/*,Text.DAI_HOI_VO_LAM*/,Text.NHAN_QUA};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi thật sự muốn tham gia ?. Đạt đến cấp 30 ngươi sẽ có thể đi Ngũ Hành Sơn tập luyện. Ngươi còn "+p.nJoinNguHanhSon+" lượt đi Ngũ Hành Sơn. Mỗi lượt đi ngươi sẽ cần "+Char.getPriceRegNguHanhSon()+" lượng. Điểm Lôi Đài của ngươi là: "+pointloidai,npcType,new short[menu.length],0);
				p.sendMessage(msg);
				return;
			case NPC_TIEN_THIEN_PHU:
				
//				menu=new String[]{Text.NAP_TIEN,Text.NHAN_QUA,Text.NHAN_QUA+"(7n)",Text.NHAN_QUA+"(BC)",Text.NHAN_QUA+"(PB)",Text.NHAN_QUA+"(TL)",Text.NHAN_QUA+"(35)",Text.NHAN_QUA+"(55)",Text.NHAN_QUA+"(75)",Text.MA_QUA_TANG,Text.KIM_CUONG,Text.NAP_SMS};
				menu=new String[]{Text.NAP_TIEN,Text.NHAN_QUA,Text.MA_QUA_TANG,Text.KIM_CUONG,Text.NAP_SMS,"Tặng lượng","Vòng xoay may mắn","Vòng xoay may mắn vip","Code offline"};
				if(session.isIphoneStore()||session.isIphone()){
//					menu=new String[]{Text.FORUM,Text.NHAN_QUA,Text.NHAN_QUA+"(7n)",Text.NHAN_QUA+"(BC)",Text.NHAN_QUA+"(PB)",Text.NHAN_QUA+"(TL)",Text.NHAN_QUA+"(35)",Text.NHAN_QUA+"(55)",Text.NHAN_QUA+"(75)"};
					menu=new String[]{Text.FORUM,Text.NHAN_QUA,"Tặng lượng","Vòng xoay may mắn","Vòng xoay may mắn vip"};
				}
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Ngươi đang gặp khó khăn về ngân lượng ?. Ngươi đang có "+p.vetangluong+" vé tặng lượng. 1 vé có thể tặng được 10 lượng.",NPC_TIEN_THIEN_PHU,new short[menu.length],0);
				p.sendMessage(msg);
				break;
			case NPC_TOP:
				/*if(p.isAdmin){
					menu=new String[]{"Top Danh Vọng","Top Cao Thủ","Top Xu","Top Lượng","Top Lôi Đài","Xem Lôi Đài","Cừu sát","Hướng dẫn"};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Bia đá ghi nhớ. Ghi lại công trạng của chư vị anh hùng trong thiên hạ. Các hướng dẫn cần biết khi hành tẩu giang hồ.",NPC_TOP,new short[menu.length],0);
					p.sendMessage(msg);
				}else{*/
					menu=new String[]{"Top Lôi Đài","Xem Lôi Đài","Cừu sát","Top",Text.HELP};
					
					if(p.infoReceiveGiftTopHoatDong[1]>-1){
						menu=new String[]{"Top Lôi Đài","Xem Lôi Đài","Cừu sát","Top",Text.HELP,Text.QUA_HOAT_DONG};
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Bia đá ghi nhớ. Ghi lại công trạng của chư vị anh hùng trong thiên hạ. Các hướng dẫn cần biết khi hành tẩu giang hồ.",NPC_TOP,new short[menu.length],0);
					p.sendMessage(msg);
//				}
				return;
			case NPC_THU_KHO_BANG:
				if(!Map.onoffbanghoi){
					p.sendMessage(MessageCreator.createServerNotifyWhite("Chức năng đang bảo trì"));
					return;
				}
				cl=p.getClan();
				if(cl!=null){
					p.sendMessage(MessageCreator.createMsgNpcShop(NPC_THU_KHO_BANG, Text.RUONG_DO, new Vector[]{cl.getAllItemBag()}, false, Actor.CAT_NPC,false,session.isVersion280()));
				}
				return;
			case NPC_THU_KHO:
//				p.sendMessage(MessageCreator.createServerAlertMessage("lay do ra khoi ruong", ""));
				if(!p.map.isMapLang())
					return;
//				if(p.total_bag<40){
					menu = new String[]{Text.RUONG_DO,Text.MO_RONG_RUONG,Text.DAT_MKR,Text.DOI_MKR,Text.XOA_MKR};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)],NPC_THU_KHO,new short[menu.length],0);
					p.sendMessage(msg);
//				}else
//					p.sendMessage(MessageCreator.createMsgNpcShop(NPC_THU_KHO, Text.RUONG_DO, new Vector[]{p.getAllItemBag()}, false, Actor.CAT_NPC,false));
				return;
			case NPC_MA_LAC_TUYET:// ma chu
				if(p!=null&&p.classID==4&&p.nhapmon){
					menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.QUA_THACH_DAU};
					/*CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(cinfo.idRank==0&&cinfo.pointLeoRank>300){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_TOP_300};
					}else if(cinfo.idRank==1&&cinfo.pointLeoRank>100){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_VUOT_100};
					}*/
//					menu = new String[]{Text.CAT_TOC};
					String text = "Ngươi hiện tại chưa tham gia thách đấu";
					CharInfo ch1 = TopInfo.ALL_CHAR.get(p.charDBID);
					if(ch1!=null){
						if(ch1.pointLeoRank>-1)
							text = Text.DIEM_THACH_DAU.replace("#",ch1.pointLeoRank+"").replace("@",ch1.pointReceiveGiftLeoRank+"");
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,text,NPC_MA_LAC_TUYET,new short[menu.length],0);
					p.sendMessage(msg);
				}else
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				return;
			
			case NPC_DU_Y:// vo cuc dao
				if(p!=null&&p.classID==3&&p.nhapmon){
					menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.QUA_THACH_DAU};
					/*CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(cinfo.idRank==0&&cinfo.pointLeoRank>300){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_TOP_300};
					}else if(cinfo.idRank==1&&cinfo.pointLeoRank>100){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_VUOT_100};
					}*/
//					menu = new String[]{Text.CAT_TOC};
					String text = "Ngươi hiện tại chưa tham gia thách đấu";
					CharInfo ch1 = TopInfo.ALL_CHAR.get(p.charDBID);
					if(ch1!=null){
						if(ch1.pointLeoRank>-1)
							text = Text.DIEM_THACH_DAU.replace("#",ch1.pointLeoRank+"").replace("@",ch1.pointReceiveGiftLeoRank+"");
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,text,NPC_DU_Y,new short[menu.length],0);
					p.sendMessage(msg);
				}else
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				return;
			case NPC_TRAM_NHUOC_BANG:// thuy lien
				if(p!=null&&p.classID==2&&p.nhapmon){
					menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.QUA_THACH_DAU};
					/*CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(cinfo.idRank==0&&cinfo.pointLeoRank>300){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_TOP_300};
					}else if(cinfo.idRank==1&&cinfo.pointLeoRank>100){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_VUOT_100};
					}*/
//					menu = new String[]{Text.CAT_TOC};
					String text = "Ngươi hiện tại chưa tham gia thách đấu";
					CharInfo ch1 = TopInfo.ALL_CHAR.get(p.charDBID);
					if(ch1!=null){
						if(ch1.pointLeoRank>-1)
							text = Text.DIEM_THACH_DAU.replace("#",ch1.pointLeoRank+"").replace("@",ch1.pointReceiveGiftLeoRank+"");
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,text,NPC_TRAM_NHUOC_BANG,new short[menu.length],0);
					p.sendMessage(msg);
				}else
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				return;
			case NPC_GIOI_TINH_THUONG_NHAN:// thieu lam
				if(p!=null&&p.classID==0&&p.nhapmon){
					menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.QUA_THACH_DAU};
					/*CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(cinfo.idRank==0&&cinfo.pointLeoRank>300){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_TOP_300};
					}else if(cinfo.idRank==1&&cinfo.pointLeoRank>100){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_VUOT_100};
					}*/
//					menu = new String[]{Text.CAT_TOC};
					String text = "Ngươi hiện tại chưa tham gia thách đấu";
					CharInfo ch1 = TopInfo.ALL_CHAR.get(p.charDBID);
					if(ch1!=null){
						if(ch1.pointLeoRank>-1)
							text = Text.DIEM_THACH_DAU.replace("#",ch1.pointLeoRank+"").replace("@",ch1.pointReceiveGiftLeoRank+"");
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,text,NPC_GIOI_TINH_THUONG_NHAN,new short[menu.length],0);
					p.sendMessage(msg);
					
				}else
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				return;
			case NPC_THACH_HONG:// cai bang
				if(p!=null&&p.classID==1&&p.nhapmon){
					menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.QUA_THACH_DAU};
					/*CharInfo cinfo=TopInfo.ALL_CHAR.get(p.charDBID);
					if(cinfo.idRank==0&&cinfo.pointLeoRank>300){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_TOP_300};
					}else if(cinfo.idRank==1&&cinfo.pointLeoRank>100){
						menu = new String[]{Text.CAT_TOC,Text.TOP_PK_MON_PHAI,Text.THACH_DAU_MON_PHAI,Text.THACH_DAU_VUOT_100};
					}*/
//					menu = new String[]{Text.CAT_TOC};
					String text = "Ngươi hiện tại chưa tham gia thách đấu";
					CharInfo ch1 = TopInfo.ALL_CHAR.get(p.charDBID);
					if(ch1!=null){
						if(ch1.pointLeoRank>-1)
							text = Text.DIEM_THACH_DAU.replace("#",ch1.pointLeoRank+"").replace("@",ch1.pointReceiveGiftLeoRank+"");
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,text/*cat_toc*/,NPC_THACH_HONG,new short[menu.length],0);
					p.sendMessage(msg);
				}else
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				return;
			case NPC_NGOC_NGU:
				if(Map.getAllItemNpcByID(p,NPC_NGOC_NGU).size()>0){
					menu = new String[]{Text.BUY_SELL/*, Text.HUONG_DAN,Text.KHU*/};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0,sell_default,NPC_NGOC_NGU,new short[menu.length],0);
					p.sendMessage(msg);
					return;
				}
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_MINH_NGUYET:
//				if(Map.getAllItemNpcByID(p, NPC_MINH_NGUYET).size()>0){
				if(!p.isAnThoiTrang){
					menu = new String[]{Text.BUY_SELL,Text.SHOP_THOI_TRANG,Text.AN_THOI_TRANG,Text.DO_DA_BAN};
				}else {
//					if(p.lvDetail.lv < 60)
						menu = new String[]{Text.BUY_SELL,Text.SHOP_THOI_TRANG,Text.HIEN_THOI_TRANG,Text.DO_DA_BAN};
				}
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,sell_default,NPC_MINH_NGUYET,new short[menu.length],0);
				p.sendMessage(msg);
				return;
//				}
//				session.sendMessage(MessageCreator.createMsgChat(npcType,DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
//				break;
			case NPC_TRU_BIEN:
				// hien danh sach cac map co the den cho nay
				if(p!=null){
					Vector<String>mapto=Map.getMapTruRong(p.mapID);
					if(mapto.size()>0){
						p.sendMessage(MessageCreator.createMsgMenu(mapto, npcType, 0,DEFAULT_NPC_TALK[NPC_TRU_BIEN][0],-1,new short[mapto.size()],0));
					}
				}
				return;
			case NPC_KHU0:
			case NPC_KHU1:
			case NPC_KHU2:
			case NPC_KHU3:
			case NPC_KHU4:
				if(p!=null){
					p.sendMessage(MessageCreator.createMsgListArea(p.map));
				}
				return;
			case NPC_BACH_MI:
				if(p.userID>=1000000000){
					p.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.CONFIRM_ACOUNT}, NPC_BACH_MI, 0,  INFO_XAC_THUC/*Text.CONFIRM_ACOUNT*/,NPC_BACH_MI,new short[]{0},0));
					return;
				}else {
//					if(p.charname.equals("lamkxkx1"))
//					System.out.println("nhan uy thac free: "+p.receiveUyThacLenhFree);
					if(p.total_invent<80){
						if(p.receiveUyThacLenhFree==0||p.receiveUyThacLenhFree==1&&p.lvDetail.lv<40/*&&TeamServer.isServerKimLong()*/)
							p.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.MO_RONG_HANH_TRANG,Text.NHAN_UY_THAC_LENH}, NPC_BACH_MI, 1,  Text.INFO_CHANGE_HAIR/*Text.CONFIRM_ACOUNT*/,NPC_BACH_MI,new short[]{0,0},0));
						else
							p.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.MO_RONG_HANH_TRANG}, NPC_BACH_MI, 1,  Text.INFO_CHANGE_HAIR/*Text.CONFIRM_ACOUNT*/,NPC_BACH_MI,new short[]{0,0},0));
						
					}else if(p.receiveUyThacLenhFree==0||p.receiveUyThacLenhFree==1&&p.lvDetail.lv<40/*&&TeamServer.isServerKimLong()*/){
						p.sendMessage(MessageCreator.createMsgMenu(new String[]{/*Text.CHANGE_HAIR,*/Text.NHAN_UY_THAC_LENH}, NPC_BACH_MI, 2,  Text.INFO_CHANGE_HAIR/*Text.CONFIRM_ACOUNT*/,NPC_BACH_MI,new short[]{0,0},0));
					}else if(p.timeUyThac>0&&p.typeUyThac>0/*&&TeamServer.isServerKimLong()*/) {// su dung uy thach lenh cao cap
						p.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.BAN_DO_VANG,Text.BAN_DO_TIM,Text.BAN_TAT_CA}, NPC_BACH_MI, 3,  Text.INFO_CHANGE_HAIR/*Text.CONFIRM_ACOUNT*/,NPC_BACH_MI,new short[]{0,0,0},0));
					}
//					else 
//						p.sendMessage(MessageCreator.createMsgMenu(new String[]{Text.CHANGE_HAIR}, NPC_BACH_MI, 1,  Text.INFO_CHANGE_HAIR/*Text.CONFIRM_ACOUNT*/,NPC_BACH_MI,new short[]{0},0)); 
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
					return;
				}
//				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
//				break;
			case NPC_NGON_HY:
				if(!MapMineral.isChienTruongDienRa)
					p.teamCT=-1;
				menu = new String[] { "Phó bản", Text.CLAN,/*Text.MOVE2MAP5H,*/p.teamCT==-1?(Text.REG_CHIEN_TRUONG):Text.VAO_CHIEN_TRUONG,Text.DOI_QUA,Text.GIAN_HANG,"Bí kíp"};
				msg = MessageCreator.createMsgMenu(menu, npcType, 10, "Ngươi đến đây để làm gì? Chi phí đăng ký chiến trường là "+Char.getPriceRegChienTruong()+" lượng",
						npcType, new short[menu.length], 0);
				p.sendMessage(msg);
				/*if(p.lvDetail.lv < 30){
					session.sendMessage(MessageCreator.createMsgChat(npcType, "Đạt cấp độ 30 hãy nghĩ đến chuyện vượt ải", Actor.CAT_NPC));
				}else{
					if(MapPhoBan.playerInPhoBan.get(p.userID) != null){
						menu = new String[] { "Vào lại phó bản" };
						msg = MessageCreator.createMsgMenu(menu, npcType, 2, "Ngươi đến đây để tham gia vượt ải?",
								npcType, new short[menu.length], 0);
						p.sendMessage(msg);
					}else{
						menu = new String[] { "Cá nhân", "Nhóm" };
						msg = MessageCreator.createMsgMenu(menu, npcType, 0, "Ngươi đến đây để tham gia vượt ải?",
								npcType, new short[menu.length], 0);
						p.sendMessage(msg);
					}
				}*/
				
				break;
			case NPC_TIEU_LIEN:
				menu = new String[]{Text.THU_VAN_MAY,Text.DOI_NGOC};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,Text.TIEU_LIEN_TALK,npcType,new short[menu.length],0);
				p.sendMessage(msg);
				return;
			case NPC_LAO_AN_MAY:
				menu = new String[]{"Cho xu (1k)","Nhận bảo rương NV","Xuống ngựa","Nhận quà data"};
				if(EventWorldCup.isEventWorldCup()){
					menu = new String[]{"Cho xu (1k)","Nhận bảo rương NV","Xuống ngựa","Cuồng nhiệt Seagame"};
//					menu = new String[]{"Cho xu (1k)","Cuồng nhiệt WC"};
				}
				String textAnMay = "Lạy ông đi qua lạy bà đi lại cho kẻ nghèo này xin ít xu.";
				if(p.typeRuongQuest!=-1){
					int nvcan = 0;
					String typeRuong ="";
					if(p.typeRuongQuest == 0)
						nvcan = 10;
					else if(p.typeRuongQuest == 1){
						nvcan = 20;
						typeRuong = "(Lam)";
					}
					else if(p.typeRuongQuest == 2){
						typeRuong = "(Vàng)";
						nvcan = 30;
					}
					else if(p.typeRuongQuest == 3){
						typeRuong= "(Tím)";
						nvcan = 40;
					}
					else if(p.typeRuongQuest == 4){
						typeRuong = "(Cam)";
						nvcan = 50;
					}
					textAnMay = Text.TIEN_DO_NHAN_RUONG.replace("#", p.pointquest+"").replace("$",nvcan+"").replace("@",typeRuong);
				}
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,/*"Lạy ông đi qua lạy bà đi lại cho kẻ nghèo này xin ít xu."*/textAnMay,npcType,new short[menu.length],0);
				p.sendMessage(msg);
				return;
			case NPC_LUC_UY:
				menu = new String[]{Text.CUONG_HOA,Text.UPGRADE_GEM,Text.CHUYEN_HOA,Text.BUY_SELL,Text.CRAFT};
				// neu dc phep doi option thi send menu doi option ve
				if(p.canChangeValueOptionItem()){
					menu = new String[]{Text.CUONG_HOA,Text.UPGRADE_GEM,"Đổi dòng tiềm năng"};
				}
				msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.THO_REN_TALK, npcType, new short[menu.length], 0);
				p.sendMessage(msg);
				break;
			case NPC_HANG_NGA:
				if(!EventTrungThu.isFinishEventTrungThu()){
					menu = new String[]{"Làm bánh","Đổi hộp bánh","Đổi mảnh ghép","Đổi lồng đèn","Nhận lồng đèn"/*,"Top thả đèn"*/};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.EVENT_TRUNGTHU, npcType, new short[menu.length], 0);
					p.sendMessage(msg); 
					break;					
				}else{
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
			return;
//			case NPC_TIEU_HO:
//
//			break;
			case NPC_THU_THANH:
				menu = new String[]{"Đi Vạn Kiếm Sơn Trang",Text.BUY_SELL/*"Cải tạo thú nuôi"*/,"Huấn luyện thú nuôi","Thu hồi TN"};
				msg = MessageCreator.createMsgMenu(menu, npcType, 0,"Tài hèn sức mọn mà muốn thách đấu bang chủ của ta sao?",npcType,new short[menu.length],0);
				p.sendMessage(msg);
			break;	
			case NPC_CHIEN_TRUONG:
				if (Map.getAllItemNpcByID(p, NPC_CHIEN_TRUONG).size() > 0) {
					/*if(MapMineral.isChienTruongDienRa){
						menu = new String[] {
								Text.BUY_SELL };
					}
					msg = MessageCreator.createMsgMenu(menu, npcType, 0, sell_default, -1,
							new short[menu.length], 0);
					p.sendMessage(msg);*/
					Vector all[] = {Map.getAllItemNpcByID(p, NPC_CHIEN_TRUONG)};
					p.doSendNpcShop(all, NPC_CHIEN_TRUONG, Text.NAME_SHOP_NPC, true);
					return;
				}
				session.sendMessage(MessageCreator.createMsgChat(npcType,
						DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			case NPC_PHU_THUY_HALLOWEEN:
				if(!EventHalloween.isFinishEventHalloween()){
					menu = new String[]{"Đổi mảnh PP","Đổi rương báu","Đổi bùa","Đổi đá cường hóa","Đổi mảnh ấn","Gian hàng"/*,"Top săn bí"*/};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.EVENT_HALLOWEEN, npcType, new short[menu.length], 0);
					p.sendMessage(msg); 
					break;					
				}else{
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_ONG_GIA_NOEL:
				if(!EventNoel2019.isFinishEventNoel()){
					if(EventNoel.isChristmasNight())
						menu = new String[]{"Đổi Quà","Gian Hàng"/*,"Xem top"*/};
					else
						menu = new String[]{"Đổi Quà","Gian Hàng"/*,"Xem top"*/};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.EVENT_NOEL, npcType, new short[menu.length], 0);
					p.sendMessage(msg); 
					
//					if(EventNoel.isChristmasNight())
//						menu = new String[]{"Đổi quà","Sưu tầm bộ chữ","Thăng cấp mảnh ấn","Nhận quà",/*,"Đổi vật phẩm"*/"Quái noel","Quà Giáng Sinh"};
//					else
//						menu = new String[]{"Đổi quà","Sưu tầm bộ chữ","Thăng cấp mảnh ấn","Nhận quà",/*,"Đổi vật phẩm"*/"Quái noel"};
//					msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.EVENT_NOEL, npcType, new short[menu.length], 0);
//					p.sendMessage(msg); 
				}else{
					session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				}
				break;
			case NPC_PHAT_QUA_GIANG_SINH:
				if(!EventNoel2019.isFinishEventNoel()){
					menu = new String[]{"Nhận quà giáng sinh"};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.EVENT_NOEL, npcType, new short[menu.length], 0);
					p.sendMessage(msg); 
					break;
				}
				break;
			case NPC_CAYTHONG_NOEL:
				if(!EventNoel.isFinishEventNoel()){
					menu = new String[]{"Trang trí cây thông"};
					msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.TRANG_TRI_CAY_THONG, npcType, new short[menu.length], 0);
					p.sendMessage(msg); 
				}
				break;
			case -32000:
			case 100:
			case -31999:
			case 101:
			case -31998:
			case 102:
			case -31997:
			case 103:
			case -31996:
			case 104:
				if(p!=null){
					
					if(p.lvDetail.lv<10){
						session.sendMessage(MessageCreator.createMsgChat(getIdCharNpc(npcType), DEFAULT_NPC_CHAR_TALK_LV_10[getIdNpcMonPhai(npcType)], Actor.CAT_PLAYER));
					}else {
						if(!MapHaiQua.timeRegHaiQua() && !MapHaiQua.timeHaiQua())
							session.sendMessage(MessageCreator.createMsgChat(getIdCharNpc(npcType), DEFAULT_NPC_CHAR_TALK[getIdNpcMonPhai(npcType)][Map.r.nextInt(DEFAULT_NPC_CHAR_TALK[getIdNpcMonPhai(npcType)].length)], Actor.CAT_PLAYER));
						else{
							menu = new String[]{MapHaiQua.timeRegHaiQua()?"Đăng ký giải cứu":"Vào Tiên Lâm"};
							msg = MessageCreator.createMsgMenu(menu, npcType, 0, Text.HOAT_DONG_HAI_QUA, npcType, new short[menu.length], 0);
							p.sendMessage(msg); 
						}
					}
				}
				return;
			default:
				session.sendMessage(MessageCreator.createMsgChat(npcType, DEFAULT_NPC_TALK[npcType][Map.r.nextInt(DEFAULT_NPC_TALK[npcType].length)], Actor.CAT_NPC));
				break;
			}
//			session.sendMessage(m);
			
		} catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public static int getIdCharNpc(int idNpc){
		switch (idNpc) {
		case 100:
			return -32000;
		case 101:
			return -31999;
		case 102:
			return -31998;
		case 103:
			return -31997;
		case 104:
			return -31996;
		}
		return 0;
	}
	public static int getIdNpcMonPhai(int id){
		switch (id) {
		case -32000:
		case 100:
			return 0;
		case -31999:
		case 101:
			return 1;
		case -31998:
		case 102:
			return 2;
		case -31997:
		case 103:
			return 3;
		case -31996:
		case 104:
			return 4;
		}
		return 0;
	}
	public static int getRealIdNpcMonPhai(Char p){
		switch(p.classID){
		case 0:
			return 100;
		case 1:
			return 101;
		case 2:
			return 102;
		case 3:
			return 103;
		case 4:
			return 104;
		}
		return 0;
	}
	public static int getIdNpc_CreateAn(Char p){
		switch(p.classID){
		case 0:
			return NPC_HOI_MINH;
		case 1:
			return NPC_PHUONG_TANG_DU;
		case 2:
			return NPC_NHAN_PHA_NGUYET;
		case 3:
			return NPC_TRAN_TU_GIA;
		case 4:
			return NPC_MA_CHU_LAO_LAO;
		}
		return NPC_HOI_MINH;
	}
}
