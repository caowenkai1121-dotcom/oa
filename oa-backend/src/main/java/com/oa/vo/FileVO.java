package com.oa.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件VO
 */
@Data
public class FileVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String fileExt;
    private Long folderId;
    private Long ownerId;
    private String ownerName;
    private Integer isPublic;
    private Integer permission;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /**
     * 文件大小格式化
     */
    private String fileSizeText;
}
