// Front-end bindings to TEAM_CONTRACT v1.1 MVC routes.
// The Vite prototype still uses local demo data; these are not JSON endpoints.
export const MVC_ROUTES = Object.freeze({
  login: { method: 'POST', path: '/login', view: 'login' },
  logout: { method: 'POST', path: '/logout' },
  register: { method: 'POST', path: '/register', view: 'register' },
  home: { method: 'GET', path: '/home', view: 'home' },
  terms: { method: 'GET', path: '/terms', view: 'terms' },
  adminUsers: { method: 'GET', path: '/admin/users', view: 'admin-users' },
  adminRole: id => `/admin/users/${id}/role`,
  complianceReports: { method: 'GET', path: '/compliance/reports', view: 'compliance-reports' },
  auditLogs: { method: 'GET', path: '/compliance/audit-logs', view: 'audit-logs' },
  wallet: { method: 'GET', path: '/wallet', view: 'wallet-dashboard' },
  transactions: { method: 'GET', path: '/wallet/transactions', view: 'wallet-transactions' },
  withdrawalForm: { method: 'GET', path: '/wallet/withdrawals/new', view: 'withdrawal-form' },
  withdrawalCreate: { method: 'POST', path: '/wallet/withdrawals' },
  withdrawalResult: id => `/wallet/withdrawals/${id}`,
  payouts: { method: 'GET', path: '/payouts', view: 'payout-list' },
  payoutDisburse: id => `/payouts/${id}/disburse`,
  payoutRetry: id => `/payouts/${id}/retry`,
  payoutResult: id => `/payouts/${id}`,
  simulator: { method: 'GET', path: '/simulator', view: 'simulator' },
  simulatorScenario: { method: 'POST', path: '/simulator/scenario' },
  reconciliation: { method: 'GET', path: '/reconciliation', view: 'reconciliation-console' },
  reconciliationRuns: { method: 'POST', path: '/reconciliation/runs' },
  reconciliationResult: id => `/reconciliation/runs/${id}`,
  products: { method: 'GET', path: '/products', view: 'product-list' },
  reinvestForm: { method: 'GET', path: '/reinvest/new', view: 'reinvest-form' },
  reinvest: { method: 'POST', path: '/reinvest' },
  reinvestResult: id => `/reinvest/${id}`,
  notifications: { method: 'GET', path: '/notifications', view: 'notifications' }
});

export function mvcPagePath(hash = window.location.hash) {
  const [route = '', query = ''] = hash.replace(/^#\/?/, '').split('?');
  const [area = '', page = '', id = ''] = route.split('/');
  if (!route || area === 'login') return MVC_ROUTES.login.path;
  if (area === 'register') return '/register';
  if (area === 'logout') return '/logout';
  if (area === 'home') return MVC_ROUTES.home.path;
  if (area === 'terms') return MVC_ROUTES.terms.path;
  if (area === 'wallet') {
    if (page === 'transactions') return MVC_ROUTES.transactions.path;
    if (page === 'withdrawals') return id === 'new' ? MVC_ROUTES.withdrawalForm.path : MVC_ROUTES.withdrawalResult(id);
    return MVC_ROUTES.wallet.path;
  }
  if (area === 'payouts') return page ? MVC_ROUTES.payoutResult(page) : MVC_ROUTES.payouts.path;
  if (area === 'products') return MVC_ROUTES.products.path;
  if (area === 'reinvest') {
    if (page !== 'new') return MVC_ROUTES.reinvestResult(page);
    const productId = new URLSearchParams(query).get('productId');
    return productId ? `${MVC_ROUTES.reinvestForm.path}?productId=${encodeURIComponent(productId)}` : MVC_ROUTES.reinvestForm.path;
  }
  if (area === 'notifications') return MVC_ROUTES.notifications.path;
  if (area === 'simulator') return MVC_ROUTES.simulator.path;
  if (area === 'reconciliation') return page === 'runs' && id ? MVC_ROUTES.reconciliationResult(id) : MVC_ROUTES.reconciliation.path;
  if (area === 'compliance') return page === 'audit-logs' ? MVC_ROUTES.auditLogs.path : MVC_ROUTES.complianceReports.path;
  if (area === 'admin') return MVC_ROUTES.adminUsers.path;
  return '/';
}
