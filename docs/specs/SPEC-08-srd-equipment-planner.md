# SPEC-08 — Planejador de equipamento (SRD 2014)

**Status:** CONCLUÍDA. Entrega aprovada pelo responsável em 2026-12-04.

## Objetivo

Encontrar armaduras, escudos e armas sem conhecer seus nomes. Entender suas diferenças e ver como o equipamento altera a defesa da ficha.

## Requisitos

1. Carregar o catálogo ao abrir a ficha. A busca por nome é opcional e combina com os filtros Todos, Armas, Armaduras, Escudos e Outros. Rótulos em português e nomes conforme o catálogo.
2. Exibir dado e tipo de dano nas armas, CA nas armaduras, bônus nos escudos e a descrição original quando disponível.
3. Calcular a CA por equipamento no Spring. A base é 10 + modificador de Destreza sem armadura. Armaduras leves aplicam o modificador inteiro, médias limitam seu valor a +2, e pesadas ignoram Destreza. Escudo equipado soma seu bônus. Mostrar valor total e componentes na ficha.
4. Atualizar a defesa junto com o inventário após alterações. Se faltarem dados da armadura equipada ou a fonte estiver indisponível, mostrar erro com opção de tentar novamente.

A consulta de categoria da API pública pode misturar equipamentos comuns e itens mágicos. O catálogo mantém as referências de equipamento comum para que a lista use o mesmo conjunto aceito pelas rotas de detalhe e inventário.

## Responsabilidades

Spring aplica as regras de equipamento. Os componentes Angular controlam apresentação, filtros e estado local. D20Api encapsula o HTTP. Após equipar ou desequipar, recarregar o inventário inteiro para refletir trocas automáticas.

## Verificação

Abrir a ficha, navegar por categoria, abrir os detalhes de um item e adicionar cota de malha e escudo. Equipar ambos deve mostrar CA 18. Desequipar o escudo deve mostrar CA 16. Conferir limite de Destreza com armadura média e penalidade quando o modificador é negativo.

Em 2026-12-04, os testes Spring, os 14 testes Angular e o build do front passaram. A verificação HTTP com PostgreSQL e o catálogo público confirmou o filtro de armaduras, o dano da espada longa (1d8) e a sequência de CA 10, 16, 18 e 16 ao equipar cota de malha e escudo e depois desequipar o escudo.

## Próxima etapa

Criação guiada e progressão de atributos são requisitos de outra etapa. A CA desta etapa representa a contribuição de equipamento comum e Destreza. Características de classe, magias, talentos, itens mágicos, proficiência, combate e novos espaços de equipamento ficam fora deste recorte.
