import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api.model';
import { ProductRank } from '../models/rank.model';

@Injectable({
  providedIn: 'root'
})
export class RankService {
  private readonly http = inject(HttpClient);

  top10(): Observable<ApiResponse<ProductRank[]>> {
    return this.http.get<ApiResponse<ProductRank[]>>('/api/rank/top10');
  }
}

