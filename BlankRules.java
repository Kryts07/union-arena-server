package com.unionarena.sandbox;

import java.util.*;
import java.util.function.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Regras da coleção. Decisões passam pela mesma fila para mesa local e servidor. */
final class BlankRules {
    final MatchRules g;
    final Player[] p;
    MatchEffects e;
    boolean left,saved;
    final boolean[] noAp=new boolean[2],silence=new boolean[2],lockNext=new boolean[2],muteNext=new boolean[2];
    final Set<String> used=new HashSet<>();
    final List<String> log=new ArrayList<>();
    final List<Card> shown=new ArrayList<>();
    final List<Bond> bonds=new ArrayList<>();
    int prediction=-1;
    int seq;
    String news="";
    BlankRules(MatchRules game){g=game;p=game.p;}
    void note(String s){
        news=s;seq++;log.add(s);if(log.size()>40)log.remove(0);
    }
    void reveal(Card x,String why){g.onPublicReveal.accept(x);note(why+" · "+x.name+" ("+x.id+")");}
    void opt(int w,String title,Consumer<Integer> next,String... names){e.ui.effectOption(w,title,names,next);}
    void choose(int w,String title,List<Card> cards,boolean skip,Consumer<Card> next){
        e.choose(w,title,new ArrayList<>(cards),skip,next);
    }
    List<Card> filter(Collection<Card> cards,Predicate<Card> pr){
        List<Card> out=new ArrayList<>();for(Card c:cards)if(pr.test(c))out.add(c);return out;
    }
    List<Card> field(int w){List<Card> a=p[w].in(FRONT);a.addAll(p[w].in(ENERGY));return a;}
    List<Card> units(int w){return filter(field(w),x->x.character()&&!x.tet());}
    List<Card> front(int w){return filter(units(w),x->x.zone==FRONT);}
    List<Card> all(){List<Card> r=field(0);r.addAll(field(1));return r;}
    Card find(int w,String code){for(Card x:field(w))if(x.is(code))return x;return null;}
    Card loyal(int w,String need){
        for(Card x:field(w))if(x.form==3&&!x.usedTurn.contains(need)&&(!need.equals("protect")||!x.rest))return x;
        return null;
    }
    boolean has(int w,String name){return p[w].hasName(name);}
    boolean pair(int w){return has(w,"Sora")&&has(w,"Shiro");}
    Card raid(int w,String name,boolean fl){
        for(Card x:field(w))if(x.realRaid()&&!x.duo()&&x.name.equals(name)&&(!fl||x.zone==FRONT))return x;
        return null;
    }
    boolean twin(int w){
        Card x=find(w,"016");
        return x!=null&&x.doubleRaid||raid(w,"Sora",false)!=null&&raid(w,"Shiro",false)!=null;
    }
    Card support(int w,String name){
        for(Card x:front(w))if(!x.duo()&&x.name.equals(name))return x;
        return null;
    }
    boolean doubleReady(int w){
        return find(w,"016")==null&&support(w,"Sora")!=null&&support(w,"Shiro")!=null;
    }
    boolean doubleSlot(int w,int slot){
        if(!doubleReady(w))return false;
        if(slot==-1)return true;
        Card first=p[w].at(FRONT,slot);
        return first!=null&&!first.duo()&&(first.isName("Sora")||first.isName("Shiro"));
    }
    boolean paidDouble(int w,Card c){
        return c.duo()&&c.zone==HAND&&c.controller==p[w]&&g.phase==Phase.MAIN&&g.turn==w&&doubleReady(w)&&g.gifts.affordable(w,c);
    }
    boolean allowed(int w,Card c,Zone z){
        if(z==FRONT&&g.shunsui.aizen(c))return false;
        if(c.is("019")&&(z!=ENERGY||find(w,"019")!=null&&!Player.line(c.zone)))return false;
        if(c.tet())return z==ENERGY&&c.zone==HAND&&!g.gifts.sides[w].retired&&find(w,"015")==null;
        Card duo=find(w,"016");
        if(c.duo())return (duo==null||duo==c)&&support(w,"Sora")==null&&support(w,"Shiro")==null;
        return z!=FRONT||!(c.isName("Sora")||c.isName("Shiro"))||duo==null||duo.zone!=FRONT;
    }
    boolean materialized(int w,Card c){
        return c.is("013")&&c.controller==p[w]&&(c.loyal==w||c.offer&&c.original==1-w);
    }
    boolean free(int w,Card c){return c.zone==HAND&&materialized(w,c);}
    void doublePlay(int w,Card c,int slot,Card second,boolean destiny){
        Player a=p[w];
        if(!c.duo()||!a.cards.contains(c)||!doubleSlot(w,slot)||
           (destiny?c.zone!=DECK&&c.zone!=SIDELINE:c.zone!=MEMORY&&c.zone!=HAND))
            throw new IllegalArgumentException("Raid Duplo indisponível");
        Card first=slot<0?support(w,"Sora"):a.at(FRONT,slot);
        if(!partners(w,first).contains(second))throw new IllegalArgumentException("Base inválida");
        // A pilha da vaga preservada fornece a classificação temporária vigente.
        for(Bond bond:bonds){
            if(bond.a==first||bond.a==second)bond.originA=bond.a;
            if(bond.b==first||bond.b==second)bond.originB=bond.b;
        }
        g.gifts.overlay(second,c);g.gifts.overlay(first,c);
        int firstStack=1+first.under.size();
        for(Card x:new Card[]{first,second}){
            a.cards.remove(x);c.under.add(x);c.under.addAll(x.under);x.under.clear();
        }
        c.requestedSlot=first.slot;
        try{a.move(c,FRONT);}finally{c.requestedSlot=-1;}
        c.firstStack=firstStack;c.doubleRaid=true;c.rest=false;mark();note("Raid Duplo · Kūhaku");
    }
    List<Card> partners(int w,Card first){
        String name=first.isName("Sora")?"Shiro":"Sora";
        return filter(front(w),x->x!=first&&!x.duo()&&x.isName(name));
    }
    void partner(int w,int slot,Consumer<Card> next){
        Card first=slot<0?support(w,"Sora"):p[w].at(FRONT,slot);
        List<Card> pool=partners(w,first);
        if(pool.size()==1)next.accept(pool.get(0));
        else choose(w,"Raid Duplo · escolha a outra base",pool,false,next);
    }
    void chooseDouble(int w,BiConsumer<Integer,Card> next){
        List<Card> options=filter(front(w),x->doubleSlot(w,x.slot));
        choose(w,"Raid Duplo · escolha a posição de Kūhaku",options,false,
            x->partner(w,x.slot,y->next.accept(x.slot,y)));
    }
    static int base(Card c){
        if(c.is("006A"))return 7;
        if(c.tet()||!c.character())return 0;
        if(c.blank())return c.is("006")?7:c.is("009")||c.is("013")?6:16;
        return ShunsuiDeck.rank(c.energy,c.realRaid());
    }
    static int rank(Card x){return x.tet()||!x.character()?0:x.rank>=2&&x.rank<=16?x.rank:base(x);}
    boolean nativeImanity(Card c){return c.blank()&&c.character()&&!c.tet()&&base(c)==16;}
    boolean site(){
        for(Player a:p)for(Card c:a.cards)if(c.is("019")&&Player.line(c.zone))return true;
        return false;
    }
    String badge(Card x){
        if(x.id.isEmpty())return "";
        if(!x.character()||!x.blank()&&!site())return "";
        return x.tet()?"∞ — DEUS ÚNICO":"EXEED "+rank(x)+(x.rank>0?" ✦":"");
    }
    boolean ownDisboard(Card unit){
        return unit.controller!=null&&find(unit.controller.owner,"019")!=null;
    }
    boolean predictionGuard(Card c){
        return c.form==1&&c.guard==g.turn&&c.zone==FRONT&&c.controller==p[1-g.turn]&&g.attacker!=null;
    }
    int combat(Card x,Card y){
        if(x.masked)return x.illusion;
        int bp=x.power();
        // Only battle values get Disboard's bonus. They never qualify an attack for a block.
        if(x.form==1&&y==g.attacker){
            if(required(x))bp+=1000;
            else if(predictionGuard(x))bp=5000;
        }
        return bp;
    }
    boolean canAttack(Card c){
        if(c.tet()||c.form==1)return false;
        if(c.power()<=2000)for(Player a:p)for(Card x:a.cards)if(x.form==1)return false;
        return true;
    }
    boolean required(Card c){
        return c.form==1&&c.zone==FRONT&&!c.rest&&c.controller==p[1-g.turn]&&
            g.attacker!=null&&g.attacker.power()>4000&&!(g.attacker.noHighBlock&&c.power()>=4000);
    }
    List<Card> filterBlocks(List<Card> b){
        Card a=g.attacker;if(a==null){b.removeIf(x->x.form==1||x.tet());return b;}
        int w=g.turn;
        b.removeIf(x->x.tet()||x.form==1&&!required(x)&&!predictionGuard(x)||
            a.form==3&&has(w,"Sora")&&x.power()<a.power()||
            (a.isName("Sora")||a.isName("Shiro"))&&has(w,"Sora")&&loyal(w,"")!=null&&x.power()<3000);
        if(b.stream().anyMatch(this::required))b.removeIf(x->!required(x));
        return b;
    }
    static final class Bond {
        Card a,b,originA,originB;int owner;
        void split(Card top,Card one,Card two){
            if(a==top){if(originA==one||originA==two)a=originA;originA=null;}
            if(b==top){if(originB==one||originB==two)b=originB;originB=null;}
        }
        Bond(Card x,Card y,int w){a=x;b=y;owner=w;}
        Card other(Card x){return x==a?b:x==b?a:null;}
    }
    void mark(){for(Card x:all()){x.chain=false;for(Bond b:bonds)if(b.other(x)!=null)x.chain=true;}}
    void depart(Card c){
        if(c.form>0)g.onOverlay.accept(c,false);
        if(c.character())left=true;
        c.form=c.interest=c.rank=c.pieces0=c.pieces1=0;c.expires=c.guard=c.mission=-1;
        c.strike=c.weak=c.doubleRaid=c.chain=false;c.offer=false;
        // O vínculo é consumido antes da saída forçada, inclusive no espelho.
        for(Bond link:new ArrayList<>(bonds))
            if(link.other(c)!=null&&bonds.remove(link))g.gifts.pactExit(c,link);
        mark();
    }
    void start(){
        used.removeIf(key->key.startsWith("wdr:")||key.startsWith("magic:")||key.startsWith("love:"));
        for(Player a:p){Card fi=elf(a.owner);if(fi!=null)g.queue.add(a.owner,"Ilusão Élfica",d->illusion(a.owner,fi,d));}
        int w=g.turn;
        left=false;g.gifts.start();
        silence[w]=muteNext[w];muteNext[w]=false;silence[1-w]=false;
        noAp[w]=lockNext[w];lockNext[w]=false;noAp[1-w]=false;
        if(noAp[w])for(Card c:p[w].in(AP))c.rest=true;
        // Links persist until either character leaves the field.
        for(Player a:p)for(Card c:a.cards){
            c.usedTurn.clear();
            if(c.expires==w){
                int old=g.gifts.rank(c);c.rank=0;c.expires=-1;
                if(Player.line(c.zone))g.gifts.established(a.owner,c,old);
            }
            if(a==p[w])c.weak=false;
            c.guard=c.form==1&&a!=p[w]&&c.guard==2+w?w:-1;
        }
        if(e==null)return;
        mark();
    }
    void end(int w){
        for(Card c:all()){
            if(c.controller!=p[w])continue;
            if(c.form==1&&!left)g.queue.add(w,"Entediada há 6.000 anos",d->{
                if(left||c.form!=1){d.run();return;}
                Card life=p[w].top(LIFE);if(life==null){g.winner=1-w;d.run();return;}
                p[w].move(life,REVEAL);note("Tédio de Jibril · 1 dano");
                Runnable finish=()->{if(life.zone==REVEAL)p[w].move(life,SIDELINE);check(w);d.run();};
                if(life.tet()){e.trigger(w,life,finish);return;}
                if(life.trigger.isEmpty()||life.trigger.equals("-")||life.trigger.startsWith("[Final]")&&!p[w].in(LIFE).isEmpty())e.ui.chooseEffect(w,"Vida revelada · "+life.name,Collections.singletonList(life),false,x->finish.run());
                else e.ui.chooseEffect(w,"Vida revelada · "+life.name,Collections.singletonList(life),true,
                    x->{if(x!=null)e.trigger(w,x,finish);else finish.run();});
            });
            if(c.strike)g.queue.add(w,"Heaven’s Strike",d->{
                if(!c.strike){d.run();return;}
                p[w].move(c,SIDELINE);
                List<Card> pool=filter(p[w].cards,x->x.is("009")&&(x.zone==DECK||x.zone==SIDELINE||x.zone==HAND));
                if(pool.isEmpty()){note("Nenhuma Jibril de 500 BP disponível");d.run();return;}
                choose(w,"Materializar Jibril · escolha a origem",pool,false,x->{
                    boolean shuffle=x.zone==DECK;
                    put(w,x,()->{if(shuffle)shuffle(w);d.run();});
                });
            });
        }
    }
    void check(int w){if(p[w].in(LIFE).isEmpty())g.winner=1-w;}
    String key(Card c,String effect){return c.original+":"+effect;}
    boolean unused(Card c,String effect){return !used.contains(key(c,effect));}
    void spend(Card c,String effect){used.add(key(c,effect));}
    int authority(Card src){return src==null?16:rank(src);}
    List<Card> casters(int w){return filter(field(w),x->x.character()&&!x.tet());}
    boolean legalRank(int w,int sourceRank,Card src,Card x){
        if(x==null||x.tet())return false;
        if(x.controller==p[w])return true;
        if(src.character()&&x.is("013")&&x.form==3&&src.power()<x.power())return false;
        if(src.character()&&x.is("013")&&sourceRank>rank(x)&&units(w).stream().noneMatch(y->y!=src))return false;
        return true;
    }
    boolean eventAvailable(int w,Card src){
        if(src.is("023"))return !units(w).isEmpty()||!units(1-w).isEmpty();
        if(!site())return true;
        int cap;
        if(src.is("017"))cap=Integer.MAX_VALUE;
        else if(src.id.equals("official_sao_065"))cap=has(w,"Kirito")?5000:3000;
        else if(src.id.equals("official_bleach_064"))cap=has(w,"Ichigo Kurosaki")?5000:3000;
        else return true;
        for(Card enemy:front(1-w))if(enemy.power()<=cap&&legal(w,src,enemy))return true;
        return false;
    }
    String authorityHint(int w,Card src,int r,List<Card> candidates){return "";}
    boolean legal(int w,Card src,Card x){return legalRank(w,authority(src),src,x);}
    void target(int w,Card src,Card x,Runnable act,Runnable done){
        if(x==null||!legal(w,src,x)){done.run();return;}
        authorize(w,src,x,authority(src),act,done);
    }
    void authorize(int w,Card src,Card x,int sourceRank,Runnable act,Runnable done){
        if(!legalRank(w,sourceRank,src,x)){done.run();return;}
        if(x.controller==p[w])act.run();else targetLegacy(w,src,x,act,done);
    }
    void targetLegacy(int w,Card src,Card x,Runnable act,Runnable done){
        if(x.controller==p[w]){act.run();return;}
        Runnable resolve=()->{if(x.character())cancel(w,src,act,done);else act.run();};
        if(src.character()&&x.is("013")&&rank(src)>rank(x)){
            choose(w,"Curvem-se · envie outro aliado à Sideline",filter(units(w),y->y!=src),true,y->{
                if(y==null){done.run();return;}
                g.gifts.remove(w,y,SIDELINE,true);resolve.run();
            });
        }else resolve.run();
    }
    List<Card> costs(int w){return filter(p[w].in(HAND),x->g.gifts.handCost(w,x));}
    int magicCost(int w){
        int cost=1;
        while(used.contains("magic:"+w+":"+cost))cost++;
        return cost;
    }
    void cancel(int w,Card src,Runnable act,Runnable done){
        int v=1-w,cost=magicCost(v);
        if((!src.character()&&!src.type.equals("Event"))||find(v,"016")==null||silence[v]||costs(v).size()<cost){act.run();return;}
        payMagic(v,src,cost,new ArrayList<>(),act,done);
    }
    void payMagic(int v,Card src,int cost,List<Card> selected,Runnable act,Runnable done){
        choose(v,"Sua Magia Não Funciona · "+src.name+" · "+(selected.size()+1)+" de "+cost,
            filter(costs(v),x->!selected.contains(x)),true,x->{
                if(x==null){act.run();return;}
                selected.add(x);
                if(selected.size()<cost){payMagic(v,src,cost,selected,act,done);return;}
                g.gifts.discard(v,selected.get(0),()->{
                    for(int j=1;j<selected.size();j++)p[v].move(selected.get(j),SIDELINE);
                    used.add("magic:"+v+":"+cost);
                    note("Efeito anulado · Kūhaku · próximo custo "+(cost+1));done.run();
                });
            });
    }
    void remove(int w,Card x,Zone dest,Runnable done){
        if(!Player.line(x.zone)||x.tet()){done.run();return;}
        int v=x.controller.owner;
        Runnable out=()->{g.gifts.remove(v,x,dest,w!=v);done.run();};
        if(v==w||silence[v]){out.run();return;}
        if(x.is("013")&&unused(x,"revive")){
            opt(v,"Reconstituição Celestial · 1000 BP até seu próximo turno",i->{
                if(i!=0){out.run();return;}
                spend(x,"revive");x.weak=true;note("Retirada impedida · Jibril");done.run();
            },"Impedir retirada","Deixar sair");return;
        }
        Card j=loyal(v,"protect");
        if(j!=null&&has(v,"Shiro")&&(x.isName("Sora")||x.isName("Shiro"))){
            opt(v,"Proteção dos Mestres",i->{
                if(i!=0){out.run();return;}
                j.rest=true;j.usedTurn.add("protect");note("Retirada impedida · Jibril");done.run();
            },"Descansar Jibril","Deixar sair");return;
        }
        out.run();
    }
    void withAuthority(int w,Card src,IntConsumer next){next.accept(authority(src));}
    void hostile(int w,Card src,String title,int max,boolean skip,int change,Runnable done){
        withAuthority(w,src,r->{
            List<Card> candidates=front(1-w);
            List<Card> pool=filter(candidates,x->x.power()<=max&&legalRank(w,r,src,x));
            String label=title+authorityHint(w,src,r,candidates);
            choose(w,label,pool,skip,x->{
                if(x==null){done.run();return;}
                authorize(w,src,x,r,()->hostileResult(w,src,x,max,change,done),done);
            });

        });
    }
    void globalRemove(int w,Card src,int r,Card x,Runnable done){
        if(x.tet()){done.run();return;}
        remove(w,x,SIDELINE,done);
    }
    boolean waive;
    int displayCombat(Card c,Card other){return c.elf?c.illusion:combat(c,other);}
    Card elf(int w){for(Card x:field(w))if(x.elf)return x;return null;}
    final int[] previous={0,0};
    void illusion(int w,Card fi,Runnable done){
        if(!fi.elf){done.run();return;}
        List<Integer> values=new ArrayList<>();
        for(int n=2900;n<=8000;n+=100)if(n!=previous[w])values.add(n);
        Collections.shuffle(values,g.random);
        opt(w,"Ilusão Élfica · escolha o BP que o rival verá neste turno",i->{
            previous[w]=fi.illusion=values.get(i);done.run();
        },values.get(0)+" BP",values.get(1)+" BP",values.get(2)+" BP");
    }
    List<Card> pairPool(int w,String id,Zone from){
        List<Card> opts=p[w].in(from);opts.addAll(p[w].in(SIDELINE));
        return filter(opts,x->x.is(id));
    }
    void fetch(int w,String id,Runnable done){
        choose(w,"Escolha para revelar e adicionar à mão · deck ou Sideline",pairPool(w,id,DECK),false,x->{
            if(x!=null){
                boolean deck=x.zone==DECK;
                reveal(x,"Laços");p[w].move(x,HAND);if(deck)shuffle(w);
            }
            done.run();
        });
    }
    void alliance(int w,Card c,Runnable done){
        String id=c.is("006")?"007":"006";
        if(find(w,id)!=null||costs(w).isEmpty()||p[w].in(HAND).stream().anyMatch(x->x.is(id))){done.run();return;}
        if(pairPool(w,id,DECK).isEmpty()){done.run();return;}
        choose(w,"Laços · coloque uma carta no fundo para buscar "+(c.is("006")?"Chlammy":"Fi"),filter(p[w].in(HAND),x->g.gifts.handCost(w,x)),true,x->{
            if(x==null){done.run();return;}
            g.gifts.bottom(w,x,top->{if(top)p[w].move(x,DECK);else p[w].bottom(x);fetch(w,id,done);});
        });
    }
    static final class Memory {
        Card fi,ch,sealed;
        int anchor,sealedAt;
        Memory(Card f,Card c,Card x){fi=f;ch=c;sealed=x;anchor=f==null?1:f.slot;}
        boolean linked(Card c){return c!=null&&(c==fi||c==ch);}
    }
    final Memory[] memory=new Memory[2];
    static final String FUTURE="Nosso Futuro Compartilhado",PROTECT="Proteção Além das Raças";
    int clock(){return p[0].turns+p[1].turns;}
    String memoryKey(int w,boolean defense){return w+(defense?":memory.defense":":memory.main");}
    int waitTurns(int w,boolean defense){
        Memory m=memory[w];
        return m==null||!used.contains(memoryKey(w,defense))?0:Math.max(0,3-(clock()-m.sealedAt));
    }
    boolean canSeal(int w,Card ch){
        return g.turn==w&&g.phase==Phase.MAIN&&!silence[w]&&ch.is("007")&&ch.controller==p[w]
            &&memory[w]==null&&adjacent(w,ch,-1,"006")&&field(w).stream().noneMatch(c->c.chEx&&c!=ch)
            &&costs(w).stream().anyMatch(x->!x.tet());
    }
    void seal(int w,Card ch,Runnable done){
        if(!canSeal(w,ch)){done.run();return;}
        Card fi=p[w].at(FRONT,ch.slot-1);
        choose(w,"Memória Compartilhada · sele uma carta em segredo",filter(costs(w),x->!x.tet()),true,x->{
            if(x!=null&&canSeal(w,ch)&&g.gifts.handCost(w,x)&&!x.tet()){
                Memory m=new Memory(fi,ch,x);memory[w]=m;m.sealedAt=clock();
                p[w].move(x,MEMORY);
                if(!ch.chEx){ch.chEx=true;g.onOverlay.accept(ch,true);}
                note("Memória Compartilhada · carta selada");
            }
            done.run();
        });
    }
    void exitAlliance(Card c,Zone dest){
        int w=c.controller.owner;
        if(c.chEx){g.onOverlay.accept(c,false);c.chEx=false;}
        if(c.elf){
            g.onOverlay.accept(c,false);c.elf=false;c.illusion=0;
            if(dest==SIDELINE&&used.contains(w+":bait")&&!used.contains(w+":promise")&&!silence[w])
                g.queue.add(w,"Uma Promessa que Não Morre",d->{
                    if(c.zone!=SIDELINE||used.contains(w+":promise")){d.run();return;}
                    choose(w,"Revele Chlammy para recuperar Fi na mão",filter(p[w].in(HAND),x->x.is("007")),true,x->{
                        if(x!=null){used.add(w+":promise");reveal(x,"Promessa");p[w].move(c,HAND);}d.run();
                    });
                });
        }
        Memory m=memory[w];if(m==null)return;
        if(m.fi==c)m.fi=null;else if(m.ch==c)m.ch=null;else return;
        if(m.fi==null&&m.ch==null){
            memory[w]=null;
            if(m.sealed!=null&&m.sealed.zone==MEMORY){
                p[w].move(m.sealed,HAND);
                note("Memória Compartilhada · devolvida à mão");
            }
        }
    }
    List<Card> memoryBases(int w,Card c){
        return filter(g.gifts.bases(w,c),x->allowed(w,c,x.zone)&&g.shunsui.canPlace(w,c,x.zone));
    }
    boolean playableMemory(int w,boolean defense){
        Memory m=memory[w];
        if(m==null||m.fi==null&&m.ch==null||m.sealed==null||m.sealed.zone!=MEMORY||m.sealed.controller!=p[w]||silence[w]
            ||waitTurns(w,defense)>0||defense!=(w!=g.turn)||(!defense&&g.phase!=Phase.MAIN))return false;
        Card x=m.sealed;
        if(x.tet()||defense&&!x.character()||DeckData.extra(x))return false;
        if(x.duo()&&doubleReady(w))return true;
        if(x.raid())return !memoryBases(w,x).isEmpty();
        if(x.type.equals("Event"))return eventAvailable(w,x)&&(!x.is("017")||front(1-w).stream().anyMatch(t->legal(w,x,t)));
        return (x.character()||x.type.equals("Site"))&&!spaces(w,x).isEmpty();
    }
    // Nenhuma opção pendente consome a memória. Confirme a vaga ou base primeiro.
    void useMemory(int w,boolean defense,Consumer<Card> next){
        if(!playableMemory(w,defense)){next.accept(null);return;}
        Memory m=memory[w];Card x=m.sealed;Player a=p[w];
        List<String> labels=new ArrayList<>();List<Integer> destinations=new ArrayList<>();
        List<Card> otherBases=new ArrayList<>();
        boolean dual=x.duo()&&doubleReady(w);
        boolean event=x.type.equals("Event");
        if(dual){
            for(Card first:front(w))if(doubleSlot(w,first.slot))for(Card second:partners(w,first)){
                destinations.add(first.slot);otherBases.add(second);
                labels.add("Raid Duplo · Front "+(first.slot+1)+" + "+(second.slot+1)+" → "+(first.slot+1));
            }
        }else if(x.raid()){
            for(Card base:memoryBases(w,x)){
                destinations.add(base.slot+(base.zone==FRONT?0:4));
                labels.add("Raid · "+base.name+(base.zone==FRONT?" · Front ":" · Energy ")+(base.slot+1));
            }
        }else if(event){destinations.add(-1);labels.add("Jogar Evento");}
        else for(int pos:spaces(w,x)){
            destinations.add(pos);
            labels.add((pos<4?"Front ":"Energy ")+(pos%4+1)+(defense&&pos<4?" · Active":defense?" · reserva em Rest":" · Rest"));
        }
        labels.add("Manter selada");
        opt(w,(defense?PROTECT:FUTURE)+" · "+x.name+" · sem custo",i->{
            if(i>=destinations.size()||memory[w]!=m||!playableMemory(w,defense)){next.accept(null);return;}
            int pos=destinations.get(i);Zone z=pos<4?FRONT:ENERGY;
            Card base=x.raid()?a.at(z,pos%4):null;
            if(dual?!doubleSlot(w,pos):x.raid()?!memoryBases(w,x).contains(base):!event&&a.at(z,pos%4)!=null){
                next.accept(null);return;
            }
            memory[w]=null;
            g.onUnseal.accept(x);
            if(x.raid()){
                if(!g.raidAt(w,x,base,z,pos%4,true,defense&&z==ENERGY)){memory[w]=m;next.accept(null);return;}
            }else if(dual)doublePlay(w,x,pos,otherBases.get(i),false);
            else if(event)a.move(x,SIDELINE);
            else{
                x.requestedSlot=pos%4;try{a.move(x,z);}finally{x.requestedSlot=-1;}
                x.rest=!defense||z==ENERGY;
            }
            if(defense&&z==ENERGY)x.usedTurn.add("memory:reserve");
            used.add(memoryKey(w,defense));note((defense?PROTECT:FUTURE)+" · "+x.name);
            e.enqueuePlay(w,x,base);next.accept(x);
        },labels.toArray(new String[0]));
    }
    void promote(int w,int slot){
        if(g.turn==w||slot<0||p[w].at(FRONT,slot)!=null)return;
        for(Card x:p[w].in(ENERGY))if(x.usedTurn.contains("memory:reserve")&&allowed(w,x,FRONT))
            g.queue.add(w,PROTECT,d->{
                if(x.zone!=ENERGY||!x.usedTurn.contains("memory:reserve")||p[w].at(FRONT,slot)!=null||!allowed(w,x,FRONT)){d.run();return;}
                opt(w,"Defensor derrotado · mover a reserva em Active para a Front "+(slot+1)+"?",i->{
                    if(i==0&&x.zone==ENERGY&&p[w].at(FRONT,slot)==null&&allowed(w,x,FRONT)){
                        x.requestedSlot=slot;try{p[w].move(x,FRONT);}finally{x.requestedSlot=-1;}
                        x.ready(false);
                    }
                    d.run();
                },"Mover para os próximos ataques","Manter na Energy");
            });
    }
    List<Integer> spaces(int w,Card c){
        List<Integer> out=new ArrayList<>();
        for(int n=0;n<8;n++){
            Zone z=n<4?FRONT:ENERGY;
            if(c.type.equals("Site")&&z!=ENERGY)continue;
            if(allowed(w,c,z)&&g.shunsui.canPlace(w,c,z)&&p[w].at(z,n%4)==null)out.add(n);
        }
        return out;
    }
    void summon(int w,Card x,List<Integer> slots,Runnable done){
        if(slots.isEmpty()){p[w].move(x,HAND);done.run();return;}
        String[] names=new String[slots.size()];
        for(int j=0;j<names.length;j++){int n=slots.get(j);names[j]=(n<4?"Front ":"Energy ")+(n%4+1);}
        opt(w,"Jogar "+x.name+" em Rest · sem custo",i->{
            int n=slots.get(i);p[w].move(x,n<4?FRONT:ENERGY);x.slot=n%4;x.rest=true;
            e.enqueuePlay(w,x,null);done.run();
        },names);
    }
    void victory(Card fi,boolean attack){
        if(!fi.elf)return;
        int w=fi.controller.owner;
        if(silence[w])return;
        if(!attack&&used.add(w+":bait"))g.queue.add(w,"A Isca",d->fetch(w,"007",d));
        if(attack&&!used.contains(w+":mirage"))g.queue.add(w,"A Miragem",d->{
            List<Card> pool=filter(p[w].in(HAND),x->x.character()&&!x.raid()&&rank(x)==16&&x.energy<=2&&!spaces(w,x).isEmpty());
            choose(w,"A Miragem · jogar Exeed 16 em Rest",pool,true,x->{
                if(x==null){d.run();return;}
                used.add(w+":mirage");summon(w,x,spaces(w,x),d);
            });
        });
    }
    boolean intimidate(int w,Card fi,Runnable done){
        if(fi==null||!fi.elf||silence[w]||used.contains(w+":fear"))return false;
        List<Integer> slots=new ArrayList<>();
        for(int n:new int[]{fi.slot+1,fi.slot-1})if(n>=0&&n<4&&p[w].at(FRONT,n)==null)slots.add(n);
        List<Card> pool=pairPool(w,"007",HAND);
        if(slots.isEmpty()||pool.isEmpty())return false;
        choose(w,"A Intimidação · jogar Chlammy em vez de causar dano",pool,true,x->{
            if(x==null){done.run();return;}
            waive=true;used.add(w+":fear");summon(w,x,slots,done);
        });return true;
    }
    void hostileResult(int w,Card src,Card x,int max,int change,Runnable done){
        int v=1-w;
        Runnable apply=()->applyHostile(src,w,x,change,done);
        Card fi=elf(v);
        boolean leaving=change==0||change==2||change<0&&x.power()+change<=0;
        if(!leaving||!x.is("007")||fi==null||silence[v]||!src.character()||rank(src)==0||used.contains("love:"+v)){apply.run();return;}
        if(rank(src)>rank(fi)&&!costs(v).isEmpty()){
            choose(v,"Amor Além das Raças · descarte para impedir a saída de Chlammy",costs(v),true,y->{
                if(y==null){apply.run();return;}
                used.add("love:"+v);g.gifts.discard(v,y,done);
            });
        }else if(rank(src)<rank(fi)&&fi.zone==FRONT&&fi.power()<=max&&legal(w,src,fi)){
            opt(v,"Amor Além das Raças · redirecionar o efeito?",i->{
                if(i!=0){apply.run();return;}
                used.add("love:"+v);applyHostile(src,w,fi,change,done);
            },"Redirecionar para Fi","Manter em Chlammy");
        }else apply.run();
    }
    void applyHostile(Card src,int w,Card x,int change,Runnable done){
        if(change==1){x.rest=true;done.run();}
        else if(change==2||change==0)remove(w,x,change==2?HAND:SIDELINE,done);
        else{g.gifts.buff(x,change);if(x.power()==0&&(x.blank()||src.blank()||WdrDeck.owns(src.id)))remove(w,x,SIDELINE,done);else done.run();}
    }
    List<Card> top(int w,int n){
        List<Card> list=p[w].in(DECK);Collections.reverse(list);
        return new ArrayList<>(list.subList(0,Math.min(n,list.size())));
    }
    void shuffle(int w){
        List<Card> list=p[w].in(DECK);Collections.shuffle(list,g.random);
        p[w].cards.removeAll(list);p[w].cards.addAll(list);g.onShuffle.accept(w);
    }
    void place(int w,List<Card> ordered,boolean bottom){
        if(bottom){for(Card c:ordered)p[w].bottom(c);return;}
        List<Card> pile=p[w].cards;pile.removeAll(ordered);
        List<Card> a=new ArrayList<>(ordered);Collections.reverse(a);pile.addAll(a);
    }
    void order(int chooser,int owner,List<Card> list,boolean bottom,Runnable done){
        if(chooser!=owner&&!bottom&&list.size()==1){
            inspect(chooser,"Topo rival",list,done);return;
        }
        pickOrder(chooser,owner,list,new ArrayList<>(),bottom,done);
    }
    void pickOrder(int w,int owner,List<Card> list,List<Card> acc,boolean bottom,Runnable done){
        if(list.size()<=1){acc.addAll(list);place(owner,acc,bottom);done.run();return;}
        choose(w,(bottom?"Fundo":"Topo")+" · próxima carta ("+(acc.size()+1)+"ª)"+(owner==w?"":" · deck rival"),list,false,x->{
            list.remove(x);acc.add(x);pickOrder(w,owner,list,acc,bottom,done);
        });
    }
    void curiosity(int w,Runnable done){
        List<Card> valid=filter(p[w].in(DECK),x->x.is("013")||x.is("009"));
        choose(w,"Escolha Jibril para o topo",valid,true,x->{
            if(x!=null){reveal(x,"Curiosidade dos Flügel");p[w].cards.remove(x);shuffle(w);p[w].cards.add(x);}
            done.run();
        });
    }
    void named(int w,String name,boolean skip,Runnable done){
        choose(w,"Recupere "+name,filter(p[w].in(SIDELINE),x->x.matchesName(name)),skip,x->{
            if(x!=null)p[w].move(x,HAND);
            if(name.equals("Sora"))named(w,"Shiro",skip,done);else done.run();
        });
    }
    void recover(int w,int n,boolean optional,Runnable done){
        if(n<=0){done.run();return;}
        choose(w,"Recuperar da Sideline · "+n,filter(p[w].in(SIDELINE),x->!x.tet()&&!x.is("021")),optional,x->{
            if(x==null){done.run();return;}
            p[w].move(x,HAND);recover(w,n-1,optional,done);
        });
    }
    void put(int w,Card x,Runnable done){
        if(x.tet()||x.is("013")&&!free(w,x)){done.run();return;}
        List<Integer> options=new ArrayList<>();List<String> labels=new ArrayList<>();
        for(Zone z:new Zone[]{FRONT,ENERGY})if(allowed(w,x,z))for(int s=0;s<4;s++){
            Card old=p[w].at(z,s);
            if(old!=null&&(old.tet()||p[w].in(z).size()<4))continue;
            options.add(s+(z==ENERGY?4:0));
            labels.add((z==FRONT?"Front ":"Energy ")+(s+1)+(old==null?"":" · remover "+old.name));
        }
        if(options.isEmpty()){note("Sem posição válida");done.run();return;}
        opt(w,"Escolha a posição de "+x.name,i->{
            int pos=options.get(i);Zone z=pos<4?FRONT:ENERGY;
            Card old=p[w].at(z,pos%4);if(old!=null)p[w].move(old,REMOVAL);
            x.requestedSlot=pos%4;try{p[w].move(x,z);}finally{x.requestedSlot=-1;}x.rest=true;e.enqueuePlay(w,x,null);done.run();
        },labels.toArray(new String[0]));
    }
    void queenPlay(int w,int max,Runnable done){
        Player a=p[w];
        List<Card> pool=filter(a.in(HAND),x->x.character()&&!x.tet()&&x.energy<=max&&a.energy()>=g.gifts.energy(w,x)
            &&(x.duo()&&doubleReady(w)||x.raid()&&!free(w,x)&&!memoryBases(w,x).isEmpty()
            ||(!x.raid()||free(w,x))&&(allowed(w,x,FRONT)||allowed(w,x,ENERGY))));
        choose(w,"Sacrifício da Rainha · até "+max+" energias, sem AP",pool,true,x->{
            if(x==null){done.run();return;}
            if(x.duo()&&doubleReady(w)){
                chooseDouble(w,(slot,other)->{
                    g.gifts.commit(w,x,new ExeedLaw.Payment(0,0,false));
                    doublePlay(w,x,slot,other,false);e.enqueuePlay(w,x,null);done.run();
                });
            }else if(x.raid()&&!free(w,x)){
                choose(w,"Escolha a base do Raid",memoryBases(w,x),false,base->{
                    if(base==null||!g.raidAt(w,x,base,base.zone,-1,true,false,new ExeedLaw.Payment(0,0,false))){done.run();return;}
                    e.raidPosition(w,x,base,()->{e.enqueuePlay(w,x,base);done.run();});
                });
            }else{g.gifts.commit(w,x,new ExeedLaw.Payment(0,0,false));put(w,x,done);}
        });
    }
    void freeUnit(int w,int max,int n,boolean wish,boolean queen,Runnable done){
        if(n<=0){done.run();return;}
        List<Card> pool=filter(p[w].cards,x->(x.zone==HAND&&(wish||queen)||x.zone==SIDELINE&&!queen)
            &&!x.tet()&&x.character()&&(x.is("013")?free(w,x):wish||!x.raid())&&x.energy<=max&&(wish||p[w].energy()>=g.gifts.energy(w,x))
            &&(allowed(w,x,FRONT)||allowed(w,x,ENERGY)));
        choose(w,"Jogar sem AP · até "+n,pool,true,x->{
            if(x==null){done.run();return;}
            put(w,x,()->freeUnit(w,max,n-1,wish,queen,done));
        });
    }
    void life(int w,Runnable done){
        int n=Math.min(2,Math.min(7-p[w].in(LIFE).size(),p[w].in(DECK).size()));
        if(n<=0){done.run();return;}
        opt(w,"Recuperar vidas",i->{for(int k=0;k<n-i;k++)p[w].move(p[w].top(DECK),LIFE);done.run();},
            n==2?new String[]{"2 vidas","1 vida","Pular"}:new String[]{"1 vida","Pular"});
    }
    void direct(int w){
        Card x=p[w].top(LIFE);if(x!=null){p[w].move(x,SIDELINE);reveal(x,"Vida sem gatilho");}check(w);
    }
    static final String[] TYPES={"Personagem","Evento","Site"};
    int type(Card x){return x.character()?0:x.type.equals("Event")?1:2;}
    // Deck index zero is the last card drawn. Keep every unchosen card in its exact position.
    void soraExchange(int w,Runnable done){
        Player a=p[w];List<Card> deck=a.in(DECK);
        List<Card> last=new ArrayList<>(deck.subList(0,Math.min(3,deck.size())));
        if(last.isEmpty()){done.run();return;}
        Runnable exchange=()->choose(w,"O Jogo Já Começou · escolha no fundo",filter(last,x->!x.tet()),true,take->{
            if(take==null){done.run();return;}
            choose(w,"Sora · substitua pela carta da mão",filter(a.in(HAND),h->g.gifts.handCost(w,h)),true,give->{
                if(give!=null&&take.zone==DECK&&give.zone==HAND){
                    g.gifts.bottom(w,give,top->{
                        if(top)a.move(give,DECK);
                        else{a.bottom(give);a.cards.remove(give);a.cards.add(a.cards.indexOf(take),give);}
                        a.fromBottom(take,HAND);done.run();
                    });return;
                }
                done.run();
            });
        });
        if(costs(w).isEmpty()||last.stream().anyMatch(Card::tet))
            inspect(w,"Fundo de Sora",last,costs(w).isEmpty()?done:exchange);
        else exchange.run();
    }
    List<Card> readyCandidates(int w){
        if(g.attacker==null||w==g.turn||silence[w]||!has(w,"Shiro")||costs(w).isEmpty())
            return Collections.emptyList();
        List<Card> pool=filter(front(w),x->(!x.rest||nativeImanity(x)&&rank(x)==16)
            &&!(g.attacker.noHighBlock&&x.power()>=4000));
        return filter(filterBlocks(pool),x->x.rest);
    }
    void nextMove(int w,Runnable done){
        Card sora=null;
        for(Card c:units(w))if(c.is("005")&&!c.usedTurn.contains("ready")){sora=c;break;}
        if(sora==null){done.run();return;}
        Card source=sora;
        choose(w,"O Próximo Movimento · escolha um Imanity em Rest",readyCandidates(w),true,x->{
            if(x==null){done.run();return;}
            choose(w,"O Próximo Movimento · envie 1 carta ao fundo",filter(p[w].in(HAND),h->g.gifts.handCost(w,h)),true,cost->{
                if(cost==null){done.run();return;}
                opt(w,"Ativar "+x.name+" e enviar "+cost.name+" ao fundo?",i->{
                    if(i==0&&cost.zone==HAND&&Player.line(source.zone)&&readyCandidates(w).contains(x)
                            &&source.usedTurn.add("ready")){
                        g.gifts.bottom(w,cost,top->{if(top)p[w].move(cost,DECK);else p[w].bottom(cost);x.ready(false);done.run();});return;
                    }
                    done.run();
                },"Confirmar e ativar","Cancelar");
            });
        });
    }
    void play(int w,Card c,Runnable done){
        int v=1-w;
        switch(c.code().substring(7)){
            case "001":
                choose(w,"Topo · selecione para enviar ao fundo",top(w,1),true,x->{
                    if(x!=null)place(w,Collections.singletonList(x),true);done.run();
                });return;
            case "002":
                opt(w,"Sora · comprar e depois descartar",i->{
                    if(i==0&&p[w].draw()!=null)e.discard(w,1,done);else done.run();
                },"Comprar 1","Pular");return;
            case "003":choose(w,"Outro personagem (+1000)",filter(units(w),x->x!=c),true,x->{
                if(x!=null)g.gifts.buff(x,1000);done.run();
            });return;
            case "004":case "009":{
                List<Card> pool=top(w,3);
                boolean sora=c.is("004");
                boolean siteOk=find(w,"019")==null&&p[w].in(HAND).stream().noneMatch(x->x.is("019"));
                List<Card> valid=filter(pool,x->sora?x.matchesName("Sora"):x.type.equals("Event")||siteOk&&x.is("019"));
                inspect(w,"Confira o topo",pool,()->choose(w,sora?"Revelar Sora":siteOk?"Revelar Evento ou Disboard":"Revelar Evento",valid,true,x->{
                    if(x!=null){reveal(x,"Revelada");pool.remove(x);p[w].move(x,HAND);}
                    order(w,w,pool,true,done);
                }));return;
            }
            case "005":soraExchange(w,done);return;
            case "006":case "007":alliance(w,c,done);return;
            case "011":order(w,w,top(w,3),false,()->{
                if(has(w,"Sora"))opt(w,"Shiro · comprar mais uma?",i->{if(i==0)p[w].draw();done.run();},"Comprar","Pular");
                else done.run();
            });return;
            case "012":bluff(w,done);return;
            case "013":
                if(materialized(w,c)){
                    c.offer=false;
                    if(c.loyal==w){
                        form(c,3);
                        if(!c.usedTurn.add("shiritori")){done.run();return;}
                        opt(w,"Jibril Leal · arriscar a lealdade?",i->{if(i==0)challenge(w,c,done);else done.run();},"Shiritori","Pular");
                    }else{form(c,2);challenge(w,c,done);}
                }else opt(w,"Juramento dos Flügel",i->{
                    if(i==0)form(c,1);else give(w,v,c);done.run();
                },"Invocação · Independente","Vontade · oferecer ao oponente");
                return;
            case "017":
                withAuthority(w,c,r->{
                    List<Card> pool=front(v);
                    choose(w,"Checkmate · alvo da Front"+authorityHint(w,c,r,pool),filter(pool,x->legalRank(w,r,c,x)),false,x->{
                        if(x==null){done.run();return;}
                        authorize(w,c,x,r,()->{
                            List<Card> alt=filter(units(v),y->y!=x&&y.power()>=x.power());
                            choose(v,"Sacrificar para proteger "+x.name,alt,true,y->{
                                if(y!=null){g.gifts.remove(v,y,SIDELINE,true);done.run();}else remove(w,x,SIDELINE,done);
                            });
                        },done);
                    });
                });return;
            case "018":named(w,"Sora",true,done);return;
            case "019":g.gifts.arrival(w,c,done);return;
            case "021":{
                boolean both=twin(w);
                opt(both?w:v,"The Third Possibility",i->{
                    if(i==0)hostile(w,c,"Cara · retirar da Front",Integer.MAX_VALUE,false,0,done);
                    else if(i==1){e.draw(w,2);done.run();}
                    else die(w,c,both,g.random.nextInt(6)+1,done);
                },"Cara · retirada","Coroa · compra","Terceira Face · dado");return;
            }
            case "023":{
                List<Card> pool=units(w);pool.addAll(units(v));
                choose(w,"Decreto · escolha um personagem",pool,false,x->target(w,c,x,()->{
                    String[] n=new String[15];for(int k=0;k<15;k++)n[k]="EXEED "+(k+2);
                    opt(w,"Decreto · até seu próximo turno",i->{
                        int old=g.gifts.rank(x);
                        x.rank=i+2;x.expires=w;note(x.name+" · EXEED "+x.rank+" até o próximo turno de J"+(w+1));
                        g.gifts.established(x.controller.owner,x,old);
                        if((i==4||i==5)&&x.controller==p[v])curiosity(w,done);else done.run();
                    },n);
                },done));return;
            }
            default:done.run();
        }
    }
    void inspect(int w,String title,List<Card> pool,Runnable done){
        if(pool.isEmpty()){done.run();return;}
        choose(w,title+" · toque para continuar",pool,false,x->done.run());
    }
    void die(int w,Card c,boolean both,int roll,Runnable done){
        int v=1-w;
        note("Terceira Face · dado "+roll+" de 6 · J"+(w+1)+(both?" · dupla em Raid":" · sem dupla"));
        if(!both){
            if(roll<=2)choose(v,"Terceira Face (+2000)",front(v),false,x->{if(x!=null)g.gifts.buff(x,2000);done.run();});
            else if(roll<=4)takeMany(w,c,filter(field(w),x->!x.tet()),new ArrayList<>(),2,false,done);
            else named(w,"Sora",false,done);
        }else if(roll<=2){lockNext[v]=true;note("Dado "+roll+" · AP bloqueados no próximo turno");done.run();}
        else if(roll<=4)takeMany(w,c,filter(field(v),x->!x.tet()),new ArrayList<>(),3,true,done);
        else opt(w,"Dado "+roll+" · prêmio",i->{
            if(i==0)life(w,done);else freeUnit(w,99,2,false,false,done);
        },"Até 2 vidas","Até 2 personagens da Sideline");
    }
    void takeMany(int w,Card c,List<Card> pool,List<Card> chosen,int n,boolean enemy,Runnable done){
        if(enemy)withAuthority(w,c,r->takeRanked(w,c,filter(pool,x->legalRank(w,r,c,x)),chosen,n,true,r,done));
        else takeRanked(w,c,pool,chosen,n,false,0,done);
    }
    void takeRanked(int w,Card c,List<Card> pool,List<Card> chosen,int n,boolean enemy,int r,Runnable done){
        if(n==0||pool.isEmpty()){
            Runnable act=()->sweep(w,c,r,chosen,done);
            if(enemy&&chosen.stream().anyMatch(Card::character))cancel(w,c,act,done);else act.run();
            return;
        }
        choose(w,"Enviar à Sideline · "+n+(enemy?authorityHint(w,c,r,pool):""),pool,enemy,x->{
            if(x!=null){pool.remove(x);chosen.add(x);}
            takeRanked(w,c,pool,chosen,x==null?0:n-1,enemy,r,done);
        });
    }
    void sweepStrike(int w,Card src,List<Card> pool,Runnable done){
        if(pool.isEmpty()){done.run();return;}
        Card x=pool.remove(0);Runnable next=()->sweepStrike(w,src,pool,done);
        if(x.controller!=p[w]&&x.is("007")&&elf(1-w)!=null&&rank(src)>rank(elf(1-w)))hostileResult(w,src,x,Integer.MAX_VALUE,0,next);
        else globalRemove(w,src,rank(src),x,next);
    }
    void sweep(int w,Card src,int r,List<Card> pool,Runnable done){
        if(pool.isEmpty()){done.run();return;}
        Card x=pool.remove(0);
        globalRemove(w,src,r,x,()->sweep(w,src,r,pool,done));
    }
    void bluff(int w,Runnable done){
        choose(w,"Blefe Perfeito · escolha secreta",costs(w),false,x->{
            if(x==null){done.run();return;}
            opt(w,"Declare o tipo",i->{
                note("Blefe · "+TYPES[i]);
                opt(1-w,"Sora declarou "+TYPES[i],j->{
                    if(j==0)p[w].draw();
                    else{
                        reveal(x,i==type(x)?"Verdade":"Blefe");
                        if(i==type(x))e.draw(w,2);else{p[w].move(x,SIDELINE);p[1-w].draw();}
                    }
                    done.run();
                },"Acreditar","Duvidar");
            },TYPES);
        });
    }
    boolean adjacent(int w,Card c,int delta,String id){
        Card x=c.zone==FRONT?p[w].at(FRONT,c.slot+delta):null;return x!=null&&x.is(id);
    }
    void getPair(int w,Card c,Runnable done){
        int delta=c.is("006")?-1:1;
        List<Integer> slots=new ArrayList<>();List<String> labels=new ArrayList<>();labels.add("Adicionar à mão");
        for(Card x:front(w))if(x.is(delta<0?"007":"006")){
            int s=p[w].slotOf(x)+delta;
            if(s>=0&&s<4&&p[w].at(FRONT,s)==null){slots.add(s);labels.add("Jogar em Rest · Front "+(s+1));}
        }
        if(slots.isEmpty()){p[w].move(c,HAND);done.run();return;}
        opt(w,"Get · "+c.name,i->{
            if(i==0)p[w].move(c,HAND);
            else{p[w].move(c,FRONT);c.slot=slots.get(i-1);c.rest=true;e.enqueuePlay(w,c,null);}
            done.run();
        },labels.toArray(new String[0]));
    }


