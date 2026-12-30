package com.unionarena.sandbox;

import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Rules for the green BLEACH deck. Choices use the same resolver in every mode. */
final class ShunsuiRules {
    final MatchRules g;
    final Player[] p;
    MatchEffects e;
    ShunsuiRules(MatchRules game){g=game;p=g.p;}
    boolean is(Card c,String code){return c!=null&&c.id.equals("green_"+code);}
    boolean green(Card c){return c!=null&&ShunsuiDeck.owns(c.id);}
    boolean affinity(Card c){return is(c,"BLC-4-076")||is(c,"BLC-4-077")||is(c,"BLC-4-081");}
    boolean aizen(Card c){return is(c,"BLC-4-060");}
    boolean step(Card c){return is(c,"BLC-4-065");}
    boolean shunsui(Card c){return c.character()&&c.name.equals("Shunsui Kyoraku");}
    boolean nanao(Card c){return c.character()&&c.name.equals("Nanao Ise");}
    boolean named(int w,String name){return p[w].hasName(name);}
    String discount(int w){return "green:discount:"+w;}
    String shinken(int w){return "green:shinken:"+w;}
    void start(){
        g.blank.used.removeIf(k->k.startsWith("green:discount:")||k.startsWith("green:shinken:"));
    }
    int cost(int w,Card c){return Math.max(0,c.cost-(affinity(c)&&g.blank.used.contains(discount(w))?1:0));}
    void played(int w,Card c){
        if(affinity(c))g.blank.used.remove(discount(w));
    }
    boolean canPlace(int w,Card c,Zone z){
        if(aizen(c)&&z==FRONT)return false;
        return !is(c,"BLC-4-081")||named(w,"Shunsui Kyoraku");
    }
    int bonus(Card c){
        if(!step(c)||c.controller==null||c.controller.game==null)return 0;
        Player a=c.controller;
        if(g.turn!=a.owner)return 0;
        for(Card x:a.in(ENERGY))if(shunsui(x))return 1500;
        return 0;
    }
    List<Card> field(int w){return e.field(w);}
    List<Card> matching(Collection<Card> cards,java.util.function.Predicate<Card> f){
        List<Card> out=new ArrayList<>();for(Card c:cards)if(f.test(c))out.add(c);return out;
    }
    List<Card> top(int w,int count){
        List<Card> deck=p[w].in(DECK),out=new ArrayList<>();
        for(int i=deck.size()-1;i>=0&&out.size()<count;i--)out.add(deck.get(i));
        return out;
    }
    void order(int w,List<Card> left,boolean bottom,Runnable done){
        if(left.isEmpty()){done.run();return;}
        if(left.size()==1){
            Card c=left.get(0);if(bottom)putBottom(w,c);else putTop(w,c);done.run();return;
        }
        e.choose(w,bottom?"Escolha a próxima carta para o fundo":"Escolha a próxima carta para o topo",left,false,c->{
            left.remove(c);if(bottom)putBottom(w,c);else putTop(w,c);order(w,left,bottom,done);
        });
    }
    // First selected is the first card drawn for top ordering, or the bottommost for bottom ordering.
    void putBottom(int w,Card c){p[w].bottom(c);}
    void putTop(int w,Card c){
        Player a=p[w];a.cards.remove(c);a.cards.add(c);
    }
    void inspectSearch(int w,boolean affinity,Runnable done){
        List<Card> seen=top(w,3),valid=matching(seen,c->affinity?
            green(c)&&!c.type.equals("Event")&&!c.type.equals("Site")&&!aizen(c):
            green(c)&&(c.type.equals("Event")||c.type.equals("Site")));
        e.choose(w,"Olhe o topo · revele até 1 carta",valid,true,pick->{
            if(pick!=null){g.blank.reveal(pick,"Carta revelada");p[w].move(pick,HAND);}
            seen.remove(pick);
            order(w,seen,true,()->{if(pick!=null)e.discard(w,1,done);else done.run();});
        });
    }
    void peekOne(int w,Runnable done){
        List<Card> seen=top(w,1);if(seen.isEmpty()){done.run();return;}
        Card c=seen.get(0);
        e.ui.effectOption(w,"Topo do deck · "+c.name,new String[]{"Manter no topo","Colocar no fundo"},i->{
            if(i==1)putBottom(w,c);done.run();
        });
    }
    void play(int w,Card c,Runnable done){
        if(is(c,"BLC-4-064")){inspectSearch(w,false,done);return;}
        if(is(c,"BLC-3-007")){inspectSearch(w,true,done);return;}
        if(is(c,"BLC-4-067")){
            List<Card> seen=top(w,3);
            e.choose(w,"Envie até 1 das 3 cartas à Sideline",seen,true,pick->{
                if(pick!=null)p[w].move(pick,SIDELINE);
                seen.remove(pick);order(w,seen,false,done);
            });return;
        }
        if(is(c,"BLC-4-066")){
            e.choose(w,"Envie 1 carta da mão à Sideline para consultar e comprar",g.blank.costs(w),true,x->{
                if(x==null){done.run();return;}
                g.gifts.discard(w,x,()->peekOne(w,()->{e.draw(w,1);done.run();}));
            });return;
        }
        if(aizen(c)){
            List<Card> other=matching(e.characters(w),x->!x.name.equals("Sosuke Aizen"));
            e.choose(w,"Mova até 1 outro personagem",other,true,x->{
                if(x!=null)moveOther(w,x,done);else done.run();
            });return;
        }
        if(is(c,"BLC-4-069")){g.blank.used.add(discount(w));done.run();return;}
        if(is(c,"BLC-4-077")){
            e.choose(w,"Recupere até 1 Shinken Hakkyoken",matching(p[w].in(SIDELINE),x->is(x,"BLC-4-079")),true,x->{
                if(x!=null)p[w].move(x,HAND);done.run();
            });return;
        }
        if(is(c,"BLC-4-079")){g.blank.used.add(shinken(w));shinkenEffect(w,done);return;}
        if(is(c,"BLC-4-080")){e.readyAp(w,2);done.run();return;}
        if(is(c,"BLC-4-081")){
            g.blank.hostile(w,c,"Envie 1 personagem de até 5000 BP à Sideline",5000,false,0,()->
                e.choose(w,"Ative até 1 Katen ou Kyokotsu",matching(p[w].in(ENERGY),x->affinity(x)&&x.type.equals("Site")),true,x->{
                    if(x!=null)x.ready(false);done.run();
                }));return;
        }
        done.run();
    }
    void moveOther(int w,Card x,Runnable done){
        Zone z=x.zone==FRONT?ENERGY:FRONT;
        if(!g.blank.allowed(w,x,z)){done.run();return;}
        Runnable move=()->{p[w].move(x,z);done.run();};
        if(p[w].in(z).size()<4)move.run();
        else e.choose(w,"Linha cheia · escolha para Remoção",matching(p[w].in(z),y->!y.tet()),false,old->{
            if(old==null){done.run();return;}p[w].move(old,REMOVAL);move.run();
        });
    }
    void shinkenEffect(int w,Runnable done){
        e.ui.effectOption(w,"Shinken Hakkyoken",new String[]{"Comprar 1 carta","Fortalecer Nanao"},i->{
            Runnable finish=()->e.choose(w,"Coloque Shunsui ou Nanao em Rest para ativar 1 AP",
                matching(e.characters(w),x->!x.rest&&(shunsui(x)||nanao(x))),true,x->{
                    if(x!=null){x.rest=true;e.readyAp(w,1);}done.run();
                });
            if(i==0){e.draw(w,1);finish.run();}
            else e.choose(w,"Escolha até 1 Nanao · +3000 BP e Impact (1)",matching(e.characters(w),this::nanao),true,x->{
                if(x!=null){g.gifts.buff(x,3000);x.impact=true;}finish.run();
            });
        });
    }
    boolean canActivate(int w,Card c){
        if(g.turn!=w||g.phase!=Phase.MAIN||g.attacker!=null||c.character()&&g.blank.silence[w]||!field(w).contains(c))return false;
        if(aizen(c))return c.zone==ENERGY && p[w].in(FRONT).size()<4 &&
            matching(p[w].in(FRONT),x->x.character()&&!x.tet()&&!x.rest).size()>=2;
        if(step(c))return c.rest&&!c.usedTurn.contains("nanao")&&g.blank.used.contains(shinken(w));
        if(is(c,"BLC-4-068"))return c.zone==FRONT&&c.rest&&!c.usedTurn.contains("shunsui")&&p[w].ap()>0;
        if(is(c,"BLC-4-076")||is(c,"BLC-4-077"))return c.zone==ENERGY&&!c.rest;
        return false;
    }
    void main(int w,Card c,Runnable done){
        if(!canActivate(w,c)){done.run();return;}
        if(aizen(c)){
            List<Card> pool=matching(p[w].in(FRONT),x->x.character()&&!x.tet()&&!x.rest);
            e.choose(w,"Coloque o primeiro personagem em Rest",pool,true,a->{
                if(a==null){done.run();return;}pool.remove(a);
                e.choose(w,"Coloque o segundo personagem em Rest",pool,true,b->{
                    if(b!=null&&a!=b&&canActivate(w,c)&&p[w].in(FRONT).containsAll(Arrays.asList(a,b))&&!a.rest&&!b.rest){a.rest=true;b.rest=true;p[w].move(c,FRONT);}done.run();
                });
            });return;
        }
        if(step(c)){c.ready(false);c.usedTurn.add("nanao");done.run();return;}
        if(is(c,"BLC-4-068")){
            p[w].pay(1);c.ready(false);c.usedTurn.add("shunsui");
            e.choose(w,"Coloque até 1 personagem adversário em Rest",
                matching(p[1-w].in(FRONT),x->x.character()&&!x.rest&&g.blank.legal(w,c,x)),true,x->{
                    if(x==null)done.run();else g.blank.target(w,c,x,()->{x.rest=true;done.run();},done);
                });return;
        }
        c.rest=true;p[w].move(c,SIDELINE);
        if(is(c,"BLC-4-076")){
            e.choose(w,"Jogue até 1 Shunsui verde da Sideline em Active",
                matching(p[w].in(SIDELINE),x->green(x)&&shunsui(x)&&x.energy<=2&&!x.raid()),true,x->{
                    if(x!=null&&p[w].in(ENERGY).size()<4){
                        p[w].move(x,ENERGY);x.rest=false;e.enqueuePlay(w,x,null);
                    }done.run();
                });return;
        }
        List<Card> cards=field(w);cards.addAll(p[w].in(AP));
        e.choose(w,"Coloque até 1 carta sua em Active",matching(cards,x->x.rest),true,x->{
            if(x!=null)x.ready(false);
            e.choose(w,"Escolha até 1 personagem · +1000 BP",e.characters(w),true,y->{
                if(y!=null)g.gifts.buff(y,1000);done.run();
            });
        });
    }
    void attack(int w,Card c){
        if(aizen(c))g.queue.add(w,"Sosuke Aizen · Ao Atacar",d->{e.draw(w,1);d.run();});
    }
    void afterAttack(int w,Card c){
        if(!is(c,"BLC-4-069")||c.zone!=FRONT)return;
        Set<String> unique=new HashSet<>();
        for(Card x:p[w].in(SIDELINE))if(green(x)&&(x.type.equals("Event")||x.type.equals("Site")))unique.add(x.id);
        if(unique.size()<4)return;
        g.queue.add(w,"Shunsui · ao final do ataque",d->{
            List<Card> pool=matching(p[w].in(ENERGY),x->x.character()&&!x.tet());
            e.choose(w,"Troque Shunsui com até 1 personagem da Energy Line",pool,true,x->{
                if(x!=null&&c.zone==FRONT){
                    int a=c.slot,b=x.slot;x.usedTurn.remove("fairy:energy");c.zone=ENERGY;c.slot=b;x.zone=FRONT;x.slot=a;
                    p[w].moves.moved(w,c,FRONT,ENERGY,a,b);
                    p[w].moves.moved(w,x,ENERGY,FRONT,b,a);
                }d.run();
            });
        });
    }
    void color(int w,Card c,Runnable done){
        List<Card> pool=matching(p[w].in(HAND),x->green(x)&&x.character()&&x.energy<=2&&x.cost==1&&!x.raid());
        e.choose(w,"COLOR · jogue até 1 personagem verde em Active",pool,true,x->{
            if(x==null){done.run();return;}
            List<Zone> zones=new ArrayList<>();
            if(p[w].in(FRONT).size()<4&&!aizen(x))zones.add(FRONT);
            if(p[w].in(ENERGY).size()<4)zones.add(ENERGY);
            if(zones.isEmpty()){done.run();return;}
            String[] names=new String[zones.size()];for(int i=0;i<names.length;i++)names[i]=zones.get(i)==FRONT?"Front Line":"Energy Line";
            e.ui.effectOption(w,"Posição do personagem",names,i->{p[w].move(x,zones.get(i));x.rest=false;e.enqueuePlay(w,x,null);done.run();});
        });
    }
    
}
