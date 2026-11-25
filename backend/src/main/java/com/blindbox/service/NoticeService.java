package com.blindbox.service;

import com.blindbox.entity.Notice;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 公告服务接口
 */
public interface NoticeService {

    /**
     * 分页查询公告列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param title 公告标题（模糊搜索）
     * @return 分页结果
     */
    PageInfo<Notice> findAll(int pageNum, int pageSize, String title);

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    Notice findById(Long id);

    /**
     * 新增公告
     * @param notice 公告信息
     */
    void add(Notice notice);

    /**
     * 更新公告信息
     * @param notice 公告信息
     */
    void update(Notice notice);

    /**
     * 根据ID删除公告
     * @param id 公告ID
     */
    void deleteById(Long id);

    /**
     * 查询有效公告列表
     * @return 有效公告列表
     */
    List<Notice> findActive();
}
