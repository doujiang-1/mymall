package org.koko.mymalldemo1.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.koko.mymalldemo1.model.EsProduct;
import org.springframework.data.domain.Page;

public interface EsProductService extends IService<EsProduct> {
    int importAll();
    void deleteById(Long id);
    Page<EsProduct> search(String keyword, Integer pageNum, Integer pageSize);
}
