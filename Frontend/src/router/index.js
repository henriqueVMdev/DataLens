import { createRouter, createWebHistory } from 'vue-router'

import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Clientes from '../views/Clientes.vue'
import Consultores from '../views/Consultores.vue'
import QualidadeDados from '../views/QualidadeDados.vue'
import Configuracoes from '../views/Configuracoes.vue'
import AppLayout from '../layouts/AppLayout.vue'
import { lerSessao } from '../services/api'

const routes = [
    {
        path: '/',
        name: 'home',
        component: Home
    },
    {
        path: '/login',
        name: 'login',
        component: Login
    },
    {
        // Área interna: Sidebar + Topbar compartilhadas; exige login
        path: '/',
        component: AppLayout,
        meta: { privada: true },
        children: [
            { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { titulo: 'Dashboard' } },
            { path: 'clientes', name: 'clientes', component: Clientes, meta: { titulo: 'Clientes' } },
            { path: 'consultores', name: 'consultores', component: Consultores, meta: { titulo: 'Consultores' } },
            { path: 'analises', name: 'analises', component: () => import('../views/Analises.vue'), meta: { titulo: 'Análises' } },
            { path: 'importacao', alias: 'upload', name: 'importacao', component: () => import('../views/Upload.vue'), meta: { titulo: 'Importação de Dados' } },
            { path: 'segmentos', name: 'segmentos', component: () => import('../views/Segmentos.vue'), meta: { titulo: 'Segmentos' } },
            { path: 'servicos', name: 'servicos', component: () => import('../views/Servicos.vue'), meta: { titulo: 'Serviços' } },
            { path: 'analises', name: 'analises', component: () => import('../views/Analises.vue'), meta: { titulo: 'Análises' } },
            { path: 'insights', name: 'insights', component: () => import('../views/Insights.vue'), meta: { titulo: 'Insights' } },
            { path: 'importacao', name: 'importacao', component: () => import('../views/Upload.vue'), meta: { titulo: 'Importação de Dados' } },
            { path: 'qualidade', name: 'qualidade', component: QualidadeDados, meta: { titulo: 'Qualidade dos Dados' } },
            { path: 'configuracoes', name: 'configuracoes', component: Configuracoes, meta: { titulo: 'Configurações' } }
        ]
    },
    {
        path: '/:pathMatch(.*)*',
        redirect: '/'
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes,
    scrollBehavior(to) {
        if (to.hash) return { el: to.hash, behavior: 'smooth' }
        return { top: 0 }
    }
})

// Sem sessão, qualquer tela da área interna redireciona para o login
router.beforeEach((destino) => {
    if (destino.matched.some((rota) => rota.meta.privada) && !lerSessao()?.token) {
        return { name: 'login' }
    }
})

export default router
