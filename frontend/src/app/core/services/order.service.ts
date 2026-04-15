import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api.model';
import { CreateOrderRequest, OrderRecord } from '../models/order.model';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private readonly http = inject(HttpClient);

  create(payload: CreateOrderRequest): Observable<ApiResponse<OrderRecord>> {
    return this.http.post<ApiResponse<OrderRecord>>('/api/orders', payload);
  }

  list(): Observable<ApiResponse<OrderRecord[]>> {
    return this.http.get<ApiResponse<OrderRecord[]>>('/api/orders');
  }

  cancel(orderId: number): Observable<ApiResponse<OrderRecord>> {
    return this.http.post<ApiResponse<OrderRecord>>(`/api/orders/${orderId}/cancel`, {});
  }
}

