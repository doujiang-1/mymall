package org.koko.mymalldemo1.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.koko.mymalldemo1.EsProductRepository.EsProductRepository;
import org.koko.mymalldemo1.mapper.ProductMapper;
import org.koko.mymalldemo1.model.EsProduct;
import org.koko.mymalldemo1.model.Product;
import org.koko.mymalldemo1.service.EsProductService;
import org.koko.mymalldemo1.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private EsProductService esProductService;

    @Resource
    private EsProductRepository esProductRepository;

    @Override
    public Product createProduct(Product product) {
        product.setCreateTime(new Date());
        product.setUpdateTime(new Date());
        product.setDeleted(0);
        if (product.getStatus() == null) {
            product.setStatus("1"); // 默认上架
        }
        productMapper.insert(product);
        // 同步到 ES
        syncToEs(product);
        return product;
    }

    @Override
    public Product updateProduct(Product product) {
        product.setUpdateTime(new Date());
        productMapper.updateById(product);
        // 同步到 ES
        syncToEs(product);
        return product;
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productMapper.findById(id);
        if (product != null) {
            product.setDeleted(1);
            product.setUpdateTime(new Date());
            productMapper.updateById(product);
            // 从 ES 删除
            esProductService.deleteById(id);
        }
    }

    @Override
    public Product getProduct(Long id) {
        return productMapper.findById(id);
    }

    @Override
    public List<Product> listAll() {
        return productMapper.findAll();
    }

    @Override
    public IPage<Product> listAll(Integer pageNum, Integer pageSize) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0).orderByDesc("create_time");
        return productMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public IPage<Product> listOnSale(Integer pageNum, Integer pageSize) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0).eq("status", "1").orderByDesc("create_time");
        return productMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public void syncToEs(Product product) {
        EsProduct esProduct = new EsProduct();
        BeanUtils.copyProperties(product, esProduct);
        esProduct.setCreateTime(product.getCreateTime());
        esProductRepository.save(esProduct);
    }

    @Override
    public void syncAllToEs() {
        esProductService.importAll();
    }

    @Override
    public Page<EsProduct> searchEs(String keyword, Integer pageNum, Integer pageSize) {
        return esProductService.search(keyword, pageNum, pageSize);
    }
}