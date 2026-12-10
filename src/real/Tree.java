package real;





import java.awt.Graphics2D;



public class Tree{
	public byte x,y;
	short w=0,h=0;
//	public static Hashtable<K, V> ALL_TREE_INFO=new mHashtable();
	public Tree(int x, int y, int type,boolean getImage) {
		this.x = (byte)x;
		this.y = (byte)y;
		
		
		this.type = (short)type;
		/*ImageIcon img=GameData.getImgIcon((short)(type+Res.ID_ITEM_MAP));
		if(img!=null&&img.img!=null){
			Res.maxWTree=img.img.getWidth()>Res.maxWTree?img.img.getWidth():Res.maxWTree;
			Res.maxHTree=img.img.getHeight()>Res.maxHTree?img.img.getHeight():Res.maxHTree;
		}*/
		/*TreeInfo mtree=(TreeInfo)Res.treeInfos.get(type+"");
		if(mtree==null||(mtree!=null&&mtree.w==-1)){
			try {
				byte[]data=Res.loadFile("/tree/t_treedata_"+type);
				if(data!=null){
					Res.setTreeInfo(type, data);
				}else{
					mtree.w=0;
					GameService.gI().doGetByteData(type+Res.ID_ITEM_MAP, "");
				}
				if(getImage)
					GameData.getImgIcon((short)(type+Res.ID_ITEM_MAP));
			} catch (Exception e) {
			}
		}*/
	}
	public void removeImage(){
	}
	public Tree() {
	} 
	
	public short type;
	public int getH(){
		/*ImageIcon img=GameData.getImgIcon((short)(type+Res.ID_ITEM_MAP));
		return img.getHeight();*/
		return 0;
	}
	public int getHeight() {
		/*ImageIcon img=GameData.getImgIcon((short)(type+Res.ID_ITEM_MAP));
		return img.getHeight();*/
		return 0;
	}
	public int getW(){
		/*ImageIcon img=GameData.getImgIcon((short)(type+Res.ID_ITEM_MAP));
		return img.getWidth();*/
		return 0;
	}
	public int getWidth() {
		/*ImageIcon img=GameData.getImgIcon((short)(type+Res.ID_ITEM_MAP));
		return img.getWidth();*/
		return 0;
	}
	public boolean isLow(int layer){
		return false;
	}
	public void paint(Graphics2D g) {
		/*if(type==348||type==349||type==400||type==402||type==403||type==486)
			return;
		TreeInfoNew tree=(TreeInfoNew)ALL_TREE_INFO.get((type+Res.ID_ITEM_MAP)+"");
		int xx = (x << 4);
		int yy = (y << 4);
		if(tree!=null){
			xx += tree.dx;
			yy +=  tree.dy;
		}
		if(tree!=null){
			tree.paint(g, xx, yy,type);
		}*/
	}
	
	public boolean inBound(Tree t){
		return false;
	}
	public int getX() {
		/*TreeInfoNew tree=(TreeInfoNew)ALL_TREE_INFO.get((type+Res.ID_ITEM_MAP)+"");
		return (x<<4) +  (tree!=null?tree.dx:0);*/
		return 0;
	}
	public int getY() {
		/*int yy=0;//
		TreeInfoNew tree=(TreeInfoNew)ALL_TREE_INFO.get((type+Res.ID_ITEM_MAP)+"");
		yy=((y << 4) + (tree!=null?tree.dy:0));
		return yy;*/
		return 0;
	}
	public void setPosTo(short x, short y) {
		
	}
	public boolean checkInCmx(int cmx){
		/*TreeInfoNew tree=(TreeInfoNew)ALL_TREE_INFO.get((type+Res.ID_ITEM_MAP)+"");
		int xx = (x << 4) + (tree!=null?tree.dx:0);
		if (xx < cmx - (getWidth()))
			return false;
		if (xx-getWidth() > cmx + GameCanvas.w)
			return false;*/
		return true;
	}
	public boolean inCamera(int cmx,int cmy){
		/*TreeInfoNew tree=(TreeInfoNew)ALL_TREE_INFO.get((type+Res.ID_ITEM_MAP)+"");
		int xx = (x << 4) + (tree!=null?tree.dx:0);
		int yy = (y << 4) + (tree!=null?tree.dy:0);
		//System.out.println(xx+" >>> "+cmx+" >> "+yy+" >> "+cmy);
		if (xx < GameScr.cmx - getWidth())
			return false;
		if (yy < GameScr.cmy - getHeight())
			return false;
		if (xx-getWidth()> cmx + GameCanvas.w)
			return false;
		if (yy> cmy + GameCanvas.h)
			return false;*/
		return true;
	}
	public  boolean isInScreen() {
		/*TreeInfoNew tree=(TreeInfoNew)ALL_TREE_INFO.get((type+Res.ID_ITEM_MAP)+"");
		int xx = (x << 4) + (tree!=null?tree.dx:0);
		int yy = (y << 4) + (tree!=null?tree.dy:0);
		if (xx < GameScr.cmx- (tree!=null?tree.w:0)
				|| xx >GameScr.cmx + GameCanvas.w +(tree!=null?tree.w:0)
				|| yy <GameScr.cmy - (tree!=null?tree.h:0)
				|| yy> GameScr.cmy+ GameCanvas.h + (tree!=null?tree.h:0)
						* 3 / 2) {
			return false;
		}
		return true;*/
//		return inCamera(GameScr.cmx, GameScr.cmy);
		return false;
	}
	public boolean isTree() {
		return true;
	}
}
