package real;

import java.util.Hashtable;

public class AnimationData {
	short bossIDTemplate;
	byte idSkill;
//	byte nAnmi;
	byte[][] dUp;
	byte[][] dDown;
	public static Hashtable<Short, AnimationData> hAniData = new Hashtable<Short, AnimationData>();

	public AnimationData(short idBoss, byte id, /*byte soluong,*/ byte[][] up, byte[][] down) {
		bossIDTemplate = idBoss;
		idSkill = id;
//		nAnmi = soluong;
		dUp = up;
		dDown = down;
	}

	public static void loadAnimationData() {

		// AnimationData skill7 = new AnimationData((short) 76, (byte) 7, (byte)
		// 1,
		// new byte[][] { { 0, 0, 0, 13, 13, 9, 9, 11, 12, 14, 14, 14 } },
		// new byte[][] { { 16, 16, 29, 34, 30, 31, 32, 33, 36, 36, 36, 34, 34,
		// 34 } });
		// hAniData.put((byte) 7, skill7);
		// AnimationData skill4 = new AnimationData((short) 76, (byte) 4, (byte)
		// 1,
		// new byte[][] { { 0, 0, 0, 5, 6, 21, 21, 21, 7, 7, 7, 8, 8, 8 } },
		// new byte[][] { { 16, 16, 16, 22, 22, 23, 24, 25, 25, 25, 29, 29, 26,
		// 27, 28, 28, 28 } });
		// hAniData.put((byte) 4, skill4);
		// AnimationData skill5 = new AnimationData((short) 77, (byte) 5, (byte)
		// 1,
		// new byte[][] { { 4, 4, 4, 4, 5, 5, 6, 7, 7, 5, 6, 7, 8, 8, 8, 9, 9, 9
		// } }, new byte[][] { { 13, 13, 13,
		// 13, 15, 15, 15, 16, 16, 17, 17, 17, 15, 15, 15, 16, 17, 18, 18, 19,
		// 19, 19, 19, 19 } });
		// hAniData.put((byte) 5, skill5);
		// AnimationData skill6 = new AnimationData((short) 77, (byte) 6, (byte)
		// 1,
		// new byte[][] { { 22, 22, 22, 33, 33, 33, 22, 22, 22, 33, 33, 33, 23,
		// 23, 23, 23 } },
		// new byte[][] { { 27, 27, 27, 32, 32, 32, 27, 27, 27, 32, 32, 32, 31,
		// 31, 31, 31 } });
		// hAniData.put((byte) 6, skill6);
		AnimationData skill10 = new AnimationData((short) 98, (byte) 10,
				/* (byte) 1, */ new byte[][] {
					{ 4,4,4,5,5,5,4,4,4,4,6,6,6, },
					{ 7,7,7,7,7,8,8,8,8,8,8  } },
				new byte[][] {
						{15,15,15,16,16,16,15,15,15,15,17,17,17 },
						{ 18,18,18,18,18,19,19,19,19,19,19 } });
		hAniData.put((short)10,skill10);
		AnimationData skill8 = new AnimationData((short) 98, (byte) 8,
				new byte[][] {
						{ 21,21,21,22,22,22,25,25,25,22,22,22 },
						{ 4,4,4,4,4,4,5,5,5,5,5,5,4,4,4,4,4,4,6,6,6,6,6,6 },
						{ 7,7,7,7,7,7,7,7,7,7,8,8,8,8,8,8,8,8,8,8,8  } },
				new byte[][] {
						{ 24,24,24,23,23,23,24,24,24,26,26,26 },
						{ 15,15,15,15,15,15,16,16,16,16,16,16,15,15,15,15,15,15,17,17,17,17,17,17 },
						{ 18,18,18,18,18,18,18,18,18,18,19,19,19,19,19,19,19,19,19,19,19 } });
		hAniData.put((short) 8, skill8);
//		AnimationData skill9 = new AnimationData((short) 98, (byte) 9,
//				/* (byte) 1, */ new byte[][] {
//			{27,27,27,28,28,28,29,29,29,30,30,30,31,31,31,32,32,32,33,33,33,33,33,33,33},
//			{ 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8 } },
//				new byte[][] {
//				{34,34,34,35,35,35,36,36,36,37,37,37,38,38,38,39,39,39,40,40,40,40,40,40,40},	
//				{ 18, 18, 18, 18, 18, 18, 18, 18, 18, 18, 19, 19, 19, 19, 19, 19, 19, 19, 19, 19, 19 } });
//		hAniData.put((short)9,skill9);
		AnimationData skill9 = new AnimationData((short) 98, (byte) 1,
				new byte[][] { 
				{0,0,0,0,0,0,0,1,1,1,1,1,1,1},
				/*{27,27,27,28,28,28,29,29,29,30,30,30,31,31,31,32,32,32,33,33,33,33,33,33,33},
				{8,8,8,8,8,8,8,8,8,8,8 }*/},
				new byte[][] {
				{ 10,10,10,10,10,10,10,11,11,11,11,11,11,11},
				/*{ 34,34,34,35,35,35,36,36,36,37,37,37,38,38,38,39,39,39,40,40,40,40,40,40,40},
				{ 19,19,19,19,19,19,19,19,19,19,19}*/});
		hAniData.put((short)9, skill9);
		AnimationData skill11 = new AnimationData((short) 91, (byte) 11,
				new byte[][] { 
				{20,20,20,21,21,21,22,22,22,23,23,23}
				},
				new byte[][] {
				{24,24,24,25,25,25,26,26,26,27,27,27}
				});
		hAniData.put((short)11, skill11);
		AnimationData skill12 = new AnimationData((short) 91, (byte) 12,
				new byte[][] { 
				{0,0,0,4,4,4,4,5,5,5,6,6,6,7,7,7,18,18,18},
				},
				new byte[][] {
				{9,9,9,13,13,13,13,14,14,14,15,15,15,16,16,16,19,19,19},
				});
		hAniData.put((short)12, skill12);	
		AnimationData skill13 = new AnimationData((short) 91, (byte) 13,
				new byte[][] { 
				{0,0,0,4,4,4,4,5,5,5,6,6,6,7,7,7,18,18,18},
				},
				new byte[][] {
				{9,9,9,13,13,13,13,14,14,14,15,15,15,16,16,16,19,19,19},
				});
		hAniData.put((short)13, skill13);
		AnimationData skill14 = new AnimationData((short) 74, (byte) 14,
				new byte[][] { 
				{0,0,0,0,5,5,5,6,6,6,7,7,7,8,8,9,9,9,10,10,11,11,12,12,12,13,13,14},
				},
				new byte[][] {
				{15,15,15,15,18,18,18,19,19,19,20,20,20,21,21,22,22,22,23,23,24,24,25,25,25,26,26,27},
				});
		hAniData.put((short)14, skill14);
		AnimationData skill15 = new AnimationData((short) 74, (byte) 15,
				new byte[][] { 
				{0,0,0,0,5,5,5,6,6,6,7,7,7,8,8,9,9,9,10,10,11,11,12,12,12,13,13,14},
				},
				new byte[][] {
				{15,15,15,15,18,18,18,19,19,19,20,20,20,21,21,22,22,22,23,23,24,24,25,25,25,26,26,27},
				});
		hAniData.put((short)15, skill15);
		AnimationData skill16 = new AnimationData((short) 74, (byte) 16,
				new byte[][] { 
				{0,0,0,0,10,10,10,10,11,11,11,12,12,13,14,14},
				},
				new byte[][] {
				{15,15,15,15,23,23,23,23,24,24,24,25,25,26,27,27},
				});
		hAniData.put((short)16, skill16);
		AnimationData skill17 = new AnimationData((short) 139, (byte) 17,
				new byte[][] { 
				{0,0,11,11,12,13,13,14,15,15,16,17,18,18},
				},
				new byte[][] {
				{20,20,24,24,25,26,26,27,28,28,29,30,31,31},
				});
		hAniData.put((short)17, skill17);
		AnimationData skill18 = new AnimationData((short) 139, (byte) 18,
				new byte[][] { 
				{0,0,11,11,12,13,13,14,15,15,16,17,18,18},
				},
				new byte[][] {
				{20,20,24,24,25,26,26,27,28,28,29,30,31,31},
				});
		hAniData.put((short)18, skill18);
		AnimationData skill19 = new AnimationData((short) 139, (byte) 19,
				new byte[][] { 
				{4,5,6,7,8,9,9,10,10,10},
				},
				new byte[][] {
				{4,5,6,7,8,9,9,10,10,10},
				});
		hAniData.put((short)19, skill19);
		AnimationData skill20 = new AnimationData((short) 139, (byte) 20,
				new byte[][] {
				{4,5,6,7,8,9,9,10,10,10},
				},
				new byte[][] {
				{4,5,6,7,8,9,9,10,10,10},
				});
		hAniData.put((short)20, skill20);
		AnimationData skill21 = new AnimationData((short) 181, (byte) 21,
				new byte[][] { 
				{0,0,0,4,4,4,5,5,5,5,5},
				},
				new byte[][] {
				{0,0,0,6,6,6,6,7,8,9,9,10},
				});
		hAniData.put((short)21, skill21);
		AnimationData skill22 = new AnimationData((short) 181, (byte) 22,
				new byte[][] { 
				{12,12,12,16,16,16,17,17,17,17,17},
				},
				new byte[][] {
				{12,12,12,18,18,18,18,18,19,20,21,21,22},
				});
		hAniData.put((short)22, skill22);
		AnimationData skill23 = new AnimationData((short) 181, (byte) 23,
				new byte[][] { 
				{12,12,12,16,16,16,17,17,17,17,17},
				},
				new byte[][] {
				{12,12,12,18,18,18,18,18,19,20,21,21,22},
				});
		hAniData.put((short)23, skill23);
		AnimationData skill24 = new AnimationData((short) 181, (byte) 24,
				new byte[][] { 
				{12,12,12,16,16,16,17,17,17,17,17},
				},
				new byte[][] {
				{12,12,12,18,18,18,18,18,19,20,21,21,22},
				});
		hAniData.put((short)24, skill24);
	}
}
