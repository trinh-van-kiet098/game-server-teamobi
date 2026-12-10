package real;

import java.util.concurrent.ArrayBlockingQueue;

@SuppressWarnings("unchecked")
public class IDGen {
	/**
	 * 
	 */
//	public static final int maxCatagory = 10;
	public static final int maxCatagory = 10;
	public static String catname[] = { "PLAYER", "MONSTER", "NPC", "ITEM", "POTION", "PARTY", "GEMITEM", "SPECIAL_ITEM", "CAT8", "CAT9", "CAT10" };
	private ArrayBlockingQueue<Short>[] queue;

	public void setMaxCatalory(int size,int indexgen[],int sizeGen[]){
//		maxCatagory=size;
		for (int c = 0; c < size; c++) {
			int queueSize=sizeGen[c];
			queue[indexgen[c]]=new ArrayBlockingQueue<Short>(queueSize*2+10);
			for (int i =-queueSize;i <=queueSize; i++) {
				queue[indexgen[c]].add(new Short((short) i));
			}
		}
	}
	public IDGen(int queueSize) {
		queue = new ArrayBlockingQueue[maxCatagory];
	}
	public short getID(int catagory, String reason) {
		// System.out.println("GET CAT=" + catagory + " reason=" + reason);
		Short s = queue[catagory].poll();
		if (s == null) {
			return 0;
		}
		return s.shortValue();
	}
	public void putID(short idreturn, int catagory, String reason) {
//		if(catagory==Actor.CAT_MONSTER)
//		System.out.println("");
//		System.err.println("PUT CAT=" + catagory + " reason=" + reason+" "+queue[catagory].size());
		Short s = new Short(idreturn);
		if (queue[catagory].contains(s)) {
//			System.err.println("KO PUT DC "+idreturn);
			return;
		}
//		System.err.println("PUT DC "+idreturn);
		queue[catagory].add(s);
//		if(catagory==Actor.CAT_MONSTER)
//		System.out.println("SL MONS: "+queue[catagory].size());
	}

	public int getSize(int catagory) {
		return queue[catagory].size();
	}

	public String getSizeAll() {
		String s = "";
		for (int i = 0; i < queue.length; i++) {
			s += catname[i] + "=" + getSize(i) + ", ";
		}
		return s;
	}
}