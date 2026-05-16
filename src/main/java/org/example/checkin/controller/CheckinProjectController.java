package org.example.checkin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import org.example.checkin.common.context.UserContext;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.*;
import org.example.checkin.model.vo.UserProjectVO;
import org.example.checkin.model.entity.CheckinProject;
import org.example.checkin.model.vo.*;
import org.example.checkin.service.CheckinProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 打卡项目控制器（适配全局统一返回类 Result）
 * 提供打卡项目的增删改查接口，所有返回值统一封装为 Result 格式
 */
@RestController
@RequestMapping("/api/checkin/project")
public class CheckinProjectController {

    @Autowired
    private CheckinProjectService checkinProjectService;

    /**
     * 新增打卡项目
     * POST /api/checkin/project
     */
    @PostMapping
    public Result<CheckinProject> addProject(@Valid @RequestBody CheckinProject project) {
        try {
            Long userId = UserContext.getUser().getId();
            
            // 检查用户创建的项目数量限制（最多10个）
            long createdCount = checkinProjectService.count(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CheckinProject>()
                            .eq(CheckinProject::getCreatorId, userId)
                            .isNull(CheckinProject::getDeletedAt)
            );
            
            if (createdCount >= 10) {
                return Result.error(400, "您创建的项目已达到上限（最多10个），请先删除一些项目后再创建");
            }
            
            // 生成唯一UUID
            project.setUuid(UUID.randomUUID().toString());
            project.setCreatorId(userId);
            
            // 设置默认值
            if (project.getIconKey() == null || project.getIconKey().isEmpty()) {
                project.setIconKey("default");
            }
            if (project.getColorKey() == null || project.getColorKey().isEmpty()) {
                project.setColorKey("blue");
            }
            if (project.getCategory() == null) {
                project.setCategory(3); // 默认生活习惯类
            }
            if (project.getFrequency() == null) {
                project.setFrequency(0); // 默认每天
            }
            if (project.getWeeklyTimes() == null || project.getWeeklyTimes() == 0) {
                project.setWeeklyTimes(1); // 默认每周1次
            }
            
            project.setStatus(1); // 进行中
            project.setStartDate(java.time.LocalDate.now());
            project.setEndDate(null); // 永久有效
            project.setTotalCheckins(0);
            project.setLikeCount(0);
            
            boolean success = checkinProjectService.save(project);
            if (success) {
                return Result.success(project);
            }
            return Result.error(400, "新增打卡项目失败");
        } catch (Exception e) {
            return Result.error(500, "新增打卡项目异常：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询单个打卡项目
     * @param id 项目ID
     * @return 统一返回结果（包含项目详情）
     */
    @GetMapping("/{id}")
    public Result<ProjectDetailVO> getProjectById(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return Result.error(400, "项目ID不能为空且必须为正数");
            }
            
            // ✅ 直接调用 Service 获取组装好的 VO
            ProjectDetailVO vo = checkinProjectService.getProjectById(id);
            return Result.success(vo);
            
        } catch (RuntimeException e) {
            return Result.error(404, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "查询打卡项目异常：" + e.getMessage());
        }
    }

    /**
     * 查询今日打卡项目列表
     * GET /api/checkin/project/today
     */
    @GetMapping("/today")
    public Result<List<TodayCheckinProjectVO>> getTodayCheckinProjects() {
        try {
            CheckinProjectQueryDTO checkinProjectQueryDTO = new CheckinProjectQueryDTO();
            checkinProjectQueryDTO.setUserId(UserContext.getUser().getId());
            List<TodayCheckinProjectVO> list = checkinProjectService.listTodayCheckinProjects(checkinProjectQueryDTO);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(500, "查询今日打卡项目异常：" + e.getMessage());
        }
    }

    /**
     * 分页查询广场公开打卡项目
     * GET /api/checkin/project/public?pageNum=1&pageSize=10&category=1(可选)
     */
    @GetMapping("/public")
    public Result<PageVO<CheckinPublicVO>> getPublicCheckinProjects(@ModelAttribute CheckinPublicQueryDTO dto) {
        try {
            if (dto.getPageNum() == null) {
                dto.setPageNum(1);
            }
            if (dto.getPageSize() == null) {
                dto.setPageSize(10);
            }
            
            IPage<CheckinPublicVO> resultPage = checkinProjectService.pagePublicCheckinProjects(dto);
            PageVO<CheckinPublicVO> pageVO = PageVO.of(
                    resultPage.getRecords(),
                    resultPage.getTotal(),
                    dto.getPageNum(),
                    dto.getPageSize()
            );
            return Result.success(pageVO);
        } catch (Exception e) {
            return Result.error(500, "查询广场打卡项目异常：" + e.getMessage());
        }
    }


    /**
     * 分页查询我的打卡项目（自己创建+参加他人）
     * POST /api/checkin/project/my
     */
    @PostMapping("/my")
    public Result<PageVO<CheckinMyVO>> getMyCheckinProjects(@Valid @RequestBody CheckinMyQueryDTO dto) {
        try {
            dto.setUserId(UserContext.getUser().getId());
            IPage<CheckinMyVO> resultPage = checkinProjectService.pageMyCheckinProjects(dto);
            PageVO<CheckinMyVO> pageVO = PageVO.of(
                    resultPage.getRecords(),
                    resultPage.getTotal(),
                    dto.getPageNum(),
                    dto.getPageSize()
            );
            return Result.success(pageVO);
        } catch (Exception e) {
            return Result.error(500, "查询我的打卡项目异常：" + e.getMessage());
        }
    }

    @PostMapping("/edit")
    public Result<CheckinProject> edit(@Valid @RequestBody CheckinProjectEditDTO dto) {
        try {
            checkinProjectService.editProject(dto);
            CheckinProject project = checkinProjectService.getById(dto.getId());
            return Result.success(project);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "编辑项目异常：" + e.getMessage());
        }
    }

