import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Equipments from '../views/Equipments.vue'
import Reservations from '../views/Reservations.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/equipments', name: 'Equipments', component: Equipments },
  { path: '/reservations', name: 'Reservations', component: Reservations },
  { path: '/statistics', name: 'Statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
