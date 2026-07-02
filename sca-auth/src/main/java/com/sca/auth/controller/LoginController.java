package com.sca.auth.controller;

import com.sca.auth.dto.LoginDTO;
import com.sca.auth.dto.LoginVO;
import com.sca.auth.service.AuthService;
import com.sca.common.core.result.R;
import com.sca.common.core.utils.Constants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 认证服务 Controller
 * 提供登录、退出接口
 */
@RestController
@RequestMapping("/auth")
@Api(tags = "认证服务")
@RequiredArgsConstructor
public class LoginController {

    private final AuthService authService;

    /**
     * 登录
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public R<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public R<Void> logout(HttpServletRequest request) {
        String token = request.getHeader(Constants.TOKEN_HEADER);
        authService.logout(token);
        return R.ok();
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    @ApiOperation("健康检查")
    public R<String> health() {
        return R.ok("auth service is running");
    }
}
