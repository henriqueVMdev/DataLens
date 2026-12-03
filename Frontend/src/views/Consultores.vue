<template>
  <section class="flex min-w-0 flex-col gap-6">
    <div class="flex flex-col gap-4 xl:flex-row xl:items-center">
      <h1 class="font-instrument shrink-0 text-2xl font-bold">Consultores</h1>
      <label class="relative min-w-0 flex-1 xl:max-w-xl">
        <Search class="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
        <input v-model.trim="filtros.busca" type="search" placeholder="Buscar por nome ou e-mail..."
          class="w-full rounded-full border border-slate-300 bg-white py-2 pl-10 pr-4 text-sm outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100">
      </label>
      <button @click="exportar" :disabled="!consultoresFiltrados.length"
        class="inline-flex shrink-0 items-center justify-center gap-2 bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50">
        <Download class="h-4 w-4" /> Exportar
      </button>
      <button @click="abrirCadastro"
        class="inline-flex shrink-0 items-center justify-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white transition hover:bg-blue-800 focus:outline-none focus:ring-2 focus:ring-blue-300">
        <UserPlus class="h-4 w-4" /> Novo consultor
      </button>
    </div>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>
    <p v-if="sucesso" class="rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800" role="status">{{ sucesso }}</p>

    <section class="rounded-lg border border-slate-300 bg-white p-4 shadow-sm">
      <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-[1fr_1fr_auto] xl:items-end">
        <label class="flex flex-col gap-1.5 text-sm text-slate-600">
          Área de atuação
          <select v-model="filtros.area" :class="classeSelect"><option value="">Todas as áreas</option><option v-for="area in areas" :key="area" :value="area">{{ area }}</option></select>
        </label>
        <label class="flex flex-col gap-1.5 text-sm text-slate-600">
          Situação da meta
          <select v-model="filtros.situacao" :class="classeSelect"><option value="">Todas as situações</option><option v-for="(situacao, chave) in situacoesMeta" :key="chave" :value="chave">{{ situacao.texto }}</option></select>
        </label>
        <button @click="limparFiltros" :disabled="!temFiltro" class="rounded-md border border-slate-300 px-4 py-2.5 text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-40">Limpar Filtros</button>
      </div>
    </section>

    <section class="overflow-hidden rounded-lg border border-slate-300 bg-white shadow-sm">
      <div class="overflow-x-auto">
        <table class="w-full min-w-[950px] table-fixed text-sm">
          <colgroup><col class="w-[250px]"><col class="w-[255px]"><col class="w-[170px]"><col class="w-[125px]"><col class="w-[145px]"><col class="w-[150px]"></colgroup>
          <thead class="bg-slate-100 text-left text-slate-600">
            <tr><th class="px-4 py-3 font-medium">Consultor</th><th class="px-4 py-3 font-medium">E-mail</th><th class="px-4 py-3 font-medium">Área</th><th class="px-4 py-3 text-center font-medium">Clientes ativos</th><th class="px-4 py-3 text-right font-medium">Ticket médio</th><th class="px-4 py-3 text-center font-medium">Situação da meta</th></tr>
          </thead>
          <tbody v-if="carregando"><tr><td colspan="6" class="px-6 py-12 text-center text-slate-500">Carregando consultores...</td></tr></tbody>
          <tbody v-else-if="!consultoresPagina.length"><tr><td colspan="6" class="px-6 py-12 text-center text-slate-500">Nenhum consultor encontrado para esses filtros.</td></tr></tbody>
          <tbody v-else class="divide-y divide-slate-200">
            <tr v-for="consultor in consultoresPagina" :key="consultor.idConsultor" class="hover:bg-slate-50">
              <td class="px-4 py-4"><div class="flex min-w-0 items-center gap-3"><span :class="['flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-xs font-semibold', avatar(consultor.nome)]">{{ iniciais(consultor.nome) }}</span><span class="min-w-0 break-words font-medium text-slate-900">{{ consultor.nome }}</span></div></td>
              <td class="break-all px-4 py-4 text-slate-700">{{ consultor.email }}</td>
              <td class="whitespace-normal px-4 py-4 text-slate-700">{{ consultor.area || '—' }}</td>
              <td class="px-4 py-4 text-center"><span class="inline-flex min-w-7 justify-center rounded-full bg-slate-200 px-2 py-0.5">{{ formatarNumero(consultor.clientesAtivos) }}</span></td>
              <td class="px-4 py-4 text-right text-slate-700">{{ moeda(consultor.ticketMedio) }}</td>
              <td class="px-4 py-4 text-center"><span :class="['inline-flex whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium', situacoesMeta[consultor.situacaoMeta]?.classe || situacoesMeta['sem-dados'].classe]">{{ situacoesMeta[consultor.situacaoMeta]?.texto || situacoesMeta['sem-dados'].texto }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>

      <footer class="flex flex-col gap-3 border-t border-slate-200 px-4 py-3 text-sm text-slate-600 sm:flex-row sm:items-center sm:justify-between">
        <span>Exibindo {{ inicioExibicao }} a {{ fimExibicao }} de {{ formatarNumero(consultoresFiltrados.length) }} consultores</span>
        <nav v-if="totalPaginas > 1" class="flex items-center gap-1" aria-label="Paginação">
          <button class="rounded border border-slate-200 px-2 py-1 disabled:opacity-40" :disabled="pagina === 1" aria-label="Página anterior" @click="pagina--"><ChevronLeft class="h-4 w-4" /></button>
          <button v-for="item in paginasVisiveis" :key="item" :disabled="item === '…'" :class="['min-w-8 rounded px-2 py-1', item === pagina ? 'bg-blue-700 text-white' : 'hover:bg-slate-100']" @click="pagina = item">{{ item }}</button>
          <button class="rounded border border-slate-200 px-2 py-1 disabled:opacity-40" :disabled="pagina === totalPaginas" aria-label="Próxima página" @click="pagina++"><ChevronRight class="h-4 w-4" /></button>
        </nav>
      </footer>
    </section>

    <div v-if="cadastroAberto" class="fixed inset-0 z-[60] flex items-center justify-center overflow-y-auto bg-slate-950/50 p-4 backdrop-blur-sm"
      role="presentation" @click.self="fecharCadastro" @keydown.esc.window="fecharCadastro">
      <section class="my-auto w-full max-w-lg rounded-xl border border-slate-200 bg-white shadow-2xl" role="dialog" aria-modal="true" aria-labelledby="titulo-cadastro">
        <div class="flex items-start justify-between border-b border-slate-200 px-6 py-5">
          <div>
            <h2 id="titulo-cadastro" class="text-lg font-semibold text-slate-900">Cadastrar consultor</h2>
            <p class="mt-1 text-sm text-slate-500">Preencha os dados para adicionar alguém à equipe.</p>
          </div>
          <button type="button" class="rounded-md p-2 text-slate-500 transition hover:bg-slate-100 hover:text-slate-900" aria-label="Fechar formulário" @click="fecharCadastro">
            <X class="h-5 w-5" />
          </button>
        </div>

        <form class="flex flex-col gap-4 px-6 py-5" @submit.prevent="cadastrarConsultor">
          <p v-if="erroCadastro" class="rounded-md border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700" role="alert">{{ erroCadastro }}</p>

          <label class="flex flex-col gap-1.5 text-sm font-medium text-slate-700">
            Nome
            <input v-model.trim="novoConsultor.nome" required maxlength="255" autocomplete="name" placeholder="Nome completo" :class="classeCampo">
          </label>

          <label class="flex flex-col gap-1.5 text-sm font-medium text-slate-700">
            E-mail
            <input v-model.trim="novoConsultor.email" required type="email" maxlength="255" autocomplete="email" placeholder="nome@empresa.com" :class="classeCampo">
          </label>

          <label class="flex flex-col gap-1.5 text-sm font-medium text-slate-700">
            Senha inicial
            <input v-model="novoConsultor.senha" required type="password" minlength="8" autocomplete="new-password" placeholder="Mínimo de 8 caracteres" :class="classeCampo">
          </label>

          <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <label class="flex flex-col gap-1.5 text-sm font-medium text-slate-700">
              Área de atuação
              <input v-model.trim="novoConsultor.area" maxlength="255" placeholder="Ex.: Tecnologia" :class="classeCampo">
            </label>
            <label class="flex flex-col gap-1.5 text-sm font-medium text-slate-700">
              Meta (R$)
              <input v-model="novoConsultor.meta" type="number" min="0" step="0.01" placeholder="Opcional" :class="classeCampo">
            </label>
          </div>

          <div class="mt-2 flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button type="button" class="rounded-md border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50" :disabled="salvando" @click="fecharCadastro">Cancelar</button>
            <button type="submit" class="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white transition hover:bg-blue-800 disabled:cursor-wait disabled:opacity-60" :disabled="salvando">
              {{ salvando ? 'Salvando...' : 'Cadastrar consultor' }}
            </button>
          </div>
        </form>
      </section>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ChevronLeft, ChevronRight, Download, Search, UserPlus, X } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { exportarCSV } from '../utils/exportarCSV'
