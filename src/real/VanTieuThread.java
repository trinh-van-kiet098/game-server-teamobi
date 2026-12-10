package real;

import io.CMD_SERVER;
import io.Message;

import java.util.Calendar;
import java.util.Date;
import java.util.Vector;

import server.TeamServer;
import data.Database;

public class VanTieuThread {
	public VanTieuThread(){
		VantieuProcess();
	}
	public static Vector<TieuXa> all_Tieuxa = new Vector<TieuXa>();
	public void VantieuProcess(){
		new Thread(new Runnable() {
			public void run() {
				while (TeamServer.running) {
					try {
						while (RealController.savingChar) {
							Thread.sleep(100);
						}
						for(int i = 0;i<all_Tieuxa.size();i++){
							TieuXa mt = all_Tieuxa.get(i);
							mt.update();
							if (mt.moved) {
								for(int j = 0;j<mt.map.getAllPlayerInRegion(mt.region).size();j++){
									Char p = mt.map.getAllPlayerInRegion(mt.region).get(j);  
									p.sendMessage(Char.writeActorPos(p, mt));
								}
							}
						}
					} catch (Exception e) {
					}
				}
			}			
		}).start();
	}
}
