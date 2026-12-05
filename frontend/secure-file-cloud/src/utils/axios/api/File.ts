import {get, post, put, del, patch} from '../Request';
import type PageResult from '@/utils/PageResult';
import fileProgress from '@/utils/FileProgress';
import cancel from '@/utils/Cancel';
import {NumConstant} from '@/utils/NumConstant';

export interface DaySumVo {
    day: string;   // 日期
    sum: string;   // 汇总值
}

export interface CategorySizeVo {
    category: string;   // 分类
    totalSize: string;  // 总大小
}

export interface ApplyUrlDto {
    fileName: string;     // 文件名（不能为空）
    uid: string;          // 文件uid（不能为空）
    hash: string;         // 文件hash（不能为空）
    contentType: string;  // 文件内容类型（不能为空）
    fileSize: number;     // 文件大小（不能为空）
    description: string;  // 文件描述（不能为空）
}

export interface UserFileQuery {
    page: number;   // 查询页码（最小1，默认1）
    size: number;   // 每页大小（1~10，默认6）
}

export interface UploadVo {
    id: string;           // 主键
    category: string;     // 类别
    originalName: string; // 原始文件名(含后缀)
    fileSize: string;     // 文件大小(字节)
    createdAt: string;    // 上传时间
    description: string;  // 文件描述
    fileHash: string;         // 文件hash
}

export interface FinishDto {
    id: string;       // 文件ID（不能为空）
    fileSize: number; // 文件大小（不能为空）
}

export interface UploadDirectDto {
    file:File;
    fileHash: string;
    preSignUrl: string; // 预签名URL
}

export interface UploadChunkDto {
    fileChunk:Blob;
    preSignUrl: string; // 预签名URL
}

export interface UrlVo {
    url: string; // 预签名URL
    id: string; // 文件ID
}

export interface ChunkVo {
  chunkIndex: number; // 分片索引
  url: string;        // 预签名URL
}

// 获取分片预签名URL 请求参数
export interface ChunkUrlDto {
  fileHash: string;      // 文件hash
  startIndex: number;    // 分片起始位置
  batchChunkNum: number; // 分片数量
}

// 获取单片上传URL 请求参数
export interface ChunkUploadDto {
  fileHash: string;  // 文件哈希
  chunkIndex: number; // 分片索引
}

// 合并分片 请求参数
export interface MergeChunkDto {
  fileHash: string;  // 文件hash
  chunkNum: number;  // 分片数量
  fileName: string;  // 文件名
  uid: string;       // 文件唯一标识
  fileSize: number;  // 文件大小
  id: string;        // 文件id
}

// 上传记录 请求参数
export interface UploadRecordDto {
  fileName: string;    // 文件名
  uid: string;         // 文件uid
  hash: string;        // 文件hash
  contentType: string; // 文件内容类型
  fileSize: number;    // 文件大小
  description: string; // 文件描述
}

// 文件 ES 查询参数
export interface FileEsQuery {
  input: string;      // 查询输入
  type: string;       // 查询类型
  sort: number;       // 排序字段（必填）
  page: number;       // 查询页码，默认 1，最小 1
  size: number;       // 每页大小，默认 6，范围 1~10
}

// 文件 ES 列表视图对象
export interface EsFileVo {
  id: string;          // 映射元数据中 _id
  typeName: string;    // 文件类型名称
  fileSize: string;    // 文件大小
  fileHash: string;    // 文件哈希
  nickname: string;    // 上传者昵称
  downloadNum: number; // 下载次数
  createdAt: string;   // 创建时间
  originalName: string;// 原始文件名
  description: string; // 文件描述
}

// 下载记录视图对象
export interface DownloadVo {
  typeName: string;    // 文件类型名称
  fileSize: string;    // 文件大小
  nickname: string;    // 上传者昵称
  createdAt: string;   // 下载时间
  originalName: string;// 原始文件名
  description: string; // 文件描述
}

export interface CategoryVo {
    typeName: string;   // 文件类型名称
}

//获取用户文件上传数
export function getFileCount() {
    return get<string>('/file/countUp', {},{
        isFilter: false
    })
}

//获取用户近7日上传量
export function getWeekUpload() {
    return get<DaySumVo[]>('/file/weekCount', {},{
        isFilter: false
    })
}

//获取用户各类别上传文件大小
export function getUserCategorySize() {
    return get<CategorySizeVo[]>('/file/categorySize',{},{
        isFilter: false
    })
}

//获取用户文件上传大小
export function getFileSize() {
    return get<string>('/file/size',{},{
        isFilter: false
    })
}

//文件经后端中转上传
export function upload(formData: FormData) {
    return post<void>('/file/upload', formData,{
        isFilter: false,
        onUploadProgress: (progressEvent: ProgressEvent) => {
            if(progressEvent.lengthComputable && progressEvent.total) {
                const percent = Math.round((progressEvent.loaded / progressEvent.total) * 100);    //4舍5入成整数
                
                const progress=[percent,-1];

                fileProgress.recordProgress(formData.get(NumConstant.HASH_NAME) as string,progress);
            } else{
                const size= progressEvent.loaded;

                const progress=[-1,size];

                fileProgress.recordProgress(formData.get(NumConstant.HASH_NAME) as string,progress);
            }
        }
    })
}

