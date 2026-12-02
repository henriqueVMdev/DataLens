<template>
  <section class="flex min-w-0 flex-col gap-6">
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <h1 class="font-instrument text-2xl font-bold">Qualidade da Base</h1>
        <p class="mt-1 text-sm text-slate-500">Visão analítica da saúde e integridade dos dados de clientes.</p>
      </div>
      <router-link to="/importacao" class="inline-flex shrink-0 items-center justify-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800">
        <WandSparkles class="h-4 w-4" /> Tratar nova planilha
      </router-link>
    </div>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>

    <div v-if="carregando" class="rounded-lg border border-slate-200 bg-white px-6 py-16 text-center text-sm text-slate-500">Analisando a qualidade da base...</div>
    <template v-else>
      <div class="grid gap-4 lg:grid-cols-[minmax(230px,0.85fr)_minmax(0,2fr)]">
        <section class="flex flex-col items-center rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
          <div class="flex w-full items-center justify-between"><h2 class="font-semibold text-slate-900">Score de Qualidade</h2><Info class="h-4 w-4 text-slate-400" :aria-label="`Score calculado pela proporção de registros completos: ${totalClientes} clientes na base`" /></div>
          <div class="relative mt-7 flex h-40 w-40 items-center justify-center">
            <svg viewBox="0 0 120 120" class="h-full w-full -rotate-90" role="img" :aria-label="`Qualidade da base: ${scoreQualidade}%`">
              <circle cx="60" cy="60" r="48" fill="none" stroke="#e2e8f0" stroke-width="8" />
              <circle cx="60" cy="60" r="48" fill="none" :stroke="corScore" stroke-width="8" stroke-linecap="round" :stroke-dasharray="circunferencia" :stroke-dashoffset="deslocamentoScore" class="transition-all duration-500" />
            </svg>
            <div class="absolute text-center"><p class="text-3xl font-bold text-slate-900">{{ scoreQualidade }}%</p><p class="mt-1 text-xs text-emerald-600">{{ diferencaCompleta }}% completos</p></div>
          </div>
          <div class="mt-6 w-full border-t border-slate-100 pt-4 text-center">
            <span :class="['inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-medium', classeFaixaScore]"><span class="h-1.5 w-1.5 rounded-full bg-current"></span>{{ faixaScore }}</span>
            <p class="mt-2 text-xs text-slate-500">Base atual: {{ formatarNumero(totalClientes) }} clientes</p>
          </div>
        </section>

        <div class="grid gap-4 sm:grid-cols-3 lg:grid-rows-[auto_minmax(0,1fr)]">
          <article class="rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
            <div class="flex items-start justify-between"><span class="rounded-md bg-blue-50 p-2 text-blue-700"><ListChecks class="h-4 w-4" /></span><span class="rounded bg-emerald-50 px-1.5 py-0.5 text-xs text-emerald-700">{{ percentualCompletos }}%</span></div>
            <p class="mt-4 text-xs font-medium uppercase tracking-wide text-slate-500">Registros completos</p><p class="mt-1 text-2xl font-bold text-slate-900">{{ formatarNumero(registrosCompletos) }}</p><p class="mt-1 text-xs text-slate-500">{{ formatarNumero(totalClientes) }} registros analisados</p>
          </article>
          <article class="rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
            <div class="flex items-start justify-between"><span class="rounded-md bg-violet-50 p-2 text-violet-700"><Copy class="h-4 w-4" /></span><span class="rounded bg-slate-100 px-1.5 py-0.5 text-xs text-slate-600">{{ percentualDuplicados }}%</span></div>
            <p class="mt-4 text-xs font-medium uppercase tracking-wide text-slate-500">Possíveis duplicidades</p><p class="mt-1 text-2xl font-bold text-slate-900">{{ formatarNumero(duplicidades) }}</p><p class="mt-1 text-xs text-slate-500">Nomes repetidos para revisão</p>
          </article>
          <article class="rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
            <div class="flex items-start justify-between"><span class="rounded-md bg-rose-50 p-2 text-rose-700"><TriangleAlert class="h-4 w-4" /></span><span class="rounded bg-rose-50 px-1.5 py-0.5 text-xs text-rose-700">{{ percentualInconsistentes }}%</span></div>
            <p class="mt-4 text-xs font-medium uppercase tracking-wide text-slate-500">Dados inconsistentes</p><p class="mt-1 text-2xl font-bold text-slate-900">{{ formatarNumero(registrosInconsistentes) }}</p><p class="mt-1 text-xs text-slate-500">Registros com campos para revisar</p>
          </article>

          <article class="rounded-lg border border-slate-200 bg-white p-5 shadow-sm sm:col-span-3">
            <div class="flex flex-wrap items-center justify-between gap-3"><div><h2 class="font-semibold text-slate-900">Completude por campo</h2><p class="mt-1 text-xs text-slate-500">Percentual de clientes com cada informação preenchida</p></div><span class="rounded bg-slate-100 px-2 py-1 text-xs text-slate-600">Visão atual</span></div>
            <div class="mt-5 grid gap-x-6 gap-y-4 sm:grid-cols-2">
              <div v-for="campo in completudeCampos" :key="campo.nome">
                <div class="mb-1.5 flex items-center justify-between gap-3 text-xs"><span class="text-slate-600">{{ campo.nome }}</span><span class="font-medium text-slate-700">{{ campo.percentual }}%</span></div>
                <div class="h-2 overflow-hidden rounded-full bg-slate-100"><div class="h-full rounded-full transition-all" :class="campo.percentual >= 90 ? 'bg-emerald-500' : campo.percentual >= 70 ? 'bg-amber-400' : 'bg-rose-500'" :style="{ width: `${campo.percentual}%` }"></div></div>
              </div>
            </div>
          </article>
        </div>
      </div>

      <section class="overflow-hidden rounded-lg border border-slate-200 bg-white shadow-sm">
        <div class="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 px-5 py-4">
          <div><h2 class="flex items-center gap-2 font-semibold text-slate-900"><ListChecks class="h-4 w-4 text-slate-500" /> Problemas mais frequentes</h2><p class="mt-1 text-xs text-slate-500">Ocorrências identificadas nos dados disponíveis da carteira.</p></div>
          <router-link to="/clientes" class="text-xs font-medium text-blue-700 hover:underline">Ver clientes</router-link>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full min-w-[650px] text-sm">
            <thead class="bg-slate-50 text-left text-xs text-slate-500"><tr><th class="px-5 py-3 font-medium">Tipo de anomalia</th><th class="px-5 py-3 font-medium">Impacto</th><th class="px-5 py-3 text-right font-medium">Ocorrências</th><th class="px-5 py-3 text-right font-medium">Ação</th></tr></thead>
            <tbody v-if="!problemas.length"><tr><td colspan="4" class="px-5 py-10 text-center text-sm text-slate-500">Nenhuma anomalia encontrada nos campos analisados.</td></tr></tbody>
            <tbody v-else class="divide-y divide-slate-100">
              <tr v-for="problema in problemas" :key="problema.nome" class="hover:bg-slate-50">
                <td class="px-5 py-3.5"><span class="mr-2 inline-block h-2 w-2 rounded-full" :class="corImpacto[problema.impacto]"></span>{{ problema.nome }}</td>
                <td class="px-5 py-3.5"><span :class="['rounded px-2 py-0.5 text-xs font-medium', classeImpacto[problema.impacto]]">{{ problema.impacto }}</span></td>
                <td class="px-5 py-3.5 text-right text-slate-600">{{ formatarNumero(problema.ocorrencias) }}</td>
                <td class="px-5 py-3.5 text-right"><router-link to="/clientes" class="text-xs font-medium text-blue-700 hover:underline">Revisar</router-link></td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
      <p class="text-xs text-slate-400">As verificações são calculadas no navegador a partir dos campos recebidos pela API. Duplicidades por nome são sugestões para revisão, não remoções automáticas.</p>
    </template>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Copy, Info, ListChecks, TriangleAlert, WandSparkles } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { formatarNumero } from '../utils/formatar'

