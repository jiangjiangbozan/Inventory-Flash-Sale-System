import { Injectable, signal } from '@angular/core';

export interface NoticeState {
  type: 'success' | 'error';
  text: string;
}

@Injectable({
  providedIn: 'root'
})
export class NoticeService {
  private readonly noticeState = signal<NoticeState | null>(null);

  readonly notice = this.noticeState.asReadonly();

  showSuccess(text: string): void {
    this.noticeState.set({ type: 'success', text });
  }

  showError(text: string): void {
    this.noticeState.set({ type: 'error', text });
  }

  clear(): void {
    this.noticeState.set(null);
  }
}

