import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { SupportTicketFormService, SupportTicketFormGroup } from './support-ticket-form.service';
import { ISupportTicket } from '../support-ticket.model';
import { SupportTicketService } from '../service/support-ticket.service';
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
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';
import { TicketStatus } from 'app/entities/enumerations/ticket-status.model';
import { SupportCategory } from 'app/entities/enumerations/support-category.model';
import { TicketSource } from 'app/entities/enumerations/ticket-source.model';

@Component({
  selector: 'sys-support-ticket-update',
  templateUrl: './support-ticket-update.component.html',
})
export class SupportTicketUpdateComponent implements OnInit {
  isSaving = false;
  supportTicket: ISupportTicket | null = null;
  ticketPriorityValues = Object.keys(TicketPriority);
  ticketStatusValues = Object.keys(TicketStatus);
  supportCategoryValues = Object.keys(SupportCategory);
  ticketSourceValues = Object.keys(TicketSource);

  usersSharedCollection: IUser[] = [];
  supportAgentsSharedCollection: ISupportAgent[] = [];
  supportTeamsSharedCollection: ISupportTeam[] = [];
  userProfilesSharedCollection: IUserProfile[] = [];
  productsSharedCollection: IProduct[] = [];
  ordersSharedCollection: IOrder[] = [];

  editForm: SupportTicketFormGroup = this.supportTicketFormService.createSupportTicketFormGroup();

  constructor(
    protected supportTicketService: SupportTicketService,
    protected supportTicketFormService: SupportTicketFormService,
    protected userService: UserService,
    protected supportAgentService: SupportAgentService,
    protected supportTeamService: SupportTeamService,
    protected userProfileService: UserProfileService,
    protected productService: ProductService,
    protected orderService: OrderService,
    protected activatedRoute: ActivatedRoute
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareSupportAgent = (o1: ISupportAgent | null, o2: ISupportAgent | null): boolean =>
    this.supportAgentService.compareSupportAgent(o1, o2);

  compareSupportTeam = (o1: ISupportTeam | null, o2: ISupportTeam | null): boolean => this.supportTeamService.compareSupportTeam(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareProduct = (o1: IProduct | null, o2: IProduct | null): boolean => this.productService.compareProduct(o1, o2);

  compareOrder = (o1: IOrder | null, o2: IOrder | null): boolean => this.orderService.compareOrder(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ supportTicket }) => {
      this.supportTicket = supportTicket;
      if (supportTicket) {
        this.updateForm(supportTicket);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const supportTicket = this.supportTicketFormService.getSupportTicket(this.editForm);
    if (supportTicket.id !== null) {
      this.subscribeToSaveResponse(this.supportTicketService.update(supportTicket));
    } else {
      this.subscribeToSaveResponse(this.supportTicketService.create(supportTicket));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ISupportTicket>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(supportTicket: ISupportTicket): void {
    this.supportTicket = supportTicket;
    this.supportTicketFormService.resetForm(this.editForm, supportTicket);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, supportTicket.createdBy);
    this.supportAgentsSharedCollection = this.supportAgentService.addSupportAgentToCollectionIfMissing<ISupportAgent>(
      this.supportAgentsSharedCollection,
      supportTicket.assignedAgent
    );
    this.supportTeamsSharedCollection = this.supportTeamService.addSupportTeamToCollectionIfMissing<ISupportTeam>(
      this.supportTeamsSharedCollection,
      supportTicket.assignedTeam
    );
    this.userProfilesSharedCollection = this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
      this.userProfilesSharedCollection,
      supportTicket.customer
    );
    this.productsSharedCollection = this.productService.addProductToCollectionIfMissing<IProduct>(
      this.productsSharedCollection,
      supportTicket.product
    );
    this.ordersSharedCollection = this.orderService.addOrderToCollectionIfMissing<IOrder>(this.ordersSharedCollection, supportTicket.order);
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.supportTicket?.createdBy)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.supportAgentService
      .query()
      .pipe(map((res: HttpResponse<ISupportAgent[]>) => res.body ?? []))
      .pipe(
        map((supportAgents: ISupportAgent[]) =>
          this.supportAgentService.addSupportAgentToCollectionIfMissing<ISupportAgent>(supportAgents, this.supportTicket?.assignedAgent)
        )
      )
      .subscribe((supportAgents: ISupportAgent[]) => (this.supportAgentsSharedCollection = supportAgents));

    this.supportTeamService
      .query()
      .pipe(map((res: HttpResponse<ISupportTeam[]>) => res.body ?? []))
      .pipe(
        map((supportTeams: ISupportTeam[]) =>
          this.supportTeamService.addSupportTeamToCollectionIfMissing<ISupportTeam>(supportTeams, this.supportTicket?.assignedTeam)
        )
      )
      .subscribe((supportTeams: ISupportTeam[]) => (this.supportTeamsSharedCollection = supportTeams));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.supportTicket?.customer)
        )
      )
      .subscribe((userProfiles: IUserProfile[]) => (this.userProfilesSharedCollection = userProfiles));

    this.productService
      .query()
      .pipe(map((res: HttpResponse<IProduct[]>) => res.body ?? []))
      .pipe(
        map((products: IProduct[]) => this.productService.addProductToCollectionIfMissing<IProduct>(products, this.supportTicket?.product))
      )
      .subscribe((products: IProduct[]) => (this.productsSharedCollection = products));

    this.orderService
      .query()
      .pipe(map((res: HttpResponse<IOrder[]>) => res.body ?? []))
      .pipe(map((orders: IOrder[]) => this.orderService.addOrderToCollectionIfMissing<IOrder>(orders, this.supportTicket?.order)))
      .subscribe((orders: IOrder[]) => (this.ordersSharedCollection = orders));
  }
}
