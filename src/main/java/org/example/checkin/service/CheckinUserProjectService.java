package org.example.checkin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.CheckinJoinDTO;
import org.example.checkin.model.entity.CheckinUserProject;

/**
 * 用户-打卡项目关联Service（处理参加他人打卡项目的逻辑）
 */
public interface CheckinUserProjectService extends IService<CheckinUserProject> {

    /**
     * 参加他人公开打卡项目
     * @param dto 参加参数
     * @return 参加结果
     */
    Result<CheckinUserProject> joinCheckinProject(CheckinJoinDTO dto);
}