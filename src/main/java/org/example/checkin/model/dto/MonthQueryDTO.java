package org.example.checkin.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 月度查询DTO
 */
@Data
public class MonthQueryDTO {

    /**
     * 用户ID（由后端从Token中获取，前端无需传递）
     */
    private Long userId;

    /**
     * 年份
     */
    @NotNull(message = "年份不能为空")
    @Min(value = 2020, message = "年份不合法")
    @Max(value = 2030, message = "年份不合法")
    private Integer year;

    /**
     * 月份
     */
    @NotNull(message = "月份不能为空")
    @Min(value = 1, message = "月份范围为1-12")
    @Max(value = 12, message = "月份范围为1-12")
    private Integer month;

    /**
     * 项目ID（可选，不传则查询所有项目）
     */
    private Long projectId;
}
