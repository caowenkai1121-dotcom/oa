package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单数据源配置实体
 */
@Data
@TableName("oa_form_datasource")
public class OaFormDatasource implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 数据源名称
     */
    private String datasourceName;

    /**
     * 数据源编码
     */
    private String datasourceCode;

    /**
     * 数据源类型：1SQL查询 2API接口
     */
    private Integer datasourceType;

    /**
     * SQL查询语句
     */
    private String querySql;

    /**
     * API地址
     */
    private String apiUrl;

    /**
     * 请求方法
     */
    private String apiMethod;

    /**
     * API参数JSON
     */
    private String apiParams;

    /**
     * 缓存时间(秒)，0不缓存
     */
    private Integer cacheTime;

    /**
     * 状态：0禁用 1启用
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
