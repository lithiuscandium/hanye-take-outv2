package fun.cyhgraph.mapper;

import fun.cyhgraph.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {

    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    @Select("select * from user where phone = #{phone} limit 1")
    User getByPhone(String phone);

    void insert(User user);

    @Select("select * from user where id = #{id}")
    User getById(Integer id);

    void update(User user);

    void updatePasswordById(@Param("id") Integer id, @Param("password") String password);

    Integer countByMap(Map map);
}
