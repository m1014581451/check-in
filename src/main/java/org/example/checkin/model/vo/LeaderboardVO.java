package org.example.checkin.model.vo;

import lombok.Data;

/**
 * 排行榜VO
 */
@Data
public class LeaderboardVO {

    /**
     * 排名
     */
    private Integer rank;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名/昵称
     */
    private String username;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 打卡天数
     */
    private Integer days;
}
