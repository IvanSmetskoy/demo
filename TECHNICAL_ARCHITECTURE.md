# Техническая архитектура: AI Knowledge Assistant Platform

**Версия:** 1.0
**Дата:** 2025-11-12
**Статус:** Проектирование

---

## Содержание
- [Обзор системы](#обзор-системы)
- [Архитектурные принципы](#архитектурные-принципы)
- [Компоненты системы](#компоненты-системы)
- [Технологический стек](#технологический-стек)
- [Архитектура RAG](#архитектура-rag)
- [Масштабируемость](#масштабируемость)
- [Безопасность](#безопасность)
- [Развертывание](#развертывание)

---

## Обзор системы

### High-Level архитектура

```
┌─────────────────────────────────────────────────────────────┐
│                      Client Applications                     │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │ Web App  │  │ Mobile   │  │  Widget  │  │   API    │   │
│  │ (React)  │  │   Apps   │  │  Embed   │  │  Clients │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘   │
└────────────────────────┬────────────────────────────────────┘
                         │
                    ┌────▼────┐
                    │   CDN   │ (Static Assets)
                    └────┬────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                      API Gateway                             │
│              (Rate Limiting, Auth, Routing)                  │
└────────────────────────┬────────────────────────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
┌───────▼──────┐  ┌──────▼──────┐  ┌─────▼──────┐
│   Backend    │  │   RAG       │  │  Document  │
│   Services   │  │   Engine    │  │ Processing │
│   (FastAPI)  │  │ (LangChain) │  │  Pipeline  │
└───────┬──────┘  └──────┬──────┘  └─────┬──────┘
        │                │                │
┌───────▼────────────────▼────────────────▼────────┐
│              Data & Storage Layer                 │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐         │
│  │PostgreSQL│ │  Vector  │ │  Redis   │         │
│  │   (DB)   │ │   DB     │ │ (Cache)  │         │
│  └──────────┘ └──────────┘ └──────────┘         │
└───────────────────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              External Services                               │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐      │
│  │  OpenAI  │ │ Anthropic│ │   S3     │ │   Auth   │      │
│  │   API    │ │   API    │ │ (Files)  │ │ (Auth0)  │      │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘      │
└─────────────────────────────────────────────────────────────┘
```

---

## Архитектурные принципы

### 1. Модульность
- Микросервисная архитектура (начинаем с монолита, готовы к разделению)
- Слабая связанность компонентов
- Независимое развертывание модулей

### 2. Масштабируемость
- Horizontal scaling для API и workers
- Stateless сервисы
- Асинхронная обработка тяжелых задач

### 3. Надежность
- Graceful degradation
- Circuit breakers
- Retry mechanisms с exponential backoff

### 4. Безопасность
- Zero-trust архитектура
- Encryption at rest и in transit
- Multi-tenancy isolation

### 5. Observability
- Structured logging
- Distributed tracing
- Real-time monitoring

---

## Компоненты системы

### 1. Frontend Layer

#### Web Application (React + Next.js)
```typescript
// Структура приложения
/app
  /dashboard          // Главная панель
  /knowledge-base     // Управление документами
  /chat               // Интерфейс чата
  /analytics          // Аналитика
  /settings           // Настройки
  /integrations       // Интеграции

/components
  /chat
    - MessageList
    - MessageInput
    - SourceCitation
  /knowledge
    - DocumentUploader
    - DocumentList
    - IndexingStatus
  /shared
    - Layout
    - Sidebar
    - Header
```

**Ключевые фичи:**
- Server-side rendering для SEO
- Real-time updates через WebSocket
- Optimistic UI updates
- Progressive Web App (PWA)

#### Mobile Applications (React Native)
- Кроссплатформенное решение (iOS + Android)
- Shared codebase с web
- Push notifications
- Offline mode (кэширование ответов)

### 2. API Gateway

**Технология:** Kong / AWS API Gateway / Nginx

**Функции:**
- Rate limiting (по тарифу)
- Authentication & Authorization
- Request routing
- API versioning
- CORS handling
- Request/Response transformation
- Analytics & Logging

**Rate Limits:**
```yaml
# Пример конфигурации
free_tier:
  requests_per_minute: 10
  requests_per_day: 100

starter_plan:
  requests_per_minute: 50
  requests_per_day: 2000

business_plan:
  requests_per_minute: 200
  requests_per_day: 20000
```

### 3. Backend Services

#### Core API (FastAPI)

```python
# Структура проекта
/app
  /api
    /v1
      /auth          # Аутентификация
      /users         # Управление пользователями
      /organizations # Организации
      /chat          # Чат эндпоинты
      /documents     # Управление документами
      /knowledge     # База знаний
      /integrations  # Интеграции
      /analytics     # Аналитика
      /admin         # Админ панель

  /core
    /auth.py         # JWT, OAuth логика
    /security.py     # Security utilities
    /config.py       # Конфигурация
    /database.py     # DB connection

  /models
    /user.py
    /organization.py
    /document.py
    /conversation.py
    /message.py

  /services
    /document_service.py
    /chat_service.py
    /analytics_service.py
    /rag_service.py

  /tasks
    /document_processing.py  # Celery tasks
    /indexing.py
    /analytics.py
```

**Ключевые API эндпоинты:**

```python
# Authentication
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh
POST   /api/v1/auth/logout

# Documents
POST   /api/v1/documents/upload
GET    /api/v1/documents
GET    /api/v1/documents/{id}
DELETE /api/v1/documents/{id}
POST   /api/v1/documents/{id}/reindex

# Knowledge Base
GET    /api/v1/knowledge/stats
POST   /api/v1/knowledge/search
GET    /api/v1/knowledge/gaps

# Chat
POST   /api/v1/chat/message        # Синхронный
POST   /api/v1/chat/stream         # Streaming
GET    /api/v1/chat/conversations
GET    /api/v1/chat/conversations/{id}

# Analytics
GET    /api/v1/analytics/usage
GET    /api/v1/analytics/popular-questions
GET    /api/v1/analytics/knowledge-gaps
```

#### RAG Engine

**Технология:** LangChain + LlamaIndex

```python
# Архитектура RAG Pipeline
class RAGPipeline:
    """
    1. Query Understanding
    2. Retrieval
    3. Reranking
    4. Context Assembly
    5. Generation
    6. Citation Extraction
    """

    def __init__(self):
        self.query_rewriter = QueryRewriter()
        self.retriever = HybridRetriever()
        self.reranker = CrossEncoderReranker()
        self.llm = LLMClient()
        self.citation_extractor = CitationExtractor()

    async def process_query(self, query: str, context: dict):
        # 1. Перефразируем запрос для лучшего поиска
        refined_queries = await self.query_rewriter.rewrite(query)

        # 2. Поиск релевантных документов
        documents = await self.retriever.retrieve(
            queries=refined_queries,
            filters=context.get('filters'),
            top_k=20
        )

        # 3. Reranking для повышения точности
        ranked_docs = await self.reranker.rerank(
            query=query,
            documents=documents,
            top_k=5
        )

        # 4. Формируем контекст для LLM
        context = self._assemble_context(ranked_docs)

        # 5. Генерация ответа
        response = await self.llm.generate(
            query=query,
            context=context,
            stream=True
        )

        # 6. Извлекаем цитаты
        citations = self.citation_extractor.extract(
            response=response,
            source_docs=ranked_docs
        )

        return {
            'answer': response,
            'citations': citations,
            'sources': ranked_docs
        }
```

#### Document Processing Pipeline

```python
# Асинхронная обработка документов
class DocumentProcessor:
    """
    1. File Upload → S3
    2. Text Extraction
    3. Chunking
    4. Embedding Generation
    5. Vector DB Indexing
    6. Metadata Storage
    """

    async def process_document(self, document_id: str):
        # 1. Получаем файл из S3
        file = await self.storage.get_file(document_id)

        # 2. Извлекаем текст (зависит от формата)
        text = await self.text_extractor.extract(file)

        # 3. Разбиваем на чанки
        chunks = await self.chunker.chunk(
            text=text,
            strategy='recursive',  # semantic, fixed, sentence
            chunk_size=512,
            overlap=50
        )

        # 4. Генерируем эмбеддинги
        embeddings = await self.embedder.embed(chunks)

        # 5. Индексируем в Vector DB
        await self.vector_db.index(
            document_id=document_id,
            chunks=chunks,
            embeddings=embeddings,
            metadata=file.metadata
        )

        # 6. Обновляем статус
        await self.db.update_document_status(
            document_id=document_id,
            status='indexed'
        )
```

**Поддерживаемые форматы:**
- PDF → PyMuPDF / pdfplumber
- DOCX → python-docx
- Excel → openpyxl / pandas
- PPTX → python-pptx
- HTML → BeautifulSoup
- Images → OCR (Tesseract / AWS Textract)
- Markdown → mistune
- JSON / CSV → pandas

### 4. Data & Storage Layer

#### PostgreSQL Schema

```sql
-- Organizations (Multi-tenancy)
CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL,
    plan_type VARCHAR(50) NOT NULL,  -- free, starter, business, enterprise
    created_at TIMESTAMP DEFAULT NOW(),
    settings JSONB
);

-- Users
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id),
    email VARCHAR(255) UNIQUE NOT NULL,
    hashed_password VARCHAR(255),
    full_name VARCHAR(255),
    role VARCHAR(50) NOT NULL,  -- admin, member, viewer
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Documents
CREATE TABLE documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id),
    uploaded_by UUID REFERENCES users(id),
    filename VARCHAR(500) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,  -- uploading, processing, indexed, failed
    chunk_count INT,
    indexed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    metadata JSONB
);

-- Conversations
CREATE TABLE conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id),
    user_id UUID REFERENCES users(id),
    title VARCHAR(500),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Messages
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID REFERENCES conversations(id),
    role VARCHAR(50) NOT NULL,  -- user, assistant
    content TEXT NOT NULL,
    citations JSONB,  -- [{doc_id, page, chunk_id, score}]
    metadata JSONB,   -- {model, tokens, latency}
    created_at TIMESTAMP DEFAULT NOW()
);

-- Analytics Events
CREATE TABLE analytics_events (
    id BIGSERIAL PRIMARY KEY,
    organization_id UUID REFERENCES organizations(id),
    user_id UUID REFERENCES users(id),
    event_type VARCHAR(100) NOT NULL,
    event_data JSONB,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_documents_org ON documents(organization_id);
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_conversations_org_user ON conversations(organization_id, user_id);
CREATE INDEX idx_messages_conversation ON messages(conversation_id);
CREATE INDEX idx_analytics_org_type ON analytics_events(organization_id, event_type);
CREATE INDEX idx_analytics_created ON analytics_events(created_at);
```

#### Vector Database

**Выбор:** Qdrant (самохостинг) или Pinecone (managed)

**Структура индекса:**
```python
# Qdrant collection schema
{
    "vectors": {
        "size": 1536,  # OpenAI ada-002
        "distance": "Cosine"
    },
    "payload_schema": {
        "document_id": "keyword",
        "organization_id": "keyword",
        "chunk_id": "integer",
        "text": "text",
        "page_number": "integer",
        "metadata": "object"
    }
}
```

**Hybrid Search Implementation:**
```python
async def hybrid_search(
    query: str,
    organization_id: str,
    top_k: int = 20
) -> List[Document]:
    # 1. Vector search
    query_embedding = await embedder.embed(query)
    vector_results = await vector_db.search(
        vector=query_embedding,
        filter={"organization_id": organization_id},
        limit=top_k
    )

    # 2. Full-text search (PostgreSQL или Elasticsearch)
    fulltext_results = await fulltext_search(
        query=query,
        organization_id=organization_id,
        limit=top_k
    )

    # 3. Reciprocal Rank Fusion
    combined = reciprocal_rank_fusion(
        vector_results,
        fulltext_results,
        k=60
    )

    return combined[:top_k]
```

#### Redis (Cache & Queue)

**Use cases:**
- Session storage
- API rate limiting
- Response caching
- Real-time presence
- Celery broker

```python
# Caching strategy
@cache(
    key="chat:response:{organization_id}:{query_hash}",
    ttl=3600  # 1 hour
)
async def get_chat_response(query, organization_id):
    # Expensive RAG operation
    pass

# Rate limiting
@rate_limit(
    key="user:{user_id}",
    limit=50,  # requests
    period=60  # seconds
)
async def chat_endpoint():
    pass
```

#### Object Storage (S3)

**Bucket structure:**
```
s3://app-documents/
  /{organization_id}/
    /documents/
      /{document_id}/
        /original/file.pdf
        /processed/file.txt
        /thumbnails/preview.jpg
```

### 5. Background Workers

**Технология:** Celery + Redis

```python
# Task definitions
from celery import Celery

app = Celery('tasks', broker='redis://localhost:6379')

@app.task(bind=True, max_retries=3)
def process_document(self, document_id: str):
    try:
        processor = DocumentProcessor()
        processor.process_document(document_id)
    except Exception as exc:
        raise self.retry(exc=exc, countdown=60)

@app.task
def generate_analytics_report(organization_id: str, period: str):
    # Периодическая генерация отчетов
    pass

@app.task
def cleanup_old_conversations(days: int = 90):
    # Архивирование старых данных
    pass
```

**Очереди:**
- `high_priority`: Real-time задачи
- `default`: Обработка документов
- `low_priority`: Аналитика, отчеты

---

## Технологический стек

### Backend
```yaml
Language: Python 3.11+
Framework: FastAPI 0.104+
Async: asyncio, httpx
ORM: SQLAlchemy 2.0 (async)
Migrations: Alembic
Validation: Pydantic v2
Task Queue: Celery 5.3+
Cache: Redis 7+
```

### AI/ML
```yaml
RAG Framework: LangChain 0.1+ / LlamaIndex 0.9+
Embeddings:
  - OpenAI text-embedding-3-small (primary)
  - Cohere embed-multilingual-v3 (backup)
LLM Providers:
  - OpenAI (GPT-4o, GPT-4-turbo)
  - Anthropic (Claude 3.5 Sonnet)
  - Google (Gemini Pro)
Vector DB: Qdrant 1.7+ / Pinecone
```

### Frontend
```yaml
Framework: Next.js 14+ (App Router)
Language: TypeScript 5+
UI Library: React 18+
Styling: Tailwind CSS 3+
State: Zustand / TanStack Query
Forms: React Hook Form + Zod
Charts: Recharts / Chart.js
WebSocket: Socket.io-client
```

### Infrastructure
```yaml
Cloud: AWS (primary) / GCP (backup)
Container: Docker + Docker Compose
Orchestration: Kubernetes (EKS)
CI/CD: GitHub Actions
Monitoring: Datadog / Grafana + Prometheus
Logging: ELK Stack (Elasticsearch + Logstash + Kibana)
Tracing: Jaeger / OpenTelemetry
```

### Security
```yaml
Auth: Auth0 / Supabase Auth
Secrets: AWS Secrets Manager
Encryption: AES-256-GCM
TLS: Certificate Manager (ACM)
WAF: AWS WAF / Cloudflare
```

---

## Архитектура RAG (подробно)

### 1. Query Processing Pipeline

```python
class QueryProcessor:
    async def process(self, query: str) -> ProcessedQuery:
        # 1. Классификация намерения
        intent = await self.intent_classifier.classify(query)

        # 2. Entity extraction
        entities = await self.ner.extract(query)

        # 3. Query expansion (synonyms, related terms)
        expanded = await self.expander.expand(query)

        # 4. Query rewriting для лучшего поиска
        rewritten = await self.rewriter.rewrite(query, intent)

        return ProcessedQuery(
            original=query,
            intent=intent,
            entities=entities,
            expanded=expanded,
            rewritten=rewritten
        )
```

### 2. Retrieval Strategy

```python
class HybridRetriever:
    async def retrieve(self, query: ProcessedQuery) -> List[Chunk]:
        # Multi-strategy retrieval
        results = await asyncio.gather(
            self.vector_search(query),      # Semantic search
            self.keyword_search(query),     # BM25
            self.graph_search(query),       # Knowledge graph (будущее)
        )

        # Fusion & deduplication
        combined = self.fusion_algorithm(results)

        return combined
```

### 3. Reranking

```python
class CrossEncoderReranker:
    def __init__(self):
        self.model = CrossEncoder('ms-marco-MiniLM-L-12-v2')

    def rerank(self, query: str, documents: List[Chunk]) -> List[Chunk]:
        # Compute relevance scores
        pairs = [(query, doc.text) for doc in documents]
        scores = self.model.predict(pairs)

        # Sort by score
        ranked = sorted(
            zip(documents, scores),
            key=lambda x: x[1],
            reverse=True
        )

        return [doc for doc, score in ranked]
```

### 4. Context Assembly

```python
class ContextAssembler:
    def assemble(
        self,
        query: str,
        chunks: List[Chunk],
        max_tokens: int = 8000
    ) -> str:
        """
        Собираем контекст для LLM с учетом:
        - Token budget
        - Релевантность
        - Разнообразие источников
        - Хронологический порядок (для версионирования)
        """

        context_parts = []
        total_tokens = 0

        for chunk in chunks:
            chunk_tokens = count_tokens(chunk.text)

            if total_tokens + chunk_tokens > max_tokens:
                break

            context_parts.append(
                f"[Source: {chunk.document_name}, Page: {chunk.page}]\n"
                f"{chunk.text}\n"
            )
            total_tokens += chunk_tokens

        return "\n".join(context_parts)
```

### 5. Prompt Engineering

```python
SYSTEM_PROMPT = """You are a helpful AI assistant for {company_name}.
Answer questions based on the provided context from internal documents.

Guidelines:
- Only use information from the provided sources
- Cite sources with [Source: filename, Page: X]
- If information is not in the sources, say so clearly
- Be concise and professional
- Use the company's tone: {tone}
"""

USER_PROMPT = """Context:
{context}

Question: {question}

Instructions:
- Provide a clear, accurate answer
- Include citations in format [Source: filename, Page: X]
- If multiple sources are relevant, mention all of them
"""
```

### 6. Citation Extraction

```python
class CitationExtractor:
    def extract(self, response: str, sources: List[Chunk]) -> List[Citation]:
        """
        Извлекаем цитаты из ответа и связываем с источниками
        """
        citations = []

        # Regex для поиска паттерна [Source: ..., Page: ...]
        pattern = r'\[Source: (.+?), Page: (\d+)\]'
        matches = re.finditer(pattern, response)

        for match in matches:
            doc_name = match.group(1)
            page = int(match.group(2))

            # Находим соответствующий chunk
            source_chunk = self._find_chunk(sources, doc_name, page)

            if source_chunk:
                citations.append(Citation(
                    document_id=source_chunk.document_id,
                    document_name=doc_name,
                    page=page,
                    chunk_id=source_chunk.id,
                    relevance_score=source_chunk.score
                ))

        return citations
```

---

## Масштабируемость

### Horizontal Scaling

```yaml
# Kubernetes deployment example
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api-backend
spec:
  replicas: 3  # Auto-scale от 3 до 20
  selector:
    matchLabels:
      app: api-backend
  template:
    spec:
      containers:
      - name: api
        image: our-api:latest
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "2000m"
        env:
        - name: DATABASE_URL
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: url
```

### Auto-scaling Rules

```yaml
# HPA (Horizontal Pod Autoscaler)
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: api-backend-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: api-backend
  minReplicas: 3
  maxReplicas: 20
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
```

### Database Scaling

```yaml
# PostgreSQL
Primary: Read/Write
Replicas (3x): Read-only

# Connection pooling
PgBouncer:
  max_connections: 100
  default_pool_size: 20

# Vector DB
Qdrant Cluster:
  nodes: 3
  replication_factor: 2
  shards: 6
```

### Caching Strategy

```python
# Multi-layer cache
L1_CACHE = "Application memory"  # 100ms TTL
L2_CACHE = "Redis"               # 1 hour TTL
L3_CACHE = "CDN"                 # 24 hours TTL

# Cache invalidation
- Document update → Clear L2
- New document → Clear L2
- User logout → Clear L1
```

---

## Безопасность

### Authentication & Authorization

```python
# JWT-based auth
class AuthService:
    def create_tokens(self, user: User) -> TokenPair:
        access_token = jwt.encode(
            {
                'sub': user.id,
                'org_id': user.organization_id,
                'role': user.role,
                'exp': datetime.utcnow() + timedelta(minutes=15)
            },
            SECRET_KEY
        )

        refresh_token = jwt.encode(
            {
                'sub': user.id,
                'exp': datetime.utcnow() + timedelta(days=30)
            },
            SECRET_KEY
        )

        return TokenPair(access_token, refresh_token)

# RBAC
PERMISSIONS = {
    'admin': ['*'],
    'member': ['read', 'write', 'chat'],
    'viewer': ['read', 'chat']
}
```

### Multi-tenancy Isolation

```python
# Row-Level Security (RLS) в PostgreSQL
ALTER TABLE documents ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation ON documents
    USING (organization_id = current_setting('app.current_org_id')::uuid);

# В приложении
async def set_tenant_context(organization_id: str):
    await db.execute(
        f"SET app.current_org_id = '{organization_id}'"
    )
```

### Data Encryption

```yaml
At Rest:
  - Database: Encrypted volumes (AWS EBS encryption)
  - S3: SSE-S3 or SSE-KMS
  - Backups: Encrypted with KMS

In Transit:
  - TLS 1.3 для всех connections
  - Certificate pinning в mobile apps
  - VPC peering для internal services
```

### Security Best Practices

- Input validation (Pydantic models)
- SQL injection prevention (ORM)
- XSS prevention (CSP headers)
- CSRF tokens для state-changing операций
- Rate limiting
- DDoS protection (Cloudflare)
- Regular security audits
- Dependency scanning (Dependabot)

---

## Развертывание

### Development Environment

```yaml
# docker-compose.yml
version: '3.8'
services:
  api:
    build: ./backend
    ports:
      - "8000:8000"
    environment:
      - DATABASE_URL=postgresql://user:pass@db:5432/app
      - REDIS_URL=redis://redis:6379
    depends_on:
      - db
      - redis
      - qdrant

  db:
    image: postgres:15
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine

  qdrant:
    image: qdrant/qdrant:latest
    ports:
      - "6333:6333"

  celery:
    build: ./backend
    command: celery -A app.tasks worker --loglevel=info
    depends_on:
      - redis
```

### Production Infrastructure

```yaml
# AWS Resources
VPC:
  - Public subnets (ALB)
  - Private subnets (EKS, RDS)
  - NAT Gateway

EKS Cluster:
  - Node groups (t3.large, auto-scaling)
  - Spot instances для workers

RDS PostgreSQL:
  - Instance: db.r6g.xlarge
  - Multi-AZ: Yes
  - Automated backups: Daily
  - Read replicas: 2

ElastiCache Redis:
  - Instance: cache.r6g.large
  - Cluster mode: Enabled

S3 Buckets:
  - Documents (private)
  - Static assets (public via CloudFront)

CloudFront:
  - CDN для static assets
  - WAF rules

Route53:
  - DNS management
  - Health checks
```

### CI/CD Pipeline

```yaml
# .github/workflows/deploy.yml
name: Deploy to Production

on:
  push:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Run tests
        run: |
          pytest tests/
          npm run test

  build:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - name: Build Docker images
        run: |
          docker build -t api:${{ github.sha }} ./backend
          docker build -t frontend:${{ github.sha }} ./frontend

      - name: Push to ECR
        run: |
          aws ecr get-login-password | docker login --username AWS
          docker push api:${{ github.sha }}
          docker push frontend:${{ github.sha }}

  deploy:
    needs: build
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to EKS
        run: |
          kubectl set image deployment/api api=api:${{ github.sha }}
          kubectl rollout status deployment/api
```

### Monitoring & Alerting

```yaml
Metrics (Prometheus):
  - API latency (p50, p95, p99)
  - Error rate
  - Request rate
  - Database connections
  - Queue length
  - Cache hit rate

Alerts (PagerDuty):
  - API error rate > 1%
  - Latency p99 > 5s
  - Database CPU > 80%
  - Queue backlog > 1000
  - Disk usage > 85%

Dashboards (Grafana):
  - System health
  - Business metrics
  - User activity
  - Cost tracking
```

---

## Следующие шаги

1. ✅ Техническая архитектура определена
2. ⏭️ Создать Product Requirements Document
3. ⏭️ Разработать database schema
4. ⏭️ Настроить dev environment
5. ⏭️ Начать разработку MVP
