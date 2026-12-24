const $=id=>document.getElementById(id);
const money=n=>Number(n).toLocaleString('en',{minimumFractionDigits:2,maximumFractionDigits:2})+' TND';
const node=(tag,text,cls)=>{const e=document.createElement(tag);e.textContent=text;if(cls)e.className=cls;return e;};
const status=(text,error=false)=>{$('status').textContent=text;$('status').className=error?'error':'';};
const today=new Date();const date=`${today.getFullYear()}-${String(today.getMonth()+1).padStart(2,'0')}-${String(today.getDate()).padStart(2,'0')}`;
document.querySelector('[name=date]').value=date;document.querySelector('[name=date]').max=date;document.querySelector('[name=month]').value=date.slice(0,7);
document.querySelectorAll('nav button').forEach(b=>b.onclick=()=>{document.querySelectorAll('nav button').forEach(x=>x.classList.toggle('active',x===b));document.querySelectorAll('main section').forEach(s=>s.hidden=s.id!==b.dataset.tab);});
function list(id,items,render,empty){const el=$(id);el.replaceChildren();if(!items.length)el.append(node('p',empty,'muted'));else items.forEach(x=>{const row=node('div','','entry');render(row,x);el.append(row);});}
function bar(row,value,max=100){const p=document.createElement('progress');p.max=Math.max(max,1);p.value=Math.max(0,Math.min(value,p.max));row.append(p);}
function render(s){for(const k of ['balance','income','expenses']){$(k).textContent=money(s[k]);$(k).classList.toggle('negative',s[k]<0);}
 document.querySelectorAll('.category').forEach(sel=>{if(!Array.from(sel.options).some(o=>o.value!==""))s.categories.forEach(c=>sel.add(new Option(c.category,c.category)));});
 list('categories',s.categories.filter(c=>c.amount>0),(r,c)=>{r.append(node('strong',c.category+' · '+money(c.amount)));bar(r,c.amount,s.expenses);},'No expenses yet. Add a transaction to begin.');
 list('history',[...s.transactions].reverse(),(r,t)=>{r.append(node('strong',(t.description||t.category)+' · '+money(t.amount),t.amount<0?'negative':''),node('div',t.date+' · '+t.category,'muted'));},'No transactions yet.');
 list('budgetList',s.budgets,(r,b)=>{r.append(node('strong',b.category+' · '+b.month),node('div',money(b.spent)+' / '+money(b.limit)+' ('+b.usage+'%)',b.remaining<0?'negative':''));bar(r,b.usage);r.append(node('div','Remaining: '+money(b.remaining),'muted'));},'No budgets yet.');
 list('goalList',s.goals,(r,g)=>{r.append(node('strong',g.name),node('div',money(g.saved)+' / '+money(g.target)+' ('+g.progress+'%)'));bar(r,g.progress);},'No goals yet.');
 for(const [id,items,empty] of [['alertList',s.alerts,'No spending or budget alerts.'],['adviceList',s.advice,'No recommendations for this strategy yet.']])list(id,items,(r,a)=>r.append(node('strong',a.priority,a.priority),node('div',a.message)),empty);
 const goalSelect=$('goalSelect');const previous=goalSelect.value;goalSelect.replaceChildren();s.goals.forEach(g=>goalSelect.add(new Option(g.name,g.name)));if(s.goals.some(g=>g.name===previous))goalSelect.value=previous;
 $('categorization').value=s.categorization;
 $('strategy').value=s.strategy;
}
async function request(url,options){const response=await fetch(url,options);const data=await response.json();if(!response.ok)throw Error(data.error||'Request failed');render(data);}
document.querySelectorAll('form').forEach(form=>form.addEventListener('submit',async e=>{e.preventDefault();const body=new URLSearchParams(new FormData(form));if(form.dataset.action)body.set('action',form.dataset.action);const button=form.querySelector('button');button.disabled=true;try{await request('/api/action',{method:'POST',body});status('Saved successfully.');}catch(err){status(err.message,true);}finally{button.disabled=false;}}));
request('/api/state').catch(()=>status('Cannot connect. Start FinanceServer and open localhost:8080.',true));
