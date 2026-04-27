package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.Comment;
import com.example.springboot.service.ICommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品评价接口控制器模块
 * 用于处理前端针对商品评价模块发起的 HTTP 请求
 * 本模块的所有接口都映射在 /comment 路径下
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    // 自动注入商品评价的业务操作类实例
    @Autowired
    private ICommentService commentService;

    /**
     * 新增一条商品评价的接口
     * 接收前端传递的 JSON 格式的评价数据并保存到数据库中
     * 
     * @param comment 包含商品 ID、评价内容和评分的实体对象
     * @return Result 返回统一响应的结果对象
     */
    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        commentService.save(comment);
        return Result.success();
    }

    /**
     * 删除指定评价的接口（支持后台管理员管理非法评论或用户自行删除）
     *
     * @param id 需要删除的评价主键 ID
     * @return Result
     */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id) {
        commentService.remove(id);
        return Result.success();
    }

    /**
     * 管理员进行更新、回复或者隐藏商品评论操作的接口
     *
     * @param comment 被更新的评价对象数据（包含主键和要修改的回复/状态）
     * @return Result 返回统一响应的结果对象
     */
    @PutMapping("/update")
    public Result update(@RequestBody Comment comment) {
        commentService.update(comment);
        return Result.success();
    }

    /**
     * 查询指定商品的所有评价信息并按时间倒序
     * 
     * @param goodsId 目标商品的 ID
     * @return 包含该商品所有评价数据的结果体
     */
    @GetMapping("/selectByGoodsId")
    public Result selectByGoodsId(@RequestParam Integer goodsId) {
        return Result.success(commentService.selectByGoodsId(goodsId));
    }

    /**
     * 评价表列表展现的分页搜索查询业务接口，供管理后台进行复杂的综合过滤
     * 
     * @param pageNum 当前前端处于显示的是哪一页数据（偏移量）
     * @param pageSize 当前一页限定展现多少条分页条数数据
     * @param userName 按发表该评论的用户名称进行在后台搜索
     * @param goodsName 按发表该评论对应的商品名称进行条件搜索
     * @return 携带分页与记录集的分页包对象
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(required = false) String userName,
                             @RequestParam(required = false) String goodsName,
                             @RequestParam(required = false) Integer userId) {
        // 调用 Service 层中的关联分页逻辑与搜索的方法，并封装到了 Result 的 data 的体里面回显在后台渲染表格组件
        return Result.success(commentService.selectPage(pageNum, pageSize, userName, goodsName, userId));
    }
}