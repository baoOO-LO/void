import './styles.css';
import Chart from 'chart.js/auto';
import { validateWithdrawal, failedPayoutStatus, gatewayResult, queriedPayoutStatus, hasActivePolicy } from './domain.js';
import { MVC_ROUTES, mvcPagePath } from './backend-contract.js';
let financeChart;

// ------------------------------------------------------------------
// Simulated state. Nothing here talks to a server.
// ------------------------------------------------------------------
const seed = () => ({
  user: null,
  users: [
    { id: 1, username: 'aisyah',    name: 'Aisyah Ali',      role: 'CUSTOMER',           mobile: '012-555 0141' },
    { id: 2, username: 'officer',   name: 'Nor Hakim',       role: 'FINANCE_OFFICER',    mobile: '012-555 0102' },
    { id: 3, username: 'compliance',name: 'Lim Wei Ting',    role: 'COMPLIANCE_OFFICER', mobile: '012-555 0163' },
    { id: 4, username: 'admin',     name: 'Siti Rahman',     role: 'SYSTEM_ADMIN',       mobile: '012-555 0177' }
  ],
  balances: { 1: 1250.00, 5: 0, 6: 0 },
  bankAccounts: [{ id: 11, bank: 'Maybank', masked: '****4321', status: 'VERIFIED' }],
  withdrawals: [],
  txns: [
    { at: '2026-12-10 09:12', type: 'CREDIT', amount: 45.00,  source: 'PAYOUT P-1004 (CASHBACK)', ref: 1004, customerId: 1 },
    { at: '2026-12-11 16:40', type: 'CREDIT', amount: 1205.00, source: 'Opening balance (demo)', ref: 0, customerId: 1 }
  ],
  payouts: [
    { id: 1001, type: 'CLAIM',    beneficiary: 'Aisyah Ali',       customerId: 1, amount: 800.00, status: 'PENDING' },
    { id: 1002, type: 'REFUND',   beneficiary: 'Aisyah Ali',       customerId: 1, amount: 340.50, status: 'FAILED' },
    { id: 1003, type: 'REWARD',   beneficiary: 'Rahim bin Yusof',  customerId: 5, amount: 120.00, status: 'PENDING' },
    { id: 1004, type: 'CASHBACK', beneficiary: 'Aisyah Ali',       customerId: 1, amount: 45.00,  status: 'PAID' },
    { id: 1005, type: 'SURPLUS',  beneficiary: 'Tan Mei Ling',     customerId: 6, amount: 210.00, status: 'ESCALATED' }
  ],
  attempts: [
    { payoutId: 1002, no: 1, result: 'FAILED',  ref: null,        reason: 'Beneficiary account closed (simulated)', at: '2026-12-09 11:03' },
    { payoutId: 1004, no: 1, result: 'SUCCESS', ref: 'MBB-88213', reason: null, at: '2026-12-10 09:11' },
    { payoutId: 1005, no: 1, result: 'FAILED',  ref: null,        reason: 'Invalid account number', at: '2026-12-02 10:00' },
    { payoutId: 1005, no: 2, result: 'FAILED',  ref: null,        reason: 'Invalid account number', at: '2026-12-03 10:00' },
    { payoutId: 1005, no: 3, result: 'FAILED',  ref: null,        reason: 'Invalid account number', at: '2026-12-04 10:00' }
  ],
  scenario: 'SUCCESS',
  products: [
    { id: 1, name: 'Product A (placeholder)', premium: 150.00, cover: 'Cover details TBC' },
    { id: 2, name: 'Product B (placeholder)', premium: 300.00, cover: 'Cover details TBC' },
    { id: 3, name: 'Product C (placeholder)', premium: 45.00,  cover: 'Cover details TBC' }
  ],
  policies: [
    { id: 701, productId: 3, customerId: 1, status: 'ACTIVE', at: '2026-12-08 13:20' }
  ],
  notifications: [
    { at: '2026-12-10 09:12', text: 'RM 45.00 cashback credited to your eMoney balance.' },
    { at: '2026-12-08 13:20', text: 'You bought Product C (placeholder). RM 45.00 was debited.' }
  ],
  bankRecords: [
    { ref: 'MBB-88213', amount: 45.00,  date: '2026-12-10', status: 'SETTLED' },
    { ref: 'MBB-77001', amount: 90.00,  date: '2026-12-09', status: 'SETTLED' }
  ],
  runs: [],
  audit: [
    { at: '2026-12-10 09:11', user: 'Nor Hakim', action: 'DISBURSE', target: 'P-1004', outcome: 'SUCCESS' },
    { at: '2026-12-09 11:03', user: 'Nor Hakim', action: 'DISBURSE', target: 'P-1002', outcome: 'FAILED' },
    { at: '2026-12-08 13:20', user: 'Aisyah Ali', action: 'PURCHASE', target: 'Policy 701', outcome: 'SUCCESS' }
  ],
  feedback: {},
  registered: []
});

const KEY = 'etiqa-proto-v1';
let S = JSON.parse(sessionStorage.getItem(KEY) || 'null') || seed();
if (!S.balances) { S.balances = { 1: Number(S.balance || 0) }; delete S.balance; }
const walletBalance = (id = S.user?.id) => Number(S.balances?.[id] || 0);
const setWalletBalance = (id, amount) => { S.balances[id] = Number(amount.toFixed(2)); };
const addWalletBalance = (id, amount) => setWalletBalance(id, walletBalance(id) + amount);
const save = () => sessionStorage.setItem(KEY, JSON.stringify(S));
const money = n => 'RM ' + Number(n).toFixed(2);
const now = () => { const d = new Date(); return d.toISOString().slice(0,16).replace('T',' '); };
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const pill = s => `<span class="status s-${s}">${esc(s)}</span>`;

