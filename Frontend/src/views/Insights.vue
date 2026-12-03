<template>
  <section class="mx-auto flex w-full max-w-7xl flex-col gap-6">
    <header class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div><p class="text-sm font-medium text-blue-700">Leitura da carteira</p><h1 class="mt-1 font-instrument text-2xl font-bold text-slate-900 md:text-3xl">Insights</h1><p class="mt-1 text-sm text-slate-500">Sinais e oportunidades identificados nos dados importados.</p></div>
      <div class="flex gap-2"><button class="inline-flex items-center gap-2 rounded-md border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50" @click="carregar"><RefreshCw :class="['h-4 w-4', carregando ? 'animate-spin' : '']" /> Atualizar</button><button :disabled="!insightsFiltrados.length" class="inline-flex items-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50" @click="exportar"><Download class="h-4 w-4" /> Exportar</button></div>
    </header>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>

    <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Insights encontrados</p><Lightbulb class="h-5 w-5 text-blue-700" /></div><p class="mt-3 text-2xl font-bold text-slate-900">{{ formatarNumero(insights.length) }}</p><p class="mt-1 text-xs text-slate-500">Gerados a partir dos dados da carteira</p></article>
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Oportunidades</p><TrendingUp class="h-5 w-5 text-emerald-700" /></div><p class="mt-3 text-2xl font-bold text-slate-900">{{ formatarNumero(contagemTipo.oportunidade) }}</p><p class="mt-1 text-xs text-slate-500">Possibilidades de expansão identificadas</p></article>
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Riscos</p><TriangleAlert class="h-5 w-5 text-rose-700" /></div><p class="mt-3 text-2xl font-bold text-slate-900">{{ formatarNumero(contagemTipo.risco) }}</p><p class="mt-1 text-xs text-slate-500">Sinais que merecem acompanhamento</p></article>
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Performance</p><ChartNoAxesCombined class="h-5 w-5 text-indigo-700" /></div><p class="mt-3 text-2xl font-bold text-slate-900">{{ formatarNumero(contagemTipo.performance) }}</p><p class="mt-1 text-xs text-slate-500">Indicadores de desempenho registrados</p></article>
    </div>

    <section class="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-sm lg:flex-row lg:items-center">
      <label class="relative min-w-0 flex-1"><Search class="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" /><input v-model.trim="busca" type="search" placeholder="Buscar por título ou descrição..." class="w-full rounded-md border border-slate-300 py-2.5 pl-9 pr-3 text-sm outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
      <div class="flex flex-wrap gap-2" aria-label="Filtrar insights por tipo"><button v-for="opcao in tipos" :key="opcao.id" :class="['rounded-full border px-3 py-2 text-xs font-medium transition-colors', tipo === opcao.id ? 'border-slate-900 bg-slate-900 text-white' : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50']" @click="tipo = opcao.id">{{ opcao.nome }}<span class="ml-1 opacity-70">{{ opcao.id === 'todos' ? insights.length : contagemTipo[opcao.id] }}</span></button></div>
    </section>

    <section class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      <div class="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 px-5 py-4"><div><h2 class="font-semibold text-slate-900">Insights da carteira</h2><p class="mt-1 text-xs text-slate-500">Os insights são atualizados durante a importação de planilhas válidas.</p></div><span class="rounded-full bg-blue-50 px-3 py-1 text-xs font-medium text-blue-800">{{ insightsFiltrados.length }} {{ insightsFiltrados.length === 1 ? 'resultado' : 'resultados' }}</span></div>
      <div v-if="carregando" class="px-6 py-14 text-center text-sm text-slate-500">Carregando insights...</div>
      <div v-else-if="!insightsFiltrados.length" class="flex flex-col items-center px-6 py-14 text-center"><span class="rounded-full bg-blue-50 p-3 text-blue-700"><Lightbulb class="h-6 w-6" /></span><h3 class="mt-4 font-semibold text-slate-900">{{ insights.length ? 'Nenhum insight corresponde aos filtros' : 'Ainda não há insights' }}</h3><p class="mt-1 max-w-md text-sm text-slate-500">{{ insights.length ? 'Altere a busca ou selecione outro tipo.' : 'Faça uma importação válida para gerar análises e oportunidades da carteira.' }}</p><router-link v-if="!insights.length" to="/importacao" class="mt-4 rounded-md bg-slate-950 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800">Importar dados</router-link><button v-else class="mt-4 text-sm font-medium text-blue-700 hover:underline" @click="limparFiltros">Limpar filtros</button></div>
      <div v-else class="divide-y divide-slate-100">
        <article v-for="insight in insightsPagina" :key="insight.idInsight" class="flex flex-col gap-4 border-l-4 px-5 py-5 sm:flex-row sm:items-start sm:justify-between" :class="estiloTipo(insight.tipo).borda">
          <div class="flex min-w-0 gap-4"><span :class="['mt-0.5 flex h-10 w-10 shrink-0 items-center justify-center rounded-lg', estiloTipo(insight.tipo).iconeFundo]"><component :is="estiloTipo(insight.tipo).icone" class="h-5 w-5" /></span><div class="min-w-0"><div class="flex flex-wrap items-center gap-2"><h3 class="font-semibold text-slate-900">{{ insight.tag || nomeTipo(insight.tipo) }}</h3><span :class="['rounded-full px-2.5 py-1 text-[11px] font-semibold', estiloTipo(insight.tipo).selo]">{{ nomeTipo(insight.tipo) }}</span></div><p class="mt-2 max-w-3xl text-sm leading-6 text-slate-600">{{ insight.descricao || 'Sem descrição disponível.' }}</p><p class="mt-3 flex items-center gap-1.5 text-xs text-slate-400"><CalendarDays class="h-3.5 w-3.5" />{{ formatarData(insight.dataGeracao) }}</p></div></div>
          <div v-if="insight.valor !== null && insight.valor !== undefined" class="shrink-0 rounded-lg bg-slate-50 px-4 py-2 sm:text-right"><p class="text-[11px] uppercase tracking-wide text-slate-500">Indicador</p><p class="mt-1 text-lg font-semibold text-slate-900">{{ formatarValor(insight.valor) }}</p></div>
        </article>
      </div>
      <footer v-if="!carregando && totalPaginas > 1" class="flex items-center justify-between gap-3 border-t border-slate-100 px-5 py-3 text-sm"><span class="text-xs text-slate-500">Página {{ pagina }} de {{ totalPaginas }}</span><div class="flex gap-2"><button class="rounded-md border border-slate-300 px-3 py-1.5 text-xs disabled:opacity-40" :disabled="pagina === 1" @click="pagina--">Anterior</button><button class="rounded-md border border-slate-300 px-3 py-1.5 text-xs disabled:opacity-40" :disabled="pagina === totalPaginas" @click="pagina++">Próxima</button></div></footer>
    </section>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { CalendarDays, ChartNoAxesCombined, Download, Lightbulb, RefreshCw, Search, TrendingUp, TriangleAlert } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { exportarCSV } from '../utils/exportarCSV'
