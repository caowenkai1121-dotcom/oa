package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工作交接清单实体
 */
@Data
@TableName("oa_hr_handover_item")
public class OaHrHandoverItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 离职申请ID
     */
    private Long resignId;

    /**
     * 交接类型：1工作事项 2文档资料 3资产设备 4账号权限 5钥匙门禁 6其他
     */
    private Integer itemType;

    /**
     * 交接项名称
     */
    private String itemName;

    /**
     * 交接内容描述
     */
    private String itemContent;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 状态：0待交接 1已交接
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 交接完成时间
     */
    private LocalDateTime completeTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
