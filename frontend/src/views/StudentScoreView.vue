<template>
  <div class="student-container">
    <div class="header">
      <h2>我的成绩</h2>
      <p class="welcome">你好，{{ realName }}</p>
      <button @click="logout" class="btn-outline">退出登录</button>
    </div>
    <div class="card">
      <table>
        <thead>
        <tr>
          <th>课程名称</th>
          <th>类型</th>
          <th>平时成绩</th>
          <th>考试成绩</th>
          <th>总评</th>
          <th>绩点</th>
          <th>学分</th>
          <th>学期</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="item in scores" :key="item.id">
          <td>{{ item.course?.courseName }}</td>
          <td>{{ item.course?.courseType === 'ELECTIVE' ? '选修' : '必修' }}</td>
          <td>{{ item.usualScore }}</td>
          <td>{{ item.examScore }}</td>
          <td>{{ item.finalScore }}</td>
          <td>{{ item.gradePoint }}</td>
          <td>{{ item.course?.credit }}</td>
          <td>{{ item.semester }}</td>
        </tr>
        </tbody>
      </table>
      <p v-if="scores.length === 0" class="empty">暂无成绩数据</p>
    </div>

    <div v-if="statistics" class="card stats-card">
      <h3>学业统计</h3>
      <div class="stats-row">
        <div class="stat-item">
          <span class="stat-label">总学分</span>
          <span class="stat-value">{{ statistics.totalCredit }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">加权平均分</span>
          <span class="stat-value">{{ statistics.weightedAverage }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">平均绩点</span>
          <span class="stat-value">{{ statistics.averageGpa }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
export default {
  data() {
    return {
      scores: [],
      realName: localStorage.getItem('realName') || '',
      statistics: null,
    };
  },
  async mounted() {
    await Promise.all([this.fetchScores(), this.fetchStatistics()]);
  },
  methods: {
    async fetchScores() {
      try {
        const res = await api.get('/api/scores/my');
        this.scores = res.data;
      } catch (err) {
        alert('获取成绩失败');
        this.logout();
      }
    },
    async fetchStatistics() {
      try {
        const res = await api.get('/api/scores/statistics');
        this.statistics = res.data;
      } catch (err) {
        console.error('获取统计信息失败', err);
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
.student-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px 20px;
  font-family: 'Segoe UI', Roboto, sans-serif;
  background: #f5f7fa;
  min-height: 100vh;
}
.header {
  display: flex;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
}
.header h2 {
  margin: 0;
  color: #333;
  flex: 1;
}
.welcome {
  margin: 0 20px;
  color: #555;
}
.btn-outline {
  background: none;
  border: 2px solid #e74c3c;
  color: #e74c3c;
  padding: 8px 18px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}
.btn-outline:hover {
  background: #e74c3c;
  color: white;
}
.card {
  background: white;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.08);
  margin-bottom: 30px;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th {
  background: #667eea;
  color: white;
  padding: 12px 10px;
  font-weight: 600;
}
td, th {
  text-align: center;
  padding: 10px;
  border-bottom: 1px solid #eee;
}
tr:hover td {
  background: #f8f9ff;
}
.empty {
  text-align: center;
  color: #999;
  padding: 20px;
}
.stats-card h3 {
  margin-top: 0;
  color: #333;
  font-size: 20px;
  border-bottom: 2px solid #667eea;
  padding-bottom: 10px;
}
.stats-row {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
}
.stat-item {
  text-align: center;
}
.stat-label {
  display: block;
  color: #777;
  font-size: 14px;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #667eea;
}
</style>