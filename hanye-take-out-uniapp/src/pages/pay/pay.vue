<template>
  <view class="pay_box">
    <view class="time" v-if="isExpired">订单已超时</view>
    <view class="time" v-else>
      支付剩余时间
      <uni-countdown
        color="#888"
        :show-day="false"
        :show-hour="false"
        :minute="countdownStore.showM"
        :second="countdownStore.showS"
      >
      </uni-countdown>
    </view>
    <view class="price">￥{{ orderAmount }}</view>
    <view class="shop">寒夜餐厅 - {{ orderNumber }}</view>
    <view class="wechat">
      <image class="pay" src="../../static/icon/pay.png" />
      微信支付
      <image class="choose" src="../../static/icon/choose.png" />
    </view>
    <view class="bottom">
      <button class="comfirm_btn" type="primary" :plain="true" @click="toSuccess()">确认支付</button>
    </view>
  </view>
</template>

<script lang="ts" setup>
import {payOrderAPI} from '@/api/order'
import {onLoad, onUnload} from '@dcloudio/uni-app'
import {useCountdownStore} from '@/stores/modules/countdown'
import {computed, ref} from 'vue'

const countdownStore = useCountdownStore()
const PAY_TIMEOUT_MS = 15 * 60 * 1000

const orderId = ref(0) // 订单id
const orderNumber = ref('') // 订单号
const orderAmount = ref(0) // 订单金额
const orderTimeMs = ref(0) // 订单时间戳
const paying = ref(false)

const isExpired = computed(() => countdownStore.showM <= 0 && countdownStore.showS <= 0)

const parseOrderTimeMs = (raw: unknown) => {
  if (!raw) {
    return Date.now()
  }
  const normalized = String(raw).replace(' ', 'T')
  const parsed = new Date(normalized).getTime()
  return Number.isNaN(parsed) ? Date.now() : parsed
}

const stopCountdown = () => {
  if (countdownStore.timer !== undefined) {
    clearInterval(countdownStore.timer)
    countdownStore.timer = undefined
  }
}

const refreshCountdown = () => {
  const remainingMs = orderTimeMs.value + PAY_TIMEOUT_MS - Date.now()
  if (remainingMs > 0) {
    const totalSec = Math.floor(remainingMs / 1000)
    countdownStore.showM = Math.floor(totalSec / 60)
    countdownStore.showS = totalSec % 60
    return
  }

  countdownStore.showM = 0
  countdownStore.showS = 0
  stopCountdown()
}

const startCountdown = () => {
  stopCountdown()
  refreshCountdown()
  if (!isExpired.value) {
    countdownStore.timer = setInterval(() => {
      refreshCountdown()
    }, 1000)
  }
}

onLoad(async (options: any) => {
  console.log('orderTime什么东西？', options)
  orderId.value = Number(options.orderId || 0)
  orderNumber.value = String(options.orderNumber || '')
  orderAmount.value = Number(options.orderAmount || 0)
  orderTimeMs.value = parseOrderTimeMs(options.orderTime)
  startCountdown()
})

onUnload(() => {
  stopCountdown()
})

// 支付成功
const toSuccess = async () => {
  if (paying.value) {
    return
  }
  if (isExpired.value) {
    uni.showToast({
      title: '订单已超时，请重新下单',
      icon: 'none',
    })
    uni.redirectTo({
      url: '/pages/orderDetail/orderDetail?orderId=' + orderId.value,
    })
    return
  }
  if (!orderNumber.value) {
    uni.showToast({
      title: '订单信息异常，请返回重试',
      icon: 'none',
    })
    return
  }
  paying.value = true
  try {
    console.log('支付成功')
    // 支付后修改订单状态（模拟支付，后端直接改为已支付）
    const payDTO = {
      orderNumber: orderNumber.value,
      payMethod: 1,
    }
    const res = await payOrderAPI(payDTO)
    if (res.code !== 0) {
      uni.showToast({
        title: res.msg || '支付失败，请重试',
        icon: 'none',
      })
      return
    }
    stopCountdown()
    uni.redirectTo({
      url:
        '/pages/submit/success?orderId=' +
        orderId.value +
        '&orderNumber=' +
        orderNumber.value +
        '&orderAmount=' +
        orderAmount.value +
        '&orderTime=' +
        orderTimeMs.value,
    })
  } catch (error: any) {
    uni.showToast({
      title: error?.msg || '支付失败，请稍后重试',
      icon: 'none',
    })
  } finally {
    paying.value = false
  }
}
</script>

<style lang="less" scoped>
.pay_box {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #333;
  .time {
    display: flex;
    margin-top: 100rpx;
    color: #888;
    font-size: 28rpx;
  }
  .price {
    font-size: 80rpx;
    font-weight: bold;
    margin-top: 20rpx;
  }
  .shop {
    display: flex;
    margin-top: 20rpx;
    font-size: 28rpx;
    color: #888;
  }
  .wechat {
    display: flex;
    width: 90%;
    height: 80rpx;
    line-height: 80rpx;
    background-color: #fff;
    border-radius: 10rpx;
    margin: 100rpx 20rpx;
    position: relative;
    .pay {
      width: 40rpx;
      height: 40rpx;
      padding: 20rpx;
    }
    .choose {
      position: absolute;
      width: 40rpx;
      height: 40rpx;
      top: 20rpx;
      right: 20rpx;
    }
  }
}

.bottom {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  .comfirm_btn {
    position: absolute;
    bottom: 30rpx;
    width: 600rpx;
    height: 80rpx;
    line-height: 80rpx;
    border-radius: 40rpx;
    background: #00aaff;
    border: none;
    color: #fff;
    font-size: 30rpx;
    text-align: center;
  }
}
</style>

<style>
page {
  background-color: #f8f8f8;
}
</style>
