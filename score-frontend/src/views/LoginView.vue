<template>
  <div class="login-container">
    <h2>大学成绩管理系统 - 登录</h2>
    <form @submit.prevent="handleLogin">
      <div>
        <label>用户名：</label>
        <input v-model="username" type="text" required />
      </div>
      <div>
        <label>密码：</label>
        <input v-model="password" type="password" required />
      </div>
      <button type="submit">登录</button>
    </form>
    <p v-if="errorMsg" style="color: red;">{{ errorMsg }}</p>
  </div>
</template>

<script>
import api from '../api/index.js';

export default {
  data() {
    return {
      username: '',
      password: '',
      errorMsg: '',
    };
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
        
        // 根据角色跳转
        if (role === 'ROLE_STUDENT') {
          this.$router.push('/student/scores');
        } else if (role === 'ROLE_ADMIN') {
          this.$router.push('/admin');
        } else if (role === 'ROLE_TEACHER') {
          this.$router.push('/teacher');
        } else {
          this.errorMsg = '未知角色';
        }
      } catch (err) {
        this.errorMsg = err.response?.data || '登录失败';
      }
    },
  },
};
</script>

<style scoped>
.login-container {
  max-width: 400px;
  margin: 100px auto;
  padding: 20px;
  border: 1px solid #ccc;
  border-radius: 5px;
}
form div {
  margin-bottom: 10px;
}
label {
  display: inline-block;
  width: 80px;
}
button {
  padding: 5px 15px;
}
</style>