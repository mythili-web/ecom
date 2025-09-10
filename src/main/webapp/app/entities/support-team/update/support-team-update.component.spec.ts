import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { SupportTeamFormService } from './support-team-form.service';
import { SupportTeamService } from '../service/support-team.service';
import { ISupportTeam } from '../support-team.model';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';

import { SupportTeamUpdateComponent } from './support-team-update.component';

describe('SupportTeam Management Update Component', () => {
  let comp: SupportTeamUpdateComponent;
  let fixture: ComponentFixture<SupportTeamUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let supportTeamFormService: SupportTeamFormService;
  let supportTeamService: SupportTeamService;
  let userService: UserService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([])],
      declarations: [SupportTeamUpdateComponent],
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
      .overrideTemplate(SupportTeamUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(SupportTeamUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    supportTeamFormService = TestBed.inject(SupportTeamFormService);
    supportTeamService = TestBed.inject(SupportTeamService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call User query and add missing value', () => {
      const supportTeam: ISupportTeam = { id: 456 };
      const createdBy: IUser = { id: 81527 };
      supportTeam.createdBy = createdBy;
      const modifiedBy: IUser = { id: 45805 };
      supportTeam.modifiedBy = modifiedBy;

      const userCollection: IUser[] = [{ id: 73464 }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [createdBy, modifiedBy];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ supportTeam });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining)
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const supportTeam: ISupportTeam = { id: 456 };
      const createdBy: IUser = { id: 95084 };
      supportTeam.createdBy = createdBy;
      const modifiedBy: IUser = { id: 51704 };
      supportTeam.modifiedBy = modifiedBy;

      activatedRoute.data = of({ supportTeam });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContain(createdBy);
      expect(comp.usersSharedCollection).toContain(modifiedBy);
      expect(comp.supportTeam).toEqual(supportTeam);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportTeam>>();
      const supportTeam = { id: 123 };
      jest.spyOn(supportTeamFormService, 'getSupportTeam').mockReturnValue(supportTeam);
      jest.spyOn(supportTeamService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportTeam });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportTeam }));
      saveSubject.complete();

      // THEN
      expect(supportTeamFormService.getSupportTeam).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(supportTeamService.update).toHaveBeenCalledWith(expect.objectContaining(supportTeam));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportTeam>>();
      const supportTeam = { id: 123 };
      jest.spyOn(supportTeamFormService, 'getSupportTeam').mockReturnValue({ id: null });
      jest.spyOn(supportTeamService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportTeam: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: supportTeam }));
      saveSubject.complete();

      // THEN
      expect(supportTeamFormService.getSupportTeam).toHaveBeenCalled();
      expect(supportTeamService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ISupportTeam>>();
      const supportTeam = { id: 123 };
      jest.spyOn(supportTeamService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ supportTeam });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(supportTeamService.update).toHaveBeenCalled();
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
  });
});
