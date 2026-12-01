import {
  Chart,
  ArcElement,
  BarElement,
  LineController,
  LineElement,
  PointElement,
  CategoryScale,
  LinearScale,
  Filler,
  Tooltip
} from 'chart.js'

// Registramos apenas o que os gráficos do projeto usam (LineController: mediana desenhada dentro do boxplot)
Chart.register(ArcElement, BarElement, LineController, LineElement, PointElement, CategoryScale, LinearScale, Filler, Tooltip)

Chart.defaults.font.family = '"DM Sans", sans-serif'
Chart.defaults.color = '#64748b'
Chart.defaults.maintainAspectRatio = false
