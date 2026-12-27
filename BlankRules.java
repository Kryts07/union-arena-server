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
    final int[] tetMission={-1,-1};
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
    boolean doubleReady(int w){
        return raid(w,"Sora",true)!=null && raid(w,"Shiro",true)!=null &&
            filter(front(w),x->x.isName("Sora")||x.isName("Shiro")).size()==2;
    }
    boolean allowed(int w,Card c,Zone z){
        if(c.is("019") && (z!=ENERGY || site()&&!Player.line(c.zone)))return false;
        if(c.tet())return z==FRONT;
        if(c.duo()&&!Player.line(c.zone))return false;

        return z!=FRONT||c.duo()||!(c.isName("Sora")||c.isName("Shiro"))||find(w,"016")==null;
    }
    boolean materialized(int w,Card c){
        return c.is("013")&&c.controller==p[w]&&(c.loyal==w||c.offer&&c.original==1-w);
    }
    boolean free(int w,Card c){return c.zone==HAND&&materialized(w,c);}
    void doublePlay(int w,Card c,int slot){
        Card a=raid(w,"Sora",true),b=raid(w,"Shiro",true);
        if(a==null||b==null)throw new IllegalArgumentException("Dois Raids necessários");
        int target=slot<0?a.slot:slot;
        if((c.zone!=HAND&&c.zone!=MEMORY)||!c.duo()||!p[w].cards.contains(c)||(c.zone!=MEMORY&&g.phase!=Phase.MAIN)||!doubleReady(w)
           ||target>3||p[w].at(FRONT,target)!=null&&target!=a.slot&&target!=b.slot)throw new IllegalArgumentException("Raid Duplo indisponível");
        p[w].move(a,SIDELINE);p[w].move(b,SIDELINE);p[w].move(c,FRONT);
        c.slot=target;c.doubleRaid=true;c.rest=false;note("Raid Duplo · Kūhaku");
    }
    static int base(Card c){
        if(c.is("006A"))return 7;
        if(c.tet()||!c.character())return 0;
        if(c.blank())return c.is("006")?7:c.is("009")||c.is("013")?6:16;
        return ExeedLaw.external(c.bp,c.realRaid());
    }
    static int rank(Card x){return x.rank>0&&!x.tet()?x.rank:base(x);}
    final boolean[] siteRights=new boolean[2];
    boolean siteRelease;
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
        if(!ownDisboard(x)||x.tet()||y.tet())return bp;
        int a=rank(x),b=rank(y);
        if(nativeImanity(x))bp+=ExeedLaw.humanity(a,b);
        if(x.blank()&&a>=2&&a<=7&&!y.blank()&&b>a&&x.controller!=null) {
            // Jibril leal ao rival não recebe o bônus do antigo controlador.
            if(x.original<0||x.original==x.controller.owner)bp+=1000;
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
        Card a,b;int owner;
        Bond(Card x,Card y,int w){a=x;b=y;owner=w;}
        Card other(Card x){return x==a?b:x==b?a:null;}
    }
    void mark(){for(Card x:all()){x.chain=false;for(Bond b:bonds)if(b.other(x)!=null)x.chain=true;}}
    void depart(Card c){
        if(c.form>0)g.onOverlay.accept(c,false);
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
        int w=a.controller.owner;
        if(ownDisboard(a)&&nativeImanity(a)&&rank(a)>rank(b)&&rank(b)>0&&!drew[w]){
            drew[w]=true;
            g.queue.add(w,"A Humanidade Não se Curva",done->{
                List<Card> deck=p[w].in(DECK);
                List<Card> bottom=new ArrayList<>(deck.subList(0,Math.min(3,deck.size())));
                bottom.removeIf(Card::tet);
                choose(w,"Consulte as últimas 3 cartas · adicione até 1 à mão",bottom,true,c->{
                    if(c!=null)p[w].fromBottom(c,HAND);
                    done.run();
                });
            });
        }
        for(Card t:all())if(t.tet()&&tetMission[w]==0)g.queue.add(w,"Desafio divino",done->score(w,t,0,done));
    }
    void start(){
        used.removeIf(key->key.startsWith("magic:")||key.startsWith("love:"));
        for(Player a:p){Card fi=elf(a.owner);if(fi!=null)g.queue.add(a.owner,"Ilusão Élfica",d->illusion(a.owner,fi,d));}
        int w=g.turn;
        left=false;Arrays.fill(drew,false);
        silence[w]=muteNext[w];muteNext[w]=false;silence[1-w]=false;
        noAp[w]=lockNext[w];lockNext[w]=false;noAp[1-w]=false;
        if(noAp[w])for(Card c:p[w].in(AP))c.rest=true;
        // Links persist until either character leaves the field.
        for(Player a:p)for(Card c:a.cards){
            c.usedTurn.clear();
            if(c.expires==w){c.rank=0;c.expires=-1;}
            if(a==p[w])c.weak=false;
            c.guard=c.form==1&&a!=p[w]&&c.guard==2+w?w:-1;
        }
        if(e==null)return;
        mark();
        tetMission[w]=-1;
        for(Card t:all())if(t.tet()){
            t.mission=-1;
            int mask=w==0?t.pieces0:t.pieces1;
            ArrayList<Integer> available=new ArrayList<>();
            ArrayList<String> labels=new ArrayList<>();
            String[] names={"Vencer uma batalha","Encerrar sem gastar AP","Sacrificar uma vida"};
            for(int i=0;i<3;i++)if((mask&(1<<i))==0){available.add(i);labels.add(names[i]);}
            if(!available.isEmpty())g.queue.add(w,"Tet · missão secreta",done->
                opt(w,"Tet · escolha em segredo",i->{tetMission[w]=available.get(i);t.mission=tetMission[w];done.run();},
                    labels.toArray(new String[0])));
        }
    }
    void end(int w){
        for(Card c:all()){
            if(c.tet()&&tetMission[w]==1&&p[w].spent==0)
                g.queue.add(w,"Missão sem AP",d->score(w,c,1,d));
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
        if(x==null||x.tet()||x.is("019")&&!siteRights[w])return false;
        if(x.controller==p[w])return true;
        if(src.character()&&x.is("013")&&x.form==3&&src.power()<x.power())return false;
        if(src.character()&&x.is("013")&&sourceRank>rank(x)&&units(w).stream().noneMatch(y->y!=src))return false;
        if(!site())return true;
        int cost=ExeedLaw.extraCost(sourceRank,rank(x));
        return cost>=0&&(cost==0||p[w].in(HAND).stream().anyMatch(card->card!=src));
    }
    boolean eventAvailable(int w,Card src){
        if(!site())return true;
        int cap;
        if(src.is("017"))cap=Integer.MAX_VALUE;
        else if(src.id.equals("official_sao_065"))cap=has(w,"Kirito")?5000:3000;
        else if(src.id.equals("official_bleach_064"))cap=has(w,"Ichigo Kurosaki")?5000:3000;
        else return true;
        for(Card enemy:front(1-w))if(enemy.power()<=cap&&legal(w,src,enemy))return true;
        return false;
    }
    String authorityHint(int w,Card src,int r,List<Card> candidates){
        if(!site())return "";
        int illegal=0,paid=0;
        for(Card x:candidates)if(!legalRank(w,r,src,x))illegal++;
        else if(ExeedLaw.extraCost(r,rank(x))==1)paid++;
        return " · EXEED "+r+" · "+illegal+" proibido(s)"+(paid==0?"":" · "+paid+" com custo de 1 carta");

    }
    boolean legal(int w,Card src,Card x){
        if(src.type.equals("Event")&&site()){
            List<Card> options=casters(w);
            if(options.isEmpty())return legalRank(w,16,src,x);
            return options.stream().anyMatch(c->legalRank(w,rank(c),src,x));
        }
        return legalRank(w,authority(src),src,x);
    }
    void target(int w,Card src,Card x,Runnable act,Runnable done){
        if(x==null||!legal(w,src,x)){if(x!=null)note("Alvo inválido");done.run();return;}
        if(src.type.equals("Event")&&site()&&x.controller!=p[w]){
            List<Card> options=casters(w);
            if(options.isEmpty()){authorize(w,src,x,16,act,done);return;}
            choose(w,"Conjurador do evento · escolha um personagem (sem Rest)",options,false,c->{
                if(c==null){done.run();return;}
                note("Magia · EXEED "+rank(c));
                authorize(w,src,x,rank(c),act,done);
            });return;
        }
        authorize(w,src,x,authority(src),act,done);
    }
    void authorize(int w,Card src,Card x,int sourceRank,Runnable act,Runnable done){
        if(!legalRank(w,sourceRank,src,x)){done.run();return;}
        if(x.controller==p[w]){act.run();return;}
        Runnable resolve=()->targetLegacy(w,src,x,act,done);
        int cost=site()?ExeedLaw.extraCost(sourceRank,rank(x)):0;
        if(cost<0){done.run();return;}
        if(cost==1){
            choose(w,"Autoridade das Raças · envie 1 carta ao fundo para afetar "+x.name,p[w].in(HAND),true,c->{
                if(c==null){done.run();return;}
                p[w].bottom(c);resolve.run();
            });return;
        }
        resolve.run();
    }
    void targetLegacy(int w,Card src,Card x,Runnable act,Runnable done){
        if(x.controller==p[w]){act.run();return;}
        Runnable resolve=()->{if(x.character())cancel(w,src,act,done);else act.run();};
        if(src.character()&&x.is("013")&&rank(src)>rank(x)){
            choose(w,"Curvem-se · envie outro aliado à Sideline",filter(units(w),y->y!=src),true,y->{
                if(y==null){done.run();return;}
                p[w].move(y,SIDELINE);resolve.run();
            });
        }else resolve.run();
    }
    int magicCost(int w){
        int cost=1;
        while(used.contains("magic:"+w+":"+cost))cost++;
        return cost;
    }
    void cancel(int w,Card src,Runnable act,Runnable done){
        int v=1-w,cost=magicCost(v);
        if((!src.character()&&!src.type.equals("Event"))||find(v,"016")==null||silence[v]||p[v].in(HAND).size()<cost){act.run();return;}
        payMagic(v,src,cost,new ArrayList<>(),act,done);
    }
    void payMagic(int v,Card src,int cost,List<Card> selected,Runnable act,Runnable done){
        choose(v,"Sua Magia Não Funciona · "+src.name+" · "+(selected.size()+1)+" de "+cost,
            filter(p[v].in(HAND),x->!selected.contains(x)),true,x->{
                if(x==null){act.run();return;}
                selected.add(x);
                if(selected.size()<cost){payMagic(v,src,cost,selected,act,done);return;}
                for(Card payment:selected)p[v].move(payment,SIDELINE);
                used.add("magic:"+v+":"+cost);
                note("Efeito anulado · Kūhaku · próximo custo "+(cost+1));done.run();
            });
    }
    void remove(int w,Card x,Zone dest,Runnable done){
        if(!Player.line(x.zone)||x.tet()){done.run();return;}
        if(x.is("019")){
            if(siteRights[w]){siteRelease=true;try{p[x.controller.owner].move(x,dest);}finally{siteRelease=false;}}
            done.run();return;
        }
        int v=x.controller.owner;
        Runnable out=()->{p[v].move(x,dest);done.run();};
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
    void withAuthority(int w,Card src,IntConsumer next){
        if(!site()||!src.type.equals("Event")){next.accept(authority(src));return;}
        List<Card> options=casters(w);
        if(options.isEmpty()){note("Magia · EXEED 16");next.accept(16);return;}
        choose(w,"Conjurador · escolha um personagem para a magia",options,false,c->{
            if(c==null)return;
            note("Magia · EXEED "+rank(c));next.accept(rank(c));
        });
    }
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
        int cost=site()&&x.controller!=p[w]?ExeedLaw.extraCost(r,rank(x)):0;
        if(x.tet()||cost<0){done.run();return;}
        if(cost==1){
            if(p[w].in(HAND).isEmpty()){done.run();return;}
            choose(w,"Autoridade das Raças · pague 1 carta para afetar "+x.name,p[w].in(HAND),true,c->{
                if(c==null){done.run();return;}
                p[w].bottom(c);remove(w,x,SIDELINE,done);
            });
        }else remove(w,x,SIDELINE,done);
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
        if(find(w,id)!=null||p[w].top(HAND)==null){done.run();return;}
        if(pairPool(w,id,DECK).isEmpty()&&filter(p[w].in(HAND),x->x.is(id)).isEmpty()){done.run();return;}
        choose(w,"Laços · coloque uma carta no fundo para buscar "+(c.is("006")?"Chlammy":"Fi"),p[w].in(HAND),true,x->{
            if(x==null){done.run();return;}
            p[w].bottom(x);fetch(w,id,done);
        });
    }
    static class Memory {
        Card fi,ch,sealed; int anchor;
        Memory(Card f,Card c,Card x){fi=f;ch=c;sealed=x;anchor=f==null?1:f.slot;}
    }
    final Memory[] memory=new Memory[2];
    void seal(int w,Card ch,Runnable done){
        if(!ch.is("007")||ch.controller!=p[w]||ch.zone!=FRONT||used.contains(w+":memory")||!adjacent(w,ch,-1,"006")){done.run();return;}
        Card fi=p[w].at(FRONT,ch.slot-1);
        choose(w,"Memória Compartilhada · sele até a saída de ambas",p[w].in(HAND),true,x->{
            if(x!=null&&used.add(w+":memory")){
                memory[w]=new Memory(fi,ch,x);p[w].move(x,MEMORY);note("Memória Compartilhada · carta selada");
            }
            done.run();
        });
    }
    void exitAlliance(Card c,Zone dest){
        int w=c.controller.owner;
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
        if(m.fi==null&&m.ch==null)g.queue.add(w,"Memória Compartilhada",d->{
            memory[w]=null;reveal(m.sealed,"Memória Compartilhada");g.onUnseal.accept(m.sealed);release(w,m.sealed,d);
        });
    }
    List<Integer> spaces(int w,Card c){
        List<Integer> out=new ArrayList<>();
        for(int n=0;n<8;n++){
            Zone z=n<4?FRONT:ENERGY;
            if(c.type.equals("Site")&&z!=ENERGY)continue;
            if(allowed(w,c,z)&&p[w].at(z,n%4)==null)out.add(n);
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
    void release(int w,Card x,Runnable done){
        Player a=p[w];
        if(x.duo()){
            if(doubleReady(w)){doublePlay(w,x,-1);e.enqueuePlay(w,x,null);}else a.move(x,HAND);
        }else if(x.raid()){
            List<Card> bases=filter(units(w),b->!b.raid()&&x.name.equals(b.name)&&allowed(w,x,b.zone));
            choose(w,"Memória · escolha a base de Raid",bases,false,b->{
                if(b!=null&&g.raidFor(w,x,b,false,true))e.enqueuePlay(w,x,b);else a.move(x,HAND);
                done.run();
            });return;
        }else if(x.type.equals("Event")){
            if(eventAvailable(w,x)){a.move(x,SIDELINE);e.enqueuePlay(w,x,null);}
            else a.move(x,HAND);
        }
        else {summon(w,x,spaces(w,x),done);return;}
        done.run();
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
        if(rank(src)>rank(fi)&&p[v].top(HAND)!=null){
            choose(v,"Amor Além das Raças · descarte para impedir a saída de Chlammy",p[v].in(HAND),true,y->{
                if(y==null){apply.run();return;}
                used.add("love:"+v);p[v].move(y,SIDELINE);done.run();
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
        else{x.bonus+=change;if(x.power()==0&&(x.blank()||src.blank()))remove(w,x,SIDELINE,done);else done.run();}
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
        choose(w,"Recuperar da Sideline · "+n,filter(p[w].in(SIDELINE),x->!x.tet()&&!x.is("021")),optional,x->{
            if(x==null){done.run();return;}
            p[w].move(x,HAND);recover(w,n-1,optional,done);
        });
    }
    void put(int w,Card x,Runnable done){
        if(x.is("013")&&!free(w,x)){done.run();return;}
        List<Integer> options=new ArrayList<>();List<String> labels=new ArrayList<>();
        for(Zone z:new Zone[]{FRONT,ENERGY})if(allowed(w,x,z))for(int s=0;s<4;s++){
            Card old=p[w].at(z,s);
            if(old!=null&&(old.tet()||old.is("019")&&site()||p[w].in(z).size()<4))continue;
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
    void freeUnit(int w,int max,int n,boolean wish,boolean queen,Runnable done){
        if(n<=0){done.run();return;}
        List<Card> pool=filter(p[w].cards,x->(x.zone==HAND&&(wish||queen)||x.zone==SIDELINE&&!queen)
            &&!(x.tet()&&x.zone==SIDELINE)&&x.character()&&(x.is("013")?free(w,x):wish||!x.raid())&&x.energy<=max&&(wish||p[w].energy()>=x.energy)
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
            choose(w,"Sora · substitua pela carta da mão",a.in(HAND),true,give->{
                if(give!=null&&take.zone==DECK&&give.zone==HAND){
                    a.bottom(give);
                    a.cards.remove(give);
                    a.cards.add(a.cards.indexOf(take),give);
                    a.fromBottom(take,HAND);
                }
                done.run();
            });
        });
        if(a.top(HAND)==null||last.stream().anyMatch(Card::tet))
            inspect(w,"Fundo de Sora",last,a.top(HAND)==null?done:exchange);
        else exchange.run();
    }
    List<Card> readyCandidates(int w){
        if(g.attacker==null||w==g.turn||silence[w]||!has(w,"Shiro")||p[w].top(HAND)==null)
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
            choose(w,"O Próximo Movimento · envie 1 carta ao fundo",p[w].in(HAND),true,cost->{
                if(cost==null){done.run();return;}
                opt(w,"Ativar "+x.name+" e enviar "+cost.name+" ao fundo?",i->{
                    if(i==0&&cost.zone==HAND&&Player.line(source.zone)&&readyCandidates(w).contains(x)
                            &&source.usedTurn.add("ready")){
                        p[w].bottom(cost);x.rest=false;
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
                                if(y!=null){p[v].move(y,SIDELINE);done.run();}else remove(w,x,SIDELINE,done);
                            });
                        },done);
                    });
                });return;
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
        if(enemy)withAuthority(w,c,r->takeRanked(w,c,filter(pool,x->legalRank(w,r,c,x)),chosen,n,true,r,done));
        else takeRanked(w,c,filter(pool,x->!x.is("019")||siteRights[w]),chosen,n,false,0,done);
    }
    void takeRanked(int w,Card c,List<Card> pool,List<Card> chosen,int n,boolean enemy,int r,Runnable done){
        if(enemy&&site()){
            long paid=chosen.stream().filter(x->ExeedLaw.extraCost(r,rank(x))==1).count();
            if(paid>=p[w].in(HAND).size())pool.removeIf(x->ExeedLaw.extraCost(r,rank(x))==1);
        }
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
        if(c.form!=state&&c.form!=0)g.onOverlay.accept(c,false);
        boolean changed=c.form!=state;
        c.form=state;c.interest=0;c.guard=-1;
        if(changed&&state!=0)g.onOverlay.accept(c,true);
        note("Jibril · "+(state==1?"Independente":state==2?"Desafiada":"Leal"));
    }
    void give(int from,int to,Card c){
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
        if(n==0||pool.isEmpty()){order(w,w,pool,false,done);return;}
        choose(w,"Conhecimento Absoluto · para a mão ("+n+")",filter(pool,x->!x.tet()),false,x->{
            pool.remove(x);p[w].move(x,HAND);knowledge(w,pool,n-1,done);
        });
    }
    void score(int w,Card t,int mission,Runnable done){
        if(tetMission[w]!=mission||t.zone!=FRONT||((w==0?t.pieces0:t.pieces1)&(1<<mission))!=0){done.run();return;}
        tetMission[w]=-1;t.mission=-1;
        int mask=w==0?(t.pieces0|=1<<mission):(t.pieces1|=1<<mission);
        note("Missão "+(char)('A'+mission)+" · J"+(w+1)+" · "+Integer.bitCount(mask)+" peças");
        if(Integer.bitCount(mask)<2){done.run();return;}
        siteRights[w]=true;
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
            String s=i==0?"Maior custo":"Menor custo";
            choose(w,"Aposta · escolha secreta",p[w].in(HAND),false,x->
                choose(v,"Aposta · escolha secreta",p[v].in(HAND),false,y->{
                    int r=Integer.compare(x.energy,y.energy)*(i==0?1:-1);
                    note("Aposta resolvida · "+(r==0?"empate":"vence J"+((r>0?w:v)+1)));
                    if(r!=0){p[r>0?v:w].move(r>0?y:x,SIDELINE);p[r>0?w:v].draw();}
                    done.run();
                }));
        },"Maior","Menor");
    }
    void pact(int w,Card t,Runnable done){
        choose(w,"Pacto · escolha um aliado",front(w),false,x->
            choose(w,"Escolha 1 personagem da Front Line adversária",filter(front(1-w),y->legal(w,t,y)),false,y->{
                if(x!=null&&y!=null){t.usedTurn.add("pact");bonds.add(new Bond(x,y,w));mark();}
                done.run();
            }));
    }
    List<String> actions(int w,Card c){
        List<String> list=new ArrayList<>();
        if(g.phase!=Phase.MAIN||w!=g.turn||g.attacker!=null||!Player.line(c.zone))return list;
        if(c.tet()&&tetMission[w]==2&&!p[w].in(LIFE).isEmpty())list.add("Sacrificar 1 vida para o desafio");
        if(c.controller!=p[w]||c.character()&&silence[w])return list;
        if(!c.elf&&c.zone==FRONT&&c.is("006")&&find(w,"019")!=null&&elf(w)==null)list.add("A Verdadeira Face dos Elfos");
        if(c.is("007")&&adjacent(w,c,-1,"006")&&!used.contains(w+":memory")&&p[w].top(HAND)!=null)list.add("Confiança Inabalável");
        if(c.is("019")&&Player.line(c.zone)&&!c.usedTurn.contains("destino")&&field(w).stream().anyMatch(q->q.blank()&&q.character()&&!q.tet())&&p[w].top(DECK)!=null)list.add("Toda Peça Tem Seu Destino");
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
    void destiny(int w,Card siteCard,Runnable done){
        if(w!=g.turn||g.phase!=Phase.MAIN||!siteCard.is("019")||siteCard.controller!=p[w]||!Player.line(siteCard.zone)||siteCard.usedTurn.contains("destino")){done.run();return;}
        List<Card> reps=filter(field(w),x->x.blank()&&x.character()&&!x.tet());
        choose(w,"Toda Peça · escolha o representante racial",reps,true,rep->{
            if(rep==null){done.run();return;}
            List<Card> deck=p[w].in(DECK);int n=Math.min(deck.size(),ExeedLaw.consultation(rank(rep)));
            List<Card> look=new ArrayList<>(deck.subList(0,n));look.removeIf(Card::tet);
            if(look.isEmpty()){done.run();return;}
            List<Card> other=filter(field(w),x->x.character()&&!x.tet()&&x!=rep);
            boolean hand=filter(p[w].in(HAND),x->!x.tet()).size()>0;
            if(!hand&&other.isEmpty()){done.run();return;}
            opt(w,"Toda Peça · modalidade",mode->{
                if(mode==2){done.run();return;}
                List<Card> offers=mode==0?filter(p[w].in(HAND),x->!x.tet()):other;
                choose(w,"Toda Peça · escolha a carta oferecida",offers,true,offer->{
                    if(offer==null){done.run();return;}
                    choose(w,"Consulta privada · escolha uma das últimas "+n+" cartas",look,true,take->{
                        if(take==null){done.run();return;}
                        siteCard.usedTurn.add("destino");
                        Zone z=offer.zone;int slot=Player.line(z)?p[w].slotOf(offer):-1;
                        p[w].bottom(offer);
                        Runnable handTo=()->{p[w].fromBottom(take,HAND);done.run();};
                        boolean playable=mode==1&&take.character()&&!take.raid()&&!take.is("013")
                            &&p[w].energy()>=take.energy&&allowed(w,take,z);
                        if(!playable){handTo.run();return;}
                        opt(w,"Carta recebida · destino",i->{
                            if(i==0){handTo.run();return;}
                            if(p[w].at(z,slot)!=null){handTo.run();return;}
                            take.requestedSlot=slot;try{p[w].fromBottom(take,z);}finally{take.requestedSlot=-1;}take.rest=true;
                            e.enqueuePlay(w,take,null);done.run();
                        },"Adicionar à mão","Jogar em Rest");
                    });
                });
            },"Troca de mão","Troca de campo","Cancelar");
        });
    }
    void main(int w,Card c,Runnable done){
        List<String> list=actions(w,c);
        if(list.isEmpty()){done.run();return;}
        list.add("Voltar");
        opt(w,c.name+" · fase principal",i->{
            switch(list.get(i)){
                case "A Verdadeira Face dos Elfos":c.elf=true;g.onOverlay.accept(c,true);illusion(w,c,done);return;
                case "Confiança Inabalável":seal(w,c,done);return;
                case "Sacrificar 1 vida para o desafio":
                    direct(w);if(g.winner<0)score(w,c,2,done);else done.run();return;
                case "Toda Peça Tem Seu Destino":destiny(w,c,done);return;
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
                        if(type(x)==j){c.interest++;c.guard=2+(1-w);}
                        reveal(x,"Previsão "+TYPES[j]+(type(x)==j?" ✓":" ✕"));done.run();
                    },TYPES);return;
                case "Heaven’s Strike":
                    opt(w,"Retirar os demais personagens das duas Front Lines?",j->{
                        if(j!=0){done.run();return;}
                        spend(c,"strike");c.strike=true;note("Heaven’s Strike · 500 BP");
                        List<Card> pool=front(w);pool.addAll(front(1-w));pool.remove(c);sweepStrike(w,c,pool,done);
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

