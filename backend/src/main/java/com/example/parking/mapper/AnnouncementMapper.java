package com.example.parking.mapper;

import com.example.parking.pojo.entity.Announcement;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AnnouncementMapper {

    @Select("SELECT * FROM announcement")
    List<Announcement> getAllAnnouncements();

    @Select("SELECT * FROM announcement WHERE id = #{id}")
    Announcement getAnnouncementById(@Param("id") Long id);

    @Insert("INSERT INTO announcement (title, content,image_url, create_time, update_time) VALUES (#{title}, #{content},#{imageUrl}, #{createTime}, #{updateTime})")
    int createAnnouncement(Announcement announcement);

    @Update("UPDATE announcement SET title = #{title}, content = #{content},image_url = #{imageUrl}, update_time = #{updateTime} WHERE id = #{id}")
    int updateAnnouncement(Announcement announcement);

    @Delete("DELETE FROM announcement WHERE id = #{id}")
    int deleteAnnouncement(@Param("id") Long id);
}
