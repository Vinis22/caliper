-- Tabela benchmark_runs
CREATE TABLE benchmark_runs (
  id BIGSERIAL PRIMARY KEY,
  use_case VARCHAR(40) NOT NULL,
  dataset_size INT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Tabela model_results
CREATE TABLE model_results (
  id BIGSERIAL PRIMARY KEY,
  run_id BIGINT NOT NULL REFERENCES benchmark_runs(id),
  provider_region VARCHAR(20) NOT NULL,
  model_name VARCHAR(120) NOT NULL,
  latency_p95_ms INT NOT NULL,
  tokens_in INT NOT NULL,
  tokens_out INT NOT NULL,
  cost_usd NUMERIC(10,6) NOT NULL,
  schema_valid_pct NUMERIC(5,2) NOT NULL
);