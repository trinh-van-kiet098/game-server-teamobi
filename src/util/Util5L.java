package util;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.ListIterator;
import java.util.Random;
import java.util.Vector;

import real.AdminHandler;
import real.Map;
import data.CharChientruong;
import data.CharInfo;
import data.ItemOption;

public class Util5L {

	public Util5L() {
		// TODO Auto-generated constructor stub
	}
	public static Random r=new Random(System.currentTimeMillis());
	public static int getRandomMinMax(int min,int max){
		return min+r.nextInt(max-min+1);
	}
	public static int round(int number,int div){
		return number/div+(number%div>=5?1:0);
	}
	public static long getSecondByMili(long time){
		return (System.currentTimeMillis()-time)/1000;
	}
	public static int getIndexRandom(int...num){
	   try
		{
			int max = 0;
			for (int i = 0; i < num.length; i++)
				max += num[i];
			int intRandom = Map.r.nextInt(max)+1;
			int percent = 0;
			for(int i = 0; i < num.length; i++){
				percent += num[i];
				if(percent >= intRandom){
					return i;
				}
			}
		}
		catch (Exception e) {}
	   	return -1;
	 }
	
	public static int getIndexRandom(Vector<Short>num){
	   try
		{
			int max = 0;
			for (int i = 0; i < num.size(); i++)
				max += num.get(i);
			int intRandom = r.nextInt(max)+1;
			int percent = 0;
			for(int i = 0; i < num.size(); i++){
				percent += num.get(i);
				if(percent >= intRandom){
					return i;
				}
			}
		}
		catch (Exception e) {}
	   	return -1;
	 }
	public static int random (int start, int end) {
		return start + Map.r.nextInt(end - start + 1);
	}
	public static int random (int start, int end,boolean isMax) {
		if(isMax)
			return end;
		return start + Map.r.nextInt(end - start + 1);
	}
	public static String getDotPercent(int value){
		if (value % 100 == 0)
			return value / 100 + "";
		if (value % 10 == 0)
			return value / 100 + "." + (value % 100) / 10;
		return value / 100 + "." + (value % 100) / 10 + "" + value % 10;
	}
	 public static String getDotNumber(long value) {
		  String str=value+"";
		  if(value<0)
			  str=str.substring(1,str.length());
		  int len=str.length()/3;
		  if(str.length()%3==0)
			  len--;
		  int i=0;
		  while(i<len){
			  int index=str.length()-(i+1)*3-i;
			  str=str.substring(0,index)+"."+str.substring(index, str.length());
			  i++;
		  }
		  return value<0?("-"+str):str;
		 /* int len=str.length();
		  if(str.length()>9){
		    str=str.substring(0, len-9)+"."+str.substring(len-9, len-6)+"."+str.substring(len-6, len-3)+"."+str.substring(len-3, len);
		  }
		  else if(str.length()>6){
		    str=str.substring(0, len-6)+"."+str.substring(len-6, len-3)+"."+str.substring(len-3, len);
		  }
		  else if(str.length()>3){
		    str=str.substring(0, len-3)+"."+str.substring(len-3, len);
		  }
		  return str;*/
	 };
	 public static String getKMBNumber(long value){
		 long a=Math.abs(value);
		 if(a<10000)
		 return value+"";
		 int c[]={1000000000,1000000,1000};
		 String kmb[]={"b","m","k"};
		 for(int i=0;i<3;i++){
			 long vl=a/c[i];
			 if(vl>0){
				 long b=a%c[i];
				 return (value<0?"-":"")+(vl+kmb[i]+(b>0?"+":""));
			 }
		 }
		 return value+"";
	 }
	 public static String converSecon2hours(int totalSeconds) {
	        int seconds = totalSeconds % 60;
	        int totalMinutes = totalSeconds / 60;
	        int minutes = totalMinutes % 60;
	        int hours = totalMinutes / 60;
	        if(hours>0)
	        	return hours + "h:" + minutes+"p";
	        if(minutes>0)
	        	return minutes + "p:" + seconds+"s";
	        if(seconds<0)
	        	return "0:"+seconds+"s";
	        return seconds+"s";//hours + ":" + minutes;
	    }
	 public static void quickSort(Vector<CharChientruong> actors,int type) {
			recQuickSort(actors, 0, actors.size() - 1,type);
		}

		private static void recQuickSort(Vector<CharChientruong> actors, int left, int right,int type) {
			try {
				if (right - left <= 0)
					return;
				else {
					long pivot = actors.elementAt(right).level;
					if(type==1){
						pivot=actors.elementAt(right).clanWar_point;
					}
					int partition = partitionIt(actors, left, right, pivot,type);
					recQuickSort(actors, left, partition - 1,type);
					recQuickSort(actors, partition + 1, right,type);
				}

			} catch (Exception e) {
			}
		}

