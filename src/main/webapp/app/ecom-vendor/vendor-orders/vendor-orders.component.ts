import { Component, OnInit, OnDestroy } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Subscription } from 'rxjs';
import { IOrderSummaryDTO } from 'app/shared/model/order-summary-dto.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { OrderItemStatus } from 'app/entities/enumerations/order-item-status.model';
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
  selectedOrder: IOrderSummaryDTO | null = null;
  selectedItem: any = null;
  selectedStatusToChange: string = '';
  showOrderDetailsModal = false;
  showStatusChangeModal = false;
  loading = false;
  totalItems = 0;
  itemsPerPage = ITEMS_PER_PAGE;
  page = 0;
  predicate = 'id';
  ascending = true;

  orderStatuses = [
    { value: OrderItemStatus.PENDING, label: 'PENDING' },
    { value: OrderItemStatus.CONFIRMED, label: 'CONFIRMED' },
    { value: OrderItemStatus.PROCESSING, label: 'PROCESSING' },
    { value: OrderItemStatus.SHIPPED, label: 'SHIPPED' },
    { value: OrderItemStatus.DELIVERED, label: 'DELIVERED' },
    { value: OrderItemStatus.CANCELLED, label: 'CANCELLED' },
    { value: OrderItemStatus.RETURNED, label: 'RETURNED' },
    { value: OrderItemStatus.REFUNDED, label: 'REFUNDED' },
  ];

  filterForm: FormGroup;

  private subscriptions: Subscription[] = [];

  constructor(private fb: FormBuilder, private vendorOrdersService: VendorOrdersService) {
    const today = new Date();
    const todayString = today.toISOString().split('T')[0];
    this.filterForm = this.fb.group({
      status: [OrderItemStatus.CONFIRMED],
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
    console.log('Opening modal for order:', order);
    this.selectedOrder = order;
    this.showOrderDetailsModal = true;
    // Prevent body scrolling when modal is open
    document.body.style.overflow = 'hidden';
  }

  closeModal(): void {
    console.log('Closing modal');
    this.selectedOrder = null;
    this.selectedItem = null;
    this.selectedStatusToChange = '';
    this.showOrderDetailsModal = false;
    this.showStatusChangeModal = false;
    // Restore body scrolling
    document.body.style.overflow = 'auto';
  }

  openStatusChangeModal(item: any): void {
    // Open inline status-change UI for the clicked item (do not use the modal popup)
    console.log('Opening inline status change UI for item:', item);
    this.selectedItem = item;
    this.selectedStatusToChange = '';
  }

  closeStatusChangeModal(): void {
    // Close inline status-change UI
    console.log('Closing inline status change UI');
    this.selectedItem = null;
    this.selectedStatusToChange = '';
    // keep showStatusChangeModal untouched to avoid interfering with other modal flows
  }

  confirmStatusChange(): void {
    if (!this.selectedStatusToChange) {
      alert('Please select a status to change to.');
      return;
    }
    console.log('Confirming status change for item:', this.selectedItem, 'to status:', this.selectedStatusToChange);
    // TODO: Implement actual status change logic
    // After confirming, close the inline UI
    this.closeStatusChangeModal();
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

  getShippingAddress(): any {
    if (!this.selectedOrder?.addresses) {
      return null;
    }
    return (
      this.selectedOrder.addresses.find(
        (address: any) =>
          address.type === 'SHIPPING' ||
          address.type === 'shipping' ||
          address.userAddress?.addressType === 'SHIPPING' ||
          address.userAddress?.addressType === 'shipping'
      ) || this.selectedOrder.addresses[0]
    ); // fallback to first address if no type match
  }

  getBillingAddress(): any {
    if (!this.selectedOrder?.addresses) {
      return null;
    }
    return (
      this.selectedOrder.addresses.find(
        (address: any) =>
          address.type === 'BILLING' ||
          address.type === 'billing' ||
          address.userAddress?.addressType === 'BILLING' ||
          address.userAddress?.addressType === 'billing'
      ) || (this.selectedOrder.addresses.length > 1 ? this.selectedOrder.addresses[1] : null)
    ); // fallback to second address if no type match
  }

  getAvailableStatuses(): string[] {
    const allStatuses = [
      OrderItemStatus.PENDING,
      OrderItemStatus.CONFIRMED,
      OrderItemStatus.PROCESSING,
      OrderItemStatus.SHIPPED,
      OrderItemStatus.DELIVERED,
      OrderItemStatus.CANCELLED,
      OrderItemStatus.RETURNED,
      OrderItemStatus.REFUNDED,
    ];
    return allStatuses.filter(status => status !== this.selectedItem?.status);
  }
}
