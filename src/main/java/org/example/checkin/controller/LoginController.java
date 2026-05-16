package org.example.checkin.controller;

import org.example.checkin.common.result.Result;
import org.example.checkin.common.util.JwtUtil;
import org.example.checkin.common.util.WechatLoginUtil;
import org.example.checkin.model.vo.LoginVO;
import org.example.checkin.model.dto.LoginDTO;
import org.example.checkin.model.dto.WechatLoginResponse;
import org.example.checkin.model.entity.User;
import org.example.checkin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 微信RESTful接口
 * 路径：/api/wechat
 * 遵循RESTful规范：GET查询、POST新增、PUT更新、DELETE删除
 */
@RestController
public class  LoginController {

    @Autowired
    WechatLoginUtil wechatLoginUtil;

    @Autowired
    UserService userService;

    @Autowired
    JwtUtil jwtUtil;

    @PostMapping("/login/wechat")
    public Result login(@RequestBody LoginDTO dto) {
        // 步骤1：用code调用微信接口换openid
        WechatLoginResponse wechatLoginResponse = wechatLoginUtil.getWechatUserInfo(dto.getCode());
        if (wechatLoginResponse == null || wechatLoginResponse.getOpenid() == null) {
            return Result.error(401,"登录失败，code无效");
        }

        // 步骤2：根据openid查询用户（不存在则创建）
        User user = userService.getUserByOpenid(wechatLoginResponse.getOpenid());
        if (user == null) {
            user = userService.createUser(wechatLoginResponse.getOpenid()); // 静默创建用户
        }

        // 步骤3：生成自定义token（核心登录凭证）
        String token = jwtUtil.generateToken(wechatLoginResponse.getOpenid());

        // 步骤4：返回登录结果（只返回token和必要信息）
        return Result.success(new LoginVO(token, user.getId()));
    }


}


