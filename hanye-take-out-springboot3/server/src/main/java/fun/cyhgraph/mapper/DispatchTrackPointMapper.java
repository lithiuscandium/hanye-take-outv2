package fun.cyhgraph.mapper;

import fun.cyhgraph.entity.DispatchTrackPoint;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DispatchTrackPointMapper {

    @Insert("insert into dispatch_track_point(order_id, rider_id, node_id, report_time, create_time) " +
            "values(#{orderId}, #{riderId}, #{nodeId}, #{reportTime}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(DispatchTrackPoint trackPoint);

    @Select("select * from dispatch_track_point where order_id = #{orderId} and rider_id = #{riderId} order by report_time asc, id asc")
    List<DispatchTrackPoint> listByOrderIdAndRiderId(@Param("orderId") Integer orderId, @Param("riderId") Integer riderId);

    @Select("select * from dispatch_track_point where order_id = #{orderId} and rider_id = #{riderId} order by id desc limit 1")
    DispatchTrackPoint getLatestByOrderIdAndRiderId(@Param("orderId") Integer orderId, @Param("riderId") Integer riderId);
}
