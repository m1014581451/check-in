package org.example.checkin.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 广场公开打卡项目VO
 */
@Data
public class CheckinPublicVO {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目唯一标识
     */
    private String uuid;

    /**
     * 项目标题
     */
    private String title;

    /**
     * 项目分类：1-健康运动，2-学习成长，3-生活习惯，4-工作效率，5-创意兴趣，6-社交关系
     */
    private Integer category;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 封面图URL
     */
    private String coverUrl;

    /**
     * 发起人ID
     */
    private Long creatorId;

    /**
     * 发起人昵称
     */
    private String creatorName;

    /**
     * 参与人数
     */
    private Integer joinCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 累计打卡次数
     */
    private Integer totalCheckins;

    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}