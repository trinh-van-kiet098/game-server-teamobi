package data;

import real.Actor;
import real.Char;


public class ItemOption {
	public static final byte COLOR_WHITE = 0;
	public static final byte COLOR_BLUE = 1;
	public static final byte COLOR_YELLOW = 2;
	public static final byte COLOR_VIOLET = 3;
	public static final byte COLOR_ORANGE = 4;
	public static final byte COLOR_GREEN = 5;
	
	public static final byte LEVEL_HOAT_DONG = 55;
	
	public byte idColor = 0;
	short idNameOption=0;
	int value=0;// gia tri thu nhat
	int value2=0;// gia tri thu 2
	int value3=0;
	public ItemOption() {
	}
	/**
	 * 
	 * @param idName
	 * @param value: gia tri chinh
	 * @param value2: gia tri danh cho cac option co 2 chi so
	 */
	public ItemOption(int idName,int value,int value2){
		idNameOption=(short)idName;
		this.value=value;
		this.value2=value2;
	}
	public ItemOption(int idName){
		idNameOption=(short)idName;
	}
	public String getNameOption(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).name;
	}
	public short getIDname()
	{
		return idNameOption;
	}
	public byte getIdNhom(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).idGroup;
	}
	public boolean isPercent(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).typeOption==1;
	}
	public boolean isPercentSecond(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).typeOption==3;
	}
	public boolean isOptionUpgrade(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).typeOption==6;
	}
	public boolean isOptionDanh(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.TANG_SAT_THUONG_5HIT || 
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.TANG_CRIT_5H ||
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.XUYEN_GIAP_5H;
	}
	public boolean isOptionBiDanh(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.PHAN_DAME_5H || 
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.NE_5H;
	}
	public boolean isOptionHetHan(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.CAM_DS || 
			 NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.DUOI_MA ||
			 NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.GIET_HOI_MAU ||
			 NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id == NameOptionItem.GIAM_REGEN_BOSS;
	}
	public void addValue(int value){
		this.value+=value;
	}
	public void addValue2(int value){
		this.value2+=value;
	}
	public void setValue(int value){
		this.value=value;
	}
	public void setValue2(int value){
		this.value2=value;
	}
	public void setValue3(int value){
		this.value3=value;
	}
	public int getValue(){
		return value;
	}
	public int getValue2(){
		return value2;
	}
	public int getValue3(){
		return value3;
	}
	public int getRealValue(Item it){
  		return value + getValuePlus(it.getPlus(),it.isPhiPhong(), it.colorName, it.getLevel(), it.isPetAttack(),it,value);
	}
	public int getRealvalue2(Item it){
		return value2 + getValuePlus(it.getPlus(),it.isPhiPhong(), it.colorName, it.getLevel(), it.isPetAttack(),it,value2);
	}
	static int HE_SO_COLOR_PLUS_ITEM[]={0,5,10,20,40};
	static int HE_SO_PLUS_PP_BY_COLOR[] = {0,300,600,1500,3000};
	static int HE_SO_PLUS_PP_BY_PROPERTY[] = {0,200,400,1000,2000};
	public static byte plusold=0;
	public int getPcCuongHoaPet(int plus){
		try{
			if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valueCuongHoaPet[0]==0)
				return 0;
			if(plus+1>=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valueCuongHoaPet.length){
				int vl = NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valueCuongHoaPet[NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valueCuongHoaPet.length-1];
				return vl;
			}
			int vl = NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valueCuongHoaPet[plus+1];
			return vl;
		}catch(Exception e){
		}
		return 0;
	}
	public int getValuePlusOld(int plus,boolean isPhiPhong,int color,int lvitem,boolean isPet,Actor it,int value){ // type 1 - phi phong
		try {
			if(!isPhiPhong){
				if(it.isPhapBao()){// tinh theo % roi
					if(lvitem+1>=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB.length){		
						int vl=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB.length-1];
						if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[0] == 1){
							vl = value/*getValue()*/*vl/Char.PC_DIV;
						}
						return vl;
					}
					int vl=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[lvitem+1];
					if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[0] == 1){
						vl = value/*getValue()*/*vl/Char.PC_DIV;
					}					
					return vl;
				}else{
					if(!isPet){
						int[] valuePlus=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlus;
						if(plus+1>=valuePlus.length){
							int vl=valuePlus[valuePlus.length-1];
							if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).heSoMauPlus>0){
								int heso=HE_SO_COLOR_PLUS_ITEM[color]+(color>0?lvitem/5:0);
								if(color<HE_SO_COLOR_PLUS_ITEM.length&&color>=0){
									vl+=(vl*heso/100);
								}
							}else{
								if(idNameOption!=NameOptionItem.TANG_SAT_THUONG_5HIT&&idNameOption!=NameOptionItem.TANG_CRIT_5H&&idNameOption!=NameOptionItem.PHAN_DAME_5H&&idNameOption!=NameOptionItem.XUYEN_GIAP_5H&&idNameOption!=NameOptionItem.NE_5H){
									int heso=(color>0?lvitem/5:0);
									vl+=(vl*heso/100);
								}
							}
							return vl;
						}
						int vl=valuePlus[plus+1];
						if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).heSoMauPlus>0){
							int heso=HE_SO_COLOR_PLUS_ITEM[color]+(color>0?lvitem/5:0);
							if(color<HE_SO_COLOR_PLUS_ITEM.length&&color>=0){
								vl+=(vl*heso/100);
							}
						}else{
							if(idNameOption!=NameOptionItem.TANG_SAT_THUONG_5HIT&&idNameOption!=NameOptionItem.TANG_CRIT_5H&&idNameOption!=NameOptionItem.PHAN_DAME_5H&&idNameOption!=NameOptionItem.XUYEN_GIAP_5H&&idNameOption!=NameOptionItem.NE_5H){
								int heso=(color>0?lvitem/5:0);
								vl+=(vl*heso/100);
							}
						}
						return vl;
						
					}else{
						int vl = 0;
						int pcup = 50;
						if(color == Item.COLOR_BLUE)
							pcup = 100;
						else if(color == Item.COLOR_YELLOW)
							pcup = 150;
						else if(color == Item.COLOR_VIOLET)
							pcup = 350;
						else if(color == Item.COLOR_ORANGE)
							pcup = 500;
						if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).isOptionPlusPet){
							vl = value*lvitem*pcup/Char.PC_DIV;
						}
						if(getPcCuongHoaPet(plus)>0){
							int val = vl+(vl+value)*getPcCuongHoaPet(plus)/Char.PC_DIV;
							return val;
						}
						return vl;
					}
				}
			}else{
				if(it.isPhiPhongWC())
					return 0;
				if(plus+1>=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP.length){
					int vl = NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP[NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP.length-1];
					if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP[0] == 0)
						return vl;
					int pcup = 0;
					pcup += HE_SO_PLUS_PP_BY_COLOR[color];
					pcup += HE_SO_PLUS_PP_BY_PROPERTY[it.getPhamChatPhiPhong()];
					vl += (vl*pcup/Char.PC_DIV);
					return vl;
				}
				int vl = NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP[plus+1];
				if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP[0] == 0)
					return vl;
				int pcup = 0;
				pcup += HE_SO_PLUS_PP_BY_COLOR[color];
				pcup += HE_SO_PLUS_PP_BY_PROPERTY[it.getPhamChatPhiPhong()];
				vl += (vl*pcup/Char.PC_DIV);
				return vl;
