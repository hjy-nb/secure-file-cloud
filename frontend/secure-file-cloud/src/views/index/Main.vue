<template>
    <el-skeleton v-if="mainLoading" :rows="5" animated />

    <div v-else class="full fcic pt-3 pb-3">
        <div class="w-[95%] h-full content rounded-lg shadow-lg fl gap-3 pl-2 pr-2 pt-2 pb-2">
            <div class="w-full h-[130px] bg-pf rounded-lg shadow-lg fl pt-1 pb-1 pl-3 pr-3">
                <span class="text-[2em]">文件库</span>

                <div class="flex-1 w-full fric min-w-0 gap-1 lg:gap-5">
                    <el-input v-model="mainQuery.input" placeholder="搜索文件名、描述..." class="h-[40px] max-w-[200px] lg:max-w-[600px]" clearable>
                        <template #prefix>
                            <div class="i-lucide-search"></div>
                        </template>
                    </el-input>

                    <el-dropdown class="h-[40px]" @command="categoryDropdownHandler">
                        <el-button class="full xl:w-[250px]" plain>
                            {{ categoryCurrent }}

                            <div class="ml-3 i-lucide-chevron-down"></div>
                        </el-button>

                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item v-for="(item, index) in mainState.categoryVoList" :key="item.typeName" :command="item.typeName">
                                    {{ item.typeName }}
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>

                    <el-dropdown class="h-[40px]" @command="sortDropdownHandler">
                        <el-button class="full xl:w-[250px]" plain>
                            {{ sortCurrent }}

                            <div class="ml-3 i-lucide-chevron-down"></div>
                        </el-button>

                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item v-for="(item, index) in sortMap.keys()" :key="item" :command="item">
                                    {{ item }}
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>

                    <el-button type="success" class="h-[40px]" @click="searchHandler">
                        搜索
                    </el-button>

                    <div class="hidden lg:flex flex-1 justify-center">
                        <div class="i-lucide-aperture text-il"></div>
                    </div>
                </div>
            </div>

            <div class="w-full flex-1 flex flex-col lg:flex-row gap-3">
                <div class="w-full h-[70%] lg:h-full lg:w-[70%] rounded-lg shadow-lg bg-pf fl pb-2">
                    <div class="bg-af w-full h-[40px] rounded-t-lg fr">
                        <template v-for="item in head" :key="item">
                            <div class="h-full flex-1 frjic">{{ item }}</div>
                        </template>
                    </div>

                    <el-scrollbar class="flex-1 w-full pb-2">
                        <div class="full fl min-h-0 bg-af gap-[1px] rounded-b-lg border-1 border-t-0 border-solid border-af">
                            <template v-for="(item, index) in mainState.esFileVo?.records" :key="index">
                                <div class="flex-1 w-full min-h-[40px] bg-pf fr" :class="index === 5 ? 'rounded-b-lg' : ''">
                                    <template v-for="(temp,i) in getBody(item)" :key="i">
                                        <div class="flex-1 h-full frjic pl-2 pr-2 min-w-0">
                                            <el-text truncated>{{ temp }}</el-text>
                                        </div>
                                    </template>

                                    <div class="flex-1 h-full frjic pl-2 pr-2 min-w-0">
                                        <el-button type="success" size="small" @click="downloadHandler(item)">下载</el-button>
                                    </div>
                                </div>
                            </template>
                        </div>
                    </el-scrollbar>

                    <div class="frjic relative">
                        <el-pagination background layout="prev, pager, next"
                            :page-size="Number(mainState.esFileVo?.size)"
                            :total="Number(mainState.esFileVo?.total)" @change="changePageHandler" />

                        <el-button class="absolute right-10" type="primary" size="small" @click="changeSortHandler">{{sortrule}}</el-button>
                    </div>
                </div>

                <div class="w-full lg:h-full flex-1 rounded-lg shadow-lg bg-pf fl">
                    <div class="w-full h-[50px] frjic">
                        <span class="text-il font-bold">下载排行榜</span>
                    </div>

                    <div class="flex-1 w-full fl pb-2">
                        <template v-for="(item,index) in mainState.countEsFileVo?.records" :key="item.id">
                            <div v-if="index<4" class="flex-1 w-full fric pl-5 pr-2 min-w-0 border-1 border-b-solid border-af">
                                <div class="text-[2em] text-p lg:text-[3em]" :class="getSerialNumber(index)"></div>

                                <div class="flex-1 fl min-w-0 gap-2">
                                    <div class="min-w-0 w-full fric">
                                        <span class="text-[18px] max-w-[150px] min-w-0 truncate">{{ item.originalName }}</span>

                                        <div class="flex-1 frjic">
                                            <span class="text-af">{{ item.downloadNum }}</span>
                                        </div>
                                    </div>

                                    <el-text truncated>{{ item.description }}</el-text>

                                    <div class="hidden lg:block">
                                        <el-progress class="hidden" :percentage="70" status="success" :stroke-width="10"
                                            indeterminate :show-text="false" />
                                    </div>
                                </div>
                            </div>
                        </template>
                    </div>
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
    import dayjs from 'dayjs';
    import type { EsFileVo } from '@/utils/axios/api/File';
    import { searchFile,getPresignedUrlDownload } from '@/utils/axios/api/File';

    const piniaStore = pinia();
    const { mainLoading } = storeToRefs(piniaStore);
    const mainState = piniaStore.$state.mainState;
    const mainQuery = piniaStore.$state.mainQuery;
    const countQuery = piniaStore.$state.countQuery;

    const categoryCurrent = ref('全部类型');

    const sortCurrent = computed(()=>{
        return sortMapReverse.get(Math.abs(mainQuery.sort)) ?? '上传时间';
    })

    const sortrule= computed(()=>{
        return mainQuery.sort >0 ? '升序' : '降序';
    })

    const head = ['文件名', '类型', '大小', '上传人','描述', '下载量', '时间', '操作'];

    //升序映射
    const sortMap= new Map<string, number>(
        [
            ['上传时间', 1],
            ['下载次数', 2],
            ['文件大小', 3],
        ]
    );

    const sortMapReverse= new Map<number, string>(
        [
            [1, '上传时间'],
            [2, '下载次数'],
            [3, '文件大小'],
        ]
    );

    //类型下拉框处理
    function categoryDropdownHandler(command: string) {
        if(!command || command==='') return;

        categoryCurrent.value = command;

        mainQuery.type = command;
    }

    //排序下拉框处理
    function sortDropdownHandler(command: string) {
        if(!command || command==='') return;

        mainQuery.sort = sortMap.get(command)!;
    }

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

    //返回文件body内容
    function getBody(item: EsFileVo) {
        return [
            item.originalName,
            item.typeName,
            handleFileSize(item.fileSize),
            item.nickname,
            item.description,
            item.downloadNum,
            dayjs(item.createdAt).format('YYYY-MM-DD HH:mm'),
        ];
    }

    //更改页数
    function changePageHandler(currentPage: number, pageSize: number) {
        const pages= mainState.esFileVo?.pages

        if(!pages || currentPage < 1 || currentPage > pages) {
            defaultErrorHandler(new Error('页码异常'));

            return;
        }

        mainQuery.page = currentPage;
        mainQuery.size = pageSize;

        new AsyncTask<Result<PageResult<EsFileVo>>,void>(
            ()=> searchFile(mainQuery),
            (res: Result<PageResult<EsFileVo>>) => {
                mainState.esFileVo = res.data;

                DefaultSuccessHandler('查询成功');
            }
        ).run();
    }

    //更改排序
    function changeSortHandler() {
        mainQuery.sort *=-1; //取反 

        new AsyncTask<Result<PageResult<EsFileVo>>,void>(
            ()=> searchFile(mainQuery),
            (res: Result<PageResult<EsFileVo>>) => {
                mainState.esFileVo = res.data;

                DefaultSuccessHandler('查询成功');
            }
        ).run();
    }

    //搜索
    function searchHandler() {
        new AsyncTask<Result<PageResult<EsFileVo>>,void>(
            ()=> searchFile(mainQuery),
            (res: Result<PageResult<EsFileVo>>) => {
                mainState.esFileVo = res.data;

                DefaultSuccessHandler('查询成功');
            }
        ).run();
    }

    //返回序号
    function getSerialNumber(index: number) {
        return `i-lucide-tally-${index+1}`;
    }

    //下载
    async function downloadHandler(item: EsFileVo) {
        if(!item || !item.id) return;

        try{
            const url= (await getPresignedUrlDownload({fileId:item.id})).data;

            const a=document.createElement('a');
            a.href=url;
            a.click();

            item.downloadNum++;

            setTimeout(async ()=> {
                mainState.countEsFileVo=(await searchFile(countQuery)).data;

                console.log(mainState.countEsFileVo);
            },1000*30);
        } catch(e) {
            defaultErrorHandler(e);
        }
    }
</script>

<style scoped>
   .content {
        background: url('@/assets/index-background-2.png') no-repeat center center;
        background-size: cover;
        /*图片撑满容器 */
    }
</style>