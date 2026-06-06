package org.koko.mymalldemo1.EsProductRepository;

import org.koko.mymalldemo1.model.EsProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface EsProductRepository extends ElasticsearchRepository<EsProduct, Long> {
    Page<EsProduct>  findByNameOrSubTitleOrCategoryName(String name, String subTitle, String categoryName, Pageable pageable);
}
