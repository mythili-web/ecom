import { Component, OnInit, OnDestroy } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

import { IOrder } from 'app/entities/order/order.model';
import { ApiResponseDTO } from 'app/shared/address/address.service';
import { ECOMMERCE_ROUTES, COMPANY_INFO } from 'app/config/ecom.constants';
import { AccountService } from 'app/core/auth/account.service';
import { OrderDetailsModalComponent } from './order-details-modal.component';

interface OrderItemWithDetails {
  id: number;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  discountAmount: number;
  taxAmount: number;
  productName: string;
  productSku: string;
  productMainImage?: string;
  productThumbnail?: string;
  variantInfo?: string;
  status: string;
  createdDate: string;
  modifiedDate: string;
  orderId: number;
  orderNumber: string;
  orderDate: string;
  orderStatus: string;
  orderTotalAmount: number;
  orderFinalAmount: number;
  orderCurrency: string;
  orderPaymentStatus: string;
  shippingMethod?: string;
  trackingNumber?: string;
  estimatedDelivery?: string;
  actualDelivery?: string;
  isGift: boolean;
  giftMessage?: string;
  couponCode?: string;
  address: {
    id: number;
    type: string;
    userAddress: {
      id: number;
      addressType: string;
      addressLine1: string;
      addressLine2?: string;
      cityStr: string;
      stateStr: string;
      pincodeStr: string;
      countryStr: string;
      phoneNumberStr: string;
      name: string;
    };
  };
  payment: {
    id: number;
    gatewayTransactionId: string;
    amount: number;
    currency: string;
    status: string;
    paymentDate: string;
    paymentType: string;
  };
}

interface OrderFilters {
  status?: string;
  paymentStatus?: string;
  orderDateFrom?: string;
  orderDateTo?: string;
}

interface OrderFilters {
  status?: string;
  paymentStatus?: string;
  orderDateFrom?: string;
  orderDateTo?: string;
}

