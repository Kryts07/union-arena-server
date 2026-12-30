package com.unionarena.sandbox;

import java.util.*;
import java.util.function.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** All choices use the duel's private decision queue. Counters live on the replicated ledger. */
final class WdrRules {
    final MatchRules g;
    final Player[] p;
    final BlankRules b;
    WdrRules(MatchRules game){g=game;p=g.p;b=g.blank;}
    String key(int w,String ability){return "wdr:"+w+":"+ability;}
    boolean available(int w,String ability){return !b.used.contains(key(w,ability));}
    void spend(int w,String ability){b.used.add(key(w,ability));}
    List<Card> sternSide(int w){return b.filter(p[w].in(SIDELINE),WdrDeck::stern);}
    List<Card> foes(int w,Card src,Predicate<Card> filter){
        return b.filter(b.front(1-w),x->filter.test(x)&&b.legal(w,src,x));
    }
    boolean ongoing(int w,Card src){return src.zone==FRONT&&src.controller==p[w]&&p[w].cards.contains(src)&&!b.silence[w];}
    void search(int w,int n,Predicate<Card> valid,boolean bottom,boolean reveal,Runnable done){
        List<Card> pool=b.top(w,n);
        if(pool.isEmpty()){done.run();return;}
        Runnable order=()->b.order(w,w,pool,bottom,done);
        Runnable pick=()->b.choose(w,"WDR · adicione até uma à mão",b.filter(pool,valid),true,x->{
            if(x!=null&&x.zone==DECK&&valid.test(x)){
                if(reveal)b.reveal(x,"Stern Ritters");
                pool.remove(x);p[w].move(x,HAND);
            }
            order.run();
        });
        if(pool.stream().allMatch(valid))pick.run();else b.inspect(w,"Consulta privada · topo",pool,pick);
    }
    void split(int w,int n,boolean optional,Runnable done){
        List<Card> pool=b.top(w,n);
        if(pool.isEmpty()){done.run();return;}
        b.choose(w,optional?"WDR · até 1 no topo, demais no fundo":"WDR · escolha o topo, outra ao fundo",pool,optional||pool.size()==1,x->{
            if(x!=null)pool.remove(x);
            b.order(w,w,pool,true,done);
        });
    }
    void exchange(int w,Card c,Runnable done){
        Predicate<Card> legal=x->WdrDeck.stern(x)&&!x.raid()&&!x.realRaid()&&x.energy<=2;
        List<Card> f=b.filter(p[w].in(FRONT),legal),e=b.filter(p[w].in(ENERGY),legal);
        if(f.isEmpty()||e.isEmpty()){done.run();return;}
        b.choose(w,"Inversão · Stern da Front Line",f,true,x->{
            if(x==null){done.run();return;}
            b.choose(w,"Inversão · Stern da Energy Line",e,true,y->{
                if(y!=null&&x.zone==FRONT&&y.zone==ENERGY&&legal.test(x)&&legal.test(y)){
                    int a=x.slot,d=y.slot;
                    y.usedTurn.remove("fairy:energy");x.zone=ENERGY;x.slot=d;y.zone=FRONT;y.slot=a;
                    p[w].moves.moved(w,x,FRONT,ENERGY,a,d);p[w].moves.moved(w,y,ENERGY,FRONT,d,a);
                }
                done.run();
            });
        });
    }
    void play(int w,Card c,Runnable done){
        Player a=p[w];boolean less=a.in(HAND).size()<p[1-w].in(HAND).size();
        switch(c.code()){
            case "WDR-015":search(w,4,x->true,false,false,done);return;
            case "WDR-025":balance(w,c,done);return;
            case "WDR-004":rest(w,c,Integer.MAX_VALUE,0,done);return;
            case "WDR-005":dose(w,c,done);return;
            case "WDR-020":split(w,1,true,done);return;
            case "WDR-033":split(w,2,false,done);return;
            case "WDR-019":a.draw();b.e.discard(w,1,done);return;
            case "WDR-035":calculate(w,done);return;
            case "WDR-034":
                b.choose(w,"Sucessor · revele e envie ao fundo para comprar",b.filter(b.costs(w),x->x.energy>=4),true,x->{
                    if(x==null){done.run();return;}
                    b.reveal(x,"A Escolha do Sucessor");
                    g.gifts.bottom(w,x,top->{if(top)a.move(x,DECK);else a.bottom(x);a.draw();done.run();});
                });return;
            case "WDR-021":exchange(w,c,done);return;
            case "WDR-002":
                if(!less)break;
                a.draw();
                b.choose(w,"Balança · envie uma carta da mão ao fundo",b.costs(w),false,x->{
                    if(x==null){done.run();return;}
                    g.gifts.bottom(w,x,top->{if(top)a.move(x,DECK);else a.bottom(x);done.run();});
                });return;
            case "WDR-009":
                if(!less&&!a.hasName("Yhwach"))break;
                b.e.draw(w,2);b.e.discard(w,1,done);return;
            case "WDR-003":if(sternSide(w).size()>=3){rest(w,c,2500,1,done);return;}break;
            case "WDR-026":medallion(w,c,done);return;
            case "WDR-027":
                int n=b.noAp[w]?0:Math.min(2,Math.min(3-a.ap(),a.in(AP).size()-a.ap()));
                if(n<=0)break;
                b.opt(w,"Schatten Bereich · AP a reativar",i->{b.e.readyAp(w,n-i);done.run();},
                    n==2?new String[]{"Ativar 2 AP","Ativar 1 AP","Nenhum"}:new String[]{"Ativar 1 AP","Nenhum"});return;
        }
        done.run();
    }
    void calculate(int w,Runnable done){
        List<Card> pool=b.top(w,3),cost=b.filter(b.costs(w),x->x.energy<=3);
        Runnable rest=()->b.order(w,w,pool,true,done);
        b.inspect(w,"Cálculo da Dose · topo",pool,()->{
            if(cost.isEmpty()){rest.run();return;}
            b.choose(w,"Cálculo da Dose · revelar um Stern de 4 ou mais",b.filter(pool,x->WdrDeck.stern(x)&&x.energy>=4),true,x->{
                if(x==null){rest.run();return;}
                b.choose(w,"Cálculo da Dose · descarte outra de até 3",cost,true,y->{
                    if(y!=null&&b.costs(w).contains(y)&&x.zone==DECK&&pool.remove(x)){
                        b.reveal(x,"Cálculo da Dose");p[w].move(x,HAND);p[w].move(y,SIDELINE);
                    }
                    rest.run();
                });
            });
        });
    }
    void rest(int w,Card c,int max,int lock,Runnable done){
        String label=lock==2?"Color · impedir a próxima ativação":lock==1?"The Jail · impedir a próxima fase de ativação":"Coloque até 1 rival em Rest";
        b.choose(w,label,foes(w,c,x->x.power()<=max&&(lock!=0||!x.rest)),lock!=2,x->{
            if(x==null){done.run();return;}
            b.target(w,c,x,()->{
                x.rest=true;
                if(lock==2)x.colorLock=true;
                if(lock==1)x.jail=true;
                done.run();
            },done);
        });
    }
    void balance(int w,Card c,Runnable done){
        if(!available(w,"balance")){done.run();return;}
        spend(w,"balance");
        Runnable misfortune=()->{b.e.draw(w,2);b.e.discard(w,1,()->rest(w,c,4000,0,done));};
        List<Card> options=b.filter(b.costs(w),x->WdrDeck.stern(x)&&x.energy<=2&&!x.raid()&&x.cost==1);
        if(p[w].in(FRONT).size()==4&&p[w].in(ENERGY).size()==4)options.clear();
        b.choose(w,"Balança da Fortuna · revele 1 Stern ou pule para Infortúnio",options,true,x->{
            if(x==null){misfortune.run();return;}
            b.reveal(x,"Balança da Fortuna");
            b.opt(1-w,"The Balance · o rival revelou "+x.name+" · "+x.id,i->{
                if(i!=0){misfortune.run();return;}
                p[1-w].draw();
                List<Integer> slots=b.spaces(w,x);
                if(slots.isEmpty()){done.run();return;}
                List<String> labels=new ArrayList<>();
                for(int pos:slots)labels.add((pos<4?"Front ":"Energy ")+(pos%4+1)+" · Rest");
                b.opt(w,"Fortuna · jogar "+x.name+" em Rest",k->{
                    int pos=slots.get(k);
                    if(x.zone==HAND&&b.spaces(w,x).contains(pos)){
                        x.requestedSlot=pos%4;
                        try{p[w].move(x,pos<4?FRONT:ENERGY);}finally{x.requestedSlot=-1;}
                        x.rest=true;b.e.enqueuePlay(w,x,null);
                    }
                    done.run();
                },labels.toArray(new String[0]));
            },"Fortuna · você compra 1 e o rival joga a carta em Rest","Infortúnio · rival compra 2, descarta 1 e pode colocar um aliado seu em Rest");
        });
    }
    void end(int w){
        if(!available(w,"end")||b.silence[w])return;
        List<Card> front=b.front(w);
        if(front.stream().noneMatch(x->x.id.equals("WDR-025"))||front.stream().noneMatch(x->x.name.equals("Yhwach")&&x.rest))return;
        spend(w,"end");g.queue.add(w,"Jugram · fim do ataque",d->split(w,3,true,d));
    }
    void dose(int w,Card src,Runnable done){
        b.choose(w,"The Deathdealing · escolha o BP original",foes(w,src,x->true),true,x->{
            if(x==null){done.run();return;}
            b.target(w,src,x,()->{
                int bp=original(x);boolean extra=x.rest;
                List<Card> pool=foes(w,src,y->original(y)==bp);
                reduce(w,src,pool,extra?x:null,done);
            },done);
        });
    }
    int original(Card c){return c.elf?4000:c.chEx?3500:c.bp;}
    void reduce(int w,Card src,List<Card> pool,Card extra,Runnable done){
        if(pool.isEmpty()){done.run();return;}
        Card x=pool.remove(0);
        Runnable next=()->reduce(w,src,pool,extra,done);
        if(x.zone!=FRONT){next.run();return;}
        b.hostileResult(w,src,x,Integer.MAX_VALUE,x==extra?-1500:-1000,next);
    }
    boolean canActivate(int w,Card c){
        if(g.turn!=w||g.phase!=Phase.MAIN||g.attacker!=null||c.controller!=p[w]||!p[w].cards.contains(c))return false;
        if(c.id.equals("WDR-015"))return ongoing(w,c)&&available(w,"aus")&&sternSide(w).size()>=2;
        return c.id.equals("WDR-006")&&c.zone==ENERGY&&!c.rest&&!c.used&&p[w].top(DECK)!=null&&b.costs(w).stream().anyMatch(WdrDeck::stern);
    }
    void main(int w,Card src,Runnable done){
        if(!canActivate(w,src)){done.run();return;}
        if(src.id.equals("WDR-006")){
            b.choose(w,"Silbern · descarte 1 Stern para consultar o topo",b.filter(b.costs(w),WdrDeck::stern),true,x->{
                if(x==null||!canActivate(w,src)||!b.costs(w).contains(x)){done.run();return;}
                src.used=src.rest=true;p[w].move(x,SIDELINE);
                search(w,4,WdrDeck::stern,true,true,done);
            });return;
        }
        List<Card> pool=sternSide(w);
        b.choose(w,"Auswählen · primeiro Stern para Removal",pool,true,x->{
            if(x==null){done.run();return;}
            pool.remove(x);
            b.choose(w,"Auswählen · segundo Stern para Removal",pool,true,y->{
                if(y==null){done.run();return;}
                List<Card> targets=foes(w,src,t->t.power()<=(t.rest?4000:3000));
                Runnable pay=()->{spend(w,"aus");p[w].move(x,REMOVAL);p[w].move(y,REMOVAL);};
                BooleanSupplier valid=()->canActivate(w,src)&&sternSide(w).containsAll(Arrays.asList(x,y));
                b.opt(w,"Auswählen · Seleção Sagrada",i->{
                    if(i==0&&valid.getAsBoolean()){
                        pay.run();g.gifts.buff(src,1000);src.usedTurn.add("damage2");done.run();
                    }else if(i==1&&!targets.isEmpty()){
                        b.choose(w,"Extermínio · escolha o alvo antes de pagar",targets,true,z->{
                            if(z==null||!valid.getAsBoolean()||!foes(w,src,t->t.power()<=(t.rest?4000:3000)).contains(z)){done.run();return;}
                            pay.run();b.target(w,src,z,()->b.hostileResult(w,src,z,z.rest?4000:3000,0,done),done);
                        });
                    }else done.run();
                },targets.isEmpty()?new String[]{"Ascensão · +1000 BP e Damage 2","Cancelar"}:
                    new String[]{"Ascensão · +1000 BP e Damage 2","Extermínio · enviar à Sideline","Cancelar"});
            });
        });
    }

