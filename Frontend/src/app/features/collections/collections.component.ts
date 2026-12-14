<<<<<<< HEAD
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CollectionRequestItem, CollectionTaskItem } from './models/collection.model';
import { CollectionApiService } from './services/collections.api.service';
import { LocalUserService } from '../../core/services/local-user.service';

=======
import { Component } from '@angular/core';
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Collections</h1>
    <p class="page-subtitle">Coordinate pickup requests, agent assignments, schedules and completion.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Collection Management Service</h2>
      <p>This area is reserved for the Collection Management Service. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
<<<<<<< HEAD
export class CollectionsComponent implements OnInit {
  private api = inject(CollectionApiService);
  private localUser = inject(LocalUserService);

  requests = signal<CollectionRequestItem[]>([]);
  tasks = signal<CollectionTaskItem[]>([]);
  nearbyCenters = signal<any[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  reqForm = { description: '', latitude: 36.8392, longitude: 10.2064 };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getRequests().subscribe({
      next: data => this.requests.set(data),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
    this.api.getTasks().subscribe({
      next: data => this.tasks.set(data),
      error: () => {}
    });
  }

  createRequest(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.createRequest({
      citizenId: this.localUser.userId,
      description: this.reqForm.description,
      latitude: this.reqForm.latitude,
      longitude: this.reqForm.longitude
    }).subscribe({
      next: created => { this.infoMsg.set(`Collection request #${created.id} created.`); this.reqForm.description = ''; this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
  }

  findNearby(requestId: number): void {
    this.errorMsg.set(''); this.infoMsg.set(''); this.nearbyCenters.set([]);
    this.api.getNearbyCenters(requestId).subscribe({
      next: centers => { this.nearbyCenters.set(centers); this.infoMsg.set(`Found ${centers.length} nearby center(s) from Recycling service.`); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || 'Recycling service unavailable'}`)
    });
  }

  createTask(requestId: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.createTask(requestId, 'agent').subscribe({
      next: t => { this.infoMsg.set(`Task #${t.id} assigned.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires AGENT or ADMIN role.' : (err.error?.message || err.message)}`)
    });
  }

  startTask(taskId: number): void {
    this.api.startTask(taskId).subscribe({
      next: () => { this.infoMsg.set(`Task #${taskId} started.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
  }

  completeTask(taskId: number): void {
    this.api.completeTask(taskId, 12.5).subscribe({
      next: () => { this.infoMsg.set(`Task #${taskId} completed! Eco-points awarded & notification sent.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
  }
}
=======
export class CollectionsComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
