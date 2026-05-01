package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 文件DTO
 */
@Data
public class FileDTO {

    private Long id;

    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    private Long folderId;

    private Integer isPublic;

    private Integer permission;
}
