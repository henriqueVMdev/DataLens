<template>
  <div class="relative">
    <Bar :data="dadosGrafico" :options="opcoes" />
  </div>
</template>

<script setup>
// Boxplot com barras flutuantes do Chart.js: haste fina = mínimo a máximo, caixa = Q1 a Q3, traço = mediana.
// grupos: [{ grupo, minimo, q1, mediana, q3, maximo }] (vem pronto do Python)
import { computed } from 'vue'
import { Bar } from 'vue-chartjs'

const props = defineProps({
  grupos: { type: Array, required: true },
  formatar: { type: Function, default: (valor) => valor },
  cor: { type: String, default: '#1d4ed8' }
})

const dadosGrafico = computed(() => ({
  labels: props.grupos.map((g) => g.grupo),
  datasets: [
    { label: 'Mínimo–Máximo', data: props.grupos.map((g) => [g.minimo, g.maximo]), backgroundColor: '#94a3b8', maxBarThickness: 2, grouped: false },
    { label: 'Q1–Q3', data: props.grupos.map((g) => [g.q1, g.q3]), backgroundColor: `${props.cor}66`, borderColor: props.cor, borderWidth: 1, maxBarThickness: 40, grouped: false },
    { type: 'line', label: 'Mediana', data: props.grupos.map((g) => g.mediana), showLine: false, pointStyle: 'line', pointRadius: 20, pointBorderWidth: 3, borderColor: '#0f172a' }
  ]
}))

const opcoes = computed(() => ({
  plugins: {
    tooltip: {
      filter: (item) => item.datasetIndex === 1,
      callbacks: {
        label: (item) => {
          const g = props.grupos[item.dataIndex]
          return [`Máximo: ${props.formatar(g.maximo)}`, `Q3: ${props.formatar(g.q3)}`, `Mediana: ${props.formatar(g.mediana)}`,
            `Q1: ${props.formatar(g.q1)}`, `Mínimo: ${props.formatar(g.minimo)}`, `Clientes: ${g.quantidade}`]
        }
      }
    }
  },
  scales: {
    x: { grid: { display: false } },
    y: { beginAtZero: true, grid: { color: '#f1f5f9' }, ticks: { callback: props.formatar, maxTicksLimit: 5 } }
  }
}))
</script>
