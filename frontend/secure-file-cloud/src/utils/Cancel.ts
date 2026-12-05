class Cancel {
    private cancelMap: Map<string, AbortController>;

    constructor() {
        this.cancelMap = new Map<string, AbortController>();
    }

    // 添加取消请求
    addCancelRequest(key: string, controller: AbortController) {
        this.cancelMap.set(key, controller);
    }

    //获取取消请求控制器
    getCancelRequest(key: string): AbortController | undefined {
        return this.cancelMap.get(key);
    }

    // 删除请求控制器
    cancelRequest(key: string) {
        this.cancelMap.delete(key);
    }
}

export default new Cancel();