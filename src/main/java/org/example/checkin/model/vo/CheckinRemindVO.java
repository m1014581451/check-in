package org.example.checkin.model.vo;

import lombok.Data;

/**
 * 提醒信息VO
 */
@Data
public class CheckinRemindVO {

    private Long id;

    private Long userId;


    private Long projectId;

    private String projectName;

    private String remindTime;

    private Boolean enabled;

    private String lastRemindDate;

    private Integer weekCheckinCount;

    private String progressText;
}
