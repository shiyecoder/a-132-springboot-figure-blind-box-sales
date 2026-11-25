package com.blindbox.mapper;

import com.blindbox.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告Mapper接口
 */
@Mapper
public interface NoticeMapper {

    /**
     * 查询所有公告（根据标题模糊搜索）
     */
    List<Notice> selectAll(@Param("title") String title);

    /**
     * 根据ID查询公告
     */
    Notice selectById(Long id);

    /**
     * 新增公告
     */
    int insert(Notice notice);

    /**
     * 根据ID更新公告
     */
    int updateById(Notice notice);

    /**
     * 根据ID删除公告
     */
    int deleteById(Long id);

    /**
     * 查询有效公告（状态为启用，按创建时间倒序，最多5条）
     */
    List<Notice> selectActive();
}
