package org.example.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.CheckinJoinDTO;
import org.example.checkin.model.entity.CheckinProject;
import org.example.checkin.model.entity.CheckinUserProject;
import org.example.checkin.mapper.CheckinUserProjectMapper;
import org.example.checkin.service.CheckinProjectService;
import org.example.checkin.service.CheckinUserProjectService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CheckinUserProjectServiceImpl extends ServiceImpl<CheckinUserProjectMapper, CheckinUserProject> implements CheckinUserProjectService {

    @Autowired
    private CheckinProjectService checkinProjectService;

    /**
     * 参加他人打卡项目核心逻辑
     */
    @Override
    public Result<CheckinUserProject> joinCheckinProject(CheckinJoinDTO dto) {
        try {
            // 1. 校验项目有效性（公开、有效、未删除、进行中）
            CheckinProject project = checkinProjectService.getById(dto.getProjectId());
            if (project == null || project.getDeletedAt() != null) {
                return Result.error(400, "打卡项目不存在或已删除");
            }
            if (project.getStatus() != 1) {
                return Result.error(400, "该项目已结束或暂停，无法参加");
            }
            if (project.getIsPublic() != 1) {
                return Result.error(400, "该项目为私有项目，无法参加");
            }

            // 2. 校验是否已参加该项目（避免重复参加）
            LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CheckinUserProject::getProjectId, dto.getProjectId())
                    .eq(CheckinUserProject::getUserId, dto.getUserId())
                    .eq(CheckinUserProject::getStatus, 1)
                    .isNull(CheckinUserProject::getDeletedAt);
            long count = this.count(wrapper);
            if (count > 0) {
                return Result.error(400, "您已参加该打卡项目，无需重复参加");
            }

            // 3. 校验：不能参加自己创建的项目
            if (project.getCreatorId().equals(dto.getUserId())) {
                return Result.error(400, "无法参加自己创建的打卡项目");
            }

            // 4. 保存关联记录（参加项目）
            CheckinUserProject userProject = new CheckinUserProject();
            BeanUtils.copyProperties(dto, userProject);
            userProject.setJoinTime(LocalDateTime.now());
            boolean success = this.save(userProject);
            if (success) {
                return Result.success(userProject);
            } else {
                return Result.error(400, "参加项目失败，请重试");
            }
        } catch (Exception e) {
            return Result.error(500, "参加项目异常：" + e.getMessage());
        }
    }
}