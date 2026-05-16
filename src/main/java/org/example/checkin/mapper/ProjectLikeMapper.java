package org.example.checkin.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.checkin.model.entity.ProjectLike;

/**
 * 项目点赞Mapper
 */
@Mapper
public interface ProjectLikeMapper extends BaseMapper<ProjectLike> {

    /**
     * 统计项目的点赞数
     * @param projectId 项目ID
     * @return 点赞数
     */
    Integer countByProjectId(@Param("projectId") Long projectId);

    /**
     * 查询用户是否点赞了某个项目
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 点赞记录
     */
    ProjectLike selectByUserAndProject(@Param("userId") Long userId, @Param("projectId") Long projectId);
}

