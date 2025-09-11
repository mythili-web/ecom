import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApplicationConfigService } from 'app/core/config/application-config.service';

@Injectable({ providedIn: 'root' })
export class CountryService {
  constructor(private http: HttpClient, private applicationConfigService: ApplicationConfigService) {}

  getCountryIdByName(countryName: string): Observable<{ message: string; statusCode: number; output: number }> {
    return this.http.get<{ message: string; statusCode: number; output: number }>(
      this.applicationConfigService.getEndpointFor('api/country-id-by-name'),
      { params: { name: countryName } }
    );
  }
}
