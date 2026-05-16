package org.example.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.example.checkin.model.dto.CheckinMyQueryDTO;
import org.example.checkin.model.dto.CheckinPublicQueryDTO;
import org.example.checkin.model.entity.CheckinProject;
import org.apache.ibatis.annotations.Mapper;
import org.example.checkin.model.vo.CheckinMyVO;
import org.example.checkin.model.vo.CheckinPublicVO;
import org.example.checkin.model.vo.TodayCheckinProjectVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 打卡项目Mapper
 */
@Mapper
public interface CheckinProjectMapper extends BaseMapper<CheckinProject> {
    /**
     * 查询今日打卡项目
     */
    List<TodayCheckinProjectVO> selectTodayCheckinProjects(
            @Param("userId") Long userId,
            @Param("todayStart") LocalDateTime todayStart,
            @Param("todayEnd") LocalDateTime todayEnd
    );


    /**
     * 分页查询广场公开打卡项目
     */
    IPage<CheckinPublicVO> selectPublicCheckinProjects(
            IPage<CheckinPublicVO> page,
            @Param("dto") CheckinPublicQueryDTO dto
    );

    /**
     * 分页查询我的打卡项目（自己创建+参加他人）
     */
    IPage<CheckinMyVO> selectMyCheckinProjects(
            IPage<CheckinMyVO> page,
            @Param("dto") CheckinMyQueryDTO dto,
            @Param("todayStart") LocalDateTime todayStart,
            @Param("todayEnd") LocalDateTime todayEnd
    );
}