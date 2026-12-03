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

> Contrato atual: a revisão de 2026-12-02 removeu a quantidade do inventário. Cada personagem tem no máximo uma entrada por equipamento, guardada ou equipada. Consulte a SPEC-03.

Esses pontos vieram do escopo acadêmico entregue. As SPEC-01 a SPEC-03 foram aprovadas, mas ainda não foram implementadas; as decisões técnicas abertas nas SPEC-02 e SPEC-03 devem ser resolvidas antes do código.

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
- A branch local de documentação atual é `docs/mandatory-skills`; a documentação ainda não foi mesclada em `main`.
- `docs/ROADMAP.md` mantém a SPEC-00 como **CONCLUÍDA**, as SPEC-01 a SPEC-03 como **APROVADA** e as SPEC-04 e SPEC-05 como **PENDENTE**.
- A SPEC-01 tem decisões técnicas registradas; as SPEC-02 e SPEC-03 ainda listam decisões a fechar antes da implementação.
- Caveman e Ponytail estão instaladas globalmente neste dispositivo e são exigidas por `AGENTS.md` e `CONVENTIONS.md` nas sessões futuras.
- `AGENTS.md` contém as regras permanentes, incluindo aprovação prévia das especificações e autorização explícita para commits, merges e pushes.

## Como continuar no outro dispositivo

1. Clone o repositório e selecione a branch de documentação disponível no remoto. Se usar SSH, configure uma chave SSH nesse outro dispositivo; cada dispositivo precisa de acesso próprio.
2. Abra a pasta do repositório no Codex. Peça para ler `AGENTS.md`, `CONVENTIONS.md`, `docs/PROJECT.md`, `docs/ROADMAP.md` e este arquivo.
3. Antes de implementar uma SPEC aprovada, resolva suas decisões técnicas pendentes e apresente o plano exigido por `AGENTS.md`.
4. Para uma tarefa nova, verifique `git status`, a branch atual e a base da branch. Preserve alterações existentes.

O papel do Codex é ajudar a transformar cada etapa em uma especificação revisável, apontar inconsistências, implementar somente o que estiver aprovado, executar as verificações adequadas e relatar arquivos, testes e mudanças no Git. O aluno decide o escopo e autoriza commits, merges, pushes e a conclusão de cada SPEC.

Este arquivo serve para transferir o contexto do projeto. O histórico literal da conversa no Codex não é armazenado no repositório Git.
