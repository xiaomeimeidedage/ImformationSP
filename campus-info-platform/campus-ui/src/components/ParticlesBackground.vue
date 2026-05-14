<template>
  <canvas ref="canvas" class="absolute inset-0 w-full h-full pointer-events-none"></canvas>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvas = ref(null)
let ctx = null
let animationFrameId = null
let particles = []
const mouse = { x: null, y: null, radius: 150 }

const initParticles = () => {
  particles = []
  const particleCount = (window.innerWidth * window.innerHeight) / 9000
  for (let i = 0; i < particleCount; i++) {
    const size = Math.random() * 2 + 1
    const x = Math.random() * (window.innerWidth - size * 2) + size
    const y = Math.random() * (window.innerHeight - size * 2) + size
    const directionX = (Math.random() * 0.4) - 0.2
    const directionY = (Math.random() * 0.4) - 0.2
    const color = '#737373' // neutral-500

    particles.push({ x, y, directionX, directionY, size, color })
  }
}

const animate = () => {
  animationFrameId = requestAnimationFrame(animate)
  ctx.clearRect(0, 0, window.innerWidth, window.innerHeight)

  particles.forEach((particle) => {
    // Update position
    if (particle.x > window.innerWidth || particle.x < 0) {
      particle.directionX = -particle.directionX
    }
    if (particle.y > window.innerHeight || particle.y < 0) {
      particle.directionY = -particle.directionY
    }

    // Mouse interaction
    let dx = mouse.x - particle.x
    let dy = mouse.y - particle.y
    let distance = Math.sqrt(dx * dx + dy * dy)
    if (distance < mouse.radius + particle.size) {
      if (mouse.x < particle.x && particle.x < window.innerWidth - particle.size * 10) {
        particle.x += 1
      }
      if (mouse.x > particle.x && particle.x > particle.size * 10) {
        particle.x -= 1
      }
      if (mouse.y < particle.y && particle.y < window.innerHeight - particle.size * 10) {
        particle.y += 1
      }
      if (mouse.y > particle.y && particle.y > particle.size * 10) {
        particle.y -= 1
      }
    }

    particle.x += particle.directionX
    particle.y += particle.directionY

    // Draw particle
    ctx.beginPath()
    ctx.arc(particle.x, particle.y, particle.size, 0, Math.PI * 2)
    ctx.fillStyle = particle.color
    ctx.fill()

    // Draw connections
    particles.forEach((otherParticle) => {
      let dx = particle.x - otherParticle.x
      let dy = particle.y - otherParticle.y
      let distance = Math.sqrt(dx * dx + dy * dy)
      if (distance < 100) {
        ctx.beginPath()
        ctx.strokeStyle = `rgba(115, 115, 115, ${1 - distance / 100})`
        ctx.lineWidth = 0.5
        ctx.moveTo(particle.x, particle.y)
        ctx.lineTo(otherParticle.x, otherParticle.y)
        ctx.stroke()
      }
    })
  })
}

const handleResize = () => {
  canvas.value.width = window.innerWidth
  canvas.value.height = window.innerHeight
  initParticles()
}

const handleMouseMove = (event) => {
  mouse.x = event.x
  mouse.y = event.y
}

const handleMouseOut = () => {
  mouse.x = undefined
  mouse.y = undefined
}

onMounted(() => {
  ctx = canvas.value.getContext('2d')
  canvas.value.width = window.innerWidth
  canvas.value.height = window.innerHeight
  
  initParticles()
  animate()

  window.addEventListener('resize', handleResize)
  window.addEventListener('mousemove', handleMouseMove)
  window.addEventListener('mouseout', handleMouseOut)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('mousemove', handleMouseMove)
  window.removeEventListener('mouseout', handleMouseOut)
  cancelAnimationFrame(animationFrameId)
})
</script>