    boolean real(Card x){return x.realRaid()&&(x.raid()||x.doubleRaid)&&!x.under.isEmpty();}
    void medallion(int w,Card src,Runnable done){
        List<Card> raid=foes(w,src,this::real),weak=foes(w,src,x->x.power()<=3000);
        List<String> labels=new ArrayList<>();
        if(!raid.isEmpty())labels.add("Roubo de Bankai · retire só a carta de Raid");
        if(!weak.isEmpty())labels.add("Supressão · até 3000 BP à Sideline");
        if(labels.isEmpty()){done.run();return;}
        labels.add("Pular");
        b.opt(w,"Medallion · escolha o modo",i->{
            if(i==labels.size()-1){done.run();return;}
            boolean strip=!raid.isEmpty()&&i==0;
            b.choose(w,strip?"Roubo de Bankai · preserve as bases":"Supressão · até 3000 BP",strip?raid:weak,true,x->{
                if(x==null){done.run();return;}
                b.target(w,src,x,()->{
                    if(!strip){b.hostileResult(w,src,x,3000,0,done);return;}
                    if(!x.doubleRaid){g.stripRaid(w,x);done.run();return;}
                    restoreDouble(w,x,done);
                },done);
            });
        },labels.toArray(new String[0]));
    }
    void restoreDouble(int w,Card top,Runnable done){
        Player owner=p[1-w];
        int split=top.firstStack;
        if(split<=0||split>=top.under.size()){done.run();return;}
        Card one=top.under.get(0),two=top.under.get(split);
        int slot=owner.slotOf(top),other=owner.freeSlot(FRONT,null);
        Consumer<Card> restore=keep->{
            if(!owner.cards.contains(top)||top.zone!=FRONT||!top.doubleRaid){done.run();return;}
            one.under.addAll(top.under.subList(1,split));
            two.under.addAll(top.under.subList(split+1,top.under.size()));
            top.under.clear();top.firstStack=0;
            Card second=keep==one?two:one;
            // A pre-existing pact follows its own stack. A pact made with the
            // combined unit stays on the pile in its slot.
            for(BlankRules.Bond bond:b.bonds)bond.split(top,one,two);
            g.gifts.overlay(top,keep);
            g.gifts.remove(1-w,top,SIDELINE,true);
            keep.zone=FRONT;keep.slot=slot;keep.controller=owner;owner.cards.add(keep);
            second.zone=FRONT;second.controller=owner;
            if(other>=0){
                second.slot=other;owner.cards.add(second);
                owner.moves.moved(owner.owner,second,FRONT,FRONT,slot,other);
            }else{
                // This detached stack is already outside the player's flat list. Never insert a fifth unit.
                second.slot=slot;g.gifts.remove(1-w,second,SIDELINE,true);
            }
            b.mark();done.run();
        };
        if(other>=0)restore.accept(one);
        else b.opt(1-w,"Medallion · só há uma vaga. Escolha quem fica. A outra base e seus materiais vão à Sideline.",
            i->restore.accept(i==0?one:two),one.name+" · "+one.id,two.name+" · "+two.id);
    }
    void lost(int w,Card x){
        if(g.turn==w||!WdrDeck.stern(x)||!real(x)||g.gifts.cause!=1-w||b.e==null)return;
        lostToEffect(w,x);
    }
    void lostToEffect(int w,Card x){
        if(defender(w,x)==null)return;
        g.queue.add(w,"Reversão da Perda",done->reverse(w,x,true,done));
    }
    Card defender(int w,Card exclude){
        if(g.turn==w||g.winner>=0||!available(w,"reverse")||p[w].top(LIFE)==null)return null;
        for(Card x:b.front(w))if(x!=exclude&&x.id.equals("WDR-004")&&ongoing(w,x))return x;
        return null;
    }
    void reverse(int w,Card exclude,boolean loss,Runnable done){
        Card src=defender(w,exclude);
        int n=loss?2:1;
        if(src==null||b.costs(w).size()<n){done.run();return;}
        Predicate<Card> valid=loss?this::real:x->!x.rest;
        b.choose(w,loss?"Reversão da Perda · escolha o Raid e descarte 2":"Reversão do Dano · escolha o rival e descarte 1",
            foes(w,src,valid),true,x->{
                if(x==null){done.run();return;}
                payReverse(w,n,new ArrayList<>(),payment->{
                    if(payment==null||defender(w,exclude)!=src||!foes(w,src,valid).contains(x)||!b.costs(w).containsAll(payment)){done.run();return;}
                    spend(w,"reverse");
                    for(Card y:payment)p[w].move(y,SIDELINE);
                    b.target(w,src,x,()->b.hostileResult(w,src,x,Integer.MAX_VALUE,loss?0:1,done),done);
                });
            });
    }
    void payReverse(int w,int n,List<Card> pending,Consumer<List<Card>> next){
        if(pending.size()==n){next.accept(pending);return;}
        b.choose(w,"Reversão · descarte "+(pending.size()+1)+" de "+n,b.filter(b.costs(w),x->!pending.contains(x)),true,c->{
            if(c==null){next.accept(null);return;}
            pending.add(c);payReverse(w,n,pending,next);
        });
    }
}
