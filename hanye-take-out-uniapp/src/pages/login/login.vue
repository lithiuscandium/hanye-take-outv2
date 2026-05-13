<template>
  <view class="viewport">
    <view class="logo">
      <image src="@/static/images/login.png"></image>
    </view>
    <view class="login">
      <view class="role_switch">
        <view
          class="role_item"
          :class="{ active: loginRole === 'USER' }"
          @tap="switchRole('USER')"
        >用户登录</view>
        <view
          class="role_item"
          :class="{ active: loginRole === 'RIDER' }"
          @tap="switchRole('RIDER')"
        >骑手登录</view>
      </view>
      <!-- #ifdef H5 -->
      <view class="h5_form">
        <input
          class="h5_input"
          type="number"
          maxlength="11"
          v-model="h5Phone"
          placeholder="请输入手机号"
        />
        <input
          class="h5_input"
          type="password"
          v-model="h5Password"
          placeholder="请输入密码（6-32位）"
        />
        <input
          class="h5_input"
          v-if="authMode === 'REGISTER'"
          v-model="h5Name"
          :placeholder="loginRole === 'RIDER' ? '请输入骑手昵称（可选）' : '请输入用户昵称（可选）'"
        />
      </view>
      <button class="button" @tap="login">{{ authMode === 'REGISTER' ? '注册并登录' : '账号登录' }}</button>
      <view class="extra">
        <view class="caption">
          <text>{{ authMode === 'REGISTER' ? '已有账号？' : '还没有账号？' }}</text>
        </view>
        <view class="options">
          <button class="small_btn" @tap="toggleAuthMode">{{ authMode === 'REGISTER' ? '去登录' : '去注册' }}</button>
        </view>
      </view>
      <!-- #endif -->

      <!-- #ifndef H5 -->
      <view class="rider_picker" v-if="loginRole === 'RIDER'">
        <text class="picker_label">骑手身份</text>
        <picker mode="selector" :range="riderOptions" range-key="label" :value="selectedRiderIndex" @change="onRiderChange">
          <view class="picker_value">{{ selectedRiderLabel }}</view>
        </picker>
        <input
          v-if="selectedRiderNeedBind"
          class="bind_input"
          type="text"
          :password="true"
          v-model="bindCode"
          placeholder="首次登录请输入绑定码（示例：RIDER0001）"
        />
      </view>
      <button class="button" @tap="login">微信快捷登录</button>
      <view class="extra">
        <view class="caption">
          <text>其他登录方式</text>
        </view>
        <view class="options">
          <button class="small_btn" @tap="tips">模拟快捷登录</button>
        </view>
      </view>
      <!-- #endif -->
      <view class="tips">登录/注册即视为你同意《服务条款》和《寒夜外卖隐私协议》</view>
    </view>
  </view>
</template>

<script lang="ts" setup>
import { h5RoleLoginAPI, h5RoleRegisterAPI, roleLoginAPI } from '@/api/login'
import { onLoad, onShow } from '@dcloudio/uni-app'
import {useUserStore} from '@/stores/modules/user'
import type {LoginResult} from '@/types/user'
import { computed, ref } from 'vue'
import { getRiderLoginOptionsAPI } from '@/api/rider'
import type { RiderOption } from '@/types/rider'

// 先调用wx.login()，获取 code 登录凭证
let code = ''
const loginRole = ref<'USER' | 'RIDER'>('USER')
const riderOptions = ref<Array<RiderOption & { label: string }>>([])
const selectedRiderIndex = ref(0)
const bindCode = ref('')
const authMode = ref<'LOGIN' | 'REGISTER'>('LOGIN')
const h5Phone = ref('')
const h5Password = ref('')
const h5Name = ref('')

const selectedRider = computed(() => riderOptions.value[selectedRiderIndex.value])
const selectedRiderLabel = computed(() => selectedRider.value?.label || '暂无可选骑手')
const selectedRiderNeedBind = computed(() => loginRole.value === 'RIDER' && Number(selectedRider.value?.needBind || 0) === 1)

