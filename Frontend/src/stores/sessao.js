// Sessão do consultor logado (Pinia): token, id e nome, compartilhados por router, api.js e telas.
// Continua salva no navegador na chave datalens:sessao, então um F5 não desloga e sessões antigas seguem valendo.
import { defineStore } from 'pinia'
import { requisitar } from '../services/api'
import { useUploadStore } from './upload'

const CHAVE_SESSAO = 'datalens:sessao'

// { token, idConsultor, nome } salvo no navegador, ou null
function lerDoNavegador() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE_SESSAO))
  } catch {
    return null
  }
}

export const useSessaoStore = defineStore('sessao', {
  state: () => {
    const salva = lerDoNavegador()
    return {
      token: salva?.token ?? null,
      idConsultor: salva?.idConsultor ?? null,
      nome: salva?.nome ?? null
    }
  },

  getters: {
    autenticado: (estado) => Boolean(estado.token)
  },

  actions: {
    // POST /auth/login: guarda o token devolvido pela API para as próximas requisições
    async login(email, senha) {
      const dados = await requisitar('/auth/login', { method: 'POST', body: JSON.stringify({ email, senha }) })
      this.token = dados.token
      this.idConsultor = dados.idConsultor
      this.nome = dados.nome
      this.salvar()
      return dados
    },

    // Logout ou token expirado: limpa a sessão e o último resultado de importação
    sair() {
      this.token = null
      this.idConsultor = null
      this.nome = null
      useUploadStore().$reset()
      try {
        localStorage.removeItem(CHAVE_SESSAO)
      } catch {
        // sem acesso ao localStorage: não há o que apagar
      }
    },

    // Dados não sensíveis do consultor (hoje, o nome) depois de carregar ou editar o perfil
    atualizar({ nome }) {
      if (!this.token || !nome) return
      this.nome = nome
      this.salvar()
    },

    salvar() {
      try {
        localStorage.setItem(CHAVE_SESSAO, JSON.stringify({ token: this.token, idConsultor: this.idConsultor, nome: this.nome }))
      } catch {
        // sem localStorage a sessão não persiste ao recarregar, mas continua valendo nesta aba
      }
    }
  }
})
