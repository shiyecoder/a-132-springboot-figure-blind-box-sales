package com.blindbox.service.impl;

import com.blindbox.entity.Address;
import com.blindbox.mapper.AddressMapper;
import com.blindbox.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收货地址服务实现类
 */
@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 根据用户ID查询地址列表
     */
    @Override
    public List<Address> findByUserId(Long userId) {
        return addressMapper.selectByUserId(userId);
    }

    /**
     * 根据ID查询地址
     */
    @Override
    public Address findById(Long id) {
        return addressMapper.selectById(id);
    }

    /**
     * 新增收货地址（如果设为默认地址，则重置其他地址为非默认）
     */
    @Override
    public void add(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.resetDefault(address.getUserId());
        }
        addressMapper.insert(address);
    }

    /**
     * 更新收货地址（如果设为默认地址，则重置其他地址为非默认）
     */
    @Override
    public void update(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.resetDefault(address.getUserId());
        }
        addressMapper.updateById(address);
    }

    /**
     * 根据ID删除地址
     */
    @Override
    public void deleteById(Long id) {
        addressMapper.deleteById(id);
    }
}
