package com.unionarena.sandbox;

import java.io.*;
import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Autoridade da partida. A semente, decisões e zonas fechadas nunca são serializadas para o rival. */
public final class DuelSession {
    final OnlineEngine engine;
    boolean win; int revision,actor,last=-1,block=-2;
    String action="";
    // The animation journal contains no authority. Resolve all costs before publishing a revision.
    static final class Flight {
        int owner,dest,a,b,uid,kind,revision;
        int sourceCell=-1,targetCell=-1;
        Zone from,to; String art;
        Card ref;boolean revealed;
        static boolean open(Zone z){return Player.line(z)||z==SIDELINE||z==REVEAL||z==REMOVAL;}
        void write(DataOutputStream out,int viewer)throws IOException{
            boolean show=revealed||kind>0&&kind<4||open(from)||open(to)||from==HAND&&owner==viewer||to==HAND&&dest==viewer;
            out.writeInt(revision);out.writeByte(owner);out.writeByte(dest);out.writeByte(from.ordinal());out.writeByte(to.ordinal());
            out.writeInt(from==HAND&&owner!=viewer?-1:a);out.writeInt(b);out.writeInt(show?uid:-1);
            out.writeByte(kind);out.writeUTF(show?art:"");
        }
        Flight(){}
        Flight(DataInputStream in)throws IOException{
            revision=in.readInt();owner=in.readByte();dest=in.readByte();from=Zone.values()[in.readByte()];to=Zone.values()[in.readByte()];
            a=in.readInt();b=in.readInt();uid=in.readInt();kind=in.readByte();art=in.readUTF();
        }
    }
    final Set<Card> revealed=Collections.newSetFromMap(new IdentityHashMap<>());
    final List<Flight> history=new ArrayList<>(), staged=new ArrayList<>();
    void record(int owner,Card c,Zone from,Zone to,int a,int b,int kind){
        if(from==null||from==AP||to==AP||from==DECK&&to==DECK)return;
        Flight t=new Flight();t.owner=owner;t.dest=c.receivingSeat>=0?c.receivingSeat:c.controller.owner;
        t.sourceCell=engine.game.worlds[owner].cell(from,a);
        t.from=from;t.to=to;t.a=a;t.b=b;t.kind=kind;t.ref=c;t.uid=c.uid;t.art=c.art();t.revision=revision+1;t.revealed=revealed.remove(c);
        if(to==HAND||to==LIFE)t.b=engine.game.p[t.dest].in(to).indexOf(c);
        staged.add(t);
    }
    public DuelSession(int a,int b,long seed){
        engine=new OnlineEngine(a,b,seed);
        engine.game.onPublicReveal=revealed::add;
        engine.game.battleResult=(target,result)->{block=engine.id(target);win=result;};
        engine.game.onShuffle=w->{
            Flight t=new Flight();t.revision=revision+1;t.owner=t.dest=w;t.from=t.to=DECK;
            t.kind=4;t.art="";t.uid=-1;staged.add(t);
        };
        engine.game.onMove=(o,c,f,t,i,k)->record(o,c,f,t,i,k,0);
        engine.game.onOverlay=(c,on)->record(c.controller.owner,c,c.zone,c.zone,on?-3:c.slot,on?c.slot:-3,on?1:2);
        engine.game.onUnseal=c->record(c.controller.owner,c,MEMORY,MEMORY,0,0,3);
    }
    public int revision(){return revision;}
    public boolean ended(){return engine.game.winner>=0;}
    public synchronized void accept(int who,int rev,String kind,int... args){
        if(revision!=rev||who<0||who>1)throw new IllegalArgumentException("Revisão");
        for(Player player:engine.game.p)player.repair();
        int min=0,max=0;
        switch(kind){
            case "EFFECT":min=1;max=2;break;
            case "PICK":case "ATTACK":min=max=1;break;
            case "RAID":case "DOUBLE":min=max=2;break;
            case "PLAY":min=2;max=4;break;
            case "MOVE":min=1;max=3;break;
            case "DRAW":max=1;break;
            case "SURRENDER":case "ADV":break;
            default:throw new IllegalArgumentException();
        }
        if(args.length<min||args.length>max||kind.equals("PLAY")&&(args[1]<0||args[1]>2))throw new IllegalArgumentException();
        boolean use=min>0&&!kind.equals("PICK");
        if(use){
            Card c=engine.card(args[0]);
            if(c==null||c.zone==MEMORY||c.zone==DECK||c.zone==LIFE||!c.controller.cards.contains(c)||c.controller!=engine.game.p[who]&&!(kind.equals("EFFECT")&&c.tet()))throw new IllegalArgumentException();
            if(kind.equals("RAID")&&(args[1]<0||args[1]>=engine.cards.size()||!Player.line(engine.card(args[1]).zone)))throw new IllegalArgumentException();
        }
        if(kind.equals("PICK")&&(args[0]<0||args[0]>=engine.labels.size()||engine.choosing!=who))throw new IllegalArgumentException();
        block=-2;win=false;
        staged.clear();revealed.clear();
        engine.apply(who,kind,args);
        for(Flight t:staged){
            if(t.to==HAND&&t.b<0)t.b=engine.game.p[t.dest].in(HAND).indexOf(t.ref);
            if(t.to==LIFE&&t.ref.zone==LIFE)t.b=engine.game.p[t.dest].in(LIFE).indexOf(t.ref);
            if(t.kind==0&&Player.line(t.to)&&t.ref.zone==t.to)t.b=t.ref.slot;
            t.targetCell=engine.game.worlds[t.dest].cell(t.to,t.b);
            t.ref=null;
        }
        history.removeIf(t->t.revision<=revision-5);
        history.addAll(staged);staged.clear();
        actor=who;action=kind;last=use?args[0]:-1;revision++;
    }
    private void writeCard(DataOutputStream out,Card c,int viewer)throws IOException{
        out.writeUTF(c.id);out.writeInt(c.uid);out.writeInt(c.original);
        out.writeByte(c.zone.ordinal());out.writeInt(c.slot);out.writeInt(c.lifeOriginSlot);
        out.writeInt(c.elf?c.illusion:-1);out.writeInt(c.elf&&c.controller.owner!=viewer?0:c.bonus);out.writeInt(c.attacksLeft);out.writeInt(c.form);out.writeInt(c.interest);
        out.writeInt(c.rank);out.writeInt(c.expires);out.writeInt(c.loyal);out.writeInt(c.guard);
        out.writeInt(c.pieces0);out.writeInt(c.pieces1);out.writeInt(engine.game.turn==viewer?c.mission:-1);
        int f=0;for(boolean value:new boolean[]{c.rest,c.offer,c.weak,c.strike,c.chEx,c.doubleRaid,c.extraGen,c.conditional,c.used,c.noHighBlock,c.impact,c.doubleReactivated,c.doubleUsed,c.moved})
            f=(f<<1)|(value?1:0);
        out.writeInt(f|(c.colorLock?16384:0)|(c.jail?32768:0)|(c.firstStack<<16));out.writeInt(c.usedTurn.size());for(String s:c.usedTurn)out.writeUTF(s);
        out.writeInt(c.under.size());for(Card u:c.under)writeCard(out,u,viewer);
    }
    private static Card readCard(DataInputStream in,OnlineEngine r,Player p)throws IOException{
        Card c=DeckData.make(in.readUTF());if(DeckData.extra(c))throw new IOException("EX fora da zona");c.uid=in.readInt();c.original=in.readInt();c.controller=p;
        c.zone=Zone.values()[in.readByte()];c.slot=in.readInt();c.lifeOriginSlot=in.readInt();
        int bp=in.readInt();c.elf=bp>=0;c.illusion=Math.max(0,bp);c.masked=c.elf&&p.owner!=r.viewer;c.bonus=in.readInt();c.attacksLeft=in.readInt();c.form=in.readInt();c.interest=in.readInt();
        c.rank=in.readInt();c.expires=in.readInt();c.loyal=in.readInt();c.guard=in.readInt();
        c.pieces0=in.readInt();c.pieces1=in.readInt();c.mission=in.readInt();
        int f=in.readInt();
        c.colorLock=(f&16384)!=0;c.jail=(f&32768)!=0;c.firstStack=f>>>16;
        c.rest=(f&8192)!=0;c.offer=(f&4096)!=0;c.weak=(f&2048)!=0;c.strike=(f&1024)!=0;
        c.chEx=(f&512)!=0;c.doubleRaid=(f&256)!=0;c.extraGen=(f&128)!=0;c.conditional=(f&64)!=0;
        c.used=(f&32)!=0;c.noHighBlock=(f&16)!=0;c.impact=(f&8)!=0;c.doubleReactivated=(f&4)!=0;
        c.doubleUsed=(f&2)!=0;c.moved=(f&1)!=0;
        for(int k=in.readInt();k>0;k--)c.usedTurn.add(in.readUTF());
        for(int k=in.readInt();k>0;k--)c.under.add(readCard(in,r,p));
        r.ids.put(c,c.uid);r.cards.set(c.uid,c);return c;
    }
    public synchronized String view(int viewer){
        try{
            OnlineEngine r=engine;MatchRules g=r.game;BlankRules b=g.blank;
            for(Player player:g.p)player.repair();
            ByteArrayOutputStream raw=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(raw);
            // Pending payment or a base selection can still be cancelled. A hand ID
            // also identifies the card in the original list, even without the art.
            boolean pendingHand=last>=0&&actor!=viewer&&r.card(last).zone==HAND;
            out.writeInt(revision);out.writeUTF(pendingHand?"":action);out.writeInt(actor);out.writeInt(pendingHand?-1:last);out.writeInt(block);out.writeBoolean(block>=0&&win);
            out.writeInt(g.turn);out.writeInt(g.firstPlayer);out.writeInt(g.winner);out.writeByte(g.phase.ordinal());
            out.writeBoolean(g.turnDrawn);out.writeInt(r.id(g.attacker));out.writeInt(r.cards.size());
            for(Player a:g.p){
                out.writeInt(a.turns);out.writeInt(a.apCount);out.writeBoolean(b.silence[a.owner]);out.writeBoolean(b.noAp[a.owner]);
                for(Zone z:Zone.values()){
                    List<Card> pile=a.in(z);
                    out.writeInt(pile.size());
                    if(z==DECK||z==LIFE||(z==HAND||z==MEMORY)&&viewer!=a.owner)continue;
                    for(Card c:pile)writeCard(out,c,viewer);
                }
            }
            out.writeInt(b.used.size());for(String s:b.used)out.writeUTF(s);
            out.writeInt(b.seq);out.writeInt(b.log.size());for(String s:b.log)out.writeUTF(s);
            out.writeInt(b.shown.size());for(Card c:b.shown)out.writeInt(c.uid);
            out.writeInt(r.choosing);
            if(r.choosing==viewer){
                out.writeUTF(r.prompt);
                out.writeInt(r.labels.size());for(String l:r.labels)out.writeUTF(l);
                out.writeInt(r.pictures.size());
                for(Card c:r.pictures){
                    if(c==null)out.writeInt(-1);
                    else if(c.zone==DECK||c.zone==HAND&&c.controller.owner!=viewer){
                        out.writeInt(-2);out.writeUTF(c.id);out.writeByte(c.zone.ordinal());
                    }else out.writeInt(c.uid);
                }
            }
            for(BlankRules.Memory m:b.memory){
                out.writeBoolean(m!=null);
                if(m!=null){out.writeInt(r.id(m.fi));out.writeInt(r.id(m.ch));out.writeInt(m.anchor);}
            }
            out.writeInt(history.size());
            for(Flight t:history)t.write(out,viewer);
            for(Player a:g.p){
                out.writeBoolean(a.ngnl);
                ExeedLaw.Marker mark=g.gifts.marks[a.owner];out.writeBoolean(mark!=null);
                if(mark!=null){out.writeByte(mark.zone.ordinal());out.writeInt(mark.slot);out.writeInt(mark.race);}
            }
            // Antigos leitores esperavam um oráculo. Não revelar mais o fundo.
            out.writeUTF("");
            for(ExeedLaw.State state:g.gifts.sides)state.write(out);
            for(ExeedLaw.Marker m:g.gifts.marks)if(m!=null){out.writeInt(m.until);out.writeBoolean(m.reactive);}
            // A autoridade conserva todos os vínculos. Cada cliente só recebe os seus.
            int visible=0;for(BlankRules.Bond bond:b.bonds)if(bond.owner==viewer)visible++;
            out.writeInt(visible);
            for(BlankRules.Bond bond:b.bonds)if(bond.owner==viewer){
                out.writeInt(bond.owner);out.writeInt(r.id(bond.a));out.writeInt(r.id(bond.b));
            }
            for(BlankRules.Memory m:b.memory)if(m!=null)out.writeInt(m.sealedAt);
            // Public cells only. No sealed card ID, deck seed or private choice.
            for(WorldMap map:g.worlds)map.write(out);
            for(Flight t:history){out.writeByte(t.sourceCell);out.writeByte(t.targetCell);}
            out.flush();return Base64.getEncoder().encodeToString(raw.toByteArray());
        }catch(IOException ex){throw new IllegalStateException(ex);}
    }
    static final class ViewState {
        boolean win; int revision,actor,last,block;
        String action;
        final List<Flight> flights=new ArrayList<>();
        final OnlineEngine room=new OnlineEngine();
        ViewState(String data,int viewer)throws IOException{
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(data)));
            OnlineEngine r=room;MatchRules g=r.game;BlankRules b=g.blank;
            revision=in.readInt();action=in.readUTF();actor=in.readInt();last=in.readInt();block=in.readInt();win=in.readBoolean();r.viewer=viewer;
            g.turn=in.readInt();g.firstPlayer=in.readInt();g.winner=in.readInt();g.phase=Phase.values()[in.readByte()];
            g.turnDrawn=in.readBoolean();int attacker=in.readInt();
            for(int n=in.readInt();n>0;n--)r.cards.add(null);
            for(Player a:g.p){
                a.turns=in.readInt();a.apCount=in.readInt();b.silence[a.owner]=in.readBoolean();b.noAp[a.owner]=in.readBoolean();
                for(Zone z:Zone.values()){
                    for(int n=in.readInt();n>0;n--){
                        if(z==DECK||z==LIFE||(z==HAND||z==MEMORY)&&viewer!=a.owner){
                            Card x=DeckData.make("");x.zone=z;x.controller=a;a.cards.add(x);
                        }else a.cards.add(readCard(in,r,a));
                    }
                }
            }
            g.attacker=r.card(attacker);
            for(int n=in.readInt();n>0;n--)b.used.add(in.readUTF());
            b.seq=in.readInt();for(int n=in.readInt();n>0;n--)b.log.add(in.readUTF());
            if(!b.log.isEmpty())b.news=b.log.get(b.log.size()-1);
            for(int n=in.readInt();n>0;n--)b.shown.add(r.card(in.readInt()));
            int who=in.readInt();
            if(who==viewer){
                String title=in.readUTF();List<String> labels=new ArrayList<>();List<Card> pics=new ArrayList<>();
                for(int n=in.readInt();n>0;n--)labels.add(in.readUTF());
                for(int n=in.readInt();n>0;n--){
                    int id=in.readInt();
                    if(id==-2){Card x=DeckData.make(in.readUTF());x.zone=Zone.values()[in.readByte()];pics.add(x);}
                    else pics.add(r.card(id));
                }
                r.ask(who,title,labels,pics,i->{});
            }else if(who>=0)r.ask(who,"Aguardando adversário",Collections.emptyList(),Collections.emptyList(),i->{});
            if(in.available()>0){
                for(Player a:g.p)if(in.readBoolean()){
                    BlankRules.Memory m=new BlankRules.Memory(r.card(in.readInt()),r.card(in.readInt()),a.top(MEMORY));
                    m.anchor=in.readInt();b.memory[a.owner]=m;
                }
                for(int n=in.readInt();n>0;n--)flights.add(new Flight(in));
                if(in.available()>0){
                    for(Player a:g.p){
                        a.ngnl=in.readBoolean();
                        if(in.readBoolean())g.gifts.marks[a.owner]=new ExeedLaw.Marker(Zone.values()[in.readUnsignedByte()],in.readInt(),in.readInt(),a.turns+1,false);
                    }
                    in.readUTF();
                    if(in.available()>0){
                        for(ExeedLaw.State state:g.gifts.sides)state.read(in);
                        for(int i=0;i<2;i++){
                            ExeedLaw.Marker m=g.gifts.marks[i];
                            if(m!=null)g.gifts.marks[i]=new ExeedLaw.Marker(m.zone,m.slot,m.race,in.readInt(),in.readBoolean());
                        }
                        for(int k=in.readInt();k>0;k--){
                            int owner=in.readInt();b.bonds.add(new BlankRules.Bond(r.card(in.readInt()),r.card(in.readInt()),owner));
                        }
                        if(in.available()>0)for(BlankRules.Memory m:b.memory)if(m!=null)m.sealedAt=in.readInt();
                        if(in.available()>0){
                            for(WorldMap map:g.worlds)map.read(in);
                            for(Flight t:flights){t.sourceCell=in.readByte();t.targetCell=in.readByte();}
                        }
                        b.mark();
                    }
                }
            }
        }
    }
}
