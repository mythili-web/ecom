# E-Commerce Images Folder

This folder contains custom images and assets for the e-commerce application.

## Current Files

- `loading.gif` - Custom loading animation for the application (currently a placeholder with SVG fallback)

## Loading GIF Specifications

When creating your custom loading GIF:

### Design Guidelines

- **Theme**: E-commerce/shopping related
- **Elements**: Shopping carts, products, delivery, packages
- **Colors**: Match your brand colors (#007bff for primary, #28a745 for success)
- **Style**: Clean, modern, professional

### Technical Specifications

- **Dimensions**: 100x100px or 200x200px recommended
- **Format**: GIF with transparent background
- **Frame Rate**: 15-30 FPS
- **Duration**: 2-3 seconds (looping animation)
- **File Size**: Keep under 500KB for optimal performance

### Usage

The loading GIF can be used in:

- Main app loading screen (currently using CSS animations)
- Component loading states
- Modal loading overlays
- Button loading states

### Creation Tools

- **Online Tools**: Canva, EzGIF, GIFMaker
- **Design Software**: Adobe Photoshop, GIMP, Adobe Illustrator
- **Free Alternatives**: Kapwing, ImgFlip

### Implementation

Once created, replace the current `loading.gif` file. The CSS animations in `loading.css` provide a fallback that works without external files.
