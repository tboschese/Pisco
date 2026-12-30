# Pisco · Guia para continuar o desenvolvimento

Trabalhe na raiz desta pasta. Responda em português brasileiro. O projeto é um app pessoal de Android para reduzir aberturas automáticas de apps e incentivar a leitura. A prioridade imediata é entender a instalação no aparelho físico e a confiabilidade da contagem.

## Onde começar

- Leia o [PRD](PRD.md) para entender os casos de uso, a [especificação](SPEC.md) para detalhes técnicos e o [backlog](docs/BACKLOG.md) para retomar o trabalho.
- A versão de referência é 0.4.0, código 6, pacote `br.com.capi.tempo`. O nome comercial é Pisco. As referências internas a Capi preservam a compatibilidade com os dados existentes.
- O código ativo está em `src/br/com/capi/tempo`, `res`, `assets` e `AndroidManifest.xml`. A interface principal é Java com Android Views. Os PDFs internos e exercícios usam WebView local. Os arquivos em `historico/` e `releases/` são referências.
- Para saldo e níveis comece em `Budget.java`. Para perda de contagem, leia `FocusService.java`, `UsageTracker.java` e `Control.java` antes de modificar a interface. Para o painel e a seleção, veja `QuickPanel.java` e `AppPicker.java`.
- A instalação no Samsung está pendente. O erro genérico anterior não revela a causa. O roteiro em [VALIDACAO.md](docs/VALIDACAO.md) separa download, assinatura, instalação, permissões e funcionamento.

## Fluxo local

1. Use `bash dev.sh test` como referência inicial. Ele cobre Java puro, JavaScript e o manifesto Dev sem o SDK Android. A esteira em `.github/workflows/ci.yml` roda o mesmo comando em cada push e pull request.
2. Use `bash dev.sh check` para conferir a plataforma 36 e preparar a referência Java do editor. Este projeto usa Bash e o SDK diretamente. Não há Gradle Wrapper.
3. Após alterar comportamento, inclua uma regressão nas suítes correspondentes. Rode os testes e, se o SDK estiver disponível, `bash dev.sh build`. O script valida pacote, atividade inicial, alinhamento e assinatura.
4. Quando a tarefa incluir instalação, prefira `bash dev.sh install` no aparelho autorizado. Se houver vários, use `ANDROID_SERIAL`. Preserve o pacote anterior, as permissões do usuário e os dados. Guarde a mensagem de erro antes de sugerir uma correção.
5. Informe o que mudou, o que foi realmente executado e o que depende de um aparelho. Se mudar a regra de produto, atualize requisitos, especificação e testes em conjunto.

## Comportamento a preservar

- O dia começa com 15 min por padrão. Os grupos de ganho e gasto são exclusivos. Os apps de gasto compartilham o saldo. O restante é neutro.
- A leitura externa é estimada pelo primeiro plano desbloqueado, com o leitor sozinho na tela, um toque nos últimos 2 min e, nos leitores conhecidos, a tela do livro. Em apps de audiolivro vale o áudio tocando, inclusive com o app fora da tela ou com a tela apagada, desde que nenhum app de gasto esteja à vista. Não há leitura do conteúdo do Kindle nem da posição dos toques. Dez minutos no nível 1 geram 20 min, liberados de uma vez quando o pacote de 10 min fecha. Preserve o pacote em andamento ao alternar de app e ao longo do dia.
- O plano automático usa períodos de sete dias. A tabela 20, 15, 12 e 10 vale por dez minutos. Um nível pode ser fixado. O calendário do plano continua no modo fixo.
- O usuário pode pausar o controle. Preserve o fundo creme quente, os olhos opcionais na lateral, com cor e expressão diferentes para ganho, espera e gasto, e a fala opcional do saldo, desligada por padrão. O fluxo principal dispensa importar arquivos.
- A lógica roda no aparelho. Mantenha o consentimento explícito, a ponte do WebView limitada ao conteúdo local e os dados pessoais fora de logs compartilhados e commits.
- As chaves de assinatura ficam fora do repositório. A variante Dev usa `br.com.capi.tempo.dev` e mantém os nomes completos das classes Java originais. Não altere o identificador da versão de referência para corrigir erro de instalação.
