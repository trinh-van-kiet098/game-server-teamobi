package util;

import java.util.concurrent.TimeUnit;

public class Cout {

	public static void println(String str){
//		System.out.println(str);
//		System.out.println("");
	}
	
	public static void println(int str){
//		System.out.println(str+"");
	}
	
	public static void println(boolean str){
//		System.out.println(str);
	}
	
	public static void println(long str){
//		System.out.println(str);
	}
	
	
	public static void println(String tile, String str){
		//System.out.println(tile+" >>>>>>>>> : "+str);
	}
	
	//System.err.println

	public static void Debug(String str){
//		System.err.println(">>> : "+str);
	}
	
	   public static long convertMilisecondToHour(long milisecond){
			return  TimeUnit.MILLISECONDS.toHours(milisecond);
		}
	   public static long convertHourToMilisecond(int hour){
			return hour*3600000;
		}
		
		public static long convertMinuteToMilisecond(int minute){
//			return minute*600;
			return minute*60000;
		}
		
		public static long convertSecondToMilisecond(int minute){
			return minute*1000;
		}
		
		public static long convertMilisecondToSecond(long minute){
			return minute/1000;
		}
		public static String replaceString(String info){
			  return info.replaceAll("[^a-zA-Z0-9]","");
		}
		
		public static String replaceStringNumber(String info){
			  return info.replaceAll("[^0-9]","");
		}
		
}
