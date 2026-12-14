<<<<<<< HEAD
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RecyclingCenter, RecyclingRecord } from './models/recycling.model';
import { RecyclingCenterApiService } from './services/recycling.api.service';
import { LocalUserService } from '../../core/services/local-user.service';

=======
import { Component } from '@angular/core';
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Recycling centers</h1>
    <p class="page-subtitle">Browse recycling centers, accepted materials and recycling records.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Recycling Center Service</h2>
      <p>This area is reserved for the Recycling Center Service. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
<<<<<<< HEAD
export class RecyclingComponent implements OnInit {
  private api = inject(RecyclingCenterApiService);
  private localUser = inject(LocalUserService);

  centers = signal<RecyclingCenter[]>([]);
  records = signal<RecyclingRecord[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  recordForm = { centerId: 1, materialType: 'PLASTIC', weightKg: 5 };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getCenters().subscribe({
      next: c => {
        this.centers.set(c);
        if (c.length > 0) this.recordForm.centerId = c[0].id;
      },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
    this.api.getRecords().subscribe({ next: r => this.records.set(r), error: () => {} });
  }

  recordDropOff(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.createRecord({
      centerId: Number(this.recordForm.centerId),
      citizenId: this.localUser.userId,
      materialType: this.recordForm.materialType,
      weightKg: Number(this.recordForm.weightKg)
    }).subscribe({
      next: r => { this.infoMsg.set(`Recorded ${r.weightKg} kg (${r.pointsEarned} eco-points awarded)!`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires RECYCLER or ADMIN role.' : (err.error?.detail || err.message)}`)
    });
  }
}
=======
export class RecyclingComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
