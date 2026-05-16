package org.example.checkin.controller;

import jakarta.validation.Valid;
import org.example.checkin.common.result.Result;
import org.example.checkin.model.dto.CheckinJoinDTO;
import org.example.checkin.model.entity.CheckinUserProject;
import org.example.checkin.service.CheckinUserProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 用户-打卡项目关联控制器
 * 处理参加他人打卡项目相关接口
 */
@RestController
@RequestMapping("/api/checkin")
public class CheckinUserProjectController {

    @Autowired
    private CheckinUserProjectService checkinUserProjectService;

    /**
     * 参加他人公开打卡项目
     * POST /api/checkin/join
     */
    @PostMapping("/join")
    public Result<CheckinUserProject> joinCheckinProject(@Valid @RequestBody CheckinJoinDTO dto) {
        try {
            return checkinUserProjectService.joinCheckinProject(dto);
        } catch (Exception e) {
            return Result.error(500, "参加打卡项目异常：" + e.getMessage());
        }
    }
}