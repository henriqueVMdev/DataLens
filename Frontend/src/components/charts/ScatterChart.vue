<template>
  <div class="relative">
    <Scatter :data="dadosGrafico" :options="opcoes" />
  </div>
</template>

<script setup>
// Gráfico de dispersão: pontos { x, y, rotulo } (o rótulo aparece no tooltip)
import { computed } from 'vue'
import { Scatter } from 'vue-chartjs'

const props = defineProps({
  pontos: { type: Array, required: true },
  tituloX: { type: String, default: '' },
  tituloY: { type: String, default: '' },
  formatarX: { type: Function, default: (valor) => valor },
  cor: { type: String, default: '#1d4ed8' }
})

const dadosGrafico = computed(() => ({
  datasets: [{ data: props.pontos, backgroundColor: `${props.cor}99`, borderColor: props.cor, pointRadius: 5 }]
}))

const opcoes = computed(() => ({
  plugins: {
    tooltip: {
      callbacks: { label: (item) => `${item.raw.rotulo}: ${props.formatarX(item.raw.x)} · ${item.raw.y} ${props.tituloY.toLowerCase()}` }
    }
  },
  scales: {
    x: { title: { display: true, text: props.tituloX }, grid: { color: '#f1f5f9' }, ticks: { callback: props.formatarX, maxTicksLimit: 5 } },
    y: { title: { display: true, text: props.tituloY }, beginAtZero: true, grid: { color: '#f1f5f9' }, ticks: { precision: 0 } }
  }
}))
</script>
