<template>
  <section class="mx-auto flex w-full max-w-7xl flex-col gap-6">
    <header class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div><p class="text-sm font-medium text-blue-700">Carteira de clientes</p><h1 class="mt-1 font-instrument text-2xl font-bold text-slate-900 md:text-3xl">Serviços</h1><p class="mt-1 text-sm text-slate-500">Acompanhe os serviços presentes nos contratos da carteira.</p></div>
      <div class="flex gap-2"><router-link to="/importacao" class="inline-flex items-center gap-2 rounded-md border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"><Upload class="h-4 w-4" /> Importar planilha</router-link><button :disabled="!servicosFiltrados.length" class="inline-flex items-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50" @click="exportar"><Download class="h-4 w-4" /> Exportar</button></div>
    </header>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>

    <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Serviços contratados</p><Layers class="h-5 w-5 text-blue-700" /></div><p class="mt-3 text-2xl font-bold text-slate-900">{{ formatarNumero(servicos.length) }}</p><p class="mt-1 text-xs text-slate-500">Tipos distintos encontrados nos contratos</p></article>
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Contratos registrados</p><FileCheck2 class="h-5 w-5 text-blue-700" /></div><p class="mt-3 text-2xl font-bold text-slate-900">{{ formatarNumero(totalContratos) }}</p><p class="mt-1 text-xs text-slate-500">Associados aos clientes da carteira</p></article>
      <article class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div class="flex items-center justify-between"><p class="text-sm text-slate-500">Mais contratado</p><TrendingUp class="h-5 w-5 text-blue-700" /></div><p class="mt-3 truncate text-2xl font-bold text-slate-900">{{ servicos[0]?.rotulo || '—' }}</p><p class="mt-1 text-xs text-slate-500">{{ servicos[0] ? `${formatarNumero(servicos[0].total)} contratos` : 'Sem contratos registrados' }}</p></article>
    </div>

    <section class="flex flex-col gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:flex-row sm:items-center">
      <label class="relative min-w-0 flex-1"><Search class="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" /><input v-model.trim="busca" type="search" placeholder="Buscar serviço..." class="w-full rounded-md border border-slate-300 py-2.5 pl-9 pr-3 text-sm outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
      <label class="flex items-center gap-2 text-sm text-slate-600">Ordenar
        <select v-model="ordenacao" class="rounded-md border border-slate-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-600"><option value="contratos">Mais contratados</option><option value="nome">Nome</option></select>
      </label>
    </section>

    <section class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      <div class="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 px-5 py-4"><div><h2 class="font-semibold text-slate-900">Serviços da carteira</h2><p class="mt-1 text-xs text-slate-500">Contagem baseada nos contratos registrados no banco.</p></div><span class="rounded-full bg-blue-50 px-3 py-1 text-xs font-medium text-blue-800">{{ servicosFiltrados.length }} {{ servicosFiltrados.length === 1 ? 'serviço' : 'serviços' }}</span></div>
      <div v-if="carregando" class="px-6 py-14 text-center text-sm text-slate-500">Carregando serviços...</div>
      <div v-else-if="!servicosFiltrados.length" class="flex flex-col items-center px-6 py-14 text-center"><span class="rounded-full bg-blue-50 p-3 text-blue-700"><Layers class="h-6 w-6" /></span><h3 class="mt-4 font-semibold text-slate-900">{{ busca ? 'Nenhum serviço encontrado' : 'Ainda não há serviços contratados' }}</h3><p class="mt-1 max-w-md text-sm text-slate-500">{{ busca ? 'Tente outro termo de busca.' : 'Os serviços aparecem aqui quando existem contratos vinculados a clientes. Você pode importar uma planilha para atualizar a carteira.' }}</p><router-link v-if="!busca" to="/importacao" class="mt-4 rounded-md bg-slate-950 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800">Importar dados</router-link></div>
      <div v-else class="overflow-x-auto">
        <table class="w-full min-w-[650px] text-sm"><thead class="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500"><tr><th class="px-5 py-3 font-medium">Serviço</th><th class="px-5 py-3 font-medium">Contratos</th><th class="px-5 py-3 font-medium">Participação</th><th class="px-5 py-3 text-right font-medium">Distribuição</th></tr></thead>
          <tbody class="divide-y divide-slate-100"><tr v-for="(servico, index) in servicosFiltrados" :key="servico.rotulo" class="hover:bg-slate-50"><td class="px-5 py-4"><div class="flex items-center gap-3"><span :class="['flex h-9 w-9 items-center justify-center rounded-lg', index === 0 ? 'bg-blue-100 text-blue-800' : 'bg-slate-100 text-slate-600']"><Layers class="h-4 w-4" /></span><span class="font-medium text-slate-900">{{ servico.rotulo }}</span></div></td><td class="px-5 py-4 font-semibold text-slate-800">{{ formatarNumero(servico.total) }}</td><td class="px-5 py-4 text-slate-600">{{ participacao(servico.total) }}%</td><td class="px-5 py-4"><div class="ml-auto h-2 max-w-56 overflow-hidden rounded-full bg-slate-100"><div class="h-full rounded-full bg-blue-700" :style="{ width: `${largura(servico.total)}%` }"></div></div></td></tr></tbody>
        </table>
      </div>
      <footer v-if="!carregando && servicosFiltrados.length" class="border-t border-slate-100 px-5 py-3 text-xs text-slate-500">A base atual registra nome e quantidade de contratos por serviço.</footer>
    </section>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Download, FileCheck2, Layers, Search, TrendingUp, Upload } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { exportarCSV } from '../utils/exportarCSV'
import { formatarNumero } from '../utils/formatar'

const servicos = ref([])
const totalContratos = ref(0)
const carregando = ref(true)
const erro = ref('')
const busca = ref('')
const ordenacao = ref('contratos')

onMounted(async () => {
  try {
    const dados = await requisitar('/dashboard')
    servicos.value = dados.servicosMaisContratados || []
    totalContratos.value = Number(dados.kpis?.totalContratos || 0)
  } catch (falha) { erro.value = falha.message }
  finally { carregando.value = false }
})

const servicosFiltrados = computed(() => {
  const termo = busca.value.toLocaleLowerCase('pt-BR')
  return servicos.value.filter((item) => item.rotulo?.toLocaleLowerCase('pt-BR').includes(termo)).sort((a, b) =>
    ordenacao.value === 'nome' ? a.rotulo.localeCompare(b.rotulo, 'pt-BR') : b.total - a.total || a.rotulo.localeCompare(b.rotulo, 'pt-BR'))
})
const maiorTotal = computed(() => Math.max(1, ...servicos.value.map((item) => Number(item.total || 0))))
function participacao(total) { return totalContratos.value ? Math.round(Number(total) * 100 / totalContratos.value) : 0 }
function largura(total) { return Math.round(Number(total) * 100 / maiorTotal.value) }
function exportar() { exportarCSV('servicos-datalens.csv', servicosFiltrados.value.map((item) => ({ Serviço: item.rotulo, Contratos: item.total, 'Participação (%)': participacao(item.total) }))) }
</script>
