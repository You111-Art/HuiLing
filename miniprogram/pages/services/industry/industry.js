const http = require('../../../utils/request')
const tabs = ['农产品供需', '农技指导', '农机调度', '企业品牌']
const emptyForm = () => ({ title: '', details: '', location: '', phone: '', workDate: '' })

Page({
  data: { tabs, tab: 0, kinds: ['全部', '供应', '求购'], kind: 0, keyword: '', rows: [], visible: [],
    loading: false, failed: false, writing: false, editorOpen: false, detailsDraft: '', saving: false, form: emptyForm(), publishKind: 0 },
  onShow() { this.load() },
  async onPullDownRefresh() { try { await this.load() } finally { wx.stopPullDownRefresh() } },
  async load() {
    const revision = this.revision = (this.revision || 0) + 1
    const machine = this.data.tab === 2
    this.setData({ loading: true, failed: false })
    try {
      const rows = machine && !wx.getStorageSync('token') ? [] :
        await http.get(machine ? '/industry/machines' : '/home/industry')
      if (revision === this.revision) {
        this.setData({ rows })
        this.filter()
      }
    } catch (error) {
      if (revision === this.revision) this.setData({ failed: true, visible: [] })
    } finally {
      if (revision === this.revision) this.setData({ loading: false })
    }
  },
  filter() {
    const { rows, tab, kind, keyword, kinds } = this.data
    const visible = rows.filter(r => (tab === 0 ?
      ['供应', '求购'].includes(r.kind) && (!kind || r.kind === kinds[kind]) : r.kind === tabs[tab]) &&
      [r.title, r.details, r.location].some(s => s.includes(keyword.trim())))
    this.setData({ visible })
  },
  switchTab(e) {
    if (this.data.saving) return
    this.setData({ tab: Number(e.currentTarget.dataset.i), keyword: '', writing: false, visible: [], rows: [] })
    this.load()
  },
  search(e) { this.setData({ keyword: e.detail.value }); this.filter() },
  selectKind(e) { this.setData({ kind: Number(e.currentTarget.dataset.i) }); this.filter() },
  toggleForm() {
    if (this.data.saving) return
    if (!wx.getStorageSync('token')) return wx.showToast({ title: '请先到“我的”登录', icon: 'none' })
    this.setData({ writing: !this.data.writing, form: emptyForm(), publishKind: 0 })
  },
  editMachineDetails() {
    this.setData({ editorOpen: true, detailsDraft: this.data.form.details })
  },
  editDraft(e) { this.setData({ detailsDraft: e.detail.value }) },
  cancelDetails() { this.setData({ editorOpen: false, detailsDraft: '' }) },
  saveDetails() {
    this.setData({ 'form.details': this.data.detailsDraft, editorOpen: false, detailsDraft: '' })
  },
  input(e) { this.setData({ ['form.' + e.currentTarget.dataset.key]: e.detail.value }) },
  publishType(e) { this.setData({ publishKind: Number(e.detail.value) }) },
  async submit() {
    if (this.data.saving) return
    const { tab, form, publishKind } = this.data
    const machine = tab === 2
    if (![form.title,form.details,form.location].every(v => v.trim()) ||
        !/^[0-9+() -]{5,25}$/.test(form.phone.trim()) || (machine && !form.workDate)) {
      return wx.showToast({ title: '请补全信息并检查电话', icon: 'none' })
    }
    this.setData({ saving: true })
    try {
      await http.post('/industry', { ...form, kind: machine ? '农机调度' : ['供应','求购'][publishKind], workDate: machine ? form.workDate : null })
      this.setData({ writing: false, keyword: '', kind: 0 })
      wx.showToast({ title: machine ? '申请已提交' : '发布成功' })
      await this.load()
    } catch (error) { /* 请求工具显示错误，保留草稿 */ }
    finally { this.setData({ saving: false }) }
  }
})
