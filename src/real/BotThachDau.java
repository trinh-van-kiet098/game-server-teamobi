package real;

import io.CMD_SERVER;
import io.Message;
import io.Session;

import java.io.IOException;
import java.util.Vector;

import real.cmd.SkillTemplate;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.Text;

public class BotThachDau extends Char{


	public int xfirst,yfirst;
	LiveActor owner = null;
	boolean notDie = true;
	long timeLive = 0;
	public boolean isCuop=false;
	public LiveActor target=null;
	
	public static Vector<BotThachDau>V_BOT_THACH_DAU=new Vector<BotThachDau>();
	public static void doAddBotThachDau(BotThachDau bot){
		Map.ALL_CHAR_BOT.put(bot.id, bot);
		V_BOT_THACH_DAU.add(bot);
	}
	public static void removeBotThachDau(BotThachDau bot){
		Map.ALL_CHAR_BOT.remove(bot.id);
		V_BOT_THACH_DAU.remove(bot);
	}
	public static void createThreadBot(){
		new Thread(){
			public void run() {
				while (!AdminHandler.isStopServer) {
					for(int i=0;i<V_BOT_THACH_DAU.size();i++){
						try {
							if(!V_BOT_THACH_DAU.get(i).isBotAlive()||!V_BOT_THACH_DAU.get(i).notDie){
								removeBotThachDau(V_BOT_THACH_DAU.get(i));
							}else 
							V_BOT_THACH_DAU.get(i).update();
						} catch (Exception e) {
						}
					}
					try {
						Thread.sleep(100);
					} catch (Exception e) {
					}
				}
			}
		}.start();
	}
	
	public BotThachDau(Session s) {
		super(s);
//		new Thread(){
//			public void run() {
//				while (!AdminHandler.isStopServer && notDie && isBotAlive()) {
//					try {
//						update();
//					} catch (Exception e) {
//					}
//					try {
//						Thread.sleep(100);
//					} catch (Exception e) {
//					}
//				}
//				/*CharInfo c=TopInfo.ALL_CHAR.get(charDBID);
//				c.isPK=false;*/
//			}
//			
//		}.start();
	}
	@Override
	public void setTimeLive(long time) {
		this.timeLive = time;
	}
	@Override
	public void setCharBotDie() {
		notDie=false;
		removeBotThachDau(this);
	}
	@Override
	public boolean canFight(Actor actor) {
		return true;
	}
	@Override
	public int getHp() {
		return super.getHp();
	}
	public void initInfoBotFromChar(Char p){
		if(p!=null){
			userID = Map.USERID_BOT;
			id = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
			Map.USERID_BOT++;
			if(Map.USERID_BOT>=-16000)
				Map.USERID_BOT=-32100;
			byte gioitinh[]={0,0,1,0,1};
			sinh_khi= p.sinh_khi;
			linh_khi= p.linh_khi;
			suc_manh= p.suc_manh;
			than_phap= p.than_phap;
			nhapmon=true;
			gender=gioitinh[p.classID];
			classID=p.classID;
			headStyle=p.headStyle;
			headStyleSub=p.headStyleSub;
			headModel=p.headModel;
			charname = p.charname+"_"+p.charDBID;//MapSinhTu.nameInMap[classID][Map.r.nextInt(MapSinhTu.nameInMap.length)];
			byte henguhanh[]={4,2,0,3,1};
			he=henguhanh[p.classID];
			lvDetail.setExp(LevelDetail.getXpFromLevel(p.lvDetail.lv), 0);
			this.skill=p.skill;
			createCharWearing(p,lvDetail.lv,false);
			doSetInfoIdPart();
			calculateAttrib(false);
			hp=getMaxHp();
			setMp(getMaxMp());
			charDBID =p.charDBID;
//			System.out.println("CHARDBID NE: "+p.charDBID+" >> "+charDBID);
//			Map.ALL_CHAR_BOT.put(id, this);
			doAddBotThachDau(this);
//			CharManager.instance.put(this);
		}
	}
	public void initInfoBot(int classid,int lv,boolean isSpecial){
		userID = Map.USERID_BOT;
		Map.USERID_BOT++;
		id = RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
		if(Map.USERID_BOT>=-16000)
			Map.USERID_BOT=-32100;
		byte gioitinh[]={0,0,1,0,1};
		int diemTiemNang = (lv-1)*5;						
		sinh_khi=(short)(10+lv-1);
		linh_khi=(short)((10+lv-1)+diemTiemNang*2/5);
		suc_manh=(short)((10+lv-1)+diemTiemNang*3/5);
		than_phap=(short)((10+lv-1)+diemTiemNang/5);
		nhapmon=true;
		gender=gioitinh[classid];
		classID=(byte)classid;
		charname = MapSinhTu.nameInMap[classID][Map.r.nextInt(MapSinhTu.nameInMap.length)];
		byte henguhanh[]={4,2,0,3,1};
		he=henguhanh[classID];
		lvDetail.setExp(LevelDetail.getXpFromLevel(lv), 0);
		byte skill[] = { 1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1 };
		int maxSkill = lv / 10 + 1;
		if(maxSkill > 7)
			maxSkill = 7;
		for(int j = 1; j <= maxSkill ;j++){
			if(j == lv / 10 + 1){
				if(lv / 10 > 7)
					skill[j] = 10;
				else{
					if(j<7)
						skill[j] = (byte) (lvDetail.lv % 10 - 1 );
					else
						skill[j] = (byte) ((lv-61)/2);
				}
			}else{
				skill[j] = 10;
			}
		}
		this.skill=skill;
		createCharWearing(null,lvDetail.lv,isSpecial);
		calculateAttrib(false);
		doSetInfoIdPart();
		hp=getMaxHp();
		setMp(getMaxMp());
		charDBID = userID;//RealController.intance.idGen.getID(Actor.CAT_PLAYER, "get char from db");
		doAddBotThachDau(this);
//		Map.ALL_CHAR_BOT.put(id, this);
//		CharManager.instance.put(this);
	}
	
