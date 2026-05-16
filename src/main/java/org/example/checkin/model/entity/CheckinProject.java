package org.example.checkin.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 打卡项目实体类
 * 对应表：checkin_project
 * 适配：MySQL 5.x + Spring Boot 2.x + 前端字典映射
 */
@Data
@TableName("checkin_project")
public class CheckinProject {

    /**
     * 项目主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目唯一标识（UUID）
     */
    @TableField("uuid")
    private String uuid;

    /**
     * 创建人ID
     */
    @JsonIgnore
    private Long creatorId;

    /**
     * 项目标题
     */
    @NotBlank(message = "项目标题不能为空")
    @Length(max = 100, message = "标题最长100字")
    private String title;

    /**
     * 项目描述
     */
    @Length(max = 255, message = "描述最长255字")
    private String description;

    // ================= 核心改造：适配前端字典 =================

    /**
     * 图标Key (如: 'sport', 'study')
     * 前端通过 app.globalData.ICON_DICT[this.iconKey] 获取具体 Emoji
     */
    @NotBlank(message = "图标类型不能为空")
    @TableField("icon_key")
    private String iconKey;

    /**
     * 颜色Key (如: 'orange', 'blue')
     * 前端通过 app.globalData.COLOR_DICT[this.colorKey] 获取具体颜色
     */
    @NotBlank(message = "颜色类型不能为空")
    @TableField("color_key")
    private String colorKey;

    /**
     * 封面图URL
     */
    @TableField("cover_url")
    private String coverUrl;

    // ================= 规则配置 =================

    /**
     * 分类: 1-健康运动, 2-学习成长, 3-生活习惯, 4-工作效率, 5-创意兴趣, 6-社交关系
     */
    @NotNull(message = "分类不能为空")
    @TableField("category")
    private Integer category;

    /**
     * 打卡频率: 0-每天, 1-每周
     */
    @NotNull(message = "打卡频率不能为空")
    @TableField("frequency")
    private Integer frequency = 0;

    /**
     * 每周次数 (frequency=1时有效)
     */
    @TableField("weekly_times")
    private Integer weeklyTimes = 1;

    // ================= 状态控制 =================

    /**
     * 是否公开: 0-私有, 1-公开
     */
    @NotNull(message = "公开状态不能为空")
    @TableField("is_public")
    private Integer isPublic;

    /**
     * 状态: 0-结束, 1-进行中, 2-暂停
     */
    @TableField("status")
    private Integer status;

    // ================= 时间范围 (改为 LocalDate) =================

    /**
     * 开始日期 (yyyy-MM-dd)
     */
    @TableField("start_date")
    private LocalDate startDate;

    /**
     * 结束日期 (yyyy-MM-dd, NULL表示永久)
     */
    @TableField("end_date")
    private LocalDate endDate;

    // ================= 统计冗余字段 (高性能读取) =================

    /**
     * 累计有效打卡次数 (项目总热度)
     */
    @TableField("total_checkins")
    @JsonProperty("totalCheckins")
    private Integer totalCheckins = 0;

    /**
     * 最后一次打卡日期
     */
    @TableField("last_checkin_date")
    @JsonProperty("lastCheckinDate")
    private LocalDate lastCheckinDate;

    /**
     * 点赞数
     */
    @TableField("like_count")
    @JsonProperty("likeCount")
    private Integer likeCount = 0;

    // ================= 系统字段 =================

    @JsonIgnore
    @TableField("deleted_at")
    private LocalDateTime deletedAt;

    @JsonIgnore
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonIgnore
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ================= 序列化扩展 (适配小程序) =================

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 格式化开始日期供前端显示
     */
    @JsonProperty("startDateStr")
    public String getStartDateStr() {
        return startDate == null ? null : startDate.format(DATE_FORMATTER);
    }

    /**
     * 格式化结束日期供前端显示
     */
    @JsonProperty("endDateStr")
    public String getEndDateStr() {
        return endDate == null ? "永久有效" : endDate.format(DATE_FORMATTER);
    }

    /**
     * 状态标签
     */
    @JsonProperty("statusLabel")
    public String getStatusLabel() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "已结束";
            case 1: return "进行中";
            case 2: return "暂停";
            default: return "未知";
        }
    }
}