package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Hashtable;
import java.util.Vector;

import util.Util5L;
import data.Item;
import data.NameOptionItem;
import data.Text;

public class MonsterVantieu extends Monster {
	public int charDbid=0;
	public long timeVanTieu=0;// thoi gian van tieu
	public byte typeTieu=0;// 0- tieu thuong, 1- trung cap, 2- vip
	public byte color_flag=0;
	public int idNpc;
	public boolean isBaoHiem=false,isFinish=false,isTimeOut=false;
	public byte hpUse=0,x2_x3=0;
	public String namemaster="",listvanTieu="";
	public int idClan=-1;
	public long timeTanTrung=0,timeSetExp=0;
	String nameTieu="";
	Hashtable<Integer, String>listMap=new Hashtable<Integer, String>();
	public Vector<CharVanTieu>charvantieu=new Vector<CharVanTieu>();// danh sach ng tham gia van tieu bang
	public MonsterVantieu() {
	}

	public MonsterVantieu(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
	}
	
	public MonsterVantieu(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
		moveDelay=250;
		timeVanTieu=System.currentTimeMillis()+30*60000;//30p
		speed=1;
		if(template.id==177){
			maxhp=1000000;
			hp=maxhp;
		}else if(template.id==178){
			maxhp=2000000;
			hp=maxhp;
		}else if(template.id==179){
			maxhp=3000000;
			hp=maxhp;
		}
	}

	@Override
	public int getMaxHp() {
		if(idTemplate==177){
			maxhp=1000000;
		}else if(idTemplate==178){
			maxhp=2000000;
		}else if(idTemplate==179){
			maxhp=3000000;
		}
		return maxhp;
	}
	@Override
	public int getHp() {
		return hp;
	}
	
