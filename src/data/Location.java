package data;

import real.Map;
import real.RealController;

public class Location {
	private int idmapOut,xout,yout,xs,ys,nx,ny;
	public int w,h;
	public boolean isAdded = false;
	public Location(int mapOut,int xout,int yout, int xs,int ys, int nx,int ny) {
		this.idmapOut=mapOut;
		this.xout=xout;
		this.yout=yout;
		this.xs=xs;
		this.ys=ys;
		this.nx=nx;
		this.ny=ny;
	}
	public int[] getPosWayPoint(){
		int xy[]={xs*Map.size+nx*(Map.size/2),ny*(Map.size/2)+ys*Map.size};
		return xy;
	}
	public int getMapOut(){
		return idmapOut;
	}
	public int[] getXYOut(){
		return new int[]{xout,yout};
	}
	public String getNameMapOut(){
		Map m=RealController.mapList.get(idmapOut);
		if(m!=null)
			return m.nameMap;
		return "";
	}
	public int inLocalTion(int x,int y){
		int ys=this.ys;
		int xs=this.xs;
		int nx=this.nx;
		int ny=this.ny;
//		if(this.xs==25){
//			System.out.println(x+"> "+y+" > "+xs+" "+ys+" > "+nx+" > "+ny);
//		}
		if(xs<5){
			nx+=xs;
			xs=0;
		}else if(xs>w-5){
			nx+=w-xs;
		}
		
		if(ys<5){
			ny+=ys;
			ys=0;
		}else if(ys>h-5){
			ny+=h-ys;
		}
//		if(this.xs==25){
//			System.out.println(xs*16+"> "+ys*16+" > "+((xs+nx)*Map.size)+" "+((ys+ny)*Map.size)+" > "+nx+" > "+ny);
//		}
		if(x>=xs*Map.size&&x<=(xs+nx)*Map.size&&y>=ys*Map.size&&y<=(ys+ny)*Map.size){
			return idmapOut;
		}
		return -100;
	}
	public int[] getPosArea(int wm,int hm){
		int pos[]={xs,ys};
		if(xs<5)
			pos[0]=xs+2;
		if(ys<5)
			pos[1]=ys+2;
		return pos;
	}
}
