<template>
  <section class="mx-auto flex w-full max-w-7xl flex-col gap-6">
    <header class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div>
        <p class="text-sm font-medium text-blue-700">Carteira de clientes</p>
        <h1 class="mt-1 font-instrument text-2xl font-bold text-slate-900 md:text-3xl">Segmentos</h1>
        <p class="mt-1 text-sm text-slate-500">Distribuição e perfil de faturamento dos segmentos atendidos.</p>
      </div>
      <div class="flex gap-2">
        <router-link to="/clientes" class="inline-flex items-center gap-2 rounded-md border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"><Users class="h-4 w-4" /> Ver clientes</router-link>
        <button :disabled="!segmentosFiltrados.length" class="inline-flex items-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50" @click="exportar"><Download class="h-4 w-4" /> Exportar</button>
      </div>
    </header>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>

    <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <article v-for="item in indicadores" :key="item.rotulo" class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <div class="flex items-center justify-between gap-3"><p class="text-sm text-slate-500">{{ item.rotulo }}</p><component :is="item.icone" class="h-5 w-5 text-blue-700" /></div>
        <p class="mt-3 text-2xl font-bold text-slate-900">{{ item.valor }}</p>
        <p v-if="item.legenda" class="mt-1 truncate text-xs text-slate-500">{{ item.legenda }}</p>
      </article>
    </div>

    <section class="flex flex-col gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:flex-row sm:items-center">
      <label class="relative min-w-0 flex-1"><Search class="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" /><input v-model.trim="busca" type="search" placeholder="Buscar segmento..." class="w-full rounded-md border border-slate-300 py-2.5 pl-9 pr-3 text-sm outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
      <label class="flex items-center gap-2 text-sm text-slate-600">Ordenar por
        <select v-model="ordenacao" class="rounded-md border border-slate-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-600"><option value="clientes">Clientes</option><option value="nome">Nome</option><option value="faturamento">Faturamento médio</option></select>
      </label>
    </section>

    <section class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      <div class="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 px-5 py-4"><div><h2 class="font-semibold text-slate-900">Segmentos da carteira</h2><p class="mt-1 text-xs text-slate-500">Valores calculados a partir dos clientes disponíveis na base.</p></div><span class="rounded-full bg-blue-50 px-3 py-1 text-xs font-medium text-blue-800">{{ segmentosFiltrados.length }} {{ segmentosFiltrados.length === 1 ? 'segmento' : 'segmentos' }}</span></div>
      <div v-if="carregando" class="px-6 py-14 text-center text-sm text-slate-500">Carregando segmentos...</div>
      <div v-else-if="!segmentosFiltrados.length" class="flex flex-col items-center px-6 py-14 text-center"><span class="rounded-full bg-blue-50 p-3 text-blue-700"><Shapes class="h-6 w-6" /></span><h3 class="mt-4 font-semibold text-slate-900">{{ busca ? 'Nenhum segmento encontrado' : 'Ainda não há dados de segmentos' }}</h3><p class="mt-1 max-w-md text-sm text-slate-500">{{ busca ? 'Tente outro termo de busca.' : 'Importe uma planilha válida para visualizar os segmentos da carteira.' }}</p><router-link v-if="!busca" to="/importacao" class="mt-4 rounded-md bg-slate-950 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800">Importar dados</router-link></div>
      <div v-else class="overflow-x-auto">
        <table class="w-full min-w-[800px] text-sm">
          <thead class="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500"><tr><th class="px-5 py-3 font-medium">Segmento</th><th class="px-5 py-3 font-medium">Clientes</th><th class="px-5 py-3 font-medium">Participação</th><th class="px-5 py-3 font-medium">Nível A</th><th class="px-5 py-3 font-medium">Faturamento médio informado</th><th class="px-5 py-3 text-right font-medium">Detalhes</th></tr></thead>
          <tbody class="divide-y divide-slate-100">
            <tr v-for="segmento in segmentosFiltrados" :key="segmento.nome" class="hover:bg-slate-50">
              <td class="px-5 py-4"><div class="flex items-center gap-3"><span class="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-50 text-blue-700"><Shapes class="h-4 w-4" /></span><span class="font-medium text-slate-900">{{ segmento.nome }}</span></div></td>
              <td class="px-5 py-4 font-semibold text-slate-800">{{ formatarNumero(segmento.total) }}</td>
              <td class="px-5 py-4"><div class="flex min-w-40 items-center gap-3"><div class="h-2 flex-1 overflow-hidden rounded-full bg-slate-100"><div class="h-full rounded-full bg-blue-700" :style="{ width: `${segmento.participacao}%` }"></div></div><span class="w-11 text-right text-xs text-slate-500">{{ segmento.participacao }}%</span></div></td>
              <td class="px-5 py-4"><span class="rounded-full bg-indigo-50 px-2.5 py-1 text-xs font-semibold text-indigo-800">{{ formatarNumero(segmento.nivelA) }}</span></td>
              <td class="px-5 py-4 text-slate-700">{{ segmento.faturamentoMedio === null ? 'Sem dados' : formatarMoeda(segmento.faturamentoMedio) }}</td>
              <td class="px-5 py-4 text-right"><button class="rounded-md border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-white" @click="abrirSegmento(segmento.nome)">Ver clientes</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <footer v-if="!carregando && segmentosFiltrados.length" class="border-t border-slate-100 px-5 py-3 text-xs text-slate-500">{{ formatarNumero(totalClientes) }} clientes considerados na distribuição.</footer>
    </section>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Download, Search, Shapes, Users, Layers, TrendingUp } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { exportarCSV } from '../utils/exportarCSV'
