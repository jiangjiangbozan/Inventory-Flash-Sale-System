import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Product } from '../core/models/product.model';
import { ProductService } from '../core/services/product.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="feature-card product-workspace">
      <div class="workspace-head">
        <div>
          <p class="section-kicker">Product Operations</p>
          <h1 class="section-title">商品运营视图</h1>
          <p class="section-note">
            面向商品浏览与转化的统一工作台。这里集中展示商品状态、当前页数据量、上架商品占比和当前搜索条件。
          </p>
        </div>

        <div class="action-row">
          <input
            [(ngModel)]="keyword"
            class="form-control search-input"
            placeholder="输入商品名称模糊搜索"
            (keyup.enter)="loadProducts(0)">
          <button class="btn btn-dark" type="button" (click)="loadProducts(0)">搜索商品</button>
        </div>
      </div>

      <div class="dashboard-grid">
        <article class="metric-card">
          <p class="label">当前页商品</p>
          <p class="value">{{ products().length }}</p>
          <p class="hint">当前结果集中的可视化商品数</p>
        </article>
        <article class="metric-card">
          <p class="label">上架商品</p>
          <p class="value">{{ onlineCount() }}</p>
          <p class="hint">当前页状态为上架的商品数量</p>
        </article>
        <article class="metric-card">
          <p class="label">总记录数</p>
          <p class="value">{{ totalElements() }}</p>
          <p class="hint">后端分页返回的总商品量</p>
        </article>
        <article class="metric-card">
          <p class="label">搜索条件</p>
          <p class="value search-value">{{ keyword.trim() || '全部' }}</p>
          <p class="hint">用于快速确认当前查询上下文</p>
        </article>
      </div>

      @if (products().length) {
        <section class="catalog-grid">
          @for (product of products(); track product.id) {
            <article class="catalog-card">
              <div class="catalog-top">
                <span class="status-pill" [class.success]="product.status === 1" [class.muted]="product.status === 0">
                  {{ product.status === 1 ? '上架中' : '已下架' }}
                </span>
                <span class="catalog-id">#{{ product.id }}</span>
              </div>

              <h2>{{ product.name }}</h2>
              <p class="catalog-description">{{ product.description || '暂无商品描述，建议后续补充卖点与规格说明。' }}</p>

              <div class="catalog-meta">
                <div>
                  <span class="meta-label">价格</span>
                  <strong>{{ toCurrency(product.price) }}</strong>
                </div>
                <div>
                  <span class="meta-label">创建时间</span>
                  <strong>{{ product.createdTime | date:'yyyy-MM-dd HH:mm' }}</strong>
                </div>
              </div>

              <div class="catalog-actions">
                <a class="btn btn-outline-dark btn-sm" [routerLink]="['/products', product.id]">查看详情</a>
              </div>
            </article>
          }
        </section>
      } @else {
        <div class="empty-state">当前条件下没有商品数据，可以切换关键词后重新搜索。</div>
      }

      <footer class="catalog-footer">
        <div class="pager-state">
          <strong>分页</strong>
          <span>第 {{ page() + 1 }} / {{ totalPages() || 1 }} 页</span>
        </div>

        <div class="action-row">
          <button class="btn btn-outline-secondary" [disabled]="page() <= 0" (click)="loadProducts(page() - 1)">上一页</button>
          <button class="btn btn-outline-secondary" [disabled]="page() + 1 >= totalPages()" (click)="loadProducts(page() + 1)">下一页</button>
        </div>
      </footer>
    </section>
  `,
  styles: [`
    .product-workspace {
      padding: 30px;
    }

    .workspace-head,
    .catalog-footer {
      display: flex;
      align-items: end;
      justify-content: space-between;
      gap: 16px;
    }

    .search-input {
      width: min(360px, 100%);
      min-width: 240px;
    }

    .catalog-grid {
      margin-top: 22px;
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
      gap: 18px;
    }

    .catalog-card {
      padding: 22px;
      border-radius: 26px;
      border: 1px solid var(--border);
      background:
        linear-gradient(180deg, rgba(255, 255, 255, 0.92), rgba(247, 249, 252, 0.96));
      box-shadow: var(--shadow-soft);
      transition: transform 180ms ease, box-shadow 180ms ease;
    }

    .catalog-card:hover {
      transform: translateY(-4px);
      box-shadow: 0 18px 40px rgba(16, 36, 59, 0.1);
    }

    .catalog-top,
    .catalog-meta,
    .catalog-actions {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
    }

    .catalog-id {
      color: var(--text-muted);
      font-size: 0.9rem;
    }

    h2 {
      margin: 18px 0 10px;
      font-size: 1.2rem;
      line-height: 1.2;
    }

    .catalog-description {
      min-height: 72px;
      color: var(--text-muted);
      line-height: 1.8;
    }

    .catalog-meta {
      margin-top: 18px;
      align-items: start;
    }

    .catalog-meta > div {
      display: grid;
      gap: 6px;
    }

    .meta-label {
      font-size: 0.76rem;
      text-transform: uppercase;
      letter-spacing: 0.16em;
      color: var(--text-muted);
    }

    .catalog-footer {
      margin-top: 22px;
      padding-top: 18px;
      border-top: 1px solid rgba(16, 36, 59, 0.08);
    }

    .pager-state {
      display: grid;
      gap: 4px;
    }

    .search-value {
      font-size: 1rem;
      line-height: 1.3;
      word-break: break-word;
    }

    @media (max-width: 900px) {
      .workspace-head,
      .catalog-footer {
        flex-direction: column;
        align-items: stretch;
      }

      .search-input {
        width: 100%;
      }
    }
  `]
})
export class ProductListPageComponent {
  private readonly productService = inject(ProductService);

  protected readonly products = signal<Product[]>([]);
  protected readonly page = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly totalElements = signal(0);
  protected readonly onlineCount = computed(() => this.products().filter((item) => item.status === 1).length);
  protected keyword = '';

  constructor() {
    this.loadProducts(0);
  }

  protected loadProducts(page: number): void {
    this.productService.list(page, 8, this.keyword).subscribe({
      next: (response) => {
        this.products.set(response.data.items);
        this.page.set(response.data.page);
        this.totalPages.set(response.data.totalPages);
        this.totalElements.set(response.data.totalElements);
      }
    });
  }

  protected toCurrency(value: number): string {
    return `¥ ${(value / 100).toFixed(2)}`;
  }
}
