package real.cmd;

import io.CMD_SERVER;
import io.Message;

import java.util.Hashtable;
import java.util.Vector;

import javax.swing.text.html.Option;

import data.NameOptionItem;

import real.Char;
import real.Map;
import util.Util5L;

public class SkillTemplate {
	public static byte TYPE_ATTACK=0;
	public static byte TYPE_BUFF=1;
	public static byte TYPE_PASSIVE=2;
	public static Vector<SkillTemplate>SKILL_KIM=new Vector<SkillTemplate>();
	public static Vector<SkillTemplate>SKILL_KIM_PASSIVE=new Vector<SkillTemplate>();
	
	public static Vector<SkillTemplate>SKILL_MOC=new Vector<SkillTemplate>();
	public static Vector<SkillTemplate>SKILL_MOC_PASSIVE=new Vector<SkillTemplate>();
	
	public static Vector<SkillTemplate>SKILL_THUY=new Vector<SkillTemplate>();
	public static Vector<SkillTemplate>SKILL_THUY_PASSIVE=new Vector<SkillTemplate>();
	
	public static Vector<SkillTemplate>SKILL_HOA=new Vector<SkillTemplate>();
	public static Vector<SkillTemplate>SKILL_HOA_PASSIVE=new Vector<SkillTemplate>();
	
	public static Vector<SkillTemplate>SKILL_THO=new Vector<SkillTemplate>();
	public static Vector<SkillTemplate>SKILL_THO_PASSIVE=new Vector<SkillTemplate>();
	
	public static Vector<SkillTemplate>SKILL_CLAN = new Vector<SkillTemplate>();
	
