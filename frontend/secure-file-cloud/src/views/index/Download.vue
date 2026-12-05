<template>
    <el-skeleton v-if="downloadLoading" :rows="5" animated />

    <div v-else class="full frjic">
        <div class="h-[90%] w-[90%] content rounded-lg shadow-lg fcic pt-3 gap-3 pb-3">
            <div class="w-[95%] h-[80px] bg-pf rounded-lg shadow-lg fric">
                <div class="flex-1 h-[50px] border-1 border-r-solid border-r-af fric pl-2">
                    <div class="i-lucide-box text-p text-il"></div>

                    <div class=" h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">总数量</span>
                        <span class="text-nl">{{ downloadState.totalCount ?? 0 }}</span>
                    </div>
                </div>

                <div class="flex-1 h-[50px] border-1 border-r-solid border-r-af fric pl-2">
                    <div class="i-lucide-square-play text-p text-il"></div>

                    <div class=" h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">总大小</span>
                        <span class="text-nl">{{ handleFileSize(downloadState.downloadSize) }}</span>
                    </div>
                </div>

                <div class="flex-1 h-[50px] fric pl-2">
                    <div class="i-lucide-file text-p text-il"></div>

                    <div class=" h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">今日下载数</span>
                        <span class="text-nl">{{ downloadState.weekCount?.at(-1)?.sum ?? 0 }}</span>
                    </div>
                </div>
            </div>

            <div class="w-[95%] h-[150px] bg-pf rounded-lg shadow-lg fric">
                <div class="h-full w-[60%]">
                    <v-chart class="h-full w-full" :option="dataLine" autoresize />
                </div>

                <div class="h-full flex-1">
                    <v-chart class="h-full w-full" :option="dataPie" autoresize />
                </div>
            </div>

            <div class="w-[95%] flex-1 bg-pf rounded-lg shadow-lg fl pb-2">
                <div class="bg-af w-full h-[40px] rounded-t-lg fr">
                    <template v-for="item in head" :key="item">
                        <div class="h-full flex-1 frjic">{{ item }}</div>
                    </template>
                </div>

                <el-scrollbar class="flex-1 w-full pb-2">
                    <div
                        class="full fl min-h-0 bg-af gap-[1px] rounded-b-lg border-1 border-t-0 border-solid border-af">
                        <template v-for="(item, index) in downloadState.downloadVoList?.records" :key="index">
                            <div class="flex-1 w-full min-h-[40px] bg-pf fric" :class="index === 5 ? 'rounded-b-lg' : ''">
                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ item.originalName }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">{{ item.typeName }}</div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ handleFileSize(item.fileSize) }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">{{ item.nickname }}</div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ item.description }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ dayjs(item.createdAt).format('YYYY-MM-DD HH:mm') }}</el-text>
                                </div>
                            </div>
                        </template>
                    </div>
                </el-scrollbar>

                <div class="frjic">
                    <el-pagination background layout="prev, pager, next"
                        :page-size="Number(downloadState.downloadVoList?.size)"
                        :total="Number(downloadState.downloadVoList?.total)" @change="changePage" />
                </div>
            </div>
        </div>
    </div>
</template>

