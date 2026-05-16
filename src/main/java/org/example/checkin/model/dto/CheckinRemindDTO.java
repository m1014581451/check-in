package org.example.checkin.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提醒设置DTO
 */
@Data
public class CheckinRemindDTO {

    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    /**
     * 提醒时间（格式：HH:mm）
     */
    @NotBlank(message = "提醒时间不能为空")
    private String remindTime;

    /**
     * 是否启用
     */
    private Boolean enabled = true;
}
