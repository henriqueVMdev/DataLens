<template>
  <section class="flex min-w-0 flex-col gap-6">
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <h1 class="font-instrument text-2xl font-bold">Qualidade dos Dados</h1>
        <p class="mt-1 text-sm text-slate-500">Resultado real dos envios de planilha e limitações da base gravada.</p>
      </div>
      <router-link to="/importacao" class="inline-flex shrink-0 items-center justify-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800">
        <WandSparkles class="h-4 w-4" /> Tratar nova planilha
      </router-link>
    </div>

    <p v-if="erro" class="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>

    <div v-if="carregando" class="rounded-lg border border-slate-200 bg-white px-6 py-16 text-center text-sm text-slate-500">Carregando...</div>
    <template v-else-if="!erro">
      <!-- Envios recentes por resultado (telemetria) -->
      <div class="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <CardIndicador titulo="Envios recentes" :valor="formatarNumero(envios.length)" descricao="últimos 20 registrados" :icone="FileSpreadsheet" />
        <CardIndicador titulo="Aceitos" :valor="formatarNumero(contar('SUCESSO'))" :descricao="`${formatarNumero(registrosAceitos)} registros gravados`" :icone="CircleCheck" />
        <CardIndicador titulo="Recusados na validação" :valor="formatarNumero(contar('FALHA_VALIDACAO'))" descricao="planilha com problemas, nada gravado" :icone="TriangleAlert" />
        <CardIndicador titulo="Falhas técnicas" :valor="formatarNumero(contar('FALHA_PROCESSAMENTO') + contar('FALHA_GRAVACAO'))" descricao="processamento ou gravação" :icone="ServerCrash" />
      </div>

      <!-- Limitações da base gravada: o que fica fora das análises -->
      <section class="rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
        <h2 class="flex items-center gap-2 font-semibold text-slate-900"><ListChecks class="h-4 w-4 text-slate-500" /> Limitações da base gravada</h2>
        <ul v-if="limitacoes.length" class="mt-3 flex list-inside list-disc flex-col gap-1.5 text-sm text-amber-800">
          <li v-for="aviso in limitacoes" :key="aviso">{{ aviso }}</li>
        </ul>
        <p v-else class="mt-3 text-sm text-slate-500">
          {{ kpis.totalClientes ? 'Nenhuma limitação encontrada nos campos verificados (faturamento e data de contratação).' : 'Nenhum cliente gravado ainda.' }}
        </p>
      </section>

      <!-- Histórico dos envios -->
      <section class="overflow-hidden rounded-lg border border-slate-200 bg-white shadow-sm">
        <div class="border-b border-slate-200 px-5 py-4">
          <h2 class="font-semibold text-slate-900">Envios recentes</h2>
          <p class="mt-1 text-xs text-slate-500">Os problemas de cada planilha recusada aparecem na tela de Importação no momento do envio.</p>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full min-w-[650px] text-sm">
            <thead class="bg-slate-50 text-left text-xs text-slate-500">
              <tr>
                <th class="px-5 py-3 font-medium">Data</th>
                <th class="px-5 py-3 font-medium">Arquivo</th>
                <th class="px-5 py-3 font-medium">Consultor</th>
                <th class="px-5 py-3 text-right font-medium">Registros</th>
                <th class="px-5 py-3 text-right font-medium">Resultado</th>
              </tr>
            </thead>
            <tbody v-if="!envios.length"><tr><td colspan="5" class="px-5 py-10 text-center text-slate-500">Nenhuma planilha enviada ainda.</td></tr></tbody>
            <tbody v-else class="divide-y divide-slate-100">
              <tr v-for="envio in envios" :key="envio.idTelemetria" class="hover:bg-slate-50">
                <td class="whitespace-nowrap px-5 py-3 text-slate-600">{{ formatarData(envio.dataUpload) }}</td>
                <td class="px-5 py-3 font-medium">{{ envio.nomeArquivo }}</td>
                <td class="px-5 py-3 text-slate-600">{{ envio.consultor }}</td>
                <td class="px-5 py-3 text-right text-slate-600">{{ formatarNumero(envio.registrosProcessados ?? 0) }}</td>
                <td class="px-5 py-3 text-right">
                  <span :class="['whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium', envio.status === 'SUCESSO' ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700']">
                    {{ TEXTO_STATUS[envio.status] ?? envio.status }}
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </section>
</template>

<script setup>
// Qualidade dos dados com o que o sistema registra de fato: resultado de cada envio (telemetria)
// e campos que ficaram vazios na base gravada. Sem score nem limites inventados.
import { computed, onMounted, ref } from 'vue'
import { CircleCheck, FileSpreadsheet, ListChecks, ServerCrash, TriangleAlert, WandSparkles } from 'lucide-vue-next'
import CardIndicador from '../components/CardIndicador.vue'
import { requisitar } from '../services/api'
import { formatarNumero } from '../utils/formatar'

// mesmos textos da tela de Importação
const TEXTO_STATUS = {
  SUCESSO: 'Concluída',
  FALHA_VALIDACAO: 'Com erros',
  FALHA_PROCESSAMENTO: 'Falha no processamento',
  FALHA_GRAVACAO: 'Falha ao gravar'
}

const envios = ref([]) // GET /importacoes (últimos 20)
const kpis = ref({}) // GET /dashboard: total de contratos e quantos estão sem data
const clientes = ref([]) // GET /clientes: para contar quem está sem faturamento
const erro = ref('')
const carregando = ref(true)

onMounted(async () => {
  try {
    const [historico, dashboard, listaClientes] = await Promise.all([
      requisitar('/importacoes'), requisitar('/dashboard'), requisitar('/clientes')
    ])
    envios.value = historico
    kpis.value = dashboard.kpis
    clientes.value = listaClientes
  } catch (falha) {
    erro.value = falha.message
  } finally {
    carregando.value = false
  }
})

const contar = (status) => envios.value.filter((envio) => envio.status === status).length
const registrosAceitos = computed(() => envios.value
  .filter((envio) => envio.status === 'SUCESSO')
  .reduce((total, envio) => total + (envio.registrosProcessados ?? 0), 0))

// avisos só quando o problema existe na base
const limitacoes = computed(() => {
  const avisos = []
  const semFaturamento = clientes.value.filter((cliente) => cliente.faturamento == null).length
  if (semFaturamento) {
    avisos.push(`${formatarNumero(semFaturamento)} de ${formatarNumero(clientes.value.length)} cliente(s) sem faturamento: ficam fora das médias e das análises de faturamento.`)
  }
  if (kpis.value.contratosSemData) {
    avisos.push(`${formatarNumero(kpis.value.contratosSemData)} de ${formatarNumero(kpis.value.totalContratos)} contrato(s) sem data de contratação: ficam fora da evolução das contratações.`)
  }
  return avisos
})

const formatarData = (data) => new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
</script>
