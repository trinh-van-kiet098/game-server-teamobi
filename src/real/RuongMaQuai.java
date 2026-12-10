package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Vector;

import data.Database;
import data.Text;

public class RuongMaQuai extends Monster {

	public RuongMaQuai() {
		// TODO Auto-generated constructor stub
	}

	public RuongMaQuai(Map mapLiveIn, int x, int y) {
		super(mapLiveIn, x, y);
	}

	public RuongMaQuai(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		super(mapLiveIn, template, x, y);
	}
	@Override
	public int getXpReceive(int hpLost, int lvChar, Char p) {
		return 1;
	}
	@Override
	public void update() {
		if(isDead){
			if(Map.isOpenEventRuongMaQuai()&&System.currentTimeMillis()-bornTime>=0){
				isDead=false;
				setHp(maxhp);
				map.sendAllPlayerInRegion(Char.writeActorPos(null,this), region);
				map.getRegion(region).speciaRegion=true;
				Map.sendMsgAllCharServer(MessageCreator.createServerNotifyWhite("Rương ma quái đã xuất hiện tại Trúc Lâm Tự"));
			}
		}
	}
	@Override
	public boolean isNguoiRom() {
		return true;
	}
	@Override
	public int getTimeReborn() {
		return -1;
	}
	public boolean isRuongMaQuai(){
		return true;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		if(isDead)
			return;
		isDead=true;
		bornTime=System.currentTimeMillis()+60*60000;
		
		Vector<Map>allmap=(Vector<Map>)RealController.all_map_train.clone();
		System.out.println("TONG MAP RANDOM NGOC: "+allmap.size());
		if(!isThungGo()){
			int sllucbao=3;
			int slkimcuong=1;
			for(int i=0;i<20;i++){
				Map map=allmap.remove(Map.r.nextInt(allmap.size()));
				int id[]={MonsterTemplate.ID_HOANG_NGOC,MonsterTemplate.ID_HONG_NGOC,MonsterTemplate.ID_LAM_NGOC};
				int idNgoc=id[Map.r.nextInt(id.length)];
				int pc=Map.r.nextInt(1000);
				if(pc<2&&slkimcuong>0){
					idNgoc=MonsterTemplate.ID_KIM_CUONG;
					slkimcuong--;
					Database.instance.saveOrtherLog("", "admin", "rot kim cuong tai "+map.nameMap, "rkc");
				}else if(pc<12&&sllucbao>0){
					idNgoc=MonsterTemplate.ID_LUC_BAO;
					sllucbao--;
					Database.instance.saveOrtherLog("", "admin", "rot ngoc luc bao tai "+map.nameMap, "rlb");
				}
				map.dropNgocRuongMaQuai(idNgoc);
			}
		}else{// thùng gỗ
			
		}
//		map.getRegion(region).speciaRegion=false;
		try {
			Char p = null;
			if (actor != null)
				p = ((Char) actor);
			Message m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			map.sendAllPlayerInRegion(m, region);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	public String getInfoReborn(){
		if(isDead){
			long time =(timeReBorn-System.currentTimeMillis())/1000;
			if(time>0)
				return getName()+" "+Text.HOI_SINH+" "+time+"s";
			return "";
		}
		return "Hãy nhanh chân vào Trúc Lâm Tự để tiêu diệt Rương Ma Quái";
	}
}
