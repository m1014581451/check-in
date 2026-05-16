package org.example.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.checkin.common.result.Result;
import org.example.checkin.mapper.CheckinRecordMapper;
import org.example.checkin.mapper.CheckinUserProjectMapper;
import org.example.checkin.model.dto.CheckinDoDTO;
import org.example.checkin.model.dto.MonthDTO;
import org.example.checkin.model.dto.MonthQueryDTO;
import org.example.checkin.model.entity.CheckinProject;
import org.example.checkin.model.entity.CheckinRecord;
import org.example.checkin.model.entity.CheckinUserProject;
import org.example.checkin.model.vo.DayCheckinDetailVO;
import org.example.checkin.model.vo.MonthSummaryVO;
import org.example.checkin.service.CheckinProjectService;
import org.example.checkin.service.CheckinRecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 打卡记录业务层实现
 */
@Slf4j
@Service
public class CheckinRecordServiceImpl extends ServiceImpl<CheckinRecordMapper, CheckinRecord> implements CheckinRecordService {

    @Autowired
    CheckinProjectService checkinProjectService;

    @Autowired
    CheckinUserProjectMapper checkinUserProjectMapper;

    /**
     * 新增打卡记录（含重复打卡校验）
     */
    @Override
    public boolean addCheckinRecord(CheckinRecord record) {
        Assert.notNull(record.getUserId(), "用户ID不能为空");
        Assert.notNull(record.getProjectId(), "项目ID不能为空");
        Assert.notNull(record.getParticipantId(), "参与记录ID不能为空");

        log.info("新增打卡记录 | userId: {} | projectId: {}", record.getUserId(), record.getProjectId());
        
        if (isTodayChecked(record.getUserId(), record.getProjectId())) {
            log.warn("重复打卡 | userId: {} | projectId: {}", record.getUserId(), record.getProjectId());
            throw new RuntimeException("今日已打卡，不可重复打卡");
        }

        boolean success = save(record);
        log.info("新增打卡记录完成 | userId: {} | projectId: {} | 结果: {}", 
                record.getUserId(), record.getProjectId(), success);
        return success;
    }

    /**
     * 删除打卡记录（软删除）
     */
    @Override
    public boolean deleteCheckinRecord(Long id, Long userId) {
        log.info("删除打卡记录 | recordId: {} | userId: {}", id, userId);
        
        CheckinRecord record = getById(id);
        if (record == null) {
            log.warn("记录不存在 | recordId: {}", id);
            throw new RuntimeException("打卡记录不存在");
        }
        if (!record.getUserId().equals(userId)) {
            log.warn("无权限删除 | recordId: {} | 请求userId: {} | 实际userId: {}", 
                    id, userId, record.getUserId());
            throw new RuntimeException("无权限删除该打卡记录");
        }

        CheckinRecord updateRecord = new CheckinRecord();
        updateRecord.setId(id);
        updateRecord.setDeletedAt(LocalDateTime.now());
        boolean success = updateById(updateRecord);
        log.info("删除打卡记录完成 | recordId: {} | 结果: {}", id, success);
        return success;
    }

    /**
     * 修改打卡记录（仅本人可修改）
     */
    @Override
    public boolean updateCheckinRecord(CheckinRecord record, Long userId) {
        log.info("修改打卡记录 | recordId: {} | userId: {}", record.getId(), userId);
        
        CheckinRecord oldRecord = getById(record.getId());
        if (oldRecord == null) {
            log.warn("记录不存在 | recordId: {}", record.getId());
            throw new RuntimeException("打卡记录不存在");
        }
        if (!oldRecord.getUserId().equals(userId)) {
            log.warn("无权限修改 | recordId: {} | 请求userId: {} | 实际userId: {}", 
                    record.getId(), userId, oldRecord.getUserId());
            throw new RuntimeException("无权限修改该打卡记录");
        }

        CheckinRecord updateRecord = new CheckinRecord();
        updateRecord.setId(record.getId());
        updateRecord.setCheckinValue(record.getCheckinValue());
        updateRecord.setRemark(record.getRemark());
        updateRecord.setMediaUrl(record.getMediaUrl());
        boolean success = updateById(updateRecord);
        log.info("修改打卡记录完成 | recordId: {} | 结果: {}", record.getId(), success);
        return success;
    }

    /**
     * 查询用户今日是否已打卡
     */
    @Override
    public boolean isTodayChecked(Long userId, Long projectId) {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        Integer count = baseMapper.countTodayCheckin(userId, projectId, todayStart, todayEnd);
        boolean checked = count != null && count > 0;
        log.debug("检查今日打卡状态 | userId: {} | projectId: {} | 已打卡: {}", userId, projectId, checked);
        return checked;
    }

