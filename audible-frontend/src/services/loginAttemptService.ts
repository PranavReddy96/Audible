// src/services/loginAttemptService.ts
class LoginAttemptService {
  private attempts: Map<string, number> = new Map();
  private blockedIPs: Map<string, number> = new Map();
  private readonly MAX_ATTEMPTS = 3;
  private readonly BLOCK_DURATION = 60000; // 1 minute in ms

  isBlocked(ip: string): boolean {
    const unblockTime = this.blockedIPs.get(ip);
    if (!unblockTime) return false;

    if (Date.now() < unblockTime) {
      return true;
    }

    // Clear if block has expired
    this.blockedIPs.delete(ip);
    this.attempts.delete(ip);
    return false;
  }

  recordFailedAttempt(ip: string): void {
    const attempts = (this.attempts.get(ip) || 0) + 1;
    this.attempts.set(ip, attempts);

    if (attempts >= this.MAX_ATTEMPTS) {
      this.blockedIPs.set(ip, Date.now() + this.BLOCK_DURATION);
    }
  }

  resetAttempts(ip: string): void {
    this.attempts.delete(ip);
    this.blockedIPs.delete(ip);
  }

  getRemainingTime(ip: string): number {
    const unblockTime = this.blockedIPs.get(ip);
    return unblockTime ? Math.max(0, unblockTime - Date.now()) : 0;
  }
}

export const loginAttemptService = new LoginAttemptService();