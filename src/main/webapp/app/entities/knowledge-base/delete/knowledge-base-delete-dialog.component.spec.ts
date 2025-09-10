jest.mock('@ng-bootstrap/ng-bootstrap');

import { ComponentFixture, TestBed, inject, fakeAsync, tick } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { of } from 'rxjs';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { KnowledgeBaseService } from '../service/knowledge-base.service';

import { KnowledgeBaseDeleteDialogComponent } from './knowledge-base-delete-dialog.component';

describe('KnowledgeBase Management Delete Component', () => {
  let comp: KnowledgeBaseDeleteDialogComponent;
  let fixture: ComponentFixture<KnowledgeBaseDeleteDialogComponent>;
  let service: KnowledgeBaseService;
  let mockActiveModal: NgbActiveModal;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      declarations: [KnowledgeBaseDeleteDialogComponent],
      providers: [NgbActiveModal],
    })
      .overrideTemplate(KnowledgeBaseDeleteDialogComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(KnowledgeBaseDeleteDialogComponent);
    comp = fixture.componentInstance;
    service = TestBed.inject(KnowledgeBaseService);
    mockActiveModal = TestBed.inject(NgbActiveModal);
  });

  describe('confirmDelete', () => {
    it('Should call delete service on confirmDelete', inject(
      [],
      fakeAsync(() => {
        // GIVEN
        jest.spyOn(service, 'delete').mockReturnValue(of(new HttpResponse({ body: {} })));

        // WHEN
        comp.confirmDelete(123);
        tick();

        // THEN
        expect(service.delete).toHaveBeenCalledWith(123);
        expect(mockActiveModal.close).toHaveBeenCalledWith('deleted');
      })
    ));

    it('Should not call delete service on clear', () => {
      // GIVEN
      jest.spyOn(service, 'delete');

      // WHEN
      comp.cancel();

      // THEN
      expect(service.delete).not.toHaveBeenCalled();
      expect(mockActiveModal.close).not.toHaveBeenCalled();
      expect(mockActiveModal.dismiss).toHaveBeenCalled();
    });
  });
});
