package com.unionarena.sandbox;
import java.util.*;
import static com.unionarena.sandbox.MatchRules.*;
// Gerado por tools/import-blank.cjs para o app e para o servidor.
final class DeckData {
 static final String[] names={"Sword Art Online","BLEACH","Blank Collection"};
 static final String[] races={"","Old Deus","Phantasma","Elemental","Dragonia","Gigant","Flügel","Elf","Dwarf","Fairy","Ex-Machina","Demonia","Dhampir","Lunamana","Werebeast","Siren","Imanity"};
 static final Set<String> plain=new HashSet<>(Arrays.asList("official_sao_063","official_sao_065","official_sao_108","official_sao_109","official_sao_AP01","official_bleach_034","official_bleach_036","official_bleach_037","official_bleach_039","official_bleach_040","official_bleach_041","official_bleach_064","official_bleach_066","official_bleach_103","official_bleach_104","official_bleach_050","official_bleach_082","official_bleach_AP01","NGNL01-017","NGNL01-018","NGNL01-019","NGNL01-021","NGNL01-023","NGNL01-AP01","NGNL01-013D","NGNL01-019EX"));
 static Card make(String id){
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
 case "NGNL01-005":return new Card(id,"Sora","Character",2,1,2500,1,"【Ao Entrar em Campo】Se houver uma 《Shiro》 no seu campo, escolha até 1 personagem na Front Line adversária. Ele recebe −1000 BP até o final deste turno.","[Draw] Compre 1 carta.");
 case "NGNL01-006":return new Card(id,"Fi Nilvalen","Character",2,1,2000,1,"【Ao Entrar em Campo — Manipulação Silenciosa】Olhe as 2 cartas do topo do seu deck e devolva-as em qualquer ordem. Se tiver uma 《Chlammy Zell》 na sua Front Line, compre 1 carta.\n【Turno do Oponente】【Uma vez por turno — Proteção Élfica】Se esta carta estiver imediatamente à esquerda de uma 《Chlammy Zell》 na sua Front Line e aquela personagem fosse retirada por um efeito adversário, você pode descartar 1 carta da sua mão para impedir a retirada dela.","[Get] Adicione esta carta à sua mão. Se o espaço imediatamente à esquerda de uma 《Chlammy Zell》 na sua Front Line estiver livre, você pode, em vez disso, jogar esta carta ali em Rest, sem pagar AP nem cumprir o requisito de energia.");
 case "NGNL01-007":return new Card(id,"Chlammy Zell","Character",2,1,2500,1,"【Ao Entrar em Campo — Estratégia Calculada】Olhe as 2 cartas do topo do deck adversário e devolva-as ao topo em qualquer ordem. Se houver uma 《Fi Nilvalen》 imediatamente à esquerda desta carta na sua Front Line, você pode, em vez disso, colocar 1 dessas cartas no fundo daquele deck e devolver a outra ao topo.","[Get] Adicione esta carta à sua mão. Se o espaço imediatamente à direita de uma 《Fi Nilvalen》 na sua Front Line estiver livre, você pode, em vez disso, jogar esta carta ali em Rest, sem pagar AP nem cumprir o requisito de energia.");
 case "NGNL01-009":return new Card(id,"Jibril","Character",1,1,500,2,"【Ao Entrar em Campo】Olhe as 3 cartas do topo do seu deck. Revele até 1 Event entre elas e adicione-o à sua mão. Coloque as demais no fundo do deck em qualquer ordem.","[Get] Adicione esta carta à sua mão.");
 case "NGNL01-011":return new Card(id,"Shiro","Character",4,1,3000,1,"【Raid】《Shiro》\n【Ao Entrar em Campo】Olhe as 3 cartas do topo do seu deck e devolva-as ao topo em qualquer ordem. Se você possuir 《Sora》 em campo, você pode comprar 1 carta.\n【Ativar na Fase Principal】【Front Line】【Uma vez por turno】Você pode enviar 1 carta da sua mão para a Sideline. Se fizer isso, este personagem recebe +1000 BP até o final do turno.","[Raid] Adicione esta carta à sua mão ou, se puder cumprir os requisitos de energia e Raid, realize um Raid com ela.");
 case "NGNL01-012":return new Card(id,"Sora","Character",4,1,4000,1,"【Raid】《Sora》\n【Ao Entrar em Campo — Blefe Perfeito】Coloque 1 carta da sua mão virada para baixo e declare um tipo de carta (Personagem, Evento ou Site). O adversário escolhe acreditar ou duvidar. Acreditar: devolva a carta à sua mão e compre 1 carta. Duvidar: revele a carta. Se declarou a verdade, devolva a carta à sua mão e compre 2 cartas. Se blefou, envie a carta para a Sideline e o adversário compra 1 carta.\n【Ativar na Fase Principal】【Uma vez por turno — Preparação Estratégica】Você pode devolver exatamente 3 cartas da sua mão ao topo do seu deck, na ordem que desejar.","[Raid] Adicione esta carta à sua mão ou, se puder cumprir os requisitos de energia e Raid, realize um Raid com ela.");
 case "NGNL01-013":return new Card(id,"Jibril","Character",5,1,4000,1,"【Raid】《Jibril》\n【Ao Entrar em Campo — Juramento dos Flügel】Escolha uma das opções: (1) Invocação: coloque 《Jibril — Independente》 sobre esta carta. (2) Vontade do Flügel: materialize esta carta na mão do adversário. Ele não poderá ativar Juramento dos Flügel.\n【Na Mão — Materialização】O adversário ou quem conquistou sua lealdade pode invocá-la sem Raid, energia ou AP. Em vez de ativar Juramento dos Flügel, coloque sobre ela 《Jibril — Leal》 se conquistou sua lealdade ou 《Jibril — Desafiada》 caso contrário.\n【Curvem-se Diante dos Flügel】Personagens adversários de Rank inferior ao de Jibril só podem escolhê-la como alvo de seus efeitos se o adversário enviar outro personagem do próprio campo à Sideline.\n【1x por partida — Reconstituição Celestial】Se um efeito adversário fosse retirar Jibril de campo, inclusive por redução de BP a zero, impeça a retirada. Seu BP torna-se 1000 até o início do seu próximo turno. Ambas as habilidades permanecem nos três estados EX.","[Custom: Materialização] Materialize esta carta na mão do adversário. Ele não poderá ativar Juramento dos Flügel.");
 case "NGNL01-015":return new Card(id,"Tet","Character",5,1,0,1,"【A Força Não Vence um Deus】Tet permanece na Front Line. Não pode atacar, bloquear, receber bônus de BP, ser alvo de ataques ou efeitos, nem ser retirado de campo por outros meios. Só pode ser derrotado mediante o cumprimento dos Desafios Divinos.\n【Desafios Divinos — Missões Secretas】No início do próprio turno, cada jogador escolhe secretamente uma missão: derrotar 1 personagem adversário em batalha; encerrar o turno sem gastar AP; enviar 1 carta da própria Life Line à Sideline, sem ativar seu Trigger. Ao cumprir uma missão, revele-a e conquiste uma peça divina. Cada missão concede apenas 1 peça por jogador. O primeiro a conquistar 2 peças de missões diferentes vence o desafio.\n【O Desejo do Vencedor】O vencedor escolhe: recuperar até 2 vidas do topo do deck, até o limite de 7; enviar 1 carta da Life Line adversária à Sideline, sem ativar Trigger; jogar 1 personagem da mão ou Sideline de até 4 energias, sem pagar energia ou AP. Após conceder o desejo, Tet vai à Sideline, independentemente do vencedor.\n【Fase Principal】【1x por turno — Aposta de Mesmo Valor】O adversário define se vence o maior ou menor custo de energia. Ambos apostam secretamente 1 carta da mão e revelam. O vencedor recupera sua carta e compra 1; o perdedor envia a sua à Sideline. Em empate, ambos recuperam suas cartas.\n【Fase Principal】【1x por turno — Pacto Inquebrável】Escolha em segredo 1 personagem seu da Front Line e 1 personagem adversário da Front Line, exceto Tet. Se qualquer um deles sair de campo por qualquer motivo, envie o outro personagem vinculado à Sideline.","-");
 case "NGNL01-016":return new Card(id,"Sora & Shiro","Character",5,1,4000,1,"【Raid Duplo】Se <Sora> e <Shiro> estiverem em Raid na sua Front Line, envie ambos à Sideline para jogar esta carta em Active na Front Line, sem requisito de energia ou gasto de AP.\n【Condição Especial】A invocação normal exige que não haja <Sora> ou <Shiro> na sua Front Line. Enquanto esta carta estiver em campo, nenhum deles pode entrar na sua Front Line.\n【Ao Atacar】【1x por turno — Xeque-Mate Psicológico】Preveja em segredo se o adversário bloqueará. Revele após a decisão. Acertou: compre 1 carta. Errou: o adversário compra 1.\n【Fase Principal】【1x por turno — Sacrifício da Rainha】Envie 1 personagem da sua Front Line à Sideline. Jogue até 1 personagem da mão de custo de energia igual ou menor, sem gastar AP e respeitando a energia exigida.\n【Durante a Batalha】【1x por partida — Derrota Calculada】Se esta carta fosse sair de campo por perder contra BP superior, você pode enviar 3 cartas do topo do deck à Sideline. O adversário compra 3 e esta carta permanece em campo.\n【1x por partida — Tudo Conforme o Planejado】Ao errar Xeque-Mate Psicológico, você pode adicionar até 2 cartas da sua Sideline à mão, exceto <The Third Possibility>, em vez de o adversário comprar 1.\n【1x por turno — Sua Magia Não Funciona】Se um efeito de Personagem ou Evento adversário escolher um personagem seu como alvo, você pode enviar 1 carta da mão à Sideline para anulá-lo.","-");
 case "NGNL01-017":return new Card(id,"Checkmate","Event",4,1,0,0,"Escolha 1 personagem adversário na Front Line. O adversário pode enviar outro personagem próprio de BP igual ou superior à Sideline para evitar essa remoção. Caso contrário, envie o personagem escolhido à Sideline.","[Special] Escolha 1 personagem adversário da Front Line e envie-o à Sideline.");
 case "NGNL01-018":return new Card(id,"Blank Never Gives Up","Event",3,1,0,0,"Adicione à sua mão até 1 personagem <Sora> e até 1 personagem <Shiro> da sua Sideline.","[Final] Se você tiver 0 cartas na Life Line, coloque a carta do topo do seu deck na Life Line.");
 case "NGNL01-019":return new Card(id,"Disboard — Os 16 Exceed","Site",3,1,0,1,"【Hierarquia Exceed】Sob as leis de Disboard, todos os personagens de ambos os campos são submetidos à hierarquia dos 16 Exceed. Consulte a carta EX <Hierarquia dos 16 Exceed> para determinar seus Ranks. Tet permanece além dessa hierarquia. Os efeitos desse Site não se aplicam a ele.\n【Hierarquia Absoluta】Durante a batalha, o personagem de Rank superior recebe +500 BP.\n【A Força da Humanidade】Um personagem de Rank 16 recebe +1000 BP durante a batalha contra um personagem pelo menos 6 posições superior.\n【Contra a Hierarquia】【1x por turno, por jogador】Quando um personagem de Rank inferior derrotar um de Rank superior em batalha, seu controlador compra 1 carta.\n【Superiores dos Exceed】【Fase Principal】【1x por partida】Procure até 1 personagem de Rank 1 a 6 no deck, revele-o, adicione-o à mão e embaralhe o deck.","-");
 case "NGNL01-021":return new Card(id,"The Third Possibility","Event",4,1,0,0,"Se houver um 《Sora》 em Raid e uma 《Shiro》 em Raid no seu campo, você escolhe; caso contrário, o adversário escolhe entre Cara, Coroa ou Terceira Face.\nCara: retire 1 personagem da Front Line adversária de campo.\nCoroa: compre 2 cartas.\nTerceira Face: role um dado de 6 faces. Sem a dupla Raid: 1–2, o adversário dá +2000 BP a 1 personagem da Front Line dele neste turno; 3–4, envie 2 cartas do seu campo para a Sideline; 5–6, recupere 1 Sora e 1 Shiro da sua Sideline para a mão. Com a dupla Raid: 1–2, no próximo turno adversário todos os AP dele ficam em Rest e não podem ser ativados; 3–4, retire até 3 cartas do campo adversário à sua escolha; 5–6, escolha entre adicionar até 2 cartas do topo do seu deck à Life Area viradas para baixo (máximo 7) ou jogar até 2 personagens da sua Sideline sem pagar AP, respeitando seus requisitos de energia.","[Draw] Compre 1 carta.");
 case "NGNL01-023":return new Card(id,"Decreto Exceed","Event",2,1,0,0,"Escolha 1 personagem de qualquer campo e declare um Rank de 2 a 16. Até o início do seu próximo turno, esse personagem assume o Rank declarado. Este efeito não se aplica a Tet.\n【A Curiosidade dos Flügel】Se atribuir o Rank 6 ou 7 a um personagem adversário, procure até 1 <Jibril> no seu deck, revele-a, embaralhe o restante e coloque-a no topo.","-");
 case "NGNL01-AP01":return new Card(id,"Shiro","Action Point",0,0,0,0,"","-");
 case "NGNL01-013A":return new Card(id,"Jibril — Independente","EX State",0,0,4000,1,"【Permanente — Superioridade dos Flügel】Personagens de ambos os jogadores com 2000 BP ou menos não podem atacar.\n【Permanente — Arrogância dos Flügel】Não pode atacar nem bloquear voluntariamente. Deve bloquear atacantes acima de 4000 BP, se possível, com +1000 BP na batalha.\n【Fase Principal】【1x por turno — Um Espetáculo Digno de Mim】Declare o tipo da carta no topo do deck adversário e revele-a. Se acertar, ganhe 1 marcador de Interesse. No próximo turno adversário, Jibril pode bloquear 1 ataque com 5000 BP durante a batalha. Devolva a carta ao topo.\n【Final do seu turno — Entediada há 6.000 anos】Se nenhum personagem saiu de campo neste turno, receba 1 de dano.\n【Fase Principal — Desafie Minha Existência】Consuma 2 marcadores de Interesse para disputar um Shiritori com o adversário. Se vencer, Jibril torna-se Leal e é virada na direção do adversário.","-");
 case "NGNL01-013B":return new Card(id,"Jibril — Desafiada","EX State",0,0,4000,1,"【Ao Entrar em Campo — Shiritori Materializado】O invocador declara uma aposta. Começando pelo invocador, os jogadores se alternam. Cada um declara um tipo de carta e revela a carta do topo do próprio deck, colocando-a em uma pilha temporária. O primeiro a errar perde. Devolvam as cartas reveladas ao topo dos respectivos decks na ordem original.\n【Apostas】O vencedor aplica a aposta declarada: Materialização — adicione 2 cartas da sua Sideline à mão, exceto 《The Third Possibility》; Ausência de Oxigênio — durante o próximo turno do perdedor, ele não poderá ativar efeitos de personagens; Conhecimento Absoluto — olhe as 7 primeiras cartas do seu deck, adicione 2 à sua mão e devolva as demais ao topo na ordem que desejar.\n【Fidelidade】O vencedor conquista a lealdade de Jibril e adiciona a carta original à própria mão.","-");
 case "NGNL01-013C":return new Card(id,"Jibril — Leal","EX State",0,0,4000,1,"【Permanente — Devoção aos Mestres】Esta personagem recebe +500 BP para cada nome diferente entre 《Sora》 e 《Shiro》 em seu campo.\n【Permanente — Soberania dos Flügel】Personagens adversários com BP inferior ao desta personagem não podem escolhê-la como alvo de seus efeitos.\n【Ao Entrar em Campo】【Uma vez por turno — Shiritori Materializado】Você pode iniciar o desafio conforme as regras de 《Jibril — Desafiada》.\n【Ativar na Fase Principal】【Uma vez por partida — Heaven’s Strike】Retire de campo todos os outros personagens da Front Line de ambos os jogadores. O BP desta personagem torna-se 500 até o final do turno. Ao final do turno, envie esta personagem à Sideline e materialize 1 《Jibril》 com 500 BP base do seu deck, mão ou Sideline, sem pagar custos ou usar Raid. Se procurar no deck, embaralhe-o.\n【Autoridade do Blank】Aplique os bônus indicados em NGNL01-013D.","-");
 case "NGNL01-013D":return new Card(id,"Autoridade do Blank","EX Reference",0,0,0,0,"Enquanto Jibril estiver no estado Leal, aplique os bônus cujas condições forem atendidas.\n【Sora em campo — Hierarquia dos Exceed】Personagens adversários com BP inferior ao de Jibril não podem bloqueá-la. Os com menos de 3000 BP não podem bloquear nem atacar diretamente 《Sora》 ou 《Shiro》 como alvo de um ataque direcionado.\n【Shiro em campo】【Uma vez por turno — Proteção dos Mestres】Se um efeito adversário fosse retirar 《Sora》 ou 《Shiro》 de campo, você pode passar Jibril para Rest para impedir essa retirada.\n【Sora e Shiro em campo】【Uma vez por turno — Desprezo pelos Inferiores】Você pode cancelar o ataque de um personagem adversário com 3000 BP ou menos.\n【Sora e Shiro em Raid】【Ao Atacar — Autoridade do Blank】Quando Jibril atacar, passe todos os personagens adversários com 2000 BP ou menos para Rest.","-");
 case "NGNL01-019EX":return new Card(id,"Hierarquia dos 16 Exceed","EX Reference",0,0,0,0,"Menor número = Rank superior. Personagens NGNL mantêm seu Rank racial. Outras coleções usam BP base impresso, sem bônus. Externos em Raid sobem 1 Rank, limitado ao Rank 2. Tet não possui Rank. Os efeitos de Disboard não se aplicam a ele. Consulte enquanto Disboard estiver em campo.","-");
 case "":return new Card("","","",0,0,0,0,"","");
 default:throw new IllegalArgumentException("Carta desconhecida");
 }}
 static String art(String id){
 switch(id){
 case "NGNL01-001":return "blank/NGNL01-001.png";
 case "NGNL01-002":return "blank/NGNL01-002.png";
 case "NGNL01-003":return "blank/NGNL01-003.png";
 case "NGNL01-003-ALT":return "blank/NGNL01-003-ALT.png";
 case "NGNL01-004":return "blank/NGNL01-004.png";
 case "NGNL01-005":return "blank/NGNL01-005.jpg";
 case "NGNL01-006":return "blank/NGNL01-006.jpg";
 case "NGNL01-007":return "blank/NGNL01-007.jpg";
 case "NGNL01-009":return "blank/NGNL01-009.jpg";
 case "NGNL01-011":return "blank/NGNL01-011.png";
 case "NGNL01-012":return "blank/NGNL01-012.jpg";
 case "NGNL01-013":return "blank/NGNL01-013.png";
 case "NGNL01-015":return "blank/NGNL01-015.png";
 case "NGNL01-016":return "blank/NGNL01-016.png";
 case "NGNL01-017":return "blank/NGNL01-017.png";
 case "NGNL01-018":return "blank/NGNL01-018.png";
 case "NGNL01-019":return "blank/NGNL01-019.png";
 case "NGNL01-021":return "blank/NGNL01-021.png";
 case "NGNL01-023":return "blank/NGNL01-023.png";
 case "NGNL01-AP01":return "blank/NGNL01-AP01.png";
 case "NGNL01-013A":return "blank/NGNL01-013A.png";
 case "NGNL01-013B":return "blank/NGNL01-013B.png";
 case "NGNL01-013C":return "blank/NGNL01-013C.png";
 case "NGNL01-013D":return "blank/NGNL01-013D.png";
 case "NGNL01-019EX":return "blank/NGNL01-019EX.png";
 default:return "cards/"+id+".png";
 }}
 static List<Card> deck(int index){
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
 for(int n=0;n<4;n++)a.add(make("NGNL01-004"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-005"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-006"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-007"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-009"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-011"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-012"));
 for(int n=0;n<2;n++)a.add(make("NGNL01-013"));
 for(int n=0;n<1;n++)a.add(make("NGNL01-015"));
 for(int n=0;n<1;n++)a.add(make("NGNL01-016"));
 for(int n=0;n<3;n++)a.add(make("NGNL01-017"));
 for(int n=0;n<4;n++)a.add(make("NGNL01-018"));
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
