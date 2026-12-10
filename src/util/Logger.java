package util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import server.TeamServer;
import data.Database;

public class Logger implements Runnable{
	public static int TYPE_LOGIN = 1;
	public static int TYPE_LOGOUT = 2;
	public static int TYPE_CHAT = 3;
	public static int TYPE_TRANSFER_MONEY = 4;
	public static int TYPE_BUY_AVATAR = 5;
	public static int TYPE_UPDATE_MONEY = 6;
	public static int TYPE_NAP_MONEY = 7;

	private static String TYPE_NAMES[] = { "", "[LOGIN]", "[LOGOUT]", "[CHAT]",
			"[TRANSFER MONEY]", "[BUY AVATAR]", "[UPDATE MONEY]", "[NAP MONEY]" };

	private static SimpleDateFormat dateFormat = new SimpleDateFormat(
			"yyyy/MM/dd hh:mm:ss");
	private static SimpleDateFormat dateFormat1 = new SimpleDateFormat(
			"yyyyMMdd");

	private static Logger hnd;
	private static List<LogItem> list;
	public static boolean exit;

	private Logger() {
		hnd = this;
		list = new Vector<LogItem>(1000);
		new Thread(this).start();
	}

	public static Logger getInstance() {
		if (hnd == null)
			new Logger();
		return hnd;
	}

	public static String toDateString(long datetime) {
		return dateFormat.format(new Date(datetime));
	}

	public static void log(int type, String username, String value, String text) {
		if (hnd == null)
			new Logger();
		LogItem log = hnd.new LogItem(type, username, value, text);
		list.add(log);
	}

	public static void writeToDB() {
		if (list != null && list.size() > 0) {
			try {
				Connection conn = Database.instance.getConnection();
				// conn.setAutoCommit(true);
				while (list.size() > 0) {
					LogItem log = list.remove(0);
					try {

						Statement stmt = conn.createStatement();
						String sql = "INSERT INTO board_log(logtime,type,username,value,text) VALUES('"
								+ dateFormat.format(new Date(log.time))
								+ "',"
								+ log.type
								+ ",'"
								+ log.username
								+ "','"
								+ log.value + "','" + log.text + "')";
						stmt.execute(sql);
						stmt.close();
						try {
							stmt.close();
						} catch (Exception e2) {
						}

					} catch (SQLException ex) {
						ex.printStackTrace();
					}finally {
						try {
							conn.close();
						} catch (Exception e2) {
							// TODO: handle exception
						}
					}
				}
				// Database.instance.closeConnection(conn);
			} catch (SQLException e) {
				e.printStackTrace();
			} 
		}
	}

