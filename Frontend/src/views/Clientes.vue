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
              <td class="px-4 py-4"><span :class="['inline-flex h-11 w-11 items-center justify-center rounded-full text-sm font-medium', classeNivel[cliente.nivel] || classeNivel.C]">Nível<br>{{ cliente.nivel || '—' }}</span></td>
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

    <div v-if="clienteSelecionado" class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/40 p-4" @click.self="clienteSelecionado = null" @keydown.esc="clienteSelecionado = null">
      <section class="w-full max-w-md rounded-xl bg-white p-6 shadow-xl" role="dialog" aria-modal="true" :aria-label="`Detalhes de ${clienteSelecionado.nome}`">
        <div class="flex items-start justify-between gap-4"><div><p class="font-mono text-xs text-slate-500">{{ codigo(clienteSelecionado) }}</p><h2 class="mt-1 text-xl font-bold">{{ clienteSelecionado.nome }}</h2></div><button class="rounded p-1 text-slate-500 hover:bg-slate-100" aria-label="Fechar detalhes" @click="clienteSelecionado = null"><X class="h-5 w-5" /></button></div>
        <dl class="mt-5 grid grid-cols-2 gap-4 text-sm"><div><dt class="text-slate-500">Segmento</dt><dd class="mt-1 font-medium">{{ clienteSelecionado.segmento || '—' }}</dd></div><div><dt class="text-slate-500">Nível</dt><dd class="mt-1 font-medium">{{ clienteSelecionado.nivel || '—' }}</dd></div><div><dt class="text-slate-500">Faturamento</dt><dd class="mt-1 font-medium">{{ moeda(clienteSelecionado.faturamento) }}</dd></div><div><dt class="text-slate-500">Consultor</dt><dd class="mt-1 font-medium">{{ clienteSelecionado.consultor || '—' }}</dd></div><div><dt class="text-slate-500">Serviços contratados</dt><dd class="mt-1 font-medium">{{ clienteSelecionado.servicos }}</dd></div><div><dt class="text-slate-500">Status</dt><dd class="mt-1 font-medium">{{ textoStatus[clienteSelecionado.status] || 'Ativo' }}</dd></div></dl>
      </section>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ChevronLeft, ChevronRight, Download, Eye, Search, X } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { exportarCSV } from '../utils/exportarCSV'
import { formatarNumero, iniciais } from '../utils/formatar'

const ITENS_POR_PAGINA = 10
const classeSelect = 'w-full rounded-sm border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-blue-600'
const faixas = [
  { id: 'ate50', rotulo: '< R$ 50M', min: 0, max: 50_000_000 },
  { id: '50a100', rotulo: 'R$ 50M - R$ 100M', min: 50_000_000, max: 100_000_000 },
  { id: '100a250', rotulo: 'R$ 100M - R$ 250M', min: 100_000_000, max: 250_000_000 },
  { id: 'acima250', rotulo: '> R$ 250M', min: 250_000_000, max: Infinity }
]
const classeNivel = { A: 'bg-indigo-100 text-indigo-900', B: 'bg-indigo-100 text-indigo-900', C: 'bg-slate-200 text-slate-700' }
const classeStatus = { ativo: 'text-emerald-600', oportunidade: 'text-blue-700', risco: 'text-rose-700' }
const textoStatus = { ativo: 'Ativo', oportunidade: 'Oportunidade', risco: 'Em risco' }
const coresAvatar = ['bg-slate-900 text-white', 'bg-blue-600 text-white', 'bg-slate-200 text-slate-700', 'bg-indigo-700 text-white']
const clientes = ref([])
const consultores = ref([])
const erro = ref('')
const carregando = ref(true)
const pagina = ref(1)
const clienteSelecionado = ref(null)
const filtros = reactive({ busca: '', segmento: '', nivel: '', consultor: '', faixa: '' })

onMounted(async () => {
  try {
    const [listaClientes, listaConsultores] = await Promise.all([requisitar('/clientes'), requisitar('/consultores')])
    clientes.value = listaClientes
    consultores.value = listaConsultores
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
  const valor = Number(cliente.faturamento || 0)
  const faixa = faixas.find((item) => item.id === filtros.faixa)
  return (!termo || `${codigo(cliente)} ${cliente.nome}`.toLocaleLowerCase('pt-BR').includes(termo)) &&
    (!filtros.segmento || cliente.segmento === filtros.segmento) &&
    (!filtros.nivel || cliente.nivel === filtros.nivel) &&
    (!filtros.consultor || cliente.consultor === filtros.consultor) &&
    (!faixa || (valor >= faixa.min && valor < faixa.max))
}).sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')))
const totalPaginas = computed(() => Math.max(1, Math.ceil(clientesFiltrados.value.length / ITENS_POR_PAGINA)))
const clientesPagina = computed(() => clientesFiltrados.value.slice((pagina.value - 1) * ITENS_POR_PAGINA, pagina.value * ITENS_POR_PAGINA))
const inicioExibicao = computed(() => clientesFiltrados.value.length ? (pagina.value - 1) * ITENS_POR_PAGINA + 1 : 0)
const fimExibicao = computed(() => Math.min(pagina.value * ITENS_POR_PAGINA, clientesFiltrados.value.length))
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
function rotuloFaixa(valor) {
  const faixa = faixas.find((item) => Number(valor || 0) >= item.min && Number(valor || 0) < item.max)
  return faixa?.rotulo || '—'
}
function moeda(valor) {
  return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL', maximumFractionDigits: 0 })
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
