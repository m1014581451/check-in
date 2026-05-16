package org.example.checkin.model.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class MonthDTO {
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 打卡项目ID（必填）
     */
    private Long projectId;

    /**
     * 年
     */
    @NotNull(message = "年不能为空")
    private String year;

    /**
     * 月
     */
    @NotNull(message = "月不能为空")
    private String month;
}
