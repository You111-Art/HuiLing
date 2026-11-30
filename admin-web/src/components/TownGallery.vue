<template>
  <a-carousel v-if="photos.length" :autoplay="photos.length > 1" :dots="photos.length > 1">
    <div v-for="photo in photos" :key="photo">
      <img class="slide" :src="photo" :alt="name" />
    </div>
  </a-carousel>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { buildImageUrl } from '@/utils/format'

const props = defineProps<{ image?: string; images?: string[]; name: string }>()
const photos = computed(() => [...new Set([props.image, ...(props.images || [])].filter(Boolean).map(src => buildImageUrl(src)))])
</script>

<style scoped>
.slide { display:block; width:100%; height:260px; object-fit:cover; }
</style>
