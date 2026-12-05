<template>
    <component :is="mapping[flag]" @lossPassword="changeFlag" @modifyPassword="modifyPassword"></component>
</template>

<script lang='ts' setup>
   import LoginForm from './LoginForm.vue';
   const LossPassword = defineAsyncComponent(() => import('./LossPassword.vue'));

   const mapping={
      LoginForm,
      LossPassword
   }

   //限制flag值只能是mapping中的key
   let flag= ref<keyof typeof mapping>('LoginForm');

    //跳转至忘记密码组件
   function changeFlag(){
       flag.value='LossPassword';
   }

   //返回默认组件
   function modifyPassword(){
       flag.value='LoginForm';
   }
</script>

<style scoped>
</style>