<template>
  <div class="score-container">
    <h2>我的成绩 - {{ realName }}</h2>
    <button @click="logout">退出登录</button>
    <table border="1" cellpadding="5" style="margin-top: 20px;">
      <thead>
        <tr>
          <th>课程名称</th>
          <th>平时成绩</th>
          <th>考试成绩</th>
          <th>总评成绩</th>
          <th>绩点</th>
          <th>学期</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in scores" :key="item.id">
          <td>{{ item.course?.courseName }}</td>
          <td>{{ item.usualScore }}</td>
          <td>{{ item.examScore }}</td>
          <td>{{ item.finalScore }}</td>
          <td>{{ item.gradePoint }}</td>
          <td>{{ item.semester }}</td>
        </tr>
      </tbody>
    </table>
    <p v-if="scores.length === 0">暂无成绩数据</p>
  </div>
</template>

<script>
import api from '../api/index.js';

export default {
  data() {
    return {
      scores: [],
      realName: localStorage.getItem('realName') || '',
    };
  },
  async mounted() {
    await this.fetchScores();
  },
  methods: {
    async fetchScores() {
      try {
        const res = await api.get('/api/scores/my');
        this.scores = res.data;
      } catch (err) {
        alert('获取成绩失败，请重新登录');
        this.logout();
      }
    },
    logout() {
      localStorage.clear();
      this.$router.push('/login');
    },
  },
};
</script>

<style scoped>
.score-container {
  max-width: 800px;
  margin: 30px auto;
  padding: 20px;
}
button {
  margin-bottom: 10px;
}
</style>