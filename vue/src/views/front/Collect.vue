<template>
  <div style="margin: 10px auto;min-height: 90vh;width: 70%">
    <!--顶部+搜索框-->
    <div style="display: flex;justify-content: space-between;align-items: center">
      <div>
        <h1 style="border-left: 5px solid #ff6700;padding-left: 7px;font-size: 22px;color:#303133;">我的收藏</h1>
      </div>
      <!-- 新增：搜索框，支持通过商品名称进行本地检索 -->
      <div style="width: 300px;">
        <el-input 
          placeholder="请输入商品名称搜索收藏..." 
          v-model="searchText" 
          clearable 
          prefix-icon="el-icon-search"
          @input="currentPage = 1"> <!-- 每次输入搜索条件时，重置分页到第一页 -->
        </el-input>
      </div>
    </div>

    <div>
      <!-- 修改：将原本遍历全部 collects 改为遍历计算属性 displayCollects，只有当前页的数据 -->
      <!-- 修复布局错乱：为 el-row 添加 display: flex; flex-wrap: wrap; 避免内部浮动由于商品名称长短不一导致卡住下一行的卡片 -->
      <el-row :gutter="20" v-if="displayCollects.length > 0" style="display: flex; flex-wrap: wrap;">
        <el-col :span="6" v-for="(item,index) in displayCollects" :key="index" style="margin-top: 10px; margin-bottom: 10px;">
          <!-- 修复卡片高度不一：给 card-item 增加一个统一样式，或者把名字单行截断 -->
          <el-card :body-style="{ padding: '0px', height: '100%' }" class="card-item" style="height: 100%; display: flex; flex-direction: column;">
            <img :src="item.goods.cover" alt="" style="width: 100%;height: 200px; object-fit: cover;" @click="goPage('/front/goodsDetail?id=' + item.goodsId)">
            <div style="padding: 10px; flex: 1; display: flex; flex-direction: column; justify-content: space-between;" >
              <div>
                <!-- 修复名称过长导致折行撑开卡片：加上单行溢出省略号隐藏 -->
                <div style="margin-top: 3px;font-size: 13px;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;" @click="goPage('/front/goodsDetail?id=' + item.goodsId)" :title="item.goods.name">
                  {{item.goods.name}}
                </div>
                <div style="margin-top: 5px;font-size: 11px;color: #909399;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;" @click="goPage('/front/goodsDetail?id=' + item.goodsId)" :title="item.goods.descr">
                  {{item.goods.descr}}
                </div>
              </div>
              <div style="display: flex;justify-content: space-between;align-items: center;margin-top: 10px">
                <div style="font-size: 20px;color: #FFA500;font-weight: 600">
                  ￥{{item.goods.price}}
                </div>

                <div>
                  <el-button type="text" style="color: orangered" @click="del(item)">取消收藏</el-button>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 新增：收藏商品的底部分页组件，避免商品过多把页面无限拉长 -->
    <div style="margin-top: 30px; text-align: center" v-if="totalItems > 0">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="totalItems"
        @current-change="handleCurrentChange">
      </el-pagination>
    </div>

    <!-- 修改为根据 displayCollects 数组判断是否为空，当搜索不到商品时也能展示友好提示 -->
    <div v-if="displayCollects.length == 0">
      <el-empty :image-size="300" :image="require('@/assets/empty.svg')" description="没有找到对应的收藏商品哟~"></el-empty>
    </div>
  </div>
</template>

<script>
export default {
  name: "Goods",
  data(){
    return{
      allCollects: [], // 修改：用于一次性存放接口返回的全部收藏数据
      searchText: '',  // 新增：绑定到顶部输入框的搜索文本
      currentPage: 1,  // 新增：当前的分页页码，默认为第一页
      pageSize: 8,     // 新增：每页展示8条收藏数据（因为栅格Span=6是一行四个，刚好排满2行）
    }
  },
  computed: {
    // 新增：计算属性 displayCollects 动态计算要展示给用户看的数据片段
    displayCollects() {
      // 1. 根据顶部的搜索框进行关键字本地动态搜索过滤
      let filtered = this.allCollects;
      if (this.searchText) {
        filtered = filtered.filter(item => 
          item.goods && item.goods.name && item.goods.name.toLowerCase().includes(this.searchText.toLowerCase())
        );
      }
      // 2. 根据分页器当前所在页数字，截取对应的数据
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return filtered.slice(start, end);
    },
    // 新增：计算属性 totalItems 给分页器使用，告诉分页条下面一共有多少条数据
    totalItems() {
      let filtered = this.allCollects;
      if (this.searchText) {
        filtered = filtered.filter(item => 
          item.goods && item.goods.name && item.goods.name.toLowerCase().includes(this.searchText.toLowerCase())
        );
      }
      return filtered.length;
    }
  },
  created() {
    this.loadCollect()
  },
  methods:{
    // 新增：当用户点击下方分页条页码时触发，更新当前页码数据
    handleCurrentChange(val) {
      this.currentPage = val;
    },
    loadCollect(){
      this.$request.get('/collect/myCollect').then(res => {
        // 修改：拿到服务器返回的所有收藏列表，存入 allCollects 而不是 collects
        this.allCollects = res.data;
      })
    },
    goPage(url){
      location.href = url
    },
    del(row){
      this.$request.delete('/collect/delete?id=' + row.id).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '已取消收藏', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
        this.loadCollect()
      })
    }
  }
}
</script>

<style scoped>
.card-item:hover{
  cursor: pointer;
  transform: scale(1.03);
}
</style>