	public Vector<OptionSkill>option=new Vector<OptionSkill>();
	public Hashtable<Short,OptionSkill>hOption=new Hashtable<Short, OptionSkill>();
	public String name="";
	public int timeLive[]=null;// thoi gian ton tai cua skill buff
	public short mp[]=null,range=0;
	public byte ntarget[]=null;
	public byte lvRequire[]=null;
	public byte type=0,nloop=1;// 0-atk, 1-buff,2-passive
	public short idLastEff=0,idArrow=-1,idIcon=0;
	public int coolDown[]=null;
	public short idEffStartSkill=-1,idHeadMagic=-1,idTailMagic=-1,idEffBuff=-1;
	public short idSkillCode=-1;
	public byte id=0,idclass=0,lvskill=1;
	public String idArrowTool="-1",decript="";
	public SkillTemplate() {
	}
	public void setTarget(String info){
		String data[]=Char.split(info, ",");
		ntarget=new byte[data.length];
		for(int i=0;i<ntarget.length;i++){
			ntarget[i]=(byte)(Byte.parseByte(data[i])+(id>0?2:0));
		}
	}
	public void setCooldown(String info){
		String data[]=Char.split(info, ",");
		coolDown=new int[lvRequire.length];// max level 15
		try {
			for(int i=0;i<data.length;i++){
				coolDown[i]=Integer.parseInt(data[i]);
				/*if(idclass==3||isSkillAttack())
					coolDown[i]-=coolDown[i]/4;
				else if(isSkillBuff()&&idclass!=3){
					coolDown[i]-=coolDown[i]/8;
				}
				*/
				if(isSkillAttack()){
					if(i>0){
						coolDown[i]=coolDown[0];
					}
				}
				if(coolDown[i]<1000)
					coolDown[i]=1000;
			}
		} catch (Exception e) {
		}
	}
	public int getLevelRequire(int level){
		return lvRequire[level];
	}
	public void setLevel(String lv){
		String data[]=Char.split(lv, ",");
		lvRequire=new byte[data.length];
		for(int i=0;i<data.length;i++){
			lvRequire[i]=Byte.parseByte(data[i]);
		}
	}
	public void setMP(String mp){
		String data[]=Char.split(mp, ",");
		this.mp=new short[data.length];
		for(int i=0;i<data.length;i++){
			if(id==0)
				this.mp[i]=5;
			else{
				this.mp[i]=(short)(Short.parseShort(data[i])/2);
			}
		}
	}
	public void setTimeLive(String time){// thoi gian tinh theo s
		this.timeLive=new int[lvRequire.length];
		if(time==null||time.equals(""))
			return;
		String data[]=Char.split(time, ",");
		for(int i=0;i<data.length;i++){
			this.timeLive[i]=Integer.parseInt(data[i]);
		}
	}
	public void setIdArrowTool(String id){
		idArrowTool=id;
//		String data[]=Char.split(id, ",");
//		this.idArrowTool=new short[data.length];
//		for(int i=0;i<data.length;i++){
//			this.idArrowTool[i]=Short.parseShort(data[i]);
//		}
	}
	public void addOption(int id,String value){
		if(value==null||value.equals(""))
			return;
//		System.out.println(name+" >> "+value);
		OptionSkill op=new OptionSkill();
		op.id=(short)id;
		op.setInfo(value);
		option.add(op);
		hOption.put(op.id, op);
	}
	public static Message createMSgSkillMonsterInfo() {
		return null;
	}
	public static void addSkillTemplate(SkillTemplate skill,int idClass){
		if(idClass==0){
			SKILL_KIM.add(skill);
			if(skill.type==TYPE_PASSIVE){
				SKILL_KIM_PASSIVE.add(skill);
			}
		}else if(idClass==1){
			SKILL_HOA.add(skill);
			if(skill.type==TYPE_PASSIVE){
				SKILL_HOA_PASSIVE.add(skill);
			}
		}else if(idClass==2){
			SKILL_THUY.add(skill);
			if(skill.type==TYPE_PASSIVE){
				SKILL_THUY_PASSIVE.add(skill);
			}
		}else if(idClass==3){
			SKILL_THO.add(skill);
			if(skill.type==TYPE_PASSIVE){
				SKILL_THO_PASSIVE.add(skill);
			}
		}else if(idClass==4){
			SKILL_MOC.add(skill);
			if(skill.type==TYPE_PASSIVE){
				SKILL_MOC_PASSIVE.add(skill);
			}
		}else if(idClass == 5){
			SKILL_CLAN.add(skill);
		}
	}
	public boolean isSkillPassive(){
		return type==TYPE_PASSIVE;
	}
	public boolean isSkillSubHit(){
		return id == 6;
	}
	public int getPcPhanDon(int lv){
		OptionSkill op=hOption.get(NameOptionItem.PHAN_DON);
		if(op!=null)
			return op.getValue()[0][lv-1];
		return 0;
	}
	/**
	 * lay ra dam skill khi tan cong
	 * @param idClass
	 * @param lv
	 * @return
	 */
	public int getDame(int idClass,int lv){
		short idOption=-1;
		lv-=1;
		if(lv<0)
			return 0;
		if(idClass==0){
			idOption=NameOptionItem.SAT_THUONG_VAT_LY;
		}else if(idClass==1){
			idOption=NameOptionItem.HOA_SAT;
		}else if(idClass==2){
			idOption=NameOptionItem.THUY_SAT;
		}else if(idClass==3){
			idOption=NameOptionItem.THO_SAT;
		}else if(idClass==4){
			idOption=NameOptionItem.DOC_SAT;
		}
		if(idOption>-1){
			for(int i=0;i<option.size();i++){
				OptionSkill op=option.get(i);
				if(op.id==idOption){
					int vl[][]=op.getValue();
					return Char.getValueRandomMinMax(vl[0][lv],vl[1][lv]);
				}
			}
		}
		return 0;
	}
	public int getPCDamTrungDoc(int idclass,int lv){
		int dam=0;
		if(idclass==4){
			OptionSkill op=hOption.get(NameOptionItem.MOC_SAT_BI_TRUNG_DOC);
			if(op!=null){
				return op.getValue(lv);
				/*dam=getDame(idclass,lv);
				dam=dam*op.getValue(lv)/Char.PC;*/
			}
		}
		return dam;
	}
	public static SkillTemplate getSkill(int id,int idClass){
		if(idClass==0){
			if(id<SKILL_KIM.size())
			return SKILL_KIM.get(id);
		}
		if(idClass==1){
			if(id<SKILL_HOA.size())
			return SKILL_HOA.get(id);
		}
		if(idClass==2){
			if(id<SKILL_THUY.size())
			return SKILL_THUY.get(id);
		}
		if(idClass==3){
			if(id<SKILL_THO.size())
			return SKILL_THO.get(id);
		}
		if(id<SKILL_MOC.size())
		return SKILL_MOC.get(id);
		return null;
	}
	public static Vector<SkillTemplate> getSkillClass(int idClass){
		if(idClass==0)
			return SKILL_KIM;
		if(idClass==1)
			return SKILL_HOA;
		if(idClass==2)
			return SKILL_THUY;
		if(idClass==3)
			return SKILL_THO;
		return SKILL_MOC;
	}
	public static Vector<SkillTemplate>getSkillClan(){
		return SKILL_CLAN; 
	}
	public static SkillTemplate getSkillClan(int id){
		return SKILL_CLAN.get(id);
	}
	static int TIME_COOL_DOWN_8X[][]={
		/*{500,1000,1200,1500,2000,3000,4000,5500,6500,8000,10000},
		{500,1000,1200,1500,2000,3000,4000,5500,6500,8000,10000},
		{10000,10000,10000,10000,10000,10000,10000,10000,10000,10000,10000},
		{500,1000,1200,1500,2000,3000,4000,5500,6500,8000,10000},
		{500,1000,1200,1500,2000,3000,4000,5500,6500,8000,10000},*/
		{120000,120000,115000,110000,105000,100000,90000,80000,65000,50000,30000,30000,30000,30000,30000,30000,30000,30000},
		{120000,120000,115000,110000,105000,100000,90000,80000,65000,50000,30000,30000,30000,30000,30000,30000,30000,30000},
		{120000,120000,115000,110000,105000,100000,90000,80000,65000,50000,30000,30000,30000,30000,30000,30000,30000,30000},
		{120000,120000,115000,110000,105000,100000,90000,80000,65000,50000,30000,30000,30000,30000,30000,30000,30000,30000},
		{120000,120000,115000,110000,105000,100000,90000,80000,65000,50000,30000,30000,30000,30000,30000,30000,30000,30000},
	};
	static int DAM_EFF_8X_TLV[]={
		3000,3000,3200,3400,3800,4200,4600,5000,5800,6800,8000
	};
	public int getTimeCoolDownLv8x(int lv,int classid){
		if(lv<0)
			lv=0;
		if(lvskill==8)
		return TIME_COOL_DOWN_8X[classid][lv];
		return 3200000;
	}
	public String getDecription(Char p,SkillTemplate skill){
		if(skill.lvskill==8){
			int lv=p.getLevelSkill(skill.id);
			if(lv<0)
				lv=0;
			if(p.classID==Char.HE_KIM){
				return decript.replace("#", Util5L.getDotPercent(TIME_COOL_DOWN_8X[p.classID][lv]/10)+"");
			}else if(p.classID==Char.HE_HOA){
				return decript.replace("#",  Util5L.getDotPercent(TIME_COOL_DOWN_8X[p.classID][lv]/10)+"");
			}else if(p.classID==Char.HE_THUY){
				return decript.replace("#",  Util5L.getDotPercent(TIME_COOL_DOWN_8X[p.classID][lv]/10)+"");
//				return decript.replace("#", Util5L.getDotPercent(DAM_EFF_8X_TLV[skill.id])+"");
			}else if(p.classID==Char.HE_THO){
				//System.err.println("dasdasd "+p.classID+" >> "+p.skill[skill.id]+" >> "+TIME_COOL_DOWN_8X[p.classID][skill.id]+" >> "+TIME_COOL_DOWN_8X[p.classID].length+" >> "+TIME_COOL_DOWN_8X[p.classID][10]);
				return decript.replace("#", Util5L.getDotPercent(TIME_COOL_DOWN_8X[p.classID][lv]/10)+"");
			}else if(p.classID==Char.HE_MOC){
				return decript.replace("#", Util5L.getDotPercent(TIME_COOL_DOWN_8X[p.classID][lv]/10)+"");
			}
		}
		return decript;
	}
	public static void sendSkillTemplate(Char p){
		try {
//			System.out.println("GUI THONG TIN SKILL "+SKILL_HOA.size());
			Message msg=new Message(CMD_SERVER.SKILL_INFO);
			// gui thong tin skill cua cac class khac
			msg.dos.writeByte(5);// 5 class
			msg.dos.writeByte(SKILL_KIM.size());
			for(int i=0;i<SKILL_KIM.size();i++){
				SkillTemplate skill=SKILL_KIM.get(i);
				msg.dos.writeShort(skill.idSkillCode);// idskill lam bang code
				msg.dos.writeShort(skill.idLastEff);// idskill lam bang code
				msg.dos.writeShort(skill.idArrow);// idskill lam bang code
				msg.dos.writeShort(skill.idTailMagic);// idskill lam bang code
				msg.dos.writeShort(skill.idEffStartSkill);// idskill lam bang code
				msg.dos.writeUTF(skill.idArrowTool);// idskill lam bang code
				
			}
			msg.dos.writeByte(SKILL_HOA.size());
			for(int i=0;i<SKILL_HOA.size();i++){
				SkillTemplate skill=SKILL_HOA.get(i);
				msg.dos.writeShort(skill.idSkillCode);// idskill lam bang code
				msg.dos.writeShort(skill.idLastEff);// idskill lam bang code
				msg.dos.writeShort(skill.idArrow);// idskill lam bang code
				msg.dos.writeShort(skill.idTailMagic);// idskill lam bang code
				msg.dos.writeShort(skill.idEffStartSkill);// idskill lam bang code
				msg.dos.writeUTF(skill.idArrowTool);// idskill lam bang code
				
			}
			msg.dos.writeByte(SKILL_THUY.size());
			for(int i=0;i<SKILL_THUY.size();i++){
				SkillTemplate skill=SKILL_THUY.get(i);
				msg.dos.writeShort(skill.idSkillCode);// idskill lam bang code
				msg.dos.writeShort(skill.idLastEff);// ideff ket thuc
				msg.dos.writeShort(skill.idArrow);// idarrow ve hinh
				msg.dos.writeShort(skill.idTailMagic);// id duoi magic
				msg.dos.writeShort(skill.idEffStartSkill);// id start skill
				msg.dos.writeUTF(skill.idArrowTool);// list id arrow tool
				
			}
			msg.dos.writeByte(SKILL_THO.size());
			for(int i=0;i<SKILL_THO.size();i++){
				SkillTemplate skill=SKILL_THO.get(i);
				msg.dos.writeShort(skill.idSkillCode);// idskill lam bang code
				msg.dos.writeShort(skill.idLastEff);// idskill lam bang code
				msg.dos.writeShort(skill.idArrow);// idskill lam bang code
				msg.dos.writeShort(skill.idTailMagic);// idskill lam bang code
				msg.dos.writeShort(skill.idEffStartSkill);// idskill lam bang code
				msg.dos.writeUTF(skill.idArrowTool);// idskill lam bang code
				
			}
			msg.dos.writeByte(SKILL_MOC.size());
			for(int i=0;i<SKILL_MOC.size();i++){
				SkillTemplate skill=SKILL_MOC.get(i);
				msg.dos.writeShort(skill.idSkillCode);// idskill lam bang code
				msg.dos.writeShort(skill.idLastEff);// idskill lam bang code
				msg.dos.writeShort(skill.idArrow);// idskill lam bang code
				msg.dos.writeShort(skill.idTailMagic);// idskill lam bang code
				msg.dos.writeShort(skill.idEffStartSkill);// idskill lam bang code
				msg.dos.writeUTF(skill.idArrowTool);// idskill lam bang code
				
			}
//			p.classID=0;
			int charclass=p.classID;
//			charclass=0;
			msg.dos.writeByte(charclass);
			Vector<SkillTemplate>mySkill=getSkillClass(p.classID);
//			msg.dos.writeByte(mySkill.size());
//			System.out.println(p.classID+" so luong skill me: "+mySkill.size());
			for(int i=0;i<mySkill.size();i++){
				SkillTemplate skill=mySkill.get(i);
				try {
//					System.out.println("GUI TEN SKILL: "+skill.name+","+skill.type+" "+skill.idIcon+" "+
//							skill.range+" "+skill.decript);
					msg.dos.writeUTF(skill.name);
					msg.dos.writeByte(skill.type);
					msg.dos.writeShort(skill.idIcon);
					msg.dos.writeShort(skill.range);
					msg.dos.writeUTF(skill.getDecription(p, skill));
					msg.dos.writeByte(skill.lvRequire.length);
					msg.dos.write(skill.lvRequire);
					if(skill.type!=TYPE_PASSIVE){
						int danhlan=0;
						if(skill.type==TYPE_ATTACK&&i>0)
							danhlan=p.getDanhLan();
						for(int j=0;j<skill.lvRequire.length;j++){
							msg.dos.writeShort(skill.mp[j]);
							msg.dos.writeShort(skill.ntarget[j]+danhlan);
//							if(i==0)
//								System.out.println(skill.ntarget[j]+" KDKFKDJKFJKFJ");
							if(skill.type==TYPE_BUFF)
								msg.dos.writeInt(skill.timeLive[j]);
						}
					}
					msg.dos.writeByte(skill.option.size());
//					System.out.println(skill.type+" "+skill.lvRequire.length+" "+skill.name+" SL OPTION: "+skill.option.size());
					for(int j=0;j<skill.option.size();j++){
						OptionSkill op=skill.option.get(j);
						int value[][]=op.getValue();
						msg.dos.writeShort(op.id);
						msg.dos.writeByte(value.length);
//						System.out.println(op.id+" >>> "+value.length);
						for(int k=0;k<value.length;k++){// 
							for(int m=0;m<value[k].length;m++){
								msg.dos.writeInt(value[k][m]);
//								System.out.println(value[k].length+" GIA TRI OP: "+value[k][m]);
							}
						}
					}
//					System.out.println("cooldown: ");
					for(int j=0;j<skill.lvRequire.length;j++){
						int giamCD = 0;
						if(skill.isSkillAttack()){
							giamCD = skill.coolDown[j]*p.getPcGiamCD()/Char.PC_DIV;
							if(skill.coolDown[j] - giamCD < 1000){
								giamCD = skill.coolDown[j] - 1000;
							}
						}
						if(p.map!=null&&p.map.isMapDauTruongTuDo()&&Map.isStartDauTruongTuDo()&&skill.isSkillAttack()){
							msg.dos.writeInt(1000);
						}else
							msg.dos.writeInt(skill.coolDown[j] - giamCD);
//						System.out.print(skill.coolDown[j]+",");
					}
//					System.out.println("");
				} catch (Exception e) {
					e.printStackTrace();
					System.err.println(skill.name+" >> "+i);
				}
				
			}
			p.sendMessage(msg);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public int getTotalTarget(Char p,int level){
		if(level<1)
			return 1;
		return ntarget[level-1]+p.getDanhLan();
	}
	/**
	 * @return thoi gian dong bang la bao lau
	 */
	public int checkDongBang(int lv,int RateReduce){
		OptionSkill op=hOption.get(NameOptionItem.TY_LE_GAY_DONG_BANG_PC);
		if(op!=null){
			if(Map.r.nextInt(10000+RateReduce)<=op.getValue(lv)){
				return op.getValue2(lv);
			}
		}
		return 0;
	}
	/**
	 * @return thoi gian gay bong la bao lau
	 */
	public int checkBong(int lv,int RateReduce){
		OptionSkill op=hOption.get(NameOptionItem.TY_LE_GAY_BONG_PC);
		if(op!=null){
			if(Map.r.nextInt(10000+RateReduce)<=op.getValue(lv)){
				return op.getValue2(lv);
			}
		}
		return 0;
	}
	public int getHoaSatBongPC(int lv){
		OptionSkill op=hOption.get(NameOptionItem.HOA_SAT_BONG_PC);
		if(op!=null){
			return op.getValue(lv);
		}
		return 0;
	}
	public int getSatThuongBongPC(int lv){
		OptionSkill op=hOption.get(NameOptionItem.SAT_THUONG_BONG_PC);
		if(op!=null){
			return op.getValue(lv);
		}
		return 0;	
	}
	/**
	 * @return thoi gian bi trong thuong la bao lau
	 */
	public int checkTrongThuong(int lv,int reduce){
		OptionSkill op=hOption.get(NameOptionItem.TY_LE_TRONG_THUONG);
		if(op!=null){
			if(Map.r.nextInt(10000+reduce)<=op.getValue(lv)){
				return hOption.get(NameOptionItem.TRONG_THUONG).getValue(lv);
			}
		}
		return 0;
	}
	/**
	 * @return thoi gian bi choang la bao lau
	 */
	public int checkChoang(int lv,int rateReduce){
		OptionSkill op=hOption.get(NameOptionItem.TY_LE_GAY_CHOANG_PC);
		if(op!=null){
			if(Map.r.nextInt(10000+rateReduce)<=op.getValue(lv)){
				return hOption.get(NameOptionItem.TY_LE_GAY_CHOANG_PC).getValue2(lv);
			}
		}
		return 0;
	}
	/**
	 * @return thoi gian bi suy yeu la bao lau
	 */
	public int checkSuyYeu(int lv,int reduce){
		OptionSkill op=hOption.get(NameOptionItem.SUY_YEU);
		if(op!=null){
			if(Map.r.nextInt(10000+reduce)<=op.getValue(lv)){
				return hOption.get(NameOptionItem.SUY_YEU).getValue2(lv);
			}
		}
		return 0;
	}
	public int checkTrungDoc(int lv,int pcAdd,int reduce){
		OptionSkill op=hOption.get(NameOptionItem.TY_LE_GAY_TRUNG_DOC_PC);
		if(op!=null){
			int value=pcAdd+op.getValue(lv);
			if(Map.r.nextInt(10000+reduce)<=value){
				return hOption.get(NameOptionItem.TY_LE_GAY_TRUNG_DOC_PC).getValue2(lv);// tra ve thoi gian trung doc cho nay
			}
		}
		return 0;
	}
	public int getDiChuyenMatMau(int lv){
		OptionSkill op = hOption.get(NameOptionItem.DI_CHUYEN_MAT_MAU);
		if(op != null)
			return op.getValue(lv);
		return 0;
	}
	public boolean isSkillBuff()
	{
		return type== TYPE_BUFF;
	}
	public boolean isSkillAttack(){
		return type==TYPE_ATTACK;
	}
	public int getMpLost(int lv){
		return mp[lv-1];
	}
	public boolean isSkillDanhThuong(){
		return id == 1 || id == 7 || id == 13 || id == 19 || id == 25;
	}
	public void setUpTo15SkillAtk(){
		int timeLive15[]=null;// thoi gian ton tai cua skill buff
		if(timeLive!=null){// thoi gian ton tai cua skill buff
			timeLive15=new int[timeLive.length+5];
			for(int i=0;i<timeLive.length;i++){
				timeLive15[i]=timeLive[i];
			}
			for(int i=timeLive.length;i<timeLive15.length;i++){
				int vl=timeLive[timeLive.length-1];
				timeLive15[i]=vl+(vl*(i-timeLive.length+1)*5)/100;// tang them 5% moi level so voi level max
			}
			timeLive=timeLive15;
		}
		short mp15[]=null;
		if(mp!=null){// thoi gian ton tai cua skill buff
			mp15=new short[mp.length+5];
			for(int i=0;i<mp.length;i++){
				mp15[i]=mp[i];
			}
			for(int i=mp.length;i<mp15.length;i++){
				short vl=mp[mp.length-1];
				mp15[i]=vl;
			}
			mp=mp15;
		}
		byte ntarget15[]=null;
		if(ntarget!=null){// thoi gian ton tai cua skill buff
			ntarget15=new byte[ntarget.length+5];
			for(int i=0;i<ntarget.length;i++){
				ntarget15[i]=ntarget[i];
			}
			for(int i=ntarget.length;i<ntarget15.length;i++){
				byte vl=ntarget[ntarget.length-1];
				ntarget15[i]=vl;
			}
			ntarget=ntarget15;
		}
		byte lvRequire15[]=null;
		if(lvRequire!=null){// thoi gian ton tai cua skill buff
			lvRequire15=new byte[lvRequire.length+5];
			for(int i=0;i<lvRequire.length;i++){
				lvRequire15[i]=lvRequire[i];
			}
			for(int i=lvRequire.length;i<lvRequire15.length;i++){
				byte vl=lvRequire[lvRequire.length-1];
				lvRequire15[i]=vl;
			}
			lvRequire=lvRequire15;
		}
		int coolDown15[]=null;
		if(coolDown!=null){// thoi gian ton tai cua skill buff
			coolDown15=new int[coolDown.length+5];
			for(int i=0;i<coolDown.length;i++){
				coolDown15[i]=coolDown[i];
			}
			for(int i=coolDown.length;i<coolDown15.length;i++){
				int vl=coolDown[coolDown.length-1];
				coolDown15[i]=vl;
			}
			coolDown=coolDown15;
		}
		for(int i=0;i<option.size();i++){
			option.get(i).upTo15();
		}
	}
}
