package fun.cyhgraph.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 骑手上线/下线参数
 */
@Data
public class RiderOnlineStatusDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前所在路网节点（上线时必填）
     */
    private Integer currentNodeId;
}

