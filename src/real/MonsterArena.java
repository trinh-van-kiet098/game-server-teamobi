package real;

import io.CMD_SERVER;
import io.Message;

import java.io.IOException;
import java.util.Collection;
import java.util.Vector;

import data.Item;
import data.NameOptionItem;
import data.Text;

public class MonsterArena extends TruCongThanh {

	public MonsterArena(Map mapLiveIn, MonsterTemplate template, int x, int y,short idTemplateMinion,byte team,byte direction) {
		super(mapLiveIn, template, x, y,false,idTemplateMinion,(byte)0);
		xp = 1;
		ownTeam = team;
		dir = direction;
		moveDelay = 425;
	}
	byte dir;
	int crStep = 0;
	public int[][][][] moveStep = {
			{
				{{10,18},{15,15},{20,13},{25,12},{30,12},{35,12},{40,12},{45,13},{50,15},{55,16},{60,18},{63,22}},
				{{10,27},{15,30},{20,32},{25,34},{30,34},{35,34},{40,34},{45,32},{50,30},{55,26},{60,24},{63,22}}
			},
			{
				{{60,18},{55,15},{50,13},{45,13},{40,12},{35,12},{30,12},{25,12},{20,13},{15,16},{10,18},{7,22}},
				{{60,27},{55,30},{50,31},{45,34},{40,34},{35,34},{30,34},{25,34},{20,32},{15,30},{10,27},{7,22}}
			}
	};
		
