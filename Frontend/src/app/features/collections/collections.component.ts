import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CollectionRequestItem, CollectionTaskItem } from './models/collection.model';
import { CollectionApiService } from './services/collections.api.service';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">COLLECTION SERVICE</div>
      <h1 class="page-title">Waste Collections</h1>
      <p class="page-subtitle">Create pickup requests, discover nearby recycling centers (Eureka call to Recycling), and complete tasks (Feign call to Reward + RabbitMQ Notification).</p>

      @if (errorMsg()) { <div class="err">{{ errorMsg() }}</div> }
      @if (infoMsg()) { <div class="ok">{{ infoMsg() }}</div> }

      <article class="panel" style="margin-top:20px">
        <h3>Request a pickup</h3>
        <form (ngSubmit)="createRequest()" class="grid-form">
          <input [(ngModel)]="reqForm.description" name="description" placeholder="Description (e.g. Plastic bags at entrance)" required />
          <input [(ngModel)]="reqForm.latitude" name="latitude" type="number" step="0.0001" placeholder="Latitude (36.839)" />
          <input [(ngModel)]="reqForm.longitude" name="longitude" type="number" step="0.0001" placeholder="Longitude (10.206)" />
          <button type="submit" class="primary-btn">Create Request</button>
        </form>
      </article>

      <article class="panel" style="margin-top:20px">
        <h3>Collection Requests ({{ requests().length }})</h3>
        <table>
          <thead><tr><th>ID</th><th>Citizen</th><th>Description</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            @for (r of requests(); track r.id) {
              <tr>
                <td>#{{ r.id }}</td>
                <td>{{ r.citizenId }}</td>
                <td>{{ r.description }}</td>
                <td><span class="pill">{{ r.status }}</span></td>
                <td class="actions">
                  <button (click)="findNearby(r.id)" class="sec-btn">Nearby Centers (Eureka)</button>
                  <button (click)="createTask(r.id)" class="sec-btn">Assign Task (Agent)</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
        @if (nearbyCenters().length > 0) {
          <div class="nearby-box">
            <strong>Nearby Recycling Centers returned by Recycling Service:</strong>
            <ul>
              @for (c of nearbyCenters(); track c.id) {
                <li><b>{{ c.name }}</b> — {{ c.address }} ({{ c.distanceKm }} km)</li>
              }
            </ul>
          </div>
        }
      </article>

      <article class="panel" style="margin-top:20px">
        <h3>Collection Tasks ({{ tasks().length }}) — Agent / Admin</h3>
        <table>
          <thead><tr><th>Task ID</th><th>Request ID</th><th>Agent</th><th>Status</th><th>Weight</th><th>Actions</th></tr></thead>
          <tbody>
            @for (t of tasks(); track t.id) {
              <tr>
                <td>#{{ t.id }}</td>
                <td>#{{ t.requestId }}</td>
                <td>{{ t.agentId || '—' }}</td>
                <td><span class="pill">{{ t.status }}</span></td>
                <td>{{ t.collectedWeight ? t.collectedWeight + ' kg' : '—' }}</td>
                <td class="actions">
                  @if (t.status === 'ASSIGNED') {
                    <button (click)="startTask(t.id)" class="sec-btn">Start</button>
                  }
                  @if (t.status === 'IN_PROGRESS') {
                    <button (click)="completeTask(t.id)" class="primary-btn">Complete (12.5 kg)</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </article>
    </section>
  `,
  styles: [`
    .grid-form{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin-top:12px}
    input{padding:10px;border:1px solid var(--line);border-radius:8px;font:inherit}
    table{width:100%;border-collapse:collapse;font-size:13px;margin-top:12px}
    th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}
    .actions{display:flex;gap:6px;flex-wrap:wrap}
    .sec-btn{background:#eef4f0;border:1px solid var(--line);border-radius:8px;padding:6px 10px;cursor:pointer;font-size:12px}
    .nearby-box{margin-top:14px;padding:12px;background:#f4faf6;border:1px solid var(--line);border-radius:10px;font-size:13px}
    .err{margin-top:14px;padding:12px;border-radius:10px;background:#fdeaea;color:#9b1c1c;font-size:13px}
    .ok{margin-top:14px;padding:12px;border-radius:10px;background:var(--green-100);color:var(--green-900);font-size:13px}
  `]
})
export class CollectionsComponent implements OnInit {
  private api = inject(CollectionApiService);
  private auth = inject(AuthService);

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
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 401 ? 'Unauthorized — sign in with Keycloak.' : err.message}`)
    });
    this.api.getTasks().subscribe({
      next: data => this.tasks.set(data),
      error: () => {}
    });
  }

  createRequest(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.createRequest({
      citizenId: this.auth.isAuthenticated ? this.auth.username : 'citizen',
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
