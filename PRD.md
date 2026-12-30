# Pisco · Requisitos de produto

**Versão de referência 0.4.0 · Android · 27 de dezembro de 2026**

## 1. Qual comportamento queremos mudar?

A pessoa pega o celular sem pensar e abre um app de distração várias vezes ao dia. Também quer retomar um livro, mas abrir o leitor exige uma decisão consciente. O Pisco oferece uma troca simples no momento em que o tempo disponível acaba. Um pouco de leitura libera mais tempo nos apps que a própria pessoa decidiu limitar.

O produto terá funcionado se, ao longo das semanas, a pessoa abrir menos vezes esses apps por impulso, conseguir passar mais dias lendo e precisar de menos recompensa para manter a rotina. Uma sessão longa com o leitor aberto, sozinha, diz pouco sobre esse resultado.

### Um dia com o Pisco

Uma pessoa escolhe Kindle e um leitor de PDF para ganhar pontos. Escolhe Instagram e YouTube para gastar. Pela manhã, usa 8 dos 15 minutos iniciais no Instagram. Lê por 10 minutos no Kindle no nível 1 e soma 20. Agora tem 27 minutos para dividir. Se assistir a 12 minutos de vídeo, sobram 15 para qualquer um dos dois apps. Mapas e telefone ficam livres.

## 2. Decisões e hipóteses

| Tema | Escolha | Situação |
|---|---|---|
| Aplicativos | O Pisco sugere os dois grupos a partir dos apps instalados. A pessoa confirma e pode mudar | Implementado, validar no aparelho |
| Unidade | Um ponto libera um minuto no saldo compartilhado | Implementado |
| Início do dia | 15 minutos, ajustáveis | Definido pelo usuário |
| Primeiro nível | 10 minutos em app de ganho liberam 20 minutos, em pacote fechado | Definido pelo usuário em 28/12/2026, depois de achar 30 minutos e o ganho gradual fáceis demais |
| Progressão | Reduzir a recompensa gradualmente ao longo das semanas | Definido pelo usuário |
| Níveis seguintes | Liberar 15, 12 e 10 minutos. Permitir fixar um nível | Definido pelo usuário em 28/12/2026 |
| Motivação | Olhos do Pisco na lateral, com consulta por toque. A fala é opcional e começa desligada | Implementado, validar no aparelho |
| Jornada | Meta diária de 10 min, sequência de dias, níveis com nome e oito conquistas | Implementado, validar no piloto |
| Perfil | Só o nome, guardado no aparelho. Sem conta, login ou sincronização, por decisão do usuário | Implementado |
| Livros internos | Forma adicional de ganhar tempo | Implementada, validação física pendente |
| Exercícios | Forma adicional de ganhar tempo | Fora da interface desde 27/12/2026, por decisão do usuário. Regras e testes preservados |

A medição externa usa o tempo do app em primeiro plano com tela interativa e desbloqueada. O gasto conta sempre que o app de gasto está visível, sozinho ou dividindo a tela. O ganho pede três sinais de contexto:

- **Toque recente.** Cada toque na tela vale 2 minutos de leitura. Sem toque, a contagem espera. O Pisco percebe só que houve um toque, sem posição nem conteúdo. Se o aparelho não entregar esse sinal, a regra não se aplica.
- **App sozinho.** Com tela dividida ou janela flutuante, o leitor não pontua.
- **Tela de leitura.** No Kindle, Google Play Livros, Adobe Acrobat e ReadEra, biblioteca, loja e ajustes não pontuam depois que a tela do livro apareceu no dia. Os nomes das telas ainda não foram conferidos em aparelho. Outros leitores pontuam em qualquer tela.

O tempo que não pontuou aparece em **Meu dia**, e a notificação diz o motivo da espera. **Audiolivros.** Audible, Storytel, Libby e Blinkist entram como sugestão de ganho. Nesses apps, áudio tocando dispensa o toque e o app não precisa estar na tela: a escuta rende com outro app na frente, na tela inicial e com a tela apagada. Só não rende enquanto um app de gasto está à vista, e nenhum minuto conta duas vezes. A notificação mostra **Ouvindo** e o nome do app. O Android informa só se há áudio tocando, não de qual app. O Pisco atribui o áudio ao app de escuta que mantém a reprodução em segundo plano. Se esse app for pausado e demorar a encerrar a reprodução, o som de outro app pode contar por alguns minutos. Testado em 29/12 no emulador com um app de áudio de teste, ainda não no Audible em aparelho.

