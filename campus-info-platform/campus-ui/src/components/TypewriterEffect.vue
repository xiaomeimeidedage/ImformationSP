<template>
  <span class="typewriter-container">
    {{ displayText }}
    <span class="cursor" v-if="showCursor">|</span>
  </span>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'

const props = defineProps({
  text: {
    type: String,
    required: true
  },
  speed: {
    type: Number,
    default: 100
  },
  delay: {
    type: Number,
    default: 1000
  },
  loop: {
    type: Boolean,
    default: false
  }
})

const displayText = ref('')
const showCursor = ref(true)

const type = async () => {
  showCursor.value = true
  displayText.value = '' // Ensure start empty
  const words = props.text.split('')
  for (let i = 0; i < words.length; i++) {
    displayText.value += words[i]
    await new Promise(resolve => setTimeout(resolve, props.speed))
  }
  
  if (props.loop) {
    await new Promise(resolve => setTimeout(resolve, props.delay))
    while (displayText.value.length > 0) {
      displayText.value = displayText.value.slice(0, -1)
      await new Promise(resolve => setTimeout(resolve, props.speed / 2))
    }
    type()
  } else {
    showCursor.value = false
  }
}

onMounted(() => {
  type()
})

watch(() => props.text, () => {
  type()
})
</script>

<style scoped>
.typewriter-container {
  display: inline;
}
.cursor {
  font-weight: 100;
  color: #8b5cf6;
  animation: blink 1s infinite;
}
@keyframes blink {
  from, to { opacity: 1; }
  50% { opacity: 0; }
}
</style>
