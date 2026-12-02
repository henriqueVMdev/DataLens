const CHAVE_PREFERENCIAS = 'datalens:preferencias'
const OPCOES_LINHAS = [10, 20, 50]

export function lerLinhasPorPagina() {
  try {
    const preferencias = JSON.parse(localStorage.getItem(CHAVE_PREFERENCIAS) || '{}')
    const quantidade = Number(preferencias.linhasPorPagina)
    return OPCOES_LINHAS.includes(quantidade) ? quantidade : 10
  } catch {
    return 10
  }
}

export function salvarLinhasPorPagina(quantidade) {
  const valor = Number(quantidade)
  if (!OPCOES_LINHAS.includes(valor)) throw new Error('Selecione 10, 20 ou 50 linhas por página.')

  const preferencias = { linhasPorPagina: valor }
  localStorage.setItem(CHAVE_PREFERENCIAS, JSON.stringify(preferencias))
}

export function restaurarPreferencias() {
  localStorage.removeItem(CHAVE_PREFERENCIAS)
}
