package fun.cyhgraph.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderOptionVO implements Serializable {

    private Integer riderId;
    private String riderName;
    private String riderPhone;
    private Integer online;
    private Integer needBind;
}
