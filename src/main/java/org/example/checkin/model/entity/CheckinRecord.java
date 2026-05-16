package org.example.checkin.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 打卡记录实体类
 * 对应表：checkin_record
 * 关键：包含 checkinDate 字段以兼容低版本 MySQL 唯一索引
 */
@Data
@TableName("checkin_record")
public class CheckinRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 打卡项目ID
     */
    @TableField("project_id")
    private Long projectId;

    /**
     * 打卡用户ID
     */
    @JsonIgnore // 后端校验，前端无需传
    @TableField("user_id")
    private Long userId;

    /**
     * 参与记录ID (支持多人项目)
     */
    @TableField("participant_id")
    private Long participantId;

    /**
     * 精确打卡时间 (yyyy-MM-dd HH:mm:ss)
     */
    @TableField(value = "checkin_time", fill = FieldFill.INSERT)
    private LocalDateTime checkinTime;

    /**
     * 【关键】打卡日期 (yyyy-MM-dd)
     * 用于低版本 MySQL 的唯一索引 (user_id, project_id, checkin_date)
     * 插入数据时需由代码显式赋值
     */
    @TableField("checkin_date")
    private LocalDate checkinDate;

    /**
     * 打卡数值
     * 习惯型: 通常为 1 (或等于 targetValue)
     * 数值型: 实际完成的数量 (如跑了 3km 填 3)
     */
    @TableField("checkin_value")
    private Integer checkinValue = 0;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 附件URL (图片或视频)
     */
    @TableField("media_url")
    private String mediaUrl;

    /**
     * 状态: 0-无效 (撤销/补卡覆盖), 1-有效
     */
    @TableField("status")
    private Integer status = 1;

    /**
     * 软删除时间
     */
    @JsonIgnore
    @TableField("deleted_at")
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    @JsonIgnore
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonIgnore
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ================= 序列化扩展 =================

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM月dd日");

    /**
     * 格式化打卡时间 (如 "08:30")
     */
    @JsonProperty("checkinTimeStr")
    public String getCheckinTimeStr() {
        return checkinTime == null ? null : checkinTime.format(TIME_FORMATTER);
    }

    /**
     * 格式化打卡日期 (如 "03月23日")
     */
    @JsonProperty("checkinDateStr")
    public String getCheckinDateStr() {
        LocalDate date = (checkinDate != null) ? checkinDate :
                (checkinTime != null ? checkinTime.toLocalDate() : null);
        return date == null ? null : date.format(DATE_FORMATTER);
    }

    /**
     * 判断是否有效记录
     */
    @JsonProperty("isValid")
    public boolean isValid() {
        return this.status == 1 && this.deletedAt == null;
    }
}