package com.yao.file.utils.enums;

/**
 * 常量枚举类
 */
public class NumConstant {
    //token相关
    public static final String ACC_T_NAME = "Authorization_ACCESS_TOKEN";
    public static final String REF_T_NAME = "Authorization_REFRESH_TOKEN";
    public static final String T_ID = "id";
    public static final String T_ROLE = "USERNAME";
    public static final long ACC_T_TIME =15*60*1000L;  //短token存活时间ms(15min)
    public static final long REF_T_TIME = 24*60*60*1000L;  //长token存活时间ms(1天)
    public static final String T_CONTENT="secure-file-cloud-auth-jwt-secret-key-must-be-at-least-32-chars-long-2026";


    //auth
    public static final String USER_INFO_PREFIX="USER_INFO_PREFIX";   //邮箱授权码
    public static final String AVATAR_PREFIX="avatar";   //头像前缀
    public static final String FILE_NAME="file";   //文件名
    public static final String UID_NAME="uid";   //文件路径

    //file
    public static final String FILE_DOWNLOAD_COUNT_PRE="FILE_DOWNLOAD_COUNT_PRE";   //用户下载文件次数前缀
    public static final String FILE_ID_NAME="fileId";   //文件哈希名
    public static final String USER_FILE_PRE="userFile";   //文件类型
    public static final String FILE_STATUS_PRE="FILE_STATUS";   //文件状态前缀
    public static final String FILE_TYPE_CACHE_KEY="FILE_TYPE_CACHE_KEY";   //文件类型缓存key
    public static final String FILE_COUNT_PRE="FILE_COUNT_PRE";   //文件下载次数前缀
    public static final String USER_FILE_COUNT="USER_FILE_COUNT";   //用户文件数量
    public static final String USER_FILE_SIZE="USER_FILE_SIZE";   //用户文件大小
    public static final String USER_CATEGORY_SIZE="USER_CATEGORY_SIZE";   //用户分类文件上传大小前缀
    public static final String USER_WEEK_UPLOAD="USER_WEEK_UPLOAD";   //用户一周上传文件数量前缀
    public static final String USER_UPLOADING_COUNT="USER_UPLOADING_COUNT";   //用户正在上传文件数量前缀
    public static final String FILE_ID="fileId";   //文件id名
    public static final String FILE_IDS="fileIds";   //文件id名
    public static final String FILE_TYPE_KEY="FILE_TYPE_KEY";
    public static final String USER_WEEK_DOWNLOAD="USER_WEEK_DOWNLOAD";   //用户一周下载文件数量前缀
    public static final String FILE_DOWNLOAD_TIME="FILE_DOWNLOAD_TIME";
    public static final String USER_DOWNLOAD_SIZE="USER_DOWNLOAD_SIZE";   //用户下载文件大小前缀
    public static final String USER_CATEGORY_DOWNLOAD_SIZE="USER_CATEGORY_DOWNLOAD_SIZE";   //用户分类文件下载大小前缀
}
