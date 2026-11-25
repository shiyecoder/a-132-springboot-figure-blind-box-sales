package com.blindbox.mapper;

import com.blindbox.entity.Address;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 收货地址Mapper接口
 */
@Mapper
public interface AddressMapper {

    /**
     * 根据用户ID查询地址列表
     */
    List<Address> selectByUserId(Long userId);

    /**
     * 根据ID查询地址
     */
    Address selectById(Long id);

    /**
     * 新增地址
     */
    int insert(Address address);

    /**
     * 根据ID更新地址
     */
    int updateById(Address address);

    /**
     * 根据ID删除地址
     */
    int deleteById(Long id);

    /**
     * 将用户所有地址设为非默认
     */
    int resetDefault(Long userId);
}
