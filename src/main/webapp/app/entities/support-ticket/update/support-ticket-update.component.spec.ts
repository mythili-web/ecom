import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { SupportTicketFormService } from './support-ticket-form.service';
import { SupportTicketService } from '../service/support-ticket.service';
import { ISupportTicket } from '../support-ticket.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { ISupportAgent } from 'app/entities/support-agent/support-agent.model';
import { SupportAgentService } from 'app/entities/support-agent/service/support-agent.service';
import { ISupportTeam } from 'app/entities/support-team/support-team.model';
import { SupportTeamService } from 'app/entities/support-team/service/support-team.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IProduct } from 'app/entities/product/product.model';
import { ProductService } from 'app/entities/product/service/product.service';
import { IOrder } from 'app/entities/order/order.model';
import { OrderService } from 'app/entities/order/service/order.service';

import { SupportTicketUpdateComponent } from './support-ticket-update.component';

describe('SupportTicket Management Update Component', () => {
  let comp: SupportTicketUpdateComponent;
  let fixture: ComponentFixture<SupportTicketUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let supportTicketFormService: SupportTicketFormService;
  let supportTicketService: SupportTicketService;
  let userService: UserService;
  let supportAgentService: SupportAgentService;
  let supportTeamService: SupportTeamService;
  let userProfileService: UserProfileService;
  let productService: ProductService;
  let orderService: OrderService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [SupportTicketUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(SupportTicketUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(SupportTicketUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    supportTicketFormService = TestBed.inject(SupportTicketFormService);
    supportTicketService = TestBed.inject(SupportTicketService);
    userService = TestBed.inject(UserService);
    supportAgentService = TestBed.inject(SupportAgentService);
    supportTeamService = TestBed.inject(SupportTeamService);
    userProfileService = TestBed.inject(UserProfileService);
    productService = TestBed.inject(ProductService);
    orderService = TestBed.inject(OrderService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const createdBy: IUser = { id: 38851 };
      supportTicket.createdBy = createdBy;

      const userCollection: IUser[] = [{ id: 45100 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportAgent query and add missing value', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const assignedAgent: ISupportAgent = { id: 97707 };
      supportTicket.assignedAgent = assignedAgent;

      const supportAgentCollection: ISupportAgent[] = [{ id: 86830 }];
      jest.spyOn(supportAgentService, 'query').mockReturnValue(of(new HttpResponse({ body: supportAgentCollection })));
      const additionalSupportAgents = [assignedAgent];
      const expectedCollection: ISupportAgent[] = [...additionalSupportAgents, ...supportAgentCollection];
      jest.spyOn(supportAgentService, 'addSupportAgentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(supportAgentService.query).toHaveBeenCalled();
      expect(supportAgentService.addSupportAgentToCollectionIfMissing).toHaveBeenCalledWith(
        supportAgentCollection,
        ...additionalSupportAgents.map(expect.objectContaining)
      );
      expect(comp.supportAgentsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call SupportTeam query and add missing value', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const assignedTeam: ISupportTeam = { id: 60958 };
      supportTicket.assignedTeam = assignedTeam;

      const supportTeamCollection: ISupportTeam[] = [{ id: 32578 }];
      jest.spyOn(supportTeamService, 'query').mockReturnValue(of(new HttpResponse({ body: supportTeamCollection })));
      const additionalSupportTeams = [assignedTeam];
      const expectedCollection: ISupportTeam[] = [...additionalSupportTeams, ...supportTeamCollection];
      jest.spyOn(supportTeamService, 'addSupportTeamToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(supportTeamService.query).toHaveBeenCalled();
      expect(supportTeamService.addSupportTeamToCollectionIfMissing).toHaveBeenCalledWith(
        supportTeamCollection,
        ...additionalSupportTeams.map(expect.objectContaining)
      );
      expect(comp.supportTeamsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call UserProfile query and add missing value', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const customer: IUserProfile = { id: 54365 };
      supportTicket.customer = customer;

      const userProfileCollection: IUserProfile[] = [{ id: 30180 }];
      jest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [customer];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      jest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(expect.objectContaining)
      );
      expect(comp.userProfilesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Product query and add missing value', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const product: IProduct = { id: 44502 };
      supportTicket.product = product;

      const productCollection: IProduct[] = [{ id: 70349 }];
      jest.spyOn(productService, 'query').mockReturnValue(of(new HttpResponse({ body: productCollection })));
      const additionalProducts = [product];
      const expectedCollection: IProduct[] = [...additionalProducts, ...productCollection];
      jest.spyOn(productService, 'addProductToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(productService.query).toHaveBeenCalled();
      expect(productService.addProductToCollectionIfMissing).toHaveBeenCalledWith(
        productCollection,
        ...additionalProducts.map(expect.objectContaining)
      );
      expect(comp.productsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Order query and add missing value', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const order: IOrder = { id: 80013 };
      supportTicket.order = order;

      const orderCollection: IOrder[] = [{ id: 41312 }];
      jest.spyOn(orderService, 'query').mockReturnValue(of(new HttpResponse({ body: orderCollection })));
      const additionalOrders = [order];
      const expectedCollection: IOrder[] = [...additionalOrders, ...orderCollection];
      jest.spyOn(orderService, 'addOrderToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(orderService.query).toHaveBeenCalled();
      expect(orderService.addOrderToCollectionIfMissing).toHaveBeenCalledWith(
        orderCollection,
        ...additionalOrders.map(expect.objectContaining)
      );
      expect(comp.ordersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const supportTicket: ISupportTicket = { id: 456 };
      const createdBy: IUser = { id: 68238 };
      supportTicket.createdBy = createdBy;
      const assignedAgent: ISupportAgent = { id: 98584 };
      supportTicket.assignedAgent = assignedAgent;
      const assignedTeam: ISupportTeam = { id: 32943 };
      supportTicket.assignedTeam = assignedTeam;
      const customer: IUserProfile = { id: 72068 };
      supportTicket.customer = customer;
      const product: IProduct = { id: 63853 };
      supportTicket.product = product;
      const order: IOrder = { id: 5595 };
      supportTicket.order = order;

      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.supportAgentsSharedCollection).toContain(assignedAgent);
      expect(comp.supportTeamsSharedCollection).toContain(assignedTeam);
      expect(comp.userProfilesSharedCollection).toContain(customer);
      expect(comp.productsSharedCollection).toContain(product);
      expect(comp.ordersSharedCollection).toContain(order);
      expect(comp.supportTicket).toEqual(supportTicket);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportTicket>>();
      const supportTicket = { id: 123 };
      jest.spyOn(supportTicketFormService, 'getSupportTicket').mockReturnValue(supportTicket);
      jest.spyOn(supportTicketService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportTicket }));
      saveSubject.complete();

      // THEN
      expect(supportTicketFormService.getSupportTicket).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(supportTicketService.update).toHaveBeenCalledWith(expect.objectContaining(supportTicket));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportTicket>>();
      const supportTicket = { id: 123 };
      jest.spyOn(supportTicketFormService, 'getSupportTicket').mockReturnValue({ id: null });
      jest.spyOn(supportTicketService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportTicket: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportTicket }));
      saveSubject.complete();

      // THEN
      expect(supportTicketFormService.getSupportTicket).toHaveBeenCalled();
      expect(supportTicketService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportTicket>>();
      const supportTicket = { id: 123 };
      jest.spyOn(supportTicketService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportTicket });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(supportTicketService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('Should forward to userService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareSupportAgent', () => {
      it('Should forward to supportAgentService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(supportAgentService, 'compareSupportAgent');
        comp.compareSupportAgent(entity, entity2);
        expect(supportAgentService.compareSupportAgent).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareSupportTeam', () => {
      it('Should forward to supportTeamService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(supportTeamService, 'compareSupportTeam');
        comp.compareSupportTeam(entity, entity2);
        expect(supportTeamService.compareSupportTeam).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUserProfile', () => {
      it('Should forward to userProfileService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareProduct', () => {
      it('Should forward to productService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(productService, 'compareProduct');
        comp.compareProduct(entity, entity2);
        expect(productService.compareProduct).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareOrder', () => {
      it('Should forward to orderService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(orderService, 'compareOrder');
        comp.compareOrder(entity, entity2);
        expect(orderService.compareOrder).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
