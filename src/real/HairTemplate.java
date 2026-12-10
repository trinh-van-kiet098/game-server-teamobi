package real;

import java.util.Vector;

import data.Item;
import data.ItemOption;
import data.ItemShop;
import data.NameOptionItem;
import data.OptionHair;

public class HairTemplate {
	public static short HEAD_ID[]={33,51,34,60,52};
	public static short HEAD_CHANGE_RANDOM[][]={
		{33,299,307,310},
		{51,301,308,311},
		{34,300,306,312},
		{60,303,305,309},
		{52,302,304,313},
	};
	public static short HEAD_BUY[][]={
		{315},
		{316},
		{317},
		{314},
		{318},
	};
	public Vector<OptionHair>op_free=new Vector<OptionHair>();
	public Vector<OptionHair>op_xu=new Vector<OptionHair>();
	public Vector<OptionHair>op_luong=new Vector<OptionHair>();
	public short idNpc=0;
	/*public static Vector<HairTemplate>ALL_HAIR_THIEU_LAM=new Vector<HairTemplate>();
	public static Vector<HairTemplate>ALL_HAIR_HOA_LONG=new Vector<HairTemplate>();
	public static Vector<HairTemplate>ALL_HAIR_THUY_LIEN=new Vector<HairTemplate>();
	public static Vector<HairTemplate>ALL_HAIR_VO_CUC_DAO=new Vector<HairTemplate>();
	public static Vector<HairTemplate>ALL_HAIR_MC_CHU_COC=new Vector<HairTemplate>();*/
	public static Vector<Item>ALL_HAIR_THIEU_LAM=new Vector<Item>();
	public static Vector<Item>ALL_HAIR_HOA_LONG=new Vector<Item>();
	public static Vector<Item>ALL_HAIR_THUY_LIEN=new Vector<Item>();
	public static Vector<Item>ALL_HAIR_VO_CUC_DAO=new Vector<Item>();
	public static Vector<Item>ALL_HAIR_MC_CHU_COC=new Vector<Item>();
	public HairTemplate() {
	}
	public void setInfoFree(String info){
		String data[]=Char.split(info, ",");
		OptionHair op=new OptionHair();
		for(int i=0;i<data.length;i++){
			String d[]=Char.split(data[i], ":");
			int vl=Integer.parseInt(d[1]);
			int vl2=0;
			if(d.length>2)
				vl2=Integer.parseInt(d[2]);
			ItemOption itop=new ItemOption(Integer.parseInt(d[0]),vl,vl2);
			op.op.add(itop);
		}
		op_free.add(op);
	}
	public void setInfoXu(String info){
		String data[]=Char.split(info, ">");
		for(int i=0;i<data.length;i++){
			String d[]=Char.split(data[i], "|");
			OptionHair op=new OptionHair();
			op.xu=Integer.parseInt(d[0]);
			String d1[]=Char.split(d[1], ",");
			for(int j=0;j<d1.length;j++){
				String d2[]=Char.split(d1[j], ":");
				int vl=Integer.parseInt(d2[1]);
				int vl2=0;
				if(d2.length>2)
					vl2=Integer.parseInt(d2[2]);
				ItemOption itop=new ItemOption(Integer.parseInt(d2[0]),vl,vl2);
				op.op.add(itop);
			}
			op_xu.add(op);
		}
	}
	public void setInfoLuong(String info){
		String data[]=Char.split(info, ">");
		for(int i=0;i<data.length;i++){
			String d[]=Char.split(data[i], "|");
			OptionHair op=new OptionHair();
			op.luong=Integer.parseInt(d[0]);
			String d1[]=Char.split(d[1], ",");
			for(int j=0;j<d1.length;j++){
				String d2[]=Char.split(d1[j], ":");
				int vl=Integer.parseInt(d2[1]);
				int vl2=0;
				if(d2.length>2)
					vl2=Integer.parseInt(d2[2]);
				ItemOption itop=new ItemOption(Integer.parseInt(d2[0]),vl,vl2);
				op.op.add(itop);
			}
			op_xu.add(op);
		}
	}
}
