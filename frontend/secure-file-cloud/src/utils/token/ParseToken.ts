import { jwtDecode } from "jwt-decode";

interface TokenPayload {
    sub?: string;
    exp?: number;
    iat?: number;
}

//返回claim对象
export function parseToken(token: string): TokenPayload | null {
    try {
        return jwtDecode(token);
    } catch (error) {
        return null;
    } 
}