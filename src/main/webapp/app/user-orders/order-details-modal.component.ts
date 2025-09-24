import { Component, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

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

@Component({
  selector: 'sys-order-details-modal',
  template: `
    <div class="modal-header card-header form-header">
      <h4 class="modal-title">Order Details - {{ orderItem.productName }}</h4>
      <button type="button" class="btn-close" aria-label="Close" (click)="activeModal.dismiss()"></button>
    </div>
    <div class="modal-body" *ngIf="orderItem">
      <!-- Product Information -->
      <div class="row mb-4">
        <div class="col-12">
          <h5 class="text-primary mb-3">Product Information</h5>
          <div class="row g-3">
            <div class="col-md-3">
              <img
                [src]="orderItem.productMainImage || '/content/images/placeholder-product.png'"
                [alt]="orderItem.productName"
                class="img-fluid rounded"
                style="max-width: 100%; height: 120px; object-fit: cover;"
                onerror="this.src='/content/images/placeholder-product.png'"
              />
            </div>
            <div class="col-md-9">
              <h6 class="mb-2">{{ orderItem.productName }}</h6>
              <div class="row g-2">
                <div class="col-sm-6">
                  <small class="text-muted d-block">SKU</small>
                  <strong>{{ orderItem.productSku }}</strong>
                </div>
                <div class="col-sm-6" *ngIf="orderItem.variantInfo">
                  <small class="text-muted d-block">Variant</small>
                  <strong>{{ orderItem.variantInfo }}</strong>
                </div>
                <div class="col-sm-6">
                  <small class="text-muted d-block">Quantity</small>
                  <strong>{{ orderItem.quantity }}</strong>
                </div>
                <div class="col-sm-6">
                  <small class="text-muted d-block">Unit Price</small>
                  <strong>{{ formatCurrency(orderItem.unitPrice, orderItem.orderCurrency) }}</strong>
                </div>
                <div class="col-sm-6">
                  <small class="text-muted d-block">Total Price</small>
                  <strong class="text-success">{{ formatCurrency(orderItem.totalPrice, orderItem.orderCurrency) }}</strong>
                </div>
                <div class="col-sm-6" *ngIf="orderItem.discountAmount > 0">
                  <small class="text-muted d-block">Discount</small>
                  <strong class="text-danger">-{{ formatCurrency(orderItem.discountAmount, orderItem.orderCurrency) }}</strong>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Order Information -->
      <div class="row mb-4">
        <div class="col-12">
          <h5 class="text-primary mb-3">Order Information</h5>
          <div class="row g-2">
            <div class="col-md-6">
              <small class="text-muted d-block">Order Number</small>
              <strong>{{ orderItem.orderNumber }}</strong>
            </div>
            <div class="col-md-6">
              <small class="text-muted d-block">Order Date</small>
              <strong>{{ formatDate(orderItem.orderDate) }}</strong>
            </div>
            <div class="col-md-6">
              <small class="text-muted d-block">Order Status</small>
              <span class="badge" [ngClass]="getStatusBadgeClass(orderItem.orderStatus)">{{ orderItem.orderStatus }}</span>
            </div>
            <div class="col-md-6">
              <small class="text-muted d-block">Payment Status</small>
              <span class="badge" [ngClass]="getPaymentStatusBadgeClass(orderItem.orderPaymentStatus)">{{
                orderItem.orderPaymentStatus
              }}</span>
            </div>
            <div class="col-md-6">
              <small class="text-muted d-block">Order Total</small>
              <strong class="text-success">{{ formatCurrency(orderItem.orderTotalAmount, orderItem.orderCurrency) }}</strong>
            </div>
            <div class="col-md-6">
              <small class="text-muted d-block">Order Final Amount</small>
              <strong class="text-success">{{ formatCurrency(orderItem.orderFinalAmount, orderItem.orderCurrency) }}</strong>
            </div>
            <div class="col-md-6" *ngIf="orderItem.trackingNumber">
              <small class="text-muted d-block">Tracking Number</small>
              <strong>{{ orderItem.trackingNumber }}</strong>
            </div>
            <div class="col-md-6" *ngIf="orderItem.estimatedDelivery">
              <small class="text-muted d-block">Estimated Delivery</small>
              <strong>{{ formatDate(orderItem.estimatedDelivery) }}</strong>
            </div>
            <div class="col-md-6" *ngIf="orderItem.actualDelivery">
              <small class="text-muted d-block">Actual Delivery</small>
              <strong>{{ formatDate(orderItem.actualDelivery) }}</strong>
            </div>
            <div class="col-md-6" *ngIf="orderItem.couponCode">
              <small class="text-muted d-block">Coupon Code</small>
              <strong>{{ orderItem.couponCode }}</strong>
            </div>
          </div>
        </div>
      </div>

      <!-- Shipping Address -->
      <div class="row mb-4" *ngIf="orderItem.address">
        <div class="col-12">
          <h5 class="text-primary mb-3">Shipping Address</h5>
          <div class="border rounded p-3 bg-light">
            <div class="fw-semibold mb-2">{{ orderItem.address.userAddress.name }}</div>
            <div>{{ orderItem.address.userAddress.addressLine1 }}</div>
            <div *ngIf="orderItem.address.userAddress.addressLine2">{{ orderItem.address.userAddress.addressLine2 }}</div>
            <div>
              {{ orderItem.address.userAddress.cityStr }}, {{ orderItem.address.userAddress.stateStr }}
              {{ orderItem.address.userAddress.pincodeStr }}
            </div>
            <div>{{ orderItem.address.userAddress.countryStr }}</div>
            <div class="mt-2">
              <i class="fas fa-phone me-1"></i>
              {{ orderItem.address.userAddress.phoneNumberStr }}
            </div>
          </div>
        </div>
      </div>

      <!-- Payment Information -->
      <div class="row mb-4" *ngIf="orderItem.payment">
        <div class="col-12">
          <h5 class="text-primary mb-3">Payment Information</h5>
          <div class="border rounded p-3 bg-light">
            <div class="row g-2">
              <div class="col-md-6">
                <small class="text-muted d-block">Payment Type</small>
                <strong>{{ orderItem.payment.paymentType }}</strong>
              </div>
              <div class="col-md-6">
                <small class="text-muted d-block">Amount</small>
                <strong>{{ formatCurrency(orderItem.payment.amount, orderItem.payment.currency) }}</strong>
              </div>
              <div class="col-md-6">
                <small class="text-muted d-block">Transaction ID</small>
                <strong>{{ orderItem.payment.gatewayTransactionId }}</strong>
              </div>
              <div class="col-md-6">
                <small class="text-muted d-block">Payment Date</small>
                <strong>{{ formatDate(orderItem.payment.paymentDate) }}</strong>
              </div>
              <div class="col-md-6">
                <small class="text-muted d-block">Payment Status</small>
                <span class="badge" [ngClass]="getPaymentStatusBadgeClass(orderItem.payment.status)">{{ orderItem.payment.status }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Gift Information -->
      <div class="row mb-4" *ngIf="orderItem.isGift && orderItem.giftMessage">
        <div class="col-12">
          <h5 class="text-primary mb-3">Gift Information</h5>
          <div class="border rounded p-3 bg-light">
            <div class="mb-2">
              <small class="text-muted d-block">Gift Message</small>
              <em>{{ orderItem.giftMessage }}</em>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="modal-footer">
      <button type="button" class="btn btn-secondary" (click)="activeModal.dismiss()">Close</button>
      <button type="button" class="btn btn-primary" (click)="activeModal.close()" *ngIf="orderItem.trackingNumber">Track Order</button>
    </div>
  `,
  styles: [
    `
      /* Use the global .form-header/.card-header styles for consistent header height and color.
         Avoid local background overrides here so the canonical header styles (defined in global.scss)
         are applied uniformly across the application. */

      .badge {
        font-size: 0.75rem;
        padding: 0.375rem 0.75rem;
        border-radius: 0.375rem;
        font-weight: 500;
      }

      .table th {
        border-top: none;
        font-weight: 600;
        color: #495057;
      }

      .table-responsive {
        border-radius: 0.375rem;
        overflow: hidden;
        box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
      }
    `,
  ],
})
export class OrderDetailsModalComponent {
  @Input() orderItem!: OrderItemWithDetails;

  constructor(public activeModal: NgbActiveModal) {}

  formatDate(date: any): string {
    if (!date) {
      return 'N/A';
    }
    try {
      return new Date(date).toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
      });
    } catch {
      return 'N/A';
    }
  }

  formatCurrency(amount: number | null | undefined, currency: string | null | undefined): string {
    if (amount == null) {
      return 'N/A';
    }
    const curr = currency || 'GBP';
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: curr,
    }).format(amount);
  }

  getStatusBadgeClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      CONFIRMED: 'badge-success',
      PENDING: 'badge-warning',
      PROCESSING: 'badge-info',
      SHIPPED: 'badge-primary',
      DELIVERED: 'badge-success',
      CANCELLED: 'badge-danger',
      RETURNED: 'badge-secondary',
    };
    return statusClasses[status] || 'badge-secondary';
  }

  getPaymentStatusBadgeClass(status: string): string {
    const statusClasses: { [key: string]: string } = {
      PENDING: 'badge-warning',
      COMPLETED: 'badge-success',
      FAILED: 'badge-danger',
      REFUNDED: 'badge-info',
      CANCELLED: 'badge-secondary',
    };
    return statusClasses[status] || 'badge-secondary';
  }
}
