const assert=require('node:assert/strict');
const test=require('node:test');
const M=require('../docs/model.js');
test('exact cents and invalid amounts',()=>{assert.equal(M.cents('12.34'),1234);for(const x of ['-1','1.234','NaN','1000001','1e3'])assert.throws(()=>M.cents(x))});
test('sample reconciliation',()=>{const s=M.seed(),m=M.summarize(s);assert.equal(s.loans.length,6);assert.equal(s.payments.length,5);assert.equal(m.principal+m.fee,m.paid+m.outstanding);assert.deepEqual(m.counts,{Active:4,Overdue:1,Paid:1});});
test('create, pay, close and reject overpayment',()=>{const s={loans:[],payments:[]};const l=M.create(s,{borrower:'A',lender:'B',purpose:'Demo',principal:'100',fee:'5',due:M.date(-1)});assert.equal(M.status(l,s.payments),'Overdue');M.pay(s,l.id,'50',M.date());assert.equal(M.balance(l,s.payments),5500);assert.throws(()=>M.pay(s,l.id,'55.01',M.date()));assert.throws(()=>M.pay(s,l.id,'0',M.date()));M.pay(s,l.id,'55',M.date());assert.equal(M.status(l,s.payments),'Paid');});
test('invalid participant and dates',()=>{const s={loans:[],payments:[]};assert.throws(()=>M.create(s,{borrower:'A',lender:'a',purpose:'Demo',principal:'10',fee:'0',due:M.date()}));assert.equal(M.validDate('2026-02-30'),false);assert.equal(M.validDate('2028-02-29'),true)});
test('future payments not allowed',()=>{const s=M.seed();assert.throws(()=>M.pay(s,1,'10',M.date(1)))});
