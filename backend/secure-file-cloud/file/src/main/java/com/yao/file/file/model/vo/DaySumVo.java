package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

/**
 * 用户近7日上传数量的vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DaySumVo {
    private LocalDate day;
    private Long sum;
}
