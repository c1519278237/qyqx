package com.example.parking.mapper;

import com.example.parking.pojo.entity.Admin;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminMapper {

    @Select("select * from admin where name = #{name}")
    Admin getByName(String name);

    @Insert("insert into admin(name, password, phone, sex, create_time, update_time, is_deleted) " +
            "VALUES (#{name}, #{password}, #{phone}, #{sex}, #{createTime}, #{updateTime}, #{isDeleted})")
    void insert(Admin admin);

    void update(Admin admin);
}
