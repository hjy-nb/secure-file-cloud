export enum ErrorCode {
    //token
    NO_TOKEN = 'NOTOKEN', // token不存在
    ACC_T_FILED_ERROR = 'ACCTIDERROR', // acc_t字段不存在
    TOKEN_EXPIRED = 'TOKENEXPIRED', // token过期
    TOKEN_FORMAT_ERROR = 'TOKENFORMATERROR', // token格式错误

    //auth
    USERNAME_ERROR='1001', //学号不存在
    PASSWORD_ERROR='1002', //密码错误
    USER_ID_ERROR='1003', //用户id不存在
}