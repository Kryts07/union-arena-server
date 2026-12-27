package com.unionarena.sandbox;

/** Ranks e diferenças da hierarquia. Zero representa ausência de Exeed. */
final class ExeedLaw {
    static int external(int printedBP,boolean raid) {
        int rank=Math.max(2,Math.min(16,18-Math.max(0,printedBP)/500));
        return raid?Math.max(2,rank-1):rank;
    }
    static int extraCost(int source,int target) {
        if(source==0||target==0)return 0;
        int difference=source-target;
        return difference<=0?0:difference<=2?1:-1;
    }
    static int humanity(int own,int enemy) {
        return own==16&&enemy>0?1000*Math.max(0,(own-enemy)/3):0;
    }
    static int consultation(int rank) {
        return rank>=13?2:rank>=7?3:rank>=2?4:0;
    }
}