const LABELS = { PENDING:'Pending', IN_PROGRESS:'In progress', PAID:'Paid', FAILED:'Failed', ESCALATED:'Escalated',
  SUCCESS:'Success', UNKNOWN:'Unknown', MATCHED:'Matched', UNMATCHED:'Unmatched', SUSPENSE:'Suspense',
  ACTIVE:'Active', COMPLETED:'Completed', VERIFIED:'Verified' };
const L = s => LABELS[s] || s;

// Demonstration access rules, grouped by top-level page area.
const ACCESS = {
  home: ['CUSTOMER','FINANCE_OFFICER','COMPLIANCE_OFFICER','SYSTEM_ADMIN'],
  terms: ['CUSTOMER','FINANCE_OFFICER','COMPLIANCE_OFFICER','SYSTEM_ADMIN'],
  wallet: ['CUSTOMER'], products: ['CUSTOMER'], reinvest: ['CUSTOMER'], notifications: ['CUSTOMER'],
  payouts: ['FINANCE_OFFICER'], reconciliation: ['FINANCE_OFFICER'],
  simulator: ['SYSTEM_ADMIN'], admin: ['SYSTEM_ADMIN'],
  compliance: ['COMPLIANCE_OFFICER']
};
const NAV = [
  { group: null, items: [['home','Home']] },
  { group: 'Customer', role: 'CUSTOMER', items: [['wallet','eMoney balance'],['products','Reinvest funds'],['notifications','Notifications']] },
  { group: 'Finance', role: 'FINANCE_OFFICER', items: [['payouts','Payouts'],['reconciliation','Reconciliation']] },
  { group: 'Compliance', role: 'COMPLIANCE_OFFICER', items: [['compliance/reports','Compliance reports'],['compliance/audit-logs','Audit logs']] },
  { group: 'System', role: 'SYSTEM_ADMIN', items: [['simulator','Gateway simulator'],['admin/users','Users and roles']] },
  { group: null, items: [['terms','Terms and disclosures']] }
];

// ------------------------------------------------------------------
// Business rules (simulated)
// ------------------------------------------------------------------
const failedCount = id => S.attempts.filter(a => a.payoutId === id && a.result === 'FAILED').length;
const unknownOpen = id => S.attempts.some(a => a.payoutId === id && a.result === 'UNKNOWN');
const todaysWithdrawn = () => S.withdrawals.filter(w => w.customerId === S.user?.id && w.at.slice(0,10) === now().slice(0,10) && ['PENDING','SUCCESS'].includes(w.status)).reduce((a,w)=>a+w.amount,0);
const available = () => walletBalance() - S.withdrawals.filter(w => w.customerId === S.user?.id && w.status === 'PENDING').reduce((a,w)=>a+w.amount,0);

function audit(action, target, outcome) {
  S.audit.unshift({ at: now(), user: S.user ? S.user.name : 'system', action, target, outcome });
}
function addTxn(type, amount, source, customerId = S.user?.id) { S.txns.unshift({ at: now(), type, amount, source, customerId }); }
function notify(text) { S.notifications.unshift({ at: now(), text }); }

function newGatewayReference() {
  return `MBB-${Math.floor(10000 + Math.random() * 89999)}`;
}

function completePayout(payout, attempt, action, customerMessage) {
  payout.status = 'PAID';
  if (payout.customerId) {
    addWalletBalance(payout.customerId, payout.amount);
    addTxn('CREDIT', payout.amount, `PAYOUT P-${payout.id} (${payout.type})`, payout.customerId);
    notify(customerMessage);
  }
  S.bankRecords.unshift({ ref: attempt.ref, amount: payout.amount, date: now().slice(0, 10), status: 'SETTLED' });
  audit(action, `P-${payout.id}`, 'SUCCESS');
}

// One send attempt through the simulated gateway. Mirrors PaymentService.send.
function sendAttempt(p) {
  const no = S.attempts.filter(a => a.payoutId === p.id).length + 1;
  const sc = S.scenario;
  const { result } = gatewayResult(sc);
  const ref = result === 'SUCCESS' ? newGatewayReference() : null;
  const reason = result === 'FAILED' ? 'Beneficiary account closed (simulated)' : result === 'UNKNOWN' ? 'No response within 10 seconds. Status unknown; the payout cannot be sent again until it is checked.' : null;
  S.attempts.push({ payoutId: p.id, no, result, ref, reason, at: now() });

  if (result === 'SUCCESS') {
    const attempt = S.attempts.at(-1);
    const message = `${money(p.amount)} ${p.type.toLowerCase()} credited to your eMoney balance.`;
    completePayout(p, attempt, 'SEND', message);
    return { ok: true, msg: `P-${p.id} paid. Gateway reference ${ref}.` };
  }
  if (result === 'FAILED') {
    p.status = failedPayoutStatus(failedCount(p.id));
    audit('SEND', `P-${p.id}`, 'FAILED');
    return { ok: false, msg: `P-${p.id} failed: ${reason}` };
  }
  p.status = 'PENDING';
  audit('SEND', `P-${p.id}`, 'UNKNOWN');
  return { ok: false, msg: `P-${p.id}: ${reason}` };
}

