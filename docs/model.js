(function(root){
'use strict';
const date = (offset=0) => {const d=new Date();d.setDate(d.getDate()+offset);return [d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-')};
const total=l=>l.principal+l.fee;
const paid=(l,p)=>p.filter(x=>x.loanId===l.id).reduce((a,x)=>a+x.amount,0);
const balance=(l,p)=>total(l)-paid(l,p);
const status=(l,p,today=date())=>balance(l,p)===0?'Paid':l.due<today?'Overdue':'Active';
const currency=c=>new Intl.NumberFormat('en-US',{style:'currency',currency:'USD'}).format(c/100);
function cents(value){const s=String(value).trim();if(!/^\d+(?:\.\d{1,2})?$/.test(s))throw Error('Enter a dollar amount with up to two decimal places.');const [d,f='']=s.split('.');const n=Number(d)*100+Number(f.padEnd(2,'0'));if(!Number.isSafeInteger(n)||n>100000000)throw Error('Amounts must be no more than $1,000,000.');return n;}
function validDate(v){if(!/^\d{4}-\d{2}-\d{2}$/.test(v))return false;const t=new Date(v+'T00:00:00Z');return !isNaN(t)&&t.toISOString().slice(0,10)===v}
function create(s,input){const borrower=input.borrower.trim(),lender=input.lender.trim(),purpose=input.purpose.trim(),principal=cents(input.principal),fee=cents(input.fee);if(!borrower||!lender||!purpose||borrower.length>80||lender.length>80||purpose.length>160)throw Error('Enter a borrower, lender and purpose.');if(borrower.toLowerCase()===lender.toLowerCase())throw Error('Borrower and lender must be different.');if(!principal||!validDate(input.due))throw Error('Enter a positive principal and a valid due date.');const l={id:Math.max(0,...s.loans.map(x=>x.id))+1,borrower,lender,purpose,principal,fee,due:input.due};s.loans.push(l);return l;}
function pay(s,id,amount,when){const l=s.loans.find(x=>x.id===id),n=cents(amount);if(!l||!n||!validDate(when)||when>date())throw Error('Select a loan, positive payment and date no later than today.');if(n>balance(l,s.payments))throw Error('Payment exceeds the remaining balance.');s.payments.push({id:Math.max(0,...s.payments.map(x=>x.id))+1,loanId:id,amount:n,date:when});}
function seed(){const s={loans:[],payments:[]};const rows=[['Avery Brooks','Jordan Ellis','Education',2400,120,24,900,-5],['Morgan Lee','Casey Reed','Equipment',1800,90,12,650,-8],['Riley Chen','Jordan Ellis','Emergency',850,25,-6,250,-14],['Taylor Mills','Drew Parker','Travel',1250,50,40,1300,-1],['Jamie Davis','Casey Reed','Small business',3500,175,65,0,0],['Sam Rivera','Drew Parker','Home improvement',1500,75,34,500,-3]];for(const [borrower,lender,purpose,principal,fee,days,amount,when] of rows){const l=create(s,{borrower,lender,purpose,principal,fee,due:date(days)});if(amount)pay(s,l.id,amount,date(when));}return s;}
function summarize(s){return {principal:s.loans.reduce((a,l)=>a+l.principal,0),fee:s.loans.reduce((a,l)=>a+l.fee,0),paid:s.payments.reduce((a,p)=>a+p.amount,0),outstanding:s.loans.reduce((a,l)=>a+balance(l,s.payments),0),counts:Object.fromEntries(['Active','Overdue','Paid'].map(x=>[x,s.loans.filter(l=>status(l,s.payments)===x).length]))};}
const api={date,total,paid,balance,status,currency,cents,create,pay,seed,summarize,validDate};
if(typeof module!=='undefined')module.exports=api;else root.Bosea=api;
})(typeof globalThis!=='undefined'?globalThis:this);
