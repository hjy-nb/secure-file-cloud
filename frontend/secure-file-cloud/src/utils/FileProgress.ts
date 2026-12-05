export class FileProgress {
    private record;

    constructor() {
        this.record = ref(new Map<string, number[]>());
    }

    // 记录文件上传进度
    public recordProgress(hash:string, progress:number[]) {
        this.record.value.set(hash, progress);
    }

    // 获取文件上传进度
    public getProgress(hash:string) {
        return this.record.value.get(hash);
    }
}

export default new FileProgress();