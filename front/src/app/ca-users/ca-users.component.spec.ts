import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CaUsersComponent } from './ca-users.component';

describe('CaUsersComponent', () => {
  let component: CaUsersComponent;
  let fixture: ComponentFixture<CaUsersComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CaUsersComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CaUsersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
