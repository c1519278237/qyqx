package com.example.parking.mapper;

import com.example.parking.pojo.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("select * from user where name = #{name}")
    User getByName(String name) ;

    @Insert("insert into user(name, sex, address, password) values " +
            "(#{name},#{sex},#{address},#{password})")
    void register(User user);
}
