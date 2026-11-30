# Referência de fluxo da Ubots para o D20 Codex

Este documento apoia o PDI: entender como uma tela faz uma chamada HTTP, recebe dados e os renderiza. É uma comparação de conceitos, não uma instrução para copiar a arquitetura ou o código da Ubots. `AGENTS.md`, `CONVENTIONS.md` e as SPECs aprovadas do D20 Codex têm prioridade.

## 1. Fluxo observado na Ubots

Uma tela AngularJS chama um service do front. Esse service usa `$http` para chamar o BFF Node. O BFF recebe a requisição, pode verificar sessão e permissões, adapta dados quando necessário e chama a API de domínio. A resposta volta pelo mesmo caminho até o controller, que atualiza o estado exibido pelo template.

```text
Usuário → template/controller AngularJS → service HTTP → BFF Node → API de domínio → banco
Usuário ← template atualizado       ← controller  ← service      ← BFF      ← resposta
```

O BFF é útil quando há uma responsabilidade concreta entre a tela e a API: proteger credenciais, adaptar contratos, reunir respostas ou aplicar regras de sessão. Esses detalhes não fazem parte do mini app do D20 Codex.

## 2. Fluxo mínimo no D20 Codex

Para listar e criar personagens, o Angular moderno chama o BFF Node no repositório `d20codex-web`. O BFF encaminha as chamadas à API REST Spring e adapta respostas ou falhas para a tela quando necessário. O Spring mantém Controller, Service, Repository e as regras de negócio.

```text
Componente Angular → service HTTP → BFF Node → API Spring → Service → Repository → PostgreSQL
Componente Angular ← service HTTP ← BFF Node ← resposta JSON ← Service ← Repository ← banco
```

Para mostrar a **função de adaptação** de uma API externa, uma tela de referência chama o BFF, que consulta um endpoint da SPEC-02 no Spring. O Spring consulta a API pública de D&D e devolve um DTO do D20. O BFF continua específico da interface; a integração com D&D e as regras de domínio permanecem no Spring.

```text
Componente Angular → service HTTP → BFF Node → API Spring → client de integração → API pública de D&D
Componente Angular ← service HTTP ← BFF Node ← DTO do D20 ← mapeamento ← resposta externa
```

## 3. Equivalências para explicar o fluxo

| Conceito | AngularJS na Ubots | Angular moderno no D20 Codex |
| --- | --- | --- |
| Tela | Template e controller, normalmente com `controllerAs: vm` | Template e componente |
| Inicialização | Função de ativação do controller | Inicialização do componente e carregamento dos dados |
| Chamada HTTP | Service com `$http` | Service com `HttpClient` |
| Estado exibido | Propriedades de `vm`/`$scope` | Propriedades ou estado local do componente |
| Formulário | `ng-model` e validação da tela | Formulário do Angular com validadores |
| Renderização de lista | `ng-repeat` | Bloco `@for` |
| Tratamento de erro | Controller recebe rejeição e atualiza a tela | Componente recebe falha do service e atualiza a tela |

AngularJS e Angular moderno **não usam a mesma sintaxe ou estrutura de projeto**. A comparação serve para explicar responsabilidades e fluxo de dados, sem sugerir que estudar um substitui a prática no outro.

## 4. Recorte para o PDI

1. Abrir a lista: componente pede dados ao service; o service chama o BFF; o BFF consulta `GET /api/characters` no Spring; a resposta atualiza a lista.
2. Criar personagem: formulário valida os campos; o service chama o BFF; o BFF encaminha a criação ao Spring; o componente mostra o personagem criado ou um erro.
3. Consultar referência: o front chama o BFF; o BFF chama o Spring; o Spring adapta a resposta da API pública de D&D; a tela renderiza os dados.
4. Na apresentação, explicar a responsabilidade do BFF Node e a diferença entre adaptar uma resposta para a tela e aplicar regras de negócio no Spring.

Ficam fora deste recorte autenticação, permissões, multi-tenant, interceptores, store global, componentes de interface externos e reprodução do frontend legado da Ubots.
