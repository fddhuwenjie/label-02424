package com.prs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.prs.entity.BrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BrowseHistoryMapper extends BaseMapper<BrowseHistory> {

    @Select("SELECT resource_id FROM browse_history " +
            "WHERE user_id = #{userId} " +
            "GROUP BY resource_id ORDER BY MAX(created_at) DESC LIMIT #{limit}")
    List<Long> selectRecentResourceIds(@Param("userId") Long userId, @Param("limit") int limit);
}
