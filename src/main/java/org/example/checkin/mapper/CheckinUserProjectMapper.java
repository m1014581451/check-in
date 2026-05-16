package org.example.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.checkin.model.entity.CheckinUserProject;

/**
 * 用户-打卡项目关联表Mapper
 */
@Mapper
public interface CheckinUserProjectMapper extends BaseMapper<CheckinUserProject> {
}