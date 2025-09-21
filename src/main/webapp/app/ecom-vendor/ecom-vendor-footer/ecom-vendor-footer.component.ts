import { Component } from '@angular/core';

@Component({
  selector: 'app-ecom-vendor-footer',
  templateUrl: './ecom-vendor-footer.component.html',
  styleUrls: ['./ecom-vendor-footer.component.scss'],
})
export class EcomVendorFooterComponent {
  currentYear = new Date().getFullYear();
}
