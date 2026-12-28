package com.unionarena.sandbox;

import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Shared, authoritative Exeed rules. Only public flags and the viewer's own oracle leave the room. */
final class ExeedLaw {
    final MatchRules g;
    final BlankRules b;
    final Player[] p;
    final Marker[] marks=new Marker[2];
    final Set<Card> revivable=new LinkedHashSet<>();
    final String[] oracle={"",""};
    static final class Marker{
        final Zone zone; final int slot,race;
        Marker(Zone z,int s,int r){zone=z;slot=s;race=r;}
    }
    Card direct,partner;
    boolean markedRaid,shifting;
    ExeedLaw(MatchRules game){g=game;b=g.blank;p=g.p;}
    static int consultation(int rank){return rank>=13?2:rank>=7?3:rank>=2?4:0;}
    static final String[] names={"","Autoridade Divina","Existência Imaterial","Corrente Primordial",
        "Desafio do Dragão","Muralha Viva","Arquivo Proibido","Trama Arcana","Forja Arcana",
        "Sopro da Vida","Aprendizado Adaptativo","Pacto das Sombras","Renascimento Noturno",
        "Oráculo Lunar","Sentidos Selvagens","Correnteza Encantada","A União dos Fracos"};
    static final String[] text={"","Na Front Line, a primeira jogada normal do turno custa 1 AP a menos, até zero.",
        "Pode bloquear em Active diretamente da Energy Line. Depois, fica em Rest.",
        "Entre ações, pode mudar de linha uma vez por turno, preservando o estado.",
        "Ao atacar, pode enfrentar diretamente um inimigo em Rest na Front Line, sem causar dano à vida.",
        "O primeiro bloqueio do turno mantém este personagem em Active.",
        "Na Front Line, use um Evento não único da Sideline pagando AP, energia e colocando uma carta da mão no fundo. O Evento vai ao fundo após resolver.",
        "Quando outro aliado avançar, pode se reposicionar em uma posição livre da Front Line.",
        "Na Energy Line, reduz em 1 o requisito de personagens de custo 3 ou mais. Não acumula.",
        "O primeiro aliado de custo zero jogado ao lado no seu turno pode entrar em Active.",
        "Copia o primeiro bônus temporário de BP de um aliado adjacente no turno.",
        "Na Front Line, pode substituir o primeiro descarte próprio do turno pelo envio ao fundo.",
        "No turno em que chegar à Sideline, pode voltar em Rest sem AP. Coloque uma carta da mão no fundo e cumpra os requisitos de energia, espaço e Raid.",
        "Na Front Line, consulte em segredo a última carta do seu deck.",
        "Pode bloquear em Rest na coluna oposta uma vez por turno.",
        "Após sobreviver a um bloqueio, pode trocar de lugar com um aliado da Energy Line mantendo os estados.",
        "Uma vez por partida, dois Imanity Active adjacentes de até 2000 BP original podem bloquear juntos por uma carta da mão ao fundo. Somam BP e vencendo continuam Active. Ambos saem se perderem."};
    int rank(Card c){
        if(c==null||!c.character()||c.tet())return 0;
        return c.blank()||b.site()?BlankRules.rank(c):0;
    }
    boolean has(int w,Zone z,int n){
        for(Card x:p[w].cards)if(x.zone==z&&rank(x)==n)return true;
        return false;
    }
    String key(int w,int n){return (n==16||n==20?"match:":"gift:")+w+":"+n;}
    boolean used(int w,int n){return b.used.contains(key(w,n));}
    void use(int w,int n){b.used.add(key(w,n));}
    String describe(Card x){
        int n=rank(x);if(n==0)return "";
        int w=x.controller.owner;
        String when="";
        if(n==16)when=used(w,n)?"Limite da partida utilizado":"Disponível uma vez por partida";
        else if(n!=2&&n!=4&&n!=7&&n!=8&&n!=13)
            when=used(w,n)||x.usedTurn.contains("gift:"+n)?"Já utilizado neste turno":"Uma vez por turno";
        return names[n]+"\n"+text[n]+(when.isEmpty()?"":"\n\n"+when);
    }
    void start(){
        b.used.removeIf(k->k.startsWith("gift:")||k.startsWith("window:"));
        direct=partner=null;revivable.clear();
        int w=g.turn;Marker m=marks[w];
        if(m!=null)g.queue.add(w,"Nenhuma Peça é Esquecida",done->recall(w,m,done));
    }
    int energy(int w,Card c){
        return c.character()&&c.energy>=3&&has(w,ENERGY,8)?c.energy-1:c.energy;
    }
    int cost(int w,Card c){
        return Math.max(0,g.shunsui.cost(w,c)-(!used(w,1)&&has(w,FRONT,1)?1:0));
    }
    void normal(int w){use(w,1);}
    boolean adjacent(Card c,Card x){
        return c!=x&&Player.line(c.zone)&&c.zone==x.zone&&x.slot>=0&&c.slot>=0&&Math.abs(x.slot-c.slot)==1;
    }
    void buff(Card x,int amount){
        x.bonus+=amount;
        if(amount<=0||x.controller==null||!x.character()||!Player.line(x.zone))return;
        for(Card c:x.controller.cards)if(adjacent(c,x)&&rank(c)==10&&c.usedTurn.add("gift:10"))c.bonus+=amount;
    }
    void entry(int w,Card c){
        if(w!=g.turn||c.energy!=0||!c.character()||!Player.line(c.zone)||used(w,9))return;
        for(Card x:p[w].cards)if(adjacent(c,x)&&rank(x)==9){
            use(w,9);if(c.rest)g.queue.add(w,names[9],done->{
                if(!Player.line(c.zone)||c.controller!=p[w]){done.run();return;}
                b.opt(w,"Sopro da Vida · "+c.name+" pode entrar em Active",i->{if(i==0)c.rest=false;done.run();},"Ativar","Manter em Rest");
            });return;
        }
    }
    void discard(int w,Card c,Runnable done){
        if(used(w,11)||!has(w,FRONT,11)){p[w].move(c,SIDELINE);done.run();return;}
        use(w,11);
        b.opt(w,"Pacto das Sombras · para onde enviar a carta?",i->{
            if(i==0)p[w].bottom(c);else p[w].move(c,SIDELINE);done.run();
        },"Fundo do deck","Sideline");
    }
    boolean canShift(int w,Card x){
        Zone to=x.zone==FRONT?ENERGY:FRONT;
        return Player.line(x.zone)&&b.allowed(w,x,to)&&g.shunsui.canPlace(w,x,to)&&p[w].freeSlot(to,null)>=0;
    }
    void window(int w,Runnable done){
        if(g.attacker!=null||g.queue.busy()||g.winner>=0||b.e==null){done.run();return;}
        for(Card c:revivable)if(c.controller==p[w]&&(canRevive(w,c,FRONT)||canRevive(w,c,ENERGY))
            &&c.usedTurn.add("dhampir:"+g.phase)){
            offerRevival(c);done.run();return;
        }
        if(used(w,3)){done.run();return;}
        List<Card> list=b.filter(b.units(w),x->rank(x)==3&&canShift(w,x));
        if(list.isEmpty()||!b.used.add("window:"+w+":"+g.phase)){done.run();return;}
        b.choose(w,"Corrente Primordial · trocar de linha mantendo o estado?",list,true,x->{
            if(x!=null&&canShift(w,x)&&rank(x)==3){
                use(w,3);p[w].move(x,x.zone==FRONT?ENERGY:FRONT);
            }
            done.run();
        });
    }
    void advanced(int w,Card moved){
        if(shifting||b.e==null||!moved.character())return;
        List<Card> elves=b.filter(b.units(w),x->x!=moved&&rank(x)==7&&b.allowed(w,x,FRONT)&&g.shunsui.canPlace(w,x,FRONT));
        if(elves.isEmpty())return;
        g.queue.add(w,names[7],done->{
            if(p[w].freeSlot(FRONT,null)<0){done.run();return;}
            elves.removeIf(x->!Player.line(x.zone)||x.controller!=p[w]||rank(x)!=7);
            b.choose(w,"Trama Arcana · reposicionar na Front Line?",elves,true,x->{
                if(x==null){done.run();return;}
                position(w,FRONT,s->{
                    shifting=true;try{
                        int old=x.slot;Zone from=x.zone;
                        x.requestedSlot=s;p[w].move(x,FRONT);x.slot=s;
                        if(from==FRONT)p[w].moves.moved(w,x,FRONT,FRONT,old,s);
                    }
                    finally{shifting=false;x.requestedSlot=-1;}done.run();
                },done);
            });
        });
    }
    void position(int w,Zone z,java.util.function.IntConsumer next,Runnable stop){
        List<Integer> slots=new ArrayList<>();List<String> labels=new ArrayList<>();
        for(int i=0;i<4;i++)if(p[w].at(z,i)==null){slots.add(i);labels.add("Posição "+(i+1));}
        if(slots.isEmpty()){stop.run();return;}
        b.opt(w,"Escolha a posição livre",i->next.accept(slots.get(i)),labels.toArray(new String[0]));
    }
    List<Card> archive(int w){
        return b.filter(p[w].in(SIDELINE),e->e.type.equals("Event")&&!e.is("021")&&!e.name.contains("Third Possibility")&&!e.has("[Unique]")&&!e.has("【Único】")
            &&p[w].energy()>=e.energy&&p[w].ap()>=g.shunsui.cost(w,e)&&g.shunsui.canPlace(w,e,SIDELINE)&&b.eventAvailable(w,e));
    }
    boolean canCast(int w,Card x){
        return w==g.turn&&g.phase==Phase.MAIN&&g.attacker==null&&x.controller==p[w]&&x.zone==FRONT&&rank(x)==6&&!used(w,6)&&p[w].top(HAND)!=null&&!archive(w).isEmpty();
    }
    void cast(int w,Runnable done){
        b.choose(w,"Arquivo Proibido · escolha um Evento da Sideline",archive(w),true,ev->{
            if(ev==null){done.run();return;}
            int ap=g.shunsui.cost(w,ev);
            b.choose(w,"Pague "+ap+" AP e coloque uma carta no fundo",p[w].in(HAND),true,c->{
                if(c==null||!archive(w).contains(ev)||!p[w].pay(ap)){done.run();return;}
                use(w,6);p[w].bottom(c);p[w].move(ev,REVEAL);g.shunsui.played(w,ev);
                b.e.play(w,ev,false,()->{p[w].bottom(ev);done.run();});
            });
        });
    }
    // Only actual exits from the board qualify. Costs and prevented exits never call this hook.
    void remove(int w,Card c,Zone destination,boolean hostile){
        Marker m=hostile&&Player.line(c.zone)&&c.blank()&&c.character()&&!c.tet()&&!used(w,20)&&b.find(w,"019")!=null?
            new Marker(c.zone,p[w].slotOf(c),BlankRules.base(c)):null;
        p[w].move(c,destination);
        if(m!=null&&!Player.line(c.zone))g.queue.add(w,"Nenhuma Peça é Esquecida",done->{
            if(used(w,20)){done.run();return;}
            b.opt(w,"Marcar "+DeckData.races[m.race]+" na posição "+(m.slot+1)+" para o próximo turno? Uma vez por partida.",i->{
                if(i==0){use(w,20);marks[w]=m;b.note("Posição marcada · "+DeckData.races[m.race]);}done.run();
            },"Marcar","Pular");
        });
    }
    List<Card> bases(int w,Card x){
        return b.filter(b.units(w),a->!a.raid()&&a.name.equals(x.name));
    }
    boolean legal(int w,Card x,Zone z){
        if(!x.character()||x.tet()||x.duo()||DeckData.extra(x)||!b.allowed(w,x,z)||!g.shunsui.canPlace(w,x,z))return false;
        return !x.raid()||!bases(w,x).isEmpty();
    }
    void put(int w,Card x,Zone z,int slot,Card base,boolean free){
        if(base!=null){
            markedRaid=free;x.bottomSource=x.zone==DECK;
            try{
                if(!g.raidAt(w,x,base,z,slot,true,!free))return;
            }finally{markedRaid=false;x.bottomSource=false;}
        }else{
            x.requestedSlot=slot;
            try{if(x.zone==DECK)p[w].fromBottom(x,z);else p[w].move(x,z);}
            finally{x.requestedSlot=-1;}
            x.rest=true;
        }
        b.e.enqueuePlay(w,x,base);
    }
    void recall(int w,Marker m,Runnable done){
        Runnable finish=()->{marks[w]=null;done.run();};
        if(p[w].at(m.zone,m.slot)!=null){finish.run();return;}
        List<Card> deck=p[w].in(DECK);
        List<Card> pool=b.filter(deck.subList(0,Math.min(3,deck.size())),x->BlankRules.base(x)==m.race&&legal(w,x,m.zone));
        b.choose(w,"Nenhuma Peça é Esquecida · invoque "+DeckData.races[m.race]+" sem custo",pool,true,x->{
            if(x==null){finish.run();return;}
            if(x.raid())b.choose(w,"Escolha a base do Raid em Active",bases(w,x),false,base->{
                if(base!=null)put(w,x,m.zone,m.slot,base,true);finish.run();
            });
            else{put(w,x,m.zone,m.slot,null,true);finish.run();}
        });
    }
    boolean canRevive(int w,Card x,Zone z){
        return x.zone==SIDELINE&&x.controller==p[w]&&revivable.contains(x)&&!used(w,12)&&(x.blank()||b.site())&&p[w].energy()>=energy(w,x)
            &&p[w].top(HAND)!=null&&p[w].freeSlot(z,null)>=0&&legal(w,x,z);
    }
    void sidelined(Card c){
        if(b.e==null||c.zone!=SIDELINE||!revivable.add(c))return;
        offerRevival(c);
    }
    void offerRevival(Card c){
        int w=c.controller.owner;
        g.queue.add(w,names[12],done->{
            List<Zone> zones=new ArrayList<>();List<String> options=new ArrayList<>();
            for(Zone z:new Zone[]{FRONT,ENERGY})if(canRevive(w,c,z)){zones.add(z);options.add(z==FRONT?"Front Line":"Energy Line");}
            if(zones.isEmpty()){done.run();return;}
            c.usedTurn.add("dhampir:"+g.phase);
            options.add("Pular");
            b.opt(w,"Renascimento Noturno · trazer "+c.name+" em Rest?",i->{
                if(i>=zones.size()){done.run();return;}
                Zone z=zones.get(i);
                b.choose(w,"Coloque uma carta da mão no fundo para reviver",p[w].in(HAND),true,pay->{
                    if(pay==null||!canRevive(w,c,z)){done.run();return;}
                    java.util.function.Consumer<Card> resolve=base->{
                        if(!c.raid()||base!=null){p[w].bottom(pay);use(w,12);put(w,c,z,p[w].freeSlot(z,null),base,false);}
                        done.run();
                    };
                    if(c.raid())b.choose(w,"Base do Raid",bases(w,c),false,resolve);else resolve.accept(null);
                });
            },options.toArray(new String[0]));
        });
    }
    boolean block(Card x){
        if(!x.character()||x.tet())return false;
        if(x.zone==ENERGY)return !x.rest&&rank(x)==2;
        return x.zone==FRONT&&(!x.rest||g.attacker!=null&&rank(x)==14&&!used(x.controller.owner,14)&&x.slot+g.attacker.slot==3);
    }
    void challenge(int w,Card c,Runnable normal,java.util.function.Consumer<Card> duel){
        if(rank(c)!=4){normal.run();return;}
        b.choose(w,"Desafio do Dragão · enfrentar um personagem em Rest sem atingir a vida?",b.filter(b.front(1-w),x->x.rest),true,x->{
            if(x==null)normal.run();else{direct=x;duel.accept(x);}
        });
    }
    boolean small(Card x){return x!=null&&!x.rest&&x.zone==FRONT&&x.bp<=2000&&rank(x)==16;}
    void together(int w,Card first,Runnable done){
        if(direct!=null||!small(first)||used(w,16)||p[w].top(HAND)==null){done.run();return;}
        List<Card> friends=b.filter(g.blockers(),x->small(x)&&adjacent(first,x));
        b.choose(w,"A União dos Fracos · somar os BPs de dois Imanity?",friends,true,other->{
            if(other==null){done.run();return;}
            b.choose(w,"Envie uma carta ao fundo para bloquear em dupla",p[w].in(HAND),true,c->{
                if(c!=null){use(w,16);p[w].bottom(c);partner=other;}done.run();
            });
        });
    }
    void survive(int w,Card x){
        if(rank(x)!=15||used(w,15)||x.zone!=FRONT||direct!=null)return;
        g.queue.add(w,names[15],done->{
            if(x.zone!=FRONT||x.controller!=p[w]||rank(x)!=15||used(w,15)||!b.allowed(w,x,ENERGY)){done.run();return;}
            b.choose(w,"Correnteza Encantada · trocar com um aliado sem mudar os estados?",
                b.filter(p[w].in(ENERGY),a->a.character()&&b.allowed(w,a,FRONT)&&g.shunsui.canPlace(w,a,FRONT)),true,a->{
                    if(a!=null){
                        int f=x.slot,e=a.slot;use(w,15);
                        x.zone=ENERGY;x.slot=e;a.zone=FRONT;a.slot=f;
                        p[w].moves.moved(w,x,FRONT,ENERGY,f,e);p[w].moves.moved(w,a,ENERGY,FRONT,e,f);
                    }done.run();
                });
        });
    }
}
