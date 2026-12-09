import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Report } from './models/report.model';
import { ReportApiService } from './services/reports.api.service';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">REPORT SERVICE</div>
      <h1 class="page-title">Environmental Reports</h1>
      <p class="page-subtitle">Submit incident reports and trigger async RabbitMQ notifications.</p>

      @if (errorMsg()) { <div class="err">{{ errorMsg() }}</div> }
      @if (infoMsg()) { <div class="ok">{{ infoMsg() }}</div> }

      <article class="panel form-panel">
        <h3>Submit a new report</h3>
        <form (ngSubmit)="submit()" class="grid-form">
          <input [(ngModel)]="form.title" name="title" placeholder="Title (e.g. Overflowing bin)" required />
          <select [(ngModel)]="form.category" name="category">
            <option value="OVERFLOWING_BIN">OVERFLOWING_BIN</option>
            <option value="ILLEGAL_DUMPING">ILLEGAL_DUMPING</option>
            <option value="POLLUTION">POLLUTION</option>
            <option value="HAZARDOUS_WASTE">HAZARDOUS_WASTE</option>
            <option value="OTHER">OTHER</option>
          </select>
          <input [(ngModel)]="form.location" name="location" placeholder="Location" />
          <input [(ngModel)]="form.description" name="description" placeholder="Description" required />
          <button type="submit" class="primary-btn">Submit Report</button>
        </form>
      </article>

      <article class="panel" style="margin-top:20px">
        <div class="row-head">
          <h3>Reports ({{ reports().length }})</h3>
          <button (click)="load()" class="sec-btn">Refresh</button>
        </div>
        <table>
          <thead><tr><th>ID</th><th>Title</th><th>Category</th><th>Location</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            @for (r of reports(); track r.id) {
              <tr>
                <td>#{{ r.id }}</td>
                <td><b>{{ r.title }}</b><br><small>{{ r.description }}</small></td>
                <td><span class="pill">{{ r.category }}</span></td>
                <td>{{ r.location || '—' }}</td>
                <td><span class="pill">{{ r.status }}</span></td>
                <td class="actions">
                  <button (click)="validate(r.id)" class="sec-btn">Validate (Agent/Admin)</button>
                  <button (click)="remove(r.id)" class="del-btn">Delete (Admin)</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </article>
    </section>
  `,
  styles: [`
    .form-panel{margin-top:20px}
    .grid-form{display:grid;grid-template-columns:repeat(2,1fr);gap:10px;margin-top:12px}
    input,select{padding:10px;border:1px solid var(--line);border-radius:8px;font:inherit}
    .row-head{display:flex;justify-content:space-between;align-items:center;margin-bottom:12px}
    table{width:100%;border-collapse:collapse;font-size:13px}
    th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}
    .actions{display:flex;gap:6px;flex-wrap:wrap}
    .sec-btn{background:#eef4f0;border:1px solid var(--line);border-radius:8px;padding:6px 10px;cursor:pointer;font-size:12px}
    .del-btn{background:#fdeaea;color:#9b1c1c;border:1px solid #f5c2c2;border-radius:8px;padding:6px 10px;cursor:pointer;font-size:12px}
    .err{margin-top:14px;padding:12px;border-radius:10px;background:#fdeaea;color:#9b1c1c;font-size:13px}
    .ok{margin-top:14px;padding:12px;border-radius:10px;background:var(--green-100);color:var(--green-900);font-size:13px}
  `]
})
export class ReportsComponent implements OnInit {
  private api = inject(ReportApiService);
  private auth = inject(AuthService);

  reports = signal<Report[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  form = { title: '', description: '', category: 'OVERFLOWING_BIN', location: '' };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getAll().subscribe({
      next: data => { this.reports.set(data); this.errorMsg.set(''); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 401 ? 'Unauthorized — please sign in with Keycloak.' : (err.error?.message || err.message)}`)
    });
  }

  submit(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.create({ ...this.form, reporterId: this.auth.isAuthenticated ? this.auth.username : 'citizen' }).subscribe({
      next: created => {
        this.infoMsg.set(`Report #${created.id} submitted!`);
        this.form = { title: '', description: '', category: 'OVERFLOWING_BIN', location: '' };
        this.load();
      },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || 'Could not submit report'}`)
    });
  }

  validate(id: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.updateStatus(id, 'VALIDATED').subscribe({
      next: () => { this.infoMsg.set(`Report #${id} validated.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires AGENT or ADMIN role.' : err.message}`)
    });
  }

  remove(id: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.delete(id).subscribe({
      next: () => { this.infoMsg.set(`Report #${id} deleted.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires ADMIN role.' : err.message}`)
    });
  }
}
