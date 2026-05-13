type OpenMapOptions = {
  latitude: number
  longitude: number
  name?: string
  address?: string
}

export const quickCallPhone = (phone?: string, emptyMsg = '暂无联系电话') => {
  if (!phone) {
    uni.showToast({ title: emptyMsg, icon: 'none' })
    return
  }

  // #ifdef H5
  if (typeof window !== 'undefined') {
    window.location.href = `tel:${phone}`
    return
  }
  // #endif

  uni.makePhoneCall({
    phoneNumber: phone,
    fail() {
      uni.showToast({ title: '当前环境不支持拨号', icon: 'none' })
    },
  })
}

export const openMapLocation = (options: OpenMapOptions) => {
  const latitude = Number(options.latitude)
  const longitude = Number(options.longitude)
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) {
    uni.showToast({ title: '无法定位导航点', icon: 'none' })
    return
  }

  // #ifdef H5
  const name = encodeURIComponent(options.name || '目的地')
  const address = encodeURIComponent(options.address || '')
  const mapUrl = `https://uri.amap.com/marker?position=${longitude},${latitude}&name=${name}&src=hanye-web&addr=${address}`
  if (typeof window !== 'undefined') {
    window.open(mapUrl, '_blank')
    return
  }
  // #endif

  uni.openLocation({
    latitude,
    longitude,
    name: options.name || '目的地',
    address: options.address || '',
  })
}
