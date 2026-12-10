package real;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Hashtable;

import data.DataGame;

public class TreeInfo {
	public short type,dx=0,dy=0;
	public TreeInfo() {
	}
	public TreeInfo(int type2) {
		this.type=(short)type2;
		/*try {
			FileInputStream fis = new FileInputStream("data/tree/");
			DataInputStream is = new DataInputStream(fis);
		} catch (Exception e) {
			// TODO: handle exception
		}*/
	}
	public static Hashtable<Short, TreeInfo>ALL_TREE_INFO=new Hashtable<Short, TreeInfo>();
	public static void load(){
		for(short i=0;i<DataGame.dataItemMap.size();i++){
			try {
				DataInputStream dis=new DataInputStream(new ByteArrayInputStream(DataGame.dataItemMap.get(i)));
				TreeInfo tree=new TreeInfo(i);
				tree.dx=dis.readShort();
				tree.dy=dis.readShort();
				ALL_TREE_INFO.put(i, tree);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
}
