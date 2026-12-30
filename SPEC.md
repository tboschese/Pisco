# Pisco · Especificação técnica

**Android 0.4.0 · versionCode 6 · minSdk 28 · targetSdk 36**

O aplicativo combina um painel Java nativo com duas atividades complementares em WebView local. Não há servidor, conta ou sincronização. O app distribuído usa o pacote `br.com.capi.tempo`. A configuração do VS Code oferece também uma compilação isolada, `br.com.capi.tempo.dev`. A variante usa os mesmos fontes do aplicativo recuperado.

## 1. Fluxo em tempo de execução

1. `MainActivity` cria o painel. `Control.get` restaura as preferências, migra a base de tempo quando necessário e verifica a data.
2. No primeiro uso, `AutoSetup` mostra os dois grupos já sugeridos. `Control.available` lista os aplicativos com atividade de lançamento e classifica cada um com `Catalog.kind`, a partir do pacote e de `ApplicationInfo.category`. A confirmação grava os dois grupos com `Control.assign`. `AppPicker` continua editando um grupo por vez via `Control.choose`. `Readers` fornece nomes e tipos dos leitores. Serviços essenciais e o próprio pacote estão entre as exclusões.
3. `MainActivity.consent` abre `Setup`, que lê o estado real de cada acesso e conduz um passo por vez. `MainActivity.permission` abre a tela do Android e consulta o acesso a cada 600 ms por até 3 min. Quando ele é concedido, tenta trazer a atividade de volta. O Android pode recusar essa volta. Nesse caso `onResume` atualiza o passo. Depois da confirmação, `startMonitoring` ativa o estado e solicita o início do serviço. A notificação é pedida em Android 13 ou posterior e pode ser pulada. Com os acessos já concedidos, `MainActivity.resume` inicia direto. Em apps instalados por arquivo, o Android 15 ou posterior deixa as chaves de acesso ao uso e de sobreposição cinzas até a pessoa escolher Permitir configurações restritas na página do app. Um app comum não consegue ler o modo dessa trava. `Access.sideloaded` identifica a instalação por arquivo pela origem do pacote e `Setup` mostra o caminho com um atalho para `MainActivity.appInfo`. A mesma orientação aparece em qualquer aparelho quando a pessoa volta sem conceder. A instalação por `adb` não tem essa trava.
4. `FocusService` chama `startForeground` e consulta `UsageStatsManager` em uma thread de trabalho. `UsageTracker` divide a janela em intervalos de primeiro plano. `Control.account` descarta trechos anteriores à meia-noite ou à última mudança de configuração. `UsageTracker.post` entrega a `Budget.apply` o gasto e a parte do ganho que tem contexto, e a `Budget.skip` o resto.
5. Na thread da interface, `FocusService.update` decide se deve exibir os olhos, esconder a sobreposição ou mostrar a pausa. A notificação reflete o ganho e os minutos restantes. `QuickPanel` atualiza os valores quando a atividade está em primeiro plano.
6. Pausar ou perder o acesso encerra o serviço e remove as janelas. O serviço retorna `START_NOT_STICKY`. `Control.wanted` guarda a intenção. Só a pausa pedida pela pessoa, na tela inicial, na notificação ou na tela de pausa, a desliga. Depois de encerramento do processo, atualização ou reinício do aparelho, `MainActivity.onResume` reinicia o serviço se a intenção estiver ligada e os acessos presentes. O serviço ainda não volta sozinho sem a pessoa abrir o Pisco.

## 2. Mapa de código

O caminho comum das classes é `src/br/com/capi/tempo/`.

