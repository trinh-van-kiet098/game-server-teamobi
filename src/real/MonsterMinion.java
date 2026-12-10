package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;

import data.ChienTruongBang;
import util.Util5L;

public class MonsterMinion extends Monster {
	public LiveActor owner=null;
	public MonsterMinion(Map mapLiveIn, MonsterTemplate template, int x, int y) {
		idTemplate = template.id;
		map = mapLiveIn;
		type = template.id;// template id chinh la hinh quai template.idimg;
		// he = template.he;
		hp = maxhp = template.maxhp;
//		maxxp = 1;
		xp = 1;
		attack = template.atk;
		defend_physic = template.def;
		this.rangeAtk = 90;// template.rangeAtk;
		toX = this.x = default_x = x;
		toY = this.y = default_y = y;
		moveDelay = Util5L.getRandomMinMax(3000, 4000);
		attackDelay = Util5L.getRandomMinMax(1000, 3000);
		dmove = 48;// template.dmove;
		level = template.lv;
	}

	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {

		if(!actor.isAvailable()|| actor.isThanHuu())
			return 0;
		if(Map.r.nextInt(100)<10 || actor.isMienSatThuong()) 
			return 0;// miss
		if(actor.isNeTT()){
			if(Map.r.nextInt(100) < 20)
				return 0;
		}
		if(actor.isJustReviely())
			return 1;
		if(actor.isBatTubyPet())
			return 0;
		int dam[] = getDame(idSkill, null);
		if(actor.getLevel()<30&&actor.cat==Actor.CAT_PLAYER&&!isMonsterPhoBan()&&!isMonsterCapCha()&&!isBoss()){// he so dam quai duoi level 30 se dieu chinh giam
			dam[0]=HE_SO_DAM_QUAI_30*level;
		}
		if(onMapTranhDoatLanhTho()){
			dam[0]=/*20*actor.getLevel()*/(actor.getMaxHp()/Util5L.getRandomMinMax(20,30))*Util5L.getRandomMinMax(1000,1500)/1000;
		}
		int khang[] = actor.getKhang(he);
		int damhe = dam[1] - dam[1] * khang[1] / Char.PC_DIV;
		if (damhe < 0)
			damhe = 0;
//		 System.out.println("DAM quai TAN CONG: "+dam[0]+" >> "+damhe);
		int finaldam = dam[0] + damhe;
		long pcsubdam=getPcSubDam(actor);
		
		int pcUpdam=getPcUpDam()+getPcUpDam(actor);
		finaldam+=finaldam*pcUpdam/100;
		if(isSuyYeu())
			finaldam/=2;
		int triettieust=actor.getTrietTieuSatThuong()/3;// chi co tac dung 1/3 khi danh quai
		if(finaldam>0)
			finaldam-=triettieust;
		if(pcsubdam>=100)
			finaldam=1;
		else finaldam-=(finaldam*pcsubdam)/100;
		int pcGiamst=actor.getPcGiamSatThuong();
		int pcGiamstPet=actor.getGiamSatThuongByPet();
		if(pcGiamst>0){
			finaldam-=(finaldam*pcGiamst/Char.PC_DIV);
		}
		if(pcGiamstPet>0){
			finaldam-=(finaldam*pcGiamstPet/Char.PC_DIV);
		}
		int pcKhangst = actor.getPcGiamSatThuongQuai();
		if(pcKhangst > 0){
			finaldam-=(finaldam*pcKhangst/Char.PC_DIV);
		}
		long pcBaoHo=actor.getPcBaoHo();
		if(pcBaoHo>0){
			finaldam-=(finaldam*pcBaoHo/Char.PC_DIV);
		}
		int mpchuyen=actor.getMpChuyenHoaFromDam(finaldam);
		finaldam-=mpchuyen;
		actor.subMp(mpchuyen);
		if(actor.isHoThe5X()){
			EffectManager eff  = actor.hEffectServer.get(EffectManager.EFF_HO_THE_THUY_LIEN);
			int pcHapThu = eff.dam / 100;
			int newDame = finaldam*pcHapThu / 100;
			finaldam -= newDame;
			eff.damEff = newDame;
			actor.addDameHapThu(newDame);
		}
//		if(finaldam > actor.getHp() && target.affectByCayNeu())
//			finaldam = actor.getHp() - 1;
		return finaldam*2;
	}
	@Override
	public boolean isActive() {
		return true;
	}
	@Override
	public void setOwner(Monster mons) {
		owner=mons;
	}
	@Override
	public void update() {
		super.update();
		if(owner!=null&&(owner.isDead||owner.hp<=0)){
			onDie(null, 0, null);
		}
	}
	@Override
	public void onDie(LiveActor actor, int reason,LiveActor killer) {
		all_char_poison.removeAllElements();
		removeAllEff();
		Char p = null;
		if (actor != null)
			p = ((Char) actor);
		if (isDead) {
			if (p != null) {
				p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
			}
			return;
		}
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			isDead = true;
			hp = 0;
			map.getRegion(region).removeMonster(this);
			if(owner!=null)
				owner.removeMonsterMinion(this);
			return;
		}
		
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(p.id); // A
			m.dos.writeShort(this.id); // B
			if (map != null)
				map.sendAllPlayerInRegion(m, p.region);
		} catch (Exception e) {
			e.printStackTrace();

		}
		isDead = true;
		hp = 0;
		map.getRegion(region).removeMonster(this);
		owner.removeMonsterMinion(this);
//		map.getRegion(region).monstersTemp.add(id);
//		if(map.getRegion(region).nMinions > 0)
//			map.getRegion(region).nMinions -= 1;
//		else if(map.getRegion(region).nMinions == 0)
//			map.getRegion(region).idGen = (short) map.getAllMonsterInRegion(region).size();
		
	}

	@Override
	public int getTimeReborn() {
		return -2;
	}

	@Override
	public int getPcUpDam() {
		return 0;
	}

	@Override
	public int getPcUpDam(LiveActor ac) {
		return 0;
	}
	
	@Override
	public boolean isMinion() {
		return true;
	}
	@Override
	public void actorDie() {
		map.getRegion(region).removeMonster(this);
//		map.getRegion(region).monstersTemp.add(id);
		isDead = true;
		hp = 0;
		try {
			map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