import { formatarNumero } from '../utils/formatar'
import { lerLinhasPorPagina } from '../utils/preferencias'

const itensPorPagina = lerLinhasPorPagina()
const insights = ref([])
const carregando = ref(true)
const erro = ref('')
const busca = ref('')
const tipo = ref('todos')
const pagina = ref(1)
const tipos = [{ id: 'todos', nome: 'Todos' }, { id: 'oportunidade', nome: 'Oportunidades' }, { id: 'risco', nome: 'Riscos' }, { id: 'performance', nome: 'Performance' }]
const estilos = {
  oportunidade: { nome: 'Oportunidade', icone: TrendingUp, borda: 'border-emerald-500', iconeFundo: 'bg-emerald-50 text-emerald-700', selo: 'bg-emerald-50 text-emerald-700' },
  risco: { nome: 'Risco', icone: TriangleAlert, borda: 'border-rose-500', iconeFundo: 'bg-rose-50 text-rose-700', selo: 'bg-rose-50 text-rose-700' },
  performance: { nome: 'Performance', icone: ChartNoAxesCombined, borda: 'border-indigo-500', iconeFundo: 'bg-indigo-50 text-indigo-700', selo: 'bg-indigo-50 text-indigo-700' }
}

onMounted(carregar)
async function carregar() {
  carregando.value = true
  erro.value = ''
  try {
    const dados = await requisitar('/dashboard')
    insights.value = dados.insights || []
  } catch (falha) { erro.value = falha.message }
  finally { carregando.value = false }
}

const contagemTipo = computed(() => insights.value.reduce((contagem, insight) => {
  const chave = String(insight.tipo || '').toLocaleLowerCase('pt-BR')
  if (chave in contagem) contagem[chave]++
  return contagem
}, { oportunidade: 0, risco: 0, performance: 0 }))
const insightsFiltrados = computed(() => {
  const termo = busca.value.toLocaleLowerCase('pt-BR')
  return insights.value.filter((insight) => {
    const tipoAtual = String(insight.tipo || '').toLocaleLowerCase('pt-BR')
    return (tipo.value === 'todos' || tipoAtual === tipo.value) &&
      (!termo || `${insight.tag || ''} ${insight.descricao || ''} ${nomeTipo(insight.tipo)}`.toLocaleLowerCase('pt-BR').includes(termo))
  }).sort((a, b) => String(b.dataGeracao || '').localeCompare(String(a.dataGeracao || '')))
})
const totalPaginas = computed(() => Math.max(1, Math.ceil(insightsFiltrados.value.length / itensPorPagina)))
const insightsPagina = computed(() => insightsFiltrados.value.slice((pagina.value - 1) * itensPorPagina, pagina.value * itensPorPagina))
watch([busca, tipo], () => { pagina.value = 1 })
watch(totalPaginas, (total) => { if (pagina.value > total) pagina.value = total })

function estiloTipo(valor) {
  const chave = String(valor || '').toLocaleLowerCase('pt-BR')
  return estilos[chave] || { nome: 'Insight', icone: Lightbulb, borda: 'border-blue-500', iconeFundo: 'bg-blue-50 text-blue-700', selo: 'bg-blue-50 text-blue-700' }
}
function nomeTipo(valor) { return estiloTipo(valor).nome }
function formatarData(valor) {
  if (!valor) return 'Data não informada'
  const data = new Date(valor)
  return Number.isNaN(data.getTime()) ? 'Data não informada' : data.toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}
function formatarValor(valor) {
  const numero = Number(valor)
  if (!Number.isFinite(numero)) return String(valor)
  return `${numero.toLocaleString('pt-BR', { maximumFractionDigits: 2 })}${Number.isInteger(numero) && Math.abs(numero) <= 100 ? '%' : ''}`
}
function limparFiltros() { busca.value = ''; tipo.value = 'todos' }
function exportar() {
  exportarCSV('insights-datalens.csv', insightsFiltrados.value.map((insight) => ({
    Tipo: nomeTipo(insight.tipo), Título: insight.tag, Descrição: insight.descricao,
    Indicador: insight.valor, 'Data de geração': formatarData(insight.dataGeracao)
  })))
}
</script>
