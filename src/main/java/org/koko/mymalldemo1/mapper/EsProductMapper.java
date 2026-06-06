package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.koko.mymalldemo1.model.EsProduct;

import java.util.List;

@Mapper
public interface EsProductMapper extends BaseMapper<EsProduct> {

    List<EsProduct> getAllEsProductList();
}
