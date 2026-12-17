# Como o sistema funciona (versão simples)

São 4 desenhos curtos. Cada caixa é uma parte do sistema ou uma etapa. As setas mostram a ordem.

## 1. O sistema em 4 partes

Você usa a **tela**. A tela pede ao **serviço**, que conhece as regras. O serviço guarda e busca tudo no **repositório**.

```mermaid
flowchart LR
  A["Tela<br/>menu e botões"] --> B["Regras<br/>o que pode e o que não pode"]
  B --> C["Guarda os dados<br/>na memória"]
  C --> D["Produtos<br/>Categorias<br/>Fornecedores"]
```

## 2. Quais tipos de produto existem

Todo produto tem nome, preço, quantidade e estoque mínimo. Há dois tipos, e cada um tem uma informação a mais.

```mermaid
flowchart TD
  P["PRODUTO<br/>nome, preço, quantidade, estoque mínimo"]
  P --> C["COSMÉTICO<br/>tem validade e volume em ml<br/>ex.: perfume, hidratante"]
  P --> M["MATERIAL DE APOIO<br/>tem o uso<br/>ex.: sacola, catálogo"]
  P -. "pertence a uma" .-> CA["CATEGORIA<br/>ex.: Perfumaria"]
  P -. "vem de um" .-> F["FORNECEDOR<br/>a distribuidora"]
```

## 3. O que acontece quando você dá saída em um produto

O sistema faz perguntas, uma de cada vez. Se alguma resposta for ruim, mostra o erro e **não mexe no estoque**.

```mermaid
flowchart TD
  I([Você pede uma saída]) --> Q1{O produto existe?}
  Q1 -- não --> E1[Erro: produto não encontrado]
  Q1 -- sim --> Q2{A quantidade é maior que zero?}
  Q2 -- não --> E2[Erro: quantidade inválida]
  Q2 -- sim --> Q3{O produto está vencido?}
  Q3 -- sim --> E3[Erro: vencido não pode sair]
  Q3 -- não --> Q4{Tem unidades suficientes?}
  Q4 -- não --> E4[Erro: estoque insuficiente]
  Q4 -- sim --> OK[Tira do estoque e anota no histórico]
  OK --> Q5{Chegou no mínimo ou abaixo?}
  Q5 -- sim --> AL[Mostra o ALERTA para repor]
  Q5 -- não --> FIM([Pronto])
  AL --> FIM
  classDef erro fill:#fde8e4,stroke:#b3472d,color:#5a1f10
  classDef bom fill:#e3f1e6,stroke:#2f5d3a,color:#143020
  class E1,E2,E3,E4 erro
  class OK,AL,FIM bom
```

## 4. A vida de um produto

Um produto novo começa com quantidade 0, então já nasce em **estoque baixo**. Depois da primeira entrada ele fica **normal**. Se a validade passar, vira **vencido**.

```mermaid
stateDiagram-v2
  [*] --> EstoqueBaixo: cadastrado com 0 unidades
  EstoqueBaixo --> Normal: chegam unidades
  Normal --> EstoqueBaixo: saídas até o mínimo
  Normal --> Vencido: a validade passa
  EstoqueBaixo --> Vencido: a validade passa
  note right of Vencido
    Não pode mais sair.
    Só cosméticos vencem.
  end note
```