//				return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP[plus+1];	
			}
		} catch (Exception e) {
//			e.printStackTrace();
//			System.out.println(plus+" ID NAME: "+idNameOption);
		}
		return 0;
	}
	public int getValuePlus(int plus,boolean isPhiPhong,int color,int lvitem,boolean isPet,Actor it,int value){ // type 1 - phi phong 
		try {
			if(plusold==1||idNameOption==NameOptionItem.TANG_SAT_THUONG_5HIT||idNameOption==NameOptionItem.TANG_CRIT_5H||idNameOption==NameOptionItem.PHAN_DAME_5H||idNameOption==NameOptionItem.XUYEN_GIAP_5H||idNameOption==NameOptionItem.NE_5H){
				return getValuePlusOld(plus, isPhiPhong, color, lvitem, isPet, it, value);
			}
			if(!isPhiPhong){
				if(it.isPhapBao()){// tinh theo % roi
					if(lvitem+1>=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB.length){		
						long vl=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB.length-1];
						if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[0] == 1){
							vl = value/*getValue()*/*vl/Char.PC_DIV;
						}
						return (int)vl;
					}
					long vl=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[lvitem+1];
					if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPB[0] == 1){
						vl = value/*getValue()*/*vl/Char.PC_DIV;
					}					
					return (int)vl;
				}else{
					if(!isPet){
						int[] valuePlus=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).getValuePlus();
						if(plus+1>=valuePlus.length){
							long vl=valuePlus[valuePlus.length-1];
							if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).heSoMauPlus>0){
								int heso=0;//HE_SO_COLOR_PLUS_ITEM[color]+(color>0?lvitem/5:0);
								if(color<HE_SO_COLOR_PLUS_ITEM.length&&color>=0){
									vl+=(vl*heso/100);
								}
							}else{
								if(idNameOption!=NameOptionItem.TANG_SAT_THUONG_5HIT&&idNameOption!=NameOptionItem.TANG_CRIT_5H&&idNameOption!=NameOptionItem.PHAN_DAME_5H&&idNameOption!=NameOptionItem.XUYEN_GIAP_5H&&idNameOption!=NameOptionItem.NE_5H){
									int heso=0;//(color>0?lvitem/5:0);
									vl+=(vl*heso/100);
								}
							}
