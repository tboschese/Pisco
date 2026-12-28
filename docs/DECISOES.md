# Registro de decisões

| Tema | Caminho adotado | Motivo |
|---|---|---|
| Objetivo | Reduzir aberturas automáticas e retomar a leitura | O hábito relatado é pegar o celular muitas vezes ao dia |
| Recompensa | Crédito em minutos por uso de apps escolhidos | Ler em um app existente evita exigir um livro importado ou prova a cada sessão |
| Orçamento | Um saldo compartilhado, com 15 minutos diários | A pessoa escolhe onde gastar sem gerenciar cotas por app |
| Ritmo | Três minutos de uso por minuto lido no primeiro nível | A troca de um por um foi considerada pouco atrativa |
| Progressão | Redução semanal, com opção de fixar o nível | Aumentar gradualmente o esforço. A tabela depois do nível 1 permanece em validação |
| Nome e aparência | Pisco, olhos na lateral e fundo creme quente | A capivara pertence à exploração de Capi. Os cartões-postais saíram do fluxo principal |
| Privacidade | Medir o primeiro plano, sem inspecionar o conteúdo | O usuário escolhe quais apps contam. Abrir uma página não garante leitura efetiva |
| Atividades extras | Preservar PDF local e desafio por trecho. Exercícios fora da interface desde 27/12/2026 | Oferecer outra maneira de ganhar minutos sem dificultar o fluxo principal. Os exercícios saem por decisão do usuário e podem voltar por duas constantes |
| Seleção inicial | Sugerir os dois grupos e pedir uma confirmação | Reduz o esforço do primeiro uso sem ativar nada sozinho. Conversa, chamadas, fotos e música ficam livres |
| Acessos | Tela guiada, um passo por vez, com estado lido do sistema | O diálogo anterior não mostrava o que faltava nem orientava a volta do Android |
| Pausa | Tela cheia escura com os olhos sonolentos e ações em folha creme | Diferenciar a pausa do app coberto e manter o creme onde a pessoa age |
| Ilustrações | Cinco cenas do mascote geradas por modelo de imagem em 27/12/2026 e revisadas à mão | Dar acabamento ao primeiro uso, à configuração e à pausa. Os originais e o briefing ficam em `docs/arte/` para refazer no mesmo estilo |
| Meu dia, Níveis e Ajustes | Páginas em tela cheia no lugar dos diálogos do sistema | Manter a mesma linguagem visual e mostrar o uso por app com ícone e barra |
| Primeiro uso | Apresentação de três passos antes da seleção de apps | Explicar a troca e escolher o ritmo antes de pedir acessos |
| Jornada | Meta de 10 min, sequência, níveis com nome e conquistas, sem mexer na regra do saldo | Dar motivo para voltar todo dia. A meta coincide com a medida do piloto, dias com 10 min de leitura |
| Distribuição | Google Play, começando pelo teste interno | Em 28/12/2026 o usuário pediu que o app funcione só pela instalação. Por arquivo, o Android 15 trava o acesso ao uso e o Samsung dele não mostrou a opção de liberar. A orientação no setup fica como plano B |
| Conta | Sem login. O perfil tem só o nome | O usuário descartou o login com Google em 27/12/2026. O seletor de contas testado nessa data foi removido |
| Ambiente | Fontes 0.4.0 e pacote Dev separado | A chave de assinatura usada anteriormente não acompanha o arquivo de fontes |

## Identidade em uso

O painel usa creme quente `#FFF4DF`, texto escuro `#291C38`, verde-lima `#D3FF32`, lilás `#E1C7FF` e roxo `#694096`. As constantes estão em `QuickPanel.java`. Os olhos são desenhados em `Sidekick.java`. As imagens em `historico/design` registram propostas anteriores. Os ícones ativos ficam em `res/`.

## Evolução preservada

- **Capi 0.1.0** reúne o conceito inicial da capivara e das atividades.
- **Pisco 0.2.1** registra a nova identidade e a primeira série de instaladores Pisco recuperada.
- **Pisco 0.3.0 e 0.3.1** preservam as versões anteriores à troca por tempo em apps de ganho.
- **Pisco 0.4.0** é a referência de trabalho, com grupos exclusivos, saldo e níveis de recompensa.
- **Preparação para o VS Code** acrescenta documentação, diagnóstico, tarefas, validação do manifesto e geração de uma variante de desenvolvimento. Os fontes Java, recursos, conteúdo web e manifesto de referência foram mantidos.
