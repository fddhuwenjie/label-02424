package com.prs.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("resources")
public class Resource {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private String url;
    private String coverImage;
    private String fileType;
    private Long fileSize;
    private Long categoryId;
    private Long userId;
    private Integer viewCount;
    private Integer downloadCount;
    private Integer favoriteCount;
    private BigDecimal avgRating;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private String uploaderName;
    @TableField(exist = false)
    private String tagNames;
}
