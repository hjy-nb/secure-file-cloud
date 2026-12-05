<template>
    <el-skeleton v-if="uploadLoading" :rows="5" animated />

    <div v-else class="full frjic">
        <div class="h-[90%] w-[90%] content rounded-lg shadow-lg fcic pt-3 gap-3 pb-3">
            <div class="w-[95%] h-[80px] bg-pf rounded-lg shadow-lg fric">
                <div class="flex-1 h-[50px] border-1 border-r-solid border-r-af fric pl-2">
                    <div class="i-lucide-box text-p text-il"></div>

                    <div class=" h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">总数量</span>
                        <span class="text-nl">{{ uploadState.fileCount ?? 0 }}</span>
                    </div>
                </div>

                <div class="flex-1 h-[50px] border-1 border-r-solid border-r-af fric pl-2">
                    <div class="i-lucide-square-play text-p text-il"></div>

                    <div class=" h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">总大小</span>
                        <span class="text-nl">{{ handleFileSize(uploadState.fileSize) }}</span>
                    </div>
                </div>

                <div class="flex-1 h-[50px] border-1 border-r-solid border-r-af fric pl-2">
                    <div class="i-lucide-alarm-clock-plus text-p text-il"></div>

                    <div class="h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">进行中</span>
                        <span class="text-nl">{{ uploadState.uploadingCount ?? 0 }}</span>
                    </div>
                </div>

                <div class="flex-1 h-[50px] fric pl-2">
                    <div class="i-lucide-file text-p text-il"></div>

                    <div class=" h-full fljic ml-3 gap-2">
                        <span class="text-af text-nsl">今日传</span>
                        <span class="text-nl">{{ uploadState.weekUpload?.at(-1)?.sum ?? 0 }}</span>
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
                        <template v-for="(item, index) in uploadState.uploadHistory?.records" :key="index">
                            <div class="flex-1 w-full min-h-[40px] bg-pf fric" :class="index === 5 ? 'rounded-b-lg' : ''">
                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-tooltip :content="item.description" effect="light" placement="top">
                                        <el-text truncated>{{ item.originalName }}</el-text>
                                    </el-tooltip>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">{{ item.category }}</div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ handleFileSize(item.fileSize) }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text v-if="handleProgress(item).type === 1">-------</el-text>

                                    <div v-if="handleProgress(item).type === 3" class="w-[90%]">
                                        <el-progress :percentage="handleProgress(item).progress" status="success" :text-inside="true" :stroke-width="20"/>
                                    </div>

                                    <el-text v-if="handleProgress(item).type === 2">{{ handleFileSize(handleProgress(item).progress.toString()) }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ queryFileStatus(item.id)===-1?'未知':queryFileStatus(item.id)===0?'上传成功':'上传中' }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    {{queryDownloadCount(index,item.id)}}
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-text truncated>{{ dayjs(item.createdAt).format('YYYY-MM-DD HH:mm') }}</el-text>
                                </div>

                                <div class="flex-1 h-full p-l-1 p-r-1 frjic min-w-0">
                                    <el-button class="flex-1 min-w-0" v-if="queryFileStatus(item.id)===0" size="small" type="success" @click="viewFile(item.id)">查看</el-button>

                                    <el-button class="flex-1 min-w-0" v-if="queryFileStatus(item.id)===1" size="small" type="warning" @click="cancelUpload(item)">取消</el-button>
                                </div>
                            </div>
                        </template>
                    </div>
                </el-scrollbar>

                <div class="frjic">
                    <el-pagination background layout="prev, pager, next"
                        :page-size="Number(uploadState.uploadHistory?.size)"
                        :total="Number(uploadState.uploadHistory?.total)" @change="queryUploadHistory" />
                </div>
            </div>
        </div>
    </div>
</template>

