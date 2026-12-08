# Modelo genérico Spring Boot — preencha as lacunas

Um projeto de estudo para adaptar a diferentes enunciados de Desenvolvimento Web. A base representa um **Recurso** (algo que existe) e um **Registro** (uma operação associada a esse algo). Ela é escrita em Java normal, sem Lombok, sem placeholders inválidos e sem gerador de código. Os comentários `ADAPTE` indicam onde trabalhar. Não é necessário renomear o pacote `com.estudo.modelo` se o enunciado não exigir isso.

## 1. Spring Initializr e pré-requisitos

Se começar do zero em vez de reutilizar os arquivos, configure o Spring Initializr (`https://start.spring.io/`):

| Campo | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.5.0 (versão deste modelo; use a exigida pela disciplina se diferente) |
| Group | com.estudo |
| Artifact / Name | modelo-generico |
| Package name | com.estudo.modelo |
| Packaging | Jar |
| Java | 21 |

Dependências: Spring Web, Spring Data JPA, PostgreSQL Driver, Flyway Migration, Validation, Spring Security. Confira `flyway-database-postgresql` no `pom.xml`. Não misture versões de dependências. Se usar Spring Boot 4, mantenha o POM produzido pelo Initializr daquela versão e confira os módulos Flyway e Web correspondentes.

O ZIP já contém o `pom.xml`, mas não contém Maven Wrapper ou JDK. Use Maven instalado (`mvn -v`) ou gere o wrapper conforme a seção de comandos. Também é preciso um PostgreSQL em execução e credenciais reais. Na primeira execução é preciso acesso às dependências Maven, se elas ainda não estiverem em cache.

## 2. Execute o modelo sem alterar nada primeiro

1. Extraia o ZIP. Abra a pasta que contém `pom.xml` na IDE.
2. No pgAdmin ou no psql, conectado a um banco administrativo (por exemplo `postgres`), crie um banco vazio:

```sql
CREATE DATABASE modelo_generico;
```

3. Abra `src/main/resources/application.properties`:

```properties
spring.application.name=modelo-generico
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/modelo_generico}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
server.port=${PORT:8080}
```

Os valores após `:` são padrões; configure as variáveis de ambiente `DB_URL`, `DB_USER`, `DB_PASSWORD` ou substitua localmente por valores reais. Não publique senhas pessoais. O usuário do banco precisa ter permissão de conexão e criação de tabelas. No Mac de estudo o usuário era `joaomarques`, mas não assuma o mesmo na faculdade.

4. Rode `mvn clean spring-boot:run`. Procure `Successfully validated 2 migrations` e `Started Application` no log. Se já executou outro projeto na porta 8080, pare-o com Ctrl+C ou escolha outra porta.
5. Faça `GET http://localhost:8080/status` sem autenticação. Esperado: `200` e `{"status":"online"}`.
6. Importe `postman_collection.json` no Postman. A coleção contém autenticação Basic, testes de status HTTP e variáveis que guardam os IDs retornados nos POSTs. Execute na ordem. Veja também a seção 9 para testes manuais.

As tabelas não precisam ser criadas pelo pgAdmin: o Flyway executa V1 e V2. Para começar uma adaptação a partir do modelo, use **outro banco vazio**, principalmente se já rodou as migrations originais. Não edite migrations aplicadas em bancos que precisa preservar; crie V3, V4 etc.

## 3. Preencha esta ficha antes de programar

Copie a ficha abaixo para um rascunho e preencha com o enunciado. Não é código; é seu mapa.

```text
Tema: _________________________________
Nome do banco: ________________________
Entidade principal (Recurso): __________
  Nome Java no singular: _______________
  Tabela e rota no plural: _____________
  Campos, tipos e validações: __________
Entidade dependente (Registro): ________
  Nome Java no singular: _______________
  Tabela e rota no plural: _____________
  Campos, tipos e validações: __________
  Nome do relacionamento e FK: _________
Enum e valores: ________________________
Status inicial: ________________________
Filtros: _______________________________
POST: regras / HTTP: ___________________
PUT: regras / HTTP: ____________________
PATCH: ação / transições / HTTP: ________
Rotas públicas e protegidas: ___________
Formato de entrada e saída: ____________
```

