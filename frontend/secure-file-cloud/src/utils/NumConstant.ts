export class NumConstant {
    //common
    static readonly SUCCESS='200';
    static readonly USERID='userId';
    static readonly USERNAME='USERNAME';
    static readonly ROLE='student';

    //token
    static readonly ACC_T_NAME='Authorization_ACCESS_TOKEN';  //ACCESS TOKEN
    static readonly REF_T_NAME='Authorization_REFRESH_TOKEN';  //REFRESH TOKEN
    static readonly CSRF_T_NAME='XSRF-TOKEN';  //csrf防护token
    static readonly CSRF_T_NAME_HEADER='X-XSRF-TOKEN';  //csrf防护token,请求头中名字
    
    //user
    static readonly FILE_NAME='file';
    static readonly UID_NAME='uid';
    static readonly HASH_NAME='hash';
    static readonly CONTENT_NAME='description';
    
}