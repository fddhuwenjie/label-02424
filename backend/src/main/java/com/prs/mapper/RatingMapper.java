package com.prs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.prs.entity.Rating;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RatingMapper extends BaseMapper<Rating> {

    @Select("SELECT r.*, u.nickname AS username, u.avatar " +
            "FROM ratings r LEFT JOIN users u ON r.user_id = u.id " +
            "WHERE r.resource_id = #{resourceId} ORDER BY r.created_at DESC")
    List<Rating> selectByResourceId(@Param("resourceId") Long resourceId);
}
