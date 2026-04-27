package com.example.springboot.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Notice;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.NoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * AI Tool Configuration
 * 让大模型(LLM)可以通过定义好的Function查询电商数据库。这是另一种变相而精确的“RAG”(Retrieval-Augmented Generation) 方案，不需要使用复杂的向量数据库。
 */
@Slf4j
@Configuration
public class AiToolConfig {

    private final GoodsMapper goodsMapper;
    private final NoticeMapper noticeMapper;

    public AiToolConfig(GoodsMapper goodsMapper, NoticeMapper noticeMapper) {
        this.goodsMapper = goodsMapper;
        this.noticeMapper = noticeMapper;
    }

    /**
     * 商品搜索工具 (大模型用)的入参定义
     */
    public record GoodsSearchRequest(String keyword) {}

    /**
     * 让 AI 根据关键词搜索业务数据库里的商品信息
     */
    @Bean
    @Description("根据关键词、特征描述去搜索商城的商品集合。当你需要回答用户推荐什么商品、某个商品的价格/详情时，调用这个函数。它会返回名称或描述匹配的商品。")
    public Function<GoodsSearchRequest, List<Goods>> searchGoods() {
        return request -> {
            log.info("AI调用了商品搜索工具 (searchGoods)，关键词为: {}", request.keyword());
            QueryWrapper<Goods> wrapper = new QueryWrapper<>();
            if (request.keyword() != null && !request.keyword().isBlank()) {
                wrapper.like("name", request.keyword())
                        .or()
                        .like("descr", request.keyword());
            }
            wrapper.eq("state", "上架");
            wrapper.last("limit 10"); // 最多返回前10条数据，防止把整个库发给AI超过Token限制

            // 为了缩小发给大模型的内容体积(Token)，可以手动映射并忽略冗长的字段
            List<Goods> results = goodsMapper.selectList(wrapper);
            return results.stream().peek(g -> {
                g.setContent(null); // content（可能包含大量富文本HTML）太长，大模型不需要这部分细节，只需name, descr, price
                g.setCover(null); // 图片链接也不必每次返回浪费token
            }).collect(Collectors.toList());
        };
    }

    /**
     * 无需入参的简单请求对象
     */
    public record EmptyRequest() {}

    /**
     * 让 AI 获取系统的公告、退款退换货规则等 (商城通告)
     */
    @Bean
    @Description("获取电商平台当前的所有通告、规则(如退换货政策、促销公告)等信息。当用户询问商城的常见规则时调用。")
    public Function<EmptyRequest, List<Notice>> getStoreNotices() {
        return request -> {
            log.info("AI调用了通告查询工具 (getStoreNotices)");
            QueryWrapper<Notice> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("time").last("limit 5");
            return noticeMapper.selectList(wrapper);
        };
    }

    /**
     * 获取热销/高销量产品
     */
    @Bean
    @Description("当用户不知道买什么，需要推荐店里的爆款或热销商品时调用。它将根据销量返回最畅销的几个商品。")
    public Function<EmptyRequest, List<Goods>> getTopSalesGoods() {
        return request -> {
            log.info("AI调用了热销排行工具 (getTopSalesGoods)");
            QueryWrapper<Goods> wrapper = new QueryWrapper<>();
            wrapper.eq("state", "上架");
            wrapper.orderByDesc("sales");
            wrapper.last("limit 5");
            
            return goodsMapper.selectList(wrapper).stream().peek(g -> {
                g.setContent(null); 
                g.setCover(null); 
            }).collect(Collectors.toList());
        };
    }
}
