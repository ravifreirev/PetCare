# 🐾 PetCare

Sistema de linha de comando para cadastro de **tutores** e seus **pets**, desenvolvido em Java para a disciplina de Programação Orientada a Objetos (ADS).

Autor: Ravi Freire

## Funcionalidades

- CRUD completo de **Tutor** e de **Pet** (cadastrar, listar, atualizar, excluir)
- Relacionamento: um tutor pode ter vários pets (`pet.tutor_id` → `tutor.id`)
- Validação dos dados (CPF com dígitos verificadores, CEP, telefone, campos obrigatórios, tamanhos e idade)
- Tratamento de erros: uma entrada inválida mostra a mensagem e volta ao menu
- Consulta de endereço pelo CEP usando a API pública **ViaCEP** (rua, cidade e estado são preenchidos automaticamente)
- Cópia de segurança dos tutores e pets em arquivo

## Tecnologias

- Java 21
- Maven (com Maven Wrapper incluído, não precisa instalar)
- MySQL 8 (JDBC)
- Gson (leitura do JSON da API)
- dotenv-java (leitura do arquivo `.env`)

## Pré-requisitos

- JDK 21 instalado
- MySQL Server em execução
- Conexão com a internet (para consultar o ViaCEP e baixar as dependências)

> No macOS, com Homebrew: `brew install --cask temurin@21`, `brew install mysql` e `brew services start mysql`. O `root` do MySQL instalado assim vem sem senha.

## Instalação e execução

### 1. Clonar o repositório

```bash
git clone https://github.com/ravifreirev/PetCare
cd PetCare
```

### 2. Criar o banco de dados

Execute o script `schema.sql` no MySQL:

```bash
mysql -u root -p < schema.sql
```

Se o seu `root` não tem senha, retire o `-p`. No PowerShell do Windows o `<` não funciona; use `cmd /c "mysql -u root -p < schema.sql"`.

Ou abra o arquivo no MySQL Workbench e execute-o (File → Open SQL Script → Run).

### 3. Configurar o arquivo `.env`

Copie o arquivo de exemplo (no Windows PowerShell: `copy .env.example .env`):

```bash
cp .env.example .env
```

O `.env` fica na mesma pasta do `pom.xml`. Se o seu MySQL tem senha, escreva-a depois de `DB_PASSWORD=`:

```
DB_URL=jdbc:mysql://localhost:3306/petcare
DB_USER=root
DB_PASSWORD=
```

### 4. Executar o projeto

**Pelo terminal**, na pasta do projeto (onde está o `pom.xml`):

macOS e Linux:
```bash
./mvnw compile exec:java
```

Windows:
```bash
.\mvnw.cmd compile exec:java
```

**Pelo IntelliJ IDEA:** abra a pasta do projeto, aguarde o Maven baixar as dependências e execute a classe `Main` (`br.edu.poo.m0024.Main`).

> O programa lê o `.env` a partir da pasta onde é executado. Execute sempre a partir da raiz do projeto.

## Como usar

Ao executar, o menu é exibido. Digite o número da opção desejada:

```
TUTORES                          PETS
  1 - Cadastrar tutor              5 - Cadastrar pet
  2 - Listar tutores               6 - Listar pets
  3 - Atualizar tutor              7 - Atualizar pet
  4 - Excluir tutor                8 - Excluir pet

CÓPIA DE SEGURANÇA
  9 - Salvar cópia de segurança
  10 - Ver cópia de segurança

  0 - Sair
```

- No cadastro de tutor, o endereço vem do ViaCEP a partir do CEP.
- Para cadastrar um pet, informe o ID de um tutor que já exista.
- Para excluir um tutor, exclua antes os pets dele.
- A opção 9 grava tutores e pets no arquivo `copia_petcare.dat` (na pasta do projeto) e a 10 mostra o que foi gravado. A cópia não altera o banco.

## Dependências (pom.xml)

| Dependência | Versão |
|---|---|
| mysql-connector-j | 9.5.0 |
| dotenv-java | 3.2.0 |
| gson | 2.13.2 |

## Estrutura do projeto

```
src/main/java/br/edu/poo/m0024/
├── Main.java            # menu interativo
├── model/               # Registro (abstrata), Tutor e Pet
├── dao/                 # CrudDAO (interface), TutorDAO e PetDAO
├── database/            # Conexao (conexão JDBC)
├── api/                 # ViaCepService e ViaCepResposta
├── exception/           # DadoInvalidoException
└── util/                # CopiaDeSeguranca e RotinaDeCopia
```

## Conceitos de POO no código

- **Encapsulamento e construtores:** atributos privados e setters que validam, em `Tutor` e `Pet`.
- **Herança, classe abstrata e polimorfismo:** `Tutor` e `Pet` estendem `Registro`, e o `Main` lista qualquer `Registro` chamando `getDetalhes()`, que executa a versão do objeto real.
- **Interface:** `CrudDAO<T>` define o CRUD que `TutorDAO` e `PetDAO` implementam.
- **Arrays:** as opções do menu e os dados gravados na cópia de segurança.
- **Exceções:** `try/catch`, `throw`, `throws` e a exceção própria `DadoInvalidoException`.
- **Serialização e threads:** `CopiaDeSeguranca` grava os objetos em arquivo, e `RotinaDeCopia` (um `Runnable`) executa essa tarefa em uma `Thread`.
- **Padrão DAO:** o `Main` não escreve SQL; quem acessa o banco são `TutorDAO` e `PetDAO`.

## Se algo der errado

- `Unknown database 'petcare'`: o `schema.sql` ainda não foi executado (passo 2).
- `Access denied for user`: confira `DB_USER` e `DB_PASSWORD` no `.env`.
- `Configuração do banco incompleta`: o `.env` não existe ou está sem `DB_URL`/`DB_USER` (passo 3).
- `release version 21 not supported`: o JDK instalado é mais antigo que o 21.
