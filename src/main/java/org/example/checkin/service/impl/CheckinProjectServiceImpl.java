package org.example.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.checkin.common.context.UserContext;
import org.example.checkin.mapper.CheckinProjectMapper;
import org.example.checkin.mapper.CheckinRecordMapper;
import org.example.checkin.mapper.CheckinUserProjectMapper;
import org.example.checkin.mapper.ProjectLikeMapper;
import org.example.checkin.mapper.UserMapper;
import org.example.checkin.model.dto.*;
import org.example.checkin.model.entity.*;
import org.example.checkin.model.vo.CheckinMyVO;
import org.example.checkin.model.vo.CheckinPublicVO;
import org.example.checkin.model.vo.LeaderboardVO;
import org.example.checkin.model.vo.ProjectDetailVO;
import org.example.checkin.model.vo.TodayCheckinProjectVO;
import org.example.checkin.model.vo.UserProjectVO;
import org.example.checkin.service.CheckinProjectService;
import org.example.checkin.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 打卡项目Service实现类
 */
@Slf4j
@Service
public class CheckinProjectServiceImpl extends ServiceImpl<CheckinProjectMapper, CheckinProject> implements CheckinProjectService {

    @Autowired
    CheckinProjectMapper checkinProjectMapper;

    @Autowired
    CheckinRecordMapper checkinRecordMapper;

    @Autowired
    CheckinUserProjectMapper checkinUserProjectMapper;

    @Autowired
    UserMapper userMapper;

    @Autowired
    ProjectLikeMapper projectLikeMapper;

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 分页查询打卡项目
     */
    @Override
    public IPage<CheckinProject> pageProjects(CheckinProjectListDTO dto) {
        // 1. 构建分页对象
        Page<CheckinProject> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<CheckinProject> wrapper = new LambdaQueryWrapper<CheckinProject>()
                .isNull(CheckinProject::getDeletedAt) // 过滤软删除数据
                .orderByDesc(CheckinProject::getCreateTime);

        // 动态拼接条件
        if (dto.getCreatorId() != null) {
            wrapper.eq(CheckinProject::getCreatorId, dto.getCreatorId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(CheckinProject::getStatus, dto.getStatus());
        }
        if (dto.getIsPublic() != null) {
            wrapper.eq(CheckinProject::getIsPublic, dto.getIsPublic());
        }

        // 3. 分页查询
        return baseMapper.selectPage(page, wrapper);
    }

    /**
     * 查询今日打卡项目列表
     */
    @Override
    public List<TodayCheckinProjectVO> listTodayCheckinProjects(CheckinProjectQueryDTO dto) {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        // 调用Mapper自定义方法查询
        return checkinProjectMapper.selectTodayCheckinProjects(dto.getUserId(), todayStart, todayEnd);
    }


    /**
     * 分页查询广场公开打卡项目
     */
    @Override
    public IPage<CheckinPublicVO> pagePublicCheckinProjects(CheckinPublicQueryDTO dto) {
        // 设置当前用户ID，用于查询点赞状态
        Long userId = org.example.checkin.common.context.UserContext.getUser().getId();
        dto.setUserId(userId);
        
        Page<CheckinPublicVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        // 调用Mapper自定义分页方法
        return checkinProjectMapper.selectPublicCheckinProjects(page, dto);
    }

    /**
     * 分页查询我的打卡项目
     */
    @Override
    public IPage<CheckinMyVO> pageMyCheckinProjects(CheckinMyQueryDTO dto) {
        Page<CheckinMyVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        return checkinProjectMapper.selectMyCheckinProjects(page, dto, todayStart, todayEnd);
    }

    /**
     * 获取用户参与的所有挑战列表（用于日历筛选）
     */
    @Override
    public List<UserProjectVO> listUserProjects(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }

        // 1. 查询用户创建的项目
        List<CheckinProject> createdProjects = this.list(
                new LambdaQueryWrapper<CheckinProject>()
                        .eq(CheckinProject::getCreatorId, userId)
                        .isNull(CheckinProject::getDeletedAt)
                        .select(CheckinProject::getId, CheckinProject::getTitle, 
                                CheckinProject::getIconKey, CheckinProject::getColorKey,
                                CheckinProject::getStatus)
        );

        // 提取已创建的项目ID集合，用于后续排除
        java.util.Set<Long> createdProjectIds = createdProjects.stream()
                .map(CheckinProject::getId)
                .collect(java.util.stream.Collectors.toSet());

        // 2. 查询用户参与的项目（他人创建的），排除自己创建的项目
        List<CheckinUserProject> participations = checkinUserProjectMapper.selectList(
                new LambdaQueryWrapper<CheckinUserProject>()
                        .eq(CheckinUserProject::getUserId, userId)
                        .eq(CheckinUserProject::getStatus, 1)
                        .isNull(CheckinUserProject::getDeletedAt)
        );

        // 3. 组装返回结果
        List<UserProjectVO> result = new java.util.ArrayList<>();

        // 添加创建的项目
        for (CheckinProject project : createdProjects) {
            UserProjectVO vo = new UserProjectVO();
            vo.setId(project.getId());
            vo.setName(project.getTitle());
            vo.setIconKey(project.getIconKey());
            vo.setColorKey(project.getColorKey());
            vo.setStatus(project.getStatus());
            vo.setStatusLabel(getStatusLabel(project.getStatus()));
            vo.setIsCreator(true);
            result.add(vo);
        }

        // 添加参与的项目（排除自己创建的）
        if (!participations.isEmpty()) {
            List<Long> joinedProjectIds = participations.stream()
                    .map(CheckinUserProject::getProjectId)
                    .filter(projectId -> !createdProjectIds.contains(projectId))
                    .collect(java.util.stream.Collectors.toList());

            if (!joinedProjectIds.isEmpty()) {
                List<CheckinProject> joinedProjects = this.listByIds(joinedProjectIds);
                for (CheckinProject project : joinedProjects) {
                    UserProjectVO vo = new UserProjectVO();
                    vo.setId(project.getId());
                    vo.setName(project.getTitle());
                    vo.setIconKey(project.getIconKey());
                    vo.setColorKey(project.getColorKey());
                    vo.setStatus(project.getStatus());
                    vo.setStatusLabel(getStatusLabel(project.getStatus()));
                    vo.setIsCreator(false);
                    result.add(vo);
                }
            }
        }

        return result;
    }

