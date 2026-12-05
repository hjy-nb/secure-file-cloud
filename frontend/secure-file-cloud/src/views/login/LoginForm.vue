<template>
    <div class="fcic full">
        <h2 class="text-p text-[2.5em] w-full h-[100px] fric pl-5">登录</h2>

        <div class="w-full">
          <el-menu mode="horizontal" default-active="1" class="w-full h-full frjic menu">
                <el-menu-item index="1" @click="userNameLogin">
                  <span>用户名密码登录</span>
                </el-menu-item>
                 
                <el-menu-item index="2" @click="phoneLogin">
                    <span>手机号登录</span>
                </el-menu-item>
            </el-menu>
        </div>

        <div class="w-full flex-1">
          <component :is="mapping[flag]" @lossPassword="onLossPassword"></component>
        </div>
    </div>
</template>

<script lang='ts' setup>
  import { ref,reactive, computed } from 'vue';
  import router from '@/router/index';
  import {refreshTokenTask} from '@/utils/AsyncTask';
  import UserNameLogin from '@/views/login/LoginFormZi/UserNameLogin.vue';
  import PhoneLogin from '@/views/login/LoginFormZi/PhoneLogin.vue';

  onMounted(() => {
    refreshTokenTask.retry(3).then(() => {
      router.push('/home');
    })
  })

  const mapping={
      UserNameLogin,
      PhoneLogin
  }

  let flag= ref<keyof typeof mapping>('UserNameLogin');

  const emit= defineEmits(['lossPassword']);

  //点击用户名密码登录
  function userNameLogin(){
    flag.value='UserNameLogin';
  }

  //点击手机号登录
  function phoneLogin(){
    flag.value='PhoneLogin';
  }

  //忘记密码
  function onLossPassword(){
    emit('lossPassword');
  }
</script>

<style scoped>
  .menu {
    --el-menu-bg-color: #ffffff;
    --el-menu-text-color: var(--secondary-font-color);
    --el-menu-active-color: var(--secondary-font-color);

    border: none;

    .el-menu-item {
      height: 40px;
      transition: all 0.3s ease;
      margin: 10px;
      font-size: var(--normal-font-size);

      &.is-active {
        background-color: var(--primary-font-color);
        color: var(--secondary-font-color);
      }

      &:hover {
        background-color: var(--shallow-white-font-color);
        color: var(--secondary-font-color);
      }
    }
  }
</style>