const loadRiderOptions = async () => {
  const res = await getRiderLoginOptionsAPI()
  if (res.code !== 0 || !Array.isArray(res.data)) {
    riderOptions.value = []
    return
  }
  riderOptions.value = res.data
    .slice()
    .sort((a, b) => {
      const onlineCmp = Number(b.online || 0) - Number(a.online || 0)
      if (onlineCmp !== 0) {
        return onlineCmp
      }
      return Number(a.riderId || 0) - Number(b.riderId || 0)
    })
    .map((item) => ({
      ...item,
      label: `${item.online === 1 ? '● ' : ''}${item.riderName}（${item.online === 1 ? '在线' : '离线'}${item.needBind === 1 ? '｜需绑定' : ''}）`,
    }))
}

onLoad(async () => {
  // #ifdef MP-WEIXIN
  const res = await wx.login()
  code = res.code
  // #endif

  // #ifndef H5
  await loadRiderOptions()
  // #endif
})

onShow(async () => {
  // #ifndef H5
  await loadRiderOptions()
  // #endif
})
// 再携带code发送登录请求
// 获取用户手机号码
const login = async () => {
  try {
    // #ifdef H5
    const phone = h5Phone.value.trim()
    const password = h5Password.value.trim()
    if (!/^1\d{10}$/.test(phone)) {
      uni.showToast({
        title: '请输入正确的11位手机号',
        icon: 'none',
      })
      return
    }
    if (!password || password.length < 6 || password.length > 32) {
      uni.showToast({
        title: '密码长度需在6-32位',
        icon: 'none',
      })
      return
    }
    const payload = {
      role: loginRole.value,
      phone,
      password,
      name: h5Name.value.trim() || undefined,
    }
    const res = authMode.value === 'REGISTER'
      ? await h5RoleRegisterAPI(payload)
      : await h5RoleLoginAPI(payload)
    if (res.code !== 0 || !res.data || !res.data.token || !res.data.id) {
      uni.showToast({
        title: res.msg || (authMode.value === 'REGISTER' ? '注册失败' : '登录失败'),
        icon: 'none',
      })
      return
    }
    loginSuccess({
      ...res.data,
      role: (res.data.role as 'USER' | 'RIDER') || loginRole.value,
    })
    return
    // #endif

    // #ifndef H5
    console.log('login')
    if (!code) {
      uni.showToast({
        title: '登录凭证为空，请重试',
        icon: 'none',
      })
      return
    }
    if (loginRole.value === 'RIDER' && !selectedRider.value?.riderId) {
      uni.showToast({
        title: '请先选择骑手',
        icon: 'none',
      })
      return
    }
    if (selectedRiderNeedBind.value && !bindCode.value.trim()) {
      uni.showToast({
        title: '首次登录需要输入绑定码',
        icon: 'none',
      })
      return
    }
    // 登录请求
    const res = await roleLoginAPI({
      code,
      role: loginRole.value,
      riderId: selectedRider.value?.riderId,
      bindCode: selectedRiderNeedBind.value ? bindCode.value.trim() : undefined,
    })
    console.log(res)
    // 登录失败时不再继续执行成功分支
    if (res.code !== 0 || !res.data || !res.data.token || !res.data.id) {
      uni.showToast({
        title: res.msg || '登录失败',
        icon: 'none',
      })
      return
    }
    // 成功提示
    loginSuccess({
      ...res.data,
      role: (res.data.role as 'USER' | 'RIDER') || loginRole.value,
    })
    // #endif
  } catch (e) {
    uni.showToast({
      title: '登录异常，请稍后再试',
      icon: 'none',
    })
  }
}

const loginSuccess = (profile: LoginResult) => {
  // 保存会员信息
  const userStore = useUserStore()
  userStore.setProfile(profile)
  // 成功提示
  uni.showToast({icon: 'success', title: '登录成功'})
  setTimeout(() => {
    if (profile.role === 'RIDER') {
      uni.reLaunch({url: '/pages/rider/rider'})
      return
    }
    // 优先回到触发登录的原页面
    const redirectUrl = uni.getStorageSync('login_redirect_url') as string
    if (redirectUrl && redirectUrl !== '/pages/login/login') {
      uni.removeStorageSync('login_redirect_url')
      if (redirectUrl === '/pages/index/index' || redirectUrl === '/pages/my/my') {
        uni.switchTab({url: redirectUrl})
      } else {
        uni.reLaunch({url: redirectUrl})
      }
      return
    }
    // 默认跳到“我的”
    uni.switchTab({url: '/pages/my/my'})
  }, 500)
}

