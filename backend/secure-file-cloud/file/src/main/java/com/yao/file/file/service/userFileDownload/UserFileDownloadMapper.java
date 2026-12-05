package com.yao.file.file.service.userFileDownload;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yao.file.file.model.entity.FileUserEntity;
import com.yao.file.file.model.vo.CategorySizeVo;
import com.yao.file.file.model.vo.DaySumVo;
import com.yao.file.file.model.vo.DownloadVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * 继承BaseMapper
 */
public interface UserFileDownloadMapper extends BaseMapper<FileUserEntity> {
    //查询用户下载历史
    @Select("""
             select t.type_name,f.original_name, f.file_size, f.description,f.created_at,a.nickname
             from f_file_user u
             join f_file f on f.id=u.file_id and f.deleted=1 and f.status=0
             join f_file_type t on t.id=f.category_id and t.deleted=1 and t.status=1
             join f_auth a on a.id=f.created_by_id
             where u.user_id=#{userId} and u.deleted=1
             order by u.created_at desc
           """)
    Page<DownloadVo> getDownloadHistory(Page<DownloadVo> page, @Param("userId") Long userId);

    //获取用户近7日下载量 递归遍历时只消费上一轮新产生的数据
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
             left join f_file_user f on DATE(f.created_at)=w.day and f.deleted=1 and f.user_id=#{userId}
             group by w.day
             order by w.day
             """)
    List<DaySumVo> getWeekDownload(@Param("userId") Long userId);

    //获取用户下载文件总大小
    @Select("""
                select sum(ff.file_size)
                from f_file_user f
                join f_file ff on ff.id=f.file_id and ff.deleted=1 and ff.status=0
                where f.deleted=1 and f.user_id=#{userId}
            """)
    Long getUserDownloadSize(@Param("userId") Long userId);

    //获取用户各类别下载文件大小
    @Select("""
                select t.type_name as category, sum(ff.file_size) as totalSize
                from f_file_user f
                join f_file ff on ff.id=f.file_id and ff.deleted=1 and ff.status=0
                join f_file_type t on t.id=ff.category_id and t.deleted=1 and t.status=1
                where f.deleted=1 and f.user_id=#{userId}
                group by t.type_name
            """)
    List<CategorySizeVo> getUserCategorySize(@Param("userId") Long userId);
}