    void form(Card c,int state){
        if(!c.is("013")||!Player.line(c.zone))return;
        if(c.form!=state&&c.form!=0)g.onOverlay.accept(c,false);
        boolean changed=c.form!=state;
        c.form=state;c.interest=0;c.guard=-1;
        if(changed&&state!=0)g.onOverlay.accept(c,true);
        note("Jibril · "+(state==1?"Independente":state==2?"Desafiada":"Leal"));
    }
    void give(int from,int to,Card c){
        if(!c.is("013")||c.controller!=p[from])return;
        c.receivingSeat=to;try{p[from].move(c,HAND);}finally{c.receivingSeat=-1;}p[from].cards.remove(c);
        c.controller=p[to];p[to].cards.add(c);c.offer=true;
        note("Jibril materializada · mão de J"+(to+1));
    }
    void challenge(int w,Card c,Runnable done){
        String[] names={"Materialização","Ausência de Oxigênio","Conhecimento Absoluto"};
        opt(w,"Shiritori · escolha a aposta",i->{note("Shiritori · J"+(w+1)+" · "+names[i]);round(w,c,i,w,done);},names);
    }
    void round(int w,Card c,int stake,int actor,Runnable done){
        if(p[actor].top(DECK)==null){restore();note("Shiritori · empate por falta de cartas");done.run();return;}
        opt(actor,"Shiritori · declare o tipo do seu topo",i->{
            Card x=p[actor].top(DECK);p[actor].move(x,REVEAL);shown.add(x);
            boolean right=type(x)==i;
            reveal(x,"J"+(actor+1)+" · "+TYPES[i]+(right?" ✓":" ✕"));
            if(right){round(w,c,stake,1-actor,done);return;}
            int winner=1-actor;
            opt(winner,"Shiritori · "+x.name+" · vitória de J"+(winner+1),ok->{
                restore();
                if(stake<0){
                    if(winner==w){form(c,3);c.loyal=w;}else note("Jibril permanece Independente");
                    done.run();return;
                }
                Runnable reward=()->{c.loyal=winner;give(w,winner,c);done.run();};
                if(stake==0)recover(winner,2,false,reward);
                if(stake==1){muteNext[actor]=true;note("Ausência de Oxigênio · próximo turno de J"+(actor+1));reward.run();}
                if(stake==2)knowledge(winner,top(winner,7),2,reward);
            },"Continuar");
        },TYPES);
    }
    void restore(){
        for(int i=shown.size()-1;i>=0;i--){Card x=shown.get(i);x.controller.move(x,DECK);}
        shown.clear();
    }
    void knowledge(int w,List<Card> pool,int n,Runnable done){
        if(n==0||pool.stream().allMatch(Card::tet)){order(w,w,pool,false,done);return;}
        choose(w,"Conhecimento Absoluto · para a mão ("+n+")",filter(pool,x->!x.tet()),false,x->{
            pool.remove(x);p[w].move(x,HAND);knowledge(w,pool,n-1,done);
        });
    }
    boolean canPact(int w,Card t){
        return t.tet()&&t.zone==ENERGY&&t.controller==p[w]&&g.gifts.main(w)&&!t.usedTurn.contains("pact")
            &&bonds.stream().noneMatch(link->link.owner==w)&&!units(w).isEmpty()&&!units(1-w).isEmpty();
    }
    void pact(int w,Card t,Runnable done){
        if(!canPact(w,t)){done.run();return;}
        choose(w,"Pacto · escolha um aliado",units(w),true,x->{
            if(x==null){done.run();return;}
            choose(w,"Escolha um personagem adversário de qualquer linha",units(1-w),true,y->{
                if(y!=null&&canPact(w,t)&&units(w).contains(x)&&units(1-w).contains(y)){
                    t.usedTurn.add("pact");bonds.add(new Bond(x,y,w));mark();
                }
                done.run();
            });
        });
    }
    List<String> actions(int w,Card c){
        List<String> list=new ArrayList<>();
        if(g.phase!=Phase.MAIN||w!=g.turn||g.attacker!=null||!Player.line(c.zone))return list;
        if(c.controller!=p[w]||!c.tet()&&c.character()&&silence[w])return list;
        if(!c.elf&&c.zone==FRONT&&c.is("006")&&find(w,"019")!=null&&elf(w)==null)list.add("A Verdadeira Face dos Elfos");
        if(canSeal(w,c))list.add("Confiança Inabalável");
        if(memory[w]!=null&&memory[w].linked(c)&&playableMemory(w,false))list.add(FUTURE);
        if(c.is("019")&&g.gifts.land(w)&&p[w].in(HAND).stream().anyMatch(x->g.gifts.tribute(w,x)))list.add(ExeedLaw.LAND);
        if(c.is("011")&&c.zone==FRONT&&!c.usedTurn.contains("buff")&&!costs(w).isEmpty())list.add("Descartar 1 · +1000 BP");
        if(c.is("012")&&!c.usedTurn.contains("stack")&&costs(w).size()>=3)list.add("Preparação Estratégica");
        if(c.duo()&&!c.usedTurn.contains("queen")&&!front(w).isEmpty())list.add("Sacrifício da Rainha");
        if(c.form==1){
            if(c.interest >= 2)list.add("Desafie Minha Existência · 2 Interesse");
            if(!c.usedTurn.contains("predict")&&p[1-w].top(DECK)!=null)list.add("Prever o topo adversário");
        }
        if (c.form==3&&unused(c,"strike"))list.add("Heaven’s Strike");
        if (c.tet()){
            if(g.gifts.canActivate(w))list.add(ExeedLaw.WORLD);
            if(g.gifts.fourth(w))list.add(ExeedLaw.FOUR);
            if(canPact(w,c))list.add("Pacto Inquebrável");
            if(g.gifts.recallAvailable(w))list.add(ExeedLaw.RECALL);
        }
        return list;
    }
    void main(int w,Card c,Runnable done){
        List<String> list=actions(w,c);
        if(list.isEmpty()){done.run();return;}
        list.add("Voltar");
        opt(w,c.name+" · fase principal",i->resolveMain(w,c,list.get(i),done),list.toArray(new String[0]));
    }
    void resolveMain(int w,Card c,String name,Runnable done){
        if(!actions(w,c).contains(name)){done.run();return;}
        switch(name){
                case "A Verdadeira Face dos Elfos":c.elf=true;g.onOverlay.accept(c,true);illusion(w,c,done);return;
                case FUTURE:useMemory(w,false,x->done.run());return;
                case "Confiança Inabalável":seal(w,c,done);return;
                case ExeedLaw.WORLD:g.gifts.activate(w);done.run();return;
                case ExeedLaw.FOUR:g.gifts.pickFourth(w,done);return;
                case ExeedLaw.LAND:g.gifts.territory(w,done);return;
                case ExeedLaw.RECALL:g.gifts.recall(w,false,done);return;
                case "Descartar 1 · +1000 BP":
                    e.discardCost(w,c,()->{c.usedTurn.add("buff");g.gifts.buff(c,1000);done.run();},done);return;
                case "Preparação Estratégica":
                    stack(w,c,new ArrayList<>(),done);return;
                case "Sacrifício da Rainha":
                    choose(w,"Sacrificar personagem da Front",front(w),true,x->{
                        if(x==null||!actions(w,c).contains("Sacrifício da Rainha")||!front(w).contains(x)){done.run();return;}
                        c.usedTurn.add("queen");p[w].move(x,SIDELINE);
                        queenPlay(w,x.energy,done);
                    });return;
                case "Desafie Minha Existência · 2 Interesse":
                    c.interest-=2;note("Shiritori · J"+(w+1)+" · pela lealdade");round(w,c,-1,w,done);return;
                case "Prever o topo adversário":
                    opt(w,"Um Espetáculo Digno de Mim",j->{
                        if(j>=TYPES.length||!actions(w,c).contains("Prever o topo adversário")){done.run();return;}
                        c.usedTurn.add("predict");Card x=p[1-w].top(DECK);
                        if(type(x)==j){c.interest++;c.guard=2+(1-w);}
                        reveal(x,"Previsão "+TYPES[j]+(type(x)==j?" ✓":" ✕"));done.run();
                    },TYPES[0],TYPES[1],TYPES[2],"Cancelar");return;
                case "Heaven’s Strike":
                    opt(w,"Retirar os demais personagens das duas Front Lines?",j->{
                        if(j!=0){done.run();return;}
                        spend(c,"strike");c.strike=true;note("Heaven’s Strike · 500 BP");
                        List<Card> pool=front(w);pool.addAll(front(1-w));pool.remove(c);sweepStrike(w,c,pool,done);
                    },"Confirmar","Cancelar");return;
                case "Pacto Inquebrável":pact(w,c,done);return;
                default:done.run();
            }
    }
    void stack(int w,Card source,List<Card> acc,Runnable done){
        if(!actions(w,source).contains("Preparação Estratégica")||!costs(w).containsAll(acc)){done.run();return;}
        if(acc.size()==3){
            source.usedTurn.add("stack");
            for(Card x:acc)p[w].move(x,DECK);
            place(w,acc,false);done.run();return;
        }
        choose(w,"Para o topo · "+(acc.size()+1)+"ª",filter(costs(w),x->!acc.contains(x)),true,x->{if(x==null){done.run();return;}acc.add(x);stack(w,source,acc,done);});
    }
    void attack(int w,Card c,Runnable done){
        int v=1-w;prediction=-1;
        if(c.form==3&&!silence[w]&&twin(w))for(Card x:units(v))if(x.power()<=2000)x.rest=true;
        Runnable reply=()->{
            Card j=loyal(v,"cancel");
            if(j!=null&&pair(v)&&c.power()<=3000&&!silence[v]){
                opt(v,"Desprezo pelos Inferiores · "+c.name,i->{
                    if(i==0){g.attacker=null;c.rest=true;j.usedTurn.add("cancel");note("Ataque cancelado");}
                    done.run();
                },"Cancelar ataque","Pular");
            }else done.run();
        };
        if (c.duo()&&!silence[w]&&c.usedTurn.add("guess"))
            opt(w,"Xeque-Mate Psicológico · previsão secreta",i->{prediction=i;reply.run();},"Vai bloquear","Não vai bloquear");
        else reply.run();
    }
    void beforeBlock(Card b,Runnable done){
        int w=g.turn,v=1-w;
        Runnable battle=()->{
            if(b==null&&intimidate(w,g.attacker,done))return;
            if(b!=null&&b.duo()&&!silence[v]&&combat(g.attacker,b)>combat(b,g.attacker)
              &&unused(b,"save")&&p[v].in(DECK).size()>=3){
                opt(v,"Derrota Calculada · enviar 3, rival compra 3",i->{
                    if(i==0){spend(b,"save");e.mill(v,3);e.draw(w,3);saved=true;note("Derrota Calculada · Kūhaku permanece");}
                    done.run();
                },"Impedir saída","Pular");
            }else done.run();
        };
        if(prediction<0){battle.run();return;}
        boolean hit=(prediction==0)==(b!=null);
        note("Previsão · "+(prediction==0?"bloquear":"não bloquear")+(hit?" ✓":" ✕"));prediction=-1;
        if(hit){p[w].draw();battle.run();return;}
        Card k=g.attacker;
        if(!used.contains(w+":plan"))opt(w,"Tudo Conforme o Planejado",i->{
            if(i==0){used.add(w+":plan");recover(w,2,true,battle);}else{p[v].draw();battle.run();}
        },"Recuperar até 2 da Sideline","Oponente compra 1");
        else{p[v].draw();battle.run();}
    }
}