Vídeo em miniatura sobre o leitor não é detectado. Quem vira a página pelos botões de volume precisa tocar na tela a cada 2 minutos. O Pisco não acessa a conta da Amazon, não examina o conteúdo de outras telas e não comprova atenção ou compreensão.

## 3. Experiência principal

**Conhecer.** No primeiro uso, uma apresentação de três passos pede o nome, mostra a troca de 10 min de leitura por 20 min de saldo e deixa escolher os minutos iniciais entre 10, 15, 20 e 30. A pessoa pode pular. O botão final leva à seleção de apps.

**Passear.** Com os apps escolhidos, a tela inicial escurece uma vez e um foco ilumina um elemento por vez: saldo, apps que rendem, apps que gastam, jornada e o botão do controle. Cada parada tem um balão de duas frases, **Próximo** e **Pular**. Tocar em qualquer ponto avança. O passeio não aparece sobre a seleção de apps nem sobre os acessos, e pode ser repetido em **Ajustes**.

**Configurar.** A tela inicial também explica a troca em três passos e oferece **Encontrar meus apps**. O Pisco lê a lista de apps instalados e propõe os dois grupos já marcados. Leitores conhecidos, como Kindle, Play Livros, Kobo e leitores de PDF, entram em **Rendem pontos**. Redes sociais, vídeos e streaming de uma lista de apps conhecidos entram em **Gastam saldo**, junto com os jogos. Um app fora da lista não é sugerido só pela categoria que a loja atribui, porque ela marca navegador e e-mail como social. Mensagens, telefone, chamadas de vídeo, fotos e música nunca são sugeridos. A pessoa desmarca o que quiser e confirma. Nada é salvo antes disso. Um leitor ausente tem atalho para a loja. Depois, cada grupo continua editável pela busca completa.

**Ativar.** Uma tela guiada apresenta um acesso por vez: dados de uso, sobreposição e, a partir do Android 13, a notificação opcional. Cada passo diz para que serve, o que o Pisco não faz e o que tocar na tela do Android. O estado de cada acesso é lido do sistema. Ao conceder, o Pisco tenta voltar sozinho para o passo seguinte. Se a pessoa voltar sem conceder, o passo avisa que ainda falta ativar. Com os dois acessos obrigatórios, a pessoa confirma **Iniciar controle**. Se desistir ou pausar, a contagem deve ficar parada. A notificação oferece acesso rápido para pausar.

**Retomar.** Só uma pausa pedida pela pessoa desliga o controle. Se o processo for encerrado, o Pisco retoma a contagem na próxima abertura. Se o Android revogar um acesso, a tela inicial mostra **Falta um acesso** e leva de volta à configuração.

**Ganhar.** A pessoa abre o leitor diretamente ou usa **Ganhar agora**. O saldo entra em pacotes fechados: a cada 10 minutos de leitura, o pacote do nível é liberado inteiro, de uma vez. Antes disso nada entra. O pacote em andamento fica guardado ao longo do dia, soma entre leitores e sessões, e zera à meia-noite. A tela inicial e a pausa mostram quanto falta para fechar.

**Gastar.** O saldo cai durante o uso de qualquer app de gasto. O toque no personagem opcional mostra quanto resta. Na tela inicial, o cartão principal tem duas páginas. A padrão mostra a leitura de hoje, o pacote em andamento e o saldo. Deslizando para o lado aparece o uso dos apps de gasto e o saldo que resta. Tocar no cartão abre **Meu dia**, com o tempo por app, os ganhos adicionais e a comparação entre leitura e distração nos últimos 7 dias.

