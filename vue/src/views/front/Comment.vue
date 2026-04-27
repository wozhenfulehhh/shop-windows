<template>
  <div style="width: 70%; padding: 20px; min-height: 80vh; margin: 10px auto">
    <!-- 我的评价页面区域头部标题 -->
    <div style="display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #eaeaea; padding-bottom: 10px; margin-bottom: 20px;">
      <h2 style="color: #333; font-weight: normal; font-size: 20px; margin: 0;">我的评价</h2>
      <!-- 毕设新增：根据商品名称搜索评论的功能 -->
      <div style="display: flex; align-items: center; gap: 10px;">
        <el-input size="small" v-model="searchGoodsName" placeholder="输入商品名称搜索评价..." clearable style="width: 250px;">
          <i slot="prefix" class="el-input__icon el-icon-search"></i>
        </el-input>
        <el-button type="primary" size="small" @click="load">搜索</el-button>
      </div>
    </div>

    <!-- 毕设修改：将原有的卡片展示修改为可下拉折叠的面板展示 (el-collapse) -->
    <div v-if="tableData.length > 0">
      <el-collapse v-model="activeNames" accordion style="border: 1px solid #ebeef5; border-radius: 8px; overflow: hidden;">
        <el-collapse-item v-for="item in tableData" :key="item.id" :name="item.id">
          <!-- 自定义折叠面板的标题部分 -->
          <template slot="title">
            <div style="display: flex; align-items: center; width: 100%; padding: 0 15px;">
              <span style="font-size: 16px; font-weight: bold; color: #409EFF; cursor: pointer; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" @click.stop="$router.push('/front/goodsDetail?id=' + item.goodsId)">
                {{ item.goodsName }}
              </span>
              <el-rate v-model="item.rate" disabled show-score text-color="#ff9900" score-template="{value}" style="margin: 0 20px;"></el-rate>
              <span style="color: #999; font-size: 12px; margin-right: 15px;">{{ item.time }}</span>
            </div>
          </template>
          
          <!-- 折叠面板展开后的内容部分 -->
          <div style="padding: 15px 30px; background-color: #fafafa; border-top: 1px solid #ebeef5;">
            <!-- 评论的具体文本描述 -->
            <div style="color: #606266; font-size: 14px; line-height: 1.6;">
              {{ item.content }}
            </div>

            <!-- 若商家回复过，显示商家的回复 -->
            <div v-if="item.reply" style="margin-top: 15px; padding: 12px; background-color: #fff; border-left: 4px solid #ff6700; border-radius: 2px; color: #666; font-size: 13px; box-shadow: 0 2px 4px rgba(0,0,0,0.05);">
              <strong style="color: #ff6700;">商家回复：</strong>{{ item.reply }}
            </div>

            <!-- 操作按钮 -->
            <div style="text-align: right; margin-top: 15px;">
              <el-button type="danger" size="mini" plain icon="el-icon-delete" @click="del(item.id)">删除评价</el-button>
            </div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>

    <!-- 当目前库内还没有该买家的评价记录时的占位空状态提示层 -->
    <div v-else style="text-align: center; padding: 50px 0;">
      <el-empty description="暂无相关评价记录，快去商品页写点心得吧~"></el-empty>
    </div>

    <!-- 前端专用的分页翻页功能 -->
    <div style="margin-top: 30px; text-align: center" v-if="total > 0">
      <el-pagination
          background
          layout="prev, pager, next"
          :current-page="pageNum"
          :page-size="pageSize"
          @current-change="handleCurrentChange"
          :total="total">
      </el-pagination>
    </div>

    <!-- 毕设新增：猜你喜欢（商品推荐）模块，直接复用Cart.vue的实现保证视觉风格统一 -->
    <div style="margin-top: 50px;">
      <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px; border-left: 5px solid #ff6700; padding-left: 10px;">
        猜你喜欢 
        <span style="font-size: 12px; font-weight: normal; color: #999; margin-left: 10px;">为您精选推荐的优质商品</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in recommendGoods.slice(0, 4)" :key="item.id" style="margin-bottom: 20px;">
          <el-card shadow="hover" style="cursor: pointer; padding: 0" :body-style="{ padding: '15px' }" @click.native="$router.push('/front/goodsDetail?id=' + item.id)">
            <el-image 
              :src="item.cover" 
              style="width: 100%; height: 220px; display: block; border-radius: 4px;" 
              fit="cover">
              <div slot="error" class="image-slot" style="height: 100%; display: flex; justify-content: center; align-items: center; background: #f5f7fa; color: #909399;">
                <i class="el-icon-picture-outline" style="font-size: 40px;"></i>
              </div>
            </el-image>
            <div style="margin-top: 15px;">
              <div style="font-size: 16px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">{{ item.name }}</div>
              <div style="margin-top: 10px; display: flex; justify-content: space-between; align-items: center;">
                <span style="color: red; font-size: 18px; font-weight: bold;">￥{{ item.price }}</span>
                <span style="color: #999; font-size: 13px;">已售 {{ item.sales || 0 }}件</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

  </div>
