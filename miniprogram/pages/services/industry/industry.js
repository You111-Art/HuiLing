const http = require('../../../utils/request')
const { loginDialog, requireLogin, loginOptions } = require('../../../utils/service-login')
const { imageUrl, onImageError } = require('../../../utils/image')
const tabs = ['农产品供需', '农技指导', '农机调度', '企业品牌']
const emptyForm = () => ({ title: '', details: '', location: '', phone: '', workDate: '' })

Page({
  ...loginDialog,
  onImageError,
  openDetail(e) {
    const id = e.currentTarget.dataset.id
    this.setData({ entry: this.data.visible.find(row => row.id === id) })
  },
  closeDetail() { this.setData({ entry: null }) },
  data: { entry: null, tabs, tab: 0, inventory: true, kinds: ['全部', '供应', '求购'], kind: 0, keyword: '', rows: [], visible: [],
    loading: false, failed: false, writing: false, editorOpen: false, detailsDraft: '', saving: false, form: emptyForm(), publishKind: 0 },
  onShow() {
    this.load()
    clearInterval(this.refreshTimer)
    this.refreshTimer = setInterval(() => {
      const viewingInventory = this.data.tab === 2 && this.data.inventory
      if (!this.data.loading && !this.data.writing && (!this.data.entry || viewingInventory) && !this.refreshing) {
        this.refreshing = true
        this.load(true).finally(() => { this.refreshing = false })
      }
    }, 15000)
  },
  onHide() { clearInterval(this.refreshTimer) },
  onUnload() { clearInterval(this.refreshTimer); this.revision++ },
  async onPullDownRefresh() { try { await this.load() } finally { wx.stopPullDownRefresh() } },
  async load(background = false) {
    const revision = this.revision = (this.revision || 0) + 1
    const machine = this.data.tab === 2
    const inventory = machine && this.data.inventory
    if (background !== true) this.setData({ loading: true, failed: false })
    try {
      let rows = []
      if (inventory) {
        rows = (await http.get('/home/industry/machines')).map(m => ({
          id: m.id, kind: '农机调度', title: m.name, summary: m.organization + ' · ' + m.availability,
          organization: m.organization, availability: m.availability, location: m.serviceArea, details: m.mainTasks
        }))
      } else if (!machine) {
        rows = await http.get('/home/industry')
      } else if (wx.getStorageSync('token')) {
        rows = await http.get('/industry/machines', {}, loginOptions(this, () => revision === this.revision))
      }
      if (revision === this.revision) {
        const detail = inventory && this.data.entry
          ? { entry: rows.find(row => row.id === this.data.entry.id) || null }
          : {}
        this.setData({ ...detail, failed: false, rows: rows.map(row => row.kind === '企业品牌' && row.imageUrl
          ? { ...row, image: imageUrl(row.imageUrl) }
          : row) })
        this.filter()
        if (detail.entry === null) wx.showToast({ title: '该农机已从台账移除', icon: 'none' })
      }
    } catch (error) {
      if (revision === this.revision && background !== true) this.setData({ failed: true, visible: [] })
    } finally {
      if (revision === this.revision) this.setData({ loading: false })
    }
  },
  filter() {
    const { rows, tab, kind, keyword, kinds } = this.data
    const visible = rows.filter(r => (tab === 0 ?
      ['供应', '求购'].includes(r.kind) && (!kind || r.kind === kinds[kind]) : r.kind === tabs[tab]) &&
      [r.title, r.summary || '', r.details, r.location].some(s => s.includes(keyword.trim())))
    this.setData({ visible })
  },
  switchTab(e) {
    if (this.data.saving) return
    this.setData({ tab: Number(e.currentTarget.dataset.i), keyword: '', writing: false, visible: [], rows: [] })
    this.load()
  },
  search(e) { this.setData({ keyword: e.detail.value }); this.filter() },
  switchMachines(e) {
    const inventory = e.currentTarget.dataset.view === 'inventory'
    const next = { inventory, rows: [], visible: [], keyword: '', writing: false }
    if (!inventory && !requireLogin(this, () => this.switchMachines(e))) return
    this.setData(next)
    this.load()
  },
  selectKind(e) { this.setData({ kind: Number(e.currentTarget.dataset.i) }); this.filter() },
  toggleForm() {
    if (this.data.saving) return
    const next = { writing: !this.data.writing, form: emptyForm(), publishKind: 0 }
    if (next.writing && !requireLogin(this, () => this.setData(next))) return
    this.setData(next)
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
    if (this.data.saving || !requireLogin(this)) return
    const { tab, form, publishKind } = this.data
    const machine = tab === 2
    if (![form.title,form.details,form.location].every(v => v.trim()) ||
        !/^[0-9+() -]{5,25}$/.test(form.phone.trim()) || (machine && !form.workDate)) {
      return wx.showToast({ title: '请补全信息并检查电话', icon: 'none' })
    }
    this.setData({ saving: true })
    try {
      await http.post('/industry', { ...form, kind: machine ? '农机调度' : ['供应','求购'][publishKind], workDate: machine ? form.workDate : null }, loginOptions(this))
      this.setData({ writing: false, keyword: '', kind: 0, inventory: machine ? false : this.data.inventory })
      wx.showToast({ title: machine ? '申请已提交' : '发布成功' })
      await this.load()
    } catch (error) { /* 请求工具显示错误，保留草稿 */ }
    finally { this.setData({ saving: false }) }
  }
})
