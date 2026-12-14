# TP2 – Projeto de Bloco – Eduardo Losso

Sistema de Gestão de Biblioteca Universitária (Java 21, programa de console).

- [`docs/`](docs/) – diagramas UML atualizados (classes, sequência e comunicação) e relatório de rastreabilidade
- [`src/`](src/) – código-fonte da implementação orientada a objetos
- [`tests/`](tests/) – verificações com asserções

## Como executar
```
javac -d out src/*.java
java -cp out Main 1.00
```

## Como executar as verificações
```
javac -cp out -d out tests/VerificacaoTP2.java
java -cp out VerificacaoTP2
```
