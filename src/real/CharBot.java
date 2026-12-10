package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Hashtable;
import java.util.Vector;

import data.Item;
import data.ItemOption;
import data.NameOptionItem;
import real.cmd.SkillTemplate;

public class CharBot extends Char {

	public int xfirst,yfirst;
	public CharBot(Session s) {
		super(s);
		new Thread(){
			public void run() {
				while (!AdminHandler.isStopServer) {
					try {
						update();
					} catch (Exception e) {
					}
					try {
						Thread.sleep(500);
					} catch (Exception e) {
					}
				}
			};
		}.start();
		
	}
	public void createCharWearing(int level,Char p){
		if(p!=null){
			
		}else
		{
			short template[][][]={// danh cho char chua nhap mon
					// ao, vu khi
					{
						{3,12},
						{4,11},
						{6,9},
						{5,10},
						{13,7},
					},//0
					{

						{3,12},
						{4,11},
						{6,9},
						{5,10},
						{13,7},
					},//1
					{

						{23,28},
						{24,29},
						{26,31},
						{25,30},
						{27,32},
					},//2
					{
						{52,48},
						{54,49},
						{45,51},
						{46,50},
						{47,44},
					},//3
					{
						{89,94},
						{90,95},
						{92,97},
						{91,96},
						{93,98},
					},//4
					{
						{192,378},
						{198,384},
						{210,396},
						{204,390},
						{216,402},
					},//5
			};
			
			for(int i=0;i<template[level/10][classID].length;i++){
				Item it=new Item(Map.All_ITEM_TEMPLATE.get(template[level/10][classID][i]));
				it.level=(short)level;
				it.createOptionItem();
				allItem[PLACE_WEARING][POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(template[level/10][classID][i]).type]]=it;
				it.id=POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(template[level/10][classID][i]).type];
			}
			headStyle=HEAD_ID[classID];
			doSetInfoIdPart();
		} 
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(skill[idSkill]<=0)
			return 0;
		SkillTemplate skilltemplate=SkillTemplate.getSkill(idSkill, classID);
		if(skilltemplate==null)
			return 0;
		int dam[]=getDame(idSkill,skilltemplate);
		if(classID==HE_HOA){// ng danh la he hoa
			int hoasatBongPc=actor.getHoaSatBongPC();
			dam[1]+=dam[1]*hoasatBongPc/PC_DIV;// them luong dam khi bi bong
		}
		int khang[]=actor.getKhang(classID);
//		System.out.println(dam[1]+" KHANG HE: "+ khang[1]+" "+charname);
		int damhe=dam[1]-dam[1]*khang[1]/PC_DIV;
//			System.out.println(idSkill+" DAM HE SAU TRU KHANG: "+damhe+" "+charname);
//			System.out.println("DAM CO BAN: "+dam[0]+" "+charname);
		if(damhe<0)
			damhe=011;
		if(isCoolDown(idSkill)){
//			System.out.println("KHO CHO DANH KHI DANG COOLDOWN CHAR"+(System.currentTimeMillis()-coolDown[idSkill]));
			return 0;
		}
		int finaldam=dam[0]+damhe;
		if(actor.isMonter()){
//			int pc=Util5L.getRandomMinMax(7, 13);
//			finaldam=finaldam*pc/100;
		}
//		if(actor.cat==CAT_MONSTER)
//			finaldam*=10;
		int damtype=0;
		if(actor.isThucVat()){
			ItemOption op=hOptions.get(NameOptionItem.ST_DANH_QUAI_THUC_VAT);
			if(op!=null)
				damtype=op.getValue();
		}else if(actor.isDongVat()){
			ItemOption op=hOptions.get(NameOptionItem.ST_DANH_QUAI_DONG_VAT);
			if(op!=null)
				damtype=op.getValue();
		}else if(actor.isHuman()){
			ItemOption op=hOptions.get(NameOptionItem.ST_DANH_QUAI_NGUOI);
			if(op!=null)
				damtype=op.getValue();
		}
//		System.out.println(finaldam+" DAM LOAI MUC TIEU: "+damtype);
		finaldam+=damtype;
		if(actor.cat==CAT_PLAYER){
			if ((he + 2) % 5 == actor.he){// tuong khac, ng danh khang ng bi danh
				finaldam+=finaldam*45/100;
//				System.out.println(" TANG DAM "+finaldam);
	//			def -= (def * 5 /100);
	//			att += (att * 10 /100);
			}else if((he+3)%5==actor.he){// ng bi danh khac ng danh
				finaldam-=finaldam*25/100;
//				System.out.println(he+"_"+actor.he+" GIAM DAM: "+finaldam);
				/*if(actor.cat==CAT_PLAYER){
				}else if(actor.cat==CAT_MONSTER){
				}*/
			}else if(he==actor.he){
//				finaldam/=2;
//				System.out.println(he+"_"+actor.he+" GIAM DAM 1/2: "+finaldam);
			}
		}
//		System.out.println(finaldam+" DAM SAU TRU KHANG");
		int pcGiamst=actor.getPcGiamSatThuong()+actor.getPcHoaGiaiSatThuong();
		int pcGiamstPet=actor.getGiamSatThuongByPet();
//		System.out.Petprintln("GIAM SAT THUONG: "+pcGiamst);
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/PC_DIV);
		}
		if(pcGiamstPet>0){
			finaldam-=(finaldam*pcGiamstPet/PC_DIV);
		}
		int triettieust=actor.getTrietTieuSatThuong();
