import { Component } from '@angular/core';

@Component({
  selector: 'app-forgot-password',
  template: `
    <div class="d-flex justify-content-center align-items-center" style="min-height: 70vh; background: #f5f6fa;">
      <div class="card shadow-lg p-4" style="width: 400px; border-radius: 16px;">
        <div class="text-center mb-4" style="padding-top: 12px; padding-bottom: 12px;">
          <h2 class="fw-bold" style="color: #2d3436;">Forgot Password?</h2>
          <p class="text-muted">Enter your email to reset your password</p>
        </div>
        <form>
          <div class="mb-3">
            <label for="email" class="form-label">Email</label>
            <input type="email" class="form-control" id="email" placeholder="Enter your email" required />
          </div>
          <button type="submit" class="btn btn-primary w-100 mb-3" style="border-radius: 8px; font-size: 1.1rem;">Send Reset Link</button>
        </form>
      </div>
    </div>
  `,
})
export class ForgotPasswordComponent {}
