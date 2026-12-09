<template>
  <main class="min-h-screen grid lg:grid-cols-2 bg-slate-50 text-slate-900">
    <!-- Formulário de criação de conta do consultor -->
    <section class="flex flex-col justify-center px-6 py-12 sm:px-12 lg:px-16 xl:px-24">
      <div class="w-full max-w-md mx-auto">
        <router-link
          to="/login"
          class="inline-flex items-center gap-2 mb-10 text-sm font-medium text-slate-500 hover:text-slate-900 duration-200"
        >
          <ArrowLeft class="w-4 h-4" />
          Voltar para o login
        </router-link>

        <router-link to="/" class="flex items-center gap-3">
          <span class="w-10 h-10 rounded-md bg-slate-900 text-white flex items-center justify-center">
            <ChartColumn class="w-5 h-5" />
          </span>
          <span class="font-instrument text-3xl font-bold">DataLens</span>
        </router-link>

        <h1 class="font-instrument text-3xl font-bold mt-8">Criar conta</h1>
        <p class="text-slate-500 mt-2">Cadastre-se como consultor para acessar a plataforma.</p>

        <form class="flex flex-col gap-5 mt-10" novalidate @submit.prevent="criarConta">
          <div class="flex flex-col gap-1.5">
            <label for="nome" class="text-xs font-semibold text-slate-700">Nome completo</label>
            <input id="nome" v-model.trim="form.nome" maxlength="255" autocomplete="name" placeholder="Seu nome"
              :class="[classeInput, erros.nome ? 'border-rose-400' : 'border-slate-300']">
            <p v-if="erros.nome" class="text-xs text-rose-600">{{ erros.nome }}</p>
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="email" class="text-xs font-semibold text-slate-700">E-mail Corporativo</label>
            <input id="email" v-model.trim="form.email" type="email" maxlength="255" autocomplete="email" placeholder="seu.nome@empresa.com"
              :class="[classeInput, erros.email ? 'border-rose-400' : 'border-slate-300']">
            <p v-if="erros.email" class="text-xs text-rose-600">{{ erros.email }}</p>
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="area" class="text-xs font-semibold text-slate-700">Área de atuação <span class="font-normal text-slate-400">(opcional)</span></label>
            <input id="area" v-model.trim="form.area" maxlength="255" placeholder="Ex.: Tecnologia"
              :class="[classeInput, 'border-slate-300']">
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="senha" class="text-xs font-semibold text-slate-700">Senha</label>
            <input id="senha" v-model="form.senha" type="password" autocomplete="new-password" placeholder="Mínimo de 8 caracteres"
              :class="[classeInput, erros.senha ? 'border-rose-400' : 'border-slate-300']">
            <p v-if="erros.senha" class="text-xs text-rose-600">{{ erros.senha }}</p>
          </div>

          <div class="flex flex-col gap-1.5">
            <label for="confirmacao" class="text-xs font-semibold text-slate-700">Confirmar senha</label>
            <input id="confirmacao" v-model="form.confirmacao" type="password" autocomplete="new-password" placeholder="Repita a senha"
              :class="[classeInput, erros.confirmacao ? 'border-rose-400' : 'border-slate-300']">
            <p v-if="erros.confirmacao" class="text-xs text-rose-600">{{ erros.confirmacao }}</p>
          </div>

          <p v-if="erroCadastro" class="text-sm text-rose-600" role="alert">{{ erroCadastro }}</p>

          <button
            type="submit"
            :disabled="carregando"
            class="flex items-center justify-center gap-2 rounded-md bg-slate-900 py-2.5 text-sm font-semibold text-white hover:bg-slate-800 disabled:opacity-70 duration-200"
          >
            {{ carregando ? 'Criando conta...' : 'Criar conta' }}
            <UserPlus class="w-4 h-4" />
          </button>
        </form>

        <p class="text-sm text-slate-600 mt-6 text-center">
          Já tem conta?
          <router-link to="/login" class="font-semibold text-blue-700 hover:underline">Entrar</router-link>
        </p>
      </div>
    </section>

    <!-- Painel lateral, igual ao do login -->
    <section class="hidden lg:block relative overflow-hidden bg-slate-950">
      <div class="absolute -top-24 -left-24 w-md h-112 rounded-full bg-cyan-500/30 blur-3xl"></div>
      <div class="absolute bottom-0 right-0 w-lg h-128 rounded-full bg-indigo-600/30 blur-3xl"></div>
      <div
        class="absolute inset-0 opacity-20"
        style="background-image: linear-gradient(#94a3b8 1px, transparent 1px), linear-gradient(90deg, #94a3b8 1px, transparent 1px); background-size: 48px 48px;"
      ></div>

      <div class="relative h-full flex flex-col justify-end p-16 text-white">
        <p class="font-instrument text-3xl font-bold max-w-md">Dados limpos, decisões mais rápidas.</p>
        <p class="text-slate-300 mt-3 max-w-md">Centralize, padronize e analise a sua carteira comercial em um só lugar.</p>
      </div>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, ChartColumn, UserPlus } from 'lucide-vue-next'
import { requisitar } from '../services/api'
import { useSessaoStore } from '../stores/sessao'

const router = useRouter()
const sessao = useSessaoStore()

const classeInput = 'w-full rounded-md border bg-white py-2.5 px-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100 duration-200'

const form = reactive({ nome: '', email: '', area: '', senha: '', confirmacao: '' })
const erros = reactive({ nome: '', email: '', senha: '', confirmacao: '' })
const erroCadastro = ref('')
const carregando = ref(false)

// Mesmas regras do backend (ConsultorRequestDTO), para avisar antes de enviar
function validar() {
  erros.nome = form.nome ? '' : 'Informe o seu nome.'
  erros.email = !form.email ? 'Informe o seu e-mail corporativo.'
    : /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email) ? '' : 'Informe um e-mail válido.'
  erros.senha = form.senha.length >= 8 ? '' : 'A senha deve ter pelo menos 8 caracteres.'
  erros.confirmacao = form.confirmacao === form.senha ? '' : 'As senhas não conferem.'
  return !erros.nome && !erros.email && !erros.senha && !erros.confirmacao
}

// POST /auth/cadastro e, dando certo, já entra com a conta nova
async function criarConta() {
  erroCadastro.value = ''
  if (!validar()) return

  carregando.value = true
  try {
    await requisitar('/auth/cadastro', {
      method: 'POST',
      body: JSON.stringify({ nome: form.nome, email: form.email, senha: form.senha, area: form.area || null })
    })
    await sessao.login(form.email, form.senha)
    router.push('/dashboard')
  } catch (erro) {
    // 403 = cadastro público desativado na API (CADASTRO_HABILITADO=false)
    erroCadastro.value = erro.status === 403 ? 'Cadastro temporariamente desativado' : erro.message
  } finally {
    carregando.value = false
  }
}
</script>
