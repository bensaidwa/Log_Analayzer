import { Component, EventEmitter, Input, Output, OnChanges } from '@angular/core';
import { ParsedLog } from '../../models/logs';

@Component({
  selector: 'app-filter-panel-component',
  templateUrl: './filter-panel-component.html',
  styleUrls: ['./filter-panel-component.css']
})
export class FilterPanelComponent implements OnChanges {
  @Input() logs: ParsedLog[] = [];
    @Output() filteredLogs = new EventEmitter<ParsedLog[]>();

  searchText: string = '';
  searchCID: string = '';
  selectedLevel: string = '';

  // Stats par niveau
  stats: { [level: string]: number } = {};

  ngOnChanges() {
    if (!this.logs || this.logs.length === 0) {
      this.stats = {};
      return;
    }
    this.computeStats();
    this.emitFiltered();
  }

  computeStats() {
    const levels = ['INFO', 'WARN', 'ERROR', 'DEBUG', 'TRACE'];
    this.stats = {};
    levels.forEach(l => this.stats[l] = 0);

    if (!this.logs) return;

    this.logs.forEach(log => {
      log.lines.forEach(line => {
        const lvl = line.level?.toUpperCase();
        if (lvl && this.stats[lvl] !== undefined) {
          this.stats[lvl]++;
        }
      });
    });
  }

  onLevelChange(event: Event) {
    const select = event.target as HTMLSelectElement;
    this.selectedLevel = select?.value || '';
    this.emitFiltered();
  }

  onSearch(text: string) {
    this.searchText = text.trim().toLowerCase();
    this.emitFiltered();
  }

  onSearchCID(text: string) {
    this.searchCID = text.trim().toLowerCase();
    this.emitFiltered();
  }

  onReset() {
    this.selectedLevel = '';
    this.searchText = '';
    this.searchCID = '';
    this.emitFiltered();
  }

  emitFiltered() {
    if (!this.logs) return;

    let filtered: ParsedLog[] = this.logs.map(log => {
      let newLines = log.lines;

      // Filtre par niveau
      if (this.selectedLevel) {
        newLines = newLines.filter(line => line.level?.toUpperCase() === this.selectedLevel);
      }

      // Filtre par CID (exact match ou début)
      if (this.searchCID) {
        newLines = newLines.filter(line => {
          const cid = (line.correlationId || '').toLowerCase();
          return cid === this.searchCID || cid.startsWith(this.searchCID);
        });
      }

      // Filtre par message (partial match)
      if (this.searchText) {
        newLines = newLines.filter(line => {
          const message = line.message?.toLowerCase() || '';
          const raw = line.raw?.toLowerCase() || '';
          return message.includes(this.searchText) || raw.includes(this.searchText);
        });
      }

      return { ...log, lines: newLines };
    }).filter(log => log.lines.length > 0);

    this.filteredLogs.emit(filtered);
  }
}
