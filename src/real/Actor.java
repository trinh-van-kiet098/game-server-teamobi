package real;

import io.Message;
import io.Session;

import java.util.Hashtable;
import java.util.Vector;

import data.GemItem;
import data.Item;
import data.ItemGhepDo;
import data.ItemOption;
import data.ItemTemplate;
import data.Potion;


public class Actor {
	/**
	 * 
	 */
	public static final byte CAT_PLAYER = 0;
	public static final byte CAT_MONSTER = 1;
	public static final byte CAT_NPC = 2;
	public static final byte CAT_ITEM = 3;
	public static final byte CAT_POTION = 4;
	public static final byte CAT_PARTY = 5;
	public static final byte CAT_MATERIAL = 6;
	public static final byte CAT_SPECIAL_ITEM = 7;
	public static final byte ANIMAL_ITEM = 8;
	public static final byte CAT_THUC_AN = 9;
	
	
	public static final byte CAT_MY_GROUND = 10;
	public static final byte CAT_MY_TREE = 11;
	public static final byte CAT_PET = 12;
	public static final byte CAT_TREE = 13;
	
	public static final byte CAT_ITEM_QUEST=14;
	
	public static final byte CAT_EXPLOTION = 126;
	
	public static final byte CAT_HUY_GIAN_HANG = 127;
	
//	public static final byte CAT_PET = 10;
	public long time_drop = Long.MAX_VALUE;
//	public int idPartyBoss=0;
	public short type;
	public byte cat;
	public short id,level;// nếu là item thì cho biet item dang thuoc so huu doi tuong nao trong game, real hay char,...
	public Map map;
//	public long timeBeStune;
	public int x, y;
	public int region=0;
	public short idicon;
//	public byte mysteryNumber;
	public Actor(){
	}
	public void setRandomOptionItem(Char p){
		
	}
	public short getType(){
		return type;
	}
	public int getPcGiamTacDungOption(int idOption){
		return 0;
	}
	public int getIdTrade(){
		return -1;
	}
	public void setIdTrade(int id){
		
	}
	public void setPriceSellChar(int price){
		
	}
	public void updateTimeHetHan(){
		
	}
	public void updateTime2Upgrade(){
		
	}
	public void updateTimePetActive(short idOption){
	}
	public Actor clone(){
		return null;
	}
	public byte getColorItem()
	{
		return 0;
	}
	public void setPlus(int plus){
		
	}
	public byte getPlus(){
		return 0;
	}
	public short getIDIcon()
	{
		return 0;
	}
	public byte getCharClass(){
		return 5;
	}
	public void setPosRing(int pos){
		
	}
	public byte getPosRing(){
		return Char.POS_RING_LEFT;
	}
	public void setType(int type){
		this.type=(byte)type;
	}
	public boolean moved = true,isSelling;
	public Actor(byte catagory) {
		cat = catagory;
	}
	public void setTimePetActive(long time){
		
	}
	public void addQuantity(int value){
	}
	public void setQuantity(int value){
	}
	public Actor getItemInventory(int id){
		return null;
	}
	public ItemTemplate getItemTemplate(){
		return null;
	}
	public int getTypeTemplate(){
		return 0;
	}
	public int getLock(){
		return 0;
	}
	public void setLock(int lock){
		
	}
	public int getIdTemplate(){
		return 0;
	}
	public boolean near(Actor p2,int distance) {
		if(p2==null)
			return false;
		if(p2.region!=region)
			return false;
		return (Math.abs(x - p2.x) <= distance && Math.abs(y - p2.y) <= distance);
	}
	public boolean near(int x1,int y1,int x2,int y2,int distance){
		return (Math.abs(x1 - x2) <= distance && Math.abs(y1 - y2) <= distance);
	}
	public int getX(int inCountry){
		return x;
	}
	public int getY(int inCountry){
		return y;
	}
	public boolean isLenhBaiNguHanh(){
		return false;
	}
	public boolean isLenhBaiGiaToc(){
		return false;
	}
	public boolean isItemUminhGioiChi(){
		return false;
	}
	public boolean isItemGoup(){
		return false;
	}
	public boolean isUyThacLenh(){
		return false;
	}
	public boolean isUyThacLenhCaocap(){
		return false;
	}
	public boolean isHp(){
		return false;
	}
	public boolean isMp(){
		return false;
	}
	public boolean isBanhBaoNhanThit(){
		return false;
	}
	public boolean isDaoTien(){
		return false;
	}
	public boolean isThucAn(){
		return false;
	}
	public boolean isItemClan(){
		return false;
	}
	public boolean isItemThoiTrang(){
		return false;
	}
	public boolean isItemQuest(){
		return false;
	}
	public boolean isPotion(){
		return false;
	}
	public boolean isMaterial(){
		return false;
	}
	public boolean isDaCuongHoa1(){
		return false;
	}
	public boolean isDaCuongHoa2(){
		return false;
	}
	public boolean isDaCuongHoa3(){
		return false;
	}
	public boolean isRing(){
		return false;
	}
	public boolean isLongDenTha(){
		return false;
	}
	public boolean isItem(){
		return false;
	}
	public boolean isVeBanHang(){
		return false;
	}
	public boolean isX3Exp(){
		return false;
	}
	public boolean isX2ExpByTime(){
		return false;
	}
	public boolean isX50ExpByTime(){
		return false;
	}
	public boolean isTayLuyenDan(){
		return false;
	}
	public boolean isHoiNguyenDan(){
		return false;
	}
	public boolean isRuongQua(){
		return false;
	}
	public boolean isBuaDietMa(){
		return false;
	}
	public boolean isBuaVeLang() {
		return false;
	}
	public boolean isBookSkill(){
		return false;
	}
	public boolean isXu(){
		return false;
	}
	public boolean isLuong(){
		return false;
	}
	public boolean isBuaMayMan(){
		return false;
	}
	public boolean isBuaBaoHo(){
		return false;
	}
	public boolean isChest(){
		return false;
	}
	public boolean isLongDen(){
		return false;
	}
	public boolean isBanhTrungThu(){
		return false;
	}
	public boolean isHopBanhTT(){
		return false;
	}
	public boolean isItemCT(){
		return false;
	}
	public boolean isManhAn(){
		return false;
	}
	public boolean isPet(){
		return false;
	}
	public boolean isRuongCT(){
		return false;
	}
	public boolean isItemTeam(){
		return false;
	}
	public String getName() {
		return "";
	}
	public String getNameSend2Client() {
		return "";
	}
	public int getQuantity(){
		return 0;
	}
	public int subQuantity(int sl){
		return 0;
	}
	public int getTimeReborn(){
		return -1;//-1 la boss, khi chet thi huy khoi client
	}
	public boolean isMonsterHangDong(){
		return false;
	}
	public boolean isMonsterHangDongTang1(){
		return false;
	}
	public boolean isMonsterVantieu(){
		return false;
	}
	public int getOwnerID(){
		return -1;
	}
	public boolean isMonter(){
		return false;
	}
	public boolean isBoss76(){
		return false;
	}
	public boolean isMonsterPhoBan(){
		return false;
	}
	public boolean isMonsterCT(){
		return false;
	}
//	public boolean isBossPhoBan(){
//		return false;
//	}
	public int getCharID() {
		return -1;
	}
	public boolean isRuongVanTieu(){
		return false;
	}
	public boolean isRuongCuopTieu(){
		return false;
	}
	public void setNguoiTuyet(int id){
		
	}
	public String getInfoBasic(){
		return "";
	}
	public Hashtable<Short, ItemOption> getAllOption(){
		return null;
	}
	public String getAllOptionSave(){
		return "";
	}
	public String getInfoSave(){
		return "";
	}
	public short getLevel() {
		return -1;
	}

