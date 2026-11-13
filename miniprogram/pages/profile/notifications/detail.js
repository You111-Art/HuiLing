const http = require('../../../utils/request')
Page({
 data:{item:null,error:false},
 onLoad(options) { this.id=options.id; this.load() },
 async load() {
  this.setData({error:false})
  try {
   const item=await http.get('/notifications/'+encodeURIComponent(this.id))
   this.setData({item})
   if(!item.readAt) await http.put('/notifications/'+encodeURIComponent(this.id)+'/read')
  } catch(e) { this.setData({error:true}) }
 }
})