function disburse(id) {
  const p = S.payouts.find(x => x.id === id);
  if (!p) return { ok:false, msg:'Payout not found.' };
  if (p.status !== 'PENDING') return { ok:false, msg:'Only a pending payout can be sent.' };
  if (unknownOpen(id)) return { ok:false, msg:'The last send has an unknown result. Check its status before sending again.' };
  return sendAttempt(p);
}
function retry(id) {
  const p = S.payouts.find(x => x.id === id);
  if (!p) return { ok:false, msg:'Payout not found.' };
  if (p.status !== 'FAILED') return { ok:false, msg:'This payout cannot be retried: it is not in Failed status.' };
  if (failedCount(id) >= 3) { p.status = 'ESCALATED'; audit('RETRY', `P-${id}`, 'ESCALATED'); return { ok:false, msg:'Retry limit of 3 reached. The payout is now Escalated for manual review.' }; }
  return sendAttempt(p);
}
function checkStatus(id) {
  const attempt = [...S.attempts].reverse().find(item => item.payoutId === id && item.result === 'UNKNOWN');
  if (!attempt) return { ok: false, msg: 'Nothing to check for this payout.' };

  const payout = S.payouts.find(item => item.id === id);
  attempt.queryAttempts = (attempt.queryAttempts || 0) + 1;
  const status = queriedPayoutStatus(S.scenario);
  if (status === 'UNKNOWN') {
    attempt.reason = `Status is still unknown after query ${attempt.queryAttempts} of 3`;
    payout.status = 'PENDING';
    audit('QUERY_STATUS', `P-${id}`, 'UNKNOWN');
    return { ok: false, msg: `${attempt.reason}. The payout remains Pending and cannot be resent.` };
  }
  if (status === 'FAILED') {
    attempt.result = 'FAILED';
    attempt.reason = 'Confirmed not paid by the gateway';
    payout.status = 'FAILED';
    audit('QUERY_STATUS', `P-${id}`, 'FAILED');
    return { ok: false, msg: `P-${id} confirmed as failed. It can now be retried.` };
  }

  attempt.result = 'SUCCESS';
  attempt.ref = newGatewayReference();
  attempt.reason = null;
  completePayout(payout, attempt, 'QUERY_STATUS', `${money(payout.amount)} credited to your eMoney balance.`);
  return { ok: true, msg: `P-${id} confirmed as paid.` };
}
function withdraw(amount, bankId) {
  const bank = S.bankAccounts.find(b => String(b.id) === String(bankId));
  const validation = validateWithdrawal({ amount, available: available(), dailyTotal: todaysWithdrawn(), bankVerified: Boolean(bank && bank.status === 'VERIFIED') });
  if (!validation.ok) {
    const messages = {
      'Amount exceeds available balance.': `Amount is more than your available balance of ${money(available())}. No money has been moved.`,
      'Daily limit is RM 5,000.00.': 'This would go over your daily limit of RM 5,000.00. No money has been moved.',
      'Verified bank account required.': 'The selected bank account cannot be used for withdrawals.'
    };
    return { ok: false, field: validation.field, msg: messages[validation.message] || validation.message };
  }
  const w = { id: 5000 + S.withdrawals.length + 1, customerId: S.user.id, amount, bank: `${bank.bank} ${bank.masked}`, status: 'SUCCESS', at: now(), reason: null };
  S.withdrawals.push(w);
  setWalletBalance(S.user.id, walletBalance() - amount);
  addTxn('DEBIT', amount, `WITHDRAWAL W-${w.id} to ${w.bank}`);
  notify(`${money(amount)} withdrawn to ${w.bank}.`);
  audit('WITHDRAW', `Withdrawal ${w.id}`, 'SUCCESS');
  return { ok:true, id: w.id, msg:`Withdrawal W-${w.id} sent to ${w.bank}.` };
}

function purchase(productId) {
  const pr = S.products.find(p => p.id === Number(productId));
  if (!pr) return { ok:false, msg:'Product not found.' };
  if (hasActivePolicy(S.policies, pr.id, S.user.id))
    return { ok:false, msg:'You already hold an active policy for this product.' };
  if (pr.premium > walletBalance()) return { ok:false, msg:`Not enough eMoney balance. You have ${money(walletBalance())}; the premium is ${money(pr.premium)}.` };
  const pol = { id: 700 + S.policies.length + 2, productId: pr.id, customerId: S.user.id, status: 'ACTIVE', at: now() };
  S.policies.push(pol);
  setWalletBalance(S.user.id, walletBalance() - pr.premium);
  addTxn('DEBIT', pr.premium, `PURCHASE policy ${pol.id} (${pr.name})`);
  notify(`You bought ${pr.name}. ${money(pr.premium)} was debited.`);
  audit('PURCHASE', `Policy ${pol.id}`, 'SUCCESS');
  return { ok:true, id: pol.id, msg:`${pr.name} is now active.` };
}

function runRecon() {
  const paid = S.attempts.filter(a => a.result === 'SUCCESS');
  const rows = [];
  let matched = 0, unmatched = 0, suspense = 0;
  paid.forEach(a => {
    const p = S.payouts.find(x => x.id === a.payoutId);
    const b = S.bankRecords.find(r => r.ref === a.ref);
    if (!b) { unmatched++; rows.push({ ref: a.ref, internal: money(p.amount), bank: '—', status: 'UNMATCHED', reason: 'No bank record' }); }
    else if (Number(b.amount) !== p.amount) { unmatched++; rows.push({ ref: a.ref, internal: money(p.amount), bank: money(b.amount), status: 'UNMATCHED', reason: 'Amount differs' }); }
    else { matched++; rows.push({ ref: a.ref, internal: money(p.amount), bank: money(b.amount), status: 'MATCHED', reason: '' }); }
  });
  S.bankRecords.forEach(b => {
    if (!paid.some(a => a.ref === b.ref)) { suspense++; rows.push({ ref: b.ref, internal: '—', bank: money(b.amount), status: 'SUSPENSE', reason: 'Bank record with no internal payment' }); }
  });
  const run = { id: 300 + S.runs.length + 1, at: now(), matched, unmatched, suspense, rows };
  S.runs.unshift(run);
  audit('RECONCILE', `Run ${run.id}`, 'COMPLETED');
  return run;
}

// ------------------------------------------------------------------
// Rendering
// ------------------------------------------------------------------
const $ = s => document.querySelector(s);
const route = () => (location.hash || '#/login').split('?')[0].slice(2).split('/').filter(Boolean);
const queryParam = k => new URLSearchParams((location.hash.split('?')[1] || '')).get(k);
const go = h => { location.hash = '#/' + h; };
const fb = (key, res) => { S.feedback[key] = res; save(); };
const takeFb = key => { const r = S.feedback[key]; delete S.feedback[key]; save(); return r; };
const notice = r => !r ? '' : `<div class="notice ${r.ok ? '' : 'err'}" role="status">${esc(r.msg)}</div>`;

