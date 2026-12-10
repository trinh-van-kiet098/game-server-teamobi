package data;

import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;

import real.Actor;
import real.Char;
import real.EffectManager;
import real.EventNoel;
import real.EventNoel2019;
import real.LiveActor;
import real.Map;
import real.MessageCreator;
import util.Util5L;

public class Item extends Actor {
	public static byte TYPE_AO = 0;
	public static byte TYPE_QUAN = 1;
	public static byte TYPE_NON = 2;
	public static byte TYPE_KIEM = 3;
	public static byte TYPE_DAO = 4;
	public static byte TYPE_CUNG = 5;
	public static byte TYPE_BUA = 6;
	public static byte TYPE_BUT = 7;
	public static byte TYPE_TOC = 8;
	public static byte TYPE_NHAN = 9;
	public static byte TYPE_DAY_CHUYEN = 10;
	public static byte TYPE_NGOC_BOI = 11;
	public static byte TYPE_AO_CHOANG = 12;
	public static byte TYPE_LB_HO_VE = 13;
	public static byte TYPE_HP = 14;
	public static byte TYPE_MP = 15;
	public static byte TYPE_ITEM_QUEST = 16;
	public static byte TYPE_NGUYEN_LIEU_BANG = 17;

	public static byte TYPE_DA_CUONG_HOA = 18;
	public static byte TYPE_QUA_HOANG_KIM = 20;
	public static byte TYPE_BOOK_SKILL_PET = 27;
	public static byte TYPE_RUONG = 24;
	public static byte TYPE_MANH_LUC_BAO = 25;
	public static byte TYPE_PHAP_BAO = 26;
	public static byte TYPE_THUC_AN = 38;
	public static byte TYPE_BANH_TRUNG_THU = 33;
	public static byte TYPE_AN = 39;
	public static byte TYPE_LONG_DEN=36;
	
	public static byte TYPE_ITEM_CT = 40;
	public static byte TYPE_MANH_AN = 41;
	public static byte TYPE_KY_TU=42;
	public static byte TYPE_PET_HALLOWEEN = 44;
	public static byte TYPE_ITEM_THOI_TRANG=45;
	public static byte TYPE_CT_GHEP_DO = 46;
	public static byte TYPE_RUONG_CT=47;
	public static byte TYPE_ITEM_TEAM = 48;
	public static byte TYPE_ITEM_HEAD=49;
	
	public static byte TYPE_NL_GS = 50;
	public static byte TYPE_EVENT_GS = 51;
	
	public static byte TYPE_DA_CHUYEN_HOA = 52;
	
	public static byte TYPE_GHEP_PHI_PHONG = 53;
	public static byte TYPE_UPGRADE_PHI_PHONG = 54;
	public static byte TYPE_PHI_PHONG = 55;
	public static byte TYPE_THOI_TRANG_VU_KHI = 22;
	public static byte TYPE_NGUYEN_LIEU_LUC_BAO = 28;
	
	public static byte TYPE_THUC_AN_PET = 35;
	public static byte TYPE_THU_CUOI = 56;
	
	public static final byte CAN_SELL = 1;
	public static final byte CAN_TRADE = 1;

	// public static byte TYPE_ITEM_SHOP = 0;
	// public static byte TYPE_ITEM_INVEN = 1;
	public int priceShop = 0,idTrade=-1/*id tradeinfo*/,priceSellChar=-1;
	public int quantity = 1;
	public String password="";// mat khau dang ban
	public short idTemplate = 0;
	public byte lock = 0, colorName = 0, plus = 0, he, charClass, posRing = Char.POS_RING_LEFT;
	public String name = "", decript = "";
	public String dateCreateItem;
	public int belong;
	public boolean isItemBoss=false;
	
	public byte sloption = 0,place_invent=0;//0 hanh trang chinh, 1 tui hanh trang 1, 2 tui hanh trang 2
	public Pet pet = null;
	public ThuCuoi thucuoi=null;
	private byte nRandom = 0;
	byte doben = 100;
	public short idDanhHieu=-1;
	Vector<Short> vNglCaiTaoPP = new Vector<Short>();
	/**
	 * Gia tri = 0: la item Shop, gia tri = 1 la Item Trong hanh trang
	 */
	public byte typeItem = 0;

	public Hashtable<Short, ItemOption> allOptionItem = new Hashtable<Short, ItemOption>();

	

	public Item() {
		cat = CAT_ITEM;
	}
	public boolean isSelling=false;// dang treo ban trong khu mua ban
	long timeHetHan=0;
	long time2Upgrade=0;
	long timeVut = 0;
	long timeMoRuong=0;
	Vector<ItemGhepDo> vNglGhep = new Vector<ItemGhepDo>();
	@Override
	public boolean isBoss() {
		return isItemBoss;
	}
	public Item(ItemTemplate itemtemplate) {
		// khoi tao option cho item cho nay
		// if(itemtemplate.isItem()){
		for (ItemOption option : itemtemplate.options) {
			ItemOption op = new ItemOption(option.idNameOption, option.value, option.value2);
			op.setValue3(option.value3);
			if(op.getIDname()==NameOptionItem.HET_HAN){
				timeHetHan=System.currentTimeMillis()+option.value*60000;
			}
			allOptionItem.put(op.idNameOption, op);
			
		}
		// }
		idTemplate = itemtemplate.idTemplate;
		charClass = itemtemplate.charClass;
		// cat=CAT_ITEM;
		cat = itemtemplate.cat;
		level = itemtemplate.level;
		doCreateDateItem();
		priceShop = itemtemplate.priceShop;
		colorName=itemtemplate.color;
		// cat=itemtemplate.cat;
	}
	public void updateTimeHetHan(){
		ItemOption op=allOptionItem.get(NameOptionItem.HET_HAN);
		if(op!=null){
			long time=(timeHetHan-System.currentTimeMillis())/60000;
			if(time<0)
				time=0;
			op.setValue((int)time);
		}
	}
	public void setInfo(ItemTemplate itemtemplate, int x, int y) {

	}
	
	@Override
	public byte getColorItem() {
		return colorName;
	}

	public Item(byte catagory) {
		super(catagory);
	}

	@Override
	public int getMaxQuantity() {
		if(isManhLucBao()||isManhAn())
			return 5000;
		if(isTrungThuCuoi())
			return 100;
		if(isLenhBaiGiaToc())
			return 30;
		if(isX2ExpByTime())
			return 30;
		if(isKhoaVanNang())
			return 500;
		if(isXu() || isLuong() || getIdTemplate() == ItemTemplate.EXP_ITEM)
			return 2000000000;
		return super.getMaxQuantity();
	}
	@Override
	public void addQuantity(int value) {
		if(value<0)
			return;
		long tem=value;
		if(tem+quantity>getMaxQuantity())
			quantity=getMaxQuantity();
		else{
			quantity += value;
			if(quantity>getMaxQuantity())
				quantity=getMaxQuantity();
		}
		
	}

