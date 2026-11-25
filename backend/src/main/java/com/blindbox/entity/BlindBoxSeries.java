package com.blindbox.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 盲盒系列实体类
 */
@Data
public class BlindBoxSeries {

    /** 主键ID */
    private Long id;

    /** 系列名称 */
    private String name;

    /** 封面图片 */
    private String cover;

    /** 价格 */
    private BigDecimal price;

    /** 系列描述 */
    private String description;

    /** 状态（0-下架，1-上架） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 关联商品列表（非数据库字段，用于前台展示） */
    private List<Product> products;

    /** 盲盒商品配置列表（含概率，用于后台配置） */
    private List<BlindBoxProduct> boxProducts;
}
