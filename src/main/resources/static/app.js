'use strict';
const $=s=>document.querySelector(s), app=$('#app'),modal=$('#modal');
const esc=x=>String(x??'').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const num=n=>Number(n).toLocaleString(locale(),{maximumFractionDigits:3});
const date=d=>new Date(d+'T12:00').toLocaleDateString(locale(),{day:'numeric',month:'long',year:'numeric'});
const roles=()=>({TEACHER:t('استاد'),STUDENT:t('دانشجو'),ADMIN:t('مدیر')});
const states=()=>({APPROVED:t('تأیید شده'),PENDING:t('در انتظار'),REJECTED:t('رد شده'),IN_PROGRESS:t('در حال آزمون'),SUBMITTED:t('تحویل شده'),EXPIRED:t('زمان تمام شده')});
const icons={
 home:'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
 book:'M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14',
 exam:'M8 5H5v16h14V5h-3 M9 3h6v4H9z M8 12h8 M8 16h5',
 bank:'M3 7l9-4 9 4-9 4z M3 12l9 4 9-4 M3 17l9 4 9-4',
 grade:'M4 13v8h16v-8 M8 12l3 3 9-10-3-3-9 10-1 4 4-1',
 people:'M15 8a4 4 0 1 1-8 0 4 4 0 1 1 8 0 M3 21v-2q0-5 8-5t8 5v2 M18 4q6 4 0 8 M20 15q3 1 2 6',
 exit:'M10 3H4v18h6 M9 12h13l-5-5 M22 12l-5 5',
 plus:'M12 4v16 M4 12h16',back:'M20 12H4l7-7 M4 12l7 7',
 calendar:'M3 5h18v16H3z M3 10h18 M8 3v4 M16 3v4',
 cap:'M1 9l11-6 11 6-11 6z M5 12v5q7 6 14 0v-5 M22 10v7',
 clock:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0 M12 6v6l4 2',
 code:'M7 6l-6 6 6 6 M17 6l6 6-6 6 M14 3l-4 18',
 db:'M3 6a9 3 0 1 0 18 0 9 3 0 1 0-18 0v12a9 3 0 1 0 18 0V6 M3 12a9 3 0 1 0 18 0',
 web:'M2 4h20v16H2z M2 9h20 M6 6.5h1'
};
const icon=k=>`<svg aria-hidden="true" viewBox="0 0 24 24"><path d="${icons[k]}"/></svg>`;
let handlers=[],coursesList=[],course,exam,page='home',people=[],room=null,version=0,toastTimer;
const admin=()=>role==='ADMIN',teacher=()=>role==='TEACHER';
const navs=()=>({home:t('پیشخوان'),book:admin()?t('مدیریت درس‌ها'):t('درس‌های من'),...(admin()?{people:t('کاربران'),grade:t('تغییر رمز عبور')}:{exam:t('آزمون‌ها'),...(teacher()?{bank:t('بانک سؤالات'),grade:t('تصحیح آزمون')}:{grade:t('نتایج و ادامه آزمون')})})});
const btn=(label,fn,cls='',attrs='')=>`<button type="button" class="${cls}" data-action="${handlers.push(fn)-1}" ${attrs}>${label}</button>`;
function notify(msg){
  clearTimeout(toastTimer);
  const el=$('#toast');el.hidden=false;el.textContent=msg;
  toastTimer=setTimeout(()=>el.hidden=true,4500);
}
function report(err){
  if(modal.open&&$('#error'))$('#error').textContent=err.message;
  else notify(err.message);
}
document.addEventListener('click',async e=>{
  const b=e.target.closest('[data-action]');if(!b||b.disabled)return;
  b.disabled=true;
  try{await handlers[b.dataset.action](b)}catch(err){report(err)}finally{b.disabled=false}
});
const field=(key,label,val='',type='text',extra='')=>`<label>${label}<input required name="${key}" type="${type}" value="${esc(val)}" ${extra}></label>`;
const area=(key,label,val='',limit=10000)=>`<label>${label}<textarea dir="auto" required maxlength="${limit}" name="${key}">${esc(val)}</textarea></label>`;
const select=(key,label,list,val)=>`<label>${label}<select required name="${key}">${list.map(([id,n])=>`<option value="${esc(id)}" ${id==val?'selected':''}>${esc(n)}</option>`).join('')}</select></label>`;
const titleField=o=>field('title',t('عنوان'),o?.title,'text','minlength="3" maxlength="150"');
const points=(n=1,max='')=>field('points',t('نمره'),n,'number',`step="any" min="0.01" max="${max}"`);
const roleField=(r,all=false)=>select('role',t('نقش'),Object.entries(roles()).filter(([k])=>all||k!=='ADMIN'),r);
const userField=u=>field('username',t('نام کاربری'),u?.username,'text','dir="ltr" minlength="4" maxlength="30"');
const userFields=u=>field('firstName',t('نام'),u?.firstName,'text','minlength="2" maxlength="50"')+field('lastName',t('نام خانوادگی'),u?.lastName,'text','minlength="2" maxlength="50"')+userField(u)+roleField(u?.role);
const password=(key='password',name=t('رمز عبور'))=>field(key,name,'','password','dir="ltr"');
function form(title,content,submit,cta=t('ذخیره')){
  modal.innerHTML=`<form><div class="line"><h2>${title}</h2>${btn('×',()=>modal.close(),'close',('aria-label="'+t('بستن')+'"'))}</div>${content}<div id="error" role="alert"></div><button class="primary">${cta}</button></form>`;
  modal.showModal();
  modal.querySelector('form').onsubmit=async e=>{
    e.preventDefault();const f=e.target,save=f.querySelector('.primary');
    if(save.disabled)return;
    const d=Object.fromEntries(new FormData(f));
    save.disabled=true;$('#error').textContent='';
    try{
      for(const k in d)if(!/password/i.test(k)){d[k]=d[k].trim();if(!d[k])throw Error(t('فیلد خالی مجاز نیست.'))}
      if(await submit(d,f)!==false)modal.close();
    }catch(err){report(err)}finally{save.disabled=false}
  };
}
const confirmAction=(title,text,fn,cta=t('تأیید نهایی'))=>form(title,`<p>${esc(text)}</p>`,fn,cta);
const brand=()=>`<div class="brand">${icon('cap')} ${t('سنجا')}</div>`;
const source=()=>({ADMIN:'getAllCourses',TEACHER:'getMyCourses',STUDENT:'getMyCourses_1'})[role];
let detailView=null;
function languageButton(){
 const label=language==='fa'?'English':'فارسی';
 return btn(label,switchLanguage,'language','lang="'+(language==='fa'?'en':'fa')+'" aria-label="'+t('تغییر زبان')+' / '+label+'"');
}
async function switchLanguage(){
 const formEl=$('#login');
 const view=$('#view');
 const scrollY=window.scrollY;
 setLanguage(language==='fa'?'en':'fa');
 translateSamples();
 $('#toast').hidden=true;
 if(formEl){
   const {role:choice,username,password}=formEl.elements;
   login();
   const fields=$('#login').elements;
   fields.role.value=choice.value;
   fields.username.value=username.value;
   fields.password.value=password.value;
 }else if(room){
   // Move the existing exam nodes, preserving unsent edits, timers and event handlers.
   shell(true);
   $('#view').replaceWith(view);
   room.translate();
 }else if(detailView){
   shell();
   await detailView();
 }else{
   await refresh();
 }
 window.scrollTo(0,scrollY);
}
function canLeave(){
 if(!room)return true;
 if(room.pending.size||room.failed.size){
   notify(t('پیش از خروج، پاسخ‌های در حال ذخیره یا ناموفق را بررسی کنید.'));
   return false;
 }
 return window.confirm(t('از صفحه آزمون خارج می‌شوید؟ زمان آزمون همچنان ادامه دارد.'));
}
function login(){
  if(!canLeave())return;
  stopRoom();detailView=null;auth='';demo=false;handlers=[];version++;
  app.innerHTML=`<div class="login"><section><div class="line">${brand()}${languageButton()}</div><h1>${t('ورود به سامانه آزمون')}</h1><form id="login">${roleField(role,true)+userField()+password()}<p id="loginError"></p><button class="primary">${t('ورود')}</button></form>
  ${btn(t('ثبت‌نام دانشجو یا استاد'),register,'link')}${btn(t('مشاهده نسخه نمایشی'),()=>enterDemo($('#login').elements.role.value))}</section></div>`;
  $('#login').onsubmit=async e=>{
    e.preventDefault();const f=e.target,d=Object.fromEntries(new FormData(f));
    role=d.role;username=d.username.trim();
    auth=btoa(Array.from(new TextEncoder().encode(username+':'+d.password),x=>String.fromCharCode(x)).join(''));
    app.querySelectorAll('button, input, select').forEach(el=>el.disabled=true);
    try{const data=await request(source());await go('home',data)}
    catch(err){auth='';$('#loginError').textContent=err.message}
    finally{if(f.isConnected)app.querySelectorAll('button, input, select').forEach(el=>el.disabled=false)}
  };
}
function register(){
 form(t('ثبت‌نام'),userFields()+password()+('<small>'+t('نام کاربری ۴ تا ۳۰ کاراکتر با حرف کوچک انگلیسی شروع شود. رمز ۸ تا ۶۴ کاراکتر و بدون فاصله باشد.')+'</small>'),async d=>{
  await request('register',{},d);notify(t('ثبت‌نام انجام شد. پس از تأیید مدیر وارد شوید.'));
 },t('ثبت درخواست'));
}
function enterDemo(r){role=r;auth='';username='demo';demo=true;return go('home')}
function shell(preserve=false){
  if(!preserve)handlers=[];
  const name=demo?(admin()?t('مدیر سامانه'):full(users[teacher()?0:1])):username;
  app.innerHTML=`<aside>${brand()}<small>${t('سامانه آزمون آنلاین')}</small><nav>${Object.entries(navs()).map(([k,v])=>btn(icon(k)+v,()=>go(k),page===k?'active':'')).join('')}</nav>
  <div class="bottom">${btn(icon('exit')+(demo?t('ورود به سامانه'):t('خروج از حساب')),login)}</div></aside>
  <main><header><h2>${navs()[page]}</h2><div class="actions">${languageButton()}${demo?select('demo',t('نمایشی'),Object.entries(roles()),role):''}<div class="profile"><i>${esc(name[0])}</i><div>${esc(name)}<small>${roles()[role]}</small></div></div></div></header>
  <article id="view"><p>${t('در حال دریافت اطلاعات…')}</p></article></main>`;
  if(demo)$('[name=demo]').onchange=e=>{
   if(canLeave()){stopRoom();enterDemo(e.target.value)}
   else e.target.value=role;
  };
}
const cp=()=>({courseId:course.id}),ep=()=>({...cp(),examId:exam.id});
const getExams=c=>request(teacher()?'getMyExams':'getCourseExams',{courseId:c.id});
const empty=(msg=t('هنوز موردی ثبت نشده است.'))=>`<p class="empty">${msg}</p>`;
const row=(text,actions='',detail='',ico='')=>`<div class="row">${ico}<div class="grow"><strong dir="auto">${text}</strong>${detail?`<small>${detail}</small>`:''}</div><div class="actions">${actions}</div></div>`;
const panel=(title,body,act='')=>`<section><div class="line"><h2>${title}</h2>${act}</div>${body||empty()}</section>`;
const addBtn=(title,fn)=>btn(icon('plus')+title,fn,'primary');
const badge=s=>`<span class="badge ${s}">${states()[s]}</span>`;
const draw=html=>$('#view').innerHTML=html;
const symbol=(i,k)=>`<i class="c${i%4}">${icon(k||['code','bank','web','db'][i%4])}</i>`;
const refresh=()=>go(page);
async function go(next='home',initial){
  if(!canLeave())return;
  stopRoom();detailView=null;page=next;
  const token=++version;
  shell();
  try{
    const list=initial||await request(source());
    if(token!==version)return;
    coursesList=list;
    course=list.find(x=>x.id===course?.id)||list[0];
    if(admin()){const data=await request('getAllUsers');if(token===version)people=data;}
    if(token!==version)return;
    if(page==='home')return await dashboard(token);
    if(page==='book')return draw(coursePanel());
    if(admin())return page==='people'?userList():changePassword();
    if(page==='grade'&&!teacher())return historyView();
    if(!course)return draw(empty(t('درسی برای شما ثبت نشده است.')));
    const items=await (page==='bank'?request('getMyQuestions',cp()):getExams(course));
    if(token!==version)return;
    draw(`<div class="picker">${select('course',t('درس'),list.map(c=>[c.id,c.title]),course.id)}</div>`+(page==='bank'?bankPanel(items):examPanel(items)));
    $('[name=course]').onchange=e=>{course=list.find(x=>x.id==e.target.value);refresh()};
  }catch(err){if(token===version)draw(panel(t('دریافت اطلاعات ناموفق بود'),esc(err.message),btn(t('تلاش دوباره'),refresh)))}
}
async function dashboard(token){
  const list=coursesList;
  const counts=admin()?[]:await Promise.all(list.map(async c=>[(await getExams(c)).length,teacher()?(await request('getMyQuestions',{courseId:c.id})).length:0]));
  if(token!==version)return;
  const stats=[['book',t('درس‌ها'),list.length],...(admin()?[['people',t('کاربران'),people.length],['people',t('در انتظار تأیید'),people.filter(x=>x.status==='PENDING').length]]:[['exam',t('آزمون‌ها'),counts.reduce((s,x)=>s+x[0],0)],teacher()?['bank',t('سؤالات'),counts.reduce((s,x)=>s+x[1],0)]:['grade',t('تلاش‌های این دستگاه'),records().length]])];
  draw(`<div class="hero"><div><span>${icon('calendar')} ${new Date().toLocaleDateString(locale(),{weekday:'long',day:'numeric',month:'long',year:'numeric'})}</span>
  <h1>${t('سلام،')} ${esc(demo?(admin()?t('مدیر'):users[teacher()?0:1].firstName):username)}!</h1>
  <p>${admin()?t('درس‌ها و درخواست‌های عضویت را مدیریت کنید.'):teacher()?t('برای کدام درس آزمون طراحی می‌کنید؟'):t('برای شرکت در آزمون، درس خود را انتخاب کنید.')}</p>
  ${admin()?addBtn(t('افزودن درس'),()=>courseForm()):teacher()&&course?addBtn(t('ساخت آزمون'),()=>examForm()):btn((''+t('مشاهده آزمون‌ها')+' ')+icon('back'),()=>go('exam'),'primary')}</div></div>
  <div class="stats">${stats.map(([k,label,n],i)=>btn(symbol(i,k)+`<div><small>${label}</small><b>${num(n)}</b></div>`+icon('back'),()=>go(k),'stat')).join('')}</div>${coursePanel(counts)}`);
}
function coursePanel(counts=[]){
  return panel(navs().book,coursesList.map((c,i)=>row(esc(c.title),
  admin()?btn(t('اعضا و استاد'),()=>members(c))+btn(t('ویرایش'),()=>courseForm(c))+del('deleteCourse',{id:c.id},c.title):
  (counts[i]?`<small>${num(counts[i][0])} ${language==='en'&&counts[i][0]!==1?t('تعداد آزمون‌ها'):t('آزمون')}</small>`:'')+btn(t('آزمون‌ها')+icon('back'),()=>{course=c;return go('exam')},'link'),
  date(c.startDate)+(' '+t('تا')+' ')+date(c.endDate),symbol(i))).join(''),admin()?addBtn(t('درس جدید'),()=>courseForm()):page==='home'?btn((''+t('همه درس‌ها')+' ')+icon('back'),()=>go('book'),'link'):'');
}
function del(op,p,title,after=refresh){
  return btn(t('حذف'),()=>confirmAction(t('تأیید حذف'),`${language==='en'?'Remove “'+title+'”?':'«'+title+'» '+t('حذف شود؟')}`,async()=>{await request(op,p);await after()},t('حذف')),'danger');
}
async function save(op,p,b,after=refresh){
 await request(op,p,b);notify(t('تغییرات ذخیره شد.'));await after();
}

