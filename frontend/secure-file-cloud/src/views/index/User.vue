<template>
    <div class="full frjic">
        <div class="h-[90%] w-[90%] content rounded-lg shadow-lg fl gap-4">
            <span class="text-il mt-2 pl-2">个人中心</span>

            <div class="flex-1 w-full fcic gap-8 pt-3">
                <el-upload :auto-upload="false" :multiple="false" class="relative" :on-change="chooseAvatar" :show-file-list="false" accept="image/png,image/jpeg,image/jpg">
                    <el-avatar :size="80" :src="avatarUrl"></el-avatar>

                    <div class="absolute bottom-0 right-1 w-[30px] h-[30px] rounded-full frjic text-[1em] text-pf bg-sf">
                        <div class="i-lucide-camera"></div>
                    </div>
                </el-upload>

                <el-dialog v-model="avatarLoading" header-class="font-bold" title="修改密码" width="70%" align-center center
                    transition="dialog-bounce">
                    <div class="h-[600px] w-full">
                        <VueCropper ref="avatarRef" :img="avatarImg" :auto-crop="true" :fixed="true" :fixed-number="[1, 1]"
                          :fixed-box="false" :center-box="true" :output-size="1" :info-true="true" output-type="png"></VueCropper>
                    </div>
                    <template #footer>
                        <el-button @click="avatarLoading = false" :disabled="avatarCutLoading">取消</el-button>

                        <el-button type="success" @click="updateAvatar" :disabled="avatarCutLoading">确定</el-button>
                    </template>
                </el-dialog>

                <el-form :model="form" :rules="rules" class="fl justify-center gap-4 w-[80%]">
                    <el-form-item prop="nickname">
                        <el-input v-model.trim="form.nickname" class="input" show-word-limit autocomplete="text"
                            maxlength="36" clearable @change="updateNickname" :disabled="nicknameLoading">
                            <template #prefix>
                                <div class="i-lucide-component text-[2em] text-p"></div>呢称
                                &nbsp&nbsp&nbsp&nbsp&nbsp&nbsp
                            </template>
                        </el-input>
                    </el-form-item>

                    <el-form-item prop="username">
                        <el-input v-model="form.username" class="input" autocomplete="text" disabled>
                            <template #prefix>
                                <div class="i-lucide-code text-[2em] text-p"></div>账号 &nbsp&nbsp&nbsp&nbsp&nbsp&nbsp
                            </template>
                        </el-input>
                    </el-form-item>

                    <el-form-item prop="password">
                        <el-input v-model="form.password" class="input" autocomplete="text" :disabled="passwordLoading"
                            @focus="passwordFocus">
                            <template #prefix>
                                <div class="i-lucide-lock-keyhole text-[2em] text-p"></div>密码
                                &nbsp&nbsp&nbsp&nbsp&nbsp&nbsp
                            </template>
                        </el-input>
                    </el-form-item>

                    <el-form-item prop="phone">
                        <el-input v-model.trim="form.phone" class="input" autocomplete="tel" clearable
                            @focus="phoneFocus" :disabled="phoneLoading">
                            <template #prefix>
                                <div class="i-lucide-smartphone text-[2em] text-p"></div>手机号 &nbsp&nbsp
                            </template>
                        </el-input>
                    </el-form-item>
                </el-form>

                <el-dialog v-model="passwordLoading" header-class="font-bold" title="修改密码" width="70%" align-center
                    center transition="dialog-bounce">
                    <ChangePassword ref="changePasswordRef"></ChangePassword>
                </el-dialog>

                <el-dialog v-model="phoneLoading" header-class="font-bold" title="修改手机号" width="70%" align-center center
                    transition="dialog-bounce">
                    <div class="full fcic pt-5">
                        <el-form ref="formRef" :model="formPhone" :rules="rulePhone" class="fl justify-center gap-4 w-[80%]"
                            :disabled="loading">
                            <el-form-item prop="phone">
                                <el-input v-model.trim="formPhone.phone" ref="phoneRef" class="input" placeholder="手机号码"
                                    show-word-limit autocomplete="tel" clearable>
                                    <template #prefix>
                                        <div class="i-lucide-smartphone text-[2em] text-p"></div>
                                    </template>
                                </el-input>
                            </el-form-item>

                            <el-link underline="hover" type="success" class="self-end" @click="onCode" :disabled="loading || countDownLoading > 0">
                                获取验证码 {{ countDownLoading > 0 ? countDownLoading : '' }}
                            </el-link>

                            <el-form-item prop="code">
                                <el-input v-model="formPhone.code" ref="codeRef" class="input" type="password"
                                    placeholder="验证码" show-password autocomplete="one-time-code" clearable>
                                    <template #prefix>
                                        <div class="i-lucide-code text-[2em] text-p"></div>
                                    </template>
                                </el-input>
                            </el-form-item>

                            <el-form-item>
                                <my-button nateve-type="submit" :loading="loading" @click="onChangePhone">
                                    修改手机号
                                </my-button>
                            </el-form-item>
                        </el-form>
                    </div>
                </el-dialog>
            </div>
        </div>
    </div>
