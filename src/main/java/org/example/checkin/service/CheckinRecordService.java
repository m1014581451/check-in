package org.example.checkin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.CheckinDoDTO;
import org.example.checkin.model.dto.MonthDTO;
import org.example.checkin.model.dto.MonthQueryDTO;
import org.example.checkin.model.entity.CheckinRecord;
import org.example.checkin.model.vo.DayCheckinDetailVO;
import org.example.checkin.model.vo.MonthSummaryVO;

import java.util.List;


/**
 * 打卡记录业务层接口
 */
public interface CheckinRecordService extends IService<CheckinRecord> {

    /**
     * 新增打卡记录（含重复打卡校验）
     * @param record 打卡记录
     * @return 新增结果
     */
    boolean addCheckinRecord(CheckinRecord record);

    /**
     * 删除打卡记录（软删除）
     * @param id 记录ID
     * @param userId 用户ID（校验权限）
     * @return 删除结果
     */
    boolean deleteCheckinRecord(Long id, Long userId);

    /**
     * 修改打卡记录（仅本人可修改）
     * @param record 打卡记录
     * @param userId 用户ID（校验权限）
     * @return 修改结果
     */
    boolean updateCheckinRecord(CheckinRecord record, Long userId);

    /**
     * 查询用户今日是否已打卡
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return true-已打卡，false-未打卡
     */
    boolean isTodayChecked(Long userId, Long projectId);

    /**
     * 根据项目ID和用户ID查询打卡记录
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 打卡记录列表
     */
    List<CheckinRecord> listByProjectAndUser(Long projectId, Long userId);

    /**
     * 执行打卡
     * @param dto 打卡参数
     * @return 打卡结果
     */
    Result<CheckinRecord> doCheckin(CheckinDoDTO dto);

    /**
     * 获取月度统计数据
     * @param dto 查询参数（年、月、项目ID可选）
     * @return 月度统计VO（包含streak和completedDays）
     */
    Result<MonthSummaryVO> monthSummary(MonthQueryDTO dto);

    /**
     * 获取月度热力图数据
     * @param dto 查询参数（年、月、项目ID可选）
     * @return Map<日期字符串, 打卡等级(0-4)>
     */
    java.util.Map<String, Integer> getMonthHeatmap(MonthQueryDTO dto);

    /**
     * 获取某日打卡详情
     * @param userId 用户ID
     * @param date 日期（yyyy-MM-dd）
     * @param projectId 项目ID（可选，不传则查询所有项目）
     * @return 打卡详情列表
     */
    java.util.List<DayCheckinDetailVO> getDayCheckinDetail(Long userId, String date, Long projectId);
}