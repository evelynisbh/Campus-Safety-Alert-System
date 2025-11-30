<template>
  <el-dialog
    v-model="dialogVisible"
    title="发布新帖"
    width="800px"
    :before-close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入帖子标题" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="form.category" placeholder="请选择分类">
          <el-option 
            v-for="category in categories" 
            :key="category.value" 
            :label="category.name" 
            :value="category.value" 
          />
        </el-select>
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="10"
          placeholder="请输入帖子内容"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          发布
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({
  visible: {
    type: Boolean,
    required: true
  }
})

const emit = defineEmits(['update:visible', 'success'])

const dialogVisible = ref(props.visible)
const loading = ref(false)
const formRef = ref(null)
const form = ref({
  title: '',
  category: '',
  content: ''
})

// 从localStorage加载分类数据
const categories = ref([
  { name: '安全知识', value: 'security' },
  { name: '案例分析', value: 'case' },
  { name: '安全讨论', value: 'discussion' }
])

// 加载分类数据
const loadCategories = () => {
  const storedCategories = localStorage.getItem('forumCategories')
  if (storedCategories) {
    try {
      categories.value = JSON.parse(storedCategories)
    } catch (error) {
      console.error('解析分类数据失败:', error)
    }
  }
}

const rules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, message: '内容不能少于 10 个字符', trigger: 'blur' }
  ]
}

const handleClose = () => {
  emit('update:visible', false)
  form.value = {
    title: '',
    category: '',
    content: ''
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    const response = await request({
      url: '/api/forum/posts',
      method: 'post',
      data: {
        title: form.value.title,
        content: form.value.content,
        category: form.value.category,
        status: 'active', // 修改为与后端一致的状态值
        viewCount: 0,
        likeCount: 0,
        commentCount: 0
      }
    })

    if (response.code === 200) {
      ElMessage.success('发布成功')
      handleClose()
      emit('success')
    } else {
      throw new Error(response.message || '发布失败')
    }
  } catch (error) {
    console.error('发布失败:', error)
    if (error.response?.status === 401) {
      ElMessage.error('请先登录')
    } else {
      ElMessage.error(error.response?.data?.message || '发布失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

// 监听visible属性变化
watch(() => props.visible, (val) => {
  dialogVisible.value = val
  if (val) {
    // 对话框打开时重新加载分类数据
    loadCategories()
  }
})

// 监听对话框关闭
watch(dialogVisible, (val) => {
  emit('update:visible', val)
})

// 组件挂载时加载分类数据
onMounted(() => {
  loadCategories()
})
</script>

<style lang="scss" scoped>
:deep(.el-dialog) {
  border-radius: 8px;
  overflow: hidden;

  .el-dialog__header {
    margin: 0;
    padding: 16px 20px;
    border-bottom: 1px solid #e4e7ed;
    background: #f5f7fa;
  }

  .el-dialog__body {
    padding: 20px;
  }

  .el-dialog__footer {
    padding: 12px 20px;
    border-top: 1px solid #e4e7ed;
    background: #f5f7fa;
  }
}
</style> 