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
    boolean left,tetExit,saved;
    final boolean[] noAp=new boolean[2],silence=new boolean[2],lockNext=new boolean[2],muteNext=new boolean[2],drew=new boolean[2];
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
    void reveal(Card x,String why){note(why+" · "+x.name+" ("+x.id+")");}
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
    boolean doubleReady(int w){
        return raid(w,"Sora",true)!=null && raid(w,"Shiro",true)!=null &&
            filter(front(w),x->x.isName("Sora")||x.isName("Shiro")).size()==2;
    }
    boolean allowed(int w,Card c,Zone z){
        if(c.tet())return z==FRONT;
        if(c.duo()&&!Player.line(c.zone)){
            for(Card x:p[w].in(FRONT))if(x.isName("Sora")||x.isName("Shiro"))return false;
        }
        return z!=FRONT||c.duo()||!(c.isName("Sora")||c.isName("Shiro"))||find(w,"016")==null;
    }
    boolean materialized(int w,Card c){
        return c.is("013")&&c.controller==p[w]&&(c.loyal==w||c.offer&&c.original==1-w);
    }
    boolean free(int w,Card c){return c.zone==HAND&&materialized(w,c);}
    void doublePlay(int w,Card c,int slot){
        Card a=raid(w,"Sora",true),b=raid(w,"Shiro",true);
        int target=slot<0?a.slot:slot;
        if(c.zone!=HAND||!c.duo()||!p[w].cards.contains(c)||g.phase!=Phase.MAIN||!doubleReady(w)
           ||target>3||p[w].at(FRONT,target)!=null&&target!=a.slot&&target!=b.slot)throw new IllegalArgumentException("Raid Duplo indisponível");
        p[w].move(a,SIDELINE);p[w].move(b,SIDELINE);p[w].move(c,FRONT);
        c.slot=target;c.doubleRaid=true;c.rest=false;note("Raid Duplo · Kūhaku");
    }
    static int base(Card c){
        if(c.tet()||!c.character())return 0;
        if(c.blank())return c.is("006")?7:c.is("009")||c.is("013")?6:16;
        return Math.max(2,Math.min(16,18-c.bp/500)-(c.realRaid()?1:0));
    }
    static int rank(Card x){return x.rank>0&&!x.tet()?x.rank:base(x);}
    boolean site(){
        for(Player a:p)for(Card c:a.cards)if(c.is("019")&&Player.line(c.zone))return true;
        return false;
    }
    String badge(Card x){
        if(x.id.isEmpty())return "";
        if(!x.character()||!x.blank()&&!site())return "";
        return x.tet()?"∞ — DEUS ÚNICO":"EXEED "+rank(x)+(x.rank>0?" ✦":"");
    }
    int combat(Card x,Card y){
        int bp=x.form==1?5000:x.power();
        if(site()&&rank(x)>0&&rank(y)>0){
            if(rank(x)<rank(y))bp+=500;
            if(rank(x)==16&&rank(y)<=10)bp+=1000;
        }
        return bp;
    }
    boolean canAttack(Card c){
        if(c.tet()||c.form==1)return false;
        if(c.power()<=2000)for(Player a:p)for(Card x:a.cards)if(x.form==1)return false;
        return true;
    }
    boolean required(Card c){return g.attacker!=null&&c.form==1&&g.attacker.power()>4000;}
    List<Card> filterBlocks(List<Card> b){
        Card a=g.attacker;if(a==null)return b;
        int w=g.turn;
        b.removeIf(x->x.tet()||x.form==1&&!required(x)&&x.guard!=w||
            a.form==3&&has(w,"Sora")&&x.power()<a.power()||
            (a.isName("Sora")||a.isName("Shiro"))&&has(w,"Sora")&&loyal(w,"")!=null&&x.power()<3000);
        if(b.stream().anyMatch(this::required))b.removeIf(x->!required(x));
        return b;
    }
    static final class Bond {
        Card a,b;int owner;
        Bond(Card x,Card y,int w){a=x;b=y;owner=w;}
        Card other(Card x){return x==a?b:x==b?a:null;}
    }
    void mark(){for(Card x:all()){x.chain=false;for(Bond b:bonds)if(b.other(x)!=null)x.chain=true;}}
    void depart(Card c){
        if(c.character())left=true;
        c.form=c.interest=c.rank=c.pieces0=c.pieces1=0;c.expires=c.guard=c.mission=-1;
        c.strike=c.weak=c.doubleRaid=c.chain=false;c.offer=false;
        // Either linked character leaving the field triggers the other.
        // Remove the link before queuing the effect to prevent recursion.
        for(Bond link:new ArrayList<>(bonds)){
            Card other=link.other(c);
            if(other==null)continue;
            bonds.remove(link);
            g.queue.add(link.owner,"Resolver efeito",done->{
                if(Player.line(other.zone))remove(link.owner,other,SIDELINE,done);else done.run();
            });
        }
        mark();
    }
    void defeat(Card a,Card b){
        int w=g.turn;
        if(site()&&rank(a)>rank(b)&&!drew[w]){
            p[w].draw();drew[w]=true;note("Contra a Hierarquia · compra");
        }

        for(Card t:all())if(t.tet()&&t.mission==0)g.queue.add(w,"Desafio divino",done->score(w,t,0,done));
    }
    void start(){
        int w=g.turn;
        left=false;Arrays.fill(drew,false);
        silence[w]=muteNext[w];muteNext[w]=false;silence[1-w]=false;
        noAp[w]=lockNext[w];lockNext[w]=false;noAp[1-w]=false;
        if(noAp[w])for(Card c:p[w].in(AP))c.rest=true;
        // Links persist until either character leaves the field.
        for(Player a:p)for(Card c:a.cards){
            c.usedTurn.clear();
            if(c.expires==w){c.rank=0;c.expires=-1;}
            if(a==p[w]){c.weak=false;c.guard=-1;}
        }
        if(e==null)return;
        mark();
        for(Card t:all())if(t.tet()){
            t.mission=-1;
            g.queue.add(w,"Tet · missão secreta",done->opt(w,"Tet · escolha em segredo",i->{t.mission=i;done.run();},
                "Vencer uma batalha","Encerrar sem gastar AP","Sacrificar uma vida"));
        }
    }
    void end(int w){
        for(Card c:all()){
            if(c.tet()&&c.mission==1&&p[w].spent==0)
                g.queue.add(w,"Missão sem AP",d->score(w,c,1,d));
            if(c.controller!=p[w])continue;
            if(c.form==1&&!left)g.queue.add(w,"Entediada há 6.000 anos",d->{
                if(left||c.form!=1){d.run();return;}
                Card life=p[w].top(LIFE);if(life==null){g.winner=1-w;d.run();return;}
                p[w].move(life,REVEAL);note("Tédio de Jibril · 1 dano");
                Runnable finish=()->{if(life.zone==REVEAL)p[w].move(life,SIDELINE);check(w);d.run();};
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
    boolean legal(int w,Card src,Card x){
        if(x.tet())return false;
        if(x.controller==p[w]||!src.character()||!x.is("013"))return true;
        if(x.form==3&&src.power()<x.power())return false;
        return rank(src)<=rank(x)||units(w).stream().anyMatch(y->y!=src);
    }
    void target(int w,Card src,Card x,Runnable act,Runnable done){
        if(x==null||!legal(w,src,x)){if(x!=null)note("Alvo inválido");done.run();return;}
        if(x.controller==p[w]){act.run();return;}
        Runnable resolve=()->cancel(w,src,act,done);
        if(src.character()&&x.is("013")&&rank(src)>rank(x)){
            choose(w,"Curvem-se · envie outro aliado à Sideline",filter(units(w),y->y!=src),true,y->{
                if(y==null){done.run();return;}
                p[w].move(y,SIDELINE);resolve.run();
            });
        }else resolve.run();
    }
    void cancel(int w,Card src,Runnable act,Runnable done){
        int v=1-w;Card k=find(v,"016");
        if(k==null||k.usedTurn.contains("magic")||silence[v]||p[v].in(HAND).isEmpty()){act.run();return;}
        choose(v,"Sua Magia Não Funciona · descarte para anular "+src.name,p[v].in(HAND),true,x->{
            if(x==null){act.run();return;}
            p[v].move(x,SIDELINE);k.usedTurn.add("magic");note("Efeito anulado · Kūhaku");done.run();
        });
    }
    void remove(int w,Card x,Zone dest,Runnable done){
        if(!Player.line(x.zone)||x.tet()){done.run();return;}
        int v=x.controller.owner;
        Runnable out=()->{p[v].move(x,dest);done.run();};
        if(v==w||silence[v]){out.run();return;}
        if(x.is("013")&&unused(x,"revive")){
            opt(v,"Reconstituição Celestial · 1000 BP até seu próximo turno",i->{
                if(i!=0){out.run();return;}
                spend(x,"revive");x.weak=true;note("Retirada impedida · Jibril");done.run();
            },"Impedir retirada","Deixar sair");return;
        }
        Card f=x.zone==FRONT&&x.slot>0?p[v].at(FRONT,x.slot-1):null;
        if(g.turn!=v&&x.is("007")&&f!=null&&f.is("006")&&!f.usedTurn.contains("elf")&&!p[v].in(HAND).isEmpty()){
            choose(v,"Proteção Élfica · descarte para salvar Chlammy",p[v].in(HAND),true,y->{
                if(y==null){out.run();return;}
                f.usedTurn.add("elf");p[v].move(y,SIDELINE);note("Retirada impedida · Fi");done.run();
            });return;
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
    void hostile(int w,Card src,String title,int max,boolean skip,int change,Runnable done){
        List<Card> pool=filter(front(1-w),x->x.power()<=max&&legal(w,src,x));
        choose(w,title,pool,skip,x->target(w,src,x,()->{
            if(change==1){x.rest=true;done.run();}
            else if(change==2)remove(w,x,HAND,done);
            else if(change==0)remove(w,x,SIDELINE,done);
            else {x.bonus+=change;if ((x.blank()||src.blank())&&x.power()==0)remove(w,x,SIDELINE,done);else done.run();}
        },done));
    }

    List<Card> top(int w,int n){
        List<Card> list=p[w].in(DECK);Collections.reverse(list);
        return new ArrayList<>(list.subList(0,Math.min(n,list.size())));
    }
    void shuffle(int w){
        List<Card> list=p[w].in(DECK);Collections.shuffle(list,g.random);
        p[w].cards.removeAll(list);p[w].cards.addAll(list);
    }
    void place(int w,List<Card> ordered,boolean bottom){
        List<Card> pile=p[w].cards;pile.removeAll(ordered);
        List<Card> a=new ArrayList<>(ordered);Collections.reverse(a);
        if(bottom)pile.addAll(0,a);else pile.addAll(a);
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
    void search(int w,boolean decree,Runnable done){
        List<Card> valid=filter(p[w].in(DECK),x->decree?x.is("013")||x.is("009"):base(x)>0&&base(x)<=6);
        choose(w,decree?"Escolha Jibril para o topo":"Superiores dos Exceed · revelar e comprar",valid,true,x->{
            if(x!=null){reveal(x,"Revelada");if(!decree)p[w].move(x,HAND);else p[w].cards.remove(x);}
            shuffle(w);if(decree&&x!=null)p[w].cards.add(x);done.run();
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
        choose(w,"Recuperar da Sideline · "+n,filter(p[w].in(SIDELINE),x->!x.is("021")),optional,x->{
            if(x==null){done.run();return;}
            p[w].move(x,HAND);recover(w,n-1,optional,done);
        });
    }
    void put(int w,Card x,Runnable done){
        if(x.is("013")&&!free(w,x)){done.run();return;}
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
            p[w].move(x,z);x.slot=pos%4;x.rest=true;e.enqueuePlay(w,x,null);done.run();
        },labels.toArray(new String[0]));
    }
    void freeUnit(int w,int max,int n,boolean wish,boolean queen,Runnable done){
        if(n<=0){done.run();return;}
        List<Card> pool=filter(p[w].cards,x->(x.zone==HAND&&(wish||queen)||x.zone==SIDELINE&&!queen)
            &&x.character()&&(x.is("013")?free(w,x):wish||!x.raid())&&x.energy<=max&&(wish||p[w].energy()>=x.energy)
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
                if(x!=null)x.bonus+=1000;done.run();
            });return;
            case "004":case "009":{
                List<Card> pool=top(w,3);
                boolean sora=c.is("004");
                List<Card> valid=filter(pool,x->sora?x.matchesName("Sora"):x.type.equals("Event"));
                inspect(w,"Confira o topo",pool,()->choose(w,sora?"Revelar Sora":"Revelar evento",valid,true,x->{
                    if(x!=null){reveal(x,"Revelada");pool.remove(x);p[w].move(x,HAND);}
                    order(w,w,pool,true,done);
                }));return;
            }
            case "005":
                if(has(w,"Shiro"))hostile(w,c,"Reduzir BP (−1000)",Integer.MAX_VALUE,true,-1000,done);
                else done.run();return;
            case "006":order(w,w,top(w,2),false,()->{
                if(front(w).stream().anyMatch(x->x.is("007")))p[w].draw();done.run();
            });return;
            case "007":{
                List<Card> pool=top(v,2);
                if(adjacent(w,c,-1,"006"))choose(w,"Topo rival · enviar uma ao fundo",pool,true,x->{
                    if(x!=null){pool.remove(x);place(v,Collections.singletonList(x),true);}
                    order(w,v,pool,false,done);
                });else order(w,v,pool,false,done);return;
            }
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
                choose(w,"Checkmate · alvo da Front",front(v),false,x->target(w,c,x,()->{
                    List<Card> alt=filter(units(v),y->y!=x&&y.power()>=x.power());
                    choose(v,"Sacrificar para proteger "+x.name,alt,true,y->{
                        if(y!=null){p[v].move(y,SIDELINE);done.run();}else remove(w,x,SIDELINE,done);
                    });
                },done));return;
            case "018":named(w,"Sora",true,done);return;
            case "019":note("Disboard · Hierarquia EX disponível");done.run();return;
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
                        x.rank=i+2;x.expires=w;note(x.name+" · EXEED "+x.rank+" até o próximo turno de J"+(w+1));
                        if((i==4||i==5)&&x.controller==p[v])search(w,true,done);else done.run();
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
            if(roll<=2)choose(v,"Terceira Face (+2000)",front(v),false,x->{if(x!=null)x.bonus+=2000;done.run();});
            else if(roll<=4)takeMany(w,c,filter(field(w),x->!x.tet()),new ArrayList<>(),2,false,done);
            else named(w,"Sora",false,done);
        }else if(roll<=2){lockNext[v]=true;note("Dado "+roll+" · AP bloqueados no próximo turno");done.run();}
        else if(roll<=4)takeMany(w,c,filter(field(v),x->!x.tet()),new ArrayList<>(),3,true,done);
        else opt(w,"Dado "+roll+" · prêmio",i->{
            if(i==0)life(w,done);else freeUnit(w,99,2,false,false,done);
        },"Até 2 vidas","Até 2 personagens da Sideline");
    }
    void takeMany(int w,Card c,List<Card> pool,List<Card> chosen,int n,boolean enemy,Runnable done){
        if(n==0||pool.isEmpty()){
            Runnable act=()->sweep(w,chosen,done);
            if(enemy&&chosen.stream().anyMatch(Card::character))cancel(w,c,act,done);else act.run();
            return;
        }
        choose(w,"Enviar à Sideline · "+n,pool,enemy,x->{
            if(x!=null){pool.remove(x);chosen.add(x);}
            takeMany(w,c,pool,chosen,x==null?0:n-1,enemy,done);
        });
    }
    void sweep(int w,List<Card> pool,Runnable done){
        if(pool.isEmpty()){done.run();return;}
        remove(w,pool.remove(0),SIDELINE,()->sweep(w,pool,done));
    }
    void bluff(int w,Runnable done){
        choose(w,"Blefe Perfeito · escolha secreta",p[w].in(HAND),false,x->{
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
        c.form=state;c.interest=0;c.guard=-1;
        note("Jibril · "+(state==1?"Independente":state==2?"Desafiada":"Leal"));
    }
    void give(int from,int to,Card c){
        p[from].move(c,HAND);p[from].cards.remove(c);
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
        if(n==0||pool.isEmpty()){order(w,w,pool,false,done);return;}
        choose(w,"Conhecimento Absoluto · para a mão ("+n+")",pool,false,x->{
            pool.remove(x);p[w].move(x,HAND);knowledge(w,pool,n-1,done);
        });
    }
    void score(int w,Card t,int mission,Runnable done){
        if(t.mission!=mission||t.zone!=FRONT){done.run();return;}
        t.mission=-1;
        int mask=w==0?(t.pieces0|=1<<mission):(t.pieces1|=1<<mission);
        note("Missão "+(char)('A'+mission)+" · J"+(w+1)+" · "+Integer.bitCount(mask)+" peças");
        if(Integer.bitCount(mask)<2){done.run();return;}
        Runnable finish=()->{
            tetExit=true;try{t.controller.move(t,SIDELINE);}finally{tetExit=false;}
            note("Desejo concedido · J"+(w+1));done.run();
        };
        opt(w,"Tet · o desejo do vencedor",i->{
            if(i==0)life(w,finish);
            else if(i==1){direct(1-w);finish.run();}
            else freeUnit(w,4,1,true,false,finish);
        },"Recuperar até 2 vidas","Retirar 1 vida rival sem gatilho","Jogar personagem até custo 4");
    }
    void bet(int w,Card t,Runnable done){
        int v=1-w;t.usedTurn.add("bet");
        opt(v,"Tet · qual custo vence?",i->{
            String s=i==0?"Maior custo":"Menor custo";note("Aposta · "+s);
            choose(w,s+" · escolha secreta",p[w].in(HAND),false,x->
                choose(v,s+" · escolha secreta",p[v].in(HAND),false,y->{
                    int r=Integer.compare(x.energy,y.energy)*(i==0?1:-1);
                    note(x.name+" ["+x.id+"] ("+x.energy+") × "+y.name+" ["+y.id+"] ("+y.energy+") · "+(r==0?"empate":"vence J"+((r>0?w:v)+1)));
                    if(r!=0){p[r>0?v:w].move(r>0?y:x,SIDELINE);p[r>0?w:v].draw();}
                    done.run();
                }));
        },"Maior","Menor");
    }
    void pact(int w,Card t,Runnable done){
        choose(w,"Pacto · escolha um aliado",front(w),false,x->
            choose(w,"Escolha 1 personagem da Front Line adversária",filter(front(1-w),y->legal(w,t,y)),false,y->{
                if(x==null||y==null){done.run();return;}
                t.usedTurn.add("pact");
                bonds.add(new Bond(x,y,w));mark();done.run();
            }));
    }
    List<String> actions(int w,Card c){
        List<String> list=new ArrayList<>();
        if(g.phase!=Phase.MAIN||w!=g.turn||g.attacker!=null||!Player.line(c.zone))return list;
        if(c.tet()&&c.mission==2&&!p[w].in(LIFE).isEmpty())list.add("Sacrificar 1 vida para o desafio");
        if(c.controller!=p[w]||c.character()&&silence[w])return list;
        if(c.is("019")&&!used.contains(w+":search"))list.add("Superiores dos Exceed");
        if(c.is("011")&&c.zone==FRONT&&!c.usedTurn.contains("buff")&&!p[w].in(HAND).isEmpty())list.add("Descartar 1 · +1000 BP");
        if(c.is("012")&&!c.usedTurn.contains("stack")&&p[w].in(HAND).size()>=3)list.add("Preparação Estratégica");
        if(c.duo()&&!c.usedTurn.contains("queen")&&!front(w).isEmpty())list.add("Sacrifício da Rainha");
        if(c.form==1){
            if(c.interest >= 2)list.add("Desafie Minha Existência · 2 Interesse");
            if(!c.usedTurn.contains("predict")&&p[1-w].top(DECK)!=null)list.add("Prever o topo adversário");
        }
        if (c.form==3&&unused(c,"strike"))list.add("Heaven’s Strike");
        if (c.tet()){
            if(!c.usedTurn.contains("bet")&&p[w].top(HAND)!=null&&p[1-w].top(HAND)!=null)list.add("Aposta de Mesmo Valor");
            if(!c.usedTurn.contains("pact")&&!front(w).isEmpty()&&front(1-w).stream().anyMatch(x->legal(w,c,x)))list.add("Pacto Inquebrável");
        }
        return list;
    }
    void main(int w,Card c,Runnable done){
        List<String> list=actions(w,c);
        if(list.isEmpty()){done.run();return;}
        list.add("Voltar");
        opt(w,c.name+" · fase principal",i->{
            switch(list.get(i)){
                case "Sacrificar 1 vida para o desafio":
                    direct(w);if(g.winner<0)score(w,c,2,done);else done.run();return;
                case "Superiores dos Exceed":used.add(w+":search");search(w,false,done);return;
                case "Descartar 1 · +1000 BP":
                    e.discard(w,1,()->{c.usedTurn.add("buff");c.bonus+=1000;done.run();});return;
                case "Preparação Estratégica":
                    c.usedTurn.add("stack");stack(w,new ArrayList<>(),done);return;
                case "Sacrifício da Rainha":
                    choose(w,"Sacrificar personagem da Front",front(w),true,x->{
                        if(x==null){done.run();return;}
                        c.usedTurn.add("queen");p[w].move(x,SIDELINE);
                        freeUnit(w,x.energy,1,false,true,done);
                    });return;
                case "Desafie Minha Existência · 2 Interesse":
                    c.interest-=2;note("Shiritori · J"+(w+1)+" · pela lealdade");round(w,c,-1,w,done);return;
                case "Prever o topo adversário":
                    opt(w,"Um Espetáculo Digno de Mim",j->{
                        c.usedTurn.add("predict");Card x=p[1-w].top(DECK);
                        if(type(x)==j){c.interest++;c.guard=1-w;}
                        reveal(x,"Previsão "+TYPES[j]+(type(x)==j?" ✓":" ✕"));done.run();
                    },TYPES);return;
                case "Heaven’s Strike":
                    opt(w,"Retirar os demais personagens das duas Front Lines?",j->{
                        if(j!=0){done.run();return;}
                        spend(c,"strike");c.strike=true;note("Heaven’s Strike · 500 BP");
                        List<Card> pool=front(w);pool.addAll(front(1-w));pool.remove(c);sweep(w,pool,done);
                    },"Confirmar","Cancelar");return;
                case "Aposta de Mesmo Valor":bet(w,c,done);return;
                case "Pacto Inquebrável":pact(w,c,done);return;
                default:done.run();
            }
        },list.toArray(new String[0]));
    }
    void stack(int w,List<Card> acc,Runnable done){
        if(acc.size()==3){
            for(Card x:acc)p[w].move(x,DECK);
            place(w,acc,false);done.run();return;
        }
        choose(w,"Para o topo · "+(acc.size()+1)+"ª",filter(p[w].in(HAND),x->!acc.contains(x)),false,x->{acc.add(x);stack(w,acc,done);});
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
        if(unused(k,"plan"))opt(w,"Tudo Conforme o Planejado",i->{
            if(i==0){spend(k,"plan");recover(w,2,true,battle);}else{p[v].draw();battle.run();}
        },"Recuperar até 2 da Sideline","Oponente compra 1");
        else{p[v].draw();battle.run();}
    }
}

