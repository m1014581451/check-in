package org.example.checkin.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 我的打卡项目查询DTO（用于checkin/my接口）
 */
@Data
public class CheckinMyQueryDTO implements Serializable {

    /**
     * 用户ID（必填）
     */
    private Long userId;

    /**
     * 项目类型：1-自己创建，2-参加他人，3-全部（默认3）
     */
    private Integer type = 3;

    /**
     * 页码（默认1）
     */
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;

    /**
     * 页大小（默认10）
     */
    @Min(value = 1, message = "页大小不能小于1")
    private Integer pageSize = 10;
}