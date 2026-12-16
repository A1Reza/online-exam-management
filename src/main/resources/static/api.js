const routes = {
  updateMultipleChoiceQuestion: ["PUT","/api/teacher/courses/{courseId}/questions/multiple-choice/{questionId}"],
  updateEssayQuestion: ["PUT","/api/teacher/courses/{courseId}/questions/essay/{questionId}"],
  updateExam: ["PUT","/api/teacher/courses/{courseId}/exams/{examId}"],
  deleteExam: ["DELETE","/api/teacher/courses/{courseId}/exams/{examId}"],
  updateExamQuestionPoints: ["PUT","/api/teacher/courses/{courseId}/exams/{examId}/questions/{examQuestionId}"],
  removeQuestionFromExam: ["DELETE","/api/teacher/courses/{courseId}/exams/{examId}/questions/{examQuestionId}"],
  gradeEssayAnswer: ["PUT","/api/teacher/courses/{courseId}/exams/{examId}/attempts/{attemptId}/essay-answers/{examQuestionId}/grade"],
  saveAnswer: ["PUT","/api/student/attempts/{attemptId}/questions/{questionId}/answer"],
  updateUser: ["PUT","/api/admin/users/{id}"],
  updateCourse: ["PUT","/api/admin/courses/{id}"],
  deleteCourse: ["DELETE","/api/admin/courses/{id}"],
  changeTeacher: ["PUT","/api/admin/courses/{id}/teacher"],
  assignTeacher: ["PATCH","/api/admin/courses/{id}/teacher"],
  createMultipleChoiceQuestion: ["POST","/api/teacher/courses/{courseId}/questions/multiple-choice"],
  createEssayQuestion: ["POST","/api/teacher/courses/{courseId}/questions/essay"],
  getMyExams: ["GET","/api/teacher/courses/{courseId}/exams"],
  createExam: ["POST","/api/teacher/courses/{courseId}/exams"],
  getExamQuestions: ["GET","/api/teacher/courses/{courseId}/exams/{examId}/questions"],
  addQuestionToExam: ["POST","/api/teacher/courses/{courseId}/exams/{examId}/questions"],
  startExam: ["POST","/api/student/courses/{courseId}/exams/{examId}/attempts"],
  submitExam: ["POST","/api/student/attempts/{attemptId}/submit"],
  register: ["POST","/api/auth/register"],
  getAllCourses: ["GET","/api/admin/courses"],
  createCourse: ["POST","/api/admin/courses"],
  enrollStudent: ["POST","/api/admin/courses/{id}/students"],
  rejectUser: ["PATCH","/api/admin/users/{id}/reject"],
  approveUser: ["PATCH","/api/admin/users/{id}/approve"],
  changePassword: ["PATCH","/api/admin/password"],
  getMyCourses: ["GET","/api/teacher/courses"],
  getMyQuestions: ["GET","/api/teacher/courses/{courseId}/questions"],
  getParticipants: ["GET","/api/teacher/courses/{courseId}/exams/{examId}/participants"],
  getEssayAnswers: ["GET","/api/teacher/courses/{courseId}/exams/{examId}/attempts/{attemptId}/essay-answers"],
  getMyCourses_1: ["GET","/api/student/courses"],
  getCourseExams: ["GET","/api/student/courses/{courseId}/exams"],
  getAttemptStatus: ["GET","/api/student/attempts/{attemptId}/status"],
  getFinalResult: ["GET","/api/student/attempts/{attemptId}/result"],
  getAttemptQuestions: ["GET","/api/student/attempts/{attemptId}/questions"],
  getSavedAnswers: ["GET","/api/student/attempts/{attemptId}/answers"],
  getAllUsers: ["GET","/api/admin/users"],
  getCourseStudents: ["GET","/api/admin/courses/{courseId}/students"],
  deleteQuestion: ["DELETE","/api/teacher/courses/{courseId}/questions/{questionId}"],
  removeStudent: ["DELETE","/api/admin/courses/{courseId}/students/{studentId}"],
};

const baseURL = location.protocol === 'file:' ? 'http://localhost:8080' : '';
let auth='', role='TEACHER', username='demo', demo=true;
async function request(action, params={}, body){
  if(demo && action!=='register') return structuredClone(simulate(action,params,body));
  const [method,template]=routes[action];
  const path=template.replace(/{(\w+)}/g,(_,key)=>{
    if(!/^\d+$/.test(params[key])) throw Error(t('شناسه نامعتبر است'));
    return params[key];
  });
  const headers={Accept:'application/json'};
  if(action!=='register') headers.Authorization='Basic '+auth;
  if(body) headers['Content-Type']='application/json';
  let response;
  try {
    response=await fetch(baseURL+path,{method,headers,body:JSON.stringify(body),cache:'no-store',redirect:'error',signal:AbortSignal.timeout(20000)});
  } catch { throw Error(t('ارتباط با سرور برقرار نشد. آدرس سرور و تنظیمات CORS را بررسی کنید.')); }
  const raw=await response.text();
  let data;
  try {data=raw?JSON.parse(raw):null} catch {if(response.ok) throw Error(t('پاسخ سرور معتبر نیست'))}
  if(!response.ok){
    const reason={401:t('نام کاربری یا رمز اشتباه است'),403:t('دسترسی ندارید یا حساب تأیید نشده است'),404:t('اطلاعات پیدا نشد'),409:t('این عملیات در وضعیت فعلی ممکن نیست')}[response.status];
    throw Error([reason,data?.message,...Object.values(data?.errors||{})].filter(Boolean).join(' • ') || (''+t('خطای سرور')+' ')+response.status);
  }
  return data;
}
