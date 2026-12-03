<template>
  <section class="flex min-w-0 flex-col gap-6">
    <div class="flex flex-col gap-4 xl:flex-row xl:items-center">
      <h1 class="font-instrument shrink-0 text-2xl font-bold">Clientes</h1>
      <label class="relative min-w-0 flex-1 xl:max-w-xl">
        <Search class="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
        <input v-model.trim="filtros.busca" type="search" placeholder="Buscar por código ou nome..."
          class="w-full rounded-full border border-slate-300 bg-white py-2 pl-10 pr-4 text-sm outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100">
      </label>
      <button @click="exportar" :disabled="!clientesFiltrados.length"
        class="inline-flex shrink-0 items-center justify-center gap-2 bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50">
        <Download class="h-4 w-4" /> Exportar
      </button>
    </div>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>

    <section class="rounded-lg border border-slate-300 bg-white p-4 shadow-sm">
      <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-[1fr_1fr_1.15fr_1fr_auto] xl:items-end">
        <label class="flex flex-col gap-1.5 text-sm text-slate-600">
          Segmento
          <select v-model="filtros.segmento" :class="classeSelect"><option value="">Todos os Segmentos</option><option v-for="segmento in segmentos" :key="segmento" :value="segmento">{{ segmento }}</option></select>
        </label>
        <label class="flex flex-col gap-1.5 text-sm text-slate-600">
          Nível
          <select v-model="filtros.nivel" :class="classeSelect"><option value="">Todos os Níveis</option><option value="A">Nível A</option><option value="B">Nível B</option><option value="C">Nível C</option></select>
        </label>
        <label class="flex flex-col gap-1.5 text-sm text-slate-600">
          Consultor Responsável
          <select v-model="filtros.consultor" :class="classeSelect"><option value="">Todos os Consultores</option><option v-for="consultor in consultores" :key="consultor.idConsultor" :value="consultor.nome">{{ consultor.nome }}</option></select>
        </label>
        <label class="flex flex-col gap-1.5 text-sm text-slate-600">
          Faixa de Faturamento
          <select v-model="filtros.faixa" :class="classeSelect"><option value="">Todas as Faixas</option><option v-for="faixa in faixas" :key="faixa.id" :value="faixa.id">{{ faixa.rotulo }}</option></select>
        </label>
        <button @click="limparFiltros" :disabled="!temFiltro" class="rounded-md border border-slate-300 px-4 py-2.5 text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-40">Limpar Filtros</button>
      </div>
    </section>

    <section class="overflow-hidden rounded-lg border border-slate-300 bg-white shadow-sm">
      <div class="overflow-x-auto">
        <table class="w-full min-w-[1050px] table-fixed text-sm">
          <colgroup><col class="w-[88px]"><col class="w-[225px]"><col class="w-[125px]"><col class="w-[85px]"><col class="w-[150px]"><col class="w-[145px]"><col class="w-[90px]"><col class="w-[105px]"><col class="w-[90px]"></colgroup>
          <thead class="bg-slate-100 text-left text-slate-600">
            <tr><th class="px-4 py-3 font-medium">Código</th><th class="px-4 py-3 font-medium">Cliente</th><th class="px-4 py-3 font-medium">Segmento</th><th class="px-4 py-3 font-medium">Nível</th><th class="px-4 py-3 font-medium">Faixa<br>Faturamento</th><th class="px-4 py-3 font-medium">Consultor</th><th class="px-4 py-3 text-center font-medium">Serviços</th><th class="px-4 py-3 font-medium">Status</th><th class="px-4 py-3 text-center font-medium">Ações</th></tr>
          </thead>
          <tbody v-if="carregando"><tr><td colspan="9" class="px-6 py-12 text-center text-slate-500">Carregando clientes...</td></tr></tbody>
          <tbody v-else-if="!clientesPagina.length"><tr><td colspan="9" class="px-6 py-12 text-center text-slate-500">Nenhum cliente encontrado para esses filtros.</td></tr></tbody>
          <tbody v-else class="divide-y divide-slate-200">
            <tr v-for="cliente in clientesPagina" :key="cliente.idCliente" class="hover:bg-slate-50">
              <td class="px-4 py-4 font-mono text-xs tracking-wide text-slate-500">{{ codigo(cliente) }}</td>
              <td class="px-4 py-4"><div class="flex min-w-0 items-center gap-3"><span :class="['flex h-8 w-8 shrink-0 items-center justify-center text-xs font-semibold', avatar(cliente.nome)]">{{ iniciais(cliente.nome) }}</span><span class="min-w-0 break-words font-medium text-slate-900">{{ cliente.nome }}</span></div></td>
              <td class="whitespace-normal px-4 py-4 text-slate-700">{{ cliente.segmento || '—' }}</td>
              <td class="px-4 py-4"><span :class="['whitespace-nowrap text-xs font-semibold px-2 py-0.5 rounded', classeNivel[cliente.nivel] || classeNivel.C]">Nível {{ cliente.nivel || '-' }}</span></td>
              <td class="px-4 py-4 text-slate-700">{{ rotuloFaixa(cliente.faturamento) }}</td>
              <td class="whitespace-normal px-4 py-4 text-slate-700">{{ cliente.consultor || '—' }}</td>
              <td class="px-4 py-4 text-center"><span class="inline-flex min-w-6 justify-center rounded-full bg-slate-200 px-2 py-0.5">{{ cliente.servicos }}</span></td>
              <td class="px-4 py-4"><span :class="['inline-flex items-center gap-1.5 whitespace-nowrap', classeStatus[cliente.status] || classeStatus.ativo]"><span class="h-2 w-2 rounded-full bg-current"></span>{{ textoStatus[cliente.status] || 'Ativo' }}</span></td>
              <td class="px-4 py-4 text-center"><button class="rounded p-2 text-slate-500 hover:bg-slate-100 hover:text-slate-900" :aria-label="`Ver detalhes de ${cliente.nome}`" @click="clienteSelecionado = cliente"><Eye class="h-4 w-4" /></button></td>
            </tr>
          </tbody>
        </table>
      </div>

      <footer class="flex flex-col gap-3 border-t border-slate-200 px-4 py-3 text-sm text-slate-600 sm:flex-row sm:items-center sm:justify-between">
        <span>Exibindo {{ inicioExibicao }} a {{ fimExibicao }} de {{ formatarNumero(clientesFiltrados.length) }} clientes</span>
        <nav v-if="totalPaginas > 1" class="flex items-center gap-1" aria-label="Paginação">
          <button class="rounded border border-slate-200 px-2 py-1 disabled:opacity-40" :disabled="pagina === 1" aria-label="Página anterior" @click="pagina--"><ChevronLeft class="h-4 w-4" /></button>
          <button v-for="item in paginasVisiveis" :key="item" :disabled="item === '…'" :class="['min-w-8 rounded px-2 py-1', item === pagina ? 'bg-blue-700 text-white' : 'hover:bg-slate-100']" @click="pagina = item">{{ item }}</button>
          <button class="rounded border border-slate-200 px-2 py-1 disabled:opacity-40" :disabled="pagina === totalPaginas" aria-label="Próxima página" @click="pagina++"><ChevronRight class="h-4 w-4" /></button>
        </nav>
      </footer>
    </section>

    <div v-if="clienteSelecionado" class="fixed inset-0 z-50 overflow-y-auto bg-slate-950/50 p-3 sm:p-6" @click.self="fecharDetalhes" @keydown.esc.window="fecharDetalhes">
      <section class="mx-auto my-2 w-full max-w-6xl overflow-hidden rounded-2xl border border-slate-200 bg-slate-50 shadow-2xl sm:my-6" role="dialog" aria-modal="true" :aria-label="`Detalhes de ${clienteSelecionado.nome}`">
        <header class="flex items-start justify-between gap-4 border-b border-slate-200 bg-white px-5 py-5 sm:px-7">
          <div class="min-w-0">
            <button class="mb-3 inline-flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-blue-700" @click="fecharDetalhes"><ChevronLeft class="h-4 w-4" /> Voltar para Clientes</button>
            <div class="flex flex-wrap items-center gap-3"><h2 class="break-words text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">{{ clienteSelecionado.nome }}</h2><span :class="['rounded-full px-3 py-1 text-xs font-semibold', classeNivel[clienteSelecionado.nivel] || classeNivel.C]">Nível {{ clienteSelecionado.nivel || '—' }}</span></div>
            <p class="mt-1 font-mono text-xs text-slate-500">{{ codigo(clienteSelecionado) }}</p>
          </div>
          <button class="shrink-0 rounded-lg p-2 text-slate-500 hover:bg-slate-100 hover:text-slate-900" aria-label="Fechar detalhes" @click="fecharDetalhes"><X class="h-5 w-5" /></button>
        </header>

        <div class="grid gap-4 p-4 sm:p-6 lg:grid-cols-[minmax(220px,0.85fr)_minmax(260px,1.25fr)_minmax(240px,1.1fr)]">
          <section class="rounded-xl border border-slate-200 bg-white p-5">
            <h3 class="flex items-center gap-2 font-semibold text-slate-900"><Building2 class="h-5 w-5 text-blue-700" /> Dados cadastrais</h3>
            <dl class="mt-5 divide-y divide-slate-100 text-sm">
              <div class="py-3"><dt class="text-xs text-slate-500">Código do cliente</dt><dd class="mt-1 font-mono text-slate-800">{{ codigo(clienteSelecionado) }}</dd></div>
              <div class="py-3"><dt class="text-xs text-slate-500">Segmento de mercado</dt><dd class="mt-1 font-medium text-slate-900">{{ clienteSelecionado.segmento || 'Não informado' }}</dd></div>
              <div class="py-3"><dt class="text-xs text-slate-500">Faturamento</dt><dd class="mt-1 text-lg font-semibold text-slate-900">{{ moeda(clienteSelecionado.faturamento) }}<span class="ml-1 text-xs font-normal text-slate-500">/ ano</span></dd></div>
              <div class="py-3"><dt class="text-xs text-slate-500">Consultor responsável</dt><dd class="mt-1 font-medium text-slate-900">{{ clienteSelecionado.consultor || 'Não atribuído' }}</dd></div>
            </dl>
          </section>

          <div class="flex flex-col gap-4">
            <section class="rounded-xl border border-slate-200 bg-white p-5">
              <div class="flex items-center justify-between gap-3"><h3 class="flex items-center gap-2 font-semibold text-slate-900"><BriefcaseBusiness class="h-5 w-5 text-blue-700" /> Serviços contratados</h3><span class="rounded-md bg-slate-100 px-2 py-1 text-xs text-slate-600">{{ clienteSelecionado.servicos }} {{ clienteSelecionado.servicos === 1 ? 'contrato' : 'contratos' }}</span></div>
              <div class="mt-5 flex items-end gap-3"><span class="text-4xl font-semibold tracking-tight text-slate-900">{{ clienteSelecionado.servicos }}</span><span class="pb-1 text-sm text-slate-500">serviços contratados</span></div>
              <p class="mt-3 text-xs leading-5 text-slate-500">Total de contratos associados ao cliente.</p>
            </section>

            <section class="rounded-xl border border-slate-200 bg-white p-5">
              <h3 class="flex items-center gap-2 font-semibold text-slate-900"><CircleAlert class="h-5 w-5 text-blue-700" /> Sinal da carteira</h3>
              <span :class="['mt-4 inline-flex items-center gap-2 rounded-full px-3 py-1.5 text-sm font-medium', classeStatusFundo[clienteSelecionado.status] || classeStatusFundo.ativo]"><span class="h-2 w-2 rounded-full bg-current"></span>{{ textoStatus[clienteSelecionado.status] || 'Ativo' }}</span>
              <p class="mt-3 text-sm leading-5 text-slate-600">{{ descricaoStatus(clienteSelecionado.status) }}</p>
            </section>
          </div>

          <section class="rounded-xl border border-slate-200 bg-white p-5">
            <h3 class="flex items-center gap-2 font-semibold text-slate-900"><ChartNoAxesColumn class="h-5 w-5 text-blue-700" /> Benchmark do segmento</h3>
            <p class="mt-5 text-xs font-medium text-slate-600">Faturamento anual comparado à média do segmento</p>
            <div class="mt-4 space-y-4">
              <div v-if="clienteSelecionado.faturamento != null"><div class="mb-1.5 flex items-center justify-between gap-3 text-xs"><span class="truncate text-slate-600">{{ clienteSelecionado.nome }}</span><span class="shrink-0 font-semibold text-blue-700">{{ moeda(clienteSelecionado.faturamento) }}</span></div><div class="h-2 overflow-hidden rounded-full bg-slate-100"><div class="h-full rounded-full bg-blue-600" :style="{ width: larguraBenchmark(clienteSelecionado.faturamento) }"></div></div></div>
              <div v-if="mediaSegmentoSelecionado !== null"><div class="mb-1.5 flex items-center justify-between gap-3 text-xs"><span class="truncate text-slate-600">Média de {{ clienteSelecionado.segmento }}</span><span class="shrink-0 font-medium text-slate-500">{{ moeda(mediaSegmentoSelecionado) }}</span></div><div class="h-2 overflow-hidden rounded-full bg-slate-100"><div class="h-full rounded-full bg-slate-300" :style="{ width: larguraBenchmark(mediaSegmentoSelecionado) }"></div></div></div>
            </div>
            <div v-if="mediaSegmentoSelecionado !== null && clienteSelecionado.faturamento != null" class="mt-6 border-t border-slate-100 pt-4"><p class="text-xs text-slate-500">Comparação com {{ quantidadeSegmentoSelecionado }} {{ quantidadeSegmentoSelecionado === 1 ? 'cliente do segmento' : 'clientes do segmento' }} na carteira</p><p class="mt-1 flex items-center gap-1.5 text-sm font-semibold" :class="variacaoSegmento >= 0 ? 'text-emerald-700' : 'text-rose-700'"><TrendingUp v-if="variacaoSegmento >= 0" class="h-4 w-4" /><span v-else>↓</span>{{ variacaoSegmento >= 0 ? '+' : '' }}{{ variacaoSegmento.toFixed(1) }}% em relação à média</p></div>
            <p v-else class="mt-6 border-t border-slate-100 pt-4 text-sm text-slate-500">Sem dados suficientes para comparar o faturamento neste segmento.</p>
          </section>
        </div>
      </section>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Building2, BriefcaseBusiness, ChartNoAxesColumn, ChevronLeft, ChevronRight, CircleAlert, Download, Eye, Search, TrendingUp, X } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { exportarCSV } from '../utils/exportarCSV'
