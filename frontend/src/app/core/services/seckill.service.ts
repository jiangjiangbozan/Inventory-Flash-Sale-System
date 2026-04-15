import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api.model';
import { SeckillActivity, SeckillSubmitResponse } from '../models/seckill.model';

@Injectable({
  providedIn: 'root'
})
export class SeckillService {
  private readonly http = inject(HttpClient);

  list(): Observable<ApiResponse<SeckillActivity[]>> {
    return this.http.get<ApiResponse<SeckillActivity[]>>('/api/seckill/activities');
  }

  submit(activityId: number): Observable<ApiResponse<SeckillSubmitResponse>> {
    return this.http.post<ApiResponse<SeckillSubmitResponse>>(`/api/seckill/${activityId}`, {});
  }
}

