import { Component, ElementRef, ViewChild, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';
import { UploadService } from '../upload/upload';
import { ParsedLog } from '../../models/logs';
import { LogTableComponent } from '../log-table-component/log-table-component';
import { FilterPanelComponent } from '../filter-panel-component/filter-panel-component';

@Component({
  selector: 'app-file-upload-component',
  standalone: true,
  imports: [
    CommonModule,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    LogTableComponent,
    FilterPanelComponent
  ],
  templateUrl: './file-upload-component.html',
  styleUrls: ['./file-upload-component.css'],
})

export class FileUploadComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  // fichiers sélectionnés


  selectedFiles: File[] = [];
  readonly MAX_FILES = 10;
  readonly MAX_FILE_SIZE_MB = 50;

  // stats par niveau
  stats = { INFO: 0, WARN: 0, ERROR: 0, DEBUG: 0, TRACE: 0 };
  uploadedLogs: ParsedLog[] = [];
  uploadedLogsFiltered: ParsedLog[] = [];
  isLogTableVisible = false;
  showNoLogsMessage = false;

  // service
  uploadService: UploadService = inject(UploadService);

  ngOnInit(): void {
    this.loadLogsFromAPI();
  }

  // Charger logs existants depuis le backend
  loadLogsFromAPI(): void {
    this.uploadService.getLogs().subscribe({
      next: (logs: ParsedLog[]) => {
        this.uploadedLogs = logs;
        this.uploadedLogsFiltered = logs;
        this.computeStats();
      },
      error: (err) => {
        console.error('Erreur lors du chargement des logs API', err);
      }
    });
  }

  // Ouvre le dialogue de fichiers
  openFileDialog(): void {
    this.fileInput.nativeElement.click();
  }

  // Sélection de fichiers
  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;
    this.addFiles(Array.from(input.files));
    input.value = '';
  }

  // Supprimer un fichier sélectionné
  removeFile(file: File): void {
    this.selectedFiles = this.selectedFiles.filter(f => f !== file);
  }

  // Upload des fichiers
  submitFiles(): void {
  if (this.selectedFiles.length === 0) {
    alert('Veuillez sélectionner des fichiers.');
    return;
  }

  this.isLogTableVisible = false;

  this.uploadService.uploadFiles(this.selectedFiles).subscribe({
    next: (res: ParsedLog[]) => {
      this.uploadedLogs = res;
      this.uploadedLogsFiltered = res;
      this.selectedFiles = [];
      this.computeStats();

      if (res.length === 0) {
        alert('Aucun log valide trouvé dans les fichiers.');
        this.showNoLogsMessage = true;
      } else {
        this.showNoLogsMessage = false;
        this.isLogTableVisible = true; // montrer le tableau seulement si logs existent
      }
    },
    error: (err) => {
      // 🔥 Afficher le vrai message d’erreur
      console.error('Upload failed', err);
      alert('Erreur lors de l\'upload des fichiers: ' + err.message);
      this.isLogTableVisible = false;
    },
  });
}

  // Glisser-déposer
  onDragOver(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    if (!event.dataTransfer?.files) return;
    this.addFiles(Array.from(event.dataTransfer.files));
  }

  // Toggle panel + tableau
  onToggleLogs(): void {
    if (this.uploadedLogs.length > 0) {
      this.isLogTableVisible = !this.isLogTableVisible;
      this.showNoLogsMessage = false;
    } else {
      this.isLogTableVisible = false;
      this.showNoLogsMessage = true;
    }
  }

  // Ajouter des fichiers avec validations
  private addFiles(files: File[]): void {
    if (this.selectedFiles.length + files.length > this.MAX_FILES) {
      alert(`Vous ne pouvez sélectionner que ${this.MAX_FILES} fichiers au maximum.`);
      return;
    }

    const tooBig = files.find(file => file.size > this.MAX_FILE_SIZE_MB * 1024 * 1024);
    if (tooBig) {
      alert(`Le fichier "${tooBig.name}" dépasse ${this.MAX_FILE_SIZE_MB} Mo.`);
      return;
    }

    const empty = files.find(file => file.size === 0);
    if (empty) {
      alert(`Le fichier "${empty.name}" est vide. Veuillez sélectionner un fichier valide.`);
      return;
    }

    this.selectedFiles.push(...files);
  }

  // Calcul des stats ERROR/WARN/INFO/DEBUG/TRACE
  private computeStats(): void {
    this.stats = { INFO: 0, WARN: 0, ERROR: 0, DEBUG: 0, TRACE: 0 };

    this.uploadedLogs.forEach(file => {
      file.lines.forEach(line => {
        const level = (line.level || '').toUpperCase();
        switch(level) {
          case 'INFO': this.stats.INFO++; break;
          case 'WARN':
          case 'WARNING': this.stats.WARN++; break;
          case 'ERROR': this.stats.ERROR++; break;
          case 'DEBUG': this.stats.DEBUG++; break;
          case 'TRACE': this.stats.TRACE++; break;
        }
      });
    });
  }
}
