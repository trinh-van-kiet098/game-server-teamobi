package data;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.util.Random;

import javax.imageio.ImageIO;

import real.Map;

public class Capcha implements ImageObserver {
//	static String st="abcdefghijklmnopqrstuwyz0123456789ABCDEFGHIJKLMNOPQRSTUWYZ"; 
	static String st="012";
	byte[] byteImage;
	public String text="";
	int size=20,delta=0;
	String typeImage="png";
	String urlIconSkill="data/iconskill/";
	String urlBkg="data/capcha";
	public String stConfirm="";
	byte charclass=0;
	int zoom=1;
	byte indexIconSkill[]=new byte[4];
	byte idIconSkill[][]={
			{1,2,3},
			{7,8,9},
			{13,14,15},
			{19,20,21},
			{25,26,27},
	};
	public Capcha(int zoom,int charclass,String stSkill){
//		System.out.println("ZOOM lEVEL: "+zoom);
		this.zoom=zoom;
		this.charclass=(byte)charclass;
		urlBkg="data/capcha"+zoom+".png";
		urlIconSkill+="/x"+zoom+"/";
//		if(isWeb){
//			size=size*2;
//			h="ItemImage/web.jpg";
//			delta=15;
//			typeImage="jpg";
//		}
		text="";
		createText(stSkill);
//		createImage(h);
//		createImageSkill(urlBkg, stConfirm);
	}
	
	public void reNewCapCha(int zoom,int charclass,String stSkill){
		text="";
		stConfirm="";
		
		createText(stSkill);
	}
	static int abs(int x){
		return x>0?x:-x;
	}
	private void createText(String st){
		Random rd=new Random();
		rd.setSeed(System.currentTimeMillis());
		pcRandom=Map.r.nextInt(10);
		for(int i=0;i<4;i++){
			int c=abs(rd.nextInt()%st.length());
			text+=st.charAt(c);
			indexIconSkill[i]=Byte.parseByte(st.charAt(c)+"");
		}
	}
	public BufferedImage resizeImage(BufferedImage img,int pc){
		try {
			int w=img.getWidth();
			int h=img.getHeight();
			w=w-w*pc/100;
			h=h-h*pc/100;
			int type = (img.getTransparency() == Transparency.OPAQUE) ?
				    BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
			BufferedImage bf=new BufferedImage(w,h,type);
			Graphics2D g=bf.createGraphics();
			g.drawImage(img,0,0,w,h,null);
			return bf;
		} catch (Exception e) {
		}
		return img;
	}
	int pcRandom=0;
	public void createImageSkill(String stBkg,String stConfirm){
		try {
			BufferedImage img=new BufferedImage(103*zoom,25*zoom,BufferedImage.TYPE_INT_ARGB);//ImageIO.read(file);
			Graphics2D g=img.createGraphics();
			int x=0;
			for(int i=0;i<4;i++){
				try {
					int id=idIconSkill[charclass][indexIconSkill[i]];
					String url=urlIconSkill;
					if(i>=stConfirm.length()||text.charAt(i)!=stConfirm.charAt(i)){
						url+="/iconmo/"+id+".png";
					}else {
						url+=id+".png";
					}
					FileInputStream file1=new FileInputStream(url);
					BufferedImage img1=ImageIO.read(file1);
					img1=resizeImage(img1, pcRandom);
					g.drawImage(img1, x, 0,this);
					x+=img1.getWidth()+1;
					file1.close();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			 ImageIO.write(img, typeImage,os);
			 byteImage=os.toByteArray();
			 os.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void createImage(String stBkg){
       	try {
       		createText(st);
//       	InputStream is=getClass().getResourceAsStream(stBkg);
//			BufferedImage img=ImageIO.read(is);
			
			FileInputStream file=new FileInputStream(stBkg);
			//byte[] imgBytes=new byte[file.available()];
			//file.read(imgBytes, 0, file.available());
			BufferedImage img=ImageIO.read(file);
			
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			Graphics g=img.getGraphics();
//			g.setColor(new Color(0x22a28e));
			g.setColor(Color.black);
			Font f=new Font("Tahoma",Font.ITALIC,size);
	        g.setFont(f);
	        int w=img.getWidth();
	        int h=img.getHeight();
	        g.setColor(Color.RED);
//	        System.out.println(w+" >> "+h);
//	        g.drawString(text, 2+delta, h/2+10+delta);
	        g.drawString(text, 10, 20+delta);
	        g.drawLine(0, 0, w>>1, h);
	        g.drawLine(w, 0, 48, h);
	        g.drawLine(w, 0, 49, h);
	        g.drawLine(w, 0, 50, h);
	        g.drawLine(w, 0, 0, h);
	        g.drawLine(0, h>>1, w, h>>1);
	        g.drawLine(0, h>>1, w+5, h>>1);
	        g.drawLine(0, h>>1, w+10, h>>1);
	        ImageIO.write(img, typeImage,os);
	        
			byteImage=os.toByteArray();
			
       	} catch (Exception e) {
       		System.out.println("loi roi ne "+e.toString());
		}
	}
	public byte[]getByteImage(){
		createImageSkill(urlBkg, stConfirm);
//		System.out.println("TONG BYTE IMAGE CAPCHA CLASS CAPCHA: "+byteImage.length); 
		return byteImage;
	}
	public String getText(){
		return text;	
	}
	public boolean imageUpdate(Image img, int infoflags, int x, int y,
			int width, int height) {
		return false;
	}
}
