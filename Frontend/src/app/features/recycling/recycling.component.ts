import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RecyclingCenter, RecyclingRecord } from './models/recycling.model';
import { RecyclingCenterApiService } from './services/recycling.api.service';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">RECYCLING SERVICE (MySQL)</div>
      <h1 class="page-title">Recycling Centers & Drop-Offs</h1>
      <p class="page-subtitle">Explore centers and record recycling drop-offs (awards eco-points via Reward & logs impact events via Impact Analytics).</p>

      @if (errorMsg()) { <div class="err">{{ errorMsg() }}</div> }
      @if (infoMsg()) { <div class="ok">{{ infoMsg() }}</div> }

      <article class="panel" style="margin-top:20px">
        <h3>Record a Recycling Drop-Off (Recycler / Admin)</h3>
        <form (ngSubmit)="recordDropOff()" class="grid-form">
          <select [(ngModel)]="recordForm.centerId" name="centerId" required>
            @for (c of centers(); track c.id) {
              <option [value]="c.id">{{ c.name }} ({{ c.city }})</option>
            }
          </select>
          <select [(ngModel)]="recordForm.materialType" name="materialType">
            <option value="PLASTIC">PLASTIC</option>
            <option value="PAPER">PAPER</option>
            <option value="GLASS">GLASS</option>
            <option value="METAL">METAL</option>
            <option value="ELECTRONICS">ELECTRONICS</option>
            <option value="ORGANIC">ORGANIC</option>
          </select>
          <input [(ngModel)]="recordForm.weightKg" name="weightKg" type="number" step="0.5" min="0.5" placeholder="Weight (kg)" required />
          <button type="submit" class="primary-btn">Log Drop-Off</button>
        </form>
      </article>

      <article class="panel" style="margin-top:20px">
        <h3>Recycling Centers ({{ centers().length }})</h3>
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>City</th><th>Materials</th><th>Capacity</th></tr></thead>
          <tbody>
            @for (c of centers(); track c.id) {
              <tr>
                <td>#{{ c.id }}</td>
                <td><b>{{ c.name }}</b><br><small>{{ c.address }}</small></td>
                <td>{{ c.city }}</td>
                <td>
                  @for (m of c.acceptedMaterials; track m) { <span class="pill" style="margin-right:4px">{{ m }}</span> }
                </td>
                <td>{{ c.capacityKg }} kg</td>
              </tr>
            }
          </tbody>
        </table>
      </article>

      <article class="panel" style="margin-top:20px">
        <h3>Recent Drop-Off Records ({{ records().length }})</h3>
        <table>
          <thead><tr><th>ID</th><th>Citizen</th><th>Center</th><th>Material</th><th>Weight</th><th>Points</th></tr></thead>
          <tbody>
            @for (rec of records(); track rec.id) {
              <tr>
                <td>#{{ rec.id }}</td>
                <td>{{ rec.citizenId }}</td>
                <td>{{ rec.centerName }}</td>
                <td><span class="pill">{{ rec.materialType }}</span></td>
                <td>{{ rec.weightKg }} kg</td>
                <td>+{{ rec.pointsEarned }}</td>
              </tr>
            }
          </tbody>
        </table>
      </article>
    </section>
  `,
  styles: [`
    .grid-form{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin-top:12px}
    input,select{padding:10px;border:1px solid var(--line);border-radius:8px;font:inherit}
    table{width:100%;border-collapse:collapse;font-size:13px;margin-top:12px}
    th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}
    .err{margin-top:14px;padding:12px;border-radius:10px;background:#fdeaea;color:#9b1c1c;font-size:13px}
    .ok{margin-top:14px;padding:12px;border-radius:10px;background:var(--green-100);color:var(--green-900);font-size:13px}
  `]
})
export class RecyclingComponent implements OnInit {
  private api = inject(RecyclingCenterApiService);
  private auth = inject(AuthService);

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
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 401 ? 'Unauthorized — sign in with Keycloak.' : err.message}`)
    });
    this.api.getRecords().subscribe({ next: r => this.records.set(r), error: () => {} });
  }

  recordDropOff(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.createRecord({
      centerId: Number(this.recordForm.centerId),
      citizenId: this.auth.isAuthenticated ? this.auth.username : 'citizen',
      materialType: this.recordForm.materialType,
      weightKg: Number(this.recordForm.weightKg)
    }).subscribe({
      next: r => { this.infoMsg.set(`Recorded ${r.weightKg} kg (${r.pointsEarned} eco-points awarded)!`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires RECYCLER or ADMIN role.' : (err.error?.detail || err.message)}`)
    });
  }
}