import { formatarNumero, iniciais } from '../utils/formatar'
import { lerLinhasPorPagina } from '../utils/preferencias'

const itensPorPagina = ref(lerLinhasPorPagina())
const route = useRoute()
const classeSelect = 'w-full rounded-sm border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-blue-600'
// Faixas de faturamento = cortes do nível A/B/C definidos no Python (Data/app/padronizacao.py)
const faixas = [
  { id: 'A', rotulo: '≥ R$ 150 mil', min: 150_000, max: Infinity },
  { id: 'B', rotulo: 'R$ 70 mil – R$ 150 mil', min: 70_000, max: 150_000 },
  { id: 'C', rotulo: '< R$ 70 mil', min: 0, max: 70_000 }
]
// mesmas cores do selo de nível da tela Análises
const classeNivel = { A: 'bg-blue-700 text-white', B: 'bg-emerald-100 text-emerald-800', C: 'bg-slate-200 text-slate-700' }
const classeStatus = { ativo: 'text-emerald-600', oportunidade: 'text-blue-700', risco: 'text-rose-700' }
const classeStatusFundo = { ativo: 'bg-emerald-50 text-emerald-700', oportunidade: 'bg-blue-50 text-blue-700', risco: 'bg-rose-50 text-rose-700' }
const textoStatus = { ativo: 'Ativo', oportunidade: 'Oportunidade', risco: 'Em risco' }
const coresAvatar = ['bg-slate-900 text-white', 'bg-blue-600 text-white', 'bg-slate-200 text-slate-700', 'bg-indigo-700 text-white']
const clientes = ref([])
const consultores = ref([])
const erro = ref('')
const carregando = ref(true)
const pagina = ref(1)
const clienteSelecionado = ref(null)
const filtros = reactive({ busca: '', segmento: '', nivel: '', consultor: '', faixa: '' })
const clientesDoSegmentoSelecionado = computed(() => {
  if (!clienteSelecionado.value?.segmento) return []
  return clientes.value.filter((cliente) => cliente.segmento === clienteSelecionado.value.segmento && cliente.faturamento != null)
})
const quantidadeSegmentoSelecionado = computed(() => clientesDoSegmentoSelecionado.value.length)
const mediaSegmentoSelecionado = computed(() => {
  const valores = clientesDoSegmentoSelecionado.value.map((cliente) => Number(cliente.faturamento)).filter(Number.isFinite)
  return valores.length ? valores.reduce((total, valor) => total + valor, 0) / valores.length : null
})
const variacaoSegmento = computed(() => {
  const faturamento = Number(clienteSelecionado.value?.faturamento)
  if (mediaSegmentoSelecionado.value === null || !Number.isFinite(faturamento) || mediaSegmentoSelecionado.value === 0) return 0
  return ((faturamento - mediaSegmentoSelecionado.value) / mediaSegmentoSelecionado.value) * 100
})

