package data;




public class Chunk {
	
	public static Chunk[] arr;
	public static ChunkDemo[] demo;
	public short idBig;
	public byte type;
	public short[] listIDChunkPaint=new short[52];
	public ChunkData[] chunkData;
	public SmallImage allSmallImg[]=null;
	public Chunk() {
	}
	public ChunkTemplate[] getTemplate(){
		return demo[type].templates;
	}
	
	public int getIcon(int frame){
		return listIDChunkPaint[frame];//iconBegin + (demo[type].templates[frame].id - demo[type].iconBegin);
	}
	public int getBigId(){
		return idBig;
	}
	public static Chunk getHead(int chunkId, int genderId){
		try{
			return arr[chunkId];
		}catch (Exception e) {
		}
		if(genderId == 0)
			return arr[4];
		return arr[0];
	}
	
	public static Chunk getBody(int chunkId, int genderId){
		try{
			return arr[chunkId];
		}catch (Exception e) {
		}
		if(genderId == 0)
			return arr[9];
		return arr[8];
	}
	
	public static Chunk getLeg(int chunkId, int genderId){
		try{
			return arr[chunkId];
		}catch (Exception e) {
			
		}
		if(genderId == 0)
			return arr[11];
		return arr[10];
	}
	
	public static Chunk getWeapon(int chunkId){
		try{
			return arr[chunkId];
		}catch (Exception e) {}
		return null;
	}
}
