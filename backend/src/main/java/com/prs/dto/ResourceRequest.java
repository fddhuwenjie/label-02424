package com.prs.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class ResourceRequest {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String description;
    private String url;
    private String coverImage;
    private String fileType;
    private Long fileSize;
    private Long categoryId;
    private List<Long> tagIds;
}
