# 🧠 CAA Smart Assistant — v0.1

Sistema Inteligente de apoio à **Comunicação Aumentativa e Alternativa (CAA)** desenvolvido para a disciplina de Inteligência Artificial — Engenharia de Software.

---

## 📋 Visão Geral

O sistema utiliza **três agentes inteligentes** e a heurística **Greedy Best-First Search** (com Naive Bayes opcional) para sugerir pictogramas de forma inteligente e contextualizada.

### Arquitetura dos Agentes

```
Usuário seleciona categoria/digita texto
        │
        ▼
┌─────────────────────┐
│   ContextAgent      │  → Analisa horário e categoria atual
│   (Regras/Horário)  │    Calcula pesos contextuais (0-1)
└────────┬────────────┘
         │
         ▼
┌─────────────────────┐
│   SearchAgent       │  → Filtra pictogramas candidatos
│   (Busca/Filtro)    │    Reduz o espaço de busca
└────────┬────────────┘
         │
         ▼
┌─────────────────────┐
│ RecommendationAgent │  → Aplica h(n) Greedy Best-First
│ (Greedy + Bayes)    │    Ordena por relevância
└────────┬────────────┘
         │
         ▼
   Sugestões ranqueadas para o usuário
```

### Função Heurística h(n)

```
h(n) = 0.40 × frequência_normalizada
      + 0.35 × P(n | anterior)    ← Naive Bayes
      + 0.25 × peso_contextual    ← ContextAgent
```

---

## 🚀 Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.8+
- Node.js 18+
- npm 9+

### Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

O servidor inicia em `http://localhost:8080`.

O banco H2 é criado em memória automaticamente com 26 pictogramas e histórico simulado.

Console H2 disponível em: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:caadb`
- Usuário: `sa` | Senha: (vazia)

### Frontend (React)

```bash
cd frontend
npm install
npm start
```

A interface abre em `http://localhost:3000`.

O `proxy` no `package.json` redireciona chamadas `/api/*` para o backend automaticamente.

---

## 📡 Endpoints da API REST

| Método | Rota                | Descrição                                      |
|--------|---------------------|------------------------------------------------|
| GET    | `/api/pictograms`   | Lista todos os pictogramas                     |
| POST   | `/api/pictograms`   | Cadastra novo pictograma                       |
| DELETE | `/api/pictograms/{id}` | Remove pictograma                          |
| GET    | `/api/recommend`    | Recomendação via Greedy Best-First             |
| POST   | `/api/usage`        | Registra seleção (atualiza histórico)          |
| GET    | `/api/history/top`  | Ranking dos mais utilizados                    |
| GET    | `/api/context`      | Pesos contextuais atuais (ContextAgent)        |

### Parâmetros de `/api/recommend`

```
GET /api/recommend?category=Alimentação&query=água&previous=Quero&top=6
```

| Parâmetro  | Obrigatório | Descrição                         |
|------------|-------------|-----------------------------------|
| `category` | não         | Filtrar por categoria             |
| `query`    | não         | Busca textual no nome             |
| `previous` | não         | Pictograma anterior (Naive Bayes) |
| `top`      | não         | Nº de sugestões (padrão: 6)       |

### Exemplo de resposta

```json
[
  { "id": 1, "name": "Água", "category": "Alimentação", "emoji": "💧", "score": 87.3, "usageCount": 50 },
  { "id": 4, "name": "Comer", "category": "Alimentação", "emoji": "🍽️", "score": 61.2, "usageCount": 22 }
]
```

---

## 🏗️ Estrutura do Projeto

```
caa-smart-assistant/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/caa/assistant/
│       ├── CaaSmartAssistantApplication.java   ← Ponto de entrada
│       ├── model/
│       │   ├── Pictogram.java                  ← Entidade JPA
│       │   └── UsageHistory.java               ← Histórico p/ Naive Bayes
│       ├── repository/
│       │   ├── PictogramRepository.java
│       │   └── UsageHistoryRepository.java
│       ├── agent/
│       │   ├── ContextAgent.java               ← AGENTE 1: contexto temporal
│       │   ├── SearchAgent.java                ← AGENTE 2: busca/filtro
│       │   ├── NaiveBayesAgent.java            ← Classificador probabilístico
│       │   └── RecommendationAgent.java        ← AGENTE 3: Greedy Best-First
│       ├── service/
│       │   └── CaaService.java                 ← Orquestrador dos agentes
│       ├── controller/
│       │   └── CaaController.java              ← API REST
│       └── config/
│           └── DataInitializer.java            ← Seed de dados
│
└── frontend/
    ├── package.json
    └── src/
        ├── App.js                              ← Interface principal
        ├── App.css                             ← Estilos
        ├── index.js
        └── services/
            └── api.js                          ← Camada de chamadas REST
```

---

## 🤖 Detalhes dos Agentes

### 1. ContextAgent
Analisa o **horário atual** e calcula o peso contextual de cada categoria usando regras de produção:
- Manhã (6–9h): Alimentação e Higiene recebem maior peso
- Almoço (11–13h): Alimentação recebe peso máximo
- Tarde (14–17h): Escola e Lazer se destacam
- Noite (18–21h): Alimentação e Emoções são priorizadas

### 2. SearchAgent
Filtra os pictogramas candidatos antes da ordenação, reduzindo o espaço de busca. Suporta busca por categoria, texto livre ou combinação dos dois.

### 3. NaiveBayesAgent
Implementa classificação probabilística com **Laplace Smoothing**:
```
P(next | prev) = (count(prev→next) + 1) / (count(prev) + V)
```
Aprende com o histórico de uso do usuário ao longo do tempo.

### 4. RecommendationAgent (Greedy Best-First)
Ordena os candidatos pela função heurística `h(n)` e retorna os `topN` melhores usando uma **PriorityQueue** (max-heap). Não considera custo acumulado (g=0), priorizando a resposta mais rápida — adequado para sistemas de comunicação em tempo real.

---

## 🛠️ Tecnologias

| Componente  | Tecnologia                       |
|-------------|----------------------------------|
| Backend     | Java 17 + Spring Boot 3.2        |
| Banco       | H2 (em memória, sem instalação)  |
| ORM         | Spring Data JPA / Hibernate      |
| Frontend    | React 18                         |
| IA/Heurística | Greedy Best-First Search       |
| Classificador | Naive Bayes (Laplace Smoothing)|

---

## 👥 Integrantes do Grupo

> Preencher com os nomes dos integrantes.

---

## 📚 Referências

- Russell, S.; Norvig, P. *Artificial Intelligence: A Modern Approach*, 4ª ed.
- Spring Boot Documentation: https://spring.io/projects/spring-boot
- React Documentation: https://react.dev
