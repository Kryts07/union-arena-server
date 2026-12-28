package com.unionarena.sandbox;

import java.util.*;
import java.util.function.*;
import static com.unionarena.sandbox.MatchRules.*;

/** Replays the same ordered moves on each device. All choices are moves too. */
final class OnlineEngine implements MatchEffects.Decisions, ResolutionQueue.Order {
    final MatchRules game;
    final MatchEffects effects;
    final List<Card> cards=new ArrayList<>();
    final IdentityHashMap<Card,Integer> ids=new IdentityHashMap<>();
    final Set<String> noAffinity;
    OnlineEngine(){noAffinity=DeckData.plain;game=new MatchRules(new Random());effects=new MatchEffects(this,game);}
    int viewer=-1; boolean privateGame;
    OnlineEngine(int a,int b,long seed){this(DeckData.deck(a),DeckData.deck(b),seed,DeckData.plain);privateGame=true;}
    Runnable changed=()->{};
    int choosing=-1;
    String prompt="";
    List<String> labels=Collections.emptyList();
    List<Card> pictures=Collections.emptyList();
    IntConsumer answer;
    boolean stopped;
    OnlineEngine(List<Card> first,List<Card> second,long seed,Set<String> noAffinity) {
        this.noAffinity=noAffinity;
        game=new MatchRules(new Random(seed));effects=new MatchEffects(this,game);
        for(int owner=0;owner<2;owner++) for(Card c:DeckData.legalList(owner==0?first:second)) {
            if(c.blank())game.p[owner].ngnl=true;
            c.uid=cards.size();c.controller=game.p[owner];c.original=owner;ids.put(c,cards.size());cards.add(c);game.p[owner].cards.add(c);
        }
        game.shuffleDecks();game.placeLife();game.prepareOpeningAp();game.dealOpeningHands();
        int winner=coinWinner(seed);
        ask(0,"Cara ou coroa",Collections.singletonList("Lançar moeda"),Collections.emptyList(),i->{
            game.setFirstPlayer(winner);keep(winner);
        });
    }
    static int coinWinner(long seed){
        long x=seed+0x9e3779b97f4a7c15L;
        x=(x^(x>>>30))*0xbf58476d1ce4e5b9L;
        x=(x^(x>>>27))*0x94d049bb133111ebL;
        return (int)((x^(x>>>31))&1);
    }
    int id(Card c){return c==null?-1:ids.getOrDefault(c,-1);}
    Card card(int i){return i<0?null:cards.get(i);}
    void ask(int who,String title,List<String> names,List<Card> images,IntConsumer next) {
        if(answer!=null)throw new IllegalStateException("Escolha pendente");
        choosing=who;prompt=title;labels=new ArrayList<>(names);pictures=new ArrayList<>(images);answer=next;
    }
    void keep(int who) {
        ask(who,"Mão inicial",Arrays.asList("Manter","Trocar"),Collections.emptyList(),i->{
            if(i==1)game.p[who].mulligan(game.random);
            if(who==game.firstPlayer)keep(1-who);else {game.start();drain();}
        });
    }
    public boolean automated(int who){return false;}
    public boolean noAffinity(Card c){return noAffinity.contains(c.id);}
    public void chooseEffect(int who,String title,List<Card> options,boolean optional,Consumer<Card> next) {
        List<String> names=new ArrayList<>();List<Card> images=new ArrayList<>(options);
        for(Card c:options)names.add(c.name+" · "+c.visibleBP()+" BP");
        if(optional){names.add("Pular");images.add(null);}
        if(names.isEmpty()){next.accept(null);return;}
        ask(who,title,names,images,i->next.accept(i<options.size()?options.get(i):null));
    }
    public void effectOption(int who,String title,String[] options,Consumer<Integer> next) {
        ask(who,title,Arrays.asList(options),Collections.emptyList(),next::accept);
    }
    public void choose(int who,List<ResolutionQueue.Task> options,Consumer<ResolutionQueue.Task> next) {
        List<String> names=new ArrayList<>();for(ResolutionQueue.Task t:options)names.add(t.label);
        ask(who,"Ordem das habilidades",names,Collections.emptyList(),i->next.accept(options.get(i)));
    }
    void drain(Runnable done){game.queue.drain(game.turn,this,done);}
    void drain(){drain(()->{});}
    void between(){
        if(answer!=null||game.attacker!=null||game.winner>=0||game.queue.busy())return;
        game.gifts.window(game.turn,()->drain(()->game.gifts.window(1-game.turn,this::drain)));
    }
    void afterAttack(Card blocker) {
        int defender=1-game.turn;
        game.gifts.together(defender,blocker,()->game.blank.beforeBlock(blocker,()->resolveBlock(blocker,defender)));
    }
    void resolveBlock(Card blocker,int defender){
        Card damage=game.resolveAttack(blocker);
        if(damage==null){drain(()->game.checkLife());return;}
        Runnable finish=()->{
            if(damage.zone==Zone.REVEAL)game.p[defender].move(damage,Zone.SIDELINE);
            game.checkLife();
        };
        if(!damage.trigger.isEmpty() && !damage.trigger.equals("-") && !(privateGame&&damage.trigger.startsWith("[Final]")&&!game.p[defender].in(Zone.LIFE).isEmpty())) {
            ask(defender,"Vida revelada · "+damage.name,Arrays.asList("Ativar gatilho","Enviar à Sideline"),
                Arrays.asList(damage,null),i->{
                    if(i==0)effects.enqueueTrigger(defender,damage);drain(finish);
                });
        } else if(privateGame)ask(defender,"Vida revelada · "+damage.name,Collections.singletonList("Continuar"),Collections.singletonList(damage),i->drain(finish));
        else drain(finish);
    }
    void blockChoice() {
        if(game.attacker==null)return;
        List<Card> blockers=game.blockers();
        if(blockers.isEmpty()){afterAttack(null);return;}
        List<String> names=new ArrayList<>();
        for(Card c:blockers)names.add(c.name+" · "+c.visibleBP()+" BP");
        List<Card> images=new ArrayList<>(blockers);if(!game.blank.required(blockers.get(0))){names.add("Não bloquear");images.add(null);}
        ask(1-game.turn,"Escolha quem bloqueia",names,images,i->afterAttack(i<blockers.size()?blockers.get(i):null));
    }
    void payPlay(int actor,Card c,int remaining,Runnable done) {
        if(remaining<=0){done.run();return;}
        Card ap=null;
        for(Card candidate:game.p[actor].in(Zone.AP))if(!candidate.rest){ap=candidate;break;}
        if(ap==null)throw new IllegalStateException("AP insuficiente");
        final Card next=ap;
        ask(actor,"Pagar AP",Collections.singletonList("Girar AP"),Collections.emptyList(),i->{
            next.rest=true;game.p[actor].spent++;payPlay(actor,c,remaining-1,done);
        });
    }
    void finishTurn(int actor){
        if(game.winner>=0)return;
        if(privateGame&&game.p[actor].in(Zone.HAND).size()>8){
            effects.discard(actor,1,()->finishTurn(actor));return;
        }
        game.next();drain();
    }
    void require(boolean ok){if(!ok)throw new IllegalArgumentException("Jogada inválida");}
    void apply(int actor,String type,int[] a) {
        require(!stopped && game.winner<0);
        if(type.equals("SURRENDER")){
            require(actor>=0 && actor<2 && a.length==0);
            game.winner=1-actor;answer=null;choosing=-1;prompt="";
            labels=Collections.emptyList();pictures=Collections.emptyList();changed.run();return;
        }
        if(answer!=null) {
            require(type.equals("PICK") && actor==choosing && a.length==1 && a[0]>=0 && a[0]<labels.size());
            IntConsumer next=answer;answer=null;choosing=-1;prompt="";
            labels=Collections.emptyList();pictures=Collections.emptyList();
            next.accept(a[0]);between();changed.run();return;
        }
        require(actor==game.turn);
        switch(type) {
            case "DRAW": require(a.length>0 && a[0]==1?game.extraDraw():game.drawTurn());break;
            case "ADV": {
                require(game.phase!=Phase.START||game.turnDrawn);
                if(game.phase==Phase.ATTACK){
                    game.blank.end(actor);
                    drain(()->finishTurn(actor));
                }else{game.next();drain();}
                break;
            }
            case "PLAY": {
                Card c=card(a[0]);Zone z=Zone.valueOf(a[1]==0?"FRONT":a[1]==1?"ENERGY":"SIDELINE");
                Card old=a.length>2?card(a[2]):null;
                int payment=game.blank.free(actor,c)?0:game.gifts.cost(actor,c);
                require(game.stagePlay(c,z,old,a.length>3?a[3]:-1));
                payPlay(actor,c,payment,()->{effects.enqueuePlay(actor,c,null);drain();});break;
            }
            case "DOUBLE":{
                require(a.length==2&&game.blank.doubleReady(actor));Card c=card(a[0]);game.blank.doublePlay(actor,c,a[1]);
                effects.enqueuePlay(actor,c,null);drain();break;
            }
            case "MOVE": {
                Card c=card(a[0]);
                if(a.length>1&&a[1]>=4&&a[1]<8)require(game.moveStep(c,a[1]-4));
                else require(a.length>2 && a[2]>=0?game.moveForwardReplacing(c,card(a[2])):game.moveForward(c,a.length>1?a[1]:-1));
                drain();break;
            }
            case "EFFECT": {
                Card c=card(a[0]);require(effects.canActivate(actor,c));effects.enqueueMain(actor,c);drain();break;
            }
            case "RAID": {
                Card c=card(a[0]),base=card(a[1]);require(base!=null&&game.p[actor].cards.contains(base));
                int payment=game.gifts.cost(actor,c);
                require(game.phase==Phase.MAIN && c.zone==Zone.HAND && game.p[actor].ap()>=payment && game.raid(c,base,false,true));
                game.gifts.normal(actor);payPlay(actor,c,payment,()->effects.raidPosition(actor,c,base,()->{effects.enqueuePlay(actor,c,base);drain();}));break;
            }
            case "ATTACK": {
                Card c=card(a[0]);require(game.attack(c));effects.enqueueAttack(actor,c);drain(()->game.blank.attack(actor,c,()->game.gifts.challenge(actor,c,()->game.blank.nextMove(1-actor,this::blockChoice),this::afterAttack)));break;
            }
            default:throw new IllegalArgumentException("Ação desconhecida");
        }
        between();changed.run();
    }
}
