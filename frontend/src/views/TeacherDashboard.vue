<template>
  <div class="dashboard">
    <h2>教师工作台 - {{ realName }}</h2>
    <button @click="logout">退出登录</button>
    <h3>我的课程</h3>
    <ul>
      <li v-for="course in courses" :key="course.id">
        <span>{{ course.courseName }}（{{ course.courseCode }}）</span>
        <button @click="viewScores(course.id, course.courseName)">查看成绩</button>
      </li>
    </ul>
    <div v-if="selectedCourseId">
      <h4>课程 {{ selectedCourseName }} 的成绩</h4>
      <table border="1" cellpadding="5">
        <thead>
          <tr>
            <th>学生学号</th>
            <th>学生姓名</th>
            <th>平时成绩</th>
            <th>考试成绩</th>
            <th>总评</th>
            <th>绩点</th>
            <th>学期</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="score in courseScores" :key="score.id">
            <td>{{ score.student?.username }}</td>
            <td>{{ score.student?.realName }}</td>
            <td>{{ score.usualScore }}</td>
            <td>{{ score.examScore }}</td>
            <td>{{ score.finalScore }}</td>
            <td>{{ score.gradePoint }}</td>
            <td>{{ score.semester }}</td>
          </tr>
        </tbody>
      </table>
      <p v-if="courseScores.length === 0">暂无成绩</p>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';

export default {
  data() {
    return {
      realName: localStorage.getItem('realName'),
      courses: [],
      selectedCourseId: null,
      selectedCourseName: '',
      courseScores: [],
    };
  },
  async mounted() {
    await this.fetchCourses();
  },
  methods: {
    async fetchCourses() {
      try {
        const res = await api.get('/api/teacher/courses');
        this.courses = res.data;
      } catch (err) {
        alert('获取课程失败');
      }
    },
    async viewScores(courseId, courseName) {
      this.selectedCourseId = courseId;
      this.selectedCourseName = courseName;
      try {
        const res = await api.get(`/api/teacher/scores/${courseId}`);
        this.courseScores = res.data;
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
  max-width: 800px;
  margin: 20px auto;
}
button {
  margin-left: 10px;
}
table {
  margin-top: 10px;
  width: 100%;
  border-collapse: collapse;
}
th, td {
  padding: 5px;
}
</style>