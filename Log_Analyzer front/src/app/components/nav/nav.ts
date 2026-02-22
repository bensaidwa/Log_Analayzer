import { Component, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';

@Component({
  selector: 'app-nav',
  imports: [MatToolbarModule,
    MatButtonModule,
    MatIconModule],
  templateUrl: './nav.html',
  styleUrl: './nav.css',
})
export class Nav {
  protected readonly title = signal('Log Analyzer');

  scrollToLogs(): void {
    // Check if there are logs in the file-upload component
    const fileUploadComponent = document.querySelector('app-file-upload-component');
    if (!fileUploadComponent) {
      console.warn('File upload component not found');
      return;
    }
    
    // Get the upload section and logs section
    const uploadSection = fileUploadComponent.querySelector('.upload-section');
    const logsSection = fileUploadComponent.querySelector('app-log-table-component');
    
    // Get the toggle button to check state
    const toggleButton = fileUploadComponent.querySelector('button[color="accent"]') as HTMLButtonElement;
    
    if (!toggleButton) {
      console.warn('Toggle logs button not found');
      return;
    }
    
    // Check if logs exist by checking button text
    // "Afficher les logs" = logs hidden (logs exist but not visible)
    // "Cacher les logs" = logs visible
    const isLogsHidden = toggleButton.textContent?.includes('Afficher');
    
    if (!isLogsHidden || !logsSection) {
      // No logs or unable to find section - scroll to upload section
      uploadSection?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    } else {
      // Has logs - scroll to logs and show them
      toggleButton.scrollIntoView({ behavior: 'smooth', block: 'start' });
      
      setTimeout(() => {
        // Make sure logs are visible by checking if button says "Afficher"
        const logsCurrentlyHidden = toggleButton.textContent?.includes('Afficher');
        if (logsCurrentlyHidden) {
          toggleButton.click();
        }
        
        // Focus search input
        setTimeout(() => {
          const searchInput = document.querySelector('.search-filter input') as HTMLInputElement;
          if (searchInput) {
            searchInput.focus();
          }
        }, 300);
      }, 500);
    }
  }
}
