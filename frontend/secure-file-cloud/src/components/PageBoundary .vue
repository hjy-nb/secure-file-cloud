<template>
    <!-- 加载错误 -->
    <div v-if="error" class="fljic full ">
        <div class="i-lucide-shield-alert w-[20%] h-[20%] text-red-600"></div>

        <p class="text-af">页面加载失败</p>

        <el-button class="mt-4" type="warning" round size="large" @click="retryLoad">重试</el-button>
    </div>

    <Suspense v-else>
        <!-- 加载成功 -->
        <template #default>
            <router-view :key="retry"></router-view>
        </template>

        <!-- 加载中 -->
        <template #fallback>
            <div class="frjic h-full">
                <div class="i-lucide-loader  w-[20%] h-[20%] text-s"></div>
            </div>
        </template>
    </Suspense>
</template>

<script lang='ts' setup>
  import { ref } from 'vue'
  
  const error=ref<Error|null>(null) //错误标志
  const retry=ref(0)             //重试次数

  onErrorCaptured((err)=>{
    error.value=err
    return false
  })

  //重试
  function retryLoad(){
      error.value=null
      retry.value++
      console.log(retry.value)
  }
</script>

<style scoped>
</style>