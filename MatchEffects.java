package com.unionarena.sandbox;

import java.util.*;
import java.util.function.Consumer;
import static com.unionarena.sandbox.MatchRules.*;

/** Card-specific resolutions for the two included decks. */
final class MatchEffects {
    interface Decisions {
        boolean automated(int who);
        void chooseEffect(int who,String title,List<Card> cards,boolean optional,Consumer<Card> next);
        void effectOption(int who,String title,String[] options,Consumer<Integer> next);
        boolean noAffinity(Card c);
    }
    final Decisions ui;
    final MatchRules g;
    MatchEffects(Decisions ui,MatchRules g){
        this.ui=ui;this.g=g;g.blank.e=this;g.shunsui.e=this;
        g.onLineMoved=this::moved;
        g.onSidelined=(who,c)->{
            if(!g.blank.silence[who]&&(c.id.equals("official_sao_105") || c.id.equals("official_bleach_051")))
                g.queue.add(who,c.name+" · When Sidelined",done->{
                    if(c.id.equals("official_sao_105"))draw(who,1);else mill(who,2);
                    done.run();
                });
        };
    }
    boolean bot(int who){return ui.automated(who);}
    void enqueuePlay(int who,Card c,Card base) {
        g.shunsui.played(who,c);g.gifts.entry(who,c);
        g.queue.add(who,c.name+" · Ao Entrar em Campo",done->play(who,c,base!=null,done));
        if(base!=null && base.id.equals("official_bleach_083"))
            g.queue.add(who,base.name+" · Raid",done->raidedBase(who,base,c,done));
    }
    void raidPosition(int who,Card c,Card base,Runnable done) {
        if(base.zone!=Zone.ENERGY||!g.blank.allowed(who,c,Zone.FRONT)){done.run();return;}
        ui.effectOption(who,"Posição do Raid",new String[]{"Manter na Energy","Mover para Front"},i->{
            if(i==0){done.run();return;}
            Runnable move=()->{g.p[who].move(c,Zone.FRONT);done.run();};
            if(g.p[who].in(Zone.FRONT).size()<4)move.run();
            else choose(who,"Front cheia · escolha para Remoção",g.blank.front(who),false,old->{
                if(old!=null)g.p[who].move(old,Zone.REMOVAL);move.run();
            });
        });
    }
    void enqueueAttack(int who,Card c) {
        g.shunsui.attack(who,c);
        if(!g.blank.silence[who]&&c.id.equals("official_bleach_103"))
            g.queue.add(who,c.name+" · Ao Atacar",done->{g.gifts.buff(c,1000);done.run();});
    }
    boolean enqueueChoice(int w,Card c,int key){
        AbilityBook row=AbilityBook.find(this,w,c,key);
        if(row==null)return false;
        g.queue.add(w,row.name,done->{
            if(AbilityBook.find(this,w,c,key)==null){done.run();return;}
            if(key>=AbilityBook.GIFT)g.gifts.cast(w,c,done);
            else if(key==AbilityBook.OWN)ownMain(w,c,done);
            else g.blank.resolveMain(w,c,row.name,done);
        });
        return true;
    }
    void discardCost(int w,Card source,Runnable paid,Runnable done){
        choose(w,"Confirmar descarte · escolha 1 carta",g.blank.costs(w),true,x->{
            if(x==null||!ownAbility(w,source)||!g.blank.costs(w).contains(x)){done.run();return;}
            g.gifts.discard(w,x,paid);
        });
    }
    void enqueueMain(int who,Card c) {
        g.queue.add(who,c.name+" · Fase Principal",done->main(who,c,done));
    }
    boolean canActivate(int who,Card c) {
        return g.gifts.canCast(who,c)||ownAbility(who,c);
    }
    boolean ownAbility(int who,Card c){
        if(WdrDeck.owns(c.id))return g.wdr.canActivate(who,c);
        if(g.shunsui.green(c))return g.shunsui.canActivate(who,c);
        if(c.blank())return !g.blank.actions(who,c).isEmpty();
        if(g.turn!=who || g.attacker!=null || c.character()&&g.blank.silence[who] || !field(who).contains(c))return false;
        if(c.id.equals("official_sao_104"))
            return (g.phase==Phase.MAIN || g.phase==Phase.ATTACK) && !c.rest &&
                c.attacksLeft==0 && !c.doubleReactivated &&
                characters(who).stream().anyMatch(x->x.name.equals("Asuna"));
        if(g.phase!=Phase.MAIN)return false;
        switch(c.id) {
            case "official_sao_045":return !c.rest && !c.used;
            case "official_sao_108":return !c.rest && !characters(who).isEmpty();
            case "official_bleach_053":return !c.used && !g.blank.costs(who).isEmpty();
            case "official_bleach_104":return !c.used && g.p[who].in(Zone.SIDELINE).size()>=4;
            default:return false;
        }
    }
    void enqueueTrigger(int who,Card c) {
        g.queue.add(who,c.name+" · Trigger",done->trigger(who,c,()->{
            if(c.zone==Zone.REVEAL)g.p[who].move(c,Zone.SIDELINE);
            done.run();
        }));
    }
    void choose(int who,String title,List<Card> options,boolean optional,Consumer<Card> next) {
        if(options.isEmpty()){next.accept(null);return;}
        if(bot(who)) {
            if(title.equals("Mover personagem para a outra linha")) {
                Player p=g.p[who];Card best=null;double score=0;
                for(Card c:options) {
                    double s=c.zone==Zone.ENERGY && p.in(Zone.FRONT).size()<4 && p.energy()-c.gen>=2
                        ? BotStrategy.board(c) : c.zone==Zone.FRONT && p.energy()<3
                        ? 3-BotStrategy.board(c)*.3 : 0;
                    if(s>score){score=s;best=c;}
                }
                next.accept(best);return;
            }
            if(optional && (title.contains("Topo do deck") ||
                title.contains("Mover personagem") && field(who).size()>=8 ||
                title.contains("Remover carta da Sideline") && (options.isEmpty() || g.p[1-who].in(Zone.FRONT).isEmpty()))) {
                next.accept(null);return;
            }
            Card best=options.get(0);
            boolean cheap=title.contains("Confirmar descarte") || title.contains("Remoção") || title.contains("mão na Sideline") ||
                title.contains("fundo") || title.contains("Devolver personagem à mão") ||
                title.contains("Trocar personagem da Front");
            for(Card c:options) if(cheap?c.visibleBP()<best.visibleBP():c.visibleBP()>best.visibleBP())best=c;
            next.accept(best);return;
        }
        ui.chooseEffect(who,title,options,optional,next);
    }
    List<Card> field(int who) {
        List<Card> a=g.p[who].in(Zone.FRONT);a.addAll(g.p[who].in(Zone.ENERGY));return a;
    }
    List<Card> characters(int who) {
        List<Card> a=field(who);a.removeIf(c->!c.character()||c.tet());return a;
    }
    List<Card> front(int who,int max) {
        List<Card> a=g.p[who].in(Zone.FRONT);a.removeIf(c->!c.character() || c.tet() || c.power()>max);return a;
    }
    void draw(int who,int n){while(n-->0)g.p[who].draw();}
    void mill(int who,int n) {
        Player p=g.p[who];while(n-->0){Card c=p.top(Zone.DECK);if(c!=null)p.move(c,Zone.SIDELINE);}
    }
    void discard(int who,int n,Runnable done) {
        if(n<=0 || g.blank.costs(who).isEmpty()){done.run();return;}
        choose(who,"Coloque uma carta da mão na Sideline",g.blank.costs(who),false,c->{
            if(c==null){done.run();return;}g.gifts.discard(who,c,()->discard(who,n-1,done));
        });
    }
    void buff(int who,int amount,Runnable done) {
        choose(who,"Escolha quem aumentar o BP (+"+amount+")",characters(who),true,c->{if(c!=null)g.gifts.buff(c,amount);done.run();});
    }
    void readyAp(int who,int n) {
        if(g.blank.noAp[who])return;
        int available=3-g.p[who].ap();
        for(Card c:g.p[who].in(Zone.AP))if(c.rest&&available-->0&&n-->0)c.rest=false;
    }
    void peek(int who,int n,boolean bonusDraw,Runnable done) {
        Player p=g.p[who];List<Card> deck=p.in(Zone.DECK);
        List<Card> top=new ArrayList<>();
        for(int i=deck.size()-1;i>=0 && top.size()<n;i--)top.add(deck.get(i));
        if(n>1)peekOrdered(who,top,bonusDraw,false,done);
        else peekNext(who,top,bonusDraw,false,done);
    }
    void peekOrdered(int who,List<Card> remaining,boolean bonusDraw,boolean earned,Runnable done) {
        if(remaining.isEmpty()){if(earned)draw(who,1);done.run();return;}
        choose(who,"Escolha a próxima carta a posicionar",remaining,false,c->{
            if(c==null){done.run();return;}
            remaining.remove(c);
            ui.effectOption(who,c.name,new String[]{"Colocar no topo","Enviar à Sideline"},i->{
                if(i==0) {Player p=g.p[who];p.cards.remove(c);p.cards.add(c);}
                else g.p[who].move(c,Zone.SIDELINE);
                peekOrdered(who,remaining,bonusDraw,earned || (i==1 && bonusDraw && c.energy>=3),done);
            });
        });
    }
    void peekNext(int who,List<Card> top,boolean bonusDraw,boolean drawPending,Runnable done) {
        if(top.isEmpty()){if(drawPending)draw(who,1);done.run();return;}
        Card c=top.remove(0);
        choose(who,"Topo do deck · escolha se deseja enviar "+c.name+" à Sideline",Collections.singletonList(c),true,x->{
            if(x!=null)g.p[who].move(c,Zone.SIDELINE);
            peekNext(who,top,bonusDraw,drawPending || (x!=null && bonusDraw && c.energy>=3),done);
        });
    }
    void play(int who,Card c,boolean raided,Runnable done) {
        if(g.blank.silence[who]&&c.character()&&!c.is("013")){done.run();return;}
        if(WdrDeck.owns(c.id)){g.wdr.play(who,c,done);return;}
        if(c.blank()){g.blank.play(who,c,done);return;}
        if(g.shunsui.green(c)){g.shunsui.play(who,c,done);return;}
        String id=c.id;
        switch(id) {
            case "official_sao_042":
                g.blank.hostile(who,c,"Descanse um personagem adversário de até 3000 BP",3000,true,1,done);return;
            case "official_sao_046": {
                List<Card> a=characters(who);a.removeIf(x->x==c || x.energy>1);
                choose(who,"Devolver personagem à mão",a,false,x->{g.p[who].move(x==null?c:x,Zone.HAND);done.run();});return;
            }
            case "official_sao_047": {
                List<Card> targets=characters(who);targets.remove(c);
                choose(who,"Escolha quem aumentar o BP (+1000)",targets,true,x->{if(x!=null)g.gifts.buff(x,1000);done.run();});return;
            }
            case "official_sao_063":case "official_bleach_066":readyAp(who,2);done.run();return;
            case "official_sao_065":case "official_bleach_064": {
                String name=id.startsWith("official_sao")?"Kirito":"Ichigo Kurosaki";
                boolean strong=field(who).stream().anyMatch(x->x.name.equals(name));
                g.blank.hostile(who,c,"Escolha um personagem adversário para Sideline",strong?5000:3000,false,0,done);return;
            }
            case "official_sao_103":
                moveOther(who,done);return;
            case "official_sao_104":
                swap(who,c,()->{
                    if(field(who).contains(c) && characters(who).stream().anyMatch(x->x.name.equals("Asuna")))
                        c.attacksLeft=1;
                    done.run();
                });return;
            case "official_sao_107":case "official_bleach_053":
                discard(who,id.equals("official_sao_107")?1:2,()->{draw(who,3);done.run();});return;
            case "official_sao_109":
                readyAp(who,1);
                ui.effectOption(who,"Switch · escolha um efeito",new String[]{"Mover personagem","Trocar personagens","Pular"},i->{
                    if(i==0) {
                        moveOther(who,done);
                    } else if(i==1)swap(who,null,done);else done.run();
                });return;
            case "official_bleach_034":case "official_bleach_052":
                discard(who,1,()->{draw(who,1);done.run();});return;
            case "official_bleach_036":mill(who,2);done.run();return;
            case "official_bleach_040":peek(who,1,false,done);return;
            case "official_bleach_041":
                mill(who,2);
                removeSideline(who,c,0,()->done.run());return;
            case "official_bleach_049":
                g.blank.hostile(who,c,"Reduza 500 BP de um personagem adversário",Integer.MAX_VALUE,true,-500,done);return;
            case "official_bleach_050":search(who,done);return;
            case "official_bleach_082":peek(who,2,true,done);return;
            case "official_bleach_083":peek(who,1,false,done);return;
            default:done.run();
        }
    }
    void moveOther(int who,Runnable done) {
        choose(who,"Mover personagem para a outra linha",characters(who),true,c->{
            if(c==null){done.run();return;}
            Zone z=c.zone==Zone.FRONT?Zone.ENERGY:Zone.FRONT;
            Runnable move=()->{g.p[who].move(c,z);done.run();};
            if(g.p[who].in(z).size()<4)move.run();
            else choose(who,"Linha cheia · escolha para Remoção",g.blank.filter(g.p[who].in(z),x->!x.tet()),false,old->{
                if(old==null){done.run();return;}g.p[who].move(old,Zone.REMOVAL);move.run();
            });
        });
    }
    void swap(int who,Card source,Runnable done) {
        List<Card> front=g.p[who].in(Zone.FRONT),energy=g.p[who].in(Zone.ENERGY);
        front.removeIf(x->!x.character() || x==source);energy.removeIf(x->x.tet()||!x.character() || x==source);
        if(front.isEmpty() || energy.isEmpty()){done.run();return;}
        choose(who,"Trocar personagem da Front (opcional)",front,true,a->{
            if(a==null){done.run();return;}
            choose(who,"Escolha o personagem da Energy",energy,false,b->{
                if(b!=null) {
                    Player p=g.p[who];int as=p.slotOf(a),bs=p.slotOf(b);
                    Zone az=a.zone,bz=b.zone;b.usedTurn.remove("fairy:energy");a.zone=bz;b.zone=az;a.slot=bs;b.slot=as;g.onLineMoved.accept(who,a);g.onLineMoved.accept(who,b);
                }
                done.run();
            });
        });
    }
    void moved(int who,Card c) {
        if(g.phase==Phase.MOVEMENT && g.turn==who)return;
        if(c.moved)return;
        if(c.id.equals("official_sao_036") || c.id.equals("official_sao_101")) {
            c.moved=true;
            g.queue.add(who,c.name+" · Movement",done->{
                g.gifts.buff(c,1000);if(c.id.equals("official_sao_101"))c.impact=true;done.run();
            });
        }
    }
    void raidedBase(int who,Card base,Card top,Runnable done) {
        if(!base.id.equals("official_bleach_083")){done.run();return;}
        ui.effectOption(who,"Rukia · ao receber Raid",new String[]{"Olhar o topo","Impedir bloqueio de 4000 BP ou mais"},i->{
            if(i==0)peek(who,1,false,done);
            else {
                List<Card> a=characters(who);a.removeIf(c->!c.name.equals("Rukia Kuchiki"));
                choose(who,"Escolha Rukia",a,true,c->{if(c!=null)c.noHighBlock=true;done.run();});
            }
        });
    }
    void removeSideline(int who,Card src,int count,Runnable done) {
        if(bot(who) && count>=2){removeTarget(who,src,count,done);return;}
        choose(who,"Remover carta da Sideline (opcional)",g.p[who].in(Zone.SIDELINE),true,c->{
            if(c!=null){g.p[who].move(c,Zone.REMOVAL);removeSideline(who,src,count+1,done);return;}
            removeTarget(who,src,count,done);
        });
    }
    void removeTarget(int who,Card src,int count,Runnable done) {
        if(count==0){done.run();return;}
        g.blank.hostile(who,src,"Escolha alvo para reduzir BP (-"+(500*count)+")",Integer.MAX_VALUE,true,-500*count,done);
    }
    void search(int who,Runnable done) {
        Player p=g.p[who];List<Card> deck=p.in(Zone.DECK),top=new ArrayList<>();
        for(int i=deck.size()-1;i>=0 && top.size()<5;i--)top.add(deck.get(i));
        List<Card> valid=new ArrayList<>(top);
        valid.removeIf(c->c.tet()||!c.character() || c.raid() || !ui.noAffinity(c));
        choose(who,"Escolha um personagem válido entre as cinco cartas",valid,true,c->{
            if(c!=null)p.move(c,Zone.HAND);
            List<Card> remaining=new ArrayList<>(top);remaining.remove(c);
            orderBottom(who,remaining,0,()->{if(c!=null)discard(who,1,done);else done.run();});
        });
    }
    void orderBottom(int who,List<Card> remaining,int index,Runnable done) {
        if(remaining.isEmpty()){done.run();return;}
        choose(who,"Escolha a próxima carta do fundo",remaining,false,c->{
            remaining.remove(c);
            Player p=g.p[who];p.cards.remove(c);p.cards.add(index,c);
            orderBottom(who,remaining,index+1,done);
        });
    }
    void main(int who,Card c,Runnable done) {
        if(g.gifts.canCast(who,c)){
            if(bot(who)&&g.gifts.world(who)&&g.gifts.rank(c)==6){g.gifts.cast(who,c,done);return;}
            if(ownAbility(who,c))g.blank.opt(who,"Escolha a habilidade de "+c.name,i->{
                if(i==0)ownMain(who,c,done);else g.gifts.cast(who,c,done);
            },"Efeito do personagem",g.gifts.giftName(who,g.gifts.rank(c)));
            else g.gifts.cast(who,c,done);
            return;
        }
        ownMain(who,c,done);
    }
    void ownMain(int who,Card c,Runnable done){
        if(WdrDeck.owns(c.id)){g.wdr.main(who,c,done);return;}
        if(c.blank()){g.blank.main(who,c,done);return;}
        if(g.shunsui.green(c)){g.shunsui.main(who,c,done);return;}
        if(c.id.equals("official_sao_104") && canActivate(who,c)){
            // Optional table rule: one extra reactivation per turn while Asuna is present.
            c.doubleReactivated=true;c.attacksLeft=1;done.run();return;
        }
        if(!canActivate(who,c)){done.run();return;}
        if(c.id.equals("official_sao_045") && !c.rest && !c.used) {
            c.rest=true;c.extraGen=true;c.used=true;done.run();return;
        }
        if(c.id.equals("official_sao_108") && !c.rest) {
            c.rest=true;buff(who,1000,done);return;
        }
        if(c.id.equals("official_bleach_053") && !c.used) {
            if(g.blank.costs(who).isEmpty()){done.run();return;}
            discardCost(who,c,()->{c.used=true;buff(who,500,done);},done);return;
        }
        if(c.id.equals("official_bleach_104") && !c.used) {
            if(g.p[who].in(Zone.SIDELINE).size()<4){done.run();return;}
            for(int i=0;i<4;i++)g.p[who].move(g.p[who].top(Zone.SIDELINE),Zone.REMOVAL);
            c.used=true;c.impact=true;draw(who,1);done.run();return;
        }
        done.run();
    }
    void trigger(int who,Card c,Runnable done) {
        if(WdrDeck.owns(c.id)&&c.trigger.equals("[Color]")){g.wdr.rest(who,c,Integer.MAX_VALUE,2,done);return;}
        if(g.shunsui.green(c)&&c.trigger.startsWith("[COLOR]")){g.shunsui.color(who,c,done);return;}
        if(c.tet()&&c.zone==Zone.REVEAL){g.intervene(g.p[who],c);done.run();return;}
        if(c.is("013")){g.blank.give(who,1-who,c);done.run();return;}
        if(c.is("006")||c.is("007")){g.blank.getPair(who,c,done);return;}
        String t=c.trigger.toUpperCase(Locale.ROOT);
        if(t.startsWith("[GET]")) {g.p[who].move(c,Zone.HAND);done.run();}
        else if(t.startsWith("[RAID]")) {
            List<Card> bases=characters(who);
            bases.removeIf(x->!x.name.equals(c.name) || x.raid()||!g.blank.allowed(who,c,x.zone));
            if(g.p[who].energy()<g.gifts.energy(who,c) || bases.isEmpty()) {g.p[who].move(c,Zone.HAND);done.run();return;}
            ui.effectOption(who,"Trigger Raid",new String[]{"Adicionar à mão","Realizar Raid"},i->{
                if(i==0){g.p[who].move(c,Zone.HAND);done.run();return;}
                choose(who,"Escolha a base do Raid",bases,false,base->{
                    if(base!=null && g.raidFor(who,c,base,false,true)) {
                        raidPosition(who,c,base,()->{enqueuePlay(who,c,base);done.run();});
                    } else {g.p[who].move(c,Zone.HAND);done.run();}
                });
            });
        }
        else if(t.startsWith("[DRAW]")) {draw(who,1);done.run();}
        else if(t.startsWith("[ACTIVE]")) {
            choose(who,"Ative um personagem",characters(who),false,x->{if(x!=null){x.ready(false);g.gifts.buff(x,3000);}done.run();});
        } else if(t.startsWith("[SPECIAL]")) {
            g.blank.hostile(who,c,"Envie personagem adversário à Sideline",Integer.MAX_VALUE,false,0,done);
        } else if(t.startsWith("[COLOR]")) {
            if(c.id.startsWith("official_sao")) {
                g.blank.hostile(who,c,"Devolva personagem adversário de até 3500 BP",3500,false,2,done);
            } else {
                List<Card> a=g.p[who].in(Zone.SIDELINE);
                a.removeIf(x->!x.character() || x.energy>2 || x.cost!=1);
                choose(who,"Jogue um personagem da Sideline",a,true,x->{
                    if(x==null){done.run();return;}
                    Runnable put=()->{g.p[who].move(x,Zone.FRONT);enqueuePlay(who,x,null);done.run();};
                    if(g.p[who].in(Zone.FRONT).size()<4)put.run();
                    else choose(who,"Front cheia · escolha para Remoção",g.p[who].in(Zone.FRONT),false,old->{
                        if(old!=null)g.p[who].move(old,Zone.REMOVAL);put.run();
                    });
                });
            }
        } else if(t.startsWith("[FINAL]")) {
            if(g.p[who].in(Zone.LIFE).isEmpty()) {
                Card x=g.p[who].top(Zone.DECK);if(x!=null)g.p[who].move(x,Zone.LIFE);
            }done.run();
        } else done.run();
    }
}
