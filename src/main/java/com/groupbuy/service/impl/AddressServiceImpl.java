package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.AddressRequest;
import com.groupbuy.dto.response.AddressResponse;
import com.groupbuy.entity.Address;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.AddressMapper;
import com.groupbuy.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddressResponse addAddress(AddressRequest request) {
        log.info("新增地址: userId={}", request.getUserId());
        Address address = new Address();
        address.setUserId(request.getUserId());
        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setDetailAddress(request.getDetailAddress());
        address.setIsDefault(0);
        address.setDeleted(0);
        this.save(address);
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            setDefault(request.getUserId(), address.getId());
        }
        return AddressResponse.fromEntity(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddressResponse updateAddress(Long id, AddressRequest request) {
        log.info("修改地址: id={}", id);
        Address address = this.getById(id);
        if (address == null) {
            throw new BusinessException(404, "地址不存在");
        }
        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setDetailAddress(request.getDetailAddress());
        this.updateById(address);
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            setDefault(address.getUserId(), id);
        }
        return AddressResponse.fromEntity(address);
    }

    @Override
    public boolean deleteAddress(Long id) {
        log.info("删除地址: id={}", id);
        return this.removeById(id);
    }

    @Override
    public List<AddressResponse> listByUserId(Long userId) {
        log.info("查询用户地址列表: userId={}", userId);
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
               .orderByDesc(Address::getIsDefault)
               .orderByDesc(Address::getCreateTime);
        return this.list(wrapper).stream()
                .map(AddressResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public AddressResponse getAddressDetail(Long id) {
        return AddressResponse.fromEntity(this.getById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefault(Long userId, Long addressId) {
        log.info("设置默认地址: userId={}, addressId={}", userId, addressId);
        // 先取消该用户所有默认
        LambdaUpdateWrapper<Address> clearWrapper = new LambdaUpdateWrapper<>();
        clearWrapper.eq(Address::getUserId, userId).set(Address::getIsDefault, 0);
        this.update(clearWrapper);
        // 设置新默认
        LambdaUpdateWrapper<Address> setWrapper = new LambdaUpdateWrapper<>();
        setWrapper.eq(Address::getId, addressId).set(Address::getIsDefault, 1);
        return this.update(setWrapper);
    }

    @Override
    public AddressResponse getDefaultAddress(Long userId) {
        log.info("获取默认地址: userId={}", userId);
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId).eq(Address::getIsDefault, 1);
        return AddressResponse.fromEntity(this.getOne(wrapper));
    }
}
