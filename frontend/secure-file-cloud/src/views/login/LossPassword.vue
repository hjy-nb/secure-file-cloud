<template>
    <div class="fcic full relative">
        <div class="i-lucide-undo-2 text-[3em] text-sc absolute top-6 left-6 hover:cursor-pointer hover:text-s focus-visible:text-p
         focus-visible:scale-110 rounded-full transition-all duration-200" @click="onBack" @keydown.enter.prevent="onBack" @keydown.space.prevent="onBack" role="button" tabindex="0" aria-label="返回登录页"></div>

        <h2 class="text-[2.5em] text-p w-full h-[100px] frjic">忘记密码</h2>

        <div class="w-[80%] flex-1">
          <ChangePassword ref="changePasswordRef" @modifyPassword="onBack"></ChangePassword>
        </div>
    </div>
</template>

<script lang='ts' setup>
  import { ref } from 'vue';
  import ChangePassword from '@/components/ChangePassword.vue';

  const emit= defineEmits(['modifyPassword']);
  const changePasswordRef=ref();

  function onBack() {
    if(!changePasswordRef.value.loading_password.value) emit('modifyPassword');
  }
</script>

<style scoped>
  
</style>