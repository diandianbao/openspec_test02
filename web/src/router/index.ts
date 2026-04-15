import { createRouter, createWebHistory } from 'vue-router';

const routes = [
  {
    path: '/',
    redirect: '/observable/traces',
  },
  {
    path: '/observable',
    name: 'Observable',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: 'traces',
        name: 'TraceList',
        component: () => import('@/views/observable/TraceList.vue'),
      },
      {
        path: 'traces/:traceId',
        name: 'TraceDetail',
        component: () => import('@/views/observable/TraceDetail.vue'),
      },
      {
        path: 'observations',
        name: 'Observations',
        component: () => import('@/views/observable/ObservationsView.vue'),
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