import { formatarNumero, iniciais } from '../utils/formatar'
import { lerLinhasPorPagina } from '../utils/preferencias'

const itensPorPagina = ref(lerLinhasPorPagina())
const classeSelect = 'w-full rounded-sm border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-blue-600'
const classeCampo = 'w-full rounded-md border border-slate-300 bg-white px-3 py-2.5 text-sm text-slate-900 outline-none transition placeholder:text-slate-400 focus:border-blue-600 focus:ring-2 focus:ring-blue-100'
const coresAvatar = ['bg-slate-900 text-white', 'bg-blue-600 text-white', 'bg-slate-200 text-slate-700', 'bg-indigo-700 text-white']
const situacoesMeta = {
  acima: { texto: 'Acima da meta', classe: 'bg-emerald-100 text-emerald-800' },
  'na-meta': { texto: 'Na meta', classe: 'bg-blue-100 text-blue-800' },
  atencao: { texto: 'Atenção', classe: 'bg-amber-100 text-amber-800' },
  'sem-dados': { texto: 'Sem dados', classe: 'bg-slate-200 text-slate-700' }
}

const consultores = ref([])
const erro = ref('')
const sucesso = ref('')
const carregando = ref(true)
const pagina = ref(1)
const filtros = reactive({ busca: '', area: '', situacao: '' })
const cadastroAberto = ref(false)
const salvando = ref(false)
const erroCadastro = ref('')
const novoConsultor = reactive({ nome: '', email: '', senha: '', area: '', meta: '' })