| Componente | Contrato e dependências |
|---|---|
| `Budget.java` | Regras de saldo em Java puro, sem relógio ou API do Android. Recebe a data e os intervalos como argumentos |
| `Journal.java` | Histórico em Java puro: meta diária, sequência, totais, semana e conquistas. `Budget.rollover` arquiva o dia antes de zerar |
| `Onboarding.java` | Apresentação do primeiro uso em três passos. Termina em `QuickPanel.autoSetup` |
| `Tour.java` | Passeio guiado sobre a tela inicial. Entra na janela da atividade, desenha a área escura com um recorte no elemento em foco e rola o painel até ele. `MainActivity.onWindowFocusChanged` abre uma vez, com apps escolhidos e sem diálogo na frente. `QuickPanel.tour` define as paradas e pula as ocultas |
| `UsageTracker.java` | Ordenação, estado de tela e atividade, app ao lado, corte temporal e distribuição de intervalos entre gasto, ganho e espera |
| `Attention.java` | Instante do último toque e se há áudio tocando, em Java puro. Diz que parte de um intervalo conta para o ganho |
| `Levels.java` | Níveis do Pisco em Java puro: nomes, pacotes por nível, cores e o nome do recurso de cada card. Usa a leitura acumulada de `Journal.totalRead` e não altera `Budget` |
| `Reveal.java` | Revelação do card ao subir de nível: verso, frente com número, raridade e nome, giro, raios e confete. Também desenha a frente usada na coleção |
| `Slides.java` | Páginas do cartão principal. Cada página ocupa a largura do cartão e o gesto para na mais próxima |
| `Control.java` | Objeto único no processo. Sincroniza a contabilidade, controla a configuração e salva em `SharedPreferences` |
| `FocusService.java` | Observa o primeiro plano, mantém a janela de 1 px que avisa dos toques, publica a notificação e controla a janela de pausa |
| `Access.java` | Verifica `GET_USAGE_STATS` e `Settings.canDrawOverlays` |
| `QuickPanel.java` | Saldo, resumo diário, modos, minutos de base e atalhos para leitores |
| `Catalog.java` | Sugestão de grupo em Java puro. Leitores conhecidos rendem. Redes sociais, vídeos e streaming de uma lista de pacotes conhecidos gastam, e a categoria de jogo também. As categorias social e de vídeo não decidem nada, porque a loja as atribui a navegador, e-mail, players e editores. Uma lista de apps livres vence a categoria |
| `AutoSetup.java` | Primeira seleção com os dois grupos sugeridos e confirmação única |
| `Setup.java` | Configuração guiada dos acessos, com estado lido do sistema |
| `AppPicker.java` e `Readers.java` | Filtros de busca, exclusividade, seleção e loja |
| `PauseScreen.java` | Tela de pausa em tela cheia sobre o app de gasto |
| `Eyes.java` e `Icons.java` | Olhos do mascote em vetor com três humores. Ícones dos apps lidos fora da thread da interface |
| `Art.java` e `res/drawable-nodpi/` | Cinco ilustrações WebP de 720 px carregadas pelo nome. Se o recurso faltar no pacote, entram os olhos em vetor |
| `Page.java` | Página em tela cheia usada por Meu dia, Níveis e Ajustes |
| `Sidekick.java` | Arraste lateral, cor e expressão por situação, consulta visual do saldo e voz local em português, preferencialmente pt-BR |
| `Playback.java` | Apps de escuta com reprodução em segundo plano, pelos eventos de serviço em primeiro plano. Java puro |
| `MainActivity.java` | Ciclo de vida, permissões, transição para o leitor ou exercício e ponte JavaScript |
| `assets/app.js` e `assets/rules.js` | Estante local, exercícios, desafios por trecho, processamento de treino e interface do WebView |
| `res/` e `assets/` | Ícones, tema, fontes, PDF.js, arquivos de suporte e licenças |

## 3. Modelo de tempo e saldo

Defina `M = 60 000` milissegundos. As quantias inteiras de tempo são `long`. O cálculo nativo não usa ponto flutuante. O dia é a data local convertida em `epochDay`.

```text
nível automático = limitar(1 + piso((dia − início) / 7), 1, 4)
taxa = [200, 150, 120, 100][nível − 1]
pacote = 10 × M
progresso = progresso anterior + duração válida em ms
pacotes fechados = piso(progresso / pacote)
progresso guardado = progresso módulo pacote
bônus novo em ms = pacotes fechados × pacote × taxa / 100
saldo = máximo(0, base + bônus total + ajuste por redução − consumo total)
```

- O nível é 1 antes de haver data de início. `mode = 0` usa o calendário. Valores de 1 a 4 fixam o nível. Alterar o modo não recalcula pontos anteriores.
- O saldo entra em pacotes fechados. Com 9 min 59,999 s de leitura nada é liberado. Mais 1 ms em qualquer app de ganho fecha o pacote e libera 20 min no nível 1. Vale o nível do momento em que o pacote fecha.
- `bonus` inclui pontos de apps e de atividades adicionais. `appBonus` é a parcela de apps. Somar as duas parcelas novamente duplicaria o crédito.
- Um intervalo de gasto consome o menor valor entre sua duração e o saldo atual. Ao reduzir a base abaixo do consumo já registrado, `excess` compensa o excesso. Os próximos pontos continuam utilizáveis.
- `rollover` zera os mapas de consumo e de ganho, os identificadores de crédito do dia, o pacote em andamento, o ajuste e os bônus. Mantém base, grupos, modo e início do plano.
- `Budget.credit` rejeita identificador vazio, repetido no dia ou maior que 300 caracteres e valores fora de 1 a 100.000 minutos. Esse limite técnico da ponte não define um teto diário de ganho.
- A formatação do painel arredonda milissegundos para cima em segundos. Saldo e consumo formatados separadamente podem apresentar diferença de 1 segundo na soma. Usar os valores brutos nas asserções.

