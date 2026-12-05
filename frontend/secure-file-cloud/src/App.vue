<template>
  <div class="w-screen h-[100dvh]">
    <PageBoundary />
  </div>
</template>

<script lang='ts' setup>
  import PageBoundary from '@/components/PageBoundary .vue';
</script>

<style>
  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;  /*是w,h是整个盒子的大小,包括padding和border包含在内*/
  }

  body {
    font-family: "Microsoft YaHei", Arial, sans-serif;
  }

  :root {
    /*背景色*/
    --primary-color: #166534;
    --secondary-color: #16a34a;
    --shallow-color: #ecfdf5;

    /*字体颜色*/
    --primary-font-color: #fff;
    --shallow-white-font-color: #F5F7FA;
    --secondary-font-color: #000;
    --assistant-font-color: #9ca3af;  /*辅助字体颜色*/

    /*字体大小*/
    --normal-font-size: 1em;
    --secondary-font-size: 14px;
    --icon-font-size: 1.5em;
    --pre-small-font-size:12px;
    --small-font-size: 10px;
  }

  .dialog-bounce-enter-active,
  .dialog-bounce-leave-active,
  .dialog-bounce-enter-active .el-dialog,
  .dialog-bounce-leave-active .el-dialog {
      transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  }

  .dialog-bounce-enter-from,
  .dialog-bounce-leave-to {
      opacity: 0;
  }

  .dialog-bounce-enter-from .el-dialog,
  .dialog-bounce-leave-to .el-dialog {
      transform: scale(0.3) translateY(-50px);
      opacity: 0;
  }
  
  .el-scrollbar__wrap,
  .el-scrollbar__view {
      height: 100%;
      width: 100%;
  }
</style>