import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { SeckillActivity } from '../core/models/seckill.model';
import { AuthService } from '../core/services/auth.service';
import { NoticeService } from '../core/services/notice.service';
import { SeckillService } from '../core/services/seckill.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="feature-card seckill-shell">
      <div class="workspace-head">
        <div>
          <p class="section-kicker">Flash Sale Engine</p>
          <h1 class="section-title">秒杀执行中心</h1>
          <p class="section-note">
            这里展示已配置的秒杀活动、剩余库存和活动窗口。前端只负责受理入口，真正的防重、防超卖和异步下单逻辑由 Redis 与 RabbitMQ 在后端执行。
          </p>
        </div>

        <button class="btn btn-dark" type="button" (click)="loadActivities()">刷新活动</button>
      </div>

      <div class="dashboard-grid">
        <article class="metric-card">
          <p class="label">活动数量</p>
          <p class="value">{{ activities().length }}</p>
          <p class="hint">当前已加载的秒杀活动数</p>
        </article>
        <article class="metric-card">
          <p class="label">进行中</p>
          <p class="value">{{ activeCount() }}</p>
          <p class="hint">状态为进行中的活动数</p>
        </article>
        <article class="metric-card">
          <p class="label">总库存</p>
          <p class="value">{{ totalStock() }}</p>
          <p class="hint">当前活动列表中的库存汇总</p>
        </article>
        <article class="metric-card">
          <p class="label">登录态</p>
          <p class="value">{{ authService.isAuthenticated() ? '已登录' : '访客' }}</p>
          <p class="hint">未登录用户不可发起秒杀请求</p>
        </article>
      </div>

      @if (activities().length) {
        <div class="activity-grid">
          @for (activity of activities(); track activity.activityId) {
            <article class="activity-card">
              <div class="activity-top">
                <span class="status-pill" [class.success]="activity.status === 1" [class.muted]="activity.status !== 1">
                  {{ activity.status === 1 ? '进行中' : activity.status === 0 ? '未开始' : '已结束' }}
                </span>
                <span class="muted-text">#{{ activity.activityId }}</span>
              </div>

              <h2>{{ activity.productName || ('商品 ' + activity.productId) }}</h2>
              <div class="price-strip">
                <span>秒杀价</span>
                <strong>{{ toCurrency(activity.seckillPrice) }}</strong>
              </div>

              <div class="timeline">
                <div>
                  <span class="muted-text">开始</span>
                  <strong>{{ activity.startTime | date:'MM-dd HH:mm:ss' }}</strong>
                </div>
                <div>
                  <span class="muted-text">结束</span>
                  <strong>{{ activity.endTime | date:'MM-dd HH:mm:ss' }}</strong>
                </div>
                <div>
                  <span class="muted-text">库存</span>
                  <strong>{{ activity.stock }}</strong>
                </div>
              </div>

              <button class="btn btn-dark btn-block" type="button" (click)="submit(activity.activityId)">立即抢购</button>
            </article>
          }
        </div>
      } @else {
        <div class="empty-state">尚未发现秒杀活动，可先通过后端接口创建活动后再回来查看。</div>
      }
    </section>
  `,
  styles: [`
    .seckill-shell {
      padding: 30px;
    }

    .workspace-head {
      display: flex;
      align-items: end;
      justify-content: space-between;
      gap: 16px;
    }

    .activity-grid {
      margin-top: 24px;
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
      gap: 18px;
    }

    .activity-card {
      padding: 22px;
      border-radius: 28px;
      background:
        radial-gradient(circle at top right, rgba(217, 119, 6, 0.14), transparent 28%),
        linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(247, 249, 252, 0.94));
      border: 1px solid rgba(217, 119, 6, 0.12);
      box-shadow: var(--shadow-soft);
    }

    .activity-top,
    .price-strip {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
    }

    h2 {
      margin: 18px 0 14px;
      font-size: 1.18rem;
      line-height: 1.3;
    }

    .price-strip {
      padding: 12px 14px;
      border-radius: 18px;
      background: rgba(16, 36, 59, 0.04);
    }

    .timeline {
      margin: 18px 0;
      display: grid;
      gap: 10px;
    }

    .timeline div {
      display: flex;
      justify-content: space-between;
      gap: 12px;
      padding: 10px 0;
      border-bottom: 1px dashed rgba(16, 36, 59, 0.08);
    }

    @media (max-width: 900px) {
      .workspace-head {
        flex-direction: column;
        align-items: stretch;
      }
    }
  `]
})
export class SeckillPageComponent {
  protected readonly authService = inject(AuthService);

  private readonly seckillService = inject(SeckillService);
  private readonly noticeService = inject(NoticeService);
  private readonly router = inject(Router);

  protected readonly activities = signal<SeckillActivity[]>([]);
  protected readonly activeCount = computed(() => this.activities().filter((item) => item.status === 1).length);
  protected readonly totalStock = computed(() => this.activities().reduce((sum, item) => sum + item.stock, 0));

  constructor() {
    this.loadActivities();
  }

  protected loadActivities(): void {
    this.seckillService.list().subscribe({
      next: (response) => {
        this.activities.set(response.data);
      }
    });
  }

  protected submit(activityId: number): void {
    if (!this.authService.isAuthenticated()) {
      this.noticeService.showError('请先登录后参与秒杀');
      void this.router.navigate(['/login']);
      return;
    }

    this.seckillService.submit(activityId).subscribe({
      next: (response) => {
        this.noticeService.showSuccess(response.data.message);
      }
    });
  }

  protected toCurrency(value: number): string {
    return `¥ ${(value / 100).toFixed(2)}`;
  }
}
