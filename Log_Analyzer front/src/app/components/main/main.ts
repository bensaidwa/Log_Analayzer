import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FileUploadComponent } from '../file-upload-component/file-upload-component';
import { FilterPanelComponent } from '../filter-panel-component/filter-panel-component';
import { LogTableComponent } from '../log-table-component/log-table-component';
import { LogsService } from '../../service/logs-service';
import { ParsedLog } from '../../models/logs';

@Component({
  selector: 'app-main',
  standalone: true,
  imports: [
    CommonModule,
    FileUploadComponent
  ],
  templateUrl: './main.html'
})
export class Main {
}