### Exemplo de regressão

| Evento | Pontos de apps acumulados | Gasto acumulado | Saldo |
|---|---:|---:|---:|
| Dia novo | 0 | 0 min | 15 min |
| Leitor A por 5 min | 0 | 0 min | 15 min |
| Leitor B por 4 min 59 s | 0 | 0 min | 15 min |
| Mais 1 s em um leitor | 20 | 0 min | 35 min |
| App de gasto por 17 min | 20 | 17 min | 18 min |
| Outro app de gasto por 30 min | 20 | 35 min | 0 min |
| Leitor por 10 min | 40 | 35 min | 20 min |

## 4. Precisão e falhas

A consulta ocorre aproximadamente a cada 850 ms com tela ativa e a cada 1.500 ms durante inatividade. No regime normal a janela busca eventos desde 2.500 ms antes da consulta anterior até o instante atual. O cursor de intervalos evita dupla contagem e o rastreador ignora eventos mais antigos que o último já visto. A troca de atividade dentro do mesmo pacote preserva a atividade mais recente quando chega um evento de parada da anterior.

O monitor exige tela interativa e desbloqueada. Eventos de bloqueio, tela apagada, consultas indisponíveis e exceções descartam o estado corrente. `safeGap` rejeita duração negativa, lacuna superior a 30 s ou divergência superior a 1.500 ms entre o relógio civil e o monotônico. Cada descarte é um reset. O cursor de tempo passa para aquele instante e nada anterior a ele rende ou gasta.

**Reconstrução após reset.** A primeira consulta desbloqueada depois de um reset recua 12 h uma única vez, em `UsageTracker.window`. Os eventos anteriores ao reset refazem só o app em primeiro plano. A última retomada vale se depois dela não houver pausa ou parada da mesma atividade, tela apagada, bloqueio ou desligamento. Esses eventos não movem o cursor nem marcam tela ou bloqueio, porque o serviço só consulta depois de conferir o aparelho. O app recuperado conta a partir do fim dessa consulta. Eventos posteriores ao reset seguem a regra normal. As 12 h cobrem uma sessão contínua sem troca de app e alcançam no máximo um arquivo diário anterior do Android. Se a retomada for mais antiga, o rastreador fica vazio até o próximo evento.

**Risco conhecido.** Antes, o reset descartava para sempre a retomada do app que já estava aberto e a contagem só voltava em uma nova retomada. Acontecia após lacuna superior a 30 s, falha de consulta ou quando uma consulta ainda bloqueada caía entre a retomada e o aviso de desbloqueio. A lógica foi corrigida e está coberta por `UsageTrackerTest` e `ReplayTest`, sem aparelho. Falta confirmar no telefone a ordem real dos eventos no desbloqueio, se o travamento do emulador tinha essa causa e o tempo da busca de 12 h. Qualquer ajuste continua proibido de criar crédito ou gasto retroativo em períodos bloqueados ou desconhecidos.

Os códigos de tela do rastreador estavam trocados em relação a `UsageEvents.Event` da plataforma 36, em que 15 é tela interativa e 16 é não interativa. Um evento de tela acesa posterior ao último reset marcava a tela como apagada e recusava as retomadas até o reset seguinte. É provável em desbloqueio rápido, ainda sem confirmação no aparelho. Os códigos foram corrigidos.

**Contexto do ganho.** Três regras valem só para apps que rendem. O tempo recusado vai para `Budget.waiting`, zera na virada do dia e aparece em **Meu dia**. `Control.hold` guarda o motivo atual para a notificação.

