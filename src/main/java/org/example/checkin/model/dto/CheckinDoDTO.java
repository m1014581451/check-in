package org.example.checkin.model.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 执行打卡请求DTO
 */
@Data
public class CheckinDoDTO implements Serializable {

    /**
     * 打卡项目ID（必填）
     */
    @NotNull(message = "打卡项目ID不能为空")
    private Long projectId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 参与记录ID（可选，后端自动获取）
     */
    private Long participantId;

    /**
     * 打卡数值（可选，计数类打卡用）
     */
    private Integer checkinValue;

    /**
     * 打卡备注（可选）
     */
    private String remark;
}