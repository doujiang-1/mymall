package org.koko.mymalldemo1.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.koko.mymalldemo1.EsProductRepository.EsProductRepository;
import org.koko.mymalldemo1.mapper.EsProductMapper;
import org.koko.mymalldemo1.model.EsProduct;
import org.koko.mymalldemo1.service.EsProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EsProductServiceImpl extends ServiceImpl<EsProductMapper, EsProduct> implements EsProductService {

    @Autowired
    private EsProductMapper esProductMapper;

    @Autowired
    private EsProductRepository esProductRepository;

    @Override
    public int importAll() {
        List<EsProduct> esProductList = esProductMapper.getAllEsProductList();
        esProductRepository.saveAll(esProductList);
        return esProductList.size();
    }

    @Override
    public void deleteById(Long id) {
        esProductRepository.deleteById(id);
    }

    @Override
    public Page<EsProduct> search(String keyword, Integer pageNum, Integer pageSize) {
        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNum);
        return esProductRepository.findByNameOrSubTitleOrCategoryName(keyword, keyword, keyword, pageable);
    }
}
