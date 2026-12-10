package real;

import io.CMD_SERVER;
import io.Message;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Hashtable;
import java.util.Vector;

import real.cmd.SkillTemplate;
import data.CharInfo;
import data.Database;
import data.Location;
import data.NameOptionItem;
import data.Text;
import data.TopInfo;

public class MapVuotAiHangDong extends Map {


	public Vector<Position>allPosMonster=new Vector<Position>();
	public MapVuotAiHangDong() {
	}

	public MapVuotAiHangDong(int idMap, int idMapLoad, String name) {
		this.nameMap = name;
		mapId = idMap;
		mapIDLoadMap = idMapLoad;
		ID_REGION=0;
		if (idMap != -1) {
			loadMap("data/mapserver/m" + idMapLoad, 0);
			loadMapClient("data/mapclient/m" + idMapLoad);
		}
//		createNewRegion(30, 0);
	}

	public MapVuotAiHangDong(int id, int magic_physic, int mapload, int nregion) {
		super(id, magic_physic, mapload, nregion);
	}
	public Hashtable<Short,LiveActor>getAllMonsterInRegion(int region){
		Region rg=getRegion(region);
		if(rg!=null)
			return rg.getAllMons();
		return new Hashtable<Short, LiveActor>();
	}
	@Override
	public boolean isMapVuotAiHangDong() {
		return true;
	}
	@Override
	public void run() {
	}
	public synchronized int createNewRegion(int level,int type){
		RegionVuotAiHangDong rg=new RegionVuotAiHangDong(this,ID_REGION);
		ID_REGION=(short)((ID_REGION+1)%32000);
//		rg.pointLeoRank=pointLeoRank;
//		rg.type=type;
		ALL_REGION.add(rg);
		loadMonster(rg,level);
		rg.isStart=true;
		return rg.idRegion;
	}
	static int idMonsterTemplate[]={11,19,64,111,148,145,160};// 3x,4x,5x,6x,7x,8x,9x
	static int MAXHP[]={42000,60000,89000,248000,500500,600500,725500};
	public void loadMonster(Region rg,int lv){
		int id=(lv-30)/10;
//		MonsterTemplate monsHp=monsterTemplates.get(idMonsterTemplate[id]);
		for(int k=0;k<allPosMonster.size();k++){// khu 6 la khu van tieu
			Monster mons = null;
			Position pos=allPosMonster.get(k);
			MonsterTemplate moTemplate =  monsterTemplates.get(pos.idMonsTemplate);
			mons = new MonsterVuotAiHangDong(this,moTemplate,pos.x*Map.size,pos.y*Map.size);
			mons.level = (short)lv;
			mons.setMaxHp(MAXHP[id]);
			
			mons.id = (short)k;
			mons.region=rg.idRegion;
			rg.addMonster(mons.id, mons);
		}
	}
	public void loadMap(String filename,int magic_physic) {
		try {// do du lieu danh sach quai vat cho nay
			FileInputStream fis = new FileInputStream(filename);
			DataInputStream dis = new DataInputStream(fis);
			//short nMonster = dis.readShort();
			w=dis.readUnsignedByte();
			h=dis.readUnsignedByte();
			int idTile=dis.readUnsignedByte();
			int levelMonter = 0;
			int idmons=0;
			boolean stop=false;
			for (int i = 0; i < h; i++){
				for (int j = 0; j < w; j++) {
					int idtemplateMons = dis.readUnsignedByte();
					if(idtemplateMons!=255){
						idtemplateMons--;
						Position pos=new Position(j, i);
						pos.idMonsTemplate=idtemplateMons;
						if(mapId==ID_MAP_KHO_BAU){
							pos.idMonsTemplate=MonsterTemplate.ID_RUONG_BAU;
						}
						allPosMonster.add(pos);
					}
				}
			}
			int nlocaltion=dis.readByte();
			for(int i=0;i<nlocaltion;i++){
				int mapout=dis.readUnsignedByte();
				int x=dis.readUnsignedByte();
				int y=dis.readUnsignedByte();
				int ntilex=dis.readUnsignedByte();
				int ntiley=dis.readUnsignedByte();
				int tox=dis.readUnsignedByte();
				int toy=dis.readUnsignedByte();
				if(y<2)
					y=2;
				Location loca=new Location(mapout,tox,toy,x,y,ntilex,ntiley);
				localtionMap.add(loca);
				loca.w=w;
				loca.h=h;
			}
			try {
				int neff=dis.readByte();
				for(int i=0;i<neff;i++){
					DynamicEffMap eff=new DynamicEffMap();
					eff.x=dis.readByte();
					eff.y=dis.readByte();
					eff.id=(short)(dis.readByte()+158);
					eff.top_bottom=dis.readByte();
					allDynamicEff.add(eff);
				}
			} catch (Exception e) {
			}
			
			dis.close();
			fis.close();
			dis=null;
			fis=null;
		} catch (Exception e) {
			e.printStackTrace();
		} 
		loadMessageDynamicEff();
	}
	@Override
	public int initRegionThachDau(int indexList,int type) {
		return createNewRegion(indexList,type);
	}
	@Override
	public boolean playerJoin(Char player, int region) {
		if(player.map!=null){
			player.oldMapid=(short)player.map.mapId;
			player.oldX=(short)(player.x/16);
			player.oldY=(short)(player.y/16);
			if(player.map!=null){				
				player.map.playerExit(player);
			}
		}
		Region toregion = getRegion(region);
		player.region = region;
		player.map = this;
		player.mapID=this.mapId;
		toregion.playerJoin(player);	
		return true;
	}
	@Override
	public void removeRegion(Region rg) {
		ALL_REGION.remove(rg);
	}
	@Override
	public void removeRegion(int id) {
//		System.out.println("HUY REGION : "+id);
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==id){
				ALL_REGION.remove(i);
				break;
			}
		}
	}
	public void addPlayerMessage(Char p, Message message) {
		Region rg=getRegion(p.region);
		if(rg!=null)
			rg.addPlayerMessage(p, message);
//		if(p.region<ALL_REGION.size())
//			ALL_REGION.get(p.region).addPlayerMessage(p, message);
	}
	public Vector<Char>getAllPlayerInRegion(int region){
		Region rg=getRegion(region);
		if(rg!=null)
		return rg.getAllPlayer();
		return new Vector<Char>();
	}
	@Override
	public void move2Map(Char player, int x, int y, int mapID, int idRegion) {
		Map toMap = RealController.mapList.get(mapID);
		player.changeMapOk=false;
		if(toMap!=null){
			toMap.playerJoin(player,idRegion);
		}else{
			Map offlineMap = RealController.mapList.get(-1);
			offlineMap.playerJoin(player,-1);
		}
		player.nearChars.removeAllElements();
		player.nearMons.removeAllElements();
		player.mapID = mapID;
		player.x = x * Map.size;
		player.y = y * Map.size;
		player.moved = false;
		MessageCreator.createMapMessage(player);
		player.calculateAttrib(false);
		player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
	}
	public Region getRegion(int idRegion){
		for(int i=0;i<ALL_REGION.size();i++){
			if(ALL_REGION.get(i).idRegion==idRegion)
				return ALL_REGION.get(i);
		}
		return null;
	}
	@Override
	public boolean CanJoinRegion(int region, Char p) {
		Region rg =getRegion(region);
		if(rg==null){
			return false;
		}
//		if(p.isAdmin)
//			return true;
		return true;
	}
	@Override
	public void playerExit(Char p) {
		Message m = new Message(CMD_SERVER.PLAYER_OUT);
		try {
			m.dos.writeShort(p.id);
		} catch (IOException e) {
		}
		// thong bao cho party la user out
		int kk=1;
		if(kk!=-1){
			try {
				removePLayer(p);
				p.sendPlayerExit(m);
			} catch (Exception e) {
				e.printStackTrace();
				System.out.println("LOI REMOVE PLAYER KHOI MAP : "+p.region+ " map "+ p.map.mapId);
			}
		}
	}
	@Override
	public void removePLayer(Char player) {
		Region rg=getRegion(player.region);
		if(rg!=null)
			rg.removePlayer(player);
	}
	@Override
	public void doChangeMapOK(Char player, Message message) {
		player.changeMapOk=true;
		senddynamic_NPC(player);
		if(!player.getSession().isJ2ME()){
			for(int i=0;i<msgDynamicEff.size();i++){
				player.sendMessage(msgDynamicEff.get(i));
			}
		}
//		player.sendMessage(MessageCreator.createMainCharInfoMessage(player));
		if(mapId==ID_MAP_KHO_BAU){
			player.timeVuotAiHangDong=System.currentTimeMillis()+3*60000;
			CharInfo cinfo = TopInfo.ALL_CHAR.get(player.charDBID);
			if(cinfo!=null){
				cinfo.timeVuotAiHangDong=0;
			}
			RegionVuotAiHangDong rg=(RegionVuotAiHangDong)getRegion(player.region);
			rg.timeStart=System.currentTimeMillis()+3*60000;
			player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.VE_LANG,player.getTimeVuotAiHangDong(), -1, Char.ID_COUNT_DOWN_PB,1,-1));
		}
		player.sendMessage(MessageCreator.createMsgTimeCountdown(Text.TRUY_TIM_KHO_BAU,player.getTimeVuotAiHangDong(), -1, Char.TRUY_TIM_KHO_BAU,1,-1));
		player.map.doSendAllChar2NewChar(player);
	}
	@Override
	public void doAttackPlayer(Char p, Message msg) {
		try {
			byte size=msg.dis.readByte();
			int skill=msg.dis.readByte();
			SkillTemplate sk=SkillTemplate.getSkill(skill, p.classID);
			if(sk==null||!sk.isSkillAttack())
				return;
			if(p.getMp()<sk.getMpLost(p.getLevelSkill(skill))){
				return;
			}
			if(System.currentTimeMillis()-p.lastTimeSkillPresent<0)
				return;
			if(!p.canUseSkill(skill))
				return;
			
			if(p.name_char_PK==null||p.name_char_PK.equals(""))
				return;
			if(!p.map.getRegion(p.region).canAttack()){
				return;
			}
			p.setHienHinh();
			p.lastTimeSkillPresent=System.currentTimeMillis()+Char.TIME_DELAY_PRESENT_SKILL[p.classID];
			Vector<LiveActor>alltarget=new Vector<LiveActor>();
			Vector<Integer>allDamTarget=new Vector<Integer>();
			int backDam=0;
			boolean haveSatLuc=p.checkAtkSatLuc();
			for(int i=0;i<size;i++){
				short id=msg.dis.readShort();
				Char target=ALL_CHAR_BOT.get(id);//getPlayerByID(id);
				if(target==null){
//					target=ALL_CHAR_BOT.get(id);
//					if(target==null)
					continue;
				}
//				System.out.println("TAN CONG "+id+" > "+target);
				if(!target.map.equals(p.map)||target.id==p.id||target.hp<=0)
					continue;
				if(!p.canAttackPlayer(target)){
//					System.out.println("KHONG CHO DANH ");
					continue;
				}
				if(!p.inRangeSkill(skill, target)){
//					System.out.println(abs(p.x-target.x)+" > "+abs(p.y-target.y));
//					System.out.println("NGOAI RANGE "+SkillTemplate.getSkill(skill, p.classID).range);
					continue;
				}
				byte idEff=0;
				int dam=p.attackDam(target, skill, idEff);
				int damSatLuc=0;
				if(haveSatLuc)
				damSatLuc=p.getDamSatLuc(target);
				boolean isCrit=p.havecrit(target);
				if(isCrit){
					long pcCrit=p.getCritical(target);
					dam+=dam*pcCrit/Char.PC_DIV;
					p.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.CRIT,"mapthachdau1",EffectManager.ID_TEXT_CHIMANG));
//					continue;
				}
				dam += p.BonusSpecialHit(dam, target);
				dam += p.Skill5X(dam,target);
				if(target.haveBackDam()){
					long pc=target.getBackDam();
					backDam+=(int)(dam*pc/Char.PC_DIV);
					long pcBaoHo=p.getPcBaoHo();
					if(pcBaoHo>0){
						backDam-=(backDam*pcBaoHo/Char.PC_DIV);
					}
					int mpchuyen=p.getMpChuyenHoaFromDam(backDam);
					backDam-=mpchuyen;
					p.subMp(mpchuyen);
				}
				dam -= target.subAttacked(dam,p);
				dam+=damSatLuc;
				alltarget.add(target);
				allDamTarget.add(dam);
				target.hp-=dam;
				if(target.hp<=0){
					target.onDie(target, 0,p);
					getRegion(target.region).isFinish(target,false);
				}else {
					p.checkEffectAttack(target, SkillTemplate.getSkill(skill, p.classID),dam);
				}
			}
			if(p.checkThienNgoaiLuuTinh()){
				p.doThienNgoaiLuuTinh();
			}
			p.subHit();
			p.subMp(sk.getMpLost(p.getLevelSkill(skill)));
			if(p.getMp()<0)
				p.setMp(0);
			p.skill5X = false;
			p.subHitSkill5X(sk);
			Message m = new Message(CMD_SERVER.PLAYER_ATTACK_PLAYER);
			m.dos.writeShort(p.id); // A
			m.dos.writeByte(skill); // skill id
			m.dos.writeByte(alltarget.size());
			for(int i=0;i<alltarget.size();i++){
				m.dos.writeShort(alltarget.get(i).id); //
				m.dos.writeInt(allDamTarget.get(i)); // HP mat di
				m.dos.writeInt(alltarget.get(i).hp); // HP con lai		
				alltarget.get(i).setThucDay();
			}
//			////hp voi mp thang danh
			m.dos.writeInt(p.hp);
			m.dos.writeInt(p.getMp());
			m.dos.writeByte(0);// mau dam bay len
			p.sendMessage(m);
			p.sendToNearPlayer(m);
			
			if(backDam>0){
				p.sendMessage(MessageCreator.createMsgUpdateMpHp(p, backDam, 0,NameOptionItem.COLOR_TEXT_FLY_YELLOW,Text.PHAN_DON,"",EffectManager.ID_TEXT_PHAN_DON));
				p.hp-=backDam;
				if(p.hp<=0){
					p.hp=0;
					p.onDie(p, 0,p);
					getRegion(p.region).isFinish(p,false);
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Override
	protected void doComeHomeWhenDie(Char player, Message msg) {
		try {
		} catch (Exception e) {
		}
	}
	@Override
	public boolean ismapPk() {
		return true;
	}

}
