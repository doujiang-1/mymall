package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.koko.mymalldemo1.model.Product;

import java.util.List;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Select("SELECT * FROM pms_product WHERE deleted = 0")
    List<Product> findAll();

    @Select("SELECT * FROM pms_product WHERE id = #{id} AND deleted = 0")
    Product findById(Long id);

    @Select("SELECT * FROM pms_product WHERE deleted = 0 AND status = '1'")
    List<Product> findOnSale();

    @Update("UPDATE pms_product SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int decrementStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}