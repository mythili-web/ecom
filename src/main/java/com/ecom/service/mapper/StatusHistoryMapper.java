package com.ecom.service.mapper;

import com.ecom.domain.Cart;
import com.ecom.domain.Category;
import com.ecom.domain.Inventory;
import com.ecom.domain.Order;
import com.ecom.domain.Payment;
import com.ecom.domain.Product;
import com.ecom.domain.ReturnOrder;
import com.ecom.domain.StatusHistory;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.Vendor;
import com.ecom.domain.Wishlist;
import com.ecom.service.dto.CartDTO;
import com.ecom.service.dto.CategoryDTO;
import com.ecom.service.dto.InventoryDTO;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.PaymentDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ReturnOrderDTO;
import com.ecom.service.dto.StatusHistoryDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import com.ecom.service.dto.VendorDTO;
import com.ecom.service.dto.WishlistDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link StatusHistory} and its DTO {@link StatusHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface StatusHistoryMapper extends EntityMapper<StatusHistoryDTO, StatusHistory> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "vendor", source = "vendor", qualifiedByName = "vendorId")
    @Mapping(target = "payment", source = "payment", qualifiedByName = "paymentId")
    @Mapping(target = "returnOrder", source = "returnOrder", qualifiedByName = "returnOrderId")
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryId")
    @Mapping(target = "inventory", source = "inventory", qualifiedByName = "inventoryId")
    @Mapping(target = "cart", source = "cart", qualifiedByName = "cartId")
    @Mapping(target = "wishlist", source = "wishlist", qualifiedByName = "wishlistId")
    @Mapping(target = "changedBy", source = "changedBy", qualifiedByName = "userId")
    StatusHistoryDTO toDto(StatusHistory s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("vendorId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    VendorDTO toDtoVendorId(Vendor vendor);

    @Named("paymentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentDTO toDtoPaymentId(Payment payment);

    @Named("returnOrderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ReturnOrderDTO toDtoReturnOrderId(ReturnOrder returnOrder);

    @Named("categoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CategoryDTO toDtoCategoryId(Category category);

    @Named("inventoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    InventoryDTO toDtoInventoryId(Inventory inventory);

    @Named("cartId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CartDTO toDtoCartId(Cart cart);

    @Named("wishlistId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    WishlistDTO toDtoWishlistId(Wishlist wishlist);
}
