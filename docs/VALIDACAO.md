# Validação do Pisco

## O que foi verificado

| Verificação | Evidência | Limite |
|---|---|---|
| APK de referência 0.4.0 | Assinatura e alinhamento verificados na entrega anterior. O arquivo recuperado tem o mesmo SHA-256 do APK enviado ao emulador | Não confirma a instalação no Samsung |
| Android 17 emulado | Atualização via ADB sobre 0.3.1, tela inicial com 15 min e configuração dos grupos | O teste usou Relógio e Galeria, sem Kindle instalado |
| Contagem emulada | A primeira tentativa coincidiu com travamento da interface do sistema e ficou sem crédito. A segunda chegou a 18 min com 3 pontos. A Galeria reduziu o saldo para 16 min 32 s | Falha intermitente ainda em investigação |
| Lógica 0.4.0 | 23 casos de saldo, transições, leitor, exercícios, ponte e reprodução de 100.000 intervalos sintéticos | O relógio e os eventos reais variam por aparelho |
| Configuração restrita 27/12 no Samsung, Android 15 informado pelo usuário | Instalação por arquivo. O acesso ao uso não foi autorizado e a opção Permitir configurações restritas não foi encontrada na página do app | Pendente. Conferir com o toque prévio na chave cinza e com o Bloqueador automático desligado. Caminho garantido previsto: instalar e liberar por `adb` com o aparelho no USB |
| Teste interno da Play 28/12 | App criado no Console, `build/Pisco.aab` aceito como versão 6 (0.4.0), API 28 ou superior, SDK de destino 36. Faixa ativa com uma lista de testadores | A página do app passou a existir na Play cerca de meia hora depois da primeira publicação. A versão 7 (0.4.1) foi publicada em seguida. Instalação no Samsung pendente |
| Passeio guiado 28/12 no emulador Android 15 | Com dados limpos: sem passeio na tela inicial vazia, na seleção de apps e nos acessos. Depois de Iniciar controle, o passeio abriu sozinho e percorreu as cinco paradas. Entendi encerrou e ele não voltou ao reabrir. Ajustes repetiu e Voltar encerrou sem sair do app | Não conferido em Android 9 a 14, em tela pequena nem com fonte ampliada |
| Contexto do ganho 28/12 no emulador Android 15 | Build Dev com o Relógio como app que rende. Um toque e 2 min depois a notificação passou de **Ganhando pontos** para **Contagem em espera**, e um toque retomou. Em 2 min entraram 4 pontos no nível 1. **Meu dia** mostrou 4 min 27 s de uso e 1 min 31 s sem pontuar | O aviso de toque chega sobre outro app e com posição zerada. O Android puro passa a mostrar o aviso do sistema de que o app está sobre outros apps enquanto o controle está ativo. Tela dividida e tela de leitura ficaram só nos testes de lógica. Falta o Samsung |
| Configuração restrita 27/12 no emulador Android 15 | Instalação marcada como arquivo local e trava ligada por `appops`. A chave de acesso ao uso ficou cinza. O Pisco mostrou o caminho, abriu a página do app, a opção Permitir configurações restritas liberou a chave e o passo concluiu | Reproduz o relato de que o aparelho não autorizava o acesso ao uso. Falta confirmar os nomes dos menus na One UI |
| Experiência 27/12 no emulador Android 15 | Build Dev instalado. Primeiro uso, sugestão automática com YouTube em Gastam saldo, configuração guiada com volta automática após acesso ao uso e sobreposição, pedido de notificação, início do controle, 1 ponto após cerca de 25 s no Relógio, tela de pausa sobre o YouTube com saldo zero, aviso de acesso revogado e retomada | Depois, as cinco ilustrações e as páginas Meu dia, Níveis e Ajustes foram conferidas por captura de tela. Sem leitores instalados no emulador. A volta automática e os atalhos de permissão podem se comportar de outro modo na One UI |
| Rodada de 27/12 à noite no emulador | Apresentação de três passos com nome, seletor de conta aberto e cancelado sem perder a apresentação, cartão de jornada na tela inicial, página Jornada com semana, níveis e conquistas. Após a correção do rastreador, 12 s de uso, 8 s de tela bloqueada e 22 s de uso somaram 34 s | O seletor de conta não foi concluído por falta de conta Google no emulador. Sequência e conquistas só foram exercitadas nos testes, sem virada de dia real |
| Projeto de desenvolvimento | Testes com Java 21 e Node 24, tarefas do editor e transformação do manifesto Dev | SDK Android 36 ausente na preparação deste pacote. O build Dev e seu teste físico estão pendentes |

