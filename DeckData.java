package com.unionarena.sandbox;
import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
// Gerado por tools/import-blank.cjs para o app e para o servidor.
final class DeckData {
static final String[] names={"Sword Art Online","BLEACH — Ichigo & Rukia","No Game No Life","Bleach — Shunsui & Aizen",WdrDeck.TITLE};
 static final String[] races={"","Old Deus","Phantasma","Elemental","Dragonia","Gigant","Flügel","Elf","Dwarf","Fairy","Ex-Machina","Demonia","Dhampir","Lunamana","Werebeast","Siren","Imanity"};
 static final Set<String> plain=new HashSet<>(Arrays.asList("official_sao_063","official_sao_065","official_sao_108","official_sao_109","official_sao_AP01","official_bleach_034","official_bleach_036","official_bleach_037","official_bleach_039","official_bleach_040","official_bleach_041","official_bleach_064","official_bleach_066","official_bleach_103","official_bleach_104","official_bleach_050","official_bleach_082","official_bleach_AP01","NGNL01-017","NGNL01-018","NGNL01-019","NGNL01-021","NGNL01-023","NGNL01-AP01","NGNL01-013D","NGNL01-019EX"));
static final List<String> EXTRA=Collections.unmodifiableList(Arrays.asList("NGNL01-013A","NGNL01-013B","NGNL01-013C","NGNL01-013D","NGNL01-006A","NGNL01-007A","NGNL01-019EX"));
 static boolean extra(String id){
    return id!=null&&id.startsWith("NGNL01-")&&(EXTRA.contains(id)||id.startsWith("NGNL01-015EX")||id.startsWith("NGNL01-019EX"));
 }
 static boolean extra(Card c){return extra(c.id)||c.type.startsWith("EX");}
 static List<Card> legalList(List<Card> supplied){
    if(supplied.stream().noneMatch(DeckData::extra))return supplied;
    if(supplied.stream().anyMatch(c->c.blank()&&!extra(c)))return deck(2);
    List<Card> clean=new ArrayList<>(supplied);clean.removeIf(DeckData::extra);return clean;
 }
static Card make(String id){
 if(WdrDeck.owns(id))return WdrDeck.make(id);
 if(ShunsuiDeck.owns(id))return ShunsuiDeck.make(id);
 switch(id){
 case "official_sao_036":return new Card(id,"Asuna","Character",2,1,3000,1,"[Once Per Turn] When this character moves outside of your movement phase, it gains 1000 BP until the end of the turn.","-");
 case "official_sao_038":return new Card(id,"Agil","Character",1,1,2500,1,"[Double Block] (When this character blocks for the first time this turn, switch it to active.)","-");
 case "official_sao_039":return new Card(id,"Kirito","Character",0,1,1500,1,"-","[Get]Add this card to your hand.");
 case "official_sao_042":return new Card(id,"Klein","Character",2,1,2000,1,"[When Played] Choose up to one character with 3000 or less BP on your opponent's front line and switch it to resting.","[Active]Choose one character on your field and switch it to active. It gains 3000 BP until the end of the turn.");
 case "official_sao_045":return new Card(id,"Pina","Character",0,1,1000,1,"[Activate: Main] [Switch to Resting] [Once Per Turn] This character gains [Blue] energy generation until the end of the turn. At the end of the main phase, sideline this character.","-");
 case "official_sao_046":return new Card(id,"Yui","Character",1,1,1500,2,"[When Played] Return one other character on your field with 1 or less required energy to your hand. If you cannot, return this character to your hand.","-");
 case "official_sao_047":return new Card(id,"Lisbeth","Character",0,1,1000,1,"[When Played] Choose up to one other character on your field. It gains 1000 BP until the end of the turn.","-");
 case "official_sao_063":return new Card(id,"Asuna's Sandwich","Event",3,1,0,0,"Choose up to two of your AP cards and switch them to active.","[FINAL]If you have 0 life, place the top card of your deck into your life area.");
 case "official_sao_065":return new Card(id,"Starburst Stream","Event",4,1,0,0,"Choose one character with {3000 or less BP} on your opponent's front line and sideline it. If <Kirito> is on your field, {5000 or less BP} instead.","[SPECIAL]Choose one character on your opponent's front line and sideline it.");
 case "official_sao_101":return new Card(id,"Asuna","Character",4,1,4000,1,"[Once Per Turn] When this character moves outside of your movement phase, it gains 1000 BP and [Impact (1)] (When this character attacks and wins a battle, deal 1 damage to your opponent) until the end of the turn.","[Active]Choose one character on your field and switch it to active. It gains 3000 BP until the end of the turn.");
 case "official_sao_102":return new Card(id,"Agil","Character",3,1,3000,2,"-","[Active]Choose one character on your field and switch it to active. It gains 3000 BP until the end of the turn.");
 case "official_sao_103":return new Card(id,"Kirito","Character",3,1,3000,2,"[When Played] Choose up to one character on your field and move it to the other line.","[COLOR]Choose one character with 3500 or less BP on your opponent's front line and return it to their hand.");
 case "official_sao_104":return new Card(id,"Kirito","Character",4,1,4000,1,"[Raid] <Kirito> Switch to active. May move to the front line.\n[When Played] You may choose one other character on both your front line and energy line and swap them. If <Asuna> is on your field, this character gains [Double Attack] (When this character attacks for the first time this turn, switch it to active) until the end of the turn.","[Raid]Add this card to your hand, or if you have the required energy, perform Raid with it.");
 case "official_sao_105":return new Card(id,"Sachi","Character",1,1,2000,1,"[When Sidelined] Draw a card.","-");
 case "official_sao_106":return new Card(id,"Silica","Character",0,1,2000,1,"-","-");
 case "official_sao_107":return new Card(id,"Lisbeth","Character",3,2,2000,2,"[When Played] Draw three cards, then place one card from your hand into your sideline.","[Draw]Draw a card.");
 case "official_sao_108":return new Card(id,"Lisbeth's Smith Shop","Site",2,1,0,1,"Play this site set to active onto your field.\n[Activate: Main] [Switch to Resting] Choose one character on your field. It gains 1000 BP until the end of the turn.","[Get]Add this card to your hand.");
 case "official_sao_109":return new Card(id,"Switch","Event",2,1,0,0,"Choose up to one of your AP cards and switch it to active. Choose one of the following:\n・Choose up to one character on your field and move it to the other line.\n・You may choose one character on both your front line and energy line and swap them.","[Draw]Draw a card.");
 case "official_sao_AP01":return new Card(id,"Action Point Card(Sword Art Online)","Action Point",0,0,0,0,"","");
 case "official_bleach_034":return new Card(id,"Uryu Ishida","Character",0,1,1500,1,"[When Played] Draw a card, then place one card from your hand into your sideline.","[Draw]Draw a card.");
 case "official_bleach_036":return new Card(id,"Orihime Inoue","Character",2,1,3000,1,"[When Played] Place the top two cards of your deck into your sideline.","[Active]Choose one character on your field and switch it to active. It gains 3000 BP until the end of the turn.");
 case "official_bleach_037":return new Card(id,"Kisuke Urahara","Character",2,1,2500,1,"If this character is active, it gains [Purple] energy generation.","-");
 case "official_bleach_039":return new Card(id,"Ichigo Kurosaki","Character",0,1,1500,1,"-","[Get]Add this card to your hand.");
 case "official_bleach_040":return new Card(id,"Ichigo Kurosaki","Character",1,1,2500,1,"[When Played] Look at the top card of your deck, then place it on the top of your deck or into your sideline.","[COLOR]Play one purple character card with 2 or less required energy and 1 AP cost from your sideline set to active onto your front line.");
 case "official_bleach_041":return new Card(id,"Ichigo Kurosaki","Character",5,1,4000,1,"[Raid] <Ichigo Kurosaki> Switch to active. May move to the front line.\n[When Played] Place the top two cards of your deck into your sideline. Place any number of cards from your sideline into your removal area. If you do, choose up to one character on your opponent's front line. For each card placed into your removal area with this ability, it loses 500 BP until the end of the turn.","[Raid]Add this card to your hand, or if you have the required energy, perform Raid with it.");
 case "official_bleach_049":return new Card(id,"Byakuya Kuchiki","Character",3,1,3000,2,"[When Played] Choose up to one character on your opponent's front line. It loses 500 BP until the end of the turn.","[COLOR]Play one purple character card with 2 or less required energy and 1 AP cost from your sideline set to active onto your front line.");
 case "official_bleach_051":return new Card(id,"Rukia Kuchiki","Character",0,1,1500,1,"[When Sidelined] Place the top two cards of your deck into your sideline.","[Draw]Draw a card.");
 case "official_bleach_053":return new Card(id,"Rukia Kuchiki","Character",4,1,4000,1,"[Raid] <Rukia Kuchiki> Switch to active. May move to the front line.\n[When Played] Draw three cards, then place two cards from your hand into your sideline.\n[Activate: Main] [Place 1 Card From Hand Into Sideline] [Once Per Turn] Choose up to one character on your field. It gains 500 BP until the end of the turn.","[Raid]Add this card to your hand, or if you have the required energy, perform Raid with it.");
 case "official_bleach_064":return new Card(id,"Getsugatensho","Event",4,1,0,0,"Choose one character with {3000 or less BP} on your opponent's front line and sideline it. If <Ichigo Kurosaki> is on your field, {5000 or less BP} instead.","[SPECIAL]Choose one character on your opponent's front line and sideline it.");
 case "official_bleach_066":return new Card(id,"Bankai","Event",3,1,0,0,"Choose up to two of your AP cards and switch them to active.","[FINAL]If you have 0 life, place the top card of your deck into your life area.");
 case "official_bleach_103":return new Card(id,"Ichigo Kurosaki","Character",3,1,3000,2,"[When Attacking] This character gains 1000 BP until the end of the turn.","-");
 case "official_bleach_104":return new Card(id,"Ichigo Kurosaki","Character",4,1,4000,1,"[Raid] <Ichigo Kurosaki> Switch to active. May move to the front line.\n[Activate: Main] [Once Per Turn] Place four cards from your sideline into your removal area. If you do, draw a card and give this character [Impact (1)] (When this character attacks and wins a battle, deal 1 damage to your opponent) until the end of the turn.","[Raid]Add this card to your hand, or if you have the required energy, perform Raid with it.");
 case "official_bleach_050":return new Card(id,"Kisuke Urahara","Character",3,1,2500,2,"[When Played] Look at the top five cards of your deck. Reveal up to one character card without [Raid] and with no affinities and add it to your hand. Place the remaining cards on the bottom of your deck in any order. If you added a card to your hand, place one card from your hand into your sideline.","[Draw]Draw a card.");
 case "official_bleach_052":return new Card(id,"Renji Abarai","Character",1,1,2500,1,"[When Played] Draw a card, then place one card from your hand into your sideline.","-");
 case "official_bleach_054":return new Card(id,"Rukia Kuchiki","Character",2,1,3000,1,"[During Your Turn] If you have placed a card from your hand into your sideline this turn, this character gains 500 BP.","[Active]Choose one character on your field and switch it to active. It gains 3000 BP until the end of the turn.");
 case "official_bleach_082":return new Card(id,"Ichigo Kurosaki","Character",3,1,2500,2,"[When Played] Look at the top two cards of your deck. Place any number of them on the top of your deck in any order, then place any remaining cards into your sideline. If you place a card with 3 or more required energy into your sideline with this ability, draw a card.","[Get]Add this card to your hand.");
 case "official_bleach_083":return new Card(id,"Rukia Kuchiki","Character",2,1,2500,1,"If you have no cards on your field, reduce this card's required energy by [Purple×2] while in your hand.\nWhen this character is Raided, choose one of the following. (Resolve the Raided character's [When Played] abilities and this ability in any order.)\n・Look at the top card of your deck, then place it on the top of your deck or into your sideline.\n・Choose up to one <Rukia Kuchiki> card on your field. It gains \"This character cannot be blocked by a character with 4000 or more BP\" until the end of the turn.\n[When Played] Look at the top card of your deck, then place it on the top of your deck or into your sideline.","-");
 case "official_bleach_AP01":return new Card(id,"Action Point Card(BLEACH: Thousand-Year Blood War)","Action Point",0,0,0,0,"","");
 case "NGNL01-001":return new Card(id,"Shiro","Character",0,1,1500,1,"【Ao Entrar em Campo】Olhe a carta do topo do seu deck. Você pode colocá-la no fundo do seu deck.","[Get] Adicione esta carta à sua mão.");
 case "NGNL01-002":return new Card(id,"Sora","Character",0,1,1500,1,"【Ao Entrar em Campo】Você pode comprar 1 carta. Se fizer isso, envie 1 carta da sua mão para a Sideline.","[Get] Adicione esta carta à sua mão.");
 case "NGNL01-003":return new Card(id,"Stephanie Dola","Character",0,1,1500,1,"【Ao Entrar em Campo】Escolha até 1 outro personagem seu. Ele recebe +1000 BP até o final deste turno.","[Active] Escolha 1 personagem seu e coloque-o em Active. Ele recebe +3000 BP até o final deste turno.");
 case "NGNL01-003-ALT":return new Card(id,"Stephanie Dola","Character",0,1,1500,1,"【Ao Entrar em Campo】Escolha até 1 outro personagem seu. Ele recebe +1000 BP até o final deste turno.","[Active] Escolha 1 personagem seu e coloque-o em Active. Ele recebe +3000 BP até o final deste turno.");
 case "NGNL01-004":return new Card(id,"Shiro","Character",2,1,2500,1,"【Ao Entrar em Campo】Olhe as 3 cartas do topo do seu deck. Revele até 1 personagem 《Sora》 entre elas e adicione-o à sua mão. Coloque as demais no fundo do deck em qualquer ordem.","[Draw] Compre 1 carta.");
 case "NGNL01-005":return new Card(id,"Sora","Character",2,1,2500,1,"【Ao Entrar em Campo】O Jogo Já Começou — Consulte as 3 cartas do fundo do seu deck. Você pode trocar 1 delas por uma carta da sua mão, mantendo a ordem das demais.\n【Permanente · 1x por turno】O Próximo Movimento — Se Shiro estiver em seu campo, quando um personagem adversário atacar, você pode colocar 1 carta da mão no fundo do deck para tornar Active um Imanity em Rest da sua Front Line que possa bloquear. O bloqueio é opcional.","[Draw] Compre 1 carta.");
 case "NGNL01-006A":return new Card(id,"Fi Nilvalen — A Verdadeira Face dos Elfos","EX",0,0,0,0,"【Ilusão Élfica】Escolha um BP ilusório na transformação e a cada turno. O valor exibido não muda com efeitos.\n【Três Faces · 1x cada por partida】Isca: sobreviva bloqueando para buscar Chlammy. Miragem: derrote o bloqueador e jogue um Exeed 16 de custo até 2 da mão em Rest. Intimidação: troque o dano direto por Chlammy da mão ou Sideline em Rest ao lado de Fi.\n【Amor Além das Raças · 1x por turno】Contra remoção por personagem inferior, descarte para salvar Chlammy. Contra superior, redirecione para Fi se válida.\n【Uma Promessa que Não Morre · 1x por partida】Após A Isca, ao ir à Sideline, revele Chlammy da mão para recuperar Fi.","-");
 case "NGNL01-006":return new Card(id,"Fi Nilvalen","Character",2,1,2500,2,"【Laços Élficos】Ao entrar sem Chlammy na mão ou no campo, você pode pôr uma carta da mão no fundo do deck para buscar Chlammy no deck ou Sideline. Revele e adicione à mão. Embaralhe se buscou no deck.\n【Todos os estados】+500 BP com Chlammy imediatamente à direita na Front Line.\n【Principal】Na Front com Disboard próprio, transforme em Fi EX sem custo.","[Get] Adicione esta carta à sua mão. Se o espaço imediatamente à esquerda de uma 《Chlammy Zell》 na sua Front Line estiver livre, você pode, em vez disso, jogar esta carta ali em Rest, sem pagar AP nem cumprir o requisito de energia.");
 case "NGNL01-007A":return new Card(id,"Chlammy Zell — A Coragem dos Humanos","EX",2,0,3500,1,"【Confiança Inabalável】Na Principal, com Fi imediatamente à esquerda na Front Line, sele uma carta da mão. Limite de uma Memória. Se ambas saírem, ela volta à mão.\n【Proteção Além das Raças】Quando Fi ou Chlammy defender, invoque o personagem selado em Active na Front Line para poder bloquear ou em Rest na Energy Line. Se um defensor cair neste turno, pode mover a reserva em Active para a vaga dele.\n【Nosso Futuro Compartilhado】Na Principal, jogue a Memória. Personagens entram em Rest, salvo Raid válido em Active.\n【Memória Compartilhada】Sem AP ou energia. Primeiro uso de cada modo imediato. Repetições após dois turnos completos da nova selagem. Respeite as condições especiais. Tet é proibido.","-");
 case "NGNL01-007":return new Card(id,"Chlammy Zell","Character",2,1,3000,1,"【Laços Humanos】Ao entrar sem Fi na mão ou no campo, você pode pôr uma carta da mão no fundo do deck para buscar Fi no deck ou Sideline. Revele e adicione à mão. Embaralhe se buscou no deck.\n【Confiança Inabalável · Principal】Com Fi imediatamente à esquerda na Front Line, sele uma carta da mão virada para baixo e sobreponha Chlammy EX sem custo. Limite de uma Memória por jogador.","[Get] Adicione esta carta à sua mão. Se o espaço imediatamente à direita de uma 《Fi Nilvalen》 na sua Front Line estiver livre, você pode, em vez disso, jogar esta carta ali em Rest, sem pagar AP nem cumprir o requisito de energia.");
 case "NGNL01-009":return new Card(id,"Jibril","Character",1,1,500,2,"【Ao Entrar em Campo】Consulte as 3 cartas do topo. Revele e adicione à mão até 1 Evento ou Disboard. Só escolha Disboard se não houver outro na mão ou no seu campo. Envie as demais ao fundo na ordem escolhida.","[Get] Adicione esta carta à sua mão.");
 case "NGNL01-011":return new Card(id,"Shiro","Character",4,1,3500,1,"【Raid】《Shiro》\n【Ao Entrar em Campo】Olhe as 3 cartas do topo do seu deck e devolva-as ao topo em qualquer ordem. Se você possuir 《Sora》 em campo, você pode comprar 1 carta.\n【Ativar na Fase Principal】【Front Line】【Uma vez por turno】Você pode enviar 1 carta da sua mão para a Sideline. Se fizer isso, este personagem recebe +1000 BP até o final do turno.","[Raid] Adicione esta carta à sua mão ou, se puder cumprir os requisitos de energia e Raid, realize um Raid com ela.");
 case "NGNL01-012":return new Card(id,"Sora","Character",4,1,4000,1,"【Raid】《Sora》\n【Ao Entrar em Campo — Blefe Perfeito】Coloque 1 carta da sua mão virada para baixo e declare um tipo de carta (Personagem, Evento ou Site). O adversário escolhe acreditar ou duvidar. Acreditar: devolva a carta à sua mão e compre 1 carta. Duvidar: revele a carta. Se declarou a verdade, devolva a carta à sua mão e compre 2 cartas. Se blefou, envie a carta para a Sideline e o adversário compra 1 carta.\n【Ativar na Fase Principal】【Uma vez por turno — Preparação Estratégica】Você pode devolver exatamente 3 cartas da sua mão ao topo do seu deck, na ordem que desejar.","[Raid] Adicione esta carta à sua mão ou, se puder cumprir os requisitos de energia e Raid, realize um Raid com ela.");
 case "NGNL01-013":return new Card(id,"Jibril","Character",5,1,4000,1,"【Raid】《Jibril》\n【Ao Entrar em Campo — Juramento dos Flügel】Escolha uma das opções: (1) Invocação: coloque 《Jibril — Independente》 sobre esta carta. (2) Vontade do Flügel: materialize esta carta na mão do adversário. Ele não poderá ativar Juramento dos Flügel.\n【Na Mão — Materialização】O adversário ou quem conquistou sua lealdade pode invocá-la sem Raid, energia ou AP. Em vez de ativar Juramento dos Flügel, coloque sobre ela 《Jibril — Leal》 se conquistou sua lealdade ou 《Jibril — Desafiada》 caso contrário.\n【Curvem-se Diante dos Flügel】Personagens adversários de Rank inferior ao de Jibril só podem escolhê-la como alvo de seus efeitos se o adversário enviar outro personagem do próprio campo à Sideline.\n【1x por partida — Reconstituição Celestial】Se um efeito adversário fosse retirar Jibril de campo, inclusive por redução de BP a zero, impeça a retirada. Seu BP torna-se 1000 até o início do seu próximo turno. Ambas as habilidades permanecem nos três estados EX.","[Custom: Materialização] Materialize esta carta na mão do adversário. Ele não poderá ativar Juramento dos Flügel.");
 case "NGNL01-015":return new Card(id,"Tet","Character",4,1,0,0,"【O Único Deus】Exclusivo da Energy Line. Não possui Exeed, não ataca, bloqueia, recebe alterações de BP ou efeitos comuns nem serve de base de Raid. Apenas Disboard pode buscá-lo ou invocá-lo por efeito. Se o substituir, ele não volta nesta partida.\n【Pacto Inquebrável】Na Principal, uma vez por turno, vincule um personagem seu e um adversário, exceto Tet. Quando um sair de campo, envie o outro à Sideline. Apenas um Pacto ativo. Não pode ser impedido.\n【A Peça do Destino】Se seu vinculado sair por ação adversária, na próxima Principal invoque na posição dele um nativo da mesma raça do Deck ou Sideline sem custo. Com a Front vazia no turno adversário, pode antecipar a invocação para bloquear o próximo ataque.\n【Lei do Empate】Personagens com Exeed ativo não são derrotados por empate de BP.\n【Meu Mundo, Minhas Regras】Na Principal, converta gratuitamente sua energia em Domínio e apenas os AP restantes em Movimentos. Consulte NGNL01-015EX.","【Intervenção Divina】Previna este dano. Coloque o topo do Deck na mesma posição da Life Line e depois Tet no topo do Deck.");
 case "NGNL01-016":return new Card(id,"Sora & Shiro","Character",5,1,4500,1,"【Raid Duplo】Pague o custo normal e sobreponha esta carta a Sora e Shiro da sua Front Line, mesmo sem Raid anterior. Escolha uma das duas posições. Entre em Active com as duas pilhas sob esta carta.\n【Uma Única Mente】Conta como Sora e Shiro. Invocação normal somente sem Sora ou Shiro na sua Front Line. Enquanto estiver nela, nenhum outro Sora ou Shiro pode entrar ali. Limite de um Kūhaku em campo.\n【Ao Atacar】【1x por turno — Xeque-Mate Psicológico】Preveja em segredo se o adversário bloqueará. Revele após a decisão. Acertou: compre 1 carta. Errou: o adversário compra 1.\n【Fase Principal】【1x por turno — Sacrifício da Rainha】Envie 1 personagem da sua Front Line à Sideline. Jogue até 1 personagem da mão de custo de energia igual ou menor, sem gastar AP e respeitando a energia exigida.\n【Durante a Batalha】【1x por partida — Derrota Calculada】Se esta carta fosse sair de campo por perder contra BP superior, você pode enviar 3 cartas do topo do deck à Sideline. O adversário compra 3 e esta carta permanece em campo.\n【1x por partida — Tudo Conforme o Planejado】Ao errar Xeque-Mate Psicológico, você pode adicionar até 2 cartas da sua Sideline à mão, exceto The Third Possibility, em vez de o adversário comprar 1 carta.\n【Sua Magia Não Funciona】Quando um efeito de personagem ou Evento adversário escolher um personagem seu, inclusive Kūhaku, você pode enviar cartas da mão à Sideline para anulá-lo. O custo começa em 1, aumenta em 1 por anulação bem-sucedida e volta a 1 no início de cada turno.","-");
 case "NGNL01-017":return new Card(id,"Checkmate","Event",4,1,0,0,"Escolha 1 personagem adversário na Front Line. O adversário pode enviar outro personagem próprio de BP igual ou superior à Sideline para evitar essa remoção. Caso contrário, envie o personagem escolhido à Sideline.","[Special] Escolha 1 personagem adversário da Front Line e envie-o à Sideline.");
 case "NGNL01-018":return new Card(id,"Blank Never Gives Up","Event",3,1,0,0,"Adicione à sua mão até 1 personagem <Sora> e até 1 personagem <Shiro> da sua Sideline.","[Final] Se você tiver 0 cartas na Life Line, coloque a carta do topo do seu deck na Life Line.");
 case "NGNL01-019":return new Card(id,"Disboard — Os 16 Exceed","Site",2,1,0,1,"【As Leis Absolutas de Disboard】Ambos os campos seguem a Hierarquia. Externos usam a energia original e o Raid real. Nativos conservam sua raça. Tet está acima das leis.\n【A Chegada do Único Deus】Ao entrar, uma vez por partida, invoque Tet da mão, Deck ou Life Line na Energy Line sem custo. Reponha sua posição na Life Line com uma carta aleatória do Deck. Embaralhe se buscou Tet no Deck. Se necessário, pode enviar um nativo da Energy Line ao fundo para abrir espaço.\n【O Mundo Sobre o Tabuleiro】Antes do mundo divino, com uma raça nativa reduza em 1 a energia do primeiro nativo de energia 1 ou 2 jogado normalmente no turno. Com duas raças, reduza em 1 a energia do primeiro Raid nativo do turno.\nNo mundo divino, na Principal, uma vez por turno, envie um personagem nativo da mão ao fundo para criar um território da raça dele. Máximo um, +1 Domínio. A partir do próximo turno próprio pode convertê-lo no 4º Movimento da raça correspondente. Não acumula com o de diversidade.","-");
 case "NGNL01-019EX":return new Card(id,"Hierarquia dos 16 Exceed","EX Reference",0,0,0,0,"Consulte a classificação e as Dádivas completas e reduzidas do mundo divino. Tet está acima da hierarquia.","-");
 case "NGNL01-021":return new Card(id,"The Third Possibility","Event",4,1,0,0,"Se houver um 《Sora》 em Raid e uma 《Shiro》 em Raid no seu campo, você escolhe; caso contrário, o adversário escolhe entre Cara, Coroa ou Terceira Face.\nCara: retire 1 personagem da Front Line adversária de campo.\nCoroa: compre 2 cartas.\nTerceira Face: role um dado de 6 faces. Sem a dupla Raid: 1–2, o adversário dá +2000 BP a 1 personagem da Front Line dele neste turno; 3–4, envie 2 cartas do seu campo para a Sideline; 5–6, recupere 1 Sora e 1 Shiro da sua Sideline para a mão. Com a dupla Raid: 1–2, no próximo turno adversário todos os AP dele ficam em Rest e não podem ser ativados; 3–4, retire até 3 cartas do campo adversário à sua escolha; 5–6, escolha entre adicionar até 2 cartas do topo do seu deck à Life Area viradas para baixo (máximo 7) ou jogar até 2 personagens da sua Sideline sem pagar AP, respeitando seus requisitos de energia.","[Draw] Compre 1 carta.");
 case "NGNL01-023":return new Card(id,"Decreto Exceed","Event",2,1,0,0,"Escolha 1 personagem de qualquer campo e declare um Rank de 2 a 16. Até o início do seu próximo turno, esse personagem assume o Rank declarado. Este efeito não se aplica a Tet.\n【A Curiosidade dos Flügel】Se atribuir o Rank 6 ou 7 a um personagem adversário, procure até 1 <Jibril> no seu deck, revele-a, embaralhe o restante e coloque-a no topo.","-");
 case "NGNL01-AP01":return new Card(id,"Shiro","Action Point",0,0,0,0,"","-");
 case "NGNL01-013D":return new Card(id,"Autoridade do Blank","EX Reference",0,0,0,0,"Enquanto Jibril estiver no estado Leal, aplique os bônus cujas condições forem atendidas.\n【Sora em campo — Hierarquia dos Exceed】Personagens adversários com BP inferior ao de Jibril não podem bloqueá-la. Os com menos de 3000 BP não podem bloquear nem atacar diretamente 《Sora》 ou 《Shiro》 como alvo de um ataque direcionado.\n【Shiro em campo】【Uma vez por turno — Proteção dos Mestres】Se um efeito adversário fosse retirar 《Sora》 ou 《Shiro》 de campo, você pode passar Jibril para Rest para impedir essa retirada.\n【Sora e Shiro em campo】【Uma vez por turno — Desprezo pelos Inferiores】Você pode cancelar o ataque de um personagem adversário com 3000 BP ou menos.\n【Sora e Shiro em Raid】【Ao Atacar — Autoridade do Blank】Quando Jibril atacar, passe todos os personagens adversários com 2000 BP ou menos para Rest.","-");
 case "":return new Card("","","",0,0,0,0,"","");
 default:throw new IllegalArgumentException("Carta desconhecida");
 }}
 static String art(String id){
 if(WdrDeck.owns(id))return "WDR/cartas/"+id+".jpg";
 switch(id){
 case "NGNL01-001":return "blank/NGNL01-001.png";
 case "NGNL01-002":return "blank/NGNL01-002.png";
 case "NGNL01-003":return "blank/NGNL01-003.png";
 case "NGNL01-003-ALT":return "blank/NGNL01-003-ALT.png";
 case "NGNL01-004":return "blank/NGNL01-004.png";
 case "NGNL01-005":return "blank/NGNL01-005.png";
 case "NGNL01-007A":return "blank/NGNL01-007A.jpg";
 case "NGNL01-006A":return "blank/NGNL01-006A.png";
 case "NGNL01-006":return "blank/NGNL01-006.jpg";
 case "NGNL01-007":return "blank/NGNL01-007.jpg";
 case "NGNL01-009":return "blank/NGNL01-009.jpg";
 case "NGNL01-011":return "blank/NGNL01-011.jpg";
 case "NGNL01-012":return "blank/NGNL01-012.jpg";
 case "NGNL01-013":return "blank/NGNL01-013.png";
 case "NGNL01-015":return "blank/NGNL01-015.jpg";
 case "NGNL01-016":return "blank/NGNL01-016.jpg";
 case "NGNL01-017":return "blank/NGNL01-017.png";
 case "NGNL01-018":return "blank/NGNL01-018.png";
 case "NGNL01-019":return "blank/NGNL01-019.jpg";
 case "NGNL01-021":return "blank/NGNL01-021.png";
 case "NGNL01-023":return "blank/NGNL01-023.png";
 case "NGNL01-AP01":return "blank/NGNL01-AP01.png";
 case "NGNL01-013A":return "blank/NGNL01-013A.png";
 case "NGNL01-013B":return "blank/NGNL01-013B.png";
 case "NGNL01-013C":return "blank/NGNL01-013C.png";
 case "NGNL01-013D":return "blank/NGNL01-013D.png";
 case "NGNL01-015EX-1":case "NGNL01-015EX-3":return "blank/"+id+".png";
 case "NGNL01-015EX-2":case "NGNL01-019EX-B-1":case "NGNL01-019EX-B-2":
 case "NGNL01-019EX":case "NGNL01-019EX-2":case "NGNL01-019EX-3":return "blank/"+id+".jpg";
 default:return "cards/"+id+".png";
 }}
static List<Card> deck(int index){
 if(index==4)return WdrDeck.deck();
 if(index==3)return ShunsuiDeck.deck();
 List<Card> a=new ArrayList<>();
 switch(index){
 case 0:
 for(int n=0;n<2;n++)a.add(make("official_sao_036"));
 for(int n=0;n<4;n++)a.add(make("official_sao_038"));
 for(int n=0;n<4;n++)a.add(make("official_sao_039"));
 for(int n=0;n<4;n++)a.add(make("official_sao_042"));
 for(int n=0;n<4;n++)a.add(make("official_sao_045"));
 for(int n=0;n<2;n++)a.add(make("official_sao_046"));
 for(int n=0;n<4;n++)a.add(make("official_sao_047"));
 for(int n=0;n<2;n++)a.add(make("official_sao_063"));
 for(int n=0;n<2;n++)a.add(make("official_sao_065"));
 for(int n=0;n<2;n++)a.add(make("official_sao_101"));
 for(int n=0;n<4;n++)a.add(make("official_sao_102"));
 for(int n=0;n<2;n++)a.add(make("official_sao_103"));
 for(int n=0;n<2;n++)a.add(make("official_sao_104"));
 for(int n=0;n<2;n++)a.add(make("official_sao_105"));
 for(int n=0;n<4;n++)a.add(make("official_sao_106"));
 for(int n=0;n<2;n++)a.add(make("official_sao_107"));
 for(int n=0;n<2;n++)a.add(make("official_sao_108"));
 for(int n=0;n<2;n++)a.add(make("official_sao_109"));
 for(int n=0;n<3;n++)a.add(make("official_sao_AP01"));
 break;
 case 1:
 for(int n=0;n<4;n++)a.add(make("official_bleach_034"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_036"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_037"));
 for(int n=0;n<4;n++)a.add(make("official_bleach_039"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_040"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_041"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_049"));
 for(int n=0;n<4;n++)a.add(make("official_bleach_051"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_053"));
 for(int n=0;n<4;n++)a.add(make("official_bleach_064"));
 for(int n=0;n<4;n++)a.add(make("official_bleach_066"));
 for(int n=0;n<4;n++)a.add(make("official_bleach_103"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_104"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_050"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_052"));
 for(int n=0;n<4;n++)a.add(make("official_bleach_054"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_082"));
 for(int n=0;n<2;n++)a.add(make("official_bleach_083"));
 for(int n=0;n<3;n++)a.add(make("official_bleach_AP01"));
 break;
 case 2:
 for(int n=0;n<4;n++)a.add(make("NGNL01-001"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-002"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-003"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-003-ALT"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-004"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-005"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-006"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-007"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-009"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-011"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-012"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-013"));
 for(int n=0;n<1;n++)a.add(make("NGNL01-015"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-016"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-017"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-018"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-019"));
 for(int n=0;n<1;n++)a.add(make("NGNL01-021"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-023"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-AP01"));
 break;
 default:throw new IllegalArgumentException("Deck");
 }
 for(Card c:a)if(c.type.equals("Action Point")){c.zone=Zone.AP;c.rest=true;}
 return a;
 }
}