function layout(title, body, active) {
  const u = S.user;
  const nav = NAV.filter(g => !g.role || g.role === u.role).map(g => `
    ${g.group ? `<div class="group">${g.group}</div>` : ''}
    ${g.items.map(([k,l]) => `<a href="#/${k}" class="${active === k ? 'on' : ''}" aria-current="${active===k?'page':'false'}">${l}</a>`).join('')}`).join('');
  return `
  <div class="shell">
    <aside>
      <div class="brand">Etiqa <span>eMoney</span></div>
      <nav aria-label="Main">${nav}</nav>
      <div class="who"><b>${esc(u.name)}</b>${esc(u.role.replace(/_/g,' ').toLowerCase())}
        <div style="margin-top:8px"><a href="#/logout">Log out</a></div></div>
    </aside>
    <main data-mvc-path="${esc(mvcPagePath())}">
      <div class="banner">Prototype for design review. Data is simulated and kept until you close this tab or press Reset demo data. Demo roles and routes are illustrative.</div>
      <div class="topbar"><h1>${title}</h1>
        <button class="ghost small" data-action="reset">Reset demo data</button></div>
      ${body}
    </main>
  </div>`;
}

const forbidden = () => layout('Access denied', `
  <div class="panel"><p>Your role does not allow this page.</p>
  <p class="muted">HTTP 403</p><a class="btn ghost" href="#/home">Back to home</a></div>`, '');

// ----- pages -----
function pLogin() {
  return `<div class="login">
    <div class="brand" style="font-size:1.4rem;margin-bottom:6px">Etiqa <span>eMoney</span></div>
    <p class="muted">Choose a demo account. Any password works in this prototype.</p>
    <div class="accounts">
      ${S.users.map(u => `<button data-action="login" data-id="${u.id}"><span>${esc(u.name)}</span><small>${u.role}</small></button>`).join('')}
    </div>
    <p class="muted" style="font-size:13.5px">New customer? <a href="#/register">Register</a></p>
  </div>`;
}
function pRegister() {
  const r = takeFb('register');
  return `<div class="login">
    <h2 style="margin-top:0">Register</h2>
    ${notice(r)}
    <form data-form="register" data-mvc-method="${MVC_ROUTES.register.method}" data-mvc-action="${MVC_ROUTES.register.path}">
      <div class="field"><label for="rn">Full name</label><input id="rn" name="name" required></div>
      <div class="field"><label for="ru">Username</label><input id="ru" name="username" required></div>
      <div class="field"><label for="rm">Mobile number</label><input id="rm" name="mobile" required></div>
      <div class="field"><label for="rp">Password</label><input id="rp" type="password" name="password" required></div>
      <button type="submit">Create account</button>
    </form>
    <p class="muted" style="font-size:13.5px;margin-top:14px">Already registered? <a href="#/login">Log in</a></p>
  </div>`;
}
function pHome() {
  const u = S.user;
  if (u.role === 'CUSTOMER') {
    const mine = S.payouts.filter(p => p.customerId === u.id);
    return layout('Home', `
      <div class="panel"><label>Available eMoney balance</label><div class="figure">${money(available())}</div>
        <div class="actions" style="margin-top:12px"><a class="btn" href="#/products">Reinvest funds</a><a class="btn ghost" href="#/wallet/withdrawals/new">Withdraw</a></div></div>
      <h2>Your payouts</h2>
      ${mine.length ? payoutTable(mine, false) : '<div class="list-empty">No payouts yet.</div>'}`, 'home');
  }
  if (u.role === 'FINANCE_OFFICER') {
    const c = s => S.payouts.filter(p => p.status === s).length;
    return layout('Home', `
      <div class="grid2">
        <div class="panel"><label>Pending payouts</label><div class="figure">${c('PENDING')}</div><a href="#/payouts">Open payout list</a></div>
        <div class="panel"><label>Failed payouts</label><div class="figure">${c('FAILED')}</div><a href="#/payouts">Retry or disburse</a></div><div class="panel"><h2 style="margin-top:0">Payout amount by status</h2><canvas id="finance-chart" aria-label="Payout totals grouped by status"></canvas></div>
      </div>`, 'home');
  }
  if (u.role === 'COMPLIANCE_OFFICER') {
    return layout('Home', `<div class="panel"><p>Read-only reports and audit logs for eMoney activity.</p>
      <div class="actions"><a class="btn" href="#/compliance/reports">Compliance reports</a><a class="btn ghost" href="#/compliance/audit-logs">Audit logs</a></div></div>`, 'home');
  }
  return layout('Home', `<div class="panel"><p>Manage users and the gateway simulator.</p>
    <div class="actions"><a class="btn" href="#/admin/users">Users and roles</a><a class="btn ghost" href="#/simulator">Gateway simulator</a></div></div>`, 'home');
}

function payoutTable(list, staff) {
  return `<table><thead><tr><th>Payout</th><th>Type</th>${staff?'<th>Beneficiary</th>':''}<th class="num">Amount</th><th>Status</th><th></th></tr></thead><tbody>
  ${list.map(p => `<tr>
    <td class="mono"><a href="#/payouts/${p.id}">P-${p.id}</a></td>
    <td>${p.type}</td>${staff?`<td>${esc(p.beneficiary)}</td>`:''}
    <td class="num mono">${money(p.amount).replace('RM ','')}</td>
    <td>${pill(p.status)}</td>
    <td>${staff ? `<div class="row-actions">
        ${p.status==='PENDING' ? `<button class="small" data-action="disburse" data-id="${p.id}" data-mvc-method="POST" data-mvc-action="${MVC_ROUTES.payoutDisburse(p.id)}">Disburse</button>` : ''}
        ${p.status==='FAILED' ? `<button class="small ghost" data-action="retry" data-id="${p.id}" data-mvc-method="POST" data-mvc-action="${MVC_ROUTES.payoutRetry(p.id)}">Retry</button>` : ''}
      </div>` : ''}</td>
  </tr>`).join('')}</tbody></table>`;
}

