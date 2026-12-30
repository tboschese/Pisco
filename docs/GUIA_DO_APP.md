# Pisco para Android · 0.4.0

Escolha onde ganhar pontos e onde gastá-los. Todo dia começa com 15 minutos livres para dividir entre os apps de gasto. Cada ponto ganho acrescenta um minuto, e os pontos entram em pacotes: fechou 10 minutos de leitura, o pacote é liberado de uma vez. No nível 1, dez minutos no Kindle acrescentam 20 minutos. Se ainda não houve gasto, o saldo chega a 35 minutos. A leitura pontua com o leitor sozinho na tela e pelo menos um toque a cada 2 minutos. Biblioteca e loja dos leitores conhecidos não pontuam. Em apps de audiolivro, como o Audible, vale o áudio tocando, mesmo com outro app na frente ou com a tela apagada. Só não rende enquanto um app de gasto está na tela. Com os olhos da lateral ativos, eles sorriem na cor principal nos apps que rendem e trocam para a cor de gasto nos apps que consomem saldo.

O cartão principal da tela inicial mostra a leitura de hoje. Deslize para o lado para ver o uso dos apps de gasto e o saldo. Toque nele para abrir **Meu dia**, que compara leitura e distração nos últimos 7 dias.

## Como começar

1. Extraia o instalador e abra Pisco-0.4.0.apk. Se o instalador apresentar um alerta de segurança, confira a mensagem. O ZIP do código é separado. O projeto usa o identificador e o certificado de teste da versão 0.3.1.
2. Toque em **Rendem pontos**. Selecione os aplicativos que você deseja incentivar. O Pisco sugere Kindle, Google Play Livros, Adobe Acrobat Reader, Librera e Xodo. Os leitores instalados aparecem destacados. Os cartões de loja abrem a Play Store ou o navegador. Depois de instalar um leitor, reabra a lista para selecioná-lo. A busca aceita nomes e PDF.
3. Em **Gastam saldo**, marque os aplicativos em que quer limitar o tempo. Para mudar um app de grupo, retire-o do primeiro, salve e marque-o no outro. Os apps que ficam de fora não consomem nem rendem pontos. O Pisco exclui da lista diversos serviços essenciais, como o app de telefone padrão e as configurações.
4. Toque em **Iniciar controle**. Leia a explicação antes de conceder **Acesso aos dados de uso** e **Aparecer sobre outros apps**. Após cada ajuste, volte ao Pisco e confirme o início. A notificação permite acompanhar e pausar o controle. É possível pausar na tela inicial do Pisco a qualquer momento.
   Se a chave aparecer cinza ou o Android avisar que a configuração é restrita, toque nela e em **OK**. Depois abra **Configurações**, **Apps**, **Pisco**, toque nos três pontos no canto de cima e em **Permitir configurações restritas**. O Pisco mostra esse caminho e um atalho quando você volta sem conceder. Isso acontece em apps instalados por arquivo.
5. Leia no aplicativo escolhido. Não é preciso enviar arquivos, conectar sua conta ou responder a perguntas para receber pontos pelo uso de outro app. O Pisco mede o tempo em primeiro plano com a tela ligada e desbloqueada. Esse tempo inclui menus e páginas paradas. Ele não verifica sua atenção, o conteúdo ou a compreensão. Escolher o navegador também contará o tempo em outros sites.
6. Toque no saldo ou em **Meu dia** para ver como o tempo foi distribuído. Quando o saldo acaba, uma tela de pausa oferece um atalho para um app que rende pontos. O saldo é o mesmo para todos os apps de gasto. Os demais continuam disponíveis.

## Níveis do Pisco

O nível do Pisco sobe com a leitura acumulada, em pacotes de 10 minutos, e vai de 1 a 12. Cada nível libera um card colecionável, e alguns liberam cores para os olhos do Pisco. Quando o nível sobe, o card novo aparece virado na tela inicial. Toque nele para revelar. Toque no cartão do nível na tela inicial para abrir a **Jornada**, ver a coleção e trocar a cor. O nível não muda a recompensa.

