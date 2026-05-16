package org.example.checkin.model.dto;

import jakarta.validation.constraints.*; // Spring Boot 2.x用javax.validation
import lombok.Data;

/**
 * 通用分页查询DTO（所有列表接口复用）
 */
@Data
public class CommonPageQueryDTO {
    @Min(1)
    private Integer pageNum = 1;

    @Min(1) @Max(100)
    private Integer pageSize = 10;

}