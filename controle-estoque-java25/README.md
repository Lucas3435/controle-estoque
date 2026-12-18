# Sistema de Controle de Estoque (produtos Natura)

Projeto de POO em Java, com interface no console. Cadastra produtos, categorias e fornecedores, registra entradas e saídas, avisa quando o estoque chega ao mínimo e gera relatórios. Os dados ficam só na memória; ao abrir, o sistema carrega 8 produtos, 4 categorias e 6 fornecedores de exemplo (fictícios).

## Como executar (Java 25)

- **Windows:** duplo clique em `executar.bat`, ou `java -jar ControleEstoque.jar`.
- **Compilar do código:**

      javac --release 25 -encoding UTF-8 -d out src/estoque/*.java src/estoque/*/*.java
      java -cp out estoque.Main

(No PowerShell, liste os arquivos com `(Get-ChildItem -Recurse src -Filter *.java).FullName`.)

## As classes

| Classe | Para que serve |
|---|---|
| `Produto` | Base abstrata e selada. Guarda nome, preço, quantidade, estoque mínimo, categoria e fornecedor. `entrada()` e `saida()` são o único jeito de mudar a quantidade (encapsulamento). `precisaRepor()` dá o alerta. |
| `ProdutoCosmetico` | Produto com volume em ml e validade. Se vencer, `podeSair()` fica falso. |
| `MaterialApoio` | Produto sem validade (sacolas, catálogos), com o uso. |
| `Categoria`, `Fornecedor`, `Movimentacao` | *Records*: dados imutáveis (a movimentação é uma linha do histórico). |
| `TipoMovimentacao` | Enum: `ENTRADA` ou `SAIDA`. |
| `Identificavel`, `Alertavel` | Interfaces: quem tem id e nome, e quem pode gerar alerta. |
| `Repositorio<T>` | Guarda os objetos em memória (um `Map`) e faz o CRUD. |
| `EstoqueService` | Regras do estoque: movimentar, relatórios, bloqueio de exclusão de item em uso. |
| `Validador` | Valida texto, e-mail, CNPJ (dígitos verificadores) e data. |
| `ValidacaoException`, `EstoqueInsuficienteException`, `EntidadeNaoEncontradaException` | Erros do sistema, todos filhos de `EstoqueException`. |
| `ConsoleUI`, `Entrada` | Menus e leitura do teclado. |
| `Main` | Carrega os exemplos e abre o menu. |

O caminho é sempre: **tela → serviço → repositório → produto**. O diagrama de classes está em `DIAGRAMA.md`.

## Regras principais

- Produto novo começa com quantidade 0; use **Entrada** para adicionar unidades.
- Alerta quando a quantidade é menor ou igual ao estoque mínimo.
- Produto vencido não pode sair, e não dá para retirar mais do que existe.
- Categoria ou fornecedor em uso por um produto não pode ser excluído.

## Roteiro da demonstração (cerca de 3 minutos)

Digite o número e aperte Enter. O topo do menu mostra `(alertas: N)`.

1. `1` → `4` → Enter: lista os 8 produtos (o nº 7 está vencido).
2. `5` → id `2` → quantidade `99`: **Erro: estoque insuficiente**.
3. `5` → id `2` → quantidade `2`: movimentação registrada e **ALERTA** de reposição.
4. `5` → id `7` → quantidade `1`: **Erro: produto vencido não pode sair**.
5. `3` → `1` → nome qualquer → CNPJ `123`: **Erro: CNPJ inválido**.
6. `6` → `1`: produtos em alerta. `6` → `2`: vencidos ou a vencer em 30 dias.
7. `0` para sair.

## O que a atividade pede e onde está

| Requisito | Onde |
|---|---|
| Cadastro, edição, exclusão e consulta | Menus 1, 2 e 3 |
| Funções do domínio e relatórios | Entrada e saída (4 e 5), relatórios (6) |
| Classes, encapsulamento, herança e polimorfismo | `Produto` e seus dois filhos |
| Records e interfaces | `Categoria`, `Fornecedor`, `Movimentacao`; `Identificavel`, `Alertavel` |
| Coleções e exceções | `Repositorio` (`Map`), histórico (`List`); pacote `exception` |
| Validação e interface no console | `Validador`, `ConsoleUI` |
| Diagrama, README e comentários | `DIAGRAMA.md`, este arquivo, código comentado |

Persistência em arquivo e relatório escrito estavam riscados na atividade e não foram feitos.