Exemplos de substituição (não são previsões de prova):

| Recurso | Registro | Regra específica |
|---|---|---|
| Sala | Reserva | Capacidade + conflito de horários |
| Livro | Emprestimo | Exemplares disponíveis |
| Produto | Movimentacao | Não permitir estoque negativo |
| Medico | Consulta | Conflito de horários |
| Produto | Pedido | Estoque e cancelamento |
| Quarto | Hospedagem | Conflito de períodos |
| Veiculo | Locacao | Disponibilidade |
| Evento | Inscricao | Limite de participantes |
| Vaga | Estacionamento | Ocupação simultânea |
| Equipamento | OrdemServico | Transições de status |
| Curso | Matricula | Limite de vagas |

**Não force todos os temas a terem datas, capacidade ou cancelamento.** Use apenas as regras pedidas. O modelo tem POST/GET para o recurso, POST/GET/PUT/PATCH para o registro, filtros por recurso e status e HTTP Basic. DELETE e conclusão são opcionais (ver seção 8). Não é um CRUD integral das duas entidades, pois segue o desenho do simulado de reservas.

## 4. Os funcionários e a ordem correta

| Ordem | Funcionário / arquivo | O que faz | O que muda |
|---|---|---|---|
| 1 | Maven / pom.xml | Entrega ferramentas e compila | Artifact, versão se exigida |
| 2 | PostgreSQL | Guarda fichas permanentemente | Nome e credenciais do banco |
| 3 | application.properties | Manual com endereço do banco | URL, usuário, senha |
| 4 | Flyway / V1 e V2 | Carpinteiro que cria os armários | Tabelas, campos, FK |
| 5 | Entity / enum | Fichas e carimbos oficiais | Classes, atributos, status |
| 6 | Repository | Arquivista que busca e guarda fichas | Tipos e consultas específicas |
| 7 | DTO | Formulário recebido / comprovante entregue | Campos e validações |
| 8 | Service | Gerente que decide o que é permitido | Regras, mapeamento, transições |
| 9 | Controller | Recepcionista com janelas HTTP | Rotas, parâmetros, métodos |
| 10 | SecurityConfig | Segurança da porta | Credenciais e permissões |
| 11 | Postman | Visitante que testa o atendimento | URLs e JSON |

Fluxo em execução: **Postman → Security → Controller → Service → Repository → Hibernate → PostgreSQL**. A resposta volta pelo caminho inverso, convertida para DTO pelo Service. DTO não é tabela; Repository não é lugar de decidir regras de negócio. O `Application.java` é o ponto de entrada que inicia o Spring e localiza os componentes nos subpacotes.

Estrutura real:

```text
src/main/java/com/estudo/modelo/
├── Application.java
├── config/SecurityConfig.java
├── controller/{RecursoController,RegistroController,StatusController}.java
├── dto/{RecursoRequest,RecursoResponse,RegistroRequest,RegistroResponse,CancelamentoResponse}.java
├── entity/{Recurso,Registro,StatusRegistro}.java
├── repository/{RecursoRepository,RegistroRepository}.java
└── service/{RecursoService,RegistroService}.java
src/main/resources/
├── application.properties
└── db/migration/{V1__criar_recursos,V2__criar_registros}.sql
pom.xml
postman_collection.json
README.md
```

## 5. Como renomear sem se perder

Exemplo: Recurso → Sala; Registro → Reserva.

| No modelo | No tema Reservas |
|---|---|
| `Recurso.java`, `RecursoService`, etc. | `Sala.java`, `SalaService`, etc. |
| `Registro.java`, `RegistroController`, etc. | `Reserva.java`, `ReservaController`, etc. |
| `StatusRegistro` | `StatusReserva` |
| `recursos` / `/recursos` | `salas` / `/salas` |
| `registros` / `/registros` | `reservas` / `/reservas` |
| `recurso` | `sala` |
| `recursoId` | `salaId` |
| `recurso_id` | `sala_id` |
| `findByRecurso_IdAndStatus` | `findBySala_IdAndStatus` |
| `ATIVO`, `CANCELADO`, `CONCLUIDO` | `AGENDADA`, `CANCELADA`, `CONCLUIDA` |