// Administration
function courseForm(c){
 form(c?t('ویرایش درس'):t('درس جدید'),titleField(c)+field('startDate',t('شروع (میلادی)'),c?.startDate,'date')+field('endDate',t('پایان (میلادی)'),c?.endDate,'date'),d=>{
   if(d.endDate<d.startDate)throw Error(t('تاریخ پایان قبل از شروع است.'));
   return save(c?'updateCourse':'createCourse',{id:c?.id},d);
 });
}
async function members(c){
 detailView=()=>members(c);
 const courseId=c.id,id=c.id,students=await request('getCourseStudents',{courseId});
 const approved=r=>people.filter(u=>u.role===r&&u.status==='APPROVED'&&u.id!==c.teacherId&&!students.some(s=>s.id===u.id)).map(u=>[u.id,full(u)+' ('+u.username+')']);
 const assign=(isTeacher)=>{
   const key=isTeacher?'teacherId':'studentId',list=approved(isTeacher?'TEACHER':'STUDENT');
   if(!list.length)return notify(t('کاربر تأییدشده دیگری وجود ندارد.'));
   form(t('انتخاب کاربر'),select(key,t('نام و نام کاربری'),list),d=>save(isTeacher?(c.teacherId?'changeTeacher':'assignTeacher'):'enrollStudent',{id},{[key]:+d[key]},async()=>{
     if(isTeacher)c.teacherId=+d[key];await members(c)
   }));
 };
 const tutor=people.find(u=>u.id===c.teacherId);
 draw(panel(esc(c.title),row(t('استاد درس'),btn(c.teacherId?t('تغییر استاد'):t('انتخاب استاد'),()=>assign(true)),tutor?esc(full(tutor)):t('تعیین نشده')),btn(t('بازگشت'),refresh))+panel(t('دانشجویان'),students.map(s=>row(esc(full(s)),del('removeStudent',{courseId,studentId:s.id},full(s),()=>members(c)),esc(s.username))).join(''),addBtn(t('افزودن دانشجو'),()=>assign(false))));
}
function userList(){
 draw(panel(t('مدیریت کاربران'),`<div class="filters"><input placeholder="${t('جستجوی نام یا نام کاربری')}" aria-label="${t('جستجو')}">${select('filter',t('نقش'),[['',t('همه')],...Object.entries(roles())])}</div><div id="results"></div>`));
 const filter=()=>{
  const q=$('.filters input').value.trim().toLowerCase(),r=$('.filters select').value;
  $('#results').innerHTML=people.filter(u=>(!r||u.role===r)&&(full(u)+' '+u.username).toLowerCase().includes(q)).map(u=>{
    const id=u.id;
    return row(esc(full(u)),badge(u.status)+(u.status==='PENDING'?btn(t('تأیید'),()=>save('approveUser',{id}),'primary')+btn(t('رد'),()=>confirmAction(t('رد درخواست'),full(u),()=>save('rejectUser',{id})),'danger'):'')+(u.role==='ADMIN'?'':btn(t('ویرایش'),()=>form(t('ویرایش کاربر'),userFields(u),d=>save('updateUser',{id},d)))),roles()[u.role]+' • '+esc(u.username));
  }).join('')||empty();
 };
 $('.filters').oninput=filter;filter();
}
function changePassword(){
 draw(panel(t('امنیت حساب'),row(t('رمز عبور مدیر'),btn(t('تغییر رمز'),()=>form(t('تغییر رمز عبور'),password('currentPassword',t('رمز فعلی'))+password('newPassword',t('رمز جدید (۸ تا ۶۴ کاراکتر)')),d=>save('changePassword',{},d,login))))));
}