**Quando o saldo acaba.** O Pisco cobre o app de gasto com uma tela de pausa em tela cheia, com os olhos sonolentos e o nome do app pausado. Mostra quanto falta para o próximo ponto e oferece acesso a um app de ganho quando disponível. O usuário também pode abrir o Pisco, voltar ao início ou pausar o controle. O Android e alguns aplicativos podem limitar essa sobreposição.

## 4. Regras de incentivo

| Nível | Período automático | Leitura por pacote | Saldo do pacote | Saldo após 10 min sem gastos |
|---|---|---:|---:|---:|
| 1 | Dias 1 a 7 | 10 min | 20 min | 35 min |
| 2 | Dias 8 a 14 | 10 min | 15 min | 30 min |
| 3 | Dias 15 a 21 | 10 min | 12 min | 27 min |
| 4 | A partir do dia 22 | 10 min | 10 min | 25 min |

O dia 1 é a data local da primeira ativação com um app de ganho. A contagem segue dias de calendário. Fixar um nível preserva os ganhos anteriores. Voltar ao modo automático aplica a semana corrente. O plano permanece no quarto nível depois de alcançá-lo.

Toda meia-noite local renova o saldo inicial e zera consumo, pontos e frações diárias. Os apps escolhidos, ajustes e o plano permanecem. Um app só pode pertencer a um grupo por vez. Editar a lista não restitui minutos gastos.

### Jornada

- **Meta diária.** 10 minutos no dia em apps que rendem pontos. Não muda o saldo nem a taxa.
- **Sequência.** Conta os dias seguidos com a meta. Antes de bater a meta de hoje, a sequência até ontem continua valendo até a meia-noite. Um dia sem a meta zera.
- **Níveis do Pisco.** São doze: Piscadela, Olho aberto, Olho vivo, Curioso, Leitor de bolso, Devorador de capítulos, Coruja, Rato de biblioteca, Maratonista, Sábio, Lenda e Olhar de mestre. Sobem com a leitura acumulada, em pacotes de 10 min: 0, 1, 3, 6, 10, 15, 21, 28, 36, 45, 55 e 66 pacotes. O nível não muda a recompensa. Decisão minha de 28/12/2026 para atender ao pedido de mais níveis sem mexer na tabela que o usuário acabou de definir.
- **Cards colecionáveis.** Cada nível libera um card ilustrado do Pisco. A **Jornada** mostra a coleção, com os bloqueados apagados, e abre o card em tela cheia. Os cards têm quatro raridades, em faixas de três níveis: comum, raro, épico e lendário. As artes foram geradas pelo Codex a pedido do usuário e refeitas em 28/12/2026, com cena, luz e profundidade, porque a primeira leva ficou simples demais.
- **Revelação do card.** Ao subir de nível, a tela inicial abre o card novo virado. A pessoa toca, o card gira e mostra a arte, com raios e confete. Pedido do usuário em 28/12/2026. Se mais de um nível subiu, os cards aparecem um por vez.
- **Cores do Pisco.** Lima no começo, Céu no nível 3, Pêssego no 5, Lilás no 7, Rosa no 9 e Ouro no 12. Cada cor é uma dupla. A principal vale para os olhos da tela inicial e para a lateral nos apps que rendem. A segunda, sempre quente, entra na lateral nos apps que gastam saldo.
- **Olhos por situação.** Na lateral, os olhos mudam com o app aberto. No app que gasta, cor de gasto e olhar neutro. No app que está rendendo, cor principal e olhos sorrindo. No app que rende mas está em espera, cor principal e pálpebras pesadas. O toque mostra o saldo e, nos apps que rendem, quanto falta para o pacote fechar.
- **Fases de recompensa.** As quatro fases do plano de sete dias, antes chamadas de níveis, seguem com a tabela 20, 15, 12 e 10.
- **Conquistas.** Primeiro pacote, meta do dia, 3 e 7 dias seguidos, 1 e 5 horas no total, e níveis 5 e 12 do Pisco.
- **Histórico.** Os últimos 35 dias com uso ficam guardados no aparelho. Os totais não se perdem quando dias antigos saem.

### Atividades opcionais