	@Override
	public void update() {
		if(System.currentTimeMillis()-timeUpSpeed>=0)
			speed=1;
		EffectManager ef=null;
		if(target!=null&&(target.getSession()==null||((Char)target).exit)){
			target=null;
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
//					System.out.println("chet vi bi trung doc: ");
					if(p!=null&&p.mapID==map.mapId&&p.region==region){
//						System.out.println("char giet doc: "+p.charname);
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
		if(System.currentTimeMillis()-timeVanTieu>=0&&!isDead&&!isFinish){
			isTimeOut=true;
			onDie(null, 0, null);
		}else{
			boolean t=System.currentTimeMillis()-timeSetExp>=0&&timeSetExp>0;
//			System.out.println("so luong thanh vien tham gia van tieu: "+charvantieu.size());
			for(int i=0;i<charvantieu.size();i++){
				if(!map.isMapThuongHoi()){
					CharVanTieu c=charvantieu.get(i);
					Char cc=CharManager.instance.getCharByCharDbID(c.chardbid);
					if(System.currentTimeMillis()-timeTanTrung<0){
//						System.out.println("chuan bi kiem tra: "+cc);
						if(cc!=null){
//							System.out.println("tinh thoi gian bao tieu cho "+cc.charname);
							c.checkTimeDiTheo(inRange(cc, 160)&&cc.region==region&&cc.mapID==map.mapId);// tinh thoi gian tham gia bao tieu
							cc.sendInfoTimeCountDown(Text.BAO_TIEU+": "+(Util5L.converSecon2hours((int)c.time/1000)),Char.ID_TIME_BAO_TIEU,(int)c.time/1000, 0, -1);
						}else{
							c.checkTimeDiTheo(false);
						}
					}else{
						c.checkTimeDiTheo(false);// het gio
					}
					if(t){
						if(System.currentTimeMillis()-timeTanTrung>=0){
							timeSetExp=0;
						}else{
							timeSetExp=System.currentTimeMillis()+60000;
						}
//						System.out.println("");
						try {
							if(cc!=null&&inRange(cc, 160)&&cc.region==region&&cc.mapID==map.mapId){
//								System.out.println("add exp cho "+cc.charname);
								Map.addXPForCharNoItem(cc, 200000, false);
							}
						} catch (Exception e) {
						}
					}
				}
			}
		}
	}
	byte count=0;
	public void move() {
		long now = System.currentTimeMillis();
		moved = false;
		if (now - lastTimeMove > moveDelay) {
			int xx=x,yy=y;
			if(target!=null&&Map.inRangeActor(this, target, 90*speed)){
				while(count<30){
	        		count++;
	        		boolean canmove=false;
	        		if (Math.abs(x-target.x)>24){
	        			if (x>target.x){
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
	        		if (Math.abs(y-target.y)>24){
	        			if (y>target.y){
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
//	        					continue;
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
			default_x=x;
			default_y=y;
			lastTimeMove = now;
			moved = true;
		}
	}
	/**
	 * actor: killer 
	 * 
	 */
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			try {
				Char p = null;
				if(actor!=null)
					p=((Char) actor);
				if (isDead) {
					if (p != null) {
						p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
					}
					Char.removeMonsTerVantieu(this);
					return;
				}
				isDead=true;
				Char pp=CharManager.instance.getCharByCharDbID(charDbid);
				if(pp!=null){
					if(!isFinish){
						pp.sendMessage(MessageCreator.createServerNotifyWhite(Text.VAN_TIEU_THAT_BAI));
					}
					if(isTimeOut){
						pp.doVanTieuThatBai(idClan>-1?1:0);
					}
				}
				if(!isFinish&&!isTimeOut){
					if(idClan==-1)
						Char.doGiftCuopTieuCaNhan(pp, killer!=null?(Char)killer:null, isBaoHiem, this);
					else {
						// tao ra ruong bi cuop tieu cho nay
						if(idClan>-1){
							MonsterCatcher mt = new MonsterCatcher(map, Map.monsterTemplates.get(MonsterTemplate.ID_RUONG_VAN_TIEU), x, y);
							mt.region = region;
							mt.id = map.getRegion(region).genIDBoss();
							mt.hitDie = mt.maxhitDie = 100;
							mt.timeExist=System.currentTimeMillis()+70000;// ton tai trong 65s
							mt.colorRuong=(byte)getColorRuong();
							mt.idClan=idClan;
							map.getRegion(region).addMonster(mt.id, mt);
							for(int i=0;i<charvantieu.size();i++){
								charvantieu.get(i).isFinish=false;
							}
							getClan().charvantieu=charvantieu;
							
//							System.out.println("tao ruong van tieu cho nay ne: monstervantieu ondie");
							/*mt.region = region;
							mt.id = Map.ID_REAL_PET;
							mt.hp = 1;
							p.sendMessage(Char.writeActorPos(p, mt));
							map.createMsgMonsterInfo(mt, p);
							Map.sendMsgAllCharServer(MessageCreator.createServerNotifyYellow(p.charname+" vừa phát hiện ra "+mt.getName()));*/
						}
					}
				}
				
				
				
				
				Message m = new Message(CMD_SERVER.MONSTER_DIE);
				m.dos.writeShort(p.id); // A
				m.dos.writeShort(this.id); // B
				if (map != null)
					map.sendAllPlayerInRegion(m, p.region);
				Char.removeMonsTerVantieu(this);
			} catch (Exception e) {
			}
		}
	}
	public boolean isFinish(){
		return System.currentTimeMillis()-timeVanTieu>=0||isDead||isFinish;
	}
	@Override
	public boolean isMonsterVantieu() {
		return true;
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
		return charDbid;
	}
	@Override
	public int getTypePk() {
		return color_flag;
	}
	public int getLoaiTieu(){
		if(idTemplate==178)
			return 1;
		if(idTemplate==179)
			return 2;
		return 0;
	}
	public int getXTieu(){// tieu thuong, trung cap hay cao cap
		if(idTemplate==178)
			return 2;
		if(idTemplate==179)
			return 4;
		return 1;
	}
	public int getColorRuong(){
		if(idTemplate==178)
			return Item.COLOR_BLUE;
		if(idTemplate==179)
			return Item.COLOR_YELLOW;
		return 0;
	}
	@Override
	public int getDyPaintPk() {
		return -20;
	}
	@Override
	public String getNameTieu() {
		return nameTieu;
	}
	@Override
	public void setNameTieu(String name) {
		nameTieu=name;
	}
	@Override
	public void doChangeMapOk() {
		if(listMap.get(map.mapId)==null){
			timeSetExp=System.currentTimeMillis()+60000;
			timeTanTrung=System.currentTimeMillis()+3*60000;// co 3 phut de tinh thoi gian tan trung
			listMap.put(map.mapId, map.nameMap);
		}else{
			timeTanTrung=0;
		}
	}
	@Override
	public boolean canFocus(LiveActor p) {
		return super.canFocus(p);
	}
	long timeUpSpeed;
	public void doSumonCuop() {
	}
	@Override
	public long getTimeVanTieu() {
		return timeVanTieu;
	}
	public boolean canTangToc(){
		return x2_x3==0;
	}
	public boolean canUseHP(){
		return hpUse==0;
	}
	
	public void setSpeed(int speed){
		timeUpSpeed=System.currentTimeMillis()+60000;
		this.speed=(byte)speed;
	}
	public CharVanTieu checkMemVanTieu(Char p){
		for(int i=0;i<charvantieu.size();i++){
			if(charvantieu.get(i).chardbid==(p.charDBID))
				return charvantieu.get(i);
		}
		return null;
	}
	public boolean canJoinVanTieuClan(Char p){
		if(p.point_cong_hien>=120){
			for(int i=0;i<charvantieu.size();i++){
				if(charvantieu.get(i).chardbid==p.charDBID){
					return false;
				}
			}
			return true;
		}
		return false;
	}
	public boolean isBatTu(){
		for(int i=0;i<charvantieu.size();i++){
			Char p=CharManager.instance.getCharByCharDbID(charvantieu.get(i).chardbid);
			if(p!=null&&p.hp>0&&p.mapID==map.mapId){
				if(inRange(p, 160)){
					return true;
				}
			}
		}
		return false;
	}
	public boolean canBeAttack(Char pp){
//		if(pp.idClan==-1&&idClan>-1)
//			return false;
		if(map.mapId==Map.ID_MAP_DOI_TIEU_CA_NHAN&&idClan==-1){
//			System.out.println("monsvantieu ko danh dc 1");
			return false;
		}
		if(idClan>-1&&pp.idClan==idClan){
//			System.out.println("monsvantieu ko danh dc 2 "+idClan+" > "+pp.idClan);
			return false;
		}
		return true;
	}
	@Override
	public Clan getClan() {
		return Clan.ALL_CLAN.get(idClan);
	}
}