	public void update() {

	}

	public void sendToNearPlayer(Message m) {
	}

	public void sendMessage(Message m) {

	}

	public int getXpReceive(int hpLost, int lvChar,Char p) {
		return 1;
	}

	public int getXpPetRecive(int lvChar) {
		return 1;
	}

	public int getXpClanReceive(int lvChar) {
		return 1;
	}

	public Session getSession() {
		return null;
	}

	public void actorDie() {
	}

	public int getDefend() {
		return 0;
	}

	public int getLevelSkill(int idskill) {
		return 0;
	}
	public MonsterTemplate getMonsterTemplate(){
		return null;
	}
	public Vector<Item>dropItem(){
    	return null;
    }
	public void doUseItem(short idTemplate,int sl,int lock){
		
	}
    public Vector<GemItem>dropAllGemItem(){
    	return null;
    }
    public Vector<Potion>dropPotion(Char p){
    	return null;
    }
    public GemItem dropGemItem(){
    	return null;
    }
    public void setTimeReBornInEvent(long time){
    	
    }
    public int getRankClan(){
    	return -1;
    }
    public int getRangeAttack(){
    	return 48;
    }
    
    public int getResistPhysicDam(){
		return 0;
	}
	public int getResistIceDam(){
		return 0;
	}
	public int getResistFireDam(){
		return 0;
	}
	public int getResistElectricDam(){
		return 0;
	}
	public int getResistPoisonDam(){
		return 0;
	}
	public int getResistMagicDam(){
		return 0;
	}
	public int getResistLightDam(){
		return 0;
	}
	public boolean checkDropItem(){
		return true;
	}
	public boolean isItemEvent(){
		return false;
	}
	
