<template>
    <el-button type="success" class="w-full" size="large" :loading="loading" @click="emit('click')">
        <template #icon>
            <div class="i-lucide-mouse-pointer-2 text-[1.5em]"></div>
        </template>
        <slot />   <!-- 插槽，父写什么，这里就显示什么 -->
    </el-button>
</template>

<script lang='ts' setup>
  const emit=defineEmits(['click']);
  
  defineProps(['loading']);
</script>

<style scoped>
</style>