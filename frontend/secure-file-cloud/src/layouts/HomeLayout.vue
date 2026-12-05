<template>
    <el-skeleton v-if="homeLoading" :rows="5" animated />

    <div v-else class="fl full">
        <div class="h-[70px] w-full bg-sc fric gap-5">
            <div class="h-[80%] w-[150px]">
                <el-image class="full" :src="projectIcon" fit="fill">
                    <template #placeholder>
                        Loading...
                    </template>
                </el-image>
            </div>

            <div class="flex-1 frjic">
                <el-button type="success" @click="fileLoading = true">
                    上传文件
                    <template #icon>
                        <div class="i-lucide-arrow-up-from-line"></div>
                    </template>
                </el-button>

                <el-button v-if="isReturn" type="primary" @click="returnMain">
                    返回
                    <template #icon>
                        <div class="i-lucide-house"></div>
                    </template>
                </el-button>

                <el-dialog v-model="fileLoading" width="70%" class="upload" align-center center
                    transition="dialog-bounce">
                    <div class="w-full h-400px">
                        <el-upload :auto-upload="false" :multiple="false" :on-change="choosefile"
                            :show-file-list="false">
                            <div class="full fcic border-1 border-dashed border-af rounded-lg gap-5">
                                <div class="i-lucide-cloud-upload w-[60%] h-[60%]"></div>

                                <div class="text-il">Drop file here or <em class="text-blue">click to upload</em></div>
                            </div>
                        </el-upload>
                    </div>
                </el-dialog>

                <el-dialog v-model="fileContentLoading" width="70%" title="文件描述" align-center center
                    transition="dialog-bounce">
                    <div class="full fcic">
                        <el-form ref="formRef" :model="form" :rules="rule" class="fl justify-center gap-4 w-[80%]">
                            <el-form-item prop="content">
                                <el-input v-model.trim="form.content" class="input" type="textarea" autocomplete="text"
                                    placeholder="请输入描述信息" clearable :disabled="false" show-word-limit maxlength="200">
                                </el-input>
                            </el-form-item>
                        </el-form>
                    </div>

                    <template #footer>
                        <el-button @click="fileContentLoading = false">取消</el-button>

                        <el-button type="success" @click="uploadMain">上传</el-button>
                    </template>
                </el-dialog>
            </div>

            <div class="flex-1 pr-10">
                <el-dropdown class="full fric justify-end" size="large" @command="handleCommand">
                    <span class="fric gap-2">
                        <span>{{ userState.userInfo?.nickname }}</span>

                        <el-avatar :src="avatarUrl"></el-avatar>
                    </span>

                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item command="1">
                                <div class="i-lucide-user mr-1"></div>个人中心
                            </el-dropdown-item>

                            <el-dropdown-item divided command="2">
                                <div class="i-lucide-cloud-download mr-1"></div>下载历史
                            </el-dropdown-item>

                            <el-dropdown-item divided command="3">
                                <div class="i-lucide-arrow-up-from-line mr-1"></div>上传历史
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </div>

        <div class="flex-1 w-full content">
            <page-boundary></page-boundary>
        </div>
    </div>
</template>