</template>

<script>
export default {
  name: "FrontComment",
  data() {
    return {
      tableData: [], // 绑定卡片循环列表的数据源
      pageNum: 1,    // 默认展示1这一页
      pageSize: 5,   // 前端每页限制为展示 5 条评论避免刷屏
      total: 0,
      user: JSON.parse(localStorage.getItem('user') || '{}'), // 持有在本地浏览器的用户信息
      
      // ================= 毕设新增状态变量 =================
      searchGoodsName: '', // 用于绑定搜索栏的商品名称关键字
      activeNames: [], // Element UI 折叠面板绑定的展开项数组，默认可空
      recommendGoods: [] // 存放后端的商品推荐数据
    }
  },
  created() {
    this.load() // 组件创建时拉取评论数据
    this.loadRecommend() // 毕设新增：加载推荐商品数据
  },
  methods: {
    /**
     * 毕设新增：从后端接口获取推荐的商品数据，复用推荐算法接口
     */
    loadRecommend() {
      this.$request.get('/goods/recommend').then(res => {
        if (res.code === '200') {
          this.recommendGoods = res.data || [];
        }
      });
    },

    /**
     * 加载个人的评价的方法。重点是传过去用户唯一标志：this.user.id 以让后端仅供过滤
     * 毕设修改：在这里加入了 goodsName 字段支持商品名字的模糊查询筛选
     */
    load() {
      if (!this.user.id) {
         this.$message.warning("请先登录！")
         return
      }

      this.$request.get('/comment/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          userId: this.user.id, // 强制绑定只拿这名用户的私有数据
          goodsName: this.searchGoodsName // 毕设新增：将搜索框内的商品名传给后端
        }
      }).then(res => {
        if (res.code === '200') {
          this.tableData = res.data.records
          this.total = res.data.total
        }
      })
    },

    /**
     * 允许登录者操作误评论的删除
     */
    del(id) {
      this.$confirm('确定要删除您的这条评价吗？', '确认', {type: "warning"}).then(() => {
        this.$request.delete('/comment/delete?id=' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('删除成功')
            this.load()
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    
    /**
     * 翻页动作事件处理
     */
    handleCurrentChange(pageNum) {
       this.pageNum = pageNum;
       this.load()
    }
  }
}
</script>

<style scoped>
/* 毕设新增：修改折叠面板的默认样式以更贴合前台视觉体验 */
::v-deep .el-collapse {
  border-top: none;
  border-bottom: none;
}
::v-deep .el-collapse-item__header {
  font-size: 15px;
  background-color: #fff;
  border-bottom: 1px solid #ebeef5;
  transition: background-color 0.3s;
}
::v-deep .el-collapse-item__header:hover {
  background-color: #f5f7fa;
}
::v-deep .el-collapse-item__wrap {
  border-bottom: none;
}

/* 商品推荐占位图样式 */
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}
</style>
