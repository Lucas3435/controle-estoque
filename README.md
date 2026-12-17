# Sistema de Controle de Estoque

Projeto de Programação Orientada a Objetos em Java (console). Requer JDK 25 ou superior.

## Como executar (Java 25 ou superior)
Versão console, que é a da especificação: duplo clique em `executar.bat` (Windows) ou `java -jar ControleEstoque.jar`.

Versão com janelas (extra): `java -jar ControleEstoque-janelas.jar`.

Para compilar a partir do código:

Na pasta do projeto:

Linux/macOS:

    javac --release 25 -encoding UTF-8 -d out $(find src -name "*.java")
    java -cp out estoque.Main

Windows (PowerShell):

    javac --release 25 -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out estoque.Main

## Funcionalidades
- Cadastro, edição, exclusão e consulta de produtos, categorias e fornecedores
- Entrada e saída de estoque, com histórico
- Alerta de estoque mínimo (quantidade menor ou igual ao mínimo)
- Bloqueio de saída de cosmético vencido
- Dados de exemplo com produtos Natura (preços e fornecedor fictícios)
- Relatórios: estoque baixo, vencimentos, movimentações e valor total
- Validação de CNPJ, e-mail, datas e números

Os dados ficam só na memória e se perdem ao fechar. O sistema inicia com dados fictícios.

## Onde está cada conceito
| Conceito | Onde |
|---|---|
| Records e classe selada (sealed) | Categoria, Fornecedor, Movimentacao; Produto selado |
| Encapsulamento | Produto |
| Herança e polimorfismo | ProdutoCosmetico e MaterialApoio (detalhes, podeSair) |
| Interfaces | Identificavel, Alertavel |
| Coleções | Repositorio (LinkedHashMap), histórico (ArrayList) |
| Exceções | pacote exception |
