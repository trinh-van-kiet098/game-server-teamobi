package real.cmd;

import data.NameOptionItem;
import real.Char;

public class OptionSkill {
	public short id=0;
	int valueme[]=null,valueFriend_or_time[]=null;// neu la skill tan cong thi la gia tri min va max cua dam cong them
	public OptionSkill() {
	}
	public void setInfo(String info){
		if(info==null||info.equals(""))return;
		String data[]=Char.split(info, ",");
		valueme=new int[data.length];
		for(int i=0;i<data.length;i++){
			if(info.indexOf("-")>0&&!info.startsWith("-")){
				if(valueFriend_or_time==null)
					valueFriend_or_time=new int[data.length];
				String data1[]=Char.split(data[i], "-");
				valueme[i]=Integer.parseInt(data1[0]);
				valueFriend_or_time[i]=Integer.parseInt(data1[1]);
				if(NameOptionItem.isPerCent(id)||NameOptionItem.isPerCentAndSecond(id)){
					valueme[i]*=Char.PC_UP;
					if(NameOptionItem.isPerCent(id)){
						valueFriend_or_time[i]*=Char.PC_UP;
					}
				}
			}else{
				valueme[i]=Short.parseShort(data[i]);
				if(NameOptionItem.isPerCent(id))
					valueme[i]*=Char.PC_UP;
			}
		}
			
	}
	public int getValue(int lv){
		if(lv-1<0)
			return 0;
		return valueme[lv-1];
	}
	public int getValue2(int lv){
		if(valueFriend_or_time!=null)
			return valueFriend_or_time[lv-1];
		return 0;
	}
	public int[][]getValue(){
		if(valueFriend_or_time!=null)
			return new int[][]{valueme,valueFriend_or_time};
		return new int[][]{valueme};
	}
	public boolean isOptionSatThuongHe(){
		return id == NameOptionItem.HOA_SAT || id == NameOptionItem.THUY_SAT || id == NameOptionItem.THO_SAT || id == NameOptionItem.SAT_THUONG_VAT_LY || id == NameOptionItem.DOC_SAT; 
	}
	public void upTo15(){
		int vl[]=new int[valueme.length+5];
		int vlF[]=new int[valueme.length+5];
		
		for(int i=0;i<valueme.length;i++){
			vl[i]=valueme[i];
			if(valueFriend_or_time!=null){
				vlF[i]=valueFriend_or_time[i];
			}
		}
		int a=valueme[valueme.length-1];
		int b=0;
		if(valueFriend_or_time!=null)
			b=valueFriend_or_time[valueFriend_or_time.length-1];
		int c=valueme.length;
		for(int i=valueme.length;i<vl.length;i++){
			if(id==NameOptionItem.Bi_danh_5X||id==NameOptionItem.Danh_5X){
				vl[i]=a-(a*((i-c+1)*10)/100);// cao hon muc len-1 n%
				if(vl[i]<2)
					vl[i]=2;
			}else
				vl[i]=a+(a*((i-c+1)*10)/100);// cao hon muc len-1 n%
			if(valueFriend_or_time!=null){
				if(id==NameOptionItem.Bi_danh_5X||id==NameOptionItem.Danh_5X){
					vlF[i]=b-(b*((i-c+1)*10)/100);
					if(vlF[i]<2)
						vlF[i]=2;
				}else
					vlF[i]=b+(b*((i-c+1)*10)/100);
			}
		}
		valueme=vl;
		if(valueFriend_or_time!=null)
			valueFriend_or_time=vlF;
		 if(id == NameOptionItem.GIAM_SAT_THUONG_PC){
			 if(valueme[0]>9500/*8500*/){
				 valueme[0]=9500/*8500*/;
			 }
		 }
		// gia tri sau =10% giá trị trc đó
//		System.out.println("TONG SO GIA TRI: "+valueme.length);
	}
}
