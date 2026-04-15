import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../core/services/auth.service';
import { NoticeService } from '../core/services/notice.service';

@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="feature-card login-shell">
      <div class="login-story">
        <p class="section-kicker">Secure Sign-In</p>
        <h1 class="section-title">进入业务控制台</h1>
        <p class="section-note">
          登录后可访问订单中心、秒杀受理和受保护的业务接口。鉴权链路由 Spring Security 与 JWT 提供支持。
        </p>

        <div class="dashboard-grid">
          <article class="metric-card">
            <p class="label">认证方式</p>
            <p class="value detail-small">JWT</p>
            <p class="hint">登录成功后由前端自动携带 Token</p>
          </article>
          <article class="metric-card">
            <p class="label">安全策略</p>
            <p class="value detail-small">BCrypt</p>
            <p class="hint">用户密码在服务端加密存储</p>
          </article>
        </div>

        <div class="soft-panel login-note">
          <strong>建议流程</strong>
          <p>登录后先浏览商品目录，再进入订单中心或秒杀中心体验完整业务链路。</p>
        </div>
      </div>

      <form class="login-form" [formGroup]="form" (ngSubmit)="submit()">
        <div>
          <p class="form-title">账号登录</p>
          <p class="muted-text">请输入已注册的用户名与密码。</p>
        </div>

        <label class="field">
          <span>用户名</span>
          <input formControlName="username" class="form-control" placeholder="请输入用户名">
        </label>
        @if (form.controls.username.touched && form.controls.username.invalid) {
          <small class="field-error">用户名长度需在 3 到 64 之间。</small>
        }

        <label class="field">
          <span>密码</span>
          <input type="password" formControlName="password" class="form-control" placeholder="请输入密码">
        </label>
        @if (form.controls.password.touched && form.controls.password.invalid) {
          <small class="field-error">密码长度需在 6 到 64 之间。</small>
        }

        <button type="submit" class="btn btn-dark btn-block" [disabled]="form.invalid">登录系统</button>
      </form>
    </section>
  `,
  styles: [`
    .login-shell {
      display: grid;
      grid-template-columns: 1.25fr 0.75fr;
      gap: 22px;
      padding: 30px;
    }

    .login-story {
      display: grid;
      gap: 22px;
      align-content: start;
    }

    .login-note p {
      margin: 8px 0 0;
      line-height: 1.8;
    }

    .login-form {
      display: grid;
      gap: 14px;
      padding: 24px;
      border-radius: 28px;
      background: linear-gradient(180deg, rgba(8, 29, 52, 0.96), rgba(17, 54, 84, 0.92));
      color: var(--text-inverse);
      box-shadow: 0 20px 50px rgba(10, 27, 47, 0.18);
    }

    .form-title {
      margin: 0;
      font-family: var(--font-display);
      font-size: 1.6rem;
    }

    .field {
      display: grid;
      gap: 8px;
    }

    .field span {
      color: rgba(248, 251, 255, 0.76);
    }

    .field-error {
      color: #fecdd3;
    }

    .detail-small {
      font-size: 1.3rem;
    }

    @media (max-width: 960px) {
      .login-shell {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class LoginPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly noticeService = inject(NoticeService);
  private readonly router = inject(Router);

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(64)]],
    password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(64)]]
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.authService.login(this.form.getRawValue()).subscribe({
      next: () => {
        this.noticeService.showSuccess('登录成功');
        void this.router.navigate(['/products']);
      }
    });
  }
}