//							if(vl>0&&idNameOption==1)
//								System.out.println(idNameOption+" "+value+" > "+vl);
							return (int)(vl*value/Char.PC_DIV);
						}
						long vl=valuePlus[plus+1];
						if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).heSoMauPlus>0){
							int heso=0;//HE_SO_COLOR_PLUS_ITEM[color]+(color>0?lvitem/5:0);
							if(color<HE_SO_COLOR_PLUS_ITEM.length&&color>=0){
								vl+=(vl*heso/100);
							}
						}else{
							if(idNameOption!=NameOptionItem.TANG_SAT_THUONG_5HIT&&idNameOption!=NameOptionItem.TANG_CRIT_5H&&idNameOption!=NameOptionItem.PHAN_DAME_5H&&idNameOption!=NameOptionItem.XUYEN_GIAP_5H&&idNameOption!=NameOptionItem.NE_5H){
								int heso=0;//(color>0?lvitem/5:0);
								vl+=(vl*heso/100);
							}
						}
//						if(vl>0&&idNameOption==1)
//							System.out.println(idNameOption+" "+value+" > "+vl);
						return (int)(vl*value/Char.PC_DIV);
						
					}else{
						long vl = 0;
						int pcup = 50;
						if(color == Item.COLOR_BLUE)
							pcup = 100;
						else if(color == Item.COLOR_YELLOW)
							pcup = 150;
						else if(color == Item.COLOR_VIOLET)
							pcup = 350;
						else if(color == Item.COLOR_ORANGE)
							pcup = 500;
						if(NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).isOptionPlusPet){
							vl = value*lvitem*pcup/Char.PC_DIV;
						}
						if(getPcCuongHoaPet(plus)>0){
							long val = vl+(vl+value)*getPcCuongHoaPet(plus)/Char.PC_DIV;
							return (int)val;
						}
						return (int)vl;
					}
				}
			}else{
				if(it.isPhiPhongWC())
					return 0;
				int[] valuePlusPP=NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).getValuePlusPP();
				if(plus+1>=valuePlusPP.length){
					long vl =valuePlusPP[valuePlusPP.length-1];
					if(valuePlusPP[0] == 0)
						return (int)vl;
//					if(idNameOption==0)
//					System.out.println("phi phong "+value+" >> "+vl);
					int pcup = 0;
					pcup += 0;//HE_SO_PLUS_PP_BY_COLOR[color];
					pcup += HE_SO_PLUS_PP_BY_PROPERTY[it.getPhamChatPhiPhong()];
					value+=value*HE_SO_PLUS_PP_BY_PROPERTY[it.getPhamChatPhiPhong()]/Char.PC_DIV;
//					vl += (vl*pcup/Char.PC_DIV);
					return (int)(vl*value/Char.PC_DIV);
				}
				long vl = valuePlusPP[plus+1];
				if(valuePlusPP[0] == 0)
					return (int)vl;
//				if(idNameOption==0)
//					System.out.println("phi phong "+value+" >> "+vl);
				int pcup = 0;
				value+=value*HE_SO_PLUS_PP_BY_PROPERTY[it.getPhamChatPhiPhong()]/Char.PC_DIV;
//				pcup += HE_SO_PLUS_PP_BY_COLOR[color];
//				pcup += HE_SO_PLUS_PP_BY_PROPERTY[it.getPhamChatPhiPhong()];
//				vl += (vl*pcup/Char.PC_DIV);
				return (int)(vl*value/Char.PC_DIV);
