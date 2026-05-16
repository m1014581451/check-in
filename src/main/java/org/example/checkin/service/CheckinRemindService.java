package org.example.checkin.service;


import org.example.checkin.model.dto.CheckinRemindDTO;
import org.example.checkin.model.vo.CheckinRemindVO;

import java.util.List;

/**
 * 打卡提醒Service
 */
public interface CheckinRemindService {

    /**
     * 设置或更新提醒
     * @param userId 用户ID
     * @param dto 提醒设置DTO
     * @return 提醒信息
     */
    CheckinRemindVO setRemind(Long userId, CheckinRemindDTO dto);

    /**
     * 取消提醒
     * @param userId 用户ID
     * @param projectId 项目ID
     */
    void cancelRemind(Long userId, Long projectId);

    /**
     * 查询用户的所有提醒
     * @param userId 用户ID
     * @return 提醒列表
     */
    List<CheckinRemindVO> getUserReminds(Long userId);

    /**
     * 启用/禁用提醒
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param enabled 是否启用
     */
    void toggleRemind(Long userId, Long projectId, Boolean enabled);

    /**
     * 获取指定时间的待发送提醒（用于定时任务）
     * @param remindTime 提醒时间（HH:mm）
     * @return 提醒列表
     */
    List<CheckinRemindVO> getPendingReminds(String remindTime);

    /**
     * 更新最后提醒日期
     * @param remindId 提醒ID
     */
    void updateLastRemindDate(Long remindId);
}
