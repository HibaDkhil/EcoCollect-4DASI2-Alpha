<<<<<<< HEAD
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Report } from './models/report.model';
import { ReportApiService } from './services/reports.api.service';
import { LocalUserService } from '../../core/services/local-user.service';

=======
import { Component } from '@angular/core';
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Reports</h1>
    <p class="page-subtitle">Submit and follow reports about illegal dumping, overflowing bins and pollution.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Report Management Service</h2>
      <p>This area is reserved for the Report Management Service. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
<<<<<<< HEAD
export class ReportsComponent implements OnInit {
  private api = inject(ReportApiService);
  private localUser = inject(LocalUserService);

  reports = signal<Report[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  form = { title: '', description: '', category: 'OVERFLOWING_BIN', location: '' };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getAll().subscribe({
      next: data => { this.reports.set(data); this.errorMsg.set(''); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
  }

  submit(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.create({ ...this.form, reporterId: this.localUser.userId }).subscribe({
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
=======
export class ReportsComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
