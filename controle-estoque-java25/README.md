# Sistema de Controle de Estoque (produtos Natura)

Projeto de Programação Orientada a Objetos em Java. Controla o estoque de uma revenda de cosméticos: cadastro de produtos, categorias (linhas) e fornecedores (distribuidoras), entradas e saídas, alertas de estoque mínimo e relatórios.

Há duas telas sobre as mesmas regras de negócio:

- **Console** (`Main`): é a interface pedida na especificação.
- **Janelas** (`MainGUI`): extra, com visual gráfico.

Os dados ficam só na memória e se perdem ao fechar o programa. Ao abrir, o sistema carrega dados de exemplo (fictícios): 44 produtos, 7 categorias e 10 distribuidoras.

---

## 1. Como executar

Requer **Java 25 ou superior** (confira com `java -version`).

| O que abrir | Como |
|---|---|
| Console | Duplo clique em `executar.bat` (Windows) ou `java -jar ControleEstoque.jar` |
| Janelas | `java -jar ControleEstoque-janelas.jar` |

Compilar a partir do código, na pasta do projeto:

    # Linux/macOS
    javac --release 25 -encoding UTF-8 -d out $(find src -name "*.java")
    java -cp out estoque.Main        # console
    java -cp out estoque.MainGUI     # janelas

    # Windows (PowerShell)
    javac --release 25 -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out estoque.Main

Se os acentos aparecerem errados no terminal do Windows, use `chcp 1252` e rode com `java -Dfile.encoding=Cp1252 -jar ControleEstoque.jar` (é o que o `executar.bat` já faz).

---

## 2. Estrutura do projeto

    src/estoque/
    ├── Main.java, MainGUI.java      pontos de entrada e dados de exemplo
    ├── model/                       entidades do sistema
    ├── interfaces/                  contratos comuns
    ├── exception/                   erros de negócio
    ├── repository/                  armazenamento em memória
    ├── service/                     regras do estoque
    ├── util/                        validações
    └── ui/                          console (e ui/gui: janelas)

O fluxo é sempre **tela → serviço → repositório → modelo**. A tela só lê e mostra dados; quem decide o que é permitido é o `EstoqueService` e as próprias entidades.

---

## 3. As classes

### 3.1 Pacote `model` (entidades)

**`Produto`** (classe abstrata e selada): base de todo item do estoque. Guarda id, nome, preço, quantidade, estoque mínimo, categoria e fornecedor. Só pode ter dois filhos: `ProdutoCosmetico` e `MaterialApoio`.

| Método | O que faz |
|---|---|
| `entrada(qtd)` | Soma unidades ao estoque. A quantidade precisa ser maior que zero. |
| `saida(qtd)` | Retira unidades. Recusa produto vencido e quantidade maior que o estoque. |
| `precisaRepor()` | Verdadeiro quando a quantidade é menor ou igual ao estoque mínimo. |
| `mensagemAlerta()` | Texto do alerta, ex.: `ALERTA: Ekos Castanha com 5 un. (mínimo: 6)`. |
| `detalhes()` | *Abstrato.* Cada tipo descreve a si mesmo (polimorfismo). |
| `podeSair()` | *Abstrato.* Diz se o produto pode ser vendido. |
| `setNome`, `setPreco`, `setEstoqueMinimo`, `setCategoria`, `setFornecedor` | Alteram o produto, com validação (nome obrigatório, preço maior que zero, mínimo não negativo). |

A quantidade **não tem setter**: ela só muda por `entrada()` e `saida()`, e isso é o encapsulamento do projeto.

**`ProdutoCosmetico`**: perfumes, hidratantes, sabonetes etc. Tem **volume em ml** e **validade**. `podeSair()` retorna falso se a validade já passou, então produto vencido não é vendido.

**`MaterialApoio`**: sacolas, catálogos, amostras. Não tem validade, e guarda só o **uso** (ex.: "embalagem de presente"). `podeSair()` é sempre verdadeiro.

**`Categoria`** (*record*): id, nome e descrição. É imutável, então editar significa criar outro com o mesmo id.

**`Fornecedor`** (*record*): id, nome, CNPJ e e-mail (as distribuidoras).

**`Movimentacao`** (*record*): registro do histórico, com tipo, produto, quantidade e data/hora.

**`TipoMovimentacao`** (*enum*): `ENTRADA` ou `SAIDA`.

### 3.2 Pacote `interfaces`

| Interface | Métodos | Quem implementa |
|---|---|---|
| `Identificavel` | `getId()`, `getNome()` | Produto, Categoria, Fornecedor |
| `Alertavel` | `precisaRepor()`, `mensagemAlerta()` | Produto |

