package fun.cyhgraph.controller.h5;

import fun.cyhgraph.dto.H5AuthDTO;
import fun.cyhgraph.result.Result;
import fun.cyhgraph.service.H5AuthService;
import fun.cyhgraph.vo.H5LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("h5AuthController")
@RequestMapping("/h5/auth")
@Slf4j
public class AuthController {

    @Autowired
    private H5AuthService h5AuthService;

    @PostMapping("/register")
    public Result<H5LoginVO> register(@RequestBody H5AuthDTO authDTO) {
        log.info("h5 register, role={}, phone={}", authDTO == null ? null : authDTO.getRole(), authDTO == null ? null : authDTO.getPhone());
        return Result.success(h5AuthService.register(authDTO));
    }

    @PostMapping("/login")
    public Result<H5LoginVO> login(@RequestBody H5AuthDTO authDTO) {
        log.info("h5 login, role={}, phone={}", authDTO == null ? null : authDTO.getRole(), authDTO == null ? null : authDTO.getPhone());
        return Result.success(h5AuthService.login(authDTO));
    }
}
