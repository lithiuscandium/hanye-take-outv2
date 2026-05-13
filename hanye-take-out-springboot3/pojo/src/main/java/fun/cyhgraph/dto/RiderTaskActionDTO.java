package fun.cyhgraph.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiderTaskActionDTO implements Serializable {

    /**
     * ARRIVED_SHOP / PICKED_UP / DELIVERING / DELIVERED
     */
    private String action;
}

