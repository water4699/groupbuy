package com.groupbuy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.AddressRequest;
import com.groupbuy.dto.response.AddressResponse;
import com.groupbuy.entity.Address;
import java.util.List;

/**
 * 收货地址服务接口
 */
public interface AddressService extends IService<Address> {

    /** 新增地址 */
    AddressResponse addAddress(AddressRequest request);

    /** 修改地址 */
    AddressResponse updateAddress(Long id, AddressRequest request);

    /** 删除地址 */
    boolean deleteAddress(Long id);

    /** 查询用户地址列表 */
    List<AddressResponse> listByUserId(Long userId);

    /** 获取地址详情 */
    AddressResponse getAddressDetail(Long id);

    /** 设置默认地址 */
    boolean setDefault(Long userId, Long addressId);

    /** 获取用户默认地址 */
    AddressResponse getDefaultAddress(Long userId);
}
