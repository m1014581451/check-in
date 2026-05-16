package org.example.checkin.model.vo;

import lombok.Data;

/**
 * 今日打卡项目视图对象 (VO)
 * 专为小程序首页 "今日任务" 列表设计
 * 直接返回前端所需的所有展示字段和逻辑判断字段
 */
@Data
public class TodayCheckinProjectVO {

    // ================= 基础信息 (来自 Project) =================

    /**
     * 项目ID
     */
    private Long id;

    /**
     * 项目唯一标识 (UUID)
     */
    private String uuid;

    /**
     * 项目标题 (如: "晨跑 5km")
     */
    private String title;

    /**
     * 项目描述/副标题 (如: "保持活力")
     */
    private String description;

    /**
     * 【关键】图标 Key (如: 'sport', 'study')
     * 前端用法: app.globalData.ICON_DICT[item.iconKey]
     */
    private String iconKey;

    /**
     * 【关键】颜色 Key (如: 'orange', 'blue')
     * 前端用法: app.globalData.COLOR_DICT[item.colorKey]
     */
    private String colorKey;

    /**
     * 分类 ID (1-6)
     * 对应 app.globalData.categoryDict
     */
    private Integer category;

    /**
     * 规则类型: 1-习惯打卡, 2-数值打卡
     * 对应数据库 rule_type
     */
    private Integer ruleType;

    /**
     * 目标值 (如: 50个单词, 5km)
     */
    private Integer targetValue;

    /**
     * 单位 (如: "次", "km", "分钟")
     */
    private String unit;

    // ================= 今日打卡状态 (来自 Record + 计算) =================

    /**
     * 今日是否已打卡: true/false
     * 前端用法: item.completed ? '已完成' : '打卡'
     */
    private Boolean completed = false;

    /**
     * 今日当前完成数值
     * 逻辑:
     * 1. 如果未打卡: 0 (或者查询昨日累计？通常首页只显示今日进度，这里设为0或当前累计)
     * 2. 如果已打卡: record.checkinValue
     * 注意：如果是"习惯型"(ruleType=1)，通常 current 显示为 1 (若完成) 或 0。
     * 为了前端进度条通用，建议：
     * - 习惯型：未完成=0, 已完成=1 (target通常为1)
     * - 数值型：未完成=0 (或已有部分进度), 已完成=实际值
     *
     * 【优化策略】：此处返回 "今日已完成数值"。
     * 如果是习惯型且已完成，返回 1。
     * 如果是数值型，返回实际打卡值。
     */
    private Integer currentVal = 0;

    /**
     * 进度百分比 (0-100)
     * 后端计算好直接给前端，减少前端计算逻辑
     * 公式: (currentVal / targetValue) * 100, 最大100
     */
    private Integer progress = 0;

    /**
     * 打卡时间字符串 (格式: "HH:mm")
     * 仅当 completed=true 时有值
     */
    private String checkinTimeStr;

    /**
     * 打卡备注
     * 仅当 completed=true 时有值
     */
    private String checkinRemark;

    /**
     * 打卡附件URL
     * 仅当 completed=true 且有图片时有值
     */
    private String checkinMediaUrl;

    // ================= 统计概览 (来自 Project 冗余字段) =================

    /**
     * 当前连续打卡天数 (用于显示 🔥 12天)
     */
    private Integer currentStreak = 0;

    // ================= 辅助构造函数/方法 (可选，通常在 Service 层组装数据) =================

    /**
     * 动态生成前端 style 字符串 (可选，也可以在前端做)
     * 返回示例: "width: 60%; background-color: #FF9800;"
     * 注意：颜色具体值 (#FFF) 最好还是由前端根据 colorKey 查字典，这样换肤方便。
     * 这里只返回 width，颜色交给前端。
     */
    public String getProgressStyle() {
        return "width: " + this.progress + "%;";
    }
}