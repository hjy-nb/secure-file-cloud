<template>
   <div class="fl full main-bg fr min-h-0">
        <div class="hidden xl:flex xl:flex-1"></div>

        <div class="flex-1 frjic">
            <div class="w-[80%] h-[90%] bg-swf frjic rounded-lg shadow-lg">
                <div class="w-[95%] h-[95%] bg-pf rounded-lg shadow-lg">
                    <page-boundary></page-boundary>
                </div>
            </div>
        </div>
    </div>
</template>

<script lang='ts' setup>
   import PageBoundary from '@/components/PageBoundary .vue';
</script>

<style scoped>
   .main-bg {
      background: url('@/assets/file-background-lg.png') no-repeat center center;
      background-size: cover;
   }    

   @media screen and (min-width: 1280px) {
      .main-bg {
        background-image: url('@/assets/file-background.png');
        background-size: cover;
      }
    }
</style>