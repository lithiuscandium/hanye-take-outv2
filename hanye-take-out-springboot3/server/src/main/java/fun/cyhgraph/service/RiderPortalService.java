package fun.cyhgraph.service;

import fun.cyhgraph.dto.RiderLocationReportDTO;
import fun.cyhgraph.dto.RiderLoginDTO;
import fun.cyhgraph.vo.RiderBillVO;
import fun.cyhgraph.vo.RiderIncomeSummaryVO;
import fun.cyhgraph.vo.RiderLoginVO;
import fun.cyhgraph.vo.RiderOptionVO;
import fun.cyhgraph.vo.RiderTaskVO;
import fun.cyhgraph.vo.TrackReplayPointVO;

import java.math.BigDecimal;
import java.util.List;

public interface RiderPortalService {

    RiderLoginVO login(RiderLoginDTO riderLoginDTO);

    List<RiderOptionVO> listRiderOptions();

    void updateOnlineStatus(Integer riderId, Integer online, Integer currentNodeId);

    List<RiderTaskVO> listPendingTasks(Integer riderId);

    List<RiderTaskVO> listMyTasks(Integer riderId);

    RiderTaskVO getTaskDetail(Integer riderId, Integer orderId);

    void updateTaskAction(Integer riderId, Integer orderId, String action);

    void reportLocation(Integer riderId, RiderLocationReportDTO reportDTO);

    BigDecimal getSpeed(Integer riderId);

    void updateSpeed(Integer riderId, BigDecimal speedMps);

    RiderIncomeSummaryVO getIncomeSummary(Integer riderId);

    List<RiderBillVO> listBillHistory(Integer riderId, Integer limit);

    List<TrackReplayPointVO> getOrderReplay(Integer riderId, Integer orderId);
}
