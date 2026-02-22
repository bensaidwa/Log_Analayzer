import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LogTableComponent } from './log-table-component';

describe('LogTableComponent', () => {
  let component: LogTableComponent;
  let fixture: ComponentFixture<LogTableComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LogTableComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LogTableComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
