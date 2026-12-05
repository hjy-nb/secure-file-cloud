import dayjs from 'dayjs';
import { ref } from 'vue';

export default class CountDown {
    private endTime: number=0;                 //结束时间戳
    private timerId: ReturnType<typeof setTimeout> | null = null;      //定时器id 防止重复创建定时器
    private countdown=ref(0);               //倒计时

    constructor() {
        
    }

    start(duration: number): void {
        if(this.timerId !== null) return;

        this.endTime = dayjs().add(duration, 'second').valueOf();  //计算结束时间戳

        this.update();
    }

    //
    /**
     * 更新倒计时的方法
     * 计算剩余时间并更新倒计时状态
     */
    private update(): void{
        // 计算剩余时间（秒），使用Math.ceil向上取整
        const remaining=Math.ceil((this.endTime-dayjs().valueOf())/1000);

        // 如果剩余时间小于等于0，结束倒计时
        if(remaining<=0){
            // 设置倒计时为0
            this.countdown.value = 0;
            // 清除定时器
            this.timerId = null;
            // 退出函数
            return;
        }

        // 更新倒计时值
        this.countdown.value = remaining;
        // 设置定时器，每200毫秒调用一次update方法
        this.timerId = setTimeout(() => this.update(), 200);
    }

    getCountdown() {
        return this.countdown;
    }
}