<script lang='ts' setup>
    import PageBoundary from '@/components/PageBoundary .vue';
    import { ref,computed } from 'vue';
    import pinia from '@/stores/pinia';
    import { storeToRefs } from 'pinia';
    import projectIcon from '@/assets/project-icon.png';
    import router from '@/router/index';
    import type { UploadFile, FormInstance } from 'element-plus';
    import { NumConstant } from '@/utils/NumConstant';
    import { getFileHash } from '@/utils/FileHash';
    import defaultErrorHandler from '@/utils/DefaultErrorHandler';
    import { AsyncTask } from '@/utils/AsyncTask';
    import { upload,getPreSignUrl,uploadDirectly ,updateFileStatus,getUserCategorySize} from '@/utils/axios/api/File';
    import type {ApplyUrlDto,UploadDirectDto,FinishDto} from '@/utils/axios/api/File';
    import type Result from '@/utils/Result';
    import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';
    import {ShardingUpload} from '@/utils/ShardingUpload';

    const piniaStore = pinia();
    const { homeLoading, avatarUrl } = storeToRefs(piniaStore);
    const userState = piniaStore.$state.userState;  //引用地址也是响应式

    const isReturn=computed(()=>{
        return router.currentRoute.value.path==='/home/main'?false:true;
    })

    const fileLoading = ref(false);
    const fileContentLoading = ref(false);
    const formRef = ref<FormInstance>();
    const curFile = ref<UploadFile>();

    interface Form {
        content: string;
    }

    const form = reactive<Form>({
        content: '',
    })

    const rule = reactive({
        content: [
            { required: true, message: '请输入描述信息', trigger: 'blur' },
        ]
    })

    //返回页面
    function returnMain() {
        router.push('/home/main');
    }

    //下拉框处理
    function handleCommand(command: string) {
        switch (command) {
            case '1':
                router.push('/home/user');
                break;
            case '2':
                router.push('/home/download');
                break;
            case '3':
                router.push('/home/upload');
                break;
        }
    }

    //选取文件
    function choosefile(file: UploadFile) {
        fileLoading.value = false;
        fileContentLoading.value = true;

        curFile.value = file;
    }

    //后端中转上传文件
    async function uploadFile() {
        if (!curFile.value) return;

        let formData = new FormData();

        try {
            const hash = await getFileHash(curFile.value.raw as File);
            formData.append(NumConstant.HASH_NAME, hash);

            formData.append(NumConstant.UID_NAME, curFile.value.uid.toString());
            formData.append(NumConstant.FILE_NAME, curFile.value.raw as File);
            formData.append(NumConstant.CONTENT_NAME, form.content);

            new AsyncTask<Result<void>, void>(
                () => upload(formData),
                async (res) => {
                    DefaultSuccessHandler('上传成功');

                    if(router.currentRoute.value.path==='/home/upload'){
                        await piniaStore.uploadinit(); //刷新上传页面
                    }

                    form.content = '';
                    curFile.value = undefined;
                },
                (e)=>{
                    form.content = '';
                    curFile.value = undefined;

                    defaultErrorHandler(e);
                }
            ).run();
        } catch (e) {
            defaultErrorHandler(e);
        }
    }

    //前端直传
    async function uploadDirect() {
        if (!curFile.value || !curFile.value.raw) return;

        try {
            const hash = await getFileHash(curFile.value.raw as File);
            const size = curFile.value.size as number;

            const applyUrlDto: ApplyUrlDto = {
                fileName: curFile.value.name,
                uid: curFile.value.uid.toString(),
                hash: hash,
                contentType: curFile.value.raw.type,
                fileSize: size,
                description: form.content,
            };

            const preSignUrl = await getPreSignUrl(applyUrlDto);

            if (router.currentRoute.value.path === '/home/upload') {
                await piniaStore.uploadinit(); //刷新上传页面
            }

            const uploadDirectDto: UploadDirectDto = {
                file: curFile.value.raw,
                fileHash: hash,
                preSignUrl: preSignUrl.data.url,
            }

            await uploadDirectly(uploadDirectDto);

            const finishDto: FinishDto = {
                id: preSignUrl.data.id,
                fileSize: size,
            }

            await updateFileStatus(finishDto);

            if (router.currentRoute.value.path === '/home/upload') {
                await piniaStore.uploadinit(); //刷新上传页面
            }

            form.content = '';
            curFile.value = undefined;
        } catch (e) {
            form.content = '';
            curFile.value = undefined;

            defaultErrorHandler(e);

            console.log(e);
        }
    }

    //上传文件
    function uploadMain() {
        if (!curFile.value) return;

        formRef.value?.validate((valid) => {
            if (!valid) return;

            fileContentLoading.value = false;

            const size= curFile.value?.size as number;

            if(!size) return;

            const sizeInMB = size / (1024 * 1024);

            if(sizeInMB <= 1){
                uploadFile();
            } else if(sizeInMB <= 100){
                uploadDirect();
            } else {
                const shardingUpload = new ShardingUpload();

                shardingUpload.upload(curFile.value as UploadFile,form.content).then(() => {
                  DefaultSuccessHandler('分片上传成功'); 
                  
                  form.content = '';
                  curFile.value = undefined;
                }).catch((e) => {
                  form.content = '';
                  curFile.value = undefined;

                  defaultErrorHandler(e);
                });
            }
        })
    }
</script>

<style scoped>
    .content {
        background: url('@/assets/index-background-rotate.png') no-repeat center center;
        background-size: cover;
        /*图片撑满容器 */
    }

    @media screen and (min-width: 1024px) {
        .content {
            background-image: url('@/assets/index-background.png');
            background-size: cover;
        }
    }

    :deep(.upload .el-upload) {
        width: 100%;
        height: 400px;
    }
</style>