<template>
  <div class="login-wrap">
    <div class="login-card">
      <div class="login-title">{{ title }}</div>
      <div class="login-sub">管理员注册</div>

      <a-form layout="vertical" :model="form" ref="formRef" @finish="submit">
        <a-form-item label="账号名" name="username" :rules="[{ required: true, message: '请输入账号名' }]">
          <a-input v-model:value.trim="form.username" size="large" autocomplete="username" maxlength="50" />
        </a-form-item>
        <a-form-item label="密码" name="password" :rules="[{ required: true, min: 8, max: 64, message: '请输入8至64位密码' }]">
          <a-input-password v-model:value="form.password" size="large" autocomplete="new-password" />
        </a-form-item>

        <a-form-item
          label="手机号"
          name="phone"
          :rules="[
            { required: true, message: '请输入手机号' },
            { pattern: /^1\d{10}$/, message: '请输入正确的手机号' }
          ]"
        >
          <a-input v-model:value="form.phone" size="large" placeholder="请输入手机号" maxlength="11" />
        </a-form-item>

        <a-form-item
          label="图形验证码"
          name="captcha"
          :rules="[{ required: true, message: '请输入验证码' }, { validator: validateCaptcha }]"
        >
          <div style="display: flex; gap: 10px; align-items: center">
            <a-input
              v-model:value="form.captcha"
              size="large"
              placeholder="请输入右侧验证码"
              maxlength="6"
              style="flex: 1"
            />
            <canvas
              ref="captchaCanvas"
              :width="captchaWidth"
              :height="captchaHeight"
              style="cursor: pointer; border-radius: 6px; flex-shrink: 0; border: 1px solid #d9d9d9"
              title="点击刷新验证码"
              @click="refreshCaptcha"
            />
          </div>
          <div style="font-size: 12px; color: #999; margin-top: 4px">
            看不清？<a style="color: #667eea" @click="refreshCaptcha">点击刷新</a>
          </div>
        </a-form-item>

        <a-form-item
          label="昵称"
          name="nickname"
          :rules="[{ required: true, message: '请输入昵称' }]"
        >
          <a-input v-model:value="form.nickname" size="large" placeholder="请输入昵称" />
        </a-form-item>

        <a-form-item label="真实姓名">
          <a-input v-model:value="form.realName" size="large" placeholder="请输入真实姓名（可选）" />
        </a-form-item>

        <a-button type="primary" html-type="submit" block size="large" :loading="loading">
          注 册
        </a-button>
      </a-form>

      <div style="margin-top: 16px; text-align: center">
        <a @click="$router.push('/login')">已有账号？返回登录</a>
      </div>

      <div class="tip">
        注册后请联系系统管理员开通管理权限。
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import type { FormInstance, RuleObject } from 'ant-design-vue/es/form'
import { authApi } from '@/api/auth'

const title = import.meta.env.VITE_APP_TITLE || '智慧城市后台管理'
const router = useRouter()

const loading = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ username: '', password: '', phone: '', captcha: '', nickname: '', realName: '' })

// ==================== 图形验证码 ====================

const captchaCanvas = ref<HTMLCanvasElement | null>(null)
const captchaWidth = 120
const captchaHeight = 42
let captchaText = ''

const CHARS = 'ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789'

function randomInt(min: number, max: number) {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

function randomColor(min: number, max: number) {
  return `rgb(${randomInt(min, max)},${randomInt(min, max)},${randomInt(min, max)})`
}

function drawCaptcha() {
  const canvas = captchaCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return
  const w = captchaWidth
  const h = captchaHeight

  ctx.fillStyle = '#f0f4ff'
  ctx.fillRect(0, 0, w, h)

  for (let i = 0; i < 60; i++) {
    ctx.strokeStyle = randomColor(180, 230)
    ctx.beginPath()
    const x = randomInt(0, w)
    const y = randomInt(0, h)
    ctx.moveTo(x, y)
    ctx.lineTo(x + 1, y + 1)
    ctx.stroke()
  }

  captchaText = ''
  for (let i = 0; i < 5; i++) {
    captchaText += CHARS[Math.floor(Math.random() * CHARS.length)]
  }

  for (let i = 0; i < captchaText.length; i++) {
    const fontSize = randomInt(22, 28)
    ctx.font = `bold ${fontSize}px Arial, sans-serif`
    ctx.fillStyle = randomColor(20, 130)
    ctx.save()
    ctx.translate(14 + i * 20, h / 2 + fontSize / 3)
    ctx.rotate((randomInt(-20, 20) * Math.PI) / 180)
    ctx.fillText(captchaText[i], 0, 0)
    ctx.restore()
  }

  for (let i = 0; i < 4; i++) {
    ctx.strokeStyle = randomColor(80, 180)
    ctx.lineWidth = 1.2
    ctx.beginPath()
    ctx.moveTo(randomInt(0, w / 2), randomInt(0, h))
    ctx.lineTo(randomInt(w / 2, w), randomInt(0, h))
    ctx.stroke()
  }
}

function refreshCaptcha() {
  form.captcha = ''
  nextTick(drawCaptcha)
}

function validateCaptcha(_rule: RuleObject, value: string) {
  if (!value) return Promise.reject('请输入验证码')
  if (value.toLowerCase() !== captchaText.toLowerCase()) {
    return Promise.reject('验证码不正确')
  }
  return Promise.resolve()
}

onMounted(() => nextTick(drawCaptcha))

// ==================== 注册提交 ====================

async function submit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await authApi.adminRegister({
      username: form.username,
      password: form.password,
      phone: form.phone,
      nickname: form.nickname,
      realName: form.realName || undefined
    })
    message.success('注册申请已提交！请等待超级管理员审批后再登录')
    setTimeout(() => router.push('/login'), 2000)
  } catch {
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="less">
.login-wrap {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  color: #667eea;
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
