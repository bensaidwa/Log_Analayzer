import { Component, ViewChild, ElementRef, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Nav } from './components/nav/nav';
import { Main } from './components/main/main';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    Nav,Main
  ],
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class App {

 
}