//				return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).valuePlusPP[plus+1];	
			}
		} catch (Exception e) {
//			e.printStackTrace();
//			System.out.println(plus+" ID NAME: "+idNameOption);
		}
		return 0;
	}
	public int getTypeNameOption(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).typeOption;
	}
	public int getIdColor(){
		
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).idColor;
	}
	public String getStringValue(){
		return value+"";
	}
	public boolean isOptionDameHe(){
		return NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id==NameOptionItem.HOA_SAT_PC ||
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id==NameOptionItem.THUY_SAT_PC ||
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id==NameOptionItem.THO_SAT_PC ||
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id==NameOptionItem.DOC_SAT_PC ||
				NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption).id==NameOptionItem.SAT_THUONG_VAT_LY_PC;
	}
	public boolean isOptionMacDinhPP(){
		return idNameOption == NameOptionItem.SINH_LUC || idNameOption == NameOptionItem.NOI_LUC || idNameOption == NameOptionItem.BAO_KICH
				|| idNameOption == NameOptionItem.TANG_ST_CO_BAN_PC || idNameOption == NameOptionItem.GIAM_ST_BY_HP_LOST_UNAVAILABLE 
				|| idNameOption == NameOptionItem.HOANG_LOAN_UNAVAILABLE || idNameOption == NameOptionItem.BOC_PHA_UNAVAILABLE || idNameOption == NameOptionItem.TROI_UNAVAILABLE
				|| idNameOption == NameOptionItem.BO_QUA_NE_TRANH_UNAVAILABLE || idNameOption == NameOptionItem.KHANG_1_DON_DANH_UNAVAILABLE || idNameOption == NameOptionItem.TANG_DI_CHUYEN_KHI_ATTACK_UNAVAILABLE
				|| idNameOption == NameOptionItem.TANG_HINH_MAU_UNDER_50_UNAVAILABLE  || idNameOption == NameOptionItem.GIAM_ST_BY_HP_LOST
				|| idNameOption == NameOptionItem.HOANG_LOAN || idNameOption == NameOptionItem.BOC_PHA || idNameOption == NameOptionItem.TROI
				|| idNameOption == NameOptionItem.BO_QUA_NE_TRANH || idNameOption == NameOptionItem.KHANG_1_DON_DANH || idNameOption == NameOptionItem.TANG_DI_CHUYEN_KHI_ATTACK
				|| idNameOption == NameOptionItem.TANG_HINH_MAU_UNDER_50 || idNameOption == NameOptionItem.TIME_TO_UPGRADE || idNameOption == NameOptionItem.SO_LAN_MO_KHOA;
				
	}
	
	public int[] getValueByLevelHoatDong(Actor it,int LEVEL_HOAT_DONG){
		int vl[] = new int[2];
		if(it.level > LEVEL_HOAT_DONG && !it.isPhiPhong() && !it.isItemAn()){
			int indexCheck=LEVEL_HOAT_DONG/10-1;
			NameOptionItem name = NameOptionItem.ALL_NAME_OPTION_ITEM.get(idNameOption);
			vl[0] = name.genValue(false, true, LEVEL_HOAT_DONG,it.getColorItem());
			if (NameOptionItem.isOptionMinMax(name.id)) {
				int value = vl[0];
				vl[0] = value - value * 10 / 100;
				if (vl[0] <= 0)
					vl[0] = 1;
				vl[1] = value + value * 10 / 100;
				if (vl[1] <= 0)
					vl[0] = 1;
				if(indexCheck>0){
					if(vl[0]<name.valueMin[indexCheck]){
						vl[0]=name.valueMin[indexCheck];
					}
					if(vl[1]<name.valueMax[indexCheck]){
						vl[1]=name.valueMax[indexCheck];
					}
				}
			}
			if (NameOptionItem.isOptionSameType(name.id)) {
				vl[0] = name.valueMin[indexCheck];
				vl[1] = name.valueMax[indexCheck];
			}
			if(!NameOptionItem.isTime(name.id)){
				vl[0] += (vl[1] * (Item.HE_SO_MAU[it.getColorItem()] * Char.PC_UP) / Char.PC_DIV);
				vl[1] += (vl[1] * (Item.HE_SO_MAU[it.getColorItem()] * Char.PC_UP) / Char.PC_DIV);
			}else{
				vl[0]*=1000;
				vl[1]*=1000;
			}
		}
		return vl;
	}
}
