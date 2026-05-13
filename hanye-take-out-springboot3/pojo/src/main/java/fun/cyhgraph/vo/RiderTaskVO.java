package fun.cyhgraph.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderTaskVO implements Serializable {

    private Integer orderId;
    private String orderNumber;
    private Integer orderStatus;
    private Integer dispatchStatus;
    private Integer riderId;
    private String riderName;
    private String riderPhone;
    private String shopName;
    private String shopAddress;
    private String shopPhone;
    private String userName;
    private String userPhone;
    private String consignee;
    private String deliveryAddress;
    private String remark;
    private Integer etaSec;
    private Integer progressIndex;
    private Integer totalPoints;
    private Integer shopNodeId;
    private Integer dropoffNodeId;
    private LocalDateTime assignTime;
    @Builder.Default
    private List<Integer> routeNodeIds = new ArrayList<>();
}

