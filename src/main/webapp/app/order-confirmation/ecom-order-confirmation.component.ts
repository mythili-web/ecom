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
  status: string = '';
  paymentStatus: string = '';
  totalAmount: number = 0;
  discountAmount: number = 0;
  taxAmount: number = 0;
  shippingAmount: number = 0;
  finalAmount: number = 0;
  currency: string = 'INR';
  items: any[] = [];

  constructor(private router: Router) {}

  ngOnInit(): void {
    // TODO: Get order details from route params or service
    this.orderNumber = this.generateOrderNumber();
    this.orderDate = new Date().toLocaleDateString();

    // TODO: Replace with actual API call - for now using sample data
    const apiResponse = this.getSampleApiResponse();
    this.estimatedDelivery = apiResponse.estimatedDelivery || null;

    // Sample data based on provided JSON
    this.status = 'CONFIRMED';
    this.paymentStatus = 'PENDING';
    this.totalAmount = 249.0;
    this.discountAmount = 0;
    this.taxAmount = 0;
    this.shippingAmount = 0;
    this.finalAmount = 249.0;
    this.currency = 'INR';
    this.items = [
      {
        id: 2851,
        quantity: 1,
        unitPrice: 249.0,
        totalPrice: 249.0,
        discountAmount: 0,
        taxAmount: 0,
        productName: 'Alienware x16 R2',
        productSku: 'ALX16-R2-I9-32',
        productMainImage: 'https://images.unsplash.com/photo-1484704849700-f032a568e944?w=800&h=600&fit=crop',
        productThumbnail: null,
        variantInfo: null,
        status: 'CONFIRMED',
        createdDate: '2025-09-18T13:22:59.110103700Z',
        modifiedDate: '2025-09-18T13:22:59.182263700Z',
        product: {
          id: 27,
          name: 'Alienware x16 R2',
          description:
            'Alienware x16 R2 is a high-performance gaming laptop with a sleek design. 16-inch QHD+ display with 240Hz refresh rate. Intel Core i9 processor and NVIDIA GeForce RTX 4080 graphics. 32GB DDR5 memory and 1TB SSD. Advanced cooling technology with Alienware Cryo-Tech. Customizable RGB lighting. Up to 6 hours of battery life. Thunderbolt 4 and USB-C ports. Windows 11 Home pre-installed.',
          shortDescription: 'High-performance gaming laptop with Intel i9 and RTX 4080',
          sku: 'ALX16-R2-I9-32',
          barcode: '1234567890174',
          price: null,
          discountPrice: null,
          weight: 2999.0,
          dimensions: '360 x 260 x 20 mm',
          isActive: null,
          isFeatured: false,
          isDigital: false,
          isVirtual: false,
          allowBackorder: false,
          trackQuantity: true,
          minimumQuantity: 1,
          maximumQuantity: 2,
          stockStatus: 'IN_STOCK',
          visibility: 'PUBLIC',
          metaTitle: 'Alienware x16 R2 - High-Performance Gaming Laptop',
          metaDescription: 'Unleash the ultimate gaming experience with Alienware x16 R2 featuring Intel i9, RTX 4080, and 240Hz display.',
          metaKeywords: 'Alienware x16 R2, gaming laptop, Intel i9, RTX 4080, QHD+ display',
          tags: 'gaming,laptop,alienware,high-performance,intel',
          averageRating: 4.7,
          totalReviews: 450,
          totalSales: 1200,
          createdDate: '2025-09-18T13:45:47.769928Z',
          modifiedDate: '2025-09-18T13:45:47.769928Z',
          category: {
            id: 1,
            name: 'Electronics',
            description: 'Electronic devices and gadgets',
            slug: 'electronics',
            image: null,
            icon: null,
            isActive: true,
            sortOrder: null,
            metaTitle: null,
            metaDescription: null,
            metaKeywords: null,
            level: null,
            path: null,
            categoryType: 'PRODUCT_CATEGORY',
            status: null,
            createdDate: '2025-09-18T13:44:04.375344Z',
            modifiedDate: null,
            createdBy: {
              id: 1,
              login: 'admin',
            },
            modifiedBy: null,
            parent: null,
          },
        },
        variant: null,
        order: null,
      },
    ];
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

  private getSampleApiResponse(): any {
    // Sample API response with null estimatedDelivery
    return {
      estimatedDelivery: null,
      // other properties...
    };
  }

  goToMyOrders(): void {
    this.router.navigate([this.ROUTES.USER_ORDERS]);
  }

  continueShopping(): void {
    this.router.navigate([this.ROUTES.HOME]);
  }

  trackByItemId(index: number, item: any): any {
    return item.id;
  }
}
