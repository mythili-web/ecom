import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ECOM_VENDOR_SIGNIN_ROUTES } from '../ecom-vendor.constants';

@Component({
  selector: 'app-vendor-management',
  templateUrl: './vendor-management.component.html',
  styleUrls: ['./vendor-management.component.scss'],
})
export class VendorManagementComponent implements OnInit {
  ECOM_VENDOR_SIGNIN_ROUTES = ECOM_VENDOR_SIGNIN_ROUTES;

  constructor(private router: Router) {}

  ngOnInit(): void {
    // Check if vendor is authenticated, else redirect to sign in
    // For now, assume authenticated
  }

  logout(): void {
    // TODO: Implement logout
    this.router.navigate([ECOM_VENDOR_SIGNIN_ROUTES.SIGN_IN]);
  }
}
