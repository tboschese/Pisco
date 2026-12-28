# Próximas entregas

A ordem abaixo é uma proposta para o próximo ciclo. Itens em aberto não devem ser apresentados como funções concluídas.

| ID | Entrega | Critério de conclusão |
|---|---|---|
| P0-01 | Instalar no Samsung e diagnosticar o erro genérico | Registrar o resultado de `bash dev.sh install`, código de falha ou abertura do Pisco Dev. Separar o resultado da variante Dev do APK anteriormente enviado |
| P0-02 | Validar no aparelho a correção da perda de contagem após atraso | Causa reproduzida e corrigida na lógica: o reset descartava a retomada do app já aberto. Agora uma busca única de 12 h refaz o primeiro plano, sem crédito anterior ao reset, em tela bloqueada ou repetido. Os códigos de tela acesa e apagada estavam trocados e foram corrigidos. Falta no telefone: leitor aberto durante lacuna superior a 30 s, desbloqueio por digital e por senha voltando ao leitor, e tempo da busca longa |
| P0-03 | Validar a troca de tempo no aparelho | Testar Kindle e um leitor de PDF, dois apps de consumo, pausa ao esgotar saldo e retorno à leitura |
| P1-01 | Atualizar Meu dia ao voltar com o diálogo aberto | Implementado: a página é refeita a cada mudança de saldo. Falta conferir no aparelho e tratar a divergência de 1 s por arredondamento |
| P1-02 | Verificar a leitura interna | Validar a pergunta de PDF no aparelho. Os exercícios estão fora da interface. Antes de reativá-los, validar sensores no WebView e treino duplicado entre métodos |
| P1-03 | Tornar o estado do serviço inequívoco | Feito no emulador: acesso revogado aparece na tela inicial e o controle retoma ao reabrir o Pisco. Falta voltar sozinho depois de reiniciar o aparelho, sem abrir o app, e validar no Samsung |
| P1-04 | Validar a configuração guiada no Samsung | Conferir se o atalho abre a página do Pisco em cada acesso, se a volta automática funciona na One UI e se os textos batem com os nomes das telas |
| P1-05 | Ajustar as sugestões automáticas com apps reais | Conferir no aparelho o que entra em cada grupo. Corrigir a lista de apps livres e os pacotes conhecidos conforme os erros observados |
| P1-07 | Validar a jornada no piloto | Conferir a sequência na virada do dia no aparelho e se a meta de 10 min faz sentido. Ajustar nomes dos níveis e conquistas |
| P1-09 | Validar o contexto do ganho no Samsung | Regras de 28/12: toque nos últimos 2 min, app sozinho na tela e tela de leitura nos leitores conhecidos. Conferir no aparelho se a espera entra depois de 2 min sem toque, se a biblioteca do leitor usado deixa de pontuar depois de abrir um livro, se a janela flutuante bloqueia o ganho e se a One UI mostra o aviso de app sobre outros apps. Os nomes das telas de leitura em `Readers.java` vieram de memória |
| P2-01 | Avaliar a curva de incentivos | Comparar distrações e leitura durante o piloto. Só alterar os níveis ou criar um teto após avaliar o uso |
| P1-08 | Validar a instalação pela Google Play no Samsung | O app foi criado no Play Console com o identificador `br.com.capi.tempo` e a versão 8 (0.4.2) está publicada no teste interno desde 28/12, conforme [PLAY.md](PLAY.md). Falta instalar pela Play no Samsung e conferir que o acesso ao uso é concedido sem a trava de configuração restrita |
| P2-02 | Preparar o teste fechado e a produção | No Console faltam classificação de conteúdo, público-alvo, envio da segurança dos dados, termos de comerciante e a declaração do serviço em primeiro plano com vídeo. Fora dele, e-mail de contato, capturas no aparelho e cópia da chave de upload fora do computador |

O primeiro trabalho pode terminar com um diagnóstico verificável. Não há evidência suficiente para atribuir a falha anterior ao aparelho, ao instalador ou à assinatura.
