package org.example.checkin.controller;

import jakarta.validation.Valid;
import org.example.checkin.common.context.UserContext;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.UserProfileUpdateDTO;
import org.example.checkin.model.entity.User;
import org.example.checkin.model.vo.UserStatsVO;
import org.example.checkin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取用户统计数据
     * GET /api/users/stats
     */
    @GetMapping("/stats")
    public Result<UserStatsVO> getUserStats() {
        try {
            Long userId = UserContext.getUser().getId();
            UserStatsVO stats = userService.getUserStats(userId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(500, "查询用户统计异常：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo() {
        try {
            Long userId = UserContext.getUser().getId();
            Map<String, Object> info = userService.getUserInfoById(userId);
            return Result.success(info);
        } catch (Exception e) {
            return Result.error(500, "获取用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 更新个人资料（昵称/头像）
     */
    @PostMapping("/update-profile")
    public Result<String> updateProfile(@Valid @RequestBody UserProfileUpdateDTO dto) {
        try {
            Long userId = UserContext.getUser().getId();
            userService.updateUserProfile(userId, dto);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(500, "更新资料失败：" + e.getMessage());
        }
    }

    /**
     * 上传头像到 COS
     */
    @PostMapping("/upload/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error(400, "文件不能为空");
            }
            // ✅ 调用 Service 层封装好的逻辑
            String url = userService.uploadAvatarToCOS(file);
            Map<String, String> res = new HashMap<>();
            res.put("url", url);
            return Result.success(res);
        } catch (Exception e) {
            return Result.error(500, "上传失败：" + e.getMessage());
        }
    }
}