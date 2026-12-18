# Diagramas

Blocos Mermaid: o GitHub desenha direto na página. Para exportar imagem, cole o código de um bloco (sem as linhas de três crases) em mermaid.live.

## 1. Diagrama de classes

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
    -LocalDate validade
    -int volumeMl
  }
  class MaterialApoio {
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
    String produto
    int quantidade
    LocalDateTime dataHora
  }
  class TipoMovimentacao {
    <<enumeration>>
    ENTRADA
    SAIDA
  }
  class Repositorio~T~ {
    +proximoId() int
    +salvar(T)
    +buscar(int) T
    +remover(int)
    +listar() List
  }
  class EstoqueService {
    +movimentar()
    +estoqueBaixo() List
    +vencendoEm(int) List
    +buscarPorNome(String) List
    +valorTotal() double
  }
  class Validador {
    <<utility>>
    +texto()
    +email()
    +cnpj()
    +data()
  }
  class ConsoleUI {
    +iniciar()
  }
  class Entrada
  class Main
  class EstoqueException
  class ValidacaoException
  class EstoqueInsuficienteException
  class EntidadeNaoEncontradaException
  Identificavel <|.. Produto
  Alertavel <|.. Produto
  Identificavel <|.. Categoria
  Identificavel <|.. Fornecedor
  Produto <|-- ProdutoCosmetico
  Produto <|-- MaterialApoio
  Produto --> Categoria
  Produto --> Fornecedor
  Movimentacao --> TipoMovimentacao
  EstoqueService *-- "3" Repositorio
  EstoqueService *-- "*" Movimentacao
  ConsoleUI --> EstoqueService
  ConsoleUI *-- Entrada
  ConsoleUI ..> Validador
  Main ..> ConsoleUI
  RuntimeException <|-- EstoqueException
  EstoqueException <|-- ValidacaoException
  EstoqueException <|-- EstoqueInsuficienteException
  EstoqueException <|-- EntidadeNaoEncontradaException
```

## 2. O que acontece numa saída de estoque

```mermaid
flowchart TD
  I([Pedido de saída]) --> Q1{Produto existe?}
  Q1 -- não --> E1[Erro: id não encontrado]
  Q1 -- sim --> Q2{Quantidade maior que zero?}
  Q2 -- não --> E2[Erro: quantidade inválida]
  Q2 -- sim --> Q3{Produto vencido?}
  Q3 -- sim --> E3[Erro: vencido não pode sair]
  Q3 -- não --> Q4{Tem unidades suficientes?}
  Q4 -- não --> E4[Erro: estoque insuficiente]
  Q4 -- sim --> OK[Retira e grava no histórico]
  OK --> Q5{No mínimo ou abaixo?}
  Q5 -- sim --> AL[Mostra o ALERTA]
  Q5 -- não --> FIM([Pronto])
  AL --> FIM
```