</template>

<script lang='ts' setup>
    import { ref,computed } from 'vue';
    import { storeToRefs } from 'pinia';
    import pinia from '@/stores/pinia';
    import type { LoginInfoVo,ChangePhoneDto,SendCodeParams } from '@/utils/axios/api/Auth';
    import {sendCode,changePhone,changeUserInfo,changeUserAvatar} from '@/utils/axios/api/Auth';
    import { AsyncTask } from '@/utils/AsyncTask';
    import type Result from '@/utils/Result';
    import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';
    import ChangePassword from '@/components/ChangePassword.vue';
    import type { FormInstance,UploadFile  } from 'element-plus/lib';
    import CountDown from '@/utils/CountDown';
    import {maskUtil} from '@/utils/MaskUtil';
    import {VueCropper} from 'vue-cropper';
    import "vue-cropper/dist/index.css";
    import {NumConstant} from '@/utils/NumConstant';

    const piniaStore = pinia();

    const userState = piniaStore.$state.userState;  //引用地址也是响应式

    const {avatarUrl}=storeToRefs(piniaStore);

    const changePasswordRef=ref();

    //&nbsp空格

    interface Form {
        nickname: string;
        username: string;
        password: string;
        phone: string;
    }

    //表单数据
    const form = reactive<Form>({
        nickname: (userState.userInfo as LoginInfoVo).nickname,
        username: (userState.userInfo as LoginInfoVo).username,
        password: '******',
        phone: (userState.userInfo as LoginInfoVo).phone,
    })

    const rules = reactive({
        phone: [
            { required: true, message: '请输入手机号', trigger: 'blur' },
        ],
        nickname: [
            { required: true, message: '请输入昵称', trigger: 'blur' },
        ],
        username: [
            { required: true, message: '请输入账号', trigger: 'blur' },
        ],
        password:[
            { required: true, message: '请输入密码', trigger: 'blur' },
        ]
    })

    //修改昵称相关
    const nicknameLoading = computed(() => {
        return updateNicknameTask.getLoading().value;
    }) 

    const updateNicknameTask=new AsyncTask<Result<void>,void>(
        ()=>changeUserInfo({nickname:form.nickname}),
        (res:Result<void>)=>{
            DefaultSuccessHandler('修改昵称成功');

            (userState.userInfo as LoginInfoVo).nickname=form.nickname;
        }
    );

    //修改密码相关
    const passwordLoading = ref(false);

    //修改头像相关
    const avatarLoading = ref(false);
    const avatarImg = ref("");   //头像
    const avatarRef = ref(); 
    let formData=new FormData();

    const avatarCutLoading=computed(()=>{
        return avatarTask.getLoading().value;
    })

    const avatarTask = new AsyncTask<Result<void>, void>(
        () => changeUserAvatar(formData),
        (data: Result<void>) => {
            avatarLoading.value = false;

            URL.revokeObjectURL(avatarImg.value);  //释放URL对象

            formData = new FormData();  //清空FormData对象

            DefaultSuccessHandler('修改头像成功');
        }
    );

    //修改手机号相关
    const phoneLoading = ref(false);

    const formRef = ref<FormInstance>();   //表单引用
    const phoneRef = ref();   //手机号输入框引用
    const codeRef = ref();   //验证码输入框引用
    const loading = computed(() => changePhoneTask.getLoading().value);   //修改按钮的loading状态
    const countDown = new CountDown;   //验证码倒计时
    const countDownLoading = computed(() => countDown.getCountdown().value);   //倒计时

    interface FormPhone {
        phone: string;
        code: string;
    }

    const formPhone = reactive<FormPhone>({
        phone: '',
        code: ''
    })

    const changePhoneDto: ChangePhoneDto = {
        phone: formPhone.phone,
        code: formPhone.code,
    }

    const rulePhone = reactive({
        phone: [
            { required: true, message: '请输入手机号', trigger: 'blur' },
            { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        code: [
            { required: true, message: '请输入验证码', trigger: 'blur' },
        ]
    })

    const sendCodeTask = new AsyncTask<Result<void>, void>(  //获取验证码处理器
        () => sendCode({ phone: changePhoneDto.phone } as SendCodeParams),
        (data: Result<void>) => {
            DefaultSuccessHandler('验证码已发送');
        }
    );

    const changePhoneTask = new AsyncTask<Result<void>, void>(  //修改手机号处理器
        () => changePhone(changePhoneDto),
        (data: Result<void>) => {
            DefaultSuccessHandler('修改手机号成功');

            form.phone = maskUtil(changePhoneDto.phone,3,4,3);
        }
    );

    function onCode() {      //获取验证码
        changePhoneDto.phone = phoneRef.value?.input.value;

        formRef.value?.validateField('phone', (valid) => {
            if (!valid) return;

            countDown.start(60);

            sendCodeTask.run();
        })
    }

    function onChangePhone() {  //修改手机号
        changePhoneDto.phone = phoneRef.value?.input.value;
        changePhoneDto.code = codeRef.value?.input.value;

        formRef.value?.validate((valid) => {
            if (!valid) return;

            changePhoneTask.run();
        })
    }

    //修改昵称
    function updateNickname() {
        updateNicknameTask.run();
    }

    //密码框聚焦
    function passwordFocus() {
        changePasswordRef.value?.onReset();

        passwordLoading.value = true;
    }

    //手机号框聚焦
    function phoneFocus() {
        formRef.value?.resetFields();

        phoneLoading.value = true;
    }

    //选取头像
    function chooseAvatar(file: UploadFile) {
        avatarImg.value = URL.createObjectURL(file.raw as Blob);

        avatarLoading.value = true;

        formData.append(NumConstant.UID_NAME,file.uid.toString());
    }

    //修改头像
    function updateAvatar() {
        avatarRef.value?.getCropBlob((blob: Blob) => {
            const file = new File([blob], 'avatar.png', { type: 'image/png' });

            formData.append(NumConstant.FILE_NAME, file);  //将文件添加到FormData对象中

            avatarTask.run().then(() => {
                if(avatarUrl.value) URL.revokeObjectURL(avatarUrl.value);

                avatarUrl.value = URL.createObjectURL(blob);
            })
        })
    }
</script>

<style scoped>
   .input {
     --el-input-height: 50px; /* 输入框高度 */
   }

   .content {
        background: url('@/assets/index-background-2.png') no-repeat center center;
        background-size: cover;
        /*图片撑满容器 */
    }
</style>