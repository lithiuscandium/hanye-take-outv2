package fun.cyhgraph.controller.rider;

import fun.cyhgraph.context.BaseContext;
import fun.cyhgraph.dto.RiderLocationReportDTO;
import fun.cyhgraph.dto.RiderOnlineStatusDTO;
import fun.cyhgraph.dto.RiderTaskActionDTO;
import fun.cyhgraph.result.Result;
import fun.cyhgraph.service.RiderPortalService;
import fun.cyhgraph.vo.RiderBillVO;
import fun.cyhgraph.vo.RiderIncomeSummaryVO;
import fun.cyhgraph.vo.RiderTaskVO;
import fun.cyhgraph.vo.TrackReplayPointVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController("riderTaskController")
@RequestMapping("/rider/task")
@Slf4j
public class TaskController {

    @Autowired
    private RiderPortalService riderPortalService;

    @PutMapping("/online/{online}")
    public Result online(@PathVariable Integer online, @RequestBody(required = false) RiderOnlineStatusDTO onlineDTO) {
        Integer riderId = BaseContext.getCurrentId();
        riderPortalService.updateOnlineStatus(riderId, online, onlineDTO == null ? null : onlineDTO.getCurrentNodeId());
        return Result.success();
    }

    @GetMapping("/pending")
    public Result<List<RiderTaskVO>> pending() {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.listPendingTasks(riderId));
    }

    @GetMapping("/mine")
    public Result<List<RiderTaskVO>> mine() {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.listMyTasks(riderId));
    }

    @GetMapping("/{orderId}")
    public Result<RiderTaskVO> detail(@PathVariable Integer orderId) {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.getTaskDetail(riderId, orderId));
    }

    @PutMapping("/{orderId}/action")
    public Result action(@PathVariable Integer orderId, @RequestBody RiderTaskActionDTO actionDTO) {
        Integer riderId = BaseContext.getCurrentId();
        riderPortalService.updateTaskAction(riderId, orderId, actionDTO == null ? null : actionDTO.getAction());
        return Result.success();
    }

    @PostMapping("/location/report")
    public Result report(@RequestBody RiderLocationReportDTO reportDTO) {
        Integer riderId = BaseContext.getCurrentId();
        riderPortalService.reportLocation(riderId, reportDTO);
        return Result.success();
    }

    @GetMapping("/speed")
    public Result<BigDecimal> speed() {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.getSpeed(riderId));
    }

    @PutMapping("/speed")
    public Result updateSpeed(@RequestParam BigDecimal speedMps) {
        Integer riderId = BaseContext.getCurrentId();
        riderPortalService.updateSpeed(riderId, speedMps);
        return Result.success();
    }

    @GetMapping("/income/summary")
    public Result<RiderIncomeSummaryVO> incomeSummary() {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.getIncomeSummary(riderId));
    }

    @GetMapping("/income/history")
    public Result<List<RiderBillVO>> incomeHistory(@RequestParam(defaultValue = "30") Integer limit) {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.listBillHistory(riderId, limit));
    }

    @GetMapping("/{orderId}/replay")
    public Result<List<TrackReplayPointVO>> replay(@PathVariable Integer orderId) {
        Integer riderId = BaseContext.getCurrentId();
        return Result.success(riderPortalService.getOrderReplay(riderId, orderId));
    }
}
