package com.blindbox.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果封装类
 * 用于统一封装分页查询返回的数据，包含总记录数和当前页数据列表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult {

    /** 总记录数 */
    private Long total;

    /** 当前页数据列表 */
    private List<?> list;

    /**
     * 静态工厂方法，快速创建分页结果对象
     *
     * @param total 总记录数
     * @param list  当前页数据列表
     * @return 分页结果对象
     */
    public static PageResult of(Long total, List<?> list) {
        return new PageResult(total, list);
    }
}
