package fun.cyhgraph.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单轨迹回放点
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackReplayPointVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer seq;
    private Integer nodeId;
    private String nodeName;
    private BigDecimal lng;
    private BigDecimal lat;
    private LocalDateTime reportTime;
}
