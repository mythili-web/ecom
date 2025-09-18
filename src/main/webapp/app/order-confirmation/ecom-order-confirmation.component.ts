import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ECOMMERCE_ROUTES, UI_CONFIG, ORDER_CONFIRMATION_CONFIG } from 'app/config/ecom.constants';
import { faCheckCircle, faArrowRight } from '@fortawesome/free-solid-svg-icons';

@Component({
  selector: 'sys-ecom-order-confirmation',
  templateUrl: './ecom-order-confirmation.component.html',
  styleUrls: ['./ecom-order-confirmation.component.scss'],
})
export class EcomOrderConfirmationComponent implements OnInit {
  // Constants
  readonly ROUTES = ECOMMERCE_ROUTES;
  readonly UI_CONFIG = UI_CONFIG;
  readonly ORDER_CONFIG = ORDER_CONFIRMATION_CONFIG;

  // FontAwesome icons
  readonly faCheckCircle = faCheckCircle;
  readonly faArrowRight = faArrowRight;

  orderNumber: string = '';
  orderDate: string = '';
  estimatedDelivery: string = '';

  constructor(private router: Router) {}

  ngOnInit(): void {
    // TODO: Get order details from route params or service
    this.orderNumber = this.generateOrderNumber();
    this.orderDate = new Date().toLocaleDateString();
    this.estimatedDelivery = this.calculateEstimatedDelivery();
  }

  private generateOrderNumber(): string {
    // TODO: Get actual order number from API response or route params
    return this.ORDER_CONFIG.ORDER_PREFIX + Math.random().toString(36).substr(2, 9).toUpperCase();
  }

  private calculateEstimatedDelivery(): string {
    const deliveryDate = new Date();
    deliveryDate.setDate(deliveryDate.getDate() + this.ORDER_CONFIG.DELIVERY_DAYS);
    return deliveryDate.toLocaleDateString();
  }

  goToMyOrders(): void {
    this.router.navigate([this.ROUTES.USER_ORDERS]);
  }

  continueShopping(): void {
    this.router.navigate([this.ROUTES.HOME]);
  }
}