    /**
     * 获取状态描述
     */
    private String getStatusLabel(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "已结束";
            case 1: return "进行中";
            case 2: return "暂停";
            default: return "未知";
        }
    }

    /**
     * 加入打卡项目
     */
    @Override
    public boolean joinProject(Long userId, Long projectId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }
        if (projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("项目ID不合法");
        }

        // 检查用户参与的项目数量限制（最多10个）
        checkUserProjectLimit(userId);

        CheckinProject project = this.getById(projectId);
        if (project == null || project.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }
        if (project.getStatus() != 1) {
            throw new RuntimeException("项目未在进行中，无法加入");
        }
        if (project.getIsPublic() != 1) {
            throw new RuntimeException("私有项目无法加入");
        }

        if (project.getCreatorId().equals(userId)) {
            throw new RuntimeException("不能加入自己创建的项目");
        }

        LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinUserProject::getUserId, userId)
                .eq(CheckinUserProject::getProjectId, projectId)
                .isNull(CheckinUserProject::getDeletedAt);
        CheckinUserProject existing = checkinUserProjectMapper.selectOne(wrapper);

        if (existing != null) {
            if (existing.getStatus() == 1) {
                throw new RuntimeException("已加入该项目");
            }
            existing.setStatus(1);
            existing.setJoinTime(LocalDateTime.now());
            existing.setQuitTime(null);
            return checkinUserProjectMapper.updateById(existing) > 0;
        }

        CheckinUserProject participant = new CheckinUserProject();
        participant.setUserId(userId);
        participant.setProjectId(projectId);
        participant.setStatus(1);
        participant.setJoinTime(LocalDateTime.now());
        return checkinUserProjectMapper.insert(participant) > 0;
    }

    /**
     * 检查用户项目数量限制
     * @param userId 用户ID
     */
    private void checkUserProjectLimit(Long userId) {
        // 1. 查询用户创建的项目数量
        long createdCount = this.count(
                new LambdaQueryWrapper<CheckinProject>()
                        .eq(CheckinProject::getCreatorId, userId)
                        .isNull(CheckinProject::getDeletedAt)
        );

        // 2. 查询用户参与的项目数量（排除自己创建的）
        List<CheckinProject> createdProjects = this.list(
                new LambdaQueryWrapper<CheckinProject>()
                        .eq(CheckinProject::getCreatorId, userId)
                        .isNull(CheckinProject::getDeletedAt)
                        .select(CheckinProject::getId)
        );
        
        java.util.Set<Long> createdProjectIds = createdProjects.stream()
                .map(CheckinProject::getId)
                .collect(java.util.stream.Collectors.toSet());

        LambdaQueryWrapper<CheckinUserProject> participationWrapper = new LambdaQueryWrapper<>();
        participationWrapper.eq(CheckinUserProject::getUserId, userId)
                .eq(CheckinUserProject::getStatus, 1)
                .isNull(CheckinUserProject::getDeletedAt);
        
        List<CheckinUserProject> participations = checkinUserProjectMapper.selectList(participationWrapper);
        
        long joinedCount = participations.stream()
                .filter(p -> !createdProjectIds.contains(p.getProjectId()))
                .count();

        // 3. 总数量 = 创建的 + 参与的
        long totalCount = createdCount + joinedCount;

        if (totalCount >= 10) {
            throw new RuntimeException("您参与的项目已达到上限（最多10个），请先退出一些项目后再加入");
        }
    }

    /**
     * 退出打卡项目
     */
    @Override
    public boolean quitProject(Long userId, Long projectId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }
        if (projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("项目ID不合法");
        }

        CheckinProject project = this.getById(projectId);
        if (project == null || project.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }

        if (project.getCreatorId().equals(userId)) {
            throw new RuntimeException("创建者不能退出自己创建的项目，只能删除项目");
        }

        LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinUserProject::getUserId, userId)
                .eq(CheckinUserProject::getProjectId, projectId)
                .eq(CheckinUserProject::getStatus, 1)
                .isNull(CheckinUserProject::getDeletedAt);
        CheckinUserProject participant = checkinUserProjectMapper.selectOne(wrapper);

        if (participant == null) {
            throw new RuntimeException("未加入该项目");
        }

        participant.setStatus(0);
        participant.setQuitTime(LocalDateTime.now());
        return checkinUserProjectMapper.updateById(participant) > 0;
    }

    /**
     * 获取项目排行榜
     */
    @Override
    public List<LeaderboardVO> getProjectLeaderboard(Long projectId, Integer limit) {
        if (projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("项目ID不合法");
        }
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        CheckinProject project = this.getById(projectId);
        if (project == null || project.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }

        List<LeaderboardVO> leaderboard = new java.util.ArrayList<>();

        // 1. 先添加创建者
        User creator = userMapper.selectById(project.getCreatorId());
        if (creator != null && creator.getDeletedAt() == null) {
            Integer creatorDays = checkinRecordMapper.countDistinctCheckDays(project.getCreatorId());
            
            LeaderboardVO creatorVO = new LeaderboardVO();
            creatorVO.setUserId(creator.getId());
            creatorVO.setUsername(creator.getNickname() != null ? creator.getNickname() : creator.getUsername());
            creatorVO.setAvatar(creator.getAvatar());
            creatorVO.setDays(creatorDays != null ? creatorDays : 0);
            leaderboard.add(creatorVO);
        }

        // 2. 再添加参与者（排除创建者）
        LambdaQueryWrapper<CheckinUserProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinUserProject::getProjectId, projectId)
                .eq(CheckinUserProject::getStatus, 1)
                .isNull(CheckinUserProject::getDeletedAt)
                .ne(CheckinUserProject::getUserId, project.getCreatorId()); // 排除创建者
        List<CheckinUserProject> participants = checkinUserProjectMapper.selectList(wrapper);

        if (participants != null && !participants.isEmpty()) {
            for (CheckinUserProject participant : participants) {
                User user = userMapper.selectById(participant.getUserId());
                if (user == null || user.getDeletedAt() != null) {
                    continue;
                }

                Integer userDays = checkinRecordMapper.countDistinctCheckDays(participant.getUserId());

                LeaderboardVO vo = new LeaderboardVO();
                vo.setUserId(user.getId());
                vo.setUsername(user.getNickname() != null ? user.getNickname() : user.getUsername());
                vo.setAvatar(user.getAvatar());
                vo.setDays(userDays != null ? userDays : 0);

                leaderboard.add(vo);
            }
        }

        // 3. 按打卡天数排序
        leaderboard.sort((a, b) -> b.getDays().compareTo(a.getDays()));

        // 4. 设置排名
        for (int i = 0; i < leaderboard.size(); i++) {
            leaderboard.get(i).setRank(i + 1);
        }

        // 5. 限制返回数量
        if (leaderboard.size() > limit) {
            leaderboard = leaderboard.subList(0, limit);
        }

        return leaderboard;
    }

    /**
     * 点赞/取消点赞项目
     */
    @Override
    public Map<String, Object> toggleLike(Long userId, Long projectId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }
        if (projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("项目ID不合法");
        }

        CheckinProject project = this.getById(projectId);
        if (project == null || project.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }

        Map<String, Object> result = new HashMap<>();

        ProjectLike existingLike = projectLikeMapper.selectByUserAndProject(userId, projectId);

        if (existingLike != null) {
            // 取消点赞：删除记录，点赞数-1
            projectLikeMapper.deleteById(existingLike.getId());
            project.setLikeCount(Math.max(0, project.getLikeCount() - 1));
            this.updateById(project);
            result.put("isLiked", false);
        } else {
            // 点赞：新增记录，点赞数+1
            ProjectLike newLike = new ProjectLike();
            newLike.setUserId(userId);
            newLike.setProjectId(projectId);
            projectLikeMapper.insert(newLike);
            project.setLikeCount(project.getLikeCount() + 1);
            this.updateById(project);
            result.put("isLiked", true);
        }

        result.put("likeCount", project.getLikeCount());

        return result;
    }

    /**
     * 查询用户是否已点赞项目
     */
    @Override
    public boolean isLiked(Long userId, Long projectId) {
        if (userId == null || userId <= 0 || projectId == null || projectId <= 0) {
            return false;
        }
        
        ProjectLike like = projectLikeMapper.selectByUserAndProject(userId, projectId);
        return like != null;
    }

    /**
     * 上传项目封面图片
     */
    @Override
    public String uploadCoverImage(MultipartFile file) {
        return fileUploadService.uploadImage(file, "project-cover");
    }

    /**
     * 编辑项目（支持封面更新与清理）
     */
    public void editProject(CheckinProjectEditDTO dto) {
        CheckinProject oldProject = this.getById(dto.getId());
        if (oldProject == null || oldProject.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }

        // 1. 处理封面更新（增加旧文件删除逻辑）
        if (dto.getCoverUrl() != null) {
            String oldCover = oldProject.getCoverUrl();
            String newCover = dto.getCoverUrl();

            // 只有当新旧封面不一致，且旧封面不为空时才执行删除
            if (oldCover != null && !oldCover.equals(newCover)) {
                try {
                    fileUploadService.deleteFile(oldCover);
                    log.info("✅ 已删除旧挑战封面: {}", oldCover);
                } catch (Exception e) {
                    log.error("⚠️ 删除旧挑战封面失败: {}", e.getMessage());
                }
            }
            oldProject.setCoverUrl(newCover);
        }

        // 2. 更新其他字段
        oldProject.setTitle(dto.getTitle());
        oldProject.setDescription(dto.getDescription());
        oldProject.setCategory(dto.getCategory());
        oldProject.setStartDate(dto.getStartDate());
        oldProject.setEndDate(dto.getEndDate());
        
        this.updateById(oldProject);
    }

    /**
     * 根据ID查询项目详情
     */
    @Override
    public ProjectDetailVO getProjectById(Long id) {
        CheckinProject project = this.getById(id);
        if (project == null || project.getDeletedAt() != null) {
            throw new RuntimeException("项目不存在");
        }

        ProjectDetailVO vo = new ProjectDetailVO();
        org.springframework.beans.BeanUtils.copyProperties(project, vo);

        // ✅ 1. 查询当前用户是否已点赞
        Long userId = UserContext.getUser().getId();
        vo.setIsLiked(this.isLiked(userId, id));

        // ✅ 2. 统计今日打卡人数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        LambdaQueryWrapper<CheckinRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckinRecord::getProjectId, id)
               .between(CheckinRecord::getCheckinTime, todayStart, todayEnd)
               .eq(CheckinRecord::getStatus, 1)
               .isNull(CheckinRecord::getDeletedAt);
        
        long todayCount = checkinRecordMapper.selectCount(wrapper);
        vo.setTodayCheckinCount((int) todayCount);

        // ✅ 3. 统计参与人数（创建者 + 参与中的用户）
        // 3.1 查询参与中的用户数（排除创建者）
        LambdaQueryWrapper<CheckinUserProject> participantWrapper = new LambdaQueryWrapper<>();
        participantWrapper.eq(CheckinUserProject::getProjectId, id)
                         .eq(CheckinUserProject::getStatus, 1)
                         .ne(CheckinUserProject::getUserId, project.getCreatorId())
                         .isNull(CheckinUserProject::getDeletedAt);
        
        long participantCount = checkinUserProjectMapper.selectCount(participantWrapper);
        
        // 3.2 总参与人数 = 参与中的用户 + 创建者(1人)
        vo.setParticipants((int) participantCount + 1);

        return vo;
    }
}