<script lang='ts' setup>
    import { computed } from 'vue';
    import { storeToRefs } from 'pinia';
    import pinia from '@/stores/pinia';
    import { AsyncTask } from '@/utils/AsyncTask';
    import type Result from '@/utils/Result';
    import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';
    import type PageResult from '@/utils/PageResult';
    import BigNumber from 'bignumber.js';
    import '@/charts/echarts';
    import VChart from 'vue-echarts';
    import dayjs from 'dayjs';
    import type { DownloadVo } from '@/utils/axios/api/File';
    import { getUserFileDownloadRecord } from '@/utils/axios/api/File';

    const piniaStore = pinia();
    const downloadState = piniaStore.$state.downloadState;  //引用地址也是响应式
    const downloadQuery = piniaStore.$state.downloadQuery;
    const { downloadLoading } = storeToRefs(piniaStore);

    const head = ['文件名', '类型', '大小', '上传者', '描述', '时间'];

    const dataPie = computed(() => {
        return {
            title: {
                text: '下载类别大小占比',
                left: 'center',
                top: '5px'
            },
            tooltip: {
                trigger: 'item',
                axisPointer: {
                    type: 'cross'
                },
                formatter: (params: any) => {
                    return `${params.name}---${(Number(params.value) / Number(downloadState.downloadSize) * 100).toFixed(2)}%`;
                }
            },
            legend: {
                left: 'start',
                top: 'start',
                orient: 'vertical',
            },
            series: [
                {
                    name: 'Radius Mode',
                    type: 'pie',
                    radius: ['25%', '70%'],   //内半径和外直径
                    center: ['50%', '55%'],
                    padAngle: 1,          //扇形间距
                    itemStyle: {
                        borderRadius: 10
                    },
                    label: {
                        show: false
                    },
                    data: downloadState.categorySizeVoList?.map((item) => {
                        return { name: item.category, value: item.totalSize };
                    }),
                }
            ]
        };
    })

    const dataLine = computed(() => {
        // return {
        //     title: {
        //         text: '近7日下载文件数量',
        //         left: 'center',
        //         top: '5px'
        //     },
        //     grid: {
        //         left: '5%',
        //         right: '5%',
        //         bottom: '5%',
        //         top: '15%',
        //         outerBoundsMode: 'same',       // 等价于原来的 containLabel: true
        //         outerBoundsContain: 'axisLabel' // 明确包含坐标轴标签
        //     },
        //     xAxis: {
        //         type: 'category',
        //         boundaryGap: false,
        //         data: downloadState.weekCount?.map((item) => dayjs(item.day).date()),
        //     },
        //     yAxis: {
        //         type: 'value',
        //     },
        //     series: [
        //         {
        //             data: downloadState.weekCount?.map((item) => Number(item.sum)),
        //             type: 'line',
        //             lineStyle: { color: '#67C23A' },   // 折线颜色
        //             itemStyle: { color: '#67C23A' },   // 数据点颜色
        //             areaStyle: {
        //                 type: 'linear',  // 线性渐变
        //                 x: 0, y: 0, x2: 0, y2: 1,  // 从上往下
        //                 colorStops: [
        //                     { offset: 0, color: 'rgba(103, 194, 58, 0.5)' }, // 顶部：半透明绿
        //                     { offset: 1, color: 'rgba(103, 194, 58, 0.01)' } // 底部：接近透明
        //                 ]
        //             }
        //         }
        //     ]
        // };

        return {
            title: {
                text: '近7日下载文件数量',
                left: 'center',
                top: '5px'
            },
            grid: {
                left: '5%',
                right: '5%',
                bottom: '5%',
                top: '15%',
                outerBoundsMode: 'same',       // 等价于原来的 containLabel: true
                outerBoundsContain: 'axisLabel' // 明确包含坐标轴标签
            },
            xAxis: {
                type: 'category',
                data: downloadState.weekCount?.map((item) => dayjs(item.day).date()),
            },
            yAxis: {
                type: 'value'
            },
            series: [
                {
                    data: downloadState.weekCount?.map((item) => Number(item.sum)),
                    type: 'bar'
                }
            ]
        };
    })

    //处理文件大小
    function handleFileSize(fileSize: string): string {
        if (!fileSize) return '0B';

        let size = new BigNumber(fileSize);
        if (size.isNaN()) return '-';

        const units = ['B', 'KB', 'MB', 'GB'];
        let i = 0;

        while (size.gte(1024) && i < units.length - 1) {
            size = size.dividedBy(1024);
            i++;
        }

        return `${size.toFormat(2, BigNumber.ROUND_DOWN)}${units[i]}`;
    }

    //改变页数
    function changePage(currentPage: number, pageSize: number) {
        const pages= downloadState.downloadVoList?.pages;

        if(!pages || currentPage > pages || currentPage < 1) return;

        downloadQuery.page = currentPage;
        downloadQuery.size = pageSize;

        new AsyncTask<Result<PageResult<DownloadVo>>,void>(
            ()=>getUserFileDownloadRecord(downloadQuery),
            (res)=>{
                downloadState.downloadVoList = res.data;

                DefaultSuccessHandler('查询成功');
            }
        ).run();
    }
</script>

<style scoped>
</style>