import axios from 'axios';
import type { InternalAxiosRequestConfig } from 'axios';
import DefaultErrorHandler from '../DefaultErrorHandler';
import AccessToken from '@/utils/token/AccessToken';
import {BaseError} from '@/error/BaseError';
import {refreshTokenTask} from '@/utils/AsyncTask';
import { NumConstant } from '../NumConstant';
import { AxiosError } from 'axios';
import router from '@/router/index';


interface CustomAxiosRequestConfig extends InternalAxiosRequestConfig {
    isFilter?: boolean; //自定义属性，表示请求拦截器是否放行
    isRefresh?: boolean; //自定义属性，表示请求拦截器是否加csrf token
    isDirect?: boolean; //自定义属性，表示请求拦截器是否直接返回直传时
}

export interface EDUError extends AxiosError{
    isBusiness?: boolean;  //自定义属性，表示是否是业务错误
    isThen?: boolean;  //自定义属性，用于在then回调中判断是否是token异常从而清除token防止残留
}

const axiosInstance = axios.create({
    baseURL:'/hjy/file',
    timeout:5000,
    withCredentials:true,  //允许跨域携带cookie信息
    responseType:'json',  //响应数据类型
    xsrfCookieName:NumConstant.CSRF_T_NAME,  //后端生成的csrftoken的cookie名称
    xsrfHeaderName:NumConstant.CSRF_T_NAME_HEADER  //前端请求头携带csrftoken的名称
});

axiosInstance.interceptors.request.use(
    (config: CustomAxiosRequestConfig) => {
        if(config.isFilter || config.isDirect) return config;

        try{
            const token = AccessToken.getToken();        //抛出异常进入error回调/catch回调

            config.headers.set(NumConstant.ACC_T_NAME, token);

            return config;
        } catch(error){
            if(error instanceof BaseError) {
                AccessToken.removeToken(); //清除token

                //必须返回一个promise
                return refreshTokenTask.retry(3)
                .then((res) => {
                    const token = AccessToken.getToken();
                    config.headers.set(NumConstant.ACC_T_NAME, token);

                    return config;
                })
                .catch((error) => {
                    AccessToken.removeToken();
                    router.push('/login');

                    throw error;
                })
            } else{
                //不是BaseError，那token没问题,不用重新登录
                throw error;
            }
        } 
    },
    (error: EDUError) => {         //也会进入请求拦截器error回调
        DefaultErrorHandler(error);

        return Promise.reject(error);
    }
);

axiosInstance.interceptors.response.use(
    (response) => {
        if(response.data!='' && response.data.code !== NumConstant.SUCCESS) {
            const error: EDUError = {
                //用什么写什么就行
                isBusiness: true,
                response: response,
                message: response.data.message,
                code: response.data.code
            } as EDUError;

            //进入到catch回调，不会进入本级的error回调
            return Promise.reject(error);
        }

        return response.data;
    },
    (error: EDUError) => {
        return Promise.reject(error);
    }
);

export default axiosInstance;