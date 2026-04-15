import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';

import { ProductRank } from '../core/models/rank.model';
import { RankService } from '../core/services/rank.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="feature-card ranking-shell">
      <div class="workspace-head">
        <div>
          <p class="section-kicker">Sales Intelligence</p>
          <h1 class="section-title">商品热销排行</h1>
          <p class="section-note">
            排行榜数据来自 Redis ZSet。这里直观展示购买热度最高的商品，便于做运营曝光与秒杀活动筛选。
          </p>
        </div>
        <button class="btn btn-dark" type="button" (click)="loadRanking()">刷新排行</button>
      </div>

      <div class="dashboard-grid">
        <article class="metric-card">
          <p class="label">上榜商品</p>
          <p class="value">{{ ranking().length }}</p>
          <p class="hint">当前 Top 列表中的商品数</p>
        </article>
        <article class="metric-card">
          <p class="label">冠军销量</p>
          <p class="value">{{ championCount() }}</p>
          <p class="hint">榜首商品当前累计购买量</p>
        </article>
        <article class="metric-card">
          <p class="label">总热度</p>
          <p class="value">{{ totalPurchase() }}</p>
          <p class="hint">榜单商品购买量合计</p>
        </article>
      </div>

      @if (ranking().length) {
        <section class="podium">
          @for (item of topThree(); track item.productId; let index = $index) {
            <article class="podium-card">
              <span class="podium-rank">0{{ index + 1 }}</span>
              <h2>{{ item.productName }}</h2>
              <p class="muted-text">商品 ID：{{ item.productId }}</p>
              <strong>{{ item.purchaseCount }} 次</strong>
            </article>
          }
        </section>

        <div class="rank-list">
          @for (item of ranking(); track item.productId; let index = $index) {
            <article class="rank-card">
              <div class="rank-left">
                <div class="rank-no">{{ index + 1 }}</div>
                <div>
                  <h3>{{ item.productName }}</h3>
                  <p class="muted-text">商品 ID：{{ item.productId }}</p>
                </div>
              </div>
              <strong>{{ item.purchaseCount }} 次</strong>
            </article>
          }
        </div>
      } @else {
        <div class="empty-state">暂无排行数据，完成下单或秒杀后会自动进入该榜单。</div>
      }
    </section>
  `,
  styles: [`
    .ranking-shell {
      padding: 30px;
    }

    .workspace-head,
    .rank-card,
    .rank-left {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 14px;
    }

    .podium {
      margin-top: 24px;
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 16px;
    }

    .podium-card,
    .rank-card {
      border: 1px solid var(--border);
      background: rgba(255, 255, 255, 0.86);
      box-shadow: var(--shadow-soft);
    }

    .podium-card {
      padding: 24px;
      border-radius: 28px;
      background:
        radial-gradient(circle at top right, rgba(217, 119, 6, 0.12), transparent 25%),
        rgba(255, 255, 255, 0.9);
    }

    .podium-rank {
      display: inline-flex;
      min-width: 54px;
      justify-content: center;
      padding: 8px 12px;
      border-radius: 999px;
      background: var(--accent-soft);
      color: var(--accent-strong);
      font-weight: 700;
    }

    .podium-card h2,
    .rank-card h3 {
      margin: 18px 0 6px;
    }

    .podium-card strong,
    .rank-card strong {
      font-size: 1.3rem;
    }

    .rank-list {
      margin-top: 18px;
      display: grid;
      gap: 12px;
    }

    .rank-card {
      padding: 18px 20px;
      border-radius: 22px;
    }

    .rank-no {
      width: 48px;
      height: 48px;
      display: grid;
      place-items: center;
      border-radius: 16px;
      background: rgba(16, 36, 59, 0.06);
      font-weight: 700;
    }

    h3, p {
      margin: 0;
    }

    @media (max-width: 960px) {
      .workspace-head {
        flex-direction: column;
        align-items: stretch;
      }

      .podium {
        grid-template-columns: 1fr;
      }

      .rank-card,
      .rank-left {
        flex-direction: column;
        align-items: stretch;
      }
    }
  `]
})
export class RankingPageComponent {
  private readonly rankService = inject(RankService);

  protected readonly ranking = signal<ProductRank[]>([]);
  protected readonly topThree = computed(() => this.ranking().slice(0, 3));
  protected readonly championCount = computed(() => this.ranking()[0]?.purchaseCount ?? 0);
  protected readonly totalPurchase = computed(() => this.ranking().reduce((sum, item) => sum + item.purchaseCount, 0));

  constructor() {
    this.loadRanking();
  }

  protected loadRanking(): void {
    this.rankService.top10().subscribe({
      next: (response) => {
        this.ranking.set(response.data);
      }
    });
  }
}
