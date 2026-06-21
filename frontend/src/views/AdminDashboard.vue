<template>
  <div class="admin-container">
    <div class="header">
      <h2>管理员控制台</h2>
      <p class="welcome">你好，{{ realName }}</p>
      <button @click="logout" class="btn-outline">退出登录</button>
    </div>

    <div class="grid">
      <div class="card">
        <h3>学生列表</h3>
        <ul class="list">
          <li v-for="stu in students" :key="stu.id">
            <span>{{ stu.username }} - {{ stu.realName }}</span>
            <button @click="viewStudentScores(stu.id, stu.realName)" class="btn-action">查看成绩</button>
          </li>
        </ul>
      </div>
      <div class="card">
        <h3>课程列表</h3>
        <ul class="list">
          <li v-for="course in courses" :key="course.id">
            <span>{{ course.courseName }} ({{ course.courseCode }})</span>
            <button @click="viewCourseScores(course.id, course.courseName)" class="btn-action">查看成绩</button>
          </li>
        </ul>
      </div>
    </div>

    <div v-if="scoresVisible" class="card scores-panel">
      <div class="panel-header">
        <h4>{{ scoresTitle }}</h4>
        <button @click="scoresVisible = false" class="btn-close">关闭</button>
      </div>
      <table>
        <thead>
        <tr>
          <th>学生</th><th>课程</th><th>平时</th><th>考试</th><th>总评</th><th>绩点</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="s in displayedScores" :key="s.id">
          <td>{{ s.student?.realName || s.student?.username }}</td>
          <td>{{ s.course?.courseName }}</td>
          <td>{{ s.usualScore }}</td>
          <td>{{ s.examScore }}</td>
          <td>{{ s.finalScore }}</td>
          <td>{{ s.gradePoint }}</td>
        </tr>
        </tbody>
      </table>
      <p v-if="displayedScores.length === 0" class="empty">暂无成绩</p>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
export default {
  data() {
    return {
      realName: localStorage.getItem('realName'),
      students: [],
      courses: [],
      scoresVisible: false,
      scoresTitle: '',
      displayedScores: [],
    };
  },
  async mounted() {
    await Promise.all([this.fetchStudents(), this.fetchCourses()]);
  },
  methods: {
    async fetchStudents() {
      try { const res = await api.get('/api/admin/students'); this.students = res.data; } catch (err) { console.error(err); }
    },
    async fetchCourses() {
      try { const res = await api.get('/api/admin/courses'); this.courses = res.data; } catch (err) { console.error(err); }
    },
    async viewStudentScores(studentId, name) {
      try {
        const res = await api.get(`/api/admin/scores/student/${studentId}`);
        this.displayedScores = res.data;
        this.scoresTitle = `${name} 的所有课程成绩`;
        this.scoresVisible = true;
      } catch (err) { alert('获取成绩失败'); }
    },
    async viewCourseScores(courseId, name) {
      try {
        const res = await api.get(`/api/admin/scores/course/${courseId}`);
        this.displayedScores = res.data;
        this.scoresTitle = `课程 ${name} 的学生成绩`;
        this.scoresVisible = true;
      } catch (err) { alert('获取成绩失败'); }
    },
    logout() {
      localStorage.clear();
      this.$router.push('/login');
    },
  },
};
</script>

<style scoped>
.admin-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  font-family: 'Segoe UI', Roboto, sans-serif;
  background: #f5f7fa;
  min-height: 100vh;
}
.header { display: flex; align-items: center; margin-bottom: 25px; flex-wrap: wrap; }
.header h2 { margin: 0; color: #333; flex: 1; }
.welcome { margin: 0 20px; color: #555; }
.btn-outline { background: none; border: 2px solid #e74c3c; color: #e74c3c; padding: 8px 18px; border-radius: 8px; font-weight: 600; cursor: pointer; transition: all 0.3s; }
.btn-outline:hover { background: #e74c3c; color: white; }
.grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(400px, 1fr)); gap: 25px; margin-bottom: 30px; }
.card { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.08); }
h3 { margin-top: 0; color: #333; font-size: 20px; border-bottom: 2px solid #667eea; padding-bottom: 10px; }
.list { list-style: none; padding: 0; }
.list li { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #eee; }
.btn-action { padding: 6px 14px; border: 1px solid #ddd; border-radius: 6px; background: white; cursor: pointer; font-size: 14px; transition: all 0.2s; }
.btn-action:hover { background: #667eea; color: white; border-color: #667eea; }
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.panel-header h4 { margin: 0; }
.btn-close { background: #eee; border: none; padding: 8px 16px; border-radius: 6px; cursor: pointer; }
table { width: 100%; border-collapse: collapse; margin-top: 15px; }
th { background: #667eea; color: white; padding: 10px; }
td, th { text-align: center; padding: 10px; border-bottom: 1px solid #eee; }
tr:hover td { background: #f8f9ff; }
.empty { text-align: center; color: #999; padding: 20px; }
</style>