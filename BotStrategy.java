package com.unionarena.sandbox;

import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;

/** Uses only the bot's hand and public board information. */
final class BotStrategy {
    enum Kind {PLAY,REPLACE,RAID,ACTIVATE,DRAW,END}
    static final class Action {
        final Kind kind;final Card card,other;final Zone zone;
        Action(Kind k,Card c,Zone z,Card o){kind=k;card=c;zone=z;other=o;}
    }
    static double board(Card c) {
        double v=c.visibleBP()/1000.0+c.gen*.7;
        if(c.raid())v+=.7;
        if(c.impact || c.has("[Double Block]"))v+=.8;
        return v;
    }
    static double hand(Card c) {
        double v=c.visibleBP()/1000.0+c.gen*.8-c.cost*.3;
        if(c.energy==0 && c.gen>0)v+=2;
        if(c.raid())v+=1;
        if(c.has("[When Played]")||c.has("[Ao Entrar em Campo]"))v+=.7;
        return v;
    }
    static Card block(MatchRules g) {
        if(g.attacker==null)return null;
        Card best=null;double score=-100;
        for(Card c:g.blockers()) {
            double s;
            if(g.blank.displayCombat(c,g.attacker)>g.blank.displayCombat(g.attacker,c))s=10-board(c)*.2;
            else s=4-board(c)*.4-(g.attacker.impact?6:0);
            if(g.attacker.usedTurn.contains("damage2"))s+=3;
            if(s>score){score=s;best=c;}
        }
        int life=g.p[1-g.turn].in(Zone.LIFE).size();
        return score>3 || life<=2 && g.attacker.impact==false ? best:null;
    }
    static Card moveForward(MatchRules g,int who) {
        Player p=g.p[who];if(p.in(Zone.FRONT).size()>=4)return null;
        Card best=null;double score=0;
        for(Card c:p.in(Zone.ENERGY)) if(c.character()&&!g.shunsui.aizen(c)&&g.blank.allowed(who,c,Zone.FRONT)) {
            int after=p.energy()-c.gen-(c.extraGen?1:0)
                -(c.id.equals("official_bleach_037") && !c.rest?1:0);
            double s=board(c)-Math.max(0,3-after)*2;
            if(WdrDeck.stern(c)){
                boolean base=p.in(Zone.HAND).stream().anyMatch(x->x.raid()&&x.name.equals(c.name));
                if(after<4&&p.in(Zone.ENERGY).size()<4&&!c.raid())continue;
                if(base&&after>=4)s+=3;
            }
            if(s>score && after>=1){score=s;best=c;}
        }
        return best;
    }
    static double eventValue(MatchRules g,int who,Card c) {
        Player p=g.p[who],enemy=g.p[1-who];
        switch(c.id) {
            case "WDR-026":
                if(g.blank.front(1-who).stream().anyMatch(g.wdr::real))return 7;
                return g.blank.front(1-who).stream().anyMatch(x->x.visibleBP()<=3000)?4:-1;
            case "WDR-027":case "green_BLC-4-080":return p.ap()<3&&p.in(Zone.HAND).size()>1?5:-1;
            case "green_BLC-4-079":return 2.6;
            case "green_BLC-4-081":return g.blank.front(1-who).stream().anyMatch(x->x.visibleBP()<=5000)?6:-1;
            case "NGNL01-017":return g.blank.front(1-who).isEmpty()?-1:4;
            case "NGNL01-018":return p.in(Zone.SIDELINE).stream().anyMatch(x->x.matchesName("Sora")||x.matchesName("Shiro"))?3:-1;
            case "NGNL01-021":return 3;
            case "NGNL01-023":return g.blank.front(1-who).isEmpty()?-1:1;
            case "official_sao_065":case "official_bleach_064":
                int cap=p.in(Zone.FRONT).stream().anyMatch(x->x.name.equals("Kirito") || x.name.equals("Ichigo Kurosaki"))
                    || p.in(Zone.ENERGY).stream().anyMatch(x->x.name.equals("Kirito") || x.name.equals("Ichigo Kurosaki"))?5000:3000;
                return enemy.in(Zone.FRONT).stream().anyMatch(x->x.visibleBP()<=cap)?5:-5;
            case "official_sao_063":case "official_bleach_066":
                return 1.2*(3-p.ap())-1;
            case "official_sao_109":return p.in(Zone.ENERGY).isEmpty() && p.in(Zone.FRONT).isEmpty()?-2:1.5;
            default:return -2;
        }
    }
    static Action main(MatchRules g,MatchEffects effects,int who) {
        Player p=g.p[who];Action best=new Action(Kind.END,null,null,null);double bestScore=0;
        for(Card c:effects.field(who)) if(effects.canActivate(who,c)) {
            double s=2;
            if(g.gifts.world(who)&&g.gifts.rank(c)==6&&g.gifts.canCast(who,c)){
                for(Card x:p.in(Zone.SIDELINE))if(g.gifts.unavailable(who,x).isEmpty())s=Math.max(s,g.gifts.warValue(who,x));
            }
            if(c.id.equals("WDR-015"))s=8;
            if(c.id.equals("WDR-006"))s=p.in(Zone.HAND).size()>1?2:-1;
            if(c.id.equals("official_sao_045")) {
                boolean unlock=p.in(Zone.HAND).stream().anyMatch(x->x.energy==p.energy()+1 && x.cost<=p.ap());
                s=unlock?4:-2;
            } else if(c.id.equals("official_bleach_053"))s=p.in(Zone.HAND).size()>2?1:-1;
            else if(c.id.equals("official_bleach_104"))s=4;
            if(s>bestScore){bestScore=s;best=new Action(Kind.ACTIVATE,c,null,null);}
        }
        for(Card c:p.in(Zone.HAND)) {
            if(c.raid()&&!g.blank.free(who,c) && g.gifts.affordable(who,c)) {
                for(Card base:effects.characters(who)) if(!base.raid()&&g.blank.allowed(who,c,base.zone) && base.name.equals(c.name)) {
                    double s=5+board(c)-board(base)*.4;
                    if(s>bestScore){bestScore=s;best=new Action(Kind.RAID,c,null,base);}
                }
            }
            for(Zone z:new Zone[]{Zone.ENERGY,Zone.FRONT,Zone.SIDELINE}) if(g.canPlace(c,z)) {
                double s;
                if(z==Zone.SIDELINE)s=eventValue(g,who,c);
                else {
                    s=board(c)-c.cost*.35;
                    if(WdrDeck.stern(c)&&p.in(Zone.HAND).stream().anyMatch(x->x.raid()&&x.name.equals(c.name)))s+=1.6;
                    if(c.id.equals("WDR-006"))s+=1.4;
                    if(z==Zone.ENERGY)s+=c.gen*(p.energy()<4?3:0);
                    else s+=p.in(Zone.FRONT).isEmpty()?2:.5;
                }
                Card old=null;
                if(z!=Zone.SIDELINE && p.in(z).size()>=4) {
                    for(Card x:p.in(z))if(!x.tet()&&!x.is("019")&&(old==null || board(x)<board(old)))old=x;
                    if(old==null)continue;else s-=board(old)+1;
                }
                if(s>bestScore){bestScore=s;best=new Action(old==null?Kind.PLAY:Kind.REPLACE,c,z,old);}
            }
        }
        return best;
    }
    static int option(String title,String[] options) {
        if(title.equals("Trigger Raid") || title.equals("Posição do Raid"))return options.length-1;
        if(title.startsWith("Rukia"))return options.length-1;
        if(title.startsWith("Switch"))return 0;
        return 0;
    }
}
