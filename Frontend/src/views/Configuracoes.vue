<template>
  <section class="mx-auto flex w-full max-w-5xl flex-col gap-6">
    <header>
      <h1 class="font-instrument text-2xl font-bold text-slate-900">Configurações</h1>
      <p class="mt-1 text-sm text-slate-500">Gerencie sua sessão e as preferências de uso do DataLens.</p>
    </header>

    <p v-if="mensagem" class="rounded-lg border px-4 py-3 text-sm" :class="erro ? 'border-rose-200 bg-rose-50 text-rose-700' : 'border-emerald-200 bg-emerald-50 text-emerald-700'" role="status">{{ mensagem }}</p>

    <section class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      <div class="flex items-start gap-4 border-b border-slate-100 px-5 py-5 sm:px-6">
        <span class="rounded-lg bg-blue-50 p-2.5 text-blue-700"><UserRound class="h-5 w-5" /></span>
        <div><h2 class="font-semibold text-slate-900">Perfil e segurança</h2><p class="mt-1 text-sm text-slate-500">Atualize seu nome e sua senha.</p></div>
      </div>
      <div class="grid gap-6 px-5 py-6 sm:px-6 lg:grid-cols-[minmax(220px,0.8fr)_minmax(0,1.4fr)]">
        <div class="flex flex-col items-center rounded-lg bg-slate-50 p-5 text-center">
          <span class="flex h-24 w-24 items-center justify-center rounded-full border-4 border-white bg-blue-700 text-xl font-semibold text-white shadow-sm">{{ iniciais(nome || sessao?.nome || 'Usuário') }}</span>
          <p class="mt-3 max-w-full truncate font-semibold text-slate-900">{{ nome || sessao?.nome || 'Consultor' }}</p>
          <p class="mt-1 max-w-full break-all text-xs text-slate-500">{{ perfil?.email || 'Carregando conta...' }}</p>
          <p class="mt-2 text-xs text-slate-500">Consultor {{ sessao?.idConsultor ?? '—' }}</p>
          <button class="mt-6 inline-flex items-center gap-2 border-t border-slate-200 pt-5 text-sm font-medium text-slate-600 hover:text-rose-700" @click="sair"><LogOut class="h-4 w-4" /> Encerrar sessão</button>
        </div>

        <div class="flex flex-col gap-6">
          <form class="flex flex-col gap-4" @submit.prevent="salvarNome">
            <div><h3 class="font-medium text-slate-900">Nome de exibição</h3><p class="mt-1 text-xs text-slate-500">Esse nome aparece no menu e na sua sessão.</p></div>
            <label class="flex flex-col gap-1.5 text-sm text-slate-600">Nome completo<input v-model.trim="nome" required maxlength="255" autocomplete="name" class="rounded-md border border-slate-300 px-3 py-2.5 text-sm text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
            <div><button class="inline-flex items-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50" :disabled="salvandoPerfil || !nome.trim()"><Save class="h-4 w-4" />{{ salvandoPerfil ? 'Salvando...' : 'Salvar nome' }}</button></div>
          </form>

          <form class="flex flex-col gap-4 border-t border-slate-100 pt-5" @submit.prevent="salvarSenha">
            <div><h3 class="font-medium text-slate-900">Alterar senha</h3><p class="mt-1 text-xs text-slate-500">Confirme sua senha atual. A nova senha deve ter pelo menos 8 caracteres.</p></div>
            <label class="flex flex-col gap-1.5 text-sm text-slate-600">Senha atual<input v-model="senhaAtual" type="password" autocomplete="current-password" class="rounded-md border border-slate-300 px-3 py-2.5 text-sm text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
            <div class="grid gap-4 sm:grid-cols-2">
              <label class="flex flex-col gap-1.5 text-sm text-slate-600">Nova senha<input v-model="novaSenha" type="password" autocomplete="new-password" minlength="8" class="rounded-md border border-slate-300 px-3 py-2.5 text-sm text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
              <label class="flex flex-col gap-1.5 text-sm text-slate-600">Confirmar nova senha<input v-model="confirmarSenha" type="password" autocomplete="new-password" minlength="8" class="rounded-md border border-slate-300 px-3 py-2.5 text-sm text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100"></label>
            </div>
            <div><button class="inline-flex items-center gap-2 rounded-md border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50" :disabled="salvandoPerfil || !senhaAtual || !novaSenha || !confirmarSenha"><KeyRound class="h-4 w-4" />{{ salvandoPerfil ? 'Atualizando...' : 'Atualizar senha' }}</button></div>
          </form>
        </div>
      </div>
    </section>

    <section class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      <div class="flex items-start gap-4 border-b border-slate-100 px-5 py-5 sm:px-6">
        <span class="rounded-lg bg-violet-50 p-2.5 text-violet-700"><Rows3 class="h-5 w-5" /></span>
        <div><h2 class="font-semibold text-slate-900">Preferências de exibição</h2><p class="mt-1 text-sm text-slate-500">Ajuste a quantidade de registros exibidos nas listas.</p></div>
      </div>
      <form class="flex flex-col gap-5 px-5 py-5 sm:px-6" @submit.prevent="salvar">
        <label class="flex max-w-lg flex-col gap-1.5 text-sm font-medium text-slate-700">
          Linhas por página
          <select v-model.number="linhasPorPagina" class="w-full rounded-md border border-slate-300 bg-white px-3 py-2.5 text-sm font-normal text-slate-900 outline-none focus:border-blue-600 focus:ring-2 focus:ring-blue-100">
            <option :value="10">10 registros</option>
            <option :value="20">20 registros</option>
            <option :value="50">50 registros</option>
          </select>
          <span class="text-xs font-normal text-slate-500">Aplicado às telas de Clientes, Consultores e Análises. A preferência fica salva neste navegador.</span>
        </label>
        <div class="flex flex-wrap items-center gap-3 border-t border-slate-100 pt-4">
          <button type="submit" class="inline-flex items-center gap-2 rounded-md bg-slate-950 px-4 py-2.5 text-sm font-medium text-white hover:bg-slate-800"><Save class="h-4 w-4" /> Salvar preferências</button>
          <button type="button" class="inline-flex items-center gap-2 rounded-md border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50" @click="restaurar"><RotateCcw class="h-4 w-4" /> Restaurar padrão</button>
        </div>
      </form>
    </section>

    <section class="flex items-start gap-3 rounded-lg border border-slate-200 bg-slate-50 p-4 text-sm text-slate-600">
      <ShieldCheck class="mt-0.5 h-5 w-5 shrink-0 text-emerald-700" />
      <div><p class="font-medium text-slate-800">Acesso protegido</p><p class="mt-1 leading-5">As páginas internas exigem autenticação. Encerre a sessão ao usar um computador compartilhado.</p></div>
    </section>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { KeyRound, LogOut, RotateCcw, Rows3, Save, ShieldCheck, UserRound } from 'lucide-vue-next'