- *Toque.* `FocusService.watch` mantém uma janela de 1 px com `FLAG_WATCH_OUTSIDE_TOUCH`. O Android entrega `ACTION_OUTSIDE` a cada toque em janelas abaixo dela, sem posição quando a janela é de outro app. `Attention` guarda só o instante. Cada toque vale `GRACE`, 120 s. O desbloqueio conta como presença. Enquanto nenhum toque de outro app foi visto desde o início do serviço, tudo conta, para que um aparelho que não entregue o sinal não zere o ganho. No Android 12 ou posterior o toque alheio é reconhecido pela posição zerada. Toques na barra de status, na barra de navegação e no teclado não chegam.
- *Audiolivros.* `Readers.audio` marca os apps de escuta. `FocusService` consulta `AudioManager.isMusicActive` a cada ciclo. Com áudio tocando, o app de escuta dispensa o toque. O sinal não diz qual app toca. `Playback` descobre isso pelos eventos de uso `FOREGROUND_SERVICE_START` e `FOREGROUND_SERVICE_STOP`, 19 e 20, que existem a partir do Android 10 e chegam pela mesma consulta: o app de escuta com um serviço em primeiro plano aberto é quem segue tocando fora da tela, e com mais de um vale o que começou por último. Repetir eventos em ordem leva ao mesmo estado, então as janelas sobrepostas não exigem filtro. Com o aparelho desbloqueado, `UsageTracker.post` recebe esse app em `playing`: ele ganha os intervalos em que o app da frente é livre e a parte que um app que rende na frente não pontuou. App de gasto à vista bloqueia a escuta. O app de escuta dividindo a tela com um app livre também pontua. Com a tela apagada ou bloqueada, `hear` consulta só esses eventos, no máximo a cada 10 s e apenas com áudio, e `Control.listen` credita cada ciclo. No Android 9 fica a reserva antiga: `listening` guarda o app de escuta que estava sozinho na frente quando a tela apagou, até 30 s de silêncio, uma lacuna ou o desbloqueio. `Control.heard` guarda o app que rende fora da tela no instante, para a notificação e os olhos, e o pacote em andamento é salvo a cada 5 s também nesse caso. Limite conhecido: um tocador pausado que demora a sair do primeiro plano recebe o áudio de outro app nesse intervalo. Testado em 29/12 no emulador com um app de teste. Sem teste com o Audible em aparelho.
- *App sozinho.* `UsageTracker` guarda em `beside` o app que continuava retomado quando outro entrou. Na troca comum a pausa do anterior chega em seguida. Em tela dividida ou janela flutuante ela não chega, e o trecho sai com `beside` preenchido. Uma pausa perdida se desfaz na troca seguinte ou no bloqueio. Vídeo em miniatura fica pausado para o Android e não aparece aqui.
- *Tela de leitura.* `Readers.page` compara o nome simples da atividade com um trecho conhecido: `BookReaderActivity` no Kindle, `ReadingActivity` no Google Play Livros, `ViewerActivity` no Adobe Acrobat e `ReadActivity` no ReadEra. `Budget.reading` só passa a recusar as outras telas depois de ver a tela de leitura no dia, em `strict`, que não é salvo. Os nomes vieram de memória e faltam ser conferidos em aparelho. Se um nome estiver errado, nada muda para aquele leitor.

A pausa usa `TYPE_APPLICATION_OVERLAY`. A partir do Android 11 a janela cobre também as barras do sistema e o conteúdo recua pelos insets. Não suspende o pacote de terceiros. Os olhos aparecem quando o recurso está ativo, o app pertence a um grupo e a pausa não está sendo mostrada. `FocusService.update` passa a situação para `Sidekick.mode`: `SPEND` no app de gasto, `EARN` no app que rende e está pontuando ou com a escuta rendendo, e `WAIT` no app que rende em espera. A cor vem da dupla, `Control.spendTint` no gasto e `Control.tint` nos outros, e a expressão acompanha: pálpebra de baixo erguida no ganho e a de cima pesada na espera. Nos apps que rendem o balão também mostra quanto falta para o pacote fechar. `Sidekick` prefere voz pt-BR sem rede e mantém a informação visual se a voz estiver indisponível. A fala começa desligada. A preferência `quietVoice` marca a migração que desliga a fala antiga, ligada por padrão.

## 5. Persistência e compatibilidade

| Local | Dados |
|---|---|
| Preferências `control` | `day`, `exchangeBase`, `bonus`, `appBonus`, `pack`, `excess`, `planStart`, `levelMode` |

A preferência `pack` guarda o tempo lido no pacote em andamento. Ela substitui `progress100`, que era a fração de um ponto multiplicada pela taxa. Na primeira leitura sem `pack`, o valor antigo é dividido pela taxa atual e `progress100` é removida.

Os cards ficam em `res/drawable-nodpi/card_01.webp` a `card_12.webp`. `QuickPanel.cardArt` usa os olhos em vetor se uma imagem faltar. `skin` guarda a cor escolhida, `Control.tint` a cor em uso e `Control.spendTint` o par dela para o gasto, de `Levels.SPENDING`, ambas já validadas pelo nível. `seenLevel` é o último nível com o card já revelado. Enquanto ele fica abaixo do nível alcançado, `QuickPanel.reveal` abre `Reveal.show` para o nível seguinte, um por vez. Sem pedido da pessoa, a revelação espera a tela inicial em foco e o passeio concluído. Fechar a revelação grava o nível em `Control.sawLevel`, que nunca passa do nível alcançado nem volta atrás. Na coleção, um card ainda não revelado aparece virado.

