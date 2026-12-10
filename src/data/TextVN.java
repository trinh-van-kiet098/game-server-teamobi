package data;

public class TextVN extends Text  {

	public static String getMaxKytu(int max)
	{
		return TOI_DA+max+ KY_TU;
	}
	
	public static String getKetBan(String name )
	{
		return name+MOI_KET_BAN;
	}
	
	public static String getKetBanOK(String name )
	{
		return name+KET_BAN_OK;
	}
	
	public static String getDaCoTrongListBan(String name )
	{
		return name+DA_CO_TRONG_LIST_BAN;
	}
	
	public static String getDalaBan(String name1, String name2 )
	{
		return name1+DA_LA_BAN+name2;
	}
	public static String getHuyKetBan(String name1)
	{
		return HUY_KET_BAN+name1+" "+KHONG+" ?";
	}
	public static void load()
	{
		NPC_TRUONG_LANG_HD = 
				"Chào mừng con đến với ngôi làng nhỏ này.\b"+
				"Hãy đi chào hỏi các bậc tiền bối trong làng.\b"+
				"Trước hết là đi gặp Trung đại ca hỏi thăm ông ấy trước.\b"+
				"Sau đó đi gặp Chánh gà tiểu đệ để rủ ông ấy đi nhậu rồi về gặp ta.\b"+
				"Nhớ uống cho nó lật xe hộ ta nhé";
		
		NAME_MONEY = new String[]{"xu", "Lượng", "Hoạt lực", "Lượng khóa","Điểm giáng sinh"};
		NPC_TRUONG_LANG = "Trưởng làng";
		NPC_TRUONG_LANG_TALK = "Chào chàng trai";
		NPC_GIAO_TIEP = "Giao tiếp";
		NAME_SHOP_NPC = "Cửa hàng";
		UNABLE_TO_BUY = "Không thể mua";
		NO_MONEY = "Không đủ tiền";
		FULL_INVEN = "Hành trang đầy";
		DA_MUA = "Đã mua";
		SO_LUONG = "Số lượng";
		DA_DAY = "đã đầy";
		CHI_CO_THE_MUA_THEM = "Chỉ có thể mua thêm ";
		NPC_TIEN_NU = "Tiên nữ";
		NPC_TIEN_NU_TALK = "Chào chàng trai";
		NAME_SHOP_NPC_TIEN_NU = "Cửa hàng";
		BUY_SELL = "Mua bán";
		QUEST = "Nhiệm vụ";
		HUONG_DAN = "Hướng dẫn";
		SHOP = "Cửa hàng";
		NHAN_THONG_TIN_BAN_NHIEU = "Đã nhận thông tin bán nhiều";
		LETTER_MAX = "Tối đa 200 ký tự";
		CHAT_NEED_NGOC = "Để trò chuyện thế giới cần";
		CHAT_NEED_LV = "Để trò chuyện thế giới cần đạt cấp";
		MONEY_LUONG = "Lượng";
		MONEY_XU = "Xu";
		TOI_DA = "Tối đa ";
		KY_TU = " kí tự";
		MOI_KET_BAN = " muốn kết bạn với bạn ";
		KET_BAN_OK = " đã trở thành bạn của bạn";
		DA_CO_TRONG_LIST_BAN = " đã có trong danh sách bạn bè";
		KHONG_TIM_THAY_BAN = "Người chơi không tồn tại hoặc đang offline ";
		BAN = "Bạn ";
		DA_LA_BAN = " đã là bạn của ";
		NO_OK_ADD_FRIEND = " không đồng ý kết bạn với bạn";
		CHUA_CO_BAN = "Bạn chưa có bạn bè";
		KHONG_CO_TRONG_DANH_SACH_BAN = "Người này không có trong danh sách bạn bè";
		HUY_KET_BAN = "Bạn có muốn hủy kết bạn với  ";
		KHONG = "không";
		HUY_KET_BAN_OK = "Hủy kết ban thành công";
		KHONG_THE_THUC_HIEN = "Không thể thực hiện";
		GAP_NPC_NHIEM_VU = "Hãy đến tìm ";
		NHIEM_VU_DA_HOAN_THANH = "Nhiệm vụ đã hoàn thành";
		NHIEM_VU_CHINH = "N.vụ chính";
		NHIEM_VU_BANG_PHAI = "N.vụ bang phái";
		CHUAN_THE_NHAN_NHIEM_VU = "Chưa thể nhận nhiệm vụ này";
		NHIEM_VU_THE_GIOI ="N.vụ thế giới";
	}
}
