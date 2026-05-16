package org.example.checkin.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 我的打卡项目VO（用于checkin/my接口返回，适配我的页面管理）
 */
@Data
public class CheckinMyVO {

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
     * 项目分类：1-运动，2-学习，3-习惯，4-工作
     */
    private Integer category;

    /**
     * 项目状态：1-进行中，0-已结束，2-暂停
     */
    private Integer status;

    /**
     * 项目来源：1-自己创建，2-参加他人
     */
    private Integer source;

    /**
     * 发起人ID（自己创建则为当前用户ID）
     */
    private Long creatorId;

    /**
     * 发起人昵称（自己创建则为当前用户昵称）
     */
    private String creatorName;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 今日是否已打卡：1-已打卡，0-未打卡
     */
    private Integer isCheckedToday;

    /**
     * 总打卡次数
     */
    private Integer totalCheckinCount;
}