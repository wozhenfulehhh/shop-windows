<template>
  <div>
    <div class="header">
      <div class="front-header">
        <a href="/front/home">
          <div class="front-header-left">
            <img src="@/assets/logo.svg" alt="">
            <div class="title">电商平台</div>
          </div>
        </a>

        <div class="front-header-center">
          <div @click="goPage(item.path)" class="menu-item" v-for="item in menuList" :key="item.text" :class="{'menu-item-active' : item.path === $route.path }">{{ item.text }}</div>
        </div>

        <div class="front-header-right">
          <div v-if="!user.username" class="front-header-right-button">
            <el-button type="primary" plain @click="$router.push('/login')">登录</el-button>
            <el-button type="success" plain @click="$router.push('/register')">注册</el-button>
          </div>
          <!-- 登录展示 -->
          <div v-else>
            <el-dropdown>
              <div class="front-header-dropdown">
                <img :src="user.avatar" alt="">
              </div>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item>
                  <div style="color: #333">{{user.name}}</div>
                </el-dropdown-item>
                <el-dropdown-item>
                  <!-- [修改] 按照要求，将顶盖这边的下拉菜单中的选项定向回 /front/person 页，与侧边栏方案的 Profile.vue 独立开来 -->
                  <a style="color: #333" href="/front/person"><div>个人信息</div></a>
                </el-dropdown-item>
                <el-dropdown-item>
                  <a style="color: #333" href="/front/collect"><div>我的收藏</div></a>
                </el-dropdown-item>
                <el-dropdown-item>
                  <a style="color: #333" href="/front/orders"><div>我的订单</div></a>
                </el-dropdown-item>
                <el-dropdown-item>
                  <!-- [新增功能：跳转到我的评价页面] 在前端的用户下拉导航菜单里进行指向 -->
                  <a style="color: #333" href="/front/comment"><div>我的评价</div></a>
                </el-dropdown-item>
                <el-dropdown-item>
                  <div @click="logout">退出</div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </div>
      </div>
    </div>

    <div class="main-body">
      <router-view ref="child" @update:user="updateUser" />
    </div>

    <!-- 挂载智能客服组件 -->
    <AiChatbot />

    <Footer />
  </div>
</template>

<script>

import Footer from "@/conponents/Footer.vue";
import AiChatbot from "@/conponents/AiChatbot.vue";

export default {
  name: "FrontLayout",
  components: {Footer, AiChatbot},
  data () {
    return {
      user: localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {},
      menuList: [
        {text: "首页", path: '/front/home'},
        {text: "全部商品", path: '/front/goods'},
        {text: "购物车", path: '/front/cart'},  // 毕业设计新增：购物车功能入口点
        {text: "我的订单", path: '/front/orders'},
        {text: "个人中心", path: '/front/profile'},
      ],
    }
  },
  created() {

  },
  methods: {
    goPage(path) {
      location.href = path;
    },
    updateUser() {
      this.user = JSON.parse(localStorage.getItem('user') || '{}')   // 重新获取下用户的最新信息
    },
    logout() {
      localStorage.removeItem("user");
      location.href = '/front/home'
    }
  }
}
</script>

<style scoped>
@import "@/assets/css/front.css";

</style>
