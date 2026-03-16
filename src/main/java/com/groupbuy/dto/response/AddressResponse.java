package com.groupbuy.dto.response;

import com.groupbuy.entity.Address;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 收货地址响应DTO
 */
@Data
public class AddressResponse {

    private Long id;
    private Long userId;
    private String receiverName;
    private String receiverPhone;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private String fullAddress;
    private Boolean isDefault;
    private LocalDateTime createTime;

    public static AddressResponse fromEntity(Address address) {
        if (address == null) return null;
        AddressResponse r = new AddressResponse();
        r.setId(address.getId());
        r.setUserId(address.getUserId());
        r.setReceiverName(address.getReceiverName());
        r.setReceiverPhone(address.getReceiverPhone());
        r.setProvince(address.getProvince());
        r.setCity(address.getCity());
        r.setDistrict(address.getDistrict());
        r.setDetailAddress(address.getDetailAddress());
        r.setFullAddress(buildFullAddress(address));
        r.setIsDefault(address.getIsDefault() != null && address.getIsDefault() == 1);
        r.setCreateTime(address.getCreateTime());
        return r;
    }

    private static String buildFullAddress(Address a) {
        StringBuilder sb = new StringBuilder();
        if (a.getProvince() != null) sb.append(a.getProvince());
        if (a.getCity() != null) sb.append(a.getCity());
        if (a.getDistrict() != null) sb.append(a.getDistrict());
        if (a.getDetailAddress() != null) sb.append(a.getDetailAddress());
        return sb.toString();
    }
}
