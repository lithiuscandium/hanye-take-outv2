package fun.cyhgraph.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiderLocationReportDTO implements Serializable {

    /**
     * 当前上报绑定的订单 id，可为空（为空时取骑手当前激活任务）
     */
    private Integer orderId;

    /**
     * 模拟位置对应的校园节点 id
     */
    private Integer currentNodeId;
}

