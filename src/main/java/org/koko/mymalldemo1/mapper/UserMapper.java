package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.koko.mymalldemo1.model.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM ums_user WHERE username = #{username} LIMIT 1")
    User findByUsername(String username);
}