- **Exercícios.** Desativados na interface por enquanto. O botão da tela inicial e a entrada em Outras atividades não aparecem. Quando voltarem, o padrão é 5 minutos por 10 minutos válidos em GPX ou TCX de hoje, ou por 1.000 passos contados com a tela do recurso ativa. Os dois métodos podem representar o mesmo treino. A orientação atual é usar apenas um por atividade.
- **Leitor interno.** A estante abre PDFs locais e um conto de exemplo. O desafio interno avalia tempo mínimo e uma pergunta sobre o texto. A recompensa própria começa em 20 pontos e cai 5 por semana até 5. Um trecho já recompensado não deve pontuar novamente.
- **Leitores externos.** Basta usar o app escolhido com o controle ativo. Não é necessário subir o livro, responder a um quiz, fornecer credenciais ou marcar um capítulo.

## 5. Critérios de aceite

| ID | Ação ou condição | Resultado observável |
|---|---|---|
| R01 | Primeira abertura com dados limpos | Saldo de 15 minutos, nível 1, controle parado e mascote lateral desativado |
| R02 | Buscar “PDF” e escolher um leitor instalado | Sugestões pertinentes e seleção salva. O mesmo app fica indisponível no grupo oposto |
| R03 | Recusar acesso de uso ou sobreposição | A contagem não começa. O usuário consegue retomar a configuração |
| R04 | Usar dois apps de ganho por 5 min cada, no nível 1 | Nada entra até o total chegar a 10 min. Ao fechar, entram 20 pontos de uma vez |
| R05 | Consumir 8 min em A e 7 min em B, com base de 15 e sem ganhos | Saldo zero para A e B. Apps neutros e leitores continuam acessíveis |
| R06 | Zerar e usar leitor por 10 min, nível 1, sem pacote em andamento | Liberar 20 minutos para qualquer app de gasto ao fechar o pacote. Com 9 min, nada é liberado |
| R07 | Bloquear a tela ou pausar o controle | Não computar o intervalo inativo. Validar a retomada no aparelho |
| R08 | Virar o dia 7 para o dia 8 em automático | Renovar a base e exibir 25 pontos por 10 min. No modo fixo, manter a taxa escolhida |
| R09 | Desativar o mascote e continuar monitorando | Não mostrar os olhos. O saldo continua funcionando e a pausa ainda aparece ao zerar |
| R10 | Tocar no mascote | Mostrar o saldo no balão. A fala só acontece se estiver ligada em Ajustes. Sem voz local, manter a resposta visual |
| R11 | Importar duas vezes os mesmos intervalos de treino | Suspenso enquanto os exercícios estiverem fora da interface. Cada intervalo válido conta uma vez. Confirmar o crédito no saldo compartilhado |
| R12 | Verificar o histórico do dia | Identificar a origem dos pontos e quais apps consumiram tempo, com unidades claras |
| R13 | Tocar em Encontrar meus apps com um leitor, uma rede social e um mensageiro instalados | Leitor marcado em Rendem pontos, rede social em Gastam saldo e mensageiro fora da lista. Nada é salvo até confirmar |
| R14 | Revogar o acesso ao uso com o controle ativo | A contagem para. A tela inicial indica o acesso que falta. Ao conceder de novo, o controle volta sem refazer a seleção |
| R15 | Encerrar o processo com o controle ativo e reabrir o Pisco | O controle volta sozinho. Depois de uma pausa pedida pela pessoa, continua pausado |
| R16 | Ler 10 min hoje depois de dois dias seguidos com a meta | Sequência passa de 2 para 3 e a conquista de três seguidos abre. O saldo segue a regra do nível |
| R17 | Abrir o Pisco com dados limpos | A apresentação aparece uma vez. Pular ou concluir não a mostra de novo. Voltar no primeiro passo sai do app sem pular |
| R18 | Instalar por arquivo no Android 15 ou posterior e abrir o acesso ao uso | A chave aparece cinza. Ao voltar, o Pisco explica a configuração restrita e abre a página do app para liberar. Depois de liberar, o acesso é concedido e o passo conclui |
| R19 | Concluir a escolha dos apps e os acessos pela primeira vez | O passeio aparece sobre a tela inicial, com o foco no cartão principal. Próximo percorre os elementos visíveis e rola a tela até cada um. Pular, Entendi ou Voltar encerram e ele não volta sozinho. Ajustes → Ver o passeio repete |
| R20 | Deixar o leitor aberto sem tocar por mais de 2 min, com o sinal de toque disponível | Os pontos param e a notificação mostra **Contagem em espera**. Um toque retoma. **Meu dia** soma o tempo sem pontuar |
| R21 | Abrir o leitor em janela flutuante ou tela dividida com outro app | O leitor não pontua. Se o outro app gasta saldo, o saldo cai |
| R22 | No Kindle, abrir um livro e voltar à biblioteca | A biblioteca não pontua. Voltar ao livro retoma |
| R23 | Abrir a tela inicial e deslizar o cartão principal para o lado | A primeira página mostra a leitura de hoje e quanto falta para fechar o pacote. A segunda mostra o uso dos apps de gasto e o saldo. Os pontos no topo indicam a página |
| R24 | Abrir **Meu dia** depois de alguns dias de uso | **Leitura × distração** mostra duas barras por dia, na mesma escala, e os totais de 7 dias |
| R25 | Ouvir um audiolivro no Audible e apagar a tela | O tempo continua contando enquanto o áudio toca. Pausar o áudio encerra a contagem |
| R26 | Fechar o primeiro pacote de leitura | O Pisco passa ao nível 2, a tela inicial avisa do card novo e a **Jornada** mostra dois cards abertos |
| R27 | Chegar ao nível 3 e escolher a cor Céu na **Jornada** | Os olhos da tela inicial e da lateral mudam de cor. Cores de níveis futuros ficam bloqueadas |
| R28 | Subir de nível e voltar à tela inicial | O card novo aparece virado. Um toque gira o card e mostra a arte, o nome e a raridade. **Continuar** fecha e o card passa a aparecer aberto na coleção |
| R29 | Dar play no Audible e ir para a tela inicial ou um app livre | O tempo continua contando e a notificação mostra **Ouvindo Audible**. Ao abrir um app de gasto, a escuta para de render e o saldo é gasto |
| R30 | Com os olhos ativos, abrir um app que rende e depois um que gasta | Os olhos aparecem na cor principal e sorrindo no primeiro, e na cor de gasto da dupla no segundo |

