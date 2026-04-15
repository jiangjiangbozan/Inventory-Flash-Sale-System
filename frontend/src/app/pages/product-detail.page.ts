import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { Product } from '../core/models/product.model';
import { AuthService } from '../core/services/auth.service';
import { NoticeService } from '../core/services/notice.service';
import { OrderService } from '../core/services/order.service';
import { ProductService } from '../core/services/product.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    @if (product) {
      <section class="feature-card detail-shell">
        <div class="detail-hero">
          <p class="section-kicker">Product Detail</p>
          <h1 class="section-title">{{ product.name }}</h1>
          <p class="section-note">
            {{ product.description || '当前商品尚未补充详细描述，可在后续接入商品管理后台时完善规格、卖点和发货说明。' }}
          </p>

          <div class="dashboard-grid">
            <article class="metric-card">
              <p class="label">商品状态</p>
              <p class="value">{{ product.status === 1 ? '上架' : '下架' }}</p>
              <p class="hint">当前可售状态由后端商品状态字段驱动</p>
            </article>
            <article class="metric-card">
              <p class="label">商品价格</p>
              <p class="value">{{ toCurrency(product.price) }}</p>
              <p class="hint">金额单位为分，前端按人民币格式展示</p>
            </article>
            <article class="metric-card">
              <p class="label">创建时间</p>
              <p class="value detail-small">{{ product.createdTime | date:'yyyy-MM-dd' }}</p>
              <p class="hint">{{ product.createdTime | date:'HH:mm:ss' }}</p>
            </article>
          </div>
        </div>

        <aside class="purchase-panel">
          <div class="purchase-head">
            <span class="status-pill" [class.success]="product.status === 1" [class.muted]="product.status === 0">
              {{ product.status === 1 ? '可下单' : '已下架' }}
            </span>
            <strong>{{ toCurrency(product.price) }}</strong>
          </div>

          <label class="purchase-field">
            <span>购买数量</span>
            <input type="number" min="1" [(ngModel)]="quantity" class="form-control">
          </label>

          <button class="btn btn-dark btn-block" type="button" (click)="createOrder()">立即创建订单</button>

          <div class="soft-panel trust-note">
            <strong>业务提示</strong>
            <p>普通订单会进入订单中心；后续若触发取消，系统会自动回补库存并回滚排行榜统计。</p>
          </div>
        </aside>
      </section>
    }
  `,
  styles: [`
    .detail-shell {
      display: grid;
      grid-template-columns: 1.35fr 0.75fr;
      gap: 20px;
      padding: 30px;
    }

    .detail-hero {
      display: grid;
      gap: 22px;
      align-content: start;
    }

    .purchase-panel {
      display: grid;
      gap: 16px;
      align-content: start;
      padding: 22px;
      border-radius: 28px;
      background: var(--panel-strong);
      color: var(--text-inverse);
      box-shadow: 0 20px 50px rgba(10, 27, 47, 0.18);
    }

    .purchase-head {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      font-size: 1.8rem;
    }

    .purchase-head .status-pill {
      font-size: 0.88rem;
    }

    .purchase-field {
      display: grid;
      gap: 8px;
    }

    .purchase-field span {
      font-size: 0.92rem;
      color: rgba(248, 251, 255, 0.78);
    }

    .trust-note {
      background: rgba(255, 255, 255, 0.08);
      border-color: rgba(255, 255, 255, 0.12);
    }

    .trust-note p {
      margin: 8px 0 0;
      color: rgba(248, 251, 255, 0.72);
      line-height: 1.8;
    }

    .detail-small {
      font-size: 1.3rem;
      line-height: 1.2;
    }

    @media (max-width: 960px) {
      .detail-shell {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class ProductDetailPageComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly productService = inject(ProductService);
  private readonly orderService = inject(OrderService);
  private readonly authService = inject(AuthService);
  private readonly noticeService = inject(NoticeService);
  private readonly router = inject(Router);

  protected product: Product | null = null;
  protected quantity = 1;

  constructor() {
    const productId = Number(this.route.snapshot.paramMap.get('id'));
    this.productService.detail(productId).subscribe({
      next: (response) => {
        this.product = response.data;
      }
    });
  }

  protected createOrder(): void {
    if (!this.product) {
      return;
    }
    if (!this.authService.isAuthenticated()) {
      this.noticeService.showError('请先登录后再下单');
      void this.router.navigate(['/login']);
      return;
    }

    this.orderService.create({
      items: [{
        productId: this.product.id,
        quantity: this.quantity
      }]
    }).subscribe({
      next: () => {
        this.noticeService.showSuccess('订单创建成功');
        void this.router.navigate(['/orders']);
      }
    });
  }

  protected toCurrency(value: number): string {
    return `¥ ${(value / 100).toFixed(2)}`;
  }
}