Use Refactor → Rename da IDE para classes, arquivos, atributos e métodos, e revise os textos de SQL, JPQL, JSON e rotas separadamente. Não faça substituição cega de `ATIVO` ou `ativo`, pois podem designar coisas diferentes (status de uma operação e flag de um recurso). Confira se `@Table`, `@JoinColumn`, migrations e consultas coincidem. Atualize também os parâmetros de filtro e a coleção Postman. Compile em cada etapa para não acumular erros.

## 6. Como adicionar qualquer campo — as 6 lacunas

Exemplo: o enunciado pede capacidade na entidade principal. Esta é a receita universal para adicionar atributos. Os trechos abaixo são **alterações** no código, não arquivos independentes.

**1 — SQL (Flyway).** No V1, se ainda não aplicado ao novo banco, inclua antes do fechamento do CREATE TABLE:

```sql
capacidade INTEGER NOT NULL
```

Lembre-se da vírgula entre colunas. Em banco existente, use nova migration e trate os registros antigos antes de tornar o campo obrigatório.

**2 — Entity.** Em Recurso.java:

```java
@Column(nullable = false)
private Integer capacidade;
public Integer getCapacidade() { return capacidade; }
public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }
```

**3 — Request.** Adicione ao record `RecursoRequest`:

```java
@NotNull @Positive Integer capacidade
```

**4 — Response.** Adicione ao final do record `RecursoResponse`:

```java
Integer capacidade
```

**5 — Service.** Em `RecursoService.cadastrar()`, antes de salvar:

```java
recurso.setCapacidade(request.capacidade());
```

Em `RecursoService.converter()` e `RegistroService.converter()`, acrescente `recurso.getCapacidade()` no final de cada `new RecursoResponse(...)`.

**6 — JSON.** Adicione `"capacidade": 80` ao corpo do POST de recurso (com vírgula). Atualize o Postman. O Controller e o Repository geralmente não precisam mudar quando só se adiciona um atributo, salvo filtros ou regras novas.

| Tipo Java | PostgreSQL | Validação comum no Request |
|---|---|---|
| String | VARCHAR(255) | @NotBlank @Size(max = 255) |
| Integer | INTEGER | @NotNull @Positive ou @PositiveOrZero |
| Long | BIGINT | @NotNull @Positive (ID informado) |
| Boolean | BOOLEAN | @NotNull |
| LocalDate | DATE | @NotNull |
| LocalDateTime | TIMESTAMP | @NotNull |
| BigDecimal | NUMERIC(12,2) | @NotNull @Positive @Digits(integer=10, fraction=2) |
| Enum | VARCHAR(30) | @Enumerated(EnumType.STRING) na Entity; @NotNull no DTO se o usuário enviar |

Para `BigDecimal`, importe `java.math.BigDecimal`; para datas, `java.time.LocalDate` ou `java.time.LocalDateTime`. Se usar NUMERIC com precisão/escala definida, mapeie `@Column(precision=12, scale=2)` na entidade. Para e-mail use `@NotBlank @Email`. Se o campo for opcional, não use restrição NOT NULL sem motivo.

## 7. O código que se repete (e que você deve entender)

O modelo reduz o tamanho do Service: `encontrar()` busca ou retorna 404, `validar()` checa as regras comuns, `preencher()` copia atributos, `converter()` produz o DTO. Os métodos públicos organizam as etapas.

```java
// POST: criar objeto novo, validar, salvar.
Recurso recurso = encontrarRecurso(request.recursoId());
validar(request, recurso, null);
Registro registro = new Registro();
preencher(registro, request, recurso);
registro.setStatus(StatusRegistro.ATIVO);
return converter(repository.save(registro));

// PUT: buscar objeto existente, validar, preencher, salvar.
Registro registro = encontrar(id);
Recurso recurso = encontrarRecurso(request.recursoId());
validar(request, recurso, id);
preencher(registro, request, recurso);
return converter(repository.save(registro));
```

