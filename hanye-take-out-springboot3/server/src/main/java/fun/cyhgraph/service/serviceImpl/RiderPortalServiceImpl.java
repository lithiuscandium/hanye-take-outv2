package fun.cyhgraph.service.serviceImpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import fun.cyhgraph.constant.JwtClaimsConstant;
import fun.cyhgraph.constant.MessageConstant;
import fun.cyhgraph.dto.RiderLocationReportDTO;
import fun.cyhgraph.dto.RiderLoginDTO;
import fun.cyhgraph.entity.CampusNode;
import fun.cyhgraph.entity.DispatchTask;
import fun.cyhgraph.entity.DispatchTrackPoint;
import fun.cyhgraph.entity.Order;
import fun.cyhgraph.entity.Rider;
import fun.cyhgraph.exception.LoginFailedException;
import fun.cyhgraph.exception.OrderBusinessException;
import fun.cyhgraph.mapper.CampusNodeMapper;
import fun.cyhgraph.mapper.DispatchTaskMapper;
import fun.cyhgraph.mapper.DispatchTrackPointMapper;
import fun.cyhgraph.mapper.OrderMapper;
import fun.cyhgraph.mapper.RiderMapper;
import fun.cyhgraph.properties.JwtProperties;
import fun.cyhgraph.properties.WeChatProperties;
import fun.cyhgraph.service.DispatchService;
import fun.cyhgraph.service.RiderPortalService;
import fun.cyhgraph.utils.HttpClientUtil;
import fun.cyhgraph.utils.JwtUtil;
import fun.cyhgraph.vo.RiderBillVO;
import fun.cyhgraph.vo.RiderIncomeSummaryVO;
import fun.cyhgraph.vo.RiderLoginVO;
import fun.cyhgraph.vo.RiderOptionVO;
import fun.cyhgraph.vo.RiderTaskVO;
import fun.cyhgraph.vo.TrackReplayPointVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Slf4j
public class RiderPortalServiceImpl implements RiderPortalService {

    public static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";
    private static final BigDecimal DEFAULT_SPEED_MPS = new BigDecimal("4.00");
    private static final BigDecimal MIN_SPEED_MPS = new BigDecimal("0.50");
    private static final BigDecimal MAX_SPEED_MPS = new BigDecimal("12.00");

    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private RiderMapper riderMapper;
    @Autowired
    private DispatchTaskMapper dispatchTaskMapper;
    @Autowired
    private DispatchTrackPointMapper dispatchTrackPointMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private CampusNodeMapper campusNodeMapper;
    @Autowired
    private DispatchService dispatchService;

    @Value("${hanye.shop.address:寒页餐厅}")
    private String shopAddress;
    @Value("${hanye.shop.phone:1999}")
    private String shopPhone;
    @Value("${hanye.rider.income.rate:0.12}")
    private BigDecimal riderIncomeRate;

    @Override
    public RiderLoginVO login(RiderLoginDTO riderLoginDTO) {
        if (riderLoginDTO == null || riderLoginDTO.getRiderId() == null) {
            throw new LoginFailedException("请选择骑手身份");
        }
        Rider rider = riderMapper.getById(riderLoginDTO.getRiderId());
        if (rider == null) {
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }
        String openid = getOpenId(riderLoginDTO.getCode());
        if (openid == null && riderLoginDTO.getCode() != null && riderLoginDTO.getCode().startsWith("h5_")) {
            openid = riderLoginDTO.getCode();
        }
        if (openid == null || openid.isBlank()) {
            throw new LoginFailedException("微信身份校验失败，请重试登录");
        }
        if (rider.getWxOpenid() == null || rider.getWxOpenid().isBlank()) {
            String submitBindCode = riderLoginDTO.getBindCode() == null ? "" : riderLoginDTO.getBindCode().trim();
            String riderBindCode = rider.getBindCode() == null ? "" : rider.getBindCode().trim();
            if (riderBindCode.isEmpty() && rider.getId() != null) {
                riderBindCode = "RIDER" + String.format("%04d", rider.getId());
            }
            if (riderBindCode.isEmpty() || !riderBindCode.equals(submitBindCode)) {
                throw new LoginFailedException("首次登录请填写正确绑定码");
            }
            riderMapper.bindWxOpenid(rider.getId(), openid);
            rider.setWxOpenid(openid);
        } else if (!openid.equals(rider.getWxOpenid())) {
            throw new LoginFailedException("该微信账号未绑定此骑手身份");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.RIDER_ID, rider.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getRiderSecretKey(),
                jwtProperties.getRiderTtl(),
                claims
        );
        return RiderLoginVO.builder()
                .id(rider.getId())
                .openid(openid)
                .token(token)
                .role("RIDER")
                .riderName(rider.getName())
                .riderPhone(rider.getPhone())
                .build();
    }

