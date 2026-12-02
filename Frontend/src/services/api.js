// Comunicação com a API Java via axios. Em desenvolvimento o Vite redireciona /api para http://localhost:8080 (ver vite.config.js).
import axios from 'axios'

const BASE = '/api'
const CHAVE_SESSAO = 'datalens:sessao'

// Cliente HTTP: o corpo volta como texto e nenhum status vira exceção; tratarResposta decide o que é erro
const api = axios.create({
  baseURL: BASE,
  transformResponse: (texto) => texto,
  validateStatus: () => true
})

// Sessão salva no navegador: { token, idConsultor, nome } ou null
export function lerSessao() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE_SESSAO))
  } catch {
    return null
  }
}

// Apaga a sessão (logout ou token expirado)
export function encerrarSessao() {
  try {
    localStorage.removeItem(CHAVE_SESSAO)
  } catch {
    // sem acesso ao localStorage: não há o que apagar
  }
}

// Atualiza dados locais não sensíveis do consultor autenticado e avisa os componentes do layout.
export function atualizarSessao(dados) {
  try {
    const sessao = lerSessao()
    if (!sessao) return
    const atualizada = { ...sessao, ...dados }
    localStorage.setItem(CHAVE_SESSAO, JSON.stringify(atualizada))
    window.dispatchEvent(new CustomEvent('datalens:perfil-atualizado', { detail: dados }))
  } catch {
    // A atualização no servidor continua válida mesmo quando o navegador bloqueia o armazenamento local.
  }
}

// Login: guarda o token devolvido pela API para as próximas requisições
export async function entrar(email, senha) {
  const sessao = await requisitar('/auth/login', { method: 'POST', body: JSON.stringify({ email, senha }) })
  try {
    localStorage.setItem(CHAVE_SESSAO, JSON.stringify(sessao))
  } catch {
    // sem localStorage a sessão não persiste, mas o login funcionou
  }
  return sessao
}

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

// Header Authorization com o token da sessão, se houver
function cabecalhoToken() {
  const token = lerSessao()?.token
  return token ? { Authorization: `Bearer ${token}` } : {}
}

// Converte a resposta em dados ou em erro; 401 fora do login = sessão expirada, volta para o login
function tratarResposta(status, texto, caminho) {
  const corpo = lerJson(texto)
  if (status === 401 && caminho !== '/auth/login') {
    encerrarSessao()
    window.location.assign('/login')
    throw new Error('Sessão expirada. Entre novamente.')
  }
  if (status >= 400) throw new Error(corpo?.mensagem || 'Erro ao comunicar com o servidor.')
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
