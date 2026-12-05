select t.type_name,f.id,f.original_name, f.file_size, f.description,f.created_at,f.file_hash,fd.download_num,a.nickname,
       greatest(a.updated_at,fd.updated_at,f.updated_at) as watermark
from f_file f
join f_file_type t on t.id=f.category_id and t.deleted=1 and t.status=1
join f_file_download fd on fd.file_id=f.id and fd.deleted=1
join f_auth a on a.id=f.created_by_id
where f.status=0 and f.deleted=1 and greatest(a.updated_at,fd.updated_at,f.updated_at)>:sql_last_value
order by watermark,f.id
