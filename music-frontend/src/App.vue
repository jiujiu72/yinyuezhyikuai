<template>
  <div class="app-container">
    <header class="app-header">
      <h1>🎵 音乐系统</h1>
    </header>
    <main class="app-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.app-container {
  min-height: 100vh;
}

.app-header {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  padding: 20px;
  text-align: center;
}

.app-header h1 {
  color: white;
  font-size: 28px;
  font-weight: 600;
}

.app-main {
  padding: 40px 20px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}
</style>
