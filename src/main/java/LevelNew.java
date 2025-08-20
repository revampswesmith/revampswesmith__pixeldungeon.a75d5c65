/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

import java.util.Arrays;

public class LevelNew {


    public static int WIDTH = 2;
    public static int HEIGHT = 2;
    public static int LENGTH = WIDTH * HEIGHT;

    public static  int[] NEIGHBOURS4 = {-WIDTH, +1, +WIDTH, -1};
    public static  int[] NEIGHBOURS8 = {+1, -1, +WIDTH, -WIDTH, +1+WIDTH, +1-WIDTH, -1+WIDTH, -1-WIDTH};
    public static  int[] NEIGHBOURS9 = {0, +1, -1, +WIDTH, -WIDTH, +1+WIDTH, +1-WIDTH, -1+WIDTH, -1-WIDTH};

//	protected static  float TIME_TO_RESPAWN	= 50;

//    private static  String TXT_HIDDEN_PLATE_CLICKS = "A hidden pressure plate clicks!";

    public static boolean resizingNeeded;
    public static int loadedMapSize;

    public int[] map;
    public static boolean[] visited = new boolean[LENGTH];
    public static boolean[] mapped = new boolean[LENGTH];
    public static boolean[] discoverable	= new boolean[LENGTH];

    public static boolean[] fieldOfView = new boolean[LENGTH];

    public boolean[] passable;
    public boolean[] losBlocking;
    public boolean[] flamable;
    public boolean[] secret;
    public boolean[] solid;
    public boolean[] avoid;
    public boolean[] water;
    public boolean[] pit;


    public LevelOrig.Feeling feeling = LevelOrig.Feeling.NONE;


    public int color1 = 0x004400;
    public int color2 = 0x88CC44;

    protected static boolean pitRoomNeeded = false;
    protected static boolean weakFloorCreated = false;

    private static  String MAP			= "map";
    private static  String VISITED		= "visited";
    private static  String MAPPED		= "mapped";
    private static  String ENTRANCE	= "entrance";
    private static  String EXIT		= "exit";
    private static  String HEAPS		= "heaps";
    private static  String PLANTS		= "plants";
    private static  String MOBS		= "mobs";
    private static  String BLOBS		= "blobs";


    public LevelNew() {
        map = new int[LENGTH];
        passable	= new boolean[LENGTH];
        losBlocking	= new boolean[LENGTH];
        flamable	= new boolean[LENGTH];
        secret		= new boolean[LENGTH];
        solid		= new boolean[LENGTH];
        avoid		= new boolean[LENGTH];
        water		= new boolean[LENGTH];
        pit			= new boolean[LENGTH];

    }

    public LevelNew(int[] v0, boolean[] v1, boolean[] v2, boolean[] v3, boolean[] v4,
                        boolean[] v5, boolean[] v6, boolean[] v7, boolean[] v8, boolean[] v9) {
        this.map = v0;
        this.passable = v1;
        this.losBlocking = v2;
        this.flamable = v3;
        this.secret = v5;
        this.solid = v6;
        this.avoid = v7;
        this.water = v8;
        this.pit = v9;
    }


    @Override
    public String toString() {
        String s = "";
        for (int i = 0; i < map.length; i++) {
            s += "map[" + i + "] = " + map[i] + ",";
        }
        s += "\n";
        for (int i = 0; i < passable.length; i++) {
            s += "passable[" + i + "] = " + passable[i] + ",";
        }
        s += "\n";
        for (int i = 0; i < flamable.length; i++) {
            s += "flamable[" + i + "] = " + flamable[i] + ",";
        }
        s += "\n";
        for (int i = 0; i < discoverable.length; i++) {
            s += "discoverable[" + i + "] = " + discoverable[i] + ",";
        }
        return s;
    }

    public boolean isPassable(int x) {
        if (0 <= x && x < passable.length) {
            return passable[x];
        } else {
            return false;
        }
    }

//    public Level(int[] map, boolean[] flamable, boolean[] passable) {
//        this.map = map;
//        this.flamable = flamable;
//        this.passable = passable;
//        this.visited = new boolean[LENGTH];
//        this.mapped = new boolean[LENGTH];
//    }

