package org.example.checkin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.checkin.model.dto.UserProfileUpdateDTO;
import org.example.checkin.model.entity.User;
import org.example.checkin.model.vo.UserStatsVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 用户Service接口（RESTful风格）
 */
public interface UserService extends IService<User> {

    /**
     * 根据openid查询用户
     * @param openid 微信小程序openid
     * @return 用户信息（null表示不存在）
     */
    User getUserByOpenid(String openid);

    /**
     * 根据openid新增用户
     * @param user 用户信息（必须包含openid）
     * @return 新增是否成功
     */
    boolean addUserByOpenid(User user);

    /**
     * 根据openid更新用户信息
     * @param user 用户信息（必须包含openid，更新非空字段）
     * @return 更新是否成功
     */
    boolean updateUserByOpenid(User user);

    /**
     * 根据openid删除用户（软删除）
     * @param openid 微信小程序openid
     * @return 删除是否成功
     */
    boolean deleteUserByOpenid(String openid);

    /**
     * 根据openid创建用户
     * @param openid 微信小程序openid
     * @return User
     */
    User createUser(String openid );

    /**
     * 获取用户统计数据
     * @param userId 用户ID
     * @return 用户统计数据
     */
    UserStatsVO getUserStats(Long userId);

    Map<String, Object> getUserInfoById(Long userId);

    void updateUserProfile(Long userId, UserProfileUpdateDTO dto);

    String uploadAvatarToCOS(MultipartFile file);
}