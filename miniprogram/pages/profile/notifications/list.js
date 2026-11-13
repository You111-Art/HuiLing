const http = require('../../../utils/request')
Page({
 data: { items: [], loading: false, error: false, last: false, page: 0 },
 onShow() {
  this.load(true)
  clearInterval(this.refreshTimer)
  this.refreshTimer = setInterval(() => {
   if (this.data.page === 0) this.load(true)
  }, 15000)
 },
 onHide() { clearInterval(this.refreshTimer) },
 onUnload() { clearInterval(this.refreshTimer) },
 onPullDownRefresh() { this.load(true).finally(() => wx.stopPullDownRefresh()) },
 onReachBottom() { if (!this.data.last && !this.data.error) this.load(false) },
 retry() { this.load(true) },
 async load(reset) {
  if(this.data.loading) return
  this.setData({loading:true,error:false})
  const page = reset ? 0 : this.data.page + 1
  try {
   const result = await http.get('/notifications',{page})
   this.setData({items: reset ? result.content : this.data.items.concat(result.content), page, last:result.last})
  } catch(e) { this.setData({error:true}) }
  finally { this.setData({loading:false}) }
 },
 async open(e) {
  if (this.opening) return
  const id = e.currentTarget.dataset.id
  const item = this.data.items.find(row => String(row.id) === String(id))
  if (!item) return
  const consultation = /^investment-consultation:(\d+)$/.exec(item.businessId || '')
  if (!consultation) {
   wx.navigateTo({url:'/pages/profile/notifications/detail?id='+encodeURIComponent(id)})
   return
  }
  this.opening = true
  try {
   if (!item.readAt) {
    await http.put('/notifications/'+encodeURIComponent(id)+'/read')
    this.setData({items:this.data.items.map(row => String(row.id) === String(id) ? {...row,readAt:new Date().toISOString()} : row)})
   }
   wx.navigateTo({
    url:'/pages/services/investment/consultation-detail?id='+encodeURIComponent(consultation[1]),
    fail:() => wx.showToast({title:'打开详情失败，请重试',icon:'none'}),
    complete:() => { this.opening = false }
   })
  } catch (error) {
   this.opening = false
   wx.showToast({title:error.message || '读取消息失败，请重试',icon:'none'})
  }
 }
})
