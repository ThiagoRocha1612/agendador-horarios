```markdown
# Agendador de Horários API

API REST desenvolvida em **Java** com **Spring Boot** para gerenciamento de agendamentos de serviços, contemplando cadastro com verificação de conflito de horários, consulta diária, atualização e exclusão de registros.

---

## Tecnologias Utilizadas

- **Java 21** (compatível com JDK 21+)
- **Spring Boot**
- **Spring Web** (construção de endpoints REST)
- **Spring Data JPA** (persistência e consultas derivadas)
- **Hibernate** (ORM e dialeto H2)
- **H2 Database** (banco de dados relacional em memória para desenvolvimento e testes)
- **Lombok** (redução de boilerplate com `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@RequiredArgsConstructor`)
- **Maven** (gerenciamento de dependências e build)

---

## Arquitetura e Estrutura de Pacotes

O projeto segue uma organização em camadas dentro do pacote base `com.rocha.agendador_horarios`:

```text
agendador-horarios/
├── src/
│   ├── main/
│   │   ├── java/com/rocha/agendador_horarios/
│   │   │   ├── controller/
│   │   │   │   └── AgendamentoController.java      # Camada de exposição dos endpoints REST
│   │   │   ├── services/
│   │   │   │   └── AgendamentoServices.java        # Regras de negócio e validação de horários
│   │   │   └── infrastructure/
│   │   │       ├── entity/
│   │   │       │   └── AgendamentoEntity.java      # Entidade JPA mapeada para a tabela "agendamento"
│   │   │       └── repository/
│   │   │           └── AgendamentoRepository.java  # Interface JpaRepository e derived queries
│   │   └── resources/
│   │       └── application.properties              # Configurações da aplicação, JPA e banco H2
└── pom.xml

```

---

## Modelo de Dados (`AgendamentoEntity`)

Mapeada para a tabela **`agendamento`** no banco de dados:

| Atributo | Tipo Java | Restrições / Detalhes | Descrição |
| --- | --- | --- | --- |
| `id` | `Long` | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Identificador único gerado automaticamente pelo banco |
| `servico` | `String` | Coluna padrão | Nome do serviço solicitado |
| `dataHoraAgendamento` | `LocalDateTime` | Coluna padrão | Data e hora agendadas para o atendimento |
| `cliente` | `String` | Coluna padrão | Nome do cliente |
| `dataInsercao` | `LocalTime` | Inicializado com `LocalTime.now()` | Horário em que o registro foi instanciado/inserido |
| `nomeDaProfissional` | `String` | Coluna padrão | Nome da profissional responsável pelo serviço |
| `telefoneDoCliente` | `String` | Coluna padrão | Telefone para contato com o cliente |

---

## Camada de Persistência (`AgendamentoRepository`)

Estende `JpaRepository<AgendamentoEntity, Long>` e define consultas derivadas pelo nome dos métodos:

* `findByServicoAndDataHoraAgendamentoBetween(String servico, LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim)`
  Verifica se existe agendamento para o mesmo serviço dentro de um intervalo de data/hora.
* `deleteByDataHoraAgendamentoAndCliente(LocalDateTime dataHoraAgendamento, String cliente)`
  Exclui o registro correspondente ao horário e cliente informados (anotado com `@Transactional`).
* `findByDataHoraAgendamentoBetween(LocalDateTime dataHoraInicial, LocalDateTime dataHoraFinal)`
  Busca agendamento dentro de uma faixa de horários (utilizado na consulta diária).
* `findByDataHoraAgendamentoAndCliente(LocalDateTime dataHoraAgendamento, String cliente)`
  Localiza um agendamento específico pelo horário e nome do cliente (utilizado antes de atualizar).

---

## Regras de Negócio (`AgendamentoServices`)

1. **Validação de Conflito ao Salvar (`salvarAgendamento`):**
* Calcula uma janela de **1 hora** a partir de `dataHoraAgendamento` (`horaAgendamento` até `horaAgendamento.plusHours(1)`).
* Consulta o repositório pelo mesmo `servico` dentro desse intervalo.
* Se já houver agendamento (`Objects.nonNull(agendados)`), lança uma `RuntimeException("Já existe um agendamento para este serviço neste horário.")`.
* Caso contrário, persiste o registro via `agendamentoRepository.save(agendamentoEntity)`.


2. **Exclusão de Agendamento (`deletarAgendamento`):**
* Remove o agendamento correspondente à combinação de `dataHoraAgendamento` e `cliente`.


3. **Busca de Agendamento do Dia (`buscarAgendamentoDoDia`):**
* Recebe um `LocalDate` e define os limites do dia: de `data.atStartOfDay()` (`00:00:00`) até `23:59:59`.
* Retorna o agendamento encontrado nesse intervalo.


4. **Alteração de Agendamento (`alterarAgendamento`):**
* Busca o agendamento existente pelo par `dataHoraAgendamento` e `cliente`.
* Caso não encontre (`Objects.isNull(agenda)`), lança `RuntimeException("Agendamento não encontrado para o cliente e horário especificados.")`.
* Atribui o `id` do registro encontrado ao objeto atualizado (`agendamentoEntity.setId(agenda.getId())`) e salva as alterações.



---

## Endpoints da API (`AgendamentoController`)

### 1. Criar Agendamento

* **Método:** `POST`
* **Corpo da Requisição (`@RequestBody`):**
```json
{
  "servico": "Corte de Cabelo",
  "dataHoraAgendamento": "2026-12-10T14:00:00",
  "cliente": "Maria Silva",
  "nomeDaProfissional": "Ana",
  "telefoneDoCliente": "(91) 99999-0000"
}