import { atualizarSessao, encerrarSessao, lerSessao, requisitar } from '../services/api'
import { iniciais } from '../utils/formatar'
import { lerLinhasPorPagina, restaurarPreferencias, salvarLinhasPorPagina } from '../utils/preferencias'

const router = useRouter()
const sessao = ref(lerSessao())
const perfil = ref(null)
const nome = ref(sessao.value?.nome || '')
const senhaAtual = ref('')
const novaSenha = ref('')
const confirmarSenha = ref('')
const salvandoPerfil = ref(false)
const linhasPorPagina = ref(lerLinhasPorPagina())
const mensagem = ref('')
const erro = ref(false)

onMounted(async () => {
  try {
    perfil.value = await requisitar('/perfil')
    nome.value = perfil.value.nome
    atualizarSessao({ nome: perfil.value.nome })
  } catch (falha) {
    erro.value = true
    mensagem.value = falha.message || 'Não foi possível carregar seu perfil.'
  }
})

async function salvarNome() {
  if (!nome.value.trim()) return
  salvandoPerfil.value = true
  try {
    perfil.value = await requisitar('/perfil', { method: 'PUT', body: JSON.stringify({ nome: nome.value.trim() }) })
    nome.value = perfil.value.nome
    atualizarSessao({ nome: perfil.value.nome })
    erro.value = false
    mensagem.value = 'Nome atualizado com sucesso.'
  } catch (falha) {
    erro.value = true
    mensagem.value = falha.message
  } finally {
    salvandoPerfil.value = false
  }
}

async function salvarSenha() {
  if (!senhaAtual.value || novaSenha.value.length < 8) {
    erro.value = true
    mensagem.value = 'Informe a senha atual e uma nova senha com pelo menos 8 caracteres.'
    return
  }
  if (novaSenha.value !== confirmarSenha.value) {
    erro.value = true
    mensagem.value = 'A confirmação não corresponde à nova senha.'
    return
  }

  salvandoPerfil.value = true
  try {
    perfil.value = await requisitar('/perfil', { method: 'PUT', body: JSON.stringify({ nome: nome.value.trim(), senhaAtual: senhaAtual.value, novaSenha: novaSenha.value }) })
    senhaAtual.value = ''
    novaSenha.value = ''
    confirmarSenha.value = ''
    erro.value = false
    mensagem.value = 'Senha atualizada com sucesso.'
  } catch (falha) {
    erro.value = true
    mensagem.value = falha.message
  } finally {
    salvandoPerfil.value = false
  }
}

function salvar() {
  try {
    salvarLinhasPorPagina(linhasPorPagina.value)
    erro.value = false
    mensagem.value = 'Preferências salvas. Elas serão aplicadas ao abrir as listas.'
  } catch {
    erro.value = true
    mensagem.value = 'Não foi possível salvar as preferências neste navegador.'
  }
}

function restaurar() {
  try {
    restaurarPreferencias()
    linhasPorPagina.value = 10
    erro.value = false
    mensagem.value = 'Preferências restauradas para o padrão de 10 registros.'
  } catch {
    erro.value = true
    mensagem.value = 'Não foi possível restaurar as preferências neste navegador.'
  }
}

function sair() {
  encerrarSessao()
  router.replace('/login')
}
</script>
