package com.blindbox.service.impl;

import com.blindbox.entity.Notice;
import com.blindbox.mapper.NoticeMapper;
import com.blindbox.service.NoticeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告服务实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表
     */
    @Override
    public PageInfo<Notice> findAll(int pageNum, int pageSize, String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectAll(title);
        return new PageInfo<>(list);
    }

    /**
     * 根据ID查询公告
     */
    @Override
    public Notice findById(Long id) {
        return noticeMapper.selectById(id);
    }

    /**
     * 新增公告
     */
    @Override
    public void add(Notice notice) {
        noticeMapper.insert(notice);
    }

    /**
     * 更新公告信息
     */
    @Override
    public void update(Notice notice) {
        noticeMapper.updateById(notice);
    }

    /**
     * 根据ID删除公告
     */
    @Override
    public void deleteById(Long id) {
        noticeMapper.deleteById(id);
    }

    /**
     * 查询有效公告列表
     */
    @Override
    public List<Notice> findActive() {
        return noticeMapper.selectActive();
    }
}
