package io;

public class CMD_SERVER {
	/**
	 * groupt
	 * 1: info actor
	 * 2: attack + xp, uplevl
	 * 3: changmap, get,uses item,
	 * 4:// actor pos
	 */
	/*public static final int LOGIN 					= 1;
	public static final int LOGOUT 					= 2;
	public static final int CHAT_TO 				= 4;
	public static final int MOVE 					= 4;
	public static final int REQUEST_CHAR_INFO		= 5;//1
	public static final int ATTACK_PLAYER 			= 6;//2
	public static final int REQUEST_MONSTER_INFO 	= 7;//1
	public static final int ATTACK_MONSTER 			= 9;//2
	
	public static final int SELECT_CHAR 			= 13;
	public static final int CREATE_CHAR 			= 14;
	public static final int GET_ITEM 				= 18;//3
	public static final int GET_POTION 				= 19;//3
	public static final int REQUEST_ITEM_INFO 		= 21;//1
	public static final int USE_POTION 				= 22;//3
	public static final int REQUEST_NPC_INFO 		= 23;//3
	public static final int BUY_ITEM_FROM_NPC 		= 24;//3
	public static final int CHAT 					= 27;//3
	public static final int SELL_ITEM 				= 28;//3
	public static final int USE_ITEM 				= 29;//3
	public static final int ADD_BASEPOINT 			= 34;//3
	public static final int ADD_SKILLPOINT 			= 36;//3
	public static final int REQUEST_REGISTER 		= 39;
	public static final int ADMIN 					= 47;
	public static final int CREATE_PARTY 			= 48;//3
	public static final int ADD_TO_PARTY 			= 49;//3
	public static final int KICK_PARTY 				= 50;//3
	public static final int USE_BUFF 				= 51;//3
	public static final int QUEST 					= 52;//3
	public static final int TALK_WITH_NPC 			= 53;//3
	public static final int FINISH_QUEST 			= 54;//3
	public static final int RESPONSE_QUEST 			= 55;//3
	public static final int INFO_QUEST_LOGIN 		= 56;//3
	public static final int NEW_H_MP 				= 60;//3
	public static final byte GIVE_ITEM_TO_GROUND 	= 61;//3
	
	public static final byte BUYT_ITEM_SHOP 		= 62;//3
	public static final byte USE_ITEM_SHOP 			= 63;//3
	
	public static final byte USE_ITEM_PK 			= 65;//3
	public static final byte TRADE 					= 66;//3
	public static final byte KILLER 				= 67;//3

	public static final byte PUT_ITEM_2_BAG 		= 68;//3
	public static final byte GET_ITEM_OUT_BAG 		= 69;//3
	public static final byte FINISH_PUT_ITEM_2_BAG 	= 70;//3
	public static final byte IMBUE_ITEM 			= 71;//3

	public static final byte REQUEST_MAIN_INFO 		= -2;//1
	public static final byte REQUEST_WEARING_INFO 	= -3;//1
	public static final byte REPAIR_ITEM 			= 72;//3
	public static final byte BUY_GEM_ITEM_FROM_NPC 	= 74;//3
	public static final byte ADD_ITEM_IMBUE 		= 75;//3
	public static final byte ADD_GEM_ITEM_IMBUE 	= 76;//3
	public static final byte DO_IMBUE_ITEM 			= 77;//3
	public static final byte SELL_GEM_ITEM 			= 78;//3
	public static final byte MOVE_TO_MAP 			= 79;//3
	public static final byte BUY_TICKET 			= 81;//3
	public static final byte UP_TO_BOARD 			= 82;//3
	public static final byte SHOP_ITEM 				= 84;//3
	public static final byte BUY_ITEM_SPECIAL 		= 85;//3
	public static final byte USE_ITEM_SPECIAL 		= 86;//3
	public static final byte AEO_ATTACK 			= 87;//2

	public static final byte BUFF_ATTACK 			= 89;//2
	public static final byte RQ_MAINCHAR_INFO 		= 88;//1

	public static final byte REQUEST_SELL_ITEM 		= 92;//3
	public static final byte DEPOSITE_SELL_ITEM 	= 93;//3
	public static final byte GET_DEPOSITE_ITEM 		= 94;//3
	public static final byte BUY_DEPOSITE_ITEM 		= 95;//3
	public static final byte GET_MONSTER_TEMPLATE 	= 100;//1
	public static final byte GET_MAINCHAR_INFO 		= -100;//1
	public static final byte LOAD_RES 				= 96;//3
	public static final byte CMD_ADD_FRIEND 		= 101;//3
	public static final byte CMD_GET_FRIENDLIST 	= 102;//3
	public static final byte CMD_GET_SMSNAP 		= 103;//3
	public static final byte CMD_CONFIG 			= 104;//3

	public static final byte CMD_LOCATION 			= 105;//3
	public static final byte CMD_ATTACK_MULTI_TARGET = 106;//2
	public static final byte CMD_NAP_SMS 			= 107;
	public static final byte CMD_DOWN_HORSE 		= 108;//3
	public static final byte CMD_LEAR_SKILL 		= 109;//3
	public static final byte CMD_READ_MESSAGE 		= 110;//3
	public static final byte CMD_SEND_MESSAGE 		= -5;//3
	public static final byte CMD_DEL_FRIEND 		= -6;//3
	public static final byte CMD_MEMBER_CLAN 		= -7;//3
	public static final byte CMD_GET_ICON_CLAN 		= -8;//3
	public static final byte CMD_REQUEST_CREATE_CLAN = -9;//3
	public static final byte CMD_CREATE_CLAN 		= -10;
	public static final byte CMD_INVITE_CLAN 		= -11;
	public static final byte CMD_GETINFO_CLAN 		= -12;
	public static final byte CMD_KICK_MEMBER_CLAN 	= -13;
	public static final byte CMD_DEL_CLAN 			= -14;
	public static final byte CMD_MEMBER_OUT_CLAN 	= -15;
	public static final byte CMD_SLOGAN_CLAN 		= -16;
	public static final byte CMD_MSG_CLAN 			= -17;
	public static final byte CMD_CHAT_CLAN 			= -18;
	public static final byte CMD_TOP 				= -19;
	public static final byte CMD_GIVE_MONEY_CLAN 	= -20;
	public static final byte CMD_GIVE_POTION_TO_GROUND = -21;
	public static final byte CMD_DETAIL_CHAR 		= -22;
	public static final byte CMD_GIVE_SPECIAL_GEM_ITEM = -23;
	
	public static final byte CMD_STRING_INFO		=-24;
	public static final byte CMD_ALERT_AUTO_OFF		=-26;
	public static final byte CMD_GET_WEAPONE_INFO	=-27;// gui card cho npc
	public static final byte CMD_CAPCHA				=-28;
	public static final byte INFO_CLAN_QUEST 		=-70;
	public static final byte CMD_SET_TAX			=-71;// gui card cho npc
	// chiem thanh
	public static final byte CMD_CARD_TOWN			=-25;// gui card cho npc
	public static final byte CMD_MENU 				=-30;// gui card cho npc
	public static final byte CMD_INPUT_TEXT			=-31;// gui card cho npc
	public static final byte CMD_POPUP				=-32;// gui card cho npc
	public static final byte CMD_WARP_GATE			=-33;// gui card cho npc
	public static final byte KHAM_ITEM				=-34;// gui card cho npc
	public static final byte QUEST_CLAN				=-37;
	public static final byte EP_NGOC				=-36;
	public static final byte START_GET_TOWN			=-38;
	public static final byte WEATHER				=-39;
	public static final byte GET_KEY				=-40;
	public static final byte GET_GEM				=-41;
	public static final byte EFF_KHAM				=-42;
	public static final byte DYNAMIC_OBJ			=-43;
	public static final short INFO_ANIMAL_CHAR		=-44;
	public static final short RIDE_ANIMAL			=-45;
	public static final short SOUND 				=-46;
	public static final short IMG_MONSTER			=-47;
	public static final short IMG_CLOTH 			=-48;
	public static final int DYNAMIC_NPC				=-50;// npc
*/	/// server
	public static final int LOGIN = 1;
	public static final int LOGIN_FAIL = 2;
	public static final int MAIN_CHAR_INFO = 3;
	public static final int MOVE = 4;
	public static final int CHAR_INFO = 5;
	public static final int PLAYER_ATTACK_PLAYER = 6;
	public static final int MONSTER_INFO = 7;
	public static final int PLAYER_OUT = 8;
	public static final int PLAYER_ATTACK_MONSTER = 9;
	public static final int MONSTER_ATTACK_PLAYER = 10;
	public static final int COME_HOME_DIE_NEW_ACOUNT= 11;
	public static final int CHANGE_MAP 				= 12;//3
	public static final int CHARLIST_FINISH_INTRO = 13;
	public static final int CREATE_CHAR_FAIL = 14;
	public static final int CHAR_WEARING = 15;
	public static final int CHAR_INVENTORY = 16;
	public static final int GET_ITEM 				= 18;//3
	public static final int MONSTER_DIE = 17;
	public static final int REMOVE_ACTOR = 20;
	public static final int NPC_INFO = 23;
	public static final int BUY_ITEM_FROM_NPC = 24;
	public static final int ITEM_TEMPLATE_TABLE = 25;
	public static final int MONSTER_TEMPLATE = 26;
	public static final int CHAT 					= 27;//3
	public static final int SELL_ITEM 					= 28;//3
	public static final int USE_ITEM 				= 29;//3
	public static final int SET_XP = 30;
	public static final int COME_HOME_WHEN_DIE 		= 31;//3
	public static final int SET_CHAR_PROPERTIES = 32;
	public static final int LEVEL_UP = 33;
	public static final int SKILL_INFO = 35;
	public static final int UPDATE_HP_MP = 36;
	public static final int SERVER_MESSAGE = 37;
	public static final int SERVER_INFO = 38;
	public static final int REQUEST_REGISTER 		= 39;
	public static final int ADMIN_COMMAND = 47;
	public static final int PARTY 			= 48;//3
	public static final int CHANGE_PK=49;
	public static final int LIST_INFO=50;
	public static final int QUEST 	=52;
	public static final int NOTIFY_INFO = 53;
	public static final int THACH_DAU = 54;
	public static final int LIST_NPC_SELL = 55;
	public static final int TIME_COUNT_DOWN = 60;
	public static final int CHAT_WORLD = 71;
	public static final byte BUFF_EFFECT = 89;
	public static final int SEND_INFO_GIFT = 61;
	public static final int LIST_ALERT = 62;
	public static final int TRADE = 63;
	public static final int CREATE_CLAN = 64;
	public static final int SELECT_CLAN_ICON = 65;
	public static final int CLAN = 66;
	public static final int UPGRADE_ITEM = 67;
	public static final int GHEP_AN = 68;
	public static final int PET_ATTACK = 69;
	public static final int GHEP_PHI_PHONG = 70;
	public static final int PET_BUFF = 71;
	// list user trong party
	/*public static final int INFO_NEXT_QUEST = 57;
	public static final int LIST_MONSTER_MAP = 58;
	public static final int GIFT_QUEST = 59;
	public static final byte DROP_LIST = 64;
	// moi
	public static final byte GEM_ITEM = 73;
	public static final byte XAPHU_TEMPLATE = 80;
	public static final byte BOSS_ATTACK = 83;
	public static final byte BUFF_ATTACK = 89;
	public static final byte SPECIAL_ITEM = 76;
	*/
	public static final byte ACTOR_DIE = 90;
	public static final byte WEARING_POINT = 91;
	
