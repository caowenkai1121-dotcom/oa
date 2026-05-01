package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公文实体
 */
@Data
@TableName("oa_document")
public class OaDocument implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 公文编号
     */
    private String docNo;

    /**
     * 公文标题
     */
    private String title;

    /**
     * 公文类型：1通知 2公告 3请示 4报告 5批复 6函
     */
    private Integer docType;

    /**
     * 紧急程度：1普通 2紧急 3特急
     */
    private Integer urgentLevel;

    /**
     * 公文内容
     */
    private String content;

    /**
     * 附件列表(JSON)
     */
    private String attachments;

    /**
     * 拟稿人ID
     */
    private Long authorId;

    /**
     * 拟稿人姓名
     */
    private String authorName;

    /**
     * 发文部门ID
     */
    private Long deptId;

    /**
     * 发文部门名称
     */
    private String deptName;

    /**
     * 发布范围：1全公司 2指定部门 3指定人员
     */
    private Integer scopeType;

    /**
     * 发布范围ID列表(JSON)
     */
    private String scopeIds;

    /**
     * 状态：0草稿 1待审核 2审核中 3已发布 4已归档
     */
    private Integer status;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
