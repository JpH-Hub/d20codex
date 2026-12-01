# SPEC-02 — Integração com a API pública de D&D

## 1. Identificação e status

- **Etapa:** SPEC-02.
- **Status:** CONCLUÍDA.

## 2. Objetivo

Consultar dados de referência da D&D 5e SRD API, versão 2014, para apresentar raças, classes e equipamentos e apoiar a futura gestão do inventário.

## 3. Contexto e dependências

- A SPEC-01 define o CRUD local de personagens. A implementação desta etapa depende da conclusão da SPEC-01, mas a documentação pode ser revisada antes disso por decisão do responsável pelo projeto.
- A [documentação oficial](https://docs.dnd5eapi.co/introduction) informa a base `https://www.dnd5eapi.co/api`, acesso público somente para leitura e recursos da versão 2014.
- As [referências da API](https://docs.dnd5eapi.co/reference/schemas) usam `index`, `name` e `url` para itens de catálogo. O `index` identifica recursos externos; não é o `id` local do banco.
- A SPEC-03 consumirá os dados de equipamentos definidos aqui.

## 4. Escopo

- Consultar listas de raças, classes e equipamentos da API externa por meio do back-end.
- Consultar detalhes de uma raça, classe ou equipamento por `index`.
- Oferecer pesquisa de equipamentos por nome e filtro por categoria, conforme decisão pendente.
- Converter respostas externas em DTOs próprios e tratar falhas da integração.

## 5. Fora do escopo

- Alterar dados da API externa, importar todo o catálogo para o banco ou manter cache persistente.
- Validar retroativamente `race` e `characterClass` dos personagens cadastrados na SPEC-01.
- Criar inventário ou salvar equipamento local; essas operações pertencem à SPEC-03.
- Consumir recursos da versão 2024, GraphQL, autenticação ou telas do front-end.

## 6. Requisitos funcionais

### 6.1 Operações propostas

| Operação | Método e rota local | Resultado de sucesso |
| --- | --- | --- |
| Listar raças | `GET /api/dnd/races` | `200 OK`, lista de `index` e `name` |
| Detalhar raça | `GET /api/dnd/races/{index}` | `200 OK`, detalhes selecionados da raça |
| Listar classes | `GET /api/dnd/classes` | `200 OK`, lista de `index` e `name` |
| Detalhar classe | `GET /api/dnd/classes/{index}` | `200 OK`, detalhes selecionados da classe |
| Listar equipamentos | `GET /api/dnd/equipment` | `200 OK`, lista de `index` e `name` |
| Detalhar equipamento | `GET /api/dnd/equipment/{index}` | `200 OK`, `index`, `name`, categoria, peso e descrição quando disponíveis |

As listas vazias são `[]`. Raça retorna `index`, `name`, `size`, `speed` e `languages` (`index`, `name`). Classe retorna `index`, `name`, `hitDie` e `savingThrows` (`index`, `name`). Equipamento retorna `index`, `name`, `category`, `weight` e `description` como lista de parágrafos. Campos opcionais ausentes na origem são `null` no detalhe, sem valores inventados; uma descrição vazia permanece `[]`.

### 6.2 Pesquisa e filtro propostos

`GET /api/dnd/equipment?name={text}&category={index}` pesquisa nomes sem diferenciar maiúsculas de minúsculas e filtra pela categoria externa. Os parâmetros são opcionais e combináveis. Uma pesquisa sem resultados retorna `200` com `[]`. Sem categoria, a busca usa a lista remota de equipamentos; com categoria, usa uma única chamada ao endpoint remoto da categoria, que já fornece seus equipamentos. O filtro por nome é aplicado em memória à lista recebida, sem chamada individual por item.

### 6.3 Falhas

- `index` inexistente na API externa: `404 Not Found` no endpoint local.
- Parâmetros locais inválidos: `400 Bad Request`.
- API externa indisponível, resposta inválida ou tempo esgotado: `502 Bad Gateway` com mensagem em inglês, sem detalhes internos.
- Os corpos de erro seguem o formato aprovado na SPEC-01.

## 7. Requisitos técnicos

- Isolar chamadas HTTP em um cliente de integração; Controllers chamam Services, nunca a API externa diretamente.
- Usar DTOs `record` para respostas externas e locais. Não repassar URLs externas arbitrárias ao cliente HTTP.
- Restringir as chamadas ao host e aos caminhos 2014 configurados; codificar e validar `index` recebido na rota.
- Configurar tempo limite de conexão e de resposta para evitar requisições indefinidas. Registrar contexto útil da falha sem expor dados sensíveis.
- Não adicionar dependências sem aprovação. A escolha do cliente HTTP e dos tempos limite está em decisões pendentes.
- Testes automatizados não dependem da disponibilidade da API real.

## 8. Regras de negócio

- Dados externos são apenas referência. Personagens continuam armazenando `race` e `characterClass` como texto nesta etapa.
- A consulta não grava raças, classes ou equipamentos no PostgreSQL.
- O `index` externo é uma string estável para localizar o recurso; o `id` local de equipamento será criado na SPEC-03.
- Descrição e peso podem estar ausentes. A unidade e a forma de representar peso precisam ser confirmadas antes da persistência na SPEC-03.

## 9. Critérios de aceite

- [x] Os seis endpoints da seção 6.1 retornam DTOs próprios para respostas válidas da API 2014.
- [x] A pesquisa por nome e o filtro por categoria seguem o contrato aprovado, inclusive sem resultados.
- [x] Um `index` desconhecido retorna `404`; falha da origem retorna `502` sem vazar detalhes internos.
- [x] Os tempos limite impedem espera indefinida e há registro da falha de integração.
- [x] Testes usam respostas controladas, sem rede externa, e o build passa com Java 21.
- [x] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar mapeamento de listas e detalhes, incluindo campos opcionais ausentes.
- Testar `index` desconhecido, resposta inesperada, falha de conexão e tempo esgotado.
- Testar busca, filtro e combinação dos parâmetros após aprovação da estratégia.
- Executar testes automatizados com cliente externo simulado e build pelo Gradle Wrapper.

## 11. Decisões registradas

1. As seis rotas da seção 6.1 e os campos de detalhe descritos acima foram aprovados.
2. A pesquisa usa o catálogo ou o endpoint de categoria, seguido de filtro local por nome; não consulta cada equipamento individualmente.
3. As respostas externas usam o inglês padrão da API, sem solicitar tradução.
4. O cliente HTTP é `RestClient`, já disponível no projeto, com limite de conexão de 3 segundos e de leitura de 5 segundos; nenhuma dependência adicional foi aprovada ou adicionada.
5. `desc` permanece uma lista de parágrafos em `description`. `weight` conserva o número original como decimal, sem conversão. A SPEC-03 não persiste esses dois campos, conforme decisão posterior do responsável pelo projeto.
6. O plano e a implementação foram aprovados pelo responsável pelo projeto; a SPEC-02 foi concluída em 2026-12-01.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-29 | Contratos e limites da integração 2014 propostos para revisão. |
| 2026-11-29 | Especificação aprovada pelo responsável pelo projeto; decisões da seção 11 serão fechadas antes da implementação. |
| 2026-11-30 | Decisões técnicas e plano aprovados; implementação iniciada na branch `feature/spec-02-dnd-reference`. |
| 2026-11-30 | Nomes das classes e métodos de catálogo refinados; prefixo das rotas locais alterado para `/api/dnd` após revisão do responsável pelo projeto. |
| 2026-11-30 | Removido o método intermediário `findCatalog`; cada listagem declara explicitamente a rota externa que consulta. |
| 2026-11-30 | `description` do equipamento alterada para lista de parágrafos conforme decisão do responsável pelo projeto; a conversão para persistência será decidida na SPEC-03. |
| 2026-12-01 | Implementação aprovada pelo responsável pelo projeto, integrada à `main` no PR #7 e validada pela CI; SPEC-02 marcada como CONCLUÍDA. |
