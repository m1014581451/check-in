package org.example.checkin.model.vo;


import lombok.Data;

/**
 * 某日打卡详情VO
 */
@Data
public class DayCheckinDetailVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 图标Key
     */
    private String iconKey;

    /**
     * 颜色Key
     */
    private String colorKey;

    /**
     * 打卡数值
     */
    private Integer checkinValue;

    /**
     * 单位
     */
    private String unit;

    /**
     * 打卡时间
     */
    private String checkinTimeStr;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否仍在参与该项目：true-参与中，false-已退出
     */
    private Boolean isJoined;
}
