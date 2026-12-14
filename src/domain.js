export function validateWithdrawal({ amount, available, dailyTotal, bankVerified }) {
  if (!Number.isFinite(amount) || amount < 10) return { ok: false, field: 'amount', message: 'Minimum withdrawal is RM 10.00.' };
  if (amount > available) return { ok: false, field: 'amount', message: 'Amount exceeds available balance.' };
  if (dailyTotal + amount > 5000) return { ok: false, field: 'amount', message: 'Daily limit is RM 5,000.00.' };
  if (!bankVerified) return { ok: false, field: 'bank', message: 'Verified bank account required.' };
  return { ok: true };
}

export function failedPayoutStatus(failedAttempts) {
  return failedAttempts >= 3 ? 'ESCALATED' : 'FAILED';
}

export function gatewayResult(scenario) {
  if (scenario === 'SUCCESS') return { result: 'SUCCESS', payoutStatus: 'PAID' };
  if (scenario === 'FAILED') return { result: 'FAILED', payoutStatus: 'FAILED' };
  return { result: 'UNKNOWN', payoutStatus: 'PENDING' };
}

export function queriedPayoutStatus(scenario) {
  if (scenario === 'SUCCESS') return 'PAID';
  if (scenario === 'FAILED') return 'FAILED';
  return 'UNKNOWN';
}

export function hasActivePolicy(policies, productId, customerId) {
  return policies.some(policy => policy.productId === productId && policy.customerId === customerId && policy.status === 'ACTIVE');
}