### 3.3 Pacote `exception`

Todas herdam de `EstoqueException`. A tela captura essa classe e mostra a mensagem, sem derrubar o programa.

| Exceção | Quando acontece |
|---|---|
| `ValidacaoException` | Dado inválido: campo vazio, preço zero, CNPJ errado, produto vencido, exclusão de item em uso. |
| `EstoqueInsuficienteException` | Saída maior que a quantidade em estoque. |
| `EntidadeNaoEncontradaException` | Id que não existe. |

### 3.4 Pacote `repository`

**`Repositorio<T extends Identificavel>`**: CRUD genérico em memória. Usa um `LinkedHashMap`, que mantém a ordem de cadastro. Existem três repositórios: produtos, categorias e fornecedores.

| Método | O que faz |
|---|---|
| `proximoId()` | Gera o próximo id sequencial. |
| `salvar(item)` | Cadastra ou substitui o item com aquele id. |
| `buscar(id)` | Devolve o item ou lança `EntidadeNaoEncontradaException`. |
| `remover(id)` | Remove o item (falha se o id não existir). |
| `listar()` | Devolve uma cópia da lista. |

### 3.5 Pacote `service`

**`EstoqueService`**: concentra as regras de negócio.

| Método | O que faz |
|---|---|
| `movimentar(id, tipo, qtd)` | Registra entrada ou saída e grava no histórico. |
| `atualizarCategoria(nova)` / `atualizarFornecedor(novo)` | Troca o record e atualiza os produtos que usavam o antigo. |
| `removerCategoria(id)` / `removerFornecedor(id)` | Bloqueia a exclusão se algum produto ainda usa o item. |
| `estoqueBaixo()` | Produtos no mínimo ou abaixo dele. |
| `vencendoEm(dias)` | Cosméticos que vencem até a data limite (inclui os já vencidos). |
| `buscarPorNome(trecho)` | Busca por parte do nome, sem diferenciar maiúsculas. |
| `valorTotal()` | Soma preço × quantidade de todos os produtos. |
| `historico()` | Lista de movimentações (somente leitura). |

### 3.6 Pacote `util`

**`Validador`**: validações usadas pelas telas.

| Método | O que valida |
|---|---|
| `texto(valor, campo)` | Obrigatório, sem espaços nas pontas. |
| `positivo(valor, campo)` | Inteiro maior que zero. |
| `email(valor)` | Formato básico de e-mail. |
| `cnpj(valor)` | Confere os dígitos verificadores; aceita pontuação e o CNPJ alfanumérico. |
| `data(valor)` | Data no formato `dd/mm/aaaa`; recusa datas que não existem (ex.: 31/02). |

### 3.7 Pacote `ui` (console)

- **`ConsoleUI`**: desenha os menus e chama o serviço. Captura `EstoqueException` e mostra `Erro: ...`.
- **`Entrada`**: lê o teclado. Se o usuário digitar letra onde se espera número, pergunta de novo. No preço, aceita vírgula (`9,90`).

### 3.8 Pacote `ui.gui` (janelas)

- **`JanelaPrincipal`**: janela com menu lateral, tabelas, formulários e mensagens de erro.
- **`Tema`**: cores, fontes e botões do visual.
- **`BarraNivel`**: desenha o nível de estoque de cada produto; o traço marca o mínimo e a barra fica vermelha no alerta.
- **`RankingLinhas`**: mostra o valor em estoque por linha de produtos.

### 3.9 Pontos de entrada

- **`Main`**: carrega os dados de exemplo e abre o console.
- **`MainGUI`**: carrega os mesmos dados e abre a janela.

---

## 4. Regras do sistema

- Todo produto é cadastrado com **quantidade 0**. Para ter unidades, registre uma **entrada**.
- **Alerta**: dispara quando a quantidade é menor ou igual ao estoque mínimo. O console mostra o aviso após cada movimentação e a contagem no topo do menu.
- **Produto vencido** não pode sair do estoque (mas pode receber entrada).
- **Categoria ou fornecedor em uso** não pode ser excluído.
- Na edição de produto, mudam nome, preço, estoque mínimo, categoria e fornecedor. Tipo, validade, volume e uso não mudam depois do cadastro.
- Ids são sequenciais e nunca se repetem na mesma execução.

---

## 5. Guia de uso (console)

O menu principal aparece assim:

    === CONTROLE DE ESTOQUE === (alertas: 9)
    1-Produtos  2-Categorias  3-Fornecedores  4-Entrada  5-Saída  6-Relatórios  0-Sair
    Opção:

