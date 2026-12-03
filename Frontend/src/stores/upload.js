// Estado da importação de planilha (Pinia): arquivo, etapa, progresso e último resultado.
// Fica fora da tela, então sair de Importação e voltar mantém o resultado do último envio.
import { defineStore } from 'pinia'
import { enviarArquivo } from '../services/api'

// Etapas exibidas; a API faz validação, padronização e importação de uma vez
export const ETAPAS = ['Upload', 'Validação', 'Padronização', 'Revisão', 'Importação']
const ETAPA_VALIDACAO = 1

export const useUploadStore = defineStore('upload', {
  state: () => ({
    arquivo: null,
    status: '', // 'enviando' | 'processando' | 'concluido'
    progresso: 0,
    etapaAtual: 0,
    resultado: null, // resposta de POST /importacoes
    erro: ''
  }),

  actions: {
    // Envia para a API: sucesso conclui todas as etapas, erro para na validação
    async enviar(arquivo) {
      this.arquivo = arquivo
      this.status = 'enviando'
      this.progresso = 0
      this.resultado = null
      this.etapaAtual = 0
      this.erro = ''

      try {
        this.resultado = await enviarArquivo('/importacoes', arquivo, (percentual) => {
          this.progresso = percentual
          if (percentual === 100) {
            this.status = 'processando'
            this.etapaAtual = ETAPA_VALIDACAO
          }
        })
        this.etapaAtual = this.resultado.status === 'SUCESSO' ? ETAPAS.length : ETAPA_VALIDACAO
      } catch (falha) {
        this.erro = falha.message
      }
      this.status = 'concluido'
    }
  }
})