	@Override
	public short getIDIcon() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idIcon;
	}

	@Override
	public int getQuantity() {
		return quantity;
	}

	@Override
	public void setQuantity(int value) {
		if(value<0)
			value=1;
		if (value > getMaxQuantity())
			value = getMaxQuantity();
		quantity = value;
	}

	@Override
	public int subQuantity(int sl) {
		if(sl<0)
			return quantity;
		quantity -= sl;
		if (quantity < 0)
			quantity = 0;
		return quantity;
	}

	@Override
	public short getLevel() {
		if(isPhiPhong()&&level>85)
			level=85;
		if(thucuoi!=null){
			if(allOptionItem.get(NameOptionItem.HET_HAN)!=null){
				return level;
			}
			return (short)(level+(mysteryNumber/4)*5);
		}
		return level;
	}

	@Override
	public void setPlus(int plus) {
		this.plus=(byte)plus;
	}
	public byte getPlus() {
//		if(plus>15)
//			plus=15;
		return plus;
	}

	@Override
	public int getLock() {
		return lock;
	}
	@Override
	public void setLock(int lock) {
		this.lock=(byte)lock;
	}
	@Override
	public short getType() {
		// TODO Auto-generated method stub
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idIcon;
	}
	@Override
	public String getNameSend2Client() {
		if (isXu() || isLuong())
			return quantity + "";
		if(isItemDanHieu())
			return getNameDanhHieu();
		String name=Map.All_ITEM_TEMPLATE.get(idTemplate).name;
		if(isPhiPhong())
			return name+getPhiPhongProperty()+getNguyenLieuCaiTaoPhiPhong();
		if(isItemSet()||isItemThuCuoi())
			name += " [Cấp "+getMysteryNumber()+"]";
		if(isLbHoVe())
			return name+" ("+Text.NAME_HE[he]+")";
		String decript=Map.All_ITEM_TEMPLATE.get(idTemplate).decript;
		if(idTemplate==ItemTemplate.BUA_BAO_HO){
			decript+= "\n 20% không bị tụt cấp khi cường hóa T.bị lục bảo thất bại";
		}
		return name+(!decript.equals("")?("\n"+decript):"")+getCongThucGhepDo();
	}
	@Override
	public String getName() {
		if (isXu() || isLuong())
			return quantity + "";
		if(isItemDanHieu())
			return getNameDanhHieu();
		String name=Map.All_ITEM_TEMPLATE.get(idTemplate).name;
		if(isPhiPhong())
			return name+getPhiPhongProperty();
		if(isLbHoVe())
			return name+" ("+Text.NAME_HE[he]+")";
//		String decript=Map.All_ITEM_TEMPLATE.get(idTemplate).decript;
		return name;
	}
	@Override
	public boolean isTheThemLuotVanTieu() {
		return idTemplate==ItemTemplate.LENH_BAI_VAN_TIEU;
	}
	public boolean isTheMoRongRuongDo() {
		return idTemplate==ItemTemplate.THE_MO_RONG_RUONG_DO;
	}
	@Override
	public boolean isLenhBaiDoiTieuThuong() {
		return idTemplate==ItemTemplate.LENH_BAI_DOI_TIEU;
	}
	@Override
	public boolean isLenhBaiDoiTieuCaoCap() {
		return idTemplate==ItemTemplate.LENH_BAI_DOI_TIEU_CAO_CAP;
	}
	@Override
	public boolean isTieuXaLenhX2() {
		return idTemplate==ItemTemplate.TIEU_XA_LENH_X2;
	}
	@Override
	public boolean isTieuXaLenhX3() {
		return idTemplate==ItemTemplate.TIEU_XA_LENH_X3;
	}
	@Override
	public boolean isHpNguaVanTieu() {
		return idTemplate==ItemTemplate.HP_NGUA_VAN_TIEU;
	}
	public boolean isBanhBaoNhanThit(){
		return idTemplate==408;
	}
	public boolean isDaoTien() {
		return idTemplate==409;
	}
	@Override
	public boolean isLongDenTha() {
		return idTemplate==ItemTemplate.LONG_DEN_THA;
	}
	@Override
	public boolean isThucAn() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==Item.TYPE_THUC_AN;
	}
	public boolean isItemClan(){
		return allOptionItem.get(NameOptionItem.VAT_PHAM_CLAN)!=null;
	}
	@Override
	public boolean isItemQuest() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).isItemQuest();
	}
	@Override
	public boolean isLenhBaiNguHanh(){
		return getItemTemplate().idTemplate==ItemTemplate.LENH_BAI_NGU_HANH;
	}
	@Override
	public boolean isItemGoup() {
		return isPotion() || isMaterial() || Map.All_ITEM_TEMPLATE.get(idTemplate).isItemQuest()||isManhAn();
	}
	@Override
	public boolean isLenhBaiGiaToc() {
		return idTemplate==150;
	}
	@Override
	public boolean isTuiHanhTrang() {
		return idTemplate==ItemTemplate.TUI_HANH_TRANG;
	}
	public boolean isHoLo(){
		return idTemplate==ItemTemplate.BINH_HO_LO;
	}
	@Override
	public boolean isPotion() {

		return Map.All_ITEM_TEMPLATE.get(idTemplate).cat == CAT_POTION;
	}
	@Override
	public boolean isUyThacLenh() {
		return idTemplate==ItemTemplate.UY_THAC_LENH;
	}
	@Override
	public boolean isUyThacLenhCaocap() {
		return idTemplate==ItemTemplate.UY_THAC_LENH_CAO_CAP;
	}
	public boolean isHp() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == Item.TYPE_HP;
	}

	public boolean isMp() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == Item.TYPE_MP;
	}

	@Override
	public boolean isRing() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == Item.TYPE_NHAN;
	}

	@Override
	public boolean isTayLuyenDan() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == 187;
	}

	@Override
	public boolean isHoiNguyenDan() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == 188;
	}

	@Override
	public boolean isVeBanHang() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.VE_BAN_HANG;
	}
	@Override
	public boolean isX3Exp() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == 184;
	}
	public boolean isX2ExpByTime(){
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.X2_BY_TIME;
	}
	public boolean isX50ExpByTime(){
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.X50_BY_TIME;
	}
	@Override
	public boolean isItem() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).cat == CAT_ITEM;
	}
	/**
	 * tru nguyen lieu 
	 * @param p
	 */
	public void doSubMaterialBuy(Char p) {
		if(!EventNoel2019.isFinishEventNoel()){
			try {
				Actor kem=p.getItemInInventoryByIDTemplate(ItemTemplate.QUE_KEM, 0);
				Actor banhkem=p.getItemInInventoryByIDTemplate(ItemTemplate.BANH_GS, 0);
				Actor dayruybang=p.getItemInInventoryByIDTemplate(ItemTemplate.DAY_RUY_BANG, 0);
				Actor socola=p.getItemInInventoryByIDTemplate(ItemTemplate.CHOCOLATE_GS, 0);
				if(isHopQuaGiangSinhVuiVe()){
					p.doUseItemById(kem.id, 50, -1);
					p.doUseItemById(banhkem.id, 50, -1);
					p.doUseItemById(dayruybang.id, 10, -1);
					p.doUseItemById(socola.id, 50, -1);
				}else if(isTuiQuaGiangSinhAmAp()){
					p.doUseItemById(kem.id, 100, -1);
					p.doUseItemById(banhkem.id, 100, -1);
					p.doUseItemById(socola.id, 100, -1);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	@Override
	public boolean isCheckEnoughMaterialBuy(Char p) {
		if(!EventNoel2019.isFinishEventNoel()){
			Actor kem=p.getItemInInventoryByIDTemplate(ItemTemplate.QUE_KEM, 0);
			Actor banhkem=p.getItemInInventoryByIDTemplate(ItemTemplate.BANH_GS, 0);
			Actor dayruybang=p.getItemInInventoryByIDTemplate(ItemTemplate.DAY_RUY_BANG, 0);
			Actor socola=p.getItemInInventoryByIDTemplate(ItemTemplate.CHOCOLATE_GS, 0);
			if(isHopQuaGiangSinhVuiVe()){
				if(kem==null||kem.getQuantity()<50||banhkem==null||banhkem.getQuantity()<50
					||dayruybang==null||dayruybang.getQuantity()<10||socola==null||socola.getQuantity()<50)
					return false;
			}else if(isTuiQuaGiangSinhAmAp()){
				if(kem==null||kem.getQuantity()<100||banhkem==null||banhkem.getQuantity()<100
						||socola==null||socola.getQuantity()<100)
						return false;
			}
		}else {
			if(isHopQuaGiangSinhVuiVe()||isTuiQuaGiangSinhAmAp())
				return false;
		}
		return super.isCheckEnoughMaterialBuy(p);
	}
	@Override
	public boolean isHopQuaGiangSinhVuiVe() {
		return idTemplate==ItemTemplate.HOP_QUA_GIANG_SINH_VUI_VE;
	}
	@Override
	public boolean isTuiQuaGiangSinhAmAp() {
		return idTemplate==ItemTemplate.TUI_QUA_GIANG_SINH_AM_AP;
	}
	@Override
	public boolean isXu() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == 100;
	}
	public static final short EFF_DUY_NGA_DOC_TON_DO=403;
	public static final short EFF_DUY_NGA_DOC_TON_XANH=404;
	public static final short EFF_FAN_CUNG=405;
	public static final short EFF_MA_VUONG=406;
	public static final short EFF_QUY_GIOI_VUONG=407;
	public static final short EFF_SAT_THAN=408;
	public static final short EFF_THAN_CHUYEN_SINH=409;
	public static final short EFF_HUYEN_THOAI=277;
	@Override
	public String getNameDanhHieu() {
		if(idDanhHieu==EffectManager.EFF_HUYEN_THOAI)
			return "Huyền Thoại";
		if(idDanhHieu==EffectManager.EFF_DUY_NGA_DOC_TON_DO)
			return "Duy Ngã Độc Tôn";
		if(idDanhHieu==EffectManager.EFF_DUY_NGA_DOC_TON_XANH)
			return "Duy Ngã Độc Tôn";
		if(idDanhHieu==EffectManager.EFF_FAN_CUNG)
			return "Fan Cứng";
		if(idDanhHieu==EffectManager.EFF_MA_VUONG)
			return "Ma Vương";
		if(idDanhHieu==EffectManager.EFF_QUY_GIOI_VUONG)
			return "Quỷ Giới Vương";
		if(idDanhHieu==EffectManager.EFF_SAT_THAN)
			return "Sát Thần";
		if(idDanhHieu==EffectManager.EFF_THAN_CHUYEN_SINH)
			return "Thần Chuyển Sinh";
		if(idDanhHieu==EffectManager.EFF_HOA_THAN_VO_SONG)
			return "Hoả Thần Vô Song";
		
		return super.getNameDanhHieu();
	}
	public boolean isItemDanHieu(){
		return idTemplate==ItemTemplate.DANH_HIEU;
	}
	@Override
	public boolean isRuongQua() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == 24;
	}
	@Override
	public boolean isBuaDietMa() {
		return idTemplate==ItemTemplate.BUA_DIET_MA;
	}
	@Override
	public boolean isLuong() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == 101;
	}
	@Override
	public boolean isBuaBaoHo() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.BUA_BAO_HO || idTemplate == ItemTemplate.BUA_BAO_HO_LUC_BAO;
	}
	@Override
	public boolean isBuaMayMan() {
		int id=Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate;
		return id == ItemTemplate.BUA_MAY_MAN||id == ItemTemplate.BUA_MAY_MAN_10;
	}
	@Override
	public boolean isMaterial() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_DA_CUONG_HOA;
	}
	@Override
	public boolean isDaCuongHoa1() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate==ItemTemplate.DA_CUONG_HOA_1;
	}
	public boolean isDaCuongHoa2() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate==ItemTemplate.DA_CUONG_HOA_2;
	}
	public boolean isDaCuongHoa3() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate==ItemTemplate.DA_CUONG_HOA_3;
	}
	public boolean isBookSkill8x(){
		return idTemplate==ItemTemplate.BI_KIP_HLB_8X||idTemplate==ItemTemplate.BI_KIP_MCC_8X||idTemplate==ItemTemplate.BI_KIP_THIEU_LAM_8X||idTemplate==ItemTemplate.BI_KIP_TLV_8X||idTemplate==ItemTemplate.BI_KIP_VCD_8X;
	}
	@Override
	public boolean isBookSkill() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == 19;
	}
	public boolean isBuaVeLang() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == 186;
	}
	
	@Override
	public boolean isBanhTrungThu() {
		return idTemplate == ItemTemplate.BANH_DEO || idTemplate == ItemTemplate.BANH_NUONG;
	}
	
	@Override
	public boolean isHopBanhTT() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == 34;
	}
	@Override
	public boolean isLongDen() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_LONG_DEN;
	}
	
	@Override
	public boolean isItemCT() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_ITEM_CT || Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_ITEM_TEAM;
	}
	
	@Override
	public boolean isManhAn() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_MANH_AN /*|| Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_AN*/;
	}
	
	@Override
	public boolean isItemTeam() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_ITEM_TEAM;
	}
	
	@Override
	public boolean isKeoGay() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.KEO_GAY;
	}
	
	@Override
	public boolean isDaChuyenHoa() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_DA_CHUYEN_HOA;
	}
	
	private boolean isHp_luong(){
		return getIdTemplate() == ItemTemplate.HP_10;
	}
	@Override
	public byte getPosRing() {
		return posRing;
	}

	@Override
	public void setPosRing(int pos) {
		this.posRing = (byte) pos;
	}
	byte mysteryNumber=0;
	public void initInfoBasic(String info) {
		String data[] = null;
		try {
			data = Char.split(info, ",");
			idTemplate = Short.parseShort(data[0]);
			colorName = Byte.parseByte(data[1]);
			plus = Byte.parseByte(data[2]);
			lock = Byte.parseByte(data[3]);
			level = Short.parseShort(data[4]);
			quantity = Integer.parseInt(data[5]);
			posRing = Byte.parseByte(data[6]);
			dateCreateItem=data[7];
			mysteryNumber = Byte.parseByte(data[8]);
			if(mysteryNumber<0)
				mysteryNumber=1;
			if(isItemSet()&&mysteryNumber<=0)
				mysteryNumber=1;
			if(isItemUminhGioiChi()&&mysteryNumber==0){
				mysteryNumber=1;
			}
		} catch (Exception e) {
		}
		try {
			doiop = Byte.parseByte(data[9]);
		} catch (Exception e) {
			doiop=0;
		}
		try {
			timeHetHan =Long.parseLong(data[10]);
		} catch (Exception e) {
		}
		try{
			time2Upgrade = Long.parseLong(data[11]);
		}catch(Exception e){
		}
		try{
			sloption = Byte.parseByte(data[12]);
		}catch(Exception e){
		}
		try{
			if(isPetAttack()){
				pet = new Pet();
				initPetInfo(data[13]);
			}
		}catch(Exception e){
		}
		try{
			nRandom = Byte.parseByte(data[14]);
		}catch(Exception e){
		}
		try{
			place_invent = Byte.parseByte(data[15]);
		}catch(Exception e){
		}
		try{
			timeVut = Long.parseLong(data[16]);
		}catch(Exception e){
		}
		try{
			timeMoRuong = Long.parseLong(data[17]);
		}catch(Exception e){
		}
		try{
			if(isCongThucGhepDo()){
				initCongThucGhepManhLB(data[18]);
				if(vNglGhep.size()==0){// bi pho khong co thong tin nen gen lai
					genNguyenLieuGhepManhTrangBi();
				}
				boolean isHaveHuyenTinh=false;
				for(int i = 0;i<vNglGhep.size();i++){
					ItemGhepDo it = vNglGhep.get(i);
					if(it.isHuyenTinh()){
						isHaveHuyenTinh=true;
						break;
					}
				}
				if(!isHaveHuyenTinh){
					ItemGhepDo it = new ItemGhepDo(ItemTemplate.HUYEN_TINH_CAP1,1);
					vNglGhep.add(it);
				}
			}
			he = Byte.parseByte(data[19]);
		}catch(Exception e){
		}
		if(quantity==0)
			quantity=1;
		setCharClass();
		try{
			if(isPhiPhong() && !isPhiPhongWC() && getPlus() > 5){
				initNguyenLieuCaiTaoPP(data[20]);
			}
			doben = Byte.parseByte(data[21]);
		}catch(Exception e){
		}
		try {
			if(isItemThuCuoi()){
				initThuCuoiInfo(data[22]);
			}
		} catch (Exception e) {
		}
		try {
			idDanhHieu=Short.parseShort(data[23]);
		} catch (Exception e) {
			// TODO: handle exception
		}
		try {
			if(vNglCaiTaoPP.size() == 0 || vNglCaiTaoPP.size() > 6)
				genNguyenLieuCaiTaoPP();
		} catch (Exception e) {
		}
	}
	public void initNguyenLieuCaiTaoPP(String info){
		String data[] = null;
		try {
			data = Char.split(info, ":");
			for(int i = 0;i<data.length;i++)
				vNglCaiTaoPP.add(Short.parseShort(data[i]));
			
		}catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public void initCongThucGhepManhLB(String info){
		String data[] = null;
		try {
			data = Char.split(info, "<");
			for(int i = 0;i<data.length;i++){
				String z[] = data[i].split(":");
				ItemGhepDo it = new ItemGhepDo(Short.parseShort(z[0]),Integer.parseInt(z[1]));
				vNglGhep.add(it);
			}
		}catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public void initPetInfo(String info){
		String data[] = null;
		try {
			data = Char.split(info, ":");
			pet.thaoduoc = Short.parseShort(data[0]);
			pet.contrung = Short.parseShort(data[1]);
			pet.thit = Short.parseShort(data[2]);
			pet.pointEatItem=Integer.parseInt(data[3]);
		}catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public void initThuCuoiInfo(String info){
		String data[] = null;
		try {
			thucuoi=new ThuCuoi();
			data = Char.split(info, ":");
			thucuoi.vang = Short.parseShort(data[0]);
			thucuoi.tim = Short.parseShort(data[1]);
			thucuoi.chiSoAn= Integer.parseInt(data[2]);
		}catch (Exception e) {
//			e.printStackTrace();
		}
	}
	public void checkNRandom(){
		nRandom=(byte)(plus/5);
	}
	public void setCharClass() {
		charClass = getItemTemplate().charClass;
	}
	public byte doiop=1;
	public String getInfoBasic() {
		String info = "" + idTemplate;
		info += "," + colorName;
		info += "," + plus;
		info += "," + lock;
		info += "," + level;
		info += "," + quantity;
		info += "," + posRing;
		info += "," + dateCreateItem;
		info += "," + mysteryNumber;
		info += "," + doiop;
		info += "," + timeHetHan;
		info += "," + time2Upgrade;
		info += "," + sloption;
		info += "," +getPetInfoSave();
		info += "," + nRandom;
		info += "," + place_invent;
		info += "," + timeVut;
		info += "," + timeMoRuong;
		info += "," + getInfoSaveBiPho();
		info += "," + he;
		info += "," + getInfoSaveNglCaiTaoPP();
		info += "," + doben;
		info += "," + getInfoSaveThuCuoi();
		info += "," + idDanhHieu;
		return info;
	}
	
	public String getInfoSaveNglCaiTaoPP(){
		String info = "";
		for(int i = 0;i<vNglCaiTaoPP.size();i++)
			info+= vNglCaiTaoPP.get(i)+":";
		return info;
	}
	
	public String getInfoSaveBiPho(){
		String info ="";
		for(int i = 0;i < vNglGhep.size();i++){
			ItemGhepDo it = vNglGhep.get(i);
			info += it.idTemplate+":"+it.quantity+"<";
		}
		return info;
	}
	
	public String getAllOptionSave() {
		String info = "";
		for (ItemOption option : allOptionItem.values()) {
			info += option.idNameOption + "," + option.value + "," + option.value2+"," + option.value3+ ":";
		}
		return info.length() > 0 ? info.substring(0, info.length() - 1) : info;
	}
	public String getInfoSaveThuCuoi(){
		String info = "";
		if(thucuoi == null)
			return info;
		return  thucuoi.vang+":"+thucuoi.tim+":"+thucuoi.chiSoAn;
	}
	public String getPetInfoSave(){
		String info = "";
		if(pet == null)
			return info;
		return  pet.thaoduoc+":"+pet.contrung+":"+pet.thit+":"+pet.pointEatItem; 
	}
	
	public String getInfoSave() {
		return getInfoBasic() + "|" + getAllOptionSave() /*+getPetInfoSave()*/;
	}
	public void FixDuoiMaAoNoel(){
		ItemOption op=allOptionItem.get(NameOptionItem.DUOI_MA);
		if(op!=null&&op.value3==0){
			op.value3=1440;
			op.value=1440;
		}
	}
	public void FixCamDoSatChuotTuyet(){
		ItemOption op=allOptionItem.get(NameOptionItem.CAM_DS);
		if(op!=null&&op.value3==0){
			op.value3=1440;
			op.value=1440;
		}
	}
	
	@Override
	public void resetChiSoThuCuoi() {
		if(thucuoi==null)
			return;
		thucuoi.vang=100;
		thucuoi.tim=150;
	}
	public String doUpgradeThuCheat(Char p,boolean isCreate,int lvup){
		try {
			if(mysteryNumber>=lvup||mysteryNumber>=15)
				return "Không thể nâng cấp";
			short idHuyentinh[]={ItemTemplate.HUYEN_TINH_CAP1,ItemTemplate.HUYEN_TINH_CAP2,ItemTemplate.HUYEN_TINH_CAP3,ItemTemplate.HUYEN_TINH_CAP4,ItemTemplate.HUYEN_TINH_CAP5};
			short idTrung[]={ItemTemplate.TRUNG_HOA_KY_LAN,ItemTemplate.TRUNG_THUY_KY_LAN,ItemTemplate.TRUNG_TIEN_HAC,ItemTemplate.TRUNG_SOI,ItemTemplate.TRUNG_HEO_RUNG};
			if(thucuoi!=null){
				thucuoi.doUpgradeThu(this, isCreate, lvup);
			}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return "Không thể nâng cấp";
	}
	public String doUpgradeThu(Char p,boolean isCreate,int lvup){
		try {
			
		
		if(mysteryNumber>=lvup||mysteryNumber>=15)
			return "Không thể nâng cấp";
		short idHuyentinh[]={ItemTemplate.HUYEN_TINH_CAP1,ItemTemplate.HUYEN_TINH_CAP2,ItemTemplate.HUYEN_TINH_CAP3,ItemTemplate.HUYEN_TINH_CAP4,ItemTemplate.HUYEN_TINH_CAP5};
		short idTrung[]={ItemTemplate.TRUNG_HOA_KY_LAN,ItemTemplate.TRUNG_THUY_KY_LAN,ItemTemplate.TRUNG_TIEN_HAC,ItemTemplate.TRUNG_SOI,ItemTemplate.TRUNG_HEO_RUNG};
		if(thucuoi!=null){
			// kiem tra xem du dieu kien nang cap hay khong
			// cap huyen hinh, sl trung can, ty le thanh cong, xu nang
			int yc[]=thucuoi.getInfoUpgrade();
			Actor htLock=p.getItemInInventoryByIDTemplate(idHuyentinh[yc[0]-1],1);
			Actor ht=p.getItemInInventoryByIDTemplate(idHuyentinh[yc[0]-1], 0);
			int slHt=0;
			int slHtLock=0;
			if(ht==null&&htLock==null){
				return "Không đủ "+Map.All_ITEM_TEMPLATE.get(idHuyentinh[yc[0]-1]).name;
			}
			if(ht!=null){
				slHt=ht.getQuantity();
			}
			if(htLock!=null){
				slHtLock=htLock.getQuantity();
			}
			if(slHt+slHtLock<1){
				return "Không đủ "+Map.All_ITEM_TEMPLATE.get(idHuyentinh[yc[0]-1]).name;
			}
			int indexThu=thucuoi.getIndexThuCuoi(this);
			Actor trung=p.getItemInInventoryByIDTemplate(idTrung[indexThu], 0);
			Actor trungLock=p.getItemInInventoryByIDTemplate(idTrung[indexThu], 1);
			int sltrung=0;
			int sltrungLock=0;
			if(trung==null&&trungLock==null){
				return "Không đủ "+Map.All_ITEM_TEMPLATE.get(idTrung[indexThu]).name;
			}
			if(trung!=null){
				sltrung=trung.getQuantity();
			}
			if(trungLock!=null){
				sltrungLock=trungLock.getQuantity();
			}
			if(sltrung+sltrungLock<yc[1]){
				return "Không đủ "+Map.All_ITEM_TEMPLATE.get(idTrung[indexThu]).name;
			}
			if(p.getxu()<yc[3]){// ko đủ xu
				return "Không đủ "+Util5L.getDotNumber(yc[3]);
			}
			String result="Nâng cấp "+getNameSend2Client();
			Random r=new Random();
			String info="nang cap "+getNameSend2Client()+" ";
			int tylenangcap=thucuoi.allOptionThu.get(NameOptionItem.TY_LE_NANG_CAP_THANH_CONG).getValue();
			if(r.nextInt(10000)<yc[2]){// nang cap thanh cong
				thucuoi.doUpgradeThu(this, isCreate, lvup);
				info+="thanh cong";
				result+=" thành công lên "+getNameSend2Client();
				ItemOption op=allOptionItem.get(NameOptionItem.TY_LE_NANG_CAP_THANH_CONG);
				if(op==null){
					op=new ItemOption(NameOptionItem.TY_LE_NANG_CAP_THANH_CONG, 0, 0);
					allOptionItem.put(NameOptionItem.TY_LE_NANG_CAP_THANH_CONG,op);
				}
				op.setValue(0);
				
				op=thucuoi.allOptionThu.get(NameOptionItem.TY_LE_NANG_CAP_THANH_CONG);
				if(op!=null){
					op.setValue(0);
				}
				thucuoi.chiSoAn=0;
//				p.doCheckNguHanhSatLuc();
			}else{
				info+="that bai";
				result+=" thất bại";
			}
			info+="ty le nang cap "+tylenangcap+" xu trc nang: "+p.getxu()+" xu yeu cau: "+yc[3]+" | ";
			if(htLock!=null){
				info+=" htlock trc( can 1 ht ) "+slHtLock;
				p.doUseItemById(htLock.id, 1);
			}else {
				info+=" ht trc( can 1 ht ) "+slHt;
				p.doUseItemById(ht.id, 1);
			}
			int soluongtrung=yc[1];
			if(trungLock!=null){
				info+=" trunglock trc "+sltrungLock;
				if(sltrungLock>=soluongtrung){
					p.doUseItemById(trungLock.id, soluongtrung);
					info+=" trunglock sau "+(sltrungLock-soluongtrung);
					soluongtrung=0;
				}else{
					p.doUseItemById(trungLock.id, sltrungLock);
					soluongtrung-=sltrungLock;
					info+=" trunglock sau 0";
				}
			}
			if(trung!=null&&soluongtrung>0){
				info+=" trung trc "+sltrung;
				if(sltrung>=soluongtrung){
					p.doUseItemById(trung.id, soluongtrung);
					info+=" trung sau "+(sltrung-soluongtrung);
					soluongtrung=0;
				}else{
					p.doUseItemById(trung.id, sltrung);
					soluongtrung-=sltrung;
					info+=" trung sau 0";
				}
			}
			// tru tien
			p.subXu(yc[3]);
			info+=" xu sau nang: "+p.getxu();
			Char.updateInventory(p);
			Database.instance.saveOrtherLog("", p.charname, info, "nangcapthu");
			return result;
		}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "Không thể nâng cấp";
	}
	@Override
	public Hashtable<Short, ItemOption> getAllOption() {
		if(thucuoi!=null){
			if(allOptionItem.get(NameOptionItem.HET_HAN)!=null){
				thucuoi.allOptionThu.put(NameOptionItem.HET_HAN,allOptionItem.get(NameOptionItem.HET_HAN));
			}
			return thucuoi.allOptionThu;
		}
		return allOptionItem;
	}

	public boolean isWeapone() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 4 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 8;
	}

	@Override
	public ItemTemplate getItemTemplate() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate);
	}
	@Override
	public int getTypeTemplate() {
		return getItemTemplate().type;
	}
	@Override
	public byte getCharClass() {
		return charClass;

	}
	public boolean isChienCo(){
		return idTemplate==ItemTemplate.CHIEN_CO;
	}
	public boolean isLenhBaiChienTruong(){
		return idTemplate==ItemTemplate.LENH_BAI_CT;
	}
	public boolean isBayDiaHoa(){
		return idTemplate==ItemTemplate.BAY_DIA_HOA;
	}
	@Override
	public boolean isChest(){
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == 24;
	}

	public static short OPTION_NON[][] = {
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC, NameOptionItem.PHAN_DON }, };
	public static short OPTION_GANG[][] = {
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.CHINH_XAC }, };
	public static short OPTION_AO[][] = {
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.PHAN_DON, NameOptionItem.TRIET_TIEU_SAT_THUONG }, };
	public static short OPTION_DAI_LUNG[][] = {
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.HOI_SINH_LUC, NameOptionItem.PC_HOA_GIAI_PC_SAT_THUONG }, };
	public static short OPTION_GIAY[][] = {
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.NE_TRANH }, };

	public static short OPTION_NGOC_BOI[][] = {
			{ NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
			{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.HOI_NOI_LUC, NameOptionItem.SAT_THUONG_CHI_MANG }, };
	public static byte OPTION_DAY_CHUYEN[][] = {
			{ NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
			{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.KHANG_TAT_CA_PC }, };
	public static short OPTION_TOC[][] = {
			{ NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
			{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.SAT_THUONG_CHI_MANG, NameOptionItem.TY_LE_CHI_MANG }, };
	public static byte OPTION_NHAN[][] = {
			{ NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
			{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.SAT_THUONG_CHI_MANG, NameOptionItem.TY_LE_CHI_MANG }, };
	public static byte OPTION_VK_DAO_HE_KIM[][] = { { NameOptionItem.DANH_LAN }, { NameOptionItem.SAT_THUONG_VAT_LY },
			{ NameOptionItem.SAT_THUONG_VAT_LY_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
			{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT, NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH, NameOptionItem.ST_DANH_QUAI_THUC_VAT,
					NameOptionItem.ST_DANH_QUAI_TINH_ANH },

	};
	public static byte OPTION_VK_KIEM_NHO_HE_THUY[][] = { { NameOptionItem.DANH_LAN }, { NameOptionItem.THUY_SAT },
			{ NameOptionItem.THUY_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
			{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT, NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH, NameOptionItem.ST_DANH_QUAI_THUC_VAT,
					NameOptionItem.ST_DANH_QUAI_TINH_ANH }, };
	public static byte OPTION_VK_BONG_HE_HOA[][] = { { NameOptionItem.DANH_LAN }, { NameOptionItem.HOA_SAT },
			{ NameOptionItem.HOA_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
			{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT, NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH, NameOptionItem.ST_DANH_QUAI_THUC_VAT,
					NameOptionItem.ST_DANH_QUAI_TINH_ANH }, };
	public static byte OPTION_VK_KIEM_LON_HE_THO[][] = { { NameOptionItem.DANH_LAN }, { NameOptionItem.THO_SAT },
			{ NameOptionItem.THO_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
			{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT, NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH, NameOptionItem.ST_DANH_QUAI_THUC_VAT,
					NameOptionItem.ST_DANH_QUAI_TINH_ANH }, };
	public static byte OPTION_VK_AM_KHI_HE_MOC[][] = { { NameOptionItem.DANH_LAN }, { NameOptionItem.DOC_SAT },
			{ NameOptionItem.DOC_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
			{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT, NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH, NameOptionItem.ST_DANH_QUAI_THUC_VAT,
					NameOptionItem.ST_DANH_QUAI_TINH_ANH }, };
	public static byte PC_OPTION_ITEM_NORMAL[][][] = {
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // ao
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // non
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // giay
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // gang

			{ { 3, 5, 10, 50, 80 }, { 100, 100, 100, 100, 100 }, { 3, 5, 10, 50, 80 }, { 80, 80, 90, 95, 100 },
					{ 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 }, }, // dao
			{ { 3, 5, 10, 50, 80 }, { 100, 100, 100, 100, 100 }, { 3, 5, 10, 50, 80 }, { 80, 80, 90, 95, 100 },
						{ 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 }, }, // kiem
																		// nho
			{ { 3, 5, 10, 50, 80 }, { 100, 100, 100, 100, 100 }, { 3, 5, 10, 50, 80 }, { 80, 80, 90, 95, 100 },
							{ 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 }, }, // bong
			{ { 3, 5, 10, 50, 80 }, { 100, 100, 100, 100, 100 }, { 3, 5, 10, 50, 80 }, { 80, 80, 90, 95, 100 },
								{ 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 }, }, // kiem
			// lon
			{ { 3, 5, 10, 50, 80 }, { 100, 100, 100, 100, 100 }, { 3, 5, 10, 50, 80 }, { 80, 80, 90, 95, 100 },
									{ 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 }, }, // am
			// khi
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // nhan
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // dayy
																													// chuyen
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // ngoc
																													// boi
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // dai
																													// lung
			{ { 100, 100, 100, 100, 100 }, { 80, 80, 90, 95, 100 }, { 80, 80, 90, 95, 100 }, { 3, 5, 10, 50, 80 } }, // non
			{}, {}, {}, {}, {}, {}, {}, {}, {}, {},// thuoc tay tiem nang ky nang
			{},// 24 rương quà
			{},
			{},
			{},
			{},
			{},
			{},
			{},//31
			{},//32
			{},//33
			{},//34
			{},//35
			{},//36
			{},//37
			{},//38
			{ { 100, 100, 100, 100, 100 },{ 100, 100, 100, 100, 100 },{ 100, 100, 100, 100, 100 },{ 100, 100, 100, 100, 100 },
				{ 1, 3, 5, 30, 50 } ,{ 20, 40, 80, 45, 20}, },// an
			{},//39
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
	};
	public static byte PC_OPTION_ITEM_2[][][] = {
			{ { 0, 0, 0, 10, 100 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 0
			{ { 0, 0, 0, 10, 100 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 1
			{ { 0, 0, 0, 10, 100 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 2
			{ { 0, 0, 0, 10, 100 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 3
			{ { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 },
					{ 0, 0, 0, 0, 0 } }, // 4
			{ { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 },
					{ 0, 0, 0, 0, 0 } }, // 5
			{ { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 },
					{ 0, 0, 0, 0, 0 } }, // 6
			{ { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 },
					{ 0, 0, 0, 0, 0 } }, // 7
			{ { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0, }, { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 },
					{ 0, 0, 0, 0, 0 } }, // 8
			{ { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 9
			{ { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 10
			{ { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 11
			{ { 0, 0, 0, 10, 100 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 12
			{ { 0, 0, 0, 0, 0 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 5, 10 }, { 0, 0, 0, 0, 0 } }, // 13
			{}, {}, {}, {}, {}, {}, {}, {}, {}, // 22
			{},// thuoc tay tiem nang ky nang 23
			{},// ruong qua
			{},
			{},
			{},
			{},
			{},
			{},
			{},// item icon xp 31
			{},// item ve ban hang 32
			{},// item ve ban hang 33
			{},// item ve ban hang 34
			{},// item ve ban hang 35
			{},// item ve ban hang 36
			{},// item ve ban hang 37
			{},// item ve ban hang 38
			{ { 0,0,0,0,0 },{ 0,0,0,0,0 },{ 0,0,0,0,0 },{ 0,0,0,0,0 },{ 0,0,0,5,10 },{ 0,0,0,0,0 } },//an
			{},// item ve ban hang 39
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
	};
	public static byte OPTION_ITEM_GEN[][][] = { {
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP }, { NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
			{ NameOptionItem.PHAN_DON, NameOptionItem.TRIET_TIEU_SAT_THUONG }, }, // ao
																					// 0
			{ { NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
					{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC, NameOptionItem.PHAN_DON }, }, // non
																								// 1
			{ { NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
					{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC }, { NameOptionItem.NE_TRANH }, }, // giay
																											// 2
			{ { NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
					{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.CHINH_XAC, NameOptionItem.SAT_THUONG_CHI_MANG }, }, // gang
																							// 3
			{ { NameOptionItem.DANH_LAN, NameOptionItem.SAT_THUONG_CHI_MANG }, { NameOptionItem.SAT_THUONG_VAT_LY },
					{ NameOptionItem.SAT_THUONG_VAT_LY_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT,
							NameOptionItem.ST_DANH_QUAI_NGUOI, NameOptionItem.ST_DANH_QUAI_THU_LINH,
							NameOptionItem.ST_DANH_QUAI_THUC_VAT, NameOptionItem.ST_DANH_QUAI_TINH_ANH }, }, // dao-kim
																												// 4
			{ { NameOptionItem.DANH_LAN, NameOptionItem.SAT_THUONG_CHI_MANG }, { NameOptionItem.THUY_SAT },
					{ NameOptionItem.THUY_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT,
							NameOptionItem.ST_DANH_QUAI_NGUOI, NameOptionItem.ST_DANH_QUAI_THU_LINH,
							NameOptionItem.ST_DANH_QUAI_THUC_VAT, NameOptionItem.ST_DANH_QUAI_TINH_ANH }, }, // kiem
																												// nho-thuy
																												// 5
			{ { NameOptionItem.DANH_LAN, NameOptionItem.SAT_THUONG_CHI_MANG }, { NameOptionItem.HOA_SAT },
					{ NameOptionItem.HOA_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT,
							NameOptionItem.ST_DANH_QUAI_NGUOI, NameOptionItem.ST_DANH_QUAI_THU_LINH,
							NameOptionItem.ST_DANH_QUAI_THUC_VAT, NameOptionItem.ST_DANH_QUAI_TINH_ANH }, }, // bong-hoa
																												// 6
			{ { NameOptionItem.DANH_LAN, NameOptionItem.SAT_THUONG_CHI_MANG }, { NameOptionItem.THO_SAT },
					{ NameOptionItem.THO_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT,
							NameOptionItem.ST_DANH_QUAI_NGUOI, NameOptionItem.ST_DANH_QUAI_THU_LINH,
							NameOptionItem.ST_DANH_QUAI_THUC_VAT, NameOptionItem.ST_DANH_QUAI_TINH_ANH }, }, // kiem
																												// lon-tho
																												// 7
			{ { NameOptionItem.DANH_LAN, NameOptionItem.SAT_THUONG_CHI_MANG }, { NameOptionItem.DOC_SAT },
					{ NameOptionItem.DOC_SAT_PC }, { NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.ST_DANH_QUAI_BOSS_PC, NameOptionItem.ST_DANH_QUAI_DONG_VAT,
							NameOptionItem.ST_DANH_QUAI_NGUOI, NameOptionItem.ST_DANH_QUAI_THU_LINH,
							NameOptionItem.ST_DANH_QUAI_THUC_VAT, NameOptionItem.ST_DANH_QUAI_TINH_ANH }, }, // am
																												// khi-doc
																												// 8
			{ { NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
					{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.SAT_THUONG_CHI_MANG, NameOptionItem.TY_LE_CHI_MANG }, }, // nhẫn
																								// 9
			{ { NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
					{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC }, { NameOptionItem.KHANG_TAT_CA_PC }, }, // dây
																												// chuyen
																												// 10
			{ { NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
					{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.HOI_NOI_LUC, NameOptionItem.SAT_THUONG_CHI_MANG }, }, // ngoc
																							// boi
																							// 11
			{ { NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
					NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
					{ NameOptionItem.SINH_KHI, NameOptionItem.THAN_PHAP },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.HOI_SINH_LUC, NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC }, }, // dai
																									// lưng
																									// 12
			{/* { NameOptionItem.SAT_THUONG_VAT_LY_PC, NameOptionItem.THO_SAT_PC, NameOptionItem.DOC_SAT_PC,
					NameOptionItem.HOA_SAT_PC, NameOptionItem.THUY_SAT_PC },
					{ NameOptionItem.SUC_MANH, NameOptionItem.LINH_KHI },
					{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC },
					{ NameOptionItem.NE_TRANH
												 * NameOptionItem.
												 * SAT_THUONG_CHI_MANG,
												 * NameOptionItem.TY_LE_CHI_MANG
												  }, */}, // toc
			// 13
			{

			}, // hp 14
			{

			}, // mp 15
			{

			}, // item nhiem vu 16
			{

			}, // item lien quan den nv 17
			{

			}, // item nguyen lieu 18
			{

			}, // 19 sach skill
			{

			}, // 20
			{

			}, // 21
			{

			},// 22
			{},//23
			{},//24
			{},
			{},
			{},
			{},
			{},
			{},
			{},//31
			{},// item ve ban hang 32
			{},// item ve ban hang 32
			{},// item ve ban hang 32
			{},// item ve ban hang 32
			{},// item ve ban hang 32
			{},// item ve ban hang 32
			{},// item ve ban hang 38
			{ 
				/*{ NameOptionItem.SUC_MANH },
				{ NameOptionItem.THAN_PHAP },
				{ NameOptionItem.SINH_KHI, },
				{ NameOptionItem.LINH_KHI }, 
				{NameOptionItem.TY_LE_CHI_MANG,NameOptionItem.SAT_THUONG_CHI_MANG,NameOptionItem.KHANG_TAT_CA_PC,
								NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,NameOptionItem.TRIET_TIEU_SAT_THUONG,NameOptionItem.PHAN_DON},
				{NameOptionItem.SINH_LUC,NameOptionItem.NOI_LUC,NameOptionItem.CHINH_XAC,NameOptionItem.NE_TRANH}*/
			},// an
			{},// item ve ban hang 39
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
			{},
	};
	public static final byte COLOR_WHITE = 0;
	public static final byte COLOR_BLUE = 1;
	public static final byte COLOR_YELLOW = 2;
	public static final byte COLOR_VIOLET = 3;
	public static final byte COLOR_ORANGE = 4;
	public static final byte COLOR_GREEN = 5;
	public static final byte COLOR_ITEM_RED=6;
	public static final byte COLOR_GRAY=7;
	public static int HE_SO_MAU[] = { 0, 5, 10, 20, 30, 50 };
	public static int HE_SO_MAU_PP[] = {0, 5, 10, 30, 60};
	public static short DAM_VK[] = { 1, 5, 1, 5, 10, 20, 30, 60, 60, 120, 90, 180, 120, 240, 150, 300, 180, 360, 220,
			440, 260, 520, 300, 600, 340, 680, 380, 760, 430, 860, 480, 960, 530, 1060, 580, 1160, 640, 1280, 700, 1400,
			770, 1540 };
	public static float HE_SO_DAM_BASIC[] = { 1.25f, 1.5f, 1.3f, 1f, 0.6f };

	public void createOptionAtackBasic() {
		if (isWeapone()) {
			int index = Map.All_ITEM_TEMPLATE.get(idTemplate).type - 4;
			ItemOption op = new ItemOption(NameOptionItem.SAT_THUONG_CO_BAN);
			int value = (int) (DAM_VK[(level / 5) * 2] * HE_SO_DAM_BASIC[index]);
			int value2 = (int) (DAM_VK[(level / 5) * 2 + 1] * HE_SO_DAM_BASIC[index]);

			op.setValue(value + value * HE_SO_MAU[colorName] / 100);
			op.setValue2(value2 + value2 * HE_SO_MAU[colorName] / 100);
			allOptionItem.put(op.idNameOption, op);
		}
		if(isItemTrangBi()&&idTemplate!=ItemTemplate.TUAN_LOC){
			ItemOption op = new ItemOption(NameOptionItem.SO_LAN_MO_KHOA);
			op.setValue(Util5L.getRandomMinMax(2, 5));
			allOptionItem.put(op.idNameOption, op);
		}
	}

	/**
	 * tao ra danh sach cac option item theo tung loai cho nay
	 */
	public void createOptionItem() {
		if (isXu() || isLuong())
			return;
		createOptionAtackBasic();
		try {
			if(getItemTemplate().gender!=2){
				ItemOption op=allOptionItem.get(NameOptionItem.CLASS_NAM);
				if(op==null)
					op=allOptionItem.get(NameOptionItem.CLASS_NU);
				if(op==null){
					op=new ItemOption(getItemTemplate().gender==0?NameOptionItem.CLASS_NAM:NameOptionItem.CLASS_NU);
					allOptionItem.put(op.idNameOption, op);
				}
			}
		} catch (Exception e) {
		}
		if (level < 10)
			return;
		getOption();
		addOption5sao();
		// byte listoption[][] = OPTION_ITEM_GEN[getItemTemplate().type];
		// System.out.println("DANH SACH OPTION ITEM NHAN DC : " +
		// listoption.length);
		// for (int i = 0; i < listoption.length; i++) {
		// byte arrOption[] = listoption[i];
		// int index = Map.r.nextInt(arrOption.length);
		// ItemOption op = new ItemOption(arrOption[index]);
		// System.out.println(NameOptionItem.ALL_NAME_OPTION_ITEM.size() +
		// "OPTION: " + arrOption[index]);
		// NameOptionItem name =
		// NameOptionItem.ALL_NAME_OPTION_ITEM.get(arrOption[index]);
		// op.value = name.genValue(false, false, level);
		// if (NameOptionItem.isOptionMinMax(name.id)) {
		// int value = op.value;
		// op.value = value - value * 10 / 100;
		// if (op.value <= 0)
		// op.value = 1;
		// op.value2 = value + value * 10 / 100;
		// if (op.value2 <= 0)
		// op.value2 = 1;
		// }
		// if (NameOptionItem.isOptionSameType(name.id)) {
		// op.value = name.valueMin[level / 10];
		// op.value2 = name.valueMax[level / 10];
		// }
		//
		// op.value += (op.value * (HE_SO_MAU[colorName] * Char.PC_UP) /
		// Char.PC);
		// op.value2 += (op.value2 * (HE_SO_MAU[colorName] * Char.PC_UP) /
		// Char.PC);
		//
		// /*
		// * if(op.isPercent()){ op.value=op.value*Char.PC_UP;
		// * op.value2=op.value2*Char.PC_UP;
		// *
		// * op.value+=(op.value*(HE_SO_MAU[colorName]*Char.PC_UP)/Char.PC);
		// *
		// * op.value2+=(op.value2*(HE_SO_MAU[colorName]*Char.PC_UP)/Char.PC);
		// * }
		// */
		// allOptionItem.put(op.idNameOption, op);
		// }
	}

	public ItemOption getOption(short id){
		if(thucuoi!=null){
			ItemOption op=null;
			if(id==NameOptionItem.HET_HAN){
				op=allOptionItem.get(id);
				if(op!=null)
					return op;
					
			}
			return thucuoi.allOptionThu.get(id);
		}
		return allOptionItem.get(id);
	}
	public void getOption() {
		ItemOption op = null;
		byte listoption[][] = OPTION_ITEM_GEN[getItemTemplate().type];
		byte listPCNormalItem[][] = PC_OPTION_ITEM_NORMAL[getItemTemplate().type];
		byte listPCSpecialItem[][] = PC_OPTION_ITEM_2[getItemTemplate().type];

		for (int i = 0; i < listoption.length; i++) {
			int rd1 = Map.r.nextInt(100);
			byte arrOption[] = listoption[i];

			byte normalOption[] = listPCNormalItem[i];
			byte specialItem[] = listPCSpecialItem[i];

			int index = Map.r.nextInt(arrOption.length);//

			if (rd1 < normalOption[colorName]) {
				op = new ItemOption(arrOption[index]);
				setItemOptionInfo(op, index, arrOption,false);
			}
			int rd2 = Map.r.nextInt(100);
			if (rd2 < specialItem[colorName]) {
				Vector<Short> index2 = new Vector<Short>();
				for (short k = 0; k < arrOption.length; k++) {
					ItemOption newOption = allOptionItem.get((short) arrOption[k]);
					if (newOption == null) {
						index2.add(k);
					}
				}
				if (index2.size() > 0) {
					int rdIndex = Map.r.nextInt(index2.size());
					int id = index2.get(rdIndex);
					ItemOption newOption = new ItemOption(arrOption[id]);
					setItemOptionInfo(newOption, id, arrOption,false);
				}
			}
		}
	}

	public void setRandomOptionItem(Char p){
		try {
			if(doiop==0){
				for (ItemOption op : allOptionItem.values()) {
					if(op.idNameOption==NameOptionItem.SUC_MANH||op.idNameOption==NameOptionItem.LINH_KHI||op.idNameOption==NameOptionItem.THAN_PHAP||op.idNameOption==NameOptionItem.SINH_KHI){
						NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(op.idNameOption);
						int valuecu=op.value;
						op.value= name.genValue(false, false, level,colorName);
	//					System.out.println(getName()+" doi option: "+name.name+" từ "+valuecu+" qua "+op.value);
						Database.instance.saveOrtherLog("", p.charname, getName()+" doi option: "+name.name+" từ "+valuecu+" qua "+op.value+" > "+getInfoSave(), "doioption");
					}
				}
			}
		} catch (Exception e) {
		}
		doiop=1;
	}
	public void initOption(String info) {
		try {
			String data[] = Char.split(info, ":");
			for (int i = 0; i < data.length; i++) {
				String data1[] = Char.split(data[i], ",");
				ItemOption op = new ItemOption(Integer.parseInt(data1[0]), Integer.parseInt(data1[1]),
						Integer.parseInt(data1[2]));
				try {
					if(data1.length>3){
						op.setValue3(Integer.parseInt(data1[3]));
					}
					
				} catch (Exception e) {
				}
				if(getItemTemplate().gender==2&&(op.idNameOption==NameOptionItem.CLASS_NAM||op.idNameOption==NameOptionItem.CLASS_NU)){
					
				}
				else{
					// kiem tra option tiem nang, neu gia tri thap hon gia tri min thi random lai ( do dieu chinh lai chi so tiem nang tren item)
					try {
						if(!isItemAn()&&!isPhiPhong()){
							if(op.idNameOption==NameOptionItem.SUC_MANH||op.idNameOption==NameOptionItem.LINH_KHI||op.idNameOption==NameOptionItem.THAN_PHAP||op.idNameOption==NameOptionItem.SINH_KHI){
								NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(op.idNameOption);
								if(op.value<name.valueMin[level/10-1]){
									op.value= name.genValue(false, false, level,colorName);
								}
							}
						}
					} catch (Exception e) {
					}
					allOptionItem.put(op.idNameOption, op);
				}
			}
		} catch (Exception e) {
		}
		try {
			if(getItemTemplate().gender!=2){
				ItemOption op=allOptionItem.get(NameOptionItem.CLASS_NAM);
				if(op==null)
					op=allOptionItem.get(NameOptionItem.CLASS_NU);
				if(op==null){
					op=new ItemOption(getItemTemplate().gender==0?NameOptionItem.CLASS_NAM:NameOptionItem.CLASS_NU);
					allOptionItem.put(op.idNameOption, op);
				}
			}
		} catch (Exception e) {
		}
		try {
			ItemOption op=allOptionItem.get(NameOptionItem.HET_HAN);
			if(op!=null){
				if(timeHetHan==0){
					timeHetHan=System.currentTimeMillis()+op.value*60000;
				}else if(System.currentTimeMillis()-timeHetHan<0){
					updateTimeHetHan();
				}
			}
		} catch (Exception e) {
		}
		try{
			ItemOption op = getOption(NameOptionItem.TIME_TO_UPGRADE);
			if(op!=null){
				if(time2Upgrade==0)
					time2Upgrade=System.currentTimeMillis()+op.value*60000;
				else if(System.currentTimeMillis()-time2Upgrade<0)
					updateTime2Upgrade();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		if(pet!=null){
			pet.initOption(this);
			if(pet.haveSkillAttack()){
				ItemOption op = getOption(NameOptionItem.DANH_LAN);
				if(op==null){
					op = new ItemOption(NameOptionItem.DANH_LAN);
					op.value = Util5L.getRandomMinMax(4, 6);
					allOptionItem.put(op.idNameOption, op);
				}
			}
			pet.initSkill(this);
		}
		if(isItemThuCuoi()&&thucuoi!=null){
//			thucuoi=new ThuCuoi();
			thucuoi.doUpgradeThu(this, false, mysteryNumber);
		}
		addOption5sao();
		try{
			ItemOption op = getOption(NameOptionItem.TIME_VUT);
			if(op!=null){
				if(timeVut==0)
					timeVut=System.currentTimeMillis()+op.value*60000;
				else if(System.currentTimeMillis()-timeVut<0)
					updateTimeVut();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		try{
			ItemOption op = getOption(NameOptionItem.TIME_MO_RUONG);
			if(op!=null){
				if(lock==1 && colorName != COLOR_GREEN)
					if(op.value < timeChestPK[colorName])
						op.value = timeChestPK[colorName];
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public void setTimeTuanLoc(){
		if(idTemplate==ItemTemplate.TUAN_LOC){
			try{
				ItemOption op = getOption(NameOptionItem.HET_HAN);
				if(op!=null){
					if(op.getValue()>180){
						op.setValue(3*60);
						setTimeHetHan(System.currentTimeMillis()+op.getValue()*60000);
					}
				}
			}catch(Exception e){
				e.printStackTrace();
			}
		}
	}
	public void updateTime2Upgrade() {
		ItemOption op=allOptionItem.get(NameOptionItem.TIME_TO_UPGRADE);
		if(op!=null){
			long time=(time2Upgrade-System.currentTimeMillis())/60000;
			if(time<0)
				time=0;
			op.setValue((int)time);
		}
	}
	@Override
	public void updateTimeVut() {
		ItemOption op=allOptionItem.get(NameOptionItem.TIME_VUT);
		if(op!=null){
			long time=(timeVut-System.currentTimeMillis())/60000;
			if(time<0)
				time=0;
			op.setValue((int)time);
		}
	}
	public void updateTimeMoRuong(){
		ItemOption op = getOption(NameOptionItem.TIME_MO_RUONG);
		if(op!=null && lock == 0){
			long time=(timeMoRuong-System.currentTimeMillis())/60000;
			op.setValue((int)time);
			if(time<=0){
				time=0;
				allOptionItem.remove(NameOptionItem.TIME_MO_RUONG);
//				lock = 0;
			}
		}
	}
//	public void updateTimePetActive(short idOption) {
//		if(pet != null)
//		 pet.updateTimePetActive(idOption, this);
//	};
	public int getPointItemThuEat(){
		if(colorName==COLOR_YELLOW)
			return 1;
		if(colorName==COLOR_VIOLET)
			return 5;
		if(colorName==COLOR_ORANGE)
			return 20;
		if(colorName==COLOR_GREEN)
			return 100;
		return 0;
	}
	public int getPointItemPetEat(){
		if(colorName==COLOR_YELLOW)
			return 10;
		if(colorName==COLOR_VIOLET)
			return 100;
		if(colorName==COLOR_ORANGE)
			return 1000;
		return 0;
	}
	public static int TOTAL_POINT_ITEM_EAT[]={// nhan he so 100
		100*100,200*100,300*100,400*100,500*100,800*100,1100*100,1400*100,1700*100,2000*100,2500*100,3000*100,3500*100,4000*100,4500*100
	};
	public boolean doAnimalEat(Actor item){
		if(thucuoi==null||!isItemThuCuoi())
			return false;
		if(item.getColorItem()<COLOR_YELLOW)
			return false;
		return thucuoi.doEat(this, item);
	}
	public boolean doAnimalEat(int p){
		if(thucuoi==null||!isItemThuCuoi())
			return false;
		return thucuoi.doEat(this, p);
	}
	// cho pet an de len diem cuong hoa
	public boolean doEatItem(Actor item){
		if(pet==null)
			return false;
		if(plus>=15)
			return false;
		long point=item.getPointItemPetEat();
		if(point<=0)
			return false;
		if(pet.pointEatItem>=TOTAL_POINT_ITEM_EAT[plus]){// đã ăn đủ nên ko thể ăn thêm
			return false;
		}
		pet.pointEatItem+=point;
		if(pet.pointEatItem>TOTAL_POINT_ITEM_EAT[plus]){
			pet.pointEatItem=TOTAL_POINT_ITEM_EAT[plus];
		}
		point=pet.pointEatItem;
		ItemOption op=allOptionItem.get(NameOptionItem.DIEM_CUONG_HOA_PET);
		long valuepc=point*10000/TOTAL_POINT_ITEM_EAT[plus];
		if(op!=null){
			op.setValue((int)valuepc);
		}else{
			op=new ItemOption(NameOptionItem.DIEM_CUONG_HOA_PET,(int)valuepc,0);
			allOptionItem.put(NameOptionItem.DIEM_CUONG_HOA_PET, op);
		}
		return true;
	}
	// ham nay dung de test truyen so diem an vao
	public void doEatItem(int p){
		if(pet==null)
			return;
		long point=p;//item.getPointItemPetEat();
		if(point<=0)
			return;
		if(pet.pointEatItem>TOTAL_POINT_ITEM_EAT[plus]){// đã ăn đủ nên ko thể ăn thêm
			return;
		}
		System.out.println("diem pet an: "+pet.pointEatItem +" > "+plus+" >> "+TOTAL_POINT_ITEM_EAT[plus]);
		pet.pointEatItem+=point;
		if(pet.pointEatItem>TOTAL_POINT_ITEM_EAT[plus]){
			pet.pointEatItem=TOTAL_POINT_ITEM_EAT[plus];
		}
		point=pet.pointEatItem;
		ItemOption op=allOptionItem.get(NameOptionItem.DIEM_CUONG_HOA_PET);
		long valuepc=point*10000/TOTAL_POINT_ITEM_EAT[plus];
		System.out.println(pet.pointEatItem+" % ne "+valuepc);
		if(op!=null){
			op.setValue((int)valuepc);
		}else{
			op=new ItemOption(NameOptionItem.DIEM_CUONG_HOA_PET,(int)valuepc,0);
			allOptionItem.put(NameOptionItem.DIEM_CUONG_HOA_PET, op);
		}
	}
	public void resetPointEatItem(){
		if(pet!=null){
			pet.pointEatItem=0;
			ItemOption op=allOptionItem.get(NameOptionItem.DIEM_CUONG_HOA_PET);
			if(op!=null){
				op.setValue(0);
			}
		}
	}
	static byte LIMIT_PLUS_PET_BY_LEVEL[]={5,5,10,10,13,15,15};
	public boolean canCuongHoaPet(){// kiem tra con pet co the dc cuong hoa hay khong
		if(plus==15){
			return false;
		}
		if(getOption(NameOptionItem.HET_HAN)!=null)
			return false;
		ItemOption op=allOptionItem.get(NameOptionItem.DIEM_CUONG_HOA_PET);
		if(op==null||op!=null&&op.getValue()<10000){// chua cho an du so thi se ko duoc ch
			return false;
		}
		if(isPetAttack()){
			return plus<LIMIT_PLUS_PET_BY_LEVEL[level/5];
		}
		return false;
	}
	public boolean cho_pet_an(Actor TypeThucAn, Char p) {
		 return pet.cho_pet_an(TypeThucAn, p, this);
	};
	private void setItemOptionInfo(ItemOption op, int index, byte[] arrOption, boolean isMax) {
		// System.out.println(NameOptionItem.ALL_NAME_OPTION_ITEM.size() +
		// "OPTION: " + arrOption[index]);
		int indexCheck=level/10-1;
		NameOptionItem name = NameOptionItem.ALL_NAME_OPTION_ITEM.get(arrOption[index]);
		op.value = name.genValue(false, isMax, level,colorName);
		if (NameOptionItem.isOptionMinMax(name.id)) {
			int value = op.value;
			op.value = value - value * 10 / 100;
			if (op.value <= 0)
				op.value = 1;
			op.value2 = value + value * 10 / 100;
			if (op.value2 <= 0)
				op.value2 = 1;
			if(indexCheck>0){
				if(op.value<name.valueMin[indexCheck]){
					op.value=name.valueMin[indexCheck];
				}
				if(op.value2<name.valueMax[indexCheck]){
					op.value2=name.valueMax[indexCheck];
				}
			}
		}
		if (NameOptionItem.isOptionSameType(name.id)) {
			op.value = name.valueMin[level / 10];
			op.value2 = name.valueMax[level / 10];
		}
//		System.out.println(getName()+" OPtion "+name.name+" >> "+op.value+" > "+op.value2);

		op.value += (op.value * (HE_SO_MAU[colorName] * Char.PC_UP) / Char.PC_DIV);
		op.value2 += (op.value2 * (HE_SO_MAU[colorName] * Char.PC_UP) / Char.PC_DIV);
		allOptionItem.put(op.idNameOption, op);
	}

	@Override
	public int getMoneyType() {
		if(isSelling)
			return Map.MONEY_XU;
		return getItemTemplate().moneyType;
	}
	public static int MAX_PRICE_CHAR_SELL[]={100000,500000,100000000,1000000000,2000000000,2000000000,2000000000};
	@Override
	public int getMaxPriceCharSell() {
		if(isCongThucGhepDo()||isHuyenTinh()||isNguyenLieuLucBao()
				||isNguyenLieuTrungThu()||isItemThoiTrangVuKhi()||isMagicChest()
				||isMagicKey()||isLinhThuDan()||isBuaBaoHoPet()||isBookSkillPet()
				||isNguyenlieuGS()||idTemplate==ItemTemplate.KHOA_VAN_NANG||idTemplate==ItemTemplate.THIEN_LY_MA
				||isQuaHoangKim()||idTemplate==ItemTemplate.BUA_MAY_MAN||idTemplate==ItemTemplate.BUA_MAY_MAN_10
				||isBuaBaoHo()||idTemplate==ItemTemplate.DA_CUONG_HOA_3||idTemplate==ItemTemplate.DA_CUONG_HOA_2
				||idTemplate==ItemTemplate.DA_CUONG_HOA_1||isBookSkill()||isManhAn()||isNglGhepPhiPhong()
				||isNglNangCapPhiPhong()||isPhiPhong()||isThucAnPet()||isSinhLeVuaHung()
				||isManhBanDo()||isBanDoKhoBau()||isManhBanDoKhoBau()||isTrungThuCuoi()||isItemThuCuoi()
				/*||isComNep()*/){
			return 2000000000;
		}
		return MAX_PRICE_CHAR_SELL[colorName];
	}
	@Override
	public int getPriceSellstore() {
		/*if(isLongDen()||isLongDenTha()){
			return 0;
		}*/
		if(isMp()||isHp())
			return quantity;
		else if(isItemGoup())
			return quantity;
		
		return 10 * (level + colorName + allOptionItem.size());
	}

	@Override
	public void setNameChar(String nameChar) {
		this.password=nameChar;
	}
	@Override
	public void setPriceSellChar(int price) {
		priceSellChar=price;
	}
	public int getPriceGetBack(){
		if(isItemDanHieu())
			return 0;
		long quantity=this.quantity;
		if(isManhAn()){
			if(colorName<COLOR_ORANGE)
				return (int)(quantity*5000+getPriceSellstore());
			return (int)(quantity*10000+getPriceSellstore());
		}
		if(isNglGhepPhiPhong()){
			return (int)(quantity*5000+getPriceSellstore());
		}
		if(isNglNangCapPhiPhong()){
			if(colorName<COLOR_ORANGE)
				return (int)(quantity*5000+getPriceSellstore());
			return (int)(quantity*10000+getPriceSellstore());
		}
		if(isMaterial()){
			if(getItemTemplate().idTemplate!=ItemTemplate.DA_CUONG_HOA_3)
				return (int)(quantity*5000+getPriceSellstore());
			return (int)(quantity*10000+getPriceSellstore());
		}
		if(isDaChuyenHoa()){
			return (int)(quantity+100000+getPriceSellstore());
		}
		if(isPet()){
			if(colorName<COLOR_ORANGE)
				return level*10000+getPriceSellstore();
			return level*20000+getPriceSellstore();
		}
		if(isBuaBaoHo()){
			return (int)(quantity*500000+getPriceSellstore());
		}
		if(isBuaMayMan()){
			return (int)(quantity*500000+getPriceSellstore());
		}
		if(isKhoaVanNang()){
			return (int)(quantity*200000+getPriceSellstore());
		}
		if(isItemThoiTrang()){
			return getPriceSellstore()+100000+getPriceSellstore();
		}
		if(isItemGoup())
			return (int)(quantity*10000);
		return getPriceSellstore()+level*10000;
	}
	@Override
	public int getPriceSell() {
		if(isRuongThachDau()){
			if(colorName == Item.COLOR_GREEN)
				return 0;
			return getPriceMoRuong();
		}
		if(priceSellChar>-1)
			return priceSellChar;
		return priceShop;
	}

	public void doCreateDateItem() {
		dateCreateItem = Char.getDayTime(0);
	}
	public boolean isItemUminhGioiChi(){
		return getItemTemplate().idTemplate==ItemTemplate.NHAN_HOA_HALLOWEEN||getItemTemplate().idTemplate==ItemTemplate.NHAN_MOC_HALLOWEEN;
	}
	public boolean isItemCoThoiHan(){
		return allOptionItem.get(NameOptionItem.HET_HAN)!=null;
	}
	@Override
	public boolean cantrade() {
//		if(Char.getDayTime(0).compareTo("2017-10-03 59:59:00")<0)
//		return (isBookSkill()&&level>30||!isBookSkill())&&!isTayLuyenDan()&&!isHoiNguyenDan()&&!isX50ExpByTime()&&!isX2ExpByTime()&&!isItemQuest()&&!isX3Exp()
//				&&!isBuaVeLang()&&!getItemTemplate().isLenhBaiGiaTocCapDo()
//				&&!isChest()&&!isBuaDietMa()&&!isLongDen()
//				&&!isLongDenTha()&&!isManhGhep()
//				&&!isBanhTrungThu()
//				&&!isHopBanhTT()
////				&&!isNguyenLieuTrungThu()
//				;
//		if(true){
//			return false;
//		}
		if(!Char.isActiveTrungThu()&&isTrungThuCuoi()){
			return false;
		}
		if(EventNoel2019.isEventNoel()){
			if(lock==0){
				if(idTemplate==ItemTemplate.QUE_KEM||idTemplate==ItemTemplate.CHOCOLATE_GS||idTemplate==ItemTemplate.DAY_RUY_BANG||idTemplate==ItemTemplate.BANH_GS)
					return true;
			}
		}
		if(getOption(NameOptionItem.CO_THE_GIAO_DICH)!=null)
			return true;
		if(isTieuTuyetLong()||isCuuViHo()/*||isTheThemLuotVanTieu()*/){
			return false;
		}
//		if(isKhoaVanNang())
//			return false;
		if((isItemThoiTrangVuKhi()||isItemUminhGioiChi()||isPetAttack())&&lock==0)
			return true;
		if(/*isItemLucBao()||*/isLbHoVe())
			return true;
		if(allOptionItem.get(NameOptionItem.HET_HAN)!=null||lock==1||getOption(NameOptionItem.TIME_TO_UPGRADE)!=null)
			return false;
		return (isBookSkill()&&level>30||!isBookSkill())&&!isTayLuyenDan()&&!isHoiNguyenDan()&&!isX50ExpByTime()&&!isX2ExpByTime()&&!isItemQuest()&&!isX3Exp()
				&&!isBuaVeLang()&&!getItemTemplate().isLenhBaiGiaTocCapDo()&&!isDaoTien()&&!isThucAn()&&!isVeBanHang()
				&&!isChest()&&!isBuaDietMa()&&!isLongDen()
				&&!isLongDenTha()&&!isManhGhep()
				&&!isBanhTrungThu()
				&&!isUyThacLenh()
				&&!isUyThacLenhCaocap()
//				&&!isHopBanhTT()
//				&&!isNguyenLieuTrungThu()
				&&!isHopQuaHalloween()
				&&!isItemEvent()&&!isLenhBaiNguHanh()&&!isItemCT()
				&&!isHoaGS()&&!isHopQuaGS()&&!isHopQuaNoel()&&!isKeoGay()
				&&!isDaChuyenHoa()
				&&!isRuongCT()
				&&!isRuongPP()
				&&!isHoaHong()
				&&!isBaoLiXi()
				&&!isVeThuVanMay()
				&&!isThucAnSucKhoePet()
				&&!isDayThung()
				&&!isPhapBao()
				&&!isPhiPhongChuaGiamDinh()
				&&!isNguyenLieuBang()
				&&!isHp_luong()
				&&!isPBChuaGiamDinh()
				&&!isItemSinhTuCoc()
				&&!isRuongTrangBi()
				&&!isPhiPhongWC()
				&&!isTuiHanhTrang()
				&&!isHoLo()
				&&!isThuChucNu()
				&&!isTuiNhatNgoc()
				&&!isHoaTuyet()
				&&!isHopQuaGiangSinhVuiVe()
				&&!isTuiQuaGiangSinhAmAp()
				&&!isTrungGiangSinhCam()
				&&!isTrungGiangSinhXanh()
				&&!isTheMoRongRuongDo()
				&&!isPhieuCongDuc()
				;
	}
	public boolean isThuChucNu(){
		return idTemplate==ItemTemplate.THU_CHUC_NU;
	}
	public boolean isNguyenLieuTrungThu(){
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==37;
	}
	public boolean isManhGhep(){
		return getItemTemplate().idTemplate == ItemTemplate.MANHVANG || getItemTemplate().idTemplate == ItemTemplate.MANHBAC ;
	}
	@Override
	public boolean canSell() {
		return getItemTemplate().cansell;
	}

	public boolean canSellShop() {
		return !isItemQuest() && !isBookSkill() && !isBuaVeLang()&&!isBuaDietMa()&&!isTuiHanhTrang()&&!isHoLo();
	}
	@Override
	public boolean canUpgrade() {
		return (Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 12
				 && colorName >= COLOR_YELLOW) || isItemAn() && getPlus() < 15 ;
	}
	@Override
	public boolean canChuyenHoa() {
		return ((Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 12
				 && colorName >= COLOR_YELLOW && colorName <= COLOR_ORANGE)||Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_AN) && getPlus() >=4 && getPlus() <= 15 ;
	}
	@Override
	public int getIdTemplate() {
		return idTemplate;
	}
	@Override
	public int getIdTrade() {
		return idTrade;
	}
	@Override
	public void setIdTrade(int id) {
		idTrade=id;
	}
	@Override
	public Actor clone() {
		Item it=new Item(getItemTemplate());
		it.id=id;
		it.level=level;
		it.cat=cat;
		it.colorName=colorName;
		it.plus=plus;
		it.lock=lock;
		it.quantity=quantity;
		it.posRing=posRing;
		it.dateCreateItem=dateCreateItem;
		it.idTemplate=idTemplate;
		it.allOptionItem=allOptionItem;
		it.doiop=doiop;
		it.timeHetHan=timeHetHan;
		it.time2Upgrade = time2Upgrade;
		it.sloption = sloption;
		it.nRandom = nRandom;
		it.timeVut = timeHetHan;
		it.pet = pet;
		it.vNglGhep = vNglGhep;
		it.vNglCaiTaoPP = vNglCaiTaoPP;
		it.doben = doben;
		it.mysteryNumber=mysteryNumber;
		it.thucuoi=thucuoi;
		it.idDanhHieu=idDanhHieu;
		it.he=he;
		return it;
	}
	@Override
	public byte getIdOcuonghoa() {
		if(isMaterial() || isManhAn() || isThuocNhuomPP() || isBookSkillPet() /*|| isItemLucBao()*/){
			return 0;
		}
		if(isBuaBaoHo() || isDaMemPP() || isBuaBaoHoPet() /*|| isItemTinhLuyenLucBao()*/ || isDaTinhLuyen()){
			return 1;
		}
		if(isBuaMayMan() || isChiPP() || isHuyenTinh()){
			return 2;
		}
		if(isKimPP())
			return 3;
		if(isLongThuPP())
			return 4;
		if(isLuaPP())
			return 5;
		return -1;
	}
	@Override
	public byte CapDaCuongHoa() {
		if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.DA_CUONG_HOA_3)
			return 2;
		else if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.DA_CUONG_HOA_2)
			return 1;
		else if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.DA_CUONG_HOA_1)
			return 0;
		return -1;
	}
	public boolean isItemShopGoi(){
		return false;
	}
	public boolean isOpen(){
		return false;
	}
	public void createOptionItemMax(int index) {
		if (isXu() || isLuong())
			return;
		createOptionAtackBasic();
		try {
			if(getItemTemplate().gender!=2){
				ItemOption op=allOptionItem.get(NameOptionItem.CLASS_NAM);
				if(op==null)
					op=allOptionItem.get(NameOptionItem.CLASS_NU);
				if(op==null){
					op=new ItemOption(getItemTemplate().gender==0?NameOptionItem.CLASS_NAM:NameOptionItem.CLASS_NU);
					allOptionItem.put(op.idNameOption, op);
				}
			}
		} catch (Exception e) {
		}
		if (level < 10)
			return;
		getOptionMax(index);
		addOption5sao();

	}
	public void getOptionMax(int ix){
		ItemOption op = null;
		byte listoption[][] = OPTION_ITEM_GEN[getItemTemplate().type];
		byte listPCNormalItem[][] = PC_OPTION_ITEM_NORMAL[getItemTemplate().type];
		byte listPCSpecialItem[][] = PC_OPTION_ITEM_2[getItemTemplate().type];
		for (int i = 0; i < listoption.length; i++) {
			int rd1 = Map.r.nextInt(100);
			byte arrOption[] = listoption[i];
			byte normalOption[] = listPCNormalItem[i];
			byte specialItem[] = listPCSpecialItem[i];
			int index = Map.r.nextInt(arrOption.length);//
			if (rd1 < normalOption[colorName]) {
				op = new ItemOption(arrOption[index]);
				setItemOptionInfo(op, index, arrOption,true);
			}
			Vector<Short> index2 = new Vector<Short>();
			if(specialItem[colorName] > 0){
				for (short k = 0; k < arrOption.length; k++) {
					ItemOption newOption = allOptionItem.get((short) arrOption[k]);
					if (newOption == null) {
						index2.add(k);
					}
				}
				if (index2.size() > 0) {
					int rdIndex = Map.r.nextInt(index2.size());
					int id = index2.get(rdIndex);
					ItemOption newOption = new ItemOption(arrOption[id]);
					if(!newOption.isOptionDameHe())
						setItemOptionInfo(newOption, id, arrOption,true);
				}
			}
		}
		if(getPlus() >= 10 && ix != -1){
			ItemOption io = null;
			io = new ItemOption(Char.thuoctinhItem10[ix]);
			allOptionItem.put(io.getIDname(), io);
		}
	}
	public short[] getArrayPart() {
		return getItemTemplate().arrayPart;
	}
	@Override
	public boolean isItemAn() {
		return getItemTemplate().type==TYPE_AN;
	}
	@Override
	public boolean isThanhLongAn() {
		return idTemplate==ItemTemplate.THANH_LONG_AN;
	}
	@Override
	public boolean isBachHoAn() {
		// TODO Auto-generated method stub
		return idTemplate==ItemTemplate.BACH_HO_AN;
	}
	@Override
	public boolean isHuyenVuAn() {
		// TODO Auto-generated method stub
		return idTemplate==ItemTemplate.HUYEN_VU_AN;
	}
	@Override
	public boolean isChuTuocAn() {
		// TODO Auto-generated method stub
		return idTemplate==ItemTemplate.CHU_TUOC_AN;
	}
	@Override
	public short getTypeAn() {
		if(/*idTemplate >= 472 && idTemplate <= 477*/isManhAnHuyenVu())
			return ItemTemplate.HUYEN_VU_AN;
		else if(/*idTemplate >= 478 && idTemplate <= 483*/isManhAnThanhLong())
			return ItemTemplate.THANH_LONG_AN;
		else if(/*idTemplate >= 484 && idTemplate <= 489*/isManhAnBachHo())
			return ItemTemplate.BACH_HO_AN;
		else if(/*idTemplate >= 490 && idTemplate <= 495*/isManhAnChuTuoc())
			return ItemTemplate.CHU_TUOC_AN;
		return -1;
	}
	public void createOptionAnByTime(int minuteExpire){
		if(!isItemAn())
			return;
		// cong cac option tiem nang
		ItemOption op=new ItemOption(NameOptionItem.SINH_KHI);
		op.setValue(20);
		allOptionItem.put(op.idNameOption, op);
		
		op=new ItemOption(NameOptionItem.SUC_MANH);
		op.setValue(20);
		allOptionItem.put(op.idNameOption, op);
		
		op=new ItemOption(NameOptionItem.LINH_KHI);
		op.setValue(20);
		allOptionItem.put(op.idNameOption, op);
		
		op=new ItemOption(NameOptionItem.THAN_PHAP);
		op.setValue(20);
		allOptionItem.put(op.idNameOption, op);
//		getOption();
		if(isThanhLongAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_ALL);
			op.setValue(2);
			allOptionItem.put(op.idNameOption, op);
		}else if(isBachHoAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
			op.setValue(2);
			allOptionItem.put(op.idNameOption, op);
		}else if(isChuTuocAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
			op.setValue(2);
			allOptionItem.put(op.idNameOption, op);
		}else if(isHuyenVuAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
			op.setValue(2);
			allOptionItem.put(op.idNameOption, op);
		}
		if(minuteExpire>0){
			op=new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(minuteExpire);
			allOptionItem.put(op.idNameOption, op);
			timeHetHan=System.currentTimeMillis()+op.value*60000;
		}
	}
	public int getPcGiamTacDungOption(int idOption){
		if(true)
			return 0;
		if(isPhiPhong()){
			if(idOption==NameOptionItem.KHANG_HOA_PC||idOption==NameOptionItem.KHANG_THUY_PC||idOption==NameOptionItem.KHANG_THO_PC
				||idOption==NameOptionItem.KHANG_DOC_PC||idOption==NameOptionItem.KHANG_VAT_LY_PC){
				return 90;
			}
			if(idOption==NameOptionItem.SINH_KHI
					||idOption==NameOptionItem.THAN_PHAP
					||idOption==NameOptionItem.LINH_KHI){
					return 90;
			}
			if(idOption==NameOptionItem.SUC_MANH)
				return 50;
		}else if(isItemAn()){
			if(idOption==NameOptionItem.TANG_SAT_THUONG_PC
					||idOption==NameOptionItem.HOA_SAT_PC||idOption==NameOptionItem.THUY_SAT_PC
					||idOption==NameOptionItem.SAT_THUONG_VAT_LY_PC||idOption==NameOptionItem.DOC_SAT_PC
					||idOption==NameOptionItem.THO_SAT_PC
			){
				return 90;
			}
			if(idOption==NameOptionItem.SINH_KHI){
				return 50;
			}
			if(idOption==NameOptionItem.SUC_MANH
					||idOption==NameOptionItem.THAN_PHAP
					||idOption==NameOptionItem.LINH_KHI){
					return 90;
			}
		}else if(isThuCuoiVinhVien()){
			if(idOption==NameOptionItem.TANG_SAT_THUONG_PC
					||idOption==NameOptionItem.HOA_SAT_PC||idOption==NameOptionItem.THUY_SAT_PC
					||idOption==NameOptionItem.SAT_THUONG_VAT_LY_PC||idOption==NameOptionItem.DOC_SAT_PC
					||idOption==NameOptionItem.THO_SAT_PC
			){
				return 90;
			}
			if(idOption==NameOptionItem.SINH_KHI||idOption==NameOptionItem.SUC_MANH
					||idOption==NameOptionItem.THAN_PHAP
					||idOption==NameOptionItem.LINH_KHI){
					return 90;
			}
		}
		return 0;
	}
	static int VALUE_TIEM_NANG_AN[]={
		20,30,40,54,70
	};
	static short INDEX_OPTION_RANDOM_COLOR[][]={
		{2,3,4,5,6,7,8,9,10},
		{2,3,4,5,6,7,8,9,10,11},
		{2,3,4,5,6,7,8,9,10,12},
		{0,1,2,3,4,5,6,7,8,9,10,11,12,15},
		{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16},
	};
	static short ID_OPTION_RANDOM_AN[]={
		NameOptionItem.HOI_HP_PC,NameOptionItem.HOI_MP_PC,//0-1
		NameOptionItem.KHANG_ST_QUAI_PC,NameOptionItem.KHANG_ST_BOSS_PC,//2-3
		NameOptionItem.SINH_LUC_PC,NameOptionItem.NOI_LUC_PC,//4-5
		NameOptionItem.CHINH_XAC_PC,NameOptionItem.NE_TRANH_PC,//6-7
		NameOptionItem.ADD_EXP,//8
		NameOptionItem.TANG_ST_QUAI_PC,//9
		NameOptionItem.ST_DANH_QUAI_BOSS_PC,//10
		NameOptionItem.TANG_SAT_THUONG_PC,//11
		NameOptionItem.TANG_ROI_DO_HIEM_PC,//12
		NameOptionItem.NO,//13
		NameOptionItem.THIEN_NGOAI_LUU_TINH,//14
		NameOptionItem.XUYEN_GIAP,//15
		NameOptionItem.KHANG_TAT_CA_PC,//16
	};
	static short PC_OPTION_RANDOM[]={
		1000,1000,
		5000,5000,
		5000,5000,
		5000,5000,
		3000,
		5000,
		5000,
		2000,
		3000,
		100,
		100,
		100,
		100,
	};
	static short VALUE_MIN_OPITON_RANDOM[]={
		500,500,
		500,500,
		500,500,
		500,500,
		500,
		500,
		500,
		500,
		500,
		500,
		500,
		500,
		500,
	};
	static short VALUE_MAX_OPITON_RANDOM[]={
		1500,1500,
		1000,1000,
		2000,2000,
		2000,2000,
		2000,
		2000,
		2000,
		2000,
		1000,
		1500,
		1500,
		2000,
		1500,
	};
	static byte MIN_MAX_OPTION_KY_NANG_RANDOM[][]={
		{0,0, 0,0},// 2 phan tu dau la ky nang, 2 phan tu sau la random
		{1,1, 1,1},
		{1,1, 1,3},
		{1,2, 2,5},
		{2,3, 3,7},
	};
	public static int HE_SO_MAU_AN[] = { 0, 5, 10, 20, 30};
	public void createOptionAnCreate(byte colorAn,Char p){
		if(!isItemAn())
			return;
		createOptionAtackBasic();
//		Random r=new Random(System.currentTimeMillis());
		int min=VALUE_TIEM_NANG_AN[colorAn]-VALUE_TIEM_NANG_AN[colorAn]*10/100;
		int max=VALUE_TIEM_NANG_AN[colorAn]+VALUE_TIEM_NANG_AN[colorAn]*20/100;
		ItemOption op=new ItemOption(NameOptionItem.SINH_KHI);
		op.setValue(Util5L.random(min, max));
		allOptionItem.put(op.idNameOption, op);
		
		op=new ItemOption(NameOptionItem.SUC_MANH);
//		op.setValue(VALUE_TIEM_NANG_AN[colorAn]);
		op.setValue(Util5L.random(min, max));
		allOptionItem.put(op.idNameOption, op);
		
		op=new ItemOption(NameOptionItem.LINH_KHI);
//		op.setValue(VALUE_TIEM_NANG_AN[colorAn]);
		op.setValue(Util5L.random(min, max));
		allOptionItem.put(op.idNameOption, op);
		
		op=new ItemOption(NameOptionItem.THAN_PHAP);
//		op.setValue(VALUE_TIEM_NANG_AN[colorAn]);
		op.setValue(Util5L.random(min, max));
		allOptionItem.put(op.idNameOption, op);
		// ran dom dong ky nang
		if(colorAn>0){// ko phai an trang
			int sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][0];
			if(MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][0]<MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][1]){
				if(Map.r.nextInt(100)<2){// chi co 2 % la xuat hien ty le max dong ky nang cho mau an hien tai
					sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][1];
				}
			}
			if(Map.isAdminTest&&p.isAdmin){
				sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][1];
				sloption=3;
			}
			// random dong ky nang, ty le ra dong tan cong la thap nhat, max + ky nang la 2 diem
//			System.out.println("");
//			System.out.println("SO LUONG OP KY NANG: "+sloption);
			if(sloption>=3){
//				op=new ItemOption(NameOptionItem.ADD_KY_NANG_ALL);
//				op.setValue(r.nextInt(100)<2?2:1);
//				allOptionItem.put(op.idNameOption, op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				allOptionItem.put(op.idNameOption, op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				allOptionItem.put(op.idNameOption, op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				allOptionItem.put(op.idNameOption, op);
				
			}else if(sloption>=2){
				Vector<ItemOption>oprandom=new Vector<ItemOption>();
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				oprandom.add(op);
//				allOptionItem.put(op.idNameOption, op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				oprandom.add(op);
//				allOptionItem.put(op.idNameOption, op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				oprandom.add(op);
//				allOptionItem.put(op.idNameOption, op);
				for(int i=0;i<sloption;i++){
					op=oprandom.remove(Map.r.nextInt(oprandom.size()));
					allOptionItem.put(op.idNameOption, op);
				}
			}
			else {// random ra cac dong
				Vector<ItemOption>allop=new Vector<ItemOption>();
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				allop.add(op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				allop.add(op);
				
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				allop.add(op);
				boolean isTc=false;
				for(int i=0;i<sloption;i++){
					int pc=Map.r.nextInt(100);
					if(pc<2&&!isTc){
						isTc=true;
						ItemOption option=allop.remove(allop.size()-1);
						allOptionItem.put(option.idNameOption,option);
					}else{
						if(isTc){
							ItemOption option=allop.remove(Map.r.nextInt(allop.size()));
							allOptionItem.put(option.idNameOption,option);
						}else{
							ItemOption option=allop.remove(Map.r.nextInt(allop.size()-1));
							allOptionItem.put(option.idNameOption,option);
						}
					}
				}
				
			}
			// random dong ngau nhien
			sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][2];
			
			if(MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][2]<MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3]){
				if(Map.r.nextInt(100)<2){// chi co 2 % la xuat hien ty le max dong ky nang cho mau an hien tai
					sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3];
				}else {
					int lim=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3]-MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][2];
					int j=lim-1;
//					System.out.println("CHEKC SO MAX DONG TIEP THEO: "+lim);
					for(int i=0;i<lim-1;i++){
						int pc=Map.r.nextInt(100);
						if(pc<20-(i*8)){
//							System.out.println("check: "+MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][2]+" >>> "+(MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3]-j));
							if(MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][2]<MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3]-j){
								sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3]-j;
								break;
							}else break;
						}
//						else System.out.println("TY LE KIEM TRAN: "+pc);
						j--;
					}
					
				}
			}
//			System.out.println("SO LUONG MAX DONG: "+sloption);
			if(Map.isAdminTest&&p.isAdmin){
				sloption=MIN_MAX_OPTION_KY_NANG_RANDOM[colorAn][3];
//				sloption=ID_OPTION_RANDOM_AN.length;
			}
//			System.out.println("SO LUONG OP RANDOM "+sloption);
			// lay ra duoc so luong
			Vector<Short>list_idOption=new Vector<Short>();
			Vector<Short>list_pc=new Vector<Short>();
			Vector<Short>list_valueMin=new Vector<Short>();
			Vector<Short>list_valuemax=new Vector<Short>();
			int indexrandom=colorAn;
			if(Map.r.nextInt(100)<2){
				indexrandom=4;
			}
			for(int i=0;i<INDEX_OPTION_RANDOM_COLOR[indexrandom].length;i++){
				list_idOption.add(ID_OPTION_RANDOM_AN[INDEX_OPTION_RANDOM_COLOR[indexrandom][i]]);
				list_pc.add(PC_OPTION_RANDOM[INDEX_OPTION_RANDOM_COLOR[indexrandom][i]]);
				list_valueMin.add(VALUE_MIN_OPITON_RANDOM[INDEX_OPTION_RANDOM_COLOR[indexrandom][i]]);
				list_valuemax.add(VALUE_MAX_OPITON_RANDOM[INDEX_OPTION_RANDOM_COLOR[indexrandom][i]]);
			}
			/*for(int i=0;i<ID_OPTION_RANDOM_AN.length;i++){
				list_idOption.add(ID_OPTION_RANDOM_AN[i]);
				list_pc.add(PC_OPTION_RANDOM[i]);
				list_valueMin.add(VALUE_MIN_OPITON_RANDOM[i]);
				list_valuemax.add(VALUE_MAX_OPITON_RANDOM[i]);
			}*/
			for(int i=0;i<sloption;i++){
				int index=Util5L.getIndexRandom(list_pc);
				if(index>-1){
					short idop=list_idOption.get(index);
					op=new ItemOption(idop);
					int vlmin=list_valueMin.get(index);
					int vlmax=list_valuemax.get(index);
					int delta=vlmax-vlmin;
					int oldMin=vlmin;
					vlmin+=delta*Item.HE_SO_MAU_AN[colorAn]/100;
					if(colorAn!=Item.COLOR_ORANGE){
						vlmax=oldMin+delta*Item.HE_SO_MAU[colorAn+1]/100;
						if(vlmax==vlmin){
							int dl=vlmin/10;
							if(dl<0)
								dl=1;
							vlmax=vlmin+vlmin/10;
						}
					}
//					System.out.println("GIA TRI MAX: "+colorAn+" >> "+vlmin+" >> "+vlmax);
					int value=Util5L.getRandomMinMax(vlmin,vlmax );
					op.setValue(value);
					allOptionItem.put(op.idNameOption,op);
					list_idOption.remove(index);
					list_pc.remove(index);
					list_valuemax.remove(index);
					list_valueMin.remove(index);
				}
			}
		}
		
		/*if(isThanhLongAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_ALL);
			op.setValue(diemKyNang);
			allOptionItem.put(op.idNameOption, op);
		}else if(isBachHoAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
			op.setValue(diemKyNang);
			allOptionItem.put(op.idNameOption, op);
		}else if(isChuTuocAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
			op.setValue(diemKyNang);
			allOptionItem.put(op.idNameOption, op);
		}else if(isHuyenVuAn()){
			op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
			op.setValue(diemKyNang);
			allOptionItem.put(op.idNameOption, op);
		}*/
	}
	public void fixAnCamThieuSkill(){
		if(isItemAn()){
			if(colorName==COLOR_ORANGE){
				ItemOption opCheck=getOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
				Vector<ItemOption>oprandom=new Vector<ItemOption>();
				ItemOption op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				if(opCheck==null)
				oprandom.add(op);
				
				opCheck=getOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				if(opCheck==null)
					oprandom.add(op);
				
				opCheck=getOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
				op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
				op.setValue(Map.r.nextInt(100)<2?2:1);
				if(opCheck==null)
					oprandom.add(op);
				
				if(oprandom.size()>1){// chi co 1 dong ky nang
					op=oprandom.remove(Map.r.nextInt(oprandom.size()));
					allOptionItem.put(op.idNameOption, op);
				}
			}
		}
	}
	public void createOptionAnFull(){
		if(!isItemAn())
			return;
		createOptionAtackBasic();
		int max=VALUE_TIEM_NANG_AN[colorName]+VALUE_TIEM_NANG_AN[colorName]*20/100;
		ItemOption op=new ItemOption(NameOptionItem.SINH_KHI);
		op.setValue(max);
		allOptionItem.put(op.idNameOption, op);
		op=new ItemOption(NameOptionItem.SUC_MANH);
		op.setValue(max);
		allOptionItem.put(op.idNameOption, op);
		op=new ItemOption(NameOptionItem.LINH_KHI);
		op.setValue(max);
		allOptionItem.put(op.idNameOption, op);
		op=new ItemOption(NameOptionItem.THAN_PHAP);
		op.setValue(max);
		allOptionItem.put(op.idNameOption, op);
		op=new ItemOption(NameOptionItem.ADD_KY_NANG_BI_DONG);
		op.setValue(2);
		allOptionItem.put(op.idNameOption, op);
		op=new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
		op.setValue(2);
		allOptionItem.put(op.idNameOption, op);
		op=new ItemOption(NameOptionItem.ADD_KY_NANG_TAN_CONG);
		op.setValue(2);
		allOptionItem.put(op.idNameOption, op);
		for(int i = 0;i<ID_OPTION_RANDOM_AN.length;i++){
			op = new ItemOption(ID_OPTION_RANDOM_AN[i]);
			int vlmin = VALUE_MAX_OPITON_RANDOM[i];
			int vlmax = VALUE_MAX_OPITON_RANDOM[i];
			int delta=vlmax-vlmin;
			int oldMin=vlmin;
			vlmin+=delta*Item.HE_SO_MAU_AN[colorName]/100;
			if(colorName!=Item.COLOR_ORANGE){
				vlmax=oldMin+delta*Item.HE_SO_MAU[colorName+1]/100;
				if(vlmax==vlmin){
					int dl=vlmin/10;
					if(dl<0)
						dl=1;
					vlmax=vlmin+vlmin/10;
				}
			}
			int value=Util5L.getRandomMinMax(vlmin,vlmax );
			op.setValue(value);
			allOptionItem.put(op.idNameOption,op);
		}
	}
	@Override
	public boolean isItemEvent() {// nhung item event ko dc giao dich thi set vao cho nay
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_KY_TU||/*Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_NL_GS||*/Map.All_ITEM_TEMPLATE.get(idTemplate).type==51
				|| Map.All_ITEM_TEMPLATE.get(idTemplate).type==33 || isNguyenlieuGS();
	}
	@Override
	public boolean isHopQuaHalloween() {
		return idTemplate == ItemTemplate.BI_MA;
	}
	@Override
	public boolean isKeoHalloween() {
		return idTemplate == ItemTemplate.KEO_HALLOWEEN;
	}
	@Override
	public boolean isPet() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_PET_HALLOWEEN;
	}
	public boolean isItemThoiTrangVuKhi(){
		return getItemTemplate().isItemThoiTrangVuKhi();
	}
	@Override
	public boolean isItemThoiTrang() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_ITEM_THOI_TRANG;
	}
	@Override
	public boolean isItemHead() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_ITEM_HEAD;
	}
	public boolean isRuongDaiTuong(){
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate==ItemTemplate.RUONG_DAI_TUONG;
	}
	@Override
	public boolean isRuongCT() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type==TYPE_RUONG_CT;
	}
	@Override
	public boolean isHoaGS() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.HOA_GIANG_SINH;
	}
	public boolean isHoaHong() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.HOA_HONG;
	}
	@Override
	public boolean isNguyenlieuGS() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_NL_GS;
	}
	@Override
	public boolean isHopQuaGS() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.HOPQUA_HOA_GS;
	}
	@Override
	public boolean isHopQuaNoel() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.HOP_QUA_GIANG_SINH;
	}
	@Override
	public byte getLoaiManhAn() {
		/*if(idTemplate == ItemTemplate.MANH_AN_BH_1_WHITE || idTemplate == ItemTemplate.MANH_AN_CT_1_WHITE || 
			idTemplate == ItemTemplate.MANH_AN_HV_1_WHITE || idTemplate == ItemTemplate.MANH_AN_TL_1_WHITE)
			return 1;
		else if(idTemplate == ItemTemplate.MANH_AN_BH_2_WHITE || idTemplate == ItemTemplate.MANH_AN_CT_2_WHITE ||
				idTemplate == ItemTemplate.MANH_AN_HV_2_WHITE || idTemplate == ItemTemplate.MANH_AN_TL_2_WHITE)
			return 2;
		else if(idTemplate == ItemTemplate.MANH_AN_BH_3_WHITE || idTemplate == ItemTemplate.MANH_AN_CT_3_WHITE ||
				idTemplate == ItemTemplate.MANH_AN_HV_3_WHITE || idTemplate == ItemTemplate.MANH_AN_TL_3_WHITE)
			return 3;
		else if(idTemplate == ItemTemplate.MANH_AN_BH_4_WHITE || idTemplate == ItemTemplate.MANH_AN_CT_4_WHITE ||
				idTemplate == ItemTemplate.MANH_AN_HV_4_WHITE || idTemplate == ItemTemplate.MANH_AN_TL_4_WHITE)
			return 4;
		else if(idTemplate == ItemTemplate.MANH_AN_BH_5_WHITE || idTemplate == ItemTemplate.MANH_AN_CT_5_WHITE ||
				idTemplate == ItemTemplate.MANH_AN_HV_5_WHITE || idTemplate == ItemTemplate.MANH_AN_TL_5_WHITE)
			return 5;
		else if(idTemplate == ItemTemplate.MANH_AN_BH_6_WHITE || idTemplate == ItemTemplate.MANH_AN_CT_6_WHITE ||
				idTemplate == ItemTemplate.MANH_AN_HV_6_WHITE || idTemplate == ItemTemplate.MANH_AN_TL_6_WHITE)
			return 6;*/
		return -1;
	}
	@Override
	public boolean isKieuAn(byte kieuan) {//
		if (kieuan == 0) {
			/*if (idTemplate >= 472 && idTemplate <= 477)
				return true;*/
			return isManhAnHuyenVu();
		} // manh an huyen vu
		else if (kieuan == 1) {
//			if (idTemplate >= 478 && idTemplate <= 483)
//				return true;
			return isManhAnThanhLong();
		} // manh an thanh long
		else if (kieuan == 2) {
//			if (idTemplate >= 484 && idTemplate <= 489)
//				return true;
			return isManhAnBachHo();
		} // manh an bach ho
		else if (kieuan == 3) {
//			if (idTemplate >= 490 && idTemplate <= 495)
//				return true;
			return isManhAnChuTuoc();
		} // manh an chu tuoc
		return false;
	}
	@Override
	public int getCattalory() {
		if(getItemTemplate().type==TYPE_ITEM_CT || isPotion()||isHuyenTinh())
			return CAT_POTION;
		return super.getCattalory();
	}
	public void setTimeHetHan(long time){
		timeHetHan = time;
	}
	public void setTime2Upgrade(long time){
		time2Upgrade = time;
	}
	public void setTimeVut(long time){
		timeVut = time;
	}
	public void setTimeMoRuong(long time){
		timeMoRuong = time;
	}
	@Override
	public boolean isManhAnThanhLong() {
		return idTemplate>=ItemTemplate.MANH_AN_TL_1_WHITE&&idTemplate<=ItemTemplate.MANH_AN_TL_6_WHITE
				||idTemplate==ItemTemplate.MANH_AN_TL_1_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_2_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_3_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_4_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_5_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_6_BLUE
				||idTemplate==ItemTemplate.MANH_AN_TL_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_6_YELLOW
				||idTemplate==ItemTemplate.MANH_AN_TL_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_6_VIOLET
				||idTemplate==ItemTemplate.MANH_AN_TL_1_OGRANGE||idTemplate==ItemTemplate.MANH_AN_TL_2_OGRANGE||idTemplate==ItemTemplate.MANH_AN_TL_3_OGRANGE||idTemplate==ItemTemplate.MANH_AN_TL_4_OGRANGE||idTemplate==ItemTemplate.MANH_AN_TL_5_OGRANGE||idTemplate==ItemTemplate.MANH_AN_TL_6_OGRANGE
				;
	}
	@Override
	public boolean isManhAnBachHo() {
		return idTemplate>=ItemTemplate.MANH_AN_BH_1_WHITE&&idTemplate<=ItemTemplate.MANH_AN_BH_6_WHITE
				||idTemplate==ItemTemplate.MANH_AN_BH_1_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_2_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_3_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_4_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_5_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_6_BLUE
				||idTemplate==ItemTemplate.MANH_AN_BH_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_6_YELLOW
				||idTemplate==ItemTemplate.MANH_AN_BH_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_6_VIOLET
				||idTemplate==ItemTemplate.MANH_AN_BH_1_OGRANGE||idTemplate==ItemTemplate.MANH_AN_BH_2_OGRANGE||idTemplate==ItemTemplate.MANH_AN_BH_3_OGRANGE||idTemplate==ItemTemplate.MANH_AN_BH_4_OGRANGE||idTemplate==ItemTemplate.MANH_AN_BH_5_OGRANGE||idTemplate==ItemTemplate.MANH_AN_BH_6_OGRANGE
				;
	}
	@Override
	public boolean isManhAnChuTuoc() {
		return idTemplate>=ItemTemplate.MANH_AN_CT_1_WHITE&&idTemplate<=ItemTemplate.MANH_AN_CT_6_WHITE
				||idTemplate==ItemTemplate.MANH_AN_CT_1_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_2_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_3_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_4_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_5_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_6_BLUE
				||idTemplate==ItemTemplate.MANH_AN_CT_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_6_YELLOW
				||idTemplate==ItemTemplate.MANH_AN_CT_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_6_VIOLET
				||idTemplate==ItemTemplate.MANH_AN_CT_1_OGRANGE||idTemplate==ItemTemplate.MANH_AN_CT_2_OGRANGE||idTemplate==ItemTemplate.MANH_AN_CT_3_OGRANGE||idTemplate==ItemTemplate.MANH_AN_CT_4_OGRANGE||idTemplate==ItemTemplate.MANH_AN_CT_5_OGRANGE||idTemplate==ItemTemplate.MANH_AN_CT_6_OGRANGE
				;
	}
	@Override
	public boolean isManhAnHuyenVu() {
		return idTemplate>=ItemTemplate.MANH_AN_HV_1_WHITE&&idTemplate<=ItemTemplate.MANH_AN_HV_6_WHITE
				||idTemplate==ItemTemplate.MANH_AN_HV_1_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_2_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_3_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_4_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_5_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_6_BLUE
				||idTemplate==ItemTemplate.MANH_AN_HV_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_6_YELLOW
				||idTemplate==ItemTemplate.MANH_AN_HV_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_6_VIOLET
				||idTemplate==ItemTemplate.MANH_AN_HV_1_OGRANGE||idTemplate==ItemTemplate.MANH_AN_HV_2_OGRANGE||idTemplate==ItemTemplate.MANH_AN_HV_3_OGRANGE||idTemplate==ItemTemplate.MANH_AN_HV_4_OGRANGE||idTemplate==ItemTemplate.MANH_AN_HV_5_OGRANGE||idTemplate==ItemTemplate.MANH_AN_HV_6_OGRANGE
				;
	}
	public short chuyenIDManhHVBug(){
		if(idTemplate==ItemTemplate.MANH_AN_HV_1_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_1_OGRANGE)
			return ItemTemplate.MANH_AN_HV_1_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_HV_2_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_2_OGRANGE)
			return ItemTemplate.MANH_AN_HV_2_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_HV_3_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_3_OGRANGE)
			return ItemTemplate.MANH_AN_HV_3_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_HV_4_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_4_OGRANGE)
			return ItemTemplate.MANH_AN_HV_4_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_HV_5_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_5_OGRANGE)
			return ItemTemplate.MANH_AN_HV_5_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_HV_6_BLUE||idTemplate==ItemTemplate.MANH_AN_HV_6_YELLOW||idTemplate==ItemTemplate.MANH_AN_HV_6_VIOLET||idTemplate==ItemTemplate.MANH_AN_HV_6_OGRANGE)
			return ItemTemplate.MANH_AN_HV_2_WHITE;
		return idTemplate;
	}
	public short chuyenIDManhTLBug(){
		if(idTemplate==ItemTemplate.MANH_AN_TL_1_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_1_OGRANGE)
			return ItemTemplate.MANH_AN_TL_1_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_TL_2_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_2_OGRANGE)
			return ItemTemplate.MANH_AN_TL_2_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_TL_3_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_3_OGRANGE)
			return ItemTemplate.MANH_AN_TL_3_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_TL_4_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_4_OGRANGE)
			return ItemTemplate.MANH_AN_TL_4_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_TL_5_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_5_OGRANGE)
			return ItemTemplate.MANH_AN_TL_5_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_TL_6_BLUE||idTemplate==ItemTemplate.MANH_AN_TL_6_YELLOW||idTemplate==ItemTemplate.MANH_AN_TL_6_VIOLET||idTemplate==ItemTemplate.MANH_AN_TL_6_OGRANGE)
			return ItemTemplate.MANH_AN_TL_2_WHITE;
		return idTemplate;
	}
	public short chuyenIDManhCTBug(){
		if(idTemplate==ItemTemplate.MANH_AN_CT_1_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_1_OGRANGE)
			return ItemTemplate.MANH_AN_CT_1_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_CT_2_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_2_OGRANGE)
			return ItemTemplate.MANH_AN_CT_2_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_CT_3_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_3_OGRANGE)
			return ItemTemplate.MANH_AN_CT_3_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_CT_4_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_4_OGRANGE)
			return ItemTemplate.MANH_AN_CT_4_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_CT_5_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_5_OGRANGE)
			return ItemTemplate.MANH_AN_CT_5_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_CT_6_BLUE||idTemplate==ItemTemplate.MANH_AN_CT_6_YELLOW||idTemplate==ItemTemplate.MANH_AN_CT_6_VIOLET||idTemplate==ItemTemplate.MANH_AN_CT_6_OGRANGE)
			return ItemTemplate.MANH_AN_CT_2_WHITE;
		return idTemplate;
	}
	public short chuyenIDManhBHBug(){
		if(idTemplate==ItemTemplate.MANH_AN_BH_1_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_1_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_1_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_1_OGRANGE)
			return ItemTemplate.MANH_AN_BH_1_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_BH_2_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_2_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_2_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_2_OGRANGE)
			return ItemTemplate.MANH_AN_BH_2_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_BH_3_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_3_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_3_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_3_OGRANGE)
			return ItemTemplate.MANH_AN_BH_3_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_BH_4_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_4_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_4_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_4_OGRANGE)
			return ItemTemplate.MANH_AN_BH_4_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_BH_5_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_5_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_5_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_5_OGRANGE)
			return ItemTemplate.MANH_AN_BH_5_WHITE;
		if(idTemplate==ItemTemplate.MANH_AN_BH_6_BLUE||idTemplate==ItemTemplate.MANH_AN_BH_6_YELLOW||idTemplate==ItemTemplate.MANH_AN_BH_6_VIOLET||idTemplate==ItemTemplate.MANH_AN_BH_6_OGRANGE)
			return ItemTemplate.MANH_AN_BH_2_WHITE;
		return idTemplate;
	}
	@Override
	public byte getLevelDaChuyenHoa() {
		if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.DA_CHUYEN_HOA_1)
			return 2;
		else if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.DA_CHUYEN_HOA_2)
			return 1;
		else if(Map.All_ITEM_TEMPLATE.get(idTemplate).idTemplate == ItemTemplate.DA_CHUYEN_HOA_3)
			return 0;
		return -1;
	}
	@Override
	public boolean isNglGhepPhiPhong() {
		return getItemTemplate().type == TYPE_GHEP_PHI_PHONG;
	}
	@Override
	public boolean isNglNangCapPhiPhong() {
		return getItemTemplate().type == TYPE_UPGRADE_PHI_PHONG;
	}
	@Override
	public boolean isPhiPhong() {
		return getItemTemplate().type == TYPE_PHI_PHONG;
	}
	@Override
	public boolean isThuocNhuomPP() {
		return getIdTemplate() >= 734 && getIdTemplate() <= 738; 
	}
	@Override
	public boolean isLuaPP() {
		return getIdTemplate() >= 739 && getIdTemplate() <= 743;
	}
	@Override
	public boolean isDaMemPP() {
		return getIdTemplate() >= 749 && getIdTemplate() <= 753;
	}
	@Override
	public boolean isChiPP() {
		return getIdTemplate() >= 744 && getIdTemplate() <= 748;
	}
	@Override
	public boolean isKimPP() {
		return getIdTemplate() >= 754 && getIdTemplate() <= 758;
	}
	@Override
	public boolean isLongThuPP() {
		return getIdTemplate() >= 759 && getIdTemplate() <= 763;
	}
	
	public static byte OPTION_MAC_DINH_PP[][] = { 
		{ NameOptionItem.SINH_LUC, NameOptionItem.NOI_LUC},
		{ NameOptionItem.NE_TRANH,NameOptionItem.CHINH_XAC,NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI},
		{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
		{ NameOptionItem.HOA_SAT_PC,NameOptionItem.THUY_SAT_PC,NameOptionItem.SAT_THUONG_VAT_LY_PC,
					NameOptionItem.DOC_SAT_PC,NameOptionItem.THO_SAT_PC},
		{ NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,NameOptionItem.HOI_NOI_LUC}
	};
	public static byte PC_OPTION_PP[][] = {
		{100,100,100,100,100},
		{30,40,50,60,70},
		{3,5,10,40,50},
		{0,1,5,25,50},
		{0,0,0,5,35}
	};
	byte[]SO_LUONG_OPTION_PP = {5,6,7,8,9,10,11,12,13,14,15};
	int [][]PCfor_sodong_PP    = {
			{1000,700,200,200,0,0,0,0,0,0,0},
			{1000,700,250,250,0,0,0,0,0,0,0},
			{600,500,1000,900,400,350,100,0,0,0,0},
			{0,0,0,0,0,1000,500,100,90,60,40},
			{0,0,0,0,0,1000,500,100,100,50,20}
	};
	private String getPhiPhongProperty(){
		if(isPhiPhong()){
			int heso = 4;
			if(getOption(NameOptionItem.TIME_TO_UPGRADE)!=null)
				heso++;
			if(getOption(NameOptionItem.SO_LAN_MO_KHOA)!=null)
				heso++;
//			System.err.println(getAllOption().size()+","+heso+" ,tong option "+(getAllOption().size() - heso + sloption)+" so option an "+sloption);
			if(getAllOption().size() - heso + sloption < 7)
				return "";
			else if(getAllOption().size() - heso + sloption < 9)
				return " [Cường Hóa]";
			else if(getAllOption().size() - heso + sloption < 11)
				return " [Tuyệt Phẩm]";
			else if(getAllOption().size() - heso + sloption < 13)
				return " [Hoàn Mỹ]";
			else return " [Vô Cực]";
		}
		return "";
	}
	public void reGenValueOptionPP(){
		try {
			for (ItemOption op : allOptionItem.values()) {
				if(op.idNameOption!=NameOptionItem.BAO_KICH){
					setItemOptionforPhiPhong(op);
				}
			}
			
		} catch (Exception e) {
		}
	}
	public void reGenValueOptionBoQuaDonDanh(){
		ItemOption op = getOption(NameOptionItem.KHANG_1_DON_DANH);
		if(op!=null){
			allOptionItem.remove(NameOptionItem.KHANG_1_DON_DANH);
			op = new ItemOption(NameOptionItem.KHANG_1_DON_DANH);
			setItemOptionforPhiPhong(op);
			return;
		}
		op = getOption(NameOptionItem.KHANG_1_DON_DANH_UNAVAILABLE);
		if(op!=null){
			allOptionItem.remove(NameOptionItem.KHANG_1_DON_DANH_UNAVAILABLE);
			op = new ItemOption(NameOptionItem.KHANG_1_DON_DANH);
			setItemOptionforPhiPhong(op);
		}
	}
	public void createOptionPhiPhong(byte colorPP,Char p) {
		if(!isPhiPhong())
			return;
		createOptionAtackBasic();
		// set so luong option cho phi phong
		byte sl = SO_LUONG_OPTION_PP[Util5L.getIndexRandom(PCfor_sodong_PP[colorPP])];
//		System.out.println("so dong an "+sl);
		/*if(p.isAdmin){
			if(colorName < COLOR_YELLOW)
				sl = 11;
			else sl = 15;
		}*/
		ItemOption op = null;
		op = new ItemOption(NameOptionItem.BAO_KICH,100,0);
		allOptionItem.put(op.idNameOption, op);
		
		op = new ItemOption(NameOptionItem.TANG_ST_CO_BAN_PC);
		setItemOptionforPhiPhong(op);
		op = new ItemOption(NameOptionItem.SINH_LUC);
		setItemOptionforPhiPhong(op);
		op = new ItemOption(NameOptionItem.NOI_LUC);
		setItemOptionforPhiPhong(op);
		
//		op = new ItemOption(NameOptionItem.TRIET_TIEU_HP_QUAI_BY_LV);
//		op.setValue(10);
//		allOptionItem.put(op.idNameOption, op);
//		byte listoption[][] = OPTION_MAC_DINH_PP;
//		byte listPCNormalItem[][] = PC_OPTION_PP;
//		byte count = 0;
//		for (int i = 0; i < listoption.length; i++) {
//			int rd1 = Map.r.nextInt(100);
//			byte arrOption[] = listoption[i];
//			byte normalOption[] = listPCNormalItem[i];
//			int index = Map.r.nextInt(arrOption.length);//
//			if (rd1 < normalOption[colorPP]) {
//				op = new ItemOption(arrOption[index]);
//				setItemOptionInfo(op, index, arrOption,false);
//				count++;
//			}
//		}
		sloption = sl;
	}
	@Override
	public byte getsloption() {
		return sloption;
	}
	@Override
	public void setsloption(byte sloption) {
		this.sloption = sloption;
	}
	
	public static short OPTION_SPECIAL_PP[] = {
		NameOptionItem.GIAM_ST_BY_HP_LOST_UNAVAILABLE,
		NameOptionItem.HOANG_LOAN_UNAVAILABLE,
		NameOptionItem.BOC_PHA_UNAVAILABLE,
		NameOptionItem.TROI_UNAVAILABLE,
		NameOptionItem.BO_QUA_NE_TRANH_UNAVAILABLE,
		NameOptionItem.KHANG_1_DON_DANH_UNAVAILABLE,
		NameOptionItem.TANG_DI_CHUYEN_KHI_ATTACK_UNAVAILABLE,
		NameOptionItem.TANG_HINH_MAU_UNDER_50_UNAVAILABLE
	};
	private static byte MAX_LV_PP = 32;
	@Override
	public void upgradePhiPhong(Char p) {
		level+=2;
		if(level>85)
			level = 85;
		Database.instance.saveOrtherLog("", p.charname,  getName()+"_"+getInfoSave(), "tuppp");
		getAllOption().remove(NameOptionItem.TIME_TO_UPGRADE);
		setPlus(getPlus()+1);
		if(getPlus() % 5 == 0 || getPlus() == 32)
			nRandom++;
		if(getPlus() == 16 /*|| getPlus() == 21*/|| getPlus() == 32){
			idTemplate = getItemTemplate().iditemUp;
		}
		if(getPlus() >= 5 && getAllNguyenLieuCaiTaoPP().size() == 0)
			genNguyenLieuCaiTaoPP();
//		Random r=new Random(System.currentTimeMillis());
		if(getPlus() == MAX_LV_PP/* || p.isAdmin*/){
			if(sloption > 0){
				haveSpecialOptionPhiPhong();
				int temp = sloption;
				for(int i = 0;i<temp;i++){
					setNormalOptionPhiPhong();
					sloption--;
				}
			}
		}else{
			int lvXuatHienOption = MAX_LV_PP/getTongOption();
			if(MAX_LV_PP % getTongOption() != 0)
				lvXuatHienOption+=1;
			if(getPlus() % lvXuatHienOption == 0 || fixDongPhiPhong()){
				if(sloption > 1){
					if(Map.r.nextInt(1000)<5 || p.isAdmin){
						if(!haveSpecialOptionPhiPhong())
							return;
					}
					setNormalOptionPhiPhong();
					sloption--;
				}else if(sloption == 1){
					if (Map.r.nextInt(1000) < 5)
						if(haveSpecialOptionPhiPhong()){
							setNormalOptionPhiPhong();
							sloption=0;
						}
				}
			}
		}
		Database.instance.saveOrtherLog("", p.charname, getName()+"_"+getInfoSave(), "suppp");		
	}
	
	public static void getValuePhiPhong(int level,boolean isMax){
		ItemOption op = null;
		for(int i = 0;i<OPTION_PP_BY_COLOR.length;i++){
			System.err.println("Option Color "+i+":");
			for(int j = 0; j < OPTION_PP_BY_COLOR[i].length;j++){
				for(int k = 0; k < OPTION_PP_BY_COLOR[i][j].length;k++){
					op = new ItemOption(OPTION_PP_BY_COLOR[i][j][k]);
					int indexCheck=level/10-1;
					NameOptionItem name = NameOptionItem.ALL_NAME_OPTION_ITEM.get(op.idNameOption);
//					op.value = name.genValue(false, isMax, level,i);
					
					System.out.println(op.getNameOption()+" "+name.valueMin[indexCheck]+" "+name.valueMax[indexCheck]);
				}
			}
		}
	}
	public static short OPTION_PP_KO_TAC_DUNG[]={
//		NameOptionItem.HOA_SAT_PC,NameOptionItem.THUY_SAT_PC,NameOptionItem.SAT_THUONG_VAT_LY_PC,NameOptionItem.DOC_SAT_PC,NameOptionItem.THO_SAT_PC,
		NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
		NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC
	};
	public static short OPTION_PP_BY_COLOR[][][] = {
		{
			{ NameOptionItem.NE_TRANH,NameOptionItem.CHINH_XAC},
			{ NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI},
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.ST_DANH_QUAI_DONG_VAT,NameOptionItem.ST_DANH_QUAI_THUC_VAT,NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH,NameOptionItem.ST_DANH_QUAI_TINH_ANH}
		},
		{
			{ NameOptionItem.NE_TRANH,NameOptionItem.CHINH_XAC},
			{ NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI},
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.ST_DANH_QUAI_DONG_VAT,NameOptionItem.ST_DANH_QUAI_THUC_VAT,NameOptionItem.ST_DANH_QUAI_NGUOI,
					NameOptionItem.ST_DANH_QUAI_THU_LINH,NameOptionItem.ST_DANH_QUAI_TINH_ANH}
		},
		{
			{ NameOptionItem.NE_TRANH,NameOptionItem.CHINH_XAC},
			{ NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI},
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.HOA_SAT_PC,NameOptionItem.THUY_SAT_PC,NameOptionItem.SAT_THUONG_VAT_LY_PC,NameOptionItem.DOC_SAT_PC,NameOptionItem.THO_SAT_PC},
			{ NameOptionItem.ST_DANH_QUAI_DONG_VAT,NameOptionItem.ST_DANH_QUAI_THUC_VAT,NameOptionItem.ST_DANH_QUAI_NGUOI,
				NameOptionItem.ST_DANH_QUAI_THU_LINH,NameOptionItem.ST_DANH_QUAI_TINH_ANH}
		},
		{	
			{ NameOptionItem.NE_TRANH,NameOptionItem.CHINH_XAC},
			{ NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI},
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.HOA_SAT_PC,NameOptionItem.THUY_SAT_PC,NameOptionItem.SAT_THUONG_VAT_LY_PC,NameOptionItem.DOC_SAT_PC,NameOptionItem.THO_SAT_PC},
			{ NameOptionItem.HUT_SL_QUAI,NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,NameOptionItem.HOI_NOI_LUC,NameOptionItem.DANH_LAN},
			{ NameOptionItem.ST_DANH_QUAI_DONG_VAT,NameOptionItem.ST_DANH_QUAI_THUC_VAT,NameOptionItem.ST_DANH_QUAI_NGUOI,
				NameOptionItem.ST_DANH_QUAI_THU_LINH,NameOptionItem.ST_DANH_QUAI_TINH_ANH}
		},
		{	
			{ NameOptionItem.NE_TRANH,NameOptionItem.CHINH_XAC},
			{ NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI},
			{ NameOptionItem.KHANG_HOA_PC, NameOptionItem.KHANG_THUY_PC, NameOptionItem.KHANG_THO_PC,
				NameOptionItem.KHANG_DOC_PC, NameOptionItem.KHANG_VAT_LY_PC },
			{ NameOptionItem.HOA_SAT_PC,NameOptionItem.THUY_SAT_PC,NameOptionItem.SAT_THUONG_VAT_LY_PC,NameOptionItem.DOC_SAT_PC,NameOptionItem.THO_SAT_PC},
			{ NameOptionItem.HUT_SL_QUAI,NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC,NameOptionItem.DANH_LAN,NameOptionItem.HOI_NOI_LUC},
			{ NameOptionItem.HOI_MP_PC,NameOptionItem.KHANG_ST_QUAI_PC,NameOptionItem.SINH_LUC_PC,NameOptionItem.NOI_LUC_PC,NameOptionItem.XUYEN_GIAP,
				NameOptionItem.KHANG_ST_BOSS_PC,NameOptionItem.TANG_ST_QUAI_PC
			},
			{ NameOptionItem.ST_DANH_QUAI_DONG_VAT,NameOptionItem.ST_DANH_QUAI_THUC_VAT,NameOptionItem.ST_DANH_QUAI_NGUOI,
				NameOptionItem.ST_DANH_QUAI_THU_LINH,NameOptionItem.ST_DANH_QUAI_TINH_ANH}
		}
	};
	
	private static int PC_Gr_Option[][][] = {
		{
			{50,30,20,15},
			{40,35,25,10},
			{35,30,20,15,10},
			{30,25,25,20,15,10},
			{15,30,30,15,15,10,10}
		},
		{
			{50,0,20,15},
			{40,0,25,10},
			{35,0,20,15,10},
			{30,0,25,20,15,10},
			{15,0,30,15,15,10,10}
		}
	};
	private void setNormalOptionPhiPhong(){
		short optionTN[] = {NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI};
		byte sodongTNhientai = 0;
		for(int i = 0;i<optionTN.length;i++){
			if(getOption(optionTN[i])!=null)
				sodongTNhientai++;
		}
		int indexGroupOption = 0;
		byte temp =0;
		if(sodongTNhientai < soDongTiemNangCoThe())
			indexGroupOption = Util5L.getIndexRandom(PC_Gr_Option[0][colorName]);
		else{ 
			indexGroupOption = Util5L.getIndexRandom(PC_Gr_Option[1][colorName]);
			temp = 1;
		}
		short idOption = getRandomOption(OPTION_PP_BY_COLOR[colorName][indexGroupOption]);
		if(getOption(idOption) == null){
			ItemOption op = new ItemOption(idOption);
			setItemOptionforPhiPhong(op);
		}else{
			Vector<Vector<Short>>alloption=new Vector<Vector<Short>>();
			for(int i=0;i<OPTION_PP_BY_COLOR[colorName].length;i++){
				Vector<Short>op=new Vector<Short>();
				for(int j=0;j<OPTION_PP_BY_COLOR[colorName][i].length;j++){
					if(getOption(OPTION_PP_BY_COLOR[colorName][i][j])==null){
						if(temp == 1){
							if(i != 1)
								op.add(OPTION_PP_BY_COLOR[colorName][i][j]);
						}else
							op.add(OPTION_PP_BY_COLOR[colorName][i][j]);
					}
				}
				if(op.size()>0)
					alloption.add(op);
			}
			if(alloption.size()>0){
				int tyle[]=new int[alloption.size()];
				for(int i=0;i<alloption.size();i++){
					tyle[i]=PC_Gr_Option[temp][colorName][i];
				}
				indexGroupOption = Util5L.getIndexRandom(tyle);
				Vector<Short>opp=alloption.get(indexGroupOption);
				idOption=opp.get(Map.r.nextInt(opp.size()));
				ItemOption op = new ItemOption(idOption);
				setItemOptionforPhiPhong(op);
			}
		}
	}
	private boolean haveSpecialOptionPhiPhong(){
//		if(colorName < COLOR_VIOLET)
//			return true;
		for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
			if(getOption(OPTION_SPECIAL_PP[i])!=null)
				return true;
			if(getOption(OPTION_SPECIAL_PP_AVAILABLE[i])!=null)
				return true;
		}
		ItemOption op = new ItemOption(OPTION_SPECIAL_PP[Map.r.nextInt(OPTION_SPECIAL_PP.length)]);
