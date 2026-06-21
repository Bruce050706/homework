<template>
  <div class="teacher-container">
    <div class="header">
      <h2>教师工作台</h2>
      <p class="welcome">你好，{{ realName }}</p>
      <button @click="logout" class="btn-outline">退出登录</button>
    </div>

    <div class="card">
      <h3>我的课程</h3>
      <ul class="course-list">
        <li v-for="course in courses" :key="course.id">
          <div class="course-info">
            <strong>{{ course.courseName }}</strong>
            <span class="badge">{{ course.courseType === 'ELECTIVE' ? '选修' : '必修' }}</span>
            <span class="code">({{ course.courseCode }})</span>
          </div>
          <div class="actions">
            <button @click="viewScores(course.id, course.courseName)" class="btn-action">查看成绩</button>
            <button @click="openInputDialog(course)" class="btn-action primary">录入/修改成绩</button>
          </div>
        </li>
      </ul>
    </div>

    <div v-if="selectedCourseId" class="card">
      <h4>课程 {{ selectedCourseName }} 的成绩</h4>
      <table>
        <thead>
        <tr>
          <th>学号</th><th>姓名</th><th>平时</th><th>考试</th><th>总评</th><th>绩点</th><th>学期</th>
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
      <p v-if="courseScores.length === 0" class="empty">暂无成绩</p>
    </div>

    <!-- 录入弹窗 -->
    <div v-if="showInputDialog" class="modal">
      <div class="modal-card">
        <h3>录入/修改成绩</h3>
        <p class="course-title">{{ inputCourse.courseName }} ({{ inputCourse.courseType === 'ELECTIVE' ? '选修' : '必修' }})</p>
        <div class="input-group">
          <label>学生学号</label>
          <input v-model="inputStudentId" type="text" placeholder="例如 S210101" />
        </div>
        <div class="input-group">
          <label>平时成绩</label>
          <input v-model="inputUsualScore" type="number" step="0.01" min="0" max="100" />
        </div>
        <div class="input-group" v-if="inputCourse.courseType !== 'ELECTIVE'">
          <label>考试成绩</label>
          <input v-model="inputExamScore" type="number" step="0.01" min="0" max="100" />
        </div>
        <div class="modal-actions">
          <button @click="submitScore" class="btn-primary">提交</button>
          <button @click="showInputDialog = false" class="btn-cancel">取消</button>
        </div>
        <p v-if="inputError" class="error-msg">{{ inputError }}</p>
      </div>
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
      showInputDialog: false,
      inputCourse: {},
      inputStudentId: '',
      inputUsualScore: '',
      inputExamScore: '',
      inputError: '',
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
      } catch (err) { alert('获取课程失败'); }
    },
    async viewScores(courseId, courseName) {
      this.selectedCourseId = courseId;
      this.selectedCourseName = courseName;
      try {
        const res = await api.get(`/api/teacher/scores/${courseId}`);
        this.courseScores = res.data;
      } catch (err) { alert('获取成绩失败'); }
    },
    openInputDialog(course) {
      this.inputCourse = course;
      this.inputStudentId = '';
      this.inputUsualScore = '';
      this.inputExamScore = '';
      this.inputError = '';
      this.showInputDialog = true;
    },
    async submitScore() {
      if (!this.inputStudentId) { this.inputError = '请输入学号'; return; }
      const usual = parseFloat(this.inputUsualScore);
      if (isNaN(usual) || usual < 0 || usual > 100) { this.inputError = '平时成绩请输入0-100'; return; }
      let exam = null;
      if (this.inputCourse.courseType !== 'ELECTIVE') {
        exam = parseFloat(this.inputExamScore);
        if (isNaN(exam) || exam < 0 || exam > 100) { this.inputError = '考试成绩请输入0-100'; return; }
      }
      try {
        await api.post('/api/teacher/scores', {
          courseId: this.inputCourse.id,
          username: this.inputStudentId,
          usualScore: usual,
          examScore: exam,
        });
        alert('成绩录入成功');
        this.showInputDialog = false;
        if (this.selectedCourseId === this.inputCourse.id) {
          await this.viewScores(this.selectedCourseId, this.selectedCourseName);
        }
      } catch (err) {
        this.inputError = '录入失败：' + (err.response?.data?.message || err.message);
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
.teacher-container {
  max-width: 1000px;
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
.card { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.08); margin-bottom: 30px; }
h3 { margin-top: 0; color: #333; font-size: 20px; border-bottom: 2px solid #667eea; padding-bottom: 10px; }
.course-list { list-style: none; padding: 0; }
.course-list li { display: flex; justify-content: space-between; align-items: center; padding: 15px 0; border-bottom: 1px solid #eee; }
.course-info strong { font-size: 16px; }
.badge { display: inline-block; background: #e8f0fe; color: #1967d2; padding: 2px 8px; border-radius: 12px; font-size: 12px; margin-left: 10px; }
.code { color: #666; margin-left: 8px; }
.btn-action { padding: 6px 14px; border: 1px solid #ddd; border-radius: 6px; background: white; cursor: pointer; margin-left: 10px; font-size: 14px; }
.btn-action.primary { background: #667eea; color: white; border: none; }
table { width: 100%; border-collapse: collapse; margin-top: 15px; }
th { background: #667eea; color: white; padding: 10px; }
td, th { text-align: center; padding: 10px; border-bottom: 1px solid #eee; }
tr:hover td { background: #f8f9ff; }
.empty { text-align: center; color: #999; padding: 20px; }
.modal { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: white; padding: 30px; border-radius: 12px; width: 400px; max-width: 90%; box-shadow: 0 20px 60px rgba(0,0,0,0.2); }
.modal-card h3 { margin: 0 0 5px; }
.course-title { color: #666; margin-bottom: 20px; }
.input-group { margin-bottom: 15px; }
.input-group label { display: block; font-weight: 600; margin-bottom: 5px; color: #333; }
.input-group input { width: 100%; padding: 10px; border: 2px solid #e0e0e0; border-radius: 8px; font-size: 14px; }
.modal-actions { display: flex; gap: 10px; margin-top: 20px; }
.btn-primary { background: #667eea; color: white; border: none; padding: 10px 20px; border-radius: 8px; font-weight: 600; cursor: pointer; }
.btn-cancel { background: #eee; border: none; padding: 10px 20px; border-radius: 8px; cursor: pointer; }
.error-msg { color: #e74c3c; margin-top: 10px; }
</style>