import {defineStore} from 'pinia';
import {ref} from 'vue';
import { AsyncTask } from '@/utils/AsyncTask';
import type Result from '@/utils/Result';
import type PageResult from '@/utils/PageResult';
import type { LoginInfoVo } from '@/utils/axios/api/Auth';
import { getUserInfo } from '@/utils/axios/api/Auth';
import {getFileCount,getWeekUpload,getUserCategorySize,getFileSize,getUploadHistory,getFileStatusBatch,getUserDownloadSize,getCategoryDownloadSize,
    getUploadingCount,searchFile,getAllFileCategory,getFileDownloadTotal,getUserFileDownloadRecord,getUserFileDownloadCount
} from '@/utils/axios/api/File';
import type {DaySumVo,CategorySizeVo,UserFileQuery,UploadVo,EsFileVo,FileEsQuery,CategoryVo,DownloadVo} from '@/utils/axios/api/File';

//也是在内存中
const piniaStore = defineStore('pinia', ()=>{
    //home
    const homeLoading = ref(true);
    const avatarUrl=ref('/hjy/file/auth/avatar');

    function homeinit(){
        //获取用户信息
        const task = new AsyncTask<Result<LoginInfoVo>,void>(
            ()=> getUserInfo(),
            (res: Result<LoginInfoVo>)=>{
                userState.userInfo = res.data;
            }
        );

        Promise.all([task.run()]).then(()=>{
            homeLoading.value = false;
        })
    }

    //user
    interface UserState {
        userInfo: LoginInfoVo | null;
    }

    const userState = reactive<UserState>({
        userInfo: null,
    })

    //upload
    const uploadLoading = ref(true);

    interface UploadState {
        fileCount: string,
        weekUpload: DaySumVo[] | null,
        categorySizeVoList: CategorySizeVo[] | null,
        fileSize: string,
        uploadHistory: PageResult<UploadVo> | null,
        statusBatch: Map<String, number> | null,
        uploadingCount: string,
    }

    const uploadState = reactive<UploadState>({
        fileCount: '0',
        weekUpload: null,
        categorySizeVoList: null,
        fileSize: '0',
        uploadHistory: null,
        statusBatch: null,
        uploadingCount: '0',
    })

    const uploadQuery = reactive<UserFileQuery>({
        page: 1,
        size: 6,
    })

    async function uploadinit(){
        //获取用户文件上传数
        const taskCount = new AsyncTask<Result<string>,void>(
            ()=> getFileCount(),
            (res: Result<string>)=>{
                uploadState.fileCount = res.data;
            }
        )

        //获取用户近7日上传量
        const taskWeek = new AsyncTask<Result<DaySumVo[]>,void>(
            ()=> getWeekUpload(),
            (res: Result<DaySumVo[]>)=>{
                uploadState.weekUpload = res.data;
            }
        )

        //获取用户各类别上传文件大小
        const taskCategory = new AsyncTask<Result<CategorySizeVo[]>,void>(
            ()=> getUserCategorySize(),
            (res: Result<CategorySizeVo[]>)=>{
                uploadState.categorySizeVoList = res.data;
            }
        )

        //获取用户文件上传大小
        const taskSize = new AsyncTask<Result<string>,void>(
            ()=> getFileSize(),
            (res: Result<string>)=>{
                uploadState.fileSize = res.data;
            }
        )

        //获取用户正在上传文件数量
        const taskUploading = new AsyncTask<Result<string>,void>(
            ()=> getUploadingCount(),
            (res: Result<string>)=>{
                uploadState.uploadingCount = res.data;
            }
        )

        uploadQuery.page = 1;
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

        await Promise.all([taskCount.run(),taskWeek.run(),taskCategory.run(),taskSize.run(),taskHistory.run(),taskUploading.run()]);

        if(fileIds.length>0) await taskStatus.run();

        uploadLoading.value = false;
    }

    //main
    const mainLoading = ref(false);

    interface MainState {
        esFileVo: PageResult<EsFileVo> | null,
        categoryVoList: CategoryVo[] | null,
        countEsFileVo: PageResult<EsFileVo> | null,
    }

    const mainState = reactive<MainState>({
        esFileVo: null,
        categoryVoList: null,
        countEsFileVo: null,
    })

    const mainQuery = reactive<FileEsQuery>({
        input: '',
        type: '',
        sort: 1,      // 排序字段（必填）
        page: 1,
        size: 6,
    })

    const countQuery = reactive<FileEsQuery>({
        input: '',
        type: '',
        sort: 2,      // 排序字段（必填）
        page: 1,
        size: 6,
    })

    function maininit(){
        const fileTask= new AsyncTask<Result<PageResult<EsFileVo>>,void>(
            ()=> searchFile(mainQuery),
            (res: Result<PageResult<EsFileVo>>)=>{
                mainState.esFileVo = res.data;
                console.log(res.data);
            }
        )

        mainQuery.page = 1;
        mainQuery.size = 6;
        mainQuery.sort = 1;
        mainQuery.input = '';
        mainQuery.type = '';

        const categoryTask = new AsyncTask<Result<CategoryVo[]>,void>(
            ()=> getAllFileCategory(),
            (res: Result<CategoryVo[]>)=>{
                mainState.categoryVoList = res.data;
            }
        )

        const countFileTask= new AsyncTask<Result<PageResult<EsFileVo>>,void>(
            ()=> searchFile(countQuery),
            (res: Result<PageResult<EsFileVo>>)=>{
                mainState.countEsFileVo = res.data;
                console.log(res.data);
            }
        )

        Promise.all([fileTask.run(), categoryTask.run(), countFileTask.run()]).then(()=>{
            mainLoading.value = false;
        })
    }

    //download
    const downloadLoading = ref(true);

    interface DownloadState {
        totalCount: string,
        downloadVoList: PageResult<DownloadVo> | null,
        weekCount: DaySumVo[] | null,
        downloadSize: string,
        categorySizeVoList: CategorySizeVo[] | null,
    }

    const downloadState = reactive<DownloadState>({
        totalCount: '',
        downloadVoList: null,
        weekCount: null,
        downloadSize: '',
        categorySizeVoList: null,
    })

    const downloadQuery = reactive<UserFileQuery>({
        page: 1,
        size: 6,
    })

    function downloadinit(){
        const taskCount = new AsyncTask<Result<string>,void>(
            ()=> getFileDownloadTotal(),
            (res: Result<string>)=>{
                downloadState.totalCount = res.data;
            }
        )

        const taskWeek = new AsyncTask<Result<DaySumVo[]>,void>(
            ()=> getUserFileDownloadCount(),
            (res: Result<DaySumVo[]>)=>{
                downloadState.weekCount = res.data;
            }
        )

        const taskHistory = new AsyncTask<Result<PageResult<DownloadVo>>,void>(
            ()=> getUserFileDownloadRecord(downloadQuery),
            (res: Result<PageResult<DownloadVo>>)=>{
                downloadState.downloadVoList = res.data;
            }
        )

        const taskSize = new AsyncTask<Result<string>,void>(
            ()=> getUserDownloadSize(),
            (res: Result<string>)=>{
                downloadState.downloadSize = res.data;
            }
        )

        const taskCategory = new AsyncTask<Result<CategorySizeVo[]>,void>(
            ()=> getCategoryDownloadSize(),
            (res: Result<CategorySizeVo[]>)=>{
                downloadState.categorySizeVoList = res.data;
            }
        )

        Promise.all([taskCount.run(),taskWeek.run(),taskHistory.run(),taskSize.run(),taskCategory.run()]).then(()=>{
            downloadLoading.value = false;
        })
    }

    return {
        homeLoading,
        userState,
        avatarUrl,
        uploadLoading,
        uploadState,
        uploadQuery,
        mainLoading,
        mainState,
        mainQuery,
        countQuery,
        downloadLoading,
        downloadState,
        downloadQuery,
        homeinit,
        uploadinit,
        maininit,
        downloadinit
    }
})

export default piniaStore;