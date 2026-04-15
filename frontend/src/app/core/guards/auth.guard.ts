import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from '../services/auth.service';
import { NoticeService } from '../services/notice.service';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const noticeService = inject(NoticeService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  noticeService.showError('请先登录后再访问该页面');
  return router.createUrlTree(['/login']);
};