## Fases de recompensa

| Fase | Leitura para fechar um pacote | Pontos do pacote | Saldo com os 15 min iniciais e sem gastos |
| --- | --- | --- | --- |
| 1 | 10 min | 20 | 35 min |
| 2 | 10 min | 15 | 30 min |
| 3 | 10 min | 12 | 27 min |
| 4 | 10 min | 10 | 25 min |

Na **Jornada**, toque em **Ajustar recompensa** para escolher entre o plano semanal e uma fase fixa. O modo automático começa na fase 1 quando o controle é ativado com um app de ganho. Ele muda a cada sete dias de calendário local e permanece no nível 4 ao chegar lá. O calendário continua correndo no modo manual. Voltar ao modo automático aplica o nível correspondente à data atual. As mudanças preservam os pontos já conquistados e o progresso parcial.

Os minutos de apps de ganho diferentes se acumulam no mesmo pacote, mesmo com pausas no meio. À meia-noite local, os pontos, o pacote em andamento e o consumo do dia são zerados. As escolhas e o nível são mantidos. Retirar um app de um grupo não apaga o consumo ou os ganhos anteriores daquele dia. Em **Ajustes**, é possível alterar a base diária (0 a 1.440 minutos), ativar os olhos do Pisco na lateral, ligar a fala do saldo ao toque e rever o passeio pela tela inicial, que aparece sozinho uma vez depois da primeira configuração. A fala começa desligada e, se ligada, precisa de uma voz local em português.

A atualização da versão 0.3.1 preserva os apps de gasto, o acervo e os ganhos registrados. Na primeira abertura da versão 0.4.0, o valor inicial passa a ser 15 minutos. O controle requer uma nova ativação.

## Outras atividades

Os exercícios estão desativados por enquanto e o botão **Exercícios** não aparece. Quando voltarem: importe um GPX ou TCX de hoje ou use o contador de passos com o app aberto. O padrão é de 5 pontos por 10 minutos de treino registrado ou 1.000 passos. Use uma única forma de pontuar a mesma atividade. Os sensores variam por aparelho.

O leitor interno anterior continua em **Ajustes → Meus PDFs no Pisco**. Os desafios de capítulo internos são opcionais e têm recompensa própria. O controle de outros apps, o saldo e os níveis são nativos. Somente o leitor interno e os exercícios usam o Android System WebView.

## Limites e privacidade

O Pisco não solicita internet, acesso à conta da Amazon nem serviço de Acessibilidade. A consulta aos eventos de uso permite identificar o app em primeiro plano. Os dados de uso são processados no aparelho. Ficam salvos os totais de tempo dos apps selecionados, as configurações e os registros de atividades. O Pisco não recebe o PDF aberto em outro aplicativo.

O controle depende dos eventos enviados pelo Android. Bloqueios de tela, tela dividida e trocas rápidas podem causar pequenas diferenças. O Pisco descarta lacunas longas e não importa tempo anterior ao início do controle. A pausa é uma janela sobre o app, sem suspender o pacote. Alguns aplicativos impedem sobreposição. Após reinício do telefone, atualização ou encerramento do serviço pelo sistema, inicie o controle novamente.

## Desenvolvimento

Use JDK 21, Node.js 22 ou superior, zip, Android SDK Platform 36 e Build Tools 36.0.0. Configure ANDROID_HOME para a raiz do SDK. Execute bash test.sh e depois bash build.sh. A compilação cria build/Pisco.apk e usa uma chave local de teste. A chave privada dos APKs fornecidos não acompanha o projeto. Para distribuir versões próprias, mantenha uma chave de assinatura adequada.

Budget.java contém o saldo e os níveis. UsageTracker.java reparte o tempo entre eventos. FocusService.java acompanha o primeiro plano. QuickPanel.java e AppPicker.java são a interface nativa. Os testes de lógica cobrem frações, níveis, exclusão mútua, transições, bloqueio, virada de dia, crédito adicional e consumo compartilhado. O leitor e os exercícios têm testes separados de lógica. O comportamento no dispositivo depende das permissões e do sistema.
