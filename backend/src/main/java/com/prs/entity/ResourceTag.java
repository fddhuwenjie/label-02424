package com.prs.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("resource_tags")
public class ResourceTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long resourceId;
    private Long tagId;
}
