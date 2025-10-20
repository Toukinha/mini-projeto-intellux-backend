# Intellux – Market Intelligence (Full-stack Demo)

Aplicação full-stack para **pesquisa de concorrentes** e **tendências de mercado**, usando **Kotlin + Spring Boot** no back-end, **Next.js + Tailwind + shadcn/ui** no front e **OpenAI (Responses API / GPT-5-mini)** para geração das análises.
Os resultados são **persistidos em PostgreSQL (Neon)** como JSONB e podem ser listados na tela de **Relatórios**.

---

## ⚙️ Tecnologias

**Back-end**

* Kotlin 1.9+ / Spring Boot 3.5
* Spring Web, Spring Data JPA (Hibernate 6), Validation
* Flyway (migrações)
* PostgreSQL 16 (Neon) – JSONB
* Jackson (serialização)
* `spring-dotenv` (carregar `.env`)
* OpenAI API via `RestTemplate` (endpoint `/v1/responses`)
* CORS configurado para `http://localhost:3000`

**Front-end**

* Next.js (App Router) + TypeScript
* Tailwind CSS
* **shadcn/ui** (Radix) – `button`, `card`, `select`, `badge`, `tabs`, `alert`, `sheet`, `skeleton`…
* Ícones: Carbon (`@carbon/icons-react`)
* Layout responsivo com **Header** (menu mobile em Sheet) e **Sidebar**

---


## 🚀 Como rodar (desenvolvimento)

### 0) Pré-requisitos

* **JDK 21+**
* **Gradle 8+** (ou wrapper)
* **Node 20+** e **npm** 
* Chave **OpenAI API** com acesso ao modelo `gpt-5-mini`

---

### 1) Back-end


#### 1.1 Variáveis de ambiente com `.env`

Crie **`backend/.env`**:

```
ALLOWED_ORIGINS=http://localhost:3000
DB_USER=default
DB_PASSWORD=<senha_neon>
OPENAI_API_KEY=sk-...
```
#### 1.2 Rodar

```bash
cd backend
./gradlew bootRun
```

Servidor em `http://localhost:8080`.

---

### 2) Front-end

#### 2.1 Instalar deps

```bash
cd frontend
npm install
```

#### 2.2 Rodar Dev

```bash
npm run dev
```

Abrir `http://localhost:3000`.

---

## 🧠 O que o projeto faz

### 1) **Concorrentes**

* Rota **POST** `/market/competitors?country=BR&maxResults=3`
* Corpo:

```json
{
  "company": "Intellux",
  "industry": "Martech / automação",
  "language": "pt-BR"
}
```

* **Use case** monta um **prompt estruturado**, chama o **OpenAI (/v1/responses)** e **persiste** o resultado como JSONB.
* Front mostra **cards** com nome, site, segmento, “por que é concorrente”, fontes e **score de similaridade**.

### 2) **Tendências**

* Rota **POST** `/market/trends?country=BR&maxResults=5`
* Corpo:

```json
{
  "topic": "Automação de marketing para PMEs",
  "timeframe": "last_90d",
  "language": "pt-BR"
}
```

* Retorna lista de tendências com **relevanceScore** e fontes.

### 3) **Relatórios (histórico)**

* Rota **GET** `/market?type=COMPETITORS|TRENDS&subject=<texto>&country=BR&language=pt-BR&order=asc|desc`
* Lista os registros **persistidos** (JSON) com filtros.

---


### Consulta dinâmica (JPQL)

```kotlin
val sb = StringBuilder("SELECT mr FROM MarketReportEntity mr")
val where = mutableListOf<String>()
if (type != null) where += "mr.type = :type"
if (!subject.isNullOrBlank()) where += "LOWER(mr.subject) LIKE LOWER(:subject)"
if (!country.isNullOrBlank()) where += "mr.country = :country"
if (!language.isNullOrBlank()) where += "mr.language = :language"
if (where.isNotEmpty()) sb.append(" WHERE ").append(where.joinToString(" AND "))
sb.append(" ORDER BY mr.createdAt $dir, mr.id $dir")
```

---

## 🧩 OpenAI – notas importantes

* **Endpoint** usado: `POST https://api.openai.com/v1/responses`
* **Modelo**: `gpt-5-mini`
* **Web Search - tool choice auto:**
  O back-end define se sera necessario usar web search ou não com base no prompt e no `tool choice auto`

---

## 📌 Scripts úteis

**Back**

```bash
./gradlew bootRun
```

**Front**

```bash
npm run dev
```

---

## 🖼️ UI (resumo)

* **Header**: logo (arquivo em `frontend/public/intellux-mark.png`) + botão de menu (mobile) abrindo **Sheet** com as mesmas rotas da Sidebar.
* **Sidebar**: navegação do app (Concorrentes, Tendências, Relatórios).
* **Competitors/Trends**: formulários com `shadcn/ui` resultados em **Cards** com badges, tabs, skeletons.
* **Reports**: filtros (subject, type, order) e listagem dos relatórios persistidos renderizando os componentes de relatório.

---

## ✅ Roadmap (ideias)

* Paginação na listagem de relatórios
* Comparativo lado-a-lado entre concorrentes
* Exportar relatório (PDF/CSV)

---