	public int getThroughArmor(int idskill) {
		return 0;
	}
	public boolean haveThroughArmor(int idskill) {
		
		return Map.r.nextInt(100)<=getThroughArmor(idskill);// 5 xay ra xuyen giap
	}
	
	public int getStealHpMp(byte type,int idskill) {
		return 0;
	}
	public boolean haveStealHpMp(byte type,int idskill) {

		return false;
	}
	public int StealHp(int damage, LiveActor actor,int idskill) {
		return 0;
	}
	
	public boolean ThroughArmor(LiveActor actor,int  idskill) {
		return false;
	}
	public int StealMp(int damage, LiveActor actor,int  idskill) {

		return 0;
	}
	public int getBackDam() {
		return 0;
	}
	public int getChangeStPhanDon(LiveActor actor){
		return 0;
	}
	public boolean haveBackDam() {
		//Mac dinh xay ra la 30% phan lai
		//chua co con quai nao phan dame
		return Map.r.nextInt(100)<= getBackDam();
	}
	public int getPcHoaGiaiSatThuong(){
		return 0;
	}
	public int getTrietTieuSatThuong(){
		return 0;
	}
	public int getPcGiamSatThuong(){
		return 0;
	}
	public int getPcBaoHo(){
		return 0;
	}
	public int BackDam(int damage, LiveActor actor) {
		return 0;
	}
	public void onDie(LiveActor actor,int reason,LiveActor killer) {
	}
	public int getXuReceive(Char p){
		return 0;
	}
	public boolean canGetExp(){
		return true;//(getMonsterTemplate().id==13||getMonsterTemplate().id==16)?false:true;		
	}
	public int getHp() {
		return 0;
	}
	public int getMp() {
		return 0;
	}
	public int getMaxQuantity(){
		return 32000;
	}
	public int getMaxHp() {
		return 0;
	}
	public int getMaxMp() {
		return 0;
	}
	public void setHp(int hp) {
	}
	public void setMp(int mp) {
	}
	public int CritDame(int damage, LiveActor actor,int idskill) {
		return 0;
	}
	public int getCritical(LiveActor target) {
		return 0;
	}
	public boolean havecrit(LiveActor target) {
		return false;
	}
	public boolean canDodge() {
		return  Map.r.nextInt(100)<=getDodge();
	}
	public int getDodge() {
		return 0;
	}
	public boolean havePcEffDamPhysic(int maxPC,LiveActor actor, int damage) {
		return false;
	}
	public boolean havePcEffDamIce(int maxPC,LiveActor actor, int damage) {

		return false;
	}
	public boolean havePcEffDamFire(int maxPC,LiveActor actor, int damage) {
		return false;
	}
	public boolean havePcEffDamElectric(int maxPC,LiveActor actor, int damage) {
		return false;
	}
	public boolean havePcEffDamPoison(int maxPC,LiveActor actor, int damage) {
		return false;
	}
	public boolean havePcEffDamMagic(int maxPC,LiveActor actor, int damage) {
		return false;
	}
	public boolean havePcEffDamHoly(int maxPC,LiveActor actor, int damage) {
		return false;
	}
	protected short getDropHpLevel(){
		if(level<=10)
		return 0;//binh nho
		else if(level<=20)
			return 1;//binh vưa
		else
			return 2;
	}
	protected short getDropMpLevel(){
		if(level<=10)
			return 3;//binh nho
			else if(level<=20)
				return 4;//binh nho 
			else
				return 5;
	}
	public int[] getPcUpDamBuff() {
		int pc[]= new int[7];
		return pc;
	}
	public int[] getPcSubDamBuff() {
		int pc[]= new int[7];
		return pc;
	}
	public int getPcSubDefBuff() {
		int def = 0;		
		return def; 
	}
	public int getPcUpDefBuff() {
		int def = 0;		
		return def; 
	}
	