//		System.out.println(op.getIDname()+" name option item");
		setItemOptionforPhiPhong(op);
		sloption--;
		return false;
	}
	
	public void setItemOptionforPhiPhong(ItemOption op) {
		int indexCheck=60/10 - 1;
		NameOptionItem name = NameOptionItem.ALL_NAME_OPTION_ITEM.get(op.idNameOption);
		op.value = name.genValuePP(false, false, 60,colorName);
		if (NameOptionItem.isOptionMinMax(name.id)) {
			int value = op.value;
			op.value = value - value * 10 / 100;
			if (op.value <= 0)
				op.value = 1;
			op.value2 = value + value * 10 / 100;
			if (op.value2 <= 0)
				op.value2 = 1;
			if(indexCheck>0){
				if(op.value<name.valueMin[indexCheck]){
					op.value=name.valueMin[indexCheck];
				}
				if(op.value2<name.valueMax[indexCheck]){
					op.value2=name.valueMax[indexCheck];
				}
			}
		}
		if (NameOptionItem.isOptionSameType(name.id)) {
			op.value = name.valueMin[level / 10];
			op.value2 = name.valueMax[level / 10];
		}
		if(!NameOptionItem.isTime(name.id)){
			op.value += (op.value * (HE_SO_MAU_PP[colorName] * Char.PC_UP) / Char.PC_DIV);
			op.value2 += (op.value2 * (HE_SO_MAU_PP[colorName] * Char.PC_UP) / Char.PC_DIV);
		}else{
			op.value*=1000;
			op.value2*=1000;
		}
		allOptionItem.put(op.idNameOption, op);
	}
	private short getRandomOption(short[]listOption){
		short idOption = -1;
//		Random r=new Random(System.currentTimeMillis());
		idOption = listOption[Map.r.nextInt(listOption.length)];
		Vector<Short> vOption = new Vector<Short>();
		if(getOption(idOption) != null){
			for(int i = 0;i< listOption.length;i++){
				if(listOption[i] != idOption)
					vOption.add(listOption[i]);
			}
			return vOption.get(Map.r.nextInt(vOption.size()));
		}
		return idOption;
	}
	@Override
	public boolean isPhiPhongChuaGiamDinh(){
		if(isPhiPhong())
			for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
				if(getOption(OPTION_SPECIAL_PP[i])!=null)
					return true;
			}
		return false;
	}
	public static short OPTION_SPECIAL_PP_AVAILABLE[] = {
		NameOptionItem.GIAM_ST_BY_HP_LOST,
		NameOptionItem.HOANG_LOAN,
		NameOptionItem.BOC_PHA,
		NameOptionItem.TROI,
		NameOptionItem.BO_QUA_NE_TRANH,
		NameOptionItem.KHANG_1_DON_DANH,
		NameOptionItem.TANG_DI_CHUYEN_KHI_ATTACK,
		NameOptionItem.TANG_HINH_MAU_UNDER_50
	};
	@Override
	public void giamdinhphiphong() {
		for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
			if(getOption(OPTION_SPECIAL_PP[i])!=null){
				ItemOption op = new ItemOption(OPTION_SPECIAL_PP_AVAILABLE[i],getOption(OPTION_SPECIAL_PP[i]).getValue(),getOption(OPTION_SPECIAL_PP[i]).getValue2());
				allOptionItem.put(op.idNameOption, op);
				allOptionItem.remove(OPTION_SPECIAL_PP[i]);
				break;
			}
				
		}
	}
	@Override
	public boolean isQuaHoangKim() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_QUA_HOANG_KIM;
	}
	@Override
	public boolean isBaoLiXi() {
		return getIdTemplate() == ItemTemplate.BAO_LI_XI;
	}
	@Override
	public boolean isRuongPP() {
		return getIdTemplate() == ItemTemplate.RUONG_LUC_BAO;
	}
	@Override
	public boolean isThucAnPet() {
		return getItemTemplate().type == TYPE_THUC_AN_PET ||  getIdTemplate() == ItemTemplate.THUC_AN_THAO_DUOC ||
				 getIdTemplate() == ItemTemplate.THUC_AN_CON_TRUNG || getIdTemplate() == ItemTemplate.THUC_AN_THIT ;
	}
	@Override
	public boolean isPetAttack(){
		return getItemTemplate().type==TYPE_PET_HALLOWEEN && getItemTemplate().idPart >= 140;
	}
	@Override
	public boolean isThucAnSucKhoePet() {
		return getItemTemplate().type == TYPE_THUC_AN_PET;
	}
	@Override
	public boolean isCuuViHo() {
		return idTemplate==ItemTemplate.PET_CUU_VI_HO;
	}
	@Override
	public boolean isTieuTuyetLong() {
		return idTemplate==ItemTemplate.TIEU_TUYET_LONG;
	}
	@Override
	public boolean isChuotTuyet() {
		return idTemplate==ItemTemplate.PET_CHUOT_TUYET;
	}
	public void createOptionPet(){
		if(!isPetAttack()&&!isChuotTuyet()){
			return;
		}
		createOptionAtackBasic();
		pet = new Pet();
		pet.getOptionPet(this);
		pet.initOption(this);
	}
	@Override
	public boolean isDayThung() {
		return getIdTemplate() == ItemTemplate.DAY_THUNG;
	}
	private int getTongOption(){
		int heso = 4;
		if(getOption(NameOptionItem.TIME_TO_UPGRADE)!=null)
			heso++;
		if(getOption(NameOptionItem.SO_LAN_MO_KHOA)!=null)
			heso++;
		return getAllOption().size() - heso + sloption; 
	}
	@Override
	public boolean isNguyenLieuBang() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_NGUYEN_LIEU_BANG || idTemplate==ItemTemplate.NGOC_LUC_BAO ;
	}
	public boolean isManhBanDo(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_1||idTemplate==ItemTemplate.MANH_BAN_DO_2||idTemplate==ItemTemplate.MANH_BAN_DO_3||idTemplate==ItemTemplate.MANH_BAN_DO_4;
	}
	public boolean isManhBanDo1(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_1;
	}
	public boolean isManhBanDo2(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_2;
	}
	public boolean isManhBanDo3(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_3;
	}
	public boolean isManhBanDo4(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_4;
	}
	public boolean isItemGopBang(){
		return isNguyenLieuBang()||isManhBanDo() || isPBChuaGiamDinh() || isTienDan() || isClanBookSkill()/* || isBookSkill() */;
	}
	@Override
	public boolean isMaterialBang() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_NGUYEN_LIEU_BANG;
	}
	public void fixWeaponSkin(){
		if(isItemThoiTrangVuKhi()){
			ItemOption op = getOption(NameOptionItem.HET_HAN);
			if(op == null){
				op = new ItemOption(NameOptionItem.HET_HAN);
				op.setValue(EventNoel.time_VK[Map.r.nextInt(EventNoel.time_VK.length)]);
				allOptionItem.put(op.idNameOption, op);
				setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
			}
			if(plus > 0)
				plus = 0;
		}
	}
	private boolean fixDongPhiPhong(){
		int lvXuatHienOption = MAX_LV_PP/getTongOption();
		if(MAX_LV_PP % getTongOption() != 0)
			lvXuatHienOption+=1;
		int heso = 4;
		if(getOption(NameOptionItem.TIME_TO_UPGRADE)!=null)
			heso = 5;
		if(getAllOption().size()-heso < (plus/lvXuatHienOption))
			return true;
		return false;
	}
	@Override
	public boolean isPBChuaGiamDinh() {
		return idTemplate == ItemTemplate.PHAP_BAO_DAO_CHUA_GIAM_DINH;
	}
	@Override
	public boolean isPhapBao() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_PHAP_BAO;
	}
	@Override
	public short getIdEffect() {
		if(isPhapBao()){
			if(level<15)
				return EffectManager.EFF_THANH_LONG_DAO1;
			if(level<30)
				return EffectManager.EFF_THANH_LONG_DAO2;
			return EffectManager.EFF_THANH_LONG_DAO3;
		}
		return super.getIdEffect();
	}
	@Override
	public int getIdEffKhienNangLuong() {
		if(idTemplate==ItemTemplate.HOA_KY_LAN)
			return EffectManager.EFF_KHIEN_NANG_LUONG_HOA;
		if(idTemplate==ItemTemplate.THUY_KY_LAN)
			return EffectManager.EFF_KHIEN_NANG_LUONG_BANG;
		return super.getIdEffKhienNangLuong();
	}
	private int soDongTiemNangCoThe(){
		if(colorName == COLOR_ORANGE){
			if(getTongOption() >= 13 || (getTongOption() >= 11 && Map.r.nextInt(100)<50))
				return 4;
			return 3;
		}
		if(colorName == COLOR_VIOLET){	
			if(getTongOption() >= 11)
				return 3;
			return 2;
		}
		if(colorName == COLOR_YELLOW){
			if(getTongOption() >= 9)
				return 2;
		}
		return 1;
	}
	@Override
	public byte getPhamChatPhiPhong() {
		if(isPhiPhong()){
			if(getTongOption() < 7)
				return 0;
			if(getTongOption() < 9)
				return 1;
			if(getTongOption() < 11)
				return 2;
			if(getTongOption() < 13)
				return 3;
			return 4;
		}
		return -1;
	}
	@Override
	public int getSoDongXuatHien() {
		if(isPhiPhong())
			if(getTongOption() - sloption > 0)
				return getTongOption() - sloption;
		return 0;
	}
	public static byte MONEY_ROLLING_OPTION_PP = 100;
	@Override
	public boolean Rolling_PhiPhong_Option(Char p,byte type) {
		if(SoLanCoTheRandom() <= 0&&type==-1)
			return false;
		if(getSoDongXuatHien() > 0){
			if(getSoDongXuatHien() == 1){
				boolean haveDongAn = false;
				for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
					if(getOption(OPTION_SPECIAL_PP[i])!=null){
						haveDongAn = true;
						break;
					}
					if(getOption(OPTION_SPECIAL_PP_AVAILABLE[i])!=null){
						haveDongAn = true;
						break;
					}
				}
				if(haveDongAn&&type==-1){
					return false;
				}
			}
		}
		String info = "Truoc chuyen doi "+getInfoSave();
		Vector<Short> remove = new Vector<Short>();
		for(ItemOption op : allOptionItem.values()){
			if(!op.isOptionMacDinhPP()){
				remove.add(op.idNameOption);
			}
		}
		for(int i = 0;i<remove.size();i++)
			allOptionItem.remove(remove.get(i));
		for(int i = 0;i<remove.size();i++)
			setNormalOptionPhiPhong();
		info +="|| Sau chuyen doi "+getInfoSave();
		if(type==-1)
			nRandom--;
		info += "|| tien truoc cai tao "+p.getLuong();
		p.subLuong(MONEY_ROLLING_OPTION_PP);
		p.sendMessage(MessageCreator.DeleteItem(null, p));
		info += "; tien sau khi cai tao "+p.getLuong();
		Database.instance.saveOrtherLog("", p.charname, info+"||so lan cai tao "+nRandom, "rollpp");
		return true;
	}
	@Override
	public void Rolling_Special_Option_PP(Char p) {
		short idOptionRoll = -1;
		for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
			if(getOption(OPTION_SPECIAL_PP[i])!=null){
				idOptionRoll = OPTION_SPECIAL_PP[i];
				break;
			}
			if(getOption(OPTION_SPECIAL_PP_AVAILABLE[i])!=null){
				idOptionRoll = OPTION_SPECIAL_PP_AVAILABLE[i];
				break;
			}
		}
		if(idOptionRoll==-1){
			Database.instance.saveOrtherLog("", p.charname, "cai tao dong dac biet that bai", "rollpp");
		}
		String info = "Truoc chuyen doi "+getInfoSave();
		allOptionItem.remove(idOptionRoll);
		Vector<Short> allOptionSpecial = new Vector<Short>();
		for(int i = 0;i<OPTION_SPECIAL_PP.length;i++)
			if(OPTION_SPECIAL_PP[i]!=idOptionRoll)
				allOptionSpecial.add(OPTION_SPECIAL_PP[i]);
		idOptionRoll = allOptionSpecial.remove(Map.r.nextInt(allOptionSpecial.size()));
		ItemOption op = new ItemOption(idOptionRoll);
		setItemOptionforPhiPhong(op);
		info +="|| Sau chuyen doi "+getInfoSave();
