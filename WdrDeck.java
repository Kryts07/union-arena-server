package com.unionarena.sandbox;

import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;

/** WDR-005-ALT differs in artwork only. Gameplay, limits and portrait use Card.code(). */
final class WdrDeck {
    static final String TITLE="Bleach — Wandenreich";
    static final String[] ids={"015","025","004","005","020","033","019","035","034","021","002","009","003","026","027","006"};
    static final int[] copies={3,4,4,3,4,2,4,2,4,2,4,2,2,4,4,2};
    static boolean owns(String id){return id!=null&&id.startsWith("WDR-");}
    static boolean stern(Card c){return c!=null&&owns(c.id)&&c.character();}
    static String portrait(String id){return "WDR/hologramas/"+("WDR-005-ALT".equals(id)?"WDR-005":id)+".png";}
    static String rarity(Card c){
        switch(c.code()){
            case "WDR-015":case "WDR-025":case "WDR-004":case "WDR-005":case "WDR-026":return "SR ★★";
            case "WDR-019":case "WDR-020":case "WDR-034":return "C";
            case "WDR-035":case "WDR-021":case "WDR-002":case "WDR-027":return "U";
            default:return "R";
        }
    }
    private static Card unit(String id,String name,int energy,int bp,int gen,String effect,String trigger){
        if(trigger.equals("[Raid]"))effect="[Raid] <"+name+"> · Entre em Active. Pode mover para a Front Line.\n"+effect;
        return new Card(id,name,"Character",energy,1,bp,gen,effect,trigger);
    }
    static Card make(String id){
        String y="Yhwach",j="Jugram Haschwalth",u="Uryū Ishida",a="Askin Nakk Le Vaar";
        switch(id){
            case "WDR-015":return unit(id,y,5,4000,1,"The Almighty · Ao entrar, consulte as 4 cartas do topo. Adicione até 1 à mão e reordene as demais no topo.\nAuswählen — Seleção Sagrada · Principal, Front Line, 1 vez por turno entre todos os Yhwach. Envie 2 personagens Stern Ritters da sua Sideline à Removal. Extermínio envia até 1 rival da Front Line de até 3000 BP (4000 em Rest) à Sideline. Ascensão concede +1000 BP e Damage 2 a este Yhwach até o fim do turno.","[Raid]");
            case "WDR-025":return unit(id,j,4,4000,1,"The Balance · Balança da Fortuna · Ao entrar, uma vez por turno entre cópias, pode revelar da mão 1 Stern amarelo sem Raid de até 2 energias e 1 AP. O adversário decide entre Fortuna (ele compra 1 e você joga o revelado em Rest) e Infortúnio (você compra 2, descarta 1 e pode colocar em Rest 1 rival da Front Line de até 4000 BP). Sem revelação, aplique Infortúnio.\nNa Front Line ao fim do seu ataque, com Yhwach em Rest na Front Line, consulte o topo 3. Deixe até 1 no topo e ordene o restante no fundo. Uma vez por turno entre cópias.","[Raid]");
            case "WDR-004":return unit(id,u,4,4000,1,"The Antithesis · Ao entrar, coloque até 1 personagem adversário da Front Line em Rest. Na Front Line durante o turno rival, escolha uma reversão por turno entre todas as cópias.\nPerda · Quando outro Stern em Raid for à Sideline por batalha ou habilidade rival, descarte 2 para enviar 1 Raid da Front Line inimiga à Sideline.\nDano · Após o dano de ataque e os Triggers, se ainda tiver vida, descarte 1 para colocar até 1 rival da Front Line em Rest.","[Raid]");
            case "WDR-005":case "WDR-005-ALT":return unit(id,a,4,4000,1,"The Deathdealing · Ao entrar, escolha até 1 personagem rival da Front Line. Todos naquela linha com o mesmo BP original perdem 1000 BP até o fim do turno. Se o escolhido já estiver em Rest, somente ele perde mais 500 BP.","[Raid]");
            case "WDR-020":return unit(id,y,0,1500,1,"O Nascimento do Imperador · Ao entrar, olhe a carta do topo e coloque-a no topo ou no fundo.","[Get]");
            case "WDR-033":return unit(id,y,3,3000,2,"Visão do Futuro · Ao entrar, olhe as 2 primeiras cartas. Deixe 1 no topo e coloque a outra no fundo. Com só 1 carta, escolha o destino.","[Color]");
            case "WDR-019":return unit(id,a,0,1500,1,"Adaptação Inicial · Ao entrar, compre 1 carta e envie 1 carta da mão à Sideline.","[Draw]");
            case "WDR-035":return unit(id,a,2,2500,1,"Cálculo da Dose · Ao entrar, consulte as 3 primeiras cartas. Pode revelar e adicionar à mão 1 Stern de 4 ou mais energias se enviar outra carta da mão de até 3 energias à Sideline. Ordene as restantes no fundo.","-");
            case "WDR-034":return unit(id,u,0,1500,1,"A Escolha do Sucessor · Ao entrar, pode revelar e colocar no fundo 1 carta da mão de 4 ou mais energias. Se fizer isso, compre 1.","[Get]");
            case "WDR-021":return unit(id,u,2,2500,1,"The Antithesis · Inversão de Posições · Ao entrar, pode trocar um Stern da Front Line com outro da Energy Line. Ambos sem Raid e de até 2 energias. Preserve Active e Rest.","[Draw]");
            case "WDR-002":return unit(id,j,1,2500,1,"A Balança Desperta · Ao entrar, se tiver menos cartas na mão que o oponente, compre 1 e coloque 1 da mão no fundo.","[Get]");
            case "WDR-009":return unit(id,j,3,2500,2,"Sucessor Imperial · Ao entrar, com Yhwach em campo ou menos cartas na mão que o rival, compre 2 e descarte 1.","[Get]");
            case "WDR-003":return unit(id,"Quilge Opie",3,2500,2,"The Jail · Ao entrar, com 3 ou mais Stern na Sideline, coloque até 1 rival da Front Line de até 2500 BP em Rest. Ele não passa a Active na próxima fase de ativação adversária.","[Color]");
            case "WDR-026":return new Card(id,"Medallion","Event",4,1,0,0,"Roubo de Bankai · Escolha um modo na Front Line rival. A — envie apenas o topo de até 1 Raid à Sideline e preserve a base no estado anterior. B — envie até 1 personagem de até 3000 BP à Sideline.","[Special]");
            case "WDR-027":return new Card(id,"Schatten Bereich","Event",3,1,0,0,"O Domínio das Sombras · Após pagar o custo, coloque até 2 dos seus AP em Rest de volta em Active.","[Final]");
            case "WDR-006":return new Card(id,"Silbern","Site",2,1,0,1,"Palácio Imperial · Principal, uma vez por turno por Site. Coloque o Site em Rest e envie 1 Stern da mão à Sideline. Consulte as 4 cartas do topo, revele até 1 Stern e adicione-o à mão. Ordene as restantes no fundo.","-");
            default:throw new IllegalArgumentException(id);
        }
    }
    static String trigger(Card c){
        switch(c.trigger){
            case "[Raid]":return "Adicione à mão ou faça Raid com energia e base válidas.";
            case "[Draw]":return "Compre 1 carta.";
            case "[Get]":return "Adicione esta carta à mão.";
            case "[Color]":return "Coloque 1 rival da Front Line em Rest. Na próxima vez que passaria a Active, ele permanece em Rest.";
            case "[Final]":return "Se não tiver mais vidas, coloque a carta do topo na Life Area.";
            case "[Special]":return "Envie 1 personagem rival da Front Line à Sideline, sem limite de BP.";
            default:return "";
        }
    }
    static List<Card> deck(){
        List<Card> cards=new ArrayList<>(53);
        for(int i=0;i<ids.length;i++)for(int k=0;k<copies[i];k++)
            cards.add(make("WDR-"+ids[i]+(ids[i].equals("005")&&k==2?"-ALT":"")));
        for(int i=0;i<3;i++){
            Card ap=DeckData.make("official_bleach_AP01");ap.zone=Zone.AP;ap.rest=true;cards.add(ap);
        }
        return cards;
    }
}
