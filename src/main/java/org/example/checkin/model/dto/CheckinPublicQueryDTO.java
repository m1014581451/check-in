package org.example.checkin.model.dto;

import lombok.Data;
import jakarta.validation.constraints.Min;
import java.io.Serializable;

/**
 * 广场公开打卡项目查询DTO
 */
@Data
public class CheckinPublicQueryDTO implements Serializable {

    /**
     * 用户ID（用于查询点赞状态）
     */
    private Long userId;

    /**
     * 分类：1-健康运动，2-学习成长，3-生活习惯，4-工作效率，5-创意兴趣，6-社交关系（默认全部）
     */
    private Integer category;

    /**
     * 排序方式：1-热度（参与人数），2-最新（创建时间）（默认热度）
     */
    private Integer sortType = 1;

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