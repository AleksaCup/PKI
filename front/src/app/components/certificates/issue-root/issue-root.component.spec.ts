import { ComponentFixture, TestBed } from '@angular/core/testing';

import { IssueRootComponent } from './issue-root.component';

describe('IssueRootComponent', () => {
  let component: IssueRootComponent;
  let fixture: ComponentFixture<IssueRootComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IssueRootComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(IssueRootComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
