<template>
  <div class="homeContainer">
    <div class="carousel-margin">
      <div class="categories-sidebar">
        <!-- 修改了这行：带上了分类的 ID 以便跳转到商品页时自动选中对应分类 -->
        <div v-for="(item,index) in types" :key="index" class="type-item" @click="goPage('/front/goods?selectedCategoryId=' + item.id)">
          <span>{{item.name}}</span>
          <i class="el-icon-arrow-right"></i>
        </div>
      </div>
      <div style="flex: 8; position: relative;">
        <el-carousel height="440px" :interval="5000" trigger="click">
          <el-carousel-item v-for="item in carousels" :key="item.id">
            <!-- 修改了这行：把原来的跳转所有的商品页，改成了通过轮播图绑定的 goodsId 跳转某一件商品的详情 -->
            <img :src="item.cover" class="carousel-img"  @click="goPage('/front/goodsDetail?id=' + item.goodsId)" style="cursor: pointer; object-fit: cover;">
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <div style="margin-top: 40px">
      <div style="display: flex;justify-content: space-between;align-items: center; margin-bottom: 20px;">
        <div style="display: flex; align-items: center;">
          <div style="width: 5px; height: 20px; background-color: #ff6700; margin-right: 10px; border-radius: 2px;"></div>
          <h1 style="color:#333; font-size: 22px; font-weight: 600; margin: 0;">新品上架</h1>
        </div>
        <div>
          <el-link href="/front/goods" :underline="false" style="font-size: 14px; color: #777;">查看更多 >></el-link>
        </div>
      </div>
      <div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="(item,index) in timeGoods" :key="index" style="margin-bottom: 20px">
            <el-card :body-style="{ padding: '0px' }" class="product-card" @click.native="goPage('/front/goodsDetail?id=' + item.id)">
              <div class="img-wrapper">
                <img :src="item.cover" alt="" class="card-img">
              </div>
              <div style="padding: 16px">
                <div style="font-size: 15px; color: #333; font-weight: 500; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 1; overflow: hidden; height: 20px;">
                  {{item.name}}
                </div>
                <div style="margin-top: 8px;font-size: 12px;color: #999;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;">
                  {{item.descr}}
                </div>
                <div style="display: flex;justify-content: space-between;align-items: flex-end;margin-top: 15px">
                  <div style="font-size: 22px;color: #ff6700;font-weight: 700">
                    <span style="font-size: 14px; margin-right: 2px;">￥</span>{{item.price}}
                  </div>
                  <div style="font-size:12px;color: #999;">
                    已售 {{item.sales || 0}} 件
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>

    <div style="margin-top: 40px">
      <div style="display: flex;justify-content: space-between;align-items: center; margin-bottom: 20px;">
        <div style="display: flex; align-items: center;">
          <div style="width: 5px; height: 20px; background-color: #ff6700; margin-right: 10px; border-radius: 2px;"></div>
          <h1 style="color:#333; font-size: 22px; font-weight: 600; margin: 0;">热销商品</h1>
        </div>
        <div>
          <el-link href="/front/goods" :underline="false" style="font-size: 14px; color: #777;">查看更多 >></el-link>
        </div>
      </div>
      <div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="(item,index) in salesGoods" :key="index" style="margin-bottom: 20px">
            <el-card :body-style="{ padding: '0px' }" class="product-card" @click.native="goPage('/front/goodsDetail?id=' + item.id)">
              <div class="img-wrapper">
                <img :src="item.cover" alt="" class="card-img">
              </div>
              <div style="padding: 16px">
                <div style="font-size: 15px; color: #333; font-weight: 500; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 1; overflow: hidden; height: 20px;">
                  {{item.name}}
                </div>
                <div style="margin-top: 8px;font-size: 12px;color: #999;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;">
                  {{item.descr}}
                </div>
                <div style="display: flex;justify-content: space-between;align-items: flex-end;margin-top: 15px">
                  <div style="font-size: 22px;color: #ff6700;font-weight: 700">
                    <span style="font-size: 14px; margin-right: 2px;">￥</span>{{item.price}}
                  </div>
                  <div style="font-size:12px;color: #999;">
                    已售 {{item.sales || 0}} 件
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>

    <div style="margin-top: 40px">
      <div style="display: flex;justify-content: space-between;align-items: center; margin-bottom: 20px;">
        <div style="display: flex; align-items: center;">
          <div style="width: 5px; height: 20px; background-color: #ff6700; margin-right: 10px; border-radius: 2px;"></div>
          <h1 style="color:#333; font-size: 22px; font-weight: 600; margin: 0;">推荐商品</h1>
        </div>
        <div>
          <el-link href="/front/goods" :underline="false" style="font-size: 14px; color: #777;">查看更多 >></el-link>
        </div>
      </div>
      <div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="(item,index) in recommendGoods.slice(0, 4)" :key="index" style="margin-bottom: 20px">
            <el-card :body-style="{ padding: '0px' }" class="product-card" @click.native="goPage('/front/goodsDetail?id=' + item.id)">
              <div class="img-wrapper">
                <img :src="item.cover" alt="" class="card-img">
              </div>
              <div style="padding: 16px">
                <div style="font-size: 15px; color: #333; font-weight: 500; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 1; overflow: hidden; height: 20px;">
                  {{item.name}}
                </div>
                <div style="margin-top: 8px;font-size: 12px;color: #999;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;">
                  {{item.descr}}
                </div>
                <div style="display: flex;justify-content: space-between;align-items: flex-end;margin-top: 15px">
                  <div style="font-size: 22px;color: #ff6700;font-weight: 700">
                    <span style="font-size: 14px; margin-right: 2px;">￥</span>{{item.price}}
                  </div>
                  <div style="font-size:12px;color: #999;">
                    已售 {{item.sales || 0}} 件
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Home',
  data() {
    return {
      carousels: [],
      types: [],
      timeGoods: [],
      salesGoods: [],
      recommendGoods: []
    }
  },
  created() {
    this.loadType()
    this.loadCarousel()
    this.loadTimeGoods()
    this.loadSaleGoods()
    this.loadRecommend()
  },
  methods: {
    loadRecommend() {
      this.$request.get('/goods/recommend').then(res => {
        if (res.code === '200') {
          this.recommendGoods = res.data || [];
        }
      });
    },
    loadCarousel(){
      this.$request.get('/carousel/selectAll').then(res => {
        this.carousels = res.data
      })
    },
    loadType(){
      this.$request.get('/type/selectAll').then(res => {
        this.types = res.data
      })
    },
    loadTimeGoods(){
      this.$request.get('/goods/times').then(res => {
        this.timeGoods = res.data
      })
    },
    loadSaleGoods(){
      this.$request.get('/goods/sales').then(res => {
        this.salesGoods = res.data
      })
    },
    goPage(url){
      location.href = url
    }
  }
}
</script>

<style scoped>
.homeContainer{
  width: 70%;
  margin: 0 auto;
  min-height: 90vh;
  padding-bottom: 40px;
}

.carousel-margin{
  margin: 20px 0;
  display: flex;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08); /* 悬浮阴影 */
  background: #fff;
}

.categories-sidebar {
  flex: 2;
  background-color: #2b2b2b; /* 更具现代感的深色 */
  height: 440px;
  display: flex;
  flex-direction: column;
  padding: 10px 0;
}

.carousel-img{
  width: 100%;
  height: 100%;
}

.type-item{
  padding: 0 24px;
  margin: 2px 0;
  height: 40px;
  line-height: 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
}

.type-item:hover{
  background-color: #ff6700;
  padding-left: 30px; /* 悬停时的小动画：向右小幅移动 */
}

/* 产品卡片现代样式 */
.product-card {
  border-radius: 8px; 
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04) !important;
}

.product-card:hover{
  cursor: pointer;
  transform: translateY(-5px); /* 悬浮上移 */
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12) !important;
}

.img-wrapper {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.card-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .card-img {
  transform: scale(1.05); /* 图片悬停放大缩小特效 */
}
</style>