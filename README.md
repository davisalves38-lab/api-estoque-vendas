# API de Estoque e Vendas

API REST para controle de estoque e vendas de uma loja, com cadastro de produtos e categorias, registro de vendas com baixa automática no estoque, cálculo de faturamento e lucro, e autenticação com perfis de acesso.

Desenvolvida com **Java 21**, **Spring Boot**, **MySQL** e **Docker**.

## Funcionalidades

- Cadastro, consulta, edição e exclusão de **produtos** e **categorias**
- Registro de **vendas** com vários itens, que:
    - dá baixa no estoque de cada produto automaticamente
    - impede vender mais do que há em estoque
    - calcula o valor total e o lucro da venda
    - é executado em uma **transação**: se qualquer item falhar, nada é salvo
- Histórico de preço: cada item de venda guarda o preço e o custo do momento da venda, então alterações futuras de preço não mudam vendas antigas
- **Autenticação com JWT** e dois perfis de acesso: `ADMIN` e `VENDEDOR`
- Senhas armazenadas com **BCrypt**
- Validação de dados de entrada e **respostas de erro padronizadas** em português
- **Documentação interativa** com Swagger
- **Testes automatizados** com JUnit e Mockito

## Tecnologias

| Categoria | Tecnologias |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation, Security) |
| Banco de dados | MySQL 8.4 (H2 em memória nos testes) |
| Segurança | Spring Security, JWT (java-jwt), BCrypt |
| Documentação | springdoc-openapi (Swagger UI) |
| Testes | JUnit, Mockito, AssertJ |
| Infraestrutura | Docker, Docker Compose, Maven |

## Como executar

### Com Docker (recomendado)

Só é preciso ter o [Docker](https://www.docker.com/products/docker-desktop/) instalado. Não é necessário instalar Java nem MySQL.

1. Clone o repositório:

   ```bash
   git clone https://github.com/davisalves38-lab/api-estoque-vendas.git
   cd api-estoque-vendas
   ```

2. Crie o arquivo `.env` a partir do exemplo e preencha as senhas:

   ```bash
   cp .env.example .env
   ```

   No Windows (PowerShell): `copy .env.example .env`

   | Variável | Descrição |
      |---|---|
   | `DB_PASSWORD` | Senha do usuário `root` do MySQL |
   | `ADMIN_PASSWORD` | Senha do usuário `admin`, criado automaticamente na primeira execução |
   | `JWT_SECRET` | Chave usada para assinar os tokens. Use um texto longo e aleatório |

3. Suba a aplicação e o banco:

   ```bash
   docker compose up --build
   ```

   O build compila o projeto e executa todos os testes antes de gerar a imagem.

4. Acesse a documentação em **http://localhost:8080/swagger-ui.html**

Para parar: `docker compose down`. Os dados do banco ficam salvos em um volume do Docker e continuam disponíveis na próxima execução.

### Localmente, sem Docker

Requisitos: Java 21 e MySQL 8 rodando na porta 3306.

1. Crie o banco:

   ```sql
   CREATE DATABASE api_estoque;
   ```

2. Defina as variáveis de ambiente `DB_PASSWORD`, `ADMIN_PASSWORD` e `JWT_SECRET`.
3. Execute:

   ```bash
   ./mvnw spring-boot:run
   ```

## Como usar

1. Faça login em `POST /auth/login` com o usuário `admin` e a senha definida em `ADMIN_PASSWORD`:

   ```json
   {
     "login": "admin",
     "senha": "sua_senha"
   }
   ```

2. Copie o token da resposta e envie-o nas próximas requisições, no cabeçalho:

   ```
   Authorization: Bearer <token>
   ```

   No Swagger, basta clicar em **Authorize** e colar o token. Ele é válido por 2 horas.

### Exemplo: registrar uma venda

`POST /vendas`

```json
{
  "itens": [
    { "produtoId": 1, "quantidade": 2 },
    { "produtoId": 2, "quantidade": 3 }
  ]
}
```

Resposta (`201 Created`):

```json
{
  "id": 1,
  "dataHora": "2026-12-05T14:30:18",
  "valorTotal": 79.77,
  "lucroTotal": 23.27,
  "itens": [
    { "produtoId": 1, "nomeProduto": "Arroz Tipo 1 5kg", "quantidade": 2, "precoUnitario": 24.90, "subTotal": 49.80 },
    { "produtoId": 2, "nomeProduto": "Refrigerante Cola 2L", "quantidade": 3, "precoUnitario": 9.99, "subTotal": 29.97 }
  ]
}
```

## Endpoints e permissões

| Método | Rota | Descrição | Acesso |
|---|---|---|---|
| POST | `/auth/login` | Login e geração do token | Público |
| GET | `/produtos`, `/produtos/{id}` | Listar e buscar produtos | Usuário logado |
| POST, PUT, DELETE | `/produtos`, `/produtos/{id}` | Cadastrar, editar e excluir produtos | ADMIN |
| GET | `/categorias`, `/categorias/{id}` | Listar e buscar categorias | Usuário logado |
| POST, PUT, DELETE | `/categorias`, `/categorias/{id}` | Cadastrar, editar e excluir categorias | ADMIN |
| GET, POST | `/vendas`, `/vendas/{id}` | Listar, buscar e registrar vendas | ADMIN e VENDEDOR |
| GET, POST | `/usuarios` | Listar e cadastrar usuários | ADMIN |

Vendas não podem ser editadas nem excluídas, para preservar o histórico de estoque e faturamento.

## Respostas de erro

Todos os erros seguem o mesmo formato:

```json
{
  "status": 400,
  "mensagem": "Existem campos inválidos na requisição",
  "dataHora": "2026-12-05T14:30:18",
  "campos": [
    { "campo": "precoVenda", "mensagem": "O preço de venda deve ser maior que zero" }
  ]
}
```

| Status | Quando acontece |
|---|---|
| 400 | Dados inválidos ou regra de negócio violada (ex.: estoque insuficiente) |
| 401 | Token ausente, inválido ou expirado, ou login incorreto |
| 403 | Usuário sem permissão para a operação |
| 404 | Recurso ou rota não encontrados |

## Testes

```bash
./mvnw test
```

Os testes unitários cobrem as regras de negócio de vendas e produtos (cálculo de total e lucro, estoque insuficiente, preço de venda menor que o custo, recursos inexistentes). Os testes usam um banco H2 em memória e não dependem de MySQL nem de variáveis de ambiente.

## Estrutura do projeto

```
src/main/java/com/davidbrito/api_estoque
├── config        # Segurança, filtro JWT, Swagger e dados iniciais
├── controller    # Rotas da API
├── dto           # Objetos de entrada e saída
├── entity        # Entidades JPA
├── exception     # Exceções e tratamento global de erros
├── repository    # Acesso ao banco de dados
└── service       # Regras de negócio
```

## Próximos passos

- [ ] Cancelamento de vendas com devolução ao estoque
- [ ] Paginação e filtros nas listagens
- [ ] Migrações de banco com Flyway
- [ ] Testes de integração
- [ ] Deploy em nuvem

## Autor

**David Brito**, estudante de Análise e Desenvolvimento de Sistemas no Senac.

[LinkedIn](https://www.linkedin.com/in/david-brito-b5b291312) · [GitHub](https://github.com/davisalves38-lab)