// Teaching
function examPanel(items){
 const grading=page==='grade';
 return panel(grading?t('انتخاب آزمون برای تصحیح'):t('آزمون‌های درس'),items.map(e=>{
   const record=teacher()?null:records().find(t=>t.examId===e.id);
   return row(esc(e.title),teacher()?(grading?btn(t('شرکت‌کنندگان'),()=>{exam=e;return participants()},'primary'):
   btn(t('سؤالات و بارم'),()=>{exam=e;return questions()},'primary')+btn(t('ویرایش'),()=>examForm(e))+del('deleteExam',{...cp(),examId:e.id},e.title)):
   record?btn(t('ادامه یا نتیجه'),()=>openAttempt(record.id),'primary'):btn(t('شروع آزمون'),()=>begin(e),'primary'),
   num(e.durationMinutes)+(' '+t('دقیقه •')+' ')+esc(e.description),symbol(1,'exam'));
 }).join(''),teacher()&&!grading?addBtn(t('آزمون جدید'),()=>examForm()):'');
}
function examForm(e){
 form(e?t('ویرایش آزمون'):t('ساخت آزمون'),(!e?select('courseId',t('درس'),coursesList.map(c=>[c.id,c.title]),course.id):'')+titleField(e)+area('description',t('توضیحات'),e?.description,5000)+field('durationMinutes',t('مدت (دقیقه)'),e?.durationMinutes||30,'number','min="1"'),async d=>{
  if(!e)course=coursesList.find(c=>c.id==d.courseId);
  delete d.courseId;d.durationMinutes=+d.durationMinutes;
  await save(e?'updateExam':'createExam',{...cp(),examId:e?.id},d,()=>go('exam'));
 });
}
const typeName=q=>q.type==='ESSAY'?t('تشریحی'):t('چندگزینه‌ای');
function bankPanel(items){
 return panel(t('بانک سؤالات'),items.map(q=>row(esc(q.title),btn(t('مشاهده و ویرایش'),()=>questionForm(q))+del('deleteQuestion',{...cp(),questionId:q.id},q.title),typeName(q)+' • '+esc(q.questionText))).join(''),
 `<div class="actions">${addBtn(t('تشریحی'),()=>questionForm())+addBtn(t('چندگزینه‌ای'),()=>questionForm(null,true))}</div>`);
}
function questionForm(q,multi=q?.type==='MULTIPLE_CHOICE'){
 let index=0;
 const opt=o=>`<div class="option"><input type="radio" name="correct" required value="${++index}" aria-label="${t('گزینه درست')}" ${o?.correct?'checked':''}><input required maxlength="5000" placeholder="${t('متن گزینه')}" data-id="${o?.id||''}" value="${esc(o?.optionText)}">${btn('×',b=>b.parentElement.remove(),'close')}</div>`;
 form(multi?t('سؤال چندگزینه‌ای'):t('سؤال تشریحی'),titleField(q)+area('questionText',t('صورت سؤال'),q?.questionText)+(multi?`<small>${t('پاسخ درست را علامت بزنید.')}</small><div id="opts">${(q?.options||[null,null,null,null]).map(opt).join('')}</div>${btn(t('افزودن گزینه'),()=>$('#opts').insertAdjacentHTML('beforeend',opt()))}`:''),d=>{
   if(multi){
    d.options=Array.from(document.querySelectorAll('#opts .option'),el=>{
      const input=el.querySelector('[data-id]');
      return {optionText:input.value.trim(),correct:el.firstChild.checked,...(input.dataset.id?{id:+input.dataset.id}:{})};
    });
    if(d.options.length<2||d.options.some(o=>!o.optionText)||!d.options.some(o=>o.correct))throw Error(t('حداقل دو گزینه و یک پاسخ درست لازم است.'));
    delete d.correct;
   }
   return save((q?'update':'create')+(multi?'MultipleChoice':'Essay')+'Question',{...cp(),questionId:q?.id},d);
 });
}
async function questions(){
 detailView=()=>questions();
 const [data,all]=await Promise.all([request('getExamQuestions',ep()),request('getMyQuestions',cp())]);
 const available=all.filter(q=>!data.questions.some(l=>l.question.id===q.id));
 const attach=()=>available.length?form(t('افزودن از بانک'),select('questionId',t('سؤال'),available.map(q=>[q.id,q.title]))+points(),d=>save('addQuestionToExam',ep(),{questionId:+d.questionId,points:+d.points},questions)):notify(t('ابتدا سؤال جدیدی در بانک بسازید.'));
 draw(panel(esc(exam.title),row((''+t('جمع نمرات')+' ')+num(data.totalPoints),addBtn(t('سؤال از بانک'),attach)+btn(t('بانک سؤالات'),()=>go('bank')))+data.questions.map(x=>{
  const p={...ep(),examQuestionId:x.id};
  return row(esc(x.question.title),btn((''+t('بارم')+' ')+num(x.points),()=>form(t('ویرایش بارم'),points(x.points),d=>save('updateExamQuestionPoints',p,{points:+d.points},questions)))+del('removeQuestionFromExam',p,x.question.title+(' '+t('از آزمون')+''),questions),esc(x.question.questionText));
 }).join(''),btn(t('بازگشت'),refresh)));
}
async function participants(){
 detailView=()=>participants();
 const data=await request('getParticipants',ep());
 draw(panel(esc(exam.title),data.participants.map(person=>row(esc(full(person)),badge(person.status)+(person.status==='IN_PROGRESS'?'':btn(t('تصحیح'),()=>grade(person),'primary')),esc(person.username))).join('')||empty(t('هنوز کسی شرکت نکرده است.')),btn(t('بازگشت'),refresh)));
}
async function grade(person){
 detailView=()=>grade(person);
 const p={...ep(),attemptId:person.attemptId},data=await request('getEssayAnswers',p);
 draw(panel((''+t('پاسخ‌های')+' ')+esc(full(person)),data.answers.map(x=>row(esc(x.questionText),btn((''+t('نمره')+' ')+(x.awardedPoints==null?'—':num(x.awardedPoints))+(' '+t('از')+' ')+num(x.maxPoints),()=>form(t('ثبت نمره'),field('awardedPoints',t('نمره'),x.awardedPoints??0,'number',`min="0" step="any" max="${x.essayAnswer?.trim()?x.maxPoints:0}"`),d=>save('gradeEssayAnswer',{...p,examQuestionId:x.examQuestionId},{awardedPoints:+d.awardedPoints},()=>grade(person)))),esc(x.essayAnswer||t('بدون پاسخ')))).join('')||empty(t('سؤال تشریحی وجود ندارد.')),btn(t('بازگشت'),participants)));
}

