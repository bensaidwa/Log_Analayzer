import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ScrollingModule } from '@angular/cdk/scrolling';
import { ParsedLog } from '../../models/logs';

@Component({
  selector: 'app-log-table-component',
  standalone: true,
  imports: [CommonModule, ScrollingModule],
  templateUrl: './log-table-component.html',
  styleUrls: ['./log-table-component.css'],
})
export class LogTableComponent {

  @Input() logs: ParsedLog[] = [];
  @Input() visible: boolean = false;

  trackByLine(index: number, line: any): number {
    return index;
  }
}
