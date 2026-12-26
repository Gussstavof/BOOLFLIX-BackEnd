# BOOLFLIX-BACKEND

## Stack
- Java 21
- Spring Framework
- MongoDB
- Docker
- JUnit
- Maven

## Configurações do Projeto

Defina `JWT_KEY` no ambiente ou, para o Docker Compose, em um arquivo `.env` na raiz do projeto. Use uma chave aleatória para assinar os tokens e mantenha esse valor em segredo.

As variáveis opcionais são `JWT_EXPIRATION` (validade em milissegundos, padrão de 24 horas) e `DB_URI` (URI do MongoDB). Por padrão, a API usa o banco `boolflix` em `localhost:27017` na execução local e em `database:27017` no Compose.

## Comandos

Para executar os testes com Java 21, use
```bash
./mvnw clean verify
```

Para iniciar a API, o MongoDB e o Mongo Express, execute
```bash
docker compose up --build
```

A API fica disponível em http://localhost:8085 e o Mongo Express em http://localhost:8081.

## Documentação das Rotas:

A documentação das rotas está disponível em Swagger UI.

Para efetuar solicitações aos endpoints, siga as instruções abaixo:

Crie um usuário através do endpoint "/authentication/signup".

Para criar um usuário com privilégios de administrador, cadastre um endereço de e-mail que contenha a palavra "adm".
Se você já possui um usuário registrado, é possível utilizar o endpoint "/authentication" diretamente.

Se a requisição estiver corretamente formatada, ambos os endpoints retornarão um token de acesso.

Para aplicar esse token, localize o campo "Authorize" no canto superior direito da página de documentação Swagger e insira o token gerado.

Dessa forma, você estará pronto para utilizar os endpoints com as devidas credenciais de acesso.
