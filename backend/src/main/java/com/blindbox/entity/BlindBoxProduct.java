package com.blindbox.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 盲盒商品关联实体类
 */
@Data
public class BlindBoxProduct {

    /** 主键ID */
    private Long id;

    /** 盲盒系列ID */
    private Long seriesId;

    /** 商品ID */
    private Long productId;

    /** 抽中概率 */
    private BigDecimal probability;

    /** 商品名称（非数据库字段，用于前端展示） */
    private String productName;

    /** 商品图片（非数据库字段，用于前端展示） */
    private String productImage;
}
