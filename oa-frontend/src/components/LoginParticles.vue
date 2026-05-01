<template>
  <div id="tsparticles" class="particles-container"></div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'

const particlesInstance = ref(null)

onMounted(async () => {
  // 动态导入 tsparticles
  const { loadSlim } = await import('@tsparticles/slim')
  const { tsParticles } = await import('@tsparticles/engine')

  await loadSlim(tsParticles)

  particlesInstance.value = await tsParticles.load({
    id: 'tsparticles',
    options: {
      fullScreen: false,
      fpsLimit: 60,
      interactivity: {
        events: {
          onHover: {
            enable: true,
            mode: 'grab'
          },
          onClick: {
            enable: true,
            mode: 'push'
          },
          resize: true
        },
        modes: {
          grab: {
            distance: 140,
            links: {
              opacity: 0.5
            }
          },
          push: {
            quantity: 4
          },
          repulse: {
            distance: 200,
            duration: 0.4
          }
        }
      },
      particles: {
        color: {
          value: ['#ffffff', '#409eff', '#67c23a', '#e6a23c']
        },
        links: {
          color: '#ffffff',
          distance: 150,
          enable: true,
          opacity: 0.3,
          width: 1
        },
        move: {
          enable: true,
          direction: 'none',
          outModes: {
            default: 'bounce'
          },
          random: true,
          speed: 1.5,
          straight: false
        },
        number: {
          density: {
            enable: true,
            area: 800
          },
          value: 80
        },
        opacity: {
          value: {
            min: 0.1,
            max: 0.5
          },
          animation: {
            enable: true,
            speed: 1,
            sync: false
          }
        },
        shape: {
          type: 'circle'
        },
        size: {
          value: {
            min: 1,
            max: 4
          },
          animation: {
            enable: true,
            speed: 2,
            sync: false
          }
        }
      },
      detectRetina: true
    }
  })
})

onUnmounted(() => {
  if (particlesInstance.value) {
    particlesInstance.value.destroy()
  }
})
</script>

<style scoped>
.particles-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}
</style>
