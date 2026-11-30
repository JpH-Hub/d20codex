# Regras do projeto D20 Codex

## Desenvolvimento orientado por especificações

- Leia `CONVENTIONS.md`, `docs/PROJECT.md`, `docs/ROADMAP.md` e a SPEC correspondente antes de iniciar uma tarefa.
- Carregue as skills globais Caveman e Ponytail no início de cada sessão de desenvolvimento e aplique-as conforme `CONVENTIONS.md`.
- Não implemente funcionalidades sem uma especificação aprovada.
- Não inicie uma SPEC enquanto suas dependências não estiverem concluídas.
- Não antecipe funcionalidades de etapas futuras.
- Não tome decisões arquiteturais relevantes sem autorização.
- Se houver ambiguidade, inconsistência ou necessidade de mudança, explique o problema, apresente alternativas e aguarde aprovação.
- Não altere requisitos ou critérios de aceite sem autorização.
- Correções que preservem uma especificação aprovada podem ser realizadas normalmente.
- Não adicione dependências sem aprovação.

## Git e versionamento

- Não modifique diretamente `main` ou `master`.
- Crie uma branch para cada funcionalidade, correção ou etapa de documentação, usando `feature/`, `fix/`, `docs/`, `refactor/` ou `test/`.
- Verifique a base correta antes de criar novas branches.
- Verifique o estado do Git antes de iniciar uma tarefa e preserve alterações existentes.
- Não execute comandos destrutivos sem autorização.
- Não faça commits, merges ou pushes sem autorização explícita.
- Em commits autorizados, use o nome e o e-mail Git configurados pelo aluno como autor. Nunca use Codex, ChatGPT, OpenAI ou outro assistente como autor ou coautor; não adicione trailers `Co-authored-by` ou créditos equivalentes para IA.
- Escreva as mensagens de commit conforme o formato e o idioma definidos em `CONVENTIONS.md`.

## Idioma e nomenclatura técnica

- Use inglês em toda a nomenclatura da arquitetura e do código: pacotes, diretórios técnicos, classes, interfaces, métodos, variáveis, constantes, DTOs, entidades, campos, rotas da API, tabelas, colunas e migrações.
- Escreva nomes de testes, descrições de testes e comentários de código em inglês.
- Preserve contratos externos e nomes exigidos por bibliotecas ou ferramentas quando não puderem ser alterados.
- Siga as regras detalhadas de nomenclatura, camadas, DTOs e tratamento de erros em `CONVENTIONS.md`.

## Qualidade de código

- Priorize simplicidade, legibilidade e manutenção.
- Respeite a arquitetura em camadas.
- Não exponha entidades JPA diretamente nos Controllers; use DTOs nos contratos da API.
- Evite abstrações e padrões desnecessários.
- Implemente testes para as funcionalidades desenvolvidas.
- Não exponha credenciais ou informações sensíveis.
- Não modifique arquivos fora do escopo aprovado.

## Comunicação

- Apresente um plano antes de cada implementação e aguarde aprovação.
- Explique decisões técnicas relevantes.
- Informe arquivos criados ou modificados e testes executados, com seus resultados.
- Apresente o resultado dos testes e o `git diff --stat` ao finalizar implementações.
- Registre mudanças aprovadas na SPEC correspondente.
- Atualize o progresso em `docs/ROADMAP.md` sem alterar requisitos aprovados.
- Não marque uma SPEC como CONCLUÍDA sem aprovação do responsável pelo projeto.
