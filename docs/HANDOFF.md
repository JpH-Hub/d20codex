# Passagem de contexto — D20 Codex

Este arquivo resume o contexto necessário para continuar o projeto em outra instalação do Codex. Ele não é uma transcrição do chat. Leia também `AGENTS.md`, `CONVENTIONS.md`, `docs/PROJECT.md`, `docs/ROADMAP.md` e a SPEC da tarefa antes de alterar o projeto.

## Projeto e disciplinas

- **Aluno:** João Pedro Melo.
- **Projeto:** D20 Codex — Gerenciador de Personagens de D&D.
- O mesmo front-end será utilizado nos trabalhos de Desenvolvimento Back-end II e Desenvolvimento Front-end III.
- O sistema deve ajudar jogadores de RPG a criar e gerenciar fichas de personagens e inventários em uma aplicação web.
- A API pública escolhida para dados de referência é a [D&D 5e SRD API](https://docs.dnd5eapi.co/), usando recursos da versão 2014, como `/api/2014/races`, `/api/2014/classes` e `/api/2014/equipment`.

## Escopo planejado no trabalho de Back-end II

- **Personagem:** id, nome, raça, classe, nível, força, destreza, constituição, inteligência, sabedoria, carisma e data de criação.
- **Equipamento:** id, id externo da API, nome, categoria, peso opcional e descrição opcional.
- **ItemInventario:** id, personagem, equipamento, quantidade e indicador de equipado.
- Um personagem pode ter vários itens no inventário, e o mesmo equipamento pode pertencer a vários personagens. `ItemInventario` representa essa associação.
- Funcionalidades previstas: CRUD de personagens; consulta de raças, classes e equipamentos na API pública; pesquisa e filtro de equipamentos; adição, remoção e alteração de quantidade no inventário; equipar e desequipar; visualização e exportação da ficha.
- Regras planejadas: nível e seis atributos entre 1 e 20; quantidades positivas; adicionar um equipamento já presente incrementa sua quantidade; excluir um personagem remove seu inventário sem excluir equipamentos compartilhados.
- Exportação planejada: JSON com dados do personagem e do inventário, baixado por um botão na tela de detalhes da ficha.

Esses pontos vieram do escopo acadêmico entregue. As especificações detalhadas ainda precisam ser redigidas e aprovadas antes da implementação.

## Escopo planejado no trabalho de Front-end III

O front-end usará HTML, CSS e JavaScript com `fetch()`. A proposta inclui consultar a API pública, exibir dados de raças, classes e equipamentos, pesquisar e filtrar itens, mostrar detalhes, editar personagens e inventários e acionar a exportação da ficha. Objetos literais ou classes representarão dados recebidos; a interface usará manipulação do DOM e eventos. A integração com o back-end e os detalhes de cada tela serão definidos na SPEC-05.

## Estado técnico atual

- Java 21, Spring Boot 4.2.0 e Gradle Wrapper 9.9.2.
- Dependências existentes: Spring Web MVC, Spring Data JPA, Validation e driver PostgreSQL.
- Pacotes vazios `controller`, `model`, `service` e `repository`; `static/css` e `static/js` preparados para o front-end.
- O `README.md` explica a configuração local do PostgreSQL e a execução com `gradlew.bat bootRun`.
- O build `gradlew.bat build --no-daemon` passou em 2026-11-29. A tarefa de testes retornou `NO-SOURCE`, pois ainda não há testes.
- Nenhuma entidade, endpoint ou funcionalidade da aplicação foi implementada.

## Git e documentação

- Repositório: [JpH-Hub/d20codex](https://github.com/JpH-Hub/d20codex).
- `main` contém o projeto Spring Boot inicial (`3aa1065`).
- `docs/spec-foundation` contém a documentação SDD (`4c40dd6`) e é a branch de trabalho atual. A documentação ainda não foi mesclada em `main`.
- `docs/ROADMAP.md` mantém a SPEC-00 como **EM REVISÃO** e as SPEC-01 a SPEC-05 como **PENDENTE**.
- A estrutura da SPEC-00 foi revisada pelo aluno; ela não foi marcada como CONCLUÍDA. Nenhuma SPEC futura começou.
- `AGENTS.md` contém as regras permanentes, incluindo aprovação prévia das especificações e autorização explícita para commits, merges e pushes.

## Como continuar no outro dispositivo

1. Clone o repositório e selecione `docs/spec-foundation`. Se usar SSH, configure uma chave SSH nesse outro dispositivo; cada dispositivo precisa de acesso próprio.
2. Abra a pasta do repositório no Codex. Peça para ler `AGENTS.md`, `CONVENTIONS.md`, `docs/PROJECT.md`, `docs/ROADMAP.md` e este arquivo.
3. Antes de iniciar a SPEC-01, conclua a revisão da SPEC-00 conforme orientação do aluno. Não implemente funcionalidades sem a SPEC correspondente aprovada.
4. Para uma tarefa nova, verifique `git status`, a branch atual e a base da branch. Preserve alterações existentes.

O papel do Codex é ajudar a transformar cada etapa em uma especificação revisável, apontar inconsistências, implementar somente o que estiver aprovado, executar as verificações adequadas e relatar arquivos, testes e mudanças no Git. O aluno decide o escopo e autoriza commits, merges, pushes e a conclusão de cada SPEC.

Este arquivo serve para transferir o contexto do projeto. O histórico literal da conversa no Codex não é armazenado no repositório Git.