//		System.out.println("TRIET TIEU ST: "+triettieust);
		if(finaldam>0)
			finaldam-=triettieust;
		if(finaldam<0)
			finaldam=0;
		if(checkMiss(actor)){
			finaldam=0;
//			System.out.println("MUC TIEU DA NE DC CHAR");
		}
		if(finaldam>0&&isSuyYeu()){
			finaldam/=2;
//			System.out.println("SUY YEU");
		}
		if(headStyleSub==1&&actor.isMonter()||headStyleSub==2){
			finaldam+=finaldam*5/100;
		}
//		System.out.println("DAM CUOI: "+finaldam);
		if(maxdam)
			finaldam=10000000;
		long result=(finaldam);
		int pcBaoHo=actor.getPcBaoHo();
		if(pcBaoHo>0){
			result-=(result*pcBaoHo/Char.PC_DIV);
		}
		int mpchuyen=actor.getMpChuyenHoaFromDam((int)result);
		result-=mpchuyen;
		actor.subMp(mpchuyen);
		return (int)result;
	}
	@Override
	public void sendToNearPlayer(Message m) {
		Vector<Char>c=map.getAllPlayerInRegion(region);
		for (int j = c.size() - 1; j >= 0; j--) {
			try{
				Char p =c.get(j);
				if(p.id!=id){
					Session s = p.session;
					if (s != null){
						s.sendMessage(m);
					}
				}
			}catch (Exception e) {
			}
		}
	}
	@Override
	public void sendCharInfo2Near() {
		Vector<Char>c=map.getAllPlayerInRegion(region);
		for(int j=0;j<c.size();j++){
			try{
				Char p = c.get(j);
				if(p.id!=id){
					Session s = p.session;
					if (s != null){
						s.sendMessage(MessageCreator.createCharInfo(this, p));
					}
				}
			}catch (Exception e) {
			}
		}
	}
	@Override
	public void update() {
		super.update();
		setMp(getMaxMp());
		if(hp<=getMaxHp()*80/100){
			hp+=1000;
		}
		
		// hs sau 5s
		if(timedie>0&&System.currentTimeMillis()-timedie>=0){
			if(map.isMapSinhTu()){
				doComeHomeOrHs(true);
			}
			else
				doComeHomeOrHs(false);
		}
	}
	static byte idSkillAttack[][]={
		{0,1,2},
		{0,1,2},
		{0,1,2},
		{0,1,2},
		{0,1,2},
	};
	static byte idSkillBuff[][]={
		{3},
		{3},
		{3,4,5},
		{3},
		{},
	};
	long timeWaitattack=System.currentTimeMillis();
	public LiveActor target;
	@Override
	public void subUpdate() {
		if(target!=null&&(target.isDead||target.hp<0)){
			target=null;
		}
		Hashtable<Short, LiveActor>allMonster=map.getAllMonsterInRegion(region);
		Vector<LiveActor>muctieu=new Vector<LiveActor>();
		for (LiveActor mons : allMonster.values()) {
			if(mons.hp>0&&!mons.isDead&&!mons.isBoss()){
				if(Map.inRangeActor(this,mons,120)){
					muctieu.add(mons);
				}
			}
		}
		if(target==null&&muctieu.size()>0){
			target=muctieu.get(Map.r.nextInt(muctieu.size()));
		}else if(target!=null){
			if(System.currentTimeMillis()-timeWaitattack>=0){
				for(int i=0;i<idSkillAttack[classID].length;i++){
					if(skill[idSkillAttack[classID][indexskill]]>0){
						if(!isCoolDown(idSkillAttack[classID][indexskill])){
							// cho tan cong cho nay
							SkillTemplate sk=SkillTemplate.getSkill(idSkillAttack[classID][indexskill], classID);
							int ntarget=sk.getTotalTarget(this, skill[idSkillAttack[classID][indexskill]]-1);
							// kiem tra pham vi cua range
							if(!Map.inRangeActor(this, target,sk.range)){
								x=target.x;
								y=target.y;
								map.sendAllPlayerInRegion(writeActorPos(null, this), region);
							}
							Vector<Short>idmons=new Vector<Short>();
							idmons.add(target.id);
							for(int j=0;j<muctieu.size();j++){
								if(muctieu.size()<ntarget){
									if(muctieu.get(j).id!=target.id&&Map.inRangeActor(this, muctieu.get(j),sk.range)){
										idmons.add(muctieu.get(j).id);
									}
								}
							}
							try {
								ByteArrayOutputStream bo=new ByteArrayOutputStream();
								DataOutputStream dos=new DataOutputStream(bo);
								
								dos.writeByte(idmons.size());
								dos.writeByte(idSkillAttack[classID][indexskill]);		
								for(int k=0;k<idmons.size();k++){
									dos.writeShort(idmons.get(k));
								}
								Message m=new Message(CMD_SERVER.PLAYER_ATTACK_MONSTER,bo.toByteArray());
								map.doAttackMonster(this, m);
								dos.close();
								bo.close();
							} catch (Exception e) {
								e.printStackTrace();
							}
							indexskill=(byte)((indexskill+1)%idSkillAttack[classID].length);
							break;
						}
					}
					indexskill=(byte)((indexskill+1)%idSkillAttack[classID].length);
				}
				timeWaitattack=System.currentTimeMillis()+2000;
			}
		}
	}
	byte indexskill=0;
	long timedie;
	@Override
	public void countKillMonster(boolean count) {
	}
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		super.onDie(actor, reason,killer);
		timedie=System.currentTimeMillis()+5000;
	}
	@Override
	public void sendMessage(Message m) {
	}
	@Override
	public boolean isCharBot() {
		return true;
	}
	@Override
	public LiveActor getTarget() {
		return target;
	}
	@Override
	public void setTarget(LiveActor tar) {
		target=tar;
	}
}