    public int tunnelTile() {
        return feeling == LevelOrig.Feeling.CHASM ? Terrain.EMPTY_SP : Terrain.EMPTY;
    }


    public int adjustPos( int pos ) {
        return (pos / loadedMapSize) * WIDTH + (pos % loadedMapSize);
    }

    public String tilesTex() {
        return null;
    }

    public String waterTex() {
        return null;
    }


    public int nMobs() {
        return 0;
    }


    private int getWaterTile( int pos ) {
        int t = Terrain.WATER_TILES;
        for (int j=0; j < NEIGHBOURS4.length; j++) {
            if ((Terrain.flags[map[pos + NEIGHBOURS4[j]]] & Terrain.UNSTITCHABLE) != 0) {
                t += 1 << j;
            }
        }
        return t;
    }

    public void destroy( int pos ) {
        if ((Terrain.flags[map[pos]] & Terrain.UNSTITCHABLE) == 0) {
            set( pos, Terrain.EMBERS );
        } else {
            boolean flood = false;
            set( pos, Terrain.EMBERS );
        }
    }


    public void set( int cell, int terrain ) {
        if (0 <= cell && cell < map.length) {
            map[cell] = terrain;
            int flags = Terrain.flags[terrain];
            passable[cell]		= (flags & Terrain.PASSABLE) != 0;
            losBlocking[cell]	= (flags & Terrain.LOS_BLOCKING) != 0;
            flamable[cell]		= (flags & Terrain.FLAMABLE) != 0;
            secret[cell]		= (flags & Terrain.SECRET) != 0;
            solid[cell]			= (flags & Terrain.SOLID) != 0;
            avoid[cell]			= (flags & Terrain.AVOID) != 0;
            pit[cell]			= (flags & Terrain.PIT) != 0;
        }

    }



    public static int distance( int a, int b ) {
        int ax = a % WIDTH;
        int ay = a / WIDTH;
        int bx = b % WIDTH;
        int by = b / WIDTH;
        return Math.max( Math.abs( ax - bx ), Math.abs( ay - by ) );
    }