Os critérios descrevem o comportamento esperado. O registro do que foi efetivamente testado está em `docs/VALIDACAO.md`.

## 6. Como avaliar o piloto

A hipótese que mais vale testar é se a recompensa de 2 para 1 ajuda a iniciar a leitura sem aumentar o tempo gasto em distrações. Um limite de saldo acumulado continua em aberto. Na versão atual, 30 minutos de leitura no primeiro nível permitem 60 minutos adicionais.

| Pergunta | Medida proposta | Como obter no piloto |
|---|---|---|
| O impulso diminuiu? | Aberturas diárias dos apps de gasto | Usar os dados disponíveis no aparelho ou registro manual. A 0.4.0 não soma aberturas |
| A leitura virou rotina? | Dias com pelo menos 10 min de uso de leitores por semana | Registrar o total por leitor em Meu dia, antes da virada |
| O uso caiu? | Minutos diários de gasto e tempo total de tela | Comparar uma semana de referência e as quatro semanas do plano |
| A troca parece justa? | Períodos sem crédito, débitos incorretos e pausas indesejadas | Anotar o horário e a ação, sem registrar o conteúdo do leitor |

Essas medições são propostas para um piloto. A versão atual não envia telemetria nem mantém uma série semanal completa. Caso aumentem as aberturas ou o tempo total de uso, rever o incentivo antes de adicionar mais recompensas.

## 7. Limites desta versão

Ficam fora da entrega atual o login autenticado com Google, a biblioteca sincronizada do Kindle, a comprovação de leitura externa, o bloqueio inviolável, a sincronização em nuvem, o histórico semanal consolidado, a integração automática com plataformas de saúde e a versão para iOS. A prioridade é concluir a validação da instalação e da medição no Samsung.