Acima são dois fragmentos de métodos diferentes, não cole ambos no mesmo método. O PUT preserva ID e status, pois não os altera. O POST define status inicial. O ID da entidade principal recebido no request vira um objeto `Recurso` depois do `findById`. O Hibernate utiliza `recurso_id` no banco.

```java
// Arquivista: métodos prontos e consultas derivadas
public interface RegistroRepository extends JpaRepository<Registro, Long> {
    List<Registro> findByRecurso_Id(Long recursoId);
    List<Registro> findByStatus(StatusRegistro status);
    List<Registro> findByRecurso_IdAndStatus(Long recursoId, StatusRegistro status);
}
```

O `_` explicita a navegação `recurso.id`. No Service, use `if` para escolher filtros, depois `.stream().map(this::converter).toList()`. `@RequestParam(required = false)` recebe filtros opcionais. `@PathVariable` recebe ID na rota; `@RequestBody` recebe JSON; `@Valid` dispara as validações declaradas no DTO.

## 8. Receitas opcionais de regras de negócio — escolha conforme o enunciado

**Estas receitas não estão ativadas no modelo-base.** São adaptações alternativas, não cole todas de uma vez. Sempre faça os seis passos da seção 6 para campos novos e ajuste nomes. O modelo base permite atualizar registros de qualquer status, preservando o status, e somente cancela registros ATIVO. Mude se o enunciado exigir.

### A. Capacidade individual (salas, quartos)

Adicione `capacidade` (Integer positivo) ao Recurso e `quantidade` (Integer positivo) ao Registro. Em RegistroService.validar():

```java
if (request.quantidade() > recurso.getCapacidade()) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacidade excedida");
}
```

Isso limita uma operação individual, não soma outras operações existentes.

### B. Conflito de datas/horários (reservas, consultas, locações)

Adicione `inicio` e `fim` (LocalDateTime) ao Registro, aos DTOs e ao SQL. Gere getters/setters, copie os campos em `preencher()` e no Response. Adicione os imports `java.time.LocalDateTime`, `org.springframework.data.jpa.repository.Query`, `org.springframework.data.repository.query.Param` no Repository, conforme o uso. Dentro de RegistroRepository:

```java
@Query("""
    SELECT COUNT(r) FROM Registro r
    WHERE r.recurso.id = :recursoId AND r.status = :status
      AND r.inicio < :fim AND r.fim > :inicio
      AND (:ignorarId IS NULL OR r.id <> :ignorarId)
    """)
long contarConflitos(@Param("recursoId") Long recursoId,
                     @Param("status") StatusRegistro status,
                     @Param("inicio") LocalDateTime inicio,
                     @Param("fim") LocalDateTime fim,
                     @Param("ignorarId") Long ignorarId);
```

O Hibernate pode inferir tipos pelo uso dos parâmetros na comparação; se seu banco/driver não aceitar o parâmetro nulo, use duas consultas (POST sem exclusão e PUT com `r.id <> :ignorarId`) como no projeto Reservas. Alternativamente, use `0L` como ID inexistente se todos os IDs forem positivos e retire o teste IS NULL. Em `validar()`:

```java
if (!request.inicio().isBefore(request.fim())) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido");
}
if (repository.contarConflitos(recurso.getId(), StatusRegistro.ATIVO,
        request.inicio(), request.fim(), ignorarId) > 0) {
    throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflito de períodos");
}
```

A condição de sobreposição é início existente < fim novo E fim existente > início novo. 14h–16h e 15h–17h conflitam; 14h–16h e 16h–18h não. No PUT, a consulta ignora o próprio ID. Para reservas canceladas/concluídas que não devem bloquear nem ser impedidas por conflitos, execute a segunda condição apenas se o registro que está sendo criado/atualizado ficar ATIVO (passe o status resultante ao método validar). Se o enunciado exigir checar todos os PUTs, mantenha como está.

### C. Limite de vagas total (eventos, matrículas, empréstimos)

Se cada registro ativo ocupa uma vaga/exemplar, acrescente `capacidade` ao Recurso. No Repository:

```java
long countByRecurso_IdAndStatus(Long recursoId, StatusRegistro status);
long countByRecurso_IdAndStatusAndIdNot(Long recursoId, StatusRegistro status, Long id);
```

No `validar()` para operações ativas:

```java
long ocupados = ignorarId == null
    ? repository.countByRecurso_IdAndStatus(recurso.getId(), StatusRegistro.ATIVO)
    : repository.countByRecurso_IdAndStatusAndIdNot(recurso.getId(), StatusRegistro.ATIVO, ignorarId);
if (ocupados >= recurso.getCapacidade()) {
    throw new ResponseStatusException(HttpStatus.CONFLICT, "Sem vagas disponíveis");
}
```

Para inscrições que ocupam várias vagas, adicione `quantidade` ao Registro e use a soma dos registros ativos em vez de contagem. Exemplo de consulta (importe Query/Param):

```java
@Query("""
    SELECT COALESCE(SUM(r.quantidade), 0) FROM Registro r
    WHERE r.recurso.id = :recursoId AND r.status = :status
      AND r.id <> :ignorarId
    """)
long somarOcupados(@Param("recursoId") Long recursoId,
                   @Param("status") StatusRegistro status,
                   @Param("ignorarId") Long ignorarId);
```

Compare `somarOcupados(recurso.getId(), StatusRegistro.ATIVO, ignorarId == null ? 0L : ignorarId) + request.quantidade()` com a capacidade. O ID zero pressupõe IDs positivos, como os gerados neste modelo. Ao cancelar/devolver, o status deixa de ser ativo e a ocupação diminui automaticamente. Não diminua uma segunda vez uma contagem calculada a partir dos registros.

### D. Estoque (entradas e saídas)

O estoque é diferente do limite de vagas: o saldo é alterado por operações. Adicione `saldo` (Integer não negativo) ao Recurso e `quantidade` (Integer positivo) ao Registro. Adicione enum `TipoMovimentacao { ENTRADA, SAIDA }`, campo `tipo` na entidade (EnumType.STRING), coluna e DTOs. No cadastro, depois de validar e antes de salvar a movimentação:

```java
int delta = request.tipo() == TipoMovimentacao.ENTRADA
    ? request.quantidade() : -request.quantidade();
int novoSaldo = recurso.getSaldo() + delta;
if (novoSaldo < 0) {
    throw new ResponseStatusException(HttpStatus.CONFLICT, "Saldo insuficiente");
}
recurso.setSaldo(novoSaldo);
recursoRepository.save(recurso);
```

O `@Transactional` no Service agrupa as alterações. Se a operação falhar com exceção, a transação deve ser revertida. Para atualizar uma movimentação, primeiro desfaça o efeito anterior (mesmo se mudou de produto), depois aplique o novo e valide os saldos finais dos produtos afetados. Para cancelar, desfaça o efeito uma única vez; impeça saldo negativo. Se o enunciado não pedir PUT/cancelamento de movimentações, remova esses endpoints em vez de implementar uma regra incorreta. O trecho acima resolve só o cadastro; os demais exigem lógica adicional.

### E. Alterar status (concluir, devolver, finalizar)

Se o enunciado pedir conclusão, crie um método no Service baseado no `cancelar()`: busque por ID, confira o estado atual, altere para `CONCLUIDO`, salve e devolva o DTO. Adapte a rota no Controller, por exemplo `@PatchMapping("/{id}/conclusao")`. Não permita transições que o enunciado proibir. Exemplo de restrição de PUT (se exigido):

```java
if (registro.getStatus() != StatusRegistro.ATIVO) {
    throw new ResponseStatusException(HttpStatus.CONFLICT, "Status não permite alteração");
}
```

### F. DELETE (só se pedido)

No Service, busque com `encontrar(id)` para retornar 404 quando ausente e chame `repository.delete(registro)`. No Controller, use `@DeleteMapping("/{id}")` e `@ResponseStatus(HttpStatus.NO_CONTENT)` com retorno `void`. Se for excluir a entidade principal, verifique as dependências primeiro (a FK impede excluir recursos referenciados). Cancelar é mudar status, não excluir.

