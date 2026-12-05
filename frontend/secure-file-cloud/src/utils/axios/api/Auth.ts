import {get, post, put, del, patch} from '../Request';

//登录参数
export interface LoginParams {
    username: string;
    password: string;
    role: string;
}

//手机号登录参数
export interface PhoneLoginDto {
    phone: string;
    code: string;
    role: string;
}

//发送验证码参数
export interface SendCodeParams {
    phone: string;
}

//修改手机号
export interface ChangePhoneDto {
    phone: string;
    code: string;
}

//修改密码参数
export interface ChangePasswordParams {
    username: string;
    phone: string;
    code: string;
    newPassword: string;
    confirmPassword: string;
}

export interface LoginVo {
    accessToken: string;
}

//用户信息
export interface LoginInfoVo {
    username:string;   // 登录账号
    phone:string;   // 登录手机号
    nickname:string;   // 昵称
}

//修改用户信息
export interface ChangeUserInfoDto {
    nickname:string;   // 昵称
}

//手机号登录或注册
export function phoneLogin(params: PhoneLoginDto) {
    return post<LoginVo>('/auth/loginByPhone', params,{
        isFilter: true
    })
}

// 用户名登录
export function login(params: LoginParams) {
    return get<LoginVo>('/auth/loginByUsername', params,{
        isFilter: true
    });
}

//发送验证码
export function sendCode(params: SendCodeParams) {
    return get<void>('/auth/code', params,{
        isFilter: true
    });
}

//修改手机号
export function changePhone(params: ChangePhoneDto) {
    return patch<void>('/auth/changePhone', params,{
        isFilter: false
    });
}

//修改密码
export function changePassword(params: ChangePasswordParams) {
    return patch<void>('/auth/password', params,{
        isFilter: true
    });
}

//刷新access_token
export function refreshToken() {
    return get<LoginVo>('/auth/refresh',{},{
        isFilter: true
    });
}

//获取用户信息
export function getUserInfo() {
    return get<LoginInfoVo>('/auth/info',{},{
        isFilter: false
    });
}

//修改用户信息
export function changeUserInfo(params: ChangeUserInfoDto) {
    return patch<void>('/auth/changeInfo', params,{
        isFilter: false
    });
}

//修改用户头像
export function changeUserAvatar(file: FormData) {
    return post<void>('/auth/changeAvatar', file,{
        isFilter: false
    })
}
