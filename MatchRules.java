package com.unionarena.sandbox;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.BiConsumer;

/** Local match state. Card-specific effects may be resolved through the table controls. */
public final class MatchRules {
    public enum Zone {DECK,HAND,LIFE,FRONT,ENERGY,AP,SIDELINE,REMOVAL,REVEAL,MEMORY}
    public enum Phase {START,MOVEMENT,MAIN,ATTACK}
    public interface MoveListener {void moved(int owner,Card card,Zone from,Zone to,int fromSlot,int toSlot);}
    public static final class Card {
        public final String id,name,type,effect,trigger;
        public final int energy,cost,bp,gen;
        public Zone zone=Zone.DECK;
        public int slot=-1,lifeOriginSlot=-1;
        int firstStack;
        boolean colorLock,jail;
        void ready(boolean activation){
            boolean frozen=activation&&jail;
            if(activation)jail=false;
            if(!rest||frozen)return;
            if(colorLock){colorLock=false;return;}
            rest=false;
        }
        public boolean rest,extraGen,used,impact,doubleUsed,doubleReactivated,moved,noHighBlock,conditional;
        public int bonus,attacksLeft;
        int previousRace,original=-1,uid=-1,loyal=-1,interest,guard=-1,form,rank,expires=-1;
        boolean chEx,doubleRaid,offer,weak,strike,chain;
        int pieces0,pieces1,mission=-1;
        Player controller;
        public String code(){return id.equals("WDR-005-ALT")?"WDR-005":id.equals("NGNL01-003-ALT")?"NGNL01-003":id;}
        boolean elf,masked,bottomTransfer,bottomSource; int requestedSlot=-1,receivingSeat=-1; int illusion;
        int visibleBP(){return is("006")&&elf?illusion:power();}
        public String art(){if(!Player.line(zone))return id;if(chEx&&is("007"))return "NGNL01-007A";if(elf&&is("006"))return "NGNL01-006A";return form<1||form>3||!is("013")?id:id+(char)('A'+form-1);}
        boolean is(String value){return code().equals("NGNL01-"+value);}
        boolean blank(){return id.startsWith("NGNL01-");}
        boolean tet(){return is("015");}
        boolean duo(){return is("016");}
        // Name matching in searches, reveals and recovery also applies outside the field.
        boolean matchesName(String n){return character() && (name.equals(n)||duo()&&(n.equals("Sora")||n.equals("Shiro")));}
        boolean isName(String n){return character() && (name.equals(n)||duo()&&Player.line(zone)&&(n.equals("Sora")||n.equals("Shiro")));}
        boolean realRaid(){return !under.isEmpty()||doubleRaid;}
        final Set<String> usedTurn=new HashSet<>();
        public final List<Card> under=new ArrayList<>();
        public Card(String id,String name,String type,int energy,int cost,int bp,int gen,String effect,String trigger) {
            this.id=id;this.name=name;this.type=type;this.energy=energy;this.cost=cost;
            this.bp=bp;this.gen=gen;this.effect=effect;this.trigger=trigger;
        }
        public int power(){if(masked)return illusion;if(tet())return 0;
            if(strike)return 500;
            if(weak)return 1000;
            int devotion=form==3 && controller!=null?500*((controller.hasName("Sora")?1:0)+(controller.hasName("Shiro")?1:0)):0;
            boolean pair=is("006")&&controller!=null&&controller.game!=null&&controller.game.blank.adjacent(controller.owner,this,1,"007");
            int greenBonus=controller!=null&&controller.game!=null?controller.game.shunsui.bonus(this):0;
            return Math.max(0,(elf?4000:chEx?3500:bp)+(pair?500:0)+bonus+(conditional?500:0)+devotion+greenBonus);}
        public boolean character(){return type.equals("Character");}
        public boolean has(String word){return effect.toLowerCase(Locale.ROOT).contains(word.toLowerCase(Locale.ROOT));}
        public boolean raid(){return is("011")||is("012")||is("013")||effect.trim().startsWith("[Raid]");}
    }
    public static final class Player {
        public final List<Card> cards=new ArrayList<>();
        boolean ngnl;
        List<String> extraDeck(){return ngnl?DeckData.EXTRA:Collections.emptyList();}
        void repair(){
            Set<Card> seen=Collections.newSetFromMap(new IdentityHashMap<>());
            boolean removed=cards.removeIf(c->DeckData.extra(c)||!seen.add(c));
            for(Card c:cards)if(!line(c.zone)&&(c.form!=0||c.elf||c.chEx)){
                c.form=c.illusion=0;c.chEx=c.elf=c.masked=false;removed=true;
            }
            if(removed&&game!=null)game.blank.note("Extra Deck · referência inválida corrigida");
        }
        public int turns,apCount;
        public boolean handSidelined,ownTurn;
        Consumer<Card> sidelined=c->{};
        MoveListener moves=(owner,c,from,to,a,b)->{};
        int owner,spent; MatchRules game;
        boolean hasName(String name){for(Card x:cards)if(line(x.zone)&&x.isName(name))return true;return false;}
        public List<Card> in(Zone z) {
            List<Card> result=new ArrayList<>();for(Card c:cards) if(c.zone==z&&!DeckData.extra(c)){c.controller=this;if(c.original<0)c.original=owner;result.add(c);}return result;
        }
        public Card top(Zone z){List<Card> a=in(z);return a.isEmpty()?null:a.get(a.size()-1);}
        static boolean line(Zone z){return z==Zone.FRONT || z==Zone.ENERGY;}
        void ensureSlots(Zone z) {
            if(!line(z))return;
            boolean[] occupied=new boolean[4];
            for(Card c:cards)if(c.zone==z && c.slot>=0) {
                if(c.slot>=4 || occupied[c.slot])c.slot=-1;else occupied[c.slot]=true;
            }
            for(Card c:cards)if(c.zone==z && c.slot<0)for(int i=0;i<4;i++)if(!occupied[i]) {
                c.slot=i;occupied[i]=true;break;
            }
        }
        int freeSlot(Zone z,Card ignore) {
            ensureSlots(z);boolean[] used=new boolean[4];
            for(Card c:cards)if(c!=ignore && c.zone==z && c.slot>=0 && c.slot<4)used[c.slot]=true;
            for(int i=0;i<4;i++)if(!used[i])return i;
            return -1;
        }
        public int slotOf(Card c){ensureSlots(c.zone);return c.slot;}
        public Card at(Zone z,int slot) {
            ensureSlots(z);for(Card c:cards)if(c.zone==z && c.slot==slot)return c;return null;
        }
        public int energy(){
            if(game!=null&&game.gifts.world(owner))return game.gifts.domain(owner);
            int n=game!=null&&game.gifts.sides[owner].dwarf?1:0;
            for(Card c:in(Zone.ENERGY)) {
            if(c.usedTurn.contains("fairy:energy"))n++;
            n+=c.gen;if(c.id.equals("official_bleach_037") && !c.rest)n++;
            if(c.extraGen)n++;
        }return n;}
        public int ap(){if(game!=null&&game.blank.noAp[owner])return 0;int n=0;for(Card c:in(Zone.AP)) if(!c.rest)n++;return n;}
        private static void resetZoneState(Card c){
            c.jail=c.colorLock=false;c.firstStack=0;c.usedTurn.remove("damage2");
            c.rest=false;c.bonus=0;c.extraGen=false;c.used=false;c.impact=false;c.noHighBlock=false;
            c.doubleUsed=false;c.doubleReactivated=false;c.attacksLeft=0;c.moved=false;c.conditional=false;
        }
        public void move(Card c,Zone z) {
            if(DeckData.extra(c)){cards.remove(c);return;}
            if(c.zone==Zone.AP&&z!=Zone.AP)return;
            if(c.tet()&&game!=null&&(line(c.zone)||line(z)||game.gifts.sides[owner].retired)&&!game.gifts.permits(c,z))return;
            if(c.zone==Zone.HAND&&game!=null&&game.blank.materialized(owner,c)&&(!line(z)||c.requestedSlot<0||c.requestedSlot>3||at(z,c.requestedSlot)!=null))return;
            if(c.original<0)c.original=owner;if(c.offer && z!=Zone.HAND && !line(z))c.offer=false;
            c.controller=this;
            Zone previous=c.zone;
            boolean generator=game!=null&&previous==Zone.ENERGY&&!line(z)&&
                (c.gen>0||c.extraGen||c.usedTurn.contains("fairy:energy"))&&game.gifts.can(owner,8)&&!game.gifts.world(owner);
            if(previous==Zone.ENERGY&&z!=previous){c.usedTurn.remove("fairy:energy");c.usedTurn.remove("memory:reserve");}
            if(previous==Zone.LIFE)c.lifeOriginSlot=in(Zone.LIFE).indexOf(c);
            int priorSlot=line(previous)?slotOf(c):previous==Zone.LIFE?c.lifeOriginSlot:previous==Zone.HAND?in(Zone.HAND).indexOf(c):previous==Zone.DECK&&c.bottomSource?-2:-1;
            cards.remove(c);
            boolean fieldBefore=previous==Zone.FRONT || previous==Zone.ENERGY;
            boolean fieldAfter=z==Zone.FRONT || z==Zone.ENERGY;
            if(previous==Zone.HAND && z==Zone.SIDELINE && ownTurn) {
                handSidelined=true;
                for(Card x:cards) if(x.id.equals("official_bleach_054") &&
                    (x.zone==Zone.FRONT || x.zone==Zone.ENERGY))x.conditional=true;
            }
            boolean sidelined=(c.zone==Zone.FRONT || c.zone==Zone.ENERGY) && z==Zone.SIDELINE;
            List<Card> bases=Collections.emptyList();
            if(sidelined&&game!=null)game.wdr.lost(owner,c);
            if(fieldBefore&&!fieldAfter){
                if(game!=null){game.gifts.leave(owner,c);game.blank.exitAlliance(c,z);game.blank.depart(c);}
                if(!c.under.isEmpty()){
                    // Desmonte a pilha inteira antes de anunciar qualquer movimento.
                    bases=new ArrayList<>(c.under);c.under.clear();
                    for(Card base:bases){
                        Player target=base.original>=0&&game!=null?game.p[base.original]:this;
                        if(game!=null)game.blank.depart(base);
                        resetZoneState(base);
                        base.zone=Zone.SIDELINE;base.slot=-1;base.controller=target;
                        target.cards.add(base);
                    }
                }
            }
            int nextSlot=line(z)?(previous==z?priorSlot:c.requestedSlot>=0&&at(z,c.requestedSlot)==null?c.requestedSlot:freeSlot(z,c)):z==Zone.DECK&&c.bottomTransfer?-2:-1;
            c.zone=z;c.slot=nextSlot;
            if(!(fieldBefore && fieldAfter)) {
                resetZoneState(c);
                if(fieldAfter && c.id.equals("official_bleach_054") && handSidelined && ownTurn)c.conditional=true;
            }
            if(z==Zone.SIDELINE && c.original!=owner && game!=null){
                c.controller=game.p[c.original];c.controller.cards.add(c);
            }else cards.add(c);
            // A base não é outro personagem derrotado. Só a carta de cima dispara When Sidelined.
            for(Card base:bases)base.controller.moves.moved(base.controller.owner,base,previous,Zone.SIDELINE,priorSlot,-1);
            if(!fieldAfter){c.form=c.illusion=0;c.chEx=c.elf=c.masked=false;}
            if(generator)game.gifts.lostGenerator(owner);
            if(previous!=z || c.bottomTransfer)moves.moved(owner,c,previous,z,priorSlot,nextSlot);
            if(sidelined)this.sidelined.accept(c);
        }
        void restoreLife(Card c,int position){
            move(c,Zone.LIFE);
            cards.remove(c);List<Card> rest=in(Zone.LIFE);
            if(position>=0&&position<rest.size())cards.add(cards.indexOf(rest.get(position)),c);
            else cards.add(c);
        }
        public void bottom(Card c){
            c.bottomTransfer=true;try{move(c,Zone.DECK);if(c.zone==Zone.DECK){cards.remove(c);cards.add(0,c);}}finally{c.bottomTransfer=false;}
        }
        public void fromBottom(Card c,Zone z){c.bottomSource=true;try{move(c,z);}finally{c.bottomSource=false;}}
        public Card draw(){Card c=top(Zone.DECK);if(c!=null)move(c,Zone.HAND);return c;}
        public void mulligan(Random random) {
            List<Card> hand=in(Zone.HAND);
            if(game!=null&&hand.stream().anyMatch(x->game.blank.materialized(owner,x)))return;
            for(int i=hand.size()-1;i>=0;i--)moves.moved(owner,hand.get(i),Zone.HAND,Zone.DECK,i,-2);
            cards.removeAll(hand);
            for(Card c:hand)c.zone=Zone.DECK;
            int first=0;for(int i=0;i<cards.size();i++) if(cards.get(i).zone==Zone.DECK){first=i;break;}
            cards.addAll(first,hand);
            for(int i=0;i<7;i++)draw();
            List<Card> deck=in(Zone.DECK);Collections.shuffle(deck,random);
            cards.removeAll(deck);cards.addAll(deck);
            if(game!=null)game.onShuffle.accept(owner);
        }
        public boolean pay(int n) {
            if(n<0 || ap()<n)return false;spent+=n;
            for(Card c:in(Zone.AP)) if(!c.rest && n>0){c.rest=true;n--;}return true;
        }
    }
    public final Player[] p={new Player(),new Player()};
    public final Random random;
    final BlankRules blank=new BlankRules(this);
    final WorldMap[] worlds={new WorldMap(),new WorldMap()};
    final ExeedLaw gifts=new ExeedLaw(this);
    final WdrRules wdr=new WdrRules(this);
    final ShunsuiRules shunsui=new ShunsuiRules(this);
    public final ResolutionQueue queue=new ResolutionQueue();
    public BiConsumer<Integer,Card> onSidelined=(owner,c)->{};
    public BiConsumer<Integer,Card> onLineMoved=(owner,c)->{};
    public int turn=0,firstPlayer=0,winner=-1;
    public Phase phase=Phase.MOVEMENT;
    public boolean extra,attacked,turnDrawn;
    public Card attacker;
    BiConsumer<Card,Boolean> battleResult=(card,win)->{};
    public MatchRules(Random random){
        this.random=random;
        for(int i=0;i<2;i++){
            final int owner=i;p[i].owner=i;p[i].game=this;
            p[i].sidelined=c->onSidelined.accept(owner,c);
            p[i].moves=(o,c,from,to,a,b)->{
                if((from==Zone.FRONT || from==Zone.ENERGY) && (to==Zone.FRONT || to==Zone.ENERGY) && from!=to)
                    onLineMoved.accept(o,c);
                onMove.moved(o,c,from,to,a,b);
            };
        }
    }
    public java.util.function.BiConsumer<Card,Boolean> onOverlay=(c,enter)->{};
    public Consumer<Card> onUnseal=c->{},onPublicReveal=c->{};
    public java.util.function.IntConsumer onShuffle=w->{};
    public MoveListener onMove=(owner,c,from,to,a,b)->{};
    public void prepare() {
        shuffleDecks();dealOpeningHands();
    }
    public void shuffleDecks() {
        for(Player a:p) {
            a.repair();List<Card> deck=a.in(Zone.DECK);Collections.shuffle(deck,random);
            a.cards.removeAll(deck);a.cards.addAll(deck);
        }
    }
    public void dealOpeningHands() {
        for(Player a:p)for(int i=0;i<7;i++)a.draw();
    }
    public void placeLife() {
        for(Player a:p) for(int i=0;i<7;i++) {Card c=a.top(Zone.DECK);if(c!=null)a.move(c,Zone.LIFE);}
    }
    public void setFirstPlayer(int first){firstPlayer=first;turn=first;prepareOpeningAp();}
    public void prepareOpeningAp() {
        for(int i=0;i<2;i++) {
            Player a=p[i];a.apCount=i==firstPlayer?1:2;int n=0;
            for(Card c:a.in(Zone.AP))c.rest=n++>=a.apCount;
        }
    }
    public void dealLife() {
        placeLife();start();
    }
    public void start() {
        p[turn].ownTurn=true;p[1-turn].ownTurn=false;
        Player a=p[turn];a.turns++;a.spent=0;extra=false;attacked=false;turnDrawn=false;attacker=null;phase=Phase.START;
        for(Card c:a.cards) if(c.zone==Zone.FRONT || c.zone==Zone.ENERGY || c.zone==Zone.AP) {
            c.ready(true);c.bonus=0;c.used=false;c.doubleUsed=false;c.doubleReactivated=false;c.attacksLeft=0;c.impact=false;c.extraGen=false;
        }
        int count=gifts.world(turn)?3:turn==firstPlayer?Math.min(3,a.turns):Math.min(3,a.turns+1);
        int present=a.in(Zone.AP).size();
        for(Card c:a.in(Zone.REMOVAL)) { /* AP is stored separately outside the deck. */ }
        a.apCount=count;
        int index=0;for(Card c:a.in(Zone.AP)) c.rest=index++>=count;
        shunsui.start();blank.start();
        // The initial seven and a mulligan are separate from the first turn's free draw.
        // Resolve once here, even on the server. Viewers replay the recorded flight.
        if(!needsTurnDraw() && drawTurn())next();
    }
    public boolean needsTurnDraw(){return !(turn==firstPlayer && p[turn].turns==1);}
    public boolean drawTurn() {
        if(winner>=0 || phase!=Phase.START || turnDrawn)return false;
        turnDrawn=true;
        if(p[turn].draw()==null)winner=1-turn;
        return true;
    }
    public boolean extraDraw() {
        if(winner>=0 || phase!=Phase.START || !turnDrawn || p[turn].ap()<1 || p[turn].in(Zone.DECK).isEmpty())return false;
        extra=true;p[turn].pay(1);if(p[turn].draw()==null)winner=1-turn;return true;
    }
    public boolean moveStep(Card c,int preferredSlot) {
        Player a=p[turn];
        if(phase!=Phase.MOVEMENT || !shunsui.step(c) || !a.cards.contains(c) ||
            c.zone!=Zone.FRONT || a.in(Zone.ENERGY).size()>=4 || !blank.allowed(turn,c,Zone.ENERGY))return false;
        int slot=preferredSlot>=0 && preferredSlot<4 && a.at(Zone.ENERGY,preferredSlot)==null
            ?preferredSlot:a.freeSlot(Zone.ENERGY,null);
        boolean rest=c.rest;a.move(c,Zone.ENERGY);c.slot=slot;c.rest=rest;return true;
    }
    public boolean moveForward(Card c) {
        return moveForward(c,-1);
    }
    public boolean moveForward(Card c,int preferredSlot) {
        Player a=p[turn];
        if(shunsui.aizen(c)||!blank.allowed(turn,c,Zone.FRONT)||phase!=Phase.MOVEMENT || !a.cards.contains(c) || c.zone!=Zone.ENERGY || !c.character() || a.in(Zone.FRONT).size()>=4)return false;
        int slot=preferredSlot>=0 && preferredSlot<4 && a.at(Zone.FRONT,preferredSlot)==null
            ?preferredSlot:a.freeSlot(Zone.FRONT,null);
        boolean rest=c.rest;a.move(c,Zone.FRONT);c.slot=slot;c.rest=rest;return true;
    }
    public boolean moveForwardReplacing(Card c,Card old) {
        Player a=p[turn];
        if(shunsui.aizen(c)||old==null||old.tet()||!blank.allowed(turn,c,Zone.FRONT)||phase!=Phase.MOVEMENT || !a.cards.contains(c) || c.zone!=Zone.ENERGY || !c.character() ||
            a.in(Zone.FRONT).size()!=4 || !a.in(Zone.FRONT).contains(old))return false;
        int slot=a.slotOf(old);boolean rest=c.rest;a.move(old,Zone.REMOVAL);a.move(c,Zone.FRONT);c.slot=slot;c.rest=rest;return true;
    }
    public boolean canPlay(Card c,Zone z) {
        return canPlace(c,z) && (z==Zone.SIDELINE || p[turn].in(z).size()<4);
    }
    public boolean canPlace(Card c,Zone z) {
        Player a=p[turn];
        if(phase!=Phase.MAIN||!a.cards.contains(c)||c.zone!=Zone.HAND||!blank.allowed(turn,c,z)||!shunsui.canPlace(turn,c,z))return false;
        if(blank.free(turn,c))return Player.line(z);
        if(c.raid()||!gifts.affordable(turn,c))return false;
        if(c.type.equals("Event"))return z==Zone.SIDELINE&&blank.eventAvailable(turn,c);
        if(z!=Zone.ENERGY && z!=Zone.FRONT)return false;
        if(c.type.equals("Site") && z!=Zone.ENERGY)return false;
        return true;
    }
    /** Explains the independent energy requirement and AP payment. */
    public String playRequirement(Card c) {
        if(blank.free(turn,c))return "";
        if(c.duo()&&!blank.allowed(turn,c,Zone.FRONT))return "É permitido um Kūhaku. Para Raid Duplo, escolha uma das posições de Sora e Shiro na Front e pague o custo.";
        if(c.is("013"))return "Jibril precisa de Raid sobre uma Jibril em campo. Materialização exige uma oferta do rival ou a lealdade desta carta.";
        if(c.raid())return "Este personagem só pode entrar por Raid";
        Player a=p[turn];
        int required=gifts.energy(turn,c);
        if(c.id.equals("official_bleach_083") && a.in(Zone.FRONT).isEmpty() && a.in(Zone.ENERGY).isEmpty())required=0;
        if(a.energy()<required&&gifts.world(turn))return "Domínio "+a.energy()+"/"+required+" · teto de 6";
        if(a.energy()<required)return "Energia "+a.energy()+"/"+required+" na Energy Line";
        if(gifts.world(turn)&&!gifts.affordable(turn,c))return "Movimentos incompatíveis ou insuficientes";
        if(a.ap()<gifts.cost(turn,c))return "AP "+a.ap()+"/"+gifts.cost(turn,c)+" disponíveis";
        return "";
    }
    /** A resting-cost ability that can supply the missing energy before a play. */
    public Card energySourceFor(Card wanted) {
        Player a=p[turn];
        if(phase!=Phase.MAIN || wanted==null || wanted.raid() || wanted.zone!=Zone.HAND ||
            !a.cards.contains(wanted) || a.ap()<wanted.cost || a.energy()>=wanted.energy)return null;
        for(Card c:a.in(Zone.ENERGY))
            if(c.id.equals("official_sao_045") && !c.rest && !c.used)return c;
        return null;
    }
    boolean validPlacement(Card c,Zone z,Card old,int slot){
        if(!canPlace(c,z))return false;
        Player a=p[turn];
        if(!Player.line(z))return old==null;
        if(old!=null)return (a.in(z).size()==4||old.tet())&&old.zone==z&&a.cards.contains(old)
            &&(!old.tet()||z==Zone.ENERGY&&!blank.free(turn,c)&&!c.tet());
        return a.in(z).size()<4;
    }
    public boolean stagePlay(Card c,Zone z,Card old,int slot){
        if(!validPlacement(c,z,old,slot)||old!=null&&old.tet())return false;
        ExeedLaw.Payment plan=gifts.quotes(turn,c).get(0);
        if(plan.token||plan.gift!=0)return false;
        place(c,z,old,slot,plan);return true;
    }
    void place(Card c,Zone z,Card old,int slot,ExeedLaw.Payment plan){
        Player a=p[turn];
        if(old!=null)slot=a.slotOf(old);
        else if(Player.line(z)&&(slot<0||slot>3||a.at(z,slot)!=null))slot=a.freeSlot(z,null);
        gifts.commit(turn,c,plan);
        if(old!=null){if(old.tet())gifts.retire(turn,old);else a.move(old,Zone.REMOVAL);}
        if(c.tet())gifts.enterTet(turn,c,slot);
        else{
            c.requestedSlot=slot;try{a.move(c,z);}finally{c.requestedSlot=-1;}
            c.rest=Player.line(z)&&!c.id.equals("official_sao_108")&&!c.id.equals("WDR-006")&&!(shunsui.green(c)&&c.type.equals("Site"));
        }
    }
    public boolean play(Card c,Zone z){return replace(c,z,null);}
    public boolean replace(Card c,Zone z,Card old){
        if(!validPlacement(c,z,old,-1))return false;
        ExeedLaw.Payment plan=gifts.quotes(turn,c).get(0);
        if(plan.token||plan.gift!=0||!p[turn].pay(plan.ap))return false;
        place(c,z,old,-1,plan);return true;
    }
    public boolean raid(Card c,Card base,boolean front,boolean free) {
        return raidFor(turn,c,base,front,free);
    }
    public boolean raidFor(int owner,Card c,Card base,boolean front,boolean free) {
        return raidAt(owner,c,base,front?Zone.FRONT:base.zone,-1,free,false);
    }
    boolean raidAt(int owner,Card c,Card base,Zone z,int target,boolean free,boolean rest) {
        return raidAt(owner,c,base,z,target,free,rest,null);
    }
    boolean raidAt(int owner,Card c,Card base,Zone z,int target,boolean free,boolean rest,ExeedLaw.Payment plan){
        Player a=p[owner];
        if(!Player.line(z)||!shunsui.canPlace(owner,c,z)||blank.free(owner,c)||!blank.allowed(owner,c,z)||!c.raid() || (!free && (phase!=Phase.MAIN || c.zone!=Zone.HAND || a.ap()<gifts.cost(owner,c)))
            || (plan==null&&!gifts.markedRaid&&!(free&&c.zone==Zone.MEMORY)&&a.energy()<gifts.energy(owner,c)) || !a.cards.contains(c) || !a.cards.contains(base)
            || base.tet()||!base.character() || base.raid() || !base.name.equals(c.name)
            || (base.zone!=Zone.FRONT && base.zone!=Zone.ENERGY))return false;
        if(z!=base.zone&&a.in(z).size()>=4)return false;
        if(target>=4||target>=0&&a.at(z,target)!=null&&a.at(z,target)!=base)return false;
        if(!free){a.pay(gifts.cost(owner,c));gifts.commit(owner,c,new ExeedLaw.Payment(gifts.cost(owner,c),0,false));}
        if(plan!=null)gifts.commit(owner,c,plan);
        gifts.overlay(base,c);
        int slot=target>=0?target:z==base.zone?a.slotOf(base):a.freeSlot(z,null);
        Zone from=c.zone;int prior=c.bottomSource?-2:from==Zone.HAND?a.in(from).indexOf(c):from==Zone.LIFE?a.in(from).indexOf(c):c.slot;
        c.controller=a;if(c.original<0)c.original=owner;a.cards.remove(base);a.cards.remove(c);
        if(base.elf){onOverlay.accept(base,false);base.elf=false;base.illusion=0;}
        c.under.add(base);c.under.addAll(base.under);base.under.clear();
        c.zone=z;c.slot=slot;c.rest=rest;c.bonus=0;a.cards.add(c);a.moves.moved(owner,c,from,z,prior,slot);return true;
    }
    // Desfazer um Raid real simples preserva a unidade que continua na mesa.
    // Não é uma nova invocação. A sobreposição EX e o Raid Duplo têm regras próprias.
    boolean stripRaid(int actor,Card top){
        if(top==null||top.controller==null||top.zone!=Zone.FRONT||top.doubleRaid||top.under.size()!=1||!top.raid())return false;
        Player owner=top.controller;Card base=top.under.get(0);
        if(!owner.cards.contains(top)||owner.cards.contains(base)||base.tet())return false;
        int slot=owner.slotOf(top);
        if(actor!=owner.owner&&WdrDeck.stern(top))wdr.lostToEffect(owner.owner,top);
        top.under.clear();gifts.overlay(top,base);
        base.controller=owner;base.zone=Zone.FRONT;base.slot=slot;base.previousRace=0;
        gifts.remove(owner.owner,top,Zone.SIDELINE,actor!=owner.owner);
        owner.cards.add(base);blank.mark();return true;
    }
    public boolean attack(Card c) {
        if(!blank.canAttack(c)||phase!=Phase.ATTACK || attacker!=null || !p[turn].cards.contains(c) || c.zone!=Zone.FRONT || c.rest || !c.character())return false;
        c.controller=p[turn];c.rest=true;attacker=c;attacked=true;
        // Double Attack switches the character to active on its first attack.
        if(c.attacksLeft>0){c.attacksLeft--;c.ready(false);}
        return true;
    }
    public List<Card> blockers() {
        List<Card> b=new ArrayList<>();
        for(Card c:blank.field(1-turn))if(gifts.block(c)&&!(attacker!=null&&attacker.noHighBlock&&c.power()>=4000))b.add(c);
        blank.filterBlocks(b);
        if(b.stream().anyMatch(x->!x.rest))b.removeIf(x->x.rest);
        return b;
    }
    /** Returns a damaged life card, or null if the attack was blocked. */
    public Card resolveAttack(Card blocker) {
        if(attacker==null)return null;
        Player defender=p[1-turn];Card damage=null;
        List<Card> defenders=blockers();
        if(!defenders.isEmpty()&&blank.required(defenders.get(0))&&!defenders.contains(blocker))blocker=defenders.get(0);
        if(blocker!=null&&defenders.contains(blocker)){
            int attackBP=blank.combat(attacker,blocker),defenseBP=blank.combat(blocker,attacker);
            boolean draw=attackBP==defenseBP&&gifts.tied(attacker,blocker);
            boolean beaten=!draw&&attackBP>=defenseBP;
            battleResult.accept(blocker,beaten&&!blank.saved);
            if(blocker.rest&&gifts.rank(blocker)==14)gifts.use(1-turn,14);
            blocker.rest=true;if(blocker.form==1)blocker.guard=-1;
            if(blocker.has("[Double Block]")&&!blocker.doubleUsed){
                blocker.ready(false);blocker.doubleUsed=true;
            }
            if(beaten) {
                if(!blank.saved){blank.victory(attacker,true);int vacated=blocker.slot;gifts.fallen(1-turn,blocker);
                    if(blocker.zone==Zone.SIDELINE)blank.promote(1-turn,vacated);}
                blank.saved=false;
                if(attacker.impact) {
                    damage=defender.top(Zone.LIFE);if(damage!=null)defender.move(damage,Zone.REVEAL);
                }
            } else {
                gifts.survive(1-turn,blocker);blank.victory(blocker,false);
                // O atacante já foi colocado em Rest ao declarar o ataque.
                // Perder para um bloqueador de BP maior não o envia à Sideline.
            }
        } else if(!blank.waive) {
            battleResult.accept(null,true);
            damage=defender.top(Zone.LIFE);
            if(damage!=null)defender.move(damage,Zone.REVEAL);
        }

        if(damage!=null&&damage.tet()){intervene(defender,damage);damage=null;}
        shunsui.afterAttack(turn,attacker);
        blank.waive=false;attacker=null;return damage;
    }
    void intervene(Player defender,Card tet){
        if(!tet.tet()||tet.zone!=Zone.REVEAL||tet.controller!=defender||tet.lifeOriginSlot<0)return;
        Card replacement=defender.top(Zone.DECK);
        if(replacement!=null){
            defender.restoreLife(replacement,tet.lifeOriginSlot);
            defender.move(tet,Zone.DECK);
        }else defender.restoreLife(tet,tet.lifeOriginSlot);
        tet.lifeOriginSlot=-1;
        blank.note("Tet · Intervenção Divina · dano anulado");
    }
    public void checkLife() {if(p[1-turn].in(Zone.LIFE).isEmpty())winner=turn;}
    public void next() {
        if(winner>=0 || attacker!=null)return;
        if(phase==Phase.START) {if(turnDrawn)phase=Phase.MOVEMENT;}
        else if(phase==Phase.MOVEMENT){
            phase=Phase.MAIN;int w=turn;
            if(blank.e!=null&&gifts.ready(w))queue.add(w,ExeedLaw.RECALL,d->gifts.recall(w,false,d));
        }
        else if(phase==Phase.MAIN) {
            for(Card c:new ArrayList<>(p[turn].cards)) if(c.extraGen) {
                c.extraGen=false;p[turn].move(c,Zone.SIDELINE);
            }
            if(gifts.marks[turn]!=null&&gifts.marks[turn].until==p[turn].turns)gifts.marks[turn]=null;
            phase=Phase.ATTACK;
        }
        else {
            Player a=p[turn];
            for(Card c:a.in(Zone.FRONT))c.ready(false);
            for(Card c:a.in(Zone.ENERGY))c.ready(false);
            for(Player player:p) {
                player.handSidelined=false;
                for(Card c:player.cards){c.bonus=0;c.impact=false;c.attacksLeft=0;c.doubleReactivated=false;c.moved=false;c.noHighBlock=false;c.conditional=false;}
            }
            if(gifts.world(turn))for(Card ap:a.in(Zone.AP))ap.rest=true;
            turn=1-turn;start();
        }
    }
}
