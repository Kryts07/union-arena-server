package com.unionarena.sandbox;

import static com.unionarena.sandbox.MatchRules.*;

/** Conservative check for optional actions in the current phase. */
final class PhaseFlow {
    static boolean waitingFor(int choosing,int viewer){return choosing>=0&&choosing!=viewer;}
    /** A visibilidade acompanha o turno; bloqueios temporários só desativam o toque. */
    static boolean showAdvance(MatchRules g,int viewer){
        return g!=null&&g.winner<0&&g.turn==viewer;
    }
    static boolean mayAdvance(MatchRules g,int viewer,boolean controlling,boolean busy){
        return g!=null&&g.turn==viewer&&controlling&&!busy&&g.winner<0&&g.attacker==null
            &&(g.phase!=Phase.START||g.turnDrawn);
    }
    static boolean hasAction(MatchRules g,MatchEffects effects) {
        if(g.winner>=0 || g.attacker!=null)return true;
        Player p=g.p[g.turn];
        switch(g.phase) {
            case START:return !g.turnDrawn || p.ap()>0 && !p.in(Zone.DECK).isEmpty();
            case MOVEMENT:
                for(Card c:p.in(Zone.ENERGY))if(c.character()&&g.blank.allowed(g.turn,c,Zone.FRONT))return true;
                return false;
            case MAIN:
                for(Card t:g.blank.all())if(t.tet()&&effects.canActivate(g.turn,t))return true;
                if(g.blank.doubleReady(g.turn)&&p.in(Zone.HAND).stream().anyMatch(Card::duo))return true;
                for(Zone z:new Zone[]{Zone.FRONT,Zone.ENERGY})
                    for(Card c:p.in(z))if(effects.canActivate(g.turn,c))return true;
                for(Card c:p.in(Zone.HAND))if(c.raid() && p.energy()>=g.gifts.energy(g.turn,c) && p.ap()>=g.gifts.cost(g.turn,c))
                    for(Card base:effects.characters(g.turn))
                        if(!base.raid()&&g.blank.allowed(g.turn,c,base.zone) && base.name.equals(c.name))return true;
                for(Card c:p.in(Zone.HAND))
                    for(Zone z:new Zone[]{Zone.FRONT,Zone.ENERGY,Zone.SIDELINE})
                        if(g.canPlace(c,z))return true;
                return false;
            case ATTACK:
                for(Card c:p.in(Zone.FRONT))if(c.character() && !c.rest && g.blank.canAttack(c))return true;
                return false;
            default:return true;
        }
    }
    private PhaseFlow(){}
}
