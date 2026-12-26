package com.unionarena.sandbox;

import java.io.*;
import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Autoridade da partida. A semente, decisões e zonas fechadas nunca são serializadas para o rival. */
public final class DuelSession {
    final OnlineEngine engine;
    int revision,actor,last=-1,block=-2;
    String action="";
    public DuelSession(int a,int b,long seed){engine=new OnlineEngine(a,b,seed);}
    public int revision(){return revision;}
    public boolean ended(){return engine.game.winner>=0;}
    public synchronized void accept(int who,int rev,String kind,int... args){
        if(revision!=rev||who<0||who>1)throw new IllegalArgumentException("Revisão");
        int min=0,max=0;
        switch(kind){
            case "PICK":case "EFFECT":case "ATTACK":min=max=1;break;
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
            if(c==null||c.zone==DECK||c.zone==LIFE||!c.controller.cards.contains(c)||c.controller!=engine.game.p[who]&&!(kind.equals("EFFECT")&&c.tet()))throw new IllegalArgumentException();
            if(kind.equals("RAID")&&(args[1]<0||args[1]>=engine.cards.size()||!Player.line(engine.card(args[1]).zone)))throw new IllegalArgumentException();
        }
        if(kind.equals("PICK")&&(args[0]<0||args[0]>=engine.labels.size()||engine.choosing!=who))throw new IllegalArgumentException();
        int collision=-2;
        if(kind.equals("PICK")&&engine.prompt.equals("Escolha quem bloqueia"))collision=engine.id(engine.pictures.get(args[0]));
        engine.apply(who,kind,args);
        actor=who;action=kind;last=use?args[0]:-1;block=collision;revision++;
    }
    private void writeCard(DataOutputStream out,Card c,int viewer)throws IOException{
        out.writeUTF(c.id);out.writeInt(c.uid);out.writeInt(c.original);
        out.writeByte(c.zone.ordinal());out.writeInt(c.slot);out.writeInt(c.lifeOriginSlot);
        out.writeInt(c.bonus);out.writeInt(c.attacksLeft);out.writeInt(c.form);out.writeInt(c.interest);
        out.writeInt(c.rank);out.writeInt(c.expires);out.writeInt(c.loyal);out.writeInt(c.guard);
        out.writeInt(c.pieces0);out.writeInt(c.pieces1);out.writeInt(engine.game.turn==viewer?c.mission:-1);
        int f=0;for(boolean value:new boolean[]{c.rest,c.offer,c.weak,c.strike,c.chain,c.doubleRaid,c.extraGen,c.conditional,c.used,c.noHighBlock,c.impact,c.doubleReactivated,c.doubleUsed,c.moved})
            f=(f<<1)|(value?1:0);
        out.writeInt(f);out.writeInt(c.usedTurn.size());for(String s:c.usedTurn)out.writeUTF(s);
        out.writeInt(c.under.size());for(Card u:c.under)writeCard(out,u,viewer);
    }
    private static Card readCard(DataInputStream in,OnlineEngine r,Player p)throws IOException{
        Card c=DeckData.make(in.readUTF());c.uid=in.readInt();c.original=in.readInt();c.controller=p;
        c.zone=Zone.values()[in.readByte()];c.slot=in.readInt();c.lifeOriginSlot=in.readInt();
        c.bonus=in.readInt();c.attacksLeft=in.readInt();c.form=in.readInt();c.interest=in.readInt();
        c.rank=in.readInt();c.expires=in.readInt();c.loyal=in.readInt();c.guard=in.readInt();
        c.pieces0=in.readInt();c.pieces1=in.readInt();c.mission=in.readInt();
        int f=in.readInt();
        c.rest=(f&8192)!=0;c.offer=(f&4096)!=0;c.weak=(f&2048)!=0;c.strike=(f&1024)!=0;
        c.chain=(f&512)!=0;c.doubleRaid=(f&256)!=0;c.extraGen=(f&128)!=0;c.conditional=(f&64)!=0;
        c.used=(f&32)!=0;c.noHighBlock=(f&16)!=0;c.impact=(f&8)!=0;c.doubleReactivated=(f&4)!=0;
        c.doubleUsed=(f&2)!=0;c.moved=(f&1)!=0;
        for(int k=in.readInt();k>0;k--)c.usedTurn.add(in.readUTF());
        for(int k=in.readInt();k>0;k--)c.under.add(readCard(in,r,p));
        r.ids.put(c,c.uid);r.cards.set(c.uid,c);return c;
    }
    public synchronized String view(int viewer){
        try{
            OnlineEngine r=engine;MatchRules g=r.game;BlankRules b=g.blank;
            ByteArrayOutputStream raw=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(raw);
            out.writeInt(revision);out.writeUTF(action);out.writeInt(actor);out.writeInt(last);out.writeInt(block);
            out.writeInt(g.turn);out.writeInt(g.firstPlayer);out.writeInt(g.winner);out.writeByte(g.phase.ordinal());
            out.writeBoolean(g.turnDrawn);out.writeInt(r.id(g.attacker));out.writeInt(r.cards.size());
            for(Player a:g.p){
                out.writeInt(a.turns);out.writeInt(a.apCount);out.writeBoolean(b.silence[a.owner]);out.writeBoolean(b.noAp[a.owner]);
                for(Zone z:Zone.values()){
                    List<Card> pile=a.in(z);
                    out.writeInt(pile.size());
                    if(z==DECK||z==LIFE||z==HAND&&viewer!=a.owner)continue;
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
            out.flush();return Base64.getEncoder().encodeToString(raw.toByteArray());
        }catch(IOException ex){throw new IllegalStateException(ex);}
    }
    static final class ViewState {
        int revision,actor,last,block;
        String action;
        final OnlineEngine room=new OnlineEngine();
        ViewState(String data,int viewer)throws IOException{
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(data)));
            OnlineEngine r=room;MatchRules g=r.game;BlankRules b=g.blank;
            revision=in.readInt();action=in.readUTF();actor=in.readInt();last=in.readInt();block=in.readInt();
            g.turn=in.readInt();g.firstPlayer=in.readInt();g.winner=in.readInt();g.phase=Phase.values()[in.readByte()];
            g.turnDrawn=in.readBoolean();int attacker=in.readInt();
            for(int n=in.readInt();n>0;n--)r.cards.add(null);
            for(Player a:g.p){
                a.turns=in.readInt();a.apCount=in.readInt();b.silence[a.owner]=in.readBoolean();b.noAp[a.owner]=in.readBoolean();
                for(Zone z:Zone.values()){
                    for(int n=in.readInt();n>0;n--){
                        if(z==DECK||z==LIFE||z==HAND&&viewer!=a.owner){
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
        }
    }
}
