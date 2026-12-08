import { TestBed } from '@angular/core/testing';
import { SubmoduleService } from '../service/submoduleService';

describe('Submodule', () => {
  let service: SubmoduleService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SubmoduleService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
