package real;

import io.Message;

import java.util.Hashtable;
import java.util.Vector;

import real.cmd.SkillTemplate;
import data.NameOptionItem;

public class LiveActor extends Actor {
	/**
	 * 
	 */
	static final byte BUFFTYPE[] = { 19, 20, 21, 22, 23, 24, 25 };
	public static final byte KILL_MOSTER = 0;
	public static final byte GET_ITEM = 2;
	public static final byte TRANSPORT = 1;
	public static final byte TALK_NPC = 3;
	public static final short MAX_ITEM_BAG = 15;
	public static int SPEED=7;

	public boolean isDead/*, beStune*/;
	public byte he, divSpeed = 1;
	public Vector<Short> nearChars = new Vector<Short>(),nearMons = new Vector<Short>();
//	public Vector<TimeCountDown>timeCountDown=new Vector<TimeCountDown>();
	public Vector<CharPoison>all_char_poison=new Vector<CharPoison>();// danh sach ng choi gay doc cho muc tieu
	public Char char_XuatHuyet=null;// char cuoi cung danh vao gay xuat huyet
	// Chỉ số có thể tác động bởi đồ
	public int maxhp, xp/*, maxxp*/;
	public int hp;
	public int typeAttack;
	public int hpChange;
//	boolean isBiMa = false;
	public static short delayMoveHoangLoan = 200;
	public LiveActor(byte catagory) {
		super(catagory);
	}