const switchRole = (role: 'USER' | 'RIDER') => {
  loginRole.value = role
  bindCode.value = ''
  h5Name.value = ''
  // #ifndef H5
  if (role === 'RIDER') {
    loadRiderOptions()
  }
  // #endif
}

const toggleAuthMode = () => {
  authMode.value = authMode.value === 'LOGIN' ? 'REGISTER' : 'LOGIN'
}

const onRiderChange = (event: any) => {
  selectedRiderIndex.value = Number(event.detail.value || 0)
  bindCode.value = ''
}

const tips = async () => {
  // #ifdef H5
  await login()
  // #endif

  // #ifndef H5
  // 小程序提示
  uni.showToast({
    title: '司辰，直接微信快捷登录就好哦~',
    icon: 'none',
  })
  // #endif
}
</script>

<style lang="less" scoped>
page {
  height: 100%;
}

.viewport {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20rpx 40rpx;
}

.logo {
  flex: 1;
  text-align: center;

  image {
    width: 220rpx;
    height: 220rpx;
    margin-top: 15vh;
  }
}

.login {
  display: flex;
  flex-direction: column;
  height: 60vh;
  padding: 40rpx 20rpx 20rpx;

  .input {
    width: 100%;
    height: 80rpx;
    font-size: 28rpx;
    border-radius: 72rpx;
    border: 1px solid #ddd;
    padding-left: 30rpx;
    margin-bottom: 20rpx;
  }

  .button {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 80rpx;
    font-size: 28rpx;
    border-radius: 72rpx;
    background-color: #22ccff;
    color: #fff;
  }

  .role_switch {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 24rpx;
    gap: 16rpx;
    .role_item {
      width: 220rpx;
      text-align: center;
      padding: 16rpx 0;
      border-radius: 40rpx;
      border: 1rpx solid #22ccff;
      color: #22ccff;
      font-size: 26rpx;
      &.active {
        background-color: #22ccff;
        color: #fff;
      }
    }
  }

  .rider_picker {
    margin-bottom: 20rpx;
    .picker_label {
      font-size: 24rpx;
      color: #666;
      margin-bottom: 8rpx;
      display: block;
    }
    .picker_value {
      border: 1rpx solid #d9d9d9;
      border-radius: 14rpx;
      padding: 18rpx 22rpx;
      color: #333;
      font-size: 26rpx;
      background-color: #fff;
    }
    .bind_input {
      margin-top: 12rpx;
      border: 1rpx solid #d9d9d9;
      border-radius: 14rpx;
      padding: 18rpx 22rpx;
      color: #333;
      font-size: 26rpx;
      background-color: #fff;
    }
  }

  .h5_form {
    margin-bottom: 20rpx;
    display: flex;
    flex-direction: column;
    gap: 14rpx;
    .h5_input {
      border: 1rpx solid #d9d9d9;
      border-radius: 14rpx;
      padding: 18rpx 22rpx;
      color: #333;
      font-size: 26rpx;
      background-color: #fff;
    }
  }

  .extra {
    flex: 1;
    padding: 70rpx 70rpx 0;

    .caption {
      width: 440rpx;
      line-height: 1;
      border-top: 1rpx solid #ddd;
      font-size: 26rpx;
      color: #999;
      position: relative;

      text {
        transform: translate(-40%);
        background-color: #fff;
        position: absolute;
        top: -12rpx;
        left: 50%;
      }
    }

    .options {
      display: flex;
      justify-content: center;
      align-items: center;
      margin-top: 70rpx;

      button {
        padding: 0;
        background-color: transparent;
      }
      .small_btn {
        width: 300rpx;
        height: 80rpx;
        font-size: 28rpx;
        border-radius: 72rpx;
        color: #22ccff;
        border: #22ccff solid 1rpx;
      }
    }
  }
}

.tips {
  position: absolute;
  bottom: 80rpx;
  left: 20rpx;
  right: 20rpx;
  font-size: 22rpx;
  color: #999;
  text-align: center;
}
</style>