**Limite técnico:** consultas de contagem, sobreposição e alterações de saldo simples são adequadas ao exercício sequencial. `@Transactional` sozinho não garante que duas requisições simultâneas respeitem capacidade/estoque. Produção exigiria estratégia de bloqueio/constraints/isolamento adequada, além de segurança de produção.

## 9. Testes manuais do modelo-base (Postman)

URL base `http://localhost:8080`. Basic Auth: `avaliador` / `senai123`, exceto `/status`. Body → raw → JSON quando indicado; GET e PATCH sem body. Os IDs a seguir assumem banco vazio. Use os IDs reais devolvidos se forem diferentes.

### POST /recursos — 201

```json
{"nome":"Recurso A","ativo":true}
```

Resposta:

```json
{"id":1,"nome":"Recurso A","ativo":true}
```

### POST /registros — 201

```json
{"responsavel":"Maria","descricao":"Exemplo de operação","recursoId":1}
```

Resposta:

```json
{"id":1,"responsavel":"Maria","descricao":"Exemplo de operação","status":"ATIVO","recurso":{"id":1,"nome":"Recurso A","ativo":true}}
```

### PUT /registros/1 — 200

```json
{"responsavel":"Maria","descricao":"Operação atualizada","recursoId":1}
```

ID e status continuam iguais. A descrição muda.

### PATCH /registros/1/cancelamento — 200

Sem JSON na entrada. Resposta:

```json
{"id":1,"responsavel":"Maria","status":"CANCELADO"}
```

Repetir PATCH: 409. O registro permanece no banco.

### Consultas e outros testes

| Método e rota / teste | Esperado |
|---|---|
| GET /status sem auth | 200 |
| GET /recursos sem auth | 401 |
| GET /recursos | 200, lista |
| GET /recursos/1 | 200, objeto |
| GET /registros | 200, lista |
| GET /registros/1 | 200, objeto |
| GET /registros?recursoId=1 | 200, lista filtrada |
| GET /registros?status=CANCELADO | 200, lista filtrada |
| GET /registros?recursoId=1&status=ATIVO | 200, lista filtrada (pode ser []) |
| POST /recursos com nome vazio | 400 |
| POST /registros com recursoId inexistente | 404 |
| POST /registros com recurso inativo | 400 |
| GET /registros/999999999 (se inexistente) | 404 |
| PATCH cancelamento repetido | 409 |

Se adicionar regra de horários, teste sobreposição e horários adjacentes. Se adicionar regra de quantidade, teste valor acima do limite. Se adicionar estoque, teste saldo negativo e reversões. Não considere o modelo adaptado pronto apenas porque o Maven iniciou.

## 10. Checklist de adaptação e prova

- [ ] Li todo o enunciado e preenchi a ficha.
- [ ] Configurei dependências e banco (credenciais de PostgreSQL não são credenciais da API).
- [ ] V1 cria a tabela principal; V2 cria a dependente e FK.
- [ ] Entities têm ID, getters/setters, tipos e relacionamento corretos.
- [ ] Enum tem valores pedidos e armazenamento STRING.
- [ ] Repositories referenciam atributos Java, não nomes SQL nas consultas JPQL.
- [ ] DTOs têm exatamente os campos exigidos; não recebo ID ou status inicial indevidamente.
- [ ] Service preenche e converte todos os campos; regras e erros estão corretos.
- [ ] Controllers expõem somente rotas pedidas; POST 201 e demais conforme enunciado.
- [ ] Segurança: rota pública e rotas protegidas; senha codificada com BCrypt.
- [ ] Testei GET/POST/PUT/PATCH, filtros e erros pertinentes no Postman.

Sugestão para estudo: faça primeiro uma adaptação simples e depois tente outra sem olhar a solução. Para a prova, respeite as regras de consulta do professor: material produzido com IA só pode ser usado se autorizado. O projeto genérico foi criado para treinamento, não para contornar essas regras.

## 11. Comandos e diagnóstico (Windows, Mac e Linux)

Rode comandos Maven **na pasta do pom.xml**.

