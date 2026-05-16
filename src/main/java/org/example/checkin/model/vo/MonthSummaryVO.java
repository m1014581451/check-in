package org.example.checkin.model.vo;

import lombok.Data;

/**
 * 月度统计VO
 */
@Data
public class MonthSummaryVO {

    /**
     * 当前连续打卡天数
     */
    private Integer streak;

    /**
     * 本月已完成天数
     */
    private Integer completedDays;
}
