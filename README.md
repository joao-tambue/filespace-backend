# Filespace API

API de armazenamento de arquivos a longo prazo (imagens, vídeos e PDFs), com Spring Boot 4,
Neon Postgres (metadados) e Neon Object Storage (os bytes dos arquivos).

## Arquitetura

Organizada **por feature**: cada pasta reúne o controller, o serviço, as entidades e os DTOs do seu domínio.

```
com.filespace
├── auth/        registo, login, refresh (com rotação), logout, /me
├── user/        entidade User + repositório
├── file/        upload, listagem, download, link temporário, remoção
├── storage/     ObjectStorage (interface) + S3ObjectStorage (Neon Object Storage)
├── security/    JWT, cookies HttpOnly, filtro de autenticação, Spring Security
├── config/      leitura do .env e conversão do DATABASE_URL do Neon para JDBC
└── shared/      exceções da API (RFC 7807 / ProblemDetail) e paginação
```

Decisões principais:

- **Os bytes ficam no Object Storage, não no Postgres.** A tabela `stored_files` guarda só a chave
  do objeto, o tipo, o tamanho e um **SHA-256** (para verificar a integridade a longo prazo).
- **O tipo do arquivo é detetado pelo conteúdo** (Apache Tika, magic bytes). A extensão e o
  `Content-Type` enviados pelo cliente são ignorados: um `.exe` renomeado para `.jpg` é rejeitado.
- **O upload é feito em streaming** até ao storage, sem carregar o arquivo inteiro em memória e
  sem prender uma ligação à base de dados durante a transferência.
- **Autenticação com JWT em cookies `HttpOnly`**: `access_token` (15 min) e `refresh_token`
  (7 dias, enviado apenas para `/api/auth`). Os refresh tokens são de uso único e guardados só como
  hash. Se um token já usado voltar a aparecer, todas as sessões do utilizador são revogadas.
  O header `Authorization: Bearer` também é aceite (útil para scripts e apps móveis).
- **Postgres do Neon**: a aplicação usa a ligação com pooler (`DATABASE_URL`) e o Flyway usa a
  ligação direta (`DATABASE_URL_UNPOOLED`), como o Neon recomenda para migrações.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/register` | Cria a conta e inicia a sessão (cookies) |
| POST | `/api/auth/login` | Inicia a sessão |
| POST | `/api/auth/refresh` | Troca o refresh token por um novo par |
| POST | `/api/auth/logout` | Revoga o refresh token e apaga os cookies |
| GET | `/api/auth/me` | Utilizador autenticado |
| POST | `/api/files` | Upload (`multipart/form-data`, campo `file`) |
| GET | `/api/files?category=IMAGE&page=0&size=20` | Lista paginada (`IMAGE`, `VIDEO`, `DOCUMENT`) |
| GET | `/api/files/{id}` | Metadados |
| GET | `/api/files/{id}/content[?download=true]` | Conteúdo, através da API |
| GET | `/api/files/{id}/download-url` | Link temporário direto ao storage (recomendado para vídeos: suporta seeking) |
| DELETE | `/api/files/{id}` | Remove o arquivo |

Documentação interativa: `http://localhost:8080/swagger-ui.html`.
Os erros seguem sempre o formato `ProblemDetail` (`status`, `title`, `detail`, e `errors` na validação).

Formatos aceites: JPEG, PNG, GIF, WebP · MP4, MOV, WebM, MKV · PDF. Tamanho máximo: `MAX_UPLOAD_SIZE` (1 GB por omissão).

## Executar localmente

Requisitos: JDK 25+ e o Neon CLI (`npm i -g neon`).

```bash
neon env pull
cat <<'EOF' >> .env
JWT_SECRET=<openssl rand -base64 48>
COOKIE_SECURE=false
EOF
./mvnw spring-boot:run
```

A aplicação lê `.env` e `.env.local` do diretório atual; variáveis de ambiente reais têm sempre prioridade.
As migrações (Flyway, `src/main/resources/db/migration`) correm no arranque.

```bash
./mvnw verify                     # compila e corre os testes
```

## Produção

- Definir as variáveis do `.env.example` no ambiente (não usar ficheiros `.env`).
- Manter `COOKIE_SECURE=true` e servir por HTTPS.
- `CORS_ALLOWED_ORIGINS` com o domínio do frontend. Se o frontend estiver noutro *site*
  (não apenas noutro subdomínio), será preciso `COOKIE_SAME_SITE=None` e proteção CSRF.
