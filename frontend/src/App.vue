<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface BenchmarkResult {
  modelName: string
  avgLatencyMs: number
  costPer1kUsd: number
  schemaPrecisionPct: number
}

const useCase = ref('chatbot')
const loading = ref(false)
const results = ref<BenchmarkResult[]>([])

const sortedResults = computed(() =>
  [...results.value].sort((a, b) => b.schemaPrecisionPct - a.schemaPrecisionPct)
)

const maxLatency = computed(() =>
  Math.max(1, ...results.value.map((r) => r.avgLatencyMs || 0))
)
const maxCost = computed(() =>
  Math.max(0.0001, ...results.value.map((r) => r.costPer1kUsd || 0))
)

async function fetchLatest() {
  try {
    const res = await fetch('/api/v1/benchmark/latest')
    if (!res.ok) return
    const data = await res.json()
    results.value = Array.isArray(data.results) ? data.results : []
  } catch {
    // Keep current state
  }
}

async function runBenchmark() {
  loading.value = true
  try {
    const res = await fetch(`/api/v1/benchmark/run?useCase=${encodeURIComponent(useCase.value)}`, {
      method: 'POST',
    })
    if (res.ok) {
      await fetchLatest()
    }
  } catch {
    // Ignore transient error
  } finally {
    loading.value = false
  }
}

onMounted(fetchLatest)
</script>

<template>
  <div class="lab-shell">
    <aside class="lab-sidebar">
      <div class="lab-brand">
        <span class="lab-mark">C</span>
        <span class="lab-name">caliper</span>
      </div>
      <p class="side-desc">
        Compara modelos de IA lado a lado para descobrir qual entrega <strong>melhor JSON</strong> pelo <strong>menor custo e latência</strong>.
      </p>
      <div class="side-controls">
        <label for="useCase">1. ESCOLHA O CENÁRIO</label>
        <select id="useCase" v-model="useCase" class="lab-select">
          <option value="chatbot">Chatbot de Atendimento</option>
          <option value="helpdesk">Ajuda Interna</option>
          <option value="processes">Extração de Processos</option>
        </select>
        <button type="button" class="btn-black" :disabled="loading" @click="runBenchmark">
          {{ loading ? 'Avaliando modelos...' : '2. Executar Benchmark' }}
        </button>
      </div>
      <div class="side-tip">
        <strong>O que observar:</strong>
        <span>O ranking ordena automaticamente pelo maior acerto de Schema JSON (%).</span>
      </div>
    </aside>

    <main class="lab-main">
      <header class="lab-top">
        <div>
          <div class="lab-crumb">RANKING DE MODELOS (BENCHMARK)</div>
          <div class="lab-sub">Precisão de Schema JSON &middot; Latência (ms) &middot; Custo por 1k tokens</div>
        </div>
        <span class="lab-badge">OpenRouter + Ollama</span>
      </header>

      <section class="leaderboard">
        <div v-if="sortedResults.length === 0" class="empty-well">
          <strong>Nenhum benchmark rodado ainda.</strong>
          <p>Escolha um cenário na barra lateral à esquerda e clique em <em>2. Executar Benchmark</em> para comparar os modelos.</p>
        </div>

        <div v-for="(r, idx) in sortedResults" :key="r.modelName" class="rank-row">
          <div class="rank-num">#{{ idx + 1 }}</div>
          <div class="rank-model">
            <strong>{{ r.modelName }}</strong>
            <span class="usecase-tag">Cenário: {{ useCase }}</span>
          </div>
          <div class="rank-bar">
            <div class="bar-meta">
              <span>Latência</span>
              <span class="mono">{{ r.avgLatencyMs.toFixed(0) }} ms</span>
            </div>
            <div class="track">
              <div class="fill dark" :style="{ width: Math.min(100, (r.avgLatencyMs / maxLatency) * 100) + '%' }"></div>
            </div>
          </div>
          <div class="rank-bar">
            <div class="bar-meta">
              <span>Custo / 1k</span>
              <span class="mono">${{ r.costPer1kUsd.toFixed(4) }}</span>
            </div>
            <div class="track">
              <div class="fill green" :style="{ width: Math.min(100, (r.costPer1kUsd / maxCost) * 100) + '%' }"></div>
            </div>
          </div>
          <div class="rank-score">
            <span class="score-val">{{ r.schemaPrecisionPct.toFixed(1) }}%</span>
            <span class="score-lbl">SCHEMA JSON</span>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<style scoped>
