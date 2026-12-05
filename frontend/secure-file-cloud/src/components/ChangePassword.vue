<template>
    <div class="full pt-5">
        <el-form ref="formRef" :model="form" :rules="rules" class="fl justify-center w-full" :disabled="loading_password">
            <el-form-item prop="username">
                <el-input v-model.trim="form.username" ref="usernameRef" class="input" placeholder="账号" autocomplete="username" clearable>
                    <template #prefix>
                        <div class="i-lucide-notebook-tabs text-[2em] text-green-700"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item prop="phone">
                <el-input v-model.trim="form.phone" ref="phoneRef" class="input" placeholder="请输入手机号" autocomplete="tel" :disabled="countdown>0" clearable>
                    <template #prefix>
                        <div class="i-lucide-calendar text-[2em] text-green-700"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item>
                <MyButton :loading="loading_code" :disabled="countdown > 0" @click="OnSendCode">
                    {{ countdown > 0 ? `${countdown}s后重新发送` : `发送验证码` }}
                </MyButton>
            </el-form-item>

            <el-form-item prop="code">
                <el-input v-model.trim="form.code" ref="codeRef" class="input" placeholder="请输入验证码" autocomplete="one-time-code" clearable>
                    <template #prefix>
                        <div class="i-lucide-notebook-tabs text-[2em] text-green-700"></div> 
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item prop="password_1">
                <el-input v-model="form.password_1" ref="newPasswordRef" class="input" type="password" placeholder="请输入新密码" show-password autocomplete="new-password" clearable>
                    <template #prefix>
                        <div class="i-lucide-lock-keyhole text-[2em] text-green-700"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item prop="password_2">
                <el-input v-model="form.password_2" ref="confirmPasswordRef" class="input" type="password" placeholder="确认新密码" show-password autocomplete="new-password" clearable>
                    <template #prefix>
                        <div class="i-lucide-lock-keyhole text-[2em] text-green-700"></div>
                    </template>
                </el-input>
            </el-form-item>

            <el-form-item>
                <MyButton :loading="loading_password" @click="onModifyPassword">
                    修改密码
                </MyButton>
            </el-form-item>
        </el-form>
    </div>
</template>

<script lang='ts' setup>
  import { AsyncTask } from '@/utils/AsyncTask';
  import type Result from '@/utils/Result';
  import MyButton from '@/components/MyButton.vue';
  import type { FormInstance, FormItemRule } from 'element-plus';
  import { ref, watch, reactive, computed } from 'vue';
  import CountDown from '@/utils/CountDown';
  import {sendCode, changePassword} from '@/utils/axios/api/Auth';
  import type {SendCodeParams, ChangePasswordParams} from '@/utils/axios/api/Auth';
  import DefaultSuccessHandler from '@/utils/DefaultSuccessHandler';

  const emit= defineEmits(['modifyPassword']);
  const formRef = ref<FormInstance>();   //获取表单引用对象
  const usernameRef = ref();   //获取用户名输入框引用对象
  const phoneRef = ref();   //获取手机输入框引用对象
  const codeRef = ref();   //获取验证码输入框引用对象
  const newPasswordRef = ref();   //获取新密码输入框引用对象
  const confirmPasswordRef = ref();   //获取确认密码输入框引用对象
  const loading_password=computed(() => task_password.getLoading().value);   //修改密码按钮的loading状态
  const loading_code=computed(() => task_code.getLoading().value);   //发送验证码按钮的loading状态
  const countDown = new CountDown();              //倒计时对象
  const countdown =computed(() => countDown.getCountdown().value);   //倒计时

  interface Form {
    username: string,
    phone: string,
    code: string,
    password_1: string,
    password_2: string
  }

  //表单对象
  const form = reactive<Form>({
    username: '',
    phone: '',
    code: '',
    password_1: '',
    password_2: ''
  })

  // 验证两次密码是否一致
  const validatePassword2: FormItemRule['validator'] = (rule, value, callback) => {
    if (!value) {
      callback(new Error('请再次输入密码'))
    } else if (value !== form.password_1) {
      callback(new Error('两次输入密码不一致'))
    } else {
      callback()
    }
  }

  //名字要与表单对象中的属性名一致
  const rules = reactive({
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
      { pattern: /^[0-9]{12}$/, message: '账号长度为12位', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入手机号', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
    ],
    code: [
      { required: true, message: '请输入验证码', trigger: 'blur' },
    ],
    password_1:[
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 10, max: 18, message: '密码长度为10-18位', trigger: 'blur' }
    ],
    password_2: [
      { required:true, validator: validatePassword2, trigger: 'blur' }
    ]
  })

  //当password_2有值时且password_1的值改变时，自动重新校验password_2
  watch(() => form.password_1, () => {
    if (form.password_2) {
      formRef.value?.validateField('password_2');  //password_1有值时校验
    }
  });

  //发送验证码参数
  const sendCodeParam: SendCodeParams = {
    phone: form.phone,
  };

  //修改密码参数
  const changePasswordParam: ChangePasswordParams = {
    username: form.username,
    phone: form.phone,
    code: form.code,
    newPassword: form.password_1,
    confirmPassword: form.password_2
  };

  //发送验证码
  const task_code = new AsyncTask<Result<void>,void>(
    () => sendCode(sendCodeParam),
    (data: Result<void>) =>{
      //发送验证码成功后收到验证码，前端不需要做任何处理，直接等待用户输入验证码即可
      DefaultSuccessHandler('验证码发送成功');
    }
  );

  //修改密码
  const task_password = new AsyncTask<Result<void>,void>(
    () => changePassword(changePasswordParam),
    (data: Result<void>) => {
      DefaultSuccessHandler('修改密码成功');  //提示修改密码成功

      onBack();  //修改密码成功后返回登录页
    }
  );

  //发送验证码
  function OnSendCode() {
    sendCodeParam.phone=phoneRef.value?.input.value;

    //先校验email
    formRef.value?.validateField(['username','phone'],(valid:boolean | undefined) => {
      if (!valid) return;

      countDown.start(60);  //开始倒计时
      
      task_code.run();
    })
  }

  //修改密码
  function onModifyPassword() {
    changePasswordParam.username=usernameRef.value?.input.value;
    changePasswordParam.phone=phoneRef.value?.input.value;
    changePasswordParam.code=codeRef.value?.input.value;
    changePasswordParam.newPassword=newPasswordRef.value?.input.value;
    changePasswordParam.confirmPassword=confirmPasswordRef.value?.input.value;

    //先整体校验
    formRef.value?.validate((valid:boolean | undefined) => {
      if (!valid) return;

      task_password.run();
    })
  }

  //返回登录页
  function onBack() {
    if(!loading_password.value) emit('modifyPassword');
  }

  //重置表单
  function onReset() {
    formRef.value?.resetFields();
  }

  defineExpose({
      loading_password,
      onReset
  })
</script>

<style scoped>
  .input {
     --el-input-height: 50px; /* 输入框高度 */
   }
</style>