function pPayouts() {
  const r = takeFb('payouts');
  const c = S.payouts.length;
  return layout('Payouts', `
    ${notice(r)}
    <p class="muted">Approved payouts wait here until they are sent through the gateway. Failed payouts can be retried; after 3 failed sends a payout is escalated.</p>
    ${c ? payoutTable(S.payouts, true) : '<div class="list-empty">No payouts.</div>'}`, 'payouts');
}
function pPayoutResult(id) {
  const p = S.payouts.find(x => x.id === Number(id));
  if (!p) return layout('Payout not found', '<div class="list-empty">No payout with that number.</div>', 'payouts');
  const r = takeFb('payout-' + id);
  const at = S.attempts.filter(a => a.payoutId === p.id);
  const canRetry = p.status === 'FAILED' && failedCount(p.id) < 3;
  const unknownAttempt = [...at].reverse().find(a => a.result === 'UNKNOWN');
  const canCheck = Boolean(unknownAttempt && (unknownAttempt.queryAttempts || 0) < 3);
  return layout(`Payout P-${p.id}`, `
    ${notice(r)}
    <div class="panel">
      <div class="grid2">
        <div><label>Status</label>${pill(p.status)}</div>
        <div><label>Amount</label><div class="mono">${money(p.amount)}</div></div>
        <div><label>Type</label>${p.type}</div>
        <div><label>Beneficiary</label>${esc(p.beneficiary)}</div>
      </div>
      <div class="actions" style="margin-top:16px">
        ${p.status==='PENDING' && !canCheck && !unknownOpen(p.id) ? `<button data-action="disburse" data-id="${p.id}" data-mvc-method="POST" data-mvc-action="${MVC_ROUTES.payoutDisburse(p.id)}">Disburse</button>` : ''}
        ${p.status==='FAILED' ? `<button data-action="retry" data-id="${p.id}" data-mvc-method="POST" data-mvc-action="${MVC_ROUTES.payoutRetry(p.id)}" ${canRetry?'':'disabled'}>Retry</button>` : ''}
        ${canCheck ? `<button class="ghost" data-action="check" data-id="${p.id}">Check status (${unknownAttempt.queryAttempts || 0}/3)</button>` : ''}
        ${unknownAttempt && !canCheck ? '<span class="muted">Still Pending after 3 status queries; review manually.</span>' : ''}
      </div>
      ${p.status==='FAILED' && !canRetry ? '<p class="steps">Retry limit reached. Escalate for manual review.</p>' : ''}
    </div>
    <h2>Send attempts</h2>
    ${at.length ? `<table><thead><tr><th>#</th><th>Result</th><th>Gateway reference</th><th>Reason</th><th>Time</th></tr></thead><tbody>
      ${at.map(a => `<tr><td class="mono">${a.no}</td><td>${pill(a.result)}</td><td class="mono">${a.ref||'—'}</td><td>${esc(a.reason||'—')}</td><td class="mono">${a.at}</td></tr>`).join('')}
      </tbody></table>` : '<div class="list-empty">No send attempts yet.</div>'}
    <p style="margin-top:14px"><a href="#/payouts">Back to payouts</a></p>`, 'payouts');
}

function pWallet() {
  const r = takeFb('wallet');
  return layout('eMoney balance', `
    ${notice(r)}
    <div class="grid2">
      <div class="panel"><label>Available balance</label><div class="figure">${money(available())}</div>
        <div class="actions" style="margin-top:12px"><a class="btn" href="#/wallet/withdrawals/new">Withdraw to bank</a><a class="btn ghost" href="#/products">Reinvest funds</a></div></div>
      <div class="panel"><label>Verified bank account</label>
        ${S.bankAccounts.map(b => `<div>${esc(b.bank)} <span class="mono">${b.masked}</span> ${pill(b.status)}</div>`).join('')}
      </div>
    </div>
    <h2>Recent transactions</h2>
    <table><thead><tr><th>Time</th><th>Type</th><th>Source</th><th class="num">Amount</th></tr></thead><tbody>
      ${S.txns.filter(t => t.customerId === S.user.id).slice(0,8).map(t => `<tr><td class="mono">${t.at}</td><td>${t.type==='CREDIT'?'Credit':'Debit'}</td><td>${esc(t.source)}</td><td class="num mono">${t.type==='CREDIT'?'+':'−'} ${Number(t.amount).toFixed(2)}</td></tr>`).join('')}
    </tbody></table>
    <p class="muted" style="font-size:13.5px;margin-top:8px"><a href="#/wallet/transactions">See all transactions</a></p>`, 'wallet');
}
function pTransactions() {
  return layout('Transaction history', `
    <table><thead><tr><th>Time</th><th>Type</th><th>Source</th><th class="num">Amount</th></tr></thead><tbody>
      ${S.txns.filter(t => t.customerId === S.user.id).map(t => `<tr><td class="mono">${t.at}</td><td>${t.type==='CREDIT'?'Credit':'Debit'}</td><td>${esc(t.source)}</td><td class="num mono">${t.type==='CREDIT'?'+':'−'} ${Number(t.amount).toFixed(2)}</td></tr>`).join('')}
    </tbody></table>
    <p class="muted" style="font-size:13.5px">Showing ${S.txns.length} entries. Pages of 20 in the real system.</p>`, 'wallet');
}
function pWithdraw() {
  const r = takeFb('withdraw');
  const f = S.feedback['withdrawForm'] || {};
  return layout('Withdraw to bank', `
    ${r && r.ok ? notice(r) : ''}
    <div class="panel" style="max-width:520px">
      <p class="muted" style="margin-top:0">Available now: <span class="mono">${money(available())}</span>. Minimum RM 10.00. Daily limit RM 5,000.00.</p>
      <form data-form="withdraw" data-mvc-method="${MVC_ROUTES.withdrawalCreate.method}" data-mvc-action="${MVC_ROUTES.withdrawalCreate.path}">
        <div class="field"><label for="wb">Bank account</label>
          <select id="wb" name="bankAccountId">${S.bankAccounts.map(b => `<option value="${b.id}">${esc(b.bank)} ${b.masked}</option>`).join('')}</select></div>
        <div class="field"><label for="wa">Amount (RM)</label>
          <input id="wa" name="amount" inputmode="decimal" value="${esc(f.amount||'')}" aria-describedby="wa-err"></div>
        ${r && !r.ok ? `<div id="wa-err" class="notice err" role="alert">${esc(r.msg)}</div>` : ''}
        <div class="actions"><button type="submit">Withdraw</button><a class="btn ghost" href="#/wallet">Cancel</a></div>
      </form>
    </div>`, 'wallet');
}
function pWithdrawResult(id) {
  const w = S.withdrawals.find(x => x.id === Number(id));
  if (!w) return layout('Withdrawal not found', '<div class="list-empty">No withdrawal with that number.</div>', 'wallet');
  return layout(`Withdrawal W-${w.id}`, `<div class="panel">
    <div class="grid2"><div><label>Status</label>${pill(w.status)}</div><div><label>Amount</label><div class="mono">${money(w.amount)}</div></div>
    <div><label>To</label>${esc(w.bank)}</div><div><label>Time</label><span class="mono">${w.at}</span></div></div></div>
    <a href="#/wallet">Back to balance</a>`, 'wallet');
}

