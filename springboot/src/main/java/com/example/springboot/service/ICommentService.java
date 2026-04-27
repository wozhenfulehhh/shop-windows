package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.Comment;
import java.util.List;

public interface ICommentService {
    void save(Comment comment);
    void update(Comment comment); // 更新（回复评论，隐藏评论）
    void remove(Integer id);
    List<Comment> selectByGoodsId(Integer goodsId); // 顾客首页展示
    IPage<Comment> selectPage(Integer pageNum, Integer pageSize, String userName, String goodsName, Integer userId); // 后台管理分页及搜索
}