	public int[] getPcSubResistBuff() {
		int pc[]= new int[7];
		return pc;
	}
	public int[] getPcUpResistBuff() {
		int pc[]= new int[7];
		return pc;
	}
	/**
	 * Tra ve la quai chi dong hay bi dong
	 * @return
	 */
	public boolean isActive(){
		return false;
	}

	public int getTimeLive() {
		return Monster.timeReBorn/1000;
	}
	public void loadsubBoss(){
	}
	public boolean isCharBot(){
		return false;
	}
	public boolean isCapcha(){
		return false;
	}
	public boolean isEliteBoss(){
		return false;
	}
	public boolean isBoss(){
		return false;
	}
	public boolean isBossHangNgay(){
		return false;
	}
	public boolean isNtMonter(){
		return false;
	}
	public boolean isMine(){
		return false;
	}
	public boolean isMineMonter(){
		return false;
	}
	public boolean isMinion(){
		return false;
	}
	public boolean isTruTrungTam(){
		return false;
	}
	public boolean isTruCongThanh(){
		return false;
	}
	public void genLuong(Char p){
		/*Potion ps = new Potion((short)-2,ShopTemplate.TYPE_LUONG,1);
		if(map.addItemDropInMap(ps)){
			ps.x=this.x;
			ps.y=this.y;
			ps.belongUser= p.charDBID;
			p.sendMessage(map.writeActorDrop(ps,this.id,1+" ngọc",p.id));
		}*/
	}
	public String getNameClan(){
		return "";
	}
	public String getAliasNameClan(){

		return "";
	}
	public int getIdClan(){
		return -1;
	}

	public short getIconClan(){
		return -1;
	}
	 public boolean  isMonterNGaTu(){
		return false;
	 }
	 public int getDeltaDam(LiveActor p){
		  return 0;
	 } 
	 public int getDeltaDefend(LiveActor p){
		 return 0;
	 }
	public Message writeActorPos() {
		return null;
	}	
	public boolean isServerControl(){	
		return false;
	}
	public void setSpee(byte speed){
	}
	public boolean isBossHangDong(){
		return false;
	}
	public boolean isBoomMonster(){
		return false;
	}
	public Message createMsgActorDie() {
		return null;
	}
	public void autoDie(LiveActor actor) {
		
	}
	public boolean cantrade() {
		return false;
	}
	public boolean canSell() {
		return false;
	}
	public boolean canSellShop(){
		return !isItemQuest()&&!isBookSkill()&&!isBuaVeLang();
	}
	public boolean canUpgrade(){
		return false;
	}
	public int getPriceSell() {
		return 0;
	}
	
	public int getPriceSellstore()
	{
		return 0;
	}
	public int getMaxPriceCharSell(){
		return 0;
	}
	public int getMoneyType()
	{
		return 0;
	}
	public int getChinhXac(){
		return 0;
	}
	public int getNetranh(){
		return 0;
	}
	
	
   
