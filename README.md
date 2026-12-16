# Cutuca

MVP de um app de check-in na academia onde os amigos cobram uns aos outros para ninguém faltar ao treino. Quem não fez check-in no dia pode receber recados no mural, no estilo dos recados do antigo Orkut. Nos grupos, um ranking mostra quem mais treinou no mês.

Projeto final da disciplina de Programação Orientada a Objetos (PROO), curso de Sistemas de Informação do IFAL, com o professor Kenji Kamei.

## Autora

Bárbara Millena Moura Acioli, Sistemas de Informação, IFAL, 2026.

## Link do repositório
GitHub - ![https://github.com/barbaramacioli/cutuca]

## Funcionalidades

- Cadastro e login
- Check-in diário, limitado a um por dia e sem datas futuras
- Dias de descanso, em que o usuário não pode ser cobrado
- Adicionar e remover amigos
- Recado no mural do amigo que não fez check-in no dia
- Grupos com membros, mural do grupo e ranking de check-ins do mês

## Tecnologias

- Java 21
- Maven
- Swing (interface gráfica)
- JDBC com MySQL (aplicação) e H2 em memória (testes)
- JUnit 5

## Como rodar

### 1. Pré-requisitos

- JDK 21 ou superior
- Maven
- MySQL rodando na máquina

### 2. Criar o banco

```bash
mysql -u root -e "CREATE DATABASE cutuca"
mysql -u root cutuca < src/main/resources/schema.sql
```

O script `schema.sql` apaga e recria as tabelas, então pode ser rodado de novo para começar do zero.

### 3. Configurar a conexão

Abra `src/main/resources/db.properties.example` e ajuste o usuário e a senha do seu MySQL. Após o ajuste, renomeie o arquivo removendo o .example.

### 4. Executar a aplicação

```bash
mvn compile exec:java -Dexec.mainClass=br.edu.proo.cutuca.App
```

Também é possível rodar pelo VS Code, com o botão **Run** acima do método `main` da classe `App`.

### 5. Rodar os testes

```bash
mvn clean test
```

### 6. Dados de exemplo

``` mysql -u root cutuca < src/main/resources/seed.sql ```

Essas seeds criam 5 usuários, check-ins, recados, grupos e ranking.

Os testes usam o banco H2 em memória: não precisam do MySQL e não alteram os dados reais. Antes de cada teste, as tabelas são recriadas, então cada teste é independente dos outros.

## Arquitetura

O projeto é dividido em camadas (View, BO, DAO, VO e MySQL), e cada uma só conversa com a vizinha:

| Pacote | Responsabilidade |
|---|---|
| `view` | Telas em Swing. Só chamam os BOs e mostram as mensagens das exceções |
| `bo` | Regras de negócio e validações. Cada BO recebe seus DAOs pelo construtor |
| `bo.regra` | Regras do mural de recados (padrão Strategy) |
| `vo` | Classes que representam os dados do sistema |
| `dao` | Acesso ao banco. Todo DAO implementa `GenericDAO<T, ID>` com CRUD completo |
| `exception` | Exceções do negócio, todas filhas de `CutucaException` |
| `util` | Conexão com o banco, hash de senha e sessão do usuário logado |

A View nunca acessa o banco, e o DAO não tem regra de negócio. Assim, uma mudança no banco fica restrita aos DAOs, e as regras podem ser testadas sem abrir nenhuma tela.

## Padrões de projeto

### Singleton: `ConnectionFactory`

**Onde:** `util/ConnectionFactory.java`

**Como:** o construtor é privado e a única instância é obtida com `ConnectionFactory.getInstance()`.

**Por quê:** a configuração do banco (`db.properties`) é lida uma vez só, e todos os DAOs usam o mesmo ponto de acesso para abrir conexões. Se o banco mudar, só essa classe precisa ser alterada.

### Strategy: `RegraDeRecado`

**Onde:** `bo/regra/`

**Como:** a interface `RegraDeRecado` define um único método, `validar(autor, destinatario, data)`. Cada regra do mural é uma classe que implementa essa interface:

| Regra | O que verifica | Exceção |
|---|---|---|
| `RegraSomenteAmigos` | Autor e destinatário são amigos | `SemConexaoException` |
| `RegraAmigoSemCheckIn` | O amigo ainda não fez check-in no dia | `AmigoJaFezCheckInException` |
| `RegraDiaDeDescanso` | O dia não é de descanso do amigo | `AmigoEmDiaDeDescansoException` |
| `RegraUmaCutucadaPorDia` | O autor ainda não deixou recado para esse amigo no mesmo dia (limite de uma cutucada por dia) | `JaCutucouHojeException` |

O `RecadoBO` guarda uma `List<RegraDeRecado>` e chama `validar` em cada uma, sem saber qual regra é qual.

**Por quê:** sem o Strategy, o `RecadoBO` acumularia uma sequência de `if` que cresceria a cada regra nova. Com ele, cada regra fica numa classe pequena, fácil de testar sozinha, e uma regra nova entra no sistema sem alterar o `RecadoBO`. Foi assim que a regra do dia de descanso foi incluída depois das outras duas.

## Conceitos de orientação a objetos

| Conceito | Onde aparece |
|---|---|
| Encapsulamento | Atributos `private` em todas as classes; coleções devolvidas como somente leitura |
| Construtores | VOs com dois construtores (objeto novo e objeto lido do banco), um chamando o outro com `this(...)` |
| Classe abstrata | `PublicacaoVO` e `CutucaException` |
| Herança | `RecadoVO` e `PostGrupoVO` herdam de `PublicacaoVO`; as exceções do negócio herdam de `CutucaException` |
| Polimorfismo | Uma `List<PublicacaoVO>` com recados e posts, em que cada objeto responde `formatar()` do seu jeito; sobrecarga de `fazerCheckIn` no `CheckInBO` |
| Interfaces | `GenericDAO<T, ID>` e `RegraDeRecado` |
| Coleções | `List` nas consultas dos DAOs; `Set` nos amigos, membros do grupo e dias de descanso; `Map` no ranking do grupo |
| Exceções próprias | Uma exceção para cada regra violada, sem uso de `Exception` genérica |