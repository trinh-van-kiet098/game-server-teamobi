package data;


import io.Message;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;

import real.Actor;
import real.Char;
import real.EffectManager;
import real.LiveActor;
import real.Map;
import real.MessageCreator;
import real.PetLevelDetail;
import util.Util5L;

public class Pet {

	public Pet(){
//		cat = CAT_PET;
	}
//	public Pet(byte catagory){
//		super(catagory);
//	}
//	public Pet(ItemTemplate itemTemplate){
//		super(itemTemplate);
//	}
	
//	long timeActive=0;
	static final int delayAttack = 5000;
	static final int delaySkill = 12000;
	static final int delayBuff = 50000;
	static final int delayEffect = 20000;
	static final int delayNewAttack = 15000;
	public long petCooldown[] = {0,0,0,0,0};
	public static final byte CD_ATTACK = 0;
	public static final byte CD_BUFF = 1;
	public static final byte CD_EFFECT = 2;
	public static final byte CD_SKILL = 3;
	public static final byte CD_SKILL_BUA = 4;
	public static final byte DEFAULT_VALUE = -1;
	byte[] pet_Skill_Attack = {-1,-1,-1,-1,-1,-1};
	byte[] pet_Skill_Buff = {-1,-1,-1,-1,-1,-1};
	short lastSkillAttack = -1;
	short lastSkillBuff = -1;
//	public PetLevelDetail lvDetail = new PetLevelDetail();
	public int thaoduoc = 0;
	public int contrung = 0;
	public int thit = 0;
	public int pointEatItem=0;
	public static final byte THAO_DUOC = 0;
	public static final byte CON_TRUNG = 1;
	public static final byte THIT = 2;
	
	public static boolean cheatlvPet = false;
	public static boolean testPetEffectAttack = false;
	public static byte idTestSkill = -1;
	public static boolean testpetbuff = false;
	
	Hashtable<Short, Byte> hSkillPet = new Hashtable<Short,Byte>();
	
	public static int[][] uplv = {
		{10,100,200}, //1 
		{20,150,300}, //2
		{30,200,400}, //3 
		{40,250,500}, //4 
		{50,300,600}, //5
		{60,350,700}, //6
		{70,400,800}, //7 
		{80,450,900}, //8
		{90,500,1000}, //9
		{100,550,1100}, //10
		{110,600,1200}, //11
		{120,650,1300}, //13
		{130,700,1400}, //14
		{140,750,1500}, //15
		{150,800,1600}, //16
		{160,850,1700}, //17
		{170,900,1800}, //18
		{180,950,1900}, //19
		{190,1000,2000}, //20
		{200,1050,2100}, //21
		{210,1100,2200}, //22
		{220,1150,2300}, //23
		{230,1200,2400}, //24
		{240,1250,2500}, //25
		{250,1300,2600}, //26
		{260,1350,2700}, //27
		{270,1400,2800}, //28
		{280,1450,2900}, //29
		{290,1500,3000}, //30
		{300,1600,3050}
	};
	static short SKILL_CAN_UPGRADE[] ={
		NameOptionItem.DOC_THICH_CHU,
		NameOptionItem.CUONG_PHONG_CHU,
		NameOptionItem.MINH_HOA_CHU,
		NameOptionItem.CUC_BANG_CHU,
		NameOptionItem.XUYEN_Y_CHU,
		NameOptionItem.THUAN_ANH,
		NameOptionItem.CUONG_THAN,
		NameOptionItem.CUONG_TRANG,
		NameOptionItem.NGUNG_THAN,
		NameOptionItem.NGUNG_BANG,
		NameOptionItem.PHAN_DIEM,
		NameOptionItem.TU_DOC,
		NameOptionItem.KIM_CANG,
		NameOptionItem.PHONG_LOI
	};
	private static short ITEM_UPGRADE_SKILL [][] = {
		{NameOptionItem.XUYEN_Y_CHU,NameOptionItem.CUONG_THAN,NameOptionItem.KIM_CANG},// linh thu dan kim
		{NameOptionItem.MINH_HOA_CHU,NameOptionItem.CUONG_TRANG,NameOptionItem.PHAN_DIEM},//hoa
		{NameOptionItem.CUC_BANG_CHU,NameOptionItem.NGUNG_THAN,NameOptionItem.NGUNG_BANG},//thuy
		{NameOptionItem.CUONG_PHONG_CHU,NameOptionItem.PHONG_LOI,NameOptionItem.PHI_HUYET},//tho
		{NameOptionItem.DOC_THICH_CHU,NameOptionItem.THUAN_ANH,NameOptionItem.TU_DOC}
	};
	static short value_skill_by_level[][] = {
		{10,12,14,16,18,20,22,24,26,29,35},
		{35,40,45,50,57,65,75,85,96,110,125},
		{75,79,83,89,95,101,108,115,125,135,150},
		{10,12,14,16,18,20,23,26,29,32,35}
	};
	
	public void initSkill(Item it){
		for(int i = 0;i<SKILL_CAN_UPGRADE.length;i++){
			if(it.getOption(SKILL_CAN_UPGRADE[i])!=null){
				hSkillPet.put(SKILL_CAN_UPGRADE[i],(byte)it.getOption(SKILL_CAN_UPGRADE[i]).getValue());
			}
		}
	}
	public boolean upgradeSkill(Item it,Actor danduoc,Char p){
		short type = danduoc.getItemTemplate().idPart;
		Vector<Short> vSkillUpgrade = new Vector<Short>();
		for(int i = 0;i< ITEM_UPGRADE_SKILL[type].length;i++){
			if(hSkillPet.get(ITEM_UPGRADE_SKILL[type][i])!=null)
				if(hSkillPet.get(ITEM_UPGRADE_SKILL[type][i])<10)
					vSkillUpgrade.add(ITEM_UPGRADE_SKILL[type][i]);
		}
		if(vSkillUpgrade.size() < 1){
			p.sendMessage(MessageCreator.createServerNotifyWhite(Text.PET_HAVE_NO_SKILL));
			return false;
		}
		short Idskillupgrade = vSkillUpgrade.get(Map.r.nextInt(vSkillUpgrade.size()));
		byte crLv = hSkillPet.get(Idskillupgrade);
		byte nxLv = (byte) (crLv+1);
		hSkillPet.put(Idskillupgrade, nxLv);
		ItemOption op = it.getOption(Idskillupgrade);
		if(op==null)
			return false;
		op.setValue(nxLv);
		op.setValue2(value_skill_by_level[NameOptionItem.getTypeSkillPet(Idskillupgrade)][op.getValue()]);
		p.calculateAttrib(false);
		p.sendMessage(MessageCreator.createCharWearingMessage(p));
		p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
		p.sendMessage(MessageCreator.createServerNotifyWhite("Nâng cấp kỹ năng thành công"));
		Char.doSendInfoPet(p);
		return true;
	}
	
	public void initOption(Item it) {
		for(int i = 0;i < 6;i++){
			ItemOption op = it.getOption(ID_OPTION_KY_NANG[i]);
			if(op!=null){
				pet_Skill_Buff[i] = 1;
			}
		}
		for(int i = 6;i < ID_OPTION_KY_NANG.length;i++){
			ItemOption op = it.getOption(ID_OPTION_KY_NANG[i]);
			if(op!=null){
				pet_Skill_Attack[i-6] = 1;
			}
		}
	}