	public static final short template_TRANG_BI_by_LEVEL[][][]={
			// ao, vu khi
			{
				{195,828,225,249,279,309},
				{201,830,231,255,285,315},
				{213,829,243,267,297,327},
				{207,831,237,261,291,321},
				{219,832,273,303,333,375}
			},//0
			{

				{3,12,8,18},
				{4,11,16,19},
				{6,9,15,21},
				{5,10,14,20},
				{13,7,17,22},
			},//1
			{

				{23,28,33,68,63,61},
				{24,29,34,67,57,62},
				{26,31,36,65,59,55},
				{25,30,35,66,58,53},
				{27,32,37,64,60,56},
			},//2
			{
				{52,48,43,38,73,78},
				{54,49,42,69,79,74},
				{45,51,40,71,76,81},
				{46,50,41,70,75,80},
				{47,44,39,72,77,82},
			},//3
			{
				{89,94,99,104,109,114},
				{90,95,100,105,110,115},
				{92,97,102,107,112,117},
				{91,96,101,106,111,116},
				{93,98,103,108,113,118},
			},//4
			{
				{192,378,222,246,276,306},
				{198,384,228,252,282,312},
				{210,396,240,264,294,324},
				{204,390,234,258,288,318},
				{216,402,270,300,330,372},
			},//5
			{
				{193,379,223,247,277,307},
				{199,385,229,253,283,313},
				{211,397,241,265,295,325},
				{205,391,235,259,289,319},
				{217,403,271,301,331,373}
			},//6
			{
				{194,380,224,248,278,308},
				{200,386,230,254,284,314},
				{212,398,242,266,296,326},
				{206,392,236,260,290,320},
				{218,404,272,302,332,374}	
			},//7
			{
				{195,381,225,249,279,309},
				{201,387,231,255,285,315},
				{213,399,243,267,297,327},
				{207,393,237,261,291,321},
				{219,405,273,303,333,375}
			}//8
	};
	public static final short template_TRANG_SUC_by_LEVEL[][]={
		{},
		{},
		{},
		{84,85,87,88},//3x
		{119,121,123,124},//4x
		{336,348,360,361},//5x
		{339,350,362,363},//6x
		{340,353,364,365},//7x
		{343,355,366,367},//8x
	};
	
