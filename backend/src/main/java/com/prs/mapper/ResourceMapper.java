package com.prs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.prs.entity.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ResourceMapper extends BaseMapper<Resource> {

    @Select("SELECT r.*, c.name AS category_name, u.nickname AS uploader_name, " +
            "GROUP_CONCAT(t.name SEPARATOR ',') AS tag_names " +
            "FROM resources r " +
            "LEFT JOIN categories c ON r.category_id = c.id " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN resource_tags rt ON r.id = rt.resource_id " +
            "LEFT JOIN tags t ON rt.tag_id = t.id " +
            "WHERE r.id = #{id} " +
            "GROUP BY r.id")
    Resource selectDetailById(@Param("id") Long id);

    @Select("SELECT DATE(created_at) AS date, COUNT(*) AS count " +
            "FROM resources " +
            "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(created_at) ORDER BY date")
    List<Map<String, Object>> selectDailyTrends();

    @Select("SELECT DATE(created_at) AS date, COUNT(*) AS count " +
            "FROM browse_history " +
            "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(created_at) ORDER BY date")
    List<Map<String, Object>> selectViewTrends();

    @Select("SELECT * FROM resources WHERE status = 1 ORDER BY (view_count + favorite_count) DESC LIMIT #{limit}")
    List<Resource> selectByPopularity(@Param("limit") int limit);
}