//返回预签名URL(直传不分片时)
export function getPreSignUrl(param:ApplyUrlDto) {
    return get<UrlVo>('/file/preSignUrl',param,{
        isFilter: false
    })
}

//返回预签名URL(前端查看文件时)
export function getPresignedUrl(param:{fileId: string}) {
    return get<string>('/file/preSignUrlView',param,{
        isFilter: false
    })
}

//前端直传
export function uploadDirectly(data: UploadDirectDto) {
    const controller = new AbortController();

    cancel.addCancelRequest(data.fileHash,controller);

    return put<void>(data.preSignUrl, data.file,{
        isDirect: true,
        signal: controller.signal,
        headers: {
            'Content-Type': data.file.type || 'application/octet-stream',
        },
        onUploadProgress: (progressEvent: ProgressEvent) => {
            if(progressEvent.lengthComputable && progressEvent.total) {
                const percent = Math.round((progressEvent.loaded / progressEvent.total) * 100);    //4舍5入成整数
                
                const progress=[percent,-1];

                fileProgress.recordProgress(data.fileHash,progress);
            } else{
                const size= progressEvent.loaded;

                const progress=[-1,size];

                fileProgress.recordProgress(data.fileHash,progress);
            }
        }
    })
}

//返回用户上传历史
export function getUploadHistory(param:UserFileQuery) {
    return get<PageResult<UploadVo>>('/file/history',param,{
        isFilter: false
    })
}

//修改文件状态为上传完
export function updateFileStatus(data:FinishDto) {
    return patch<void>('/file/finish',data,{
        isFilter: false
    })
}

//查询文件状态
export function getFileStatus(param:{fileId: string}) {
    return get<number>('/file/status',param,{
        isFilter: false
    })
}

//批量查询文件状态
export function getFileStatusBatch(param:{fileIds: string[]}) {
    return get<Map<String, number>>('/file/statusBatch',param,{
        isFilter: false
    })
}

//获取用户正在上传文件数量
export function getUploadingCount() {
    return get<string>('/file/uploading',{},{
        isFilter: false
    })
}

//查询文件下载量
export function getFileDownloadCount(param:{fileId: string}) {
    return get<number>('/file/downloadNum',param,{
        isFilter: false
    })
}

//删除上传中的文件
export function deleteUploadingFile(param:{fileId: string}) {
    return patch<void>("/file/deleteUploading", param, {
      isFilter: false,
    });
}

//返回预签名url(分片上传时)
export function getPresignedUrls(param:ChunkUrlDto) {
    return get<ChunkVo[]>('/file/preSignUrlChunk',param,{
        isFilter: false
    })
}

//记录已上传完分片
export function finishChunk(param:ChunkUploadDto) {
    return post<void>('/file/finishChunk',param,{
        isFilter: false
    })
}

//合并分片
export function mergeChunk(param:MergeChunkDto) {
    return post<void>('/file/mergeChunk',param,{
        isFilter: false
    })
}

//记录文件上传
export function recordUpload(param:UploadRecordDto) {
    return post<string>('/file/recordFileUpload',param,{
        isFilter: false
    })
}

//分片上传
export function uploadChunk(data: UploadChunkDto,controller: AbortController) {
    return put<void>(data.preSignUrl, data.fileChunk,{
        isDirect: true,
        signal: controller.signal,
        headers: {
            'Content-Type': data.fileChunk.type || 'application/octet-stream',
        }
    })
}

//下载文件总数
export function getFileDownloadTotal() {
    return get<string>('/file/downloadNumTotal',{},{
        isFilter: false
    })
}

//文件搜索
export function searchFile(param:FileEsQuery) {
    return get<PageResult<EsFileVo>>('/file/search',param,{
        isFilter: false
    })
}

//查询用户文件下载记录
export function getUserFileDownloadRecord(param:UserFileQuery) {
    return get<PageResult<DownloadVo>>('/file/downloadRecord',param,{
        isFilter: false
    })
}

//获取用户近7日下载量
export function getUserFileDownloadCount() {
    return get<DaySumVo[]>('/file/downloadNumWeek',{},{
        isFilter: false
    })
}

//查询所有文件分类
export function getAllFileCategory() {
    return get<CategoryVo[]>('/file/category',{},{
        isFilter: false
    })
}

//获取用户各类别下载文件大小
export function getCategoryDownloadSize() {
    return get<CategorySizeVo[]>('/file/categoryDownloadSize',{},{
        isFilter: false
    })
}

//获取用户下载文件总大小
export function getUserDownloadSize() {
    return get<string>('/file/downloadSize',{},{
        isFilter: false
    })
}

//返回预签名URL(前端下载文件时)
export function getPresignedUrlDownload(param:{fileId: string}) {
    return get<string>('/file/preSignUrlDownload',param,{
        isFilter: false
    })
}