package fun.cyhgraph.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderBillVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer orderId;
    private String orderNumber;
    private BigDecimal orderAmount;
    private BigDecimal incomeAmount;
    private LocalDateTime deliveryTime;
}