	static short ID_SKILL_BUA[] = {
		NameOptionItem.DOC_THICH_CHU,
		NameOptionItem.CUONG_PHONG_CHU,
		NameOptionItem.MINH_HOA_CHU,
		NameOptionItem.CUC_BANG_CHU,
		NameOptionItem.XUYEN_Y_CHU,
	};
	static short NEW_ID_SKILL_BUFF[] = {
		NameOptionItem.NGUNG_BANG,
		NameOptionItem.PHAN_DIEM,
		NameOptionItem.TU_DOC,
		NameOptionItem.KIM_CANG,
		NameOptionItem.PHONG_LOI,
		NameOptionItem.PHI_HUYET
	};
	
	static short ID_OPTION_KY_NANG[]={
		NameOptionItem.PET_HOI_MAU,
		NameOptionItem.PET_GIAM_ST,
		NameOptionItem.PET_TANG_ST,
		NameOptionItem.PET_BO_QUA_NE_TRANH,
		NameOptionItem.PET_TANG_NE_TRANH,
		NameOptionItem.PET_BAT_TU,
		
		NameOptionItem.PET_DANH_THUONG,
		NameOptionItem.PET_MOC_SAT,
		NameOptionItem.PET_THO_SAT,
		NameOptionItem.PET_HOA_SAT,
		NameOptionItem.PET_THUY_SAT,
		NameOptionItem.PET_KIM_SAT,
//		NameOptionItem.PET_KIM_SAT,
//		NameOptionItem.PET_THUY_SAT,
//		NameOptionItem.PET_MOC_SAT,
//		NameOptionItem.PET_HOA_SAT,
//		NameOptionItem.PET_THO_SAT
	};
	static short VALUE_MIN_OPITON_RANDOM[]={
		500,
		300,
		300,
		500,
		500,
		4000,
		1500, // 7 900
		2000, // 8 1200
		1800, // 9 1200
		1700, // 10 1200
		2200, // 11 1200
		2100, // 12 1200
	};
	static short VALUE_MAX_OPITON_RANDOM[]={
		1500,
		1200,
		1000,
		1600,
		1600,
		8000,
 		6000, // 7 4000
		7500, // 8 5000
		7800, // 9 5000
		8000, // 10 5000
		7600, // 11 5000
		7700, // 12 5000
	};
	public void cai_tao_pet(Item it){
		ItemOption op = it.getOption(NameOptionItem.CAI_TAO_SKILL_PET);
		it.allOptionItem.remove(op.getIDname());
		for(int i = 6;i < ID_OPTION_KY_NANG.length;i++){
			op = it.getOption(ID_OPTION_KY_NANG[i]);
			if(op!=null){
				setItemOption(it,op,new short[]{VALUE_MIN_OPITON_RANDOM[i],VALUE_MAX_OPITON_RANDOM[i]});
				break;
			}
		}
		
	}
	public void fixOptionAttackOldPet(Item it){
		try {
			if(it.dateCreateItem.compareTo("2018-08-07 17:00:00")<0){
				if(haveSkillAttack()){
					for(int i = 6;i < ID_OPTION_KY_NANG.length;i++){
						ItemOption op = it.getOption(ID_OPTION_KY_NANG[i]);
						if(op!=null){
							op = new ItemOption(NameOptionItem.CAI_TAO_SKILL_PET);
							it.allOptionItem.put(op.idNameOption, op);
							break;
						}
					}
				}
			}
			
		} catch (Exception e) {
		}
	}
	public void createOptionPetBug(Item it){
		try {
			ItemOption op = null;
			short[] value = null;
			op = new ItemOption(NameOptionItem.SINH_LUC_PC);
			value = new short[]{300,1000};
			setItemOption(it,op,value);
		} catch (Exception e) {
		}
	}
	public void removeOptionPet(Item it){
		try {
			it.allOptionItem.remove(NameOptionItem.TI_LE_PET_BUFF);
		} catch (Exception e) {
		}
	}
//	public static short idOptionTest()
	public void getOptionPet(Item it){
//		Random r = new Random(System.currentTimeMillis());
		ItemOption op = null;
		if((it.isCuuViHo()||it.isTieuTuyetLong())&&Char.isEvent83()){
			short[] value = null;
			op = new ItemOption(NameOptionItem.SINH_LUC);
			value = new short[]{5000,5000};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.NOI_LUC);
			value = new short[]{5000,5000};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.SINH_LUC_PC);
			value = new short[]{1000,1000};
			setItemOption(it,op,value);
			
			op = new ItemOption(NameOptionItem.SUC_MANH);
			value = new short[]{50,50};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.THAN_PHAP);
			value = new short[]{50,50};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.SINH_KHI);
			value = new short[]{50,50};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.LINH_KHI);
			value = new short[]{50,50};
			setItemOption(it,op,value);
			
			/// ky nang
			
			op = new ItemOption(NameOptionItem.PET_MOC_SAT);
			value = new short[]{VALUE_MIN_OPITON_RANDOM[7],VALUE_MAX_OPITON_RANDOM[7]};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.PET_THO_SAT);
			value = new short[]{VALUE_MIN_OPITON_RANDOM[8],VALUE_MAX_OPITON_RANDOM[8]};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.PET_HOA_SAT);
			value = new short[]{VALUE_MIN_OPITON_RANDOM[9],VALUE_MAX_OPITON_RANDOM[9]};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.PET_THUY_SAT);
			value = new short[]{VALUE_MIN_OPITON_RANDOM[10],VALUE_MAX_OPITON_RANDOM[10]};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.PET_KIM_SAT);
			value = new short[]{VALUE_MIN_OPITON_RANDOM[11],VALUE_MAX_OPITON_RANDOM[11]};
			setItemOption(it,op,value);
			initOption(it);
			if(haveSkillAttack()){
				op = new ItemOption(NameOptionItem.DANH_LAN);
				value = new short[]{3,5};
				setItemOption(it, op, value);
			}
		}else{
			op = new ItemOption(NameOptionItem.SO_LAN_MO_KHOA);
			op.setValue(Util5L.getRandomMinMax(2, 5));
			it.allOptionItem.put(op.idNameOption, op);
			short[] value = null;
			op = new ItemOption(NameOptionItem.SINH_LUC);
			value = new short[]{1000,6000};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.NOI_LUC);
			value = new short[]{1000,6000};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.SAT_THUONG_CO_BAN);
			value = new short[]{500,3000};
			setItemOption(it,op,value);
			op = new ItemOption(NameOptionItem.SINH_LUC_PC);
			value = new short[]{300,1000};
			setItemOption(it,op,value);
			Vector<Short> opTiemNang = new Vector<Short>();
			opTiemNang.add(NameOptionItem.SUC_MANH);
			opTiemNang.add(NameOptionItem.THAN_PHAP);
			opTiemNang.add(NameOptionItem.SINH_KHI);
			opTiemNang.add(NameOptionItem.LINH_KHI);
			byte sodongtn[] = {1,1,2,3,4,4};
			for(int i = 0;i<sodongtn[it.colorName];i++){
				op = new ItemOption(opTiemNang.remove(Map.r.nextInt(opTiemNang.size())));
				value = new short[]{10,50};
				setItemOption(it,op, value);
			}
			int index = Map.r.nextInt(ID_OPTION_KY_NANG.length);
			if(idTestSkill != -1)
				index = idTestSkill;
			op = new ItemOption(ID_OPTION_KY_NANG[index]);
			value = new short[]{VALUE_MIN_OPITON_RANDOM[index],VALUE_MAX_OPITON_RANDOM[index]};
			setItemOption(it,op, value);
			initOption(it);
			if(haveSkillAttack()){
				op = new ItemOption(NameOptionItem.DANH_LAN);
				value = new short[]{3,5};
				setItemOption(it, op, value);
			}/*else{
				op = new ItemOption(NameOptionItem.TI_LE_PET_BUFF);
				value = new short[]{1000,2500};
				setItemOption(it, op, value);
			}*/
			if(it.colorName >= Item.COLOR_VIOLET){
				op = new ItemOption(NameOptionItem.TANG_ROI_DO_HIEM_PC);
				value = new short[]{100,500};
				setItemOption(it, op, value);
			}
			if(isPetHo(it)){
				op = new ItemOption(NameOptionItem.PET_PHA_GIAP_Unavailable);
				value = new short[]{100,800};
				setItemOption(it, op, value);
			}
			if(isPetBienBuc(it)){
				op = new ItemOption(NameOptionItem.PET_SUY_NHUOC_Unavailable);
				value = new short[]{100,800};
				setItemOption(it, op, value);
			}
			op = new ItemOption(NameOptionItem.PET_STT_NO,10000,0);
			it.allOptionItem.put(op.idNameOption, op);
		}
