import { Component, OnInit, OnDestroy, ElementRef, Renderer2 } from '@angular/core';
import { Subscription } from 'rxjs';
import { ErrorService } from './error.service';

@Component({
  selector: 'sys-global-backend-error',
  template: `
    <div
      *ngIf="globalError"
      class="global-backend-error"
      role="status"
      aria-live="polite"
      style="position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);z-index:1050;background:#fff3f2;border:1px solid #f5c2c7;padding:16px 20px;text-align:center;display:flex;align-items:center;gap:12px;justify-content:center;max-width:720px;width:calc(100% - 40px);box-shadow:0 8px 24px rgba(0,0,0,0.12);border-radius:8px"
    >
      <svg
        width="48"
        height="48"
        viewBox="0 0 24 24"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        style="border-radius:6px;background:#fff;padding:4px"
      >
        <circle cx="12" cy="12" r="10" stroke="#b00020" stroke-width="1.5" fill="#fff3f2" />
        <path d="M12 8v5" stroke="#b00020" stroke-width="1.6" stroke-linecap="round" />
        <circle cx="12" cy="16.5" r="0.75" fill="#b00020" />
      </svg>
      <div>
        <div style="font-weight:600;color:#b00020">Service temporarily unavailable</div>
        <div style="color:#6b6b6b;font-size:0.9rem">We are having trouble reaching our servers. Please try again shortly.</div>
      </div>
    </div>
  `,
})
export class GlobalBackendErrorComponent implements OnInit, OnDestroy {
  globalError: any = null;
  private sub?: Subscription;
  private movedToBody = false;

  constructor(private errorService: ErrorService, private el: ElementRef, private renderer: Renderer2) {}

  ngOnInit(): void {
    // Subscribe to error state
    this.sub = this.errorService.getGlobalError().subscribe(err => {
      this.globalError = err;
    });

    // Move host element to document.body so `position: fixed` is relative to viewport.
    try {
      if (typeof document !== 'undefined' && this.el && this.el.nativeElement && document.body) {
        this.renderer.appendChild(document.body, this.el.nativeElement);
        this.movedToBody = true;
      }
    } catch (e) {
      // ignore in environments where document isn't available
      // keeping component in-place is acceptable fallback
    }
  }

  ngOnDestroy(): void {
    if (this.sub) {
      this.sub.unsubscribe();
    }
    // Remove from body if we moved it
    try {
      if (this.movedToBody && typeof document !== 'undefined' && this.el && this.el.nativeElement && document.body) {
        this.renderer.removeChild(document.body, this.el.nativeElement);
        this.movedToBody = false;
      }
    } catch (e) {
      // ignore
    }
  }
}