//		nRandom--;
		info += "|| tien truoc cai tao "+p.getLuong();
		p.subLuong(MONEY_ROLLING_OPTION_PP);
		p.sendMessage(MessageCreator.DeleteItem(null, p));
		info += "; tien sau khi cai tao "+p.getLuong();
		Database.instance.saveOrtherLog("", p.charname, info+"||so lan cai tao "+nRandom, "rollpp");
	}
	@Override
	public int SoLanCoTheRandom() {
		return nRandom;
	}
	@Override
	public void setSoLanCaiTaoPP(byte n) {
		nRandom = n;
	}
	static int pcPhapBao[] = {100,125,150,300,500,400,250,100,75,50,25};
	@Override
	public void createOptionPhapBao(Char p) {
//		Random r = new Random(System.currentTimeMillis());
		if(Map.r.nextInt(100)<30){
			colorName = COLOR_WHITE;
		}else{ 
			colorName = COLOR_GREEN;
			if(Map.r.nextInt(100)<40){
				int index = Util5L.getRandomMinMax(9, 11);
				ItemOption op = new ItemOption(NameOptionItem.SINH_LUC);
				op.setValue(5000+5000*index*10/100);
				allOptionItem.put(op.idNameOption, op);
				index = Util5L.getRandomMinMax(9, 11);
				op = new ItemOption(NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC);
				op.setValue(500+500*index*10/100);
				allOptionItem.put(op.idNameOption, op);
				index = Util5L.getRandomMinMax(9, 11);
				op = new ItemOption(NameOptionItem.TANG_ST_CO_BAN_PC);
				op.setValue(1250+1250*index*10/100);
				allOptionItem.put(op.idNameOption, op);
				op = new ItemOption(NameOptionItem.AURA_BANG);
				op.setValue(100);
				op.setValue2(200);
				allOptionItem.put(op.idNameOption, op);
				op = new ItemOption(NameOptionItem.SKILL_PB_DAO);
				op.setValue(200);
				op.setValue2(200);
				allOptionItem.put(op.idNameOption, op);	
				level = 30;
				int timeOfRuong[] = {1440, 2880, 4320};
				op = new ItemOption(NameOptionItem.HET_HAN);
				op.setValue(timeOfRuong[Map.r.nextInt(timeOfRuong.length)]);
				allOptionItem.put(NameOptionItem.HET_HAN, op);
				setTimeHetHan(System.currentTimeMillis() + op.getValue()* 60000);
			}else{
				int index = Util5L.getIndexRandom(pcPhapBao);
				ItemOption op = new ItemOption(NameOptionItem.SINH_LUC);
				op.setValue(5000+5000*index*10/100);
				allOptionItem.put(op.idNameOption, op);
				index = Util5L.getIndexRandom(pcPhapBao);
				op = new ItemOption(NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC);
				op.setValue(500+500*index*10/100);
				allOptionItem.put(op.idNameOption, op);
				index = Util5L.getIndexRandom(pcPhapBao);
				op = new ItemOption(NameOptionItem.TANG_ST_CO_BAN_PC);
				op.setValue(1250+1250*index*10/100);
				allOptionItem.put(op.idNameOption, op);
				op = new ItemOption(NameOptionItem.AURA_BANG);
				op.setValue(100);
				op.setValue2(200);
				allOptionItem.put(op.idNameOption, op);
				op = new ItemOption(NameOptionItem.SKILL_PB_DAO);
				op.setValue(200);
				op.setValue2(200);
				allOptionItem.put(op.idNameOption, op);				
			}
		}
	}
	@Override
	public boolean isTienDan() {
		return idTemplate == ItemTemplate.TIEN_DUOC_LOAI_1 ||  idTemplate == ItemTemplate.TIEN_DUOC_LOAI_2 ||  idTemplate == ItemTemplate.TIEN_DUOC_LOAI_3;
	}
