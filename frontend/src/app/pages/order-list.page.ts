import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';

import { OrderRecord } from '../core/models/order.model';
import { NoticeService } from '../core/services/notice.service';
import { OrderService } from '../core/services/order.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="feature-card order-shell">
      <div class="workspace-head">
        <div>
          <p class="section-kicker">Order Center</p>
          <h1 class="section-title">订单控制台</h1>
          <p class="section-note">
            聚合普通订单与秒杀订单的生命周期信息，支持待支付订单取消，并直观展示当前状态与订单构成。
          </p>
        </div>

        <button class="btn btn-dark" type="button" (click)="loadOrders()">刷新订单</button>
      </div>

      <div class="dashboard-grid">
        <article class="metric-card">
          <p class="label">订单总数</p>
          <p class="value">{{ orders().length }}</p>
          <p class="hint">当前账号下所有订单数量</p>
        </article>
        <article class="metric-card">
          <p class="label">待支付</p>
          <p class="value">{{ pendingCount() }}</p>
          <p class="hint">仍可取消的订单数</p>
        </article>
        <article class="metric-card">
          <p class="label">秒杀订单</p>
          <p class="value">{{ seckillCount() }}</p>
          <p class="hint">订单类型为秒杀的记录数</p>
        </article>
        <article class="metric-card">
          <p class="label">累计金额</p>
          <p class="value">{{ toCurrency(totalAmount()) }}</p>
          <p class="hint">当前列表订单总金额</p>
        </article>
      </div>

      @if (orders().length) {
        <div class="order-list">
          @for (order of orders(); track order.orderId) {
            <article class="order-card">
              <div class="order-head">
                <div>
                  <div class="order-title-row">
                    <h2>#{{ order.orderId }}</h2>
                    <span class="status-pill" [class.success]="order.status === 1" [class.danger]="order.status === 2">
                      {{ orderStatus(order.status) }}
                    </span>
                    <span class="status-pill muted">{{ orderType(order.orderType) }}</span>
                  </div>
                  <p class="muted-text">{{ order.createdTime | date:'yyyy-MM-dd HH:mm:ss' }}</p>
                </div>

                <div class="order-side">
                  <strong>{{ toCurrency(order.totalPrice) }}</strong>
                  @if (order.status === 0) {
                    <button class="btn btn-outline-danger btn-sm" type="button" (click)="cancel(order.orderId)">取消订单</button>
                  }
                </div>
              </div>

              <div class="item-grid">
                @for (item of order.items; track item.orderItemId) {
                  <div class="item-card">
                    <span class="muted-text">商品 ID</span>
                    <strong>{{ item.productId }}</strong>
                    <span class="muted-text">x{{ item.quantity }}</span>
                    <strong>{{ toCurrency(item.price) }}</strong>
                  </div>
                }
              </div>

              @if (order.seckillActivityId) {
                <div class="soft-panel seckill-note">
                  <strong>关联秒杀活动：</strong>
                  <span>#{{ order.seckillActivityId }}</span>
                </div>
              }
            </article>
          }
        </div>
      } @else {
        <div class="empty-state">当前账号尚无订单，建议先从商品目录或秒杀中心发起业务流程。</div>
      }
    </section>
  `,
  styles: [`
    .order-shell {
      padding: 30px;
    }

    .workspace-head,
    .order-head,
    .order-title-row,
    .order-side {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 14px;
    }

    .order-list {
      margin-top: 24px;
      display: grid;
      gap: 16px;
    }

    .order-card {
      padding: 22px;
      border-radius: 28px;
      border: 1px solid var(--border);
      background: rgba(255, 255, 255, 0.84);
      box-shadow: var(--shadow-soft);
    }

    .order-title-row {
      justify-content: flex-start;
      flex-wrap: wrap;
    }

    h2 {
      margin: 0;
      font-size: 1.15rem;
    }

    .item-grid {
      margin-top: 18px;
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 12px;
    }

    .item-card,
    .seckill-note {
      padding: 16px;
      border-radius: 18px;
      border: 1px solid rgba(16, 36, 59, 0.08);
      background: rgba(246, 248, 251, 0.92);
    }

    .item-card {
      display: grid;
      gap: 4px;
    }

    .seckill-note {
      margin-top: 16px;
      display: flex;
      gap: 8px;
      align-items: center;
    }

    @media (max-width: 900px) {
      .workspace-head,
      .order-head,
      .order-side {
        flex-direction: column;
        align-items: stretch;
      }
    }
  `]
})
export class OrderListPageComponent {
  private readonly orderService = inject(OrderService);
  private readonly noticeService = inject(NoticeService);

  protected readonly orders = signal<OrderRecord[]>([]);
  protected readonly pendingCount = computed(() => this.orders().filter((item) => item.status === 0).length);
  protected readonly seckillCount = computed(() => this.orders().filter((item) => item.orderType === 1).length);
  protected readonly totalAmount = computed(() => this.orders().reduce((sum, item) => sum + item.totalPrice, 0));

  constructor() {
    this.loadOrders();
  }

  protected loadOrders(): void {
    this.orderService.list().subscribe({
      next: (response) => {
        this.orders.set(response.data);
      }
    });
  }

  protected cancel(orderId: number): void {
    this.orderService.cancel(orderId).subscribe({
      next: () => {
        this.noticeService.showSuccess('订单已取消');
        this.loadOrders();
      }
    });
  }

  protected orderStatus(status: number): string {
    return status === 0 ? '待支付' : status === 1 ? '已支付' : '已取消';
  }

  protected orderType(orderType: number): string {
    return orderType === 1 ? '秒杀订单' : '普通订单';
  }

  protected toCurrency(value: number): string {
    return `¥ ${(value / 100).toFixed(2)}`;
  }
}
