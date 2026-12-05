import AxiosInstance from "./Axios";
import type Result from "../Result";

//薄封装，统一返回Result类型
export function get<T>(url: string, params?: Record<string, any>,
    config?:Record<string, any>): Promise<Result<T>> {
  return AxiosInstance.get(url, { params, ...config });
}

//json参数的post请求，返回Result类型
export function post<T>(url: string, data?: any, config?:Record<string, any>): Promise<Result<T>> {
  return AxiosInstance.post(url, data, config);
}

//全量替换时用put请求
export function put<T>(url: string, data?: any, config?:Record<string, any>): Promise<Result<T>> {
  return AxiosInstance.put(url, data, config);
}

export function del<T>(url: string, config?:Record<string, any>): Promise<Result<T>> {
  return AxiosInstance.delete(url, config);
}

//局部修改时用patch请求
export function patch<T>(url: string, data?: any, config?:Record<string, any>): Promise<Result<T>> {
  return AxiosInstance.patch(url, data, config);
}