export default interface Result<T> {
    code: string,
    message: string,
    data: T,
    success: boolean
}
