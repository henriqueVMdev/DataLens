// Comunicação com a API Java via axios.
// Em produção (Vercel), VITE_API_URL traz o endereço público da API já com /api (ex.: https://datalens-api.onrender.com/api).
// Sem a variável, usa /api: em desenvolvimento o Vite redireciona para http://localhost:8080 (ver vite.config.js).
import axios from 'axios'
import { useSessaoStore } from '../stores/sessao'

const BASE = (import.meta.env.VITE_API_URL || '/api').replace(/\/+$/, '')

// Cliente HTTP: o corpo volta como texto e nenhum status vira exceção; tratarResposta decide o que é erro
const api = axios.create({
  baseURL: BASE,
  transformResponse: (texto) => texto,
  validateStatus: () => true
})

// Requisição JSON com o token; erro da API vira Error com a mensagem em português
export async function requisitar(caminho, opcoes = {}) {
  let resposta
  try {
    resposta = await api.request({
      url: caminho,
      method: opcoes.method || 'GET',
      data: opcoes.body,
      headers: { 'Content-Type': 'application/json', ...cabecalhoToken(), ...opcoes.headers }
    })
  } catch {
    throw new Error('Não foi possível conectar ao servidor.')
  }
  return tratarResposta(resposta.status, resposta.data, caminho)
}

// Envio de arquivo (multipart, campo "arquivo") informando o progresso do upload em %
export async function enviarArquivo(caminho, arquivo, aoProgredir) {
  const dados = new FormData()
  dados.append('arquivo', arquivo)
  let resposta
  try {
    resposta = await api.post(caminho, dados, {
      headers: cabecalhoToken(),
      onUploadProgress: (evento) => {
        if (evento.total) aoProgredir(Math.round((evento.loaded / evento.total) * 100))
      }
    })
  } catch {
    throw new Error('Não foi possível conectar ao servidor.')
  }
  return tratarResposta(resposta.status, resposta.data, caminho)
}

// Header Authorization com o token da sessão (store Pinia), se houver
function cabecalhoToken() {
  const token = useSessaoStore().token
  return token ? { Authorization: `Bearer ${token}` } : {}
}

// Converte a resposta em dados ou em erro; 401 fora do login = sessão expirada, volta para o login
function tratarResposta(status, texto, caminho) {
  const corpo = lerJson(texto)
  if (status === 401 && caminho !== '/auth/login') {
    useSessaoStore().sair()
    window.location.assign('/login')
    throw new Error('Sessão expirada. Entre novamente.')
  }
  if (status >= 400) {
    // status junto do erro, para a tela tratar casos específicos (ex.: 403 no cadastro desativado)
    const erro = new Error(corpo?.mensagem || 'Erro ao comunicar com o servidor.')
    erro.status = status
    throw erro
  }
  return corpo
}

// JSON da resposta, ou null se vier vazia ou não for JSON
function lerJson(texto) {
  try {
    return texto ? JSON.parse(texto) : null
  } catch {
    return null
  }
}
