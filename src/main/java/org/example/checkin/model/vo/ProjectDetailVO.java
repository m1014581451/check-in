package org.example.checkin.model.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目详情VO
 */
@Data
public class ProjectDetailVO {

    /**
     * 项目ID
     */
    private Long id;

    /**
     * 项目唯一标识
     */
    private String uuid;

    /**
     * 项目标题
     */
    private String title;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 图标Key
     */
    private String iconKey;

    /**
     * 颜色Key
     */
    private String colorKey;

    /**
     * 封面图URL
     */
    private String coverUrl;

    /**
     * 分类：1-健康运动，2-学习成长，3-生活习惯，4-工作效率，5-创意兴趣，6-社交关系
     */
    private Integer category;

    /**
     * 打卡频率：0-每天，1-每周
     */
    private Integer frequency;

    /**
     * 每周次数（frequency=1时有效）
     */
    private Integer weeklyTimes;

    /**
     * 是否公开：0-私有，1-公开
     */
    private Integer isPublic;

    /**
     * 状态：0-结束，1-进行中，2-暂停
     */
    private Integer status;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 当前连续打卡天数
     */
    private Integer currentStreak;

    /**
     * 历史最高连续天数
     */
    private Integer maxStreak;

    /**
     * 累计打卡总次数
     */
    private Integer totalCheckins;

    /**
     * 今日打卡人数
     */
    private Integer todayCheckinCount;

    /**
     * 参与人数（当前参与中的用户数）
     */
    private Integer participants;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;
}
