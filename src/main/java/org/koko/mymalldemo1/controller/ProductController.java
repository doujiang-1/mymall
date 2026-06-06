package org.koko.mymalldemo1.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.koko.mymalldemo1.dto.ProductParam;
import org.koko.mymalldemo1.model.EsProduct;
import org.koko.mymalldemo1.model.Product;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "商品接口")
@RestController
public class ProductController {

    @Autowired
    private ProductService productService;

    // ==================== 用户端接口 ====================

    @GetMapping("/product/list")
    @ApiOperation("商品列表（用户端）")
    public Result<IPage<Product>> list(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize) {
        if (pageNum == null) pageNum = 0;
        if (pageSize == null) pageSize = 10;
        return Result.success(productService.listOnSale(pageNum, pageSize));
    }

    @GetMapping("/product/{id}")
    @ApiOperation("商品详情")
    public Result<Product> getProduct(@PathVariable Long id) {
        Product product = productService.getProduct(id);
        if (product == null || product.getDeleted() == 1) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/product/search")
    @ApiOperation("搜索商品（ES）")
    public Result<Page<EsProduct>> search(@RequestParam String keyword,
                                          @RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize) {
        if (pageNum == null) pageNum = 0;
        if (pageSize == null) pageSize = 10;
        org.springframework.data.domain.Page<EsProduct> result =
            productService.searchEs(keyword, pageNum, pageSize);
        return Result.success(result);
    }

    // ==================== 管理端接口 ====================

    @PostMapping("/admin/product/create")
    @ApiOperation("创建商品（管理员）")
    public Result<Product> create(@RequestBody ProductParam param) {
        Product product = new Product();
        BeanUtils.copyProperties(param, product);
        Product created = productService.createProduct(product);
        return Result.success(created);
    }

    @PostMapping("/admin/product/update")
    @ApiOperation("更新商品（管理员）")
    public Result<Product> update(@RequestBody ProductParam param) {
        Product product = new Product();
        BeanUtils.copyProperties(param, product);
        Product updated = productService.updateProduct(product);
        return Result.success(updated);
    }

    @DeleteMapping("/admin/product/delete/{id}")
    @ApiOperation("删除商品（管理员）")
    public Result<String> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success("删除成功");
    }

    @GetMapping("/admin/product/list")
    @ApiOperation("商品列表（管理员）")
    public Result<IPage<Product>> adminList(@RequestParam(required = false) Integer pageNum,
                                            @RequestParam(required = false) Integer pageSize) {
        if (pageNum == null) pageNum = 0;
        if (pageSize == null) pageSize = 10;
        return Result.success(productService.listAll(pageNum, pageSize));
    }

    @PostMapping("/admin/product/syncEs")
    @ApiOperation("同步所有商品到ES")
    public Result<String> syncToEs() {
        productService.syncAllToEs();
        return Result.success("同步成功");
    }
}