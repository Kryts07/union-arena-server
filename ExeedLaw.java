package com.unionarena.sandbox;

import java.io.*;
import java.util.*;
import java.util.function.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Estado por assento. O mundo converte os próprios AP, sem criar um segundo saldo. */
final class ExeedLaw {
    final MatchRules g;
    final BlankRules b;
    final Player[] p;
    final State[] sides={new State(),new State()};
    final Marker[] marks=new Marker[2];
    boolean markedRaid;
    static final class State {
        boolean world,retired,arrival,normal,raid,acquired,created,spent,dwarf,fairy,elf;
        int territory,born,activated,token,reduced;
        void reset(){
            normal=raid=acquired=created=spent=dwarf=fairy=elf=false;
            token=0;
        }
        void write(DataOutputStream out)throws IOException{
            for(boolean x:new boolean[]{world,retired,arrival,normal,raid,acquired,created,spent,dwarf,fairy,elf})out.writeBoolean(x);
            for(int i:new int[]{territory,born,activated,token,reduced})out.writeInt(i);
        }
        void read(DataInputStream in)throws IOException{
            world=in.readBoolean();retired=in.readBoolean();arrival=in.readBoolean();normal=in.readBoolean();raid=in.readBoolean();
            acquired=in.readBoolean();created=in.readBoolean();spent=in.readBoolean();dwarf=in.readBoolean();fairy=in.readBoolean();elf=in.readBoolean();
            territory=in.readInt();born=in.readInt();activated=in.readInt();token=in.readInt();reduced=in.readInt();
        }
    }
    static final class Marker {
        final Zone zone; final int slot,race,until; boolean reactive;
        Marker(Zone z,int s,int r,int u,boolean a){zone=z;slot=s;race=r;until=u;reactive=a;}
    }
    ExeedLaw(MatchRules game){g=game;b=g.blank;p=g.p;}
    static final String WORLD="Meu Mundo, Minhas Regras", FOUR="Obter 4º Movimento", LAND="Criar território", RECALL="A Peça do Destino";
    static final String[] names={"","Autoridade Divina","Dimensão Alternativa","Fluxo Elemental","Investida Primordial",
        "Fortaleza Colossal","Memórias da Grande Guerra","Expansão Élfica","Engenharia do Reino","Florescimento","Reprogramação",
        "Barganha Sombria","Renascimento","Visão Lunar","Último Instinto","Canto da Reconstrução","Reconstrução do Reino"};
    static final String giant="Após sobreviver a um bloqueio, o Gigant pode voltar a Active.";
    static final String demon="Quando um efeito seu enviar uma carta da mão ao fundo, você pode enviá-la ao topo. Os demais custos e o embaralhamento continuam válidos.";
    static final String wolf="Sem defensor Active legal, um Werebeast em Rest na Front Line pode bloquear se o ataque permitir.";
    static final String[] full={"","Indisponível.",
        "Considere +1 Domínio apenas para uma jogada, até 6.",
        "Na Principal, mude o 4º Movimento disponível para outra raça nativa presente.",
        "Um personagem não Raid de até 3 energias jogado com o 4º Movimento pode entrar Active.",giant,
        "Na Principal com um Flügel, jogue da sua Sideline um personagem nativo de até 4 energias (uma vez por cópia, em Rest ou Raid válido em Active) ou um Evento de até 2 (uma vez por modelo). Pague Movimentos e cumpra o Domínio. Tet, EX e The Third Possibility ficam de fora.",
        "Ao estabelecer uma nova raça por entrada ou mudança, crie território dela sem enviar carta ao fundo. Compartilha o limite do Site.",
        "Ao converter um território, mantenha seu +1 Domínio até o fim do turno. Não acumula com outro território.",
        "Quando um nativo de energia zero entrar na Energy Line, ganhe +1 Domínio até o fim do turno, até 6.",
        "Na Principal, pague um Evento de 1 AP com o 4º Movimento. Cumpra o Domínio e os outros requisitos.",demon,
        "Recupere o próprio Dhampir não Raid derrotado em batalha assim que chegar à Sideline.",
        "Na Principal, olhe em segredo até 3 cartas do topo e reorganize-as no topo.",wolf,
        "Após uma Siren sobreviver ao bloqueio, coloque um personagem não Raid de até 2 energias da Sideline no topo.",
        "Na Principal, com a Front Line vazia, jogue nela um Imanity não Raid de até 2 energias da Sideline em Rest pagando normalmente."};
    static final String[] reduced={"","Indisponível.",
        "Reduza o requisito de energia de uma jogada em 1, até zero.",
        "Na Principal, troque dois aliados da mesma linha preservando estado e pilhas.",
        "Um personagem não Raid de até 2 energias jogado pagando normalmente pode entrar Active.",giant,
        "Na Principal, jogue um Evento de até 1 energia da Sideline pagando normalmente. Exceto The Third Possibility.",
        "Ao estabelecer uma nova raça, reduza em 1 a energia do próximo personagem jogado neste turno.",
        "Após perder um gerador da Energy Line, conserve 1 energia até o fim do turno.",
        "Um personagem de energia zero invocado na Energy Line gera +1 energia até o fim deste turno enquanto permanecer ali.",
        "Reduza em 1 a energia de um Evento, mantendo o custo de AP.",demon,
        "Recupere um personagem não Raid de até 2 energias derrotado em batalha ao chegar à Sideline.",
        "Na Principal, olhe em segredo até 2 cartas do topo e reorganize-as no topo.",wolf,
        "Após uma Siren sobreviver ao bloqueio, coloque um personagem não Raid de até 1 energia da Sideline no topo.",
        "Na Principal, com a Front Line vazia, jogue nela um Imanity não Raid de energia zero da Sideline em Rest pagando normalmente."};
    boolean nativeUnit(Card c){return c!=null&&c.blank()&&c.character()&&!c.tet()&&!DeckData.extra(c);}
    boolean handCost(int w,Card x){return x.zone==HAND&&x.controller==p[w]&&!x.tet()&&!b.materialized(w,x);}
    boolean tribute(int w,Card x){return handCost(w,x)&&nativeUnit(x);}
    boolean main(int w){return w==g.turn&&g.phase==Phase.MAIN&&g.attacker==null&&g.winner<0;}
    boolean world(int w){return sides[w].world&&b.find(w,"015")!=null;}
    boolean site(int w){return b.find(w,"019")!=null;}
    boolean tied(Card x,Card y){return (b.find(0,"015")!=null||b.find(1,"015")!=null)&&rank(x)>0&&rank(y)>0;}
    int rank(Card x){return x!=null&&(x.blank()||b.site())?BlankRules.rank(x):0;}
    Set<Integer> races(int w,Card omit,boolean natives){
        Set<Integer> set=new TreeSet<>();
        for(Card x:b.units(w))if(x!=omit&&(!natives||nativeUnit(x))&&rank(x)>1)set.add(rank(x));
        return set;
    }
    int domain(int w){
        State s=sides[w];int count=0,mask=0;
        for(Card c:p[w].cards)if(Player.line(c.zone)&&nativeUnit(c)){count++;mask|=1<<BlankRules.rank(c);}
        return Math.min(6,Math.max(2,count+Math.max(0,Integer.bitCount(mask)-1))+
            (s.territory>0||s.dwarf?1:0)+(s.fairy?1:0));
    }
    void start(){
        for(int w=0;w<2;w++){
            sides[w].reset();
            // Public turn annotations ride the existing replicated rule ledger.
            for(int n=2;n<=16;n++)b.used.remove("giftTurn:"+w+":"+n);
            if(marks[w]!=null){marks[w].reactive=false;if(marks[w].until<p[w].turns)marks[w]=null;}
        }
    }
    void leave(int w,Card c){
        if(c.is("019"))sides[w].territory=0;
        if(!c.tet())return;
        State s=sides[w];s.retired=true;s.world=false;s.token=s.territory=0;s.fairy=s.dwarf=false;
        b.note("Tet deixou a partida. Seus AP restantes foram conservados.");
    }
    boolean canActivate(int w){return main(w)&&!sides[w].world&&!sides[w].retired&&b.find(w,"015")!=null;}
    void activate(int w){
        if(!canActivate(w))return;
        State s=sides[w];s.world=true;s.activated=p[w].turns;s.elf=s.dwarf=false;
        b.note(WORLD+" · "+summary(w));
    }
    boolean live(int w,int n){
        State s=sides[w];return n>=2&&n<=16&&!s.spent&&(world(w)||world(1-w)&&(s.reduced&(1<<n))==0);
    }
    boolean eligible(int w,Card x,int n){return x.controller==p[w]&&Player.line(x.zone)&&rank(x)==n&&(!world(w)||nativeUnit(x));}
    boolean can(int w,int n){
        if(!live(w,n))return false;
        for(Card x:p[w].cards)if(eligible(w,x,n))return true;
        return false;
    }
    void use(int w,int n){
        State s=sides[w];s.spent=true;if(!world(w))s.reduced|=1<<n;
        b.used.add("giftTurn:"+w+":"+n);
        b.note("J"+(w+1)+" · "+giftName(w,n));
    }
    boolean bookFull(int w){
        return world(w)||!world(1-w)&&(b.find(w,"015")!=null||b.find(1-w,"015")==null);
    }
    String giftStatus(int w,int race,boolean book){
        if(race<2)return "Reservado aos Old Deus";
        State s=sides[w];
        boolean once=(s.reduced&(1<<race))!=0;
        if(!book&&once)return s.spent&&b.used.contains("giftTurn:"+w+":"+race)?"Usada agora · 1/1":"Usada na partida";
        if(!world(0)&&!world(1))return "Adormecida";
        if(world(w)!=book)return book?"Usa a reduzida":"Usa a completa";
        if(s.spent)return b.used.contains("giftTurn:"+w+":"+race)?"Usada neste turno":"Limite do turno";
        return can(w,race)?"Raça em campo":"Sem representante";
    }
    String describe(Card c){
        int n=rank(c);if(n<2||c.controller==null)return "";
        int w=c.controller.owner;boolean own=bookFull(w);
        String reason=giftStatus(w,n,own);
        if(live(w,n)){
            if(!eligible(w,c,n))reason="Exige um personagem elegível em campo.";
            else if(n==3||n==6||n==13||n==16){
                if(w!=g.turn)reason="Aguarde o seu turno.";
                else if(!main(w))reason="Aguarde sua Fase Principal.";
                else if(canCast(w,c))reason="Condições da dádiva atendidas.";
                else if(n==6)reason="Sem carta apta na Sideline. Confira o custo, a vaga e os usos anteriores.";
                else if(n==16)reason="Exige Front Line vazia e Imanity válido na Sideline.";
                else if(n==13)reason="Deck vazio.";
                else reason=own?"Exige o 4º Movimento e outra raça nativa.":"Exige dois aliados na mesma linha.";
            }else reason="Ativa na situação descrita acima.";
        }else if(!world(0)&&!world(1))reason="Adormecida até a ativação do mundo de Tet.";
        String expiry=c.rank>0&&c.expires>=0?"\nDecreto · até o início do próximo turno de J"+(c.expires+1)+". Exeed original "+BlankRules.base(c)+".":"";
        return (n==6&&!own?"Arquivo de Disboard":names[n])+(own?" · completa":" · reduzida")+"\n"+(own?full:reduced)[n]+"\nUma dádiva por turno."+(own?"":" Uma por raça na partida.")+" "+reason+expiry;
    }
    String summary(int w){
        State s=sides[w];
        if(!world(w))return "Energia "+p[w].energy()+" · "+p[w].ap()+" AP"+(s.retired?" · Tet aposentado":"");
        String fourth=b.noAp[w]?"Movimentos bloqueados":s.token>0?"◆ "+DeckData.races[s.token]:s.acquired?"4º usado":
            s.activated==p[w].turns?"4º a partir do próximo turno":fourth(w)?"4º disponível":"4º exige 3 raças ou território anterior";
        return "Domínio "+domain(w)+"/6 · Movimentos "+p[w].ap()+"/3 · "+fourth+
            (s.territory>0?" · Território "+DeckData.races[s.territory]:"");
    }
    boolean land(int w){return world(w)&&site(w)&&!sides[w].created&&sides[w].territory==0;}
    void create(int w,int race){
        if(!land(w)||race<2||race>16)return;
        State s=sides[w];s.territory=race;s.born=p[w].turns;s.created=true;
        b.note("Território · "+DeckData.races[race]);
    }
    void territory(int w,Runnable done){
        b.choose(w,LAND+" · envie um nativo ao fundo",b.filter(p[w].in(HAND),c->tribute(w,c)),true,x->{
            if(x==null||!land(w)||!main(w)||x.zone!=HAND){done.run();return;}
            bottom(w,x,top->{if(top)p[w].move(x,DECK);else p[w].bottom(x);create(w,BlankRules.base(x));done.run();});
        });
    }
    boolean convertible(int w){return sides[w].territory!=0&&sides[w].born<p[w].turns&&site(w);}
    boolean fourth(int w){
        return world(w)&&main(w)&&!b.noAp[w]&&p[w].turns>sides[w].activated&&!sides[w].acquired&&
            (convertible(w)||races(w,null,true).size()>=3);
    }
    void acquire(int w,int race,boolean convert,boolean keep){
        if(!fourth(w))return;
        State s=sides[w];Set<Integer> set=races(w,null,true);
        if(convert?(!convertible(w)||s.territory!=race||keep&&!can(w,8)):set.size()<3||!set.contains(race)||keep)return;
        if(convert){s.territory=0;if(keep){use(w,8);s.dwarf=true;}}
        s.acquired=true;s.token=race;b.note("4º Movimento · "+DeckData.races[race]);
    }
    void pickFourth(int w,Runnable done){
        List<Integer> races=new ArrayList<>(races(w,null,true));if(races.size()<3)races.clear();
        List<String> options=new ArrayList<>();
        for(int n:races)options.add("Diversidade · "+DeckData.races[n]);
        if(convertible(w))options.add("Consumir território · "+DeckData.races[sides[w].territory]);
        options.add("Cancelar");
        b.opt(w,FOUR,i->{
            if(i==options.size()-1){done.run();return;}
            boolean convert=i>=races.size();int race=convert?sides[w].territory:races.get(i);
            if(convert&&can(w,8))b.opt(w,names[8]+" · conservar +1 Domínio até o fim do turno?",k->{acquire(w,race,true,k==0);done.run();},"Conservar","Converter normalmente");
            else{acquire(w,race,convert,false);done.run();}
        },options.toArray(new String[0]));
    }
    void arrival(int w,Card siteCard,Runnable done){
        State s=sides[w];Player a=p[w];
        if(!siteCard.is("019")||siteCard.controller!=p[w]||s.arrival||s.retired||b.find(w,"015")!=null||siteCard.zone!=ENERGY){done.run();return;}
        List<Card> options=b.filter(a.cards,x->x.tet()&&(x.zone==DECK||x.zone==HAND||x.zone==LIFE&&a.top(DECK)!=null));
        if(options.isEmpty()){b.note("Disboard · não há uma chegada legal para Tet");done.run();return;}
        Card t=options.get(0);
        Consumer<Card> call=offer->{
            if(s.retired||s.arrival||!site(w)||b.find(w,"015")!=null||a.freeSlot(ENERGY,null)<0&&offer==null||offer!=null&&(!nativeUnit(offer)||offer.zone!=ENERGY||offer.controller!=a)){done.run();return;}
            Zone from=t.zone;
            Card life=null;
            if(from==LIFE){
                List<Card> deck=a.in(DECK);if(deck.isEmpty()){done.run();return;}
                life=deck.get(g.random.nextInt(deck.size()));
            }
            int slot=offer==null?a.freeSlot(ENERGY,null):a.slotOf(offer);
            if(offer!=null)a.bottom(offer);
            s.arrival=true;enterTet(w,t,slot);
            if(life!=null)a.restoreLife(life,t.lifeOriginSlot);
            if(from==DECK)b.shuffle(w);
            b.note("A Chegada do Único Deus · Tet entrou na Energy Line");done.run();
        };
        if(a.freeSlot(ENERGY,null)>=0){call.accept(null);return;}
        List<Card> free=b.filter(a.in(ENERGY),this::nativeUnit);
        if(free.isEmpty()){b.note("Disboard · Energy Line cheia sem nativo disponível");done.run();return;}
        b.choose(w,"Liberar espaço para Tet · envie um nativo da Energy Line ao fundo",free,true,call);
    }
    private Card entering,leaving;
    boolean permits(Card c,Zone z){return z==ENERGY?entering==c:leaving==c&&z==REMOVAL;}
    void enterTet(int w,Card c,int slot){
        if(!c.tet()||!p[w].cards.contains(c)||sides[w].retired||b.find(w,"015")!=null||slot<0||slot>3||p[w].at(ENERGY,slot)!=null)throw new IllegalStateException("Entrada inválida de Tet");
        entering=c;c.requestedSlot=slot;
        try{p[w].move(c,ENERGY);c.rest=true;}finally{entering=null;c.requestedSlot=-1;}
    }
    void retire(int w,Card c){
        leaving=c;try{p[w].move(c,REMOVAL);}finally{leaving=null;}
    }

