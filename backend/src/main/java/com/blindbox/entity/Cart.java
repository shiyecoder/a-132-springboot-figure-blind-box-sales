package com.blindbox.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车实体类
 */
@Data
public class Cart {

    /** 主键ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 商品ID */
    private Long productId;

    /** 数量 */
    private Integer quantity;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 商品名称（非数据库字段，用于前端展示） */
    private String productName;

    /** 商品图片（非数据库字段，用于前端展示） */
    private String productImage;

    /** 商品价格（非数据库字段，用于前端展示） */
    private BigDecimal price;

    /** 商品库存（非数据库字段，用于前端展示） */
    private Integer stock;
}