//		op = new ItemOption(NameOptionItem.PET_EXP_PC);
//		op.setValue(lvDetail.percent);
//		it.allOptionItem.put(op.idNameOption, op);
	}
	public void setItemOption(Item it,ItemOption op,short[]vl){
		int vlmin=vl[0];
		int vlmax=vl[1];
		if(it.colorName >= Item.COLOR_VIOLET)
			vlmin=vlmin+Util5L.round((vlmax-vlmin),2);
		else
			vlmax=vlmin+Util5L.round((vlmax-vlmin),2);
		int oldMin=vlmin;
		if(vlmin!=vlmax){
			int delta=vlmax-vlmin;
			vlmin+=delta*Item.HE_SO_MAU[it.colorName]/100;
			if(it.colorName!=Item.COLOR_ORANGE){
				vlmax=oldMin+delta*Item.HE_SO_MAU[it.colorName+1]/100;
				if(vlmax==vlmin){
					int dl=vlmin/10;
					if(dl<0)
						dl=1;
					vlmax=vlmin+vlmin/10;
				}
			}
		}
		int v=Util5L.getRandomMinMax(vlmin,vlmax );
		op.setValue(v);
		if (NameOptionItem.isOptionMinMax(op.getIDname())) {
			int value = op.value;
			op.value = value - value * 35 / 100;
			if (op.value <= 0)
				op.value = 1;
			op.value2 = value + value * 35 / 100;
			if (op.value2 <= 0)
				op.value2 = 1;
		}
		op.value += (op.value * (Item.HE_SO_MAU[it.colorName] * Char.PC_UP) / Char.PC_DIV);
		op.value2 += (op.value2 * (Item.HE_SO_MAU[it.colorName] * Char.PC_UP) / Char.PC_DIV);
		it.allOptionItem.put(op.idNameOption, op);
	}
	
	public void petAttack(Vector<LiveActor> vTarget,Char p,Item it){
		if(isPetDoi(it))
			return;
		if(p.map.isMapSinhTu())
			return;
		long now = System.currentTimeMillis();
		if(now - petCooldown[CD_ATTACK] > delayAttack){
			short idSkill = getSkillBuff();
			if(now - petCooldown[CD_BUFF] > delayBuff && (idSkill > -1 || haveNewBuff(it))){
				doPetBuff(idSkill, p,it);
				petCooldown[CD_BUFF] = now;
				if(idSkill == 0)
					petCooldown[CD_BUFF] = now - 30000;
				else if(idSkill == 5)
					petCooldown[CD_BUFF] = now - 20000;
				petCooldown[CD_ATTACK] = now;
//				System.out.println("PET DO BUFF "+idSkill);
				return;
			}
			idSkill = getSkillAttack();
			if(now - petCooldown[CD_SKILL] > delaySkill && idSkill > 0){
				doPetAttack(idSkill, p, vTarget,it);
				petCooldown[CD_SKILL] = now;
				petCooldown[CD_ATTACK] = now;
//				System.out.println("PET DO ATTACK "+idSkill);
				return;
			}
			Vector<LiveActor> petTarget = new Vector<LiveActor>();
			Vector<Integer> petDam = new Vector<Integer>();
			int somuctieu = 1;
			int hesodam = 100;
			if(isPetBinhThuong(it))
				hesodam = 75;
//			if(it.getOption(NameOptionItem.DANH_LAN)!= null && Map.r.nextInt(100) < 40)
//				somuctieu = Util5L.getRandomMinMax(1, it.getOption(NameOptionItem.DANH_LAN).value);
//			System.out.println("SO MUC TIEU DANH: "+somuctieu);
			int totalexp = 0;
			int idSkillAttack = 1;
			for(int i = 0;i < vTarget.size();i++){
				if(petTarget.size() < somuctieu){
					LiveActor target = vTarget.get(i);
					if(target.hp > 0 && target.isAvailable() && p.isAvailable() && !target.isJustReviely() && !target.isBatTubyPet()){
						if(!p.ownerCanHitBoss(target)){
							continue;
						}
						
						ItemOption atk = it.getOption(NameOptionItem.SAT_THUONG_CO_BAN);
						int petdam = 0;
						short idEffectSkill = -1;
						if (atk != null) {
							int dameSkill = 0;
							petdam = Char.getValueRandomMinMax(atk.getRealValue(it), atk.getRealvalue2(it));
							if(petHaveSkillBua(it)){
								if(now - petCooldown[CD_SKILL_BUA] > delayNewAttack){// danh skill dinh effect
									petCooldown[CD_SKILL_BUA] = now;
									idSkillAttack = getIdSkillBua(it);
									if(idSkillAttack<0)
										idSkillAttack = 1;
									idEffectSkill = getIdEffectSkillBua(idSkillAttack);
									dameSkill = p.getDameHe()*it.getOption(getOptionByIdEffect(idEffectSkill)).getValue2()/100;
									dameSkill -= petdam*target.getKhang(getHeSkillBua(idSkillAttack))[1]/Char.PC_DIV;
									if(dameSkill > petdam)
										petdam = dameSkill;
								}
							}
							petdam=(petdam*hesodam)/Char.PC_UP;
							if(dameSkill == 0)
								petdam += petdam * 1500 / Char.PC_DIV; // bonus dame
							if(target.getItemTime() != null){
								petdam = (it.level*10*target.getMaxHp())/Char.PC_DIV;
							}
						}
						if(target.isRuongMaQuai())
							petdam=1;
						if(target.isThungGo())
							petdam=1;
//						petdam=1;
						if(petdam <= 0 || Map.r.nextInt(100)<10 || target.isThanHuu()){
							p.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackplayer1",EffectManager.ID_TEXT_NE));
							p.sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackplayer1",EffectManager.ID_TEXT_NE));
						}else{
							if(target.isMonsterVantieu()&&petdam>target.getMaxHp()/100){
								petdam = target.getMaxHp()/100;
							}
							long pcBaoHo=target.getPcBaoHo();
							if(pcBaoHo>0){
								petdam-=(petdam*pcBaoHo/Char.PC_DIV);
							}
							target.hp -= petdam;
							petTarget.add(target);
							petDam.add(petdam);
							checkEffectAttack(target, petdam, it,atk,p,idEffectSkill);
							totalexp+=target.getXpReceive(petdam, p.lvDetail.lv, p);
							petLienKich(p,target,it);
							if(target.hp <= 0){
								target.onDie(p, 0, p);
							}
						}
					}
				}
			}
//			System.out.println("TONG SO MUC TIEU: "+petTarget.size());
			if(petTarget.size() > 0){
				p.sendMessage(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, idSkillAttack, 30));
				p.sendToNearPlayer(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, idSkillAttack, 30));
				totalexp=Map.CalCulatorExpParty(p, totalexp);
				try {
					Map.addXPForChar(p, totalexp,true);
				} catch (IOException e) {
				}
			}
			petCooldown[CD_ATTACK] = now;
		}
	}
	public static int idTestAttack = 0;
	public void doPetBuff(short idSkill, Char p,Item it){
		ItemOption op = getOptionBuff(idSkill,it);
		if(idSkill == 0){
			long maxhp=p.getMaxHp();
			long hpRestore = (op.getRealValue(it)*maxhp)/Char.PC_DIV + p.getHp();
			if(hpRestore<= p.getMaxHp())
				p.setHp((int)hpRestore);
			else
				p.setHp(p.getMaxHp());
			p.sendMessage(MessageCreator.createMsgUpdateMpHp(p,(int)(op.getRealValue(it)*maxhp/Char.PC_DIV), 0,NameOptionItem.COLOR_ITEM_WHITE, "","douseitem char 1", -1));
			p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
			p.sendCharInfo2Near();
			Message m = MessageCreator.createMsgPetBuff(p.id, idSkill, 1000,p.cat);
			p.sendMessage(m);
			p.sendToNearPlayer(m);
		}else{
			short idEffect = getIdEffect(idSkill);
			if(idEffect > -1){
				int timeBuff = 30000;
				if(idEffect == EffectManager.EFF_PET_BAT_TU)
					timeBuff = op.getRealValue(it);
				EffectManager eff = new EffectManager();
				eff.id = idEffect ;
				eff.timeExist = System.currentTimeMillis()+ timeBuff;
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = p.id;
				eff.x = p.x;
				eff.y = p.y;
				eff.cat = p.cat;
				p.doAddEffect(eff,op.getRealValue(it),0);
				Message m = MessageCreator.createMsgPetBuff(p.id, idSkill, timeBuff,p.cat);
				p.sendMessage(m);
				p.sendToNearPlayer(m);
//				p.sendMessage(MessageCreator.createMsgTimeCountdown(it.getName() +" "+Text.REMAIN,ituse.getTimeExist()/1000, -1, it.idTemplate,1,it.getItemTemplate().idIcon));
			}
		}
		doSkillBuff(it,p);
	}
	
	private void doPetAttack(short idSkill, Char p, Vector<LiveActor> targets,Item it){
		Vector<LiveActor> petTarget = new Vector<LiveActor>();
		Vector<Integer> petDam = new Vector<Integer>();
		int hesodam = 100;
		if(isPetBinhThuong(it))
			hesodam = 75;
		int somuctieu = it.getOption(NameOptionItem.DANH_LAN).getValue();
//		System.out.println("doPetAttack MUC TIEU LAN: "+somuctieu+" >> "+targets.size());
		int totalexp = 0;
		for(int i = 0;i < targets.size();i++){
			if(petTarget.size() < somuctieu){
				LiveActor target = targets.get(i);
				if(target.hp > 0 && target.isAvailable() && p.isAvailable() && !target.isJustReviely() && !target.isBatTubyPet()){
					if(!p.ownerCanHitBoss(target)){
						continue;
					}
					
					ItemOption atk = getOptionAttack(idSkill,it);
					int petdam = 0;
					if (atk != null) {
						petdam = Char.getValueRandomMinMax(atk.getRealValue(it), atk.getRealvalue2(it));
						petdam=(petdam*hesodam)/Char.PC_UP;
						petdam += petdam * 1500 / Char.PC_DIV; // bonus dame
						if(target.getItemTime() != null)
							petdam = (it.level*10*target.getMaxHp())/Char.PC_DIV;
					}
					if(target.isRuongMaQuai()){
						petdam=1;
					}
					if(target.isThungGo())
						petdam=1;
					if(petdam <= 0 || Map.r.nextInt(100)<10 || target.isThanHuu()){
						p.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackplayer1",EffectManager.ID_TEXT_NE));
						p.sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackplayer1",EffectManager.ID_TEXT_NE));
					}else{
						if(target.isMonsterVantieu()&&petdam>target.getMaxHp()/100){
							petdam = target.getMaxHp()/100;
						}
						petdam -= (petdam*target.getKhang(getHe(idSkill))[1]/Char.PC_DIV);
						long pcBaoHo=target.getPcBaoHo();
						if(pcBaoHo>0){
							petdam-=(petdam*pcBaoHo/Char.PC_DIV);
						}
						int mpchuyen=target.getMpChuyenHoaFromDam(petdam);
						petdam-=mpchuyen;
						target.subMp(mpchuyen);
						
						target.hp -= petdam;
						petTarget.add(target);
						petDam.add(petdam);
						checkEffectAttack(target,petdam,it,atk,p,DEFAULT_VALUE);
						if(target.hp <= 0){
							target.onDie(p, 0, p);
						}
						totalexp+=target.getXpReceive(petdam, p.lvDetail.lv, p);
						petLienKich(p,target,it);
					}
				}
			}
		}
//		System.out.println("MUC TIEU DANH :"+petTarget.size());
		if(petTarget.size() > 0){
			if(idSkill == 0)
				idSkill = 6;
			p.sendMessage(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, idSkill, getRangeSkill(idSkill)));
			p.sendToNearPlayer(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, idSkill, getRangeSkill(idSkill)));
			totalexp=Map.CalCulatorExpParty(p, totalexp);
			try {
				Map.addXPForChar(p, totalexp,true);
			} catch (IOException e) {
			}
		}
	}
	
	private short getSkillAttack(){
		Vector<Short> vSkill = new Vector<Short>();
		short idSkill = -1;
		for(short i = 0; i < pet_Skill_Attack.length;i++){
			if(pet_Skill_Attack[i]>-1){
				vSkill.add(i);
			}
		}
		if(vSkill.size() > 0){
			idSkill = vSkill.remove(Map.r.nextInt(vSkill.size()));
			if(vSkill.size() > 1&&idSkill == lastSkillAttack){
				idSkill = vSkill.remove(Map.r.nextInt(vSkill.size()));
			}
		}
		lastSkillAttack = idSkill;
		idSkill++;
		return idSkill;
	}
	
	public short getSkillBuff(){
		Vector<Short> vSkill = new Vector<Short>();
		short idSkill = -1;
		for(short i = 0; i < pet_Skill_Buff.length;i++){
			if(pet_Skill_Buff[i]>-1){
				vSkill.add(i);
			}
		}
		if(vSkill.size() > 0){
			idSkill = vSkill.remove(Map.r.nextInt(vSkill.size()));
			if(vSkill.size() > 1&&idSkill == lastSkillBuff){
				idSkill = vSkill.remove(Map.r.nextInt(vSkill.size()));
			}
		}
		lastSkillBuff = idSkill;
		return idSkill;
	}
	
	private ItemOption getOptionAttack(short idSkill,Item it){
		ItemOption op = null;
		switch(idSkill){
		case 1:
			op = it.getOption(NameOptionItem.PET_DANH_THUONG);
			break;
		case 6:
			op = it.getOption(NameOptionItem.PET_KIM_SAT);
			break;
		case 5:
			op = it.getOption(NameOptionItem.PET_THUY_SAT);
			break;
		case 2:
			op = it.getOption(NameOptionItem.PET_MOC_SAT);
			break;
		case 4:
			op = it.getOption(NameOptionItem.PET_HOA_SAT);
			break;
		case 3:
			op = it.getOption(NameOptionItem.PET_THO_SAT);
			break;
		}
		return op;
	}
	
	private ItemOption getOptionBuff(short idSkill,Item it){
		ItemOption op = null;
		switch(idSkill){
		case 0:
			op = it.getOption(NameOptionItem.PET_HOI_MAU);
			break;
		case 1:
			op = it.getOption(NameOptionItem.PET_GIAM_ST);
			break;
		case 2:
			op = it.getOption(NameOptionItem.PET_TANG_ST);
			break;
		case 3:
			op = it.getOption(NameOptionItem.PET_BO_QUA_NE_TRANH);
			break;
		case 4:
			op = it.getOption(NameOptionItem.PET_TANG_NE_TRANH);
			break;
		case 5:
			op = it.getOption(NameOptionItem.PET_BAT_TU);
			break;
		}
		return op;
	}
	
	private short getIdEffect(short idSkill){
		if(idSkill == 1)
			return EffectManager.EFF_PET_GIAM_ST;
		if(idSkill == 2)
			return EffectManager.EFF_PET_TANG_ST;
		if(idSkill == 3)
			return EffectManager.EFF_PET_BO_QUA_NE_TRANH;
		if(idSkill == 4)
			return EffectManager.EFF_PET_TANG_NE_TRANH;
		if(idSkill == 5)
			return EffectManager.EFF_PET_BAT_TU;
		return -1;
	}
	
	private boolean isPetDoi(Item it){
		return it.getOption(NameOptionItem.PET_STT_DOI)!= null;
	}
	private boolean isPetBinhThuong(Item it){
		return it.getOption(NameOptionItem.PET_STT_BINH_THUONG) != null;
	}
	
	public boolean cho_pet_an(Actor TypeThucAn,Char p,Item it){
		if(TypeThucAn.isThucAnSucKhoePet()){
			int pcThucAn = TypeThucAn.getOption(NameOptionItem.PET_PC_SUCKHOE).getValue();
			short[] listOption = {NameOptionItem.PET_STT_NO,NameOptionItem.PET_STT_BINH_THUONG,NameOptionItem.PET_STT_DOI};
			for(int i = 0;i<listOption.length;i++){
				ItemOption op = it.getOption(listOption[i]);
				if(op!=null){
					if(op.getValue() >= 48000){
						p.sendMessage(MessageCreator.createServerNotifyWhite("No quá rồi đừng cho ăn nữa"));
						return false;
					}
					op.setValue(pcThucAn+op.getValue());
					int pc = op.getValue();
					if(pc >= 7000){
						if(op.getIDname()!=NameOptionItem.PET_STT_NO){
//							if(op.idNameOption == NameOptionItem.PET_STT_DOI)
							it.allOptionItem.remove(op.idNameOption);
							op = new ItemOption(NameOptionItem.PET_STT_NO);
							op.setValue(pc);
							it.allOptionItem.put(op.getIDname(),op);
							p.calculateAttrib(false);
						}
					}else if(pc >= 3000){
						if(op.getIDname()!=NameOptionItem.PET_STT_BINH_THUONG){
							it.allOptionItem.remove(op.idNameOption);
							op = new ItemOption(NameOptionItem.PET_STT_BINH_THUONG);
							op.setValue(pc);
							it.allOptionItem.put(op.getIDname(),op);
							p.calculateAttrib(false);
						}
					}
	//				timeActive = System.currentTimeMillis()+op.value*1800;
					break;
				}
			}
		}else if(TypeThucAn.getIdTemplate() == ItemTemplate.THUC_AN_THAO_DUOC){
			if(it.level >= 30){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Thú nuôi đã đạt cấp độ tối đa"));
				return false;
			}
			if(thaoduoc < uplv[it.level-1][THAO_DUOC]){
				thaoduoc++;
			}else{
				p.sendMessage(MessageCreator.createServerNotifyWhite("Đã ăn đủ số lượng ở cấp độ này"));
				return false;
			}
			if((thaoduoc == uplv[it.level-1][THAO_DUOC] && contrung == uplv[it.level-1][CON_TRUNG] && thit == uplv[it.level-1][THIT]) || (p.charname.equals("chienthan") && cheatlvPet)){
				it.level++;
				thaoduoc = 0;
				thit = 0;
				contrung = 0;
				if(it.level == 10){
					it.idTemplate = it.getItemTemplate().iditemUp;
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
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
				}
				if(it.level == 20){
					it.idTemplate = it.getItemTemplate().iditemUp;
					int index = 0;
					if(haveSkillAttack())
						index = Util5L.getRandomMinMax(0, 5);
					else {
						index = Util5L.getRandomMinMax(6, 11);
						ItemOption op = new ItemOption(NameOptionItem.DANH_LAN);
						short[] value = new short[]{3,5};
						setItemOption(it, op, value);
					}
					ItemOption op = new ItemOption(ID_OPTION_KY_NANG[index]);
					short value[] = new short[]{VALUE_MIN_OPITON_RANDOM[index],VALUE_MAX_OPITON_RANDOM[index]};
					setItemOption(it,op, value);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
				}
			}
		}else if(TypeThucAn.getIdTemplate() == ItemTemplate.THUC_AN_CON_TRUNG){
			if(it.level >= 30){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Thú nuôi đã đạt cấp độ tối đa"));
				return false;
			}
			if(contrung < uplv[it.level-1][CON_TRUNG]){
				contrung++;
			}else{
				p.sendMessage(MessageCreator.createServerNotifyWhite("Đã ăn đủ số lượng ở cấp độ này"));
				return false;
			}
			if(thaoduoc == uplv[it.level-1][THAO_DUOC] && contrung == uplv[it.level-1][CON_TRUNG] && thit == uplv[it.level-1][THIT]){
				it.level++;
				thaoduoc = 0;
				thit = 0;
				contrung = 0;
				if(it.level == 10){
					it.idTemplate = it.getItemTemplate().iditemUp;
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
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
				}
				if(it.level == 20){
					it.idTemplate = it.getItemTemplate().iditemUp;
					int index = 0;
					if(haveSkillAttack())
						index = Util5L.getRandomMinMax(0, 5);
					else 
						index = Util5L.getRandomMinMax(6, 11);
					ItemOption op = new ItemOption(ID_OPTION_KY_NANG[index]);
					short value[] = new short[]{VALUE_MIN_OPITON_RANDOM[index],VALUE_MAX_OPITON_RANDOM[index]};
					setItemOption(it,op, value);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
				}
			}
		}else if(TypeThucAn.getIdTemplate() == ItemTemplate.THUC_AN_THIT){
			if(it.level >= 30){
				p.sendMessage(MessageCreator.createServerNotifyWhite("Thú nuôi đã đạt cấp độ tối đa"));
				return false;
			}
			if(thit < uplv[it.level-1][THIT]){
				thit++;
			}else{
				p.sendMessage(MessageCreator.createServerNotifyWhite("Đã ăn đủ số lượng ở cấp độ này"));
				return false;
			}
			if(thaoduoc == uplv[it.level-1][THAO_DUOC] && contrung == uplv[it.level-1][CON_TRUNG] && thit == uplv[it.level-1][THIT]){
				it.level++;
				thaoduoc = 0;
				thit = 0;
				contrung = 0;
				if(it.level == 10){
					it.idTemplate = it.getItemTemplate().iditemUp;
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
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
				}
				if(it.level == 20){
					it.idTemplate = it.getItemTemplate().iditemUp;
					int index = 0;
					if(haveSkillAttack())
						index = Util5L.getRandomMinMax(0, 5);
					else 
						index = Util5L.getRandomMinMax(6, 11);
					ItemOption op = new ItemOption(ID_OPTION_KY_NANG[index]);
					short value[] = new short[]{VALUE_MIN_OPITON_RANDOM[index],VALUE_MAX_OPITON_RANDOM[index]};
					setItemOption(it,op, value);
					p.sendMessage(MessageCreator.createMainCharInfoMessage(p));
					p.sendMessage(MessageCreator.createCharWearingMessage(p));
				}
			}
		}
//		AddXPforPet(this, exp,it);
		p.sendMessage(MessageCreator.createCharWearingMessage(p));
		return true;
	
	}
	
	public boolean haveSkillBuff(){
		for(int i = 0;i<pet_Skill_Buff.length;i++){
			if(pet_Skill_Buff[i] > -1)
				return true;
		}
		return false;
	}
	public boolean haveSkillAttack(){
		for(int i = 0;i<pet_Skill_Attack.length;i++){
			if(pet_Skill_Attack[i] > -1)
				return true;
		}
		return false;
	}
	
	private byte getHe(short idSkill){
		switch(idSkill){
		case 0:
		case 1:
			return -1;
		case 2: return Char.HE_MOC;
		case 3: return Char.HE_THO;
		case 4: return Char.HE_HOA;
		case 5: return Char.HE_THUY;
		case 6: return Char.HE_KIM;
		}
		return -1;
	}
	
	private int getRangeSkill(short idSkill){
		switch(idSkill){
		case 0: return 100;
		case 1: return 100;
		case 2: return 130;
		case 3: return 100;
		case 4: return 120;
		case 5: return 110;
		case 6: return 110;
		}
		return 30;
	}
	
	private boolean isPetHo(Actor it){
		return it.getIdTemplate() == ItemTemplate.PET_HO_1 || it.getIdTemplate() == ItemTemplate.PET_HO_2 || it.getIdTemplate() == ItemTemplate.PET_HO_3;
	}
	private boolean isPetBienBuc(Actor it){
		return it.getIdTemplate() == ItemTemplate.PET_DOI_1 || it.getIdTemplate() == ItemTemplate.PET_DOI_2 || it.getIdTemplate() == ItemTemplate.PET_DOI_3;

	}
	public static final int timeHieuUngPet = 3000;
	public void checkEffectAttack(LiveActor actor, int damAttack,Item it,ItemOption op,Char p,short idEffectSkill){
		if(!testPetEffectAttack){
			if (actor.isKimChungTrao()) {
				return;
			}	
			if(damAttack <= 0)
				return;
			if(idEffectSkill > -1 ){
				ItemOption option = it.getOption(getOptionByIdEffect(idEffectSkill));
				if(option!=null){
					EffectManager eff = new EffectManager();
					eff.id = idEffectSkill;
					eff.timeExist = System.currentTimeMillis() + 30000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = actor.id;
					eff.x = actor.x;
					eff.y = actor.y;
					eff.cat = actor.cat;
					eff.dam = option.getValue();
					actor.doAddEffect(eff,0,0);
					eff.paintTop = 1;
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,
							eff.getTimeExist(), eff.type, eff.idActor, eff.x,
							eff.y, eff.cat, eff.paintTop);
					p.sendMessage(m);					
					p.sendToNearPlayer(m);
				}
			}
//			Random r = new Random();
			//add hieu ung dua vao he skill danh cua pet 
			if(Map.r.nextInt(10000)<500){
				if(actor.hp > 0){
					if(op.idNameOption == NameOptionItem.PET_KIM_SAT){
						if(!actor.isTrongThuong()){
							int timeTrongThuong = timeHieuUngPet - actor.getPcGiamTimeTrongThuong()*timeHieuUngPet/Char.PC_DIV;
							EffectManager eff = new EffectManager();
							eff.id = EffectManager.EFF_TRONG_THUONG;
							eff.timeExist = System.currentTimeMillis() + timeTrongThuong;
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = actor.id;
							eff.x = actor.x;
							eff.y = actor.y;
							eff.cat = actor.cat;
							actor.doAddEffect(eff,0,0);
							eff.paintTop = 1;
							Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,
									eff.getTimeExist(), eff.type, eff.idActor, eff.x,
									eff.y, eff.cat, eff.paintTop);
							p.sendMessage(m);
							p.sendToNearPlayer(m);
						}
					}else if(op.idNameOption == NameOptionItem.PET_THUY_SAT){
						if(!actor.isDongBang()){
							int timeDongBang = timeHieuUngPet - actor.getPcGiamTimeDongBang()*timeHieuUngPet/Char.PC_DIV;
							EffectManager eff = new EffectManager();
							eff.id = EffectManager.EFF_DONG_BANG;
							eff.timeExist = System.currentTimeMillis() + timeDongBang;
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = actor.id;
							eff.x = actor.x;
							eff.y = actor.y;
							eff.cat = actor.cat;
							actor.doAddEffect(eff,0,0);
							eff.paintTop = 1;
							Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,
									eff.getTimeExist(), eff.type, eff.idActor, eff.x,
									eff.y, eff.cat, eff.paintTop);
							p.sendMessage(m);
							p.sendToNearPlayer(m);
						}
					}else if(op.idNameOption == NameOptionItem.PET_MOC_SAT){
						if (actor.hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU) == null) {
							int damEff = actor.getMaxHp() * 100 / Char.PC_DIV;
							EffectManager eff = new EffectManager();
							eff.id = EffectManager.EFF_DI_CHUYEN_MAT_MAU;
							eff.timeExist = System.currentTimeMillis() + 5000;
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = actor.id;
							eff.x = actor.x;
							eff.y = actor.y;
							eff.cat = actor.cat;
							eff.damEff = damEff;
							eff.idAttacker = p.id;
							eff.timeStart = System.currentTimeMillis();
							actor.doAddEffect(eff, null,5000);
							eff.paintTop = 1;
							Message m = MessageCreator.createMsgDynamicNewEffect(
									eff.id, eff.getTimeExist(), eff.type, eff.idActor,
									eff.x, eff.y, eff.cat, eff.paintTop);
							p.sendMessage(m);
							p.sendToNearPlayer(m);
						}
					}else if(op.idNameOption == NameOptionItem.PET_HOA_SAT){
						if(!actor.isBong()){
							int timeBong = timeHieuUngPet - timeHieuUngPet*actor.getPcGiamTimeBong()/Char.PC_DIV;
							short idEff = EffectManager.EFF_BONG;
							if (actor.cat != Actor.CAT_PLAYER)
								idEff = EffectManager.EFF_BONG_QUAI;
							EffectManager eff = new EffectManager();
							eff.id = idEff;
							eff.timeExist = System.currentTimeMillis() + timeBong;
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = actor.id;
							eff.x = actor.x;
							eff.y = actor.y;
							eff.cat = actor.cat;
							eff.damEff = 2000;
							actor.doAddEffect(eff,0,0);
							eff.paintTop = 1;
							Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,
									eff.getTimeExist(), eff.type, eff.idActor, eff.x,
									eff.y, eff.cat, eff.paintTop);
							p.sendMessage(m);
							p.sendToNearPlayer(m);
						}
					}else if(op.idNameOption == NameOptionItem.PET_THO_SAT){
						if(!actor.isChoang()){
							int timeChoang = timeHieuUngPet - timeHieuUngPet*actor.getPcGiamTimeChoang()/Char.PC_DIV;
							EffectManager eff = new EffectManager();
							eff.id = EffectManager.EFF_CHOANG;
							eff.timeExist = System.currentTimeMillis()+timeChoang;
							eff.type = EffectManager.TYPE_AT_ACTOR;
							eff.idActor = actor.id;
							eff.x = actor.x;
							eff.y = actor.y;
							eff.cat = actor.cat;
							actor.doAddEffect(eff,0,0);
							eff.paintTop = 1;
							Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,
									eff.getTimeExist(), eff.type, eff.idActor, eff.x,
									eff.y, eff.cat, eff.paintTop);
							p.sendMessage(m);
							p.sendToNearPlayer(m);
						}
					}
				}
			}
			op = it.getOption(NameOptionItem.VAT_NGA);
			if(op!=null){
				if(Map.r.nextInt(10000) < op.getValue()){
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_VAT_NGA;
					eff.timeExist = System.currentTimeMillis() + 4000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = actor.id;
					eff.x = actor.x;
					eff.y = actor.y;
					eff.cat = actor.cat;
					actor.doAddEffect(eff,0,0);
					eff.paintTop = 1;
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,eff.getTimeExist(), eff.type, eff.idActor, eff.x,eff.y, eff.cat, eff.paintTop);
					p.sendMessage(m);
					p.sendToNearPlayer(m);
				}
			}
			op = it.getOption(NameOptionItem.HOANG_MANG);
			if(op!=null){
				if(Map.r.nextInt(100)< op.getValue()){
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_HOANG_MANG;
					eff.timeExist = System.currentTimeMillis() + 10000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = actor.id;
					eff.x = actor.x;
					eff.y = actor.y;
					eff.cat = actor.cat;
					eff.dam = op.getValue2();
					actor.doAddEffect(eff,0,0);
					eff.paintTop = 1;
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,eff.getTimeExist(), eff.type, eff.idActor, eff.x,eff.y, eff.cat, eff.paintTop);
					p.sendMessage(m);
					p.sendToNearPlayer(m);
				}
			}
			if(actor.cat == Actor.CAT_PLAYER){
				op = it.getOption(NameOptionItem.PHU_THAN);
				if(op!=null){
					int pc=Map.r.nextInt(10000);
					pc=10;
//					System.out.println("check phu than ne: "+op.getValue()+" >> "+pc);
					if(pc<op.getValue()){
						EffectManager eff = new EffectManager();
						eff.id = EffectManager.EFF_NGU;
						eff.timeExist = System.currentTimeMillis() + 10000;
						eff.type = EffectManager.TYPE_AT_ACTOR;
						eff.idActor = actor.id;
						eff.x = actor.x;
						eff.y = actor.y;
						eff.cat = actor.cat;
						actor.doAddEffect(eff,0,0);
						eff.paintTop = 1;
						Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,eff.getTimeExist(), eff.type, eff.idActor, eff.x,eff.y, eff.cat, eff.paintTop);
						p.sendMessage(m);
						p.sendToNearPlayer(m);
					}
				}
			}
			op = it.getOption(NameOptionItem.HU_NHUOC);
			if(op!=null){
				if(Map.r.nextInt(10000)< op.getValue()){
					EffectManager eff = new EffectManager();
					eff.id = EffectManager.EFF_SUY_YEU;
					eff.timeExist = System.currentTimeMillis() + 4000;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = actor.id;
					eff.x = actor.x;
					eff.y = actor.y;
					eff.cat = actor.cat;
					actor.doAddEffect(eff,0,0);
					eff.paintTop = 1;
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,eff.getTimeExist(), eff.type, eff.idActor, eff.x,eff.y, eff.cat, eff.paintTop);
					p.sendMessage(m);
					p.sendToNearPlayer(m);
				}
			}
			if(System.currentTimeMillis() - petCooldown[CD_EFFECT] < 0)
				return;
			if(Map.r.nextInt(10000)>2000)
				return;
		}
		int timeDuyTri = 5000;
		if(testPetEffectAttack)
			timeDuyTri = 10000;
		if(actor.getHp() > 0 && it.getOption(NameOptionItem.PET_PHA_GIAP) != null && timeDuyTri > 0){
			if (actor.hEffectServer.get(EffectManager.EFF_PET_PHA_GIAP) == null) {
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_PET_PHA_GIAP;
				eff.timeExist = System.currentTimeMillis() + timeDuyTri;
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = actor.id;
				eff.x = actor.x;
				eff.y = actor.y;
				eff.cat = actor.cat;
				actor.doAddEffect(eff,0,0);
				eff.paintTop = 1;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,eff.getTimeExist(), eff.type, eff.idActor, eff.x,eff.y, eff.cat, eff.paintTop);
				p.sendMessage(m);
				p.sendToNearPlayer(m);
			}
		}
		if(actor.getHp() > 0 && it.getOption(NameOptionItem.PET_SUY_NHUOC) != null && timeDuyTri > 0){
			if (actor.hEffectServer.get(EffectManager.EFF_PET_SUY_NHUOC) == null) {
				EffectManager eff = new EffectManager();
				eff.id = EffectManager.EFF_PET_SUY_NHUOC;
				eff.timeExist = System.currentTimeMillis() + timeDuyTri;
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = actor.id;
				eff.x = actor.x;
				eff.y = actor.y;
				eff.cat = actor.cat;
				actor.doAddEffect(eff,0,0);
				eff.paintTop = 1;
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id,eff.getTimeExist(), eff.type, eff.idActor, eff.x,eff.y, eff.cat, eff.paintTop);
				p.sendMessage(m);
				p.sendToNearPlayer(m);
			}
		}
		petCooldown[CD_EFFECT] = System.currentTimeMillis()+10000;
	}
	public void petRecooldown(){
		for(int i = 0;i<petCooldown.length;i++)
			petCooldown[i] = 0;
	}
	public boolean petHaveSkillBua(Item it){
		for(int i = 0;i<ID_SKILL_BUA.length;i++)
			 if(it.getOption(ID_SKILL_BUA[i])!=null)
				 return true;
		return false;
	}
	public byte getIdSkillBua(Item it){
		Vector<Byte> vSkill = new Vector<Byte>();
		byte idSkill = -1;
		for(byte i = 0; i < ID_SKILL_BUA.length;i++){
			if(it.getOption(ID_SKILL_BUA[i])!=null){
				vSkill.add(i);
			}
		}
		if(vSkill.size() > 0){
			idSkill = vSkill.get(Map.r.nextInt(vSkill.size()));
			idSkill+=2;
		}
		return idSkill;	
	}
	private static short getOptionByIdEffect(int idEffect){
		if(idEffect == EffectManager.EFF_DOC_THICH_CHU)
			return NameOptionItem.DOC_THICH_CHU;
		if(idEffect == EffectManager.EFF_CUONG_PHONG_CHU)
			return NameOptionItem.CUONG_PHONG_CHU;
		if(idEffect == EffectManager.EFF_MINH_HOA_CHU)
			return NameOptionItem.MINH_HOA_CHU;
		if(idEffect == EffectManager.EFF_CUC_BANG_CHU)
			return NameOptionItem.CUC_BANG_CHU;
		if(idEffect == EffectManager.EFF_XUYEN_Y_CHU)
			return NameOptionItem.XUYEN_Y_CHU;
		return -1;
	}
	private static byte getHeSkillBua(int idskill){
		if(idskill == 2)
			return Char.HE_MOC;
		if(idskill == 3)
			return Char.HE_THO;
		if(idskill == 4)
			return Char.HE_HOA;
		if(idskill == 5)
			return Char.HE_THUY;
		if(idskill == 6)
			return Char.HE_KIM;
		return -1;
	}
	private static short getIdEffectSkillBua(int idskill){
		if(idskill == 2)
			return EffectManager.EFF_DOC_THICH_CHU;
		if(idskill == 3)
			return EffectManager.EFF_CUONG_PHONG_CHU;
		if(idskill == 4)
			return EffectManager.EFF_MINH_HOA_CHU;
		if(idskill == 5)
			return EffectManager.EFF_CUC_BANG_CHU;
		if(idskill == 6)
			return EffectManager.EFF_XUYEN_Y_CHU;
		return -1;
	}
	public static short getIdEffectByItemOption(short idOption){
		if(idOption == NameOptionItem.NGUNG_BANG)
			return EffectManager.EFF_NGUNG_BANG;
		if(idOption == NameOptionItem.TU_DOC)
			return EffectManager.EFF_TU_DOC;
		if(idOption == NameOptionItem.PHAN_DIEM)
			return EffectManager.EFF_PHAN_DIEM;
		if(idOption == NameOptionItem.PHONG_LOI)
			return EffectManager.EFF_PHONG_LOI;
		if(idOption == NameOptionItem.PHI_HUYET)
			return EffectManager.EFF_PHI_HUYET;
		if(idOption == NameOptionItem.KIM_CANG)
			return EffectManager.EFF_KIM_CANG;
		return -1;
	}
	private static void doSkillBuff(Item it,Char p){
		for(int i  = 0;i < NEW_ID_SKILL_BUFF.length;i++){
			ItemOption op = it.getOption(NEW_ID_SKILL_BUFF[i]); 
			if(op!=null){
				short idEffect = getIdEffectByItemOption(op.idNameOption);
				if(idEffect > -1){
					int timeBuff = 30000;
					EffectManager eff = new EffectManager();
					eff.id = idEffect ;
					eff.timeExist = System.currentTimeMillis()+ timeBuff;
					eff.type = EffectManager.TYPE_AT_ACTOR;
					eff.idActor = p.id;
					eff.x = p.x;
					eff.y = p.y;
					eff.cat = p.cat;
					p.doAddEffect(eff,op.getRealvalue2(it)*100,0);
					Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop);
					p.sendMessage(m);
					p.sendToNearPlayer(m);
				}
			}
		}
	}
	private void doNormalAttack(Char p,LiveActor target,Item it,int pcBonus){
		Vector<LiveActor> petTarget = new Vector<LiveActor>();
		Vector<Integer> petDam = new Vector<Integer>();
		int totalexp = 0;
		int idSkillAttack = 1;
		if(target.hp > 0 && target.isAvailable() && !target.isJustReviely() && !target.isBatTubyPet()){
			ItemOption atk = it.getOption(NameOptionItem.SAT_THUONG_CO_BAN);
			int petdam = 0;
			short idEffectSkill = -1;
			if (atk != null) {
				petdam = Char.getValueRandomMinMax(atk.getRealValue(it), atk.getRealvalue2(it));
				petdam=(petdam*pcBonus)/Char.PC_UP;
				if(target.getItemTime() != null){
					petdam = (it.level*10*target.getMaxHp())/Char.PC_DIV;
				}
			}
			if(target.isRuongMaQuai())
				petdam=1;
			if(target.isThungGo())
				petdam=1;
			if(petdam <= 0 || Map.r.nextInt(100)<10 || target.isThanHuu()){
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackplayer1",EffectManager.ID_TEXT_NE));
				p.sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"map doattackplayer1",EffectManager.ID_TEXT_NE));
			}else{
				if(target.isMonsterVantieu()&&petdam>target.getMaxHp()/100){
					petdam = target.getMaxHp()/100;
				}
				long pcBaoHo=target.getPcBaoHo();
				if(pcBaoHo>0){
					petdam-=(petdam*pcBaoHo/Char.PC_DIV);
				}
				int mpchuyen=target.getMpChuyenHoaFromDam(petdam);
				petdam-=mpchuyen;
				target.subMp(mpchuyen);
				target.hp -= petdam;
				petTarget.add(target);
				petDam.add(petdam);
				checkEffectAttack(target, petdam, it,atk,p,idEffectSkill);
				totalexp+=target.getXpReceive(petdam, p.lvDetail.lv, p);
				if(target.hp <= 0){
					target.onDie(p, 0, p);
				}
			}
		}
		if(petTarget.size() > 0){
			p.sendMessage(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, idSkillAttack, 100));
			p.sendToNearPlayer(MessageCreator.createMsgPetAttack(petTarget, petDam, p.id, idSkillAttack, 100));
			totalexp=Map.CalCulatorExpParty(p, totalexp);
			try {
				Map.addXPForChar(p, totalexp,true);
			} catch (IOException e) {
			}
		}
	}

	public void petPhanKich(Char chunhan,LiveActor tg,Item it){
		doNormalAttack(chunhan, tg, it, it.getOption(NameOptionItem.PHAN_KICH).getValue2());
	}
	private void petLienKich(Char p,LiveActor target,Item it){
		if(it.getOption(NameOptionItem.LIEN_KICH)!=null&&Map.r.nextInt(10000)<it.getOption(NameOptionItem.LIEN_KICH).getValue()){
			doNormalAttack(p, target, it, 100);
		}
	}
	private boolean haveNewBuff(Item it){
		for(int i  = 0;i < NEW_ID_SKILL_BUFF.length;i++){
			ItemOption op = it.getOption(NEW_ID_SKILL_BUFF[i]); 
			if(op!=null){
				return true;
			}
		}
		return false;
	}
}