.lab-shell {
  display: grid;
  grid-template-columns: 280px 1fr;
  min-height: 100vh;
  background: #ffffff;
  color: #09090b;
  font-family: 'Geist Sans', 'SF Pro Display', -apple-system, sans-serif;
}
.lab-sidebar {
  background: #fafafa;
  border-right: 1px solid #e4e4e7;
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.lab-brand {
  display: flex;
  align-items: center;
  gap: 8px;
}
.lab-mark {
  width: 26px;
  height: 26px;
  border-radius: 5px;
  background: #09090b;
  color: #ffffff;
  display: grid;
  place-items: center;
  font-size: 13px;
  font-weight: 700;
}
.lab-name {
  font-weight: 700;
  font-size: 16px;
}
.side-desc {
  margin: 0;
  font-size: 13px;
  color: #52525b;
  line-height: 1.5;
}
.side-controls {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-top: 14px;
  border-top: 1px solid #e4e4e7;
}
.side-controls label {
  font-size: 11px;
  color: #71717a;
  letter-spacing: 0.06em;
}
.lab-select {
  padding: 8px 10px;
  border: 1px solid #d4d4d8;
  border-radius: 5px;
  background: #ffffff;
  font-size: 13px;
}
.btn-black {
  padding: 9px 14px;
  border-radius: 5px;
  border: none;
  background: #18181b;
  color: #ffffff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
}
.side-tip {
  margin-top: auto;
  padding: 12px;
  background: #f4f4f5;
  border-radius: 6px;
  font-size: 12px;
  color: #52525b;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.lab-main {
  padding: 28px 36px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}
.lab-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e4e7;
}
.lab-crumb {
  font-size: 16px;
  font-weight: 700;
}
.lab-sub {
  font-size: 13px;
  color: #71717a;
}
.lab-badge {
  font-size: 12px;
  padding: 4px 10px;
  border: 1px solid #e4e4e7;
  border-radius: 5px;
  color: #52525b;
  background: #fafafa;
}
.leaderboard {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.empty-well {
  padding: 44px;
  text-align: center;
  color: #52525b;
  font-size: 14px;
  background: #fafafa;
  border: 1px dashed #d4d4d8;
  border-radius: 6px;
}
.empty-well p {
  margin: 8px 0 0;
  font-size: 13px;
}
.rank-row {
  display: grid;
  grid-template-columns: 48px 1.2fr 1fr 1fr 110px;
  align-items: center;
  gap: 18px;
  padding: 16px 20px;
  border: 1px solid #e4e4e7;
  border-radius: 6px;
  background: #ffffff;
}
.rank-num {
  font-size: 18px;
  font-weight: 700;
  color: #71717a;
}
.rank-model {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.usecase-tag {
  font-size: 11px;
  color: #71717a;
}
.rank-bar {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.bar-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #52525b;
}
.track {
  height: 6px;
  background: #f4f4f5;
  border-radius: 2px;
  overflow: hidden;
}
.fill {
  height: 100%;
}
.fill.dark {
  background: #18181b;
}
.fill.green {
  background: #059669;
}
.rank-score {
  text-align: right;
  display: flex;
  flex-direction: column;
}
.score-val {
  font-size: 18px;
  font-weight: 700;
  color: #059669;
}
.score-lbl {
  font-size: 10px;
  color: #71717a;
}
.mono {
  font-family: 'Geist Mono', monospace;
}
@media (max-width: 900px) {
  .lab-shell,
  .rank-row {
    grid-template-columns: 1fr;
  }
}
</style>
