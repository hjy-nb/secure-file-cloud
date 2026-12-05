export default interface PageResult<T> {
    records: T[];        // 当前页数据列表
    total: number;       // 总条数
    pages: number;        // 总页码
    size: number;        // 每页大小
    current: number;     // 当前页码
}