		private static int partitionIt(Vector<CharChientruong> actors, int left, int right, long pivot,int type) {
			int leftPtr = left - 1;
			int rightPtr = right;
			try {
				while (true) {
					if(type==0){
						while (( actors.elementAt(++leftPtr)).level> pivot){
	//						actors.elementAt(leftPtr).setRank(type, leftPtr);
						}
					}
					else if(type==1){
						while (( actors.elementAt(++leftPtr)).clanWar_point> pivot){
							//						actors.elementAt(leftPtr).setRank(type, leftPtr);
												}
					}
					if(type==0){
						while (rightPtr > 0&& (actors.elementAt(--rightPtr)).level < pivot){
	//						actors.elementAt(rightPtr).setRank(type, rightPtr);
						}
					}else if(type==1){
						while (rightPtr > 0&& (actors.elementAt(--rightPtr)).clanWar_point < pivot){
						//actors.elementAt(rightPtr).setRank(type, rightPtr);
						}
					}
					if (leftPtr >= rightPtr){
						break;
					}
					else{
						swap(actors, leftPtr, rightPtr,type);
					}
				}
				swap(actors, leftPtr, right,type);
			} catch (Exception e) {
			}
			return leftPtr;
		}
		private static void swap(Vector<CharChientruong> actors, int dex1, int dex2,int type) {
			CharChientruong temp = actors.elementAt(dex2);
			if(type==0){
				if ((actors.elementAt(dex2)).level != (actors.elementAt(dex1)).level) {
					actors.setElementAt(actors.elementAt(dex1), dex2);
					actors.setElementAt(temp, dex1);
				}
			}else if(type==1){
				if ((actors.elementAt(dex2)).clanWar_point != (actors.elementAt(dex1)).clanWar_point) {
					actors.setElementAt(actors.elementAt(dex1), dex2);
					actors.setElementAt(temp, dex1);
				}
			}
		}
		
		public static void quickSortAll(Vector<CharInfo> actors,int type,int orderBy) {
			recQuickSortAll(actors, 0, actors.size() - 1,type,orderBy);
		}

		private static void recQuickSortAll(Vector<CharInfo> actors, int left, int right,int type,int orderBy) {
			try {
				if (right - left <= 0)
					return;
				else {
					long pivot = actors.elementAt(right).getPointLeoRank(type);
					int partition = partitionItAll(actors, left, right, pivot,type,orderBy);
					recQuickSortAll(actors, left, partition - 1,type,orderBy);
					recQuickSortAll(actors, partition + 1, right,type,orderBy);
				}

			} catch (Exception e) {
			}
		}

		private static int partitionItAll(Vector<CharInfo> actors, int left, int right, long pivot,int type,int orderBy) {
			int leftPtr = left - 1;
			int rightPtr = right;
			try {
				while (true) {
					if(orderBy==0){// sort tu thap den cao
						while (( actors.elementAt(++leftPtr)).getPointLeoRank(type) < pivot){
							//actors.elementAt(leftPtr).setRank(type, leftPtr);
						}
			
						while (rightPtr > 0&& (actors.elementAt(--rightPtr)).getPointLeoRank(type) > pivot){
							//actors.elementAt(rightPtr).setRank(type, rightPtr);
						}
						if (leftPtr >= rightPtr){
							break;
						}
						else{
							swapAll(actors, leftPtr, rightPtr,type);
						}
	
					}else{// sort tu cao xuong thap
						while (( actors.elementAt(++leftPtr)).getPointLeoRank(type) > pivot){
//							actors.elementAt(leftPtr).setRank(type, leftPtr);
						}
			
						while (rightPtr > 0&& (actors.elementAt(--rightPtr)).getPointLeoRank(type) < pivot){
//							actors.elementAt(rightPtr).setRank(type, rightPtr);
						}
						if (leftPtr >= rightPtr){
							break;
						}
						else{
							swapAll(actors, leftPtr, rightPtr,type);
						}

					}
				}
				swapAll(actors, leftPtr, right,type);
			} catch (Exception e) {
			}
			return leftPtr;
		}

		public static void swapAll(Vector<CharInfo> actors, int dex1, int dex2,int type) {
			CharInfo temp = actors.elementAt(dex2);
			if ((actors.elementAt(dex2)).getPointLeoRank(type) != (actors.elementAt(dex1)).getPointLeoRank(type)) {
				actors.setElementAt(actors.elementAt(dex1), dex2);
				actors.elementAt(dex1).setRank(type, dex2);
				actors.setElementAt(temp, dex1);
				temp.setRank(type, dex1);
			}
		}		
		public static boolean isNgayChan(){
			return isMonday()||isWednesay()||isFriday();
		}
		public static boolean isNgayLe(){
			return isTuesday()||isThursday()||isSaturday();
		}
		
		public static boolean isMonday(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Mon"));
			return isDay;
		}
		public static boolean isTuesday(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Tue"));
			return isDay;
		}
		public static boolean isWednesay(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Wed"));
			return isDay;
		}
		public static boolean isThursday(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Thu"));
			return isDay;
		}
		public static boolean isFriday(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Fri"));
			return isDay;
		}
		public static boolean isSaturday(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Sat"));
			return isDay;
		}
		public static boolean isSunday(){
			String nt=(new Date(System.currentTimeMillis())).toString();
			boolean isDay=(nt.startsWith("Sun"));
			return isDay;
		}
		public static int getHour(){
			Calendar cl = Calendar.getInstance();
			int iHour = cl.get(Calendar.HOUR_OF_DAY);
			return iHour;
		}
		public static int getMinute(){
			Calendar cl = Calendar.getInstance();
			int iMinute = cl.get(Calendar.MINUTE);
			return iMinute;
		}
		public static int getSecond(){
			Calendar cl = Calendar.getInstance();
			return cl.get(Calendar.SECOND);
		}
		public static class sortItemOption implements Comparator<ItemOption>{
			
			public int type=0;
			public sortItemOption(int type) {
				this.type=type;
			}
			
			public int compare(ItemOption o1, ItemOption o2) {
				 if(o1.getIdNhom()> o2.getIdNhom())
			         return 1;
				 else if(o1.getIdNhom()< o2.getIdNhom())
			         return -1;
			     return 0;
			}
		}
   public static <T> void sort(List<T> list, sortItemOption c) {
	   if(AdminHandler.isStopServer)
		   return;
        Object[] a = list.toArray();
        Arrays.sort(a, (Comparator)c);
        ListIterator i = list.listIterator();
        for (int j=0; j<a.length; j++) { 
         	ItemOption dt = (ItemOption)a[j];
            i.next();
            i.set(dt);
        }
    }
}
