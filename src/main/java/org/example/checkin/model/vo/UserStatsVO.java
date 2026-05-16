package org.example.checkin.model.vo;

import lombok.Data;

/**
 * 用户统计数据VO
 */
@Data
public class UserStatsVO {

    /**
     * 累计打卡天数
     */
    private Integer totalDays;

    /**
     * 最长连续打卡天数
     */
    private Integer maxStreak;

    /**
     * 参与的项目数
     */
    private Integer projectCount;
}
