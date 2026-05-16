package org.example.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.checkin.model.entity.CheckinRecord;

import java.time.LocalDateTime;

/**
 * 打卡记录Mapper
 */
@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {

    /**
     * 自定义查询：根据用户ID和项目ID查询今日是否已打卡
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param todayStart 今日开始时间
     * @param todayEnd 今日结束时间
     * @return 打卡记录数
     */
    Integer countTodayCheckin(Long userId, Long projectId, LocalDateTime todayStart, LocalDateTime todayEnd);


    Integer countDistinctCheckDays(@Param("userId") Long userId);


    Integer countMyProjects(@Param("userId") Long userId);

    /**
     * 查询月度打卡热力图数据
     * @param userId 用户ID
     * @param year 年份
     * @param month 月份
     * @param projectId 项目ID（可选）
     * @return List<Map<String, Object>> 包含 date 和 level
     */
    java.util.List<java.util.Map<String, Object>> selectMonthHeatmap(
            @Param("userId") Long userId,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("projectId") Long projectId
    );

    /**
     * 查询月度统计数据
     * @param userId 用户ID
     * @param year 年份
     * @param month 月份
     * @param projectId 项目ID（可选）
     * @return 完成的天数
     */
    Integer countMonthCompletedDays(
            @Param("userId") Long userId,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("projectId") Long projectId
    );

    /**
     * 查询用户最近的打卡日期列表（用于计算连续天数）
     * @param userId 用户ID
     * @param projectId 项目ID（可选）
     * @return 打卡日期列表（降序）
     */
    java.util.List<java.time.LocalDate> selectRecentCheckinDates(
            @Param("userId") Long userId,
            @Param("projectId") Long projectId
    );
}