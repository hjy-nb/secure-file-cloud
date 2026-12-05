<template>
    <div class="full fcic pt-5">
        <el-form ref="formRef" :model="form" :rules="rules" class="fl justify-center gap-4 w-[80%]" :disabled="loading">
            <el-form-item prop="username">
                <el-input v-model.trim="form.username" ref="usernameRef" class="input" placeholder="账号" show-word-limit autocomplete="username" clearable>
                    <template #prefix>
                        <div class="i-lucide-notebook-tabs text-[2em] text-green-700"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item prop="password">
                <el-input v-model="form.password" ref="passwordRef" class="input" type="password" placeholder="密码" show-password  autocomplete="current-password" clearable>
                    <template #prefix>
                        <div class="i-lucide-lock-keyhole text-[2em] text-green-700"></div>
                    </template>
                </el-input>
            </el-form-item>
            
            <el-link underline="hover" type="success" class="self-end" @click="onLossPassword" :disabled="loading">忘记密码?</el-link>

            <el-form-item>
                <my-button nateve-type="submit" :loading="loading" @click="onLogin">
                  登录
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
  import type {LoginParams,LoginVo} from '@/utils/axios/api/Auth';
  import { login } from '@/utils/axios/api/Auth';
  import AccessToken from '@/utils/token/AccessToken';
  import router from '@/router/index';
  import DefaultErrorHandler from '@/utils/DefaultErrorHandler';
  import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';
  import type {EDUError} from '@/utils/axios/Axios';

  const emit= defineEmits(['lossPassword']);

  //ref对象绑定在 setup 的顶层作用域中
  const formRef = ref<FormInstance>();   //表单引用
  const usernameRef = ref();   //学号输入框引用
  const passwordRef = ref();   //密码输入框引用
  const loading = computed(() => task.getLoading().value);   //登录按钮的loading状态
  

  interface Form {
    username: string;
    password: string;
  }

  //表单数据
  const form = reactive<Form>({
    username: '',
    password: ''
  })

  const rules = reactive({
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
      { pattern: /^[0-9]{12}$/, message: '账号长度为12位', trigger: 'blur' }
    ],
    password:[
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 10,max:18, message: '密码长度为10-18位', trigger: 'blur'}
    ]
  })

  //登录参数
  const loginParam: LoginParams = {
    username: form.username,
    password: form.password,
    role: 'user'
  }

  //登录处理器
  const task = new AsyncTask<Result<LoginVo>,void>(
    () => login(loginParam),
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

  //登录
  function onLogin() {
    //自动填充同步值
    loginParam.username = usernameRef.value?.input.value;
    loginParam.password = passwordRef.value?.input.value;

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

  //跳转到忘记密码页面
  function onLossPassword() {
    emit('lossPassword')
  }
</script>

<style scoped>
  .input {
     --el-input-height: 50px; /* 输入框高度 */
  }
</style>