	public LiveActor(Map m) {
	}
	public LiveActor(){
	}
	public long getTimeBiHoaNguyen(){
		return 0;
	}
	public void setTimeBiHoaNguyen(int time){
	}
	public boolean canTarget(Char p) {
		// TODO Auto-generated method stub
		return false;
	}
	public int attackDam(LiveActor actor,int idSkill,int idEff) {
		return 0;
	}
	public int[] getDame(int idskill,SkillTemplate skill){
		return new int[]{0,0};
	}
	public int[] getKhang(int classid){
		return new int[]{0,0};
	}
	boolean doSkill1,doSkill2,doSummon,doSkillHutMau,doSkillTonardo, doSkill11;
	 public Vector<EffectManager> effecSever = new Vector<EffectManager>();
	 public Hashtable<Short, EffectManager>hEffectServer=new Hashtable<Short, EffectManager>();
	 public void updateEffect(LiveActor ac)
	   {
		   int size = effecSever.size();
		   Vector<EffectManager>rm=new Vector<EffectManager>();
		   for(int i=0; i< size; i++)
		   {
			   try {
				   EffectManager eff = effecSever.get(i);
				   if(eff==null)
					   continue;
				   if(eff.isTimeOut())
					   rm.add(eff);
				   else
					   eff.update(ac);
				
				} catch (Exception e) {
			   }
		   }
		   while(rm.size()>0){
			   if(rm.get(0).id==EffectManager.EFF_PHAN_DON)
				   removeOptionEffOnChar(NameOptionItem.PHAN_DON);
			   if(rm.get(0).id==EffectManager.EFF_GIAM_SAT_THUONG)
				   removeOptionEffOnChar(NameOptionItem.GIAM_SAT_THUONG_PC);
			   if(rm.get(0).id==EffectManager.EFF_HOI_MP_HP){
				   removeOptionEffOnChar(NameOptionItem.HOI_NOI_LUC);
				   removeOptionEffOnChar(NameOptionItem.HOI_SINH_LUC);
			   }
			   if(rm.get(0).id==EffectManager.EFF_UP_MP_HP_PC){
				   removeOptionEffOnChar(NameOptionItem.SINH_LUC_PC);
				   removeOptionEffOnChar(NameOptionItem.NOI_LUC_PC);
			   }
			   if(rm.get(0).id==EffectManager.EFF_TANG_ST_HE){
				   removeOptionEffOnChar(NameOptionItem.ST_HE);
			   }
			   if(rm.get(0).id==EffectManager.EFF_TRUNG_DOC){
				   all_char_poison.removeAllElements();
			   }
			   if(rm.get(0).id == EffectManager.EFF_SKILLBOSS2){
				   doSkill1 = true;
			   }
			   if(rm.get(0).id == EffectManager.EFF_SKILLBOSS1){
				   doSkill2 = true;
			   }
			   if(rm.get(0).id == EffectManager.EFF_SKILLSUMMON){
//				   doSummon = true;
				   doSumonCuop();
			   }
			   if(rm.get(0).id == EffectManager.EFF_SKILLBOSSHUTMAU)
				   doSkillHutMau = true;
			   if(rm.get(0).id == EffectManager.EFF_SKILLBOSSLOCXOAY)
				   doSkillTonardo = true;
			   
			   effecSever.remove(rm.get(0));
			   hEffectServer.remove(rm.get(0).id);
			   rm.remove(0);
		   }
	 }
	 public void doSumonCuop(){
		 
	 }
	 public void doBossHutMau(){
		 
	 }
	 public void doBossSkill1(){
		 
	 }
	 public void doBossSkill2(){
		 
	 }
	 public void doBossSkillLocXoay(){
		 
	 }
	 public void removeAllEff(){
		/* try {
			 while(effecSever.size()>0){
				 try {
					 if(effecSever.get(0).id==EffectManager.EFF_PHAN_DON)
						 removeOptionEffOnChar(NameOptionItem.PHAN_DON);
					 if(effecSever.get(0).id==EffectManager.EFF_GIAM_SAT_THUONG)
						 removeOptionEffOnChar(NameOptionItem.GIAM_SAT_THUONG_PC);
					 if(effecSever.get(0).id==EffectManager.EFF_HOI_MP_HP){
						 removeOptionEffOnChar(NameOptionItem.HOI_NOI_LUC);
						 removeOptionEffOnChar(NameOptionItem.HOI_SINH_LUC);
					 }
					 if(effecSever.get(0).id==EffectManager.EFF_UP_MP_HP_PC){
						 removeOptionEffOnChar(NameOptionItem.SINH_LUC_PC);
						 removeOptionEffOnChar(NameOptionItem.NOI_LUC_PC);
					 }
					 if(effecSever.get(0).id==EffectManager.EFF_TANG_ST_HE){
						 removeOptionEffOnChar(NameOptionItem.ST_HE);
					 }
				 } catch (Exception e) {
				 }
				 hEffectServer.remove(effecSever.get(0).id);
				 effecSever.remove(0);
			 }
		} catch (Exception e) {
		}*/
		 effecSever.removeAllElements();
		 hEffectServer.clear();
		 all_char_poison.removeAllElements();
	 }
	 public void removeOptionEffOnChar(int idOption){
	 }
	 public boolean canMove(){
		 if(isDongBang()||isChoang() || isTroi() || isHut() || isHoangLoan()||isNgu())
			 return false;
		return true;
	 }
	 public boolean canUseSkill(int idSkill){
		 if(isDongBang()||isTrongThuong()||isHoangLoan()||isChoang()||isNgu())
			 return false;
		 return true;
	 }
	 public boolean inRangeSkill(int idSkill,LiveActor actor){
		 return false;
	 }
	 byte hpItemCanUse = 0;

