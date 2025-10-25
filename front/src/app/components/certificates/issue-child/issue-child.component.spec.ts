import { ComponentFixture, TestBed } from '@angular/core/testing';

import { IssueChildComponent } from './issue-child.component';

describe('IssueChildComponent', () => {
  let component: IssueChildComponent;
  let fixture: ComponentFixture<IssueChildComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IssueChildComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(IssueChildComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