	public void createCharWearing(Char p,int level,boolean isSpecial){
		try {
//			Random r = new Random(System.currentTimeMillis());
			if(p==null){
				if(level >= 30){
					for(int i=0;i<template_TRANG_SUC_by_LEVEL[level/10].length;i++){
						Item it = new Item(Map.All_ITEM_TEMPLATE.get(template_TRANG_SUC_by_LEVEL[level/10][i]));
						it.colorName = Item.COLOR_ORANGE;
						it.plus = (byte) Map.r.nextInt(17);
						int index = 0;
						if(Map.r.nextInt(100)<50)
							it.level+=5;
						if(it.plus>=10)
							index = Map.r.nextInt(5);
						if(Map.r.nextInt(100)<60)
							it.createOptionItem();
						else
							it.createOptionItemMax(index);
						int pos = POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(template_TRANG_SUC_by_LEVEL[level/10][i]).type];
						if(i == template_TRANG_SUC_by_LEVEL[level/10].length-1)
							pos = Char.POS_RING_RIGHT;
						allItem[PLACE_WEARING][pos]=it;
						it.id=POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(template_TRANG_SUC_by_LEVEL[level/10][i]).type];
					}
					short typeAn[] = {ItemTemplate.BACH_HO_AN,ItemTemplate.CHU_TUOC_AN,ItemTemplate.HUYEN_VU_AN,ItemTemplate.THANH_LONG_AN};
					Item an = new Item(Map.All_ITEM_TEMPLATE.get(typeAn[Map.r.nextInt(typeAn.length)]));
					an.colorName = (byte) Map.r.nextInt(5);
					an.createOptionAnCreate(an.getColorItem(),this);
					an.plus = (byte) Map.r.nextInt(10);
					allItem[PLACE_WEARING][Char.POS_AN]=an;
					an.id=Char.POS_AN;
				}
				if(level > 40){
					short typePP[] = {766,769,772,775,778};
					Item pp = new Item(Map.All_ITEM_TEMPLATE.get(typePP[Map.r.nextInt(typePP.length)]));
					pp.colorName = (byte) Map.r.nextInt(5);
					pp.createOptionPhiPhongBot(pp.getColorItem(),this);
					pp.level = 40;
					pp.plus = (byte) Map.r.nextInt(25);		
					allItem[PLACE_WEARING][Char.POS_PHI_PHONG]=pp;
					pp.id=Char.POS_PHI_PHONG;
				}
//				if(isSpecial)
//					level = 0;
				for(int i=0;i<template_TRANG_BI_by_LEVEL[level/10][classID].length;i++){
					Item it=new Item(Map.All_ITEM_TEMPLATE.get(template_TRANG_BI_by_LEVEL[level/10][classID][i]));
					it.colorName = Item.COLOR_ORANGE;
					it.plus = (byte) Map.r.nextInt(17);
					if(isSpecial)
						it.plus = 15;
					int index = 0;
					if(Map.r.nextInt(100)<50)
						it.level+=5;
					if(it.plus>=10)
						index = Map.r.nextInt(5);
					if(Map.r.nextInt(100)<60)
						it.createOptionItem();
					else
						it.createOptionItemMax(index);;
					allItem[PLACE_WEARING][POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(template_TRANG_BI_by_LEVEL[level/10][classID][i]).type]]=it;
					it.id=POS_ITEM_IN_EQUIP[Map.All_ITEM_TEMPLATE.get(template_TRANG_BI_by_LEVEL[level/10][classID][i]).type];
				}
				headStyle=ID_HEAD[classID][Map.r.nextInt(ID_HEAD[classID].length)];
			}else{
				for(int i = 0;i<p.allItem[Char.PLACE_WEARING].length;i++){
					Actor it = p.allItem[Char.PLACE_WEARING][i];
					if(it!=null){
						Actor item = it.clone();
						item.id = (short) i;
						allItem[PLACE_WEARING][i]=item;
						if(item.isItemAn()){
							doUseAn(it);
						}
					}
				}
			}
			doSetInfoIdPart();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Override
	public void doAddEffAn(EffectManager eff) {
		for (int i = 0; i < effecSever.size(); i++) {
			EffectManager ef = effecSever.get(i);
			if (ef.isEffAn()) {
				ef.timeExist = 0;
				sendMessage(MessageCreator.createMsgDynamicNewEffect(ef.id, 0,
						ef.type, ef.idActor, ef.x, ef.y, ef.cat, ef.paintTop,"botthachdau1"));
				sendToNearPlayer(MessageCreator.createMsgDynamicNewEffect(
						ef.id, 0, ef.type, ef.idActor, ef.x, ef.y, ef.cat,
						ef.paintTop,"botthachdau2"));
				effecSever.remove(ef);
				hEffectServer.remove(ef.id);
				break;
			}
		}
		if (eff != null) {
			effecSever.add(eff);
			hEffectServer.put(eff.id, eff);
		}
	}
	private static short[][] ID_HEAD = {
		{339,340,341,342,343,344,329,334,315},
		{345,346,347,349,350,333,335,316,348},
		{357,358,359,360,361,362,330,337,317},
		{351,352,353,354,355,356,331,336,314},
		{363,364,365,366,367,368,332,338,318}
	};
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(!actor.isAvailable() || !isAvailable()|| actor.isThanHuu()||actor.isBatTubyPet()){
			return 0;
		}
		if(actor.isJustReviely())
			return 1;	
		checkTangTDDCbyAttack();
		checkNo();
		if (getLevelSkill(idSkill) <= 0)
			return 0;
		SkillTemplate skilltemplate = SkillTemplate.getSkill(idSkill, classID);
		if (skilltemplate == null)
			return 0;
		int dam[] = getDame(idSkill, skilltemplate);
		int damno[]={0,0};
		if(skilltemplate.hOption.get(NameOptionItem.BONUS_DAME_ST_HE_SKILL) != null){
			int dameHeBonus = skilltemplate.hOption.get(NameOptionItem.BONUS_DAME_ST_HE_SKILL).getValue(getLevelSkill(idSkill));
			dam[1] += dameHeBonus*dam[1]/PC_DIV;
		}
		dam[1] += dam[1]*getPcSatThuongHe()/PC_DIV;
		if(isNo()){
			damno[0]=dam[0];
			damno[1]=dam[1];
		}
		if (classID == HE_HOA) {// ng danh la he hoa
			int hoasatBongPc = actor.getHoaSatBongPC();
			dam[1] += dam[1] * hoasatBongPc / PC_DIV;// them luong dam khi bi bong
		}
		dam[0]+=damno[0];
		dam[1]+=damno[1];
		int khang[] = actor.getKhang(classID);
		if(checkXuyenGiap()){
			khang[0]=0;
			khang[1]=0;
			sendMessage(MessageCreator.createMsgUpdateMpHp(actor, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW, Text.AMOR_PENETRATION, "monster attack",EffectManager.ID_TEXT_XUYEN_GIAP));
		}
		if (actor.cat == CAT_PLAYER) {
			if ((he + 2) % 5 == actor.he) {
				if(lvDetail.lv < actor.getLevel()){
					int pcGiamKhang = 25 + (lvDetail.lv - actor.getLevel())*5 ;
					if(pcGiamKhang < 10)
						pcGiamKhang = 10;
					khang[1]-= khang[1]*pcGiamKhang/100;
				}else
					khang[1]-=khang[1]*25/100;
			} else if ((he + 3) % 5 == actor.he) {
				if(actor.getLevel() < lvDetail.lv){
					int pcTangKhang = 25 + (actor.getLevel() - lvDetail.lv)*5 ;
					if(pcTangKhang < 10)
						pcTangKhang = 10;
					khang[1] -= khang[1]*pcTangKhang/100;
				}else
					khang[1]+=khang[1]*25/100;
			}
		}
		if(khang[1] > 7500)
			khang[1] += (khang[1]-7500)/5;
		if(khang[1] > 9000)
			khang[1] = 9000;
		int damhe = dam[1] - dam[1] * khang[1] / PC_DIV;
		if (damhe < 0)
			damhe = 1;
		if (isCoolDown(idSkill)) {
			return 0;
		}
		long finaldam = dam[0] + damhe;
		if (actor.cat == CAT_PLAYER) {
			if(classID == 2){
				if(idSkill == 7){
					if(getMp() - actor.getMp() > 0){
						int pcBonus = skilltemplate.hOption.get(NameOptionItem.MP_BONUS_DAME).getValue(getLevelSkill(idSkill));
						finaldam+=pcBonus*(getMp() - actor.getMp())/PC_DIV;
					}
					
				}
			}
			if ((he + 2) % 5 == actor.he) {
				if(lvDetail.lv < actor.getLevel()){
					int pcTangDame = 25 + (lvDetail.lv - actor.getLevel())*5;
					if(pcTangDame < 10)
						pcTangDame = 10;
					finaldam += finaldam * pcTangDame / 100;
				}else
					finaldam += finaldam * 25 / 100;
			} else if ((he + 3) % 5 == actor.he) {
				if(actor.getLevel() < lvDetail.lv){
					int pcGiamDame = 25 + (actor.getLevel() - lvDetail.lv)*5;
					if(pcGiamDame < 10)
						pcGiamDame = 10;
					finaldam -= finaldam*pcGiamDame/100;
				}else
					finaldam -= finaldam * 25 / 100;
			}
		}
		int pcGiamst = actor.getPcGiamSatThuong() + actor.getPcHoaGiaiSatThuong();
		int pcGiamstPet = actor.getGiamSatThuongByPet();
		if(pcGiamst>8500)
			pcGiamst=8500;
		if (actor.cat == CAT_PLAYER) {
			if ((he + 2) % 5 == actor.he) {
				pcGiamst-=pcGiamst*25/100;
				pcGiamstPet-=pcGiamstPet*25/100;
			}
		}
		if (pcGiamst > 0) {
			finaldam -= (finaldam * pcGiamst / PC_DIV);
		}
		if (pcGiamstPet > 0) {
			finaldam -= (finaldam * pcGiamstPet / PC_DIV);
		}
		if (actor.isBuffByNhaChinh())
			finaldam /= 2;
		if (isBuffByNhaChinh())
			finaldam *= 2;
		int triettieust = actor.getTrietTieuSatThuong();
		// System.out.println("TRIET TIEU ST: "+triettieust);
		if (finaldam > 0)
			finaldam -= triettieust;
		if (finaldam < 0)
			finaldam = 0;
		if (checkMiss(actor)) {
			finaldam = 0;
			sendMessage(MessageCreator.createMsgUpdateMpHp(actor, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.CRIT,"",EffectManager.ID_TEXT_NE));
		}
		if (finaldam > 0 && isSuyYeu()) {
			finaldam /= 2;
		}
		if(finaldam > 0 && isBong()){
			finaldam /= 5;
		}
		if(actor.isBatTubyPet()){
			finaldam = 0;
			sendMessage(MessageCreator.createMsgUpdateMpHp(actor, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"",EffectManager.ID_TEXT_NE));
			sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(actor, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"",EffectManager.ID_TEXT_NE));
		}
		int pcup = 0;
		if (isKiller() && pointPk > 0) {
			if (isDoTe())
				pcup = 1000;
			else
				pcup = 500;
		}
		ItemOption op = hOptions.get(NameOptionItem.TANG_SAT_THUONG_PC);
		op = hOptionsEff.get(NameOptionItem.TANG_SAT_THUONG_PC);
		if(op!=null){
			pcup += op.getValue();
		}
		if (actor.cat == CAT_PLAYER) {
			if ((he + 2) % 5 == actor.he) {
				pcup-=pcup*15/100;
			}
		}
		if(ImpactByPhapBaoThanhLongDao()){
			pcup -= hEffectServer.get(EffectManager.EFF_PB_DAO).damEff;
		}
		long damup = finaldam * pcup / 10000;
		if (actor.isHoThe5X()) {
			EffectManager eff = actor.hEffectServer
					.get(EffectManager.EFF_HO_THE_THUY_LIEN);
			int pcHapThu = eff.dam / 100;
			long newDame = finaldam * pcHapThu / 100;
			finaldam -= newDame;
			eff.damEff = (int)newDame;
			actor.addDameHapThu((int)newDame);
		}
		if(hOptions.get(NameOptionItem.BAO_KICH) != null){
//			Random r = new Random(System.currentTimeMillis());
			if(Map.r.nextInt(10000) < hOptions.get(NameOptionItem.BAO_KICH).getValue())
				finaldam*=3;
		}
		if(actor.isKhangDonDanh()){
			int backDam = actor.khang_don_danh_pp(finaldam + damup);
			if(backDam>0){
				sendMessage(MessageCreator.createMsgUpdateMpHp(this,backDam, 0,NameOptionItem.COLOR_TEXT_FLY_YELLOW,Text.PHAN_DON,"",EffectManager.ID_TEXT_PHAN_DON));
				sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(this,backDam, 0,NameOptionItem.COLOR_TEXT_FLY_YELLOW,Text.PHAN_DON,"",EffectManager.ID_TEXT_PHAN_DON));
				hp-=backDam;
				if(hp<=0){
					hp=0;
					onDie(this, 0,actor);
					map.getRegion(region).isFinish(this, false);
					sendMenuDie("map doattack player giet");
				}
			}
			return 0;
		}
		if(finaldam > 0 && actor.cat == Actor.CAT_PLAYER && map.getRegion(region).canSendEmoji()){
			short[] idEmoji = {101,102,104,105,108};
			EffectManager emoji = new EffectManager();
			emoji.id = idEmoji[Map.r.nextInt(idEmoji.length)];
			emoji.timeExist = System.currentTimeMillis()+ 3000;
			emoji.type = EffectManager.TYPE_AT_ACTOR;
			emoji.idActor = actor.id;
			emoji.x = actor.x;
			emoji.y = actor.y;
			emoji.cat = actor.cat;
			emoji.paintTop=1;
			Message mm = MessageCreator.createMsgDynamicNewEffect(emoji.id, emoji.getTimeExist(), emoji.type, emoji.idActor, emoji.x, emoji.y, emoji.cat, emoji.paintTop,"botthachdau3");
			actor.sendMessage(mm);
			actor.sendToNearPlayer(mm);
		}
		return (int) (finaldam + damup);
	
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
	long timeRegen = 0;
	private void doRegen(){
		long now = System.currentTimeMillis();
		if(now - timeRegen > 2000){
			timeRegen = now;
			setMp(getMp()+2000);
			if(!map.ismapPk())
				hp+=2000;
			if(map!=null)
				sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(this,2000, 2000, NameOptionItem.COLOR_ITEM_GREEN, "",
						"update char 3", -1));
		}
	}
	@Override
	public void update() {
		if (isBot != -1)
			return;
		if(!map.ismapPk() && !isDead && hp<=getMaxHp()*90/100){
			doRegen();
		}
		if(!isDead && getMp() < getMaxMp() * 80 / 100){
			doRegen();
		}
		skillHoTheThuyLien();
		subUpdate();
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef != null && ef.checkTimeTrungdocBySecond() && !isBatTubyPet()) {
				// System.err.println("DAM DOC: "+ef.poisonDam);
				subHp(ef.damEff);
				if (hp <= 0) {
					if (map.ismapThachDau() || map.isMapLoiDai()|| map.ismapPk()) {
						map.getRegion(region).isFinish(this, false);
					}
					Char killer = null;
					if(all_char_poison.size()>0){
						CharPoison pp=all_char_poison.get(0);
						killer=CharManager.instance.getCharByCharDbID(pp.charDbID);		
						if(killer==null){
							killer=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
						}
					}
					onDie(this, 0, killer);
					map.getRegion(region).isFinish(this,false);
//					sendMenuDie("trung doc chet char");
				} else {
					sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(this,
							-ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, "",
							"update char 3", -1));
				}
			}
		}
		if(isBong()){
			ef = hEffectServer.get(EffectManager.EFF_BONG);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				subHp(ef.dam);
				if (hp <= 0) {
					if (map.ismapThachDau() || map.isMapLoiDai()|| map.ismapPk()) {
						map.getRegion(region).isFinish(this, false);
					}
					Char killer = CharManager.instance.getByCharID(ef.id_cPoison);
					if(killer==null){
						killer = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					onDie(this, 0, killer);
					map.getRegion(region).isFinish(this,false);
					sendMenuDie("bong chet char");
				} else {
					sendMessage(MessageCreator.createMsgUpdateMpHp(this,-ef.dam, 0, NameOptionItem.COLOR_ITEM_GREEN, "",
							"update char 2", -1));
					sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(this,-ef.dam, 0, NameOptionItem.COLOR_ITEM_GREEN, "",
							"update char 3", -1));
				}
			}
		}
		ef = hEffectServer.get(EffectManager.EFF_HOI_MP_HP);
		if (hp > 0 && (hp < getMaxHp() || (getMp() > 0 && getMp() < getMaxMp()))){
				boolean issend = false;
				ItemOption op = null;
				int hpp = 0, mpp = 0;
				if((ef != null || System.currentTimeMillis() - timeHoiHpMp >= 0)) {
					if (ef != null && ef.checkTimeRegenHpMpBySecond()) {
						op = hOptionsEff.get(NameOptionItem.HOI_SINH_LUC);
						if (op != null)
							hpp = op.getValue();
						op = hOptionsEff.get(NameOptionItem.HOI_NOI_LUC);
						if (op != null)
							mpp = op.getValue();
						if (hp < getMaxHp()) {
							addHp(hpp);
							issend = true;
						}
						if (getMp() < getMaxMp()) {
							addMp(mpp);
							issend = true;
						}
					}
					if (System.currentTimeMillis() - timeHoiHpMp >= 0) {
						op = hOptions.get(NameOptionItem.HOI_SINH_LUC);
						if (op != null)
							hpp += op.getValue();
						op = hOptions.get(NameOptionItem.HOI_NOI_LUC);
						if (op != null)
							mpp += op.getValue();
						if (hp < getMaxHp()) {
							addHp(hpp);
							issend = true;
						}
						if (getMp() < getMaxMp()) {
							addMp(mpp);
							issend = true;
						}
						timeHoiHpMp = System.currentTimeMillis() + 1000;
					}
				}
				if(System.currentTimeMillis()-coolDown[coolDown.length-2]>=0){
					op = hOptions.get(NameOptionItem.HOI_HP_PC);// hoi theo %
					if (op != null)
						hpp = getMaxHp()*op.getValue()/PC_DIV;
					op = hOptions.get(NameOptionItem.HOI_MP_PC);// hoi theo %
					if (op != null)
						mpp =  getMaxMp()*op.getValue()/PC_DIV;
					if (hp < getMaxHp()) {
						addHp(hpp);
						issend = true;
					}
					if (getMp() < getMaxMp()) {
						addMp(mpp);
						issend = true;
					}
					coolDown[coolDown.length-2]=System.currentTimeMillis()+4000;
				}
				if (issend) {
					sendToNearPlayer(MessageCreator.createMsgUpdateMpHp(this, hpp,
							mpp, NameOptionItem.COLOR_ITEM_WHITE, "",
							"update char 5", -1));
				}
		}
		updateEffect(this);
		addKhienKhangDonDanh();
		TangHinhUnder50();
		Region rg=map.getRegion(region);
		if(timedie>0&&System.currentTimeMillis()-timedie>=0){
			if(!map.ismapPk()||map.ismapPk()&&rg.isEnd()){
				Message m = new Message(CMD_SERVER.PLAYER_OUT);
				try {
					m.dos.writeShort(id);
				} catch (IOException e) {
				}
				try {
					map.removePLayer(this);
					sendPlayerExit(m);
				} catch (Exception e) {
					e.printStackTrace();
				}
//				Map.ALL_CHAR_BOT.remove(id);
				removeBotThachDau(this);
				notDie = false;
			}else {
				timedie=0;
				doComeHomeOrHs(false);
			}
		}
		
	}
	private SkillTemplate getSkillPerform(){
		SkillTemplate sk = SkillTemplate.getSkill(0,classID);
		for(byte idskill = 7; idskill > 0;idskill--){
			if(skill[idskill]>0){		
				SkillTemplate sk1=SkillTemplate.getSkill(idskill,classID);
				if(sk1!=null){
					if(!sk1.isSkillPassive()&&!isCoolDown(sk1.id)&&canUseSkill(idskill)){
						if(getMp()>sk1.getMpLost(getLevelSkill(idskill))){
							if(sk1.isSkillAttack()){
									return sk1;
							}else if(sk1.isSkillBuff()){
								if(isUseSkillBuff(idskill)){
									if(classID == HE_THUY && idskill == 5){
										if(hp <= getMaxHp()/3)
											return sk1;
									}
									return sk1;
								}
							}
						}
					}
				}
			}
		}
		return sk;
	}
	private void performSkill(){
		long now = System.currentTimeMillis();
		if(now - lastTimeSkillPresent > 0){
			SkillTemplate sk = getSkillPerform();
			if(canUseSkill(sk.id)){
				lastTimeSkillPresent = System.currentTimeMillis() + 1500;
				if(sk.isSkillBuff()){
					doBuff(sk);
				}else if(sk.isSkillAttack()){
					Region rg=map.getRegion(region);
					if(rg!=null&&rg.canAttack()&&!rg.isEnd())
						doAttack(sk);
				}				
			}
			
		}
	}
	@Override
	public Vector<LiveActor> getTarget(int range, int maxTarget) {
		Vector<LiveActor> targets = new Vector<LiveActor>();
//		if(target!=null)
//			targets.add(target);
		for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
			if (targets.size() < maxTarget) {
				Char c = map.getAllPlayerInRegion(region).get(i);
				if(c.isAvailable()&&!c.isDead&&c.hp>0&&!c.isCharBot())
					if (c.id != id && !c.isAdmin)
						if (near(c, range)) {
							targets.add(c);
						}
			}
		}