```


* **Retorno:** `202 Accepted` com o `AgendamentoEntity` salvo.

---

### 2. Buscar Agendamento do Dia

* **Método:** `GET`
* **Parâmetro de Query (`@RequestParam`):**
* `dataHoraAgendamento` — formato ISO-8601 `LocalDateTime` (ex.: `2026-12-10T00:00:00`)


* **Exemplo de chamada:**
```http
GET /?dataHoraAgendamento=2026-12-10T00:00:00

```


* **Retorno:** `200 OK` com o `AgendamentoEntity` do dia.

---

### 3. Atualizar Agendamento

* **Método:** `PUT`
* **Parâmetros de Query (`@RequestParam`):**
* `cliente` (`String`)
* `dataHoraAgendamento` (`LocalDateTime`)


* **Corpo da Requisição (`@RequestBody`):**
```json
{
  "servico": "Escova e Hidratação",
  "dataHoraAgendamento": "2026-12-10T15:00:00",
  "cliente": "Maria Silva",
  "nomeDaProfissional": "Ana",
  "telefoneDoCliente": "(91) 99999-0000"
}

```


* **Retorno:** `202 Accepted` com o `AgendamentoEntity` atualizado.

---

### 4. Excluir Agendamento

* **Método:** `DELETE`
* **Parâmetros de Query (`@RequestParam`):**
* `cliente` (`String`)
* `dataHoraAgendamento` (`LocalDateTime`)


* **Exemplo de chamada:**
```http
DELETE /?cliente=Maria%20Silva&dataHoraAgendamento=2026-12-10T14:00:00

```


* **Retorno:** `204 No Content`.

---

## Configuração do Banco de Dados (`application.properties`)

A aplicação utiliza o **H2 Database** em memória com atualização automática de schema via Hibernate:

```properties
spring.application.name=agendador-horarios

spring.datasource.url=jdbc:h2:mem:agendamento-bd
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=org.h2.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

```

> **Nota:** Por ser um banco em memória (`jdbc:h2:mem:...`), os dados são mantidos apenas enquanto a aplicação estiver em execução.

---

## Como Executar o Projeto

### Pré-requisitos

* **JDK 21** instalado e configurado no projeto/IDE (certifique-se de que o target do Maven e o SDK da IDE estejam alinhados na versão 21).
* **Maven** instalado ou uso do Maven Wrapper (`./mvnw` / `mvnw.cmd`).

### Passo a passo

1. **Clone o repositório:**
```bash
git clone [https://github.com/seu-usuario/agendador-horarios.git](https://github.com/seu-usuario/agendador-horarios.git)
cd agendador-horarios

```


2. **Compile e execute a aplicação:**
```bash
./mvnw spring-boot:run

```


*(No Windows PowerShell/CMD, utilize `.\mvnw.cmd spring-boot:run`.)*
3. **Acesse o console web do H2:**
* **Endereço:** `http://localhost:8080/h2-console`
* **Driver Class:** `org.h2.Driver`
* **JDBC URL:** `jdbc:h2:mem:agendamento-bd`
* **User Name:** `root`
* **Password:** `root`



---

## Roadmap de possíveis Melhorias Planejadas

* [ ] Adicionar rota base `@RequestMapping("/agendamentos")` no `AgendamentoController`
* [ ] Garantir que o endpoint `@PutMapping` receba o objeto atualizado via `@RequestBody` sem excluir o registro antes de chamar `alterarAgendamento`
* [ ] Alterar o retorno da busca diária (`findByDataHoraAgendamentoBetween`) para `List<AgendamentoEntity>` para suportar múltiplos agendamentos no mesmo dia
* [ ] Preservar `dataInsercao` original durante a atualização de um agendamento existente e utilizar `@PrePersist` ou `@CreationTimestamp` na entidade
* [ ] Introduzir camada de DTOs (`Request` e `Response`) para desacoplar a API da entidade JPA
* [ ] Implementar tratamento global de exceções com `@RestControllerAdvice` para retornar status HTTP semânticos (`404 Not Found`, `409 Conflict`, `400 Bad Request`)
* [ ] Adicionar testes unitários (JUnit 5 + Mockito) e testes de integração

---

## Autor

Desenvolvido por **Thiago Marlon do Nascimento Rocha**