function pProducts() {
  return layout('Reinvest funds', `
    <p class="muted">Pay the premium from your eMoney balance. Products listed are placeholders. Available: <span class="mono">${money(available())}</span></p>
    <table><thead><tr><th>Product</th><th>Cover</th><th class="num">Premium</th><th></th></tr></thead><tbody>
      ${S.products.map(p => `<tr><td>${esc(p.name)}</td><td>${esc(p.cover)}</td><td class="num mono">${money(p.premium)}</td>
        <td><a class="btn small" href="#/reinvest/new?productId=${p.id}">Choose</a></td></tr>`).join('')}
    </tbody></table>`, 'products');
}
function pReinvestForm(pid) {
  const p = S.products.find(x => x.id === Number(pid));
  if (!p) return layout('Product not found', '<div class="list-empty">No product with that number.</div>', 'products');
  const r = takeFb('reinvest');
  const dup = hasActivePolicy(S.policies, p.id, S.user.id);
  return layout(esc(p.name), `
    ${notice(r)}
    <div class="panel" style="max-width:560px">
      <p>${esc(p.cover)}. <span class="muted">Placeholder content for design review.</span></p>
      <div class="grid2"><div><label>Premium</label><div class="figure" style="font-size:1.5rem">${money(p.premium)}</div></div>
      <div><label>Balance after purchase</label><div class="mono">${money(available() - p.premium)}</div></div></div>
      <div class="actions" style="margin-top:16px">
        <button data-action="purchase" data-id="${p.id}" data-mvc-method="${MVC_ROUTES.reinvest.method}" data-mvc-action="${MVC_ROUTES.reinvest.path}" ${dup ? 'disabled' : ''}>Pay ${money(p.premium)} from eMoney</button>
        <a class="btn ghost" href="#/products">Back</a>
      </div>
      ${dup ? '<p class="steps">You already hold an active policy for this product.</p>' : ''}
    </div>`, 'products');
}
function pReinvestConfirm(id) {
  const pol = S.policies.find(x => x.id === Number(id));
  if (!pol) return layout('Policy not found', '<div class="list-empty">No policy with that number.</div>', 'products');
  const p = S.products.find(x => x.id === pol.productId);
  return layout('Policy confirmed', `<div class="panel">
    <div class="grid2"><div><label>Policy</label><span class="mono">${pol.id}</span></div><div><label>Status</label>${pill(pol.status)}</div>
    <div><label>Product</label>${esc(p.name)}</div><div><label>Premium paid</label><span class="mono">${money(p.premium)}</span></div></div>
    <p class="steps" style="margin-top:14px">Your balance now: <span class="mono">${money(available())}</span></p></div>
    <a class="btn" href="#/notifications">View notifications</a>`, 'products');
}
function pNotifications() {
  return layout('Notifications', `
    ${S.notifications.length ? `<table><thead><tr><th>Time</th><th>Message</th></tr></thead><tbody>
      ${S.notifications.map(n => `<tr><td class="mono">${n.at}</td><td>${esc(n.text)}</td></tr>`).join('')}
    </tbody></table>` : '<div class="list-empty">No notifications yet.</div>'}`, 'notifications');
}

function pSimulator() {
  const r = takeFb('sim');
  const opts = [['SUCCESS','Success','Gateway accepts the payment and returns a reference.'],
                ['FAILED','Fail','Gateway rejects the payment with an error.'],
                ['TIMEOUT','Timeout','No response in 10 seconds. The result is unknown.']];
  return layout('Gateway simulator', `
    ${notice(r)}
    <p class="muted">Sets how the simulated Maybank gateway answers every send from now on.</p>
    <div class="panel" style="max-width:620px">
      <form data-form="sim" data-mvc-method="${MVC_ROUTES.simulatorScenario.method}" data-mvc-action="${MVC_ROUTES.simulatorScenario.path}">
        ${opts.map(([v,l,d]) => `<div class="field" style="display:flex;gap:12px;align-items:flex-start">
          <input type="radio" id="sc-${v}" name="scenario" value="${v}" ${S.scenario===v?'checked':''} style="margin-top:4px">
          <label for="sc-${v}" style="color:var(--ink);margin:0"><b style="font-weight:600">${l}</b><br><span class="muted">${d}</span></label></div>`).join('')}
        <button type="submit">Save scenario</button>
      </form>
    </div>`, 'simulator');
}

