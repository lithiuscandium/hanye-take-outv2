package fun.cyhgraph.mapper;

import fun.cyhgraph.entity.Rider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface RiderMapper {

    @Select("select * from rider where status = 1 order by id")
    List<Rider> listOnline();

    @Select("select * from rider order by id")
    List<Rider> listAll();

    @Select("select * from rider where id = #{id}")
    Rider getById(Integer id);

    @Select("select * from rider where phone = #{phone} limit 1")
    Rider getByPhone(String phone);

    @Insert("insert into rider(name, phone, password, status, max_load, speed_mps, current_node_id, create_time, update_time) " +
            "values(#{name}, #{phone}, #{password}, #{status}, #{maxLoad}, #{speedMps}, #{currentNodeId}, #{createTime}, #{updateTime})")
    void insert(Rider rider);

    @Update("update rider set status = #{status}, update_time = now() where id = #{id}")
    void updateStatus(Rider rider);

    @Update("update rider set current_node_id = #{currentNodeId}, update_time = now() where id = #{id}")
    void updateCurrentNode(Rider rider);

    @Update("update rider set speed_mps = #{speedMps}, update_time = now() where id = #{id}")
    void updateSpeed(Rider rider);

    @Update("update rider set wx_openid = #{wxOpenid}, update_time = now() where id = #{id}")
    void bindWxOpenid(@Param("id") Integer id, @Param("wxOpenid") String wxOpenid);
}
