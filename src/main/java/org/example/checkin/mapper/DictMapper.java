package org.example.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.checkin.model.entity.Dict;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DictMapper extends BaseMapper<Dict> {
}