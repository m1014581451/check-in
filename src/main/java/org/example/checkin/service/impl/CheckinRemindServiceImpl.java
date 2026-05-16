package org.example.checkin.service.impl;

import org.example.checkin.mapper.CheckinProjectMapper;
import org.example.checkin.mapper.CheckinRemindMapper;
import org.example.checkin.model.dto.CheckinRemindDTO;
import org.example.checkin.model.entity.CheckinProject;
import org.example.checkin.model.entity.CheckinRemind;
import org.example.checkin.model.vo.CheckinRemindVO;
import org.example.checkin.service.CheckinRemindService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class CheckinRemindServiceImpl implements CheckinRemindService {

    @Autowired
    private CheckinRemindMapper checkinRemindMapper;

    @Autowired
    private CheckinProjectMapper checkinProjectMapper;

    @Override
    public CheckinRemindVO setRemind(Long userId, CheckinRemindDTO dto) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }
        if (dto.getProjectId() == null || dto.getProjectId() <= 0) {
            throw new IllegalArgumentException("项目ID不合法");
        }

        if (!dto.getRemindTime().matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new IllegalArgumentException("提醒时间格式错误，应为 HH:mm");
        }

        CheckinProject project = checkinProjectMapper.selectById(dto.getProjectId());
        if (project == null || project.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }

        CheckinRemind existing = checkinRemindMapper.selectByUserAndProject(userId, dto.getProjectId());

        CheckinRemind remind;
        if (existing != null) {
            remind = existing;
            remind.setRemindTime(dto.getRemindTime());
            remind.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
            remind.setLastRemindDate(null);
            checkinRemindMapper.updateById(remind);
        } else {
            remind = new CheckinRemind();
            remind.setUserId(userId);
            remind.setProjectId(dto.getProjectId());
            remind.setRemindTime(dto.getRemindTime());
            remind.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
            checkinRemindMapper.insert(remind);
        }

        return convertToVO(remind, project.getTitle());
    }

    @Override
    public void cancelRemind(Long userId, Long projectId) {
        if (userId == null || userId <= 0 || projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("参数不合法");
        }

        CheckinRemind remind = checkinRemindMapper.selectByUserAndProject(userId, projectId);
        if (remind != null) {
            remind.setDeletedAt(java.time.LocalDateTime.now());
            checkinRemindMapper.updateById(remind);
        }
    }

    @Override
    public List<CheckinRemindVO> getUserReminds(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }

        List<CheckinRemind> reminds = checkinRemindMapper.selectByUserId(userId);
        List<CheckinRemindVO> result = new ArrayList<>();

        for (CheckinRemind remind : reminds) {
            CheckinProject project = checkinProjectMapper.selectById(remind.getProjectId());
            String projectName = project != null ? project.getTitle() : "未知项目";
            result.add(convertToVO(remind, projectName));
        }

        return result;
    }

    @Override
    public void toggleRemind(Long userId, Long projectId, Boolean enabled) {
        if (userId == null || userId <= 0 || projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("参数不合法");
        }

        CheckinRemind remind = checkinRemindMapper.selectByUserAndProject(userId, projectId);
        if (remind == null) {
            throw new RuntimeException("提醒不存在");
        }

        remind.setEnabled(enabled);
        checkinRemindMapper.updateById(remind);
    }

    @Override
    public List<CheckinRemindVO> getPendingReminds(String remindTime) {
        List<CheckinRemind> reminds = checkinRemindMapper.selectByRemindTime(remindTime);
        List<CheckinRemindVO> result = new ArrayList<>();

        for (CheckinRemind remind : reminds) {
            CheckinProject project = checkinProjectMapper.selectById(remind.getProjectId());
            if (project == null || project.getDeletedAt() != null) {
                continue;
            }

            if (remind.getLastRemindDate() != null &&
                    remind.getLastRemindDate().isEqual(LocalDate.now())) {
                continue;
            }

            result.add(convertToVO(remind, project.getTitle()));
        }

        return result;
    }

    @Override
    public void updateLastRemindDate(Long remindId) {
        if (remindId == null || remindId <= 0) {
            throw new IllegalArgumentException("提醒ID不合法");
        }

        CheckinRemind remind = checkinRemindMapper.selectById(remindId);
        if (remind != null) {
            remind.setLastRemindDate(LocalDate.now());
            checkinRemindMapper.updateById(remind);
        }
    }

    private CheckinRemindVO convertToVO(CheckinRemind remind, String projectName) {
        CheckinRemindVO vo = new CheckinRemindVO();
        vo.setId(remind.getId());
        vo.setProjectId(remind.getProjectId());
        vo.setProjectName(projectName);
        vo.setRemindTime(remind.getRemindTime());
        vo.setEnabled(remind.getEnabled());
        vo.setLastRemindDate(remind.getLastRemindDate() != null ?
                remind.getLastRemindDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : null);

        CheckinProject project = checkinProjectMapper.selectById(remind.getProjectId());
        if (project != null) {
            LocalDate today = LocalDate.now();
            LocalDate weekStart = today.with(DayOfWeek.MONDAY);
            LocalDate weekEnd = today.with(DayOfWeek.SUNDAY);
            
            Integer weekCount = checkinRemindMapper.countWeekCheckins(
                    remind.getUserId(), 
                    remind.getProjectId(), 
                    weekStart, 
                    weekEnd
            );
            vo.setWeekCheckinCount(weekCount != null ? weekCount : 0);

            if (project.getFrequency() != null && project.getFrequency() == 1) {
                int targetTimes = project.getWeeklyTimes() != null ? project.getWeeklyTimes() : 1;
                vo.setProgressText(weekCount + "/" + targetTimes);
            } else {
                vo.setProgressText(weekCount + "/7");
            }
        } else {
            vo.setWeekCheckinCount(0);
            vo.setProgressText("0/7");
        }

        return vo;
    }
}
