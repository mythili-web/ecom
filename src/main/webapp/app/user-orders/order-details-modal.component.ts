import { Component, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { IOrder, IOrderItem } from 'app/entities/order/order.model';

@Component({
  selector: 'sys-order-details-modal',
  template: `
    <div class="modal-header card-header form-header">
      <h4 class="modal-title">Order Details</h4>
      <button type="button" class="btn-close" aria-label="Close" (click)="activeModal.dismiss()"></button>
    </div>
    <div class="modal-body" *ngIf="order">
      <div class="row mb-4">
        <div class="col-md-6">
          <h5 class="text-primary mb-3">Order Information</h5>
          <div class="row g-2">
            <div class="col-sm-6">
              <small class="text-muted d-block">Order Number</small>
              <strong>{{ order.orderNumber }}</strong>
            </div>
            <div class="col-sm-6">
              <small class="text-muted d-block">Order Date</small>
              <strong>{{ formatDate(order.orderDate) }}</strong>
            </div>
            <div class="col-sm-6">
              <small class="text-muted d-block">Status</small>
              <strong>{{ order.status }}</strong>
            </div>
            <div class="col-sm-6">
              <small class="text-muted d-block">Payment Status</small>
              <strong>{{ order.paymentStatus }}</strong>
            </div>
          </div>
        </div>
        <div class="col-md-6">
          <h5 class="text-primary mb-3">Order Summary</h5>
          <div class="row g-2">
            <div class="col-sm-6">
              <small class="text-muted d-block">Total Amount</small>
              <strong class="text-success">{{ formatCurrency(order.totalAmount, order.currency) }}</strong>
            </div>
            <div class="col-sm-6">
              <small class="text-muted d-block">Final Amount</small>
              <strong class="text-success">{{ formatCurrency(order.finalAmount, order.currency) }}</strong>
            </div>
            <div class="col-sm-6" *ngIf="order.discountAmount && order.discountAmount > 0">
              <small class="text-muted d-block">Discount</small>
              <strong class="text-danger">-{{ formatCurrency(order.discountAmount, order.currency) }}</strong>
            </div>
            <div class="col-sm-6" *ngIf="order.shippingAmount && order.shippingAmount > 0">
              <small class="text-muted d-block">Shipping</small>
              <strong>{{ formatCurrency(order.shippingAmount, order.currency) }}</strong>
            </div>
          </div>
        </div>
      </div>

      <div class="row mb-4" *ngIf="order.trackingNumber || order.estimatedDelivery">
        <div class="col-12">
          <h5 class="text-primary mb-3">Shipping Information</h5>
          <div class="row g-2">
            <div class="col-md-6" *ngIf="order.trackingNumber">
              <small class="text-muted d-block">Tracking Number</small>
              <strong>{{ order.trackingNumber }}</strong>
            </div>
            <div class="col-md-6" *ngIf="order.estimatedDelivery">
              <small class="text-muted d-block">Estimated Delivery</small>
              <strong>{{ formatDate(order.estimatedDelivery) }}</strong>
            </div>
            <div class="col-md-6" *ngIf="order.actualDelivery">
              <small class="text-muted d-block">Actual Delivery</small>
              <strong>{{ formatDate(order.actualDelivery) }}</strong>
            </div>
          </div>
        </div>
      </div>

      <div class="row">
        <div class="col-12">
          <h5 class="text-primary mb-3">Order Items</h5>
          <div class="table-responsive">
            <table class="table table-hover">
              <thead class="table-light">
                <tr>
                  <th>Product</th>
                  <th class="text-center">Quantity</th>
                  <th class="text-end">Unit Price</th>
                  <th class="text-end">Total</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let item of order.items">
                  <td>
                    <div class="d-flex align-items-center">
                      <img
                        *ngIf="item.productMainImage"
                        [src]="item.productMainImage"
                        [alt]="item.productName"
                        class="rounded me-3"
                        style="width: 50px; height: 50px; object-fit: cover;"
                      />
                      <div>
                        <strong>{{ item.productName }}</strong>
                        <br />
                        <small class="text-muted">{{ item.productSku }}</small>
                      </div>
                    </div>
                  </td>
                  <td class="text-center">{{ item.quantity }}</td>
                  <td class="text-end">{{ formatCurrency(item.unitPrice, order.currency) }}</td>
                  <td class="text-end">
                    <strong>{{ formatCurrency(item.totalPrice, order.currency) }}</strong>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div class="row" *ngIf="order.notes">
        <div class="col-12">
          <h5 class="text-primary mb-3">Notes</h5>
          <p class="mb-0">{{ order.notes }}</p>
        </div>
      </div>
    </div>
    <div class="modal-footer">
      <button type="button" class="btn btn-secondary" (click)="activeModal.dismiss()">Close</button>
      <button type="button" class="btn btn-primary" (click)="activeModal.close()" *ngIf="order.trackingNumber">Track Order</button>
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
  @Input() order!: IOrder;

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
