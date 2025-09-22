import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class SidebarService {
  private isCollapsedSubject = new BehaviorSubject<boolean>(false);
  public isCollapsed$ = this.isCollapsedSubject.asObservable();

  constructor() {}

  toggleSidebar(): void {
    this.isCollapsedSubject.next(!this.isCollapsedSubject.value);
  }

  setCollapsedState(isCollapsed: boolean): void {
    this.isCollapsedSubject.next(isCollapsed);
  }

  get isCollapsed(): boolean {
    return this.isCollapsedSubject.value;
  }
}
