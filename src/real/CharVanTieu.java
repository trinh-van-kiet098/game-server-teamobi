package real;

public class CharVanTieu {
	public int time=0;// tinh theo phut
	public int chardbid=0;
	public long timeditheo=0;
	public byte loaitieu=0;
	public String charname="";
	public boolean isFinish=true;
	public CharVanTieu() {
	}
	public void checkTimeDiTheo(boolean inrank){
		if(inrank){// con thoi gian tinh tan trung
			if(timeditheo==0){
				timeditheo=System.currentTimeMillis();
			}else{
				time+=(int)(System.currentTimeMillis()-timeditheo);
				timeditheo=System.currentTimeMillis();
			}
		}else{
			if(timeditheo>0){
				time+=(System.currentTimeMillis()-timeditheo);
				timeditheo=0;
			}
		}
	}
	public int getTypeBaoTieu(){
		int time=this.time/60000;
		if(time>=5&&time<12){
			return 0;
		}else if(time>=12){
			return 1;
		}
		return -1;
	}
	public int getXXu(){
		if(loaitieu==1)
			return 2;
		if(loaitieu==2)
			return 4;
		return 1;
	}

}
