import {ref} from "vue";
import {refreshToken} from "@/utils/axios/api/Auth";
import type {LoginVo} from '@/utils/axios/api/Auth'
import type {EDUError} from "@/utils/axios/Axios";
import {checkCode} from '@/utils/BusinessErrorHandler';
import AccessToken from "@/utils/token/AccessToken";
import type Result from "@/utils/Result";
import {ErrorCode} from "@/error/ErrorCode";
import {BaseError} from "@/error/BaseError";

// 异步任务，防重复提交
export class AsyncTask<R,T=R> {
    //?表示属性可选
    private fn: () => Promise<R>;  //要执行的函数
    private thenHandler: (data: R) => T|Promise<T>;           //then中的回调函数
    private catchHandler?: (err:EDUError) => T|Promise<T>;  //catch中的回调函数
    private readonly loading = ref(false);        //要绑定el-botton的loading状态
    private currentPromise: Promise<T | void>| null;  //当前promise

    //和java类似要预先定义才能赋值，否则会报错
    constructor(fn: () => Promise<R>,thenHandler: (data: R) => T|Promise<T>,catchHandler?: (err:EDUError) => T|Promise<T>) {
        this.fn = fn;
        this.thenHandler= thenHandler;
        this.catchHandler = catchHandler;
        this.currentPromise = null;
    }

    //响应拦截器中放出业务错误码，这里统一处理,注意要区分
    run() : Promise<T | void>{
        //返回失败的promise，防止多次调用
        if(this.loading.value&&this.currentPromise) return this.currentPromise;

        this.loading.value = true;

        //异步，直接执行后续this.currentPromise = execute()
        //fn应确保返回一个promise，里面不会throw，否则不会进入then/catch
        const execute:()=> Promise<T | void> = () => {
            return this.fn().then(data=>this.thenHandler(data))
            .catch((err:EDUError)=>{
                if(this.catchHandler) this.catchHandler(err);
                else checkCode(err);
            })
        }

        this.currentPromise = execute().finally(()=>{
            this.loading.value = false;
            this.currentPromise = null;
        })

        return this.currentPromise;
    }

    //可重试
    retry(maxRetryCount:number) : Promise<T | void>{
        if(this.loading.value&&this.currentPromise) return this.currentPromise;

        this.loading.value = true;

        let retries = 0;              // ✅ 每次调用自动初始化为 0，无需刷新
        const maxRetries = maxRetryCount;  // ✅ 最大重试次数

        const execute:()=> Promise<T | void> = () => {
            return this.fn().then(data=>this.thenHandler(data))
            .catch((err:EDUError)=>{
                if(!err.isBusiness&& retries<maxRetries) {
                    retries++;

                    return execute();
                }

                checkCode(err);
                throw err;
            })
        }

        this.currentPromise = execute().finally(()=>{
            this.loading.value = false;
            this.currentPromise = null;
        })

        return this.currentPromise;
    }

    getLoading() {
        return this.loading;
    }
}

//刷新token任务可能在多处地方执行，所以防重复单例模式
export const refreshTokenTask = new AsyncTask<Result<LoginVo>,void>(
    ()=>refreshToken(),
    (data: Result<LoginVo>)=>{
      const content= data.data;

      if(!content.accessToken) {
        throw new BaseError(ErrorCode.ACC_T_FILED_ERROR, "accessToken字段不存在")
      }

      //有错误默认抛出就行，进入refreshTokenTask.retry().catch()中处理
      AccessToken.setToken(content.accessToken);
    }
);