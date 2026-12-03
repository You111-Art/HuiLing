const { imageUrl, onImageError } = require('../../utils/image')

Component({
  properties: { blocks: Array },
  data: { items: [] },
  observers: {
    blocks(blocks) {
      const items = (blocks || []).map((block, index) => ({
        ...block, index, image: block.type === 'image' ? imageUrl(block.value) : ''
      }))
      this.setData({ items })
    }
  },
  methods: { onImageError }
})
