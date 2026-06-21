<template>
  <div class="login-page">
    <div class="login-card">
      <h1>大学成绩管理系统</h1>
      <p class="subtitle">登录到您的账户</p>
      <form @submit.prevent="handleLogin">
        <div class="input-group">
          <label>用户名</label>
          <input v-model="username" type="text" placeholder="学号/教工号" required />
        </div>
        <div class="input-group">
          <label>密码</label>
          <input v-model="password" type="password" placeholder="请输入密码" required />
        </div>
        <button type="submit" class="btn-primary">登录</button>
        <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
      </form>
      <div class="hint">
        <p>管理员：admin / 123456</p>
        <p>教师：t001 / 123456</p>
        <p>学生：S210101 / 123456</p>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
export default {
  data() {
    return { username: '', password: '', errorMsg: '' };
  },
  methods: {
    async handleLogin() {
      try {
        const res = await api.post('/api/auth/login', {
          username: this.username,
          password: this.password,
        });
        const { token, role, realName } = res.data;
        localStorage.setItem('token', token);
        localStorage.setItem('role', role);
        localStorage.setItem('realName', realName);
        if (role === 'ROLE_STUDENT') this.$router.push('/student/scores');
        else if (role === 'ROLE_ADMIN') this.$router.push('/admin');
        else if (role === 'ROLE_TEACHER') this.$router.push('/teacher');
        else this.errorMsg = '未知角色';
      } catch (err) {
        this.errorMsg = err.response?.data || '登录失败，请检查用户名密码';
      }
    },
  },
};
</script>

<style scoped>
* { box-sizing: border-box; }
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-family: 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}
.login-card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
  width: 400px;
  max-width: 90%;
}
h1 {
  text-align: center;
  color: #333;
  margin-bottom: 10px;
  font-size: 24px;
}
.subtitle {
  text-align: center;
  color: #666;
  margin-bottom: 30px;
}
.input-group {
  margin-bottom: 20px;
}
.input-group label {
  display: block;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}
.input-group input {
  width: 100%;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}
.input-group input:focus {
  outline: none;
  border-color: #667eea;
}
.btn-primary {
  width: 100%;
  padding: 12px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.3s;
}
.btn-primary:hover {
  background: #5a6fd6;
}
.error-msg {
  color: #e74c3c;
  text-align: center;
  margin-top: 15px;
  font-weight: 500;
}
.hint {
  margin-top: 25px;
  text-align: center;
  color: #999;
  font-size: 13px;
}
.hint p {
  margin: 5px 0;
}
</style>