const camposObrigatorios = ['codigoCliente', 'nome', 'segmento', 'nivel', 'consultor', 'faturamento']
const circunferencia = 2 * Math.PI * 48
const corImpacto = { Alto: 'bg-rose-600', Médio: 'bg-amber-500', Baixo: 'bg-slate-400' }
const classeImpacto = { Alto: 'bg-rose-50 text-rose-700', Médio: 'bg-amber-50 text-amber-700', Baixo: 'bg-slate-100 text-slate-600' }
const clientes = ref([])
const erro = ref('')
const carregando = ref(true)

onMounted(async () => {
  try {
    clientes.value = await requisitar('/clientes')
  } catch (falha) {
    erro.value = falha.message
  } finally {
    carregando.value = false
  }
})

const totalClientes = computed(() => clientes.value.length)
const registrosCompletos = computed(() => clientes.value.filter((cliente) => camposObrigatorios.every((campo) => preenchido(cliente[campo])) && nivelValido(cliente.nivel) && Number(cliente.faturamento) >= 0).length)
const scoreQualidade = computed(() => totalClientes.value ? Math.round((registrosCompletos.value / totalClientes.value) * 100) : 0)
const deslocamentoScore = computed(() => circunferencia * (1 - scoreQualidade.value / 100))
const diferencaCompleta = computed(() => totalClientes.value ? Math.round((registrosCompletos.value / totalClientes.value) * 100) : 0)
const percentualCompletos = computed(() => diferencaCompleta.value)
const corScore = computed(() => !totalClientes.value ? '#cbd5e1' : scoreQualidade.value >= 90 ? '#34d399' : scoreQualidade.value >= 70 ? '#fbbf24' : '#f43f5e')
const faixaScore = computed(() => !totalClientes.value ? 'Sem dados' : scoreQualidade.value >= 90 ? 'Status: Excelente' : scoreQualidade.value >= 70 ? 'Status: Atenção' : 'Status: Crítico')
const classeFaixaScore = computed(() => !totalClientes.value ? 'bg-slate-100 text-slate-600' : scoreQualidade.value >= 90 ? 'bg-emerald-50 text-emerald-700' : scoreQualidade.value >= 70 ? 'bg-amber-50 text-amber-700' : 'bg-rose-50 text-rose-700')
const duplicidades = computed(() => {
  const nomes = new Map()
  for (const cliente of clientes.value) {
    const nome = normalizar(cliente.nome)
    if (nome) nomes.set(nome, (nomes.get(nome) || 0) + 1)
  }
  return [...nomes.values()].reduce((total, quantidade) => total + Math.max(0, quantidade - 1), 0)
})
const registrosInconsistentes = computed(() => clientes.value.filter((cliente) => !preenchido(cliente.codigoCliente) || !preenchido(cliente.segmento) || !preenchido(cliente.nivel) || !preenchido(cliente.faturamento) || !preenchido(cliente.consultor) || !nivelValido(cliente.nivel) || Number(cliente.faturamento) < 0).length)
const percentualDuplicados = computed(() => percentual(duplicidades.value))
const percentualInconsistentes = computed(() => percentual(registrosInconsistentes.value))

