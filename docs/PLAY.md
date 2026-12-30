# Publicação na Google Play

A Play é o caminho de distribuição do Pisco. Em instalação por arquivo, o Android 15 ou posterior trava o acesso aos dados de uso, e em alguns aparelhos Samsung a opção de liberar não aparece. Instalado pela loja, o app não tem essa trava.

## Gerar o pacote

```bash
bash dev.sh bundle
```

O comando roda os testes e gera `build/Pisco.aab`, com o identificador `br.com.capi.tempo`. Ele confere a assinatura, a estrutura do pacote, o identificador e se o pacote não está marcado como depurável. A esteira em `.github/workflows/ci.yml` roda os testes e gera o APK Dev em cada push. O envio à Play fica em `.github/workflows/play.yml`, disparado à mão em **Actions → Play interno**.

- **Versão:** a Play recusa um código de versão já enviado. Para os envios seguintes, use `PISCO_VERSION_CODE=11 PISCO_VERSION_NAME=0.5.2 bash dev.sh bundle` ou atualize o manifesto e os documentos em conjunto.
- **Bundletool:** a versão 1.18.3 é baixada do repositório oficial para `~/.android/` e conferida por SHA-256. `PISCO_BUNDLETOOL` aponta para outra cópia.
- **Sem Gradle:** o pacote é montado com `aapt2 link --proto-format`, `d8` e `bundletool build-bundle`.

## Chave de upload

Na primeira execução, o comando cria `~/.android/pisco-upload.p12` e a senha em `~/.android/pisco-upload.pass`, legíveis só pelo dono. As duas ficam fora do repositório.

- Guarde uma cópia das duas fora deste computador. Sem elas, novos envios dependem de pedir à Play a troca da chave de upload.
- Ao criar o app no Console, aceite a assinatura de apps da Play. A Play guarda a chave de distribuição e a chave local serve só para enviar.
- `PISCO_UPLOAD_KEY` e `PISCO_UPLOAD_PASS_FILE` apontam para outra chave.
- A esteira da Play usa os mesmos arquivos, reconstruídos a partir dos segredos `PISCO_UPLOAD_KEY_BASE64` e `PISCO_UPLOAD_PASS`. Sem esses segredos o fluxo para antes de gerar o pacote, para não criar outra chave de upload.

O app distribuído pela Play é assinado com a chave da Play. Um Pisco instalado antes por arquivo com o mesmo identificador precisa ser desinstalado, e os dados dele se perdem. O Pisco Dev usa outro identificador e convive com o da loja.

## Esteira da Play

O fluxo **Play interno** gera o AAB e envia ao teste interno. Ele pede o código e o nome da versão. O próximo envio precisa de código 11 ou maior.

No GitHub, em **Settings → Secrets and variables → Actions**, cadastre:

1. `PISCO_UPLOAD_KEY_BASE64`: `base64 < ~/.android/pisco-upload.p12 | tr -d '\n'`
2. `PISCO_UPLOAD_PASS`: o conteúdo de `~/.android/pisco-upload.pass`
3. `PLAY_SERVICE_ACCOUNT_JSON`: o JSON da conta de serviço ligada ao app no Play Console, com permissão de enviar versões no teste interno

A conta de serviço precisa da API Google Play Android Developer ativada no projeto do Google Cloud. Os segredos não entram no repositório.

## Teste interno

1. No Play Console, crie o app com o nome Pisco, idioma português do Brasil, tipo App e gratuito.
2. Em **Testar e lançar → Teste interno**, crie uma versão e envie `build/Pisco.aab`.
3. Em **Testadores**, crie uma lista com os e-mails das contas Google que vão testar, até 100.
4. Copie o link de participação. Cada pessoa abre o link, aceita o convite e instala pela Play.

O identificador `br.com.capi.tempo` é definitivo desde a criação do app no Console.

### Estado em 29/12/2026