    /**
     * 根据项目ID和用户ID查询打卡记录
     */
    @Override
    public List<CheckinRecord> listByProjectAndUser(Long projectId, Long userId) {
        log.debug("查询打卡记录列表 | projectId: {} | userId: {}", projectId, userId);
        LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinRecord::getProjectId, projectId)
                .eq(CheckinRecord::getUserId, userId)
                .eq(CheckinRecord::getStatus, 1)
                .isNull(CheckinRecord::getDeletedAt)
                .orderByDesc(CheckinRecord::getCheckinTime);
        List<CheckinRecord> records = list(wrapper);
        log.debug("查询打卡记录列表完成 | projectId: {} | userId: {} | 数量: {}", 
                projectId, userId, records != null ? records.size() : 0);
        return records;
    }

    /**
     * 执行打卡核心逻辑
     */
    @Override
    public Result<CheckinRecord> doCheckin(CheckinDoDTO dto) {
        try {
            log.info("执行打卡 | userId: {} | projectId: {}", dto.getUserId(), dto.getProjectId());
            
            CheckinProject project = checkinProjectService.getById(dto.getProjectId());
            if (project == null || project.getDeletedAt() != null || project.getStatus() != 1) {
                log.warn("项目不存在或已失效 | projectId: {}", dto.getProjectId());
                return Result.error(400, "打卡项目不存在或已失效");
            }

            if (!isProjectParticipant(dto.getUserId(), dto.getProjectId())) {
                log.warn("用户未参与项目 | userId: {} | projectId: {}", dto.getUserId(), dto.getProjectId());
                return Result.error(403, "您未参与该打卡项目，无法打卡");
            }

            Long participantId = getOrCreateParticipantId(dto.getUserId(), dto.getProjectId());
            if (participantId == null) {
                log.error("获取参与记录失败 | userId: {} | projectId: {}", dto.getUserId(), dto.getProjectId());
                return Result.error(500, "获取参与记录失败");
            }

            LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
            LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
            LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CheckinRecord::getProjectId, dto.getProjectId())
                    .eq(CheckinRecord::getUserId, dto.getUserId())
                    .eq(CheckinRecord::getStatus, 1)
                    .isNull(CheckinRecord::getDeletedAt)
                    .between(CheckinRecord::getCheckinTime, todayStart, todayEnd);
            long count = this.count(wrapper);
            if (count > 0) {
                log.info("今日已打卡 | userId: {} | projectId: {}", dto.getUserId(), dto.getProjectId());
                return Result.error(400, "今日已打卡，无需重复打卡");
            }

            CheckinRecord record = new CheckinRecord();
            BeanUtils.copyProperties(dto, record);
            record.setParticipantId(participantId);
            record.setCheckinTime(LocalDateTime.now());
            record.setCheckinDate(LocalDate.now());
            boolean success = this.save(record);
            
            if (success) {
                // ✅ 打卡成功后，更新项目的统计字段
                updateProjectStreakAndTotal(dto.getUserId(), dto.getProjectId());
                
                log.info("打卡成功 | userId: {} | projectId: {} | recordId: {}", 
                        dto.getUserId(), dto.getProjectId(), record.getId());
                return Result.success(record);
            } else {
                log.error("打卡失败 | userId: {} | projectId: {}", dto.getUserId(), dto.getProjectId());
                return Result.error(400, "打卡失败，请重试");
            }
        } catch (Exception e) {
            log.error("打卡异常 | userId: {} | projectId: {} | 异常: {}", 
                    dto.getUserId(), dto.getProjectId(), e.getMessage(), e);
            return Result.error(500, "打卡异常：" + e.getMessage());
        }
    }

    /**
     * ✅ 新增：更新项目的连续打卡天数和总打卡次数
     */
    private void updateProjectStreakAndTotal(Long userId, Long projectId) {
        // 1. 计算当前用户的连续打卡天数
        Integer currentStreak = calculateCurrentStreak(userId, projectId);
        
        // 2. 查询该项目所有用户的总打卡次数（用于广场热度展示）
        LambdaQueryWrapper<CheckinRecord> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(CheckinRecord::getProjectId, projectId)
                .eq(CheckinRecord::getStatus, 1)
                .isNull(CheckinRecord::getDeletedAt);
        long totalCheckins = this.count(totalWrapper);
        
        // 3. ✅ 更新 project_participant 表 (个人维度)
        LambdaQueryWrapper<CheckinUserProject> ppWrapper = new LambdaQueryWrapper<>();
        ppWrapper.eq(CheckinUserProject::getProjectId, projectId)
                 .eq(CheckinUserProject::getUserId, userId)
                 .eq(CheckinUserProject::getStatus, 1)
                 .last("LIMIT 1");
        CheckinUserProject participant = checkinUserProjectMapper.selectOne(ppWrapper);
        
        if (participant != null) {
            participant.setCurrentStreak(currentStreak);
            if (currentStreak > participant.getMaxStreak()) {
                participant.setMaxStreak(currentStreak);
            }
            checkinUserProjectMapper.updateById(participant);
        }

        // 4. ✅ 更新 checkin_project 表 (项目总热度)
        CheckinProject project = new CheckinProject();
        project.setId(projectId);
        project.setTotalCheckins((int) totalCheckins);
        project.setLastCheckinDate(LocalDate.now());
        checkinProjectService.updateById(project);
        
        log.info("更新统计完成 | userId: {} | projectId: {} | personalStreak: {} | projectTotal: {}", 
                userId, projectId, currentStreak, totalCheckins);
    }

    /**
     * 获取或创建参与记录ID
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return participantId
     */
    private Long getOrCreateParticipantId(Long userId, Long projectId) {
        CheckinProject project = checkinProjectService.getById(projectId);
        if (project == null) {
            return null;
        }
        
        if (project.getCreatorId().equals(userId)) {
            LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CheckinUserProject::getProjectId, projectId)
                    .eq(CheckinUserProject::getUserId, userId)
                    .eq(CheckinUserProject::getStatus, 1)
                    .isNull(CheckinUserProject::getDeletedAt)
                    .last("LIMIT 1");
            CheckinUserProject participant = checkinUserProjectMapper.selectOne(wrapper);
            
            if (participant != null) {
                return participant.getId();
            }
            
            log.info("为创建者创建参与记录 | userId: {} | projectId: {}", userId, projectId);
            CheckinUserProject newParticipant = new CheckinUserProject();
            newParticipant.setProjectId(projectId);
            newParticipant.setUserId(userId);
            newParticipant.setStatus(1);
            newParticipant.setJoinTime(LocalDateTime.now());
            checkinUserProjectMapper.insert(newParticipant);
            return newParticipant.getId();
        }
        
        LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinUserProject::getProjectId, projectId)
                .eq(CheckinUserProject::getUserId, userId)
                .eq(CheckinUserProject::getStatus, 1)
                .isNull(CheckinUserProject::getDeletedAt)
                .last("LIMIT 1");
        CheckinUserProject participant = checkinUserProjectMapper.selectOne(wrapper);
        
        return participant != null ? participant.getId() : null;
    }

    /**
     * 校验用户是否是项目参与者
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return true-是参与者，false-不是参与者
     */
    private boolean isProjectParticipant(Long userId, Long projectId) {
        CheckinProject project = checkinProjectService.getById(projectId);
        if (project == null) {
            return false;
        }
        
        if (project.getCreatorId().equals(userId)) {
            return true;
        }
        
        LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinUserProject::getProjectId, projectId)
                .eq(CheckinUserProject::getUserId, userId)
                .eq(CheckinUserProject::getStatus, 1)
                .isNull(CheckinUserProject::getDeletedAt);
        long count = checkinUserProjectMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public Result<MonthSummaryVO> monthSummary(MonthQueryDTO dto) {
        try {
            if (dto == null || dto.getUserId() == null) {
                return Result.error(400, "用户ID不能为空");
            }
            if (dto.getYear() == null || dto.getMonth() == null) {
                return Result.error(400, "年份和月份不能为空");
            }

            log.info("查询月度统计 | userId: {} | year: {} | month: {} | projectId: {}", 
                    dto.getUserId(), dto.getYear(), dto.getMonth(), dto.getProjectId());
            
            MonthSummaryVO vo = new MonthSummaryVO();

            Integer completedDays = baseMapper.countMonthCompletedDays(
                    dto.getUserId(),
                    dto.getYear(),
                    dto.getMonth(),
                    dto.getProjectId()
            );
            vo.setCompletedDays(completedDays != null ? completedDays : 0);

            Integer streak = calculateCurrentStreak(dto.getUserId(), dto.getProjectId());
            vo.setStreak(streak);

            log.info("月度统计完成 | userId: {} | 完成天数: {} | 连续打卡: {}", 
                    dto.getUserId(), vo.getCompletedDays(), vo.getStreak());
            return Result.success(vo);
        } catch (Exception e) {
            log.error("月度统计查询异常 | userId: {} | 异常: {}", dto.getUserId(), e.getMessage(), e);
            return Result.error(500, "月度统计查询异常：" + e.getMessage());
        }
    }

    /**
     * 计算当前连续打卡天数
     */
    private Integer calculateCurrentStreak(Long userId, Long projectId) {
        List<LocalDate> checkinDates = baseMapper.selectRecentCheckinDates(userId, projectId);
        
        if (checkinDates == null || checkinDates.isEmpty()) {
            return 0;
        }

        LocalDate today = LocalDate.now();
        LocalDate expectedDate = today;
        int streak = 0;

        for (LocalDate checkinDate : checkinDates) {
            if (checkinDate.equals(expectedDate)) {
                streak++;
                expectedDate = expectedDate.minusDays(1);
            } else if (checkinDate.isBefore(expectedDate)) {
                break;
            }
        }

        return streak;
    }

    /**
     * 获取月度热力图数据
     */
    @Override
    public Map<String, Integer> getMonthHeatmap(MonthQueryDTO dto) {
        if (dto == null || dto.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (dto.getYear() == null || dto.getMonth() == null) {
            throw new IllegalArgumentException("年份和月份不能为空");
        }

        log.debug("查询月度热力图 | userId: {} | year: {} | month: {}", 
                dto.getUserId(), dto.getYear(), dto.getMonth());
        
        List<Map<String, Object>> heatmapData = baseMapper.selectMonthHeatmap(
                dto.getUserId(),
                dto.getYear(),
                dto.getMonth(),
                dto.getProjectId()
        );

        Map<String, Integer> result = new HashMap<>();
        
        if (heatmapData != null && !heatmapData.isEmpty()) {
            for (Map<String, Object> item : heatmapData) {
                String date = (String) item.get("date");
                Long count = ((Number) item.get("count")).longValue();
                
                int level = calculateHeatLevel(count.intValue());
                result.put(date, level);
            }
        }

        log.debug("月度热力图完成 | userId: {} | 数据点数: {}", dto.getUserId(), result.size());
        return result;
    }

    /**
     * 根据打卡次数计算热力等级
     * @param count 打卡次数
     * @return 等级 0-4
     */
    private int calculateHeatLevel(int count) {
        if (count <= 0) {
            return 0;
        } else if (count == 1) {
            return 1;
        } else if (count <= 3) {
            return 2;
        } else if (count <= 5) {
            return 3;
        } else {
            return 4;
        }
    }

    /**
     * 获取某日打卡详情
     */
    @Override
    public List<DayCheckinDetailVO> getDayCheckinDetail(Long userId, String date, Long projectId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }
        if (date == null || date.isEmpty()) {
            throw new IllegalArgumentException("日期不能为空");
        }

        log.info("查询日打卡详情 | userId: {} | date: {} | projectId: {}", userId, date, projectId);
        
        LocalDate checkinDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinRecord::getUserId, userId)
                .eq(CheckinRecord::getCheckinDate, checkinDate)
                .eq(CheckinRecord::getStatus, 1)
                .isNull(CheckinRecord::getDeletedAt);
        
        if (projectId != null) {
            wrapper.eq(CheckinRecord::getProjectId, projectId);
        }
        
        wrapper.orderByAsc(CheckinRecord::getCheckinTime);

        List<CheckinRecord> records = this.list(wrapper);

        if (records == null || records.isEmpty()) {
            log.info("该日无打卡记录 | userId: {} | date: {}", userId, date);
            return new java.util.ArrayList<>();
        }

        List<DayCheckinDetailVO> result = new java.util.ArrayList<>();
        for (CheckinRecord record : records) {
            CheckinProject project = checkinProjectService.getById(record.getProjectId());
            if (project == null || project.getDeletedAt() != null) {
                continue;
            }

            boolean isJoined = false;
            
            if (project.getCreatorId().equals(userId)) {
                isJoined = true;
            } else {
                LambdaQueryWrapper<CheckinUserProject> participantWrapper = new LambdaQueryWrapper<>();
                participantWrapper.eq(CheckinUserProject::getUserId, userId)
                        .eq(CheckinUserProject::getProjectId, record.getProjectId())
                        .eq(CheckinUserProject::getStatus, 1)
                        .isNull(CheckinUserProject::getDeletedAt);
                long count = checkinUserProjectMapper.selectCount(participantWrapper);
                isJoined = count > 0;
            }

            DayCheckinDetailVO vo = new DayCheckinDetailVO();
            vo.setId(record.getId());
            vo.setProjectId(project.getId());
            vo.setProjectName(project.getTitle());
            vo.setIconKey(project.getIconKey());
            vo.setColorKey(project.getColorKey());
            vo.setCheckinValue(record.getCheckinValue());
            vo.setCheckinTimeStr(record.getCheckinTime() != null ? 
                    record.getCheckinTime().format(DateTimeFormatter.ofPattern("HH:mm")) : null);
            vo.setRemark(record.getRemark());
            vo.setIsJoined(isJoined);
            
            result.add(vo);
        }

        log.info("日打卡详情查询完成 | userId: {} | date: {} | 记录数: {}", userId, date, result.size());
        return result;
    }
}