    @Override
    public List<RiderOptionVO> listRiderOptions() {
        List<Rider> riders = riderMapper.listAll();
        List<RiderOptionVO> list = new ArrayList<>();
        for (Rider rider : riders) {
            list.add(RiderOptionVO.builder()
                    .riderId(rider.getId())
                    .riderName(rider.getName())
                    .riderPhone(rider.getPhone())
                    .online(rider.getStatus())
                    .needBind((rider.getWxOpenid() == null || rider.getWxOpenid().isBlank()) ? 1 : 0)
                    .build());
        }
        return list;
    }

    @Override
    public void updateOnlineStatus(Integer riderId, Integer online, Integer currentNodeId) {
        Rider rider = riderMapper.getById(riderId);
        if (rider == null) {
            throw new OrderBusinessException("骑手不存在");
        }
        int targetStatus = online != null && online == 1 ? 1 : 0;
        if (targetStatus == 1) {
            if (currentNodeId == null) {
                throw new OrderBusinessException("开启在线接单前请先选择当前位置节点");
            }
            CampusNode node = campusNodeMapper.getById(currentNodeId);
            if (node == null || node.getStatus() == null || node.getStatus() != 1) {
                throw new OrderBusinessException("当前位置节点无效，请重新选择");
            }
            riderMapper.updateCurrentNode(Rider.builder()
                    .id(riderId)
                    .currentNodeId(currentNodeId)
                    .build());
        }
        riderMapper.updateStatus(Rider.builder()
                .id(riderId)
                .status(targetStatus)
                .build());
    }

    @Override
    public List<RiderTaskVO> listPendingTasks(Integer riderId) {
        List<DispatchTask> tasks = dispatchTaskMapper.listPendingByRiderId(riderId);
        return buildTaskVOList(tasks);
    }

    @Override
    public List<RiderTaskVO> listMyTasks(Integer riderId) {
        List<DispatchTask> tasks = dispatchTaskMapper.listActiveQueueByRiderId(riderId);
        return buildTaskVOList(tasks);
    }

    @Override
    public RiderTaskVO getTaskDetail(Integer riderId, Integer orderId) {
        DispatchTask task = dispatchTaskMapper.getByOrderIdAndRiderId(orderId, riderId);
        if (task == null) {
            throw new OrderBusinessException("任务不存在");
        }
        Map<Integer, CampusNode> nodeMap = buildNodeMap();
        return buildTaskVO(task, nodeMap, true);
    }

