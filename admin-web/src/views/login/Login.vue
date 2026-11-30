<template>
  <div class="login-wrap">
    <div class="login-card">
      <div class="login-title">{{ title }}</div>
      <div class="login-sub">管理员登录</div>

      <a-form layout="vertical" :model="form" ref="formRef" @finish="submit">
        <a-form-item label="账号名" name="username" :rules="[{ required: true, message: '请输入账号名' }]">
          <a-input v-model:value.trim="form.username" size="large" autocomplete="username" maxlength="50" />
        </a-form-item>
        <a-form-item label="密码" name="password" :rules="[{ required: true, message: '请输入密码' }]">
          <a-input-password v-model:value="form.password" size="large" autocomplete="current-password" />
        </a-form-item>

        <a-button type="primary" html-type="submit" block size="large" :loading="loading">
          登 录
        </a-button>
      </a-form>

      <div style="margin-top: 16px; text-align: center">
        <a @click="$router.push('/register')">没有账号？点击注册</a>
      </div>

      <div class="tip">
        本系统仅供授权管理员使用，若遇问题请联系系统维护人员。
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref  } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue/es/form'
import { authApi } from '@/api/auth'
import { useUserStore } from '@/store/user'

const title = import.meta.env.VITE_APP_TITLE || '智慧城市后台管理'
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ username: '', password: '' })

async function submit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await authApi.adminLogin(form)

    // adminLogin 返回 { token, adminInfo }，适配 userStore
    userStore.setAuth(res.token, {
      ...res.adminInfo
    })

    message.success('登录成功')
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } catch {
    form.password = ''
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="less">
.login-wrap {
  min-height: 100vh;
  background: linear-gradient(135deg, #1677ff 0%, #6a11cb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
}
.login-card {
  width: 420px;
  max-width: 100%;
  background: #fff;
  border-radius: 12px;
  padding: 32px 28px 24px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}
.login-title {
  font-size: 22px;
  font-weight: 600;
  text-align: center;
  color: #1677ff;
}
.login-sub {
  text-align: center;
  color: #888;
  margin-bottom: 24px;
}
.tip {
  margin-top: 16px;
  text-align: center;
  font-size: 12px;
  color: #999;
}
</style>