@Component({
  selector: 'sys-user-orders',
  templateUrl: './user-orders.component.html',
  styleUrls: ['./user-orders.component.scss'],
})
export class UserOrdersComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly COMPANY_INFO = COMPANY_INFO;

  // Data
  orderItems: OrderItemWithDetails[] = [];
  loading = false;
  error: string | null = null;

  // Pagination
  totalElements = 0;
  pageSize = 10;
  pageSizeOptions = [5, 10, 25, 50];
  currentPage = 0;

  // Filters
  filters = {
    search: '',
    status: '',
    paymentStatus: '',
    orderDateFrom: '',
    orderDateTo: '',
  };

  // Order status options
  orderStatuses = [
    { value: '', label: 'All Statuses' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'CONFIRMED', label: 'Confirmed' },
    { value: 'PROCESSING', label: 'Processing' },
    { value: 'SHIPPED', label: 'Shipped' },
    { value: 'DELIVERED', label: 'Delivered' },
    { value: 'CANCELLED', label: 'Cancelled' },
    { value: 'RETURNED', label: 'Returned' },
  ];

  // Payment status options
  paymentStatuses = [
    { value: '', label: 'All Payment Statuses' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'COMPLETED', label: 'Completed' },
    { value: 'FAILED', label: 'Failed' },
    { value: 'REFUNDED', label: 'Refunded' },
    { value: 'CANCELLED', label: 'Cancelled' },
  ];

  constructor(private http: HttpClient, private accountService: AccountService, private modalService: NgbModal) {}

  /**
   * Extract data from API response, handling both direct and wrapped response structures
   */
  private extractResponseData(response: any): { message: string; statusCode: number; output: any } | null {
    if (!response) {
      return null;
    }

    // Check if it's a wrapped response (like orders API)
    if (response.body) {
      return {
        message: response.body.message,
        statusCode: response.body.statusCode,
        output: response.body.output,
      };
    }

    // Check if it's a direct response (like address API)
    if (response.message !== undefined && response.statusCode !== undefined && response.output !== undefined) {
      return {
        message: response.message,
        statusCode: response.statusCode,
        output: response.output,
      };
    }

    return null;
  }

  ngOnInit(): void {
    this.loadOrders();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadOrders(page = 0, size = this.pageSize): void {
    this.loading = true;
    this.error = null;

    let params = new HttpParams().set('page', page.toString()).set('size', size.toString()).set('sort', 'orderDate,desc');

    // Add filter parameters
    if (this.filters.search) {
      params = params.set('search', this.filters.search);
    }
    if (this.filters.status) {
      params = params.set('status.equals', this.filters.status);
    }

    if (this.filters.paymentStatus) {
      params = params.set('paymentStatus.equals', this.filters.paymentStatus);
    }

    if (this.filters.orderDateFrom) {
      params = params.set('orderDate.greaterThanOrEqual', this.filters.orderDateFrom);
    }

    if (this.filters.orderDateTo) {
      params = params.set('orderDate.lessThanOrEqual', this.filters.orderDateTo);
    }

    this.http
      .get<ApiResponseDTO>(`/api/user/orders`, { params })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: response => {
          const data = this.extractResponseData(response);
          if (data && data.statusCode === 200) {
            this.orderItems = data.output || [];
            // For now, we'll assume the API returns all items in one page
            // In a real implementation, you'd need pagination metadata from the API
            this.totalElements = this.orderItems.length;
          } else {
            const errorMessage = data ? data.message : 'Failed to load orders';
            this.error = errorMessage;
          }
          this.loading = false;
        },
        error: err => {
          console.error('Error loading orders:', err);
          this.error = 'Failed to load orders. Please try again.';
          this.loading = false;
        },
      });
  }

  onPageChange(page: number, size: number): void {
    this.currentPage = page;
    this.pageSize = size;
    this.loadOrders(page, size);
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.loadOrders();
  }

  clearFilters(): void {
    this.filters = {
      search: '',
      status: '',
      paymentStatus: '',
      orderDateFrom: '',
      orderDateTo: '',
    };
    this.currentPage = 0;
    this.loadOrders();
  }

  anyFilterApplied(): boolean {
    return !!(this.filters.status || this.filters.paymentStatus || this.filters.orderDateFrom || this.filters.orderDateTo);
  }

  setStatusFilter(status: string): void {
    this.filters.status = status;
    this.currentPage = 0;
    this.loadOrders();
  }

  setPaymentStatusFilter(status: string): void {
    this.filters.paymentStatus = status;
    this.currentPage = 0;
    this.loadOrders();
  }

  getStatusBadgeClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      PENDING: 'badge-warning',
      CONFIRMED: 'badge-info',
      PROCESSING: 'badge-primary',
      SHIPPED: 'badge-info',
      DELIVERED: 'badge-success',
      CANCELLED: 'badge-danger',
      RETURNED: 'badge-secondary',
    };
    return `badge ${statusClasses[status] || 'badge-secondary'}`;
  }

  getPaymentStatusBadgeClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      PENDING: 'badge-warning',
      COMPLETED: 'badge-success',
      FAILED: 'badge-danger',
      REFUNDED: 'badge-info',
      CANCELLED: 'badge-secondary',
    };
    return `badge ${statusClasses[status] || 'badge-secondary'}`;
  }

  formatDate(date: any): string {
    if (!date) {
      return '';
    }
    // Handle Dayjs objects
    if (date && typeof date === 'object' && 'toDate' in date) {
      return date.toDate().toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
      });
    }
    // Handle regular Date objects or strings
    return new Date(date).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  formatCurrency(amount: number | null | undefined, currency: string | null | undefined = 'USD'): string {
    const safeAmount = amount || 0;
    const safeCurrency = currency || 'USD';
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: safeCurrency,
    }).format(safeAmount);
  }

  getTotalPages(): number {
    return Math.ceil(this.totalElements / this.pageSize);
  }

  getPageNumbers(): number[] {
    const totalPages = this.getTotalPages();
    return Array.from({ length: totalPages }, (_, i) => i);
  }

  viewOrderDetails(item: OrderItemWithDetails): void {
    const modalRef = this.modalService.open(OrderDetailsModalComponent, {
      size: 'lg',
      centered: true,
      backdrop: 'static',
    });
    modalRef.componentInstance.orderItem = item;
  }

  trackOrder(item: OrderItemWithDetails): void {
    // TODO: Navigate to order tracking page
    console.log('Track order:', item);
  }

  trackByOrderItemId(index: number, item: OrderItemWithDetails): any {
    return item.id;
  }
}