function pRecon() {
  const r = takeFb('recon');
  const last = S.runs[0];
  return layout('Reconciliation', `
    ${notice(r)}
    <p class="muted">Compares what the system paid with the bank's records. Matching checks the reference and the amount.</p>
    <div class="actions"><button data-action="recon" data-mvc-method="${MVC_ROUTES.reconciliationRuns.method}" data-mvc-action="${MVC_ROUTES.reconciliationRuns.path}">Run reconciliation</button></div>
    ${last ? `<h2>Last run ${last.id} <span class="muted" style="font-weight:400;font-size:14px">${last.at}</span></h2>
      <p><a href="#/reconciliation/runs/${last.id}">View reconciliation result</a></p>
      <div class="grid2"><div class="panel"><label>Matched</label><div class="figure">${last.matched}</div></div>
      <div class="panel"><label>Unmatched and suspense</label><div class="figure">${last.unmatched + last.suspense}</div></div></div>` : '<div class="list-empty">No run yet.</div>'}`, 'reconciliation');
}

function pReconResult(id) {
  const run = S.runs.find(item => item.id === Number(id));
  if (!run) return layout('Reconciliation result', '<div class="list-empty">No run with that number.</div>', 'reconciliation');
  return layout(`Reconciliation run ${run.id}`, `
    <p class="muted">${run.at} · ${run.matched} matched · ${run.unmatched} unmatched · ${run.suspense} suspense</p>
    <table><thead><tr><th>Reference</th><th class="num">System</th><th class="num">Bank</th><th>Result</th><th>Reason</th></tr></thead><tbody>
      ${run.rows.map(x => `<tr><td class="mono">${x.ref||'—'}</td><td class="num mono">${x.internal}</td><td class="num mono">${x.bank}</td><td>${pill(x.status)}</td><td>${esc(x.reason)}</td></tr>`).join('')}
    </tbody></table><p><a href="#/reconciliation">Back to reconciliation</a></p>`, 'reconciliation');
}

function pCompReports() {
  const count = s => S.payouts.filter(p => p.status === s).length;
  const paid = S.payouts.filter(p => p.status === 'PAID').reduce((a,p)=>a+p.amount,0);
  return layout('Compliance reports', `
    <p class="muted">Summary of eMoney activity. Read-only.</p>
    <table><thead><tr><th>Measure</th><th class="num">Value</th></tr></thead><tbody>
      <tr><td>Payouts paid</td><td class="num mono">${count('PAID')}</td></tr>
      <tr><td>Total paid out</td><td class="num mono">${money(paid)}</td></tr>
      <tr><td>Payouts failed</td><td class="num mono">${count('FAILED')}</td></tr>
      <tr><td>Payouts escalated</td><td class="num mono">${count('ESCALATED')}</td></tr>
      <tr><td>Withdrawals completed</td><td class="num mono">${S.withdrawals.filter(w=>w.status==='SUCCESS').length}</td></tr>
      <tr><td>Policies active</td><td class="num mono">${S.policies.filter(p=>p.status==='ACTIVE').length}</td></tr>
    </tbody></table>`, 'compliance/reports');
}
function pAudit() {
  const q = (S.feedback.auditQ || '').toLowerCase();
  const rows = S.audit.filter(a => !q || JSON.stringify(a).toLowerCase().includes(q));
  return layout('Audit logs', `
    <div class="toolbar"><div class="field" style="margin:0"><label for="aq">Filter</label><input id="aq" value="${esc(S.feedback.auditQ||'')}" data-filter="auditQ"></div></div>
    <table><thead><tr><th>Time</th><th>User</th><th>Action</th><th>Target</th><th>Outcome</th></tr></thead><tbody>
      ${rows.map(a => `<tr><td class="mono">${a.at}</td><td>${esc(a.user)}</td><td class="mono">${a.action}</td><td>${esc(a.target)}</td><td>${esc(a.outcome)}</td></tr>`).join('')}
    </tbody></table>`, 'compliance/audit-logs');
}
function pTerms() {
  return layout('Terms and disclosures', `
    <h2 style="margin-top:0">Terms and disclosures</h2>
    <div class="notice warn">Placeholder. The legal text is not yet supplied. Content will come from the product owner and the BNM eMoney rules.</div>
    <p class="muted">Figures shown in the prototype are the team's proposed values from the SRS, not confirmed terms: minimum withdrawal RM 10.00, daily withdrawal limit RM 5,000.00, retry limit 3.</p>`, 'terms');
}
function pAdminUsers() {
  return layout('Users and roles', `
    <table><thead><tr><th>Name</th><th>Username</th><th>Role</th></tr></thead><tbody>
    ${S.users.map(u => `<tr><td>${esc(u.name)}</td><td class="mono">${esc(u.username)}</td><td>
      <select aria-label="Role for ${esc(u.name)}" data-role-for="${u.id}" data-mvc-method="POST" data-mvc-action="${MVC_ROUTES.adminRole(u.id)}">
        ${['CUSTOMER','FINANCE_OFFICER','COMPLIANCE_OFFICER','SYSTEM_ADMIN'].map(r => `<option ${r===u.role?'selected':''}>${r}</option>`).join('')}
      </select></td></tr>`).join('')}
    </tbody></table>`, 'admin/users');
}

