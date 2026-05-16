package org.example.checkin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.checkin.model.dto.*;
import org.example.checkin.model.entity.CheckinProject;
import org.example.checkin.model.vo.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 打卡项目Service接口
 */

public interface CheckinProjectService extends IService<CheckinProject> {

    /**
     * 分页查询打卡项目
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    IPage<CheckinProject> pageProjects(CheckinProjectListDTO dto);



    /**
     * 查询今日打卡项目列表
     * @return 今日打卡项目VO列表
     */
    List<TodayCheckinProjectVO> listTodayCheckinProjects(CheckinProjectQueryDTO dto);



    /**
     * 分页查询广场公开打卡项目
     * @param dto 查询参数（分类/排序/分页）
     * @return 分页后的公开项目VO
     */
    IPage<CheckinPublicVO> pagePublicCheckinProjects(CheckinPublicQueryDTO dto);

    /**
     * 分页查询我的打卡项目（自己创建+参加他人）
     * @param dto 查询参数（用户ID/项目类型/分页）
     * @return 分页后的我的打卡项目VO
     */
    IPage<CheckinMyVO> pageMyCheckinProjects(CheckinMyQueryDTO dto);

    /**
     * 获取用户参与的所有挑战列表（用于日历筛选）
     * @param userId 用户ID
     * @return 挑战列表（包含状态）
     */
    List<UserProjectVO> listUserProjects(Long userId);

    /**
     * 加入打卡项目
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否成功
     */
    boolean joinProject(Long userId, Long projectId);

    /**
     * 退出打卡项目
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否成功
     */
    boolean quitProject(Long userId, Long projectId);

    /**
     * 获取项目排行榜
     * @param projectId 项目ID
     * @param limit 返回数量（默认10）
     * @return 排行榜列表
     */
    java.util.List<LeaderboardVO> getProjectLeaderboard(Long projectId, Integer limit);

    /**
     * 点赞/取消点赞项目
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 点赞状态和点赞数
     */
    Map<String, Object> toggleLike(Long userId, Long projectId);

    /**
     * 查询用户是否已点赞项目
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否已点赞
     */
    boolean isLiked(Long userId, Long projectId);

    /**
     * 上传项目封面图片
     * @param file 图片文件
     * @return 图片访问 URL
     */
    String uploadCoverImage(org.springframework.web.multipart.MultipartFile file);

    ProjectDetailVO getProjectById(Long id);

    void editProject(CheckinProjectEditDTO dto);
}