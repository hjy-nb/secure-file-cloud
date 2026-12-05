import defaultErrorHandler from '@/utils/DefaultErrorHandler';
import type { ChunkUrlDto,ChunkUploadDto,MergeChunkDto,UploadRecordDto,ChunkVo,UploadChunkDto } from '@/utils/axios/api/File';
import {recordUpload,mergeChunk,finishChunk,getPresignedUrls,uploadChunk,getUserCategorySize } from '@/utils/axios/api/File';
import type { UploadFile } from 'element-plus/lib';
import { getFileHash } from '@/utils/FileHash';
import cancel from '@/utils/Cancel';
import pinia from '@/stores/pinia';
import router from '@/router/index';
import fileProgress from '@/utils/FileProgress';

interface ShardingUploadOptions {
    index: number; // 分片索引
    size: number; // 分片大小
    chunk: Blob; // 分片数据
}
export class ShardingUpload {
    private sliceNum: number;
    private chunkSize: number; // 默认分片大小为5MB
    private uploadChunkNum: number; // 已上传分片数量

    constructor(chunkSize?: number) {
        this.sliceNum = 0;
        this.chunkSize = chunkSize ?? 5 * 1024 * 1024; // 5MB
        this.uploadChunkNum = 0;
    }

    // 分片
    slice(file: File, finishNum: number,chunkNum: number) {
        let start = this.chunkSize * finishNum; // 分片起始位置
        let index = 0;
        const chunkList: ShardingUploadOptions[]=[];

        while (start < file.size && index < chunkNum) {
            const end = Math.min(start + this.chunkSize, file.size);
            const chunk = file.slice(start, end); // slice方法用于切分文件
            const chunkSize=end - start;

            chunkList.push({
                index: index+finishNum,
                size: chunkSize,
                chunk: chunk,
            })

            start = end;
            index++;
        }

        return chunkList;
    }

    //分片上传
    async upload(file:UploadFile,description:string) {
        if(!file || !file.raw ||file.size===0) {
            defaultErrorHandler('文件异常');

            return;
        }

        try{
            const fileSize=file.size as number; // 文件大小

            this.sliceNum=Math.ceil(fileSize / this.chunkSize); // 分片数量

            const batch=4; // 每次上传的分片数量
            let num=0; // 当前处理的分片数量

            const filehash=await getFileHash(file.raw);

            const uploadRecordDto: UploadRecordDto = {
                fileName: file.name,
                uid: file.uid.toString(),
                hash: filehash,
                contentType: file.raw.type,
                fileSize: file.size as number,
                description: description,
            }

            const fileId=(await recordUpload(uploadRecordDto)).data; // 记录上传文件信息

            if (router.currentRoute.value.path === '/home/upload') {
                const piniaStore = pinia();

                await piniaStore.uploadinit(); //刷新上传页面
            }

            const ChunkUrlDto: ChunkUrlDto = {
                fileHash: filehash,
                startIndex: -1,
                batchChunkNum: -1,
            }

            const controller = new AbortController();

            cancel.addCancelRequest(filehash, controller);

            while(num < this.sliceNum) {
                const startIndex=num;
                const batchChunkNum=Math.min(batch, this.sliceNum - num); // 本次上传的分片数量

                ChunkUrlDto.startIndex=startIndex;
                ChunkUrlDto.batchChunkNum=batchChunkNum;

                const chunkList=this.slice(file.raw as File,num,batchChunkNum); // 分片

                const chunkUrls:ChunkVo[] = (await getPresignedUrls(ChunkUrlDto)).data; // 获取分片上传的URL

                const uploadPromises = chunkUrls.map(async (item)=>{
                    if(!item) throw new Error('分片上传失败');

                    if(item.url==='' && item.chunkIndex===-1) {
                        this.uploadSuccess(filehash); // 上传成功，更新进度

                        return; // 分片已上传，无需再次上传
                    }

                    const chunkIndex=item.chunkIndex; // 分片索引

                    const blob=chunkList.find((item)=>item.index===chunkIndex)?.chunk;

                    if(!blob) throw new Error('分片缺失');

                    const UploadChunkDto: UploadChunkDto = {
                        fileChunk:blob,
                        preSignUrl:item.url,
                    }

                    await uploadChunk(UploadChunkDto,controller); // 上传分片

                    const ChunkUploadDto: ChunkUploadDto = {
                        fileHash:filehash,
                        chunkIndex:chunkIndex,
                    }

                    this.uploadSuccess(filehash); // 上传成功，更新进度
                    await finishChunk(ChunkUploadDto); // 记录已上传分片
                })

                await Promise.all(uploadPromises); // 等待所有分片上传完成

                num += batch;
            }

            const mergeChunkDto: MergeChunkDto = {
                fileHash: filehash,
                chunkNum: this.sliceNum,
                fileName: file.name,
                uid: file.uid.toString(),
                fileSize: file.size as number,
                id: fileId,
            };

            await mergeChunk(mergeChunkDto); // 合并分片

            if (router.currentRoute.value.path === '/home/upload') {
                const piniaStore = pinia();
                
                await piniaStore.uploadinit(); //刷新上传页面
            }
        } catch (e) {
            throw e; // 继续抛出异常，让调用者处理
        }
    }

    uploadSuccess(fileHash:string) {
        this.uploadChunkNum++; // 已上传分片数量加1

        const percent=Math.round((this.uploadChunkNum / this.sliceNum) * 100); // 计算上传进度百分比

        const progress=[percent,-1];

        fileProgress.recordProgress(fileHash,progress);
    }
}