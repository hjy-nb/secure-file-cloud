import { createRouter, createWebHistory } from 'vue-router';
import defaultErrorHandler from '@/utils/DefaultErrorHandler';
import AccessToken from '../utils/token/AccessToken';
import {refreshTokenTask} from '@/utils/AsyncTask';
import {BaseError} from '@/error/BaseError';
import pinia from '@/stores/pinia';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/home'
    },
    {
      path: '/login',
      component: () => import('@/layouts/LoginLayout.vue'),
      redirect: '/login/login-fu',
      children:[
        {
          path: 'login-fu',
          component: () => import('@/views/login/Fu.vue')
        }
      ]
    },
    {
      path: '/home',
      component: () => import('@/layouts/HomeLayout.vue'),
      redirect: '/home/main',
      beforeEnter: (to, from) => {
        const piniaStore = pinia();

        piniaStore.homeinit();

        return true;
      },
      children:[
        {
          path: 'main',
          component: () => import('@/views/index/Main.vue'),
          beforeEnter: (to, from) => {
            const piniaStore = pinia();

            piniaStore.maininit();

            return true;
          }
        },
        {
          path: 'user',
          component: () => import('@/views/index/User.vue')
        },
        {
          path: 'upload',
          component: () => import('@/views/index/Upload.vue'),
          beforeEnter: (to, from) => {
            const piniaStore = pinia();

            piniaStore.uploadinit();

            return true;
          }
        },
        {
          path: 'download',
          component: () => import('@/views/index/Download.vue'),
          beforeEnter: (to, from) => {
            const piniaStore = pinia();

            piniaStore.downloadinit();

            return true;
          }
        }
      ]
    },
  ],
})

router.beforeEach((to, from) => {
  if(to.path === '/login/login-fu') return true;
  try{
    AccessToken.getToken();

    return true;
  }catch(e){
    if(e instanceof BaseError){
      //必须return，给后面的调用链传递参数
      return refreshTokenTask.retry(3).then(()=>{
        return true;
      }).catch((e)=>{
        AccessToken.removeToken();    //确保token不会残留

        return '/login/login-fu';
      })
    } else {
      defaultErrorHandler(e);
      
      return '/login/login-fu';
    }
  }
})

export default router
