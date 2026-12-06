# AutoBots — Automanager (ATVV: microsserviços)

API REST do **Automanager**, sistema de gestão da AutoBots para lojas de
manutenção veicular e venda de autopeças, e os **microsserviços** que entregam as
informações das lojas aos sistemas dos grupos parceiros.

**Atividade ATVV** — Prof. Dr. Eng. Gerson Penha

Continuação da ATVIV. Nesta etapa cada informação pedida pelos diretores da Toyota e
da Volkswagen virou uma API RESTful própria: cinco microsserviços Spring Boot, cada um
com seu projeto, sua porta e seu container. Eles consultam o automanager por HTTP a cada
requisição, repassando o token, e são protegidos por autenticação e autorização com JWT:
o token do `POST /login` agora leva os perfis do usuário, e cada microsserviço confere a
assinatura, a validade e o perfil antes de responder.

| Funcionalidade pedida | Onde está |
|---|---|
| Lista de clientes por empresa, com informações completas | microsserviço [`clientes`](#clientes) |
| Lista de funcionários por empresa, com informações completas | microsserviço [`funcionarios`](#funcionários) |
| Serviços e mercadorias disponíveis para venda, com data de cadastro | microsserviço [`mercadorias-servicos`](#mercadorias-e-serviços-disponíveis) |
| Serviços e peças vendidos por empresa em um período | microsserviço [`vendas`](#vendas-no-período) |
| Veículos atendidos por empresa | microsserviço [`veiculos`](#veículos-atendidos) |
| Cada API é um micro-serviço único | um projeto Spring Boot por API em `microservicos/`, um container cada |
| APIs protegidas por autenticação e autorização com JWT | [Autenticação e autorização (JWT)](#autenticação-e-autorização-jwt) |

```mermaid
flowchart LR
    parceiro["Sistema parceiro"] -->|"POST /login"| automanager["automanager :18080"]
    parceiro -->|"GET + Bearer token"| ms["clientes :18081<br/>funcionarios :18082<br/>mercadorias-servicos :18083<br/>vendas :18084<br/>veiculos :18085"]
    ms -->|"GET + mesmo token"| automanager
    automanager --> banco[("PostgreSQL :5433")]
```

---

## Tecnologias

| | Versão |
|---|---|
| Java | 17 |
| Spring Boot | 2.6.3 |
| Spring Data JPA / Hibernate | 5.6 |
| Spring HATEOAS | 1.4.1 |
| Spring Security | 5.6 |
| Spring Web (`RestTemplate`, chamadas entre os serviços) | 5.3 |
| JJWT (JSON Web Token) | 0.11.5 |
| PostgreSQL | 16 |
| Docker Compose | — |

## O que precisa estar instalado na máquina

**Apenas o Docker Desktop** (ou Docker + Docker Compose no Linux).

Java, Maven e IDE **não** são necessários para executar. A compilação e a
execução acontecem dentro dos containers: o `Dockerfile` de cada projeto (o do
automanager, na raiz, e o de cada microsserviço, na pasta dele) baixa o Maven, compila
o projeto e gera a imagem final contendo apenas o JRE e o `.jar`.

As portas `18080` (automanager), `18081` a `18085` (microsserviços) e `5433`
(PostgreSQL) precisam estar livres.

---

## Como executar

```bash
git clone https://github.com/pedrodevroot/ATVV.git
cd ATVV
docker compose up -d --build
```

Nada para configurar: usuário, senha e nome do banco, o segredo do JWT (o mesmo para
o automanager e os microsserviços) e o endereço do automanager usado pelos
microsserviços já estão no `docker-compose.yml`.

| | Endereço |
|---|---|
| API do automanager (login e cadastros) | http://localhost:18080 |
| Microsserviço de clientes | http://localhost:18081 |
| Microsserviço de funcionários | http://localhost:18082 |
| Microsserviço de mercadorias e serviços | http://localhost:18083 |
| Microsserviço de vendas | http://localhost:18084 |
| Microsserviço de veículos | http://localhost:18085 |
| PostgreSQL | localhost:5433 — base/usuário/senha: `autobots` |

O comando sobe sete containers: o PostgreSQL, o automanager e os cinco
microsserviços. Na primeira subida, os [dados de demonstração](#dados-de-demonstração)
são cadastrados automaticamente.

> **A ATVIV está rodando nesta máquina?** O banco desta atividade é separado, mas as
> duas usam as portas `18080` e `5433`. Antes do `up`, pare a ATVIV com
> `docker compose down` na pasta dela.

### Conferir se subiu

```bash
docker compose ps
curl -i http://localhost:18081/empresa/1/clientes
```

Sem token, o microsserviço responde `401`. Para entrar, faça o login no automanager
com um usuário da [carga inicial](#dados-de-demonstração):

```bash
curl -i -X POST http://localhost:18080/login -H "Content-Type: application/json" -d '{ "nomeUsuario": "dompedroadmin", "senha": "123456" }'
```

O token vem no header `Authorization` da resposta e no campo `token` do corpo. O mesmo
token vale no automanager e nos cinco microsserviços. Com ele, a lista de clientes
responde `200`:

```bash
curl http://localhost:18081/empresa/1/clientes -H "Authorization: Bearer <token>"
```

### Parar

```bash
docker compose down        # para os containers e mantém os dados
docker compose down -v     # para e apaga o banco
```

---

## Como executar os testes

```bash
./mvnw test          # Windows: .\mvnw.cmd test
```

São **897 testes automatizados**, todos do automanager. Os microsserviços não têm
testes automatizados próprios; a conferência deles está nas tabelas de
[Endpoints](#endpoints) e nos [casos de segurança](#casos-de-segurança).

Os testes **não precisam de Docker nem de PostgreSQL** — os de integração usam
banco H2 em memória. Precisam apenas de **Java 17** ou mais recente instalado; o
Maven vem junto com o projeto, no `mvnw`.

| Camada | Testes | Ferramenta |
|---|---|---|
| Regras de domínio | 51 | JUnit 5 |
| Conversores DTO | 52 | JUnit 5 |
| Serviços | 190 | JUnit 5 + Mockito |
| Controllers (incluindo os links e as permissões) | 403 | MockMvc |
| Mapeamento JPA | 29 | H2 |
| Consultas de acesso | 8 | H2 |
| JWT, login e filtro | 33 | JUnit 5 + Mockito, MockMvc |
| Regras de autorização | 40 | JUnit 5 + Mockito |
| Integração ponta a ponta (incluindo a navegação pelos links) | 42 | H2 |
| Integração de segurança (login, 401, 403 e Tabela 1) | 49 | H2 |

Para rodar os testes sem instalar Java, dentro de um container:

```bash
docker run --rm -v "${PWD}:/src:ro" maven:3.8.4-eclipse-temurin-17 sh -c "mkdir /app && cp -r /src/pom.xml /src/src /app && cd /app && mvn test"
```

O comando compila uma cópia do código dentro do container e não toca na pasta
`target`, então pode ser usado com a IDE aberta.

---

## Modelo de dados

As classes seguem o diagrama da Figura 1 do enunciado da ATVIII. Os microsserviços não
têm banco nem entidades: eles leem esses dados do automanager.

| Entidade | O que representa | Ligações |
|---|---|---|
| `Empresa` | Unidade comercial que oferece os serviços e vende as mercadorias | endereço, telefones, usuários, mercadorias, serviços e vendas |
| `Usuario` | Administrador, gerente, vendedor, cliente ou fornecedor (`perfis`) | empresa, endereço, telefones, documentos, e-mails, credenciais, veículos, mercadorias fornecidas e vendas |
| `Credencial` | Acesso ao sistema: `CredencialUsuarioSenha`, com a senha gravada em BCrypt e usada no login quando está ativa, ou `CredencialCodigoBarra` | usuário |
| `Veiculo` | Carro de um usuário: tipo, modelo e placa | proprietário e vendas |
| `Mercadoria` | Peça ou produto: validade, fabricação, quantidade e valor | empresa e fornecedor |
| `Servico` | Trabalho oferecido pela oficina: nome, valor, descrição e data de cadastro | empresa |
| `Venda` | Registro do que foi vendido a um cliente | cliente, funcionário, veículo (opcional), itens e serviços |
| `ItemVenda` | Quantas unidades de uma mercadoria entraram em uma venda e por qual valor | venda e mercadoria |
| `ItemServico` | Por qual valor um serviço entrou em uma venda | venda e serviço |

| Enumeração | Valores |
|---|---|
| `PerfilUsuario` | `ADMINISTRADOR`, `GERENTE`, `VENDEDOR`, `CLIENTE`, `FORNECEDOR` |
| `TipoDocumento` | `CPF`, `CNPJ`, `RG`, `CNH`, `PASSAPORTE` |
| `TipoVeiculo` | `HATCH`, `SEDA`, `SUV`, `PICKUP`, `SW` |

O perfil `FUNCIONARIO` da ATVIII foi dividido nos três perfis de funcionário da
Tabela 1 (`ADMINISTRADOR`, `GERENTE` e `VENDEDOR`): o funcionário de uma venda é quem
tem um deles.

O diagrama abaixo é a Figura 1 do enunciado da ATVIII com dois acréscimos: `ItemVenda` e
`ItemServico`. Com as listas diretas da Figura 1, a venda não registra quantas unidades
de cada mercadoria foram vendidas nem por qual valor, informações necessárias para
controlar o estoque e manter o histórico. As listas de mercadorias e serviços da Figura 1
continuam disponíveis em `Venda.getMercadorias()` e `Venda.getServicos()`.

Na ATVV, o `Servico` ganhou a data de cadastro (`cadastro`), que o enunciado pede na
lista de serviços disponíveis para venda. Como a da mercadoria, ela é definida pelo
servidor no cadastro e não é aceita na entrada.

```mermaid
classDiagram
    class Empresa {
        Long id
        String razaoSocial
        String nomeFantasia
        Date cadastro
    }
    class Usuario {
        Long id
        String nome
        String nomeSocial
        Set~PerfilUsuario~ perfis
    }
    class Venda {
        Long id
        Date cadastro
        String identificacao
        getMercadorias() List~Mercadoria~
        getServicos() List~Servico~
    }
    class ItemVenda {
        Long id
        long quantidade
        BigDecimal valorUnitario
    }
    class ItemServico {
        Long id
        BigDecimal valorUnitario
    }
    class Mercadoria {
        Long id
        Date validade
        Date fabricacao
        Date cadastro
        String nome
        long quantidade
        BigDecimal valor
        String descricao
    }
    class Servico {
        Long id
        String nome
        BigDecimal valor
        String descricao
        Date cadastro
    }
    class Veiculo {
        Long id
        TipoVeiculo tipo
        String modelo
        String placa
    }
    class Credencial {
        <<abstract>>
        Long id
        Date criacao
        Date ultimoAcesso
        boolean inativo
    }
    class CredencialUsuarioSenha {
        String nomeUsuario
        String senha
    }
    class CredencialCodigoBarra {
        long codigo
    }
    Empresa "1" o-- "*" Usuario : usuarios
    Empresa "1" *-- "*" Mercadoria : mercadorias
    Empresa "1" *-- "*" Servico : servicos
    Empresa "1" *-- "*" Venda : vendas
    Empresa "1" *-- "0..1" Endereco : endereco
    Empresa "1" *-- "*" Telefone : telefones
    Usuario "1" *-- "0..1" Endereco : endereco
    Usuario "1" *-- "*" Telefone : telefones
    Usuario "1" *-- "*" Documento : documentos
    Usuario "1" *-- "*" Email : emails
    Usuario "1" *-- "*" Credencial : credenciais
    Usuario "1" *-- "*" Veiculo : veiculos
    Usuario "1" o-- "*" Mercadoria : fornece
    Venda "*" --> "1" Usuario : cliente
    Venda "*" --> "1" Usuario : funcionario
    Venda "*" --> "0..1" Veiculo : veiculo
    Venda "1" *-- "*" ItemVenda : itens
    Venda "1" *-- "*" ItemServico : itensServico
    ItemVenda "*" --> "1" Mercadoria
    ItemServico "*" --> "1" Servico
    Credencial <|-- CredencialUsuarioSenha
    Credencial <|-- CredencialCodigoBarra
```

---

## Autenticação e autorização (JWT)

O usuário envia o nome e a senha para `POST /login` do automanager. A API confere a senha
(BCrypt) e devolve um JWT assinado (HS512) que expira em 1 hora e leva o nome do usuário e
os perfis dele. Toda outra requisição, no automanager ou em qualquer microsserviço, envia
`Authorization: Bearer <token>`. Não há sessão em nenhum serviço: o token carrega a
identidade.

Cada microsserviço confere o token sozinho, sem banco: valida a assinatura com o mesmo
segredo do automanager (`jwt.secret`) e a expiração, e lê os perfis da reivindicação
`perfis`. Depois, repassa o mesmo token ao automanager, que confere de novo o usuário e a
credencial e aplica a Tabela 1 a cada registro.

### Como obter o token

```bash
curl -i -X POST http://localhost:18080/login -H "Content-Type: application/json" -d '{ "nomeUsuario": "dompedroadmin", "senha": "123456" }'
```

```json
{
  "tipo": "Bearer",
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "expiracao": "2026-11-19T17:43:57.000+00:00",
  "usuarioId": 4,
  "_links": { "usuario": { "href": "http://localhost:18080/usuario/4" } }
}
```

O mesmo token vem no header `Authorization` da resposta (`Authorization: Bearer ...`).
A parte do meio do token (o payload, em Base64) traz os perfis:

```json
{ "sub": "dompedroadmin", "perfis": [ "ADMINISTRADOR" ], "iat": 1796590802, "exp": 1796594402 }
```

### Perfis e autorizações

A Tabela 1 do enunciado da ATVIV aplicada às rotas do automanager:

| Recurso | Administrador | Gerente | Vendedor | Cliente |
|---|---|---|---|---|
| Usuários administradores | CRUD | — | — | — |
| Usuários gerentes | CRUD | CRUD | — | — |
| Usuários vendedores | CRUD | CRUD | lê o próprio | — |
| Usuários clientes | CRUD | CRUD | CRUD | lê o próprio |
| Fornecedores | CRUD | — | — | — |
| Dados do cadastro do usuário (telefone, documento, e-mail, endereço, veículo) | CRUD | CRUD, dos usuários que gerencia | CRUD, dos clientes | lê os próprios |
| Credenciais de usuário já cadastrado | CRUD | CRUD, dos usuários que gerencia | lê as dos clientes | lê as próprias |
| Empresa | CRUD | — | — | — |
| Mercadorias | CRUD | CRUD | leitura | — |
| Serviços | CRUD | CRUD | leitura | — |
| Vendas | CRUD | CRUD | cria as próprias e lê as próprias | lê as próprias |

Fornecedor é só cadastro, ligado às mercadorias que fornece, e não faz login: só o
administrador o gerencia. Todo perfil lê o próprio cadastro. Ao criar ou alterar um
usuário, os perfis atribuídos também precisam ser gerenciáveis por quem faz a operação
(o gerente não cria um administrador, o vendedor não promove um cliente). Usuário sem
perfil só é gerenciado pelo administrador. O vendedor não cria, altera nem exclui credencial
de usuário já cadastrado (só o administrador e o gerente); ele cadastra o cliente novo
com a credencial no `POST /usuario/cadastro`. As listas mostram só o que o perfil pode ler.

Nos microsserviços, o perfil é conferido pelo próprio microsserviço. Como cada API entrega
a lista de **todos** os registros da empresa, cada uma só aceita os perfis para os quais a
Tabela 1 libera a lista completa; os demais recebem `403`:

| Microsserviço | Administrador | Gerente | Vendedor | Cliente |
|---|---|---|---|---|
| `clientes` | todos os clientes | todos os clientes | todos os clientes | — |
| `funcionarios` | todos | — | — | — |
| `mercadorias-servicos` | todas e todos | todas e todos | todas e todos | — |
| `vendas` | todas | todas | — | — |
| `veiculos` | todos | todos | — | — |

### Respostas 401 e 403

| Situação | Status |
|---|---|
| Requisição sem token | `401` |
| Token inválido ou expirado | `401` |
| Credencial inativa | `401` (nos microsserviços, repassado do automanager) |
| Senha errada, ou usuário inexistente, no login | `401` |
| Perfil sem permissão para a rota | `403` |
| Usuário, dado ou venda fora do alcance do perfil | `403` |

### Como foi implementado

| Parte | Arquivo |
|---|---|
| Dependências `spring-boot-starter-security` e JJWT | `pom.xml` |
| Configuração do Spring Security (sem sessão, `/login` público) | `configuracao/Seguranca` |
| Senha com BCrypt | `configuracao/ConfiguracaoSenha` |
| Geração e validação do token | `jwt/ProvedorJwt`, `jwt/GeradorJwt`, `jwt/AnalisadorJwt`, `jwt/ValidadorJwt` |
| Usuário autenticado | `adaptadores/UserDetailsImpl`, `adaptadores/UserDetailsServiceImpl` |
| Leitura do header `Authorization` | `filtros/Autorizador` |
| Login | `controles/AutenticacaoControle`, `servicos/AutenticacaoServico` |
| Perfis exigidos por rota | `@PreAuthorize` com `configuracao/Autorizacoes`, nos controllers |
| Regras por usuário-alvo e por dono do recurso | `servicos/AutorizacaoServico` |
| Respostas 401 e 403 em JSON | `excecoes/RespostaSeguranca`, `excecoes/ManipuladorDeExcecoes` |
| Perfis dentro do token (ATVV) | `jwt/GeradorJwt`, `jwt/ProvedorJwt`, `adaptadores/UserDetailsImpl`, `servicos/AutenticacaoServico` |
| Validação do token em cada microsserviço (mesmo segredo, sem banco) | `jwt/ProvedorJwt`, `filtros/Autorizador`, `configuracao/Seguranca` de cada microsserviço |
| Perfis exigidos em cada microsserviço | `@PreAuthorize` com `configuracao/Autorizacoes`, no controle de cada microsserviço |
| Repasse do token ao automanager | `comunicacao/ConectorAutomanager` de cada microsserviço |
| Respostas 401, 403 e erros repassados, nos microsserviços | `excecoes/RespostaSeguranca`, `excecoes/ManipuladorDeExcecoes` de cada microsserviço |

### Escolhas em relação ao modelo de apoio

O modelo de apoio da ATVV ([`atvv-autobots-microservico-spring`](https://github.com/gerson-pn/atvv-autobots-microservico-spring))
tem dois projetos Spring Boot: `sistema`, com o banco, e `api`, que consulta o `sistema`
por HTTP com `RestTemplate`. Esta entrega segue a mesma ideia, com o automanager no papel
do `sistema` e um projeto para cada API pedida:

| Situação | Modelo de apoio | Esta entrega | Motivo |
|---|---|---|---|
| Projetos | `sistema` e `api` | automanager e cinco microsserviços em `microservicos/` | O enunciado pede um micro-serviço para cada API |
| Chamada entre serviços | `RestTemplate.getForEntity` para `http://localhost:8080` | `RestTemplate.exchange` com o header `Authorization`; endereço do automanager por variável (`AUTOMANAGER_URL`) | O token precisa ser repassado; no Docker o automanager fica em `http://automanager:8080` |
| Segurança | sem autenticação/autorização | JWT em todos os serviços, com os perfis no token | O enunciado exige autenticação e autorização com JWT |
| Banco | H2 em cada projeto | só o automanager tem banco (PostgreSQL); os microsserviços leem dele a cada requisição | As informações são as do automanager, em tempo real |
| Status do `GET` | `302 Found` | `200 OK` | Mesmo motivo da tabela [Escolhas de status no nível 2](#escolhas-de-status-no-nível-2) |
| Spring Boot | 2.7.0 | 2.6.3 | Mesma versão do automanager |

As escolhas da ATVIV em relação ao modelo de apoio dela continuam valendo no automanager:

| Situação | Modelo de apoio | Esta API | Motivo |
|---|---|---|---|
| Login | Filtro em `/login`, token só no header | `POST /login` em controller, token no header e no corpo | O corpo é validado, os erros seguem o formato da API e o link `usuario` mantém o nível 3 |
| Biblioteca JWT | JJWT 0.9.1 | JJWT 0.11.5 | A 0.9.1 depende de `javax.xml.bind`, ausente no Java 17 |
| Perfis | `ROLE_ADMIN`, `ROLE_GERENTE`... no enum | `ADMINISTRADOR`, `GERENTE`... no enum; `ROLE_` só na autoridade | Nomes de negócio no cadastro e nas respostas; o prefixo só existe onde o Spring o exige |
| Credenciais | Uma por usuário | Lista de credenciais da ATVIII; o login usa a de usuário e senha ativa | Mantém o modelo da ATVIII, em que o usuário também pode ter código de barras |
| Duração do token | 10 minutos | 1 hora, configurável (`jwt.expiration`) | Uma jornada de uso sem login repetido, e ajustável pelo ambiente |

---

## Níveis de maturidade (RMM)

O modelo de maturidade de Richardson mede o quanto uma API segue o estilo REST.
Cada nível inclui o anterior.

| Nível | Significado | Como a API atende |
|---|---|---|
| **0** — Uso do protocolo HTTP | A comunicação acontece por HTTP | O automanager é exposto por HTTP em `http://localhost:18080` e os microsserviços em `18081` a `18085`; entre eles também é HTTP |
| **1** — URI única por recurso | Cada recurso tem o seu próprio endereço | `/usuario/{id}`, `/empresa/{id}`, `/veiculo/{id}`, `/venda/{id}` e as coleções `/usuario/{id}/veiculos`, `/empresa/{id}/vendas`; nos microsserviços, `/empresa/{id}/clientes`, `/funcionarios`, `/mercadorias-servicos`, `/vendas` e `/veiculos` |
| **2** — Uso dos métodos e suas semânticas | O método HTTP diz a ação e o status diz o resultado | `GET` lê, `POST` cria, `PUT` atualiza, `DELETE` remove; respostas `200`, `201` + `Location`, `204`, `400`, `401`, `403`, `404` e `409`; os microsserviços só leem (`GET`) e respondem `200`, `400`, `401`, `403`, `404` e `503` |
| **3** — HATEOAS | A resposta traz os links para os próximos passos | Toda resposta com corpo do automanager traz links gerados pelo Spring HATEOAS. Os microsserviços respondem no nível 2: o enunciado da ATVV não pede HATEOAS, e os links do automanager apontam para endereços internos do Docker |

### Nível 3: HATEOAS

`GET http://localhost:18080/venda/1`, com o token do administrador (trecho da resposta):

```json
{
  "id": 1,
  "identificacao": "1234698745",
  "clienteId": 3,
  "funcionarioId": 1,
  "veiculoId": 1,
  "valorTotal": 1300.00,
  "itens": [
    {
      "id": 1,
      "mercadoriaId": 1,
      "nome": "Roda de liga leve modelo toyota etios",
      "quantidade": 4,
      "valorUnitario": 300.00,
      "_links": { "mercadoria": { "href": "http://localhost:18080/mercadoria/1" } }
    }
  ],
  "_links": {
    "self":        { "href": "http://localhost:18080/venda/1" },
    "cliente":     { "href": "http://localhost:18080/usuario/3" },
    "funcionario": { "href": "http://localhost:18080/usuario/1" },
    "veiculo":     { "href": "http://localhost:18080/veiculo/1" }
  }
}
```

| Resposta | Links |
|---|---|
| O login | `usuario` |
| Uma empresa | `self`, `empresas`, `usuarios`, `telefones`, `mercadorias`, `servicos`, `vendas` e, se houver, `endereco` |
| Um usuário | `self`, `usuarios`, `telefones`, `documentos`, `emails`, `credenciais`, `veiculos`, `mercadorias`, `vendas` e, se houver, `endereco` e `empresa` |
| Um veículo | `self`, `proprietario`, `vendas` |
| Uma venda | `self`, `cliente`, `funcionario` e, se houver, `veiculo`; `mercadoria` em cada item e `self` em cada serviço |
| Uma mercadoria, serviço, telefone, documento, e-mail, endereço ou credencial | `self` |
| Qualquer lista | `self` em cada item |
| `PUT` de vínculo, `DELETE` (204) e respostas de erro | sem links |

Nas listas o Spring representa os links de cada item como
`"links": [ { "rel": "self", "href": "..." } ]`; num objeto único, como
`"_links": { "self": { "href": "..." } }` (formato HAL).

Com isso, um cliente da API precisa conhecer apenas `POST /login` e o primeiro endereço. A partir
de `GET /empresa/empresas` ele chega à empresa, às vendas dela, ao veículo da
venda e ao proprietário do veículo sem montar nenhuma URL. O teste
`navegacaoAteAVenda` do `IntegracaoVendaTest` faz exatamente esse caminho.

**Como foi implementado:**

| Parte | Arquivo |
|---|---|
| Dependência `spring-boot-starter-hateoas` | `pom.xml` |
| DTOs de resposta estendem `RepresentationModel` | `VendaRespostaDto`, `VeiculoDto`, `MercadoriaDto`, `ServicoDto` e os demais |
| Contrato dos adicionadores de link | `modelo/AdicionadorLink` |
| Montagem dos links com `WebMvcLinkBuilder` (`linkTo` + `methodOn`) | `modelo/AdicionadorLink*` |
| Links adicionados antes de cada resposta | os controllers |

Os links são construídos a partir dos métodos dos controllers, e não de textos
fixos: se uma rota mudar, o link muda junto.

### Escolhas de status no nível 2

O código de apoio das atividades usa outros status em alguns casos. Aqui a escolha
foi seguir a semântica do HTTP:

| Situação | Código de apoio | Esta API | Motivo |
|---|---|---|---|
| `GET` com sucesso | `302 Found` | `200 OK` | `302` indica redirecionamento para outro endereço, não sucesso |
| Lista vazia | `404 Not Found` | `200 OK` com `[]` | A coleção existe; ela só não tem itens |
| `DELETE` com sucesso | `200 OK`, id no corpo da requisição | `204 No Content`, id na URL | Não há conteúdo a devolver, e o recurso é identificado pela URI |
| Automanager fora do ar, num microsserviço | — | `503 Service Unavailable` | O microsserviço está no ar, mas não consegue compor a resposta |

Os microsserviços seguem as mesmas escolhas: o `GET` com sucesso responde `200`, e a
lista vazia, `200` com `[]`.

---

## Dados de demonstração

Cadastrados automaticamente quando o banco está vazio:

| Recurso | Ids |
|---|---|
| Empresa | `1` — Car service toyota ltda |
| Usuários | `1` vendedor, `2` fornecedor, `3` cliente, `4` administrador, `5` gerente, todos vinculados à empresa `1` |
| Veículo | `1` — Corolla Cross, placa `ABC0000`, do cliente `3` |
| Mercadoria | `1` — roda de liga leve, fornecida pelo usuário `2`, com 22 unidades em estoque |
| Serviços | `1` troca de rodas, `2` alinhamento, `3` balanceamento, com a data de cadastro da carga |
| Vendas | `1` e `2` — cliente `3`, vendedor `1`, veículo `1`, com 4 rodas cada |
| Credenciais | `1` `dompedrovendedor`, `2` `dompedrocliente`, `3` `dompedroadmin`, `4` `dompedrogerente`, todas com a senha `123456`, gravada com BCrypt; o fornecedor não tem credencial |
| Documentos | `1`, `2`, `3` — um para cada um dos usuários `1`, `2` e `3`, na mesma ordem |
| E-mails | `1`, `2`, `3` — um para cada um dos usuários `1`, `2` e `3`, na mesma ordem |
| Endereços | `1`, `2`, `3` dos usuários `1`, `2` e `3`, na mesma ordem, e `4` da empresa |
| Telefones | `1` do usuário `1` e `2` da empresa |

O administrador e o gerente só têm a credencial; não têm documento, e-mail, endereço nem telefone.

Logins para testar cada perfil:

| Perfil | nomeUsuario | senha |
|---|---|---|
| Administrador | `dompedroadmin` | `123456` |
| Gerente | `dompedrogerente` | `123456` |
| Vendedor | `dompedrovendedor` | `123456` |
| Cliente | `dompedrocliente` | `123456` |

---

## Endpoints

| Serviço | Base |
|---|---|
| automanager | `http://localhost:18080` |
| `clientes` | `http://localhost:18081` |
| `funcionarios` | `http://localhost:18082` |
| `mercadorias-servicos` | `http://localhost:18083` |
| `vendas` | `http://localhost:18084` |
| `veiculos` | `http://localhost:18085` |

Todas as rotas, exceto `POST /login`, exigem `Authorization: Bearer <token>`, com o
token obtido no `POST /login` do automanager. As tabelas desta seção usam o token do
administrador (`dompedroadmin`); o comportamento dos outros perfis está em
[Casos de segurança](#casos-de-segurança).

Em todo `POST` e `PUT` com corpo, o conteúdo é JSON
(`Content-Type: application/json`).

As tabelas abaixo podem ser executadas de cima para baixo em um banco recém-criado.
Os `id` nas URLs valem para essa ordem. Cada `POST` devolve o `id` gerado no corpo
da resposta e no header `Location` — em outra ordem, é esse valor que deve ser usado.
As tabelas dos microsserviços vêm primeiro e só leem dados, então os resultados
descritos nelas são os da carga inicial.

### Clientes

Microsserviço `clientes` — base `http://localhost:18081`. Consulta
`GET /empresa/{id}/usuarios` do automanager e devolve quem tem o perfil `CLIENTE`, com o
cadastro completo: dados pessoais, perfis, endereço, documentos, telefones, e-mails e
credenciais (sem senha).

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/clientes` | — | 200 |
| `GET` | `/empresa/999/clientes` | — | 404 |

Com a carga inicial, a lista traz o cliente `3` (trecho da resposta):

```json
[
  {
    "id": 3,
    "nome": "Pedro Alcantara de Braganca e Bourbon",
    "nomeSocial": "Dom pedro cliente",
    "empresaId": 1,
    "perfis": [ "CLIENTE" ],
    "endereco": {
      "id": 3, "estado": "Sao Paulo", "cidade": "Sao Jose dos Campos", "bairro": "Centro",
      "rua": "Avenida Doutor Nelson D'Avila", "numero": "00", "codigoPostal": "12245070"
    },
    "documentos": [ { "id": 3, "tipo": "CPF", "numero": "12584698533" } ],
    "telefones": [],
    "emails": [ { "id": 3, "endereco": "c@c.com" } ],
    "credenciais": [ { "id": 2, "tipo": "USUARIO_SENHA", "inativo": false, "nomeUsuario": "dompedrocliente" } ]
  }
]
```

### Funcionários

Microsserviço `funcionarios` — base `http://localhost:18082`. Consulta
`GET /empresa/{id}/usuarios` do automanager e devolve quem tem o perfil `ADMINISTRADOR`,
`GERENTE` ou `VENDEDOR`, com o mesmo cadastro completo dos clientes.

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/funcionarios` | — | 200 |
| `GET` | `/empresa/999/funcionarios` | — | 404 |

Com a carga inicial, a lista traz os usuários `1` (vendedor), `4` (administrador) e
`5` (gerente). Só o administrador usa esta API, porque é o único perfil que a Tabela 1
deixa ler todos os funcionários; os outros recebem `403`.

### Mercadorias e serviços disponíveis

Microsserviço `mercadorias-servicos` — base `http://localhost:18083`. Consulta
`GET /empresa/{id}/mercadorias` e `GET /empresa/{id}/servicos` do automanager e devolve
as duas listas com data de cadastro, nome, descrição e valor. Mercadoria sem estoque
(`quantidade` zero) fica de fora, porque o automanager não a vende; todo serviço da
empresa entra.

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/mercadorias-servicos` | — | 200 |
| `GET` | `/empresa/999/mercadorias-servicos` | — | 404 |

Com a carga inicial (trecho da resposta):

```json
{
  "mercadorias": [
    {
      "id": 1,
      "nome": "Roda de liga leve modelo toyota etios",
      "descricao": "Roda de liga leve original de fabrica da toyota para modelos do tipo hatch",
      "cadastro": "2026-12-06T20:59:48.322+00:00",
      "quantidade": 22,
      "valor": 300.00
    }
  ],
  "servicos": [
    { "id": 1, "nome": "Troca de rodas", "descricao": "Troca das rodas do carro por novas", "cadastro": "2026-12-06T20:59:48.322+00:00", "valor": 50.00 },
    { "id": 2, "nome": "Alinhamento de rodas", "descricao": "Alinhamento das rodas do carro", "cadastro": "2026-12-06T20:59:48.322+00:00", "valor": 50.00 },
    { "id": 3, "nome": "Balanceamento de rodas", "descricao": "Balanceamento das rodas do carro", "cadastro": "2026-12-06T20:59:48.322+00:00", "valor": 30.00 }
  ]
}
```

### Vendas no período

Microsserviço `vendas` — base `http://localhost:18084`. Consulta
`GET /empresa/{id}/vendas` do automanager e devolve as vendas feitas entre `inicio` e
`fim`, cada uma com as peças vendidas (`itens`), os serviços vendidos (`servicos`), a
data (`cadastro`), o cliente, o funcionário, o veículo e o `valorTotal`.

`inicio` e `fim` são obrigatórios, no formato `AAAA-MM-DD`, e os dois dias entram no
período. A comparação usa a data UTC do `cadastro` da venda, a mesma que aparece na
resposta.

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/vendas?inicio=2000-01-01&fim=2099-12-31` | — | 200 |
| `GET` | `/empresa/1/vendas?inicio=2000-01-01&fim=2000-12-31` | — | 200 |
| `GET` | `/empresa/1/vendas` | — | 400 |
| `GET` | `/empresa/1/vendas?inicio=2026-12-31&fim=2026-01-01` | — | 400 |
| `GET` | `/empresa/1/vendas?inicio=2026-13-01&fim=2026-12-31` | — | 400 |
| `GET` | `/empresa/999/vendas?inicio=2000-01-01&fim=2099-12-31` | — | 404 |

A primeira linha traz as vendas `1` e `2` da carga inicial; a segunda, `[]` (nenhuma
venda em 2000). Trecho da resposta da primeira linha:

```json
[
  {
    "id": 1,
    "cadastro": "2026-12-06T20:59:48.322+00:00",
    "identificacao": "1234698745",
    "clienteId": 3,
    "funcionarioId": 1,
    "veiculoId": 1,
    "valorTotal": 1300.00,
    "itens": [
      { "id": 1, "mercadoriaId": 1, "nome": "Roda de liga leve modelo toyota etios", "quantidade": 4, "valorUnitario": 300.00 }
    ],
    "servicos": [
      { "id": 1, "nome": "Troca de rodas", "descricao": "Troca das rodas do carro por novas", "valor": 50.00 },
      { "id": 2, "nome": "Alinhamento de rodas", "descricao": "Alinhamento das rodas do carro", "valor": 50.00 }
    ]
  }
]
```

### Veículos atendidos

Microsserviço `veiculos` — base `http://localhost:18085`. Consulta
`GET /empresa/{id}/vendas` do automanager, separa os veículos que aparecem nas vendas da
empresa (sem repetição) e busca cada um em `GET /veiculo/{id}`.

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/veiculos` | — | 200 |
| `GET` | `/empresa/999/veiculos` | — | 404 |

Com a carga inicial:

```json
[
  { "id": 1, "tipo": "SUV", "modelo": "Corolla Cross", "placa": "ABC0000", "proprietarioId": 3 }
]
```

### Autenticação

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `POST` | `/login` | `{ "nomeUsuario": "dompedroadmin", "senha": "123456" }` | 200 |

### Usuário

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/usuarios` | — | 200 |
| `GET` | `/usuario/3` | — | 200 |
| `POST` | `/usuario/cadastro` | **A** | 201 |
| `POST` | `/usuario/cadastro` | **B** | 201 |
| `PUT` | `/usuario/atualizar` | **C** | 200 |
| `DELETE` | `/usuario/excluir/6` | — | 204 |

### Empresa

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/empresas` | — | 200 |
| `GET` | `/empresa/1` | — | 200 |
| `POST` | `/empresa/cadastro` | **D** | 201 |
| `PUT` | `/empresa/atualizar` | **E** | 200 |
| `GET` | `/empresa/1/usuarios` | — | 200 |
| `PUT` | `/empresa/2/usuarios/7` | — | 204 |
| `GET` | `/empresa/2/usuarios` | — | 200 |
| `DELETE` | `/empresa/2/usuarios/7` | — | 204 |
| `DELETE` | `/empresa/excluir/2` | — | 204 |

Um usuário fica vinculado a uma empresa por vez. A exclusão da empresa apaga as
vendas, mercadorias e serviços dela e mantém os usuários, sem vínculo.

### Veículo

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/3/veiculos` | — | 200 |
| `POST` | `/usuario/3/veiculos` | **L** | 201 |
| `GET` | `/veiculo/2` | — | 200 |
| `PUT` | `/veiculo/2` | `{ "modelo": "Etios X" }` | 200 |
| `DELETE` | `/veiculo/2` | — | 204 |

### Mercadoria

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/mercadorias` | — | 200 |
| `POST` | `/empresa/1/mercadorias` | **M** | 201 |
| `GET` | `/mercadoria/2` | — | 200 |
| `PUT` | `/mercadoria/2` | `{ "quantidade": 8 }` | 200 |
| `GET` | `/usuario/2/mercadorias` | — | 200 |
| `PUT` | `/usuario/2/mercadorias/2` | — | 204 |
| `DELETE` | `/usuario/2/mercadorias/2` | — | 204 |
| `DELETE` | `/mercadoria/2` | — | 204 |

`/usuario/{id}/mercadorias` são as mercadorias fornecidas por aquele usuário. O
`PUT` vincula o fornecedor à mercadoria, e o `DELETE` desfaz o vínculo sem apagar
a mercadoria.

### Serviço

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/servicos` | — | 200 |
| `POST` | `/empresa/1/servicos` | **N** | 201 |
| `GET` | `/servico/4` | — | 200 |
| `PUT` | `/servico/4` | `{ "valor": 250.00 }` | 200 |
| `DELETE` | `/servico/4` | — | 204 |

### Venda

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/empresa/1/vendas` | — | 200 |
| `GET` | `/usuario/3/vendas` | — | 200 |
| `GET` | `/veiculo/1/vendas` | — | 200 |
| `POST` | `/empresa/1/vendas` | **O** | 201 |
| `GET` | `/venda/3` | — | 200 |
| `PUT` | `/venda/3` | **P** | 200 |
| `PUT` | `/venda/3` | `{ "removerVeiculo": true }` | 200 |
| `DELETE` | `/venda/3` | — | 204 |

`/usuario/{id}/vendas` traz as vendas em que o usuário é o cliente ou o funcionário.

A mercadoria entra na venda pelo campo `itens`, com a quantidade de cada uma, e o
serviço pelo campo `servicoIds`. O valor de cada um é o do momento em que entrou na
venda e não muda se o preço for alterado depois. A resposta traz o `valorTotal`, com
a soma das mercadorias, multiplicadas pela quantidade, e dos serviços.

| Operação | Efeito no estoque da mercadoria |
|---|---|
| `POST` | Desconta a quantidade de cada item. Se alguma mercadoria não tiver o suficiente, responde 409 e nada é descontado |
| `PUT` com `itens` | Devolve as quantidades antigas e desconta as novas. Se não houver o suficiente, responde 409 e nada muda |
| `PUT` sem `itens` | Não mexe no estoque |
| `DELETE` | Devolve as quantidades |
| Exclusão da empresa | Apaga as vendas junto com as mercadorias |

No `PUT`, só os campos enviados são alterados. Uma lista enviada substitui a
anterior, e uma lista vazia remove os itens, desde que a venda continue com ao
menos uma mercadoria ou um serviço.

### Telefone

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/1/telefones` | — | 200 |
| `POST` | `/usuario/1/telefones` | **F** | 201 |
| `GET` | `/empresa/1/telefones` | — | 200 |
| `POST` | `/empresa/1/telefones` | **F** | 201 |
| `GET` | `/telefone/1` | — | 200 |
| `PUT` | `/telefone/1` | `{ "ddd": "12" }` | 200 |
| `DELETE` | `/telefone/1` | — | 204 |

### Documento

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/1/documentos` | — | 200 |
| `POST` | `/usuario/1/documentos` | **G** | 201 |
| `GET` | `/documento/1` | — | 200 |
| `PUT` | `/documento/1` | `{ "tipo": "RG" }` | 200 |
| `DELETE` | `/documento/1` | — | 204 |

### E-mail

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/1/emails` | — | 200 |
| `POST` | `/usuario/1/emails` | **H** | 201 |
| `GET` | `/email/1` | — | 200 |
| `PUT` | `/email/1` | `{ "endereco": "novo@email.com" }` | 200 |
| `DELETE` | `/email/1` | — | 204 |

### Credencial

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/1/credenciais` | — | 200 |
| `POST` | `/usuario/1/credenciais` | **I** | 201 |
| `POST` | `/usuario/1/credenciais` | **J** | 201 |
| `GET` | `/credencial/7` | — | 200 |
| `PUT` | `/credencial/7` | `{ "inativo": true }` | 200 |
| `DELETE` | `/credencial/7` | — | 204 |

O tipo é informado no campo `tipo`: `USUARIO_SENHA` ou `CODIGO_BARRA`. A senha
nunca aparece nas respostas. Os exemplos usam a credencial `7`, criada por **I**, e
não a `1`, para não inativar nem apagar o login do vendedor da carga, que é usado nos
[casos de segurança](#casos-de-segurança). Criar, alterar e excluir credencial de usuário
já cadastrado é só do administrador e do gerente (o gerente não mexe nas do administrador
nem do fornecedor).

### Endereço

Um usuário ou uma empresa tem **um** endereço.

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/1/endereco` | — | 200 |
| `GET` | `/empresa/1/endereco` | — | 200 |
| `GET` | `/endereco/1` | — | 200 |
| `PUT` | `/endereco/1` | `{ "cidade": "Santos" }` | 200 |
| `DELETE` | `/endereco/1` | — | 204 |
| `POST` | `/usuario/1/endereco` | **K** | 201 |
| `DELETE` | `/endereco/4` | — | 204 |
| `POST` | `/empresa/1/endereco` | **K** | 201 |
| `DELETE` | `/endereco/5` | — | 204 |

### Corpos

**A** — usuário simples
```json
{ "nome": "Maria Silva", "perfis": [ "CLIENTE" ] }
```

**B** — usuário completo
```json
{
  "nome": "Joana Ferreira de Souza",
  "nomeSocial": "Joana",
  "dataNascimento": "1995-08-20T00:00:00.000+00:00",
  "perfis": [ "CLIENTE" ],
  "endereco": {
    "estado": "Sao Paulo", "cidade": "Santos", "bairro": "Gonzaga",
    "rua": "Avenida Ana Costa", "numero": "250",
    "codigoPostal": "11060002", "informacoesAdicionais": "Apartamento 32"
  },
  "documentos": [
    { "tipo": "RG", "dataEmissao": "2015-03-10T00:00:00.000+00:00", "numero": "998877" },
    { "tipo": "CPF", "dataEmissao": "2010-05-20T00:00:00.000+00:00", "numero": "12345678901" }
  ],
  "telefones": [ { "ddd": "13", "numero": "981234567" } ],
  "emails": [ { "endereco": "joana@email.com" } ],
  "credenciais": [
    { "tipo": "USUARIO_SENHA", "nomeUsuario": "joana", "senha": "segredo1" },
    { "tipo": "CODIGO_BARRA", "codigo": 7891234 }
  ]
}
```

**C** — atualização parcial do usuário: só os campos enviados são alterados. Para
alterar um filho, o `id` dele é obrigatório e ele precisa pertencer ao usuário.
```json
{
  "id": 3,
  "nomeSocial": "Dom Pedro I",
  "endereco": { "codigoPostal": "11015200" },
  "emails": [ { "id": 3, "endereco": "dompedro@email.com" } ]
}
```

**D** — empresa
```json
{
  "razaoSocial": "Volkswagen Servicos Ltda",
  "nomeFantasia": "VW Servicos",
  "endereco": { "cidade": "Santos", "rua": "Avenida Ana Costa", "numero": "100" },
  "telefones": [ { "ddd": "13", "numero": "32221100" } ]
}
```

**E** — atualização parcial da empresa
```json
{ "id": 2, "nomeFantasia": "VW Santos" }
```

**F** — telefone
```json
{ "ddd": "13", "numero": "988887777" }
```

**G** — documento
```json
{ "tipo": "CNH", "dataEmissao": "2020-01-15T00:00:00.000+00:00", "numero": "55443322" }
```

**H** — e-mail
```json
{ "endereco": "maria@email.com" }
```

**I** — credencial de usuário e senha
```json
{ "tipo": "USUARIO_SENHA", "nomeUsuario": "maria", "senha": "segredo1" }
```

**J** — credencial de código de barras
```json
{ "tipo": "CODIGO_BARRA", "codigo": 123456789 }
```

**K** — endereço
```json
{
  "estado": "Sao Paulo", "cidade": "Santos", "bairro": "Gonzaga",
  "rua": "Avenida Ana Costa", "numero": "250", "codigoPostal": "11060002"
}
```

**L** — veículo
```json
{ "tipo": "HATCH", "modelo": "Etios", "placa": "XYZ1A23" }
```

**M** — mercadoria
```json
{
  "nome": "Oleo de motor",
  "descricao": "Oleo sintetico 5W30",
  "fabricacao": "2025-03-01T00:00:00.000+00:00",
  "validade": "2027-03-01T00:00:00.000+00:00",
  "quantidade": 5,
  "valor": 49.90
}
```

**N** — serviço
```json
{ "nome": "Revisao", "descricao": "Revisao completa", "valor": 200.00 }
```

**O** — venda
```json
{
  "identificacao": "OS-0001",
  "clienteId": 3,
  "funcionarioId": 1,
  "veiculoId": 1,
  "itens": [ { "mercadoriaId": 1, "quantidade": 2 } ],
  "servicoIds": [ 1, 2 ]
}
```

**P** — atualização parcial da venda
```json
{
  "identificacao": "OS-0002",
  "itens": [ { "mercadoriaId": 1, "quantidade": 3 } ],
  "servicoIds": [ 3 ]
}
```

### Casos de erro

Executados depois das tabelas acima, com o token do administrador.

| Método | URL | Corpo | Esperado |
|---|---|---|---|
| `GET` | `/usuario/999` | — | 404 |
| `GET` | `/empresa/999` | — | 404 |
| `GET` | `/veiculo/999` | — | 404 |
| `GET` | `/mercadoria/999` | — | 404 |
| `GET` | `/servico/999` | — | 404 |
| `GET` | `/venda/999` | — | 404 |
| `DELETE` | `/usuario/excluir/999` | — | 404 |
| `POST` | `/usuario/999/veiculos` | **L** | 404 |
| `POST` | `/empresa/999/vendas` | **O** | 404 |
| `PUT` | `/usuario/atualizar` | `{ "id": 7, "endereco": { "cidade": "Santos" } }` | 404 |
| `PUT` | `/usuario/atualizar` | `{ "id": 3, "emails": [ { "id": 2, "endereco": "x@email.com" } ] }` | 404 |
| `PUT` | `/empresa/atualizar` | `{ "id": 1, "telefones": [ { "id": 99, "ddd": "12" } ] }` | 404 |
| `POST` | `/usuario/cadastro` | `{ "nomeSocial": "Sem nome" }` | 400 |
| `POST` | `/usuario/cadastro` | `{ "nome": "Sem perfil" }` | 400 |
| `POST` | `/usuario/cadastro` | `{ "nome": "X", "perfis": [ "FUNCIONARIO" ] }` | 400 |
| `POST` | `/usuario/cadastro` | **Q** | 400 |
| `PUT` | `/usuario/atualizar` | `{ "nome": "Sem id" }` | 400 |
| `PUT` | `/usuario/atualizar` | `{ "id": 3, "perfis": [ null ] }` | 400 |
| `POST` | `/usuario/cadastro` | `{ "nome": "X", "perfis": [ "CLIENTE" ], "telefones": [ null ] }` | 400 |
| `POST` | `/usuario/cadastro` | `{ "nome": "X", "perfis": [ 0 ] }` | 400 |
| `POST` | `/empresa/cadastro` | `{ "nomeFantasia": "Sem razao social" }` | 400 |
| `POST` | `/usuario/3/veiculos` | `{ "tipo": "SUV", "modelo": "Yaris", "placa": "abc" }` | 400 |
| `POST` | `/usuario/3/veiculos` | `{ "tipo": "AVIAO", "modelo": "Yaris", "placa": "XYZ1234" }` | 400 |
| `POST` | `/usuario/3/veiculos` | `{ "tipo": 0, "modelo": "Yaris", "placa": "XYZ1234" }` | 400 |
| `POST` | `/empresa/1/mercadorias` | **R** | 400 |
| `POST` | `/empresa/1/mercadorias` | `{ "nome": "Oleo", "fabricacao": "2025-03-01T00:00:00.000+00:00", "quantidade": 1000000000, "valor": 1 }` | 400 |
| `POST` | `/empresa/1/servicos` | `{ "nome": "Negativo", "valor": -1 }` | 400 |
| `PUT` | `/usuario/3/mercadorias/1` | — | 400 |
| `POST` | `/empresa/1/vendas` | **S** | 400 |
| `POST` | `/empresa/1/vendas` | **T** | 400 |
| `POST` | `/empresa/1/vendas` | **U** | 400 |
| `POST` | `/empresa/1/vendas` | **V** | 400 |
| `POST` | `/empresa/1/vendas` | **W** | 400 |
| `POST` | `/empresa/1/vendas` | `{ "identificacao": "E-6", "clienteId": 3, "funcionarioId": 1, "itens": [ { "mercadoriaId": 1, "quantidade": 1 }, { "mercadoriaId": 1, "quantidade": 2 } ] }` | 400 |
| `POST` | `/empresa/1/vendas` | `{ "identificacao": "E-7", "clienteId": 3, "funcionarioId": 1, "itens": [ { "mercadoriaId": 1, "quantidade": 0 } ] }` | 400 |
| `POST` | `/empresa/1/vendas` | `{ "identificacao": "E-8", "clienteId": 3, "funcionarioId": 1, "itens": [ { "mercadoriaId": 1, "quantidade": 9999 } ] }` | 409 |
| `PUT` | `/venda/1` | `{ "veiculoId": 1, "removerVeiculo": true }` | 400 |
| `PUT` | `/usuario/atualizar` | `{ "id": 3, "perfis": [ "FORNECEDOR" ] }` | 409 |
| `POST` | `/usuario/cadastro` | **X** | 409 |
| `POST` | `/usuario/3/veiculos` | `{ "tipo": "SUV", "modelo": "Yaris", "placa": "ABC0000" }` | 409 |
| `POST` | `/usuario/1/endereco` | **K** | 409 |
| `POST` | `/empresa/1/vendas` | **Y** | 409 |
| `DELETE` | `/usuario/excluir/3` | — | 409 |
| `DELETE` | `/veiculo/1` | — | 409 |
| `DELETE` | `/mercadoria/1` | — | 409 |
| `DELETE` | `/servico/1` | — | 409 |

**Q** — vários campos inválidos ao mesmo tempo
```json
{
  "nome": "Invalido",
  "perfis": [ "CLIENTE" ],
  "telefones": [ { "ddd": "1", "numero": "abc" } ],
  "endereco": { "bairro": "Centro" },
  "emails": [ { "endereco": "sem arroba" } ]
}
```

**R** — validade anterior à fabricação
```json
{
  "nome": "Oleo",
  "fabricacao": "2025-03-01T00:00:00.000+00:00",
  "validade": "2020-03-01T00:00:00.000+00:00",
  "quantidade": 5,
  "valor": 49.90
}
```

**S** — o usuário `1` é vendedor, não cliente
```json
{ "identificacao": "E-1", "clienteId": 1, "funcionarioId": 1, "servicoIds": [ 1 ] }
```

**T** — o usuário `3` é cliente, não tem perfil de funcionário
```json
{ "identificacao": "E-2", "clienteId": 3, "funcionarioId": 3, "servicoIds": [ 1 ] }
```

**U** — o veículo `1` não é do cliente `7`
```json
{ "identificacao": "E-3", "clienteId": 7, "funcionarioId": 1, "veiculoId": 1, "servicoIds": [ 1 ] }
```

**V** — venda sem nenhum item
```json
{ "identificacao": "E-4", "clienteId": 3, "funcionarioId": 1 }
```

**W** — o mesmo item repetido
```json
{ "identificacao": "E-5", "clienteId": 3, "funcionarioId": 1, "servicoIds": [ 1, 1 ] }
```

**X** — número de documento duplicado (o CPF `12584698533` já pertence ao usuário `3`)
```json
{
  "nome": "Documento Repetido",
  "perfis": [ "CLIENTE" ],
  "documentos": [
    { "tipo": "CPF", "dataEmissao": "2010-05-20T00:00:00.000+00:00", "numero": "12584698533" }
  ]
}
```

**Y** — identificação de venda duplicada
```json
{ "identificacao": "1234698745", "clienteId": 3, "funcionarioId": 1, "servicoIds": [ 1 ] }
```

### Casos de segurança

Executados depois de todas as tabelas anteriores. "Cliente", "vendedor", "gerente" e
"administrador" são os tokens obtidos com os [logins da carga inicial](#dados-de-demonstração).

| Token | Método | URL | Corpo | Esperado |
|---|---|---|---|---|
| — | `GET` | `/usuario/usuarios` | — | 401 |
| `Bearer abc` | `GET` | `/usuario/usuarios` | — | 401 |
| — | `POST` | `/login` | `{ "nomeUsuario": "dompedroadmin", "senha": "errada" }` | 401 |
| cliente | `GET` | `/usuario/3` | — | 200 |
| cliente | `GET` | `/usuario/1` | — | 403 |
| cliente | `GET` | `/usuario/usuarios` | — | 403 |
| cliente | `GET` | `/venda/1` | — | 200 |
| cliente | `GET` | `/mercadoria/1` | — | 403 |
| cliente | `POST` | `/usuario/cadastro` | **A** | 403 |
| vendedor | `GET` | `/mercadoria/1` | — | 200 |
| vendedor | `POST` | `/empresa/1/mercadorias` | **M** | 403 |
| vendedor | `POST` | `/usuario/cadastro` | `{ "nome": "Cliente do Vendedor", "perfis": [ "CLIENTE" ] }` | 201 |
| vendedor | `POST` | `/usuario/cadastro` | `{ "nome": "Outro Vendedor", "perfis": [ "VENDEDOR" ] }` | 403 |
| vendedor | `POST` | `/empresa/1/vendas` | `{ "identificacao": "OS-1001", "clienteId": 3, "funcionarioId": 1, "servicoIds": [ 1 ] }` | 201 |
| vendedor | `POST` | `/empresa/1/vendas` | `{ "identificacao": "OS-1002", "clienteId": 3, "funcionarioId": 5, "servicoIds": [ 1 ] }` | 403 |
| vendedor | `PUT` | `/venda/1` | `{ "identificacao": "OS-9999" }` | 403 |
| vendedor | `PUT` | `/credencial/2` | `{ "senha": "trocada1" }` | 403 |
| vendedor | `POST` | `/usuario/3/credenciais` | **I** | 403 |
| gerente | `POST` | `/usuario/cadastro` | `{ "nome": "Novo Admin", "perfis": [ "ADMINISTRADOR" ] }` | 403 |
| gerente | `GET` | `/usuario/4` | — | 403 |
| gerente | `PUT` | `/credencial/3` | `{ "senha": "trocada1" }` | 403 |
| gerente | `POST` | `/empresa/1/vendas` | `{ "identificacao": "OS-1003", "clienteId": 3, "funcionarioId": 5, "servicoIds": [ 1 ] }` | 201 |
| vendedor | `GET` | `/venda/6` | — | 403 |
| gerente | `GET` | `/empresa/empresas` | — | 403 |
| administrador | `POST` | `/usuario/cadastro` | `{ "nome": "Outro Admin", "perfis": [ "ADMINISTRADOR" ] }` | 201 |
| administrador | `DELETE` | `/usuario/excluir/10` | — | 204 |
| — | `POST` | `/login` | `{ "nomeUsuario": "dompedrofornecedor", "senha": "123456" }` | 401 |
| — | `GET` | `localhost:18081/empresa/1/clientes` | — | 401 |
| `Bearer abc` | `GET` | `localhost:18082/empresa/1/funcionarios` | — | 401 |
| cliente | `GET` | `localhost:18081/empresa/1/clientes` | — | 403 |
| cliente | `GET` | `localhost:18082/empresa/1/funcionarios` | — | 403 |
| cliente | `GET` | `localhost:18083/empresa/1/mercadorias-servicos` | — | 403 |
| cliente | `GET` | `localhost:18084/empresa/1/vendas?inicio=2000-01-01&fim=2099-12-31` | — | 403 |
| cliente | `GET` | `localhost:18085/empresa/1/veiculos` | — | 403 |
| vendedor | `GET` | `localhost:18082/empresa/1/funcionarios` | — | 403 |
| vendedor | `GET` | `localhost:18084/empresa/1/vendas?inicio=2000-01-01&fim=2099-12-31` | — | 403 |
| vendedor | `GET` | `localhost:18085/empresa/1/veiculos` | — | 403 |
| gerente | `GET` | `localhost:18082/empresa/1/funcionarios` | — | 403 |
| gerente | `GET` | `localhost:18084/empresa/1/vendas?inicio=2000-01-01&fim=2099-12-31` | — | 200 |

Os `id` seguem a mesma regra das tabelas anteriores: a venda `6` é a criada pelo gerente
(`OS-1003`), que o vendedor não pode ler, e o usuário `10` é o administrador criado na
linha anterior. O caso do fornecedor mostra que ele não faz login.

As linhas com `localhost:1808x` são dos microsserviços. Cada API só atende os perfis que
recebem a lista completa: o cliente é barrado nas cinco, o vendedor nas de funcionários,
vendas e veículos, e o gerente na de funcionários.

### Respostas de erro

```json
{
  "momento": "2026-11-01T18:01:30.026",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "O veiculo de id 1 nao pertence ao cliente de id 7",
  "caminho": "/empresa/1/vendas"
}
```

Erros de validação acrescentam a lista de campos, todos de uma vez:

```json
{
  "status": 400,
  "mensagem": "Os dados enviados nao passaram na validacao.",
  "erros": [
    { "campo": "telefones[0].ddd", "mensagem": "O DDD deve conter exatamente 2 digitos" },
    { "campo": "endereco.cidade", "mensagem": "A cidade e obrigatoria" }
  ]
}
```

Sem token, ou com token inválido ou expirado, a resposta é `401`, com o header
`WWW-Authenticate: Bearer`:

```json
{
  "momento": "2026-11-19T16:44:11.070663739",
  "status": 401,
  "erro": "Unauthorized",
  "mensagem": "Autenticacao necessaria: envie o header Authorization com um token JWT valido no formato Bearer <token>",
  "caminho": "/usuario/usuarios"
}
```

Com token válido, mas de um perfil sem permissão, a resposta é `403`:

```json
{
  "momento": "2026-11-19T16:44:11.119676041",
  "status": 403,
  "erro": "Forbidden",
  "mensagem": "O perfil do usuario autenticado nao tem permissao para esta operacao",
  "caminho": "/usuario/usuarios"
}
```

Os microsserviços respondem no mesmo formato. Quando o erro vem do automanager (`401`,
`403` ou `404`), o microsserviço repassa o mesmo status e a mesma `mensagem`, com o
`caminho` dele:

```json
{
  "momento": "2026-12-06T18:00:07.3808137",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Empresa de id 999 nao foi encontrado",
  "caminho": "/empresa/999/clientes"
}
```

Parâmetro ausente ou inválido responde `400`, e o automanager fora do ar, `503`:

```json
{
  "momento": "2026-12-06T18:00:07.5378921",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "O parametro inicio e obrigatorio",
  "caminho": "/empresa/1/vendas"
}
```

### Validações e regras

| Campo ou operação | Regra |
|---|---|
| `usuario.nome` · `perfis` | obrigatórios no cadastro; ao menos um perfil |
| `usuario.perfis` | `ADMINISTRADOR`, `GERENTE`, `VENDEDOR`, `CLIENTE` ou `FORNECEDOR` |
| `usuario.dataNascimento` | se informada, deve estar no passado |
| `empresa.razaoSocial` | obrigatória no cadastro |
| `documento.tipo` · `dataEmissao` · `numero` | obrigatórios; a emissão não pode estar no futuro; `numero` é único no sistema |
| `telefone.ddd` | 2 dígitos |
| `telefone.numero` | 8 ou 9 dígitos |
| `email.endereco` | obrigatório, em formato de e-mail |
| `endereco.cidade` · `rua` · `numero` | obrigatórios |
| `endereco.codigoPostal` | se informado, 8 dígitos |
| `credencial.nomeUsuario` · `senha` | obrigatórios; `nomeUsuario` é único; senha de 6 a 72 caracteres, não pode ser só espaços |
| `credencial.senha` | gravada com BCrypt, inclusive na troca pelo `PUT`; nunca aparece nas respostas |
| Credencial de usuário já cadastrado | criar, alterar e excluir é só do administrador e do gerente; o vendedor só cadastra credencial junto do cliente novo |
| `credencial.codigo` | obrigatório, positivo e único |
| Login | só credencial de usuário e senha ativa; `inativo: true` bloqueia o login e invalida o token em uso; o login preenche `ultimoAcesso` |
| Token | assinado com HS512 (`jwt.secret`, ao menos 64 caracteres) e válido por 1 hora (`jwt.expiration`); leva os perfis do usuário na reivindicação `perfis` |
| Token nos microsserviços | o mesmo do automanager, conferido com o mesmo `jwt.secret` (assinatura e expiração) e repassado ao automanager em cada consulta |
| Rota inexistente sem token | 401 (a autenticação é verificada antes da rota) |
| `veiculo.tipo` · `modelo` · `placa` | obrigatórios; placa única, no formato `ABC1234` ou `ABC1D23` |
| `mercadoria.nome` · `fabricacao` · `quantidade` · `valor` | obrigatórios; fabricação não pode estar no futuro; quantidade e valor não podem ser negativos; quantidade de até 999999999 |
| `mercadoria.validade` | opcional; não pode ser anterior à fabricação |
| `servico.nome` · `valor` | obrigatórios; o valor não pode ser negativo |
| `valor` de mercadoria e serviço | até 8 dígitos inteiros e 2 decimais |
| `venda.identificacao` · `clienteId` · `funcionarioId` | obrigatórios; a identificação é única |
| Cliente da venda | deve ter o perfil `CLIENTE`; se estiver vinculado a uma empresa, deve ser a da venda |
| Funcionário da venda | deve ter o perfil `ADMINISTRADOR`, `GERENTE` ou `VENDEDOR` e estar vinculado à empresa da venda |
| Venda criada por vendedor | `funcionarioId` deve ser o do próprio vendedor |
| Veículo da venda | opcional; deve pertencer ao cliente da venda |
| Conteúdo da venda | ao menos uma mercadoria ou um serviço, sem repetição, todos da empresa da venda |
| `itens[].mercadoriaId` · `quantidade` | obrigatórios; a quantidade deve ser maior que zero e não pode superar o estoque |
| Fornecedor da mercadoria | deve ter o perfil `FORNECEDOR`; a mercadoria tem um fornecedor por vez |
| `PUT` de usuário e empresa | `endereco` exige que já exista um (para criar, use o `POST`); cada filho enviado precisa pertencer ao usuário ou à empresa |
| Exclusão de veículo, mercadoria ou serviço | recusada se aparecer em alguma venda |
| Retirada de perfil | `CLIENTE` não sai de quem tem vendas como cliente; quem tem vendas como funcionário mantém ao menos um perfil de funcionário; `FORNECEDOR` não sai de quem fornece mercadorias |
| Veículo no `PUT` de venda | `veiculoId` troca e `removerVeiculo: true` remove; os dois juntos são recusados |
| `mercadoria.quantidade` | estoque atual: muda com as vendas e pode ser reposto com `PUT /mercadoria/{id}` |
| Vendas simultâneas | o desconto é feito pelo banco, então duas vendas não levam a mesma unidade |
| Requisições simultâneas em conflito | a que perder a disputa responde 409 e pode ser repetida |
| Exclusão de usuário | recusada se for cliente ou funcionário em alguma venda |
| `dataCadastro` · `cadastro` · `criacao` | definidos pelo servidor, não aceitos na entrada |
| Listas nos corpos | `null` dentro de uma lista é recusado; a lista inteira como `null` vale como vazia, e no `PUT /venda/{id}` vale como não enviada |
| Tipos e perfis | aceitos somente pelo nome, nunca por número |
| `inicio` · `fim` (microsserviço de vendas) | obrigatórios, no formato `AAAA-MM-DD`; `inicio` não pode ser depois de `fim`; os dois dias entram no período, comparados com a data UTC do `cadastro` da venda |
| Mercadoria disponível para venda (microsserviço de mercadorias e serviços) | `quantidade` maior que zero |
| Veículo atendido (microsserviço de veículos) | aparece em pelo menos uma venda da empresa; cada veículo vem uma vez |

---

## Alterações da ATVV

| O que mudou | Onde |
|---|---|
| Microsserviço da lista de clientes por empresa | `microservicos/clientes` |
| Microsserviço da lista de funcionários por empresa | `microservicos/funcionarios` |
| Microsserviço das mercadorias e serviços disponíveis para venda | `microservicos/mercadorias-servicos` |
| Microsserviço dos serviços e peças vendidos em um período | `microservicos/vendas` |
| Microsserviço dos veículos atendidos | `microservicos/veiculos` |
| Em cada microsserviço: validação do JWT, perfis exigidos, consulta ao automanager e erros em JSON | `jwt`, `filtros`, `configuracao`, `comunicacao`, `excecoes` de cada projeto |
| Data de cadastro do serviço | `Servico`, `ServicoDto`, `ServicoConversor`, `ServicoServico`, `CargaInicial` |
| Perfis dentro do token | `GeradorJwt`, `ProvedorJwt`, `UserDetailsImpl`, `AutenticacaoServico` |
| Teste do login ajustado à nova assinatura do token | `AutenticacaoServicoTest` |
| Projeto Compose próprio, imagem `3.0` do automanager, os cinco microsserviços e o segredo do JWT compartilhado | `docker-compose.yml` |
| Microsserviços fora do contexto de build do automanager | `.dockerignore` |
