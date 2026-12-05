package com.yao.file.file.service;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yao.file.file.model.entity.FileEntity;
import com.yao.file.file.model.vo.*;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;


/**
 * 继承BaseMapper
 */
public interface FileMapper extends BaseMapper<FileEntity> {
    //查询用户上传历史
    @Select("""
             select t.type_name as category,f.id,f.original_name, f.file_size, f.description,f.created_at,f.file_hash
             from f_file f
             join f_file_type t on t.id=f.category_id
             where f.created_by_id=#{userId} and f.deleted=1 and t.deleted=1 and t.status=1
             order by f.created_at desc
           """)
    Page<UploadVo> getUploadHistory(Page<UploadVo> page, @Param("userId") Long userId);

    //获取用户上传文件总大小
    @Select("""
             select sum(file_size) as totalSize
             from f_file
             where created_by_id=#{userId} and deleted=1 and status=0
             """)
    Long getTotalSize(@Param("userId") Long userId);

    //获取用户各类别上传文件大小
    @Select("""
             select t.type_name as category,sum(f.file_size) as totalSize
             from f_file f
             join f_file_type t on t.id=f.category_id
             where f.created_by_id=#{userId} and f.deleted=1 and t.deleted=1 and t.status=1 and f.status=0
             group by t.type_name
             """)
    List<CategorySizeVo> getUserCategorySize(@Param("userId") Long userId);

    //获取用户近7日上传量
    @Select("""
             with RECURSIVE week AS (
                 select DATE_SUB(CURDATE(), INTERVAL 6 DAY) as day
                 union all
                 select DATE_ADD(day, INTERVAL 1 DAY)
                 from week
                 where day < CURDATE()
             )
             select w.day,count(f.id) as sum
             from week w
             left join f_file f on DATE(f.created_at)=w.day and f.deleted=1 and f.status=0 and f.created_by_id=#{userId}
             group by w.day
             order by w.day
             """)
    List<DaySumVo> getWeekUpload(@Param("userId") Long userId);

    //判断分片是否已上传
    @Select("""
             <script>
                 select c.chunk_index, case when f.chunk_index is null then 0 else 1 end as is_uploaded
                 from (
                     <foreach collection="chunkIndexList" item="chunkIndex" separator="union all">
                        select #{chunkIndex} as chunk_index
                     </foreach>
                 ) c
                 left join f_file_chunk f on f.chunk_index=c.chunk_index and f.file_hash=#{fileHash} and f.deleted=1
             </script>
            """)
    List<ChunkExistVo> isChunkUploaded(@Param("fileHash") String fileHash, @Param("chunkIndexList") List<Integer> chunkIndexList);

    //记录已上传完分片
    @Insert("""
              insert into f_file_chunk(file_hash, chunk_index, object_name) value(#{fileHash}, #{chunkIndex}, #{objectName})
            """)
    boolean recordChunk(@Param("fileHash") String fileHash, @Param("chunkIndex") Integer chunkIndex,@Param("objectName") String objectName);

    //查询分片
    @Select("""
             select chunk_index,object_name
             from f_file_chunk
             where file_hash=#{fileHash} and deleted=1 and uploaded=1
            """)
    List<MergeChunkVo> getMergeChunk(@Param("fileHash") String fileHash);

}