import { formatarMoeda, formatarNumero } from '../utils/formatar'

const router = useRouter()
const clientes = ref([])
const carregando = ref(true)
const erro = ref('')
const busca = ref('')
const ordenacao = ref('clientes')

onMounted(async () => {
  try { clientes.value = await requisitar('/clientes') }
  catch (falha) { erro.value = falha.message }
  finally { carregando.value = false }
})

const totalClientes = computed(() => clientes.value.length)
const dadosSegmentos = computed(() => {
  const grupos = new Map()
  for (const cliente of clientes.value) {
    const nome = cliente.segmento?.trim() || 'Sem segmento'
    if (!grupos.has(nome)) grupos.set(nome, { nome, total: 0, nivelA: 0, faturamentos: [] })
    const grupo = grupos.get(nome)
    grupo.total++
    if (cliente.nivel === 'A') grupo.nivelA++
    if (cliente.faturamento !== null && cliente.faturamento !== undefined && Number.isFinite(Number(cliente.faturamento))) grupo.faturamentos.push(Number(cliente.faturamento))
  }
  return [...grupos.values()].map((grupo) => ({
    ...grupo,
    participacao: totalClientes.value ? Math.round(grupo.total * 100 / totalClientes.value) : 0,
    faturamentoMedio: grupo.faturamentos.length ? grupo.faturamentos.reduce((soma, valor) => soma + valor, 0) / grupo.faturamentos.length : null
  }))
})
const segmentosFiltrados = computed(() => {
  const termo = busca.value.toLocaleLowerCase('pt-BR')
  return dadosSegmentos.value.filter((item) => item.nome.toLocaleLowerCase('pt-BR').includes(termo)).sort((a, b) => {
    if (ordenacao.value === 'nome') return a.nome.localeCompare(b.nome, 'pt-BR')
    if (ordenacao.value === 'faturamento') return (b.faturamentoMedio ?? -1) - (a.faturamentoMedio ?? -1)
    return b.total - a.total || a.nome.localeCompare(b.nome, 'pt-BR')
  })
})
const segmentoLider = computed(() => [...dadosSegmentos.value].sort((a, b) => b.total - a.total)[0])
const mediaGeral = computed(() => {
  const valores = clientes.value.map((cliente) => Number(cliente.faturamento)).filter(Number.isFinite)
  return valores.length ? valores.reduce((soma, valor) => soma + valor, 0) / valores.length : null
})
const indicadores = computed(() => [
  { rotulo: 'Segmentos identificados', valor: formatarNumero(dadosSegmentos.value.length), icone: Shapes, legenda: 'Presentes nos clientes importados' },
  { rotulo: 'Clientes na carteira', valor: formatarNumero(totalClientes.value), icone: Users, legenda: 'Total de clientes carregados' },
  { rotulo: 'Maior segmento', valor: segmentoLider.value?.nome || '—', icone: Layers, legenda: segmentoLider.value ? `${formatarNumero(segmentoLider.value.total)} clientes` : 'Sem dados disponíveis' },
  { rotulo: 'Faturamento médio', valor: mediaGeral.value === null ? '—' : formatarMoeda(mediaGeral.value), icone: TrendingUp, legenda: 'Média dos valores informados' }
])
function abrirSegmento(nome) { router.push({ path: '/clientes', query: { segmento: nome === 'Sem segmento' ? '' : nome } }) }
function exportar() {
  exportarCSV('segmentos-datalens.csv', segmentosFiltrados.value.map((item) => ({
    Segmento: item.nome, Clientes: item.total, 'Participação (%)': item.participacao,
    'Clientes nível A': item.nivelA, 'Faturamento médio': item.faturamentoMedio
  })))
}
</script>
