import { ElMessage } from 'element-plus';

function extractErrorMessage(e: unknown): string {
  // 字符串直接返回
  if (typeof e === 'string') return e;

  // 原生 Error
  if (e instanceof Error) return e.message;

  // axios 错误对象
  if (typeof e === 'object' && e !== null) {
    const err = e as any;

    // 业务错误：{ code: 400, message: 'xxx' }
    //?表示如果不存在，直接返回不访问调用链后信息
    if (err.response?.data?.message) return err.response.data.message;

    // HTTP 状态错误
    if (err.response?.statusText) return `${err.response.statusText}`;

    // axios 自身抛的消息
    if (err.message) return err.message;
  }

  return '操作失败，请稍后重试';
}

export default function defaultErrorHandler(e: unknown,code?:string): void {
     ElMessage.error({
         message: `请求失败-错误码:${code}-错误信息:${extractErrorMessage(e)}`,
         duration: 3000,
         showClose: true,
         placement: 'top',
         appendTo: document.body
     });
}