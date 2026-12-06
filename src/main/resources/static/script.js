let transactions=[];
const API='/api/transactions';
const authSection=document.getElementById('authSection'),appSection=document.getElementById('appSection');
const authForm=document.getElementById('authForm'),authTitle=document.getElementById('authTitle'),authMessage=document.getElementById('authMessage');
const authSubmit=document.getElementById('authSubmit'),authSwitch=document.getElementById('authSwitch'),authSwitchText=document.getElementById('authSwitchText');
const emailInput=document.getElementById('email'),passwordInput=document.getElementById('password'),currentEmail=document.getElementById('currentEmail');
const logoutButton=document.getElementById('logoutButton'),transactionForm=document.getElementById('transactionForm');
const descInput=document.getElementById('desc'),amountInput=document.getElementById('amount'),typeInput=document.getElementById('type');
const transactionList=document.getElementById('transactionList'),totalIncomeEl=document.getElementById('totalIncome');
const totalExpenseEl=document.getElementById('totalExpense'),balanceEl=document.getElementById('totalBalance');
let registerMode=false;
function cookie(name){const item=document.cookie.split('; ').find(v=>v.startsWith(name+'='));return item?decodeURIComponent(item.substring(name.length+1)):null}
async function refreshCsrf(){const r=await fetch('/api/auth/csrf');if(!r.ok)throw new Error('Unable to initialise secure session');await r.json()}
async function apiFetch(url,options={}){
 const method=(options.method||'GET').toUpperCase(),headers=new Headers(options.headers||{});
 if(!['GET','HEAD','OPTIONS','TRACE'].includes(method)){if(!cookie('XSRF-TOKEN'))await refreshCsrf();headers.set('X-XSRF-TOKEN',cookie('XSRF-TOKEN'))}
 return fetch(url,{...options,headers,credentials:'same-origin'});
}
async function errorText(response){try{const d=await response.json();if(d.errors)return Object.values(d.errors).join(', ');return d.detail||d.message||'Request failed'}catch{return 'Request failed ('+response.status+')'}}
function showAuth(message=''){authSection.hidden=false;appSection.hidden=true;authMessage.textContent=message}
function showApp(email){authSection.hidden=true;appSection.hidden=false;currentEmail.textContent=email}
function setMode(register){registerMode=register;authTitle.textContent=register?'Create Account':'Login';authSubmit.textContent=register?'Register':'Login';authSwitchText.textContent=register?'Already registered?':'New here?';authSwitch.textContent=register?'Login':'Create an account';passwordInput.autocomplete=register?'new-password':'current-password';authMessage.textContent=''}
authSwitch.addEventListener('click',()=>setMode(!registerMode));
authForm.addEventListener('submit',async e=>{
 e.preventDefault();authSubmit.disabled=true;authMessage.textContent='';
 const body=JSON.stringify({email:emailInput.value.trim(),password:passwordInput.value});
 try{
  if(registerMode){const r=await apiFetch('/api/auth/register',{method:'POST',headers:{'Content-Type':'application/json'},body});if(!r.ok)throw new Error(await errorText(r));}
  const login=await apiFetch('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body});
  if(!login.ok)throw new Error(await errorText(login));
  await openSession();
 }catch(err){authMessage.textContent=err.message}finally{authSubmit.disabled=false}
});
async function openSession(){
 const r=await fetch('/api/auth/me');if(!r.ok){showAuth('Please log in to continue.');return}
 const user=await r.json();showApp(user.email);await Promise.all([loadTransactions(),loadSummary()]);
}
logoutButton.addEventListener('click',async()=>{
 try{const r=await apiFetch('/api/auth/logout',{method:'POST'});if(!r.ok)throw new Error(await errorText(r));transactions=[];transactionList.textContent='';showAuth('You have been logged out.')}
 catch(err){alert(err.message)}
});
async function loadTransactions(){
 try{const r=await fetch(API);if(r.status===401||r.status===403)return showAuth('Your session has expired. Please log in again.');if(!r.ok)throw new Error(await errorText(r));transactions=await r.json();renderList()}
 catch(err){transactionList.textContent=err.message}
}
async function loadSummary(){
 try{const r=await fetch(API+'/summary');if(r.status===401||r.status===403)return showAuth('Your session has expired. Please log in again.');if(!r.ok)throw new Error(await errorText(r));const s=await r.json();totalIncomeEl.textContent=money(s.totalIncome);totalExpenseEl.textContent=money(s.totalExpense);balanceEl.textContent=money(s.balance)}
 catch(err){console.error(err)}
}
function money(value){return '₹'+Number(value||0).toFixed(2)}
transactionForm.addEventListener('submit',async e=>{
 e.preventDefault();const description=descInput.value.trim(),amount=Number(amountInput.value),type=typeInput.value;
 if(!description||!Number.isFinite(amount)||amount<=0||!['income','expense'].includes(type)){alert('Enter a description and a positive valid amount.');return}
 try{const r=await apiFetch(API,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({description,amount,type})});
  if(r.status===401||r.status===403)return showAuth('Your session has expired. Please log in again.');
  if(!r.ok)throw new Error(await errorText(r));transactionForm.reset();await Promise.all([loadTransactions(),loadSummary()]);
 }catch(err){alert(err.message)}
});
transactionList.addEventListener('click',async e=>{
 const button=e.target.closest('.delete-btn');if(!button)return;
 try{const r=await apiFetch(API+'/'+button.dataset.id,{method:'DELETE'});if(r.status===401||r.status===403)return showAuth('Your session has expired. Please log in again.');
  if(!r.ok)throw new Error(await errorText(r));await Promise.all([loadTransactions(),loadSummary()]);
 }catch(err){alert(err.message)}
});
function renderList(){
 transactionList.innerHTML='';
 if(!transactions.length){transactionList.textContent='No transactions added yet.';return}
 transactions.forEach(item=>{
  const li=document.createElement('li');li.className='list-item '+item.type;
  const desc=document.createElement('span');desc.textContent=item.description;
  const controls=document.createElement('div'),value=document.createElement('strong'),button=document.createElement('button');
  value.textContent=(item.type==='income'?'+':'-')+money(item.amount);
  button.className='delete-btn';button.dataset.id=item.id;button.textContent='×';button.setAttribute('aria-label','Delete transaction');
  controls.append(value,button);li.append(desc,controls);transactionList.appendChild(li);
 });
}
async function initialise(){try{await refreshCsrf();await openSession()}catch(err){showAuth('Unable to connect to the application. Check the server and database.')}}
initialise();