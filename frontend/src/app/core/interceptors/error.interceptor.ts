import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';
import { NoticeService } from '../services/notice.service';

export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const noticeService = inject(NoticeService);
  const authService = inject(AuthService);
  const router = inject(Router);

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      const message = error.error?.error?.message || error.error?.message || '请求失败，请稍后重试';
      if (error.status === 401) {
        authService.logout();
        noticeService.showError('登录状态已失效，请重新登录');
        void router.navigate(['/login']);
      } else {
        noticeService.showError(message);
      }
      return throwError(() => error);
    })
  );
};

