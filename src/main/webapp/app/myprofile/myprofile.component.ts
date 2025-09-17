import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { PDP_CONSTANTS } from 'app/pdp/pdp.constants';

@Component({
  selector: 'sys-myprofile',
  templateUrl: './myprofile.component.html',
  styleUrls: ['./myprofile.component.scss'],
})
export class MyprofileComponent implements OnInit {
  averageRating = 0;
  totalReviews = 0;

  // user profile fields
  firstName?: string;
  lastName?: string;
  emailId?: string;
  imageUrl?: string;
  loadingUser = true;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    // Load static rating for now; in future this will come from users microservice
    this.http.get<any>('/content/ratings/averageRating.json').subscribe(
      res => {
        if (res) {
          this.averageRating = res.averageRating ?? 0;
          this.totalReviews = res.totalReviews ?? 0;
        }
      },
      err => {
        console.error('Failed to load rating file', err);
      }
    );

    // Load current user profile details from backend
    this.loadingUser = true;
    this.http.get<any>('/api/details').subscribe(
      res => {
        // ApiResponseDTO wrapper: { message, statusCode, output }
        const payload = res?.output ?? res;
        if (payload) {
          this.firstName = payload.firstName;
          this.lastName = payload.lastName;
          this.emailId = payload.emailId;
          this.imageUrl = payload.imageUrl;
        }
        this.loadingUser = false;
      },
      err => {
        console.error('Failed to load user details', err);
        this.loadingUser = false;
      }
    );
  }

  getStarsArray(rating: number): number[] {
    return Array(PDP_CONSTANTS.STAR_COUNT)
      .fill(0)
      .map((_, i) => (i < Math.round(rating) ? 1 : 0));
  }
}
