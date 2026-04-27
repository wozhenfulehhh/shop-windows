<template>
  <!-- [修改] 优化整体布局排版，采用居中且带阴影圆角的卡片，使得独立页面视觉效果更现代更美观 -->
  <div style="display: flex; justify-content: center; padding: 40px 20px; background-color: #f5f7fa; min-height: 80vh;">
    <el-card style="width: 50%; min-width: 500px; box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05); border-radius: 12px; border: none; padding: 20px;">
      <div slot="header" style="font-size: 18px; font-weight: bold; text-align: center;">个人资料</div>

      <el-form :model="user" label-width="90px" style="padding: 0 40px;">
        <div style="margin: 15px; text-align: center">
          <el-upload
              class="avatar-uploader"
              :action="$baseUrl + '/file/upload'"
              :headers="{ token: user.token }"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
          >
            <img v-if="user.avatar" :src="user.avatar" class="avatar" style="width: 80px; height: 80px; border-radius: 50%; object-fit: cover; border: 1px solid #ebeef5;" />
            <i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px; color: #8c939d; line-height: 80px; text-align: center; border: 1px dashed #d9d9d9; border-radius: 50%; width: 80px; height: 80px; display: inline-block;"></i>
          </el-upload>
          <div style="font-size: 12px; color: #999; margin-top: 10px;">点击图片修改头像</div>
        </div>

        <el-form-item label="用户名" prop="username">
          <el-input v-model="user.username" placeholder="用户名" disabled />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="user.name" placeholder="请输入您的真实姓名" />
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="user.phone" placeholder="请输入常用联系电话" />
        </el-form-item>
        <el-form-item label="邮箱地址" prop="email">
          <el-input v-model="user.email" placeholder="请输入电子邮箱" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="user.sex">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input v-model="user.age" placeholder="例如：22" />
        </el-form-item>
        <el-form-item label="居住地址" prop="address">
          <el-input type="textarea" :rows="2" v-model="user.address" placeholder="请输入长期联系地址" />
        </el-form-item>
        <el-form-item label="个人介绍" prop="infos">
          <el-input type="textarea" :rows="3" v-model="user.infos" placeholder="随便写点什么介绍一下自己吧" />
        </el-form-item>
        <el-form-item label="账户余额" prop="account">
          <span style="font-size: 20px; font-weight: bold; color: #E6A23C; margin-right: 15px;">￥ {{ user.account || '0.00' }}</span>
          <el-button type="text" @click="handleOpen" icon="el-icon-coin">余额充值</el-button>
        </el-form-item>
        
        <div style="text-align: center; margin-top: 30px;">
          <el-button type="primary" size="medium" @click="update" style="width: 120px;">保存信息</el-button>
          <el-button type="success" size="medium" @click="$router.push('/front/password')" style="width: 120px;">修改密码</el-button>
        </div>
      </el-form>
    </el-card>

    <el-dialog title="账户充值" :visible.sync="dialogFormVisible" width="400px" :close-on-click-modal="false" custom-class="recharge-dialog">
      <el-form label-width="80px" :model="user" ref="ruleForm">
        <el-form-item prop="account" label="充值金额">
          <el-input-number v-model="account" :min="1" :max="10000" label="金额" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item prop="type" label="支付方式">
          <el-radio-group v-model="type" size="small">
            <el-radio-button label="微信支付"></el-radio-button>
            <el-radio-button label="支付宝支付"></el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确认充值</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Person",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      dialogFormVisible: false,
      account: 0,
      type: '微信支付'
    }
  },
  created() {
    this.loadUser()
  },
  methods: {
    loadUser(){
      if (typeof this.user.name === 'undefined'){
        this.$notify.warning({title: '成功', message: '请登录', showClose: false, duration: 2000});
        this.$router.push('/login')
        return;
      }
      this.$request.get('/user/selectById/'+ this.user.id).then(res => {
        if (res.code === '200') {
          let token = this.user.token;
          this.user = res.data;
          this.user.token = token;
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    update() {
      this.$request.put('/user/update', this.user).then(res => {
        if (res.code === '200') {
          this.$message.success('保存成功')
          localStorage.setItem('user', JSON.stringify(this.user))
          this.$emit('update:user', this.user)
        } else {
          this.$notify.error({title: '错误', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    // [修改] 修复了原本这里 this.form.avatar 的引用报错问题，修正为 this.user.avatar
    handleAvatarSuccess(response) {
      if (response.code === '200') {
        this.user.avatar = response.data;
      } else {
        this.$message.error('上传失败');
      }
    },
    handleOpen(){
      this.dialogFormVisible = true
    },
    save() {
      this.user.account = Number(this.user.account) + Number(this.account)
      this.$request.put('/user/update', this.user).then(res => {
        if (res.code === '200') {
          this.$notify.success({title: '成功', message: '充值成功', showClose: false, duration: 2000});
          this.dialogFormVisible = false
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
  }
}
</script>

<style scoped>
.form-container {
  display: flex;
  justify-content: center;
  padding: 10px;
  box-sizing: border-box;
}

.form-card {
  width: 30%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  transition: box-shadow 0.3s ease;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background-color: #fff;
}

.form-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.user-form {
  padding: 20px 30px;
}

.avatar-section {
  text-align: center;
  margin: 20px 0;
}

:deep(.el-form-item__label) {
  font-weight: bold;
  color: #333;
}

:deep(.avatar-uploader .el-upload) {
  border: 1px dashed #d9d9d9;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  border-radius: 50%;
  width: 78px;
  height: 78px;
  display: inline-block;
  line-height: 178px;
  text-align: center;
  transition: border-color 0.3s;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
  border-radius: 50%;
  background-color: #f8f8f8;
}

/* 已上传头像样式 */
.avatar {
  width: 78px;
  height: 78px;
  display: block;
  border-radius: 50%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.avatar:hover {
  transform: scale(1.05);
}

.form-actions {
  text-align: center;
  margin-top: 30px;
}

.form-actions .el-button {
  margin: 0 10px;
  min-width: 100px;
}

.custom-recharge-btn {
  background-color: #edbf37 !important;
  border-color: #edbf37 !important;
}

.custom-recharge-btn:hover {
  background-color: #f4d782 !important;
  border-color: #edbf37 !important;
}
</style>