/*	public byte[] getDxyPhiPhong(int classId){
		return getItemTemplate().getDxyPhiPhong(classId);
	}*/
	@Override
	public byte getMysteryNumber() {
		return mysteryNumber;
	}
	@Override
	public void setMysteryNumber(byte n) {
		mysteryNumber = n;
	}
	@Override
	public boolean isRuongVanTieu() {
		return idTemplate==ItemTemplate.RUONG_VAN_TIEU;
	}
	@Override
	public boolean isRuongCuopTieu() {
		return idTemplate==ItemTemplate.RUONG_CUOP_TIEU;
	}
	@Override
	public boolean isRuongTrangBi() {
		return idTemplate == ItemTemplate.RUONG_TRANG_BI;
	}
	@Override
	public boolean isItemSinhTuCoc() {
		return idTemplate == ItemTemplate.KIM_BAI_STLD || idTemplate == ItemTemplate.NGAN_BAI_STLD || idTemplate == ItemTemplate.CHIA_KHOA_BAC || idTemplate == ItemTemplate.CHIA_KHOA_VANG;
	}
	@Override
	public String getDateCreate() {
		return dateCreateItem;
	}
	@Override
	public boolean isTuiQuaWC() {
		return idTemplate == ItemTemplate.TUI_QUA_WC;
	}
	public void createOptionPhiPhongWC(byte color,Char p){
		if(!isPhiPhongWC())
			return;
		createOptionAtackBasic();
		level = 1;
		plus = 32;
		colorName = color;
		ItemOption op = null;
		short optionTN[] = {NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI};
		for(int i = 0;i<optionTN.length;i++){
			op = new ItemOption(optionTN[i]);
			op.setValue(70+Util5L.getRandomMinMax(6, 10)*colorName);
			allOptionItem.put(op.idNameOption, op);
		}
		op = new ItemOption(NameOptionItem.KHANG_TAT_CA_PC);
		op.setValue(800+colorName*Util5L.getRandomMinMax(200, 400));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.CAM_DS);
		op.setValue(300);
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.TANG_ST_CO_BAN_PC);
		op.setValue(30000+colorName*Util5L.getRandomMinMax(3000, 5000));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.getIdOptionHePCByClass(p));
		op.setValue(5000+colorName*Util5L.getRandomMinMax(500, 2000));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.ADD_EXP);
		op.setValue(2000+colorName*Util5L.getRandomMinMax(200, 800));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(OPTION_SPECIAL_PP_AVAILABLE[Map.r.nextInt(OPTION_SPECIAL_PP_AVAILABLE.length)]);
		setItemOptionforPhiPhong(op);
		op = new ItemOption(NameOptionItem.BAO_KICH,500,0);
		allOptionItem.put(op.idNameOption, op);
		if(colorName == COLOR_ORANGE){
			op = new ItemOption(NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC, 2000+colorName*Util5L.getRandomMinMax(500, 2000), 0);
			allOptionItem.put(op.idNameOption, op);
		}
		op = new ItemOption(NameOptionItem.SINH_LUC,5000+colorName*Util5L.getRandomMinMax(1000, 3000),0);
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.NOI_LUC,5000+colorName*Util5L.getRandomMinMax(1000, 3000),0);
		allOptionItem.put(op.idNameOption, op);
