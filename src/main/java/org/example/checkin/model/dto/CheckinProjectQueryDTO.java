package org.example.checkin.model.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 打卡项目查询DTO（今日/历史）
 */
@Data
public class CheckinProjectQueryDTO implements Serializable {

    /**
     * 当前用户ID（必填）
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 分页参数（仅history接口用）
     */
    private Integer pageNum = 1;

    /**
     * 分页参数（仅history接口用）
     */
    private Integer pageSize = 10;
}