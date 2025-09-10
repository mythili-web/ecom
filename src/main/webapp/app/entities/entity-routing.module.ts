import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

@NgModule({
  imports: [
    RouterModule.forChild([
      {
        path: 'user-profile',
        data: { pageTitle: 'ecomApp.userProfile.home.title' },
        loadChildren: () => import('./user-profile/user-profile.module').then(m => m.UserServiceUserProfileModule),
      },
      {
        path: 'role',
        data: { pageTitle: 'ecomApp.role.home.title' },
        loadChildren: () => import('./role/role.module').then(m => m.UserServiceRoleModule),
      },
      {
        path: 'user-role',
        data: { pageTitle: 'ecomApp.userRole.home.title' },
        loadChildren: () => import('./user-role/user-role.module').then(m => m.UserServiceUserRoleModule),
      },
      {
        path: 'user-address',
        data: { pageTitle: 'ecomApp.userAddress.home.title' },
        loadChildren: () => import('./user-address/user-address.module').then(m => m.UserServiceUserAddressModule),
      },
      {
        path: 'otp-verification',
        data: { pageTitle: 'ecomApp.otpVerification.home.title' },
        loadChildren: () => import('./otp-verification/otp-verification.module').then(m => m.OtpVerificationModule),
      },
      {
        path: 'authentication-log',
        data: { pageTitle: 'ecomApp.authenticationLog.home.title' },
        loadChildren: () => import('./authentication-log/authentication-log.module').then(m => m.AuthenticationLogModule),
      },
      {
        path: 'country',
        data: { pageTitle: 'ecomApp.country.home.title' },
        loadChildren: () => import('./country/country.module').then(m => m.CountryModule),
      },
      {
        path: 'state',
        data: { pageTitle: 'ecomApp.state.home.title' },
        loadChildren: () => import('./state/state.module').then(m => m.StateModule),
      },
      {
        path: 'city',
        data: { pageTitle: 'ecomApp.city.home.title' },
        loadChildren: () => import('./city/city.module').then(m => m.CityModule),
      },
      {
        path: 'pincode',
        data: { pageTitle: 'ecomApp.pincode.home.title' },
        loadChildren: () => import('./pincode/pincode.module').then(m => m.PincodeModule),
      },
      {
        path: 'category',
        data: { pageTitle: 'ecomApp.category.home.title' },
        loadChildren: () => import('./category/category.module').then(m => m.ProductServiceCategoryModule),
      },
      {
        path: 'product',
        data: { pageTitle: 'ecomApp.product.home.title' },
        loadChildren: () => import('./product/product.module').then(m => m.ProductServiceProductModule),
      },
      {
        path: 'product-media',
        data: { pageTitle: 'ecomApp.productMedia.home.title' },
        loadChildren: () => import('./product-media/product-media.module').then(m => m.ProductServiceProductMediaModule),
      },
      {
        path: 'product-media-variant',
        data: { pageTitle: 'ecomApp.productMediaVariant.home.title' },
        loadChildren: () =>
          import('./product-media-variant/product-media-variant.module').then(m => m.ProductServiceProductMediaVariantModule),
      },
      {
        path: 'product-variant',
        data: { pageTitle: 'ecomApp.productVariant.home.title' },
        loadChildren: () => import('./product-variant/product-variant.module').then(m => m.ProductServiceProductVariantModule),
      },
      {
        path: 'product-attribute',
        data: { pageTitle: 'ecomApp.productAttribute.home.title' },
        loadChildren: () => import('./product-attribute/product-attribute.module').then(m => m.ProductServiceProductAttributeModule),
      },
      {
        path: 'inventory',
        data: { pageTitle: 'ecomApp.inventory.home.title' },
        loadChildren: () => import('./inventory/inventory.module').then(m => m.ProductServiceInventoryModule),
      },
      {
        path: 'product-price',
        data: { pageTitle: 'ecomApp.productPrice.home.title' },
        loadChildren: () => import('./product-price/product-price.module').then(m => m.ProductPriceModule),
      },
      {
        path: 'product-availability',
        data: { pageTitle: 'ecomApp.productAvailability.home.title' },
        loadChildren: () => import('./product-availability/product-availability.module').then(m => m.ProductAvailabilityModule),
      },
      {
        path: 'regional-inventory',
        data: { pageTitle: 'ecomApp.regionalInventory.home.title' },
        loadChildren: () => import('./regional-inventory/regional-inventory.module').then(m => m.RegionalInventoryModule),
      },
      {
        path: 'stock-movement',
        data: { pageTitle: 'ecomApp.stockMovement.home.title' },
        loadChildren: () => import('./stock-movement/stock-movement.module').then(m => m.ProductServiceStockMovementModule),
      },
      {
        path: 'vendor',
        data: { pageTitle: 'ecomApp.vendor.home.title' },
        loadChildren: () => import('./vendor/vendor.module').then(m => m.VendorServiceVendorModule),
      },
      {
        path: 'vendor-address',
        data: { pageTitle: 'ecomApp.vendorAddress.home.title' },
        loadChildren: () => import('./vendor-address/vendor-address.module').then(m => m.VendorServiceVendorAddressModule),
      },
      {
        path: 'order',
        data: { pageTitle: 'ecomApp.order.home.title' },
        loadChildren: () => import('./order/order.module').then(m => m.OrderServiceOrderModule),
      },
      {
        path: 'order-item',
        data: { pageTitle: 'ecomApp.orderItem.home.title' },
        loadChildren: () => import('./order-item/order-item.module').then(m => m.OrderServiceOrderItemModule),
      },
      {
        path: 'order-address',
        data: { pageTitle: 'ecomApp.orderAddress.home.title' },
        loadChildren: () => import('./order-address/order-address.module').then(m => m.OrderServiceOrderAddressModule),
      },
      {
        path: 'return-order',
        data: { pageTitle: 'ecomApp.returnOrder.home.title' },
        loadChildren: () => import('./return-order/return-order.module').then(m => m.ReturnOrderModule),
      },
      {
        path: 'return-order-item',
        data: { pageTitle: 'ecomApp.returnOrderItem.home.title' },
        loadChildren: () => import('./return-order-item/return-order-item.module').then(m => m.ReturnOrderItemModule),
      },
      {
        path: 'review',
        data: { pageTitle: 'ecomApp.review.home.title' },
        loadChildren: () => import('./review/review.module').then(m => m.ReviewServiceReviewModule),
      },
      {
        path: 'review-response',
        data: { pageTitle: 'ecomApp.reviewResponse.home.title' },
        loadChildren: () => import('./review-response/review-response.module').then(m => m.ReviewServiceReviewResponseModule),
      },
      {
        path: 'cart',
        data: { pageTitle: 'ecomApp.cart.home.title' },
        loadChildren: () => import('./cart/cart.module').then(m => m.OrderServiceCartModule),
      },
      {
        path: 'cart-item',
        data: { pageTitle: 'ecomApp.cartItem.home.title' },
        loadChildren: () => import('./cart-item/cart-item.module').then(m => m.OrderServiceCartItemModule),
      },
      {
        path: 'wishlist',
        data: { pageTitle: 'ecomApp.wishlist.home.title' },
        loadChildren: () => import('./wishlist/wishlist.module').then(m => m.UserServiceWishlistModule),
      },
      {
        path: 'wishlist-item',
        data: { pageTitle: 'ecomApp.wishlistItem.home.title' },
        loadChildren: () => import('./wishlist-item/wishlist-item.module').then(m => m.UserServiceWishlistItemModule),
      },
      {
        path: 'payment-method-type',
        data: { pageTitle: 'ecomApp.paymentMethodType.home.title' },
        loadChildren: () => import('./payment-method-type/payment-method-type.module').then(m => m.PaymentServicePaymentMethodTypeModule),
      },
      {
        path: 'payment-category',
        data: { pageTitle: 'ecomApp.paymentCategory.home.title' },
        loadChildren: () => import('./payment-category/payment-category.module').then(m => m.PaymentServicePaymentCategoryModule),
      },
      {
        path: 'security-level',
        data: { pageTitle: 'ecomApp.securityLevel.home.title' },
        loadChildren: () => import('./security-level/security-level.module').then(m => m.PaymentServiceSecurityLevelModule),
      },
      {
        path: 'regional-payment-method',
        data: { pageTitle: 'ecomApp.regionalPaymentMethod.home.title' },
        loadChildren: () =>
          import('./regional-payment-method/regional-payment-method.module').then(m => m.PaymentServiceRegionalPaymentMethodModule),
      },
      {
        path: 'payment-gateway',
        data: { pageTitle: 'ecomApp.paymentGateway.home.title' },
        loadChildren: () => import('./payment-gateway/payment-gateway.module').then(m => m.PaymentServicePaymentGatewayModule),
      },
      {
        path: 'payment',
        data: { pageTitle: 'ecomApp.payment.home.title' },
        loadChildren: () => import('./payment/payment.module').then(m => m.PaymentServicePaymentModule),
      },
      {
        path: 'banner',
        data: { pageTitle: 'ecomApp.banner.home.title' },
        loadChildren: () => import('./banner/banner.module').then(m => m.BannerModule),
      },
      {
        path: 'coupon',
        data: { pageTitle: 'ecomApp.coupon.home.title' },
        loadChildren: () => import('./coupon/coupon.module').then(m => m.PaymentServiceCouponModule),
      },
      {
        path: 'coupon-usage',
        data: { pageTitle: 'ecomApp.couponUsage.home.title' },
        loadChildren: () => import('./coupon-usage/coupon-usage.module').then(m => m.PaymentServiceCouponUsageModule),
      },
      {
        path: 'notification-template',
        data: { pageTitle: 'ecomApp.notificationTemplate.home.title' },
        loadChildren: () =>
          import('./notification-template/notification-template.module').then(m => m.NotificationServiceNotificationTemplateModule),
      },
      {
        path: 'notification',
        data: { pageTitle: 'ecomApp.notification.home.title' },
        loadChildren: () => import('./notification/notification.module').then(m => m.NotificationServiceNotificationModule),
      },
      {
        path: 'contact-form',
        data: { pageTitle: 'ecomApp.contactForm.home.title' },
        loadChildren: () => import('./contact-form/contact-form.module').then(m => m.ContactFormModule),
      },
      {
        path: 'faq',
        data: { pageTitle: 'ecomApp.fAQ.home.title' },
        loadChildren: () => import('./faq/faq.module').then(m => m.FAQModule),
      },
      {
        path: 'search-query',
        data: { pageTitle: 'ecomApp.searchQuery.home.title' },
        loadChildren: () => import('./search-query/search-query.module').then(m => m.SearchQueryModule),
      },
      {
        path: 'order-history',
        data: { pageTitle: 'ecomApp.orderHistory.home.title' },
        loadChildren: () => import('./order-history/order-history.module').then(m => m.OrderServiceOrderHistoryModule),
      },
      {
        path: 'status-history',
        data: { pageTitle: 'ecomApp.statusHistory.home.title' },
        loadChildren: () => import('./status-history/status-history.module').then(m => m.StatusHistoryModule),
      },
      {
        path: 'order-adjustment',
        data: { pageTitle: 'ecomApp.orderAdjustment.home.title' },
        loadChildren: () => import('./order-adjustment/order-adjustment.module').then(m => m.OrderAdjustmentModule),
      },
      {
        path: 'order-adjustment-history',
        data: { pageTitle: 'ecomApp.orderAdjustmentHistory.home.title' },
        loadChildren: () => import('./order-adjustment-history/order-adjustment-history.module').then(m => m.OrderAdjustmentHistoryModule),
      },
      {
        path: 'shipping-method',
        data: { pageTitle: 'ecomApp.shippingMethod.home.title' },
        loadChildren: () => import('./shipping-method/shipping-method.module').then(m => m.ShippingServiceShippingMethodModule),
      },
      {
        path: 'shipping-rate',
        data: { pageTitle: 'ecomApp.shippingRate.home.title' },
        loadChildren: () => import('./shipping-rate/shipping-rate.module').then(m => m.ShippingServiceShippingRateModule),
      },
      {
        path: 'shipment',
        data: { pageTitle: 'ecomApp.shipment.home.title' },
        loadChildren: () => import('./shipment/shipment.module').then(m => m.OrderServiceShipmentModule),
      },
      {
        path: 'shipment-tracking',
        data: { pageTitle: 'ecomApp.shipmentTracking.home.title' },
        loadChildren: () => import('./shipment-tracking/shipment-tracking.module').then(m => m.OrderServiceShipmentTrackingModule),
      },
      {
        path: 'delivery-attempt',
        data: { pageTitle: 'ecomApp.deliveryAttempt.home.title' },
        loadChildren: () => import('./delivery-attempt/delivery-attempt.module').then(m => m.DeliveryAttemptModule),
      },
      {
        path: 'gift-card',
        data: { pageTitle: 'ecomApp.giftCard.home.title' },
        loadChildren: () => import('./gift-card/gift-card.module').then(m => m.PaymentServiceGiftCardModule),
      },
      {
        path: 'gift-card-transaction',
        data: { pageTitle: 'ecomApp.giftCardTransaction.home.title' },
        loadChildren: () =>
          import('./gift-card-transaction/gift-card-transaction.module').then(m => m.PaymentServiceGiftCardTransactionModule),
      },
      {
        path: 'gift-card-design',
        data: { pageTitle: 'ecomApp.giftCardDesign.home.title' },
        loadChildren: () => import('./gift-card-design/gift-card-design.module').then(m => m.CatalogServiceGiftCardDesignModule),
      },
      {
        path: 'app-configuration',
        data: { pageTitle: 'ecomApp.appConfiguration.home.title' },
        loadChildren: () => import('./app-configuration/app-configuration.module').then(m => m.AppConfigurationModule),
      },
      {
        path: 'support-ticket',
        data: { pageTitle: 'ecomApp.supportTicket.home.title' },
        loadChildren: () => import('./support-ticket/support-ticket.module').then(m => m.SupportServiceSupportTicketModule),
      },
      {
        path: 'support-agent',
        data: { pageTitle: 'ecomApp.supportAgent.home.title' },
        loadChildren: () => import('./support-agent/support-agent.module').then(m => m.SupportServiceSupportAgentModule),
      },
      {
        path: 'support-team',
        data: { pageTitle: 'ecomApp.supportTeam.home.title' },
        loadChildren: () => import('./support-team/support-team.module').then(m => m.SupportServiceSupportTeamModule),
      },
      {
        path: 'ticket-message',
        data: { pageTitle: 'ecomApp.ticketMessage.home.title' },
        loadChildren: () => import('./ticket-message/ticket-message.module').then(m => m.SupportServiceTicketMessageModule),
      },
      {
        path: 'knowledge-base',
        data: { pageTitle: 'ecomApp.knowledgeBase.home.title' },
        loadChildren: () => import('./knowledge-base/knowledge-base.module').then(m => m.KnowledgeServiceKnowledgeBaseModule),
      },
      {
        path: 'chat-session',
        data: { pageTitle: 'ecomApp.chatSession.home.title' },
        loadChildren: () => import('./chat-session/chat-session.module').then(m => m.ChatServiceChatSessionModule),
      },
      {
        path: 'chat-message',
        data: { pageTitle: 'ecomApp.chatMessage.home.title' },
        loadChildren: () => import('./chat-message/chat-message.module').then(m => m.ChatServiceChatMessageModule),
      },
      {
        path: 'ticket-escalation',
        data: { pageTitle: 'ecomApp.ticketEscalation.home.title' },
        loadChildren: () => import('./ticket-escalation/ticket-escalation.module').then(m => m.SupportServiceTicketEscalationModule),
      },
      {
        path: 'support-metrics',
        data: { pageTitle: 'ecomApp.supportMetrics.home.title' },
        loadChildren: () => import('./support-metrics/support-metrics.module').then(m => m.SupportServiceSupportMetricsModule),
      },
      {
        path: 'response-template',
        data: { pageTitle: 'ecomApp.responseTemplate.home.title' },
        loadChildren: () => import('./response-template/response-template.module').then(m => m.SupportServiceResponseTemplateModule),
      },
      /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
    ]),
  ],
})
export class EntityRoutingModule {}