    public static boolean adjacent( int a, int b ) {
        int diff = Math.abs( a - b );
        return diff == 1 || diff == WIDTH || diff == WIDTH + 1 || diff == WIDTH - 1;
    }

//	public String tileName( int tile ) {
//
//		if (tile >= Terrain.WATER_TILES) {
//			return tileName( Terrain.WATER );
//		}
//
//		if (tile != Terrain.CHASM && (Terrain.flags[tile] & Terrain.PIT) != 0) {
//			return tileName( Terrain.CHASM );
//		}
//
//		switch (tile) {
//		case Terrain.CHASM:
//			return "Chasm";
//		case Terrain.EMPTY:
//		case Terrain.EMPTY_SP:
//		case Terrain.EMPTY_DECO:
//		case Terrain.SECRET_TOXIC_TRAP:
//		case Terrain.SECRET_FIRE_TRAP:
//		case Terrain.SECRET_PARALYTIC_TRAP:
//		case Terrain.SECRET_POISON_TRAP:
//		case Terrain.SECRET_ALARM_TRAP:
//		case Terrain.SECRET_LIGHTNING_TRAP:
//			return "Floor";
//		case Terrain.GRASS:
//			return "Grass";
//		case Terrain.WATER:
//			return "Water";
//		case Terrain.WALL:
//		case Terrain.WALL_DECO:
//		case Terrain.SECRET_DOOR:
//			return "Wall";
//		case Terrain.DOOR:
//			return "Closed door";
//		case Terrain.OPEN_DOOR:
//			return "Open door";
//		case Terrain.ENTRANCE:
//			return "Depth entrance";
//		case Terrain.EXIT:
//			return "Depth exit";
//		case Terrain.EMBERS:
//			return "Embers";
//		case Terrain.LOCKED_DOOR:
//			return "Locked door";
//		case Terrain.PEDESTAL:
//			return "Pedestal";
//		case Terrain.BARRICADE:
//			return "Barricade";
//		case Terrain.HIGH_GRASS:
//			return "High grass";
//		case Terrain.LOCKED_EXIT:
//			return "Locked depth exit";
//		case Terrain.UNLOCKED_EXIT:
//			return "Unlocked depth exit";
//		case Terrain.SIGN:
//			return "Sign";
//		case Terrain.WELL:
//			return "Well";
//		case Terrain.EMPTY_WELL:
//			return "Empty well";
//		case Terrain.STATUE:
//		case Terrain.STATUE_SP:
//			return "Statue";
//		case Terrain.TOXIC_TRAP:
//			return "Toxic gas trap";
//		case Terrain.FIRE_TRAP:
//			return "Fire trap";
//		case Terrain.PARALYTIC_TRAP:
//			return "Paralytic gas trap";
//		case Terrain.POISON_TRAP:
//			return "Poison dart trap";
//		case Terrain.ALARM_TRAP:
//			return "Alarm trap";
//		case Terrain.LIGHTNING_TRAP:
//			return "Lightning trap";
//		case Terrain.GRIPPING_TRAP:
//			return "Gripping trap";
//		case Terrain.SUMMONING_TRAP:
//			return "Summoning trap";
//		case Terrain.INACTIVE_TRAP:
//			return "Triggered trap";
//		case Terrain.BOOKSHELF:
//			return "Bookshelf";
//		case Terrain.ALCHEMY:
//			return "Alchemy pot";
//		default:
//			return "???";
//		}
//	}

//	public String tileDesc( int tile ) {
//
//		switch (tile) {
//		case Terrain.CHASM:
//			return "You can't see the bottom.";
//		case Terrain.WATER:
//			return "In case of burning step into the water to extinguish the fire.";
//		case Terrain.ENTRANCE:
//			return "Stairs lead up to the upper depth.";
//		case Terrain.EXIT:
//		case Terrain.UNLOCKED_EXIT:
//			return "Stairs lead down to the lower depth.";
//		case Terrain.EMBERS:
//			return "Embers cover the floor.";
//		case Terrain.HIGH_GRASS:
//			return "Dense vegetation blocks the view.";
//		case Terrain.LOCKED_DOOR:
//			return "This door is locked, you need a matching key to unlock it.";
//		case Terrain.LOCKED_EXIT:
//			return "Heavy bars block the stairs leading down.";
//		case Terrain.BARRICADE:
//			return "The wooden barricade is firmly set but has dried over the years. Might it burn?";
//		case Terrain.SIGN:
//			return "You can't read the text from here.";
//		case Terrain.TOXIC_TRAP:
//		case Terrain.FIRE_TRAP:
//		case Terrain.PARALYTIC_TRAP:
//		case Terrain.POISON_TRAP:
//		case Terrain.ALARM_TRAP:
//		case Terrain.LIGHTNING_TRAP:
//		case Terrain.GRIPPING_TRAP:
//		case Terrain.SUMMONING_TRAP:
//			return "Stepping onto a hidden pressure plate will activate the trap.";
//		case Terrain.INACTIVE_TRAP:
//			return "The trap has been triggered before and it's not dangerous anymore.";
//		case Terrain.STATUE:
//		case Terrain.STATUE_SP:
//			return "Someone wanted to adorn this place, but failed, obviously.";
//		case Terrain.ALCHEMY:
//			return "Drop some seeds here to cook a potion.";
//		case Terrain.EMPTY_WELL:
//			return "The well has run dry.";
//		default:
//			if (tile >= Terrain.WATER_TILES) {
//				return tileDesc( Terrain.WATER );
//			}
//			if ((Terrain.flags[tile] & Terrain.PIT) != 0) {
//				return tileDesc( Terrain.CHASM );
//			}
//			return "";
//		}
//	}
}
