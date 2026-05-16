package org.example.checkin.controller;

import jakarta.validation.Valid;
import org.example.checkin.common.context.UserContext;
import org.example.checkin.common.result.Result;
import org.example.checkin.mapper.CheckinRecordMapper;
import org.example.checkin.model.dto.CheckinDoDTO;
import org.example.checkin.model.dto.MonthQueryDTO;
import org.example.checkin.model.entity.CheckinRecord;
import org.example.checkin.model.vo.MonthSummaryVO;
import org.example.checkin.model.vo.UserStatsVO;
import org.example.checkin.service.CheckinRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 打卡记录控制器
 * 接口前缀：/api/checkin/record
 */
@RestController
@RequestMapping("/api/checkin/record")
public class CheckinRecordController {

    @Autowired
    private CheckinRecordService checkinRecordService;

    @Autowired
    private CheckinRecordMapper checkinRecordMapper;

    /**
     * 执行打卡
     * POST /api/checkin/do
     */
    @PostMapping("/do")
    public Result<CheckinRecord> doCheckin(@Valid @RequestBody CheckinDoDTO dto) {
        try {
            dto.setUserId(UserContext.getUser().getId());
            return checkinRecordService.doCheckin(dto);
        } catch (Exception e) {
            return Result.error(500, "执行打卡异常：" + e.getMessage());
        }
    }

    /**
     * 获取月度热力图数据
     * GET /api/checkin/record/month-heatmap?year=2026&month=4&projectId=1(可选)
     */
    @GetMapping("/month-heatmap")
    public Result<Map<String, Integer>> getMonthHeatmap(MonthQueryDTO dto) {
        try {
            dto.setUserId(UserContext.getUser().getId());
            Map<String, Integer> heatmap = checkinRecordService.getMonthHeatmap(dto);
            return Result.success(heatmap);
        } catch (Exception e) {
            return Result.error(500, "查询月度热力图异常：" + e.getMessage());
        }
    }

    /**
     * 获取某日打卡详情
     * GET /api/checkin/record/day-detail?date=2026-04-11&projectId=1(可选)
     */
    @GetMapping("/day-detail")
    public Result<java.util.List<org.example.checkin.model.vo.DayCheckinDetailVO>> getDayCheckinDetail(
            @RequestParam String date,
            @RequestParam(required = false) Long projectId) {
        try {
            Long userId = UserContext.getUser().getId();
            java.util.List<org.example.checkin.model.vo.DayCheckinDetailVO> detail = 
                    checkinRecordService.getDayCheckinDetail(userId, date, projectId);
            return Result.success(detail);
        } catch (Exception e) {
            return Result.error(500, "查询打卡详情异常：" + e.getMessage());
        }
    }

    /**
     * 月度统计
     * GET /api/checkin/record/month-summary?year=2026&month=4&projectId=1(可选)
     */
    @GetMapping("/month-summary")
    public Result<MonthSummaryVO> monthSummary(MonthQueryDTO dto) {
        try {
            dto.setUserId(UserContext.getUser().getId());
            return checkinRecordService.monthSummary(dto);
        } catch (Exception e) {
            return Result.error(500, "月度统计查询异常：" + e.getMessage());
        }
    }
}