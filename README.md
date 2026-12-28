# Pisco · Android no VS Code

O Pisco transforma tempo em apps escolhidos, como o Kindle, em minutos para gastar em outros apps. O projeto traz a versão 0.4.0 e um fluxo de desenvolvimento local. O APK recebido anteriormente está em [releases](releases/Pisco-0.4.0.apk).

## Comece aqui no Mac

1. Se recebeu o ZIP, extraia-o em **Documentos**. Abra a pasta **Pisco** no VS Code em **Arquivo → Abrir Pasta**. Também é possível abrir [Pisco.code-workspace](Pisco.code-workspace) pelo editor.
2. Instale a [extensão oficial do Codex](https://marketplace.visualstudio.com/items?itemName=openai.chatgpt) se precisar. Abra o painel do Codex e entre com a conta do ChatGPT. O projeto recomenda também a extensão Java da Red Hat.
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

## Qual APK usar

| Arquivo | Finalidade | Pacote |
|---|---|---|
| `releases/Pisco-0.4.0.apk` | Cópia exata do instalador entregue | `br.com.capi.tempo` |
| `build/Pisco-Dev.apk` | Gerado por `bash dev.sh build`, para desenvolvimento local | `br.com.capi.tempo.dev` |
| `build/Pisco.aab` | Gerado por `bash dev.sh bundle`, para enviar à Google Play. Veja [PLAY.md](docs/PLAY.md) | `br.com.capi.tempo` |
| `build/Pisco.apk` | Gerado por `bash build.sh`, para testar o identificador original em um ambiente limpo | `br.com.capi.tempo` |

O **Pisco Dev** mantém os mesmos fontes Java e usa outro identificador e nome de exibição. Configure as permissões e seleções dentro dele. Pause o monitoramento da outra cópia durante o teste para evitar duas sobreposições. A variante Dev ainda precisa ser validada em Android.

A chave privada do APK original não está no pacote. O script cria uma chave de teste fora do projeto, em `$HOME/.android/capi-debug.p12`, caso ela ainda não exista. Guarde essa chave para repetir instalações locais. A [assinatura de atualização](https://developer.android.com/studio/publish/app-signing) precisa ser compatível com a da instalação existente. Em caso de conflito, use a variante Dev e preserve os dados da instalação anterior.

## Mapa do projeto

| Arquivo ou pasta | O que você encontra |
|---|---|
| [AGENTS.md](AGENTS.md) | Contexto e comandos para o Codex |
| [PRD.md](PRD.md) | Objetivo, regras, jornadas e critérios de aceite |
| [SPEC.md](SPEC.md) | Arquitetura, cálculo, armazenamento, APIs locais e falhas conhecidas |
| [Validação](docs/VALIDACAO.md) | Roteiro de instalação, testes no Samsung e evidências anteriores |
| [Backlog](docs/BACKLOG.md) | Próximas tarefas em ordem de prioridade |
| [Decisões](docs/DECISOES.md) | O que foi escolhido e o que ficou em aberto |
| [Guia do app](docs/GUIA_DO_APP.md) | Uso da 0.4.0 |
| [Inventário](docs/INVENTARIO.md) | 14 arquivos anteriores, incluindo os estudos visuais |
| `src/br/com/capi/tempo/`, `res/` e `AndroidManifest.xml` | App Android |
| `assets/` e `tests/` | Leitor de PDF, exercícios, fontes, licenças e testes |

A pasta contém a cópia local completa. O arquivo `.gitignore` separa o histórico de binários, APKs, chaves e saídas de compilação dos fontes que você pode versionar. Não há repositório remoto configurado.

## Referências

[Codex no editor](https://developers.openai.com/codex/ide/) · [Instruções do projeto](https://developers.openai.com/codex/guides/agents-md/) · [Tarefas do VS Code](https://code.visualstudio.com/docs/debugtest/tasks)
