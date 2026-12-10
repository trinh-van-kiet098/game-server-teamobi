package data;

import java.util.Hashtable;
import java.util.Vector;

import real.Actor;
import real.Char;
import real.Map;
import util.Util5L;

public class ThuCuoi extends NameOptionItem{
	public short vang=100,tim=150;
	public int chiSoAn=0;
	public static int INDEX_VALUE_HKL=0;
	public static int INDEX_VALUE_TKL=1;
	public static int INDEX_VALUE_TIEN_HAC=2;
	public static int INDEX_VALUE_SOI=3;
	public static int INDEX_VALUE_HEO=4;
	//item vàng 1 điểm, item tím 5 điểm, item cam 20 điểm, item lục bảo 100 điểm
	// vàng ăn 1 ngày dc 100 cái, tím dc 150 cái
	public static int total_item_cam_up_lv[]={
		0,100,200,300,400,600,800,
		1000,1200,1400,1600,1800,2200,2500,3000
	};
	public static long exp_require[][]={
		/*0,100*20,200*20,300*20,400*20,600*20,800*20,
		1000*20,1200*20,1400*20,1600*20,1800*20,2200*20,2500*20*/
		{0,4000,8000,12000,16000,24000,32000,40000,48000,56000,64000,72000,88000,100000,120000,120000},
		{0,4000,8000,12000,16000,24000,32000,40000,48000,56000,64000,72000,88000,100000,120000,120000},
		{0,2000,4000,6000,8000,12000,16000,20000,24000,28000,32000,36000,44000,50000,60000,60000},// hac
		{0,2000,4000,6000,8000,12000,16000,20000,24000,28000,32000,36000,44000,50000,60000,60000},// soi
		{0,3000,6000,9000,12000,18000,24000,30000,36000,42000,48000,54000,66000,75000,90000,90000},// heo
	};
	public boolean doEat(Item it,Actor item){
		if(chiSoAn>=exp_require[getIndexThuCuoi(it)][it.mysteryNumber]||it.mysteryNumber>14||item.getPointItemThuEat()==0){
			return false;
		}
		if(item.getColorItem()==Item.COLOR_YELLOW&&vang==0)
			return false;
		if(item.getColorItem()==Item.COLOR_VIOLET&&tim==0)
			return false;
		/*int diem=1;
		if(itemEat.getColorItem()==Item.COLOR_VIOLET){
			diem=5;
		}else if(itemEat.getColorItem()==Item.COLOR_ORANGE){
			diem=20;
		}else if(itemEat.isItemLucBao()){
			diem=20;
		} 
		if(itemEat.getColorItem()==Item.COLOR_YELLOW&&vang<=0){
			return;
		}
		if(itemEat.getColorItem()==Item.COLOR_VIOLET&&tim<=0){
			return;
		}*/
		if(item.getColorItem()==Item.COLOR_YELLOW){
			vang--;
		}else
			if(item.getColorItem()==Item.COLOR_VIOLET){
				tim--;
		}	
		chiSoAn+=item.getPointItemThuEat();
		ItemOption op=allOptionThu.get(TY_LE_NANG_CAP_THANH_CONG);
		int pc=(int)((chiSoAn*10000)/exp_require[getIndexThuCuoi(it)][it.mysteryNumber]);
		if(pc>10000)
			pc=10000;
		op.setValue(pc);
		op=it.allOptionItem.get(TY_LE_NANG_CAP_THANH_CONG);
		if(op==null){
			op=new ItemOption(TY_LE_NANG_CAP_THANH_CONG, 0, 0);
			it.allOptionItem.put(TY_LE_NANG_CAP_THANH_CONG,op);
		}
		op.setValue(pc);
		
		op=allOptionThu.get(XU_CAN_NANG_CAP);
		if(op==null){
			op=new ItemOption(XU_CAN_NANG_CAP);
			allOptionThu.put(XU_CAN_NANG_CAP, op);
		}
		if(pc<4000)
			pc=4000;
		long xu=TOTAL_XU_NANG_CAP[getIndexThuCuoi(it)][it.mysteryNumber]*pc/Char.PC_DIV;
		op.setValue((int)xu/*TOTAL_XU_NANG_CAP[it.mysteryNumber]*/);
		return true;
	}
	public boolean doEat(Item it,int p){
		if(chiSoAn>=exp_require[getIndexThuCuoi(it)][it.mysteryNumber]||it.mysteryNumber>14){
			return false;
		}
		chiSoAn+=p;
		ItemOption op=allOptionThu.get(TY_LE_NANG_CAP_THANH_CONG);
		int pc=(int)((chiSoAn*10000)/exp_require[getIndexThuCuoi(it)][it.mysteryNumber]);
		if(pc>10000)
			pc=10000;
		op.setValue(pc);
		
		op=it.allOptionItem.get(TY_LE_NANG_CAP_THANH_CONG);
		if(op==null){
			op=new ItemOption(TY_LE_NANG_CAP_THANH_CONG, 0, 0);
			it.allOptionItem.put(TY_LE_NANG_CAP_THANH_CONG,op);
		}
		op.setValue(pc);
		
		
		op=allOptionThu.get(XU_CAN_NANG_CAP);
		if(op==null){
			op=new ItemOption(XU_CAN_NANG_CAP);
			allOptionThu.put(XU_CAN_NANG_CAP, op);
		}
		if(pc<4000)
			pc=4000;
		long xu=TOTAL_XU_NANG_CAP[getIndexThuCuoi(it)][it.mysteryNumber]*pc/Char.PC_DIV;
		op.setValue((int)xu/*TOTAL_XU_NANG_CAP[it.mysteryNumber]*/);
		return true;
	}
	public static short ID_OPTION_DONT_INCREASE[]={
		TOC_DO_DI_CHUYEN_PC,TOC_DO_DI_CHUYEN_PC_DEACTIVE,
		TY_LE_GAY_CHOANG_PC,TY_LE_GAY_CHOANG_PC_DEACTIVE,
		TRONG_THUONG,TRONG_THUONG_DEACTIVE,
		TY_LE_TRONG_THUONG,TY_LE_TRONG_THUONG_DEACTIVE,
		HOANG_LOAN,HOANG_LOAN_DEACTIVE,
		TRUNG_CAN_NANG_CAP,
		HUYEN_TINH_CAN_NANG_CAP,
		XU_CAN_NANG_CAP,TY_LE_NANG_CAP_THANH_CONG,
		ADD_EXP,ADD_EXP_DEACTIVE,CHO_HAN_BANG,CHO_HOA_NGUYEN,CHO_KHIEN_NANG_LUONG,
		MAY_MAN_PC
	};
	static Hashtable<Short, Byte>allOptionDontIncrease=new Hashtable<Short, Byte>();
	static{
		for(int i=0;i<ID_OPTION_DONT_INCREASE.length;i++){
			allOptionDontIncrease.put(ID_OPTION_DONT_INCREASE[i],(byte)0);
		}
		System.out.println("exp thu cuoi");
		for(int i=0;i<exp_require.length;i++){
			System.out.print(exp_require[i]+",");
		}
	}
	public static int TOTAL_TRUNG_NANG_CAP[][]={
		{0,0,0,0,0,0,0,0,1,2,4,10,20,50,100},
		{0,0,0,0,0,0,0,0,1,2,4,10,20,50,100},
		{1,2,3,10,20,50,100,200,400,800,1000,2000,5000,5200,5500},
		{0,0,1,2,3,10,20,50,100,200,400,800,1000,1200,1500},
		{0,0,0,0,0,1,2,3,10,20,50,100,200,400,800},
	};
	public static long TOTAL_XU_NANG_CAP[][]={
		{0,100000,150000,500000,1000000,2500000,5000000,10000000,20000000,120000000,150000000,300000000,750000000,780000000,825000000},
		{0,100000,150000,500000,1000000,2500000,5000000,10000000,20000000,120000000,150000000,300000000,750000000,780000000,825000000},
		{0,100000,150000,500000,1000000,2500000,5000000,10000000,20000000,40000000,50000000,100000000,250000000,260000000,275000000},// hac
		{0,100000,150000,500000,1000000,2500000,5000000,10000000,20000000,40000000,50000000,100000000,250000000,260000000,275000000},// soi
		{0,100000,150000,500000,1000000,2500000,10000000,20000000,40000000,80000000,100000000,200000000,500000000,520000000,550000000},// heo
	};
	public static short OPTION_TIEM_NANG_ACTIVE[]={
		SUC_MANH,
		SINH_KHI,
		LINH_KHI,
		THAN_PHAP
	};
	public static short OPTION_TIEM_NANG_DEACTIVE[]={
		SUC_MANH_DEACTIVE,
		SINH_KHI_DEACTIVE,
		LINH_KHI_DEACTIVE,
		THAN_PHAP_DEACTIVE,
		
	};
	public static short OPTION_BASIC_ACTIVE[]={
//		SUC_MANH,
//		SINH_KHI,
//		LINH_KHI,
//		THAN_PHAP,
		SINH_LUC,
		NOI_LUC,
		SAT_THUONG_CO_BAN,
//		TOC_DO_DI_CHUYEN_PC,
	};
	public static short OPTION_BASIC_DEACTIVE[]={
		SINH_LUC_DEACTIVE,
		NOI_LUC_DEACTIVE,
		SAT_THUONG_CO_BAN_DEACTIVE,
//		TOC_DO_DI_CHUYEN_PC_DEACTIVE,
	};
	public static short OPTION_KHANG_PC[]={
		KHANG_THUY_PC,
		KHANG_DOC_PC,
		KHANG_HOA_PC,
		KHANG_THO_PC,
		KHANG_VAT_LY_PC,
		KHANG_TAT_CA_PC
	};
	public static short OPTION_KHANG_PC_DEACTIVE[]={
		KHANG_THUY_PC_DEACTIVE,
		KHANG_DOC_PC_DEACTIVE,
		KHANG_HOA_PC_DEACTIVE,
		KHANG_THO_PC_DEACTIVE,
		KHANG_VAT_LY_PC_DEACTIVE,
//		KHANG_TAT_CA_PC_DEACTIVE
	};
	public static short OPTION_SAT_THUONG_HE_PC[]={
		THUY_SAT_PC,
		DOC_SAT_PC,
		HOA_SAT_PC,
		THO_SAT_PC,
		SAT_THUONG_VAT_LY_PC,
	};
	public static short OPTION_SAT_THUONG_HE_PC_DEACTIVE[]={
		THUY_SAT_PC_DEACTIVE,
		DOC_SAT_PC_DEACTIVE,
		HOA_SAT_PC_DEACTIVE,
		THO_SAT_PC_DEACTIVE,
		SAT_THUONG_VAT_LY_PC_DEACTIVE,
	};
	public static short OPTION_SAT_THUONG_HE[]={
		SAT_LUC_HE_THUY,
		SAT_LUC_HE_MOC,
		SAT_LUC_HE_HOA,
		SAT_LUC_HE_THO,
		SAT_LUC_HE_KIM,
	};
	public static short OPTION_SAT_THUONG_HE_DEACTIVE[]={
		SAT_LUC_HE_THUY_DEACTIVE,
		SAT_LUC_HE_MOC_DEACTIVE,
		SAT_LUC_HE_HOA_DEACTIVE,
		SAT_LUC_HE_THO_DEACTIVE,
		SAT_LUC_HE_KIM_DEACTIVE,
	};
	