	public static void writeToFile() {
		String st = "\t";
		if (list != null && list.size() > 0) {
			try {
				String filename = dateFormat1
						.format(new Date(list.get(0).time))
						+ ".txt";
				FileWriter outFile = new FileWriter("serverlog/" + filename,
						true);
				PrintWriter out = new PrintWriter(outFile);
				while (list.size() > 0) {
					LogItem log = list.remove(0);
					try {
						out.print(TYPE_NAMES[log.type]);
						out.print(st);
						out.print(dateFormat.format(new Date(log.time)));
						out.print(st);
						out.print(log.username);
						out.print(st);
						out.print(log.value);
						out.print(st);
						out.print(log.text);
						out.println();
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
				out.flush();
				out.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public static void logError(Exception e) {
		try {
			FileWriter outFile = new FileWriter("errorlog.txt", true);
			PrintWriter out = new PrintWriter(outFile);
			out.println(dateFormat.format(new Date()));
			e.printStackTrace(out);
			out.println();
			out.flush();
			out.close();
		} catch (IOException e1) {

			e1.printStackTrace();
		}

	}
	public static void logError(Exception e,String fileName) {
		try {
			FileWriter outFile = new FileWriter(fileName, true);
			PrintWriter out = new PrintWriter(outFile);
			out.println(dateFormat.format(new Date()));
			e.printStackTrace(out);
			out.println();
			out.flush();
			out.close();
		} catch (IOException e1) {

			e1.printStackTrace();
		}

	}
	public static void logStringWithDate(String st,String fileName){
		try {
			FileWriter outFile = new FileWriter(fileName, true);
			PrintWriter out = new PrintWriter(outFile);
			out.println(dateFormat.format(new Date()));
			out.print(st);
			out.println();
			out.flush();
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void logString(String st,String fileName){
		try {
			FileWriter outFile = new FileWriter(fileName, true);
			PrintWriter out = new PrintWriter(outFile);
//			out.println(dateFormat.format(new Date()));
			out.print(st);
			out.println();
			out.flush();
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void run() {
		while (TeamServer.running) {
			// writeToDB();
			writeToFile();
			try {
				Thread.sleep(1000 * 60);
			} catch (InterruptedException e) {
			}
		}
	}

	private class LogItem {
		public long time;
		public int type;
		public String username;
		public String value;
		public String text;

		public LogItem(int type, String username, String value, String text) {
			time = System.currentTimeMillis();
			this.type = type;
			this.username = username;
			this.value = value;
			this.text = text;
		}
	}

	// public static void main(String[] args) {
	//		
	// try {
	//			
	// FileWriter outFile = null;//new FileWriter("logfile.txt", true);
	// PrintWriter out = new PrintWriter(outFile);
	//
	// // Also could be written as follows on one line
	// // Printwriter out = new PrintWriter(new FileWriter(args[0]));
	// out.close();
	// // Write text to file
	// out.println("This is line 1");
	// out.println("This is line 2");
	// out.print("This is line3 part 1, ");
	// out.println("this is line 3 part 2");
	// out.close();
	// } catch (Exception e) {
	// e.printStackTrace();
	// logError(e);
	// }
	// }
}

/*
 * import java.io.BufferedWriter; import java.io.File; import
 * java.io.FileWriter; import java.io.IOException; import
 * java.text.SimpleDateFormat; import java.util.Calendar; import java.util.Date;
 * 
 * public class Logger {
 *//** No logging will be created. */
/*
 * public static final int NONE = 0;
 *//** Level 1 priority (high). */
/*
 * public static final int ERROR = 1;
 *//** Level 2 priority (medium). */
/*
 * public static final int INFO = 2;
 *//** Level 3 priority (low). */
/*
 * public static final int DEBUG = 3;
 *//** String values of priorities */
/*
 * public static final String[] PRIORITY_STRS = { "NONE", "ERROR", "INFO ",
 * "DEBUG" };
 * 
 * // Declare some default values
 *//** Default priority (if problems reading from the properties file. */
/*
 * public static final int DEFAULT_CONSOLE_PRIORITY = INFO;
 *//** Default value for file output. */
/*
 * public static final int DEFAULT_FILE_PRIORITY = DEBUG;
 *//** Default for showing a priority. */
/*
 * public static final boolean DEFAULT_SHOW_PRIORITY = false;
 * 
 * // declare keys are which are stored in the resources strings private static
 * final String KEY_LOG_CONSOLE_PRIORITY = "log.priority.console"; private
 * static final String KEY_LOG_FILE_PRIORITY = "log.priority.file"; private
 * static final String KEY_LOG_SHOW_PRIORITY = "log.show.priority";
 * 
 * // name of the log directory private static final String LOG_DIRECTORY =
 * "log";
 * 
 * // dont log constant. private static final String DONT_LOG = "-1";
 *//** Name of this class. */
/*
 * protected String className;
 *//** Priority of console logging. */
/*
 * protected int consolePriority;
 *//** Priority of file logging. */
/*
 * protected int filePriority;
 *//** If this is true then show the priority of the log as a String. */
/*
 * protected boolean showPriority;
 * 
 * // Date formatters (declare once for performance) private static final String
 * DATE_FORMAT_DIR = "yyyy_MM"; private static final String DATE_FORMAT_FILE =
 * "dd_MMM_yyyy"; private static final String DATE_FORMAT_LOG =
 * "yyyy/MM/dd hh:mm:ss:SSS"; private SimpleDateFormat dateFormatDir = null;
 * private SimpleDateFormat dateFormatFile = null; private SimpleDateFormat
 * dateFormatLog = null;
 *//**
 * Constructor which takes the class of the logged Class.
 * 
 * @param loggedClass
 */
/*
 * public Logger(Class loggedClass) { // Populate the class Name String
 * fullClassName = loggedClass.getName(); this.className =
 * fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
 * 
 * // Initilise simple date formatters this.dateFormatDir = new
 * SimpleDateFormat(DATE_FORMAT_DIR); this.dateFormatFile = new
 * SimpleDateFormat(DATE_FORMAT_FILE); this.dateFormatLog = new
 * SimpleDateFormat(DATE_FORMAT_LOG);
 * 
 * // Set up booleans initilise(); }
 *//**
 * Log an error message.
 * 
 * @param method
 *            Method in a class.
 * @param message
 *            Message to log.
 */
/*
 * public void error(String method, String message) { log(ERROR, method,
 * message); }
 *//**
 * Log an information message.
 * 
 * @param method
 *            Method in a class.
 * @param message
 *            Message to log.
 * 
 */
/*
 * public void info(String method, String message) { log(INFO, method, message);
 * }
 *//**
 * Log a debug message.
 * 
 * @param method
 *            Method in a class.
 * @param message
 *            Message to log.
 */
/*
 * public void debug(String method, String message) { // log(DEBUG, method,
 * message); }
 *//**
 * Simple log which will go in at INFO level.
 * 
 * @param message
 *            Message to log
 */
/*
 * public void log(String message) { // log (INFO, DONT_LOG, message); }
 *//**
 * Logs a stacktrace.
 * 
 * @param e
 *            Exception object.
 */
/*
 * public void stacktrace(Exception e) { error("Exception", e.getMessage()); }
 *//**
 * Intilise the priority level and booleans of where to output the logs.
 */
/*
 * private void initilise() {
 * 
 * // Set defaults consolePriority = DEBUG;// DEFAULT_CONSOLE_PRIORITY;
 * filePriority = NONE; // DEFAULT_FILE_PRIORITY; shutting this off for applets
 * until better solution showPriority = DEFAULT_SHOW_PRIORITY;
 * 
 * // read in priorities for console and file logging
 * 
 * TODO - Change this as there is a seperate server and API now. GameProperties
 * properties = GameProperties.getInstance();
 * 
 * if (properties != null) { consolePriority = properties.getInt
 * (KEY_LOG_CONSOLE_PRIORITY, DEFAULT_CONSOLE_PRIORITY); filePriority =
 * properties.getInt (KEY_LOG_FILE_PRIORITY, DEFAULT_FILE_PRIORITY);
 * showPriority = properties.getBoolean (KEY_LOG_SHOW_PRIORITY,
 * DEFAULT_SHOW_PRIORITY); }
 * 
 * 
 * // Create to see if top level "log" directory is created. //
 * FileUtils.createDirectory (LOG_DIRECTORY); }
 *//**
 * Method which performs the debug.
 * 
 * @param logPriority
 *            Priority of the log (should be between 1 and 3)
 * @param method
 *            Used to show class.method () in log. If this is equal to DONT_LOG
 *            then this isnt displayed.
 * @param message
 *            Message to log.
 */
/*
 * private void log(int logPriority, String method, String message) {
 * 
 * // Check priority // Create log message from priority, time stamp, classs &
 * message Calendar calender = Calendar.getInstance(); Date date =
 * calender.getTime();
 * 
 * // Create log Strings String timeStamp = dateFormatLog.format(date); String
 * classMethodStr = ""; String priorityStr = "";
 * 
 * if (!method.equals(DONT_LOG)) classMethodStr = className + "." + method +
 * "(): ";
 * 
 * // Create the priority string if required if (showPriority && logPriority > 0
 * && logPriority < 4 && !method.equals(DONT_LOG)) priorityStr =
 * PRIORITY_STRS[logPriority] + " ";
 * 
 * String logMessage = "[" + timeStamp + "] " + // timestamp priorityStr + //
 * error e.g. ERROR INFO DEBUG classMethodStr + // class and method message; //
 * actual message
 * 
 * if (logPriority <= consolePriority) writeToConsole(logMessage); if
 * (logPriority <= filePriority) writeToFile(logMessage, date); }
 *//**
 * Log to the console.
 * 
 * @param logMessage
 *            Log message which is going to the console
 */
/*
 * private void writeToConsole(String logMessage) {
 * System.out.println(logMessage); }
 *//**
 * Log to the console.
 * 
 * @param logMessage
 *            Message to log.
 * @param date
 *            Date reference for working out directory names etc.
 */
/*
 * private void writeToFile(String logMessage, Date date) { // Create to see if
 * top level "log" directory is created. createDirectory(LOG_DIRECTORY);
 * 
 * // Create the name of the directory and file char PS = File.separatorChar; //
 * path seperater String logDirectory = dateFormatDir.format(date); String
 * logFilename = "log_" + dateFormatFile.format(date) + ".txt";
 * 
 * // Create actual log file String fullFileName = LOG_DIRECTORY + PS +
 * logDirectory + PS + logFilename; File logFile = new File(fullFileName);
 * 
 * // Create the log directory if it doesn't exist createDirectory(LOG_DIRECTORY
 * + PS + logDirectory);
 * 
 * try { BufferedWriter fileout = null; // declare
 * 
 * if (logFile.exists()) { fileout = new BufferedWriter(new
 * FileWriter(fullFileName, true)); // true = append fileout.newLine(); } else
 * // else create the file fileout = new BufferedWriter(new
 * FileWriter(fullFileName));
 * 
 * // write text to file. fileout.write(logMessage); fileout.close(); } catch
 * (IOException ioe) { // if error don't worry (do nothing) } }
 * 
 * public static void createDirectory(String directory) { File logDirectory =
 * new File(directory); if (!logDirectory.isDirectory()) // creates new
 * directory if it doesn't exist logDirectory.mkdir(); } }
 */