// ------------------------------------------------------------------
// Router
// ------------------------------------------------------------------
function render() {
  if (financeChart) { financeChart.destroy(); financeChart = undefined; }
  const app = $('#app');
  const [a, b, c] = route();
  const u = S.user;
  if (!u && a !== 'register') { app.innerHTML = pLogin(); return; }
  if (a === 'register') { app.innerHTML = pRegister(); return; }
  if (a === 'login' || !a) { go(u ? 'home' : 'login'); return; }
  if (a === 'logout') { S.user = null; save(); go('login'); return; }

  const area = a === 'compliance' ? 'compliance' : a === 'admin' ? 'admin' : a;
  if (ACCESS[area] && !ACCESS[area].includes(u.role)) { app.innerHTML = forbidden(); return; }

  let html;
  switch (a) {
    case 'home': html = pHome(); break;
    case 'terms': html = pTerms(); break;
    case 'wallet':
      if (b === 'transactions') html = pTransactions();
      else if (b === 'withdrawals' && c === 'new') html = pWithdraw();
      else if (b === 'withdrawals') html = pWithdrawResult(c);
      else html = pWallet();
      break;
    case 'products': html = pProducts(); break;
    case 'reinvest':
      if (b === 'new') html = pReinvestForm(queryParam('productId'));
      else html = pReinvestConfirm(b);
      break;
    case 'notifications': html = pNotifications(); break;
    case 'payouts': html = b ? pPayoutResult(b) : pPayouts(); break;
    case 'simulator': html = pSimulator(); break;
    case 'reconciliation': html = b === 'runs' && c ? pReconResult(c) : pRecon(); break;
    case 'compliance': html = b === 'audit-logs' ? pAudit() : pCompReports(); break;
    case 'admin': html = pAdminUsers(); break;
    default: html = layout('Not found', '<div class="list-empty">This page does not exist in the prototype.</div>', '');
  }
  if (financeChart) { financeChart.destroy(); financeChart = undefined; }
  app.innerHTML = html;
  const canvas = document.getElementById('finance-chart');
  if (canvas) {
    const statuses = ['PENDING','FAILED','PAID','ESCALATED'];
    financeChart = new Chart(canvas, { type:'bar', data:{ labels:statuses.map(L), datasets:[{ label:'RM', data:statuses.map(status => S.payouts.filter(p => p.status === status).reduce((sum,p) => sum + p.amount,0)), backgroundColor:['#9A5B00','#A23A2C','#0D6B66','#7B4A88'] }] }, options:{ responsive:true, plugins:{ legend:{display:false} }, scales:{ y:{ beginAtZero:true } } } });
  }
  focusMain();
}
function focusMain(){ const h = document.querySelector('main h1'); if (h) { h.setAttribute('tabindex','-1'); h.focus({preventScroll:false}); } }

// ------------------------------------------------------------------
// Events (delegated)
// ------------------------------------------------------------------
document.addEventListener('click', e => {
  const el = e.target.closest('[data-action]');
  if (!el) return;
  const act = el.dataset.action, id = Number(el.dataset.id);
  let res, key = 'payout-' + id, back = null;
  if (act === 'login') { S.user = S.users.find(x => x.id === id); save(); go('home'); return; }
  if (act === 'reset') { if (!window.confirm('Reset all simulated demo data in this tab?')) return; S = seed(); save(); go('login'); render(); return; }
  if (act === 'disburse') { res = disburse(id); fb(key, res); back = `payouts/${id}`; }
  if (act === 'retry')    { res = retry(id);    fb(key, res); back = `payouts/${id}`; }
  if (act === 'check')    { res = checkStatus(id); fb(key, res); back = `payouts/${id}`; }
  if (act === 'purchase') { res = purchase(id); if (res.ok) { fb('reinvest', res); go('reinvest/' + res.id); return; } fb('reinvest', res); back = `reinvest/new?productId=${id}`; }
  if (act === 'recon')    { res = runRecon(); fb('recon', {ok:true, msg:`Run ${res.id} finished: ${res.matched} matched, ${res.unmatched + res.suspense} to review.`}); back = 'reconciliation'; }
  if (back !== null) {
    save();
    if (act === 'recon' && res?.id) back = `reconciliation/runs/${res.id}`;
    if (location.hash === '#/' + back) render(); else go(back);
  }
});

document.addEventListener('submit', e => {
  const f = e.target.closest('form[data-form]');
  if (!f) return;
  e.preventDefault();
  const kind = f.dataset.form;
  if (kind === 'login') return;
  if (kind === 'register') {
    const d = Object.fromEntries(new FormData(f));
    if (S.users.some(u => u.username === d.username)) { fb('register', {ok:false, msg:'That username is taken. Choose another.'}); render(); return; }
    const nu = { id: 10 + S.users.length, username: d.username, name: d.name, role: 'CUSTOMER', mobile: d.mobile };
    S.users.push(nu); S.user = nu; audit('REGISTER', nu.username, 'SUCCESS'); save(); go('home'); return;
  }
  if (kind === 'withdraw') {
    const d = Object.fromEntries(new FormData(f));
    const amt = Number(String(d.amount).replace(/,/g,''));
    const res = withdraw(amt, d.bankAccountId);
    if (res.ok) { fb('withdraw', res); fb('wallet', res); go('wallet'); return; }
    S.feedback['withdrawForm'] = { amount: d.amount }; fb('withdraw', res); render(); return;
  }
  if (kind === 'sim') {
    const d = Object.fromEntries(new FormData(f));
    S.scenario = d.scenario; audit('SET_SCENARIO', 'Gateway simulator', d.scenario); fb('sim', {ok:true, msg:`Gateway now answers: ${d.scenario}.`}); save(); render();
  }
});

document.addEventListener('change', e => {
  if (e.target.dataset.roleFor) {
    const u = S.users.find(x => x.id === Number(e.target.dataset.roleFor));
    const old = u.role; u.role = e.target.value;
    audit('ROLE_CHANGE', u.username, `${old} → ${u.role}`); save();
    if (S.user && S.user.id === u.id) S.user = u;
    render();
  }
  if (e.target.dataset.filter) { S.feedback[e.target.dataset.filter] = e.target.value; save(); render(); }
});
document.addEventListener('input', e => {
  if (e.target.dataset.filter) { S.feedback[e.target.dataset.filter] = e.target.value; save(); const pos = e.target.selectionStart; render(); const n = document.getElementById('aq'); if (n) { n.focus(); n.setSelectionRange(pos,pos); } }
});

window.addEventListener('hashchange', render);
render();













