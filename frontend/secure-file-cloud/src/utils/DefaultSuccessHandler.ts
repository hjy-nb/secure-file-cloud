import { ElMessage } from 'element-plus';

export default function defaultSuccessHandler(message: string): void {
     ElMessage.success({
         message: message,
         duration: 3000,
         showClose: true,
         placement: 'top',
         appendTo: document.body
     });
}