   public static void updateInventory(Char p){
		p.sendMessage(MessageCreator.createCharInventoryMessage(p,"updateInventory actor"));
//   	switch (cat) {
//		case CAT_ITEM: 
//			p.sendMessage(MessageCreator.updateInfoItem(p, cat));
//			break;
//		case CAT_ITEM_QUEST:
//			p.sendMessage(MessageCreator.createCharInventoryMessage(p, cat));
//			break;
//		case CAT_POTION:
//			p.sendMessage(MessageCreator.createCharInventoryMessage(p, cat));
//			break;
//		case CAT_MATERIAL:
//			p.sendMessage(MessageCreator.createCharInventoryMessage(p, cat));
//			break;
//		}
   }
   	public int getTypePk(){
		 return -1;
	}
   	public int getIdPartyWithFriend(Char charget){
		return -1;
	}
	public boolean canFocus(LiveActor p){
		 return true;
	}
	public int getColorNameMonster(){
		return 0;
	}
	public boolean canFight(Actor actor){
		return false;
	}
	public String getNameThachDau(){
		return null;
	}
	public String getNameThachDauPK(){
		return null;
	}
	public String getNameLoiDai(){
		return null;
	}
	public boolean isThucVat(){
		return false;
	}
	public boolean isDongVat(){
		return false;
	}
	public boolean isTinhAnh(){
		return false;
	}
	public boolean isThuLinh(){
		return false;
	}
	public boolean isHuman(){
		return false;
	}
	public boolean isNhom(){
		return false;
	}
	public boolean isTieuHo(){
		return false;
	}
	public void sendMenuDie(String lydo){}
	public boolean isDie(){
		return false;
	}
	public void changeToNpc(int id){
		
	}
	public boolean isDoTe(){
		return false;
	}
	public short getIdEffect(){
		return -1;
	}
	public byte getIdOcuonghoa(){
		return -1;
	}
	public byte CapDaCuongHoa(){
		return 0;
	}
	public byte getMysteryNumber(){
		return 0;
	}
	public void setMysteryNumber(byte n){
//		mysteryNumber = n;
	}
	public int countMonsterMinion(){
		return 0;
	}
	public ItemOption getOption(short id){
		return null;
	}
	public int getGiamSatThuongQuai(){
		return 0;
	}
	public void setNameChar(String nameChar) {
		// TODO Auto-generated method stub
		
	}
	public boolean isItemAn(){
		return false;
	}
	public boolean isThanhLongAn(){
		return false;
	}
	public boolean isBachHoAn(){
		return false;
	}
	public boolean isHuyenVuAn(){
		return false;
	}
	public boolean isChuTuocAn(){
		return false;
	}
	public short getTypeAn(){
		return -1;
	}
	public boolean isBiMa(){
		return false;
	}
	public boolean isHopQuaHalloween(){
		return false;
	}
	public boolean isKeoHalloween(){
		return false;
	}
	public boolean haveCamDS(){
		return false;
	}
	public boolean haveGiet_HoiHP(){
		return false;
	}
	public boolean haveDes_Boss_Regen(){
		return false;
	}
	public short[] getArrayPart() {
		return getItemTemplate().arrayPart;
	}
	public boolean isItemHead(){
		return false;
	}
	public byte getLoaiManhAn(){
		return -1;
	}
	public boolean isKieuAn(byte kieuan){
		return false;
	}
	public byte getTeamCT(){
		return -1;
	}
	public int getCattalory(){
		return cat;
	}
	public boolean isManhAnThanhLong(){
		return false;
	}
	public boolean isManhAnBachHo(){
		return false;
	}
	public boolean isManhAnHuyenVu(){
		return false;
	}
	public boolean isManhAnChuTuoc(){
		return false;
	}
	public boolean isMonsterNV(){
		return false;
	}
	public boolean isHopQuaGS(){
		return false;
	}
	public boolean isHoaGS(){
		return false;
	}
	public boolean isHoaHong(){
		return false;
	}
	public boolean isNguyenlieuGS(){
		return false;
	}
	public boolean isNguoiTuyet(){
		return false;
	}
	public boolean isGlobalBoss(){
		return false;
	}
	public boolean isKeoGay(){
		return false;
	}
	public int getPcXuRoi(){
		return 0;
	}
	public int getPcHoaNguoiTuyet(){
		return 0;
	}
	public boolean isHopQuaNoel(){
		return false;
	}
	public boolean isDaChuyenHoa(){
		return false;
	}
	public boolean canChuyenHoa(){
		return false;
	}
	public byte getLevelDaChuyenHoa(){
		return -1;
	}
	public boolean isNglGhepPhiPhong(){
		return false;
	}
	public boolean isNglNangCapPhiPhong(){
		return false;
	}
	public boolean isPhiPhong(){
		return false;
	}
	public boolean isThuocNhuomPP(){
		return false;
	}
	public boolean isLuaPP(){
		return false;
	}
	public boolean isDaMemPP(){
		return false;
	}
	public boolean isChiPP(){
		return false;
	}
	public boolean isKimPP(){
		return false;
	}
	public boolean isLongThuPP(){
		return false;
	}
	public byte getsloption(){
		return 0;
	}
	public void setsloption(byte sloption){
		
	}
	public void upgradePhiPhong(Char p){
		
	}
	public boolean isPhiPhongChuaGiamDinh(){
		return false;
	}
	public void giamdinhphiphong(){
	}
	public boolean isTieuXa(){
		return false;
	}
	public Clan getClan() {
		return null;
	}
	public boolean isQuaThuHoach(){
		return false;
	}
	public boolean isQuaHoangKim(){
		return false;
	}
	public boolean isBaoLiXi(){
		return false;
	}
	public boolean isThuYeu(){
		return false;
	}
	public boolean isRuongPP(){
		return false;
	}
	public boolean cho_pet_an(Actor TypeThucAn,Char p){
		return false;
	}
	public boolean isThucAnPet(){
		return false;
	}
	public boolean isMonsterCatcher(){
		return false;
	}
	public boolean isTieuTuyetLong(){
		return false;
	}
	public boolean isChuotTuyet() {
		return false;
	}
	public boolean isCuuViHo(){
		return false;
	}
	public boolean isPetAttack(){
		return false;
	}
	public boolean isThucAnSucKhoePet(){
		return false;
	}
	public boolean isDayThung(){
		return false;
	}
	public boolean isNguyenLieuBang(){
		return false;
	}
	public boolean isPBChuaGiamDinh(){
		return false;
	}
	public boolean isPhapBao(){
		return false;
	}
	public boolean isItemGopBang(){
		return false;
	}
	public boolean isManhBanDo(){
		return false;
	}
	public boolean isManhBanDo1(){
		return false;
	}
	public boolean isManhBanDo2(){
		return false;
	}
	public boolean isManhBanDo3(){
		return false;
	}
	public boolean isManhBanDo4(){
		return false;
	}
	public boolean isMaterialBang(){
		return false;
	}
	public byte getPhamChatPhiPhong(){
		return -1;
	}
	public int getSoDongXuatHien(){
		return 0;
	}
	public boolean Rolling_PhiPhong_Option(Char p,byte type){
		return false;
	}
	public int SoLanCoTheRandom(){
		return 0;
	}
	public void createOptionPhapBao(Char p){
	}
	public boolean isTienDan(){
		return false;
	}
	public boolean isNguyenlieuArena(){
		return false;
	}
	/*public byte[] getDxyPhiPhong(int classId){
		return new byte[104];
	}*/
	public boolean isRuongTrangBi(){
		return false;
	}
	public boolean isItemSinhTuCoc(){
		return false;
	}
	public String getDateCreate(){
		return "";
	}
	public boolean isTuiQuaWC(){
		return false;
	}
	public boolean isBongBacWC(){
		return false;
	}
	public boolean isPhiPhongWC(){
		return false;
	}
	public boolean isBuaQuayLai(){
		return false;
	}
	public int getPointHoatDong(Char p){
		return 0;
	}
	public boolean isTuiHanhTrang(){
		return false;
	}
	public boolean isHoLo(){
		return false;
	}
	public byte getPosInvent(){
		return 0;
	}
	public void setPosInvent(int pos){
	}
	public boolean isVeThuVanMay(){
		return false;
	}
	public boolean isTrieuHoiLenh(){
		return false;
	}
	public boolean canSellMulti(){
		return false;
	}
	public boolean isBachBaoRuong(){
		return false;
	}
	public void vutPhapBao(){
	}
	public void updateTimeVut(){
	}
	public void huyVutPB(){
	}
	public boolean isItemHaveQuantity(){
		return false;
	}
	public boolean isClanBookSkill(){
		return false;
	}
	public int getPcSatThuongHe(){
		return 0;
	}
	public boolean isRuongThachDau(){
		return false;
	}
	public void updateTimeMoRuong(){
	}
	public void unlockItem(){
	}
	public boolean isItemTrangBi(){
		return false;
	}
	public int getPointItemPetEat(){
		return 0;
	}
	public int getPointItemThuEat(){
		return 0;
	}
	public boolean doEatItem(Actor item){
		return false;
	}
	public boolean canCuongHoaPet(){
		return false;
	}
	public void recooldownPet(){
	}
	public boolean isBuaBaoHoPet(){
		return false;
	}
	public boolean isItemFeedPet(){
		return false;
	}
	public boolean isItemFeedAnimal(Item it){
		return false;
	}
	public boolean isItemGetback(){
		return false;
	}
	public int getPriceGetBack() {
		return 0;
	}
	public boolean isPetCanAddSkill(){
		return false;
	}
	public boolean isBookSkillPet(){
		return false;
	}
	public int getRateAddSkillPet(Actor bookSkill){
		return 0;
	}
	public boolean isSkillPetAttack(){
		return false;
	}
	public boolean isSkillPetPassive(){
		return false;
	}
	public boolean isSkillPetBuff(){
		return false;
	}
	public void addSkill2Pet(Actor bookskill){
	}
	public int pcGiamSTLinhDong(){
		return 0;
	}
	public int getDyPaintPk(){
		return 0;
	}
	public String getNameTieu(){
		return "";
	}
	public void setNameTieu(String name){
	}
	public boolean isCuop(){
		return false;
	}
	public boolean isThuongNhan(){
		return false;
	}
	public void doPhanKich(Char chunhan,LiveActor target){
	}
	public boolean isBotThachDau(){
		return false;
	}
	public boolean isLinhThuDan(){
		return false;
	}
	public boolean petUseLinhThuDan(Actor kimdan,Char p){
		return false;
	}
	public boolean isTieuXaLenhX2(){
		return false;
	}
	public boolean isTieuXaLenhX3(){
		return false;
	}
	public boolean isHpNguaVanTieu(){
		return false;
	}
	public boolean isLenhBaiDoiTieuThuong(){
		return false;
	}
	public boolean isLenhBaiDoiTieuCaoCap(){
		return false;
	}
	public boolean isTheThemLuotVanTieu(){
		return false;
	}
	public boolean isPetMaxSkill(){
		return false;
	}
	public boolean isTrieuTapThanhVienBang(){
		return false;
	}
	public boolean isLeBaoLanhTho(){
		return false;
	}
	public boolean isNguoiRom(){
		return false;
	}
	public boolean canBeAttack(Char p){
		return true;
	}
	public boolean isItemSet(){
		return false;
	}
	public boolean isBiChienTruong(){
		return false;
	}
	public boolean isItemThoiTrangVuKhi(){
		return false;
	}
	public boolean isMagicChest(){
		return false;
	}
	public boolean isMagicKey(){
		return false;
	}
	public boolean isCongThucGhepDo(){
		return false;
	}
	public boolean isNguyenLieuGhepDo(){
		return false;
	}
	public boolean isNguyenLieuLucBao(){
		return false;
	}
	public boolean isHuyenTinh(){
		return false;
	}
	public Vector<ItemGhepDo> getNguyenLieuDoPho(){
		return null;
	}
	public boolean isManhLucBao(){
		return false;
	}
	public int getIdEffVuKhi(){
		return -1;
	}
	public boolean isItem2011(){
		return false;
	}
	public byte getIndexGhepDo(){
		return -1;
	}
	public byte getIndexGhepTrangBiLucBao(){
		return -1;
	}
	public boolean isItemTinhLuyenLucBao(){
		return false;
	}
	public boolean isItemLucBao(){
		return false;
	}
	public byte getLevelDaHuyenTinh(){
		return 0;
	}
	public boolean canRefine(){
		return false;
	}
	public boolean isDaTinhLuyen(){
		return false;
	}
	public byte getIndexNangCapItemLB(){
		return -1;
	}
	public boolean isBaoTieuBang() {
		return false;
	}
	public boolean isItemGiangSinh(){
		return false;
	}
	public boolean isItemLucBaoLoi(){
		return false;
	}
	public boolean isCayNeu(){
		return false;
	}
	public boolean isTienDanTet(){
		return false;
	}
	public boolean isBanhChungBanhGiay(){
		return false;
	}
	public boolean isComNep(){
		return false;
	}
	public boolean isBanhChung(){
		return false;
	}
	public boolean isSinhLeVuaHung(){
		return false;
	}
	public boolean isWearingThoiTrangNgoKhong(){
		return false;
	}
	public boolean isCharHoTong(){
		return false;
	}
	public boolean isLbHoVe(){
		return false;
	}
	public byte getHe(){
		return 0;
	}
	public boolean isPhieuCongDuc(){
		return false;
	}
	public boolean isNganPhieu(){
		return false;
	}
	public boolean isNglCaiTaoPPDacBiet(Actor pp){
		return false;
	}
	public boolean ppHaveSpecialOption(){
		return false;
	}
	public boolean canNormalRollOptionPP(){
		return false;
	}
	public byte getIndexNglCaiTao(){
		return -1;
	}
	public void Rolling_Special_Option_PP(Char p){
	}
	public void genNguyenLieuCaiTaoPP(){
	}
	public Vector<Short>getAllNguyenLieuCaiTaoPP(){
		return null;
	}
	public void subDoBen(byte quan){
	}
	public void setDoBen(byte db){
	}
	public byte getDoBen(){
		return 0;
	}
	public void setSoLanCaiTaoPP(byte n){
	}
	public boolean isNguyenLieuHiem(){
		return false;
	}
	public boolean isRuongMaQuai(){
		return false;
	}
	public boolean isNgocRuongMaQuai() {
		return false;
	}
	public boolean isThungGo(){
		return false;
	}
	public boolean isRuongBau(){
		return false;
	}
	public boolean isItemCoThoiHan(){
		return false;
	}
	public boolean isTuiNhatNgoc(){
		return false;
	}
	public boolean isBanCoPhu(){
		return false;
	}
	public boolean isNguTinhBua(){
		return false;
	}
	public boolean isBanDoKhoBau(){
		return false;
	}
	public String  doUpgradeThu(Char p,boolean isCreate,int lvup){
		return null;
	}
	public boolean isItemThuCuoi(){
		return false;
	}
	public void resetChiSoThuCuoi(){
	}
	public boolean doAnimalEat(Actor item){
		return false;
	}
	public boolean doAnimalEat(int p){
		return false;
	}
	public boolean isTrungGiangSinhXanh(){
		return false;
	}
	public boolean isTrungGiangSinhCam(){
		return false;
	}
	public boolean isTrungThuCuoi(){
		return false;
	}
	public boolean isAoDuongQua(){
		return false;
	}
	public boolean isAoTieuLongNu(){
		return false;
	}
	public int getSatLuc(){
		return 0;
	}
	public ItemOption getPcHoaNguyen(){
		return null;
	}
	public ItemOption getPcHanBang(){
		return null;
	}
	public ItemOption getKhienNangLuong(){
		return null;
	}
	public int getDamSatLuc(LiveActor actor){
		return 0;
	}
	public void doCheckNguHanhSatLuc()
	{
	}
	public Vector<LiveActor>getAllTargetNear(int range){
		return null;
	}
	public boolean isItemCanUnlock(){
		return false;
	}
	public void checkPcBaoHoPet(){
		
	}
	public boolean isHoaTuyet(){
		return false;
	}
	public boolean isBossNguoiTuyetXanh(){
		return false;
	}
	public boolean isBossCallByItem(){
		return isBossNguoiTuyetXanh();
	}
	public boolean isHopQuaGiangSinhVuiVe(){
		return false;
	}
	public boolean isTuiQuaGiangSinhAmAp(){
		return false;
	}
	public boolean isCheckEnoughMaterialBuy(Char p){
		return true;
	}
	public void doSubMaterialBuy(Char p){
	}
	public boolean isTheMoRongRuongDo() {
		return false;
	}
	public int getIdEffKhienNangLuong() {
		return -1;
	}
	public int getPcChuyenHoaHp2Mp(){
		return 0;
	}
	public int getMpChuyenHoaFromDam(int dam){
		return 0;
	}
	public boolean isAoNoel(){
		return false;
	}
	public void fixDongMayManKyLan(){
		
	}
	public int getTyLeMayMan(){
		return 0;
	}
	public boolean isItemDanHieu(){
		return false;
	}
	public String getNameDanhHieu(){
		return "";
	}
	public boolean isTienHac(){
		return false;
	}
	public boolean isSoi(){
		return false;
	}
	public boolean isHeoRung(){
		return  false;
	}
	public boolean isThuyKyLan(){
		return  false;
	}
	public boolean isHoaKyLan(){
		return false;
	}
	public boolean isThuCuoiVinhVien(){
		return isTienHac()||isHeoRung()||isThuyKyLan()||isHoaKyLan()||isSoi();
	}
}