// Student attempts
const cache=new Map();
const storageKey=()=>JSON.stringify(['sanja',baseURL,username]);
function records(){
 if(demo)return attempts;
 try{return cache.get(storageKey())||JSON.parse(localStorage.getItem(storageKey())||'[]')}catch{return []}
}
function remember(id,examId){
 if(demo)return;
 const key=storageKey(),list=[...records().filter(r=>r.id!==id),{id,examId}];
 cache.set(key,list);
 try{localStorage.setItem(key,JSON.stringify(list))}catch{notify(t('شناسه آزمون را یادداشت کنید. ذخیره مرورگر در دسترس نیست.'))}
}
function historyView(){
 draw(panel(t('تلاش‌های ثبت‌شده در این مرورگر'),records().map(r=>row((''+t('آزمون')+' ')+num(r.examId),btn(t('ادامه یا نتیجه'),()=>openAttempt(r.id),'primary'),(''+t('شناسه تلاش')+' ')+num(r.id))).join(''),btn(t('ورود با شناسه تلاش'),()=>form(t('بازیابی آزمون'),field('id',t('شناسه تلاش'),'','number','min="1"'),d=>openAttempt(+d.id),t('بررسی')))));
}
function begin(e){
 confirmAction(esc(e.title),`${num(e.durationMinutes)} ${t('دقیقه فرصت دارید. فقط یک بار می‌توانید آزمون را شروع کنید. زمان با خروج متوقف نمی‌شود.')}`,async()=>{
  const t=await request('startExam',{...cp(),examId:e.id});
  remember(t.id,e.id);modal.close();await openAttempt(t.id);
 },t('شروع آزمون'));
}
function stopRoom(){
 if(room){clearInterval(room.timer);clearInterval(room.sync);room=null}
}
async function openAttempt(attemptId){
 detailView=()=>openAttempt(attemptId);
 const token=++version;
 stopRoom();
 const p={attemptId},status=await request('getAttemptStatus',p);
 if(token!==version)return;
 remember(attemptId,status.examId);
 if(status.status==='IN_PROGRESS' && !(status.remainingSeconds>0)){
   draw(panel(t('زمان آزمون تمام شده است'),t('وضعیت نهایی هنوز از سرور دریافت نشده است.'),btn(t('بررسی دوباره'),()=>openAttempt(attemptId))));
   return;
 }
 if(status.status!=='IN_PROGRESS'){
  let result;
  try{
   const r=await request('getFinalResult',p);
   result=`<h1>${num(r.awardedPoints)} ${t('از')} ${num(r.maxPoints)}</h1><p>${num(r.percentage)}${t('٪')}</p>`;
  }catch(err){result=`<p>${t('نتیجه در دسترس نیست.')} ${esc(err.message)}</p>`+btn(t('بررسی مجدد'),()=>openAttempt(attemptId))}
  if(token===version)draw(panel((''+t('نتیجه آزمون')+' ')+num(status.examId),badge(status.status)+result,btn(t('بازگشت'),refresh)));
  return;
 }
 const deadline=Date.now()+status.remainingSeconds*1000;
 const [data,answers]=await Promise.all([request('getAttemptQuestions',p),request('getSavedAnswers',p)]);
 if(token!==version)return;
 const r=room={p,deadline,pending:new Map(),failed:new Set(),saved:new Set(answers.map(x=>x.questionId))};
 draw(panel((''+t('آزمون')+' ')+num(status.examId),`<div class="line"><small>${t('شناسه تلاش')} ${num(attemptId)}</small><b id="progress"></b></div>`+data.questions.map(q=>{
   const id=q.questionId,a=answers.find(x=>x.questionId===id);
   return `<div class="question" data-q="${id}"><h3>${num(q.questionNumber)}. ${esc(q.title)}</h3><p dir="auto">${esc(q.questionText)}</p>${q.type==='ESSAY'?`<textarea dir="auto" maxlength="10000" aria-label="${t('پاسخ تشریحی')}" placeholder="${t('پاسخ را اینجا بنویسید…')}">${esc(a?.essayAnswer)}</textarea>`:q.options.map(o=>`<label class="choice"><input type="radio" name="q${id}" value="${o.optionId}" ${a?.selectedOptionId===o.optionId?'checked':''}>${esc(o.optionText)}</label>`).join('')}<small>${a?t('ذخیره شد'):''}</small></div>`;
 }).join('')+`<div class="line">${btn(t('تحویل نهایی'),finish,'primary','id="finish"')}${btn(t('ذخیره مجدد پاسخ‌های ناموفق'),retry,'','id="retry" hidden')}</div>`,'<b id="timer" dir="ltr"></b>'));
 const boxes=[...document.querySelectorAll('.question')];
 function update(){
   if(room!==r)return;
   $('#progress').textContent=num(r.saved.size)+(' '+t('از')+' ')+num(boxes.length)+(' '+t('پاسخ ذخیره شده')+'');
   $('#retry').hidden=!r.failed.size;
 }
 function queue(box){
   const id=+box.dataset.q,txt=box.querySelector('textarea'),label=box.querySelector('small');
   const body=txt?{essayAnswer:txt.value}:{selectedOptionId:+box.querySelector(':checked').value};
   const prev=r.pending.get(id);
   if(prev)prev.wake();
   let wake;
   const wait=new Promise(resolve=>{wake=resolve;setTimeout(resolve,txt?550:0)});
   const task={wake};r.pending.set(id,task);
   label.textContent=t('در حال ذخیره…');r.failed.delete(id);update();
   task.done=(async()=>{
    await prev?.done;await wait;
    if(task!==r.pending.get(id))return;
    try{
     await request('saveAnswer',{attemptId,questionId:id},body);
     if(task===r.pending.get(id)){
       if(txt&&!txt.value.trim())r.saved.delete(id);else r.saved.add(id);
       label.textContent=t('ذخیره شد');
     }
    }catch(err){if(task===r.pending.get(id)){label.textContent=(''+t('ذخیره نشد •')+' ')+err.message;r.failed.add(id)}}
    finally{if(task===r.pending.get(id))r.pending.delete(id);update()}
   })();
 }
 function retry(){boxes.filter(b=>r.failed.has(+b.dataset.q)).forEach(queue)}
 for(const box of boxes)box.oninput=()=>queue(box);
 async function finish(){
   for(const job of r.pending.values())job.wake();
   await Promise.all([...r.pending.values()].map(t=>t.done));
   if(room!==r)return;
   if(r.failed.size||r.pending.size)throw Error(t('ابتدا از ذخیره پاسخ‌ها مطمئن شوید.'));
   confirmAction(t('تحویل نهایی'),num(boxes.length-r.saved.size)+(' '+t('سؤال بی‌پاسخ است. پس از تحویل امکان ویرایش ندارید.')+''),async()=>{
     await request('submitExam',p);modal.close();stopRoom();
     draw(panel(t('آزمون تحویل شد'),t('در حال دریافت نتیجه…'),btn(t('بررسی نتیجه'),()=>openAttempt(attemptId))));
     await openAttempt(attemptId);
   },t('تحویل قطعی'));
 }
 function tick(){
   if(room!==r)return;
   const s=Math.max(0,Math.ceil((r.deadline-Date.now())/1000));
   $('#timer').textContent=[Math.floor(s/60),s%60].map(x=>num(x).padStart(2,t('۰'))).join(':');
   if(!s){
     modal.close();stopRoom();
     draw(panel(t('پایان زمان آزمون'),t('در حال بررسی وضعیت…'),btn(t('بررسی وضعیت'),()=>openAttempt(attemptId))));
     openAttempt(attemptId).catch(report);
   }
 }
 r.timer=setInterval(tick,1000);
 r.sync=setInterval(async()=>{
   try{const state=await request('getAttemptStatus',p);
   if(room===r)r.deadline=Date.now()+(state.status==='IN_PROGRESS'?state.remainingSeconds:0)*1000}
   catch{if(room===r)notify(t('همگام‌سازی زمان انجام نشد. اتصال را بررسی کنید.'))}
 },30000);
 r.translate=()=>{
   $('#view h2').textContent=t('آزمون')+' '+num(status.examId);
   $('#progress').previousElementSibling.textContent=t('شناسه تلاش')+' '+num(attemptId);
   $('#finish').textContent=t('تحویل نهایی');
   $('#retry').textContent=t('ذخیره مجدد پاسخ‌های ناموفق');
   boxes.forEach((box,i)=>{
     const q=data.questions[i];
     const sample=demo?bank.find(x=>x.id===q.questionId):null;
     box.querySelector('h3').textContent=num(q.questionNumber)+'. '+(sample||q).title;
     if(sample){
       box.querySelector('p').textContent=sample.questionText;
       box.querySelectorAll('.choice').forEach((el,j)=>el.lastChild.textContent=sample.options[j].optionText);
     }
     const txt=box.querySelector('textarea');
     if(txt){
       txt.placeholder=t('پاسخ را اینجا بنویسید…');
       txt.setAttribute('aria-label',t('پاسخ تشریحی'));
     }
     const label=box.querySelector('small');
     if(r.pending.has(q.questionId))label.textContent=t('در حال ذخیره…');
     else if(r.failed.has(q.questionId))label.textContent=t('ذخیره نشد •')+' '+t('تلاش دوباره');
     else if(label.textContent)label.textContent=t('ذخیره شد');
   });
   update();tick();
 };
 update();tick();
}
window.addEventListener('beforeunload',e=>{if(room&&(room.pending.size||room.failed.size)){e.preventDefault();e.returnValue=''}});
login();
