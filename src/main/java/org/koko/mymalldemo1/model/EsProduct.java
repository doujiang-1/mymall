package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Elasticsearch 商品实体
 * 用于商品搜索，将商品数据存储在 ES 中实现高效搜索
 */
@Data
@Document(indexName = "pms_product")  // ES 索引名，类比 MySQL 的表名
@TableName("pms_product")
public class EsProduct implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID - 主键
     * @Id 表示这是 ES 文档的主键ID
     */
    @Id
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商品名称
     * @Field(type = FieldType.Text) 文本类型，支持分词搜索
     * analyzer = "ik_max_word" 使用 IK 分词器，支持中文分词
     * 例如搜索"苹果手机"可以匹配到"苹果"和"手机"相关商品
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String name;

    /**
     * 商品编号
     * @Field(type = FieldType.Keyword) 关键字类型，不支持分词
     * 精确匹配，用于精确查找某个商品
     */
    @Field(type = FieldType.Keyword)
    private String productSn;

    /**
     * 商品副标题
     * 同样支持中文分词搜索
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String subTitle;

    /**
     * 商品详细描述
     * 支持中文分词搜索
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String description;

    /**
     * 商品分类名称
     * Keyword 类型，用于分类筛选
     */
    @Field(type = FieldType.Keyword)
    private String categoryName;

    /**
     * 品牌名称
     * Keyword 类型，用于品牌筛选
     */
    @Field(type = FieldType.Keyword)
    private String brandName;

    /**
     * 商品价格
     * @Field(type = FieldType.Double) 数值类型
     * 支持价格范围筛选（如 100-500 元）
     */
    @Field(type = FieldType.Double)
    private BigDecimal price;

    /**
     * 商品库存数量
     * @Field(type = FieldType.Integer) 整数类型
     * 支持库存数量筛选
     */
    @Field(type = FieldType.Integer)
    private Integer stock;

    /**
     * 商品主图地址
     * Keyword 类型，存储图片 URL
     */
    @Field(type = FieldType.Keyword)
    private String pic;

    /**
     * 商品销量
     * @Field(type = FieldType.Integer) 整数类型
     * 支持按销量排序
     */
    @Field(type = FieldType.Integer)
    private Integer sale;

    /**
     * 商品状态
     * Keyword 类型，值如 "0"(下架) / "1"(上架)
     * 用于筛选上架商品
     */
    @Field(type = FieldType.Keyword)
    private String status;

    /**
     * 商品创建时间
     * @Field(type = FieldType.Date) 日期类型
     * 支持按时间排序
     */
    @Field(type = FieldType.Date)
    private Date createTime;
}