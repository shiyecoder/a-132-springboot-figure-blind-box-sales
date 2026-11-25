package com.blindbox.service;

import com.blindbox.entity.Address;

import java.util.List;

/**
 * 收货地址服务接口
 */
public interface AddressService {

    /**
     * 根据用户ID查询地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> findByUserId(Long userId);

    /**
     * 根据ID查询地址
     * @param id 地址ID
     * @return 地址信息
     */
    Address findById(Long id);

    /**
     * 新增收货地址（如果设为默认地址，则重置其他地址为非默认）
     * @param address 地址信息
     */
    void add(Address address);

    /**
     * 更新收货地址（如果设为默认地址，则重置其他地址为非默认）
     * @param address 地址信息
     */
    void update(Address address);

    /**
     * 根据ID删除地址
     * @param id 地址ID
     */
    void deleteById(Long id);
}