<script lang='ts' setup>
    import { ref, computed } from 'vue';
    import { storeToRefs } from 'pinia';
    import pinia from '@/stores/pinia';
    import { AsyncTask } from '@/utils/AsyncTask';
    import type Result from '@/utils/Result';
    import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';
    import defaultErrorHandler from '@/utils/DefaultErrorHandler';
    import type PageResult from '@/utils/PageResult';
    import BigNumber from 'bignumber.js';
    import '@/charts/echarts';
    import VChart from 'vue-echarts';
    import dayjs from 'dayjs';
    import fileProgress from '@/utils/FileProgress';
    import type { UploadVo } from '@/utils/axios/api/File';
    import { getFileDownloadCount,getUploadHistory,getFileStatusBatch,getPresignedUrl,deleteUploadingFile } from '@/utils/axios/api/File';
    import cancel from '@/utils/Cancel';

    const piniaStore = pinia();
    const uploadState = piniaStore.$state.uploadState;  //引用地址也是响应式
    const uploadQuery = piniaStore.$state.uploadQuery;
    const { uploadLoading } = storeToRefs(piniaStore);

    const head = ['文件名', '类型', '大小', '进度', '状态', '下载量', '时间', '操作'];

    const dataPie = computed(() => {
        return {
            title: {
                text: '上传类别大小占比',
                left: 'center',
                top: '5px'
            },
            tooltip: {
                trigger: 'item',
                axisPointer: {
                    type: 'cross'
                },
                formatter: (params: any) => {
                    return `${params.name}---${(Number(params.value) / Number(uploadState.fileSize) * 100).toFixed(2)}%`;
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
                    data: uploadState.categorySizeVoList?.map((item) => {
                        return { name: item.category, value: item.totalSize };
                    }),
                }
            ]
        };
    })

    const dataLine = computed(() => {
        return {
            title: {
                text: '近7日上传文件数量',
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
                boundaryGap: false,
                data: uploadState.weekUpload?.map((item) => dayjs(item.day).date()),
            },
            yAxis: {
                type: 'value',
            },
            series: [
                {
                    data: uploadState.weekUpload?.map((item) => Number(item.sum)),
                    type: 'line',
                    lineStyle: { color: '#67C23A' },   // 折线颜色
                    itemStyle: { color: '#67C23A' },   // 数据点颜色
                    areaStyle: {
                        type: 'linear',  // 线性渐变
                        x: 0, y: 0, x2: 0, y2: 1,  // 从上往下
                        colorStops: [
                            { offset: 0, color: 'rgba(103, 194, 58, 0.5)' }, // 顶部：半透明绿
                            { offset: 1, color: 'rgba(103, 194, 58, 0.01)' } // 底部：接近透明
                        ]
                    }
                }
            ]
        };
    })

    const count=ref(Array.from({length: uploadState.uploadHistory?.size ?? 6}, () => 0));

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

    //处理进度
    function handleProgress(item: UploadVo): { type: number, progress: number } {
        const progress = fileProgress.getProgress(item.fileHash);

        const status=queryFileStatus(item.id);

        if(status === 0) return { type: 3, progress: 100 };

        if (!progress || progress.length === 0) return { type: 1, progress: 0 };

        if (progress[0] === -1) return { type: 2, progress: progress[1] as number };

        return { type: 3, progress: progress[0] as number };
    }

    //查询文件状态
    function queryFileStatus(fileId: string) {
        const statusBatch = uploadState.statusBatch;

        if (!statusBatch || !statusBatch.has(fileId)) return -1;

        return statusBatch.get(fileId);
    }

    //查询文件下载量
    function queryDownloadCount(index:number,fileId: string) {
        const run = async () => {
            try {
                const data = await getFileDownloadCount({ fileId });

                count.value[index] = data.data;
            } catch (e) {
                count.value[index] = -1;
            }
        }

        run();

        return count.value[index];
    }

    //查分页
    async function queryUploadHistory(currentPage: number, pageSize: number) {
        const pages= uploadState.uploadHistory?.pages;
        if(!pages || currentPage < 1 || currentPage > pages) {
            defaultErrorHandler(new Error('页码异常'));

            return;
        }

        uploadQuery.page=currentPage;
        uploadQuery.size=pageSize;

        const fileIds: string[] = [];
        //返回用户上传历史
        const taskHistory = new AsyncTask<Result<PageResult<UploadVo>>,void>(
            ()=> getUploadHistory(uploadQuery),
            (res: Result<PageResult<UploadVo>>)=>{
                uploadState.uploadHistory = res.data;

                if(res.data.records.length===0) return;

                res.data.records.forEach((item)=>{
                    fileIds.push(item.id);
                })
            }
        )

        //获取文件状态
        const taskStatus = new AsyncTask<Result<Map<String, number>>,void>(
            ()=> getFileStatusBatch({fileIds: fileIds}),
            (res: Result<Map<String, number>>)=>{
                uploadState.statusBatch = new Map(
                    Object.entries(res.data).map(([key, value]) =>[key, value])
                );
            }
        )

        await taskHistory.run();

        if(fileIds.length > 0) {
            await taskStatus.run();
        }

        DefaultSuccessHandler('查询成功');
    }

    //查看文件
    function viewFile(fileId: string) {
        new AsyncTask<Result<string>,void>(
            ()=> getPresignedUrl({fileId}),
            (res: Result<string>)=>{
                DefaultSuccessHandler('获取URL成功');

                const a=document.createElement('a');
                a.href=res.data;
                a.target='_blank';
                a.click();
            }
        ).run();
    }

    //取消上传
    function cancelUpload(item: UploadVo) {
        const fileHash = item.fileHash;
        const fileId = item.id;
        const controller = cancel.getCancelRequest(fileHash);

        if (controller) {
            controller.abort();

            cancel.cancelRequest(fileHash);

            new AsyncTask<Result<void>,void>(
                ()=> deleteUploadingFile({fileId: fileId}),
                async ()=>{
                    DefaultSuccessHandler('取消上传成功');

                    await piniaStore.uploadinit(); //刷新上传页面
                }
            ).run();
        }
    }
</script>

<style scoped>
    .content {
        background: url('@/assets/index-background-2.png') no-repeat center center;
        background-size: cover;
        /*图片撑满容器 */
    }

    .demo-progress .el-progress--line {
        margin-bottom: 15px;
        max-width: 600px;
    }
</style>