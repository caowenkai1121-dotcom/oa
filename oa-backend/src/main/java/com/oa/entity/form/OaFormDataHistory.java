package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单数据历史实体
 */
@Data
@TableName("oa_form_data_history")
public class OaFormDataHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 实例ID
     */
    private Long instanceId;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 操作类型：1创建 2修改 3提交 4撤回
     */
    private Integer operateType;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
