package org.example.checkin.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 参加打卡项目请求DTO
 */
@Data
public class CheckinJoinDTO implements Serializable {

    /**
     * 公开打卡项目ID（必填）
     */
    @NotNull(message = "打卡项目ID不能为空")
    private Long projectId;


    private Long userId;
}