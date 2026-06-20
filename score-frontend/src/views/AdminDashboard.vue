<template>
  <div class="dashboard">
    <h2>管理员控制台 - {{ realName }}</h2>
    <button @click="logout">退出登录</button>

    <div class="section">
      <h3>所有学生</h3>
      <ul>
        <li v-for="stu in students" :key="stu.id">
          {{ stu.username }} - {{ stu.realName }}
          <button @click="viewStudentScores(stu.id, stu.realName)">查看成绩</button>
        </li>
      </ul>
    </div>

    <div class="section">
      <h3>所有课程</h3>
      <ul>
        <li v-for="course in courses" :key="course.id">
          {{ course.courseName }} ({{ course.courseCode }})
          <button @click="viewCourseScores(course.id, course.courseName)">查看成绩</button>
        </li>
      </ul>
    </div>

    <!-- 成绩弹窗区域 -->
    <div v-if="scoresVisible" class="scores-panel">
      <h4>{{ scoresTitle }} 的成绩</h4>
      <button @click="scoresVisible = false">关闭</button>
      <table border="1" cellpadding="5">
        <thead>
          <tr>
            <th>学生</th>
            <th>课程</th>
            <th>平时</th>
            <th>考试</th>
            <th>总评</th>
            <th>绩点</th>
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
      <p v-if="displayedScores.length === 0">暂无成绩</p>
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
      try {
        const res = await api.get('/api/admin/students');
        this.students = res.data;
      } catch (err) {
        console.error(err);
      }
    },
    async fetchCourses() {
      try {
        const res = await api.get('/api/admin/courses');
        this.courses = res.data;
      } catch (err) {
        console.error(err);
      }
    },
    async viewStudentScores(studentId, name) {
      try {
        const res = await api.get(`/api/admin/scores/student/${studentId}`);
        this.displayedScores = res.data;
        this.scoresTitle = `${name} 的所有课程成绩`;
        this.scoresVisible = true;
      } catch (err) {
        alert('获取成绩失败');
      }
    },
    async viewCourseScores(courseId, name) {
      try {
        const res = await api.get(`/api/admin/scores/course/${courseId}`);
        this.displayedScores = res.data;
        this.scoresTitle = `课程 ${name} 的所有学生成绩`;
        this.scoresVisible = true;
      } catch (err) {
        alert('获取成绩失败');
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
.dashboard {
  max-width: 900px;
  margin: 20px auto;
}
.section {
  margin-bottom: 20px;
}
.scores-panel {
  border: 1px solid #ccc;
  padding: 10px;
  margin-top: 20px;
  background: #f9f9f9;
}
button {
  margin-left: 10px;
}
</style>