onMounted(async () => {
  try {
    const [listaClientes, listaConsultores] = await Promise.all([requisitar('/clientes'), requisitar('/consultores')])
    clientes.value = listaClientes
    consultores.value = listaConsultores
    if (typeof route.query.segmento === 'string') filtros.segmento = route.query.segmento
  } catch (falha) {
    erro.value = falha.message
  } finally {
    carregando.value = false
  }
})

const segmentos = computed(() => [...new Set(clientes.value.map((cliente) => cliente.segmento).filter(Boolean))].sort((a, b) => a.localeCompare(b, 'pt-BR')))
const temFiltro = computed(() => Object.values(filtros).some(Boolean))
const clientesFiltrados = computed(() => clientes.value.filter((cliente) => {
  const termo = filtros.busca.toLocaleLowerCase('pt-BR')
  const faixa = faixas.find((item) => item.id === filtros.faixa)
  return (!termo || `${codigo(cliente)} ${cliente.nome}`.toLocaleLowerCase('pt-BR').includes(termo)) &&
    (!filtros.segmento || cliente.segmento === filtros.segmento) &&
    (!filtros.nivel || cliente.nivel === filtros.nivel) &&
    (!filtros.consultor || cliente.consultor === filtros.consultor) &&
    (!faixa || faixaDe(cliente.faturamento) === faixa)
}).sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')))
const totalPaginas = computed(() => Math.max(1, Math.ceil(clientesFiltrados.value.length / itensPorPagina.value)))
const clientesPagina = computed(() => clientesFiltrados.value.slice((pagina.value - 1) * itensPorPagina.value, pagina.value * itensPorPagina.value))
const inicioExibicao = computed(() => clientesFiltrados.value.length ? (pagina.value - 1) * itensPorPagina.value + 1 : 0)
const fimExibicao = computed(() => Math.min(pagina.value * itensPorPagina.value, clientesFiltrados.value.length))
const paginasVisiveis = computed(() => {
  if (totalPaginas.value <= 5) return Array.from({ length: totalPaginas.value }, (_, index) => index + 1)
  const inicio = Math.max(1, Math.min(pagina.value - 1, totalPaginas.value - 4))
  const lista = Array.from({ length: 5 }, (_, index) => inicio + index)
  if (inicio > 1) lista.splice(1, 0, '…')
  if (inicio + 4 < totalPaginas.value) lista.splice(lista.length - 1, 0, '…')
  return lista
})
watch(filtros, () => { pagina.value = 1 })
watch(totalPaginas, (total) => { if (pagina.value > total) pagina.value = total })

function codigo(cliente) {
  return cliente.codigoCliente || `CLI-${String(cliente.idCliente).padStart(5, '0')}`
}
// Faixa do faturamento; sem faturamento não há faixa (não vira zero)
function faixaDe(valor) {
  if (valor == null) return null
  return faixas.find((item) => Number(valor) >= item.min && Number(valor) < item.max) || null
}
function rotuloFaixa(valor) {
  return faixaDe(valor)?.rotulo || '—'
}
function moeda(valor) {
  if (valor == null) return '—'
  return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL', maximumFractionDigits: 0 })
}
function larguraBenchmark(valor) {
  const faturamento = Number(valor || 0)
  const maiorValor = Math.max(Number(clienteSelecionado.value?.faturamento || 0), Number(mediaSegmentoSelecionado.value || 0))
  return `${maiorValor > 0 ? Math.max(6, (faturamento / maiorValor) * 100) : 6}%`
}
function descricaoStatus(status) {
  if (status === 'risco') return 'Há um sinal de risco registrado para este cliente.'
  if (status === 'oportunidade') return 'Há uma oportunidade registrada para este cliente.'
  return 'Nenhum sinal de risco ou oportunidade está registrado para este cliente.'
}
function fecharDetalhes() {
  clienteSelecionado.value = null
}
function avatar(nome) {
  const codigoCor = [...nome].reduce((soma, caractere) => soma + caractere.charCodeAt(0), 0)
  return coresAvatar[codigoCor % coresAvatar.length]
}
function limparFiltros() {
  Object.assign(filtros, { busca: '', segmento: '', nivel: '', consultor: '', faixa: '' })
}
function exportar() {
  exportarCSV('clientes-datalens.csv', clientesFiltrados.value.map((cliente) => ({
    Código: codigo(cliente), Cliente: cliente.nome, Segmento: cliente.segmento, Nível: cliente.nivel,
    'Faixa de faturamento': rotuloFaixa(cliente.faturamento), Consultor: cliente.consultor,
    Serviços: cliente.servicos, Status: textoStatus[cliente.status] || 'Ativo'
  })))
}
</script>