    @PostMapping("/delete")
    public Result<String> delete(@Valid @RequestBody ProjectIdDTO dto) {
        CheckinProject project = checkinProjectService.getById(dto.getProjectId());
        if (project == null || project.getDeletedAt() != null) {
            return Result.error(400, "项目不存在或已删除");
        }

        project.setDeletedAt(LocalDateTime.now());
        checkinProjectService.updateById(project);

        return Result.success("删除成功");
    }

    /**
     * 退出打卡项目
     * POST /api/checkin/project/quit
     */
    @PostMapping("/quit")
    public Result<String> quitProject(@Valid @RequestBody CheckinJoinDTO dto) {
        try {
            Long userId = UserContext.getUser().getId();
            boolean success = checkinProjectService.quitProject(userId, dto.getProjectId());
            if (success) {
                return Result.success("退出成功");
            } else {
                return Result.error(400, "退出失败");
            }
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "退出项目异常：" + e.getMessage());
        }
    }

    /**
     * 获取项目排行榜
     * GET /api/checkin/project/{id}/leaderboard?limit=10(可选)
     */
    @GetMapping("/{id}/leaderboard")
    public Result<java.util.List<LeaderboardVO>> getProjectLeaderboard(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            java.util.List<LeaderboardVO> leaderboard = checkinProjectService.getProjectLeaderboard(id, limit);
            return Result.success(leaderboard);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "查询排行榜异常：" + e.getMessage());
        }
    }

    /**
     * 获取用户参与的所有挑战列表（用于日历筛选）
     * GET /api/checkin/project/my-list
     */
    @GetMapping("/my-list")
    public Result<List<UserProjectVO>> getUserProjectList() {
        try {
            Long userId = UserContext.getUser().getId();
            List<UserProjectVO> list = checkinProjectService.listUserProjects(userId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(500, "查询用户挑战列表异常：" + e.getMessage());
        }
    }

    /**
     * 点赞/取消点赞项目
     * POST /api/checkin/project/like
     */
    @PostMapping("/like")
    public Result<Map<String, Object>> toggleLike(@Valid @RequestBody ProjectIdDTO dto) {
        try {
            Long userId = UserContext.getUser().getId();
            Map<String, Object> result = checkinProjectService.toggleLike(userId, dto.getProjectId());
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "点赞操作异常：" + e.getMessage());
        }
    }
}