import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api.model';
import { PageResponse, Product } from '../models/product.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private readonly http = inject(HttpClient);

  list(page: number, size: number, keyword: string): Observable<ApiResponse<PageResponse<Product>>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }

    return this.http.get<ApiResponse<PageResponse<Product>>>('/api/products', { params });
  }

  detail(productId: number): Observable<ApiResponse<Product>> {
    return this.http.get<ApiResponse<Product>>(`/api/products/${productId}`);
  }
}
