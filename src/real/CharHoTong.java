package real;

import io.Message;
import io.Session;

import java.io.IOException;
import java.util.Collection;
import java.util.Vector;

import util.Util5L;
import data.CharCongThanh;
import data.Database;
import data.Item;
import data.ItemOption;
import data.ItemTemplate;
import data.NameOptionItem;
import data.QuestTemplate;
import data.Text;

public class CharHoTong extends Char {
	
	public CharHoTong(Session s) {
		super(s);
	}
	long lastTimeMove = 0;
	byte speed = 1;
	short moveDelay = 400;
	@Override
	public void update() {
		EffectManager ef=null;
		if(owner!=null&&(owner.getSession()==null||((Char)owner).exit)){
			owner=null;
		}
		if(isTrungDoc()){
			ef=hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if(ef!=null&&ef.checkTimeTrungdocBySecond()){
				subHp(ef.damEff);
				if(hp<=0){
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p!=null&&p.mapID==map.mapId&&p.region==region){
						onDie(p, 0,p);
					}else onDie(null, 0,null);
						all_char_poison.removeAllElements();
				}else{
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0, NameOptionItem.COLOR_ITEM_GREEN, "","mons 2",-1),region);
				}
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				subHp(ef.dam);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2",-1), region);
				}
			}
		}
		effectDiChuyenMatMau();
		updateEffect(this);
		move();
	}
	@Override
	public synchronized void onDie(LiveActor actor, int reason, LiveActor killer) {
		if(!isDead){
			isDead = true;
			all_char_poison.removeAllElements();
			removeAllEff();
			owner.sendMessage(MessageCreator.createServerNotifyWhite("Hộ tống thất bại"));
			bienmat(0);
		}
	}
	byte count=0;
	public void move() {
		long now = System.currentTimeMillis();
		moved = false;
		if (now - lastTimeMove > moveDelay) {
			int xx=x,yy=y;
			if(owner!=null&&Map.inRangeActor(this, owner,100)){
				while(count<30){
	        		count++;
	        		boolean canmove=false;
	        		if (Math.abs(x-owner.x)>24){
	        			if (x>owner.x){
	        				xx-=(1*speed);
	        				if(map.canMove(xx, yy)){
//	        					continue;
	        					canmove=true;
	        				}else{
	        					xx+=(1*speed);
	        				}
	        			}
	        			else{
	        				xx+=(1*speed);
	        				if(map.canMove(xx, yy)){
	        					canmove=true;
//	        					continue;
	        				}else{
	        					xx-=(1*speed);
	        				}
	        			}
	        		}
	        		if (Math.abs(y-owner.y)>24){
	        			if (y>owner.y){
	        				yy-=(1*speed);
	        				if(map.canMove(xx, yy)){
	        					canmove=true;
//	        					continue;
	        				}else{
	        					yy+=(1*speed);
	        				}
	        			}
	        			else{
	        				yy+=(1*speed);
	        				if(map.canMove(xx, yy)){
	        					canmove=true;
	        				}else{
	        					yy-=(1*speed);
	        				}
	        			}
	        		}
	        		if(canmove)
	        			continue;
	        		count=30;
	        		break;
	        	}
			}
			if(count>=30){
				if(x!=xx||y!=yy){
					x=xx;
					y=yy;
					map.sendAllPlayerInRegion(Char.writeActorPos(null, this), region);
				}
				count=0;
			}
			doAttractMonster();
			lastTimeMove = now;
			moved = true;
		}
	}
	private void doAttractMonster(){
		Collection<LiveActor> listmonster = map.getAllMonsterInRegion(region).values();
		for(LiveActor m : listmonster){
			if(m.getTarget()==null&&near(m, 64)){
				m.setTarget(this);
			}
		}
	}
	@Override
	public int getTimeReborn() {
		return -1;
	}
	@Override
	public int getTimeLive() {
		return -1;
	}
	@Override
	public int getOwnerID() {
		return owner.id;
	}
	@Override
	public void bienmat(int reason) {
		Char.H_MONSTER_HO_TONG.remove(id);
		Char.V_MONSTER_HO_TONG.remove(this);
		String text = "ly do: ";
		if(reason == 0)
			text += " bi danh chet";
		else if(reason == 1)
			text += "thoat game";
		Database.instance.saveOrtherLog("",owner.getName(),"ho tong duong tang that bai. "+text,"hotongdt");
		owner.typeGiaiCuuDT = -1;
		owner.setMonsterHoTong(null);
		if (map != null) {
			map.playerExit(this);
		}
/*		Char.H_MONSTER_HO_TONG.remove(id);
		Char.V_MONSTER_HO_TONG.remove(this);
		String text = "ly do: ";
		if(reason == 0)
			text += " bi danh chet";
		else if(reason == 1)
			text += "thoat game";
		Database.instance.saveOrtherLog("",owner.getName(),"ho tong duong tang that bai. "+text,"hotongdt");
		owner.typeGiaiCuuDT = -1;
		owner.setMonsterHoTong(null);
		try {
			map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
		} catch (IOException e) {
		}*/
	}
	public void effectDiChuyenMatMau() {
		if (isDiChuyenMatMau()) {
			EffectManager ef = hEffectServer.get(EffectManager.EFF_DI_CHUYEN_MAT_MAU);
			if (ef.checkTimeDiChuyenMatMauBySecond()) {
				subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(ef.idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.idAttacker);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0, this);
					else
						onDie(null, 0, this);
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}
			}
		}
	}
	public void initInfoCharHoTong(byte gender,byte classid,int lv,short idItemThoiTrang){
		userID = Map.USERID_CHARHOTONG;
		Map.USERID_CHARHOTONG++;
		id = (short) userID;
		if(Map.USERID_CHARHOTONG>=-8000)
			Map.USERID_CHARHOTONG=-16000;
		sinh_khi=(short)99;
		linh_khi=(short)99;
		suc_manh=(short)99;
		than_phap=(short)99;
		nhapmon=true;
		this.gender=gender;
		classID=classid;
		charname = "Đường Tăng ["+owner.getName()+"]";
		byte henguhanh[]={4,2,0,3,1};
		this.he=henguhanh[classID];
		lvDetail.setExp(LevelDetail.getXpFromLevel(lv), 0);
		byte skill[] = { 1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1 };
		this.skill=skill;
		setNgoaiHinh(idItemThoiTrang);
		calculateAttrib(false);
		hp=getMaxHp();
		setMp(getMaxMp());
		charDBID = userID;
	}
	private void setNgoaiHinh(short idItemTT){
		Item it = new Item(Map.All_ITEM_TEMPLATE.get(idItemTT));
		if(it!=null)
			allItem[Char.PLACE_WEARING][Char.POS_THOI_TRANG] = it;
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
	public boolean isCharHoTong() {
		return true;
	}
	public boolean isCharBot() {
		return true;
	}
}