## Instalação no Mac e no Samsung

1. No terminal do VS Code, execute `bash dev.sh test` e `bash dev.sh check`. Instale as dependências que faltarem seguindo o README.
2. Rode `bash dev.sh build`. Confirme o arquivo `build/Pisco-Dev.apk` e o identificador `br.com.capi.tempo.dev` na saída. Esta etapa não instala nada.
3. Se optar pelo USB, use um aparelho de teste autorizado. Com a depuração USB autorizada no aparelho e um cabo de dados, execute `bash dev.sh devices`. O destino precisa aparecer como `device`. Se houver mais de um, selecione explicitamente com `ANDROID_SERIAL=SERIAL_DO_APARELHO bash dev.sh install`.
4. Com um destino autorizado, rode `bash dev.sh install`. Registre o texto completo retornado pelo instalador, especialmente se aparecer `INSTALL_FAILED_…`. O comando não remove o app anterior.
5. Se a instalação funcionar, abra **Pisco Dev** no telefone. Confira os 15 minutos antes de configurar os acessos. Se falhar, registre modelo, versão do Android, método de instalação, código e tamanho do APK. Oculte números de série ao compartilhar saídas.

O relato inicial foi de primeira instalação com a mensagem “App não instalado” e botão OK. A causa está em aberto. Se o arquivo sequer abrir, compare o tamanho e o hash com o inventário antes de investigar permissões. A confirmação do sistema, o acesso de uso e a sobreposição são etapas distintas. Evite apagar dados ou desativar proteções do aparelho para diagnosticar o problema.

## Teste funcional no telefone

| Caso | Procedimento | Esperado |
|---|---|---|
| Ativação | Selecionar Kindle e um leitor de PDF. Escolher dois apps de gasto. Conceder acessos e iniciar | Controle ativo. Nenhum app nos dois grupos |
| Ganho | Medir 60 s em um leitor no nível 1 | Aproximadamente 2 pontos, considerando as transições. Conferir os segundos em Meu dia |
| Leitura parada | Abrir um livro, tocar uma vez e deixar o aparelho aceso por 4 min | Os pontos param 2 min depois do toque. A notificação mostra **Contagem em espera**. Um toque retoma |
| Fora do livro | No Kindle, abrir um livro, voltar à biblioteca e ficar 1 min | A biblioteca não pontua e a notificação pede para abrir um livro |
| Dois apps | Abrir o leitor em janela flutuante sobre um app de gasto | O leitor não pontua e o saldo cai |
| Consumo | Usar um app de gasto por 40 s e outro por 20 s | O mesmo saldo cai cerca de 1 min, com linhas separadas |
| Tela apagada | Bloquear por 60 s, desbloquear e voltar ao leitor | Intervalo apagado sem crédito. Conferir se a medição volta |
| Saldo zero | Com dados de teste e sem bônus, ajustar base para zero. Abrir app de gasto | Pausa visível. Atalho para leitor disponível. Primeiros 30 s válidos no nível 1 liberam 1 min |
| Mascote | Habilitar olhos, tocar e arrastar. Testar em app neutro | Saldo aparece, fala depende da voz local. Em app neutro, os olhos somem |
| Interrupção | Pausar manualmente e usar apps de ambos os grupos | Nenhuma mudança de saldo durante a pausa |
| Extras | Abrir conto, PDF com texto e treino de teste. Repetir o mesmo treino | Conferir crédito adicional, deduplicação e retorno ao painel |

Para registrar cada execução use data, modelo, versão do Android, versão do app, nível, saldo antes, ação, duração, saldo depois, erro exato e resultado. Evite incluir títulos de leitura, trajetos ou nomes de apps pessoais desnecessários.