//		int timePhiPhong[] = {1440,2880,4320,10080,21600,43200};
//		int pc[] = {150,500,600,100,50,20};
//		int in = Util5L.getIndexRandom(pc);
//		op = new ItemOption(NameOptionItem.HET_HAN);
//		op.setValue(timePhiPhong[in]);
//		allOptionItem.put(NameOptionItem.HET_HAN, op);
//		setTimeHetHan(System.currentTimeMillis() + op.getValue() * 60000);
	}
	@Override
	public byte getPosInvent() {
		if(isHoLo())
			place_invent=1;
		return place_invent;
	}
	@Override
	public void setPosInvent(int pos) {
		place_invent=(byte)pos;
	}
	@Override
	public boolean isBongBacWC() {
		return idTemplate == ItemTemplate.BONG_BAC;
	};
	@Override
	public boolean isPhiPhongWC() {
		return idTemplate == ItemTemplate.PHIPHONG_WC;
	}
	@Override
	public boolean isBuaQuayLai() {
		return idTemplate == ItemTemplate.BUA_QUAY_LAI;
	}
	public void createOptionPhiPhongBot(byte color,Char p){
		if(!isPhiPhong())
			return;
		colorName = color;
		ItemOption op = null;
		short optionTN[] = {NameOptionItem.SUC_MANH,NameOptionItem.THAN_PHAP,NameOptionItem.SINH_KHI,NameOptionItem.LINH_KHI};
		for(int i = 0;i<optionTN.length;i++){
			op = new ItemOption(optionTN[i]);
			op.setValue(70+Util5L.getRandomMinMax(6, 10)*colorName);
			allOptionItem.put(op.idNameOption, op);
		}
		op = new ItemOption(NameOptionItem.KHANG_TAT_CA_PC);
		op.setValue(800+colorName*Util5L.getRandomMinMax(200, 400));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.TANG_ST_CO_BAN_PC);
		op.setValue(30000+colorName*Util5L.getRandomMinMax(3000, 5000));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.getIdOptionHePCByClass(p));
		op.setValue(5000+colorName*Util5L.getRandomMinMax(500, 2000));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.ADD_EXP);
		op.setValue(2000+colorName*Util5L.getRandomMinMax(200, 800));
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(OPTION_SPECIAL_PP_AVAILABLE[Map.r.nextInt(OPTION_SPECIAL_PP_AVAILABLE.length)]);
		setItemOptionforPhiPhong(op);
		op = new ItemOption(NameOptionItem.BAO_KICH,500,0);
		allOptionItem.put(op.idNameOption, op);
		if(colorName == COLOR_ORANGE){
			op = new ItemOption(NameOptionItem.GIAM_SAT_THUONG_CHI_MANG_PC, 2000+colorName*Util5L.getRandomMinMax(500, 2000), 0);
			allOptionItem.put(op.idNameOption, op);
		}
		op = new ItemOption(NameOptionItem.SINH_LUC,5000+colorName*Util5L.getRandomMinMax(1000, 3000),0);
		allOptionItem.put(op.idNameOption, op);
		op = new ItemOption(NameOptionItem.NOI_LUC,5000+colorName*Util5L.getRandomMinMax(1000, 3000),0);
		allOptionItem.put(op.idNameOption, op);
	}
	@Override
	public boolean isVeThuVanMay() {
		return idTemplate == ItemTemplate.VE_LAT_HINH;
	}
	@Override
	public boolean isTrieuHoiLenh() {
		return idTemplate == ItemTemplate.TRIEU_HOI_LENH;
	}
	@Override
	public boolean canSellMulti() {
		return !isLongDen()&&idTemplate!=ItemTemplate.CHIA_MA_QUAI&&!isMagicChest()&&!isItemThoiTrangVuKhi()&&idTemplate!=ItemTemplate.THIEN_LY_MA&&!isBookSkillPet()&&!isBuaBaoHoPet()&&!isKhoaVanNang()&&!isItemEvent()&&!isHoaHong()&&!isRuongPP()&&canSellShop()&&!isPhiPhong()&&!isQuaHoangKim()&&!getItemTemplate().isLenhBaiGiaTocCapDo()&&
				!isDaoTien()&&!isX2ExpByTime()&&!isX50ExpByTime()&&!isX3Exp()&&!isRuongCT()&&!isChest()&&!isManhAn()&&!isItemAn()&&!isItemThoiTrang()&&!isNglGhepPhiPhong()&&
				!isNglNangCapPhiPhong() &&!isHoLo()&& !isTuiHanhTrang()&&!isPet()&&!isThucAnSucKhoePet()&&!isThucAnPet()&&!isDayThung()&&!isRuongTrangBi()&&!isBuaQuayLai()&&!isPBChuaGiamDinh()&&!isCongThucGhepDo()&&!isComNep()&&!isBanhChung()&&!isSinhLeVuaHung()&&!isRuongVanTieu()&&!isRuongCuopTieu()
				&&!isUyThacLenh()&&!isUyThacLenhCaocap()&&!isTrungThuCuoi()&&!isItemThuCuoi()
				&&!isTrungGiangSinhCam()&&!isTrungGiangSinhXanh()&&!isTuiQuaGiangSinhAmAp()&&!isHopQuaGiangSinhVuiVe()
				&&!isHoaGS()&&!isItemGiangSinh()&&!isTheMoRongRuongDo()&&!isTrungThuCuoi()&&!isThuyKyLan()&&!isHoaKyLan()&&!isTienHac()
				&&!isSoi()&&!isHeoRung()&&plus<10
				;
	}
	public void addOption5sao(){
		if(plus >= 10 && !isItemAn() && canUpgrade()){
			boolean haveOption = false;
			for(int i = 0;i<Char.thuoctinhItem10.length;i++){
				ItemOption op = allOptionItem.get(Char.thuoctinhItem10[i]);
				if(op!=null){
					haveOption = true;
					break;
				}
			}
			if(!haveOption){
				ItemOption op = new ItemOption(Char.thuoctinhItem10[Map.r.nextInt(Char.thuoctinhItem10.length)]);
				allOptionItem.put(op.idNameOption, op);
			}
					
		}
	}
	@Override
	public boolean isBachBaoRuong() {
		return idTemplate == ItemTemplate.RUONG_AN_MAY;
	}
	@Override
	public void vutPhapBao() {
		ItemOption op = new ItemOption(NameOptionItem.TIME_VUT);
		op.setValue(4320);
		allOptionItem.put(NameOptionItem.TIME_VUT, op);
		setTimeVut(System.currentTimeMillis() + op.getValue() * 60000);
	}
	@Override
	public void huyVutPB() {
		ItemOption op = new ItemOption(NameOptionItem.TIME_VUT);
		allOptionItem.remove(op.idNameOption);
	}
	@Override
	public boolean isItemHaveQuantity() {
		return false;
//		return isX2ExpByTime()||isLenhBaiGiaToc();
	}
	@Override
	public boolean isClanBookSkill() {
		return idTemplate == ItemTemplate.CLAN_BOOK_SKILL_CX || idTemplate == ItemTemplate.CLAN_BOOK_SKILL_LK || idTemplate == ItemTemplate.CLAN_BOOK_SKILL_NT ||
				idTemplate == ItemTemplate.CLAN_BOOK_SKILL_SK || idTemplate == ItemTemplate.CLAN_BOOK_SKILL_SM || idTemplate == ItemTemplate.CLAN_BOOK_SKILL_TP;
	}
	@Override
	public boolean isRuongThachDau() {
		return idTemplate == ItemTemplate.RUONG_THACH_DAU;
	}
	public static int timeChestPK[] = {180,480,720,720,1440,0};
	public void doMoRuong(){
		if(lock == 0)
			return;
		ItemOption op = getOption(NameOptionItem.TIME_MO_RUONG);
//		if(op != null)
//			return;
//		op = new ItemOption(NameOptionItem.TIME_MO_RUONG);
		op.value = timeChestPK[colorName];
		allOptionItem.put(op.idNameOption, op);
		setTimeMoRuong(System.currentTimeMillis() + op.getValue() * 60000);
		lock = 0;
	}
	private int getPriceMoRuong(){
		int moneyMo = 0;
		ItemOption op = getOption(NameOptionItem.TIME_MO_RUONG);
		if(op!=null){
			moneyMo = op.getValue()/60;
		}else{
			moneyMo = Item.timeChestPK[getColorItem()]/60;
		}
		if(moneyMo == 0)
			moneyMo = 1;
		moneyMo*=2;
		return moneyMo;
	}
	public boolean isKhoaVanNang(){
		return idTemplate == ItemTemplate.KHOA_VAN_NANG;
	}
	@Override
	public void unlockItem() {
		lock = 0;
		ItemOption op = getOption(NameOptionItem.SO_LAN_MO_KHOA);
		if(op!=null){
			op.setValue(op.getValue()-1);
			if(op.getValue()<=0)
				allOptionItem.remove(op.idNameOption);
		}
	}
	public void setSoLanMoKhoaItem(){
		if(getOption(NameOptionItem.SO_LAN_MO_KHOA)==null){
			ItemOption op = new ItemOption(NameOptionItem.SO_LAN_MO_KHOA);
			op.setValue(Util5L.getRandomMinMax(2, 5));
			allOptionItem.put(op.idNameOption, op);	
		}
	}
	@Override
	public boolean isItemTrangBi(){
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 12 ||  Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_PHI_PHONG 
				|| Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_AN || Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_PET_HALLOWEEN || Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_THU_CUOI;
	}
	@Override
	public int getTyLeMayMan() {
		ItemOption op=getOption(NameOptionItem.MAY_MAN_PC);
		if(op!=null)
			return op.getValue();
		return 0;
	}
	public void fixDongMayManKyLan(){
		if(isThuyKyLan()||isHoaKyLan()){
			if(getOption(NameOptionItem.MAY_MAN_PC)==null){
				ItemOption op = new ItemOption(NameOptionItem.MAY_MAN_PC);
				op.setValue(ThuCuoi.getValueLucKyKyLan());
				allOptionItem.put(op.idNameOption, op);	
				thucuoi.allOptionThu.put(op.idNameOption, op);
			}	
		}
	}
	public void fixDongMoKhoa(){
		if(getOption(NameOptionItem.SO_LAN_MO_KHOA)==null){
			ItemOption op = new ItemOption(NameOptionItem.SO_LAN_MO_KHOA);
			op.setValue(Util5L.getRandomMinMax(2, 5));
			allOptionItem.put(op.idNameOption, op);	
		}
	}
	@Override
	public void recooldownPet() {
		pet.petRecooldown();
	}
	@Override
	public boolean isBuaBaoHoPet() {
		return idTemplate == ItemTemplate.BUA_BAO_HO_PET;
	}
	@Override
	public boolean isItemFeedPet() {
		return (Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 12
				 && colorName >= COLOR_YELLOW);
	}
	@Override
	public boolean isItemFeedAnimal(Item it) {
		if(it==null)
			return false;
		if(it.isThuyKyLan()||it.isHoaKyLan()){
			if(isItemThuCuoi())
				return true;
		}
		if(it.isHeoRung()){
			if(isHeoRung()||isTienHac()||isSoi())
				return true;
		}
		if(it.isSoi()){
			if(isTienHac()||isSoi())
				return true;
		}
		if(it.isTienHac()){
			if(isTienHac())
				return true;
		}
		return isItemFeedPet();
	}
	@Override
	public boolean isAoNoel(){
		return idTemplate==ItemTemplate.NOEL_NAM||idTemplate==ItemTemplate.NOEL_NU;
	}
	@Override
	public boolean isAoDuongQua() {
		return idTemplate==ItemTemplate.AO_DUONG_QUA;
	}
	@Override
	public boolean isAoTieuLongNu() {
		return idTemplate==ItemTemplate.AO_TIEU_LONG_NU;
	}
	@Override
	public boolean isItemGetback() {
		return true;// isItemTrangBi()||/*isDaChuyenHoa()||isDayThung()||*/isNglNangCapPhiPhong()||isNglGhepPhiPhong()||isBuaBaoHo()||isBuaMayMan()||isKhoaVanNang()||isMaterial()||isManhAn()||isItemThoiTrang()/*||isThucAnPet()*/;
	}
	@Override
	public boolean isBookSkillPet() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type == TYPE_BOOK_SKILL_PET;
	}
	@Override
	public boolean isPetCanAddSkill() {
		if(pet!=null && plus >= 5){
			return !isPetMaxSkill();
		}
		return false;
	}
