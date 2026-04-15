import { CommonModule } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from './core/services/auth.service';
import { LoadingService } from './core/services/loading.service';
import { NoticeService } from './core/services/notice.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="shell">
      <header class="command-deck">
        <section class="command-brand">
          <p class="deck-kicker">Unified Commerce Console</p>
          <a class="deck-title" routerLink="/products">库存订单与秒杀系统</a>
          <p class="deck-summary">
            面向库存、订单、秒杀与排行榜的一体化运营控制台。前端页面已切换为更贴近企业后台的布局和信息密度。
          </p>

          <div class="deck-tags">
            <span class="status-pill success">Redis Cache Ready</span>
            <span class="status-pill">Seckill Workflow</span>
            <span class="status-pill">RabbitMQ Events</span>
          </div>
        </section>

        <section class="deck-side">
          <div class="identity-card">
            <p class="label">当前身份</p>
            <strong>{{ currentUsername() || '未登录访客' }}</strong>
            <span>{{ currentUsername() ? '可进行下单与秒杀操作' : '请登录后访问受保护功能' }}</span>
          </div>

          <div class="identity-actions">
            @if (currentUsername()) {
              <button class="btn btn-dark" type="button" (click)="logout()">退出登录</button>
            } @else {
              <a class="btn btn-dark" routerLink="/login">登录系统</a>
            }
          </div>
        </section>
      </header>

      <section class="workspace-nav">
        <nav class="nav-links">
          <a routerLink="/products" routerLinkActive="active">商品目录</a>
          <a routerLink="/seckill" routerLinkActive="active">秒杀中心</a>
          <a routerLink="/ranking" routerLinkActive="active">销售排行</a>
          <a routerLink="/orders" routerLinkActive="active">订单中心</a>
        </nav>

        <div class="nav-summary">
          <span>统一入口</span>
          <span>前台浏览 + 业务操作 + 核心指标</span>
        </div>
      </section>

      @if (notice()) {
        <section class="notice-bar" [class.error]="notice()?.type === 'error'" [class.success]="notice()?.type === 'success'">
          <div>
            <p class="notice-label">{{ notice()?.type === 'error' ? '系统提示' : '操作结果' }}</p>
            <strong>{{ notice()?.text }}</strong>
          </div>
          <button type="button" class="notice-close" (click)="dismissNotice()">关闭</button>
        </section>
      }

      <main class="page-frame">
        <router-outlet></router-outlet>
      </main>

      @if (isLoading()) {
        <div class="loading-mask">
          <div class="loader-card">
            <div class="loader-grid"></div>
            <p>企业控制台正在处理请求...</p>
          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    .shell {
      min-height: 100vh;
      padding: 24px;
    }

    .command-deck,
    .workspace-nav,
    .notice-bar,
    .page-frame {
      width: min(1240px, 100%);
      margin-left: auto;
      margin-right: auto;
    }

    .command-deck {
      display: grid;
      grid-template-columns: 1.5fr 0.8fr;
      gap: 18px;
      padding: 28px;
      border-radius: 34px;
      background:
        linear-gradient(140deg, rgba(8, 29, 52, 0.98), rgba(17, 54, 84, 0.92));
      box-shadow: 0 28px 80px rgba(10, 27, 47, 0.22);
      color: var(--text-inverse);
    }

    .deck-kicker,
    .notice-label {
      margin: 0 0 10px;
      text-transform: uppercase;
      letter-spacing: 0.26em;
      font-size: 0.74rem;
      opacity: 0.76;
    }

    .deck-title {
      display: inline-block;
      text-decoration: none;
      color: inherit;
      font-family: var(--font-display);
      font-size: clamp(2.4rem, 5vw, 4.6rem);
      line-height: 0.95;
      letter-spacing: -0.06em;
    }

    .deck-summary {
      max-width: 760px;
      margin: 18px 0 0;
      line-height: 1.8;
      color: rgba(248, 251, 255, 0.78);
    }

    .deck-tags {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      margin-top: 22px;
    }

    .deck-tags .status-pill {
      border-color: rgba(255, 255, 255, 0.14);
      background: rgba(255, 255, 255, 0.08);
      color: rgba(248, 251, 255, 0.92);
    }

    .deck-side {
      display: grid;
      gap: 14px;
      align-content: space-between;
    }

    .identity-card {
      padding: 20px;
      border-radius: 26px;
      background: rgba(255, 255, 255, 0.08);
      border: 1px solid rgba(255, 255, 255, 0.12);
      backdrop-filter: blur(10px);
    }

    .identity-card .label {
      margin: 0;
      font-size: 0.76rem;
      letter-spacing: 0.2em;
      text-transform: uppercase;
      opacity: 0.72;
    }

    .identity-card strong {
      display: block;
      margin-top: 12px;
      font-size: 1.35rem;
    }

    .identity-card span {
      display: block;
      margin-top: 10px;
      color: rgba(248, 251, 255, 0.7);
      line-height: 1.7;
    }

    .identity-actions {
      display: flex;
      justify-content: flex-end;
    }

    .identity-actions .btn {
      min-width: 120px;
    }

    .workspace-nav {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      margin-top: 18px;
      padding: 18px 22px;
      border-radius: 24px;
      border: 1px solid var(--border);
      background: rgba(255, 255, 255, 0.78);
      box-shadow: var(--shadow-soft);
    }

    .nav-links {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }

    .nav-links a {
      padding: 10px 16px;
      border-radius: 999px;
      text-decoration: none;
      color: var(--text-muted);
      border: 1px solid transparent;
      transition: 160ms ease;
    }

    .nav-links a.active,
    .nav-links a:hover {
      color: var(--text-main);
      background: var(--accent-soft);
      border-color: rgba(217, 119, 6, 0.16);
    }

    .nav-summary {
      display: grid;
      gap: 4px;
      justify-items: end;
      color: var(--text-muted);
      font-size: 0.9rem;
    }

    .notice-bar {
      margin-top: 18px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 18px;
      padding: 16px 20px;
      border-radius: 22px;
      background: rgba(255, 255, 255, 0.84);
      border: 1px solid var(--border);
      box-shadow: var(--shadow-soft);
    }

    .notice-bar.success {
      background: rgba(240, 253, 250, 0.92);
      border-color: rgba(15, 118, 110, 0.18);
      color: var(--success);
    }

    .notice-bar.error {
      background: rgba(255, 241, 242, 0.92);
      border-color: rgba(190, 18, 60, 0.18);
      color: var(--danger);
    }

    .notice-close {
      border: 0;
      background: transparent;
      color: inherit;
      cursor: pointer;
    }

    .page-frame {
      margin-top: 20px;
    }

    .loading-mask {
      position: fixed;
      inset: 0;
      display: grid;
      place-items: center;
      background: rgba(10, 27, 47, 0.28);
      backdrop-filter: blur(6px);
      z-index: 1000;
    }

    .loader-card {
      width: 220px;
      padding: 24px;
      text-align: center;
      color: var(--text-main);
      border-radius: 30px;
      background: rgba(255, 255, 255, 0.94);
      box-shadow: 0 30px 60px rgba(10, 27, 47, 0.18);
    }

    .loader-grid {
      width: 58px;
      height: 58px;
      margin: 0 auto 16px;
      border-radius: 18px;
      background:
        linear-gradient(90deg, var(--accent) 50%, transparent 50%),
        linear-gradient(transparent 50%, rgba(16, 36, 59, 0.14) 50%);
      background-size: 16px 16px;
      animation: pulse 1s ease infinite;
    }

    @keyframes pulse {
      0%, 100% {
        transform: scale(1);
        opacity: 0.85;
      }

      50% {
        transform: scale(1.08);
        opacity: 1;
      }
    }

    @media (max-width: 960px) {
      .command-deck {
        grid-template-columns: 1fr;
      }

      .workspace-nav {
        flex-direction: column;
        align-items: stretch;
      }

      .nav-summary {
        justify-items: start;
      }
    }
  `]
})
export class AppComponent {
  private readonly authService = inject(AuthService);
  private readonly loadingService = inject(LoadingService);
  private readonly noticeService = inject(NoticeService);

  protected readonly currentUsername = computed(() => this.authService.user()?.username ?? null);
  protected readonly isLoading = computed(() => this.loadingService.isLoading() > 0);
  protected readonly notice = computed(() => this.noticeService.notice());

  protected logout(): void {
    this.authService.logout();
    this.noticeService.showSuccess('已退出登录');
  }

  protected dismissNotice(): void {
    this.noticeService.clear();
  }
}