onMounted(async () => {
  try {
    consultores.value = await requisitar('/consultores')
  } catch (falha) {
    erro.value = falha.message
  } finally {
    carregando.value = false
  }
})

const areas = computed(() => [...new Set(consultores.value.map((consultor) => consultor.area).filter(Boolean))].sort((a, b) => a.localeCompare(b, 'pt-BR')))
const temFiltro = computed(() => Object.values(filtros).some(Boolean))
const consultoresFiltrados = computed(() => {
  const termo = filtros.busca.toLocaleLowerCase('pt-BR')
  return consultores.value.filter((consultor) =>
    (!termo || `${consultor.nome} ${consultor.email}`.toLocaleLowerCase('pt-BR').includes(termo)) &&
    (!filtros.area || consultor.area === filtros.area) &&
    (!filtros.situacao || consultor.situacaoMeta === filtros.situacao)
  ).sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'))
})
const totalPaginas = computed(() => Math.max(1, Math.ceil(consultoresFiltrados.value.length / itensPorPagina.value)))
const consultoresPagina = computed(() => consultoresFiltrados.value.slice((pagina.value - 1) * itensPorPagina.value, pagina.value * itensPorPagina.value))
const inicioExibicao = computed(() => consultoresFiltrados.value.length ? (pagina.value - 1) * itensPorPagina.value + 1 : 0)
const fimExibicao = computed(() => Math.min(pagina.value * itensPorPagina.value, consultoresFiltrados.value.length))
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

function moeda(valor) {
  if (valor == null) return '—'
  return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL', maximumFractionDigits: 0 })
}
function avatar(nome) {
  const codigoCor = [...nome].reduce((soma, caractere) => soma + caractere.charCodeAt(0), 0)
  return coresAvatar[codigoCor % coresAvatar.length]
}
function limparFiltros() {
  Object.assign(filtros, { busca: '', area: '', situacao: '' })
}
function abrirCadastro() {
  erroCadastro.value = ''
  sucesso.value = ''
  cadastroAberto.value = true
}
function fecharCadastro() {
  if (salvando.value) return
  cadastroAberto.value = false
  erroCadastro.value = ''
}
function limparFormularioCadastro() {
  Object.assign(novoConsultor, { nome: '', email: '', senha: '', area: '', meta: '' })
}
async function cadastrarConsultor() {
  salvando.value = true
  erroCadastro.value = ''
  erro.value = ''
  sucesso.value = ''
  try {
    const criado = await requisitar('/consultores', {
      method: 'POST',
      body: JSON.stringify({
        ...novoConsultor,
        meta: novoConsultor.meta === '' ? null : Number(novoConsultor.meta)
      })
    })
    consultores.value = [...consultores.value, criado]
    cadastroAberto.value = false
    limparFormularioCadastro()
    sucesso.value = `${criado.nome} foi cadastrado com sucesso.`
  } catch (falha) {
    erroCadastro.value = falha.message
  } finally {
    salvando.value = false
  }
}
function exportar() {
  exportarCSV('consultores-datalens.csv', consultoresFiltrados.value.map((consultor) => ({
    Nome: consultor.nome,
    Email: consultor.email,
    Área: consultor.area,
    'Clientes ativos': consultor.clientesAtivos,
    'Ticket médio': consultor.ticketMedio,
    'Situação da meta': situacoesMeta[consultor.situacaoMeta]?.texto || situacoesMeta['sem-dados'].texto
  })))
}
</script>
