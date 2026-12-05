import {parseToken} from "@/utils/token/ParseToken";
import dayjs from "dayjs";
import {BaseError} from "@/error/BaseError";
import {ErrorCode} from "@/error/ErrorCode";

interface Token {
  accessToken: string;
  expireTime: number;           //过期时间戳
}

const flag: number = 60 * 1000; //离真正过期时间间隔，1分钟

class AccessToken {
  private token: Token | null = null;

  setToken(oriToken: string): void{
    const claim = parseToken(oriToken);

    if(!claim) throw new BaseError(ErrorCode.TOKEN_FORMAT_ERROR, 'token格式错误,请重新设置');

    this.token = {
      accessToken: oriToken,
      expireTime: claim.exp ? claim.exp * 1000 - flag : 0
    }; //提前1分钟过期
  }

  getToken() {
    if(!this.token) throw new BaseError(ErrorCode.NO_TOKEN, 'token不存在');

    if(dayjs().isAfter(dayjs(this.token.expireTime))) throw new BaseError(ErrorCode.TOKEN_EXPIRED, 'token快过期');

    return this.token.accessToken;
  }

  removeToken() {
    this.token = null;
  }
}

export default new AccessToken();