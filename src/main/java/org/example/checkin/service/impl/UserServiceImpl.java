package org.example.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.checkin.annotation.NoTransactional;
import org.example.checkin.common.util.UUIDGenerator;
import org.example.checkin.mapper.CheckinRecordMapper;
import org.example.checkin.mapper.UserMapper;
import org.example.checkin.model.dto.UserProfileUpdateDTO;
import org.example.checkin.model.entity.User;
import org.example.checkin.model.vo.UserStatsVO;
import org.example.checkin.service.FileUploadService;
import org.example.checkin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户Service实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    UUIDGenerator uuidGenerator;

    @Autowired
    CheckinRecordMapper checkinRecordMapper;

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 根据openid查询用户
     */
    @Override
    @NoTransactional
    public User getUserByOpenid(String openid) {
        // LambdaQueryWrapper：避免硬编码字段名，兼容下划线转驼峰
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid)
                .isNull(User::getDeletedAt); // 过滤软删除数据
        return baseMapper.selectOne(wrapper);
    }

    /**
     * 根据openid新增用户（确保openid唯一）
     */
    @Override
    public boolean addUserByOpenid(User user) {
        // 先校验openid是否已存在
        if (getUserByOpenid(user.getOpenid()) != null) {
            throw new RuntimeException("该openid已绑定用户，无需重复新增");
        }
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(User.StatusEnum.NORMAL.getCode());
        }
        return save(user); // 调用IService的save方法
    }

    /**
     * 根据openid更新用户（只更新非空字段）
     */
    @Override
    public boolean updateUserByOpenid(User user) {
        if (user.getOpenid() == null || user.getOpenid().isEmpty()) {
            throw new RuntimeException("openid不能为空");
        }
        // 构建更新条件：按openid更新，且未被软删除
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, user.getOpenid())
                .isNull(User::getDeletedAt);
        return update(user, wrapper); // 调用IService的update方法
    }

    /**
     * 根据openid软删除用户
     */
    @Override
    public boolean deleteUserByOpenid(String openid) {
        User user = getUserByOpenid(openid);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return removeById(user.getId()); // MyBatis-Plus逻辑删除自动处理
    }

    /**
     * 根据openid创建用户（生成UUID和默认用户名，设置无法用密码登录）
     */
    @Override
    public User createUser(String openid) {
        User user = new User();
        user.setOpenid(openid);
        user.setUuid(uuidGenerator.generateV4UUID());
        user.setStatus(User.StatusEnum.NORMAL.getCode());
        user.setUsername("wx_user_" + user.getUuid().substring(0, 8));
        user.setPassword("$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        addUserByOpenid(user);
        return user;
    }

    /**
     * 获取用户统计数据
     */
    @Override
    public UserStatsVO getUserStats(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }

        UserStatsVO vo = new UserStatsVO();

        // 1. 累计打卡天数（去重）
        Integer totalDays = checkinRecordMapper.countDistinctCheckDays(userId);
        vo.setTotalDays(totalDays != null ? totalDays : 0);

        // 2. 参与项目数（自己创建 + 参加别人）
        Integer projectCount = checkinRecordMapper.countMyProjects(userId);
        vo.setProjectCount(projectCount != null ? projectCount : 0);

        // 3. 最长连续打卡天数（需要查询所有项目的打卡记录来计算）
        Integer maxStreak = calculateMaxStreak(userId);
        vo.setMaxStreak(maxStreak);

        return vo;
    }

    /**
     * 计算用户最长连续打卡天数
     */
    private Integer calculateMaxStreak(Long userId) {
        List<java.time.LocalDate> allCheckinDates = checkinRecordMapper.selectRecentCheckinDates(userId, null);
        
        if (allCheckinDates == null || allCheckinDates.isEmpty()) {
            return 0;
        }

        int maxStreak = 0;
        int currentStreak = 1;

        for (int i = 1; i < allCheckinDates.size(); i++) {
            java.time.LocalDate prevDate = allCheckinDates.get(i - 1);
            java.time.LocalDate currDate = allCheckinDates.get(i);

            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(currDate, prevDate);

            if (daysBetween == 1) {
                currentStreak++;
            } else {
                maxStreak = Math.max(maxStreak, currentStreak);
                currentStreak = 1;
            }
        }

        maxStreak = Math.max(maxStreak, currentStreak);
        return maxStreak;
    }

    @Override
    public Map<String, Object> getUserInfoById(Long userId) {
        User user = this.getById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        
        Map<String, Object> map = new HashMap<>();
        map.put("nickName", user.getNickname());
        map.put("avatar", user.getAvatar()); // ✅ 统一使用 avatar
        map.put("signature", "自律给我自由");
        return map;
    }

    @Override
    public void updateUserProfile(Long userId, UserProfileUpdateDTO dto) {
        User oldUser = this.getById(userId);
        if (oldUser == null) {
            throw new RuntimeException("用户不存在");
        }

        User user = new User();
        user.setId(userId);
        
        // 1. 处理昵称更新
        if (dto.getNickName() != null) {
            user.setNickname(dto.getNickName());
        }

        // 2. 处理头像更新（增加旧文件删除逻辑）
        if (dto.getAvatar() != null) {
            String oldAvatar = oldUser.getAvatar();
            String newAvatar = dto.getAvatar();

            // 只有当新旧头像不一致，且旧头像不为空时才执行删除
            if (oldAvatar != null && !oldAvatar.equals(newAvatar)) {
                try {
                    fileUploadService.deleteFile(oldAvatar);
                    System.out.println("✅ 已删除旧头像: " + oldAvatar);
                } catch (Exception e) {
                    // 删除失败不影响主流程，仅记录日志
                    System.err.println("⚠️ 删除旧头像失败: " + e.getMessage());
                }
            }
            user.setAvatar(newAvatar);
        }

        this.updateById(user);
    }

    @Override
    public String uploadAvatarToCOS(MultipartFile file)  {
        // ✅ 直接复用已有的文件上传服务，指定文件夹为 avatars
        return fileUploadService.uploadImage(file, "avatars");
    }
}