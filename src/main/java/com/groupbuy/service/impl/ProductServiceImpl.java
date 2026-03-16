package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.ProductRequest;
import com.groupbuy.dto.response.ProductResponse;
import com.groupbuy.entity.Product;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.ProductMapper;
import com.groupbuy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductResponse createProduct(ProductRequest request) {
        log.info("创建商品: name={}", request.getName());
        // 构建商品实体
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setMainImage(request.getMainImage());
        product.setImages(request.getImages());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setGroupPrice(request.getGroupPrice());
        product.setStock(request.getStock());
        product.setSales(0);
        product.setUnit(request.getUnit());
        product.setStatus(0); // 默认下架状态
        product.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        product.setDeleted(0);
        // 保存商品
        this.save(product);
        log.info("商品创建成功: productId={}", product.getId());
        return ProductResponse.fromEntity(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.info("更新商品: productId={}", id);
        // 校验商品是否存在
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        // 更新商品信息
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setMainImage(request.getMainImage());
        product.setImages(request.getImages());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setGroupPrice(request.getGroupPrice());
        product.setStock(request.getStock());
        product.setUnit(request.getUnit());
        if (request.getSortOrder() != null) {
            product.setSortOrder(request.getSortOrder());
        }
        this.updateById(product);
        log.info("商品更新成功: productId={}", id);
        return ProductResponse.fromEntity(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Long id) {
        log.info("删除商品: productId={}", id);
        // 校验商品是否存在
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        // 执行逻辑删除
        boolean result = this.removeById(id);
        log.info("商品删除成功: productId={}", id);
        return result;
    }

    @Override
    public ProductResponse getProductDetail(Long id) {
        log.info("查询商品详情: productId={}", id);
        if (id == null) {
            throw new BusinessException(400, "商品ID不能为空");
        }
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return ProductResponse.fromEntity(product);
    }

    @Override
    public IPage<ProductResponse> listProducts(Integer pageNum, Integer pageSize,
                                               Long categoryId, String keyword, Integer status) {
        log.info("分页查询商品: pageNum={}, pageSize={}, categoryId={}, keyword={}, status={}",
                pageNum, pageSize, categoryId, keyword, status);
        // 构建分页参数
        Page<Product> page = new Page<>(pageNum, pageSize);
        // 构建查询条件
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getSortOrder).orderByDesc(Product::getCreateTime);
        // 执行分页查询
        IPage<Product> productPage = this.page(page, wrapper);
        // 转换为响应DTO
        return productPage.convert(ProductResponse::fromEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean putOnSale(Long id) {
        log.info("商品上架: productId={}", id);
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (product.getStock() == null || product.getStock() <= 0) {
            throw new BusinessException(400, "库存不足，无法上架");
        }
        product.setStatus(1);
        boolean result = this.updateById(product);
        log.info("商品上架成功: productId={}", id);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean putOffSale(Long id) {
        log.info("商品下架: productId={}", id);
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        product.setStatus(0);
        boolean result = this.updateById(product);
        log.info("商品下架成功: productId={}", id);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStock(Long id, Integer stock) {
        log.info("更新商品库存: productId={}, stock={}", id, stock);
        if (stock == null || stock < 0) {
            throw new BusinessException(400, "库存数量不能为负数");
        }
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        product.setStock(stock);
        boolean result = this.updateById(product);
        log.info("商品库存更新成功: productId={}", id);
        return result;
    }

    @Override
    public List<ProductResponse> getHotProducts(Integer limit) {
        log.info("查询热销商品: limit={}", limit);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1) // 只查询上架商品
               .orderByDesc(Product::getSales)
               .last("LIMIT " + (limit != null ? limit : 10));
        List<Product> products = this.list(wrapper);
        return products.stream()
                .map(ProductResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        log.info("查询分类商品: categoryId={}", categoryId);
        if (categoryId == null) {
            throw new BusinessException(400, "分类ID不能为空");
        }
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId)
               .eq(Product::getStatus, 1) // 只查询上架商品
               .orderByDesc(Product::getSortOrder)
               .orderByDesc(Product::getCreateTime);
        List<Product> products = this.list(wrapper);
        return products.stream()
                .map(ProductResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getLowStockProducts(Integer threshold) {
        log.info("查询低库存商品: threshold={}", threshold);
        int stockThreshold = threshold != null ? threshold : 10;
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(Product::getStock, stockThreshold)
               .eq(Product::getStatus, 1) // 只查询上架商品
               .orderByAsc(Product::getStock);
        List<Product> products = this.list(wrapper);
        return products.stream()
                .map(ProductResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
