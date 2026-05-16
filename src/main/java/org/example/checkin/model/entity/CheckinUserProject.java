package org.example.checkin.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 项目参与表（记录用户参加的他人打卡项目）
 * 对应数据库表：project_participant
 * 自己创建的项目无需关联，通过creator_id关联；参加他人的项目用此表关联
 */
@Data
@TableName("project_participant")
public class CheckinUserProject {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 打卡项目ID（他人创建的公开项目）
     */
    @NotNull(message = "打卡项目ID不能为空")
    private Long projectId;

    /**
     * 参加项目的用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 参与状态：0-已退出，1-参与中
     */
    private Integer status = 1;

    /**
     * 加入时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime joinTime;

    /**
     * 退出时间
     */
    @TableField("quit_time")
    private LocalDateTime quitTime;

    /**
     * 当前连续打卡天数
     */
    @TableField("current_streak")
    private Integer currentStreak = 0;

    /**
     * 历史最大连续打卡天数
     */
    @TableField("max_streak")
    private Integer maxStreak = 0;


    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 软删除时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime deletedAt;

}