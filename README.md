# Caliper — Multi-Model LLM Evals & Benchmark Engine

![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)
![Stack](https://img.shields.io/badge/Stack-Java%20%7C%20Spring%20Boot%20%7C%20PostgreSQL%20%7C%20Vue%203-0f172a)

**Caliper** é uma plataforma de **Avaliação Automatizada (Evals)** e benchmark multi-modelo para LLMs. Ele permite comparar diferentes modelos lado a lado sob o mesmo conjunto de testes, medindo **aderência a JSON Schema**, **latência (ms)** e **custo por 1k tokens** antes de promover prompts ou modelos para produção.

---

## Principais Funcionalidades

- **Benchmark Multi-Modelo:** Execução padronizada de suites de avaliação comparando precisão estrutural e custo.
- **Validação Rigorosa de Schema JSON:** Detecta quebras de contrato e alucinações de formato automaticamente.
- **Telemetria de Custo & Latência:** Métricas consolidadas para decisões técnicas baseadas em dados (FinOps + Qualidade).
- **Dashboard Analítico (Vue 3 + TypeScript):** Comparativo visual claro por modelo, taxa de aprovação e histórico de execuções.

---

## Arquitetura

```text
Eval Suite (Prompts + Expected JSON Schema)
       │
       ▼
Caliper Engine (Spring Boot) ──► Parallel Model Runs ──► Schema Validator & Scorer
       │                                                      │
       ▼                                                      ▼
PostgreSQL (Run History & Metrics) ◄──────────────────────────┘
       │
       ▼
Analytics UI (Vue 3 + TypeScript)
```

---

## Como Executar

```bash
git clone https://github.com/Vinis22/caliper.git
cd caliper
docker compose up --build
```

Após subir os containers, acesse o painel web na porta configurada no `docker-compose.yml`.

---

## Licença

Distribuído sob a licença **MIT**. Veja [LICENSE](LICENSE) para mais informações.
