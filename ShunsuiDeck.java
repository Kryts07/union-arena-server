package com.unionarena.sandbox;

import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;

/** Green BLEACH list. IDs retain the complete card number, including the set. */
final class ShunsuiDeck {
    static final String[] IDS={"BLC-4-064","BLC-4-066","BLC-4-067","BLC-3-007","BLC-4-060",
        "BLC-4-065","BLC-4-068","BLC-4-069","BLC-4-079","BLC-4-080","BLC-4-081","BLC-4-076","BLC-4-077"};
    static final int[] COUNTS={4,4,4,4,4,4,4,4,2,4,4,4,4};
    static final String[] NAMES={"Nanao Ise","Retsu Unohana","Shunsui Kyoraku","Shunsui Kyoraku",
        "Sosuke Aizen","Nanao Ise","Shunsui Kyoraku","Shunsui Kyoraku","Shinken Hakkyoken","Bankai",
        "Katenkyokotsu Karamatsu Shinju","Katen","Kyokotsu"};
    static final String[] TYPES={"Character","Character","Character","Character","Character","Character",
        "Character","Character","Event","Event","Event","Site","Site"};
    static final int[] ENERGY={0,0,1,2,3,3,4,5,3,3,4,0,3};
    static final int[] BP={1000,1500,1500,3000,4000,2500,4000,4000,0,0,0,0,0};
    static final int[] GEN={1,1,1,1,3,2,1,1,0,0,0,1,2};
    static final String[] EFFECT={
        "[Ao Entrar em Campo] Consulte as 3 cartas do topo do seu deck. Revele até 1 Evento ou Site verde e adicione à mão. Coloque as demais no fundo em qualquer ordem. Se adicionou uma carta, envie 1 carta da mão à Sideline.",
        "[Ao Entrar em Campo] Você pode enviar 1 carta da mão à Sideline. Se fizer isso, olhe o topo, coloque a carta no topo ou no fundo e compre 1 carta.",
        "[Ao Entrar em Campo] Consulte as 3 cartas do topo do seu deck. Envie até 1 à Sideline e recoloque as demais no topo na ordem desejada.",
        "[Ao Entrar em Campo] Consulte as 3 cartas do topo do seu deck. Revele até 1 com a afinidade 13 Divisões da Guarda da Corte e adicione à mão. Coloque as demais no fundo em qualquer ordem. Se adicionou uma carta, envie 1 carta da mão à Sideline.",
        "Não pode ser jogado diretamente na Front Line. Só pode ir para lá por habilidade.\n[Ao Entrar em Campo] Mova até 1 outro personagem seu de uma linha para a outra.\n[Fase Principal] Na Energy Line, coloque 2 personagens Active da Front Line em Rest para mover Aizen à Front Line.\n[Ao Atacar] Compre 1 carta.",
        "[Recuo] Pode se mover da Front Line para a Energy Line na fase de movimento.\nNo seu turno, se Shunsui Kyoraku estiver na Energy Line, ganha 1500 BP.\n[Fase Principal] [Uma vez por turno] Se usou Shinken Hakkyoken neste turno, coloque esta carta em Active.",
        "[Anular Impact] O Impact do personagem em batalha com este é anulado durante a batalha.\n[Fase Principal] Na Front Line, se estiver em Rest, pague 1 AP para colocar esta carta em Active e colocar até 1 personagem da Front Line adversária em Rest. Uma vez por turno.",
        "[Raid] <Shunsui Kyoraku> Coloque esta carta em Active. Você pode movê-la para a Front Line.\nAo final do ataque, se houver pelo menos 4 nomes distintos de Eventos e Sites verdes na sua Sideline, você pode trocar a posição desta carta com a de 1 personagem da sua Energy Line.\n[Ao Entrar em Campo] Reduza em 1 AP o custo da próxima carta Katenkyokotsu Karamatsu Shinju usada da mão neste turno.",
        "Escolha comprar 1 carta ou dar +3000 BP e Impact (1) a até 1 Nanao Ise até o fim do turno. Depois, você pode colocar um Shunsui Kyoraku ou Nanao Ise Active em Rest para colocar 1 AP em Active.",
        "Coloque até 2 dos seus AP em Active.",
        "Só pode ser usado se Shunsui Kyoraku estiver no seu campo. Envie 1 personagem de até 5000 BP da Front Line adversária à Sideline. Coloque até 1 Katen ou Kyokotsu da sua Energy Line em Active.",
        "[Fase Principal] Coloque este Site em Rest e envie-o à Sideline para jogar até 1 Shunsui Kyoraku verde de até 2 energias da Sideline na Energy Line em Active.",
        "[Ao Entrar em Campo] Adicione à mão até 1 Shinken Hakkyoken da sua Sideline.\n[Fase Principal] Coloque este Site em Rest e envie-o à Sideline. Coloque até 1 carta sua em Active e dê +1000 BP a até 1 personagem seu até o fim do turno."
    };
    static final String[] TRIGGER={"-","[Active] Escolha 1 personagem seu, coloque-o em Active e dê +3000 BP até o fim do turno.",
        "[Draw] Compre 1 carta.","[Draw] Compre 1 carta.","[Get] Adicione esta carta à mão.",
        "[COLOR] Jogue 1 personagem verde de até 2 energias e 1 AP da mão em Active no seu campo.",
        "[Active] Escolha 1 personagem seu, coloque-o em Active e dê +3000 BP até o fim do turno.",
        "[Raid] Adicione esta carta à mão ou faça Raid se tiver a energia necessária.","-",
        "[FINAL] Se estiver com 0 vidas, coloque a carta do topo do deck na Life Line.",
        "[SPECIAL] Escolha 1 personagem na Front Line adversária e envie-o à Sideline.",
        "[Active] Escolha 1 personagem seu, coloque-o em Active e dê +3000 BP até o fim do turno.",
        "[Draw] Compre 1 carta."};
    static boolean owns(String id){return id.startsWith("green_BLC-");}
    static Card make(String id){
        String code=id.substring("green_".length());
        for(int i=0;i<IDS.length;i++)if(IDS[i].equals(code)){
            return new Card(id,NAMES[i],TYPES[i],ENERGY[i],1,BP[i],GEN[i],EFFECT[i],TRIGGER[i]);
        }
        throw new IllegalArgumentException(id);
    }
    static List<Card> deck(){
        List<Card> out=new ArrayList<>();
        for(int i=0;i<IDS.length;i++)for(int n=0;n<COUNTS[i];n++)out.add(make("green_"+IDS[i]));
        for(int n=0;n<3;n++){Card ap=DeckData.make("official_bleach_AP01");ap.zone=Zone.AP;ap.rest=true;out.add(ap);}
        return out;
    }
    static String portraitCode(String id){
        if(id==null || !id.startsWith("green_"))return null;
        for(int i=0;i<8;i++)if(id.length()==IDS[i].length()+6&&id.regionMatches(6,IDS[i],0,IDS[i].length()))
            return (i==3?"UE01NC/":"UEX08BT/")+IDS[i];
        return null;
    }
    static int rank(int energy,boolean raid){
        int[] normal={16,15,13,11,8,7,5,3,2},raided={15,14,12,10,7,6,4,2,2};
        return (raid?raided:normal)[Math.min(8,Math.max(0,energy))];
    }
    private ShunsuiDeck(){}
}
