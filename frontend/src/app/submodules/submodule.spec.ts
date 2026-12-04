import { TestBed } from '@angular/core/testing';
import { Submodule } from './submodule';

describe('Submodule', () => {
  let service: Submodule;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Submodule);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
