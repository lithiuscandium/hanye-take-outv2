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
public class RiderLoginVO implements Serializable {

    private Integer id;
    private String openid;
    private String token;
    private String role;
    private String riderName;
    private String riderPhone;
}

