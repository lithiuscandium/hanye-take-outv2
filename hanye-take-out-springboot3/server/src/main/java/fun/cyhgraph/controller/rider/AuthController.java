package fun.cyhgraph.controller.rider;

import fun.cyhgraph.dto.RiderLoginDTO;
import fun.cyhgraph.result.Result;
import fun.cyhgraph.service.RiderPortalService;
import fun.cyhgraph.vo.RiderLoginVO;
import fun.cyhgraph.vo.RiderOptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("riderAuthController")
@RequestMapping("/rider/auth")
@Slf4j
public class AuthController {

    @Autowired
    private RiderPortalService riderPortalService;

    @GetMapping("/options")
    public Result<List<RiderOptionVO>> options() {
        return Result.success(riderPortalService.listRiderOptions());
    }

    @PostMapping("/login")
    public Result<RiderLoginVO> login(@RequestBody RiderLoginDTO riderLoginDTO) {
        log.info("骑手登录, riderId={}", riderLoginDTO == null ? null : riderLoginDTO.getRiderId());
        return Result.success(riderPortalService.login(riderLoginDTO));
    }
}
