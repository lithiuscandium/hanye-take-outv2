package fun.cyhgraph.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderIncomeSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer todayOrderCount;
    private BigDecimal todayOrderAmount;
    private BigDecimal todayIncome;

    private Integer totalOrderCount;
    private BigDecimal totalOrderAmount;
    private BigDecimal totalIncome;
}