//		if (isKiller()) { // trang thai do sat
//			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
//				if (targets.size() < maxTarget) {
//					LiveActor c = map.getAllPlayerInRegion(region).get(i);
//					if(c.isAvailable()&&!c.isDead&&c.hp>0)
//						if (near(c, range) && c.id != id)
//							targets.add(c);
//				}
//			}
//		} else if (getTypePk() == -1) { // trang thai binh thuong
//			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
//				if (targets.size() < maxTarget) {
//					Char c = map.getAllPlayerInRegion(region).get(i);
//					if(c.isAvailable()&&!c.isDead&&c.hp>0)
//						if (c.id != id)
//							if (near(c, range)) {
//								targets.add(c);
//							}
//				}
//			}
//		} else { // trang thai co
//			for (int i = 0; i < map.getAllPlayerInRegion(region).size(); i++) {
//				if (targets.size() < maxTarget) {
//					Char c = map.getAllPlayerInRegion(region).get(i);
//					if(c.isAvailable())
//						if (near(c, range)
//								&& (getTypePk() != c.getTypePk() || c.isKiller()) && c.id != id)
//							targets.add(c);
//				}
//			}
//		}
	
		return targets;
	}
	private void doAttack(SkillTemplate skill){
		try {
			isInvisible = false;
			Vector<LiveActor>alltarget=new Vector<LiveActor>();
			Vector<Integer>allDamTarget=new Vector<Integer>();
			int backDam=0;
			Vector<LiveActor>allPlayerDie=new Vector<LiveActor>();
			LiveActor charBackDame = null;
			Vector<LiveActor> vtarget = getTarget(skill.range, skill.getTotalTarget(this,getLevelSkill(skill.id)));
			if(isCuop()){
				if(target!=null&&target.isMonsterVantieu()){
					vtarget.removeAllElements();
					vtarget.add(target);
				}
			}
			for(int i=0;i<vtarget.size();i++){
				LiveActor muctieu=(Char) vtarget.get(i);	
				if(muctieu==null){
					muctieu= Map.ALL_CHAR_BOT.get(id);
					if(muctieu==null){
						continue;
					}
				}
				if(!muctieu.map.equals(map)||muctieu.id==id||muctieu.hp<=0){
					continue;
				}
				if(muctieu.cat==CAT_PLAYER){
					if(!canAttackPlayer((Char)muctieu)){
						continue;
					}
				}
				if(!inRangeSkill(skill.id, muctieu)){
					continue;
				}
				byte idEff=0;
				int dam=attackDam(muctieu, skill.id, idEff);
				boolean isCrit=havecrit(muctieu);
				if(isCrit){
					long pcCrit=getCritical(muctieu);
					dam+=dam*pcCrit/Char.PC_DIV;
				}
				dam += BonusSpecialHit(dam, muctieu);
				dam += Skill5X(dam,muctieu);
				if(muctieu.haveBackDam()){
					long pc=muctieu.getBackDam();
					backDam+=(int)(dam*pc/Char.PC_DIV);
					charBackDame = muctieu;
				}
				dam -= muctieu.subAttacked(dam,this);
				alltarget.add(muctieu);
				allDamTarget.add(dam);
				muctieu.hp-=dam;
//				System.out.println(muctieu.getName()+" bi tan cong voi dam : "+dam);
				if(muctieu.hp<=0){
					allPlayerDie.add(muctieu);
					map.getRegion(region).isFinish(muctieu, false);
					//add emoji
					if(map.getRegion(region).sendEmojiDie()){
						short idEmoji[] = {103,106};
						EffectManager emoji = new EffectManager();
						emoji.id = idEmoji[Map.r.nextInt(idEmoji.length)];
						emoji.timeExist = System.currentTimeMillis()+ 3000;
						emoji.type = EffectManager.TYPE_AT_ACTOR;
						emoji.idActor = id;
						emoji.x = x;
						emoji.y = y;
						emoji.cat = cat;
						emoji.paintTop=1;
						Message mm = MessageCreator.createMsgDynamicNewEffect(emoji.id, emoji.getTimeExist(), emoji.type, emoji.idActor, emoji.x, emoji.y, emoji.cat, emoji.paintTop,"botthachdau4");
						sendToNearPlayer(mm);
					}
				}else
					checkEffectAttack(muctieu, SkillTemplate.getSkill(skill.id, classID),dam);
			}
			if(checkThienNgoaiLuuTinh()){
				doThienNgoaiLuuTinh();
			}
			subHit();
			subMp(skill.getMpLost(getLevelSkill(skill.id)));
			setCoolDown(skill.id);
			skill5X = false;
			subHitSkill5X(skill);
			if(getMp()<0)
				setMp(0);
			Message m = new Message(CMD_SERVER.PLAYER_ATTACK_PLAYER);
			m.dos.writeShort(id); // A
			m.dos.writeByte(skill.id); // skill id
			m.dos.writeByte(alltarget.size());
			for(int i=0;i<alltarget.size();i++){
				m.dos.writeShort(alltarget.get(i).id); //
				m.dos.writeInt(allDamTarget.get(i)); // HP mat di
				m.dos.writeInt(alltarget.get(i).hp); // HP con lai
				alltarget.get(i).setThucDay();
			}
			m.dos.writeInt(hp);
			m.dos.writeInt(getMp());
			byte ideff=0;
			m.dos.writeByte(ideff);// ideff
			sendToNearPlayer(m);
			if(backDam>0){
				hp-=backDam;
				if(hp<=0){
					hp=0;
					onDie(this, 0,charBackDame);
					map.getRegion(region).isFinish(this,false);
				}
			}
			for(int i=0;i<allPlayerDie.size();i++){
				allPlayerDie.get(i).onDie(allPlayerDie.get(i), 100,this);
				allPlayerDie.get(i).sendMenuDie("map doattack player giet 2");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void doBuff(SkillTemplate skill){
		try {
			sendToNearPlayer(MessageCreator.createMsgBuffEffect(id,skill.id));
			subMp(skill.getMpLost(getLevelSkill(skill.id)/*skill[idSkillBuff]*/));
			if(getMp()<0)
				setMp(0);
			sendMessage(MessageCreator.createMsgUpdateMpHp(this, 0, 0, 0, "","",-1));
			if(skill.idEffBuff>-1){
				EffectManager eff = new EffectManager();
				eff.id = skill.idEffBuff;
				eff.timeExist = System.currentTimeMillis()+ skill.timeLive[getLevelSkill(skill.id)-1];
				eff.type = EffectManager.TYPE_AT_ACTOR;
				eff.idActor = id;
				eff.x = x;
				eff.y = y;
				eff.cat = cat;
				doAddEffect(eff,skill,0);
				Message m = MessageCreator.createMsgDynamicNewEffect(eff.id, eff.getTimeExist(), eff.type, eff.idActor, eff.x, eff.y, eff.cat, eff.paintTop,"botthachdau5");
				sendToNearPlayer(m);
			}			
		} catch (Exception e) {
			e.printStackTrace();
		}
	
	}
	
	@Override
	public void subUpdate() {
		if(isDead)
			return;
		if(target!=null&&(target.isDead||target.hp<0)){
			target=null;
		}
		Vector<LiveActor> muctieu = new Vector<LiveActor>();
		muctieu = getTarget(200, 10);
		if (target == null) {
			move();
			if(muctieu.size()>0)
				target = muctieu.get(Map.r.nextInt(muctieu.size()));
		} else {
			if(target.isMonsterVantieu()){
				if (target.hp > 0 && Map.abs(target.x - x) < 100 && Map.abs(target.y - y) < 100) {
					if (target.hp > 0) {
						move();
						performSkill();
					}
				} else {
					move();
				}
			}else{
				if (target.getSession() == null || (target.getSession() != null && target.getSession().exit)) {
					target = null;
					return;
				}
				if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
						|| target.hp <= 0)) {
					target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
					target = null;
					x = xfirst;
					y = yfirst;
					return;
				}
				if (target.hp > 0 && Map.abs(target.x - x) < 100 && Map.abs(target.y - y) < 100) {
					if (target.hp > 0) {
						move();
						performSkill();
					}
				} else {
					move();
				}
			}
		}
	}
	public void move() {
		if(!canMove())
			return;
		boolean issendmove=false;
		long now = System.currentTimeMillis();
		if (now - timeMove > 250) {
			timeMove = now;
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 50){
					if (x < target.x) {
						xx = x + 48;
					} else {
						xx = x - 48;
					}
				}
				if (Math.abs(y - target.y) > 50){
					if (y < target.y)
						yy = y + 48;
					else
						yy = y - 48;
				}
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				} else {
					if(x < target.x)
						x = target.x + 32;
					else
						x = target.x - 32;
					if(y  < target.y)
						y = target.y + 32;
					else y = target.y - 32;
				}
				issendmove=true;
			} else {
				int pos[]=findPos();
				/*int xx = x + Map.r.nextInt() % 32;
				int yy = y + Map.r.nextInt() % 32;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;
				} else {
					if (xx < x)
						xx = x + Math.abs(x - xx) + 32;
					else
						xx = x - Math.abs(x - xx) - 32;

					if (yy < y)
						yy = y + Math.abs(y - yy) + 32;
					else
						yy = y - Math.abs(y - yy) - 32;
					if(xx <= 0)
						xx = x;
					if(xx > map.w * 16)
						xx = x;
					if(yy <= 0 )
						yy = y;
					if(yy > map.h * 16)
						yy = y;
					if (!canMove(xx, yy)) {
						x = xx;
						y = yy;
					} else {
						x = xfirst;
						y = yfirst;
					}
				}*/
				if(x!=pos[0]||y!=pos[1])
					issendmove=true;
				x=pos[0];
				y=pos[1];
				if(Map.abs(x - xfirst) > 160 && Map.abs(y - yfirst)>160){
					x = xfirst;
					y = yfirst;
				}
			}
			if (!isInvisible&&issendmove){
				sendToNearPlayer(writeActorPos(this, this));
			}
			EffectManager eff = hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU);
			if (eff != null) {
				hp -= eff.damEff;
				sendMessage(MessageCreator.createMsgUpdateMpHp(this,
						-eff.damEff, 0, NameOptionItem.COLOR_ITEM_YELLOW, "","", -1));
				if (hp <= 0) {
					hp = 0;
					Char killer = CharManager.instance.getCharByCharDbID(eff.idAttacker);
					if(killer==null){
						killer=CharManager.instance.getCharByCharDbIDOut(eff.idAttacker);
					}
					onDie(killer, 0, killer);
				}
			}
		}
	}
	public int[] findPos(){
		// 0- len, 1- len trai, 2 trai, 3- xuong trai, 4- xuong, 5-xuong phai, 6- phai, 7- len phai
		int result[]={x,y};
		int d[]={0,1,2,3,4,5,6,7,8,9,9,9,9,9,9,9,9};
		int dir=d[Map.r.nextInt(d.length)];
		if(dir==9)
			return result;
		int xx=0,yy=0;
		if(dir==0){
			for(int i=0;i<32;i+=7){
				if(!canMove(x, y-yy-7))
					yy+=7;
				else break;
			}
			if(yy>=25)
				return new int[]{x,y-yy};
			else{
				int a[]={2,3,4,5,6};
				dir=a[Map.r.nextInt(a.length)];
			}
		}
		if(dir==1){
			for(int i=0;i<32;i+=7){
				if(!canMove(x, y-yy-7))
					yy+=7;
				else break;
			}
			for(int i=0;i<32;i+=7){
				if(!canMove(x+xx+7, y))
					xx+=7;
				else break;
			}
			if(yy>=25||xx>=25)
				return new int[]{x+xx,y-yy};
			else{
				int a[]={3,4,5,6,7};
				dir=a[Map.r.nextInt(a.length)];
			}
		}
		if(dir==2){
			for(int i=0;i<32;i+=7){
				if(!canMove(x+xx+7, y))
					xx+=7;
				else break;
			}
			if(xx>=25)
				return new int[]{x+xx,y};
			else{
				int a[]={3,4,5,6,7};
				dir=a[Map.r.nextInt(a.length)];
			}
		}
		if(dir==3){
			for(int i=0;i<32;i+=7){
				if(!canMove(x, y+yy+7))
					yy+=7;
				else break;
			}
			for(int i=0;i<32;i+=7){
				if(!canMove(x+xx+7, y))
					xx+=7;
				else break;
			}
			if(yy>=25||xx>=25)
				return new int[]{x+xx,y+yy};
			else{
				int a[]={4,5,6,7};
				dir=a[Map.r.nextInt(a.length)];
			}
		}
		if(dir==4){
			for(int i=0;i<32;i+=7){
				if(!canMove(x, y+yy+7))
					yy+=7;
				else break;
			}
			if(yy>=25)
				return new int[]{x,y+yy};
			else{
				int a[]={5,6,7};
				dir=a[Map.r.nextInt(a.length)];
			}
		}
		if(dir==5){
			for(int i=0;i<32;i+=7){
				if(!canMove(x, y+yy+7))
					yy+=7;
				else break;
			}
			for(int i=0;i<32;i+=7){
				if(canMove(x-xx-7, y))
					xx+=7;
				else break;
			}
			if(yy>=25||xx>=25)
				return new int[]{x-xx,y+yy};
			else{
				int a[]={6,7};
				dir=a[Map.r.nextInt(a.length)];
			}
		}
		if(dir==6){
			for(int i=0;i<32;i+=7){
				if(!canMove(x-xx-7, y))
					xx+=7;
				else break;
			}
			if(xx>=25)
				return new int[]{x-xx,y};
		}
		if(dir==7){
			for(int i=0;i<32;i+=7){
				if(!canMove(x, y-yy-7))
					yy+=7;
				else break;
			}
			for(int i=0;i<32;i+=7){
				if(!canMove(x-xx-7, y))
					xx+=7;
				else break;
			}
			if(yy>=25||xx>=25)
				return new int[]{x-xx,y-yy};
			
		}
		return result;
	}
	long timedie;
	@Override
	public void countKillMonster(boolean count) {
	}
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		try {
			all_char_poison.removeAllElements();
			Char p = null;/* (Char)actor; */
			if (killer != null && !killer.isMonter()) {
				p = (Char) killer;
			}
			isDead = true;
			hp = 0;
			Boc_pha_when_Die();
			Message m = new Message(CMD_SERVER.ACTOR_DIE);
			m.dos.writeShort(id);
			m.dos.writeByte(cat);
			if (map != null) {
				map.sendAllPlayerInRegion(m, region);
			}
			removeAllEff();
//			CharManager.instance.remove(this);
		} catch (Exception e) {
			e.printStackTrace();
		}
		timedie=System.currentTimeMillis()+5000;
		if(owner!=null){
			owner.removeMonsterMinion(this);
			owner = null;
		}
	}
	@Override
	public void sendMessage(Message m) {
	}
	@Override
	public boolean isCharBot() {
		return true;
	}
	public boolean canMove(int x, int y) {
		try {
			return (((map.type[(y >> 4) * map.w + (x >> 4)] & 2) == 2)/* && (target == null)*/);
		} catch (Exception e) {

		}
		return false;
	}
	public void setOwner(LiveActor owner) {
		this.owner = owner;
	}
	boolean isBotAlive(){
		if(timeLive > 0 && timeLive - System.currentTimeMillis() <= 0)
			return false;
		return true;
	}
	public boolean isCuop(){
		return isCuop;
	}
	@Override
	public boolean isBotThachDau() {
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
