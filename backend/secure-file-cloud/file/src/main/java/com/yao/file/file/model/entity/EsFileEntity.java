package com.yao.file.file.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import java.util.Date;

@Data
@NoArgsConstructor  // 关键：强制生成无参构造，MyBatis-Plus 映射就不走构造函数了
@AllArgsConstructor // 关键：保留全参构造，保证 @Builder 等功能正常
@Builder
@Document(indexName = "file")
public class EsFileEntity {
    @Id
    private String id;  //映射元数据中_id

    @Field(type = FieldType.Keyword)
    private String typeName;

    @Field(type = FieldType.Long)
    private Long fileSize;

    @Field(type = FieldType.Keyword)
    private String fileHash;

    @Field(type = FieldType.Keyword)
    private String nickname;

    @Field(type = FieldType.Integer)
    private Integer downloadNum;

    @Field(type = FieldType.Date, format = DateFormat.date_time)
    private Date createdAt;

    @Field(type = FieldType.Text, analyzer = "ik_max_word_lower", searchAnalyzer = "ik_smart_lower")
    private String originalName;

    @Field(type = FieldType.Text, analyzer = "ik_max_word_lower", searchAnalyzer = "ik_smart_lower")
    private String description;
}
