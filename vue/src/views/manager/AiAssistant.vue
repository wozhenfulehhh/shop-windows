<template>
  <div style="padding: 20px;">
    <!-- Element UI 的基础布局：卡片组件 (el-card) -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover" style="border-radius: 8px;">
          
          <div slot="header" class="clearfix">
            <span style="font-weight: bold; font-size: 16px;">
              <i class="el-icon-magic-stick"></i> AI 一键商品文案助手
            </span>
          </div>
          
          <el-row :gutter="40">
            <!-- 左侧：用户表单区域 -->
            <el-col :span="10">
              <el-form label-position="top" :model="form">
                <el-form-item label="商品名称" required>
                  <el-input v-model="form.name" placeholder="例如：纯棉保暖秋衣套装"></el-input>
                </el-form-item>

                <el-form-item label="核心卖点 (特征/材质/适用场景)">
                  <el-input 
                    type="textarea" 
                    :rows="5" 
                    v-model="form.keywords" 
                    placeholder="例如：纯棉材质，吸汗透气，适合北方寒冷天气，修身显瘦。">
                  </el-input>
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" icon="el-icon-s-promotion" @click="generateCopy" :loading="loading">
                    {{ loading ? 'AI 正在激情创作中...' : '生成爆款文案' }}
                  </el-button>
                  <el-button @click="resetForm">重置清空</el-button>
                </el-form-item>
              </el-form>
            </el-col>

            <!-- 右侧：AI 结果回显展示区域 -->
            <el-col :span="14">
              <div style="font-weight: bold; margin-bottom: 10px; color: #606266;">
                <i class="el-icon-tickets"></i> AI 生成的结果文案：
              </div>
              
              <el-input 
                type="textarea" 
                :rows="18" 
                v-model="resultText" 
                placeholder="点击左侧生成按钮，AI 将为您展示高质量种草文案..."
                style="font-size: 15px; line-height: 1.6;">
              </el-input>

              <div style="margin-top: 15px; text-align: right;">
                <el-button type="success" plain icon="el-icon-document-copy" @click="copyText" v-if="resultText">
                  一键快速复制
                </el-button>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: "AiAssistant",
  data() {
    return {
      form: {
        name: '',
        keywords: ''
      },
      resultText: '',
      loading: false
    }
  },
  methods: {
    generateCopy() {
      if (!this.form.name) {
        this.$message.warning('小助手提示：必须要有商品名称才能开始创作哦~');
        return;
      }
      
      this.loading = true;
      this.resultText = '';
      
      this.$request.post('/ai/generate', this.form).then(res => {
        this.loading = false;
        if (res.code === '200') {
          this.resultText = res.data;
          this.$message.success('创作完毕！');
        } else {
          this.$message.error('生成失败：' + res.msg);
        }
      }).catch(err => {
        console.error(err);
        this.loading = false;
        this.$message.error('请求发生异常');
      });
    },
    
    resetForm() {
      this.form.name = '';
      this.form.keywords = '';
      this.resultText = '';
    },
    
    copyText() {
      if (!this.resultText) return;
      if (navigator.clipboard) {
        navigator.clipboard.writeText(this.resultText).then(() => {
          this.$message.success('已提取到剪贴板中！');
        }).catch(err => {
          this.$message.error('由于浏览器安全限制，复制受限，请手动复制');
        });
      } else {
         this.$message.warning('请手动选中复制');
      }
    }
  }
}
</script>

<style scoped>
::v-deep .el-textarea__inner {
  padding: 15px;
  background-color: #fafbfc;
  border: 1px solid #ebeef5;
}
</style>