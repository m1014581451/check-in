package org.example.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.checkin.model.entity.CheckinRemind;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CheckinRemindMapper extends BaseMapper<CheckinRemind> {

    List<CheckinRemind> selectByUserId(@Param("userId") Long userId);

    List<CheckinRemind> selectByRemindTime(@Param("remindTime") String remindTime);

    CheckinRemind selectByUserAndProject(@Param("userId") Long userId, @Param("projectId") Long projectId);

    Integer countWeekCheckins(@Param("userId") Long userId, @Param("projectId") Long projectId, @Param("weekStart") LocalDate weekStart, @Param("weekEnd") LocalDate weekEnd);
}
