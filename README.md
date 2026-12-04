# BFF Agendador de Tarefas

BFF (Backend for Frontend) responsável por centralizar o acesso da aplicação de agenda de tarefas aos serviços de usuários, tarefas e notificações.

O projeto foi desenvolvido com Spring Boot e atua como uma camada de integração entre o frontend e os microsserviços do sistema.

## Arquitetura

```text
Frontend
   │
   ▼
BFF Agendador de Tarefas
   ├── Serviço de usuários
   ├── Serviço de tarefas
   └── Serviço de notificações
```

O BFF utiliza OpenFeign para comunicação HTTP com os serviços externos e possui um job agendado para localizar tarefas próximas do horário do evento, solicitar o envio do e-mail e atualizar o status da notificação.

## Tecnologias

- Java 17+
- Spring Boot
- Spring Cloud OpenFeign
- Spring Scheduling
- Maven
- Docker
- JWT Bearer Token
- Resend, por meio do serviço de notificações

## Principais responsabilidades

- Encaminhar login e cadastro de usuários.
- Consultar e atualizar dados do usuário.
- Criar, consultar, atualizar, excluir e alterar o status de tarefas.
- Validar e traduzir erros dos serviços integrados.
- Executar notificações programadas.
- Centralizar CORS e autenticação para o frontend.

## Endpoints públicos

### Usuários

| Método | Rota | Descrição |
|---|---|---|
| POST | `/usuario/login` | Realiza login e retorna o token |
| POST | `/usuario` | Cadastra um usuário |
| GET | `/usuario?email=...` | Consulta os dados do usuário autenticado |
| PUT | `/usuario` | Atualiza nome e e-mail do usuário autenticado |
| POST | `/usuario/endereco` | Cadastra um endereço |
| PUT | `/usuario/endereco?id=...` | Atualiza um endereço |
| POST | `/usuario/telefone` | Cadastra um telefone |
| PUT | `/usuario/telefone?id=...` | Atualiza um telefone |

### Tarefas

| Método | Rota | Descrição |
|---|---|---|
| GET | `/tarefas` | Lista as tarefas do usuário autenticado |
| GET | `/tarefas/eventos` | Consulta tarefas por período |
| POST | `/tarefas` | Cria uma tarefa |
| PUT | `/tarefas?id=...` | Atualiza uma tarefa |
| PATCH | `/tarefas?id=...&status=...` | Atualiza o status da tarefa |
| DELETE | `/tarefas?id=...` | Exclui uma tarefa |

## Autenticação

As rotas protegidas recebem o token no header:

```http
Authorization: Bearer <token>
```

O BFF encaminha esse token aos serviços que exigem autenticação.

## Formato de data

As tarefas utilizam o formato:

```text
dd-MM-yyyy HH:mm:ss
```

Os status disponíveis são:

```text
PENDENTE
NOTIFICADO
CANCELADO
```

## Configuração local

Requisitos:

- Java 17 ou superior
- Maven Wrapper
- Serviços de usuário, tarefas e notificações disponíveis

Execute:

```bash
./mvnw spring-boot:run
```

Por padrão, o BFF utiliza a configuração de desenvolvimento em `application-dev.properties` e inicia na porta `8083`.

Para executar com configurações de produção, forneça as variáveis correspondentes ao perfil de produção:

```text
USUARIO_URL
TAREFAS_URL
NOTIFICACAO_URL
CRON_INTERVAL
EMAIL_USER
PASSWORD_USER
PORT
```

Não versionar credenciais, tokens ou chaves de serviços.

## Deploy

O BFF pode ser publicado como um serviço web no Render utilizando o `Dockerfile` do projeto.

O frontend publicado na Vercel acessa o BFF através de um proxy de mesma origem:

```text
Frontend → /api → BFF → Microsserviços
```

Essa estratégia evita que o navegador precise acessar diretamente o BFF e reduz problemas de CORS no frontend.

## Notificações por e-mail

O job agendado consulta tarefas próximas do horário do evento e envia os dados ao serviço de notificações. Esse serviço utiliza o Resend para entrega dos e-mails.

No ambiente de demonstração, o Resend pode permitir o envio apenas para destinatários ou domínios autorizados. Essa limitação pertence à configuração da conta do Resend, não ao fluxo de integração do BFF.

## Tratamento de erros

O BFF converte erros dos serviços integrados em respostas HTTP padronizadas, incluindo mensagens para:

- dados inválidos;
- conflitos;
- usuário não autorizado;
- recurso não encontrado;
- falhas internas.

## Objetivo do projeto

Este projeto demonstra a construção de uma arquitetura distribuída em Java, com separação entre frontend, BFF e microsserviços, autenticação, integração HTTP, processamento agendado, notificações e deploy em nuvem.