Digite o número e aperte Enter. O número entre parênteses é a quantidade de produtos em alerta.

**Consultar produtos:** `1` → `4` → Enter (vazio lista todos) ou digite parte do nome.

**Cadastrar categoria:** `2` → `1` → informe nome e descrição.

**Cadastrar fornecedor:** `3` → `1` → informe nome, CNPJ e e-mail. Para testar, use o CNPJ `11.444.777/0001-61`.

**Cadastrar produto:** `1` → `1`. O sistema pergunta o tipo (1-Cosmético, 2-Material de apoio) e lista as categorias e os fornecedores para você escolher pelo id. Depois informe nome, preço, estoque mínimo e os dados do tipo: validade `dd/mm/aaaa` e volume em ml (cosmético) ou o uso (material de apoio).

**Registrar entrada:** `4` → escolha o id do produto → informe a quantidade.

**Registrar saída:** `5` → id → quantidade. Se o estoque ficar no mínimo ou abaixo, o aviso aparece na hora.

**Editar ou excluir:** nos menus de produtos, categorias e fornecedores, use `2` (editar) ou `3` (excluir) e informe o id.

**Relatórios (`6`):**

| Opção | Mostra |
|---|---|
| 1 | Produtos com estoque baixo |
| 2 | Cosméticos vencidos ou que vencem em 30 dias |
| 3 | Histórico de movimentações |
| 4 | Valor total em estoque |

### Exemplo de sessão

1. `5`, id `4`, quantidade `99` → `Erro: Estoque insuficiente de ...`. O estoque não muda.
2. `5`, id `4`, quantidade `1` → `Movimentação registrada.` e o alerta de reposição.
3. `6` → `1` → lista todos os produtos em alerta.
4. `3` → `3` → id `1` → `Erro: Fornecedor em uso por algum produto.`

### Mensagens de erro comuns

| Mensagem | Causa |
|---|---|
| `Nome é obrigatório.` | Campo deixado em branco |
| `Preço inválido.` | Preço zero, negativo ou não numérico |
| `CNPJ inválido.` / `E-mail inválido.` | Formato ou dígitos errados |
| `Data inválida. Use dd/mm/aaaa.` | Data fora do formato ou inexistente |
| `Produto vencido não pode sair do estoque.` | Saída de cosmético vencido |
| `Categoria em uso por algum produto.` | Exclusão bloqueada |
| `Nenhum registro com id N.` | Id inexistente |

---

## 6. Guia de uso (janelas)

O menu da esquerda alterna entre **Produtos**, **Categorias**, **Fornecedores** e **Histórico**.

- **Produtos:** no topo ficam o valor total, os itens para repor e os que vencem em 30 dias, além do ranking de valor por linha. Use o campo *Buscar* e o filtro (Todos, Estoque baixo, Vencem em 30 dias). A barra de nível fica vermelha quando o produto está no mínimo ou abaixo.
- **Para registrar entrada, saída, editar ou excluir**, clique primeiro na linha do produto e depois no botão. Sem linha selecionada, aparece o aviso para escolher uma.
- **Novo produto:** escolha o tipo; os campos mudam entre cosmético (validade e volume) e material de apoio (uso).
- Erros de validação aparecem numa caixa de mensagem, e o formulário continua aberto com o que você digitou.

---

## 7. Conceitos de POO aplicados

| Conceito | Onde |
|---|---|
| Classes e objetos | Todas as entidades e serviços |
| Encapsulamento | `Produto` (atributos privados, quantidade sem setter) |
| Herança e polimorfismo | `Produto` → `ProdutoCosmetico` e `MaterialApoio` (`detalhes()`, `podeSair()`) |
| Classe abstrata e selada | `Produto` |
| Interfaces | `Identificavel`, `Alertavel` |
| Records | `Categoria`, `Fornecedor`, `Movimentacao` |
| Enum | `TipoMovimentacao` |
| Generics | `Repositorio<T>` |
| Coleções | `LinkedHashMap` (repositório), `ArrayList` (histórico) |
| Exceções próprias | pacote `exception` |
| Validação de dados | `Validador` |

Os diagramas estão em Mermaid, que o GitHub desenha direto na página: `DIAGRAMA-SIMPLES.md` (4 desenhos fáceis de entender) e `DIAGRAMA.md` (versão detalhada, com classes, sequência e estados). Para exportar imagem, cole o código de um bloco, sem as linhas de ```, em mermaid.live.

---

## 8. Limitações

- Não há gravação em arquivo: ao fechar o programa, os dados voltam aos exemplos.
- Preços, quantidades e distribuidoras dos exemplos são fictícios.