	 public boolean canUseHP(){
		 if(isDongBang()||isNgu())
			 return false;
		 if(map.ismapThachDau())
			 if(hpItemCanUse > 30)
				 return false;
		 return true;
	 }
	 public void addHp(int hp){
	 }
	 public void addMp(int mp){
	 }
	 public void subHp(int hp){
	 }
	 public void subMp(int mp){
	 }
	 public int subAttacked(int dam,LiveActor p){
		 return 0;
	 }
	 public int getHoaSatBongPC(){
		 EffectManager eff=hEffectServer.get(EffectManager.EFF_BONG);
		 if(eff!=null)
			 return eff.damEff;
		 eff=hEffectServer.get(EffectManager.EFF_BONG_QUAI);
		 if(eff!=null)
			 return eff.damEff;
		 return 0;
	 }
	 public int getPcGiamTimeChoang(){
		 return 0;
	 }
	 public int getUpTimeTrungDoc(){
		 return 0;
	 }
	 public int getPcUpSpeed(){
		 return 0;
	 }
	 public int getPcSubDam(LiveActor ac1){
		 return 0;
	 }
	 public int getPcUpDam(LiveActor ac1){
		 return 0;
	 }
	 public int getSpeed(){
		 return SPEED;
	 }
	 public boolean isDongBang(){
		 return hEffectServer.get(EffectManager.EFF_DONG_BANG)!=null;
	 }
	 public boolean isNgu(){
		 return hEffectServer.get(EffectManager.EFF_NGU)!=null;
	 }
	 public boolean isHoangLoan(){
		 return hEffectServer.get(EffectManager.EFF_HOANG_LOAN)!=null;
	 }
	 public boolean isBong(){
		 return hEffectServer.get(EffectManager.EFF_BONG)!=null;
	 }
	 public boolean isBongQuai(){
		 return hEffectServer.get(EffectManager.EFF_BONG_QUAI)!=null;
	 }
	 public boolean isSuyYeu(){
		 return hEffectServer.get(EffectManager.EFF_SUY_YEU)!=null;
	 }
	 public boolean isChoang(){
		 return hEffectServer.get(EffectManager.EFF_CHOANG)!=null;
	 }
	 public boolean isTrongThuong(){
		 return hEffectServer.get(EffectManager.EFF_TRONG_THUONG)!=null;
	 }
	 public boolean isTrungDoc(){
		 return hEffectServer.get(EffectManager.EFF_TRUNG_DOC)!=null;
	 }
	 public boolean doSkillBoss1(){
		 return hEffectServer.get(EffectManager.EFF_SKILLBOSS1)!=null;
	 }
	 public boolean doSkillBoss2(){
		 return hEffectServer.get(EffectManager.EFF_SKILLBOSS2)!=null;
	 }
	 public boolean doSkillSummon(){
		 return hEffectServer.get(EffectManager.EFF_SKILLSUMMON) != null;
	 }
	 public boolean doskillDrainHP(){
		 return hEffectServer.get(EffectManager.EFF_SKILLBOSSHUTMAU) != null;
	 }
	 public boolean doskillTonardo(){
		 return hEffectServer.get(EffectManager.EFF_SKILLBOSSLOCXOAY) != null;
	 }
	 public boolean isTroi(){
		 return (hEffectServer.get(EffectManager.EFF_TROI)!=null || hEffectServer.get(EffectManager.EFF_BOSS_TROI) != null);
	 }
	 public boolean isHut(){
		 return hEffectServer.get(EffectManager.EFF_LOCXOAY)!= null;
	 }
	 public boolean isKimChungTrao(){
		 return hEffectServer.get(EffectManager.EFF_KHANG_HIEU_UNG)!= null;
	 }
	 public boolean isHoThe5X(){
		 return hEffectServer.get(EffectManager.EFF_HO_THE_THUY_LIEN) != null;
	 }
	 public boolean isDiChuyenMatMau(){
		 return hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU) != null;
	 }
	 public boolean isTangXuRot(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_ONGSAO) != null;
	 }
	 public boolean isGiamDameQuai(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_HOASEN) != null;
	 }
	 public boolean isTangExpTT(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_BI) != null;
	 }
	 public boolean isUpDameTT(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_DENKEOQUAN) != null;
	 }
	 public boolean isNeTT(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_LUAXANH) != null;
	 }
	 public boolean isMienSatThuong(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_2TRAITIM) != null;
	 }
	 public boolean isKhangHieuUngTT(){
		 return false;
//		 return hEffectServer.get(EffectManager.EFF_CONBUOM) != null;
	 }
	 public boolean checkMiss(LiveActor actor){
		 return false;
	 }
	 public boolean haveBuaDietMa(){
		 return false;
	 }
	 public void killGhost(){
		 
	 }
	 public boolean doAddEffect(EffectManager eff,SkillTemplate skill,int maintime)
	 {
		 if(eff==null)
			 return false;
		 if(hEffectServer.get(eff.id)!=null)
			 return false;
		 effecSever.add(eff);
		 hEffectServer.put(eff.id, eff);
		 return true;
	 }
	 /**
	  * 
	  * @param eff
	  * @param value: là mp neu la eff_ add mp hp
	  * @param value2: la hp neu la eff_ add mp hp
	  */
	 public void doAddEffect(EffectManager eff,int value,int value2)
	 {
		 if(eff==null)
			 return;
		 if(hEffectServer.get(eff.id)!=null)
			 return;
		 effecSever.add(eff);
		 hEffectServer.put(eff.id, eff);
	 }
	
	 public void addItemAutoGet(Actor a){
		 
	 }
	 public void countKillMonster(boolean count){
		 
	 }
	 public void bossDropItem(Char p){
		 
	 }
	 public void BossDropItemPerHPlost(Char p){
		 
	 }
	 public void BossTeleport(){
		 
	 }
	 @Override
	public void update() {
		super.update();
		updateEffect(this);
	}
	public void addCharPoison(Char p,int dam){
	}
	public void addDameHapThu(int dame){
		hpChange += dame;
	}
	public void removeMonsterMinion(LiveActor mons){
		
	}
	public int getPcGiamSatThuongQuai(){
		return 0;
	}
	public int getPcGiamSatThuongBoss(){
		return 0;
	}
	public int getPcGiamCD(){
		return 0;
	}
	@Override
	public boolean isBiMa(){
		return hEffectServer.get(EffectManager.EFF_BI_MA)!=null;
	}
	public int getIdEffectBoss(){
		return -1;
	}
	public int getDanhHieuCT(){
		return -1;
	}
	public void doAddClanWarPoint(int point,boolean addPointTeam){
		
	}
	public boolean isBuffByNhaChinh(){
		 return hEffectServer.get(EffectManager.EFF_BUFFBYNHACHINH)!=null;
	}
	public int getpointByDanhHieu(Char p){
		return 0;
	}
	public boolean checkXuyenGiap(){
		return false;
	}
	public boolean isNo(){
		return false;
	}
	public boolean checkNo(){
		return false;
	}
	public boolean checkThienNgoaiLuuTinh(){
		return false;
	}
	@Override
	public boolean isNguoiTuyet(){
		return hEffectServer.get(EffectManager.EFF_NGUOI_TUYET)!=null;
	}
	public int getMaxHitDie(){
		return 100;
	}
	public void subHitDie(int hit,String pos){
	}
	public int getHitDie(){
		return 0;
	}
	public void doBienNguoiTuyet(long time){
	}
	public void MoveByHoangLoan(){
	
	}
	public boolean isKhangDonDanh(){
		 return hEffectServer.get(EffectManager.EFF_KHANG_DON_DANH)!=null;
	}
	public boolean isSpeedUp(){
		return hEffectServer.get(EffectManager.EFF_TOC_DO_DI_CHUYEN) != null;
	}
	public boolean isBatTubyPet(){
		return hEffectServer.get(EffectManager.EFF_PET_BAT_TU) != null;
	}
	public int getGiamSatThuongByPet(){
		return 0;
	}
	public TimeCountDown getItemTime(){
		return null;
	}
	public void setItemTime(TimeCountDown item){
	}
	public MonsterCatcher getPet2Catch(){
		return null;
	}
	public boolean isAvailable(){
		return true;
	}
	public boolean ImpactByPhapBaoThanhLongDao(){
		return hEffectServer.get(EffectManager.EFF_PB_DAO) != null;
	}
	public int khang_don_danh_pp(long dame){
		return 0;
	}
	public boolean isJustReviely(){
		return false;
	}
	public void killPlayerInMapSinhTu(Char beKill){
	}
	public int getPcGiamCriticalDame(){
		return 0;
	}
	public boolean isBatTuReturnMap(){
		return false;
	}
	public void setRebornTime(int time){
	}
	public void addMonsterMinion(LiveActor mt){
	}
	public boolean onMapTranhDoatLanhTho(){
		return map.isMapTranhDoatLanhTho()&&TranhDoatLanhTho.isTimeTranhDoatLanhTho()&&region == TranhDoatLanhTho.ID_REGION_WAR;
	}
	public boolean isLongTru(){
		return false;
	}
	public int getPcGiamTimeTrongThuong(){
		return 0;
	}
	public int getPcGiamTimeDongBang(){
		return 0;
	}
	public int getPcGiamTimeBong(){
		return 0;
	}
	public int getPcGiamTimeTrungDoc(){
		return 0;
	}
	public int getPcGiamStShield(){
		return 0;
	}
	public int getDefaultX(){
		return 0;
	}
	public int getdefaultY(){
		return 0;
	}
	public boolean impactByCucBangChu(){
		 return hEffectServer.get(EffectManager.EFF_CUC_BANG_CHU)!=null;
	}
	public boolean impactByXuyenYChu(){
		 return hEffectServer.get(EffectManager.EFF_XUYEN_Y_CHU)!=null;
	}
	public boolean impactByMinhHoaChu(){
		 return hEffectServer.get(EffectManager.EFF_MINH_HOA_CHU)!=null;
	}
	public boolean impactByDocThichChu(){
		 return hEffectServer.get(EffectManager.EFF_DOC_THICH_CHU)!=null;
	}
	public boolean impactByCuongPhongChu(){
		 return hEffectServer.get(EffectManager.EFF_CUONG_PHONG_CHU)!=null;
	}
	public boolean havePetAttack(){
		return false;
	}
	public boolean isHoangMang(){
		 return hEffectServer.get(EffectManager.EFF_HOANG_MANG)!=null;
	}
	public boolean isThanHuu(){
		 return hEffectServer.get(EffectManager.EFF_THAN_HUU)!=null;
	}
	public void setThucDay(){
	}
	public int pcTienKhi(){
		return 0;
	}
	public void setPointDame(byte point){
	}
	public LiveActor getTarget(){
		return null;
	}
	public void setTarget(LiveActor tar){
		
	}
	public int getPcGiamStPhanDon(){
		return 0;
	}
	public int getPcPTVL(){
		return 0;
	}
	public boolean isBatTu(){
		return false;
	}
	public boolean isQuaiNoel(){
		return false;
	}
	public void setQuaiNoel(){
	}
	public void writeSkillEffect(Message m){
	}
	public boolean isActiveFrozenShield(){
		return hEffectServer.get(EffectManager.EFF_FROZENSHIELD)!=null;
	}
	public int getRemaiFronzenShield(){
		if(hEffectServer.get(EffectManager.EFF_FROZENSHIELD)!=null)
			return hEffectServer.get(EffectManager.EFF_FROZENSHIELD).dam;
		return 0;
	}
	public void explosiveFrozenShield(EffectManager ef){
	}
	public boolean affectByCayNeu(){
		return false;
	}
	public Vector<LiveActor> getTarget(int range, int maxTarget) {
		return null;
	}
	public void setThuVe(Char mt){
	}
	public void setMonsterHoTong(CharHoTong mt){
	}
	public boolean isBossBatGioi(){
		return false;
	}
	public void effectDiChuyenMatMau() {
	}
	public boolean isHoVe(){
		return false;
	}
	public boolean isBachCotTinh(){
		return false;
	}
	public byte getTypeBachCotTinh(){
		return -1;
	}
	public boolean isXuatHuyet(){
		return false;
	}
	public boolean isNongGion(){
		return false;
	}
	public boolean isLoiPhat(){
		return false;
	}
	public boolean isThaiDuong(){
		return false;
	}
	public boolean isLaoHoa(){
		return false;
	}
}
