<template>
  <section class="flex flex-col gap-6">
    <div>
      <h2 class="flex items-center gap-2 text-xl font-bold">
        <Sigma class="w-5 h-5 text-blue-700" />
        Estatística da Carteira
      </h2>
      <p class="text-sm text-slate-500 mt-1">
        Calculado pelo serviço de Ciência de Dados (Python) sobre {{ idConsultor ? 'a carteira do consultor selecionado' : 'a carteira inteira' }}.
      </p>
    </div>

    <p v-if="erro" class="rounded-md bg-rose-50 px-4 py-3 text-sm text-rose-700" role="alert">{{ erro }}</p>
    <p v-else-if="!dados" class="text-sm text-slate-500">Calculando...</p>

    <template v-else>
      <!-- Limitações dos dados: sempre visíveis, nunca escondidas -->
      <ul v-if="dados.limitacoes.length" class="rounded-md bg-amber-50 px-4 py-3 text-sm text-amber-800 list-disc list-inside flex flex-col gap-1">
        <li v-for="aviso in dados.limitacoes" :key="aviso">{{ aviso }}</li>
      </ul>

      <template v-if="dados.totalClientes">
        <!-- Tendência central e dispersão do faturamento -->
        <div class="grid grid-cols-2 md:grid-cols-3 xl:grid-cols-6 gap-4">
          <CardIndicador titulo="Média" :valor="moeda(dados.faturamento.media)" />
          <CardIndicador titulo="Mediana" :valor="moeda(dados.faturamento.mediana)" />
          <CardIndicador titulo="Desvio Padrão" :valor="moeda(dados.faturamento.desvioPadrao)" />
          <CardIndicador titulo="1º Quartil (Q1)" :valor="moeda(dados.faturamento.q1)" />
          <CardIndicador titulo="3º Quartil (Q3)" :valor="moeda(dados.faturamento.q3)" />
          <CardIndicador
            titulo="Moda do Nível"
            :valor="dados.modaNivel.join(', ') || '—'"
            :descricao="dados.niveis.map((n) => `${n.nome}: ${porcentagem(n.percentual)}`).join(' · ')"
          />
        </div>

        <!-- Medidas por grupo -->
        <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
          <div v-for="tabela in tabelasPorGrupo" :key="tabela.titulo" class="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
            <h3 class="text-lg font-bold p-6 pb-4">{{ tabela.titulo }}</h3>
            <div class="overflow-x-auto">
              <table class="w-full text-sm">
                <thead class="bg-slate-50 text-slate-500 text-left">
                  <tr>
                    <th class="font-medium px-6 py-3">{{ tabela.coluna }}</th>
                    <th class="font-medium px-6 py-3 text-right">Clientes</th>
                    <th class="font-medium px-6 py-3 text-right">Média</th>
                    <th class="font-medium px-6 py-3 text-right">Mediana</th>
                    <th class="font-medium px-6 py-3 text-right">Desvio Padrão</th>
                  </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                  <tr v-for="linha in tabela.linhas" :key="linha.grupo">
                    <td class="px-6 py-3 font-medium">{{ linha.grupo }}</td>
                    <td class="px-6 py-3 text-right">{{ linha.quantidade }}</td>
                    <td class="px-6 py-3 text-right whitespace-nowrap">{{ moeda(linha.media) }}</td>
                    <td class="px-6 py-3 text-right whitespace-nowrap">{{ moeda(linha.mediana) }}</td>
                    <td class="px-6 py-3 text-right whitespace-nowrap">{{ moeda(linha.desvioPadrao) }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- Os 4 gráficos da ementa -->
        <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
          <div class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-4">
            <h3 class="text-lg font-bold">Contratações por Mês</h3>
            <AreaChart
              v-if="dados.contratacoesPorMes.length"
              class="h-64"
              :rotulos="dados.contratacoesPorMes.map((item) => rotuloMes(item.mes))"
              :valores="dados.contratacoesPorMes.map((item) => item.quantidade)"
              :minimo="0"
            />
            <p v-else class="text-sm text-slate-500">Sem contratos com data de início para montar a série.</p>
          </div>

          <div class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-4">
            <h3 class="text-lg font-bold">Faturamento × Nº de Serviços</h3>
            <ScatterChart
              class="h-64"
              :pontos="dados.dispersao.map((p) => ({ x: p.faturamento, y: p.servicos, rotulo: p.nome }))"
              titulo-x="Faturamento anual"
              titulo-y="Serviços"
              :formatar-x="moedaCurta"
            />
          </div>

          <div class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-4">
            <h3 class="text-lg font-bold">Distribuição do Faturamento</h3>
            <BarChart
              class="h-64"
              :rotulos="dados.histograma.map((faixa) => `${moedaCurta(faixa.inicio)}–${moedaCurta(faixa.fim)}`)"
              :valores="dados.histograma.map((faixa) => faixa.quantidade)"
              nome-serie="Clientes"
            />
          </div>

          <div class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-4">
            <h3 class="text-lg font-bold">Faturamento por Segmento (boxplot)</h3>
            <BoxPlotChart class="h-64" :grupos="dados.faturamentoPorSegmento" :formatar="moedaCurta" />
          </div>
        </div>

        <!-- Testes de hipótese interpretados -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <article v-for="teste in dados.testes" :key="teste.nome" class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-3">
            <div>
              <h3 class="font-bold">{{ teste.nome }}</h3>
              <p class="text-xs text-slate-500">{{ teste.variaveis }}</p>
            </div>
            <p class="text-xs text-slate-500"><span class="font-semibold">H₀:</span> {{ teste.hipoteseNula }}</p>
            <dl v-if="teste.aplicado" class="grid grid-cols-2 gap-2 text-sm">
              <div>
                <dt class="text-xs text-slate-500">Estatística</dt>
                <dd class="font-semibold">{{ decimal(teste.estatistica) }}</dd>
              </div>
              <div>
                <dt class="text-xs text-slate-500">Valor-p (α = {{ decimal(teste.alfa) }})</dt>
                <dd class="font-semibold">{{ decimal(teste.valorP) }}</dd>
              </div>
            </dl>
            <p :class="['text-sm rounded-md px-3 py-2', teste.aplicado ? 'bg-slate-50 text-slate-700' : 'bg-amber-50 text-amber-800']">
              {{ teste.aplicado ? '' : 'Não aplicado: ' }}{{ teste.conclusao }}
            </p>
          </article>
        </div>

        <!-- Associações e quartil superior -->
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-4">
            <h3 class="text-lg font-bold">Média de Serviços por Nível</h3>
            <BarChart
              class="h-48"
              :rotulos="dados.servicosPorNivel.map((n) => `Nível ${n.grupo}`)"
              :valores="dados.servicosPorNivel.map((n) => n.mediaServicos)"
              nome-serie="Serviços por cliente"
            />
          </div>

          <div class="bg-white rounded-xl border border-slate-200 shadow-sm p-6 flex flex-col gap-4">
            <div>
              <h3 class="text-lg font-bold">25% de Maior Faturamento</h3>
              <p class="text-xs text-slate-500">Clientes a partir do 3º quartil ({{ moeda(dados.quartilSuperior.limite) }})</p>
            </div>
            <ul class="divide-y divide-slate-100 text-sm">
              <li v-for="cliente in dados.quartilSuperior.clientes" :key="cliente.nome" class="flex justify-between gap-4 py-2">
                <span class="font-medium">{{ cliente.nome }}</span>
                <span class="whitespace-nowrap">{{ moeda(cliente.faturamento) }}</span>
              </li>
            </ul>
          </div>
        </div>
      </template>
    </template>
  </section>
</template>

<script setup>
// Seção de Ciência de Dados: busca GET /analises (calculado no Python) e mostra medidas, testes e os 4 gráficos
import { ref, computed, watch } from 'vue'
import { Sigma } from 'lucide-vue-next'
import CardIndicador from './CardIndicador.vue'
import AreaChart from './charts/AreaChart.vue'
import BarChart from './charts/BarChart.vue'
import ScatterChart from './charts/ScatterChart.vue'
import BoxPlotChart from './charts/BoxPlotChart.vue'
import { requisitar } from '../services/api'
import { formatarMoeda } from '../utils/formatar'

const props = defineProps({
  // null = carteira inteira
  idConsultor: { type: Number, default: null }
})

const dados = ref(null)
const erro = ref('')

// Recalcula sempre que o filtro de consultor mudar
watch(() => props.idConsultor, async (id) => {
  dados.value = null
  erro.value = ''
  try {
    dados.value = await requisitar(id ? `/analises?consultor=${id}` : '/analises')
  } catch (falha) {
    erro.value = falha.message
  }
}, { immediate: true })

const tabelasPorGrupo = computed(() => [
  { titulo: 'Faturamento por Segmento', coluna: 'Segmento', linhas: dados.value.faturamentoPorSegmento },
  { titulo: 'Faturamento por Nível', coluna: 'Nível', linhas: dados.value.faturamentoPorNivel }
])

// Valor ausente (não calculável com a base) aparece como "—", nunca como zero
const moeda = (valor) => (valor == null ? '—' : formatarMoeda(valor))
const decimal = (valor) => (valor == null ? '—' : valor.toLocaleString('pt-BR', { maximumFractionDigits: 4 }))
const porcentagem = (valor) => `${valor.toLocaleString('pt-BR', { maximumFractionDigits: 1 })}%`
const moedaCurta = (valor) => valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL', notation: 'compact' })

// "2026-01" -> "01/26"
const rotuloMes = (mes) => `${mes.slice(5)}/${mes.slice(2, 4)}`
</script>
