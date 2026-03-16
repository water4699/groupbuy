package com.groupbuy.controller;

import com.groupbuy.common.Result;
import com.groupbuy.dto.request.AddressRequest;
import com.groupbuy.dto.response.AddressResponse;
import com.groupbuy.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

/**
 * 收货地址控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /** 新增地址 */
    @PostMapping
    public Result<AddressResponse> add(@Valid @RequestBody AddressRequest request) {
        log.info("新增地址: userId={}", request.getUserId());
        return Result.success("添加成功", addressService.addAddress(request));
    }

    /** 修改地址 */
    @PutMapping("/{id}")
    public Result<AddressResponse> update(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        log.info("修改地址: id={}", id);
        return Result.success("修改成功", addressService.updateAddress(id, request));
    }

    /** 删除地址 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除地址: id={}", id);
        addressService.deleteAddress(id);
        return Result.success("删除成功", null);
    }

    /** 查询用户地址列表 */
    @GetMapping
    public Result<List<AddressResponse>> list(@RequestParam Long userId) {
        log.info("查询地址列表: userId={}", userId);
        return Result.success(addressService.listByUserId(userId));
    }

    /** 获取地址详情 */
    @GetMapping("/{id}")
    public Result<AddressResponse> detail(@PathVariable Long id) {
        return Result.success(addressService.getAddressDetail(id));
    }

    /** 设置默认地址 */
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@RequestParam Long userId, @PathVariable Long id) {
        log.info("设置默认地址: userId={}, addressId={}", userId, id);
        addressService.setDefault(userId, id);
        return Result.success("设置成功", null);
    }

    /** 获取默认地址 */
    @GetMapping("/default")
    public Result<AddressResponse> getDefault(@RequestParam Long userId) {
        return Result.success(addressService.getDefaultAddress(userId));
    }
}