A raridade vem de `Levels.rarity`: comum nos níveis 1 a 3, raro nos 4 a 6, épico nos 7 a 9 e lendário nos 10 a 12. Ela só muda a cor da borda e o texto do card. A animação usa `ValueAnimator`, sem biblioteca externa, e todos os animadores são cancelados ao fechar.
| Mesmas preferências | Grupos `selected` e `earning`, identificadores `credited`, nomes `names` e totais por pacote `usage` e `reading` |
| Preferências de interface | `pet`, `voice`, `quietVoice`, `left`, `y`, `notificationAsked`, `wanted`, `onboarded`, `toured`, `skin` e `seenLevel` |
| Perfil e histórico | `profileName` e `journal`, um texto `v1` com totais, sequência em curso e até 35 dias |
| WebView | `localStorage` na chave `capi-v1` e IndexedDB `capi-livros` |

`Control` salva nas mudanças de estado, nos créditos e aproximadamente a cada 5 s enquanto há um app monitorado. Um encerramento abrupto pode perder uma fração recente. A primeira leitura sem `exchangeBase` aplica a nova base de 15 min. A seleção de gasto prevalece se dados antigos trouxerem grupos sobrepostos. Uma variante com outro pacote possui armazenamento independente.

## 6. Leitura interna e exercícios

Os exercícios estão fora da interface. `QuickPanel.EXERCISES` e `EXERCISES` em `assets/app.js` valem `false` e escondem o botão da tela inicial, a entrada em Outras atividades e as menções na pausa e em Meu dia. As telas, `rules.js` e os testes continuam no pacote. Para reativar, mude as duas constantes juntas.

A origem local é `https://appassets.androidplatform.net/`. O cliente intercepta os arquivos empacotados. O WebView restringe navegação, acesso a arquivos, conteúdo misto e geolocalização. A interface exposta se chama `PiscoControl`.

| Chamada | Efeito |
|---|---|
| `status()` | JSON com `limit` e `bonus` em minutos, `used` e `left` em segundos |
| `reward(id, minutes)` | Solicita crédito adicional e retorna um booleano |
| `close()` | Retorna ao painel pela thread da interface |

O leitor interno usa texto extraível, tempo com foco e uma questão de lacuna. O plano interno conta semanas desde a criação do próprio plano e usa 20, 15, 10 e 5 pontos. É independente das taxas de tempo externo. Os intervalos de páginas remunerados são mantidos no armazenamento web.

GPX e TCX são processados no aparelho. `rules.js` filtra intervalos positivos de até 120 s e usa o movimento, a distância ou a frequência cardíaca conforme os registros disponíveis. Os intervalos são unidos antes do cálculo. O contador de passos depende do sensor de movimento no WebView. Falta validar a disponibilidade no Samsung e o risco de crédito duplicado entre métodos diferentes.

## 7. Compilação e segurança operacional

- `dev.sh` reúne diagnóstico, testes e instalação. `scripts/env.sh` resolve as ferramentas no Mac ou Linux. `scripts/manifest-dev.sh` produz uma cópia do manifesto com identificador de desenvolvimento, nome Pisco Dev e componentes Java completos.
- `bundle.sh` gera `build/Pisco.aab` para a Google Play com `aapt2 link --proto-format`, D8 e bundletool, assina com a chave de upload guardada fora do repositório e valida pacote, identificador e ausência de depuração. `bash dev.sh bundle` roda os testes antes. O roteiro está em `docs/PLAY.md`.
- `build.sh` chama AAPT2, compilador Java, D8, zipalign e apksigner. A variante Dev mantém a definição original de classes. Antes de publicar o APK local em `build/`, o script verifica assinatura, alinhamento, pacote e atividade inicial.
- O AndroidManifest declara dados de uso, sobreposição, serviço em primeiro plano de uso especial e notificações. O APK original não solicita internet ou serviço de Acessibilidade. Preserve a explicação e a revogação das permissões.
- As fontes, mapas de caracteres e dependências de PDF mantêm as respectivas licenças em `assets/`. Os binários anteriores ficam separados. A chave de teste é gerada localmente e não faz parte da entrega.
- Consulte [Validação](docs/VALIDACAO.md) para evidências e [Backlog](docs/BACKLOG.md) para pendências. O código ativo está na raiz do projeto, fora de `historico/`.
