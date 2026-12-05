import type { EDUError } from "@/utils/axios/Axios";
import  DefaultErrorHandler  from "@/utils/DefaultErrorHandler";

export function checkCode(error: EDUError): void{
    if(!error.isBusiness) {
        DefaultErrorHandler(error,error.response?.status.toString()); 
         
        return;
    }
    
    switch(error.code){
        default: DefaultErrorHandler(error.message, error.code); // 默认错误处理，传入消息和代码
    }
}