<template>
   <div class="full fcic pt-5">
        <el-form ref="formRef" :model="form" :rules="rules" class="fl justify-center gap-4 w-[80%]" :disabled="loading">
            <el-form-item prop="phone">
                <el-input v-model.trim="form.phone" ref="phoneRef" class="input" placeholder="手机号码" show-word-limit
                    autocomplete="tel" clearable>
                    <template #prefix>
                        <div class="i-lucide-smartphone text-[2em] text-p"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-link underline="hover" type="success" class="self-end" @click="onCode" :disabled="loading || countDownLoading>0">
                获取验证码 {{ countDownLoading>0 ? countDownLoading : ''}}
            </el-link>

            <el-form-item prop="code">
                <el-input v-model="form.code" ref="codeRef" class="input" type="password" placeholder="验证码"
                    show-password autocomplete="one-time-code" clearable>
                    <template #prefix>
                        <div class="i-lucide-code text-[2em] text-p"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item>
                <my-button nateve-type="submit" :loading="loading" @click="onLogin">
                    登录/一键注册
                </my-button>
            </el-form-item>
        </el-form>
    </div>
</template>

<script lang='ts' setup>
  import { ref,reactive, computed } from 'vue';
  import type { FormInstance } from 'element-plus/lib';
  import { AsyncTask } from '@/utils/AsyncTask';
  import type Result from '@/utils/Result';
  import MyButton from '@/components/MyButton.vue';
  import type {PhoneLoginDto,LoginVo,SendCodeParams} from '@/utils/axios/api/Auth';
  import { phoneLogin,sendCode } from '@/utils/axios/api/Auth';
  import AccessToken from '@/utils/token/AccessToken';
  import router from '@/router/index';
  import DefaultErrorHandler from '@/utils/DefaultErrorHandler';
  import CountDown from '@/utils/CountDown';
  import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';
  import type {EDUError} from '@/utils/axios/Axios';

  const emit= defineEmits(['lossPassword']);

  //ref对象绑定在 setup 的顶层作用域中
  const formRef = ref<FormInstance>();   //表单引用
  const phoneRef = ref();   //手机号输入框引用
  const codeRef = ref();   //验证码输入框引用
  const loading = computed(() => task.getLoading().value);   //登录按钮的loading状态
  const countDown = new CountDown;   //验证码倒计时
  const countDownLoading = computed(() => countDown.getCountdown().value);   //倒计时

  interface Form {
    phone: string;
    code: string;
  }

  //表单数据
  const form = reactive<Form>({
    phone: '',
    code: ''
  })

  const rules = reactive({
    phone: [
      { required: true, message: '请输入手机号', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
    ],
    code:[
      { required: true, message: '请输入验证码', trigger: 'blur' },
    ]
  })

  //登录参数
  const loginParam: PhoneLoginDto = {
    phone: form.phone,
    code: form.code,
    role: 'user'
  }

  //登录处理器
  const task = new AsyncTask<Result<LoginVo>,void>(
    () => phoneLogin(loginParam),
    (data: Result<LoginVo>) => {
      const content= data.data;

      if(!content.accessToken) {
        return Promise.reject({
          isThen: true,
          message: "accessToken字段不存在",
        } as EDUError);
      }

      try{
        AccessToken.setToken(content.accessToken);

        //登录成功
        DefaultSuccessHandler('登录成功');

        //跳转到首页
        router.push('/home');
      } catch(error) {
        const errorObj = error as Error;

        return Promise.reject({
            isThen: true,
            message: errorObj.message,
        } as EDUError)
      }
    }
  );

  //获取验证码处理器
  const sendCodeTask = new AsyncTask<Result<void>,void>(
    () => sendCode({phone: form.phone} as SendCodeParams),
    (data: Result<void>) => {
      DefaultSuccessHandler('验证码已发送');
    }
  );

  //获取验证码
  function onCode(){
    loginParam.phone = phoneRef.value?.input.value;

    formRef.value?.validateField('phone', (valid) => {
        if(!valid) return;

        countDown.start(60);
        
        sendCodeTask.run();
    })
  }

  //登录
  function onLogin() {
    //自动填充同步值
    loginParam.phone = phoneRef.value?.input.value;
    loginParam.code = codeRef.value?.input.value;

    //表单验证
    formRef.value?.validate((valid) => {
      if (!valid) return;

      task.run().catch((error: EDUError) => {
        if(error.isThen){
          AccessToken.removeToken();   //防止token存留

          //登录失败,重新登录就行不用刷新页面
          DefaultErrorHandler(error.message);  //处理异常
        }
      })
    });
  }
</script>

<style scoped>
  .input {
     --el-input-height: 50px; /* 输入框高度 */
  }
</style>