	@Override
	public void move() {
		long now = System.currentTimeMillis();
		if (now - lastTimeMove > moveDelay) {
			if (target != null) {
				int xx = x, yy = y;
				if (Math.abs(x - target.x) > 16)
					if (x < target.x) {
					} else {
						xx = x - 16;
					}
				if (Math.abs(y - target.y) > 16)
					if (y < target.y)
						yy = y + 16;
					else
						yy = y - 16;
				if (!canMove(xx, yy)) {
					x = xx;
					y = yy;

				} else {
					x = target.x;
					y = target.y;
				}
			} else {
				int xP = moveStep[ownTeam][dir][crStep][0]*Map.size;
				int yP = moveStep[ownTeam][dir][crStep][1]*Map.size;
				if(ownTeam == 0){
					if(x < xP){
						x+=16;
					}					
				}else 
					if(x > xP)
						x-=16;
				if(y < yP){
					y+=16;
				}else if(y > yP)
					y-=16;
				if(ownTeam == 0){
					if(x>=xP)
						if(crStep<moveStep[ownTeam][dir].length-1)
							crStep++;
				}else
					if(x<=xP)
						if(crStep<moveStep[ownTeam][dir].length-1)
							crStep++;
			}
			lastTimeMove = now;
			moved = true;
		}
	
	}
	
	
	@Override
	public void update() {
		EffectManager ef = null;
		if (isTrungDoc()) {
			ef = hEffectServer.get(EffectManager.EFF_TRUNG_DOC);
			if (ef.checkTimeTrungdocBySecond()) {
				// System.err.println("DAM DOC: "+ef.poisonDam);
				try {
					long exp=getXpReceive(ef.damEff, level, null);// tong exp nhan dc, gio chia cho tung nguoi theo % dam
					for(int i=0;i<all_char_poison.size();i++){
						try {
							CharPoison pp=all_char_poison.get(i);
							Char p=CharManager.instance.getCharByCharDbID(pp.charDbID);
							if(p==null){
								p=CharManager.instance.getCharByCharDbIDOut(pp.charDbID);
							}
							if(p.isBot==-1&&!p.isCharBot()){
								int pc=pp.dam*100/ef.damEff;
								long xp=pc*exp/100;
								int deltalv = (level - p.lvDetail.lv) * 15;
								if (deltalv > 150)
									deltalv = 150;
								xp=xp+xp*deltalv/100;
								if(xp<0)
									xp=1;
								Map.addXPForChar(p, xp, true);
							}
						} catch (Exception e) {
						}
						
					}
				} catch (Exception e) {
				} 
				subHp(ef.damEff);
				if (hp <= 0) {
					Char p = CharManager.instance.getByCharID(/*ef.id_cPoison*/idAttacker);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(idAttacker);
					}
					if (p != null && p.mapID == map.mapId && p.region == region)
						onDie(p, 0,p);
					else
						onDie(null, 0,null);
					all_char_poison.removeAllElements();
				} else {
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -ef.damEff, 0,
							NameOptionItem.COLOR_ITEM_GREEN, "", "mons 2", -1), region);
				}
			}
		}
		if(isBongQuai()){
			ef = hEffectServer.get(EffectManager.EFF_BONG_QUAI);
			if(ef!=null && ef.checkTimeBongBySecond() && !isBatTubyPet()){
				try {
					long exp=getXpReceive(ef.dam,level,null);
					Char p=CharManager.instance.getByCharID(ef.id_cPoison);
					if(p==null){
						p = CharManager.instance.getByCharIDOut(ef.id_cPoison);
					}
					if(p.isBot==-1&&!p.isCharBot()){
						int deltalv = (level - p.lvDetail.lv) * 15;
						if (deltalv > 150)
							deltalv = 150;
						exp=exp+exp*deltalv/100;
						if(exp<0)
							exp=1;
						Map.addXPForChar(p, exp, true);
					}
					
				} catch (Exception e) {
				}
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
		if (isDead) {
			return;
		}
		if(target == null)
			attackMinionsEnemyTeam();
		if (target == null) {
			move();
		} else {
			if (target != null && (target.map != null && target.map.mapId != map.mapId || target.region != region
					|| target.hp <= 0)) {
				target.sendMessage(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target.sendToNearPlayer(MessageCreator.createMsgMonsterRemoveTarget(id));// gui
				target = null;
				return;
			}
			if (target.hp > 0 && Map.abs(target.x - x) <= 32 && Map.abs(target.y - y) <= 32) {
				if (target.hp > 0) {
					move();
					attack((byte) 0);
				}
			} else {
				move();
			}
		}
		monster_regen();
		doSummon = false;
	
	}
	@Override
	public byte getTeamCT() {
		return ownTeam;
	}
	@Override
	public void onDie(LiveActor actor, int reason, LiveActor killer) {
		synchronized (this) {
			
		removeAllEff();
		if (actor == null) {
			try {
				map.sendAllPlayerInRegion(MessageCreator.createMsgActorDie(id, CAT_MONSTER), region);
			} catch (IOException e) {
			}
			return;
		}
		if(!actor.isMonter()){
			Char p = null;
			if (actor != null)
				p = ((Char) actor);
			if (isDead) {
				if (p != null) {
					p.sendToNearPlayer(MessageCreator.createMsgDieActor(this.id, cat));
				}
				return;
			}			
		}
		map.getRegion(region).monstersTemp.add(id);
		Message m = null;
		try {
			m = new Message(CMD_SERVER.MONSTER_DIE);
			m.dos.writeShort(-1); // A
			m.dos.writeShort(this.id); // B
			if (map != null)
				map.sendAllPlayerInRegion(m,region);
		} catch (Exception e) {
			e.printStackTrace();
		}
		isDead = true;
		hp = 0;
		}
	
	}
	
	private void attackMinionsEnemyTeam(){
		Collection<LiveActor> listmonster = map.getAllMonsterInRegion(region).values();
		Vector<LiveActor> vtarget = new Vector<LiveActor>();
		for(LiveActor mt : listmonster){
			if(ownTeam!=mt.getTeamCT())
				if(near(mt, getRangeAttack())){
					vtarget.add(mt);
				}
		}	
		Vector<LiveActor> v = new Vector<LiveActor>();
        for(int count = 0; count < vtarget.size(); count++) {
            LiveActor c = vtarget.elementAt(count);
            int i = 0;
            for (i = 0; i < v.size(); i++) {
                LiveActor cp = v.elementAt(i);
                if (Map.abs(x-cp.x) > Map.abs(x-c.x)) {
                    v.insertElementAt(c, i);
                    break;
                }
            }
            if (i >= v.size()) {
                v.addElement(c);
            }
        }
        if(v.size()>0)
        	target = v.get(0);
	}
	
	@Override
	public int getRangeAttack() {
		return 32;
	}
	
	@Override
	public void attack(byte idskill) {
		long now = System.currentTimeMillis();
		if (now - lastTimeAttack > attackDelay) {
			lastTimeAttack = now;
			byte fsize = 0;
			int ntarget = 1;
			Vector<LiveActor> allTatget = new Vector<LiveActor>();
			Vector<Integer> allDam = new Vector<Integer>();
			try {
				allTatget.add(target);
				int ahp = attackDam(target, 0, 0);
				if(ahp<=0){
					target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_NE));
					if(target.isMonter())
						sendMessageToChar(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_NE));
				}
				if(havecrit(target)){
					int dl=target.getLevel()-level;
					if(dl<0){
						int damcrit=(ahp/3)*Map.abs(dl);
						if(ahp+damcrit<2000000000)
							ahp+=damcrit;
						else ahp=1500000000+Map.r.nextInt(10000000)+1;
						target.sendMessage(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_CHIMANG));
						if(target.isMonter())
							sendMessageToChar(MessageCreator.createMsgUpdateMpHp(target, 0, 0,NameOptionItem.COLOR_ITEM_YELLOW,Text.MISS,"monster attack",EffectManager.ID_TEXT_CHIMANG));
					}
				}				
				ahp -= target.subAttacked(ahp,this);
				if(target.isKhangDonDanh()){
					int bd = target.khang_don_danh_pp(ahp);
					if(bd>0){
						if(countMonsterMinion()<=0){
							hp-=bd;
							if(hp<=0){
								hp=0;
								onDie(target, 0,null);
							}
							subHitDie(100,"attack monsterarena");
						}
						ahp = 0;
						map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this,-bd, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					}
				}
				allDam.add(ahp);
				Message m = new Message(CMD_SERVER.MONSTER_ATTACK_PLAYER);
				m.dos.writeByte(1);
				m.dos.writeShort(id); // A
				m.dos.writeInt(this.hp);
				m.dos.writeByte(target.cat);
				m.dos.writeByte(ntarget);
				for (int i = 0; i < ntarget; i++) {
					m.dos.writeShort(allTatget.get(i).id); 
					m.dos.writeInt(allDam.get(i));
					allTatget.get(i).hp -= ahp;
					if (allTatget.get(i).hp < 0) {
						allTatget.get(i).hp = 0;
					}
					m.dos.writeInt(allTatget.get(i).hp);
					allTatget.get(i).setThucDay();
					try{
						allTatget.get(i).doPhanKich((Char)allTatget.get(i), this);
					}catch(Exception e){
					}
				}
				m.dos.writeByte(idskill);
				m.dos.writeByte(fsize);
				target.sendToNearPlayer(m);
				target.sendMessage(m);
				if(target.isMonter())
					sendMessageToChar(m);
				if (target.hp <= 0) {
					target.onDie(target, -1,this);
					target.sendMenuDie("quai giet 1");
				}
				int backDam = 0;
				if (target.haveBackDam()) {
					int pc = target.getBackDam();
					backDam += ahp * pc / Char.PC_DIV;
					
				}
				if (backDam > 0&&!isMonsterCapCha()) {
					hp -= backDam;
					map.sendAllPlayerInRegion(MessageCreator.createMsgUpdateMpHp(this, -backDam, 0, Item.COLOR_YELLOW, Text.PHAN_DON,"mons 1",EffectManager.ID_TEXT_PHAN_DON), region);
					if (hp <= 0)
						onDie(target, 1,this);
				}

				m.cleanup();
			} catch (Exception e1) {
				e1.printStackTrace();
			}
		}
		
	
	}
	@Override
	public int attackDam(LiveActor actor, int idSkill, int idEff) {
		if(actor.isMonter()){
			int hit = 100;
			hit += (level-1)*10;
			actor.subHitDie(hit,"attackdam monsterarena");
			return actor.getMaxHp()/10-level;
		}
		return actor.getMaxHp()/(40-level*5);
	}
	@Override
	public synchronized void BossDropItemPerHPlost(Char p) {
	}

}
