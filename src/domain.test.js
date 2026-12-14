import { describe, expect, it } from 'vitest';
import { failedPayoutStatus, gatewayResult, hasActivePolicy, queriedPayoutStatus, validateWithdrawal } from './domain.js';

const valid = { amount: 100, available: 500, dailyTotal: 0, bankVerified: true };

describe('withdrawal validation', () => {
  it('accepts a valid withdrawal', () => expect(validateWithdrawal(valid)).toEqual({ ok: true }));
  it('rejects amounts below RM10 and negative amounts', () => {
    expect(validateWithdrawal({ ...valid, amount: 9.99 }).field).toBe('amount');
    expect(validateWithdrawal({ ...valid, amount: -1 }).field).toBe('amount');
  });
  it('rejects insufficient balance and the daily limit', () => {
    expect(validateWithdrawal({ ...valid, amount: 501 }).field).toBe('amount');
    expect(validateWithdrawal({ ...valid, amount: 1_000, dailyTotal: 4_500 }).field).toBe('amount');
    expect(validateWithdrawal({ ...valid, amount: 1_000, available: 1_500, dailyTotal: 4_000 })).toEqual({ ok: true });
  });
  it('requires a verified bank account', () => expect(validateWithdrawal({ ...valid, bankVerified: false }).field).toBe('bank'));
});

describe('payout failure transition', () => {
  it('keeps the first two failures retryable and escalates the third', () => {
    expect(failedPayoutStatus(1)).toBe('FAILED');
    expect(failedPayoutStatus(2)).toBe('FAILED');
    expect(failedPayoutStatus(3)).toBe('ESCALATED');
  });
  it('represents success, failure, and timeout as distinct gateway outcomes', () => {
    expect(gatewayResult('SUCCESS')).toEqual({ result: 'SUCCESS', payoutStatus: 'PAID' });
    expect(gatewayResult('FAILED')).toEqual({ result: 'FAILED', payoutStatus: 'FAILED' });
    expect(gatewayResult('TIMEOUT')).toEqual({ result: 'UNKNOWN', payoutStatus: 'PENDING' });
  });
  it('resolves known status queries and keeps timed-out queries unknown', () => {
    expect(queriedPayoutStatus('SUCCESS')).toBe('PAID');
    expect(queriedPayoutStatus('FAILED')).toBe('FAILED');
    expect(queriedPayoutStatus('TIMEOUT')).toBe('UNKNOWN');
  });
});

describe('repeat purchase rule', () => {
  const policies = [{ productId: 3, customerId: 1, status: 'ACTIVE' }];
  it('blocks a second active purchase for the same customer and product', () => {
    expect(hasActivePolicy(policies, 3, 1)).toBe(true);
    expect(hasActivePolicy(policies, 3, 2)).toBe(false);
    expect(hasActivePolicy(policies, 2, 1)).toBe(false);
  });
});
