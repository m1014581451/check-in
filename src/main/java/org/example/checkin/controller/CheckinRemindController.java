package org.example.checkin.controller;

import jakarta.validation.Valid;
import org.example.checkin.common.context.UserContext;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.CheckinRemindDTO;
import org.example.checkin.model.vo.CheckinRemindVO;
import org.example.checkin.service.CheckinRemindService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 打卡提醒控制器
 */
@RestController
@RequestMapping("/api/checkin/remind")
public class CheckinRemindController {

    @Autowired
    private CheckinRemindService checkinRemindService;

    /**
     * 设置或更新提醒
     * POST /api/checkin/remind/set
     */
    @PostMapping("/set")
    public Result<CheckinRemindVO> setRemind(@Valid @RequestBody CheckinRemindDTO dto) {
        try {
            Long userId = UserContext.getUser().getId();
            CheckinRemindVO result = checkinRemindService.setRemind(userId, dto);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "设置提醒异常：" + e.getMessage());
        }
    }

    /**
     * 取消提醒
     * POST /api/checkin/remind/cancel
     */
    @PostMapping("/cancel")
    public Result<String> cancelRemind(@RequestParam Long projectId) {
        try {
            Long userId = UserContext.getUser().getId();
            checkinRemindService.cancelRemind(userId, projectId);
            return Result.success("取消成功");
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "取消提醒异常：" + e.getMessage());
        }
    }

    /**
     * 查询用户的所有提醒
     * GET /api/checkin/remind/list
     */
    @GetMapping("/list")
    public Result<List<CheckinRemindVO>> getUserReminds() {
        try {
            Long userId = UserContext.getUser().getId();
            List<CheckinRemindVO> reminds = checkinRemindService.getUserReminds(userId);
            return Result.success(reminds);
        } catch (Exception e) {
            return Result.error(500, "查询提醒列表异常：" + e.getMessage());
        }
    }
}