- App criado no Console com o nome Pisco e a proteção automática da Play ligada, que é o padrão.
- Versão 8 (0.4.2) publicada no teste interno, depois da 6 (0.4.0) e da 7 (0.4.1). Ela traz o passeio guiado e a sugestão de apps restrita a pacotes conhecidos e jogos. 
- Versão 9 (0.5.0) publicada no teste interno em 28/12. Ela traz o pacote fechado de 10 min, as regras de contexto do ganho, os audiolivros, o cartão em páginas, a comparação leitura × distração, os 12 níveis com cards e cores e a revelação do card. O Console só mostrou o aviso de arquivo de desofuscação ausente, igual aos envios anteriores.
- Versão 10 (0.5.1) publicada no teste interno em 29/12 às 22:40. Ela traz a escuta de audiolivro fora da tela, os olhos com cor e expressão diferentes para ganho, espera e gasto, e a fala do saldo desligada por padrão. O Console repetiu o aviso de arquivo de desofuscação ausente. O próximo envio precisa de `PISCO_VERSION_CODE=11` ou maior.
- Lista de testadores "Teste interno Pisco" com duas contas, atualizada em 29/12/2026. Link de participação: `https://play.google.com/apps/internaltest/4701477911686812713`.
- Declarações salvas: política de privacidade, anúncios, detalhes do login, ID de publicidade, apps governamentais, recursos financeiros e apps de saúde. Segurança dos dados está em rascunho e depende do público-alvo.
- Declarações pendentes: classificação de conteúdo, público-alvo e conteúdo, termos de comerciante e permissões de serviço em primeiro plano.
- Depois da primeira publicação, a página do app levou cerca de meia hora para existir na Play. Até lá o link de instalação respondia "item não encontrado".

## Declarações do Console

As respostas abaixo descrevem o app como ele está hoje. Revise se o comportamento mudar.

| Item | Resposta |
|---|---|
| Política de privacidade | Endereço público de [PRIVACIDADE.md](PRIVACIDADE.md) |
| Segurança dos dados | O app não coleta nem compartilha dados. Tudo fica no aparelho e o app não tem permissão de internet |
| Anúncios | Não contém |
| Acesso ao app | Todo o app está disponível sem login |
| Público-alvo | Maiores de 13 anos. Não é direcionado a crianças |
| Classificação de conteúdo | Utilitário, sem conteúdo sensível |
| Serviço em primeiro plano de uso especial | Texto abaixo e um vídeo curto mostrando o início do controle, a contagem em um app escolhido, a notificação e a pausa |

Texto para o serviço em primeiro plano:

> O Pisco troca tempo de leitura por tempo em apps de distração escolhidos pelo usuário. Depois que o usuário toca em Iniciar controle, o serviço acompanha qual dos apps escolhidos está em primeiro plano, soma pontos nos apps de leitura, desconta o saldo nos apps de distração e mostra a tela de pausa quando o saldo acaba. O serviço mostra o saldo em uma notificação com botão para pausar e só funciona enquanto o controle está ativo. Nenhum tipo de serviço existente cobre esse uso.

Se o Console pedir justificativa para o acesso aos dados de uso ou para aparecer sobre outros apps, use a tabela da política de privacidade.

## Textos da loja

- **Nome (25 de 30):** Pisco: leitura vira tempo
- **Descrição curta (66 de 80):** Troque tempo de leitura por tempo nos apps que mais distraem você.

Descrição completa:

> O Pisco transforma leitura em tempo livre. Você lê no app que já usa, ganha pontos, e cada ponto vira um minuto nos apps que mais distraem você.
>
> Como funciona
> • O Pisco encontra os seus apps de leitura e os de distração, e você confirma.
> • Cada 10 minutos de leitura liberam 20 minutos no começo.
> • O saldo vale para todos os apps de distração juntos. O resto do celular fica livre.
> • Quando o saldo acaba, uma tela de pausa mostra quanto falta ler para voltar.
>
> Feito para durar
> • O dia começa com um saldo inicial que você escolhe.
> • Os níveis ajustam a troca aos poucos, a cada sete dias.
> • Sequência de dias, meta diária e conquistas acompanham o hábito.
> • Você pode pausar o controle quando quiser.
>
> Privado por construção
> • Tudo roda no aparelho. O Pisco não tem conta, anúncios nem permissão de internet.
> • O Pisco vê qual app está aberto e por quanto tempo. Ele não lê o que você faz dentro dos apps.
>
> Permissões
> O Pisco pede acesso aos dados de uso, para saber qual app está aberto, e permissão para aparecer sobre outros apps, para mostrar a tela de pausa. A notificação com o saldo é opcional.

## O que falta para o teste fechado e a produção

- Imagens: o ícone de 512 px, a imagem de destaque de 1024 × 500 px e três capturas estão em [loja/](loja/). As capturas vêm do emulador, sem leitores instalados e sem histórico. Antes da produção, refazer no aparelho com apps reais e incluir a tela de pausa.
- Vídeo do serviço em primeiro plano.
- E-mail de contato da ficha da loja.
- Conferir no Console se a conta exige teste fechado com um número mínimo de pessoas antes da produção.
