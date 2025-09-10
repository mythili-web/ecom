# PowerShell script to fix import paths
$rootPath = "d:\koppulehansh\ecom\src\main\webapp\app\entities"

# Define replacement patterns
$patterns = @{
    "app/entities/userService/user-profile/" = "app/entities/user-profile/"
    "app/entities/productService/product-variant/" = "app/entities/product-variant/"
    "app/entities/productService/product/" = "app/entities/product/"
    "app/entities/orderService/order/" = "app/entities/order/"
    "app/entities/orderService/cart/" = "app/entities/cart/"
    "app/entities/orderService/order-item/" = "app/entities/order-item/"
    "app/entities/orderService/shipment/" = "app/entities/shipment/"
    "app/entities/paymentService/coupon/" = "app/entities/coupon/"
    "app/entities/paymentService/gift-card/" = "app/entities/gift-card/"
    "app/entities/paymentService/payment/" = "app/entities/payment/"
    "app/entities/paymentService/payment-gateway/" = "app/entities/payment-gateway/"
    "app/entities/paymentService/payment-method-type/" = "app/entities/payment-method-type/"
    "app/entities/paymentService/payment-category/" = "app/entities/payment-category/"
    "app/entities/paymentService/security-level/" = "app/entities/security-level/"
    "app/entities/supportService/support-agent/" = "app/entities/support-agent/"
    "app/entities/supportService/support-team/" = "app/entities/support-team/"
    "app/entities/supportService/support-ticket/" = "app/entities/support-ticket/"
    "app/entities/vendorService/vendor/" = "app/entities/vendor/"
    "app/entities/productService/category/" = "app/entities/category/"
    "app/entities/productService/inventory/" = "app/entities/inventory/"
    "app/entities/productService/product-media/" = "app/entities/product-media/"
    "app/entities/shippingService/shipping-method/" = "app/entities/shipping-method/"
    "app/entities/chatService/chat-session/" = "app/entities/chat-session/"
    "app/entities/reviewService/review/" = "app/entities/review/"
    "app/entities/userService/wishlist/" = "app/entities/wishlist/"
    "app/entities/userService/role/" = "app/entities/role/"
}

# Get all TypeScript files
$files = Get-ChildItem -Path $rootPath -Filter "*.ts" -Recurse

foreach ($file in $files) {
    $content = Get-Content -Path $file.FullName -Raw
    $modified = $false
    
    foreach ($pattern in $patterns.GetEnumerator()) {
        if ($content -match [regex]::Escape($pattern.Key)) {
            $content = $content -replace [regex]::Escape($pattern.Key), $pattern.Value
            $modified = $true
        }
    }
    
    if ($modified) {
        Set-Content -Path $file.FullName -Value $content -NoNewline
        Write-Host "Fixed imports in: $($file.FullName)"
    }
}

Write-Host "Import path fixes completed!"
