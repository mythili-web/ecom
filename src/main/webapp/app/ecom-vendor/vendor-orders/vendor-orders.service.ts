import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { IOrderSummaryDTO } from 'app/shared/model/order-summary-dto.model';
import { OrderStatus } from 'app/entities/enumerations/order-status.model';
import { OrderItemStatus } from 'app/entities/enumerations/order-item-status.model';
import { ITEMS_PER_PAGE, TOTAL_COUNT_RESPONSE_HEADER } from 'app/config/pagination.constants';
import dayjs from 'dayjs/esm';

interface ApiResponseDTO {
  message: string;
  statusCode: number;
  output: any;
}

@Injectable({
  providedIn: 'root',
})
export class VendorOrdersService {
  public resourceUrl = '/api/vendor/orders';

  constructor(private http: HttpClient) {}

  query(
    status?: OrderItemStatus,
    fromDate?: string,
    toDate?: string,
    page?: number,
    size?: number,
    sort?: string[]
  ): Observable<HttpResponse<IOrderSummaryDTO[]>> {
    let params = new HttpParams();

    if (status) {
      params = params.set('itemsStatus.equals', status);
    }
    if (fromDate) {
      params = params.set('orderDate.greaterThanOrEqual', fromDate + 'T00:00:00Z');
    }
    if (toDate) {
      params = params.set('orderDate.lessThan', toDate + 'T23:59:59Z');
    }
    if (page !== undefined) {
      params = params.set('page', page.toString());
    }
    if (size !== undefined) {
      params = params.set('size', size.toString());
    }
    if (sort) {
      sort.forEach(s => {
        params = params.set('sort', s);
      });
    }

    return this.http
      .get<ApiResponseDTO>(this.resourceUrl, {
        params,
        observe: 'response',
      })
      .pipe(
        map((res: HttpResponse<ApiResponseDTO>) => {
          const apiResponse = res.body;
          if (apiResponse && apiResponse.output) {
            // Transform dates from strings to Dayjs
            const transformedOutput = apiResponse.output.map((order: any) => ({
              ...order,
              orderDate: order.orderDate ? dayjs(order.orderDate) : null,
              createdDate: order.createdDate ? dayjs(order.createdDate) : null,
              modifiedDate: order.modifiedDate ? dayjs(order.modifiedDate) : null,
              items: order.items?.map((item: any) => ({
                ...item,
                createdDate: item.createdDate ? dayjs(item.createdDate) : null,
                modifiedDate: item.modifiedDate ? dayjs(item.modifiedDate) : null,
              })),
              payments: order.payments?.map((payment: any) => ({
                ...payment,
                paymentDate: payment.paymentDate ? dayjs(payment.paymentDate) : null,
              })),
            }));

            // Create a new HttpResponse with the transformed data array and headers
            return new HttpResponse({
              body: transformedOutput,
              headers: res.headers.set(TOTAL_COUNT_RESPONSE_HEADER, res.headers.get(TOTAL_COUNT_RESPONSE_HEADER) || '0'),
              status: res.status,
              statusText: res.statusText,
              url: res.url || undefined,
            });
          }
          return new HttpResponse({
            body: [],
            headers: res.headers,
            status: res.status,
            statusText: res.statusText,
            url: res.url || undefined,
          });
        })
      );
  }

  changeOrderItemStatus(orderItemId: number, newStatus: OrderItemStatus): Observable<HttpResponse<ApiResponseDTO>> {
    const requestBody = {
      orderItemId: orderItemId,
      newStatus: newStatus,
    };

    return this.http.put<ApiResponseDTO>('/api/order-items/change-status', requestBody, { observe: 'response' });
  }
}