const completudeCampos = computed(() => [
  { nome: 'Código do cliente', valor: clientes.value.filter((cliente) => preenchido(cliente.codigoCliente)).length },
  { nome: 'Nome', valor: clientes.value.filter((cliente) => preenchido(cliente.nome)).length },
  { nome: 'Segmento', valor: clientes.value.filter((cliente) => preenchido(cliente.segmento)).length },
  { nome: 'Nível', valor: clientes.value.filter((cliente) => nivelValido(cliente.nivel)).length },
  { nome: 'Consultor responsável', valor: clientes.value.filter((cliente) => preenchido(cliente.consultor)).length },
  { nome: 'Faturamento', valor: clientes.value.filter((cliente) => preenchido(cliente.faturamento) && Number(cliente.faturamento) >= 0).length }
].map((campo) => ({ ...campo, percentual: totalClientes.value ? Math.round((campo.valor / totalClientes.value) * 100) : 0 })))

const problemas = computed(() => {
  const ocorrencias = [
    { nome: 'Código do cliente ausente', ocorrencias: clientes.value.filter((cliente) => !preenchido(cliente.codigoCliente)).length, impacto: 'Alto' },
    { nome: 'Segmento não informado', ocorrencias: clientes.value.filter((cliente) => !preenchido(cliente.segmento)).length, impacto: 'Médio' },
    { nome: 'Consultor responsável ausente', ocorrencias: clientes.value.filter((cliente) => !preenchido(cliente.consultor)).length, impacto: 'Médio' },
    { nome: 'Faturamento ausente ou inválido', ocorrencias: clientes.value.filter((cliente) => !preenchido(cliente.faturamento) || Number(cliente.faturamento) < 0).length, impacto: 'Alto' },
    { nome: 'Nível fora do padrão (A, B ou C)', ocorrencias: clientes.value.filter((cliente) => preenchido(cliente.nivel) && !nivelValido(cliente.nivel)).length, impacto: 'Médio' },
    { nome: 'Nomes potencialmente duplicados', ocorrencias: duplicidades.value, impacto: 'Baixo' }
  ]
  return ocorrencias.filter((problema) => problema.ocorrencias > 0).sort((a, b) => prioridadeImpacto(a.impacto) - prioridadeImpacto(b.impacto) || b.ocorrencias - a.ocorrencias)
})

function preenchido(valor) {
  return valor !== null && valor !== undefined && String(valor).trim() !== ''
}
function nivelValido(nivel) {
  return ['A', 'B', 'C'].includes(String(nivel || '').toUpperCase())
}
function normalizar(valor) {
  return String(valor || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').trim().toLocaleLowerCase('pt-BR').replace(/\s+/g, ' ')
}
function percentual(valor) {
  return totalClientes.value ? Math.round((valor / totalClientes.value) * 100) : 0
}
function prioridadeImpacto(impacto) {
  return { Alto: 0, Médio: 1, Baixo: 2 }[impacto]
}
</script>
