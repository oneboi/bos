package com.oneboi.websockettest.controller.sys;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.oneboi.websockettest.context.AuthenticationContext;
import com.oneboi.websockettest.dto.RestResult;
import com.oneboi.websockettest.entity.User;
import com.oneboi.websockettest.jwt.JwtService;
import com.oneboi.websockettest.mapper.sys.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController()
@RequestMapping("/api/sys/")
public class AuthController {

    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserMapper userMapper;

    @RequestMapping("logout")
    public String logout() {
        jwtService.revokeToken(AuthenticationContext.getToken());
        return "退出成功";
    }
    @PostMapping("login")
    public RestResult login(@RequestBody HashMap<String, String> body) {
        String userName = body.get("userName");
        String passWord = body.get("passWord");
        if (userName == null || passWord == null)
            return RestResult.get(500, "用户名或密码不能为空");
//        String encodePwd = MD5Util.md5(password);
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("user_name", userName));
        if (user == null)
            return RestResult.get(500, "用户不存在");
        if (passWord.equals(user.getPassWord())) {
            HashMap<String, Object> data = new HashMap<>();
            data.put("access_token", jwtService.generateToken(user));
            user.setPassWord(null);
            data.put("user", user);
            return RestResult.get(200, "登录成功", data);
        } else
            return RestResult.get(503, "用户名密码错误");
    }
}