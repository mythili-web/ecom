import { Component, OnInit, OnDestroy } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subscription } from 'rxjs';
import { IOrderSummaryDTO } from 'app/shared/model/order-summary-dto.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { ITEMS_PER_PAGE } from 'app/config/pagination.constants';
import { VENDOR_ORDERS_ROUTES } from 'app/ecom-vendor/ecom-vendor.constants';
import { VendorOrdersService } from './vendor-orders.service';

@Component({
  selector: 'app-vendor-orders',
  templateUrl: './vendor-orders.component.html',
  styleUrls: ['./vendor-orders.component.scss'],
})
export class VendorOrdersComponent implements OnInit, OnDestroy {
  orders: IOrderSummaryDTO[] = [];
  loading = false;
  totalItems = 0;
  itemsPerPage = ITEMS_PER_PAGE;
  page = 0;
  predicate = 'id';
  ascending = true;

  orderStatuses = [
    { value: OrderStatus.PENDING, label: 'PENDING' },
    { value: OrderStatus.CONFIRMED, label: 'CONFIRMED' },
    { value: OrderStatus.PROCESSING, label: 'PROCESSING' },
    { value: OrderStatus.SHIPPED, label: 'SHIPPED' },
    { value: OrderStatus.DELIVERED, label: 'DELIVERED' },
    { value: OrderStatus.CANCELLED, label: 'CANCELLED' },
    { value: OrderStatus.RETURNED, label: 'RETURNED' },
    { value: OrderStatus.REFUNDED, label: 'REFUNDED' },
  ];

  filterForm: FormGroup;

  private subscriptions: Subscription[] = [];

  constructor(private fb: FormBuilder, private vendorOrdersService: VendorOrdersService) {
    const today = new Date();
    const todayString = today.toISOString().split('T')[0];
    this.filterForm = this.fb.group({
      status: [OrderStatus.CONFIRMED],
      fromDate: [todayString],
      toDate: [todayString],
    });
  }

  ngOnInit(): void {
    this.loadOrders();
  }

  ngOnDestroy(): void {
    this.subscriptions.forEach(sub => sub.unsubscribe());
  }

  loadOrders(): void {
    this.loading = true;
    const filters = this.filterForm.value;

    this.vendorOrdersService
      .query(filters.status, filters.fromDate, filters.toDate, this.page, this.itemsPerPage, [
        `${this.predicate},${this.ascending ? 'asc' : 'desc'}`,
      ])
      .subscribe({
        next: (res: HttpResponse<IOrderSummaryDTO[]>) => {
          this.orders = res.body || [];
          this.totalItems = parseInt(res.headers.get('X-Total-Count') || '0', 10);
          this.loading = false;
        },
        error: () => {
          this.orders = [];
          this.totalItems = 0;
          this.loading = false;
        },
      });
  }

  onFilterChange(): void {
    this.page = 0;
    this.loadOrders();
  }

  onPageChange(page: number): void {
    this.page = page;
    this.loadOrders();
  }

  trackId(index: number, item: IOrderSummaryDTO): any {
    return item.id;
  }

  getStatusBadgeClass(status: OrderStatus | null | undefined): string {
    switch (status) {
      case OrderStatus.PENDING:
        return 'bg-warning text-dark';
      case OrderStatus.CONFIRMED:
        return 'bg-info text-white';
      case OrderStatus.PROCESSING:
        return 'bg-primary text-white';
      case OrderStatus.SHIPPED:
        return 'bg-secondary text-white';
      case OrderStatus.DELIVERED:
        return 'bg-success text-white';
      case OrderStatus.CANCELLED:
        return 'bg-danger text-white';
      case OrderStatus.RETURNED:
        return 'bg-warning text-dark';
      case OrderStatus.REFUNDED:
        return 'bg-light text-dark';
      default:
        return 'bg-secondary text-white';
    }
  }

  getPaymentStatusBadgeClass(status: any): string {
    switch (status) {
      case 'PENDING':
        return 'bg-warning text-dark';
      case 'COMPLETED':
        return 'bg-success text-white';
      case 'FAILED':
        return 'bg-danger text-white';
      case 'REFUNDED':
        return 'bg-info text-white';
      default:
        return 'bg-secondary text-white';
    }
  }

  viewOrderDetails(order: IOrderSummaryDTO): void {
    // TODO: Implement order details view
    console.log('View order details:', order);
  }

  getPageNumbers(): number[] {
    const totalPages = Math.ceil(this.totalItems / this.itemsPerPage);
    const startPage = Math.max(0, this.page - 2);
    const endPage = Math.min(totalPages - 1, this.page + 2);
    const pages: number[] = [];
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    return pages;
  }
}