    // Orçamentos imutáveis. Nenhum limite é marcado enquanto o jogador escolhe.
    static final class Payment {
        final int ap,gift;final boolean token;
        Payment(int a,int n,boolean t){ap=a;gift=n;token=t;}
        String label(){return (gift>0?names[gift]+" · ":"")+(token?"◆ 4º Movimento"+(ap>0?" + ":""):"")+(token&&ap==0?"":ap+" AP");}
    }
    boolean discounted(int w,Card c){
        if(!nativeUnit(c)||world(w)||!site(w)||c.zone!=HAND)return false;
        State s=sides[w];int n=races(w,null,true).size();
        return (c.raid()||c.duo()&&b.doubleReady(w))?!s.raid&&n>=2:!s.normal&&n>0&&(c.energy==1||c.energy==2);
    }
    int energy(int w,Card c){
        if(c.id.equals("official_bleach_083")&&b.field(w).isEmpty())return 0;
        return Math.max(0,c.energy-(discounted(w,c)?1:0)-(c.character()&&sides[w].elf&&!world(w)?1:0));
    }
    int cost(int w,Card c){return g.shunsui.cost(w,c);}
    List<Payment> quotes(int w,Card c){
        List<Payment> list=new ArrayList<>();int need=energy(w,c),available=p[w].energy(),ap=cost(w,c);
        if(b.free(w,c)){list.add(new Payment(0,0,false));return list;}
        boolean event="Event".equals(c.type),piece=world(w)&&sides[w].token!=0&&!b.noAp[w]&&ap>0;
        boolean racial=piece&&nativeUnit(c)&&sides[w].token==BlankRules.base(c);
        if(need<=available){
            if(p[w].ap()>=ap)list.add(new Payment(ap,0,false));
            if(racial&&p[w].ap()>=ap-1)list.add(new Payment(ap-1,0,true));
            if(piece&&event&&ap==1&&c.cost==1&&can(w,10))list.add(new Payment(0,10,true));
        }else if(need==available+1&&(!world(w)||available<6)){
            if(can(w,2)){
                if(p[w].ap()>=ap)list.add(new Payment(ap,2,false));
                if(racial&&p[w].ap()>=ap-1)list.add(new Payment(ap-1,2,true));
            }
            if(!world(w)&&event&&p[w].ap()>=ap&&can(w,10))list.add(new Payment(ap,10,false));
        }
        return list;
    }
    boolean affordable(int w,Card c){return !quotes(w,c).isEmpty();}
    void confirm(int w,Card c,boolean retirement,Consumer<Payment> next){
        List<Payment> list=quotes(w,c);if(list.isEmpty())return;
        Payment first=list.get(0);
        if(!retirement&&list.size()==1&&first.gift==0&&!first.token){next.accept(first);return;}
        List<String> labels=new ArrayList<>();for(Payment x:list)labels.add(world(w)?x.label().replace(" AP"," Mov."):x.label());labels.add("Cancelar");
        b.opt(w,retirement?"Substituir Tet definitivamente? Ele não poderá voltar.":"Confirmar pagamento · "+c.name,i->{
            if(i<list.size()&&g.turn==w&&g.phase==Phase.MAIN&&c.zone==HAND&&p[w].cards.contains(c)){
                Payment chosen=list.get(i);
                if(quotes(w,c).stream().anyMatch(q->q.ap==chosen.ap&&q.gift==chosen.gift&&q.token==chosen.token))next.accept(chosen);
            }
        },labels.toArray(new String[0]));
    }
    int lastRace(int w){
        for(int i=2;i<=16;i++)if(b.used.contains("piece:"+w+":"+i))return i;
        return 0;
    }
    void spendRacial(int w){
        State s=sides[w];int last=lastRace(w);
        if(last>0)b.used.remove("piece:"+w+":"+last);
        if(s.token>0)b.used.add("piece:"+w+":"+s.token);
        s.token=0;
    }
    void commit(int w,Card c,Payment q){
        if(b.free(w,c))return;
        State s=sides[w];
        if(nativeUnit(c)&&c.zone==HAND){if(c.raid()||c.duo()&&b.doubleReady(w))s.raid=true;else if(c.energy==1||c.energy==2)s.normal=true;}
        if(c.character())s.elf=false;
        if(q.token)spendRacial(w);
        if(q.gift!=0)use(w,q.gift);
        if(c.character()&&!c.raid()&&!c.tet()&&c.energy<=(world(w)?3:2)&&(world(w)?q.token:q.ap>0))
            c.usedTurn.add("dragonia:paid");
    }
    void buff(Card x,int amount){if(!x.tet())x.bonus+=amount;}
    void discard(int w,Card c,Runnable done){p[w].move(c,SIDELINE);done.run();}
    void bottom(int w,Card c,Consumer<Boolean> choose){
        if(!handCost(w,c)||!can(w,11)){choose.accept(false);return;}
        b.opt(w,names[11]+" · colocar no topo em vez do fundo?",i->{
            boolean top=i==0&&c.zone==HAND&&can(w,11);if(top)use(w,11);choose.accept(top);
        },"Topo","Fundo");
    }
    void offer(int w,int n,BooleanSupplier legal,Runnable action){
        if(b.e==null||!can(w,n)||!legal.getAsBoolean())return;
        g.queue.add(w,names[n],done->{
            if(!can(w,n)||!legal.getAsBoolean()){done.run();return;}
            b.opt(w,names[n]+" · "+(world(w)?full:reduced)[n],i->{
                if(i==0&&can(w,n)&&legal.getAsBoolean()){use(w,n);action.run();}
                done.run();
            },"Ativar","Pular");
        });
    }
    void entry(int w,Card c){
        if(!Player.line(c.zone)||!c.character()||c.tet())return;
        if(c.usedTurn.remove("dragonia:paid"))
            offer(w,4,()->c.controller==p[w]&&Player.line(c.zone)&&c.rest,()->c.ready(false));
        if(c.energy==0&&(!world(w)||nativeUnit(c)))offer(w,9,()->c.controller==p[w]&&c.zone==ENERGY&&(!world(w)||domain(w)<6),()->{
            if(world(w))sides[w].fairy=true;else c.usedTurn.add("fairy:energy");
        });
        established(w,c,c.previousRace);
        c.previousRace=0;
    }
    void established(int w,Card c,int prior){
        int n=rank(c);
        if(n<2||n==prior||world(w)&&!nativeUnit(c)||races(w,c,world(w)).contains(n))return;
        offer(w,7,()->Player.line(c.zone)&&c.controller==p[w]&&rank(c)==n&&(world(w)?land(w):w==g.turn),
            ()->{if(world(w))create(w,n);else sides[w].elf=true;});
    }
    void lostGenerator(int w){
        // O gerador perdido pode ter sido o próprio Dwarf.
        if(b.e==null)return;
        g.queue.add(w,names[8],done->{
            if(!live(w,8)||world(w)){done.run();return;}
            b.opt(w,names[8]+" · "+reduced[8],i->{
                if(i==0&&live(w,8)&&!world(w)){use(w,8);sides[w].dwarf=true;}
                done.run();
            },"Conservar","Pular");
        });
    }
    boolean block(Card x){
        return x.zone==FRONT&&x.character()&&!x.tet()&&(!x.rest||g.attacker!=null&&rank(x)==14&&can(x.controller.owner,14));
    }
    void survive(int w,Card x){
        int n=rank(x);if(!eligible(w,x,n))return;
        if(n==5)offer(w,5,()->x.rest&&x.zone==FRONT&&rank(x)==5,()->x.ready(false));
        if(n==15&&b.e!=null&&can(w,15))g.queue.add(w,names[15],done->{
            if(!can(w,15)||x.zone!=FRONT||rank(x)!=15){done.run();return;}
            b.choose(w,names[15]+" · colocar no topo",b.filter(p[w].in(SIDELINE),c->ordinary(c)&&c.energy<=(world(w)?2:1)),true,c->{
                if(c!=null&&c.zone==SIDELINE){use(w,15);p[w].move(c,DECK);}done.run();
            });
        });
    }
    boolean ordinary(Card c){return c.character()&&!c.raid()&&!c.duo()&&!c.realRaid()&&!c.tet()&&!DeckData.extra(c);}
    void fallen(int w,Card c){
        boolean full=world(w);
        boolean eligible=ordinary(c)&&can(w,12)&&(full?nativeUnit(c)&&rank(c)==12:c.energy<=2);
        remove(w,c,SIDELINE,true);
        if(!eligible||b.e==null||c.zone!=SIDELINE||c.controller!=p[w])return;
        g.queue.add(w,names[12],done->{
            if(!live(w,12)||c.zone!=SIDELINE||c.controller!=p[w]){done.run();return;}
            b.opt(w,names[12]+" · recuperar "+c.name+" da Sideline?",i->{
                if(i==0&&live(w,12)&&c.zone==SIDELINE){use(w,12);p[w].move(c,HAND);}done.run();
            },"Recuperar","Pular");
        });
    }
    String giftName(int w,int n){return n==6&&!world(w)?"Arquivo de Disboard":names[n];}
    // Server cards keep their physical uid even underneath a Raid. Offline cards have object identity.
    private final Set<Card> recalled=Collections.newSetFromMap(new IdentityHashMap<>());
    String memoryKey(int w,Card x){return x.character()?"war:"+w+":"+x.uid:"archive:"+w+":"+x.code();}
    boolean recalled(int w,Card x){return x.character()&&x.uid<0?recalled.contains(x):b.used.contains(memoryKey(w,x));}
    static final String FIELD_MEMORY="Memórias · Personagem", SPELL_MEMORY="Memórias · Evento";
    static final class ReturnPlay {
        final Zone zone;final int slot;final Card base;
        ReturnPlay(Zone z,int s,Card c){zone=z;slot=s;base=c;}
        String label(){return (zone==FRONT?"Front ":"Energy ")+(slot+1)+(base==null?" · Rest":" · Raid em "+base.name+" ("+(base.zone==FRONT?"FL":"EL")+(base.slot+1)+")");}
    }
    List<ReturnPlay> destinations(int w,Card x){
        List<ReturnPlay> out=new ArrayList<>();
        if(!world(w)||!nativeUnit(x)||x.energy>4||x.duo()||x.realRaid())return out;
        List<Card> from=x.raid()?bases(w,x):Collections.singletonList(null);
        for(Zone z:new Zone[]{FRONT,ENERGY}){
            if(!b.allowed(w,x,z)||!g.shunsui.canPlace(w,x,z))continue;
            for(Card base:from){
                if(base!=null&&base.zone==z){out.add(new ReturnPlay(z,p[w].slotOf(base),base));continue;}
                if(base!=null&&base.zone==FRONT)continue;
                for(int k=0;k<4;k++)if(p[w].at(z,k)==null)out.add(new ReturnPlay(z,k,base));
            }
        }
        return out;
    }
    List<Payment> warCost(int w,Card x){
        List<Payment> out=quotes(w,x);
        out.removeIf(q->q.gift!=0||q.ap+(q.token?1:0)!=x.cost);
        return out;
    }
    String unavailable(int w,Card x){
        if(!world(w)||x.controller!=p[w]||x.zone!=SIDELINE||!p[w].cards.contains(x)||DeckData.extra(x)||x.tet()||x.is("021"))return "Carta excluída";
        if(recalled(w,x))return x.character()?"Cópia já utilizada":"Modelo já utilizado";
        if(x.character()){
            if(!nativeUnit(x)||x.energy>4||x.duo())return "Exige nativo de até 4";
            if(destinations(w,x).isEmpty())return x.raid()?"Sem base ou posição de Raid":"Sem vaga válida";
        }else if(!"Event".equals(x.type)||x.energy>2||!g.shunsui.canPlace(w,x,SIDELINE)||!b.eventAvailable(w,x))return "Evento indisponível";
        if(x.energy>p[w].energy())return "Domínio insuficiente";
        return warCost(w,x).isEmpty()?"Sem Movimentos compatíveis":"";
    }
    List<Card> warPool(int w,boolean units){
        return b.filter(p[w].in(SIDELINE),x->x.character()==units&&unavailable(w,x).isEmpty());
    }
    double warValue(int w,Card x){
        int peak=0;
        for(Card foe:b.front(1-w))peak=Math.max(peak,foe.visibleBP());
        double value=x.character()?2+x.bp/950.0+(x.raid()?2:0)+(x.bp>=peak?1:0)+(b.front(w).size()<2?1:0)
            :x.is("017")&&peak>=3500?8:3;
        return value-x.cost*.7;
    }
    void memories(int w,Card src,Runnable done){
        List<Card> people=warPool(w,true),events=warPool(w,false);
        List<String> modes=new ArrayList<>();
        if(!people.isEmpty())modes.add("A · Personagem nativo até 4");
        if(!events.isEmpty())modes.add("B · Evento até 2");
        if(modes.isEmpty()){done.run();return;}
        modes.add("Cancelar");
        Consumer<Integer> mode=i->{
            if(i<0||i>=modes.size()-1){done.run();return;}
            boolean unit=modes.get(i).startsWith("A");
            List<Card> list=unit?people:events;
            Consumer<Card> chosen=x->{
                if(x==null||!list.contains(x)||!unavailable(w,x).isEmpty()){done.run();return;}
                if(!unit){confirmWar(w,src,x,null,done);return;}
                List<ReturnPlay> spots=destinations(w,x);
                if(b.e.bot(w)){confirmWar(w,src,x,spots.get(0),done);return;}
                List<String> options=new ArrayList<>();for(ReturnPlay spot:spots)options.add(spot.label());options.add("Cancelar");
                b.opt(w,"Escolha a posição · "+x.name,j->{
                    if(j>=0&&j<spots.size())confirmWar(w,src,x,spots.get(j),done);else done.run();
                },options.toArray(new String[0]));
            };
            if(b.e.bot(w))chosen.accept(Collections.max(list,Comparator.comparingDouble(c->warValue(w,c))));
            else b.choose(w,unit?FIELD_MEMORY:SPELL_MEMORY,list,true,chosen);
        };
        if(b.e.bot(w))mode.accept(people.isEmpty()?0:!events.isEmpty()&&events.stream().mapToDouble(x->warValue(w,x)).max().orElse(0)>people.stream().mapToDouble(x->warValue(w,x)).max().orElse(0)?1:0);
        else b.opt(w,names[6]+" · Sideline",mode,modes.toArray(new String[0]));
    }
    void confirmWar(int w,Card src,Card x,ReturnPlay spot,Runnable done){
        List<Payment> quotes=warCost(w,x);List<String> labels=new ArrayList<>();
        for(Payment q:quotes)labels.add(q.token?"Usar 4º racial"+(q.ap>0?" + "+q.ap+" livre":""):"Usar "+q.ap+(q.ap==1?" Movimento":" Movimentos"));
        labels.add("Cancelar");
        Consumer<Integer> finish=i->{
            if(i>=0&&i<quotes.size()&&commitWar(w,src,x,spot,quotes.get(i))&&!x.character()){
                b.e.play(w,x,false,()->{if(x.zone==REVEAL)p[w].move(x,SIDELINE);done.run();});return;
            }
            done.run();
        };
        if(b.e.bot(w))finish.accept(quotes.size()-1);
        else b.opt(w,"Confirmar · "+x.name+" · "+(spot==null?"Evento":spot.label()),finish,labels.toArray(new String[0]));
    }
    boolean commitWar(int w,Card src,Card x,ReturnPlay spot,Payment q){
        if(!world(w)||!main(w)||!eligible(w,src,6)||!can(w,6)||!unavailable(w,x).isEmpty()
           ||warCost(w,x).stream().noneMatch(t->q.ap==t.ap&&q.token==t.token&&q.gift==0))return false;
        if(x.character()){
            if(spot==null||destinations(w,x).stream().noneMatch(t->t.zone==spot.zone&&t.slot==spot.slot&&t.base==spot.base))return false;
            if(x.raid()){
                if(!g.raidAt(w,x,spot.base,spot.zone,spot.slot,true,false,q))return false;
            }else g.place(x,spot.zone,null,spot.slot,q);
        }else{
            if(spot!=null)return false;
            commit(w,x,q);p[w].move(x,REVEAL);
        }
        // No callback interleaves validation, movement and payment on the authoritative queue.
        if(!p[w].pay(q.ap))throw new IllegalStateException("Saldo mudou durante Memórias");
        use(w,6);
        if(x.character()&&x.uid<0)recalled.add(x);else b.used.add(memoryKey(w,x));
        if(x.character())b.e.enqueuePlay(w,x,spot.base);
        else g.shunsui.played(w,x);
        return true;
    }
    List<Card> archive(int w){
        if(world(w))return warPool(w,false);
        return b.filter(p[w].in(SIDELINE),x->x.type.equals("Event")&&!x.is("021")&&!b.used.contains("archive:"+w+":"+x.code())
            &&x.energy<=(world(w)?2:1)&&p[w].energy()>=x.energy&&p[w].ap()>=cost(w,x)
            &&g.shunsui.canPlace(w,x,SIDELINE)&&b.eventAvailable(w,x));
    }
    List<Card> rebuild(int w){
        return b.filter(p[w].in(SIDELINE),x->ordinary(x)&&rank(x)==16&&x.energy<=(world(w)?2:0)
            &&p[w].energy()>=energy(w,x)&&b.allowed(w,x,FRONT)&&g.shunsui.canPlace(w,x,FRONT)&&
            (p[w].ap()>=cost(w,x)||world(w)&&sides[w].token==16&&cost(w,x)>0&&p[w].ap()>=cost(w,x)-1&&!b.noAp[w]));
    }
    List<Card> swaps(int w){
        List<Card> result=b.units(w);result.removeIf(x->b.units(w).stream().noneMatch(y->x!=y&&x.zone==y.zone));return result;
    }
    boolean canCast(int w,Card x){
        if(!main(w)||x.controller!=p[w]||!Player.line(x.zone))return false;
        int n=rank(x);if(!eligible(w,x,n)||!can(w,n))return false;
        switch(n){
            case 3:return world(w)?sides[w].token!=0&&!b.noAp[w]&&races(w,null,true).stream().anyMatch(i->i!=sides[w].token):!swaps(w).isEmpty();
            case 6:return !archive(w).isEmpty()||world(w)&&!warPool(w,true).isEmpty();
            case 13:return p[w].top(DECK)!=null;
            case 16:return b.front(w).isEmpty()&&!rebuild(w).isEmpty();
            default:return false;
        }
    }
    void cast(int w,Card src,Runnable done){
        if(!canCast(w,src)){done.run();return;}
        int n=rank(src);State s=sides[w];
        if(n==6){
            if(world(w)){memories(w,src,done);return;}
            b.choose(w,giftName(w,n)+" · pagar o custo do Evento",archive(w),true,x->{
                if(x==null||!canCast(w,src)||!archive(w).contains(x)||!p[w].pay(cost(w,x))){done.run();return;}
                use(w,n);b.used.add("archive:"+w+":"+x.code());p[w].move(x,REVEAL);g.shunsui.played(w,x);
                b.e.play(w,x,false,()->{if(x.zone==REVEAL)p[w].move(x,SIDELINE);done.run();});
            });return;
        }
        if(n==16){
            b.choose(w,names[n]+" · jogar em Rest na Front Line",rebuild(w),true,x->{
                if(x==null){done.run();return;}
                List<Payment> options=quotes(w,x);options.removeIf(q->q.gift!=0);
                List<String> labels=new ArrayList<>();for(Payment q:options)labels.add(world(w)?q.label().replace(" AP"," Mov."):q.label());labels.add("Cancelar");
                b.opt(w,"Confirmar · "+x.name,i->{
                    if(i<options.size()&&canCast(w,src)&&rebuild(w).contains(x)&&p[w].pay(options.get(i).ap)){
                        use(w,n);if(options.get(i).token)spendRacial(w);
                        s.elf=false;p[w].move(x,FRONT);x.rest=true;b.e.enqueuePlay(w,x,null);
                    }done.run();
                },labels.toArray(new String[0]));
            });return;
        }
        if(n==13){
            b.opt(w,names[n]+" · "+(world(w)?full:reduced)[n],i->{
                if(i!=0||!canCast(w,src)){done.run();return;}
                use(w,n);List<Card> look=b.top(w,world(w)?3:2);
                b.inspect(w,"Visão Lunar · consulta privada",look,()->b.order(w,w,look,false,done));
            },"Consultar","Cancelar");return;
        }
        if(world(w)){
            List<Integer> choices=new ArrayList<>(races(w,null,true));choices.remove(Integer.valueOf(s.token));
            List<String> labels=new ArrayList<>();for(int r:choices)labels.add(DeckData.races[r]);labels.add("Cancelar");
            b.opt(w,names[3],i->{if(i<choices.size()&&canCast(w,src)){use(w,3);s.token=choices.get(i);}done.run();},labels.toArray(new String[0]));
        }else b.choose(w,names[3]+" · primeiro aliado",swaps(w),true,x->{
            if(x==null){done.run();return;}
            b.choose(w,"Troque com outro aliado da mesma linha",b.filter(b.units(w),y->y!=x&&y.zone==x.zone),true,y->{
                if(y!=null&&canCast(w,src)&&x.zone==y.zone){
                    int a=x.slot,d=y.slot;use(w,3);x.slot=d;y.slot=a;
                    p[w].moves.moved(w,x,x.zone,x.zone,a,d);p[w].moves.moved(w,y,y.zone,y.zone,d,a);
                }done.run();
            });
        });
    }

