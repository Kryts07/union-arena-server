package com.unionarena.sandbox;

import java.io.*;
import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Logical FL/EL indices never change. Public cell addresses are rank-major, A1=0.
 * Only the authority advances this mapping, independently of the deck RNG. */
final class WorldMap {
    static final int DECK_CELL=56, ABYSS=63, MEMORIAL=8, EX=15, SITE=35, KING=36;
    static final long LEGAL=(-1L<<24)&~(1L<<SITE|1L<<KING|1L<<DECK_CELL|1L<<ABYSS);
    private static final int[] INITIAL={41,51,52,46,32,26,29,39};
    final int[] cells=INITIAL.clone();
    boolean active;
    int memory=-1,land=-1,siteId=-1;
    private int occupied;
    static boolean legal(int cell){return cell>=0&&cell<64&&(LEGAL&(1L<<cell))!=0;}
    static int id(Zone z,int index){
        if(index<0||index>3)return -1;
        return z==FRONT?index:z==ENERGY?index+4:-1;
    }
    int cell(Zone z,int slot){
        if(!active)return -1;
        if(slot==-3)return EX;
        switch(z){
            case DECK:return DECK_CELL;
            case LIFE:return slot>=0&&slot<7?slot:-1;
            case SIDELINE:return MEMORIAL;
            case REMOVAL:return ABYSS;
            case MEMORY:return memory;
            case AP:return slot>=0&&slot<3?10+slot:-1;
            default:int i=id(z,slot);return i<0?-1:i==siteId?SITE:cells[i];
        }
    }
    int at(int cell){
        if(!active||cell<0)return -1;
        if(cell==SITE)return siteId;
        for(int i=0;i<8;i++)if(cells[i]==cell&&siteId!=i)return i;
        return -1;
    }
    static int draw(long available,Random dice){
        if(available==0)return -1;
        int n=dice.nextInt(Long.bitCount(available));
        while(n-->0)available&=available-1;
        return Long.numberOfTrailingZeros(available);
    }
    void settle(MatchRules g,int w,boolean resolved,boolean end,Random dice){
        if(!g.gifts.world(w)){
            active=false;occupied=0;memory=land=siteId=-1;return;
        }
        int now=0,site=-1;
        for(Card c:g.p[w].cards){
            int i=id(c.zone,c.slot);if(i<0)continue;
            now|=1<<i;
            if(c.zone==ENERGY&&c.is("019"))site=i;
        }
        update(now,site,g.blank.memory[w]!=null,g.gifts.sides[w].territory>0,resolved,end,dice);
    }
    void update(int now,int site,boolean sealed,boolean territory,boolean resolved,boolean end,Random dice){
        if(!active){
            System.arraycopy(INITIAL,0,cells,0,8);
            occupied=0;active=true;
        }
        siteId=site;
        long free=LEGAL;
        for(int cell:cells)free&=~(1L<<cell);
        if(!sealed||!legal(memory)||(free&(1L<<memory))==0)memory=-1;
        if(!territory||!legal(land)||land==memory||(free&(1L<<land))==0)land=-1;
        if(memory>=0)free&=~(1L<<memory);
        if(land>=0)free&=~(1L<<land);
        if(sealed&&memory<0){memory=draw(free,dice);if(memory>=0)free&=~(1L<<memory);}
        if(territory&&land<0){land=draw(free,dice);if(land>=0)free&=~(1L<<land);}
        // An intermediate prompt can still refill a slot (Raid, replacement or a chained effect).
        if(!resolved&&!end){occupied|=now;return;}
        int move=(end?255:occupied)&~now;
        int[] next=cells.clone();
        for(int i=0;i<8;i++)if((move&(1<<i))!=0&&free!=0){
            next[i]=draw(free,dice);free&=~(1L<<next[i]);
        }
        System.arraycopy(next,0,cells,0,8);occupied=now;
    }
    void write(DataOutputStream out)throws IOException{
        out.writeBoolean(active);if(!active)return;
        for(int c:cells)out.writeByte(c);
        out.writeByte(siteId);out.writeByte(memory);out.writeByte(land);
    }
    void read(DataInputStream in)throws IOException{
        active=in.readBoolean();if(!active){memory=land=siteId=-1;occupied=0;return;}
        for(int i=0;i<8;i++)cells[i]=in.readByte();
        siteId=in.readByte();memory=in.readByte();land=in.readByte();
        long used=0;
        if(siteId!=-1&&(siteId<4||siteId>7))throw new IOException("Trono inválido");
        for(int i=0;i<10;i++){
            int c=i<8?cells[i]:i==8?memory:land;
            if(i>=8&&c==-1)continue;
            if(!legal(c)||(used&(1L<<c))!=0)throw new IOException("Casa inválida");
            used|=1L<<c;
        }
    }
}