	public static final byte CMD_CONFIG = 104;// cau hinh danh cho ban j2me
	public static final byte CMD_FULL_SIZE=127;
	public static final byte ADMIN_GET_INFO_CCU=127;
	
	
	public static final int CMD_SET_ZOOM_LEVEL = -1;
	public static final int CMD_VIEW_WEARING_CHAR = -22;
	public static final int CMD_DYNAMIC_MENU = -30;
	public static final int CMD_POPUP	=-32;// gui card cho npc
	public static final int CMD_INPUT_TEXT = -31;
	public static final int KHAM_ITEM_OK = -35;
	public static final int WEATHER=-39;
	public static final int GET_KEY				=-40;
	public static final int DYNAMIC_NPC				=-50;// npc
	public static final int GET_ANY_IMAGE			=-51;// npc
	public static final int GET_ANY_BYTE_DATA		=-52;// npc
	public static final int GET_INFO_NAP = -53;
	public static final int UPDATE_IMG_DATA  = -54;
	public static final int REQUEST_NAP_TIEN = -56;
	public static final int GET_ALL_DATA = -57;
	public static final byte SET_AUTO = -59;
	
	public static final byte DYNAMIC_NEW_EFFECT			= -71;
	public static final int HUONG_DAN = -72;
	public static final int ADD_SKILL_BASIC_POINT = -72;
	public static final int CHAT_PLAYER = -73;
	public static final int GET_ANY_IMAGE_MAP			=-74;//
	public static final int GET_NAP_STORE_GOOGLE = -75;
	public static final int NAP_STORE_APPLE = -109;
	
	
	public static final int CMD_FRIEND_MANAGER 		= 101;//3
	public static final int CMD_BAO_TRI=-126;
	public static final int CMD_GET_CHUNK_DATA=-125;
	public static final int CMD_CHUNK = -126;
	public static final int SHOP_HAIR=-124;
	public static final int ITEM_INFO=21;

	public static final byte PET_EAT = -21;
	
}