    // Origem causal, distinta de quem controla a carta que se desloca.
    int cause=-1;
    void remove(int w,Card c,Zone destination,boolean hostile){
        int saved=cause;cause=hostile?1-w:w;
        try{p[w].move(c,destination);}finally{cause=saved;}
    }
    void pactExit(Card c,BlankRules.Bond link){
        int w=c.controller.owner,actor=cause<0?w:cause;
        if(actor!=w&&nativeUnit(c)&&w==link.owner){
            marks[w]=new Marker(c.zone,c.slot,BlankRules.base(c),p[w].turns+1,g.turn!=w);
        }
        Card other=link.other(c);
        if(other!=null&&Player.line(other.zone)&&other.controller.cards.contains(other)){
            int v=other.controller.owner;
            if(actor!=v&&nativeUnit(other)&&v==link.owner)
                marks[v]=new Marker(other.zone,other.slot,BlankRules.base(other),p[v].turns+1,g.turn!=v);
            remove(v,other,SIDELINE,actor!=v);
        }
    }
    void overlay(Card base,Card top){
        top.previousRace=rank(base);top.rank=base.rank;top.expires=base.expires;base.rank=0;base.expires=-1;
        for(BlankRules.Bond bond:b.bonds){
            if(bond.a==base)bond.a=top;if(bond.b==base)bond.b=top;
        }
        top.chain=base.chain;base.chain=false;
    }
    List<Card> bases(int w,Card x){
        return b.filter(b.units(w),a->!a.raid()&&a.name.equals(x.name));
    }
    List<Card> pool(int w,Marker m,Zone z){
        return b.filter(p[w].cards,x->(x.zone==DECK||x.zone==SIDELINE)&&nativeUnit(x)&&BlankRules.base(x)==m.race&&
            (x.duo()&&b.doubleReady(w)?z==FRONT:b.allowed(w,x,z)&&g.shunsui.canPlace(w,x,z)&&(!x.raid()||!bases(w,x).isEmpty())));
    }
    boolean ready(int w){
        Marker m=marks[w];return m!=null&&main(w)&&p[w].turns==m.until&&p[w].at(m.zone,m.slot)==null;
    }
    boolean recallAvailable(int w){
        if(!ready(w))return false;
        Marker m=marks[w];
        // A projeção do cliente não contém o Deck. Não revelar sua composição.
        return p[w].in(DECK).stream().anyMatch(c->c.id.isEmpty())||!pool(w,m,m.zone).isEmpty();
    }
    void response(int w,Runnable done){
        Marker m=marks[w];
        if(m==null||!m.reactive||g.attacker==null){done.run();return;}
        m.reactive=false;
        if(!b.front(w).isEmpty()){done.run();return;}
        recall(w,true,done);
    }
    void recall(int w,boolean response,Runnable done){
        Marker m=marks[w];
        if(m==null||!response&&!ready(w)){done.run();return;}
        Zone z=response?FRONT:m.zone;int slot=response?(m.zone==FRONT?m.slot:p[w].freeSlot(FRONT,null)):m.slot;
        List<Card> choices=pool(w,m,z);
        if(slot<0||choices.isEmpty()){b.note("A Peça do Destino · sem invocação legal");done.run();return;}
        b.choose(w,RECALL+(response?" · responder ao ataque em Active":" · ocupar a posição marcada"),choices,true,x->{
            if(x==null||marks[w]!=m||p[w].at(z,slot)!=null||!pool(w,m,z).contains(x)){done.run();return;}
            Consumer<Card> place=base->{
                boolean deck=x.zone==DECK;
                if(x.duo()&&b.doubleReady(w)){
                    b.chooseDouble(w,(pos,other)->{
                        b.doublePlay(w,x,pos,other,true);marks[w]=null;if(deck)b.shuffle(w);
                        b.e.enqueuePlay(w,x,null);done.run();
                    });return;
                }
                else if(x.raid()){
                    markedRaid=true;
                    try{if(base==null||!g.raidAt(w,x,base,z,slot,true,false)){done.run();return;}}
                    finally{markedRaid=false;}
                }else{
                    x.requestedSlot=slot;try{p[w].move(x,z);}finally{x.requestedSlot=-1;}x.rest=!response;
                }
                marks[w]=null;if(deck)b.shuffle(w);
                b.e.enqueuePlay(w,x,base);done.run();
            };
            if(x.raid())b.choose(w,"Base para Raid",bases(w,x),false,place);else place.accept(null);
        });
    }
}
