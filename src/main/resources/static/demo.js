// Sample state lives only in this page.
let serial=100;
const full=u=>u.firstName+' '+u.lastName;
const users=[['سارا','احمدی','sara','TEACHER'],['علی','مرادی','ali','STUDENT'],['ندا','نوری','neda','STUDENT'],['امیر','رضایی','amir','TEACHER']].map(([firstName,lastName,username,role],i)=>({id:i+1,firstName,lastName,username,role,status:i===2?'PENDING':'APPROVED'}));
const courses=['برنامه نویسی پیشرفته','ساختمان داده','طراحی وب','پایگاه داده'].map((title,i)=>({title,id:i+1,startDate:'2026-09-23',endDate:'2027-01-20',teacherId:1,students:[2]}));
const exams=[],bank=[],links=[],attempts=[];
for(const c of courses){
  const courseId=c.id;
  const [title,correct,other]=[['انواع داده','int','class'],['ساختار خطی','صف','درخت'],['زبان نشانه‌گذاری','HTML','CSS'],['زبان پرس‌وجو','SQL','JSON']][courseId-1];
  const q={id:++serial,courseId,title,type:'MULTIPLE_CHOICE',questionText:'کدام گزینه نمونه‌ای از «'+title+'» است؟',options:[correct,other].map((optionText,i)=>({id:++serial,optionText,correct:!i}))};
  const essay={id:++serial,courseId,title:'کاربرد عملی',questionText:'یک مثال از کاربرد '+c.title+' در یک فروشگاه آنلاین بنویسید.',type:'ESSAY'};
  bank.push(q,essay);
  for(const title of ['آزمون میان‌ترم','تمرین فصل اول']){
    const examId=++serial;
    exams.push({id:examId,courseId,title,durationMinutes:title.includes('تمرین')?15:45,description:'به هر دو پرسش پاسخ دهید.'});
    for(const question of [q,essay]) links.push({id:++serial,examId,question,points:10});
  }
}
// Only translate built-in examples. Keep edited content and new records intact.
const sampleFields=[];
for(const obj of [...users,...courses,...exams,...bank,...bank.flatMap(q=>q.options||[])]){
 for(const [key,value] of Object.entries(obj)){
  if(typeof value==='string' && Object.hasOwn(english,value))sampleFields.push({obj,key,value,last:value});
 }
}
function translateSamples(){
 for(const field of sampleFields){
  const {obj,key,value,last}=field;
  if(obj[key]===last) obj[key]=field.last=t(value);
 }
}
translateSamples();
function simulate(op,p,b){
  const {courseId,examId,attemptId,id,questionId,examQuestionId}=p;
  const find=(arr,key)=>arr.find(x=>x.id===key);
  const remove=(arr,item)=>{if(item)arr.splice(arr.indexOf(item),1)};
  const add= (arr,values)=>{const item={id:++serial,...values};arr.push(item);return item};
  const c=find(courses,id||courseId),u=find(users,id),a=find(attempts,attemptId);
  const items=links.filter(l=>l.examId===(examId||a?.examId));
  const totalPoints=items.reduce((s,x)=>s+x.points,0);
  for(const t of attempts)if(t.status==='IN_PROGRESS'&&Date.now()>=t.end)t.status='EXPIRED';
  const essays=()=>items.filter(x=>x.question.type==='ESSAY').map(x=>({examQuestionId:x.id,questionText:x.question.questionText,questionTitle:x.question.title,maxPoints:x.points,essayAnswer:a.saved[x.question.id]?.essayAnswer,awardedPoints:a.grades[x.id]}));
  switch(op){
    case 'getAllUsers':return users;
    case 'rejectUser':case 'approveUser':u.status=op==='approveUser'?'APPROVED':'REJECTED';return u;
    case 'updateUser':return Object.assign(u,b);
    case 'changePassword':throw Error(t('تغییر رمز فقط در اتصال واقعی امکان‌پذیر است.'));
    case 'getAllCourses':return courses;
    case 'getMyCourses':return courses.filter(x=>x.teacherId===1);
    case 'getMyCourses_1':return courses.filter(x=>x.students.includes(2));
    case 'createCourse':return add(courses,{...b,students:[]});
    case 'updateCourse':case 'assignTeacher':case 'changeTeacher':return Object.assign(c,b);
    case 'deleteCourse':return remove(courses,c);
    case 'getCourseStudents':return users.filter(x=>c.students.includes(x.id));
    case 'enrollStudent':return c.students.push(b.studentId);
    case 'removeStudent':return remove(c.students,p.studentId);
    case 'getMyExams':case 'getCourseExams':return exams.filter(x=>x.courseId===courseId);
    case 'createExam':return add(exams,{courseId,...b});
    case 'updateExam':return Object.assign(find(exams,examId),b);
    case 'deleteExam':return remove(exams,find(exams,examId));
    case 'getMyQuestions':return bank.filter(x=>x.courseId===courseId);
    case 'deleteQuestion':
      if(links.some(x=>x.question.id===questionId))throw Error(t('این سؤال در آزمون استفاده شده است.'));
      return remove(bank,find(bank,questionId));
    case 'createMultipleChoiceQuestion':case 'updateMultipleChoiceQuestion':case 'createEssayQuestion':case 'updateEssayQuestion':
      b.options?.forEach(o=>o.id??=++serial);
      return questionId?Object.assign(find(bank,questionId),b):add(bank,{courseId,...b,type:b.options?'MULTIPLE_CHOICE':'ESSAY'});
    case 'getExamQuestions':return {questions:items,totalPoints};
    case 'addQuestionToExam':return add(links,{examId,points:b.points,question:find(bank,b.questionId)});
    case 'removeQuestionFromExam':return remove(links,find(items,examQuestionId));
    case 'updateExamQuestionPoints':return Object.assign(find(items,examQuestionId),b);
    case 'getParticipants':return {participants:attempts.filter(x=>x.examId===examId).map(t=>({...users[1],attemptId:t.id,status:t.status}))};
    case 'getEssayAnswers':return {answers:essays()};
    case 'gradeEssayAnswer':return a.grades[examQuestionId]=b.awardedPoints;
    case 'startExam':
      if(!items.length||attempts.some(t=>t.examId===examId))throw Error(t('آزمون خالی است یا قبلاً شروع شده است.'));
      return add(attempts,{courseId,examId,end:Date.now()+find(exams,examId).durationMinutes*60000,status:'IN_PROGRESS',saved:{},grades:{}});
    case 'getAttemptStatus':
      if(!a)throw Error(t('شناسه پیدا نشد'));
      return {...a,remainingSeconds:Math.max(0,Math.ceil((a.end-Date.now())/1000))};
    case 'getAttemptQuestions':return {questions:items.map(({question:q},i)=>({...q,questionId:q.id,questionNumber:i+1,options:q.options?.map(o=>({...o,optionId:o.id}))}))};
    case 'getSavedAnswers':return Object.values(a.saved);
    case 'saveAnswer':case 'submitExam':
      if(a.status!=='IN_PROGRESS')throw Error(t('زمان آزمون تمام شده است'));
      if(op==='submitExam')return a.status='SUBMITTED';
      return a.saved[questionId]={questionId,...b};
    case 'getFinalResult':
      if(essays().some(x=>x.awardedPoints==null))throw Error(t('پاسخ‌های تشریحی هنوز تصحیح نشده‌اند.'));
      const awardedPoints=items.reduce((s,x)=>s+(a.grades[x.id]??(x.question.options?.some(o=>o.correct&&a.saved[x.question.id]?.selectedOptionId===o.id)?x.points:0)),0);
      return {awardedPoints,maxPoints:totalPoints,percentage:100*awardedPoints/totalPoints};
    default:throw Error(op);
  }
}
