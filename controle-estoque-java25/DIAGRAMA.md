# Diagramas do sistema

Todos os blocos abaixo são Mermaid. O GitHub desenha cada um deles direto na página; para exportar imagem, cole o código em [mermaid.live](https://mermaid.live).

Sugestão de ordem para explicar: 1 (visão geral) → 2 (menu) → 3 (classes do modelo) → 4 (como as camadas se ligam) → 5 (uma saída de estoque, passo a passo) → 6 (vida de um produto).

## 1. Visão geral em camadas

A tela só pede e mostra; as regras ficam no serviço; os dados ficam nos repositórios.

```mermaid
flowchart LR
  subgraph Telas
    C[ConsoleUI]
    J[JanelaPrincipal]
  end
  V[Validador]
  S[EstoqueService<br/>regras do estoque]
  R[(Repositorio<br/>em memória)]
  M[Produto, Categoria<br/>e Fornecedor]
  C --> S
  J --> S
  C -.-> V
  J -.-> V
  S --> R
  R --> M
```

## 2. Menu do console

```mermaid
flowchart TD
  M[Menu principal] --> P[1 Produtos]
  M --> C[2 Categorias]
  M --> F[3 Fornecedores]
  M --> E[4 Entrada]
  M --> S[5 Saída]
  M --> R[6 Relatórios]
  P --> CRUD[Cadastrar, editar,<br/>excluir ou consultar]
  C --> CRUD
  F --> CRUD
  E --> MOV[Escolhe o produto<br/>e a quantidade]
  S --> MOV
  MOV --> AL{Estoque ficou<br/>no mínimo ou abaixo?}
  AL -- sim --> ALERTA[Mostra o alerta de reposição]
  AL -- não --> M
  ALERTA --> M
  R --> R1[Estoque baixo]
  R --> R2[Vencidos e a vencer em 30 dias]
  R --> R3[Histórico]
  R --> R4[Valor total]
```

## 3. Modelo (entidades)

```mermaid
classDiagram
  class Identificavel {
    <<interface>>
    +getId() int
    +getNome() String
  }
  class Alertavel {
    <<interface>>
    +precisaRepor() boolean
    +mensagemAlerta() String
  }
  class Produto {
    <<abstract sealed>>
    -int id
    -String nome
    -double preco
    -int quantidade
    -int estoqueMinimo
    +entrada(int)
    +saida(int)
    +detalhes()* String
    +podeSair()* boolean
  }
  class ProdutoCosmetico {
    <<final>>
    -LocalDate validade
    -int volumeMl
  }
  class MaterialApoio {
    <<final>>
    -String uso
  }
  class Categoria {
    <<record>>
    int id
    String nome
    String descricao
  }
  class Fornecedor {
    <<record>>
    int id
    String nome
    String cnpj
    String email
  }
  class Movimentacao {
    <<record>>
    TipoMovimentacao tipo
    int produtoId
    String produto
    int quantidade
    LocalDateTime dataHora
  }
  class TipoMovimentacao {
    <<enumeration>>
    ENTRADA
    SAIDA
  }
  Identificavel <|.. Produto
  Alertavel <|.. Produto
  Identificavel <|.. Categoria
  Identificavel <|.. Fornecedor
  Produto <|-- ProdutoCosmetico
  Produto <|-- MaterialApoio
  Produto --> Categoria
  Produto --> Fornecedor
  Movimentacao --> TipoMovimentacao
```

## 4. Camadas e exceções

```mermaid
classDiagram
  class Main {
    +main()$
  }
  class MainGUI {
    +main()$
  }
  class ConsoleUI {
    +iniciar()
  }
  class Entrada {
    +texto() String
    +inteiro() int
    +decimal() double
  }
  class JanelaPrincipal
  class BarraNivel
  class RankingLinhas
  class Tema
  class EstoqueService {
    +movimentar()
    +atualizarCategoria()
    +atualizarFornecedor()
    +removerCategoria()
    +removerFornecedor()
    +estoqueBaixo() List
    +vencendoEm(int) List
    +buscarPorNome(String) List
    +valorTotal() double
  }
  class Repositorio~T~ {
    -Map itens
    -int ultimoId
    +proximoId() int
    +salvar(T)
    +buscar(int) T
    +remover(int)
    +listar() List
  }
  class Validador {
    <<utility>>
    +texto()
    +positivo()
    +email()
    +cnpj()
    +data()
  }
  class EstoqueException
  class ValidacaoException
  class EstoqueInsuficienteException
  class EntidadeNaoEncontradaException
  Main ..> ConsoleUI
  MainGUI ..> JanelaPrincipal
  ConsoleUI --> EstoqueService
  ConsoleUI *-- Entrada
  ConsoleUI ..> Validador
  JanelaPrincipal --> EstoqueService
  JanelaPrincipal ..> BarraNivel
  JanelaPrincipal ..> RankingLinhas
  JanelaPrincipal ..> Tema
  JanelaPrincipal ..> Validador
  EstoqueService *-- "3" Repositorio
  RuntimeException <|-- EstoqueException
  EstoqueException <|-- ValidacaoException
  EstoqueException <|-- EstoqueInsuficienteException
  EstoqueException <|-- EntidadeNaoEncontradaException
```

## 5. Registrar uma saída, passo a passo

Mostra quem chama quem e onde cada erro nasce.

```mermaid
sequenceDiagram
  actor U as Usuário
  participant UI as ConsoleUI
  participant S as EstoqueService
  participant R as Repositorio
  participant P as Produto
  U->>UI: opção 5, id e quantidade
  UI->>S: movimentar(id, SAIDA, qtd)
  S->>R: buscar(id)
  alt id não existe
    R-->>UI: EntidadeNaoEncontradaException
    UI-->>U: Erro: Nenhum registro com esse id
  else produto encontrado
    R-->>S: Produto
    S->>P: saida(qtd)
    alt quantidade menor ou igual a zero
      P-->>UI: ValidacaoException
      UI-->>U: Erro: Quantidade deve ser maior que zero
    else produto vencido
      P-->>UI: ValidacaoException
      UI-->>U: Erro: Produto vencido não pode sair
    else maior que o estoque
      P-->>UI: EstoqueInsuficienteException
      UI-->>U: Erro: Estoque insuficiente
    else saída válida
      P-->>S: quantidade atualizada
      S->>S: grava a Movimentacao no histórico
      S-->>UI: concluído
      UI->>P: precisaRepor()
      opt estoque no mínimo ou abaixo
        UI-->>U: ALERTA com a quantidade e o mínimo
      end
    end
  end
```

## 6. Vida de um produto no estoque

```mermaid
stateDiagram-v2
  [*] --> EstoqueBaixo: cadastro com quantidade 0
  EstoqueBaixo --> Normal: entrada acima do mínimo
  Normal --> EstoqueBaixo: saída leva ao mínimo ou abaixo
  Normal --> Vencido: validade passa (só cosméticos)
  EstoqueBaixo --> Vencido: validade passa (só cosméticos)
  Vencido --> Vencido: saída bloqueada
  note right of Vencido
    Entrada ainda é permitida
    Material de apoio nunca vence
  end note
```
