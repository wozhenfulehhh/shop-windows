<template>
  <div style="margin: 10px auto;min-height: 90vh;width: 70%">
    <!--顶部+搜索框-->
    <div style="display: flex;justify-content: space-between;align-items: center">
      <div>
        <h1 style="border-left: 5px solid #ff6700;padding-left: 7px;font-size: 22px;color:#303133;">热卖商品</h1>
      </div>
      <div>
        <input v-model='keyboard' type="text" placeholder="请输入搜索商品名称" class="search-input" @keyup.enter="loadGoods"/>
        <el-button class="search-button" @click="loadGoods">
          <i class="search-icon">🔍</i>
        </el-button>
      </div>
    </div>

    <!--分类按钮-->
    <div style="margin-top: 15px">
      <div class="type-group">
        <el-button type="primary" :class="{ 'type-selected': selectedCategoryId === 0 }" @click="handleAllClick">全部</el-button>
        <el-button type="primary" v-for="(category,index) in types" :key="index" :class="{ 'type-selected': selectedCategoryId === category.id }" @click="handleCategoryClick(category)">
          {{ category.name }}
        </el-button>
      </div>
    </div>
    <div>
      <el-row :gutter="20" v-if="goods.length > 0">
        <el-col :span="6" v-for="(item,index) in goods" :key="index" style="margin-top: 10px" >
          <el-card :body-style="{ padding: '0px' }" class="card-item">
            <img :src="item.cover" alt="" style="width: 100%;height: 200px" @click="goPage('/front/goodsDetail?id='+item.id)">
            <div style="padding: 10px" @click="goPage('/front/goodsDetail?id='+item.id)">
              <div style="margin-top: 3px;font-size: 13px">
                {{item.name}}
              </div>
              <div style="margin-top: 5px;font-size: 11px;color: #909399;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;">
                {{item.descr}}
              </div>
              <div style="display: flex;justify-content: space-between;align-items: center;margin-top: 10px">
                <div style="font-size: 20px;color: #FFA500;font-weight: 600">
                  ￥{{item.price}}
                </div>
                <div style="font-size:11px;color: #909399;">
                  累计热销：{{item.sales || 0}}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <div v-if="total > 0" style="margin-top: 20px; text-align: right;">
        <el-pagination
            @current-change="handleCurrentChange"
            :current-page="pageNum"
            :page-sizes="[8, 16, 32]"
            :page-size="pageSize"
            layout="total, prev, pager, next, jumper"
            :total="total"
            background
        ></el-pagination>
      </div>
    </div>

    <div v-if="goods.length == 0">
      <el-empty :image-size="300" :image="require('@/assets/empty.svg')" description="没有商品哟~"></el-empty>    </div>
  </div>
</template>

<script>
export default {
  name: "Goods",
  data(){
    return{
      types: [],
      selectedCategoryId: parseInt(this.$route.query.selectedCategoryId) || 0,
      total: 0,
      pageNum: 1,
      pageSize: 8,
      keyboard: '',
      goods: [],
    }
  },
  created() {
    this.loadType()
    this.loadGoods()
  },
  methods:{
    loadType(){
      this.$request.get('/type/selectAll').then(res => {
        this.types = res.data
      })
    },
    loadGoods(){
      console.log(this.$route.query.selectedCategoryId)
      this.$request.get("/goods/selectPage/type", {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          name: this.keyboard,
          typeId: this.selectedCategoryId
        }
      }).then(res => {
        this.goods = res.data?.records
        this.total = res.data?.total
      })
    },
    handleAllClick() {
      this.selectedCategoryId = 0;
      this.$router.replace({
        query: { ...this.$route.query, selectedCategoryId: 0 }
      })
      this.loadGoods()
    },
    handleCategoryClick(category) {
      this.selectedCategoryId = category.id;
      this.$router.replace({
        query: { ...this.$route.query, selectedCategoryId: category.id }
      })
      this.loadGoods()
    },
    handleCurrentChange(pageNum){
      this.pageNum = pageNum;
      this.loadGoods()
    },
    goPage(url){
      location.href =url
    }
  }
}
</script>

<style scoped>
.search-input {
  padding: 12px 20px;
  outline: none;
  border: 1px solid #e0e0e0;
  border-radius: 20px 0 0 20px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  font-size: 14px;
  width: 260px;
  transition: all 0.3s;
}

.search-input:focus {
  border-color: #ff6700;
  box-shadow: 0 4px 12px rgba(255, 103, 0, 0.2);
}

.search-button {
  padding: 12px 20px;
  background: #ff6700;
  color: white;
  border: none;
  border-radius: 0 20px 20px 0;
  box-shadow: 0 4px 10px rgba(255, 103, 0, 0.2);
  cursor: pointer;
  transition: all 0.3s;
}

.search-button:hover {
  background: #f25800;
  color: white;
}

/* 分类标签组容器 */
.type-group {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

/* 选中状态样式 */
.type-selected {
  background-color: #ff6700 !important;
  color: #fff !important;
  border-color: #ff6700 !important;
  box-shadow: 0 4px 10px rgba(255, 103, 0, 0.3);
}

/* 未选中状态 hover效果 */
.type-group .el-button--primary:not(.type-selected):hover {
  color: #ff6700 !important;
  border-color: #ff6700 !important;
  background-color: #fff !important;
}

/* 重置 ElementUI 主按钮默认样式 */
.type-group .el-button {
  background-color: #f5f5f5;
  border: 1px solid transparent;
  color: #606266;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 500;
  padding: 10px 20px;
}

.card-item {
  border-radius: 12px;
  transition: all 0.3s ease;
  border: none;
}

.card-item:hover {
  cursor: pointer;
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1) !important;
}

.card-item img {
  border-radius: 12px 12px 0 0;
  object-fit: cover;
  transition: opacity 0.3s ease;
}

.card-item:hover img {
  opacity: 0.9;
}
</style>