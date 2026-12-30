# Pisco

<p align="center">
  <img src="docs/loja/icone-512.png" alt="Olhos do Pisco" width="160">
</p>

O Pisco troca tempo de leitura por tempo nos apps que mais distraem você. O dia começa com 15 minutos. Nos apps de ganho, cada pacote fechado de 10 minutos libera o saldo do nível atual. No nível 1, isso rende 20 minutos, de uma vez. Os apps de gasto compartilham o mesmo saldo. O restante do celular fica livre.

A lógica roda no aparelho. Não há conta, anúncios nem permissão de internet. O Pisco vê qual app está aberto e por quanto tempo. Ele não lê o conteúdo do Kindle nem a posição dos toques.

[![CI](https://github.com/tboschese/Pisco/actions/workflows/ci.yml/badge.svg)](https://github.com/tboschese/Pisco/actions/workflows/ci.yml)

O código está em [github.com/tboschese/Pisco](https://github.com/tboschese/Pisco). A distribuição é pela Google Play, começando pelo teste interno. O pacote da loja usa `br.com.capi.tempo`. A variante de desenvolvimento usa `br.com.capi.tempo.dev`.

## Como funciona

- Escolha os apps que rendem pontos e os que gastam saldo. Os dois grupos são exclusivos.
- A leitura externa conta com o leitor sozinho na tela, desbloqueado, e com um toque nos últimos 2 minutos. Nos leitores conhecidos, biblioteca, loja e ajustes não pontuam.
- Em apps de audiolivro, vale o áudio tocando, inclusive fora da tela ou com a tela apagada, desde que nenhum app de gasto esteja à vista.
- O plano automático reduz a recompensa a cada sete dias: 20, 15, 12 e 10 minutos por pacote de 10. Um nível pode ser fixado.
- Os olhos opcionais na lateral mudam de cor e expressão entre ganho, espera e gasto. O toque mostra o saldo. A fala é opcional e começa desligada.
- Quando o saldo acaba, uma tela de pausa cobre o app de gasto. O controle pode ser pausado a qualquer momento.

## Esteira

Em cada push e pull request, o GitHub Actions roda `bash dev.sh test` e gera o APK de desenvolvimento. O envio à Play é um fluxo manual em **Actions → Play interno**. Ele só publica quando estes segredos existem no repositório:

| Segredo | Conteúdo |
|---|---|
| `PISCO_UPLOAD_KEY_BASE64` | A chave `~/.android/pisco-upload.p12` em Base64 |
| `PISCO_UPLOAD_PASS` | A senha dessa chave |
| `PLAY_SERVICE_ACCOUNT_JSON` | JSON da conta de serviço com permissão de enviar versões no teste interno |

As chaves ficam fora do repositório. O próximo envio precisa de código de versão 11 ou maior. Detalhes em [PLAY.md](docs/PLAY.md).

## Comece aqui no Mac

1. Clone o repositório e abra a pasta **Pisco** no VS Code. Também é possível abrir [Pisco.code-workspace](Pisco.code-workspace).
2. Instale a [extensão oficial do Codex](https://marketplace.visualstudio.com/items?itemName=openai.chatgpt) se precisar. O projeto recomenda também a extensão Java da Red Hat.
3. No terminal integrado, rode `bash dev.sh test`. Esses testes exigem Java e Node, sem emulador. Se preferir, use **Terminal → Executar Tarefa** e escolha **Pisco · Rodar testes**.
4. Para gerar o app, rode `bash dev.sh check`. Com as dependências instaladas, use `bash dev.sh build`. A saída é `build/Pisco-Dev.apk`.
5. Para testar em um aparelho ou emulador autorizado, liste os destinos com `bash dev.sh devices`. Use `bash dev.sh install` para testar, compilar e instalar a variante de desenvolvimento. A instalação só ocorre quando essa ação é chamada.

## Primeira mensagem para o Codex

> Leia AGENTS.md, PRD.md, SPEC.md e docs/VALIDACAO.md. Comece pelo item P0-01 de docs/BACKLOG.md. Rode os testes e verifique meu ambiente. Se houver um dispositivo autorizado, valide a instalação do Pisco Dev e registre o resultado. Se houver erro, capture o código antes de propor mudanças. Preserve o app instalado e os dados. Se faltar o SDK, indique o componente exato e avance com o que for possível testar localmente.

## Ambiente

| Para fazer | Dependências |
|---|---|
| Ler e modificar o projeto | VS Code e o editor de sua preferência |
| Executar testes de lógica | JDK 21, Node.js 22 ou mais recente e Bash |
| Compilar pelo menu | Itens anteriores, zip, Android SDK Platform 36 e Android SDK Build-Tools 36.0.0 |
| Instalar por USB ou emulador | Android SDK Platform-Tools com `adb` e destino autorizado |

O [SDK Manager](https://developer.android.com/tools/sdkmanager) permite instalar os componentes pelo Android Studio ou, se `sdkmanager` já estiver disponível, pelo terminal.

```bash
sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
bash dev.sh check
bash dev.sh test
bash dev.sh build
```

No macOS, o projeto procura o SDK em `$HOME/Library/Android/sdk`. No Linux, procura em `$HOME/Android/Sdk`. Para outro local, defina `ANDROID_HOME` antes de abrir o VS Code. Se precisar selecionar o JDK no Mac, use `export JAVA_HOME="$(/usr/libexec/java_home -v 21)"`. O diagnóstico prepara a referência local a `android.jar` para o editor. Se a extensão Java já estava aberta, recarregue a janela depois do diagnóstico.

A compilação usa as ferramentas do Android diretamente. As telas principais são nativas em Java. Abrir `assets/index.html` isoladamente só mostra parte da experiência.

## Qual pacote usar

| Arquivo | Finalidade | Pacote |
|---|---|---|
| `build/Pisco-Dev.apk` | Gerado por `bash dev.sh build`, para desenvolvimento local | `br.com.capi.tempo.dev` |
| `build/Pisco.aab` | Gerado por `bash dev.sh bundle`, para enviar à Google Play. Veja [PLAY.md](docs/PLAY.md) | `br.com.capi.tempo` |
| `build/Pisco.apk` | Gerado por `bash build.sh`, para testar o identificador original em um ambiente limpo | `br.com.capi.tempo` |

O **Pisco Dev** mantém os mesmos fontes Java e usa outro identificador e nome de exibição. Configure as permissões e seleções dentro dele. Pause o monitoramento da outra cópia durante o teste para evitar duas sobreposições.

A chave de teste local fica fora do projeto, em `$HOME/.android/capi-debug.p12`. A chave de upload da Play fica em `$HOME/.android/pisco-upload.p12`. A [assinatura de atualização](https://developer.android.com/studio/publish/app-signing) precisa ser compatível com a da instalação existente. Em caso de conflito, use a variante Dev e preserve os dados da instalação anterior.

## Mapa do projeto

| Arquivo ou pasta | O que você encontra |
|---|---|
| [AGENTS.md](AGENTS.md) | Contexto e comandos para o Codex |
| [PRD.md](PRD.md) | Objetivo, regras, jornadas e critérios de aceite |
| [SPEC.md](SPEC.md) | Arquitetura, cálculo, armazenamento, APIs locais e falhas conhecidas |
| [Validação](docs/VALIDACAO.md) | Roteiro de instalação, testes no Samsung e evidências anteriores |
| [Backlog](docs/BACKLOG.md) | Próximas tarefas em ordem de prioridade |
| [Play](docs/PLAY.md) | Pacote, chave de upload, teste interno e esteira |
| [Decisões](docs/DECISOES.md) | O que foi escolhido e o que ficou em aberto |
| [Guia do app](docs/GUIA_DO_APP.md) | Uso do Pisco |
| [Inventário](docs/INVENTARIO.md) | Arquivos anteriores, incluindo os estudos visuais |
| `src/br/com/capi/tempo/`, `res/` e `AndroidManifest.xml` | App Android |
| `assets/` e `tests/` | Leitor de PDF, exercícios, fontes, licenças e testes |
| `.github/workflows/` | Testes, APK de desenvolvimento e envio à Play |

O `.gitignore` separa binários, APKs, chaves e saídas de compilação dos fontes versionados.

## Referências

[Codex no editor](https://developers.openai.com/codex/ide/) · [Instruções do projeto](https://developers.openai.com/codex/guides/agents-md/) · [Tarefas do VS Code](https://code.visualstudio.com/docs/debugtest/tasks)
