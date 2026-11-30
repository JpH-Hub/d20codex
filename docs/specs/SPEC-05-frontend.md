# SPEC-05 — Mini app em Angular moderno

## 1. Identificação e status

- **Etapa:** SPEC-05.
- **Status:** EM REVISÃO.

## 2. Objetivo

Construir, em um repositório separado para front-end e BFF, um mini app que lista e cria personagens, valida o formulário e consome a API REST do D20 Codex por meio de um BFF Node. A implementação deve permitir explicar o caminho de uma ação do usuário até a renderização da resposta, relacionando os conceitos ao fluxo AngularJS observado na Ubots.

## 3. Contexto e dependências

- A SPEC-01 fornece `GET /api/characters` e `POST /api/characters` com validação e erros HTTP.
- A SPEC-02 fornecerá os endpoints de referência da API pública de D&D. A tela de referência depende de sua implementação concluída.
- A implementação desta etapa depende da conclusão das SPECs cujos endpoints usar. A definição desta SPEC pode ocorrer antes disso.
- `docs/PROJECT.md` registra Angular moderno como tecnologia planejada; `docs/UBOTS_DEVELOPMENT_REFERENCE.md` resume a comparação com AngularJS.
- O repositório separado `d20codex-web` conterá o Angular e o BFF Node; a API Spring permanece neste repositório.

## 4. Escopo

- Criar uma tela que lista personagens e mostra estados de carregamento, lista vazia e erro.
- Criar um formulário que envia todos os campos editáveis de personagem, valida obrigatoriedade e limites de 1 a 20 e mostra erros de validação da API.
- Mostrar o personagem criado na lista sem exigir recarga manual da página.
- Criar uma consulta simples a uma lista de referência da SPEC-02, mostrando o fluxo front → Spring → API pública de D&D → front.
- Registrar uma explicação curta do fluxo da tela e as equivalências principais com AngularJS usadas na Ubots.
- Definir e implementar o fluxo HTTP Angular → BFF Node → API Spring para as operações incluídas nesta SPEC.

## 5. Fora do escopo

- Login, permissões, usuários, multi-tenant e credenciais no navegador.
- Edição, exclusão, inventário, exportação, filtros avançados e interface completa da ficha.
- Store global, biblioteca de componentes, interceptores, internacionalização e novas camadas sem necessidade concreta.
- Reproduzir a arquitetura ou o código AngularJS da Ubots.

## 6. Requisitos funcionais

1. Ao abrir a lista, o front consulta o BFF, que obtém os personagens no Spring e devolve a resposta para renderização. Uma lista vazia apresenta uma mensagem clara.
2. O formulário contém `name`, `race`, `characterClass`, `level` e os seis atributos. Ele impede envio quando campos obrigatórios estão vazios ou números estão fora de 1 a 20.
3. Ao salvar, o front envia a requisição ao BFF, que a encaminha ao Spring. Em sucesso, exibe o personagem criado na lista. Em falha, mostra mensagem legível e mantém os dados digitados.
4. A consulta de referência lista um catálogo aprovado na SPEC-02 por meio do BFF e do Spring. O navegador não chama a API pública de D&D diretamente.
5. As telas mostram carregamento e erro quando houver requisição em andamento ou falha, sem deixar o usuário sem retorno.

## 7. Requisitos técnicos

- Usar Angular moderno e TypeScript, com componentes para a lista e o formulário.
- Isolar chamadas HTTP em services do front; componentes não usam `HttpClient` diretamente.
- Usar formulários do Angular com validadores equivalentes aos da SPEC-01. A API continua sendo a validação definitiva.
- Manter estado local da tela; não adicionar gerenciador global de estado.
- O Angular consome apenas endpoints do BFF. O BFF chama a API Spring, sem acesso direto ao banco e sem duplicar regras de negócio.
- Definir os contratos e o tratamento de respostas e falhas entre Angular, BFF e Spring antes da implementação.
- Não alterar o contrato de erros aprovado na SPEC-01.
- Definir versões de Angular e Node, estrutura mínima do repositório e modo de servir os dois processos antes da implementação; dependências serão adicionadas somente após aprovação do plano de implementação.

## 8. Regras de negócio

- O front não inventa raça, classe ou equipamento nem altera as regras da API.
- Os limites e campos obrigatórios seguem a SPEC-01. Erros de campo enviados pela API são associados aos respectivos campos quando possível.
- A consulta de referência é apenas leitura e não persiste dados no navegador.

## 9. Critérios de aceite

- [ ] A lista renderiza zero ou mais personagens vindos da API.
- [ ] O formulário valida campos obrigatórios e limites antes do envio.
- [ ] Criar um personagem válido o mostra na lista; falhas preservam o formulário e exibem erro.
- [ ] A consulta de referência passa pelo BFF e pelo Spring, sem chamada direta do navegador à API pública.
- [ ] É possível explicar o fluxo componente → service do front → BFF Node → Spring → resposta → renderização.
- [ ] Há testes focados nos comportamentos do front e o build passa.
- [ ] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar service HTTP do Angular e rotas do BFF com respostas controladas para lista, criação e consulta de referência.
- Testar validação do formulário, lista vazia, sucesso e falha das ações principais.
- Verificar manualmente o fluxo integrado com o Spring quando os endpoints necessários estiverem prontos.

## 11. Decisões pendentes

1. Confirmar esta SPEC e qual catálogo da SPEC-02 será mostrado na tela de referência.
2. Definir versões de Angular e Node, contratos do BFF, estrutura mínima do projeto e forma de servir front e BFF em desenvolvimento e na entrega acadêmica.
3. Aprovar o plano de implementação e as dependências necessárias antes de escrever código.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-30 | Escopo de mini app em Angular moderno proposto para revisão, alinhado ao PDI e ao fluxo de referência da Ubots. |
| 2026-11-30 | Separação do front e BFF em `d20codex-web` e fluxo Angular → BFF → Spring registrados conforme decisão do responsável pelo projeto; SPEC permanece em revisão. |