//	private short[] allPetSkill = {
//			 NameOptionItem.CUC_BANG_CHU = 206,
//					 NameOptionItem.XUYEN_Y_CHU = 207,
//							 NameOptionItem.MINH_HOA_CHU = 208,
//									 NameOptionItem.DOC_THICH_CHU = 209,
//			 CUONG_PHONG_CHU = 210,
//			 LINH_DONG = 211,
//			 HOANG_MANG = 212,
//			 THUAN_ANH = 213,
//			 THAN_HUU = 214,
//			 PHU_THAN = 215,
//			 TIEN_KHI = 216,
//			 DAI_TRI_NHUOC_NHU = 217,
//			 PHAN_KICH = 218,
//			 PHAN_CHAN = 219,
//			 LIEN_KICH = 220,
//			 THUC_PHA = 221,
//			 CUONG_THAN = 222,
//			 HU_NHUOC = 223,
//			 NGUNG_THAN = 224,
//			 VAT_NGA = 225,
//			 NGUNG_BANG = 226,
//			 PHAN_DIEM = 227,
//			 TU_DOC = 228,
//			 KIM_CANG = 229,
//			 PHONG_LOI = 230,
//			 PHI_HUYET = 231,
//	};
	public boolean isPetMaxSkill(){
		if(getTotalPetSkill()>=4)
			return true;
		return false;
	}
	private byte getTotalPetSkill(){
		byte count = 0;
		for(short i = 206;i<=231;i++){
			ItemOption op=getOption(i);
			if(op!=null){
//				System.out.println(count+" dem so luong skill pet: "+op.getNameOption());
				count++;
			}else {
			}
		}
		return count;
	}
	@Override
	public int getRateAddSkillPet(Actor bookSkill) {
		if(getTotalPetSkill()>=4)
			return 0;
		if(getOption(bookSkill.getItemTemplate().idEff)!=null) // pet da co skill nay
			return 0;
		if(isPetMaxSkill())
			return 0;
		if(getPlus() < bookSkill.getItemTemplate().iditemUp) // cap do cuong hoa so voi cap do yeu cau
			return 50;
		if(getPlus() < 10)
			if(getTotalPetSkill() >= 1)
				return 50;
		if(getPlus() < 15)
			if(getTotalPetSkill() >= 2)
				return 50;
		int rate = bookSkill.getItemTemplate().idPart * plus + getMysteryNumber()*100; // ty le pet hoc dc skill
		//pet da co skill cung loai thi ty le giam
		if(bookSkill.isSkillPetAttack())
			if(petHaveSkillAttack())
				rate/=10;
		if(bookSkill.isSkillPetPassive())
			if(petHaveSkillPassive())
				rate/=8;
		if(bookSkill.isSkillPetBuff())
			if(petHaveSkillBuff())
				rate/=10;
		int crSkill = getTotalPetSkill()+1;
		if(crSkill < 1)
			crSkill = 1;
		rate /= crSkill;
		return rate;
	}
	@Override
	public boolean isSkillPetAttack() {
		return getItemTemplate().idEff >= 206 && getItemTemplate().idEff <= 210;
	}
	@Override
	public boolean isSkillPetPassive() {
		return getItemTemplate().idEff >= 211 && getItemTemplate().idEff <= 225;
	}
	@Override
	public boolean isSkillPetBuff() {
		return getItemTemplate().idEff >= 226 && getItemTemplate().idEff <= 231;
	}
	private boolean petHaveSkillAttack(){
		for(short i = 206;i <= 210;i++)
			if(getOption(i)!=null)
				return true;
		return false;
	}
	private boolean petHaveSkillPassive(){
		for(short i = 211;i <= 225;i++)
			if(getOption(i)!=null)
				return true;
		return false;
	}
	private boolean petHaveSkillBuff(){
		for(short i = 226;i<=231;i++)
			if(getOption(i)!=null)
				return true;
		return false;
	}
	@Override
	public void addSkill2Pet(Actor bk) {
		ItemOption op = new ItemOption(bk.getItemTemplate().idEff);
		if(getOption(op.idNameOption)==null){
			ItemOption opBookSkill = bk.getOption(op.idNameOption);
			if(opBookSkill!=null){
				op.value = opBookSkill.getValue();
				op.value2 = opBookSkill.getValue2();
			}
			allOptionItem.put(op.idNameOption,op);
			pet.initSkill(this);
		}
	}
	@Override
	public void doPhanKich(Char chunhan,LiveActor target) {
		if(getOption(NameOptionItem.PHAN_KICH)!=null){
			if(chunhan.checkCooldownPhanKich())
				if(Map.r.nextInt(100)<getOption(NameOptionItem.PHAN_KICH).getValue()){
					pet.petPhanKich(chunhan,target,this);
					chunhan.setCdPhanKich();
				}
		}
	}
	@Override
	public boolean isLinhThuDan() {
		return idTemplate == ItemTemplate.LINH_THU_DAN_KIM || idTemplate == ItemTemplate.LINH_THU_DAN_HOA || idTemplate == ItemTemplate.LINH_THU_DAN_THUY
				|| idTemplate == ItemTemplate.LINH_THU_DAN_THO || idTemplate == ItemTemplate.LINH_THU_DAN_MOC;
	}
	@Override
	public boolean petUseLinhThuDan(Actor kimdan, Char p) {
		return pet.upgradeSkill(this, kimdan, p);
	}
	public void fixLongDen(){
		if(isLongDen()){
			// tam thoi tat 24-08 2022
			/*if(idTemplate == ItemTemplate.LONG_DEN_DI_THU || idTemplate == ItemTemplate.LONG_DEN_KEO_QUAN || idTemplate == ItemTemplate.LONG_DEN_MAT_TRANG || idTemplate == ItemTemplate.LONG_DEN_MAT_TROI){
				ItemOption op = getOption(NameOptionItem.ADD_EXP);
				if(op!=null&&op.getValue() < 3000){
					op.setValue(3000);
				}
			}*/
		}
	}
	@Override
	public boolean isTrieuTapThanhVienBang() {
		return idTemplate == ItemTemplate.TRIEU_TAP_LENH;
	}
	@Override
	public boolean isLeBaoLanhTho() {
		return idTemplate == ItemTemplate.LE_BAO_LANH_THO;
	}
	public void createOptionItemSet(short set,short type,short lvitem,Char p){//kieu set - loai trang bi
		colorName = COLOR_GREEN;
		for(int i = 0;i < ItemSet.DO_SET[set][type].length;i++){
			short idOption = ItemSet.DO_SET[set][type][i];
			if(idOption == -1)
				idOption = NameOptionItem.getIdOptionHePCByClass(p);
			ItemOption op = new ItemOption(idOption);
			op.value = Util5L.getRandomMinMax(ItemSet.OPTION_DO_SET[set][type][i][lvitem][0], ItemSet.OPTION_DO_SET[set][type][i][lvitem][1]);
			allOptionItem.put(op.idNameOption, op);
		}
	}
	public void resetGiayNguyetAnh(Char p){
		try {
			if(idTemplate==ItemTemplate.GIAY_NGUYET_ANH){
				allOptionItem.remove(NameOptionItem.KHANG_DOC_PC);
				allOptionItem.remove(NameOptionItem.SAT_THUONG_CHI_MANG);
				allOptionItem.remove(NameOptionItem.KICH_HOAT_GANG_TA1);
				allOptionItem.remove(NameOptionItem.KICH_HOAT_GANG_TA2);
				for(int i = 5;i < ItemSet.DO_SET[2][3].length;i++){
					short idOption = ItemSet.DO_SET[2][3][i];
//				System.out.println("IDOPTION: "+idOption);
					if(idOption == -1)
						idOption = NameOptionItem.getIdOptionHePCByClass(p);
					ItemOption op = new ItemOption(idOption);
					op.value = Util5L.getRandomMinMax(ItemSet.OPTION_DO_SET[2][3][i][0][0], ItemSet.OPTION_DO_SET[2][3][i][0][1]);
					allOptionItem.put(op.idNameOption, op);
				}
			}
			
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	@Override
	public boolean isItemSet() {
		return  idTemplate == ItemTemplate.NHAN_HOA_HALLOWEEN || idTemplate == ItemTemplate.NHAN_MOC_HALLOWEEN ||
				idTemplate == ItemTemplate.AO_DINH_QUOC || 
				idTemplate == ItemTemplate.NON_DINH_QUOC || 
				idTemplate == ItemTemplate.DAI_DINH_QUOC || 
				idTemplate == ItemTemplate.GIAY_DINH_QUOC || 
				idTemplate == ItemTemplate.GANG_DINH_QUOC ||
				
				idTemplate == ItemTemplate.AO_AN_BANG || 
				idTemplate == ItemTemplate.NHANTRAI_AN_BANG || 
				idTemplate == ItemTemplate.NHANPHAI_AN_BANG || 
				idTemplate == ItemTemplate.NGOCBOI_AN_BANG || 
				idTemplate == ItemTemplate.DAYCHUYEN_AN_BANG||
				
				idTemplate == ItemTemplate.AO_NGUYET_ANH || 
				idTemplate == ItemTemplate.GIAY_NGUYET_ANH || 
				idTemplate == ItemTemplate.GANG_NGUYET_ANH || 
				idTemplate == ItemTemplate.NHANTRAI_NGUYET_ANH || 
				idTemplate == ItemTemplate.NHANPHAI_NGUYET_ANH
				
				
				|| (!isPhapBao() && colorName == COLOR_GREEN);
	}
	public static Item CreatePetGift(byte plus,byte level,int time){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(Map.r.nextInt(100)<50?ItemTemplate.PET_DOI_3:ItemTemplate.PET_HO_3));
		it.level = 30;
		it.plus = plus;
		it.colorName = COLOR_ORANGE;
		it.pet = new Pet();
		it.pet.getOptionPet(it);
		ItemOption op = it.getOption(NameOptionItem.PET_PHA_GIAP_Unavailable);
		if(op!=null){
			int value = op.getValue();
			it.allOptionItem.remove(op.idNameOption);
			op = new ItemOption(NameOptionItem.PET_PHA_GIAP);
			op.setValue(value);
			it.allOptionItem.put(op.idNameOption, op);
		}
		op = it.getOption(NameOptionItem.PET_SUY_NHUOC_Unavailable);
		if(op!=null){
			int value = op.getValue();
			it.allOptionItem.remove(op.idNameOption);
			op = new ItemOption(NameOptionItem.PET_SUY_NHUOC);
			op.setValue(value);
			it.allOptionItem.put(op.idNameOption, op);
		}
		int index = 0;
		if(it.pet.haveSkillAttack())
			index = Util5L.getRandomMinMax(0, 5);
		else {
			index = Util5L.getRandomMinMax(6, 11);
			op = new ItemOption(NameOptionItem.DANH_LAN);
			short[] value = new short[]{3,5};
			it.pet.setItemOption(it, op, value);
		}
		op = new ItemOption(Pet.ID_OPTION_KY_NANG[index]);
		short value[] = new short[]{VALUE_MIN_OPITON_RANDOM[index],VALUE_MAX_OPITON_RANDOM[index]};
		it.pet.setItemOption(it,op, value);
		int totalSkill = 2;
		if(plus > 14)
			totalSkill = 4;
		else if(plus > 12)
			totalSkill = 3;
		for(int i = 0;i<totalSkill;i++){
			Item bk = new Item(Map.All_ITEM_TEMPLATE.get((short)Util5L.getRandomMinMax(846, 881)));
			it.addSkill2Pet(bk);
		}
		op = new ItemOption(NameOptionItem.HET_HAN);
		op.setValue(time);
		it.allOptionItem.put(op.getIDname(), op);
		it.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue())  * 60000);
		return it;
	}
	public void createPetOption(byte plus,byte level,int time){
		this.level = level;
		this.plus = plus;
		colorName = COLOR_ORANGE;
		pet = new Pet();
		pet.getOptionPet(this);
		short idOp = Map.r.nextInt(100)<50?NameOptionItem.PET_PHA_GIAP_Unavailable:NameOptionItem.PET_SUY_NHUOC_Unavailable;
		ItemOption op1 = new ItemOption(idOp);
		op1.setValue(Util5L.getRandomMinMax(100, 800));
		allOptionItem.put(op1.idNameOption, op1);
		ItemOption op = getOption(NameOptionItem.PET_PHA_GIAP_Unavailable);
		if(op!=null){
			int value = op.getValue();
			allOptionItem.remove(op.idNameOption);
			op = new ItemOption(NameOptionItem.PET_PHA_GIAP);
			op.setValue(value);
			allOptionItem.put(op.idNameOption, op);
		}
		op = getOption(NameOptionItem.PET_SUY_NHUOC_Unavailable);
		if(op!=null){
			int value = op.getValue();
			allOptionItem.remove(op.idNameOption);
			op = new ItemOption(NameOptionItem.PET_SUY_NHUOC);
			op.setValue(value);
			allOptionItem.put(op.idNameOption, op);
		}
		int index = 0;
		if(pet.haveSkillAttack())
			index = Util5L.getRandomMinMax(0, 5);
		else {
			index = Util5L.getRandomMinMax(6, 11);
			op = new ItemOption(NameOptionItem.DANH_LAN);
			short[] value = new short[]{3,5};
			pet.setItemOption(this, op, value);
		}
		op = new ItemOption(Pet.ID_OPTION_KY_NANG[index]);
		short value[] = new short[]{VALUE_MIN_OPITON_RANDOM[index],VALUE_MAX_OPITON_RANDOM[index]};
		pet.setItemOption(this,op, value);
		int totalSkill = 2;
		if(plus > 14)
			totalSkill = 4;
		else if(plus > 12)
			totalSkill = 3;
		for(int i = 0;i<totalSkill;i++){
			Item bk = new Item(Map.All_ITEM_TEMPLATE.get((short)Util5L.getRandomMinMax(846, 881)));
			addSkill2Pet(bk);
		}
		op = new ItemOption(NameOptionItem.HET_HAN);
		op.setValue(time);
		allOptionItem.put(op.getIDname(), op);
		setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue())  * 60000);
		lock = 1;
	}
	@Override
	public boolean isHoaTuyet() {
		return idTemplate==ItemTemplate.HOA_TUYET;
	}
	@Override
	public boolean isBiChienTruong() {
		return idTemplate == ItemTemplate.BI_NGO_CHIEN_TRUONG;
	}
	public static short OPTION_HALLOWEEN_RING[] = {
			NameOptionItem.SUC_MANH,
			NameOptionItem.SINH_KHI,
			NameOptionItem.THAN_PHAP,
			NameOptionItem.LINH_KHI,
			NameOptionItem.SINH_LUC,
			NameOptionItem.NOI_LUC,
			NameOptionItem.SAT_THUONG_CHI_MANG,
			NameOptionItem.TY_LE_CHI_MANG,
			-1
	};
	public static short VALUE_MIN_OPTION_HALLOWEEN_RING[] = {
		125,
		125,
		125,
		125,
		410,
		410,
		4000,
		900,
		13000
	};
	public static short VALUE_MAX_OPTION_HALLOWEEN_RING[] = {
		150,
		150,
		150,
		150,
		450,
		450,
		5000,
		950,
		16000
	};
	public static short ID_ST_HE[] = {
		NameOptionItem.SAT_THUONG_VAT_LY_PC,
		NameOptionItem.DOC_SAT_PC,
		NameOptionItem.THUY_SAT_PC,
		NameOptionItem.HOA_SAT_PC,
		NameOptionItem.THO_SAT_PC
	};
	public static void createOptionRingHalloween(Item it,Char p,int time,boolean isMax,int he){
		ItemOption op = null;
		for(int i = 0;i<OPTION_HALLOWEEN_RING.length;i++){
			if(OPTION_HALLOWEEN_RING[i]!=-1)
				op = new ItemOption(OPTION_HALLOWEEN_RING[i]);
			else {
				int idOp = NameOptionItem.HOA_SAT_PC;
				if(he==-1)
					idOp = ID_ST_HE[Map.r.nextInt(ID_ST_HE.length)];
				else idOp = ID_ST_HE[he];
				op = new ItemOption(idOp);
			}
			int vlmin=VALUE_MIN_OPTION_HALLOWEEN_RING[i];
			int vlmax=VALUE_MAX_OPTION_HALLOWEEN_RING[i];
			if(time > 0){
				vlmin=vlmin+Util5L.round((vlmax-vlmin),2);
			}
			if(isMax){
				vlmin = vlmax;
			}
			int value=Util5L.getRandomMinMax(vlmin, vlmax);
			op.setValue(value);
			it.allOptionItem.put(op.idNameOption, op);
		}		
		if(it.getIdTemplate() == ItemTemplate.NHAN_HOA_HALLOWEEN){
			op = new ItemOption(NameOptionItem.KICH_HOAT_NHAN_HALLOWEEN2);
			op.setValue(1);
			it.allOptionItem.put(op.idNameOption, op);
			op = new ItemOption(NameOptionItem.ADD_KY_NANG_HO_TRO);
			op.setValue(1);
			it.allOptionItem.put(op.idNameOption, op);
		}else{
			op = new ItemOption(NameOptionItem.KICH_HOAT_NHAN_HALLOWEEN1);
			op.setValue(1);
			it.allOptionItem.put(op.idNameOption, op);
		}
		if(time > 0){
			byte[] sao = {12,12,12,12,12,13,13,13,13,14,14,14,15,15};
			it.plus = /*sao[Map.r.nextInt(sao.length)];*/10;
			/*if(isMax)
				it.plus = 15;*/
			op = new ItemOption(NameOptionItem.HET_HAN);
			op.setValue(time);
			it.allOptionItem.put(op.getIDname(), op);
			it.setTimeHetHan(System.currentTimeMillis() + (long)(op.getValue()) * 60000);
		}
		it.setMysteryNumber((byte)1);
	}
	@Override
	public boolean isMagicChest() {
		return idTemplate == ItemTemplate.RUONG_MA_QUAI;
	}
	@Override
	public boolean isMagicKey() {
		return idTemplate == ItemTemplate.CHIA_MA_QUAI;
	}
	@Override
	public boolean isCongThucGhepDo() {
		return getItemTemplate().isItemDoPho();
	}
	@Override
	public boolean isNguyenLieuLucBao() {
		return getItemTemplate().type == Item.TYPE_NGUYEN_LIEU_LUC_BAO;
	}
	@Override
	public boolean isHuyenTinh() {
		return idTemplate == ItemTemplate.HUYEN_TINH_CAP1 || idTemplate == ItemTemplate.HUYEN_TINH_CAP2 || idTemplate == ItemTemplate.HUYEN_TINH_CAP3 ||
				idTemplate == ItemTemplate.HUYEN_TINH_CAP4 || idTemplate == ItemTemplate.HUYEN_TINH_CAP5;
	}
	@Override
	public boolean isNguyenLieuHiem() {
		return idTemplate == ItemTemplate.HUYEN_VIEM_THIET || idTemplate == ItemTemplate.LINH_THACH || idTemplate == ItemTemplate.DIA_LONG_BI
				|| idTemplate == ItemTemplate.THIEN_LONG_BI || idTemplate == ItemTemplate.HUYEN_TINH_CAP1 || idTemplate == ItemTemplate.NGU_HANH_KHOANG
				|| idTemplate == ItemTemplate.THEP_TINH_LUYEN || idTemplate == ItemTemplate.DONG_TINH_LUYEN || idTemplate == ItemTemplate.AM_THACH || idTemplate == ItemTemplate.DUONG_THACH;
	}
	@Override
	public boolean isNguyenLieuGhepDo() {
		return isManhAn() || isNglNangCapPhiPhong() || isCongThucGhepDo() || isNguyenLieuLucBao();
	}
	public String getCongThucGhepDo(){
		if(!isCongThucGhepDo()||vNglGhep.size() == 0)
			return "";
		String info = "\n"+"Nguyên liệu:";
//		ItemGhepDo it = new ItemGhepDo(CongThucGhepDo.listNguyenLieuGhep[idPart][i][0][j],sl);
		boolean isHaveHuyenTinh=false;
		for(int i = 0;i<vNglGhep.size();i++){
			ItemGhepDo it = vNglGhep.get(i);
			ItemTemplate temp = Map.All_ITEM_TEMPLATE.get(it.idTemplate);
			if(temp!=null)
				info += "\n"+temp.name+(temp.color > 0?" ("+getColorName(temp.color)+")":"") +":"+it.quantity;
			if(it.isHuyenTinh())
				isHaveHuyenTinh=true;
		}
		if(!isHaveHuyenTinh){
			ItemGhepDo it = new ItemGhepDo(ItemTemplate.HUYEN_TINH_CAP1,1);
			ItemTemplate temp = Map.All_ITEM_TEMPLATE.get(it.idTemplate);
			if(temp!=null)
				info += "\n"+temp.name+(temp.color > 0?" ("+getColorName(temp.color)+")":"") +":"+it.quantity;
			vNglGhep.add(it);
		}
		return info;
	}
	public static String getColorName(byte color){
		if(color == COLOR_ORANGE)
			return "cam";
		if(color == COLOR_VIOLET)
			return "tím";
		if(color == COLOR_YELLOW)
			return "vàng";
		if(color == COLOR_BLUE)
			return "xanh";
		return "trắng";
	}
	public void genNguyenLieuGhepManhTrangBi(){
		if(!isCongThucGhepDo()||vNglGhep.size()>0)
			return;
		Vector<ItemGhepDo> vnguyenlieu = new Vector<ItemGhepDo>();
		short idPart = getItemTemplate().idPart;
		for(int i = 0;i < CongThucGhepDo.listNguyenLieuGhep[idPart].length;i++){
			for(int j = 0;j< CongThucGhepDo.listNguyenLieuGhep[idPart][i][0].length;j++){
				int sl = CongThucGhepDo.listNguyenLieuGhep[idPart][i][1][0];
				if(CongThucGhepDo.listNguyenLieuGhep[idPart][i][1].length > 1){
					sl = Util5L.getRandomMinMax(CongThucGhepDo.listNguyenLieuGhep[idPart][i][1][0],CongThucGhepDo.listNguyenLieuGhep[idPart][i][1][1]);
				}
				ItemGhepDo it = new ItemGhepDo(CongThucGhepDo.listNguyenLieuGhep[idPart][i][0][j],sl);
				vnguyenlieu.add(it);
			}
			vNglGhep.add(vnguyenlieu.get(Map.r.nextInt(vnguyenlieu.size())));
			vnguyenlieu.removeAllElements();
		}
	}
	@Override
	public Vector<ItemGhepDo> getNguyenLieuDoPho() {
		boolean isHaveHuyenTinh=false;
		for(int i = 0;i<vNglGhep.size();i++){
			ItemGhepDo it = vNglGhep.get(i);
			if(it.isHuyenTinh()){
				isHaveHuyenTinh=true;
				break;
			}
		}
		if(!isHaveHuyenTinh){
			ItemGhepDo it = new ItemGhepDo(ItemTemplate.HUYEN_TINH_CAP1,1);
			vNglGhep.add(it);
		}
		return vNglGhep;
	}
	@Override
	public boolean isManhLucBao() {
		return getItemTemplate().isManhLucBao();
	}
	@Override
	public boolean isItem2011() {
		if(idTemplate == ItemTemplate.LONG_DEN_HOA_SEN || idTemplate == ItemTemplate.LONG_DEN_BI_NGO || idTemplate == ItemTemplate.LONG_DEN_DI_THU)
			if(getOption(NameOptionItem.HET_HAN)==null)
				return true;
		return	false;
	}
	@Override
	public byte getIndexGhepDo() {
		if(isManhLucBao() || isNguyenLieuLucBao() )
			return (byte)getItemTemplate().idPart;
		if(isManhAn()||isNglNangCapPhiPhong())
			return 4;
		return super.getIndexGhepDo();
	}
	@Override
	public byte getIndexGhepTrangBiLucBao() {
		if(isManhLucBao())
			return (byte)getItemTemplate().idPart;
		if(isDaTinhLuyen())
			return 0;
		return super.getIndexGhepTrangBiLucBao();
	}
	@Override
	public byte getIndexNangCapItemLB() {
		if(isItemLucBao()){
			return 0;
		}
		if(isItemTinhLuyenLucBao()){
			return 1;
		}
		if(isHuyenTinh()){
			return 2;
		}
		return super.getIndexNangCapItemLB();
	}
	@Override
	public boolean isItemTinhLuyenLucBao() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 12 && getPlus() >= 10 && colorName < COLOR_GREEN;
	}
	@Override
	public boolean isItemLucBao() {
		return Map.All_ITEM_TEMPLATE.get(idTemplate).type >= 0 && Map.All_ITEM_TEMPLATE.get(idTemplate).type <= 12 
				&& colorName == Item.COLOR_GREEN;
	}
	@Override
	public boolean canRefine() {
		if(!isItemLucBao())
			return false;
		if(idTemplate == ItemTemplate.NHAN_HOA_HALLOWEEN || idTemplate == ItemTemplate.NHAN_MOC_HALLOWEEN)
			return false;
		if(getMysteryNumber() > 4)
			return false;
		return true;
	}
	@Override
	public byte getLevelDaHuyenTinh() {
		if(idTemplate == ItemTemplate.HUYEN_TINH_CAP1)
			return 1;
		if(idTemplate == ItemTemplate.HUYEN_TINH_CAP2)
			return 2;
		if(idTemplate == ItemTemplate.HUYEN_TINH_CAP3)
			return 3;
		if(idTemplate == ItemTemplate.HUYEN_TINH_CAP4)
			return 4;
		if(idTemplate == ItemTemplate.HUYEN_TINH_CAP5)
			return 5;
		return super.getLevelDaHuyenTinh();
	}
	@Override
	public boolean isDaTinhLuyen() {
		return idTemplate == ItemTemplate.DA_TINH_LUYEN;
	}
	@Override
	public boolean isItemGiangSinh() {
		return isHoaGS() || isNguyenlieuGS() || isHopQuaGS() || isHopQuaNoel() || idTemplate==ItemTemplate.NOEL_NAM || idTemplate == ItemTemplate.NOEL_NU || isKeoGay() || getItemTemplate().type == TYPE_EVENT_GS;
	}
	@Override
	public boolean isItemLucBaoLoi() {
		return  (idTemplate == ItemTemplate.AO_DINH_QUOC || idTemplate == ItemTemplate.NON_DINH_QUOC || idTemplate == ItemTemplate.DAI_DINH_QUOC || idTemplate == ItemTemplate.GIAY_DINH_QUOC || idTemplate == ItemTemplate.GANG_DINH_QUOC
				|| idTemplate == ItemTemplate.AO_AN_BANG || idTemplate == ItemTemplate.NHANTRAI_AN_BANG || idTemplate == ItemTemplate.NHANPHAI_AN_BANG || idTemplate == ItemTemplate.NGOCBOI_AN_BANG || idTemplate == ItemTemplate.DAYCHUYEN_AN_BANG
				|| idTemplate == ItemTemplate.AO_NGUYET_ANH || idTemplate == ItemTemplate.GIAY_NGUYET_ANH || idTemplate == ItemTemplate.GANG_NGUYET_ANH || idTemplate == ItemTemplate.NHANTRAI_NGUYET_ANH || idTemplate == ItemTemplate.NHANPHAI_NGUYET_ANH)
				&& colorName < COLOR_GREEN;
	}
	@Override
	public boolean isCayNeu() {
		return idTemplate == ItemTemplate.CAY_NEU;
	}
	@Override
	public boolean isTienDanTet() {
		return idTemplate == ItemTemplate.TIEN_DAN_TET;
	}
	@Override
	public boolean isBanhChungBanhGiay() {
		return idTemplate == ItemTemplate.BANH_CHUNG || idTemplate == ItemTemplate.BANH_DAY;
	}
	@Override
	public boolean isComNep() {
		return idTemplate == ItemTemplate.COM_NEP;
	}
	@Override
	public boolean isBanhChung() {
		return idTemplate == ItemTemplate.BANH_CHUNG;
	}
	@Override
	public boolean isSinhLeVuaHung() {
		return idTemplate == ItemTemplate.NGA_VOI || idTemplate == ItemTemplate.CUA_GA|| idTemplate == ItemTemplate.MAO_NGUA;
	}
	@Override
	public boolean isLbHoVe() {
		return getItemTemplate().type == TYPE_LB_HO_VE;
	}
	@Override
	public byte getHe() {
		return he;
	}
	@Override
	public boolean isPhieuCongDuc() {
		return idTemplate == ItemTemplate.PHIEU_CONG_DUC;
	}
	@Override
	public boolean isNganPhieu() {
		return idTemplate == ItemTemplate.NGAN_PHIEU;
	}
	@Override
	public boolean isNglCaiTaoPPDacBiet(Actor pp) {
//		if(typepp == -1){
//			if(idTemplate == ItemTemplate.DIA_LONG_BI || idTemplate == 988 || idTemplate == ItemTemplate.DA_CUONG_HOA_3 || idTemplate == ItemTemplate.KIM_KHAU_NGU_SAC || 
//					idTemplate == ItemTemplate.NGU_HANH_KHOANG ||	idTemplate == ItemTemplate.THEP_TINH_LUYEN || idTemplate == ItemTemplate.THIEN_LONG_BI || idTemplate == 991 ||
//					idTemplate == ItemTemplate.AM_THACH || idTemplate == 973 || idTemplate == ItemTemplate.DUONG_THACH || idTemplate == 972 || idTemplate == ItemTemplate.DONG_TINH_LUYEN ||
//					idTemplate == ItemTemplate.LINH_THACH || idTemplate == 979)
//				return true;
//		}
//		if(typepp>-1)
//			for(int i = 0;i<ItemTemplate.nglCaiTaoPP[typepp].length;i++)
//				if(idTemplate == ItemTemplate.nglCaiTaoPP[typepp][i])
//					return true;
		if(pp!=null){
			Vector<Short> allNguyenLieuCT = pp.getAllNguyenLieuCaiTaoPP();
			for(int i = 0;i<allNguyenLieuCT.size();i++)
				if(idTemplate == allNguyenLieuCT.get(i)){
					return true;
				}
		}else{
			if(isNguyenLieuLucBao()||isNglGhepPhiPhong())
				return true;
		}
		return false;
	}
	@Override
	public boolean ppHaveSpecialOption() {
		for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
			if(getOption(OPTION_SPECIAL_PP[i])!=null)
				return true;
			if(getOption(OPTION_SPECIAL_PP_AVAILABLE[i])!=null)
				return true;
		}
		return false;
	}
	@Override
	public boolean canNormalRollOptionPP() {
		if(getSoDongXuatHien() > 0){
			if(getSoDongXuatHien() == 1){
				boolean haveDongAn = false;
				for(int i = 0;i<OPTION_SPECIAL_PP.length;i++){
					if(getOption(OPTION_SPECIAL_PP[i])!=null){
						haveDongAn = true;
						break;
					}
					if(getOption(OPTION_SPECIAL_PP_AVAILABLE[i])!=null){
						haveDongAn = true;
						break;
					}
				}
				if(haveDongAn){
					return false;
				}
			}
		}
		if(getPlus() < 5)
			return false;
		return true;
	}
	@Override
	public byte getIndexNglCaiTao() {
//		for(byte i = 0;i<ItemTemplate.nglCaiTaoPP.length;i++){
//			for(byte j = 0;j<ItemTemplate.nglCaiTaoPP[i].length;j++)
//				if(idTemplate == ItemTemplate.nglCaiTaoPP[i][j])
//					return j;
//		}
		for(byte i = 0;i < ItemTemplate.nglCTPP.length;i++){
			for(byte j = 0;j < ItemTemplate.nglCTPP[i].length;j++)
			if(idTemplate ==  ItemTemplate.nglCTPP[i][j])
				return i;
		}
		return -1;
	}
	public void genNguyenLieuCaiTaoPP(){
		if(!isPhiPhong()||isPhiPhongWC()/*||vNglCaiTaoPP.size()>0*/)
			return;
		if(getPlus() < 5)
			return;
		vNglCaiTaoPP.removeAllElements();
		for(int i = 0;i < ItemTemplate.nglCTPP.length;i++){
			short idNgl =  ItemTemplate.nglCTPP[i][Map.r.nextInt(ItemTemplate.nglCTPP[i].length)];
			vNglCaiTaoPP.add(idNgl);
		}
	}
	public String getNguyenLieuCaiTaoPhiPhong(){
		if(!isPhiPhong()||isPhiPhongWC()||vNglCaiTaoPP.size() == 0)
			return "";
		int sl=Char.SL_NGL_CAI_TAO_PP[getPlus()/8];
		String info = "\n"+"Nguyên liệu cải tạo:";
		for(int i = 0;i<vNglCaiTaoPP.size();i++){
			ItemTemplate temp = Map.All_ITEM_TEMPLATE.get(vNglCaiTaoPP.get(i));
			if(temp!=null)
				info += "\n"+temp.name+":"+sl;
		}
		info+="\n"+ "(Chi phí: 100 lượng)";
		info+="\n"+ "Độ bền: "+doben+"%";
		return info;
	}
	@Override
	public Vector<Short> getAllNguyenLieuCaiTaoPP() {
		return vNglCaiTaoPP;
	}
	@Override
	public void subDoBen(byte quan) {
		doben-=quan;
		if(doben < 0)
			doben = 0;
	}
	@Override
	public void setDoBen(byte db) {
		doben = db;
	}
	@Override
	public byte getDoBen() {
		return doben;
	}
	@Override
	public boolean isNgocRuongMaQuai() {
		return idTemplate>=ItemTemplate.HOANG_NGOC&&idTemplate<=ItemTemplate.KIM_CUONG_NGOC;
	}
	@Override
	public boolean isTuiNhatNgoc() {
		return idTemplate == ItemTemplate.TUI_NHAT_NGOC;
	}
	@Override
	public boolean isBanCoPhu() {
		return idTemplate==ItemTemplate.BAN_CO_PHU;
	}
	@Override
	public boolean isNguTinhBua() {
		return idTemplate==ItemTemplate.NGU_TINH_BUA;
	}
	public boolean isTienHac(){
		return idTemplate==ItemTemplate.TIEN_HAC;
	}
	public boolean isSoi(){
		return idTemplate==ItemTemplate.SOI_XAM;
	}
	public boolean isHeoRung(){
		return idTemplate==ItemTemplate.HEO_RUNG;
	}
	public boolean isThuyKyLan(){
		return idTemplate==ItemTemplate.THUY_KY_LAN;
	}
	public boolean isHoaKyLan(){
		return idTemplate==ItemTemplate.HOA_KY_LAN;
	}
	@Override
	public boolean isTrungGiangSinhCam() {
		return idTemplate==ItemTemplate.TRUNG_GIANG_SINH_CAM;
	}
	@Override
	public boolean isTrungGiangSinhXanh() {
		return idTemplate==ItemTemplate.TRUNG_GIANG_SINH_XANH;
	}
	@Override
	public boolean isTrungThuCuoi() {
		return idTemplate==ItemTemplate.TRUNG_HEO_RUNG
				||idTemplate==ItemTemplate.TRUNG_SOI
				||idTemplate==ItemTemplate.TRUNG_TIEN_HAC
				||idTemplate==ItemTemplate.TRUNG_HOA_KY_LAN
				||idTemplate==ItemTemplate.TRUNG_THUY_KY_LAN;
	}
	public boolean isTrungTienHac(){
		return idTemplate==ItemTemplate.TRUNG_TIEN_HAC;
	}
	@Override
	public boolean isItemThuCuoi() {
		return isTienHac()||isSoi()||isHeoRung()||isHoaKyLan()||isThuyKyLan();
	}
	@Override
	public boolean isBanDoKhoBau() {
		return idTemplate==ItemTemplate.BAN_DO_KHO_BAU;
	}
	public boolean isManhBanDoKhoBau(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_KHO_BAU_1||idTemplate==ItemTemplate.MANH_BAN_DO_KHO_BAU_2||idTemplate==ItemTemplate.MANH_BAN_DO_KHO_BAU_3;
	}
	public boolean isManhBanDoKhoBau1(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_KHO_BAU_1;
	}
	public boolean isManhBanDoKhoBau2(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_KHO_BAU_2;
	}
	public boolean isManhBanDoKhoBau3(){
		return idTemplate==ItemTemplate.MANH_BAN_DO_KHO_BAU_3;
	}
	@Override
	public boolean isItemCanUnlock() {
		return lock==1&&getOption(NameOptionItem.SO_LAN_MO_KHOA)!=null;
	}
}
