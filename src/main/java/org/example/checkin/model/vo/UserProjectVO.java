package org.example.checkin.model.vo;


import lombok.Data;

/**
 * 用户参与的挑战列表VO（简化版）
 */
@Data
public class UserProjectVO {

    /**
     * 项目ID
     */
    private Long id;

    /**
     * 项目名称
     */
    private String name;

    /**
     * 图标Key
     */
    private String iconKey;

    /**
     * 颜色Key
     */
    private String colorKey;

    /**
     * 项目状态：0-已结束, 1-进行中, 2-暂停
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusLabel;

    /**
     * 是否是自己创建的
     */
    private Boolean isCreator;
}
