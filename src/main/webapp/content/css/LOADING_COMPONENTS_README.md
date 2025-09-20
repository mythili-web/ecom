# E-Commerce Loading Components

This document describes the custom e-commerce themed loading components that replace the default JHipster loading animations.

## Main App Loading Screen

The main application loading screen (shown during app initialization) now features:

- Animated shopping cart with spinning wheels
- Bouncing dots animation
- E-commerce themed messaging
- Smooth fade transitions

## Available Loading Components

### 1. E-commerce Themed Spinners

Replace Bootstrap's default `spinner-border` with e-commerce themed versions:

```html
<!-- Standard e-commerce spinner -->
<div class="spinner-border ecom-spinner" role="status">
  <span class="visually-hidden">Loading...</span>
</div>

<!-- Small e-commerce spinner -->
<div class="spinner-border ecom-spinner ecom-spinner-sm" role="status">
  <span class="visually-hidden">Loading...</span>
</div>

<!-- Different color variants -->
<div class="spinner-border ecom-spinner ecom-spinner-primary" role="status"></div>
<div class="spinner-border ecom-spinner ecom-spinner-success" role="status"></div>
<div class="spinner-border ecom-spinner ecom-spinner-warning" role="status"></div>
```

### 2. Inline Loading Component

For inline loading states with text:

```html
<div class="ecom-inline-loading">
  <div class="spinner"></div>
  <span class="text">Loading your cart...</span>
</div>
```

### 3. Full Page Loading Container

For full-page loading states:

```html
<div class="ecom-loading-container">
  <div class="ecom-loading-cart">
    <div class="wheel left"></div>
    <div class="wheel right"></div>
  </div>
  <div class="ecom-loading-dots">
    <div></div>
    <div></div>
    <div></div>
  </div>
  <div class="ecom-loading-text">Loading your e-commerce experience...</div>
</div>
```

## Migration Guide

To update existing loading states throughout the application:

1. **Replace spinner-border classes:**

   ```html
   <!-- Old -->
   <div class="spinner-border text-primary" role="status"></div>

   <!-- New -->
   <div class="spinner-border ecom-spinner ecom-spinner-primary" role="status"></div>
   ```

2. **For loading text, use the inline component:**

   ```html
   <!-- Old -->
   <div *ngIf="isLoading" class="text-center py-5">
     <div class="spinner-border text-primary" role="status"></div>
     <span class="visually-hidden">Loading...</span>
   </div>

   <!-- New -->
   <div *ngIf="isLoading" class="text-center py-5">
     <div class="ecom-inline-loading">
       <div class="spinner"></div>
       <span class="text">Loading your cart...</span>
     </div>
   </div>
   ```

## CSS Classes Reference

- `.ecom-spinner` - Base e-commerce spinner styling
- `.ecom-spinner-sm` - Small version of the spinner
- `.ecom-spinner-primary` - Blue themed spinner
- `.ecom-spinner-success` - Green themed spinner
- `.ecom-spinner-warning` - Yellow themed spinner
- `.ecom-inline-loading` - Container for inline loading with spinner and text
- `.ecom-loading-container` - Full container for complex loading animations
- `.ecom-loading-cart` - Animated shopping cart component
- `.ecom-loading-dots` - Bouncing dots animation
- `.ecom-loading-text` - Styled loading text with fade animation

## Benefits

- **Consistent branding** across all loading states
- **E-commerce themed** animations (shopping cart, etc.)
- **Smooth animations** with proper timing
- **Accessible** with proper ARIA labels
- **Responsive** design that works on all screen sizes
- **Easy to implement** with simple CSS classes
