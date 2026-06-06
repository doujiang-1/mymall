package org.koko.mymalldemo1.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.koko.mymalldemo1.model.EsProduct;
import org.koko.mymalldemo1.model.Product;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    Product createProduct(Product product);

    Product updateProduct(Product product);

    void deleteProduct(Long id);

    Product getProduct(Long id);

    List<Product> listAll();

    IPage<Product> listOnSale(Integer pageNum, Integer pageSize);

    IPage<Product> listAll(Integer pageNum, Integer pageSize);

    void syncToEs(Product product);

    void syncAllToEs();

    Page<EsProduct> searchEs(String keyword, Integer pageNum, Integer pageSize);
}