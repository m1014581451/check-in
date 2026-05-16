package org.example.checkin.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.checkin.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户DAO层（Mapper）
 * 继承BaseMapper，拥有MyBatis-Plus内置的CRUD方法
 */
@Mapper // 标记为MyBatis Mapper（或在启动类加@MapperScan）
public interface UserMapper extends BaseMapper<User> {
    // 无需手写基础CRUD方法，BaseMapper已提供
    // 如需自定义复杂SQL，可在此添加（比如按openid查询用户）
    // 示例：MyBatis-Plus的Wrapper已能满足，无需额外写SQL
}