| Ação | Windows PowerShell | macOS/Linux |
|---|---|---|
| Ver Java | `java -version` | `java -version` |
| Ver Maven | `mvn -v` | `mvn -v` |
| Ver pasta | `Get-Location` | `pwd` |
| Listar arquivos | `Get-ChildItem` | `ls` |
| Compilar | `mvn clean compile` | `mvn clean compile` |
| Executar | `mvn clean spring-boot:run` | `mvn clean spring-boot:run` |
| Empacotar | `mvn clean package` | `mvn clean package` |
| Gerar Wrapper (Maven instalado) | `mvn wrapper:wrapper` | `mvn wrapper:wrapper` |
| Rodar Wrapper após gerado | `.\mvnw.cmd clean spring-boot:run` | `./mvnw clean spring-boot:run` |
| Parar servidor | Ctrl+C | Ctrl+C |

Se o wrapper no Mac não tiver permissão: `chmod +x mvnw`. Se `mvn` não for reconhecido, use wrapper de projeto criado pelo Initializr (com os respectivos arquivos `.mvn/wrapper`) ou instale/configure Maven conforme permissões da máquina. O wrapper também precisa obter a distribuição Maven se não estiver em cache.

Variáveis temporárias de ambiente (substitua os valores pelos reais):

```powershell
# Windows PowerShell
$env:DB_USER = 'postgres'
$env:DB_PASSWORD = 'SUA_SENHA'
$env:DB_URL = 'jdbc:postgresql://localhost:5432/modelo_generico'
mvn clean spring-boot:run
```

```bash
# macOS/Linux
export DB_USER=joaomarques
export DB_PASSWORD=''
export DB_URL=jdbc:postgresql://localhost:5432/modelo_generico
mvn clean spring-boot:run
```

PostgreSQL no terminal (se `psql` estiver no PATH):

```bash
psql -h localhost -p 5432 -U postgres -d postgres
```

No Mac, troque `postgres` em `-U` pelo usuário real. No Windows, pode abrir SQL Shell (psql) pelo menu Iniciar ou usar pgAdmin. Dentro do psql:

```text
\l                           listar bancos
\du                          listar usuários/roles
\c modelo_generico           conectar ao banco
\dt                          listar tabelas
\d registros                 estrutura da tabela
\q                           sair
```

```sql
SELECT current_user, current_database();
SELECT * FROM recursos;
SELECT * FROM registros;
SELECT * FROM flyway_schema_history;
```

Teste HTTP pelo terminal:

```powershell
# Windows: curl.exe evita o alias do PowerShell antigo
curl.exe -i http://localhost:8080/status
curl.exe -i http://localhost:8080/recursos
curl.exe -i -u avaliador:senai123 http://localhost:8080/recursos
```

```bash
# Mac/Linux
curl -i http://localhost:8080/status
curl -i http://localhost:8080/recursos
curl -i -u avaliador:senai123 http://localhost:8080/recursos
```

| Erro | O que verificar |
|---|---|
| `role ... does not exist` | Usuário do PostgreSQL incorreto |
| `password authentication failed` | Senha/usuário do banco |
| `Connection refused` | Serviço PostgreSQL parado, host ou porta errados |
| `database ... does not exist` | Criar banco ou acertar URL |
| `No migrations found` | Caminho db/migration e V1__ com dois underscores |
| `checksum mismatch` | Migration aplicada editada; restaure original ou use nova migration |
| `Schema-validation: missing ...` | SQL e Entity incompatíveis |
| `cannot find symbol` | Import, getter/setter ou nome de atributo/método faltando |
| `No property ... found` | Nome do método derivado não corresponde à Entity |
| `Port 8080 was already in use` | Pare outra aplicação ou altere porta |
| HTTP 401 | Basic Auth e credenciais da API; não as do banco |
| HTTP 400 | JSON, campos, enum ou regras de negócio |
| HTTP 409 | Regra de conflito ou transição inválida |

**Estado da entrega:** código, POM, migrations e coleção Postman preparados para estudo. A execução com dependências reais do Spring e PostgreSQL não foi confirmada neste ambiente; execute os passos da seção 2 para validar localmente. As receitas opcionais requerem adaptação e testes próprios.
