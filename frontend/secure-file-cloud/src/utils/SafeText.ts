//安全获取文本的函数 (兜底处理 null/undefined)
export const safeText = (val: any, fallback = '-') => val ?? fallback;