package fun.cyhgraph.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 骑手轨迹上报点
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchTrackPoint implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer orderId;
    private Integer riderId;
    private Integer nodeId;
    private LocalDateTime reportTime;
    private LocalDateTime createTime;
}
