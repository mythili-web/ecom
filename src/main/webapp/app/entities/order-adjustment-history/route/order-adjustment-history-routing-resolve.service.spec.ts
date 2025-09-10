import { TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ActivatedRouteSnapshot, ActivatedRoute, Router, convertToParamMap } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { IOrderAdjustmentHistory } from '../order-adjustment-history.model';
import { OrderAdjustmentHistoryService } from '../service/order-adjustment-history.service';

import { OrderAdjustmentHistoryRoutingResolveService } from './order-adjustment-history-routing-resolve.service';

describe('OrderAdjustmentHistory routing resolve service', () => {
  let mockRouter: Router;
  let mockActivatedRouteSnapshot: ActivatedRouteSnapshot;
  let routingResolveService: OrderAdjustmentHistoryRoutingResolveService;
  let service: OrderAdjustmentHistoryService;
  let resultOrderAdjustmentHistory: IOrderAdjustmentHistory | null | undefined;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: convertToParamMap({}),
            },
          },
        },
      ],
    });
    mockRouter = TestBed.inject(Router);
    jest.spyOn(mockRouter, 'navigate').mockImplementation(() => Promise.resolve(true));
    mockActivatedRouteSnapshot = TestBed.inject(ActivatedRoute).snapshot;
    routingResolveService = TestBed.inject(OrderAdjustmentHistoryRoutingResolveService);
    service = TestBed.inject(OrderAdjustmentHistoryService);
    resultOrderAdjustmentHistory = undefined;
  });

  describe('resolve', () => {
    it('should return IOrderAdjustmentHistory returned by find', () => {
      // GIVEN
      service.find = jest.fn(id => of(new HttpResponse({ body: { id } })));
      mockActivatedRouteSnapshot.params = { id: 123 };

      // WHEN
      routingResolveService.resolve(mockActivatedRouteSnapshot).subscribe(result => {
        resultOrderAdjustmentHistory = result;
      });

      // THEN
      expect(service.find).toBeCalledWith(123);
      expect(resultOrderAdjustmentHistory).toEqual({ id: 123 });
    });

    it('should return null if id is not provided', () => {
      // GIVEN
      service.find = jest.fn();
      mockActivatedRouteSnapshot.params = {};

      // WHEN
      routingResolveService.resolve(mockActivatedRouteSnapshot).subscribe(result => {
        resultOrderAdjustmentHistory = result;
      });

      // THEN
      expect(service.find).not.toBeCalled();
      expect(resultOrderAdjustmentHistory).toEqual(null);
    });

    it('should route to 404 page if data not found in server', () => {
      // GIVEN
      jest.spyOn(service, 'find').mockReturnValue(of(new HttpResponse<IOrderAdjustmentHistory>({ body: null })));
      mockActivatedRouteSnapshot.params = { id: 123 };

      // WHEN
      routingResolveService.resolve(mockActivatedRouteSnapshot).subscribe(result => {
        resultOrderAdjustmentHistory = result;
      });

      // THEN
      expect(service.find).toBeCalledWith(123);
      expect(resultOrderAdjustmentHistory).toEqual(undefined);
      expect(mockRouter.navigate).toHaveBeenCalledWith(['404']);
    });
  });
});
