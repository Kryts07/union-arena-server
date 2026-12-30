package com.unionarena.sandbox;

import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
import static com.unionarena.sandbox.MatchRules.Zone.*;

/** Stable action keys. A row is a read-only snapshot, never an authorization. */
final class AbilityBook {
    final int key;
    final String name,window,cost,target,description,blocked,uses;
    AbilityBook(int id,String title,String timing,String price,String aim,String rules,String limit,String reason){
        key=id;name=title;window=timing;cost=price;target=aim;description=rules;blocked=reason;uses=limit;
    }
    boolean enabled(){return blocked.isEmpty();}
    static final int OWN=20,GIFT=30;
    static AbilityBook find(MatchEffects fx,int w,Card c,int key){
        for(AbilityBook r:list(fx,w,c))if(r.key==key&&r.enabled())return r;
        return null;
    }
    static List<AbilityBook> list(MatchEffects fx,int w,Card c){
        MatchRules g=fx.g;
        if(c==null||w<0||w>1||!Player.line(c.zone)||c.controller!=g.p[w]||!g.p[w].cards.contains(c))return Collections.emptyList();
        return new Builder(fx,w,c).rows;
    }
    private static final class Builder {
        final List<AbilityBook> rows=new ArrayList<>();
        final List<String> legal;
        final MatchRules g;
        final Card c;
        final int w;
        final boolean own;
        void row(int key,String name,String cost,String aim,String rules,String limit,String need){
            boolean attack=c.id.equals("official_sao_104");
            boolean ok=key==OWN?own:legal.contains(name);
            String reason=g.turn!=w?"Aguarde seu turno.":g.attacker!=null?"Aguarde o fim do combate.":
                g.phase!=Phase.MAIN&&!(attack&&g.phase==Phase.ATTACK)?"Aguarde a fase principal.":
                !c.tet()&&c.character()&&g.blank.silence[w]?"Habilidades silenciadas.":need;
            rows.add(new AbilityBook(key,name,attack?"Principal ou ataque":"Principal",cost,aim,rules,limit,ok?"":reason));
        }
        String turn(boolean used){return used?"0 restantes neste turno":"1 restante neste turno";}
        Builder(MatchEffects fx,int seat,Card source){
            g=fx.g;c=source;w=seat;
            BlankRules b=g.blank;ExeedLaw l=g.gifts;ShunsuiRules s=g.shunsui;
            legal=b.actions(w,c);own=fx.ownAbility(w,c);
            String free="Sem custo adicional",repeat="Enquanto cumprir as condições",self="Esta carta";
            if(c.is("006")&&!c.elf)row(1,"A Verdadeira Face dos Elfos",free,self,"Sobreponha Fi EX sem mudar a posição ou o estado. Escolha em segredo o BP ilusório.","Uma EX por vez","Exige Fi na Front Line, Disboard aliado e a EX livre.");
            if(c.is("007"))row(2,"Confiança Inabalável","Selar 1 carta da mão","Fi à esquerda e Chlammy na Front Line","Guarde a carta virada para baixo entre as duas. Só você pode consultá-la. O vínculo acompanha esta dupla.","Uma memória por vez","Exige Fi imediatamente à esquerda, uma carta válida e nenhuma outra dupla vinculada.");
            if(b.memory[w]!=null&&b.memory[w].linked(c))row(3,BlankRules.FUTURE,free,"Carta selada","Jogue a memória sem pagar energia ou AP, respeitando as condições próprias da carta.",b.waitTurns(w,false)>0?"Recarga · "+b.waitTurns(w,false)+" turno(s)":"1 disponível nesta janela","Confira a recarga, a vaga e as condições da carta selada.");
            if(c.is("019"))row(4,ExeedLaw.LAND,"1 nativo da mão ao fundo","Raça da carta oferecida","Abra um território da raça oferecida. A partir do próximo turno você pode convertê-lo no quarto Movimento.",turn(l.sides[w].created),"Exige o mundo de Tet, um nativo válido e território ainda disponível.");
            if(c.is("011"))row(5,"Descartar 1 · +1000 BP","1 carta da mão à Sideline",self,"Shiro recebe +1000 BP até o fim do turno.",turn(c.usedTurn.contains("buff")),"Exige Shiro na Front Line, descarte válido e uso disponível.");
            if(c.is("012"))row(6,"Preparação Estratégica","3 cartas da mão","Topo do seu deck","Ordene três cartas. A primeira será a próxima compra. Você pode desfazer a ordem antes de confirmar.",turn(c.usedTurn.contains("stack")),"Exige três cartas válidas e uso disponível.");
            if(c.duo())row(7,"Sacrifício da Rainha","1 personagem da Front Line à Sideline","Até 1 personagem da mão","Jogue sem AP um personagem de custo igual ou menor que o sacrificado. Respeite a energia e as condições de entrada.",turn(c.usedTurn.contains("queen")),"Exige um aliado válido na Front Line e uso disponível.");
            if(c.form==1){
                row(8,"Desafie Minha Existência · 2 Interesse","2 Interesse","Jibril Independente","Inicie um Shiritori pela lealdade de Jibril.",c.interest+" Interesse","São necessários dois pontos de Interesse.");
                row(9,"Prever o topo adversário",free,"Topo do deck rival","Declare o tipo antes de revelar. Se acertar, ganhe 1 Interesse. Na Front Line, Jibril poderá bloquear com 5000 BP no próximo turno rival.",turn(c.usedTurn.contains("predict")),"Exige deck rival com cartas e uso disponível.");
            }
            if(c.form==3)row(10,"Heaven’s Strike",free,"Demais personagens das duas Front Lines","Tente retirá-los do campo. Ao fim do turno, envie Jibril à Sideline e materialize sua versão de 500 BP se disponível.",b.unused(c,"strike")?"1 por partida":"0 restantes","Uso já gasto.");
            if(c.tet()){
                row(11,ExeedLaw.WORLD,free,"Seu campo","Transforme o tabuleiro e desperte as dádivas raciais. O outro jogador recebe a versão reduzida.",l.sides[w].world?"Ativo":"1 por partida","Mundo já ativado ou Tet aposentado.");
                row(12,ExeedLaw.FOUR,"Converter território ou reunir 3 raças","Uma raça elegível","A partir do turno seguinte à transformação, escolha a raça do quarto Movimento.",l.sides[w].acquired?"0 restantes":"1 por partida","Exige mundo ativo desde o turno anterior, território conversível ou três raças e Movimentos disponíveis.");
                row(13,"Pacto Inquebrável",free,"1 aliado e 1 rival em qualquer linha","Vincule os dois personagens em segredo. A saída de um leva o outro à Sideline.",turn(c.usedTurn.contains("pact")),"Exige Tet na Energy Line, dois alvos válidos e nenhum pacto ativo.");
                row(14,ExeedLaw.RECALL,free,"Posição marcada","Use a marca de destino para trazer uma carta elegível do deck.",repeat,"Exige marca pronta e destino válido.");
            }
            if(c.id.equals("WDR-015"))row(OWN,"Auswählen · Seleção Sagrada","2 Stern da Sideline para Removal","Este Yhwach ou até 1 rival da Front Line","Ascensão concede +1000 BP e Damage 2. Extermínio envia à Sideline um rival de até 3000 BP ou até 4000 BP em Rest.",turn(!g.wdr.available(w,"aus")),"Exige Front Line, dois Stern na Sideline e uso compartilhado disponível.");
            if(c.id.equals("WDR-006"))row(OWN,"Silbern · Palácio Imperial","Rest e 1 Stern da mão à Sideline","Até 1 Stern do topo",c.effect,turn(c.used),"Exige Site Active na Energy Line, Stern na mão, deck e uso disponível.");
            switch(c.id){
                case "official_sao_045":row(OWN,"Gerar energia","Colocar Pina em Rest",self,"Gere 1 energia adicional neste turno.",turn(c.used),"Pina precisa estar Active e ter uso disponível.");break;
                case "official_sao_108":row(OWN,"Apoio · +1000 BP","Colocar esta carta em Rest","1 personagem aliado","Conceda +1000 BP até o fim do turno.",repeat,"Exige esta carta Active e alvo válido.");break;
                case "official_sao_104":row(OWN,"Reativar Double Attack",free,self,"Com Asuna em campo, habilite mais um ataque de Kirito.",turn(c.doubleReactivated),"Exige Asuna, Kirito Active sem ataques extras e uso disponível.");break;
                case "official_bleach_053":row(OWN,"Reforço · +500 BP","1 descarte","1 personagem aliado","Conceda +500 BP até o fim do turno.",turn(c.used),"Exige descarte válido e uso disponível.");break;
                case "official_bleach_104":row(OWN,"Impact e compra","4 cartas da Sideline para Removal",self,"Ganhe Impact e compre 1 carta.",turn(c.used),"Exige quatro cartas na Sideline e uso disponível.");break;
            }
            if(s.aizen(c))row(OWN,"Avanço de Aizen","Colocar 2 aliados Active em Rest","Dois personagens da Front Line","Mova Aizen da Energy Line para a Front Line. Os dois custos são aplicados juntos.",repeat,"Exige Aizen na Energy Line, vaga na Front Line e dois aliados Active.");
            if(s.step(c))row(OWN,"Retornar a Active",free,self,"Após Shinken Hakkyoken, coloque Nanao em Active.",turn(c.usedTurn.contains("nanao")),"Exige Nanao em Rest, Shinken Hakkyoken e uso disponível.");
            if(s.is(c,"BLC-4-068"))row(OWN,"Reerguer Shunsui","1 AP","Shunsui e até 1 rival na Front Line","Coloque Shunsui em Active. Depois, você pode colocar o rival em Rest.",turn(c.usedTurn.contains("shunsui")),"Exige Front Line, Rest, 1 AP e uso disponível.");
            if(s.is(c,"BLC-4-076"))row(OWN,"Katen","Rest e enviar o Site à Sideline","Até 1 Shunsui verde da Sideline","Jogue na Energy Line em Active um Shunsui sem Raid de até 2 energias.","Consome o Site","Exige Site Active na Energy Line.");
            if(s.is(c,"BLC-4-077"))row(OWN,"Kyokotsu","Rest e enviar o Site à Sideline","Até 1 carta sua e até 1 personagem aliado","Coloque a carta em Active. Depois, conceda +1000 BP ao personagem neste turno.","Consome o Site","Exige Site Active na Energy Line.");
            int n=l.rank(c);
            if(n>=2&&n<=16&&c.character()&&!c.tet()&&(l.world(w)||l.world(1-w))){
                boolean manual=n==3||n==6||n==13||n==16;
                String detail=l.describe(c);
                rows.add(new AbilityBook(GIFT+n,l.giftName(w,n),manual?"Principal":"Reação","Dádiva racial","Exeed "+n,detail,l.live(w,n)?"1 dádiva disponível":"Indisponível",l.canCast(w,c)?"":manual?"Veja as condições acima.":"Oferecida na janela do efeito."));
            }
        }
    }
}
