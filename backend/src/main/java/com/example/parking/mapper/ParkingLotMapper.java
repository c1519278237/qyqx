package com.example.parking.mapper;

import com.example.parking.pojo.entity.ParkingLot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ParkingLotMapper {

    @Select("select * from parking_lot")
    List<ParkingLot> findAll();

    @Select("select * from parking_lot where id = #{id}")
    ParkingLot find(Long id);

    @Select("""
    SELECT DISTINCT name,
           id, park_uuid, park_type, province_name, city_name,
           area_name, address, longitude, latitude, total, left_num,
           price, price_unit, price_desc, is_destine, reserve_price,
           region_id, timezone_id, postcode, country, update_time,
           park_status, payment, dial,
           (6371 * ACOS(
               COS(RADIANS(#{userLatitude})) * COS(RADIANS(latitude)) *
               COS(RADIANS(#{userLongitude}) - RADIANS(longitude)) +
               SIN(RADIANS(#{userLatitude})) * SIN(RADIANS(latitude))
           )) AS distance
    FROM parking_lot
    ORDER BY distance ASC
    LIMIT #{offset}, #{pageSize}
""")
    List<ParkingLot> findByDistance(
            @Param("userLatitude") Double userLatitude,
            @Param("userLongitude") Double userLongitude,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize);
}
