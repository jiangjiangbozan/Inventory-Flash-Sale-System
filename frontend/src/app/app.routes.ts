import { Routes } from '@angular/router';

import { authGuard } from './core/guards/auth.guard';
import { LoginPageComponent } from './pages/login.page';
import { OrderListPageComponent } from './pages/order-list.page';
import { ProductDetailPageComponent } from './pages/product-detail.page';
import { ProductListPageComponent } from './pages/product-list.page';
import { RankingPageComponent } from './pages/ranking.page';
import { SeckillPageComponent } from './pages/seckill.page';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'products'
  },
  {
    path: 'login',
    component: LoginPageComponent
  },
  {
    path: 'products',
    component: ProductListPageComponent
  },
  {
    path: 'products/:id',
    component: ProductDetailPageComponent
  },
  {
    path: 'orders',
    component: OrderListPageComponent,
    canActivate: [authGuard]
  },
  {
    path: 'seckill',
    component: SeckillPageComponent
  },
  {
    path: 'ranking',
    component: RankingPageComponent
  },
  {
    path: '**',
    redirectTo: 'products'
  }
];