	public static short OPTION_KY_LAN[]={
		DUOI_MA,
		PC_XU_ROI,
		KHIEN_NANG_LUONG,
	};
	public static short OPTION_KY_LAN_DEACTIVE[]={
		DUOI_MA_DEACTIVE,
		PC_XU_ROI_DEACTIVE,
		KHIEN_NANG_LUONG_DEACTIVE,
	};
	public static short OPTION_DAC_BIET_2[]={
		ST_DANH_QUAI_THUC_VAT,
		ST_DANH_QUAI_DONG_VAT,
		ST_DANH_QUAI_TINH_ANH,
		ST_DANH_QUAI_THU_LINH,
		ST_DANH_QUAI_BOSS_PC,
		ADD_EXP,
	};
	public static short OPTION_DAC_BIET_DEACTIVE_2[]={
		ST_DANH_QUAI_THUC_VAT_DEACTIVE,
		ST_DANH_QUAI_DONG_VAT_DEACTIVE,
		ST_DANH_QUAI_TINH_ANH_DEACTIVE,
		ST_DANH_QUAI_THU_LINH_DEACTIVE,
		ST_DANH_QUAI_BOSS_PC_DEACTIVE,
		ADD_EXP_DEACTIVE,
	};
	public static short OPTION_DAC_BIET[]={
		SAT_THUONG_CHI_MANG,
		BO_QUA_SAT_THUONG,
		GIAM_SAT_THUONG_PC,
//		ADD_EXP,
		TANG_SAT_THUONG_PC
	};
	public static short OPTION_DAC_BIET_DEACTIVE[]={
		SAT_THUONG_CHI_MANG_DEACTIVE,
		BO_QUA_SAT_THUONG_DEACTIVE,
		GIAM_SAT_THUONG_PC_DEACTIVE,
//		ADD_EXP_DEACTIVE,
		TANG_SAT_THUONG_PC_DEACTIVE
	};
	public static short OPTION_NOI_TAI[]={
		TY_LE_GAY_CHOANG_PC,
		HOANG_LOAN,
		TRONG_THUONG,
		HAN_BANG_ACTIVE,
		HOA_NGUYEN_ACTIVE
	};
	public static short OPTION_NOI_TAI_DEACTIVE[]={
		TY_LE_GAY_CHOANG_PC_DEACTIVE,
		HOANG_LOAN_DEACTIVE,
		TRONG_THUONG_DEACTIVE,
		HAN_BANG_DEACTIVE,
		HOA_NGUYEN_DEACTIVE
	};
	public ThuCuoi() {
	}
	public int[] getInfoUpgrade(){
		// cap huyen hinh, sl trung can, ty le thanh cong, xu nang
		int[]vl={0,0,0,0};
		ItemOption op=allOptionThu.get(HUYEN_TINH_CAN_NANG_CAP);
		vl[0]=op.getValue();
		op=allOptionThu.get(TRUNG_CAN_NANG_CAP);
		vl[1]=op.getValue();
		op=allOptionThu.get(TY_LE_NANG_CAP_THANH_CONG);
		vl[2]=op.getValue();
		if(vl[2]<4000){
			vl[2]=0;
		}else if(vl[2]>=4000&&vl[2]<8000){
			vl[2]=100;
		}else if(vl[2]>=8000&&vl[2]<9900){
			vl[2]=200;
		}
		op=allOptionThu.get(XU_CAN_NANG_CAP);
		vl[3]=op.getValue();
		return vl;
	}
	public Hashtable<Short, ItemOption>allOptionThu=new Hashtable<Short, ItemOption>();
	public Hashtable<Short, ItemOption> doUpgradeThu(Item it,boolean isCreate,int lvup){
//		System.out.println("");
//		System.out.println("//////////thucuoi/////////// "+lvup);
		Hashtable<Short, ItemOption>alloption=new Hashtable<Short, ItemOption>();
		int pc=0;
		int lvcheck=1;
		if(lvcheck>1&&lvcheck<=5){
			pc=10;
		}
		else if(lvcheck>5&&lvcheck<=10){
			pc=15;
		}else if(lvcheck>10){
			pc=20;
		}
		NameOptionItem name=null;
		ItemOption op=null;
		if(isCreate){
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HOA_NGUYEN_DEACTIVE);
			op=it.allOptionItem.get(HOA_NGUYEN_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(HOA_NGUYEN_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HAN_BANG_DEACTIVE);
			op=it.allOptionItem.get(HAN_BANG_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(HAN_BANG_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(TY_LE_GAY_CHOANG_PC_DEACTIVE);
			op=it.allOptionItem.get(TY_LE_GAY_CHOANG_PC_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(TY_LE_GAY_CHOANG_PC_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(TY_LE_TRONG_THUONG_DEACTIVE);
			op=it.allOptionItem.get(TY_LE_TRONG_THUONG_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(TY_LE_TRONG_THUONG_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(TRONG_THUONG_DEACTIVE);
			op=it.allOptionItem.get(TRONG_THUONG_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(TRONG_THUONG_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HOANG_LOAN_DEACTIVE);
			op=it.allOptionItem.get(HOANG_LOAN_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(HOANG_LOAN_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(SINH_LUC_DEACTIVE);
			op=it.allOptionItem.get(SINH_LUC_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(SINH_LUC_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(NOI_LUC_DEACTIVE);
			op=it.allOptionItem.get(NOI_LUC_DEACTIVE);
			if(op!=null){
				ItemOption newop=new ItemOption(name.idActive,op.getValue(),op.getValue2());
				it.allOptionItem.remove(NOI_LUC_DEACTIVE);
				it.allOptionItem.put(newop.idNameOption,newop);
			}
			lvup=1;
			if(it.isHoaKyLan()||it.isThuyKyLan()){
				lvup=9;
			}else if(it.isSoi()){
				lvup=3;
			}else if(it.isHeoRung()){
				lvup=6;
			}
			
		}
		Vector<ItemOption>optionDeactive=new Vector<ItemOption>();
		// kiem tra xem co active dc option moi ko, co thi lay danh sach active
		for (ItemOption itop : it.allOptionItem.values()) {
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(itop.idNameOption);
			if(name.idColor==Item.COLOR_GRAY){
				optionDeactive.add(itop);
			}
			op=new ItemOption(itop.idNameOption, itop.getValue(), itop.getValue2());
		}
//		System.out.println("danh sach option deactive "+optionDeactive.size()+" "+it.mysteryNumber+" >> "+lvup);
		if(it.mysteryNumber<lvup){
			for(int j=0;j<lvup-it.mysteryNumber;j++){
				int s=0;
				if(Map.r.nextInt(100)<10+(it.mysteryNumber+j)*5)
					s=1;
				if(lvup>=15)
					s=optionDeactive.size();
				for(int i=0;i<s;i++){
					if(optionDeactive.size()>0){
						op=optionDeactive.remove(Map.r.nextInt(optionDeactive.size()));
						name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(op.idNameOption);
						ItemOption nop=new ItemOption(name.idActive, op.getValue(), op.getValue2());
						it.allOptionItem.remove(op.idNameOption);
						it.allOptionItem.put(nop.idNameOption,nop);
					}
				}
			}
			it.mysteryNumber=(byte)lvup;
		}
		for (ItemOption itop : it.allOptionItem.values()) {
			op=new ItemOption(itop.idNameOption, itop.getValue(), itop.getValue2());
			alloption.put(op.idNameOption, op);
		}
		for(int i=0;i<it.mysteryNumber;i++){
//			System.out.println("////////////////////// level////// "+lvcheck+" >> "+pc);
			for (ItemOption option : alloption.values()) {
				if(allOptionDontIncrease.get(option.idNameOption)==null){
//					if(option.idNameOption==SUC_MANH||option.idNameOption==SUC_MANH_DEACTIVE)
//						System.out.println("option layrane: "+option.idNameOption+" >> "+option.getNameOption()+" "+option.getValue()+" - "+option.getValue2());
					int vl=option.getValue();
					vl=vl+vl*pc/100;
					option.setValue(vl);
					
					vl=option.getValue2();
					vl=vl+vl*pc/100;
					option.setValue2(vl);
				}
//				alloption.put(op.idNameOption,op);
//				if(option.idNameOption==SUC_MANH||option.idNameOption==SUC_MANH_DEACTIVE)
//					System.out.println("option da tang: "+option.idNameOption+" >> "+option.getNameOption()+" "+option.getValue()+" - "+option.getValue2());
			}
			lvcheck++;
			if(lvcheck>1&&lvcheck<=5){
				pc=10;
			}else if(lvcheck>5&&lvcheck<=10){
				pc=15;
			}else if(lvcheck>10){
				pc=20;
			}
		}
		it.mysteryNumber=(byte)lvup;
		if(lvup<15){
			ItemOption tylenc=it.allOptionItem.get(TY_LE_NANG_CAP_THANH_CONG);
			long value=tylenc.getValue();
			if(value<4000)
				value=4000;
			op=/*it.allOptionItem*/alloption.get(XU_CAN_NANG_CAP);
			if(op==null){
				op=new ItemOption(XU_CAN_NANG_CAP);
				/*it.allOptionItem*/alloption.put(XU_CAN_NANG_CAP, op);
			}
			long xu=TOTAL_XU_NANG_CAP[getIndexThuCuoi(it)][it.mysteryNumber]*value/Char.PC_DIV;
			op.setValue((int)xu/*TOTAL_XU_NANG_CAP[it.mysteryNumber]*/);
			
			op=/*it.allOptionItem*/alloption.get(TRUNG_CAN_NANG_CAP);
			if(op==null){
				op=new ItemOption(TRUNG_CAN_NANG_CAP);
				/*it.allOptionItem*/alloption.put(TRUNG_CAN_NANG_CAP, op);
				
			}
			op.setValue(TOTAL_TRUNG_NANG_CAP[getIndexThuCuoi(it)][it.mysteryNumber]);
			
			op=/*it.allOptionItem*/alloption.get(HUYEN_TINH_CAN_NANG_CAP);
			if(op==null){
				op=new ItemOption(HUYEN_TINH_CAN_NANG_CAP);
				/*it.allOptionItem*/alloption.put(HUYEN_TINH_CAN_NANG_CAP, op);
			}
			op.setValue(it.mysteryNumber/3+1);
		}
		try {
			if(it.isThuyKyLan()){
				op=alloption.get(CHO_HAN_BANG);
				if(op==null){
					op=new ItemOption(CHO_HAN_BANG);
					alloption.put(CHO_HAN_BANG, op);
				}
				op.setValue(180-(it.mysteryNumber-1)*10);
				op=alloption.get(CHO_KHIEN_NANG_LUONG);
				if(op==null){
					op=new ItemOption(CHO_KHIEN_NANG_LUONG);
					alloption.put(CHO_KHIEN_NANG_LUONG, op);
				}
				op.setValue(180-(it.mysteryNumber-1)*10);
			}else if(it.isHoaKyLan()){
				op=alloption.get(CHO_HOA_NGUYEN);
				if(op==null){
					op=new ItemOption(CHO_HOA_NGUYEN);
					alloption.put(CHO_HOA_NGUYEN, op);
				}
				op.setValue(180-(it.mysteryNumber-1)*10);
				op=alloption.get(CHO_KHIEN_NANG_LUONG);
				if(op==null){
					op=new ItemOption(CHO_KHIEN_NANG_LUONG);
					alloption.put(CHO_KHIEN_NANG_LUONG, op);
				}
				op.setValue(180-(it.mysteryNumber-1)*10);
			}else{
				alloption.remove(CHO_HAN_BANG);
				alloption.remove(CHO_HOA_NGUYEN);
				alloption.remove(CHO_KHIEN_NANG_LUONG);
				
				it.allOptionItem.remove(CHO_HAN_BANG);
				it.allOptionItem.remove(CHO_HOA_NGUYEN);
				it.allOptionItem.remove(CHO_KHIEN_NANG_LUONG);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			op=alloption.get(SAT_THUONG_CO_BAN_DEACTIVE);
			if(op!=null){
				int value=op.getValue()*40/*70*//100;
				op.setValue(value);
				int value2=op.getValue2()*40/*70*//100;
				op.setValue2(value2);
			}else {
				op=alloption.get(SAT_THUONG_CO_BAN);
				if(op!=null){
					int value=op.getValue()*40/*70*//100;
					op.setValue(value);
					int value2=op.getValue2()*40/*70*//100;
					op.setValue2(value2);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		allOptionThu=alloption;
		return allOptionThu;
	}
	public ItemOption createOptionSpecial(Item it,int indexVl,boolean isMax){
		Vector<Short>idoption=new Vector<Short>();
		for(int i=0;i<OPTION_DAC_BIET_DEACTIVE.length;i++){
			idoption.add(OPTION_DAC_BIET_DEACTIVE[i]);
		}
		
//		short idsthe=OPTION_DAC_BIET_DEACTIVE[Map.r.nextInt(OPTION_DAC_BIET_DEACTIVE.length)];
		ItemOption op=null;
		while(idoption.size()>0/*it.allOptionItem.get(idsthe)!=null*/){
			short idsthe=OPTION_DAC_BIET_DEACTIVE[Map.r.nextInt(OPTION_DAC_BIET_DEACTIVE.length)];
			NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexVl], name.valueMax[indexVl],isMax));
			if(it.allOptionItem.get(idsthe)==null){
				it.allOptionItem.put(idsthe, op);
				break;
			}
		}
		return op;
	}
	public ItemOption createOptionSpecial2(Item it,int indexVl,boolean isMax){
		Vector<Short>idoption=new Vector<Short>();
		for(int i=0;i<OPTION_DAC_BIET_DEACTIVE_2.length;i++){
			idoption.add(OPTION_DAC_BIET_DEACTIVE_2[i]);
		}
		
//		short idsthe=OPTION_DAC_BIET_DEACTIVE[Map.r.nextInt(OPTION_DAC_BIET_DEACTIVE.length)];
		ItemOption op=null;
		while(idoption.size()>0/*it.allOptionItem.get(idsthe)!=null*/){
			short idsthe=OPTION_DAC_BIET_DEACTIVE_2[Map.r.nextInt(OPTION_DAC_BIET_DEACTIVE_2.length)];
			NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexVl], name.valueMax[indexVl],isMax));
			if(it.allOptionItem.get(idsthe)==null){
				it.allOptionItem.put(idsthe, op);
				break;
			}
		}
		return op;
	}
	public void createOptionRandomAtk(Item it,int indexVl,boolean isMax){
		Vector<Short>idoption=new Vector<Short>();
		for(int i=0;i<OPTION_SAT_THUONG_HE_DEACTIVE.length;i++){
			idoption.add(OPTION_SAT_THUONG_HE_DEACTIVE[i]);
		}
//		short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));//OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
		ItemOption op=null;
		while(/*it.allOptionItem.get(idsthe)!=null&&*/idoption.size()>0){
			short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));
			NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexVl], name.valueMax[indexVl],isMax));
			if(it.allOptionItem.get(idsthe)==null){
				it.allOptionItem.put(idsthe, op);
				break;
			}
		}
	}
	public void createOptionRandomAtkPC(Item it,int indexVl,boolean isMax){
		Vector<Short>idoption=new Vector<Short>();
		for(int i=0;i<OPTION_SAT_THUONG_HE_PC_DEACTIVE.length;i++){
			idoption.add(OPTION_SAT_THUONG_HE_PC_DEACTIVE[i]);
		}
//		short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));//OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
		ItemOption op=null;
		while(/*it.allOptionItem.get(idsthe)!=null&&*/idoption.size()>0){
			short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));
			NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexVl], name.valueMax[indexVl],isMax));
			if(it.allOptionItem.get(idsthe)==null){
				it.allOptionItem.put(idsthe, op);
				break;
			}
		}
	}
	public void createOptionRandomTiemNang(Item it,int indexVl,boolean isMax){
		Vector<Short>idoption=new Vector<Short>();
		for(int i=0;i<OPTION_TIEM_NANG_DEACTIVE.length;i++){
			idoption.add(OPTION_TIEM_NANG_DEACTIVE[i]);
		}
//		short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));//OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
		ItemOption op=null;
		while(/*it.allOptionItem.get(idsthe)!=null&&*/idoption.size()>0){
			short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));
			NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexVl], name.valueMax[indexVl],isMax));
			if(it.allOptionItem.get(idsthe)==null){
				it.allOptionItem.put(idsthe, op);
				break;
			}
		}
	}
	public void createOptionRandomKhang(Item it,int indexVl,boolean isMax){
		Vector<Short>idoption=new Vector<Short>();
		for(int i=0;i<OPTION_KHANG_PC_DEACTIVE.length;i++){
			idoption.add(OPTION_KHANG_PC_DEACTIVE[i]);
		}
//		short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));//OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
		ItemOption op=null;
		while(/*it.allOptionItem.get(idsthe)!=null&&*/idoption.size()>0){
			short idsthe=idoption.remove(Map.r.nextInt(idoption.size()));
			NameOptionItem name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexVl], name.valueMax[indexVl],isMax));
			if(it.allOptionItem.get(idsthe)==null){
				it.allOptionItem.put(idsthe, op);
				break;
			}
		}
	}
	public int getIndexThuCuoi(Item it){
		if(it.isHoaKyLan())
			return INDEX_VALUE_HKL;
		if(it.isThuyKyLan())
			return INDEX_VALUE_TKL;
		if(it.isSoi())
			return INDEX_VALUE_SOI;
		if(it.isHeoRung())
			return INDEX_VALUE_HEO;
		return INDEX_VALUE_TIEN_HAC;
	}
	public static int VALUE_LUCKY_KY_LAN[]={100,150,200,250,300,350,400,450,500};
	public static int PC_VALUE_LUCKY_KY_LAN[]={500,500,400,400,200,150,50,20,10};
	public static int getValueLucKyKyLan(){
		int index=Util5L.getIndexRandom(PC_VALUE_LUCKY_KY_LAN);
		return VALUE_LUCKY_KY_LAN[index];
	}
	public void createOptionThu(Item it,boolean isMax){
		ItemOption op=null;
		int indexvl=INDEX_VALUE_TIEN_HAC;
		NameOptionItem name=null;
		int lvup=1;
		
		it.mysteryNumber=1;
		if(it.isHoaKyLan()){
//			it.level=1/*9*/;
			it.colorName=COLOR_GREEN;
			lvup=9;
			indexvl=INDEX_VALUE_HKL;
			op=new ItemOption(TOC_DO_DI_CHUYEN_PC);
			op.setValue(1000);
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HOA_NGUYEN_DEACTIVE);
			op=new ItemOption(HOA_NGUYEN_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			op.setValue2(Util5L.random(name.valueMin[1], name.valueMax[1],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			op=new ItemOption(MAY_MAN_PC);
			op.setValue(getValueLucKyKyLan());
			it.allOptionItem.put(op.idNameOption, op);

			/*op=new ItemOption(DUOI_MA_DEACTIVE);
			op.setValue(8*60*60000);
			it.allOptionItem.put(op.idNameOption, op);

			op=new ItemOption(PC_XU_ROI_DEACTIVE);
			op.setValue(2000);
			it.allOptionItem.put(op.idNameOption, op);*/
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(KHIEN_NANG_LUONG_DEACTIVE);
			op=new ItemOption(KHIEN_NANG_LUONG_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			op.setValue2(Util5L.random(name.valueMin[1], name.valueMax[1],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(CHO_KHIEN_NANG_LUONG);
			op=new ItemOption(CHO_KHIEN_NANG_LUONG);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(CHO_HOA_NGUYEN);
			op=new ItemOption(CHO_HOA_NGUYEN);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			/*name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HOA_SAT_DEACTIVE);
			short idsthe=HOA_SAT_DEACTIVE;
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			/*idsthe=OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			idsthe=OPTION_KHANG_PC_DEACTIVE[Map.r.nextInt(OPTION_KHANG_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			createOptionRandomAtk(it, indexvl, isMax);
			for(int i=0;i<2;i++){
				createOptionRandomAtkPC(it, indexvl, isMax);
				createOptionRandomKhang(it, indexvl, isMax);
				if(Map.r.nextInt(100)<3)
					op=createOptionSpecial2(it,indexvl,isMax);
				else
					op=createOptionSpecial(it,indexvl,isMax);
			}
			for(int i=0;i<4;i++){
				createOptionRandomTiemNang(it, indexvl, isMax);
			}
			
		}else if(it.isThuyKyLan()){
			it.colorName=COLOR_GREEN;
			indexvl=INDEX_VALUE_TKL;
//			it.level=1/*9*/;
			lvup=9;
			op=new ItemOption(TOC_DO_DI_CHUYEN_PC);
			op.setValue(1000);
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HAN_BANG_DEACTIVE);
			op=new ItemOption(HAN_BANG_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			op.setValue2(Util5L.random(name.valueMin[1], name.valueMax[1],isMax));
			it.allOptionItem.put(op.idNameOption, op);

			op=new ItemOption(MAY_MAN_PC);
			op.setValue(getValueLucKyKyLan());
			it.allOptionItem.put(op.idNameOption, op);
			
			/*op=new ItemOption(DUOI_MA_DEACTIVE);
			op.setValue(8*60);
			it.allOptionItem.put(op.idNameOption, op);
			
			op=new ItemOption(PC_XU_ROI_DEACTIVE);
			op.setValue(2000);
			it.allOptionItem.put(op.idNameOption, op);*/
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(KHIEN_NANG_LUONG_DEACTIVE);
			op=new ItemOption(KHIEN_NANG_LUONG_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			op.setValue2(Util5L.random(name.valueMin[1], name.valueMax[1],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(CHO_KHIEN_NANG_LUONG);
			op=new ItemOption(CHO_KHIEN_NANG_LUONG);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(CHO_HAN_BANG);
			op=new ItemOption(CHO_HAN_BANG);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			/*name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(THUY_SAT_DEACTIVE);
			short idsthe=THUY_SAT_DEACTIVE;
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			/*idsthe=OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			idsthe=OPTION_KHANG_PC_DEACTIVE[Map.r.nextInt(OPTION_KHANG_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			createOptionRandomAtk(it, indexvl, isMax);
			for(int i=0;i<2;i++){
				createOptionRandomAtkPC(it, indexvl, isMax);
				createOptionRandomKhang(it, indexvl, isMax);
				if(Map.r.nextInt(100)<3)
					op=createOptionSpecial2(it,indexvl,isMax);
				else
					op=createOptionSpecial(it,indexvl,isMax);
			}
			for(int i=0;i<4;i++){
				createOptionRandomTiemNang(it, indexvl, isMax);
			}
			
		}else if(it.isTienHac()){
			it.colorName=COLOR_YELLOW;
			indexvl=INDEX_VALUE_TIEN_HAC;
//			it.level=1;
			op=new ItemOption(TOC_DO_DI_CHUYEN_PC);
			op.setValue(2000);
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(TY_LE_GAY_CHOANG_PC_DEACTIVE);
			op=new ItemOption(TY_LE_GAY_CHOANG_PC_DEACTIVE);
			op.setValue(name.valueMin[0]);
			op.setValue2(name.valueMin[1]);
			it.allOptionItem.put(op.idNameOption, op);
			
			/*name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(SAT_THUONG_VAT_LY_DEACTIVE);
			short idsthe=SAT_THUONG_VAT_LY_DEACTIVE;
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			/*idsthe=OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			idsthe=OPTION_KHANG_PC_DEACTIVE[Map.r.nextInt(OPTION_KHANG_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			createOptionRandomAtkPC(it, indexvl, isMax);
			createOptionRandomKhang(it, indexvl, isMax);
			if(Map.r.nextInt(100)<50)
				op=createOptionSpecial2(it,indexvl,isMax);
			else
				op=createOptionSpecial(it,indexvl,isMax);
			if(Map.r.nextInt(100)<3)
				createOptionRandomAtk(it, indexvl, isMax);
			
			for(int i=0;i<2;i++){
				createOptionRandomTiemNang(it, indexvl, isMax);
			}
		}else if(it.isHeoRung()){
			it.colorName=COLOR_OGRANGE;
			indexvl=INDEX_VALUE_HEO;
//			it.level=1/*6*/;
			lvup=6;
			op=new ItemOption(TOC_DO_DI_CHUYEN_PC);
			op.setValue(1000);
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(TY_LE_TRONG_THUONG_DEACTIVE);
			op=new ItemOption(TY_LE_TRONG_THUONG_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(TRONG_THUONG_DEACTIVE);
			op=new ItemOption(TRONG_THUONG_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			/*name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(THO_SAT_DEACTIVE);
			short idsthe=THO_SAT_DEACTIVE;
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl]));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			/*idsthe=OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			idsthe=OPTION_KHANG_PC_DEACTIVE[Map.r.nextInt(OPTION_KHANG_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			createOptionRandomAtkPC(it, indexvl, isMax);
			createOptionRandomKhang(it, indexvl, isMax);
			if(Map.r.nextInt(100)<10)
				op=createOptionSpecial2(it,indexvl,isMax);
			else
				op=createOptionSpecial(it,indexvl,isMax);
			if(Map.r.nextInt(100)<50)
				createOptionRandomAtk(it, indexvl, isMax);
			for(int i=0;i<3;i++){
				createOptionRandomTiemNang(it, indexvl, isMax);
			}
		}else if(it.isSoi()){
			it.colorName=COLOR_VIOLET;
			indexvl=INDEX_VALUE_SOI;
//			it.level=1/*3*/;
			lvup=3;
			op=new ItemOption(TOC_DO_DI_CHUYEN_PC);
			op.setValue(1000);
			it.allOptionItem.put(op.idNameOption, op);
			
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(HOANG_LOAN_DEACTIVE);
			op=new ItemOption(HOANG_LOAN_DEACTIVE);
			op.setValue(Util5L.random(name.valueMin[0], name.valueMax[0],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			/*name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(DOC_SAT_DEACTIVE);
			short idsthe=DOC_SAT_DEACTIVE;
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			/*idsthe=OPTION_SAT_THUONG_HE_PC_DEACTIVE[Map.r.nextInt(OPTION_SAT_THUONG_HE_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);
			
			idsthe=OPTION_KHANG_PC_DEACTIVE[Map.r.nextInt(OPTION_KHANG_PC_DEACTIVE.length)];
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idsthe);
			op=new ItemOption(idsthe);
			op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			it.allOptionItem.put(op.idNameOption, op);*/
			
			createOptionRandomAtkPC(it, indexvl, isMax);
			createOptionRandomKhang(it, indexvl, isMax);
			if(Map.r.nextInt(100)<30)
				op=createOptionSpecial2(it,indexvl,isMax);
			else
				op=createOptionSpecial(it,indexvl,isMax);
			if(Map.r.nextInt(100)<10)
			createOptionRandomAtk(it, indexvl, isMax);
			for(int i=0;i<2;i++){
				createOptionRandomTiemNang(it, indexvl, isMax);
			}
		}
		for(int i=0;i<OPTION_BASIC_DEACTIVE.length;i++){
			op=new ItemOption(OPTION_BASIC_DEACTIVE[i]);
			name=NameOptionItem.ALL_NAME_OPTION_ITEM.get(OPTION_BASIC_DEACTIVE[i]);
			if(OPTION_BASIC_DEACTIVE[i]==SAT_THUONG_CO_BAN_DEACTIVE){
				op.setValue(name.valueMin[indexvl]);
				op.setValue2(name.valueMax[indexvl]);
			}else{
				op.setValue(Util5L.random(name.valueMin[indexvl], name.valueMax[indexvl],isMax));
			}
			it.allOptionItem.put(op.idNameOption, op);
		}
		op=new ItemOption(TY_LE_NANG_CAP_THANH_CONG,0,0);
		it.allOptionItem.put(TY_LE_NANG_CAP_THANH_CONG, op);
		doUpgradeThu(it, true, lvup);
		/*for(int i=0;i<OPTION_KHANG_PC.length;i++){
			ItemOption op=new ItemOption(OPTION_KHANG_PC[i]);
			op.setValue(0);
			it.allOptionItem.put(op.idNameOption, op);
		}
		for(int i=0;i<OPTION_SAT_THUONG_HE_PC.length;i++){
			ItemOption op=new ItemOption(OPTION_SAT_THUONG_HE_PC[i]);
			op.setValue(0);
			it.allOptionItem.put(op.idNameOption, op);
		}
		for(int i=0;i<OPTION_SAT_THUONG_HE.length;i++){
			ItemOption op=new ItemOption(OPTION_SAT_THUONG_HE[i]);
			op.setValue(0);
			it.allOptionItem.put(op.idNameOption, op);
		}
		for(int i=0;i<OPTION_DAC_BIET.length;i++){
			ItemOption op=new ItemOption(OPTION_DAC_BIET[i]);
			op.setValue(0);
			it.allOptionItem.put(op.idNameOption, op);
		}*/
	}
}
