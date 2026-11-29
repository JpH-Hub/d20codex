# SPEC-02 — Integração com a API pública de D&D

## 1. Identificação e status

- **Etapa:** SPEC-02.
- **Status:** APROVADA.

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
| Listar raças | `GET /api/reference/races` | `200 OK`, lista de `index` e `name` |
| Detalhar raça | `GET /api/reference/races/{index}` | `200 OK`, detalhes selecionados da raça |
| Listar classes | `GET /api/reference/classes` | `200 OK`, lista de `index` e `name` |
| Detalhar classe | `GET /api/reference/classes/{index}` | `200 OK`, detalhes selecionados da classe |
| Listar equipamentos | `GET /api/reference/equipment` | `200 OK`, lista de `index` e `name` |
| Detalhar equipamento | `GET /api/reference/equipment/{index}` | `200 OK`, `index`, `name`, categoria, peso e descrição quando disponíveis |

As listas vazias são `[]`. Os detalhes de raça e classe devem ter um contrato próprio com campos úteis para exibição; a seleção exata está em decisões pendentes. Campos ausentes na origem não devem ser inventados.

### 6.2 Pesquisa e filtro propostos

`GET /api/reference/equipment?name={text}&category={index}` pesquisa nomes sem diferenciar maiúsculas de minúsculas e filtra pela categoria externa. Os parâmetros são opcionais e combináveis. Uma pesquisa sem resultados retorna `200` com `[]`. A estratégia e o custo de obter categorias de todos os itens ainda precisam de decisão.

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

- [ ] Os seis endpoints da seção 6.1 retornam DTOs próprios para respostas válidas da API 2014.
- [ ] A pesquisa por nome e o filtro por categoria seguem o contrato aprovado, inclusive sem resultados.
- [ ] Um `index` desconhecido retorna `404`; falha da origem retorna `502` sem vazar detalhes internos.
- [ ] Os tempos limite impedem espera indefinida e há registro da falha de integração.
- [ ] Testes usam respostas controladas, sem rede externa, e o build passa com Java 21.
- [ ] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar mapeamento de listas e detalhes, incluindo campos opcionais ausentes.
- Testar `index` desconhecido, resposta inesperada, falha de conexão e tempo esgotado.
- Testar busca, filtro e combinação dos parâmetros após aprovação da estratégia.
- Executar testes automatizados com cliente externo simulado e build pelo Gradle Wrapper.

## 11. Decisões pendentes

1. Confirmar as rotas locais e quais campos de detalhes de raça e classe serão exibidos.
2. Definir a estratégia de pesquisa/filtro de equipamentos: consulta ao catálogo remoto com enriquecimento de detalhes, endpoint de categorias ou outra solução. Evitar uma chamada por item sem avaliar custo e falhas.
3. Definir idioma das respostas externas: inglês padrão ou `pt-BR`. A [API documenta tradução com fallback por campo](https://docs.dnd5eapi.co/reference/multilingual).
4. Definir cliente HTTP, tempos limite e necessidade de dependência adicional.
5. Confirmar formato de descrição e unidade/precisão de peso antes de persistir equipamentos na SPEC-03.
6. Aprovar esta especificação antes de implementar a integração.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-29 | Contratos e limites da integração 2014 propostos para revisão. |
| 2026-11-29 | Especificação aprovada pelo responsável pelo projeto; decisões da seção 11 serão fechadas antes da implementação. |
