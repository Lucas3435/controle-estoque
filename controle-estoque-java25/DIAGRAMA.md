# Diagrama de Classes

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
    <<abstract>>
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
  class MaterialApoio {
    -String uso
  }
  class ProdutoCosmetico {
    -LocalDate validade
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
  class Repositorio~T~ {
    -Map itens
    -int ultimoId
    +proximoId()
    +salvar(T)
    +buscar(int)
    +remover(int)
    +listar()
  }
  class EstoqueService {
    +movimentar()
    +atualizarCategoria()
    +atualizarFornecedor()
    +removerCategoria()
    +removerFornecedor()
    +estoqueBaixo()
    +vencendoEm()
    +buscarPorNome()
    +valorTotal()
  }
  class ConsoleUI {
    +iniciar()
  }
  class Entrada {
    +texto()
    +inteiro()
    +decimal()
  }
  class Validador {
    <<utility>>
    +texto()
    +positivo()
    +email()
    +cnpj()
    +data()
  }
  class Main {
    +main()$
  }
  class EstoqueException
  class ValidacaoException
  class EstoqueInsuficienteException
  class EntidadeNaoEncontradaException
  RuntimeException <|-- EstoqueException
  EstoqueException <|-- ValidacaoException
  EstoqueException <|-- EstoqueInsuficienteException
  EstoqueException <|-- EntidadeNaoEncontradaException
  Identificavel <|.. Produto
  Alertavel <|.. Produto
  Identificavel <|.. Categoria
  Identificavel <|.. Fornecedor
  Produto <|-- MaterialApoio
  Produto <|-- ProdutoCosmetico
  Produto --> Categoria
  Produto --> Fornecedor
  Movimentacao --> TipoMovimentacao
  EstoqueService *-- "3" Repositorio
  EstoqueService *-- "*" Movimentacao
  ConsoleUI --> EstoqueService
  ConsoleUI *-- Entrada
  ConsoleUI ..> Validador
  Main ..> ConsoleUI
  class MainGUI {
    +main()$
  }
  class JanelaPrincipal
  class BarraNivel
  class Tema
  JFrame <|-- JanelaPrincipal
  MainGUI ..> JanelaPrincipal
  JanelaPrincipal --> EstoqueService
  JanelaPrincipal ..> BarraNivel
  JanelaPrincipal ..> Tema
```