    @Override
    public void updateTaskAction(Integer riderId, Integer orderId, String action) {
        DispatchTask task = dispatchTaskMapper.getByOrderIdAndRiderId(orderId, riderId);
        if (task == null) {
            throw new OrderBusinessException("任务不存在");
        }
        String normalized = action == null ? "" : action.trim().toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "ARRIVED_SHOP":
                Rider rider = Rider.builder().id(riderId).currentNodeId(task.getShopNodeId()).build();
                riderMapper.updateCurrentNode(rider);
                recordTrackPoint(orderId, riderId, task.getShopNodeId(), LocalDateTime.now());
                syncProgressByNode(task, task.getShopNodeId());
                break;
            case "PICKED_UP":
            case "DELIVERING":
                if (task.getStatus() == null || !task.getStatus().equals(DispatchTask.DELIVERING)) {
                    dispatchService.onOrderDeliveryStart(orderId);
                }
                Order order = orderMapper.getById(orderId);
                if (order != null && order.getStatus() != null && order.getStatus().equals(Order.CONFIRMED)) {
                    Order target = new Order();
                    target.setId(orderId);
                    target.setStatus(Order.DELIVERY_IN_PROGRESS);
                    orderMapper.update(target);
                }
                break;
            case "DELIVERED":
                recordTrackPoint(orderId, riderId, task.getDropoffNodeId(), LocalDateTime.now());
                dispatchService.onOrderCompleted(orderId);
                Order completed = orderMapper.getById(orderId);
                if (completed != null && (completed.getStatus() == null || !completed.getStatus().equals(Order.COMPLETED))) {
                    Order target = new Order();
                    target.setId(orderId);
                    target.setStatus(Order.COMPLETED);
                    target.setDeliveryTime(LocalDateTime.now());
                    orderMapper.update(target);
                }
                break;
            default:
                throw new OrderBusinessException("不支持的任务动作");
        }
    }

    @Override
    public void reportLocation(Integer riderId, RiderLocationReportDTO reportDTO) {
        if (reportDTO == null || reportDTO.getCurrentNodeId() == null) {
            return;
        }
        Rider rider = riderMapper.getById(riderId);
        if (rider == null) {
            throw new OrderBusinessException("骑手不存在");
        }
        rider.setCurrentNodeId(reportDTO.getCurrentNodeId());
        riderMapper.updateCurrentNode(rider);

        DispatchTask task;
        if (reportDTO.getOrderId() != null) {
            task = dispatchTaskMapper.getByOrderIdAndRiderId(reportDTO.getOrderId(), riderId);
        } else {
            task = dispatchTaskMapper.getActiveByRiderId(riderId);
        }
        if (task == null) {
            return;
        }
        recordTrackPoint(task.getOrderId(), riderId, reportDTO.getCurrentNodeId(), LocalDateTime.now());
        syncProgressByNode(task, reportDTO.getCurrentNodeId());
    }

    @Override
    public BigDecimal getSpeed(Integer riderId) {
        Rider rider = riderMapper.getById(riderId);
        if (rider == null) {
            throw new OrderBusinessException("骑手不存在");
        }
        BigDecimal speed = rider.getSpeedMps();
        if (speed == null || speed.compareTo(BigDecimal.ZERO) <= 0) {
            return DEFAULT_SPEED_MPS;
        }
        return speed.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void updateSpeed(Integer riderId, BigDecimal speedMps) {
        Rider rider = riderMapper.getById(riderId);
        if (rider == null) {
            throw new OrderBusinessException("骑手不存在");
        }
        if (speedMps == null) {
            throw new OrderBusinessException("速度不能为空");
        }
        BigDecimal normalized = speedMps.setScale(2, RoundingMode.HALF_UP);
        if (normalized.compareTo(MIN_SPEED_MPS) < 0 || normalized.compareTo(MAX_SPEED_MPS) > 0) {
            throw new OrderBusinessException("骑手速度需在 0.50~12.00 m/s 之间");
        }
        Rider target = Rider.builder()
                .id(riderId)
                .speedMps(normalized)
                .build();
        riderMapper.updateSpeed(target);
    }

    @Override
    public RiderIncomeSummaryVO getIncomeSummary(Integer riderId) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayBegin = today.atStartOfDay();
        LocalDateTime todayEnd = today.plusDays(1).atStartOfDay();

        Integer todayOrderCount = safeCount(orderMapper.countCompletedByRider(riderId, todayBegin, todayEnd));
        BigDecimal todayOrderAmount = safeAmount(orderMapper.sumCompletedAmountByRider(riderId, todayBegin, todayEnd));
        Integer totalOrderCount = safeCount(orderMapper.countCompletedByRider(riderId, null, null));
        BigDecimal totalOrderAmount = safeAmount(orderMapper.sumCompletedAmountByRider(riderId, null, null));

        return RiderIncomeSummaryVO.builder()
                .todayOrderCount(todayOrderCount)
                .todayOrderAmount(todayOrderAmount)
                .todayIncome(calcIncome(todayOrderAmount))
                .totalOrderCount(totalOrderCount)
                .totalOrderAmount(totalOrderAmount)
                .totalIncome(calcIncome(totalOrderAmount))
                .build();
    }

    @Override
    public List<RiderBillVO> listBillHistory(Integer riderId, Integer limit) {
        int safeLimit = limit == null ? 30 : Math.max(1, Math.min(200, limit));
        List<Order> orders = orderMapper.listCompletedByRider(riderId, safeLimit);
        List<RiderBillVO> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(orders)) {
            return list;
        }
        for (Order order : orders) {
            if (order == null) {
                continue;
            }
            BigDecimal orderAmount = safeAmount(order.getAmount());
            list.add(RiderBillVO.builder()
                    .orderId(order.getId())
                    .orderNumber(order.getNumber())
                    .orderAmount(orderAmount)
                    .incomeAmount(calcIncome(orderAmount))
                    .deliveryTime(order.getDeliveryTime())
                    .build());
        }
        return list;
    }

    @Override
    public List<TrackReplayPointVO> getOrderReplay(Integer riderId, Integer orderId) {
        DispatchTask task = dispatchTaskMapper.getByOrderIdAndRiderId(orderId, riderId);
        if (task == null) {
            throw new OrderBusinessException("订单不在当前骑手任务中");
        }
        Map<Integer, CampusNode> nodeMap = buildNodeMap();
        List<DispatchTrackPoint> points = dispatchTrackPointMapper.listByOrderIdAndRiderId(orderId, riderId);
        List<TrackReplayPointVO> replayPoints = new ArrayList<>();
        if (!CollectionUtils.isEmpty(points)) {
            int seq = 1;
            for (DispatchTrackPoint point : points) {
                CampusNode node = nodeMap.get(point.getNodeId());
                replayPoints.add(toReplayPointVO(seq, point.getNodeId(), node, point.getReportTime()));
                seq++;
            }
            return replayPoints;
        }

        List<Integer> routeNodeIds = resolveRouteNodeIds(task);
        LocalDateTime base = task.getAssignTime() == null ? LocalDateTime.now() : task.getAssignTime();
        for (int i = 0; i < routeNodeIds.size(); i++) {
            Integer nodeId = routeNodeIds.get(i);
            CampusNode node = nodeMap.get(nodeId);
            replayPoints.add(toReplayPointVO(i + 1, nodeId, node, base.plusSeconds(i * 30L)));
        }
        return replayPoints;
    }

    private List<RiderTaskVO> buildTaskVOList(List<DispatchTask> tasks) {
        if (CollectionUtils.isEmpty(tasks)) {
            return new ArrayList<>();
        }
        Map<Integer, CampusNode> nodeMap = buildNodeMap();
        List<RiderTaskVO> list = new ArrayList<>();
        for (DispatchTask task : tasks) {
            RiderTaskVO vo = buildTaskVO(task, nodeMap, false);
            if (vo != null) {
                list.add(vo);
            }
        }
        return list;
    }

    private RiderTaskVO buildTaskVO(DispatchTask task, Map<Integer, CampusNode> nodeMap) {
        return buildTaskVO(task, nodeMap, false);
    }

    private RiderTaskVO buildTaskVO(DispatchTask task, Map<Integer, CampusNode> nodeMap, boolean allowFinished) {
        if (task == null) {
            return null;
        }
        Order order = orderMapper.getById(task.getOrderId());
        if (order == null) {
            return null;
        }
        if (!allowFinished && (order.getStatus() == null
                || order.getStatus() < Order.CONFIRMED
                || order.getStatus() > Order.DELIVERY_IN_PROGRESS)) {
            return null;
        }
        Rider rider = riderMapper.getById(task.getRiderId());
        CampusNode shopNode = nodeMap.get(task.getShopNodeId());
        List<Integer> routeNodeIds = resolveRouteNodeIds(task);
        return RiderTaskVO.builder()
                .orderId(order.getId())
                .orderNumber(order.getNumber())
                .orderStatus(order.getStatus())
                .dispatchStatus(task.getStatus())
                .riderId(task.getRiderId())
                .riderName(rider == null ? "" : rider.getName())
                .riderPhone(rider == null ? "" : rider.getPhone())
                .shopName(shopNode == null ? "寒页餐厅" : shopNode.getName())
                .shopAddress(shopAddress)
                .shopPhone(shopPhone)
                .userName(order.getUserName())
                .userPhone(order.getPhone())
                .consignee(order.getConsignee())
                .deliveryAddress(order.getAddress())
                .remark(order.getRemark())
                .etaSec(task.getEtaSec())
                .progressIndex(task.getProgressIndex() == null ? 0 : task.getProgressIndex())
                .totalPoints(routeNodeIds.size())
                .shopNodeId(task.getShopNodeId())
                .dropoffNodeId(task.getDropoffNodeId())
                .assignTime(task.getAssignTime())
                .routeNodeIds(routeNodeIds)
                .build();
    }

    private Map<Integer, CampusNode> buildNodeMap() {
        List<CampusNode> nodes = campusNodeMapper.listActive();
        Map<Integer, CampusNode> map = new HashMap<>();
        for (CampusNode node : nodes) {
            map.put(node.getId(), node);
        }
        return map;
    }

    private void syncProgressByNode(DispatchTask task, Integer currentNodeId) {
        if (task == null || currentNodeId == null) {
            return;
        }
        List<Integer> routeNodeIds = resolveRouteNodeIds(task);
        int idx = routeNodeIds.indexOf(currentNodeId);
        int current = task.getProgressIndex() == null ? 0 : task.getProgressIndex();
        if (idx >= 0 && idx > current) {
            task.setProgressIndex(idx);
            dispatchTaskMapper.updateProgress(task);
        }
    }

    private List<Integer> resolveRouteNodeIds(DispatchTask task) {
        List<Integer> routeNodeIds = JSON.parseArray(task.getRouteNodeIds(), Integer.class);
        if (routeNodeIds == null) {
            routeNodeIds = new ArrayList<>();
        }
        if (routeNodeIds.isEmpty()) {
            if (task.getShopNodeId() != null) {
                routeNodeIds.add(task.getShopNodeId());
            }
            if (task.getDropoffNodeId() != null) {
                routeNodeIds.add(task.getDropoffNodeId());
            }
        }
        return routeNodeIds;
    }

    private void recordTrackPoint(Integer orderId, Integer riderId, Integer nodeId, LocalDateTime reportTime) {
        if (orderId == null || riderId == null || nodeId == null) {
            return;
        }
        LocalDateTime currentTime = reportTime == null ? LocalDateTime.now() : reportTime;
        DispatchTrackPoint latest = dispatchTrackPointMapper.getLatestByOrderIdAndRiderId(orderId, riderId);
        if (latest != null && nodeId.equals(latest.getNodeId()) && latest.getReportTime() != null) {
            long seconds = Math.abs(Duration.between(latest.getReportTime(), currentTime).getSeconds());
            if (seconds < 2) {
                return;
            }
        }
        DispatchTrackPoint trackPoint = DispatchTrackPoint.builder()
                .orderId(orderId)
                .riderId(riderId)
                .nodeId(nodeId)
                .reportTime(currentTime)
                .createTime(LocalDateTime.now())
                .build();
        dispatchTrackPointMapper.insert(trackPoint);
    }

    private TrackReplayPointVO toReplayPointVO(Integer seq, Integer nodeId, CampusNode node, LocalDateTime reportTime) {
        return TrackReplayPointVO.builder()
                .seq(seq)
                .nodeId(nodeId)
                .nodeName(node == null ? ("节点-" + nodeId) : node.getName())
                .lng(node == null ? null : node.getLng())
                .lat(node == null ? null : node.getLat())
                .reportTime(reportTime)
                .build();
    }

    private Integer safeCount(Integer value) {
        return value == null ? 0 : value;
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcIncome(BigDecimal orderAmount) {
        BigDecimal base = orderAmount == null ? BigDecimal.ZERO : orderAmount;
        BigDecimal rate = riderIncomeRate == null ? new BigDecimal("0.12") : riderIncomeRate;
        return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private String getOpenId(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        try {
            Map<String, String> map = new HashMap<>();
            map.put("appid", weChatProperties.getAppid());
            map.put("secret", weChatProperties.getSecret());
            map.put("js_code", code);
            map.put("grant_type", "authorization_code");
            String json = HttpClientUtil.doGet(WX_LOGIN, map);
            JSONObject jsonObject = JSON.parseObject(json);
            return jsonObject.getString("openid");
        } catch (Exception ex) {
            log.warn("rider login getOpenId failed, code={}", code);
            return null;
        }
    }
}
